var _LastWin;
var bExit="false";
var _contacts;
var checkOnBlur = 0;
var attachments = new Array();
var errorSending = false;

function checkemail(emails){	
	var testresults
	if(emails!=""){
		var filter=/^([\w-]+(?:\.[\w-]+)*)@((?:[\w-]+\.)*\w[\w-]{0,66})\.([a-z]{2,6}(?:\.[a-z]{2})?)$/i
		var email = emails.split(';');
		for (var i = 0; i < email.length; i++) {
			if (filter.test(email[i]))
				testresults=true;
			else{
				testresults=false;
			}
			return (testresults);
		}
	}else{
		return true;
	}
	
}

function contains(array, value) {
	for (var i=0; i < array.length; i++)
	{
		if (array[i] == value)
			return true
	}
	return false;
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
function deleteMail(){
	if(confirm("${tr.AreYouSureYouWantToDeleteTheCurrentEmail}")){	
		var surl="MMSAPI?Action=delmail&uri="+uri;
		var retemp =SendXmlHttp(surl);  
        var xmlDoc = XmlDocument.create();
        try{		     
            xmlDoc.loadXML(retemp);
        	var error=xmlDoc.getElementsByTagName('ERROR')[0];
       	
        	if(error){      		
            	throw error.firstChild.nodeValue;     
          	}else{
          		checkAddSecurityToken();
          		if(window.parent.parent.loadGrid){
					window.parent.parent.loadGrid(false,true);
					window.parent.parent.frames["frm_viewpanel"].location = window.__ESSecurity.addSecurityToken("ShowPage?Template=blank.htm");					
				}else if(window.parent.opener){	
					window.parent.opener.loadGrid(false,true);
					window.parent.opener.frames["frm_viewpanel"].location = window.__ESSecurity.addSecurityToken("ShowPage?Template=blank.htm");					
					window.parent.close();
				}
            }
        }catch(e){
	       showError(e); 
	    } 
	}
}
	
	
function addEvent(obj, evType, fn)
{
  	if (obj.addEventListener){
    	obj.addEventListener(evType, fn, false);
		return true;
  	}else if (obj.attachEvent){
  		var r = obj.attachEvent("on"+evType, fn);
    	return r;
    }else{
  	  return false;
 	}
}

function deleteAttach(event){
	var objId;

	if (event == undefined) {
		event = window.event;
  	}
	
	if(event.srcElement) {
		objId = event.srcElement.id;
	} else {
		objId = event.target.id;
	}
	objId = objId.substring(objId.indexOf('_')+1);
	var obj = document.getElementById("td_"+objId);
	if(obj){
		var listTableFile = document.getElementById("attachmentList");
		listTableFile.getElementsByTagName('tr')[0].removeChild(obj)
		for(var i=0;i<attachments.length && attachments[i] != objId;i++);
		attachments.splice(i, 1)
	}	
}

function showImage(event){
	var imgId;
	
	if (event == undefined) {
		event = window.event;
	  }
	if(event.target){
		imgId = event.target.id;
	} else {
		imgId = event.srcElement.id;
	}
	
	imgId = imgId.substring(imgId.indexOf('_')+1);
	var image = document.getElementById("imgdelete_"+imgId)
	if(image){
		image.style.display="";
	}
}

function hideImage(event){
	if (event == undefined) {
		event = window.event;
	  }
	if(event.target){
		imgId = event.target.id;
	} else {
		imgId = event.srcElement.id;
	}
	imgId = imgId.substring(imgId.indexOf('_')+1);
	var image = document.getElementById("imgdelete_"+imgId)
	if(image){
		image.style.display="none";
	}
}
	
function AddFile(paths) {
	var listTableFile = document.getElementById("attachmentList");
	paths = paths.split(';')
	for(var i=0; i<paths.length; i++){
		var filePath = paths[i];
		if (filePath != ""){
			if (!contains(attachments, filePath))
				attachments.push(filePath)
			else {
				alert("${tr.YouHaveAlreadyChosenThisFilePleaseChooseAnotherOne}")
				return;
			}	
			
			var cell = document.createElement("TD")
			cell.id = "td_"+filePath;//.split("/").pop();
			cell.style.cursor="pointer";
			var imgcontent = document.createElement("IMG");
			
			imgcontent.src="icons/icon16/DocumentDelete__on.gif";
			imgcontent.style.display="none";
			imgcontent.id="imgdelete_"+filePath;//.split("/").pop();
			addEvent(imgcontent,"click",deleteAttach);
			
			addEvent(cell,"mouseover",showImage);
			addEvent(cell,"mouseout",hideImage);
			
			cell.index = cell.cellIndex 
			
			cell.appendChild(document.createTextNode(filePath.split("/").pop()+';'));
			cell.appendChild(imgcontent)
			listTableFile.getElementsByTagName('tr')[0].appendChild(cell)
		
		}
		else {
			alert("${tr.CannotAttachFile}");
		}
	}
}


	
function initCKEditor(base){
			
			CKEDITOR.config.toolbar_Mails =
			    [
			        ['Maximize'],
			        ['Cut','Copy','Paste'],
			        ['Bold','Italic'],
			        ['NumberedList','BulletedList'],
			        ['JustifyLeft','JustifyCenter','JustifyRight','JustifyBlock'],
			        ['Link','Unlink'],
			        ['Styles','Format','FontSize'],
			        ['TextColor']
			        
			    ];
			
			CKEDITOR.replace( 'textTmp', {
        			toolbar : 'Mails',
        			uiColor : '#CEDFF2',
        			height:'310px',
        			skin:'kama',
        			language : '${se.language}',
        			baseHref : base
   					 } );
			
		
}
function fOnMailViewLoad() {
	if(edit=="true"){
		var base="${sd.core-contexturl}";
	    initCKEditor(base);		
		if (sendingMode == "forward" || sendingMode == "reply" || sendingMode == "replyAll") {
			var sContent = SendXmlHttp("MMSAPI?Action=getMail&uri="+uri+"&part="+part+"&mode=TEXT&sendingMode="+sendingMode);
			document.getElementById("textTmp").value= temp + sContent;
		}
	}else{
		var ifrm = document.getElementById('ifm');
		var height = 0;
		if (ifrm.contentDocument && ifrm.contentDocument.body.offsetHeight) //ns6 syntax
		{
		 	height = ifrm.contentWindow.document.body.scrollHeight+150; //Extra height for FireFox
		}
		else {
		 	height = ifrm.contentWindow.document.body.scrollHeight;
		}		
		
		if(height<400){
			height = 400;
		}else if(height>4000){
			height =  height + 100;//Extra height for all browsers
		}
		
		ifrm.style.height = height + "px";		
	}

    if (ResultCode != "" && ResultCode != "0") {
      alert(ERROR);
    }
	
}

function fViewMailPart(iPart) {
   if (bFieldModif == "") {
	  document.getElementById("MailPart").value = iPart;
	  document.getElementById("FORM_MailPart").submit();
   }
}

function fDelMailPart(iPart) {
	var eRedirect = document.createElement("INPUT");
	var fForm = document.getElementById("FORM_MailPart");

	if (bFieldModif == "") {
	  eRedirect.type = "hidden";
	  eRedirect.name = "redirect";
	  eRedirect.value = sURL;
	  document.getElementById("MailAction").value = "removeFromMail";
	  document.getElementById("MailPart").value = iPart;
	  fForm.appendChild(eRedirect);
	  fForm.target = "_self";
	  fForm.submit();
	}
}

 function fEditAdress(sWich) {
    var eField = document.getElementById(sWich+"Tmp");
    if (eField != undefined) {
      bFieldModif = sWich;
      document.getElementById("addressTmp").value = eField.innerHTML.replace(/&lt;/g,"<").replace(/&gt;/g,">");
      document.getElementById("DIV_Address").style.display = "";
      document.getElementById("addressTmp").focus();
    }
  }

  function showHideCC(){
    var styleCC = document.getElementById("div_cc").style.display;
  	if(styleCC ==""){
  		document.getElementById("div_bcc").style.display = "none";
  		document.getElementById("div_cc").style.display = "none";
  	}else{
  		document.getElementById("div_bcc").style.display = "";
  		document.getElementById("div_cc").style.display = "";
  	}  	
  }
  
  function fSaveAddr() {
    
	var addr = document.getElementById("addressTmp").value;
	if(addr){
		addr=addr.replace(/,/g,';').replace(/^\s+|\s+$/g, '')
		var emaillist=addr.split(";");
		for(var i=0;i<emaillist.length;i++){
		    var fullEmail=emaillist[i];
			var email=fullEmail;
			if(fullEmail.indexOf('<')>=0){
			    email=fullEmail.substring(fullEmail.indexOf('<')+1);
				if(email.indexOf('>')){ email=email.substring(0,email.indexOf('>'));}
				}
		
			if(!checkemail(email)) {
				alert("${tr.InvalidEmailAddress}: "+emaillist[i].replace(/^\s+|\s+$/g, ''));		
			    document.getElementById("addressTmp").focus();			
			  return;
			}
		}
	}
	document.getElementById("DIV_Address").style.display = "none";
	document.getElementById(bFieldModif+"Tmp").innerHTML = addr.replace(/</g,"&lt;").replace(/\>/g,"&gt;");
	bFieldModif = "";
	
  }

function fGetMail(type){
	var mail="";
	if(document.getElementById(type).value){
		mail=document.getElementById(type).value;
	}else{
		mail=document.getElementById(type).innerHTML;
	}
	mail = mail.replace(/&lt;/g,"<").replace(/&gt;/g,">");
   	mail = mail.replace(/^\s+|\s+$/g, '') ;
   	
	var startMail = mail.indexOf("<");
	var endMail = mail.indexOf(">");
	if(startMail!=-1 && endMail!=-1 && startMail<endMail){ //check if mail is of the form <mail> and get the mail without <>
		mail = mail.substring(mail.indexOf("<")+1,mail.indexOf(">"));
	}	
   	return mail;
}
		
function fGetFieldsSendMail() {
	
   var from = fGetMail("fromTmp");
   var recipients=fGetMail("toTmp");
   var CCrecipients=fGetMail("ccTmp");
   var BCCrecipients=fGetMail("bccTmp");
   
   if(!checkemail(from) ||  !checkemail(recipients)  ||  !checkemail(CCrecipients) || !checkemail(BCCrecipients)){
	   	alert("${tr.PleaseCheckYourMailFormat}");
	   	return;
   }
   var subject=document.getElementById("subjectTmp").value;
      
   var Data =  CKEDITOR.instances.textTmp.getData();
//   Data = Data.replace(/\<br>/g, '').replace(/\&nbsp;/g, '').replace(/^\s+|\s+$/g, '')
//   Data = Data.replace(/\&/g,"%26").replace(/\"/g,"%22");
  
  if(from.length == 0) {
		alert("${tr.PleaseFillFrom}")
		return;
   
   } else if(recipients.length == 0) {
		alert("${tr.PleaseFillRecipients}")
		document.getElementById("toTmp").focus()
		return;
   
   } else if(subject.length == 0) {
		alert("${tr.PleaseFillTheSubject}")
		document.getElementById("subjectTmp").focus()
		return;
   
    } else if(Data == "") {
		alert("${tr.DataCannotBeEmpty}")
		return;
   }
   
    var applet = document.getElementById("AppletBrowseFiles");
	var newFilelist = applet.getAttachedFiles("new");
	var oldFilelist = applet.getAttachedFiles("old");
 
 	var sendForm = document.getElementById("FORM_updateMail");
	sendForm.target="mailApplet";
	sendForm.action = "ShowPage";
	sendForm.Action.value="sendnewmail";
	sendForm.from.value = from;
	sendForm.to.value = recipients;
	sendForm.cc.value = CCrecipients;
	sendForm.bcc.value = BCCrecipients;
	sendForm.subject.value = subject;
	sendForm.text.value = Data;
	sendForm.filelist.value=newFilelist;
	sendForm.oldFilelist.value=oldFilelist;
	sendForm.Template.value="apps/mms/templates/checkmail/uploadFiles.htm";

    sendForm.submit();	
	
}


 function showTR() {
 	document.getElementById('tr_wait').style.display="";
 } 

function getAttachments() {
  var retval = '';
  for (var i=0; i < attachments.length; i++)
	{
	   if(i>0){
		retval +=";";
	   }
		retval += attachments[i];
	}
 
   return retval;
}   
	  
 function UseMail(sendMode) {
  	url="ShowPage?Type=View&Template=apps/mms/templates/checkmail/frmMail.htm&sTemplate=apps/mms/templates/checkmail/viewmail.htm&Action=getMailInfos&edit=true&mode=HTML&FromEmail="+FromEmail+"&uri="+uri+"&sendingMode="+sendMode+"&UseFM=yes";
	modalWin(url,'mailView','210','110','800','635px');
}
 
function getEmails() {
 	var emails=new Array();
 	
 	var surl="MMSAPI?Action=getcontacts";
	_contacts = SendXmlHttp(surl);  
    var xmlDoc = XmlDocument.create();
    try{		     
		xmlDoc.loadXML(_contacts);
		var EmailFound=0;
		
		for(i=0;i<xmlDoc.getElementsByTagName('CONTACT').length;i++){		
			if(xmlDoc.getElementsByTagName('CONTACT')[i].getElementsByTagName("EMAIL")[0]) {
				var emailadr=xmlDoc.getElementsByTagName('CONTACT')[i].getElementsByTagName("EMAIL")[0].firstChild.nodeValue;
				var dispName = xmlDoc.getElementsByTagName('CONTACT')[i].getElementsByTagName("DISPLAYNAME")[0].firstChild.nodeValue;
				emails[i] = new Object();
				emails[i] = { name: dispName, to: emailadr };
			}
		}    	
    }catch(e){
       showError(e); 
    } 
  return emails;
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

	
function openConfWindow(title,url,width,height,resizable, msg, msgType, withToolbar){

	if(!width){
		width=400;
	}
	if(!height){
		height=300
	}
	var panel = new Ext.Panel();
	if(msg && msg!=''){
		tb = new Ext.Toolbar({
	    		items : [
		    		{xtype:'box',
		    		autoEl: {cn: msg}
		    		}
	    		]
		});	
		panel.add(tb);
	}
	var frmid=Ext.id();
	if(withToolbar){
		tb1 = new Ext.Toolbar({
	    items : [
	    		new Ext.Button({
					id      :'id_save',
			        text    : tr_save,
			        iconCls :'icon_save',
			        handler : function(){save(frmid,msgType)}
				}),
				new Ext.Button({
					id      :'id_cancel',
			        text    : tr_cancel,
			        iconCls :'icon_cancel',
			        handler : closeLastOpenedWindow
				})
	    	]
		});
		panel.add(tb1);	
	}	
			
    _LastWin = openNewWindow(title,url,width,height,resizable,panel,frmid)
    _LastWin.show();

	return _LastWin;
}

function openArchiveWindow(title,url,width,height,resizable){

	if(!width){
		width=320;
	}
	if(!height){
		height=40
	}
	var frmid=Ext.id();
	var panel = new Ext.Panel();

	tbrButtons = new Ext.Toolbar({ 
            id:'tbrBut',                  
            items:[	
            		{
            			xtype: 'tbfill' 
            		},			
					new Ext.Toolbar.Button({ //button to refresh the tree
						        text: tr_Archive,
								id:'btn_transfer',
						        iconCls: 'icon_go',
						        handler: function(){archiveMail(frmid)}				           
				    }),
				    new Ext.Toolbar.Button({ //button to refresh the tree
						        text:tr_Cancel,
								id:'btn_cancel',
						        iconCls: 'icon_cancel',
						        handler: closeLastOpenedWindow					           
				    })
			    
				]
	});
	panel.add(tbrButtons);	
	var msg = "${tr.PleaseChooseAnArchiveFolder}";
	if(msg && msg!=''){
		tb = new Ext.Toolbar({
	    		items : [
		    		{xtype:'box',
		    		autoEl: {cn: msg}
		    		}
	    		]
		});	
		panel.add(tb);
	}		
    _LastWin = openNewWindow(title,url,width,height,false,panel,frmid)
    _LastWin.show();

	return _LastWin;
}


function openNewWindow(title,url,width,height,resizable,panel, frmid){

	if(!width){
		width=800;
	}
	if(!height){
		height=600
	}
		
	if(!resizable&&resizable!=false){
		resizable=true
	}
	checkAddSecurityToken();
	url=window.__ESSecurity.addSecurityToken(url);				
    _LastWin = new Ext.Window({
   		
        title: title,
        closable:true,
        resizable:resizable,
        bodyCfg: { cls: 'x-panel-body'},
        maximizable  :resizable,
        width:width,
        height:height,
        border:1,
        tbar: panel,
        modal :true,        
		html: "<iframe id='"+frmid+"'  name='"+frmid+"' src='"+url+"' width='100%' height='100%'  frameborder=0 />"
      
    }); 
    _LastWin.show();

	return _LastWin;
}

function closeLastOpenedWindow(){
	if(_LastWin){
		_LastWin.close();
	}
}


function archiveMail(frameName){
	var msg = "";
	var vdeleteAfterCopy = "false";
	var doc = window.frames[frameName];
	if(doc){
		var check_del = doc.document.getElementById('check_deleteAfterCopy');
		var profileCode = doc.document.getElementById('profileCode').value;
		var serverUri = doc.document.getElementById('serverUri').value;
		var cfgCode = doc.document.getElementById('cfgCode').value;
		var ids = doc.document.getElementById('ids').value;
		
		if(check_del.checked){
			msg = "${tr.AreYouSureYouWantToTransferAndDelete}";
			vdeleteAfterCopy = "true";
		} else {
			msg = "${tr.AreYouSureYouWantToTransfer}";
			vdeleteAfterCopy = "false";
		}
		
		if(profileCode != ""){
			var url = "MMSAPI?Action=chk_getlistmails&chkaction=transfer&mail_uri="+serverUri+"&mail_mail="+ids+"&mail_SelectedConfiguration="+cfgCode;
	    	url = url + "&prfCode="+profileCode+"&objType=profile&DBName=dPortal&deleteAfterCopy="+vdeleteAfterCopy;
	    	var waitingElement = doc.document.getElementById('tr_wait');
			Ext.MessageBox.show({
	           title:'${tr.Archive}',
	           msg: msg,
	           buttons: Ext.MessageBox.YESNOCANCEL,
	           fn:function(btn){
		           	if(btn=="yes"){
							fArchiveMail(url,vdeleteAfterCopy,waitingElement );		
				 	}
			   },
	           icon: Ext.MessageBox.QUESTION
	       	});
		}else {
				showError("${tr.PleaseChooseATableOrAProfile}")
				return;
		}
	}
}

function fArchiveMail(url,vdeleteAfterCopy, waitingElement){
	if(waitingElement){
		waitingElement.style.display = "";
	}
	Ext.getCmp("btn_transfer").disable();
    var retemp =SendXmlHttp(url);  
    var xmlDoc = XmlDocument.create();
    try{ 
        xmlDoc.loadXML(retemp);
    	var msg=xmlDoc.getElementsByTagName('infomessage')[0];
    	if(msg.getAttribute("msg_type")=="warn"){
        	throw msg.firstChild.nodeValue;     
      	}else{
      		if(vdeleteAfterCopy == "true"){
      			if(store){
	      			store.reload();
	      		}
      		}
      		closeLastOpenedWindow();			
        }
    }catch(e){
      showError(e);
      if(waitingElement){
		waitingElement.style.display = "none";
	  }
	  Ext.getCmp("btn_transfer").enable();  
    }
}

function save(frameName, msgType) {
	var doc = window.frames[frameName];
	if(doc){
		try{		   
		 	var user = doc.document.getElementById('user_name').value;
			var pswd = doc.document.getElementById('password').value;
			var selectedConf = doc.document.getElementById('mail_SelectedConfiguration').value
			if(user!='' && pswd!=''){
				if(msgType == "unavailable"){
					actionType = "insert";
				}else if(msgType == "error"){
					 actionType = "update";
				}
				var url = "MMSAPI?Action=savemailcfg&usercode="+user+"&password="+pswd+"&mail_SelectedConfiguration="+selectedConf+"&actionType="+actionType;
		        var retemp =SendXmlHttp(url);  
		        var xmlDoc = XmlDocument.create();
		        try{		     
		            xmlDoc.loadXML(retemp);
		        	var error=xmlDoc.getElementsByTagName('ERROR')[0];
		        	if(error){
		            	throw error.firstChild.nodeValue;     
		          	}else{
		          		var mask=new Ext.LoadMask(document.getElementById("bWebmail"), {msg:tr_LoadingMailBox});
						mask.show();
			        	closeLastOpenedWindow();
			        	document.forms.mail_refresh.mail_SelectedConfiguration.value = "";
						document.forms.mail_refresh.submit();
						var task = new Ext.util.DelayedTask(function(){mask.hide();});      
			        	task.delay(4000);						
		            }
		        }catch(e){
			       showError(e); 
			    } 
	        }
			else{
				showError('${tr.FillAllFields}');
				return;
			}			
		}catch(e){
			showError(e)
		}
	}
	
}

function modalWin(url, winName, left, top, width, height) {

    var features = 'left=' +left+ ',top='+ top;
    features+= ',width=' + width + ',height=' + height;
    features+= ',toolbar=no,menubar=no,status=no,resizable=0,modal=yes';
    wd = window.open(url, winName, features);
    wd.focus();

} 

function SendXmlHttp(sURL,sData, bAsync){ //it works with FIREFOX and IE

		var rtVal = "";
		if (bAsync == null) 
						bAsync = false;
		var xmlHttp = XmlHttp.create();
		xmlHttp.open("POST", sURL, bAsync);
		var LikeNetScape = /Netscape/i;
		if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
		{
			xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
			xmlHttp.setRequestHeader('charset','UTF8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send(sData);
		}  
		else
		{
			xmlHttp.setRequestHeader('charset', 'UTF-8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send();
		}                              
		if (!bAsync) 
			rtVal = xmlHttp.responseText;
		return rtVal;
}

function encodeEWS(uri) {
	return uri.replace(/\+/g,"%2B");
}