var myEvent = window.attachEvent || window.addEventListener;
var chkevent = window.attachEvent ? 'onbeforeunload' : 'beforeunload'; /// make IE7, IE8 compatible

            myEvent(chkevent, function(e) { // For >=IE7, Chrome, Firefox
            	doOnUnLoad();

            });

            function doOnUnLoad() {
            	if (document.forms.send.folderIdLeft.value||document.forms.send.folderIdRight.value){
            	window.open("FLDUtilities?srvAction=UnlockFld&folderIdLeft="+document.forms.send.folderIdLeft.value+"&folderIdRight="+document.forms.send.folderIdRight.value,"hframe");
            	}

            	
            }
             
function onButtonClick(btn){ //when a button in the toolbar is clicked, it check its name to launch the action
	try{
		
		switch(btn.id){  
			case 'l_btn_open'	     : searchPli("l");
									   break;
			case 'r_btn_open'	     : searchPli("r");
									   break;
			case 'l_btn_delete'	     : checkSession();deletePliAsk(l_tree);
									   break;
			case 'r_btn_delete'	     : checkSession();deletePliAsk(r_tree);
									   break;
			case 'l_btn_new'	     : checkSession();openDocumentEditor("","",-1,"",createPli_done_l);
									   break;
			case 'r_btn_new'	     : checkSession();openDocumentEditor("","",-1,"",createPli_done_r);	
									   break;
			case 'btn_mode'			 : checkSession();switchMode(btn);
									   break;
			case 'btn_merge'		 : checkSession();fctMerge();
									   break;
			case 'btn_commit'        : checkSession();if (origin == "l"){ commit(l_tree);} else{commit(r_tree);};
                                       break;
            case 'r_btn_dup'        :checkSession();duplicate(r_tree);
                                       break;
            case 'l_btn_dup'        :checkSession();duplicate(l_tree);
                                       break;
			case 'btn_goToes'		 : window.open('start', '_top');
									   break;
							
		}
	}catch(e){
		showError(e);
	}
}


function duplicate(tree){
    var pliId="";
    var itemsuris ="";
    
       
      var pliId=tree.root.attributes.CODE;

      var nodes = tree.getSelectionModel().getSelectedNodes();
          for(var i=0; i< nodes.length; i++){
           if(nodes[i].attributes.CODE == pliId){
               itemsuris = "";
               break;
           }
           if(nodes[i].attributes.TYPE != TYPE_FILE){
	           var URI = nodes[i].attributes.URI;
	      
	           if(i==0){
	               itemsuris = URI;
	           }else{
	               itemsuris +="," + URI;
	           }
           }
        }
    if(tree.id.indexOf("l_")==0){
            origin="l"; 
    }else{
        origin="r"; 
    }
    __OPENEDWIN = openDocumentDuplicate(pliId, itemsuris, origin,950);

}

function commit(tree){

    var root = tree.getRootNode();  
    xml = getXmlPrcHeader("xmlData", "ROOT");

    xml +="<folder oldID='"+root.attributes.CODE+"'>";
    
	var nodes = root.childNodes;
	
	if(root.attributes.xmlModif){
	  var xmlroot = root.attributes.xmlModif;
	    if(xmlroot.substring(0, 5) != "<ATTR"){
            xmlroot = xmlroot.substring(xmlroot.indexOf("<ATTR"), xmlroot.length);
        }
        xml += xmlroot;
	}
	 xml +="<items>";
    for (i = 0 ; i < nodes.length; i ++){
        if(nodes[i].attributes.xmlModif){
             xml +="<item dbname='"+nodes[i].attributes.DBNAME+"' tablename='"+nodes[i].attributes.TABLENAME+"' label='"+nodes[i].text+"' rank='"+i+"' >";
            if(nodes[i].attributes.xmlModif){
                var xmlmodif = nodes[i].attributes.xmlModif;
                if(xmlmodif.substring(0, 5) != "<ATTR"){
                    xmlmodif = xmlmodif.substring(xmlmodif.indexOf("<ATTR"), xmlmodif.length);
               }
              
                xml += xmlmodif;
            }
            
            xml +="<files>";
            var filesnodes = nodes[i].childNodes;
             for (j = 0 ; j < filesnodes.length; j ++){
            	 if(filesnodes[j].attributes.PAGE_URI && filesnodes[j].attributes.PAGE_URI!=""){
            		 xml +="<file name='"+filesnodes[j].attributes.NAME+"'>" +filesnodes[j].attributes.URI+"</file>";
            	 }
               
               
             }
            xml +="</files>";
            xml +="</item>";

        }
        
    }
     xml +="</items>";
    xml +="</folder>";
   
    xml += getXmlPrcRootFooter("ROOT");

    var xmlHttp = XmlHttp.create();

    var url = "FLDUtilities?srvAction=commitDuplicate";
  
    xmlHttp.open('POST', url, false);

    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send(xml);
    
    rtVal = xmlHttp.responseText;
    var xmlDoc = XmlDocument.create();
    var id = "";
  
        xmlDoc.loadXML(rtVal);
        var result=xmlDoc.getElementsByTagName('result')[0]
        if(result.getAttribute("status")=="ok"){
             id = result.firstChild.nodeValue;
            
              Ext.MessageBox.show({
		           title:tr["OpenFolder"] +" "+id,
		           msg: tr["DoYouWantToOpenTheDuplicatedFolder"],
		           buttons: Ext.Msg.YESNO,
		           fn :function(btn, text){
		                        if (btn == 'yes'){
		                            origin=getOrigin(tree.id);
		                            parent.openPli(id,_Origin);
		                        }
		                        parent.__OPENEDWIN.close();
		           },
		           icon: Ext.MessageBox.QUESTION
		    });
        }else{
            var message = result.firstChild.nodeValue; 
             Ext.MessageBox.show({
		           title: 'Error',
		           msg: message,
		           buttons: Ext.MessageBox.OK,      
		           icon: Ext.MessageBox.ERROR
		       });
        }
}

function getXmlPrcRootFooter(rootName) {
    var xml = '</' + rootName + '>\n';
    xml += ']]></string></value>\n';
    xml += '         </member>\n';
    
    xml += '           </struct>\n';
    xml += '    </value>\n';
    xml += '      </param>\n';
    xml += '   </params>\n';
    xml += '</methodCall>';
    return xml;
}


function fctMerge(){

if(r_tree.root.attributes.CODE&&l_tree.root.attributes.CODE&&r_tree.root.attributes.CODE!="-1"&&l_tree.root.attributes.CODE!="-1"){
	var btns={yes:t('yes'),no:t('no')};
	Ext.MessageBox.show({
           title:t('MergePli'),
           msg: t('AreYousureYouWantToMergeBothPli?'),
           buttons: btns,
           fn:function(btn){if(btn=="yes"){doMerge()}},
           animEl:l_tree,
           icon: Ext.MessageBox.QUESTION
       });
}else{
	Ext.MessageBox.show({
           title:t('MergePli'),
           msg: t('YouMustOpenTwoPli'),
           buttons: {yes:t('Ok')},         
           animEl:l_tree,
           icon: Ext.MessageBox.WARNING
       });
}



}
function doMerge(){
	try{
		var fldkey=l_tree.root.attributes.CODE;
		var mergeFldId=	r_tree.root.attributes.CODE;
		var url="FLDUtilities?srvAction=mergeTwoPli&fldKey="+fldkey+"&mergeFldId="+mergeFldId;
		var strxml=sendRequest(url)
		var xmlDoc = XmlDocument.create();		
		xmlDoc.loadXML(strxml);
		var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
		var error=eltResult.getAttribute("error");		
	    if(error){    	  	
	    	throw error;
	    }
	    refreshFolder(l_tree.root.attributes.CODE,"l");
	    newPli(r_tree);
    }catch(e){
		showError(e);
	}
}

function switchMode(btn){
	document.forms.send.isMulti.value=btn.pressed;
	document.forms.send.splitFolderContext.value=_splitFolderContext;
	document.forms.send.submit();

}


var SEARCH_WIN;

function searchPli(origin){
	checkSession();
	var ids="";
	if(l_tree && l_tree.root && l_tree.root.attributes.CODE && l_tree.root.attributes.CODE!= "" && l_tree.root.attributes.CODE != "-1"){
		ids=l_tree.root.attributes.CODE;
	}
	if(r_tree && r_tree.root && r_tree.root.attributes.CODE &&r_tree.root.attributes.CODE != "" && r_tree.root.attributes.CODE != "-1"){
		ids= (ids=="")?r_tree.root.attributes.CODE : ids + "," + r_tree.root.attributes.CODE;
	}
	SEARCH_WIN=openNewWindow("${tr.Search}","ShowPage?UseFM=yes&Template=apps/fld/templates/separation/search/frmLink.htm&DBName="+PLI_DBNAME+"&TableName="+PLI_SEARCH+"&IsMulti=false&origin="+origin+"&ids="+ids);
}

 
 	  
 
 
 function createPli_done_l(record){
 	openPli(record.getCleanKey(),"l");
 }
 function createPli_done_r(record){
 	openPli(record.getCleanKey(),"r");
 }

function newPli(tree){
	tree.root.attributes.DBNAME="";
	tree.root.attributes.CODE="-1";
	origin=getOrigin(tree.id);
	tree.root.setText(t("Pli"));
	if(Ext.getCmp(origin+"_btn_delete")){
		Ext.getCmp(origin+"_btn_delete").disable();
	}
	if(Ext.getCmp(origin+"_btn_dup")){
        Ext.getCmp(origin+"_btn_dup").disable();
    }
	onDocumentClick(tree.root);
	while(tree.root.firstChild) {
		tree.root.removeChild(tree.root.firstChild);
	}
	cleanThumbnails(tree);
}
function openPli(id,origin, itemsURIS){
	try{
		
		if(SEARCH_WIN){
			SEARCH_WIN.close();
		}
		//check if it's already opened in the other tree
	    var tree;
	    if(origin=="l"){
	    	tree=l_tree;	    
	    }else if(origin=="r"){
	    	tree=r_tree;	    	
	    }
	    var oldFolderId = null;
	    if(tree ) {
	    	oldFolderId = tree.root.attributes.CODE;
	    	if (oldFolderId == id) {
	    	throw tr["PliAlreadyOpened"];
	    }
	    }
		var url="FLDUtilities?srvAction=viewfld&bIncludeDocs=true&fldKey="+id;
		url += "&lock=true";
		if (oldFolderId != null) {
			url += "&folderToUnlock="  + oldFolderId;
			initViewDocPanel(r_panel,tr["ClickAFILE"]);
		}
		if(itemsURIS){
		  url+="&ItemsURIS=" + itemsURIS;
		}
		sendRequest(url,true,openPli_handler,origin)
	}catch(e){
		showError(e);
	}
}

function refreshFolder(id,origin){
    var tree;
    if(origin=="l"){
        tree=l_tree;        
    }else if(origin=="r"){
        tree=r_tree;            
    }
    var url="FLDUtilities?srvAction=viewfld&bIncludeDocs=true&fldKey="+id;
    sendRequest(url,true,openPli_handler,origin);
}



function openPli_handler(strxml,origin){
		var xmlDoc = XmlDocument.create();	
		xmlDoc.loadXML(strxml);
		var eltFolder=xmlDoc.getElementsByTagName('FOLDER')[0];
		var error=eltFolder.getAttribute("error");		
	    if(error){
	    	throw error;
	    }
	    var tree,docsSTORE;
	    var frm=document.forms.send;
		var id=eltFolder.getAttribute("id");
		var label=eltFolder.getAttribute("label");
	    if(origin=="l"){
	    	tree=l_tree;
	    	docsSTORE=l_docsSTORE;
	    	frm.folderIdLeft.value=id;
	    }else if(origin=="r"){
	    	tree=r_tree;
	    	docsSTORE=r_docsSTORE;
	    	frm.folderIdRight.value=id;
	    }
	   
	   	 //clean the tree
	    while(tree.root.firstChild) {
			  tree.root.removeChild(tree.root.firstChild);
			}
		var isCfs=eltFolder.getAttribute("iscfs");	
		if(isCfs=="true"){
			tree.root.ui.setIconCls("icon_cfs");
		}else{
			tree.root.ui.setIconCls("icon_pli");
		}
		tree.root.attributes.ISCFS=isCfs;							
		tree.root.attributes.DBNAME=eltFolder.getAttribute("fldDBName");
		tree.root.attributes.TABLENAME=eltFolder.getAttribute("fldTableName");
		tree.root.attributes.CODE=eltFolder.getAttribute("id");
		
		tree.root.attributes.UPDATE=eltFolder.getAttribute("update");
		tree.root.attributes.DELETE=eltFolder.getAttribute("delete");	
		
		if(eltFolder.getElementsByTagName('ATTRIBUTES')[0]){
            var strXmlModif = serializeXML(eltFolder.getElementsByTagName('ATTRIBUTES')[0]);
            tree.root.attributes.xmlModif = strXmlModif;
        }	
	 	
	 	tree.root.setText(label);	    
		onDocumentClick(tree.root);			
		tree.getSelectionModel().select(tree.root)			    
	    var items=xmlDoc.getElementsByTagName('ITEM');	 
	
		for(var i=0;i<items.length;i++){
			lab= tr["Unknown"]+" "+i;			
			doc = new Tree.TreeNode({
						        text:lab,
						        allowDrag:true, 
						        allowDrop:true, 
						        id: Ext.id(),
								iconCls: 'icon_document',
								listeners: {
									click: onDocumentClick
									}
						    });
			
	    	tree.getRootNode().appendChild(doc);
	    	loadItem(doc, items[i]);
	    	
	    }
	    
	    tree.root.expand();
	    refreshThumbnails(tree);
	    if(Ext.getCmp(origin+"_btn_delete")){
	    	Ext.getCmp(origin+"_btn_delete").enable();
	    }
	    if(Ext.getCmp(origin+"_btn_dup")){
            Ext.getCmp(origin+"_btn_dup").enable();
        }
}


var _FIRST_ITEM;
var _SECOND_ITEM;

function reloadLastItems(){
	try{
		if(_FIRST_ITEM){
			reloadItem(_FIRST_ITEM);
			
			
		}
		if(_SECOND_ITEM&&_SECOND_ITEM.id!=_FIRST_ITEM.id){
			reloadItem(_SECOND_ITEM);
			
		}
		_SECOND_ITEM=null;
		_FIRST_ITEM=null;
	}catch(ex){
		e.cancel=true;
		showError(ex);							
	}	
}

function reloadItem(node){
		var url="FLDUtilities?srvAction=loadItem&bIncludeDocs=true&docUri="+node.attributes.URI+"&fldKey="+node.getOwnerTree().root.attributes.CODE;
		var isExpanded=node.isExpanded();
		strxml=sendRequest(url,false);
		var xmlDoc = XmlDocument.create();	
		xmlDoc.loadXML(strxml);
		var eltItem=xmlDoc.getElementsByTagName('ITEM')[0];
		var error=eltItem.getAttribute("error");		
	    if(error){
	    	throw error;
	    }
	    loadItem(node,eltItem);
	    refreshThumbnails(node.getOwnerTree());
	    
	    if(isExpanded){
	    	node.expand();
	    }
}


function loadItem(doc,eltItem,showAllPages, file){
	var lab=eltItem.getAttribute("label");
	if(!lab&&lab.length<=0){
		lab= tr["Unknown"];
	}
	//make sure the doc has no files
	while(doc.firstChild) {
		doc.removeChild(doc.firstChild);
	}
	doc.setText(lab);
	doc.attributes.TYPE=TYPE_DOC;			
	doc.attributes.DBNAME=eltItem.getAttribute("dbname");
	doc.attributes.TABLENAME=eltItem.getAttribute("tablename");
	doc.attributes.CODE=eltItem.getAttribute("code");
	doc.attributes.URI=eltItem.getAttribute("uri");
	doc.attributes.ELEMENTS=eltItem;		
	doc.attributes.URI=eltItem.getAttribute("uri");
	doc.attributes.UPDATE=eltItem.getAttribute("update");
	doc.attributes.DELETE=eltItem.getAttribute("delete");	
	if(eltItem.getElementsByTagName('ATTRIBUTES')[0]){
	   var strXmlModif = serializeXML(eltItem.getElementsByTagName('ATTRIBUTES')[0]);
	   doc.attributes.xmlModif = strXmlModif;
	}
	var eltFiles=eltItem.getElementsByTagName('FILES')[0];
	var pageCount=parseInt(eltFiles.getAttribute("PCount"));
	
	doc.attributes.NBP=pageCount;
	var files=eltItem.getElementsByTagName('FILE');	    
	for(var j=0;j<files.length;j++){
		var pageCount=parseInt(files[j].getAttribute("PCount"));
		var hasManyPages=(files[j].getAttribute("hasManyPages")=="true");
		//doc.attributes.NBP=pageCount;
		var pages=files[j].getElementsByTagName('PAGE');
		var filename=files[j].getAttribute("filename");
		var desc=files[j].getAttribute("description");
		var ext=files[j].getAttribute("ext");
		var uri=files[j].getAttribute("uri");
		var fileIdx=files[j].getAttribute("idx");
		var RM=files[j].getAttribute("CanModify");
		var RAP=files[j].getAttribute("CanAssignPermission");
		var DM=files[j].getAttribute("CanModifyDoc");
		var DD=files[j].getAttribute("CanDeleteDoc");
		var show_all_pages;
		
		if(showAllPages && (file && uri == file.attributes.URI)){
			show_all_pages = showAllPages;
		}else{
			show_all_pages = !hasManyPages;
		}
		if(_DUPLICATE){
			show_all_pages=false;
		}
    	if(pages.length==1){
    		//in case of one page document
    		var pageUri=pages[0].getAttribute("URI");    		
    		filenode =buildFileNode(desc,ext,uri,fileIdx,-1,pageUri,RM,RAP,DM,DD,true);				
		    doc.appendChild(filenode) ;		
    	}else{
    		if(show_all_pages){
	    		for(k=0;k<pages.length;k++){
		    		var pageUri=pages[k].getAttribute("URI");	    		
		    		var pageIdx=pages[k].getAttribute("idx");
		    		filenode =buildFileNode(desc,ext,uri,fileIdx,pageIdx,pageUri,RM,RAP,DM,DD,true);				
				    doc.appendChild(filenode) ;	
	    		}
    		}else{
    			var pageUri=pages[0].getAttribute("URI");		
    			filenode =buildFileNode(desc,ext,uri,fileIdx,pages.length-1,pageUri,RM,RAP,DM,DD,false);				
		    	doc.appendChild(filenode) ;	
    		}
    	
    	}
	
			    
	    	
	}
	    
}

function serializeXML(data) {
    var xml;
    if (window.ActiveXObject) {
        xml = data.xml;

    }
    // code for Mozilla, Firefox, Opera, etc.
    else {
        xml = (new XMLSerializer()).serializeToString(data);
    }
  
    return xml;
}

function buildFileNode(desc,ext,uri,fileIdx,pageIdx,pageUri,RM,RAP,DM,DD,show_all_pages){
	pageIdx=parseInt(pageIdx);
	var filename = desc;
	if(pageIdx>=0){
		desc=desc+"["+(pageIdx +1) +"]"
	
	}
	if(show_all_pages){
		icon = ext.toLowerCase();
	}else{
		icon = "mode";
	}
	filenode = new Tree.TreeNode({
					text:desc , 
					allowDrag:true, 
		        	allowDrop:false, 									
					iconCls :'icon_'+icon,
					id:Ext.id()
				});

	if(!_DUPLICATE){
	   filenode.on("click", onFileClick);
       filenode.on("dblclick", onFileDoubleClick);
	}
	
	if(show_all_pages){
		filenode.attributes.SHOW_ALL_PAGES=true;
	}else{
		filenode.attributes.SHOW_ALL_PAGES=false;
	}
	filenode.attributes.NAME=filename;
	filenode.attributes.TYPE=TYPE_FILE;
	filenode.attributes.URI=uri;
	filenode.attributes.EXT=ext;
	filenode.attributes.IDX=fileIdx;
	filenode.attributes.PAGE_IDX=pageIdx;
	filenode.attributes.PAGE_URI=pageUri;
	filenode.attributes.PAGE_URL=getOpenUrl(ext,pageUri);
	filenode.attributes.PAGE_THUMB=getThumbnailUrlFromEXT(ext,uri,pageIdx,pageUri,show_all_pages);	
	filenode.attributes.RM=RM;
	filenode.attributes.RAP=RAP;
	filenode.attributes.DM=DM;
	filenode.attributes.DD=DD;
	return filenode;
}

function onDocumentClick(doc){
	var panel;
	if(doc.getOwnerTree().id.indexOf("l_")==0){
		panel=l_pMetadata;
		origin="l";
	}else{
        panel=r_pMetadata;
		origin="r";
	}
	
	openMetaData(doc,doc.attributes.DBNAME,doc.attributes.TABLENAME,doc.attributes.CODE,panel,false)
}

function openMetaData(node,dbname , tablename , code, panel, forceLoad ){
    if(panel){	
		var origin=(panel.id.indexOf("l_")==0)?"l":"r";	
	
		if(dbname&&tablename&&code){
			tree = (origin=="r")?r_tree:l_tree;
			
			var prfuri="esprf:///"+PRF_DBNAME+"/"+tablename;
			var text = "<div id='"+dbname+"_"+tablename+"_"+code+"'></div>";
			var canUpdate;
			if(node.attributes && node.attributes.UPDATE){
				canUpdate = node.attributes.UPDATE;	
			}
			
			if(canUpdate == "yes" && hasRightPliUPDATE == "yes"){
				text='<img class="btn_style" src="icons/icon16/doc_write.gif" onClick="openDocumentEditor(\''+dbname+'\',\''+tablename+'\',\''+code+'\',\''+prfuri+'\',onSuccessEditMetaData_'+origin+')" title="'+t("Modify")+'"/>'
			}
			if(panel.title!=text||forceLoad){
				panel.setTitle( text);
				var url="GetRecords?UseFM=yes&DBName="+dbname+"&TableName="+tablename+"&Code="+code+"&Template=Records/frmRecord.htm&IsUKFieldAlpha=false&DisplayToolbar=false&BasketType=&ContextParams=R.ProfileURI%3D%3BR.ProfileContext%3DPRF;R.HIDE_TLB.ADDON=ShowPage?Template=apps/fld/templates/addons/record_hideTlb.htm";	
				openUrl(panel,url,forceLoad, "no");
			}
			
		}else{
			panel.setTitle( tr["Metadata"]);
			initViewDocPanel(panel,tr["ClickADocument"]);
		}
	}
}

//call this function if you want to refresh the r_panel = the view doc frame
//the parameter 'panel' must be the global variable r_panel
function initViewDocPanel(panel,info){
    if(panel != null && panel.body != null){
       panel.body.update('<div class="info-div"><font style="padding-left:20px">'+info+'!</font></div>');
    }
}

function onDocumentClickForDuplicate(doc){

        var panel=l_pDocs;
        doc.getOwnerTree().getSelectionModel().select(doc);
        updateMetaData(doc,doc.attributes.DBNAME,doc.attributes.TABLENAME,doc.attributes.CODE,panel,true);
}
function updateMetaData(node,dbname , tablename , code, panel, forceLoad ){
    var canUpdate;
    if(node.attributes && node.attributes.UPDATE){
        canUpdate = node.attributes.UPDATE; 
    }
    
    if(canUpdate == "yes" && hasRightPliUPDATE == "yes"){ 
        var url="ShowPage?UseFM=yes&Template=apps/fld/templates/separation/updateDup.htm&ViewCode=NOLIST&Mode=UPDATE&DBName="+dbname+"&TableName="+tablename+"&Code="+code; 
        openUrl(panel,url,forceLoad);
    }
}

function onSuccessEditMetaData_l(record){
	onSuccessEditMetaData(record,l_pMetadata);	
}
function onSuccessEditMetaData_r(record){
	onSuccessEditMetaData(record,r_pMetadata);
}
function onSuccessEditMetaData(record,originPanel){
	openMetaData(record,record.getDBName(),record.getDBTable(),record.getCleanKey(),originPanel,true)
}


function onFileDoubleClick(file){

	showDoc(file.attributes.PAGE_URL);
}
function onFileClick(file, e ){
	//update the metadata
	onDocumentClick(file.parentNode);
	//select the specific document in the chemin de fer	
	var dataView;
	if(file.getOwnerTree().id.indexOf("l_")==0){
		dataView=l_dataView;
	}else{
		dataView=r_dataView;
	}
	//get selected nodes of tree
	var s =file.getOwnerTree().getSelectionModel().getSelectedNodes();
	//case of a single selection only
	if(s.length == 1){
		//get selected documents thumbnails
		var selectedIndexes=dataView.getSelectedIndexes();
		var selectedIndexesLength=selectedIndexes.length;
		for(var i=0;i<selectedIndexesLength;i++){
			dataView.deselect(selectedIndexes[i]);
		}
	}
	if(e && e!=null){
		dataView.select(file.attributes.THUMB_ID, e, e.ctrlKey || e.shiftKey);
	}else{
		dataView.select(file.attributes.THUMB_ID);
	}
	if(!file.attributes.SHOW_ALL_PAGES){
		var btns={yes:t('yes'),no:t('no')};
		Ext.MessageBox.show({
           title:t('Open'),
           msg: t('ShowAllPages?'),
           buttons: btns,
           fn:function(btn){
           				if(btn=="yes"){
           					doc = file.parentNode;
           					loadItem(doc, doc.attributes.ELEMENTS, true, file);
							refreshThumbnails(tree);
							doc.expand();
           				}else{
           					openDoc(dataView,file);
           				}
           	  },
           animEl:'tree',
           icon: Ext.MessageBox.QUESTION
       });
	}else{
		openDoc(dataView,file)
	}
	
	
	
}

function openDoc(dataView,file){
	index=dataView.getSelectedIndexes()[0];
	if(index>=0){
		var n=dataView.getNode(index);
		n.getElementsByTagName("IMG")[0].scrollIntoView(true);		
	}
	if(!_ISMULTI){
		showDoc(file.attributes.PAGE_URL);
	}
}

function showDoc(url){	
	if(_ISMULTI){
		showDocInWindow(url,false)
	}else{
		
		openUrl(r_panel,url,false);	
	}
	
}
function showDocInWindow(url,maximize){	
	win=openNewWindow(tr["Viewer"],url,false,"icon_docview");
	if(maximize){
		win.maximize();
	}	
}



/*
 * tree - The TreePanel
 * target - The node being targeted for the drop
 * data - The drag data from the drag source
 * point - The point of the drop - append, above or below
 * source - The drag source
 * rawEvent - Raw mouse event
 * dropNode - Drop node(s) provided by the source OR you can supply node(s) to be inserted by setting them on this object.
 * cancel - Set this to true to cancel the drop.
 */
function onDragDrop(e){
	try{
		if(!e.duplicate){
			e.duplicate=false;
		}
		var lgth = 1;
		if(e.dropNode.length){
			lgth = e.dropNode.length;
		}
		for(var i=0;i<lgth;i++){
			var n;
			if(e.dropNode[i]){
				n = e.dropNode[i];
			}else{
				n = e.dropNode;
			}
			var sameTree=(e.tree.id==n.getOwnerTree().id)
			var nodeType=n.attributes.TYPE;
			var destType=e.target.attributes.TYPE;
			switch(nodeType){
				case TYPE_DOC: 
					if((destType==TYPE_PLI && !sameTree)||(destType==TYPE_DOC && e.point!="append")){
						onDragDropDocument(e, n);
					}else{
						e.cancel=true;
					}
					break;
				
				case TYPE_FILE:
					if((destType==TYPE_DOC && e.point=="append")||(destType==TYPE_FILE && e.point!="append")){
						onDragDropFile(e, n);
					}else{
						e.cancel=true;
					}
					break;
				
			default:e.cancel=true;break;
		}
		
		}
	}catch(ex){
		e.cancel=true;
		showError(ex);							
	}	
}

function onDragDropFile(e, nodeDropped){	
	var destType=e.target.attributes.TYPE;
	var docUri="";
	var secondFileUri="";
	var srcDocUri="";
	var idx;
	var multi = false;
	var page=nodeDropped.attributes.PAGE_IDX;
	var multi = !nodeDropped.attributes.SHOW_ALL_PAGES; 
	_FIRST_ITEM=nodeDropped.parentNode;
	srcDocUri = _FIRST_ITEM.attributes.URI;
	if(destType==TYPE_DOC){
		docUri=e.target.attributes.URI;
		_SECOND_ITEM=e.target;
		idx=-1;
	}else{
		docUri=e.target.parentNode.attributes.URI;	
		_SECOND_ITEM=e.target.parentNode;
		targetPage=e.target.attributes.PAGE_IDX;
		if(targetPage>=0){
			secondFileUri=e.target.attributes.URI;
			if(e.point=="above"){
				idx=targetPage;
			} else if(e.point=="below"){
				idx=targetPage+1
			}
		
			
		}else{
            idx=e.target.parentNode.indexOf(e.target );
		}
		
	}
	var fileUri=nodeDropped.attributes.URI;
	var url="FLDUtilities?srvAction=moveFile&docUri="+docUri+"&srcDocUri="+srcDocUri+"&fileUri="+fileUri+"&secondFileUri="+secondFileUri+"&Page="+page+"&idx="+idx+"&duplicate="+e.duplicate+"&Multi="+multi;
	var strxml=sendRequest(url)
	var xmlDoc = XmlDocument.create();	
	xmlDoc.loadXML(strxml);
	var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
	var error=eltResult.getAttribute("error");		
    if(error){		    	
    	throw error;
    }else{
    	setTimeout("reloadLastItems()",1);    
    }
}
/*
 * tree - The TreePanel
 * target - The node being targeted for the drop
 * data - The drag data from the drag source
 * point - The point of the drop - append, above or below
 * source - The drag source
 * rawEvent - Raw mouse event
 * dropNode - Drop node(s) provided by the source OR you can supply node(s) to be inserted by setting them on this object.
 * cancel - Set this to true to cancel the drop.
 */
function onDragDropDocument(e, nodeDropped){

		var fromPli=nodeDropped.getOwnerTree().root.attributes.CODE;
		var toPli=e.tree.root.attributes.CODE;			
		if(!toPli){
			toPli=-1;//to create a new one;
		}
		var docuri=nodeDropped.attributes.URI;
		var targetUri="";
		if(e.point=="above"||e.point=="below"){
			targetUri=e.target.attributes.URI;
		}
		var url="FLDUtilities?srvAction=moveDocument&from="+fromPli+"&to="+toPli+"&docURI="+docuri+"&duplicate="+e.duplicate+"&targetUri="+targetUri+"&point="+e.point;
		var strxml=sendRequest(url)
		var xmlDoc = XmlDocument.create();	
		xmlDoc.loadXML(strxml);
		var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
		var error=eltResult.getAttribute("error");		
	    if(error){		    	
	    	throw error;
	    }
	    var origin="";
	    var fromStore;
	    var fromDataView;
	    var handler;
	    if(e.tree.id.indexOf("l_")==0){
	    	origin="l";		    	
	    	fromDataView=r_dataView;
	    	handler=onSuccessEditMetaData_l;
	    }else{
	    	origin="r";		    	
	    	fromDataView=l_dataView;
	    	handler=onSuccessEditMetaData_r;
	    }
	    if(toPli==-1){
	    	e.tree.root.attributes.DBNAME=eltResult.getAttribute("fldDBName");
			e.tree.root.attributes.TABLENAME=eltResult.getAttribute("fldTableName");
			e.tree.root.attributes.CODE=eltResult.getAttribute("id");	
			e.tree.root.setText(t("Pli")+"["+e.tree.root.attributes.CODE+"]")    
			onDocumentClick(e.tree.root);
			if(Ext.getCmp(origin+"_btn_delete")){
				Ext.getCmp(origin+"_btn_delete").enable();
			}	
			if(Ext.getCmp(origin+"_btn_dup")){
                Ext.getCmp(origin+"_btn_dup").enable();
            }   
			openDocumentEditor(e.tree.root.attributes.DBNAME,e.tree.root.attributes.TABLENAME,e.tree.root.attributes.CODE,"",handler);	    	
	    }		  	
}


/*
 *tree - The TreePanel
 *target - The node being targeted for the drop
 *data - The drag data from the drag source
 *point - The point of the drop - append, above or below
 *source - The drag source
 *rawEvent - Raw mouse event
 *dropNode - Dropped node(s).     
 */
function afterNodeDrop(e){
	var btns={yes:t('yes'),no:t('no'),cancel:t('Cancel')};
	if(e.source.tree.root.childNodes.length==0){
	       Ext.MessageBox.show({
           title:'Empty Pli',
           msg: t('PliEmpty.DeleteIt?'),
           buttons: btns,
           fn:function(btn){if(btn=="yes"){deletePli(e.source.tree)}},
           animEl: e.source.tree.id,
           icon: Ext.MessageBox.QUESTION
       });
	
	}
	 refreshThumbnails(l_tree);
	 if(r_tree){
	 	refreshThumbnails(r_tree);
	 }
	 
}

function deletePliAsk(tree){
	var btns={yes:t('yes'),no:t('no'),cancel:t('Cancel')};
	Ext.MessageBox.show({
           title:t('Delete'),
           msg: t('AreYouSureYouWantToDeleteIt?'),
           buttons: btns,
           fn:function(btn){if(btn=="yes"){deletePli(tree)}},
           animEl:tree.id,
           icon: Ext.MessageBox.QUESTION
       });
}

function deletePli(tree){
	
	try{	
		var url="FLDUtilities?srvAction=deleteOneFolder&fldKey="+tree.root.attributes.CODE;
		var strxml=sendRequest(url)
		var xmlDoc = XmlDocument.create();	
		xmlDoc.loadXML(strxml);
		var eltResult=xmlDoc.getElementsByTagName('RESULT')[0];
		var error=eltResult.getAttribute("error");		
	    if(error){		    	
	    	throw error;
	    }
	    tree.root.attributes.CODE="";
	    tree.root.attributes.ISCFS="";
	    tree.root.ui.setIconCls("icon_pli");	    
	    onDocumentClick(tree.root);
	    cleanThumbnails(tree),
	    origin="";
		if(tree.id.indexOf("l_")==0){			
			origin="l";
		}else{
			origin="r";
			
		}
		if(Ext.getCmp(origin+"_btn_delete")){
			Ext.getCmp(origin+"_btn_delete").disable();
		}		
		if(Ext.getCmp(origin+"_btn_dup")){
            Ext.getCmp(origin+"_btn_dup").disable();
        }   
		tree.root.setText(t("Pli"))	
		 	 //clean the tree
	    while(tree.root.firstChild) {
			  tree.root.removeChild(tree.root.firstChild);
			}
		//refreshThumbnails(tree);	
	}catch(ex){
		
		showError(ex);							
	}	
}

function t(key){
	if(tr[key]){
		return tr[key];
	}else{
		return "tr."+key;
	}
}

function addNewDocument(node,location){
	if(location&&location=="above"){
		if(node.previousSibling){
			node=node.previousSibling;
		}else{
			node=node.parentNode;
		}		
	}
	var tree=node.getOwnerTree();
	var origin=(tree.id.indexOf("l_")==0)?"l":"r";
	tree.getSelectionModel().select(node);
	addEmptyDoc(node.id, origin)
}