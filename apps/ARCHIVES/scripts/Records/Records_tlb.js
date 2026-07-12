var VM=null;
var VIEW_LIST = "NOPREVIEW";
var VIEW_RECORD = "NOLIST";
var DISPLAY_FIRST_RECORD = false;




function getRecordSet() {
  var rs = null;
  try {
    var frameIdent = window.parent.frames['gIdent'].frmIdents_container;
    rs = frameIdent.getRecordSet();
  }
  catch (e) {}
  return rs;
}


function getRecord() {
  var record = null;
  try {
    var frameRecord = window.parent.frames['recordView'].frames[1];
    record = frameRecord.getRecord();
  }
  catch (e) {}
  return record;
}




function getViewManager() {
  return VM;
}

function initToolBar(viewMode) {
  createVM('VM1');
  var rs = getRecordSet();
  if (rs) {
    updateModeButtons(rs);
  }
  else {
    setButtonView();
  }

  if (!viewMode) {
    viewMode = VIEW_LIST;
  }
  if (DISPLAY_FIRST_RECORD) {
    VM.setView(VIEW_RECORD);
  }
  else {
    VM.setView(viewMode);
  }
  //VM.setDefaultViewCode(VIEW_RECORD);
  focus();
}


function doOnkeyUp(e) {
    switch(e.keyCode) {
      case 38 :
        showPrevRecord();
        break;
      case 40 :
        showNextRecord();
        break;
      case 33 :
        var rs = getRecordSet();
        rs.gotoPrevPage('SHOW_FIRST_RECORD')
        break;
      case 34 :
        var rs = getRecordSet();
        rs.gotoNextPage('SHOW_FIRST_RECORD')
        break;
    }
}


function createVM(id) {
  VM=new viewManager(id);
  VM.VIEW_NOPREVIEW = "NOPREVIEW";
  VM.VIEW_ALLFRAMES = "ALLFRAMES";
  VM.VIEW_PREVIEWDOCS = "PREVIEWDOCS";
  VM.VIEW_PREVIEWRECORD = "PREVIEWRECORD";
  VM.VIEW_PREVIEWRECORDANDDOCS = "PREVIEWRECORDANDDOCS";
  VM.VIEW_ONLYRECORD = "ONLYRECORD";
  VM.VIEW_ONLYDOCS = "ONLYDOCS";
  VM.VIEW_NOLIST = "NOLIST";
  VM.BUTTON_MODE_UPDATE = document.getElementById('updateMode');
  VM.BUTTON_MODE_VIEW = document.getElementById('viewMode');

  /*var images = document.images;
  for (var i=0; i<images.length; i++) {
    var viewCode = images[i].getAttribute('csViewCode');
    if (viewCode) {
      VM.addView (viewCode);
    }
  }*/
}



function getViewID(){
  return VM.getViewID();
}

function viewManager_getHeight(VM) {
  var height = -1;
  if(document.all) {
  	height = window.parent.document.body.clientHeight;
  }
  else {
	  height = window.parent.document.body.offsetHeight;
  }
  return height;
}

function viewManager_getWidth(VM) {
  var width = -1;
  if(document.all) {
  	width = window.parent.document.body.clientWidth;
  }
  else {
	  width = window.parent.document.body.offsetWidth;
  }
  return width;
}


function viewManager_getFrame(frameId){
  var frameSet = window.parent.document;
  var frame = frameSet.getElementById(frameId);
  return frame;
}


function setRows(rows) {
  var frmIdents = VM.getFrame('frmIdents');
  if (frmIdents) {
    frmIdents.rows= rows
  }
}

function setCols(cols) {
  var frmView = VM.getFrame('frmView');
  if (frmView) {
    frmView.cols= cols
  }
}

/* ARCHIVES */
function setArchivesToolBar( valu) {
  var DOC = parent.parent.parent.parent.parent.document;
  var frmset = DOC.getElementById('frmset');
  var frmView = frmset.document.getElementById('frmtlb');
  if (frmView) {
    frmView.rows= valu;
  }
}
/* ARCHIVES */

function initView(VM) {
  switch (VM.getViewID()) {
      case VM.VIEW_NOPREVIEW:
      case VM.VIEW_ALLFRAMES:
        setRows('*,0');
        break;
      case VM.VIEW_PREVIEWDOCS:
        //setViewPreviewDoc(isManual);
        setRows(VM.getParamConfiguration (Configuration.FRMIDENTSROWS, "40%,60%"));
        setCols('0,*');
        break;
      case VM.VIEW_PREVIEWRECORD:
        //setViewPreviewDoc(isManual);
        setRows(VM.getParamConfiguration (Configuration.FRMIDENTSROWS, "40%,60%"));
        setCols('*,0');
        break;
      case VM.VIEW_PREVIEWRECORDANDDOCS:
        //setViewPreviewDoc(isManual);
        setRows(VM.getParamConfiguration (Configuration.FRMIDENTSROWS, "40%,60%"));
        setCols('50%,*');
        break;
      case VM.VIEW_ONLYRECORD:
        setRows('0,*');
        setCols('*,0');
        break;
      case VM.VIEW_ONLYDOCS:
        setViewOnlyDocs();
        break;
      case VM.VIEW_NOLIST:
        //setViewNoList();
        setRows('0,*');
        setAutoCols();
        break;
      default:
        alert("View Mode not defined");
  }
}


function setAutoCols() {
  var cols;
  cols = VM.getAttribute("VIEWCOLS");
  if (!cols) {
    cols = VM.getParamConfiguration (Configuration.FRMVIEWCOLS, "50%,50%");
  }
  setCols(cols);
}




function setViewOnlyDocs() {
  setRows('0,*');
  setCols('0,*');
}



function viewManager_doBeforeSetView(VM){
  VM.saveConfiguration();
  try {
    var RS = getRecordSet();
    if (RS && !RS.getCurrentRecord()) {
      var record = RS.getNextRecord();
      if (record) {
        record.show();
        record.showDocs();
      }
    }
  }
  catch(e){}
}


function viewManager_doAfterSetView(VM){
  initView(VM);
  updateViewButtons(VM);
/* ARCHIVES */
  if  ((VM.getViewID() == VM.VIEW_NOPREVIEW ) || (VM.getViewID() == VM.VIEW_ALLFRAMES)) {
        setArchivesToolBar( '*,83');
  }
  else {
        setArchivesToolBar( '83,*');
  }
/* ARCHIVES */
}


function updateViewButtons(VM) {
  var oldView = VM.getOldView();
  if (oldView) {
    var oldViewObj = oldView.getObj();
    var oldViewImage = oldViewObj.src;
    oldViewObj.src = oldViewImage.substr(0,(oldViewImage.length-7)) + '.gif';
  }
  var view = VM.getView();
  var viewObj = view.getObj();
  var viewImage = viewObj.src;
  viewObj.src = viewImage.substr(0,(viewImage.length-4)) + '_on.gif';
  var lbl = document.getElementById("");
}


function setModeView(){
  var checked = true;
  var record = getRecord();
  if (record) {
    checked = record.autoSave();
  }
  if (checked) {
  VM.saveConfiguration();
  var rs = getRecordSet();
  if (rs && rs.getMode() != rs.MODE_VIEW) {
    rs.setMode(rs.MODE_VIEW);
    setButtonView();
    var currentRecord = rs.getCurrentRecord();
    if(currentRecord) {
      currentRecord.show();
    }
    }
  }
}


function setModeUpdate() {
  var checked = true;
  var record = getRecord();
  if (record) {
    checked = record.autoSave();
  }
  if (checked) {
  VM.saveConfiguration();
  var rs = getRecordSet();
  if (rs && rs.getMode() != rs.MODE_UPDATE) {
    rs.setMode(rs.MODE_UPDATE);
    setButtonUpdate();
    var currentRecord = rs.getCurrentRecord();
    if(currentRecord) {
      currentRecord.show();
    }
  }
}
}




function updateModeButtons(rs) {
  if (rs) {
    switch(rs.getMode()) {
      case rs.MODE_UPDATE :
      setButtonUpdate();
      break;
      case rs.MODE_VIEW :
      setButtonView();
      break;
    }
  }
}

function setButtonUpdate() {
  var buttonUpdate = VM.BUTTON_MODE_UPDATE;
  var buttonView =   VM.BUTTON_MODE_VIEW;
  if(buttonUpdate) {
    buttonUpdate.src = 'icons/icon16/icon_pencil.png';
  }
  if (buttonView) {
    buttonView.src = 'icons/icon16/icon_document.png';
  }
}


function setButtonView() {
  var buttonUpdate = VM.BUTTON_MODE_UPDATE;
  var buttonView =   VM.BUTTON_MODE_VIEW;
  if(buttonUpdate) {
    buttonUpdate.src = 'icons/icon16/icon_pencil.png';
  }
  if (buttonView) {
    buttonView.src = 'icons/icon16/icon_document.png';
  }
}



function viewManager_setAutoView(VM, record) {
  VM.saveConfiguration();
  switch (VM.getViewCode()) {
    case VM.VIEW_NOPREVIEW:
      var width = VM.getWidth();
      var height = VM.getHeight();
      if (width < 810  && height<610) {
        VM.setView(VM.VIEW_NOLIST);
      }
      else {
        if (document.getElementById('ViewManager.VM1.ALLFRAMES') != null && document.getElementById('ViewManager.VM1.ALLFRAMES') != "") {
          VM.setView(VM.VIEW_ALLFRAMES);
        }
        else{
          VM.setView(VIEW_RECORD);
        }
      }
      break;
    case VM.VIEW_ALLFRAMES:
    case VM.VIEW_NOLIST:
      //initFrameView(record);
      break;

  }
}





function showNextRecord() {
  var checked = true;
  VM.saveConfiguration();
  var record = getRecord();
    if (record) {
    checked = record.autoSave();
  }
  if (checked) {
    var rs = getRecordSet();
    if (rs) {
      var nextRecord =  rs.getNextRecord();
      if (nextRecord) {
        VM.setAutoView(nextRecord)
        nextRecord.show();
        nextRecord.showDocs();
        nextRecord.getObj().scrollIntoView(false);
    }
    else if (rs.getCurrentRecord().getRealIndex() < rs.getCount() && rs.getSelectedCount()==0) {
      rs.gotoNextPage('SHOW_FIRST_RECORD');
    }
  }
}

}

function showPrevRecord() {
  var checked = true;
  VM.saveConfiguration();
  var record = getRecord();
  if (record) {
    checked = record.autoSave();
  }
  if (checked) {
    var rs = getRecordSet();
    if (rs) {
      var prevRecord =  rs.getPrevRecord();
      if (prevRecord) {
        VM.setAutoView(prevRecord)
        prevRecord.show();
        prevRecord.showDocs();
        prevRecord.getObj().scrollIntoView(false);
      }
      else if (rs.getCurrentRecord().getRealIndex()> rs.getFirstRecordIndex() &&  rs.getSelectedCount()==0) {
        rs.gotoPrevPage('SHOW_LAST_RECORD');
      }
  }
  }
}

function viewManager_initConfiguration(VM) {
  var configuration = new Configuration(VM);
  return configuration;
}

function resetConfiguration () {
  VM.resetConfiguration();
  initView(VM);
}

Configuration.FRMIDENTSROWS = "FRMIDENTSROWS";
Configuration.FRMVIEWCOLS = "FRMVIEWCOLS";

function Configuration(viewManager) {
  this.params = new Array();
  this.frmViewCols = null;
  this.isloaded=false;
  this.viewManager = viewManager;

  Configuration.prototype.save = function () {
    var frmIdents = viewManager.getFrame('frmIdents');
    var frmView = viewManager.getFrame('frmView');
    switch (VM.getViewCode()) {
      case VM.VIEW_ALLFRAMES:
        if (frmIdents.rows != "0,*") {
          this.params[Configuration.FRMIDENTSROWS] = frmIdents.rows;
        }
        if (frmView.cols != "*,0" && frmView.cols != "50%,50%" && frmView.cols != "*,500" && frmView.cols != "*,135" && frmView.cols != "0,*") {
          this.params[Configuration.FRMVIEWCOLS] = frmView.cols;
        }
        break;
      case VM.VIEW_PREVIEWDOCS:
      case VM.VIEW_PREVIEWRECORD:
      case VM.VIEW_PREVIEWRECORDANDDOCS:
        if (frmIdents.rows != "0,*") {
          this.params[Configuration.FRMIDENTSROWS] = frmIdents.rows;
        }
        break;
      case VM.VIEW_NOLIST:
        if (frmView.cols != "*,0" && frmView.cols != "50%,50%" && frmView.cols != "*,500" && frmView.cols != "*,135" && frmView.cols != "0,*") {
          this.params[Configuration.FRMVIEWCOLS] = frmView.cols;
        }
        break;
    }
    this.saveCookie();
    //window.status = "rows :  " +  frmIdents.rows + " cols : " +  frmView.cols;
  }

  Configuration.prototype.getParamValue = function (paramName, defaultValue) {

    this.loadCookie();
    var paramValue = this.params[paramName];
    if (!paramValue) {
      paramValue = null;
      if (defaultValue) {
        paramValue = defaultValue;
      }
    }
    return paramValue;
  }

  Configuration.prototype.reset = function () {
    this.params[Configuration.FRMVIEWCOLS] = "";
    this.params[Configuration.FRMIDENTSROWS] = "";
    this.saveCookie();
  }


  Configuration.prototype.saveCookie = function () {
    var frmIdentsRows = this.params[Configuration.FRMIDENTSROWS];
    if (frmIdentsRows) {
      document.cookie = 'CONF_FRMIDENTSROWS=' + frmIdentsRows;
    }
    var frmViewCols = this.params[Configuration.FRMVIEWCOLS];
    if (frmViewCols) {
      document.cookie = 'CONF_FRMVIEWCOLS=' + frmViewCols;
    }
  }

  Configuration.prototype.loadCookie = function () {
    if (!this.isloaded) {
      var cookies = document.cookie.split(';');
      for (var i = 0; i < cookies.length; i++) {
        var cookie = cookies[i];
        if (cookie.indexOf('CONF_FRMIDENTSROWS=') > -1) {
          var idx = cookie.indexOf('=');
          this.params[Configuration.FRMIDENTSROWS] = cookie.substr(idx + 1);
        }
        else if (cookie.indexOf('CONF_FRMVIEWCOLS=') > -1){
          var idx = cookie.indexOf('=');
          this.params[Configuration.FRMVIEWCOLS] = cookie.substr(idx + 1);
        }
      }
      this.isloaded=true;
    }
  }

}



