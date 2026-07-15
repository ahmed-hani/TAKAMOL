function listImportFiles(type){
    var url = "Import?Action=getImpExpParam&Type="+type;
	var retemp =SendXmlHttp(url);  
	var xmlDoc = XmlDocument.create();
	try{
	    xmlDoc.loadXML(retemp);
	    var result=xmlDoc.getElementsByTagName('Path')[0];
	    if(result){
		    var path = result.firstChild.nodeValue
		    var url = "ShowPage?UseFM=yes&Template=Templates/Records/impexp/chooseFile.htm&Type="+type+"&path=" + escape(path);
	        modalWin( url, "win", "100" , "100" ,700, 500 );
        }
	    
	}catch(e){
	    alert("${tr.Error} \""+e+"\"");    
	}
    	
}
    
function modalWin(url, winName, left, top, width, height) {		
    var features = 'left=' +left+ ',top='+ top;
    features+= ',width=' + width + ',height=' + height;
    features+= ',toolbar=no,menubar=no,status=no,resizable=yes,modal=no,scrollbars=yes';
    wd = window.open(url, winName, features);
    wd.focus();	   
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