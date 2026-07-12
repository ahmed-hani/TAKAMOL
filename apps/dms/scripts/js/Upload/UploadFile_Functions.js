 $(document).ready(function () {
	//window.parent.hideLoading();
	if (getQuerystring("Versioning", "") == "REPLACE")
	{
		$(".AddCommentBox").hide();
		$("#VersionLabel").html("${tr.OverWriteDocument}");
	}
	if (document.all)
	{
		$("#FileUploadControl").show();
		$("#FolderPathTextBox").hide();
		$("#folderId").val(getQuerystring("folderId", ""));
		$(".UploadFileMainContainer .menu").hide();
	}
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();

         });
function AlertErrorMsg(message)
{
	console.log(message);
	window.parent.alertMessage(resources_Warning, message, resources_Ok);
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}

function UploadSuccess(itemId, folderName, fromUpload)
{
	$("[id$=MainContainer]").css("display", "none");
	//     window.parent.showLoading();
	//window.parent.ReloadActiveTab();
	var url = "apps/dms/templates/DisplayItems.html&folderId=" + getQuerystring("folderId", "") + "&UseFM=yes&param2=" + getQuerystring("TableName", "");
	var node = window.parent.$('#jstree').jstree(true).get_node(getQuerystring("folderId", ""));
	var rootNode = window.parent.$('#jstree').jstree(true).get_path(node, "/");
	url = url + '&l_command=' + node.original.command + '&l_tableparams=' + node.original.tableParams;
	window.parent.CreateTab(folderName, getQuerystring("folderId"), url, undefined, rootNode, null, true);
	//Redirect to properties
	//var url = window.parent.siteUrl + "Properties/ItemProperties.html?mode=Edit&itemId=" + itemId + "&folderId=" + getQuerystring("folderId") + "&fromUpload=1";
	//              var url = j2eServerIframe+"Properties/ItemProperties.html&mode=Edit&itemId=" + itemId + "&folderId=" + getQuerystring("folderId") + "&fromUpload=" + fromUpload;
	var url = j2eServerIframe + "Properties/ItemProperties.html&mode=Edit&itemId=" + itemId + "&folderId=" + getQuerystring("folderId") + "&fromUpload=" + fromUpload + "&ContentTypeId=" + getQuerystring("ContentTypeId") + "&UseFM=yes&formType=insert";
	window.location.href = url;
	window.parent.ResizeDialog(800, 550);
	hideLoading();
}

function BrowseFiles()
{
	document.getElementById("FileUploadControl").click();
}
document.getElementById("FileUploadControl").addEventListener("change", function ()
{
	var fullPath = document.getElementById('FileUploadControl').value;
	$("#FolderPathTextBox").val(fullPath);
});

function FailToUpload()
{
	window.parent.hideLoading();
}

function validateFileName()
{
	//    window.parent.showLoading();
	var nameParts = $("#FolderPathTextBox").val().split("\\");
	if ($("#FolderPathTextBox").val() == "")
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_BrowseFileBeforeSave, resources_Ok);
		return false;
	}
	var fileName = nameParts[nameParts.length - 1];
	//var restrictedChars = getRestrictedChars();
	//for (var i = 0; i < restrictedChars.length; i++) {
	//    if (fileName.indexOf(restrictedChars[i]) > -1) {
	//        // window.parent.hideLoading();
	//        window.parent.alertMessage(resources_Warning, resources_TheFileOrFolderName + fileName + resources_InvalidCharacters, resources_Ok);
	//        return false;
	//    }
	//}
	//window.parent.hideLoading();
	return true;
}
