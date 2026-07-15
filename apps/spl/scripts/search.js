var RECORD = null;
var FIELD = null;

function update() {
  var RSSelection = window.parent.frames['frmAssistantLink_selection'].RS;
  //alert(RSSelection.getObj().outerHTML);
  FIELD.setControlValue(RSSelection);
  var target =  window.parent;
  Assistants.closeAssistant(target);
}

function doOnload() {
  RECORD = new Record();
  RECORD.init('R1')
  var target =  window.parent;
  FIELD = Assistants.getCurrentField(target);
  initLabelField();
  initReturnField();
  initToolBar();
  document.getElementById('Request').focus();
  //window.parent.parent.location ="http://www.yahoo.fr"

  var fieldSqlValue = FIELD.getSQLValue();
  var form = document.forms.selection
  if (FIELD.isMulti()) {
    if (fieldSqlValue ) {
      form.Where.value =  FIELD.getControl().getReturnField() + " in (" + fieldSqlValue + ")";
      form.RealValue.value = FIELD.getRealValue();
      form.Separator.value = FIELD.getSeparator();
    }
    else {
      //For empty Results
      form.Where.value = "1>2";
    }
    form.submit();
  }
}

function getLabelField() {
  var labelField = null;
  var control = FIELD.getControl();
  if (control) {
    var returnField = control.getReturnField();
    var labelField = returnField;
    var srcFields = control.getSrcFields();
    if (srcFields && srcFields.length > 0) {
      labelField = srcFields[0];
    }
  }
  return labelField;
}

function initReturnField() {
  var control = FIELD.getControl();
  if (control) {
    var returnField = control.getReturnField();
    document.forms.selection.ReturnField.value = returnField;
  }
}

function initLabelField() {
  var labelField = getLabelField();
  if (labelField) {
    document.forms.sqlForm.FieldLabel.value = labelField;
    document.forms.sqlForm.OrderBy.value = labelField;

    document.forms.ftForm.FieldLabel.value = labelField;
    document.forms.ftForm.OrderBy.value = labelField;

    document.forms.selection.FieldLabel.value = labelField;

  }
}

function initToolBar () {
  if (FIELD.isMulti()) {
    document.getElementById("TLB.SAVE").style.display = "";
  }
  var control = FIELD.getControl();
  if (control) {
    //get the default mode
    var defaultMode = null;
    switch (FIELD.getMode()) {
      case Record.MODE_UPDATE :
      case Record.MODE_INSERT :
        defaultMode = control.getParam("DefaultSearchModeUpdate");
        if (!defaultMode) {
          defaultMode = control.getParam("DefaultSearchMode", "SQL")
        }
        break;
      case Record.MODE_SEARCH_FT :
        defaultMode = control.getParam("DefaultSearchModeFT", "");
        if (!defaultMode) {
          defaultMode = control.getParam("DefaultSearchMode", "FT")
        }
        break;
      case Record.MODE_SEARCH_SQL :
        defaultMode = control.getParam("DefaultSearchModeSQL");
        if (!defaultMode) {
          defaultMode = control.getParam("DefaultSearchMode", "SQL")
        }
        break;
    }
    defaultMode = defaultMode.toUpperCase();
    /*
    //determine if the user can use the 2 search mode
    var allSearchModeAllow = control.getParam("SearchModeAllowUpdate", "yes");
    if (allSearchModeAllow == "yes") {
      document.getElementById("TLB.MODE_SQL").style.display = "";
      document.getElementById("TLB.MODE_FT").style.display = "";
    }
    else {
      if (defaultMode.indexOf("FT")==0) {
        document.getElementById("TLB.MODE_FT").style.display = "";
      }
      else {
        document.getElementById("TLB.MODE_SQL").style.display = "";
      }
    }
    */
    //init search modes
    changeSearchMode(defaultMode);
  }
}

function changeSearchMode(searchMode) {
/*
  var obj = document.getElementById('Request');
  var objImgFT=document.getElementById('TLB.MODE_FT.IMG');
  var objImgFTEE = document.getElementById("TLB.MODE_FT.EE.IMG");
  var objImgSQL=document.getElementById('TLB.MODE_SQL.IMG');
  if (searchMode.indexOf("FT")==0) {
    objImgFT.src = objImgFT.src.substr(0,(objImgFT.src.length-8)) + '__on.gif';
    objImgSQL.src = objImgSQL.src.substr(0,(objImgSQL.src.length-8)) + '_off.gif';
    if (searchMode == "FT_EE" || isExactExpressionMode()) {
      setExactExpressionMode(true);
    }
    RECORD.setMode(Record.MODE_SEARCH_FT);
  }
  else {
    objImgFT.src = objImgFT.src.substr(0,(objImgFT.src.length-8)) + '_off.gif';
    objImgSQL.src = objImgSQL.src.substr(0,(objImgSQL.src.length-8)) + '__on.gif';
    objImgFTEE.src = objImgFTEE.src.substr(0,(objImgFTEE.src.length-8)) + '_off.gif';
    RECORD.setMode(Record.MODE_SEARCH_SQL);
  }
  */
    RECORD.setMode(Record.MODE_SEARCH_SQL);
}

function changeExactExpressionMode() {
  if (RECORD.getMode() == Record.MODE_SEARCH_FT) {
    setExactExpressionMode(!isExactExpressionMode());
  }
}
/*
function setExactExpressionMode(state) {
  var isExactExpression = "no"
  isExactExpressionState = "_off";
  if (state) {
   isExactExpression = "yes";
   isExactExpressionState = "__on";
  }
  var obj = document.getElementById("TLB.MODE_FT.EE.IMG");
  obj.setAttribute("csExactExpression", isExactExpression);
  obj.src = obj.src.substr(0,(obj.src.length-8)) + isExactExpressionState + '.gif';
}

function isExactExpressionMode() {
  var ret = false;
  var obj = document.getElementById("TLB.MODE_FT.EE.IMG");
  if (obj.getAttribute("csExactExpression") == "yes"){
    ret =true;
  }
  return ret;
}
*/

function sendQuery(e){
  var obj = e.srcElement;
  if (!obj) {
    obj = e.target;
  }
  var criteria = obj.value;
  var simpleSearch = obj.getAttribute("csSimpleSearch");
  var query = "";
  if (criteria.length >0) {
    if (RECORD.getMode() == Record.MODE_SEARCH_SQL) {
      if(criteria.lastIndexOf('%') != criteria.length-1) {
        criteria += '%';
      }
    }
    else { //FT
      if (isExactExpressionMode()) {
          criteria = '"' + criteria + '"';
      }
      else if(criteria.lastIndexOf('*') != criteria.length-1) {
        criteria += '*';
      }
    }

    var searchFields = FIELD.getControl().getSearchFields();
    if (!searchFields) {
      searchFields = new Array(1);
      searchFields[0] = getLabelField();
    }
    for (var i=0; i<searchFields.length; i++) {
      var field = RECORD.getField(searchFields[i]);
      if (field) {
        field.setRealValue(criteria);
      }
      if (simpleSearch) {
        break;
      }
    }
    query = RECORD.getSearchQuery("OR", "OR");
    //alert(query);
    var form = null;
    if (RECORD.getMode() == Record.MODE_SEARCH_SQL) {
      form = document.forms.sqlForm;
      form.Where.value = "";//query;
      var sRefFieldName;
      sRefFieldName = "REFVIEW";
      var idx = RECORD.getDBTable().indexOf("DOCUMENTS");
      if (idx != -1) {
        sRefFieldName = "REF";
      } else {
        idx = RECORD.getDBTable().indexOf("PAGES");
        if (idx != -1) {
          sRefFieldName = "REF";
        } else {
          idx = RECORD.getDBTable().indexOf("LIGNES");
          if (idx != -1) {
            sRefFieldName = "REFLINE";
          }
        }
      }
	  if (query.length > 0) {
		  query = " WHERE " + query;
	  }
      form.Command.value = "SELECT " + FIELD.getName() + ",MAX("+sRefFieldName+") as CSUKFIELD FROM " + RECORD.getDBTable() + query + " GROUP BY " + FIELD.getName() + " ORDER BY " + FIELD.getName();
    }
    else {
      form = document.forms.ftForm;
      form.Query.value  = query;
    }
    form.OccDBName.value = FIELD.getRecord().getDBName();
    form.OccTableName.value = FIELD.getRecord().getTableName();
    form.OccFieldName.value = FIELD.getName();
    form.QueryMode.value = FIELD.getRecord().getMode();
    form.submit();
  }
}



function addRecord(dbName, tableName) {
  var url = "ShowPage?UseFM=yes&Template=Records/frmOneRecord&DBName=";
  url += dbName + "&TableName=" + tableName;
  window.open (url, '_blank');
}
