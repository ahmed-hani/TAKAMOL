//AnnotationsButtons    (List<AnnotationButtonProperties>)
//pagesCount            (int)
//arrayPages            (list<ViewerFilePage>)
//menuStatus            (MenuStatus)
//savedAnnotations      ()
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
$(document).ready(function() {
	SelectTab('FileTab');
	firstTime=true; 
	prepare();
	GetVisibleUnloadedThumbnails();
	MonitorThumbnailsScrollBar();
	MonitorPageNumberTextBox();
//	window.parent.hideLoading();
	
});

$(document).bind("mouseup touchend", function (e) {
    flag = false;
    $(".ResponsiveTabMenu, [tabId=FileTab], [tabId=EditTab], [tabId=SignatureTab], [tabId=ReviewTab]").each(function () {
        var clickedId = $(this).attr("id");
        if (clickedId != "RespSelectForCropButtonLi" && clickedId != "RespOcrButtonLi") {
            if ($(this).is(e.target) || $(this).has(e.target).length != 0) {
                flag = true;
            }
        }
    });
    if (!flag && $(".ResponsiveTabMenu").is(":visible")) {
        $("#ResponsiveFileTabUl, #ResponsiveEditTabUl, #ResponsiveSignatureTabUl, #ResponsiveReviewTabUl").toggle("slide", function () {
            $("#ResponsiveFileTabUl, #ResponsiveEditTabUl, #ResponsiveSignatureTabUl, #ResponsiveReviewTabUl").hide();
        })
    }
});

function ResizeTabMenus() {
    var chosenTabId = $(".selected-menu-tab").attr("tabid");
    if (chosenTabId != "FileTab") {
        SelectTab("FileTab", true);
    }
    $("#FileTabUl, #EditTabUl, #SignatureTabUl, #ReviewTabUl").show();
    if (document.getElementById("FileTab").clientHeight > 42) {
        $("#FileTabUl, #EditTabUl, #SignatureTabUl, #ReviewTabUl").hide();
    } else {
        $("#FileTabUl, #EditTabUl, #SignatureTabUl, #ReviewTabUl").show();
    }
    if (chosenTabId != "FileTab" && chosenTabId != "" && chosenTabId != undefined) {
        SelectTab(chosenTabId, true);
    }
    ResizeInternalPageDiv();
}

function addCustomAction(tabId, parentButtonId, id, text, tooltip, action, iconClass, order) {
    var tab = $("#" + tabId + ">ul");
    if (tab.length > 0) {
        if ((parentButtonId != false) && (parentButtonId != null)) {
            tab = tab.find("#" + parentButtonId);
            if (tab.length > 0) {
                if (tab.children("ul").length === 0) {
                    $('<ul class="DropDownMenu" unselectable="on"></ul>').appendTo(tab);
                }
                tab = tab.children("ul");
            }
        }
    }
    if (tab.length > 0) {
        var button = $('<li unselectable="on" class="customAction"></li>');
        if ((id != false) && (id != null)) {
            button.attr("id", id);
        }
        if ((parentButtonId == false) || (parentButtonId == null)) {
            button.addClass("SeparatorBorder");
        }

        var a = $('<a unselectable="on"></li>');
        if ((text != false) && (text != null)) {
            a.html(" " + text);
        }
        if (typeof (action) === typeof (function () { })) {
            a.click(action);
        }

        var i = $('<i class="fa fa-lg"></i>');
        if ((tooltip != false) && (tooltip != null)) {
            i.attr("title", tooltip);
        } else if ((text != false) && (text != null)) {
            i.attr("title", text);
        }
        if ((iconClass != false) && (iconClass != null)) {
            i.addClass(iconClass);
        }

        a.prepend(i);
        button.append(a);
        if (isNaN(order) || (order < 0) || (order >= tab.children().length)) {
            tab.append(button);
        } else if (order === 0) {
            tab.prepend(button);
        } else {
            tab.children().eq(order).before(button);
        }
    }
}
//adds hasScrollBar to any element
$.fn.hasVerticalScrollBar = function () {
    return this.get(0) ? this.get(0).scrollHeight > this.innerHeight() : false;
}

function RefreshSignatureDiv() {
    if (typeof (allSignatures) != "undefined") {
        if (allSignatures.length >= 1) {
            $("#NoSignatureDivision").hide();
//            ClearSignatures();
            DrawSignatures(allSignatures);
        }
        else {
            $("#NoSignatureDivision").show();
        }
    }
    else {
        $("#NoSignatureDivision").show();
    }
}

function SetViewerDisplayMode() {
	
    displayMode = GetQueryVariable("DisplayMode");
    switch (displayMode.toLowerCase()) {
        case "fitwidth":
            FitWidthButton_Click();
            break;
        case "fitheight":
            FitHeightButton_Click();
            break;
        default:
            OriginalZoomButton_Click();
            break;
    }
}

function BindMouseClickOnPage() {
    $("#CurrentPageImage").click(function () {
        if (currentAnnotation != null) {
            //Text Annotation
            if (typeof (currentAnnotation.AnnotationProperties) != "undefined") {
                if (currentAnnotation.AnnotationProperties.Type == 2) {
                    UnselectTextAnnotation(currentAnnotation);
                }
                UpdateAnnotationDivImage(currentAnnotation);
                SelectNewAnnotation(null);
            }
            else 
            {
                ClearSelectionSignatures();
            }
        }
    });
}

$(window).resize(function (event) {
    ResizeThumbnailsAndPageDiv();
    if (fitWidth) {
        FitWidthButton_Click();
    }
    if (fitHeight) {
        FitHeightButton_Click();
    }
    LoadVisibleThumbnails();
    ResizeTabMenus();
    fluidDialog();
});

$(document).on("dialogopen", ".ui-dialog", function (event, ui) {
    fluidDialog();
});

function MonitorPageNumberTextBox() {
    var pageNumberTextBox = $('#PageNumberTextBox');
    pageNumberTextBox.bind("enterKey", function (e) {
        var goToPageNum = parseInt(pageNumberTextBox.val());
        if (goToPageNum <= pagesCount && goToPageNum > 0) {
            StopMonitoringThumbnailsScrollBar();
            SelectPage(goToPageNum);
            MonitorThumbnailsScrollBar();
            LoadThumbnails(GetVisibleUnloadedThumbnails());

        }
        else {
            alertMessage(resources_Warning, resources_NumberShouldBeBetween + pagesCount + ".", resources_Okay);
            pageNumberTextBox.val(currentPageIndex);
        }

        if (currentPageIndex > 1) {
            EnableDisableBackwardButtons(true);
            //EnableDisableForwardButtons(true);
        } else {
            EnableDisableBackwardButtons(false);
        }
        if (currentPageIndex < pagesCount) {
            EnableDisableForwardButtons(true);
        } else {
            EnableDisableForwardButtons(false);
        }
    });

    pageNumberTextBox.keyup(function (e) {
        if (e.keyCode == 13) {
            $(this).trigger("enterKey");
        }
    });
}

function EnableDisableNavigationButtons() {
    if (currentPageIndex == pagesCount) {
        EnableDisableForwardButtons(false);
    }
    else {
        EnableDisableForwardButtons(true);
    }
    if (currentPageIndex == 1) {
        EnableDisableBackwardButtons(false);
    }
    else {
        EnableDisableBackwardButtons(true);
    }
}


function SetButtonsVisibility() 
{
	$("#signatureAccordion").hide();
		if(menuStatus.IsSignatureListVisible)
		{
			$("#signatureAccordion").show();
		}	
	$("#BackButtonLi").hide();
    $("#BackSeparator").css("display", "none");
    $("#EditInOfficeLi").hide();
    $("#EditInOfficeLi").css("display", "none");
    $("#RespEditInOfficeLi").hide();
    $("#RespEditInOfficeLi").css("display", "none");
    $("#CheckInButtonLi").hide();
    $("#DiscardCheckOutButtonLi").hide();
    $("#CheckInButtonLi").hide();
    $("#RespCheckInButtonLi").hide();
    $("#RespDiscardCheckOutButtonLi").hide();
    $("#CheckOutButtonLi").hide();
    $("#PrintButtonLi").hide();
    $("#DownloadButtonLi").hide();
    $("#SaveButtonLi").hide();
    $("#DeskewMultipleButtonLi").hide();
	$("[tabid$='EditTab']").hide();
	$("[tabid$='ReviewTab']").hide();
    $("[tabid$='ReviewTab']").hide();
    $(".AnnotationButton").hide();
    $("[tabid$='SignatureTab']").hide();
    $("#signatureMainDiv").hide();
    $("#FlipHorizontalButtonLi").hide();
    $("#FlipVerticalButtonLi").hide();   
    $("#RotateByAngleButtonLi").hide();
    $("#DeleteMultipleButtonLi").hide();
    $("#ActionsLogButtonLi").hide();
    $("#DownloadWithoutAnnotationsButtonLi").hide();
    $("#DownloadWithAnnotationsButtonLi").hide();
    $("#DownloadButtonLi").find('.dropDown').hide();
    $("#PrintWithAnnotationsButtonLi").hide();
    $("#PrintButtonLi").find('.dropDown').hide();
    $("#RespRotateMultiplePageLeftButtonLi").hide();
    $("#RespRotateMultiplePageRigthButtonLi").hide();
    $("#RespRotateMultiple180ButtonLi").hide();
    $("#DeskewMultipleButtonLi").css("display", "none");
    $("#RespDeskewButtonLi").hide();
    $("#RespDeskewButtonLi").css("display", "none");
    $("#RespDeskewMultipleButtonLi").hide();
    $("#RespDeskewMultipleButtonLi").css("display", "none");
    $("#DeskewButtonLi").hide();
    $("#DeskewButtonLi").css("display", "none");
    $("#UndoButtonLi").hide();
    $("#UndoButtonLi").css("display", "none");
    $("#RedoButtonLi").hide();
    $("#RedoButtonLi").css("display", "none");
    $("#RespUndoButtonLi").hide();
    $("#RespUndoButtonLi").css("display", "none");
    $("#RespRedoButtonLi").hide();
    $("#RespRedoButtonLi").css("display", "none");
    $("#RespActionsLogButtonLi").hide();
    $("#RespActionsLogButtonLi").css("display", "none");
    $("#UnsignLi").hide();
    $("#UnsignLi").css("display", "none");
/*    $("#EditAnnotationLi").hide();
    $("#EditAnnotationLi").css("display", "none");*/
    $("#RespDeleteMultipleButtonLi").hide();
    $("#RespDeleteMultipleButtonLi").css("display", "none");
    
    
    $("#TopazLi").hide();
    $("#Li43").hide();    
    
    
    $("#TopazLi").hide();
    $("#Li43").hide();    
    
    $("#HandwriteSignature").hide();
    $("#Li44").hide();
    
    $("#AddSavedSignaturesLi").hide();
    $("#Li48").hide();
    
   // $("#CheckInButtonLi").show();
   // $("#CheckOutButtonLi").show();
    //
    if((lockedByUser==currentUser) || (fromAction == "checKOutAction"))
    {
    	 menuStatus.IsCheckInVisible = true;
 		//fromcheckOut
 		
 		$("[tabid$='ReviewTab']").show();
 		$(".AnnotationButton").show();
 		
 		$("#CheckInButtonLi").show();
 		$("[tabid$='SignatureTab']").show();
 		 $("#DiscardCheckOutButtonLi").show();
 		$("#RespCheckOutButtonLi").hide();
 	    $("#RespCheckInButtonLi").show();
 	    $("#RespDiscardCheckOutButtonLi").show();

 		if(menuStatus.IsEditTabVisible)
		{
			$("[tabid$='EditTab']").show();
		}
    }
    else
    {
    	menuStatus.IsCheckInVisible = false;
		$("#CheckInButtonLi").hide();
	
		//if(menuStatus.IsCheckOutVisible)
		{
			menuStatus.IsCheckOutVisible = true;
			$("#CheckOutButtonLi").show();
		}
		
		//if(menuStatus.IsEditTabVisible)
		{
			menuStatus.IsEditTabVisible = false;
			$("[tabid$='EditTab']").hide();
		}
		
		 //if (menuStatus.IsReviewTabVisible)
		{
			 menuStatus.IsReviewTabVisible = false;
			 $("[tabid$='ReviewTab']").hide();
		}
		 
		 if (menuStatus.IsPrintVisible)
			 menuStatus.IsPrintVisible = false;
		 
		 if(menuStatus.IsPrintWithAnnotationsVisible)
			 menuStatus.IsPrintWithAnnotationsVisible = false;
			 
	     if(menuStatus.IsPrintWithoutAnnotationsVisible)
	    	 menuStatus.IsPrintWithoutAnnotationsVisible = false;
	     
	     if (menuStatus.IsDownloadVisible) 
	    	 menuStatus.IsDownloadVisible = false;
	     
	     if(menuStatus.IsDownloadWithAnnotationsVisible)
	    	 menuStatus.IsDownloadWithAnnotationsVisible = false;
	    	 
	    if(menuStatus.IsDownloadWithoutAnnotationsVisible)
	    	menuStatus.IsDownloadWithoutAnnotationsVisible = false;
    
    //if (menuStatus.IsDiscardCheckOutVisible) 
        $("#DiscardCheckOutButtonLi").show();
    }
    
    if(!menuStatus.canFlipF)
    {
    	$("#FlipHorizontalButtonLi").hide();
    	$("#FlipVerticalButtonLi").hide();
    	$("#RespFlipVerticalButtonLi").hide();
    	$("#RespFlipHorizontalButtonLi").hide();
    }
    if(menuStatus.canFlipF)
    {
    	$("#FlipHorizontalButtonLi").hide();
    	$("#FlipVerticalButtonLi").hide();
    	$("#RespFlipVerticalButtonLi").hide();
    	$("#RespFlipHorizontalButtonLi").hide();
    }
    
     $("#DownloadButtonLi").show();
	 $("#DownloadWithoutAnnotationsButtonLi").show();
	 $("#DownloadWithAnnotationsButtonLi").show();
	//HandleDownloadVisibility(menuStatus);
	 
	 $("#PrintButtonLi").show();
	 $("#PrintWithAnnotationsButtonLi").show();
	 $("#PrintButtonLi").find('.dropDown').show();
    
  
}


function HandleDownloadVisibility(menuStatus) 
{
	$("#DownloadWithoutAnnotationsButtonLi").hide();
        $("#DownloadWithAnnotationsButtonLi").hide();
        $("#DownloadButtonLi").find('.dropDown').hide();
        $("#DownloadButtonLi").children()[0].setAttribute("onclick", "DownloadWithAnnotationButton_Click()");
        $("#DownloadButtonLi").find('img')[0].src = "/_layouts/15/EverSuite.Viewer/Icons/DownloadWithAnnotationImage.png";
    
}

function RefreshViewerPage(pageIndex) {
    var viewerFilePage = arrayPages.FirstOrNull(function (page) {
        return page.PageIndex == pageIndex;
    });
    if (viewerFilePage != null) {// && viewerFilePage.Mode != modeString) {
        var index = arrayPages.indexOf(viewerFilePage);
        if( -1 != index)
        {
        	arrayPages.splice(index, 1);	
        }
        
    }
    
    UnloadThumbnail(pageIndex);
    CallGetFilePageFromServer(pageIndex);
}


function ScrollToPage(pageIndex) {
    var selectedDiv = GetThumbnailDiv(pageIndex);
    if (!IsElementTotallyVisible($("#ThumbnailsDiv"), selectedDiv)) 
    {
        var divHeight = selectedDiv.clientHeight;
        $("#ThumbnailsDiv").scrollTo($(selectedDiv));
    }
}

function GetSelectedViewerFilePage() {
    return arrayPages.FirstOrNull(function (page) {
        return page.PageIndex == currentPageIndex;
    });
}

Array.prototype.FirstOrNull = function (fn) {
    var retVal = null;

    for (var i = 0; i < this.length; i++) {
        if (fn(this[i])) {
        	
            retVal = this[i];
            break;
        }
    }

    return retVal;
}

function LoadFilePage(pageIndex) {
    var alreadyRequested = pendingRequests.FirstOrNull(function (pi) {
        return pi == pageIndex;
    });
    if (alreadyRequested == null) {
        pendingRequests.push(pageIndex);
    }
} 


function onError(xhr, ajaxOptions, thrownError) {
    HideWaitScreen();
    HideActionInProgressScreen();
    alertMessage(resources_Error, thrownError + "-" + xhr.status, resources_Okay);
}

function GetRequestData() {
    var listId = $("[id$='ListIdHiddenField']").val();
    var itemId = $("[id$='ItemIdHiddenField']").val();
    var modeString = $("[id$='AccessModeHiddenField']").val();
    var sessionName = $("[id$='SessionNameHiddenField']").val();
    var data = JSON.stringify({
        pageIndex: pageIndex,
        listId: listId,
        itemId: itemId,
        modeString: modeString,
        sessionName: sessionName
    });
    return data;
}

function GetCurrentMode() {
    return $("[id$='AccessModeHiddenField']").val()
}

function GetFileExtension() {

    return fileExtension.toLowerCase();
}

function SetPagesCount(pagesCount) {
    $("#PageNumberSpan").text(pagesCount);
}

function ShowWaitScreen(message) {
    $("#WaitMessage").text(message);
    $("#WaitScreenBackgroundDiv").show();
    $("#WaitScreenDiv").show();
}

function HideWaitScreen() {
    $("#WaitScreenBackgroundDiv").hide();
    $("#WaitScreenDiv").hide();
}

function ShowActionInProgressScreen(message) {
    $("#MenuBlockerMessageSpan").text(message);
    $("#MenuBlockerBackgroundDiv").show();
    $("#MenuBlockerMessageDiv").show();
}

function HideActionInProgressScreen() {
    $("#MenuBlockerBackgroundDiv").hide();
    $("#MenuBlockerMessageDiv").hide();
}

function GetListId() {
    return $("[id$='ListIdHiddenField']").val();
}

function GetItemId() {
    return $("[id$='ItemIdHiddenField']").val();
}

function GetSessionName() {
    return $("[id$='SessionNameHiddenField']").val();
}

function GetModeString() {
    return $("[id$='AccessModeHiddenField']").val();
}

function GetSessionDescription() {
    return {
        listId: GetListId(),
        itemId: GetItemId(),
        sessionName: GetSessionName(),
        mode: GetModeString()
    };
}

var scrollPosition;
function MonitorPageScrollbar() {
    var pageDiv = GetPageDiv();
    pageDiv.parent().on('scroll', function (event) {
  
        $("#AnnotationContextMenu").hide();
    });
}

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

function messagePrompt(title, text, inputText, inputType, confirmFunction, cancelFunction, closeOnConfirm, confirmButtonText) {
    if (confirmButtonText === undefined) {
        confirmButtonText = resources_Okay;
    }
    if (closeOnConfirm === undefined) {
        closeOnConfirm = true;
    }
    swal({
        title: title,
        text: text,
        type: "input",
        inputType: inputType,
        showCancelButton: true,
        cancelButtonText: resources_Cancel,
        confirmButtonText: confirmButtonText,
        closeOnConfirm: closeOnConfirm,
        inputPlaceholder: inputText
    }, function (inputValue) {
        if (inputValue === false)
            cancelFunction();
        else {
            confirmFunction(inputValue);
        }
    });
}
var fileExtension;
function prepare() 
{
    CallWebMethod("LoadDocument?docUri="+ getParameterByName("id") + "&Action=prepare", "", 
    function(data) {
    if(data.extensionCheck=="true")
	  {
		pagesCount 				= 0;
		currentUser 			= data.usercode;
		isSigned 				= false;
		fileName 				= data.fileName;
		filePath				= data.filePath;
		AnnotationsButtons		= data.AnnotationsButtons;
		savedAnnotations		= data.savedAnnotations;
		allSignatures			= data.allSignatures;
		fromCache 				= data.fromCache;
			if(data.fromCache=="true")
			{
				arrayPages = arrayPages.concat(data.allPagesFromCache);
			}
			
			fileExtension			="."+data.extension;
			pagesCount 				= data.nbPages;
			menuStatus 				= data.menuStatus;
		    if (!isIEAndAboveEight || !isIE) 
		        $("#TopazLi").hide();
		    
			
			var ext = data.extension;
			/*
			 * handle check out check in actions
			 * 
			 */
			var fromActionCheckIn = getParameterByName("fromAction");
			if(fromActionCheckIn != null)
				fromAction = fromActionCheckIn;
			lockedByUser = data.lockedByUser;
			
			
			ResizeThumbnailsAndPageDiv();
		    	CreateEmptyThumbnails(pagesCount);
			SetButtonsVisibility();
			$("#PageNumberSpan").text(pagesCount);
			Translate();
			CreateAnnotationsButtons();
			
			var firstPage = 1;
			pdfPagesCount = pagesCount;
			
			LoadThumbnails(GetVisibleUnloadedThumbnails());
			sendDataToVmodeServer(firstPage);
			var ext = GetFileExtension();
		    TranslateDropDown("LanguagesDropDown");
		    RefreshSignatureDiv();
		    SwapPages();
		    UpdateModeOnAllAnnotations();
		    if (IsImage(ext)) {
		        $("#accordionMainDiv").hide();
		        $("#pageDiv").width("100%");
		    }
		    ResizeTabMenus();
		    $(".accordions .ul_accordion .li_accordion .a_accordion").click(function (event) {
		        event.preventDefault();
		        if (!$($(this).attr("href")).is(":visible")) {
		            $("." + $(this).next().attr("class")).slideUp();
		            $(".accordions .ul_accordion .li_accordion .a_accordion").each(function () {
		                $(this).addClass("NotOpened");
		            });
		            $($(this).attr("href")).slideDown();
		            $(this).removeClass("NotOpened");
		        }
		    });
		    $(".ResponsiveTabMenu").hide();
	   }
	else
	{
		
		window.location.href='ShowPage?Template=apps/viewerc/templates/PageError.html'
		//ajaxWebMethodCall("ViewerConnector?C=GetPage", "Error In Extension", GetFilePageFromServerCompleted, onError);

    }
    
}, function() {
});
    
    
    
}


function successiveCalls(curLogicPage,pagesCount)
{
	//alert("successiveCalls:: getViewerDataFromServToClient")
	/*if(curLogicPage == 3)
		{
		return;
		
		}*/
	//alert("sucessiveCalls go to getViewerDataFromServToClient");
    getViewerDataFromServToClient(curLogicPage);
    curLogicPage = curLogicPage+1;
    //alert("if(curLogicPage < pagesCount)::  curLogicPage: "+curLogicPage +" pagesCount:: "+pagesCount);
   // alert("curLogicPage:: "+curLogicPage+"  curLogicPage%2:  "+curLogicPage%2)
    if(curLogicPage <= pagesCount /*&& (curLogicPage%2 == 0)*/)
    {
    	if(!fromCache)
    	/*setTimeout(function (){
    			     successiveCalls(curLogicPage,pagesCount)},30*curLogicPage);*/
    		setTimeout(function (){
			     successiveCalls(curLogicPage,pagesCount)},getTime(curLogicPage));
    	else
    		successiveCalls(curLogicPage,pagesCount);
    }
}

function getTime(curLogicPage)
{
	var time = 0;
	if(curLogicPage <= 10)
		time = 200;
	else
		if(10 <curLogicPage <= 20)
			time = 40;
		else 
			time = 50;
	return time;
}

function getViewerDataFromServToClient(pageIndex)
{
	//alert("getViewerDataFromServToClient");
	var viewerFilePage = GetSelectedViewerFilePage();
	//alert(viewerFilePage);
	//CallGetFilePageFromServer(pageIndex);
	
	//alert("getViewerDataFromServToClient:: pendingRequests.indexOf(pageIndex): "+pendingRequests.indexOf(pageIndex))
	    if (pendingRequests.indexOf(pageIndex) == -1) 
	    {
	    	//alert("getViewerDataFromServToClient: "+ pageIndex)
	        pendingRequests.push(pageIndex);
			var pageAdded = 0;
			for (var i = 0; i < actions.length; i++) {
				var actionObject = JSON.parse(actions[i]);
				if (actionObject.ClassName == "InsertPageAction") {
					pageAdded -= 1;
				}
				if (actionObject.ClassName == "DeletePageAction") {
					pageAdded += 1;
				}
			}
			//alert("getViewerDataFromServToClient: viewerOpenMode"+ viewerOpenMode+" pageAdded : "+pageAdded+"docId:: "+docId);
			var data = JSON.stringify({
				pageIndex: pageIndex,
				sessionDescription: GetSessionDescription(),
				pageAdded: pageAdded,
				viewerOpenMode: viewerOpenMode,
				docId : getParameterByName("id"),
				pagesCount: 3,
				refNbr: refNumber
				
			});
			data = JSON.parse(data);
			
			//alert("getViewerDataFromServToClient/  data: "+data)
			
			ajaxWebMethodCall("ViewerConnector?C=GetPage", data, GetFilePageFromServerCompleted, onError);
			//**  after writting to cache read from xml  **//
			//GetFilePageFromServerCompleted();
			//alert("my called are finished")
	    }
}

function GetFilePageFromServerCompleted(msg) 
{
	//alert("GetFilePageFromServerCompleted -----msg.d.:  "+msg.d)
	//alert("EversuiteViewer.js/me/GetFilePageFromServerCompleted");
	//alert("EversuiteViewer.js/GetFilePageFromServerCompleted/serverMessage : "+serverMessage)
	var serverMessage = msg.d;
	//alert(serverMessage);
	//alert("GetFilePageFromServerCompleted:: serverMessage: "+serverMessage)
	if(serverMessage == "error")
	{
		ajaxWebMethodCall("ViewerConnector?C=GetPage", msg, GetFilePageFromServerCompleted, onError);
	}
	else
	{
		
	    var fetchedPageIndex = msg.d.PageIndex;
	    var fetchedPageAnnotations = msg.d.Annotations;
	    if (pendingRequests.indexOf(fetchedPageIndex) != -1) 
	    {
	    	
	    	arrayPages.push(msg.d);
	    	if(-1 != pendingRequests.indexOf(fetchedPageIndex))
	    	{
	    		pendingRequests.splice(pendingRequests.indexOf(fetchedPageIndex), 1);	
	    	}
	        
	        if (fetchedPageIndex == currentPageIndex) 
	        {
	            SelectPage(currentPageIndex);
	            LoadAnnotations(fetchedPageAnnotations,true);
	            ShowAnnotationsForPage(currentPageIndex);
	        }
	        else 
	        {
	            LoadThumbnailByPageIndex(fetchedPageIndex);
	            LoadAnnotations(fetchedPageAnnotations,true);
	            ShowAnnotationsForPage(currentPageIndex);
	        }
	    }
	  }
}

function SelectPage(pageIndex) 
{
	var thumbnailLi = GetThumbnailLi(pageIndex);
    CancelCropButton_Click();
    if (pageIndex != currentPageIndex) {
        ClearThumbnailSelectionTheme(currentPageIndex);
    }
    currentPageIndex = pageIndex;
    $("#PageNumberTextBox").val(currentPageIndex);
    SetThumbnailSelectionTheme(pageIndex);
    var viewerFilePage = GetSelectedViewerFilePage();
    if (viewerFilePage != null) {
        LoadThumbnailByPageIndex(pageIndex);
        SetSelectedPageUrl(viewerFilePage.PageImageUrl + "?date=" + (new Date().toJSON().replace(/:/gi, "-")));
        
        SetViewerDisplayMode();
    }
    else{
    	CallGetFilePageFromServer(pageIndex);
    }
    ScrollToPage(pageIndex);
    ShowAnnotationsForPage(pageIndex);
    ShowSignature(pageIndex);
    EnableDisableNavigationButtons();
    var pageDiv = GetPageDiv();
    pageDiv.scrollTop(2);
    autoFitWidth();
}

function CallGetFilePageFromServer(pageIndex) {
    if (pendingRequests.indexOf(pageIndex) == -1) {
        pendingRequests.push(pageIndex);
            var pageAdded = 0;
            for (var i = 0; i < actions.length; i++) {
                var actionObject = JSON.parse(actions[i]);
                if (actionObject.ClassName == "InsertPageAction") {
                    pageAdded -= 1;
                }
                if (actionObject.ClassName == "DeletePageAction") {
                    pageAdded += 1;
                }
            }
            var data = JSON.stringify({
                pageIndex: pageIndex,
                sessionDescription: GetSessionDescription(),
                pageAdded: pageAdded,
                viewerOpenMode: viewerOpenMode,
                docId : getParameterByName("id"),
                pagesCount: pdfPagesCount,
                refNbr: refNumber
            });
        	data = JSON.parse(data);
        	ajaxWebMethodCall("ViewerConnector?C=GetPage", data, GetFilePageFromServerCompleted, onError);
    }
}


function onSuccessThreadSplit()
{
	
}

function onErrorThreadSplit(){
	
}
function getParameterByName(name, url) {
	if (!url)
		url = window.location.href;
	name = name.replace(/[\[\]]/g, "\\$&");
	var regex = new RegExp("[?&]" + name + "(=([^&#]*)|&|#|$)"), results = regex
			.exec(url);
	if (!results)
		return null;
	if (!results[2])
		return '';
	return decodeURIComponent(results[2].replace(/\+/g, " "));
}
function LoadAnnots(){
	ShowAnnotationsForPage(currentPageIndex);
}
/*
 * 
 * 
 * myLogic
 * 
 * 
 * */

function sendDataToVmodeServer(pageIndx)
{
	pageNbrSet = pageIndx;
	var data = JSON.stringify({
		pageIndex: pageNbrSet,
		sessionDescription: GetSessionDescription(),
		pageAdded: 0,
		viewerOpenMode: viewerOpenMode,
		docId : getParameterByName("id"),
		pagesCount: pdfPagesCount,
		refNbr: refNumber
	});
	
	data = JSON.parse(data);
	pendingRequests.push(pageIndx);
	ajaxWebMethodCall("ViewerConnector?C=GetPage", data, successResponseVMode, onError,true);
}

function successResponseVMode(msg) 
{
	var currentPageIndex = pageNbrSet;
	var serverMessage = msg.d;
	
    var fetchedPageIndex = msg.d.PageIndex;
    var fetchedPageAnnotations = msg.d.Annotations;
    
    if (pendingRequests.indexOf(fetchedPageIndex) != -1) 
    {
    	//AJD FIX
   	 	var viewerFilePage = arrayPages.FirstOrNull(function (page) {
   	        return page.PageIndex == fetchedPageIndex;
   	    });
   	 	if(null != viewerFilePage && -1 != arrayPages.indexOf(viewerFilePage))
   	 	{
   	 		arrayPages.splice(arrayPages.indexOf(viewerFilePage),1);
   	 	}
   	 	    	
   	 	
        arrayPages.push(msg.d);
        if(pendingRequests.indexOf(fetchedPageIndex) != -1)
        {
        	pendingRequests.splice(pendingRequests.indexOf(fetchedPageIndex), 1);	
        }
        
        LoadThumbnailByPageIndex(fetchedPageIndex);
        LoadAnnotations(fetchedPageAnnotations);
        ShowAnnotationsForPage(currentPageIndex);
    }
    if(currentPageIndex + 1 <= pdfPagesCount)
    {
    	if(currentPageIndex == 1)
    	SelectPage(1);
    	 ShowAnnotationsForPage(1);
    }
    if(currentPageIndex == pdfPagesCount)
    	{
    		HidePageAnnotationsToFixView();
    	}
    	
    if(pdfPagesCount == 1)
    	SelectPage(1);
    
    
}

function HidePageAnnotationsToFixView() 
{
    for (var i = annotations.length - 1; i >= 0 ; i--) 
    {
       	annotations[i].AnnotationDiv().hide();
        if (annotations[i].AnnotationProperties.PageId == 1) 
        {
        	
        	annotations[i].AnnotationDiv().show();
        }
    }
}


function ajaxWebMethodCall(url, data, onSucceess, onError, async) {
	$.ajax({
        type: "POST",
        url: url,
       // async: async,
        async: true,
        data: data,
//        contentType: "application/json; charset=utf-8",
        dataType: "json",
        success: onSucceess,
        error: onError
    });
}