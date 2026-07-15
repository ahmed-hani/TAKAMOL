/**
Please note that if the mapping is changed in the dbspecificHSQLDB.java or other
dbspecifics, the values in the function updateSqlType(..) here under has to be modified
sebaf eem
*/

n = (document.all)? false:true

  // Variables globales
  var vRowIndex = 2; // Numero de ligne en traitement
  var sysMouseX;
  var sysMouseY;
  var vDriver = "";
  var vLastMenuDivID = "";
  var vClickOnMenuDiv = false;
  var vAutorizedSqlTypes = "";
  var vTqTarget = "";
  var IndexCount ;// number of column to be indexed


  function fRenumAnPaintRows(nAdd, nRemove,id)
  {
    var tableID;
    if(id == "alter"){
        tableID = id + "fields";
    }else{
        tableID = "fields";
        id  = '';
    }
    var tab = document.getElementById(tableID);
    var nbr = tab.rows.length;
    var vOrder=1;
    for (var i = 1; i < nbr; i++) {
      if ( nRemove > 0  || nAdd > 0 ) {
        var className=i%2==0?"":"alternation";
        fmodifyRowBG (tab.rows[i], className);
      }
      var obj = tab.rows[i];
      var inputIdsToModify = obj.getElementsByTagName("INPUT");

      for (var j=0; j<inputIdsToModify.length; j++)
        if (inputIdsToModify[j].getAttribute("id").indexOf(id+"order_")>-1)
           inputIdsToModify[j].value = vOrder++;
    }
  }

/*
  function doKeyUp2(event)  {
    if (event == undefined) event = window.event;
    // Ctrl + insert
    if (event.keyCode == 45) {
      insertOneEmptyRow(vRowIndex);
    }
    // Ctrl + supp
    if ((event.keyCode == 46) && (event.ctrlKey == true)) {
      removeOneRow();
    }
    // Ctrl + U
    if ((event.keyCode == 85) && (event.ctrlKey == true)) {
      fUpperCase();
    }
  }*/


  function insertOneEmptyRow(vPos, id) {
    var bodyId;
    if(id == "alter"){
        bodyId = id+"fieldsTBody";
    }else{
        bodyId = "fieldsTBody";
        id ='';
    }
    var curTBody = document.getElementById(bodyId);
    var tabRows= curTBody.getElementsByTagName('TR');
        var cl1=document.createElement("td");
        cl1.setAttribute('align' , 'center');
        cl1.setAttribute('width' , '20');
        cl1.innerHTML="<img id='"+id+"img' src='icons/icon16/add.gif' style='cursor: pointer;' title='Insert line below' onclick='insertOneEmptyRow(\"ROWINDEX\",\""+id+"\");'> "
        var cl2=document.createElement("td");
        cl2.setAttribute('align' , 'center');
        cl2.setAttribute('width' , '20');
        cl2.innerHTML="<img id='"+id+"img' src='icons/icon16/delete.gif' style='cursor: pointer;' title='Delete line' onclick='removeOneRow(\""+id+"\");' align='center'>"
        var cl3=document.createElement("td");
        cl3.setAttribute('align' , 'center');
        cl3.innerHTML="<input class='alternation' id='"+id+"order_1' size='4' readonly='readonly' value='"+vPos+"' name='order' style='background-color: rgb(212, 208, 200);' type='text'>"
        var cl4=document.createElement("td");
        cl4.innerHTML="<input class='alternation' id='"+id+"name_1' size='25' value='' name='name' onkeypress='return specialchar(event)' torqueattribute='name' type='text'>"
        var cl5=document.createElement("td");
        cl5.setAttribute('nowrap' ,'nowrap');
        cl5.innerHTML="<input class='alternation' id='"+id+"sqlType_1' size='25' readonly='readonly' value='' name='sqlType' torqueattribute='type' type='text'><img id='img' class='dim' src='icons/icon16/menu_multiNode.gif' title='List of values' onclick='showMenuDiv(this,\""+id+"DataType\");'>"
        var cl6=document.createElement("td");
        cl6.setAttribute('align' ,'center');
        cl6.innerHTML="<input class='alternation' id='"+id+"sqlSize_1' maxlength='4' size='4' value='' name='sqlSize' onkeypress='return isNumberKey(event)' torqueattribute='size' align='right' type='text'>"
        var cl7=document.createElement("td");
        cl7.setAttribute('align' ,'center');
        cl7.innerHTML="<input class='alternation' id='"+id+"sqlPK_1' name='"+id+"sqlPK' torqueattribute='primaryKey' onclick='updateSqlNullable(\""+id+"\");' value='ON' type='radio'>"
        var cl8=document.createElement("td");
        cl8.setAttribute('align' ,'center');
        cl8.innerHTML="<input class='alternation' id='"+id+"sqlNullable_1' checked='checked' name='sqlNullable' torqueattribute='required' value='ON' type='checkbox'>"

		var ro1=document.createElement("tr");
		ro1.setAttribute("onkeyup", "vRowIndex = this.rowIndex;");
		ro1.setAttribute("onmouseup", "vRowIndex = this.rowIndex;");

        ro1.appendChild(cl1);
        ro1.appendChild(cl2);
        ro1.appendChild(cl3);
        ro1.appendChild(cl4);
        ro1.appendChild(cl5);
        ro1.appendChild(cl6);
        ro1.appendChild(cl7);
        ro1.appendChild(cl8);

        var newNode = ro1;
    if (vPos == 'ROWINDEX')
      vPos = vRowIndex;
    if (vPos == 'ATEND')
      vPos = tabRows.length;

    if (vPos == tabRows.length  ) {
      // Insere la ligne a la fin
      curTBody.appendChild(newNode);
    }
    else {
      // Insere la ligne au dessous
      curTBody.insertBefore(newNode,tabRows[vPos]);
    }

    // Mise a jour des valeurs de la ligne
    var tabObjInput = newNode.getElementsByTagName('INPUT');
    for (var i = 0; i < tabObjInput.length; i++) {
      var obj = tabObjInput[i];
      var objId = obj.getAttribute('id');
      var objType = obj.getAttribute('type');

      if (objType.toUpperCase() == 'TEXT') {
        obj.value = '';
      }
      else if ( objType.toUpperCase() == 'RADIO') {
        obj.checked = false;
        obj.disabled = false;
      }
      else if ( objType.toUpperCase() == 'CHECKBOX') {
        obj.checked = true;
        obj.disabled = false;
      }
    }
    updateCellsId(id);
    fRenumAnPaintRows(1,0,id);
    vPos = vPos +1;
    if(document.getElementById(id+'name_' + vPos ) && /Firefox[\/\s](\d+\.\d+)/.test(navigator.userAgent)){
        document.getElementById(id+'name_' + vPos ).focus();
    }
  }


  function removeOneRow(id) {
    var bodyId;
    if(id == "alter"){
        bodyId = id+"fieldsTBody";
    }else{
        bodyId = "fieldsTBody";
        id = '';
    }
    var curTBody = document.getElementById(bodyId);
    var tabRows = curTBody.getElementsByTagName('TR');

    if ( tabRows.length > 1 ) {
        // Suppression ligne
        curTBody.removeChild(tabRows[vRowIndex - 1]);
    }
    else {
      // Tableau a une seule ligne
      insertOneEmptyRow('ATEND',id);
      curTBody.removeChild(tabRows[0]);
    }
    updateCellsId(id);
    fRenumAnPaintRows(0,1,id);
    var vPos = vRowIndex;
    if (vPos == (tabRows.length +1) )
      vPos = vPos - 1 ;
    document.getElementById(id+'name_' + vPos).focus();
  }


  // Vidage du tableau de description
  function setEmptyTableDesc(AskConfirm) {
    var vResult = true;
    if ( AskConfirm )
         vResult = confirm("${tr.WantToClearTableDescriptionGrid}");
    if ( vResult )  {
      // Vider zone id="CreateAs"
      document.getElementById('CreateAs').value = '';
      // Suppression du nom du fichier de description
      document.getElementById('csFileOpen').value = '';
      // Suppression du nom de la table
      document.getElementById('TableName').value = '';
      // Suppression de la zone de script sql
      //document.getElementById('DivSqlSchema').style.display = 'none';
      insertOneEmptyRow('ATEND');
      var obj = document.getElementById('fields');
      while ( obj.rows.length > 2) {
        obj.deleteRow(1);
      }
      insertOneEmptyRow('ATEND','alter');
      var obj = document.getElementById('alterfields');
      while ( obj != null && obj.rows.length > 2) {
        obj.deleteRow(1);
      }
      document.getElementById("altertablediv").style.display = "none";
      updateCellsId();
      updateCellsId('alter');
      fRenumAnPaintRows(0,1,'alter');
      fRenumAnPaintRows(0,1);
      document.getElementById('TableName').focus();
       if(document.getElementById('csFileOpen').value.length == 0){
             document.getElementById("DivFieldTable").style.display = "none";
       }

    }
  }


  function getXmlTableDesc(typeOfXmlString) {
    // Affichage de toutes les colonnes
    fAllCols('');
    // Mise en majuscules des noms de colonne + suppression espaces de debut et fin
    fUpperCase();

    var XmlCstables = "<record>\n";

    var TqXmlSchema = '';
    TqXmlSchema  = '<?xml version="1.0"?>\n';
    TqXmlSchema += '<!DOCTYPE database SYSTEM "http://db.apache.org/torque/dtd/database_3_1.dtd">\n';
    //TqXmlSchema += '<!DOCTYPE database SYSTEM "D:\\eclipse\\workspace\\es_dev\\torque\\dtd\\database_3_1.dtd">\n';

    // Nom base de donnees
    if ( document.getElementById('DataBase').value == '') {
      alert("${tr.PleaseEnterDataSourceName}");
      TqXmlSchema='';
      return TqXmlSchema;
    }
    else
      TqXmlSchema += '  <database name="' + document.getElementById('DataBase').value + '">\n';

    // Nom de la table
    if ( document.getElementById('TableName').value == '') {
      alert("${tr.PleaseEnterDatabaseTableName}");
      document.getElementById('TableName').focus();
      TqXmlSchema='';
      return TqXmlSchema;
    }
    else if ( isNoAlphaNumeric(document.getElementById('TableName').value) ) {
      alert("${tr.OnlyFollowingCharactersAuthorized_}");
      document.getElementById('TableName').focus();
      document.getElementById('TableName').select();
      TqXmlSchema='';
      return TqXmlSchema;
    }
    else {
      document.getElementById('TableName').value.toUpperCase();
      TqXmlSchema += '  <table name="' + document.getElementById('TableName').value + '" idMethod="native">\n';
      XmlCstables += "<DBTABLE>"+ document.getElementById('TableName').value + "</DBTABLE>\n";
      XmlCstables += "<FIELDS>\n  <table>\n";
    }

    // Lignes du tableau
    var curTBody = document.getElementById('fieldsTBody');
    var tabRows= curTBody.getElementsByTagName('TR');

    var vValue = "";
    vValueXmlCstables = "";
    var vAllColsName = "";

    for (var i = 0; i < tabRows.length; i++) {
      window.status = 'Line ' + (i+1) ;
      var tabCols = tabRows[i].getElementsByTagName('INPUT');

      TqXmlSchema += "    <column ";
      XmlCstables += "    <field>\n";

      for (var j=1; j < tabCols.length; j++) {
        var obj = tabCols[j];
        var objType = obj.getAttribute('type').toUpperCase();
        var objTqAtt = obj.getAttribute('torqueAttribute');

          if ( objType == 'RADIO' || objType == 'CHECKBOX' )  {
            // Boutons radio - cases a cocher
            if (obj.checked) {
              vValue = 'true';
              vValueXmlCstables = 'checked';
            }
            else  {
              vValue = 'false';
              vValueXmlCstables = 'unchecked';
            }
            // Attribut "required"
            if ( objTqAtt == "required" ) {
              if (!obj.checked)
                vValue = 'true';
              else
                vValue = 'false';
            }
          } // if (objType ...)
          else {
            // Attribut "name"
            if ( objTqAtt == "name" )  {
              if (obj.value == "" )  {
                alert("${tr.PleaseEnterFieldName}");
                obj.focus();
                TqXmlSchema='';
                return TqXmlSchema;
              }
              else if ( isNoAlphaNumeric(obj.value) ) {
                alert("${tr.OnlyFollowingCharactersAuthorized_}");
                obj.focus();
                obj.select();
                TqXmlSchema='';
                return TqXmlSchema;
              }
              else {
                var vColName = " " + obj.value + " ";
                // Detection de colonnes de nom identique
                if ( vAllColsName.indexOf(vColName) != -1 )  {
                  alert("${tr.PleaseEnterUniqueColumnNames}");
                  obj.focus();
                  obj.select();
                  TqXmlSchema='';
                  return TqXmlSchema;
                }
                vAllColsName += vColName;
              }
            }
          vValue = obj.value;
          vValueXmlCstables = obj.value;
          }

          // Attribut "type"
          if ( objTqAtt == "type" &&  obj.value == "" )  {
            alert("${tr.PleaseEnterAllFieldTypes}");
            TqXmlSchema='';
            return TqXmlSchema;
          }

          // Attribut "size"


          if ( vValue != "" ) {
            vValue = fTrim(vValue); // Suppression des espaces de debut et de fin
            TqXmlSchema = TqXmlSchema + " " + objTqAtt + '="' + vValue +'"';
          }

          // Pour XmlCstables
          vValueXmlCstables = fTrim(vValueXmlCstables); // Suppression des espaces de debut et de fin
          XmlCstables += "      <" + obj.getAttribute('name') +">" + vValueXmlCstables +"</" + obj.getAttribute('name') +">\n"
      } // for (j...)
      TqXmlSchema = TqXmlSchema + ' />\n';
      XmlCstables += "    </field>\n";
    } // for (i...)

        // ligne of alter table
    var curTBody = document.getElementById('alterfieldsTBody');
    if(curTBody != null && TBNameJustified ==  "false"){
        var tabRows= curTBody.getElementsByTagName('TR');

        var vValue = "";
        vValueXmlCstables = "";
        var vAllColsName = "";

        for (var i = 0; i < tabRows.length; i++) {
          window.status = 'Line ' + (i+1) ;
          var tabCols = tabRows[i].getElementsByTagName('INPUT');

          TqXmlSchema += "    <column ";
          XmlCstables += "    <field>\n";

          for (var j=1; j < tabCols.length; j++) {
            var obj = tabCols[j];
            var objType = obj.getAttribute('type').toUpperCase();
            var objTqAtt = obj.getAttribute('torqueAttribute');

              if ( objType == 'RADIO' || objType == 'CHECKBOX' )  {
                // Boutons radio - cases a cocher
                if (obj.checked) {
                  vValue = 'true';
                  vValueXmlCstables = 'checked';
                }
                else  {
                  vValue = 'false';
                  vValueXmlCstables = 'unchecked';
                }
                // Attribut "required"
                if ( objTqAtt == "required" ) {
                  if (!obj.checked)
                    vValue = 'true';
                  else
                    vValue = 'false';
                }
              } // if (objType ...)
              else {
                // Attribut "name"
                if ( objTqAtt == "name" )  {
                  if (obj.value == "" )  {
                    alert("${tr.PleaseEnterFieldName}");
                    obj.focus();
                    TqXmlSchema='';
                    return TqXmlSchema;
                  }
                  else if ( isNoAlphaNumeric(obj.value) ) {
                    alert("${tr.OnlyFollowingCharactersAuthorized_}");
                    obj.focus();
                    obj.select();
                    TqXmlSchema='';
                    return TqXmlSchema;
                  }
                  else {
                    var vColName = " " + obj.value + " ";
                    // Detection de colonnes de nom identique
                    if ( vAllColsName.indexOf(vColName) != -1 )  {
                      alert("${tr.PleaseEnterUniqueColumnNames}");
                      obj.focus();
                      obj.select();
                      TqXmlSchema='';
                      return TqXmlSchema;
                    }
                    vAllColsName += vColName;
                  }
                }
              vValue = obj.value;
              vValueXmlCstables = obj.value;
              }

              // Attribut "type"
              if ( objTqAtt == "type" &&  obj.value == "" )  {
                alert("${tr.PleaseEnterAllFieldTypes}");
                TqXmlSchema='';
                return TqXmlSchema;
              }

              // Attribut "size"


              if ( vValue != "" ) {
                vValue = fTrim(vValue); // Suppression des espaces de debut et de fin
                TqXmlSchema = TqXmlSchema + " " + objTqAtt + '="' + vValue +'"';
              }

              // Pour XmlCstables
              vValueXmlCstables = fTrim(vValueXmlCstables); // Suppression des espaces de debut et de fin
              XmlCstables += "      <" + obj.getAttribute('name') +">" + vValueXmlCstables +"</" + obj.getAttribute('name') +">\n"
          } // for (j...)
          TqXmlSchema = TqXmlSchema + ' />\n';
          XmlCstables += "    </field>\n";
        } // for (i...)
    }// end if(curTBody != null)

    TqXmlSchema +=  '  </table>\n';
    TqXmlSchema +=  '</database>';
    XmlCstables += "  </table>\n";
    XmlCstables += "</FIELDS>\n";
    XmlCstables += "</record>\n";
    window.status = '';

    typeOfXmlString = typeOfXmlString.toUpperCase();
    if ( typeOfXmlString == "XMLCSTABLES" ) {
      return XmlCstables;
    }
    else {
      return TqXmlSchema;
    }
  } // function


  function isNoAlphaNumeric(str) {
    var result = false;
    if ( str != "")  {
      for (var i=0; i < str.length; i++) {
        CarCode = str.charCodeAt(i);
        // Verification que la cha�ne est composee des caracteres :
        // 0 a 9, A a Z, _ et a a z
        if (    !( CarCode >=48  &&  CarCode <=57 )
             && !( CarCode >=65  &&  CarCode <=90 )
             && !( CarCode == 95 )
             && !( CarCode >=97  &&  CarCode <=122 ) )  {
          i = str.length;
          result = true;
        }
      }
    }
    return result;
  }


  // Mise en majuscule + suppression des espaces de debut et fin
  // du nom de la table et des noms de colonnes
  function fUpperCase() {
    var vElt;
    var vValue = "";

    // Nom de la table
    vElt = document.getElementById('TableName');
    vValue = fTrim(vElt.value.toUpperCase());  // Suppression espaces de debut et de fin
    vElt.value = vValue;

    // Nom des colonnes
    var vCol = document.getElementsByName('name');
    for (var i = 0; i < vCol.length; i++) {
      var vElt = vCol[i];
      var vValue = fTrim(vElt.value.toUpperCase()); // Suppression espaces de debut et de fin
      vElt.value = vValue;
    }
  }


  // Suite a la selection de la base de donnees, cette fonction
  // - initialise les Id du menu des types SQL
  // - renseigne la string vAutorizedSqlTypes qui contient tous les types SQL autorises
  function initIdOfSqlTypeMenu()  {
  vAutorizedSqlTypes = " VARCHAR  INTEGER DATE BIGINT TIMESTAMP LONGVARCHAR FLOAT CHAR NUMERIC ";

  }


  // Suite au chargement d'une description
  // Cette fonction analyse et met a jour le contenu des colonnes : sqlType, sqlSize, sqlCounter, sqlNullable
  function analyseLoadedDesc()  {
    var obj = document.getElementById('fields');
    var nbr = obj.rows.length;

    for (var RowNum = 1; RowNum < nbr; RowNum++) {
      updateSqlType(RowNum);
      updateSqlSize(RowNum,false);
      //updateSqlCounter(RowNum);
    }
    updateSqlNullable();
    // Mise a jour du contenu de la fen�tre de gestion des colonnes
    fInitWinList();
  }


  // Cette fonction analyse le type SQL et vide la colonne si le type n'est pas autorise
  function updateSqlType(rowNum)  {
    var vIdSqlType = "sqlType_" + rowNum;
    var vSqlType = document.getElementById(vIdSqlType).value;
    vSqlType = fTrim(vSqlType); // Suppression des espaces de debut et fin
    var DBdriver = document.getElementById('vDriverDB').value;
    if ( vSqlType  != "" )  {
       if(DBdriver == "oracle.jdbc.driver.OracleDriver"){// oracle
            if(vSqlType =="INTEGER" || vSqlType =="NUMBER" || vSqlType =="BIGINT"){
                document.getElementById(vIdSqlType).value ='INTEGER';
            }else if(vSqlType =="TIMESTAMP" || vSqlType =="DATE"){
                document.getElementById(vIdSqlType).value ='DATE';
            }else if(vSqlType =="LONG"){
                document.getElementById(vIdSqlType).value ='LONGVARCHAR';
            }else if(vSqlType =="FLOAT"){
                document.getElementById(vIdSqlType).value ='FLOAT';
            }else if(vSqlType =="CHAR"){
                document.getElementById(vIdSqlType).value ='CHAR';
            }else if(vSqlType =="VARCHAR2"){
                document.getElementById(vIdSqlType).value ='VARCHAR';
            }else if(vSqlType =="NUMERIC"){
                document.getElementById(vIdSqlType).value ='NUMERIC';
            }else if(vSqlType =="CLOB"){
                document.getElementById(vIdSqlType).value ='CLOB';
            }else if(vSqlType =="BLOB"){
                document.getElementById(vIdSqlType).value ='BLOB';
            }else    if ( vAutorizedSqlTypes.indexOf(" " + vSqlType + " ") == -1 ) {
                // Le type n'existe pas - On le supprime
                showMsg("TypeDoesNotExistInDatabase",vSqlType, "Info"  );
                document.getElementById(vIdSqlType).value ='';
          }
        }else if(DBdriver == "org.postgresql.Driver"){// postgresql
            if(vSqlType =="INTEGER" || vSqlType =="SERIAL" || vSqlType =="INT4"){
                document.getElementById(vIdSqlType).value ='INTEGER';
            }else if(vSqlType =="BIGINT" || vSqlType =="SERIAL8" || vSqlType =="INT8"){
                document.getElementById(vIdSqlType).value ='BIGINT';
            }else if(vSqlType =="DATE" ){
                document.getElementById(vIdSqlType).value ='DATE';
            }else if(vSqlType =="TIMESTAMP"){
                document.getElementById(vIdSqlType).value ='TIMESTAMP';
            }else if(vSqlType =="TEXT"){
                document.getElementById(vIdSqlType).value ='LONGVARCHAR';
            }else if(vSqlType =="FLOAT"){
                document.getElementById(vIdSqlType).value ='FLOAT';
            }else if(vSqlType =="CHAR"){
                document.getElementById(vIdSqlType).value ='CHAR';
            }else if(vSqlType =="VARCHAR"){
                document.getElementById(vIdSqlType).value ='VARCHAR';
            }else if(vSqlType =="NUMERIC"){
                document.getElementById(vIdSqlType).value ='NUMERIC';
            }else if(vSqlType =="BYTEA"){
                document.getElementById(vIdSqlType).value ='CLOB';
            }else    if ( vAutorizedSqlTypes.indexOf(" " + vSqlType + " ") == -1 ) {
                // Le type n'existe pas - On le supprime
                showMsg("TypeDoesNotExistInDatabase",vSqlType, "Info"  );
                document.getElementById(vIdSqlType).value ='';
          }
        }else if(DBdriver == "org.gjt.mm.mysql.Driver"){// MySQL
            if(vSqlType =="INTEGER" || vSqlType =="INT"){
                document.getElementById(vIdSqlType).value ='INTEGER';
            }else if(vSqlType =="BIGINT" ){
                document.getElementById(vIdSqlType).value ='BIGINT';
            }else if(vSqlType =="DATE" ){
                document.getElementById(vIdSqlType).value ='DATE';
            }else if(vSqlType =="DATETIME"){
                document.getElementById(vIdSqlType).value ='TIMESTAMP';
            }else if(vSqlType =="FLOAT" || vSqlType =="DECIMAL"){
                document.getElementById(vIdSqlType).value ='FLOAT';
            }else if(vSqlType =="CHAR"){
                document.getElementById(vIdSqlType).value ='CHAR';
            }else if(vSqlType =="VARCHAR"){
                document.getElementById(vIdSqlType).value ='VARCHAR';
            }else if(vSqlType =="NUMERIC"){
                document.getElementById(vIdSqlType).value ='NUMERIC';
            }else if(vSqlType =="LONGTEXT" || vSqlType =="CLOB"){
                document.getElementById(vIdSqlType).value ='CLOB';
            }else if(vSqlType =="BLOB"){
                document.getElementById(vIdSqlType).value ='BLOB';
            }else    if ( vAutorizedSqlTypes.indexOf(" " + vSqlType + " ") == -1 ) {
                // Le type n'existe pas - On le supprime
                showMsg("TypeDoesNotExistInDatabase",vSqlType, "Info"  );
                document.getElementById(vIdSqlType).value ='';
          }
        }else if(DBdriver == "org.hsqldb.jdbcDriver"){// HSQLDB
            if(vSqlType =="INTEGER" ){
                document.getElementById(vIdSqlType).value ='INTEGER';
            }else if(vSqlType =="BIGINT" ){
                document.getElementById(vIdSqlType).value ='BIGINT';
            }else if(vSqlType =="DATE" ){
                document.getElementById(vIdSqlType).value ='DATE';
            }else if(vSqlType =="DATETIME" || vSqlType =="TIMESTAMP"){
                document.getElementById(vIdSqlType).value ='TIMESTAMP';
            }else if(vSqlType =="FLOAT"){
                document.getElementById(vIdSqlType).value ='FLOAT';
            }else if(vSqlType =="CHAR"){
                document.getElementById(vIdSqlType).value ='CHAR';
            }else if(vSqlType =="VARCHAR"){
                document.getElementById(vIdSqlType).value ='VARCHAR';
            }else if(vSqlType =="NUMERIC"){
                document.getElementById(vIdSqlType).value ='NUMERIC';
            }else if(vSqlType =="LONGVARCHAR"){
                document.getElementById(vIdSqlType).value ='CLOB';
            }else if(vSqlType =="LONGVARBINARY"){
                document.getElementById(vIdSqlType).value ='BLOB';
            }else    if ( vAutorizedSqlTypes.indexOf(" " + vSqlType + " ") == -1 ) {
                // Le type n'existe pas - On le supprime
                showMsg("TypeDoesNotExistInDatabase",vSqlType, "Info"  );
                document.getElementById(vIdSqlType).value ='';
          }
        }else if(DBdriver == "net.sourceforge.jtds.jdbc.Driver"){// SQLServer
            if(vSqlType =="INT" ){
                document.getElementById(vIdSqlType).value ='INTEGER';
            }else if(vSqlType =="BIGINT" ){
                document.getElementById(vIdSqlType).value ='BIGINT';
            }else if(vSqlType =="DATETIME" ){
                document.getElementById(vIdSqlType).value ='DATE';
            }else if(vSqlType =="NTEXT"){
                document.getElementById(vIdSqlType).value ='LONGVARCHAR';
            }else if(vSqlType =="REAL"){
                document.getElementById(vIdSqlType).value ='FLOAT';
            }else if(vSqlType =="NCHAR"){
                document.getElementById(vIdSqlType).value ='CHAR';
            }else if(vSqlType =="NVARCHAR"){
                document.getElementById(vIdSqlType).value ='VARCHAR';
            }else if(vSqlType =="NUMERIC"){
                document.getElementById(vIdSqlType).value ='NUMERIC';
            }else if(vSqlType == "image"){
                document.getElementById(vIdSqlType).value ='CLOB';
            }else    if ( vAutorizedSqlTypes.indexOf(" " + vSqlType + " ") == -1 ) {
                // Le type n'existe pas - On le supprime
                showMsg("TypeDoesNotExistInDatabase",vSqlType, "Info"  );
                document.getElementById(vIdSqlType).value ='';
          }
        }
    }
  }


  // Cette fonction analyse le contenu de SqlSize en fonction du SqlType en :
  //  - vidant + readonly de la cellule sqlSize pour laquelle le type sql n'admet pas de taille : defineSize="NO"
  //  - initialisant les attributs de contr�le de la cellule sqlSize lorsque le SqlType admet une taille : defineSize="NO" / "OPTIONAL"
  //  - vidant la cellule sqlSize pour laquelle le type sql n'est pas defini
  function updateSqlSize(rowNum,defaultSize,id)  {

    var vIdSqlSize ;
    var vIdSqlType ;

      if(id == "alter"){
          vIdSqlSize = id+"sqlSize_" + rowNum;
          vIdSqlType = id+"sqlType_" + rowNum;
      }else{
          vIdSqlSize = "sqlSize_" + rowNum;
          vIdSqlType = "sqlType_" + rowNum;
      }

    var vSqlType = document.getElementById(vIdSqlType).value;
    vSqlType = fTrim(vSqlType); // Suppression des espaces de debut et fin
    if ( vSqlType != "") {
      var vDefineSize = document.getElementById(vSqlType).getAttribute('defineSize');
      // Traitement de sqlSize en fonction de sqlType cad du type de donnees du SGBDR
      document.getElementById(vIdSqlSize).setAttribute('defineSize', vDefineSize);
      if (vDefineSize.toUpperCase() == "NO" ) {
        // document.getElementById(vIdSqlSize).value = '';
        document.getElementById(vIdSqlSize).disabled = true ;
        document.getElementById(vIdSqlSize).style.background = '#D4D0C8';
      }
      else  {
        document.getElementById(vIdSqlSize).disabled = false;
        document.getElementById(vIdSqlSize).style.background = 'transparent';
        document.getElementById(vIdSqlSize).setAttribute('minSize', document.getElementById(vSqlType).getAttribute('minSize'));
        document.getElementById(vIdSqlSize).setAttribute('maxSize', document.getElementById(vSqlType).getAttribute('maxSize'));
        if (defaultSize){
            document.getElementById(vIdSqlSize).value = document.getElementById(vSqlType).getAttribute('defaultSize');
        }
      }
    }
    else  {
      document.getElementById(vIdSqlSize).value = '';
      document.getElementById(vIdSqlSize).disabled = false;
      document.getElementById(vIdSqlSize).style.background = 'transparent';
    }
  }


  // Cette fonction met a jour les proprietes de sqlCounter en fonction de l'attribut autoInc du SqlType en :
  //  - validant l'acces a la cellule sqlCounter lorsque le sqlType admet l'auto incrementation : autoInc="YES"
  //  - devalidant l'acces a la cellule sqlCounter lorsque le type sql n'admet pas l'auto incrementation : autoInc="NO"
  //  - devalidant l'acces a la cellule sqlCounter lorsque le type sql n'est pas defini
  /*function updateSqlCounter(rowNum)  {
    var vIdSqlCounter = "sqlCounter_" + rowNum;
    var vSqlType = document.getElementById("sqlType_" + rowNum).value;
    vSqlType = fTrim(vSqlType); // Suppression des espaces de debut et fin

    if ( vSqlType != "") {
      var vAutoInc = document.getElementById(vSqlType).getAttribute("autoInc");
      if (vAutoInc.toUpperCase() == "NO" ) {
        document.getElementById(vIdSqlCounter).checked = false;
        document.getElementById(vIdSqlCounter).disabled = true;
      }
      else  {
        document.getElementById(vIdSqlCounter).disabled = false;
      }
    }
    else {
      // Pas de sqlType defini
      document.getElementById(vIdSqlCounter).disabled = true;
    }
  }*/


  // Cette fonction met a jour les proprietes de la colonne sqlNullable en fonction de sqlPK en :
  //  - vidant et devalidant l'acces a la cellule sqlNullable lorsque sqlPK ou sqlCounter est checked
  //  - validant l'acces a la cellule sqlNullable lorsque sqlPK ou sqlCounter est unchecked
  function updateSqlNullable(id)  {
    var tableId ;
      if(id == "alter"){
        tableId = id + "fields";
      }else{
        tableId ="fields";
        id = '';
      }
    var obj = document.getElementById(tableId);
    var nbr = obj.rows.length;
    var vIdSqlNullable ="";
    var vIdSqlPK = "";

    for (var RowNum = 1; RowNum < nbr; RowNum++) {
      vIdSqlNullable = id+"sqlNullable_" + RowNum;
      if (    document.getElementById(id+"sqlPK_" + RowNum).checked == true) {
        document.getElementById(vIdSqlNullable).checked = false;
        document.getElementById(vIdSqlNullable).disabled = true;
      }
      else  {
        document.getElementById(vIdSqlNullable).disabled = false;
      }
    }
  }


  // Cette fonction affecte la valeur false a l'attribut checked des cellules de la colonne passee en parametre
  function uncheckColumn(colName,id)  {
    if(id == "alter"){
        var obj = document.getElementById('alterfields');
    }else{
        var obj = document.getElementById('fields');
    }
    var nbr = obj.rows.length;
    for (var RowNum = 1; RowNum < nbr; RowNum++) {
      document.getElementById(colName + RowNum).checked = false;
    }
  }


  function displayErrorMessage(message)  {
     var vMsgDiv = document.getElementById('msg2');
     vMsgDiv.innerHTML = message;
     fOpenWindow('WndDiv2');
  }


  function getTableList()  {
    var url = "CreateTable?methodName=getTableList";
    url += "&DataBase=" + document.getElementById('DataBase').value;
    url += "&Template=CreateTable_TableList";
    url += "&TemplateError=ExceptionMessage";

    var xmlHttp = XmlHttp.create();
    xmlHttp.open('POST', url, true);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');

    xmlHttp.onreadystatechange = function () {
      if (xmlHttp.readyState == 4) {
        if (xmlHttp.responseText.toUpperCase().indexOf("TABLES LIST") != -1) {
          // Obtention de la liste des tables
          var obj = document.getElementById('tdCreateAs');
          obj.innerHTML = xmlHttp.responseText;
        }
        else if ( xmlHttp.responseText.toUpperCase().indexOf("ERROR") != -1 ){
          document.getElementById('csFileOpen').value = '';
          displayErrorMessage(xmlHttp.responseText);
        }
      }
    }
    xmlHttp.send(null);
  }


  function loadSqlTableDesc(DBtable)  {
    var url = "CreateTable?methodName=getSqlTableDesc";
    url += "&DataBase=" + document.getElementById('DataBase').value;
    if(DBtable == null || DBtable.length == 0){
        url += "&DBTable=" + document.getElementById('CreateAs').value;
    }else{
        url += "&DBTable=" + DBtable.toUpperCase();
    }
    url += "&Template=apps/core/templates/wzd/table/CreateTable_LoadDesc.htm";
    url += "&TemplateError=ExceptionMessage";
    var xmlHttp = XmlHttp.create();
    xmlHttp.open('POST', url, true);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');

    xmlHttp.onreadystatechange = function () {
      if (xmlHttp.readyState == 4) {
        if (xmlHttp.responseText.toUpperCase().indexOf("LOAD TABLE DESC") != -1) {
          // Obtention de la description SQL de la table OK
          var obj = document.getElementById('TableDesc');
          obj.innerHTML = xmlHttp.responseText;
          document.getElementById('csFileOpen').value = '';
          document.getElementById('DivSqlSchema').style.display = 'none';
          fRenumAnPaintRows(1,0);
          analyseLoadedDesc();
          eventInit();
          //document.getElementById('TableName').focus();
        }
        else if ( xmlHttp.responseText.toUpperCase().indexOf("ERROR") != -1 ){
          document.getElementById('csFileOpen').value = '';
          displayErrorMessage(xmlHttp.responseText);
        }
      }
      disableCells('fields');
    }
    xmlHttp.send(null);
  }


  function initLoadFileTableDesc()  {
    document.getElementById('work').setAttribute('csFileToLoad', 'TRUE' );
    document.getElementById('TableName').focus();
    loadFileTableDesc();

  }


  function loadFileTableDesc() {
    if ( document.getElementById('work').getAttribute('csFileToLoad').toUpperCase() == 'TRUE'  )  {
      document.getElementById('work').setAttribute('csFileToLoad', 'FALSE');

      var vXmlRpc = getXmlRpcHeader("getContentFile");
      vXmlRpc += getXmlRpcMember("DataBase", document.getElementById('DataBase').value);
      vXmlRpc += getXmlRpcMember("TableDescFilePath", vTorqueRelativePath + vTqTarget + '\/' + document.getElementById('csFileOpen').value);
      vXmlRpc += getXmlRpcFooter();

      var url = "CreateTable?";
      url += "&Template=apps/core/templates/wzd/table/CreateTable_LoadDesc";
      url += "&TemplateError=ExceptionMessage";

      var xmlHttp = XmlHttp.create();
      xmlHttp.open('POST', url, true);
      // Since b52 cannot receive the xml of vXmlRpc in clsParams if the content-type is set
      // xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
      xmlHttp.setRequestHeader('charset', 'UTF-8');
      xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
      xmlHttp.send(vXmlRpc);

      xmlHttp.onreadystatechange = function () {
        if (xmlHttp.readyState == 4) {
          if (xmlHttp.responseText.toUpperCase().indexOf("LOAD TABLE DESC") != -1) {
            // Obtention de la description de la table OK
            var obj = document.getElementById('TableDesc');
            obj.innerHTML = xmlHttp.responseText;
            // Vider zone id="CreateAs"
            document.getElementById('CreateAs').value = '';
            // Masquer zone de script
            document.getElementById('DivSqlSchema').style.display = 'none';
            fRenumAnPaintRows(1,0);
            analyseLoadedDesc();
            eventInit();
            checkTBName(document.getElementById('TableName').value);
            document.getElementById('TableName').focus();
          }
          else if (xmlHttp.responseText.toUpperCase().indexOf("ERROR") != -1 ) {
            document.getElementById('csFileOpen').value = '';
            displayErrorMessage(xmlHttp.responseText);
          }
        }
      }
    }
  }


  function initSaveFileTableDesc()  {
    document.getElementById('work').setAttribute('csFileToSave', 'TRUE' );
    document.getElementById('TableName').focus();
  }


  function saveFileTableDesc()  {
    if ( document.getElementById('work').getAttribute('csFileToSave').toUpperCase() == 'TRUE' )  {
      document.getElementById('work').setAttribute('csFileToSave', 'FALSE' );

      var XMLCstables = getXmlTableDesc("XmlCstables");
      var vXmlRpc = getXmlRpcHeader("createFileWithContent");
      vXmlRpc += getXmlRpcMember("TableDescFilePath", vTorqueRelativePath + vTqTarget + "/" + document.getElementById('csFileSave').value);
      vXmlRpc += getXmlRpcMember("XMLTableDesc",XMLCstables);
      vXmlRpc += getXmlRpcFooter();

      var url = "CreateTable?";
      url += "&TemplateError=ExceptionMessage";

      var xmlHttp = XmlHttp.create();
      xmlHttp.open("POST", url, true);
      xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
      xmlHttp.setRequestHeader('charset', 'UTF-8');
      xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
      xmlHttp.send(vXmlRpc);

      xmlHttp.onreadystatechange = function () {
        if (xmlHttp.readyState == 4) {
          if (xmlHttp.responseText.toUpperCase().indexOf("ERROR") != -1)
            displayErrorMessage(xmlHttp.responseText);
        }
      }
    }
  }


  /*function getSqlSchema()  {
    // Vider la zone
    document.getElementById('SqlSchema').value = '';

    var XMLTableDesc = getXmlTableDesc("TqXmlSchema");
    if ( XMLTableDesc != '') {

      var vXmlRpc = getXmlRpcHeader("getSqlSchema");
      vXmlRpc += getXmlRpcMember("DataBase",document.getElementById('DataBase').value);
      vXmlRpc += getXmlRpcMember("DBTable",document.getElementById('DBTable').value);
      vXmlRpc += getXmlRpcMember("XMLTableDesc",XMLTableDesc);
      vXmlRpc += getXmlRpcFooter();

      var url = "CreateTable?";
      url += "&Template=CreateTable_SqlSchema";
      url += "&TemplateError=ExceptionMessage";

      var xmlHttp = XmlHttp.create();
      xmlHttp.open("POST", url, true);
//    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
      xmlHttp.setRequestHeader('charset', 'UTF-8');
      xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
      xmlHttp.send(vXmlRpc);

      xmlHttp.onreadystatechange = function () {
        if (xmlHttp.readyState == 4) {
          if (xmlHttp.responseText.toUpperCase().indexOf("TQSQLSCHEMA") != -1) {
            // Obtention du SqlSchema OK
            var obj = document.getElementById('DivSqlSchema');
            obj.style.display = '';
            obj.innerHTML = xmlHttp.responseText;
            document.getElementById('SqlSchema').focus();
          }
          else {
            displayErrorMessage(xmlHttp.responseText);
          }
        }
      }
    }
  }*/


  function executeSql()  {
    var vSqlSchema = document.getElementById('SqlSchema').value;

    var vXmlRpc = getXmlRpcHeader("executeSQL");
    vXmlRpc += getXmlRpcMember("DataBase",document.getElementById('DataBase').value);
    vXmlRpc += getXmlRpcMember("DBTable",document.getElementById('TableName').value);
    vXmlRpc += getXmlRpcMember("sqlSchema",vSqlSchema);
    vXmlRpc += getXmlRpcFooter();

    var url = "CreateTable?";
    url += "&Template=CreateTable_SqlSchema";
    url += "&TemplateError=ExceptionMessage";

    var xmlHttp = XmlHttp.create();
    xmlHttp.open("POST", url, true);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send(vXmlRpc);

    xmlHttp.onreadystatechange = function () {
      if (xmlHttp.readyState == 4) {
        var vResponse = xmlHttp.responseText;
        if (vResponse.toUpperCase().indexOf("TQSQLSCHEMA") != -1) {
          if (vResponse.indexOf("TABLE CREATED - NO DECLARATION IN CSTABLES") != -1) {
            // La table vient d'�tre creee et n'est pas declaree
            // On propose sa declaration
            if ( confirm("${tr.WantToDeclareCreatedTable}") ) {
              var formsSendDO = document.forms.sendDeclareObject;
              formsSendDO.DBName.setAttribute('value',document.getElementById('DataBase').value);
              formsSendDO.TableName.setAttribute('value',document.getElementById('TableName').value);
              formsSendDO.submit();
            }
            else  {
              document.forms.sendCreateTable.submit();
            }
          }
          else if (vResponse.indexOf("TABLE CREATED - ONE DECLARATION IN CSTABLES") != -1) {
             var vPosStart = vResponse.indexOf("TABLENAME_START ");
             var vPosEnd = vResponse.indexOf(" TABLENAME_END");
             var tblName = vResponse.substring(vPosStart + 16, vPosEnd);
             if ( confirm("${tr.WantToCheckTableDeclaration}") ) {
              var formsSendVS = document.forms.sendVerifSynchro;
              formsSendVS.DBName.setAttribute('value',document.getElementById('DataBase').value);
              formsSendVS.DBTable.setAttribute('value',document.getElementById('DBTable').value);
              formsSendVS.TableName.setAttribute('value',tblName);
              formsSendVS.submit();
            }
            else  {
              document.forms.sendCreateTable.submit();
            }
          }
          else if (vResponse.indexOf("TABLE CREATED - MULTIPLES DECLARATIONS IN CSTABLES") != -1)  {
            alert("${tr.TableHasMultipleDeclarations}");
            document.forms.sendCreateTable.submit();
          }
          else if (    (vResponse.indexOf("TABLE NOT EXISTS") != -1)
                    || (vResponse.indexOf("TABLE ALREADY EXISTS") != -1) )  {
            //    La table precisee dans la zone "Nom table" n'existe pas
            // ou existait deja avant le lancement du script
            document.forms.sendCreateTable.submit();
          }
        }
        else {
          // Affichage du message d'erreur - La creation de la table a echoue
          // Erreur d'execution du script
          displayErrorMessage(xmlHttp.responseText);
        }
      }
    }
  }


  function getXmlRpcHeader(vName)  {
    var vXml = "";
    vXml = '<?xml version="1.0"?>\n';
    vXml += '<methodCall>\n';
    vXml += '   <methodName>' + vName + '</methodName>\n';
    vXml += '   \<params\>\n';
    vXml += '      \<param\>\n';
    vXml += '         <value>\n';
    vXml += '           <struct>\n';
    return vXml;
  }


  function getXmlRpcMember(vMemberName,vMemberValue)  {
    var vXml = '';
    vXml += '           <member>\n';
    vXml += '           <name>' + vMemberName + '</name>\n';
    vXml += '           <value><string><![CDATA[';
    vXml += vMemberValue ;
    vXml += ']]></string></value>\n';
    vXml += '           </member>\n';
    return vXml;
  }

  function getXmlRpcFooter()  {
    var vXml = '';
    vXml += '           </struct>\n';
    vXml += '         </value>\n';
    vXml += '      \</param\>\n';
    vXml += '   \</params\>\n';
    vXml += '</methodCall>';
    return vXml;
  }


  // Fonctions de gestion de l'affichage des colonnes
  var arrDisplayedCols;
  var arrDeletedCols;
  var vCols = "";

  function getColsDisplayStyle()  {
    var curTable = document.getElementById('fields');
    var tabCols = curTable.getElementsByTagName('TH');

    var vDisplayStyle = "";
    var cnt1 = 0;
    var cnt2 = 0;
    arrDisplayedCols = new Array();
    arrDeletedCols = new Array();

    for (var i = 2; i < tabCols.length; i++)  {
      if (tabCols[i].getAttribute('id')) {
        if (tabCols[i].style.display == "none") {
          arrDeletedCols[cnt2++] = tabCols[i].getAttribute('colLabel') + "|" + tabCols[i].getAttribute('id');
          vCols += tabCols[i].getAttribute('id') + "|none�";
        }
        else {
          arrDisplayedCols[cnt1++] = tabCols[i].getAttribute('colLabel') + "|" + tabCols[i].getAttribute('id');
          vCols += tabCols[i].getAttribute('id') + "|�";
        }
      }
    }
    arrDisplayedCols.sort();
    arrDeletedCols.sort();
  }


  function applyColsStatut()  {
    if (vCols != "") {
      var vArrayCols = vCols.split('�');
      for (i=0; i< vArrayCols.length; i++)  {
        var vOneCol = vArrayCols[i].split('|');
        if ( vOneCol[0] != "" && vOneCol[1] != "" )
          actionOnDisplayCol(vOneCol[0],vOneCol[1]);
      }
    }
  }


  /*function updateMenuDivColsHTMLCode(cellID,arrCols,action)  {
    var strHTML ="";
    for (var i = 0; i < arrCols.length; i++)  {
      var vValues = arrCols[i].split('|');
      strHTML += '<div class="MenuElt" onmouseover="doMouseOverMnuElt(this);" onmouseout="doMouseOutMnuElt(this);" ';
      strHTML += 'onClick="doOnClickMenuDivCols(this,\'' + action ;
      strHTML += '\');" value="' + vValues[1] + '">' + vValues[0] + '</div>';
    }
    document.getElementById(cellID).innerHTML = strHTML;
  }*/


  function fInitWinList() {
    getColsDisplayStyle();
    //updateMenuDivColsHTMLCode("MnuDeletedCols",arrDeletedCols, '');
    //updateMenuDivColsHTMLCode("MnuDisplayedCols",arrDisplayedCols,'none');
  }


  function fAllCols(action) {
    var arrCols = new Array();
    if (action == 'none')
      arrCols = arrDisplayedCols;
    else
      arrCols = arrDeletedCols;


    for (var i = 0; i < arrCols.length; i++)  {
      var vValues = arrCols[i].split('|');
      actionOnDisplayCol(vValues[1],action);
    }
    fInitWinList();
  }


  function actionOnDisplayCol(thId,action) {
    // Action sur le TH
    document.getElementById(thId).style.display = action;
    // Action sur les TD
    var tabRows = document.getElementById('fieldsTBody').getElementsByTagName('TR');
    for (var i = 0; i < tabRows.length; i++)  {
      var cellId = thId + (i+1);
      document.getElementById(cellId).parentNode.style.display = action;
    }
  }


  function  doOnClickMenuDivCols(menuElt,action) {
    var vElemValue = menuElt.getAttribute('value');
    actionOnDisplayCol (vElemValue,action);
    fInitWinList();
  }


  function openWinCols()  {
    winList['WndDiv'].open();
    var vWin = document.getElementById('WndDiv');
    vWin.style.position = 'absolute';
    vWin.style.left = sysMouseX  - parseInt(vWin.style.width);

    var vMsgHeight = 0;
    var vMsg = document.getElementById('msg');
    if ( vMsg.style.display != 'none')
      vMsgHeight = parseInt(vMsg.style.height);
    vWin.style.top = sysMouseY - vMsgHeight - 25;
  }


  function  fOpenWindow(winId) {
    window.scroll(0,0);
    winList[winId].open();
  }


  // Fonctions de gestion de l'affichage des MenuDiv
  function showMenuDiv(obj,MenuDivID) {
    var objParent = obj.parentNode;
    var objInput = objParent.getElementsByTagName('INPUT')[0];

    if (MenuDivID.toUpperCase() == "DRIVER" )
      MenuDivID = vDriver;

    vMenuDiv = document.getElementById(MenuDivID);
    vMenuDiv.style.position = 'absolute';

    vMenuDiv.style.left  = findPosX (obj) + "px";
    vMenuDiv.style.top   = findPosY (obj) + "px";

    vMenuDiv.style.display = '';

    //Gestion affichage des MenuDiv
    if ( vLastMenuDivID == MenuDivID ) vLastMenuDivID = ''; //Cas de 1 autre clic sur le meme MenuDivID
    if ( vLastMenuDivID != '' ) MenuDivID = "|" + MenuDivID ;
    vLastMenuDivID = vLastMenuDivID + MenuDivID;
    vClickOnMenuDiv = true;
  }


  function findPosX(obj)  {
    var curleft = 0;
    if (obj.offsetParent)  {
      while (obj.offsetParent)  {
        curleft += obj.offsetLeft;
        obj = obj.offsetParent;
      }
    }
    else if (obj.x)
      curleft += obj.x;
    return curleft;
  }


  function findPosY(obj)  {
    var curtop = 0;
    if (obj.offsetParent)  {
      while (obj.offsetParent)  {
        curtop += obj.offsetTop;
        obj = obj.offsetParent;
      }
    }
    else if (obj.y)
      curtop += obj.y;
    return curtop;
  }


  function doMouseOverMnuElt(menuElt) {
    if (menuElt.className == 'MenuElt') {
      var vBL = menuElt.style.borderRightWidth;
      menuElt.style.border = '1px solid blue';
    }
  }


  function doMouseOutMnuElt(menuElt){
    if (menuElt.className == 'MenuElt') {
      var vBL = menuElt.style.borderRightWidth;
      menuElt.style.border = '1px solid window';
    }
  }

  // Menu - Selection source de donnees
  function  doOnClickMnuEltDataSce(menuElt) {
    updateValue(menuElt,'');
    // Mise a jour variable globale vDriver
    vDriver = menuElt.getAttribute('driver');
    document.getElementById('vDriverDB').value = vDriver;
    document.getElementById('csFileOpen').value = '';
    document.getElementById('TableDescFilePath').style.display='';
    document.getElementById('TableDesc').style.display = '';
    document.getElementById('nextButton').style.display = 'none';

    // Si on change de base mais qu'elle est de meme type que la precedente
    // on ne vide pas la description de la table
    // But : Copie d'une table d'une base de donnees A vers une base de donnees B de m�me type
    // Exemple base de test / base de prod
    if ( vTqTarget != document.getElementById(vDriver).getAttribute("TqTarget") ) {
      setEmptyTableDesc(false);
      vTqTarget = document.getElementById(vDriver).getAttribute("TqTarget");
    }
    getTableList();
    initIdOfSqlTypeMenu();
    updateCellsId();
  }


  function  updateValue(menuElt,DataId) {
    var vElemValue = menuElt.getAttribute('value');
    // Masquage du menu
    var menuDiv = menuElt.parentNode;
    menuDiv.style.display='none';
    vLastMenuDivID = "";
    // Mise a jour de la valeur
    var InputId = "";
    if (DataId ==''){
      vInputId = menuDiv.parentNode.getElementsByTagName('INPUT')[0].getAttribute('id');
     }else if(DataId == 'alter'){
        vInputId = DataId + "sqlType_" + vRowIndex;
     } else {
        vInputId = "sqlType_" + vRowIndex;
     }
    document.getElementById(vInputId).value = vElemValue;
    if(vInputId == "CreateAs"){
        document.getElementById("TableName").value = vElemValue;
        document.getElementById("TableName").focus();
    }
    // Supression de la bordure du menuElt selectionne
    doMouseOutMnuElt(menuElt);
  }


  // Menu - Liste des tables de la zone "Creer comme"
  function  doOnClickMnuEltCreateAs(menuElt) {
    updateValue(menuElt,'');
    loadSqlTableDesc('');
  }

  // Menus - Types SQL
  function  doOnClickMnuEltSqlType(menuElt, id) {
    updateValue(menuElt,id);
    // Traitement de sqlSize en fonction de sqlType cad du type de donnees du SGBDR
    updateSqlSize(vRowIndex,true,id);
    // Traitement de sqlCounter en fonction de sqlType cad du type de donnees du SGBDR
    //updateSqlCounter(vRowIndex);
  }


  function updateCellsId(id)  {
    var tableId;
    if(id == "alter"){
        tableId = id + 'fields';
    }else{
        tableId = 'fields';
    }
    var tab = document.getElementById(tableId);
    var nbr = tab.rows.length;
    for (var i = 1; i < nbr; i++) {
      var obj = tab.rows[i];
      modifyRowIds(obj, i);
    }
  }

  function modifyOneId(elt, rowIndex) {
    var elementId = elt.getAttribute("id");
    var idx = elementId.indexOf("_");
    if (idx > -1) {
      var elementName = elementId.substring(0, idx);
      //alert("elementName_rowIndex "+ elementName + "_" + rowIndex);
      elt.setAttribute("id" ,elementName + "_" + rowIndex);
    }
  }

  function modifyRowIds(obj, idx) {
    var inputIdsToModify = obj.getElementsByTagName("INPUT");
    for (var j=0; j<inputIdsToModify.length; j++)
      modifyOneId(inputIdsToModify[j], idx);
  }


  function doOnkeyupOnDocument(event)  {
    // Touches Echap (27) et Tab ou Alt+Tab (9) permettent de masquer l'eventuel MenuDiv affiche
    var obj = this;
    if (event == undefined) event = window.event;
    if (event.keyCode == 27 || event.keyCode == 9) {
      if ( vLastMenuDivID != '')
        document.getElementById(vLastMenuDivID).style.display = 'none';
      }
    }

  function doOnclickOnDocument()  {
    // Clic sur le document mais pas sur un MenuDiv
    // Effacement de l'eventuel MenuDiv affiche
    if ( !vClickOnMenuDiv )  {
      if ( vLastMenuDivID != '') {
        document.getElementById(vLastMenuDivID).style.display = 'none';
        vLastMenuDivID = "";
      }
    }
    // Clic sur un MenuDiv
    else {
      var vPos =  vLastMenuDivID.indexOf('|');
      var vId = "";
      // Un MenuDiv autre que celui demande est affiche, il faut le masquer
      if( vPos >= 0 ) {
        vId = vLastMenuDivID.substring(0,vPos);
        document.getElementById(vId).style.display = 'none';
        vLastMenuDivID = vLastMenuDivID.substring(vPos+1);
      }
    }
    vClickOnMenuDiv = false;
  }


  function doOnClickOnMenuDiv() {
   vClickOnMenuDiv = true;
  }

  // Gestion des evenements
  function eventInit() {
    if (n)
      document.captureEvents(Event.MOUSEMOVE | Event.KEYUP );
    document.onkeyup = doOnkeyupOnDocument;
    document.onclick = doOnclickOnDocument;
    //document.getElementById('fields').onkeyup = doKeyUp2;
    document.onmousedown = getMousePosition;
  }


  function getMousePosition(e) {
    var x, y;
    if ( !document.all ) {
      x = e.pageX;
      y = e.pageY;
    }
    if ( document.all )  {
      x = event.clientX + document.body.scrollLeft;
      y = event.clientY + document.body.scrollTop;
    }
    sysMouseX = x;
    sysMouseY = y;
  }

  // Selection du fichier de desription
  var vWndProps = "toolbar=no, location=no, directories=no, status=no, menubar=no, resizable=yes, scrollbars=yes, width=700, height=500, left=100, top= 100";
  var vTorqueRelativePath = "conf/torque/tablesdesc/base/";

  function fSelectFile() {
    vPath = vTorqueRelativePath + vTqTarget;
    try {

      window.open('ShowPage?Template=FileSel&UseFM=yes&path=' + vPath + '&View=list&AccessMode=open&NextAction=window.opener.initLoadFileTableDesc();', '_blank', vWndProps);
    }
    catch (e) {
      alert(e.description);
    }
  }


  function fSaveFile() {
    var  XMLCstables = getXmlTableDesc("XmlCstables");
    if ( XMLCstables != '') {
      vPath = vTorqueRelativePath + vTqTarget;
      try {
        window.open('ShowPage?Template=FileSel&UseFM=yes&path=' + vPath + '&View=list&AccessMode=save&NextAction=window.opener.initSaveFileTableDesc();', '_blank', vWndProps);
      }
      catch (e) {
        alert(e.description);
      }
    }
  }

  function getFieldsXML( TbodyID ) {
    var FieldsXml = '<?xml version="1.0" encoding="UTF-8"?>\n';
    
    FieldsXml += "<fields>\n";
    var trow = document.getElementById( TbodyID ).getElementsByTagName( 'TR' );
    var input;
    var trnumber;
    var form = document.forms.send;
    for (var i = 0; i < trow.length; i++) {
        FieldsXml += "<field>\n";
        input = trow[i].getElementsByTagName( 'INPUT' );
        
        if (isNoAlphaNumeric( input[1].value )) {
            alert( "${tr.OnlyFollowingCharactersAuthorized_}" );
            input[1].focus();
            return "false";
        }
        if (input[1].value.length > 200) {
            alert( "${tr.FieldNameIsTooLong}" );
            input[1].focus();
            return "false";
        }
        FieldsXml += "<fieldName><![CDATA[" + input[1].value + "]]></fieldName>\n";
        if (input[1].value.length == 0) {
            trnumber = i + 1;
            alert( "${tr.FieldWrongAtRow} :" + trnumber );
            return "false";
        }
        
        if (input[2].value.length == 0) {
            trnumber = i + 1;
            alert( "${tr.DataTypeWrongAtRow} :" + trnumber );
            return "false";
        }
        FieldsXml += "<fieldType>" + input[2].value + "</fieldType>\n";
        
        if (input[3].value.length == 0 || input[3].value == null || input[3].value == "null") {
            FieldsXml += "<fieldSize>11</fieldSize>\n";
        }
        else {
            FieldsXml += "<fieldSize>" + input[3].value + "</fieldSize>\n";
        }
        
        FieldsXml += "<PK>" + input[4].checked + "</PK>\n";

        FieldsXml += "<nullable>" + input[5].checked + "</nullable>\n";
        
        FieldsXml += "</field>\n";
    }
    
    FieldsXml += "</fields>\n";
    return FieldsXml;
}

function createTB() {
var tablename = document.getElementById('TableName').value;
    if(TBNameJustified=="true" && !isNoAlphaNumeric(tablename)  ){
        if(tablename.length > 200){
          alert("${tr.TableNameIsTooLong}");
          document.getElementById('TableName').focus();
          return;
        }
          var form = document.forms.send;
          form.DBName.value = document.getElementById('DataBase').value;
          form.DBTable.value = document.getElementById('TableName').value.toUpperCase();
          form.Fields.value = getFieldsXML('fieldsTBody');
          if(form.Fields.value != "false"){
            form.submit();
          }
      }else{
          alert("${tr.Wrongtbname}");
          document.getElementById('TableName').focus();
      }
}

function alterTB(){
    if(TBNameJustified=="false" && !isNoAlphaNumeric(document.getElementById('TableName').value)){
          var form = document.forms.send;
          form.DBName.value = document.getElementById('DataBase').value;
          form.DBTable.value = document.getElementById('TableName').value.toUpperCase();
          form.Fields.value = getFieldsXML('alterfieldsTBody');
          if(form.Fields.value != "false"){
              form.doAction.value = "AlterTable";
              form.submit();
          }
      }else{
          document.getElementById('TableName').focus();
          alert("${tr.ThisTableCanNotBeAltered}");
      }
}

function isNumberKey(evt)
      {
         var charCode = (evt.which) ? evt.which : event.keyCode
         if (charCode > 31 && (charCode < 48 || charCode > 57))
            return false;

         return true;
      }

function specialchar(e)
    {
                var nbr = (window.event)?event.keyCode:e.which;
                if(nbr == 32 || nbr == 39)
                                return false;
                return true;
    }

    //check if no table in the database has the same name
    var TBNameJustified = "false";
function checkTBName(){
    var DBName = document.getElementById('DataBase').value;
    var TBName = document.getElementById("TableName").value;
    if(DBName.length > 0 && TBName.length > 0){
        var url = "ESAUtilities?Action=CheckTBName";
            url += "&DBName=" + DBName;
            url += "&TBName="+TBName;
            url += "&ESAService=SQLTables";
            var xmlHttp = XmlHttp.create();
            xmlHttp.open('POST', url, true);
            xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
            xmlHttp.setRequestHeader('charset', 'UTF-8');
            xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
            xmlHttp.onreadystatechange = function () {
             if (xmlHttp.readyState == 4) {
                      if ( xmlHttp.responseText.toUpperCase().indexOf("JUSTIFIED") != -1 ){
                         TBNameJustified = "true";
                         var obj = document.getElementById('TBName');
                         obj.innerHTML = '<img src="icons/icon16/valid.gif" title="'+"${tr.CorrectTbName}"+'"/>';
                         document.getElementById('altertablediv').style.display = "none";
                         document.getElementById('DivFieldTable').style.display = "none";
                         document.getElementById("TableDesc").style.display = "block";
                          insertOneEmptyRow('ATEND','alter');
                          var obj = document.getElementById('alterfields');
                          while ( obj != null && obj.rows.length > 2) {
                            obj.deleteRow(1);
                          }

                          document.getElementById("altertablediv").style.display = "none";
                              enableCells('fields');
                          var obj = document.getElementById('fields');
                          updateCellsId('alter');
                          fRenumAnPaintRows(0,1,'alter');

                        } else if ( xmlHttp.responseText.toUpperCase().indexOf("WARNING") != -1 ){
                         TBNameJustified = "false";
                         var obj = document.getElementById('TBName');
                         obj.innerHTML = '<img src="icons/icon16/alert.gif" title="'+"${tr.TableExists}"+'"/>';
                        if(document.getElementById('csFileOpen').value.length == 0){
                            document.getElementById('altertablediv').style.display = "block";
                            document.getElementById('DivFieldTable').style.display = "block";
                            loadSqlTableDesc(TBName);
                         }else{
                            document.getElementById('altertablediv').style.display = "none";
                            document.getElementById('DivFieldTable').style.display = "none";
                         }
                         //setTimeout("disableCells('fields')", 100);
                         //disableCells('fields');
                        }
                  }
              }
            xmlHttp.send(null);
        }
}

function goToDeclaration(){
    var TBName = document.getElementById("TableName").value.toUpperCase();
    if(TBName.length > 0){
    var url = "ESAUtilities?Action=CheckTBName";
        url += "&DBName=" + document.getElementById('DataBase').value;
        url += "&TBName="+TBName;
        url += "&ESAService=SQLTables";
        var xmlHttp = XmlHttp.create();
        xmlHttp.open('POST', url, true);
        xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xmlHttp.setRequestHeader('charset', 'UTF-8');
        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
         xmlHttp.onreadystatechange = function () {
          if (xmlHttp.readyState == 4) {
          if ( xmlHttp.responseText.toUpperCase().indexOf("JUSTIFIED") != -1 ){
                alert("${tr.TableDoesnotExistesInDB}");
         } else if ( xmlHttp.responseText.toUpperCase().indexOf("WARNING") != -1 ){
                var vURL = "ShowPage?DBName="+document.getElementById('DataBase').value+"&DBTable="+TBName+"&TableName="+TBName+"&ServletName=UpdateSqlTableDesc&Target=main&Template=apps/core/templates/wzd/declaration/frmfields.htm";
               window.open(vURL, "_self");
            }
          }
          }
        xmlHttp.send(null);
    }else{
        alert("${tr.TableDoesnotExistesInDB}");
    }

}

 function changeStyle(vStyle,vLabel){
        var leftId = "leftCorner_"+vLabel;
        var rightId = "rightCorner_"+vLabel;
        var centerId = "centerBg_"+vLabel;
        var centerId1 = "centerBg1_"+vLabel;

        var leftButton = document.getElementById(leftId);
        var rightButton = document.getElementById(rightId);
        var centerButton = document.getElementById(centerId);
        var centerButton1 = document.getElementById(centerId1);

      if(vStyle == 'over'){

           if(leftButton != null){
                leftButton.setAttribute("src","images/search/bt_left2_ON.gif");
           }

           if(rightButton != null){
                rightButton.setAttribute("src","images/search/bt_right2_ON.gif");
           }

           if(centerButton != null){
                centerButton.style.backgroundImage = "url('images/search/bt_center2_ON.gif')";
           }

           if(centerButton1 != null){
                centerButton1.style.backgroundImage = "url('images/search/bt_center2_ON.gif')";
            }

      } else if (vStyle == 'out'){

            if(leftButton != null){
                leftButton.setAttribute("src","images/search/bt_left2.gif");
             }

             if(rightButton != null){
                rightButton.setAttribute("src","images/search/bt_right2.gif");
             }

             if(centerButton != null){
                centerButton.style.backgroundImage = "url('images/search/bt_center2.gif')";
             }

             if(centerButton1 != null){
                centerButton1.style.backgroundImage = "url('images/search/bt_center2.gif')";
             }

      }
    }

    function hideButtom(divId){
        document.getElementById(divId).style.display = "none";
    }

    function showButtom(divId){
        document.getElementById(divId).style.display = "block";
    }

    function disableCells(tableId)  {
        var tab = document.getElementById(tableId);
        var nbr = tab.rows.length;
        var obj;
        for (var i = 0; i < nbr; i++) {
            obj = tab.rows[i];
            // disable action
            imgTodisable = obj.getElementsByTagName("IMG");
            for (var j=0; j < imgTodisable.length; j++){
                imgTodisable[j].onclick = function(){alert("${tr.ActionDisabled}");};
            }
            // disable inputs
            inputsTodisable = obj.getElementsByTagName("INPUT");
            for (var p=0; p < inputsTodisable.length; p++){
                inputsTodisable[p].disabled = true;
            }
        }
        hideButtom('DivButton');
    }

    function enableCells(tableId)  {
        var tab = document.getElementById(tableId);
        var nbr = tab.rows.length;
        var obj;
        var inputTodisable
        for (var i = 0; i < nbr; i++) {
            obj = tab.rows[i];
            //enable actions
            imgTodisable = obj.getElementsByTagName("IMG");
            if(i == 0){
                imgTodisable[0].onclick = function(){insertOneEmptyRow(0);};
                imgTodisable[1].onclick = function(){setEmptyTableDesc(true);};
                imgTodisable[2].onclick = function(){uncheckColumn('sqlPK_');updateSqlNullable();};
            }else{
                imgTodisable[0].onclick = function(){insertOneEmptyRow('ROWINDEX');};
                imgTodisable[1].onclick = function(){removeOneRow();};
                imgTodisable[2].onclick = function(arg) {return function() { showMenuDiv(arg,'DataType'); };}(imgTodisable[2]);
            }
            // enable inputs
            inputsTodisable = obj.getElementsByTagName("INPUT");
            for (var j=0; j < inputsTodisable.length; j++){
                inputsTodisable[j].disabled = false;
            }
        }
        showButtom('DivButton');
    }

