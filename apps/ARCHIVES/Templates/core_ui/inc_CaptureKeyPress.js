<script type="text/javascript" language="JavaScript">
/* <!-- Version : $Revision: 1.1 $ --> */
/* <!-- Template : ${Template} --> */
/* ---------------------------------- */
/* Fonctions d'acces clavier direct   */
/* ---------------------------------- */
function fDocument( tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  hideSearch('GetRecords?DBName=${sd.ArchiveDatabase}&TableName=DOCUMENT&Template=/apps/ARCHIVES/Templates/creation/genInsert_DOCUMENT.htm', strTarget);
}
function fDossier(tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  hideSearch('GetRecords?DBName=${sd.ArchiveDatabase}&TableName=DOSSIER&Template=/apps/ARCHIVES/Templates/creation/genInsert_DOCUMENT.htm', strTarget);
}
function fBoite(tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  hideSearch('GetRecords?DBName=${sd.ArchiveDatabase}&TableName=BOITE&Template=/apps/ARCHIVES/Templates/creation/genInsert_BOITE.htm', strTarget);
}
function fVersement(tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  hideSearch('GetRecords?DBName=${sd.ArchiveDatabase}&TableName=VERSEMENT&Template=/apps/ARCHIVES/Templates/creation/genInsert_VERSEMENT.htm', strTarget);
}
function fRecherche(tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  showSearch('ShowPage?UseFM=yes&Template=/apps/ARCHIVES/Templates/ex_form.htm');
}
function fAssociationN(tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  hideSearch('GetRecords?Template=/apps/ARCHIVES/Templates/pr_asso.htm&DBName=${sd.ArchiveDatabase}&TableName=&UserFilter=${se.ARCH_ENV_USER_USERCODE}', strTarget);
}
function fAssociationM(tg){
  var strTarget = tg; 
  if(!tg){ strTarget = "content"}
  // set std tlb
  setArchivesToolBar( '83,*');
  hideSearch('GetRecords?Template=/apps/ARCHIVES/Templates/pr_asso_verse.htm&DBName=${sd.ArchiveDatabase}&TableName=&UserFilter=${se.ARCH_ENV_USER_USERCODE}', strTarget);
}

function captureKeyPress(){
  <if "${capture}" = "">
    <assign capture = "simple"  >
  </if>
  <if "${capture}" != "simple">
    doKeyPress();
  </if>

//alert("|" + event.ctrlKey + "|" + event.shiftKey + "|" + event.keyCode);
  if(document.all){ //Version ie
    var obj = event.srcElement;
  }else{            //Version Mozilla
    var obj = event.target;
  }

  if(obj.tagName == "INPUT" || obj.tagName == "TEXTAREA" || obj.tagName == "SELECT"){
    //Ne pas activer les touches de fonction
    return;
  }else{
    if (event.shiftKey == true){
      switch (event.keyCode){
      	case 68: //'D' Document
          fDocument();
        	break;
      	case 79: //'O' Dossier
          fDossier();
        	break;
      	case 66: //'B' Boite
          fBoite();
      	  break;
      	case 86: //'V' Versement
          fVersement();
      	  break;
      	case 78: //'N' Association Boite/Dossiers/Documents
          fAssociationN();
        	break;
      	case 77: //'M' Association Versement/Boites
          fAssociationM();
        	break;
      	case 82: //'R' Recherche
          fRecherche();
        	break;
      	default:
          return;
      }
    }else{
//      if( p_event.keyCode == fGetKeyCode('F9'))

    }
  }
}
document.onkeypress = captureKeyPress;
</script>