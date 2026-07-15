/*MHA*/
var relocateAnnotations = false;
var viewerOpenMode = 0;
var isPinEnabled = true; // temporary
var refNumber = "";
/*MHA*/
var currentSignatureDIVID="-1"

window.onfocus = function() {
	if(editInOffice)
		{//alert("sdfsd");
		editInOffice=false;
		 var data = JSON.stringify({});
//	    data= JSON.parse(data);

	    CallWebMethod("ViewerConnector?C=editinoffice", JSON.parse(data), GetFilePageFromServerCompleted, onError);
		}
		};
var docId  = GetQueryVariable("id");
var digitalSignatureMode = $.inArray("digitalsignature", GetQueryVariable("mode").split(" ")) >= 0 ? true : false;

//Back
function GoBackButton_Click() {
    window.parent.location.href = decodeURIComponent(GetQueryVariable("Source"));
}

function EditInOffice_Click() {
 	var objWord = new ActiveXObject('Word.Application');
    objWord.Visible = true;
    objWord.Documents.Open(filePath);
    var WIN_MAX = 1;
    var WIN_MIN = 2;

    objWord.WindowState = WIN_MIN ;
    setTimeout(function () {
    	objWord.WindowState = WIN_MAX;
    }, 500);
    
    editInOffice=true;
    

/*    var data = JSON.stringify({});
//    data= JSON.parse(data);

    CallWebMethod("ViewerConnector?C=editinoffice", JSON.parse(data), function (retVal) {
        if (retVal.d != "exception") {
            if (retVal.d != "") {
  
            }
        }
        else {
            //Error handling
            alertMessage(resources_Warning, resources_ErrorHasOccured, resources_Okay);
        }
    }, function (error) {
        alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
    });

    */
}

//checkout
function CheckOutDocumentButton_Click() {
	var dmshdsDkey=getParameterByName("DmsHdsDkey");
    var data = JSON.stringify({
        sessionDescription: GetSessionDescription(),
        viewerOpenMode: viewerOpenMode,
        docId : docId,
        dmshdsdkey : dmshdsDkey
    });
    data= JSON.parse(data);
    ShowWaitScreen(resources_CheckingOut);
    CallWebMethod("ViewerConnector?C=CheckOutDocument", data, function (msg) {
        var checkoutRequestResult = msg.d;
        fromAction = msg.fromAction;
        //alert("CheckOutDocumentButton_Click:: "+fromAction);
        var loggeduserCode = msg.loggeduserCode;
        LockedByCheckOut = checkoutRequestResult.LockedBy;
        
        //alert("checkoutRequestResult.LockedBy: "+checkoutRequestResult.LockedBy+"----------loggeduserCode:: "+loggeduserCode)
        
        if (checkoutRequestResult.IsSuccess) {
        	if(checkoutRequestResult.LockedBy && (loggeduserCode != checkoutRequestResult.LockedBy))
        	{
                alertMessage(resources_Warning, "Document locked by " + checkoutRequestResult.LockedBy);
                return;
            }
            $("[id$='AccessModeHiddenField']").val("EditAndView");
            menuStatus = checkoutRequestResult.MenuStatus;
            var isBackVisible = menuStatus.IsBackVisible;
            menuStatus.IsBackVisible = isBackVisible;
            SetButtonsVisibility();
            UpdateModeOnAllAnnotations(true); //AEM
            HideWaitScreen();
            SelectNewAnnotation(null);
            BindContextMenuToThumbnails();
            SwapPages();
            ResizeMiddleSection();
            ResizeInternalPageDiv();
            EnableDisableCheckout(false);
            EnableDisableDiscardCheckout(true);
            EnableDisableCheckin(true);
            
            /*if(checkoutRequestResult.LockedBy){
                alertMessage(resources_Warning, "Document locked by " + checkoutRequestResult.LockedBy);
            }*/
        } /*else {
            if (!digitalSignatureMode) {
                HideWaitScreen();
                alertMessage(resources_Warning, resources_DocumentCheckedOut, resources_Okay);
            }
        }*/
    }, onError);
}

//discard checkout
var DiscardCheckOutFunction = function () {
	var dmshdsDkey=getParameterByName("DmsHdsDkey");
	
    var data = JSON.stringify({
            sessionDescription: GetSessionDescription(),
            viewerOpenMode: viewerOpenMode,
            docId : docId,
            dmshdsdkey : dmshdsDkey
        });
        ShowWaitScreen(resources_DiscardingCheckOut);
        data = JSON.parse(data);
        CallWebMethod("ViewerConnector?C=DiscardCheckOut", data, function (msg) {
            var discardCheckoutRequestResult = msg.d;
            if (discardCheckoutRequestResult.IsSuccess) {
                var waitRefresh = false;
                DeleteAllSignatures();
                if (discardCheckoutRequestResult.RequiresRefresh) {
                    waitRefresh = true;
                    window.location.href = window.location.href;
                }
                if (!waitRefresh) {
                	menuStatus = discardCheckoutRequestResult.MenuStatus;
                    var isBackVisible = menuStatus.IsBackVisible;
                    actions = new Array();
                    undo = new Array();
                    $("[id$='AccessModeHiddenField']").val("View");
                    var changedPagesIndexes = discardCheckoutRequestResult.RestoredPagesIds;
                    //
                    menuStatus.IsBackVisible = isBackVisible;
                    SetButtonsVisibility();
                    //
                    //refresh changed pages
                    for (var i = 0; i < arrayPages.length; i++) {
                        RefreshViewerPage(i + 1);
                    }
                if (digitalSignatureMode) {
                    ValidateModeOnPages(2); //"EditAndView");Enum Value
                } else {
                    ValidateModeOnPages(1); //"View");Enum value//remove all pages remaing from EditAndView mode
                }
                    //
                    pagesCount = discardCheckoutRequestResult.PagesCount;
                    SetPagesCount(pagesCount);
                    //remove added pages thumbnails
                    //
                    //refresh annotations
                    savedAnnotations = discardCheckoutRequestResult.AnnotationsJSON;
//                    savedAnnotations = JSON.parse(discardCheckoutRequestResult.AnnotationsJSON);/*MHA Check empty*/
                    while (annotations.length > 0) {
                        DeleteAnnotation(annotations[0]);
                    }
                    
                    deletedAnnotations = new Array();
                    HideWaitScreen();
                    LoadAnnotations(savedAnnotations);
                    //SwapPages();
                    //BindContextMenuToThumbnails();
                    ResizeMiddleSection();
                    ResizeInternalPageDiv();
                    CheckSignStatus();
                DisableUndoButton();
                DisableRedoButton();
                isSwaped = false;
                }
            }
    }, onError);
};
function DiscardCheckOutButton_Click() {
    CancelCropButton_Click();
    confirmMessage(resources_DiscardCheckOut, resources_DiscardCheckOutConfirmation, resources_Yes, true, DiscardCheckOutFunction);
}

//checkin
function CheckInButton_Click() {
//    CancelCropButton_Click();
//    var url = "/_layouts/15/EverSuite.Viewer/CheckIn.aspx?language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ItemGuid=" + $("[id$='ItemGuidHiddenField']").val();
//    OpenDialog('DialogIframe', 'DialogDiv', url, '400', '250', resources_CheckIn);
	var dmshdsDkey=getParameterByName("DmsHdsDkey");
	
	var docUri = getParameterByName("id");
	var annotString = JSON.stringify(annotations);
	data = {
		DocUri: docUri,
		annotationsDescriptionsJSON: GetAnnotationsForSave(),
        signatures:JSON.stringify(arrayOfSignature),
		annotations: annotString,
		 dmshdsdkey : dmshdsDkey
	};
	CallWebMethod("ViewerConnector?C=checkin",data,onSuccessCheckin,onError,false);
}

function onSuccessCheckin(msg){
	if(msg.status == "ok")
	{
		var newUri = msg.NewUri;
		window.location.href = "/es/ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&id="+newUri+"&fromAction=checKInAction"+"&RefNbr="+refNumber;
	}
	else
	{
		alert(msg.message);
	}
}

function CheckInDocument(comment, callAfterSuccess) {

    var selectedPage = GetSelectedViewerFilePage();
    for (var i = 0; i < arrayOfSignature.length; i++) {
        arrayOfSignature[i].AnnotationWidth = parseInt(arrayOfSignature[i].AnnotationWidth);
        arrayOfSignature[i].AnnotationHeight = parseInt(arrayOfSignature[i].AnnotationHeight);
    }

    var signatureString = JSON.stringify(arrayOfSignature);

    var data = JSON.stringify({
        sessionDescription: GetSessionDescription(),
        actionsDescription: JSON.stringify(actions),
        annotationsDescriptionsJSON: GetAnnotationsForSave(),
        signatures: signatureString,
        panelHeight: selectedPage.PageImageHeight,
        panelWidth: selectedPage.PageImageWidth,
        isPinEnabled: isPinEnabled,
        comment: comment,
        viewerOpenMode: viewerOpenMode,
        language: viewerLanguage
    });
    if (digitalSignatureMode) {
        ShowWaitScreen(resources_Saving);
    }
    else {
        ShowWaitScreen(resources_CheckingIn);
    }

    CallWebMethod("ViewerConnector?C=CheckInDocument", data,
     function (msg) {
         var succeeded = msg.d[0];
         if (succeeded) {
             $("[id$='AccessModeHiddenField']").val("View");
             msg.d[2].IsBackVisible = menuStatus.IsBackVisible;
             menuStatus = msg.d[2];
             SetButtonsVisibility();
             ValidateModeOnPages(2);//"EditAndView");Enum Value
             SaveSucceeded(msg);
             if (!digitalSignatureMode) {
                 HideWaitScreen();
             }
             UpdateModeOnAllAnnotations();
             SelectNewAnnotation(null);
             ResizeMiddleSection();
             ResizeInternalPageDiv();
             var errorMessage = "";
             if (typeof (callAfterSaveSuccess) != "undefined") {
                 callAfterSaveSuccess();
             }
             if (msg.d[3] != null && msg.d[3] != "") {
                 switch (msg.d[3]) {
                     case "</fail>":
                         errorMessage = resources_FailedToUpdateSignature;
                         break;
                     case "</certificateexpired>":
                         errorMessage = resources_CertificateExpired;
                         break;
                     case "</nocertificate>":
                         errorMessage = resources_NoCertificateFound;
                         break;
                     default: break;
                 }
                 alertMessage(resources_Warning, errorMessage, resources_Okay);
             } else {
                 //ChangeSignStatus(arrayOfSignature);
                 setTimeout(function () { window.location.href = window.location.href; }, 800);
                 callAfterSaveSuccess();
             }
             //SwapPages();
             //BindContextMenuToThumbnails();
             //DeleteAllSignatures();
             //arrayPages = [];// view cache folder is deleted need to get page from server to build thumnails
         }
     }, onError);
}

/**
 * Save
 * @param {@function} callAfterSaveSuccess note that DigitalSignature mode it is called before checkIn(or save)
 */
function SaveButton_Click(callAfterSaveSuccess) {
//	alert(currentSignatureDIVID);

    CancelCropButton_Click();
    for (var i = 0; i < arrayOfSignature.length; i++) {
        arrayOfSignature[i].AnnotationWidth = parseInt(arrayOfSignature[i].AnnotationWidth) + 6;
        arrayOfSignature[i].AnnotationHeight = parseInt(arrayOfSignature[i].AnnotationHeight) + 6;
        //destroydraggableAndResizerIfSign(arrayOfSignature[i].SigDivId);
    }
    
    
    if (!digitalSignatureMode) {
        SaveButtonFunction(true, callAfterSaveSuccess);
    } else {
        var data = JSON.stringify({
            date: loadDate,
            sessionDescription: GetSessionDescription(),
            viewerOpenMode: viewerOpenMode
        });
        CallWebMethod("ViewerConnector?C=CheckChanges", data, function (msg) {
            var checkoutRequestResult = msg.d;
            HideWaitScreen();
            if (checkoutRequestResult === "alreadycheckedout") {
                alertMessage(resources_Warning, resource_DocumentCheckedOutTryAgainLater, resources_Okay);
            } else if (checkoutRequestResult === "changed") {
                alertMessage(resources_Warning, resource_DocumentChangedPleaseRefresh, resources_Okay);
            } else if (checkoutRequestResult === "success") {
                //if (typeof (callAfterSaveSuccess) != "undefined") {
                //    callAfterSaveSuccess();
                //}
                CheckInDocument("", callAfterSaveSuccess);
            } else {
                alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
            }
        }, onError);
    }
    
}

function destroydraggableAndResizerIfSign(div)
{
	/*alert(annotations.length);
	for (var i = annotations.length - 1; i >= 0 ; i--) 
	{
		alert(annotations[i].AnnotationProperties.Type)
	}*/
	
	/*
	for (var i = annotations.length - 1; i >= 0 ; i--) {
	        if (annotations[i].AnnotationProperties.PageId == pageIndex) {
	        	if(annotations[i].AnnotationProperties.Type=="SignatureAnnotation")
	{
	            DeleteAnnotation(annotations[i]);
	}
	        }
	    }
	    */
	/*
	if ($(div).data('ui-draggable')) 
	{
        div.draggable("destroy");
    }
	
	if (div.hasClass("ui-resizable")) 
	{
        div.resizable('destroy');
        div.removeClass("ui-resizable");
    }*/
}
function SaveButtonFunction(showWaitScreen, callAfterSaveSuccess) {
    //ApplyChangesToFile
    var selectedPage = GetSelectedViewerFilePage();
    ClearSelectionSignatures();
    var signatureString = JSON.stringify(arrayOfSignature);
    var data = JSON.stringify({
        sessionDescription: GetSessionDescription(),
        actionsDescription: JSON.stringify(actions),
        annotationsDescriptionsJSON: GetAnnotationsForSave(),
        signatures: signatureString,
        panelHeight: selectedPage.PageImageHeight,
        panelWidth: selectedPage.PageImageWidth,
        isPinEnabled: isPinEnabled,
        viewerOpenMode: viewerOpenMode,
        language: viewerLanguage,
        id : docId
    });
    isSwaped = false;
    isEdited = false;
    if (showWaitScreen) {
        ShowWaitScreen(resources_Saving);
    }
    
    data = JSON.parse(data);
//    CallWebMethod("SaveAnnotations", data, function (msg) {
    CallWebMethod("ViewerConnector?C=SaveAnnotations", data, function (msg) {
        var succeeded = msg.d[0];
        if (succeeded) {
            SaveSucceeded(msg);
            for (var i = 0; i < msg.d[3].length; i++) { 
                RefreshViewerPage(msg.d[3][i]);
            }

            if (showWaitScreen) {
                HideWaitScreen();
            }
            if (msg.d[2] != null && msg.d[2] != "") {
                var errorMessage = "";
                switch (msg.d[2]) {
                    case "</fail>":
                        errorMessage = resources_FailedToUpdateSignature;
                        break;
                    case "</certificateexpired>":
                        errorMessage = resources_CertificateExpired;
                        break;
                    case "</nocertificate>":
                        errorMessage = resources_NoCertificateFound;
                        break;
                    default: break;

                }
                alertMessage(resources_Warning, errorMessage, resources_Okay);
            } else {
                ChangeSignStatus(arrayOfSignature);
                alertMessage(resources_Success, resources_DocumentSavedSuccessfully, resources_Okay);
            }
            SwapPages();
            BindContextMenuToThumbnails();
//            DeleteAllSignatures();

            if (typeof (callAfterSaveSuccess) != "undefined") {
                callAfterSaveSuccess();
            }
            //CheckInButton_Click();
        }
    }, function () {
        onError();
    });
}

function OpenActionsLog_Click() {
    var url = "ShowPage?Template=apps/viewerc/templates/ActionsLog.html&UseFM=yes&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ItemGuid=" + $("[id$='ItemGuidHiddenField']").val();
    OpenDialog('DialogIframe', 'DialogDiv', url, '500', '450', resources_ActionsLog);
}

function OpenSignaturesLog_Click() {
	
	var url = "ShowPage?Template=apps/viewerc/templates/ActionsLog.html&UseFM=yes&CSRFId=${CSRFId}&ItemGuid=" + $("[id$='ItemGuidHiddenField']").val() + '&signaturesonly=1&language=' + viewerLanguage;
	//var url = "ShowPage?Template=apps/viewerc/templates/ActionsLog.html&CSRFId=${CSRFID}&ItemGuid=" + getQuerystring("ItemGuidHiddenField") + '&signaturesonly=1&language=' + viewerLanguage;
	   
    
    OpenDialog('DialogIframe', 'DialogDiv', url, '500', '400', resources_SignatureLog);
}

//Zoom In
function ZoomInButton_Click() {
    CancelCropButton_Click();
    var selectedPage = GetSelectedViewerFilePage();
    deltaZoom = deltaZoom + 0.1;
    var newImageWidth = parseInt(selectedPage.PageImageWidth * deltaZoom);
    var newImageHeight = parseInt(selectedPage.PageImageHeight * deltaZoom);
    UpdateCurrentPageImageDimensions(newImageWidth, newImageHeight);
    fitHeight = false;
    fitWidth = false;
    UpdateAnnotationsDivs(selectedPage.PageIndex);
    UpdateSignatruesDivs(selectedPage.PageIndex);
}

//Zoom Out
function ZoomOutButton_Click() {
    CancelCropButton_Click();
    var selectedPage = GetSelectedViewerFilePage();
    if (deltaZoom - 0.1 > 0) {
        deltaZoom = deltaZoom - 0.1;
        var newImageWidth = parseInt(selectedPage.PageImageWidth * deltaZoom);
        var newImageHeight = parseInt(selectedPage.PageImageHeight * deltaZoom);
        UpdateCurrentPageImageDimensions(newImageWidth, newImageHeight);
    }
    fitHeight = false;
    fitWidth = false;
    UpdateAnnotationsDivs(selectedPage.PageIndex);
    UpdateSignatruesDivs(selectedPage.PageIndex);
}

//Original Zoom
function OriginalZoomButton_Click() {
    CancelCropButton_Click();
    displayMode = GetQueryVariable("DisplayMode");
    switch (displayMode.toLowerCase()) {
        case "fitwidth":
            FitWidthButton_Click();
            break;
        case "fitheight":
            FitHeightButton_Click();
            break;
        default:
            var selectedPage = GetSelectedViewerFilePage();
            if (selectedPage != null) {
                deltaZoom = 1;
                UpdateCurrentPageImageDimensions(selectedPage.PageImageWidth, selectedPage.PageImageHeight);
                fitHeight = false;
                fitWidth = false;
                UpdateAnnotationsDivs(selectedPage.PageIndex);
                UpdateSignatruesDivs(selectedPage.PageIndex);
            }
            break;
    }

}

//Fit Width
function FitWidthButton_Click() {
    CancelCropButton_Click();
    var selectedPage = GetSelectedViewerFilePage();
    if (selectedPage != null) {
        var width = selectedPage.PageImageWidth;
        var height = selectedPage.PageImageHeight;
        var scale = GetPageDiv().parent()[0].clientWidth / width;
        deltaZoom = scale;
        UpdateCurrentPageImageDimensions(scale * width, scale * height);
        fitWidth = true;
        fitHeight = false;
        UpdateAnnotationsDivs(selectedPage.PageIndex);
        UpdateSignatruesDivs(selectedPage.PageIndex);
    }
}

//Fit Width
function autoFitWidth() {
    CancelCropButton_Click();
    var selectedPage = GetSelectedViewerFilePage();
    if (selectedPage != null) {
        var width = selectedPage.PageImageWidth;
        var height = selectedPage.PageImageHeight;
        var scale = GetPageDiv().parent()[0].clientWidth / width;
        deltaZoom = scale;
        UpdateCurrentPageImageDimensions(scale * width, scale * height);
        fitWidth = true;
        fitHeight = false;
        UpdateAnnotationsDivs(selectedPage.PageIndex);
        UpdateSignatruesDivs(selectedPage.PageIndex);
    }
}


//Fit Height
function FitHeightButton_Click() {
    CancelCropButton_Click();
    var selectedPage = GetSelectedViewerFilePage();
    if (selectedPage != null) {
        var width = selectedPage.PageImageWidth;
        var height = selectedPage.PageImageHeight;
        var scale = GetPageDiv().parent()[0].clientHeight / height;
        deltaZoom = scale;
        UpdateCurrentPageImageDimensions(scale * width, scale * height);
        fitHeight = true;
        fitWidth = false;
        UpdateAnnotationsDivs(selectedPage.PageIndex);
        UpdateSignatruesDivs(selectedPage.PageIndex);
    }
}

//First Page
function GoToFirstPageButton_Click() {
    SelectPage(1);
    EnableDisableForwardButtons(true);
    EnableDisableBackwardButtons(false);
    $("#ThumbnailsDiv").scrollTop();
}

//Previous Page
function GoToPreviousPageButton_Click() {
    if (currentPageIndex - 1 > 0) {
        if (currentPageIndex - 1 > 0) {
            EnableDisableBackwardButtons(true);
            EnableDisableForwardButtons(true);
        }
        else {
            EnableDisableBackwardButtons(false);
            EnableDisableForwardButtons(true);
        }
        SelectPage(currentPageIndex - 1);
    }
}

//Next Page
function GoToNextPageButton_Click() {
    var goToPage = currentPageIndex + 1;
    if (goToPage <= pagesCount) {
        if (currentPageIndex + 1 < pagesCount) {
            EnableDisableBackwardButtons(true);
            EnableDisableForwardButtons(true);
        }
        else {
            EnableDisableBackwardButtons(true);
            EnableDisableForwardButtons(false);
        }
        LoadThumbnailByPageIndex(goToPage);
        SelectPage(goToPage);
    }
}

//Last Page
function GoToLastPageButton_Click() {
    LoadThumbnailByPageIndex(pagesCount);
    EnableDisableBackwardButtons(true);
    EnableDisableForwardButtons(false);
    SelectPage(pagesCount);
}

//Print
function PrintWithoutAnnotationButton_Click() {
    //+ '&WithAnnotation=true'&SessionName=' + $("[id$='SessionNameHiddenField']").val()
    PrintDocument(false);
}

function PrintWithAnnotationButton_Click(refNbr) {
    PrintDocument(true,refNbr);
}

function PrintDocument(withAnnotation, refNbr) {
	
	CallWebMethod("ViewerConnector?C=printdownload", {docId:docId,WithAnnotation:withAnnotation,refNbr:refNbr}, function (retVal) {

		
		var aWindow = window.open( retVal.fileUrl);
		
	
		aWindow.onload = function () {
			aWindow.print();
	    };
		
    }, function (error) {
        alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
    });

}

//Download
function DownloadWithoutAnnotationsButton_Click() {
    var listId = $("[id$='ListIdHiddenField']").val();
    var itemId = $("[id$='ItemIdHiddenField']").val();
    var sessionName = $("[id$='SessionNameHiddenField']").val();
    var url  = "ViewerConnector?C=Download&CSRFId=${CSRFId}&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ListId=" + listId + "&ItemId=" + itemId + "&SessionName=" + sessionName + '&WithAnnotation=false&ViewerMode=' + $("[id$='AccessModeHiddenField']").val();
        url += "&docId=" +docId; 
    window.location.href = url;    
        
        
    //window.location.href = url;

/*parent.SpinMask(false);
 * CallWebMethod(url, null, function (retVal) {
	parent.SpinMask(true);
    }, function (error) {
    	parent.SpinMask(true);
        alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
    });*/
}

function DownloadWithAnnotationButton_Click(refNbr) {

    var listId = $("[id$='ListIdHiddenField']").val();
    var itemId = $("[id$='ItemIdHiddenField']").val();
    var sessionName = $("[id$='SessionNameHiddenField']").val();

    var url  = "ViewerConnector?C=Download&CSRFId=${CSRFId}&language=" + viewerLanguage + "&refNbr=" + refNbr + "&mode=" + viewerOpenMode + "&ListId=" + listId + "&ItemId=" + itemId + "&SessionName=" + sessionName + '&WithAnnotation=true&ViewerMode=' + $("[id$='AccessModeHiddenField']").val();
        url += "&docId=" +docId; 
    window.location.href = url;    
        /*parent.SpinMask(false);
        CallWebMethod(url, null, function (retVal) {
        	
        	parent.SpinMask(true);
        }, function (error) {
        	
        	alert(error);
        	parent.SpinMask(true);
            alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
        });*/

}

//Helpers
function SaveSucceeded(result) {
	
//    var updatedAnnotations = JSON.parse(result.d[1]);

	var updatedAnnotations = JSON.parse("[]");
    //update annotations id(necessary in case of new annotations)
    for (var i = 0; i < updatedAnnotations.length; i++) {
        var annotation = annotations.FirstOrNull(function (annotation) {
            return annotation.AnnotationProperties.AnnotationClientId == updatedAnnotations[0].AnnotationClientId;
        });
        if (annotation != null) {
            annotation.AnnotationProperties.AnnotationId = updatedAnnotations[i].AnnotationId;
        }
        for (var j = 0; j < annotations.length; j++) {
            if (annotations[j].AnnotationProperties.AnnotationClientId == updatedAnnotations[i].AnnotationClientId) {
                if (typeof (annotations[j].AnnotationProperties.StampInformation) != "undefined") {
                    annotations[j].AnnotationProperties.StampInformation.StampDate = updatedAnnotations[i].StampInformation.StampDate;
                    UpdateAnnotationDivImage(annotations[j]);
                }
            }
        }
    }
    actions = new Array();
    undo = new Array();
    DisableUndoButton();
    DisableRedoButton();
}

//Validate pages to current mode
function ValidateModeOnPages(mode) {
    var pagesToRemove = new Array();
    for (var i = 0; i < arrayPages.length; i++) {
        if (arrayPages[i].Mode != mode && arrayPages[i].PageIndex != currentPageIndex) {
            pagesToRemove.push(i);
        }
    }
    for (var i = 0; i < pagesToRemove.length; i++) {
        var pageIndex = arrayPages[pagesToRemove[i] - i].PageIndex;
        arrayPages.splice(pagesToRemove[i] - i, 1);
        UnloadThumbnailWithoutRefresh(pageIndex);
    }
}

function UpdateCurrentPageImageDimensions(newWidth, newHeight) {
    var currentPageImageElement = $("#CurrentPageImage");
    currentPageImageElement.css("width", newWidth);
    currentPageImageElement.css("height", newHeight);
    var currentDiv = $("#internalPageDiv");
    currentDiv.css("width", newWidth);
    currentDiv.css("height", newHeight);
}

function GetAnnotationsForSave() {
    var annotationsForSave = new Array();

    for (var i = 0; i < annotations.length; i++) {
        var annotationProperties = annotations[i].AnnotationProperties;
        if (annotationProperties.Type == 2) {
            UnselectTextAnnotation(annotations[i]);
        }
        UpdateAnnotationDivImage(annotations[i]);
        SelectNewAnnotation(null);
        
        var annotationDescription =
            {
                AnnotationTypeName: annotationProperties.AnnotationBaseName,
                AnnotationPropertiesJSON: JSON.stringify(annotationProperties)
            };
        annotationsForSave.push(annotationDescription);
    }
    return JSON.stringify(annotationsForSave);
}

function EnableRegionSelection() 
{
    //try using the original image size
    var selectedPage = GetSelectedViewerFilePage();
    var currentImgElement = GetCurrentPageImg();
    var width = selectedPage.PageImageWidth;
    var height = selectedPage.PageImageHeight;

    currentImgElement.Jcrop({
        //onChange: showOcrCoords,
        keySupport: false,
        trueSize: [width, height],
        onRelease: SelectRegionReleased,
        onSelect: RegionSelected
    }, function () {
        jcrop_api = this;
    });
}

function RegionSelected(newRegion) {
    selectedRegion = newRegion;
}

function SelectRegionReleased() {
    selectedRegion = null;
}

function StopRegionSelection() {
    if (jcrop_api != null) {
        jcrop_api.destroy();
        jcrop_api = null;
        //remove width and height added by select region To CHECK : (might change if zoom is applied)
        //var currentPageImageElement = GetCurrentPageImg();
        //currentPageImageElement.css("width", "auto");
        //currentPageImageElement.css("height", "auto");
//        OriginalZoomButton_Click();
    }
}

function EnableDisableBackwardButtons(enabled) {
    if (enabled) {
        //$("#PreviousPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/previous.png");
        //$("#GoToFirstPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/firstpage.png");
        $("#GotToFirstPageButtonLi").removeClass("disabled");
        $("#PreviousPageButtonLi").removeClass("disabled");
    }
    else {
        //$("#PreviousPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/previous_disable.png");
        //$("#GoToFirstPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/firstpage_disable.png");
        $("#GotToFirstPageButtonLi").addClass("disabled");
        $("#PreviousPageButtonLi").addClass("disabled");
    }
}

function EnableDisableForwardButtons(enabled) {
    if (enabled) {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage.png");
        $("#NextPageButtonLi").removeClass("disabled");
        $("#GoToLastPageButtonLi").removeClass("disabled");
    }
    else {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next_disable.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage_disable.png");
        $("#NextPageButtonLi").addClass("disabled");
        $("#GoToLastPageButtonLi").addClass("disabled");
    }
}

function IsImage(ext) {
    ext = ext.toLowerCase();
    if (ext == ".jpg" || ext == ".anim" || ext == ".apng" || ext == ".bmp" || ext == ".gif" || ext == ".hdri" || ext == ".hevc"
        || ext == ".icer" || ext == ".icns" || ext == ".jng" || ext == ".jpeg" || ext == ".png" || ext == ".xpm") {
        return true;
    }
    else {
        return false;
    }
}

//Ocr
var ocrDialog = null;
function OcrButton_Click() {
    OpenSelection(function () {
        ocrDialog = $("#OcrDialogDiv").dialog({
            autoOpen: false,
            height: 270,
            width: 300,
            modal: true,
            resizable: false,
            title: resources_DoOCR,
            closeText: resources_Close,
            close: function (event, ui) {
                $("#OcrResultTextArea").val("");
                $("#LanguagesDropDown").val("eng");
                StopRegionSelection();
            }
        });
        ocrDialog.dialog("open");
    });
}


function OcrButton_ClickTest() 
{
        ocrDialog = $("#OcrDialogDiv").dialog({
            autoOpen: false,
            height: 270,
            width: 300,
            modal: true,
            resizable: false,
            title: resources_DoOCR,
            closeText: resources_Close,
            close: function (event, ui) {
                $("#OcrResultTextArea").val("");
                $("#LanguagesDropDown").val("eng");
                StopRegionSelection();
            }
        });
        ocrDialog.dialog("open");
}

function OpenSelectionTest(releaseFunction) {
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

function CancelOcrDialog() {
    if (typeof (ocrDialog) != "undefined" && ocrDialog != null) {
        ocrDialog.dialog('close');
        ocrDialog.dialog('destroy');
    }
}

function DoOCR_Click() {
	var rightToLeft;
    if ($("#LanguagesDropDown").val() == "ara") 
    {
        $("#OcrResultTextArea").css("direction", "rtl");
        rightToLeft = "rtl";
    }
    else 
    {
        $("#OcrResultTextArea").css("direction", "ltr");
        rightToLeft = "ltr";
    }
    var selectedPage = GetSelectedViewerFilePage();
    var x = selectedRegion.x;
    var y = selectedRegion.y;
    var w = selectedRegion.w;
    var h = selectedRegion.h;
    var language = $("#LanguagesDropDown").val();
    var data = { JSONAction :JSON.stringify({
        x: parseInt(x),
        y: parseInt(y),
        w: parseInt(w),
        h: parseInt(h),
        rtl:rightToLeft,
        pageIndex: selectedPage.PageIndex,
        sessionDescription: GetSessionDescription(),
        viewerOpenMode: viewerOpenMode,
        language: language,
        fileExtension: fileExtension,
        mode: $("#AccessModeHiddenField").val()
    })};
//    data= JSON.parse(data);
    CallWebMethod("ViewerConnector?C=doocr", data, function (retVal) {
        if (retVal.d != "exception") {
            if (retVal.d != "") {
            	var ocrObjectMessage = retVal.d;
            	var ocrMessage = ocrObjectMessage.ocrResult
                $("#OcrResultTextArea").val(ocrMessage);
                $("#OcrResultTextArea").focus();
                $("#OcrResultTextArea").select();
            }
            else {
                alertMessage(resources_Warning, resources_NoTextFound, resources_Okay);
            }
        }
        else {
            //Error handling
            alertMessage(resources_Warning, resources_CannotProcessOcr, resources_Okay);
        }
    }, function (error) {
        alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
    });
}

function SaveTextAs() {
    //take the text from text area
    var result = $("#OcrResultTextArea").val();
    var data = JSON.stringify({
        result: result,
        sessionDescription: GetSessionDescription(),
    });
    //Send to download as txt
    var sessionName = $("[id$='SessionNameHiddenField']").val();
    var fileName = sessionName + "_OCR.txt";
    
    
    var element = document.createElement('a');
    element.setAttribute('href', 'data:text/text;charset=utf-8,' +      encodeURI(result));
    element.setAttribute('download', fileName);
    
    element.click();
  CancelOcrDialog();
    
    
//    DownloadData(fileName, result);
}

function DownloadData(fileName, text) {
    var form = document.createElement("form");
    //form.setAttribute("method", "post");
    //form.setAttribute("action", "ViewerConnector?C=DownloadAs");
  form.setAttribute("onsubmit", "download('"+fileName+"','"+text+"')");
    var inputList = document.createElement("input");
    inputList.setAttribute("type", "hidden");
    inputList.setAttribute("name", "filename");
    inputList.setAttribute("value", fileName);
    form.appendChild(inputList);

    var inputFolder = document.createElement("input");
    inputFolder.setAttribute("type", "hidden");
    inputFolder.setAttribute("name", "text");
    inputFolder.setAttribute("value", text);
    form.appendChild(inputFolder);

    window.setTimeout(function () { CancelOcrDialog(); }, 1500);
    document.body.appendChild(form);
    form.submit();
}


function EnableDisableCheckin(enabled) {
    if (enabled) {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage.png");
        $("#CheckInButtonLi").show();
        $("#RespCheckInButtonLi").show();
    }
    else {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next_disable.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage_disable.png");
    	$("#CheckInButtonLi").hide();
        $("#RespCheckInButtonLi").hide();
    }
}

function EnableDisableCheckout(enabled) {
    if (enabled) {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage.png");
        $("#RespCheckOutButtonLi").show();
        $("#CheckOutButtonLi").show();
    }
    else {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next_disable.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage_disable.png");
        $("#RespCheckOutButtonLi").hide();
        $("#CheckOutButtonLi").hide();
    }
}

function EnableDisableDiscardCheckout(enabled) {
    if (enabled) {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage.png");
        $("#DiscardCheckOutButtonLi").show();
        $("#RespDiscardCheckOutButtonLi").show();
    }
    else {
        //$("#NextPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/next_disable.png");
        //$("#GoToLastPageImage").attr("src", "/_layouts/15/EverSuite.Viewer/Icons/lastpage_disable.png");
    	$("#DiscardCheckOutButtonLi").hide();
        $("#RespDiscardCheckOutButtonLi").hide();
    }
}
