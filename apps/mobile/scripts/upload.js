var _sFrameOpener;

function isLoading(zElem){
	var activeButtonID = "button_"+zElem;
	var inactiveButtonID = "button_"+zElem+"_inactive";
	
	var activeButton = document.getElementById(activeButtonID); 
	var inactiveButton = document.getElementById(inactiveButtonID);
	
	activeButton.style.display = "none";
	inactiveButton.style.display = "block";
}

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
  formSend.Action.value = action;
  formSend.target = target;
  formSend.redirect.value = redirect;
  //formSend.Category.value = catIds;
  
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
function findFrameRec(parentFrame, frameName) {
   if ( parentFrame ) {
      if ( parentFrame.frames ) {
         if ( parentFrame.frames[frameName] ) {
            return parentFrame.frames[frameName];
         } else {
            for (var i=0; i<parentFrame.frames.length; i++) {
               var frame = findFrameRec(parentFrame.frames[i], frameName);
               if ( frame ) { return frame; }
            }
         }
      }
   }
   return null;
}

function findFrame(fn) {
   // cherche d'abord dans tous les enfants du parent
   var ret = findFrameRec(parent, fn);

   // si ne trouve pas, recherche a partir de top
   if ( ! ret ) {
      ret = findFrameRec(top, fn);
   }
   return ret;
}
function attach() {
  if (isInsert()) {
    attachAndReDirect("InsertAndAttach", location, "_self");
  }
  else {
    var redirect = "ShowPage?UseFM=yes&Template=apps/mobile/templates/upload/docRedirect.htm"; 
    redirect += "&DoAfterInsert=REFRESH_THUMBNAILS_AND_UPLOAD";
    var target= "_self";
    
    if (_sFrameOpener && _sFrameOpener != "") {
      var frameOpener = findFrame(_sFrameOpener);
      if (frameOpener && frameOpener.urlUploadOpenerRedirect && frameOpener.urlUploadOpenerTarget) {
        redirect = frameOpener.urlUploadOpenerRedirect;
        target   =frameOpener.urlUploadOpenerTarget;
      }
    }
    attachAndReDirect("Attach", redirect, target);
  }
}

function attachAndQuit() {
  if (isInsert()) {
    attachAndReDirect("InsertAndAttach", "ShowPage?Template=AutoClose", "_self");
  }
  else {
    var redirect = "ShowPage?UseFM=yes&Template=Records/docRedirect.htm"; 
    redirect += "&DoAfterInsert=REFRESH_THUMBNAILS_AND_QUIT";
    var target= "_self";
    
    if (_sFrameOpener && _sFrameOpener != "") {
      var frameOpener = findFrame(_sFrameOpener);
      if (frameOpener && frameOpener.urlUploadOpenerRedirect && frameOpener.urlUploadOpenerTarget) {
        redirect = frameOpener.urlUploadOpenerRedirect;
        target   = frameOpener.urlUploadOpenerTarget;
      }
    }
    attachAndReDirect("Attach", redirect, target);
  }
}

function afterSelectFile(obj) {
	var fileName = obj.value; 
	if (isPDF(fileName))
	{
		return true;
	}
	else
	{
		alert('Please select a pdf file!');
	    var curBrowser = navigator.appName;
        if(curBrowser.indexOf("Microsoft")!=-1){
           obj.parentNode.innerHTML = obj.parentNode.innerHTML;
        }else{
           obj.value = "";
        };
	}
}

function isRaster(fileName) {
  var bRet = false;
  var extension = getExtension(fileName);
  if (extension == "TIF"  || extension == "BMP" ||
      extension == "TIFF" || extension == "JPG"  || 
      extension == "JPEG" || extension == "GIF") {
    bRet = true;
  }
  return bRet;                
}


function isOffice(fileName) {
  var bRet = false;
  var extension = getExtension(fileName);
  if (extension == "DOC"  || extension == "XLS" ||
	      extension == "PPT" || extension == "DOCX"  || extension == "XLSX" ||
	      extension == "PPTX" || extension == "RTF") { 
    bRet = true;
  }
  return bRet;       
}


function isPDF(fileName) {
  var bRet = false;
  var extension = getExtension(fileName);
  if (extension == "PDF") {
    bRet = true;
  }
  return bRet;  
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


function enableRasterConversionTypes() {
  enableConversionTypesOptions(new Array("TIFF2PDF", "RASTER2PDFTEXT"));
}

function enableOfficeConversionTypes() {
  enableConversionTypesOptions(new Array("Office2PDF","Office2PDFA","Office2RTF","Office2HTML","Office2TEXT"));
  
}

function enablePDFConversionTypes() {
  enableConversionTypesOptions(new Array("PDF2TIFF", "PDF2PDFLINEARIZED"));
} 

function clearConversionTypes() {
	  enableConversionTypesOptions(new Array(""));
	} 


function enableConversionTypesOptions(options) {
  var containerConversionTypes = document.getElementById("ConversionType");
  for (var i=containerConversionTypes.options.length; i>0; i--) {
    containerConversionTypes.options[i] = null;
  }
  for (i=0; i<options.length; i++) {
    if (CONVERSION_TYPES[options[i]]) {
      var newOption = new Option(CONVERSION_TYPES[options[i]],options[i], false, false);
      containerConversionTypes.options[i+1] = newOption;
    }
    if (containerConversionTypes.options.length >1) {
      containerConversionTypes.parentNode.style.display="";
    }
    else {
      containerConversionTypes.parentNode.style.display="none";
    }
  }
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
function SetCategory(categoID){
  var iText = document.getElementById('Category');
  iText.value = categoID;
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

/*function SaveCat(){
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
*/