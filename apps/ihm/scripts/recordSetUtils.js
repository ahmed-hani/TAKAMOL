function getCounterValue(obj, realObj) {
  executeControl(realObj?realObj:obj)
}

function fOpenFormDate(vFileHtml, obj, realObj) {
  executeControl(realObj?realObj:obj)
}

function showDir(obj, realObj) {
  executeControl(realObj?realObj:obj)
}

function fnExecScr(obj, realObj){
  executeControl(realObj?realObj:obj)
}

function showHelpPage(obj, realObj){
  executeControl(realObj?realObj:obj)
}

function ESCTS_assistant(obj, realObj){
  executeControl(realObj?realObj:obj);
}

function showList(obj, realObj){ 
  executeControl(realObj?realObj:obj)
}

function showTM(obj, realObj){
  executeControl(realObj?realObj:obj)
}

function assist(objName, objName2, realObj){
  var obj = realObj;
  if (!obj) {
    obj = document.getElementById(objName);
  }
  executeControl(obj);
}

function  onChangeField(obj) {
  var field = Field.getFromObj(obj);
  field.changeField();  
}


function executeControl(obj){
  var field = Field.getFromObj(obj);
  field.assist();  
}

function checkSize(obj) {
  var field = Field.getFromObj(obj);
  field.checkSize();
}

var CURRENTFIELD = null;

function field_setCurrent(field) {
  CURRENTFIELD = field;
}

function getCurrentField() {
  return CURRENTFIELD;
}



function genericOnkeyup(e) {
    var ret =true;
    var n = false;
    var obj = e.srcElement;
    if (!obj) {
      n = true;
      obj = e.target;
    }
    if (e.keyCode ==27) {
      closeAssistant();
    }
    if (e.keyCode !=9 && e.keyCode == 113) {
      var field = Field.getFromObj(obj);
      field.help(obj);
    }
}

function getSelectedKeys(RS) {
  var keys = RS.getSelectedKeys();
  if (!keys) {
    throw "${tr.YouMustSelectAtLeastOneRecord}"
  }
  return keys;

}


function recordSet_getFromId(rsId) {
  return getRecordSet(rsId);
}

function record_getFromId(recordId) {
  return getRecord(recordId);
}





//FONCTIONS A REVOIR CAR NON DECONNECTEES DE L'INTERFACE
function isLabel(elt) {
  var isALabel = false;
  if (elt) {
    var id  = elt.id;
    if (id) {
      var idLength = id.length;
      if (idLength >4) {
        if (id.substr(idLength-4, 4) == "_lbl" ) {
          isALabel = true;
        }
      }
    }
  }
  return isALabel;
}


function field_setError(field, toggle) {
  var fieldObj = field.getObj();
  
  var obj = field.getAssistObj();
  
  field.getRealObj().style.backgroundColor= toggle?"#FF0000":"";
  obj.style.backgroundColor= toggle?"#FF0000":"";
  
  
  if (toggle) {
    if (obj.readOnly) {
    document.body.focus();
    }
    else {
  	  obj.focus();
    }
  }
}        
        


function record_copy(record, form, saveForm)
{
  if (saveForm) {
    var container = '';
    for (var i = 0; i < form.elements.length; i++) {
      var element = form.elements[i];
      var fieldName = element.getAttribute('csFieldName');
      var attCsCopy = element.getAttribute('csCopy');
      if (isLabel(element)) {
        container += element.id + ':' + escape(element.value) + '?';
      }
      if (fieldName) {
        if ((( attCsCopy == 'yes' || attCsCopy == 'ifNotEmpty' ) && element.value != '') || 
            ((attCsCopy != 'unchecked' || attCsCopy == 'yes' ) && element.value == '') ||
            (attCsCopy == undefined) ) {
                container += fieldName + ':' + escape(element.value) + '?';
        }
      }
    }
    saveForm.AttName.value = record.getDBName() + '_'  + record.getDBTable() ;
    saveForm.AttValue.value = container;
    saveForm.submit();
  }
}

function record_paste(record, form)
{
  var key = record.getDBName() + '_'  + record.getDBTable();
  var url = 'GetAttribute?Template=Paste&Name=' + key + '&Split=yes';
  var xmlHttp = XmlHttp.create();
  var vals = new Array();

  xmlHttp.open('POST', url, false);
  xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
  xmlHttp.setRequestHeader('charset', 'UTF-8');
  xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
  xmlHttp.send('');
  var container = xmlHttp.responseText;
  var i=0, pos = 0, idx = 0;
  while((idx = container.indexOf('?',pos)) != -1)
  {
    var field = container.substring(pos,idx);
    vals[i++] = field;
    pos = idx+1;
  }

  for (var i = 0; i < vals.length; i++) {
    var field = vals[i];
    var p = field.indexOf(':');
    if (p != -1) {
      var fieldName = field.substr(0, p);
      var fieldValue = unescape(field.substr(p+1));
      
      try {
          var element = form.elements[fieldName];
          var attCsPaste = form.elements[fieldName].getAttribute('csPaste');
          var isALabel = isLabel(element);
          if (attCsPaste != 'no' || attCsPaste == undefined  ) {
              if (( attCsPaste == undefined ) || (attCsPaste == 'yes' ) ||
                  (attCsPaste == 'ifEmpty' && element.value == '' ) ||
                  (attCsPaste == 'ifNotEmpty' && element.value != '' )) {
                      element.value = fieldValue;
                      if (!isALabel) {
                        element.setAttribute('csChanged', 'true');
                      }
              }
              else if (attCsPaste == 'add' ) {
                element.value += fieldValue;
                if (!isALabel) {
                  element.setAttribute('csChanged', 'true');
                }
                if (element.getAttribute("type") == "checkbox") {
                   if (element.value == "1") {
                      element.checked = true;
                   }
                   else {
                      element.checked = false;
                   }
                }                  
              }
          }
      }
      catch (e) {}
    }
  }
}
//FIN FONCTIONS A REVOIR


//recordSet functions





function recordSet_deleteRecords(RS) {
  try {
    var keys = getSelectedKeys(RS);
    if (confirm ("Voulez-vous vraiment supprimer le(s) enregistrement(s) selectionn?(s)")) {

        var record = getRecord();
        if (record) {
            key = record.getKey();
            if (key) {
                var selected_recs = RS.getSelectedRecords();
                for (i=0; i < selected_recs.length ; i++) {
                    rec = selected_recs[i];
                    if (rec.getKey() == key) {
                        // The record to be deleted is displayed in the bottom view, so close the bottom view
                        vm = getViewManager();
                        vm.setView(vm.VIEW_NOPREVIEW);
                        break;
                    }
                }
            }
        }

        dbName    = RS.getDBName();
  		tableName = RS.getTableName();
  		var formDelete = document.forms.deleteRecord;
  		if (formDelete != undefined) {
    		formDelete.action= "Delete";
        formDelete.Code.value = keys;
        formDelete.redirect.value = "ShowPage?Template=Records/gIdents_tlbRedirect.htm";
        formDelete.submit();
      }
      else {
    		window.open(
    		   'Delete'
    		   +'?DBName='     + dbName
    		   +'&TableName='  + tableName
    		   +'&Code='       + keys
           +'&redirect=ShowPage?Template=Records/gIdents_tlbRedirect.htm',  'frmIdents_messsages') ;
      }
  	}
  }
  catch(e) {
    alert(e);
  }
}

function recordSet_refresh(RS, keys) {
  refresh(keys);
}




function recordSet_addRecord(RS) {
  addRecordWithParams(RS.getDBName(), RS.getTableName(), RS.getContext()); 
}




function recordSet_publish (RS) {
  try {
    var keys = getSelectedKeys(RS);
    publishWithParams (RS.getDBName(), RS.getDBTable(), RS.getTableName(), keys, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}
  
function recordSet_docReport (RS) {
  try {
    var keys = getSelectedKeys(RS);
    docReportWithParams (RS.getDBName(), RS.getDBTable(), RS.getTableName(), keys, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}

function recordSet_printOMS (recordSet) {
  try {
    var keys = getSelectedKeys(recordSet);
    var url = "omsManager?Action=GetListMapFromTable&DBName="
    url += recordSet.getDBName() + "&TableName=" + recordSet.getTableName()
    url += "&Keys=" + keys;
    url += "&Template=Records/oms/preview.htm";
    openPopup(url);
  }
  catch(e) {
    alert(e);
  }
}

function recordSet_sendMail (RS) {
  try {
    var keys = getSelectedKeys(RS);
    sendMailWithParams(RS.getDBName(), RS.getDBTable(), keys, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}  
  


function recordSet_addToBasket(RS, basketName) {
  try {
    var keys = getSelectedKeys(RS);
    addToBasketWithParams(RS.getDBName(), RS.getTableName(), keys, basketName, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}


function recordSet_doOnChangeTable (RS, record) {
  //alert("recordSet_doOnChangeTable : " + record.getTableName());
  var xmlHttp = XmlHttp.create();
  var url = "Right?Service=core&Command=get&RightName=DO_UPDATEPERM&DBName="+record.getDBName();
  url += "&TableName=" + record.getTableName(); 
  xmlHttp.open("POST", url, false);
  xmlHttp.setRequestHeader('charset', 'UTF-8');
  xmlHttp.send(null);
  var updateperm = false
  var doc = xmlHttp.responseXML;
  if (doc.documentElement) {
    var elts = doc.getElementsByTagName('DO_UPDATEPERM');
    if (elts.length >0) {
      updateperm =elts.item(0).firstChild.nodeValue;
      if (updateperm == "true") {
        updateperm = true;
      }
    }
  }
   
  RS.modeEnable(RS.MODE_UPDATE, updateperm);
} 

function recordSet_modeEnable(RS, mode, state) {
  var frame = getframeRecordsTlb();
  frame.modeEnable(RS, mode, state);
};



//record functions

function getTemplate(record) {
  var template = 'Records/frmRecord.htm';
    mode = record.getMode();
  if (mode && mode == Record.MODE_UPDATE) {
      template = 'Records/frmUpdate.htm';
  }
  return template;
}


function record_upload(record)
{
  var url = 'ShowPage?UseFM=yes&Template=Records/upload.htm&DBName=' + record.getDBName() + '&TableName='
  url += record.getTableName() +'&DBTable='+ record.getDBTable() + '&UniqueKeyValue=' + record.getKey();
  var context = record.getContext();
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  window.open(url, 'frmDoc');
}


function record_scan(record)
{
  var url = 'GetRecords?Template=DMS/DMSNum&ViewAllowEdit=False&DBName=' + record.getDBName();
  url += '&TableName=' + record.getTableName() +'&DBTable='+ record.getDBTable() + '&UniqueKeyValue=' + record.getKey();
  var context = record.getContext();
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  window.open(url, 'frmDoc');
}

function record_annot(record) {
  var url = 'Exec?Template=Records/annotations&DataFlow=ras/List.dfl&URI=esdb:///' + record.getDBName()
           + '/' + record.getDBTable() + '/' + record.getCleanKey();
  var context = record.getContext();
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  //alert(url);
  openPopup(url, 'docsView');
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




function record_show(record, mode, target) {
  if (record) {
    record.setMode(mode);
    var url = 'ShowPage?UseFM=yes&DBName=' + record.getDBName() + '&TableName=' + record.getTableName();
    url += '&Code=' + record.getKey() + '&Template=' + getTemplate(record);
    url += '&IsUKFieldAlpha=' + record.isUkFieldAlpha();
    var recordSet = record.getRecordSet();
    if (recordSet) {
      url += '&BasketType=' + recordSet.getAttribute("BasketType", true);
    }
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    if (target) {
    	checkAddSecurityToken();
        target.location=window.__ESSecurity.addSecurityToken(url); 
    }
    else {
      window.open(url, 'recordView');
    }
  }
}

function record_add(record, target) {
  addRecordWithParams(record.getDBName(), record.getTableName(), record.getContext(), target)
}

function record_showDocs(record) {
  if (record && !record.isUkFieldAlpha()) {
    var url = "ShowPage?UseFM=yes&HideToolBar=yes&DBName="+ record.getDBName();
    url +="&TableName=" + record.getTableName() + "&Code=" + record.getKey();
    url+="&Template=" + getTemplateDocs(record);
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    window.open(url, 'docsView');
  }
}

function getTemplateDocs(record) {
    var template = "Records/frmDocs.htm";
    var thumbnails = record.getAttribute("ViewThumbnails");
    if (thumbnails && thumbnails == "no") {
      template = "Records/docs/noThumbnails/frmDocs.htm";
    }
    return template;
}

function record_publish (record) {
  var key = record.getKey();
  publishWithParams (record.getDBName(), record.getDBTable(), record.getTableName(), record.getKey(), record.getContext());
}
  
function record_docReport (record) {
  var keys = record.getKey();
  docReportWithParams (record.getDBName(), record.getDBTable(), record.getTableName(), record.getKey(), record.getContext());
}
  
  
function record_sendMail (record) {
  sendMailWithParams(record.getDBName(), record.getDBTable(), record.getKey(), record.getContext());
}
  
function record_addToBasket(record, basketName) {
  addToBasketWithParams(record.getDBName(), record.getTableName(), record.getKey(), basketName, record.getContext());
}

function record_showVersion(record, target) {

    var url = 'ShowPage?UseFM=yes&DBName=' + record.getDBName() + '&TableName=' + record.getTableName();
    url += '&Code=' + record.getKey() + '&Template=vRecordFrm.htm';
    
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    url+='&Mode=' + record.getMode();
    checkAddSecurityToken();
    target.location=window.__ESSecurity.addSecurityToken(url); 
}







function publishWithParams (dbName, dbTable, tableName, keys, context) {
  var url = 'GetRecords?Template=Publish/PublishSearch.htm&DBName=' + dbName;
  url += '&DBTable='+ dbTable + '&TBName=' + tableName + '&KeysToPublish=' + keys;
  //alert(url);
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  openPopup(url);
}

function docReportWithParams (dbName, dbTable, tableName, keys, context) {
  var url = 'Doc?Action=SearchFromRecord&DBName=' + dbName + '&TableName=' + tableName;
  url += '&Template=Records/printPreview.htm&Keys=' + keys;
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  openPopup(url);
}

function sendMailWithParams(dbName, tableName, keys, context, urlJoin, to, subject) {
  var url;
  
  url  = "GetRecords?Template=net/send_mail";
  url += "&DBName="    + dbName 
  url += "&TableName=" + tableName;
  url += "&Data="      + keys;
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  if (urlJoin){
    url += '&urllist=' + escape(urlJoin);
  }
  if (urlJoin){
    url += '&to=' + to;
  }
  if (urlJoin){
    url += '&subject=' + subject;
  }
  openPopup(url);
}  


function addToBasketWithParams(dbName, tableName, keys, basketName, context) {
	var url = "BSKUtilities?BSKService=MngObj"
		+ "&Command=putKeys"
		+ "&XML=false"
		+ "&DBName="+dbName
		+ "&TBName="+tableName
		+ "&BskCode="+basketName
		+ "&Keys="+keys;
	if (context) {
		url += '&ContextParams=' + escape(context.getAllParamsString());
	}
	openPopup(url);
}

function addRecordWithParams(dbName, tableName, context, target) {
  var url = 'GetForm?Template=Records/frmInsert&DBName=' + dbName;
  url += '&TableName=' + tableName;
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  if (target) {
	  checkAddSecurityToken();
	    target.location = window.__ESSecurity.addSecurityToken(url);
  }
  else {
    window.open(url, 'recordView');
  }
  window.open('ShowPage?Template=blank', 'docsView');    
}


function openPopup (url) {
  var features = 'width=800, height=500, left=' + (screen.width - 800)/2;
  features += ', top=' + (screen.height - 500)/2 + ',resizable=1,scrollbars=1';
  window.open(url, '_blank', features);
}
