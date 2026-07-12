var TYPE_THUMB=1;
var TYPE_SEP_DOC=2;
var TYPE_SEP_FILE=3;
var openedWin;

function getThumbnailToolbar(origin){
	toolbar=new Ext.Toolbar({ 
	                id:origin+'_thumb_tbr',	               
	                items:[
					new Ext.Toolbar.Button({ 
								id:origin+'_btn_move_up',
								text:tr["Up"],
								iconCls:'icon_move_up',					        
						        tooltip: {text:tr["MoveUp"], autoHide:true},
						      	handler:function(){moveThumbnails("up",origin);}	           
						    }),
					new Ext.Toolbar.Button({ 
								id:origin+'_btn_move_down',
								text:tr["Down"],
								iconCls:'icon_move_down',					        
						        tooltip: {text:tr["MoveDown"], autoHide:true},
						      	handler:function(){moveThumbnails("down",origin);}	 	           
						    })
				
						
					]
	    });
return toolbar;	    
}


/**
 * 1 is the thumbnail type
 * 2 is doc separator
 * 3 is the file separator  
 * 4 is multi Page
 */
	var tpl = new Ext.XTemplate(
		'<tpl for=".">',
			'<tpl if="type == 1">',
	            '<div class="thumb-wrap" id="{id}">',	
	            '<tpl if="multi == 1"><img class="multi-icon" title="multi" onClick="expandMulti(this)" src="icons/icon16/multipleDoc.gif"/></tpl>',          
			    '<div class="thumb"><img src="{THUMB_URL}" title="{name}"></div>',
			    '<span class="x-editable">{shortName}</span>',			
			    '</div>',
	        '</tpl>',
	        '<tpl if="type == 2">',
	            '<div class="thumb-wrap" id="{id}" title="{name}"><hr class="doc_separator"/></div>',
	        '</tpl>',
	         '<tpl if="type == 3">',
	            '<div class="thumb-wrap" id="{id}"><hr class="file_separator"/></div>',
	        '</tpl>',	       
        '</tpl>',
        '<div class="x-clear"></div>'
	);


function prepareThumbailData(data){
    data.shortName = Ext.util.Format.ellipsis(data.name, 20);
    if(data.THUMB_URL==""){
    	data.THUMB_URL=getThumbnailUrlFromEXT(data.EXT,data.URI,data.PAGE_IDX,data.PAGEURI,data.SHOW_ALL_PAGES);
    }
    if(data.URL==""){
    	data.URL=getOpenUrl(data.EXT,data.PAGEURI);
    }							
    return data;
}


function onThumbnailClick( dataview,  index, node, e ){
	var tree,origin;
	if(dataview.id.indexOf("l_")==0){
		tree=l_tree;
		origin="l";
	}else{
		tree=r_tree;
		origin="r";
	}	
	var rec=dataview.getRecord(node);
	var type=rec.get("type");
	if(type==TYPE_THUMB){//file click
		var url=rec.get("URL");
		if(!_ISMULTI){
			showDoc(url);
		}
		//select the document in the tree
		var docid=rec.get("docid");
		treeDoc = tree.getNodeById(docid);
		onDocumentClick(treeDoc);
		
		var filenodeid=rec.get("fileid");
	
		treeFile=tree.getNodeById(filenodeid);	
		tree.expandPath(treeFile.getPath());
		tree.getSelectionModel().select(treeFile, e, e.ctrlKey || e.shiftKey);
		treeFile.ensureVisible();
		
	}else if( type== TYPE_SEP_DOC){//record separator
		var docid=rec.get("docid");
		treeDoc = tree.getNodeById(docid);
		if(treeDoc){
			onDocumentClick(treeDoc);
			tree.expandPath(treeDoc.getPath());
			tree.getSelectionModel().select(treeDoc, e, e.ctrlKey || e.shiftKey);
			treeDoc.ensureVisible();
			
		}
	}else if(type==TYPE_SEP_FILE){
	
	}
	
	
}
function onThumbnailDoubleClick( dataview,  index, node, e ){
	
	var rec=dataview.getRecord(node);
	var type=rec.get("type");
	var origin=(dataview.id.indexOf("l_")==0)?"l":"r";
	switch(type){
		case TYPE_THUMB:
			var uri=rec.get("URL");
			showDoc(uri,false);
			break;
		case TYPE_SEP_DOC:
			addEmptyDoc(rec.get("docid"),origin);
			break;
		case TYPE_SEP_FILE:
			addDocFromExistant(rec.get("fileid"),origin);
			break;		
	}
	
}
function expandMulti(icon){
    var origin=getOriginFromElement(icon);
    var dataView,tree;
    if(origin=="l"){
        dataView=l_dataView;
        tree=l_tree;
    }else{
        dataView=r_dataView;
        tree=r_tree;
    }
    var node=dataView.getNode(icon.parentNode);
    var rec=dataView.getRecord(node);
    var docid=rec.get("docid");
    treeDoc = tree.getNodeById(docid);
    var filenodeid=rec.get("fileid");
    treeFile=tree.getNodeById(filenodeid);
    sendRequest("AisManager?Action=ViewThumbnail&Location=" + treeFile.attributes.URI + "&Page=-1&Icon=icons/icon128/docType_PDF.png",true,callbackLoadThumbnails,icon);

}
function callbackLoadThumbnails(result, icon) {
    var origin=getOriginFromElement(icon);
    var dataView,tree;
    if(origin=="l"){
        dataView=l_dataView;
        tree=l_tree;
    }else{
        dataView=r_dataView;
        tree=r_tree;
    }
    var node=dataView.getNode(icon.parentNode);
    var rec=dataView.getRecord(node);
    var docid=rec.get("docid");
    treeDoc = tree.getNodeById(docid);
    var filenodeid=rec.get("fileid");
    treeFile=tree.getNodeById(filenodeid);  
    treeFile.attributes.SHOW_ALL_PAGES=true;
    loadItem(treeDoc, treeDoc.attributes.ELEMENTS, true, treeFile);
    refreshThumbnails(tree);
}
function onThumbnailRightClick(dataView, index, node, e){
	var old = Ext.get("right-click");
	if(!Ext.isEmpty(old)) {
	    old.remove();
	}
	//building menu items
	var recArray =dataView.getSelectedRecords();
	dataView.select(node,recArray.length>1?true:false)
	onThumbnailClick(dataView, index, node, e);
	var rec=dataView.getRecord(node);
	if(rec.get("type")==TYPE_THUMB){
		var rm=rec.get("RM");
		var rap=rec.get("RAP");
		var dm=rec.get("DM");
		var dd=rec.get("DD");
		var ext=rec.get("EXT");
		var menu_item_overview=new Ext.menu.Item({ 
												text: "<b>"+tr["Overview"]+"</b>",
												iconCls: 'icon_menu_item_overview',
												id:"id_menu_item_overview",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});
		
		var menu_item_OpenFullPage=new Ext.menu.Item({ 
												text: tr["OpenFullPage"],
												iconCls: 'icon_menu_item_OpenFullPage',
												id:"id_menu_item_OpenFullPage",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});
		
		var menu_item_OpenInWebdav=new Ext.menu.Item({ 
												text: tr["OpenInWebdav"],
												iconCls: 'icon_menu_item_OpenInWebdav',
												id:"id_menu_item_OpenInWebdav",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});
		var menu_item_Modify=new Ext.menu.Item({ 
												text: tr["Modify"],
												iconCls: 'icon_menu_item_Modify',
												id:"id_menu_item_Modify",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});
		var menu_item_Delete=new Ext.menu.Item({ 
												text: tr["Delete"],
												iconCls: 'icon_menu_item_Delete',
												id:"id_menu_item_Delete",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});	
		var menu_item_Rights=new Ext.menu.Item({ 
												text: tr["Rights"],
												iconCls: 'icon_menu_item_Rights',
												id:"id_menu_item_Rights",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});	
		var menu_item_Signature=new Ext.menu.Item({ 
												text: tr["Signature"],
												iconCls: 'icon_menu_item_Signature',
												id:"id_menu_item_Signature",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});	
		var menu_item_PDFToolbox=new Ext.menu.Item({ 
												text: tr["PDFToolbox"],
												iconCls: 'icon_menu_item_PDFToolbox',
												id:"id_menu_item_PDFToolbox",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});	
		var menu_item_TIFFToolbox=new Ext.menu.Item({ 
												text: tr["TIFFToolbox"],
												iconCls: 'icon_menu_item_TIFFToolbox',
												id:"id_menu_item_TIFFToolbox",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});	
		var menu_item_ImageMetadata=new Ext.menu.Item({ 
												text: tr["ImageMetadata"],
												iconCls: 'icon_menu_item_ImageMetadata',
												id:"id_menu_item_ImageMetadata",
												handler:function(){onThumbnailRightClickAction(dataView,rec,this)} 
												});	
		//building menu
		dataView.menu = new Ext.menu.Menu({
								id:'right-click',
								items: [
									menu_item_overview,									
									menu_item_OpenFullPage,
									"-"
									]
								});
		var sep = false;						
		if(rm=="true"){
			if(dm == "true"){
			    dataView.menu.add(menu_item_OpenInWebdav);
				dataView.menu.add(menu_item_Modify);
				sep = true;
			}
			if(dd == "true"){
				dataView.menu.add(menu_item_Delete);
				sep = true;
			}
			
		}
		if(rap=="true"){
			if(hasRightThumbnailRight == "yes"){
				dataView.menu.add(menu_item_Rights);
				sep = true;
			}
		}
		if(sep){
			dataView.menu.addSeparator();
		}								
		dataView.menu.add(menu_item_Signature);
		if(ext=="PDF"){
			dataView.menu.add(menu_item_PDFToolbox);			
		}else if(ext=="TIFF"||ext=="TIF"){
			dataView.menu.add(menu_item_TIFFToolbox);
		}else if(ext=="JPG"||ext=="JPEG"){
			dataView.menu.add(menu_item_ImageMetadata);		
		}
							

		//showing the menu
		dataView.menu.showAt(e.getXY());
	}
	e.stopEvent();
}
//['id','name', 'URI', 'url','record','type',"docIndex","fileIndex"]
function onThumbnailRightClickAction(dataview,rec,btn){ //when a thumbnail context menu item is pressed
	try{
		checkSession();
		switch(btn.id){  
			case 'id_menu_item_overview':showDocInWindow(rec.get("URL"),false);break;
			case 'id_menu_item_OpenFullPage':showDocInWindow(rec.get("URL"),true);break;
			case 'id_menu_item_OpenInWebdav':openDocInWebdav(dataview,rec);break;										  	 
			case 'id_menu_item_Modify':updateDoc(rec);break;
			case 'id_menu_item_Delete':gridDeleteFile(dataview,rec);break;
			case 'id_menu_item_Rights':updateRight(rec);break;
			case 'id_menu_item_Signature':signDoc(rec);break;
			case 'id_menu_item_PDFToolbox':openPDFToolBox(dataview,rec);break
			case 'id_menu_item_ImageMetadata':openImageMetadata(dataview,rec);break;
			case 'id_menu_item_TIFFToolbox':openTiffToolBox(dataview,rec);break;
			default: throw "no action for "+btn.id;break;
							
		}
	}catch(e){
		showError(e);
	}
}

function openDocInWebdav(dataview,rec){

    var sExt = rec.get("EXT");
    switch(sExt){
       case "DOC":
       case "DOCX":
        LaunchExe(dataview,rec, "winword");
        break;
       case "XLS":
       LaunchExe(dataview,rec, "excel");
        break;
       case "PPT":
       case "PPTX":
        LaunchExe(dataview,rec, "powerpnt");
        break;
       case "MPP":
        LaunchExe(dataview,rec, "winproj");
        break;
       default:
       showDocInWindow(rec.get("URL"),true)
    }
  }
  


function openTiffToolBox(dataview,rec){

	var args= new Object();
    args.dataview=dataview;
    args.rec=rec;
  	var url="AisManager?Action=GetInfo&Template=ais/tifftoolbox&DisplayButton=false&FullInfo=yes&Location="+rec.get("URI")+"&Target=_self&Description="+rec.get("name");  
   	openedWin = openNewWindow(t("TifToolbox"),url,false,"icon_menu_item_ImageMetadata",'','',false,onToolBoxOkPressAction,args);
   	
}

function openImageMetadata(dataview,rec){
	var args= new Object();
    args.dataview=dataview;
    args.rec=rec;
  	var url="ShowPage?UseFM=yes&Template=apps/ais/templates/metadata_editor&uri="+rec.get("URI")+"&descr="+rec.get("name");  
   	openedWin = openNewWindow(t("ImageMetaData"),url,false,"icon_menu_item_ImageMetadata",'','',null,onToolBoxOkPressAction,args);
}
function updateDoc(rec) {
    var sService = '';
    var url= 'ShowPage?UseFM=yes&DocURI=' + rec.get("URI") + '&Template=Records/frmDocUpdate.htm';
    url+='&ContextParams=';
    url+='R.UPLOAD.ShuntURI='+ sService+';';
    url+='R.UPLOAD.ShuntGroup=esdb:///'+doc.getDBName()+'/'+doc.getTableName()+'/;';
   	openNewWindow(tr["Modify"],url,false,"icon_menu_item_Modify");
 }

function deletefileAsk(node){
	var page=node.attributes.PAGE_IDX;
	var btns={cancel:t('Cancel')};
	btns.no=t('DeleteFile');
	if(page>=0){
		//ask if delete all document
		btns.yes=t('DeleteCurrentPageOnly');
	}			
	Ext.MessageBox.show({
           title:t('Delete'),
           msg: t('DeletingFile...')+" ["+node.text+"]",
           buttons: btns,
           fn:function(btn){
           				if(btn=="yes"){
           					deleteFilePage(node)
           				}else if(btn=="no"){
           					deleteFile(node);
           					
           				}
           	},
           animEl:node.id,
           icon: Ext.MessageBox.QUESTION
       });
 
}
function deleteFile(node){
	var uri=node.attributes.URI
	var url="Doc?Action=Delete&DocURI=" + uri;
	var strxml=sendRequest(url)
	var xmlDoc = XmlDocument.create();		
	xmlDoc.loadXML(strxml);
	var error=xmlDoc.getElementsByTagName('message');
	if(error.length>0){
		var msg=error[0].firstChild.nodeValue;
		throw msg;
	}else{
		reloadItem(node.parentNode)
	}
	
	
}

function deleteFilePage(node){

	var url="FLDUtilities?srvAction=DeleteOnePage&DocURI=" + node.attributes.URI+"&Page="+node.attributes.PAGE_IDX;
	var strxml=sendRequest(url)
	var xmlDoc = XmlDocument.create();		
	xmlDoc.loadXML(strxml);
	var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
	var error=eltResult.getAttribute("error");		
	if(error){		    	
	    	throw error;
	}else{
		reloadItem(node.parentNode)
	}
	
}
function gridDeleteFile(dataview,rec){
	

	var tree;
	if(dataview.id.indexOf("l_")==0){
		tree=l_tree;		
	}else{
		tree=r_tree;		
	}	
	
	//remove the file from the tree
	var fileid=rec.get("fileid");
	treeDoc = tree.getNodeById(fileid);
	
	deletefileAsk(treeDoc)	

}
  
function updateRight(rec){
	var url='AisManager?Action=GetRightList&Format=image/jpeg&MaxSize=100&Location=' + rec.get("URI") + '&Template=Records/docRights.htm';
	openNewWindow(tr["Rights"],url,false,"icon_menu_item_Rights");
}

function signDoc(rec){
	var url="Doc?Action=AddSignature&DocURI=" + rec.get("URI");
	var strxml=sendRequest(url)
	var xmlDoc = XmlDocument.create();		
	xmlDoc.loadXML(strxml);
	var error=xmlDoc.getElementsByTagName('message');
	if(error.length>0){
		var msg=tr["UnknownError"];
		msg=error[0].firstChild.nodeValue;
		throw msg;
	} 

}
function openPDFToolBox(dataview,rec){
	
     var url = "AisManager?Action=GetInfo"
              + "&Template=apps/fld/templates/separation/ais/pdftoolbox.htm"
              + "&FullInfo=yes"
              + "&Location="+rec.get("URI")
              + "&Description="+rec.get("name");
    var args= new Object();
    args.dataview=dataview;
    args.rec=rec;

	openedWin = openNewWindow(tr["PDFToolbox"],url,false,"icon_menu_item_PDFToolbox",'','',false,onToolBoxOkPressAction,args);
}
function onToolBoxOkPressAction(frameName,args){
	
	try{
    	var tree;
    	dataview=args.dataview;
		rec=args.rec;
		if(dataview.id.indexOf("l_")==0){
			tree=l_tree;
		}else{
			tree=r_tree;
		}	
    	
		var docid=rec.get("docid");
		treeDoc = tree.getNodeById(docid);
		var doc = window.frames[frameName];
		if(doc){
			var dest = doc.document.getElementById('destination');
			if(dest){
				doc.send(dest.value)
			}
			__LASTWIN.close();
			var mask=new Ext.LoadMask(__LASTWIN.body, {msg:t('Working')});
			mask.show();
			var task = new Ext.util.DelayedTask(function(){mask.hide();});      
        	task.delay(1000);
			reloadItem(treeDoc)
		}
    }catch(e){
    	showError(e)
    }
}

function cleanThumbnails(tree){
	thumbs= [];
	origin="";
	if(tree.id.indexOf("l_")==0){
		docsSTORE=l_docsSTORE;
		origin="l";
	}else{
		origin="r";
		docsSTORE=r_docsSTORE;
	}
	thumbs.push([origin+"_thumb_sep_0", "Document 0","","",origin+"_document_0",2,0,0]);
	
	docsSTORE.loadData(thumbs,false);
}
function refreshThumbnails(tree){
	thumbs= [];
	origin="";
	if(tree.id.indexOf("l_")==0){
		docsSTORE=l_docsSTORE;
		origin="l";
	}else{
		origin="r";
		docsSTORE=r_docsSTORE;
	}
	var items=tree.root.childNodes;
	for(var i=0;i<items.length;i++){
			var lab=items[i].text;
			//add sep for the record
			thumbs.push([Ext.id(), lab,"",items[i].id,TYPE_SEP_DOC,""]);
	    	var documents=items[i].childNodes;
	    	if(documents.length>0){
		    	     	
			    	for(var j=0;j<documents.length;j++){
			    		var filename=documents[j].text;	    		
				    	var ext=documents[j].attributes.EXT;
				    	var uri=documents[j].attributes.URI;	    		
						documents[j].attributes.THUMB_ID=Ext.id();
			    		if(documents[j].attributes.SHOW_ALL_PAGES){			    						   		    
						   	thumbs.push(
						   			[documents[j].attributes.THUMB_ID, 
						   			filename,
						   			uri,
						   			items[i].id,
						   			TYPE_THUMB,
						   			documents[j].id,
						   			documents[j].attributes.PAGE_URI,
						   			documents[j].attributes.PAGE_THUMB,
						   			documents[j].attributes.PAGE_URL,						   			
						   			documents[j].attributes.RM,
						   			documents[j].attributes.RAP,
						   			documents[j].attributes.DM,
						   			documents[j].attributes.DD,
						   			ext,
						   			0]);
						   	if(j<documents.length-1){
						   		thumbs.push([Ext.id(), "","",items[i].id,TYPE_SEP_FILE,documents[j].id]);
						   	}
			    		}else{
			    			//show one multi page			    				
			    			thumbs.push(
						   			[documents[j].attributes.THUMB_ID, 
						   			filename,
						   			uri,
						   			items[i].id,
						   			TYPE_THUMB,
						   			documents[j].id,
						   			documents[j].attributes.PAGE_URI,
						   			documents[j].attributes.PAGE_THUMB,
						   			documents[j].attributes.PAGE_URL,						   			
						   			documents[j].attributes.RM,
						   			documents[j].attributes.RAP,
						   			documents[j].attributes.DM,
                                    documents[j].attributes.DD,
						   			ext,
						   			1]);
			    		}	    		
			    		
			    	}
	    	}
	}
	docsSTORE.loadData(thumbs,false);
}

function moveThumbnails(direction,origin){
	var tree,dataview;
	if(origin=="l"){		
		tree=l_tree;
		dataview=l_dataView;
	}else{		
		tree=r_tree;
		dataview=r_dataView;
	}

	var recs=dataview.getSelectedRecords();
	if(direction.toUpperCase() == "UP"){
		recs.sort(sort_by('fileid', false));
	}else{
		recs.sort(sort_by('fileid', true));
	}
	
	for( i=0;i<recs.length;i++){
		if(recs[i].get("type")==TYPE_THUMB){
			moveTreeNode(recs[i].get("fileid"),direction,tree);
		}
	}
}

var sort_by = function(field, reverse){
   return function (a,b) {
       var A = a.get(field), B = b.get(field);
       return (A < B ? -1 : (A > B ? 1 : 0)) * [1,-1][+!!reverse];                  
   }
}

function moveTreeNode(id,direction,tree){	
	
	var targetNode;

	var node=tree.getNodeById(id);	
	var e= new Object();
	e.tree=node.getOwnerTree();
	e.dropNode=node;
	e.data="";
	e.duplicate=false;
	e.source=new Object();
	e.source.tree=node.getOwnerTree();
	e.rawEvent="";	
	e.cancel=false;
	switch(direction){
		case "up":
			if(node.previousSibling){
				e.point="above";
				e.target=node.previousSibling;
			}else{
				if(node.parentNode.previousSibling){
					e.point="below";
					e.target=node.parentNode.previousSibling.lastChild;
				}
			}
			break;
		
		case "down":
			if(node.nextSibling){
				e.point="below";
				e.target=node.nextSibling;
			}else{
				if(node.parentNode.nextSibling){
					e.point="above";
					e.target=node.parentNode.nextSibling.firstChild;
				}
			}
			break;
			
	}
   if(e.target){
		onDragDrop(e);		
		/*if(!e.cancel){
			target=e.target.parentNode;
			if(e.point=="above"){
				target.insertBefore(node,e.target);
			}else{
				target.insertBefore(node,e.target.nextSibling);
			}
			setTimeout(function(){afterMoveAction(tree,node);},2);
			
		}*/	
	}
	
	function afterMoveAction(tree,node){
		refreshThumbnails(tree)	
		tree.getSelectionModel().select(node);
		node.ensureVisible();
		onFileClick(node);
	}
}

function addDocFromExistant(startFileID,origin){
	var tree=(origin=="l")?l_tree:r_tree;
	var fileNode=tree.getNodeById(startFileID);
	if(fileNode.nextSibling){
		tree.getSelectionModel().select(fileNode.nextSibling)
		addEmptyDoc(startFileID, origin)
	}else{
		tree.getSelectionModel().select(fileNode.parentNode);
		addEmptyDoc(startFileID, origin)
	}
}


function addEmptyDoc(startFileID,origin){	
	showSqlTarget(addEmptyDocFromSqlTarget,origin,startFileID);
	
}
function addEmptyDocFromSqlTarget(dbname,tableName,prfuri,origin,doc){
	var handler=(origin=="l")?addEmptyDoc_done_l:addEmptyDoc_done_r;
	openDocumentEditor(dbname,tableName,-1,prfuri,handler,"","",doc)
}
function addEmptyDoc_done_l(record){
	addEmptyDoc_done(record,l_tree)
}
function addEmptyDoc_done_r(record){
	addEmptyDoc_done(record,r_tree)
}


function addEmptyDoc_done(record,tree){
	try{
	    var nodes=tree.getSelectionModel().getSelectedNodes();
	    var node = nodes[0];	
		var type=node.attributes.TYPE;
		var nearBy,idxDoc,previousNode,pageIdx;
		switch(type){			
			case TYPE_DOC :
				previousNode=node;
				nearBy=node.attributes.URI;
				idxDoc=-1
				pageIdx=-1
				break;
			case TYPE_FILE :
				previousNode=node.parentNode;
				nearBy=node.parentNode.attributes.URI;
				idxDoc=node.attributes.IDX;
				pageIdx=node.attributes.PAGE_IDX;
				break;
			default :
				nearBy="";
				idxDoc=-1;
				pageIdx=-1;
				break;		
		}
		
		
	
		var newRecURI="esdb:///"+record.getDBName()+"/"+record.getTableName()+"/"+record.getCleanKey();		
		var pliId=tree.root.attributes.CODE;
		var label="";//prompt(t("PleaseEnterALabel"));
		var fields = record.getAllFields();
   		for (var i=0; i<fields.length; i++) {
	    	var field = fields[i];
	    	label=field.getVisibleValue();
	    	if(label!=""){
	    		break;
	    	}
	    	
	    }
		
		
		var url="FLDUtilities?srvAction=AddOneItem&fldKey="+pliId+"&docID="+newRecURI+"&nearBy="+nearBy+"&idxDoc="+idxDoc+"&pageIdx="+pageIdx+"&label="+escape(label);
		var strxml=sendRequest(url)
		var xmlDoc = XmlDocument.create();	
		xmlDoc.loadXML(strxml);
		var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
		var canUpdate=eltResult.getAttribute("update");
		var canDelete=eltResult.getAttribute("delete");
		
		var error=eltResult.getAttribute("error");		
	    if(error){		    	
	    	throw error;
	    }else{
	    	
	    
	    	
	    	var doc = new Tree.TreeNode({
						        text:label,
						        allowDrag:true, 
						        allowDrop:true, 
						        id: Ext.id(),
								iconCls: 'icon_document',
								listeners: {
									click: onDocumentClick
									}
						    });
			doc.attributes.TYPE=TYPE_DOC;			
			doc.attributes.DBNAME=record.getDBName();
			doc.attributes.TABLENAME=record.getDBTable();
			doc.attributes.CODE=record.getCleanKey();
			doc.attributes.URI=newRecURI;
			doc.attributes.UPDATE = canUpdate;
			doc.attributes.DELETE = canDelete;
			if(previousNode){
				if(previousNode.nextSibling){
					tree.root.insertBefore(doc,previousNode.nextSibling)
				}else{
					tree.root.appendChild(doc);
				}
				if(idxDoc>=0){					
					reloadItem(previousNode);
					reloadItem(doc);			
				}
			}else{
				tree.root.appendChild(doc);
			}
			tree.root.attributes.ISCFS = eltResult.getAttribute("isStartCFS");
	    	refreshThumbnails(tree)	;
	    	
	    		
	    	
	    }
	   
	}catch(ex){
		
		showError(ex);							
	}	
	
}
