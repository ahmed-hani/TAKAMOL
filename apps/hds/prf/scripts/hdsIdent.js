// global variables
var _bData;
var _ctrlPressed=0;
var _altPressed=0;
var _shiftPressed=0;
var _bIE = true;
var LikeNetScape = /Netscape/i;
if (LikeNetScape.exec (navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) {
  _bIE = false; // Netscape Browser
} else {
  _bIE = true;
}
if (parseInt(navigator.appVersion)>3) {
  document.onmousedown = mouseDown;
  if (_bIE == false) {
    document.captureEvents(Event.MOUSEDOWN);
  }
}
  function mouseDown(e) {
    _shiftPressed = 0;
    _altPressed   = 0;
    _ctrlPressed  = 0;
    if (parseInt(navigator.appVersion)>3) {
      if (_bIE == true) {
        _shiftPressed = event.shiftKey;
        _altPressed   = event.altKey;
        _ctrlPressed  = event.ctrlKey;
      } else {
        var mString =(e.modifiers+32).toString(2).substring(3,6);
        _shiftPressed = (mString.charAt(0)=="1");
        _ctrlPressed  = (mString.charAt(1)=="1");
        _altPressed   = (mString.charAt(2)=="1");
      }
    }
  }

function displayRecord(record) {
        var VM = getViewManager();
        VM.setAutoView(record);
        record.showDocs();
}

function showRecordFromIndex(relIndex) {
  var record = RS.showRecord(relIndex);
  if (record) {
    var FolderFrame = getFrameTree();
    if (FolderFrame != undefined && FolderFrame.getModeAddObj) {
      if (FolderFrame.getModeAddObj() == "Search") {
        var objectURI  = getObjectURI(record.getDBName(), record.getTableName(), record.getKey());
        var sFieldValue = trim(record.getAllFields()[0].getRealValue(false));
        if (_ctrlPressed) {
          displayRecord(record);
        } else {
          FolderFrame.assocObjNodeCallBackMng(FolderFrame.getAssocObj_NodeId(), FolderFrame.getAssocObj_IndiceNodeTab(), objectURI, sFieldValue,record.getProfileURI());
          //selectRecord(record.getDBName(), record.getTableName(), record.getKey(),FolderFrame.getAssocObj_NodeId(),FolderFrame.getAssocObj_IndiceNodeTab());
        }
      } else {
        displayRecord(record);
      }
    } else {
      displayRecord(record);
    }
  }
}

function doOnLoadHDSData() {
    var FolderFrame = getFrameTree();
    if (FolderFrame != undefined && FolderFrame.getModeAddObj) {
      if (FolderFrame.getModeAddObj() == "Search") {
        document.getElementById("assocMulti").style.display = "block";

        hideIdentToolBar();
      } else {
        hideIdentBtn(false, true, true, true, true, true, true, true,true,true,true,true,true);
      }
    } else {
      showDivs();
    }
}

function hideIdentToolBar() {
    var frameSetIdent = getframeGIdentsTlb().parent.document.getElementById('frmIdents_container');
    if (frameSetIdent) {
      frameSetIdent.rows = "0,0,*,0";
    } else {
      hideIdentBtn(true, true, true, true, true, true, true, true,true,true,true,true,true);
    }
}

function getframeGIdentsTlb() {
  var frame = window.parent.frames['frmIdents_container'];
  return frame;
}

function hideIdentBtn(bBtnAdd,
                      bBtnDelete,
                      bBtnUpdateMultiple,
                      bBtnPrintJasper,
                      bBtnPrintPDF,
                      bBtnPublish,
                      bBtnDocReport,
                      bBtnMail,
                      bTdBasket,
                      bExportFonc,
                      bBtnImportDocs,
                      bOrder,
                      bShowAllRecords) {
  var frameIdentsTlb = getframeGIdentsTlb();
  if (frameIdentsTlb) {
  if (bBtnAdd) {
    var tdObj = frameIdentsTlb.document.getElementById("btnAdd");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnDelete) {
    var tdObj = frameIdentsTlb.document.getElementById("btnDelete");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnUpdateMultiple) {
    var tdObj = frameIdentsTlb.document.getElementById("btnUpdateMultiple");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnPrintJasper) {
    var tdObj = frameIdentsTlb.document.getElementById("btnViewReport");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnPrintPDF) {
    var tdObj = frameIdentsTlb.document.getElementById("btnPrintPDF");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnPublish) {
    var tdObj = frameIdentsTlb.document.getElementById("btnPublish");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnDocReport) {
    var tdObj = frameIdentsTlb.document.getElementById("btnDocReport");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bBtnMail) {
    var tdObj = frameIdentsTlb.document.getElementById("btnMail");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bExportFonc) {
    var tdObj = frameIdentsTlb.document.getElementById("btnExportFonc");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }

  if (bBtnImportDocs) {
    var tdObj = frameIdentsTlb.document.getElementById("btnImportDocs");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bOrder) {
    var tdObj = frameIdentsTlb.document.getElementById("btnOrder");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  if (bShowAllRecords) {
    var tdObj = frameIdentsTlb.document.getElementById("btnShowAllRecords");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }


  if (bTdBasket) {
    var tdObj = frameIdentsTlb.document.getElementById("btnBasket");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
    var tdObj = frameIdentsTlb.document.getElementById("selectBasket");
    if (tdObj) {
      tdObj.innerHTML = "";
    }
  }
  }
}
function trim(str){
   var sReturn;
   sReturn = str;
   sReturn = sReturn.replace(/^\s*|\s*$/g,"");
   sReturn = sReturn.replace(/\r*|\n*$/g,"");
   return sReturn;
}

function assocSelected() {
    var tabRecords = RS.getSelectedRecords();
    if (tabRecords[0]) {
      var FolderFrame = getFrameTree();
      if (FolderFrame != undefined && FolderFrame.getModeAddObj) {
        if (FolderFrame.getModeAddObj() == "Search") {
          for (var i = 0; i < tabRecords.length; i++) {
            var selectedRecord = tabRecords[i];
            if (selectedRecord.getAllFields().length) {
              var sFieldValue = trim(selectedRecord.getAllFields()[0].getRealValue(false));
              var objectURI  = getObjectURI(selectedRecord.getDBName(), selectedRecord.getTableName(), selectedRecord.getKey());
              FolderFrame.assocObjNodeCallBack_Boucle(FolderFrame.getAssocObj_NodeId(), FolderFrame.getAssocObj_IndiceNodeTab(), objectURI, sFieldValue,false,selectedRecord.getProfileURI());
            }
          }
          FolderFrame.onFolder(FolderFrame.getAssocObj_IndiceNodeTab());
          FolderFrame.eraseAssocObjVar();
        }
      }
    }
}

  /////////////////////////////////////////
  // Classer l'element de l'arborescence //
  /////////////////////////////////////////
  function getAttrObjName(obj) {
    return obj.getAttribute("csObjName");
  }
  function getAttrDBName(obj) {
    return obj.getAttribute("csDBName");
  }
  function getAttrTableName(obj) {
    return obj.getAttribute("csTableName");
  }
  function getAttrDBTable(obj) {
    return obj.getAttribute("csDBTable");
  }
  function getAttrRecordKey(obj) {
    return obj.getAttribute("csRecordKey");
  }
  function getAttrUniqueKeyField(obj) {
    return obj.getAttribute("csUniqueKeyField");
  }
  function getAttrProfileURI(obj) {
    return obj.getAttribute("csProfileURI");
  }
  function mngRightObj(obj) {
    MngRightObject(getAttrDBName(obj), getAttrTableName(obj), getAttrRecordKey(obj),getAttrProfileURI(obj), getAttrObjName(obj));
  }
  function putInTree(obj) {
    PutInTree(getAttrDBName(obj), getAttrTableName(obj), getAttrRecordKey(obj),getAttrUniqueKeyField(obj), getAttrObjName(obj));
  }
  function PutInTree(dbName, tableName, ukFieldValue,ukField,objName) {
    var objURI = getObjectURI(dbName, tableName, ukFieldValue);
    var objID = ukFieldValue;
    var PrfAssocId = getObjType();
    if (PrfAssocId == null) {
      PrfAssocId = -1;
    }
    var vUrl = 'ShowPage?DBName='+incDBName
               +'&Template=${sd.hdsPrfPath}/templates/ObjAssoc.htm'
               +'&ObjectURI='+objURI
               +'&PrfURI='+RS.getProfileURI()
               +'&ObjectName='+objName
               +'&AttrDBName='+dbName
               +'&AttrTableName='+tableName
               +'&AttrDKeyName='+ukField
               +'&ObjTypId='+PrfAssocId
               +'&ObjectID='+objID
               +'&UseFM=yes';
    //window.open(vUrl,"frmIdents_container");
    window.open(vUrl,'WndPutInTree',"resizable=yes, toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=600, height=400, left=200, top=200");
  }
  function showInTree(obj) {
    ShowInTree(getAttrDBName(obj), getAttrTableName(obj), getAttrRecordKey(obj));
  }
  function showInTreeHDSDATA(obj) {
    ShowInTreeHDSDATA(getAttrDBName(obj), getAttrTableName(obj), getAttrRecordKey(obj));
  }
  function showInTreeHDSNODE(obj) {
    ShowInTreeHDSNODE(getAttrDBName(obj), getAttrDBTable(obj), getAttrRecordKey(obj));
  }
  function ShowInTree(dbName, tableName, ukFieldValue) {
    var category = getObjCategory();
    if (category == "HDSDATA") {
      ShowInTreeHDSDATA(dbName, tableName, ukFieldValue);
    }
    if (category == "HDSNODE") {
      ShowInTreeHDSNODE(dbName, tableName, ukFieldValue);
    }
  }
  function ShowInTreeHDSDATA(dbName, tableName, ukFieldValue) {
      var attributes  = getRecordAttributes (dbName, tableName, ukFieldValue);
      var sProfileURI = RS.getProfileURI();
      var objectURI   = getObjectURI(dbName, tableName, ukFieldValue);
      if (isAssociated(objectURI, sProfileURI)) {
        var vUrl = 'ShowPage?Template=${sd.hdsPrfPath}/templates/FolderFrameTree.htm'
                 + '&Manage=yes'
                 + '&NodeLst=True'
                 + '&UseFM=yes'
                 + '&ObjectURI=' + objectURI
                 + '&PrfURI=' + sProfileURI;
        var nodeType = getNodeType();
        if (nodeType != null)
          vUrl += '&NodeType=' + nodeType;
        //alert (vUrl);
        window.open(vUrl,'hdsFilingPlan');
      }
  }
  function ShowInTreeHDSNODE(dbName, tableName, ukFieldValue) {
        var vQry = "SELECT DKEY FROM HDSNODE WHERE "
                 + " DATA_URI='"+getObjectURI(dbName, tableName, ukFieldValue)+"'";
                 //+ " AND NODE_TYPE = "+getObjType();
        var vUrl = "ShowPage?Template=${sd.hdsPrfPath}/templates/FolderFrameTree.htm"
                 + "&Query=" + vQry
                 +"&Manage=yes&UseFM=yes";
        window.open(vUrl,'hdsFilingPlan');
  }
  function getObjType() {
    var category = null;
    if (getEltIdxFrm() != null) {
        var objSelectNode = getEltIdxFrm().document.forms.OBJECTTYPE.OBJTYPSEL;
        var objOptionSelected = objSelectNode.options[objSelectNode.options.selectedIndex];
        category = objOptionSelected.getAttribute("csObjType");

    }
    return category;
  }
  function getProfileURI() {
    var esprf = null;
    if (getEltIdxFrm() != null) {
        var objSelectNode = getEltIdxFrm().document.forms.OBJECTTYPE.OBJTYPSEL;
        var objOptionSelected = objSelectNode.options[objSelectNode.options.selectedIndex];
        esprf = objOptionSelected.getAttribute("csProfileURI");

    }
    return esprf;
  }
  function getObjCategory() {
    var category = null;
    if (getEltIdxFrm() != null) {
        var objSelectNode = getEltIdxFrm().document.forms.OBJECTTYPE.OBJTYPSEL;
        var objOptionSelected = objSelectNode.options[objSelectNode.options.selectedIndex];
        category = objOptionSelected.getAttribute("csCategory");

    }
    return category;
  }
  function isAssociated(sObjectURI, sProfileURI) {
    var bRet = true;
    var vURL = "HDSTreeView?DefaultDBName="+incDBName
             + "&Command=IsAssociated"
             + "&ObjectURI="+sObjectURI
             + "&PrfURI="+sProfileURI;
    var xmlDoc = OpenXmlHttpSync(vURL);
    if (xmlDoc  != null) {
      if (!xmlDoc.getElementsByTagName('NODE').length) {
        bRet = false;
        alert ("${tr.ThisObjectIsNotAssociated}");
      }
    }
    return bRet;
  }


  // SURCHARGE FONCTIONS RECORDSETUTILS.JS
  function hasRight(record, mode) {
    var bHasRight = false;
    if (!_bData) {
      bHasRight = true;
    } else {
      mode = RS.getMode();
      if (record) {
        if (record.getProfileURI()) {
          var objectURI  = getObjectURI(record.getDBName(), record.getTableName(), record.getKey());
          //var attributes = getRecordAttributes (record.getDBName(), record.getTableName(), record.getKey());
          var vURL = 'HDSUtilities?HDSService=HDSData&DefaultDBName='+record.getDBName()
                   +'&Command=rightsObject'
                   +'&ObjectURI='+ objectURI
                   +'&ObjectPrfURI='+record.getProfileURI();
          var xmlDoc = OpenXmlHttpSync(vURL);
          if (xmlDoc != null) {
            if (mode == "UPDATE") {
              if (xmlDoc.getAttribute("R_WRITE") == "yes") {
                bHasRight = true;
              }
            } else if (mode == "VIEW" || mode == null) {
              if (xmlDoc.getAttribute("R_READ") == "yes") {
                bHasRight = true;
              }
            }
          }
        } else {
          bHasRight = true;
        }
      }
      if (!bHasRight) {
        alert("${tr.YouDontHaveRightsForThisTask}");
      }
    }
    return bHasRight;
  }

  function record_show(record, mode) {
    if (mode == null) {
      mode = "VIEW";
    }
    if (record &&  hasRight(record, mode)) {
      var url = 'GetRecords?DBName=' + record.getDBName()
              + '&TableName=' + record.getTableName()
              + '&Code=' + record.getKey()
              + '&Template=' + getTemplate(record)
              + '&IsUKFieldAlpha=' + record.isUkFieldAlpha();
      var recordSet = record.getRecordSet();
      if (recordSet) {
        url += '&BasketType=' + recordSet.getAttribute("BasketType", true);
      }
      var context = record.getContext();
      if (context) {
        url += '&ContextParams=' + escape(context.getAllParamsString());
      }
      window.open(url, 'recordView');
    }
  }
  function doesDispDocs(record) {
    var bReturn = true;
    if (record.getDBTable().indexOf("CLD") == 0) {
      if ("${sd.splDispThumbnails}" != "yes") {
          bReturn = false;
      }
    }
    return bReturn;
  }
  function record_showDocs(record) {
    if (doesDispDocs(record)) {
      if (record && !record.isUkFieldAlpha() && hasRight(record, "VIEW")) {
        var url = "ShowPage?UseFM=yes&HideToolBar=yes&DBName="+ record.getDBName();
        url +="&TableName=" + record.getTableName() + "&Code=" + record.getKey();
        url+="&Template=" + getTemplateDocs(record);
        var context = record.getContext();
        if (context) {
          url += '&ContextParams=' + escape(context.getAllParamsString());
        }
        window.open(url, 'docsView');
      }
    } else {
      var VM = getViewManager();
      VM.setView(VM.VIEW_PREVIEWRECORD);
    }
  }

function recordSet_deleteRecords(RS) {
  try {
    var keys = getSelectedKeys(RS);

    if (confirm ("${tr.DoYouReallyWantToDeleteSelectedRecords}")) {
      dbName      = RS.getDBName();
      tableName   = RS.getTableName();
      var vUrlDelObjs = 'Delete'
                      + '?DBName='     + dbName
                      + '&TableName='  + tableName
                      + '&ProfileURI=' + RS.getProfileURI()
                      + '&Code='       + keys
                      + '&redirect=ShowPage?Template=Records/gIdents_tlbRedirect.htm';


      window.open(vUrlDelObjs,  'frmIdents_messsages') ;
    }
  }
  catch(e) {
    alert(e);
  }
}
