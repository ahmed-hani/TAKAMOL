var tree, root,viewport;
var Tree = Ext.tree;
Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-3.4.0/resources/images/default/s.gif";
Ext.onReady(function(){
	Ext.QuickTips.init();    
	tree=new Tree.TreePanel({
				el:'div_Categories',
				region:'west',
				split:false,
				width:226,
				height:900,
				collapsible: false,             
				// these are the config options for the tree itself				
				autoScroll:true,
				animate:true,
				enableDD:false, // Allow tree nodes to be moved (dragged and dropped)
				containerScroll: true, 
				listeners: {
					click: onnodeClick	
				},
				plugins: new Ext.ux.ContextMenuTree()			
	});
	
	root = new Tree.AsyncTreeNode({ //create the root of the tree
                            text: tr_Categories, 
                            draggable: false, 
                            id: "top",
							expanded:true,
							iconCls:"icon_ListMenus",
							type:'root',
                            loader: new Ext.tree.TreeLoader({dataUrl:'ESTAG?srvAction=getTreeCategories'}) //load categories
    });
	
	tree.setRootNode(root); 
	
	// render the tree
	tree.render();
	
	root.expand();

});	   	

function onnodeClick(n){ 
    if(n.attributes.type!="root"){
		document.getElementById('nextFirstUriIndex').value = "0" ;
		document.getElementById('prevFirstUriIndex').value = "0";
		var url="ShowPage?Template=apps/core/templates/tags/pageLoad.htm&catId="+n.id+"&uriType=&UseFM=yes<if "${se.CSRFId}" != "">&CSRFId=${se.CSRFId}</if>";
		parent.document.getElementById('frmTags_container').src = url;
	}
}
function ESformat(text,number,c){
	if(!c){
		c="";
	}
	if(text.length>number){
		return text.substr(0,number)+"~"+c;
	}else{
		return text;
	}
}
