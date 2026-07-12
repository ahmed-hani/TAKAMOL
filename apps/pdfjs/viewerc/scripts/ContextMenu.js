var insertType; //Check insert type to insert page in correct index

$(document).bind("mousedown", function (e) {
    if (!$(e.target).parents(".context-menu").length > 0) {
        $(".context-menu").hide(50);
    }
    if ((e.which === 3) && ValidateSwapToSave()) {
        return false;
    } else if ((e.which === 3) && ($(e.target).parents("#ThumbnailsDiv").length > 0) && ValidateEditToSave()) {
        return false;
    } else if ($(e.target).parents("#ThumbnailsDiv").length > 0) {
        CancelCropButton_Click();
    }
});
$(document).ready(function(){
	if($("#pageDiv").length){
		$("#pageDiv").scroll(function() {
			$(".context-menu").hide(50);
		});
	}
});
function BindContextMenuToThumbnails() {
    var mode = GetCurrentMode();
    var ext = GetFileExtension();
    var isContextMenuRemoved = GetQueryVariable("DisableMenu");
    isContextMenuRemoved = isContextMenuRemoved.toLowerCase() == "true" ? true : false;
//    var isEditable = (mode == "EditAndView");
    var isEditable = true;//MHA
    var isPDF = (ext == ".pdf"); 
    forcedAnnotationExists = false;//MHA
    if (isEditable && isPDF && !isSigned && !forcedAnnotationExists) {
        $("div[isThumbnail='true']").each(function () {
            BindContextMenuToThumbnail($(this));
        });
        $(this).find(".contextMenu").show();
    }
    else {
        $("div[isThumbnail='true']").each(function () {
            $(this).unbind("contextmenu");
            $(this).find(".contextMenu").off("click");
            $(this).find(".contextMenu").hide();
        });
    }
}

function BindContextMenuToThumbnail(thumbnailElement) {
    if (isMobile.any()) {
        $(thumbnailElement).find(".contextMenu").on("click", function (event) {
            SelectPage(parseInt(thumbnailElement.attr('pageIndex')));
            event.preventDefault();
            $("#ctxDelete").show();
            if (pagesCount < 2) {//hide delete from context menu if only one page in file
                $("#ctxDelete").hide();
            }
            var topPosition;
            $("#ThumbnailContextMenu").css({
                display: "block"
            });
            if ((event.pageY + $("#ThumbnailContextMenu .DropDownMenu").height()) > $(window).height()) { topPosition = $(window).height() - $("#ThumbnailContextMenu .DropDownMenu").height(); }
            else { topPosition = event.pageY + "px" };
            $("#ThumbnailContextMenu").css({
                //top: event.pageY + "px",
                top: topPosition,
                left: event.pageX + "px",
                //display: "block"
            });
        });
    } else {
        $(thumbnailElement).bind("contextmenu", function (event) {
            SelectPage(parseInt(thumbnailElement.attr('pageIndex')));
            event.preventDefault();
            $("#ctxDelete").show();
            if (pagesCount < 2) {//hide delete from context menu if only one page in file
                $("#ctxDelete").hide();
            }
            var topPosition;
            $("#ThumbnailContextMenu").css({
                display: "block"
            });
            if ((event.pageY + $("#ThumbnailContextMenu .DropDownMenu").height()) > $(window).height()) { topPosition = $(window).height() - $("#ThumbnailContextMenu .DropDownMenu").height(); }
            else { topPosition = event.pageY + "px" };
            $("#ThumbnailContextMenu").css({
                //top: event.pageY + "px",
                top: topPosition,
                left: event.pageX + "px",
                //display: "block"
            });
        });
    }
}

function HideContextMenu() {
    $(".context-menu li").click(function () {
        $(".context-menu").hide(50);
    });
}

function DeletePageContextButton_Click() {
    HideContextMenu();
    confirmMessage(resources_Information, resources_AutomaticSaveQuestion, resources_Yes, true, function () {
        var pagesIndexes = [];
        pagesIndexes.push(currentPageIndex);
        DeletePage(pagesIndexes);
        var thumbnailUl = $("#ThumbnailsUl");
        if (thumbnailUl.hasClass('ui-sortable')) {
            thumbnailUl.sortable("destroy");
        }
    });
}

function DeletePage(pageIndexes) {
	
    if ((pagesCount > 1) && (pageIndexes.length !== pagesCount)) {
        var jsonAction = JSON.stringify({
            PageIndex: currentPageIndex,
            PagesIndexes: pageIndexes
        });

        var action = JSON.stringify({
            ClassName: "DeletePageAction",
            JSONAction: jsonAction
        });

        var data = JSON.stringify({
            sessionDescription: GetSessionDescription(),
            action: action
        });

        ActionPerformed();
        actions.push(action);
        for (var j = pageIndexes.length - 1; j >= 0 ; j--) {
            RemoveSignaturesByPageNumber(pageIndexes[j]);
            for (var i = 0; i < arrayOfSignature.length; i++) {
                if (arrayOfSignature[i].PageNumber > pageIndexes[j]) {
                    arrayOfSignature[i].PageNumber = parseInt(arrayOfSignature[i].PageNumber) - 1;
                    arrayOfSignature[i].PageId = parseInt(arrayOfSignature[i].PageNumber) - 1;
                }
            }

            DeletePageAnnotations(pageIndexes[j]);

            for (var i = 0; i < annotations.length; i++) {
                if (annotations[i].AnnotationProperties.PageId > pageIndexes[j]) {
                    annotations[i].AnnotationProperties.PageId = parseInt(annotations[i].AnnotationProperties.PageId) - 1;
                    UpdateAnnotationOnThumbnail(annotations[i]);
                }
            }
        }
        //remove page from filePges
        SaveButton_Click(function () {
        	
            for (var i = pageIndexes.length - 1; i >= 0 ; i--) {
                for (var j = 1; j <= pagesCount; j++) {
                    var viewerFilePage = arrayPages.FirstOrNull(function (page) {
                        return page.PageIndex >= pageIndexes[i];
                    });
                    if (viewerFilePage != null) {
                        var index = arrayPages.indexOf(viewerFilePage);
                        arrayPages.splice(index, 1);
                    }
                }

                //remove thumbnail
                DeleteThumbnail(pageIndexes[i]);

                //Update thumbnails
                UpdateThumbnailIndexAfterDelete(pageIndexes[i]);

                pagesCount -= 1;
                SetPagesCount(pagesCount);

                pageIndexes[i] = (pageIndexes[i] > pagesCount) ? pagesCount : pageIndexes[i];
            }
            LoadVisibleThumbnails();
            BindContextMenuToThumbnails();
            SelectPage(pageIndexes[0]);
        });
    } else {
        alertMessage(resources_Warning, resources_YouCannotDeleteAllPages, resources_Okay);
    }
}

function UpdateThumbnailIndexAfterDelete(pageIndex) {
	
    var thumbnailsArray = new Array();
    for (var i = 0; i < arrayPages.length; i++) {
        if (arrayPages[i].PageIndex > pageIndex) {
            arrayPages[i].PageIndex -= 1;
        }
    }

    UpdateIndexes(pageIndex, pagesCount, -1);



    //for (var i = pageIndex + 1; i <= pagesCount; i++) {
    //    thumbnailsArray.push(GetThumbnailDiv(i));
    //}

    //thumbnailsArray.forEach(function (el) {
    //    $(el).attr("pageindex", parseInt($(el).attr("pageindex")) - 1);
    //    $(el).attr("onclick", "SelectPage(" + parseInt($(el).attr("pageindex")) + ")");
    //    $(el).parent().attr("id", "ThumbnailLi" + $(el).attr("pageindex"));
    //    $(el).attr("id", "ThumbnailDiv" + $(el).attr("pageindex"));
    //    $(el).find("span").text($(el).attr("pageindex"));
    //    $(el).find("img").attr("id", "ThumbnailImg" + $(el).attr("pageindex"));
    //});
}

function AddBlankContextButton_Click() {
    confirmMessage(resources_Information, resources_AutomaticSaveQuestion, resources_Yes, true, function () {
        HideContextMenu();
        insertType = "bot";
        AddBlankPage(currentPageIndex + 1);
        //var thumbnailUl = $("#ThumbnailsUl");
        //if (thumbnailUl.hasClass('ui-sortable')) {
        //    thumbnailUl.sortable("destroy");
        //}
    });
}

/*function AddBlankPage(pageIndex) {
    var jsonAction = JSON.stringify({
        PageIndex: pageIndex
    });

    var action = JSON.stringify({
        ClassName: "InsertPageAction",
        JSONAction: jsonAction
    });
    for (var i = 0; i < arrayPages.length; i++) {
        if (arrayPages[i].PageIndex >= pageIndex) {
            arrayPages[i].PageIndex++;
        }
    }
    actions.push(action);
    CallWebMethod("EverSuiteViewer.aspx/InsertBlankPage", GetActionData(action), UpdateThumbnailsWithNewPage, onError);

}   TO BE CHECKED*/

function AddBlankPage(pageIndex) {
    
	data = {
		PageIndex: pageIndex,
		DocUri: docId
	};
	
    
    CallWebMethod("ViewerConnector?C=InsertBlankPage", data, UpdateThumbnailsWithNewPage, onError);

}
var fromFeeder = false;
function UpdateThumbnailsWithNewPage(msg) {
    //Insert the filepage in the array of filepages
	
    arrayPages.push(msg.d);
    var index = msg.d.PageIndex;
    pagesCount++;
    SetPagesCount(pagesCount);

    //Create empty thumbnail to hold the new page and update all other thumbnails
    AddEmptyThumbnail(pagesCount);
    SetThumbnailUrlById(pagesCount, "apps/viewerc/images/thumbnailLoading.gif");

    for (var i = 0; i < arrayPages.length; i++) {
        if (arrayPages[i].PageIndex >= index) {
        	var currentIndex = arrayPages[i].PageIndex + 1; //AEM
        	arrayPages[i].PageIndex = currentIndex;//AEM
            LoadThumbnailByPageIndex(arrayPages[i].PageIndex);
        }
    }
    LoadThumbnailByPageIndex(index); //AEM
    for (var i = 0; i < annotations.length; i++) {
        if (annotations[i].AnnotationProperties.PageId >= index) {
            annotations[i].AnnotationProperties.PageId++;
            annotations[i].AnnotationProperties.LayerIndex++;
            //annotations[i].AnnotationThumbnail().remove();
            AddAnnotationOnThumbnail(annotations[i]);
        }
    }
    //ShowAnnotationsForPage(index);
    BindContextMenuToThumbnails();
    if (fromFeeder == "false") {
        fromFeeder = false;
    }
    if (!fromFeeder) {
        SaveButton_Click(function () {
            SelectPage(index);
        });
    }
    else {
        SelectPage(index);
    }
}

function InsertAboveContextButton_Click() {
    HideContextMenu();
    confirmMessage(resources_Information, resources_AutomaticSaveQuestion, resources_Okay, true, function () {
        insertType = "top";
        OpenUploadWindow(insertType);
    });
}

function InsertBelowContextButton_Click() {
    HideContextMenu();
    confirmMessage(resources_Information, resources_AutomaticSaveQuestion, resources_Yes, true, function () {
        insertType = "bot";
        OpenUploadWindow(insertType);
    });
}

function ReplacePageContextButton_Click() {
    HideContextMenu();
    confirmMessage(resources_Information, resources_AutomaticSaveQuestion, resources_Yes, true, function () {
        insertType = "replace";
        OpenUploadWindow(insertType);
    });
}

function OpenUploadWindow(insertType) {
    var listId = $("[id$='ListIdHiddenField']").val();
    var itemId = $("[id$='ItemIdHiddenField']").val();
    var sessionName = $("[id$='SessionNameHiddenField']").val();
    var url = "ShowPage?Template=apps/viewerc/templates/InsertPagePicker.html&UseFM=yes&ListId=" + listId + "&ItemId=" + itemId + "&SessionName=" + sessionName + "&siteUrl=" + siteUrl + "&insertType=" + insertType + "&language=" + viewerLanguage + "&mode=" + viewerOpenMode;
    OpenDialog('DialogIframe', 'DialogDiv', url, '400', '300', resources_ChooseUploadOption);
}

function ScanHandler(newPageName, feeder) {
    if (typeof (feeder) != "undefined") {
        fromFeeder = feeder;
    }
    var pageIndex = currentPageIndex;
    if (insertType == 'bot') {
        pageIndex++;
    }
    var jsonAction = JSON.stringify({
        PageIndex: pageIndex
    });

    var action = JSON.stringify({
        ClassName: "InsertPageAction",
        JSONAction: jsonAction
    });

    var data = JSON.stringify({
        sessionDescription: GetSessionDescription(),
        action: action,
        newPageName: newPageName,
        viewerOpenMode: viewerOpenMode
    });
    
    switch (insertType) {
        case 'top':
            for (var i = 0; i < arrayPages.length; i++) {
                if (arrayPages[i].PageIndex >= pageIndex) {
                    arrayPages[i].PageIndex++;
                }
            }
            actions.push(action);
            CallWebMethod("EverSuiteViewer.aspx/InsertPageAbove", data, UpdateThumbnailsWithNewPage, onError);
            break;
        case 'bot':
            for (var i = 0; i < arrayPages.length; i++) {
                if (arrayPages[i].PageIndex >= pageIndex) {
                    arrayPages[i].PageIndex++;
                }
            }
            actions.push(action);
            CallWebMethod("EverSuiteViewer.aspx/InsertPageBelow", data, UpdateThumbnailsWithNewPage, onError);
            break;
        case 'replace':
            action = JSON.stringify({
                ClassName: "ReplacePageAction",
                JSONAction: jsonAction
            });
            actions.push(action);
            CallWebMethod("EverSuiteViewer.aspx/ReplacePage", data, UpdateThumbnailsAfterReplace, onError);
            break;
    }
}

function UpdateThumbnailsAfterReplace(msg) {
    //Replace the filepage in the array of filepages
	
    for (var i = 0; i < arrayPages.length; i++) {
        if (arrayPages[i].PageIndex == msg.d.PageIndex) {
            arrayPages.splice(i, 1);
            arrayPages.push(msg.d);
            break;
        }
    }
    var index = msg.d.PageIndex;
    
    //Reload the page
    for (var i = 0; i < arrayPages.length; i++) {
        if (arrayPages[i].PageIndex == index) {
            LoadThumbnailByPageIndex(arrayPages[i].PageIndex);
            break;
        }
    }
    DeletePageAnnotations(index);
    RemoveSignaturesByPageNumber(index);
    SelectPage(index);
    BindContextMenuToThumbnails();
    SaveButton_Click();
}

function UpdateIndexes(start, end, counter) {
    var thumbnailsArray = new Array();
    for (var i = start + 1; i <= end; i++) {
        thumbnailsArray.push(GetThumbnailDiv(i));
    }

    thumbnailsArray.forEach(function (el) {
        $(el).attr("pageindex", parseInt($(el).attr("pageindex")) + counter);
        $(el).attr("onclick", "SelectPage(" + parseInt($(el).attr("pageindex")) + ")");
        $(el).parent().attr("id", "ThumbnailLi" + $(el).attr("pageindex"));
        $(el).attr("id", "ThumbnailDiv" + $(el).attr("pageindex"));
        $(el).find("span").text($(el).attr("pageindex"));
        $(el).find("img").attr("id", "ThumbnailImg" + $(el).attr("pageindex"));
    });
}

var newIndex;
var oldIndex;
var isSwaped = false;
var isEdited = false;
function SwapPages() {
    var thumbnailUl = $("#ThumbnailsUl");
    var ext = GetFileExtension();
    if (true) {//MHA
//    	if (GetModeString() === "EditAndView" && ext === ".pdf" && !isSigned && !forcedAnnotationExists) {
        $(function () {
            var handleSelector, delayTime, distanceToDrag;
            if (isMobile.any()) {
                handleSelector = ".dragIcon";
                delayTime = 250;
                distanceToDrag = 5;
            } else {
                handleSelector = "";
                delayTime = "";
                distanceToDrag = "";
            };
            thumbnailUl.sortable({
                opacity: 1,
                revert: true,
                scroll: true,
                delay: delayTime,
                distance: distanceToDrag,
                axis: "y",
                handle: handleSelector,
                placeholder: 'ui-state-highlight',
                start: function (event, ui) {
                    newIndex = (ui.item).index() + 1;
                    SelectPage(newIndex);
                    oldIndex = currentPageIndex;
                },
                update: function (event, ui) {
                    if (ValidateEditToSave()) {
                        $(this).sortable("cancel");
                    } else {
                        isSwaped = true;
                        isEdited = true;
                        newIndex = (ui.item).index() + 1;
                        var swapAction = JSON.stringify({
                            PageIndex: currentPageIndex,
                            SourcePageIndex: oldIndex,
                            DestinationPageIndex: newIndex,
                        });
                        var action = JSON.stringify({
                            ClassName: "SwapPagesAction",
                            JSONAction: swapAction
                        });
                        actions.push(action);
                        UpdateThumbnailIndexAfterSwap();
                        //ShowActionInProgressScreen("Swapping...Please Wait");
                        //CallWebMethod("EverSuiteViewer.aspx/SwapPages", GetActionData(action), UpdateThumbnailIndex, onError);
                    }
                }
            });
            thumbnailUl.disableSelection();
        });
    }
    else {
        if (thumbnailUl.hasClass('ui-sortable')) {
            thumbnailUl.sortable("destroy");
        }
    }

    $(window).resize(function (event) {
        var handleSelector;
        if (isMobile.any()) {
            handleSelector = ".dragIcon";
        } else {
            handleSelector = ".thumbnail-div";
        };
        thumbnailUl.sortable({
            handle: handleSelector
        });
    });

    function UpdateThumbnailIndexAfterSwap() {
    	
        var source = Min(oldIndex, newIndex);
        var destination = Max(oldIndex, newIndex);
        var movePageNumber = MovePageNumberBy(oldIndex, newIndex);
        for (var i = 0; i < arrayPages.length; i++) {
            if (movePageNumber == -1) {
                if (arrayPages[i].PageIndex > source && arrayPages[i].PageIndex <= destination) {
                    arrayPages[i].PageIndex += movePageNumber;
                }
                else {
                    if (arrayPages[i].PageIndex == oldIndex) {
                        arrayPages[i].PageIndex = newIndex;
                    }
                }
            }
            else {
                if (arrayPages[i].PageIndex >= source && arrayPages[i].PageIndex < destination) {
                    arrayPages[i].PageIndex += movePageNumber;
                }
                else {
                    if (arrayPages[i].PageIndex == oldIndex) {
                        arrayPages[i].PageIndex = newIndex;
                    }
                }
            }
        }
        var thumbnailsArray = new Array();
        for (var i = source; i <= destination; i++) {
            thumbnailsArray.push(GetThumbnailDiv(i));
        }
        thumbnailsArray.forEach(function (el) {
            if (parseInt($(el).attr("pageindex")) == oldIndex) {
                $(el).attr("pageindex", newIndex);
            }
            else {
                $(el).attr("pageindex", parseInt($(el).attr("pageindex")) + movePageNumber);
            }
            $(el).attr("onclick", "SelectPage(" + parseInt($(el).attr("pageindex")) + ")");
            $(el).attr("id", "ThumbnailDiv" + $(el).attr("pageindex"));
            $(el).parent().attr("id", "ThumbnailLi" + $(el).attr("pageindex"));
            $(el).find("span").text($(el).attr("pageindex"));
            $(el).find("img").attr("id", "ThumbnailImg" + $(el).attr("pageindex"));
        });
        annotations.forEach(function (annotation) {
            if (movePageNumber == -1) {
                if (annotation.AnnotationProperties.PageId > source && annotation.AnnotationProperties.PageId <= destination) {
                    annotation.AnnotationProperties.PageId = parseInt(annotation.AnnotationProperties.PageId) + parseInt(movePageNumber);
                }
                else {
                    if (annotation.AnnotationProperties.PageId == oldIndex) {
                        annotation.AnnotationProperties.PageId = parseInt(newIndex);
                    }
                }
            }
            else {
                if (annotation.AnnotationProperties.PageId >= source && annotation.AnnotationProperties.PageId < destination) {
                    annotation.AnnotationProperties.PageId = parseInt(annotation.AnnotationProperties.PageId) + parseInt(movePageNumber);
                }
                else {
                    if (annotation.AnnotationProperties.PageId == oldIndex) {
                        annotation.AnnotationProperties.PageId = newIndex;
                    }
                }
            }
            UpdateAnnotationOnThumbnail(annotation);
        });
        arrayOfSignature.forEach(function (signature) {
            if (movePageNumber == -1) {
                if (signature.PageNumber > source && signature.PageNumber <= destination) {
                    signature.PageNumber += movePageNumber;
                    signature.PageId += movePageNumber;
                }
                else {
                    if (signature.PageNumber == oldIndex) {
                        signature.PageNumber = newIndex;
                        signature.PageId = newIndex;
                    }
                }
            }
            else {
                if (signature.PageNumber >= source && signature.PageNumber < destination) {
                    signature.PageNumber += movePageNumber;
                    signature.PageId += movePageNumber;
                }
                else {
                    if (signature.PageNumber == oldIndex) {
                        signature.PageNumber = newIndex;
                        signature.PageId = newIndex;
                    }
                }
            }
        });
        SelectPage(newIndex);
        HideActionInProgressScreen();
    }

    function Max(a, b) {
        if (a > b) {
            return a;
        }
        else {
            return b;
        }
    }

    function Min(a, b) {
        if (a < b) {
            return a;
        }
        else {
            return b;
        }
    }

    function MovePageNumberBy(a, b) {
        if (a > b) {
            return 1;
        }
        else {
            return -1;
        }
    }
}

function ValidateSwapToSave() {
    if (isSwaped) {
        confirmMessage(resources_Confirm, resources_ConfirmSwap, resources_Yes, true, function () {
            SaveButton_Click();
        });
    }
    return isSwaped;
}

function ValidateEditToSave() {
    if (isEdited) {
        confirmMessage(resources_Confirm, resources_ConfirmEdit, resources_Yes, true, function () {
            SaveButton_Click();
        });
    }
    return isEdited;
}

function ChangeSignStatus(arrayOfSigns) {
    if (arrayOfSigns.length > 0) {
        isSigned = true;
    }
    if (isSigned) {
        $("[tabid$='EditTab']").hide();
        if ($(".selected-menu-tab").attr("tabid") === "EditTab") {
            SelectTab("FileTab");
        }
    } else if (menuStatus.IsEditTabVisible) {
        $("[tabid$='EditTab']").show();
    }
    showHideSignatureLog();
}