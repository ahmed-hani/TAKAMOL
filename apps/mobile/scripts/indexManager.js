  var vFramePhantom = window.parent.frames['phantom'];
  var vFrame = window.parent.frames['tabs'];
  var checkflag = "true";

  function setAttribCheck (obj) {
      /*
      if (obj.getAttribute('checked') == 'checked' || obj.getAttribute('checked') == 'true') {
      obj.removeAttribute('checked');
      obj.checked = false;
    }
    else {
      obj.setAttribute('checked', true);
      obj.checked = true;
    }*/
  }

  function initAnalyser(xmlAnalysers) {
    var xmlDoc = XmlDocument.create();
    xmlDoc.loadXML(xmlAnalysers);
    var ListAnalyser = xmlDoc.getElementsByTagName('ANALYSER');
    for (i = 0; i < ListAnalyser.length; i++) {
      arrayAnalyser[i] = ListAnalyser[i].getElementsByTagName('NAME')[0].firstChild.nodeValue;
    }
  }

  function initParams() {
      elt = document.getElementById("ANALYSERNAME")
      var analyserName = elt.value;
      for (var i=0 ; i < arrayAnalyser.length ; i++) {
        document.getElementById('div_' + arrayAnalyser[i]).style.display = 'none';
      }
      var elt = document.getElementById('div_' + analyserName)
      initSelectProp(elt);
      elt.style.display = 'block';
  }

  function showParams() {
      elt = document.getElementById("ANALYSERNAME")
      var analyserName = elt.value;
      for (var i=0 ; i < arrayAnalyser.length ; i++) {
        document.getElementById('div_' + arrayAnalyser[i]).style.display = 'none';
      }
      var elt = document.getElementById('div_' + analyserName)
      elt.style.display = 'block';
  }
  
  function updateSearchablePeriodsValue() {
	  elt = document.getElementById("PERIODS")
	  elt.value = "";
  }
  
  function showMaxParams() {
    var vElems = document.getElementsByTagName('div');
    for (var i = 0; i < vElems.length; i++) {
      var elt = vElems[i];
      if (elt.id == "labelOptions_max" || elt.id == "options_max") {
        if (document.getElementById('minAnalyserParams').checked) {
          elt.style.display = 'none';
        }
        else {
          elt.style.display = 'block';
        }
      }
    }
  }


  function getAnalyserParams(elt) {
    var analyserParams = "";
    var vElems = elt.getElementsByTagName('div');
    for (var i = 0; i < vElems.length; i++) {
       var div = vElems[i];
      var eltInput = div.getElementsByTagName('input');
      if (div.style.display == "block") {
        for (var j = 0; j < eltInput.length; j++) {
         var value=eltInput[0].value.replace(/\\/g,"/");
         if (value.indexOf('\'') != -1 || value.indexOf('"') != -1) {
           return "-1";
         }
         analyserParams = analyserParams + eltInput[0].getAttribute('csPropName') + "=" + eltInput[0].value.replace(/\\/g,"/") + ",";
        }
      }
      var eltOptions = div.getElementsByTagName('select');
      if (eltOptions.length>0 && div.style.display == "block") {
        analyserParams = analyserParams + eltOptions[0].getAttribute('csPropName') + "=" + eltOptions[0].value + ",";
      }
    }
    return analyserParams;
  }
  function checkAddSecurityToken() {
	    if (!window.__ESSecurity.addSecurityToken) {
	        window.__ESSecurity.addSecurityToken = donothing;
	    }
	  }
	  function donothing(url) {
	     return url;
	  }
  function back() {
    vUrl = "GetRecords?UseFM=yes&Template=../apps/sis/templates/" + templateRedirect;
    if (templateRedirect == "manage_main.htm" || templateRedirect == "index_list.htm") {
      vUrl = "SisManager?Action=GetIndexList&Template=apps/sis/templates/" + templateRedirect;
    }
    checkAddSecurityToken();
    document.location.href = window.__ESSecurity.addSecurityToken(vUrl);
  }


function updateTableDesc(tableName, DBName, indexerName, fieldName, fieldValue, initSupInfo) {
    var table = RSTable.getSelectedAssocTableByName(RSTable, tableName);
    if (fieldName == 'SUPINFO') {
      var selectTable = document.getElementById(tableName + "_" + indexerName);
      table.setSupInfo(selectTable, indexerName, initSupInfo);
      fieldValue = table.getSupInfo();
    }
    table.changerSupInfo(fieldName, fieldValue, DBName);
  }

  function initIndexeur(tableName, indexerName) {
     var elt = document.getElementById("select_" + tableName);
     var k = 0;
     for (var j=0 ; j < elt.options.length ; j++) {
       document.getElementById(tableName  + '_' + elt.options[j].value).style.display = 'none';
       elt.options[j].selected = false;
       elt.options[j].removeAttribute('selected');
       if (elt.options[j].value == indexerName) {k =j;}
     }
    elt.options[k].selected = true;
    elt.options[k].setAttribute('selected', true);
    document.getElementById(tableName  + '_' + indexerName).style.display = 'block';
  }

  function initIndex(type) {
    var dkey = getDkeyCurrentIndex();
    if (dkey != "" && RSIndex.setCurrentIndexFromRank(dkey) != null) {
      vFramePhantom.currentIndex = RSIndex.setCurrentIndexFromRank(dkey);
      if (vFramePhantom.currentIndex != null) {
        if (type != "yes") {
          loadTables();
        }
         vFramePhantom.indexName = vFramePhantom.currentIndex.indexName;
      }
    }
  }

  function initRedirectTemplate(name) {
	  checkAddSecurityToken();
      if (vFramePhantom.currentIndex != null) {
        window.parent.frames.tabs.document.location=window.__ESSecurity.addSecurityToken("GetRecords?Template=/apps/sis/templates/menu.htm&CurrIndex=" + vFramePhantom.currentIndex.indexDkey);
      }
      else {
        window.parent.frames.tabs.document.location=window.__ESSecurity.addSecurityToken("GetRecords?Template=/apps/sis/templates/menu.htm");
      }
      vFramePhantom.templateRedirect = name;
  }
  
  function initSelectProp(elt){
    // proprietes du type select
    var vElems = elt.getElementsByTagName('select');
    for (var i = 0; i < vElems.length; i++) {
      var obj = vElems[i];
      for (var k = 0 ; k < obj.length ; k++) {
          var theRightOption = obj.options[k];
          if(theRightOption.value == obj.getAttribute('csDefaultValue')){
            theRightOption.selected = true;
            theRightOption.setAttribute('selected', true);
          }else{
            theRightOption.selected = false;
            theRightOption.removeAttribute('selected');
          }
      }
    }
  }

  function doOnload(indexSetID, table1SetID, table2SetID) {
      RSIndex = new IndexSet(indexSetID);
      RSTable = new TableSet(table1SetID);
      RSTableNotAssociated = new TableSet(table2SetID);
      vFrame.RSIndex = RSIndex;
      vFrame.RSTable = RSTable;
      vFrame.RSTableNotAssociated = RSTableNotAssociated;
  }

  function setActiveIndex(currIndex){
      return currIndex
  }

  function loadTables(){
      vFramePhantom.currentIndex.loadTables();
  }

  function getDkeyCurrentIndex () {
    var  dkey = "";
    try {
      if (RSIndex != null && RSIndex != undefined && RSIndex.CurrentIndex != null && RSIndex.CurrentIndex != undefined) {
        dkey = RSIndex.CurrentIndex.indexDkey;
      }
      else if (vFramePhantom.currentIndex != undefined && vFramePhantom.currentIndex != null){
        dkey = vFramePhantom.currentIndex.indexDkey;
     }
    }
    catch (e) {
      if (vFramePhantom.currentIndex != undefined && vFramePhantom.currentIndex != null){
      dkey = vFramePhantom.currentIndex.indexDkey;
      }
    }
    return dkey;
  }

  function cmdIndex(action){
      if (vFramePhantom.currentIndex == null) {
        alert('${tr.SelectIndex}');
      }
      else {
        var vUrl = "";
        if (action == "InitOneIndex"){
          vUrl = "ShowPage?Template=apps/sis/templates/alert&UseFM=yes&keyword=${tr.Mnu_ConfirmInitSelectedIndex}";
          vUrl += "&action=url:SisManager?Action=InitOneIndex";
          vUrl += ";Template=/apps/sis/templates/message.htm";
          vUrl += ";TemplateRedirect=" + vFramePhantom.templateRedirect;
          vUrl += ";IndexName=" + vFramePhantom.indexName;
          window.open(vUrl,'mainSis');
        }
        else if (action == "IndexOne"){
          var tablesName = vFramePhantom.currentIndex.tablesAssociated;

          var dataBasesName = vFramePhantom.currentIndex.dbnamesAssociated;
          //if (tablesName != null && tablesName != "") {
            vUrl = "ShowPage?Template=apps/sis/templates/alert&UseFM=yes&keyword=${tr.Mnu_ConfirmIndexSelectedTables}";
            vUrl += "&action=url:SisManager?Action=StartIndexation";
            vUrl += ";Template=../apps/sis/templates/message.htm";
            vUrl += ";TemplateRedirect=" + vFramePhantom.templateRedirect;
            vUrl += ";DBName=" + dataBasesName;
            vUrl += ";TablesName=" +tablesName;
            vUrl += ";IndexName=" + vFramePhantom.indexName;
            window.open(vUrl,'mainSis');
          //}
          //else {
          //  alert( '${tr.SelectTable}');
          //}
        }
        else if (action == "UnindexOne"){
          var tablesName = vFramePhantom.currentIndex.tablesAssociated;
          var dataBasesName = vFramePhantom.currentIndex.dbnamesAssociated;
          //if (tablesName != null && tablesName != "") {
              vUrl = "ShowPage?Template=apps/sis/templates/alert&UseFM=yes&keyword=${tr.Mnu_ConfirmUnIndexSelectedTables}";
              vUrl += "&action=url:SisManager?Action=UnindexTables";
              vUrl += ";Template=../apps/sis/templates/message.htm";
              vUrl += ";TemplateRedirect=" + vFramePhantom.templateRedirect;
              vUrl += ";DBName=" + dataBasesName;
              vUrl += ";TablesName=" +tablesName;
              vUrl += ";IndexName=" + vFramePhantom.indexName;
              window.open(vUrl,'mainSis');
          //}
          //else {
          //    alert( '${tr.SelectTable}');
          //}
        }
        else if (action == "DeleteIndex"){
          var tablesName = vFramePhantom.currentIndex.tablesAssociated;
          var dataBasesName = vFramePhantom.currentIndex.dbnamesAssociated;
          vUrl = "SisManager?Action=DeleteIndex";
          vUrl += "&Template=../apps/sis/templates/message.htm";
          vUrl += "&TemplateRedirect=" + vFramePhantom.templateRedirect;
          vUrl += "&DBName=" + dataBasesName;
          vUrl += "&TablesName=" +tablesName;
          vUrl += "&IndexName=" + vFramePhantom.indexName;
          //vUrl += ";redirect=GetRecords?Template=../apps/sis/templates/index_list.htm";
          vFramePhantom.indexName = "";
          vFramePhantom.currentIndex = null;
          window.open(vUrl,'mainSis');
        }
        else if (action == "ModifyIndex"){
          var frm = document.forms.send; 
           frm.TemplateRedirect.value = vFramePhantom.templateRedirect;
           frm.IndexName.value = vFramePhantom.indexName;
           frm.ParamsModInd.value = paramsModifyIndex;
           frm.ParamsFsFolders.value = $.toJSON(paramsFsFolders);
           frm.submit();
          }
      }
  }
  
  function cmdIndexAll(action){
      if (action == "IndexAll"){
        vUrl = "ShowPage?Template=apps/sis/templates/alert&UseFM=yes&keyword=${tr.Mnu_ConfirmBUILDALLIndexes}";
        vUrl += "&action=url:SisManager?Action=IndexAll";
        vUrl += ";Template=../apps/sis/templates/message.htm";
        vUrl += ";TemplateRedirect=" + vFramePhantom.templateRedirect;
        vUrl += ";IndexName=" + vFramePhantom.indexName;
        window.open(vUrl,'mainSis');
      }
      else if (action == "InitAllIndex"){
        vUrl = "ShowPage?Template=apps/sis/templates/alert&UseFM=yes&keyword=${tr.Mnu_ConfirmReinitializeAllIndexes}";
        vUrl += "&action=url:SisManager?Action=InitAllIndex";
        vUrl += ";Template=../apps/sis/templates/message.htm";
        vUrl += ";TemplateRedirect=" + vFramePhantom.templateRedirect;
        vUrl += ";IndexName=" + vFramePhantom.indexName;
        window.open(vUrl,'mainSis');
      }
      else if (action == "UnindexAllTables"){
        vUrl = "ShowPage?Template=apps/sis/templates/alert&UseFM=yes&keyword=${tr.Mnu_ConfirmUnBUILDALLIndexes}";
        vUrl += "&action=url:SisManager?Action=UnindexAllTables";
        vUrl += ";Template=../apps/sis/templates/message.htm";
        vUrl += ";TemplateRedirect=" + vFramePhantom.templateRedirect;
        vUrl += ";IndexName=" + vFramePhantom.indexName;
        window.open(vUrl,'mainSis');
      }
      else if (action == "CreateIndex"){
        vUrl = "SisManager?Action=CreateIndex";
        vUrl += "&Template=../apps/sis/templates/message.htm";
        vUrl += "&TemplateRedirect=" + vFramePhantom.templateRedirect;
        vUrl += "&IndexName=" + vFramePhantom.indexName;
        vUrl += "&ParamsModInd=" + paramsModifyIndex;
        vUrl += "&ParamsFsFolders=" + $.toJSON(paramsFsFolders);
        window.open(vUrl,'mainSis');
      }
  }

 function AddSelectedTablesToIndex() {
    if (vFramePhantom.currentIndex != null) {
      vFramePhantom.currentIndex.AddSelectedTablesToIndex();
    }
  }

  function RemoveSelectedTablesFromIndex() {
     if (vFramePhantom.currentIndex != null) {
       vFramePhantom.currentIndex.RemoveSelectedTablesFromIndex();
    }
  }
  
  /*function selectAllCheckbox1()
  {
    document.getElementById('selectAll').removeAttribute('checked');;
    for (var i = 0; i < RSTable.getTables().length; i++) {
      var obj = RSTable.getTables()[i];
      var field = document.getElementById(obj.id);
      field.click();
    }
  }*/
  
  function selectAllCheckbox(){
    var fields = RSTable.getTables();
    var field;

    if (checkflag == "false") {
      field = document.getElementById('selectAll');
      field.checked = true;
      field.setAttribute('checked', true);
      for (var i = 0; i < fields.length; i++)
      {
        var obj = fields[i];
        field = document.getElementById(obj.id);
        field.checked = true;
        field.setAttribute('checked', true);
      }
      checkflag = "true";
      return "Tout decocher";
     }
     else
     {
        field = document.getElementById('selectAll');
        field.checked = false;
        field.removeAttribute('checked');
        for (var i = 0; i < fields.length; i++)
        {
          var obj = fields[i];
          field = document.getElementById(obj.id);
          field.checked = false;
          field.removeAttribute('checked');
        }
        checkflag = "false";
        return "Tout cocher";
    }
  }

  function modifyActiveIndex(){
    try {
      if (vFramePhantom.indexName != undefined && vFramePhantom.indexName != '') {
        //var zUrl = "GetRecords?DBName=dPortal&TableName=CSFTPAR&Template=../apps/sis/templates/index_update.htm";
        /*var zUrl = "SisManager?Action=GetModifiedIndex";
        zUrl = zUrl + "&indexName=" + vFramePhantom.indexName;
        zUrl = zUrl + "&TemplateRedirect=index_update.htm";
        window.open(zUrl,"mainSis");*/
        window.open("SisManager?Action=GetModifiedIndex&Template=../apps/sis/templates/index_update.htm&IndexName=" + vFramePhantom.indexName, "mainSis");
      }
      else {
        alert('${tr.SelectIndex}');
      }
    }
    catch (e) {
      alert('${tr.SelectIndex}');
    }
  }
  
  function reloadIndexList(currIndex) {
    //var vUrl = "GetRecords?Template=/apps/sis/templates/index_list.htm&IndexRank=" + currIndex + "&indexName=" + vFramePhantom.currentIndex.getIndexName();
    var vUrl = "SisManager?Action=GetIndexList&Template=/apps/sis/templates/index_list.htm&IndexRank=" + currIndex + "&indexName=" + vFramePhantom.currentIndex.getIndexName();
    checkAddSecurityToken();
    window.parent.frames.mainSis.document.location=window.__ESSecurity.addSecurityToken(vUrl);
  }

  function reloadmanageMain(currIndex) {
      //var vUrl = "GetRecords?Template=/apps/sis/templates/manage_main.htm&IndexRank=" + currIndex + "&indexName=" + vFramePhantom.currentIndex.getIndexName() + "&CurrIndex=" + vFramePhantom.currentIndex.indexDkey;
      var vUrl = "SisManager?Action=GetIndexList&Template=apps/sis/templates/manage_main.htm&IndexRank=" + currIndex + "&indexName=" + vFramePhantom.currentIndex.getIndexName() + "&CurrIndex=" + vFramePhantom.currentIndex.indexDkey;
     // window.parent.frames.mainSis.document.location=vUrl;
      window.open(vUrl, 'mainSis');
  }
  
  function getSelectedOption (elt) {
    for (var j=0 ; j < elt.options.length ; j++) {
       if (elt.options[j].selected == true) {
        break;
      }
    }
    return elt.options[j];
  }
  
  function showMenuIndexation () {
    var ret;

    ret = showIndex("BUILDALL");
    if (!ret) {
      ret = showIndex("INITALL");
      if (!ret) {
        showIndex("BUILD");
        showIndex("INIT");
      }
    }
  }
  
  function showMenuEditer () {
    var ret;
    vFramePhantom.initSis();
    /*ret = showIndex("CREATE");
    if (!ret) {*/
      showIndex("MODIFY");
      showIndex("DELETE");
    //}
  }

  function showIndex(ruleName) {
    var ret = false;

    if ("${se.usercode}".toLowerCase() != "admin" &&  "${sd.SisSecurity}" == "true") {
      ListRight = vFramePhantom.xmlRights.getElementsByTagName(ruleName);
      if (ruleName != "CREATE" && ruleName != "INCINDEX"
                  && ruleName != "BUILDALL" && ruleName != "INITALL" && ruleName != "RIGHTS")
      {
        for (var j=0 ; j < ListRight.length ; j++) {
         var rec = ListRight[j];
         if (rec.nodeName == ruleName) {
            var value = rec.firstChild.nodeValue;
            var indexDkey = rec.getAttribute("indexDkey");
            var theRightDiv = 'divIndexSet.RS1.R' + indexDkey;
            var obj = document.getElementById(theRightDiv);
            if (obj != null) {
              if (value == "true") {
                  obj.style.display = "block";
                  continue;
              }
            }
          }
        }
      }
      else if (ruleName!="RIGHTS") {
        var rec = ListRight[0];
        if (rec && rec.nodeName == ruleName) {
        var value = rec.firstChild.nodeValue;
          if (value == "true") {
            for (var j=0 ; j < vFramePhantom.arrayIndexDkey.length ; j++) {
              var theRightDiv = 'divIndexSet.RS1.R' + vFramePhantom.arrayIndexDkey[j];
              var obj = document.getElementById(theRightDiv);
              if (obj != null) {
                obj.style.display = "block";
                ret = true;
              }
            }
          }
        }
      }
      else {
          var rec = ListRight[0];
          if (rec && rec.nodeName == ruleName) {
              for (var j=0 ; j < rec.childNodes.length ; j++) {
                  var child = rec.childNodes[j];
                  if (child.nodeType==1) {
                      showIndex(child.nodeName);
                  }
              }
          }
      }
    }
    else {
      for (var j=0 ; j < vFramePhantom.arrayIndexDkey.length ; j++) {
        var theRightDiv = 'divIndexSet.RS1.R' + vFramePhantom.arrayIndexDkey[j];
        var obj = document.getElementById(theRightDiv);
        if (obj != null) {
          obj.style.display = "block";
        }
      }
    }
    return ret;
  }
	
	function ManageRedirect(){
	  var inputList = document.getElementsByTagName('INPUT');
		for(var i=0 ; i<inputList.length ; i++){
		  if(inputList[i].type == "radio" && inputList[i].checked == true){
			  var indexKey = inputList[i].getAttribute('csIndexDkey');
			  setActiveIndex(indexKey);
			}
		}
	}
