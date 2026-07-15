function AlertErrorMsg(message)
{
	console.log(message);
	window.parent.alertMessage(resources_Warning, message, resources_Ok);
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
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
	var nameParts = $("#FolderPathTextBox").val().split("\\");
	if ($("#FolderPathTextBox").val() == "")
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_BrowseFileBeforeSave, resources_Ok);
		return false;
	}
	var fileName = nameParts[nameParts.length - 1];
	var extension = fileName.split(".");
	if (extension[extension.length - 1] != "xls" &&  extension[extension.length - 1] != "xlsx")
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_InvalidFileExtension + " xls, xlsx", resources_Ok);
		return false;
	}
	
	var xhr = new XMLHttpRequest();
	var fd = new FormData();
	fd.append("attachmentPath", document.getElementById('CommentTextArea').value);
	fd.append("s_cmd","importexcel")
	fd.append("nodeId", getQuerystring("folderId", "")); // $("#folderId").val());
	fd.append("fileToUpload", document.getElementById('FileUploadControl').files[0]);
	xhr.open("POST", j2eServerConnector);
	
	xhr.onreadystatechange = function(e, d, a, r) {
		if (xhr.readyState == 4)
			if (xhr.status == 200) {
				window.parent.hideLoading()
				try{
					var returnJson = JSON.parse(xhr.responseText);
					if(returnJson.errorMsg != "")
						window.parent.alertMessage("${tr.Warning}", returnJson.errorMsg, "${tr.OK}");
					else if(returnJson.executionMsg != ""){
						window.parent.CloseDialog();
						window.parent.alertMessage("${tr.Warning}", returnJson.executionMsg, "${tr.OK}");
					}
				}
				catch(e)
				{
					if(e.message.indexOf("Unexpected token") != -1)
					{
						if(xhr.responseText.indexOf("extension")!=-1 && xhr.responseText.indexOf("not allowed")!=-1)
						{
							window.parent.alertMessage("${tr.Warning}", "${tr.ExtensionNotAllowed}", "${tr.OK}");
							
						}
						else
						{
							window.parent.alertMessage("${tr.Warning}", "${tr.ErrorOccuredContactAdministrator}", "${tr.OK}");
						
						}
					
					}
					else
						{
							window.parent.alertMessage("${tr.Warning}", "${tr.ErrorOccuredContactAdministrator}", "${tr.OK}");
						}
				}
				hideLoading();
			} else {
				if(xhr.responseText== "" || xhr.responseText == " ")
					if(xhr.status == 0)
						window.parent.alertMessage("${tr.Warning}", "${tr.FileSizeLimitExceeded}", "${tr.OK}");
					else
						window.parent.alertMessage("${tr.Warning}", "${tr.ErrorOccuredContactAdministrator}", "${tr.OK}");
				else	
					window.parent.alertMessage("${tr.Warning}", xhr.responseText, "${tr.OK}");
				window.parent.hideLoading();
			}
	}
	xhr.send(fd);
	
	window.parent.hideLoading();
	return true;
}

function ExportExcelForm()
{
	window.location.href ="DMSC?s_cmd=exportexcelform&nodeId="+getQuerystring("folderId", "");
}