

// Very simple plugin for adding a context menu to tree

Ext.ux.ContextMenuTree = function(){
    var tree, menu;
    this.init = function(tp){
        tree = tp;
        tree.on('contextmenu', onContextMenu, this);
    }

    function onContextMenu(node){
    	var old = Ext.get("rightClic");
		if(!Ext.isEmpty(old)) {
		    old.remove();
		}
        var id=node.id;
       	if(node.attributes.type!="root"){  			
            menu = new Ext.menu.Menu({
            	id: "rightClic"
            });
			menu.add({
                id: tree.id + '-all',
                text: tr_ShowAll,
				iconCls:'icon_showAll',				
				handler : function(){
									document.getElementById('nextFirstUriIndex').value = "0" ;
									document.getElementById('prevFirstUriIndex').value = "0";
									var url="ShowPage?Template=apps/core/templates/tags/pageLoad.htm&catId="+escape(id)+"&uriType=&UseFM=yes<if "${se.CSRFId}" != "">&CSRFId=${se.CSRFId}</if>";
									parent.document.getElementById('frmTags_container').src = url;
						} 
				}); 
				
			menu.add('-');
			
			<list root.Classes.Class as Class>
			
			menu.add({
                id: tree.id + '-${Class._text}',
                text: '${Class._text}',
				iconCls:'icon_objects',
				handler : function(){
									document.getElementById('nextFirstUriIndex').value = "0" ;
									document.getElementById('prevFirstUriIndex').value = "0";
									var url="ShowPage?Template=apps/core/templates/tags/pageLoad.htm&catId="+escape(id)+"&uriType=${Class.@className._text}&UseFM=yes<if "${se.CSRFId}" != "">&CSRFId=${se.CSRFId}</if>";
									parent.document.getElementById('frmTags_container').src = url;
						}	
				});

			</list>
			menu.show(node.ui.getAnchor()); 
		}		         				 
    }
};
