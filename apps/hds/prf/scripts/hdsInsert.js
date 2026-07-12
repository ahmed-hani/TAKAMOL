var _InsNodeId = null;
var _InsHDSFrom = null;


function doObjRules(sDBName, sTableName, sKey) {
  var profileID = getObjType()
  if (profileID == null) {
    profileID = -1;
  }
  objRules(sDBName, sTableName, sKey, profileID,false,_cstInsertMode,RECORD.getProfileURI());
}

function majHDS() {
  // do HDS Rules / WKF / Rights
  if (RECORD.getKey() != null) {
    //addObjFullRights(RECORD.getDBName(), RECORD.getTableName(), trimStr(RECORD.getKey()), RECORD.getProfileURI());
    //doObjRules(RECORD.getDBName(), RECORD.getTableName(), trimStr(RECORD.getKey()));
  }
}

function doObjTreeCreate(objRcd) {
  if (objRcd.getKey() != null) {
    var FolderFrame = getFrameTree();
    //addObjFullRights(objRcd.getDBName(), objRcd.getTableName(), trimStr(objRcd.getKey()));
    selectRecord(objRcd.getDBName(), objRcd.getTableName(), trimStr(objRcd.getKey()),FolderFrame.getAssocObj_NodeId(),FolderFrame.getAssocObj_IndiceNodeTab());
  }
}
function doAfterInsNodeAttr(objRcd) {
  var FolderFrame = getFrameTree();
  if (FolderFrame != undefined) {
    _InsHDSFrom = null;
    var sObjectURI  = getObjectURI(objRcd.getDBName(), objRcd.getTableName(), trimStr(objRcd.getKey()));
    FolderFrame.updAttrNodeCallBack(_InsNodeId,sObjectURI);
  }
}
function doHDSJob() {
  var bReturn = false;
  if (_InsHDSFrom == "FromMngNode") {
    bReturn = true;
    try {
      RECORD.insert(doAfterInsNodeAttr, viewError);
    }
    catch(e) {
      alert(e);
    }
  } else {
    var FolderFrame = getFrameTree();
    if (FolderFrame != undefined && FolderFrame.getModeAddObj) {
      if (FolderFrame.getModeAddObj() == "Create") {
        bReturn = true;
        try {
          RECORD.insert(doObjTreeCreate, viewError);
        }
        catch(e) {
          alert(e);
        }
      }
    }
  }
  return bReturn;
}

function confirmOK_HDS(record) {
  majHDS();
  confirmOK(record);
}

function send() {
  if (!doHDSJob()) {
    try {
      RECORD.insert(confirmOK_HDS, viewError);
      majHDS();
      refreshRS();
    }
    catch(e) {
      alert(e);
    }
  }
}


function updateRecordHDS(record) {
  majHDS();
  updateRecord(record);
}

function sendAndUpdate() {
  if (!doHDSJob()) {
    try {
      RECORD.insert(updateRecordHDS, viewError);

      RECORD.showDocs();
      refreshRS();
    }
    catch(e) {
      alert(e);
    }
  }
}

function insertNewRecordHDS(record) {
  majHDS();
  insertNewRecord(record);
}

function sendAndInsert() {
  if (!doHDSJob()) {
    try {
      var sMassiveInsert = RECORD.getAttribute('MassiveInsert');
      if (sMassiveInsert == "Enable") {
        copy();
      }
      RECORD.insert(insertNewRecordHDS, viewError);
      majHDS();
      refreshRS();
    }
    catch(e) {
      alert(e);
    }
  }
}

