var isThumbnailPartCollapsed = false;
var arrayOfSignature = new Array();
var arrayDivSign = new Array(); // array contains all signatures in the picture library
var sigInfo; //Object Signature
var leftImage = 0; //X big image
var topImg = 0; //Y big image
var rightImg = 0;
var bottomImg = 0;
var x = 0;
var y = 0;
var counter = 0;
var maxScale;
var originalWidth;
var originalHeight;
var currentSignature = null;
var scrollTop;
var scrollLeft;
var fromSignAll = false;
var dateSig = new Date().getTime();

function DrawSignatures(arrayDiv) {
    var signaturePart = document.getElementById("SignatureUl");
    var signatureLi = document.createElement('li');
    signaturePart.appendChild(signatureLi);
    var sigDiv = document.createElement('div');
    signatureLi.appendChild(sigDiv);
    for (i = 0; i < arrayDiv.length; i++) {
        var element = document.createElement("div");
        element.id = "drag" + Number(i + 1);
        element.className = "drag";
        element.setAttribute("align", "center");
        element.style.width = "115px";
        element.style.height = "115px";
        
        sigDiv.appendChild(element);
        var elemImg = document.createElement("img");
        idElem = "sig" + Number(i + 1);
        elemImg.setAttribute("id", idElem);
        GetMaxScale(arrayDiv[i].OriginalImageHeight, arrayDiv[i].OriginalImageWidth, 115, 115);
        elemImg.style.width = (parseInt(arrayDiv[i].OriginalImageWidth / maxScale)) + "px";
        elemImg.style.height = (parseInt(arrayDiv[i].OriginalImageHeight / maxScale)) + "px";
        elemImg.style.margin = "auto";
        elemImg.setAttribute("Guid", arrayDiv[i].Id);
        elemImg.setAttribute("title", arrayDiv[i].Name);
        elemImg.setAttribute("OriginalImageHeight", arrayDiv[i].OriginalImageHeight);
        elemImg.setAttribute("OriginalImageWidth", arrayDiv[i].OriginalImageWidth);
        element.appendChild(elemImg);
//        elemImg.setAttribute("src", arrayDiv[i].Url);
        elemImg.setAttribute("src", 'data:image/png;base64,' + arrayDiv[i].imageBase64);
    }
    MakeDraggableSign();
}

function GetMaxScale(originalHeight, originalWidth, divHeight, divWidth) {
    var heightScale = originalHeight / divHeight;
    var widthScale = originalWidth / divWidth;
    maxScale = heightScale > widthScale ? heightScale : widthScale;
    return maxScale;
}

//Clear Signatures for Signature part to draw it 
function ClearSignatures() {
    var signaturePart = document.getElementById("SignatureUl");
    if (signaturePart != null) {
        if (signaturePart.children != null) {
            var i = 0;
            for (i = signaturePart.children.length - 1; i >= 0; i--) {
                $(signaturePart.children[i]).remove();
            }
        }
    }
}

function MakeDraggableSign() {
    leftImage = $('[id$=CurrentPageImage]').position().left; //X big image
    topImg = $('[id$=CurrentPageImage]').position().top; //Y big image
    rightImg = $('[id$=CurrentPageImage]').width();
    bottomImg = $('[id$=CurrentPageImage]').height();
    var leftDrag;
    var topDrag;

    $(".drag").draggable({
        revert: 'invalid',
        helper: 'clone',
        scroll: false,
        containment: '#CurrentPageImage',
        appendTo: '#internalPageDiv',
        stop: function (ev, ui) {
            CloneDiv(ui);
        },
        start: function (event, ui) {
            if (ValidateSwapToSave()) {
                return false;
            }
        }
    });
    $("#internalPageDiv").droppable();
}

var imageClicked = false;

function Collapsed() {
    isThumbnailPartCollapsed = !isThumbnailPartCollapsed;
}

//var fromAddSignature = true;
//make drag viewable
function CloneDiv(ui, index, clonedSignature) {
    //fromAddSignature = true;
    counter++;
    dateSig = new Date().getTime();
    var page = GetSelectedViewerFilePage();
    var element = $(ui.helper.prevObject[0]).clone();
    element.addClass("tempclass");
    var imgSig = element[0].firstChild.src;
    element.attr("id", "cloneImg" + dateSig + counter);
    //alert("cloneImg" + dateSig + counter);
    currentSignatureDIVID = "cloneImg" + dateSig + counter
    $("#internalPageDiv").append(element);
    $(".tempclass").attr("id", "clonediv" + dateSig + counter);
    element.removeClass("tempclass");
    element.attr("class", "ui-resizable");

    //Get the dynamically item id
    var dragId = ui.helper.prevObject[0].id;
    draggedNumber = dragId.search(/drag([0-9])/);
    itemDragged = "dragged" + RegExp.$1;

    element.addClass(itemDragged);
    element.css("position", "absolute");
    var im = element.find('img');
    im.css("position", "absolute");
    im.css("margin", "auto");
    im.css("top", 0);
    im.css("bottom", 0);
    im.css("left", 0);
    im.css("right", 0);
    im.css("padding-left", 1);
    im.css("padding-right", 1);

    element.draggable({
        containment: '#CurrentPageImage',
        appendTo: '#signatureMainDiv',
        stop: function (ev, ui) {
            var divId = $(this).attr("id");
            var signature = jQuery.grep(arrayOfSignature, function (a) { return a.SigDivId == divId; });
            selectedSignature = signature[0];
            UpdateSignatureFromDiv(selectedSignature, $(this));
        }
    });

    var offsetTop = ui.helper.offset().top - document.getElementById('navigationBar').clientHeight - $('.selected-menu-tab').height() - 12;
    var offsetLeft = ui.position.left + 10;

    var pageDiv = GetPageDiv();
    scrollTop = pageDiv.parent().scrollTop();
    scrollLeft = pageDiv.parent().scrollLeft();
    offsetTop += scrollTop;
    var thumbnailWidth = $("#ThumbnailsDiv").width() + 7;

    if (typeof (clonedSignature) != "undefined") {
        offsetLeft = parseFloat(clonedSignature.PositionX);
        offsetTop = parseFloat(clonedSignature.PositionY);
        annotationHeight = parseFloat(clonedSignature.AnnotationHeight);
        annotationWidth = parseFloat(clonedSignature.AnnotationWidth);
        element.css("width", annotationWidth);
        element.css("height", annotationHeight);
    }

    element.css({ left: offsetLeft, top: offsetTop });

    im.click(function (e) {
        e.stopPropagation();
        SelectSignature($(this));
    });

    SelectSignature(im);

    $("#internalPageDiv").click(function () {
        if (!imageClicked) {
            $("#sig1_clicked").each(function () {
                $(this).parent().css("border", "0px");
                $(this).parent().resizable('destroy');
                $(this).attr("id", "sig1");
            });
        }
        imageClicked = false;
    });

    var pageId = page.PageIndex;
    if (typeof (index) != "undefined") {
        pageId = index;
    }

    sigInfo = new SignatureInfo();
    sigInfo.PageId = pageId;
    sigInfo.Id = im.attr("Guid");
    sigInfo.PageNumber = pageId;
    sigInfo.AnnotationHeight = parseFloat(element.css("height"));
    sigInfo.AnnotationWidth = parseFloat(element.css("width"));
    sigInfo.Url = imgSig;
    sigInfo.SigDivId = "clonediv" + dateSig + counter;
    sigInfo.ContainerSize = $('#CurrentPageImage').width() + ", " + $('#CurrentPageImage').height();
    sigInfo.OffsetTop = offsetTop;
    sigInfo.OffsetLeft = offsetLeft;
    sigInfo.PositionY = offsetTop;
    sigInfo.PositionX = offsetLeft;
    arrayOfSignature.push(sigInfo);
    var signatureDiv = $("#clonediv" + dateSig + counter);
    if (typeof (clonedSignature) == "undefined") {
        UpdateSignatureFromDiv(sigInfo, signatureDiv);
    }
    BindSignatureContextMenu(signatureDiv, ui);

    if (isPinEnabled && !fromSignAll) {
        OpenPinMessagePrompt(im, sigInfo);
    }
    if (fromSignAll) {
        sigInfo.EncryptedPin = clonedSignature.EncryptedPin;
    }
}

function OpenPinMessagePrompt(im, sigInfo) {
    messagePrompt(resources_SignaturePinPrompt, resources_SignatureEnterPin, resources_SignaturePinPrompt, "password", function (pin) {
    	if(pin == '')
    	{
    		confirmMessage(resources_Warning, resources_WrongPin, resources_Okay, false, function () { OpenPinMessagePrompt(im, sigInfo) }, function () { DeleteSignature(sigInfo) });
    		return;
    	}
        var data = {
            pin: pin,
            signatureEntryId: im.attr("Guid")
        }
        var params 	= JSON.stringify(data);
        params 		= JSON.parse(params);
        $.ajax({
            type: "POST",
            url: "ViewerConnector?C=CheckSignaturePin",
            data: params,
//            contentType: "application/json; charset=utf-8",
            dataType: "json",
            success: function (retVal) {
                if (retVal.d != "") {
                    sigInfo.EncryptedPin = retVal.d;
                    swal.close();
                }
                else {
                    if (pin != "") {
                        confirmMessage(resources_Warning, resources_WrongPin, resources_Okay, false, function () { OpenPinMessagePrompt(im, sigInfo) }, function () { DeleteSignature(sigInfo) });
                    }
                }
            },
            error: function (retVal) {
                DeleteSignature(sigInfo);
                alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
            }
        });
    },
    function () {
        DeleteSignature(sigInfo);
    }, false);
}

function generateCertficate_click()
{
    var width = $(window).width() * 0.50;
    var height = $(window).height() * 0.93;
    if (height < 400) {
        height = 400;
    }
    if (width < 400) {
        width = 400;
    }
    var url = "GetRecords?Template=apps/viewerc/templates/GenerateCertificate.html&CSRFId=${CSRFId}&UseFM=yes";
    OpenDialog('DialogIframe', 'DialogDiv', url, width, height, "${tr.generateCertificate}", function (result, data) {
        
    }, false);	
}


function SignAllContextButton_Click() {
    confirmMessage(resources_SignAll, resources_SignAllConfirmation, resources_Okay, true, function () {
        fromSignAll = true;
        var sig = currentSignature;
        for (var i = 1; i <= pagesCount; i++) {
            if (i != currentPageIndex) {
                var sigString = JSON.stringify(sig);
                var newSign = JSON.parse(sigString);
                CloneDiv(uiObject, i, newSign);
            }
        }
        HideSignatures();
        ShowSignature(currentPageIndex);
        fromSignAll = false;
    }, function () { });
}

function SelectSignature(signatureObject) {
    SelectNewAnnotation(null);
    ClearSelectionSignatures();
    if ($(signatureObject).attr("id") != "sig1_clicked") {
        var parentDiv = GetCloneDiv($(signatureObject));
        currentSignature = jQuery.grep(arrayOfSignature, function (a) { return a.SigDivId == parentDiv.attr("id"); });
        currentSignature = currentSignature[0];
        var originalHeight = parseInt($(signatureObject).attr("OriginalImageHeight"));
        var originalWidth = parseInt($(signatureObject).attr("OriginalImageWidth"));
        GetMaxScale(originalHeight, originalWidth, parseInt($(signatureObject[0].offsetParent).height()), parseInt($(signatureObject[0].offsetParent).width()));
        $(signatureObject).width((originalWidth / maxScale));
        //$(signatureObject).css("margin-top", "3px");
        //$(signatureObject).css("margin-left", "3px");
        $(signatureObject).height((originalHeight / maxScale));
        $(signatureObject).parent().css("border", "3px dotted #8d9c0c");
        $(signatureObject).parent().resizable();
        $(signatureObject).parent().resize(function () {
            if ($(signatureObject).offset().left + $(signatureObject).width() + 25 > $('#ImgViewer').width()) {
                $(signatureObject).width($(signatureObject).width() - (($(signatureObject).offset().left + $(signatureObject).width() + 25) - $('#ImgViewer').width()) + 2);
            }
            widthSign = $(signatureObject).parent().width();
            heightSign = $(signatureObject).parent().height();
            var parentDiv = GetCloneDiv($(signatureObject));
            var originalHeight = parseInt($(signatureObject).attr("OriginalImageHeight"));
            var originalWidth = parseInt($(signatureObject).attr("OriginalImageWidth"));
            GetMaxScale(originalHeight, originalWidth, parseInt($(parentDiv).height()), parseInt($(parentDiv).width()));
            $(signatureObject).width((originalWidth / maxScale));
            $(signatureObject).height((originalHeight / maxScale));
            if (typeof (parentDiv) != "undefined") {
                var divId = parentDiv.attr("id");
                var currentSignature = jQuery.grep(arrayOfSignature, function (a) { return a.SigDivId == divId; });
                UpdateSignatureFromDiv(currentSignature[0], $(this));
                $(signatureObject).attr("id", "sig1_clicked");
            }
        });
        $(signatureObject).attr("id", "sig1_clicked");
    }
    else {
        imageClicked = true;
    }
}

function ClearSelectionSignatures() {
    $("#internalPageDiv").find("#sig1_clicked").each(function () {
        $(this).parent().css("border", "0px");
        $(this).parent().resizable('destroy');
        $(this).attr("id", "sig1");
    });
}

function SignatureInfo() {
    this.PageNumber = 0;
    this.PageId = "";
    this.Id = "";
    this.Url = "";
    this.PositionX = 0;
    this.PositionY = 0;
    this.AnnotationWidth = 0;
    this.AnnotationHeight = 0;
    this.SigDivId = "";
    this.OffsetTop = 0;
    this.OffsetLeft = 0;
    this.AddSignature = function (signature) {
        arrayOfSignature.push(signature);
    }
}

function UpdateSignatureFromDiv(signature, signatureDiv) {
    var divWidth = signatureDiv.width();
    var divHeight = signatureDiv.height();
    var divX = signatureDiv[0].offsetLeft;
    var divY = signatureDiv[0].offsetTop;

    var pageImageElement = GetCurrentPageImg();
    var newAnnotationX = (divX - pageImageElement[0].offsetLeft) / deltaZoom;
    var newAnnotationY = (divY - pageImageElement[0].offsetTop) / deltaZoom;
    signature.PositionX = newAnnotationX;
    signature.PositionY = newAnnotationY;

    signature.AnnotationWidth = divWidth / deltaZoom;
    signature.AnnotationHeight = divHeight / deltaZoom;
}

function GetCloneDiv(element) {
    if (typeof (element) != "undefined") {
        var parentDiv = element.parent();
        if (typeof (parentDiv) != "undefined" && parentDiv.length > 0) {
            if (parentDiv[0].id.indexOf("clonediv") > -1) {
                return parentDiv;
            }
            else {
                return GetCloneDiv(parentDiv);
            }
        }
    }
}

function HideSignatures() {
    if (arrayOfSignature.length > 0) {
        for (var i = 0; i < arrayOfSignature.length; i++) {
            var divId = arrayOfSignature[i].SigDivId;
            var elem = document.getElementById(divId);
            if (elem != null) {
                elem.style.display = "";
                elem.style.display = "none";
            }
        }
    }
}

function ShowSignature(pageId) {
    HideSignatures();
    if (arrayOfSignature.length > 0) {
        for (var i = 0; i < arrayOfSignature.length; i++) {
            if (arrayOfSignature[i].PageId == pageId) {
                var signatureDiv = arrayOfSignature[i].SigDivId;
                var elem = document.getElementById(signatureDiv);
                if (elem != null) {
                    if (elem.style.display == "none") {
                        elem.style.display = "block";
                    }
                    elem.style.display = "block";
                }
            }
        }
    }
}

function DeleteSignatureContextButton_Click() {
	HideContextMenu();
    DeleteSignature(currentSignature);
}

function DeleteSignature(signature) {
    //remove from objects
    var index = arrayOfSignature.indexOf(signature);
    arrayOfSignature.splice(index, 1);

    //remove div
    console.log( $("#" + signature.SigDivId))
    $("#" + signature.SigDivId).remove();
}

function DeleteAllSignatures() {
    var signatureLength = arrayOfSignature.length;

    for (var i = 0; i < signatureLength; i++) {
        DeleteSignature(arrayOfSignature[0]);
    }
}
var uiObject;
function BindSignatureContextMenu(signatureDiv, ui) {
    signatureDiv.bind("contextmenu", function (event) {
        event.preventDefault();
        $("#SignatureContextMenu").css({
            top: event.pageY + "px",
            left: event.pageX + "px",
            display: "block"
        });
        SelectSignature($(signatureDiv.children()[0]));
        uiObject = ui;
    });
}

function UpdateSignatruesDivs(pageIndex) {
    for (var i = 0; i < arrayOfSignature.length; i++) {
        if (arrayOfSignature[i].PageId == pageIndex) {
            UpdateSignatureDivXYWH($("#" + arrayOfSignature[i].SigDivId), arrayOfSignature[i]);
        }
    }
}

function UpdateSignatureDivXYWH(signatureDiv, signature) {
    var currentPageImageElement = GetCurrentPageImg();
    var annotationDivWidth = signature.AnnotationWidth * deltaZoom;
    var annotationDivHeight = signature.AnnotationHeight * deltaZoom;
    var annotationDivX = (signature.PositionX * deltaZoom) + currentPageImageElement[0].offsetLeft;
    var annotationDivY = (signature.PositionY * deltaZoom) + currentPageImageElement[0].offsetTop;
    signatureDiv.css({ top: annotationDivY, left: annotationDivX, width: annotationDivWidth, height: annotationDivHeight });
    ResizeSignatureImage(signatureDiv);
}

function ResizeSignatureImage(signatureDiv) {
    var signatureImg = signatureDiv.children()[0];
    var originalHeight = parseInt($(signatureImg).attr("OriginalImageHeight"));
    var originalWidth = parseInt($(signatureImg).attr("OriginalImageWidth"));
    GetMaxScale(originalHeight, originalWidth, parseInt($(signatureDiv).height()), parseInt($(signatureDiv).width()));
    $(signatureImg).width((originalWidth / maxScale));
    $(signatureImg).height((originalHeight / maxScale));
}

function ManageSignatures_Click() {
	debugger
    var url = "ShowPage?Template=apps/viewerc/templates/ManageSignatures.html&CSRFId=${CSRFId}&UseFM=yes&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ItemGuid=" + $("[id$='ItemGuidHiddenField']").val();
    var width = $(window).width() * 0.5;
    var height = $(window).height() * 0.75;
    if (height < 500) {
        height = 500;
    }
    if (width < 350) {
        width = 350;
    }
    OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_ManageSignatures, function (result, data) {
        CallWebMethod("ViewerConnector?C=RefreshSignature", "", function (msg) {
            if (msg.d != "exception") {
                ClearSignatures();
                if (msg.d != "") {
                    allSignatures = msg.d;
                } else {
                    allSignatures = [];
                }
                //DrawSignatures(signatures);
                RefreshSignatureDiv();
            }
        }, function (error) {

        });
    });
}

function ClearPageSignatures_Click() {
    var count = 0;
    var page = GetSelectedViewerFilePage();
    page = page.PageIndex;
    for (var i = arrayOfSignature.length - 1; i >= 0; i--) {
        if (page === arrayOfSignature[i].PageNumber) {
            count++;
            break;
        }
    }
    if (count === 0) {
        alertMessage(resources_Warning, resources_NoSignaturesToRemove, resources_Okay);
    } else {
        confirmMessage(resources_ClearPageSignatures, resources_DeleteCurrentPageSignaturesConfirmation, resources_Okay, true, function () {
            if (arrayOfSignature.length > 0) {
                RemoveSignaturesByPageNumber(page);
                //for (var i = arrayOfSignature.length - 1; i >= 0; i++) {
                //    if (typeof (arrayOfSignature[i].Deleted) != "undefined")
                //        DeleteSignature(arrayOfSignature[i]);
                //}
            }
        }, function () { });
    }
}

function RemoveSignaturesByPageNumber(pageIndex) {
    for (var i = arrayOfSignature.length - 1; i >= 0; i--) {
        if (pageIndex == arrayOfSignature[i].PageNumber) {
            //arrayOfSignature[i].Deleted = true;
            DeleteSignature(arrayOfSignature[i]);
        }
    }
}

function ClearAllSignatures_Click() {
    if (arrayOfSignature.length === 0) {
        alertMessage(resources_Warning, resources_NoSignaturesToRemove, resources_Okay);
    } else {
        confirmMessage(resources_ClearAllSignatures, resources_DeleteAllSignaturesConfirmation, resources_Okay, true, function () {
            DeleteAllSignatures();
        }, function () { });
    }
}

/////////////////// Topaz ///////////////////

/*function OpenTopaz_Click() {
    if (!ValidateSwapToSave()) {
        if (isPinEnabled) {
            messagePrompt(resources_TopazPin, resources_EnterTopazPin, resources_Pin, "password", function (pin) {
                var data = {
                    pin: pin
                }
                var params = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: "EverSuiteViewer.aspx/CheckPadPin",
                    data: params,
                    contentType: "application/json; charset=utf-8",
                    dataType: "json",
                    success: function (retVal) {
                        if (retVal.d == "success") {
                            OpenTopazSelection();
                        }
                        else {
                            alertMessage(resources_Warning, resources_WrongPin, resources_Okay);
                        }
                    },
                    error: function (retVal) {
                        alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
                    }
                });
            },
           function () {
               alertMessage(resources_Warning, resources_EnterPinBeforeContinuing, resources_Okay);
           });
        }
        else {
            OpenTopazSelection();
        }
    }
}*/

function OpenSelection(releaseFunction) {
    if (jcrop_api == null) {
        var selectedPage = GetSelectedViewerFilePage();
        var currentImgElement = GetCurrentPageImg();
        var width = selectedPage.PageImageWidth;
        var height = selectedPage.PageImageHeight;

        currentImgElement.Jcrop({
            keySupport: false,
            onChange: RegionSelected,
            trueSize: [width, height],
            onSelect: releaseFunction
        }, function () {
            jcrop_api = this;
        });
    }
    else {
        StopRegionSelection();
    }
}

/*function OpenTopazSelection() {
    if (jcrop_api == null) {
        var selectedPage = GetSelectedViewerFilePage();
        var currentImgElement = GetCurrentPageImg();
        var width = selectedPage.PageImageWidth;
        var height = selectedPage.PageImageHeight;

        currentImgElement.Jcrop({
            keySupport: false,
            onChange: RegionSelected,
            trueSize: [width, height],
            onSelect: OpenTopazWindow
        }, function () {
            jcrop_api = this;
        });
    }
    else {
        StopRegionSelection();
    }
}*/

/*function OpenTopazWindow() {
    if (jcrop_api != null && typeof (selectedRegion) != "undefined" && selectedRegion != null && selectedRegion.w > 0 && selectedRegion.h > 0) {
        var selectedPage = GetSelectedViewerFilePage();
        var url;
        url = "/_layouts/15/EverSuite.DigitalSignature/SignOnTheSpot.aspx";
        url += window.location.href.substring(window.location.href.lastIndexOf("?"));
        url += "&PageNumber=" + currentPageIndex;
        url += "&SignaturePlaceWidth=" + selectedRegion.w;
        url += "&SignaturePlaceHeight=" + selectedRegion.h;
        url += "&SignaturePlaceXPosition=" + selectedRegion.x;
        url += "&SignaturePlaceYPosition=" + (selectedRegion.y + selectedRegion.h);
        url += "&PageWidth=" + selectedPage.PageImageWidth;
        url += "&PageHeight=" + selectedPage.PageImageHeight;
        OpenDialog('DialogIframe', 'DialogDiv', url, '350', '280', resources_Topaz, function (result, data) {
            StopRegionSelection();
        });
    }
    else {
        alertMessage(resources_Warning, resources_SelectRegionBeforeProceeding, resources_Okay);
    }
}*/

////////////////////////

/*function RemoveSignature_Click() {
    confirmMessage(resources_RemoveSignature, resources_UnsignSignatureConfirmation, resources_Okay, true, function () {
        ShowWaitScreen(resources_RemovingSignature);
        if (digitalSignatureMode) {
            //            SaveButton_Click(function () { Unsign(); });
            var data = JSON.stringify({
                date: loadDate,
                sessionDescription: GetSessionDescription(),
                viewerOpenMode: viewerOpenMode
            });
            CallWebMethod("EverSuiteViewer.aspx/CheckChanges", data, function (msg) {
                var checkoutRequestResult = msg.d;
                HideWaitScreen();
                if (checkoutRequestResult === "alreadycheckedout") {
                    alertMessage(resources_Warning, resource_DocumentCheckedOutTryAgainLater, resources_Okay);
                } else if (checkoutRequestResult === "changed") {
                    alertMessage(resources_Warning, resource_DocumentChangedPleaseRefresh, resources_Okay);
                } else if (checkoutRequestResult === "success") {
                    Unsign();
                } else {
                    alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
                }
            }, onError);
        }
        else {
            Unsign();
        }
    });
}*/

/*function Unsign() {
    var data = {
        sessionDescription: GetSessionDescription(),
        viewerOpenMode: viewerOpenMode
    };
    var params = JSON.stringify(data);
    CallWebMethod("EverSuiteViewer.aspx/RemoveSignature", params, function (retVal) {
        HideWaitScreen();
        //switch on all errors
        var errorMsg = "";
        switch (retVal.d) {
            case "NoPermission":
                if (digitalSignatureMode) {
                    DiscardCheckOutButton_Click();
                }
                errorMsg = resources_NoPermissionRemoveSignature;
                break;
            case "exception":
                if (digitalSignatureMode) {
                    DiscardCheckOutButton_Click();
                }
                errorMsg = "Internal Server Error";
                break;
            case "NoSignatures":
                if (digitalSignatureMode) {
                    DiscardCheckOutButton_Click();
                }
                errorMsg = resources_NoSignaturesToRemove;
                break;
            case "</fail>":
                if (digitalSignatureMode) {
                    DiscardCheckOutButton_Click();
                }
                break;
            default:
                if (digitalSignatureMode) {
                    CheckInDocument("");
                    //window.location.href = window.location.href;
                }
                else {
                    RefreshViewerPage(parseInt(retVal.d));
                    CheckSignStatus();
                    showHideSignatureLog();
                    alertMessage(resources_Success, resources_RemoveSignatureSuccessful, resources_Okay);
                }
                break;
        }
        if (errorMsg != "") {
            alertMessage(resources_Warning, errorMsg, resources_Okay);
        }
    },
        function (retVal) {
        });
}*/

/*function CheckSignStatus() {
    var data = {
        sessionDescription: GetSessionDescription()
    };
    var params = JSON.stringify(data);
    CallWebMethod("EverSuiteViewer.aspx/CheckSignStatus", params, function (retVal) {
        isSigned = retVal.d;
        showHideSignatureLog();
        SwapPages();
        BindContextMenuToThumbnails();
    }, function (error) {

    });
}*/

function showHideSignatureLog() {
    if (isSigned) {
        $("#SignatureLogButton").parent().show();
    } else {
        $("#SignatureLogButton").parent().hide();
    }
}