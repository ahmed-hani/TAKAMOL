function sendXmlHttpGen( vUrl) {
	var xmlHttp = XmlHttp.create();
  	var bAsync = false;
  	xmlHttp.open('POST', vUrl, bAsync);
  	xmlHttp.send(null);
  	return xmlHttp.responseText;

}

var vKey;

function fImgCount()
{
  var vDoc = window.parent['main'].document;
  var vNbr = 0;
  for (var i = 0; i < vDoc.images.length; i++) {
	  var vElt = vDoc.images[i];
    if (vElt.className == 'imgSel') {
      vNbr++;
			vKey=vElt.csKey;
    }
  }
	return vNbr;
}


function fUneSeule()
{
  var vDoc= window.parent['main'].document;
  var vImgCount = fImgCount();
  if ( vImgCount < 1 )
	{
	 alert(vNoSelectedPhoto);
	 return false;
	}
	else if ( vImgCount > 1 )
	{
	 alert(vSelectOnlyOnePhoto);
	 return false;
	}
	else
	{
	 return true;
	}
}

function fCompare()
{
 	 if (fUneSeule())
	 {

	 var vDoc= window.parent['main'].document;
	 var vDBL_DBName='';
	 var vDBL_TableName='';
	 var vDBL_dKey='';
	 var vDBL_FileName='';
	 var vDBL_Redac='';

	 for (var i = 0; i < vDoc.all.length; i++)
	 {
	  var vElt = vDoc.all[i];
    if (vElt.tagName == 'IMG' && vElt.className == 'imgSel')
		{
		   vDBL_DBName=vElt.csDBL_DBName;
	     vDBL_TableName=vElt.csDBL_TableName;
	     vDBL_dKey=vElt.csDBL_dKey;
	     vDBL_FileName=vElt.csDBL_FileName;
	     vDBL_Redac=vElt.csDBL_Redac;
    }
	 }
	  window.open('./GetRecords?Template=wisard/CompareDoublons&DBName='+vDBL_DBName+'&TableName='+vDBL_TableName+'&Code='+vKey+'&CodeDbl='+vDBL_dKey+'&File='+vDBL_FileName+'&Redac='+vDBL_Redac,'_blank','height=' + (screen.height-80) + ', width=' + (screen.width - 12) + ',resizable=yes,status=no,toolbar=no,menubar=no,location=no,scrollbars=yes,top=0,left=0');
	 }
}

function fDelete() { 
  if (!confirm(vConfirmDoubleImageDelete)) return;
  var win = window.parent['main'];
  var key = getSelKey();
  var url = 'Exec?DataFlow=esphotos/delete.dfl&Template=' + win.vTemplate 
      + '&MaxRows=' + win.vMaxRows + '&Page=' + win.vPage + '&ImageId=' + key;
  window.open(url, 'main');
}
