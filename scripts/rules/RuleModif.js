var vSel;
var xmlh;

function doSelect(event) {
  if (vSel != null) vSel.className = 'unsel';
  vSel = getTargetElement(event);
  if (vSel.tagName != 'DIV') vSel = getAncestor(vSel, 'DIV');
  if (vSel != null) vSel.className = 'sel';
}

function getPrevious() {
  var elt = vSel;
  while (true) {
    elt = elt.previousSibling;
    if (elt == null) break;
    if (elt.tagName == 'DIV' && elt.className == 'unsel') break;
  }
  return elt;
}

function moveUp() {
  var elt = getPrevious();
  if (elt != null) doSwapNodes(vSel, elt); 
}

function getNext() {
  var elt = vSel;
  while (true) {
    elt = elt.nextSibling;
    if (elt == null) break;
    if (elt.tagName == 'DIV' && elt.className == 'unsel') break;
  }
  return elt;
}

function moveDown() {
  var elt = getNext();
  if (elt != null) doSwapNodes(vSel, elt); 
}

function doSwapNodes(node1, node2) {
  var tmp = node2.innerHTML;
  var pred = node2.getAttribute('csPred');
  var key = node2.getAttribute('csKey');
  var neg = node2.getAttribute('csNeg');
  
  node2.innerHTML = node1.innerHTML;
  node2.setAttribute('csPred', node1.getAttribute('csPred'));
  node2.setAttribute('csKey',  node1.getAttribute('csKey'));
  node2.setAttribute('csNeg',  node1.getAttribute('csNeg'));
  
  node1.innerHTML = tmp;
  node1.setAttribute('csPred', pred);
  node1.setAttribute('csKey',  key);
  node1.setAttribute('csNeg',  neg);
  
  vSel = node2;
  node1.className = 'unsel';
  node2.className = 'sel';
}

function sendRule() {
  var xml = '<rule>';
  var conc = document.getElementById('conclusion');
  xml += getRulePart(conc);
  xml += '<prerequisits>';
  var divs = document.getElementsByTagName('DIV');
  for (var i = 0; i < divs.length; i++) {
    var div = divs[i];
    if (div.getAttribute('csType') != 'prereq') continue;
    xml += getRulePart(div);
  }  
  xml += '</prerequisits>';
  
  if (document.getElementById('cnxType').checked) {
    xml += '<cnxType>or</cnxType>';
  } else {
    xml += '<cnxType>and</cnxType>';
  }
  xml += '</rule>';
  var send = document.forms.send;
  send.RuleDetails.value = xml;
  send.submit();
}

function getRulePart(div) {
  var csType = div.getAttribute('csType');
  var xml = '<' + csType + '>';
  xml += '<Predicate key="' + div.getAttribute('csKey') + '" neg="' + div.getAttribute('csNeg') + '" >' + getGoodXml(div.getAttribute('csPred')) + '</Predicate>';
  xml += '<slots>'; 
  var tab = div.getElementsByTagName('TABLE')[0];
  for (var i = 1; i < tab.rows.length; i++) {
    var row = tab.rows[i];
    var slotName = row.cells[0].getAttribute('csSlot'); 
    xml += '<' + slotName + '>';
    var cons = row.cells[2].firstChild;
    if (cons.checked) {
      xml += '<const>on</const>';
    } else {
      xml += '<const>off</const>';
    }  
    var val = row.cells[3].firstChild.value;
    xml += '<value>' + val + '</value>';
    xml += '</' + slotName + '>';
  }
  xml += '</slots>'; 
  xml += '</' + csType + '>';
  return xml;
}

function addPrerequisit() {
  var predKey = document.getElementById('predCombo').value;
  var url = 'Exec?DataFlow=rules/getPredicate.dfl&KBName=' + vKBName 
          + '&PredicateKey=' + predKey + '&Template=rules/prerequisit';
  xmlh = sendRequest(url, readPrerequisit); 
}

function readPrerequisit() {
  var vStr = xmlh.responseText;
  var allPre = document.getElementById('allPrereq');
  allPre.appendChild(document.createElement('BR'));
  var div = document.createElement('DIV');
  allPre.appendChild(div);
  div.innerHTML = vStr;
  var fdiv = div.getElementsByTagName('DIV')[0];
  div.className = fdiv.className;
  div.onclick = fdiv.onclick;
  div.setAttribute('csPred', fdiv.getAttribute('csPred'));
  div.setAttribute('csType', fdiv.getAttribute('csType'));
  div.setAttribute('csKey', fdiv.getAttribute('csKey'));
  div.setAttribute('csNeg', fdiv.getAttribute('csNeg'));
  div.innerHTML = fdiv.innerHTML;
}

function delPrerequisit() {
  var par = vSel.parentNode;
  par.removeChild(vSel);
  vSel = null;
}

function showAndHide(event) {
  var elt = getTargetElement(event);
  var div = getAncestor(elt, 'DIV');
  var tab = div.getElementsByTagName('TABLE')[0];
  var img = elt;
  if (tab.style.display == 'block') {
    img.src = 'images/other/plus.gif';
    img.alt = vExpand;
    tab.style.display = 'none';
  } else {
    img.src = 'images/other/minus.gif';
    img.alt = vCollapse;
    tab.style.display = 'block';
  }
}

function changeNegation(event) {
  var elt = getTargetElement(event);
  var div = getAncestor(elt, 'DIV');
  if (elt.checked) {
    div.setAttribute('csNeg', 'true');
  } else {
    div.setAttribute('csNeg', 'false');
  }
}
function getGoodXml(str) {
  str = str.replace(/</g, '&lt;');
  str = str.replace(/>/g, '&gt;');
  return str;
}