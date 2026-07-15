
function sign() {

  var applet = document.getElementById("PKISigner");
  if (!applet) {
      try {
          applet = document.createElement('applet');
          applet.setAttribute("id", "PKISigner"); 
          applet.setAttribute("name", "PKISigner"); 
          applet.setAttribute("width", "1"); 
          applet.setAttribute("height", "1"); 

          applet.setAttribute("codebase", "./applets/"); 
          applet.setAttribute("archive", "pkisign.jar"); 
          applet.setAttribute("code", "es.applet.pki.Signer.class"); 
          document.body.appendChild(applet);
      }
      catch (e) {
        alert("createElement failed !!!");
      }
  }
  else {
      signReally();
  }
}

function fAppletLoaded() {
    setTimeout( "signReally();", 200 );
}

function signReally() {
  var form = document.forms.posteur;
  var applet = document.getElementById("PKISigner");
  var signed_doc;

  try {
      signed_doc = applet.signByThread( form.file1.value );
      
      var error_msg;
      if (signed_doc) {
        error_msg = signed_doc.getErrMessage();
      }
      else {
        error_msg = "Unexpected null result from signByThread()";
      }
    
      if (error_msg != null) {
        alert( "${tr.PKISignErr001}\n    " + error_msg );
      }
      else {
        form.Signature.value = signed_doc.getSignature();
        if (form.Signature.value == null) {
            alert( "${tr.PKISignErr002}" );
        }
        else {
            form.CertChain.value = signed_doc.getCertChain();
            if (form.CertChain.value == null) {
              form.Signature.value = "";
              alert( "${tr.PKISignErr003}" );
            }
            else {
              form.Sign.src = "images/signature_ON.gif";
            }
        }
      }
  }
  catch (e) {
      alert("Error during applet call to signByThread(): " + e.name + " - " + e.message);
  }
}

function attachAndReDirect(action, redirect, target) {
  var formSend = document.forms.posteur;
  try {
  var fileName = getfileName();
  formSend.Action.value = action;
  formSend.target = target;
  formSend.DOC_CAT.value = catIds;
  formSend.redirect.value = redirect;
  formSend.submit();
  }
  catch (e) {
    alert(e);
  }
}

function isInsert() {
  var formSend = document.forms.posteur;
  return (formSend.Code.value == "");
}

function getfileName() {
  var formSend = document.forms.posteur;
  var fileName = formSend.file1.value;
  if (fileName == "") {
      throw "${tr.YouMustSelectAFile}";
  }
  return fileName;
}

function attach() {
	var catIds = SaveCat();
 var formSend = document.forms.posteur;
 try {
    var fileName = getfileName();
    var fileDesc = formSend.DOC_DESC.value;
    formSend.DOC_CAT.value=catIds;
    if (fileDesc == "") {
      formSend.DOC_DESC.value = fileName;   
    }
    formSend.submit();
   }
   catch (e) {
    alert("${tr.YouMustSelectAFile}");
   }
}

function attachAndQuit() {
  if (isInsert()) {
    attachAndReDirect("InsertAndAttach", "ShowPage?Template=AutoClose", "_self");
  }
  else {
    var redirect = "ShowPage?UseFM=yes&Template=Records/docRedirect.htm"; 
    redirect += "&DoAfterInsert=REFRESH_THUMBNAILS_AND_QUIT";
    attachAndReDirect("Attach", redirect, "frmDoc_messsages");
  }
}

function afterSelectFile(obj) {
  var fileName = obj.value;
}




function getExtension(fileName){
  var extension = null;
  var idx = fileName.lastIndexOf(".");
  if (idx>-1) {
    extension = fileName.substring(idx+1, fileName.length);
    extension = extension.toUpperCase();
  }
  return extension;
}




function previewConversion() {
  var formSend = document.forms.posteur;
  try {
    var fileName = getfileName();
    formSend.Action.value = "Preview";
    formSend.target = "_blank";
    formSend.submit();
  }
  catch (e) {
    alert(e);
  }
}

function onchangeConversionType(obj) {
  var conversionType = obj.value;
  var conversionPreview = document.getElementById("ConversionPreview");
  var styleDisplay = "none"
  if (conversionType) {
    styleDisplay = "";
  }
  conversionPreview.style.display = styleDisplay;
  document.getElementById("KeepOriginal").parentNode.style.display=styleDisplay;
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