function radioDoublon(yesno) {
	if (yesno == "yes") {
		var tab = document.getElementById( "TDOUBLE_NO");
		tab.style.display = "none";
		tab = document.getElementById( "TDOUBLE_YES");
		tab.style.display = "block";
	}
	else {
		var tab = document.getElementById( "TDOUBLE_NO");
		tab.style.display = "block";
		tab = document.getElementById( "TDOUBLE_YES");
		tab.style.display = "none";
	} 
}

function getAcceptDouble(){
	return document.getElementById('rd_DOUBLON_YES').checked;
}
	
function getDblAction(){
	 var actupd = document.getElementById("ACT_DOUBLON_UPDATE").checked;
     var actign = document.getElementById("ACT_DOUBLON_IGNORE").checked;
      if (actupd) {
               ret  = "update"; 
           }
           else if(actign) {
               ret  = "ignore"; 
           }
           else {
               ret  = "error"; 
           }
	return ret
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
	