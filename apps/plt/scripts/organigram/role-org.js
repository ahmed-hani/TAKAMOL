var tree, tree2, root, root2, dialog, curOrgName;
var xml = [];
var tbText;
var movedNbr = 0;

function init() {
    initToolBar();
    initTrees("-");
}

function initTrees(orgName) {
    var Tree = Ext.tree;
    Ext.QuickTips.init();
    
    if (dialog && dialog.isVisible()) {
        dialog.hide();
    }
    updateCurOrgName(orgName);
    
    Element.update("tree", "");
    //Element.update("tree2", "");

    tree = new Tree.TreePanel('tree', {
        animate:true, 
        enableDD:false,
	    enableDrag:false,
        containerScroll: true,
        dropConfig: {appendOnly:false}
    });
    
    // set the root node
    root = new Tree.TreeNode({
        text: 'Organisation', 
        draggable: false, // disable root node dragging
        id: 'dest'
    });
    tree.setRootNode(root);    
    // render the tree
    tree.render();
    root.expand(false, /*no anim*/ false);
                
    //tree2 = new Tree.TreePanel('tree2', {        animate:true,         enableDrag:true,        containerScroll: true    });
    
    // set the root node
   // root2 = new Tree.TreeNode({
//text: 'Roles', 
   //     draggable: false, // disable root node dragging
   //     id: 'source'
   // });
   // tree2.setRootNode(root2);    
    // render the tree
    //tree2.render();
  //  root2.expand(false, /*no anim*/ false);
    
    var params = "DataFlow=apps/core/flows/getOrg.dfl&Template=apps/plt/templates/organigram/roles&OrgName=" + orgName;
    new Ajax.Updater("resp", "Exec", {method: 'get', evalScripts: true, parameters: params});
}

function initToolBar() {
    var tb = new Ext.Toolbar("toolbar");
    //tb.addButton({text: trNew, icon: "apps/core/images/role/new.png", cls: "x-btn-text-icon", handler: newOrg});
    tb.addButton({id: "openBtn", text: trOpen, icon: "apps/core/images/role/open.png", cls: "x-btn-text-icon", handler: showOpenDialog});
    //tb.addButton({text: trSave, icon: "apps/core/images/role/save.gif", cls: "x-btn-text-icon", handler: saveOrg});
    //tb.addButton({id: "saveAsBtn", text: trSaveAs, icon: "apps/core/images/role/save.gif", cls: "x-btn-text-icon", handler: showSaveAsDialog});
   // tb.addButton({id: "deleteBtn", text: trDelete, icon: "apps/core/images/role/delete.png", cls: "x-btn-text-icon", handler: deleteOrg});
    
    tb.addSeparator();
    tb.addSpacer();
    var span = document.createElement("span");
    Element.update(span, trOrgName + ' : <span id="orgName-span">-</span>');
    tbText = tb.addElement(span);
}

function arrangeOrgTree() {
    while (true) {
        movedNbr = 0;
        try {
            var divs = $("hd-div").childNodes;
            if (divs.length == 0) break;
            for (var i = 0; i < divs.length; i++) {
                var div = divs[i];
                var parRole = div._par; 
                if (parRole == "-" || parRole == "") {
                    parRole = "dest";
                }
                var parNode = tree.getNodeById(parRole);
                if (parNode) {
                    var node = new Ext.tree.TreeNode({
                        text: div._name,
                        draggable: true,
                        id: div._name,
                        qtip: div._desc,
                        parentRole: parRole
                    })
                    parNode.appendChild(node);
                    div._del = true;                   
                    movedNbr++; 
                } else {
                    div._del = false;
                }
            }
            
            for (var i = divs.length - 1; i >= 0; i--) {
                if (divs[i]._del) {
                    Element.remove(divs[i]);
                }
            }            
            //root.cascade(arrangeNode);
        } catch (e) {}
        if (movedNbr == 0) break;
    }
    root.expand(true, false);
}

function arrangeNode(node) {
    if (!node) {
        return;
    }
    var parRole = node.attributes["parentRole"];
    if (parRole && parRole != "-" && parRole != "dest") {
        var parNode = tree.getNodeById(parRole);
        if (parNode && parNode != node.parentNode) {
            parNode.appendChild(node);
            movedNbr++;
        }
    }
}
/*function addRole(name, desc) {
    var node = new Ext.tree.TreeNode({
        text: name,
        draggable: true,
        id: name,
        qtip: desc
    })
	var node2 = new Ext.tree.TreeNode({
        text: name,
        draggable: false,
        id: name,
        qtip: desc
    })
	node.appendChild(node2);
    root2.appendChild(node);
}*/

function addOrgRole(name, desc, par) {
   
	var hd = $("hd-div");
    
    var div = document.createElement("div");
    div._name = name;
    div._desc = desc;
    div._par = par;
    hd.appendChild(div);
  
	//alert(hd.outerHTML)
    /*
    var node = new Ext.tree.TreeNode({
        text: name,
        draggable: true,
        id: name,
        qtip: desc,
        parentRole: par
    })
    root.appendChild(node);
    */
}

function newOrg() {
    initTrees();
}

function updateCurOrgName(orgName) {
    curOrgName = orgName;
    if ($("orgName-span")) {
        Element.update("orgName-span", orgName);
    }
}

function saveOrgAs(orgName) {
    updateCurOrgName(orgName);
    saveOrg();
}

function saveOrg() {
    if (curOrgName && curOrgName != "" && curOrgName != "-") {
        xml = [];
        xml.push("<roles>");
        root.cascade(saveNode);
        xml.push("</roles>");
        var str = "XmlString=" + escape(xml.join("\n"));
        updateTable(str);
    } else {
        showSaveAsDialog();
    }
}


function saveNode(node) {
    if (node.id != "dest") {
       
        xml.push('  <role roleName="' + node.id + '" parentRole="' + node.parentNode.id + '" orgName="' + curOrgName + '" />');
    }
}

function updateTable(postBody) {
  var ajax = new Ajax.Request("Exec?DataFlow=apps/core/flows/saveOrg.dfl&OrgName=" + curOrgName, {
    method: "post", 
    postBody: postBody,
    onSuccess: function(resp) {
      if (resp.responseText.indexOf("<ERROR>") > -1) {
        alert(getErrorMsg(resp.responseText));
      } else {
        Ext.MessageBox.alert('', trSuccess);
      }
    }, 
    onFailure: function(resp) {
      alert("Error : " + resp.responseText);
    } 
  });
}

function createDialog() {
    if (!dialog) {
        dialog = new Ext.BasicDialog("dlg", {
                modal:true,
                width:500,
                height:300,
                shadow:true,
                minWidth:300,
                minHeight:300
        });
        dialog.addKeyListener(27, dialog.hide, dialog);
        dialog.addButton('Close', dialog.hide, dialog);
    }
}

function showOpenDialog() {
    var params = "DataFlow=apps/core/flows/getOrgList.dfl&Template=apps/org/templates/orgs";
    new Ajax.Updater("dlg-content", "Exec", {method: 'get', evalScripts: true, parameters: params});
    var showBtn = Ext.get("openBtn");
    createDialog();
    Element.update("dlg-title", trOpen);
    dialog.show(showBtn.dom)    
}

function showSaveAsDialog() {
    Ext.Msg.prompt(trName, trOrgName, function(btn, text){
        if (btn == 'ok'){
            saveOrgAs(text);
        }
    });
}

function deleteOrg() {
    if (curOrgName == null || curOrgName == "" || curOrgName == "-") return;
    var ajax = new Ajax.Request("Exec?DataFlow=apps/core/flows/deleteOrg.dfl&OrgName=" + curOrgName, {
        method: "get", 
        onSuccess: function(resp) {
            if (resp.responseText.indexOf("<ERROR>") > -1) {
                alert(getErrorMsg(resp.responseText));
            } else {
                Ext.MessageBox.alert('', trSuccess);
                initTrees("-");
            }
        }, 
        onFailure: function(resp) {
            alert("Error : " + resp.responseText);
        } 
    });
}
