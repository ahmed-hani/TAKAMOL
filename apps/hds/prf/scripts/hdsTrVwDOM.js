  //////////////////////////////////////
  //    DISPLAY ALL OR PART OF TREE   //
  //////////////////////////////////////
  function addItem(sName,sOnClick,pater,icon1,icon2,bPlus,sActionDbl) {
    var item;
    pater.EraseTextHTML();
    item = new WebFXTreeItem(sName,sOnClick,pater,icon1,icon2,bPlus,sActionDbl);
    pater.insertHTMLBeforeEnd();
    return item;
  }
  function addOneNode(elmtToDisplay,vParentNode)
  {
    var bPlus = 0;
    vParentNode.csLoad = true;
    // Add the node in the TreeView
    vIndiceNode = vIndiceNode + 1;
    var vCurIndice = vIndiceNode;
    vParentNode.EraseTextHTML();

    if (elmtToDisplay.getAttribute("IdChild")) {
      bPlus = 1;
    }
    else {
      if (elmtToDisplay.childNodes.length > 0) {
        if (elmtToDisplay.childNodes[0].nodeName == "Node") {
          bPlus = 1;
        } else if (elmtToDisplay.childNodes[0].nodeName == "Objects") {
          if (elmtToDisplay.childNodes[0].childNodes.length) {
            bPlus = 1;
          }
        }
      }
    }

    if (elmtToDisplay.getAttribute("Skeleton") == "2") { // Noeud de reference
      _tabNode[vCurIndice] = new WebFXTreeItem(elmtToDisplay.getAttribute("Label"),
                                                'javascript: onFolder('+vCurIndice+')',
                                                vParentNode,
                                                webFXTreeConfig.reffolderIcon,
                                                webFXTreeConfig.openrefFolderIcon,
                                                bPlus,
                                                _defaultNodeDblClick);
    } else {
      // Noeud partage
      if (vParentNode.csIsNodeLst == "yes" || elmtToDisplay.getAttribute("IsNodeLst") == "yes") {
        _tabNode[vCurIndice] = new WebFXTreeItem(elmtToDisplay.getAttribute("Label"),
                                                  'javascript: onFolder('+vCurIndice+')',
                                                  vParentNode,
                                                  webFXTreeConfig.sharedFoldericon,
                                                  webFXTreeConfig.openSharedfoldericon,
                                                  bPlus,
                                                  _defaultNodeDblClick);
      } else {
        // Noeud "normal"
        _tabNode[vCurIndice] = new WebFXTreeItem(elmtToDisplay.getAttribute("Label"),
                                                  'javascript: onFolder('+vCurIndice+')',
                                                  vParentNode,
				                                  getFolderImg(getFolderColor(elmtToDisplay.getAttribute("NodeType"))),
				                                  getFolderOpenImg(getFolderColor(elmtToDisplay.getAttribute("NodeType"))),
                                                  bPlus,
                                                  _defaultNodeDblClick);
      }
    }
    vParentNode.insertHTMLBeforeEnd();

    _tabNode[vCurIndice].csNodeID      = elmtToDisplay.getAttribute("NodeId");
    _tabNode[vCurIndice].csLabelCode   = elmtToDisplay.getAttribute("LabelCode");
    _tabNode[vIndiceNode].csDfltAssoc  = elmtToDisplay.getAttribute("DfltAssoc");
    _tabNode[vIndiceNode].csNodeType   = elmtToDisplay.getAttribute("NodeType");
    _tabNode[vCurIndice].csIndice      = vCurIndice;
    _tabNode[vCurIndice].csNode        = true;
    if (vParentNode.csIsNodeLst == "yes") {
      // si le pere est partage, gerer le courant comme partage
      _tabNode[vCurIndice].csIsNodeLst = "yes";
    } else {
      _tabNode[vCurIndice].csIsNodeLst = elmtToDisplay.getAttribute("IsNodeLst");
    }
    _tabNode[vCurIndice].csSkeleton    = elmtToDisplay.getAttribute("Skeleton");
    _tabNode[vCurIndice].csDataURI     = elmtToDisplay.getAttribute("DataURI");

    // NODE'S RIGHTS
    _tabNode[vCurIndice].csRead   = elmtToDisplay.getAttribute("R_READ");
    _tabNode[vCurIndice].csWrite  = elmtToDisplay.getAttribute("R_WRITE");
    _tabNode[vCurIndice].csMove   = elmtToDisplay.getAttribute("R_MOVE");
    _tabNode[vCurIndice].csCopy   = elmtToDisplay.getAttribute("R_COPY");
    _tabNode[vCurIndice].csDel    = elmtToDisplay.getAttribute("R_DEL");
    _tabNode[vCurIndice].csLink   = elmtToDisplay.getAttribute("R_LINK");
    if (elmtToDisplay.getAttribute("R_LINKOBJ") != null) { // Le droit de lier un objet n'a pas toujours existe
      _tabNode[vCurIndice].csLinkObj = elmtToDisplay.getAttribute("R_LINKOBJ");
    } else {
      _tabNode[vCurIndice].csLinkObj = elmtToDisplay.getAttribute("R_WRITE");
    }
    _tabNode[vCurIndice].csRight  = elmtToDisplay.getAttribute("R_RIGHTS");
    _tabNode[vCurIndice].csNext   = 0;
  }

  // DISPLAY ONE LEVEL //
  function dipslayOneLevel(elmtToDisplay,vCurIndice) {
    if (elmtToDisplay != null) {
      var curNodeBcl;
      var vCurIndiceBcl;
      _tabNode[vCurIndice].EraseTextHTML();
      _tabNode[vCurIndice].csLoad = true;
      for(var i=0; i < elmtToDisplay.childNodes.length; i++) {
        if (elmtToDisplay.childNodes[i].nodeName == "Node") {
          vIndiceNode = vIndiceNode + 1;
          vCurIndiceBcl = vIndiceNode;
          // Add the node in the TreeView
          curNodeBcl = elmtToDisplay.childNodes[i];
          if (curNodeBcl.getAttribute("Skeleton") == "2") { // Noeud de reference
            _tabNode[vIndiceNode] = new WebFXTreeItem(curNodeBcl.getAttribute("Label"),
                                                      'javascript: onFolder('+vIndiceNode+')',
                                                      _tabNode[vCurIndice],
                                                      webFXTreeConfig.reffolderIcon,
                                                      webFXTreeConfig.openrefFolderIcon,
                                                      curNodeBcl.getAttribute("IdChild"),
                                                      _defaultNodeDblClick);
          } else {
            // Noeud partage
            if (_tabNode[vCurIndice].csIsNodeLst == "yes" || curNodeBcl.getAttribute("IsNodeLst") == "yes") {
              _tabNode[vIndiceNode] = new WebFXTreeItem(curNodeBcl.getAttribute("Label"),
                                                        'javascript: onFolder('+vIndiceNode+')',
                                                        _tabNode[vCurIndice],
                                                        webFXTreeConfig.sharedFoldericon,
                                                        webFXTreeConfig.openSharedfoldericon,
                                                        curNodeBcl.getAttribute("IdChild"),
                                                        _defaultNodeDblClick);
            } else {
              // Noeud "normal"
              _tabNode[vIndiceNode] = new WebFXTreeItem(curNodeBcl.getAttribute("Label"),
                                                        'javascript: onFolder('+vIndiceNode+')',
                                                        _tabNode[vCurIndice],
				                                        getFolderImg(getFolderColor(curNodeBcl.getAttribute("NodeType"))),
				                                        getFolderOpenImg(getFolderColor(curNodeBcl.getAttribute("NodeType"))),
                                                        curNodeBcl.getAttribute("IdChild"),
                                                        _defaultNodeDblClick);
            }
          }
          _tabNode[vIndiceNode].csLabelCode  = curNodeBcl.getAttribute("LabelCode");
          _tabNode[vIndiceNode].csNodeID     = curNodeBcl.getAttribute("NodeId");
          _tabNode[vIndiceNode].csDfltAssoc  = curNodeBcl.getAttribute("DfltAssoc");
          _tabNode[vIndiceNode].csNodeType   = curNodeBcl.getAttribute("NodeType");
          _tabNode[vIndiceNode].csIndice     = vIndiceNode;
          _tabNode[vIndiceNode].csNode       = true;
          if (_tabNode[vCurIndice].csIsNodeLst == "yes") {
            // si le pere est partage, gerer le courant comme partage
            _tabNode[vIndiceNode].csIsNodeLst = "yes";
          } else {
            _tabNode[vIndiceNode].csIsNodeLst  = curNodeBcl.getAttribute("IsNodeLst");
          }
          _tabNode[vIndiceNode].csSkeleton   = curNodeBcl.getAttribute("Skeleton");
          _tabNode[vIndiceNode].csDataURI    = curNodeBcl.getAttribute("DataURI");
          // NODE'S RIGHTS
          _tabNode[vIndiceNode].csRead    = curNodeBcl.getAttribute("R_READ");
          _tabNode[vIndiceNode].csWrite   = curNodeBcl.getAttribute("R_WRITE");
          _tabNode[vIndiceNode].csMove    = curNodeBcl.getAttribute("R_MOVE");
          _tabNode[vIndiceNode].csCopy    = curNodeBcl.getAttribute("R_COPY");
          _tabNode[vIndiceNode].csDel     = curNodeBcl.getAttribute("R_DEL");
          _tabNode[vIndiceNode].csLink    = curNodeBcl.getAttribute("R_LINK");
          if (curNodeBcl.getAttribute("R_LINKOBJ") != null) {
            _tabNode[vIndiceNode].csLinkObj = curNodeBcl.getAttribute("R_LINKOBJ");
          } else {
            _tabNode[vIndiceNode].csLinkObj = curNodeBcl.getAttribute("R_WRITE");
          }
          _tabNode[vIndiceNode].csRight   = curNodeBcl.getAttribute("R_RIGHTS");
          _tabNode[vIndiceNode].csNext    = 0;

          // Noeud virtuel pour affichage "plus"
          //if (curNodeBcl.getAttribute("IdChild")) {
          //}
        } else {
          if (elmtToDisplay.childNodes[i].nodeName == "Objects") {
            var vObjsLst = elmtToDisplay.childNodes[i].getElementsByTagName("Object");
            var vObjBcl,vObjRight,vObjInfoType;
            for(var j=0; j < vObjsLst.length; j++) {
              vIndiceObj = vIndiceObj+1;
              vObjBcl = vObjsLst[j];
              vObjRight = vObjBcl.getElementsByTagName("RIGHTS");
              vObjRight = vObjRight[0];
              vObjInfoType = vObjBcl.getElementsByTagName("Attributes");
              vObjInfoType = vObjInfoType[0];

              _tabObj[vIndiceObj] = new WebFXTreeItem( vObjBcl.getAttribute("Label"),
                                                      'javascript: onObject('+vIndiceObj+')',
                                                      _tabNode[vCurIndice],
                                                      getEltImg(getFolderColor(vObjBcl.getAttribute("PrfId"))),
                                                      getEltImg(getFolderColor(vObjBcl.getAttribute("PrfId"))),
                                                      0,
                                                      getObjDblCickAction(vIndiceObj,'FolderObjs'));
              _tabObj[vIndiceObj].csLinkId    = vObjBcl.getAttribute("LinkId");
              _tabObj[vIndiceObj].csLabelCode = vObjBcl.getAttribute("LabelCode");
              _tabObj[vIndiceObj].csObjectURI = vObjBcl.getAttribute("ObjectURI");
              _tabObj[vIndiceObj].csNumOrder  = vObjBcl.getAttribute("NumOrder");
              _tabObj[vIndiceObj].csIndice    = vIndiceObj;
              _tabObj[vIndiceObj].csEltRef    = vObjBcl.getAttribute("EltRef");
              _tabObj[vIndiceObj].csRead      = vObjRight.getAttribute("R_READ");
              _tabObj[vIndiceObj].csWrite     = vObjRight.getAttribute("R_WRITE");
              _tabObj[vIndiceObj].csMove      = vObjRight.getAttribute("R_MOVE");
              _tabObj[vIndiceObj].csCopy      = vObjRight.getAttribute("R_COPY");
              _tabObj[vIndiceObj].csDel       = vObjRight.getAttribute("R_DEL");
              _tabObj[vIndiceObj].csRight     = vObjRight.getAttribute("R_RIGHTS");

              _tabObj[vIndiceObj].csObjectDKeyName = vObjInfoType.getAttribute("ObjectDKeyName");
              _tabObj[vIndiceObj].csObjectDBTable  = vObjInfoType.getAttribute("ObjectDBTable");
              _tabObj[vIndiceObj].csDocsDBName     = vObjInfoType.getAttribute("DocsDBName");
              _tabObj[vIndiceObj].csPrfUri         = vObjInfoType.getAttribute("PrfUri");

              _tabObj[vIndiceObj].csNode = false;
            }
          }
        }
      }
      var sNext = elmtToDisplay.getAttribute("Next");
      var sEnd = elmtToDisplay.getAttribute("End");
      var bVirtualNode = 0;
      if (sNext && sEnd && sEnd == "no") {
        _tabNode[vCurIndice].csNext   = sNext;
        bVirtualNode = 1;
      }
      else {
        _tabNode[vCurIndice].csNext   = -1;
        bVirtualNode = 0;
      }
      if (bVirtualNode) {
        vIndiceNode = vIndiceNode + 1;
        _tabNode[vIndiceNode] = new WebFXTreeItem(" ",
                                                  'javascript: onNextPage('+vIndiceNode+')',
                                                  _tabNode[vCurIndice],
                                                  webFXTreeConfig.virtualIcon,
                                                  webFXTreeConfig.virtualIcon,
                                                  0,
                                                  webFXTreeConfig.defaultDblClick);
        _tabNode[vIndiceNode].isVirtual = 1;
        _tabNode[vIndiceNode].csIndice  = vIndiceNode;
      }
      _tabNode[vCurIndice].insertHTMLBeforeEnd();
    }
  }


