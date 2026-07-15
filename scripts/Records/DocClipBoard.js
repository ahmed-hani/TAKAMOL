
function getScrollPosition(){
  return Array((window.parent.frames['frmThumbnails_container'].document.documentElement && window.parent.frames['frmThumbnails_container'].document.documentElement.scrollLeft) || window.pageXOffset || self.pageXOffset || window.parent.frames['frmThumbnails_container'].document.body.scrollLeft,(window.parent.frames['frmThumbnails_container'].document.documentElement && window.parent.frames['frmThumbnails_container'].document.documentElement.scrollTop) || window.pageYOffset || self.pageYOffset || window.parent.frames['frmThumbnails_container'].document.body.scrollTop);
}

function CopySelectedDocs(){
	doClipBoard("CopyDocs");
}

function doClipBoard(action){
	var docset=getDocSet();
	var form = document.forms.clipboard;
	form.Action.value=action;
	var uris=getSelectedURIs(docset);
	if(uris!=""){
		form.DocURIs.value=uris;
  		var fWnd = window.parent.frames['frmThumbnails_container'];

  		var scrollCoord = getScrollPosition();
  		fWnd.document.getElementById("divClipBoard").style.top = scrollCoord[1]+15;
  		fWnd.document.getElementById("divClipBoard").style.display = "block";
  
		form.submit();
	}else{
		alert("${tr.YouMustSelectAtLeastOneDocument}");
	}
}

function getSelectedURIs(docset){
	var uris=[];
	var docs=docset.getSelectedDocs();
	for(var i=0;i<docs.length;i++){
		var doc=docs[i];
		uris.push(doc.getURI());
	}
	return uris;
}

function CutSelectedDocs(){
	doClipBoard("CutDocs");
}


function arrange(){
	var url="ShowPage?Template=Records/DocArrange.htm&UseFM=yes&DBName=${DBName}&TableName=${TableName}&Code=${Code}";
	window.open(url,"frmDoc");
  var docSet = getDocSet();
  docSet.setAutoView(false);
}

function CheckAndPasteSelectedDocs(){
	if("${sd.DocClipBoardAsk}"=="true"){
		OpenDocClipBoard();
	}else{
	   	CheckAndPasteDocs();
	}
}
function SendXmlHttp(sURL,sData, bAsync) {
	  var rtVal = "";
	  if (bAsync == null) {
	    bAsync = false;
	  }
	  var xmlHttp = XmlHttp.create();
	  xmlHttp.open("POST", sURL, bAsync);
	  xmlHttp.setRequestHeader('charset', 'UTF-8');
	  xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
	  if (sData) {
	    xmlHttp.send(sData);
	  } else {
	     xmlHttp.send('');
	  }
	  if (!bAsync) {
	    rtVal = xmlHttp.responseText;
	  }
	  return rtVal;
	}

function CheckDoubleDocs(keys){
	var url = "Doc?Action=PasteDocs&DBName=${DBName}&TableName=${TableName}&Code=${Code}&keys="+keys;
	var retemp = SendXmlHttp(url);  
	var xmlDoc = XmlDocument.create();
	
	try{
	   	xmlDoc.loadXML(retemp);
	   	var result=xmlDoc.getElementsByTagName('Documents')[0];
	   	var doubleDoc = result.getAttribute("DoubleDocument");
	    return doubleDoc;
	}catch(e){
	   	alert("${tr.Error} \""+e+"\"");    
	}
}

function CheckAndPasteDocs(keys){
	var doubleDoc = CheckDoubleDocs(keys);
	if(doubleDoc){
		if(confirm("${tr.DocumentAlreadyExist.DoYouWantToContinue?}")){
			pasteDocs(keys,"on");
		}
	}else{
		pasteDocs(keys,"off");
	}	
}
	

function OpenDocClipBoard(){
    var url="Doc?Action=GetClipBoard&Template=Records/DocClipBoardDocs.htm&DBName=${DBName}&TableName=${TableName}&Code=${Code}";
	window.open(url,"frmDoc");

	var docSet = getDocSet();
	docSet.setAutoView(false);
}

function DeleteSelectedDocs(keys){
	deleteDocs(keys);
}

function pasteDocs(keys,confirmDouble){
	var form = document.forms.clipboard;
	form.Action.value="PasteDocs";
	form.keys.value=keys;
	form.ConfirmDouble.value=confirmDouble;
	form.submit();
}

function deleteDocs(keys){
	var form = document.forms.clipboard;
	form.Action.value="DeleteClipBoards";
	form.keys.value=keys;
	form.submit();
}
