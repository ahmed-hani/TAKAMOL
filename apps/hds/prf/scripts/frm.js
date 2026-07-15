  var _EltIdxFrm = null;
  var _ObjToolBarFrm = null;
  function getEltIdxFrm() {
    if (_EltIdxFrm == null) {
      _EltIdxFrm = findFrame('IndexFrm');
      /*
      if (window.parent.parent.parent.parent) { // FolderFrame : function = Obj
        if (window.parent.parent.parent.parent.frames['IndexFrm']) {
          _EltIdxFrm = window.parent.parent.parent.parent.frames['IndexFrm'];
        }
      }
      */
    }
    return _EltIdxFrm;
  }
  function getObjToolBarFrm() {
    if (_ObjToolBarFrm == null) {
        _ObjToolBarFrm = findFrame('ObjToolBar');
    }
    return _ObjToolBarFrm;
  }
  function getObjType() {
    var objType = null;
    if (getEltIdxFrm() != null) {
        var objSelectNode = getEltIdxFrm().document.forms.OBJECTTYPE.OBJTYPSEL;
        var objOptionSelected = objSelectNode.options[objSelectNode.options.selectedIndex];
        objType = objOptionSelected.getAttribute("csObjType");

    } else {
      if (getObjToolBarFrm() != null) {
        // TODO
      }
    }
    return objType;
  }
  function getProfileURI() {
    var esprf = null;
    if (getEltIdxFrm() != null) {
        var objSelectNode = getEltIdxFrm().document.forms.OBJECTTYPE.OBJTYPSEL;
        var objOptionSelected = objSelectNode.options[objSelectNode.options.selectedIndex];
        esprf = objOptionSelected.getAttribute("csProfileURI");
    } else {
      if (getObjToolBarFrm() != null) {
        esprf = getObjToolBarFrm().getProfileURI();
      }
    }
    return esprf;
  }
  function getNodeType() {
    var nodeType = _iDfltNodeType;
    if (getEltIdxFrm() != null) {
        var objSelectNode = getEltIdxFrm().document.forms.OBJECTTYPE.select2;
        if(objSelectNode) {
          nodeType = objSelectNode.value;
        }

    }
    return nodeType;
  }

function findFrameRec(parentFrame, frameName) {
    try {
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
    }
    catch(e) {}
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
  function getFrameTree () {
    return findFrame('FolderTree');
  }

  function selectRecord(dbName, tableName, ukFieldValue,lNodeId,lIndiceNodeTab) {
    var vUrl = "GetRecords?Template="+sd_hdsPath+"/templates/AddObjToNode.htm"
             + "&IndiceNodeTab=" + lIndiceNodeTab
             + "&PrfURI="+getProfileURI()
             + "&NodeID=" + lNodeId
             + "&DBName="+dbName
             + "&TableName="+tableName
             + "&Code="+ukFieldValue;
    window.open(vUrl,'FolderObjs');
  }
