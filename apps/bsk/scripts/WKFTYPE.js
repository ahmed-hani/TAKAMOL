// WKFTYPE Javascript
function URLObjectDataInfos(sAction) {
  var sReturn = "";
  if (sAction.indexOf("url:") == 0) {
    sReturn = sURL.substring(4); // url:
  } else if (sAction.indexOf("javascript:") == 0) {
    window.setTimeout(sAction.substring(11), 0);
    sReturn = "done";
  } else {
      if (sAction == "UPDATE" || sAction == "VIEW") {
        showTask();
      }
  }
  return sReturn;
}
function showTask() {
  fVisuTask(_sID);
  window.parent.hideIdent();
}
function fRedirectTask() {
  refreshBSK();
}
