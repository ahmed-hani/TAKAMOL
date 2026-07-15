
var refNumber = GetQueryVariable("RefNbr");
var pageNbrSet;
var firstP  = 1;
var lastP   = 4;
var pdfPagesCount = 0;
var fromAction = "";
var fromCache = false;

var pendingRequests = new Array(); //contains the pages indexes of the requested pages and not received yet
var currentPageIndex = 1;
var actions = new Array();//actions performed on the document and not undo
var undo = new Array();//actions already undone
var selectedRegion = null;
var jcrop_api = null;
var deltaZoom = 1;
var fitWidth = false;
var fitHeight = false;
var displayMode = null;
//var isIEAndAboveEight = bowser.msie == true && bowser.name == 'Internet Explorer' && bowser.version != "8.0" && bowser.version != "7.0" && bowser.version != "6.0";
//var isIE = bowser.msie == true || bowser.name == 'Internet Explorer';
var arrayPages = [];
var pushed = [];
var isSigned = false; //mha
var testCounter = 0;
var ajaxPageCounter = 0;
var filePath=null;

var isCheckedOut;
var isCheckedOutBy;
var lockedByUser;
var LockedByCheckOut;
var fromAction = "";


var editInOffice=false;



//adds hasScrollBar to any element
$.fn.hasVerticalScrollBar = function () {
    return this.get(0) ? this.get(0).scrollHeight > this.innerHeight() : false;
}



var scrollPosition;
var scrollTop = 0;
var scrollleft = 0;


function alertMessage(title, message, confirmButtonText) {
    Swal.fire({
        title: title,
        text: message,
        confirmButtonText: confirmButtonText,
        confirmButtonColor: "#3498DB",
      //  customClass: "ButtonFullWidth",
		icon: "warning",
        cancelButtonText: resources_Cancel
    });
}

function confirmMessage(title, message, confirmButtonText, closeOnConfirmation, confirmFunction, cancelFunction) {
    Swal.fire({
        title: title,
        text: message,
        showCancelButton: true,
        cancelButtonColor: "#3498DB",
        confirmButtonColor: "#3498DB",
        confirmButtonText: confirmButtonText,
        closeOnConfirm: closeOnConfirmation,
        cancelButtonText: resources_Cancel
    },
    function (isConfirm) {
        if (isConfirm) {
            confirmFunction();
        }
        else {
            if (typeof (cancelFunction) != "undefined") {
                cancelFunction();
            }
        }
    });
}


$(document).on("dialogopen", ".ui-dialog", function (event, ui) {
    fluidDialog();
});


/*
Ever Sweet Dailouge****************************************************************************/

//dialog
var siteUrl = "";

var currentDialog = null;
var dialogCLosedHandler = null;
function CloseDialog(result, data) {
    try {
        setTimeout(function () {
            currentDialog.dialog('close');
            //currentDialog.dialog('destroy');
            if (typeof (dialogCLosedHandler) != "undefined" && dialogCLosedHandler != null) {
                dialogCLosedHandler(result, data);
            }
        }, 100);
    } catch (ex) { }
}

function OpenDialog(iframeId, divId, url, width, height, title, closeEventHandler, async) {
    if (typeof (async) == "undefined") {
        async = true;
    }
    
    var resources_Close = "Close";
    currentDialog = $("#" + divId).dialog({
        autoOpen: false,
        width: width,
        height: height,
        maxHeight: height,
        maxWidth: width,
        modal: false,
        fluid: false,
        resizable: false,
        async: async,
        title: title,
        closeText: resources_Close,
        close: function (event, ui) {
            $("#" + iframeId).prop('src', '');
            if (typeof (closeEventHandler) != "undefined") {
                dialogCLosedHandler = closeEventHandler;
                closeEventHandler();
            }
            $(this).dialog('destroy');
        }
    });
    $("#" + iframeId).prop('src', siteUrl + url);
    currentDialog.dialog("open");
}

function fluidDialog() {
    var $visible = $(".ui-dialog:visible");
    // each open dialog
    $visible.each(function () {
        var $this = $(this);
        var dialog = $this.find(".ui-dialog-content").data("ui-dialog");
        // if fluid option == true
        if (dialog.options.fluid) {
            var wWidth = $(window).width();
            var wHeight = $(window).height();
            // check window width against dialog width
            if (wWidth < (parseInt(dialog.options.maxWidth) + 10)) {
                // keep dialog from filling entire screen
                $this.css("width", "calc(100% - 10px)");
                $this.css("height", "calc(100% - 10px)");
                $this.css("margin", "5px");
                $this.css("max-width", "auto");
                $this.css("max-height", "auto");
            } else {
                // fix maxWidth bug                
                $this.css("width", dialog.options.maxWidth + "px");
                $this.css("max-width", dialog.options.maxWidth + "px");
                $this.css("max-height", "auto");
                if (wHeight < (parseInt(dialog.options.maxHeight) + 10)) {
                    $this.css("height", "calc(100% - 10px)");
                    $this.css("margin", "5px 0px");
                } else {
                    $this.css("height", dialog.options.maxHeight + "px");
                    $this.css("margin", "0px");
                }
                $this.find("#DialogDiv").css("max-height", "auto");
            }
            //reposition dialog
            dialog.option("position", dialog.options.position);
        }
    });
}




function DrawSignatures(arrayDiv) {
	
    var sigDiv = document.getElementById("sidebarContent2");
   // var signatureLi = document.createElement('li');
  //  signaturePart.appendChild(signatureLi);
   // var sigDiv = document.createElement('div');
   // signatureLi.appendChild(sigDiv);
    for (i = 0; i < arrayDiv.length; i++) {
    	  var arraydivc=JSON.parse(arrayDiv[i]);
        var element = document.createElement("div");
        element.id = "sign" + arraydivc.Id;
       
        element.setAttribute("align", "center");
        element.style.width = "127px";
     //   element.style.height = "106px";
      //  element.setAttribute("background-color", "white");
    //    element.style.background = "white";
        element.setAttribute("SignId", arraydivc.Id);
        element.setAttribute("imgbyte", arraydivc.imageBase64);
      //  element.setAttribute("gupcxidsn", arraydivc.Pin);
        //element.setAttribute("gukddpaaw", arraydivc.KeyStorePassword);
        element.setAttribute("signType", arraydivc.SignType);
        if(arraydivc.SignType=="signature"){
        	 element.className = "signatureee";
        }else{
        	
        	 element.className = "stampsignn";
        }
        
        sigDiv.appendChild(element);
        var elemImg = document.createElement("img");
        idElem = "sig" + Number(i + 1);
        elemImg.setAttribute("id", idElem);
        GetMaxScale(arraydivc.OriginalImageHeight, arraydivc.OriginalImageWidth, 127, 127);
        elemImg.style.width = (parseInt(arraydivc.OriginalImageWidth / maxScale)) + "px";
      //  elemImg.style.height = (parseInt(arraydivc.OriginalImageHeight / maxScale)) + "px";
        elemImg.style.margin = "auto";
        elemImg.setAttribute("Guid", arraydivc.Id);
        elemImg.setAttribute("title", arraydivc.Name);
        elemImg.setAttribute("OriginalImageHeight", arraydivc.OriginalImageHeight);
        elemImg.setAttribute("OriginalImageWidth", arraydivc.OriginalImageWidth);
       
        element.appendChild(elemImg);
//        elemImg.setAttribute("src", arraydivc.Url);
       
      
       elemImg.setAttribute("src", 'data:image/png;base64,' + arraydivc.imageBase64);
    
        $( "#sign" + arraydivc.Id ).click(function() {
        	var idd=$(this).attr('SignId');
        	document.getElementById("hd_AnnotationIndex").value = 7;
        	//document.getElementById("hd_SignaturePin").value =$(this).attr('gupcxidsn');
        	//document.getElementById("hd_SignaturePin").value =$(this).attr('gupcxidsn');
        	document.getElementById("hd_SignatureId").value =idd;
        	document.getElementById('hd_AutomaticSignatureImageName').value='data:image/png;base64,' + $(this).attr('imgbyte');
        	document.getElementById('hd_SignatureType').value='' + $(this).attr('signType');
        	});

    }
    
 
}

function GetMaxScale(originalHeight, originalWidth, divHeight, divWidth) {
    var heightScale = originalHeight / divHeight;
    var widthScale = originalWidth / divWidth;
    maxScale = heightScale > widthScale ? heightScale : widthScale;
    return maxScale;
}


/****************************************************************Copied From VIPViewer.html*************************************************************************************************/


function Printfunc(doc) {
	var objFra = document.createElement('iframe');   // CREATE AN IFRAME.
objFra.style.visibility = "hidden";    // HIDE THE FRAME.
objFra.src = doc;                      // SET SOURCE.
document.body.appendChild(objFra);  // APPEND THE FRAME TO THE PAGE.
objFra.contentWindow.focus();       // SET FOCUS.
objFra.contentWindow.print();      // PRINT IT.
}

function PrintMainMethod(withBarcode, withWatermark){
		$("body").addClass("loading");
	$('.abcmodal').fadeIn(100);
	$('.overlay').fadeIn(100);
		$("#printbar").addClass("hidden");
		$("#print").removeClass("toggled");
	var pdfFilePath = document.getElementById("hd_PdfFilePath").value;
	var pdfPathFolders = pdfFilePath.split("/");
	var pdfFileName = pdfPathFolders[pdfPathFolders.length - 3] + "/" + pdfPathFolders[pdfPathFolders.length - 2] + "/" + pdfPathFolders[pdfPathFolders.length - 1];

		  var UserToken=$("#UserToken").val();
	    var itemId=$('#itemIdHidden').val();
	  var ctsAttachmentId=$('#attachmentIdHidden').val();
	  var folderId=$('#folderIdHidden').val();
	  var ctsUserId=$("#ctsUserId").val();
	var ctsDepartmentID=$("#ctsDepartmentID").val();
	  var transferId=$('#transferIdHidden').val();
	  var language=$("#hd_Language").val();
	 	  
		        	 var urll= "EctsPDFC?C=PrintAttachmentFuntion&csDocId="
					   +itemId+"&documentId="+folderId+"&transferId="+transferId+"&ctsAttachmentId="+ctsAttachmentId
					   +"&withWatermark="+withWatermark+"&withBarcode="+withBarcode; 
	               
	      		$.ajax({
	      	        url: urll,
	      	        cache: false,
	      	
	                	          success: function(data){
	                	        	  
	                	        	  if(data==""){
		                      	    	  Alert(resources_noPermissionOnAttachment);
		                      	    	  $("body").removeClass("loading");
		                                  $('.abcmodal').fadeOut(500);
		                                  $('.overlay').fadeOut(500);
		                      	    	  return;
		                      	      }  	
	                	        	  
	                	        	  
	                	        	data=JSON.parse(data.dataa);
	                	        	
		    
		      var filewithPath=$("#ES_CONTEXT").val()+"/temp/"+data.pdfUrl;
	   
	      window.open(filewithPath);
	      $("body").removeClass("loading");
	      $('.abcmodal').fadeOut(500);
	      $('.overlay').fadeOut(500);
		          },
		  error: function(XMLHttpRequest, textStatus, errorThrown) {
			
			  $("body").removeClass("loading");
	      $('.abcmodal').fadeOut(500);
	      $('.overlay').fadeOut(500);
		    
		  }

			  });
		
}

function DownloadOriginal(){
	$("body").addClass("loading");
$('.abcmodal').fadeIn(100);
$('.overlay').fadeIn(100);
	$("#printbar").addClass("hidden");
	$("#print").removeClass("toggled");
var pdfFilePath = document.getElementById("hd_PdfFilePath").value;
var pdfPathFolders = pdfFilePath.split("/");
var pdfFileName = pdfPathFolders[pdfPathFolders.length - 3] + "/" + pdfPathFolders[pdfPathFolders.length - 2] + "/" + pdfPathFolders[pdfPathFolders.length - 1];

	  var UserToken=$("#UserToken").val();
    var itemId=$('#itemIdHidden').val();
  var ctsAttachmentId=$('#attachmentIdHidden').val();
  var folderId=$('#folderIdHidden').val();
  var ctsUserId=$("#ctsUserId").val();
var ctsDepartmentID=$("#ctsDepartmentID").val();
  var transferId=$('#transferIdHidden').val();
  var language=$("#hd_Language").val();
 	  
	        	 var urll= "EctsPDFC?C=DownloadOriginalAttachment&csDocId="
				   +itemId+"&documentId="+folderId+"&transferId="+transferId+"&ctsAttachmentId="+ctsAttachmentId+"&DownloadSignedDocument=false"
				   ; 
               
      		$.ajax({
      	        url: urll,
      	        cache: false,
      	
                	          success: function(data){
                	        	  
                	        	  if(data==""){
	                      	    	  Alert(resources_noPermissionOnAttachment);
	                      	    	  $("body").removeClass("loading");
	                                  $('.abcmodal').fadeOut(500);
	                                  $('.overlay').fadeOut(500);
	                      	    	  return;
	                      	      }  	
                	        	  
                	        	  
                	        	data=JSON.parse(data.dataa);
                	        	
	    
	      var filewithPath=$("#ES_CONTEXT").val()+"/temp/"+data.pdfUrl;
   
      window.open(filewithPath);
      $("body").removeClass("loading");
      $('.abcmodal').fadeOut(500);
      $('.overlay').fadeOut(500);
	          },
	  error: function(XMLHttpRequest, textStatus, errorThrown) {
		
		  $("body").removeClass("loading");
      $('.abcmodal').fadeOut(500);
      $('.overlay').fadeOut(500);
	    
	  }

		  });
	
}

function DownloadSignedDocument(){
	$("body").addClass("loading");
$('.abcmodal').fadeIn(100);
$('.overlay').fadeIn(100);
	$("#printbar").addClass("hidden");
	$("#print").removeClass("toggled");
var pdfFilePath = document.getElementById("hd_PdfFilePath").value;
var pdfPathFolders = pdfFilePath.split("/");
var pdfFileName = pdfPathFolders[pdfPathFolders.length - 3] + "/" + pdfPathFolders[pdfPathFolders.length - 2] + "/" + pdfPathFolders[pdfPathFolders.length - 1];

	  var UserToken=$("#UserToken").val();
    var itemId=$('#itemIdHidden').val();
  var ctsAttachmentId=$('#attachmentIdHidden').val();
  var folderId=$('#folderIdHidden').val();
  var ctsUserId=$("#ctsUserId").val();
var ctsDepartmentID=$("#ctsDepartmentID").val();
  var transferId=$('#transferIdHidden').val();
  var language=$("#hd_Language").val();
 	  
	        	 var urll= "EctsPDFC?C=downloadsigneddoc&csDocId="
				   +itemId+"&documentId="+folderId+"&transferId="+transferId+"&ctsAttachmentId="+ctsAttachmentId+"&DownloadSignedDocument=true"
				   ; 
               
      		$.ajax({
      	        url: urll,
      	        cache: false,
      	
                	          success: function(data){
                	        	  
                	        	  if(data==""){
	                      	    	  Alert(resources_noPermissionOnAttachment);
	                      	    	  $("body").removeClass("loading");
	                                  $('.abcmodal').fadeOut(500);
	                                  $('.overlay').fadeOut(500);
	                      	    	  return;
	                      	      }  	
                	        	  
                	        	  
                	        	data=JSON.parse(data.dataa);
                	        	
	    
	      var filewithPath=$("#ES_CONTEXT").val()+"/tmp/"+data.pdfUrl;
   
      window.open(filewithPath);
      $("body").removeClass("loading");
      $('.abcmodal').fadeOut(500);
      $('.overlay').fadeOut(500);
	          },
	  error: function(XMLHttpRequest, textStatus, errorThrown) {
		
		  $("body").removeClass("loading");
      $('.abcmodal').fadeOut(500);
      $('.overlay').fadeOut(500);
	    
	  }

		  });
	
}

	
	function PrintWithoutAnnotations(){
	  var pdfFilePath = document.getElementById("hd_PdfFilePath").value;
		 //console.log("Print with out annotations: "+pdfFilePath);
		
		 var filewithPath=$("#ES_CONTEXT").val()+pdfFilePath;
    Printfunc(pdfFilePath);
  

  
	}
	
	
	

/*88888888888888888888888888888888888888888888888888888888888888888888888888888888888888*/
function openAnnotViewer(itemId, AttachmentId,pageId)
{
	debugger
	var parentIframeWindow=window.parent.document.getElementById("attachmentdiv-"+itemId);
	if(parentIframeWindow!=null)
		parentIframeWindow.remove();
	
	var UserToken= $("#UserToken").val();
	var Language=$("#hd_Language").val();
	
	if($('#comingFromHidden').val()=="ERP"){
	   if(pageId==""){
			window.parent.document.getElementById("frmGrid").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'"+"&viewMode="+$('#viewModeHidden').val()+"&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val();
	   }else{
			window.parent.document.getElementById("frmGrid").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'"+"&viewMode="+$('#viewModeHidden').val()+"&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val()+"#page="+pageId;
	   }
	}
	else if($('#comingFromHidden').val()=="VIPViewer"){
	   if(pageId==""){
			window.parent.document.getElementById("viewerIframe").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'"+"&viewMode="+$('#viewModeHidden').val()+"&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val();
	   }else{
			window.parent.document.getElementById("viewerIframe").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'"+"&viewMode="+$('#viewModeHidden').val()+"&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val() +"#page="+pageId;
	   } 
	}
	else if($('#comingFromHidden').val()=="MobileViewer"){
	   if(pageId==""){
			window.parent.document.getElementById("AttachmentsIframe").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val();
	   }else{
			window.parent.document.getElementById("AttachmentsIframe").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val()+"#page="+pageId;
	   } 
	}
	else if($('#comingFromHidden').val()=="DMS"){
	   if(pageId==""){
		   window.parent.document.getElementById("viewerFrame").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId='"+itemId+"'&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'" + "&nodeId=" + $("#hd_nodeId").val();
	   }else{
		   window.parent.document.getElementById("viewerFrame").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId='"+itemId+"'&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&nodeId=" + $("#hd_nodeId").val()+"#page="+pageId;

	   } 
	}
	else{
	   if(pageId==""){
		   window.parent.document.getElementById("iframe_container_inside").src= "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'"+"&viewMode="+$('#viewModeHidden').val()+"&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val();
	   }else{
			window.parent.document.getElementById("iframe_container_inside").src = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+AttachmentId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+ $('#documentModeHidden').val()+"'"+"&folderId="+ $('#folderIdHidden').val()+"&documentId="+ $('#folderIdHidden').val()+"&transferId="+ $('#transferIdHidden').val()+"&comingFrom='"+$('#comingFromHidden').val()+"'"+"&viewMode="+$('#viewModeHidden').val()+"&documentCategory=" + $("#documentCategoryHidden").val()+"&isApproveRequired=" + $("#isApproveRequired").val()+"&laodAttachmentSideBar=" + $("#laodAttachmentSideBar").val()+"&loadPagesSideBar=" + $("#loadPagesSideBar").val()+"&loadVersionsSideBar=" + $("#loadVersionsSideBar").val()+"&versionViewMode="+$('#versionViewModeHidden').val()+"#page="+pageId;
	   } 
   }
}                              	

 
        





    


function SeeAllSignaturesOnThisFile() {  
	var viewerOpenMode=0;
	var ItemGuid=  "";          //'$("[id$='ItemGuidHiddenField']").val();
	   var csdocsId=$("#itemId").val();
	  var attachmentId=$('#attachmentIdHidden').val();
	var lang=$("#hd_Language").val();
    var url = "ShowPage?Template=apps/ects/pdfjs/viewerc/templates/SeeAllSignaturesofAttachement.html&CSRFId=${CSRFId}&UseFM=yes&language=" + lang + "&mode=" + viewerOpenMode + "&ItemGuid=" + ItemGuid +"&csdocsId="+csdocsId+"&attachmentId="+attachmentId;
    var width = $(window).width() * 0.5;
    var height = $(window).height() * 0.75;
   
    if (height < 500) {
        height = 500;
    }
    if (width < 350) {
        width = 350;
    }
    OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_SeeAllSignaturesOnThisFile, function (result, data) {
        CallWebMethod("EctsPdfjsViewerConnector?C=RefreshSignature", "", function (msg) {
            if (msg.d != "exception") {
               // ClearSignatures();
                if (msg.d != "") {
                 //   allSignatures = msg.d;
                } else {
                 //   allSignatures = [];
                }
                //DrawSignatures(signatures);
             //   RefreshSignatureDiv();
            }
        }, function (error) {

        });
    });
}
           

function ManageSignatures_Click() {  // In manageSignatures.html , chnaged #SelectAllCheckBox to .SelectAllCheckBox,AddEditSignature.js:: And Also on function onSaveSignature(data) docURI : parent.parent.GetQueryVariable("id") is changed to  docURI : parent.GetQueryVariable("id"),
	var viewerOpenMode=0;
	var ItemGuid=  "";          //'$("[id$='ItemGuidHiddenField']").val();
	
	var lang=$("#hd_Language").val();
    var url = "ShowPage?Template=apps/ects/pdfjs/viewerc/templates/ManageSignatures.html&CSRFId=${CSRFId}&UseFM=yes&language=" + lang + "&mode=" + viewerOpenMode + "&ItemGuid=" + ItemGuid;
    var width = $(window).width() * 0.90;
    var height = $(window).height() ;
   
        
    if (height < 500) {
        height = 500;
    }
    if (width < 350) {
        width = 350;
    }
    
    OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_ManageSignatures, function (result, data) {
        CallWebMethod("EctsPdfjsViewerConnector?C=RefreshSignature", "", function (msg) {
            if (msg.d != "exception") {
               // ClearSignatures();
                if (msg.d != "") {
                 //   allSignatures = msg.d;
                } else {
                 //   allSignatures = [];
                }
                //DrawSignatures(signatures);
             //   RefreshSignatureDiv();
            }
        }, function (error) {

        });
    });
}

function open_lc_images(){
	debugger;
	 $('.signature-drawing').prop("hidden",false);
		  $('#addSign').modal('toggle');
		  console.log('تم اختيار: التوقيع المباشر');
		  
		  type=2;
		 var snapshott=null;
			 var toolbarPositionn='top';
	     	 var toolss= [
	                 	  LC.tools.Pencil,
	                 	  LC.tools.Eraser
	                 	];
	     	
		 var ES_CONTEXT = $("#ES_CONTEXT").val();
	 mylc=LC.init(document.getElementsByClassName("signature-drawing")[0], {
		        imageURLPrefix: ES_CONTEXT+'/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images',
		        snapshot:snapshott ,//JSON.parse(localStorage.getItem('drawing')),//JSON.parse(annotation.HandWriting),
		        toolbarPosition: toolbarPositionn,
		        tools:toolss,
		        defaultStrokeWidth: 2,
		        strokeWidths: [1, 2, 3, 5, 30]
		      });
		 
		/*  $('.literally').css("width", "400px");
	   $('.literally').css("height",  "300px"); */
	   $('.literally').css("z-index", 1000);
	//   lc.setImageSize(null, 800);
	}
	     function SaveSignature(){
		debugger;
        if( ValidateAddSignatureForm() ){
			debugger;
			var signatureData="";
        	 signatureData=	 mylc.getImage().toDataURL();
		    
        var  data = {
                signatureName:  $("#name-signature").val(),
                signaturePin:  $("#pin-signature").val(),
                signatureType: $("#typeSign-mf").val(),
                signatureData: signatureData,
				type:type,
				//FilePath: document.getElementById('SigFileUploadField').value,
				//fileToUpload: document.getElementById('SigFileUploadField').files[0]				
            };
           var postedData = JSON.stringify(data);
           var postedData = JSON.stringify(data);
           $.ajax({
                   type: "POST",
                   url: "EctsPDFC?C=SaveSignatureData",
                   data:{"data" :postedData},
                   processData: true,
                   error: function (xhr) {
                   }
               }).then(function (msg) {
            	   var result = msg.d;
           		if (result != "exception")
           		{
           			ClearAddSignatureForm();
           			$('#addSign').modal('toggle');
           		}
           		else
           		{
           			// alert(resources_SignatureTypeError);
					Swal.fire({
						title: resources_SignatureTypeError,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
					});
           		}
            	   
            	   
               }).fail(function (xhr) {
                   alert(xhr);
               });
        
        }  
          	
         }
 
         function ValidateAddSignatureForm() {
			debugger;
        		if($('#name-signature').val()=='' || $('#pin-signature').val()=='' ||(($('#ImageUrl').val() == '' || $('#ImageUrl').val() == null) && type == 1))
        		 {
        	       // alert(resources_FillMandatoryFields);
        	       Swal.fire({
						title: resources_FillMandatoryFields,
						showCloseButton: true,
					});
        	        return false;
        	    } 
				else if(mylc.getImage()==null && type == 2){					
        	    	// alert(resources_PleaseDrawSignature); 
					Swal.fire({
						title: resources_PleaseDrawSignature,
						showCloseButton: true,
					});
        	    }
				else {
        	       
        	      
        	        return true;
        	    }
        	    

        	    
        	}
function ClearAddSignatureForm(){
        		$("#name-signature").val("");
        		$("#pin-signature").val("");
        		$("#typeSign-mf").val("signature");
				$("#ImageUrl").val("");
				$("#SigFileUploadField").val("");
        	}
                              	
                              	
                              	
                              	
function generateCertficate_click()// In GenerateCertificate.js ,window.parent.parent.alertMessage is changed to window.parent.alertMessage in function validateBeforeGenerate()
{
    var width = $(window).width() * 0.50;
    var height = $(window).height() * 0.93;
    if (height < 400) {
        height = 400;
    }
    if (width < 400) {
        width = 400;
    }
    var url = "GetRecords?Template=apps/ects/pdfjs/viewerc/templates/GenerateCertificate.html&CSRFId=${CSRFId}&UseFM=yes";
    OpenDialog('DialogIframe', 'DialogDiv', url, width, height, "${tr.generateCertificate}", function (result, data) {
        
    }, false);	
}

 function openMenu(evt, actionName) {
        if (actionName != 'FileTabUl') {
            document.getElementById('FileTabUl').style.display = "none";
        }
        var i, tabcontent, tablinks;
        tabcontent = document.getElementsByClassName("tabcontent");
        for (i = 0; i < tabcontent.length; i++) {
            tabcontent[i].style.display = "none";
        }
        tablinks = document.getElementsByClassName("tablinks");
        for (i = 0; i < tablinks.length; i++) {
            tablinks[i].className = tablinks[i].className.replace(" active", "");
        }
        document.getElementById(actionName).style.display = "block";
        evt.currentTarget.className += " active";
    }


    function SetSVGIcons() {
        $("[resourceicon]").each(function () {
            $(this).append(window[$(this).attr("resourceicon")]);
        });
    }
                              	
    function LoadBarStamp(imagePath) {
		debugger;
    	var ele =parent.document.getElementById('referenceNumber');
    	if(ele == null)
    		ele =parent.document.getElementById('ReferenceNumberHidden');
    	var referenceNumber =ele.value
    	if(referenceNumber != null && referenceNumber != "" && referenceNumber != undefined){
    	 $("body").addClass("loading");
         $('.abcmodal').fadeIn(100);
         $('.overlay').fadeIn(100);
         
    	$.ajax({
	        url: 'CTSC?C=GetBarcode&token=&transferId=' + $("#transferIdHidden").val() +'&documentId=' + $('#folderIdHidden').val() + '&loadContent=false',
	        cache: false
	    }).then(function (data) {
	       if(typeof(data.BC_URI) != "undefined")	
    	   {
	    	   $('#BarcodeAnnotation_Button').css("display", "block");
		       $('#hd_BarcodeImageName').val(data.BC_URI);
		      
		       document.getElementById("hd_AnnotationIndex").value = 1;//stamp
		        document.getElementById("hd_SelectedAnnotationName").value = imagePath+$("#hd_BarcodeImageName").val();
		      
		        $("body").removeClass("loading");
                $('.abcmodal').fadeOut(500);
                $('.overlay').fadeOut(500);
		       
    	   }else
	    	{
    		   
    		   $("body").removeClass("loading");
               $('.abcmodal').fadeOut(500);
               $('.overlay').fadeOut(500);
    		   
    		  Alert(resources_Error);
    		  
	    	
	    	}
	        });
    	
    	}else{
    	    swal({
    	        title: resource_notSaved,
    	        text: resource_NotSavedYet,
    	        confirmButtonText: resources_Ok,
    	        confirmButtonColor: "#3498DB",
    	        customClass: "ButtonFullWidth",
    	        cancelButtonText: resources_Cancel
    	    });
    	}
    	
    	
    	
    	
  
    }          
    
    function LoadSTCSignStamp(imagePath) {
    	
   	 $("body").addClass("loading");
        $('.abcmodal').fadeIn(100);
        $('.overlay').fadeIn(100);
        
   	$.ajax({
	        url: 'CTSC?C=getstcstamp&token=&transferId=' + $("#transferIdHidden").val() +'&documentId=' + $('#folderIdHidden').val() + '&loadContent=false',
	        cache: false
	    }).then(function (data) {
	       if(typeof(data.BC_URI) != "undefined")	
   	   {
	    	//   $('#BarcodeAnnotation_Button').css("display", "block");
		       $('#hd_STCSignImageName').val(data.BC_URI);
		      
		       document.getElementById("hd_AnnotationIndex").value = 111;//stamp
		        document.getElementById("hd_SelectedAnnotationName").value = imagePath+$("#hd_STCSignImageName").val();
		      
		        $("body").removeClass("loading");
               $('.abcmodal').fadeOut(500);
               $('.overlay').fadeOut(500);
		       
   	   }else
	    	{
   		   
   		   $("body").removeClass("loading");
              $('.abcmodal').fadeOut(500);
              $('.overlay').fadeOut(500);
   		   
   		  Alert(resources_Error);
   		  
	    	
	    	}
	        });
   
   	
   	
   	
   	
 
   } 
    
    function getUserSignatures(){
    	
    	 $("body").addClass("loading");
         $('.abcmodal').fadeIn(100);
         $('.overlay').fadeIn(100);
         var data = {
         		token: $("#hd_ContactId").val()
         		
         	};
         
         $.ajax({
			  url: "EctsPDFC?C=getusersignatures",
			  data:data,
	     	 type: "POST",
	       
	          success: function(data){
	        	  DrawSignatures(data); 
	       	       getUserSignaturesDone=1;
	       	       $("body").removeClass("loading");
	               $('.abcmodal').fadeOut(500);
	               $('.overlay').fadeOut(500);
	        	 
	         },
       	  error: function(XMLHttpRequest, textStatus, errorThrown) {
       		
       		  $("body").removeClass("loading");
                $('.abcmodal').fadeOut(500);
                $('.overlay').fadeOut(500);
     		   
       		  Alert("Error");

       	  }

       		  });
         
    	
    }
    
    function getAttachmentsofcurrentCorrespondence(){
    	
   	// $("body").addClass("loading");
      //  $('.abcmodal').fadeIn(100);
        //$('.overlay').fadeIn(100);
        var data = {
        		documentId: $("#folderIdHidden").val(),
        		transferId: $("#transferIdHidden").val(),
        		viewMode: $("#viewModeHidden").val()
        		
        	};
        $.ajax({
			  //http://fbadaa74.ngrok.io
			  url: "EctsPDFC?C=getallattachmentsofcorres",
			  data:data,
	     	 type: "POST",
	       
	          success: function(data){
	        	
	        
      	        	DrawAttachments(data); 
      	        getAttachofcurrentCorrDone=1;
      	     //  $("body").removeClass("loading");
              //$('.abcmodal').fadeOut(500);
              //$('.overlay').fadeOut(500);
   		   
	        	 
	         },
        	  error: function(XMLHttpRequest, textStatus, errorThrown) {
        		
        	//	  $("body").removeClass("loading");
              //   $('.abcmodal').fadeOut(500);
                // $('.overlay').fadeOut(500);
      		   
        		  Alert("Error");

        	  }

        		  });
    	
   }
    
    

    function DrawAttachments(data) {
    	
    
        var attachDiv = $("#sidebarContent3");
        var myElement;
        
        for (var i = 0; i < data.length; i++) {
        	var arraydivc = data[i];
            var classnamee="file-name";
         if(arraydivc.id===$('#attachmentIdHidden').val()){
        	 classnamee="file-name selectedFile";
         }
            var attachdivS22='<div title="'+arraydivc.name+'" id="attach'+arraydivc.id+'" class="'+classnamee+'" align="center" attachId="'+arraydivc.id+'"  csDocId="'+arraydivc.csDocId+'">'
          +arraydivc.name+'<br><small>'+arraydivc.creationDate+'</small></div>';
                          
          
          $("#sidebarContent3").append(attachdivS22);

          if(arraydivc.id===$('#attachmentIdHidden').val()){
	       myElement =  arraydivc.id;
          }
         
            $( "#attach" + arraydivc.id ).click(function() {
            	var attachId=$(this).attr('attachId');
            
          var csDocId=$(this).attr('csDocId');
          
          $("#laodAttachmentSideBar").val("true");
          openAnnotViewer(csDocId ,attachId,"" );
          
            	});
        }
        
        var topPos = $("#attach" + myElement).offset().top;
        topPos=topPos+50;
        var h = window.innerHeight;
      
        debugger;
        if(topPos>h)
        document.getElementById('sidebarContent3').scrollTop = topPos;
        
    }
    
    function getVersionsofcurrentAtatch(){
    	
       	// $("body").addClass("loading");
          //  $('.abcmodal').fadeIn(100);
            //$('.overlay').fadeIn(100);
            var data = {
            		attachmentId: $("#attachmentIdHidden").val(),
            		csdocId: $("#itemIdHidden").val(),
            		viewMode: $("#viewModeHidden").val()
            		
            	};
            $.ajax({
    			  //http://fbadaa74.ngrok.io
    			  url: "EctsPDFC?C=getallversionsofattach",
    			  data:data,
    	     	 type: "POST",
    	       
    	          success: function(data){
    	        	
    	        
          	        	DrawVersions(data); 
          	        	getVersionsofAttachDone=1;
          	     //  $("body").removeClass("loading");
                  //$('.abcmodal').fadeOut(500);
                  //$('.overlay').fadeOut(500);
       		   
    	        	 
    	         },
            	  error: function(XMLHttpRequest, textStatus, errorThrown) {
            		
            	//	  $("body").removeClass("loading");
                  //   $('.abcmodal').fadeOut(500);
                    // $('.overlay').fadeOut(500);
          		   
            		  Alert("Error");

            	  }

            		  });
        	
       }
        
        

        function DrawVersions(data) {
        	
        
            var attachDiv = $("#sidebarContent4");
            var myElement;
            var totalVersions=data.length;
            for (var i = 0; i < data.length; i++) {
            	debugger;
            	var arraydivc = data[i];
                var classnamee="file-name";
             if(arraydivc.id===$('#itemIdHidden').val()){
            	 classnamee="file-name selectedFile";
             }
                var attachdivS22='<div title="'+arraydivc.name+'" id="version'+arraydivc.id+'" class="'+classnamee+'" '
                +' csDocId="'+arraydivc.id+'" isLatest="'+arraydivc.isLatest+'">'
           //   +arraydivc.name+' <br>'
              +'<span>'+resources_VersionNumber+': </span><small>'+totalVersions+'</small>'
              +'<br><small>'+arraydivc.creationDate+'</small>'
              +'<br><small><span>'+resources_userName+': </span>'+arraydivc.userName+'</small></div>';
                              
              
              $("#sidebarContent4").append(attachdivS22);

              if(arraydivc.id===$('#itemIdHidden').val()){
    	       myElement =  arraydivc.id;
              }
              totalVersions--;
                $( "#version" + arraydivc.id ).click(function() {
                	var attachId=$("#attachmentIdHidden").val();
                
              var csDocId=$(this).attr('csDocId');
              if(csDocId!=$('#itemIdHidden').val())
              {
             
              $("#loadVersionsSideBar").val("true");
              
              if($(this).attr('isLatest')==="false")
              $('#versionViewModeHidden').val("true");
              else
            	  $('#versionViewModeHidden').val("false");
              
              openAnnotViewer(csDocId ,attachId,"" );
              
              }
                	});
            }
            
            var topPos = $("#version" + myElement).offset().top;
            topPos=topPos+50;
            var h = window.innerHeight;
          
          
            if(topPos>h)
            document.getElementById('sidebarContent4').scrollTop = topPos;
            
        }
