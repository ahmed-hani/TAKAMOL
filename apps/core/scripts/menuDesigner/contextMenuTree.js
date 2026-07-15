

// Very simple plugin for adding a context menu to tree

Ext.ux.ContextMenuTree = function(){
    var tree, menu;
    this.init = function(tp){
        tree = tp;
        tree.on('contextmenu', onContextMenu, this);
    }

    function onContextMenu(node){
        var type=node.attributes.type;
        var action = node.attributes.actionUrl;
	        var subMenus = new Ext.menu.Menu({
			id: 'subMenus', // the menu's id we use later to assign as submenu
			items: [
			    new Ext.menu.Item({
					text: tr_NewMenu,
					iconCls:'icon_tabAdd',
					handler: function(){ 
					                var url="GetRecords?Template=apps/core/templates/conf/menuConceptorEXT/records/frmInsert.htm&DBName=dPortal&TableName=CSMENU&parentmenu="+node.id;
									openNewTab(tr_NewMenu,url,'icon_tabAdd');	
                			} 
					}),
				new Ext.menu.Item({
					text: tr_Wizard,
					iconCls:'icon_tabAdd',
					handler: function(){ 
					                var url="ESAUtilities?ESAService=Profiles&Command=getDBsTablesPrfs&Template=apps/core/templates/conf/menuConceptorEXT/menuHelper_ext.htm&MenuConceptor=yes&title="+node.id;
									openNewTab(tr_Wizard,url,'icon_tabAdd');	
                			} 
					}),
				new Ext.menu.Item({
					text: tr_HDSURL,
					iconCls:'icon_tabAdd',
					handler: function(){ 
					                var url="GetRecords?Template=apps/core/templates/conf/menuConceptorEXT/menuConceptor_hdsurls_ext.htm&title="+node.id;
									openNewTab(tr_HDSURL,url,'icon_tabAdd');		
                			} 
									
					}),
				new Ext.menu.Item({
					text: tr_CFSTasks,
					iconCls:'icon_tabAdd', 
					handler: function(){ 
					                var url="GetRecords?Template=apps/core/templates/conf/menuConceptorEXT/menuConceptor_cfstasks_ext.htm&title="+node.id;
									openNewTab(tr_CFSTasks,url,'icon_tabAdd');		
                			} 
					}),
				new Ext.menu.Item({
					text: tr_CWS,
					iconCls:'icon_tabAdd',
					handler: function(){ 
					                var url="GetRecords?Template=apps/core/templates/conf/menuConceptorEXT/menuConceptor_cws_ext.htm&title="+node.id;
									openNewTab(tr_CWS,url,'icon_tabAdd');		
                			} 
					})
				]
			});
			
            menu = new Ext.menu.Menu();
			
			if(type!="root"){
			menu.add({
                id: tree.id + '-open',
                text: tr_open,
				iconCls:'icon_open',
				handler : function(){
						onnodeClick(node);                   
						}	
				}); 
			
			if(action!='null'){
			menu.add({
                id: tree.id + '-goToUrl',
                text: tr_goToUrl,
				iconCls:'icon_goUrl',				
				handler : function(){
									var url=node.attributes.actionUrl;
									url = url.substring(4,url.length);
									openNewTab(tr_Preview+'['+node.text+']',url,'icon_preview');									
						} 
				}); 
			}
			menu.add({
                id: tree.id + '-refreshNode',
                text: tr_refreshNode,
				iconCls:'icon_refresh',
				handler : function(){
			                        var parentnode=tree.getNodeById(node.id);
									if(parentnode.reload){
										parentnode.reload();
									}else{
										parentnode.parentNode.reload();
									}                  
						}	
				}); 
			menu.add('-');
			menu.add({
                id: tree.id + '-addSubMenu',
                text: tr_addSubMenu,
				iconCls:'icon_add',
				menu:'subMenus'
				});
			menu.add('-');
           	menu.add({
					id: tree.id + '-delete',
					text: tr_delete,
					iconCls:'icon_delete',
					handler : function(){
					if(confirm(tr_areusure)){
						var url="Delete?redirect=GetRecords?DBName=dPortal&TableName=CSMENU&Code="+node.attributes.dkey;
						doDelete(node,url);					
					  }
					}
				});
			}				
				
			if(type=="root"){
				menu.add({
					id: tree.id + '-addTopMenu',
					text: tr_addTopMenu,
					iconCls:'icon_add',
					menu:'subMenus'
				});
			}				
            menu.show(node.ui.getAnchor());  
    }
};

function doDelete(node,url){							 
	var retemp =SendXmlHttp(url);	
	var xmlDoc = XmlDocument.create();
	try{
		xmlDoc.loadXML(retemp);
		node.remove();		
	}catch(e){
		alert("${tr.CannotDelete}");
	}	
}
