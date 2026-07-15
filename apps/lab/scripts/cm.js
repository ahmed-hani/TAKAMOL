var cm = {};

Ext.onReady(function(){
    Ext.QuickTips.init();
    Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-2.0/resources/images/default/s.gif";
    initLayout();
    initFolderTree();
    initDragAndDrop();
});

function initLayout(){
    viewport = new Ext.Viewport({
        layout: "border",
        items: [{
            region: "center",
            layout: "border",
            id: "center",
            title: "Content",
            width: "100%",
            items: [{
            	region: "west",
            	layout: "border",
            	title: "Elements",
            	width: "30%",
                split: true,
                collapsible: true,
                items: [{
                	region: "north",
                	height: 26,
                	items: [{
                        xtype: "toolbar",
                        id: "toolbar",
                        items: [{
                            xtype: "tbbutton",
                            text: "Add",
                            handler: showAddForm
                        }, {
                            xtype: "tbbutton",
                            text: "Refresh"
                        }]
                	}]
                }, {
                	region: "center",
                	html: "<div id='elts-panel'></div>"
                }]
        	}, {
        		region: "center",
            	title: "Objects",
            	layout: "border",
            	items: [{
            		region: "north",
            		height: 26,
            		xtype: "toolbar",
            		items: [{
            			xtype: "tbbutton",
            			text: "Edit",
            			handler: editObject
            		}, {
            			xtype: "tbbutton",
            			text: "Delete",
            			handler: deleteObject
            		}]
            	}, {
            		region: "center",
            		html: "<div id='obj-panel'></div>"
            	}, {
            		region: "south",
            		title: "Documents",
                	collapsible: true,
            		height: 150,
            		html: "<div id='docs-panel'></div>"
            	}]
            }] 
        }, {
            region: "west",
            id: "west",
            title: "Folders",
            width: 200,
            split: true,
            collapsible: true,
            height: "100%"
        }, {
        	region: "south",
        	id: "south",
        	title: "Notifications",
        	height: 100,
        	split: true,
        	collapsible: true,
        	html: "<div id='notifs'></div>"
        }]
    });
    cm.center = viewport.findById("center").body.dom;
    cm.west   = viewport.findById("west").body.dom;
    cm.south  = viewport.findById("south").body.dom;
}

function initDragAndDrop() {
	var dropzone = document.getElementById("docs-panel");
	
	dropzone.addEventListener("dragover", function(event) {
		if (cm.objectURI) {
			$(dropzone).addClass("dragover");
			//event.dataTransfer.dropEffect = "copy";
		}
		event.preventDefault();
	}, true);
	
	dropzone.addEventListener("dragleave", function(event) {
		$(dropzone).removeClass("dragover");
		event.preventDefault();
	}, true);
	
	dropzone.addEventListener("drop", function(event) {
		event.preventDefault();
		if (cm.objectURI) {
			var files = event.dataTransfer.files;
			for (var i = 0; i < files.length; i++) {
				upload(files[i]);
			}
		}
		$(dropzone).removeClass("dragover");
	}, true);
}


function initFolderTree() {
	cm.tree = new es.TreePanel({
        el: cm.west,
        animate: true, 
        enableDD: true,
        containerScroll: true,
        allowEdit: true,
        allowRemoveParent: false,
        newNodeText: "new folder",
        autoScroll: true,
        dropConfig: {appendOnly:true},
        height: "100%"
    });

	$.get("ws/node/get", {dbName: "dPortal", maxLevel: "2"}, function(data) {
		var rootNode = $(data.documentElement).children("NODE");
		if (rootNode.length > 0) {
		    cm.root = new Ext.tree.TreeNode({text: rootNode.children("LABEL").text(), draggable: false, id: "node-" + rootNode.children("NODEID").text()});
		    cm.tree.setRootNode(cm.root);
		}
		rootNode.children("NODE").each(function() {
			createNode($(this), cm.root);
		});
	    cm.tree.render();
	    cm.root.expand();
	});
	
	cm.tree.editor.on("complete", function(editor, value, startValue) {
		if (value == startValue) return;
		var node = editor.editNode;
		var id = node.parentNode.id.substr(5);
		if (node.id.substr(0, 5) == "node-") {
			es.folder.renameNode("dPortal", id, value, {notif: "Rename folder [" + startValue + "] to [" + value + "]"});
//			$.get("ws/node/rename", {dbName: "dPortal", nodeId: node.id.substr(5), newName: value}, function(data) {
//				notify("Rename folder <b>" + startValue + "</b> to <b>" + value + "</b>");
//			});
		} else {
			es.folder.addNode("dPortal", value, id);
//			$.get("ws/node/add", {dbName: "dPortal", parentId: node.parentNode.id.substr(5), name: value}, function(data) {
//				node.id = "node-" + $("node", data).attr("id");
//				notify("Add folder <b>" + value + "</b> - ID = " + node.id.substr(5));
//			});
		}
	});
	
	cm.tree.on("beforemove", function(tree, node, oldParent, newParent) {
		cm.tree._moving = true;
		$.get("ws/node/move", {dbName: "dPortal", nodeId: node.id.substr(5), parentId: newParent.id.substr(5)}, function(data) {
			var result = $("result", data).text().toLowerCase();
			if (result == "true") {
				notify("Move folder <b>" + node.text + "</b> from <b>" + oldParent.text + "</b> to <b>" + newParent.text + "</b>");
			} else {
				return false;
			}
		});
	});

	cm.tree.on("beforeremove", function(tree, parent, node) {
		if (cm.tree._moving) {
			cm.tree._moving = false;
		} else {
			$.get("ws/node/delete", {dbName: "dPortal", nodeId: node.id.substr(5)}, function(data) {
				var result = $("result", data).text().toLowerCase();
				if (result == "true") {
					notify("Delete folder <b>" + node.text + "</b>");
				} else {
					return false;
				}
			});
		}
	});
	
	cm.tree.on("click", function(node, e) {
		if (cm.tree._moving) return;
		cm.currentNode = node;
		$("#elts-panel").load("ws/node/get", {dbName: "dPortal", nodeId: node.id.substr(5), tm: "apps/lab/templates/folder-elts.htm"});
	});
	
}

function createNode(respNode, parentNode) {
	var exp = respNode.children("NODE").length > 0;
	var tn = new Ext.tree.TreeNode({text: respNode.children("LABEL").text(), draggable: true, id: "node-" + respNode.children("NODEID").text(), expandable: exp});
	if (exp) {
        tn.on("beforeexpand", function (node, deep, anim) {
            if (!node.hasChildNodes()) {
            	$.get("ws/node/get", {dbName: "dPortal", maxLevel: "2", nodeId: node.id.substr(5)}, function(data) {
            		$(data.documentElement).children("NODE").children("NODE").each(function() {
            			createNode($(this), node);
            		});
            		
            	});
            }
        });
	}
	parentNode.appendChild(tn);
}

function showObject(uri, linkId) {
	cm.objectURI = uri;
	cm.linkId = linkId;
	if ($("#hid-loader").length == 0) {
		$("body").append("<div id='hid-loader' style='display: none'></div>");
	}
	$("#hid-loader").load("ws/obj/get", {object: uri, tm: "apps/lab/templates/obj-view.htm"}, function() {
		$("#obj-panel").html($("#hid-loader > #obj-fields"));
		$("#docs-panel").html($("#hid-loader > #obj-docs"));
	});
}

function editObject() {
	if (!cm.objectURI) {
		alert("Please select an object to edit");
		return;
	}
	$("#obj-panel").load("ws/obj/get", {object: cm.objectURI, tm: "apps/lab/templates/obj-edit.htm"});
}

function showDocHistory(uri) {
    var win = new Ext.Window({
        layout: 'fit',
        title: "Document History",
        width: 660,
        height: 460,
        closeAction: 'close',
        plain: true,
        autoLoad: "ws/doc/history?doc=" + uri + "&tm=apps/lab/templates/doc-history.htm"
    });
	win.show();
}

function deleteDoc(uri, elt) {
	if (confirm("Do you want to delete this document ?")) {
		es.doc.deleteDocument(uri, {func: function() {
			$($(elt).parents("tr")[0]).remove();}
		});
//		$.get("ws/doc/delete", {doc: uri}, function(data) {
//			var result = $("result", data).text().toLowerCase();
//			if (result == "true") {
//				notify("Delete document <b>" + uri + "</b>");
//				$($(elt).parents("tr")[0]).remove();
//			}
//		});
	}
}

function showDoc(uri) {
	var url = "AisManager?Action=ViewDoc&Page=1&Format=image/jpeg&VisuMode=Direct&Location=" + uri;
	window.open(url, "_blank");
}

function deleteObject() {
	var uri = cm.objectURI;
	if (confirm("Do you want to delete this object ?")) {
		$.get("ws/obj/delete", {object: uri, nodeId: cm.currentNode.id.substr(5), linkId: cm.linkId}, function(data) {
			var result = $("result", data).text().toLowerCase();
			if (result == "true") {
				notify("Delete object <b>" + uri + "</b>");
				$("#elts-panel div[_uri=" + uri + "]").remove();
				$("#obj-panel").empty();
				$("#docs-panel").empty();
			}
		});
	}
}

function unlinkObject(elt) {
	var linkId = $(elt).parent().attr("_id");
	if (cm.currentNode) {
		$.get("ws/node/unlink", {dbName: "dPortal", nodeId: cm.currentNode.id.substr(5), linkId: linkId}, function(data) {
			var result = $("result", data).text().toLowerCase();
			if (result == "true") {
				notify("Unlink object <b>" + $(elt).prev().text() + "</b>");
				$("#elts-panel div[_id=" + linkId + "]").remove();
			}
		});
	}
}

function showAddForm() {
	if (!cm.currentNode) {
		alert("Please select a folder first");
		return;
	}

	$("#obj-panel").load("ShowPage?Template=apps/lab/templates/obj-add.htm");
	$("#docs-panel").empty();
}

function addObject() {
	var nodeId = cm.currentNode.id.substr(5);
	var a = [];
	var objName = "";
	$("#obj-form [_fn]").each(function() {
		var fn = $(this).attr("_fn"); 
		a.push("<" + fn + ">" + $(this).val() + "</" + fn + ">");
		if (fn == "TITRE") {
			objName = $(this).val();
		}
	});
	var xml = "<Attributes>" + a.join("") + "</Attributes>";
	$.post("ws/obj/add", {dbName: "dPortal", profile: "esprf:///dPortal/facture/", table: "esdb://dPortal/ESDMS_DEMO", name: objName, nodeId: nodeId, props: xml}, function() {
		notify("Add a new data object");
		$("#obj-panel").empty();
		$("#elts-panel").load("ws/node/get", {dbName: "dPortal", nodeId: nodeId, tm: "apps/lab/templates/folder-elts.htm"});
	});
}

function modifyObject() {
	var a = [];
	$("#obj-form [_fn]").each(function() {
		var fn = $(this).attr("_fn"); 
		a.push("<" + fn + ">" + $(this).val() + "</" + fn + ">");
	});
	var xml = "<Attributes>" + a.join("") + "</Attributes>";
	$.post("ws/obj/modify", {dbName: "dPortal", profile: "esprf:///dPortal/facture/", object: cm.objectURI, props: xml}, function() {
		notify("Modify the current data objet");
		showObject(cm.objectURI, cm.linkId);
	});
}

function notify(msg) {
	msg = msg.replace(/\[/, "[<b>");
	msg = msg.replace(/\]/, "</b>]");
	$("#notifs").prepend("<div class='msg'><span class='time'>" + new Date().format("G:i:s") + "</span><span class='text'>" + msg + "</div>");
}

es.notify = notify;

function upload(file) {
	var fileName = file.name;
	var fileSize = file.size;
	var fileData;
	if (file.getAsBinary) {
		fileData = file.getAsBinary();
	}

	var boundary = "xxxxxxxxx";
	var uri = "ws/obj/addDoc?object=" + cm.objectURI + "&file=" + fileName;

	var xhr = new XMLHttpRequest();

	xhr.open("POST", uri, true);
	if (fileData) {
		xhr.setRequestHeader("Content-Type", "multipart/form-data, boundary=" + boundary);
	} else {
		xhr.setRequestHeader('Content-Type', 'multipart/form-data');
	}
	//xhr.setRequestHeader("Content-Length", fileSize);  

	xhr.onreadystatechange = function() {
		if (xhr.readyState == 4) {
			if ((xhr.status >= 200 && xhr.status <= 200) || xhr.status == 304) {
				if (xhr.responseText != "") {
					alert(xhr.responseText); // display response.  
				} else {
					$("#docs-panel").load("ws/obj/get", {object : cm.objectURI, tm : "apps/lab/templates/obj-docs.htm"});
					notify("Add the file <b>" + fileName + "</b> to the current object");
				}
			}
		}
	}

	if (fileData) {
		var body = "--" + boundary + "\r\n";
		body += "Content-Disposition: form-data; name='fileId'; action='uploadDocument'; id='esdb://dPortal/ESDMS_DEMO/70'; filename='"	+ fileName + "'\r\n";
		body += "Content-Type: application/octet-stream\r\n\r\n";
		body += fileData + "\r\n";
		body += "--" + boundary + "--";
		
		xhr.sendAsBinary(body);
	} else {
		xhr.send(file);
	}
	return true;
}