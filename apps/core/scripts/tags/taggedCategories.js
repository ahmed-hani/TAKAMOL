function moveOption(fromID,toID){
	var cmbfrom=$(fromID);
	var cmbto=$(toID);
	var cmbfromlen=cmbfrom.options.length;
	var cmbtolen=cmbto.options.length;	
	var selectedID=cmbfrom.selectedIndex;
	var fromoptions=cmbfrom.getElementsByTagName('option');
	var tooptions=cmbto.getElementsByTagName('option');
	if(selectedID>=0){
			cmbto.options[cmbtolen]= new Option(fromoptions[selectedID].innerHTML,fromoptions[selectedID].value);
		    cmbfrom.remove(selectedID);
	}

}

function orderCurrent(orderType){
	var cmbTagged=$('cmbTaggedCategories');
	var selectedID=cmbTagged.selectedIndex;
		
	if(orderType=='up'&&selectedID>0){
		var opt = cmbTagged.options[selectedID];
		cmbTagged.removeChild(opt); 
		cmbTagged.insertBefore(opt, cmbTagged.options[selectedID-1])
	
	}else if(orderType=='down'&&selectedID>=0&&selectedID<=cmbTagged.options.length){
		var opt = cmbTagged.options[selectedID];
		cmbTagged.removeChild(opt);
		cmbTagged.insertBefore(opt, cmbTagged.options[selectedID+1])
		 
	}
}	

function $(sid){
	return document.getElementById(sid)
}

/*function SaveCat(objUri){
	var cmbTaggedCat=$('cmbTaggedCategories');
	var cmbTaggedCatLength=cmbTaggedCat.options.length;
		for(i=0;i<cmbTaggedCatLength;i++)
	{
		if(cmbTaggedCat.options[i]){
			taggedCatId = cmbTaggedCat.options[i].value;
			var rank = i+1;
			
			var taggedCatIds= taggedCatId +";";
		}	
	}
	window.close();	
	return taggedCatIds;
}*/

function SaveCat(uri,prfURI){
	if(prfURI!=""){
		var idxcode=uri.lastIndexOf('/');
		code=uri.substring(idxcode+1,uri.length);
		prfURI+=code;
		uri=prfURI;
	}
	var cmbTaggedCat=$('cmbTaggedCategories');
	var cmbUntggedCat=$('cmbUntaggedCategories');
	var cmbTaggedCatLength=cmbTaggedCat.options.length;	
	var cmbUntaggedCatLength=cmbUntggedCat.options.length;
	var urlUntag ="";
	var urlTag ="";
	var res = "";
	var tags="";
	for(i=0;i<cmbTaggedCatLength;i++)
	{
		taggedCatId = cmbTaggedCat.options[i].value;
		tags=tags==""?taggedCatId:tags+";"+taggedCatId;		
	}
	urlTag = "ESTAG?srvAction=tag&tags="+tags+"&uri="+uri
	res = SendXmlHttp(urlTag);
	var xmlDoc = XmlDocument.create();
	try{
		xmlDoc.loadXML(res);
		var result=xmlDoc.getElementsByTagName('result')[0];
		if(result.firstChild.nodeValue!="ok"){
			alert(result.firstChild.nodeValue);
		}
	}catch(e){
		alert(e); 
	}
	window.close();	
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
	if (!bAsync){ 
		rtVal = xmlHttp.responseText;
	}	
	return rtVal;
}
