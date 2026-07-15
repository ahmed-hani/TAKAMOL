function DrawAnnotations(annotationsArray, textLayer) {//draws all annotations from annotation objects array
    if(annotationsArray.length)
    {
        $(annotationsArray).each(function () {
                                 var annotation = this;
                                 DrawAnnotationObject(annotation, textLayer);
                                 });
    }
}

//---JAC
function createOrUpdateCounterPage(page, diff){
    var counterFound = false;
    var counterPage;
    for(var i=0 ; i < counterArray.length ; i++){
        counterPage = counterArray[i];
        if(counterPage[0] == Number(page)){
            counterFound = true;
            break;
        }
    }
    if(counterFound){
        counterPage[1] += diff;
    }else{
        var pageAnnotations = AnnotationsArray["'" + page + "'"];
        var count = 1;
        if(pageAnnotations != undefined){
            count = pageAnnotations.length + diff;
        }
        counterPage = createCounterPage(Number(page),count);
        counterArray.push(counterPage);
    }
    return counterPage;
}
//
function createCounterPage(page,count){
    var counterPage = new Array();
    counterPage.push(page);
    counterPage.push(count);
    return counterPage;
}
//

function DrawAnnotationObject(annotation, textLayer) {
    
    if (annotation && !annotation.Hidden) {
        $('div[id^="resizable"]').css("border", "1px solid transparent");
        $(".resizable_menu").css("visibility", "hidden");
        
        var scaleValue = PDFView.pdfViewer.currentScale;
        var id = annotation.Id;
//        var annotationCount = id;
        
        var pageIndex = $('.textLayer').length - 1;
        
        var parentWidth = $("#pageContainer" + (parseInt(annotation.Page))).children(".textLayer").width();
        var parentHeight = $("#pageContainer" + (parseInt(annotation.Page))).children(".textLayer").height();
        
        if(!parentWidth || !parentHeight)
        {
            parentWidth=$("#pageContainer" + (pageIndex+1))[0].clientWidth;
            parentHeight=$("#pageContainer" + (pageIndex+1))[0].clientHeight;
        }
        
        var xPosition;
        var yPosition;
        var width;
        var height;
        
        if(annotation.New){
            
            annotation.ParentHeight=parentHeight/scaleValue;
            annotation.ParentWidth=parentWidth/scaleValue;
            xPosition = annotation.X * scaleValue;
            yPosition = annotation.Y * scaleValue;
            width = annotation.Width * scaleValue;
            height = annotation.Height * scaleValue;
            
        }else
        {
            annotation.ParentHeight=parentHeight;
            annotation.ParentWidth=parentWidth;
            xPosition = annotation.X * parentWidth * scaleValue;
            yPosition = annotation.Y * parentHeight * scaleValue;
            annotation.X =xPosition;
            annotation.Y=yPosition;
            width = annotation.Width * parentWidth * scaleValue;;
            height = annotation.Height * parentHeight * scaleValue;
            annotation.Width =width;
            annotation.Height=height;
        }
        var imageName = annotation.ImageName;
        var draggableDiv;
        
        switch (annotation.Type)
        {
            case 1://stamp
            case "1":
            case 2://highlight
            case "2":
            case 4://circle
            case "4":
            case 5://rectangle
            case "5":
            case 9://barcode
            case "9":
            default:
            {
                draggableDiv = CreateStamp(annotation, false);
                break;
            }
            case 7://automatic signature
            case "7":
            {
                draggableDiv = CreateStamp(annotation, true);
                break;
            }
            case 13://initial
            case "13":
            {
                draggableDiv = CreateStamp(annotation, true);
                break;
            }
            case 8://manual signature
            case "8":
            {
                if (!annotation.ImageName || annotation.ImageName == "") {//the annotation is newly added not saved yet
                    annotation.ImageName = document.getElementById('hd_HandSignatureFileName').value;
                }
                draggableDiv = CreateStamp(annotation, true);
                break;
            }
            case 10://hand writing
            case "10":
            {
                draggableDiv = CreateStamp(annotation, false);
                break;
            }
            case 3://note
            case "3":
            case 20://sticky note
            case "20":
            {
                draggableDiv = CreateNote(annotation);
                break;
            }
        }
        
        annotation['DIV'] = $(draggableDiv);
        
        $(textLayer).append($(draggableDiv));
        $(textLayer).css("cursor", "default");
        
        if (annotation.Type == 3 && annotation.Text == "")//---NGH >> new text annotation >> focus
        {
            document.getElementById("annotationNote_" + annotation.Id).focus();
        }
        $(draggableDiv).draggable({
                                  containment: $(textLayer).parent(),
                                  cursor: "move",
                                  stop: function (event, ui) {
                                  
                                  var scaleValue = PDFView.pdfViewer.currentScale;
                                  
                                  var x;var y;
                                  if(annotation.New){
                                  x = $(this).position().left / scaleValue;
                                  y = $(this).position().top / scaleValue;
                                  }else
                                  {
                                  x = $(this).position().left ;
                                  y = $(this).position().top ;
                                  }
                                  
                                  annotation.X = x;
                                  annotation.Y = y;
                                  //
                                  if(annotation.Type == 7 || annotation.Type == 8 || annotation.Type == '7' || annotation.Type == '8')//---signature
                                  {
                                  UpdateChildSignaturesCoordinations(annotation);
                                  }
                                  }
                                  });
        
        $(draggableDiv).children(".ui-widget-content").resizable({
                                                                 stop: function (event, ui) {
                                                                 
                                                                 UpdateAnnotationSize(annotation, this);
                                                                 }
                                                                 });
        if(DisableAnnotations(annotation))//annotation.Readonly
        {
            $(draggableDiv).draggable("disable");
            $(draggableDiv).children(".ui-widget-content").resizable("disable");
        }
    }
    closeMenus();
}

function UpdateAnnotationSize(annotation, resizableDiv)
{
    var scaleValue = PDFView.pdfViewer.currentScale;
    //
    var width,height;
    if(annotation.New){
        width= $(resizableDiv).width() / scaleValue;
        height = $(resizableDiv).height() / scaleValue;
    }else
    {
        width= $(resizableDiv).width();
        height = $(resizableDiv).height();
    }
    annotation.Width = width;
    annotation.Height = height;
    //
    if(annotation.Type == 7 || annotation.Type == 8 || annotation.Type == '7' || annotation.Type == '8' || annotation.Type == '13' || annotation.Type == '14')//---signature
    {
        UpdateChildSignaturesCoordinations(annotation);
    }
}

function UpdateChildSignaturesCoordinations(annotation)
{
    var childSignatures = new Array();
    for (var page in AnnotationsArray) {
        var annotationsPerPage = AnnotationsArray[page];
        var pageChildSignatures = annotationsPerPage.filter(function( signature ) {
                                                            return signature.ParentSignatureId == annotation.Id;
                                                            });
        Array.prototype.push.apply(childSignatures,pageChildSignatures)
    }
    $(childSignatures).each(function (index) {
                            var childSignature = childSignatures[index];
                            childSignature.X = annotation.X;
                            childSignature.Y = annotation.Y;
                            childSignature.Width = annotation.Width;
                            childSignature.Height = annotation.Height;
                            //
                            var signatureDiv = $("#img_stamp_" + childSignature.Id + "_" + childSignature.Page);
                            signatureDiv.parent().parent().remove();
                            DrawAnnotationObject(childSignature, $("#pageContainer" + (parseInt(childSignature.Page))).children(".textLayer"));
                            });
}

function AddAnnotationObject(e, pageNumber, textLayer, annotationsArray) {
    
    var scaleValue = PDFView.pdfViewer.currentScale;
    //----JAC
    var counterPage = createOrUpdateCounterPage(pageNumber,1);
    annotationCount = counterPage[1];
    //
    var annotationIndex = document.getElementById("hd_AnnotationIndex").value;
    var parentPosition = getPosition(e.currentTarget);
    var xPosition = (e.clientX - parentPosition.x);
    xPosition = xPosition / scaleValue;
    var yPosition = (e.clientY - parentPosition.y);
    yPosition = yPosition / scaleValue;
    var width = 70 / scaleValue;
    var height = 50 / scaleValue;
    var annotationObject = null;
    var parentWidth = $("#pageContainer" + (parseInt(pageNumber))).children(".textLayer").width();
    var parentHeight = $("#pageContainer" + (parseInt(pageNumber))).children(".textLayer").height();
    
    if (annotationIndex == 1)//stamp
    {
        if (document.getElementById("hd_SelectedAnnotationName").value != "") {
            
            width = 184 / scaleValue;
            height = 108 / scaleValue;
            
            annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 1, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById("hd_SelectedAnnotationName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true};
        }
    }
    else if (annotationIndex == 2)//highlight
    {
        width = 140 / scaleValue;
        height = 50 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 2, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById("hd_HighlightImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true};
    }
    else if (annotationIndex == 3)//note
    {
        width = 140 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 3, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'Text': "", 'ImageName': "", 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
        
        annotationObject.Text = document.getElementById("hd_PredefinedNote").value; //---JAC
        document.getElementById("hd_PredefinedNote").value = '';
    }
    else if (annotationIndex == 20)//stickynote
    {
        
        width = 100 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 20, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'Text': "", 'ImageName': "", 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
    }
    else if (annotationIndex == 4)//circle
    {
        width = 80 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 4, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById("hd_CircleImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 5)//rectangle
    {
        width = 70 / scaleValue;
        height = 40 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 5, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById("hd_RectangleImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
    }
    else if (annotationIndex == 6)//BlackOut
    {
        width = 70 / scaleValue;
        height = 40 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 5, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById("hd_RectangleImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
    }
    else if (annotationIndex == 7 && document.getElementById("hd_CanSign").value == "true")//automatic signature
    {
        width = 180 / scaleValue;
        height = 96 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true };
    }
    else if (annotationIndex == 13 && document.getElementById("hd_CanSign").value == "true")//initial
    {
        width = 180 / scaleValue;
        height = 96 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 13, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_InitialsImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true };
    }
    else if (annotationIndex == 8 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//manual signature
    {
        
        width = 180 / scaleValue;
        height = 96 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 9)//barcode
    {
        width = 100 / scaleValue;
        height = 100 / scaleValue;
        
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 9, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_BarcodeImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 10 && document.getElementById('hd_HandWritingImageName').value != "")//hand writing
    {
        width = 200 / scaleValue;
        height = 140 / scaleValue;
        
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 10, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_HandWritingImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 11 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//sign all manually
    {
        width = 180 / scaleValue;
        height = 96 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 12 && document.getElementById("hd_CanSign").value == "true")//sign all automatically
    {
        width = 180 / scaleValue;
        height = 96 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 14 && document.getElementById("hd_CanSign").value == "true")//initial all
    {
        width = 180 / scaleValue;
        height = 96 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 13, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_InitialsImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    
    annotationObject.ParentHeight = parentHeight/scaleValue;
    annotationObject.ParentWidth = parentWidth/scaleValue;
    
    if (!annotationsArray["'" + pageNumber + "'"]) {
        annotationsArray["'" + pageNumber + "'"] = new Array();
    }
    
    if (annotationObject != null) {
        annotationsArray["'" + pageNumber + "'"].push(annotationObject);
    }
    
    //reset annotation index
    document.getElementById("hd_AnnotationIndex").value = -1;
    
    return annotationObject;
}

function AddSignatureObject(xPosition, yPosition, width, height, pageNumber, textLayer, annotationsArray) {
    
    var scaleValue = PDFView.pdfViewer.currentScale;
    //---JAC
    var counterPage = createOrUpdateCounterPage(pageNumber,1);
    annotationCount = counterPage[1];
    //
    var annotationIndex = document.getElementById("hd_AnnotationIndex").value;
    xPosition = xPosition / scaleValue;
    yPosition = yPosition / scaleValue;
    width = width / scaleValue;
    height = height / scaleValue;
    var annotationObject = null;
    
    if (annotationIndex == 7 && document.getElementById("hd_CanSign").value == "true")//automatic signature
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    if (annotationIndex == 13 && document.getElementById("hd_CanSign").value == "true")//initial
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 13, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_InitialsImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 8 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//manual signature
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true };
    }
    else if (annotationIndex == 11 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//sign all manually
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 12 && document.getElementById("hd_CanSign").value == "true")//sign all automatically
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 14 && document.getElementById("hd_CanSign").value == "true")//initial all
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 14, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_InitialsImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
  
    if (!annotationsArray["'" + pageNumber + "'"]) {
        annotationsArray["'" + pageNumber + "'"] = new Array();
    }
    
    if (annotationObject != null) {
        annotationsArray["'" + pageNumber + "'"].push(annotationObject);
    }
    
    //reset annotation index
    document.getElementById("hd_AnnotationIndex").value = -1;
    
    return annotationObject;
}

function CreateStamp(annotation, isSignature, status) {
    
    if (true) {
        //create the draggable div
        var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId,annotation.New);
        
        var resizableDiv;
        
        //create the resizable div
        resizableDiv = CreateResizable(annotation);
        
        //Add the image to the div
        var stampImage = AddImage(stampImage, annotation.ImageName, annotation.Width, annotation.Height, status, isSignature, annotation.Id+"_"+annotation.Page, annotation.Type);
        if (annotation.Type == 11)//---NGH >> Default Barcode
            $(stampImage).addClass("img_defaultBarcode");
        
        resizableDiv.appendChild(stampImage);
        draggableDiv.appendChild(resizableDiv);
        
        if (isSignature)
            draggableDiv.tabIndex = 21;
        return draggableDiv;
    }
}

function getPosition(element) {
    var xPosition = 0;
    var yPosition = 0;
    
    while (element) {
        xPosition += (element.offsetLeft - element.scrollLeft + element.clientLeft);
        yPosition += (element.offsetTop - element.scrollTop + element.clientTop);
        element = element.offsetParent;
    }
    return { x: xPosition, y: yPosition };
}

function CreateDraggable(disabled, idCount, pageCount, left, top, imageWidth, imageHeight, userId) {
    
    var scaleValue = PDFView.pdfViewer.currentScale;
    
    var draggableDiv = document.createElement('DIV');
    draggableDiv.className = "ui-widget-content";
    draggableDiv.id = "draggable" + idCount;
    draggableDiv.userId = userId;
    draggableDiv.tabIndex = pageCount;
    $(draggableDiv).css("left", left * scaleValue);
    $(draggableDiv).css("top", top * scaleValue);
    $(draggableDiv).css("background-color", "transparent");
    $(draggableDiv).css("float", "left");
    $(draggableDiv).css("border", "0px solid");
    $(draggableDiv).css("white-space", "normal");
    $(draggableDiv).css("min-width", "70px");
    $(draggableDiv).css("min-height", "50px");
    $(draggableDiv).css("width", "auto");
    $(draggableDiv).css("height", "auto");
    //
    return draggableDiv;
}

function CreateDraggable(disabled, idCount, pageCount, left, top, imageWidth, imageHeight, userId,New) {
    var scaleValue = PDFView.pdfViewer.currentScale;
    
    var draggableDiv = document.createElement('DIV');
    draggableDiv.className = "ui-widget-content";
    draggableDiv.id = "draggable" + idCount;
    draggableDiv.userId = userId;
    draggableDiv.tabIndex = pageCount;
    if(New){
        $(draggableDiv).css("left", left * scaleValue);
        $(draggableDiv).css("top", top * scaleValue);
    }
    else{
        $(draggableDiv).css("left", left );
        $(draggableDiv).css("top", top );
    }
    $(draggableDiv).css("background-color", "transparent");
    $(draggableDiv).css("float", "left");
    $(draggableDiv).css("border", "0px solid");
    $(draggableDiv).css("white-space", "normal");
    $(draggableDiv).css("min-width", "70px");
    $(draggableDiv).css("min-height", "50px");
    $(draggableDiv).css("width", "auto");
    $(draggableDiv).css("height", "auto");
    
    return draggableDiv;
}

function CreateResizable(annotation, hideMenu) {
    var scaleValue = PDFView.pdfViewer.currentScale;
    
    var resizableDiv = document.createElement('DIV');
    resizableDiv.className = "ui-widget-content";
    resizableDiv.id = "resizable" + annotation.Id;
    $(resizableDiv).css("background-color", "transparent");
    $(resizableDiv).css("float", "left");
    $(resizableDiv).css("border", "0px dotted transparent");
    $(resizableDiv).css("white-space", "normal");
    $(resizableDiv).css("min-width", "70px");
    $(resizableDiv).css("min-height", "50px");
    $(resizableDiv).css("position", "relative");
    if(annotation.New){
        $(resizableDiv).css("width", ((annotation.Width * scaleValue) ) + "px");
        $(resizableDiv).css("height", ((annotation.Height * scaleValue) ) + "px");
    }else
    {
        $(resizableDiv).css("width", ((annotation.Width ) -1) + "px");
        $(resizableDiv).css("height", ((annotation.Height ) -1) + "px");
    }
    
    resizableDiv.addEventListener("click", function AddAnnotationBorders(event) {
                                  showResizableMenu(this, event);
                                  });
    resizableDiv.addEventListener("touchend", function AddAnnotationBorders(event) {
                                  showResizableMenu(this, event);
                                  });
    //
    var disableAnnotation = DisableAnnotations(annotation);
    if (!annotation.Readonly && !hideMenu && !disableAnnotation) {
        var resizableMenu = document.createElement('DIV');
        resizableMenu.className = "resizable_menu";
        $(resizableMenu).css("float", "left");
        $(resizableMenu).css("width", "100%");
        $(resizableMenu).css("background-color", "#f4f4f4");
        $(resizableMenu).css("position", "absolute");
        $(resizableMenu).css("opacity", "0.92");
        $(resizableMenu).css("z-index", "10");
        
        if (annotation.Type == 3)//---NGH >> note
        {
            $(resizableMenu).css("height", "100%");
            $(resizableDiv).find(".ui-icon").css("background-image", "");
        }
        
        if (annotation.Type != 11)//---NGH >> not Default barcode
        {
            
            var deleteButton = document.createElement("IMG");
            deleteButton.src = "../../Images/delete.png";
            $(deleteButton).css("float", "left");
            $(deleteButton).css("cursor", "pointer");
            $(deleteButton).css("padding", "0 0.3em");
            
            deleteButton.addEventListener("mousedown", function () {
                                          
                                          //remove the annotation object from AnnotationsArray
                                          createOrUpdateCounterPage(annotation.Page,-1);
                                          var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                                          var annotationIndex = pageAnnotations.indexOf(annotation);
                                          AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                                          
                                          $(this).parent().parent().parent().remove();
                                          
                                          //---JAC when deleting an annotation -> change the next annotations ids
                                          if(annotationIndex<pageAnnotations.length)
                                          {
                                            var i;
                                            for(i=annotationIndex; i<pageAnnotations.length;i++){
                                            var annotationDiv = $("#img_stamp_"+pageAnnotations[i].Id+"_"+pageAnnotations[i].Page);
                                                pageAnnotations[i].Id = pageAnnotations[i].Id - 1;
                                            if(annotationDiv){
                                                annotationDiv.attr("id", "img_stamp_"+pageAnnotations[i].Id+"_"+pageAnnotations[i].Page);
                                            }
                                          }
                                          }
                                          //---JAC
                                          
                                          });
            
            resizableMenu.appendChild(deleteButton);
        }
        
        if (annotation.Type == 3 || annotation.Type == 20) {
            $(resizableMenu).css("background-color", "transparent");
            $(resizableMenu).css("border", "0px");
            $(resizableDiv).css("border", "0px");
            
            var inputButton = document.createElement("IMG");
            inputButton.src = "../../Images/edit.png";
            inputButton.id = "noteEditButton_" + annotation.Id;
            $(inputButton).css("float", "left");
            $(inputButton).css("cursor", "pointer");
            $(inputButton).css("padding", "0 0.3em");
            
            inputButton.addEventListener("mousedown", function () {
                                         var noteArea = $(this).parent().parent().find("#annotationNote_"+annotation.Id);
                                         noteArea.focus();
                                         noteArea[0].selectionStart = noteArea[0].value.length;
                                         });
            inputButton.addEventListener("click", function () {
                                         var noteArea = $(this).parent().parent().find("#annotationNote_"+annotation.Id);
                                         noteArea.focus();
                                         noteArea[0].selectionStart = noteArea[0].value.length;
                                         });
            resizableMenu.appendChild(inputButton);
            //
            var addNameButton = document.createElement("IMG");
            addNameButton.src = "../../Images/addUser.png";
            $(addNameButton).css("float", "left");
            $(addNameButton).css("cursor", "pointer");
            $(addNameButton).css("padding", "0 0.3em");
            
            addNameButton.addEventListener("mousedown", function (event) {
                                           event.stopPropagation();
                                           event.preventDefault();
                                           document.getElementById("hd_AnnotationId").value=annotation;
                                           $("#annotationNote_" + annotation.Id).blur();                                           window.webkit.messageHandlers.iPadApp.postMessage({"message":"addName"});
                                           });
            addNameButton.addEventListener("click", function (event) {
                                           event.stopPropagation();
                                           });
            
            addNameButton.addEventListener("touchend", function (event) {
                                           event.stopPropagation();
                                           });
            
            resizableMenu.appendChild(addNameButton);
            //---//
        }
        resizableDiv.appendChild(resizableMenu);
    }
    resizableDiv.disabled = disableAnnotation;//annotation.Readonly;
    
    return resizableDiv;
}
function showResizableMenu(menu, event)
{
    event.stopPropagation();
    $(menu).find(".resizable_menu").css("visibility", "visible");
}

function AddImage(stampImage, imageName, imageWidth, imageHeight, status, isSignature, id, type) {
    var stampImage = document.createElement("IMG");
    stampImage.id = "img_stamp_" + id;
    stampImage.className = "img_stamp";
    stampImage.crossOrigin="anonymous";
    $(stampImage).css("position", "absolute");
    $(stampImage).css("top", "0");
    $(stampImage).css("left", "0");
    $(stampImage).css("bottom", "0");
    $(stampImage).css("right", "0");
    $(stampImage).css("z-index", "0");
    if (imageWidth != "")
        $(stampImage).css("width", "100%");
    if (imageHeight != "")
        $(stampImage).css("height", "100%");
    //---NGH >> send to iOS to get the image data
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"getImageData", "imagePath": imageName, "imageId": stampImage.id, "annotationType": type});
    //
    return stampImage;
}

function LoadImageWithData(annotationType, imageId, imageData, originalImageWidth, originalImageHeight)
{
    var stampImage = document.getElementById(imageId);
    var resizableDiv = $(stampImage).parent();
    
    if(stampImage != null)
    {
        stampImage.src = imageData;
        if(annotationType == 7 || annotationType == 8)
        {
            //---NGH >> setup the image width and height
            var imageWidth = parseInt($(stampImage).css("width"));
            var imageHeight = parseInt($(stampImage).css("height"));
            var widthRatio = originalImageWidth / imageWidth;
            var heightRatio = originalImageHeight / imageHeight;
            
            var originalRatio = originalImageWidth / originalImageHeight;
            var signatureRatio = imageWidth / imageHeight;
            if(originalRatio < signatureRatio)
            {
                $(stampImage).css("width", "auto");
                $(stampImage).css("height", "100%");
                $(stampImage).css("margin", "auto");
            }
            else
            {
                $(stampImage).css("width", "100%");
                $(stampImage).css("height", "auto");
                $(stampImage).css("margin", "auto");
            }
            //
            $(resizableDiv).resize(function resize(){
                                   fitSignaturesImage(stampImage, originalImageWidth, originalImageHeight, resizableDiv);
                                   });
        }
    }
}

function AddImageWithData(imageData, imageWidth, imageHeight) {
    
    var image = document.createElement("IMG");
    image.crossOrigin="anonymous";
    image.className = "img";
    $(image).css("float", "left");
    
    $(image).css("width", imageWidth + "px");
    $(image).css("height", imageHeight + "px");
    image.src = imageData;
    
    return image;
}

function fitSignaturesImage(signatureImage, originalImageWidth, originalImageHeight, resizableDiv)
{
    var imageWidth = originalImageWidth;
    var imageheight = originalImageHeight;
    
    var divWidth = $(resizableDiv).width();
    var divHeight = $(resizableDiv).height();
    
    var widthRatio = imageWidth / divWidth;
    var heightRatio = imageheight / divHeight;
    
    if(widthRatio > heightRatio)
    {
        $(signatureImage).css("width", "100%");
        $(signatureImage).css("height", "auto");
        $(signatureImage).css("margin", "auto");
    }
    else
    {
        $(signatureImage).css("width", "auto");
        $(signatureImage).css("height", "100%");
        $(signatureImage).css("margin", "auto");
    }
}

//---JAC
function DisplayAnnotationsTemplate(note)
{
    LoadHintBeforeAnnotation("note", note);
    document.getElementById("hd_PredefinedNote").value = note;
    document.getElementById("hd_AnnotationIndex").value = 3;//note
}
//---//

function DisplayAnnotationsDirectly(x, y, note) {
    closeMenus();
    //
    $('div[id^="resizable"]').css("border", "1px solid transparent");
    $(".resizable_menu").css("visibility", "hidden");
    
    document.getElementById("hd_HandSignatureX").value=10;
    document.getElementById("hd_HandSignatureY").value=10;
    
    var pageNumber = $("#pageNumber")[0].value;
    
    var firstPageContainer = $("#pageContainer" + pageNumber);
    var firstTextLayer = firstPageContainer[0].children[1];
    //
    var viewerBounds = $("#viewer")[0].getBoundingClientRect();
    var viewerLeft = viewerBounds.left;
    var viewerTop = viewerBounds.top;
    //
    var firstPageContainerLeft = $(firstPageContainer).css("margin-left");
    firstPageContainerLeft = firstPageContainerLeft.substring(0, firstPageContainerLeft.length - 2);
    var firstPageContainerTop = $(firstPageContainer).css("margin-top");
    firstPageContainerTop = parseInt(firstPageContainerTop.substring(0, firstPageContainerTop.length - 2));
    //
    var pagesCount = $(".page").length;
    var index = 0;
    viewerTop = viewerTop - 51;
    y = y - 51;
    //
    var offset = viewerTop;
    while(offset < 0)
    {
        var pageContainer = $("#pageContainer" + (index + 1));
        var pageHeight = $(pageContainer)[0].clientHeight;
        var pageTop = $(pageContainer).css("margin-top");
        pageTop = parseInt(pageTop.substring(0, pageTop.length - 2));
        
        offset = offset + pageHeight + pageTop;
        index ++;
        if(offset > 0 && y > offset)
        {
            index ++;
        }
    }
    if(index == 0)
    {
        index = 1;
    }
    //
    var pageContainer = $("#pageContainer" + index);
    var textLayer = pageContainer[0].children[1];
    //
    x = x - firstPageContainerLeft - viewerLeft;
    y = y - firstPageContainerTop - viewerTop - (((index - 1) * (firstTextLayer.clientHeight + firstPageContainerTop + 2)));
    //
    var e = new Event('build');
    e.clientX = x;
    e.clientY = y;
    var newAnnoation = AddAnnotationObject(e, $(textLayer).parent().attr("id").split("pageContainer")[1], textLayer, AnnotationsArray);//create annotation
    newAnnoation.Text = note;//---JAC
    if (newAnnoation != null) {
        DrawAnnotationObject(newAnnoation, $(textLayer));//draw new annotation
    }
}

function LoadStamp(imagePath) {
    closeMenus();
    LoadHintBeforeAnnotation("annotation");
    document.getElementById("hd_AnnotationIndex").value = 1;//stamp
    document.getElementById("hd_SelectedAnnotationName").value = imagePath;
}

function addNameToNote(name) {
    var currentAnnotation=document.getElementById("hd_AnnotationId").value;
    currentAnnotation.Text += " "+name+" ";
    //
    currentDraggableDiv=document.getElementById("draggable"+currentAnnotation.Id);
    var currentResizableDiv = $("#resizable"+currentAnnotation.Id)[0];
    var currentTextArea = currentDraggableDiv.getElementsByTagName('TEXTAREA')[0];
    currentTextArea.value = currentAnnotation.Text;
    //
    currentResizableDiv.style.height = "1px";
    currentResizableDiv.style.height = ((1.1 * (currentTextArea.scrollHeight)) + 20) + "px";
    //
    UpdateAnnotationSize(currentAnnotation, currentResizableDiv);
    //
    document.getElementById("hd_AnnotationId").value = '';
    $(".annotationNote").blur();//---JAC
}

//---//

function SaveDocumentAnnotations() {
    try {
        $(".annotationNote").blur();
        //
        document.getElementById("hd_HasSignatureOnSave").value = "false";
        
        GeneratePagesArray();
        var numberOfSignatures = GenerateAnnotationsArray("false");
        
        var hasSignatureOnSave = document.getElementById("hd_HasSignatureOnSave").value;
        var annotationsArray = document.getElementById("hd_AnnotationsArray").value;
        //
        window.webkit.messageHandlers.iPadApp.postMessage({"message":"saveAnnotations", "hd_HasSignatureOnSave": hasSignatureOnSave, "hd_AnnotationsArray": annotationsArray, "NumberOfSignatures": numberOfSignatures});
    }
    catch(ex)
    {
        alert("Error >> "+ex);
    }
}

//---JAC 2017.04.10
function AuditActionClicked(){
    try{
        window.webkit.messageHandlers.iPadApp.postMessage({"message":"auditActions"});
    }
    catch(ex)
    {
        alert("Error >> "+ex);
    }
}

//---JAC
function AnnotationsTemplateClicked() {
    try {
        window.webkit.messageHandlers.iPadApp.postMessage({"message":"AnnotationsTemplate"});
    }
    catch(ex)
    {
        alert("Error >> "+ex);
    }
}
//

function convertToDataURLviaCanvas(pageNumber, index, obj, callback, outputFormat) {
    var url = obj.ImageName;
    if(url == "")
    {
        callback(undefined, index, pageNumber);
        return;
    }
    
    var img = new Image();
    img.onload = function () {
        
        var canvas = document.createElement('CANVAS');
        var ctx = canvas.getContext('2d');
        var dataURL;
        canvas.height = this.height;
        canvas.width = this.width;
        ctx.drawImage(this, 0, 0);
        //---NGH >> replace all transparent pixels with white background in signatures
        if(obj.Type == 7 || obj.Type == 8 || obj.Type == '7' || obj.Type == '8')
        {
            var imageData = ctx.getImageData(0,0, this.width, this.height);
            var pixel = imageData.data;
            
            var r=0, g=1, b=2,a=3;
            for (var p = 0; p<pixel.length; p+=4)
            {
                if (pixel[p+a] == 0)//---NGH >> pixel is transparent
                {
                    pixel[p+r] = 255;
                    pixel[p+g] = 255;
                    pixel[p+b] = 255;
                    pixel[p+a] = 255;
                }
            }
            imageData.data = pixel;
            ctx.putImageData(imageData,0,0);
        }
        //---//
        dataURL = canvas.toDataURL(outputFormat);
        callback(dataURL, index, pageNumber);
        canvas = null;
    };
    img.crossOrigin = 'Anonymous';
    img.src = url;
    
}

function GenerateAnnotationsArray(isUnsigning) {
    
    var annotationNumber = 0;
    
    for (var page in AnnotationsArray)
    {
        if(page != "DIV"){
            
            var array = AnnotationsArray[page];
            
            for (var index = 0; index < array.length ; index ++)
            {
                
                annotationNumber ++;
                
            }}
    }
    
    var count = 0;
    var signatures = 0;
    
    
    for (var page in AnnotationsArray)
    {
        var array = AnnotationsArray[page];
        if(array.length>0){
            
            for (var index = 0; index < array.length ; index ++)
            {
                count++;
                var annot=array[index];
                
                if(annot.Text && annot.Text != "")
                {
                    annot.Text = encodeURIComponent(annot.Text);
                }
                //                if(annot.X<2){
                //
                //                    var parentWidth = $("#pageContainer" + (parseInt(annot.Page))).children(".textLayer").width();
                //                    var parentHeight = $("#pageContainer" + (parseInt(annot.Page))).children(".textLayer").height();
                //
                //
                //                    if(!parentWidth || !parentHeight)
                //                    {
                //
                //                        parentWidth=734;
                //                        parentHeight=950;
                //                    }
                //                    annot.ParentHeight=parentHeight;
                //                    annot.ParentWidth=parentWidth;
                //                    var scaleValue = PDFView.pdfViewer.currentScale;
                //                    xPosition = annot.X *annot.ParentWidth* scaleValue;
                //                    yPosition = annot.Y *annot.ParentHeight* scaleValue;
                //                    annot.X =xPosition;
                //                    annot.Y=yPosition;
                //                    width = annot.Width *annot.ParentWidth * scaleValue;
                //                    height = annot.Height *annot.ParentHeight * scaleValue;
                //                    annot.Width =width;
                //                    annot.Height=height;
                //                }
                
                
                
                if((array[index].Type == "7" || array[index].Type == "8") && !array[index].Readonly)//---NGH >> annotation is a signature
                {
                    try {
                        signatures ++;
                        document.getElementById("hd_HasSignatureOnSave").value = "true";
                    }
                    catch(ex)
                    {
                        alert("Error1 >> "+ex);
                    }
                    
                }
                
                //-------------------------------Annotations
                var annotationsString = JSON.stringify(AnnotationsArray);
                
                document.getElementById('hd_AnnotationsArray').value = annotationsString;
                
                ////-------------------------------Save
                
                document.getElementById('hd_IsUnsigning').value = isUnsigning;
                
                
            }
        }
        
        else{
            
            if(count==0)
            {
                var annotationsString = "";
                
                document.getElementById('hd_AnnotationsArray').value = annotationsString;
                
                ////-------------------------------Save
                
                document.getElementById('hd_IsUnsigning').value = isUnsigning;
                
            }
        }
    }
    return signatures;
}

function GeneratePagesArray() {
    //-------------------------------Pages
    var realPagesCount = PDFViewerApplication.pagesCount;//number of pages in pdf file
    var pagesDictionary = {};
    
    //-------------------------------------index zero
    //-------get pages added before all real pdf pages
    var pagesIndexes = jQuery.grep(AddedPagesDictionary.pagesIndexes, function (a) {
                                   return (a > 0 && a < 1);
                                   });
    var newPagesArray = new Array();
    $(pagesIndexes).each(function (i) {
                         var pageIndex = this;
                         var pageDiv = AddedPagesDictionary.pagesById[pageIndex];
                         var pageImagePath = $(pageDiv).find('img').attr('src');
                         
                         newPagesArray.push({ 'index': pageIndex, 'imagePath': pageImagePath });
                         });
    pagesDictionary[0] = { 'IsOriginal': false, 'IsDeleted': false, 'IsReplaced': false, 'ReplacementPath': "", 'NewPagesUnder': newPagesArray };
    //-------------------------------------other pages
    for (var index = 1 ; index <= realPagesCount ; index++) {
        var realPageData = PageContentDictionary[index];
        if (realPageData) {//the page has been loaded before save button mousedown
            //--------------------------if page is replaced
            var replacementPath = "";
            if (realPageData.IsReplaced) {
                replacementPath = realPageData.ReplacementImageName;
            }
            //-------get pages added after 'index' immediately
            var pagesIndexes = jQuery.grep(AddedPagesDictionary.pagesIndexes, function (a) {
                                           return (a > index && a < (index + 1));
                                           });
            var newPagesArray = new Array();
            $(pagesIndexes).each(function (i) {
                                 var pageIndex = this;
                                 var pageDiv = AddedPagesDictionary.pagesById[pageIndex];
                                 var pageImagePath = $(pageDiv).find('img').attr('src');
                                 
                                 newPagesArray.push({ 'index': pageIndex, 'imagePath': pageImagePath, 'IsRotated': pageDiv.IsRotated, });
                                 });
            pagesDictionary[index] = { 'IsOriginal': realPageData.IsOriginal, 'IsDeleted': realPageData.IsDeleted, 'IsReplaced': realPageData.IsReplaced, 'IsRotated': realPageData.IsRotated, 'ReplacementPath': replacementPath, 'RotationDegrees': realPageData.RotationDegrees, 'NewPagesUnder': newPagesArray };
        }
        else {//the page hasn't loaded yet >> treat it as original page (not replaced or deleted)
            pagesDictionary[index] = { 'IsOriginal': true, 'IsDeleted': false, 'IsReplaced': false, 'ReplacementPath': "", 'IsRotated': false, 'NewPagesUnder': new Array() };
        }
        //---------//
    }
    var PagesString = JSON.stringify(pagesDictionary);
    document.getElementById('hd_PagesArray').value = PagesString;
    document.getElementById('hd_PagesOrder').value = JSON.stringify(PagesOrder);
}

function HideShowAllAnnotations(checkbox) {
    if (checkbox.checked) {
        $('div[id^="draggable"]').css("display", "none");
    }
    else {
        $('div[id^="draggable"]').css("display", "block");
    }
}

function OpenHandWritingTool() {
    var URL = document.getElementById("hd_BaseURL").value + "/ME.MethodDraw/method-draw/index.aspx?Action=AddVIPSignature";
    var height = $(window).height() / 1.2;
    var width = $(window).width() / 1.2;
    var top = ($(window).height() / 1.5 - height / 2);
    var left = ($(window).width() / 1.5 - width / 2);
    var myTool = window.open(URL, "test", "height=" + height + ",width=" + width + ",top=" + top + ",left=" + left);
}

function SignManually() {
    closeMenus();
    //    LoadHintBeforeAnnotation("signature");
    var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
    
    var signatureFolderPath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
    document.getElementById("hd_AnnotationIndex").value = 8;
    
    var randomNumber = Math.floor((Math.random() * 1000) + 1);
    var imageName = "handSignature_" + randomNumber + ".png";
    document.getElementById("hd_HandSignatureFileName").value = signatureFolderPath + "/" + imageName;
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"handSignButtonClicked", "imageName": imageName});
}

//---JAC
function Restore() {
    closeMenus();
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"RestoreButtonClicked"});
}
//---//

//---JAC
function SingleSign() {
    closeMenus();
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"PrepareSignatureButtonClicked"});
    
}
//---//

//---JAC
function MultipleSign() {
    closeMenus();
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"PrepareSignatureButtonClicked", "generateMultiple":"yes"});
}
//---//

function UserDidSaveHandWriting(path) {
    closeMenus();
    LoadHintBeforeAnnotation("annotation");
    document.getElementById('hd_HandSignatureFileName').value = path;
    
    if (document.getElementById("hd_AnnotationIndex").value == 8 || document.getElementById("hd_AnnotationIndex").value == 11)//sign manually, sign all manually
    {
        var selectedThumbnailId = ($("#thumbnailView").find(".selected")[0]).id;
        var idPrefix = "thumbnailContainer";
        var pageNumber = selectedThumbnailId.substring(idPrefix.length, selectedThumbnailId.length);
        //===//
        var pageContainer = $("#pageContainer" + pageNumber);
        var textLayer = pageContainer[0].children[1];
        //===//
        var newSignature = AddSignatureObject(document.getElementById("hd_SignatureX").value, document.getElementById("hd_SignatureY").value, document.getElementById("hd_SignatureWidth").value, document.getElementById("hd_SignatureHeight").value, pageNumber, textLayer, AnnotationsArray);
        if (newSignature != null) {
            DrawAnnotationObject(newSignature, $(textLayer))//draw new signature
        }
    }
}

function SignAutomatically()
{
    closeMenus();
    LoadHintBeforeAnnotation("signature");
    document.getElementById("hd_AnnotationIndex").value = 7;//initial
}

function Initial()
{
    closeMenus();
    LoadHintBeforeAnnotation("signature");
    document.getElementById("hd_AnnotationIndex").value = 13;//initial
}

function SignAllManually()
{
    closeMenus();
    //    LoadHintBeforeAnnotation("signature");
    document.getElementById("hd_AnnotationIndex").value = 11;
    
    var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
    
    var signatureFolderPath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
    
    var randomNumber = Math.floor((Math.random() * 1000) + 1);
    var imageName = "handSignature_" + randomNumber + ".png";
    document.getElementById("hd_HandSignatureFileName").value = signatureFolderPath + "/" + imageName;
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"handSignButtonClicked", "imageName": imageName});
    
}

function SignAllAutomatically()
{
    closeMenus();
    LoadHintBeforeAnnotation("signature");
    document.getElementById("hd_AnnotationIndex").value = 12;
}

function InitialAll()
{
    closeMenus();
    LoadHintBeforeAnnotation("signature");
    document.getElementById("hd_AnnotationIndex").value = 14;//initial all
}

function SignAllPages(annotation)
{
    
    //--->> get the added pages numbers
    var newPagesIndexesArray = AddedPagesDictionary.pagesIndexes;
    var realPagesCount = PDFViewerApplication.pagesCount;
    //--->> add the new signature annotation to all pages
//    var annotationCount = $('div[id^="draggable"]').length;
    //
    for (var index = 1 ; index <= realPagesCount ; index++) {
        //annotationCount ++;
        //
        if (index == annotation.Page) {
            continue;
        }
        //---JAC
        var counterPage = createOrUpdateCounterPage(index,1);
        annotationCount = counterPage[1];
        //
        var newAnnotation = JSON.parse(JSON.stringify(annotation));
        newAnnotation.Id = annotationCount;
        newAnnotation.Page = index;
        newAnnotation.ParentSignatureId = annotation.Id;
        
        if (!AnnotationsArray["'" + index + "'"]) {
            AnnotationsArray["'" + index + "'"] = new Array();
        }
        var div = document.getElementById('pageContainer' + index);
        AnnotationsArray["'" + index + "'"].push(newAnnotation);
        DrawAnnotationObject(newAnnotation, $(div).children(".textLayer"));
    }
    for (var index = 0 ; index < newPagesIndexesArray.length ; index++) {
        if (newPagesIndexesArray[index] == annotation.Page) {
            continue;
        }
        var pageIndex = newPagesIndexesArray[index];
        
        var newAnnotation = JSON.parse(JSON.stringify(annotation));
        newAnnotation.Page = index;
        
        if (!AnnotationsArray["'" + pageIndex + "'"]) {
            AnnotationsArray["'" + pageIndex + "'"] = new Array();
        }
        var div = document.getElementById('pageContainer' + pageIndex);
        AnnotationsArray["'" + pageIndex + "'"].push(newAnnotation);
        DrawAnnotationObject(newAnnotation, $(div).children(".textLayer"));
        
    }
}

function UnsignAll()
{
    var signatures = $('div[id^="draggable"][tabIndex=21]');
    $(signatures).remove();
    //------------------------------//
    var realPagesCount = PDFViewerApplication.pagesCount;//number of pages in pdf file
    for (var index = 1 ; index <= realPagesCount; index++) {
        var annotations = AnnotationsArray["'" + index + "'"];//annotations array in page of index 'index'
        if (annotations) {//if the page has annotations >> remove all signature annotations in the page
            AnnotationsArray["'" + index + "'"] = jQuery.grep(annotations, function (annotation) {
                                                              return ((annotation.Type != 7 && annotation.Type != "7" && annotation.Type != 8 && annotation.Type != "8") || (annotation.Readonly));
                                                              });
        }
    }
}

function AddBarcode() {
    closeMenus();
    LoadHintBeforeAnnotation("annotation");
    document.getElementById("hd_AnnotationIndex").value = 9;//barcode
}

function AddHandWriting() {
    closeMenus();
    //    LoadHintBeforeAnnotation("annotation");
    document.getElementById("hd_AnnotationIndex").value = 10;
    
    var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
    
    var signaturePath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
    
    var randomNumber = Math.floor((Math.random() * 1000) + 1);
    var imageName = "handNote_" + randomNumber + ".png";
    
    document.getElementById("hd_HandWritingImageName").value = signaturePath + "/" + imageName;
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"handWriteButtonClicked", "imageName": imageName});
    
}

function CheckCanEditPdfDocument(canEditPdfDocument) {
    if (canEditPdfDocument == "True") {
        $(".actionButton").css("display", "block");
    }
    else {
        $(".actionButton").css("display", "none");
    }
}

function CheckCanUnsignPdfDocument(canUnsignPdfDocument) {
    
    if (canUnsignPdfDocument == "True") {
        $("#unsignDocument").css("display", "block");
    }
    else {
        $(".unsignDocument").css("display", "none");
    }
}
//----------------NOTE

function CreateNote(annotation) {
    var returnDiv;
    
    if (true) {
        //create the draggable div
        var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId,annotation.New);
        
        //create the resizable div
        var resizableDiv = CreateResizable(annotation);
        
        if (annotation.Type == 20){
            //Add the image to the div
            var stampImage = document.createElement("IMG");
            stampImage.className = "img_stamp";
            stampImage.crossOrigin="anonymous"
            $(stampImage).css("float", "left");
            $(stampImage).css("width", "100%");
            $(stampImage).css("height", "100%");
            stampImage.src = "../../Images/StickyNote.png";
            $(stampImage).css("min-width", "70px");
            $(stampImage).css("min-height", "50px");
            
            resizableDiv.appendChild(stampImage);
        }
        
        //note >> add text content
        $(resizableDiv).css("min-width", "70px");
        $(resizableDiv).css("min-height", "50px");
        //---//
        $(resizableDiv).find(".resizable_menu").css("background-color", "rgba(0, 128, 128, 0.15)");
        //---//
        var input = AddNote(annotation);
        
        //resize the text area when changing its content
        input.addEventListener('keyup', function (event) {
                               
                               resizableDiv.style.height = "1px";
                               resizableDiv.style.height = ((1.1 * (input.scrollHeight)) + 20) + "px";
                               //
                               UpdateAnnotationSize(annotation, resizableDiv);
                               });
        
        if($(resizableDiv).children('.resizable_menu').length > 0)
        {
            $(input).insertBefore($(resizableDiv).children('.resizable_menu'));
        }
        else
        {
            resizableDiv.appendChild(input);
        }
        //---//added by
        if(annotation.OwnerDisplayName && annotation.OwnerDisplayName != "")
        {
            var addedByLabel = document.createElement("DIV");
            addedByLabel.innerHTML = annotation.OwnerDisplayName;
            $(addedByLabel).css("float", "left");
            $(addedByLabel).css("width", "100%");
            $(addedByLabel).css("text-align", "center");
            $(addedByLabel).css("font-size", "14px");
            $(addedByLabel).css("color", "white");
            $(addedByLabel).css("background-color", "gray");
            $(addedByLabel).css("opacity", "0.8");
            $(addedByLabel).css("position", "absolute");
            $(addedByLabel).css("top", "100%");
            
            resizableDiv.appendChild(addedByLabel);
        }
        //---//
        
        draggableDiv.appendChild(resizableDiv);
        
        returnDiv = draggableDiv;
    }
    
    return returnDiv;
}

//---JAC
function DisableAnnotations(annotation){
    var isDisable;
    var property = annotation.Readonly;
    var readOnlyCorresp = (document.getElementById("hd_Readonly").value === 'true');
    if(property || readOnlyCorresp)
    {
        isDisable=true;
    }
    else
    {
        isDisable=false;
    }
    return isDisable;
}
//

function LoadNote() {
    closeMenus();
    LoadHintBeforeAnnotation("note");
    document.getElementById("hd_AnnotationIndex").value = 3;//note
}

function AddNote(annotation) {
    if(!annotation.FontSize)
    {
        annotation.FontSize = "15";
    }
    //
    var input = document.createElement("TEXTAREA");
    
    var attribute=document.createAttribute("dir");
    attribute.value="auto";
    input.disabled = DisableAnnotations(annotation);//annotation.Readonly;
    input.setAttributeNode(attribute);
    
    input.className = "annotationNote";
    input.id = "annotationNote_" + annotation.Id;
    input.type = "text";
    input.autocomplete = "off";
    input.autocorrect = "off";
    input.autocapitalize = "off";
    input.spellcheck = "false";
    input.readonly = "false";
    //input.autofocus = 'autofocus';
    $(input).attr("data-l10n-id", 'input-note');
    $(input).css("width", "100%");
    $(input).css("height", "calc(100% - 24px)");
    $(input).css("margin-top", "24px");
    $(input).css("position", "absolute");
    $(input).css("background-color", "transparent");
    $(input).css("border-color", "#cbcbcb");
    $(input).css("text-align", "left");
    $(input).css("border-width", "0px");
    $(input).css("font-size", annotation.FontSize + "px");
    
    if (annotation.Text && annotation.Text != "") {
        input.value = annotation.Text;
    }
    $(input).css("overflow", "hidden");
    $(input).css("resize", "none");
    
    $(input).on('blur', function (e) {
                var text = input.value;
                //---JAC
                if (text.replace(/\s/g, "")  == "" && !document.getElementById("hd_AnnotationId").value)//---NGH >> user did remove focus and text note is empty and the hidden field is empty>> remove note
                {
                //remove the annotation object from AnnotationsArray
                var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                var annotationIndex = pageAnnotations.indexOf(annotation);
                AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                
                $(this).parent().parent().remove();
                }
                else {
                annotation.Text = text;
                }
                });
    return input;
}

//---------------CIRCLE

function LoadCircle() {
    closeMenus();
    LoadHintBeforeAnnotation("annotation");
    document.getElementById("hd_AnnotationIndex").value = 4;//circle
}

//----------------RECTANGLE, HIGHLIGHT

function CreateRectangle(annotation, isHighlight) {
    
    //create the draggable div
    var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId,annotation.New);
    
    //create the resizable div
    var resizableDiv = CreateResizable(annotation);
    
    if (isHighlight) {
        //highlight >> yellow background & transparent
        $(resizableDiv).css("background-color", "yellow");
        $(resizableDiv).css("opacity", 0.8);
        $(resizableDiv).css("min-width", "70px");
        $(resizableDiv).css("min-height", "30px");
    }
    else {
        //rectangle >> red background & opaque
        $(resizableDiv).css("background-color", "#b11a14");
        $(resizableDiv).css("opacity", 1.0);
        $(resizableDiv).css("min-width", "70px");
        $(resizableDiv).css("min-height", "50px");
    }
    
    draggableDiv.appendChild(resizableDiv);
    
    return draggableDiv;
}

function LoadRectangle() {
    closeMenus();
    LoadHintBeforeAnnotation("annotation");
    document.getElementById("hd_AnnotationIndex").value = 5;//rectangle
}

function LoadHighlight() {
    closeMenus();
    LoadHintBeforeAnnotation("highlight");
    document.getElementById("hd_AnnotationIndex").value = 2;//highlight
}

function LockSavedSignaturesButtonIfNeeded () {

    if(document.getElementById("hd_ShowSavedSignaturesButton").value == "false")
    {
        $("#viewStamp").prop("disabled",true);
    }
    if(document.getElementById("hd_ShowInitialsButton").value == "false")
    {
        $("#viewInitials").prop("disabled",true);
    }
}
//----------------UNSIGN DOCUMENT

function UnsignDocument() {
    UnsignAll();
    UserDidConfirmUnsign();
}

function UserDidConfirmUnsign() {
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"unsign"});
}

function LoadHintBeforeAnnotation(title, note) {
    window.webkit.messageHandlers.iPadApp.postMessage({"message":"loadHintBeforeAnnotation", "title": title, "note": note});
}

function stopAddingAnnotation()
{
    document.getElementById("hd_AnnotationIndex").value=-1;
}
