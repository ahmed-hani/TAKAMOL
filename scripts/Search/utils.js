function displaySearch(wnd, reload) {
  if (wnd) {
    var  frmSearchAndRecords_tlb = wnd.frames['frmSearchAndRecords_tlb'];
    frmSearchAndRecords_tlb.displaySearch(reload);
  }
}

function displayResult(wnd) {
  if (wnd) {
    var  frmSearchAndRecords_tlb = wnd.frames['frmSearchAndRecords_tlb'];
    if (frmSearchAndRecords_tlb) {
      frmSearchAndRecords_tlb.displayResult();
    }
  }
}

function genericSend() {
  if (window.parent.doBeforeGenericSend) {
    window.parent.doBeforeGenericSend();
  }
  try {
    window.open("ShowPage?Template=blank", "frmSearchAndRecords_Records"),
    setTimeout("afterClean()", 100);
  }
  catch (e) {
    alert(e);
  }
}

function afterClean() {
  try {
    var query;
    if (isQueryUpdated()) {
      query = escape(document.getElementById("CurrentQuery").value);
    }
    else {
      query = escape(getSearchQuery(true));
    }
  }
  catch (e) {
    alert(e);
  }
  try {
    setContextParams();
  }
  catch (e) {
    alert("Missing (or error into) setContextParams() - " + e);
  }
  if (query != null && query != "") {
	query = encodeQuery(query);  
    sendQuery(query);
  }
}

function encodeQuery(query) {
	return query.replace(/\+/g,"%2B");
}

function closeDiv() {
  document.getElementById("div_queries").style.display="none";
  document.getElementById("div_saveQueries").style.display="none";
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
function openQueries(dbName, tableName, searchType) {
  closeDiv();
  goToTop();
  var div = document.getElementById("div_queries");
  var url = getUrlQueries(dbName, tableName, searchType);
  checkAddSecurityToken();
  div.getElementsByTagName('IFRAME')[0].src = window.__ESSecurity.addSecurityToken(url);
  div.style.display="block";
}


function getUrlQueries(dbName, tableName) {
  var url = "GetRecords?Template=Search/queries&QueryDBName=";
  url += dbName + "&QueryTableName=" + tableName;
  goToTop();
  return url;
}


function openSaveAs() {
  closeDiv();
  goToTop();
  document.getElementById("div_saveQueries").style.display="block";
}




//SAVING FUNCTIONS
function getSaveCriterion(field, fieldTo, operator, interOperator) {
  var xmlCriterion="<CRITERION>\n";
  xmlCriterion+="  <FIELD>" + field.getName() + "</FIELD>\n";
  xmlCriterion+="  <OPERATOR>";
  if (operator) {
    xmlCriterion+="<![CDATA[" + operator + "]]>";
  }
  xmlCriterion+="</OPERATOR>\n";
  xmlCriterion+=getSaveValues(field, fieldTo, operator);
  xmlCriterion+="  <INTEROPERATOR><![CDATA[" + interOperator + "]]></INTEROPERATOR>\n";
  xmlCriterion+="</CRITERION>\n";
  return xmlCriterion;
}


function getSaveValues(field, fieldTo, operator) {
  var xmlValue="  <VALUE>\n";
  xmlValue+=getSaveValue(field, "FROM");
  if (operator && (operator.indexOf('[') >=0 || operator.indexOf(']') >=0  || operator == "{}")) {
    xmlValue+=getSaveValue(fieldTo, "TO");
  }
  xmlValue+="  </VALUE>\n";
  return xmlValue;
}



function getSaveValue(field, tagName) {
  var xmlValue="    <" + tagName + ">\n";
  xmlValue+="      <REAL><![CDATA[" + field.getRealValue(true) + "]]></REAL>\n"
  xmlValue+="      <VISIBLE><![CDATA[" + field.getVisibleValue(true) + "]]></VISIBLE>\n"
  xmlValue+="    </" + tagName + ">\n";

  return xmlValue;
}

function getSaveCriterionDocs(interOperator) {
  var xmlCriterion = "";
  var docSearchValue = null;
  var docSearchObj = document.getElementById('DocsSearch');
  if (docSearchObj) {
    docSearchValue = docSearchObj.value;
  }
  if (docSearchValue) {
    xmlCriterion+="  <CRITERION_DOCS>\n";
    xmlCriterion+="    <VALUE>\n";
    xmlCriterion+="      <FROM>\n";
    xmlCriterion+="       <REAL><![CDATA[" + docSearchValue + "]]></REAL>\n";
    xmlCriterion+="      </FROM>\n";
    xmlCriterion+="    </VALUE>\n";
    xmlCriterion+="  <INTEROPERATOR><![CDATA[" + interOperator + "]]></INTEROPERATOR>\n";
    xmlCriterion+="  </CRITERION_DOCS>\n";
  }
  return xmlCriterion;
}


function getSaveCriterionAnnots(interOperator) {
    var xmlCriterion = "";
    var annotSearchValue = null;
    var annotSearchObj = document.getElementById("AnnotsSearch");
    if (annotSearchObj) {
      annotSearchValue = annotSearchObj.value;
    }
    if (annotSearchValue) {
      xmlCriterion+="  <CRITERION_ANNOTS>\n";
      xmlCriterion+="    <VALUE>\n";
      xmlCriterion+="      <FROM>\n";
      xmlCriterion+="       <REAL><![CDATA[" + annotSearchValue + "]]></REAL>\n";
      xmlCriterion+="      </FROM>\n";
      xmlCriterion+="    </VALUE>\n";
      xmlCriterion+="  <INTEROPERATOR><![CDATA[" + interOperator + "]]></INTEROPERATOR>\n";
      xmlCriterion+="  </CRITERION_ANNOTS>\n";
    }
    return xmlCriterion;
  }

//LOADING FUNCTIONS
/**/

function getEltCriteria (queryKey) {
  var eltCriteria = null;
  var url=  "GetRecords?DBName=dPortal&TableName=CSQUERIES&FieldList=all&Keys=" + queryKey
  var xmlHttp = XmlHttp.create();
  xmlHttp.open("POST", url, false);
  xmlHttp.send(null);
  //alert(xmlHttp.responseText);
  var queryName = "";
  var doc = xmlHttp.responseXML;
  if (doc.documentElement) {
    var elts = doc.getElementsByTagName('CONTENT');
    if (elts.length >0) {
      eltCriteria = elts.item(0).firstChild;
    }
    elts = doc.getElementsByTagName('QUERYNAME');
      if (elts.length >0) {
        queryName = elts.item(0).firstChild.nodeValue;
    }
    window.parent.frames[0].setCurrentQuery(queryKey, queryName);
  }
  return eltCriteria;
}

function loadQuery(queryKey){
  reset(true);
  eltCriteria = getEltCriteria (queryKey)
  var child = eltCriteria.firstChild;
  while (child) {
    if (child.nodeType == 1) {
      switch (child.nodeName)
      {
        case "CRITERION":
          if (this.loadCriterion) {
            loadCriterion(child);
          }
          break;
        case "INTRAOPERATOR":
          //To define for each search Template
          if (this.loadIntraOperator) {
            loadIntraOperator(child);
          }
          break;
        case "CRITERION_SIMPLE":
          //To define for each search Template
          if (this.loadCriterionSimple) {
            loadCriterionSimple(child);
          }
          break;
        case "CRITERION_DOCS":
          if (this.loadCriterionDocuments) {
            loadCriterionDocuments(child);
          }
          break;
      }
    }
    child = child.nextSibling;
  }
  
  
}

function loadCriterion(eltCriterion) {
  var param = eltCriterion.firstChild;
  var eltField = null;
  var eltOperator = null;
  var eltValues = null;
  var eltInterOperator = null;
  while (param) {
    if (param.nodeType == 1) {
      switch (param.nodeName)
      {
        case "FIELD":
          eltField = param;
          break;
        case "OPERATOR":
          eltOperator = param;
          break;
        case "VALUE":
          eltValues = param;
          break;
        case "INTEROPERATOR":
          eltInterOperator = param;
          break;
      }
    }
    param = param.nextSibling;
  }
  //To define for each search Template
  if (this.loadOneCriterion) {
    loadOneCriterion(eltField, eltOperator, eltValues, eltInterOperator);
  }
}


function loadValue(eltValue, field) {
  var valueProperties = eltValue.firstChild;
  var realValue = "";
  var visibleValue = "";
  while (valueProperties) {
    if (valueProperties.nodeType == 1) {
      if (valueProperties.nodeName == "REAL") {
        if (valueProperties.firstChild) {
          realValue = valueProperties.firstChild.nodeValue;
        }
      }
      else if (valueProperties.nodeName == "VISIBLE") {
        if (valueProperties.firstChild) {
          visibleValue = valueProperties.firstChild.nodeValue;
        }
      }
    }
    valueProperties = valueProperties.nextSibling;
  }
  field.setRealValue(realValue);
  field.setVisibleValue(visibleValue);
  field.computeVisibleValue();
}

function loadOperator(eltInterOperator, obj) {
  if (eltInterOperator && eltInterOperator.firstChild) {
    var options = obj.options;
    var interOperator = eltInterOperator.firstChild.nodeValue;
    for (var i=0; i<options.length; i++) {
      var option = options[i];
      if (interOperator == option.value) {
        option.selected = true;
        break;
      }
    }
  }
}

function loadCriterionDocuments(eltCriterionDocument) {
  var value = null;
  var realValues = eltCriterionDocument.getElementsByTagName('REAL');
  if (realValues) {
    value = realValues[0].firstChild.nodeValue;
  }
  if (value) {
    var docSearchObj = document.getElementById('DocsSearch');
    if (docSearchObj) {
      docSearchObj.value = value;
    }
  }
}


function getWordsValues(field) {
  var values = field.getVisibleValues();
  if (values.length==0) {
    values = field.getRealValues();
  }
  return values;
}

function cleanWords(words, isFullText) {
  var re;
  var sWords="";
  for (var i=0; i<words.length; i++) {
    sWords+=sWords?" ":"";
    sWords+=words[i];
  }
  // in recordSetUtil.js
  return cleanSearchField(sWords);
}

function showQuery() {
  try {
    var query = getSearchQuery();
    setDisplay("CurrentQuery.Div");

    var textarea = document.getElementById("CurrentQuery");
    textarea.value = query;

    if (isQueryUpdated()) {
      updateQuery();
    }

  }
  catch (e) {
    alert(e);
  }
}

function isQueryUpdated() {
   var obj = document.getElementById("CurrentQuery");
   return !obj.disabled;
}

function updateQuery() {
  var obj = document.getElementById("CurrentQuery");
  obj.disabled = !obj.disabled;
  try {
  enableSearchForm(obj.disabled);
  }
  catch (e) {};
}


function setDisplay(id, state) {
  var obj = document.getElementById(id);
  if (obj) {
    var display;
    if (state == undefined) {
      display = obj.style.display=="none"?"":"none";
    }
    else {
      display = state?"":"none";
    }
    obj.style.display = display;
  }
}

function goToTop(){
	scroll(0,0);
}

function findFrameRec(parentFrame, frameName) {
   if ( parentFrame ) {
      if ( parentFrame.frames ) {
         if ( parentFrame.frames[frameName] ) {
            return parentFrame.frames[frameName];
         } else {
            for (var i=0; i<parentFrame.frames.length; i++) {
               var frame = findFrameRec(parentFrame.frames[i], frameName);
               if ( frame ) { return frame; }
            }
         }
      }
   }
   return null;
}

function findFrame(fn) {
   // cherche d'abord dans tous les enfants du parent
   var ret = findFrameRec(parent, fn);
   // si ne trouve pas, recherche a partir de top
   if ( ! ret ) {
      ret = findFrameRec(top, fn);
   }
   return ret;
}


/* New Framework everteam 5.2 */
function showSearchFrame(searchType){
    var searchToolbar = window.parent.parent.parent.frames['frmSearchAndRecords_tlb'];
    if(searchToolbar.document.forms.send.SearchType.value != searchType) {
        searchToolbar.document.forms.send.SearchType.value = searchType;
        searchToolbar.document.forms.send.submit();
    } else {
             var qbeFrame = findFrame("frmQbe_container");
             if(qbeFrame) {
                 qbeFrame.document.getElementById("button_clearSearchTop").style.display = "inline";
                 qbeFrame.document.getElementById("button_clearSearchBottom").style.display = "inline";
             }
             var expertFrame = findFrame("frmExpert_container");
             if(expertFrame) {
                 expertFrame.document.getElementById("button_clearSearchTop").style.display = "inline";
                 expertFrame.document.getElementById("button_clearSearchBottom").style.display = "inline";
             }
    }
}
