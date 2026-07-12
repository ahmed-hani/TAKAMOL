

// Very simple plugin for adding a context menu to tree
var _node;
var tree, menu;
var subMenus;
Ext.ux.ContextMenuTree = function(){
    
    this.init = function(tp){
        tree = tp;
        tree.on('contextmenu', onContextMenu, this);
    }

    function onContextMenu(node){
    	var old = Ext.get("rightclic");
		if(!Ext.isEmpty(old)) {
		    old.remove();
		}
		var oldSub = Ext.get("subMenus");
        if(!Ext.isEmpty(oldSub)) {
            oldSub.remove();
        }
    	_node = node;
        var type=node.attributes.TYPE;
        tree.getSelectionModel().select(node);
     
	        
            menu = new Ext.menu.Menu({
				id: 'rightclic'
			});
			var subMenus = new Ext.menu.Menu({
				id: 'subMenus' // the menu's id we use later to assign as submenu
			});	
			
			var hasRightManage = "${hasRight(CORE_FILINGPLAN.MANAGE,core,user,${se.usercode})}";
			
			<list ESFPLAN.TYPES.TYPE as type>
				var typeNode = "${type.@name._text}";
				if(type == typeNode){
					<list type.CHILDRENS.CHILDREN as children>
						addSubMenu(subMenus, "${children._text}");
					</list>
				}
			</list>
					
			if(type == "ROOT" && hasRightManage == "yes"){
				menu.add({
	                id: tree.id + '-applySecurity',
	                text: "${tr.ManageSecurity}",
					iconCls:'icon_security',
					handler : function(){
								   _TreeCode = node.attributes.CODE ;
								   treeLabel = node.text;
								   nodeID = node.attributes.key;
			                       var url = "FPlanUtilities?srvAction=getPlanRights&ConfID="+nodeID+"&TreeLabel="+treeLabel+"&TreeCode="+_TreeCode+"&Template=apps/core/templates/filingPlan/FPlanRights.htm&UseFM=yes";                 
			                       <if "${se.CSRFId}" != "">
			                       url += "&CSRFId=${se.CSRFId}";
			                       </if>
								   addSecurity(url);
							}	
				});
				
			}
				
			if(type!="TREE" && type!="LINKED"){
				if(hasRightManage == "yes"){
					menu.add({
		                id: tree.id + '-update',
		                text: "${tr.Update}",
						iconCls:'icon_update',
						handler: function(){
							            var tbname = "CSFILINGPLAN";
										if(type!="TREE"){
											if(type!="ROOT" ){
												tbname = "CSFILINGPLAN_"+type
											}
											var url = "ShowPage?Template=Templates/Records/frmUpdate.htm&DBName=${sd.TreeDynDatabase}&TableName="+tbname+"&Code="+node.id+"&UseFM=yes&ContextParams=R.UPDATE_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanTlb.htm";
										    window.open(url,"ds_container");
									    }
		                			} 	
						}); 
				}
				
				
				menu.add({
	                id: tree.id + '-refreshNode',
	                text: "${tr.Refresh}",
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
			}				
				
			if(type!="TREE" && type!="LINKED" && type!="REPOSITORY" && hasRightManage == "yes"){
				
				menu.add({
					id: tree.id + '-addNodeType',
					text: "${tr.AddNodeType}",
					iconCls:'icon_add',
					menu:'subMenus'
				});
				menu.add('-');
			}
			if(hasRightManage == "yes"){
				if(type!="TREE"){
		           	menu.add({
							id: tree.id + '-delete',
							text: "${tr.Delete}",
							iconCls:'icon_delete',
							handler : function(){
								openMessage("${tr.delete}","${tr.AreYouSureYouWantToDelete?}");	
							 }
							
						});
					if(type == "ROOT"){
						menu.add({
							id: tree.id + '-linkToAnotherConf',
							text: "${tr.LinkToAnExistingConfiguration}",
							iconCls:'icon_linkToAnotherConf',
							handler : function(){
								showConfigurations(_node);	
							 }
							
						});
					}
						
				}else{
					menu.add({
						id: tree.id + '-addPlan',
						text: "${tr.AddNewPlan}",
						iconCls:'icon_add',
						handler : function(){
								addTopPlan();
												
						}
					});
					
				}
			}
			
						
            menu.show(node.ui.getAnchor());  
    }
};

function addSubMenu(submenu, typeNode){
	var txt = eval("_" + typeNode);
	submenu.add({
            id: tree.id + '-' + typeNode,
            text: txt,
			iconCls:'icon_add',
			handler: function(){
						_ParentID = _node.id;
						_TreeCode = _node.attributes.CODE ;
						url="ShowPage?Template=Templates/Records/frmInsert.htm&DBName=${sd.TreeDynDatabase}&TableName=CSFILINGPLAN_"+typeNode+"&DisplayToolbar=false&UseFM=yes&ContextParams=R.HIDE_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanHideValidTlb.htm;R.INSERT_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanTlb.htm";
				     	window.open(url,"ds_container");
        			} 
		});
}

function addTopPlan(){
	url="ShowPage?Template=Records/frmInsert.htm&DBName=${sd.TreeDynDatabase}&TableName=CSFILINGPLAN&UseFM=yes&ContextParams=R.HIDE_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanHideValidTlb.htm;R.INSERT_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanTlb.htm";
	window.open(url,"ds_container");
}

function openMessage(Title,Message){

	Ext.Msg.show({
		title:Title,
		msg:Message,
		buttons:Ext.Msg.YESNOCANCEL,
		fn:function(btn){
		        if(btn=='yes'){
		           deleteNode();
		        }
	       },
		icon:Ext.MessageBox.QUESTION
	
	})
}


function deleteNode(){
     try{
		var url = "FPlanUtilities?srvAction=deleteNodes&Key=" +_node.id;
     	var retemp = SendXmlHttp(url);
	    var xmlDoc = XmlDocument.create();
	    xmlDoc.loadXML(retemp);
	    var errormsg=xmlDoc.getElementsByTagName('MSGERROR')[0];
	    if(errormsg.firstChild && errormsg.firstChild.nodeValue.length>0){
	    	throw errormsg.firstChild.nodeValue;
	    }else{
	    	if ( _node.parentNode && _node.parentNode.reload){
	    		_node.parentNode.reload();
	    	}
	    	else {
		    	tree.root.reload();
	    	}
	    }
	}catch(e){
		e=e.message?e.message:e;
	    alert("${tr.CannotDelete} ${tr.Reason}: \""+e+"\"");    
	}
}
var __LASTWIN;
function addSecurity(url, width,height){
	try{
		if(!width){
			width=600;
		}
		if(!height){
			height=400
		}	
		var frmid=Ext.id();			

		var toolbarCust = "";
		__LASTWIN = createWindowCust("${tr.ManageSecurity}", width, height, url, toolbarCust, frmid, "icon_security");   
		
		__LASTWIN.show();
		
	}catch(e){
		showError(e);
	}
	return __LASTWIN;

}


function createWindowCust(msg, width, height, url, toolbarCust, frmid, icon){
	retWind = new Ext.Window({	   		
        title: msg,
        closable:true,
        collapsible : false,
        resizable:true,
        tbar:toolbarCust,	    	
        bodyCfg: { cls: 'x-panel-body'},
        maximizable  :false,
        iconCls:icon,
        width:width,
        height:height,
        border:1,
        plain:true,  
        modal :true,         
		html: "<iframe name='"+frmid+"' src='"+url+"'overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
      
    });
    
    return retWind;

}
