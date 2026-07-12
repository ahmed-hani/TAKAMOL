var vRow = 0;
var editor = null;
var vTextArea = '';
var RECORD = null;

function getViewManager() {
  return window.parent.parent.frames['tlb'].getViewManager();
}

function getRecordSet() {
  var RS = null;
  try {
    var frameIdent = window.parent.parent.frames['gIdent'].frmIdents_container;
    RS = frameIdent.getRecordSet();
    return RS;
  }
  catch(e){}
  return RS;
}

function getRecord() {
  return RECORD;
}

//fonctions à revoir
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
//fin fonctions à revoir
    
function doOnload()
{
  var vTA = document.getElementsByTagName('TEXTAREA');
  RECORD = new Record();
  RECORD.init('R1', Record.MODE_UPDATE);
  window.parent.frames[0].displayDynamicButtons(RECORD);  
  var firstTabLoaded = RECORD.getAttribute('FirstTabLoaded');
  var tabindex = 0;
  if (firstTabLoaded.toUpperCase() == "FIRST" && tabs != null && tabs.items.length > 1) {
    tabs.activate(1);
  }
}




function refreshRS() {
  var RS = getRecordSet();
  RS.refresh();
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

function send() {
  try {
    RECORD.update(confirmOK, viewError);
  }
  catch(e){
    alert(e);
  }
}
  
function sendAndUpdate() {
  try {
    RECORD.update(updateRecord, viewError);
  }
  catch(e){
    alert(e);
  }
}



function confirmOK() {
  var RS = getRecordSet();
  var url = 'ShowPage?UseFM=yes&Template=Records/done.htm'
  if(RS)
  {
    window.open('ShowPage?Template=blank', 'docsView');
    url+="&GoBack=true";
  }
  checkAddSecurityToken();
  parent.location = window.__ESSecurity.addSecurityToken(url); 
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
  
function viewError(vStr) {
  var vMsgDiv = document.getElementById('MsgDiv');
  vMsgDiv.innerHTML = '';
  vMsgDiv.style.display = 'none';
  {
    vMsgDiv.innerHTML = vStr;
    vMsgDiv.style.display = 'block';
  }
}

function updateRecord(record) {
  RECORD.show(Record.MODE_UPDATE, this.parent);
}
