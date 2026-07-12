function fUpdateParams() {
    var frm = document.forms.UpdateParams;
    var i;
    var ctrl_content, content;
    var ctrl_param, param;

    for (i=0; ; i++) {
        ctrl_content = document.getElementById("content"+i);
        if (ctrl_content == undefined)
           break;
        content = ctrl_content.value;
       

        ctrl_param = document.getElementById("paramcontent"+i);
        
        param = ctrl_param.getAttribute("csObjectId") + "=" + content;
        //alert(param)
        ctrl_param.value =  param;
 
    }
    
    doGWTCheckBeforeSubmit(frm);
    
    frm.submit();
}

function doGWTCheckBeforeSubmit(frm) {
	if (isInGWTContext()) {
    	var redirect = frm.elements['redirect'];
//    	var Template = frm.elements['Template'];
    	if (redirect) {redirect.value=top.location.href;}
//    	if (Template) {Template.value="";}
    }
}

function reloadHomePage(appName) {
	if (!isInGWTContext()) {
		window.open('GlobalMenu?Template=apps/ihm/templates/frameset.htm&AppName='+appName,'_top');
	}
	else {
		top.location.reload();
	}
}

function isInGWTContext() {
	var isGwtContext = false;
	var origin = top.location;
	isGwtContext = origin && origin.href.indexOf("ApplicationPlace")>0;
	return isGwtContext;
}

function fCopyXmlParamToDB( paramname, servicename ) {
    var xmlhttp = XmlHttp.create();
    var frm = document.forms.CopyXmlParamToDB;
    var url = "ServiceManager?action=copyxmlparamtodb&servicename=" + servicename + "&paramname=" + paramname;

    try {
        xmlhttp.open( "POST", url, true );
        xmlhttp.setRequestHeader('charset', '${se.dcharset}');
        xmlhttp.setRequestHeader('RequestType','XmlHttpStream');
        xmlhttp.onreadystatechange = function() {
        
                if (xmlhttp.readyState == 4) {
                    fUpdateParams();
                }
            }
            
        xmlhttp.send( null );
    }
    catch (e) {
        alert( "Cannot connect to server" );
        fUpdateParams();
    }
}

function getTags(paramName,serviceName){
    var uri = "escont:///"+serviceName+"/param/"+paramName;
    var url = 'ESTAG?srvAction=getCategories&Template=apps/core/templates/tags/taggedCategories.htm&uri='+uri;;
    var left = (screen.width - 500)/2;
    var top =  (screen.height - 500)/2;
    var width = '440';
    var height = '350';
    window.open(url,'Categories');
}

function modalWin(url, winName, left, top, width, height) {
    if (window.showModalDialog) {
        var features = 'dialogHeight:' + height + 'px';
        features += ';dialogLeft:' + left + 'px';
        features += ';dialogTop:' + top + 'px';
        features += ';dialogWidth:' + width + 'px';
        features += ';status:no';
        features += ';help:no';
        features += ';scroll:off';
        wd = window.showModalDialog(url, this, features);
    } else {
        var features = 'left=' +left+ ',top='+ top;
        features+= ',width=' + width + ',height=' + height;
        features+= ',toolbar=no,menubar=no,status=no,resizable=no,modal=yes';
        wd = window.open(url, winName, features);
        wd.focus();
    }
} 