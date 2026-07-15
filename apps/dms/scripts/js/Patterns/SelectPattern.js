$(document).ready(function ()
{
	
	var data = 
		{
			"s_cmd": "getPatternList",
			folderId:getQuerystring("folderId", "")
		};
	CallWebMethod("DMSC", data, function (responseData)
			{
		if (responseData.d != "error")
		{
			var patternsList = responseData.d;
			var html = "<table><tr><td class='TitleField colorField'>" + resources_Name + "<span class='RedStar'></span></td><td><input class='dialog-input-text' type='text' id='txtName' autofocus></td></tr><tr><td class='TitleField colorField'>" + resources_Pattern + "</td><td><select class='dialog-input-text' id='patterns' >";
			for (var i = 0; i < patternsList.length; i++)
			{
				html += "<option class='dialog-input-text' value='" + patternsList[i].PatternId + "'>" + patternsList[i].Name + "</option>";
			}
			html += "</select></td></tr></table>";
			$("#mainDiv").html(html);
			//  window.parent.hideLoading();
			$("#txtName").focus();
		}
		else
		{
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_Error, resources_Ok);
		}
	}, function (response)
	{
		/*console.log(errMsg);
		alert(errMsg);*/
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

		 
	});
	
	
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function ExecutePattern()
{
	window.parent.showLoading();
	var name = $("#txtName").val();
	$("#txtName").css("border-color", "");
//	if (name == "")
//	{
//		$("#txtName").css("border-color", "red");
//		GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
//		window.parent.hideLoading();
//		return false;
//	}
	var patternId = $("#patterns").val();
	var folderId = getQuerystring("folderId", "");
	var data = {
		patternId: patternId,
		name: name,
		folderId: folderId,
		"s_cmd": "ExecutePattern"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		window.parent.hideLoading();
		if (retVal.d != "")
		{
			window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
		}
		else
		{
			window.parent.$("#jstree").jstree(true).refresh_node(folderId);
			//var node = window.parent.$('#jstree').jstree(true).get_node(folderId);
			//window.parent.$("#jstree").jstree("deselect_all");
			//window.parent.$('#jstree').jstree("select_node", node);
			window.parent.CloseDialog(0);
		}
	}, function (response) {
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}
