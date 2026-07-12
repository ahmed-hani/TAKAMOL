var hashUriTemplate ={};
hashUriTemplate["escws"]= "apps/core/templates/uri/loader/escws.htm";
hashUriTemplate["getdocs"] = "apps/core/templates/uri/loader/getdocs.htm";	
hashUriTemplate["esdb"] = "apps/core/templates/uri/loader/esdb.htm";
hashUriTemplate["esprf"] = "apps/core/templates/uri/loader/esprf.htm";
hashUriTemplate["escont"] = "apps/core/templates/uri/loader/escont.htm";
hashUriTemplate["file"] = "apps/core/templates/uri/loader/file.htm";
hashUriTemplate["http"] = "apps/core/templates/uri/loader/http.htm";
	
function viewURI(uri){
	if ( typeof(TR_NO_ACTION) == "undefined" ) {
		TR_NO_ACTION="No Action";
	}
	if(uri.indexOf(':///')!=-1){
		idx = uri.indexOf(':///');
	}else{
		idx = uri.indexOf('://')
	}
	var uriType=uri.substring(0,idx);	
	var template=hashUriTemplate[uriType];
		
	var formSend = document.forms.info;
	formSend.action = "ShowPage";
	formSend.target = "URILink";
	formSend.URI.value = uri;
	if(template){			
		formSend.Template.value = template;
		formSend.submit();
	}else{
		alert(TR_NO_ACTION);
	}		
		
}

function doRefresh() {
  window.location.reload();
}


function doClose(){
	var docsView = findFrame('docsView');
    var frmView = docsView.parent.document.getElementById('frmView');
    if (frmView.cols == "*,680" || frmView.cols == "*,555") {
       
       frmView.cols = '*,0';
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