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
  var vDoc = window.parent['ep_main'].document;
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
  var vDoc= window.parent['ep_main'].document;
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

function fCompare() {
  var key = getSelKey();
  // var url = 'Exec?DataFlow=esphotos/doubleCompare.dfl&Template=esphotos/import/DoubleCompare&ImageId=' + key;
  var url = 'DoubleCompare.est?ImageId=' + key;
  window.open(url, '_blank');
}

function fRename(event){
  elt = getTargetElement(event);
  if (elt.disabled) return;
  var win = window.parent['ep_main'];
  var key = getSelKey();
  var url = '../../flows/renameDouble.dfl?ImageId=' + key + '&redirect=' + win.location.pathname 
      + '?MaxRows=' + win.vMaxRows + ';OrderBy=' + win.vOrderBy + ';Page=' + win.vPage;
  window.open(url, 'ep_main');
}

function fDelete() { 
  if (!confirm(vConfirmDoubleImageDelete)) return;
  var win = window.parent['ep_main'];
  var key = getSelKey();
  var url = '../../flows/delete.dfl?ImageId=' + key + '&redirect=' + win.location.pathname 
      + '?MaxRows=' + win.vMaxRows + ';Page=' + win.vPage + ';Where=' + win.vWhere;
  window.open(url, 'ep_main');
}

function changeBtnState(event) {
  var elt = getTargetElement(event);
  if (elt.getAttribute('name') != 'image') elt = getAncestor(elt, 'DIV');
  var tlb = window.parent['ep_header'].document;
  var btn = tlb.getElementById('btnRename');
  if (elt.getAttribute('csDbl') == '1') {
    btn.disabled = false;
  } else {
    btn.disabled = true;
  }
}

function doExchange() {
  var tpElt = document.getElementById('TN-PV');
  var eps = document.getElementById('ep-data').getElementsByTagName('INPUT');
  var epKeys = '';
  for (var i = 0; i < eps.length; i++) {
    if (!eps[i].checked) continue;
    var str = eps[i].getAttribute('csKey');
    if (epKeys != '') epKeys += ',';
    epKeys += str;
  }
  
  var appImgKey = document.getElementById('AppImgKey').getAttribute('csKey');
  var epImgKey = document.getElementById('EPImgKey').getAttribute('csKey');
  
  url = '../../flows/exchangeImages.dfl?ImpKeys=' + epKeys
      + '&AppImgKey=' + appImgKey + '&ImpImgKey=' + epImgKey;
  if (tpElt.checked) url += '&ChangePVTN=yes';
  url += '&redirect=' + window.location.pathname;
  window.open(url, '_self');
}

function doReplace() {
  var win = window.parent['ep_main'];
  var key = getSelKey();
  var url = '../../flows/replaceAll.dfl?ImageId=' + key + '&redirect=' + win.location.pathname 
      + '?MaxRows=' + win.vMaxRows + ';Page=' + win.vPage + ';Where=' + win.vWhere;
  window.open(url, 'ep_main');
}
