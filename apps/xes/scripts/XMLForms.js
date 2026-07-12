function fGetAttVal(p_Obj, p_sAtt){
    sRet = "";
    if (null != p_Obj && null != p_sAtt) {
        sRet = p_Obj.getAttribute(p_sAtt);
        if (null == sRet || undefined == sRet) sRet = "";
    } else sRet = "";
    return sRet;
}

// Envoyer des le documents XML vers la table concernee
function sendData(vMode, vDocument){
    var xml = '';
    var obj = '';
    var rec = '';
    if (vDocument == undefined) {
        vDoc = document;
    } else {
        vDoc = vDocument;
    }
    
    var dbName = vDoc.body.getAttribute('csDBName');
    var tbName = vDoc.body.getAttribute('csTableName');
    if (vMode2 != 'ReturnXML' || vFName == '') {
        dbName = vXmlDB;
        tbName = 'XMLCONTENT';
    }
    
    if (!checkFields(vDoc.forms.work)) {
        return;
    }
    
    xml = getXmlPrcHeader(vMode, tbName);
    var vUAF = vDoc.body.getAttribute('csUseAllFields');
    
    for (i = 1; i < vDoc.all.length; i++) {
        obj = vDoc.all[i];
        if (obj.id == 'csKeys' || obj.id == 'csValues') continue;
        if (obj.getAttribute('csUKValue') != undefined && obj.tagName != 'FORM') {
            if (rec != '') {
                xml += rec;
                xml += '  </record>';
            }
            var vUKV = obj.getAttribute('csUKValue');
            vUKV = vUKV.replace(/'/g, "");
            rec = '  <record UniqueKeyValue="' + vUKV + '">\n';
        }
        
        var vFName = obj.getAttribute('csFieldName');
        if ((obj.scopeName == 'HTML') && (vFName != undefined) && (obj.getAttribute('csChanged') == 'true' || vUAF == 'yes') && (obj.getAttribute('csDone') != 'yes')) {
            if (obj.getAttribute('csType') == 'XML') {
                var vXml = getXMLFields(obj);
                rec += '    <' + vFName + '>\n<![CDATA[' + vXml + ']]></' + vFName + '>\n';
            } else if (obj.tagName == 'DIV') {
                rec += '    <' + vFName + '>' + obj.innerHTML + '</' + vFName + '>\n';
            } else if (obj.tagName == 'TEXTAREA') {
                if (fGetAttVal(obj, 'csControl').indexOf('xml:') != -1 || fGetAttVal(obj, 'csControl').indexOf('html:') != -1) {
                    rec += '    <' + vFName + '><![CDATA[' + obj.innerText + ']]></' + vFName + '>\n';
                } else {
                    rec += '    <' + vFName + '>' + obj.innerText + '</' + vFName + '>\n';
                }
            } else if (obj.tagName == 'IMG') {
                rec += '    <' + vFName + '>' + obj.src + '</' + vFName + '>\n';
            } else {
                if (fGetAttVal(obj, 'csControl').indexOf('xml:') != -1 || fGetAttVal(obj, 'csControl').indexOf('html:') != -1) {
                    rec += '    <' + vFName + '>[[[[[[' + obj.value + ']]]]]]</' + vFName + '>\n';
                } else {
                    rec += '    <' + vFName + '>' + obj.value + '</' + vFName + '>\n';
                }
            }
        }
    } // for (i...)
    if (rec != '') {
        xml += rec;
        xml += '  </record>\n';
    }
     
    xml += getXmlPrcFooter(vMode, tbName, dbName);
    vDoc.forms.send.xmldata.value = xml;
    
    var xmlHttp = XmlHttp.create();
    var bAsync = false;
    var vUrl = 'Modify?DBName=' + dbName + '&TableName=' + tbName;
    xmlHttp.open('POST', vUrl, bAsync);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send(vDoc.forms.send.xmldata.value);
    var vStr = xmlHttp.responseText;
    if (vStr.substr(0, 2) != 'OK' && vStr.substr(0, 6) != 'NewKey') {
        var vMsgDiv = document.getElementById('MsgDiv');
        vMsgDiv.innerHTML = vStr;
        vMsgDiv.style.display = 'block';
    } else if (vMode.substr(0, 3) == 'Ins' && vStr.substr(0, 6) == 'NewKey') {
        window.vMode = 'Update';
        vXCKey = vStr.substr(7).replace(/[\r\n]/g, '');
        document.forms.work.csUKValue.value = vXCKey;
        document.forms.work.csUKValue.csUKValue = vXCKey;
    }
    
    
} // function
// recuperer les differents champs XML
function getXMLFields(obj){
    var xml = '';
    
    //  try {
    for (var i = 0; i < obj.all.length; i++) {
        var elt = obj.all[i];
        if (elt.id == 'csKeys' || elt.id == 'csValues') continue;
        if ((elt.scopeName == 'HTML') && (elt.getAttribute('csDone') != "yes") && (elt.getAttribute('csFieldName') != undefined)) {
            if (elt.getAttribute('csType') == "XML") {
                var vXml = getXMLFields(elt);
                if (vXml != '') {
                    xml += '<' + elt.getAttribute('csFieldName') + '>\n' + vXml + '</' + elt.getAttribute('csFieldName') + '>\n';
                }
            } else if (elt.tagName == 'DIV' && elt.innerHTML != '') {
                xml += '    <' + elt.getAttribute('csFieldName') + '><![CDATA[' + elt.innerHTML + ']]>' + '</' + elt.getAttribute('csFieldName') + '>\n';
            } else if (elt.tagName == 'TEXTAREA' && elt.innerText != '') {
                xml += '    <' + elt.getAttribute('csFieldName') + '><![CDATA[' + elt.innerText + ']]>' + '</' + elt.getAttribute('csFieldName') + '>\n';
            } else {
                if (elt.value != '') {
                    xml += '    <' + elt.getAttribute('csFieldName') + '>' + elt.value + '</' + elt.getAttribute('csFieldName') + '>\n';
                }
            }
            elt.setAttribute('csDone', 'yes');
        }
    }
    return xml;
    
}

//////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////

var vPopup = window.createPopup();
var vPBody = vPopup.document.body;

var vLPopup = window.createPopup();
var vLPBody = vLPopup.document.body;

var vFPopup = window.createPopup();
var vFPBody = vFPopup.document.body;

var vUntagPop = window.createPopup();
var vUntagBody = vUntagPop.document.body;

var vMsgPopup = window.createPopup();
var vMsgBody = vMsgPopup.document.body;
vMsgBody.style.border = '0.2cm groove blue';

var vRange;
var vDocSel;
var vSel;
var vSelAssist;
var vWndOpen = 'false';
var vITab = 0;
var vCurElem;
var vProcessEnter = 'no';
var vElOver; // cet objet contient l element dont la bordure est grisee
// init undo-redo array and Index
var vUndo = new Array(10);
var vRedo = new Array(10);
var vSelArray = new Array();
var vToolArray = new Array();
var vCopySpace = '';
var vModif = false;
var vInsertMode = false;
var vFilePath = '';




var vDebug = false;

// Cette fonction est appelee par l'evenement onload de gredac.htm
// Elle effectue quelques initialisations necessaires
function doInit(){
    try {
        vPBody.style.overflow = 'auto';
        vPBody.style.overflowX = 'hidden';
        document.onmousedown = doMouseDown;
        document.onmouseup = doMouseUp;
        document.onmouseover = doMouseOver;
        document.onmouseout = doMouseOut;
        document.onkeyup = doKeyUp;
        document.onkeydown = doKeyDown;
        document.onactivate = doActivate;
        document.onbeforedeactivate = doBeforeDeactivate;
        document.oncontextmenu = function(){
            return false;
        };
        document.onpaste = doPasteControl;
        
        document.body.setAttribute('csType', 'main');
        vPBody.innerHTML = document.all['Menu'].innerHTML;
        vFPBody.innerHTML = document.all['Fields'].innerHTML;
        
        var vRoot = document.all(document.body.getAttribute('csRoot'));
        var vChildren = vRoot.value;
        var vSelType = vRoot.getAttribute('csSelType');
        var vElts = vChildren.split(',');
        if ((vElts.length == 1 || vSelType == 'seq') && rootdiv.innerHTML == '') {
            for (var i = 0; i < vElts.length; i++) {
                AppendElement(vElts[i], rootdiv);
            }
        }
        
        if (rootdiv.childNodes.length > 0 && rootdiv.childNodes[0].tagName == document.body.getAttribute('csRoot')) {
            rootdiv.innerHTML = rootdiv.childNodes[0].innerHTML;
        }
        
        if (vDTDPath) {
	        var xmlHttp = XmlHttp.create();
	        var bAsync = false;
	        var vUrl = 'ShowPage?Template=' + vDTDPath + '/' + document.body.csRoot + '.dtd';
	        xmlHttp.open('POST', vUrl, bAsync);
	        xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
	        xmlHttp.setRequestHeader('charset', 'UTF-8');
	        xmlHttp.send(null);
	        var vStr = xmlHttp.responseText;
	        if (vStr.indexOf('<!ELEMENT') >= 0) {
	            var p = vStr.indexOf('<!-- ');
	            if (p != -1) vStr = vStr.substr(0, p).replace(/[\s]+$/g, '');
	            document.getElementById('dtd').value = vStr;
	        }
        }
        
        // positionnement sur le signet suivant # dans l'url
        var vHash = window.location.hash;
        if (vHash != null && vHash != '' && vHash.length > 1) {
            vHash = vHash.substr(1);
            var vElts = rootdiv.getElementsByTagName('ILELT');
            if (vElts != null && vElts.length > 0) {
                for (var i = 0; i < vElts.length; i++) {
                    var vElt = vElts[i];
                    var vAName = vElt.getAttribute('csAName');
                    if (vAName != null && vAName == vHash) {
                        vElt.scrollIntoView();
                        break;
                    }
                }
            }
        }
        
        if (typeof(doAfterInit) == 'function') doAfterInit();
        
    } catch (e) {
        if (vDebug == 'yes') alert('doInit: ' + e.description);
    }
}

// Vider l'objet Array qui contient les differentes elements selectionnes
function doPopAll(){
    while (true) {
        var vElem = vSelArray.pop();
        if (vElem == undefined) break;
        vElem.className = '';
    }
}

// Traitement de l'evenement onmousedown
function doMouseDown(){
    try {
        var vElem = event.srcElement;
        if (vElem.unselectable == 'on' || vElem.tagName == 'INPUT') return;
        if (vElem.id.substr(0, 5) == 'webfx') return;
        
        // Element de menu
        if (vElem.className == 'MenuElt' && vElem.parentElement.id == 'menudiv') {
            vUndo.push(rootdiv.innerHTML);
            AppendElement(vElem.getAttribute('csXML'), vSel);
            hideAllMenus();
            return;
        }
        
        // Element de presentation
        if (vElem.className == 'MenuElt' && vElem.getAttribute('csType') == 'pre') {
            vUndo.push(rootdiv.innerHTML);
            changePre(vElem.getAttribute('csXML'));
            hideAllMenus();
            return;
        }
        
        // Element de lien inline
        if (vElem.className == 'MenuElt' && vElem.getAttribute('csSelType') == 'inline') {
            vUndo.push(rootdiv.innerHTML);
            doInsertInlineElt(vElem.getAttribute('csXML'));
            hideAllMenus();
            return;
        }
        
        
        // autre
        vElem = getFirstXMLParent(vElem);
        if (vElem == null) return;
        if (vElem.id == 'rootdiv') {
            if (event.offsetX > (vElem.clientWidth - 20)) return;
        }
        hideAllMenus();
        if (vElem.unselectable != 'on') {
            vRange = document.selection.createRange();
            if (vSel != null && event.shiftKey && vElem != vSel) {
                var vStart = 0;
                var vEnd = 0;
                if (vSel.sourceIndex < vElem.sourceIndex) {
                    vStart = vSel.sourceIndex + 1;
                    vEnd = vElem.sourceIndex;
                } else {
                    vStart = vElem.sourceIndex;
                    vEnd = vSel.sourceIndex - 1;
                }
                for (var i = vStart; i <= vEnd; i++) {
                    var elt = document.all[i];
                    if (elt.tagName == vSel.tagName) {
                        elt.className = 'sel';
                        vSelArray.push(elt);
                    }
                }
            } else if (vSel != null && event.ctrlKey && vElem != vSel && vElem.tagName == vSel.tagName) {
                vElem.className = 'sel';
                vSelArray.push(vElem);
            } else {
                if (!event.ctrlKey) {
                    doPopAll();
                    if (vSel != null) vSel.className = '';
                    fSelectXmlElt(vElem);
                }
            }
        }
        
        // affichage de l'enregistrement lie (si ctrl + mousedown)    
        if (event.ctrlKey && event.button == 1) {
            var vDB = vElem.getAttribute('csDBName');
            var vTbl = vElem.getAttribute('csTableName');
            var vKey = vElem.getAttribute('csKey');
            if (vDB != null && vTbl != null && vKey != null) {
                var vUrl = 'GetRecords?Template=Records/frmRecord&DBName=' + vDB + '&TableName=' + vTbl + '&Code=' + vKey + '&dtlb=display:none';
                window.open(vUrl, '_blank');
            }
        }
        
        
        if (event.button != 2) {
            return;
        }
        
        // bouton droit de la souris
        
        if (vElem.scopeName != 'ecs' && vElem.getAttribute('csXML') == undefined) {
            return;
        }
        
        vRange = document.selection.createRange();
        if (event.ctrlKey == true) {
            vFPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 400, 300);
            return;
        }
        
        if (vElem.tagName == 'LINK' || (document.all[vElem.tagName] != null && document.all[vElem.tagName].getAttribute('csType') == 'tool')) {
            vCurElem = vElem;
            vUntagBody.innerHTML = document.all['Untag'].innerHTML;
            vUntagPop.show(window.screenLeft + event.x, window.screenTop + event.y, 200, 40);
            return;
        }
        fAdd(vElem);
    } catch (e) {
        if (vDebug == 'yes') alert('doMouseDown: ' + e.description);
    }
}

// Recuperer la racine d'un element
function getRoot(vObj){
    var ret = obj;
    while (ret.tagName != 'BODY') {
        alert(ret.id);
        if (ret.id == 'rootdiv') {
            return ret;
        } else {
            ret = ret.parentElement;
        }
    }
    return null;
}

// Traitement de l'evenement onmouseover
function doMouseOver(){
    vElem = event.srcElement;
    if (vElem.className == 'MenuElt') {
        var vBL = vElem.style.borderRightWidth;
        vElem.style.border = '1 solid blue';
        if (vBL == '3px') vElem.style.borderRight = '3 solid blue';
    }
    
    if (vElem.getAttribute('csType') == 'tool' || vElem.getAttribute('csType') == 'pre') return;
    
    vElem = getFirstXMLParent(vElem);
    if (vElem == null) return;
    if (vElem.id == 'rootdiv') return;
    
    if (event.ctrlKey) {
        var vDB = vElem.getAttribute('csDBName');
        var vTbl = vElem.getAttribute('csTableName');
        var vKey = vElem.getAttribute('csKey');
        if (vDB != null && vTbl != null && vKey != null) {
            vElem.style.cursor = 'pointer';
        }
    }
    
    if (vElem.className == 'sel') return;
    var vStr = ',' + document.all[rootdiv.getAttribute('csXML')].value + ',';
    if (vStr.indexOf(',' + vElem.tagName + ',') != -1) {
        vElem.className = 'grisd';
    } else {
        vElem.className = 'gris';
    }
    vElOver = vElem;
}

// Traitement de l'evenement onmouseout
function doMouseOut(){
    vElem = event.srcElement;
    if (vElem.className == 'MenuElt') {
        var vBL = vElem.style.borderRightWidth;
        vElem.style.border = '1 solid window';
        if (vBL == '3px') vElem.style.borderRight = '3 solid blue';
    }
    if (vElem.getAttribute('csType') == 'tool' || vElem.getAttribute('csType') == 'pre') return;
    if (vElem.style.cursor == 'pointer') vElem.style.cursor = '';
    vElem = getFirstXMLParent(vElem);
    if (vElem == null) return;
    if (vElem.id == 'rootdiv') return;
    if (vElem.className != 'sel') {
        vElem.removeAttribute('className');
    }
}

// Preparer les sous-elements au moment de la creation d'un element
function getSubElts(eltName){
    var vHtml = '';
    var vElt = document.all[eltName];
    if (vElt.csSelType != 'seq') return '';
    var vSubs = vElt.value.split(',');
    for (var i = 0; i < vSubs.length; i++) {
        var vEltName = vSubs[i];
        var p = vEltName.indexOf('(');
        if (p != -1) {
            vEltName = vEltName.substr(0, p);
        }
        var vSubElt = document.getElementById(vEltName);
        var vEdit = '';
        if (undefined != vSubElt.csEdit && vSubElt.csEdit != '') {
            vEdit = ' contentEditable="' + vSubElt.csEdit + '" ';
        }
        
        var vAdd = vSubElt.csHtml;
        if (undefined == vAdd) {
            vAdd = '';
        }
        var vLabel = document.getElementById('Menu_' + vEltName).getAttribute('csText');
        vAdd = vAdd.replace("${desc}", vLabel);
        
        ///////////////////////////////////
        var p = vAdd.indexOf('${this}');
        if (p > -1) {
            vITab++;
            vAdd = '<ecs:' + vRow.csXML + vEdit + '">' + '</ecs:' + vRow.csXML + '>';
            vAdd = vAdd.replace(/\${this}/g, vAdd);
        }
        ///////////////////////////////////
        
        
        vHtml += '<ecs:' + vEltName + vEdit + '>' + vAdd + '</ecs:' + vEltName + '>';
        vITab++;
    }
    return vHtml;
}

// Ajouter un element a la fin d'un autre
function AppendElement(vElName, vParent){
    try {
        var vRow = document.getElementById('Menu_' + vElName);
        var vElem = vRow.children(1);
        var vHtml = '';
        var vNew;
        
        var vEdit = '';
        if (vRow.csEdit != '') {
            vEdit = ' contentEditable="' + vRow.csEdit + '" ';
        }
        
        var vCreated = null;
        
        var vAdd = ' ';
        var vLoc = '';
        var vBefore = '';
        var vAfter = '';
        var vTElt = document.getElementById(vRow.csXML);
        if (vTElt != null && vTElt.csHtml != undefined) {
            vAdd = vTElt.csHtml;
            vLabel = document.getElementById('Menu_' + vRow.csXML).getAttribute('csText');
            vAdd = vAdd.replace("${desc}", vLabel);
            
            var p = vAdd.indexOf('${this}');
            
            ///////////////////////////////////
            if (p > -1) {
                vITab++;
                vHtml = '<ecs:' + vRow.csXML + vEdit + ' tabIndex="' + vITab + '">' + '</ecs:' + vRow.csXML + '>';
                vAdd = vAdd.replace(/\${this}/g, vHtml);
                vParent.insertAdjacentHTML('beforeEnd', vAdd);
                return;
            }
            ///////////////////////////////////
            
            
            
            if (p > -1) {
                vBefore = vAdd.substr(0, p);
                vAfter = vAdd.substr(p + 7);
                vAdd = '';
            }
            
            if (vAdd.substr(0, 7) == 'Before:') {
                vBefore = vAdd.substr(7);
                vAdd = '';
            } else if (vAdd.substr(0, 6) == 'After:') {
                vAfter = vAdd.substr(6);
                vAdd = '';
            }
        }
        if (vRow.csSelType == 'seq') vAdd += getSubElts(vRow.csXML);
        
        if (vBefore != '') {
            vNew = document.createElement('SPAN');
            if (vInsertMode) {
                vCreated = vParent.insertAdjacentElement('beforeBegin', vNew);
            } else {
                vCreated = vParent.appendChild(vNew);
            }
            vCreated.innerHTML = vBefore;
        }
        
        vITab++;
        vHtml = '<ecs:' + vRow.csXML + vEdit + ' tabIndex="' + vITab + '">' + '</ecs:' + vRow.csXML + '>';
        
        vNew = document.createElement(vHtml);
        if (!vInsertMode) {
            vCreated = vParent.appendChild(vNew);
        } else {
            if (vCreated != null || vParent.innerHTML != '') {
                if (vCreated == null) vCreated = vParent;
                vCreated = vCreated.insertAdjacentElement('afterEnd', vNew);
            } else {
                vCreated = vParent.insertAdjacentElement('beforeBegin', vNew);
            }
        }
        if (vLoc == '') {
            if (vAdd != '') {
                vCreated.innerHTML = vAdd;
            } else {
                vCreated.innerText = '';
            }
        }
        
        if (vCreated != null) {
            vCreated.focus();
            vCreated.removeAttribute('tabIndex');
        }
        
        if (vAfter != '') {
            vNew = document.createElement('SPAN');
            var vAfterElt = null;
            if (!vInsertMode) {
                vAfterElt = vParent.appendChild(vNew);
            } else {
                vAfterElt = vCreated.insertAdjacentElement('afterEnd', vNew);
            }
            vAfterElt.innerHTML = vAfter;
        }
        
        var vAction = '';
        if (vTElt != null && vTElt.csAction != undefined) {
            vAction = vTElt.csAction;
            //vInsertMode = false;
            if (vAction.substr(0, 14) == 'CreateSibling:') {
                if (vInsertMode) {
                    AppendElement(vAction.substr(14), vCreated);
                } else {
                    AppendElement(vAction.substr(14), vParent);
                }
            } else if (vAction.substr(0, 12) == 'CreateChild:') {
                vInsertMode = false;
                AppendElement(vAction.substr(12), vCreated);
            }
        }
    } catch (e) {
        if (vDebug == 'yes') alert('AppendElement: ' + e.description);
    }
}

// Selection d'un element d'une liste
function doListClick(vElem){
    vSel.innerText = vElem.innerText;
    vLPopup.hide();
    bInlineMode = false;
}

// Selection d'un champ affiche
function doFieldClick(vElem){
    try {
        if (vElem.className != 'MenuElt') return;
        var vRow = vElem.parentElement.parentElement;
        var vHtml = '';
        var vNew;
        
        vElem.removeAttribute('style');
        var vCreated = null;
        vITab++;
        vHtml = '<ecs:LINK csFieldName="' + vRow.csFieldName + '" csValue="' + vElem.csValue + '" >' + vElem.innerText + '</ecs:LINK>';
        
        vNew = document.createElement(vHtml);
        vUndo.push(rootdiv.innerHTML);
        vRange.pasteHTML(vHtml);
        hideAllMenus();
        vModif = true;
        bInlineMode = false;
    } catch (e) {
        if (vDebug == 'yes') alert('doFieldClick: ' + e.description);
    }
}

// Debaliser un element
function doUntagClick(vElem){
    vCurElem.outerHTML = vCurElem.innerText;
    vElem.removeAttribute('style');
    vUntagPop.hide();
}

// Traitement de l'evenement onfocus
function doFocus(){
    event.srcElement.style.backgroundColor = "#CFCFCF";
}

// Traitement de l'evenement onblur
function doBlur(){
    event.srcElement.style.backgroundColor = "#FFFFFF";
}

// Cette fonction se lance pour les evenements onmouseup et onmousedown
function moveUpOrDown(j){
    var i = 0;
    if (vSel == null) {
        i = event.srcElement.sourceIndex;
    } else {
        i = vSel.sourceIndex;
    }
    while (true) {
        if (i <= 0 || i >= document.all.length) break;
        var vElt = document.all[i + j];
        if (vElt.csStop == 'true') break;
        if (vElt.scopeName != 'ecs') {
            i = i + j;
            continue;
        }
        vElt = getFirstXMLParent(vElt);
        fSelectXmlElt(vElt);
        vSel.focus();
        break;
    }
}

// Traitement de l'evenement onkeydown
function doKeyDown(){
    try {
        if (event.keyCode == 9 && winList['WndDiv'].isOpen == false) {
            if (vSel != null) vSel.className = '';
            var vParent = event.srcElement.parentElement;
            var vNbr = vParent.children.length;
            var vElem = document.getElementById(event.srcElement.tagName);
            if (vElem != null) {
                var vAction = document.getElementById(event.srcElement.tagName).getAttribute('csAction');
                if (event.srcElement == vParent.children(vNbr - 1) && vAction == 'NewLine') {
                    var vParPar = vParent.parentElement;
                    if (vParent == vParPar.children(vParPar.children.length - 1)) {
                        vUndo.push(rootdiv.innerHTML);
                        AppendElement(vParent.tagName, vParPar);
                    }
                }
            }
        }
        
        // traitement de la touche entree
        if (event.keyCode == 13 && event.shiftKey == false) {
            var vElt = event.srcElement;
            if (vElt.scopeName == 'ecs') {
                vUndo.push(rootdiv.innerHTML);
                vProcessEnter = 'yes';
            }
        }
        
        // traitement de la touche shift + espace pour ajouter un espace a la fin d'une ligne
        if (event.keyCode == 32 && event.ctrlKey == true) {
            var vElt = getFirstXMLParent(event.srcElement);
            vElt.innerHTML = vElt.innerHTML + '&nbsp;';
        }
        
        
        // traitement de la touche d'echappement pour selectionner le niveau pere
        if (event.keyCode == 27) {
            var vBlock = hideAllMenus();
            if (!vBlock) {
                var vParElt = getFirstXMLParent(vSel.parentElement);
                fSelectXmlElt(vParElt);
            }
        }
        
        if (event.keyCode == 38) {
            moveUpOrDown(-1);
        }
        
        if (event.keyCode == 40) {
            moveUpOrDown(+1);
        }
        
        if (event.keyCode != 116) vModif = true;
        
    } catch (e) {
        if (vDebug == 'yes') alert('doKeyDown: ' + e.description);
    }
}

// Traitement de l'evenement onkeyup
function doKeyUp(){
    try {
        if (event.keyCode == 13 && vProcessEnter == 'yes') {
            vProcessEnter = 'no';
            vITab++;
            var vTagName = event.srcElement.tagName;
            var vElt = event.srcElement;
            var vNew = document.createElement('<ecs:' + vTagName + '/>');
            vNew.tabIndex = vITab;
            vNew.contentEditable = true;
            var vStr = vElt.innerHTML.replace(/<P>/g, "");
            vStr = vStr.replace(/<\/P>/g, "");
            var p = vStr.indexOf('\r');
            var vValue = vStr.substr(p).replace(/[\r\n]/g, '');
            if (vValue == '&nbsp;') {
                vValue = '';
            }
            vNew.innerHTML = vValue;
            vStr = vStr.substr(0, p);
            if (vStr == '&nbsp;') vStr = '';
            vElt.innerHTML = vStr;
            
            ///////////////////////////////////
            var vAdd = document.getElementById(vSel.tagName).csHtml;
            if (vAdd == undefined) vAdd = '';
            var vLabel = document.getElementById('Menu_' + vSel.tagName).getAttribute('csText');
            vAdd = vAdd.replace("${desc}", vLabel);
            
            var p = vAdd.indexOf('${this}');
            if (p > -1) {
                vAdd = vAdd.replace(/\${this}/g, vNew.outerHTML);
                vNew = document.createElement('<DIV/>');
                vNew.innerHTML = vAdd;
                vElt.insertAdjacentHTML('afterEnd', vNew.outerHTML);
                var vCol = vNew.getElementsByTagName(vSel.tagName);
                vNew = vCol[0];
            } else {
                vElt.insertAdjacentElement('afterEnd', vNew);
            }
            
            if (vSel != null) vSel.className = '';
            fSelectXmlElt(vNew);
            vNew.focus();
            vNew.removeAttribute('tabIndex');
        }
        
        if (event.keyCode == 118) {
            doPrepContent();
            alert(document.forms.work.XC_XML.value);
        }
        
        if (event.keyCode == 119) {
            //alert(rootdiv.innerHTML);
            var tt1 = document.getElementById("rootdiv");
            alert(tt1);
            var tt2 = tt1.getElementsByTagName("CSDOCUM");
            alert(tt2.length);
        }
        
        if (event.keyCode == 121) {
            fInsAnchor();
        }
        
        if (event.keyCode == 9) {
            var vElt = getFirstXMLParent(document.activeElement);
            if (vElt != null && vElt != rootdiv) {
                fSelectXmlElt(document.activeElement);
            }
        }
        
        
        if (event.keyCode == 46 && event.ctrlKey == true) {
            if (vElOver != null) {
                vUndo.push(rootdiv.innerHTML);
                vElOver.removeNode(true);
            }
        }
        
        if (event.keyCode == 86 && event.ctrlKey == true) {
            doPasteControl();
        }
    } catch (e) {
        if (vDebug == 'yes') alert('doKeyUp: ' + e.description);
    }
    
}

// Trouver l'element "tool" pere
function getUpperToolElt(vElt, vTool){
    var vLast = vElt;
    var vRet = vElt;
    while (true) {
        if (document.getElementById(vRet.tagName).getAttribute('csType') == 'tool') {
            vLast = vRet;
            if (vTool != null && vRet.tagName == vTool.tagName) break;
            vRet = vRet.parentElement;
        } else {
            break;
        }
    }
    return vLast;
}

// Traitement de l'evenement onclik sur un element "tool"
function doToolClick(obj){
    var vRng = document.selection.createRange();
    var vText = vRng.htmlText;
    var v1 = vRng.text;
    if (obj.csUsed == true) {
        var vRepElt = getUpperToolElt(vRng.parentElement(), obj);
        if (vRepElt == null) return;
        vUndo.push(rootdiv.innerHTML);
        vModif = true;
        if (vRepElt.outerHTML.indexOf(obj.tagName + '>') > -1) {
            vRepElt.outerHTML = vRepElt.innerHTML;
            obj.style.borderRight = '1 solid window';
            obj.csUsed = false;
        }
        fSelectXmlElt(vRng.parentElement());
    } else {
        var v2 = getUpperToolElt(vRng.parentElement()).innerText;
        if (v1 == v2) vText = vRng.text;
        if (vText != '') {
            vUndo.push(rootdiv.innerHTML);
            vModif = true;
            vText = '<' + obj.scopeName + ':' + obj.tagName + '>' + vText + '</' + obj.scopeName + ':' + obj.tagName + '>';
            vRng.pasteHTML(vText);
            obj.style.borderRight = '3 solid blue';
            obj.csUsed = true;
            vToolArray.push(obj);
        }
    }
}

// Remplacer l'element de presentation par un autre
function changePre(vElName){
    try {
        if (vSel.contentEditable != 'true') return;
        var obj = document.getElementById(vElName);
        if (obj == null) return;
        
        vUndo.push(rootdiv.innerHTML);
        vModif = true;
        var vHtml = '';
        var vNew;
        var vEdit = '';
        if (obj.csEdit != '') {
            vEdit = ' contentEditable="' + obj.csEdit + '" ';
        }
        vSel.csXML = obj.tagName;
        vTab = vSel.tabIndex;
        vVal = vSel.innerHTML;
        vHtml = '<ecs:' + vElName + vEdit + ' tabIndex="' + vTab + '">' + vVal + '</ecs:' + vElName + '>';
        vSel.outerHTML = vHtml;
    } catch (e) {
        if (vDebug == 'yes') alert('changePre: ' + e.description);
    }
}

// Traitement de l'evenement onclik sur un element "elt" avec seltype "inline"
var bInlineMode = false;
function doInsertInlineElt(vElName){
    bInlineMode = true;
    var vCurSel = vSel;
    var vRng = document.selection.createRange();
    var vHtml = '<ecs:' + vElName + ' csNew="true"></ecs:' + vElName + '>';
    vRng.pasteHTML(vHtml);
    var vArr = vCurSel.getElementsByTagName(vElName);
    for (var i = 0; i < vArr.length; i++) {
        var vElt = vArr[i];
        if (vElt.getAttribute('csNew') == 'true') {
            vElt.removeAttribute('csNew');
            fSelectXmlElt(vElt);
            fInsField();
            break;
        }
    }
    if (typeof(doOnInsertInlineElt) == 'function') doOnInsertInlineElt(vElName);
}


// Traitement de l'evenement onclik sur un element de presentation
function doPreClick(obj){
    try {
        vUndo.push(rootdiv.innerHTML);
        vModif = true;
        if (event.ctrlKey == true) {
            var vElt = getMainElt(vSel);
            AppendElement(event.srcElement.tagName, vElt);
        } else {
            if (vSel.contentEditable != 'true') return;
            var vHtml = '';
            var vNew;
            var vEdit = '';
            if (obj.csEdit != '') {
                vEdit = ' contentEditable="' + obj.csEdit + '" ';
            }
            vSel.csXML = obj.tagName;
            vTab = vSel.tabIndex;
            vVal = vSel.innerHTML;
            vHtml = '<ecs:' + obj.tagName + vEdit + ' tabIndex="' + vTab + '">' + vVal + '</ecs:' + obj.tagName + '>';
            vSel.outerHTML = vHtml;
        }
    } catch (e) {
        if (vDebug == 'yes') alert('doPreClick: ' + e.description);
    }
    
}

// Trouver l'element XML pere
function getFirstXMLParent(obj){
    var vElt = obj;
    var vChildren = ',' + document.all(document.body.csRoot).value + ',';
    
    while (true) {
        if (vElt == rootdiv || vElt.scopeName == 'ecs') return vElt;
        if (vElt.tagName == 'BODY') return rootdiv;
        if (vElt.className == 'clientArea' || vElt.className == 'window' || vElt.className == 'MenuDiv') return null;
        vElt = vElt.parentElement;
    }
}

// Trouver l'element principal
function getMainElt(obj){
    var vElt = obj;
    var vChildren = ',' + document.all(document.body.csRoot).value + ',';
    
    while (true) {
        if (vElt == rootdiv) return vElt;
        if (vChildren.indexOf(',' + vElt.tagName + ',') != -1) {
            return vElt;
        }
        vElt = vElt.parentElement;
    }
}

// Traitement de l'evenement de selection
function doRange(){
    if (document.body.getAttribute('csType') == 'main') {
        vDocSel = document.selection;
    }
}

// Raffraichir les liens
function doLinkRefresh(){
    try {
        for (var i = 0; i < rootdiv.all.length; i++) {
            var vElem = rootdiv.all[i];
            if (vElem.tagName == 'LINK') {
                var vFN = vElem.getAttribute('csFieldName');
                vFN = vFN.replace(/"/g, "");
                vVal = document.all(vFN).innerText;
                vElem.innerText = vVal;
            }
        }
    } catch (e) {
        if (vDebug == 'yes') alert('doLinkRefresh: ' + e.description);
    }
}

// Preparation du contenu de l'editeur en chaine XML 
function doPrepContent(){
    clonediv.innerHTML = rootdiv.innerHTML;
    // document.forms.work.XC_CONTENT.value = rootdiv.innerHTML;
    
    // prise en compte des elements contenant du html a conserver
    for (var i = clonediv.all.length - 1; i >= 0; i--) {
        var vEl = clonediv.all[i];
        if (vEl.getAttribute('csHtml') == 'true') {
            vEl.innerText = '((((' + vEl.innerHTML + '))))';
        }
    }
    
    // remlacement des balises <A> par rien quand il ne s'agit pas d'un ILELT
    for (var i = 0; i < clonediv.all.length; i++) {
        var vEl = clonediv.all[i];
        if (vEl.tagName == 'A' && vEl.parentElement.tagName != 'ILELT') vEl.outerHTML = vEl.innerHTML;
    }
    
    // continuer ...
    var vRoot = document.body.csRoot;
    var vLen = vRoot.length + 2;
    var vXml = getXMLContent(clonediv);
    if (vXml.substr(0, vLen) != '<' + vRoot + '>') {
        vXml = '<' + vRoot + '>' + vXml + '</' + vRoot + '>';
    }
    vXml = vXml.replace(/\&nbsp;/g, '&#160;');
    document.forms.work.XC_XML.value = vXml;
}

// Fonction recursive pour recuperer le contenu d'un element XML
function getXMLContent(vElem){
    var vLen = vElem.all.length;
    var i = 0;
    while (true) {
        if (i >= vElem.length) break;
        var elt = vElem.all[i];
        if (elt == null) break;
        if (elt.scopeName != 'ecs') {
            for (var j = 0; j < elt.childNodes.length; j++) {
                if (elt.childNodes[j].nodeType == 3) {
                    elt.childNodes[j].removeNode();
                }
            }
            elt.removeNode();
        } else {
            elt.removeAttribute('contentEditable');
            elt.removeAttribute('className');
            elt.removeAttribute('csDisplay');
            elt.removeAttribute('tabIndex');
            elt.removeAttribute('style');
            i++;
        }
    }
    var vStr = clonediv.innerHTML.replace(/<ecs:/g, '<');
    vStr = vStr.replace(/<\/ecs:/g, '</');
    vStr = vStr.replace('<?xml:namespace prefix = ecs />', '');
    vStr = vStr.replace(/>  </g, '><');
    vStr = vStr.replace(/> </g, '><');
    return vStr;
}

// Calculer le nombre de caracteres
function getNbrOfChars(){
    doPrepContent();
    clonediv.innerHTML = document.forms.work.XC_XML.value;
    var vStr = clonediv.innerText;
    vStr = vStr.replace(/[\n\r]/g, '');
    vStr = vStr.replace(/\&\#160;/g, '');
    clonediv.innerHTML = '';
    alert('Nombre de caracteres : ' + (vStr.length));
}

// Afficher un message
function showMsg(vMsgCode, vVarString, vMsgType){
    var vVars = vVarString.split('/');
    var vUrl = 'ShowMessage?MsgCode=' + vMsgCode;
    for (var i = 0; i < vVars.length; i++) {
        vUrl += '&Var=' + vVars[i];
    }
    if (vMsgType != null) {
        vUrl += '&MsgType=' + vMsgType;
    }
    var vRet = window.showModalDialog(vUrl, '', 'dialogHeight:300 px; dialogWidth:600 px; ');
    return vRet;
}


function getXMLContentOld(vElem){
    var vStr = '';
    var vBegin = '';
    var vEnd = '';
    if (vElem.scopeName == 'ecs' || vElem.tagName == 'P') {
        vBegin = vElem.getAdjacentText('afterBegin');
        vEnd = vElem.getAdjacentText('beforeEnd');
        if (vBegin == vEnd) vEnd = '';
        vBegin = fEscape(vBegin);
        vEnd = fEscape(vEnd);
    }
    if (vElem.children.length > 0) {
        for (var i = 0; i < vElem.children.length; i++) {
            if (i > 0) {
                vTmp = vElem.children[i].getAdjacentText('beforeBegin');
                vStr += fEscape(vTmp);
            }
            vStr += getXMLContent(vElem.children[i]);
        }
    }
    
    var vText = '';
    var vAtts = '';
    if (vElem.scopeName == 'ecs' || vElem.tagName == 'P') {
        var vCol = vElem.attributes;
        for (var i = 0; i < vCol.length; i++) {
            if (vCol[i].nodeName.substr(0, 2) == 'cs') {
                vAtts += vCol[i].nodeName + '="';
                vAtts += vCol[i].nodeValue + '" ';
            }
        }
        if (vAtts != '') vAtts = ' ' + vAtts;
        vText = '<' + vElem.tagName + vAtts + '>' + vBegin + vStr + vEnd + '</' + vElem.tagName + '>';
    } else {
        vText = vStr;
    }
    return vText;
}

// Remplacer les caracteres < et > par la valeur acceptable en XML
function fEscape(vStr){
    var vRet = vStr.replace(/</g, '&lt;');
    vRet = vRet.replace(/>/g, '&gt;');
    return vRet;
}

// Trouver la liste des elements de menu
function getMenuEltList(vElem){
    var vStr = '';
    if (vElem.scopeName == 'ecs') {
        vStr = ',' + document.all[vElem.tagName].value + ',';
    } else {
        vStr = ',' + document.all[vElem.csXML].value + ',';
    }
    
    var vNames = vStr.split(',');
    var vEltStr = ',';
    for (var i = 0; i < vNames.length; i++) {
        if (vNames[i] == '') continue;
        var p = vNames[i].indexOf('(');
        if (p == -1) {
            vEltStr += vNames[i] + ',';
        } else {
            var vNbr = 0;
            vNbr = eval(vNames[i].substr(p));
            var vEltName = vNames[i].substr(0, p);
            var vEltNbr = vElem.getElementsByTagName(vEltName).length;
            if (vEltNbr < vNbr) {
                vEltStr += vEltName + ',';
            }
        }
    }
    return vEltStr;
}

// Ajouter un element
function fAdd(vElem, vIns){
    vInsertMode = false;
    try {
        if (vElem == null) {
            fSelectXmlElt(document.getElementById('rootdiv'));
            vElem = vSel;
            vIns = null;
        }
        
        var vCtr = 0;
        vInsertMode = false;
        if (vIns != null && vIns == 'ins') {
            vElem = getFirstXMLParent(vElem.parentElement);
            vInsertMode = true;
        }
        var vStr = getMenuEltList(vElem);
        
        var vMenuDiv = document.getElementById('menudiv');
        var vMenuTbl = vMenuDiv.getElementsByTagName('DIV');
        for (var i = 0; i < vMenuTbl.length; i++) {
            var vMenuElt = vMenuTbl[i];
            var vXml = vMenuElt.getAttribute('csXML');
            if (vXml == undefined) break;
            if (vStr.indexOf(',' + vXml + ',') == -1) {
                vMenuElt.style.display = 'none';
            } else {
                vCtr++;
                vMenuElt.style.display = 'block';
            }
        }
        
        if (vCtr > 0) showMenuDiv(vMenuDiv);
        
    } catch (e) {
        if (vDebug == 'yes') alert('fAdd: ' + e.description);
    }
}

// Remplacer un element par un autre
function fReplace(vElem){
    var vPreDiv = document.getElementById('prediv');
    var vCtr = 0;
    vElem = getFirstXMLParent(vElem.parentElement);
    if (vElem == null) return;
    var vStr = getMenuEltList(vElem);
    
    var vMenuTbl = vPreDiv.getElementsByTagName('DIV');
    for (var i = 0; i < vMenuTbl.length; i++) {
        var vMenuElt = vMenuTbl[i];
        var vXml = vMenuElt.getAttribute('csXML');
        if (vXml == undefined) break;
        if (vStr.indexOf(',' + vXml + ',') == -1) {
            vMenuElt.style.display = 'none';
        } else {
            vCtr++;
            vMenuElt.style.display = 'block';
        }
    }
    
    if (vCtr > 0) showMenuDiv(vPreDiv);
}

// Afficher le menu des elements de lien a inserer
function fInsertLink(vElem){
    var vLinkDiv = document.getElementById('linkdiv');
    var vCtr = 0;
    vElem = getFirstXMLParent(vElem.parentElement);
    if (vElem == null) return;
    var vStr = getMenuEltList(vElem);
    
    var vMenuTbl = vLinkDiv.getElementsByTagName('DIV');
    if (vMenuTbl.length > 0) showMenuDiv(vLinkDiv);
}

// Trouver le noeud suivant
function getNextNode(vElem){
    var elt = vElem.nextSibling;
    while (true) {
        if (elt == null) return vElem.parentElement;
        if (elt.nodeType == 1) break;
        if (elt.nodeType == 3) elt = elt.nextSibling;
    }
    return elt;
}

// Couper
function fCut(vElem){
    try {
        if (vElem.id == 'rootdiv') return;
        
        if (typeof(doBeforeCut) == 'function') doBeforeCut(vElem);
        
        clipboardData.setData('Text', '');
        vModif = true;
        vUndo.push(rootdiv.innerHTML);
        
        var vNextElt;
        if (vSelArray.length == 1) vNextElt = getNextNode(vElem);
        var vText = '';
        for (var i = 0; i < vSelArray.length; i++) {
            vSelArray[i].className = '';
            vText += vSelArray[i].outerHTML;
            vSelArray[i].removeNode(true);
        }
        
        clipboardData.setData('Text', vText);
        if (typeof(doAfterCut) == 'function') doAfterCut(vElem);
        
        fSelectXmlElt(vNextElt);
    } catch (e) {
        if (vDebug == 'yes') alert('fCut: ' + e.description);
    }
}

// Copier
function fCopy(vElem){
    if (typeof(doBeforeCopy) == 'function') doBeforeCopy(vElem);
    var vText = '';
    for (var i = 0; i < vSelArray.length; i++) {
        vSelArray[i].className = '';
        vText += vSelArray[i].outerHTML;
        vSelArray[i].className = 'sel';
    }
    clipboardData.setData('Text', vText);
    if (typeof(doAfterCopy) == 'function') doAfterCopy(vElem);
}

// Coller
function fPaste(vElem){
    if (typeof(doBeforePaste) == 'function') doBeforePaste(vElem);
    var vText = clipboardData.getData('Text');
    vModif = true;
    vUndo.push(rootdiv.innerHTML);
    var vElt = document.getElementById(vElem.tagName);
    var vTag = 'P';
    if (vText.substr(0, 8) == '<?xml:na') {
        vElem.insertAdjacentHTML('afterEnd', vText);
    } else {
        if (vElt.csEdit == 'true') vTag = vElem.tagName;
        vElem.insertAdjacentText('beforeEnd', vText);
        var vTmp = '</ecs:' + vTag + '><ecs:' + vTag + ' contentEditable="true">';
        var vStr = vElem.innerHTML.replace(/<BR>/g, vTmp);
        vElem.outerHTML = '<ecs:' + vTag + ' contentEditable="true">' + vStr + '</ecs:' + vTag + '>';
    }
    if (typeof(doAfterPaste) == 'function') doAfterPaste(vElem);
}

// Coller HTML
function fPasteHTML(){
    alert(clipboardData.getData('Text'));
    vSel.innerHTML = clipboardData.getData('Text');
    vSel.setAttribute('csHtml', 'true');
}

// Controler si le contenu colle est de type html
function doPasteControl(){
    var elt = event.srcElement;
    if (vCheckHTMLPaste == 'yes' && elt.innerHTML.indexOf('?xml') == -1) {
        elt.setAttribute('csHtml', 'true');
    }
}

// Defaire
function fUndo(){
    var vHtml = vUndo.pop();
    if (vHtml != undefined) {
        vRedo.push(rootdiv.innerHTML);
        rootdiv.innerHTML = vHtml;
    }
}

// Refaire
function fRedo(){
    vModif = true;
    var vHtml = vRedo.pop();
    if (vHtml != undefined) {
        vUndo.push(rootdiv.innerHTML);
        rootdiv.innerHTML = vHtml;
    }
}

// Echanger les positions entre 2 elements
function fSwap(vElem, vDirection){
    try {
        if (typeof(doBeforeSwap) == 'function') doBeforeSwap(vElem, vDirection);
        var vParent = vElem.parentElement;
        if (vParent.children.length <= 1) return;
        var vIndex = -1;
        for (var i = 0; i < vParent.children.length; i++) {
            if (vParent.children[i] == vElem) {
                vIndex = i;
                break;
            }
        }
        if (vIndex == -1) return;
        
        vUndo.push(rootdiv.innerHTML);
        if (vDirection == 'up') {
            if (vIndex <= 0) return;
            var vTagName = vParent.children[vIndex - 1].tagName;
            if (document.getElementById(vTagName) != null) {
                vElem.swapNode(vParent.children[vIndex - 1]);
            }
        }
        
        if (vDirection == 'down') {
            if (vIndex >= vParent.children.length) return;
            var vTagName = vParent.children[vIndex + 1].tagName;
            if (document.getElementById(vTagName) != null) {
                vElem.swapNode(vParent.children[vIndex + 1]);
            }
        }
        if (typeof(doAfterSwap) == 'function') doAfterSwap(vElem, vDirection);
        vModif = true;
    } catch (e) {
        if (vDebug == 'yes') alert('fSwap: ' + e.description);
    }
}

// Debaliser un element
function fUntag(vElem){
    try {
        if (vElem.tagName == 'LINK' || vElem.tagName == 'A' || vElem.tagName == 'ILELT' ||
        (document.all[vElem.tagName] != null && document.all[vElem.tagName].getAttribute('csType') == 'tool')) {
            vElem.outerHTML = vElem.innerText;
        }
    } catch (e) {
        if (vDebug == 'yes') alert('fUntag: ' + e.description);
    }
}

// Insertion d'un lien
function fInsLink(){
    try {
        this.modif = true;
        vRange = document.selection.createRange();
        var url = 'Exec?DataFlow=XmlEditor/GetLinkElts.dfl&Template=xml/LinkDialog&Root=' + document.body.getAttribute('csRoot') +
        '&FilesPath=' +
        vFilesPath;
        var wnd = window.open(url, '_blank', vWndProps);
    } catch (e) {
        if (vDebug == 'yes') alert('fInsLink: ' + e.description);
    }
}

function doUrlLink(){
    var vUrl = document.getElementById('ldUrl').value;
    var vNewHtml = '<ecs:ILELT csHLink="' + vUrl + '" csText="' + vRange.text + '">' +
    '<a href="' +
    vUrl +
    '" target="_blank">' +
    vRange.text +
    '</a></ecs:ILELT>';
    vRange.pasteHTML(vNewHtml);
    if (typeof(doOnInsertUrlLink) == 'function') doOnInsertUrlLink(vRange);
}

function doInternalLink(){
    var vLink = document.getElementById('ldLink').value;
    var dbName = getControlParam(vLink, 'DBName');
    var tbName = getControlParam(vLink, 'TableName');
    var key = getControlParam(vLink, 'key');
    var xmlField = getControlParam(vLink, 'XmlField');
    var linkRoot = getControlParam(vLink, 'Root');
    if ((dbName == document.body.getAttribute('csDBName') && tbName == document.body.getAttribute('csTableName') || linkRoot != '') && xmlField != '') {
        url = 'Exec?DataFlow=XmlEditor/ShowXmlDoc.dfl&Template=xml/gpreview&DBName=' + dbName + '&TableName=' + tbName + '&XmlField=' +
        xmlField +
        '&Root=' +
        document.body.getAttribute('csRoot') +
        '&Key=' +
        key;
    } else {
        url = 'GetRecords?Template=Records/frmRecord&DBName=' + dbName + '&TableName=' + tbName + '&Code=' + key + '&dtlb=display:none';
    }
    
    var vNewHtml = '<ecs:ILELT csHLink="' + url + '" csText="' + vRange.text + '">' +
    '<a href="' +
    url +
    '" target="_blank">' +
    vRange.text +
    '</a></ecs:ILELT>';
    vRange.pasteHTML(vNewHtml);
    if (typeof(doOnInsertInternalLink) == 'function') doOnInsertInternalLink(vRange);
}

// Insertion d'une image
function fInsPicture(vRPath){
    try {
        vModif = true;
        var vUrl;
        if (imageDBName != "" && imageTableName != "") {
        	// From an attached image to a record
            vUrl = "ShowPage?Template=apps/xes/templates/image-search&DBName=" + imageDBName + "&TableName=" + imageTableName;
        } else {
        	// From a directory
            vUrl = 'ShowPage?Template=FileSel&UseFM=yes&OpenerIndex=' + vSel.sourceIndex + '&View=thumbs';
            if (vRPath != '') vUrl += '&path=' + vRPath;
        }
        var vWnd = window.open(vUrl, '_blank', vWndProps);
        vUndo.push(rootdiv.innerHTML);
    } catch (e) {
        if (vDebug == 'yes') alert('fInsPicture: ' + e.description);
    }
}

function fResize(){
    var elt = event.srcElement;
    var par = elt.parentElement;
    if (par.tagName == 'ILELT') {
        par.setAttribute('csWidth', elt.width);
        par.setAttribute('csHeight', elt.height);
    }
}

// Insertion d'un champ
function fInsField(){
    try {
        var vElt = document.getElementById(vSel.tagName);
        if (vElt.csControl.substr(0, 5) == 'link:') {
            assist();
        } else if (vElt.csControl.substr(0, 9) == 'link_tbl:') {
            showTableLinks();
        } else if (vElt.csControl.substr(0, 5) == 'list:' || vElt.csControl.substr(0, 9) == 'openlist:') {
            showList();
        } else {
            vRange = document.selection.createRange();
            showMenuDiv(document.getElementById('Fields'), event.x - 200);
        }
    } catch (e) {
        if (vDebug == 'yes') alert('fInsField: ' + e.description);
    }
}

// Executer un javascript
function fExecute(){
    try {
        if (vSel == null) return;
        var vElt = document.getElementById(vSel.tagName);
        if (vSel.tagName == 'DIV') {
            var vRoot = document.body.getAttribute('csRoot');
            vElt = document.getElementById(vRoot);
        }
        if (vElt == null) return;
        var vCtrl = vElt.csControl;
        if (vCtrl.substr(0, 3) != 'js:') return;
        var vScript = vCtrl.substr(3);
        eval(vScript);
    } catch (e) {
        if (vDebug == 'yes') alert('fExecute: ' + e.description);
    }
}

// Switcher entre les modes "edit" et "show"
function fToggleEdit(obj){
    try {
        if (document.body.csMode == 'edit') {
            for (var i = 0; i < rootdiv.all.length; i++) {
                var vElt = rootdiv.all[i];
                if (vElt.contentEditable) {
                    vElt.removeAttribute('contentEditable');
                }
            }
            document.body.csMode = 'show';
            for (var i = 0; i < obj.parentElement.childNodes.length; i++) {
                var vElt = obj.parentElement.childNodes[i];
                if (vElt == obj) continue;
                if (vElt.tagName == 'IMG' && vElt.className == 'tlb') {
                    vElt.filters.alpha.opacity = 30;
                    vElt.disabled = true;
                }
            }
            alert('Mode Affichage');
        } else {
            for (var i = 0; i < rootdiv.all.length; i++) {
                var vElt = rootdiv.all[i];
                var vName = vElt.tagName;
                var vXmlElt = document.getElementById(vName);
                if (vXmlElt != null && vXmlElt.csEdit == 'true') {
                    vElt.contentEditable = true;
                }
            }
            document.body.csMode = 'edit';
            for (var i = 0; i < obj.parentElement.childNodes.length; i++) {
                var vElt = obj.parentElement.childNodes[i];
                if (vElt == obj) continue;
                if (vElt.tagName == 'IMG' && vElt.className == 'tlb') {
                    vElt.filters.alpha.opacity = 100;
                    vElt.disabled = false;
                }
            }
            alert('Mode Modification');
        }
    } catch (e) {
        if (vDebug == 'yes') alert('fToggleEdit: ' + e.description);
    }
}

// Appeler une servlet avec les param&egrave;tres :
// Template=nom_de_template&DBName=nom_de_base&TableName=nom_de_table&ReturnField=cl&eacute;_unique
// SearchField=nom_de_champ&SrcFields=nom_d'un_seul_champ&Multi=YES_ou_NO&Lang=code_langue
//
// Param&egrave;tres optionnels :
// InsertTableName=nom_de_table
//
// la fonction ajoute les param&egrave;tres suivants
//
// &OpenerField=csKeys&nElement=csKeys&Item=csKeys&LinkKeys=YES
// &DestFields=csValues&KeyItem=contenu_de_csKeys&csSep=/
// &ViewField=1er_SearchField
//
// nom_de_template peut etre = topicmap/tm , ListControl , frmSimpleLink,
// simpleLink ou thesaurus 
function assist(){
    try {
        var vKeyObj = document.getElementById('csKeys');
        vSelAssist = vSel;
        vKeyObj.value = '';
        if (vSel.csKey != undefined) vKeyObj.value = vSel.csKey;
        
        var vValObj = document.getElementById('csValues');
        vValObj.value = vSel.innerText;
        
        var vControl = document.getElementById(vSel.tagName).getAttribute('csControl');
        var p = vControl.indexOf(':');
        var vCObj = vControl.substr(p + 1);
        vKeyObj.csDBName = getControlParam(vCObj, 'DBName');
        vKeyObj.csTableName = getControlParam(vCObj, 'TableName');
        vKeyObj.csFieldName = getControlParam(vCObj, 'SrcFields');
        
        var vSearchField = getControlParam(vCObj, 'SearchField');
        var vTSearch = vSearchField.split(',');
        var vViewField = vTSearch[0];
        
        var vCtrlText = vCObj.replace(/;/g, "&");
        var vUrl = 'GetRecords?OpenerField=csKeys' +
        '&nElement=csKeys&DestFields=csValues&Item=' +
        vValObj.value +
        '&KeyItem=' +
        vKeyObj.value +
        '&csSep=/&LinkKeys=YES&Operation=Show' +
        '&ViewField=' +
        vViewField +
        '&' +
        vCtrlText;
        
        var vWind = window.open(vUrl, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
        vWndOpen = 'true';
        vWind.onunload = doAssistUnload;
    } catch (e) {
        if (vDebug == 'yes') alert('assist: ' + e.description);
    }
}

// Appeler la servlet GetRecords pour obtenir la liste des liens avec les libell&eacute;s en 
// utilisant la table des liens CSLINKS avec les param&egrave;tres :
// DBName=nom_de_base&TableName=nom_de_table&command=une_requete_sql
//
// Param&egrave;tres additionnels :
// LabelField=nom_du_champ_libelle
function showTableLinks(){
    var vControl = document.getElementById(vSel.tagName).getAttribute('csControl');
    var p = vControl.indexOf(':');
    var vCObj = vControl.substr(p + 1);
    
    var vDBName = getControlParam(vCObj, 'DBName');
    var vTable = getControlParam(vCObj, 'TableName');
    var vKField = getControlParam(vCObj, 'KeyField');
    var vLField = getControlParam(vCObj, 'LabelField');
    var vRev = getControlParam(vCObj, 'Reverse');
    var vComm = getControlParam(vCObj, 'command');
    
    var vLinkTable = vTableName;
    var vLinkRecord = vRecKey;
    var vLinkRelTable = vTable;
    var vSql = "";
    var vUrl = "";
    if (vComm != "") {
        var vCtrlText = vCObj.replace(/;/g, "&");
        vUrl = 'GetRecords?Template=webcomp/wtable&' + vCtrlText.replace(/\${Key}/g, vRecKey);
    } else {
        vSql = "Select b." + vLField + ", b." + vKField + " From " +
        vDBPrefix +
        "CSLINKS a, " +
        vTable +
        " b Where a.TableKey = " +
        "(Select DKEY From " +
        vDBPrefix +
        "CSTABLES Where TableName = '" +
        vTableName +
        "') " +
        "and a.RecordKey = " +
        vRecKey +
        " and a.RelTableKey = " +
        "(Select DKEY From " +
        vDBPrefix +
        "CSTABLES Where TableName = '" +
        vTable +
        "') " +
        "and a.RelRecordKey = b." +
        vKField;
        if (vRev == 'yes') {
            vSql = "Select b." + vLField + ", b." + vKField + " From " +
            vDBPrefix +
            "CSLINKS a, " +
            vTable +
            " b Where a.RelTableKey = " +
            "(Select DKEY From " +
            vDBPrefix +
            "CSTABLES Where TableName = '" +
            vTableName +
            "') " +
            "and a.RelRecordKey = " +
            vRecKey +
            " and a.TableKey = " +
            "(Select DKEY From " +
            vDBPrefix +
            "CSTABLES Where TableName = '" +
            vTable +
            "') " +
            "and a.RecordKey = b." +
            vKField;
        }
        var vCtrlText = vCObj.replace(/;/g, "&");
        vUrl = 'GetRecords?Template=webcomp/wtable&' + '&rs=records&command=' + vSql + '&' + vCtrlText;
    }
    
    var xmlHttp = XmlHttp.create();
    var bAsync = false;
    
    xmlHttp.open('POST', vUrl, bAsync);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.send();
    
    var vStr = xmlHttp.responseText;
    var vDiv = document.getElementById('WndDiv').children[1];
    vDiv.innerHTML = vStr;
    var vTblColl = vDiv.getElementsByTagName('TABLE');
    if (vTblColl.length > 0) {
        var vTable = vTblColl[0];
        vTable.setAttribute('csFieldName', vLField);
    } else {
        vDiv.innerHTML = '<p align="center">Empty ResultSet</p>';
    }
    if (winList['WndDiv']) winList['WndDiv'].open();
}

// Decharger la fenetre d'assistance en recuperant les valeurs necessaires
function doAssistUnload(){
    try {
        if (vWndOpen == 'false') return;
        var vKeyObj = document.getElementById('csKeys');
        var vValObj = document.getElementById('csValues');
        if (vKeyObj.value == '' || vValObj.value == '') return;
        vSelAssist.csDBName = vKeyObj.csDBName;
        vSelAssist.csTableName = vKeyObj.csTableName;
        vSelAssist.csFieldName = vKeyObj.csFieldName;
        vSelAssist.csKey = vKeyObj.value;
        vWndOpen = 'false';
    } catch (e) {
        if (vDebug == 'yes') alert('doAssistUnload: ' + e.description);
    }
}

// Decharger la fenetre d'assistance en recuperant les valeurs necessaires
function doAssistUnloadValue(){
    try {
        var vValObj = document.getElementById('csValues');
        if (vValObj.value == '') return;
        vSelAssist.innerText = vValObj.value;
    } catch (e) {
        if (vDebug == 'yes') alert('doAssistUnloadValue: ' + e.description);
    }
}

// Recuperer un parametre de controle
function getControlParam(str, param){
    var p1 = 0;
    var p2 = 0;
    var sRet = "";
    
    if (str) {
        p1 = str.indexOf(param);
        if (p1 >= 0) {
            p1 = p1 + param.length + 1;
            p2 = str.indexOf(';', p1);
            if (p2 < 0) {
                sRet = str.substr(p1);
            } else {
                sRet = str.substr(p1, p2 - p1);
            }
        }
    }
    return sRet;
}

// Afficher une liste
function showList(){
    try {
        var vControl = document.getElementById(vSel.tagName).getAttribute('csControl');
        var p = vControl.indexOf(':');
        var vCObj = vControl.substr(p + 1);
        var vHtml = '';
        var vMax = 10;
        var vList = vCObj.split('/');
        if (vList.length <= 0) return;
        for (var i = 0; i < vList.length; i++) {
            vHtml += '<div align="center"><span style="width: 100%">' + vList[i] + '</span></div>\n';
            if (vList[i].length > vMax) vMax = vList[i].length;
        }
        var vListDiv = document.getElementById('valuelist');
        vListDiv.childNodes[0].innerHTML = vHtml;
        vLPBody.innerHTML = vListDiv.innerHTML;
        vLPopup.show(window.screenLeft + event.x, window.screenTop + event.y, vMax * 7, vList.length * 22);
    } catch (e) {
        if (vDebug == 'yes') alert('showList: ' + e.description);
    }
}


// Traitement de l'evenement onactivate
function doActivate(){
    try {
        var vElt = event.srcElement;
        if (vElt.tagName == 'BODY') return;
        if (document.getElementById(vElt.tagName) == null) return;
        if (document.getElementById(vElt.tagName).getAttribute('csEdit') != 'true') return;
        if (vElt.innerText.charAt(0) == '[' && vElt.innerText.charAt(vElt.innerText.length - 1) == ']') {
            var vRng = document.body.createTextRange();
            vRng.findText(vElt.innerText);
            vRng.select();
        }
    } catch (e) {
        if (vDebug == 'yes') alert('doActivate: ' + e.description);
    }
}

// Traitement de l'evenement onmouseup
function doMouseUp(){
    try {
        var elt = event.srcElement;
        if (elt.tagName == 'IMG' && elt.csAction != undefined) {
            var vPar = getFirstXMLParent(elt);
            if (vElem == null) return;
            for (var i = 0; i < vPar.childNodes.length; i++) {
                var vNode = vPar.childNodes[i];
                if (vNode.scopeName != 'ecs') continue;
                if (elt.csAction == 'hide') {
                    vNode.csDisplay = vNode.style.display;
                    vNode.style.display = 'none';
                } else {
                    vNode.style.display = vNode.csDisplay;
                }
            }
            
            if (elt.csAction == 'hide') {
                elt.csAction = 'show';
                elt.src = 'images/port3.gif';
            } else {
                elt.csAction = 'hide';
                elt.src = 'images/port2.gif';
            }
            return;
        }
        
        doActivate();
    } catch (e) {
        if (vDebug == 'yes') alert('doMouseUp: ' + e.description);
    }
}

// Calculer le total des valeurs numeriques d'un type d'elements
function sum(vTag){
    try {
        var vElts = document.getElementsByTagName(vTag);
        var vNum = 0;
        for (var i = 0; i < vElts.length; i++) {
            if (vElts[i] == vSel) continue;
            var vStr = vElts[i].innerText;
            if (isNaN(vStr)) continue;
            vNum += new Number(vStr);
        }
        vSel.innerText = vNum;
    } catch (e) {
        if (vDebug == 'yes') alert('sum: ' + e.description);
    }
}

// Calculer la moyenne des valeurs numeriques d'un type d'elements
function avg(vTag){
    try {
        var vElts = document.getElementsByTagName(vTag);
        var vNum = 0;
        var vCtr = 0;
        for (var i = 0; i < vElts.length; i++) {
            if (vElts[i] == vSel) continue;
            var vStr = vElts[i].innerText;
            if (isNaN(vStr)) continue;
            vCtr++;
            vNum += new Number(vStr);
        }
        vSel.innerText = (vNum / vCtr);
    } catch (e) {
        if (vDebug == 'yes') alert('avg: ' + e.description);
    }
}


function fShowElts(obj){
    try {
        var vPar = getFirstXMLParent(vElem);
        if (vPar == null) return;
        vChildren = ',' + vPar.value + ',';
        for (var i = 1; i < obj.childNodes.length; i++) {
            if (obj.childNodes[i].nodeType != 1) continue;
            if (obj.childNodes[i].tagName != 'OPTION') continue;
            if (vChildren.indexOf(',' + obj.childNodes[i].value + ',') != -1) {
                obj.childNodes[i].disabled = false;
            } else {
                obj.childNodes[i].disabled = true;
            }
        }
    } catch (e) {
        if (vDebug == 'yes') alert('fShowElts: ' + e.description);
    }
}

// Selection d'un element
function fSelect(vRow){
    var vClone = null;
    if (!bInlineMode) {
        vClone = vSel.cloneNode(true);
        vClone.className = '';
        vSel.parentElement.insertBefore(vClone);
    }
    vSel.innerText = vRow.cells[2].innerText;
    var vTable = vRow.parentElement.parentElement;
    vSel.setAttribute('csDBName', vTable.getAttribute('csDBName'));
    vSel.setAttribute('csTableName', vTable.getAttribute('csTableName'));
    vSel.setAttribute('csKey', vRow.getAttribute('csKey'));
    vSel.setAttribute('csFieldName', vTable.getAttribute('csFieldName'));
    vSel.className = '';
    if (bInlineMode) {
        winList['WndDiv'].close();
        bInlineMode = false;
    } else {
        fSelectXmlElt(vClone);
    }
    if (typeof(doOnSelect) == 'function') doOnSelect();
    vModif = true;
}

// Cacher tous les menus
function hideAllMenus(){
    var vPreDiv = document.getElementById('prediv').style;
    var vLinkDiv = document.getElementById('linkdiv').style;
    var vMenuDiv = document.getElementById('menudiv').style;
    var vFields = document.getElementById('Fields').style;
    var vMsgDiv = document.getElementById('MsgDiv').style;
    var vBlock = false;
    
    if (vPreDiv.display == 'block' || vLinkDiv.display == 'block' || vMenuDiv.display == 'block' ||
    vFields.display == 'block' ||
    vMsgDiv.display == 'block') {
        vBlock = true;
    }
    
    vPreDiv.display = 'none';
    vLinkDiv.display = 'none';
    vMenuDiv.display = 'none';
    vFields.display = 'none';
    vMsgDiv.display = 'none';
    
    return vBlock;
}

// Afficher le <div> du menu
function showMenuDiv(vMenuDiv, vPosX){
    vMenuDiv.style.position = 'absolute';
    var x = 300;
    var y = 100;
    if (event != null) {
        x = event.x;
        y = event.y;
    }
    
    if (vPosX != null) x = vPosX;
    vMenuDiv.style.posLeft = x;
    vMenuDiv.style.posTop = y;
    vMenuDiv.style.display = 'block';
}

// Ouvrir un fichier
function openFile(){
    window.open('ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&AccessMode=open', '_blank', vWndProps);
}

// Enregistrer un fichier
function save(){
    if (vFilePath == '') {
        saveFile();
        return;
    }
    document.getElementById('csFileSave').value = vFilePath;
}

// Enregistrer un fichier
function saveFile(){
    window.open('ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&AccessMode=save', '_blank', vWndProps);
}

// Ouvrir un enregistrement
function doRecOpen(){
    if (vDBName == '' || vTableName == '') return;
    if (vRecKey == null || vRecKey == '' || vRecKey == 0) return;
    
    var vDB = vDBName;
    var vTN = document.body.getAttribute("csDBTable");
    var vFN = vFName;
    var vCmd = "Select " + vFN + " From " + vTN;
    if (vMode2 != 'ReturnXML') {
        vDB = vXmlDB;
        vTN = 'XMLCONTENT';
        vFN = 'XC_XML';
        vCmd = "Select XC_KEY as UKVALUE, XC_XML From XMLCONTENT Where XC_TABLENAME = '" + vTableName +
        "' And XC_TYPE = '" +
        document.forms.work.XC_TYPE.value +
        "' and XC_RECKEY = " +
        vRecKey;
        document.forms.work.csUKValue.value = vRecKey;
        document.forms.work.csUKValue.csUKValue = vRecKey;
        document.forms.work.XC_CONTENT.removeAttribute('csFieldName');
    } else {
        document.forms.work.XC_TYPE.removeAttribute('csFieldName');
        document.forms.work.XC_TABLENAME.removeAttribute('csFieldName');
        document.forms.work.XC_RECKEY.removeAttribute('csFieldName');
        document.forms.work.XC_FORMNAME.removeAttribute('csFieldName');
        document.forms.work.XC_CONTENT.removeAttribute('csFieldName');
        document.forms.work.csUKValue.value = vRecKey;
        document.forms.work.csUKValue.csUKValue = vRecKey;
        document.forms.work.XC_XML.csFieldName = vFN;
        document.body.csDBName = vDB;
        document.body.csTableName = vTN;
    }
    var xmlHttp = XmlHttp.create();
    
    var vRoot = document.body.getAttribute('csRoot');
    
    var vUrl = 'GetRecords?Template=xml/XMLField&DBName=' + vDB + '&TableName=' + vTN + '&rs=records&command=' + vCmd +
    '&Mode=update&XMLEdit=yes&Root=' +
    vRoot +
    '&FieldName=' +
    vFN;
    if (vTN != 'XMLCONTENT') vUrl += '&Keys=' + vRecKey;
    xmlHttp.open('POST', vUrl, false);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.send(null);
    var vStr = xmlHttp.responseText;
    if (vStr.substr(0, 1) == '#') {
        var p = vStr.indexOf('#', 1);
        if (p != -1) {
            vXCKey = vStr.substr(1, p - 1);
            rootdiv.innerHTML = vStr.substr(p + 1);
            if (vTN == 'XMLCONTENT') {
                document.forms.work.csUKValue.value = vXCKey;
                document.forms.work.csUKValue.csUKValue = vXCKey;
            }
        }
    } else {
        if (vTN == 'XMLCONTENT') {
            document.forms.work.csUKValue.value = '';
            document.forms.work.csUKValue.csUKValue = '';
            vMode = 'Insert';
        }
        rootdiv.innerHTML = vStr;
    }
    vOpenType = 'db';
}

// Ouvrir un fichier
function doFileOpen(){
    var vFName = document.getElementById('csFileOpen').value;
    if (vFName == '') return;
    
    vFilePath = vFName;
    var xmlHttp = XmlHttp.create();
    
    var vRoot = document.body.getAttribute('csRoot');
    var vUrl = 'OpenXml.dfl?Path=' + vFName + '&Root=' + vRoot;
    xmlHttp.open('POST', vUrl, false);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.send(null);
    var vStr = xmlHttp.responseText;
    rootdiv.innerHTML = vStr;
    vOpenType = 'fs';
}

// Enregistrer un fichier
function doFileSave(){
    var vFName = document.getElementById('csFileSave').value;
    if (vFName == '') return;
    
    window.status = 'Saving ...';
    vFilePath = vFName;
    doPrepContent();
    var xmlHttp = XmlHttp.create();
    var bAsync = false;
    
    var vUrl = 'SaveXml.dfl?Path=' + vFName;
    xmlHttp.open('POST', vUrl, bAsync);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.setRequestHeader('StreamPName', 'XmlString');
    var vXml = '<?xml version="1.0" encoding="ISO-8859-1"?>' + document.forms.work.XC_XML.value;
    xmlHttp.send(vXml);
    var vStr = xmlHttp.responseText;
    window.status = 'OK';
}

function fNew(){
    rootdiv.innerHTML = '';
}

// Montrer les attributs
function showAttrib(){
    var vElt = document.getElementById(vSel.tagName);
    if (vElt == null) return;
    var vStr = vElt.getAttribute('csAttrib');
    var vAtts = vStr.split(',');
    if (vAtts.length == 0) return;
    var vDiv = '<div><form id="attform">';
    for (var i = 0; i < vAtts.length; i++) {
        var vName = vAtts[i];
        var vAttElt = document.getElementById(vName);
        var vDesc = vName;
        var vCtrl = '';
        var vHtml = '<input id="' + vName + '" type="text" size="30" />';
        if (vAttElt != null) {
            vCtrl = vAttElt.getAttribute('csControl');
            if (vCtrl != null) {
                vDesc = vAttElt.getAttribute('csDesc');
                if (vCtrl.substr(0, 5) == 'list:') vHtml = getComboFromList(vName, vCtrl);
            }
        }
        vDiv += '<div><span style="width: 100">' + vDesc + '</span>' + vHtml + '</div>';
    }
    
    vDiv += '<p align="center"><input type="button" value="OK" onclick="fSetAttrib();" /></p>';
    vDiv += '</form></div>';
    var vWndDiv = document.getElementById('WndDiv').children[1];
    vWndDiv.innerHTML = vDiv;
    document.getElementById('TitleBar').innerText = "Attributes";
    
    for (var i = 0; i < vAtts.length; i++) {
        var vName = vAtts[i];
        var vValue = vSel.getAttribute(vName);
        if (vValue == null) vValue = '';
        document.forms.attform.elements(vName).value = vValue;
    }
    
    if (winList['WndDiv']) winList['WndDiv'].open();
}

// Montrer les attributs dans le pavé droit
function showAttributes(){
    var vElt = document.getElementById(vSel.tagName);
    if (vElt == null) return;
    var vStr = vElt.getAttribute('csAttrib');
    var vAtts = vStr.split(',');
    if (vAtts.length == 0) return;
    var vDiv = '<div unselectable="on"><form id="attform" unselectable="on">';
    for (var i = 0; i < vAtts.length; i++) {
        var vName = vAtts[i];
        var vAttElt = document.getElementById(vName);
        var vDesc = vName;
        var vCtrl = '';
        var vHtml = '<input id="' + vName + '" type="text" size="30" />';
        if (vAttElt != null) {
            vCtrl = vAttElt.getAttribute('csControl');
            if (vCtrl != null) {
                vDesc = vAttElt.getAttribute('csDesc');
                if (vCtrl.substr(0, 5) == 'list:') vHtml = getComboFromList(vName, vCtrl);
            }
        }
        vDiv += '<div><span style="width: 100">' + vDesc + '</span>' + vHtml + '</div>';
    }
    
    vDiv += '</form></div>';
    $("attributes").update(vDiv);
    
    for (var i = 0; i < vAtts.length; i++) {
        var vName = vAtts[i];
        var vValue = vSel.getAttribute(vName);
        if (vValue == null) vValue = '';
        var formElt = document.forms.attform.elements(vName);
        formElt.value = vValue;
        Event.observe(formElt, "propertychange", setAttributeValue);
    }
    
}

function setAttributeValue(event){
    var elt = Event.element(event);
    var attName = elt.id;
    vSel.setAttribute(attName, elt.value);
}


// Preparer un combobox a partir d'une liste
function getComboFromList(vName, vCtrl){
    var vHtml = '<input id="' + vName + '" type="text" size="30" />';
    var p = vCtrl.indexOf(':');
    if (p == -1) return vHtml;
    var vList = vCtrl.substr(p + 1);
    if (vList == null || vList == '') return vHtml;
    vHtml = '<select id="' + vName + '" unselectable="on">';
    vHtml += '<option value=""></option>';
    var vItems = vList.split(',');
    for (var i = 0; i < vItems.length; i++) {
        vHtml += '<option value="' + vItems[i] + '">' + vItems[i] + '</option>';
    }
    vHtml += '</select>';
    return vHtml;
}

// Renseigner un attribut
function fSetAttrib(){
    vForm = document.forms.attform;
    for (var i = 0; i < vForm.elements.length; i++) {
        var vElt = vForm.elements[i];
        if (vElt.id == undefined || vElt.id == '') continue;
        if (vElt.value == '') {
            vSel.removeAttribute(vElt.id);
        } else {
            vSel.setAttribute(vElt.id, vElt.value);
        }
    }
    winList['WndDiv'].close();
    document.getElementById('TitleBar').innerText = "LinkedData";
}

// Renseigner l'attribut Version
function fSetVersion(sVer){
    vSel.setAttribute('Version', sVer);
}

// Fonction TRIM efface les espaces avant et apr&egrave;s la chaine
function fTrim(arg){
    arg = arg.replace(/^[\s]+/g, "");
    arg = arg.replace(/[\s]+$/g, "");
    return arg;
}

function checkFields(vForm){
    for (var i = 0; i < vForm.elements.length; i++) {
        var vElt = vForm.elements[i];
        if (vElt.getAttribute('csFieldName') != undefined && vElt.getAttribute('csMandatory') == 'checked' && vElt.value == '') {
            alert(vEnterMandFields);
            return false;
        }
    }
    return true;
}

function doBeforeDeactivate(){
    try {
        var vElt = document.getElementById(event.srcElement.tagName);
        if (vElt == null) return;
        var vControl = vElt.getAttribute('csControl');
        if (vControl == null || vControl == undefined || vControl == '') return;
        if (vControl.substr(0, 5) == 'list:' && event.srcElement.innerText != '') {
            var vList = '/' + vControl.substr(5) + '/';
            if (vList.indexOf('/' + event.srcElement.innerText + '/') == -1) {
                event.returnValue = false;
                event.cancelBubble = true;
                alert(vListItemNotFound_ + event.srcElement.innerText);
                fSelectXmlElt(event.srcElement);
            }
        }
    } catch (e) {
        if (vDebug == 'yes') alert('doBeforeDeactivate: ' + e.description);
    }
}

function fInsAnchor(){
    try {
        if (vSel == null) return;
        var vStr = '';
        vStr = prompt(vAnchor_, vStr);
        var vTab = document.getElementsByTagName('ILELT');
        for (var i = 0; i < vTab.length; i++) {
            if (vTab[i].csAName != undefined && vTab[i].csAName == vStr) {
                alert(vAnchorAlreadyExists);
                return;
            }
        }
        alert('should not use this fct');
        vModif = true;
        vUndo.push(rootdiv.innerHTML);
        vRange = document.selection.createRange();
        vNewHtml = '<ecs:ILELT csAName="' + vStr + '">' +
        '<a name="' +
        vStr +
        '"><img src="icons/icon16/anchor.gif" alt="' +
        vStr +
        '">' +
        '</a></ecs:ILELT>';
        vRange.pasteHTML(vNewHtml);
    } catch (e) {
        alert('fInsAnchor: ' + e.description);
    }
}

function fSelectXmlElt(vElem){
    if (vElem == null) return;
    doPopAll();
    vSel = vElem;
    vSel.className = 'sel';
    vSelArray.push(vSel);
    
    if (vSel.tagName != 'DIV') {
        var vDesc = document.getElementById(vElem.tagName).csDesc;
        window.status = vXMLElement_ + vElem.tagName + " - " + vDesc;
    } else {
        window.status = vXMLElement_ + vElem.tagName;
    }
    
    //  Gestion de la mise en évidence de la barre droite des éléments "tool"
    while (vToolArray.length > 0) {
        var vElt = vToolArray.pop();
        vElt.style.borderRight = '1 solid window';
        vElt.csUsed = false;
    }
    
    vToolArray = null;
    vToolArray = new Array();
    var vElt = vSel;
    while (true) {
        var vOne = document.getElementById(vElt.tagName);
        if (vOne == null) break;
        if (vOne.getAttribute('csType') == 'tool') {
            vOne.style.borderRight = '3 solid blue';
            vOne.csUsed = true;
            vToolArray.push(vOne);
            vElt = vElt.parentElement;
        } else {
            break;
        }
    }
    
    // Affichage du bouton qui permet d'agir sur les attributs
    var vAttBut = document.getElementById('but-attrib');
    if (vAttBut != null) {
        vAttBut.filters.alpha.opacity = 30;
        vAttBut.disabled = true;
        var vXmlElt = document.getElementById(vSel.tagName);
        if (vXmlElt && vXmlElt.getAttribute('csAttrib')) {
            vAttBut.filters.alpha.opacity = 100;
            vAttBut.disabled = false;
            // Afficher les attributs automatiquement
            if (vAutoShowAtts != "no") {
                showAttributes();
            }
        } else {
        	$("attributes").update("");
        }
    }
    
}

///////////////////////////////////////////////////////////
// gredac functions ///////////////////////////////////////
///////////////////////////////////////////////////////////



function fSave(){
    try {
        if (typeof(doBeforeSave) == 'function') doBeforeSave();
        doPrepContent();
        if (document.getElementById('dtd').value != '') {
            var vStr = document.all.XC_XML.value;
            var vAll = document.getElementById('dtd').value + '\n' + vStr;
            xmlDoc.loadXML(vAll);
            if (xmlDoc.parseError.errorCode != 0) {
                var vMess = getMessage(vXmlValidationError, 'Reason=' + xmlDoc.parseError.reason + ';Line=' + xmlDoc.parseError.line) +
                getMessage(vClickOKOrEnterToSave, null) +
                '\n' +
                getMessage(vClickCancelOrEsc, null);
                if (!confirm(vMess)) {
                    var vNew = window.open('', '_blank');
                    vStr = vStr.replace(/\>\</g, '>\n<');
                    vNew.document.writeln('<textarea id="ta" rows="20" cols="80"></textarea>');
                    vNew.document.getElementById('ta').value = vStr;
                    vSaved = false;
                    vModif = true;
                    return;
                }
            }
        }
        
        vSaved = true;
        window.status = 'Saving ...';
        vModif = false;
        
        var vRKey = document.forms.work.XC_RECKEY;
        vRKey.value = vRecKey;
        if (vMode == 'ReturnXML' && vFName != '') {
            var vField = window.opener.document.getElementById(vFName);
            vField.innerText = document.all.XC_XML.value;
            vField.csChanged = 'true';
            vFHtml = window.opener.document.getElementById(vFName + '_html');
            vFHtml.innerHTML = rootdiv.innerHTML;
            vFHtml.csModif = 'true';
        }
        
        if (vOpenType == 'db') {
            if (vMode == 'Insert') {
                document.getElementById('Action').value = 'InsertData';
                sendData('InsertData');
            } else {
                document.getElementById('Action').value = 'UpdateData';
                sendData('UpdateData');
            }
        } else {
            doFileSave();
        }
        window.status = 'OK';
        if (typeof(doAfterSave) == 'function') doAfterSave();
    } catch (e) {
        alert(e.description);
    }
}

function doCheckModif(){
    var vMess = vWantToSaveChanges + '\n' + vClickOKOrEnterToSave + '\n' + vClickCancelOrEsc;
    if (vModif) {
        if (confirm(vMess)) fSave();
    }
    if (vFName == '' && vSaved) {
        opener.location.reload();
    }
}


function fDelete(){
    try {
        var vKey = document.getElementById('csUKValue').value;
        if (vKey == '') return;
        var vQuery = confirm(vConfirmDelete + '\n' + vConfirmCancel);
        if (vQuery == true) {
            window.open('Delete?DBName=' + vXmlDB + '&TableName=XMLCONTENT&Code=' + vKey +
            '&redirect=ShowPage?Template=AutoClose', '_self');
            if (vFName == '') {
                opener.location.reload();
            }
        }
    } catch (e) {
        alert(e.description);
    }
}

function tlbMouseOver(){
    if (event.srcElement.tagName == 'IMG' && event.srcElement.className == 'tlb') {
        event.srcElement.style.border = '1px solid silver';
    }
}

function tlbMouseOut(){
    if (event.srcElement.tagName == 'IMG' && event.srcElement.className == 'tlb') {
        event.srcElement.style.border = '1px solid #F0F0F0';
    }
}

function tlbMouseDown(){
    hideAllMenus();
    if (event.srcElement.tagName == 'IMG' && event.srcElement.className == 'tlb') {
        event.srcElement.style.border = '1px solid black';
    }
}

function tlbMouseUp(){
    if (event.srcElement.tagName == 'IMG' && event.srcElement.className == 'tlb') {
        event.srcElement.style.border = '1px solid silver';
    }
}


function getMessage(vMsgVar, vParams){
    var vStr = vMsgVar;
    if (vParams != null) {
        var vArr = vParams.split(';');
        for (var i = 0; i < vArr.length; i++) {
            var vPar = vArr[i];
            var p = vPar.indexOf('=');
            if (p == -1) continue;
            var vName = vPar.substr(0, p);
            var vValue = vPar.substr(p + 1);
            vStr = vStr.replace('${' + vName + '}', vValue);
        }
    }
    return vStr;
}

function preview() {
    doPrepContent();
    $("preview-filter").value = $F("filters");
    $("preview-xml").value = document.forms.work.XC_XML.value;
    $("preview-form").submit();
}
