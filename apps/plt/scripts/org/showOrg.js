var org_tree, org_root;
var xml = [];
var tbText;
var movedNbr = 0;


/*
*function used to initialise the tree
*/
function org_init(username) {

    var org_Tree = Ext.tree;
 
  // Ext.QuickTips.init();   
      
    Element.update("org_tree", "");
    org_tree = new org_Tree.TreePanel('org_tree', {
        animate:true, 
        enableDD:false,
	    enableDrag:false,
        containerScroll: true,
        dropConfig: {appendOnly:false}
    });
    
    // set the root node
    org_root = new org_Tree.TreeNode({
        text: username, 
        draggable: false, // disable root node dragging
        id: 'org_root'
    });
    org_tree.setRootNode(org_root);    
    // render the tree
    org_tree.render();
    org_root.expand(false, /*no anim*/ false);
 
 //alert("RolesNames=="+RolesNames)
 //alert("AppNames=="+AppNames)

}/*
*function used to add node to a tree
*/
function org_addNode(name, desc, par) {
   
	var hd = $("org_hd-div");
    
    var div = document.createElement("div");
    div._name = name;
    div._desc = desc;
    div._par = par;
    hd.appendChild(div);

}



/*
*function used to transform the org_hd-div into nodes in the tree
*/
function org_arrangeOrgTree() {

    while (true) {
	
        movedNbr = 0;
        try {
            var divs = $("org_hd-div").childNodes;

            if (divs.length == 0) break;
            for (var i = 0; i < divs.length; i++) {
			
                var div = divs[i];
                var parRole = div._par; 
				
                if (parRole == "-" || parRole == ""||parRole=="dest") {
                    parRole = "org_root";
                }
				
                var parNode = org_tree.getNodeById(parRole);
				
				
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
        } catch (e) {
		alert("exception when arranging the tree");
		return;
		}
        if (movedNbr == 0) break;
    }
    //root.expand(true, false);
}

/*
*function used to attach event to an object 
*/
function AttachEvent(obj,evt,fnc,useCapture){
	if (!useCapture) useCapture=false;
	if (obj.addEventListener){
		obj.addEventListener(evt,fnc,useCapture);
		return true;
	} else if (obj.attachEvent) return obj.attachEvent("on"+evt,fnc);
	else{
		MyAttachEvent(obj,evt,fnc);
		obj['on'+evt]=function(){ MyFireEvent(obj,evt) };
	}
} 












