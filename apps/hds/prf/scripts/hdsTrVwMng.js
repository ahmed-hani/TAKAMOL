  //////////////////////////////////
  // Gestion de la barre d'outils //
  //////////////////////////////////
  function deSelectNode() {
    _tabNode[_initVal].deSelect();
  }
  function fctNoDispToolBar() {
    DispToolBar.style.display = "";
    DivToolBar.style.display = "";
    NoDispToolBar.style.display = "none";
  }

  function fctDispToolBar() {
    NoDispToolBar.style.display = "";
    DispToolBar.style.display = "none";
    DivToolBar.style.display = "none";

    uncopyNode();
    uncopyDoc();
  }
  function fMngNodeSelect_ToolBar(vNodeD) {
    if (vNodeD.csLink == "yes") {
      addImage.style.display="";
    } else {
      addImage.style.display="none";
    }
    if (vNodeD.csCopy == "yes") {
      copyImage.style.display="";
    } else {
      copyImage.style.display="none";
    }
    if (vNodeD.csWrite == "yes") {
      modifyImage.style.display="";
    } else {
      modifyImage.style.display="none";
    }
    if (vNodeD.csLinkObj == "yes") {
      if (vNodeD == _tabNode[_initVal]) {
        addObjImage.style.display="none";
        assocObjImage.style.display="none";
      } else {
        addObjImage.style.display="";
        assocObjImage.style.display="";
      }
    } else {
      assocObjImage.style.display="none";
      addObjImage.style.display="none";
    }
    if (vNodeD.csRight == "yes") {
      rightImage.style.display="";
    } else {
      rightImage.style.display="none";
    }
    if (vNodeD.csIsNodeLst == "yes") {
      if (vNodeD.parentNode && vNodeD.parentNode.csWrite == "yes") {
        delImage.style.display="";
      } else {
        delImage.style.display="none";
      }
    } else {
      if (vNodeD.csDel == "yes") {
        delImage.style.display="";
      } else {
        delImage.style.display="none";
      }
    }
    copyDocImage.style.display="none";
    if(prfAssoc){
    
    	prfAssoc.style.display="";
    }
  }
  function fMngObjectSelect_ToolBar(vObject) {
    addImage.style.display="none";
    assocObjImage.style.display="none";
    addObjImage.style.display="none";
    modifyImage.style.display="none";

    if (vObject.csCopy == "yes") {
      copyDocImage.style.display="";
    } else {
      copyDocImage.style.display="none";
    }
    if (vObject.csRight == "yes") {
      rightImage.style.display="";
    } else {
      rightImage.style.display="none";
    }
    if (vObject.csDel == "yes") {
      delImage.style.display="";
    } else {
      delImage.style.display="none";
    }
    copyImage.style.display="none";    
  }
  /////////////////////////////
  //    MANGMENT OF NODES    //
  /////////////////////////////
  // ADD A NEW NODE TO THE SELECTED NODE //
  function addNode() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      var vURL = 'PRFMngProfiles?PRFDBName=${sd.prfDBName}'
               + '&PRFService=MngProfilesService'
               + '&Template=${sd.hdsPrfPath}/templates/AddNode.htm'
               + '&Command=getProfilesServiceList'
               + '&ServiceName=HDS'
               + '&ParentName='+vNodeD.text
               + '&ParentID='+vNodeD.csNodeID
               + '&IndiceNodeTab='+vNodeD.csIndice
               + '&Skeleton='+vNodeD.csSkeleton;
    window.open(vURL,_RightFrame.name);
    } else {
      msgSelectNode();
    }
  }
  // ADD A COPY OF A NODE TO THE SELECTED NODE //
  function addNodeCp() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode) && _Skeleton != null) {
      if(_Skeleton==vNodeD){
        alertES("RefFolderEqualsTargetFolder");
      }
      else {
        if (vNodeD.csWrite == "yes") {
          var vUrl = 'PRFMngProfiles?PRFDBName=${sd.prfDBName}'
                   + '&PRFService=MngProfilesService'
                   + '&Command=getProfilesServiceList'
                   + '&ServiceName=HDS'
                   + '&Template=${sd.hdsPrfPath}/templates/AddNode.htm'
                   + '&ParentID='+vNodeD.csNodeID
                   + '&ParentName='+vNodeD.text
                   + '&IndiceNodeTab='+vNodeD.csIndice
                   + '&NodeName=Copie de '+_Skeleton.text
                   + '&RootNodeSkeleton='+_Skeleton.csNodeID
                   + '&DfltAssoc='+_Skeleton.csDfltAssoc
                   + '&NodeType='+_Skeleton.csNodeType
                   + '&NodeCopy=yes';
          window.open(vUrl,_RightFrame.name);
        } else {
          alertES("InsufficientRightsForDestinationFolder");
        }
      }
    } else {
      msgSelectNode();
    }
  }
  // CALL FROM THE RIGHT FRAME (AddNode) //
  function addNodeCallBack(vIndiceNodeTab,vName,vDfltAssoc,vNodeType,vRootNodeSkeleton,vRightHerit,vModeSkeleton) {
    var vNodeD = _tabNode[vIndiceNodeTab];
    if (vNodeD!=null && vNodeD.csNodeID != null) {
      if ((vName!=null)&&(vName!="")) {
        var sRightHerit = "False";
        if (vRightHerit) {
	        sRightHerit = "True";
        }
        var xmlParam = getXmlRpcHeaderHDS('AddNode',false);
          xmlParam += '<DefaultDBName>'+incDBName+'</DefaultDBName>\n'
          xmlParam += '<Command>AddNode</Command>\n'
          xmlParam += '<ParentID>'+vNodeD.csNodeID+'</ParentID>\n'
          xmlParam += '<NodeName>'+unescape(vName)+'</NodeName>\n'
          xmlParam += '<DfltAssoc>'+vDfltAssoc+'</DfltAssoc>\n'
          xmlParam += '<NodeType>'+vNodeType+'</NodeType>\n'
          xmlParam += '<RightsAddition>'+sRightHerit+'</RightsAddition>\n'
          xmlParam += '<FullObjects>'+_bDispElt+'</FullObjects>\n'
          xmlParam += '<FullNodes>'+_sFullNodes+'</FullNodes>\n'
        if (vRootNodeSkeleton != "") {
          xmlParam += '<DupliqAttrNode>1</DupliqAttrNode>\n'
          xmlParam += '<RootNodeSkeleton>'+vRootNodeSkeleton+'</RootNodeSkeleton>\n'
        } else {
          xmlParam += '<Skeleton>'+vModeSkeleton+'</Skeleton>\n'

        }
        xmlParam += getXmlRpcFooterHDS();
        var tmpXMLDoc = OpenXmlHttpRpcSync2('HDSTreeView?DefaultDBName='+incDBName,xmlParam);
        if (tmpXMLDoc != null) {
          addOneNode(tmpXMLDoc, vNodeD);
          alertES("FolderCreated");
        }
      }
    } else {
      msgSelectNode();
    }
  }
  //WHEN FOLDER SELECTED GET THE NODE AND CLOSE WINDOW
  function closeOnSelection(){
	  var vNodeD = _tabNode[_initVal].getSelected();
	  if(parent.window.opener.fRapatriateNameID) {
	 		parent.window.opener.fRapatriateNameID('NODE',vNodeD.text,vNodeD.csNodeID);
	   }
	  parent.window.close();
  
  } 
  function updAttrNodeCallBack(vNodeID,vObjectURI) {
    var vNodeD = _curDispNode;
    if (vNodeD!=null && vNodeD.csNodeID == vNodeID) {
      var vURL = 'HDSTreeView?DefaultDBName='+incDBName
               + '&Command=UpdAttrNode'
               + '&NodeID='+vNodeID
               + '&ObjectURI='+vObjectURI;
      var tmpXMLDoc = OpenXmlHttpSync2(vURL);
      if (tmpXMLDoc != null) {
        vNodeD.csDataURI = vObjectURI;
      }
      // refresh node
      var sNodeLabel = shortLabel(vNodeD.text);
      showNodeContent(vNodeD.csNodeID,sNodeLabel,_RightFrame.name,_sMngMode);
    }
  }
  function modifyObjNameCallBack(vNewDocName,childObj) {
    var vNodeD = _curDispNode;
    if (vNodeD != null && childObj != null) {
      if (vNewDocName != childObj.text) {
        vIndiceObj = vIndiceObj+1;
        _tabObj[vIndiceObj] = addItem( vNewDocName,
                                      'javascript: onObject('+vIndiceObj+')',
                                      vNodeD,
                                      childObj.icon,
                                      childObj.icon,
                                      0,
                                      getObjDblCickAction(vIndiceObj,'FolderObjs'));
        _tabObj[vIndiceObj].csLinkId         = childObj.csLinkId;
        _tabObj[vIndiceObj].csObjectURI      = childObj.csObjectURI;
        _tabObj[vIndiceObj].csNumOrder       = childObj.csNumOrder;
        _tabObj[vIndiceObj].csIndice         = vIndiceObj;
        _tabObj[vIndiceObj].csRead           = childObj.csRead;
        _tabObj[vIndiceObj].csWrite          = childObj.csWrite;
        _tabObj[vIndiceObj].csMove           = childObj.csMove;
        _tabObj[vIndiceObj].csCopy           = childObj.csCopy;
        _tabObj[vIndiceObj].csDel            = childObj.csDel;
        _tabObj[vIndiceObj].csRight          = childObj.csRight;
        _tabObj[vIndiceObj].csObjectDKeyName = childObj.csObjectDKeyName;
        _tabObj[vIndiceObj].csObjectDBTable  = childObj.csObjectDBTable;
        _tabObj[vIndiceObj].csDocsDBName     = childObj.csDocsDBName;
        _tabObj[vIndiceObj].csPrfUri         = childObj.csPrfUri;

        _tabObj[vIndiceObj].csNode = false;

        childObj._remove();
      }
    }
  }
  // CALL FROM THE RIGHT FRAME (mngNode) //
  function modifyNodeCallBack(vNewName,vDfltAssoc,vNodeType,vModeSkeleton,vRightHerit,vMode) {
    var vNodeD = _curDispNode;
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      if (vNewName != null && vNewName != "") {
        var sRightHerit = "False";
        if (vRightHerit) {
	        sRightHerit = "True";
        }
        var xmlParam = getXmlRpcHeaderHDS('ModifyNode',false);
          xmlParam += '<DefaultDBName>'+incDBName+'</DefaultDBName>\n';
          xmlParam += '<Command>ModifyNode</Command>\n';
          xmlParam += '<NodeID>'+vNodeD.csNodeID+'</NodeID>\n';
          xmlParam += '<NodeName>'+unescape(vNewName)+'</NodeName>\n';
          xmlParam += '<DfltAssoc>'+vDfltAssoc+'</DfltAssoc>\n';
          xmlParam += '<NodeType>'+vNodeType+'</NodeType>\n';
          xmlParam += '<Skeleton>'+vModeSkeleton+'</Skeleton>\n';
          xmlParam += '<RightsAddition>'+sRightHerit+'</RightsAddition>\n';
          xmlParam += '<FullObjects>'+_bDispElt+'</FullObjects>\n';
          xmlParam += '<FullNodes>'+_sFullNodes+'</FullNodes>\n';
          xmlParam += getXmlRpcFooterHDS();

        var tmpXMLDoc = OpenXmlHttpRpcSync2('HDSTreeView?DefaultDBName='+incDBName,xmlParam);
        if (tmpXMLDoc != null) {
          if (vNewName != vNodeD.text) {
            addOneNode(tmpXMLDoc, vNodeD.parentNode);
            onFolder(vNodeD.getPreviousSibling().csIndice);
            vNodeD.remove();
          } else {
            vNodeD.csDfltAssoc  = vDfltAssoc;
            vNodeD.csNodeType   = vNodeType;
            vNodeD.csSkeleton   = vModeSkeleton;
            if (vMode == 0) {
              onFolder(vNodeD.csIndice);
            } else if (vMode == 1) {
              modifyNode();
            }
          }
        }
      }
    } else {
      msgSelectNode();
    }
  }
  // CALL FROM THE RIGHT FRAME (mngnode ou treeroot) //
  function rightNodeCallBack(nodeID) {
    var vNodeD = _curSelectedNode;
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      var vURL = 'HDSTreeView?DefaultDBName='+incDBName
               + '&Command=GetLevelPage'
               + '&NodeID='+nodeID
               + '&Count=0'
               + '&First=0'
               + '&GetNode=False'
               + '&GetObj=False';
      var tmpXMLDoc = OpenXmlHttpSync2(vURL);
      if (tmpXMLDoc != null) {
        vNodeD.csRead   = tmpXMLDoc.getAttribute("R_READ");
        vNodeD.csWrite  = tmpXMLDoc.getAttribute("R_WRITE");
        vNodeD.csMove   = tmpXMLDoc.getAttribute("R_MOVE");
        vNodeD.csCopy   = tmpXMLDoc.getAttribute("R_COPY");
        vNodeD.csDel    = tmpXMLDoc.getAttribute("R_DEL");
        vNodeD.csLink   = tmpXMLDoc.getAttribute("R_LINK");
        if (tmpXMLDoc.getAttribute("R_LINKOBJ") != null) {
          vNodeD.csLinkObj = tmpXMLDoc.getAttribute("R_LINKOBJ");
        } else {
          vNodeD.csLinkObj = tmpXMLDoc.getAttribute("R_WRITE");
        }
        vNodeD.csRight  = tmpXMLDoc.getAttribute("R_RIGHTS");
      }
    } else {
      msgSelectNode();
    }
  }
  function rightObjectCallBack(objectURI,sPrfUri) {
    if (_bDispElt == "True") {
      var vObjD = _curSelectedObject;
      if ((vObjD!=null)&&!(vObjD.csNode)) {
        var vURL = 'HDSUtilities?HDSService=HDSData&DefaultDBName='+incDBName
                 + '&Command=rightsObject'
                 + '&ObjectURI='+objectURI
                 + '&ObjectPrfURI='+sPrfUri;
        var tmpXMLDoc = OpenXmlHttpSync2(vURL);
        if (tmpXMLDoc != null) {
          vObjD.csRead   = tmpXMLDoc.getAttribute("R_READ");
          vObjD.csWrite  = tmpXMLDoc.getAttribute("R_WRITE");
          vObjD.csMove   = tmpXMLDoc.getAttribute("R_MOVE");
          vObjD.csCopy   = tmpXMLDoc.getAttribute("R_COPY");
          vObjD.csDel    = tmpXMLDoc.getAttribute("R_DEL");
          vObjD.csRight  = tmpXMLDoc.getAttribute("R_RIGHTS");
        }
      } else {
        msgSelectNode();
      }
    }
  }
  // RENAME THE SELECTED NODE //
  function modifyNode() {
    _curDispNode = _curSelectedNode;
    var vNodeD = _curSelectedNode;
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      showNode(vNodeD.csNodeID,
               vNodeD.csLabelCode, //text,
               vNodeD.csDfltAssoc,
               vNodeD.csNodeType,
               vNodeD.csSkeleton,
               vNodeD.csDataURI,
               _RightFrame.name,
               "",_sMngMode);
    } else {
      msgSelectNode();
    }
  }
  // SELECT A NODE TO COPY IT //
  function copyNode() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null) && (vNodeD.csNode)) {
      _Skeleton = vNodeD;
      messageDIV.style.display = "";
      messageCpNode.innerHTML = "${tr.CopyMode_CurrentObject} " + vNodeD.text;
    } else
      msgSelectNode();

  }
  // UNSELECT A SELECTED (COPY) NODE //
  function uncopyNode() {
    _Skeleton = null;
    messageDIV.style.display = "none";
    messageCpNode.innerHTML = "";
  }
  // MODIFICATION OF RIGHT FOR THE SELECTED NODE //
  function rightsNode() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if (vNodeD!=null) {
      if (vNodeD.csNode) {
        var isRootNode = isRootNodeSelected(vNodeD,isRootNode);
        Mng_RightNode(vNodeD.text,vNodeD.csNodeID,'FolderObjs',isRootNode);
      } else {
        Mng_RightObject(vNodeD.text,vNodeD.csObjectURI,'FolderObjs',vNodeD.csPrfUri);
      }
    } else
      msgSelectNode();
  }
  
  // check if the node given in the parameter is the root
  function isRootNodeSelected(vNodeD){
      var result = true;
      if(vNodeD != null){
          if(vNodeD.csLabelCode != "Root" || (typeof vNodeD.parentNode !== 'undefined') ){
              result = false;
          }
      }
      return result;
  }

  function shareNodeCp() {
    var vNodeD = _tabNode[_initVal].getSelected();
    shareNode(vNodeD,_Skeleton);
  }
  function moveNodeCp() {
    var vNodeD = _tabNode[_initVal].getSelected();
    moveNode(_Skeleton,vNodeD);
  }
  function shareNode(vNodeD,vNodeS) {
    if (_sNodeLst == "True") {
      if ((vNodeD!=null)&&(vNodeD.csNode) && vNodeS != null) {
        if (vNodeD.csLink == "yes") {
          if (vNodeS.csMove == "yes") {
            vURL = 'HDSTreeView?Command=ShareOnMoveNode'
                 + '&DefaultDBName='+incDBName
                 + '&NodeID='+vNodeS.csNodeID
                 + '&DestNodeID='+vNodeD.csNodeID
                 + '&NodeLst='+_sNodeLst;
            var tmpXMLDoc = OpenXmlHttpSync2(vURL);
            if (tmpXMLDoc != null) {
              addOneNode(tmpXMLDoc, vNodeD);
            }
          } else {
            alertES("InsufficientRightsToMoveThisFolder");
          }
        } else {
          alertES("InsufficientRightsToMoveIntoThisFolder");
        }
      } else {
        msgSelectNode();
      }
    }
  }

  //////////////////////////////////////
  //    REMODE CURRENT NODE OR OBJECT //
  //////////////////////////////////////
  // REMOVE THE SELECTED NODE/OBJECT //
  function delNode() {
    var vNodeD = _tabNode[_initVal].getSelected();
    var vURL = '';
    if (vNodeD!=null) {
      if (vNodeD.csNode) {
        var sAskMsg = "${tr.AreYouSureYouWantToDeleteTheFolder} "+vNodeD.text;
        if (vNodeD.csIsNodeLst == "yes") {
          sAskMsg = "${tr.AreYouSureYouWantToDeleteSharedFolder} " + vNodeD.text + " ?";
        }
        if (confirm(sAskMsg)) {
          if (vNodeD.csIsNodeLst != "yes") {
            vURL = 'HDSTreeView?DefaultDBName='+incDBName
                 + '&Command=DeleteNode'
                 + '&NodeID=' + vNodeD.csNodeID
                 + '&FullObjects='+_bDispElt
                 + '&FullNodes='+_sFullNodes;
          } else {
            if (vNodeD.parentNode) {
              vURL = 'HDSTreeView?DefaultDBName='+incDBName
                   + '&Command=UnSharedNode'
                   + '&NodeID=' + vNodeD.csNodeID
                   + '&ParentID='+vNodeD.parentNode.csNodeID
                   + '&FullObjects='+_bDispElt
                   + '&FullNodes='+_sFullNodes;
            }
          }
          var tmpXMLDoc = OpenXmlHttpSync2(vURL);
          if (tmpXMLDoc != null) {
            // Suppression du Noeud dans le TreeView
            vNodeD.remove();
          }
        }
      }
      else {
        detachObject(vNodeD);
      }
    } else {
      msgSelectNode();
    }
  }
  ///////////////////////////////
  //    MANGMENT OF OBJECTS    //
  ///////////////////////////////
  function detachObject(vObj) {
    if (vObj!=null) {
      if (detachObj(vObj.text,vObj.parentNode.csNodeID,vObj.csObjectURI,vObj.csLinkId,vObj.csPrfUri)) {
        // Suppression du Noeud dans le TreeView
        onFolder(vObj.parentNode.csIndice);
        vObj.remove();
      }
    }
  }
  function detachObj(sObjName,lNodeId,sObjectURI,lLinkID,sPrfURI) {
    var vRet = false;
    var sAskMsg = "";
    var vURL = "";
    if ("${sd.hdsDetachOrDelete}" == "delete") {
      var tabAttr = getRecordAttributes ('', '', sObjectURI);
      sAskMsg = "${tr.AreYouSureYouWantToDeleteObject}\n" + sObjName;
      vURL = 'Delete?DBName=' + tabAttr[0]
           + '&TableName='    + tabAttr[1]
           + '&ProfileURI='   + sPrfURI
           + '&Code='         + tabAttr[2];
    } else {
      sAskMsg = "${tr.AreYouSureYouWantToDetachObject}\n" + sObjName;
      vURL = 'HDSTreeView?DefaultDBName='+incDBName
           + '&Command=DeleteObject'
           + '&NodeID='+lNodeId
           + '&ObjectURI='+sObjectURI
           + '&PrfURI='+sPrfURI
           + '&LinkID='+lLinkID
           + '&FullObjects='+_bDispElt
           + '&FullNodes='+_sFullNodes;
    }
    if (confirm(sAskMsg)) {
      beforeDetachObj(sObjName,lNodeId,sObjectURI,lLinkID,sPrfURI);
      var tmpXMLDoc = OpenXmlHttpSync2(vURL);
      if (tmpXMLDoc != null) {
        vRet = true;
      }
      afterDetachObj(sObjName,lNodeId,sObjectURI,lLinkID,sPrfURI,vRet)
    }
    return vRet;
  }
  var _ModeAddObj = null;
  var _NodeId = -1;
  var _IndiceNodeTab = -1;
  function eraseAssocObjVar () {
    _ModeAddObj = null;
    _NodeId = -1;
    _IndiceNodeTab = -1;
  }
  function getModeAddObj() {
    return _ModeAddObj;
  }
  function getAssocObj_NodeId() {
    return _NodeId;
  }
  function getAssocObj_IndiceNodeTab() {
    return _IndiceNodeTab;
  }

  function addObjNode() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      _ModeAddObj = "Create";
      _NodeId = vNodeD.csNodeID;
      _IndiceNodeTab = vNodeD.csIndice;
      var vUrl = "ShowPage?Template=${sd.hdsPrfPath}/templates/FolderFrame.htm"
               + "&function=Obj"
               + "&UseFM=yes&ServiceName=HDS"
               + "&DispObjectTypeID="+vNodeD.csDfltAssoc
               + "&NodeID="+vNodeD.csNodeID
               + "&IndiceNodeTab="+vNodeD.csIndice
               + "&HDSFrom=AddObjToNode";
      window.open(vUrl,_RightFrame.name);
    } else {
      msgSelectNode();
    }
  }
  // ADD AN OBJECT TO A NODE //
  function assocObjNode() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      _ModeAddObj = "Search";
      _NodeId = vNodeD.csNodeID;
      _IndiceNodeTab = vNodeD.csIndice;
      var vUrl = "ShowPage?Template=${sd.hdsPrfPath}/templates/FolderFrame.htm"
               + "&function=Obj"
               + "&Mode=search"
               + "&UseFM=yes&ServiceName=HDS"
               + "&DispObjectTypeID="+vNodeD.csDfltAssoc
               + "&NodeID="+vNodeD.csNodeID
               + "&IndiceNodeTab="+vNodeD.csIndice
               + "&HDSFrom=AssocObjToNode";
      window.open(vUrl,_RightFrame.name);
    } else {
      msgSelectNode();
    }
  }
  function moveObjCp() {
    var vNodeD = _tabNode[_initVal].getSelected();
    moveObj(_DocuCopy,vNodeD);
  }
  function addObjNodeCp() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      if (vNodeD.csWrite == "yes") {
        var tabAttr = getRecordAttributes ('', '', _DocuCopy.csObjectURI);
        var sUrl2 = "ShowPage?Template=Records/frmUpdate.htm"
                  + "&Code="+tabAttr[2]
                  + "&AlphaKey="+_sAlphaKey
                  + "&Action=this"
                  + "&DBName="+tabAttr[0]
                  + "&TableName="+tabAttr[1]
                  + "&DBTable="+tabAttr[1]
                  + "&ContextParams=R.ProfileURI="+_DocuCopy.csPrfUri+";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.ServicesList=hds"
                  + ";HDS.AllowDisplayDoc="+_AllowDisplayDoc
                  + ";HDS.NodeID="+vNodeD.csNodeID
                  + ";HDS.IndiceNodeTab="+vNodeD.csIndice
                  + ";HDS.ModeDupliq=yes"
                  + "&UseFM=yes";
        window.open(sUrl2, 'FolderObjs');
      } else {
        alertES("InsufficientRightsForDestinationFolder");
      }
    } else {
      msgSelectNode();
    }
  }
  // ADD A SELECTED OBJECT TO A NODE //
  function assocObjNodeCp() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode)) {
      if (vNodeD.csWrite == "yes") {
        var tabAttr = getRecordAttributes ('', '', _DocuCopy.csObjectURI);
        var vURL = "GetRecords?Template=${sd.hdsPrfPath}/templates/AddObjToNode.htm"
                 + "&IndiceNodeTab="+vNodeD.csIndice
                 + "&PrfURI="+_DocuCopy.csPrfUri
                 + "&NodeID="+vNodeD.csNodeID
                 + "&DBName="+tabAttr[0]
                 + "&TableName="+tabAttr[1]
                 + "&Code="+tabAttr[2];
        window.open(vURL,_RightFrame.name);
      } else {
        alertES("InsufficientRightsForDestinationFolder");
      }
    } else {
      msgSelectNode();
    }
  }
  // SELECT AN OBJECT TO COPY IT //
  function copyDoc() {
    var vNodeD = _tabNode[_initVal].getSelected();
    if ((vNodeD!=null)&&(vNodeD.csNode==false)) {
      callBackCopyDoc(vNodeD)
    } else {
      msgSelectNode();
    }
  }

  // UNSELECT A SELECTED (COPY) OBJECT //
  function uncopyDoc() {
    _DocuCopy = null;
    docmessageDIV.style.display = "none";
    messageCpObj.innerHTML = "";
  }
  function assocObjNodeCallBack_Boucle(vNodeID,vIndiceNodeTab,vObjCur,vName,bRefreshFolder,sPrfURI) {
        var xmlParam = getXmlRpcHeaderHDS('AddObject',false);
          xmlParam += '<DefaultDBName>'+incDBName+'</DefaultDBName>\n'
          xmlParam += '<Command>AddObject</Command>\n'
          xmlParam += '<NodeID>'+vNodeID+'</NodeID>\n'
          xmlParam += '<ObjectURI>'+vObjCur+'</ObjectURI>\n'
          xmlParam += '<PrfURI>'+sPrfURI+'</PrfURI>\n'
          xmlParam += '<DocName>'+vName+'</DocName>\n'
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
                 + '&FullNodes=False'
                 + '&FullObjects=False';
        var tmpXMLDoc = OpenXmlHttpSync2(vURL);
*/
        if (tmpXMLDoc != null) {
          if (vIndiceNodeTab != "" && _tabNode[vIndiceNodeTab]) {
            if (_bDispElt == "True") {
              vIndiceObj = vIndiceObj + 1;
              _tabObj[vIndiceObj] = addItem(tmpXMLDoc.getAttribute("Label"),
                                            'javascript: onObject('+vIndiceObj+')',
                                            _tabNode[vIndiceNodeTab],
                                            getEltImg(getFolderColor(tmpXMLDoc.getAttribute("PrfId"))),
                                            getEltImg(getFolderColor(tmpXMLDoc.getAttribute("PrfId"))),
                                            0,
                                            getObjDblCickAction(vIndiceObj,'FolderObjs'));
              _tabObj[vIndiceObj].csLinkId    = tmpXMLDoc.getAttribute("LinkId");
              _tabObj[vIndiceObj].csObjectURI = tmpXMLDoc.getAttribute("ObjectURI");
              _tabObj[vIndiceObj].csNumOrder = tmpXMLDoc.getAttribute("NumOrder");
              _tabObj[vIndiceObj].csIndice    = vIndiceObj;
              _tabObj[vIndiceObj].csNode      = false;
              var objElt;
              for(var i=0; i < tmpXMLDoc.childNodes.length; i++) {
                objElt = tmpXMLDoc.childNodes[i];
                if (objElt.nodeName == "RIGHTS") {
                  _tabObj[vIndiceObj].csRead      = objElt.getAttribute("R_READ");
                  _tabObj[vIndiceObj].csWrite     = objElt.getAttribute("R_WRITE");
                  _tabObj[vIndiceObj].csMove      = objElt.getAttribute("R_MOVE");
                  _tabObj[vIndiceObj].csCopy      = objElt.getAttribute("R_COPY");
                  _tabObj[vIndiceObj].csDel       = objElt.getAttribute("R_DEL");
                  _tabObj[vIndiceObj].csRight     = objElt.getAttribute("R_RIGHTS");
                }
                if (objElt.nodeName == "Attributes") {
                  _tabObj[vIndiceObj].csObjectDKeyName = objElt.getAttribute("ObjectDKeyName");
                  _tabObj[vIndiceObj].csObjectDBTable  = objElt.getAttribute("ObjectDBTable");
                  _tabObj[vIndiceObj].csDocsDBName     = objElt.getAttribute("DocsDBName");
                  _tabObj[vIndiceObj].csPrfUri         = objElt.getAttribute("PrfUri");
                }
              }
              //_tabNode[vIndiceNodeTab].csLoad = true;
            }
            // Afficher les infos dossier
            if (bRefreshFolder) {
              onFolder(vIndiceNodeTab);
            }
          }
        }
  }
  // CALL FROM THE RIGHT FRAME (AddObjToNode) //
  function assocObjNodeCallBackMng(vNodeID,vIndiceNodeTab,vObjCur,vName,sPrfURI) {
    if (vNodeID!=null) {
      if ((vObjCur!=null)&&(vName!=null)&&(vName!="")) {
        eraseAssocObjVar();
        assocObjNodeCallBack_Boucle(vNodeID,vIndiceNodeTab,vObjCur,vName,true,sPrfURI);
      }
    } else {
      msgSelectNode();
    }
  }
  function moveNode(nodeCur,nodeTgt) {
    if (nodeCur != nodeTgt && nodeTgt.csNode==true) {
      if (nodeCur.csNode == true) {
        if (nodeTgt.csLink == "yes") {
          if (nodeCur.csMove == "yes") {
            var vURL = 'HDSTreeView?Command=MoveNode'
                     + '&DefaultDBName='+incDBName
                     + '&NodeID='+nodeCur.csNodeID
                     + '&DestNodeID='+nodeTgt.csNodeID
                     + '&NodeLst='+_sNodeLst;
            var tmpXMLDoc = OpenXmlHttpSync2(vURL);
            if (tmpXMLDoc != null) {
              nodeCur.remove();
              addOneNode(tmpXMLDoc, nodeTgt);
            }
          } else {
            alertES("InsufficientRightsToMoveThisFolder");
          }
        } else {
          alertES("InsufficientRightsToMoveIntoThisFolder");
        }
      }
    }
  }
  function moveObj(elementCur,nodeTgt) {
      if (elementCur.csNode == false) {
        // MOVE A OBJECT
        if (elementCur.csMove == "yes") {
          if (nodeTgt.csWrite == "yes") {
            if (elementCur.parentNode.csWrite == "yes") {
              var vURL = '';
              vURL = 'HDSTreeView?DefaultDBName='+incDBName
                   + '&Command=MoveObject'
                   + '&NodeID='+elementCur.parentNode.csNodeID
                   + '&LinkID='+elementCur.csLinkId
                   + '&DestNodeID='+nodeTgt.csNodeID
                   + '&ObjectURI='+elementCur.csObjectURI
                   + '&PrfURI='+elementCur.csPrfUri
                   + '&FullObjects=True'
                   + '&FullNodes=False';
              var tmpXMLDoc = OpenXmlHttpSync2(vURL);
              if (tmpXMLDoc != null) {
                var objEls          = tmpXMLDoc.getElementsByTagName("Object");
                var maxLinkID       = -1;
                var vObjectURI      = "";
                var vNumOrder       = "";
                var vObjectDKeyName = "";
                var vObjectDBTable  = "";
                var vDocsDBName     = "";
                var objLabel        = "";
                var vEltRef         = "";
                var vRead           = "";
                var vWrite          = "";
                var vMove           = "";
                var vCopy           = "";
                var vDel            = "";
                var vRight          = "";
                var vPrfUri         = "";
                var vPrfId          = "-1";
                for (var i = 0; i < objEls.length; i++) {
                  if (objEls[i].getAttribute("ObjectURI") == elementCur.csObjectURI && maxLinkID <= objEls[i].getAttribute("LinkId")) {
                    maxLinkID        = objEls[i].getAttribute("LinkId");
                    vObjectURI       = objEls[i].getAttribute("ObjectURI");
                    vNumOrder       = objEls[i].getAttribute("NumOrder");
                    objLabel         = objEls[i].getAttribute("Label");
                    vEltRef          = objEls[i].getAttribute("EltRef");
                    vPrfId           = objEls[i].getAttribute("PrfId");
                    var objElt;
                    for(var j=0; j < objEls[i].childNodes.length; j++) {
                      objElt = objEls[i].childNodes[j];
                      if (objElt.nodeName == "RIGHTS") {
                        vRead      = objElt.getAttribute("R_READ");
                        vWrite     = objElt.getAttribute("R_WRITE");
                        vMove      = objElt.getAttribute("R_MOVE");
                        vCopy      = objElt.getAttribute("R_COPY");
                        vDel       = objElt.getAttribute("R_DEL");
                        vRight     = objElt.getAttribute("R_RIGHTS");
                      }
                      if (objElt.nodeName == "Attributes") {
                        vObjectDKeyName  = objElt.getAttribute("ObjectDKeyName");
                        vObjectDBTable   = objElt.getAttribute("ObjectDBTable");
                        vDocsDBName      = objElt.getAttribute("DocsDBName");
                        vPrfUri          = objElt.getAttribute("PrfUri");
                      }
                    }
                  }
                }
                if (maxLinkID >= 0) {
                  elementCur.remove();
                  //if (nodeTgt.csLoad == true) {
                    nodeTgt.csLoad = true;
                    vIndiceObj = vIndiceObj+1;
                    _tabObj[vIndiceObj] = addItem( objLabel,
                                                  'javascript: onObject('+vIndiceObj+')',
                                                  nodeTgt,
                                                  getEltImg(getFolderColor(vPrfId)),
                                                  getEltImg(getFolderColor(vPrfId)),
                                                  0,
                                                  getObjDblCickAction(vIndiceObj,'FolderObjs'));
                    _tabObj[vIndiceObj].csNode           = false;
                    _tabObj[vIndiceObj].csObjectURI      = vObjectURI;
                    _tabObj[vIndiceObj].csNumOrder      =  vNumOrder;
                    _tabObj[vIndiceObj].csObjectDKeyName = vObjectDKeyName;
                    _tabObj[vIndiceObj].csObjectDBTable  = vObjectDBTable;
                    _tabObj[vIndiceObj].csDocsDBName     = vDocsDBName;
                    _tabObj[vIndiceObj].csPrfUri         = vPrfUri;

                    _tabObj[vIndiceObj].csIndice    = vIndiceObj;
                    _tabObj[vIndiceObj].csLinkId    = maxLinkID;

                    _tabObj[vIndiceObj].csEltRef    = vEltRef;
                    _tabObj[vIndiceObj].csRead      = vRead;
                    _tabObj[vIndiceObj].csWrite     = vWrite;
                    _tabObj[vIndiceObj].csMove      = vMove;
                    _tabObj[vIndiceObj].csCopy      = vCopy;
                    _tabObj[vIndiceObj].csDel       = vDel;
                    _tabObj[vIndiceObj].csRight     = vRight;
                  //}
                }
              }
            } else {
              alertES("InsufficientRightsForSourceFolder");
            }
          } else {
            alertES("InsufficientRightsForDestinationFolder");
          }
        } else {
          alertES("InsufficientRightsToMoveThisObject");
        }
      }
  }
  function eltdown() {
    var selectedelt = _tabNode[_initVal].getSelected();
    if ((selectedelt!=null)&&(selectedelt.csNode==false)&& "${Sort}" == "NUMORDER") {
    	var vParentNode = selectedelt.parentNode;
        var newPos = parseInt(selectedelt.csNumOrder)+1;
        if (newPos <= parseInt(vParentNode.childNodes[vParentNode.childNodes.length-1].csNumOrder)) {
          var vURL = "HDSTreeView?Command=MoveObject&FullObjects=True&FullNodes=False&DefaultDBName=" + incDBName;
          vURL = vURL + "&NodeID=" + vParentNode.csNodeID;
          vURL = vURL + "&LinkID=" + selectedelt.csLinkId;
          vURL = vURL + "&DestNodeID=" + vParentNode.csNodeID;
          vURL = vURL + "&ObjectURI=" + selectedelt.csObjectURI;
          vURL = vURL + "&PrfURI=" + selectedelt.csPrfUri;
          vURL = vURL + "&NumOrder=" + newPos;
          var tmpXMLDoc = OpenXmlHttpSync2(vURL);
          if(tmpXMLDoc != null){






              //refresh du treeview
              var tabobj = new Array();
              for (var i = 0; i < vParentNode.childNodes.length; i++) {
                if(vParentNode.childNodes[i].csNode == false) {
                    tabobj[i] = vParentNode.childNodes[i];

                    webFXTreeHandler.all[vParentNode.childNodes[i].id] = null;
                    var tmp = document.getElementById(vParentNode.childNodes[i].id);
                    if (tmp) {
                        tmp.parentNode.removeChild(tmp);
                    }
                    tmp = document.getElementById(vParentNode.childNodes[i].id + '-cont');
                    if (tmp) {
                        tmp.parentNode.removeChild(tmp);
                    }
                    
                    
                }
              }
              vParentNode.childNodes.length = vParentNode.childNodes.length - tabobj.length;

              var objDest = null;
              var index_cur = -1;
              var index_dest = -1;
              for (var i = 0; i < tabobj.length; i++) {
                  if (selectedelt == tabobj[i]) {
                      index_cur = i;
                  }
                  if (newPos == tabobj[i].csNumOrder) {
                      index_dest = i;
                      objDest = tabobj[index_dest];
                  }
              }
              tabobj[index_cur] = objDest;
              objDest.csNumOrder = selectedelt.csNumOrder;
              tabobj[index_dest] = selectedelt;
              selectedelt.csNumOrder = newPos;
              
              for (var i = 0; i < tabobj.length; i++) {
                _tabObj[tabobj[i].csIndice] = addItem( tabobj[i].text,
                                                      'javascript: onObject('+tabobj[i].csIndice+')',
                                                      vParentNode,
                                                      tabobj[i].icon,
                                                      tabobj[i].openicon,
                                                      0,
                                                      getObjDblCickAction(tabobj[i].csIndice,'FolderObjs'));

                _tabObj[tabobj[i].csIndice].csLinkId         = tabobj[i].csLinkId;
                _tabObj[tabobj[i].csIndice].csObjectURI      = tabobj[i].csObjectURI;
                _tabObj[tabobj[i].csIndice].csNumOrder       = tabobj[i].csNumOrder;
                _tabObj[tabobj[i].csIndice].csIndice         = tabobj[i].csIndice;
                _tabObj[tabobj[i].csIndice].csRead           = tabobj[i].csRead;
                _tabObj[tabobj[i].csIndice].csWrite          = tabobj[i].csWrite;
                _tabObj[tabobj[i].csIndice].csMove           = tabobj[i].csMove;
                _tabObj[tabobj[i].csIndice].csCopy           = tabobj[i].csCopy;
                _tabObj[tabobj[i].csIndice].csDel            = tabobj[i].csDel;
                _tabObj[tabobj[i].csIndice].csRight          = tabobj[i].csRight;
                _tabObj[tabobj[i].csIndice].csObjectDKeyName = tabobj[i].csObjectDKeyName;
                _tabObj[tabobj[i].csIndice].csObjectDBTable  = tabobj[i].csObjectDBTable;
                _tabObj[tabobj[i].csIndice].csDocsDBName     = tabobj[i].csDocsDBName;
                _tabObj[tabobj[i].csIndice].csPrfUri         = tabobj[i].csPrfUri;

                _tabObj[tabobj[i].csIndice].csNode = false;
              }
              _tabObj[selectedelt.csIndice].select();

          }
        } else {
          alert(newPos);
        }
    }
  }
  function eltup() {
    var selectedelt = _tabNode[_initVal].getSelected();
    if ((selectedelt!=null)&&(selectedelt.csNode==false)&& "${Sort}" == "NUMORDER") {
    	var vParentNode = selectedelt.parentNode;
        var newPos = parseInt(selectedelt.csNumOrder)-2;
        if (newPos > -2) {
          var vURL = "HDSTreeView?Command=MoveObject&FullObjects=True&FullNodes=False&DefaultDBName=" + incDBName;
          vURL = vURL + "&NodeID=" + vParentNode.csNodeID;
          vURL = vURL + "&LinkID=" + selectedelt.csLinkId;
          vURL = vURL + "&DestNodeID=" + vParentNode.csNodeID;
          vURL = vURL + "&ObjectURI=" + selectedelt.csObjectURI;
          vURL = vURL + "&PrfURI=" + selectedelt.csPrfUri;
          vURL = vURL + "&NumOrder=" + newPos;
          var tmpXMLDoc = OpenXmlHttpSync2(vURL);
          if(tmpXMLDoc != null){
            newPos++;







              //refresh du treeview
            var tabobj = new Array();
            for (var i = 0; i < vParentNode.childNodes.length; i++) {
              if(vParentNode.childNodes[i].csNode == false) {
                  tabobj[i] = vParentNode.childNodes[i];
                  webFXTreeHandler.all[vParentNode.childNodes[i].id] = null;
                  var tmp = document.getElementById(vParentNode.childNodes[i].id);
                  if (tmp) {
                      tmp.parentNode.removeChild(tmp);
                  }
                  tmp = document.getElementById(vParentNode.childNodes[i].id + '-cont');
                  if (tmp) {
                      tmp.parentNode.removeChild(tmp);
                  }
                  
                  
              }
            }
            vParentNode.childNodes.length = vParentNode.childNodes.length - tabobj.length;

            var objDest = null;
            var index_cur = -1;
            var index_dest = -1;
            for (var i = 0; i < tabobj.length; i++) {
                if (selectedelt == tabobj[i]) {
                    index_cur = i;
                }
                if (newPos == tabobj[i].csNumOrder) {
                    index_dest = i;
                    objDest = tabobj[index_dest];
                }
            }
            tabobj[index_cur] = objDest;
            objDest.csNumOrder = selectedelt.csNumOrder;
            tabobj[index_dest] = selectedelt;
            selectedelt.csNumOrder = newPos;
              
            for (var i = 0; i < tabobj.length; i++) {
                _tabObj[tabobj[i].csIndice] = addItem( tabobj[i].text,
                                                      'javascript: onObject('+tabobj[i].csIndice+')',
                                                      vParentNode,
                                                      tabobj[i].icon,
                                                      tabobj[i].openicon,
                                                      0,
                                                      getObjDblCickAction(tabobj[i].csIndice,'FolderObjs'));

                _tabObj[tabobj[i].csIndice].csLinkId         = tabobj[i].csLinkId;
                _tabObj[tabobj[i].csIndice].csObjectURI      = tabobj[i].csObjectURI;
                _tabObj[tabobj[i].csIndice].csNumOrder       = tabobj[i].csNumOrder;
                _tabObj[tabobj[i].csIndice].csIndice         = tabobj[i].csIndice;
                _tabObj[tabobj[i].csIndice].csRead           = tabobj[i].csRead;
                _tabObj[tabobj[i].csIndice].csWrite          = tabobj[i].csWrite;
                _tabObj[tabobj[i].csIndice].csMove           = tabobj[i].csMove;
                _tabObj[tabobj[i].csIndice].csCopy           = tabobj[i].csCopy;
                _tabObj[tabobj[i].csIndice].csDel            = tabobj[i].csDel;
                _tabObj[tabobj[i].csIndice].csRight          = tabobj[i].csRight;
                _tabObj[tabobj[i].csIndice].csObjectDKeyName = tabobj[i].csObjectDKeyName;
                _tabObj[tabobj[i].csIndice].csObjectDBTable  = tabobj[i].csObjectDBTable;
                _tabObj[tabobj[i].csIndice].csDocsDBName     = tabobj[i].csDocsDBName;
                _tabObj[tabobj[i].csIndice].csPrfUri         = tabobj[i].csPrfUri;

                _tabObj[tabobj[i].csIndice].csNode = false;
              }
              _tabObj[selectedelt.csIndice].select();









          }
        } else {
            alert(newPos);
        }
    }
  }
  function doDropMng(vNodeCur) {
    if(vDraggedNode.parentNode == vNodeCur.parentNode && vNodeCur != vDraggedNode && vNodeCur.csNode==false && vDraggedNode.csNode==false  && "${Sort}" == "NUMORDER"){
      // on change l'ordre des documents d'un dossier
            
      var draggedLinkID = vDraggedNode.csLinkId;
      var targetRank = vNodeCur.csNumOrder;
      var nodeLabel = shortLabel(vNodeCur.text);

      var vURL = "HDSTreeView?Command=MoveObject&FullObjects=True&FullNodes=False&DefaultDBName=" + incDBName;
      vURL = vURL + "&NodeID=" + vNodeCur.parentNode.csNodeID;
      vURL = vURL + "&LinkID=" + draggedLinkID;
      vURL = vURL + "&DestNodeID=" + vNodeCur.parentNode.csNodeID;
      vURL = vURL + "&ObjectURI=" + vNodeCur.csObjectURI;
      vURL = vURL + "&PrfURI=" + vNodeCur.csPrfUri;
      vURL = vURL + "&NumOrder=" + targetRank;
      var tmpXMLDoc = OpenXmlHttpSync2(vURL);
      if(tmpXMLDoc != null){
        //refresh de la liste des documents � droite
        //showNodeContent(vNodeCur.parentNode.csNodeID,nodeLabel,_RightFrame.name,_sMngMode);

        //refresh du treeview
        var tabobj = new Array();
        for (var i = 0; i < vNodeCur.parentNode.childNodes.length; i++) {
          if(vNodeCur.parentNode.childNodes[i].csNode == false) {
              tabobj[i] = vNodeCur.parentNode.childNodes[i];
              webFXTreeHandler.all[vNodeCur.parentNode.childNodes[i].id] = null;
              var tmp = document.getElementById(vNodeCur.parentNode.childNodes[i].id);
              if (tmp) {
                  tmp.parentNode.removeChild(tmp);
              }
              tmp = document.getElementById(vNodeCur.parentNode.childNodes[i].id + '-cont');
              if (tmp) {
                  tmp.parentNode.removeChild(tmp);
              }
          }
        }
        vNodeCur.parentNode.childNodes.length = vNodeCur.parentNode.childNodes.length - tabobj.length;
        
        var index_cur;
        var index_dragged;
        var index_total = tabobj.length;

        for (var i = 0; i < tabobj.length; i++) {
            if (vNodeCur == tabobj[i]) {
                index_cur = i;
	        }
            if (vDraggedNode == tabobj[i]) {
                index_dragged = i;
            }
        }
        if (index_dragged < index_cur) {
          var obj = tabobj[index_dragged];
          obj.csNumOrder = tabobj[index_cur].csNumOrder;
          for(var i = index_dragged; i <= index_cur && i < tabobj.length-1; i++){
            tabobj[i+1].csNumOrder = tabobj[i].csNumOrder;
            tabobj[i] = tabobj[i+1];
          }
          tabobj[index_cur] = obj;
        }
        if (++index_cur < index_dragged) {
          var obj = tabobj[index_dragged];
          obj.csNumOrder = tabobj[index_cur].csNumOrder;
          for(var i = index_dragged; i >= index_cur && i > 0; i--){
            tabobj[i-1].csNumOrder = tabobj[i].csNumOrder;
            tabobj[i] = tabobj[i-1];
          }
          tabobj[index_cur] = obj;
        }

        for (var i = 0; i < tabobj.length; i++) {
          _tabObj[tabobj[i].csIndice] = addItem( tabobj[i].text,
                                                'javascript: onObject('+tabobj[i].csIndice+')',
                                                vNodeCur.parentNode,
                                                tabobj[i].icon,
                                                tabobj[i].openicon,
                                                0,
                                                getObjDblCickAction(tabobj[i].csIndice,'FolderObjs'));

          _tabObj[tabobj[i].csIndice].csLinkId         = tabobj[i].csLinkId;
          _tabObj[tabobj[i].csIndice].csObjectURI      = tabobj[i].csObjectURI;
          _tabObj[tabobj[i].csIndice].csNumOrder       = tabobj[i].csNumOrder;
          _tabObj[tabobj[i].csIndice].csIndice         = tabobj[i].csIndice;
          _tabObj[tabobj[i].csIndice].csRead           = tabobj[i].csRead;
          _tabObj[tabobj[i].csIndice].csWrite          = tabobj[i].csWrite;
          _tabObj[tabobj[i].csIndice].csMove           = tabobj[i].csMove;
          _tabObj[tabobj[i].csIndice].csCopy           = tabobj[i].csCopy;
          _tabObj[tabobj[i].csIndice].csDel            = tabobj[i].csDel;
          _tabObj[tabobj[i].csIndice].csRight          = tabobj[i].csRight;
          _tabObj[tabobj[i].csIndice].csObjectDKeyName = tabobj[i].csObjectDKeyName;
          _tabObj[tabobj[i].csIndice].csObjectDBTable  = tabobj[i].csObjectDBTable;
          _tabObj[tabobj[i].csIndice].csDocsDBName     = tabobj[i].csDocsDBName;
          _tabObj[tabobj[i].csIndice].csPrfUri         = tabobj[i].csPrfUri;

          _tabObj[tabobj[i].csIndice].csNode = false;
        }
      }
    }

    if (vDraggedNode != vNodeCur && vNodeCur.csNode==true) {
      if (vDraggedNode.csNode == true) {
        if (vNodeCur.csLink == "yes") {
          if (vDraggedNode.csMove == "yes") {
            // MOVE A NODE
            if (_ctrlPressed && _sNodeLst == "True") {
              shareNode(vNodeCur,vDraggedNode);
            } else {
              moveNode(vDraggedNode,vNodeCur);
            }
          } else {
            alertES("InsufficientRightsToMoveThisFolder");
          }
        } else {
          alertES("InsufficientRightsToMoveIntoThisFolder");
        }
      } else {
        moveObj(vDraggedNode,vNodeCur);
      }
    }
  }

