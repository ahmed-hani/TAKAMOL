function SendXmlHttp(sURL,sData, bAsync) //it works with FIREFOX and IE
{	
	var rtVal = "";
	if (bAsync == null){ 
		bAsync = false;
	}
	var xmlHttp = XmlHttp.create();
	xmlHttp.open("POST", sURL, bAsync);
	xmlHttp.setRequestHeader('charset', 'UTF-8');
	xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
	xmlHttp.send(sData);
	if (!bAsync){
		rtVal = xmlHttp.responseText;
	}
	return rtVal;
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

function showInfo(message){

	Ext.MessageBox.show({
           title: 'Info',
           msg: message,
           buttons: Ext.MessageBox.OK,
           animEl: 'tree',         
           icon: Ext.MessageBox.INFO
       });
}
