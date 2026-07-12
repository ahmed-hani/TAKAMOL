 var _Schema = "esdb";
 var _SchemaPrf = "esprf";
 var _Sep = "/";

 var _FullSchema = _Schema +":"+_Sep+_Sep+_Sep;
 var _FullSchemaOLD = _Schema +":"+_Sep+_Sep;
 var _LgthFullSchema = 8;
 var _LgthFullSchemaOLD = 7;


      function isURI(ukFieldValue) {
        var bRet = false;
        if (ukFieldValue.length > _LgthFullSchema) {
          if (ukFieldValue.substr(0,_LgthFullSchema) == _FullSchema) {
            bRet = true;
          }
        }
        return bRet;
      }
      function isURI_old(ukFieldValue) {
        var bRet = false;
        if (ukFieldValue.length > _LgthFullSchemaOLD) {
          if (ukFieldValue.substr(0,_LgthFullSchemaOLD) == _FullSchemaOLD) {
            bRet = true;
          }
        }
        return bRet;
      }

 var _FullSchemaPrf = _SchemaPrf +":"+_Sep+_Sep+_Sep;
 var _LgthFullSchemaPrf = 9;
      function isURIPrf(ukFieldValue) {
        var bRet = false;
        if (ukFieldValue.length > _LgthFullSchemaPrf) {
          if (ukFieldValue.substr(0,_LgthFullSchemaPrf) == _FullSchemaPrf) {
            bRet = true;
          }
        }
        return bRet;
      }


      // dbName : Nom de la base ou vide
      // tablename : Nom de la table ou vide
      // ukFieldValue : Identifiant de l'objet ou URI
      function getObjectURI(dbName, tableName, ukFieldValue) {
        var objectURI = null;
        ukFieldValue=String(ukFieldValue);
        ukFieldValue=ukFieldValue.replace(/'/g,"");
        if (isURI(ukFieldValue) || isURI_old(ukFieldValue)) {
          objectURI = ukFieldValue;
        }
        else {
          objectURI=_FullSchema+dbName+_Sep+tableName;
          if (ukFieldValue && ukFieldValue != "") {
            objectURI+=_Sep+ukFieldValue;
          }
        }
        return objectURI;
      }

      // dbName : Nom de la base ou vide
      // tablename : Nom de la table ou vide
      // ukFieldValue : Identifiant de l'objet ou URI
      function getRecordAttributes (dbName, tableName, ukFieldValue) {
        var recordAttributes =new Array();
        ukFieldValue=String(ukFieldValue);
        ukFieldValue=ukFieldValue.replace(/'/g,"");
        if (isURI(ukFieldValue)) {
          var tmpURI = ukFieldValue.substring(_LgthFullSchema, ukFieldValue.length);
          var firstSlashIndex = tmpURI.indexOf(_Sep);
          var lastSlashIndex = tmpURI.lastIndexOf(_Sep);
          recordAttributes[0] = tmpURI.substring(0, firstSlashIndex);
          recordAttributes[1] = tmpURI.substring(firstSlashIndex+1, lastSlashIndex);
          recordAttributes[2] = tmpURI.substring(lastSlashIndex+1, tmpURI.length);
        } else if (isURI_old(ukFieldValue)) {
          var tmpURI = ukFieldValue.substring(_LgthFullSchemaOLD, ukFieldValue.length);
          var firstSlashIndex = tmpURI.indexOf(_Sep);
          var lastSlashIndex = tmpURI.lastIndexOf(_Sep);
          recordAttributes[0] = tmpURI.substring(0, firstSlashIndex);
          recordAttributes[1] = tmpURI.substring(firstSlashIndex+1, lastSlashIndex);
          recordAttributes[2] = tmpURI.substring(lastSlashIndex+1, tmpURI.length);
        } else if (isURIPrf(ukFieldValue)) {
          var tmpURI = ukFieldValue.substring(_LgthFullSchemaPrf, ukFieldValue.length);
          var firstSlashIndex = tmpURI.indexOf(_Sep);
          var lastSlashIndex = tmpURI.lastIndexOf(_Sep);
          recordAttributes[0] = tmpURI.substring(0, firstSlashIndex);
          recordAttributes[1] = tmpURI.substring(firstSlashIndex+1, lastSlashIndex);
          recordAttributes[2] = tmpURI.substring(lastSlashIndex+1, tmpURI.length);
        } else {
          recordAttributes[0] = dbName;
          recordAttributes[1] = tableName;
          recordAttributes[2] = ukFieldValue;
        }
        return recordAttributes;
      }
