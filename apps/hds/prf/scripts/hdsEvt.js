//////////////////////////////
// "Evenements" hds_gInsert //
//////////////////////////////
function beforeInsert(documentObj, xmlData) {
// Acces direct a la donnee xmlData
// documentObj.forms.send.xmldata.value;
}
function afterInsert(documentObj, xmlRet) {
// Acces direct au redirect
// documentObj.forms.send.redirect.value;
}

//////////////////////////////
// "Evenements" hds_gUpdate //
//////////////////////////////
function beforeDuplicate(documentObj, xmlData) {
// Acces direct a la donnee xmlData
// documentObj.forms.send.xmldata.value;
}
function afterDuplicate(documentObj, xmlRet) {
// Acces direct au redirect
// documentObj.forms.send.redirect.value;
}
function beforeUpdate(documentObj, xmlData) {
// Acces direct a la donnee xmlData
// documentObj.forms.send.xmldata.value;
}
function afterUpdate(documentObj, xmlRet) {
// Acces direct au redirect
// documentObj.forms.send.redirect.value;
}

//////////////////////////////
// "Evenements" hds_gRecord //
//////////////////////////////
function beforeDisplay(documentObj) {
// Accès aux contrôles TextArea, TextBox, Input, ....
//documentObj.getElementsByTagName('TEXTAREA');
}
function afterDisplay(documentObj) {
// Accès aux contrôles TextArea, TextBox, Input, ....
//documentObj.getElementsByTagName('TEXTAREA');
}

///////////////////////////
// "Evenements" TreeRoot //
///////////////////////////
function beforeDetachObj(sObjName,lNodeId,sObjectURI,lLinkID,sPrfURI) {
}
function afterDetachObj(sObjName,lNodeId,sObjectURI,lLinkID,sPrfURI,bRet) {
}

////////////////////////////
// "Evenements" hdsIdent //
////////////////////////////
function beforeDeleteObj(sObjectURI) {
}
function afterDeleteObj(sObjectURI,xmlRet) {
}

