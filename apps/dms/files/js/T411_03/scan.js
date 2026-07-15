function ScanImages() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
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

function ScanImageSeperator() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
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
        
        var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
        DWObject.RemoveAllImages();
        UpdateImage(true);
    }
    else {
      //  window.parent.alertMessage(resources_Warning, resources_NoImagesInBuffer, resources_Ok);
        //alert("No Images in buffer!");
        alert(resources_NoImagesInBuffer);
    }
}

function DeleteSelectedFile() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    if (DWObject.CurrentImageIndexInBuffer != -1) {
        DWObject.RemoveImage(DWObject.CurrentImageIndexInBuffer);
        UpdateImage(true);
    }
    else {
        //window.parent.alertMessage(resources_Warning, resources_No_File_Selected, resources_Ok);
        alert(resources_NoFilesSelected);
    }
}

function CheckIfImagesInBuffer() {
    //var DWObject = gWebTwain.getInstance(); //Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');//
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    return DWObject.HowManyImagesInBuffer != 0;
}

function CheckIfSeperatorInBuffer() {
    //var DWObject = gWebTwain.getInstance(); //Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');//
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    return DWObject.HowManyImagesInBuffer != 0;
}

function UpdateImage(flag) {
    if (CheckIfImagesInBuffer) {
        //var DWObject = gWebTwain.getInstance(); //Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');//
        var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
        DWObject.CopyToClipboard(DWObject.CurrentImageIndexInBuffer);
    }
}

function DynamicWebTwain1_OnPostTransfer() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    DWObject.DisableSource();
    //Ext.getCmp('RemoveAllButton').setDisabled(false);
}

function DynamicWebTwain_OnPostAllTransfers() {
    //var DWObject = gWebTwain.getInstance(); //Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');//
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    DWObject.CloseSource();
}

function _callBackFromIncoming() {
    window.closewnd();
}

function btnUpload_onclick(folderId) {

    if ($.trim($('#FileNameTextBox').val()) != "") {
        if (ValidateFileName($('#FileNameTextBox').val())) {
            window.parent.showLoading();
            //setTimeout(function () {
            if (CheckIfImagesInBuffer()) {
                //var DWObject = gWebTwain.getInstance(); //Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');//
                var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
                DWObject.CloseSource();
                var strHostIP;
                var strFileName;
                var CurrentPathName = unescape(location.pathname);
                var CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1);
                var fileName = encodeURIComponent($("#FileNameTextBox").val());
                fileName = fileName.indexOf(".pdf") == -1 ? fileName + ".pdf" : fileName;
                if (DWObject) {
                    if (DWObject.HowManyImagesInBuffer == 0)
                        return;
                    var strActionPage = CurrentPath + "DMSC?s_cmd=scanDocument&folderId="+getQuerystring("folderId","");
                    DWObject.IfSSL = false; // Set whether SSL is used
                strHostIP = location.hostname;
                var Digital = new Date();
                var Month = Digital.getMonth() + 1;
                var Day = Digital.getDate();
                var Hour = Digital.getHours();
                var Minute = Digital.getMinutes();
                var Second = Digital.getSeconds();
                var CurrentTime = Month + "_" + Day + "_" + Hour + "_" + Minute + "_" + Second;
                strFileName = CurrentTime + ".pdf";
                var locationName = saveLocation;
                    DWObject.HTTPPort = location.port == "" ? 80 : location.port;

	                DWObject.HTTPUploadAllThroughPostAsPDF(strHTTPServer, strActionPage, fileName, OnHttpUploadSuccess, OnHttpServerReturnedSomething);
	               
	                var result = "";//DWObject.HTTPPostResponseString;
                var relativeUrl = "";
                var urlWithPort = (location.port == "") ? strHostIP : strHostIP + ":" + DWObject.HTTPPort;
                if (typeof (siteUrl.split(urlWithPort)[1]) != "undefined") {
                    relativeUrl = siteUrl.split(urlWithPort)[1];
                    if (typeof (relativeUrl.split("_layout")[0]) != "undefined") {
                        relativeUrl = relativeUrl.split("_layout")[0];
                    } else {
                        relativeUrl = "";
                    }
                }


                //var retunVal = DWObject.HTTPUploadAllThroughPutAsPDF(strHostIP, encodeURIComponent(locationName) + "/" + fileName, OnHttpUploadSuccess, OnHttpUploadFailure);
                var saveLocation = "/_layouts/15/DMS2013/Upload/SaveScannedImages.aspx?fileName=" + fileName + "&folderId=" + folderId + "&simpleScan=1&cacheGuid=" + guid();
                DWObject.HTTPUploadAllThroughPostAsMultiPageTIFF(strHostIP, relativeUrl + saveLocation, "MyScannedImages.tiff");

                var result = DWObject.HTTPPostResponseString;//DWObject.ErrorString; //
                var defaultForm = result.split(";")[1];
                var itemId = result.split(";")[0];
                var nextUrl = "";
                var width = $(window.parent).width();
                var height = $(window.parent).height();
                if (defaultForm == "True") {
                    nextUrl = siteUrl + "/_layouts/15/DMS2013/Properties/ItemProperties.aspx?folderId=" + folderId + "&itemId=" + itemId + "&mode=Edit";
                } else {
                    nextUrl = siteUrl + "/_layouts/15/DMS2013/Upload/ViewFile.aspx?mode=Edit&itemId=" + itemId + "&folderId=" + folderId;
                }
                window.parent.hideLoading();
                window.parent.ResizeDialog(width, height);
                //window.parent.ResizeDialog(550, 600);
                window.parent.$('#jstree').jstree("deselect_all");
                window.parent.$("#jstree").jstree(true).refresh_node(folderId);
                var node = window.parent.$('#jstree').jstree(true).get_node(folderId);
                window.parent.$('#jstree').jstree("select_node", node);
                window.location.href = nextUrl;

                //if (result == "") {
                //    //reload tab
                //    //window.parent.ReloadActiveTab();
                //    //window.parent.CloseDialog();
                //}
                //else {
                //    //window.parent.alertMessage(resources_Warning, "Error uploading file", resources_Ok);
                //    alert(resources_ErrorUploadingFile);
                //}

                }
            }
            else {                
                window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_NoFileWasScanned, resources_Ok);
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
	window.parent.hideLoading();
        window.parent.alertMessage(resources_Warning, resources_PleaseEnterFileName, resources_Ok);
        //alert(resources_PleaseEnterFileName);
    }
}
function OnHttpUploadSuccess() {

}

function OnHttpUploadFailure(a, b, c) {

}
function SendToIndexing(url,nextUrl) {
    if (CheckIfImagesInBuffer()) {
        window.parent.showLoading();
        var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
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
        var relativeUrl = "";
        var urlWithPort = (location.port == "") ? strHostIP : strHostIP + ":" + DWObject.HTTPPort;
        if (typeof (siteUrl.split(urlWithPort)[1]) != "undefined") {
            relativeUrl = siteUrl.split(urlWithPort)[1];
            if (typeof (relativeUrl.split("_layout")[0]) != "undefined") {
                relativeUrl = relativeUrl.split("_layout")[0];
            } else {
                relativeUrl = "";
            }
        }
        DWObject.HTTPUploadAllThroughPostAsMultiPageTIFF(strHostIP, relativeUrl + locationName, "MyScannedImages.tiff");

        var result = DWObject.HTTPPostResponseString;
        window.parent.hideLoading();
        window.parent.ResizeDialog(1100, 600);
        window.location.href = nextUrl;
    }
    else {
        alert(resources_NoFileWasScanned);
    }
}

function SaveSeperatorImage(url) {
    if (CheckIfSeperatorInBuffer()) {
        window.parent.showLoading();
        var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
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
        var result = DWObject.HTTPPostResponseString;
        window.parent.hideLoading();
        //for (i = 0; i < DWObject.HowManyImagesInBuffer; i++) {
        //    DWObject.HTTPUploadThroughPost(strHostIP, i, locationName, i + ".png");
        //}
        //DWObject.HTTPUploadThroughPost(strHostIP, 0, encodeURIComponent(locationName), "images.tif");
    }
    else {
        window.parent.alertMessage(resources_Warning, resources_NoFileWasScanned, resources_Ok);
    }
}

function MoveUp() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    if (DWObject.CurrentImageIndexInBuffer > 0) {
        DWObject.SwitchImage(DWObject.CurrentImageIndexInBuffer, DWObject.CurrentImageIndexInBuffer - 1);
    }
}

function MoveDown() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    if (DWObject.CurrentImageIndexInBuffer < DWObject.HowManyImagesInBuffer) {
        DWObject.SwitchImage(DWObject.CurrentImageIndexInBuffer, DWObject.CurrentImageIndexInBuffer + 1)
    }
}

function RotateRight() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    DWObject.Rotate(DWObject.CurrentImageIndexInBuffer, 90, false);
}

function RotateLeft() {
    var DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer');
    DWObject.Rotate(DWObject.CurrentImageIndexInBuffer, -90, false);
}



