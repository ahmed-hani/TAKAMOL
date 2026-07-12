function ScanImages() {
    //var DWObject = gWebTwain.getInstance();
    if (DWObject.SelectSource()) {
		DWObject.CloseSource();
        DWObject.OpenSource();
        DWObject.IfFeederEnabled = $("#AdfEnabledCheckBox").prop('checked');
        //DWObject.IfAutoFeed = false;
        DWObject.IfShowUI = $("#ShowUICheckBox").prop('checked');
        //DWObject.XferCount = -1;
        //DWObject.IfAllowLocalCache = true;
        //DWObject.BufferMemoryLimit = 0;
        DWObject.IfDuplexEnabled = $("#ScanBothSidesCheckBox").prop('checked');
        DWObject.PixelType = 1; // Scan pages in Grey 
        DWObject.Resolution = $("#ResolutionDropDown").val();
        DWObject.SetViewMode(1, 6);
        if ($("#BlackWhiteRadioButton").prop('checked') == true) {
            DWObject.PixelType = 0;
        }
        if ($("#GrayRadioButton").prop('checked') == true) {
            DWObject.PixelType = 1;
        }
        if ($("#RgbRadioButton").prop('checked') == true) {
            DWObject.PixelType = 2;
        }
        //DWObject.PageSize = 1;
        DWObject.IfDisableSourceAfterAcquire = true;
        DWObject.AcquireImage(function(){updateTotalNumber(DWObject.HowManyImagesInBuffer);},function(){updateTotalNumber(DWObject.HowManyImagesInBuffer);});
        //alert(DWObject.HowManyImagesInBuffer);
		//$("#totalNumber").html(DWObject.HowManyImagesInBuffer);
    }
}

function updateTotalNumber(number)
{
	//alert('here');
	$("#totalNumber").html(number);
}

function ScanImageSeperator() {
    var DWObject = gWebTwainSeperator.getInstance();
    if (DWObject.SelectSource()) {
        DWObject.OpenSource();
        DWObject.IfFeederEnabled = $("#AdfEnabledCheckBox").prop('checked');
        DWObject.IfAutoFeed = false;
        DWObject.IfShowUI = $("#ShowUICheckBox").prop('checked');
        DWObject.XferCount = -1;
        DWObject.IfDuplexEnabled = $("#ScanBothSidesCheckBox").prop('checked');
        DWObject.PixelType = 1; // Scan pages in Grey 
        DWObject.Resolution = $("#ResolutionDropDown").val();
        DWObject.SetViewMode(2, 2);
        if ($("#BlackWhiteRadioButton").prop('checked') == true) {
            DWObject.PixelType = 0;
        }
        if ($("#GrayRadioButton").prop('checked') == true) {
            DWObject.PixelType = 1;
        }
        if ($("#RgbRadioButton").prop('checked') == true) {
            DWObject.PixelType = 2;
        }
        DWObject.PageSize = 1;
        DWObject.IfDisableSourceAfterAcquire = true;
        DWObject.AcquireImage();
    }
}

function DeleteAllFiles() {
    if (CheckIfImagesInBuffer()) {
        //var DWObject = gWebTwain.getInstance();
        DWObject.RemoveAllImages();
        UpdateImage(true);
		updateLargeViewer();
    }
    else {
      //  window.parent.alertMessage(resources_Warning, resources_NoImagesInBuffer, resources_Ok);
        //alert("No Images in buffer!");
        alert(resources_NoImagesInBuffer);
    }
}

function DeleteSelectedFile() {
   // var DWObject = gWebTwain.getInstance();
    if (DWObject.CurrentImageIndexInBuffer != -1) {
        DWObject.RemoveImage(DWObject.CurrentImageIndexInBuffer);
        UpdateImage(true);
		updateLargeViewer();
    }
    else {
        //window.parent.alertMessage(resources_Warning, resources_No_File_Selected, resources_Ok);
        alert(resources_NoFilesSelected);
    }
}

function CheckIfImagesInBuffer() {
  //  var DWObject = gWebTwain.getInstance();
    return DWObject.HowManyImagesInBuffer != 0;
}

function CheckIfSeperatorInBuffer() {
    var DWObject = gWebTwainSeperator.getInstance();
    return DWObject.HowManyImagesInBuffer != 0;
}

function UpdateImage(flag) {
    if (CheckIfImagesInBuffer) {
     //   var DWObject = gWebTwain.getInstance();
        DWObject.CopyToClipboard(DWObject.CurrentImageIndexInBuffer);
        updateTotalNumber(DWObject.HowManyImagesInBuffer);
    }
}

function Dynamsoft_OnPostTransfer() {
    //Ext.getCmp('RemoveAllButton').setDisabled(false);
	//DWObject.CloseSource();
}

function DynamicWebTwain_OnPostAllTransfers() {
   // var DWObject = gWebTwain.getInstance();
   // 
   DWObject.CloseWorkingProcess();
   DWObjectLargeViewer.CloseWorkingProcess();
   DWObject.CloseSource();
   DWObjectLargeViewer.CloseSource();
}

function _callBackFromIncoming() {
    window.closewnd();
}

function btnUpload_onclick() {
    if ($.trim($('#FileNameTextBox').val()) != "") {
		window.parent.showLoading();
        if (ValidateFileName($('#FileNameTextBox').val())) {
            if (CheckIfImagesInBuffer()) {
               
                var fileName = $("#FileNameTextBox").val();
                if(fileName == '')
                {
                	fileName = '${se.usercode}-'+ Date.now()+'.pdf' 
                }
                fileName = fileName.indexOf(".pdf") == -1 ? fileName + ".pdf" : fileName;
                

                if (DWObject) {
                    if (DWObject.HowManyImagesInBuffer == 0)
                        return;
                    var strActionPage = CurrentPath + "DMSC?s_cmd=prepareupload&folderId="+getQuerystring("folderId","") +"&RecordScan="+ getQuerystring("RecordScan")+"&hdsDataList="+getQuerystring("hdsDataList")+"&fileDescription="
                    +"&nbPages="+DWObject.HowManyImagesInBuffer + "&attachmentType=" + $("#AttachmentType").val();
                    if(getQuerystring("attachUri") != undefined && getQuerystring("attachUri") != ''){
                        strActionPage += "&attachUri="+getQuerystring("attachUri","");
                    }
                    DWObject.IfSSL = false; // Set whether SSL is used
                    DWObject.HTTPPort = location.port == "" ? 80 : location.port;
					//DWObject.HTTPPort = '';

	                DWObject.HTTPUploadAllThroughPostAsPDF(strHTTPServer, strActionPage, fileName, OnHttpUploadSuccess, OnHttpServerReturnedSomething);
	               
	                var result = "";//DWObject.HTTPPostResponseString;
	                if (result == "") {
	                    //reload tab
	                    //window.parent.ReloadActiveTab();
	                   // window.parent.CloseDialog();
	                }
	                else {
	                		window.parent.hideLoading();
	                    window.parent.alertMessage(resources_Warning, "${tr.ErrorUploadingFile}", resources_Ok);
	                   // alert(resources_ErrorUploadingFile);
	                }
                }
            }
            else {
            	window.parent.hideLoading();
                window.parent.alertMessage(resources_Warning, "${tr.NoFileWasScanned}", resources_Ok);
                //alert(resources_NoFileWasScanned);
            }
        }
        else {
           window.parent.hideLoading();
        	 window.parent.alertMessage(resources_Warning,resources_TheFileOrFolderName + $('#FileNameTextBox').val() + resources_InvalidCharacters, resources_Ok);
            //alert(resources_TheFileOrFolderName + $('#FileNameTextBox').val() + resources_InvalidCharacters);
        }
    }
    else {
        window.parent.alertMessage(resources_Warning, "${tr.EnterFileName}", resources_Ok);
        //alert(resources_PleaseEnterFileName);
    }
}

function SendToIndexing(url,nextUrl) {
	window.parent.showLoading();
	setTimeout(function () {
	    if (CheckIfImagesInBuffer()) {
	        //var DWObject = gWebTwain.getInstance();
	        //DWObject.CloseSource();
	        var strHostIP;
	        //var strFileName;
	        //var fileName = encodeURIComponent($("#FileNameTextBox").val());
	        //fileName = fileName.indexOf(".pdf") == -1 ? fileName + ".pdf" : fileName;
	        strHostIP = location.hostname;
	        //var Digital = new Date();
	        //var Month = Digital.getMonth() + 1;
	        //var Day = Digital.getDate();
	        //var Hour = Digital.getHours();
	        //var Minute = Digital.getMinutes();
	        //var Second = Digital.getSeconds();
	        //var CurrentTime = Month + "_" + Day + "_" + Hour + "_" + Minute + "_" + Second;
	        //strFileName = CurrentTime + ".png";
	        DWObject.IfSSL = false; // Set whether SSL is used
	        var locationName = url;
	        DWObject.HTTPPort = location.port == "" ? 80 : location.port;
	        DWObject.HTTPUploadAllThroughPostAsMultiPageTIFF(strHostIP, locationName, "MyScannedImages.tiff",function(){
	        	
	        },function(errorCode, errorString, sHttpResponse){
	        	var path = JSON.parse(sHttpResponse); 
	        	path = path.d;
	        	console.log(sHttpResponse);
	        	console.log(errorString);
	        	location.href = nextUrl+"&path="+path;
	        });
	        //for (i = 0; i < DWObject.HowManyImagesInBuffer; i++) {
	        //    DWObject.HTTPUploadThroughPost(strHostIP, i, locationName, i + ".png");
	        //}
	        //DWObject.HTTPUploadThroughPost(strHostIP, 0, encodeURIComponent(locationName), "images.tif");
	      
	        var result = "";//DWObject.HTTPPostResponseString;
	        if (result == "") {
	        //window.parent.ResizeDialog(1100, 600);
	        //window.location.href = nextUrl;
	        }
	    }
	    else {
	    	window.parent.hideLoading();
	        alert(resources_NoFileWasScanned);
	    }
	}, 200);
}

function SaveSeperatorImage(url) {
    if (CheckIfSeperatorInBuffer()) {
        var DWObject = gWebTwainSeperator.getInstance();
        DWObject.CloseSource();
        var strHostIP;
        //var strFileName;
        //var fileName = encodeURIComponent($("#FileNameTextBox").val());
        //fileName = fileName.indexOf(".pdf") == -1 ? fileName + ".pdf" : fileName;
        strHostIP = location.hostname;
        //var Digital = new Date();
        //var Month = Digital.getMonth() + 1;
        //var Day = Digital.getDate();
        //var Hour = Digital.getHours();
        //var Minute = Digital.getMinutes();
        //var Second = Digital.getSeconds();
        //var CurrentTime = Month + "_" + Day + "_" + Hour + "_" + Minute + "_" + Second;
        //strFileName = CurrentTime + ".png";
        var locationName = url;
        DWObject.HTTPPort = location.port == "" ? 80 : location.port;
        DWObject.HTTPUploadAllThroughPostAsMultiPageTIFF(strHostIP, locationName, "MyScannedImages.tiff");
        //for (i = 0; i < DWObject.HowManyImagesInBuffer; i++) {
        //    DWObject.HTTPUploadThroughPost(strHostIP, i, locationName, i + ".png");
        //}
        //DWObject.HTTPUploadThroughPost(strHostIP, 0, encodeURIComponent(locationName), "images.tif");
        var result = DWObject.HTTPPostResponseString;
    }
    else {
        window.parent.alertMessage(resources_Warning, resources_NoFileWasScanned, resources_Ok);
    }
}

function MoveUp() {
    //var DWObject = gWebTwain.getInstance();
    if (DWObject.CurrentImageIndexInBuffer > 0) {
        DWObject.SwitchImage(DWObject.CurrentImageIndexInBuffer, DWObject.CurrentImageIndexInBuffer - 1);
    }
	DWObject.CurrentImageIndexInBuffer = DWObject.CurrentImageIndexInBuffer - 1;
	updateLargeViewer();
}

function MoveDown() {
    //var DWObject = gWebTwain.getInstance();
    if (DWObject.CurrentImageIndexInBuffer < DWObject.HowManyImagesInBuffer) {
        DWObject.SwitchImage(DWObject.CurrentImageIndexInBuffer, DWObject.CurrentImageIndexInBuffer + 1)
    }
	DWObject.CurrentImageIndexInBuffer = DWObject.CurrentImageIndexInBuffer + 1;
	updateLargeViewer();
}

function RotateRight() {
   //var DWObject = gWebTwain.getInstance();
    DWObject.Rotate(DWObject.CurrentImageIndexInBuffer, 90, false);
	updateLargeViewer();
}

function RotateLeft() {
   // var DWObject = gWebTwain.getInstance();
    DWObject.Rotate(DWObject.CurrentImageIndexInBuffer, -90, false);
	updateLargeViewer();
}



