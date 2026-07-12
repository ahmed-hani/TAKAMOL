var _sFrameOpener;
var _Attach;
function isLoading(zElem){
    if(_Attach){
        var activeButtonID = "button_"+zElem;
        var inactiveButtonID = "button_"+zElem+"_inactive";

        var activeButton = document.getElementById(activeButtonID);
        var inactiveButton = document.getElementById(inactiveButtonID);

        activeButton.style.display = "none";
        inactiveButton.style.display = "block";
    }
}



var APPLETSTATE_NOTREADY = 0;
var APPLETSTATE_READY = 2;
var APPLETSTATE_ERROR = 3;

function fAppletError( message )
{
    document.body.style.cursor = '';
    alert( message );
}


function sign()
{
    registerAppletStateHandler();
}

function registerAppletStateHandler()
{
    if (PKISigner.status < APPLETSTATE_READY)
        {
        // Register onLoad handler if applet has not loaded yet
        PKISigner.onLoad = onLoadHandler;
        }
    else if (PKISigner.status > APPLETSTATE_READY)
        {
        // Applet has already loaded or there was an error
        fAppletError( "Applet event handler not registered because applet status is: " + PKISigner.status );
        }
    else{
        // PKISigner.status == APPLETSTATE_READY
        onLoadHandler();
        }
}

// Event handler for ready state
function onLoadHandler()
{
    try {
        if (PKISigner.getState() == APPLETSTATE_NOTREADY)
            {
            fAppletError( "Applet cannot be ready" );
            }
        else if (PKISigner.getState() == APPLETSTATE_READY)
            {
            var form = document.forms.posteur;
            var applet = document.getElementById( "PKISigner" );
            
            if (applet.doesFileExists( form.file1.value )) 
                {
                fDoSignBytes( form.file1.value, null );
                }
            else{
                fGetFileContent( form.file1 );
                }
            }
        else if (PKISigner.getState() == APPLETSTATE_ERROR)
            {
            fAppletError( "Applet error : " + PKISigner.getErrorMessage() );
            }
        }
    catch (e)
        {
        fAppletError( e.name + " - " + e.message );
        }
}


function fGetFileContent( file1 ) 
{
    try {
        var reader = new FileReader();
        reader.onloadend = function( event )
        {
            var error = event.target.error;
            if (error != null)
                {
                error_msg = "Cannot read file - ";
                alert( error_msg + error );
                switch (error.code) 
                    {
                    case error.ENCODING_ERR:     error_msg += "Encoding error!";    break;
                    case error.NOT_FOUND_ERR:    error_msg += "not found";          break;
                    case error.NOT_READABLE_ERR: error_msg += "unreadable content"; break;
                    case error.SECURITY_ERR:     error_msg += "Security issue";     break;
                    default:                     error_msg += "unknown error code " + error.code; break;
                    }
                alert( error_msg );
                }
            else{
                try {
                    fDoSignBytes( file1.value, event.target.result );
                    }
                catch (e)
                    {
                    alert( "Error trying to read buffer: " + e.name + " - " + e.message );
                    }
                }
        };
    
        reader.readAsArrayBuffer( file1.files[0] );
        }
    catch (e)
        {
        alert( "Error trying to read file: " + e.name + " - " + e.message );
        }
}

function fDoSignBytes( docname, docbytes )
{
    var applet = document.getElementById( "PKISigner" );
    var error_msg;
    var signed_doc;

    try {
        if (docbytes == null )
            {
            // alert( "====== Calling applet standard signature for " + docname );
            signed_doc = applet.signByThread( docname );
            }
        else{
            // alert( "====== Allocate ByteBuffer size of " + docbytes.byteLength  );
            var java_buf = applet.allocByteBuffer( docbytes.byteLength  );
            
            // alert( "====== Prepare ArrayBuffer with DataView" );
            var js_buf = new DataView( docbytes );
            var len = js_buf.byteLength;
            var max = len - len % 4;
            var i, j;
            
            // alert( "====== Copy ArrayBuffer to ByteBuffer max=" + max + ", len=" + len );
            for (i = 0; i < max; i += 4)
                { java_buf.putInt( i, js_buf.getInt32( i, false ) ); }
            for (j = i; j < len; j++)
                { java_buf.put( j, js_buf.getUint8( j ) ); }
            // alert( "max=" + max + ", len=" + len + ", i=" + i + ", j=" + j );

            // alert( "====== Calling applet signature with ByteBuffer for " + docname );
            signed_doc = applet.signByThread( docname, java_buf );
            }
        
        
        if (signed_doc)
            {
            error_msg = signed_doc.getErrMessage();
            }
        else{
            error_msg = "Unexpected null result from signByThread()";
            }

        if (error_msg != null)
            {
            alert( "${tr.PKISignErr001}\n    " + error_msg );
            }
        else{
            var form = document.forms.posteur;
            form.Signature.value = signed_doc.getSignature();
            if (form.Signature.value == null)
                {
                alert( "${tr.PKISignErr002}" );
                }
            else{
                form.CertChain.value = signed_doc.getCertChain();
                if (form.CertChain.value == null)
                    {
                    form.Signature.value = "";
                    alert( "${tr.PKISignErr003}" );
                    }
                else{
                    form.Sign.src = "images/signature_ON.gif";
                    }
                }
            }
        }
    catch (e)
        {
        alert( "Error during applet call to signByThread(): " + e.name + " - " + e.message );
        }
}






function attachAndReDirect(action, redirect, target) {
  var catIds = SaveCat();
  var formSend = document.forms.posteur;
  try {
  _Attach = true;
  var fileName = getfileName();
  formSend.Action.value = action;
  formSend.target = target;
  formSend.redirect.value = redirect;
  formSend.Category.value = catIds;

  formSend.submit();
  }
  catch (e) {
    _Attach = false;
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
    attachAndReDirect("InsertAndAttach", location.pathname + location.search, "_self");
  }
  else {
    var redirect = "ShowPage?UseFM=yes&Template=Records/docRedirect.htm";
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
  if (isRaster(fileName)) {
    enableRasterConversionTypes();
  }
  else if (isOffice(fileName)) {
    enableOfficeConversionTypes();
  }
  else if (isPDF(fileName)) {
    enablePDFConversionTypes();
  }
  else {
      clearConversionTypes();
  }
  if (fileName) {
    var signObj = document.getElementById("Sign");
    signObj.parentNode.style.display="";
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
  enableConversionTypesOptions(new Array("PDF2TIFF", "PDF2PDFLINEARIZED", "PDF2DOCX"));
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


function getDocSet() {
    
    var objReturn = null;
    var ThumbnailsFrm = findFrame('frmThumbnails');
    if (ThumbnailsFrm && ThumbnailsFrm.frmThumbnails_container) {
      objReturn = ThumbnailsFrm.frmThumbnails_container.getDocSet();
    } else {
      try { 
    	  objReturn = ThumbnailsFrm.getDocSet(); 
      } catch (e) {
    	  objReturn = null; 
      }	
      
    }
    return objReturn;
  }

