var vShiftKey = false;
function getTargetElement(event) {
  if (vIE) {
    vShiftKey = window.event.shiftKey;
    return window.event.srcElement;
  } else {
    vShiftKey = event.shiftKey;
    return event.target;
  }
}

function getFlowsPath(path, nbr) {
  var npath = path;
  var col = path.split('/');
  if (col.length > nbr) {
    var end = col.length - nbr - 1;
    npath = '';
    for (var i = 1; i < end; i++) {
      npath += '/' + col[i];
    }
    npath += '/flows/';
  }
  return npath;
}

function initSortCol() {
  var vField = vOrderBy;
  var p = vOrderBy.indexOf(' desc');
  var vOrd = 'asc';
  if (p != -1) {
    vField = vOrderBy.substr(0,p).replace(/ /g, '');
    vOrd = 'desc';
  }
  var vTH = document.getElementById('hdr-' + vField);
  if (vTH != null) {
    if (vOrd == 'asc') {
      vTH.style.backgroundImage = 'url(../../images/flechehautfonce_rep.gif)';
    } else {
      vTH.style.backgroundImage = 'url(../../images/flechebasfonce_rep.gif)';
    }
    vTH.style.backgroundRepeat = 'no-repeat';
    vTH.style.backgroundPosition = 'center right';
    vTH.setAttribute('csOrd', vOrd);
  }
}

function doSort(event) {
  var vElt = getTargetElement(event);
  var vField = vElt.id.substr(4);
  var vOrd = vElt.getAttribute('csOrd');
  var vUrl = vTemplate + '?MaxRows=' + vMaxRows + '&Page=' + vPage + '&OrderBy=' + vField;
  if (vOrd != null && vOrd == 'asc') {
    vUrl += ' desc';
  }
  window.open(vUrl, '_self');
}

function filterByImageName() {
  var imgName = prompt(lbImageName, '');
  if (imgName == null) return;
  var vUrl = vTemplate + "?MaxRows=" + vMaxRows + "&OrderBy=" + vOrderBy 
           + "&ImageName=" + " and IM_FILENAME Like '" + imgName + escape("%") + "'";
  window.open(vUrl, '_self'); 
}

function setMaxRows() {
  var vInput = document.forms.work.MaxRows;
  if(valid_nbphoto(vInput))   {
    var vUrl = vTemplate + '?MaxRows=' + vInput.value + '&OrderBy=' + vOrderBy;
	  window.open(vUrl, '_self');
  } else {
    vInput.focus();
  }
}

function doPaginate(vAction) {
  var win = window.parent['ep_main'];
  var vMainDoc = win.document;
  var strTmpl = win.vTemplate;
  var strFirst = win.vFirstRec;
  var strLast = win.vLastRec;
  var vUrl = win.vTemplate + '?PageAction=' + vAction
           + "&FirstRec=" + strFirst + "&LastRec=" + strLast + '&OrderBy=' + win.vOrderBy + '&MaxRows=' + win.vMaxRows;
  window.open(vUrl, 'ep_main');
}

function doSelectImage(event) {
  var startOfSelection = false;
  
  if (!vMultiSelect) clearSelections(document);
  var vElt = getTargetElement(event);
  if (vElt.getAttribute('name') != 'image') vElt = getAncestor(vElt, 'DIV');
  if (vElt.getAttribute('csSelected') == 'true' && !vShiftKey) {
    vElt.style.border = '2px solid silver';
    vElt.removeAttribute('csSelected');
    vSel = null;
  } else {
    vElt.style.border = '2px solid red';
    vElt.setAttribute('csSelected', 'true');
    if (vShiftKey && vMultiSelect && vSel != null) {
      var coll = document.getElementsByTagName('DIV');
      for (var i = 0; i < coll.length; i++) {
        var divElt = coll[i];
        if (divElt.getAttribute('name') != 'image') continue;
        if ((divElt == vSel || divElt == vElt)) {
          if (startOfSelection) {
            startOfSelection = false;
          } else {
            startOfSelection = true;
          }
        }
        if (startOfSelection) {
          divElt.style.border = '2px solid red';
          divElt.setAttribute('csSelected', 'true');
        }
      }
    }
    vSel = vElt;
  }
}

function clearSelections(doc) {
  var vImages = doc.getElementsByTagName('DIV');
  for (var i = 0; i < vImages.length; i++) {
    var vElt = vImages[i];
    if (vElt.getAttribute('name') == 'image') {
      vElt.style.border = '2px solid silver';
      vElt.removeAttribute('csSelected');
    }
  }
  vSel = null;
}

function doSelectAll() {
  var doc = window.parent['ep_main'].document;
  var elts = doc.getElementsByTagName('DIV');
  for (var i = 0; i < elts.length; i++) {
    var elt = elts[i];
    if (elt.getAttribute('name') == 'image') {
      elt.style.border = '2px solid red';
      elt.setAttribute('csSelected', 'true');
    }
  }
}

function doUnSelectAll() {
  var doc = window.parent['ep_main'].document;
  clearSelections(doc);
}

function valid_nbphoto(vInput) {
  // Si la valeur de la variable n est pas un nombre.
  if(isNaN(vInput.value) == true) {
  	alert(vInput.value + " n'est pas un nombre.");
  	return false;
  } else {
  	// Si la valeur de la variable est un nombre negatif ou egal à zero.
  	if (vInput.value <= 0) {
  		alert("Vous devez saisir un nombre strictement positif.");
  		return false;
  	} else {
  		// Si la valeur de la variable est un nombre decimale.
  		if (Math.floor(vInput.value) != Math.abs(vInput.value))	{
  			alert("Vous devez saisir un nombre entier.");
  			return false;
  		}	else {
  		  return true;
  		}			
  	}
  }
}

function getSelKey() {
  var win = window.parent['ep_main'];
  if (win.vSel != undefined) {
    return win.vSel.getAttribute('csKey');
  } else {
    return 0;
  }
}

function getSelKeys() {
  var doc = window.parent['ep_main'].document;
  var str = '';
  var elts = doc.getElementsByTagName('DIV');
  for (var i = 0; i < elts.length; i++) {
    var elt = elts[i];
    if (elt.getAttribute('name') == 'image' && elt.getAttribute('csSelected') == 'true') {
      if (str != '') str += ',';
      str += elt.getAttribute('csKey');
    }
  }
  return str;
}

function softDelete() {
  if (!confirm(vConfirmDoubleImageDelete)) return;
  var win = window.parent['ep_main'];
  var keys = getSelKeys();
  var url = '../../flows/softDelete.dfl?ImageId=' + keys + '&redirect=' + win.location.pathname 
      + '?MaxRows=' + win.vMaxRows + ';Page=' + win.vPage 
      + ';Where=' + win.vWhere + ';OrderBy=' + win.vOrderBy;
  window.open(url, 'ep_main');
}

function doImport() {
  var win = window.parent['ep_main'];
  var keys = getSelKeys();
  var url = '../../flows/sendToApp.dfl?ImageId=' + keys + '&redirect=' + win.location.pathname 
      + '?MaxRows=' + win.vMaxRows + ';Page=' + win.vPage
      + ';Where=' + win.vWhere + ';OrderBy=' + win.vOrderBy;
  window.open(url, 'ep_main');
}

var xmlhttp;
var key;
function showPreview(event) {
  var elt = getTargetElement(event);
  key = elt.getAttribute('csKey');
  var url = 'ImagePreview.est?ImageId=' + key;
  window.open(url, '_blank', 'height=650, width=650, left=0, top=0, resizable=yes,status=yes,toolbar=no,menubar=no,location=no,scrollbars=yes');
  // on peut utiliser les lignes suivantes avec le moteur de règles   
  // var url = 'Exec?DataFlow=rules/ImageQuery.dfl&KBName=AGP&Query=Preview:&ImageId=' + key;
  // xmlhttp = sendRequest(url, showPreviewDone);
}

function showPreviewDone() {
  var str = xmlhttp.responseText;
  if (str.indexOf('<record>') == -1) {
    alert("Vous n'avez pas le droit d'accéder à l'image demandée en mode Preview");
  } else {
    var url = 'ImagePreview.est?ImageId=' + key;
    window.open(url, '_blank', 'height=650, width=650, left=0, top=0, resizable=yes,status=yes,toolbar=no,menubar=no,location=no,scrollbars=yes');
  }
}