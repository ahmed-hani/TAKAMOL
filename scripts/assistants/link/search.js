var FIELD = null;

function update() {
  var RSSelection = window.parent.frames['frmAssistantLink_selection'].RS;
  FIELD.setControlValue(RSSelection);
  var target =  window.parent;
  Assistants.closeAssistant(target);
}

function doOnload() {
  /* Checking if we can put the focus on the text input */
  var searchInput = document.getElementById("Request");
  if(searchInput) {
      searchInput.focus();
  }
  
  RECORD = new Record();
  RECORD.init('R1', Record.MODE_SEARCH_SQL);
  var target =  window.parent;
  FIELD = Assistants.getCurrentField(target);

  initLabelField();
  var returnField = initReturnField();

  var isSelfLink = isSelfLinked(RECORD, returnField);
  initDistinct(isSelfLink, returnField);
  initToolBar(isSelfLink);
  document.getElementById('Request').focus();
  

  
  var url = "GetForm?DBName=" + RECORD.getDBName();
  url += "&TableName="  + RECORD.getTableName();
  url += "&ReturnField="  + returnField;
  url += "&Template=assistants/link/returnField.htm";
  
   if (FIELD.isMulti()) {
      var xmlHttp = XmlHttp.create();
      xmlHttp.open('POST', url , true);
      xmlHttp.setRequestHeader('charset', 'UTF-8');
      xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
      xmlHttp.onreadystatechange = function() {
          if (xmlHttp.readyState == 4) {
              document.getElementById("ReturnFieldContainer").innerHTML=xmlHttp.responseText;
              initSelection(returnField);
          }
      };
      xmlHttp.send( null );
  }
}

function initSelection(returnField) {
      var form = document.forms.selection;
      
      var recReturnField = new Record();
      recReturnField.init('R2', Record.MODE_SEARCH_SQL);
      var rf = recReturnField.getField(returnField);
      var realValues = FIELD.getRealValues();
      
      var fieldSqlValue= null;
      //check numeric value
      var checkedValues = realValues;
      if (rf.getType()==ESField.TYPE_NUMERIC) {
          checkedValues = [];
          for (var i=0; i<realValues.length; i++) {
              var v = realValues[i];
              if (rf.isNumeric(v)) {
                  checkedValues.push(v);
              }
          }
      }
      if (checkedValues.length>0) {
          rf.setValueFromArray(checkedValues);
          fieldSqlValue = rf.getSQLValue();
      }
      
      
      if (fieldSqlValue) {
          form.Where.value =  FIELD.getCurrentControl().getReturnField() + " in (" + fieldSqlValue + ")";
          form.RealValue.value = escape(FIELD.getRealValue());
          form.Separator.value = FIELD.getSeparator();
          if (form.FieldList) {
              var labelfield = getLabelField();
              if(returnField == labelfield){
                  form.FieldList.value = returnField + ", ${CSUKFIELD}";
              }else{
                  form.FieldList.value = returnField + "," +  labelfield + ", ${CSUKFIELD}";
              }
          }
      }
      else {
          //For empty Results
          form.Where.value = "1>2";
      }
      form.submit();
}

function getLabelField() {
  var labelField = null;
  var control = FIELD.getCurrentControl();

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
  var returnField = "";
  var control = FIELD.getCurrentControl();
  if (control) {
    var returnField = control.getReturnField();
    document.forms.selection.ReturnField.value = returnField;
  }
  return returnField;
}


function getOrderBy(labelField) {
  var orderBy = "";
  var control = FIELD.getControl();
  if (control) {
    orderBy = control.getParam("OrderBy", "");
  }
  return orderBy;
}

function initLabelField() {
  var labelField = getLabelField();
  if (labelField) {
    document.forms.sqlForm.FieldLabel.value = labelField;
    document.forms.sqlForm.OrderBy.value = getOrderBy(labelField);

    document.forms.ftForm.FieldLabel.value = labelField;
    document.forms.ftForm.OrderBy.value = getOrderBy(labelField);

    document.forms.selection.FieldLabel.value = labelField;
  }
}


function isSelfLinked(RECORD, returnField) {
   var record = FIELD.getRecord();
   return (   record.getDBName() == RECORD.getDBName()
           && record.getTableName() == RECORD.getTableName()
           && FIELD.getName() == returnField);

  }

function initDistinct(isSelfLink, returnField) {
  var inputDistinct = getInputHidden("Distinct");
  var inputIndicator = getInputHidden("Indicator");
  var inputFieldList = getInputHidden("FieldList");
  var inputOrderBy = getInputHidden("OrderBy");
  if (isSelfLink) {
     inputDistinct.value="yes"
     inputIndicator.value="FieldList"
     inputFieldList.value=returnField;
     inputOrderBy.value=getInputHidden("FieldLabel").value;

  }
  else {
     inputDistinct.value="no"
     inputIndicator.value=""
     inputFieldList.value="min"
  }
}


function getInputHidden(name) {
  var form = document.forms.sqlForm;
  var inputHidden = form[name];
  if (!inputHidden) {
     inputHidden = document.createElement("INPUT");
     inputHidden.type = "hidden";
     inputHidden.name = name;
     form.appendChild(inputHidden);
  }
  return inputHidden;
}

function initToolBar (isSelfLink) {
  if (FIELD.isMulti()) {
    document.getElementById("TLB.SAVE").style.display = "";
  }
  var control = FIELD.getCurrentControl();
  if (control) {
    //get the default mode
    var defaultMode = null;
    if(isSelfLink) {
      defaultMode = "SQL";
      document.getElementById("TLB").style.display = "none";
      var obj = document.getElementById("SEARCHMODE");
      if (obj) {
          obj.style.display = "none";
      }
    }
    else {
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
        default :
          defaultMode = control.getParam("DefaultSearchMode", "SQL")
          break;
    }
    defaultMode = defaultMode.toUpperCase();
    }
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
    //init search modes
    changeSearchMode(defaultMode);
  }
}

function changeSearchMode(searchMode) {
  var obj = document.getElementById('Request');
  var objImgFT=document.getElementById('TLB.MODE_FT.IMG');
  var objImgFTEE = document.getElementById("TLB.MODE_FT.EE.IMG");
  var objImgSQL=document.getElementById('TLB.MODE_SQL.IMG');
  if (searchMode.indexOf("FT")==0) {
    objImgFT.style.color = "#ffab4c";
    objImgFT.style.textDecoration = "underline";
    objImgSQL.style.color = "#606060";
    objImgSQL.style.textDecoration = "none";
    if (searchMode == "FT_EE" || isExactExpressionMode()) {
      setExactExpressionMode(true);
    }
    RECORD.setMode(Record.MODE_SEARCH_FT);
  }
  else {
    objImgFT.style.color = "#606060";
    objImgSQL.style.color = "#ffab4c";
    objImgFT.style.textDecoration = "none";
    objImgSQL.style.textDecoration = "underline";
    objImgFTEE.style.opacity = "0.4";
    RECORD.setMode(Record.MODE_SEARCH_SQL);
  }
}

function changeExactExpressionMode() {
  if (RECORD.getMode() == Record.MODE_SEARCH_FT) {
    setExactExpressionMode(!isExactExpressionMode());
  }
}

function setExactExpressionMode(state) {
  var isExactExpression = "no"
  isExactExpressionState = "0.4";
  if (state) {
   isExactExpression = "yes";
   isExactExpressionState = "1";
  }
  var obj = document.getElementById("TLB.MODE_FT.EE.IMG");
  obj.setAttribute("csExactExpression", isExactExpression);
  obj.style.opacity = isExactExpressionState;
}

function isExactExpressionMode() {
  var ret = false;
  var obj = document.getElementById("TLB.MODE_FT.EE.IMG");
  if (obj.getAttribute("csExactExpression") == "yes"){
    ret =true;
  }
  return ret;
}


var REQUESTS = new Array();
var REQUESTINDEX = 0;
function sendQuery(e){

  var obj = e.srcElement;
  if (!obj) {
    obj = e.target;
  }
  var criteria = obj.value;
  var query=criteria.replace(/^\s+|\s+$/g, '');
    if (criteria.length >0) {
    REQUESTS.push(query);
    setTimeout('sendLastestQuery()', 500);
  }
}



function sendLastestQuery() {

  if(REQUESTINDEX==REQUESTS.length-1) {
    window.open("ShowPage?Template=Records/wait.htm", "frmAssistantLink_result"),
    sendQueryToServerAndClean();
  }
  else {
    REQUESTINDEX++;
  }

}


function sendQueryToServerAndClean() {
   sendQueryToServer(REQUESTS[REQUESTINDEX]);
   REQUESTS = new Array();
   REQUESTINDEX=0;
}



function sendQueryToServer(criteria){
    var obj = document.getElementById('Request');
    var simpleSearch = obj.getAttribute("csSimpleSearch");
    if (RECORD.getMode() == Record.MODE_SEARCH_SQL) {
        if(criteria.length == 0 || criteria.lastIndexOf('%') != criteria.length-1) {
            criteria += '%';
        }
    }
    else { //FT
        if (isExactExpressionMode()) {
            criteria = '"' + criteria + '"';
        }
        else if(criteria.length == 0 || (criteria.lastIndexOf('*') != criteria.length-1 && criteria != "%" )) {
            criteria += '*';       
        }    
    }

    var allFields = false;
    var searchFields= [];
    //called by field.help
    if (simpleSearch) {
        var field = RECORD.getField(getLabelField());
        searchFields.push(field);
    }
    else {
        //analyze search fields control
        var searchFieldsName = FIELD.getCurrentControl().getSearchFields();
        if (searchFieldsName) {
            for (var i=0; i<searchFieldsName.length; i++) {
                var field = RECORD.getField(searchFieldsName[i]);
                searchFields.push(field);
            }
        }
        //search on all fields
        else {    
            allFields = true;
            searchFields = RECORD.getAllFields();
        }
    }

    var criteriaXML = "";
    var interoperator = false;
    if (allFields) {
        criteriaXML = "<CRITERION_SIMPLE><![CDATA[" + criteria + "]]></CRITERION_SIMPLE>"; 
    }
    else {
        for (var i=0; i<searchFields.length; i++) {
            var field = searchFields[i];
            if (field && field instanceof ESField) {
                criteriaXML += "<CRITERION><FIELD>" + field.getName() + "</FIELD><OPERATOR>EQ</OPERATOR><VALUE><![CDATA[" + criteria + "]]></VALUE></CRITERION>";
                if(!interoperator && i > 0){
                    interoperator = true;
                }
            }
        }
    }
    if(interoperator){
        criteriaXML = criteriaXML + "<INTEROPERATOR><![CDATA[ OR ]]></INTEROPERATOR>" ;
    }
    
    criteriaXML = "<CRITERIA>" + criteriaXML + "</CRITERIA>";

    var form = null;
    //SQL mode
    if (RECORD.getMode() == Record.MODE_SEARCH_SQL) {
        form = document.forms.sqlForm;
        var criterionFilter = "";
        if(form.FilterQuery){
            var filter = form.FilterQuery.value;
            if (filter) {              
                criterionFilter = "<CRITERION_FILTER><![CDATA[" + filter + "]]></CRITERION_FILTER>"; 
            }
        }
        var query = "<CRITERIA>" + criterionFilter + criteriaXML + "</CRITERIA>"; 
        form.Where.value=query;
    }

    //FT mode
    else {
       
        form = document.forms.ftForm;
        form.Query.value  = criteriaXML;

        if(form.FilterQuery){
            var filterFT = form.FilterQuery.value;
            if(filterFT){
                form.Where.value=filterFT;
            }
        }
    }

    var sOccParam = FIELD.getCurrentControl().getParam("Occurences", "true");
    if (sOccParam == "true") {
        form.OccDBName.value = FIELD.getRecord().getDBName();
        form.OccTableName.value = FIELD.getRecord().getTableName();
        form.OccFieldName.value = FIELD.getName();
    }
    form.QueryMode.value = RECORD.getMode();
    form.Occurences.value = sOccParam;

    form.submit();
    //needed for chrome, but remove focus on request object with IE
    window.focus();
    //so needed for IE
    obj.focus();
}



function addRecord(dbName, tableName, sPrfURI) {
  var url = "ShowPage?UseFM=yes&Template=Records/frmOneRecord&DBName=";
  url += dbName + "&TableName=" + tableName;
  url += "&ContextParams=R.ProfileURI="+sPrfURI+";R.ProfileContext="+FIELD.getRecord().getProfileContext();


  var assistant = new Assistants(document);
  assistant.init(null);
  assistant.setModal(true);
  assistant.setMinSize(600, 800);

  assistant.setUrl(url);
  assistant.show();

  //window.open (url, '_blank');
}
