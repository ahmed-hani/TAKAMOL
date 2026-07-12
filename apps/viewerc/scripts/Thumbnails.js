function CreateEmptyThumbnails(pagesCount) {
    for (var pageIndex = 1; pageIndex <= pagesCount; pageIndex++) {
        AddEmptyThumbnail(pageIndex);
        SetThumbnailUrlById(pageIndex, "apps/viewerc/images/thumbnailLoading.gif");
    }
}

function MonitorThumbnailsScrollBar() {
    var timer;
    $('#ThumbnailsDiv').on('scroll', function (event) {
        $("#ThumbnailContextMenu").hide();
        clearTimeout(timer);
        timer = setTimeout(refresh, 100);
    });

    var refresh = function () {
        LoadThumbnails(GetVisibleUnloadedThumbnails());
    };
}

function StopMonitoringThumbnailsScrollBar() {
    $('#ThumbnailsDiv').off('scroll');
}

function LoadThumbnails(thumbnailsDivs) {
	//alert("LoadThumbnails1");
    $(thumbnailsDivs).each(function () {
//    	console.log(this);
        LoadThumbnail(this);
    });
}

//load the thumbnail image for this page
function LoadThumbnailByPageIndex(pageIndex) {
	//alert("LoadThumbnailsByPageIndex");
    LoadThumbnail($(GetThumbnailDiv(pageIndex)));
}

//load the image for this thumbnail (will not check if thumbnail already loaded)
function LoadThumbnail(thumbnailDiv) {
	//alert("LoadThumbnails2");
    if (thumbnailDiv != null) {
    	//alert(1);
        var pageIndex = parseInt($(thumbnailDiv).attr('pageIndex'));
        var viewerFilePage = arrayPages.FirstOrNull(function (page) {
            return page.PageIndex == pageIndex;
        });
        //alert(2)
        if (viewerFilePage != null) {
        	//alert(3)
            SetThumbnailUrlById(pageIndex, viewerFilePage.ThumbnailUrl + "?date=" + (new Date().toJSON().replace(/:/gi, "-")));
            //scale thumbnail
            var thumbnailImgElement = $(GetThumbnailImg(pageIndex));
            var scale = viewerFilePage.PageImageHeight / viewerFilePage.PageImageWidth;
            //thumbnailImgElement.css("height", "auto");
            //thumbnailImgElement.css("width", "auto");
            $(thumbnailDiv).attr('loaded', 'true');
        }
        else {
        	//alert(4);
        	getViewerDataFromServToClient(pageIndex);
            //CallGetFilePageFromServer(pageIndex);
        }
    }
}

function GetVisibleUnloadedThumbnails() {
    var retVal = new Array();
    var thumbnailsUl = $("#ThumbnailsDiv");
    var unloadedThumbnails = GetUnloadedThumbnails();
    unloadedThumbnails.each(function () {
        if (IsElementPartiallyVisible(thumbnailsUl, this)) {
            retVal.push(this);
        }
        //else {
        //    return false;
        //}
    });
    return retVal;
}

function GetUnloadedThumbnails() {
    var thumbnailsUl = $("#ThumbnailsUl");
    return $("[loaded='false']");//[id$='ThumbnailDiv'];
}

function IsElementPartiallyVisible(containerElement, elementToBeChecked) {
    return (Math.abs($(elementToBeChecked).offset().top) < ($(containerElement).height() + $(containerElement).offset().top));
}

function IsElementTotallyVisible(container, el) {
    if (typeof jQuery === "function" && el instanceof jQuery) {
        el = el[0];
    }
    var rect = el.getBoundingClientRect();
    return (
        rect.top >= 0 &&
        rect.left >= 0 &&
        (rect.bottom <= container.height() || rect.bottom <= document.documentElement.clientHeight) &&
    (rect.right <= container.width() || rect.right <= document.documentElement.clientWidth)
    );
}

function LoadVisibleThumbnails() {
	var visibileThumbs=GetVisibleUnloadedThumbnails();
    LoadThumbnails(visibileThumbs);
    return visibileThumbs.length;
}

function ClearThumbnailSelectionTheme(pageIndex) {
    var thumbnailDiv = GetThumbnailDiv(pageIndex);
    $(thumbnailDiv).removeClass("thumbnail-div-selected");
    $(thumbnailDiv).removeClass("white-foreground");
}

function SetThumbnailSelectionTheme(pageIndex) {
    var thumbnailDiv = GetThumbnailDiv(pageIndex);
    $(thumbnailDiv).addClass("thumbnail-div-selected");
    $(thumbnailDiv).addClass("white-foreground");
}

function UnloadThumbnail(pageIndex) {
    UnloadThumbnailWithoutRefresh(pageIndex);
    SetThumbnailUrlById(pageIndex, "apps/viewerc/images/thumbnailLoading.gif");
}

function UnloadThumbnailWithoutRefresh(pageIndex) {
    var thumbnailDiv = GetThumbnailDiv(pageIndex);
    $(thumbnailDiv).attr('loaded', 'false');
}