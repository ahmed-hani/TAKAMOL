var RECORD_R1 = null; 
var RECORDSETS = new Array();

function doOnload(queryMode, isGroup, queryKey) { 
	console.log("Asd");
  RECORD_R1 = new Record();
  RECORD_R2 = new Record();
  
  RECORDSETS['RS1'] = new RecordSet('RS1');
  RECORDSETS['RS2'] = new RecordSet('RS2');
  
  if (queryMode== "FT") {
    queryMode = Record.MODE_SEARCH_FT;
  }
  else {
    queryMode = Record.MODE_SEARCH_SQL;
  }
  
  RECORD_R1.init("R1", queryMode);
  RECORD_R1.setAttribute ("isGroup", isGroup);
  
  //init autocomplete only for RECORD_R1 because RECORDSET fields are in same form 
  record_initAutoComplete(RECORD_R1);

  var fields = RECORD_R1.getAllFields();
  for (var i=0; i<fields.length; i++) {
      var field=fields[i];
      if (queryMode == Record.MODE_SEARCH_SQL && field.getControl(ControlDetails)) {
          $("#Record\\.R1\\.FieldsContainer").find("option[value='" + field.getName() + "']").remove();
      }
  }

  RECORD_R2.init("R2", queryMode);
  RECORDSETS['RS1'].setMode(queryMode);
  RECORDSETS['RS2'].setMode(queryMode)
  if (isGroup) {
    initFields(RECORD_R1);
    initFields(RECORD_R2);
  }
  addCriteria();
  if (queryKey) {
    loadQuery(queryKey);
  }
  
  if(window.parent.parent.parent.frames['frmSearchAndRecords_tlb'] && window.parent.parent.parent.frames['frmSearchAndRecords_tlb'].RESULTLIST == true){
      if (document.getElementById("button_toList1")) {
          document.getElementById("button_toList1").style.display = "inline";
      }
      if (document.getElementById("button_toList2")) {
          document.getElementById("button_toList2").style.display = "inline";
      }
  }
  
}




function initFields(record) {
  var fields = record.getAllFields();
  for (var i=0; i<fields.length; i++) {
    var field = fields[i];
    var visibleObj = field.getVisibleObj();
    var realObj = field.getRealObj();
    if (visibleObj) {
      replaceByInput(visibleObj);
      realObj.style.display="none";
    }
    else {
      replaceByInput(realObj);
    }
  }
}

function replaceByInput(obj) {
  var parent = obj.parentNode;
  objInput = document.createElement("INPUT");
  objInput.id = obj.id;
  objInput.size = 50;
  parent.replaceChild(objInput, obj);

}



function getRecordSet(rsId) {
  return RECORDSETS[rsId];
}

function addCriteria() {
  var lastRecordIndex = RECORDSETS['RS1'].getLastRecordIndex(true)+1;
  
  var criteria = RECORD_R1.getObj().cloneNode(true);
  changeCriteriaIds(criteria, lastRecordIndex);
  RECORDSETS['RS1'].getObj().tBodies[0].appendChild(criteria);
  var record = RECORDSETS['RS1'].getRecord(lastRecordIndex);
  record.initFields();
  changeFieldFromRecord(record);
  var recordTo = RECORDSETS['RS2'].getRecord(lastRecordIndex);
  recordTo.initFields();
  
  var prevRecord = RECORDSETS['RS1'].getPrevRecordFromStartRecord(record, false);
  if (prevRecord) {
    var interOperatorObj = document.getElementById(prevRecord.getId()+".InterOperator");
    interOperatorObj.style.display = "block";
    //interOperatorObj.disabled = false;
  }
  
  var nextRecord = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
  //var removeCriteriaObj = document.getElementById(record.getId()+".RemoveCriteria");
  if (!prevRecord && !nextRecord) {
    RECORDSETS['RS1'].setFirstRecordIndex(record.getIndex());
    //removeCriteriaObj.style.display="none";
  }
  else {
    //removeCriteriaObj.style.display="block";
  }
  
  return record;
}

function removeCriteria(obj) {
  var objId = obj.id;
  var idx = objId.lastIndexOf('.');
  var recordId = objId.substr(0, idx);
  var record = Record.getFromId(recordId);
//  var tbody = record.getObj().parentNode;
//  if(tbody.childElementCount == 1)
//	  return;
  if (record.getIndex() == RECORDSETS['RS1'].getFirstRecordIndex()) {
    var nextRecord = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
    if (nextRecord) {
      RECORDSETS['RS1'].setFirstRecordIndex(nextRecord.getIndex());
    }
  }
  var tbody = record.getObj().parentNode;
  
  tbody.removeChild(record.getObj());

  var lastRecord = RECORDSETS['RS1'].getLastRecord(true);
  if (lastRecord) {
    var interOperatorId = lastRecord.getId()+".InterOperator";
    var interOperatorObj = document.getElementById(interOperatorId);
    interOperatorObj.style.display = "none";
    //interOperatorObj.disabled = true;
  }
}

function removeAll() {
  var tbody = RECORDSETS['RS1'].getObj().tBodies[0];
  var childs = tbody.childNodes;
  for (var i=childs.length-1; i>=0; i--) {
    tbody.removeChild(childs[i]);
  }
}

function changeFieldFromRecord(record) {
  var fieldsContainerId = record.getId() + ".FieldsContainer";
  var obj = document.getElementById(fieldsContainerId);
  changeField(obj, record);
}




function changeField(obj, record) {
  var fieldName = obj.value;
  
  if(!record) {
    record = Record.getFromObj(obj);
  }
  var oldFieldName = record.getAttribute("currentFieldName");
  if (oldFieldName) {
    record.getField(oldFieldName).getObj().style.display = "none";
    var fieldTo = getFieldTo(record, oldFieldName);
    fieldTo.getObj().style.display = "none";
  }
  record.setAttribute("currentFieldName", fieldName);
  record.getField(fieldName).getObj().style.display = "block";
  changeOperatorFromRecord(record);

  
  var calendarType = "gregorian";
  if($(obj).closest("tr").find("#Date_"+fieldName)[0]){
	  calendarType = $(obj).closest("tr").find("#Date_"+fieldName)[0].getAttribute("calendartype");
	  //replace the id of the calendar picker in order to set it later using the ID in getSaveQuery
	  $(obj).closest("tr").find("#Date_"+fieldName)[0].id=$(obj).closest("tr").find("#Date_"+fieldName)[0].id+"_"+record.id.replace("RecordSet.RS1.","");
  }
  var calendarLanguage = "${se.language1}".toLowerCase();
  var cal = $.calendars.instance(calendarType, calendarLanguage);
  $(obj).closest("tr").find(".calendarPicker").calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy'});
  $($(obj).closest("tr").find(".calendarPicker")).calendarsPicker('option', { calendar: cal, dateFormat: 'dd/mm/yyyy'});
}

function changeOperatorFromRecord(record) {
  var fieldsOperatorId = record.getId() + ".Operator";
  var obj = document.getElementById(fieldsOperatorId);
  changeOperator(obj, record);
}


function getFieldTo(record, fieldName) {
  var fieldTo = null;
  var recordIndex = record.getIndex();
  var recordTo = RECORDSETS['RS2'].getRecord(recordIndex);
  fieldTo = recordTo.getField(fieldName);
  return fieldTo; 
}

function changeOperator(obj, record) {
  var operator = obj.value;
  
  if(!record) {
    record = Record.getFromObj(obj);
  }
  var fieldName = record.getAttribute("currentFieldName");
  var fieldTo = getFieldTo(record, fieldName);
  if (operator == "[]" || operator == "{}") {
    fieldTo.getObj().style.display = "block";
  } 
  else {
    fieldTo.getObj().style.display = "none";
  }
  
  var fieldFrom = record.getField(fieldName)
  if (operator == "IS NULL" || operator == "IS NOT NULL") {
     fieldFrom.getObj().style.display = "none";
  }
  else {
     fieldFrom.getObj().style.display = "block";
  }
  
  if (record.getMode() == Record.MODE_SEARCH_SQL) {
    if (fieldTo.isMulti()) {
      removeOptions(obj);
    }
    else {
      addOptions(obj)
    }
  }
  
}




function addOptions(obj, insertIndex)
{
  if (obj.options.length < 8) {
    var o =new Option("<=","<=");
    addOption(obj, o, 1)
    
    o =new Option(">=",">=");
    addOption(obj, o, 1)
    
    o =new Option("<","<");
    addOption(obj, o, 1)
    
    o =new Option(">",">");
    addOption(obj, o, 1)
  } 
}

function addOption(obj, option, insertIndex) {
		obj.options.length++;
		for (var i=obj.options.length-1;i>insertIndex;i--) {
			var p=new Option(obj.options[i-1].text,obj.options[i-1].value);
			obj.options[i]=p;
		}
		obj.options[insertIndex]=option;
}



function removeOptions(obj)
{
  if (obj.options.length >= 8) {
    for (var i=4; i>0; i--)
      obj.options[i]=null;
  }		
}






function changeCriteriaIds(obj, recordIndex) {
  if (obj.id) {
      obj.id = obj.id.replace("Record.R1", "RecordSet.RS1.R" + recordIndex);
      obj.id = obj.id.replace("Record.R2", "RecordSet.RS2.R" + recordIndex);
  }
  var child = obj.firstChild;
  while (child) {
    changeCriteriaIds(child, recordIndex);
    child = child.nextSibling;
  }
}




function reset(empty) {
  if (empty) {
    removeAll();
  }
  else {
    document.forms.refresh.submit();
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






function getSearchQuery(xmlformat) {
  var query = "";
  if(RECORD_R1 == null)
	  {
	  doOnload('SQL', '', '');	  
	  }
  var mode = RECORD_R1.getMode();
  
  
 
  if (xmlformat) {
      query = getSaveQuery();
  }
  
  else {
      var isGroup =  RECORD_R1.getAttribute ("isGroup");
      var intraOperator = document.getElementById("IntraOperator").value;
      var record = RECORDSETS['RS1'].getNextRecordFromStartRecord(null, false);
      while (record) {
        var fieldsContainerId = record.getId() + ".FieldsContainer";
        var fieldName = document.getElementById(fieldsContainerId).value;
        var field = record.getField(fieldName);
        var fieldTo = getFieldTo(record, fieldName);
        var fieldOperatorId = record.getId() + ".Operator";
        var operator = document.getElementById(fieldOperatorId).value;
        var searchCriterion = record.getSearchCriteria(intraOperator, operator,  field, fieldTo, isGroup);
        if (!searchCriterion) {
            var objToSelect = field.getAssistObj();
            objToSelect.focus();
            throw "Veuillez entrer au moins un critere";
        }
        searchCriterion = "(" + searchCriterion + ")";
        if (query) {
          var previousRecord = RECORDSETS['RS1'].getPrevRecordFromStartRecord(record, false);
          var interOperator = document.getElementById(previousRecord.getId() + ".InterOperator").value;
          query += query?" " + interOperator + " ":"";
        }
        query+=searchCriterion;
    
        record = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
      }
      if (mode == Record.MODE_SEARCH_FT){
          var docsSearchObj = document.getElementById("DocsSearch");
          var docsSearchValue = docsSearchObj.value;
          var docsAnnotsObj = document.getElementById("AnnotsSearch");
          var docsAnnotsValue = docsAnnotsObj.value;
          if (docsSearchValue) {
            if (query) {
              query = "(" + query + ") OR ";
            }
            query += "(cs_docs:(" + docsSearchValue + "))"
          }
          if(docsAnnotsValue){
            if (query) {
              query += " OR ";
            }
            query += " (cs_annots:(" + docsAnnotsValue + "))";
          }
        }
  }
  
  
  return query;
}


function getWords() {
	var words = new Array();
	// If true, all search terms even though they do not relate to the document
	// are highlighted in the pdf. And regardless of the search mode.
	var highlightInAllMode = false;
	if (highlightInAllMode) {
		var record = RECORDSETS['RS1'].getNextRecordFromStartRecord(null, false);
		while (record) {
			var fieldsContainerId = record.getId() + ".FieldsContainer";
			var fieldName = document.getElementById(fieldsContainerId).value;
			var field = record.getField(fieldName);
			words = words.concat(getWordsValues(field));

			var fieldTo = getFieldTo(record, fieldName);
			words = words.concat(getWordsValues(fieldTo));

			record = RECORDSETS['RS1'].getNextRecordFromStartRecord(record,	false);
		}
	}
	else {
		if (RECORDSETS['RS1'].getMode() == Record.MODE_SEARCH_FT) {
			var docsSearchObj = document.getElementById("DocsSearch");
			var val = docsSearchObj.value;
			if (val != "") {
				words = words.concat(val);
			}
		}
	}
	var isFullText = (RECORD_R1.getMode() == Record.MODE_SEARCH_FT);
	return cleanWords(words, isFullText);
}

function getSaveQuery() {
  var xmlQuery = "";
  var datePickerVal = "";
  
  var isGroup =  RECORD_R1.getAttribute ("isGroup");
  var intraOperator = document.getElementById("IntraOperator").value;
  xmlQuery += "<INTRAOPERATOR>" + intraOperator + "</INTRAOPERATOR>";
  xmlQuery += "<ISGROUP>" + (isGroup=="yes"?"true":"false") + "</ISGROUP>";
  var record = RECORDSETS['RS1'].getNextRecordFromStartRecord(null, false);
  while (record) {
    var fieldsContainerId = record.getId() + ".FieldsContainer";
    var fieldName = document.getElementById(fieldsContainerId).value;
    var field = record.getField(fieldName);
    var fieldTo = getFieldTo(record, fieldName);
    var fieldOperatorId = record.getId() + ".Operator";
    var fieldInterOperatorId = record.getId() + ".InterOperator";
    var operator = document.getElementById(fieldOperatorId).value;
    var interOperatorObj = document.getElementById(fieldInterOperatorId);
    var interOperator = "OR";
    if (!interOperatorObj.disabled) {
        interOperator = interOperatorObj.value;
    }
    var xmlCriterion = getSaveCriterion(field, fieldTo, operator, interOperator);
    
    //SH added as only first row return value
    if(field.getControl() && field.getControl().controlType == "date_picker"){
    	if(field.getRealValue(true) == null || field.getRealValue(true) == ""){
    		if($("#Date_"+fieldName+"_"+record.id.replace("RecordSet.RS1.",""))){
    			datePickerVal = $("#Date_"+fieldName+"_"+record.id.replace("RecordSet.RS1.","")).val();
    			xmlCriterion = xmlCriterion.replace("<REAL><![CDATA[]]></REAL>","<REAL><![CDATA["+datePickerVal+"]]></REAL>");
    		}
    	}
    }
    
    if (!xmlCriterion) {
        var objToSelect = field.getAssistObj();
        objToSelect.focus();
        throw "Veuillez entrer au moins un critere"
    }
    xmlQuery+=xmlCriterion;
    record = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
  }
  xmlQuery+=getSaveCriterionDocs("OR");
  xmlQuery+=getSaveCriterionAnnots("OR");
  xmlQuery = "<CRITERIA>" + xmlQuery + "</CRITERIA>";
  return xmlQuery;
}








function loadOneCriterion(eltField, eltOperator, eltValues, eltInterOperator) {
  var record = addCriteria();
  var selection = eltField.firstChild.nodeValue;
  var fieldName =  getFieldName(record, selection);
  loadField(record, fieldName);
  loadFieldOperator(eltOperator, record);
  loadValues(eltValues, record, fieldName);
  
  var interOperatorId = record.getId() + ".InterOperator";
  var interOperatorObj = document.getElementById(interOperatorId);
  loadOperator(eltInterOperator, interOperatorObj);
}


function loadField(record, fieldName) {
  var fieldContainerId = record.getId() + ".FieldsContainer";
  var obj = document.getElementById(fieldContainerId);
  var options = obj.options;
  for (var i=0; i<options.length; i++) {
    var option = options[i];
    if (fieldName == option.value) {
      option.selected = true;
      changeField(obj, record)
      break;
    }
  }
}


function getFieldName(record, selection) {
  var fields = record.getFieldsFromGroup(selection);
  if (fields.length>0) {
    fieldName = fields[0].getName();
  }
  else {
    fieldName = selection;
  }
  return fieldName;
}


function loadFieldOperator(eltOperator, record) {
  if (eltOperator && eltOperator.firstChild) {
    var operatorId = record.getId() + ".Operator";
    var operatorObj = document.getElementById(operatorId);
    var options = operatorObj.options;
    var operator = eltOperator.firstChild.nodeValue;
    for (var i=0; i<options.length; i++) {
      var option = options[i];
      if (operator == option.value) {
        option.selected = true;
        changeOperator(operatorObj, record)
        break;
      }
    }
  }
}

function loadIntraOperator(eltIntraOperator) {
  var intraOperatorObj = document.getElementById('IntraOperator');
  loadOperator(eltIntraOperator, intraOperatorObj);
}

function loadValues(eltValues, record, fieldName) {
  var eltValue = eltValues.firstChild;
  while (eltValue) {
    if (eltValue.nodeType == 1) {
      switch (eltValue.nodeName)
      {
          case "FROM":
            var fieldFrom = record.getField(fieldName);
            loadValue(eltValue, fieldFrom)
            break;
          case "TO":
            var fieldTo = getFieldTo(record, fieldName);
            loadValue(eltValue, fieldTo)
            break;
      }
    }
    eltValue = eltValue.nextSibling;
  }
}

function send() {
  genericSend()
}

function sendQuery(query) {
  var form  = document.forms.send;
  if (RECORD_R1.getMode() == Record.MODE_SEARCH_FT){
    form.Query.value = query;
  }
  else {
    form.Where.value = query;
  }
  form.submit()
  
  var wnd = window.parent.parent.parent;
  displayResult(wnd);
}

function setContextParams() {
  var words = getWords();
  var context = RECORDSETS['RS1'].getContext();
  context.setParams("R.SEARCH_WORDS", words.toString());
  document.forms.send.ContextParams.value = context.getAllParamsString();
}


function  enableSearchForm(state) {
 setDisplay("Label_Container", state);
 setDisplay("Criteria_Container", state);
 setDisplay("IntraOperator_Container", state);
 setDisplay("SearchOnDocuments_Container", state);
}

function getSearchRecords() {
	var recordFrom = new Record();
	var recordTo = new Record();
	recordFrom.setMode(RECORDSETS['RS1'].getMode());
	recordTo.setMode(RECORDSETS['RS1'].getMode());
	
	var record = RECORDSETS['RS1'].getNextRecordFromStartRecord(null, false);
	while (record) {
		var fieldsContainerId = record.getId() + ".FieldsContainer";
		var fieldName = document.getElementById(fieldsContainerId).value;
		var field = record.getField(fieldName);
		setFieldInRecord(field, fieldName, recordFrom);
		
		var fieldTo = getFieldTo(record, fieldName);
		setFieldInRecord(fieldTo, fieldName, recordTo);
		
		record = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
	}
	
	var searchRecords = new Array(recordFrom, recordTo);
	return searchRecords;
}

function setFieldInRecord(field, fieldName, record) {
	if (field!=null) {
		if (record.fields[fieldName]==null) {
			var newfield = new ESFieldPojo(record, fieldName);
			newfield.setRealValues(field.getRealValues());
			newfield.setVisibleValues(field.getVisibleValues());
			record.fields[fieldName] = newfield;
		}
		else {
			record.fields[fieldName].setRealValues(record.fields[fieldName].getRealValues().concat(field.getRealValues()));
			record.fields[fieldName].setVisibleValues(record.fields[fieldName].getVisibleValues().concat(field.getVisibleValues()));
		}
	}
}

function toolbarAction(obj){
    var toolbarFrame = window.parent.frames['frmExpert_tlb'];
    var toolbarAction = obj.getAttribute("csAction");
    toolbarFrame.eval(toolbarAction);
}


function getRecord(recordId) {
  if(RECORD_R1 == null){
	  doOnload("SQL", "", "");
  }
  var record = RECORD_R1;
  return record;
}