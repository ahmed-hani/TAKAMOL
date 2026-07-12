function ResizeThumbnailsAndPageDiv(){
    vpw = $(window).width();
    vph = $(window).height();
    tabChosen = $(".NavigationBarUl > li.selected-menu-tab").attr("tabid");
    if (tabChosen == undefined || tabChosen == '') {
        toolbarHeight = document.getElementById("FileTab").clientHeight;
    } else {
        toolbarHeight = document.getElementById(tabChosen).clientHeight;
    }
    if (toolbarHeight == 0) toolbarHeight = 42;
    var usedHeight = toolbarHeight + document.getElementById("navigationBar").clientHeight;
    var newSize = vph - usedHeight;
    $("#middleDiv").height(newSize);
    $(".ResponsiveTabMenu").height(newSize);
    $("#pageDiv").height(newSize);
    ResizeLeftAccordionSections();
    //if (isMobile.any()) {
    //    $(".dragIcon").show();
    //} else {
    //    $(".dragIcon").hide();
    //}
}

function ResizeMiddleSection() {
	 accordionMainDivWidth = document.getElementById("accordionMainDiv").clientWidth;
	 $("#pageDiv").css("width", "calc(100% - (" + accordionMainDivWidth + "px + 2px))");
}
function GetToolbarHeight() {
    tabChosen = $(".NavigationBarUl>li.selected-menu-tab").attr("tabid");
    if (tabChosen == undefined || tabChosen == '') {
        return document.getElementById("FileTab").clientHeight;
    } else {
        return document.getElementById(tabChosen).clientHeight;
    }
}
function ResizeInternalPageDiv() {
    toolbarHeight = GetToolbarHeight();
    var menuHeights;
    if (toolbarHeight != 0) {
        menuHeights = toolbarHeight + document.getElementById("navigationBar").clientHeight;
    } else {
        menuHeights = document.getElementById("pagerContainer").clientHeight + document.getElementById("navigationBar").clientHeight;
    }
    $("#middleDiv").css("height", "calc(100% - " + menuHeights + "px)");
    $(".ResponsiveTabMenu").css("top", menuHeights + "px");
    $(".ResponsiveTabMenu").css("height", "calc(100% - " + menuHeights + "px)");
    ResizeLeftAccordionSections();
}
function ToggleLeftMenu(MenuId) {
    $('#' + MenuId).toggle("slide");
}
function ToggleLeftAccordion() {
    $('#accordionMainDiv').toggle("slide", function () {
        if ($("#accordionMainDiv").is(":visible")) {           
            $("#ToggleThumbnailsIcon > i").addClass("Active");
            $("#ToggleThumbnailsIcon > i").attr("title", resources_HideThumbnails);
            $("#pageDiv").removeClass("FullView");
            FitWidthButton_Click();
            //SetViewerDisplayMode();
        } else {
            $("#ToggleThumbnailsIcon > i").removeClass("Active");
            $("#ToggleThumbnailsIcon > i").attr("title", resources_ShowThumbnails);
            $("#pageDiv").addClass("FullView");
            FitWidthButton_Click();
            //SetViewerDisplayMode();
        }
    });
}
function ResizeLeftAccordionSections() {
    //Resizing the accordions, hiding all and showing just the thumbnails by default
    var accordionHeight = document.getElementById("accordionMainDiv").clientHeight;
    var calculatedHeight = 0;
    $('#accordionMainDiv .li_accordion .a_accordion').each(function (i, items_list) {
        calculatedHeight += items_list.clientHeight + 1;
        $(this).addClass("NotOpened");
    });
    $("#accordionMainDiv .li_accordion .accordion").css("height", "calc(" + accordionHeight + "px - " + calculatedHeight + "px)");
    $("#accordionMainDiv .li_accordion .accordion").each(function () {
        $(this).hide();
    })
    $("#ThumbnailsDiv").show();
    $("#thumbnailAccordion > .a_accordion").removeClass("NotOpened");
}
function HideThumbnails() {
    $('#thumbnailsMainDiv').animate({ width: '30px' }, function () { ResizeMiddleSection(); });
    $("#ShowAnchor").show();
    $("#HideAnchor").hide();
    $("#ThumbnailsDiv").hide();
    $("#thumbnailsMainDiv > div > span").hide();
}

function ShowThumbnails() {
    $('#thumbnailsMainDiv').animate({ width: '160px' }, function () { ResizeMiddleSection(); });
    $("#ShowAnchor").hide();
    $("#HideAnchor").show();
    $("#ThumbnailsDiv").show();
    $("#thumbnailsMainDiv > div > span").show();
}

function ShowSignaturePart() {
    $('#signatureMainDiv').animate({ width: '160px' }, function () { ResizeMiddleSection(); });
    $("#ShowAnchorSignature").hide();
    $("#HideAnchorSignature").show();
    $("#SignatureDiv").show();
    $("#signatureMainDiv > div > span").show();
}

function HideSignaturePart() {
    $('#signatureMainDiv').animate({ width: '30px' }, function () { ResizeMiddleSection(); });
    $("#ShowAnchorSignature").show();
    $("#HideAnchorSignature").hide();
    $("#SignatureDiv").hide();
    $("#signatureMainDiv > div > span").hide();
}

function SelectTab(tabId, resizingDiv) {
    $("[menu-tab='true']").each(function () {
        $(this).addClass('hidden');
    });
    $('#' + tabId).removeClass('hidden');
    $("[tabId]").each(function () {
        $(this).removeClass("selected-menu-tab");
    });
    $("[tabId='" + tabId + "']").addClass("selected-menu-tab");
    //ResizeInternalPageDiv();
    //$(".ResponsiveTabMenu").hide();

    if (isMobile.any()) {
        if (!$('#Responsive' + tabId + 'Ul').is(':visible')) {
            $(".ResponsiveTabMenu").hide();
            ResizeInternalPageDiv();
            if (!resizingDiv) {
                ToggleLeftMenu('Responsive' + tabId + 'Ul');
            }
        }
    } else {
        if ($(window).width() < 767) {
            if (!$('#Responsive' + tabId + 'Ul').is(':visible')) {
                $(".ResponsiveTabMenu").hide();
                ResizeInternalPageDiv();
                if (!resizingDiv) {
                    ToggleLeftMenu('Responsive' + tabId + 'Ul');
                }
            }
        }
    }
}

//thumbnails
function AddEmptyThumbnail(pageIndex) {
	//alert("AddEmptyThumbnail");
    var thumbnailsUl = document.getElementById('ThumbnailsUl');
    var newThumbnailLi = document.createElement('li');
    newThumbnailLi.id = "ThumbnailLi" + pageIndex;
    var elementInnerHtml = '<div isThumbnail="true" loaded="false" id="ThumbnailDiv' + pageIndex + '" pageIndex="' + pageIndex + '" class="thumbnail-div" onclick="SelectPage(' + pageIndex + ');">' +
                                '<div class="thumbnail-wrapper-div">' +
                                    '<div id="ThumbnailDivImg' + pageIndex + '" class="thumbnail-img-div">' +
                                        '<img id="ThumbnailImg' + pageIndex + '" src="" class="thumbnail-img" alt="' + pageIndex + '" />' +
                                    '</div>' +
                                    '<div class="pageNumber-label">' +
                                        '<span>' + pageIndex + '</span>';
    if (isMobile.any()) {
        elementInnerHtml += '<i class="dragIcon" title="' + resources_dragThumbnail + '"></i>';
        elementInnerHtml += '<i class="contextMenu"></i>';
    };
    elementInnerHtml += '</div>' +
                                '</div>' +
                           '</div>';
    newThumbnailLi.innerHTML = elementInnerHtml;
    $(newThumbnailLi).height("150"); // needed for the sortable functionality
    thumbnailsUl.appendChild(newThumbnailLi);
}

function GetThumbnailLi(pageIndex) {
	//alert("GetThumbnailDiv");
	return document.getElementById('ThumbnailLi' + pageIndex);
}

function GetThumbnailDiv(pageIndex) {
	//alert("GetThumbnailDiv");
    return document.getElementById('ThumbnailDiv' + pageIndex);
}

function GetThumbnailImg(pageIndex) {
	//alert("GetThumbnailImg");
    return document.getElementById('ThumbnailImg' + pageIndex);
}

function GetThumbnailImgContainer(pageIndex) {
	//alert("GetThumbnailImgContainer")
    return document.getElementById('ThumbnailDivImg' + pageIndex);
}

function SetThumbnailUrlById(pageIndex, url) {
	//alert("SetThumbnailUrlById(: pageIndex: "+pageIndex+"--url:: "+url);
    $(GetThumbnailImg(pageIndex)).attr('src', url);
}

function HideThumbnail(pageIndex) {
    var thumbnailLi = document.getElementById('ThumbnailLi' + pageIndex);
    var thumbnailDiv = document.getElementById('ThumbnailDivImg' + pageIndex);
    var img = $(thumbnailDiv).find('img');
    $(thumbnailLi).attr("deleted", "deleted");
    $("<div deleteOverlay='true'>Deleted</div>").css({
        position: "absolute",
        width: "100%",
        height: "100%",
        top: 0,
        left: 0,
        background: 'gray',
        opacity: '0.5'
    }).appendTo($(thumbnailDiv).css("position", "relative"));
    $(thumbnailLi).hide();
}

function DeleteThumbnail(pageIndex) {
    var thumbnailsUl = document.getElementById('ThumbnailsUl');
    var thumbnailLi = document.getElementById('ThumbnailLi' + pageIndex);
    thumbnailsUl.removeChild(thumbnailLi);
}

//function ShowAllHiddenThumbnails() {
//    //$("li[deleted='deleted']").each(function () {
//    //    //window.location.href = window.location.href;
//    //    $(this).show();
//    //});
//    $("div[deleteOverlay='true']").remove();
//}

//function RefreshAfterDelete() {
//    $("li[deleted='deleted']").each(function () {
//        $(this).remove();
//    });
//}

//main page
function SetSelectedPageUrl(url) {
	//alert("SetSelectedPageUrl");
    $(GetCurrentPageImg()).attr('src', url);
}

function GetCurrentPageImg() {
	//alert("GetCurrentPageImg");
    return $("[id$='CurrentPageImage']");
}

function GetPageDiv() {
	//alert("GetPageDiv");
    return $("#internalPageDiv");
}

//annotations buttons
function CreateAnnotationButton(buttonId, buttonName, className, tooltip, functionName, annotationName) {
    if (buttonId.indexOf('StampAnnotation') == 0) {
        CreateStampButton(buttonId, buttonName, className, tooltip, functionName);
    }
    else {
    	if (buttonId.indexOf('BlackOutAnnotation') == 0 || buttonId.indexOf('HighlightAnnotation') == 0 || buttonId.indexOf('TextAnnotation') == 0  ) {
        	
    		
        var reviewTabUl;
//        var relocateAnnotation = GetQueryVariable("relocateAnnotation");
        if (relocateAnnotations === true) {
            reviewTabUl = document.getElementById("FileTabUl");
        } else {
            reviewTabUl = document.getElementById("ReviewTabUl");
        }
        var newButtonLi = document.createElement('li');
        newButtonLi.id = buttonId;
        $(newButtonLi).addClass('SeparatorBorder');
        $(newButtonLi).addClass('AnnotationButton');
        newButtonLi.setAttribute("unselectable", "on");
        var elementInnerHtml = '<a onclick="' + functionName + '(\'' + buttonId + '\')" unselectable="on" title="' + tooltip + '"><i class="' + className + '"></i><span class="Hidden">' + annotationName + '</span></a>';
        newButtonLi.innerHTML = elementInnerHtml;
        reviewTabUl.appendChild(newButtonLi);

        var responsiveReviewTabUl;
        if (relocateAnnotations === true) {
            responsiveReviewTabUl = document.getElementById("ResponsiveFileTabUl");
        } else {
            responsiveReviewTabUl = document.getElementById("ResponsiveReviewTabUl");
        }
        var responsivenewButtonLi = document.createElement('li');
        if (buttonId == "LineAnnotation_Button" || buttonId == "StickyNoteAnnotation_Button" || buttonId == "HandwriteAnnotation_Button") {
            $(responsivenewButtonLi).addClass('Separator');
        }
        responsivenewButtonLi.id = "Resp" + buttonId;
        responsivenewButtonLi.setAttribute("unselectable", "on");
        var responsiveElementInnerHtml = '<a onclick="' + functionName + '(\'' + buttonId + '\')" unselectable="on" title="' + tooltip + '"><span class="menu-button-label">' + annotationName + '</span></a>';
        responsivenewButtonLi.innerHTML = responsiveElementInnerHtml;
        responsiveReviewTabUl.appendChild(responsivenewButtonLi);
    	}
    }
}

function CreateStampButton(buttonId, buttonName, className, tooltip, functionName) {
    var reviewTabUl;
//    var relocateAnnotation = GetQueryVariable("relocateAnnotation");
    if (relocateAnnotations === true) {
        reviewTabUl = document.getElementById("FileTabUl");
    } else {
        reviewTabUl = document.getElementById("ReviewTabUl");
    }
    var stampsDropDownUl = document.getElementById('StampsDropDownUl');
    if (!stampsDropDownUl) {
        var stampsDropDownLi = document.createElement('li');
        stampsDropDownLi.id = 'StampsDropDownLi';
        $(stampsDropDownLi).addClass('SeparatorBorder');
        $(stampsDropDownLi).addClass('AnnotationButton');
        var elementInnerHtml = '<a unselectable="on" title= "${tr.Stamp}"><i class="' + className + '"></i><span class="Hidden">${tr.Stamp}</a>';
        stampsDropDownLi.innerHTML = elementInnerHtml;
        stampsDropDownUl = document.createElement('ul');
        stampsDropDownUl.id = 'StampsDropDownUl';
        stampsDropDownLi.appendChild(stampsDropDownUl);
        $(stampsDropDownUl).addClass('DropDownMenu');
        reviewTabUl.appendChild(stampsDropDownLi);
    }

    var newButtonLi = document.createElement('li');
    newButtonLi.id = buttonId;
    newButtonLi.setAttribute("unselectable", "on");
    var elementInnerHtml = '<a onclick="' + functionName + '(\'' + buttonId + '\')" unselectable="on" title="${tr.Stamp} ' + tooltip + '"><span class="menu-button-label">${tr.Stamp} ' +  tooltip + '</span></a>';
    newButtonLi.innerHTML = elementInnerHtml;
    stampsDropDownUl.appendChild(newButtonLi);

    //Responsive Stamps
    var responsiveReviewTabUl;
    if (relocateAnnotations === true) {
        responsiveReviewTabUl = document.getElementById("ResponsiveFileTabUl");
    } else {
        responsiveReviewTabUl = document.getElementById("ResponsiveReviewTabUl");
    }
    var respNewButtonLi = document.createElement('li');
    respNewButtonLi.id = "Resp" + buttonId;
    respNewButtonLi.setAttribute("unselectable", "on");
    var respElementInnerHtml = '<a onclick="' + functionName + '(\'' + buttonId + '\')" unselectable="on" title="${tr.Stamp} ' + tooltip + '"><span class="menu-button-label">${tr.Stamp} ' + tooltip + '</span></a>';
    respNewButtonLi.innerHTML = respElementInnerHtml;
    responsiveReviewTabUl.appendChild(respNewButtonLi);
}