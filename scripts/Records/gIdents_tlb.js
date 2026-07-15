var actualFrameSize = 'open';
UM_ISLOADED = false;
var CT = null;
  function getRecord() {
    var record = null;
    try {
      var frameRecord = window.parent.frames['recordView'].frames[1];
      if (!frameRecord.getRecord){
        frameRecord = window.parent.frames['recordView'];
      }
      record = frameRecord.getRecord();
    }
    catch (e) {}
    return record;
  }

  function doOnchangeView(){
    var formSend = document.forms.send;
    setTableName(formSend);
    if(formSend.TableName.value != "false"){
        sendForm();
    }
  }

  function setTableName(formSend){
    var TableNameObj = document.getElementById("allViews");
    if (TableNameObj) {
      var TableName = TableNameObj.value;
      formSend.TableName.value = TableName;
    }
  }
  
  
  var IDENTS = {
          getViewManager : function() {
                var frameTlb = window.parent.frames['tlb'];
                if(frameTlb){
                    return frameTlb.getViewManager();
                }
          }  
  };
  
  

  function publish () {
    RS = getRecordSet();
    RS.publish();
  }

  function printPDF (printable, printAnnots) {
        RS = getRecordSet();

        RS.printPDF(printable, printAnnots);
      }

  function printPDFwithOptions (printable, printAnnots) {
        var keys = "";
        keys = getKeysSelected();
        if(keys==""){
            alert("${tr.YouMustSelectAtLeastOneRecord}");
        }else{
          var rs = getRecordSet();
          var url = 'ShowPage?UseFM=yes&Template=Records/printPDFWithOptions.htm&DBName=' + rs.getDBName() + '&TableName='
          url += rs.getTableName();
          url += "&canDoPrintable=" + printable;
          url += "&canPrintAnnots=" + printAnnots;
          url += "&Keys=" + rs.getSelectedKeys(Record.escapeURL);
          url += "&Template4Record=Publish/VerticalDocsFO.xsl";
          url += "&AddAnnotTemplate=Publish/annotationFO.xsl" ;
          var context = rs.getContext();
          if (context) {
          url += '&ContextParams=' + escape(context.getAllParamsString());
          }
          var features = 'height=350, width=600, left=' + (screen.width - 400)/2;
          features += ', top=' + (screen.height - 220)/2
          features += ', resizable=yes,status=yes,toolbar=no,menubar=no,location=no,scrollbars=auto';
          window.open(url, '_blank', features);
        }
      }

  function docReport () {
    RS = getRecordSet();
    RS.docReport();
  }

  function getKeysSelected() {
    var recordSet = getRecordSet();
    var selectedCount = recordSet.getSelectedCount();
    var formSendRecords = document.forms.sendRecords;
    var keys = "";
    if (selectedCount) {
        keys = recordSet.getSelectedKeys();
    }
    return keys;

  }
  function insertAndUpload () {
    var rs = getRecordSet();
    var url = 'ShowPage?UseFM=yes&Template=Records/doInputCsrecordman.htm&DBName=' + rs.getDBName() + '&TableName='
    url += rs.getTableName();
    var context = rs.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    window.open(url, '_blank');
  }


  function exportXLSWithOptions() {
      var keys = "";
      keys = getKeysSelected();
      if(keys=="") {
          alert("${tr.YouMustSelectAtLeastOneRecord}");
      }
      else {
          var recordSet = getRecordSet();
          var selectedCount = recordSet.getSelectedCount();
          var keys = "";
          var where = "";
          if (selectedCount) {
              keys = recordSet.getSelectedKeys();
          }
          else {
              keys = recordSet.getKeys();
              where = recordSet.getWhere();
          }
          
          var formXLS = document.forms.sendXLSWithOptions;
          formXLS.action= "ESAUtilities";
          formXLS.Where.value= where;
          formXLS.Keys.value= keys;
          
          var context = recordSet.getContext();
          if (context) {
            formXLS.ProfileURI.value = context.getParam("R.ProfileURI");
            formXLS.ProfileContext.value = context.getParam("R.ProfileContext");
          }
          window.open('ShowPage?Template=blank.htm','popupExportOptions','width=890,height=500,left=' + (screen.width - 890)/2+', top=' + (screen.height - 400)/2+',resizeable,scrollbars,toolbar=no,menubar=no,location=no');
          formXLS.submit();
          
      }
  }
  
  

  function exportXLS () {
    var keys = "";
    keys = getKeysSelected();
    if(keys==""){
    alert("${tr.YouMustSelectAtLeastOneRecord}");
    }else{
      var recordSet = getRecordSet();
      var selectedCount = recordSet.getSelectedCount();
      var keys = "";
      var where = "";
      if (selectedCount) {
          keys = recordSet.getSelectedKeys();
      }
      else {
          keys = recordSet.getKeys();
          where = recordSet.getWhere();
      }
      var formXLS = document.forms.sendXLS;
      // workaround IE9, formXLS is not the form element, have to get the item()
      if (!formXLS.tagName) {
          formXLS = formXLS.item();
      }
      var orderBy = recordSet.getOrderBy();
      formXLS.action= "GetRecords?DisplayMode=DisplayCode&Template=Records/idents.xls";
      formXLS.Where.value= where;
      formXLS.Keys.value= keys;
      formXLS.OrderBy.value= orderBy;

    var fields = recordSet.getFirstRecord().getAllFields();
    var sFieldList = "";
    for (var i=0; i<fields.length; i++) {
      if (i > 0) {
      sFieldList += ", ";
      }
      sFieldList += fields[i].getName();
    }
      formXLS.FieldList.value= sFieldList + ", ${CSUKFIELD}";
      formXLS.Indicator.value= "FieldList";

      var rs = getRecordSet();
      var context = rs.getContext();
      if (context) {
        formXLS.ProfileURI.value = context.getParam("R.ProfileURI");
        formXLS.ProfileContext.value = context.getParam("R.ProfileContext");
      }

    formXLS.submit();
    }
  }

  function exportDocs (dbName, tableName, exportAll) {
    var recordSet = getRecordSet();
    var selectedCount = recordSet.getSelectedCount();
    var keys = "";
    var where = "";
    var exportOk = "true";

    if (exportAll != "true") {
      if (selectedCount) {
        keys = recordSet.getSelectedKeys();
      }
      else {
        alert('${tr.NothingSelected}');
        exportOk = "false";
      }
    }
    else {
      keys = recordSet.getKeys();
      if (keys == "") {
        where = recordSet.getWhere();
      }
    }
    if (exportOk == "true") {
      var formDOCS = document.getElementById("sendDOCS");
      formDOCS.action= "GetRecords?Template=ExportDocs";
      formDOCS.Where.value= where;
      formDOCS.Keys.value= keys;
      var rs = getRecordSet();
      var context = rs.getContext();
      if (context) {
        var prfURi= context.getParam("R.ProfileURI");
        if(prfURi){
            formDOCS.ProfileURI.value = prfURi;
        }
        var prfContext= context.getParam("R.ProfileContext");
        if(prfContext){
            formDOCS.ProfileContext.value =prfContext;
        }

      }
      formDOCS.submit();
    }
  }



  function exportPivot(dbName, tableName) {
    var recordSet = getRecordSet();
    var selectedCount = recordSet.getSelectedCount();
    var keys = "";
    var exportOk = "true";

    if (selectedCount) {
        keys = recordSet.getSelectedKeys();
    } else {
        alert('${tr.NothingSelected}');
        exportOk = "false";
    }
    if (exportOk == "true") {
        var url = "ShowPage?UseFM=yes&Template=apps/core/templates/export/conf/main.htm";
        url += "&DBName=" + dbName;
        url += "&TableName=" + tableName;
        var context = recordSet.getContext();
        if (context) {
            url += "&Profile=" + context.getParam("R.ProfileURI");
        }
        url += "&Keys=" + keys;

        window.open(url, "_blank");
    }
  }


  function printOMS() {
    try {
      var recordSet = getRecordSet();
      recordSet.printOMS();
    }
    catch(e) {
      alert(e);
    }
  }


  function sendMail () {
    RS = getRecordSet();
    RS.sendMail();
  }

  function addToBasket() {
    var basketName = $("#UserBaskets2").val();
    RS = getRecordSet();
    if (basketName == "default" || basketName == "") {
      alert("${tr.YouMustSelectABasket}");
    } else if(RS.getSelectedCount() == 0){
      alert("${tr.YouMustSelectAtLeastOneRecord}");
      $("#UserBaskets2").val('default');
    } else {
      RS.addToBasket(basketName);
      $("#UserBaskets2").val('default');
    }
  }


  function addRecord() {
    var checked = true;
    var record = getRecord();
    if (record) {
      checked = record.autoSave();
    }
    if (checked) {
      RS = getRecordSet();
      var vm = IDENTS.getViewManager();
      if (vm) {
        if (vm.getViewCode() == vm.VIEW_NOPREVIEW) {
          vm.setAutoView();
        }
        var frmView = vm.getFrame('frmView');
        if (frmView) {
          frmView.cols= "*,0";
        }
      }
      if (RS) {
          RS.addRecord();
      }
    }
  }

  function deleteRecords() {
    RS = getRecordSet();
    RS.deleteRecords();
  }

  function updateMulti() {
    RS = getRecordSet();
    var divUpdateMultiple = document.getElementById("frmIdents_updateMultiple");
    var divIdentsContainer = document.getElementById("frmIdents_container");
    var mainList = document.getElementById("maindiv_list");
    var record_detail = document.getElementById("record_detail"); 

    if(divUpdateMultiple.style.display == "none" ||divUpdateMultiple.style.display == ""){
        // On ouvre la modification multiple
        VM = IDENTS.getViewManager();
        VM.setView(VM.VIEW_NOPREVIEW);
        divUpdateMultiple.style.display = "block";
        var formUpdateMultiple = document.forms.updateMultiple;
        sendUpdateMultiple();
        UM_ISLOADED = true;

    }
    else {
        // On ferme la modification multiple
        divUpdateMultiple.style.display = "none";
        setSizes();
    }
  }

  function doAfterLoad_Toolbar() {
    try {
        ct = new Context(document.body);
        CT = ct;
    }
    catch (e) {
    }
    doOnchangeTemplate();
  }

  function doOnchangeTemplate() {
    var frameIdents = window.parent.document.getElementById('gIdent');

    var forgetcontext = "false";
    if (CT) {
        forgetcontext = CT.getParam("R.LIST.ForgetContext");
    }
    if (forgetcontext == "true") {
        displayListWithGetRecords(null);
    }
    else {
        var bret = true;
        if(frameIdents){
            var query = frameIdents.getAttribute('csQuery');
            if (query) {
              displayListWithFTSearch(query);
              bret = false;
            }
        }
        if(bret) {
          displayListWithGetRecords(frameIdents);
        }
      }
  }
function doOnLoadIndents(){
    if (CT && CT.getParam("R.LIST.OpenInsert") == 'true') {
        addRecord();
     }
}

  function displayListWithFTSearch(query) {
    var formSend = document.forms.send;
    var servlet = 'FTSearch'
    formSend.action=servlet;
    formSend.Servlet.value=servlet;
    formSend.Query.value = unescape(query);
    setTemplate(formSend);
    sendForm();
  }

  function displayListWithGetRecords(frameIdents) {
    var formSend = document.forms.send;
    var servlet = 'GetRecords'
    formSend.action=servlet;
    formSend.Servlet.value=servlet;
    var where;
    var orderBy;
    var keys;
    var keepKeys;
    if (frameIdents) {
      var where = unescape(frameIdents.getAttribute('csWhere'));
      var orderBy = frameIdents.getAttribute('csOrderBy');
      var keys = frameIdents.getAttribute('csKeys');
      var keepKeys = frameIdents.getAttribute('csKeepKeys');
      displayList(where, orderBy, keys, keepKeys);
    }else{
        displayListOnly();
    }
  }

  function displayListOnly() {
        var formSend = document.forms.send;
        var servlet = 'GetRecords';
        formSend.action=servlet;
        formSend.Servlet.value=servlet;
        setTemplate(formSend);
        sendForm();
  }

  function displayList(where, orderBy, keys, keepKeys) {
    var formSend = document.forms.send;
    var servlet = 'GetRecords';
    formSend.action=servlet;
    formSend.Servlet.value=servlet;

    where = where?where:"";
    orderBy = orderBy?orderBy:"";
    keys = keys?keys:"";
    keepKeys = keepKeys?keepKeys:"";

    formSend.Where.value = where;
    formSend.OrderBy.value = orderBy;
    formSend.Keys.value = keys;
    formSend.KeepKeys.value = keepKeys;
    setTemplate(formSend);
    sendForm();
  }


  function setTemplate(formSend) {
    var templateObj = document.getElementById("UserForms");
    if (templateObj) {
      var template = templateObj.value;
      if (template) {
        formSend.Template.value = template;
            var activeformdesc = templateObj.options[templateObj.options.selectedIndex].getAttribute("csFormDesc");
            if(activeformdesc && formSend.UserSelectedForm){
                formSend.UserSelectedForm.value = activeformdesc;
            }
      }
    }
  }


  function callResize() {
    changeSize(actualFrameSize);
    var imgToClick = document.getElementById('OpenCloseTlb');
      if(actualFrameSize == 'close') {
        imgToClick.src = 'images/Records/tlb_close.gif';
        actualFrameSize = 'open';
      } else {
        imgToClick.src = 'images/Records/tlb_open.gif';
        actualFrameSize = 'close';
      }
  }

  function changeSize(currState) {
    var currLink = parent.document.getElementById('frmIdents_main');
    var divToDisplay = parent.frames['frmIdents_container'];
      if(currState == 'open') {
          currLink.rows = '0,*,0';
          hideAllIcons();
      }
      else if (currState == 'close') {
          currLink.rows = '0,*,0';
          showAllIcons();
      }
  }

  function hideAllIcons() {
    document.getElementById('iconsTable').style.display = 'none';
  }

  function showAllIcons() {
    document.getElementById('iconsTable').style.display = 'block';
  }

  function assistSort(e) {
    var RS = getRecordSet();
    if (RS) {
      var url = "GetRecords?Template=Records/listOrder.htm&DBName=";
      url += RS.getDBName() +"&TableName=" + RS.getTableName();
      url += "&Code=" + RS.getFirstRecord().getKey(Record.escapeURL);
      /* V1 */
      /*
      var x = e.screenX;
      var y = e.screenY+20;
      window.open(url, 'ListOrder', x, y, 250,250);
      */
      window.open(url, 'ListOrder', 'width=400, height=350');
    }
  }

  function modalWin(url, name, left, top, width, height) {
    if (window.showModalDialog) {
      var features = 'dialogHeight:' + height + 'px';
      features += ';dialogLeft:' + left + 'px';
      features += ';dialogTop:' + top + 'px';
      features += ';dialogWidth:' + width + 'px';
      features += ';status:no';
      features += ';help:no';
      wd = window.showModalDialog(url, this, features);
    } else {
      var features = 'left=' +left+ ',top='+ top;
      features+= ',width=' + width + ',height=' + height;
      features+= ',toolbar=no,menubar=no,status=no,resizable=no,modal=yes';
      wd = window.open(url, name, features);
      wd.focus();
    }
  }


  function showAllRecords() {
    if (CT) {
        CT.setParams("R.LIST.ForgetContext","false");
        CT.setParams("R.LIST.Keys","");
    }
    displayList();
  }

 var divPrintDisplayed = "none";
 var divExportDisplayed = "none";

     function showPrintOptions(obj){
         if (divPrintDisplayed == "none"){
            document.getElementById("divPrintOptions").style.display = "block";
            divPrintDisplayed = "block";
            document.getElementById('openClosePrint').src = "icons/icon22/printer2_close.gif";
         }else{
            document.getElementById("divPrintOptions").style.display = "none";
            divPrintDisplayed = "none";
            document.getElementById('openClosePrint').src = "icons/icon22/printer2_open.gif";
         }
     }

     function showExportOptions(obj){
         if (divExportDisplayed == "none"){
            document.getElementById("OptionExportDiv").style.display = "block";
            divExportDisplayed = "block";
            document.getElementById('openCloseExport').src = "icons/icon22/export_close.gif";
         }else{
            document.getElementById("OptionExportDiv").style.display = "none";
            divExportDisplayed = "none";
            document.getElementById('openCloseExport').src = "icons/icon22/export_open.gif";
         }
     }
     function openExportReport() {
        RS = getRecordSet();
        var keys = "";
        keys = getKeysSelected();
        if(keys==""){
            alert("${tr.YouMustSelectAtLeastOneRecord}");
        }else{
            var url = 'ReportUtilities?srvAction=getFields&DBName='+RS.getDBName() +'&TableName=' + RS.getTableName()+'&Template=Reports/CreateDynReport.htm&keys='+keys;
            var features = 'height=720, width=890, left=' + (screen.width - 890)/2+', top=10, resizable=yes,status=yes,toolbar=no,menubar=no,location=yes,scrollbars=yes';
            window.open(url,'_popup', features);
        }
     }
