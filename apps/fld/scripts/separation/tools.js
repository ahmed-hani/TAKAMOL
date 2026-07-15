var __LOADING_WIN;
var __LASTWIN;

var __LOADIND_IMG="apps/everlinked/css/images/default/shared/blue-loading.gif"
function showLoading(){
	if(!__LOADING_WIN){
	 	__LOADING_WIN=new Ext.LoadMask(document.body, {msg:t('Working')});
	}
	 __LOADING_WIN.show(); 	

}

function hideLoading(){
	if(__LOADING_WIN){
		__LOADING_WIN.hide();
	}
}

function showError(e){
	message="";
	if(e.message){
		message=e.message;
	}else{
		message=e;
	}	
	Ext.MessageBox.show({
           title: 'Error',
           msg: message,
           buttons: Ext.MessageBox.OK,
           animEl: 'tree',         
           icon: Ext.MessageBox.ERROR
       });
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
function openUrl(panel,url,force,doScroll){
	if(panel.URL!=url||force){
		if(doScroll){
		  doScroll = "no";
		}else{
		  doScroll = "auto";
		}
		checkAddSecurityToken();
		url = window.__ESSecurity.addSecurityToken(url);	
		panel.body.update("<iframe id='frm_meta' src='"+url+"' scrolling='"+doScroll+"'  width='100%' height='100%'  frameborder=0 />");
		var mask=new Ext.LoadMask(panel.body, {msg:t('Working')});
		mask.show();
		var task = new Ext.util.DelayedTask(function(){mask.hide();});      
        task.delay(500);	
	}
}
function checkSession() {
	var xmlHttp = XmlHttp.create();
	xmlHttp.open('POST', 'ShowPage?Template=apps/ihm/templates/checkConnexion.txt&UseFM=yes' , false);
	xmlHttp.setRequestHeader('charset', 'UTF-8');
	xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
	xmlHttp.send('');
	var userConnected = xmlHttp.responseText;
	if(userConnected.indexOf("##usercode##") == -1){
		/* License blocks user */
		throw t("LicenseErrorDisconnexion"); 
	}else if(userConnected.indexOf("guest") == -1){
		/* User is connected, action is done */
	} else {
		throw t("DisconnectedAlertMessage"); 
	}
}
function sendRequest(sURL,bAsync,callback,origin) 
{
	
		checkSession();	
		showLoading()
		var rtVal;
		if (bAsync == null) 
						bAsync = false;
		var xmlHttp = XmlHttp.create();
		xmlHttp.open("GET", sURL, bAsync);
		if(bAsync){
		
			xmlHttp.onreadystatechange = function () {
				if (xmlHttp.readyState == 4){
					if(callback){												
						try{
							rtVal = xmlHttp.responseText;
							callback(rtVal,origin)
						}catch(e){
							showError(e);				
						}
						hideLoading();		
					}				
				}
									
			}
		}
		var LikeNetScape = /Netscape/i;
		xmlHttp.setRequestHeader("Cache-Control", "no-cache");
		xmlHttp.setRequestHeader("Pragma", "no-cache");
		if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
		{
			xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
			xmlHttp.setRequestHeader('charset','UTF8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send(null);
		}  
		else
		{
			xmlHttp.setRequestHeader("If-Modified-Since", "Sat, 1 Jan 2000 00:00:00 GMT");
			xmlHttp.setRequestHeader('charset', 'UTF-8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send();
		}                              
		if (!bAsync){
			rtVal = xmlHttp.responseText;		
			hideLoading()
			return rtVal;
		}
			
	
	
}

function openDocumentDuplicate(code,itemsuris, origin, width,height){
   
    try{
        checkSession();
        if(!width){
            width=1200;
        }
        if(!height){
            height=550
        }   
        var frmid=Ext.id();
        var url="ShowPage?UseFM=yes&srvAction=viewfld&bIncludeDocs=true&fldKey="+code+"&Template=apps/fld/templates/separation/duplicateEditor.htm&ItemsURIS="+itemsuris+"&origin="+origin;
        checkAddSecurityToken();
        url = window.__ESSecurity.addSecurityToken(url);
        
        __LASTWIN = new Ext.Window({            
                title: t("Duplicate"),
                closable:true,
                collapsible : false,
                resizable:true,
                bodyCfg: { cls: 'x-panel-body'},
                maximizable  :false,
                iconCls:"icon_merge",
                width:width,
                height:height,
                border:1,
                plain:true,  
                modal :true,         
                html: "<iframe name='"+frmid+"' src='"+url+"' overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
              
            });      
        
        __LASTWIN.show();
        
        }catch(e){
            showError(e);
        }
        return __LASTWIN;
}

function openDocumentEditor(dbname,tableName,code,profileURI,onSucessSave,width,height,fileNode){
	var oldDBName="";
	var oldTBName="";
	var oldID="";
	if(fileNode){
		if(fileNode.attributes.TYPE==TYPE_FILE){
			fileNode= fileNode.parentNode;
		}
		var oldDBName = fileNode.attributes.DBNAME;
		var oldTBName = fileNode.attributes.TABLENAME;
		var oldID = fileNode.attributes.CODE;
	}
	try{
		checkSession();
		if(!width){
			width=500;
		}
		if(!height){
			height=400
		}	
		var frmid=Ext.id();
		var url="";		
		if(code!=null&&code>=0){
		
			url="ShowPage?UseFM=yes&Template=apps/fld/templates/Records/frmUpdate.htm&DBName="+dbname+"&TableName="+tableName+"&Code="+code+"&IsUKFieldAlpha=false&DisplayToolbar=false&Mode=update&ContextParams=R.VerifProfileURI=yes;R.ProfileURI="+profileURI+";R.HIDE_TLB.ADDON=ShowPage?Template=apps/fld/templates/addons/update_hideTlb.htm";
		}else{
			url="FLDUtilities?srvAction=setDefaultDBAndTable&Template=apps/fld/templates/Records/frmInsertSep.htm&DBName="+dbname+"&TableName="+tableName+"&newDBName="+dbname+"&newTableName="+tableName+"&splitFolderContext="+_splitFolderContext+"&oldDBName="+oldDBName+"&oldTableName="+oldTBName+"&oldID="+oldID+"&ContextParams=R.VerifProfileURI=yes;R.ProfileURI="+profileURI;
		}
		checkAddSecurityToken();
		url = window.__ESSecurity.addSecurityToken(url);
		
		__LASTWIN = new Ext.Window({	   		
		        title: t("Editor"),
		        closable:true,
		        collapsible : false,
		        resizable:true,
		        tbar:[
						{ 
						id:"btn_save_meta",
						text:t("Save"),
						iconCls:'icon_save',					        
				        tooltip: {text:t("Save"), autoHide:true},
				      	handler:function(){saveRecord(dbname,tableName,code,onSucessSave,frmid);}	           
						}
							
				],	    	
		        bodyCfg: { cls: 'x-panel-body'},
		        maximizable  :false,
		        iconCls:"icon_metadata",
		        width:width,
		        height:height,
		        border:1,
		        plain:true,  
		        modal :true,         
				html: "<iframe name='"+frmid+"' src='"+url+"' overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
		      
		    });      
		__LASTWIN.setPosition(100,100);
		__LASTWIN.show();
		
		}catch(e){
			showError(e);
		}
		return __LASTWIN;

}
function saveRecord(dbname,tableName,code,onSucessSave,frmName){
	var doc=window.frames[frmName];
	try {
		doc.RECORD.update(onSucessSave, doc.viewError);
	
		__LASTWIN.close();
	}
	catch(e){
		showError(e);
	}
}

 function openNewWindow(title,url,reload,icon,width,height,resizable,onDialogOkButtonPress,dialogArgs){
	 var x=100;
	 var y=100;
	 var frmid=Ext.id();
	 var tb ='';
	 if(onDialogOkButtonPress){
	 	tb = new Ext.Toolbar({
				    items : [
				    		new Ext.Button({
								id      :'id_ok',
						        text    : t("Ok"),
						        iconCls :'icon_save',
						        handler : function(){onDialogOkButtonPress(frmid,dialogArgs)}
							})
				    ]
			});
	 }
	 if(__LASTWIN&&__LASTWIN.isVisible()){	
	 	x=__LASTWIN.getPosition()[0]+20
		y=__LASTWIN.getPosition()[1]+20;	
	 }
	if(!width){
		width=500;
	}
	if(!height){
		height=400
	}	
	if(!resizable&&resizable!=false){
		resizable=true
	}
	checkAddSecurityToken();
    url = window.__ESSecurity.addSecurityToken(url);
    
	__LASTWIN = new Ext.Window({	   		
	        title: title,
	        closable:true,
	        collapsible : resizable,
	        resizable:resizable,
	        bodyCfg: { cls: 'x-panel-body'},
	        maximizable  :resizable,
	        iconCls:icon,
	        width:width,
	        tbar: tb, 
	        height:height,
	        border:1,
	        plain:true,  
	        modal :true,         
			html: "<iframe id='"+frmid+"'  name='"+frmid+"' src='"+url+"'overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
	      
	    }); 
	     
	if(reload){
	 __LASTWIN.on("close",function(){document.location.reload()})
	}
	if(x!=0){
		__LASTWIN.setPosition(x,y);
	}
	__LASTWIN.show();
	
	return __LASTWIN;
}

function getOrigin(id){
	return id.indexOf("l_")==0?"l":"r";
}
function getOriginFromElement(node){	
	 if(node.id&&(node.id.indexOf("l_")==0||node.id.indexOf("r_")==0)){
	 	return getOrigin(node.id);
	 }else{
		 if(node.parentNode){
		 	return getOriginFromElement(node.parentNode);
		 }else{
		 	return null;
		 }	 	
	 }
	 
}

function getOpenUrl(extension,uri){
	
    //defaultMode
    var url = 'ShowPage?UseFM=yes&Template=ais/frmAis.htm&Location=' + uri+ '&Scale_=FULLWIDTH';
    var page = "1";
    switch (extension) {
    case "SVG" :
        url += '&Format=application/pdf';
    case "SVG" :
    case "PDF" :
    case "TIF" :
    case "TIFF" :
      
        break;
    }
 



    

    switch (extension) {
    case "ODS" :
    case "SXC" :
    case "ODT" :
    case "SXW" :
    case "ODP" :
    case "SXI" :
    case "ODG" :
    case "SXD" :
    case "DOC" :
    case "XLS" :
    case "PPT" :
    case "PPS" :
        url = "AisManager?Action=ViewDoc&Location="+uri;
        break;
    case "DWG" :
        url = "Doc?UseFM=yes&Template=apps/ais/templates/autoVueApplet.htm&Action=OpenInAutoVue&DocURI="+ uri;
        break;
    }
    checkAddSecurityToken();
    url = window.__ESSecurity.addSecurityToken(url);
    return url;

}
function getThumbnailUrlFromEXT(ext,uri,pageIdx,pageUri,show_all_pages){
    var url="";
    var ext = ext.toUpperCase();
    if(ext=="JPG"||ext=="GIF"||ext=="BMP"||ext=="TIF"||ext=="JPEG"||ext=="TIFF"||ext=="PNG"){
        url="AisManager?Action=ViewDoc&Format=image/jpeg&MaxSize=100&Location="+pageUri+"&onErrorFile=icons/icon64/JPG.gif"
    }else if( ext == "DOC")
        url="icons/icon64/DOC.gif";
    else if( ext == "DOCX")
        url="icons/icon64/DOC.gif";
    else if( ext == "XLS"||ext == "XLSX")
        url="icons/icon64/XLS.gif";
    else if( ext == "PDF") {
        <if "${sd.FLDPDFThumbnail}" == "no">
        url="icons/icon128/docType_PDF.png";
        <else>
        if(show_all_pages) {
            url="AisManager?Action=ViewThumbnail&Location=" + uri + "&Page="+parseInt(pageIdx)+"&Icon=icons/icon128/docType_PDF.png";
            //url="AisManager?Action=ViewDoc&Format=image/jpeg&MaxSize=100&Location="+pageUri+"&PDFThumbnail=yes&onErrorFile=icons/icon128/docType_PDF.png"
        } else {
            url="AisManager?Action=ViewThumbnail&Location=" + uri +"&Icon=icons/icon128/docType_PDF.png";
        }
        </if>
    }
    else if( ext == "PPT")
        url="icons/icon64/PPT.gif";
    else if( ext == "PPTX")
        url="icons/icon64/PPT.gif";
    else if( ext == "TXT")
        url="icons/icon64/TXT.gif";
    else if( ext == "ODT")
        url="icons/icon64/ODT.gif";
    else if( ext == "MSG")
        url="icons/icon64/MSG.gif";
    else if( ext == "MPP")
        url="icons/icon64/MPP.gif";
    else if( ext == "ZIP")
        url="icons/icon64/ZIP.gif";
    else if( ext == "MOV")
        url="icons/icon64/MOV.gif";
    else if( ext == "WMA")
        url="icons/icon64/WMA.gif";
    else if( ext == "AVI")
        url="icons/icon64/AVI.gif";
    else if( ext == "FLV")
        url="icons/icon64/FLV.gif";
    else if( ext == "SWF")
        url="icons/icon64/SWF.gif";
    else if( ext == "EML")
        url="icons/icon64/EML.gif";
    else
        url="icons/icon64/JPG.gif";
    if (url.indexOf('?') > 0) {
        url += "&CSRFId=${se.CSRFId}";
    }
    else {
        url += "?CSRFId=${se.CSRFId}";
    }
return url;
}

function openUpload(node,handler){
	dbname=node.attributes.DBNAME;
	tablename=node.attributes.TABLENAME;
	code=node.attributes.CODE;
	var url = 'ShowPage?UseFM=yes&Template=Records/upload.htm&displayButtons=none&DBName=' + dbname + '&TableName='+tablename ;
 	url += '&DBTable='+ tablename + '&UniqueKeyValue=' + code;
	url += '&ContextParams=' + escape("R.UPLOAD.ShuntURI=esdb:///"+dbname+"/"+tablename+"/");
	var width=400;
	var height=500
	var frmid=Ext.id();
	checkAddSecurityToken();
	url = window.__ESSecurity.addSecurityToken(url);
	
	
	__LASTWIN = new Ext.Window({	   		
	        title: t("Upload"),
	        closable:true,
	        collapsible : false,
	        resizable:true,
	        tbar:[
					{ 
					id:"btn_save_meta",
					text:t("Save"),
					iconCls:'icon_save',					        
			        tooltip: {text:t("Save"), autoHide:true},
			      	handler:function(){
			      	      if(_DUPLICATE){
			      	          doUploadOnDuplicate(frmid, node);
			      	      }else{
			      	          doUpload(dbname,tablename,code,handler,frmid,node);
			      	      }
			      	      
			      	  }	           
					}
						
			],	    	
	        bodyCfg: { cls: 'x-panel-body'},
	        maximizable  :false,
	        iconCls:"icon_metadata",
	        width:width,
	        height:height,
	        border:1,
	        plain:true,  
	        modal :true,         
			html: "<iframe name='"+frmid+"' src='"+url+"'overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'   frameborder=0 />"
	      
	    });      
	__LASTWIN.setPosition(100,50);
	__LASTWIN.show();
	
	return __LASTWIN;
}
function openScan(node,handler){
	dbname=node.attributes.DBNAME;
	tablename=node.attributes.TABLENAME;
	code=node.attributes.CODE;
	var url='GetRecords?Template=apps/fld/templates/separation/scan/scan.htm&ViewAllowEdit=False&DBName=' + dbname + '&TableName='+tablename+'&DBTable='+tablename+'&UniqueKeyValue='+code+'&script';
	checkAddSecurityToken();
	url = window.__ESSecurity.addSecurityToken(url);
	var width=600;
	var height=400
	var frmid=Ext.id();	
	__LASTWIN = new Ext.Window({	   		
	        title: t("Scan"),
	        closable:true,
	        collapsible : false,
	        resizable:true,	         	
	        bodyCfg: { cls: 'x-panel-body'},
	        maximizable  :true,
	        iconCls:"icon_metadata",
	        width:width,
	        height:height,
	        border:1,
	        listeners:{
	        	close:function(){if(handler){
	        			handler(node);
	        			}
	        		}
	        },
	        plain:true,  
	        modal :true,         
			html: "<iframe name='"+frmid+"' src='"+url+"'overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'   frameborder=0 />"
	      
	    });      
	__LASTWIN.setPosition(100,100);
	__LASTWIN.show();
	
	return __LASTWIN;
}
function closeScan(){
	__LASTWIN.close();
}
function doUpload(dbname,tableName,code,handler,frmName,node){
	var doc=window.frames[frmName];
	try {
	
		doc.attachAndReDirect("Attach", "ShowPage?UseFM=yes&Template=Records/done.htm", "_self");	
	
		var task = new Ext.util.DelayedTask(function(){
				if(handler){
					__LASTWIN.close();
					handler(node);
				}});      
        task.delay(2000);	
		
		
	
		
	}
	catch(e){
		showError(e);
	}
}

function doUploadOnDuplicate(frmName, node){
    var doc=window.frames[frmName];
    try {
  
        fileName = doc.getfileName();
    
         filenode = new Tree.TreeNode({
                    text:fileName , 
                    allowDrag:false, 
                    allowDrop:false,                                    
                    iconCls :'icon_mode',
                    id:Ext.id()
                });

	   
	    filenode.on("click", onFileClick);
	    filenode.on("dblclick", onFileDoubleClick);
	   
	    filenode.attributes.SHOW_ALL_PAGES=false;
	    
	    filenode.attributes.TYPE=TYPE_FILE;
	    filenode.attributes.URI="";               
        node.appendChild(filenode) ;
        filenode.select();
         
    
        attachAndReDirect("UploadDuplicateDoc", "_self", doc);   
    
        var task = new Ext.util.DelayedTask(function(){
            __LASTWIN.close();
                   
        });      
        task.delay(1000);   
    }
    catch(e){
        showError(e);
    }
}

function attachAndReDirect(action, target, doc) {
	  var catIds = doc.SaveCat();
	  var formSend = doc.document.forms.posteur;
	  try {
	  var fileName = doc.getfileName();
	  formSend.action = "FLDUtilities?srvAction="+action;
	  
	  formSend.target = target;
	  
	  formSend.Category.value = catIds;
	  
	  formSend.submit();
	  }
	  catch (e) {
	    alert(e);
	  }
}


var __WDCommand;
function LaunchExe(dataview,rec, application) {
     //remove thumbnail and tree file
	var tree,origin;
	if(dataview.id.indexOf("l_")==0){
		tree=l_tree;
		origin="l";
	}else{
		tree=r_tree;
		origin="r";
	}	
	
	//remove the file from the tree
	var fileid=rec.get("fileid");
	node = tree.getNodeById(fileid);
	var doc=node.parentNode;
	
     __WDCommand=application + " " + getWDUrl(doc,rec);
      
      var iframe = document.getElementById("iframeWebDav");
      if (!iframe.getAttribute("csLoaded")) {
        iframe.src = "ShowPage?Template=Records/webdav.htm";
        iframe.setAttribute("csLoaded", "true");
      }
      else {
        iframe.contentWindow.executeCommand();
      }
    }

	function getCookie(c_name)
    {
    if (document.cookie.length>0) {
      c_start=document.cookie.indexOf(c_name + "=")
      if (c_start!=-1){
        c_start=c_start + c_name.length+1
        c_end=document.cookie.indexOf(";",c_start)
        if (c_end==-1) c_end=document.cookie.length
        return unescape(document.cookie.substring(c_start,c_end))
        }
      }
    return ""
    }
    function getWDUrl(doc,rec){
      var  jSessionID=getCookie("JSESSIONID");
      var  windowLocation=window.location;
      var  baseUrl=window.location.protocol;
      baseUrl+='//'+window.location.host;
      var pathName=window.location.pathname;
      baseUrl+='/'+pathName.split('/')[1];
      var url="\""+baseUrl+"/wd/doc/"+doc.attributes.DBNAME+"/"+doc.attributes.TABLENAME;
      url+="/"+doc.attributes.CODE+"/"+rec.get("name") + ";jsessionid="+jSessionID+"\"";
      
      return url;
     }
    function getWDCommand() {
     return __WDCommand;
    } 
    
  

   
