var RS      = null;
var RECORD  = null;

function REC_doOnload(mode) {
  RECORD = new Record();
  RECORD.init('R1', mode);
}

function getRecordSet() {
  var frameIdent  = null;
  var ResultSet   = null;

  try {
    if (RS != null) {
      ResultSet = RS;
    } else {
      frameIdent = window.parent.frames['gIdent'].frmIdents_container;
      ResultSet = frameIdent.getRecordSet();
    }
  } catch(e) {}

  return ResultSet;
}

function sendAndUpdate(mode) {
  try {
    if (mode && mode == Record.MODE_UPDATE) {
      record_update(updateRecord, viewError);
    } else {
      record_insert(updateRecord, viewError);
      refreshRS();
    }
  } catch(e) {
    alert(e);
  }
}

function updateRecord(record) {
  RS = getRecordSet();

  RS.setMode(Record.MODE_UPDATE);
  record.show(Record.MODE_UPDATE);
}

function viewError(vStr) {
  var vMsgDiv = document.getElementById('MsgDiv');
  vMsgDiv.innerHTML = '';
  vMsgDiv.style.display = 'none';

  vMsgDiv.innerHTML = vStr;
  vMsgDiv.style.display = '';
}

/******************************************************************************/
/******************************************************************************/
/*        LIST FUNCTIONS                                                      */
/******************************************************************************/
/******************************************************************************/

function doOnload(recordSetID, doAfterOnload) {
  createRS(recordSetID);
  if(doAfterOnload == 'SHOW_FIRST_RECORD') {
    showFirstRecord();
  }
  if(doAfterOnload == 'SHOW_LAST_RECORD') {
    showLastRecord();
  }
}

function createRS(recordSetID) {
  RS = new RecordSet(recordSetID);
  //A revoir par la suite (facilité d'utilisation de l'API)
  RS.MODE_VIEW ="VIEW";
  RS.MODE_UPDATE ="UPDATE";
  RS.MODE_REFERENTIAL ="REFERENTIAL";
  var mode = RS.getMode()
  if (!mode) {
    mode = RS.MODE_VIEW;
  }
  RS.setMode(mode);
}

function checkAll(obj) {
  var checked = obj.checked;
  RS.selectAllRecords(checked);
}

function selectOneRecord(event, relIndex, selected) {
  RS.selectOneRecord(relIndex, selected);
  fStopPropagation(event);
}

function getSelectedKeys(RS) {
  var keys = RS.getSelectedKeys();
  if (!keys) {
    throw "ATTENTION : Vous devez selectionner au moins un réferentiel";
  }
  return keys;
}

function showRecordFromIndex(relIndex) {
  var record = RS.showRecord(relIndex);
  if (record) {
    var VM = getViewManager();
    VM.setAutoView(record);
  }
}  

function addRecord() {
  RS = getRecordSet();
  VM = getViewManager();
  var viewCode = VM.getViewCode();
  if (viewCode == VM.VIEW_NOPREVIEW) {
    var width = VM.getWidth();
    var height = VM.getHeight();
    if (width < 800 && height<600) {
      VM.setView(VM.VIEW_ONLYRECORD);
    }
    else {
      VM.setView(VM.VIEW_PREVIEWRECORD)
    }
  }
  else 
    VM.setView(VM.VIEW_PREVIEWRECORD)
  RS.addRecord();
}

function deleteRecords() {
  RS = getRecordSet();
  RS.deleteRecords();
  RS.refresh(null);
}

function refreshRS() {
  var RS = getRecordSet();

  RS.refresh(null);
}

function getViewManager() {
  var frame = getframeRecordsTlb();
  return frame.getViewManager();
}

function getframeRecordsTlb() {
  var frame = window.parent.parent.frames['tlb'];
  if (!frame)
    frame = window.parent.parent.parent.frames['tlb'];
  return frame;
}

/******************************************************************************/
/******************************************************************************/
/*        RecordSet functions                                                 */
/******************************************************************************/
/******************************************************************************/

function recordSet_doAfterSetMode(RS) {
  document.forms.send.RSMode.value = RS.getMode();
  var frameVM = getframeRecordsTlb();
  frameVM.updateModeButtons(RS);
}

function recordSet_refresh(RS, keys) {
  var formSend = document.forms.send;
  formSend.submit();
}

function recordSet_addRecord(RS) {
  var prefix = RS.getObj().getAttribute("csTemplatePrefix");
  if (prefix == undefined) prefix = "";
  var template  = prefix + '/cats/add.htm';
  var sUrl      = "CategoSrv?";
  sUrl += "Template=" + template;
  window.open(sUrl, 'recordView');
}

function recordSet_deleteRecords(RS) {
  try {
    var keys = getSelectedKeys(RS);
    var sKeys = splitString(keys,",");


    if (confirm ("Voulez-vous vraiment supprimer le(s) categorizer(s) selectionné(s)")) {
      var cnt = 0;
      for(var i=0;i<sKeys.length;i++) {
        var sURL = "";
        sURL  = "CategoSrv?";
        sURL += "Action=Delete";
        sURL += "&Uri="+sKeys[i];
    		if (fSendXmlHttp(sURL)) {
          cnt += 1;
        }
      }
      if (cnt != sKeys.length) {
        alert("Seul(s) "+cnt+" référentiel(s) ont été supprimés sur les "+sKeys.length+" sélectionnés.");
      }
  	}
  } catch(e) {
    alert(e);
  }
}


/******************************************************************************/
/******************************************************************************/
/*        Record functions                                                    */
/******************************************************************************/
/******************************************************************************/

function record_show(record, mode) {
  if (record) {
    record.setMode(mode);
    var sUrl = "CategoSrv?";
    sUrl += "Action=Edit";
    sUrl += "&Uri="+record.getKey();
    sUrl += "&Template="+getTemplate(record);
    window.open(sUrl, 'recordView');
  }
}

function record_insert(fOK,fKO) {
  var sURL = "";
  var sRet = "";

  sURL  = "CategoSrv?Action=Add";
  sURL += "&Name="+document.getElementById("Name").value;
  sURL += "&Uri="+document.getElementById("Uri").value;
  sURL += "&LingAnalyser="+document.getElementById("LingAnalyser").value;
  sURL += "&OrderedCats="+document.getElementById("OrderedCats").checked;
  sURL += "&XmlValidTags="+document.getElementById("XmlValidTags").value;

  sRet = fSendXmlHttp(sURL);
  fCheckAnswer(sRet,fOK,fKO);
}

function record_update(fOK,fKO) {
  var sURL = "";
  var sRet = "";

  sURL  = "CategoSrv?Action=Modif";
  sURL += "&Uri="+RECORD.getKey();
  sURL += "&Name="+document.getElementById("Name").value;
//  sURL += "&Uri="+document.getElementById("Uri").value;
  sURL += "&OrderedCats="+document.getElementById("OrderedCats").checked;
  sURL += "&XmlValidTags="+document.getElementById("XmlValidTags").value;

  sRet = fSendXmlHttp(sURL);
  fCheckAnswer(sRet,fOK,fKO);
}

function record_doAfterSelectOneRecord(record, selected, isSelection) {
  if (isSelection) {
    var objSelectId = record.getObj().cells[0].getElementsByTagName('INPUT')[0];
    objSelectId.checked = selected;
  }
}

/******************************************************************************/
/******************************************************************************/
/******************************************************************************/
/******************************************************************************/

function fSendXmlHttp(sURL, sData, bAsync) {
  var sRet = "";
  if (bAsync == null) bAsync = false;
  var xmlHttp = XmlHttp.create();
  xmlHttp.open("POST", sURL, bAsync);
  xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
  xmlHttp.setRequestHeader('charset','ISO-8859-1');
  xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
  xmlHttp.send(sData);
  if (!bAsync) sRet = xmlHttp.responseText;
  return sRet;
}

function fGetXmlDoc(sStr) {
  var xmlDoc  = XmlDocument.create();
  var eRoot   = null;

  xmlDoc.loadXML(sStr);
  if (xmlDoc.documentElement != null) eRoot = xmlDoc.documentElement;

  return eRoot;
}

function fCheckAnswer(sTxt,fOK,fKO) {
  var bRet = false;

  if (sTxt.indexOf("<Error>") == -1) {
    try {
      bRet = true;
      try {
        var xml   = fGetXmlDoc(sTxt);
        var flds = xml.firstChild.firstChild.childNodes;
        for(var i=0;i<flds.length;i++) {
          if (flds[i].tagName == "Uri") {
            RECORD.setKey(flds[i].text);
            break;
          }
        }
      } catch (e) {}
      fOK(RECORD);
    } catch (e) {}
  } else {
    try {
      var sError = "";
      try {
        var xml   = fGetXmlDoc(sTxt);
        sError  = xml.firstChild.firstChild.text;
      } catch (e) {}
      fKO(sError);
    } catch (e) {}
  }
  return bRet;
}

function getTemplate(record) {
  RS = getRecordSet();

  var prefix = RS.getObj().getAttribute("csTemplatePrefix");
  if (prefix == undefined) prefix = "";

  var template = "";
  var mode = record.getMode();
  switch(mode) {
    case RS.MODE_UPDATE:
      template = prefix + "/cats/update.htm";
      break;
    case RS.MODE_REFERENTIAL:
      template = prefix + "/refs/frmRefs.htm";
      break;
    default:
      template = prefix + "/cats/view.htm";
      break;
  }
  return template;
}

function splitString(sStr, car) {
  var sItems = new Array();
  var iPos = 0;
  var iIdx = -1;

  while((iIdx=sStr.indexOf(car,iPos)) != -1) {
    sItems[sItems.length] = sStr.substring(iPos,iIdx).replace(/(^\s+|\s+$)/g,"");
    iPos = iIdx + 1;
  }
  sItems[sItems.length] = sStr.substring(iPos).replace(/(^\s+|\s+$)/g,"");

  return sItems;
}

function fStopPropagation(event) {
  if (event == undefined) event = window.event;
  if ( event.stopPropagation ? event.stopPropagation() : event.cancelBubble = true );
}

function recordSet_doBeforeSetCurrentRecord(RS){
  var oldRecord = RS.getCurrentRecord();
  if (oldRecord) {
    var oldRecordObj = oldRecord.getObj();
    setOldClass(oldRecordObj);
  }
}  
  
function recordSet_doAfterSetCurrentRecord(RS){
  var newRecordObj = RS.getCurrentRecord().getObj();
  setClass(newRecordObj, 'gIdent_selected');
}

function setClass(obj, className) {
  var oldClassName = obj.getAttribute('csOldClass');
  if (oldClassName == null) {
    obj.setAttribute('csOldClass', obj.className);
  }
  obj.className = className;
}

function setOldClass(obj) {
  obj.className = obj.getAttribute('csOldClass');
}

function onMouseOutRecord(obj) {
  var currentRecord = RS.getCurrentRecord();
  if (!currentRecord || currentRecord.getObj() != obj) {
    setOldClass(obj);
  }
}

function onMouseOverRecord(obj) {
  var currentRecord = RS.getCurrentRecord();
  if (!currentRecord || currentRecord.getObj() != obj) {
    setClass(obj, "gIdent_rollOver");
  }
}
