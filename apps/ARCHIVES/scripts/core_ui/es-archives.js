/*<!-- version : $Revision$  --> */

/* ------------------------------------------- */
/*  variables et constantes                    */
/* ------------------------------------------- */
var strSepField = "\037";
var strSepValue = ":";
var CONST_TYPE_DOSSIER = "1";
var CONST_TYPE_DOCUMENT = "2";
var strReplacePlus = "±";  //Alt + 0177


/* ------------------------------------------------- */
/* Fonctions de gestion creation modif suppression   */
/* ------------------------------------------------- */
function fMakeFields(ObjForm, ObjField) {
  var strReturn = "";
  for (var i = 0; i < ObjForm.elements.length; i++) {
    var elt = ObjForm.elements[i];

    if (elt.getAttribute('csFieldName') != undefined &&  (elt.value != '' )) {
      strReturn += elt.getAttribute('csFieldName') + strSepValue + elt.value + strSepField;
    }
  }
  ObjField.value = strReturn ;
}

function fTest(ObjForm, ObjField){
  fMakeFields(ObjForm, ObjField);
  alert(ObjField.value)
}


function showRecInfos(vurl){
//	 var docSet = getDocSet();
//    docSet.setAutoView(false);
    if (VM) {
      VM.setView(VM.VIEW_PREVIEWDOCS);
    }
	window.open(vurl,"frmDoc");
 }


function fJournalElem(Type, Key){
  var strUrl =  "GetRecords?Template=apps/ARCHIVES/Templates/core_ui/RM/traceElem" ;
  strUrl += "&Type=" + Type;
  strUrl += "&Key=" + Key;

  showRecInfos(strUrl);
}


function fJournalDate( user, laDate){
  var strUrl =  "GetRecords?Template=apps/ARCHIVES/Templates/core_ui/RM/traceDate" ;
  strUrl += "&Date=" + laDate;
  strUrl += "&User=" + user;
  showRecInfos(strUrl);
}


function fJournalSession( user, session, laDate){
  var strUrl =  "GetRecords?Template=apps/ARCHIVES/Templates/core_ui/RM/traceSession" ;
  strUrl += "&Date=" + laDate;
  strUrl += "&User=" + user;
  strUrl += "&Session=" + session;
  showRecInfos(strUrl);
}




function fViewBoiteInfos(Obj, strTarget, strDBName, strTableName){
// Utilisation :
// Obj         : Object html type SELECT dont l'attribut value est la cle de la Boite
// strTarget   : string nom de l'iframe cible
// strDBName     : DBName string
// strTableName  : TableName string

  // refresh iframe DossiersDeLaBoite
  if (Obj.value == "") {
	      var wnd = window.open("ShowPage?Template=/apps/ARCHIVES/Templates/core_ui/blank&UseFM=yes", strTarget, null, true);
  }
  else {
	      var wnd = window.open("GetRecords?useFM=yes&Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_DossiersDeLaBoite.htm&DBName=" + strDBName + "&TableName=" + strTableName + "&BT_KEY=" + Obj.value, strTarget, null, true);
  }

  // refresh iframe DocumentsDuDossier
		  wnd = window.open("ShowPage?Template=/apps/ARCHIVES/Templates/core_ui/blank&UseFM=yes" ,"DocumentsDuDossier", null, true);

  // refresh du cadre des infos du Dossier.
  document.getElementById('Desc_DOSSIER').style.display = "none";
}


function fArchivesAPI(strAction, strDBName, strTableName, strChamps, strAutres){
  if (strAction && strAction != ""){
    var strCmd = "Action=" + strAction ;
    if (strDBName && strDBName != ""){
      strCmd += "&DBName=" + strDBName ;
    }
    if (strTableName && strTableName != ""){
      strCmd += "&TableName=" + strTableName ;
    }
    if (strChamps && strChamps != ""){
      strCmd += getParamChamps(strChamps) ;
    }
    return fXmlHttp("Archives", strCmd, "xml");
  }
}



function fManageArchives(ObjDocument, strParentCle, strDBName, strTableName, strOperation, strParent, strChild){
  var strChamps = "&" + strChild + "=";
  if (ObjDocument){
    var Objs = ObjDocument.getElementsByTagName('input');
    for (var i = 0; i < Objs.length; i++) {
      var Obj = Objs[i];
      if (Obj.type == 'checkbox') {
        var strFieldName = Obj.getAttribute('csFieldName');
        if(Obj.checked ==  true){
          var strValue = Obj.getAttribute('csValue');
          strChamps += strValue + ",";
        }
      }
    }
  }
  var strCmd = "&Action=" + strOperation;
  strCmd += strChamps + "&" + strParent + "=" + strParentCle
  var sRet = fXmlHttp("Archives", strCmd, "text");
  return sRet;
}

// ----- asso Boites / Dossiers -----
function fBoiteAttacheDocs(ObjDocument, strBoiteCle, strDBName, strTableName){
  var sRet = fManageArchives(ObjDocument, strBoiteCle, strDBName, strTableName, "DescBoiteAttacheDocuments", "BoiteCle", "DocsCles"); //OK
  // refresh iframe Dossiers ( ==> DossiersDeLaBoite )
  var loc = findFrame("Dossiers").location;

      var wnd = window.open( loc,"Dossiers", null, true);
}

function fBoiteDetacheDocs(ObjDocument, strBoiteCle, strDBName, strTableName){
  var sRet = fManageArchives(ObjDocument, strBoiteCle, strDBName, strTableName, "DescBoitesDetacheDocuments", "BoiteCle", "DocsCles"); //OK
  // refresh iframe Dossiers ( ==> DossiersDeLaBoite )
  var loc = findFrame("Dossiers").location;
      var wnd = window.open( loc,"Dossiers", null, true);
}

// ----- asso Dossiers / Documents -----
function fDocAttacheEnfants(ObjDocument, strParentCle, strDBName, strTableName){
  var sRet = fManageArchives(ObjDocument, strParentCle, strDBName, strTableName, "DescDocAttacheEnfants", "DocCle", "DocsClesEnfants"); //OK
  // refresh iframe Documents ( ==> DocumentsDuDossier )
      var wnd = window.open( window.Documents.location + "" ,"Documents", null, true);
}

function fDocDetacheEnfants(ObjDocument, strParentCle, strDBName, strTableName){
  var sRet = fManageArchives(ObjDocument, strParentCle, strDBName, strTableName, "DescDocsDetacheFromParent", "DocsClesEnfants", "DocsCles"); //OK
  // refresh iframe Documents ( ==> DocumentsDuDossier )
      var wnd = window.open( window.Documents.location + "" ,"Documents", null, true);
}

// ----- asso Versements / Boites -----
function fVerseAttacheBoites(ObjDocument, strVerseCle, strDBName, strTableName){
  var sRet = fManageArchives(ObjDocument, strVerseCle, strDBName, strTableName, "DescVersementAttacheBoites", "VersementCle", "BoitesCles"); //
  // refresh iframe Boites ( ==> BoitesDuVerse )
  var loc = findFrame('Boites').location;
      var wnd = window.open( loc,"Boites", null, true);
}

function fVerseDetacheBoites(ObjDocument, strVerseCle, strDBName, strTableName){
  var sRet = fManageArchives(ObjDocument, strVerseCle, strDBName, strTableName, "DescVersementsDetacheBoites", "VersementCle", "BoitesCles"); //
  // refresh iframe Boites ( ==> BoitesDuVerse )
  var loc = findFrame('Boites').location;
      var wnd = window.open( loc,"Boites", null, true);
}
// ----- A tester ! -----



/* ---------------------------------------------------- */
/* Fonctions d'affichage Boites / Dossiers / Documents  */
/* ---------------------------------------------------- */


function fSelectBoite(Obj, ObjDocument, strDBName, strTableName){
// Utilisation :
// Obj           : Object devant contenir un attribut csValue et id pour pouvoir etre identifier
// ObjDocument   : Object document devant contenir un element 'BOITE'
// strDBName     : DBName string
// strTableName  : TableName string

  var strBT_KEY = Obj.getAttribute('csValue');
  ObjDocument.getElementById('BOITE').value = strBT_KEY; //Obj.getAttribute('csValue');

  // Affichage des infos du Dossier.
  ObjDocument.getElementById('Desc_BOITE').innerHTML = document.getElementById('Infos_BOITE_' + strBT_KEY).innerHTML;
  ObjDocument.getElementById('Desc_BOITE').style.display = "block";

}

function fSelectDossiers(Obj, ObjDocument, strDBName, strTableName){
// Utilisation :
// Obj           : Object devant contenir un attribut csValue et id pour pouvoir etre identifier
// ObjDocument   : Object document devant contenir un element 'DOCUMENT'
// strDBName     : DBName string
// strTableName  : TableName string
  var strDOC_DC_KEY = Obj.getAttribute('csValue');
  ObjDocument.getElementById('DOCUMENT').value = strDOC_DC_KEY; //Obj.getAttribute('csValue');

  // Affichage des infos du Dossier.
  ObjDocument.getElementById('Desc_DOSSIER').innerHTML = document.getElementById('Infos_DOSSIER_' + strDOC_DC_KEY).innerHTML;
  ObjDocument.getElementById('Desc_DOSSIER').style.display = "block";
  // refresh iframe DocumentsDuDossier
  var wnd = window.open("GetRecords?useFM=yes&Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_DocumentsDuDossier.htm&DBName=" + strDBName + "&TableName=" + strTableName + "&DOC_DC_KEY=" + strDOC_DC_KEY, "DocumentsDuDossier", null, true);

  ObjDocument.getElementById("btDUp").style.display = "inline";
  ObjDocument.getElementById("btDDown").style.display = "inline";

}


function fFilterView(strTypeDoc, strKey, strType, strDBName, strNature){
// Utilisation :
// strTypeDoc   : "Dossiers" / "Documents" / "Boites" [target du open]
// strKey       : strKey cle(s) du filtre (string)
// strDBName    : strDBName nom de la base(string)
// strType      : strType U : Filtre sur User , S : Filtre sur Service (string)
// strNature    : Filtre sur la Nature des documents ou dossiers ('ARCHIVES','PRE-ARCHIVES','SANCTUAIRE')

  var strFilter = "";

  if(strType == "U"){
    strFilter = "&UserFilter=" + strKey;
  }
  if(strType == "S"){
    strFilter = "&ServiceFilter=" + strKey;
  }

  if(strNature != ""){
    strNature = "&Nature=" + strNature;
  }

  if(strTypeDoc == "Boites"){
    strUrl = "GetRecords?Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_Boites.htm&DBName=" + strDBName + strFilter + strNature;
  }
  if(strTypeDoc == "Dossiers"){
    strUrl = "GetRecords?Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_Dossiers.htm&DBName=" + strDBName + strFilter + strNature;
    // refresh iframe DocumentsDuDossier
   var wndI = window.open("ShowPage?UseFM=yes&Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_DocumentsDuDossier.htm", "DocumentsDuDossier", null, true);

    // refresh infos Dossier
    window.parent.document.getElementById('Desc_DOSSIER').innerHTML = "";
    window.parent.document.getElementById('Desc_DOSSIER').style.display = "none";
  }
  if(strTypeDoc == "Documents"){
    strUrl = "GetRecords?Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_Documents.htm&DBName=" + strDBName + strFilter + strNature;
  }
  var wnd = window.open(strUrl, strTypeDoc, null, true);
}

function fOrderAsc(ObjDoc, strWhere){
  fOrder(ObjDoc, strWhere, "ASC");
}

function fOrderDesc(ObjDoc, strWhere){
  fOrder(ObjDoc, strWhere, "DESC");
}

function fOrder(ObjDoc, strWhere, strOrder){
  var strUrl = ObjDoc.location.search;
  strUrl = ObjDoc.location.search.substr(1);

  strUrl = replaceUrlParam(strUrl, "OrderBy", strWhere);
  strUrl = replaceUrlParam(strUrl, "SortType", strOrder);

  strNewUrl = ObjDoc.location.pathname + "?" + strUrl;


  var wnd = window.open(strNewUrl, "_self", null, true);
}

function fSelectDefault(Obj, strValue, strDBName, typObj){
  if(Obj){
    for (var i = 0; i < Obj.length; i++) {
      var elt = Obj[i];
      if( elt.value == strValue){
        elt.selected = true;
        fViewDesc(Obj, typObj);
        if( typObj == "BOITE" ){
          fSelectBoite(Obj, 'DossiersDeLaBoite', strDBName, '');
        }else if( typObj == "VERSEMENT" ){
          fSelectVerse(Obj, 'BoitesDuVerse', strDBName, '');
        }
      }
    }
  }
}

function fSelectDocs(Obj){
}

function fViewRecord(strKey, strDBName, strDBTable, strTableName, strIndicator, strFieldList){
  var strUrl = "GetRecords?";
  strUrl += "Code=" + strKey;
  strUrl += "&Template=Records/gRecord.htm&DBName=" + strDBName;
  strUrl += "&IsUKFieldAlpha=false";
  strUrl += "&Action=this";
  strUrl += "&AlphaKey=no";
  strUrl += "&DBName=" + strDBName;
  strUrl += "&DBTable=" + strDBTable;
  strUrl += "&TableName=" + strTableName;
  strUrl += "&Indicator=" + strIndicator;
  strUrl += "&FieldList=" + strFieldList;
  strUrl += "&NoToolBar=yes" ;
  wnd = window.open(strUrl, "_View", "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=600, height=500, left=100, top=50");
  wnd.focus();
}



function fSelectVerse(Obj, ObjDocument, strDBName, strTableName){
// Utilisation :
// Obj         : Object html type SELECT dont l'attribut value est la cle de la Boite
// strTarget   : string nom de l'iframe cible
// strDBName     : DBName string
// strTableName  : TableName string
  // refresh iframe BoiteDuVersement

  if ( Obj.value != "") {
  	  var wnd = window.open("GetRecords?useFM=yes&Template=/apps/ARCHIVES/Templates/core_ui/asso_ifr_BoitesDuVerse.htm&DBName=" + strDBName + "&TableName=" + strTableName + "&VE_KEY=" + Obj.value, "BoitesDuVerse", null, true);
  }
  else {
      var wnd = window.open("ShowPage?Template=/apps/ARCHIVES/Templates/core_ui/blank&UseFM=yes", "BoitesDuVerse", null, true);
  }

  // refresh du cadre des infos du Boite.
  document.getElementById('Desc_BOITE').style.display = "none";
}


/* ---------------------------------- */
/* Fonctions de gestion d'affichage   */
/* ---------------------------------- */
var frmActionHeight = 0;
var frmTlbHeight = 85;

function fViewDesc(Obj, TypObj){
// Utilisation :
// Obj : Object html type SELECT
  var ObjDivDesc = document.getElementById('div_' + TypObj + '_' + Obj.value);
  var ObjDivs = document.getElementsByTagName('div');
  for (var i = 0; i < ObjDivs.length; i++) {
    var ObjDiv = ObjDivs[i];
    if (ObjDiv && ObjDiv.getAttribute('csDescView') == 'true') {
      ObjDiv.style.display = "none";
    }
  }
  if(ObjDivDesc){
    ObjDivDesc.style.display = "block";
  }
}

function HideShowFrame(){
   var frm = parent.document.getElementById('frmset');
  if( frm){
      var cur = '11,*,'+frmActionHeight +',85,0';
  	if (frmTlbHeight == 85){
      frmTlbHeight = 11;
      document.getElementById('imgHideShow').src = "apps/ARCHIVES/images/frames/frame_show.gif";
    }else{
      frmTlbHeight = 85;
      document.getElementById('imgHideShow').src = "apps/ARCHIVES/images/frames/frame_hide.gif";
    }
    cur = '11,*,'+frmActionHeight +','+frmTlbHeight +',0';
    frm.rows = cur;
  }
}

var windowAction = null;

function checkAddSecurityToken() {
    if (!window.__ESSecurity){
        window.__ESSecurity = {};
    }
    if (!window.__ESSecurity.addSecurityToken) {
        window.__ESSecurity.addSecurityToken = donothing;
    }
  }

  function donothing(url) {
     return url;
  }
function showAction( vUrl) {
  if (vUrl) {
//      var wdw = window.parent.document.getElementById('frmIdents_container');
//      var wdw = window.parent.document.getElementById('recordView');
    if(VM){
        VM.setView(VM.VIEW_NOPREVIEW);
        VM.setView(VM.VIEW_PREVIEWRECORD);
    }
    var wdw = findFrame('recordView');
    if( wdw ) {
        checkAddSecurityToken();
      // Nous sommes dans le frameset Ident standard
       wdw.location = window.__ESSecurity.addSecurityToken(vUrl);
    }else{
      windowAction = window.open(vUrl,'_blank');
    }

  }
}

function hideAction() {
    var viewtlb = findFrame('tlb');
        var vm = viewtlb.getViewManager();
        vm.setView(vm.VIEW_NOPREVIEW);
}

/*
function showAction( vUrl) {
var DOC = parent.parent.parent.parent.parent.document;
var frmset = DOC.getElementById('frmset');
  if (vUrl) {
      window.open(vUrl,'recordView');
  }
}


function hideAction() {
var DOC = parent.parent.parent.parent.parent.document;
var frmset = DOC.getElementById('frmset');
      window.open('ShowPage?Template=/apps/ARCHIVES/Templates/core_ui/blank.htm','recordView');
}
*/

/* HCL --------- d */
function replaceUrlParam(strUrl, param, value){
//La fonction renplace un parametre dans une url
  var p0 = 0;
  var p1 = 0;
  var p2 = 0;
  var sRet = "";
  var sNewUrl = "";
  if (strUrl){
    p1 = strUrl.indexOf(param);
    if (p1 >= 0) {
      p0 = p1 ;
      p1 = p1 + param.length + 1;
      p2 = strUrl.indexOf('&', p1);
      if (p2 < 0) {
        sRet = strUrl.substr(p1);
        sNewUrl = strUrl.substr(0,p0) + param + "=" + value;
      } else {//param non trouve dans strUrl
        sRet = strUrl.substr(p1, p2 - p1);
        sNewUrl = strUrl.substr(0,p0) + param + "=" + value + strUrl.substr(p1+sRet.length,p2);
      }
    }else{//param non trouve -> ajout a la fin de strUrl
      sNewUrl = strUrl + "&" + param + "=" + value;
    }
  }
  return sNewUrl;
}
/* HCL --------- f */

function findFrameRec(parentFrame, frameName)
{
   if ( parentFrame )
   {
      if ( parentFrame.frames )
      {
         if ( parentFrame.frames[frameName] )
         {
            return parentFrame.frames[frameName];
         }
         else
         {
            for (var i=0; i<parentFrame.frames.length; i++)
            {
               var frame = findFrameRec(parentFrame.frames[i], frameName);
               if ( frame ) { return frame; }
            }
         }
      }
   }
   return null;
}

// recherche une frame par son nom
function findFrame(fn)
{
   // cherche d'abord dans tous les enfants du parent
   var ret = findFrameRec(parent, fn);

   // si ne trouve pas, recherche &agrave; partir de top
   if ( ! ret )
   {
      ret = findFrameRec(top, fn);
   }
   // si ne trouve pas, recherche &agrave; partir d'opener
   if ( ! ret )
   {
      ret = findFrameRec(opener, fn);
   }
   return ret;
}


function openPopup( vurl, idfr, W, H, L, T){
	W = "800";
	H = "500";
    var s = "directories=no, location=no, resizable=yes, menubar=no,scrollbars=yes,status=no,toolbar=no,";
    s += "width=" + W + ",height=" + H + ", left=" + L + ", top=" + T;

    NFW = window.open( vurl, idfr, s);
    NFW.focus();

    return NFW;
}


function setArchivesToolBar( valu) {
  if ("${sd.archUseESGenericTemplate}" == "yes") {
	var DOC = parent.parent.parent.parent.parent.document;
	  var frmView = DOC.getElementById('frmtlb');

	  if (frmView) {
	    frmView.rows= valu;
	  }
  }
}


function openToolbar( vurl, nameTarget, vari1, vari2){
/*
  var dest = 'tlb';
  if ("${sd.archUseESGenericTemplate}" == "yes") {
    dest = 'Arch_tlb';
  }
    var tlb = window.open( vurl, dest, null, true);

  return tlb;
*/
}

function openToolbarIdent( vurl, nameTarget, vari1, vari2){
/*
  var dest = 'tlb';
  if ("${sd.archUseESGenericTemplate}" == "yes") {
    dest = 'Arch_tlbIdent';
  }
    var tlb = window.open( vurl, dest, null, true);

  return tlb;
*/
}


function getRecordDocument(){
  var frm = findFrame('recordView');
  if (frm == null) {
      frm = findFrame('content');
  }
  return frm.document;
}


function getIdentSelectedKeys(){
  var keys = "";
  var doc2 = findFrame("gIdent");
  if (doc2) {
  // si il y a un frameset standard
    var recordSet = doc2.getRecordSet();
    var selectedCount = recordSet.getSelectedCount();
    if (selectedCount) {
        keys = recordSet.getSelectedKeys();
    }
  }
  else {
  // sinon on le gident ou derive est dans content
    var frm = findFrame('content');
    keys = getSelectedKeys(frm.document);
  }

  return keys;
}


/*
function getTlbRecordsObj() {
  var frmTlbRecords = findFrame('tlb');
  return frmTlbRecords;
}


function getRecordObj() {
  var record = null;
  var frmTlb = getTlbRecordsObj();
  if (frmTlb) {
    try {
      record = frmTlb.getRecord();
    }
    catch (e) {}
  }
  return record;
}
*/

function getTlbRecordsObj() {
  var frmTlbRecords = findFrame('tlb');

  return frmTlbRecords;
}

function getInsertRecordsObj() {
  var frmInsertRecords = findFrame('recordView');

  return frmInsertRecords;
}

function getUpdateRecordsObj() {
  var frmUpdateRecords = findFrame('recordView');

  return frmUpdateRecords;
}


function getRecordObj() {
  var record = null;
  var frmTlb = getUpdateRecordsObj();

  if (frmTlb == null) {
          frmTlb = getInsertRecordsObj();
  }
  if (frmTlb) {
    try {
      record = frmTlb.getRecord();
    }
    catch (e) {
      }
  }
  return record;
}




function showRecord( mode, strDBName, strDbTable, strTableName, key, forcekey ) {
    var rec;
    if (getRecord() && !forcekey) {
        rec = getRecord();
    }
    else {
        var rec = new Record();
        rec.dbName = strDBName;
        rec.tableName = strTableName;
        rec.dbTable = strDbTable;
        rec.key = key;
        rec.setMode( mode );
    }

    if (findFrame( "gIdent" )) {
        findFrame( "gIdent" ).record_show( rec, mode, null );
    }
    if (findFrame( "frmInsert_container" )) {
        var loc = findFrame( "frmInsert_container" );
        findFrame( "frmInsert_container" ).record_show( rec, mode, loc );
    }
}





  function  getModifiedKey( recordObj) {
    var key = "";
    if ( recordObj.getMode() == Record.MODE_UPDATE) {
      key =  recordObj.getCleanKey();
    }
    return key;
  }


  function  getModifiedData( recordObj, valSep, fldSep) {
	    var datas='';
	    var fields;
	    if (recordObj.getMode() == Record.MODE_UPDATE) {
	      key =  recordObj.getCleanKey();
	      fields =  recordObj.getModifiedFields(true);
	    }
	    else {
	      fields =  recordObj.getNonEmptyFields(true);
	    }

	    for (var i=0; i<fields.length; i++) {
	        var field =  fields[i];
	        var val = encodeURIComponent(field.getXMLValue());
	        datas+= field.getName() + valSep + val + fldSep;
	    }
	    return datas;
  }

  function copyRealToInitialValue( recordObj ) {
      var fields = recordObj.getModifiedFields();
      for (var i=0; i<fields.length; i++) {
          var field = fields[i];
          field.initialValue = field.getRealValue();
      }
  }


//* -------------------------------------------------- *//
//* Verification de la longeur des champs Textarea ----*//
//* -------------------------------------------------- *//
function verifySize(doc, objName){
  var obj = doc.getElementById(objName);
  if(obj.getAttribute('csFieldName') != null){
    if(obj.getAttribute('csFieldName') != ""){
      if(obj.getAttribute('maxlength') != null){
        if(obj.getAttribute('maxlength') != "" ){
          var maxLen  = obj.getAttribute('maxlength') ;
          var cursize = obj.size ;
          var curLen  = obj.value.length;
          if(curLen > maxLen){
            alert("${tr.TooManyCharactersIn} " + obj.id);
            return "Error";
          }
        }
      }
    }
  }
  return "";
}

function verifySizes(doc){
  var vTA = doc.getElementsByTagName('TEXTAREA');
  for (var i = 0; i < vTA.length; i++) {
    if(verifySize(doc, vTA[i].id) != ""){
      return "Error";
      break;
    }
  }
  return "";
}

function getParamChamps(strExp){
  return "&Champs=" + fExpPlus(strExp);
}

function fExpPlus(strExp){
	strExp = strExp.replace(new RegExp("%5B", "g"), "[");
	strExp = strExp.replace(new RegExp("%5D", "g"), "]");
  return fExpReplaceAll(strExp,"+", strReplacePlus);
}

function fExpReplaceAll(strExp, strReplaceFrom, strReplaceTo){
  re = new RegExp("["+strReplaceFrom+"]", "g");
  var strExp = strExp.replace(re, strReplaceTo);
  return strExp;
}
//* -------------------------------------------------- *//


function reOpenWithExcel( document){
  var strUrl = document.location;
  strUrl += "&ContentType=application/vnd.ms-excel&fileType=document.xls";

  var wnd = window.open(strUrl, "_excel");
}


//* -------------------------------------------------- *//
if (!String.prototype.trim) {
	String.prototype.trim = function() {
	    return this.replace(/^\s+|\s+$/g, "");
	};
}
