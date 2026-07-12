  var vFramePhantom = window.parent.frames['phantom'];
  var vFrame = window.parent.frames['menu'];
  var checkflag = "true";

  function setAttribCheck (obj) {}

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
  function initRedirectTemplate(name) {
	  checkAddSecurityToken();
      if (vFramePhantom.currentIndex != null) {
    	  window.parent.frames.menu.document.location=window.__ESSecurity.addSecurityToken("ShowPage?Template=apps/core/templates/tablemanagement/index/menu.htm&UseFM=yes&CurrIndex=" + vFramePhantom.currentIndex.indexDkey);
      }
      else {
    	  window.parent.frames.menu.document.location=window.__ESSecurity.addSecurityToken("ShowPage?Template=apps/core/templates/tablemanagement/index/menu.htm&UseFM=yes");
      }
      vFramePhantom.templateRedirect = name;
  }
  
  function initSelectProp(elt){
    // propriétés du type select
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
      vFramePhantom.currentIndex = RSIndex.setCurrentIndexFromRank(currIndex);
      vFramePhantom.indexName = vFramePhantom.currentIndex.indexName;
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
          vUrl = "ShowPage?Template=Admin/AlertAdmin&UseFM=yes&keyword=${tr.Mnu_ConfirmInitSelectedIndex}";
          vUrl += "&action=url:SisManager?Action=InitOneIndex";
          vUrl += ";Template=apps/core/templates/tablemanagement/index/message.htm";
          vUrl += ";IndexName=" + vFramePhantom.indexName;
          window.open(vUrl,'menu');
        }
        else if (action == "IndexOne"){
          var tablesName = vFramePhantom.currentIndex.tablesAssociated;
          var dataBasesName = vFramePhantom.currentIndex.dbnamesAssociated;
            vUrl = "ShowPage?Template=Admin/AlertAdmin&UseFM=yes&keyword=${tr.Mnu_ConfirmIndexSelectedTables}";
            vUrl += "&action=url:SisManager?Action=StartIndexation";
            vUrl += ";Template=apps/core/templates/tablemanagement/index/message.htm";
            vUrl += ";DBName=" + dataBasesName;
            vUrl += ";TablesName=" +tablesName;
            vUrl += ";IndexName=" + vFramePhantom.indexName;
            window.open(vUrl,'menu');
        }
        else if (action == "UnindexOne"){
          var tablesName = vFramePhantom.currentIndex.tablesAssociated;
          var dataBasesName = vFramePhantom.currentIndex.dbnamesAssociated;
              vUrl = "ShowPage?Template=Admin/AlertAdmin&UseFM=yes&keyword=${tr.Mnu_ConfirmUnIndexSelectedTables}";
              vUrl += "&action=url:SisManager?Action=UnindexTables";
              vUrl += ";Template=apps/core/templates/tablemanagement/index/message.htm";
              vUrl += ";DBName=" + dataBasesName;
              vUrl += ";TablesName=" +tablesName;
              vUrl += ";IndexName=" + vFramePhantom.indexName;
              window.open(vUrl,'menu');
        }
        else if (action == "DeleteIndex"){
          var tablesName = vFramePhantom.currentIndex.tablesAssociated;
          var dataBasesName = vFramePhantom.currentIndex.dbnamesAssociated;
          vUrl = "SisManager?Action=DeleteIndex";
          vUrl += "&Template=apps/core/templates/tablemanagement/index/message.htm";
          vUrl += "&Template=apps/core/templates/tablemanagement/index/message.htm";
          vUrl += "&DBName=" + dataBasesName;
          vUrl += "&TablesName=" +tablesName;
          vUrl += "&IndexName=" + vFramePhantom.indexName;
          vFramePhantom.indexName = "";
          vFramePhantom.currentIndex = null;
          window.open(vUrl,'menu');
        }
        else if (action == "ModifyIndex"){
          vUrl = "SisManager?Action=ModifyIndex";
          vUrl += "&Template=apps/core/templates/tablemanagement/index/message.htm";
          vUrl += "&IndexName=" + vFramePhantom.indexName;
          vUrl += "&ParamsModInd=" + escape(paramsModifyIndex);
          window.open(vUrl,'menu');
          }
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
        window.open("SisManager?Action=GetModifiedIndex&Template=apps/core/templates/tablemanagement/index/index_update.htm&IndexName=" + vFramePhantom.indexName, "mainSis");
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
	    var vUrl = "SisManager?Action=GetIndexList&Template=apps/core/templates/tablemanagement/index/index_list.htm&IndexRank=" + currIndex + "&indexName=" + vFramePhantom.currentIndex.getIndexName();
	    checkAddSecurityToken();
	    window.parent.frames.mainSis.document.location=window.__ESSecurity.addSecurityToken(vUrl);
	  }

  function reloadmanageMain(currIndex) {
      var vUrl = "SisManager?Action=GetIndexList&Template=apps/core/templates/tablemanagement/index/manage_main.htm&IndexRank=" + currIndex + "&indexName=" + vFramePhantom.currentIndex.getIndexName() + "&CurrIndex=" + vFramePhantom.currentIndex.indexDkey;
      window.open(vUrl, 'menu');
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
                  && ruleName != "BUILDALL" && ruleName != "INITALL")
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
      else {
        var rec = ListRight[0];
        if (rec.nodeName == ruleName) {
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
