var _iLeft, _iTop, _iRight, _iBottom; //These variables are used to remember the selected area
var console = window['console']?window['console']:{'log':function(){}};
Dynamsoft.WebTwainEnv.RegisterEvent('OnWebTwainReady', Dynamsoft_OnReady);
 
var DWObjectLargeViewer;
var DWObject;

var seed;
var mode_selection = 0; 
var tabRecord = {}; // this table will contain all the DWT_Thumbnails that have already been selected (indicating if a thumbnail is currently selected or not)
var NbImageClicked = 0;
var useDriverInterface = 0;

var imageFitWindow = 1;
var imageFullSize = 0;

function onPageLoad() {       
    initPara(); // initialization of settings for recording
    
    _iLeft = 0;
    _iTop = 0;
    _iRight = 0;
    _iBottom = 0;
}

 function Dynamsoft_OnReady() {

      DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer'); // Get the Dynamic Web TWAIN object that is embeded in the div with id 'dwtcontrolContainer'
       if (DWObject) {
            
            DWObjectLargeViewer = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainerLargeViewer');
            DWObjectLargeViewer.SetViewMode(-1, -1); // When the view mode is set to -1 by -1, the control only shows the current image. No scroll bar is provided to navigate to other images.
            DWObjectLargeViewer.MaxImagesInBuffer = 1; // Set it to hold one image only
            DWObject.SetViewMode(1, 3); // Set the view mode to 1 by 3. In this view mode, when the number of the images in the buffer is larger than 3 (1 x 3), a scroll bar is provide to navigate to other images.
            
            var count = DWObject.SourceCount; // Get how many sources are installed in the system
            if(count == 0 && Dynamsoft.Lib.env.bMac)
            {
                    DWObject.CloseSourceManager();
                    DWObject.ImageCaptureDriverType = 0;
                    DWObject.OpenSourceManager();
                    count = DWObject.SourceCount;
                }
                
                for (var i = 0; i < count; i++)
                    document.getElementById("source").options.add(new Option(DWObject.GetSourceNameItems(i), i)); // Add the sources in a drop-down list

                // Register the events
                DWObject.RegisterEvent("OnPostTransfer", Dynamsoft_OnPostTransfer);
                DWObject.RegisterEvent("OnPostLoad", Dynamsoft_OnPostLoad);
                DWObject.RegisterEvent("OnMouseClick", Dynamsoft_OnMouseClick);
                
                DWObjectLargeViewer.RegisterEvent('OnImageAreaSelected', Dynamsoft_OnImageAreaSelected);

                // Fill the init data (resolution, color...) 
                var vResolution = document.getElementById("Resolution");
                if (vResolution) {
                    vResolution.options.length = 0;
                    vResolution.options.add(new Option("100", 100));
                    vResolution.options.add(new Option("150", 150));
                    vResolution.options.add(new Option("200", 200));
                    vResolution.options.add(new Option("300", 300));
                }            
              
                var vColor = document.getElementById("Color");
                if (vColor) {
                    vColor.options.length = 0;
                    vColor.options.add(new Option("${tr.Greyscale}", 1));
                    vColor.options.add(new Option("${tr.BlackAndWhite}", 0));               
                    vColor.options.add(new Option("${tr.Colors}", 2));
                }            
                            
                if(DWObject.Duplex == 0) {   
                    document.getElementById("Duplex").disabled = true; // if the scanner doesn't support duplex, the "duplex" checkbox is locked
                }          
            }
 }


function OnSuccess() {
            console.log('successful');
 }

function OnFailure(errorCode, errorString) {
            alert(errorString);
}

function LoadImage() {
        if (DWObject) {
            DWObject.IfShowFileDialog = true; // Open the system's file dialog to load image
            DWObject.LoadImageEx("", EnumDWT_ImageType.IT_ALL, OnSuccess, OnFailure); // Load images in all supported formats (.bmp, .jpg, .tif, .png, .pdf). OnSuccess or OnFailure will be called after the operation
        }
}

function Dynamsoft_OnPostTransfer() { // The event OnPostTransfer will get fired after a transfer ends.
       updateLargeViewer();
}
function Dynamsoft_OnPostLoad(path, name, type) { // The event OnPostLoad will get fired after the images from a local directory have been loaded into the control.
       updateLargeViewer();
}
function Dynamsoft_OnMouseClick() { // The event OnMouseClick will get fired when the mouse clicks on an image.
       updateLargeViewer();
}
function updateLargeViewer() {
       DWObject.CopyToClipboard(DWObject.CurrentImageIndexInBuffer); // Copy the current image in the thumbnail to clipboard in DIB format.
       DWObjectLargeViewer.LoadDibFromClipboard(); // Load the image from Clipboard into the large viewer.
}
        

function Dynamsoft_OnImageAreaSelected(sImageIndex, left, top, right, bottom){
    _iLeft = left;
    _iTop = top;
    _iRight = right;
    _iBottom =bottom;
};

/* function launched when selecting a source */
function source_onchange() {
    if (DWObject) {
        var vDWTSource = document.getElementById("source");
        if (vDWTSource) {
            if (vDWTSource)
                DWObject.SelectSourceByIndex(vDWTSource.selectedIndex);
            else
                DWObject.SelectSource();
        }
        DWObject.CloseSource();        
    }
}

/* function launched when we click on the scan button */
 function acquireImage() {
     var sourceIndex = document.getElementById("source").selectedIndex;
     if (sourceIndex == 0) {
         alert("${tr.SelectScanSource}");
         return;
     }
     if (DWObject) {
         var OnAcquireImageSuccess, OnAcquireImageFailure;
         OnAcquireImageSuccess = OnAcquireImageFailure = function (){
             DWObject.CloseSource();
         };

         DWObject.SelectSourceByIndex(sourceIndex-1);
         DWObject.OpenSource();
         DWObject.IfDisableSourceAfterAcquire = true;    // Scanner source will be disabled/closed automatically after the scan.
         DWObject.AcquireImage(OnAcquireImageSuccess, OnAcquireImageFailure);
     }
 }

// function triggered when the user clicks on the "scanner interface" button, allows to use the scanner interface for scan 
function useScannerDriver() { 
    useDriverInterface = 1;
    acquireImage();
}

// this function manages the duplex checkbox
function duplexCheckbox() {
    if(document.getElementById("Duplex").checked == true) { // if the user clicked on duplex checkbox, it automatically checks the autofeeder checkbox
        document.getElementById("ADF").checked = true;
        document.getElementById("ADF").disabled = true;     
    }
    else {
        document.getElementById("ADF").disabled = false;
    }
}


//--------------------------------------------------------------------------------------
//****************************** Events for DisplayedImage *****************************
//--------------------------------------------------------------------------------------
// function used to select an area on an image (in order to crop for example)
function Dynamsoft_OnImageAreaSelected_DisplayedImage(index, left, top, right, bottom) {
    _iLeft = left;
    _iTop = top;
    _iRight = right;
    _iBottom = bottom;
}

//function used to deselect an area on an image
function Dynamsoft_OnImageAreaDeselected_DisplayedImage(index) {
    _iLeft = 0;
    _iTop = 0;
    _iRight = 0;
    _iBottom = 0;
}

function Dynamsoft_OnPostTransfer_DisplayedImage() { 
    var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
    if (DWObject_DisplayedImage) {
        DWObject_DisplayedImage.MouseShape = false; // the cursor is set as an arrow and allows to crop the displayed image
    }   
}


//--------------------------------------------------------------------------------------
//******************************** Events for Thumbnails *******************************
//--------------------------------------------------------------------------------------

function Dynamsoft_OnTopImageInTheViewChanged_Thumbnails(index) {
    var DWObject = DWT_Thumbnails.getInstance();
    if (DWObject) {        
        DWObject.MouseShape = true; // the cursor is set as a hand
    } 
}

function Dynamsoft_OnPostTransfer_Thumbnails() { 
    displaySelectedImage(); // display the selected thumbnail
    selectAndDeselectRadioForAttach();
}

// function launched when the user clicks on a thumbnail  
function Dynamsoft_OnMouseClick_Thumbnails() { 
    if (mode_selection == 0) { // if the user is in edition mode
        displaySelectedImage();
        applyViewSettings();
    }
    
    var DWObject = DWT_Thumbnails.getInstance(); 
    
    var lastImageClicked = 0; 
    var nbTrueIntabRecord = 0;

    if (mode_selection == 1) {      
        if(tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)]) {  // if the clicked image exists in tabRecord 
            if (tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].selected == true) { // if the thumbnail on which we click  was already selected before
                for (var i in tabRecord) { // in order to know if there are more than one selected image 
                    if(tabRecord[i].selected == true) {
                        nbTrueIntabRecord = nbTrueIntabRecord + 1;
                    }
                }               
                if (nbTrueIntabRecord > 1) { // case in which there are at least two selected DWT_Thumbnails                
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].selected = false; // will allow to deselect the thumbnail clicked
                    if(tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display == true){  // if the clicked thumbnail is displayed by the main container
                        tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display = false;
                        // search of the last thumbnail for which, "selected" was set to true in tabRecord (the last image selected)
                        var max = 0; 
                        for (var i in tabRecord) { 
                            if (tabRecord[i].count >= max && tabRecord[i].selected == true) { 
                                max = tabRecord[i].count;
                                lastImageClicked = i;
                            }
                        }
                        // Update the both containers, displaying the last thumbnail which was set to true in tabRecord
                        DWObject.CurrentImageIndexInBuffer = lastImageClicked;
                        tabRecord[lastImageClicked].display = true;
                        displaySelectedImage();
                    }   
                }   
            }
            // otherwise (if the thumbnail wasn't already selected) 
            else {
                NbImageClicked = NbImageClicked + 1;
                tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].selected = true; 
                tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].count = NbImageClicked; 
                tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display = false;
            }       
        }
        // otherwise (if the clicked image does not exist in tabRecord)  
        else {
            NbImageClicked = NbImageClicked + 1;
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)] = {"count":NbImageClicked, "selected":true, "display":false};  // add the clicked thumbnail in tabRecord       
        }
                
        DWObject.SelectedImagesCount = DWObject.HowManyImagesInBuffer;
        
        var j=0;
        for (var i in tabRecord) {
            if (tabRecord[i].selected == true) {
            DWObject.SetSelectedImageIndex(j,i); // selecting images(DWT_Thumbnails) that are true in tabRecord
            j=j+1;
            }
        }       
    }   
    selectAndDeselectRadioForAttach();
    
    // management of the state of the "select all / deselect all" button 
    if(DWObject.SelectedImagesCount == DWObject.HowManyImagesInBuffer) {
        if(tlb_checkAll){ 
            tlb_checkAll.style.display = "none";
        }
        if(tlb_uncheckAll){
            tlb_uncheckAll.style.display = "block";
        }
    }
    if(DWObject.SelectedImagesCount == 1) {
        if(tlb_uncheckAll){
            tlb_uncheckAll.style.display = "none";
        }
        if(tlb_checkAll){
            tlb_checkAll.style.display = "block";
        }   
    }   
}

// function launched when we double click on a thumbnail 
function Dynamsoft_OnMouseDoubleClick_Thumbnails() { // attention, this function do an implicit call to "Dynamsoft_OnMouseClick_Thumbnails()"
    var DWObject = DWT_Thumbnails.getInstance(); 
    if (mode_selection == 1) { 
        DWObject.SelectedImagesCount = DWObject.HowManyImagesInBuffer;
        var ImageSelectedExistIntabRecord = 0;      
        for (var i in tabRecord) {
            // it deselects all the images except the clicked thumbnail
            if (i != DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)) { 
                tabRecord[i].selected = false;
                tabRecord[i].display = false;
            }
            // it selects the clicked thumbnail whether this one is in tabRecord
            if (i == DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)){ 
                ImageSelectedExistIntabRecord = 1;
                tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display = true; // very important for double click because implicit call to Dynamsoft_OnMouseClick_Thumbnails() 
                if (tabRecord[i].selected == false) {
                    NbImageClicked = NbImageClicked + 1;
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].selected = true;
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].count = NbImageClicked; 
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display = true;
                }
            }           
        }
        // if the clicked thumbnail is not in tabRecord 
        if(ImageSelectedExistIntabRecord == 0) { 
            NbImageClicked = NbImageClicked + 1;
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)] = {"count":NbImageClicked, "selected":true, "display":true};
        }   
        
        displaySelectedImage(); // the image display in the main container is the double-clicked thumbnail      
    }
    selectAndDeselectRadioForAttach();
    
    // management of the state of the "select all / deselect all" button 
    if(DWObject.SelectedImagesCount == DWObject.HowManyImagesInBuffer) {
        if(tlb_checkAll){ 
            tlb_checkAll.style.display = "none";
        }
        if(tlb_uncheckAll){
            tlb_uncheckAll.style.display = "block";
        }
    }
    if(DWObject.SelectedImagesCount == 1) {
        if(tlb_uncheckAll){
            tlb_uncheckAll.style.display = "none";
        }
        if(tlb_checkAll){
            tlb_checkAll.style.display = "block";
        }   
    }
}

// function launched when we double click on a thumbnail ( almost the same treatment as Dynamsoft_OnMouseDoubleClick_Thumbnails() )
function Dynamsoft_OnMouseRightClick_Thumbnails() {
    //var DWObject = DWT_Thumbnails.getInstance(); 
    if(mode_selection == 0) {
        displaySelectedImage();
        applyViewSettings();
    }
    if (mode_selection == 1) { 
        DWObject.SelectedImagesCount = DWObject.HowManyImagesInBuffer;
        var ImageSelectedExistIntabRecord = 0;      
        for (var i in tabRecord) {
            // it deselects all the images except the clicked thumbnail 
            if (i != DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)) {
                tabRecord[i].selected = false;
                tabRecord[i].display = false;
            }
            // it selects the clicked thumbnail whether this one is in tabRecord 
            if (i == DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)){ 
                ImageSelectedExistIntabRecord = 1;
                if (tabRecord[i].selected == false) {
                    NbImageClicked = NbImageClicked + 1;
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].selected = true;
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].count = NbImageClicked; 
                    tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display = true;
                }
            }
        }
        // if the clicked thumbnail is not in tabRecord 
        if(ImageSelectedExistIntabRecord == 0) { 
            NbImageClicked = NbImageClicked + 1;;
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)] = {"count":NbImageClicked, "selected":true, "display":true};           
        }   
        
        displaySelectedImage(); // the image display in the main container is the clicked thumbnail     
    }   
    selectAndDeselectRadioForAttach();
    
    // management of the state of the "select all / deselect all" button 
    if(DWObject.SelectedImagesCount == DWObject.HowManyImagesInBuffer) {
        if(tlb_checkAll){ 
            tlb_checkAll.style.display = "none";
        }
        if(tlb_uncheckAll){
            tlb_uncheckAll.style.display = "block";
        }
    }
    if(DWObject.SelectedImagesCount == 1) {
        if(tlb_uncheckAll){
            tlb_uncheckAll.style.display = "none";
        }
        if(tlb_checkAll){
            tlb_checkAll.style.display = "block";
        }   
    }
}


//--------------------------------------------------------------------------------------
//**************************** Displaying selected thumbnail ***************************
//--------------------------------------------------------------------------------------

// this funtion allows to copy and paste the selected thumbnail in the displayed container
function displaySelectedImage() {
    //var DWObjectLargeViewer = DWT_DisplayedImage.getInstance();
    if (DWObjectLargeViewer) {
        //var DWObject = DWT_Thumbnails.getInstance();
        if (DWObject) {
            DWObjectLargeViewer.RemoveAllImages(); // remove the displayed image
            DWObject.CropToClipboard(DWObject.CurrentImageIndexInBuffer); // copy the selected thumbnail
            DWObjectLargeViewer.LoadDibFromClipboard(); // add the selected thumbnail in the displayed container
        }
    }
}


//--------------------------------------------------------------------------------------
//**************************************** Mode ****************************************
//--------------------------------------------------------------------------------------

var modeEditionLabel = document.getElementById("modelabel_edition");
var modeSelectionLabel = document.getElementById("modelabel_selection");

// function launched when the user clicked on selection mode
function btnModeSelection_onclick() {
    if(modeEditionLabel){
        modeEditionLabel.className = "label_inactive";
    }
    if(modeSelectionLabel){
        modeSelectionLabel.className = "label_active";
    }
    if (mode_selection == 0) {
        mode_selection = 1;     
        
        //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
        //var DWObject = DWT_Thumbnails.getInstance();
        
        DWObjectLargeViewer.MouseShape = true; // the cursor is set as a hand
        
        DWObject.SelectedImagesCount = DWObject.HowManyImagesInBuffer;
        
        if(tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)]) { // if the clicked image is already in tabRecord
            NbImageClicked = NbImageClicked + 1;
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].selected = true; 
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].count = NbImageClicked;
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)].display = true;
        }
        else { // otherwise, add the selected image in tabRecord 
            NbImageClicked = NbImageClicked + 1;
            tabRecord[DWObject.GetSelectedImageIndex(DWObject.SelectedImagesCount -1)] = {"count":NbImageClicked, "selected":true, "display":true};
        }   
    }       
    selectAndDeselectRadioForAttach();
}

// function launched when the user clicked on edition mode or clicked on an edit button (rotate left for example)
function btnModeEdition_onclick() {
    if(modeEditionLabel){
        modeEditionLabel.className = "label_active"; 
    }
    if(modeSelectionLabel){
        modeSelectionLabel.className = "label_inactive";
    }
    if (mode_selection == 1) {
        mode_selection = 0;
        
        //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
        DWObjectLargeViewer.MouseShape = false; // the cursor is set as an arrow (and allow to crop an image)
        
        for (var i in tabRecord) {
                tabRecord[i].selected = false; 
        }       
    }
}


//--------------------------------------------------------------------------------------
//************************************ Edit Image **************************************
//--------------------------------------------------------------------------------------

function btnRotateRight_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance(); 
    //var DWObject = DWT_Thumbnails.getInstance(); 
    
    if (DWObjectLargeViewer) {
        if (DWObject.HowManyImagesInBuffer == 0) {
            return;
        }
      
        DWObject.RotateRight(DWObject.CurrentImageIndexInBuffer);
        DWObjectLargeViewer.RotateRight(DWObjectLargeViewer.CurrentImageIndexInBuffer);
        displaySelectedImage();
        updateLargeViewer();
        btnModeEdition_onclick(); 
    }
}
    
function btnRotateLeft_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
    //var DWObject = DWT_Thumbnails.getInstance();
    if (DWObjectLargeViewer) {
        if (DWObjectLargeViewer.HowManyImagesInBuffer == 0) {
            return;
        }
        DWObject.RotateLeft(DWObject.CurrentImageIndexInBuffer);
        DWObjectLargeViewer.RotateLeft(DWObjectLargeViewer.CurrentImageIndexInBuffer);
        displaySelectedImage();
        updateLargeViewer();
        btnModeEdition_onclick();
    }
}

function updateLargeViewer() {
            DWObject.CopyToClipboard(DWObject.CurrentImageIndexInBuffer); // Copy the current image in the thumbnail to clipboard in DIB format.
            DWObjectLargeViewer.LoadDibFromClipboard(); // Load the image from Clipboard into the large viewer.
        }

function btnCrop_onclick() {
    if (mode_selection == 1) {
        btnModeEdition_onclick();       
    }
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
    //var DWObject = DWT_Thumbnails.getInstance()

    if (DWObjectLargeViewer) {
        if (DWObjectLargeViewer.HowManyImagesInBuffer == 0) {
            return;
        }

        DWObject.Crop(DWObjectLargeViewer.CurrentImageIndexInBuffer, _iLeft, _iTop, _iRight, _iBottom);
        DWObject.CropToClipboard(DWObject.HowManyImagesInBuffer+1, _iLeft, _iTop, _iRight, _iBottom); 
        DWObject.LoadDibFromClipboard();
        DWObjectLargeViewer.LoadDibFromClipboard(); 
        updateLargeViewer();
            _iLeft = 0; 
            _iTop = 0;
            _iRight = 0;
            _iBottom = 0;
            
            return;
        //}
    }
}


//--------------------------------------------------------------------------------------
//*********************************** Viewing tools ************************************
//--------------------------------------------------------------------------------------

function zoomPlus_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();  
    if (DWObjectLargeViewer) {
        DWObjectLargeViewer.SetViewMode(-1, -1); 
        DWObjectLargeViewer.Zoom = DWObjectLargeViewer.Zoom * 1.2;
        updateLargeViewer();
        btnModeEdition_onclick();
    }
}

function zoomMinus_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();  
    if (DWObjectLargeViewer) {
        DWObjectLargeViewer.SetViewMode(-1, -1); 
        DWObjectLargeViewer.Zoom = DWObjectLargeViewer.Zoom * 0.8;
        updateLargeViewer();
        btnModeEdition_onclick();
    }   
}

function imageFitWindow_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();  
    if (DWObjectLargeViewer) {
        DWObjectLargeViewer.SetViewMode(-1, -1); 
        DWObjectLargeViewer.FitWindowType = 0; // Fit the image to the width and height of the window (enabled by default)
        DWObjectLargeViewer.IfFitWindow = true;
        imageFullSize = 0;
        imageFitWindow = 1;
        updateLargeViewer();
        btnModeEdition_onclick();
    }       
}

function imageFullSize_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();  
    if (DWObjectLargeViewer) {
        DWObjectLargeViewer.SetViewMode(-1, -1);
        DWObjectLargeViewer.FitWindowType = 2; // Fit the image to the width of the window
        DWObjectLargeViewer.IfFitWindow = true;
        imageFullSize = 2;
        imageFitWindow = 0;
        updateLargeViewer();
        btnModeEdition_onclick();
    }   
}

// function used for apply view settings (fit the image fit window or not) from one image to another (as long as the user doesn't click on the other alternative)
function applyViewSettings() {
    if(imageFitWindow == 1) { 
        imageFitWindow_onclick();
    }
    else {
        imageFullSize_onclick();
    }
}


//--------------------------------------------------------------------------------------
//********************************** Remove image(s) ***********************************
//--------------------------------------------------------------------------------------

function btnRemoveCurrentImage_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
  if (DWObjectLargeViewer.HowManyImagesInBuffer == 0) {
      return;
  }
    //var DWObject = DWT_Thumbnails.getInstance();
    
    DWObject.RemoveAllSelectedImages();
  DWObjectLargeViewer.RemoveAllSelectedImages();
    if(DWObject.HowManyImagesInBuffer != 0) {
        displaySelectedImage(); 
    }       
}

function btnRemoveAllImages_onclick() {
    //var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
    if (DWObjectLargeViewer.HowManyImagesInBuffer == 0) {
        return;
    }
    DWObject.RemoveAllImages();
    DWObjectLargeViewer.RemoveAllImages();
}


//--------------------------------------------------------------------------------------
//************************* Radio/Checkbox response for attach documents ************************
//--------------------------------------------------------------------------------------

var fileName, varMultiPageTIFF, varMultiPagePDF; // used for attachDocuments()

//function called in onPageLoad()
function initPara() { 
    var rdJPEG = document.getElementById("imgTypejpeg");
    varMultiPageTIFF = document.getElementById("MultiPageTIFF");   
    varMultiPagePDF = document.getElementById("MultiPagePDF");
        
    rdJPEG.checked = true;
      
    selectAndDeselectRadioForAttach();
}

//manages radio and checkbox for attachDocuments
function selectAndDeselectRadioForAttach() {

    //var DWObject = DWT_Thumbnails.getInstance(); 
    //var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer2') ;
    
    var rdTIFF = document.getElementById("imgTypetiff"); 
    var rdPDF = document.getElementById("imgTypepdf"); 
    var rdPNG = document.getElementById("imgTypepng");      
    var rdJPEG = document.getElementById("imgTypejpeg");
    
    var nooptionsLabel = document.getElementById("noSelectionMessage");
    
    if(rdJPEG.checked == true) { // case in which JPEG radio is checked
        var TIFFContainer = varMultiPageTIFF.parentNode;
        var PDFContainer = varMultiPagePDF.parentNode;
        TIFFContainer.style.display = "none";
        PDFContainer.style.display = "block";
        nooptionsLabel.style.display = "none";
        varMultiPageTIFF.disabled = true;
      varMultiPageTIFF.checked = false;
      varMultiPagePDF.disabled = false;
    }
    
    if(rdPNG.checked == true) { // case in which PNG radio is checked
        var TIFFContainer = varMultiPageTIFF.parentNode;
        var PDFContainer = varMultiPagePDF.parentNode;
        TIFFContainer.style.display = "none";
        PDFContainer.style.display = "none";
        nooptionsLabel.style.display = "block";
        varMultiPageTIFF.disabled = true;
      varMultiPageTIFF.checked = false;
      varMultiPagePDF.disabled = true;
      varMultiPagePDF.checked = false;
    }
    
    if(rdTIFF.checked == true) { // case in which TIFF radio is checked
        var TIFFContainer = varMultiPageTIFF.parentNode;
        var PDFContainer = varMultiPagePDF.parentNode;
        TIFFContainer.style.display = "block";
        PDFContainer.style.display = "block";
        nooptionsLabel.style.display = "none";
        varMultiPageTIFF.disabled = false;
      varMultiPagePDF.disabled = false;        
      
      if(DWObject.SelectedImagesCount <= 1) { // if there are 0 or 1 selected images, we can't choose multipage
        var TIFFContainer = varMultiPageTIFF.parentNode;
        var PDFContainer = varMultiPagePDF.parentNode;
        TIFFContainer.style.display = "none";
        PDFContainer.style.display = "block";
        nooptionsLabel.style.display = "none";
        varMultiPageTIFF.disabled = true;
        varMultiPageTIFF.checked = false;
      }
    }
    
    if(rdPDF.checked == true) { // case in which PDF radio is checked
        var TIFFContainer = varMultiPageTIFF.parentNode;
        var PDFContainer = varMultiPagePDF.parentNode;
        TIFFContainer.style.display = "none";
        PDFContainer.style.display = "block";
        nooptionsLabel.style.display = "none";
        varMultiPageTIFF.disabled = true;
      varMultiPageTIFF.checked = false;
      varMultiPagePDF.disabled = false;
      
      if(DWObject.SelectedImagesCount <= 1) { // if there are 0 or 1 selected images, we can't choose multipage
        var TIFFContainer = varMultiPageTIFF.parentNode;
        var PDFContainer = varMultiPagePDF.parentNode;
        TIFFContainer.style.display = "none";
        PDFContainer.style.display = "none";
        nooptionsLabel.style.display = "block";
        varMultiPagePDF.disabled = true;
        varMultiPagePDF.checked = false;
      }
    }
}

//function launched when the user clicked on one of the multipage checkbox
function selectAndDeselectMultiPageCheckbox(numCheckbox) {
    if(numCheckbox == 1) { // if the user clicked on multipage TIFF checkbox
        if(varMultiPagePDF.checked == true) { 
        varMultiPagePDF.checked = false; //uncheck the pdf checkbox
        }
    }
    else { // if the user clicked on multipage PDF checkbox
        if(varMultiPageTIFF.checked == true) { 
            varMultiPageTIFF.checked = false; //uncheck the tiff checkbox
        }
    }
}


//--------------------------------------------------------------------------------------
//************************** Attach Documents - Upload Image ***************************
//--------------------------------------------------------------------------------------

function attachDocuments(del) { 

   if (DWObject) {
       if (DWObject.HowManyImagesInBuffer == 0) {
           return;
       }
       var i, varHTTPServer, actionPage, strImageType;
        
       varHTTPServer = location.hostname;
       DWObject.LogLevel = 1;
       DWObject.HTTPPort = location.port == "" ? 80 : location.port;

       if (document.protocol = "https:") { 
           DWObject.IfSSL = true; 
       }
       DWObject.SetCookie('JSESSIONID=${ca.JSESSIONID}');
       // session variables are used to retrieve the name of the database, the name of the table, and the record number (the key of the notice) 
       var DBName = '${DBName}'; 
       var TableName = '${TableName}';
       var Key = '${Code}';
       
       if (varHTTPServer != "") { 
           var currentPathName = unescape(location.pathname); // get current PathName in plain ASCII
           actionPage = currentPathName.substring(0, currentPathName.lastIndexOf("/") + 1) + "Doc?Action=Attach&DBName=" + DBName + "&TableName=" + TableName + "&Code=" + Key +"&CSRFId=${se.CSRFId}&CSRFReferer=${se.CSRFId}"; //the ActionPage's file path
       }
       else {
           alert ("${tr.ServerFatalError}");
       }

       fileName = document.getElementById("txtFileName").value;
       if (!fileName) {
           alert("${tr.PleaseFullfillFileName}");
           return;
       }

       // retrieves the value of the format for attach (1=jpeg, 2=tiff, 3=png, 4=pdf)
       for (i = 0; i < 4; i++) {
           if (document.getElementsByName("ImageType").item(i).checked == true) {
               strImageType = i + 1;
               break;
           }
       }
       
       var uploadfilename = fileName + "." + document.getElementsByName("ImageType").item(i).value;  
       var nb = 1;
       DWObject.SetHTTPFormField("CSRFId", "${se.CSRFId}");
       
       // if rd = tiff
       if(strImageType == 2) {
           if(varMultiPageTIFF.checked == true) { // to do multipage tiff
               DWObject.HTTPUploadThroughPostAsMultiPageTIFF(varHTTPServer, actionPage, uploadfilename);
               // Error handling
               if (DWObject.ErrorCode != 0) {
                   if(DWObject.ErrorString != "HTTP process error.") {
                       alert(DWObject.ErrorString);
                   }                         
               }
               if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                   if(del == 1) { 
                       btnRemoveCurrentImage_onclick();
                   }
                   alert("${tr.DocumentHasBeenAttachedToRecord}");
                   refreshThumbnails();
               }              
           }
           else if(varMultiPagePDF.checked == true) { // to do multipage pdf with tiff images
               uploadfilename = fileName + ".pdf";
               DWObject.PDFCompressionType = 3; // pdf compressed with "Lempel-Ziv & Welch" algorithm
               DWObject.HTTPUploadThroughPostAsMultiPagePDF(varHTTPServer, actionPage, uploadfilename);
               // Error handling
               if (DWObject.ErrorCode != 0) {
                   if(DWObject.ErrorString != "HTTP process error.") {
                       alert(DWObject.ErrorString);
                   }                         
               }
               if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                   if(del == 1) { 
                       btnRemoveCurrentImage_onclick();
                   }
                   alert("${tr.DocumentHasBeenAttachedToRecord}");    
                   refreshThumbnails();
               }   
           }
           else { // to do a tiff file for each selected image
               var j=0;
               for (var i=0; i<DWObject.HowManyImagesInBuffer; i++) {                                   
                   if(DWObject.GetSelectedImageIndex(j) == i) {
                       if(DWObject.SelectedImagesCount > 1) {
                           uploadfilename = fileName + "-" + nb + ".tif";
                       } 
                       DWObject.HTTPUploadThroughPostEx(varHTTPServer, i, actionPage, uploadfilename, strImageType);                
                       nb = nb +1;
                       // Error handling
                       if (DWObject.ErrorCode != 0) { 
                           if(DWObject.ErrorString != "HTTP process error.") {
                               alert(DWObject.ErrorString); 
                               return;
                           }                         
                       }
                       if(j == DWObject.SelectedImagesCount-1) {
                           if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                               if(del == 1) { 
                                   btnRemoveCurrentImage_onclick();
                               }
                               alert("${tr.DocumentHasBeenAttachedToRecord}");
                               refreshThumbnails();
                           }
                       } 
                       j = j+1;                    
                    }      
               }     
           }
       }
       
       // if rd = pdf
       if(strImageType == 4) { 
           if(varMultiPagePDF.checked == true) { // to do multipage pdf
               DWObject.PDFCompressionType = 0; // auto_mode for pdf compression
               DWObject.HTTPUploadThroughPostAsMultiPagePDF(varHTTPServer, actionPage, uploadfilename);
               // Error handling
               if (DWObject.ErrorCode != 0) {
                   if(DWObject.ErrorString != "HTTP process error.") {
                       alert(DWObject.ErrorString);
                   }                         
               }
               if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                   if(del == 1) { 
                       btnRemoveCurrentImage_onclick();
                   }
                   alert("${tr.DocumentHasBeenAttachedToRecord}");
                   refreshThumbnails();
               }      
           }
           else { // to do a pdf file for each selected image
               var j=0; 
               for (var i=0; i<DWObject.HowManyImagesInBuffer; i++) {                                   
                   if(DWObject.GetSelectedImageIndex(j) == i) {
                       if(DWObject.SelectedImagesCount > 1) {
                           uploadfilename = fileName + "-" + nb + ".pdf";
                       }
                       DWObject.PDFCompressionType = 0; // auto_mode for pdf compression
                       DWObject.HTTPUploadThroughPostEx(varHTTPServer, i, actionPage, uploadfilename, strImageType);                
                       nb = nb+1;
                       // Error handling
                       if (DWObject.ErrorCode != 0) { 
                           if(DWObject.ErrorString != "HTTP process error.") {
                               alert(DWObject.ErrorString); 
                               return;
                           }                         
                       }
                       if(j == DWObject.SelectedImagesCount-1) {
                           if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                               if(del == 1) { 
                                   btnRemoveCurrentImage_onclick();
                               }
                               alert("${tr.DocumentHasBeenAttachedToRecord}");
                               refreshThumbnails();
                           }
                       } 
                       j = j+1;                    
                    }      
               }   
           }
       }
       
       // if rd = jpeg OR rd = png
       if(strImageType == 1 || strImageType == 3) {
           if(varMultiPagePDF.checked == true) { // to do multipage pdf with jpeg images
               uploadfilename = fileName + ".pdf";
               DWObject.PDFCompressionType = 5; // jpeg encoding
               DWObject.HTTPUploadThroughPostAsMultiPagePDF(varHTTPServer, actionPage, uploadfilename); 
               // Error handling
               if (DWObject.ErrorCode != 0) {
                   if(DWObject.ErrorString != "HTTP process error.") {
                       alert(DWObject.ErrorString);
                   }                         
               }
               if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                   if(del == 1) { 
                       btnRemoveCurrentImage_onclick();
                   }
                   alert("${tr.DocumentHasBeenAttachedToRecord}");
                   refreshThumbnails();
               }     
           }
           else {  // to do a jpeg or png file for each selected image
               var j=0; 
               for (var i=0; i<DWObject.HowManyImagesInBuffer; i++) {                                   
                   if(DWObject.GetSelectedImageIndex(j) == i) { 
                       if(DWObject.SelectedImagesCount > 1) {                           
                           if(strImageType == 1)
                               uploadfilename = fileName + "-" + nb + ".jpg"; 
                           if(strImageType == 3)
                               uploadfilename = fileName + "-" + nb + ".png"; 
                       }                           
                       DWObject.HTTPUploadThroughPostEx(varHTTPServer, i, actionPage, uploadfilename, strImageType);                     
                       nb = nb+1; 
                       // Error handling
                       if (DWObject.ErrorCode != 0) { 
                           if(DWObject.ErrorString != "HTTP process error.") {
                               alert(DWObject.ErrorString + DWObject.HTTPPostResponseString); 
                               return;
                           }                         
                       }
                       if(j == DWObject.SelectedImagesCount-1) {
                           if (DWObject.ErrorCode == 0 || DWObject.ErrorString == "HTTP process error.")  {
                               if(del == 1) { 
                                   btnRemoveCurrentImage_onclick();
                               }
                               alert("${tr.DocumentHasBeenAttachedToRecord}");
                               refreshThumbnails();
                           }
                       } 
                       j = j+1;                    
                    }      
               }
           }
       }
   }
}


//--------------------------------------------------------------------------------------
//************************** Select/Deselect all images ********************************
//--------------------------------------------------------------------------------------

var tlb_checkAll = document.getElementById("tlb_checkAll");
var tlb_uncheckAll = document.getElementById("tlb_uncheckAll");

function selectAllImages() {
    //var DWObject = DWT_Thumbnails.getInstance(); 
    
    if(DWObject.HowManyImagesInBuffer == 0) {
        return;
    } 
    
    if(tlb_checkAll){
        tlb_checkAll.style.display = "none";
    }
    if(tlb_uncheckAll){
        tlb_uncheckAll.style.display = "block";
    }   
    
    btnModeSelection_onclick();  
    
    DWObject.SelectedImagesCount = DWObject.HowManyImagesInBuffer;
    
    for (var i = 0; i < DWObject.HowManyImagesInBuffer; i++) {       
        DWObject.SetSelectedImageIndex(i,i); // select all DWT_Thumbnails
    }   
    
    /* adding all DWT_Thumbnails into tabRecord (and set them to true) */
    for (var k = 0; k < DWObject.SelectedImagesCount; k++) {
        for (var i in tabRecord) { 
            if (k == i) {
                if (tabRecord[i].selected == false) {
                    NbImageClicked = NbImageClicked + 1;
                    tabRecord[i].selected = true; 
                    tabRecord[i].count = NbImageClicked;  
                }
            }
            else {
                if(!tabRecord[k]) {
                    NbImageClicked = NbImageClicked + 1;
                    tabRecord[k] = {"count":NbImageClicked, "selected":true, "display":false};
                }
            }
        }
    }   
    selectAndDeselectRadioForAttach();
}

function deselectAllImages() {
    //var DWObject = DWT_Thumbnails.getInstance();
    //alert("deselectAllImages");
    
    if(DWObject.HowManyImagesInBuffer == 0) {
        return;
    } 
    
    if(tlb_uncheckAll){
        tlb_uncheckAll.style.display = "none";
    }
    if(tlb_checkAll){
        tlb_checkAll.style.display = "block";
    }
    
    btnModeSelection_onclick();         
    
    /* set all DWT_Thumbnails without exception to false (in tabRecord) */
    for (var k = 0; k < DWObject.HowManyImagesInBuffer; k++) {
        for (var i in tabRecord) { 
            if (k == i) {  
                if (tabRecord[i].selected == true) {
                    tabRecord[i].selected = false;  
                }
            }
            else {
                NbImageClicked = NbImageClicked + 1;
                tabRecord[k] = {"count":NbImageClicked, "selected":false, "display":false};
            }
        }
    }
    
    NbImageClicked = NbImageClicked + 1;
    tabRecord[0].selected = true;
    tabRecord[0].count = NbImageClicked;  
    tabRecord[0].display = true; 
        
    DWObject.SelectedImagesCount = DWObject.HowManyImagesInBuffer;
    
    /* then displaying of the first thumbnail */
    var j=0;
    for (var i in tabRecord) {
        if (tabRecord[i].selected == true) {
        DWObject.SetSelectedImageIndex(j,i); // selecting images(DWT_Thumbnails) that are true in tabRecord : there is only the first one
        DWObject.CurrentImageIndexInBuffer = i; // displaying of the image in the main container 
        //displaySelectedImage(); 
        j=j+1;
        }
    }       
    selectAndDeselectRadioForAttach();
}

function refreshThumbnails() {
    var thumbFrame = window.parent.frmThumbnails.frames['frmThumbnails_container'];
    if( thumbFrame && thumbFrame.DS ) {
        thumbFrame.DS.refresh();
    }
}


//--------------------------------------------------------------------------------------
//********************************** Big/small thumbnails ******************************
//--------------------------------------------------------------------------------------

function bigThumb_onclick() {
    //var DWObject = DWT_Thumbnails.getInstance();             
    DWObject.SetViewMode(1, 3);
}

function smallThumb_onclick() {
    //var DWObject = DWT_Thumbnails.getInstance();     
    DWObject.SetViewMode(2, 4);
}