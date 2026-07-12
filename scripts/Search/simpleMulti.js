
function reset() {
  document.forms.work.reset();
}





function showQuery() {
  try {
    var query = getSearchQuery();
    var div = document.getElementById("CurrentQuery.Div");
    div.style.display = "block";
    var textarea = document.getElementById("CurrentQuery");
    textarea.value = query;
  }
  catch (e) {
    alert(e);
  }
}

function getSearchQuery() {

  var criteria = document.getElementById("SearchCriteria").value;
  var query = "";
  if (!criteria) {
    throw ("Veuillez saisir au moins un critere");
  }
  criteria = criteria.replace(/\s\s+/g," ").replace(/(^\s+|\s+$)/, "")
  query = "((cs_contents:(" + criteria + ")";
  query += " OR cs_docs:(" + criteria + ")";
  query += " OR cs_annots:(" + criteria + "))";
  query += " AND cs_type:db)";
  return escape(query);
}



function getCriteria() {
  return document.getElementById("SearchCriteria").value;
}

function getSaveQuery() {
  var xmlQuery = "";
  var criteria = getCriteria();
  var query = "";
  if (!criteria) {
    throw ("Veuillez saisir au moins un critere");
  }
  xmlQuery = "<CRITERIA><CRITERION_SIMPLE><![CDATA[" + criteria + "]]></CRITERION_SIMPLE></CRITERIA>";
  return xmlQuery
}

function loadCriterionSimple(simpleCriterion) {
  var criteriaObj = document.getElementById("SearchCriteria");
  criteriaObj.value = simpleCriterion.firstChild.nodeValue;
}

function getWords() {
  return getCriteria();
}


function doOnkeyUp(e) {
  if (e.keyCode == 13) {
    send();
  }
}

function send() {
  genericSend();
}

function sendQuery() {
  var form  = document.forms.send;
  var query = getSearchQuery();
  form.Query.value = escape(query);
  form.submit();

  var wnd = window.parent.parent;
  displayResult(wnd);
}

function doOnload() {
  var objQuery = document.getElementById("SearchCriteria");
  if (objQuery) {
    var sQuery = objQuery.value;
    if (sQuery != "") {
      var form  = document.forms.send;
      form.SaveQuery.value = "false";
      sendQuery();
    }
  }
}
function setContextParams() {
  var words = getWords();
  var context = new Context(document.body);
  context.setParams("R.SEARCH_WORDS", words.toString());
  document.forms.send.ContextParams.value = context.getAllParamsString();
}

function  enableSearchForm(state) {
  setDisplay("SearchCriteria_Container", state);
}

