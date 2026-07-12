var VM=null;
var VIEW_LIST = "NOPREVIEW";
var VIEW_RECORD = "NOLIST";
var DISPLAY_FIRST_RECORD = false;


function getRecordSet() {
  var frameIdent = window.parent.frames['gIdent'].frmIdents_container;
  var RS = frameIdent.getRecordSet();
  return RS;
}

function getViewManager() {
  return VM;
}

function initToolBar(viewMode) {
  try {
    var RS = getRecordSet();
    updateModeButtons(RS);
  }
  catch(e) {setButtonDefault();}
  createVM('VM1');
  if (!viewMode) {
    viewMode = VIEW_LIST;
  }
  if (DISPLAY_FIRST_RECORD) {
    VM.setView(VIEW_RECORD);
  }
  else {
    VM.setView(viewMode);
  }
}

function createVM(id) {
  VM=new viewManager(id);
  VM.VIEW_NOPREVIEW = "NOPREVIEW";
  VM.VIEW_ALLFRAMES = "ALLFRAMES";
  VM.VIEW_PREVIEWDOCS = "PREVIEWDOCS";
  VM.VIEW_PREVIEWRECORD = "PREVIEWRECORD";
  VM.VIEW_ONLYRECORD = "ONLYRECORD";
  VM.VIEW_ONLYDOCS = "ONLYDOCS";
  VM.VIEW_NOLIST = "NOLIST";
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



function initFrameView(record) {
  var frmView = VM.getFrame('frmView');
  if (!record) {  
    try {
      var RS = getRecordSet();
      record = RS.getCurrentRecord();
    }
    catch(e){}
  }
  if (record && record.getDocCount() > 0) {
    frmView.cols = '*,135';
  }
  else {
    frmView.cols = '*,0';
  }
}



function initView(VM) {
  var frmIdents = VM.getFrame('frmIdents');
  var frmView = VM.getFrame('frmView');
  switch (VM.getViewID()) {
      case VM.VIEW_NOPREVIEW:
        frmIdents.rows = '*,0';
        break;   
      case VM.VIEW_ALLFRAMES:
        frmIdents.rows = VM.getParamConfiguration (Configuration.FRMIDENTSROWS, "40%,60%");
        initFrameView();
        break;
      case VM.VIEW_PREVIEWDOCS:
        //setViewPreviewDoc(isManual);
        frmIdents.rows = VM.getParamConfiguration (Configuration.FRMIDENTSROWS, "40%,60%");
        frmView.cols = '0,*';
        break;   
      case VM.VIEW_PREVIEWRECORD:
        //setViewPreviewDoc(isManual);
        frmIdents.rows = VM.getParamConfiguration (Configuration.FRMIDENTSROWS, "40%,60%");
        frmView.cols = '*,0';
        break;   
      case VM.VIEW_ONLYRECORD:
        frmIdents.rows = "0,*";
        frmView.cols = '*,0';
        break;  
      case VM.VIEW_ONLYDOCS:
        frmIdents.rows = "0,*";
        frmView.cols = '0,*';
        break;   
      case VM.VIEW_NOLIST:
        //setViewNoList();
        frmIdents.rows = "0,*";
        initFrameView();
        break;
      default:
        alert("View Mode not defined");
  }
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
}     

function updateViewButtons(VM) {
  var oldView = VM.getOldView();
  if (oldView) {
    var oldViewObj = oldView.getObj();
    oldViewObj.setAttribute("style","opacity:0.5;cursor:pointer;");
    /*
    var oldViewImage = oldViewObj.src;
    oldViewObj.src = oldViewImage.substr(0,(oldViewImage.length-7)) + '.gif';
    */
  }  
  var view = VM.getView();
  var viewObj = view.getObj();
  viewObj.setAttribute("style","opacity:1;cursor:default;");
  /*
  var viewImage = viewObj.src;
  viewObj.src = viewImage.substr(0,(viewImage.length-4)) + '_on.gif';
  */  
}

function modeEnable(RS, mode, state) {
  var tr = document.getElementById('updateMode.TR');
  var styleDisplay = tr.style.display;
  if (state == true) {
    if(styleDisplay == "none") {
      tr.style.display ="";
    }
  }  
  else if(styleDisplay == ""){
    tr.style.display="none";
    setModeView();
  }
}




function viewManager_setAutoView(VM, record) {
  VM.saveConfiguration();
  initView(VM);
  switch (VM.getViewCode()) {
    case VM.VIEW_NOPREVIEW:
      var width = VM.getWidth();
      var height = VM.getHeight();
      if (width < 810  && height<610) {
        VM.setView(VM.VIEW_ONLYRECORD);
      }
      else {
        VM.setView(VM.VIEW_PREVIEWRECORD);
      }
      break;   
    case VM.VIEW_ALLFRAMES:
    case VM.VIEW_NOLIST:
      initFrameView(record);
      break;
    case VM.VIEW_PREVIEWDOCS:
    case VM.VIEW_ONLYDOCS:
      if (record && record.getDocCount() == 0) {
        var frmView = VM.getFrame('frmView');
        frmView.cols = '*,0';
      }
      break;
  }
}  
  
  



function showNextRecord() {
  VM.saveConfiguration();
  var RS = null;
  try {
   RS = getRecordSet();
  }
  catch (e) {}
   
  var record =  RS.getNextRecord();
  if (record) {
    VM.setAutoView(record) 
    record.show();
    record.showDocs();
    record.getObj().scrollIntoView(false);
  }
  else if (RS.getCurrentRecord().getRealIndex() < RS.getCount() && RS.getSelectedCount()==0) {
    RS.gotoNextPage('SHOW_FIRST_RECORD');
  }
}
  

  
function showPrevRecord() {
  VM.saveConfiguration();
  var RS = null;
  try {
   RS = getRecordSet();
  }
  catch (e) {}
  var record =  RS.getPrevRecord();
  if (record) {
    VM.setAutoView(record) 
    record.show();
    record.showDocs();
    record.getObj().scrollIntoView(false);
  }
  
  else if (RS.getCurrentRecord().getRealIndex()> RS.getFirstRecordIndex() &&  RS.getSelectedCount()==0) {
    RS.gotoPrevPage('SHOW_LAST_RECORD');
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
    var frmIdents = this.viewManager.getFrame('frmIdents');
    var frmView = this.viewManager.getFrame('frmView');
    switch (VM.getViewCode()) {
      case VM.VIEW_ALLFRAMES:
        if (frmIdents.rows != "0,*") {
          this.params[Configuration.FRMIDENTSROWS] = frmIdents.rows;
        }
        if (frmView.cols != "*,0" && frmView.cols != "*,500" && frmView.cols != "*,135" && frmView.cols != "0,*") {
          this.params[Configuration.FRMVIEWCOLS] = frmView.cols;
        }
        break;
      case VM.VIEW_PREVIEWDOCS:
      case VM.VIEW_PREVIEWRECORD:
        if (frmIdents.rows != "0,*") {
          this.params[Configuration.FRMIDENTSROWS] = frmIdents.rows;
        }
        break;   
      case VM.VIEW_NOLIST:
        if (frmView.cols != "*,0" && frmView.cols != "*,500" && frmView.cols != "*,135" && frmView.cols != "0,*") {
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


function setMode(sMode){
  VM.saveConfiguration();
  switch (VM.getViewCode()) {
    case VM.VIEW_PREVIEWDOCS:
    case VM.VIEW_ONLYDOCS:
        var frmView = VM.getFrame('frmView');
        frmView.cols = '*,0';
      break;
    default: 
      initView(VM);
      break;
  }
  var RS = getRecordSet();
  var currentRecord = RS.getCurrentRecord();
  if (RS.getMode() != sMode) {
      RS.setMode(sMode);
      updateModeButtons(RS);
      if (currentRecord) {
        currentRecord.show();
      }
  }
}

function updateModeButtons(RS) {
  switch (RS.getMode()) {
    case RS.MODE_UPDATE:
      document.getElementById('viewMode').setAttribute("style","opacity:0.5;cursor:pointer;");//src = 'icons/icon16/doc_off.gif';
      document.getElementById('updateMode').setAttribute("style","opacity:1;cursor:default;");//src = 'icons/icon16/doc_write__on.gif';
      document.getElementById('refsMode').setAttribute("style","opacity:0.5;cursor:pointer;");//src = 'icons/icon16/doc_refer_off.gif';
      break;
    case RS.MODE_REFERENTIAL:
      document.getElementById('viewMode').setAttribute("style","opacity:0.5;cursor:pointer;");//src = 'icons/icon16/doc_off.gif';
      document.getElementById('updateMode').setAttribute("style","opacity:0.5;cursor:pointer;");//src = 'icons/icon16/doc_write_off.gif';
      document.getElementById('refsMode').setAttribute("style","opacity:1;cursor:default;");//src = 'icons/icon16/doc_refer__on.gif';
      break;
    default:
      setButtonDefault();
      break;
  }  
}

function setButtonDefault() {
    document.getElementById('viewMode').setAttribute("style","opacity:1;cursor:default;");//src = 'icons/icon16/doc__on.gif';
    document.getElementById('updateMode').setAttribute("style","opacity:0.5;cursor:pointer;");//src = 'icons/icon16/doc_write_off.gif';
    document.getElementById('refsMode').setAttribute("style","opacity:0.5;cursor:pointer;");//src = 'icons/icon16/doc_refer_off.gif';
}

