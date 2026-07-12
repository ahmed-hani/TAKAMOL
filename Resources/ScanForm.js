//        var DWObject, CurrentPath, strHTTPServer;
//
//        function Dynamsoft_OnReady() {
//			strHTTPServer = location.hostname;
//			var CurrentPathName = unescape(location.pathname);
//			CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1);
//            DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer'); // Get the Dynamic Web TWAIN object that is embeded in the div with id 'dwtcontrolContainer'
//            if (DWObject) {
//				DWObject.Height = 553;
//				DWObject.Width = 693;
//				DWObject.RegisterEvent('OnInternetTransferPercentage', function (sPercentage) {
//					console.log(sPercentage);
//				});
//                var count = DWObject.SourceCount; // Populate how many sources are installed in the system
//                for (var i = 0; i < count; i++)
//                    document.getElementById("source").options.add(new Option(DWObject.GetSourceNameItems(i), i));  // Add the sources in a drop-down list
//                document.getElementById("imgTypejpeg").checked = true;
//            }
//        }
//
//        function AcquireImage() {
//            if (DWObject) {
//                DWObject.SelectSourceByIndex(document.getElementById("source").selectedIndex);
//                DWObject.OpenSource();
//                DWObject.IfDisableSourceAfterAcquire = true;	// Scanner source will be disabled/closed automatically after the scan.
//                DWObject.AcquireImage();
//            }
//        }
//
//        //Callback functions for async APIs
//        function OnSuccess() {
//            console.log('successful');
//        }
//
//        function OnFailure(errorCode, errorString) {
//            alert(errorString);
//        }
//
//        function LoadImage() {
//            if (DWObject) {
//                DWObject.IfShowFileDialog = true; // Open the system's file dialog to load image
//                DWObject.LoadImageEx("", EnumDWT_ImageType.IT_ALL, OnSuccess, OnFailure); // Load images in all supported formats (.bmp, .jpg, .tif, .png, .pdf). sFun or fFun will be called after the operation
//            }
//        }
//
//        function OnHttpUploadSuccess() {
//            console.log('successful');
//        }
//
//        function OnHttpServerReturnedSomething(errorCode, errorString, sHttpResponse) {
//			var textFromServer = sHttpResponse;
//			if(textFromServer.indexOf('DWTBarcodeUploadSuccess') != -1)
//			{
//				var url = 'http://' + location.hostname + ':' + location.port + CurrentPath + 'UploadedImages/' + textFromServer.substr(24);
//				document.getElementById('uploadedFile').innerHTML = "Uploaded File: <a href='" + url + "' target='_blank'>" + textFromServer.substr(24) + "</a>";
//			}
//        }
//
//        function UploadImage() {
//            if (DWObject) {
//                // If no image in buffer, return the function
//				DWObject.IfShowCancelDialogWhenImageTransfer = !document.getElementById('quietScan').checked;
//                if (DWObject.HowManyImagesInBuffer == 0)
//                    return;
//                var strActionPage = CurrentPath + "SaveToFile.jsp";
//                DWObject.IfSSL = false; // Set whether SSL is used
//                DWObject.HTTPPort = location.port == "" ? 80 : location.port;
//
//                var Digital = new Date();
//                var uploadfilename = Digital.getMilliseconds(); // Uses milliseconds according to local time as the file name
//
//                // Upload the image(s) to the server asynchronously
//                if (document.getElementById("imgTypejpeg").checked == true) {
//                    DWObject.HTTPUploadThroughPost(strHTTPServer, DWObject.CurrentImageIndexInBuffer, strActionPage, uploadfilename + ".jpg", OnHttpUploadSuccess, OnHttpServerReturnedSomething);
//                }
//                else if (document.getElementById("imgTypetiff").checked == true) {
//                    DWObject.HTTPUploadAllThroughPostAsMultiPageTIFF(strHTTPServer, strActionPage, uploadfilename + ".tif", OnHttpUploadSuccess, OnHttpServerReturnedSomething);
//                }
//                else if (document.getElementById("imgTypepdf").checked == true) {
//                    DWObject.HTTPUploadAllThroughPostAsPDF(strHTTPServer, strActionPage, uploadfilename + ".pdf", OnHttpUploadSuccess, OnHttpServerReturnedSomething);
//                }
//            }
//        }


var _iLeft, _iTop, _iRight, _iBottom;
var DWObject;
var _strTempStr = "";

function UploadScan() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    if ($('#FileIdHidden').val() != '') {
        ConfirmScanUpload('');
    } else {
        swal({
            title: "Please enter a file name",
            text: '',
            type: "input",
            inputValue: 'helo',
            inputPlaceholder: resources_FileName,
            confirmButtonText: resources_Yes,
            cancelButtonText: resources_Cancel,
            showCancelButton: true,
            closeOnConfirm: false,
            animation: "slide-from-top"
        },
            function (inputValue) {
                if (inputValue != '') {
                    if (ValidateStringCharacters(inputValue)) {
                        ConfirmScanUpload(inputValue);
                        swal.close();
                    } else {
                        Alert(resources_InvalidCharacters);
                    }
                }
            });
    }
}

function ConfirmScanUpload(fileName) {

    if (!ValidateWebTwainExist()) {
        return;
    }

    ShowMask();
    var strHTTPServer = location.hostname;
    DWObject.IfSSL = DynamLib.detect.ssl;
    var _strPort = location.port == "" ? 80 : location.port;

    if (DynamLib.detect.ssl == true) {
        _strPort = location.port == "" ? 443 : location.port;
    }
    var uploadfilename = 'Image.pdf';
    DWObject.HTTPPort = _strPort;
    if (fileName != '' && fileName != null) {
        uploadfilename = fileName + '.pdf';
    }
    var OnSuccess = function (httpResponse) {

//        if (1==0){//($('#DocumentIdHidden').val() == '') {
    	if ($('#DocumentIdHidden').val() == '') {
            var documentId = DWObject.HTTPPostResponseString.replace('</body>', '').replace('</html>', '').replace('</head>', '').replace('<body>', '').replace('<html>', '').replace('<head>', '');
          
            var redirectUrl = showPage + 'Templates/DocumentMainPage.html&DocumentId=' + documentId + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + '&StatusId=46&RefreshTree=true)';
            window.parent.location.href = redirectUrl;
        } else {
            window.parent.parent.RefreshAttachementTree();
            window.parent.parent.ExpandNode(GetQueryString('folderId'));
        }
        HideMask();
    };

    var OnFailure = function (errorCode, errorString, httpResponse) {
    	var obj = JSON.parse(httpResponse);
    	var CreateFromFile = obj.CreateFromFile;
    	var transferId = obj.TransferId;
        var documentId = obj.documentID;
        var delegationGctId =  "";
//        var documentId = parseInt(httpResponse);
        if (CreateFromFile!=undefined || transferId!=undefined) {
//        	if (1==0){//($('#DocumentIdHidden').val() == '') {
        	if (CreateFromFile == 'true') {
        		  var redirectUrl = " ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId + "&DocumentCategoryId=" + $('#DocumentCatgeoryHidden').val() + "&TransferId=" + transferId + "&StatusId=Created&ReferenceNumber=&mode=Created&FolderView="+obj.FolderView+"&delegationGctId=" + delegationGctId + "&delegationDeptId=" + $('#DelegatedDeptIdHidden').val();
//                var redirectUrl = showPage + 'Templates/DocumentMainPage.html&UseFM=yes&TransferId='+transferId+'&DocumentId=' + documentId + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + '&StatusId=Created&RefreshTree=true)' + '&ViewMode=false';
        		  window.parent.location.href = redirectUrl;
            } else {
            	if ( typeof window.parent.parent.RefreshAttachementTree == 'function' ) 
    			{
            		window.parent.parent.RefreshAttachementTree();
    			}
            	else
            	{
        			HideMask();
        			window.parent.parent.CloseDialog();
        			window.parent.parent.GetTransferAttachments();
            	}
                
            }
        } else {
            Alert(resources_UploadFailed);
        }
        HideMask();
    };
    var CurrentPathName = unescape(location.pathname); // get current PathName in plain ASCII	
    var CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1); 
    var url= CurrentPath+document.getElementById("ActionsUrlHidden").value + 'Upload&token=' + document.getElementById("TokenHidden").value +'&folderId=' + $('#FolderIdHidden').val()+'&documentId=' + $('#DocumentIdHidden').val()+'&documentCategory=' + $('#DocumentCatgeoryHidden').val();
    //var url = CurrentPath + 'MultipleUpload/Uploader.ashx?DocumentId=' + $('#DocumentIdHidden').val() + '&token=' + $('#TokenHidden').val() + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + '&fileId=' + $('#FileIdHidden').val() + '&folderId=' + GetQueryString('folderId');
    // var url = 'BAM.aspx';
    DWObject.HTTPUploadAllThroughPostAsPDF(strHTTPServer, url, uploadfilename, OnSuccess, OnFailure);
}

function pageonload() {
    initMessageBox(false);
    initCustomScan();
    initiateInputs();
}

function ValidateWebTwainExist() {
    if (typeof DWObject == "undefined") {
        Alert(resources_InstallWebTwain);
        return false;
    }
    return true;
}

function acquireImage() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    DWObject.SelectSourceByIndex(document.getElementById("source").selectedIndex);
    DWObject.CloseSource();
    DWObject.OpenSource();
    DWObject.IfShowUI = $("#ShowUI").is(":checked");
    DWObject.IfShowCancelDialogWhenImageTransfer = false;
    var i;
    for (i = 0; i < 3; i++) {
        if (document.getElementsByName("PixelType").item(i).checked == true) {
            DWObject.PixelType = i;
        }
    }

    DWObject.Resolution = document.getElementById("Resolution").value;


    var bADFChecked = document.getElementById("ADF").checked;
    DWObject.IfFeederEnabled = bADFChecked;

    var bDuplexChecked = document.getElementById("Duplex").checked;
    DWObject.IfDuplexEnabled = bDuplexChecked;

    DWObject.IfDisableSourceAfterAcquire = true;
    DWObject.AcquireImage();
    setlPreviewMode();
}

function source_onchange(bWebcam) {
    //if (!ValidateWebTwainExist()) {
    //    return;
    //}
    if (bWebcam) {
        if (document.getElementById("divWebcamType"))
            document.getElementById("divWebcamType").style.display = "";

        DWObject.Addon.Webcam.SelectSource(document.getElementById("webcamsource").options[document.getElementById("webcamsource").selectedIndex].text);

        var countMediaType = -1;
        var countResolution = -1;
        var MediaType = document.getElementById("MediaType");
        if (MediaType) {
            MediaType.options.length = 0;
            var aryMediaType = DWObject.Addon.Webcam.GetMediaType();
            countMediaType = aryMediaType.GetCount();
            var i;
            var value;
            for (i = 0; i < countMediaType; i++) {
                value = aryMediaType.Get(i);
                MediaType.options.add(new Option(value, value));
            }
        }

        var ResolutionWebcam = document.getElementById("ResolutionWebcam");
        if (ResolutionWebcam) {
            ResolutionWebcam.options.length = 0;
            var aryResolution = DWObject.Addon.Webcam.GetResolution();
            countResolution = aryResolution.GetCount();
            for (i = 0; i < countResolution; i++) {
                value = aryResolution.Get(i);
                ResolutionWebcam.options.add(new Option(value, value));
            }
        }

        if (Dynamsoft.Lib.env.bWin) {
            if (countMediaType <= 0 || countResolution <= 0) {
                appendMessage('<b>Webcam source is currently occupied by other program.</b>');
            }
        }

        DWObject.Addon.Webcam.CloseSource();
    }
    else {
        if (document.getElementById("divProductDetail"))
            document.getElementById("divProductDetail").style.display = "";

        if (document.getElementById("source"))
            DWObject.SelectSourceByIndex(document.getElementById("source").selectedIndex);
    }
}

function CloseActions(alert, window) {
    window.parent.parent.ShowAlert("success", alert, "");
alert("close actions");
    var attachmentWindow = GetDesignParent("FileTree.aspx");
    attachmentWindow.parent.location = attachmentWindow.location;

    window.parent.parent.removeWindow($(window));
}

function acquireImageByWebcam() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    DWObject.Addon.Webcam.SelectSource(document.getElementById("webcamsource").options[document.getElementById("webcamsource").selectedIndex].text);
    var valueMediaType = "";
    var MediaType = document.getElementById("MediaType");
    if (MediaType && MediaType.options.length > 0) {
        valueMediaType = MediaType.options[MediaType.selectedIndex].text;
        if (valueMediaType != "")
            if (!DWObject.Addon.Webcam.SetMediaType(valueMediaType)) {
                appendMessage('<b>Error setting MediaType value: </b>');
                appendMessage("<span style='color:#cE5E04'><b>" + DWObject.ErrorString + "</b></span><br />");
            }
    }

    var valueResolution = "";
    var ResolutionWebcam = document.getElementById("ResolutionWebcam");
    if (ResolutionWebcam && ResolutionWebcam.options.length > 0) {
        valueResolution = ResolutionWebcam.options[ResolutionWebcam.selectedIndex].text;
        if (valueResolution != "")
            DWObject.Addon.Webcam.SetResolution(valueResolution);
        var aryResolution = DWObject.Addon.Webcam.GetResolution();
        if (valueResolution != aryResolution.GetCurrent()) {
            appendMessage('<b>Error setting Resolution value: </b>');
            appendMessage("<span style='color:#cE5E04'><b>" + DWObject.ErrorString + "</b></span><br />");
        }
    }

    var showUI = document.getElementById("ShowUIForWebcam").checked;

    // optional
    var OnCaptureStart = function () {
    }
    // optional
    var OnCaptureSuccess = function () {
    }
    // optional
    var OnCaptureError = function (error, errorstr) {
        alert(errorstr);
    }
    // optional
    var OnCaptureEnd = function () {
        //Call DWObject.Addon.Webcam.CloseSource() to release webcam.
        //DWObject.Addon.Webcam.CloseSource();
        updatePageInfo();
    }

    DWObject.Addon.Webcam.CaptureImage(showUI, OnCaptureStart, OnCaptureSuccess, OnCaptureError, OnCaptureEnd);

}

function Dynamsoft_OnPostTransfer() {
    updatePageInfo();
}

function Dynamsoft_OnPostLoadfunction(path, name, type) {
    updatePageInfo();
}

function Dynamsoft_OnPostAllTransfers() {
    updatePageInfo();
    checkErrorString();
}

function Dynamsoft_OnMouseClick(index) {
    updatePageInfo();
}

function Dynamsoft_OnMouseRightClick(index) {
    // To add
}

function Dynamsoft_OnImageAreaSelected(index, left, top, right, bottom) {
    _iLeft = left;
    _iTop = top;
    _iRight = right;
    _iBottom = bottom;
}

function Dynamsoft_OnImageAreaDeselected(index) {
    _iLeft = 0;
    _iTop = 0;
    _iRight = 0;
    _iBottom = 0;
}

function Dynamsoft_OnMouseDoubleClick() {
    return;
}

function Dynamsoft_OnTopImageInTheViewChanged(index) {
    _iLeft = 0;
    _iTop = 0;
    _iRight = 0;
    _iBottom = 0;
    DWObject.CurrentImageIndexInBuffer = index;
    updatePageInfo();
}

function Dynamsoft_OnGetFilePath(bSave, count, index, path, name) {
    //    alert(path + "\\" + name);
}

function btnFirstImage_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.CurrentImageIndexInBuffer = 0;
    updatePageInfo();
}

function btnPreImage_wheel() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (DWObject.HowManyImagesInBuffer != 0)
        btnPreImage_onclick()
}

function btnNextImage_wheel() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (DWObject.HowManyImagesInBuffer != 0)
        btnNextImage_onclick()
}

function btnPreImage_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    else if (DWObject.CurrentImageIndexInBuffer == 0) {
        return;
    }
    DWObject.CurrentImageIndexInBuffer = DWObject.CurrentImageIndexInBuffer - 1;
    updatePageInfo();
}

function btnNextImage_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    else if (DWObject.CurrentImageIndexInBuffer == DWObject.HowManyImagesInBuffer - 1) {
        return;
    }
    DWObject.CurrentImageIndexInBuffer = DWObject.CurrentImageIndexInBuffer + 1;
    updatePageInfo();
}

function btnLastImage_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.CurrentImageIndexInBuffer = DWObject.HowManyImagesInBuffer - 1;
    updatePageInfo();
}

function btnRemoveCurrentImage_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.RemoveAllSelectedImages();
    if (DWObject.HowManyImagesInBuffer == 0) {
        document.getElementById("DW_TotalImage").value = DWObject.HowManyImagesInBuffer;
        document.getElementById("DW_CurrentImage").value = "";
        return;
    }
    else {
        updatePageInfo();
    }
}

function btnRemoveAllImages_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.RemoveAllImages();
    document.getElementById("DW_TotalImage").value = "0";
    document.getElementById("DW_CurrentImage").value = "";
}

function setlPreviewMode() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    var varNum = parseInt(document.getElementById("DW_PreviewMode").selectedIndex + 1);
    var btnCrop = document.getElementById("btnCrop");
    if (btnCrop) {
        var tmpstr = btnCrop.src;
        if (varNum > 1) {
            tmpstr = tmpstr.replace('Crop.', 'Crop_gray.');
            btnCrop.src = tmpstr;
            btnCrop.onclick = function () { };
        }
        else {
            tmpstr = tmpstr.replace('Crop_gray.', 'Crop.');
            btnCrop.src = tmpstr;
            btnCrop.onclick = function () { btnCrop_onclick(); };
        }
    }

    DWObject.SetViewMode(varNum, varNum);
    if (Dynamsoft.Lib.env.bMac) {
        return;
    }
    else if (document.getElementById("DW_PreviewMode").selectedIndex != 0) {
        DWObject.MouseShape = true;
    }
    else {
        DWObject.MouseShape = false;
    }
}

function btnShowImageEditor_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.ShowImageEditor();
}

function btnRotateRight_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.RotateRight(DWObject.CurrentImageIndexInBuffer);
    appendMessage('<b>Rotate right: </b>');
    if (checkErrorString()) {
        return;
    }
}

function btnRotateLeft_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.RotateLeft(DWObject.CurrentImageIndexInBuffer);
    appendMessage('<b>Rotate left: </b>');
    if (checkErrorString()) {
        return;
    }
}

function btnRotate180_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.Rotate(DWObject.CurrentImageIndexInBuffer, 180, true);
    appendMessage('<b>Rotate 180: </b>');
    if (checkErrorString()) {
        return;
    }
}

function btnMirror_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.Mirror(DWObject.CurrentImageIndexInBuffer);
    appendMessage('<b>Mirror: </b>');
    if (checkErrorString()) {
        return;
    }
}

function btnFlip_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    DWObject.Flip(DWObject.CurrentImageIndexInBuffer);
    appendMessage('<b>Flip: </b>');
    if (checkErrorString()) {
        return;
    }
}

function btnCrop_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    if (_iLeft != 0 || _iTop != 0 || _iRight != 0 || _iBottom != 0) {
        DWObject.Crop(
            DWObject.CurrentImageIndexInBuffer,
            _iLeft, _iTop, _iRight, _iBottom
        );
        _iLeft = 0;
        _iTop = 0;
        _iRight = 0;
        _iBottom = 0;
        appendMessage('<b>Crop: </b>');
        if (checkErrorString()) {
            return;
        }
        return;
    } else {
        appendMessage("<b>Crop: </b>failed. Please first select the area you'd like to crop.<br />");
    }
}

function btnChangeImageSize_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    if (!checkIfImagesInBuffer()) {
        return;
    }
    switch (document.getElementById("ImgSizeEditor").style.visibility) {
        case "visible": document.getElementById("ImgSizeEditor").style.visibility = "hidden"; break;
        case "hidden": document.getElementById("ImgSizeEditor").style.visibility = "visible"; break;
        default: break;
    }
    //document.getElementById("ImgSizeEditor").style.top = ds_gettop(document.getElementById("btnChangeImageSize")) + document.getElementById("btnChangeImageSize").offsetHeight + "px";
    //document.getElementById("ImgSizeEditor").style.left = ds_getleft(document.getElementById("btnChangeImageSize")) - 30 + "px";

    var iWidth = DWObject.GetImageWidth(DWObject.CurrentImageIndexInBuffer);
    if (iWidth != -1)
        document.getElementById("img_width").value = iWidth;
    var iHeight = DWObject.GetImageHeight(DWObject.CurrentImageIndexInBuffer);
    if (iHeight != -1)
        document.getElementById("img_height").value = iHeight;
}

function btnCancelChange_onclick() {
    document.getElementById("ImgSizeEditor").style.visibility = "hidden";
}

function btnChangeImageSizeOK_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    document.getElementById("img_height").className = "";
    document.getElementById("img_width").className = "";
    if (!re.test(document.getElementById("img_height").value)) {
        document.getElementById("img_height").className += " invalid";
        document.getElementById("img_height").focus();
        appendMessage("Please input a valid <b>height</b>.<br />");
        return;
    }
    if (!re.test(document.getElementById("img_width").value)) {
        document.getElementById("img_width").className += " invalid";
        document.getElementById("img_width").focus();
        appendMessage("Please input a valid <b>width</b>.<br />");
        return;
    }
    DWObject.ChangeImageSize(
        DWObject.CurrentImageIndexInBuffer,
        document.getElementById("img_width").value,
        document.getElementById("img_height").value,
        document.getElementById("InterpolationMethod").selectedIndex + 1
    );
    appendMessage('<b>Change Image Size: </b>');
    if (checkErrorString()) {
        document.getElementById("ImgSizeEditor").style.visibility = "hidden";
        return;
    }
}

function initCustomScan() {
    var ObjString = "";

    if (Dynamsoft.Lib.env.bWin)
        ObjString += "<ul id='divWebcamType' style='height:75px; background:#f0f0f0;'>";
    else
        ObjString += "<ul id='divWebcamType' style='height:20px; background:#f0f0f0;'>";
    ObjString += "<li style='padding-left:12px;'>";
    ObjString += "<input type='checkbox' id='ShowUIForWebcam' /><label for = 'ShowUIForWebcam'>Show UI&nbsp;</label></li>";
    if (Dynamsoft.Lib.env.bWin) {
        ObjString += "<li style='padding-left:15px;'>";
        ObjString += "<label for='MediaType'>Media Type:<select size='1' id='MediaType'><option value = ''></option></select></label></li>";
        ObjString += "<li style='padding-left:15px;'>";
        ObjString += "<label for='Resolution'>Resolution:&nbsp;<select size='1' id='ResolutionWebcam'><option value = ''></option></select></label></li>";
    }
    ObjString += "</ul>";

    if (document.getElementById("divWebcamDetail"))
        document.getElementById("divWebcamDetail").innerHTML = ObjString;

    ObjString = "";
    //ObjString += "<ul id='divTwainType'> ";
    ObjString += "<li><input type='checkbox' id='ShowUI' /><label id='lblShowUI' for='ShowUI'>" + resources_ShowUI + "</label></li>";
    ObjString += "<li><input type='checkbox' id='ADF' /><label for='ADF'>" + resources_AutoFeeder + "</label></li>";
    ObjString += "<li><input type='checkbox' id='Duplex'/><label for='Duplex'>" + resources_Duplex + "</label></li>";



    ObjString += "<li><img class='icon' src='apps/ctsc/templates/Templates/Resources/reference/imgs/RelatedIcon.png' title='" + resources_PixelType + "' /><span class='PropertyTitle'>" + resources_PixelType + "</span></li>";
    ObjString += "<li><input type='radio' id='BW' name='PixelType'/><label for='BW'>" + resources_BW + "</label></li>";
    ObjString += "<li><input type='radio' id='Gray' name='PixelType'/><label for='Gray'>" + resources_Gray + "</label></li>";
    ObjString += "<li><input type='radio' id='RGB' name='PixelType'/><label for='RGB'>" + resources_Color + "</label></li>";
    ObjString += "<li><img class='icon' src='apps/ctsc/templates/Templates/Resources/reference/imgs/RelatedIcon.png' title='" + resources_Resolution + "' /><label class='PropertyTitle' for='Resolution'>" + resources_Resolution + "</label><select size='1' id='Resolution'><option value = ''></option></select></li>";
    //ObjString += "</ul>";

    if (document.getElementById("divProductDetail"))
        $("#divProductDetail").append(ObjString);
    //document.getElementById("divProductDetail").innerHTML = ObjString;

    var vResolution = document.getElementById("Resolution");
    if (vResolution) {
        vResolution.options.length = 0;
        vResolution.options.add(new Option("100", 100));
        vResolution.options.add(new Option("150", 150));
        vResolution.options.add(new Option("200", 200));
        vResolution.options.add(new Option("300", 300));

        vResolution.options[3].selected = true;
    }

}

function initiateInputs(bWebcam) {

    var allinputs = document.getElementsByTagName("input");
    for (var i = 0; i < allinputs.length; i++) {
        if (allinputs[i].type == "checkbox") {
            allinputs[i].checked = false;
        }
        else if (allinputs[i].type == "text") {
            allinputs[i].value = "";
        }
    }

    if (!bWebcam) {
        if (Dynamsoft.Lib.env.bIE == true && Dynamsoft.Lib.env.bWin64 == true) {
            document.getElementById("samplesource64bit").style.display = "inline";
            document.getElementById("samplesource32bit").style.display = "none";
        }
    }
    else {
        document.getElementById("samplesource64bit").style.display = "none";
        document.getElementById("samplesource32bit").style.display = "none";
    }
}

function initDllForChangeImageSize() {

    var vInterpolationMethod = document.getElementById("InterpolationMethod");
    vInterpolationMethod.options.length = 0;
    vInterpolationMethod.options.add(new Option("NearestNeighbor", 1));
    vInterpolationMethod.options.add(new Option("Bilinear", 2));
    vInterpolationMethod.options.add(new Option("Bicubic", 3));

}

function setDefaultValue() {
    var rgb = document.getElementById("RGB");
    if (rgb)
    	rgb.checked = true;

    var varImgTypejpeg2 = document.getElementById("imgTypejpeg2");
    if (varImgTypejpeg2)
        varImgTypejpeg2.checked = true;
    var varImgTypejpeg = document.getElementById("imgTypejpeg");
    if (varImgTypejpeg)
        varImgTypejpeg.checked = true;

    var _strDefaultSaveImageName = "WebTWAINImage";
    var _txtFileNameforSave = document.getElementById("txt_fileNameforSave");
    if (_txtFileNameforSave)
        _txtFileNameforSave.value = _strDefaultSaveImageName;

    var _txtFileName = document.getElementById("txt_fileName");
    if (_txtFileName)
        _txtFileName.value = _strDefaultSaveImageName;

    var _chkMultiPageTIFF_save = document.getElementById("MultiPageTIFF_save");
    if (_chkMultiPageTIFF_save)
        _chkMultiPageTIFF_save.disabled = true;
    var _chkMultiPagePDF_save = document.getElementById("MultiPagePDF_save");
    if (_chkMultiPagePDF_save)
        _chkMultiPagePDF_save.disabled = true;
    var _chkMultiPageTIFF = document.getElementById("MultiPageTIFF");
    if (_chkMultiPageTIFF)
        _chkMultiPageTIFF.disabled = true;
    var _chkMultiPagePDF = document.getElementById("MultiPagePDF");
    if (_chkMultiPagePDF)
        _chkMultiPagePDF.disabled = true;
}

function Dynamsoft_OnReady() {
    //if (!ValidateWebTwainExist()) {
    //    return;
    //}
    var liNoScanner = document.getElementById("pNoScanner");
    // If the ErrorCode is 0, it means everything is fine for the control. It is fully loaded.
    DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    if (DWObject) {
        if (DWObject.ErrorCode == 0) {
            DWObject.LogLevel = 0;
            DWObject.IfAllowLocalCache = true;
            //DWObject.ImageCaptureDriverType = 3;

            var twainsource = document.getElementById("source");
            var webcamsource = document.getElementById("webcamsource");
            if (!twainsource && !webcamsource)
                return;

            if (webcamsource) {
                DWObject.Addon.Webcam.Download("http://www.dynamsoft.com/Demo/DWT/Resources/addon/Webcam.zip");

            }

            var vCount = DWObject.SourceCount;

            // If source list need to be displayed, fill in the source items.
            if (vCount == 0) {
                if (liNoScanner) {
                    if (Dynamsoft.Lib.env.bWin) {

                        liNoScanner.style.display = "block";
                        liNoScanner.style.textAlign = "center";
                    }
                    else
                        liNoScanner.style.display = "none";
                }
            }

            var vWebcamCount = 0;
            if (webcamsource) {
                var arySource = DWObject.Addon.Webcam.GetSourceList();
                vWebcamCount = arySource.length;
                for (var i = 0; i < vWebcamCount; i++)
                    webcamsource.options.add(new Option(arySource[i], i)); // Get Webcam Source names and put them in a drop-down box

                //               webcamsource.options[0].selected = true; 
            }

            if (twainsource) {
                twainsource.options.length = 0;
                for (var i = 0; i < vCount; i++) {
                    twainsource.options.add(new Option(DWObject.GetSourceNameItems(i), i));
                }
            }

            if (vCount > 0) {
                source_onchange(false);
            }

            if (vWebcamCount > 0) {
                source_onchange(true);
            }

            if (Dynamsoft.Lib.env.bWin)
                DWObject.MouseShape = false;

            var btnScan = document.getElementById("btnScan");
            if (btnScan) {
                if (vCount == 0)
                    document.getElementById("btnScan").disabled = true;
                else {
                    document.getElementById("btnScan").disabled = false;
                    document.getElementById("btnScan").style.color = "#FE8E14";
                }
            }

            var btnWebcam = document.getElementById("btnWebcam");
            if (btnWebcam) {
                if (vWebcamCount == 0)
                    document.getElementById("btnWebcam").disabled = true;
                else {
                    document.getElementById("btnWebcam").disabled = false;
                    document.getElementById("btnWebcam").style.color = "#FE8E14";
                }
            }

            if (!Dynamsoft.Lib.env.bWin && DWObject.ImageCaptureDriverType != 0) {
                if (document.getElementById("lblShowUI"))
                    document.getElementById("lblShowUI").style.display = "none";
                if (document.getElementById("ShowUI"))
                    document.getElementById("ShowUI").style.display = "none";
            }
            else {
                if (document.getElementById("lblShowUI"))
                    document.getElementById("lblShowUI").style.display = "";
                if (document.getElementById("ShowUI"))
                    document.getElementById("ShowUI").style.display = "";
            }

            initDllForChangeImageSize();
            setDefaultValue();

            if (document.getElementById("ddl_barcodeFormat")) {
                for (var index = 0; index < BarcodeInfo.length; index++)
                    document.getElementById("ddl_barcodeFormat").options.add(new Option(BarcodeInfo[index].desc, index));
                document.getElementById("ddl_barcodeFormat").selectedIndex = 0;
            }


            re = /^\d+$/;
            strre = /^[\s\w]+$/;
            refloat = /^\d+\.*\d*$/i;

            _iLeft = 0;
            _iTop = 0;
            _iRight = 0;
            _iBottom = 0;

            for (var i = 0; i < document.links.length; i++) {
                if (document.links[i].className == "ShowtblLoadImage") {
                    document.links[i].onclick = showtblLoadImage_onclick;
                }
                if (document.links[i].className == "ClosetblLoadImage") {
                    document.links[i].onclick = closetblLoadImage_onclick;
                }
            }
            if (vCount == 0) {
                if (Dynamsoft.Lib.env.bWin) {
                    if (document.getElementById("aNoScanner")) {
                        document.getElementById("aNoScanner").style.color = "Red";
                        document.getElementById("aNoScanner").innerHTML = "<b>" + resources_NoTwainDriversDetected + "<b/>";
                        if (document.getElementById("div_ScanImage").style.display == "")
                            showtblLoadImage_onclick();
                    }
                    if (document.getElementById("Resolution"))
                        document.getElementById("Resolution").style.display = "none";

                }

            }
            else {
                var divBlank = document.getElementById("divBlank");
                if (divBlank)
                    divBlank.style.display = "none";
            }

            updatePageInfo();
            ua = (navigator.userAgent.toLowerCase());
            if (!ua.indexOf("msie 6.0")) {
                ShowSiteTour();
            }

            DWObject.RegisterEvent("OnPostTransfer", Dynamsoft_OnPostTransfer);
            DWObject.RegisterEvent("OnPostLoad", Dynamsoft_OnPostLoadfunction);
            DWObject.RegisterEvent("OnPostAllTransfers", Dynamsoft_OnPostAllTransfers);
            DWObject.RegisterEvent("OnMouseClick", Dynamsoft_OnMouseClick);
            DWObject.RegisterEvent("OnImageAreaSelected", Dynamsoft_OnImageAreaSelected);
            DWObject.RegisterEvent("OnImageAreaDeSelected", Dynamsoft_OnImageAreaDeselected);
            DWObject.RegisterEvent("OnTopImageInTheViewChanged", Dynamsoft_OnTopImageInTheViewChanged);
            DWObject.RegisterEvent("OnGetFilePath", Dynamsoft_OnGetFilePath);


        }
    }
}

function showtblLoadImage_onclick() {
    switch (document.getElementById("tblLoadImage").style.visibility) {
        case "hidden": document.getElementById("tblLoadImage").style.visibility = "visible";
            document.getElementById("Resolution").style.visibility = "hidden";
            break;
        case "visible":
            document.getElementById("tblLoadImage").style.visibility = "hidden";
            document.getElementById("Resolution").style.visibility = "visible";
            break;
        default: break;
    }
    if (document.getElementById("pNoScanner")) {
        document.getElementById("tblLoadImage").style.top = ds_gettop(document.getElementById("pNoScanner")) + pNoScanner.offsetHeight + "px";
        document.getElementById("tblLoadImage").style.left = ds_getleft(document.getElementById("pNoScanner")) + 0 + "px";
    }
    return false;
}

function closetblLoadImage_onclick() {
    document.getElementById("tblLoadImage").style.visibility = "hidden";
    document.getElementById("Resolution").style.visibility = "visible";
    return false;
}

function updatePageInfo() {
    if (!ValidateWebTwainExist()) {
        return;
    }
    document.getElementById("DW_TotalImage").value = DWObject.HowManyImagesInBuffer;
    document.getElementById("DW_CurrentImage").value = DWObject.CurrentImageIndexInBuffer + 1;
}

function appendMessage(strMessage) {
    _strTempStr += strMessage;
    var _divMessageContainer = document.getElementById("DWTemessage");
    if (_divMessageContainer) {
        _divMessageContainer.innerHTML = _strTempStr;
        _divMessageContainer.scrollTop = _divMessageContainer.scrollHeight;
    }
}

function checkIfImagesInBuffer() {

    if (DWObject.HowManyImagesInBuffer == 0) {
        Alert(resources_NoImageInBuffer);
        return false;
    }
    else
        return true;
}

function checkErrorString() {
    return checkErrorStringWithErrorCode(DWObject.ErrorCode, DWObject.ErrorString);
}

function checkErrorStringWithErrorCode(errorCode, errorString, responseString) {
    if (errorCode == 0) {
        appendMessage("<span style='color:#cE5E04'><b>" + errorString + "</b></span><br />");

        return true;
    }
    if (errorCode == -2115) //Cancel file dialog
        return true;
    else {
        if (errorCode == -2003) {
            var ErrorMessageWin = window.open("", "ErrorMessage", "height=500,width=750,top=0,left=0,toolbar=no,menubar=no,scrollbars=no, resizable=no,location=no, status=no");
            ErrorMessageWin.document.writeln(responseString); //DWObject.HTTPPostResponseString);
        }
        appendMessage("<span style='color:#cE5E04'><b>" + errorString + "</b></span><br />");
        return false;
    }
}

function ds_getleft(el) {
    var tmp = el.offsetLeft;
    el = el.offsetParent
    while (el) {
        tmp += el.offsetLeft;
        el = el.offsetParent;
    }
    return tmp;
}

function ds_gettop(el) {
    var tmp = el.offsetTop;
    el = el.offsetParent
    while (el) {
        tmp += el.offsetTop;
        el = el.offsetParent;
    }
    return tmp;
}

function Over_Out_DemoImage(obj, url) {
    obj.src = url;
}

window.onload = function () {
    document.onscroll = MouseScroll;
};

function MouseScroll(evt) {
    var mousewheelevt = (/Firefox/i.test(navigator.userAgent)) ? "DOMMouseScroll" : "mousewheel";
    if (document.attachEvent)
        document.attachEvent("on" + mousewheelevt, NavigateImages);
    else if (document.addEventListener);
    document.addEventListener(mousewheelevt, NavigateImages, false)
}

function NavigateImages(e) {
    evt = window.event || e;
    var delta = evt.detail ? evt.detail * (-120) : evt.wheelDelta;
    if (delta < 0)
        btnNextImage_wheel();
    else if (delta > 0)
        btnPreImage_wheel();
}

function stopWheel(evt) {
    if (!evt) { /* IE7, IE8, Chrome, Safari */
        evt = window.event;
    }
    if (evt.preventDefault) { /* Chrome, Safari, Firefox */
        var ret = evt.preventDefault();
    }
    evt.returnValue = false; /* IE7, IE8 */
}

function initMessageBox(bNeebBack) {
    var objString = "";

    // The container for navigator, view mode and remove button
    //objString += "<div class='BottomScanMenuContainer'>";
    //objString += "<div class='PagingContainer'>";
    //objString += "<div id='DW_btnFirstImage' onclick='btnFirstImage_onclick()'><img src='apps/ctsc/templates/Templates/Resources/reference/imgs/FirstImage.png' /></div>";
    //objString += "<div id='DW_btnPreImage' onclick='btnPreImage_onclick()'><img src='apps/ctsc/templates/Templates/Resources/reference/imgs/Previous.png' /></div>";
    //objString += "<input type='text' size='2' id='DW_CurrentImage' readonly='readonly'/>/";
    //objString += "<input type='text' size='2' id='DW_TotalImage' readonly='readonly'/>&nbsp;&nbsp;";
    //objString += "<div id='DW_btnNextImage' onclick='btnNextImage_onclick()'><img src='apps/ctsc/templates/Templates/Resources/reference/imgs/Next.png' /></div>";
    //objString += "<div id='DW_btnLastImage' onclick='btnLastImage_onclick()'><img src='apps/ctsc/templates/Templates/Resources/reference/imgs/LastImage.png' /></div></div>";

    //objString += "<div class='PreviewModeContainer SeparatorBorder'>Preview Mode";
    //objString += "<select size='1' id='DW_PreviewMode' onchange ='setlPreviewMode();'>";
    //objString += "    <option value='0'>1X1</option>";
    //objString += "</select></div>";
    //objString += "</div>";

  /*  objString += "<div class='inbox_Menu' id='tb_Actions'>";
    objString += "<ul class='site-toolbar'>";
    objString += "<li><a onclick='btnFirstImage_onclick()'>";
    objString += "<img class='icon' src='apps/ctsc/templates/Templates/Resources/reference/imgs/Last.svg' style='transform: scaleX(-1);' title='" + resources_FirstImage + "' /></a>";
    objString += "<a onclick='btnPreImage_onclick()'>";
    objString += "<img class='icon' src='apps/ctsc/templates/Templates/Resources/reference/imgs/Next.svg' style='transform: scaleX(-1);' title='" + resources_Previous + "' /></a>";
    objString += "<a><input type='text' size='2' id='DW_CurrentImage' readonly='readonly'/> / <input type='text' size='2' id='DW_TotalImage' readonly='readonly'/></a>";
    objString += "<a onclick='btnNextImage_onclick'>";
    objString += "<img class='icon' src='apps/ctsc/templates/Templates/Resources/reference/imgs/Next.svg' title='" + resources_Next + "' /></a>";
    objString += "<a onclick='btnLastImage_onclick()'>";
    objString += "<img class='icon' src='apps/ctsc/templates/Templates/Resources/reference/imgs/Last.svg' title='" + resources_LastImage + "' />";
    objString += "</a></li>";

    objString += "<li><a>";
    objString += "<span>" + resources_PreviewMode + "</span>";
    objString += "<select size='1' id='DW_PreviewMode' onchange ='setlPreviewMode();'></select>";
    objString += "</a></li>";
    objString += "</ul></div>";

    $("#container").append(objString);
    //var DWTemessageContainer = document.getElementById("container");
    //DWTemessageContainer.innerHTML = objString;

    // Fill the init data for preview mode selection
    var varPreviewMode = document.getElementById("DW_PreviewMode");
    varPreviewMode.options.length = 0;
    varPreviewMode.options.add(new Option("1X1", 0));
    varPreviewMode.options.add(new Option("2X2", 1));
    varPreviewMode.options.add(new Option("3X3", 2));
    varPreviewMode.options.add(new Option("4X4", 3));
    varPreviewMode.options.add(new Option("5X5", 4));
    varPreviewMode.selectedIndex = 1;*/

    objString += "<div class='inbox_Menu' id='tb_Actions'>";
    objString += "<ul class='site-toolbar'>";
    objString += "<li><a onclick='btnFirstImage_onclick()'>";
    objString += "<i class='icon first' title='" + resources_FirstImage + "'></i></a>";
    objString += "<a onclick='btnPreImage_onclick()'>";
    objString += "<i class='icon previous' title='" + resources_Previous + "'></i></a>";
    objString += "<a><input type='text' size='2' id='DW_CurrentImage' readonly='readonly'/> / <input type='text' size='2' id='DW_TotalImage' readonly='readonly'/></a>";
    objString += "<a onclick='btnNextImage_onclick()'>";
    objString += "<i class='icon next' title='" + resources_Next + "'></i></a>";
    objString += "<a onclick='btnLastImage_onclick()'>";
    objString += "<i class='icon last' title='" + resources_LastImage + "'></i></a>";
    objString += "</a></li>";

    objString += "<li><a>";
    objString += "<span class='previewScanClass'>" + resources_PreviewMode + "</span>";
    objString += "<select size='1' id='DW_PreviewMode' onchange ='setlPreviewMode();'></select>";
    objString += "</a></li>";
    objString += "</ul></div>";

    $("#container").append(objString);
    //var DWTemessageContainer = document.getElementById("container");
    //DWTemessageContainer.innerHTML = objString;

    // Fill the init data for preview mode selection
    var varPreviewMode = document.getElementById("DW_PreviewMode");
    varPreviewMode.options.length = 0;
    varPreviewMode.options.add(new Option("1X1", 0));
    varPreviewMode.options.add(new Option("2X2", 1));
    varPreviewMode.options.add(new Option("3X3", 2));
    varPreviewMode.options.add(new Option("4X4", 3));
    varPreviewMode.options.add(new Option("5X5", 4));
    varPreviewMode.selectedIndex = 0;

}