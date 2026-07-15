function DrawAnnotations(annotationsArray, textLayer) {//draws all annotations from annotation objects array
    
    $(annotationsArray).each(function (annotationCount) {
                             var annotation = this;
                             DrawAnnotationObject(annotation, textLayer);
                             });
}

function DrawAnnotationObject(annotation, textLayer) {
    
    if (annotation && !annotation.Hidden) {
        $('div[id^="resizable"]').css("border", "1px solid transparent");
        $(".resizable_menu").css("visibility", "hidden");
        
        var scaleValue = PDFView.currentScaleValue;
        var id = annotation.Id;
        var annotationCount = id;
        
        var parentWidth = textLayer.width();
        var parentHeight = textLayer.height();
        
        var xPosition;
        var yPosition;
        var width;
        var height;
        
        
        if(annotation.New){
            xPosition = annotation.X * scaleValue;
            yPosition = annotation.Y * scaleValue;

            width = annotation.Width * scaleValue;
            height = annotation.Height * scaleValue;
        }else
        {
            
            annotation.ParentHeight=parentHeight;
            annotation.ParentWidth=parentWidth;

            
            xPosition = annotation.X *parentWidth* scaleValue;
            yPosition = annotation.Y *parentHeight* scaleValue;
            annotation.X =xPosition;
            annotation.Y=yPosition;
            
            width = annotation.Width *parentWidth* scaleValue;
            height = annotation.Height *parentHeight* scaleValue;
            annotation.Width =width;
            annotation.Height=height;
        }
        
//        alert("X="+xPosition+" , Y="+yPosition +" , Width="+width +" , Height="+height +" , ParentWidth="+parentWidth +" , ParentHeight="+parentHeight);

        var imageName = annotation.ImageName;
        
        var draggableDiv;
        
        switch (annotation.Type) {
                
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
        if (!annotation.Readonly) {
            
            $(draggableDiv).draggable({
                                      containment: $(textLayer).parent(),
                                      cursor: "move",
                                      stop: function (event, ui) {
                                      
                                      var scaleValue = PDFView.currentScaleValue;
                                      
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
                                      }
                                      });
            
            $(draggableDiv).children(".ui-widget-content").resizable({
                                                                     stop: function (event, ui) {
                                                                     
                                                                     var scaleValue = PDFView.currentScaleValue;
                                                                     
                                                                     var width = $(this).width() / scaleValue;
                                                                     var height = $(this).height() / scaleValue;
                                                                     
                                                                     annotation.Width = width;
                                                                     annotation.Height = height;
                                                                     }
                                                                     });
        }
    }
    
}

function AddAnnotationObject(e, pageNumber, textLayer, annotationsArray) {
    
    var scaleValue = PDFView.currentScaleValue;
    var annotationCount = $('div[id^="draggable"]').length;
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
        width = 70 / scaleValue;
        height = 40 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 2, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById("hd_HighlightImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true};
    }
    else if (annotationIndex == 3)//note
    {
        width = 100 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 3, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'Text': "", 'ImageName': "", 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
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
    else if (annotationIndex == 7 && document.getElementById("hd_CanSign").value == "true")//automatic signature
    {
        width = 150 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true };
    }
    else if (annotationIndex == 8 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//manual signature
    {
        
        width = 150 / scaleValue;
        height = 80 / scaleValue;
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
        width = 150 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 12 && document.getElementById("hd_CanSign").value == "true")//sign all automatically
    {
        width = 150 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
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
    
    var scaleValue = PDFView.currentScaleValue;
    var annotationCount = $('div[id^="draggable"]').length;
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
    
    if (!annotation.Readonly) {
        //create the draggable div
        var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId,annotation.New);
        
        var resizableDiv;
        
        //create the resizable div
        resizableDiv = CreateResizable(annotation);
        
        
        //Add the image to the div
        var stampImage = AddImage(stampImage, annotation.ImageName, annotation.Width, annotation.Height, status, isSignature);
        if (annotation.Type == 11)//---NGH >> Default Barcode
            $(stampImage).addClass("img_defaultBarcode");
        
        resizableDiv.appendChild(stampImage);
        draggableDiv.appendChild(resizableDiv);
        
        if (isSignature)
            draggableDiv.tabIndex = 21;
        return draggableDiv;
    }
    else {
        var readonlyDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height);
        readonlyDiv.tabIndex = 21;
        var stampImage = AddImage(stampImage, annotation.ImageName, annotation.Width, annotation.Height, status, isSignature);
        
        readonlyDiv.appendChild(stampImage)
        
        return readonlyDiv;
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
    
    var scaleValue = PDFView.currentScaleValue;
    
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
    
    draggableDiv.disabled = disabled;
    
    return draggableDiv;
}
function CreateDraggable(disabled, idCount, pageCount, left, top, imageWidth, imageHeight, userId,New) {
    var scaleValue = PDFView.currentScaleValue;
    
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
    
    draggableDiv.disabled = disabled;

    return draggableDiv;
}

function CreateResizable(annotation, hideMenu) {
    var scaleValue = PDFView.currentScaleValue;
    
    var resizableDiv = document.createElement('DIV');
    resizableDiv.className = "ui-widget-content";
    resizableDiv.id = "resizable" + annotation.Id;
    $(resizableDiv).css("background-color", "transparent");
    $(resizableDiv).css("float", "left");
    $(resizableDiv).css("border", "0px dotted transparent");
    $(resizableDiv).css("white-space", "normal");
    $(resizableDiv).css("min-width", "70px");
    $(resizableDiv).css("min-height", "50px");
    $(resizableDiv).css("width", ((annotation.Width * scaleValue) - 5) + "px");
    $(resizableDiv).css("height", ((annotation.Height * scaleValue) - 5) + "px");
    
     resizableDiv.addEventListener("click", function AddAnnotationBorders(event) {
                                  showResizableMenu(this, event);
                                  });
     resizableDiv.addEventListener("touchend", function AddAnnotationBorders(event) {
                                  showResizableMenu(this, event);
                                });
    if (!annotation.Readonly && !hideMenu) {
        var resizableMenu = document.createElement('DIV');
        resizableMenu.className = "resizable_menu";
        $(resizableMenu).css("float", "left");
        $(resizableMenu).css("width", "100%");
        $(resizableMenu).css("background-color", "#f4f4f4");
        $(resizableMenu).css("position", "absolute");
        $(resizableMenu).css("opacity", "0.92");
        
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
                                          var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                                          var annotationIndex = pageAnnotations.indexOf(annotation);
                                          AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                                          
                                          $(this).parent().parent().parent().remove();
                                          });
            
            resizableMenu.appendChild(deleteButton);
        }
        
        if (annotation.Type == 3) {
            $(resizableMenu).css("background-color", "transparent");
            $(resizableMenu).css("border", "0px");
            $(resizableDiv).css("border", "0px");
            
            var inputButton = document.createElement("IMG");
            inputButton.src = "../../Images/edit.png";
            $(inputButton).css("float", "left");
            $(inputButton).css("cursor", "pointer");
            $(inputButton).css("padding", "0 0.3em");
            
            inputButton.addEventListener("mousedown", function () {
                                         var noteArea = $(this).parent().parent().find("#annotationNote_"+annotation.Id);
                                         noteArea.focus();
                                         noteArea[0].selectionStart = noteArea[0].value.length;
                                         });
            
            resizableMenu.appendChild(inputButton);
        }
        resizableDiv.appendChild(resizableMenu);
    }
    resizableDiv.disabled = annotation.Readonly;
    
    return resizableDiv;
}
function showResizableMenu(menu, event)
{
    event.stopPropagation();
    $(menu).find(".resizable_menu").css("visibility", "visible");
}

//---NGH >> div that can only be seen, cannot be moved, rotated or resized.
function CreateReadonly(idCount, pageCount, left, top, width, height, userId) {
    
    var scaleValue = PDFView.currentScaleValue;
    
    var readonlyDiv = document.createElement('DIV');
    readonlyDiv.tabIndex = pageCount;
    readonlyDiv.id = "readonly" + idCount;
    readonlyDiv.userId = userId;
    
    $(readonlyDiv).css("position", "absolute");
    
    $(readonlyDiv).css("width", (width * scaleValue) + "px");
    $(readonlyDiv).css("height", (height * scaleValue) + "px");
    $(readonlyDiv).css("left", (left * scaleValue) + "px");
    $(readonlyDiv).css("top", (top * scaleValue) + "px");
    $(readonlyDiv).css("background-color", "transparent");
    $(readonlyDiv).css("border", "0px solid");
    $(readonlyDiv).css("white-space", "normal");
    
    return readonlyDiv;
}

function AddImage(stampImage, imageName, imageWidth, imageHeight, status, isSignature) {
    var stampImage = document.createElement("IMG");
    stampImage.className = "img_stamp";
    $(stampImage).css("float", "left");
    if (imageWidth != "")
        $(stampImage).css("width", "100%");
    if (imageHeight != "")
        $(stampImage).css("height", "100%");
    stampImage.src = imageName;
	$(stampImage).css("min-width", "70px");
    $(stampImage).css("min-height", "50px");
    
    return stampImage;
}

function AddImageWithData(imageData, imageWidth, imageHeight) {
    
    var image = document.createElement("IMG");
    image.className = "img";
    $(image).css("float", "left");
    
    $(image).css("width", imageWidth + "px");
    $(image).css("height", imageHeight + "px");
    image.src = imageData;
    
    return image;
}

function LoadStamp(imagePath) {
    document.getElementById("hd_AnnotationIndex").value = 1;//stamp
    document.getElementById("hd_SelectedAnnotationName").value = imagePath;
}

function UpdateAnnotationsPages(fileAddedAfterIndex, numberOfAddedPages) {
    
    var updatedAnnotationsarray = new Object();
    
    for (var page in AnnotationsArray) {
        var annotationsPerPage = AnnotationsArray[page];
        var newPageIndex = page;
        
        if (newPageIndex.indexOf("'") > -1) {
            newPageIndex = newPageIndex.replace(/'/g, "");
                                                }
                                                
                                                if (parseFloat(newPageIndex) % 1 === 0) {//annotation on real page
                                                
                                                if (parseInt(newPageIndex) > fileAddedAfterIndex) {
                                                
                                                for (var index = 0 ; index < annotationsPerPage.length ; index++) {
                                                var annotation = annotationsPerPage[index];
                                                
                                                if (parseInt(annotation.Page) > fileAddedAfterIndex) {
                                                annotation.Page = parseInt(annotation.Page) + numberOfAddedPages;
                                                }
                                                }
                                                
                                                newPageIndex = parseInt(newPageIndex) + numberOfAddedPages;
                                                }
                                                updatedAnnotationsarray["'" + newPageIndex + "'"] = AnnotationsArray[page];
                                                }
                                                }
                                                AnnotationsArray = updatedAnnotationsarray;
                                                }
                                                
                                                function SaveDocumentAnnotations() {
                                                try {
                                                document.getElementById("hd_HasSignatureOnSave").value = "false";
                                                
                                                GeneratePagesArray();
                                                GenerateAnnotationsArray("false");
                                                }
                                                catch(ex)
                                                {
                                                alert("Error >> "+ex);
                                                }
                                                }
                                                
                                                function convertToDataURLviaCanvas(pageNumber, index, obj, callback, outputFormat) {
                                                var url = obj.ImageName;
                                                if(url == "")
                                                {
                                                callback(undefined, index, pageNumber);
                                                return;
                                                }
                                                
                                                var img = new Image();
                                                img.crossOrigin = 'Anonymous';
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
                                                img.src = url;
                                                
                                                }
                                                
                                                function GenerateAnnotationsArray(isUnsigning) {
                                                
                                                var annotationNumber = 0;
                                                
                                                for (var page in AnnotationsArray)
                                                {
                                                var array = AnnotationsArray[page];
                                                for (var index = 0; index < array.length ; index ++)
                                                {
                                                annotationNumber ++;
                                                }
                                                }
                                                var count = 0;
                                                
                                                for (var page in AnnotationsArray)
                                                {
                                                var array = AnnotationsArray[page];
                                                
                                                for (var index = 0; index < array.length ; index ++)
                                                {
                                                
                                                if((array[index].Type == "7" || array[index].Type == "8") && !array[index].Readonly)//---NGH >> annotation is a signature
                                                {
                                                    try {
                                                        var scaleValue = PDFView.currentScaleValue;
                                                        document.getElementById("hd_HasSignatureOnSave").value = "true";
//                                                        document.getElementById("hd_SignatureWidthOnSave").value = array[index].Width*scaleValue;
//                                                        document.getElementById("hd_SignatureHeightOnSave").value = array[index].Height*scaleValue;
                                                    }
                                                    catch(ex)
                                                    {
                                                        alert("Error1 >> "+ex);
                                                    }
                                                
                                                }
                                                convertToDataURLviaCanvas(page, index, array[index], function (base64Img, annotationIndex, pageNumber) {
                                                                          
                                                                          count++;
                                                                          AnnotationsArray[pageNumber][annotationIndex].ImageByte = base64Img;
                                                                          
                                                                          if(count == annotationNumber)
                                                                          {
                                                                          //-------------------------------Annotations
                                                                          var annotationsString = JSON.stringify(AnnotationsArray);

                                                                          document.getElementById('hd_AnnotationsArray').value = annotationsString;
                                                                          
                                                                          ////-------------------------------Save
                                                                          document.getElementById('hd_IsUnsigning').value = isUnsigning;
                                                                          var frm = document.getElementById('form1');
                                                                          if (frm) {
                                                                          frm.submit();
                                                                          }
                                                                          }
                                                                          }, 'image/png');
                                                
                                                }
                                                }
                                                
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
                                                
                                                var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
                                                
                                                var signatureFolderPath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
                                                document.getElementById("hd_AnnotationIndex").value = 8;
                                                
                                                var randomNumber = Math.floor((Math.random() * 1000) + 1);
                                                var imageName = "handSignature_" + randomNumber + ".png";
                                                document.getElementById("hd_HandSignatureFileName").value = signatureFolderPath + "/" + imageName;
                                                
                                                window.location.href = "iPadApp://handSignButtonClicked?imageName=" + imageName;
                                                }
                                                
                                                function UserDidSaveHandWriting(path) {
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
                                                
                                                function SignAutomatically() {
                                                closeMenus();
                                                document.getElementById("hd_AnnotationIndex").value = 7;//automatic signature
                                                }
                                                
                                                function SignAllManually() {
                                                closeMenus();
                                                document.getElementById("hd_AnnotationIndex").value = 11;
                                                
                                                var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
                                                
                                                var signatureFolderPath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
                                                
                                                var randomNumber = Math.floor((Math.random() * 1000) + 1);
                                                var imageName = "handSignature_" + randomNumber + ".png";
                                                document.getElementById("hd_HandSignatureFileName").value = signatureFolderPath + "/" + imageName;
                                                
                                                window.location.href = "iPadApp://handSignButtonClicked?imageName=" + imageName;
                                                }
                                                
                                                function SignAllAutomatically() {
                                                closeMenus();
                                                document.getElementById("hd_AnnotationIndex").value = 12;
                                                }
                                                
                                                function SignAllPages(annotation) {
                                                //--->> get the added pages numbers
                                                var newPagesIndexesArray = AddedPagesDictionary.pagesIndexes;
                                                var realPagesCount = PDFViewerApplication.pagesCount;
                                                //--->> add the new signature annotation to all pages
                                                for (var index = 1 ; index <= realPagesCount ; index++) {
                                                if (index == annotation.Page) {
                                                continue;
                                                }
                                                var newAnnotation = JSON.parse(JSON.stringify(annotation));
                                                newAnnotation.Page = index;
                                                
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
                                                
                                                function UnsignAll() {
                                                closeMenus();
                                                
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
                                                document.getElementById("hd_AnnotationIndex").value = 9;//barcode
                                                }
                                                
                                                function AddHandWriting() {
                                                document.getElementById("hd_AnnotationIndex").value = 10;
                                                
                                                var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
                                                
                                                var signaturePath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
                                                
                                                var randomNumber = Math.floor((Math.random() * 1000) + 1);
                                                var imageName = "handNote_" + randomNumber + ".png";
                                                
                                                document.getElementById("hd_HandWritingImageName").value = signaturePath + "/" + imageName;
                                                
                                                window.location.href = "iPadApp://handWriteButtonClicked?imageName=" + imageName;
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
                                                
                                                if (!annotation.Readonly) {
                                                //create the draggable div
                                                var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId,annotation.New);
                                                
                                                //create the resizable div
                                                var resizableDiv = CreateResizable(annotation);
                                                
                                                //note >> add text content
                                                $(resizableDiv).css("min-width", "100px");
                                                $(resizableDiv).css("min-height", "80px");
                                                //---//
                                                $(resizableDiv).find(".resizable_menu").css("background-color", "rgba(0, 128, 128, 0.15)");
                                                //---//
                                                var input = AddNote(annotation);
                                                
                                                //resize the text area when changing its content
                                                input.addEventListener('keyup', function (event) {
                                                                       
                                                                       resizableDiv.style.height = "1px";
                                                                       resizableDiv.style.height = ((1.1 * (input.scrollHeight)) + 20) + "px";
                                                                       });
                                                
                                                $(input).insertBefore($(resizableDiv).children('.resizable_menu'));
                                                draggableDiv.appendChild(resizableDiv);
                                                
                                                returnDiv = draggableDiv;
                                                }
                                                else//readonly
                                                {
                                                returnDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId);
                                                
                                                var input = AddNote(annotation.Text, annotation.Width, annotation.Height);
                                                input.readonly = "true";
                                                input.disabled = "true";
                                                $(input).css("min-width", "100px");
                                                $(input).css("min-height", "80px");
                                                
                                                returnDiv.appendChild(input);
                                                }
                                                
                                                return returnDiv;
                                                }
                                                
                                                function LoadNote() {
                                                document.getElementById("hd_AnnotationIndex").value = 3;//note
                                                }
                                                
                                                function AddNote(annotation) {
                                                var input = document.createElement("TEXTAREA");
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
                                                $(input).css("font-size", "15px");
                                                $(input).css("border-width", "0px");
                                                if (annotation.Text && annotation.Text != "") {
                                                input.value = annotation.Text;
                                                }
                                                $(input).css("overflow", "hidden");
                                                $(input).css("resize", "none");
                                                
                                                $(input).on('blur', function (e) {
                                                            var text = input.value;
                                                            if (text == "")//---NGH >> user did remove focus and text note is empty >> remove note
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
                                                document.getElementById("hd_AnnotationIndex").value = 4;//circle
                                                }
                                                
                                                //----------------RECTANGLE, HIGHLIGHT
                                                
                                                function CreateRectangle(annotation, isHighlight) {
                                                
                                                var returnDiv;
                                                
                                                if (!annotation.Readonly) {
                                                var disabled = false;
                                                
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
                                                returnDiv = draggableDiv;
                                                }
                                                else//readonly
                                                {
                                                returnDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId);
                                                
                                                if (isHighlight) {
                                                //highlight >> yellow background & transparent
                                                $(returnDiv).css("background-color", "yellow");
                                                $(returnDiv).css("opacity", 0.8);
                                                $(returnDiv).css("min-width", "70px");
                                                $(returnDiv).css("min-height", "30px");
                                                }
                                                else {
                                                //rectangle >> red background & opaque
                                                $(returnDiv).css("background-color", "#b11a14");
                                                $(returnDiv).css("opacity", 1.0);
                                                $(returnDiv).css("min-width", "70px");
                                                $(returnDiv).css("min-height", "50px");
                                                }
                                                }
                                                
                                                return returnDiv;
                                                }
                                                
                                                function LoadRectangle() {
                                                document.getElementById("hd_AnnotationIndex").value = 5;//rectangle
                                                }
                                                
                                                function LoadHighlight() {
                                                document.getElementById("hd_AnnotationIndex").value = 2;//highlight
                                                }
                                                
                                                //----------------UNSIGN DOCUMENT
                                                
                                                function UnsignDocument() {
                                                //window.parent.ShowConfirmation("", "هل أنت متأكد أنك تريد إلغاء التوقيع؟", "document.getElementById('" + window.frameElement.id + "').contentWindow.UserDidConfirmUnsign()", '');
                                                UserDidConfirmUnsign();
                                                //alert("Unsign feature not yet implemented");
                                                }
                                                
                                                function UserDidConfirmUnsign() {
                                                
                                                var filteredAnnotations = {};
                                                
                                                //---NGH >> remove all user's signatures
                                                for (var page in AnnotationsArray) {
                                                var array = AnnotationsArray[page];
                                                for (var index = 0; index < array.length ; index++) {
                                                if ((array[index].Type !== 7 && array[index].Type !== "7" && array[index].Type !== 8 && array[index].Type !== "8") || array[index].UserId !== document.getElementById("hd_ContactId").value) {//---NGH >> if not signature or not users's signature >> add it to filteredAnnotations
                                                if (!filteredAnnotations[page]) {
                                                filteredAnnotations[page] = new Array();
                                                }
                                                filteredAnnotations[page].push(array[index]);
                                                }
                                                }
                                                }
                                                
                                                var annotationsString = JSON.stringify(filteredAnnotations);
                                                document.getElementById('hd_AnnotationsArray').value = annotationsString;
                                                
                                                //---NGH >> save
                                                GeneratePagesArray();
                                                
                                                //-------------------------------Save
                                                //document.getElementById('hd_ReloadType').value = "2";
                                                document.getElementById('hd_IsUnsigning').value = "true";
                                                //document.getElementById('btn_SaveAnnotations').mousedown();
                                                var frm = document.getElementById('form1');
                                                if (frm) {
                                                frm.submit();
                                                }
                                                }
