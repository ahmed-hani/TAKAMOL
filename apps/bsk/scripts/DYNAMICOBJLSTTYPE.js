// DYNAMICOBJLSTTYPE Javascript
function URLObjectDataInfos(sAction) {
  var sReturn = "";
  if (sAction.indexOf("url:") == 0) {
    sReturn = sAction.substring(4); // url:
    sReturn += "&DBName="+_sDBName;
    sReturn += "&TBName="+_sTBName;
    sReturn += "&ObjectId="+_sObjectId;
    sReturn += "&ObjectURI="+_sObjectURI;
    sReturn += "&ESPRF="+_sESPRF;
    sReturn += "&DBName="+_sDBName;
    sReturn += "&TableName="+_sTBName;
    sReturn += "&Code="+_sObjectId;
    sReturn += "&ContextParams=R.ProfileURI="+_sESPRF+";R.ProfileContext=BSK;R.SERVICENAME=BSK;R.ServicesList=bsk;";
  } else if (sAction.indexOf("javascript:") == 0) {
    window.setTimeout(sAction.substring(11), 0);
    sReturn = "done";
  } else {
    if (sAction == "UPDATE" || sAction == "VIEW") {
      // NOPREVIEW, ALLFRAMES, PREVIEWDOCS, PREVIEWRECORD, ONLYRECORD, ONLYDOCS, NOLIST
      sReturn = "ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm&ViewCode=NOLIST&Mode=" + sAction
      sReturn += "&DBName="+_sDBName;
      sReturn += "&TableName="+_sTBName;
      sReturn += "&Code="+_sObjectId;
      sReturn += "&ContextParams=R.ProfileURI="+_sESPRF+";R.ProfileContext=BSK;R.SERVICENAME=BSK;R.ServicesList=bsk;";
    }
    if (sAction == "DELETE") {
      sReturn = "done";
      delRcd();
    }
  }
  return sReturn;
}
function delRcd() {
  if (confirm("${tr.DoYouWantToDeleteRecord}")) {
    delBSK(_sBasketCode,getSelectedObjects());
  }
}
