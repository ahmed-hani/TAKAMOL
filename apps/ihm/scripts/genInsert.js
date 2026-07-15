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

function doOnload()
{
  //fOnLoad();
  RECORD = new Record();
  RECORD.init('R1', Record.MODE_INSERT);
  var firstTabLoaded = RECORD.getAttribute('FirstTabLoaded');
  var tabindex = 0;
  if (firstTabLoaded.toUpperCase() == "FIRST" && tabs != null && tabs.items.length > 1) {
    tabs.activate(1);
  }
  
  toolbarUpdateButton();
}

  function toolbarUpdateButton() {
    try {
      var tlb =  window.parent.frames['frmInsert_tlb']; 
      tlb.updateButton();
    } catch (e) {}
  }
  

function updateWorkFlow() {
  //added for the workflow needs
  if (taskId != null && taskId.length > 0) {
    document.getElementById("wfKey").value = RECORD.getKey();
    if (submitTask == "true") {
      fSubmitTask(taskId);
    } else {
      fSubmitTask(taskId);
    }
  }
}

function refreshRS() {
  var RS = getRecordSet();
  var keys =null;
  //alert(RS.getAttribute("KeepKeys"));
   
  if (RS.getAttribute("KeepKeys")) {
    keys = getKeys(RS)
  }
  RS.refresh(keys);
}

function getKeys(RS) {
  var keys = RS.getKeys();
  if (!keys || keys=="'-1'" ) {
    keys='';
  }
  else {
    keys += ', ';
  } 
  var newKey = RECORD.getKey();
  if(newKey) {
    keys += newKey;
  }
  return keys;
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
        bRet = record.insert(null, viewError);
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
    RECORD.insert(confirmOK(), viewError);
    refreshRS();
  }
  catch(e) {
    alert(e);
  }
}

function sendAndUpdate() {
  try {
    RECORD.insert(updateRecord, viewError);
    // if the table UnikeKey Field isn't a Managed by EverSuite
    // actual JDBC implementation does not permit us to have
    // the getInsertedKey() : then the inserted key is 0
    // consequently user has to re-select manualy the inserted record
    if ( RECORD.getKey() == 0) {
        alert("${tr.insertionDone}\r\n\r\n${tr.DueToTechnicalLimitationYouHaveToManualyReselectYourRecord}");
        var vm = getViewManager();
        vm.setView(vm.VIEW_NOPREVIEW);
    }    
    if ( RECORD.getKey() > 0) {
       RECORD.showDocs();
    }
    refreshRS();
  }
  catch(e) {
    alert(e);
  }
}


function sendAndInsert() {
  try {
    RECORD.insert(insertNewRecord, viewError);
    refreshRS();
  }
  catch(e) {
    alert(e);
  }
}  

function updateRecord(record) {
  updateWorkFlow();
  var wnd = window.parent.parent.frames['tlb'];
  if (wnd) {
    wnd.setButtonUpdate();
  }  
  record.show(Record.MODE_UPDATE, this.parent);
}

function confirmOK() {
  updateWorkFlow();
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


function insertNewRecord(record) {
  record.add(this.parent);
  refreshRS();
}

function refreshRS() {
  try {
    var RS = getRecordSet();
    var keys =null;
    //alert(RS.getAttribute("KeepKeys"));
     
    if (RS.getAttribute("KeepKeys")) {
      keys = getKeys(RS)
    }
    RS.refresh(keys);
  }
  catch (e) {};
}

function getKeys(RS) {
  var keys = RS.getKeys();
  if (!keys || keys=="'-1'" ) {
    keys='';
  }
  else {
    keys += ', ';
  } 
  var newKey = RECORD.getKey();
  if(newKey) {
    keys += newKey;
  }
  return keys;
}
