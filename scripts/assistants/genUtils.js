/* Fonction des assistants nouvelle version */
/* <!-- version : $Revision$  --> */

/* -------------------------------------------------- */
/*  implementation de l'objet Assistants */
var Assistant = null;


function showAssistant(url, title, object, W, H ){
 if ("${sd.ModalAssistant}".toUpperCase() == "NO") {
   showAssistant_generique(url, title, object, W, H);
 }
 else {
   showAssistant_modal(url, title, object, W, H );
 }
}

function genutils_isInternetExplorer() {
    var zNav = navigator.appName;
    var zVer = navigator.appVersion;
    var zAgent = navigator.userAgent;
    var isIE11 = !!zAgent.match( /Trident.*rv[ :]*11\./ );
    var isIE = zAgent.indexOf( 'MSIE' ) != -1;
    return (isIE || !((zNav.indexOf( 'Netscape' ) != -1 && !isIE11) && zVer.indexOf( 'Chrome' ) == -1));
}

function showAssistant_modal(url, title, object, W, H ){
    if (!window.__ESSecurity && genutils_isInternetExplorer()) {
        var winFeat = 'width=' + W + ',height=' + H;
        winFeat += ',toolbar=no,menubar=no,status=no,resizable=yes,modal=yes';
        ww = window.open( url, "Eversuite", winFeat );
    }
    else {
       if(Assistant){
         closeAssistant();
       }
       Assistant = new Assistants(document);
       Assistant.init(object);
       Assistant.setModal(true);
       if(H != null && W != null){
         Assistant.setMinSize(H, W);
       }
       Assistant.setTitle(title);
       Assistant.setUrl(url);
       Assistant.show();
   }
}



function showAssistant_generique(url, title, object, W, H ){
/*
   url    : URL appeler pour afficher l'assistant correspondant
   title  : Titre de l'assistant
   object : objet visuel de reference pour la position d'affichage et largeur de l'apparence
   H      : Height de l'assistant
   W      : Width de l'assistant
*/
  var vWind = null;
  if(Assistant){
    closeAssistant();
  }
  Assistant = new Assistants(document);
  objAssit = Assistant.init(object);
  if(!objAssit){
    alert("${tr.AssistantObjectIsNotInitialized}"); //Probleme d'initialisation de l'objet Assistant
  }
  //positionnement par defaut (1er affichage)
  Assistant.moveToObject();
  
  if(H != null && W != null){
    Assistant.setMinSize(H, W);
    Assistant.resize();
  }else{
    Assistant.setMinSize(350, 350); //a definir selon l'assistant
    Assistant.resizeToObject();
  }
  
//  Assistant.setTitle(title + "  (" + Assistant.isCookieSaved() + ")");
  Assistant.setTitle(title);
  Assistant.setUrl(url);
  if(Assistant.getStatus() == ASSIST_OPEN){
    Assistant.refresh();
  }else{
    vWind = Assistant.show();
  }
  
  
  return vWind;
}


function closeAssistant(){
  if(Assistant != null) Assistant.close();
}

function moveAssistant(evt){
  Assistant.move(evt);
}

function lockAssistant(){
  if(Assistant.savePosition){
    Assistant.posUnLock();
  }else{
    Assistant.posLock();
  }
}

function fSwitchCookies(){
  if(Assistant.isCookieSaved()){
    Assistant.eraseCookiesInfos();
  }else{
    Assistant.setCookiesInfos();
  }
}


