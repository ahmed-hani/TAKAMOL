  function fGetCurSelObj() {
    return s_vCurSelObj;
  }
  function fInitCurSelObj() {
    s_vCurSelObj = null;
  }
  function mouseDown(e) {
    _shiftPressed = 0;
    _altPressed   = 0;
    _ctrlPressed  = 0;
    if (parseInt(navigator.appVersion)>3) {
      if (vIE == true) {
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

  // MESSAGES //
  function msgSelectNode() {
    alertES("YouMustSelectObjectToPerformTask");
  }
  function msgNodeLst() {
    alertES("ThisIsSharedFolder");
  }

  //////////////////////////////////
  // Gestion de la barre d'outils //
  //////////////////////////////////
  function fnodeSelect_ToolBar(vNodeD,bMngMode) {
//    document.getElementById(vNodeD.id).getElementsByTagName("A").style.backgroundColor = "#0000FF";
    /*
    var DIVitemtext = document.getElementById('ItemText');
    DIVitemtext.innerHTML = shortLabel(vNodeD.text);
    */
    if (vNodeD.isVirtual) {
      onNextPage(vNodeD.csIndice);
    }
    else {
      s_vCurSelObj = vNodeD;
      if (vNodeD.csNode==true) {
        _curSelectedNode = vNodeD;
        _curSelectedObject = null;
        if (bMngMode) {
          fMngNodeSelect_ToolBar(vNodeD);
        }
      } else {
        _curSelectedNode = null;
        _curSelectedObject = vNodeD;
        if (bMngMode) {
          fMngObjectSelect_ToolBar(vNodeD);
        }
      }
    }
  }
  //////////////////////////////////////
  //    REMODE CURRENT NODE OR OBJECT //
  //////////////////////////////////////
  function getCurrentObject(lLinkID,sObjectURI) {
    var vSelectedObj = null;
    if (_bDispElt == "True") {
      if (_curDispObject != null) {
          if (_curDispObject.csLinkId == lLinkID
              && _curDispObject.csObjectURI == sObjectURI) {
            vSelectedObj = _curDispObject;
          }
      }
      if (vSelectedObj == null) {
        if (_curDispNode != null) {
          for (var i = 0; i < _curDispNode.childNodes.length; i++) {
            if (!_curDispNode.childNodes[i].csNode) {
              if (_curDispNode.childNodes[i].csLinkId == lLinkID
                  && _curDispNode.childNodes[i].csObjectURI == sObjectURI) {
                vSelectedObj = _curDispNode.childNodes[i];
                break;
              }
            }
          }
        }
      }
    }
    return vSelectedObj;
  }
  function getCurObj(lLinkID) {
    var vSelectedObj = null;
    if (_bDispElt == "True") {
      if (_curDispNode != null) {
        for (var i = 0; i < _curDispNode.childNodes.length; i++) {
          if (!_curDispNode.childNodes[i].csNode) {
            if (_curDispNode.childNodes[i].csLinkId == lLinkID) {
              vSelectedObj = _curDispNode.childNodes[i];
              break;
            }
          }
        }
      }
    }
    return vSelectedObj;
  }
  // COPY AN OBJECT FROM ANOTHER FRAME
  function callBackCopyDoc(vNodeD) {
      _DocuCopy = vNodeD;
      docmessageDIV.style.display = "";
      messageCpObj.innerHTML = "${tr.CopyMode_CurrentObject} " + _DocuCopy.text;
  }
  /////////////////
  // VERIFY PATH //
  /////////////////
  function verifyPath(vNodeCurIndice) {
    var accessNode = true;
    var xmlRpcMode = false;
    if (_sRefresh == "True" || vNodeCurIndice != _initVal) {
      var tmpXMLDoc;
      _NodesPath = "";
      getNodesPath(_tabNode[vNodeCurIndice]);
      if (xmlRpcMode) {
        var xmlParam = getXmlRpcHeaderHDS('verifyNodesPath',false);
        xmlParam += '<DefaultDBName>'+incDBName+'</DefaultDBName>\n'
        xmlParam += '<Command>verifyNodesPath</Command>\n'
        xmlParam += '<Path>'+_NodesPath+'</Path>\n'
        xmlParam += '<NodeLst>'+_sNodeLst+'</NodeLst>\n'
        xmlParam += getXmlRpcFooterHDS();
        tmpXMLDoc = OpenXmlHttpRpcSync('HDSTreeView?DefaultDBName='+incDBName,xmlParam);
      } else {
        var verifyURL = 'HDSTreeView?DefaultDBName='+incDBName
                      + '&Command=verifyNodesPath'
                      + '&Path='+_NodesPath
                      + '&NodeLst='+_sNodeLst;
        tmpXMLDoc = OpenXmlHttpSync(verifyURL);
      }
      if (tmpXMLDoc != null) {
        if (tmpXMLDoc.firstChild.nodeValue == "Moved") {
          _tabNode[tmpXMLDoc.getAttribute("nodeIndice")].remove();
          alert('${tr.FolderMoved}');
          accessNode = false;
        }
        if (tmpXMLDoc.firstChild.nodeValue == "Inaccessible") {
          _tabNode[tmpXMLDoc.getAttribute("nodeIndice")].remove();
          alert('${tr.FolderUnavailable}');
          accessNode = false;
        }
        if (tmpXMLDoc.firstChild.nodeValue == "Deleted") {
          _tabNode[tmpXMLDoc.getAttribute("nodeIndice")].remove();
          alert('${tr.FolderDeleted}');
          accessNode = false;
        }
        if (tmpXMLDoc.firstChild.nodeValue == "Readable") {
          accessNode = true;
        }
      }
    } else
      accessNode = true;
    return accessNode;
  }

  function getNodesPath(vCurNode) {
    if (_initVal != vCurNode.csIndice) {
      _NodesPath = vCurNode.csNodeID+"|"+vCurNode.csIndice+"/"+_NodesPath;
      if (vCurNode.parentNode != _tabNode[_initVal]) {
        getNodesPath(vCurNode.parentNode);
      }
    }
  }

  ///////////////////////
  //       TOOGLE      //
  ///////////////////////
  function removeFoldChild(nodeObj) {
    for (var i = nodeObj.childNodes.length - 1; i >= 0; i--) {
      nodeObj.childNodes[i]._remove();
    }
  }
  function beforeToggleOpen(vNodeCur) {
    if (!vNodeCur.csLoad) {
      removeFoldChild(vNodeCur);
      getNodeChilds(vNodeCur);
    }
  }

  function beforeToggleClose(vNodeCur) {
    if (_sRefresh == "True") {
      vNodeCur.csLoad = false;
      vNodeCur.csNext   = 0;

    }
  }

  function afterToggleOpen(vNodeCur) {
    vNodeCur.csLoad = true;
  }

  function afterToggleClose(vNodeCur) {
    if (_sRefresh == "True") {
      for (var i = vNodeCur.childNodes.length - 1; i >= 0; i--) {
        vNodeCur.childNodes[i]._remove();
      }
    }
  }

  // LOAD CHILDS NODES AND OBJECTS //
  function getNodeChilds(vNodeCur) {
    var vURL = 'HDSTreeView?Command=GetLevelPage&DefaultDBName='+incDBName
             + '&NodeID='+vNodeCur.csNodeID
             + '&GetNode=True'
             + '&GetObj='+_bDispElt
             + '&Count='+_nTreeCountPg
             + '&First='+vNodeCur.csNext
             + '&NodeSortArg='+_sNodeSortArg
             + '&NodeSortAsc='+_sNodeSortAsc
             + '&ObjSortArg='+_sObjSortArg
             + '&ObjSortAsc='+_sObjSortAsc
             + '&NodeLst='+_sNodeLst;
    var tmpXMLDoc = OpenXmlHttpSync2(vURL);
    if (tmpXMLDoc != null) {
      dipslayOneLevel(tmpXMLDoc,vNodeCur.csIndice);
    }
  }

  // BEFORE TOOGLE //
  function doBeforeToggle(vNodeCur) {
    if (vNodeCur.csNode) {
      if (!vNodeCur.open) {
        beforeToggleOpen(vNodeCur);
      } else {
        beforeToggleClose(vNodeCur);
      }
    }
  }

  // AFTER TOGGLE //
  function doAfterToggle(vNodeCur) {
    if (vNodeCur.csNode) {
      if (vNodeCur.open)
        afterToggleOpen(vNodeCur);
      else
        afterToggleClose(vNodeCur);
    }
  }

  function doBeforeKeyExpand(vNodeCur) {
    beforeToggleOpen(vNodeCur);
  }
  function doAfterKeyExpand(vNodeCur) {
    afterToggleOpen(vNodeCur);
  }
  function doBeforeKeyCollapse(vNodeCur) {
    beforeToggleClose(vNodeCur);
  }
  function doAfterKeyCollapse(vNodeCur) {
    afterToggleClose(vNodeCur);
  }
  // CALL FROM THE RIGHT FRAME (AddObjToNode) //
  function assocObjNodeCallBackExt(vNodeID,vIndiceNodeTab,vObjCur,vName,sDefaultType,sPrfURI) {
    if (vNodeID!=null) {
      if ((vObjCur!=null)&&(vName!=null)&&(vName!="")) {
        var xmlParam = getXmlRpcHeaderHDS('AddObject',false);
          xmlParam += '<DefaultDBName>'+incDBName+'</DefaultDBName>\n'
          xmlParam += '<Command>AddObject</Command>\n'
          xmlParam += '<NodeID>'+vNodeID+'</NodeID>\n'
          xmlParam += '<ObjectURI>'+vObjCur+'</ObjectURI>\n'
          xmlParam += '<PrfURI>'+sPrfURI+'</PrfURI>\n'
          xmlParam += '<DocName>'+vName+'</DocName>\n'
          xmlParam += '<DfltAssoc>'+sDefaultType+'</DfltAssoc>\n'
          xmlParam += '<FullNodes>False</FullNodes>\n'
          xmlParam += '<FullObjects>False</FullObjects>\n'
        xmlParam += getXmlRpcFooterHDS();
        var tmpXMLDoc = OpenXmlHttpRpcSync2('HDSTreeView?DefaultDBName='+incDBName,xmlParam);
/*
        var vURL = 'HDSTreeView?Command=AddObject'
                 + '&DefaultDBName='+incDBName
                 + '&NodeID='+vNodeID
                 + '&ObjectURI='+vObjCur
                 + '&PrfURI='+sPrfURI
                 + '&DocName='+vName
                 + '&DfltAssoc=' + sDefaultType
                 + '&FullNodes=False'
                 + '&FullObjects=False';
        var tmpXMLDoc = OpenXmlHttpSync2(vURL);
*/
        if (tmpXMLDoc != null) {
          window.parent.close();
        }
      }
    } else {
      msgSelectNode();
    }
  }
  ////////////////////
  // ACTION ON CLIC //
  ////////////////////
  function onNextPage(vNodeCurIndice) {
    document.body.style.cursor = "wait";
    var vParentNode = _tabNode[vNodeCurIndice].parentNode;
    var vCurNode = _tabNode[vNodeCurIndice];
    var vURL = 'HDSTreeView?Command=GetLevelPage'
             + '&DefaultDBName='+incDBName
             + '&NodeID='+vParentNode.csNodeID
             + '&GetNode=True'
             + '&GetObj='+_bDispElt
             + '&Count='+_nTreeCountPg
             + '&First='+vParentNode.csNext
             + '&NodeSortArg='+_sNodeSortArg
             + '&NodeSortAsc='+_sNodeSortAsc
             + '&ObjSortArg='+_sObjSortArg
             + '&ObjSortAsc='+_sObjSortAsc
             + '&NodeLst='+_sNodeLst;
    var tmpXMLDoc = OpenXmlHttpSync2(vURL);
    if (tmpXMLDoc != null) {
      vCurNode.remove();
      dipslayOneLevel(tmpXMLDoc,vParentNode.csIndice);
    }
    document.body.style.cursor = "";
  }
  // ACTION TO DO ON FOLDER CLIC //
  function onFolderGbl(vNodeCurIndice,sObjURIAssoc,sPrfURI,sAttrDBName,sAttrTableName,sAttrDKeyName,sObjectID) {
    _curDispNode = _tabNode[vNodeCurIndice];
    if (_sExecMode == "assistant") {
      fRapatriate(_tabNode[vNodeCurIndice].text,_tabNode[vNodeCurIndice].csNodeID);
    } else {
      // OBJECT ASSOCIATION
      if (sObjURIAssoc != "") {
        var vURL = 'GetRecords?DBName='+incDBName
                 + '&Template=${sd.hdsPrfPath}/templates/AddObjToNode.htm'
                 + '&NodeID='+_tabNode[vNodeCurIndice].csNodeID
                 + '&ObjectURI='+sObjURIAssoc
                 + '&PrfURI='+sPrfURI
                 + '&IndiceNodeTab='+_tabNode[vNodeCurIndice].csIndice
                 + '&DBName='+sAttrDBName
                 + '&TableName='+sAttrTableName
                 + '&ObjectDKeyName='+sAttrDKeyName
                 + '&Code='+sObjectID;
        window.open(vURL,_RightFrame.name);
      } else {
        if (verifyPath(vNodeCurIndice)) {
          var sNodeLabel = shortLabel(_tabNode[vNodeCurIndice].text);
          showNodeContent(_tabNode[vNodeCurIndice].csNodeID,sNodeLabel,_RightFrame.name,_sMngMode);
        }
      }
    }
  }
  // ACTION TO DO ON OBJECT CLIC //
  function onObjectGbl(vObjectIndice) {
    _curDispObject = _tabObj[vObjectIndice];
    var sRights = "";
    var sRightLink = "0";
    if (_tabObj[vObjectIndice].csRead == "yes") {
      sRights += "1";
    } else {
      sRights += "0";
    }
    if (_tabObj[vObjectIndice].csWrite == "yes") {
      sRights += "1";
    } else {
      sRights += "0";
    }
    if (_tabObj[vObjectIndice].csMove == "yes") {
      sRights += "1";
    } else {
      sRights += "0";
    }
    if (_tabObj[vObjectIndice].csCopy == "yes") {
      sRights += "1";
    } else {
      sRights += "0";
    }
    if (_tabObj[vObjectIndice].csDel == "yes") {
      sRights += "1";
    } else {
      sRights += "0";
    }
    if (_tabObj[vObjectIndice].csRight == "yes") {
      sRights += "1";
    } else {
      sRights += "0";
    }
    if (_tabObj[vObjectIndice].parentNode.csLinkObj == "yes") {
      sRightLink = "1";
    }
    var bModif = false;
    if (_ModeShowObj == "Upd") {
      bModif = true;
    }
    showObj(bModif,incDBName,
            '',
            _tabObj[vObjectIndice].csObjectURI,
            _tabObj[vObjectIndice].csPrfUri,
            _tabObj[vObjectIndice].csObjectDBTable,
            _tabObj[vObjectIndice].csDocsDBName,
            _tabObj[vObjectIndice].csLinkId,
            _tabObj[vObjectIndice].parentNode.csNodeID,
            _tabObj[vObjectIndice].text,
            _RightFrame.name,
            sRights,
            sRightLink,
            _sMngMode);
  }
  ///////////////////////
  //   DRAG & DROP     //
  ///////////////////////
  var vDraggedNode = null;
  function doDragStart(vNodeCur) {
    vDraggedNode = vNodeCur;
  }
  function doDrop(vNodeCur) {
    if (_bMngMode) {
      doDropMng(vNodeCur);
    }
    vDraggedNode = null;
  }
  ///////////////////////////////
  // OTHERS                    //
  ///////////////////////////////
  function getPath(vCurNode) {
    var sReturn;
    sReturn = "";
    if (_initVal != vCurNode.csIndice) {
      sReturn = vCurNode.csLabelCode;
      //sReturn = vCurNode.text;
      if (vCurNode.parentNode != _tabNode[_initVal]) {
        sReturn = getPath(vCurNode.parentNode) + "/" + sReturn;
      }
    }
    return sReturn;
  }

  function fRapatriateGbl(sIdCtrl,p_sVal,p_sValId) {
    if(window.opener.fRapatriate) {
      window.opener.fRapatriate(sIdCtrl, p_sVal);
      window.close();
    }
    if(window.opener.fRapatriateId) {
      window.opener.fRapatriateId(sIdCtrl, p_sValId);
      window.close();
    }
    if(window.opener.fRapatriateNameID) {
      window.opener.fRapatriateNameID(sIdCtrl, p_sVal, p_sValId);
      window.close();
    }
    if(window.opener.fRapatriateNameIDPath) {
      if (_initVal != _curDispNode.csIndice) {
        window.opener.fRapatriateNameIDPath(sIdCtrl, p_sVal, p_sValId, getPath(_curDispNode));
        window.close();
      }
    }
  }

