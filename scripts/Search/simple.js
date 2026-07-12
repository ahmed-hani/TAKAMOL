var RECORD = null;




function getRecord() {
  return RECORD;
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
    document.forms.work.reset();
}



function doOnload(queryMode, queryKey)
{
  RECORD = new Record();
  if (queryMode== "FT") {
    queryMode = Record.MODE_SEARCH_FT;
  }
  else {
    queryMode = Record.MODE_SEARCH_SQL;
  }
  RECORD.init('R1', queryMode);
  if (queryKey) {
    loadQuery(queryKey);
  }
  if(window.parent.parent.parent.frames['frmSearchAndRecords_tlb'].RESULTLIST == true){
      document.getElementById("button_toList").style.display = "inline";
  }
}




function getCriteria() {
  return document.getElementById("SearchCriteria").value;
   
}


function getSearchQuery(xmlformat) {

    var criteria = getCriteria();
    var query = "";
    if (!criteria) {
        throw ("${tr.PleaseEnterAtLeastOneCriterion}");
    } 
    var critRestrictedToSomeFields = false;
    if (RECORD.getMode() == Record.MODE_SEARCH_FT){
        if (criteria.indexOf(':') > -1) {
            query = "(" + criteria + ")";
            critRestrictedToSomeFields = true;
        }
        else {
            if ("${sd.SimpleSearchOnCSContent}" != "false"){
                query = "cs_contents:(" + criteria + ")";
            }
            else {
                query = RECORD.getSearchQuery("OR", "OR");
            }
            query += " OR cs_docs:(" + criteria + ")";
            query += " OR cs_annots:(" + criteria + ")";
        }
    }
    else {
        if (xmlformat) {
            query = getSaveQuery();
        }
        else {
            query = RECORD.getSearchQuery("OR", "OR");
        }
    }

    if (!critRestrictedToSomeFields) {
        var fields = RECORD.getAllFields();
        for (var i=0; i<fields.length; i++) {
            var field = fields[i];
            field.setRealValue(criteria);
        }
    }
    else {
        // when we're in FT search we can have these query
        // TITLE:crisis
        // TITLE: crisis AND BODY:economy
        // in these cases, we're adding criteria on the proper field
        var subQueries = criteria.split(/(\S+):/gi);
        for (var i=1; i<subQueries.length; i=i+2) {
            var fieldName = subQueries[i];
            var subCrit = subQueries[i+1];
            var fieldObj = RECORD.getField(fieldName);
            if (fieldObj) {
                fieldObj.setRealValue(subCrit);
            }
        }
    }
    return query;
}



function getWords() { 
	var isFullText = (RECORD.getMode() == Record.MODE_SEARCH_FT);
	// If true, all search terms even though they do not relate to the document
	// are highlighted in the pdf. And regardless of the search mode.
	var highlightInAllMode = false;
	var words = new Array();
	if (RECORD.getMode() == Record.MODE_SEARCH_FT || highlightInAllMode) {
		words[0] = getCriteria();
	}
	return cleanWords(words, isFullText);
}

function getSaveQuery() {
  var xmlQuery = "";
  var criteria = document.getElementById("SearchCriteria").value;
  if (!criteria) {
    throw ("${tr.PleaseEnterAtLeastOneCriterion}");
  }
  xmlQuery = "<CRITERIA><CRITERION_SIMPLE><![CDATA[" + criteria + "]]></CRITERION_SIMPLE></CRITERIA>"; 
  return xmlQuery;
}

function loadCriterionSimple(simpleCriterion) {
  var criteriaObj = document.getElementById("SearchCriteria");
  criteriaObj.value = simpleCriterion.firstChild.nodeValue;
}



function doOnkeyUp(e) {
  if (e.keyCode == 13) {
    send();  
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
  form.submit()
  
  var wnd = window.parent.parent.parent;
  displayResult(wnd);
}

function setContextParams() {
  var words = getWords();
  var context = RECORD.getContext();
  context.setParams("R.SEARCH_WORDS", words.toString());
  document.forms.send.ContextParams.value = context.getAllParamsString();
}


function  enableSearchForm(state) {
  setDisplay("SearchCriteria_Container", state);
}

function getSearchRecords() {
	var searchRecords = new Array(RECORD, new Record());
	return searchRecords;
}

function toolbarAction(obj){
    var toolbarFrame = window.parent.frames['frmSimple_tlb'];
    var toolbarAction = obj.getAttribute("csAction");
    toolbarFrame.eval(toolbarAction);
}