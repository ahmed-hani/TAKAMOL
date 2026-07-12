
  var ACTION_ADDREVISION = "AddRevision";

  var MODEUPL_Upload  = "Upload";
  var MODEUPL_DLL     = "DLL";
  var MODEUPL_Applet  = "Applet";
  var MODEUPL_JApplet = "JApplet";


  function getUpdateURL(doc) {
    var sService = '';
    var url= 'Doc?Action=GetDoc&DocURI=' + doc.getURI() + '&Template=Records/docUpdate.htm';
    url+='&FilePath='    + getFilePath(doc);
    url+='&ModeUpdFile=' + doc.getAttribute('ModeUpdFile');
    url+='&IncAllTags=true';
    url+='&ShuntGroup='+ sService;
    url+='&ShuntURI=esdb:///'+doc.getDBName()+'/'+doc.getTableName()+'/';
    return url;
  }
  function divUpdateDescription() {
    var divShow   = document.getElementById("metaDescShow");
    var divUpdate = document.getElementById("metaDescUpdate");
    divShow.style.display   = "none";
    divUpdate.style.display = "block";
  }
  function updateDescription() {
    var doc = getCurrentDoc();
    var formSend = document.forms.setdescription;
    formSend.redirect.value = getUpdateURL(doc);
    formSend.submit();
  }
    function divUpdateCategories() {
    var divShow   = document.getElementById("metaCatsShow");
    var divUpdate = document.getElementById("metaCatsUpdate");
    divShow.style.display   = "none";
    divUpdate.style.display = "block";
  }
  function doOnload(docId) {
    D1 = new Doc();
    D1.init('D1');
    if (window.parent._currentFilepath) {
      var objFilePath = document.getElementById("FilePath");
      if (objFilePath) {
        objFilePath.innerHTML = window.parent._currentFilepath;
      }
    }
    var objlockBtn = document.getElementById("divBtn_lock");
    if (objlockBtn) {
      objlockBtn.style.display="";
    }
  }

  function getCurrentDoc() {
    return D1;
  }

  function lock() {
    var currentDoc = getCurrentDoc();
    currentDoc.lock();
  }

  function unlock() {
    window.parent._currentFilepath = "";
    var currentDoc = getCurrentDoc();
    currentDoc.unlock();
  }

  function setAsFinalVersion() {
    var currentDoc = getCurrentDoc();
    currentDoc.setAsFinalVersion();
  }

  function getFrameName() {
    var sReturn = "_self";
    return sReturn;
  }

 function openCheckOut(modeUpload) {
    if (modeUpload == MODEUPL_Applet || modeUpload == MODEUPL_JApplet) {
      checkOutApplet(getCurrentDoc(), 1);
    } else {
      getCurrentDoc().lock();
    }
 }

 function changeUploadMode(modeUpload) {
    var doc = getCurrentDoc();
    doc.setAttribute('ModeUpdFile', modeUpload);
    var url = getUpdateURL(doc);
    window.open(url,getFrameName());
 }


  function Doc_moveUp(doc) {
    var url="Doc?Action=Move&Position=Up&DocURI=" + doc.getURI();
    var redirect = getUpdateURL(doc).replace(/&/g, ';');
    url += "&redirect=" + redirect;
    window.open(url,getFrameName())
  }

  function Doc_moveDown(doc) {
    var url="Doc?Action=Move&Position=Down&DocURI=" + doc.getURI();
    var redirect = getUpdateURL(doc).replace(/&/g, ';');
    url += "&redirect=" + redirect;
    window.open(url,getFrameName())
  }


  function Doc_lock(doc) {
    var url="Doc?Action=Lock&DocURI=" + doc.getURI();
    var redirect = getUpdateURL(doc).replace(/&/g, ';');
    url += "&redirect=" + redirect;
    window.open(url,getFrameName())
  }

  function Doc_unlock(doc) {
    var url="Doc?Action=Unlock&DocURI=" + doc.getURI();
    var redirect = getUpdateURL(doc).replace(/&/g, ';');
    url += "&redirect=" + redirect;
    window.open(url,getFrameName())
  }

  function Doc_setAsFinalVersion(doc) {
    var url="Doc?Action=SetAsFinalVersion&DocURI=" + doc.getURI();
    var redirect = getUpdateURL(doc).replace(/&/g, ';');
    url += "&redirect=" + redirect;
    window.open(url,getFrameName())
  }

  function Doc_addMINRevision(doc) {
    modifyRevisionAndReDirect(ACTION_ADDREVISION, Doc.REVISION_MIN)
  }

  function Doc_addMAJRevision(doc) {
    modifyRevisionAndReDirect(ACTION_ADDREVISION, Doc.REVISION_MAJ)
  }

  function Doc_addMDFRevision(doc) {
    modifyRevisionAndReDirect(ACTION_ADDREVISION, Doc.REVISION_MDF)
  }

  function Doc_replace(doc) {
    modifyRevisionAndReDirect(ACTION_ADDREVISION, Doc.REVISION_REPLACE)
  }

  function addRevision(revisionType) {
    var doc = getCurrentDoc();
    doc.addRevision(revisionType);
  }

  function addRevisionFromApplet(sVersion,sChange) {
    updateCheckInApplet(getCurrentDoc(), sVersion, sChange, '');
  }


  function modifyRevisionAndReDirect(action, revisionType) {

    var formSend = document.forms.send;
    if (formSend.file1 && formSend.file1.value =="") {
    alert("${tr.YouMustSelectAFile}");
    }
    else {
      formSend.Action.value=action;
      if (!revisionType) {
        revisionType = "";
      }
      formSend.RevisionType.value=revisionType;
      var redirect = "ShowPage?UseFM=yes&Template=Records/docRedirect.htm";
      redirect += "&DoAfterInsert=REFRESH_THUMBNAILS_AND_QUIT";
      try {
          var categoIDs = SaveCat();
          formSend.Category.value = categoIDs;
      }
      catch(e) {}
      formSend.redirect.value = redirect;
      formSend.submit();
    }
  }



  function showRevisionDiv() {
    var vDiv = document.getElementById('RevisionDiv');
    vDiv.style.display = 'block';
  }

  function showHistory() {
    var url="Doc?Action=GetDocHistory&DocURI=" + getCurrentDoc().getURI();
    url += "&Template=Records/docHistory.htm";
    window.open(url,getFrameName())
  }

  function getFilePath(doc) {
    return doc.getAttribute('FilePath');
  }
  /**
   * Mettre a jour le nom du fichier traite
   * @param sFilePath Nom du fichier en cours
   */
      function setFilePath(filePath) {
        filePath = filePath;
        getCurrentDoc().setAttribute('FilePath', filePath);
        window.parent._currentFilepath = filePath;
      }

      /**
       * Extraire le document (ouvrir et locker) en mode Applet
       * @param currentDoc Objet Document
       */
      function checkOutApplet(currentDoc,idxDoc) {
        setFilePath("");
          if ("${sd.ModeUpdFile}" == "JApplet") {
              var vURL = "ShowPage?Template=applets/downloadURI.htm"
                       + "&URI="+currentDoc.getURI()
                       + "&DKeyDoc=" + idxDoc // Donner l'index du document pour pouvoir faire le lock au retour (voir callback_setFilePath)
                       + "&FileName="+currentDoc.getKey()+"_"+currentDoc.getFileName();
              window.open(vURL,"DownLoad","resizable=no,fullscreen=no,toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=no,width=420px,height=20px,left=200,top=200");
            } else {
              var vURL = "ShowPage?Template=_downloadURI.htm"
                       + "&URI="+currentDoc.getURI()
                       + "&DKeyDoc=" + idxDoc // Donner l'index du document pour pouvoir faire le lock au retour (voir callback_setFilePath)
                       + "&FileName="+currentDoc.getFileName();
              window.open(vURL,"DownLoad","resizable=no,fullscreen=no,toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=no,width=120px,height=200px,left=200,top=200");
            }
      }
      /**
       * Fonction appelee par l'applet apres CheckIn
       */
      function callback_redirect() {
        window.parent._currentFilepath = "";
        var redirect = "ShowPage?UseFM=yes&Template=Records/docRedirect.htm";
        redirect += "&DoAfterInsert=REFRESH_THUMBNAILS_AND_QUIT";
        window.open(redirect,'frmDoc_messsages');
      }
      /**
       * Fonction appelee par l'applet
       * @param sFilePath Chemin du fichier concernee
       * @param sKey Indice du document dans le DocSet (correspond a DKeyDoc lors de l'appel a ShowPage?Template=_downloadURI.htm)
       * @param sDocName Nom du document
       */
      function callback_setFilePath(sFilePath,sKey,sDocName) {
        setFilePath(sFilePath);
        lock();
      }
      /**
       * Archiver le document
       * @param sVersion increment ou replace
       * @param sChange maj / min/ mdf
       * @param sCodeValue ID record
       * @param sService Nom du service (DMS,HDS, ...) => pour shuntgroup et regle AIS
       */
      function updateCheckInApplet(doc, sVersion, sChange, sService) {
        var sRevision = "MIN";
        if (sVersion == 'replace') {
          sRevision = "REPLACE";
        } else {
          if (sChange == "min") {
            sRevision = "MIN";
          } else if (sChange == "maj") {
            sRevision = "MAJ";
          } else if (sChange == "mdf") {
            sRevision = "MDF";
          }
        }
        if ("${sd.ModeUpdFile}" == "JApplet") {
          var vURL = "ShowPage?Template=applets/uploadFile.htm"
                   + "&Files="+getFilePath(doc)
                   + "&DocURI="+doc.getURI()
                   + "&Description="
                   + "&RevisionType="+sRevision
                   + "&ConversionType="
                   + "&Signature="
                   + "&CertChain="
                   + "&SignAction="
                   + "&ProfileURI="
                   + "&ServiceName="+ sService
                   + "&ShuntGroup="+ sService
                   + "&ShuntURI=esdb:///"+doc.getDBName()+"/"+doc.getTableName()
                   + "&UseFM=yes";
          window.open(vURL,"UpLoad","resizable=no,fullscreen=no,toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=no,width=420px,height=20px,left=200,top=200");
        } else {
          var vURL = "ShowPage?Template=_uploadFiles.htm"
                   + "&Files="+getFilePath(doc)
                   + "&DocURI="+doc.getURI()
                   + "&Description="
                   + "&RevisionType="+sRevision
                   + "&ConversionType="
                   + "&Signature="
                   + "&CertChain="
                   + "&SignAction="
                   + "&ProfileURI="
                   + "&ServiceName="+ sService
                   + "&ShuntGroup="+ sService
                   + "&ShuntURI=esdb:///"+doc.getDBName()+"/"+doc.getTableName()
                   + "&UseFM=yes";
          window.open(vURL,"UpLoad","resizable=no,fullscreen=no,toolbar=no,location=no,directories=no,status=no,menubar=no,scrollbars=no,width=120px,height=200px,left=200,top=200");
        }
      }

  function updateCategories(){
    var categoIDs = SaveCat();
    var form = document.forms.changeDocCategory;
    form.Category.value = categoIDs;
    form.DocURI.value = document.body.getAttribute('csURI');
    form.redirect.value = getUpdateURL(getCurrentDoc());
    form.submit();
  }

  function fWbdAccess(dbname, tablename, docname, docID){
    var vPath = dbname +"/"+ tablename +"/"+ docID +"/" + docname;
    alert(vPath);
  }
function moveOption(fromID,toID){
    var cmbfrom=$(fromID);
    var cmbto=$(toID);
    var cmbfromlen=cmbfrom.options.length;
    var cmbtolen=cmbto.options.length;
    var selectedID=cmbfrom.selectedIndex;
    var fromoptions=cmbfrom.getElementsByTagName('option');
    var tooptions=cmbto.getElementsByTagName('option');
    if(selectedID>=0){
            cmbto.options[cmbtolen]= new Option(fromoptions[selectedID].innerHTML,fromoptions[selectedID].value);
            cmbfrom.remove(selectedID);
    }

}

function orderCurrent(orderType){
    var cmbTagged=$('cmbTaggedCategories');
    var selectedID=cmbTagged.selectedIndex;

    if(orderType=='up'&&selectedID>0){
        var opt = cmbTagged.options[selectedID];
        cmbTagged.removeChild(opt);
        cmbTagged.insertBefore(opt, cmbTagged.options[selectedID-1])

    }else if(orderType=='down'&&selectedID>=0&&selectedID<=cmbTagged.options.length){
        var opt = cmbTagged.options[selectedID];
        cmbTagged.removeChild(opt);
        cmbTagged.insertBefore(opt, cmbTagged.options[selectedID+1])

    }
}

function $(sid){
    return document.getElementById(sid)
}

function SaveCat(){
    var taggedCatIds="";
    var cmbTaggedCat=$('cmbTaggedCategories');
    var cmbTaggedCatLength=cmbTaggedCat.options.length;
        for(i=0;i<cmbTaggedCatLength;i++)
    {
        if(cmbTaggedCat.options[i]){
            taggedCatId = cmbTaggedCat.options[i].value;
            taggedCatIds += taggedCatId +";";
        }
    }
    return taggedCatIds;
}