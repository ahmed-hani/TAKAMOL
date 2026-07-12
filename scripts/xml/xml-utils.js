/**
 * Initialize es, es.xml ans es.xml.Util namespaces
 */
if (es == null) {
	var es = {};
}

if (es.xml == null) {
	es.xml = {};
}

if (es.xml.Util == null) {
	es.xml.Util = {};
}

/**
 * This utility function creates a Document object using the xml <b>text</b> parameter
 * @param text   An xml string
 * @return 		 A DOM Document
 */
es.xml.Util.xmlToDoc = function (text) {
	var xmlDoc = null;
	text = text.replace(/\&nbsp;/g, " ");
	text = text.replace(/\u00a0/g," ");
	text = text.replace(/\&#160;/g," ");

	if (window.DOMParser) {
		parser = new DOMParser();
		xmlDoc = parser.parseFromString(text,"text/xml");
	} else {
        try {
        xmlDoc = new ActiveXObject("Microsoft.XMLDOM");
		xmlDoc.async = "false";
		xmlDoc.loadXML(text);
        }
        catch(e) {}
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
es.xml.Util.applyXSL = function(xml, xsl, receiverElt, mode) {
	es.params.xsl = xsl;

	var retElt = receiverElt;
	if (window.ActiveXObject)  {
		var xmlString = xml.transformNode(xsl);
		if (mode == "replace") {
			receiverElt.replace(xmlString);
		} else {
			receiverElt.update(xmlString);
		}
	} else if (document.implementation && document.implementation.createDocument) {
		try{
			var xsltProcessor = new XSLTProcessor();
			xsltProcessor.importStylesheet(xsl);

			var resultDocument = xsltProcessor.transformToFragment(xml, document);
		}	catch(e) {
			alert (e);
		}
		if (mode == "replace") {
			receiverElt.replace(resultDocument.firstChild);
			retElt = resultDocument.firstChild;
		} else {
			receiverElt.appendChild(resultDocument);
		}

	}

	markElementWithVersion(receiverElt);

	return retElt;
};
