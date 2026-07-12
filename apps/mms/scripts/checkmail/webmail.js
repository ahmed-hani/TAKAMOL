var viewport,panel,mask,mailboxTree;
var Tree = Ext.tree; 
Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-3.4.0/resources/images/default/s.gif";
Ext.onReady(function(){
	Ext.QuickTips.init();
	
	panel = new Ext.Panel({ 
				id:'center_panel',
                region:'center',               
                html: "<iframe id='frm_panel' name='frm_panel' src='ShowPage?UseFM=yes&Template=apps/mms/templates/checkmail/listmails.htm&fullMail="+fullMail+"&load=false' scrolling=auto width='100%' height='100%'  frameborder=0 >"      
	});
	var asyncRoot = new Tree.AsyncTreeNode({ //create the root of the tree
		                            text: tr_mailBox, 
		                            draggable: false, 
		                            id: "root_mailbox",
									expanded:true,
									iconCls:"icon_mailbox",
									loader: new Tree.TreeLoader({
												dataUrl:'MMSAPI?Action=getfolderchildren&cfgCode='+cfgCode, //load children of a folder
												listeners: {
													beforeload: onBeforeLoadTree,
													load:onLoadTree,
													loadexception: onLoadExceptionTree
												}												
											}) 
	});
	 
	mailboxTree = new Tree.TreePanel({				
									id:'mailboxTree',
									title:tr_Mail,
									iconCls:'icon_mail',
									mask:true,			
									autoScroll:true,
									tools:[
											{
												id: 'refresh',
												text: 'Refresh', 
												handler: refreshTree
											}						
									],
									animate:true,
									enableDD:true,												
									root: asyncRoot,
									listeners: {
												click: onMailNodeClick,
												append: openSourceFolder												
									}									
	});
	
	var archiveTree = new Tree.TreePanel({
			                        id:'archiveTree',
			                    	title:tr_Archive,
									iconCls:'icon_archive',							
									animate:true,
									enableDD:false,
									rootVisible:false,
									loader: new Ext.tree.TreeLoader(), // Note: no dataurl, register a TreeLoader to make use of createNode()
									lines: true,
									root: new Ext.tree.AsyncTreeNode({
										draggable:true,
										id:'prfRoot',
										children: prfArray
									}),
									listeners: {
												click: onPrfNodeClick									
									}
	});
	
	var confTree = new Tree.TreePanel( {
			                    	id:'confTree',
			                        title:tr_OtherConfigurations,
									iconCls:'icon_conf',
									animate:true,
									enableDD:false,
									border: false,
									rootVisible:false, 
									loader: new Ext.tree.TreeLoader(), // Note: no dataurl, register a TreeLoader to make use of createNode()
									lines: true,
									root: new Ext.tree.AsyncTreeNode({
										draggable:true,
										id:'confRoot',
										children: confArray
									}),
									listeners: {
												click: onOtherConfNodeClick									
									}
	}); 
			
    viewport = new Ext.Viewport({ //viewport contains the tree and the panel
				layout:'border',
				items:[	
						{
		                    region:'west',
		                    id:'westr-panel',
		                    title:tr_EversuiteWebmail,
		                    split:true,
		                    width:250,
		        			minSize: 250,
		       				maxSize: 400,
		                    collapsible: true,
		                    margins:'0 0 0 2',
		                    layout:'accordion',
		                    activeOnTop:true,
		                    layoutConfig:{
		                        animate:false
		                    },
		                    items: [
		                    	 mailboxTree,								 
			                     archiveTree,
			                     confTree
		                    ]
	               		 }
					 ,
					 panel						 			
				]
    });
    
});

function refreshTree(){
	mailboxTree.root.reload();
}
function openSourceFolder(tree, parentNode, node){
	if(node.attributes.text == sourcefolder){
	 	node.select.defer(100, node);
	 	window.frames.frm_panel.fullMail = fullMail;
	 	window.frames.frm_panel.changeStoreBaseParams(node.attributes.mail_SelectedConfiguration, node.attributes.MMSSrcFolderName);
	 	loadGrid(true,true);
	 }
 }
 

function onMailNodeClick(n){ //when a node in the tree is clicked, it check its type and open the folder related to the node
	window.frames.frm_panel.fullMail = fullMail;
 	window.frames.frm_panel.changeStoreBaseParams(n.attributes.mail_SelectedConfiguration, n.attributes.MMSSrcFolderName);
	if(window.frames.frm_panel.location.href.indexOf("frmSearchAndRecords")!=-1){
		 openListMails(fullMail,actionUrl);
	}else{
		loadGrid(true,true);
	}	
}

function onOtherConfNodeClick(n){
   var nodeCfgcode = n.attributes.value;
   var cfgusercode = n.attributes.usercode;
   var sfullmail = cfgusercode + "@" + n.attributes.domain;
   var actionUrl = "MMSAPI?Action=chk_getlistmails&chkaction=mailInfo&mailsaction=listmails&mail_SelectedConfiguration="+nodeCfgcode+"&MMSSrcFolderName=";
   var elCfg = document.getElementById(nodeCfgcode);
   var checked = true;
   if(elCfg && elCfg.value == "cnxNotChecked"){
   		checked = checkCfgCnx(nodeCfgcode,cfgusercode);
   }
   if(checked){  
	   window.frames.frm_panel.fullMail = sfullmail;
	   if(window.frames.frm_panel.location.href.indexOf("frmSearchAndRecords")!=-1){
			 openListMails(sfullmail,actionUrl);
	   }else{
		 
		   if( window.frames.frm_panel.changeStoreBaseParams){
			   window.frames.frm_panel.changeStoreBaseParams(nodeCfgcode, n.attributes.MMSSrcFolderName );
		   }
	   	   loadGrid(true,true);
	   		
	   }
   }
   
}

function checkCfgCnx(nodeCfgcode,cfgusercode){
	var chkUrl = "MMSAPI?Action=chk_getlistmails&chkaction=mailInfo&mailsaction=checkMailCnx&mail_SelectedConfiguration="+nodeCfgcode+"&MMSSrcFolderName=";
    var retemp =SendXmlHttp(chkUrl);  
    var xmlDoc = XmlDocument.create();
    var checked = false;
    try{ 
        xmlDoc.loadXML(retemp);
    	var error=xmlDoc.getElementsByTagName('fatal_error')[0];
    	if(error){
	    	var msg = '';
	    	var msgType = '';
	    	
	    	var errorValue = error.firstChild.nodeValue;
	    	if(errorValue.indexOf("AuthenticationFailedException")!=-1 || errorValue.indexOf("Logon failure")!=-1){
				msgType = "error";
			    msg = "<img src='images/error.png'/> "+tr_AuthenticationFailed;
			    if(msg!=''){
				var url = 'ShowPage?Template=apps/mms/templates/checkmail/mailUserConfigs.htm&usercode='+cfgusercode+'&conf='+nodeCfgcode;
				openConfWindow(tr_mailConfiguration,url,'430','180',true, msg, msgType, true);
			}	    		
			}else{
			    alert(errorValue);   		
			}		
    	}else{
    		 var elCfg = document.getElementById(nodeCfgcode);
   			 if(elCfg){
   			 	elCfg.value = "cnxChecked";
   			 }
   			 checked = true;
    	}
    	
    }catch(e){
      showError(e);
    }
    return checked;
}
function checkAddSecurityToken() {
    if (!window.__ESSecurity){
        window.__ESSecurity = {};
    }
    if (!window.__ESSecurity.addSecurityToken) {
        window.__ESSecurity.addSecurityToken = donothing;
    }
  }
  function donothing(url) {
     return url;
  }
function openListMails(vfullMail,actionUrl){
	var url = "ShowPage?UseFM=yes&Template=apps/mms/templates/checkmail/listmails.htm&fullMail="+vfullMail+"&load=true&url="+escape(actionUrl)
	checkAddSecurityToken();
	window.frames.frm_panel.src=window.__ESSecurity.addSecurityToken(url);
	window.frames.frm_panel.location.href=window.__ESSecurity.addSecurityToken(url);
}

function loadGrid(updateParams,load){
	if(window.frames.frm_panel.loadGrid)
		window.frames.frm_panel.loadGrid(updateParams,load);
}

function onPrfNodeClick(n){
	if(n.attributes.type!="root"){
		var prfuri = n.attributes.value;
		var prfTable = n.attributes.prfTBname;
		var url = "ShowPage?Template=Search/frmSearchAndRecords.htm&ContextParams=R.ProfileURI="+prfuri+";R.ProfileContext=MMS;R.SERVICENAME=MMS;R.LIST.MaxRows=100&DBName=dPortal&TableName="+prfTable+"&UseFM=yes";
		checkAddSecurityToken();
		window.frames.frm_panel.location.href=window.__ESSecurity.addSecurityToken(url);
	}
}

function onBeforeLoadTree(treeloader, node, callback) {
    // Show our loading mask
    mailboxTree.body.mask();    
    return true;
}

function onLoadTree(treeloader, node, response) {
    // Hide our loading mask
     mailboxTree.body.unmask();
    return true;
}
function onLoadExceptionTree(treeloader, node, response) {
    // Hide our loading mask
     mailboxTree.body.unmask();    
    return true;
}

