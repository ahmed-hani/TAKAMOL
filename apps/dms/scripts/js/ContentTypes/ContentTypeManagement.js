var contentTypesEnabled = 'True';  //Must Be From server (Bestway to be in the session parameters)
$(document).ready(function ()
{
	if (contentTypesEnabled.toLowerCase() == "true")
	{
		$("#ContentTypeManagement").tabs();
		var iframeContentType = document.getElementById("ifr_ManageContentTypes");
		var iframeContentTypeOrder = document.getElementById("ifr_ContentTypeOrder");
		if (getQuerystring("fromList", "1") == "1")
		{
			iframeContentType.src = j2eServerIframe + "ContentTypes/ManageContentTypes.html&CSRFId=${CSRFId}&UseFM=yes&folderId=" + getQuerystring("folderId", "");
		}
		else
		{
			$("#manage").css("display", "none");
			$("#contentTypeOrder_li a").attr("onclick", "");
			$("#ContentTypeManagement").tabs("option", "active", 1);
			
			iframeContentTypeOrder.src = j2eServerIframe + "ContentTypes/ManageContentTypeOrder.html&CSRFId=${CSRFId}&UseFM=yes&folderId=" + getQuerystring("folderId", "") + "&fromList=" + getQuerystring("fromList", "");
		}
	}
	else
	{
		$("#ContentTypeManagement").html(resources_NoManagementContentType);
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_NoManagementContentType, resources_Ok);
		CancelDialog();
	}
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function SaveContentTypes()
{
	var child = document.getElementById("ifr_ManageContentTypes");
	if (child.contentWindow)
	{
		child = child.contentWindow;
	}
	child.Save();
}

function SaveOrderForm()
{
	var child = document.getElementById("ifr_ContentTypeOrder");
	if (child.contentWindow)
	{
		child = child.contentWindow;
	}
	child.SaveNewOrder();
}

function ContentTypeOrder()
{
	var iframeContentTypeOrder = document.getElementById("ifr_ContentTypeOrder");
	iframeContentTypeOrder.src = j2eServerIframe + "ContentTypes/ManageContentTypeOrder.html&CSRFId=${CSRFId}&UseFM=yes&folderId=" + getQuerystring("folderId", "") + "&fromList=" + getQuerystring("fromList", "");
}

function CancelDialog()
{
	GetMainParentWindow(window).CloseDialog(0);
}
