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
	window.parent.CloseDialog(0);
}

function GoToIndexing()
{
	var url = j2eServerIframe + "Upload/IndexingPage.html&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "") + "&fromScanSeperator=" + getQuerystring("fromScanSeperator", ""); // + "&confidential=" + $("#chkConfidential").is(":checked");

	SendToIndexing("/es/DMSC?s_cmd=scanMultiDocument&folderId=" + getQuerystring("folderId", "") + "&fromSeparator=" + getQuerystring("fromScanSeperator", ""), url);
}
 $(document).ready(function () {

	var source = getQuerystring("source", "");
	if (source == "batch")
	{
		document.getElementById("UploadSection").setAttribute("onclick", "GoToIndexing();");
		$("#FileLabel").css('display', 'none');
		$("#FileNameTextBox").prop('display', 'none');
		$("#UploadButton").html("<i title=" + resources_Upload + " id='UploadIcon' class='icon fa fa-lg add-white-page'></i>" + resources_Next);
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
	'height': 400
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
	console.log("READYYYYYY");
	strHTTPServer = location.hostname;
	var CurrentPathName = unescape(location.pathname);
	CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1);
	DWObject = Dynamsoft.WebTwainEnv.GetWebTwain('dwtcontrolContainer'); // Get the Dynamic Web TWAIN object that is embeded in the div with id 'dwtcontrolContainer'
	if (DWObject)
	{
    DWObject.IfAllowLocalCache = true;
    DWObject.BufferMemoryLimit = 0;
		DWObject.Height = 553;
		DWObject.Width = 693;
		DWObject.RegisterEvent('OnInternetTransferPercentage', function (sPercentage)
		{
			console.log(sPercentage);
		});
	}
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
	console.log("Success");
}

function OnHttpServerReturnedSomething(errorCode, errorString, sHttpResponse)
{
	var textFromServer = sHttpResponse;
	var response = jQuery.parseJSON(sHttpResponse);
	if (response.d.nodeName.indexOf("File Exists") == -1)
	{
		var folderId = getQuerystring("folderId", "");
		// var nextUrl = j2eServerIframe+"Properties/ItemProperties.html&folderId=" + folderId + "&itemId=" + response.d.ID + "&mode=Edit&fromUpload=1"+"&ContentTypeId="+getQuerystring("ContentTypeId")+"&UseFM=yes&formType=insert";;
		window.parent.$('#jstree').jstree("deselect_all");
		window.parent.$("#jstree").jstree(true).refresh_node(folderId);
		var node = window.parent.$('#jstree').jstree(true).get_node(folderId);
		window.parent.$('#jstree').jstree("select_node", node);
		window.parent.hideLoading();
		window.parent.CloseDialog(0);
		//window.location.href = nextUrl;
	}
}
