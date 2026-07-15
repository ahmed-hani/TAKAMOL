var theForm = document.forms['ctl00'];
if (!theForm) {
	theForm = document.ctl00;
}

function __doPostBack(eventTarget, eventArgument) {
	var xhr = new XMLHttpRequest();
	var fd = new FormData();
//	fd.append("NewVersionCheckbox", document.getElementById('NewVersionCheckbox').checked);
	
	fd.append("Comments", document.getElementById('CommentTextArea').value);
	//fd.append("s_cmd", "Attach");
	fd.append("s_cmd","uploadNewVersion")
	
	fd.append("attchUri", getQuerystring("attchUri", "")); 
	fd.append("folderId", getQuerystring("nodeId", ""));
	fd.append("fileToUpload", document.getElementById('FileUploadControl').files[0]);
	xhr.open("POST", j2eServerConnector);

	xhr.onreadystatechange = function(e, d, a, r) {
		if (xhr.readyState == 4)
			if (xhr.status == 200) {

				window.parent.hideLoading()
				try{
					var returnJson = JSON.parse(xhr.responseText);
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
				$("[id$=MainContainer]").css("display", "none");
		
			
				hideLoading();
				window.parent.CloseDialog(0);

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
}
