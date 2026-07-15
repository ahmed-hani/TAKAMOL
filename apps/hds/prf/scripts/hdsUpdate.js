function doObjRules(sDBName, sTableName, sKey) {
  var profileID = getObjType()
  if (profileID == null) {
    profileID = -1;
  }
  objRules(sDBName, sTableName, sKey, profileID,true,_cstUpdateMode,RECORD.getProfileURI());
}

function dupliqDoc(sOldDKEY) {
  var sObjectURI  = getObjectURI(RECORD.getDBName(), RECORD.getTableName(), RECORD.getKey());
  var sDocFromURI  = getObjectURI(RECORD.getDBName(), RECORD.getTableName(), sOldDKEY);
  var vURlDuplicDoc = "HDSUtilities?HDSService=HDSData&Command=dupplicateDoc"
                    + "&DefaultDBName="+RECORD.getDBName()
                    + "&ObjectURI="+sObjectURI
                    + "&DocFromURI="+sDocFromURI
                    + "&DocFromPrfURI="+RECORD.getProfileURI()
                    + "&NodeID="+_NodeID;

  var tmpXMLDoc = OpenXmlHttpSync(vURlDuplicDoc);
}
function majHDS() {
  // do HDS Rules
  if (RECORD.getKey() != null) {
    //doObjRules(RECORD.getDBName(), RECORD.getTableName(), RECORD.getKey());
  }
}

function beforeDupliq() {
  RECORD.setMode(Record.MODE_INSERT);
  RECORD.setKey("");
  // faire ensorte que les champs soient modifies
  var fields = RECORD.getAllFields();
  var field;
  for (var i=0; i<fields.length; i++) {
    field =  fields[i];
    field.initialValue = "";
  }
}
function afterDupliq(sOldDKEY) {
 if (RECORD.getKey() != null && RECORD.getKey() != "") {
    //addObjFullRights(RECORD.getDBName(), RECORD.getTableName(), RECORD.getKey(), RECORD.getProfileURI());
    dupliqDoc(sOldDKEY);
    var vURL = "GetRecords?Template="+sd_hdsPath+"/templates/AddObjToNode.htm"
             + "&IndiceNodeTab="+_IndiceNodeTab
             + "&DBName="+ RECORD.getDBName()
             + "&TableName=" + RECORD.getTableName()
             + "&PrfURI="+RECORD.getProfileURI()
             + "&NodeID="+_NodeID
             + "&Code=" + RECORD.getKey();
   window.open(vURL,"FolderObjs");
 }
}

function send() {
  try {
    if (_ModeDupliq == "yes") {
      var sOldDKEY = RECORD.getKey();
      beforeDupliq();
      RECORD.insert(confirmOK, viewError);
      afterDupliq(sOldDKEY);
    } else {
      RECORD.update(confirmOK, viewError);
    }
    majHDS();
  }
  catch(e){
    alert(e);
  }
}

function sendAndUpdate() {
  try {
    if (_ModeDupliq == "yes") {
      var sOldDKEY = RECORD.getKey();
      beforeDupliq();
      RECORD.insert(updateRecord, viewError);
      afterDupliq();
    } else {
      RECORD.update(updateRecord, viewError);
    }
    majHDS();
  }
  catch(e){
    alert(e);
  }
}
