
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
var isIEAndAboveEight = bowser.msie == true && bowser.name == 'Internet Explorer' && bowser.version != "8.0" && bowser.version != "7.0" && bowser.version != "6.0";
var isIE = bowser.msie == true || bowser.name == 'Internet Explorer';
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
    swal({
        title: title,
        text: message,
        confirmButtonText: confirmButtonText,
        confirmButtonColor: "#3498DB",
        customClass: "ButtonFullWidth",
        cancelButtonText: resources_Cancel
    });
}

function confirmMessage(title, message, confirmButtonText, closeOnConfirmation, confirmFunction, cancelFunction) {
    swal({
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
        width: 'auto',
        height: 'auto',
        maxHeight: height,
        maxWidth: width,
        modal: true,
        fluid: true,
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
        element.className = "signatureee";
        element.setAttribute("align", "center");
        element.style.width = "127px";
     //   element.style.height = "106px";
      //  element.setAttribute("background-color", "white");
    //    element.style.background = "white";
        element.setAttribute("SignId", arraydivc.Id);
        element.setAttribute("imgbyte", arraydivc.imageBase64);
        element.setAttribute("gupcxidsn", arraydivc.Pin);
        element.setAttribute("gukddpaaw", arraydivc.KeyStorePassword);
       
        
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
        	document.getElementById("hd_SignaturePin").value =$(this).attr('gupcxidsn');
        	
        	document.getElementById('hd_AutomaticSignatureImageName').value='data:image/png;base64,' + $(this).attr('imgbyte');
        	});

    }
    
 
}

function GetMaxScale(originalHeight, originalWidth, divHeight, divWidth) {
    var heightScale = originalHeight / divHeight;
    var widthScale = originalWidth / divWidth;
    maxScale = heightScale > widthScale ? heightScale : widthScale;
    return maxScale;
}



