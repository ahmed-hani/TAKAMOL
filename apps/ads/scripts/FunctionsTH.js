
function fUpdateTH(vDoc){ // As String
/*  alert(window.parent.frames.length);
  for (i=0 ; i < window.parent.frames.length; i++ ){
      alert( window.parent.frames[i].document.all(0).innerHTML);
      alert( 'N° : ' + i);
      alert( window.parent.frames[i].name);
	}
	*/
//  alert(window.parent.frames[3].document.all.length);
//  alert(window.parent.frames[3].document.all.frmValeurs.Valeurs.value);

  return( window.parent.frames[3].document.all.frmValeurs.Valeurs.value );
}
//<form id="frmValeurs"><input type="Hidden" value="${Items}" id="Valeurs"></form>



//Fonction d'affichage de la notice.
function sFindNoticeTH(vHtmlDocument){

  alert(vHtmlDocument);
  alert(vHtmlDocument.innerHTML);
  alert(vHtmlDocument.all.length);
//	for (n=1; n<=vHtmlDocument.all.length; n++){
/*	for (n=1; n<=20; n++){
	  alert(vHtmlDocument.all(n).name);
	  alert(vHtmlDocument.all(n).value);
	}
*/

  vTmp = vHtmlDocument.all("FieldSelection").value;
  vTmp2 = vHtmlDocument.all("FieldVisu").value;
  vTableName = vHtmlDocument.all("TableName").value;
  vFieldName = vHtmlDocument.all("FieldName").value;

  vFieldSelection = vTmp;
  vFieldVisu = vTmp2;

  if (vHtmlDocument.all("FieldKeyName").Value != "" && vFieldSelection != "" ){
    vFieldKeyName = vHtmlDocument.all("FieldKeyName").value;
    vFieldSelection = vTmp;
    for (i=1; i<=20; i++) {
//    For I = 1 To 20
      if (vDoc.all("L" + i.toString() ).value = vFieldSelection ){ break;}
      if (vDoc.all("L" + i.toString() ).value = "" ) {
        vDoc.all("L" + i.toString() ).value = vFieldSelection;
        vDoc.all("T" + i.toString() ).innerHTML = vFieldSelection;
        vDoc.all("T" + i.toString() + "-1").innerHTML = "<font face='Wingdings 2'>%</font>";
        break;
      }
    }
  }

  if (vHtmlDocument.all("FieldKeyName").value != "" && vFieldVisu != "" ){
    vFieldKeyName = vHtmlDocument.all("FieldKeyName").Value;
    vFieldVisu = vTmp2;

		//construction &agrave; partir du mod&egrave;le "treeTH.htm"
//    sFindNotice vTableName, vFieldKeyName, vFieldName, vFieldVisu;
		vUrlNotice = "/GetRecords?Template=apps/ads/templates/treeTH?tableName=" + vTableName;
		vUrlNotice = vUrlNotice + "&fieldKeyName=" + vFieldKeyName;
		vUrlNotice = vUrlNotice + "&fieldName=" + vFieldName;
		vUrlNotice = vUrlNotice + "&fieldVisu=" + vFieldVisu;

		alert("URL: " + vUrlNotice);
		window.parent.frames[4].navigate(vUrlNotice);

  }
}


function fViewNotice (){
  alert("NS2");
//  vFieldID = document.all("FieldID").value;
  alert(document.Visu.FieldVisu.value); //.item("FieldVisu").value);
  vFieldValue = document.all("FieldVisu").value; //document.Visu.FieldVisu.value;
  vTableName = document.all("TableName").value;
  vFieldName = document.all("FieldName").value;
  vFieldKeyName = document.all("FieldKeyName").value;

	alert(vFieldID);
	alert(vFieldValue);
	alert(vTableName);
	alert(vFieldName);
	alert(vFieldKeyName);

	vUrlNotice = "/GetRecords?Template=apps/ads/templates/treeTH&tableName=" + vTableName;
	vUrlNotice = vUrlNotice + "&fieldKeyName=" + vFieldKeyName;
	vUrlNotice = vUrlNotice + "&fieldName=" + vFieldName;
	vUrlNotice = vUrlNotice + "&fieldValue=" + vFieldValue;

	alert("URL: " + vUrlNotice);
	window.parent.frames[4].navigate(vUrlNotice);


}

function fSelectNotice (){
  vFieldID = document.all("FieldID").value;
  vFieldValue = document.all("FieldValue").value;
  vTableName = document.all("TableName").value;
  vFieldName = document.all("FieldName").value;
  vFieldKeyName = document.all("FieldKeyName").value;

}


function SelectValues (vValues) {
//	alert(vValues);

}
