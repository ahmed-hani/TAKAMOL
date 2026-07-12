var lang = "ar";
var dirtip = (lang == "ar" ? 'left' : 'right');
  	
$(document).ready(function () {

	$('.scanner_tooltip').tooltip({placement : dirtip});
	// for select2 > file type & file folder
	fillAttachmentTypes();
	fillAttachmentStructures("attachmentStructureList", "attachmentStructureDiv");

	$(".scanner_setting_btn").on("click", function(e) {
		e.preventDefault();
		$(".scanner_setting").toggleClass("scanner_setting_open");
	});
	
	
	$(".select2_normal").select2({
        theme: 'bootstrap4',
        language: 'ar'
    });
	
});

var _iLeft, _iTop, _iRight, _iBottom;
var DWObject;
var _strTempStr = "";
var newAttachSeq = "";
var fullAttachName = "";

function UploadScan() {
	
    // check primary files
	var allow = "";
	$.ajax({
		url: 'WorkspaceServlet?C=getdocumentmetadata&documentId=' + $("#DocumentIdHidden").val(),
		type: "POST",
		async: false,
		dataType: 'json',
	    success: function (result) {
	    	
	    	var createdByDept = result.TYPE == 'Incoming' ? result.TARGET : result.SOURCE;
	    	if(createdByDept == $("#currentDeptId").val())
	    	{
	    		allow = "yes";
			}
			else
			{
				allow = "no";
			}
	    }
	})
	
    if (!ValidateWebTwainExist()) {
        return;
    }
    
    if (!checkIfImagesInBuffer()) {
        return;
    }
    
    if($('#attachmentStructureList').val() == "0"){
    	alert(resources_InsertServiceType);
    	return;
    }
    
    // only one file in primary folder !!!
    if( allow == "no" && $('#attachmentStructureList').val() == 1 ){
    	Swal.fire({
			title: new_corr_warning,
			text: new_corr_cnt_upload_m,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
    	return;
    }
    
    if ($('#FileIdHidden').val() != '') {
        ConfirmScanUpload('');
    } else {
		var folderId = GetQueryString('folderId');
		
		var doclId = GetQueryString("DocumentId");
		//generateAttachSeq(doclId);
		ConfirmScanUpload('');
		return;
    }
}


function fillAttachmentStructures(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	
	$.ajax({
	    type: "POST",
	    url: "Correspondence?C=getattachmentstructures",
	    async: false,
	    dataType: 'json',
	    success: function (result) {
	    	var structures = [];
			for (var i = 0; i < result.length; i++) {
				var structure = result[i].TextAr;
				
				structures.push({ id: result[i].Value, text: structure });
			}
			
			// console.log(result);
			
			var controlObj = {
				"Type": "list",
				"DBName": "CTS",
				"TableName": "CTS_ATTACHMENT_STRUCT",
				"IdField": "DKEY",
				"TextField": "FOLDER_NAME",
				"values": structures
			}

			var values = controlObj.values != null ? controlObj.values : [];
			var add = new LinkControl(window,document);
			add.setCtrlType(controlObj.Type);
			add.setLinkType(controlObj.Type);
			if(values) {
				add.setValues(jsonArrayToHashmap(values));
			}
			add.setName(fieldId);
			add.setParent($("#" + parentId));
			add.setIsMand("true");
			add.setDBName(controlObj.DBName);
			add.setTableName(controlObj.TableName);
			add.setSrcFields(controlObj.IdField);
			add.setReturnField(controlObj.TextField);
			add.initiate();
	    }
	});
}

function fillAttachmentTypes() {
	
	if($('#attachment_type').length != 0)
		return;
	
	$.ajax({
	    type: "POST",
	    url: "Correspondence?C=getattachmenttypes",
	    async: false,
	    dataType: 'json',
	    success: function (result) {
	    	var types = [];
			for (var i = 0; i < result.length; i++) {
				types.push({ id: result[i].Value, text: result[i].Text });
			}
			
			var controlObj = {
				"Type": "list",
				"values": types
			}

			var values = controlObj.values != null ? controlObj.values : [];
			var add = new LinkControl(window,document);
			add.setCtrlType(controlObj.Type);
			add.setLinkType(controlObj.Type);
			if(values) {
				add.setValues(jsonArrayToHashmap(values));
			}
			add.setName("attachment_type");
			add.setParent($("#attachmentTypesDiv"));
			add.setIsMand("true");
			add.initiate();
		    }
	});
	
}

function generateAttachSeq(folderId) {
	var url = document.getElementById("ActionsUrlHidden").value
			+ "generateattachmentserial" + "&folderId=" + folderId;
	$.ajax({
		url : url,
		cache : false,
		async : false,
		success : function(result) {
			newAttachSeq = result.newSeq;
			fullAttachName = result.fullFileName;

		}
	});
}

function ConfirmScanUpload(fileName) {
    if (!ValidateWebTwainExist()) {
        return;
    }

    $('.full_loading').addClass('sk-loading');
    
    var strHTTPServer = location.hostname;
   
    var _strPort = location.port == "" ? 80 : location.port;

    if(location.protocol != "http:") {
		 DWObject.IfSSL = true;
        _strPort = location.port == "" ? 443 : location.port;
    }
    
    var uploadfilename = 'Image.pdf';
    DWObject.HTTPPort = _strPort;
    
    if (fileName != '' && fileName != null) {
        uploadfilename = fileName + '.pdf';
    }
    
    var OnSuccess = function (httpResponse) {
    	if ($('#DocumentIdHidden').val() == '') {
            var documentId = DWObject.HTTPPostResponseString.replace('</body>', '').replace('</html>', '').replace('</head>', '').replace('<body>', '').replace('<html>', '').replace('<head>', '');
            var redirectUrl = showPage + 'Templates/DocumentMainPage.html&DocumentId=' + documentId + '&NodeId='+$('#NodeId').val()+'&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + '&StatusId=46&RefreshTree=true)';
            window.parent.location.href = redirectUrl;
        } else {
        	$(window.parent.document).find('#scannerModal .close').click();
        	window.parent.refreshAttachments();
        	window.parent.loadLatestAttachment();
        }
    	$('.full_loading').removeClass('sk-loading');
    };

    var OnFailure = function (errorCode, errorString, httpResponse) {
    	var obj = JSON.parse(httpResponse);
    	
    	var CreateFromFile = obj.CreateFromFile;
    	var transferId = obj.TransferId;
        var documentId = obj.documentID;

        var folderView = obj.FolderView;

        if (CreateFromFile!=undefined || transferId!=undefined) {

        	if (CreateFromFile == 'true') {
                var redirectUrl = showPage + 'Templates/DocumentMainPage.html&UseFM=yes&TransferId='+transferId+'&DocumentId=' + documentId + '&NodeId='+$('#NodeId').val()+'&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + '&StatusId=Created&RefreshTree=true)' + '&ViewMode=false';

                redirectUrl = redirectUrl + '&FolderView='+folderView;
                window.parent.location.href = redirectUrl;
            } else {
            	var uploadedAttachmentId=obj.uploadedAttachmentId;	
            	$(window.parent.document).find('#scannerModal .close').click();
            	window.parent.ManageAttachmentDetails(uploadedAttachmentId);
            }
        } else {
            alert(resources_UploadFailed);
        }
        $('.full_loading').removeClass('sk-loading');
    };
    
    var CurrentPathName = unescape(location.pathname); // get current PathName in plain ASCII	
    var CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1);
    var url= CurrentPath+document.getElementById("ActionsUrlHidden").value + 'Upload&token=' + document.getElementById("TokenHidden").value +'&nodeId='+$('#NodeId').val()+'&folderId=' + $('#attachmentStructureList').val() + "S" + '&documentId=' + $('#DocumentIdHidden').val()+'&documentCategory=' + $('#DocumentCatgeoryHidden').val()+'&servicetype=' + $('#attachment_type').val() + '&TransferId=' + $("#TransferIdHidden").val() + '&scan=true';
    DWObject.HTTPUploadAllThroughPostAsPDF(strHTTPServer, url, uploadfilename, OnSuccess, OnFailure);
}

function pageonload() {
    initMessageBox(false);
    initCustomScan();
    initiateInputs();
}

function ValidateWebTwainExist() {
    if (typeof DWObject == "undefined") {
        alert(resources_InstallWebTwain);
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
    
    $('.scanner_data').removeClass('no_scanner');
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

    DWObject.SetViewMode(varNum , varNum-1);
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
    $('#ImgSizeEditor').modal();

    var iWidth = DWObject.GetImageWidth(DWObject.CurrentImageIndexInBuffer);
    if (iWidth != -1)
        document.getElementById("img_width").value = iWidth;
    var iHeight = DWObject.GetImageHeight(DWObject.CurrentImageIndexInBuffer);
    if (iHeight != -1)
        document.getElementById("img_height").value = iHeight;
}

function btnCancelChange_onclick() {
	$('#ImgSizeEditor').modal('hide');
}

function btnChangeImageSizeOK_onclick() {
    if (!ValidateWebTwainExist()) {
        return;
    }

    if (!re.test(document.getElementById("img_height").value)) {
    	// error
    }
    if (!re.test(document.getElementById("img_width").value)) {
		// error
    }
    DWObject.ChangeImageSize(
        DWObject.CurrentImageIndexInBuffer,
        document.getElementById("img_width").value,
        document.getElementById("img_height").value,
        document.getElementById("InterpolationMethod").selectedIndex + 1
    );
    appendMessage('<b>Change Image Size: </b>');
    if (checkErrorString()) {
    	$('#ImgSizeEditor').modal('hide');
        return;
    }
}

function initCustomScan() {

    if (document.getElementById("divCheckbox")){
    	$("#ShowUI_label").html(resources_ShowUI);
    	$("#ADF_label").html(resources_AutoFeeder);
    	$("#Duplex_label").html(resources_Duplex);
    }
    
    if (document.getElementById("divRadio")){
    	$("#PixelType_label").html(resources_PixelType);
    	$("#BW_label").html(resources_BW);
    	$("#Gray_label").html(resources_Gray);
    	$("#RGB_label").html(resources_Color);
    }
    
    $("#Resolution_label").html(resources_Resolution);
    var vResolution = document.getElementById("Resolution");
    if (vResolution) {
        vResolution.options.length = 0;
        vResolution.options.add(new Option("100", 100));
        vResolution.options.add(new Option("150", 150));
        vResolution.options.add(new Option("200", 200));
        vResolution.options.add(new Option("300", 300));

        vResolution.options[1].selected = true;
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
    var vGray = document.getElementById("RGB");
    if (vGray)
        vGray.checked = true;
    
    var vADF = document.getElementById("ADF");
    if (vADF)
    {
    	vADF.checked = false;
    }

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
            	$("#source_label").html(resources_SelectSource);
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
            	//
            }
            else {
            	//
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
    var _divMessageContainer = document.getElementById("DWTemessageContainer");
    if (_divMessageContainer) {
        _divMessageContainer.innerHTML = _strTempStr;
        _divMessageContainer.scrollTop = _divMessageContainer.scrollHeight;
    }
}

function checkIfImagesInBuffer() {

    if (DWObject.HowManyImagesInBuffer == 0) {
    	Swal.fire({
			title: new_corr_warning,
			text: resources_NoImageInBuffer,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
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
    objString += "<div class='ScannerNavigation'>";
    objString += "<a onclick='btnFirstImage_onclick()'><i class='fa fa-forward scanner_tooltip2' title='" + resources_FirstImage + "'></i></a>";
    objString += "<a onclick='btnPreImage_onclick()'>"+ resources_Previous + "</a>";
    objString += "<input type='text' size='2' id='DW_CurrentImage' readonly='readonly'/> / <input type='text' size='2' id='DW_TotalImage' readonly='readonly'/>";
    objString += "<a onclick='btnNextImage_onclick()'>" + resources_Next + "</a>";
    objString += "<a onclick='btnLastImage_onclick()'><i class='fa fa-backward scanner_tooltip2' title='" + resources_LastImage + "'></i></a>";
    objString += "</div>";
//  
    objString += "<div class='ScannerPreviewMode scanner_tooltip2' title='" + resources_PreviewMode + "' >";
    objString += "<select size='1' id='DW_PreviewMode' name='DW_PreviewMode' class='select2_normal' onchange ='setlPreviewMode();'></select>";
    objString += "</div>";
//    
  	
    $("#scanner_nav_controles").append(objString);
    $('.scanner_tooltip2').tooltip();
	$(".select2_normal").select2({
        theme: 'bootstrap4',
        language: 'ar'
    });

    // Fill the initial data for preview mode selection
    var varPreviewMode = document.getElementById("DW_PreviewMode");
    varPreviewMode.options.length = 0;
    varPreviewMode.options.add(new Option("1X1", 0));
    varPreviewMode.options.add(new Option("2X1", 1));
    varPreviewMode.options.add(new Option("3X2", 2));
    varPreviewMode.options.add(new Option("4X3", 3));
    varPreviewMode.options.add(new Option("5X4", 4));
    varPreviewMode.selectedIndex = 2;

}
