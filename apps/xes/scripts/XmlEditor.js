
//TODO Vérifier s'il faut sauvegarder avant de quitter
//TODO Utiliser les filtres paramétrer et donner à l'utilisateur la possibilité de tester des filtres XPath dynamiquement
//TODO Gérer les versions
//TODO Gérer un sommaire dans une fenêtre à gauche de l'écran
//TODO Création dynamique de tableaux
//TODO Gestion des signets + proposition de la liste des signets au moment de la création d'un lien
//TODO Bloc de filtrage : possibilité de l'avoir dans une nouvelle table + autres infos : css et xsl spécifiques
//TODO Enregistrement automatique en local + reprise si problème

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

var loadingInProgress = es;

/**
 * Declare the reserved attributes which must not be allowed to be declared by the administrator for user documents
 */
es.xml.reservedAtts = {cshlink: "csHLink", cstext: "csText", csaname: "csAName",
						csimgref: "csImgRef", csdbname: "csDBName", cstablename: "csTableName",
						csfieldname: "csFieldName", cskey: "csKey",
						cstooltip: "cstoolTip", cstarget: "cstarget",
						csimglink: "csImgLink" };

/**
 * This utility function creates a Document object using the xml <b>text</b> parameter
 * @param text   An xml string
 * @return 		 A DOM Document
 */
es.xml.Util.xmlToDoc = function (text) {
	var xmlDoc;
	text = text.replace(/\&nbsp;/g, " ");
	text = text.replace(/\u00a0/g," ");
	text = text.replace(/\&#160;/g," ");
	// bug#109103 non escaped & cause an error when loading
	// So we replace all & not escaped with &#38;
	text = text.replace(/(&[^#]{1})/g, function escape(x){return x[0]+"#38;"+x[1]});
	if (window.ActiveXObject || "ActiveXObject" in window)  {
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
es.xml.Util.applyXSL = function(xml, xsl, receiverElt, mode) {
//	es.params.xsl = xsl;

	var retElt = receiverElt;
	if (window.ActiveXObject || "ActiveXObject" in window)  {
	    var xmlString = "";
	    if (typeof (xml.transformNode) != "undefined") {
	        xmlString = xml.transformNode(xsl);
	    }
	    else {
	        
	        // DOMParser.TransformNode not supported from IE9
	        // http://www.roelvanlisdonk.nl/?p=2113
	        var xslt = new ActiveXObject("Msxml2.XSLTemplate");
            var xslDoc = new ActiveXObject("Msxml2.FreeThreadedDOMDocument");
            xslDoc.loadXML(xsl.xml);
            xslt.stylesheet = xslDoc;
            var xslProc = xslt.createProcessor();
            xslProc.input = xml;
            xslProc.transform();
            xmlString = xslProc.output;
	    }
		if (mode == "replace") {
			receiverElt.replace(xmlString);
		} else {
			var tempDiv = document.createElement('div');
			tempDiv.innerHTML = xmlString;
			receiverElt.appendChild(tempDiv);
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
			retElt = resultDocument.firstChild;
			receiverElt.replace(resultDocument.firstChild);
		} else {
			receiverElt.appendChild(resultDocument);
		}

	}

	markElementWithVersion(receiverElt);

	return retElt;
};

function markElementWithVersion( elt) {
	if (elt) {
		var d = $(RootDiv);
		if (d) {
			var r = $(d).down("[name]");
			if (r) {
				var v = r.getAttribute("xesVersion");
				if (!v) {
					r.removeAttribute("xesVersion");
					r.setAttribute("xesVersion", es.params.version);
					v = es.params.version;
				}
				elt.removeAttribute("xesVersion");
				elt.setAttribute("xesVersion", v);
			}
		}
	}
}
/**
 * Check if there is no error in the server response
 * @param resp	The response object
 * return 		True if OK, otherwise False
 */
function checkIfOK(resp) {
	var text = resp.responseText;
	if (text.indexOf("resp:") == -1) {
		var str = text.stripTags();
		throw str;
		return false;
	}
	var obj = ("{" + text + "}").evalJSON();
	if (obj.resp.err) {
		throw obj.resp.msg;
		return false;
	} else {
		return true;
	}
}

/**
 * This object contains all label translations
 */
es.xml.trans = getLabels();

/**
 * The Ext viexport variable
 */
var viewport;

/**
 * The clipboard
 */
 //  gestion propriétaire du clipboard
var clipboard="clipboard";

/**
 * Add the swapNode method to Node object if it is not supported by the browser
 */
if (Node.prototype && !Node.prototype.swapNode) {
	Node.prototype.swapNode = function(node){
		var nextSibling = this.nextSibling;
		var parentNode = this.parentNode;
		node.parentNode.replaceChild(this, node);
		parentNode.insertBefore(node, nextSibling);
	};
}

/**
 * Add a new method "addListValue" to the String class
 */
if (String.prototype && !String.prototype.addListValue) {
	String.prototype.addListValue = function(value, sep) {
		var self = this;
		var s = sep || ",";
		if (!(s + self + s).include(s + value + s)) {
			if (this.length > 0) {
				self += s;
			}
			self += value;
		}
		return String(self);
	};
}

/**
 * Initialize Ext environment and the different objects
 * Load the document and the declared filters
 */


Ext.onReady(function(){
	eslog("extjs is ready");
	Ext.QuickTips.init();
	Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-3.4.0/resources/images/default/s.gif";
	if (es.params.db == "${DBName}") {
		es.params.db = "";
	}
	var options = {
		db: es.params.db,
		table: es.params.table,
		field: es.params.field,
		path: es.params.path,
		store: es.params.store,
		key: es.params.key
	};

	es.params.xsls = {};
	es.params.xsls["normal"] = es.xml.Util.xmlToDoc($F("format-normal"));
	es.params.xsls["xml"] = es.xml.Util.xmlToDoc($F("format-xml"));
	es.params.xsls["forms"] = es.xml.Util.xmlToDoc($F("format-forms"));
	es.params.xslSave = es.xml.Util.xmlToDoc($F("format-save"));
	var format = es.params.format || "xml";
	es.params.xsl = es.params.xsls[format] || es.params.xsls["xml"];

	es.xml.obj = new es.xml.hmi("default", options);

	es.xml.obj.loadDocument();
	eslog("load document started");
	es.xml.obj.loadFilters();
	eslog("load filters finished");

	if (es.onReady) {
		es.onReady();
		eslog("specific on ready done");
	}

});


/**
 * Translate a word to the user language
 * @param kword		The keyword to translate
 * @return			The translation string
 */
function $T(kword){
	var trans = es.xml.trans[kword];
	var str = kword;
	if (trans && trans.label) {
		str = trans.label;
	}
	return str;
}


/**
 * Create the human interface object
 */
es.xml.hmi = Class.create({

	/**
	 * Initialize method.
	 * It defines the layout and calls the creation of the menu and the toolbar
	 */
	initialize: function(name, options){
		this.store = options.store;
		this.db = options.db;
		this.table = options.table;
		this.field = options.field;
		this.key = options.key;
		this.path = options.path;

		this.editor = new es.xml.editor("default", {});
		this.editor.hmi = this;
		this.initMenu();
		this.initButtons();
		this.viewport = new Ext.Viewport({
			layout: "border",
			items: [{
				region: "north",
				height: 30,
				items: [{
					xtype: "toolbar",
					id: "toolbar",
                    items: this.buttons
				}]
			}, {
				region: "center",
				items: [{
					xtype: "panel",
					id: "body",
					autoScroll: true
				}]
			}, {
				region: "east",
				width: 250,
				height: "auto",
				items: [{
					xtype: "panel",
					id: "pre-panel"
				}]
			}, {
				region: "south",
				height: 30,
				items: [{
					xtype: "panel",
					id: "status"
				}]
			}]
		});

		this.toolbar = this.viewport.findById("toolbar");
		this.bodyPanel = this.viewport.findById("body");
		this.prePanel = this.viewport.findById("pre-panel");
		this.statusPanel = this.viewport.findById("status");

		this.rootDiv = $(this.bodyPanel.body.dom);
		this.rootDiv.setStyle({height: "100%"});
		this.rootDiv.up().setStyle({height: "100%"});
		this.rootDiv.up().up().setStyle({height: "100%"});
		$(this.rootDiv).addClassName(es.params.format || "xml");
		this.editor.setRootDiv(this.rootDiv);
		$(this.statusPanel.body.dom).addClassName("statusDiv");
		this.editor.setStatusDiv(this.statusPanel.body.dom);

		this.initPrePanel();
		$(document.body).select("button").each(function (button) {
			button.setAttribute("tabindex", "-1");
		});
	},

	/**
	 * Create the menu
	 */
	initMenu: function(){
		var ress = this.ress;
		var vmenu = {
			id: "mainMenu",
			items: [{
				id: "fileMenu",
				text: $T("File"),
				menu: {
					items: [{
						text: $T("New"),
						handler: this.newDocument,
						scope: this
					}, {
						text: $T("Open") + "...",
						handler: this.openDocument,
						scope: this
					}, "-", {
						text: $T("Save"),
						handler: this.saveDocument,
						scope: this
					}, {
						text: $T("SaveAs"),
						handler: this.saveDocumentAs,
						scope: this
					}, "-", {
						text: $T("Exit"),
						handler: this.exit,
						scope: this
					}]
				}
			}, {
				text: $T("Edit"),
				menu: {
					items: [{
						text: $T("Undo"),
						handler: this.editor.undo,
						scope: this.editor
					}, {
						text: $T("Redo"),
						handler: this.editor.redo,
						scope: this.editor
					}, {
						text: $T("Redo"),
						handler: this.editor.redo,
						scope: this.editor
					}, "-", {
						text: $T("Cut"),
						handler: this.editor.cut,
						scope: this.editor
					}, {
						text: $T("Copy"),
						handler: this.editor.copy,
						scope: this.editor
					}, {
						text: $T("Paste"),
						handler: this.editor.paste,
						scope: this.editor
					}, {
						text: $T("PasteHTML"),
						handler: this.editor.pasteHTML,
						scope: this.editor
					}]
				}

			}, {
				text: $T("Element"),
				menu: {
					items: [{
						text: $T("InsUnder"),
						handler: this.editor.appendElement,
						scope: this.editor
					}, {
						text: $T("InsAfter"),
						handler: this.editor.insertElement,
						scope: this.editor
					}, {
						text: $T("Replace"),
						handler: this.editor.replaceElement,
						scope: this.editor
					}, "-", {
						text: $T("MoveUp"),
						handler: this.editor.moveUpElement,
						scope: this.editor
					}, {
						text: $T("MoveDown"),
						handler: this.editor.moveDownElement,
						scope: this.editor
					}]
				}

			}, {
				text: $T("Format"),
				menu: {
					items: [{
						text: $T("Normal"),
						handler: this.toNormalFormat,
						scope: this
					}, {
						text: $T("XML"),
						handler: this.toXmlFormat,
						scope: this
					}, {
						text: $T("Form"),
						handler: this.toFormFormat,
						scope: this
					}]
				}
			}
			]
		};

		 if (es.params.isDesigner == "true") {
			vmenu.items.push({
				text: $T("Design"),
				menu: {
					items: [{
						text: $T("Add Element"),
						handler: this.editor.designAddElement,
						scope: this.editor
					}, {
						text: $T("Add Attribute"),
						handler: this.editor.designAddAttribute,
						scope: this.editor
					}, "-", {
						text: $T("Show Empty Structure"),
						handler: this.editor.designShowStruct,
						scope: this.editor
					}, {
						text: $T("Show Document"),
						handler: this.editor.designShowDocument,
						scope: this.editor
					}, {
						text: $T("Save..."),
						handler: this.editor.designSave,
						scope: this.editor
					}]
				}

			});
		} //if

		vmenu.items.push({
				text: $T("Tools"),
				menu: {
					items: [{
						text: $T("Statistics"),
						handler: this.editor.showStatistics
					}, {
						text: $T("Select Filter"),
						handler: this.editor.showFilters,
						scope: this.editor
					}]
				}
		  });

	try {
		    if (typeof(updateMenu) == "function") {
				vmenu = updateMenu(vmenu);
			}
		}
		catch(e) {}
		this.menu = new Ext.menu.Menu(vmenu);
	},

	/**
	 * Create the toolbar buttons
	 */

	initButtons: function(){
   	var vbtn = ["-", {
			xtype: "tbbutton",
            id: "saveBtn",
            icon: "icons/icon16/floppy.gif",
			tooltip: $T("Save"),
			handler: this.saveDocument,
			scope: this
		}, "-", {
			xtype: "tbbutton",
			id: "showChildrenBtn",
            icon: "icons/icon16/add.gif",
            tooltip: $T("NewElement"),
			handler: this.showChildren,
			scope: this
		}, {
			xtype: "tbbutton",
			id: "showSiblingsBtn",
            icon: "icons/icon16/doc_add.gif",
            tooltip: $T("InsertElement"),
			handler: this.showSiblings,
			scope: this
		}, {
			xtype: "tbbutton",
			id: "showTableBtn",
            icon: "icons/icon16/application_add.gif",
            tooltip: $T("InsertTable"),
			handler: this.showAddTable,
			 scope: this
		}, {
			xtype: "tbbutton",
			id: "btn-replace",
            icon: "icons/icon16/arrow_horizontal.gif",
			tooltip: $T("Replace"),
			handler: this.showPreSiblings,
			scope: this
		}, "-", {
			xtype: "tbbutton",
            icon: "icons/icon16/arrow_up.gif",
			tooltip: $T("MoveUp"),
			handler: this.editor.moveUpElement,
			scope: this.editor
		}, {
			xtype: "tbbutton",
            icon: "icons/icon16/arrow_down.gif",
			tooltip: $T("MoveDown"),
			handler: this.editor.moveDownElement,
			scope: this.editor
		}, {
			xtype: "tbbutton",
			id: "btn-untag",
            icon: "icons/icon16/cancel2.gif",
			tooltip: $T("UnTag"),
			handler: this.editor.unTag,
			scope: this.editor
		},  {
			xtype: "tbbutton",
			id: "btn-attrib",
            icon: "icons/icon16/doc_update.gif",
			tooltip: $T("Attributes"),
			handler: this.editor.showAttributes,
			scope: this.editor
		}, "-", {
			xtype: "tbbutton",
			id: "btn-undo",
            icon: "icons/icon16/undo.gif",
			tooltip: $T("Undo"),
			handler: this.editor.undo,
			scope: this.editor
		}, {
			xtype: "tbbutton",
			id: "btn-redo",
            icon: "icons/icon16/redo.gif",
			tooltip: $T("Redo"),
			handler: this.editor.redo,
			scope: this.editor
        }, {
			xtype: "tbbutton",
			id: "btn-insertHyperlink",
			icon: "images/xmledit/insertlink.gif",
			tooltip: "liens",
			scope: this.editor,
			menu: {
				text: "Insertion/suppression liens",
				items: [ {
					    icon: "images/xmledit/insertlink.gif",
						text: "Hypertexte",
						handler: this.editor.selectURLLink,
						id: "btn-insertHyperlinkU",
						scope: this.editor
					}, {
						icon: "images/xmledit/insertlink.gif",
						text: "Vers un signet",
						handler: this.editor.selectAnchorLink,
						id: "btn-insertHyperlinkA",
						scope: this.editor
					}, {
						icon: "images/xmledit/insertlink.gif",
						text: "Vers pi\350ce jointe du document",
						handler: function(){this.editor.selectFromThumbnails("LINK");}.createDelegate(this),
						id: "btn-insertHyperlinkI",
						scope: this.editor
					},{
						icon: "images/xmledit/insertlink.gif",
						text: "Vers pi\350ce jointe de la biblioth\350que",
						handler: this.editor.selectFromRecordsLINK,
						id: "btn-insertHyperlinkL",
						scope: this.editor
					}, {
						id: "btn-removeLink",
						icon: "icons/icon16/doc_delete.gif",
						text:  $T("Suppression du lien"),
						tooltip: $T("Suppression du lien"),
						handler: this.editor.removeLink,
						scope: this.editor
					}]
				}
		}, {
			xtype: "tbbutton",
            icon: "icons/icon16/anchor.gif",
			tooltip: $T("InsertAnchor"),
			handler: this.editor.insertAnchor,
			scope: this.editor
		}, {
			xtype: "tbbutton",
			icon: "icons/icon16/photo_add.gif",
			tooltip: "Insertion image jointe au document",
		 	scope: this.editor,
			menu: {
				text: $T("Insertion image"),
				items: [ {
						icon: "icons/icon16/photo_add.gif",
						text: "Insertion image de la biblioth\350que",
						handler: this.editor.selectImage,
						scope: this.editor
					}, {
						icon: "icons/icon16/photo_add.gif",
						text: "Insertion image jointe au document",
						handler:  function(){this.editor.selectFromThumbnails("IMG");}.createDelegate(this),
						scope: this.editor
					}]
				}
		}, {
			xtype: "tbbutton",
            icon: "icons/icon16/doc_write.gif",
			tooltip: $T("InsertField"),
			handler: this.editor.insertField,
			scope: this.editor
		}, {
			xtype: "tbbutton",
			id: "btn-execute",
            icon: "icons/icon16/forward2.gif",
			tooltip: $T("Execute"),
			handler: this.editor.execScript,
			scope: this.editor
        }, "-", {
			xtype: "tbbutton",
			icon: "icons/icon16/overview.gif",
			tooltip: $T("Preview"),
		 	scope: this.editor,
			menu: {
				text: $T("Preview"),
				items: [ {
						icon: "icons/icon16/overview.gif",
						text: $T("HTML Preview"),
						handler: this.editor.preview,
						scope: this.editor
				}, {
					icon: "icons/icon16/overview.gif",
					text: $T("PDF Preview"),
					handler: this.editor.previewPDF,
					scope: this.editor
				}, {
					icon: "icons/icon16/overview.gif",
					text: $T("XML Preview"),
					handler: this.editor.previewXML,
					scope: this.editor
					}]
				}
        }, {
			xtype: "tbbutton",
			id: "btn-evaluate",
            icon: "icons/icon16/i_info.gif",
			tooltip: $T("Evaluate"),
			handler: this.editor.evaluate,
			scope: this.editor
		}, "-", {
			xtype: 'combo',
			id: 'versionCmb',
			fieldLabel: 'Version',
			hiddenName: 'ddi_Version',
			emptyText: $T('Select version to highlight'),
			store:
			  new Ext.data.SimpleStore({
				fields: ['version','name'],
				data: [
				  ["1.0","Version 1.0"],[" "," "],["1.1","Version 1.1"]
					  ]
			}), // end of Ext.data.SimpleStore
			displayField: 'name',
			valueField: 'version',
			selectOnFocus: true,
			mode: 'local',
			typeAhead: true,
			editable: false,
			triggerAction: 'all',
			value: '',
			listeners:
			  { select: { fn:function(combo, value)
					{
						$(RootDiv).select("[versionHighLight]").each( function(elt) {
							elt.removeAttribute("versionHighLight");
						});
						var rootElt = $(RootDiv).down("[name]");
						$(RootDiv).select("[xesVersion]").each( function(elt) {
							if (elt != rootElt) {
								var label = ""+elt.getAttribute("xesVersion");
								if ( label == combo.value) {
									elt.setAttribute("versionHighLight", "true");
								}
							}
						});
					}
			  }  }
		}, {
			xtype: "tbbutton",
            icon: "icons/icon16/doc_up.gif",
			tooltip: $T("Increment version"),
			handler: this.editor.incrementVersionNumber,
			scope: this.editor
		}
		];
		try {
			if (typeof(updateToolbar) == "function") {
				vbtn = updateToolbar(vbtn);
			}
		}
		catch(e) {}

		this.buttons = vbtn;

	},

	/**
	 * Create the presentation panel (at the right side of the screen)
	 */
	initPrePanel: function() {
		var toolDiv = this._createPreDiv("toolDiv");
		var ipreDiv = this._createPreDiv("ipreDiv");

		for (eltName in this.editor.dtdElts) {
			if (typeof eltName != "function") {
				var elt = this.editor.dtdElts[eltName];
				if (elt && (elt.type == "ipre" || elt.type == "tool")) {
					var div = document.createElement("div");
					div.setAttribute("name", elt.name);
					div.setAttribute("csNodeName", elt.name);
					$(div).update(elt.desc);
					if (elt.type == "tool") {
						div.setAttribute("onselectstart", "return false");
						toolDiv.appendChild(div);
					} else {
						ipreDiv.appendChild(div);
					}
				}
			}
		}
		this.prePanel.body.dom.appendChild(toolDiv);
		this.prePanel.body.dom.appendChild(ipreDiv);

		this.prePanel.body.dom.appendChild(this._createCopyPasteTA());

		$("toolDiv").up().addClassName("normal");
	},

	_createCopyPasteTA: function(name) {
		var div = document.createElement("div");
		div.id = "DivCopyPaste";
		$(div).addClassName("DivCopyPaste");

		var tlb = document.createElement("div");
		tlb.id = "TlbCopyPaste";
		$(tlb).addClassName("TlbCopyPaste");
		div.appendChild(tlb);

		var cu = document.createElement("img");
		cu.id = "btnCut";
		cu.setAttribute("src", "icons/icon16/cut.gif");
		$(cu).addClassName("imgCopyPaste");
		Event.observe(cu, "click", this.editor.cut.bind(this.editor));
		tlb.appendChild(cu);

		cu = document.createElement("img");
		cu.id = "btnCopy";
		cu.setAttribute("src", "icons/icon16/doc_paste.gif");
		$(cu).addClassName("imgCopyPaste");
		Event.observe(cu, "click", this.editor.copy.bind(this.editor));
		tlb.appendChild(cu);

		cu = document.createElement("img");
		cu.id = "btnPaste";
		cu.setAttribute("src", "icons/icon16/clipboard.gif");
		$(cu).addClassName("imgCopyPaste");
		Event.observe(cu, "click", this.editor.paste.bind(this.editor));
		tlb.appendChild(cu);


		var ta = document.createElement("textarea");
		ta.id = "TACopyPaste";

		$(ta).addClassName("TACopyPaste");
		div.appendChild(ta);

		Event.observe(ta, "click", this.editor.TACopyPasteClicked .bind(this.editor));
		return div;
	},

	_createPreDiv: function(name) {
		var div = document.createElement("div");
		div.id = name;
		div.setAttribute("unselectable", "on");
		div.setAttribute("onselectstart", "return false");
		$(div).addClassName("unselectable");
		Event.observe(div, "click", this.editor.wrapText.bind(this.editor));
		return div;
	},

	/**
	 * Show current element children list
	 */
	showChildren: function(btn, event){
		this.editor.showChildren(event.browserEvent);
	},

	/**
	 * Show current element sibling list
	 */
	showSiblings: function(btn, event){
		this.editor.showSiblings(event.browserEvent);
	},

	/**
	 * Show current element sibling list having the "pre" type
	 */
	showPreSiblings: function(btn, event){
		this.editor.showPreSiblings(event.browserEvent);
	},

	/**
	 * Show Table Cteation Dialog
	 */
	showAddTable: function(btn, event){
		this.editor.showAddTable(event.browserEvent);
	},

	/**
	 * Load the document which id is in the query parameters
	 */
	loadDocument: function(){
		eslog("   load document start");

		$(this.rootDiv).update("");

		if (this.store == "local") {
			if (window.opener.RECORD) {
				this.localField = Assistants.getCurrentField(window);
				this.xml = this.localField.getRealValue();
			} else {
				var of = window.opener.document.querySelector("[csFieldName=" + this.field + "]");
				if (of) {
					this.xml = of.value;
				}
			}
			//as GetRecords encode '&' '"' '<' '>' with corresponding entities
			// we have to dedoe before parsing...
			eslog("   xml retrieved as string from opener");
			if (!this.xml) {
				this.xml = "<" + es.params.root + " xesVersion=\"\" />";
			}
			if (this.xml) {
				var xmlDoc = es.xml.Util.xmlToDoc(this.xml);
				eslog("   xml converted to DOM doc");
				if (es.params.format == "normal") {
					xmlDoc = this.editor.prepTables(xmlDoc);
				}
				es.xml.Util.applyXSL(xmlDoc, es.params.xsl, $(this.rootDiv));
				eslog("   xsl applied ");
				eslog("   delaying javascript");
				loadingInProgress = this;
				eslog("   javascript started");
				loadingInProgress.editor.makeEditable();
				loadingInProgress.editor.incrementRootVersion();
				eslog("   js rootVersion applied");
				loadingInProgress.editor.calcDTD();
				eslog("   js structure vérification applied");
				eslog("LOADED");
				loadingInProgress = null;
			}
		} else if (this.store == "db" && this.table) {
			if (!this.field) {
				alert($T("MandatoryFieldName"));
				return;
			}
			if (!this.key) {
				alert($T("MandatoryRecordKey"));
				return;
			}
			var params = "DataFlow=apps/xes/flows/xmlFromField.dfl&DBName=" + (this.db || "") +
				"&TableName=" + this.table + "&FieldName=" + this.field + "&Key=" + this.key;
			var me = this;
			new Ajax.Request("Exec", {parameters: params, onComplete: function(resp){
				eslog("   xml retrieved from DB with Ajax request");
					me.resp = resp;
					me.applyXSL(true);
				}
			});
		} else if (this.store == "fs") {
			if (this.path) {
				var params = "DataFlow=apps/xes/flows/xmlFromFile.dfl&Path=" + (this.path);
				var me = this;
				new Ajax.Request("Exec", {parameters: params, onComplete: function(resp) {
					eslog("   xml retrieved from FS with Ajax request");
						me.resp = resp;
						var isr = me.isSameRoot();
						if (!isr.resp) {
							var q = window.location.search.toQueryParams();
							q.Root = isr.root;
							q.Store = "fs";
							q.Path = me.path;
							var url = "ShowPage?" + Object.toQueryString(q);
							window.open(url, "_self");
						} else {
							me.applyXSL();
						}
						//VERSION
						me.editor.incrementRootVersion();
						eslog("   js rootVersion applied");
						me.editor.calcDTD();
						eslog("   js structure vérification applied");
						eslog("LOADED");

					}
				});
			} else {
				if (es.params.root) {
					this.editor.createStruct();
				}
			}

		}
	},

	/**
	 * Load XPath filters
	 */
	loadFilters: function() {
		if (es.params.root) {
			var url = "apps/xes/conf/xml-filters/" + es.params.root + ".xml";
			new Ajax.Request(url, {onComplete: function(resp) {
				this.filtersDoc = resp.responseXML;
			}.bind(this)})
		}
	},

	/**
	 * Check if the document and the dtd roots are the same
	 * return	{
	 * 	 resp: true/false
	 *   root: the document root
	 * }
	 */
	isSameRoot: function() {
		var retValue = true;
		var docRoot = "";
		var node = this.resp.responseXML.firstChild;
		if (node && node.nodeType == 8) {
			var q = node.nodeValue.toQueryParams();
			if (q.Root && q.Root != es.params.root) {
				retValue = false;
				docRoot = q.Root;
			}
		}
		return {resp: retValue, root: docRoot};
	},

	/**
	 * Apply the current xsl on the xml resturned by the server in an ajax response
	 */
	applyXSL: function(procVersion) {
		var xmlDoc;


		// test aussi responseXML si nouveau document
		if (this.resp.responseText &&  this.resp.responseXML) {
			xmlDoc = this.resp.responseXML;
	 	} else {
			xmlDoc = es.xml.Util.xmlToDoc("<" + es.params.root + " xesVersion=\"\" />");
		}

        if (!xmlDoc.documentElement) {
             var pos = this.resp.responseText.indexOf("<"+es.params.root);
             if (pos >= 0) {
				var tttxt = this.resp.responseText.substring(pos);
				xmlDoc = es.xml.Util.xmlToDoc(tttxt);
             }
             else {
			xmlDoc = es.xml.Util.xmlToDoc("<" + es.params.root + " xesVersion=\"\" />");
             }
        }

		if (es.params.format == "normal") {
			xmlDoc = this.editor.prepTables(xmlDoc);
		}
		es.xml.Util.applyXSL(xmlDoc, es.params.xsl, $(this.rootDiv));
		eslog("   xsl applied ");
		eslog("   delaying javascript");
		loadingInProgress = this;
/* uncomment this bloc to display blocking message
		Ext.MessageBox.show({
			msg: 'working',
			progressText: 'please wait...',
			width:300,
			wait:true,
			waitConfig: {interval:200}
		});
*/
		setTimeout(function() {
			eslog("   javascript started");
			loadingInProgress.editor.makeEditable();
			if (procVersion) {
				loadingInProgress.editor.incrementRootVersion();
				eslog("   js rootVersion applied");
				loadingInProgress.editor.calcDTD();
				eslog("   js structure vérification applied");
				eslog("LOADED");
				/* uncomment this bloc to display blocking message
				Ext.MessageBox.hide();
				*/
				loadingInProgress = null;
			}
		}, 10);
	},

	// private
	setClassName: function(name) {
		this.rootDiv.removeClassName("normal");
		this.rootDiv.removeClassName("xml");
		this.rootDiv.removeClassName("forms");
		$(this.rootDiv).addClassName(name);
	},

	/**
	 * Use another view format
	 * @param name	The format name (xml, forms, normal, etc.)
	 */
	toFormat: function(name) {
		es.params.format = name;
		var xml = this.editor.getXmlContent();
		this.setClassName(name);
		es.params.xsl = es.params.xsls[name];
		if (xml) {
			var xmlDoc = es.xml.Util.xmlToDoc(xml);
			if (name == "normal") {
				xmlDoc = this.editor.prepTables(xmlDoc);
			}
			this.rootDiv.update("");
			es.xml.Util.applyXSL(xmlDoc, es.params.xsl, $(this.rootDiv));
			this.editor.makeEditable();
		}
	},

	toNormalFormat: function() {
		this.toFormat("normal");
	},


	toXmlFormat: function() {
		this.toFormat("xml");
	},

	toFormFormat: function() {
		this.toFormat("forms");
	},

	/**
	 * Show and xml document as an html table
	 * @param xmlDoc	The xml document
	 */
	docToTable: function(xmlDoc) {
		var rootElt = xmlDoc.documentElement;
		var a = [];
		a.push('<table name="' + rootElt.nodeName + '" csNodeName="' + rootElt.nodeName + '">');
		var rowNbr = rootElt.childNodes.length;
		for (var i = 0; i < rowNbr; i++) {
			var row = rootElt.childNodes[i];
			a.push('<tr name="' + row.nodeName + '" csNodeName="' + row.nodeName + '">');
			var colNbr = row.childNodes.length;
			for (var j = 0; j < colNbr; j++) {
				var col = row.childNodes[j];
				a.push('<td csNodeName="' + row.nodeName + '">');
				a.push('<div name="' + col.nodeName + '">' + col.nodeValue + '</div>');
				a.push('</td>');
			}
			a.push('</tr>');
		}
		a.push('</table>');
		this.rootDiv.update(a.join(""));
		this.editor.makeEditable();
	},

	/**
	 * Initialize the editing area
	 */
	newDocument: function() {
		$(this.rootDiv).update("");
	},

	/**
	 * Show the window which allows the user to select a document to open
	 */
	openDocument: function() {
		var url = "ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&OpenerField=file-path&AccessMode=open&NextAction=window.opener.es.xml.obj.openFile()";
		window.open(url, "_blank", "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
	},

	/**
	 * Open the selected file
	 */
	openFile: function() {
		this.path = $F("file-path");
		if (this.path) {
			this.store = "fs";
			this.loadDocument();
		}
	},

	/**
	 * Save the current xml document
	 */
	saveDocument: function() {


		logStart = null;
		eslog("Saving");
		this.editor.saving = true;
		var xml = this.editor.getXmlContent();
		xml = xml.replace(/[\u2018\u2019\u201A]/g, "\'");
		var self = this.editor;
		if (this.store == "local") {
			if (window.opener.RECORD) {
				this.localField.setRealValue(xml);
				this.localField.setVisibleValue(xml);
				this.localField.changeField();
			} else {
				var of = window.opener.document.querySelector("[csFieldName=" + this.field + "]");
				if (of) {
					of.value = xml;
				}
			}
			window.close();
		} else if (this.store == "db") {
			var myVar = encodeURIComponent(xml);
			eslog("encodeURIComponent done")
			var url = "Exec?DataFlow=apps/xes/flows/xmlToField.dfl&DBName=#{db}&TableName=#{table}&FieldName=#{field}&Key=#{key}".interpolate(es.params);
			new Ajax.Request(url, {postBody: "xml=" + myVar, onComplete: function(resp) {
    				eslog("SAVED (" + myVar.length + ")");
					var text = resp.responseText;
					if (text != "ok") {
						var mess = text;
						if (text.indexOf('html') > 0) {
							var pos = text.indexOf('<font>');
							if (pos > 0) {
								var mess = text.substr(pos+6);
								pos = mess.indexOf('</font>');
								if (pos > 0) {
									mess = mess.substr(0,pos);
								}
							}
						}
						alert(mess);
					}
					else {
						alert("Opération effectuée avec succès");
						self.clearUndoRedo();
						self.selectElt(self.sel);
					}
				}
			});
	 	} else {
			var url = "Exec?DataFlow=apps/xes/flows/xmlToFile.dfl&Path=" + this.path;
			new Ajax.Request(url, {postBody: "xml=" + encodeURIComponent(xml), onComplete: function(resp) {
					eslog("SAVED (" + myVar.length + ")");
					var text = resp.responseText;
					if (text != "ok") {
						var mess = text;
						if (text.indexOf('html') > 0) {
							var pos = text.indexOf('<font>');
							if (pos > 0) {
								var mess = text.substr(pos+6);
								pos = mess.indexOf('</font>');
								if (pos > 0) {
									mess = mess.substr(0,pos);
								}
							}
						}
						alert(mess);
					}
					else {
						alert("Opération effectuée avec succès");
						self.clearUndoRedo();
						self.selectElt(self.sel);
					}
				}
			});
	 	}
		//VERSION
		this.editor.incrementRootVersion();
		this.editor.saving = false;
	},

	/**
	 * Show the save as window, and allow the user to select the foler and enter the file name
	 */
	saveDocumentAs: function() {
		var url = "ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&OpenerField=file-path&AccessMode=save&NextAction=window.opener.es.xml.obj.saveFile()";
		window.open(url, "_blank", "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
	},

	/**
	 * Save the xml document in the selected file
	 */
	saveFile: function() {
		this.path = $F("file-path");
		if (this.path) {
			this.editor.saving = true;
			var xml = this.editor.getXmlContent();
			var url = "Exec?DataFlow=apps/xes/flows/xmlToFile.dfl&Path=" + this.path;
			new Ajax.Request(url, {postBody: "xml=" + encodeURIComponent(xml)});
			this.editor.saving = false;
		}
	},

	/**
	 * close the window
	 */
	exit: function() {
		window.close();
	}
});

/**
 * Create the editor object
 */
es.xml.editor = Class.create({
	initialize: function(name, options){
		this.edDiv = document.createElement("div");
		this.edDiv.setAttribute("contentEditable", "true");
		this.iTab = 0;
		this.sel = null;
		this.selArray = [];
		this.undoArray = [];
		this.redoArray = [];
		this.activeStyles = [];
		this.dtdElts = {};
		this.modif = false;
		this.processEnter = 'no';

		this.prepDTD();
	},

	/**
	 * Set the root div object
	 */
	setRootDiv: function(rootDiv){
		this.rootDiv = rootDiv;
		RootDiv = rootDiv;

		var eventCanceler = function(event) { Event.stop(event); }
		Event.observe(this.rootDiv, "click", this.edClick.bind(this));
		Event.observe(document.body, "keydown", this.edKeyDown.bind(this));
		Event.observe(document.body, "keyup", this.edKeyUp.bind(this));
		Event.observe(this.rootDiv, "mouseup", this.edMouseUp.bind(this));
		Event.observe(this.rootDiv, "mousedown", this.edMouseDown.bind(this));
		Event.observe(this.rootDiv, "dblclick", this.insertField.bind(this));
		Event.observe(this.rootDiv, "drag",      this.eventCanceler.bind(this));
		Event.observe(this.rootDiv, "dragstart",  this.eventCanceler.bind(this));
		//Event.observe(this.rootDiv, "selectstart",this.eventCanceler.bind(this));
	},

	/**
	 * Set the status div object
	 */
	setStatusDiv: function(statusDiv){
		this.statusDiv = statusDiv;
	},

	/**
	 * Prepare the DTD
	 */
	prepDTD: function(){
		var me = this;
	  	 $("csXmlElt").immediateDescendants().each(function(div){
			var elt = {
				root: div.getAttribute("_root"),
				name: div.getAttribute("_name"),
				desc: div.getAttribute("_desc"),
				type: div.getAttribute("_type"),
				selType: div.getAttribute("_seltype"),
				children: div.getAttribute("_children"),
				edit: div.getAttribute("_edit"),
				attrib: div.getAttribute("_attrib"),
				style: div.down("[_fn=STYLE]").innerHTML,
				html: div.down("[_fn=HTML]").innerHTML.unescapeHTML(),
				action: div.down("[_fn=ACTION]").innerHTML,
				control: div.down("[_fn=CONTROL]").innerHTML,
				title: div.down("[_fn=TITLE]").innerHTML
			};
			me.dtdElts[elt.name] = elt;
		});
		for (key in this.dtdElts) {
			var de = this.dtdElts[key];
			if (de.selType == "table") {
				var c = de.children.split(",");
				if (c.length == 1) {
	 				var deChild = this.dtdElts[this._cleanName(c[0])];
	 				deChild.selType = "seq";
				}
			}
		}

	},



	/**
	   * check the DTD for elements and attributes not yet delcared in CSXMLELT table
	   */
	  calcDTD: function() {
	    if (!es.params.root) {
	      es.params.root = prompt($T("Root Name")) || "default";
	    }
	    this.prepXmlAttributes();
	    var missingName ="";
	    try {
	      this.rootDiv.select("[csNodeName]").each(function (node) {
	        if (!node.getAttribute("attName")) {
	          var name = node.getAttribute("csNodeName");
	          if ((name != "table") && (name != "tr") && (name != "td") && (name != "p")) {
	                 var dtdElt = this.dtdElts[name];
	              if (dtdElt == null) {
	                missingName = name;
	                throw name;
	              }
	          }
	        }
	      }.bind(this));
	    }
	    catch(e) {
	      var mss = "undefined node in CSXMLELT found\r\n\r\n      " + missingName + "\r\n\r\n rebuilt DTD declaration from current document (may takes a long time...) ";
	      if (confirm(mss)) {
	        computeDTD();
	      }
	    }
	  },

	  /**
	   * Calculate and set the DTD from entered elements and attributes when the root is not yet delcared in CSXMLELT table
	   */
	  computeDTD: function() {
	    if (!es.params.root) {
	      es.params.root = prompt($T("Root Name")) || "default";
	    }
	    this.rootDiv.select("[csNodeName]").each(function (node) {
	      if (!node.getAttribute("attName")) {
	        var name = node.getAttribute("csNodeName");
	        var par = node.up("[csNodeName]");
	        if (par) {
	          var parName = par.getAttribute("csNodeName");
	          var dtdElt = this.getDTDElt(parName);
	        }
	        var  dtdElt = this.getDTDElt(name);
	        if (this.designMode) {
	          dtdElt.style = node.style.cssText;
	        }
	        if (node._atts) {
	          for (key in node._atts) {
	            dtdElt.attrib = dtdElt.attrib.addListValue(key);
	          }
	        }
	      }
	    }.bind(this));
	    this.rootDiv.select("[contentEditable]").each(function (node) {
	      if (!node.getAttribute("attName")) {
	        var name = node.getAttribute("name");
	        var isLabel = node.getAttribute("_label");
	        if (name && !isLabel) {
	          var dtdElt = this.getDTDElt(name);
	          dtdElt.edit = "true";
	          if (this.designMode) {
	            dtdElt.style = node.style.cssText;
	          }
	        } else if (isLabel) {
	          if (!name) {
	            var elt = node.up("[csNodeName]");
	            name = elt.getAttribute("csNodeName");
	          }
	          if (name) {
	            var dtdElt = this.getDTDElt(name);
	            dtdElt.desc = dtdElt.title = node.innerHTML.stripTags();
	          }
	        }
	      }
	    }.bind(this));
	  },

	/**
	 * Get an element description from the DTD if it is present, otherwise create an element with some default values
	 * @return 	The read or created element
	 */
	getDTDElt: function(name) {
		var dtdElt = this.dtdElts[name];
		if (!dtdElt) {
			dtdElt = {root: es.params.root, name: name, desc: name, type: "elt", selType: "", children: "", edit: "", attrib: "",
				style: "", html: "", action: "", control: "", title: name};
			this.dtdElts[name] = dtdElt;
		}
		if (!dtdElt.root && es.params.root) {
			dtdElt.root = es.params.root;
		}
		return dtdElt;
	},

	/**
	 * Make and element and its sub elements to be editable, if applicable
	 */
	makeEditable: function(root, withLabels){
		var rootElt = this.rootDiv || root;
		var me = this;

		$(rootElt).select("[_label]").each(function(elt) {
			var name = elt.getAttribute("_label");
			var dtdElt = this.getDTDElt(name);
			elt.update(dtdElt.desc);
			if (elt.getAttribute("_attrib")) {
				dtdElt.type = "attrib";
			}
			if (withLabels) {
				elt.setAttribute("contentEditable", "true");
			}


		}.bind(this));
		if (Prototype.Browser.Gecko) {
			$(rootElt).select("[csHtml=true]").each(function(div) {
				div.innerHTML = div.textContent;
			});
		}
	},
   incrementVersionNumber : function() {
   		var This = this;
		var rootElt = $(this.rootDiv).down("[name]");
		if (rootElt) {
			var nextv = 1;
			var v = rootElt.getAttribute("xesVersion");
			if (v) {
				nextv = parseInt(v);
				nextv += 1;
			}
			nextv = nextv + ".0";
			Ext.Msg.confirm($T("Set version to ") + nextv, $T("Confirm you want to set version to ") + nextv , function(btn, text){
				  if (btn == 'yes'){
					rootElt.removeAttribute("xesVersion");
					rootElt.setAttribute("xesVersion", nextv );
					es.params.version = nextv;
					This.versionList.push(nextv);
					This.refreshComboVersion();
				  }
			});
		};
	},

	// private
	incrementRootVersion: function(){
		var rootElt = $(this.rootDiv).down("[name]");
		var nextVersion = "";

		if (loadingInProgress != null) {
			var nextVersion = $(rootElt).getAttribute("nextXesVersion");
			if (!nextVersion) {
				nextVersion = "1.0"
			}
			var versionsList = $(rootElt).getAttribute("xesVersionList");
			if (!versionsList) {
				versionsList = ""
			}
			this.versionList = versionsList.split(',');
		}
		else {
			var maxver = 1;
			var maxsubver = 0;
			var tab = es.params.version.split('.');
			if ( tab.length > 0 ) {
				var mver = tab[tab.length-1].split('.');
				if (mver.length > 0) {
					maxver  = parseInt(mver[0]);
				}
				if (mver.length > 1) {
					maxsubver  = parseInt(mver[1]);
				}
			}
			maxsubver++;
			nextVersion = maxver +"." + maxsubver;
		}
		$(rootElt).removeAttribute("xesVersion");
		$(rootElt).setAttribute("xesVersion", nextVersion);
		es.params.version = nextVersion;
		this.versionList.push(nextVersion);

		this.refreshComboVersion();
	},
 // private
	getVersionsList: function (rootElt){
		return this.versionList;
	},

	refreshComboVersion : function() {
		var newdata = new Array();
		var curv = "";

		for (var i =0;i < this.versionList.length; i++) {
			var newvalue = new Array();
			if (this.versionList[i] != curv) {
				curv = this.versionList[i];
				newvalue.push(curv);
				newvalue.push($T("Version") + " " + curv);
				newdata.push(newvalue);
			}
		}
		var combo = Ext.getCmp('versionCmb');
		combo.clearValue();
		combo.store.loadData( newdata);
	},

	// private
	getXmlEltName: function(elt){


		var name = elt.getAttribute("name");
		if (!name) {
			name = elt.getAttribute("csNodeName");
		}

		return name;
	},

	/**
	 * Get an xml level element from the selected html element
	 * @return 	An element
	 */
	getElt: function(elt) {
		if (!elt) return null;
		if (elt && !elt.getAttribute("csNodeName")) {
			elt = $(elt).up("div[csNodeName]");
		}
		if (!elt) {
			elt = this.rootDiv;
		}
		return elt;
	},

	/**
	 * This method is called when the user selects an element. It may be called programatically also.
	 * It does many actions related to this selection
	 */
	selectElt: function(e){
		var elt = this.getElt(e);
		if (!elt) return;

		this.clearSelArray();
		this.sel = elt;


		Element.addClassName(elt, "selected");


		this.selArray.push(elt);


		var name = this.getXmlEltName(elt);
		var dtdElt = this.dtdElts[name];
		this.dtdElt = dtdElt;

		//autoriser le focus sur des zones non éditables telles que les images
		//if (this.sel.contentEditable) {
		this.sel.focus();
		//}

		// Manage buttons & attributes visibility
		if (dtdElt) {
			if (dtdElt.control.startsWith("js:")) {
				if (Ext.getCmp("btn-execute")) Ext.getCmp("btn-execute").enable();
			} else {
				if (Ext.getCmp("btn-execute")) Ext.getCmp("btn-execute").disable();
			}
			if (dtdElt.attrib) {
				Ext.getCmp("btn-attrib").enable();
			} else {
				Ext.getCmp("btn-attrib").disable();
			}
			if (dtdElt.type == "tool" || dtdElt.type == "ipre") {
				Ext.getCmp("btn-untag").enable();
			} else {
				Ext.getCmp("btn-untag").disable();
			}
			if (dtdElt.type == "pre") {
				Ext.getCmp("btn-replace").enable();
			} else {
				Ext.getCmp("btn-replace").disable();
			}
			// gestion des liens
			Ext.getCmp("btn-removeLink").disable();
			if (dtdElt.name == "ILELT") {
				if (elt.getAttribute("csHLink") || elt.getAttribute("csImgLink")){
					Ext.getCmp("btn-removeLink").enable();
				}
			}
		}


		if (this.undoArray.length > 0) {
			Ext.getCmp("btn-undo").enable();
		}
		else {
			Ext.getCmp("btn-undo").disable();
		}

		if (this.redoArray.length > 0) {
			Ext.getCmp("btn-redo").enable();
		}
		else {
			Ext.getCmp("btn-redo").disable();
		}

		//  Gestion de la mise en évidence de la barre droite des éléments "tool"
		$("toolDiv").select("div.active").concat($("ipreDiv")).each(function (as) {
			as.removeClassName("active");
		});
		this.activeStyles.clear();

		var toolPre = $("toolDiv").up();
		var a = [];
		[elt].concat(elt.ancestors()).each(function(xmlElt){
			if (xmlElt.getAttribute("name")) {
				var name = this.getXmlEltName(xmlElt);
				a.push(name);
				var dtdElt = this.dtdElts[name];
				if (dtdElt && (dtdElt.type == "tool" || dtdElt.type == "ipre" )) {
					var tool = toolPre.down("[name=" + name + "]");
					$(tool).addClassName("active");
					this.activeStyles.push(tool);
				}
			}
		}.bind(this));

		$(this.statusDiv).update(a.reverse().join("/") + (dtdElt ? " - " + dtdElt.desc : ""));
	},

	/**
	 * Get the selected element value
	 * @return		The element content string
	 */
	getSelValue: function() {
        var sel = this.searchContentEditable(this.sel);
        var value;
        if (sel) {
            value = sel.innerHTML;
        }
        return value;
    },

    /**
     * Set the selected element value
     */
    setSelValue: function(value) {
        var sel = this.searchContentEditable(this.sel);
        
        
        if (sel) {
            sel.update(value);
        }
    },
    
    searchContentEditable: function(elt) {
        var sel = undefined;
        if( elt.getAttribute("contentEditable")) {
            sel = elt;
        }
        else {
            var elts = $(elt).descendants();
            for (var i=0; i<elts.length; i++) {
                sel = this.searchContentEditable(elts[i]);
                if (sel) {
                    break;
                }
            }
        }
        return sel;
    },

	/**
	 * Clear the selection array
	 */
	clearSelArray: function(){
		this.selArray.each(function(elt){
			Element.removeClassName(elt, "selected");
		});
		this.selArray.clear();
	},


	getCaretPosition: function(oField) {

		// Initialize
		var iCaretPos = -9999;

		// IE Support
		if (document.selection) {

			// Set focus on the element
			oField.focus ();

			// To get cursor position, get empty selection range
			var oSel = document.selection.createRange ();

			// Move selection start to 0 position
			oSel.moveStart ('character', -oField.innerHTML.length);

			// The caret position is selection length
			iCaretPos = oSel.text.length;
		}

		if (window.getSelection()) {
			selection=window.getSelection();
			var range=selection.getRangeAt(0);
			iCaretPos = range.startOffset;
			if (range.endOffset == oField.innerHTML.length) {
				iCaretPos = -1;
			}

		}

		// Return results
		return (iCaretPos);
	},




	/**
	 * Process the keydown event
	 * @param event		The event object
	 */
	edKeyDown: function(event){
		if (this.win && !this.win.hidden) return;
		var e = event || window.event;
		var div = $(Event.element(e));
		var elt = div;

		if (div.id == "TACopyPaste") {
			return;
		}

		if (loadingInProgress != null) {
			Event.stop(event);
			return;
		}
		//VERSION
		if (elt) {
			this.editElt = elt;
			this.editVal = elt.innerHTML;
		}

		// save //TODO à finaliser
		if (e.keyCode == 83 && e.ctrlKey) {
			Event.stop(event);
		}

		//ctrl+shift+F12 affiche le log de chargement
		if (e.keyCode == 123) {
			if (e.ctrlKey  && e.shiftKey) {
				alert(geteslog());
				Event.stop(event);
				return;
			}
		}



		//backspace
		if (e.keyCode == 8) {
			var tagname = elt.getAttribute("name");
			if(tagname == 'PAR') {
				var val = elt.innerHTML.trim();
				val = val.replace(/&nbsp;/gi,"");
				if (val == "") {
					// il ne reste qu'un espace
					var candelete = false;
					var focusto = null;
					if (elt.previousSibling) {
						if (elt.previousSibling.getAttribute("name") == 'PAR') {
							candelete = true;
							focusto = elt.previousSibling;
						}
					}
					if (candelete) {
						elt.parentNode.removeChild(elt);
						this.selectElt(focusto);
					}
					Event.stop(event);
					return false;
				}
				else if (this.getCaretPosition(this.sel) == 0){
					var canconcat = false;
					var focusto = null;
					if (elt.previousSibling) {
						if (elt.previousSibling.getAttribute("name") == 'PAR') {
							canconcat = true;
							focusto = elt.previousSibling;
						}
					}
					if (canconcat) {
						var ht = elt.innerHTML;
						var htP = elt.previousSibling.innerHTML;
						elt.previousSibling.innerHTML = htP+ht;
						elt.parentNode.removeChild(elt);
						this.selectElt(focusto);
					}
					Event.stop(event);
					return false;
				}
			}
		}

		// empêcher les copier/coller systeme.
		// empêcher les copier/coller systeme.
		// empêcher les copier/coller systeme.
		if(e.keyCode == 45) {// touch INS
			if(event.ctrlKey) { //Touche Ctrl enfoncée
				// copier
				Event.stop(e);
				Event.stop(event);
		        	return false;
			}
			if(event.shiftKey) { //Touche Ctrl enfoncée
				// coller
				Event.stop(e);
				Event.stop(event);
		        	return false;
			}
		}
		if(event.ctrlKey) { //Touche Ctrl enfoncée
			//Touche c ou C enfoncée
			if((e.keyCode == 67) || (e.keyCode == 99)) {
				Event.stop(e);
			Event.stop(event);
	        	return false;
			}
			//Touche v ou V enfoncée
			if((e.keyCode == 86) || (e.keyCode == 118)) {
				Event.stop(e);
			Event.stop(event);
	        	return false;
			}
		}
		// empêcher les copier/coller systeme.
		// empêcher les copier/coller systeme.
		// empêcher les copier/coller systeme.

		// new line in tables
		if (e.keyCode == Event.KEY_TAB && !e.shiftKey) {
			var td = elt.up("td");
			if (td) {
				var tr = td.up("tr");
				var table = tr.up("table");
				if (table.getAttribute("xesEdition") == 'true') {
					if (td.next() && !td.next().next() && !tr.next()) {
						_TableInsertRow(elt);
						$(tr).select("[name=td]").each(function (ellt) {
							var par = ellt.down("[name=PAR]");
							if (par) {
								par.innerHTML = "";
								while (par.nextSibling) {
									par.parentNode.removeChild(par.nextSibling);
								}
							}
						});
						this.selectElt(tr.down("[name=PAR]"));
						Event.stop(event);
						return false;
					}
				}
				else {
					if (!td.next() && !tr.next()) {
						var name = tr.getAttribute("csNodeName");
						if (name) {
							this.appendElement(name, tr.up("[csNodeName]"));
							Event.stop(event);
						}
					}
				}
			}
		}


		// traitement de la touche entree
		if (e.keyCode == Event.KEY_RETURN && !e.shiftKey && !elt.getAttribute("attName")) {
			this.prepUndo();

			this.processEnter = 'no';

			if (document.selection) {// sur quel type de noeud sommes nous ?
				myelt=elt;
			} else if (window.getSelection()) {
				selection=window.getSelection();
				myelt=selection.anchorNode;
			}
			// verifie que le noeud autorise le retour chariot

			var updMess = "";
			if (myelt) {
				if (myelt.nodeType) {
					updMess = myelt.nodeType+" / "+myelt.toString();
				}
			}
			$(this.statusDiv).update(updMess);


			if ( (myelt.nodeType == Node.TEXT_NODE || (myelt.getAttribute("contentEditable") == "true")
				|| ( myelt.nodeType == Node.ELEMENT_NODE && (myelt.getAttribute("name")=='PAR' || myelt.getAttribute("name")=='LISTITEM' )))
				&& ( this.sel.getAttribute("name")!='ILELT')

			) {
				// continue
			}else{
				e.stopPropagation()
				Event.stopObserving(document.body, "keydown")
				alert("Selection incorrecte !");

				Event.observe(document.body, "keydown", this.edKeyDown.bind(this));

				return;
			}

			this.processEnter = 'yes';

			return;
		}

		// traitement de la touche d'echappement pour selectionner le niveau pere
		if (e.keyCode == Event.KEY_ESC) {
			var vBlock = this.hideAllMenus();
			if (!vBlock) {
				this.selectElt(this.sel.up("[name]"));
			}
		}

		if (e.keyCode == Event.KEY_UP && e.ctrlKey) {
			this.selectElt(this.sel.previous());
			this.focusOnSel();
		}

		if (e.keyCode == Event.KEY_DOWN && e.ctrlKey) {
			this.selectElt(this.sel.next());
			this.focusOnSel();
		}

		// not F5
		if (e.keyCode != 116) {
			this.modif = true;
		}
	},

	/**
	 * Process the keydown event
	 * @param event		The event object
	 */
	edKeyUp: function(event){

		if (loadingInProgress != null) {
			Event.stop(event);
			return;
		}

		if (this.win && !this.win.hidden) return;
		var e = event || window.event;
		var div = $(Event.element(e));
		var elt = div;
		Event.stop(event);



		if (div.id == "TACopyPaste") {
			return;
		}


		//VERSION
		if (this.editElt) {
			if (this.editElt.innerHTML != this.editVal) {
				markElementWithVersion(this.editElt);
			}
			this.editElt = null;
		}

		if (e.keyCode == Event.KEY_RETURN && this.processEnter == 'yes') {

			this.processEnter='no';
			while (elt.getAttribute("name")!=this.sel.getAttribute("name")){
				if (this.sel.nodeType == Node.ELEMENT_NODE){
					name = this.getXmlEltName(this.sel);
					dtdElt = this.dtdElts[name];
					if (dtdElt.type == "tool" || dtdElt.type == "ipre") {
						this.unTag();
					}else{
						break;
					}
				}
			}


			var newElt = this.splitOnLineBreaks(div, true);

			//VERSION
			var up  = newElt.up("[csNodeName]");
			if (up) {
				markElementWithVersion(up);
			}

		}

		// F7
		if (e.keyCode == 118) {
			var xml = this.showXmlContent();
			alert(xml);
		}

		// F8
		if (e.keyCode == 119) {
			alert(this.rootDiv.innerHTML);
		}
		// F9
		if (e.keyCode == 120) {
			alert(this.sel.innerHTML);
		}

		// F10
		if (e.keyCode == 121) {
			this.insertAnchor();
		}

		if (e.keyCode == Event.KEY_TAB) {
			if (elt) {
				this.selectElt(elt);
			}
		}

		// ctrl + del : Delete node
		if (e.keyCode == Event.KEY_DELETE && e.ctrlKey) {
			if (elt) {
				this.prepUndo();
				var next = elt.next();
				elt.remove();
				this.selectElt(next);
				//VERSION
				markElementWithVersion(this.sel);
			}
		}

		// ctrl + c : Copy
		if (((e.keyCode == 67) || (e.keyCode == 99)) && event.ctrlKey) {
			// utilisation std du copy paste firefox
			this.copy();
			//VERSION
			markElementWithVersion(this.sel);
		}
		// ctrl + v : Paste
		if (((e.keyCode == 86) || (e.keyCode == 118)) && event.ctrlKey) {
			// utilisation std du copy paste firefox
			this.paste();
			//VERSION
			markElementWithVersion(this.sel);
		}
		if(e.keyCode == 45) {// touch INS
			if(event.ctrlKey) { //Touche Ctrl enfoncée
				// copier
				this.copy();
				//VERSION
				markElementWithVersion(this.sel);
			}
			if(event.shiftKey) { //Touche Ctrl enfoncée
				// coller
				this.paste();
				//VERSION
				markElementWithVersion(this.sel);
			}
		}
	},


	splitOnLineBreaks: function(div, justFirstCR) {
		var ttext=div.innerHTML;

		if (justFirstCR) {
			if ((ttext.indexOf("<p>") == 0) && (ttext.lastIndexOf("</p>") == (ttext.length - 4))) {
				//IE 9 add lots of <p> around innerTags
				//lets cut all them
				ttext  = ttext.substring(3, ttext.length - 4);
				ttext  = ttext.replace(/<p></g, "<");
				ttext  = ttext.replace(/<p>/, "\n");
				ttext  = ttext.replace(/<p>/g, "");
			}
		}
		ttext  = ttext.replace(/<\/p>/g, "");
		ttext  = ttext.replace(/<\/P>/g, "");

		var brks = ['<br>','\n','<p>','<P>'];
		var lastN = null;

		for(var u = 0; u < brks.length;u++) {
			var brk = brks[u];
			var parts = ttext.split(brk);
			var curN = this.sel;
			if (parts && parts.length > 1) {
				for(var v = parts.length - 1; v >= 0;v--) {
					if (v == 0) {
						var txt = parts[v];
						if (txt.length == 0) {
							txt = "&nbsp;";
						}
						curN.innerHTML = txt;
					}
					else {
						var newElt = $(curN.cloneNode(true));
						var txt = parts[v];
						if (txt.length == 0) {
							txt = "&nbsp;";
						}
						newElt.innerHTML=txt;
						curN.insert({
							after: newElt
						});
						this.selectElt(newElt);
						Field.activate(newElt);
						if (lastN == null) {
							lastN = newElt;
						}
					}
				}
			}
		}
		if (lastN != null) {
			this.selectElt(lastN);
			Field.activate(lastN);
		}
		else {
			lastN = div;
		}

    return lastN;
	},



	eventCanceler : function(event) {
		Event.stop(event);
	},
	/**
	 * Focus the selected element
	 */
	focusOnSel: function() {
		var sel = this.sel;
		if (!sel.getAttribute("contentEditable")) {
			sel = $(sel).down("[contentEditable]");
		}
		if (sel) {
			sel.focus();
		}
	},

	/**
	 * Process the click event
	 * @param event		The event object
	 */
	edClick: function(event){
		var elt = Event.element(event);
		if (elt.getAttribute("_fold") && !elt.getAttribute("contentEditable")) {
			this.fold(event);
		} else {
			this.selectElt(elt);
		}

	},

	/**
	 * Process the mouseup event
	 * @param event		The event object
	 */
	edMouseUp: function(event) {
		this._prepRange(event);
	},

	edMouseDown: function(event) {
	},
	// not used now
	hideAllMenus: function() {
		return false;
	},

	/**
	 * Fold and unfold blocks
	 * @param event		The event object
	 */
	fold: function(event) {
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
	},


	selectFromThumbnails : function( action ) {

		//selection d'une PJ dans le document
		// action = "IMG" pour inserer une image
		// action = "LINK" pour inserer un lien vers la PJ

		var elt = $(this.sel);

		if (!elt || !elt.getAttribute("contentEditable")){
			alert ("Veuillez vous positionner dans\n une zone éditable du document !");
			return;
		}

		this.modif = true;

		var url;
		// cas insertion des images en piece jointe du document
		url = 'Doc?Action=SearchFromRecord&usercode=admin'
			+'&CategoryFilter='
			+'&DBName='+es.params.db
			+'&TableName='+es.params.table
			+'&Code='+es.params.key
			+'&HideToolBar='
			+'&Template=./apps/xes/templates/LinkThumbnails.htm'
			+'&ContextParams=OpenerAction='+action;

		if (es.params.imagePath != "") url += '&path=' + es.params.imagePath;
		this.FileSelWin = window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=200, height=500, left=100, top= 100");
		this.prepUndo();

	},

	selectURLLink: function(){

		var html = [];
		html.push('<form id="httpLink" action="javascript: es.xml.obj.editor.insertLink(); es.xml.obj.editor.urlwin.hide();">');
		html.push('<table>');

		var urlHtml = '<input id="www-url" value="http://www."type="text" size="80" />';
		html.push('<tr><td>URL internet : </td><td>' + urlHtml + '</td></tr>');
   		html.push('</table>');
		html.push('</form>');


		if (!this.urlwin) {
			var win = new Ext.Window({
				layout: 'fit',
				modal:true,
				title: $T("URL internet :"),
				width: "600",
				height: "auto",
				y: 30,
				resizable: false,
				plain: true,
				border: false,
				modal:true,
				closeAction: "hide"
			});
			win.addButton($T("OK"), function() {this.insertLink($F('www-url'),'Hypertext'); win.hide();}, this);
			win.addButton($T("Annuler"), function() {win.hide();}, this);
			this.urlwin = win;


		}
		this.urlwin.show();
		var first = $(this.urlwin.body.dom).down("input");
		if (first) {
			first.focus();
		}
		$(this.urlwin.body.dom).update(html.join(""));
	},

	selectAnchorLink: function(){

		var html = [];
		html.push('<form id="anchorLink" action="javascript: es.xml.obj.editor.insertLink(); es.xml.obj.editor.win.hide();">');
		html.push('<table>');

		var f = $("AnchorContainer");
    	var ih = "<select name=\"ld-values\" id=\"ld-values\" size=\"1\" ";
    	ih += "onchange=\"document.getElementById('ld-url').value = this.value\" >";
		ih += "<option value=\"\"></option>"
    	var anchors = $(RootDiv).select("[csAName]").each ( function (elt) {
    		ih += "<option value=\"#"+elt.getAttribute("csAName")+"\">"+elt.getAttribute("csAName")+"</option>"
    	});
    	ih += "</select>";

		html.push('<tr><td>Signet : </td><td>' + ih + '</td></tr>');
   		html.push('</table>');
		html.push('</form>');

		if (!this.anchorwin) {
			var win = new Ext.Window({
				layout: 'fit',
				title: "Signets :",
				width: "200",
				height: "auto",
				y: 30,
				resizable: false,
				plain: true,
				border: false,
				modal:true,
				closeAction: "hide"
			});
			win.addButton($T("OK"), function() {this.insertLink($F('ld-url'),'Signet'); win.hide();}, this);
			win.addButton($T("Annuler"), function() {win.hide();}, this);
			this.anchorwin = win;

		}
		this.anchorwin.show();
		$(this.anchorwin.body.dom).update(html.join(""));
		var first = $(this.anchorwin.body.dom).down("select");
		if (first) {
			first.focus();
		}

	},


	 /**
	 * Insert de l'image dans le doc
	 */
	insertImage: function( url ) {
		var elt = $(this.sel);

		if (!url) {
		   url =  $F("image-path");
		}


		if (!url) {
			alert("Erreur : Pas d'URL selectionnée");
			return;
		}


		url = url.replace(/\\/g, "/");

		if (this.range.pasteHTML) {
			url = replaceBasicsEntities(url);
			html = '<div name="ILELT" csNodeName="ILELT" csImgRef="' + url + '"><img src="' + url + '" /></div>';
			this.range.pasteHTML(html);
		} else {
			var img = document.createElement("img");
			img.setAttribute("src", url);
			this.range.surroundContents(img);
			var e = document.createElement("div");
			e.setAttribute("name", "ILELT");
			e.setAttribute("csNodeName", "ILELT");
			e.setAttribute("csImgRef", url);
			e.setAttribute("contentEditable", "false");

			var dtdElt = this.dtdElts["ILELT"];
			if (dtdElt && dtdElt.style) {
				e.style.cssText = dtdElt.style;
			}
			img.wrap(e);
		}

		this.sel=elt;
	},

	 /**
	 * Insert du lien dans le doc
	 */
	insertLink: function(url,title,openerType){

	    if(openerType && openerType == "image-path"){
	    	url = $F('image-path');
		    title = 'Hypertext';
	    }
		if (!url) {
		    url = $F('www-url');
		    title = 'Hypertext';
		 }

		if (!url) {
			alert("Erreur : Pas d'URL selectionnée");
			return;
		}
		url = url.replace(/\\/g, "/");

		var e;
		var target="Open_DOC_LINKS";
		var toolTip="lien vers : ";

		if (title && title.length>0)
			toolTip=toolTip+" Titre="+title;
		if (url.length>0)
			toolTip=toolTip+" URL="+url;

		//  si le range est une image (objet)
		//pas sous IE if (range  instanceof HTMLDivElement){ mais autre chose
	if( this.range.nodeType == Node.ELEMENT_NODE){
			e = range;
			// set title pour l'image
			e.childNodes[0].setAttribute("title", toolTip);
			e.setAttribute("csText","");
			e.setAttribute("csImgLink", url);


		}else{
			var a = document.createElement("a");
			$(a).addClassName("i");
			a.setAttribute("href", url);
			a.setAttribute("target", target);
			a.setAttribute("title", toolTip);

		    if(this.range.surroundContents){
				this.range.surroundContents(a);
			}else{
				selectiontext = this.range.htmlText;
				a.appendChild(document.createTextNode(selectiontext));
			    this.range.pasteHTML(a.outerHTML);
			}

			e = document.createElement("div");
			$(e).addClassName("i");
			e.setAttribute("csText",a.textContent);
			e.setAttribute("csHLink", url);

			a.wrap(e);
		}

		if (title=='Signet')
			e.setAttribute("csAnchor",url.substring(1,url.length));
		else {
			if 	(e.getAttribute("csAnchor")) e.removeAttribute("csAnchor");
		}
		e.setAttribute("name", "ILELT");
		e.setAttribute("csNodeName", "ILELT");
		e.setAttribute("csTitle", title);
		e.setAttribute("csToolTip", toolTip);
		e.setAttribute("target", target);

		// : si pas de caractère aprés la zone selectionné et en fin de paragraphe alors insert space
		this.sel.innerHTML=this.sel.innerHTML.replace("</div><br>", "</div>  <br/>");
		// permettre gestion du lien
	},
	/**
	 * Insert an achor and give it a name
	 * //TODO Enlever cette méthode quand on ajoutera la notion de sommaire
	 */
	insertAnchor: function(){
		if (!this.sel) return;
		this._prepRange();
		var anchorName = '';
		anchorName = prompt($T("Anchor_"), anchorName);
		if (anchorName == '' || anchorName == null) {
			return;
		}

		var alreadyExist = false;
		this.rootDiv.select("[csAName]").each(function(elt) {
			if ( elt.getAttribute("csAName") == anchorName) {
				alreadyExist = true;
			}
		});

		if (alreadyExist) {
			alert($T("AnchorAlreadyExists"));
			return;
		}
		this.modif = true;
		this.prepUndo();

		if (this.range.pasteHTML) {
			var html = '<div name="ILELT" csNodeName="ILELT" contentEditable="false" csAName="' + anchorName + '" csToolTip="' + anchorName + '">'
                     + '<a name="' + anchorName + '" title="' + anchorName + '"><img src="icons/icon16/anchor.gif" alt="' + anchorName + '"/>'
                     + '</a></div>';
			this.range.pasteHTML(html);
		} else {
			var i = $(document.createElement("img"));
			i.setAttribute("src", "images/xmledit/anchor.gif");
			i.setAttribute("alt", anchorName);

			var a = $(document.createElement("a"));
			a.setAttribute("name", anchorName);
			a.setAttribute("title", anchorName);
			window.getSelection().getRangeAt(0).surroundContents(a);
			a.appendChild(i);

			var e = document.createElement("div");
			e.setAttribute("name", "ILELT");
			e.setAttribute("csNodeName", "ILELT");
			e.setAttribute("csAName", anchorName);
			e.setAttribute("csToolTip", anchorName);
			e.setAttribute("contentEditable", "false");
			a.wrap(e);
		}
	},


	removeLink: function() {

		//  Gestion de la suppression des liens
		Ext.getCmp("btn-removeLink").disable();

		if (!this.sel) return;

		var elt=this.sel;

		// cas lien classique
		if (elt.nodeName=="IMG")
			elt=elt.up("DIV");

		if (elt.getAttribute("csHLink")){
			var a = elt.firstChild;

			var text;
			if (a.nodeName.toLowerCase()=="a"){
				text=a.innerHTML;
			}else{
				text=elt.textContent;
			}

			$(elt.parentNode).select("*").each(function (child) {
				if (child==elt){
					elt.replace(text);
				}
			})
		// cas lien sur image
		}else if (elt.getAttribute("csImgLink")){
			elt.removeAttribute("csImgLink");
			elt.removeAttribute("target");
			elt.setAttribute("csToolTip","Image sans lien");
			elt.firstChild.setAttribute("title","Image sans lien");
		// cas non prévu
		}else{
			alert("Suppression de lien non traitée !");
			return;
		}

	},

    /**
     * Select a link to the bibliotheque
     */
	selectFromRecordsLINK : function() {
		if (!this.sel) return;
		this.modif = true;
		$("image-path").value = "";
		var elt = $(this.sel);
		elt.focus();
		this._prepRange();
		var url;

		if (es.params.imageDBName != "" && es.params.imageTableName != "") {
			// From an attached image to a record
			url = "ShowPage?Template=apps/xes/templates/image-search&DBName=#{imageDBName}&TableName=#{imageTableName}".interpolate(es.params);
		} else {
			var openerType = "'image-path'";
			// From a directory
			url = "ShowPage?Template=FileSel"+
			"&UseFM=yes"+
			"&AccessMode=open"+
			"&OpenerField=image-path"+
			"&View=thumbs"+
			"&NextAction=window.opener.es.xml.obj.editor.insertLink('','',"+openerType+");";
		}

		if (es.params.imagePath != "") url += '&path=' + es.params.imagePath;
		this.FileSelWin = window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
		this.prepUndo();
	},

    /**
     * Select an image to insert in the current document
     */
	selectImage: function() {
		if (!this.sel) return;
		this.modif = true;
		$("image-path").value = "";
		var elt = $(this.sel);
		elt.focus();
		this._prepRange();
		var url;

		if (es.params.imageDBName != "" && es.params.imageTableName != "") {
			// From an attached image to a record
			url = "ShowPage?Template=apps/xes/templates/image-search&DBName=#{imageDBName}&TableName=#{imageTableName}".interpolate(es.params);
		} else {
			// From a directory
			url = "ShowPage?Template=FileSel"+
			"&UseFM=yes"+
			"&AccessMode=open"+
			"&OpenerField=image-path"+
			"&View=thumbs"+
			"&NextAction=window.opener.es.xml.obj.editor.insertImage()";
		}

		if (es.params.imagePath != "") url += '&path=' + es.params.imagePath;
		this.FileSelWin = window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
		this.prepUndo();
	},


	/**
	 * Insert a field (essentially for linking an element with a record in a table)
	 */
	insertField: function() {
		if (!this.sel) return;
		var dtdElt = this.dtdElts[this.getXmlEltName(this.sel)];
		if (dtdElt) {
			var control = dtdElt.control;
			var p = control.indexOf(':');
			if (p > 0) {
				var controlname = control.substr(0, p);
				var fct = null;
				try {
					fct = eval("showInputAssistantFor"+controlname);
				}
				catch (e) {
					fct = null;
					//  pas de message si erreur, cas du control dans dtdelt.control
					//alert(e);
				}
		   var paramString = control.substr(p + 1);
				if (fct) {
					fct(this.sel, control.substr(p + 1));
				}else if (control.startsWith("link:")) {
					this._assist(paramString.replace(/;/g, "&"));
				} else if (control.startsWith("link_tbl:")) {
					this._showTableLinks(paramString.replace(/;/g, "&"));
				} else if (control.startsWith("list:") || control.startsWith("openList:")) {
					this._showList(paramString.replace(/;/g, "&"));
				}
			}
		}
	},

	// private
	_assist: function(paramString) {
		var keyElt = $("csKeys");
		keyElt.value = this.sel.getAttribute("csKey") ? this.sel.getAttribute("csKey") : "";

		var valElt = $("csValues");
		valElt.value = this.sel.innerHTML;

		var params = paramString.toQueryParams();
		this.queryParams = params;
		var searchField = params["SearchField"];
		var viewField = searchField.split(",")[0];

		var url = 'GetRecords?OpenerField=csKeys&nElement=csKeys&DestFields=csValues&Item=' + valElt.value +  '&KeyItem='
				 + keyElt.value + '&csSep=/&LinkKeys=YES&Operation=Show' + '&ViewField=' + viewField + '&' + paramString;
		valElt.csChanged = "false";
		var win = window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
	},

	/**
	 * Process the unload of the assitant by reading the entered values and placing them in the element attributes and content
	 */



	doAssistUnload: function() {
		if ($("csValues").csChanged == "true" && $F("csKeys") && $F("csValues")) {
			var xml = this.getXmlContent(this.sel);
			if (xml) {
				var xmlDoc = es.xml.Util.xmlToDoc(xml);
				var elt = xmlDoc.documentElement;
				if (elt.firstChild && elt.firstChild.nodeType == 3) {
					elt.removeChild(elt.firstChild);
				}
				var textNode = xmlDoc.createTextNode($F("csValues"));
				elt.appendChild(textNode);
				elt.setAttribute("csDBName", this.queryParams["DBName"]);
				elt.setAttribute("csTableName", this.queryParams["TableName"]);
				elt.setAttribute("csFieldName", this.queryParams["SrcFields"]);
				elt.setAttribute("csKey", $F("csKeys"));

				var retElt = es.xml.Util.applyXSL(xmlDoc, es.params.xsl, this.sel, "replace");
				this.makeEditable(retElt);

			}
		}
	},

	// private
	_showTableLinks: function(paramString) {
		var params = paramString.toQueryParams();
		var url;
		if (params["command"]) {
			url = "GetRecords?Template=apps/xes/templates/wtable&" + paramString.replace(/\${Key}/g, es.params.key);
		} else {
			params["dbPrefix"] = es.params.dbPrefix;
			params["curDB"] = es.params.db;
			params["curTable"] = es.params.table;
			params["curKey"] = es.params.key;
			var sql;
			if (params["Reverse"] && !(params["Reverse"] == "yes")) {
				sql = "Select b.#{LabelField}, b.#{KeyField} From #{dbPrefix}CSLINKS a, #{TableName} b Where a.TableKey = "
			   	 	+ "(Select DKEY From #{dbPrefix}CSTABLES Where TableName = '#{curTable}') "
			   	 	+ "and a.RecordKey = #{curKey} and a.RelTableKey = (Select DKEY From #{dbPrefix}CSTABLES Where TableName = '#{curTable}') "
			   	 	+ "and a.RelRecordKey = b.#{KeyField}";
			} else {
				sql = "Select b.#{LabelField}, b.#{KeyField} From #{dbPrefix}CSLINKS a, #{TableName} b Where a.RelTableKey = "
					+ "(Select DKEY From #{dbPrefix}CSTABLES Where TableName = '#{curTable}') "
					+ "and a.RelRecordKey = #{curKey} and a.TableKey = (Select DKEY From #{dbPrefix}CSTABLES Where TableName = '#{curTable}') "
					+ "and a.RecordKey = b.#{KeyField}";
			}
			url = "GetRecords?Template=apps/xes/templates/wtable&" + "&rs=records&command=" + sql.interpolate(params) + "&" + paramString;
		}
		this.tableWin = new Ext.Window({
			layout: "fit",
			title: $T("Table Rows"),
			autoLoad: {url: url, scripts: true},
			width: 800,
			height: 600,
			resizable: false,
			plain: true,
			border: false,
			autoScroll: true,
			modal:true,
			closeAction: "close"
		});
		this.tableWin.show();
	},

	/**
	 * Select the row containing the parameter element
	 * @param elt 		An element
	 */
	selectTableRow: function(elt) {
		var row = $(elt).up("tr");
		var clone;
		if (!this.inlineMode) {
			clone = this.sel.cloneNode(true);
			$(clone).removeClassName = "selected";
			$(this.sel).insert({after: clone});
		}

		var xml = this.getXmlContent(this.sel);
		if (xml) {
			var xmlDoc = es.xml.Util.xmlToDoc(xml);
			var elt = xmlDoc.documentElement;
			if (elt.firstChild && elt.firstChild.nodeType == 3) {
				elt.removeChild(elt.firstChild);
			}
			var label = row.cells[2].innerHTML;
			var textNode = xmlDoc.createTextNode(label);
			elt.appendChild(textNode);
			var table = row.up("table");
			elt.setAttribute("csDBName", table.getAttribute("csDBName"));
			elt.setAttribute("csTableName", table.getAttribute("csTableName"));
			elt.setAttribute("csKey", row.getAttribute("csKey"));
			var fname = table.down("thead").select("th")[2].getAttribute("name");
			elt.setAttribute("csFieldName", fname);
			var retElt = es.xml.Util.applyXSL(xmlDoc, es.params.xsl, this.sel, "replace");
			retElt.firstChild.innerHTML = label;
			this.makeEditable(retElt);
		}
		if (this.inlineMode) {
			this.tableWin.close();
			this.inlineMode = false;
		} else {
			this.selectElt(clone);
		}
	},

	// private
	_showList: function(listString){
		var div = document.createElement("div");
		$(div.addClassName("eltList"));
	 	listString.split(/[,\/]/).each(function (item) {
			var itemElt = document.createElement("div");
			itemElt.update(item);
			div.appendChild(itemElt);
		});

		this.listWin = new Ext.Window({
			layout: 'fit',
			title: $T("List"),
			width: "auto",
			minWidth: 200,
			height: "auto",
			resizable: false,
			plain: true,
			border: false,
			modal:true,
			closeAction: "close"
		});

		this.listWin.show();
		this.listWin.alignTo(this.sel, "bl");
		$(this.listWin.body.dom).update(div);
		Event.observe(div, "click", function(event) {
			var itemElt = Event.element(event);
			this.setSelValue(itemElt.innerHTML);
			this.listWin.close();
		}.bind(this));
	},

	/**
	 * Prepare the undo action
	 */
	prepUndo: function() {
		this.undoArray.push(this.rootDiv.innerHTML);
		while(this.undoArray.length > 10) {
			this.undoArray.shift();
		}
	},

	/**
	 * clear all aunod/redo arrays the undo action
	 */
	clearUndoRedo: function(){
		this.undoArray = [];
		this.redoArray = [];
	},

	/**
	 * Process the undo action
	 */
	undo: function(){
		var html = this.undoArray.pop();
		if (html) {
			this.redoArray.push(this.rootDiv.innerHTML);
			this.rootDiv.update(html);
			while(this.redoArray.length > 10) {
				this.redoArray.shift();
			}
		}
	},

	/**
	 * Process the "redo" action
	 */
	redo: function(){
		this.modif = true;
		var html = this.redoArray.pop();
		if (html) {
			this.undoArray.push(this.rootDiv.innerHTML);
			this.rootDiv.update(html);
			while(this.undoArray.length > 10) {
				this.undoArray.shift();
			}
		}
	},

	/**
	 * Delete the selected inline element and wrap its contents by the parent element text
	 */
	unTag: function(){
		this.prepUndo();
		var elt = this.sel;
		var name = this.getXmlEltName(this.sel);
		if (name == 'LINK' || name == 'A' || name == 'ILELT' || (this.dtdElts[name] &&  ['tool', 'ipre'].include(this.dtdElts[name].type))) {
			var par = elt.up("[name]");

			for (i=elt.childNodes.length-1;i>=0;i--) {
				if (elt.childNodes[i].nodeName=="DIV" && elt.childNodes[i].getAttribute("attname")){
					elt.removeChild(elt.childNodes[i]);
				}
			}

			this.selArray.clear();
			elt.replace(elt.innerHTML || elt.textContent || elt.innerText);
			this.selectElt(par);
		}
	},

	// private
	_prepRange: function(e) {

		Ext.getCmp("btn-insertHyperlinkU").disable();
		Ext.getCmp("btn-insertHyperlinkA").disable();
		Ext.getCmp("btn-insertHyperlinkI").disable();
		Ext.getCmp("btn-insertHyperlinkL").disable();

		if (e){

			var elt = Event.element(e);
			//pas sous ie if (elt instanceof HTMLDivElement && elt.getAttribute('csImgRef')){
			if( elt.nodeType == Node.ELEMENT_NODE && elt.getAttribute('csImgRef') ){
			//if (elt instanceof HTMLDivElement && elt.getAttribute('csImgRef')){
				Ext.getCmp("btn-insertHyperlinkU").enable();
				Ext.getCmp("btn-insertHyperlinkA").enable();
				Ext.getCmp("btn-insertHyperlinkI").enable();
				Ext.getCmp("btn-insertHyperlinkL").enable();
				this.range=elt;
				return true;
			}
			//pas sous IE if (elt instanceof HTMLImageElement && elt.up("DIV").getAttribute('csImgRef')){
			if( elt.nodeType == Node.ELEMENT_NODE && elt.up("DIV") && elt.up("DIV").getAttribute('csImgRef') ){

			//if (elt instanceof HTMLImageElement && elt.up("DIV").getAttribute('csImgRef')){
				Ext.getCmp("btn-insertHyperlinkU").enable();
				Ext.getCmp("btn-insertHyperlinkA").enable();
				Ext.getCmp("btn-insertHyperlinkI").enable();
				Ext.getCmp("btn-insertHyperlinkL").enable();
				this.range=elt.up("DIV");
				return true;
			}
		}


		if (document.selection) {
			this.range = document.selection.createRange();
		} else if (window.getSelection()) {
			selection=window.getSelection();
			this.range=selection.getRangeAt(0);

		} else {
			alert("$T('ActionNotAvailable'");
			return false;
		}

		var enableIt = false;
		if ((this.range.startOffset != this.range.endOffset) && this.range!="") {
			// FF
			enableIt = true;
		}
		if (this.range.text!="") {
			// IE
			enableIt = true;
		}
		if (enableIt) {
			Ext.getCmp("btn-insertHyperlinkU").enable();
			Ext.getCmp("btn-insertHyperlinkA").enable();
			Ext.getCmp("btn-insertHyperlinkI").enable();
			Ext.getCmp("btn-insertHyperlinkL").enable();
		}
		return true;
	},

	/**
	 * Open a window with an element list prepared in the "div" parameter
	 * @param div 	A div that contains an element list
	 */
	showEltsWin: function(div){
		if (!this.win) {
			var win = new Ext.Window({
				layout: 'fit',
				title: $T("Elements"),
				width: "auto",
				height: "auto",
				resizable: false,
				plain: true,
				border: false,
				modal:true,
				closeAction: "hide"

				});
			this.win = win;
		}
		this.win.show();

		$(this.win.body.dom).update(div);



		if (this.alignElt) {
			this.win.alignTo(this.alignElt, "br");
		}
		 var first = $(this.win.body.dom).down("option");

		if (first) {
			first.focus();
		}
	},

	/**
	 * Show children element list
	 * @param event		The event object
	 */
	showChildren: function(event){
		var e = event || window.event;
		this.alignElt = $("showChildrenBtn"); //Event.element(event);
		if (this.rootDiv.empty()) {
			this.addRootElement();

		}
		if (!this.sel) return;

    	var td = this.sel.up("td");
    	if (td && (td.tagName == "td")) {
    		var tr = td.up("tr");
			var table = tr.up("table");
			if (table.getAttribute("xesEdition") == 'true') {
	        	Ext.Msg.alert($T("Elements"),$T("NoElement"));
	        	return;
			}
    	}


        this.getChildren(this.sel);


	},

	/**
	 * Show sibling element list
	 * @param event		The event object
	 */
	showSiblings: function(event){

		var e = event || window.event;
		this.alignElt = $("showSiblingsBtn"); //Event.element(event);
		if (!this.sel) return;

		var td = this.sel.up("td");
    	if (td && (td.tagName == "td")) {
    		var tr = td.up("tr");
			var table = tr.up("table");
			if (table.getAttribute("xesEdition") == 'true') {
	        	Ext.Msg.alert($T("Elements"),$T("NoElement"));
	        	return;
			}
    	}



		var par = $(this.sel.parentNode).up("[csNodeName]");
		if (par) {
			this.getChildren(par);
		}
	},

	/**
	 * Show children element list
	 * @param event		The event object
	 */
	showPreSiblings: function(event){

		var e = event || window.event;
		this.alignElt = Event.element(event);
		if (!this.sel) return;
		var par = $(this.sel).up("[csNodeName]");
		if (par) {
			this.getChildren(par, "pre");
		}
	},


	/**
	 * Get children list and show it using "showEltsWin" method
	 * @param elt 		The current element
	 * @param type		The element type to include in the list
	 */
	getChildren: function(elt, type){
		var list = document.createElement("select");
		var div = document.createElement("div");
		$(div).addClassName("eltList");
		list.setAttribute('id', 'mylist');
		$(list).addClassName("x-combo-list");
		var memo = this;
		// add empty element in order to have 'onChange' Working well
		eltDiv = $(document.createElement("option"));
		eltDiv.setAttribute("selected", "selected");

		$(eltDiv).addClassName("x-combo-list-item");
		eltDiv.update(" ");
		list.appendChild(eltDiv);

		if (elt == this.rootDiv) {
			if ((es.params.isDesigner == "true") && (type != "pre")) {
				// root doit déja exister
				this._addListItem(list, "Add Root Element", function(event) {this.addRootElement();}.bind(this));
			}
		} else {
			var name = this.getXmlEltName(elt);
			var dtdElt = this.dtdElts[name];
			if (dtdElt) {
				var children = dtdElt.children;
				// test si nodname existe déja
				// creation array de tous les childs du node
				var childs = elt.getElementsByTagName("*");
				var csNodeNames = new Array();
				for (i=0;i<childs.length;i++){
					node= childs[i];
					if (node.nodeName=="DIV"){
						csNodeName=childs[i].getAttribute("csnodename");
						if (csNodeName){
							csNodeNames.push(csNodeName);
						}
					}

				}


				if (children != "") {
					children.split(",").each(function(eltName){
					// ******************
					// filtrer le children si déja présent dans le doc
						if ((eltName.indexOf("(")>=0 ) && (csNodeNames.indexOf(this._cleanName(eltName))>=0)){
							// déja présent
						}else{
							// on fixe la limite à 1 donc dés que l'ont trouve une parenthèse on contrôle les doublons

							eltName = this._cleanName(eltName);
							var de = this.dtdElts[eltName];
							// ne pas montrer elt table les elts de type tool tool
							// ajout des conditions
							//&& de.type != 'tool'
							//&& eltName != 'table'
							//&& eltName != 'ILELT'
							if (de
								&& de.type != 'tool'
								&& eltName != 'table'
								&& eltName != 'ILELT'
								&& (!type || de.type == type)) {
								eltDiv = $(document.createElement("option"));
								$(eltDiv).addClassName("x-combo-list-item");
								eltDiv.setAttribute("_name", eltName);
								eltDiv.update(de.desc);
								list.appendChild(eltDiv);
							}
						}
					}.bind(this));
				}
			}
		}

		var size=(list.options.length >=15 ? 15 : list.options.length);
		list.setAttribute('size', size);
		list.onchange = function(event) {
			if (list.selectedIndex >= 0) {
				var eltName = list.options[list.selectedIndex].getAttribute("_name");
				if (eltName) {
					if (type == "pre") {
						memo.replaceElement(eltName, this.sel);
					} else {
						memo.appendElement(eltName, $(elt));
					}
				}
			}
		};

	  if (list.options.length > 1) {
			div.appendChild(list);
			this.showEltsWin(div);
		}
		else {
			Ext.Msg.alert($T("Elements"),$T("NoElement"));
		}
  },

	// private
	_addListItem: function(listDiv, label, func) {
	 var eltDiv = $(document.createElement("option"));
	  $(eltDiv).addClassName("x-combo-list-item");
		eltDiv.update($T(label));
		Event.observe(eltDiv, "click", func);
		listDiv.appendChild(eltDiv);
	},


	/**
	 * Open a window with an element list prepared in the "div" parameter
	 * @param div 	A div that contains an element list
	 */
	showAddTableWin: function(parent){

		var tp = this.sel.up("table[xesEdition=true]");
		if (tp && (tp.tagName == "table[xesEdition=true]")) {
			Ext.MessageBox.alert($T("Interdit"), $T("Impossible d'insérer un tableau dans un tableau."));
			return;
		}

// Crée une variable qui stocke notre panneau de formulaire ('Form Panel' en anglais) EXT.
		// Assigne diverses options de configuration
		var cretable = new Ext.FormPanel({
			labelWidth:80,
			url:'',
			frame:true,
			defaultType:'textfield',
			monitorValid:true,
			// Attributs spécifiques pour les champs texte username / password.
			// L'attribut "name" définit le nom des variables envoyées au serveur.
			items:[{
					xtype			: 'numberfield',
					decimalPrecision : 0,
					minValue		 : 1,
					value			: 4,
					fieldLabel	   :$T("NbCols"),
					name			 :'nbcols',
					inputType		:'num',
					allowBlank	   :false
				},{
					xtype			: 'numberfield',
					decimalPrecision : 0,
					minValue		 : 1,
					value			: 4,
					fieldLabel	   :$T("NbRows"),
					name			 :'nbrows',
					inputType		:'num',
					allowBlank	   :false
				}],

			// Toute la magie se produit après que l'utilisateur ait cliqué sur le bouton
			buttons:[{
					text:$T("OK"),
					formBind: true,
					// Fonction qui s'exécute lorsque l'utilisateur clique sur le bouton
					handler:function(){
						var frm = cretable.getForm();
						var nbc = frm.getValues().nbcols;
						var nbr = frm.getValues().nbrows;
						parent._insertTable(nbr,nbc);

						win.hide();
						}
					}, {
						text:$T("Cancel"),
						// Fonction qui s'exécute lorsque l'utilisateur clique sur le bouton
						handler:function(){
							win.hide();
						}
					}]
		});


		// Ce code crée juste une fenêtre qui intègre le formulaire.
		// L'objet login est passé en paramètre à la collection d'éléments (items).
	   var win = new Ext.Window({
			layout:'fit',
			title: $T("Ajouter un tableau"),
			width:300,
			height:150,
			resizable: false,
			plain: true,
			border: false,
			modal:true,
			items: [cretable]
	  });

	  this.tableWin = win;
	  this.tableWin.show();

		var first = $(this.tableWin.body.dom).down("input");
		if (first) {
			first.focus();
		}
	},

	/**
	 * Show Add table window
	 * @param event		The event object
	 */
	showAddTable: function(event){
		var e = event || window.event;
		this.alignElt = $("showAddTableBtn"); //Event.element(event);
		if (!this.sel) return;
		this.showAddTableWin(this);
	},

	/**
	 * Insert the table at the cursor position
	 */
	_insertTableCells: function( currow, nbcols) {
		var html = '';
		for (var u= 0; u < nbcols; u++) {
			var text = "&nbsp;";
			//label et type ne servent pas
			html += '<td><PAR>'+text+'</PAR></td>';
		}
		return html;
	},

	/**
	 * Insert the table at the cursor position
	 */
	_insertTableRows: function( nbrows, nbcols) {
		var html = '';
		for (var u= 0; u < nbrows; u++) {
			html += '<tr>';
			html += this._insertTableCells( u, nbcols);
			html += '</tr>';
		}
		return html;
	},


	/**
	 * Insert the table at the cursor position
	 */
	_insertTable: function( nbrows, nbcols) {
		if (!this.sel) return;
			html = '<table xesEdition="true" >';

			html += this._insertTableRows(nbrows, nbcols );

			html += '</table>';
			var xmlDoc = es.xml.Util.xmlToDoc(html);
			var elt = xmlDoc.documentElement;

			var retElt = es.xml.Util.applyXSL(xmlDoc, es.params.xsl, this.sel, "append");
	},

	/**
	 * Add a root element
	 */
	addRootElement: function() {


		if (this.win) {
            this.win.hide();

    	}
        var name = es.params.root;
    	if ((name != null) && (name != "")) {
    	}
    	else {
        	name = prompt($T("Root Element Name"));
    	}

		if (name) {
			var xml = "<" + name + "/>";
			var xmlDoc = es.xml.Util.xmlToDoc(xml);
			es.xml.Util.applyXSL(xmlDoc, es.params.xsl, this.rootDiv, "append");
			var retElt = this.rootDiv.down("div[csNodeName]");
			this.makeEditable();
			this.selectElt(retElt);
		}
	},

	/**
	 * Add a new element
	 */
	addNewElement: function() {
        this.win.hide();
		var name = prompt($T("New Element Name"));
		if (name) {
			this.appendElement(name, this.sel);
		}
	},

	/**
	 * Add a new attribute
	 */
	addNewAttribute: function() {
		this.win.hide();
		var name = prompt($T("New Attribute Name"));
		if (name) {
			this.prepUndo();
			var xml = this.getXmlContent(this.sel);
			var xmlDoc = es.xml.Util.xmlToDoc(xml);
			var rootElt = xmlDoc.documentElement;
			var names = name.split(",");
			for (var i = 0; i < names.length; i++) {
				if (!rootElt.getAttribute(names[i])) {
					rootElt.setAttribute(names[i], "[" + names[i] + "]");
				}
			}
			if (es.params.format == "normal") {
				xmlDoc = this.prepTables(xmlDoc);
			}
			var retElt = es.xml.Util.applyXSL(xmlDoc, es.params.xsl, this.sel, "replace");
			markElementWithVersion(retElt);
			this.makeEditable(retElt);
			this.selectElt(retElt);
		}
	},

	/**
	 * Append an element to another one
	 * @param name 		The element name
	 * @param par		The parent element
	 */
	appendElement: function(name, par){

		if (this.win) {
          this.win.hide();
		}

		this.prepUndo();
		var xml = this.getXmlContent(par);
		var xmlDoc = es.xml.Util.xmlToDoc(xml);
		var rootElt = xmlDoc.documentElement;
		if (rootElt.childNodes.length == 1) {
			var c = rootElt.firstChild;
			if (c.nodeType == 3) {
				rootElt.removeChild(c);
			}
		}
		var names = name.split(",");
		for (var i = 0; i < names.length; i++) {
			var name = this._cleanName(names[i]);
			this._procCreateElt(xmlDoc, xmlDoc.documentElement, name);
		}

		if (es.params.format == "normal") {
			xmlDoc = this.prepTables(xmlDoc);
		}

		es.params.xsl = es.params.xsls[es.params.format];
		var retElt = es.xml.Util.applyXSL(xmlDoc, es.params.xsl, par, "replace");

		this.makeEditable(retElt);


		var elts = this.rootDiv.select("[_new]");


		if (elts.length > 0) {
			elts.each(function (div) {
				div.removeAttribute("_new");
				if ( div.getAttribute("contentEditable")=="true" ){
					this.selectElt(div);
				}
			}.bind(this));
			if (this.dtdElt && this.dtdElt.control) {
				this.insertField();
			} else {
				this.focusOnSel();
			}
		}
	},

	// private
	_procCreateElt: function(xmlDoc, par, name, desc) {
		var newElt = xmlDoc.createElement(name);
		newElt.setAttribute("_new", "true");

		//VERSION
		markElementWithVersion(newElt);

		par.appendChild(newElt);
		/*
		var textNode ;

		if(desc)
			textNode = xmlDoc.createTextNode(desc);
		else
			textNode = xmlDoc.createTextNode("["+name+"]");
		*/


		var dtdElt = this.dtdElts[name];
		if (dtdElt) {
			if (dtdElt.action.startsWith("CreateChild:") || dtdElt.selType == "seq") {
				var children;
				if (dtdElt.selType == "seq") {
					children = dtdElt.children;
				} else {
					children = dtdElt.action.substr(12);
				}
				children.split(",").each(function (child) {
					child = this._cleanName(child);
					this._procCreateElt(xmlDoc, newElt, child);
				}.bind(this));
			}  else if (dtdElt.action.startsWith("CreateSibling:")) {
				//newElt.appendChild(textNode);
				var siblings = dtdElt.action.substr(14);
				siblings.split(",").each(function (sib) {
					this._procCreateElt(xmlDoc, par, sib);
				}.bind(this));
			} else {
				//newElt.appendChild(textNode);
			}
		} else {
			//newElt.appendChild(textNode);
		}
	},

	// private
	createTableRow: function(xmlDoc, dtdElt) {
		var tr;
		if (!dtdElt.children.include(",")) {
			tr = xmlDoc.createElement(dtdElt.children);
			tr.setAttribute("_header", "true");
			var dec = this.dtdElts[dtdElt.children];
			dec.children.split(",").each(function(child) {
				child = this._cleanName(child);
				var td = xmlDoc.createElement(child);
				var decc = this.dtdElts[child];
				if (decc) {
					var tn = xmlDoc.createTextNode(decc.desc);
					td.appendChild(tn);
					td.setAttribute("_header", "true");
				}
				tr.appendChild(td);
			}.bind(this));
		}
		return tr;
	},

	/**
	 * Replace an element name by another one
	 * @param elt		The current element
	 * @param name		The name of the new element
	 */
	replaceElement: function(name, elt){
        this.win.hide();
		this.prepUndo();

		var elem = elt || this.sel;

		var oldName = elem.getAttribute("csNodeName");
		elem.setAttribute("csNodeName", name);
		elem.setAttribute("name", name);
	},

	/**
	 * Prepare the "table" view mode for the elements with "table" value in their "selType" field
	 * @param xmlDoc		The xml document
	 */
	prepTables: function(xmlDoc) {
		for (key in this.dtdElts) {
			var de = this.dtdElts[key];
			if (de.selType == "table") {
				var elts = $A(xmlDoc.getElementsByTagName(de.name));
				elts.each(function(elt) {
					elt.setAttribute("_type", "table");
				});
			}
		}
		return xmlDoc;
	},

	/**
	 * Get a new element for a given name
	 * @param name		The element name
	 * @return			The html string of the new element
	 */
	getNewElement: function(name){
		var dtdElt = this.dtdElts[name];
		if (!dtdElt) return null;

		this.prepUndo();
		var div = $(document.createElement("div"));

		var xml = '<div nam="' + name + '"></div>';
		var html = '';

		if (dtdElt.html != "") {
		   html = dtdElt.html.replace("${desc}", dtdElt.desc);
			if (html.startsWith("Before:")) {
				html = html.substr(7) + "${this}";
			} else if (html.startsWith("After:")) {
				html = "${this}" + html.substr(6);
			}

			var p = html.indexOf('${this}');
			if (p > -1) {
				html = html.replace(/\${this}/g, xml);
			} else {
				html = '<div name="' + name + '">' + html + '</div>';
			}
		} else {
			html = xml;
		}
		div.update(html);
		//VERSION
		markElementWithVersion(div);

		var toCreate = [];
		var parent = null;

		if (dtdElt.selType == 'seq') {
			toCreate = dtdElt.children.split(",");
			parent = div.down("[name]");
		} else if (dtdElt.action.startsWith('CreateSibling:')) {
			toCreate = dtdElt.action.substr(14).split(/[,;]/);
			parent = div;
		} else if (dtdElt.action.startsWith('CreateChild:')) {
			toCreate = dtdElt.action.substr(12).split(/[,;]/);
			parent = div.down("[name]");
		}

		if (parent) {
			var me = this;
			toCreate.each(function(childName){
				childName = me._cleanName(childName);
				var newElt = me.getNewElement(childName);
				if (newElt) {
					parent.insert({
						bottom: newElt
					});
				}
			});
		}

		return div.innerHTML;
	},

	/**
	 * Copy text to clipboard
	 * @param text		The text to copy
	 */
	copyTOClipboard: function(text){

		var tampon = document.getElementById("TACopyPaste");
		tampon.value = text;
		return false;
	},

	/**
	 * Get text from clipboard
	 */
	getFromClipboard: function() {

		var tampon = document.getElementById("TACopyPaste");
		var pasteText = tampon.innerHTML;
		if (pasteText.length == 0) {
			pasteText = tampon.value;
		}

		return pasteText;
	},


	replaceSelection: function (html) {
	    var sel, range, node;

	    if (typeof window.getSelection != "undefined") {
	        // IE 9 and other non-IE browsers
	        sel = window.getSelection();

	        // Test that the Selection object contains at least one Range
	        if (sel.getRangeAt && sel.rangeCount) {
	            // Get the first Range (only Firefox supports more than one)
	            range = window.getSelection().getRangeAt(0);
	            range.deleteContents();

	            // Create a DocumentFragment to insert and populate it with HTML
	            // Need to test for the existence of range.createContextualFragment
	            // because it's non-standard and IE 9 does not support it
	            if (range.createContextualFragment) {
	                node = range.createContextualFragment(html);
	            } else {
	                // In IE 9 we need to use innerHTML of a temporary element
	                var div = document.createElement("div"), child;
	                div.innerHTML = html;
	                node = document.createDocumentFragment();
	                while ( (child = div.firstChild) ) {
	                    node.appendChild(child);
	                }
	            }
	            range.insertNode(node);
	        }
	    } else if (document.selection && document.selection.type != "Control") {
	        // IE 8 and below
	        range = document.selection.createRange();
	        range.pasteHTML(html);
	    }
	},


	/**
	 * Paste the copied text
	 */
	paste: function() {
		var str = this.getFromClipboard();
		if (str.blank()) return;
		this.prepUndo();
		var cur = this.sel;

		this.replaceSelection(str);
		this.splitOnLineBreaks(cur);
		return;
	},

	/**
	 * Cut the selected element
	 */
	cut: function(){
		// cut dans un tableau
		var td = this.sel.up("td");
		if (td && (td.tagName == "td")){
			if ((this.sel.previous("div") && this.sel.previous("div").contentEditable)
					|| (this.sel.next("div") && this.sel.next("div").contentEditable)){
			}else{
				this.sel.innerHTML="";
				return;
			}
		}



		this.prepUndo();
		var next = $(this.sel).next("[name]");
		if (!next) {
			next = $(this.sel).up("[name]");
		}
		var rem = $(this.sel).remove();
		rem.removeClassName("selected");
		var str = (rem.textContent || rem.innerText);
		this.copyTOClipboard(str);
		if (next) {
			this.selectElt(next);
		}
	},

	/**
	 * Copy the selected element
	 */

	copy: function() {
		var div = document.createElement("div");
		var clone = $(this.sel).cloneNode(true);
		clone.removeClassName("selected");
		$(div).update(clone);
		var str = (div.textContent || div.innerText);
		this.copyTOClipboard(str);
		$(div).update("");
		clone = null;
		div = null;
	},


	/**
	 * Copy the selected element
	 */
		/**
	 * Paste and process a copied html text
	 */
	pasteHTML: function() {
		var td = this.sel.up("td");
		if (td && (td.tagName == "td")) return;

		var elt = $(this.sel);
		if (elt.getAttribute("contentEditable")) {
			var str = this.getFromClipboard();
			if (str) {
				this.prepUndo();
				elt.update(str);
				elt.setAttribute("csHtml", "true");
			}
		}
	},

	/**
	 * Move up the selected element
	 */
	moveUpElement: function() {
		var previous = $(this.sel).previous();
		if (previous && previous.getAttribute("csNodeName")) {
			this.prepUndo();
			this.sel.swapNode(previous);
		}
	},

	/**
	 * Move down the selected element
	 */
	moveDownElement: function() {
		var next = $(this.sel).next();
		if (next && next.getAttribute("csNodeName")) {
			this.prepUndo();
			next.swapNode(this.sel);
		}
	},

	TACopyPasteClicked : function(event) {
		var ta = Event.element(event);
		ta.focus();
		ta.select();
	},

	/**
	 * Wrap the selected text by the clicked tool element
	 * @param event		The event object
	 */
	wrapText: function(event) {
		this.prepUndo();
		var styleElt = Event.element(event);
		var eltName = this.getXmlEltName(styleElt);

		if (styleElt.hasClassName("active")) {
			if (this.sel) {
				var elt = this.sel;
				if (elt.getAttribute("name") != eltName) {
					elt = this.sel.up("div[name=" + eltName + "]");
				}
				if (elt) {
					var par = elt.up("div[name]");
					elt.replace(elt.innerHTML);
					this.selectElt(par);
				}
			}
		} else {
			var range = this.range;
			if (range.pasteHTML && range.text != "") {
				var html = '<div class="i" name="' + eltName + '" csNodeName="' + eltName + '">' + range.text + '</div>';


				range.pasteHTML(html);
				$(styleElt).addClassName("active");
			} else {
				if (this.range.startOffset != this.range.endOffset) {

					var e = document.createElement("div");
					e.setAttribute("name", eltName);
					e.setAttribute("csNodeName", eltName);
					$(e).addClassName("i");
					this.range.surroundContents(e);
					$(styleElt).addClassName("active");

				}
			}
			this.sel.innerHTML=this.sel.innerHTML.replace("</div><br/>", "</div> <br/>");


		}
	},

	/**
	 * Refresh links to other tables
	 */
	refreshLinks: function() {
		$(this.rootDiv).select("div[name=LINK]").each(function(elt) {
			var fn = elt.getAttribute("csFieldName");
			var recField = $("fld-" + fn);
			if (recField) {
				elt.update(recField.innerHTML);
			}
		});
	},

	/**
	 * Show attributes form
	 */
	showAttributes: function() {
		this.prepXmlAttributes(this.sel);
		var selName = this.getXmlEltName(this.sel);

		var dtd = this.dtdElts[selName];
 		if (!dtd || !dtd.attrib) return;

		var atts = dtd.attrib.split(",");
		var html = [];
		html.push('<form id="attform" action="javascript: es.xml.obj.editor._updateAttributes(); es.xml.obj.editor.attwin.hide();">');
		html.push('<table>');

		isCheckcontrol=false;

		atts.each(function(attName) {
			//controle si attr reservé
			if (es.xml.reservedAtts[attName.toLowerCase()])
				return;

			var attDtd = this.dtdElts[attName];
			var desc = attName;
			var attHtml = '<input name="' + attName + '" type="text" size="20" />';
			if (attDtd) {
				desc = attDtd.desc;
				if (attDtd.control && attDtd.control.startsWith("list:")) {
					attHtml = this._getComboFromList(attName, control);
				}
				if (attDtd.control.startsWith("check:")) {
					isCheckcontrol=true;
					var showChecked=false;
					if (this.sel._atts)
						showChecked=this.sel._atts[attName];

					attHtml = '<input name="' + attName + '" type="checkbox" '+(showChecked == '1' ? "Checked" : String.Empty) +'/>';
				}
			}

			html.push('<tr><td>' + desc + '</td><td>' + attHtml + '</td></tr>');
		}.bind(this));

		if ( isCheckcontrol){
			html.push('<tr><td align=right>');
			html.push('<a href="#" onclick="javascript:es.xml.obj.editor._checkUncheckAll(1);">Tous</a>&nbsp;&nbsp;');
			html.push('<a href="#" onclick="javascript:es.xml.obj.editor._checkUncheckAll(0);">Aucun</a>');
			html.push('</td></tr>');
		}

		// end
		html.push('</table>');
		html.push('</form>');


		if (!this.attwin) {
			var win = new Ext.Window({
				layout: 'fit',
				title: $T("HideElementFor"),
				width: 190,
				height: "auto",
				y: 30,
				closeAction: "hide",
				resizable: false,
				//modal:true,
				plain: true,
				border: false
			});

			win.addButton($T("OK"), function() {this._updateAttributes(); win.hide();}, this);
			win.addButton($T("Cancel"), function() {win.hide();}, this);


			this.attwin = win;

		}
		this.attwin.show();
		var first = $(this.attwin.body.dom).down("input");
		if (first) {
			first.focus();
		}
		$(this.attwin.body.dom).update(html.join(""));

		var attForm = $("attform");
		if (!this.sel._atts) {
			this.sel._atts = {};
		}
		atts.each(function(attName) {
			var value = this.sel._atts[attName] || "";
			var attElt = attForm.down("[name=" + attName + "]");
			if (attElt) {
				attElt.value = value;
			}
		}.bind(this));
	},

	// private
	_getComboFromList: function(attName, control) {
		var listString = control.substr(5);
		if (!listString) return "";
		var html = [];
		html.push('<select name="' + attName + '">');
		html.push('<option value=""></option>');
		listString.split("/,").each(function(item) {
			html.push('<option value="' + item + '">' + item + '</option>');
		});
		html.push('</select>');
		return html.join("");

	},

	// private
	_updateAttributes: function() {
		var attForm = $("attform");
		if (!attForm) return;
		var atts=attForm.select("[name]");
		atts.each(function(elt) {
			var attName = elt.getAttribute("name");
			// treat check: case
			var attDtd=this.dtdElts[attName];
			var control="";
			if (attDtd)	control=attDtd.control;

			var value = elt.value;
			if (control.startsWith("check:")) {
				value = elt.checked == true ? "1" : "0";
			}
			this.sel._atts[attName] = value;

			// mettre à jour la liste des attributs dans la DIV
			// rechercher les div de type att
			present = false;
			var divs = this.sel.select("div[attName]");
			if (divs.length > 0){
				divs.each(function (div) {
					if (div.getAttribute("attName") == attName){
						div.innerHTML = value;
						present = true;
					}
				});
			}


			if (!present){
				// création de la div attname
				var div =  document.createElement("div");
				div.setAttribute("name", attName);
				div.setAttribute("attname", attName);
				div.setAttribute("contentEditable", "false");
				$(div).addClassName("attribute");
				div.innerHTML = value;
				this.sel.appendChild(div);
			}


		}.bind(this));
	},
	_checkUncheckAll: function(choice) {
		var attForm = $("attform");
		if (!attForm) return;
		attForm.select("[name]").each(function(elt) {
			var attName = elt.getAttribute("name");
			// treat check: case
			var attDtd=this.dtdElts[attName];
			var control="";
			if (attDtd)	control=attDtd.control;

			if (control.startsWith("check:"))
				elt.checked =(choice == 0 ? false: true);
		}.bind(this));

	},

	/**
	 * Show the xml content
	 */
	showXmlContent: function() {
		var xml = this.getXmlContent();
		if (xml) {
			alert(xml);
		}
	},

	/**
	 * Prepare the xml attributes starting from a root element
	 * @param rootElt 	A starting element for this method
	 */
	prepXmlAttributes: function(rootElt) {
		var elt = rootElt || this.rootDiv;

		var self = this;

		$(elt).select("div[attName],div[name=ILELT],div[csFieldName]").each(function (div) {
			var attName = div.getAttribute("attName");
			if (attName) {
				var node = div.up("div[csNodeName]");
				if (!node._atts) {
					node._atts = {};
				}
				if (div.childNodes.length > 1) {
					div.childElements().invoke("remove");
				}
				node._atts[attName] = div.innerHTML;
			}
			attName = div.getAttribute("name");
			if (attName == "ILELT") {
				if (!div._atts) {
					div._atts = {};
				}
				self._prepAnAttributeReplace(div, "csHLink");
				self._prepAnAttributeReplace(div, "csImgLink");
				self._prepAnAttribute(div, "csImgRef");
				self._prepAnAttribute(div, "csAnchor");
				self._prepAnAttribute(div, "csText");
				self._prepAnAttribute(div, "csAName");
				self._prepAnAttribute(div, "csToolTip");
				self._prepAnAttribute(div, "csTarget");
			}
			attName = div.getAttribute("csFieldName");
			if (attName) {
				if (!div._atts) {
					div._atts = {};
				}
				self._prepAnAttribute(div, "csDBName");
				self._prepAnAttribute(div, "csTableName");
				self._prepAnAttribute(div, "csFieldName");
				self._prepAnAttribute(div, "csKey");
				self._prepAnAttribute(div, "csTitle");
			}
		});
	},


	// private
	_prepAnAttribute: function(div, attName) {
		if (div.getAttribute(attName)) {
			div._atts[attName] = div.getAttribute(attName);
		}
	},
	_prepAnAttributeReplace: function(div, attName) {
		if (div.getAttribute(attName)) {
			att= div.getAttribute(attName);
			div._atts[attName] = att;
		}
	},

	/**
	 * Get an xml string starting from a root element
	 * @param rootElt 	A starting element for this method
	 * @return			An xml string
	 */
	getXmlContent: function(rootElt) {
		if (window.ActiveXObject || "ActiveXObject" in window) {
			return this.getXmlContent4IE(rootElt);
		}


		var elt = rootElt || this.rootDiv;
		var dest = document.getElementById("XMLSAVE");
		dest.innerHTML = "";
		var xml = "";
		if (this.saving && es.params.root) {
			xml = "<!--Root=" + es.params.root + "-->";
		}
		es.xml.Util.applyXSL(elt, es.params.xslSave, dest);

		var xml = xml + dest.innerHTML;
		xml = xml.replace(/\&nbsp;/g, " ");
		xml = xml.replace(/\u00a0/g," ");
		xml = xml.replace(/\&#160;/g," ");
		return xml;
	},

	/**
	 * Get an xml string starting from a root element
	 * @param rootElt 	A starting element for this method
	 * @return			An xml string
	 */
	getXmlContent4IE: function(rootElt) {

		if (!this.checkControledValues()) return "";
		this.prepXmlAttributes(rootElt);
		var xml = "";
		if (this.saving && es.params.root) {
			xml = "<!--Root=" + es.params.root + "-->";
		}
		xml=xml + this._getXmlContent(rootElt);

		xml = xml.replace(/\&nbsp;/g, " ");
		xml = xml.replace(/\u00a0/g," ");
		xml = xml.replace(/\&#160;/g," ");

	 	return xml ;
	},

	// private
	_myEscape: function(text) {
		var l = text.length;
		var ret = "";
		for ( var i = 0; i < l; i++) {
			var curc = text.charCodeAt(i);
			if (curc > 255) {
				ret += "&#x" + curc.toString(16) + ";";
			}
			else {
				ret += text.charAt(i);
			}
		}
		return ret;
	},

	// private
	_getXmlContent: function(rootElt) {
		var elt = rootElt || this.rootDiv;
		var a = [];
		var str = "";


		if (elt.nodeType == 3) {
			if (elt.parentNode.getAttribute("name")) {
				str = this._myEscape(elt.nodeValue.escapeHTML());
			}
		} else if (elt.getAttribute) {
			if (!elt.getAttribute("attName")) {
				var name = elt.getAttribute("csNodeName");

				if (name) {

					if (name == 'p') {
						name = "PAR";
					}

					var b = [];

					if (elt._atts) {
						for (key in elt._atts) {
							b.push(' ' + key + '="' + elt._atts[key].escapeHTML() + '"');
						}
					}

					if (elt.getAttribute("csHtml")) {
						b.push(' ' + 'csHtml="' + elt.getAttribute("csHtml") + '"');
					}

					// save colspan and rowspan attributes for 'td'
					if (name=='td') {
						var elt2 = $(elt).up("td");
						if (elt2) {
							if (elt2.getAttribute("colspan")) {
								b.push(' ' + 'colspan="' + elt2.getAttribute("colspan") + '"');
							}
							if (elt2.getAttribute("rowspan")) {
								b.push(' ' + 'rowspan="' + elt2.getAttribute("rowspan") + '"');
							}
						}
					}
					// save html attributes for 'table'
					if (name=='table') {
						if (elt.getAttribute("xesEdition")) {
							b.push(' ' + 'xesEdition="' + elt.getAttribute("xesEdition") + '"');
						}
					}
					if (elt.getAttribute("xesVersion")) {
						b.push(' ' + 'xesVersion="' + elt.getAttribute("xesVersion") + '"');
					}

					a.push("<" + name + b.join("") + ">");
				}

				var len = elt.childNodes.length;
				for (var i = 0; i < len; i++) {
					if (!["span", "label", "legend", "img"].include(elt.childNodes[i].nodeName.toLowerCase())) {

						//descendre a href
						if (elt.tagName != "a" || elt.hasClassName("i")) {

							if (name == "ILELT" && !elt.getAttribute("csAName")){
								if ($(elt).down("a")){//  add control
									a.push($(elt).down("a").innerHTML);
								}

							} else if (elt.getAttribute("csHtml")) {
								if (this.saving) {
										a.push("((((" + elt.innerHTML + "))))");
								} else {
										a.push("<![CDATA[" + elt.innerHTML + "]]>");
								}
							}else {
								a.push(this._getXmlContent(elt.childNodes[i]));
							}
						}
					}
				}



				if (name) {
					a.push("</" + name + ">");
				}
				str = a.join("");

			}
		}
		return str;
	},

	/**
	 * Show structure for design purposes
	 */
	designShowStruct: function() {
		this.backup = this.rootDiv.innerHTML;
		this.createStruct(true);
	},

	/**
	 * Create a proforma structure
	 * @param withText		If true, put text in the created elements
	 */
	createStruct: function(withText) {



		if (!es.params.root) return;
		var doc = es.xml.Util.xmlToDoc("<csRoot/>");
		var root = doc.documentElement;
		this.calcDTD();
		for (key in this.dtdElts) {
			var dtdElt = this.dtdElts[key];
			if (dtdElt.root != "all") {
				var par = this._createChild(doc, root, dtdElt.name);
				if (!dtdElt.children && withText) {
					var textNode = doc.createTextNode(dtdElt.name);
					par.appendChild(textNode);
				}

				dtdElt.children.split(",").each(function (child) {

   				child = this._cleanName(child);
   				if (child) {
						this._createChild(doc, par, child);
					}
				}.bind(this));
			}
		}
		$(this.rootDiv).update("");
		if (es.params.format == "normal") {
			doc = this.prepTables(doc);
		}
		es.xml.Util.applyXSL(doc.documentElement.firstChild, es.params.xsl, $(this.rootDiv));
		this.makeEditable(null, true);
		$(this.rootDiv).select("div[name]").each(function (elt) {
			var name = elt.getAttribute("name");
			var dtdElt = this.dtdElts[name];
			if (dtdElt && dtdElt.style) {
				elt.style.cssText = dtdElt.style;
			}
		}.bind(this));
		this.designMode = true;
	},

   _cleanName: function(name) {
		var child = name;
		if (child) {
			var p = child.indexOf("(");
			if (p > 1) {
				child = child.substr(0, p);
			}
		}
		return child;
	},

	/**
	 * Show the design document
	 */
	designShowDocument: function() {
		if (this.backup) {
			this.rootDiv.innerHTML = this.backup;
		}
	},

	// private
	_createChild: function(doc, par, child) {
		var root = doc.documentElement;
		var col = root.getElementsByTagName(child);
		var elt;
		if (col.length == 0) {
			elt = doc.createElement(child);
			par.appendChild(elt);
		} else {
			elt = col[0];
			if (par.nodeName != "csRoot") {
				if (par.tagName != elt.tagName) {
					par.appendChild(elt);
				}
			}
		}
		return elt;
	},

	/**
	 * Checked controled values (for list: in the control field)
	 */
	checkControledValues: function() {
		var retValue = false;
		this.errors = [];
		for (key in this.dtdElts) {
			var de = this.dtdElts[key];
			if (de.control.startsWith("list:")) {
				var list = de.control.substr(5).split(/[,\/]/);
				$(this.rootDiv).select("[name=" + de.name + "]").each(function(elt) {
					if (elt) {
						var eltValue = elt.textContent;
						if (elt.innerText) {
							eltValue = elt.innerText;
						}
						if (eltValue) {
							eltValue = eltValue.trim();
							if (eltValue.length > 0) {
								if (!list.include(eltValue)) {
									this.errors.push($T("ListItemNotFound") + " : " + eltValue);
								}
							}
						}
					}
				}.bind(this));
			}
		}
		if (this.errors.length > 0) {
			alert(this.errors.join("\n"));
		} else {
			retValue = true;
		}
		return retValue;
	},

	designAddElement: function() {
	},

	designAddAttribute: function() {
	},

	/**
	 * Save the design in the CSXMLELT element
	 */
	designSave: function() {
		this.calcDTD();
		var a = [];
		for (key in this.dtdElts) {
			var elt = this.dtdElts[key];
			if (elt.root == es.params.root) {
				a.push(elt);
			}
		}
		//TODO vérifier si la même racine existe dans CSXMLELT et décider quoi faire
		json = Object.toJSON(a);
		var url = "Exec?DataFlow=apps/xes/flows/design-save.dfl";
		new Ajax.Request(url, {method: "post", postBody: "JSON=" + json, onComplete: function(resp) {
			if (checkIfOK(resp)) {
				alert($T("Succesful Operation"));
			}
		}});
	},

	/**
	 * Show XPath filters
	 */
	showFilters: function() {
		//TODO
		var div = document.createElement("div");
		$(div).addClassName("eltList");

		if (!this.hmi.filtersDoc || this.hmi.filtersDoc.getElementsByTagName("filter").length == 0) {
			alert($T("No Filter is Declared"));
			return;
		}
		var filters = $A(this.hmi.filtersDoc.getElementsByTagName("filter"));
		filters.each(function(filter) {
			var elt = $(document.createElement("a"));
			elt.setAttribute("href", "#");
			var title = filter.getElementsByTagName("title")[0].nodeValue;
			var xpath = filter.getElementsByTagName("xpath")[0].nodeValue;
			elt.setAttribute("title", title);
			elt.setAttribute("_xpath", xpath);
			elt.update(title);
			Event.observe(elt, "click", function(event) {
				this.previewXML(xpath);
			}.bind(this));
			div.appendChild(elt);
		});
	},

	previewXML: function(xpath) {
		var xml = es.xml.obj.editor.getXmlContent();
        var html = [];
        html.push('<div>');
        html.push(xml);
        html.push('</div>');

        var win = new Ext.Window({
            layout: 'fit',
            title: $T("Preview"),
            width: "auto",
            height: "auto",
            plain: true,
            html : html.join(""),
            closeAction: "hide"
        });
        win.addButton($T("OK"), function() {win.hide();}, this);

        win.show();

	},


	preview: function() {
		this._preview('toHtml.xsl');
	},


	previewPDF: function() {
		this._preview('toPdf.xsl');
	},

	previewXML: function() {
		this._preview('toXml.xsl&ContentType=text/xml');
	},

	_preview: function( templateName) {
		var dbName =es.params.db
		var tbName = es.params.table
		var xmlField = es.params.field
		var key = es.params.key;
		var linkRoot = es.params.root;
		var url;
		if (dbName == es.params.db && tbName == es.params.table || linkRoot != '') {
		    url = 'GetRecords?DBName=' + dbName + '&TableName=' + tbName + '&FieldList=' +xmlField+ '&Indicator=FieldList&FieldName=' +xmlField+ '&Keys=' + key + '&Template=apps/xes/templates/xslTransform/'+templateName+'&sysdate='+new Date().getTime();
		}
		window.open(url);
	},


	evaluate: function() {
		var len = es.xml.obj.editor.rootDiv.innerHTML.length;
		var slen = ""+len;
		var color = "";
		if (len < es.params.limit1) {
			color = "green";
		} else if (len < es.params.limit2) {
			color = "orange";
		} else {
			color = "red";
		}
		Ext.getCmp("btn-evaluate").getEl().setStyle({backgroundColor: color});
	}

});


es.xml.link = Class.create({
	initialize: function(name, options){
		this.options = options;
		this.editor = this.options.editor;
	},

	refreshInner: function () {
    	var f = $("AnchorContainer");
    	var ih = "<select name=\"ld-values\" id=\"ld-values\" size=\"1\" ";
    	ih += "onchange=\"document.getElementById('ld-url').value = this.value\" >";
		ih += "<option value=\"\"></option>"
    	var anchors = $(RootDiv).select("[csAName]").each ( function (elt) {
    		ih += "<option value=\"#"+elt.getAttribute("csAName")+"\">"+elt.getAttribute("csAName")+"</option>"
    	});
    	ih += "</select>";

    	f.innerHTML = ih;
    },

	prepLinks: function(){

		if ($("innerLinks").descendants() > 0) return;
		var a = [];
		var params = [];
		var dtdElts = this.editor.dtdElts || [];
		for (eltName in dtdElts) {
			var item = dtdElts[eltName];
			if (typeof item == "function") continue;
			if (item.control.startsWith("link")) {
				var p = item.control.indexOf(":");
				item.url = "GetRecords?" + item.control.substr(p + 1).replace(/;/g, "&")
						 + "&OpenerField=ld-keys&DestFields=ld-values";
				var parts = item.control.substr(p + 1).split(";");
				parts.each(function(p){
					var nv = p.split("=");
					if (nv.length == 2) {
						params[nv[0]] = nv[1];
					}
				});
				this.params = params;
				if (!this.params.Root) {
					this.params.Root = es.params.root;
				}

				var link = document.createElement("a");
				link.setAttribute("_name", item.name);
				link.setAttribute("href", item.url);
				link.setAttribute("target", "_blank");
				link.setAttribute("csLink", item.control);
				if (params["XmlField"]) {
					link.setAttribute("csField", params["XmlField"]);
				}
				var desc = item.desc + "  [" + (params["DBName"] || "") + " - " + (params["TableName"] || "") + "]";
				link.update(desc);
				Event.observe(link, "click", this.setLink.bind(this));
				$("innerLinks").appendChild(link);
			}
		}

	},

	setLink: function() {
		//TODO
	},

	updateLink: function(){
		this.editor.prepUndo();
		var range = this.editor.range;
		if ($F('ld-url') != 'http://www.' && $F('ld-url') != '') {
			this._updateUrlLink($F('ld-url'));
		} else if (document.getElementById('ld-values').value != '') {
			var link = $F('ld-link') + ';key=' + $F('ld-keys') + ';';
			this._updateInternalLink(link);
		} else {
			alert($T("NoReturnValue"));
			return;
		}
		this.win.hide();

	},

	_updateUrlLink: function(url){
		var range = this.editor.range;

		if (range.pasteHTML) {
			var html = '<div class="i" name="ILELT" csNodeName="ILELT" csHLink="' + url + '" csText="' + range.text + '">' +
			'<a class="i" href="' + url + '" target="_blank">' + range.text + '</a></div>';
			range.pasteHTML(html);
		} else {
			var a = document.createElement("a");
			$(a).addClassName("i");
			a.setAttribute("href", url);
			a.setAttribute("target", "_blank");
			range.surroundContents(a);

			var e = document.createElement("div");
			$(e).addClassName("i");
			e.setAttribute("name", "ILELT");
			e.setAttribute("csNodeName", "ILELT");
			e.setAttribute("csHLink", url);
			e.setAttribute("csText", a.textContent);
			a.wrap(e);
		}
	},

	_updateInternalLink: function(link){
		var dbName = this.params["DBName"];
		var tbName = this.params["TableName"];
		var key = $F("ld-keys");
		var xmlField = this.params["XmlField"];
		var linkRoot = this.params["Root"];
		var url;
		if ((dbName == es.params.db && tbName == es.params.table || linkRoot != '') && xmlField != '') {
			url = 'Exec?DataFlow=XmlEditor/ShowXmlDoc.dfl&Template=xml/gpreview&DBName=' + dbName + '&TableName=' + tbName +
			'&XmlField=' + xmlField + '&Root=' + linkRoot + '&Key=' + key;
		} else {
			url = 'GetRecords?Template=Records/frmRecord&DBName=' + dbName + '&TableName=' + tbName + '&Code=' + key + '&dtlb=display:none';
		}
		this._updateUrlLink(url);
	}

});



/**
 * delete a column from a table
 */
function _TableDeleteRow( elt) {
	es.xml.obj.editor.prepUndo();
	var wt = new es.xml.tableWrapper(elt);
	wt.rowDelete();

}


/**
 * insert a row into a table
 */
function _TableInsertRow( elt, cleanNew) {
	es.xml.obj.editor.prepUndo();
	var wt = new es.xml.tableWrapper(elt);
	var eltrow = wt.showInsertInTableWin(wt,"row");
	if (eltrow && cleanNew) {
		$(eltrow).select("[name=td]").each(function (ellt) {
			var par = ellt.down("[name=PAR]");
			if (par) {
				par.innerHTML = "";
				while (par.nextSibling) {
					par.parentNode.removeChild(par.nextSibling);
				}
			}
		});
	}
}

/**
 * merge To Cells
 */
function _TableMergeWithBottomCell( elt) {
	es.xml.obj.editor.prepUndo();
	var wt = new es.xml.tableWrapper(elt);
	wt.cellMergeWithBottom();

}


/**
 * merge To Cells
 */
function _TableMergeWithRightCell( elt) {
	var wt = new es.xml.tableWrapper(elt);
	//patch : dont merge with last column
	if (wt.colnum < (wt.cols - 1)) {
		es.xml.obj.editor.prepUndo();
		wt.cellMergeWithRight();
	}

}

/**
 * insert a row into a table
 */
function _TableSplitCell( elt) {
	es.xml.obj.editor.prepUndo();
	var wt = new es.xml.tableWrapper(elt);
	wt.cellSplit();
}




/**
 * delete a column from a table
 */
function _TableDeleteCol( elt) {
	es.xml.obj.editor.prepUndo();
	var wt = new es.xml.tableWrapper(elt);
	wt.columnDelete();
}


/**
 * insert a column from a table
 */
function _TableInsertCol( elt) {
	es.xml.obj.editor.prepUndo();
	var wt = new es.xml.tableWrapper(elt);
	wt.showInsertInTableWin(wt,"col");
}


function _tableEditionShowHideButtons( elt) {
	var table= $(elt).up("table");
	var dsp = 'none';
	var first = $(table).down("[tableEditionButton]");
	if (first) {
		if (first.style.display == "none") {
			dsp = "block";
		}
	}
	$(table).select("[tableEditionButton]").each( function(elt2) {
		if((elt.name == "td") && (dsp == "block")) {
			elt2.style.display = "inline";
		}
		else {
			elt2.style.display = dsp;
		}
		$(elt2).select("*[isButton]").each(function (elt3) {
			var ellt = new Ext.Element(elt3);
			elt3.style.display = dsp;
		});
	});

}

function _tableEditionDelete( elt) {
	var table= $(elt).up("TABLE");
	// suite à ajout div autour table
	table=table.parentNode;
	Ext.Msg.confirm($T("Suppress") , $T("Confirm you remove this table ") , function(btn, text){
		  if (btn == 'yes'){
			  es.xml.obj.editor.prepUndo();
	  		table.parentNode.removeChild(table);
		  }
	});
}



/**
 * Create the human interface object
 */
es.xml.tableWrapper = Class.create({

	initialize: function(elt){
		selectedelt=elt;
		var elt1 = $(elt).up("td");
		var elt2 = $(elt).up("th");
		this.eltcurcell = null;
		this.eltcurrow = $(elt).up("tr");
		this.elttable = this.eltcurrow.parentNode;
		var eltrow = this.elttable.childNodes[0];
		this.rows = this.elttable.childNodes.length;
		this.cols = eltrow.childNodes.length;

		this.extent = null;
		this.extentElt = null;
		this._buildExtentTable();

		this.rownum = -1;
		this.colnum = -1;
		for (var i = 0; (i < this.rows) && (this.colnum == -1); i++) {
			if (this.elttable.childNodes[i] == this.eltcurrow) {
				this.rownum = i;
				for (var j = 0; (j < this.cols) && (this.colnum == -1); j++) {
					if (elt1) {
						if (this.extentElt[this.rownum][j] == elt1) {
							this.eltcurcell = elt1;
							this.colnum = j;
						}
					}
					if (elt2) {
						if (this.extentElt[this.rownum][j] == elt2) {
							this.eltcurcell = elt2;
							this.colnum = j;
						}
					}
				}
			}
		}

		this.eltnextrow = null;
		if (this.rownum < (this.rows-1)) {
			this.eltnextrow = this.elttable.childNodes[this.rownum+1];
		}


	},


	_initExtent : function () {
		var extents = new Array();
		for (var i = 0; i < this.rows; i++) {
			extents[i] = new Array()
			for (var j = 0; j < this.cols; j++) {
				extents[i][j] = -1;
			}
		}
		return extents;
	},

	_buildExtentTable : function () {
		this.extent = this._initExtent( this.rows, this.cols);
		this.extentElt = new Array();
		for (var i = 0; i < this.rows; i++) {
			this.extentElt[i] = new Array()
		}

		for (var i= 0; i < this.rows; i++) {
			var posU = i;
			var posV = 0;
			var row = this.elttable.childNodes[i];
			for (var j= 0; j < row.childNodes.length; j++) {
				var eltcell = row.childNodes[j];
				var rspn = parseInt('0' + eltcell.getAttribute('rowspan'), 10);
				var cspn = parseInt('0' + eltcell.getAttribute('colspan'), 10);
				if (rspn < 1) {
					rspn = 1;
				}
				if (cspn < 1) {
					cspn = 1;
				}
				while ((this.extent[posU][posV] != -1)&&(posV<this.cols)) {
					posV ++;
				}
				for (var u= 0; u < rspn; u++) {
					for (var v= 0; v < cspn; v++) {
						this.extent[posU+u][posV+v] = ((u==0)&&(v==0))?1:0;
						this.extentElt[posU+u][posV+v] = eltcell;
					}
				}
				posV += cspn;
			}
		}
	},



	listOverlappingCellsOnThisCol : function ( col) {
		var elems = new Array();

		for ( var u = 0; (u < this.rows) ; u++) {
			var val = this.extent[u][col];
			if (val == 0) {
				var eltcell = this.extentElt[u][col];
				var rspn = parseInt('0' + eltcell.getAttribute('colspan'), 10);
				if (rspn > 1) {
					elems.push(eltcell);
				}
				var elttmp = eltcell;
				var brow = u;
				while (elttmp == eltcell) {
					elttmp = null;
					//spanned cell;
					brow ++;
					if (brow < rows) {
						elttmp = this.extentElt[brow][col];
					}
				}
				u = brow -1;
			}
		}
		return elems;
	},

	listOverlappingCellsOnThisRow : function( row) {
		var elems = new Array();

		for ( var v = 0; (v < this.cols) ; v++) {
			var val = this.extent[row][v];
			if (val == 0) {
				//spanned cell
				var eltcell = this.extentElt[row][v];
				var rspn = parseInt('0' + eltcell.getAttribute('rowspan'), 10);
				if (rspn > 1) {
					elems.push(eltcell);
				}
				var elttmp = eltcell;
				var bcol = v;
				while (elttmp == eltcell) {
					elttmp = null;
					//spanned cell;
					bcol ++;
					if (bcol < this.cols) {
						elttmp = this.extentElt[row][bcol];
					}
				}
				v = bcol -1;
			}
		}
		return elems;
	},


	/**
	 * delete a column from a table
	 */
	_findFollowingCellOnRow : function ( row, elt) {
		var ret = null;

		for(var i = 0; (i < this.cols) && (ret == null); i++) {
			if (this.extentElt[row][i] == elt) {
				while ((i < this.rows) && (ret == null)) {
					i++;
					if (this.extentElt[row][i] != elt) {
						ret = this.extentElt[row][i];
					}
				}
			}
		}
		return ret;
	},


	/**
	 * delete a column from a table
	 */
	rowDelete : function () {
		var i = 0;
		if  (this.rows<3)
			return;
		do {
			var curelt = this.extentElt[this.rownum][i];
			var rspn = parseInt('0' + curelt.getAttribute('rowspan'), 10);

			if (this.extent[this.rownum][i] == 1) {
				var curelt = this.extentElt[this.rownum][i];
				if (rspn > 1) {
					curelt.setAttribute('rowspan', (rspn-1));
					if (this.eltnextrow) {
						//on decremente le rowspan et on insere une copie dans la ligne suivante
						//on cherche la position ou insérer la nouvelle cellule
						var nextNode = this._findFollowingCellOnRow( this.rownum+1, curelt);
						this.eltnextrow.insertBefore( curelt.clone(true), nextNode);
					}
				}
				i++;
				while ((i <this.cols) && (this.extentElt[this.rownum][i] == curelt)) {
					i++;
				}
			}
			else {
				if (rspn > 1) {
					curelt.setAttribute('rowspan', (rspn-1));
				}
				else {
					curelt.removeAttribute('rowspan');
				}
				i++;
				while ((i <this.cols) && (this.extentElt[this.rownum][i] == curelt)) {
					i++;
				}
			}
		} while (i < this.cols);
		this.elttable.removeChild(this.eltcurrow);
		this.controlMergedCells();
	},


	/**
	 * insert a row into a table
	 */

	rowInsert : function (insertType) {

		var eltnewrow = this.eltcurrow.cloneNode(true);
		// vidage des par
		var pars = Ext.get(eltnewrow).query("[name=PAR]");
		for(i=0;i<pars.length;i++){
			pars[i].innerHTML="";
		}

		for (var u = (this.eltcurrow.childNodes.length-1); u >= 0; u--) {
			var eltcell = this.eltcurrow.childNodes[u];
			var rspn = parseInt('0' + eltcell.getAttribute('rowspan'), 10);
			if (rspn > 1) {
				// on est sur une cellule rowspan
				//on incremente le rowspan et on supprime celle de la ligne suivant (currow)
				eltnewrow.childNodes[u].setAttribute('rowspan', (rspn+1));
				this.eltcurrow.removeChild( eltcell);
			}
		}

		var elems = this.listOverlappingCellsOnThisRow( this.rownum)

		if (insertType=='before')
			this.elttable.insertBefore( eltnewrow, this.eltcurrow);
		else{//insert after
			if( this.eltcurrow.nextSibling)
				this.elttable.insertBefore(eltnewrow, this.eltcurrow.nextSibling);
			else
				this.elttable.appendChild(eltnewrow);
		}

		if (elems) {
			if (elems.length > 0) {
				for (var u = 0; u < elems.length;u++) {
					var eltc = elems[u];
					var rspn = parseInt('0' + eltc.getAttribute('rowspan'), 10);
					if (rspn > 1) {
						eltc.setAttribute('rowspan', (rspn+1))
					}
				}
			}
		}
		return eltnewrow;
	},

	/**
	 * merge To Cells
	 */
	cellMergeWithBottom : function () {
		var nextcell = null;
		var nextrow = null;
		//go down to next cell
		for (var j = this.rownum +1; (j < this.rows) && (!nextcell); j++) {
			if (this.extentElt[j][this.colnum] != this.eltcurcell) {
				if (this.extent[j][this.colnum]  == 1) {
					var cspn1 = parseInt('0' + this.eltcurcell.getAttribute('colspan'), 10);
					var cspn2 = parseInt('0' + this.extentElt[j][this.colnum].getAttribute('colspan'), 10);
					if (cspn1 == cspn2) {
						nextcell = this.extentElt[j][this.colnum];
						nextrow = j;
					}
					else {
						Ext.MessageBox.alert($T("merge aborted"), $T("Cells widths differs !"));
						// quick exit
						j=this.rows;
					}
				}
				else {
					Ext.MessageBox.alert($T("merge aborted"), $T("Cells are not on same col !"));
					// quick exit
					j=this.rows;
				}
			}
		}

		if (nextcell) {
			var rspn1 = parseInt('0' + this.eltcurcell.getAttribute('rowspan'), 10);
			var rspn2 = parseInt('0' + nextcell.getAttribute('rowspan'), 10);
			if(rspn1 < 1) { rspn1 = 1; }
			if(rspn2 < 1) { rspn2 = 1; }
			this.eltcurcell.setAttribute('rowspan', (rspn1+rspn2));

			var curcell=this.eltcurcell;
			var pars = Ext.get(nextcell).query("[name=PAR]");
			for(i=0;i<pars.length;i++){
				curcell.down("[name=td]").appendChild(pars[i]);
			}

			//this.extentElt[nextrow][this.colnum]=null;// si merged element purgé
			this.extent[nextrow][this.colnum]=0;// si span alors 0
			nextcell.parentNode.removeChild(nextcell);

		}
		this.controlMergedCells();
	},


	/**
	 * merge cell with its right neighbour
	 */
	cellMergeWithRight : function () {
		var nextcell = null;
		var nextcol = null;
		//go right to next cell
		var i = this.colnum;
		while ((i < this.cols) && (this.extentElt[this.rownum][i] == this.eltcurcell)) {
			i++;
		}

		if (i < this.cols) {
			if (this.extent[this.rownum][i]  == 1) {
				var rspn1 = parseInt('0' + this.eltcurcell.getAttribute('rowspan'), 10);
				var rspn2 = parseInt('0' + this.extentElt[this.rownum][i].getAttribute('rowspan'), 10);
				if (rspn1 == rspn2) {
					nextcell = this.extentElt[this.rownum][i];
					nextcol=i;
				}
				else {
					Ext.MessageBox.alert($T("merge aborted"), $T("cells heights differs !"));
					// quick exit
					i=this.cols;
				}
			}
			else {
				Ext.MessageBox.alert($T("merge aborted"), $T("cells are not on same row !"));
				// quick exit
				i=this.cols;
			}
		}

		if (nextcell) {
			var cspn1 = parseInt('0' + this.eltcurcell.getAttribute('colspan'), 10);
			var cspn2 = parseInt('0' + nextcell.getAttribute('colspan'), 10);
			if(cspn1 < 1) { cspn1 = 1; }
			if(cspn2 < 1) { cspn2 = 1; }
			this.eltcurcell.setAttribute('colspan', (cspn1+cspn2));

			var curcell=this.eltcurcell;
			var pars = Ext.get(nextcell).query("[name=PAR]");

			for(i=0;i<pars.length;i++){
				curcell.down("[name=td]").appendChild(pars[i]);
			}
			this.extent[this.rownum][nextcol]=0;// si span alors 0
			nextcell.parentNode.removeChild(nextcell);
		}
		this.controlMergedCells();

	},

	/** control if all cells of col or of row are merged
		if true change col or row properties
	 */
	controlMergedCells : function() {
		// horizontal
		for (var row = 0 ; row < this.rows ; row++){
			var sumH=0;
			for (var col = 0 ;col <  this.cols -1 ; col ++)
				sumH+=this.extent[row][col];
			if (sumH==0){// row sans cellules
				var eltrow = this.elttable.childNodes[row];
				this.elttable.removeChild(eltrow);
				// row précédents modif rowspan des celulles
				var selrow=row-1;
				while (selrow > 0){
					eltrow = this.elttable.childNodes[selrow];
					for (var cell=0;cell<eltrow.childNodes.length-1;cell++){
						eltcell= eltrow.childNodes[cell];
						var rowspan = parseInt('0' + eltcell.getAttribute('rowspan'), 10);
						if (rowspan > row-selrow) rowspan--;
						if (rowspan ==0) rowspan=1;
						eltcell.setAttribute('rowspan',rowspan);
					}
					selrow--;
				}


			}
		}
		// vertical
		for (var col = 0 ; col < this.cols-1 ; col++){
			var sumV=0;
			for (var row = 1 ;row <  this.rows ; row ++)
				sumV+=this.extent[row][col];

			if (sumV==0){// colonne sans cellules
				// suppression colone uniquement du row 0 (entete)
				var eltcol = this.elttable.childNodes[0].childNodes[col];
				this.elttable.childNodes[0].removeChild(eltcol);
				// colonnes précédentes modif colspan des cellules
				for (var selrow = 1 ;selrow <  this.rows ; selrow ++)	{
					var eltrow = this.elttable.childNodes[selrow];
					for (var selcol = 0 ;selcol <  col ; selcol ++)	{
						eltcell= eltrow.childNodes[selcol];
						if (eltcell){
							var colspan = parseInt('0' + eltcell.getAttribute('colspan'), 10);
							if (colspan > col-selcol)colspan--;
							if (colspan ==0) colspan=1;
							eltcell.setAttribute('colspan',colspan);
						}
					}
				}
			}
		}
	},
	/**
	 * split a cell
	 */
	cellSplit : function() {
		var cspn = parseInt('0' + this.eltcurcell.getAttribute('colspan'), 10);
		var rspn = parseInt('0' + this.eltcurcell.getAttribute('rowspan'), 10);
		if(cspn < 1) { cspn = 1; }
		if(rspn < 1) { rspn = 1; }
		this.eltcurcell.removeAttribute('colspan');
		this.eltcurcell.removeAttribute('rowspan');
		for(var u = 0; u < rspn; u++) {
			var eltnextrow = this.elttable.childNodes[this.rownum+u];
			var eltnext = this._findFollowingCellOnRow( this.rownum+u, this.eltcurcell);
			for(var v = 0; v < cspn; v++) {
				if ((u!=0)||(v!=0)) {
					eltnextrow.insertBefore(this.eltcurcell.cloneNode(true), eltnext)
				}
			}
		}
	},


	/**
	 * delete a column from a table
	 */
	columnDelete : function () {
		var i = 0;
		if  (this.cols<3)
			return;

		do {
			var curelt = this.extentElt[i][this.colnum];

			if (this.extent[i][this.colnum] == 1) {
				var curelt = this.extentElt[i][this.colnum];
				var clspn = parseInt('0' + curelt.getAttribute('colspan'), 10);
				if (clspn > 1) {
					curelt.setAttribute('colspan', (clspn-1));
				}
				else {
					curelt.parentNode.removeChild(curelt);
				}
				i++;
				while ((i <this.rows) && (this.extentElt[i][this.colnum] == curelt)) {
					i++;
				}
			}
			else {
				var clspn = parseInt('0' + curelt.getAttribute('colspan'), 10);
				if (clspn > 1) {
					curelt.setAttribute('colspan', (clspn-1));
				}
				else {
					curelt.removettribute('colspan');
				}
				i++;
				while ((i <this.rows) && (this.extentElt[i][this.colnum] == curelt)) {
					i++;
				}
			}
		} while (i < this.rows);

		this.controlMergedCells();
	},




	/**
	 * insert a column into a table
	 */

	columnInsert : function (insertType) {


		var i = 0;
		do {
			var elt = this.extentElt[i][this.colnum];
			var curelt = this.extentElt[i][this.colnum];
			if (this.extent[i][this.colnum] == 1) {
				var clspn = parseInt('0' + curelt.getAttribute('colspan'), 10);
				if (clspn > 1) {
					curelt.setAttribute('colspan', (clspn+1));
				}
				else {
	    			var newcell = this.extentElt[i][this.colnum].cloneNode(true);
					var par = newcell.down("[name=PAR]");
					if (par) {
						par.innerHTML = "";
						while (par.nextSibling) {
							par.parentNode.removeChild(par.nextSibling);
						}
					}
	    			if (insertType=='before')
						this.extentElt[i][this.colnum].parentNode.insertBefore(newcell, this.extentElt[i][this.colnum]);
					else {
						if( this.extentElt[i][this.colnum].nextSibling)
							this.extentElt[i][this.colnum].parentNode.insertBefore(newcell,  this.extentElt[i][this.colnum].nextSibling);
						else
							this.extentElt[i][this.colnum].parentNode.appendChild(newcell);
					}
				}
				i++;
				while ((i <this.rows) && (this.extentElt[i][this.colnum] == curelt)) {
					i++;
				}
			}
			else {
				i++;
				while ((i <this.rows) && (this.extentElt[i][this.colnum] == curelt)) {
					i++;
				}
				var clspn = parseInt('0' + curelt.getAttribute('colspan'), 10);
				if (clspn < 1) {
					clspn = 1;
				}
				curelt.setAttribute('colspan', (clspn+1));
			}
		} while (i < this.rows);
	},

	showInsertInTableWin : function(parent,type){

		var win = new Ext.Window({
			layout: 'fit',
			width: "200",
			height: "auto",
			title: $T("Insertion") + " "+(type=='col'? $T('column'):$T('line'))+" :",
			resizable: false,
			plain: true,
			border: false,
			buttons:[{
				text:"Avant",
				formBind: true,
				handler:function(){
					win.close();
					if (type=="col") parent.columnInsert('before');
					else  parent.rowInsert('before');
					}
				}, {
				text:$T("Aprés"),
				formBind: true,
					handler:function(){
					win.close();
					if (type=="col") parent.columnInsert('after');
					else  parent.rowInsert('after');

				}
			}]
		});
		win.show();
	}
});



// id  : button id
// boo : boolean
function disableBouton(id, boo) {
		Ext.getCmp(id).setDisabled(boo);
	}

function showBouton(id, boo) {
		Ext.getCmp(id).setVisible(boo);
}


var _timeLog = "";
var logStart = null;

function eslog( mess) {
	var t = (new Date()).getTime();
	if (logStart == null) {
		logStart = t;
	}
	_timeLog += (t-logStart) + " ms " + mess + "\r\n";
}

function geteslog() {
	return _timeLog;
}

function replaceBasicsEntities(text) {
	var txt = text.replace(/&/g, "&amp;");
	txt = txt.replace(/</g, "&lt;");
	txt = txt.replace(/>/g, "&gt;");
	txt = txt.replace(/\"/g, "&quot;");
	txt = txt.replace(/\'/g, "&apos;");
	return txt;
	}
