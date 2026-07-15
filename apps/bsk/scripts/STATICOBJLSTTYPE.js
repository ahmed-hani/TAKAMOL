// STATICOBJLSTTYPE Javascript
function URLObjectDataInfos(sAction) {
  var sReturn;
  if (sAction.indexOf("url:") == 0) {
    sReturn = sAction.substring(4);
    sReturn += "&DBName="+_sDBName;
    sReturn += "&TBName="+_sTBName;
    sReturn += "&ObjectId="+_sObjectId;
    sReturn += "&ObjectURI="+_sObjectURI;
    sReturn += "&DBName="+_sDBName;
    sReturn += "&TableName="+_sTBName;
    sReturn += "&Code="+_sObjectId;
    sReturn += "&ContextParams=R.ProfileURI=;R.ProfileContext=BSK;R.SERVICENAME=BSK;R.ServicesList=bsk";
  } else if (sAction.indexOf("javascript:") == 0) {
    window.setTimeout(sAction.substring(11), 0);
    sReturn = "done";
  } else {
    if (sAction == "DELETE") {
      remove();
      sReturn = "done";
    } else {
      if(_sObjectURI == null || _sObjectURI == "" || getSelectedObjects()!=""){
      	var tabChk = document.getElementsByName("chkBox");
        var obj;
        var objSelected;
        for (var i = 0; i < tabChk.length; i++) {
          obj = tabChk[i];
          if(obj.checked){
          	objSelected = obj;
          	break;
          }
        }
        getObjectAttributes(objSelected);
      }
      if (_sObjectURI.indexOf("esdb") == 0) {
        if (sAction == "UPDATE" || sAction == "VIEW") {
          // NOPREVIEW, ALLFRAMES, PREVIEWDOCS, PREVIEWRECORD, ONLYRECORD, ONLYDOCS, NOLIST
          sReturn = "ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm&ViewCode=NOLIST&Mode=" + sAction
          sReturn += "&DBName="+_sDBName;
          sReturn += "&TableName="+_sTBName;
          sReturn += "&Code="+_sObjectId;
          sReturn += "&ContextParams=R.ProfileURI=;R.ProfileContext=BSK;R.SERVICENAME=BSK;R.ServicesList=bsk";
        }
      } else if (_sObjectURI.indexOf("getdocs") == 0) {
        if (sAction == "UPDATE") {
          sReturn="ShowPage?UseFM=yes&Template=ais/frmAis&Location=" + _sObjectURI + "&VisuMode=Direct&Scale=100&Page=1";
        }
        if (sAction == "VIEW") {
          sReturn="AisManager?Action=ViewDoc&Page=1&Rotate=0&VisuMode=Direct&Transform=&Location="+_sObjectURI;
        }
      } else if (_sObjectURI.indexOf("eswkf") == 0) {
        if (sAction == "UPDATE" || sAction == "VIEW") {
          fVisuTask(_sObjectURI.substring(11));
          window.parent.hideIdent();
          sReturn = "done";
        }
      } else {
        sReturn = _sObjectURI;
      }
    }
  }
  return sReturn;
}
function remove() {
  if (confirm("${tr.DoYouWantToRemoveObjectFromBasket}")) {
    delBSK(_sBasketCode,getSelectedObjects());
  }
}
function fRedirectTask() {
  refreshBSK();
  delStatics(_sBasketCode,_sObjectURI);
}
function delStatics(sBasketCode, sInfosData) {
    var sRedirect = ""+window.location.href;
    var idx = sRedirect.indexOf("BSKUtilities");
    if (idx != -1) {
      sRedirect = sRedirect.substring(idx);
      sRedirect = sRedirect.replace(/&/g, ";");
    } else {
      sRedirect = "BSKUtilities?BSKService=MngObj"
                + ";Command=getList"
                + ";BasketCode="+sBasketCode
                + ";BasketTypeCode="+sInfosData
                + ";Template=${sd.bskPath}/templates/view/bskDispObjList.htm";
    }
    var sURL = "BSKUtilities?BSKService=MngObj"
             + "&Command=delStatics"
             + "&InfosData="+sInfosData
             + "&redirect="+sRedirect;
    window.open(sURL,'BskIdent');
}

