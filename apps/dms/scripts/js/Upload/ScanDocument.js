var showType = "true";
if(getQuerystring("showtype", "") != "")
	showType = getQuerystring("showtype", "");

function ReturnToBatch()
{
	// window.parent.showLoading();
	//var siteUrl = window.location.href.split("DMS2013")[0];
	var url;
	//url = siteUrl + "DMS2013/Upload/BatchChooser.aspx?folderId=" + getQuerystring("folderId", "");
	url = j2eServerIframe + "Upload/BatchChooser.html&folderId=" + getQuerystring("folderId", "");
	window.parent.ResizeDialog(400, 200);
	window.location.href = url;
}

function CancelDialog()
{
	/*if(window.parent.sessionStorage.backToUrl)
	{
		window.location.href = window.parent.sessionStorage.backToUrl;						
	
	}
	else
	{*/
		window.parent.CloseDialog(0);
	/*}*/
}

function GoToIndexing()
{
	var contextName = "${sd.ContextName}";
	var url = j2eServerIframe + "Upload/IndexingPage.html&UseFM=yes&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "") + "&fromScanSeperator=" + getQuerystring("fromScanSeperator", ""); // + "&confidential=" + $("#chkConfidential").is(":checked");
	SendToIndexing(contextName + "/DMSC?s_cmd=scanMultiDocument&folderId=" + getQuerystring("folderId", "") + "&fromSeparator=" + getQuerystring("fromScanSeperator", "")+"&cacheGuid=" + getQuerystring("cacheGuid", ""), url);
}
$(document).ready(function () {
	if(showType == "true"){
	var data = {
			s_cmd: "getattachmentnamesandtypes",
			nodeId: getQuerystring("folderId", ""),
			itemIds: getQuerystring("hdsDatalst", "")
		};
		CallWebMethod(j2eServerConnector, data, function (response)
		{
			var contact = '';
			comboList=response.atachmentTypes;
			var htmlContact = "<option value=''></option>";
		    for (var i = 0; i < comboList.length ; i++) {
		    	if ("${se.language1}"=="AR")
		    	{ contact = comboList[i].attachTypeAr; }
		    	else
		    	{ contact = comboList[i].attachTypeEn; }
		         
		        htmlContact += "<option value=" + comboList[i].attachTypeId + ">" + contact + "</option>";
		    }
		    $('#AttachmentType').html(htmlContact);
			if(comboList.length == 0)
			{
				$('#AttachmentTypeLi').hide();
			}
		    
		}, function (fail) {
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);
		});
	}
	else{
		$('#AttachmentTypeLi').hide();
	}
	
	
	var source = getQuerystring("source", "");
	if (source == "batch")
	{
		document.getElementById("UploadSection").setAttribute("onclick", "GoToIndexing();");
		$("#FileLabel").css('display', 'none');
		$("#FileNameTextBox").prop('display', 'none');
		$("#UploadButton").html("<i title='${tr.NextUpload}' id='UploadIcon' class='icon fa fa-lg add-white-page'></i>");
		$("#UploadSection").detach().appendTo('#BottomToolbar');
		$(".UploadSectionSeparator").hide();
		$("#UploadIcon").removeClass('add-white-page');
		if ("${se.language1}"=="AR")
		{
			$("#UploadSection").css("float", "left");
			$("#UploadIcon").addClass('BackIcon');
		}
		else
		{
			$("#UploadSection").css("float", "right");
			$("#UploadIcon").addClass('NextIcon');
		}
		$("#BottomToolbar").show();
		$("#dwtcontrolContainer").css("height", "calc(100% - (151px - 25px))");
		if ("${se.language1}"=="AR")
		{
			$('#BackButtonIcon').attr('class', 'fa fa-lg NextIcon');
		}
	}
	$("#FileNameTextBox").focus();
	//window.parent.hideLoading();
	//});
	Dynamsoft.WebTwainEnv.RegisterEvent('OnWebTwainReady', Dynamsoft_OnReady);
	Dynamsoft_OnReady();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function detectBrowser()
{
	var N = navigator.appName;
	var UA = navigator.userAgent;
	var temp;
	var browserVersion = UA.match(/(opera|chrome|safari|firefox|msie)\/?\s*(\.?\d+(\.\d+)*)/i);
	if (browserVersion && (temp = UA.match(/version\/([\.\d]+)/i)) != null) browserVersion[2] = temp[1];
	browserVersion = browserVersion ? [browserVersion[1], browserVersion[2]] : [N, navigator.appVersion, '-?'];
	return browserVersion[0];
};

function browserCheck()
{
	return detectBrowser();
}
var browserName = browserCheck();
var productKey;
var gWebTwain;
if (browserName == 'MSIE' || browserName == 'Netscape')
{
	productKey = '2D86B95EFA069D6BD86D082DDA1BB4DDF99FA39CEFFE0B39F5B41FEACF1AAF7710000000';
}
else
{
	productKey = '3A380DB6874716C45FD4DD4273D84610AE427C63E75DDD6695A7887AC447D75410000000';
}
var _dwtParam = {
	'productKey': productKey,
	'containerID': 'dwtcontrolContainer',
	'version': '10.0.1',
	'resourcesPath': 'apps/dms/templates/Upload/Resources',
	'height': 200
};
var scanPropertiesOpen = true;

function ToggleScanPanel()
{
	if (scanPropertiesOpen)
	{
		$(".ScanFileMainContainer #PropertiesDiv").hide();
		$("#ScanDiv").show();
		$("#ScanDiv").css("width", "calc(100% - 8px)");
		$(".ScanPanelsToggle").css("float", "left");
		$(".ScanPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/MaximizeArabic.png");
		$(".ScanPanelsToggle").find("img").css("right", "auto");
		$(".ScanPanelsToggle").find("img").css("left", "4px");
		scanPropertiesOpen = false;
	}
	else
	{
		$("#ScanDiv").hide();
		$(".ScanFileMainContainer #PropertiesDiv").show();
		$(".ScanFileMainContainer #PropertiesDiv").css("width", "calc(100% - 18px)");
		$(".ScanPanelsToggle").css("float", "right");
		$(".ScanPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/Maximize.png");
		$(".ScanPanelsToggle").find("img").css("left", "auto");
		$(".ScanPanelsToggle").find("img").css("right", "12px");;
		scanPropertiesOpen = true;
	}
}
//(function () { gWebTwain = new Dynamsoft.WebTwain(_dwtParam); })();
//(function () { gWebTwain = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer'); })();
var DWObject, CurrentPath, strHTTPServer;

function Dynamsoft_OnReady()
{
	var CurrentPathName = unescape(location.pathname);
	strHTTPServer = location.hostname;
	CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1);
	DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer'); // Get the Dynamic Web TWAIN object that is embeded in the div with id 'dwtcontrolContainer'
	var dwHeight = $("#ScanDiv").height() -  ($("#topToolbars").height() + $("#FileLabel").outerHeight())
	var dwWidth = 	$("#ScanDiv").width() -  $("#leftButtons").width() 

       if (DWObject) {
            
            DWObjectLargeViewer = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainerLargeViewer');
            DWObjectLargeViewer.SetViewMode(-1, -1); // When the view mode is set to -1 by -1, the control only shows the current image. No scroll bar is provided to navigate to other images.
            DWObjectLargeViewer.MaxImagesInBuffer = 1; // Set it to hold one image only
            DWObjectLargeViewer.IfAllowLocalCache = true;
            DWObjectLargeViewer.BufferMemoryLimit = 0;
            DWObject.SetViewMode(1, 6); // Set the view mode to 1 by 3. In this view mode, when the number of the images in the buffer is larger than 3 (1 x 3), a scroll bar is provide to navigate to other images.
            DWObject.Height = 450;
			DWObject.Width = 200;
	        DWObject.IfAllowLocalCache = true;
	        DWObject.BufferMemoryLimit = 0;
			DWObjectLargeViewer.Height=450;
			DWObjectLargeViewer.Width=450;
            //var count = DWObject.SourceCount; // Get how many sources are installed in the system
            /*if(count == 0 && Dynamsoft.Lib.env.bMac)
            {
                    DWObject.CloseSourceManager();
                    DWObject.ImageCaptureDriverType = 0;
                    DWObject.OpenSourceManager();
                    count = DWObject.SourceCount;
                }*/
                
                /*for (var i = 0; i < count; i++)
                    document.getElementById("source").options.add(new Option(DWObject.GetSourceNameItems(i), i)); // Add the sources in a drop-down list*/

                // Register the events
                DWObject.RegisterEvent("OnPostAllTransfers", DynamicWebTwain_OnPostAllTransfers);
                //DWObject.RegisterEvent("OnPostLoad", Dynamsoft_OnPostLoad);
                DWObject.RegisterEvent("OnMouseClick", Dynamsoft_OnMouseClick);
                
                //DWObjectLargeViewer.RegisterEvent('OnImageAreaSelected', Dynamsoft_OnImageAreaSelected);

                // Fill the init data (resolution, color...) 
                /*var vResolution = document.getElementById("Resolution");
                if (vResolution) {
                    vResolution.options.length = 0;
                    vResolution.options.add(new Option("100", 100));
                    vResolution.options.add(new Option("150", 150));
                    vResolution.options.add(new Option("200", 200));
                    vResolution.options.add(new Option("300", 300));
                } */           
              
                /*var vColor = document.getElementById("Color");
                if (vColor) {
                    vColor.options.length = 0;
                    vColor.options.add(new Option("${tr.Greyscale}", 1));
                    vColor.options.add(new Option("${tr.BlackAndWhite}", 0));               
                    vColor.options.add(new Option("${tr.Colors}", 2));
                } */           
                            
                if(DWObject.Duplex == 0) {   
                  //  document.getElementById("Duplex").disabled = true; // if the scanner doesn't support duplex, the "duplex" checkbox is locked
                }          
            }
}
function Dynamsoft_OnPostTransfer_DisplayedImage() { 
    var DWObject_DisplayedImage = DWT_DisplayedImage.getInstance();
    if (DWObject_DisplayedImage) {
        DWObject_DisplayedImage.MouseShape = false; // the cursor is set as an arrow and allows to crop the displayed image
    }   
}

function Dynamsoft_OnImageAreaSelected(sImageIndex, left, top, right, bottom){
    _iLeft = left;
    _iTop = top;
    _iRight = right;
    _iBottom =bottom;
};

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

//Callback functions for async APIs
function OnSuccess()
{
	console.log('successful');
}

function OnFailure(errorCode, errorString)
{
	alert(errorString);
}

function OnHttpUploadSuccess()
{
	window.parent.hideLoading();
	console.log("Success");
}

function OnHttpServerReturnedSomething(errorCode, errorString, sHttpResponse)
{
	var textFromServer = sHttpResponse;
	
	var returnJson = jQuery.parseJSON(sHttpResponse);
	/*if (response.d.nodeName.indexOf("File Exists") == -1)
	{
		var folderId = getQuerystring("folderId", "");
		var nextUrl = j2eServerIframe + "Properties/ItemProperties.html&folderId=" + folderId + "&itemId=" + response.d.ID + "&mode=Edit&fromUpload=1" + "&ContentTypeId=" + getQuerystring("ContentTypeId") + "&UseFM=yes&formType=insert";;
		window.parent.hideLoading();
		window.parent.ResizeDialog(550, 600);
		window.parent.$('#jstree').jstree("deselect_all");
		window.parent.$("#jstree").jstree(true).refresh_node(folderId);
		var node = window.parent.$('#jstree').jstree(true).get_node(folderId);
		window.parent.$('#jstree').jstree("select_node", node);
		window.location.href = nextUrl;
	}*/
	
		if(getQuerystring("close") == "Menu")
		{
		window.parent.CloseDialog(0);		

		window.parent.ReloadActiveTab();
		}
	

	if (getQuerystring("RecordScan") == "true") 
	{
		/*window.location.href = window.parent.sessionStorage.backToUrl;*/
		window.parent.hideLoading();
		window.parent.CloseDialog(0);	

	} else {
		$("[id$=MainContainer]").css("display", "none");

		var url = "GetDMSRecords?Template=apps/dms/templates/Properties/NewItemProperties.html&CSRFId=${CSRFId}&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
				+ returnJson.contentType
				+ "&DocumentTitleLabel="
				+ returnJson.fileName
				+ "&DocumentInfosLabel=${se.CreationTimestamp}"
				+ "&CreatedBy=${se.usercode}"
				+ "&CreatedOn=${se.CreationTimestamp}"
				+ "&LastModifiedBy=${tr.EMPTY_Field}"
				+ "&LastModifiedOn=${tr.EMPTY_Field}"
				+ "&CheckedOutLabel=${tr.EMPTY_FIELD}&NODEID="
				+ getQuerystring("folderId", "")
				+ "&icon="
				+ returnJson.extension
				+ "&fromUpload=true&folderId="
				+ getQuerystring("folderId", "");

		window.location.href = url;
		window.parent.ResizeDialog(800, 550);
		hideLoading();
	}
	
	

	
	
	
}
