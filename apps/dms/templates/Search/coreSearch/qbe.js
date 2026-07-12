var RECORD = null;
var RECORDTO = null;

function getViewManager() {
  return window.parent.parent.frames['tlb'].getViewManager();
}


function getRecord(recordId) {
  if(RECORD == null){
	  doOnload("", "");
  }
  var record = RECORD;
  if (recordId && recordId != "R1") {
      return RECORDTO;
  }
  return record;
}

function reset() {
    if (RECORD) {
        var fields = RECORD.getNonEmptyFields();
        if (fields) {
            for (var i=0; i<fields.length; i++) {
                fields[i].clear();
            }
        }
    }
    if (RECORDTO) {
        var fields = RECORDTO.getNonEmptyFields();
        if (fields) {
            for (var i=0; i<fields.length; i++) {
                fields[i].clear();
            }
        }
    }
    document.forms.work.reset();//to reset the combos, and the query text area
}



function doOnload(queryMode, queryKey)
{
  if(RECORD == null){
	  RECORD = new Record();
	  if (queryMode== "FT") {
		  queryMode = Record.MODE_SEARCH_FT;
	  }
	  else {
		  queryMode = Record.MODE_SEARCH_SQL;
	  }
	  RECORD.init('R1', queryMode);
	  //init autocomplete only for RECORD because RECORDTO fields are in same form 
	  record_initAutoComplete(RECORD);
	  
	  
	  var fields = RECORD.getAllFields();
	  for (var i=0; i<fields.length; i++) {
		  var field=fields[i];
		  if(field.getRealObj().getAttribute("type") == "checkbox") {
			  document.getElementById(field.getId() + ".Operator").value =  "";
			  field.setEnabled(false);
		  }
		  
		  if (queryMode == Record.MODE_SEARCH_SQL && field.getControl(ControlDetails)) {
			  var operator =   document.getElementById(field.getId() + ".Operator");
			  $(operator).parent().parent().hide();
		  }
		  
	  }
	  RECORDTO = new Record();
	  RECORDTO.init('R2', queryMode);
	  
	  var frmSRT = window.parent.parent.parent.frames['frmSearchAndRecords_tlb'];
	  if(frmSRT && frmSRT.RESULTLIST == true){
		  document.getElementById("button_toList1").style.display = "inline";
		  document.getElementById("button_toList2").style.display = "inline";
	  }
	  
	  if (queryKey) {
		  loadQuery(queryKey);
	  }
	  fillForm();
  }
}


function changeOperator(obj) {
    var idx = obj.id.lastIndexOf('.');
    var fieldId = obj.id.substr(0,idx)
    var field = ESField.getFromId(fieldId);
    var operator = obj.value;

    var fieldTo = RECORDTO.getField(field.getName());




    var isInterval = operator.indexOf('[') >=0 || operator.indexOf(']') >=0  || operator == "{}";
    fieldTo.getObj().style.display =  isInterval?"":"none";


    field.setEnabled(operator)

}



function getSearchQuery(xmlFormat) {
    var query = "";
    var interOperator = document.getElementById('InterOperator').value;
    var intraOperator = document.getElementById('IntraOperator').value;
    //var query = RECORD.getSearchQuery(interOperator, intraOperator);
    if (xmlFormat) {
        query = getSaveQuery();
    }
    else {  
        var fields = RECORD.getAllFields();
        for (var i=0; i<fields.length; i++) {
            var field = fields[i];
            if (field.isEnabled()) {
                var fieldTo = RECORDTO.getField(field.getName());
                var operator = document.getElementById(field.getId()+".Operator").value;
                var criteria =  RECORD.getSearchCriteria(intraOperator, operator, field, fieldTo, false);
                query += (query && criteria)?interOperator:"";
                query += criteria;
            }
        }

        if (RECORD.getMode() == Record.MODE_SEARCH_FT){
            var docsSearchObj = document.getElementById("DocsSearch");
            var docsSearchValue = docsSearchObj.value;
            var docsAnnotsObj = document.getElementById("AnnotsSearch");
            var docsAnnotsValue = docsAnnotsObj.value;
            if (docsSearchValue) {
                if (query) {
                    query = "(" + query + ") " + interOperator + " ";
                }
                query += "(cs_docs:(" + docsSearchValue + "))";
            }
            if(docsAnnotsValue){
                if (query) {
                    query += " " + interOperator ;
                }
                query += " (cs_annots:(" + docsAnnotsValue + "))";
            }
        }
    }
  
    if (!query) {
        throw ("${tr.PleaseEnterASearchCriteria}");
    }
    return query;
}

Record.prototype.getFieldsValues = function() {
    var fieldsValues = new Array();
    var fields = this.getAllFields();
    for (var i=0; i<fields.length; i++) {
      var field =  fields[i];
      if (field.isModified() || !field.isEnabled()) {
         var values = field.getVisibleValues();
         if (values.length==0) {
          values = field.getRealValues();
         }
         fieldsValues[field.getName()] = values;
      }
    }
    return fieldsValues;
  }


function getWords() {
  var words = new Array();
  // If true, all search terms even though they do not relate to the document
  // are highlighted in the pdf. And regardless of the search mode.
  var highlightInAllMode = false;
  if (highlightInAllMode) {
      /*
       * bug#1491 : ne pas afficher la recherche de mots dans acrobat si le
       * champ DocSearch est vide
       */
      var fields = RECORD.getAllFields();
      for ( var i = 0; i < fields.length; i++) {
          var field = fields[i];
          words = words.concat(getWordsValues(field));
      }

      if (RECORD.getMode() == Record.MODE_SEARCH_FT) {
          var docsAnnotsObj = document.getElementById("AnnotsSearch");
          val = docsAnnotsObj.value;
          if (val != "") {
              words = words.concat(val);
          }
      }
  }
  
  if (RECORD.getMode() == Record.MODE_SEARCH_FT){
    var docsSearchObj = document.getElementById("DocsSearch");
    var val = docsSearchObj.value;
    if (val != "") {
        words = words.concat( val);
    }
  }

  var isFullText = (RECORD.getMode() == Record.MODE_SEARCH_FT);
  return cleanWords(words, isFullText);
}

function getSaveQuery() {
	var xmlQuery = "";
  var intraOperator = document.getElementById("IntraOperator").value;
  xmlQuery += "<INTRAOPERATOR>" + intraOperator + "</INTRAOPERATOR>";
  var interOperator = document.getElementById('InterOperator').value;
  var fields = RECORD.getModifiedFields();
  if (RECORD.getMode() == Record.MODE_SEARCH_FT){
      fields = RECORD.getNonEmptyFields();
  }
  debugger;
  for (var i=0; i<fields.length; i++) {
    var field = fields[i];
    var fieldTo = RECORDTO.getField(field.getName());
    var operator = document.getElementById(field.getId() + ".Operator").value;
    var xmlCriterion = getSaveCriterion(field, fieldTo, operator, interOperator);
    if (!xmlCriterion) {
        var objToSelect = field.getAssistObj();
        objToSelect.focus();
        throw "Veuillez entrer au moins un critere"
    }
    xmlQuery+=xmlCriterion;
  }
  xmlQuery+=getSaveCriterionDocs(interOperator);
  xmlQuery+=getSaveCriterionAnnots(interOperator);
  if (!xmlQuery) {
    throw ("${tr.PleaseEnterASearchCriteria}");
  }
  xmlQuery = "<CRITERIA>" + xmlQuery + "</CRITERIA>";
  //alert(xmlQuery);
  return xmlQuery;
}



function loadOneCriterion(eltField, eltOperator, eltValues, eltInterOperator) {
  var field = RECORD.getField(eltField.firstChild.nodeValue);
  loadValues(eltValues, field);
  var operatorObj = document.getElementById(field.getId()+".Operator");
  loadOperator(eltOperator, operatorObj);
  changeOperator(operatorObj)

  var interOperatorObj = document.getElementById('InterOperator');
  loadOperator(eltInterOperator, interOperatorObj);


}

function loadIntraOperator(eltIntraOperator) {
  var intraOperatorObj = document.getElementById('IntraOperator');
  loadOperator(eltIntraOperator, intraOperatorObj);
}



function loadValues(eltValues, field) {
  var eltValue = eltValues.firstChild;
  while (eltValue) {
    if (eltValue.nodeType == 1) {
      switch (eltValue.nodeName)
      {
          case "FROM":
            loadValue(eltValue, field);
            break;
          case "TO":
            loadValue(eltValue, RECORDTO.getField(field.getName()));
            break;
      }
    }
    eltValue = eltValue.nextSibling;
  }
}




function doOnkeyUp(e) {
  var toSend = true;
  if(e.target && e.target.nodeName && e.target.nodeName == 'TEXTAREA'){
         toSend = false;
  }else if (window.event && window.event.srcElement.nodeName == 'TEXTAREA'){
         toSend = false;
  }
  
  if(toSend && e.keyCode == 13){
    send();
  } 
  else {
    genericOnkeyup(e);
  }
}

function send() {
  genericSend()
}

function sendQuery(query) {
  var form  = document.forms.send;
  if (RECORD.getMode() == Record.MODE_SEARCH_FT){
    form.Query.value = query;
  }
  else {
    form.Where.value = query;
  }
  form.submit();

  var wnd = window.parent.parent.parent;
  displayResult(wnd);
}


function setContextParams() {
  var words = getWords();
  if (words && (words.length > 0)) {
     var context = RECORD.getContext();
     context.setParams("R.SEARCH_WORDS", words.toString());
     document.forms.send.ContextParams.value = context.getAllParamsString();
  }
}

function  enableSearchForm(state) {
  setDisplay("fieldsTable", state);
  setDisplay("Operator_Container", state);
}

function getSearchRecords() {
    var searchRecords = new Array(RECORD, RECORDTO);
    return searchRecords;
}

function toolbarAction(obj){
    var toolbarFrame = window.parent.frames['frmQbe_tlb'];
    var toolbarAction = obj.getAttribute("csAction");
    toolbarFrame.eval(toolbarAction);
}

function fillForm(){
	var xmlQuery = decodeURIComponent(parent.queryToSend);
	var parser = new DOMParser();
	var wrapper = parser.parseFromString(xmlQuery, "text/html");
	var criterionArray = wrapper.getElementsByTagName('CRITERION');
//	console.clear();
	for(var i=0; i<criterionArray.length; i++){
		var criterion = $(criterionArray[i]);
		var operator = $(criterion.find("operator")).text();
		var field = $(criterion.find("field")).text();
		var value = $(criterion.find("value").find("real")).text();
		var display = $(criterion.find("value").find("visible")).text();
		var control = $("td[csname='"+field+"']");
		var operatorSelectId = $($("#"+field).closest("td")).attr("id")+"-Operator";
		while(operatorSelectId.indexOf(".")!=-1){
			operatorSelectId = operatorSelectId.replace(".","-");
		}
		if($("select[data-id='"+operatorSelectId+"']").length>0){
			$("select[data-id='"+operatorSelectId+"']").val(operator);
		}
		if($(control[0]).find("#"+ field +"_real").length>0){
			$("#"+ field +"_real").val(value);
			if(field.indexOf("DATE") > -1){
				$("#Date_"+field).val(value);
			}else{
				if(display == "" && value != ""){
					$("#"+field).val(value);
				}else{
					$("#"+field).val(display);
				}
			}
			if($(control[0]).find("select").length>0){
				$("td[csname='"+field+"'] select").val(value);
			}
		}else{
			$("#"+field).val(value);
		}
	}
}