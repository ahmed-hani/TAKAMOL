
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


function verifyNumeric(event) {
  var ret = false;
  if (event == undefined) {
    event = window.event;
  }
  if (event.keyCode == 13) {
    refresh();
  }
  else if (event.keyCode == 8) {
    ret = true;
  }
  else {
    var obj = document.getElementById('input_MaxRows');
    var filter = '0123456789';
    if (obj.value == "")
      filter = '123456789';
    var charCode = -1;
    if (document.all) {
      charCode = event.keyCode;
    }
    else {
      charCode = event.charCode;
    }
    if (filter.indexOf(String.fromCharCode(charCode))>-1) {
        ret =true;
    }
  }
  return ret;
}

var SORT_DESC = "desc";
var SORT_ASC = "asc";
var RS=null;

function getRecordSet() {
  return RS;
}

function getRecord() {
  var record = null;
  try {
    var frameRecord = window.parent.parent.frames['recordView'].frames[1];
    record = frameRecord.getRecord();
  }
  catch (e) {}
  return record;
}

function getCurrentRecord() {
  return RS.getCurrentRecord();
}

function getViewManager() {
  var frame = getframeRecordsTlb();
  var ret = null;
  try {
    ret = frame.getViewManager();
  }
  catch(e) {}
  return ret;
}

function getframeRecordsTlb() {
  var frame = window.parent.frames['tlb'];
  return frame;
}
function getGidentsTlb() {
  var frame = window.parent.frames['frmIdents_tlb'];
  return frame;
}


function doAfterLoad_Container(recordSetID, doAfterOnload) {
  createRS(recordSetID);
  if( doAfterOnload == 'SHOW_FIRST_RECORD') {
    showFirstRecord();
  }
  else if( doAfterOnload == 'SHOW_LAST_RECORD') {
    showLastRecord();
  }
  else {
      //Set as current the selected record before refresh, if it's possible
      var selectionRecordCode = RS.getAttribute("SelectionRecordCode");
      if (selectionRecordCode) {
          var record = RS.find(selectionRecordCode);
          if (record) {
              //RS.setCurrentRecord(record);
          }
      }
      var updatedRecordCode = RS.getAttribute("UpdatedRecordCode");
      //Verify if record is moved to an another profile
      if (updatedRecordCode && !recordExists(updatedRecordCode)) {
          var record;
          if (confirm("${tr.DoYouWantToRedirectToNextRecord}")) {
              var recordIndex = RS.getAttribute("SelectionRecordIndex");
              if (recordIndex && recordIndex <= RS.getCount() && selectionRecordCode == updatedRecordCode) {
                  //record = RS.getRecord(recordIndex);
              }
              else {
                  record = RS.getFirstRecord();
              }
          }
          if (record) {
              showRecord(record);
          }
          else {
              var VM = IDENTS.getViewManager();
              VM.setView(VM.VIEW_NOPREVIEW);
          }
      }
  }
  var tlb=getGidentsTlb();
  if(tlb && tlb.doOnLoadIndents){
    tlb.doOnLoadIndents();
  }
  updateSelectedCount();
  highlightFromRecordSet(RS);
}


function recordExists(recordCode) {
    var exists = false;
    var url=  "GetRecords?DBName=" + RS.getDBName();
    url +=    "&TableName=" + RS.getTableName();
    url +=    "&ProfileURI=" + RS.getProfileURI();
    url +=    "&Keys=" + recordCode;

    var xmlHttp = XmlHttp.create();
    xmlHttp.open("POST", url, false);
    xmlHttp.send(null);
    var doc = xmlHttp.responseXML;
    if (doc.documentElement) {
      var elts = doc.getElementsByTagName('UniqueKeyValue');
      if (elts.length >0) {
          exists = true;
      }
    }
    return exists;
}



function createRS(recordSetID) {
  RS = new RecordSet(recordSetID);
  //A revoir par la suite (facilit� d'utilisation de l'API)
  RS.MODE_VIEW ="VIEW";
  RS.MODE_UPDATE ="UPDATE";
  var mode = RS.getMode();
  if (!mode) {
    mode = RS.MODE_VIEW;
  }
  RS.setMode(mode);
}



function checkAll(obj) {
  var checked = obj.checked;
  RS.selectAllRecords(checked);
}

function selectOneRecord(e, relIndex, selected) {
  RS.selectOneRecord(relIndex, selected);
  e.stopPropagation ? e.stopPropagation() : e.cancelBubble = true;
}

function record_doAfterSelectOneRecord(record, selected, isSelection) {
  if (isSelection) {
    var objSelectId = record.getObj().cells[1].getElementsByTagName('INPUT')[0];
    objSelectId.checked = selected;
  }
  updateSelectedCount();
}


/**
 * update interface info for selected document count.
 *
 */
function updateSelectedCount() {
    var item = document.getElementById("selectedCountInfo");
    if (item) {
        item.innerHTML = RS.getSelectedCount();
    }
}

function recordSet_doAfterSetMode(RS) {
    var mode =  RS.getMode();
    document.forms.send.RSMode.value = mode;
    if (mode == RS.MODE_VIEW) {
        var ds = getDocSet();
        //ds.setAutoView(true);
        var frame = findFrame("frmDoc");
        checkAddSecurityToken();
        frame.location = window.__ESSecurity.addSecurityToken("ShowPage?Template=blank.htm");

    }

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


function recordSet_gotoPrevPage(RS, postAction) {
  showPrevPage(postAction);
}

function recordSet_gotoNextPage(RS, postAction) {
  showNextPage(postAction);
}

function showLastRecord() {
  var lastRecordIndex = RS.getLastRecordIndex();
  showRecordFromIndex(lastRecordIndex);
}


function showRecord(record) {
    if (record) {
        RS.setCurrentRecord(record);
        record.show(null);

        var VM = IDENTS.getViewManager();
        if(VM){
            VM.setAutoView(record);
        }
        record.showDocs();
    }
}

function recordSet_doBeforeSetCurrentRecord(RS){
  var oldRecord = RS.getCurrentRecord();
  if (oldRecord) {
    var oldRecordObj = oldRecord.getObj();
    var vChildList = oldRecordObj.childNodes;
    for( var i = 0 ; i < vChildList.length ; i++){
      var vNodeName = vChildList[i].nodeName;
        if(vNodeName == "TD"){
              var cssOldClass = vChildList[i].getAttribute("csOldClass");
        vChildList[i].className = cssOldClass;
        }
    }
  }
}

function recordSet_doAfterSetCurrentRecord(RS){
  var newRecordObj = RS.getCurrentRecord().getObj();
  var vChildList = newRecordObj.childNodes;
    for( var i = 0 ; i < vChildList.length ; i++){
      var vNodeName = vChildList[i].nodeName;
        if(vNodeName == "TD"){
          vChildList[i].className = "alternation_active";
        }
        
    }
}

function onMouseOutRecord(obj) {
  if (RS) {
    var currentRecord = RS.getCurrentRecord();
    if (!currentRecord || currentRecord.getObj() != obj) {
      var vChildList = obj.childNodes;
        for( var i = 0 ; i < vChildList.length ; i++){
          var vNodeName = vChildList[i].nodeName;
            if(vNodeName == "TD"){
          var vOldStyle = vChildList[i].getAttribute("csOldClass");
                    vChildList[i].className = vOldStyle;
            }
        }
    }
  }
}

function onMouseOverRecord(obj) {
  var vTRCssClass = "alternation_over";
  if (RS) {
    var currentRecord = RS.getCurrentRecord();
    if (!currentRecord || currentRecord.getObj() != obj) {
          var vChildList = obj.childNodes;
            for( var i = 0 ; i < vChildList.length ; i++){
              var vNodeName = vChildList[i].nodeName;
                if(vNodeName == "TD"){
                    vChildList[i].className = "alternation_over";
                }
            }
    }
  }
}

function showFirstRecord() {
  var firstRecordIndex = RS.getFirstRecordIndex();
  showRecordFromIndex(firstRecordIndex);
}


//fonctions utilisant l'API viewManager


function showPrevPage(postAction) {
  var prevIndex = document.getElementById('prevLastRecIndex').value;
  if (prevIndex) {
    showPage(prevIndex, postAction);
  }
}


function showPage(lastRecNbr, postAction) {
    var formSend = document.forms.send;
    formSend.Action.value="next";
    formSend.LastRec.value=lastRecNbr;
    formSend.DoAfterOnload.value=postAction;
    persistSelection(formSend);
    sendForm();
}

function showPage(lastRecNbr, pageToDisplay, postAction) {
    var formSend = document.forms.send;
    formSend.Action.value="next";
    formSend.LastRec.value=lastRecNbr;
    formSend.DoAfterOnload.value=postAction;
    formSend.PageToDisplay.value = pageToDisplay;
    persistSelection(formSend);
    sendForm();
}

// function used when paging is disabled
// will display next or previous page, depending of action type and current page value
function displayPage(currentPage, pageAction, hasRecords) {

    
    // get the next page to display
    var pageToDisplay = 1;
    var formSend = document.forms.send;
    formSend.Action.value = pageAction;

    if (pageAction == "next") {
        //  next page to display
        pageToDisplay = currentPage + 1;

    } else {
        if (pageAction == "previous") {
            
            // previous page to display
            pageToDisplay = currentPage - 1;
        }
    }

    if (pageToDisplay <= 0) {
        pageToDisplay = 1;
    }
        
    if (pageToDisplay != currentPage && ((pageAction == "next" && hasRecords) || (pageAction == "previous") )  ) {
        
        formSend.PageToDisplay.value = pageToDisplay;
        sendForm();
    }

}

function showNextPage(postAction) {
  var nextIndex = document.getElementById('nextLastRecIndex').value;
  if (nextIndex) {
    showPage(nextIndex, postAction);
  }
}


function recordSet_sort(recordSet, orderBy) {
  var vSend = document.forms.send;
  vSend.OrderBy.value = orderBy;
  sendForm();
}

function sortOneColumn(sortField, sortType) {
    if (sortField == "") {
        RS.sort("");
    }
    else {
        RS.sort(sortField + " " + sortType);
        }
}

function refresh(keys, persist) {
  try {
    var formSend = document.forms.send;
    persist = typeof persist !== 'undefined' ? persist : true;

    var inputMaxRow = document.getElementById("input_MaxRows");
    var maxRows=inputMaxRow.value;
    if (!maxRows) {
      maxRows = '';
    }
    formSend.MaxRows.value = maxRows;
    if (persist) {
        persistSelection(formSend);
    }

    //Bug#61515
    formSend.LastRec.value = '0';

    formSend.UpdatedRecordCode.value = "";
  }
  catch (e){}
  if (keys) {
    formSend.Keys.value = keys;
  }
  sendForm();
}


function refreshRecord(record) {
    var formSend = document.forms.send;
    persistSelection(formSend);
    formSend.UpdatedRecordCode.value = record.getKey();
    sendForm();
}


function persistSelection(formSend) {
    var currentRecord = RS.getCurrentRecord();
    try {
        if (currentRecord) {
            formSend.SelectionRecordCode.value = currentRecord.getKey();
            formSend.SelectionRecordIndex.value =  currentRecord.getIndex();
        }
        formSend.MemorySelectedKeys.value =  RS.getSelectedKeys();
    }
    catch(e) {}
}

function showRecordFromIndex(relIndex, viewCode) {
  var browse =  "";
  if (RS.getContext()) {
    browse = RS.getContext().getParam("R.LIST.Browse");
  }
  if (browse != "no") {

      var checked = true;
      var record = getRecord();

      if (record) {
        checked = record.autoSave();
      }
      if (checked) {
        var recordIndex = RS.showRecord(relIndex);
        if (recordIndex) {
          var VM = IDENTS.getViewManager();
          if ( VM != null) {
            if (viewCode) {
              VM.setView(viewCode);
            }
            else {
              VM.setAutoView(recordIndex);
            }
            recordIndex.showDocs();
          }
        }
      }
  }
}

function showRecordDetail(recIndex){
    var record = RS.getRecord(recIndex)
    setDetailFramePosition();
    var contextParams = RS.getContext().getAllParamsString();
    var rURL = "GetRecords?Template=Records/gRecordDetail.htm&Code="+record.getCleanKey()+"&DBName="+record.getDBName()+"&TableName="+record.getTableName()+"&RecIndex="+recIndex+"&ContextParams="+contextParams;
    $.ajax( {
        type : 'POST',
        url : rURL,
        success : function(result) {
          $("#record_detail").html(result);
          try {
              doAfterLoadRecordDetails();
          }
          catch(e) {}
          setDetailFramePosition();
          RS.setCurrentRecordFromIndex(recIndex);
        },
        dataType : "html"
    });
}

function loadRecordFullPage( recIndex ) {
    var loadSrc = "ShowPage?Template=Records/sync_load.htm&UseFM=yes"
    $.ajax( {
        type : 'POST',
        url : loadSrc,
        success : function(result) {
          $("#recordView").html(result);
          showRecordFullPage(recIndex)
        },
        dataType : "html"
    });
}


function setDetailFramePosition(){
    $("#record_detail").css("left","50%").css("right",0);
    $("#maindiv_list").css("right","50%");
}

function closeDetailFrame(){
    $("#record_detail").animate({
       left: '100%',
       right: 0
    }, { duration: 400, queue: false });
    $("#maindiv_list").animate({
       right: '0'
    }, { duration: 400, queue: false });
}
function viewLink(e, recordId,sParentProfileURI,sServiceName) {
  var browse =  RS.getContext().getParam("R.LIST.Browse");
  if (browse != "no") {
      var checked = true;
      var record = getRecord();
      if (record) {
        checked = record.autoSave();
      }
      if (checked) {
        var linkedRecord = new Record();
        linkedRecord.init(recordId);
        var context = linkedRecord.getContext();

        var objFieldLinkCtrl = document.getElementById("Record."+recordId);
        if (objFieldLinkCtrl) {
          var sControl = objFieldLinkCtrl.getAttribute('csParentControl');
            if (sControl && sControl != "") {
              var objCtrl = new ControlLink();
              objCtrl.init(sControl);
              var sProfileURI = objCtrl.getProfileURI();
              var objContext = context;
              objContext.setParams("R.ProfileURI",sProfileURI);
              objContext.setParams("R.ProfileContext","viewLink");
          }
        }
        if (sParentProfileURI && sParentProfileURI != "") {
          context.setParams("R.ParentProfileURI",sParentProfileURI);
        }
        if (sServiceName && sServiceName != "") {
          context.setParams("R.SERVICENAME",sServiceName);
        }
        var VM = IDENTS.getViewManager();
        if (VM != null) {
            VM.setAutoView();
        }
        linkedRecord.show();
        linkedRecord.showDocs();
      }
  }
  e.stopPropagation?e.stopPropagation():e.cancelBubble = true;
}

function fDirectOpenDocument(event,dbName, tableName, key) {
    try {
        var url = 'Doc?Action=SearchFromRecord&DBName=' + dbName + '&TableName=' + tableName + "&Code=" + key;
        var xmlHttp=XmlHttp.create();
        xmlHttp.open("POST", url, false);
        xmlHttp.send(null);

        var doc = xmlHttp.responseXML;
        var URIs=doc.getElementsByTagName("URI");
        var uri=URIs.item(0).firstChild.nodeValue;
        var url = 'AisManager?Action=ViewDoc&Location=' + uri + '&TableName=' + tableName +'&DBName=' + dbName;
        window.open(url, key);
    } catch(e){};
}
    function getLinksFromDetail(e, obj, tdID) {
        var dbName =obj.getAttribute("csDBName");
        var tableName = obj.getAttribute("csTableName");
        var recordId = obj.getAttribute("csCode");
        var fieldname = obj.getAttribute("csname");
        getLinksValues(recordId, dbName, tableName, fieldname, tdID);
        e.stopPropagation ? e.stopPropagation() : (e.cancelBubble = true);
    }
    function getLinksValues(recordId, dbName, tableName, fieldname, tdID) {
        var url = "DetailsUtils?Action=GetDetails&DBName="+dbName+"&TableName="+tableName+"&Code="+recordId+"&FieldName="+fieldname+"&Mode=view";
        var xmlHttp=XmlHttp.create();
        xmlHttp.open("POST", url, false);
        xmlHttp.send(null);
        var xmlDoc = xmlHttp.responseXML;
        try{
            var detail = xmlDoc.getElementsByTagName('Detail')[0];
            if(detail) {
                var categories = detail.getAttribute("label");
                var result=xmlDoc.getElementsByTagName('Links')[0];
                if(result) {
                    var val = "";
                    var Fields = result.getElementsByTagName('Fields');
                    if(Fields.length>0) {
                        for(var j = 0; j<Fields.length; j++) { 
                            var Field = Fields[j].getElementsByTagName('Field')[0];
                            var visiblevalue = Field.getElementsByTagName('VisibleValue')[0].firstChild.nodeValue;
                            if(j<5){
                                if(j!=0){
                                    val = val + "/";
                                }
                                val = val + visiblevalue;
                            }
                            else if(j==5) {
                                val = val + " ... ";
                            }
                        }
                        document.getElementById(tdID).innerHTML = '<div>'+recordId+" "+'<b>'+categories+":"+'</b><br>'+val+'</div>';
                    }
                    else {
                        document.getElementById(tdID).innerHTML = '<div>'+recordId+'</div>';
                    }
                }
            }
        }
        catch(e) {
            alert("${tr.Error} \""+e+"\"");
        }
    }
function fDirectOpenPDFMerged(dbName, tableName, key, words) {
    try {
        var vurl = "Doc?Action=MergeFromRecord&DBName=" + dbName;
        vurl += "&TableName=" + tableName;
        vurl += "&Code=" + key;

        window.open( vurl);

    } catch(e){};
}

function checkForDoubloons(DBName,TableName) {
    var strURL=  "TableManager?Action=GetUnicityFields&DBName="+DBName+"&TableName="+TableName;
    var xmlHttp = XmlHttp.create();
    xmlHttp.open("POST", strURL, false);
    xmlHttp.send(null);
    var doc = xmlHttp.responseXML;
    if (doc && doc.documentElement) {
        var elts = doc.getElementsByTagName('Field');
        if (elts.length > 0) {
            var doubloonsContainer = document.getElementById("doubloons");
            if (doubloonsContainer != null) {
                doubloonsContainer.style.display = "block";
            }
        }
    }
}

function identModeVisualization(DBName,TableName,vMode) {
    if(vMode == "slideshow") {
        document.forms.send.Template.value = "Records/SlideShow/gIdents.htm";
    }else{
        document.forms.send.Template.value = "Records/gIdents.htm";
    }
    sendForm();
}
