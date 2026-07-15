var actualFrameSize = 'open';
UM_ISLOADED = false;
var CT = null;

  function getRecordSet() {
    var frameIdent = window.parent.frames['frmIdents_container'];
    return frameIdent.getRecordSet();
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

  function doOnchangeView(){
	var formSend = document.forms.esview;
	setTableName(formSend);
    formSend.submit();
  }
  
  function setTableName(formSend){
    var TableNameObj = document.getElementById("allViews");
    if (TableNameObj) {
      var TableName = TableNameObj.value;
      formSend.TableName.value = TableName;
    }
  }
  
  function getViewManager() {
    var frameTlb = window.parent.parent.frames['tlb'];
    return frameTlb.getViewManager();
  }

  function publish () {
    RS = getRecordSet();
    RS.publish();
  }

  function printPDF (printable, printAnnots) {
    RS = getRecordSet();

    RS.printPDF(printable, printAnnots);
  }

  function docReport () {
    RS = getRecordSet();
    RS.docReport();
  }


  function insertAndUpload () {
    var rs = getRecordSet();
    var url = 'ShowPage?UseFM=yes&Template=Records/upload.htm&DBName=' + rs.getDBName() + '&TableName='
    url += rs.getTableName();
    var context = rs.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    var features = 'height=300, width=400, left=' + (screen.width - 400)/2;
    features += ', top=' + (screen.height - 300)/2
    features += ', resizable=yes,status=yes,toolbar=no,menubar=no,location=no,scrollbars=auto';
    window.open(url, '_blank', features);
  }



  function exportXLS () {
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
    formXLS.action= "GetRecords?Template=Records/idents.xls";
    formXLS.Where.value= where;
    formXLS.Keys.value= keys;

    var rs = getRecordSet();
    var context = rs.getContext();
    if (context) {
      formXLS.ProfileURI.value = context.getParam("R.ProfileURI");
      formXLS.ProfileContext.value = context.getParam("R.ProfileContext");
    }

    formXLS.submit();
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
    /*if (keys != "") {
      where = "in (" + keys + ")";
    }*/
    if (exportOk == "true") {
      var formDOCS = document.forms.sendDOCS;
      formDOCS.action= "GetRecords?Template=ExportDocs";
      formDOCS.Where.value= where;
      formDOCS.Keys.value= keys;
      var rs = getRecordSet();
      var context = rs.getContext();
      if (context) {
        formDOCS.ProfileURI.value = context.getParam("R.ProfileURI");
        formDOCS.ProfileContext.value = context.getParam("R.ProfileContext");
      }
      formDOCS.submit();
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
    var basketName = document.getElementById('UserBaskets2').value;
    if (basketName == "default" || basketName == "") {
      alert("${tr.YouMustSelectABasket}");
    } else {
      RS = getRecordSet();
      RS.addToBasket(basketName);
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
      var vm = getViewManager();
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
	var keys = "";
	keys = RS.getSelectedKeys();
	if(keys!=""){
		RS.deleteRecords();
	}
	else{
		alert("${tr.YouMustSelectAtLeastOneRecord}");
	}
	
  }
  function SendXmlHttp(sURL,sData, bAsync){ //it works with FIREFOX and IE	
	var rtVal = "";
	if (bAsync == null) 
		bAsync = false;
	var xmlHttp = XmlHttp.create();
	xmlHttp.open("POST", sURL, bAsync);
	var LikeNetScape = /Netscape/i;
	if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
	{
		xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
		xmlHttp.setRequestHeader('charset','UTF8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		xmlHttp.send(sData);
	}  
	else
	{
		xmlHttp.setRequestHeader('charset', 'UTF-8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		xmlHttp.send();
	}                              
	if (!bAsync){ 
		rtVal = xmlHttp.responseText;
	}	
	return rtVal;
}
  
  function updateMulti()
  {
    RS = getRecordSet();


    var frmIdents_main = parent.document.getElementById('frmIdents_main');
		var frmIdents_updateMultiple = parent.document.getElementById('frmIdents_updateMultiple');
    if (frmIdents_main.rows == "40,0,*,0") {
			// On ouvre la modification multiple
      VM = getViewManager();
      VM.setView(VM.VIEW_NOPREVIEW);
      frmIdents_main.rows = "40,150,*,0";
      if (!UM_ISLOADED) {
        var formUpdateMultiple = document.forms.updateMultiple;
        formUpdateMultiple.submit();
        UM_ISLOADED = true;
      }
    }
    else {
			// On ferme la modification multiple
      frmIdents_main.rows = "40,0,*,0";
    }
  }

  function doOnload() {
    try {
        ct = new Context(document.body);
        CT = ct;
    }
    catch (e) {
    }
    doOnchangeTemplate();
  }

  function doOnchangeTemplate() {
    var frameIdents = window.parent.parent.document.getElementById('gIdent');

    var forgetcontext = "false";
    if (CT) {
        forgetcontext = CT.getParam("R.LIST.ForgetContext");
    }
    if (forgetcontext == "true") {
        displayListWithGetRecords(null);
    }
    else {
        var query = frameIdents.getAttribute('csQuery');
        if (query) {
          displayListWithFTSearch(query);
        }
        else {
          displayListWithGetRecords(frameIdents);
        }
      }
     if (CT && CT.getParam("R.LIST.OpenInsert") == 'true') {
       setTimeout ( addRecord, "500" );
     }
  }

  function displayListWithFTSearch(query) {
    var formSend = document.forms.send;
    var servlet = 'FTSearch'
    formSend.action=servlet;
    formSend.Servlet.value=servlet;
    formSend.Query.value = unescape(query);
    setTemplate(formSend);
    formSend.submit();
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
      where = where.replace(/\"/g, "\\\"");
      var orderBy = frameIdents.getAttribute('csOrderBy');
      var keys = frameIdents.getAttribute('csKeys');
      var keepKeys = frameIdents.getAttribute('csKeepKeys');
    }
    displayList(where, orderBy, keys, keepKeys);
  }

  function displayList(where, orderBy, keys, keepKeys) {
    var formSend = document.forms.send;
    var servlet = 'GetRecords'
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
    if (formSend.ContextParams) {
        if (CT) {
            formSend.ContextParams.value = CT.getAllParamsString();
        }
        else {
            formSend.ContextParams.value = "";
        }
    }
    setTemplate(formSend)
    formSend.submit();
  }


  function setTemplate(formSend) {
    var templateObj = document.getElementById("UserForms");
    if (templateObj) {
      var template = templateObj.value;
      if (template) {
        formSend.Template.value = template;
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
    var divToDisplay = parent.frames['frmIdents_tlb'];
      if(currState == 'open') {
          currLink.rows = '8,0,*,0';
          hideAllIcons();
      }
      else if (currState == 'close') {
          currLink.rows = '40,0,*,0';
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
      var x = e.screenX;
      var y = e.screenY+20;
      var url = "GetRecords?Template=Records/listOrder.htm&DBName=";
      url += RS.getDBName() +"&TableName=" + RS.getTableName();
      url += "&Code=" + RS.getFirstRecord().getKey();
      modalWin(url, 'ListOrder', x, y, 250,250);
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
