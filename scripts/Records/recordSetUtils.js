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

function hasVersionManagement(dbname, dbtable) {
    var bret = true;
    if (dbtable == "CSRPS_RULE") {
        bret = false;
    }
    return bret;
}


function  setRealValue(obj, value) {
    var field = ESField.getFromObj(obj);
    field.setRealValue(value)
    field.changeField();
}

function  onChangeField(obj) {
  var field = ESField.getFromObj(obj);
  field.changeField();
}


function executeControl(obj, controlClass, index){
  var field = ESField.getFromObj(obj);
  field.assist(controlClass, index);
}

function checkSize(obj) {
  var field = ESField.getFromObj(obj);
  try {
      field.checkSize();
  }
  catch(e) {
      alert(e);
  }

}

function clearField(obj) {
    var field = ESField.getFromObj(obj);
    if (!field.isReadOnly() && field.isEnabled()) {
        field.clear();
    }
}


function clearLink(obj) {
    var field = ESField.getFromObj(obj);
    if (!field.isReadOnly() && field.isEnabled()) {
        var ctrllink = field.getControl(ControlLink);
        field.setCurrentControl(ctrllink );
        field.setControlValue(null);
    }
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
      var field = ESField.getFromObj(obj);
      if (field) {
          field.help(obj);
      }
    }
}


function getSelectedKeys(RS, escapeUtil) {
    var keys = RS.getSelectedKeys(escapeUtil);
    if (!keys) {
        throw "${tr.YouMustSelectAtLeastOneRecord}";
    }
    return keys;
}




function recordSet_getFromId(rsId) {
  return getRecordSet(rsId);
}

function record_getFromId(recordId) {
  return getRecord(recordId);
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

String.prototype.replaceAll = function(stringToFind,stringToReplace) {
  var temp = this;
  var index = temp.indexOf(stringToFind);
  while(index != -1) {
    temp = temp.replace(stringToFind,stringToReplace);
    index = temp.indexOf(stringToFind);
  }
  return temp;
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

function updateLabel(obj){
  var field = ESField.getFromObj(obj);
  var values=field.getRealValues(true);
  var value;
  for(i=0;i<values.length;i++) {
    if(i==0) {
       value=values[0];
    } else {
       value+=","+values[i];
    }
  }
  var linkControl=field.getControl(ControlLink);
  if(linkControl) {
    var destFields = linkControl.getDestFields();
    var srcFields = linkControl.getSrcFields();
    if(value) {
      if (destFields && srcFields) {

        var url="ControlManager?command=getControlValues&DBName="+linkControl.getDBName()+"&TableName="+linkControl.getTableName()+"&WhereField="+linkControl.getReturnField()+"&Values="+value;
        var retemp=SendXmlHttp(url);
        var xmlDoc = XmlDocument.create();
        try {
          xmlDoc.loadXML(retemp);
          var records=xmlDoc.getElementsByTagName('record');
          var length=records.length;
          if(length!=values.length){
              obj.value="";
              throw field.getDesc() + " : ${tr.InvalidValue}";
          } else {
            for (var i=0; i<destFields.length; i++) {
              var recordDest = field.getRecord();
              var fieldDest = recordDest.getField(destFields[i]);
              fieldDest.setValueFromGetRecordsXML(records,srcFields[i]);
            }
          }
        } catch(e) {
          if(e.message){
            alert(e.message)
          } else {
            alert(e);
          }
          for (var i=0; i<destFields.length; i++) {
            var recordDest = field.getRecord();
            var fieldDest = recordDest.getField(destFields[i]);
            fieldDest.setRealValue('');
            fieldDest.setVisibleValue('');
          }
        }
      }
    } else {
    //alert(2);
      //no value, clear other references
      for (var i=0; i<destFields.length; i++) {
        var recordDest = field.getRecord();
        var fieldDest = recordDest.getField(destFields[i]);
        fieldDest.setRealValue('');
        fieldDest.setVisibleValue('');
      }
    }
  }
}

function record_getFieldsToString(record) {
    var container = '';
    var fields = record.getAllFields();
    for (var i = 0; i < fields.length; i++) {
      var field = fields[i];
      var fieldName = field.getName();
      var obj = field.getRealObj();

      var visibleValue = field.getVisibleValue();
      if (visibleValue) {
        container += fieldName + '_lbl:' + escape(visibleValue) + '?';
      }
      var realValue = field.getRealValue();

      if (realValue) {
          if(field.mustbecopied()){
                container += fieldName + ':' + escape(realValue) + '?';
        }
      }
    }
    return container;
}

function record_copy(record, form, saveForm) {
  if (saveForm) {
    var container = record_getFieldsToString(record);
    saveForm.AttName.value = record.getDBName() + '_'  + record.getDBTable() ;
    saveForm.AttValue.value = container;
    saveForm.submit();
  }
}

function record_paste(record, form ,key) {
    var name = record.getDBName() + '_' + record.getDBTable();
    // if we are in duplication context,  the value of key  must be 'DUPLICATE'
    if (key) {
        name += "_" + key;
    }
    var url = 'GetAttribute?Template=Paste&Name=' + name + '&Split=yes';
    var xmlHttp = XmlHttp.create();
    var vals = new Array();

    xmlHttp.open( 'POST', url, false );
    xmlHttp.setRequestHeader( 'Content-Type', 'application/x-www-form-urlencoded' );
    xmlHttp.setRequestHeader( 'charset', 'UTF-8' );
    xmlHttp.setRequestHeader( 'RequestType', 'XmlHttpStream' );
    xmlHttp.send( '' );

    var container = xmlHttp.responseText;
    var i = 0, pos = 0, idx = 0;
    while ((idx = container.indexOf( '?', pos )) != -1) {
        var field = container.substring( pos, idx );
        vals[i++] = field;
        pos = idx + 1;
    }

    // First time, fill fields a first time to allow initConfigurations() to take decisions
    record_pastefields( record, vals );

    // Modify perhaps the form according to some field value
    record.initFields();
    // applied all configurations if the control DisplayManager is running on the currrent table
    record.initConfigurations( Record.MODE_UPDATE );
    
}

function record_pastefields( record, vals ) {

    for (var i = 0; i < vals.length; i++) {
        var field = vals[i];
        var p = field.indexOf( ':' );
        if (p != -1) {
            var fieldName = field.substr( 0, p );
            var fieldValue = unescape( field.substr( p + 1 ) );
            try {
                var field = record.getField( fieldName );
                if (field.mustbepasted()) {
                    field.setValueFromString( fieldValue );
                    field.computeVisibleValue();
                    field.changeField();

                    // Not Necessary : real and visible values are copied, so we don't
                    //   send request to server which don't respect link order values.
                    // var linkControl = field.getControl(ControlLink);
                    // if (linkControl){ updateLabel(obj); }
                }
            }
            catch (e) {
            }
        }
    }
}

// recordSet functions

function recordSet_deleteRecords(RS) {
  try {
    var keys = getSelectedKeys(RS, Record.escapeXML);
    if (confirm ("${tr.DoYouReallyWantToDeleteSelectedRecord(s)}")) {
        var xml = getDeleteXmlRpcHeader();
        xml += getDeleteXmlRpcKeys(keys);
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
        
        var elimNf42013 = RS.getAttribute("ElimNF42013");
        if (elimNf42013) {
        	xml += getElimNF42013Value(elimNf42013);
        }

        xml += getDeleteXmlRpcFooter(RS);
        var responseText = SendXmlHttp('Delete',xml);
        if(responseText.indexOf("error")!=-1){
            var vMsgDiv = document.getElementById('MsgDiv');
            if(vMsgDiv) {
                vMsgDiv.innerHTML = responseText;
                vMsgDiv.style.display = '';
            }else{
                alert("${tr.ErrorWhileDeleting}");
            }
        }else{
            RS.selectAllRecords(false);
            RS.refresh();
        }
    }
  }
  catch(e) {
    alert(e);
  }
}

  function getDeleteXmlRpcHeader(){
    var vXml = "";
    vXml = '<?xml version="1.0"?>\n';
    vXml += '<methodCall>\n';
    vXml += '   <methodName>DeleteRecords</methodName>\n';
    vXml += '   \<params\>\n';
    vXml += '      \<param\>\n';
    vXml += '         <value>\n';
    vXml += '           <struct>\n';
    return vXml;
  }


  function getDeleteXmlRpcKeys(keys){
    var vXml = '';
    vXml += '           <member>\n';
    vXml += '           <name>Data</name>\n';
    vXml += '           <value><string><![CDATA[';
    vXml += keys ;
    vXml += ']]></string></value>\n';
    vXml += '           </member>\n';
    return vXml;
  }
  
  function getElimNF42013Value(elim42013) {
	  var vXml = '';
      vXml += '           <member>\n';
      vXml += '           <name>ElimNF42013</name>\n';
      vXml += '           <value><string><![CDATA[';
      vXml += elim42013 ;
      vXml += ']]></string></value>\n';
      vXml += '           </member>\n';
      return vXml;
  }

  function getDeleteXmlRpcFooter(RS){
    var dbName    = RS.getDBName();

    var vXml = '';
    if ((dbName != undefined) && (dbName != '')) {
      vXml += '      <member>\n';
      vXml += '        <name>DBName</name>\n';
      vXml += '        <value><string>' + dbName + '</string></value>\n';
      vXml += '      </member>\n';
    }
    vXml += '        <member>\n';
    vXml += '          <name>TableName</name>\n';
    vXml += '          <value><string>' + RS.getTableName() + '</string></value>\n';
    vXml += '        </member>\n';

    vXml += '        <member>\n';
    vXml += '          <name>ProfileURI</name>\n';
    vXml += '          <value><string>' + RS.getProfileURI() + '</string></value>\n';
    vXml += '        </member>\n';

    vXml += '        <member>\n';
    vXml += '          <name>ProfileContext</name>\n';
    vXml += '          <value><string>' + RS.getProfileContext() + '</string></value>\n';
    vXml += '        </member>\n';

    vXml += '           </struct>\n';
    vXml += '         </value>\n';
    vXml += '      \</param\>\n';
    vXml += '   \</params\>\n';
    vXml += '</methodCall>';
    return vXml;
  }

function recordSet_refresh(RS, keys) {
  refresh(keys);
}


function recordSet_refreshRecord(RS, record) {
  refreshRecord(record);
}


function recordSet_addRecord(RS) {
  var context = RS.getContext();
  if (context) {
    context.setParams ("R.MassiveInsert", "Enable");
  }
  addRecordWithParams(RS.getDBName(), RS.getTableName(), context);
}


function recordSet_publish(RS) {
    try {
        var frm = document.forms.publishF;
        // workaround IE9, frm is not the form element, have to get the item()
        if (frm && !frm.tagName) {
            frm = frm.item();
        }
        if (frm) {
            frm.KeysToPublish.value = getSelectedKeys(RS);
            frm.ContextParams.value = escape(RS.getContext().getAllParamsString());
            frm.submit();
        }
        else {
            var keys = getSelectedKeys(RS, Record.escapeURL);
            publishWithParams(RS.getDBName(), RS.getDBTable(), RS.getTableName(),
                    getSelectedKeys(RS, Record.escapeURL), RS.getContext());
        }
    } catch (e) {
        alert(e);
    }
}

function recordSet_printPDF (RS, printable, printAnnots) {
  try {
    var keys = getSelectedKeys(RS, Record.escapeURL);
    var url = "Doc?Action=MergeFromRecord&DocInfo=insert&DBName=" + RS.getDBName();
    url += "&TableName="+ RS.getTableName();
    url += "&Template=Publish/VerticalDocsFO.xsl";
    url += "&RequestType=docsInline";
    if ( printAnnots == "yes") {
       url += "&WantAnnot=yes";
       url += "&AddAnnotTemplate=Publish/annotationFO.xsl" ;
    }
    if ( printable != "yes") {
       url += "&NotPrintable=yes";
    }
    url += "&Keys=" + keys;
    url += "&TemplateError=EsException.htm";

    window.open(url,'_blank');
  }
  catch(e) {
    alert(e);
  }
}



function recordSet_docReport (RS) {
  try {
    var keys = getSelectedKeys(RS, Record.escapeURL);
    docReportWithParams (RS.getDBName(), RS.getDBTable(), RS.getTableName(), keys, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}

function recordSet_printOMS (recordSet) {
  try {
    var keys = getSelectedKeys(recordSet, Record.escapeURL);
    var url = "omsManager?Action=GetListMapFromTable&DBName="
    url += recordSet.getDBName() + "&TableName=" + recordSet.getTableName()
    url += "&ProfileURI=" + recordSet.getProfileURI()
    url += "&Keys=" + keys;
    url += "&Template=Records/oms/preview.htm";
    window.open(url);
  }
  catch(e) {
    alert(e);
  }
}

function recordSet_sendMail (RS) {
  try {
    var keys = getSelectedKeys(RS, Record.escapeURL);
    sendMailWithParams(RS.getDBName(), RS.getTableName(), keys, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}


function recordSet_addToBasket(RS, basketName) {
  try {
    var keys = getSelectedKeys(RS, Record.escapeURL);
    addToBasketWithParams(RS.getDBName(), RS.getTableName(), keys, basketName, RS.getContext());
  }
  catch(e) {
    alert(e);
  }
}




function recordSet_doOnChangeTable (RS, record) {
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


function record_upload(record) {
  var url = 'ShowPage?UseFM=yes&Template=Records/fileupload.htm&DBName=' + record.getDBName() + '&TableName='
  url += record.getTableName() +'&DBTable='+ record.getDBTable() + '&UniqueKeyValue=' + record.getKey(Record.escapeURL);
  var context = record.getContext();
  if (context) {
    context.setParams ("R.UPLOAD.ShuntURI", "esdb:///"+record.getDBName()+"/"+record.getTableName()+"/");
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  openInFrame(url, 'uploadIframe');
}


function record_scan(record, mode, force) {
    var template="";
    var servlet="";
    //check if parameter ScanTool is java then open the applet
    if(mode=="JAVA" || mode=="java"){
     template = "Scan/ScanApplet.htm";
     servlet = "GetRecords";
    }
    else if(mode=="DYNAM" || mode=="dynam"){
         template = "scu/ScanApplet.htm";
         servlet = "ShowPage";
    }
    else {
        //force browser to open ocx
        if(force) {
            template = "DMS/DMSNum";
            servlet = "GetRecords";
        }
        else {
            //check if can open ocx, if not open the applet
            if(canOpenOCX()) {
                template = "DMS/DMSNum";
                servlet = "GetRecords";
            }
            else {
                template = "Scan/ScanApplet.htm";
                servlet = "GetRecords";
            }
        }
    }
    var url = servlet+'?Template='+template+'&ViewAllowEdit=False&DBName=' + record.getDBName();
    url += '&TableName=' + record.getTableName() +'&DBTable='+ record.getDBTable() + '&UniqueKeyValue=' + record.getKey(Record.escapeURL);
    var context = record.getContext();
    if (context) {
        url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    openInFrame(url, 'uploadIframe');
}

/**
 * check if browser can open ocx
 */
function canOpenOCX(){
    var bOpenOcx;
    var curBrowser = navigator.appName;
    //if browser is ie, open ocx
    if(curBrowser.indexOf("Microsoft")!=-1){
        bOpenOcx = true;
    }else{
        bOpenOcx = false;
    }
    return bOpenOcx;
}

function record_annot(record) {
  var url = 'Exec?Template=Records/annotations&DataFlow=ras/List.dfl&URI=esdb:///' + record.getDBName()
           + '/' + record.getDBTable() + '/' + record.getCleanKey(Record.escapeURL);
  var context = record.getContext();
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  window.open(url,'_blank','height=500, width=900, scrollbars=yes');
}

function record_listURILinks(record) {
  setListLinkView();
  var objUri = "esdb:///"+record.getDBName()+"/"+record.getTableName()+"/"+record.getCleanKey(Record.escapeURL);
  var prfuri = record.getProfileURI();
  if(prfuri != null && prfuri!=""){
        var lastSep = prfuri.lastIndexOf("/") +1;
        var prfLength = prfuri.length;
        if(prfLength<=lastSep){
            prfuri+=record.getCleanKey();
        }
        objUri = prfuri;
  }
  var url = 'ESURIUtilities?command=linkedObj&Template=apps/core/templates/uri/listURILinks.htm&DisplayToolbar=false&URI=' + objUri;
  var docsView = findFrame('docsView');
    var frmThmb = docsView.document.getElementById('frmDocs');
    frmThmb.cols = "0,*,0";
    openInFrame(url, 'frmDoc');
}

function setListLinkView() {
    var docsView = findFrame('docsView');
    var frmView = docsView.parent.document.getElementById('frmView');
    if (frmView.cols == "*,0" || frmView.cols == "*,250" || docsView.document.body.offsetWidth < 500) {
       frmView.cols = '*,555';
    }
    var frmThmb = docsView.document.getElementById('frmDocs');
    if(frmThmb && frmThmb.cols == "0,*,0" || frmThmb.cols == "0,0,*"){
        frmThmb.cols = "250,*,0";
    }
  }


function record_show_frmOneRecord(record, mode) {
  if (record) {
    var url = 'ShowPage?UseFM=yes&Mode=VIEW&DBName=' + record.getDBName() + '&TableName=' + record.getTableName();
    url += '&Code=' + record.getKey(Record.escapeURL) + '&Template=Records/frmOneRecord.htm'
    url += '&IsUKFieldAlpha=' + record.isUkFieldAlpha();
    url += '&DisplayToolbar=true';
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    openInFrame(url, '_blank');
  }
}


function record_show(record, mode, target) {
  if (record) {
    record.setMode(mode);
    var url = 'ShowPage?UseFM=yes&DBName=' + record.getDBName() + '&TableName=' + record.getTableName();
    url += '&Code=' + record.getKey(Record.escapeURL) + '&Template=' + getTemplate(record);
    url += '&IsUKFieldAlpha=' + record.isUkFieldAlpha();
    url += '&DisplayToolbar=true';

    var recordSet = record.getRecordSet();
    if (recordSet) {
      url += '&BasketType=' + recordSet.getAttribute("BasketType", true);
    }
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    
    openInFrame (url, 'recordView');
  }
}
  function findFrameRec(parentFrame, frameName) {
     if ( parentFrame ) {
        try {
            //IE can return exception on calling parentFrame.frames if there is an iframe
            if ( parentFrame.frames ) {
               if ( parentFrame.frames[frameName] ) {
                  return parentFrame.frames[frameName];
               } else {
                  for (var i=0; i<parentFrame.frames.length; i++) {
                     var frame = findFrameRec(parentFrame.frames[i], frameName);
                     if ( frame ) { return frame; }
                  }
               }
            }
        }
        catch(e) {}
     }
     return null;
  }

  function findFrame(fn) {
     // cherche d'abord dans tous les enfants du parent
     var ret = findFrameRec(parent, fn);
     // si ne trouve pas, recherche &agrave; partir de top
     if ( ! ret ) {
        ret = findFrameRec(top, fn);
     }
     return ret;
  }

function record_add(record, target) {
  var context = record.getContext();
  if (context) {
    context.setParams ("R.MassiveInsert", "Disable");
  }
  addRecordWithParams(record.getDBName(), record.getTableName(), context, target);

}

function record_showDocs(record) {
  if (record && !record.isUkFieldAlpha()) {
    var url = "ShowPage?UseFM=yes&HideToolBar=yes&DBName="+ record.getDBName();
    url +="&TableName=" + record.getTableName() + "&Code=" + record.getKey(Record.escapeURL);
    url+="&Template=" + getTemplateDocs(record);
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    openInFrame(url, 'docsView');
  }
}

function getTemplateDocs(record) {
    var template = record.getContext().getParam('R.DOC.Template');

    if(!template) {
      template = "Records/frmDocs.htm";
      if (hasNoThumbnails(record)) {
        template = "Records/docs/noThumbnails/frmDocs.htm";
      }
    }
    return template;
}

function hasNoThumbnails(record){
    var thumbnails = record.getAttribute("ViewThumbnails");
    return thumbnails && thumbnails == "no";
}

function record_publish (record) {
  publishWithParams (record.getDBName(), record.getDBTable(), record.getTableName(), record.getKey(Record.escapeURL), record.getContext());
}

function record_printPDF (record, printable, printAnnots) {
  var key = record.getKey(Record.escapeURL);
  var url = "Doc?Action=MergeFromRecord&DocInfo=insert&DBName=" + record.getDBName();
  url += "&TableName="+ record.getTableName();
  url += "&RequestType=docsInline";
  url += "&Template=Publish/VerticalDocsFO.xsl";
  if ( printAnnots == "yes") {
     url += "&WantAnnot=yes";
     url += "&AddAnnotTemplate=Publish/annotationFO.xsl" ;
  }
  if ( printable != "yes") {
     url += "&NotPrintable=yes";
  }
  url += "&Code=" + key;
  url += "&TemplateError=EsException.htm";

  window.open(url,"_blank");
}

function record_docReport (record) {
  docReportWithParams (record.getDBName(), record.getDBTable(), record.getTableName(), record.getKey(Record.escapeURL), record.getContext());
}


function record_sendMail (record) {
  sendMailWithParams(record.getDBName(), record.getTableName(), record.getKey(Record.escapeURL), record.getContext());
}

function record_addToBasket(record, basketName) {
  addToBasketWithParams(record.getDBName(), record.getTableName(), record.getKey(Record.escapeURL), basketName, record.getContext());
}

function record_showVersion(record, target) {

    var url = 'ShowPage?UseFM=yes&DBName=' + record.getDBName() + '&TableName=' + record.getDBTable();
    url += '&Code=' + record.getKey(Record.escapeURL) + '&Template=vRecordFrm.htm';

    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    url+='&Mode=' + record.getMode();
    checkAddSecurityToken();
    window.__ESSecurity.addSecurityToken(url);
    window.open(url,"_popup");
    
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


function record_beforeSendModify(record) {
    var hasConfirm = record.confirmModif==true?true:false;
    if (!hasConfirm) {
        hasConfirm = confirm("${tr.PleaseConfirmToContinue}"); 
    }
    return hasConfirm;
}



function record_beforeInitFields(record) {

    var context = record.getContext();
    if (context) {
        var params = context.getAllParams();
        for (var i=0; i<params.length; i++) {
            var name = params[i].getName();
            var constant = "R." + record.getMode() + ".FIELD.";
            if (name.indexOf(constant)>=0) {
                var fieldName = name.substring(constant.length);
                var field = record.getField(fieldName);
                if (field) {
                field.setRealValue(params[i].getValue());
                }

            }
        }
    }

    var fields = record.getAllFields( ESField.compOrder );
    for (var i=0; i < fields.length; i++) {
        
        var field = fields[i];
        var control = field.getControl();
        if (control && control instanceof ControlDate) {
            
            // Try to set a visible format for all fields with a ControlDate

            var visibleformat = field.getVisibleDateFormat();
            var internalformat = field.getInternalDateFormat();
            var isoformat = "YYYY-MM-DD";
            var realvalue = field.getRealValue();
            var time;

            time = getDateFromFormat( realvalue, visibleformat );
            if (time == 0) {
                // Date is not in visible format, try internal format
                time = getDateFromFormat( realvalue, internalformat );
                if (time == 0) {
                    // Date is not in internal format, try ISO format
                    time = getDateFromFormat( realvalue, isoformat );
                    if (time == 0) {
                        // Date is not in ISO format
                    }
                }                
            }
            
            // If date matched a format and is valid, transform to visible format
            if (time != 0) {
                var d = new Date( time );
                var visiblevalue = formatDate( d, visibleformat );
                field.setRealValue( visiblevalue );
            }
        }
    }
}


function publishWithParams (dbName, dbTable, tableName, keys, context) {
          var url = 'GetRecords?Template=Publish/PublishSearch.htm&DBName=' + dbName;
          url += '&DBTable='+ dbTable + '&TBName=' + tableName + '&KeysToPublish=' + keys;
          if (context) {
            url += '&ContextParams=' + escape(context.getAllParamsString());
          }
          window.open(url);
}

function docReportWithParams (dbName, dbTable, tableName, keys, context) {
  var url = 'Doc?Action=SearchFromRecord&DBName=' + dbName + '&TableName=' + tableName;
  url += '&Template=Records/printPreview.htm&Keys=' + keys;
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  window.open(url);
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
  window.open(url,'_blank');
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

    var url = 'ShowPage?UseFM=yes&Template=Records/frmInsert&DBName=' + dbName;
  url += '&TableName=' + tableName;
  if (context) {
    url += '&ContextParams=' + escape(context.getAllParamsString());
  }
  if (target) {
	  checkAddSecurityToken();
	  target.location = window.__ESSecurity.addSecurityToken(url);
  }
  else {
    openInFrame(url, 'recordView');
  }
  openInFrame('ShowPage?Template=blank', 'docsView');

}


function openPopup (url) {
    $("<div id='modalwnd'></div>").appendTo(document.body);
    $.ajax( {
        type : 'POST',
        url : url,
        success : function(result) {
            $("#modalwnd").html(result);
            $("#modalwnd").fadeIn();
            $('#modalwnd').css('bottom','-30px');
            $('#modalwnd').css('right','20px');
            setTimeout("$('#modalwnd').css('bottom','-500px')", 3000);
        },
        dataType : "html"
    });
}

function openInFrame(url, frm) {
	var originFrm = window;
	var frame = findFrame(frm);
    if (frame) {
        
    	checkAddSecurityToken();
    	if (frame.src != undefined) {
    	    frame.src = window.__ESSecurity.addSecurityToken(url);
    	}
    	else {
    	    frame.location = window.__ESSecurity.addSecurityToken(url);
    	}
    	originFrm.focus();
    }
    else {
        window.open(url, frm);
    }
}

function compareSignatureNF461FromThumbnails(docSet) {
    var currentDoc = docSet.getCurrentDoc();
    var uri=currentDoc.getURI();
    var features =  "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=500, height=500, left=250, top=250";
    compareSignatureNF461(uri, features);
}
function compareSignatureNF461FromRecord(record) {
    var uri = record.getURI();
    if (record.getDBTable() == "CSBAMNFLOG" && record.getField("BL_LOG_CLASS").getRealValue() == "EVENT") {
        alert("${tr.NotAvailableOnEventLog}");
    } else {
        compareSignatureNF461(uri, null);
    }
}

function compareSignatureNF461(objectUri, features) {
    var url = "SAEManager?Action=EventLogManagerReportCompareSignatures&Template=apps/sae/Templates/signatures/compare.htm&ObjectURI="
        + objectUri;
    if (features) {
        window.open(url, features);
    }
    else {
        window.open(url);
    }
}

function elimNF42013FromRecordSet(rs) {
	rs.setAttribute("ElimNF42013","true");
	rs.deleteRecords();
}


function showrelatedLogsNF461FromRecordSet(rs) {
    if (rs!=null && rs.getCount()>0) {
        var records = rs.getSelectedRecords();
        if (records && records.length>0) {
            var url="&URI=";
            for (var i=0; i<records.length;i++) {
                if (i!=0) {
                    url += ",";
                }
                url += records[i].getURI();
            }
            showrelatedLogsNF461(url, null);
        } else {
            alert("${tr.YouMustSelectAtLeastOneRecord}");
        }
    }
}
function showrelatedLogsNF461FromRecord(record) {
    var uri = record.getURI();
    var url = "&URI=" + uri;
    showrelatedLogsNF461(url, null);
}

function showrelatedLogsNF461FromThumbnails(docSet) {
    var currentDoc = docSet.getCurrentDoc();
    var uri=currentDoc.getURI();
    var url = "&DocURI=" + uri;
    var target = "frmDoc";
    showrelatedLogsNF461(url, target);
}
function showrelatedLogsNF461(endUrl, target) {
    var url = "ShowPage?UseFM=yes&Template=apps/bam/templates/nf461.htm" + endUrl;
    openInFrame(url, target);
}

// ************************************************
// ************************************************
//            HIGHLIGHT FUNCTIONS
// ************************************************
// ************************************************

var SEARCH_RECORDS;
var SEARCH_TYPE;
var HIGHLIGHT_REPLACE = "<font class='${sd.HighLightCssClassName}'>$1</font>";
/**
 * Retrieve search frame to get back search records (i.e recordFrom and recordTo
 *  in order to highlight both boundaries when there are intervals in search)
 * @returns Array [0] : recordFrom [1] : recordTo
 */
function getSearchRecordsInFrame() {
    if (SEARCH_RECORDS == null) {
        var frmSearchTlb = findFrame("frmSearch_tlb");
        var frmSearchContainer = findFrame("frmSearch_container");
        if (frmSearchTlb!=null && frmSearchContainer!=null) {
            SEARCH_TYPE = frmSearchTlb.getSearchType();
            // search type : SIMPLE_FT SIMPLE_SQL QBE_FT QBE_SQL EXPERT_FT EXPERT_SQL
            // try to get Simple, Qbe or Expert
            // S, Q or E
            var firstLetterUpper = frmSearchTlb.getSearchType().charAt(0).toUpperCase();
            // imple, be or xpert
            var otherLetterLower = frmSearchTlb.getSearchType().substring(1,frmSearchTlb.getSearchType().indexOf("_")).toLowerCase();
            var frmContainerName = "frm" + firstLetterUpper + otherLetterLower + "_container";
            var frmSpecificContainer = findFrame(frmContainerName);
            if (frmSpecificContainer!=null && frmSpecificContainer.getSearchRecords) {
                // get search records in specific frame (simple.js, qbe.js or expext.js)
                SEARCH_RECORDS = frmSpecificContainer.getSearchRecords();
            }
        }
    }
    return SEARCH_RECORDS;
}

/**
 * Highlight from gIdents.js
 * @param rs : recordset
 */
function highlightFromRecordSet(rs) {
    // if there is at least one result in search
    if (rs!=null && rs.getCount()>0) {
        var searchRecords = getSearchRecordsInFrame();
        var searchWord = null;
        var record =  null;

        while ( (record =  rs.getNextRecordFromStartRecord(record, false) ) !=null) {
            if (searchRecords==null) { // Degraded mode 
                searchWord = rs.getContext().getParam("R.SEARCH_WORDS");
                if (searchWord!=null && searchWord!="") {
                    highlightRecord(record, searchWord);
                }
            }
            else {
                highlightFromSearchRecords(record, searchRecords);
            }
        }
    }
}
/**
 * Highlight from gRecord.js
 * @param record
 */
function highlightFromRecord(record) {
    if (record!=null) {
        var searchRecords = getSearchRecordsInFrame();
        var searchWord = null;
        if (searchRecords==null) { // Degraded mode 
            searchWord = record.getContext().getParam("R.SEARCH_WORDS");
            if (searchWord!=null && searchWord!="") {
                highlightRecord(record, searchWord);
            }
        }
        else {
            highlightFromSearchRecords(record, searchRecords);
        }
    }
}
/**
 * Highlight from Thumbnails.js
 * @param docSet
 */
function highlightFromThumbnails(docSet) {
    if (docSet!=null) {
        var searchRecords = getSearchRecordsInFrame();
        var searchWord = null;
        if (searchRecords==null || (SEARCH_TYPE.indexOf("SIMPLE")>=0)) {
            searchWord = docSet.getContext().getParam("R.SEARCH_WORDS");
            if (searchWord!=null && searchWord!="") {
                var pattern = new RegExp("("+searchWord+")","gi");
                $("[name='File.Description']").html(function() {
                    return $(this).html().replace(pattern, HIGHLIGHT_REPLACE);
                });
            }
        }
        else if ((SEARCH_TYPE.indexOf("SIMPLE")>=0)) {
            var searchFields = searchRecords[0].getAllFields();
            var searchRecordTo = searchRecords[1];
            var searchField = null;
            for (var i=0; i<searchFields.length;i++) {
                searchField = searchFields[i];
                var fieldTo = searchRecordTo.getField(searchField.getName(), true);
                var regexpStr = buildRegExpFromSearchFields(searchField, fieldTo);
                var pattern = new RegExp(regexpStr,"gi");
                $("[name='File.Description']").html(function() {
                    return $(this).html().replace(pattern, HIGHLIGHT_REPLACE);
                });
            }
        }
    }
}

/**
 * Return all terms of search
 */
function getAllTerms() {
    var terms = new Array();
    var searchRecords = getSearchRecordsInFrame();
    if (searchRecords!=null) {
        var searchFields = searchRecords[0].getAllFields();
        var searchRecordTo = searchRecords[1];
        for (var i=0; i<searchFields.length;i++) {
            searchField = searchFields[i];
            var fieldTo = searchRecordTo.getField(searchField.getName(), true);
            getRegExpPartFromSearchField(searchField, terms);
            if (fieldTo != null) {
                getRegExpPartFromSearchField(fieldTo, terms);
            }
        }
    }
    return removeDuplicates(terms);
}

function removeDuplicates(array) {
    var i, j, len = array.length, out = [], obj = {};
    for (i = 0; i < len; i++) {
        obj[array[i]] = 0;
    }
    for (j in obj) {
        out.push(j);
    }
    return out;
}

/**
 * Highlight in a record from searchRecords
 * @param record
 * @param searchRecords
 */
function highlightFromSearchRecords(record, searchRecords) {
    var searchFields = searchRecords[0].getAllFields();
    var searchRecordTo = searchRecords[1];
    var searchField = null;
    for (var i=0; i<searchFields.length;i++) {
        searchField = searchFields[i];
        var recField = record.getField(searchField.getName(), true);
        if (recField != null) {
            var fieldTo = searchRecordTo.getField(searchField.getName(), true);
            var regexpStr = buildRegExpFromSearchFields(searchField, fieldTo);
            // if regexp != "()"
            if (regexpStr.length>2) {
                var root = recField.getObj();
                $(root).find('*:visible')
                .contents()
                .filter(function() {
                    //init RegExp in loop to avoid random result on call test method
                    var pattern = new RegExp(regexpStr,"gi");
                    return this.nodeType==3 && pattern.test($(this).text());
                })
                .each(function() {
                    HTML = $(this).text();
                    var pattern = new RegExp(regexpStr,"gi");
                    $(this).parent().html(getNewHtml(searchField, HTML, pattern));
                });
            }
        }
    }
}
function getNewHtml(recField, HTML, pattern) {
    var ret = "";
    // ES-342 If we have a control on the field we sort the terms
    // and apply the highlight only terms by terms and not on all the expression
    // as we need at least for details, and tm control to be able to search terms by terms
    // see bug#62396 - 78104 - 162943
    // we add to handle the same thing in buildRegExpFromSearchFields method
    if (recField.controlList != null && recField.controlList.length>0) {
        var array = HTML.split(pattern);
        for (var index in array) {
            var value = array[index];
            if (value.match(pattern)) {
                ret += "<font class='${sd.HighLightCssClassName}'>"
                    + $('<div/>').text(value).html()    // protect html
                    + "</font>";  			  
            }
            else {
                ret += $('<div/>').text(value).html();   // protect html
            }
        }
    }
    // Or we replace only the exact query terms
    else {
        ret = HTML.replace(pattern, HIGHLIGHT_REPLACE);
    }
    return ret;
}
/**
 * Build RegExp string from search fields
 * @param searchFieldFrom : field from recordFrom
 * @param searchFieldTo : field from recordTo
 * @returns {String}
 */
function buildRegExpFromSearchFields(searchFieldFrom, searchFieldTo) {
    var regexpStr = new Array();
    getRegExpPartFromSearchField(searchFieldFrom, regexpStr);
    if (searchFieldTo != null) {
        getRegExpPartFromSearchField(searchFieldTo, regexpStr);
    }
    // By default the regexp will match the exact query terms
    // (for example)
    var regexp = "(" + regexpStr.join(" ") + ")";
    // ES-342 If we have a control on the field we sort the terms
    // and apply the highlight only terms by terms and not on all the expression
    // (for|example)
    // as we need at least for details, and tm control to be able to search terms by terms
    // see bug#62396 - 78104 - 162943
    // we add to handle the same thing in getNewHTML method
    if (searchFieldFrom.controlList != null && searchFieldFrom.controlList.length>0) {
        // ES-342 we need to sort array desc by length of text
        regexpStr.sort(function (a, b) {           
            return b.length - a.length;
        });
        
        regexp = "(" + regexpStr.join("|") + ")";
    }
    return regexp;
}
/**
 * Return regexp part from search field
 * i.e if search is Dec% Mic% return Dec|Mic
 * @param searchField : search record
 * @param regexpStr : reg exp string
 */
function getRegExpPartFromSearchField(searchField, regexpStr) {
    var visibleValues = searchField.getVisibleValues(false);
    var realValues = searchField.getRealValues(false);
    for (var j=0;j<visibleValues.length;j++) {
        var value = visibleValues[j];
        // ES-342 we clean the search only in FT mode
        if (SEARCH_TYPE.endsWith("_FT")) {
        	value = cleanSearchField(value);
        }
        if (value.length>0) {
            //if we search with key (link), we search on the complete label (no split)
            if (visibleValues.length == realValues.length && visibleValues[j] !=  realValues[j] && realValues[j]) {
                regexpStr.push(value);
            }
            else {
                var terms = value.split(" ");
                for (var i=0;i<terms.length;i++) {
                    var term = terms[i];
                    regexpStr.push(term);
                }
            }
        }
    }
}
/**
 * value of search like this :
 * " EVER  ~GED"
 * +EVER NOT GED
 * EVER -GED
 * EVER OR GED
 * we'd like to get only terms of the search i.e :
 * EVER GED
 * @param value
 * @returns
 */
function cleanSearchField(value) {
	var cleanVal = value;
	// ES-342  if the entire string is between quote is used as is.
	if ( ( value.charAt(0) == "'" && value.slice(-1) == "'" )
		|| ( value.charAt(0) == '"' && value.slice(-1) == '"' )	) {
		cleanVal = value.slice(1, -1);
	}
	else {
		// ES-342 otherwise it escapes the reserved words for the full text
		// it's interpret as reserved words just if it's in UPPERCASE
//	    cleanVal = value.replace(/(\sOR\s|\sAND\s|%|\*|^['"]|['"]$|(^|\s)[+\-~]\b|(^|\s)NOT\s)/g, " ").replace(/\s+/g, " ").trim();
	    // ES-342 but some words can be between quote to escape them. so we unascape them for the underlying
	    cleanVal = cleanVal.replace(/(('|")(or|and|%|\*|^['"]|['"]$|not)+('|"))/gi, "$3")
	    cleanVal = cleanVal.replace(/\(/gi, "\\(").replace(/\)/gi, "\\)");
	}
    return cleanVal;
}
/**
 * Highlight searched terms in result list, record view or thumbnails view
 * when we can't get search records from search frame
 *
 * <b>Degraded mode</b>
 *
 * @param record
 * @param searchWord
 */
function highlightRecord(record, searchWord) {
    var pattern = new RegExp("("+searchWord+")","gi");
    if (record!=null) {
        var fields = record.getAllFields();
        for (var i =0; i<fields.length;i++) {
            var field = fields[i];
            var obj = field.getAssistObj();
            var HTML = $(obj).text();
            if (HTML) {
//                $(obj).html(HTML.replace(pattern, HIGHLIGHT_REPLACE));
            	$(obj).html(getNewHtml(HTML, pattern));
            }
        }
    }
}

/**
 * Highlight searched terms in result list, record view or thumbnails view
 *
 * @deprecated
 * @param searchWord
 * @param selector
 */
function highlightDm(searchWord, selector) {
    searchWord = searchWord.replace(/(or|and|%|\*)/gi, "").replace(/\s+/g, " ");
    var terms = searchWord.split(" ");
    for (var i=0;i<terms.length;i++) {
        var term = terms[i];
        // match a term case-insensitive
        $(selector).each(function(index) {
            var text = $(this).text();
            text = text.trim().replace(/(\r\n|\n|\r)/gm,"");
            try {
                // if the content match with the term
                if (text.match(pattern)!=null) {
                    term = term.replace(/(\s+)/,"(<[^>]+>)*$1(<[^>]+>)*");
                    var src_str = $(this).html();
                    // be careful. is the term in a tag <a>, <bold>, <div>...
                    // don't replace in these cases
                    var searchTermInTag = new RegExp("(<[^<>]*>)[^<>]*("+term+")[^<>]*(<[^<>]*>)", 'gi');
                    if (src_str.match(searchTermInTag)!=null) {
                        // Select occurence of term except in &amp;&ecute;... expressions
                        var pattern = new RegExp("([^&]{3})("+term+")", "gi");
                        src_str = src_str.replace(pattern, "$1<font class='highlight'>$2</font>");
                        $(this).html(src_str);
                    }
                }
            }
            catch(err){alert(err);}
        });
    }
    $("<style type='text/css'> .highlight{ background-color:yellow;} </style>").appendTo("head");
}

/**
 * Init autocomplete attribut of a record form.
 * Search if current record has an input password
 * Set autocomplete = "off", if founded
 * Set autocomplete = "on", in other cases
 *
 * @param record 
 */
function record_initAutoComplete(record) {
    var hasPassWord = false;
    var firstFieldObj = null; 
    var fields = record.getAllFields();
    for (var i=0; i<fields.length; i++) {
        if (!firstFieldObj) {
            firstFieldObj = fields[i].getRealObj();
        }
        var obj = fields[i].getRealObj();
        if (obj.tagName == "INPUT" && obj.type == "password") {
            hasPassWord = true;
            break;
        }
    }
    
    
    if (firstFieldObj) {
        var formFields = null;
       
        var parent = firstFieldObj.parentNode;
        while (parent  && !formFields) {
            if (parent.tagName == "FORM") {
                formFields = parent;
                break;
            }
            parent = parent.parentNode; 
        }
        
        if (hasPassWord)  {
            formFields.setAttribute( "autocomplete", "off" ); 
        }
        else {
            formFields.setAttribute( "autocomplete", "on" ); 
        }
    }    
}

function buildDivAsModal(){
    var modalDiv = "<div class='glasspane'></div>";
    modalDiv += "<div class='modalewindow'>TEST</div>";
    $("#maindiv_record").append(modalDiv);
}