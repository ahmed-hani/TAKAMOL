var tree, root;
var keys = [];
var i=0;


function init() {
    initToolBar();
    initTrees();
}

function initTrees() {
    var Tree = Ext.tree;
    Ext.QuickTips.init();

    Element.update("tree", "");

    tree = new Tree.TreePanel('tree', {
        animate:true,
        enableDD:true,
        containerScroll: true
    });

    // set the root node
    root = new Tree.TreeNode({
        text: 'Document',
        draggable: false, // disable root node dragging
        id: 'source'
    });
    tree.setRootNode(root);
    // render the tree
    tree.render();
    root.expand(false, /*no anim*/ false);

    var params = "Action=SearchFromRecord&DBName=${DBName}&TableName=${TableName}&Code=${Code}&Template=Records/docs";

    new Ajax.Updater("resp", "Doc", {method: 'post', evalScripts: true, parameters: params});

}



function addDoc(id,name, desc) {
    var node = new Ext.tree.TreeNode({
        text: name,
        draggable: true,
        id: id,
        qtip: desc,
        allowChildren: false
    })
    root.appendChild(node);
}


function arrange() {
    uris = [];
    root.cascade(getIds);
    var str = "&DBName=${DBName}&TableName=${TableName}&Code=${Code}&DocURIs=" + uris.join(",");
    updatePosition(str);
}

function getIds(node) {
    if (node.id != "source") {
        uris.push(node.id);
        i++;
    }
}


function updatePosition(postBody) {
  var ajax = new Ajax.Request("Doc?Action=Arrange", {
    method: "post",
    postBody: postBody,
    onSuccess: function(resp) {

      if (resp.responseText.indexOf("Error") > -1) {
        alert(getErrorMsg(resp.responseText));
      } else {
        window.parent.frmThumbnails.frmThumbnails_tlb.displayThumbnails();
      }
    },
    onFailure: function(resp) {
      alert("Error : " + resp.responseText);
    }
  });
}
