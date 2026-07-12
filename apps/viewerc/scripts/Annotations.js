//AnnotationsButtons
var deletedAnnotations = new Array();
var annotations = new Array();
var currentAnnotation = null;
var annotationCounter = 0;
var scrollLeft = 0;
var fromStampAll = false;
var fromAddAnnotation = false;
var scrollBarWidth = 16; //function () {
//    var $outer = $("<div>").css({ visibility: "hidden", width: 100, overflow: "scroll" }).appendTo("body");
//    var widthWithScroll = $("<div>").css({ width: "100%" }).appendTo($outer).outerWidth();
//    $outer.remove();
//    return 100 - widthWithScroll;
//}();

function CreateAnnotationsButtons() {//AddAnnotationsButtons
    if (AnnotationsButtons.length == 0) {
        $("[tabid$='ReviewTab']").hide();
        $(".AnnotationButton").hide();
    }
    else {
        for (var i = 0; i < AnnotationsButtons.length; i++) {
            var annotationButton = AnnotationsButtons[i];
            CreateAnnotationButton(annotationButton.ID, annotationButton.ToolTip, annotationButton.IconCls, annotationButton.ToolTip, annotationButton.FunctionName, annotationButton.AnnotationName);
        }
    }
}

//load already saved annotations
function LoadAnnotations(annotationsProperties , isNew) {
	
	//alert(annotationsProperties);
	//console.log(annotationsProperties);
    if (annotationsProperties && annotationsProperties != "[]") {
        for (var i = 0; i < annotationsProperties.length; i++) {
        	if(isNew != undefined)
        		LoadAnnotation(annotationsProperties[i], isNew);
        	else
        		LoadAnnotation(annotationsProperties[i], true);
        }
    }
}

//load new/saved annotation
function LoadAnnotation(annotationProperties, isNew) {
	
    annotationCounter++;
    var mode = GetCurrentMode();
    var viewMode = true;
//    var viewMode = annotationProperties.Permission.Owner.toLowerCase() != currentUser.toLowerCase();
//    var isEditable = mode == "EditAndView" && !viewMode;
    var isEditable = false;
    if(menuStatus.IsCheckInVisible)
    	var isEditable = true;
    		
    if(annotationProperties.Type=="SignatureAnnotation")
    	isEditable = false;
    	
    annotationProperties.IsMovable = isEditable;
    annotationProperties.IsSelectable = isEditable;
    annotationProperties.IsResizable = isEditable;
    if (isNew) {
        annotationProperties.ZIndex = annotationCounter;
        DrawAnnotation(annotationProperties, viewMode);
    }

}

//coming from button click
function AddAnnotation(buttonId) {
    CancelCropButton_Click();
    if (!ValidateSwapToSave()) {
        fromAddAnnotation = true;
        var annotationButton = AnnotationsButtons.FirstOrNull(function (annotation) {
            return annotation.ID == buttonId;
        });
        var annotationPropertiesJSON = annotationButton.AnnotationProperties;//in this case the default values registered by the server
        var annotationProperties = JSON.parse(annotationPropertiesJSON);

        annotationProperties.AnnotationClientId = "Annotation_" + annotationCounter + "_" + new Date().toJSON().replace(/:/gi, "").replace(/-/gi, "").replace('.', '');
        //permissions
        annotationProperties.Permission = new AnnotationPermissions();
        if (currentUser != "undefined" && currentUser != "") {
            annotationProperties.Permission.Owner = currentUser;
        }
        if (annotationProperties.AnnotationName == "BlackOutAnnotation") {
            annotationProperties.Permission.ForceViewers = "Public";
        }
        else {
            annotationProperties.Permission.Viewers = "Public";
        }
        
        var selectedPage = GetSelectedViewerFilePage();
        var currentPageDiv = GetPageDiv();

        annotationProperties.ContainerSize.width = selectedPage.PageImageWidth;
        annotationProperties.ContainerSize.height = selectedPage.PageImageHeight;

        //fit annotation to image if image is too small
        if (annotationProperties.Size.height > selectedPage.PageImageHeight) {
            annotationProperties.Size.height = selectedPage.PageImageHeight;
        }
        if (annotationProperties.Size.width > selectedPage.PageImageWidth) {
            annotationProperties.Size.width = selectedPage.PageImageWidth;
        }

        annotationProperties.LayerIndex = currentPageIndex;
        annotationProperties.PageId = currentPageIndex;
        annotationProperties.Position.x = currentPageDiv[0].scrollLeft;
        annotationProperties.Position.y = currentPageDiv[0].scrollTop;
        LoadAnnotation(annotationProperties, true);
        fromAddAnnotation = false;
    }
}

//new or saved + add to array
function DrawAnnotation(annotationProperties, viewMode) {
    var annotationDiv = CreateAnnotationDiv(annotationProperties, viewMode);
    if (annotationProperties.Type == 2) {
        var textarea = CreateTextAreaForTextAnnotation(annotationProperties);
        textarea.appendTo(annotationDiv);
    }
    var annotation = new Annotation();
    annotation.AnnotationProperties = annotationProperties;
    var result = $.grep(annotations, function(e){ return e.AnnotationProperties.AnnotationClientId === annotation.AnnotationProperties.AnnotationClientId;  });

    if( result.length > 0)
    {
    	for(i = 0; i< result.length-1; i++)
    	{
    		annotations.splice(annotations.indexOf(result[i]),1);
    	}
    	annotations.splice(annotations.indexOf(result[result.length-1]),1, annotation);
    }
    else
    {
    	annotations.push(annotation);	
        if (annotationProperties.AnnotationBaseName == "BarcodeAnnotation" && fromAddAnnotation) {
            annotationProperties.Position.y = annotationProperties.Ratio.y * (parseInt(annotationProperties.ContainerSize.height) - parseInt(annotationProperties.Size.height));
            annotationProperties.Position.x = annotationProperties.Ratio.x * (parseInt(annotationProperties.ContainerSize.width) - parseInt(annotationProperties.Size.width));
        }
        UpdateAnnotationDivXYWH(annotationDiv, annotationProperties);
        GetPageDiv()[0].appendChild(annotationDiv[0]);
        AddAnnotationOnThumbnail(annotation);
        MonitorAnnotation(annotation);    	
    }
    

    
}

function ShowAnnotationsForPage(pageIndex) {
    for (var i = 0; i < annotations.length; i++) {
        if (annotations[i].AnnotationProperties.PageId != pageIndex) {
            annotations[i].AnnotationDiv().hide();
        }
        else {
            annotations[i].AnnotationDiv().show();
        }
    }
}
function DeletePageAnnotationsSig(pageIndex) {
    for (var i = annotations.length - 1; i >= 0 ; i--) {
        if (annotations[i].AnnotationProperties.PageId == pageIndex) {
        	if(annotations[i].AnnotationProperties.Type=="SignatureAnnotation")
{
            DeleteAnnotation(annotations[i]);
}
        }
    }
}

function DeletePageAnnotations(pageIndex) {
    for (var i = annotations.length - 1; i >= 0 ; i--) {
        if (annotations[i].AnnotationProperties.PageId == pageIndex) {
            DeleteAnnotation(annotations[i]);
        }
    }
}

function UpdateModeOnAllAnnotations(isEditable) {
    for (var i = 0; i < annotations.length ; i++) {
        UpdateModeOnAnnotation(annotations[i],isEditable);
    }
}
function UpdateModeOnAllAnnotationsSig() {
    for (var i = 0; i < annotations.length ; i++) {
    	if(annotations[i].AnnotationProperties.Type=="SignatureAnnotation")
    	{
        UpdateModeOnAnnotation(annotations[i]);
    	}
    }
}
function UpdateModeOnAnnotation(annotation,isEditable) {
    var mode = GetCurrentMode();
    var viewMode = true;
//    var viewMode = annotation.Permission.Owner.toLowerCase() != currentUser.toLowerCase();
//    var isEditable = mode == "EditAndView" && !viewMode;
    if(isEditable=="undefined")
    	isEditable = false;
    annotation.AnnotationProperties.IsMovable = isEditable;
    annotation.AnnotationProperties.IsSelectable = isEditable;
    annotation.AnnotationProperties.IsResizable = isEditable;

    //update div
    StopMonitoringAnnotation(annotation);

    if (isEditable) {
        MonitorAnnotation(annotation);
    }
}

function StopMonitoringAnnotation(annotation) {
    var annotationDiv = annotation.AnnotationDiv();

    annotationDiv.unbind("contextmenu");
    annotationDiv.unbind("click");
    DestroyDraggable(annotationDiv);
    DestoryResizable(annotationDiv);
//    if (annotation.AnnotationProperties.Type == "SignatureAnnotation") {
//    	var docUri = getParameterByName("id");
//    	var annotString = JSON.stringify(annotations);
//    	data = {
//    		DocUri: docUri,
//    		annotations: annotString
//    	};
//    	$.ajax({
//            type: "POST",
//            url: "ViewerConnector?C=checkin",
//            data: data,
//            dataType: "json",
//            success: function() {
//                alert("success"); },
//                error: function() {
//                    alert("error"); }
//        });
//    	}
    if (annotation.AnnotationProperties.Type == 2) {
        var imageObject = GetAnnotationImage(annotation);
        imageObject.unbind("dblclick");
    }
}

function MonitorAnnotation(annotation) {
    var annotationDiv = annotation.AnnotationDiv();

    //IsSelectable
    if (annotation.AnnotationProperties.IsSelectable) {
        annotationDiv.bind("contextmenu", function (event) {
            event.preventDefault();
            $("#AnnotationContextMenu").css({
                top: event.pageY + "px",
                left: event.pageX + "px",
                display: "block"
            });
            AnnotationClicked(annotation);
            if (annotation.AnnotationProperties.AnnotationName.toLowerCase() == "blackoutannotation" || annotation.AnnotationProperties.AnnotationName.toLowerCase() == "highlightannotation" || annotation.AnnotationProperties.Type == 3) {
                $("#AnnotationPropertiesLi").hide();
            }
            else {
                $("#AnnotationPropertiesLi").show();
            }
            if (annotation.AnnotationProperties.Type != 3) {
                $("#StampAllLi").hide();
            }
          /*  else {
                if (annotation.AnnotationProperties.AnnotationName.toLowerCase() != "barcodeannotation") {
                    $("#StampAllLi").show();
                }
                else {
                    $("#StampAllLi").hide();
                }
            }*/
        });
        annotationDiv.bind("click", function () {
            AnnotationClicked(annotation);
        });
    }

    //IsMovable
    if (annotation.AnnotationProperties.IsMovable) {
        annotationDiv.draggable({
            containment: '#CurrentPageImage',
            appendTo: '#internalPageDiv',
            start: CancelCropButton_Click,
            stop: function (ev, ui) {
                UpdateAnnotationFromDiv(annotation);
                UpdateAnnotationOnThumbnail(annotation);
            }
        });
    }

    //IsResizable
    if (annotation.AnnotationProperties.IsResizable) {
        var currentPageImage = GetCurrentPageImg();
        annotationDiv.resizable();
        annotationDiv.resize(function () {
            UpdateAnnotationFromDiv(annotation);
            UpdateAnnotationOnThumbnail(annotation);
        });
    }

    //Text Annotation
    if (annotation.AnnotationProperties.Type == 2) {
        MonitorTextAnnotation(annotation);
    }
}

function UpdateAnnotationFromDiv(annotation) {
    var div = annotation.AnnotationDiv();
    var divWidth = div.width();
    var divHeight = div.height();
    var divX = div[0].offsetLeft;
    var divY = div[0].offsetTop;

    var pageImageElement = GetCurrentPageImg();
    var newAnnotationX = (divX - pageImageElement[0].offsetLeft) / deltaZoom;
    var newAnnotationY = (divY - pageImageElement[0].offsetTop) / deltaZoom;
    annotation.AnnotationProperties.Position.x = newAnnotationX;
    annotation.AnnotationProperties.Position.y = newAnnotationY;

    annotation.AnnotationProperties.Size.width = divWidth / deltaZoom;
    annotation.AnnotationProperties.Size.height = divHeight / deltaZoom;
}

function AnnotationClicked(annotation) {
    SelectNewAnnotation(annotation);
}

function DestroyDraggable(div) {
    if ($(div).data('ui-draggable')) {
        div.draggable("destroy");
    }
}

function DestoryResizable(div) {
    if (div.hasClass("ui-resizable")) {
        div.resizable('destroy');
        div.removeClass("ui-resizable");
    }
}

function SelectNewAnnotation(annotation) {
    var annotationDiv;
    if (currentAnnotation != null) {
        annotationDiv = currentAnnotation.AnnotationDiv();
        annotationDiv.css("border", "none");
        annotationDiv.width(annotationDiv.width() + 6);
        annotationDiv.height(annotationDiv.height() + 6);
    }
    currentAnnotation = annotation;
    if (currentAnnotation != null) {
        annotationDiv = currentAnnotation.AnnotationDiv();
        annotationDiv.css("border", "3px dotted #8d9c0c");
        annotationDiv.width(annotationDiv.width() - 6);
        annotationDiv.height(annotationDiv.height() - 6);
    }
}

function UpdateAnnotationDivXYWH(annotationDiv, annotationProperties) {
    var currentPageImageElement = GetCurrentPageImg();
    var annotationSize = annotationProperties.Size;

    var annotationDivWidth = annotationSize.width * deltaZoom;
    var annotationDivHeight = annotationSize.height * deltaZoom;
    var annotationDivX = (annotationProperties.Position.x * deltaZoom) + currentPageImageElement[0].offsetLeft;// - scrollLeft;
    var annotationDivY = (annotationProperties.Position.y * deltaZoom) + currentPageImageElement[0].offsetTop;// - scrollTop;
    var zIndex = annotationProperties.ZIndex;
    annotationDiv.css({ top: annotationDivY, left: annotationDivX, width: annotationDivWidth, height: annotationDivHeight, zIndex: zIndex });
}

function CreateAnnotationDiv(annotationProperties, pageIndex, viewMode) {
    var annotationBaseName = annotationProperties.AnnotationBaseName;
    //div
    var annotationDiv = $('<div style="position: absolute; visibility: inherit; z-index: ' + annotationProperties.ZIndex + '"></div>');
    annotationDiv.attr("z-index", annotationProperties.ZIndex);
    //annotationDiv.attr("viewMode", viewMode);
    annotationDiv.attr("id", annotationProperties.AnnotationClientId + "_AnnotationDiv");
    //image
    var imageObject = $('<img style="width: 100%; height: 100%";" />');
    CallDrawAnnotationFromServer(annotationProperties, imageObject, fromStampAll);
    imageObject.attr("id", annotationProperties.AnnotationClientId + "_AnnotationImage");
    if (typeof (annotationProperties.Opacity) != "undefined" && annotationProperties.Opacity != 0) {
        imageObject.css("opacity", annotationProperties.Opacity);
    }
    imageObject.appendTo(annotationDiv);
    return annotationDiv;
}

function CallDrawAnnotationFromServer(annotationProperties, imageObject, isStampAll) {
    //if (annotationProperties.AnnotationBaseName = "ImageAnnotation") {
    //    if (typeof (annotationProperties.StampStyle.FontName.Name) != "undefined") {
    //        annotationProperties.StampStyle.FontName = annotationProperties.StampStyle.FontName.Name + ", " + annotationProperties.StampStyle.FontName.Size;
    //        annotationProperties.StampStyle.ArabicFontName = annotationProperties.StampStyle.ArabicFontName.Name + ", " + annotationProperties.StampStyle.ArabicFontName.Size;
    //    }
    //}
    //var stampStyle = annotationProperties.StampStyle;
    //delete annotationProperties.StampStyle;
	
	
	
	if( !( 'captionAboveText' in annotationProperties ))
		annotationProperties.captionAboveText= barcodeDfltAbove;
	if(!('captionBelowText' in annotationProperties ))
		annotationProperties.captionBelowText=barcodeDfltBelow;
	
	if( !( 'barCodeText' in annotationProperties ))
		annotationProperties.barCodeText=refNbr;
		
	
	
	
    var imageData = JSON.stringify({
        annotationName: annotationProperties.AnnotationBaseName,
        annotationBase: JSON.stringify(annotationProperties),
        fromStampAll: isStampAll
    }); 
    //annotationProperties.StampStyle = stampStyle;
    $.ajax({
        type: "POST",
        dataType: 'json',
//        contentType: 'application/json; charset=utf-8',
        data: {
        	annotationName: annotationProperties.AnnotationBaseName,
            annotationBase: JSON.stringify(annotationProperties),
        	dat   : JSON.stringify(annotationProperties),
        	docURI: getParameterByName("id")
        },
        url: 'DrawAnnotation',
        success: function (data) {
        	
        	if(data.s)
    		{
        		imageObject.attr('src', data.s);
    		}
        	else
    		{
        		imageObject.attr('src', "data:image/png;base64," + data.d);
    		}
        },
        error: function (jqXHR, textStatus, errorThrown) {
            alertMessage(resources_Error, textStatus, resources_Okay);
        }
    });
}


/*
function CallDrawAnnotationFromServer(annotationProperties, imageObject, isStampAll) {
    //if (annotationProperties.AnnotationBaseName = "ImageAnnotation") {
    //    if (typeof (annotationProperties.StampStyle.FontName.Name) != "undefined") {
    //        annotationProperties.StampStyle.FontName = annotationProperties.StampStyle.FontName.Name + ", " + annotationProperties.StampStyle.FontName.Size;
    //        annotationProperties.StampStyle.ArabicFontName = annotationProperties.StampStyle.ArabicFontName.Name + ", " + annotationProperties.StampStyle.ArabicFontName.Size;
    //    }
    //}
    //var stampStyle = annotationProperties.StampStyle;
    //delete annotationProperties.StampStyle;
    var imageData = JSON.stringify({
        annotationName: annotationProperties.AnnotationBaseName,
        annotationBase: JSON.stringify(annotationProperties),
        fromStampAll: isStampAll
    });
    //annotationProperties.StampStyle = stampStyle;
    $.ajax({
        type: "POST",
        dataType: 'json',
        //contentType: 'application/json; charset=utf-8',
        data: {
        	dat: JSON.stringify(annotationProperties),
        	//docURI: "getdocs:///DocMapCSDOCS.dPortal/"+getParameterByName("id")
        	docURI: getParameterByName("id")
        	},
        url: 'DrawAnnotation',
        success: function (data) {
        	if(data.d=='sign'){
        		AddSignatures(data.Signature);
        	}
        	else{
        		imageObject.attr('src', "data:image/png;base64," + data.d);
        	}
            
        },
        error: function (jqXHR, textStatus, errorThrown) {
            alertMessage("Error", textStatus, "Ok");
        }
    });
}
*/


function AnnotationPermissions() {
    this.Owner = "";
    this.Viewers = "";
    this.ForceViewers = "";
    this.IsExclusive = false;
}

function Annotation() {
    this.AnnotationProperties = "";
    this.AnnotationDiv = function () {
        return $("[id='" + this.AnnotationProperties.AnnotationClientId + "_AnnotationDiv']");
    };
    this.AnnotationThumbnail = function () {
        return $("[id='thumb_" + this.AnnotationProperties.AnnotationClientId + "']");
    };
}

function AddAnnotationOnThumbnail(annotation) {
    var thumbnailAnnotationDiv = annotation.AnnotationDiv().clone();
    thumbnailAnnotationDiv.attr("id", "thumb_" + annotation.AnnotationProperties.AnnotationClientId);
    thumbnailAnnotationDiv.children().attr("id", "thumbImg_" + annotation.AnnotationProperties.AnnotationClientId);
    thumbnailAnnotationDiv.children().css("position", "absolute");
    thumbnailAnnotationDiv.attr("class", "");
    CallDrawAnnotationFromServer(annotation.AnnotationProperties, thumbnailAnnotationDiv.children(), fromStampAll);
    var thumbnailDiv = GetThumbnailDiv(annotation.AnnotationProperties.PageId);
    thumbnailAnnotationDiv.appendTo(thumbnailDiv);

    UpdateAnnotationOnThumbnail(annotation);
}

function UpdateAnnotationOnThumbnail(annotation) {
    var annotationThumb = annotation.AnnotationThumbnail();
    var annotationProperties = annotation.AnnotationProperties;

    var frameWidth = annotationProperties.ContainerSize.width;
    var frameHeight = annotationProperties.ContainerSize.height;

    var thumbnailImg = $(GetThumbnailImg(annotation.AnnotationProperties.PageId));
    var annotationThumbWidth = Math.round(thumbnailImg.width() * annotationProperties.Size.width / frameWidth);
    var annotationThumbHeight = Math.round(thumbnailImg.height() * annotationProperties.Size.height / frameHeight);

    var offsetLeft = thumbnailImg.position().left;
    if ($("#ThumbnailsDiv").hasVerticalScrollBar() && typeof (LCID) != "undefined") {
        if (LCID == 1025) {
            offsetLeft -= scrollBarWidth;
        }
    }
    var offsetTop = thumbnailImg.position().top + $($("#thumbnailsMainDiv").children()[1]).scrollTop();

    //var offsetLeft = thumbnailImg[0].offsetLeft;
    //var offsetTop = thumbnailImg[0].offsetTop;

    var x = Math.round((thumbnailImg.width() * annotationProperties.Position.x / frameWidth) + offsetLeft);
    var y = Math.round((thumbnailImg.height() * annotationProperties.Position.y / frameHeight) + offsetTop);
    var zIndex = annotation.AnnotationProperties.ZIndex;
    annotationThumb.css({ width: annotationThumbWidth, height: annotationThumbHeight, top: y, left: x, zIndex: zIndex });
}

function UpdateAnnotationDivImage(annotation) {
    var annotationProperties = encodeURIComponent(JSON.stringify(annotation.AnnotationProperties));
    var image = GetAnnotationImage(annotation);
    CallDrawAnnotationFromServer(annotation.AnnotationProperties, image, fromStampAll);
    if (annotation.AnnotationProperties.Type == 2) {
        var textAnnotation = GetAnnotationTextArea(annotation);
        textAnnotation.css("font-size", annotation.AnnotationProperties.FontSize + "px");
        textAnnotation.css("font-family", annotation.AnnotationProperties.FontName);
    }
    else {
        image.css("opacity", annotation.AnnotationProperties.Opacity);
    }
    var thumbImage = GetAnnotationThumbImage(annotation);
    CallDrawAnnotationFromServer(annotation.AnnotationProperties, thumbImage, fromStampAll);
    if (annotation.AnnotationProperties.Type != 2) {
        thumbImage.css("opacity", annotation.AnnotationProperties.Opacity);
    }
}

function GetAnnotationImage(annotation) {
    return $("#" + annotation.AnnotationProperties.AnnotationClientId + "_AnnotationImage");
}

function GetAnnotationThumbImage(annotation) {
    return $("#thumbImg_" + annotation.AnnotationProperties.AnnotationClientId);
}

//text annotations
function CreateTextAreaForTextAnnotation(annotationProperties) {
    var color = GetKnownColorFromInt(annotationProperties.BackgroundColor.knownColor);
    var textAnnotation = $('<textarea onkeypress="return ImposeMaxLength(event, this, 300)" rows="4" cols="50" text=' + annotationProperties.Text +
        ' style="font-size: ' + annotationProperties.FontSize + 'pt;font-family: ' + annotationProperties.FontName +
        ';border: none; overflow: auto; position: relative; z-index: 99999;background-color : ' + color +
        '; display: none"></textarea>');
    textAnnotation.prop("id", annotationProperties.AnnotationClientId + "_textarea");
    return textAnnotation;
}

function MonitorTextAnnotation(annotation) {
    var annotationDiv = annotation.AnnotationDiv();
    var imageObject = GetAnnotationImage(annotation);

    if (annotation.AnnotationProperties.IsEditable) {
        imageObject.bind('dblclick', function (e) {
            ChangeImageToText(annotation);
            $(imageObject).height(0);
            $(imageObject).width(0);
            $(imageObject).css("visibility", "hidden");
        });
    }
}

function ChangeImageToText(annotation) {
    var div = annotation.AnnotationDiv();
    var width = div.width();
    var height = div.height();
    var textArea = GetAnnotationTextArea(annotation);
    var currentAnnotationProperties = annotation.AnnotationProperties;
    var backGroudColor = GetKnownColorFromInt(currentAnnotationProperties.BackgroundColor.knownColor);
    var font = currentAnnotationProperties.FontName;
    var fontColor = GetKnownColorFromInt(currentAnnotationProperties.FontColor);
    var fontSize = currentAnnotationProperties.FontSize;
    var isBold = currentAnnotationProperties.Bold;
    var isUnderline = currentAnnotationProperties.Underline;
    var isItalic = currentAnnotationProperties.Italic;

    textArea.show();
    textArea.width(width);
    textArea.height(height);
    textArea.val(currentAnnotationProperties.Text);
    textArea.css({ left: "0px", top: "0px", display: "relative" }); //left: left, top: top,
    if (isBold) {
        textArea.css({ 'font-weight': 'bold' });
    }
    else {
        textArea.css({ 'font-weight': 'normal' });
    }
    textArea.css({ 'font-family': font });
    if (isItalic) {
        textArea.css({ 'font-style': 'italic' });
    }
    else {
        textArea.css({ 'font-style': 'normal' });
    }
    if (isUnderline) {
        textArea.css({ 'text-decoration': 'underline' });
    }
    else {
        textArea.css({ 'text-decoration': 'none' });
    }
    textArea.css({ 'font-size': fontSize });
    textArea.css({ 'background-color': backGroudColor });
    textArea.css({ 'color': fontColor });
    textArea.select();
}

function ImposeMaxLength(Event, Object, MaxLen) {
    return (Object.value.length <= MaxLen) || (Event.keyCode == 8 || Event.keyCode == 46 || (Event.keyCode >= 35 && Event.keyCode <= 40));
}

function GetKnownColorFromInt(integerColor) {
    var retVal = "Blue";
    switch (integerColor) {
        case 1: { retVal = "ActiveBorder"; break; }
        case 2: { retVal = "ActiveCaption"; break; }
        case 3: { retVal = "ActiveCaptionText"; break; }
        case 4: { retVal = "AppWorkspace"; break; }
        case 5: { retVal = "Control"; break; }
        case 6: { retVal = "ControlDark"; break; }
        case 7: { retVal = "ControlDarkDark"; break; }
        case 8: { retVal = "ControlLight"; break; }
        case 9: { retVal = "ControlLightLight"; break; }
        case 10: { retVal = "ControlText"; break; }
        case 11: { retVal = "Desktop"; break; }
        case 12: { retVal = "GrayText"; break; }
        case 13: { retVal = "Highlight"; break; }
        case 14: { retVal = "HighlightText"; break; }
        case 15: { retVal = "HotTrack"; break; }
        case 16: { retVal = "InactiveBorder"; break; }
        case 17: { retVal = "InactiveCaption"; break; }
        case 18: { retVal = "InactiveCaptionText"; break; }
        case 19: { retVal = "Info"; break; }
        case 20: { retVal = "InfoText"; break; }
        case 21: { retVal = "Menu"; break; }
        case 22: { retVal = "MenuText"; break; }
        case 23: { retVal = "ScrollBar"; break; }
        case 24: { retVal = "Window"; break; }
        case 25: { retVal = "WindowFrame"; break; }
        case 26: { retVal = "WindowText"; break; }
        case 27: { retVal = "Transparent"; break; }
        case 28: { retVal = "AliceBlue"; break; }
        case 29: { retVal = "AntiqueWhite"; break; }
        case 30: { retVal = "Aqua"; break; }
        case 31: { retVal = "Aquamarine"; break; }
        case 32: { retVal = "Azure"; break; }
        case 33: { retVal = "Beige"; break; }
        case 34: { retVal = "Bisque"; break; }
        case 35: { retVal = "Black"; break; }
        case 36: { retVal = "BlanchedAlmond"; break; }
        case 37: { retVal = "Blue"; break; }
        case 38: { retVal = "BlueViolet"; break; }
        case 39: { retVal = "Brown"; break; }
        case 40: { retVal = "BurlyWood"; break; }
        case 41: { retVal = "CadetBlue"; break; }
        case 42: { retVal = "Chartreuse"; break; }
        case 43: { retVal = "Chocolate"; break; }
        case 44: { retVal = "Coral"; break; }
        case 45: { retVal = "CornflowerBlue"; break; }
        case 46: { retVal = "Cornsilk"; break; }
        case 47: { retVal = "Crimson"; break; }
        case 48: { retVal = "Cyan"; break; }
        case 49: { retVal = "DarkBlue"; break; }
        case 50: { retVal = "DarkCyan"; break; }
        case 51: { retVal = "DarkGoldenrod"; break; }
        case 52: { retVal = "DarkGray"; break; }
        case 53: { retVal = "DarkGreen"; break; }
        case 54: { retVal = "DarkKhaki"; break; }
        case 55: { retVal = "DarkMagenta"; break; }
        case 56: { retVal = "DarkOliveGreen"; break; }
        case 57: { retVal = "DarkOrange"; break; }
        case 58: { retVal = "DarkOrchid"; break; }
        case 59: { retVal = "DarkRed"; break; }
        case 60: { retVal = "DarkSalmon"; break; }
        case 61: { retVal = "DarkSeaGreen"; break; }
        case 62: { retVal = "DarkSlateBlue"; break; }
        case 63: { retVal = "DarkSlateGray"; break; }
        case 64: { retVal = "DarkTurquoise"; break; }
        case 65: { retVal = "DarkViolet"; break; }
        case 66: { retVal = "DeepPink"; break; }
        case 67: { retVal = "DeepSkyBlue"; break; }
        case 68: { retVal = "DimGray"; break; }
        case 69: { retVal = "DodgerBlue"; break; }
        case 70: { retVal = "Firebrick"; break; }
        case 71: { retVal = "FloralWhite"; break; }
        case 72: { retVal = "ForestGreen"; break; }
        case 73: { retVal = "Fuchsia"; break; }
        case 74: { retVal = "Gainsboro"; break; }
        case 75: { retVal = "GhostWhite"; break; }
        case 76: { retVal = "Gold"; break; }
        case 77: { retVal = "Goldenrod"; break; }
        case 78: { retVal = "Gray"; break; }
        case 79: { retVal = "Green"; break; }
        case 80: { retVal = "GreenYellow"; break; }
        case 81: { retVal = "Honeydew"; break; }
        case 82: { retVal = "HotPink"; break; }
        case 83: { retVal = "IndianRed"; break; }
        case 84: { retVal = "Indigo"; break; }
        case 85: { retVal = "Ivory"; break; }
        case 86: { retVal = "Khaki"; break; }
        case 87: { retVal = "Lavender"; break; }
        case 88: { retVal = "LavenderBlush"; break; }
        case 89: { retVal = "LawnGreen"; break; }
        case 90: { retVal = "LemonChiffon"; break; }
        case 91: { retVal = "LightBlue"; break; }
        case 92: { retVal = "LightCoral"; break; }
        case 93: { retVal = "LightCyan"; break; }
        case 94: { retVal = "LightGoldenrodYellow"; break; }
        case 95: { retVal = "LightGray"; break; }
        case 96: { retVal = "LightGreen"; break; }
        case 97: { retVal = "LightPink"; break; }
        case 98: { retVal = "LightSalmon"; break; }
        case 99: { retVal = "LightSeaGreen"; break; }
        case 100: { retVal = "LightSkyBlue"; break; }
        case 101: { retVal = "LightSlateGray"; break; }
        case 102: { retVal = "LightSteelBlue"; break; }
        case 103: { retVal = "LightYellow"; break; }
        case 104: { retVal = "Lime"; break; }
        case 105: { retVal = "LimeGreen"; break; }
        case 106: { retVal = "Linen"; break; }
        case 107: { retVal = "Magenta"; break; }
        case 108: { retVal = "Maroon"; break; }
        case 109: { retVal = "MediumAquamarine"; break; }
        case 110: { retVal = "MediumBlue"; break; }
        case 111: { retVal = "MediumOrchid"; break; }
        case 112: { retVal = "MediumPurple"; break; }
        case 113: { retVal = "MediumSeaGreen"; break; }
        case 114: { retVal = "MediumSlateBlue"; break; }
        case 115: { retVal = "MediumSpringGreen"; break; }
        case 116: { retVal = "MediumTurquoise"; break; }
        case 117: { retVal = "MediumVioletRed"; break; }
        case 118: { retVal = "MidnightBlue"; break; }
        case 119: { retVal = "MintCream"; break; }
        case 120: { retVal = "MistyRose"; break; }
        case 121: { retVal = "Moccasin"; break; }
        case 122: { retVal = "NavajoWhite"; break; }
        case 123: { retVal = "Navy"; break; }
        case 124: { retVal = "OldLace"; break; }
        case 125: { retVal = "Olive"; break; }
        case 126: { retVal = "OliveDrab"; break; }
        case 127: { retVal = "Orange"; break; }
        case 128: { retVal = "OrangeRed"; break; }
        case 129: { retVal = "Orchid"; break; }
        case 130: { retVal = "PaleGoldenrod"; break; }
        case 131: { retVal = "PaleGreen"; break; }
        case 132: { retVal = "PaleTurquoise"; break; }
        case 133: { retVal = "PaleVioletRed"; break; }
        case 134: { retVal = "PapayaWhip"; break; }
        case 135: { retVal = "PeachPuff"; break; }
        case 136: { retVal = "Peru"; break; }
        case 137: { retVal = "Pink"; break; }
        case 138: { retVal = "Plum"; break; }
        case 139: { retVal = "PowderBlue"; break; }
        case 140: { retVal = "Purple"; break; }
        case 141: { retVal = "Red"; break; }
        case 142: { retVal = "RosyBrown"; break; }
        case 143: { retVal = "RoyalBlue"; break; }
        case 144: { retVal = "SaddleBrown"; break; }
        case 145: { retVal = "Salmon"; break; }
        case 146: { retVal = "SandyBrown"; break; }
        case 147: { retVal = "SeaGreen"; break; }
        case 148: { retVal = "SeaShell"; break; }
        case 149: { retVal = "Sienna"; break; }
        case 150: { retVal = "Silver"; break; }
        case 151: { retVal = "SkyBlue"; break; }
        case 152: { retVal = "SlateBlue"; break; }
        case 153: { retVal = "SlateGray"; break; }
        case 154: { retVal = "Snow"; break; }
        case 155: { retVal = "SpringGreen"; break; }
        case 156: { retVal = "SteelBlue"; break; }
        case 157: { retVal = "Tan"; break; }
        case 158: { retVal = "Teal"; break; }
        case 159: { retVal = "Thistle"; break; }
        case 160: { retVal = "Tomato"; break; }
        case 161: { retVal = "Turquoise"; break; }
        case 162: { retVal = "Violet"; break; }
        case 163: { retVal = "Wheat"; break; }
        case 164: { retVal = "White"; break; }
        case 165: { retVal = "WhiteSmoke"; break; }
        case 166: { retVal = "Yellow"; break; }
        case 167: { retVal = "YellowGreen"; break; }
        case 168: { retVal = "ButtonFace"; break; }
        case 169: { retVal = "ButtonHighlight"; break; }
        case 170: { retVal = "ButtonShadow"; break; }
        case 171: { retVal = "GradientActiveCaption"; break; }
        case 172: { retVal = "GradientInactiveCaption"; break; }
        case 173: { retVal = "MenuBar"; break; }
        case 174: { retVal = "MenuHighlight"; break; }
    }

    return retVal;
}

function GetIntFromKnownColor(color) {
    var retVal = 28;
    switch (color) {
        case "ActiveBorder": { retVal = 1; break; }
        case "ActiveCaption": { retVal = 2; break; }
        case "ActiveCaptionText": { retVal = 3; break; }
        case "AppWorkspace": { retVal = 4; break; }
        case "Control": { retVal = 5; break; }
        case "ControlDark": { retVal = 6; break; }
        case "ControlDarkDark": { retVal = 7; break; }
        case "ControlLight": { retVal = 8; break; }
        case "ControlLightLight": { retVal = 9; break; }
        case "ControlText": { retVal = 10; break; }
        case "Desktop": { retVal = 11; break; }
        case "GrayText": { retVal = 12; break; }
        case "Highlight": { retVal = 13; break; }
        case "HighlightText": { retVal = 14; break; }
        case "HotTrack": { retVal = 15; break; }
        case "InactiveBorder": { retVal = 16; break; }
        case "InactiveCaption": { retVal = 17; break; }
        case "InactiveCaptionText": { retVal = 18; break; }
        case "Info": { retVal = 19; break; }
        case "InfoText": { retVal = 20; break; }
        case "Menu": { retVal = 21; break; }
        case "MenuText": { retVal = 22; break; }
        case "ScrollBar": { retVal = 23; break; }
        case "Window": { retVal = 24; break; }
        case "WindowFrame": { retVal = 25; break; }
        case "WindowText": { retVal = 26; break; }
        case "Transparent": { retVal = 27; break; }
        case "AliceBlue": { retVal = 28; break; }
        case "AntiqueWhite": { retVal = 29; break; }
        case "Aqua": { retVal = 30; break; }
        case "Aquamarine": { retVal = 31; break; }
        case "Azure": { retVal = 32; break; }
        case "Beige": { retVal = 33; break; }
        case "Bisque": { retVal = 34; break; }
        case "Black": { retVal = 35; break; }
        case "BlanchedAlmond": { retVal = 36; break; }
        case "Blue": { retVal = 37; break; }
        case "BlueViolet": { retVal = 38; break; }
        case "Brown": { retVal = 39; break; }
        case "BurlyWood": { retVal = 40; break; }
        case "CadetBlue": { retVal = 41; break; }
        case "Chartreuse": { retVal = 42; break; }
        case "Chocolate": { retVal = 43; break; }
        case "Coral": { retVal = 44; break; }
        case "CornflowerBlue": { retVal = 45; break; }
        case "Cornsilk": { retVal = 46; break; }
        case "Crimson": { retVal = 47; break; }
        case "Cyan": { retVal = 48; break; }
        case "DarkBlue": { retVal = 49; break; }
        case "DarkCyan": { retVal = 50; break; }
        case "DarkGoldenrod": { retVal = 51; break; }
        case "DarkGray": { retVal = 52; break; }
        case "DarkGreen": { retVal = 53; break; }
        case "DarkKhaki": { retVal = 54; break; }
        case "DarkMagenta": { retVal = 55; break; }
        case "DarkOliveGreen": { retVal = 56; break; }
        case "DarkOrange": { retVal = 57; break; }
        case "DarkOrchid": { retVal = 58; break; }
        case "DarkRed": { retVal = 59; break; }
        case "DarkSalmon": { retVal = 60; break; }
        case "DarkSeaGreen": { retVal = 61; break; }
        case "DarkSlateBlue": { retVal = 62; break; }
        case "DarkSlateGray": { retVal = 63; break; }
        case "DarkTurquoise": { retVal = 64; break; }
        case "DarkViolet": { retVal = 65; break; }
        case "DeepPink": { retVal = 66; break; }
        case "DeepSkyBlue": { retVal = 67; break; }
        case "DimGray": { retVal = 68; break; }
        case "DodgerBlue": { retVal = 69; break; }
        case "Firebrick": { retVal = 70; break; }
        case "FloralWhite": { retVal = 71; break; }
        case "ForestGreen": { retVal = 72; break; }
        case "Fuchsia": { retVal = 73; break; }
        case "Gainsboro": { retVal = 74; break; }
        case "GhostWhite": { retVal = 75; break; }
        case "Gold": { retVal = 76; break; }
        case "Goldenrod": { retVal = 77; break; }
        case "Gray": { retVal = 78; break; }
        case "Green": { retVal = 79; break; }
        case "GreenYellow": { retVal = 80; break; }
        case "Honeydew": { retVal = 81; break; }
        case "HotPink": { retVal = 82; break; }
        case "IndianRed": { retVal = 83; break; }
        case "Indigo": { retVal = 84; break; }
        case "Ivory": { retVal = 85; break; }
        case "Khaki": { retVal = 86; break; }
        case "Lavender": { retVal = 87; break; }
        case "LavenderBlush": { retVal = 88; break; }
        case "LawnGreen": { retVal = 89; break; }
        case "LemonChiffon": { retVal = 90; break; }
        case "LightBlue": { retVal = 91; break; }
        case "LightCoral": { retVal = 92; break; }
        case "LightCyan": { retVal = 93; break; }
        case "LightGoldenrodYellow": { retVal = 94; break; }
        case "LightGray": { retVal = 95; break; }
        case "LightGreen": { retVal = 96; break; }
        case "LightPink": { retVal = 97; break; }
        case "LightSalmon": { retVal = 98; break; }
        case "LightSeaGreen": { retVal = 99; break; }
        case "LightSkyBlue": { retVal = 100; break; }
        case "LightSlateGray": { retVal = 101; break; }
        case "LightSteelBlue": { retVal = 102; break; }
        case "LightYellow": { retVal = 103; break; }
        case "Lime": { retVal = 104; break; }
        case "LimeGreen": { retVal = 105; break; }
        case "Linen": { retVal = 106; break; }
        case "Magenta": { retVal = 107; break; }
        case "Maroon": { retVal = 108; break; }
        case "MediumAquamarine": { retVal = 109; break; }
        case "MediumBlue": { retVal = 110; break; }
        case "MediumOrchid": { retVal = 111; break; }
        case "MediumPurple": { retVal = 112; break; }
        case "MediumSeaGreen": { retVal = 113; break; }
        case "MediumSlateBlue": { retVal = 114; break; }
        case "MediumSpringGreen": { retVal = 115; break; }
        case "MediumTurquoise": { retVal = 116; break; }
        case "MediumVioletRed": { retVal = 117; break; }
        case "MidnightBlue": { retVal = 118; break; }
        case "MintCream": { retVal = 119; break; }
        case "MistyRose": { retVal = 120; break; }
        case "Moccasin": { retVal = 121; break; }
        case "NavajoWhite": { retVal = 122; break; }
        case "Navy": { retVal = 123; break; }
        case "OldLace": { retVal = 124; break; }
        case "Olive": { retVal = 125; break; }
        case "OliveDrab": { retVal = 126; break; }
        case "Orange": { retVal = 127; break; }
        case "OrangeRed": { retVal = 128; break; }
        case "Orchid": { retVal = 129; break; }
        case "PaleGoldenrod": { retVal = 130; break; }
        case "PaleGreen": { retVal = 131; break; }
        case "PaleTurquoise": { retVal = 132; break; }
        case "PaleVioletRed": { retVal = 133; break; }
        case "PapayaWhip": { retVal = 134; break; }
        case "PeachPuff": { retVal = 135; break; }
        case "Peru": { retVal = 136; break; }
        case "Pink": { retVal = 137; break; }
        case "Plum": { retVal = 138; break; }
        case "PowderBlue": { retVal = 139; break; }
        case "Purple": { retVal = 140; break; }
        case "Red": { retVal = 141; break; }
        case "RosyBrown": { retVal = 142; break; }
        case "RoyalBlue": { retVal = 143; break; }
        case "SaddleBrown": { retVal = 144; break; }
        case "Salmon": { retVal = 145; break; }
        case "SandyBrown": { retVal = 146; break; }
        case "SeaGreen": { retVal = 147; break; }
        case "SeaShell": { retVal = 148; break; }
        case "Sienna": { retVal = 149; break; }
        case "Silver": { retVal = 150; break; }
        case "SkyBlue": { retVal = 151; break; }
        case "SlateBlue": { retVal = 152; break; }
        case "SlateGray": { retVal = 153; break; }
        case "Snow": { retVal = 154; break; }
        case "SpringGreen": { retVal = 155; break; }
        case "SteelBlue": { retVal = 156; break; }
        case "Tan": { retVal = 157; break; }
        case "Teal": { retVal = 158; break; }
        case "Thistle": { retVal = 159; break; }
        case "Tomato": { retVal = 160; break; }
        case "Turquoise": { retVal = 161; break; }
        case "Violet": { retVal = 162; break; }
        case "Wheat": { retVal = 163; break; }
        case "White": { retVal = 164; break; }
        case "WhiteSmoke": { retVal = 165; break; }
        case "Yellow": { retVal = 166; break; }
        case "YellowGreen": { retVal = 167; break; }
        case "ButtonFace": { retVal = 168; break; }
        case "ButtonHighlight": { retVal = 169; break; }
        case "ButtonShadow": { retVal = 170; break; }
        case "GradientActiveCaption": { retVal = 171; break; }
        case "GradientInactiveCaption": { retVal = 172; break; }
        case "MenuBar": { retVal = 173; break; }
        case "MenuHighlight": { retVal = 174; break; }
    }
    return retVal;
}

function GetAnnotationTextArea(annotation) {
    return $("#" + annotation.AnnotationProperties.AnnotationClientId + "_textarea");
}

function UnselectTextAnnotation(annotation) {
    var textArea = GetAnnotationTextArea(annotation);
    if (textArea.length > 0) {
        if (textArea.val() != "" && textArea.val().length < 500) {
            annotation.AnnotationProperties.Text = textArea.val();
            textArea.val("");
            textArea.css("display", "none");
            var selectedAnnotationImage = GetAnnotationImage(annotation);
            selectedAnnotationImage.css("visibility", "visible");
            selectedAnnotationImage.height('100%');
            selectedAnnotationImage.width('100%');
            //selectedAnnotationImage.click();
        }
    }
}

function DeleteAnnotationContextButton_Click() {
	HideContextMenu();
	DeleteAnnotation(currentAnnotation);
}

function HideContextMenu() {
	$(".context-menu").hide(50);
}

function ManageAnnotationPermissionContextButton_Click() {
    OpenManageAnnotationPermissionDialog(currentAnnotation);
}

function OpenManageAnnotationPermissionDialog(annotation) {
    var isBlackout = false;
    if (annotation.AnnotationProperties.AnnotationName == "BlackOutAnnotation") {
        isBlackout = true;
    }
    var url = "ShowPage?Template=apps/viewerc/templates/AnnotationPermissions.html&UseFM=yes&CSRFId=${se.CSRFId}&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&AnnotationPropertiesJSON=" + encodeURIComponent(JSON.stringify(annotation.AnnotationProperties.Permission)) + "&ItemGuid=" + $("[id$='ItemGuidHiddenField']").val() + "&isBlackout=" + isBlackout;

    OpenDialog('DialogIframe', 'DialogDiv', url, '550', '600', resources_AnnotationPermissions, function (result, data) {
        if (result == 1) {
            annotation.AnnotationProperties.Permission = JSON.parse(data);
        }
    });
}

function DeleteAnnotation(annotation) {
    //remove from objects
    deletedAnnotations.push(annotation);
    var index = annotations.indexOf(annotation);
    var result = $.grep(annotations, function(e){ return e.AnnotationProperties.AnnotationClientId === annotation.AnnotationProperties.AnnotationClientId;  });

    if( result.length > 0)
    {
    	for(i = 0; i< result.length; i++)
    	{
    		annotations.splice(annotations.indexOf(result[i]),1);
    	}
    }
    //annotations.splice(index, 1);

    //remove div
    var annotationDiv = annotation.AnnotationDiv();
    annotationDiv.remove();

    //remove thumbnail div
    var thumbnailAnnotationDiv = annotation.AnnotationThumbnail();
    thumbnailAnnotationDiv.remove();
}

function EditAnnotationPropertiesContextButton_Click() {
    OpenAnnotationPropertiesDialog(currentAnnotation);
}

function OpenAnnotationPropertiesDialog(annotation) {
    var url = "ShowPage?Template=apps/viewerc/templates/AnnotationProperties.html&CSRFId=${CSRFId}&UseFM=yes&language=" + viewerLanguage + "&mode=" + viewerOpenMode + "&ItemGuid=" + $("[id$='ItemGuidHiddenField']").val(); //AnnotationPropertiesJSON=' + encodeURIComponent(JSON.stringify(annotation.AnnotationProperties)) + '&IsDlg=1';
    sessionStorage.setItem("AnnotationPropertiesJSON", JSON.stringify(annotation.AnnotationProperties));
    OpenDialog('DialogIframe', 'DialogDiv', url, '410', '300', resources_AnnotationProperties, function (result, data) {
        if (result == 1) {
            annotation.AnnotationProperties = data;
            UpdateAnnotationDivImage(annotation);
        }
    });
}

//Send to back
function SendAnnotationToBackContextButton_Click() {
    SendToBack(currentAnnotation);
}

function SendToBack(annotation) {
    annotation.AnnotationProperties.ZIndex = -1;
    annotations.sort(function (a, b) { return a.AnnotationProperties.ZIndex - b.AnnotationProperties.ZIndex; });
    for (var i = 0; i < annotations.length; i++) {
        if (annotations[i].AnnotationProperties.PageId == annotation.AnnotationProperties.PageId) {
            annotations[i].AnnotationProperties.ZIndex = i + 1;
        }
    }
    UpdateAnnotationsDivs(annotation.AnnotationProperties.PageId);
}

//Bring to front
function BringAnnotationToFrontContextButton_Click() {
    BringToFront(currentAnnotation);
}

function BringToFront(annotation) {
    annotation.AnnotationProperties.ZIndex = GetMaxZIndex() + 1;
    UpdateAnnotationsDivs(currentPageIndex);
}

function GetMaxZIndex() {
    var max = annotations[0].AnnotationProperties.ZIndex;
    annotations.forEach(function (a) {
        if (a.AnnotationProperties.ZIndex > max) {
            max = a.AnnotationProperties.ZIndex;
        }
    });
    return max;
}

function UpdateAnnotationsDivs(pageIndex) {
    for (var i = 0; i < annotations.length; i++) {
        if (annotations[i].AnnotationProperties.PageId == pageIndex) {
            UpdateAnnotationDivXYWH(annotations[i].AnnotationDiv(), annotations[i].AnnotationProperties);
            UpdateAnnotationOnThumbnail(annotations[i]);
        }
    }
}

function StampAllContextButton_Click() {
    confirmMessage(resources_StampAll, resources_StampAllConfirmation, resources_Yes, true, function () {
        StampAllPages(currentAnnotation);
    });
}

function StampAllPages(properties) {
    fromStampAll = true;
    for (var i = 1; i <= pagesCount; i++) {
        if (i != currentPageIndex) {
            var propertiesAsString = JSON.stringify(properties.AnnotationProperties);
            var annotationProperties = JSON.parse(propertiesAsString);
            annotationProperties.AnnotationClientId = "Annotation_" + annotationCounter + "_" + new Date().toJSON().replace(/:/gi, "").replace(/-/gi, "").replace('.', '');
            annotationProperties.AnnotationId = 0;
            if (typeof (annotationProperties.oldAnnotationId) != "undefined" && annotationProperties.oldAnnotationId != null) {
                delete annotationProperties.oldAnnotationId;
            }
            if (typeof (annotationProperties.StampInformation) != "undefined") {
                annotationProperties.StampInformation.StampDate = "/Date(253402293599999+0200)/";
            }
            annotationProperties.PageId = i;
            var viewMode = annotationProperties.Permission.Owner.toLowerCase() != currentUser.toLowerCase();
            DrawAnnotation(annotationProperties, viewMode);
        }
    }
    fromStampAll = false;
    ShowAnnotationsForPage(currentPageIndex);
}