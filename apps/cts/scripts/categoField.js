function openCatResults(record, fieldName) {
  var field = record.getField(fieldName);
  var uri = "esdb://" + record.getDBName() + "/" + record.getTableName() + "/" + fieldName;
  var url = "CategoSrv?Action=Categorize&Uri=" + uri + "&RecordKey=" + record.getKey() + "&FieldName=" + fieldName + "&Template=apps/cts/Templates/assistant/categoRes.htm";
  window.open(url, "_blank", "width=600, height=400, left=200, top=100");
}

function selectAll() {
  var elts = document.getElementsByTagName("INPUT");
  for (var i = 0; i < elts.length; i++) {
    if (elts[i].type == "checkbox") {
      elts[i].checked = true;
    }
  }
}

function unSelectAll() {
  var elts = document.getElementsByTagName("INPUT");
  for (var i = 0; i < elts.length; i++) {
    if (elts[i].type == "checkbox") {
      elts[i].checked = false;
    }
  }
}

function getCategories() {
  var field = window.opener.getRecord().getField(fieldName);
  var vis = "";
  var real = "";
  var elts = document.getElementsByTagName("INPUT");
  for (var i = 0; i < elts.length; i++) {
    var elt = elts[i];
    if (elt.type == "checkbox" && elt.checked) {
      if (real != "") {
        vis += field.getSeparator();
        real += field.getSeparator();
      }
      vis += elt.getAttribute("csName");
      real += elt.getAttribute("csId");
    }
  }
  field.setVisibleValue(vis);
  field.setRealValue(real);
  close();
}