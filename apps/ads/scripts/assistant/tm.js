document.write("<script type=\"text/javascript\" src=\"scripts/assistants/Assistants.js\"></script>");

/* ------------------------------------------------------- */
/* <!-- Template : ${Template} --> */
/* <!-- Version : $Revision$ --> */

function initRS(){
  RS = new RecordSet('RS1');
}


function initTM(){
  var vSysDBName = '${sd.dPortalDBName}';
  var Doc = window.parent.frames['saisie'].document;

  // register keyhandler event
  Doc.onkeypress = keyHandler;
  
  //Set Focus on Search Field 
  Doc.forms['work'].crit.focus();
}


function keyHandler(e) { //capture de l'evenement Touche Entree
  var curBrowser = navigator.appName;
  var Key; 
  if (document.forms.work.crit.value != ""){
    if (curBrowser.indexOf("Netscape")!=-1) {
      Key = e.which;
    }else if(curBrowser.indexOf("Microsoft")!=-1){
      Key = window.event.keyCode;
    }
    if(Key == 13){
        fSearchGo();
    }
  }
} 






/* ------------------------------------------------------- */
//fonctions de recherche

function fSearchGo(bRefesh) {
  if(fSearch()){
    sendSpec(bRefesh);
  }
}

function fSearch(){ //Verification terme de recherche non vide
  var retVal = true;
  var docRech = window.parent.frames['saisie'].document;
  if (docRech.getElementById('crit').value == ""){
    alert("${tr.YouMustEnterAtLeastOneSearchCriteria}");
    retVal = false
  }
  //Verification terme de recherche valide ('&',  '<',  '\' posent probleme avec le dataflow )
  var test = docRech.getElementById('crit').value;
  test = fTrim(test);
  if((test.indexOf('&') >= 0) || (test.indexOf('<') >= 0) || (test.indexOf('\\')>= 0) || (test.indexOf('/') >= 0) ){
    alert("${tr.YouHaveEnteredABadSearchCriteria}");
    retVal = false;
  }
  docRech.getElementById('crit').focus();
  return retVal;
}


function sendSpec(bRefesh) { //Recherche selon le mode
  var Doc         = window.parent.frames['saisie'].document;
  var t           = Doc.getElementById('crit').value;
  var vSearchMode = Doc.getElementById('SearchMode').value;
  var vMicroTM    = Doc.getElementById('MicroTM').value;
  var vRefesh     = false;
  if (bRefesh == null ){
    bRefesh = false;
  }
   
    //******************** Recherche SQL ********************//
  if (vSearchMode == 'sql') {
    t = t.replace(/'/g, "\'\'"); // pour les termes contenant des apostrophes
    Doc.forms.sqlForm.terme.value = t;
    if(t.indexOf('%') == -1) t += '%';
    Doc.forms.sqlForm.Query.value  = t;
    Doc.forms.sqlForm.UserQuery.value = Doc.getElementById('crit').value;
    if (vMicroTM.indexOf("''") < 0){
      Doc.getElementById('MicroTM').value = vMicroTM;
    }
        Doc.forms.sqlForm.submit();
    return;
    }

    //******************** Recherche FullText ********************//
  if (vSearchMode == 'ft') {
    if(t == "*" || (t.indexOf('*') == 0 && t.length > 1)){
        alert("${tr.InvalidQuerySyntax}");
    }else{
      var vQuery = "(T${se.language1}:" + t + ")";
      if (vMicroTM != ""){
        vQuery = vQuery + " AND (MICROTM:" + vMicroTM + ")";
      }
//      vQuery = vQuery.replace(/'/, ''); // pour les termes contenant des apostrophes
//      vQuery = vQuery.replace(/"/g, ';');

      t = t.replace(/'/g, "\'\'"); // pour les termes contenant des apostrophes
      Doc.forms.ftForm.terme.value = t;
    
      Doc.forms.ftForm.Query.value  = vQuery;
      Doc.forms.ftForm.UserQuery.value = Doc.getElementById('crit').value;
      if (bRefesh == true ){
          Doc.forms.ftForm.FTStatus.value = "INWORK";
      }else{
          Doc.forms.ftForm.FTStatus.value = "";
      }
      Doc.forms.ftForm.submit();
      return;    
    }
  }
  
    //******************** Recherche NLP ********************//
  if (vSearchMode == 'nat') {
    Doc.forms.natForm.Query.value = Doc.getElementById('crit').value;
    Doc.forms.natForm.submit();
    return;  
  }

}


function fViewCandidat(){ //Recherche des termes candidiats
  var Doc = window.parent.frames['saisie'].document;
  var strMicroTM     = Doc.forms['sqlForm'].MicroTM.value;
  var strDBName      = Doc.forms['sqlForm'].DBName.value;
  var strlan         = Doc.forms['sqlForm'].lan.value;
  var strMulti       = Doc.forms['sqlForm'].Multi.value;
  var strReturnField = Doc.forms['sqlForm'].ReturnField.value;
  var strSrcFields   = Doc.forms['sqlForm'].SrcFields.value;
  var strdestTableName   = Doc.forms['sqlForm'].destTableName.value;
  var url = "GetRecords?Template=apps/ads/templates/assistant/resultatTMcand";
  url    += "&MicroTM=" + strMicroTM;
  url    += "&lan=" + strlan;
  url    += "&DBName=" + strDBName;
  url    += "&Multi=" + strMulti;
  url    += "&ReturnField=" + strReturnField;
  url    += "&SrcFields=" + strSrcFields;
  url    += "&destTableName=" + strdestTableName;
  var windCand = window.open(url , "resultat", null);
}

function fViewMasterDesc(){ //Recherche des termes descripteurs maitres
  var Doc = window.parent.frames['saisie'].document;
  var strMicroTM     = Doc.forms['sqlForm'].MicroTM.value;
  var strDBName      = Doc.forms['sqlForm'].DBName.value;
  var strlan         = Doc.forms['sqlForm'].lan.value;
  var strcsSep       = Doc.forms['sqlForm'].csSep.value;
  var strCallMode    = Doc.forms['sqlForm'].CallMode.value;
  var strMulti       = Doc.forms['sqlForm'].Multi.value;
  var strReturnField = Doc.forms['sqlForm'].ReturnField.value;
  var strSrcFields   = Doc.forms['sqlForm'].SrcFields.value;
  var strdestTableName   = Doc.forms['sqlForm'].destTableName.value;
  var url = "GetRecords?Template=apps/ads/templates/assistant/resultatTMMasterDesc";
  url    += "&MicroTM=" + strMicroTM;
  url    += "&lan=" + strlan;
  url    += "&DBName=" + strDBName;
  url    += "&csSep=" + strcsSep;
  url    += "&CallMode=" + strCallMode;
  url    += "&Multi=" + strMulti;
  url    += "&ReturnField=" + strReturnField;
  url    += "&SrcFields=" + strSrcFields;
  url    += "&destTableName=" + strdestTableName;
  var windCand = window.open(url, "resultat", null);
}


/* ------------------------------------------------------- */
//fonctions de selection
var blAutoPost = false;

function fUpdate(selectedRecord) {
  var elWin = window.parent.parent;
  var RS = null;
  var target =  window.parent;
  var field = Assistants.getCurrentField(target);
  var mode = field.getMode();
  if (mode == Record.MODE_SEARCH_SQL || mode == Record.MODE_SEARCH_FT) {  //Modes recherche
    if(!field.isMulti()){ //valeur unique
      field.setControlValue(selectedRecord);
    }else{
  var RSautoPost = fAutopost();
  if (blAutoPost){
    RSautoPost.selectAllRecords(true);
    field.setControlValue(RSautoPost);
  }else{
        RS = window.parent.frames['selection'].RS;
        RS.selectAllRecords(true);
        field.setControlValue(RS);
      }
    }
  }else{ //autres Modes
    if(!field.isMulti()){ //valeur unique
      field.setControlValue(selectedRecord);
    }else{ //valeurs multiples
      RS = window.parent.frames['selection'].RS;
      RS.selectAllRecords(true);
      field.setControlValue(RS);
    }
  }
  Assistants.closeAssistant(target);
}



//--------------------------------------------------//
// Autopostage
//--------------------------------------------------//

/* AUTOPOST FUNCTIONS */
//Objet de stockage des cles / valeurs / level
function ListDesc(K, V, L){
  this.Keys = K;
  this.Values = V;
  this.Level = L;
  this.Count = 0;
}

function fAutopost(){ 
//Recherche des termes autopostes (Termes specifiques de vKeys, etc.)
  var vNewKeys = "";
  var vSep = "${csSep}";
  if( vSep == ""){
    vSep = "/";
  }
  
  //decoupage des termes/cle selectionnes
  if(window.parent.frames[3].document.getElementById("KeysValues")) {
    var strKeys = window.parent.frames[3].document.getElementById("KeysValues").value;
    var strValues = window.parent.frames[3].document.getElementById("Values").value;
    var arrayKeys = strKeys.split(vSep);
    var arrayValues = strValues.split(vSep);
  }
  myListDesc =  new ListDesc("", "", "");
  var nbBefore = arrayKeys.length;
  
  //recherche de termes autopostes et ajout aux termes selectionnes
  for (var i = 0; i <  arrayKeys.length; i++) {
    if(window.parent.frames[3].document.getElementById("autopost_" + arrayKeys[i]) != null){
      if(window.parent.frames[3].document.getElementById("autopost_" + arrayKeys[i]).checked == true){
        fGetAutoposted(arrayKeys[i], vSep, myListDesc);
      }
    }
  }

  //mise a jour des termes reellement selectionnees.
  if(strKeys != "" && strKeys != myListDesc.Keys){
    vNewKeys = strKeys + vSep + myListDesc.Keys;
    vNewValues = strValues + vSep + myListDesc.Values;

    //dedoublinage des cles indentiques par analyse de tableaux croises
    var arKeys = vNewKeys.split(vSep);
    var arValues = vNewValues.split(vSep);
    var ar2Keys = new Array(arKeys.length);
    var ar2Values = new Array(arValues.length);
    for (var i = 0; i < arKeys.length; i++) {
      var blFind = false;
      for (var j = 0; j < ar2Keys.length; j++) {
        if(arKeys[i] == ar2Keys[j]){
          blFind = true;
        }
      }
      if(blFind != true){
      //on suppose que cles et valeurs ont le meme nbre d'occurence
        ar2Keys[i] = arKeys[i]
        ar2Values[i] = arValues[i]
      }
    }
    var vCleanK = "";
    var vCleanV = "";

    for (var j = 0; j < ar2Keys.length ; j++) {
      if(ar2Keys[j] != null && ar2Keys[j] != "" ){
      //on suppose que cles et valeurs ont le meme nbre d'occurence
        vCleanK = vCleanK + ar2Keys[j] + vSep;
        vCleanV = vCleanV + ar2Values[j] + vSep;
      }
    }

    //Suppression du separateur de fin de ligne
    vCleanK = vCleanK.substr(0, (vCleanK.length - vSep.length));
    vCleanV = vCleanV.substr(0, (vCleanV.length - vSep.length));

    var arrayNewKeys   = vCleanK.split(vSep);
    var arrayNewValues = vCleanV.split(vSep);
    var nbAfter = arrayNewKeys.length;
    if(nbAfter > nbBefore){ //L'autopostage a recuperer plus de terme que les termes de depart
      blAutoPost = true;
    }

    //mise a jour des champs cles / valeurs V3.7
    insertRows(arrayNewKeys, arrayNewValues, window.parent.frames[3].document);
    
    window.parent.frames[3].document.getElementById("KeysValues").value = vCleanK ;
    window.parent.frames[3].document.getElementById("Values").value = vCleanV ;

    RS = new RecordSet('RS2', window.parent.frames[3].document);

    return RS;
  }
}



function fGetAutoposted(vKeys, vSep , vObj) {
//Recherche des termes autopostes (Termes specifiques de vKeys, etc.)
/* vKeys : Cle du terme a autoposter 
 * vSep  : separateur
 * vObj  : Objet de stockage des cles / valeurs / level
 * 
 * La fonction modifie dynamiquement l'object vObj.
 */
  var xmlHttp = XmlHttp.create();
  var bAsync = false;
  var vMsgDiv;
  if (document.getElementById('MsgDiv') == null) {
    var vNew = document.createElement('<div id="MsgDiv" />');
    document.body.appendChild(vNew);
  }
  
  if(vKeys != "" ){
    vMsgDiv = document.getElementById('MsgDiv');
    vMsgDiv.innerHTML = '';
    vMsgDiv.style.display = 'none';
    var vExisting = false;
    var vUrlGetRecord = "apps/ads/flows/ThesAutopost.dfl?RelName=TS&DescId=" + vKeys + "&Language=${se.language1}";

    /* ------------------------------------------------
    // Structure xml renvoye par ThesAutopost.dfl
      <results>
        <NumberOfRecords>3</NumberOfRecords> 
        <rootdesc>1</rootdesc> 
        <language>FR</language> 
        <record>
          <id>2</id> 
          <level>1</level> 
          <type_>desc</type_> 
          <name>TEST2</name> 
        </record>
      ...
      </results>    
    */
    
    var tmpXMLDoc = OpenXmlHttpSync(vUrlGetRecord);
    if (tmpXMLDoc.documentElement != null) {
        for(var i=0; i < tmpXMLDoc.documentElement.childNodes.length ; i++) {
          if (tmpXMLDoc.documentElement.childNodes[i].nodeName + " " == "record ") {
            var vNod = tmpXMLDoc.documentElement.childNodes[i];
            for(var j=0; j < vNod.childNodes.length; j++) {
              vNode = vNod.childNodes[j];
              if (vNode.nodeName + "" == "id"){
                vObj.Keys = vObj.Keys + vNode.firstChild.nodeValue + vSep;
                vObj.Count++;
              }
              if (vNode.nodeName + "" == "name"){
                vObj.Values = vObj.Values + vNode.firstChild.nodeValue + vSep;
              }
              if (vNode.nodeName + "" == "level") {
                vObj.Level = vObj.Level + vNode.firstChild.nodeValue + vSep;
              }
            }//for j
  
            //record
          }
        }//for i
      }
      var vStr = "";
//      var vStr = xmlHttp.responseText;
/*      if (vIE) {
        vMsgBody.innerHTML = vStr;
        vMsgPopup.show((screen.width - 600) / 2, (screen.height - 400) / 2, 600, 400);
      } else {
        vMsgDiv.innerHTML = vStr;
        vMsgDiv.style.display = 'block';
      }*/
    }
}
//--------------------------------------------------//

//---------------------------------
  function OpenXmlHttpSync(urlToOpen) {
    var xmlHttp = XmlHttp.create();
    var async = false;
    xmlHttp.open("POST", urlToOpen, async);
    xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send(null);
    var fctXMLDoc = XmlDocument.create();
    fctXMLDoc.async=false;
    fctXMLDoc.loadXML(xmlHttp.responseText);
//alert("xmlHttp.responseText \n\n" + xmlHttp.responseText);
    return fctXMLDoc;
  }
//--------------------------------- 


  function insertRows(arKeys, arValues, doc) {
    var curTBody = doc.getElementById('fieldsBody'); 
    var tabRows  = curTBody.getElementsByTagName('TR');
    var index = 0;
    for(var i=0; i < arKeys.length  ; i++) {
      // Clonage de la premiere ligne 
        var newNode = tabRows[0].cloneNode(true); 
        vPos = tabRows.length;
        if (vPos == tabRows.length  ) {
          // Insere la ligne a la fin
          curTBody.appendChild(newNode);
        }
      index++;
  //id="RecordSet.RS2.R0" csIndex="0" csCode="$ {Item.Key}"
      newNode.setAttribute("id", "RecordSet.RS2.R" + index);
      newNode.setAttribute("name", "RecordSet.RS2.R" + index);
      newNode.setAttribute("csIndex", "" + index);
      newNode.setAttribute("csCode", "" + arKeys[i]);

      var divS = newNode.getElementsByTagName("DIV");
      var divK = divS[0];
      var divV = divS[1];

  //id="RecordSet.RS2.R0.F1" csName="${ReturnField}">$ {Item.Key}
      divK.setAttribute("id", "RecordSet.RS2.R" + index + ".F1");
      divK.innerHTML = arKeys[i];
      
  //id="RecordSet.RS2.R0.F2" csName="${SrcFields}">$ {Item.Value}
      divV.setAttribute("id", "RecordSet.RS2.R" + index + ".F2");
      divV.innerHTML = arValues[i];
    }

    //Remove R0 'niveau inutile'
    curTBody.removeChild(tabRows[0]);
    
    //MAJ csCount de RecordSet.RS2
    var curRS = doc.getElementById("RecordSet.RS2");
    curRS.setAttribute("csCount", "" + arKeys.length);
  }
//--------------------------------- 
  

//--------------------------------- 
function addMemoryBasket(Item, KeyItem, csSep, CallMode, ReturnField, SrcFields) {
  var memoryBasketForm = document.forms.memoryBasket;
  if (!memoryBasketForm) {
      memoryBasketForm = document.createElement("form");
      memoryBasketForm.setAttribute("name", "memoryBasket");
      memoryBasketForm.setAttribute("method", "post");
      memoryBasketForm.setAttribute("action", "MemoryBasket");
      memoryBasketForm.setAttribute("target", "selection");
  }
   
  var data = {'Template' : 'apps/ads/templates/assistant/selectTM',
              'Operation' : 'Add'};
  data.Item = Item;
  data.KeyItem=KeyItem;
  data.csSep=csSep;
  data.TableName="CSTM_T";
  data.CallMode=CallMode;
  data.LinkKeys="YES";
  data.ReturnField=ReturnField;
  data.SrcFields=SrcFields;
  data.CSRFId="${se.CSRFId}";
  
  for (var key in data) {
      var input = memoryBasketForm[key];
      if (!input) {
          var input = document.createElement("input");
          input.type = "hidden";
          input.name = key;
          memoryBasketForm.appendChild(input);
      }
      input.value = data[key];
  }
  
  document.body.appendChild(memoryBasketForm);
  
  memoryBasketForm.submit(); 
}

//--------------------------------- 
