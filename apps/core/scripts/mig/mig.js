function changeDisable(count){
	var vcheck = document.getElementById("check_"+count);
	var chk = document.getElementById("check_"+(count*1+1));
	if(vcheck.checked==true){
		if(chk && chk.disabled == true){
			chk.disabled = false;
		}
	}else{
		if(chk){
			chk.disabled = true;
		}
		var ch = document.frm.check;
		for (i = 0; i < ch.length; i++){
			if(i>count){
				ch[i].disabled = true;
				ch[i].checked = false ;
			}
		}
	}				
}
	
function check(count){
	var vcheck = document.getElementById("check_"+count);
	if(vcheck.checked==true){
		vcheck.checked = false;
	}else{
		if(!vcheck.disabled){
			vcheck.checked = true;			
		}
	}
	if(!vcheck.disabled){
		changeDisable(count);
	}
}
	
function checkUncheck(){
	var chk = document.frm.chkAll;
	var chLength = "";
	var mult = (document.frm.check.length != null) ? true : false;
	if(mult){
		var ch = document.frm.check;
		if(chk.checked==true){
			for (i = 0; i < ch.length; i++){
				ch[i].checked = true ;
				ch[i].disabled = false;
			}
		}else{
			for (i = 0; i < ch.length; i++){
				ch[i].checked = false ;
				if(i!=0){
					ch[i].disabled = true;
				}
			}
		}
	}else{
		if(chk.checked==true){	
			document.frm.check.checked = true ;
			document.frm.check.disabled = false;
		}else{
			document.frm.check.checked = false ;
		}
	}		
}
	
function doMigration(serviceName,currentVersion,updateVersion){
    var frmMig = document.forms.mig;
	frmMig.serviceName.value = serviceName;
	frmMig.srvAction.value = "getMigrations";
	frmMig.currentVersion.value = currentVersion;
	frmMig.updateVersion.value = updateVersion;
	frmMig.Template.value = "apps/core/templates/mig/listMigrations.htm";
	frmMig.submit();
  }

function viewReport(serviceName){
	var frmMig = document.forms.mig;	
	frmMig.serviceName.value = serviceName;
	frmMig.srvAction.value = "viewReport";
	frmMig.submit();
}


function viewLog(serviceName){ 
	var url = 'ESMigUtilities?srvAction=getLog&Template=apps/core/templates/mig/viewLog.htm&serviceName='+serviceName;
	var left = (screen.width - 500)/2;
	var top =  (screen.height - 800)/2;
	var width = '600';
	var height = '650';
	modalWin(url,'LogOfService', left, top, width, height);	
	
}

function modalWin(url, winName, left, top, width, height) {
	if (window.showModalDialog) {
        var features = 'dialogHeight:' + height + 'px';
        features += ';dialogLeft:' + left + 'px';
        features += ';dialogTop:' + top + 'px';
        features += ';dialogWidth:' + width + 'px';
        features += ';status:no';
        features += ';help:no';
        wd = window.showModalDialog(url, this, features);
    } else {
        var features = 'left=' +left+ ',top='+ top;
        features+= ',width=' + width + ',height=' + height;
        features+= ',toolbar=no,menubar=no,status=no,resizable=yes,modal=yes,scrollbars=yes';
        wd = window.open(url, winName, features);
        wd.focus();
    }
}
function SendXmlHttp(sURL,sData, bAsync) //it works with FIREFOX and IE
{	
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