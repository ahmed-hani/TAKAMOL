var csuser_tree, csuser_root;
var xml = [];
var tbText;
var movedNbr = 0;



function csuser_init(username) {

    var csuser_Tree = Ext.tree;
 
  // Ext.QuickTips.init();   
      
    Element.update("csuser_tree", "");
    csuser_tree = new csuser_Tree.TreePanel('csuser_tree', {
        animate:true, 
        enableDD:false,
	    enableDrag:false,
        containerScroll: true,
        dropConfig: {appendOnly:false}
    });
    
    // set the root node
    csuser_root = new csuser_Tree.TreeNode({
        text: username, 
        draggable: false, // disable root node dragging
        id: 'csuser_root'
    });
    csuser_tree.setRootNode(csuser_root);    
    // render the tree
    csuser_tree.render();
    csuser_root.expand(false, /*no anim*/ false);
 
 //alert("RolesNames=="+RolesNames)
 //alert("AppNames=="+AppNames)

}
function csuser_addNode(name, desc, par) {
   
	var hd = $("csuser_hd-div");
    
    var div = document.createElement("div");
    div._name = name;
    div._desc = desc;
    div._par = par;
    hd.appendChild(div);

}




function csuser_arrangeOrgTree() {

    while (true) {
	
        movedNbr = 0;
        try {
            var divs = $("csuser_hd-div").childNodes;
	
            if (divs.length == 0) break;
            for (var i = 0; i < divs.length; i++) {
			
                var div = divs[i];
                var parRole = div._par; 
				
                if (parRole == "-" || parRole == "") {
                    parRole = "csuser_root";
                }
				
                var parNode = csuser_tree.getNodeById(parRole);
				
				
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

function checkemail(str){
var testresults

var filter=/^([\w-]+(?:\.[\w-]+)*)@((?:[\w-]+\.)*\w[\w-]{0,66})\.([a-z]{2,6}(?:\.[a-z]{2})?)$/i
if (filter.test(str))
testresults=true
else{
testresults=false
}
return (testresults)
}











