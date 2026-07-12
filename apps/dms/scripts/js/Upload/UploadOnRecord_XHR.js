var theForm = document.forms['ctl00'];
if (!theForm)
{
	theForm = document.ctl00;
}

function __doPostBack(eventTarget, eventArgument)
{
	var xhr = new XMLHttpRequest();
	var fd = new FormData();
	fd.append("NewVersionCheckbox", document.getElementById('NewVersionCheckbox').checked);
	/*fd.append("chkconfidential", document.getElementById('chkconfidential').checked); */
	fd.append("Comments", document.getElementById('CommentTextArea').value);
	fd.append("s_cmd", "uploadon");
	fd.append("folderId", getQuerystring("folderId", "")); //$("#folderId").val());
	fd.append("fileToUpload", document.getElementById('FileUploadControl').files[0]);
	fd.append("UploadOnRecord", getQuerystring("UploadOnRecord", ""));
	xhr.open("POST", j2eServerConnector);
	xhr.onreadystatechange = function ()
	{
		if (xhr.readyState == 4 && xhr.status == 200)
		{
			var response = jQuery.parseJSON(xhr.responseText);
			if (response.d.nodeName == "exists")
			{
				window.parent.alertMessage(resources_Warning, "A file with the same name already exists.", resources_Ok);
				window.parent.hideLoading();
			}
			else
			{
				if (response.d.nodeName != "Error" && response.d.nodeName != "Empty") UploadSuccess(response.d.ID, response.d.nodeName, response.d.fromUpload);
				else
				{
					window.parent.alertMessage(resources_Warning, resources_UploadEmptyFile, resources_Ok);
					window.parent.hideLoading();
				}
			}
		}
	}
	xhr.send(fd);
}
