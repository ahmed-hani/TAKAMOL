
/**
 * Initialize es, es.xml ans es.xml.Util namespaces
 */
if (es == null) { 
    var es = {};
}


/**
 * Fold and unfold blocks
 * @param event		The event object
 */
es.fold = function(event) {
    var elt = Event.element(event);
    var which = elt.getAttribute("_fold");
    if (which) {
    	var div;
    	if (which == "child") {
    		div = elt.down("[_toFold]");
    	} else if (which == "next") {
    		div = elt.next("[_toFold]");
    	}
    	if (div) {
    		div.toggle();
    	}
    }
    Event.stop(event);
};


es.onClick =  function(event){
    var elt = Event.element(event);
    if (elt.getAttribute("_fold") && !elt.getAttribute("contentEditable")) {
    	es.fold(event);
    }
};

es.makeEditable = function( root){
    var rootElt = root || es.rootDiv;
    
    $(rootElt).select("div[name]").each(function(elt){
    	var desc = elt.firstDescendant();
    	if ((desc == null || desc.hasClassName("i")) && !elt.getAttribute("_header")) {
    		elt.setAttribute("contentEditable", "true");
    	}
    }.bind(this));
    
};

es.getXmlContent = function() {
	return $F("data-xml");
}



/**
 * Declare the reserved attributes which must not be allowed to be declared by the administrator for user documents
 */
es.reservedAtts = {cshlink: "csHLink", cstext: "csText", csaname: "csAName", csimgref: "csImgRef", csdbname: "csDBName", cstablename: "csTableName", csfieldname: "csFieldName", cskey: "csKey"};

/**
 * This utility function creates a Document object using the xml <b>text</b> parameter
 * @param text   An xml string
 * @return 		 A DOM Document
 */
function xmlToDoc(text) {
	var xmlDoc;
	text = text.replace(/\&nbsp;/g, "&#160;");
	if (window.ActiveXObject)  {
        try {
	        xmlDoc = new ActiveXObject("Microsoft.XMLDOM");
			xmlDoc.async = "false";
			xmlDoc.loadXML(text);
        }
        	catch(e) {}
    }else{
       if (window.DOMParser) {
            parser = new DOMParser();
            xmlDoc = parser.parseFromString(text,"text/xml");
       } 
    }
       
    return xmlDoc;
};

/**
 * This utility function transforms an xml document into another document using an xslt document
 * @param xml 			The xml document
 * @param xsl			The xslt document
 * @param receiverElt	The element which receives the tranformation result
 * @param mode			If "replace", the resulting document replaces the current one in the receiverElt, otherwise it is appended
 * @return 				The resulting root element
 */
function applyXSL(xml, xsl, receiverElt, mode) {
	var retElt = receiverElt;
	if (window.ActiveXObject)  {
		var xmlString = xml.transformNode(xsl);
		if (mode == "replace") {
			receiverElt.replace(xmlString);
		} else {
			receiverElt.update(xmlString);
		}
	} else if (document.implementation && document.implementation.createDocument) {
		var xsltProcessor = new XSLTProcessor();
		xsltProcessor.importStylesheet(xsl);
		var resultDocument = xsltProcessor.transformToFragment(xml, document);
		if (mode == "replace") {
			receiverElt.replace(resultDocument.firstChild);
			retElt = resultDocument.firstChild;
		} else {
			receiverElt.appendChild(resultDocument);
		}
	}
	return retElt;
};


    /**
     * Load the document which id is in the query parameters
     */
    function loadDocument( uri){
    	es.rootDiv.update("");
        var params = "Action=GetMeta&Location="  + uri;
    new Ajax.Request("AisManager", {parameters: params, onComplete: function(resp){
			formatWithXSL(resp);
        }
    });

    }
    
    
    /**
     * Apply the current xsl on the xml resturned by the server in an ajax response
     */
    function formatWithXSL(resp) {
    	var xmlDoc;
    	if (resp.responseText) {
    		var elt = document.getElementById("data-xml");
    		elt.value = resp.responseText;
    		xmlDoc = resp.responseXML;
    	} else {
    		xmlDoc = xmlToDoc("<META/>");
    	}
    	if (!xmlDoc.documentElement && resp.responseText.startsWith("<")) {
    		xmlDoc = xmlToDoc( resp.responseText);
    	}
    	var retElt = applyXSL(xmlDoc, es.xsl, es.rootDiv, 'update');
    	es.makeEditable(retElt);
    }
    
    // private
    function setClassName(name) {
    	es.rootDiv.removeClassName("normal");
    	es.rootDiv.removeClassName("xml");
    	es.rootDiv.removeClassName("forms");
    	es.rootDiv.addClassName(name);
    }

    /**
     * Use another view format
     * @param name	The format name (xml, forms, normal, etc.)
     */
    function toFormat(name) {
    	es.params.format = name;
		var xml = es.getXmlContent();
		//setClassName(name);
		es.xsl = es.xsls[name];
		if (xml) {
			var xmlDoc = xmlToDoc(xml);
			es.rootDiv.update("");
	    	applyXSL(xmlDoc, es.xsl, es.rootDiv);
		}
    }
    
    function toFormatTable() {
    	this.toFormat("table");
    }
    
    function toFormatXML() {
    	this.toFormat("xml");
    }
    
    
    
    /**
     * Save the current xml document
     */
    function saveDocument() {
    	this.editor.saving = true;
    	var xml = this.editor.getXmlContent();
    	if (this.store == "local") {
    		this.localField.value = xml;
    		window.close();
    	} else if (this.store == "db") {
        	var url = "Exec?DataFlow=apps/xes/flows/xmlToField.dfl&DBName=#{db}&TableName=#{table}&FieldName=#{field}&Key=#{key}".interpolate(es.params);
        	new Ajax.Request(url, {postBody: "xml=" + encodeURIComponent(xml)});
    	} else {
        	var url = "Exec?DataFlow=apps/xes/flows/xmlToFile.dfl&Path=" + this.path;
        	new Ajax.Request(url, {postBody: "xml=" + encodeURIComponent(xml)});
    	}
    }

    /**
     * close the window
     */
    function exit() {
    	window.close();
    }




// id  : button id 
// boo : boolean 
function disableBouton(id, boo) {
		Ext.getCmp(id).setDisabled(boo);
	}
	  
function showBouton(id, boo) {
		Ext.getCmp(id).setVisible(boo);
}
	  



//});

