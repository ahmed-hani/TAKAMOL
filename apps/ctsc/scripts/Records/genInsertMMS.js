var RECORD = null;

function getViewManager() {
  var vm = null;
  var viewtlb =  findFrame('tlb');
  if (viewtlb) {
      vm = viewtlb.getViewManager();
  }
  return vm;
}

function getRecordSet() {
  var RS = null;
  try {
    var frameIdent = window.parent.frames['gIdent'];
    RS = frameIdent.getRecordSet();
    return RS;
  }
  catch(e){}
  return RS;
}


function getRecord() {
  return RECORD;
}

function doAfterLoad_Container(recordId) {
    RECORD = new Record();
    RECORD.init( recordId, Record.MODE_INSERT );

    record_initAutoComplete( RECORD );

    try {
        var firstTabLoaded = RECORD.getAttribute( 'FirstTabLoaded' );
        var tabindex = 0;
        if (firstTabLoaded.toUpperCase() == "FIRST") {
            selectFieldsGroup( 1 );
        }
        toolbarUpdateButton();
        var sMassiveInsert = RECORD.getAttribute( 'MassiveInsert' );
        var sMassiveInsertKey = RECORD.getAttribute('MassiveInsertKey');
        if (sMassiveInsert == "Enable") {
            paste(sMassiveInsertKey);
        }
    }
    catch (e) {}
}

function toolbarUpdateButton() {
    try {
      if (window.updateButton) {
          updateButton();
      }
      //deprecated
      else {
          var tlb =  window.parent.frames['frmInsert_tlb'];
          tlb.updateButton();
      }
    } catch (e) {}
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
      record.confirmModif = true;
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
	  alert(1);
    RECORD.insert(confirmOK, viewError);
    // mfd - issue m431 ->
    if(GetQueryString("TableName")=="CTS_EXT_ORGANIZATION" ){
        window.parent.parent.CloseDialog();
    }
    
    if(GetQueryString("TableName")=="CTS_GROUP"){
        window.parent.CloseDialog();
    }
 // mfd - issue m431 <-
  }
  catch(e) {
    window.parent.parent.alert(e);
  }
}
// mfd - issue m431 ->
function GetQueryString(key, default_, url) {
    if (default_ == null) default_ = "";
    key = key.replace(/[\[]/, "\\\[").replace(/[\]]/, "\\\]");
    var regex = new RegExp("[\\?&]" + key + "=([^&#]*)");
    if (url == null || url == undefined)
    {
        url = window.location.href;
    }
    var qs = regex.exec(url);
    if (qs == null)
        return default_;
    else
        return qs[1];
}
// mfd - issue m431 <-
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
        if (vm) {
            vm.setView(vm.VIEW_NOPREVIEW);
        }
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

function copy() {
    var formSave = document.forms.save;
    RECORD.copy(null, formSave)
}

function paste(key) {
    RECORD.paste(null, key);
}

function sendAndInsert() {
  try {
    RECORD.insert(insertNewRecord, viewError);
  }
  catch(e) {
    alert(e);
  }
}

function updateRecord(record) {
  record.show(Record.MODE_UPDATE, this);
  refreshRS();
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
function confirmOK() {
  var RS = getRecordSet();
  var url = 'ShowPage?UseFM=yes&Template=Records/done.htm'
  if(RS) {
    window.open('ShowPage?Template=blank', 'docsView');
    url+="&GoBack=true";
    refreshRS()
  }
  checkAddSecurityToken();
  //document.location = window.__ESSecurity.addSecurityToken(url);
		upload();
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

function insertNewRecord(record) {
  var sMassiveInsert = RECORD.getAttribute('MassiveInsert');
    if (sMassiveInsert == "Enable") {
      copy();
  }
  record.add(this);
  refreshRS();
}

function refreshRS() {
  try {
    var RS = getRecordSet();
    var keys =null;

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

