
var __DATA;
var __BCUT;



function onTreeContextMenu(node){
	var old = Ext.get("nodeContextMenu");
	if(!Ext.isEmpty(old)) {
	    old.remove();
	}

	var type=node.attributes.TYPE;
	var canUpdate = node.attributes.UPDATE;
	var canDelete = node.attributes.DELETE;
	var canModifyDoc = node.attributes.DM;
	var canDeleteDoc = node.attributes.DD;

	node.getOwnerTree().getSelectionModel().select(node);
		menu = new Ext.menu.Menu({
    		id:'nodeContextMenu'
   		});	
		var menu_item_rename=new Ext.menu.Item({ 
												text: tr["Rename"],
												iconCls: 'icon_menu_item_rename',
												id:"id_menu_item_rename",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
	
		var menu_item_cut=new Ext.menu.Item({ 
												text: tr["Cut"],
												iconCls: 'icon_menu_item_cut',
												id:"id_menu_item_cut",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
		var menu_item_copy=new Ext.menu.Item({ 
												text: tr["Copy"],
												iconCls: 'icon_menu_item_copy',
												id:"id_menu_item_copy",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
		var menu_item_paste=new Ext.menu.Item({ 
												text: tr["Paste"],
												iconCls: 'icon_menu_item_paste',
												id:"id_menu_item_paste",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
	
		var menu_item_refresh=new Ext.menu.Item({ 
												text: tr["Refresh"],
												iconCls: 'icon_menu_item_refresh',
												id:"id_menu_item_refresh",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
		var menu_item_open=new Ext.menu.Item({ 
												text: tr["Open"],
												iconCls: 'icon_open',
												id:"id_menu_item_open",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
											
		var menu_item_delete=new Ext.menu.Item({ 
												text: tr["Delete"],
												iconCls: 'icon_delete',
												id:"id_menu_item_delete",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
											
		var menu_item_upload=new Ext.menu.Item({ 
												text: t("Upload"),
												iconCls: 'icon_upload',
												id:"id_menu_item_upload",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});									
		var menu_item_scan=new Ext.menu.Item({ 
												text: t("Scan"),
												iconCls: 'icon_scan',
												id:"id_menu_item_scan",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});	
		var menu_item_cfs=new Ext.menu.Item({ 
												text: t("MakeCfs"),
												iconCls: 'icon_cfs',
												id:"id_menu_item_cfs",
												handler:function(){onTreeContextMenuAction(node,this)} 
											});
	if(type==TYPE_FILE && !_DUPLICATE){	
		if(canModifyDoc == "true"){
			menu.add(menu_item_rename);
			menu.addSeparator();
		}
	}
	
	if(type==TYPE_DOC && !_DUPLICATE){
		if(canUpdate == "yes"){
			menu.add(menu_item_rename);
			menu.addSeparator();
		}
	}
			
	if((type!=TYPE_PLI) && !_DUPLICATE){	
		menu.add(menu_item_copy);
		menu.add(menu_item_cut); 
		 
	}
	if(type==TYPE_PLI && !_DUPLICATE){
		menu.add(menu_item_open);
		if(node.attributes.ISCFS&&node.attributes.ISCFS!="true"){
			if(_splitFolderContext.toLowerCase()!="fld"){
				menu.add(menu_item_cfs);	
			}	
		}
		menu.addSeparator();
	}
	if((type!=TYPE_PLI ) && !_DUPLICATE){
		
		menu.add(menu_item_refresh);		
		if(node.attributes.CODE&&node.attributes.CODE!=-1){
			menu_item_refresh.enable();
		}else{
			menu_item_refresh.disable();
		}
		
		menu.addSeparator();
	
	}
	if(!_DUPLICATE){
	   menu.add(menu_item_paste); 
	}
	if(isValidPaste(node)){
		menu_item_paste.enable();
	}else{
		menu_item_paste.disable();
	}
	
	if(type==TYPE_DOC && !_DUPLICATE){
	     var _old = Ext.get("subMenus_Add_doc");
	     if(!Ext.isEmpty(_old)) {
	        _old.remove();
	     }
		 var subMenu_addItem = new Ext.menu.Menu({
			id: 'subMenus_Add_doc', // the menu's id we use later to assign as submenu
			items: [
			   		new Ext.menu.Item({
						text: t("Above")+' "'+ node.text+'"',
						id:"mi_sub_adddoc_above",
						iconCls:'icon_menu_item_above',
						handler:function(){onTreeContextMenuAction(node,this)} 
					}),
					new Ext.menu.Item({
						text: t("Below")+' "'+ node.text+'"',
						id:"mi_sub_adddoc_below",
						iconCls:'icon_menu_item_below',
						handler:function(){onTreeContextMenuAction(node,this)} 
					})
				
				]
			});

		var menu_AddDocument=new Ext.menu.Item({ 
												id: 'menu_item_adddoc',
								                text: t("AddDocument"),
												iconCls:'icon_add',
												handler:function(){onTreeContextMenuAction(node,this)},
												menu:'subMenus_Add_doc'
											});		
		
		if(hasRightAddTable == "yes"){
			menu.addSeparator();
			menu.add(menu_AddDocument);
		}
		
		if(hasRightDocUpload == "yes"){
			menu.addSeparator();	
			menu.add(menu_item_upload);	
		}
		if(hasRightDocScan == "yes"){
			menu.addSeparator();
			menu.add(menu_item_scan);
		}	
			
	}else if(type==TYPE_PLI && !_DUPLICATE){
		var menu_AddDocument=new Ext.menu.Item({ 
												id: 'menu_item_adddoc',
								                text: t("AddDocument"),
												iconCls:'icon_add',
												handler:function(){onTreeContextMenuAction(node,this)} 
											});		
		if(hasRightPliADD == "yes"){
			menu.addSeparator();
			menu.add(menu_AddDocument);
		}
		if(node.attributes.CODE&&node.attributes.CODE!=-1){
			menu_AddDocument.enable();
		}else{
			menu_AddDocument.disable();
		}
	
		
	}	
	
	if(type==TYPE_DOC && _DUPLICATE && hasRightDocUpload == "yes"){   
            menu.add(menu_item_upload);
	}
	
	
	if(type==TYPE_FILE){	
		if(canDeleteDoc == "true"){
		    if(!_DUPLICATE){
			   menu.addSeparator();
			}
			menu.add(menu_item_delete);	
		}
	}else if(type==TYPE_PLI && !_DUPLICATE){	
		if(hasRightPliDELETE == "yes"){
			menu.addSeparator();
			menu.add(menu_item_delete);	
		}
	}else if(type==TYPE_DOC){
		if(canDelete == "yes"){
			menu.addSeparator();
			menu.add(menu_item_delete);
		}
	}
	
	if(node.attributes.CODE&&node.attributes.CODE!=-1||type==TYPE_FILE){
		menu_item_delete.enable();
	}else{
		menu_item_delete.disable();
	}

	
	menu.show(node.ui.getAnchor());	
}

function isValidPaste(node){
	var bret=false;
	if(__DATA){
	
		var dataType=__DATA.attributes.TYPE;
		var targetType=node.attributes.TYPE;
		switch(dataType){
			case TYPE_DOC:
				bret=(targetType==TYPE_DOC||targetType==TYPE_PLI)&&(__DATA.getOwnerTree().id!=node.getOwnerTree().id);				
				break;
			case TYPE_FILE:
				bret=(targetType==TYPE_FILE&&__DATA.parentNode.id!=node.parentNode.id)||(targetType==TYPE_DOC&&__DATA.parentNode.id!=node.id); 
				break;
				
		}
	
	}
	return bret;
}

function onTreeContextMenuAction(node,btn){
	try{
		checkSession();
		switch(btn.id){  
			case 'id_menu_item_cut':cutNode(node);break;
			case 'id_menu_item_copy':copyNode(node);break;
			case 'id_menu_item_paste':pasteNodeAsk(node);break;
			case 'id_menu_item_refresh':refresh(node);break;
			case 'id_menu_item_open':openNode(node);break;
			case 'id_menu_item_delete':if (!_DUPLICATE) deleteNode(node); else DeleteOnDuplicate(node); break;	
			case 'id_menu_item_rename':renameNode(node);break;
			case 'menu_item_adddoc':addNewDocument(node);break;
			case 'mi_sub_adddoc_above':addNewDocument(node,"above");break;
			case 'mi_sub_adddoc_below':addNewDocument(node,"below");break;
			case 'id_menu_item_upload':uploadIntoANode(node);break;
			case 'id_menu_item_scan':scanIntoANode(node);break;
			case 'id_menu_item_cfs':makeCfs(node);break;						
				
			default: throw "no action for "+btn.id;break;
							
		}
	}catch(e){
		showError(e);
	}
}

function makeCfs(node){
	//
	try{
		var pliId=node.attributes.CODE;		
		if( pliId && pliId !="" && pliId != "-1"){
			var url="FLDUtilities?srvAction=startCfs&fldKey="+pliId
			var strxml=sendRequest(url)
			var xmlDoc = XmlDocument.create();	
			xmlDoc.loadXML(strxml);
			var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
			var error=eltResult.getAttribute("error");		
		    if(error){		    	
		    	throw error;
		    }
		
			node.ui.setIconCls("icon_cfs");
			node.attributes.ISCFS="true";
	    }
	}catch(ex){
		
		showError(ex);							
	}	
}
function openNode(node){
	var origin="";
	if(node.getOwnerTree().id.indexOf("l_")==0){
		origin="l";
	}else{
		origin="r";		
	}
	searchPli(origin);
}
function refresh(node){
	if(node.attributes.TYPE==TYPE_PLI){
		var origin="";
		if(node.getOwnerTree().id.indexOf("l_")==0){
			origin="l";
		}else{
			origin="r";		
		}
		id=node.getOwnerTree().root.attributes.CODE;
		if(id&&id!=-1){
			openPli(id,origin);
		}
	}else if(node.attributes.TYPE==TYPE_DOC){
		reloadItem(node);
	}
}

function copyNode(node){
	if(__DATA){
		__DATA.enable();
	}   
	__DATA=node;
	
	__BCUT=false;
	
}
function cutNode(node){
	if(__DATA){
		__DATA.enable();
	}  
	node.disable()
	__DATA=node;
	__BCUT=true;
}

function pasteNodeAsk(node){
	var dataType=__DATA.attributes.TYPE;
	var targetType=node.attributes.TYPE;
	var btns={};
	btns.cancel=t("Cancel");	
	if(dataType==targetType){
		btns.ok=t('Above')+" "+node.text;
		btns.yes=t('Below')+" "+node.text;
		btns.no=t('Replace')+" "+node.text;


		Ext.MessageBox.show({
           title:t("Question"),
           msg: t('Paste'),
           buttons:btns,
           fn :function(btn, text){
					    if (btn == 'ok'){
					      	pasteNode(node,"above");
					    }else if(btn=="yes"){
					    	pasteNode(node,"below");
					    }else if(btn=="no"){
					    	pasteNode(node,"replace");
					    }
           },           
           animEl:node.id,
           icon: Ext.MessageBox.QUESTION
       });
	}else{
		pasteNode(node,"append");
	}
}
function pasteNode(node,point){	
	
		var e= new Object();
		e.tree=node.getOwnerTree();
		e.target=node;
		e.data="";
		e.duplicate=!__BCUT;
		e.point=(point=="replace")?"above":point;
		e.source=new Object();
		e.source.tree=__DATA.getOwnerTree();
		e.rawEvent="";
		e.dropNode=__DATA;
		e.cancel=false;
		onDragDrop(e);		
		if(!e.cancel){
			__DATA.enable();	
			var data=__BCUT?__DATA:clone(__DATA);
			switch(point){
				case "above":	node.parentNode.insertBefore(data,node);break;	
				case "below":
					if(node.nextSibling){
						node.parentNode.insertBefore(data,node.nextSibling);
					}else{
						node.parentNode.appendChild(data);
					}
					break;
				case "replace":
					if(node.nextSibling){
						node.parentNode.insertBefore(data,node.nextSibling);
					}else{
						node.parentNode.appendChild(data);
					}
					deleteNode(node);break;
				case "append":node.appendChild( data);break;
			}	
			__DATA=null;
			__BCUT=false;
			afterNodeDrop(e);
		}	
	
	
}
function renameNode(node){
	try{
			
		
		var docID=node.attributes.URI;
		var pliId=node.getOwnerTree().root.attributes.CODE;
		var label=prompt(t("PleaseEnterALabel"),node.text);
		if(label!=null && label!=""){
			var url="FLDUtilities?srvAction=changeOneLabel&fldKey="+pliId+"&docID="+docID+"&label="+escape(label);
			var strxml=sendRequest(url)
			var xmlDoc = XmlDocument.create();	
			xmlDoc.loadXML(strxml);
			var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
			var error=eltResult.getAttribute("error");		
		    if(error){		    	
		    	throw error;
		    }
		    node.setText(label);
	    }
	}catch(ex){
		
		showError(ex);							
	}	
} 
function deleteNode(node){	
	switch(node.attributes.TYPE){
		case TYPE_PLI:deletePliAsk(node.getOwnerTree());break;
		case TYPE_DOC:deleteDocument(node);break;
		case TYPE_FILE:deletefileAsk(node);break;
		default:alert(node.attributes.TYPE);
	}
	
}

function DeleteOnDuplicate(node){
    node.remove();
}

function deleteDocument(node){
	
	if(node.childNodes.length>0){
		var btns={cancel:t('Cancel'),no:t('Delete')};
		if(node.previousSibling){
			btns.ok=t('AttachToPrevious');
		}
		if(node.nextSibling){
			btns.yes=t('AttachToNext');
		}
		Ext.MessageBox.show({
           title:tr["Delete"] +" "+node.text,
           msg: t('whichActionYouWantToPerformforThisDocumentFiles?'),
           buttons:btns,
           fn :function(btn, text){
					    if (btn == 'ok'){
					      	doDeleteDocument(node,"attach",node.previousSibling,true)
					    }else if(btn=="yes"){
					    	doDeleteDocument(node,"attach",node.nextSibling,true)
					    }else if(btn=="no"){
					    	doDeleteDocument(node,"delete",null,true)
					    }
           },           
           animEl:node.id,
           icon: Ext.MessageBox.QUESTION
       });
	
	}else{
		doDeleteDocument(node,"delete",null,true)
	}
	
	
}

function deleteDocumentForAll(node,nextAction,destNode,confirmationMsg){
	Ext.MessageBox.show({
           title:tr["Delete"] +" "+node.text,
           msg: confirmationMsg,
           buttons: Ext.Msg.YESNO,
           fn :function(btn, text){
					    if (btn == 'yes'){
					      	doDeleteDocument(node,nextAction,destNode,true,true)
					    }else{
					    	doDeleteDocument(node,nextAction,destNode,false,true)
					    }
           },           
           animEl:node.id,
           icon: Ext.MessageBox.QUESTION
       });
}

function doDeleteDocument(node,nextAction,destNode,bForce,bConfirm){	
	var fldkey=node.getOwnerTree().root.attributes.CODE;
	var uri=node.attributes.URI;	
	var url="FLDUtilities?srvAction=deleteOneItem&fldKey="+fldkey+"&URI="+uri+"&nextAction="+nextAction;
	if(destNode){
		url+="&nextURI="+destNode.attributes.URI;
	}
	
	url+="&bForce="+bForce;
	
	if(bConfirm){
		url+="&bConfirm="+bConfirm
	}
	var strxml=sendRequest(url)
	var xmlDoc = XmlDocument.create();		
	xmlDoc.loadXML(strxml);
	var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
	var error=eltResult.getAttribute("error");		
    if(error){    	  	
    	throw error;
    }
    var confirm=eltResult.getAttribute("confirm");
    if(confirm){
    	deleteDocumentForAll(node,nextAction,destNode,confirm)
    }else{
    	var tree=node.getOwnerTree()
	    if(nextAction=="attach"){
			for(i=0;i<node.childNodes.length;i++){
				destNode.appendChild(clone(node.childNodes[i]))
			}		
		}
		node.remove();
		refreshThumbnails(tree);
		// check if the other tree contains this uri
		if(bForce){	
			var origin=(tree.id.indexOf("l_")==0)?"l":"r";
			var otherTree;
			if(origin=="l"){
				otherTree=r_tree;
			}else{
				otherTree=r_tree;
			}
			if(otherTree){
				for(i=0;i<otherTree.root.childNodes.length;i++){
					if(otherTree.root.childNodes[i].attributes.URI==uri){
						otherTree.root.childNodes[i].remove();
						refreshThumbnails(otherTree);
						break;
					}			
				}
			}
		}
		
    }
	
}

function clone(node) {
	var atts = node.attributes;
	atts.id = Ext.id();
	var clonedNode = new Ext.tree.TreeNode(Ext.apply({}, atts));
	clonedNode.text = node.text;	 
	for (var i = 0; i < node.childNodes.length; i++) {
		clonedNode.appendChild(clone(node.childNodes[i]));
	}
	return clonedNode;
}

function uploadIntoANode(node){
	openUpload(node,uploadIntoANode_done)
}

function uploadIntoANode_done(node){
	reloadItem(node);
}

function scanIntoANode(node){
	openScan(node,uploadIntoANode_done)
}
