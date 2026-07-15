var tree, root,viewport;
var Tree = Ext.tree;
Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-3.4.0/resources/images/default/s.gif";
Ext.onReady(function(){
	Ext.QuickTips.init();    
	tree=new Tree.TreePanel({
				region:'west',
				id:'menuTree',
				title:tr_MenuDesigner,
				split:true,
				width:230,
				minSize: 175,
				maxSize: 400,
				header :true,
				collapsible: true,
				margins:'0 0 0 5',	             
				// these are the config options for the tree itself				
				autoScroll:true,
				animate:true,
				enableDD:true, // Allow tree nodes to be moved (dragged and dropped)
				containerScroll: true, 
				root: new Tree.AsyncTreeNode({ //create the root of the tree
                            text: tr_Menus, 
                            draggable: false, 
                            id: "top",
							expanded:true,
							iconCls:"icon_ListMenus",
							type:'root',
                            loader: new Ext.tree.TreeLoader({dataUrl:'GlobalMenu?srvAction=getMenuChildren'}) //load children of a menu
                }),
				listeners: {
							click: onnodeClick,
							nodedrop :onnodeDrop					
				},
				plugins: new Ext.ux.ContextMenuTree()			
	});
		
	toolbar=new Ext.Toolbar({ 
                id:'tbr',
                region:'north',
                items:[
				new Ext.Toolbar.Button({ //button to expand all the tree
							id:'btn_expand',
							text: tr_ExpandAll,
					        handler: onButtonClick,
					        tooltip: {text:tr_ExpandAll, autoHide:true}, 
					        iconCls: 'icon_expand'					           
					    }),							
				new Ext.Toolbar.Button({ //button to collapse all the tree
							id:'btn_collapse',
							text: tr_CollapseAll,
					        handler: onButtonClick,
					        tooltip: {text:tr_CollapseAll, autoHide:true}, 
					        iconCls: 'icon_collapse'					           
					    }),
				new Ext.Toolbar.Button({ // button to add a top menu
					        text: tr_addTopMenu,
							id:'btn_addTopMenu',
					        handler: onButtonClick,
					        tooltip: {text:tr_addTopMenu, autoHide:true}, 
					        iconCls: 'icon_add'					           
					    }),
				new Ext.Toolbar.Button({ //button to refresh the tree
					        text: tr_refresh,
							id:'btn_refresh',
					        handler: onButtonClick,
					        tooltip: {text:tr_refresh, autoHide:true}, 
					        iconCls: 'icon_refresh'					           
					    }),	
						{
							xtype: 'tbfill' // fill the space after the home button to put right the text MenuDesigner 
						},
				new Ext.Toolbar.Button({ //button to return to home
					        text: tr_Home,
							id:'btn_home',
					        handler: onButtonClick,
					        tooltip: {text:tr_Home, autoHide:true}, 
					        iconCls: 'icon_home'					           
					    }),			
				     	"-",					
				new Ext.Toolbar.TextItem(tr_MenuDesigner) //text of MenuDesigner
					
				]
    });
				
	panel = new Ext.TabPanel({ // panel to contain tabs
				id:'tabpanel',
                region:'center',
                deferredRender:false,
                enableTabScroll:true,
                activeTab:0,					
				tabPosition:'top',
                items:[{ //first tab is the startPage
							title: tr_startPage,							
							html: document.getElementById('div_toDo').innerHTML,
							autoScroll:true,
							iconCls:'icon_startPage'
						}
				],
				listeners: {
					add: onTabOpen	//action when adding a tab to check if the number of tabs as exceede the maximum		
				},
				plugins: new Ext.ux.TabCloseMenu()
	});
			
    viewport = new Ext.Viewport({ //viewport contains the toolbar, the tree and the panel
				layout:'border',
				items:[	
							toolbar,
							tree,
							panel								 			
				]
    }); 
  	    	

});
function onnodeClick(n){ //when a node in the tree is clicked, it check its type and open the tab related to the node
    if(n.attributes.type=="root"){
		openListMenus();
	}
	else{
		url="GetRecords?Template=Templates/Records/frmUpdate.htm&DBName=dPortal&TableName=CSMENU&Code="+n.attributes.dkey;
		if(n.isLeaf()){
			icon = 'icon_leaf';
		}
		else{
			icon = 'icon_folder';
		}
		openNewTab(tr_Edit+'['+n.text+']',url,icon);
	}
}

function onnodeDrop( dd ){ //when a node in the tree is dragged and dropped, it check its type and open the tab related to the node
	var tree=dd.tree; //The TreePanel
	var nodeTarget=dd.target; //The node being targeted for the drop
	var point=dd.point; //The point of the drop - append, above or below
	var dropNode =dd.dropNode; //Dropped node(s).
	var url = "GlobalMenu?srvAction=dragdropNode&nodeTarget="+nodeTarget.id+"&point="+point+"&dropNode="+dropNode.attributes.dkey;
	var strReturn = SendXmlHttp(url);
	if(strReturn!="ok"){
		alert(strReturn);
		refreshTree();
	}
}
function onButtonClick(btn){ //when a button in the toolbar is clicked, it check its name to launch the action
	switch(btn.id){  
		case 'btn_addTopMenu'	: AddTopMenu();
								  break;
		case 'btn_refresh'  	: refreshTree();
								  break;
		case 'btn_expand'  	    : expandTree();
								  break;
		case 'btn_collapse'		: collapseTree();
								  break;
		case 'btn_home' 		: returnToHome();
								  break;							
	}
}  

function refreshTree(){ 
	tree.root.reload();
}

function expandTree(){
    tree.expandAll();
}

function collapseTree(){
    tree.collapseAll();
}

function AddTopMenu(){
	var url="GetRecords?Template=/apps/core/templates/conf/menuConceptorEXT/records/frmInsert.htm&DBName=dPortal&TableName=CSMENU&parentmenu=top";
	openNewTab(tr_NewMenu,url,'icon_tabAdd');
}

function openListMenus(){
	var url="ShowPage?Template=Search/frmSearchAndRecords.htm&ContextParams=R.LIST.MaxRows=100&DBName=dPortal&TableName=CSMENU&UseFM=yes";
	openNewTab(tr_ListMenu,url,'icon_ListMenus');
}

function opensyncMenus(){
	var url="ServiceManager?action=getmenus&Template=apps/core/templates/service/menulist.htm";
	openNewTab(tr_SynchronizeMenus,url,'icon_syncMenus');
}

function returnToHome(){
	var vURL = "ShowPage?Template=frmMainClassic&UseFM=yes";
    window.open(vURL,"_top");
} 

function showHideHelp(){
	var divHelp=document.getElementById("div_help");
	if(divHelp.style.display=="none"){
		divHelp.style.display="";
	}else{
		divHelp.style.display="none";
	}
}