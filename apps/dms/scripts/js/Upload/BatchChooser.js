var cacheGuid = guid();

$(document).ready(function () {	 


	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});
function GoToScanFile()
{
	var url;
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&source=batch&CSRFId=${CSRFId}&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + guid();
	window.parent.ResizeDialog(900, 600);
	window.location.href = url;
}

function GoToUploadFiles()
{
	var url;
	url = j2eServerIframe + "Upload/UploadMultiple.html&source=batch&UseFM=yes&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + guid() + "&fromMultiple=1&ContentTypeId=" + getQuerystring("ContentTypeId")+"&UseFM=yes&CSRFId=${CSRFId}";
	window.parent.ResizeDialog(900, 600);
	window.location.href = url;
}

function GoToScanWithSeperator()
{
	var url;
	url = j2eServerIframe + "Upload/ScanDocument.html&source=batch&UseFM=yes&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + guid() + "&fromScanSeperator=1&CSRFId=${CSRFId}";
	window.parent.ResizeDialog(900, 600);
	window.location.href = url;

}
