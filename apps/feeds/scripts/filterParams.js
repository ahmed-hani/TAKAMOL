function showHideDigestMode() {
  if ($F("distMode") == "1") {
    Element.show("digestMode-div");
  } else {
    Element.hide("digestMode-div");
    Element.hide("digestRate-div");
    $("digestMode").value = "0";
    $("digestRate").value = "";
  }
}

function showHideDigestRate() {
  if ($F("digestMode") == "2") {
    Element.show("digestRate-div");
  } else {
    Element.hide("digestRate-div");
  }
}

function editFilterParamters(event) {
  var qid = getQueryId(event);
  var ucId = getUcId(event);
  if (Element.empty("fp-" + qid)) {
    Element.show("fp-" + qid);
    closeFilterParams(qid);
    Element.show("fp-" + qid);
    new Ajax.Updater("fp-" + qid, "Feeds", {method: 'get', evalScripts: true, parameters: "FeedsService=ServiceChannels&action=getUserFilters&Template=apps/feeds/templates/filterParams&idList=" + ucId});
  } else {
    closeFilterParams(qid);
  }
}

function closeFilterParams(qid) {
  if ($("filterParams")) {
    Element.remove($("filterParams"));
    Element.hide("fp-" + qid);
  }
}

function setFilterParams(event) {
  var ucId = getUcId(event);
  var procRate = $F("refreshRate");
  var maxRows = $F("nbrOfLines");
  var vf = "";
  if ($("vis-title").checked) vf += "title,";
  if ($("vis-slug").checked) vf += "slug,";
  if ($("vis-date").checked) vf += "date,";
  var params = "FeedsService=ServiceChannels&action=setFilterParams&ucId=" + ucId + "&ProcRate=" + procRate + "&MaxRows=" 
  			 + maxRows + "&VisFields=" + vf + "&OrderBy=" + $("orderBy").value + "&DistMode=" + $F("distMode") 
  			 + "&DigestMode=" + $F("digestMode") + "&DigestRate=" + $F("digestRate");
  new Ajax.Request("Feeds", {method: 'get', parameters: params});  
  var qid = getQueryId(event);
  closeFilterParams(qid);
}
