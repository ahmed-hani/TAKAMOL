

// Very simple plugin for adding a context menu to tree
var _node;
Ext.ux.ContextMenuTree = function(){
    var tree, menu;
    this.init = function(tp){
        tree = tp;
        tree.on('contextmenu', onContextMenu, this);
    }
    
    function onContextMenu(node){
        var old = Ext.get("rightclic");
		if(!Ext.isEmpty(old)) {
		    old.remove();
		}
    	_node = node;
        var type=node.attributes.TYPE;
        var leaf=node.leaf;
        tree.getSelectionModel().select(node);
     
            menu = new Ext.menu.Menu({
				id: 'rightclic'
			});			
			childrens = node.attributes.childrenSQL ;

			if(type =="SQL"){	
				if(childrens){	
						menu.add({
								id: tree.id + '-add',
								text: "${tr.Add}",
								iconCls:'icon_add',
								handler : function(){
									insertRecord();
								}
								
							});
				}
				else if(leaf ){
					var dbname = node.attributes.DBNAME;
					var tbname = node.attributes.TABLENAME;		
					var HasRightDelete = "${hasRight(DO_DELETEPERM,core,user,${se.usercode},"+dbname+","+tbname+")}";
					if(HasRightDelete == "yes"){
			           	menu.add({
								id: tree.id + '-delete',
								text: "${tr.Delete}",
								iconCls:'icon_delete',
								handler : function(){
									openMessage("${tr.delete}","${tr.AreYouSureYouWantToDelete?}");	
								 }
								
							});
					}
				}
				
			}else if(type!="DOCSQL" && type!="TREE"){	
				menu.add({
						id: tree.id + '-add',
						text: "${tr.Add}",
						iconCls:'icon_add',
						handler : function(){
							insertRecord();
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
			
						
            menu.show(node.ui.getAnchor());  
    }
};


function insertRecord(){
	showSQLTarget(openInsert, _node);
}
function openInsert(record,mapfields){
	var dbname = record.get("DBNAME");
	var tbname = record.get("TBNAME");
	var profileuri =  record.get("PROFILEURI");
	var nodeId =  record.get("ID");
	
	url="ShowPage?UseFM=yes&Template=apps/core/templates/filingPlan/frmInsertSQL.htm&DBName="+dbname+"&TableName="+tbname+"&Key="+nodeId+"&MapFields="+mapfields+"&ProfileURI="+profileuri + "&ContextParams=R.HIDE_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanHideValidTlb.htm;R.INSERT_TLB.ADDON=ShowPage?Template=apps/core/templates/addons/addon_csfplanTlb.htm";
	window.open(url,"ds_container");
}

function openMessage(Title,Message){

	Ext.Msg.show({
		title:Title,
		msg:Message,
		buttons:Ext.Msg.YESNOCANCEL,
		fn:function(btn){
		        if(btn=='yes'){
		           deleteRecord();
		        }
	       },
		icon:Ext.MessageBox.QUESTION
	
	})
}


function deleteRecord(){
     try{
      	
		var url = "FPlanUtilities?srvAction=deleteRecords&Key=" +_node.attributes.key + "&DBName=" + _node.attributes.DBNAME + "&TableName=" +_node.attributes.TABLENAME;
     	
     	var responseText = SendXmlHttp(url);
	    
	    if(responseText.indexOf("error")!=-1){
		    var xmlDoc = XmlDocument.create();
		    xmlDoc.loadXML(responseText);
		    var errormsg=xmlDoc.getElementsByTagName('result')[0];
		    if(errormsg.firstChild && errormsg.firstChild.nodeValue.length>0){
	    		throw errormsg.firstChild.nodeValue
	    	}
		}else{
			_node.remove();
		}
	}catch(e){
		e=e.message?e.message:e;
	    alert(e);    
	}
}
