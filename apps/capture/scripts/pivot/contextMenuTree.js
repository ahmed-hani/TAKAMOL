var _LASTWIN;
// Very simple plugin for adding a close context menu to tree

Ext.ux.ContextMenuTree = function(){
    var tree, menu, ctxItem;
    this.init = function(tp){
        tree = tp;
        tree.on('contextmenu', onContextMenu, this);
    }

    function onContextMenu(node){
		node.select();
        var type=node.attributes.TYPE;
        
        var old = Ext.get("rightclic");
		if(!Ext.isEmpty(old)) {
		    old.remove();
		}
        menu = new Ext.menu.Menu({
			id: 'rightclic'
		});
		
        if(type!="FOLDER"){
            
            menu.add({
                id: tree.id + '-open',
                text: '<b>'+tr_open+'</b>',
				iconCls:'icon_open',
				handler : function(){
					onnodeClick(node);                   
                }
                
            });
          
            if(type!="RULE"){
				menu.add({
					id: tree.id + '-delete',
					text: tr_delete,
					iconCls:'icon_delete',
					handler : function(){
					if(confirm(tr_areusure)){
						var url="PivotUtilities?Command=deleteItem&ID="+node.id+"&PARENTID="+node.parentNode.id+"&DATAPATH="+node.attributes.DATAPATH;
						doDelete(node,url)
					
					  }
					}
				});
			}else{
				if(node.attributes.nbDeposits == "0"){
					menu.add({
					id: tree.id + '-delete',
					text: tr_delete,
					iconCls:'icon_delete',
					handler : function(){
					if(confirm(tr_areusure)){
						var url="PivotUtilities?Command=deleteRule&PivotPath="+node.attributes.DATAPATH+"&RULENAME="+node.id;
						doDelete(node,url)
					  }
					}
					});
				}
			}
            menu.add('-');
            if(type=="FILE"){
              menu.add({
                id: tree.id + '-rename',
                text: tr_rename,
				iconCls:'icon_rename',
                handler : function(){
	               
	               messageBox = Ext.MessageBox.prompt('Name', 'Please enter a new name:',function(btn, text){
							    if (btn == 'ok'){
							        var url="PivotUtilities?Command=renameFile&filename="+text+"&ID="+node.id+"&PARENTID="+node.parentNode.id+"&DATAPATH="+node.attributes.DATAPATH;
									var retemp =SendXmlHttp(url);									
									var xmlDoc = XmlDocument.create();
									xmlDoc.loadXML(retemp);
									var result=xmlDoc.getElementsByTagName('return')[0]
									if(result.firstChild.nodeValue=="ok"){
										node.setText(text);
							        }else{
							       		 alert(result.firstChild.nodeValue)
							        }

							    }
							});		
              
	              
                }
            });
            
            }
			
			if(type=="PIVOTFOLDER"){
              menu.add({
                id: tree.id + '-addDeposit',
                text: tr_addDeposit,
				iconCls:'icon_add',
                handler : function(){  
					                var url="PivotUtilities?Command=getRules&UseFM=yes&Template=apps/capture/templates/pivot/deposit/addDeposit.htm";
					                url+="&DATAPATH="+node.attributes.DATAPATH;
					               
									_LASTWIN = openNewWindow(tr_addDeposit,url,false,'icon_add',400,400,true)			
                					}                
                	})
				}
			
			if(type=="DEPOSIT"){
              menu.add({
                id: tree.id + '-addRecord',
                text: tr_addRecord,
				iconCls:'icon_add',
                handler : function(){  
					                var url="GetForm?UseFM=yes&Template=apps/capture/templates/pivot/recordViewer/genInsert.htm";
					                url+="&PARENTID="+node.id;
					                url+="&DATAPATH="+node.attributes.DATAPATH;
					                url+="&DBName="+node.attributes.DBNAME;
					                url+="&TableName="+node.attributes.TABLENAME;
					                url+="&PROFILE="+node.attributes.PROFILE;
					               
									_LASTWIN = openNewWindow(tr_addRecord,url,false,'icon_add',600,450,true)			
                					}                
                	})
              }  
			  
            if(type=="RECORD"){
              menu.add({
                id: tree.id + '-addFile',
                text: tr_addFile,
				iconCls:'icon_add',
                handler : function(){  
					                var url="ShowPage?UseFM=yes&Template=apps/capture/templates/pivot/fileViewer/uploadFile.htm";
					                url+="&ID="+node.id;
					                url+="&PARENTID="+node.parentNode.id;
					                url+="&DATAPATH="+node.attributes.DATAPATH;
					                url+="&DBNAME="+node.attributes.DBNAME;
					                url+="&TABLENAME="+node.attributes.TABLENAME;
					                url+="&PROFILE="+node.attributes.PROFILE;
					               
									_LASTWIN = openNewWindow(tr_addFile,url,false,'icon_add',400,300,true)			
                					}                
                	})
              }  
			   
            
           if(type!="RULE" && type!="PIVOTFOLDER"){
            menu.add('-')
        	   menu.add({
                   id: tree.id + '-properties',
                   text: tr_properties,
   				iconCls:'icon_prop',
                   handler : function(){
   					var url="PivotUtilities?Command=getProperties&UseFM=yes&Template=apps/capture/templates/pivot/properties/properties.htm";
   					url+="&ID="+node.id;
   					url+="&DATAPATH="+node.attributes.DATAPATH;
   					$("frm_prop").src=url;
   					 var w = Ext.getCmp('east-panel');
           			if(w.collapsed){ w.expand()} 
                   }});
           
           }
        
		
        }else {
				menu.add({
						id: tree.id + '-addRule',
						text: tr_addRule,
						iconCls:'icon_add',
						handler : function(){  
					                var url="GetRecords?DBName=dPortal&TableName=CSDATABASES&UseFM=yes&Template=apps/capture/templates/pivot/rules/addRule.htm&command=SELECT DBNAME FROM CSDATABASES";
					                url+="&DATAPATH="+node.attributes.DATAPATH;
									_LASTWIN = openNewWindow(tr_addRule,url,false,'icon_add',600,400,true)			
                					}     
						
					});
              }  
		menu.show(node.ui.getAnchor());	  
    }
};

function doDelete(node,url){
								 
	var retemp =SendXmlHttp(url);						
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(retemp);
	var result=xmlDoc.getElementsByTagName('return')[0]
	if(result.firstChild.nodeValue=="ok"){
		node.remove();
	}else{
		 alert(result.firstChild.nodeValue)
	}
}

