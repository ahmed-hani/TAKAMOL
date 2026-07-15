$(document).ready(function ()
{
	/*
	 * $.ajax({ type: "POST", url: j2eServerConnector, dataType:
	 * "json", data: { "folderId" : getQuerystring("folderId",
	 * ""),"s_cmd" : "getContentTypes"}, success:
	 * function(responseData){
	 */
	// arrContentTypes =
	// JSON.stringify(responseData.arrContentTypes);
	// var contentTypeJson =
	// responseData.arrContentTypes;//JSON.parse(contentTypeList);
	var conatinerName = "";
	var contentTypeId = "";
	if (getQuerystring("isEditMode", "") == "1")
	{
		var patternId = getQuerystring("patternId", "");
		var data = {
			patternId: patternId,
			"s_cmd": "GetPatternByUniqueId"
		};
		CallWebMethod(j2eServerConnector, data, function (retVal)
		{
			if (retVal.d != "")
			{
				var data = retVal.d;
				conatinerName = data[0].Value;
				containerId = data[1].Value;
				contentTypeId = data[2].Value;
				contentTypeJson = retVal.folderTypes;
				$(".dialog-box-toolbar").hide();
				var html = "<table class='InputTable'><tr><td class='FieldTitle'>" + resources_Name + "<span class='RedStar'>*</span></td><td><input class='dialog-input-text' type='text' id='txtName' value='" + conatinerName + "' /></td></tr>";
				html += "<tr><td class='FieldTitle'>" + resources_ContentType + "</td><td><select id='contentTypes' class='dialog-input-text'>";
				for (var i = 0; i < contentTypeJson.length; i++)
				{
					if (contentTypeId == contentTypeJson[i].dKey)
					{
						html += "<option value='" + contentTypeJson[i].dKey + "' selected='selected'>" + contentTypeJson[i].name + "</option>";
					}
					else
					{
						html += "<option value='" + contentTypeJson[i].dKey + "'>" + contentTypeJson[i].name + "</option>";
					}
				}
				html += "</select></td></tr></table>";
				$("#mainDiv").append(html);
				$("#txtName").focus();
			}
		}, function (response) {
			 alertMessage(resources_Warning, response.responseText, resources_Ok);

		});
	}
	/*
	 * } });
	 */
	// window.parent.parent.hideLoading();
});

function CancelDialog()
{
	window.parent.CloseDialog(0);
}

function Save()
{
	var Name = $("#txtName").val();
	$("#txtName").css("border-color", "");
	if (Name == "")
	{
		$("#txtName").css("border-color", "red");
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		window.parent.hideLoading();
		return false;
	}
	var folderId = getQuerystring("parenFolderId", "");
	var listId = getQuerystring("listId", "");
	var patternId = getQuerystring("patternId", "");
	var isEditMode = false;
	if (getQuerystring("isEditMode", "") == "1")
	{
		isEditMode = true;
	}
	var data = {
		name: Name,
		contentTypeId: $("#contentTypes").val(),
		parentFolderId: folderId,
		listId: listId,
		patternId: patternId,
		isEditMode: isEditMode,
		s_cmd: "savepattern"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		if (retVal.d.indexOf("</error>") > -1)
		{
			window.parent.parent.alertMessage(resources_Warning, retVal.d.split("</error>")[1], resources_Ok);
		}
		else
		{
			var nodeid = "";
			if (patternId != "")
			{
				nodeid = patternId;
			}
			if (folderId != "")
			{
				nodeid = folderId;
			}
			if (nodeid == "")
			{
				window.parent.$("#jstree").jstree("refresh");
			}
			else
			{
				window.parent.$("#jstree").jstree(true).refresh_node(nodeid);
			}
			if (isEditMode)
			{
				window.parent.$("#jstree").jstree('set_text', nodeid, Name);
				// window.parent.hideLoading();
			}
			else
			{
				if (nodeid != "")
				{
					window.parent.$("#jstree").jstree(true).open_node(nodeid);
				}
				// window.parent.$("#jstree").jstree(true).select_node(retVal.d);
			}
			// window.parent.$("#DialogDiv").empty();
			// window.parent.$("#DialogDiv").css("display", "none");
			// window.parent.CloseDialog(0);
			window.parent.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
		}
	}, function (response) {
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}
