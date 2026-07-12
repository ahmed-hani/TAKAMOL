var favorite_tree, favorite_root;
var selectedNode=new Object();;


/*
*function used to initialise the tree
*/
function favorite_init(favName) {

    var favorite_Tree = Ext.tree;
 
  Ext.QuickTips.init();   
      
    Element.update("favorite_tree", "");
    favorite_tree = new favorite_Tree.TreePanel('favorite_tree', {
        animate:true, 
        enableDD:false,
	    enableDrag:false,
        containerScroll: true,
        dropConfig: {appendOnly:false}
    });
    
    // set the root node
    favorite_root = new favorite_Tree.TreeNode({
        text: favName, 
        draggable: false, // disable root node dragging
        id: favorite_bookmarkMenu
    });
	favorite_root.on('click', this.bookmark_click,this);
	
    favorite_tree.setRootNode(favorite_root);    
    // render the tree
    favorite_tree.render();
    favorite_root.expand(false, /*no anim*/ false);
 
 //alert("RolesNames=="+RolesNames)
 //alert("AppNames=="+AppNames)

}/*
*function used to add node to a tree
*/
function favorite_addNode(name, desc, par,caption) {
   
	var hd = $("favorite_hd-div");
    
    var div = document.createElement("div");
	div.id=name;
    div._name = name;
    div._desc = desc;
    div._par = par;
	div._caption = caption;
	
    hd.appendChild(div);

}



/*
*function used to transform the favorite_hd-div into nodes in the tree
*/
function favorite_arrangefavoriteTree() {

    while (true) {
	
        movedNbr = 0;
        try {
            var divs = $("favorite_hd-div").childNodes;
			
            if (divs.length == 0) break;
            for (var i = 0; i < divs.length; i++) {
			
                var div = divs[i];
				
                var parRole = div._par; 
				
                if (parRole == "-" || parRole == ""||parRole==favorite_bookmarkMenu) {
                    parRole = favorite_bookmarkMenu;
                }
				
                var parNode = favorite_tree.getNodeById(parRole);
				
				
                if (parNode) {
				
                    var node = new Ext.tree.TreeNode({
                        text: div._caption,
                        draggable: true,
                        id: div._name,
                        qtip: div._url,
						parentRole: parRole
                    });
				
					
			
					node.on({
						'click': {
							fn: this.bookmark_click,
							scope: this,
							delay:10
							
						}, 
						'dblclick': {
							fn: this.bookmark_dblclick,
							scope: this
						}
					});
					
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
function bookmark_dblclick(node,obj)
{
	for(k=0;k<iMnu;k++)
	{
		if(arr[k][1]==node.id)
		{
			var url=arr[k][2];
			if (url.length>4)
			{
				if (url.substr(0,3)=="url")
				{
				url=favorite_contextPath+url.substr(4);
				}
				
				var the_window=window.open(url,"bookmark");
				the_window.focus();
			}
		}
	}
}
function bookmark_click(node,obj)
{
selectedNode.id=node.id;
selectedNode.text=node.text;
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












