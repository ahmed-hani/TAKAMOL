var vRow = 0;
var editor = null;
var vTextArea = '';
var RECORD = null;

window.onunload=function() {
    doOnUnLoad();
};


function getViewManager() {
  var vm = null;
  var viewtlb =  findFrame('tlb');
  if (viewtlb) {
      vm = viewtlb.getViewManager();
  }
  return vm;
}


function getRecordSet(rsId) {
  var RS = null;
  try {
	var frameIdent = window.parent.frames['gIdent'];
    RS = frameIdent.getRecordSet();
    return RS;
  }
  catch(e){}
  return RS;
}

function getDocSet() {
	var ds = null;
	try {
		var thumbnailsContainer = findFrame('frmThumbnails_container');
		ds = thumbnailsContainer.getDocSet();
		return ds;
	}
	catch(e){}
	return ds;
}

function getRecord() {
  return RECORD;
}

function deleteXmlDoc() {
  var obj;
  if (vIE) {
    obj = event.srcElement;
  }
  else {
    obj = event.target;
  }
  var vTD;
  var vQuery = confirm ("${tr.ConfirmDelete}\n \${tr.ConfirmCancel}");
  if (vQuery == true ) {
    vTD = obj.parentNode;
    var vRowObj = obj.parentNode.parentNode;
    vRow = vRowObj.rowIndex;
    var vUrl = 'Delete?DBName=${sd.XMLContentDB}&TableName=XMLCONTENT&Code=' + vTD.getAttribute('csKey');
    xmlHttp = sendRequest(vUrl, doAfterDeleteXmlDoc);
  }
}

function doAfterDeleteXmlDoc() {
  var vStr = xmlHttp.responseText;
  if (vStr.indexOf('<!-- msgerr -->') != -1) {
    var vMsgDiv = document.getElementById('MsgDiv');
    vMsgDiv.innerHTML = vStr;
    vMsgDiv.style.display = 'block';
  }
  else {
    document.getElementById('XmlDocs').deleteRow(vRow);
  }
}

function doAfterLoad_Container(recordId) {

  RECORD = new Record();
  RECORD.init(recordId, Record.MODE_UPDATE);
  
  record_initAutoComplete(RECORD);
  
  
  $("#Record\\." + recordId)
  .bind("paste cut drop click select change keyup", function(){
            setTimeout(function() {
                enableSendButonsOnModifiedRecord(RECORD);
            }, 100);
  });
  
  var formSend = document.forms.send;
      var vTA = document.getElementsByTagName('TEXTAREA');

      try {
    	  window.parent.frames[0].displayDynamicButtons(RECORD);
    	  var firstTabLoaded = RECORD.getAttribute('FirstTabLoaded');
    	  var tabindex = 0;
    	  if (firstTabLoaded.toUpperCase() == "FIRST") {
    	    selectFieldsGroup(1);
    	  }
      }
      catch(e) {}
      displayDynamicButtons(RECORD);

      var context = RECORD.getContext();
      if (context) {
          var check = context.getParam("R.CheckOnload");
          if (check == "true") {
              try {
              RECORD.getModifiedFields(true);
              }
              catch(e) {
                  alert(e);
              }
          }
      }
      initLinkUriCount(RECORD.getAttribute("LinkUriCount"));
      initAnnotCount(RECORD.getAttribute("AnnotationsCount"));
}





function doOnUnLoad() {
    var sURL = "Exec?DataFlow=admin/locks/free.dfl&DBName="+getRecord().getDBName()+"&TableName="+getRecord().getDBTable()+"&RecordKey="+getRecord().getCleanKey()+"&Return=none";
    sendRequest(sURL);
}

function sendRequest(vUrl) {
    var xmlHttp = XmlHttp.create();
    var bAsync = false;
    xmlHttp.open('POST', vUrl, bAsync);
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.send('');
    return xmlHttp;
}

function initLinkUriCount(count) {
    if (!count) {count =0;}
	var linkId = "listURICount"
  if("${se.language}"=="AR"){
    linkId += "_rtl";
  }
  $("#"+linkId).html("( " + count + " )")
}


function initAnnotCount(count) {   
    if (!count) {count =0;}
    var annotId = "annotCount";
    if("${se.language}"=="AR"){
        annotId += "_rtl";
    }
    $("#"+annotId).html("( " + count + " )")
}

function refreshRS() {
    try {
      var RS = getRecordSet();
      RS.refresh();
    }
    catch (e) {}
}

function assist(fieldName) {
  var field = RECORD.getField(fieldName);
  field.assist();
}


function record_autoSave(record) {
  var bRet = true;
  if (record.isModified()) {
    var message = "${tr.WantToSaveChanges}";
    message += "${tr.ClickOKOrEnterToSave}"
    message += "${tr.ClickCancelOrEsc}"
    var response = confirm (message);
    if (response == true )  {
      record.confirmModif = true;
      try {
        bRet = RECORD.update(null, viewError);
      }
      catch(e){
        bRet = false;
        alert(e);
      }
    }
  }
  return bRet;
}

function send(throwException) {
  try {
    RECORD.update(confirmOK, viewError);
  }
  catch(e){
    if (throwException) {
        throw e;
    }
    else {
        alert(e);
    }
  }
}

function setVersion(version) {
  try {
    RECORD.setVersion(version);
  }
  catch(e){
    alert(e);
  }
}

function reset () {
  try {
    RECORD.reset();
  }
  catch(e){
    alert(e);
  }
}

function sendAndUpdate(throwException) {
  try {
    RECORD.update(updateRecord, viewError);
  }
  catch(e){
    if (throwException) {
        throw e;
    }
    else {
        alert(e);
    }

  }
}


function confirmOK(record) {
  var RS = getRecordSet();
  var url = 'ShowPage?UseFM=yes&Template=Records/done.htm'
  if(RS) {
    window.open('ShowPage?Template=blank', 'docsView');
    url+="&GoBack=true";
    RS.refreshRecord(record);
  }
  checkAddSecurityToken();
  document.location = window.__ESSecurity.addSecurityToken(url);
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


function viewError(vStr, errorType) {
    var bContinue = false;

    if (errorType == "RECORD_UNICITY") {
        var doc = XmlDocument.create();
        doc.loadXML(vStr);
    	var message = doc.getElementsByTagName("message").item(0).firstChild.nodeValue;
        bContinue =  confirm(message + "\n\n${tr.PleaseConfirmToContinue}");
    } else if (errorType == "PROFILE_ERROR") {
        var doc = XmlDocument.create();
        doc.loadXML(vStr);
        var message = doc.getElementsByTagName("message").item(0).firstChild.nodeValue;
        alert(message);
        bContinue = false;
        var RS = getRecordSet();
        if(RS)
        {
          refreshRS()
        }
        var url = 'ShowPage?UseFM=yes&Template=Records/donewitherrors.htm'
        checkAddSecurityToken();
        parent.location = window.__ESSecurity.addSecurityToken(url);
    }
    else {
    	var vMsgDiv = document.getElementById('MsgDiv');
		  vMsgDiv.innerHTML = '';
		  vMsgDiv.style.display = 'none';
		  {
		    vMsgDiv.innerHTML = vStr;
		    vMsgDiv.style.display = 'block';
		  }
    }

    return bContinue;
}

function updateRecord(record) {
  RECORD.show(Record.MODE_UPDATE, window);
  var RS = getRecordSet();
  if(RS) {
    RS.refreshRecord(record);
  }
}

function setDefaultVersion(defVersion){
	setUpdDefaultVersion(defVersion);
    var tlb = window.parent.frames[0];
    if (tlb && tlb.setUpdDefaultVersion) {
        tlb.setUpdDefaultVersion(defVersion);
    }
}

  function setUpdDefaultVersion(defVersion){
	var tdVersionType=document.getElementById("tdVersionType");
	if(tdVersionType){
		var versionArray=tdVersionType.getElementsByTagName("option");
		for(var i=0;i<versionArray.length;i++){
			if(versionArray[i].value==defVersion){
				versionArray[i].selected="true";
			}
		}
	}
	setVersion(defVersion)
  }
