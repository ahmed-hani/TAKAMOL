$(document).ready(function ()
{
	

		$("#txtqueryName").focus();

	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function SaveQuery()
{
	if(!$("#txtqueryName") || null == $("#txtqueryName").val() || $("#txtqueryName").val() == '' )
		{
		window.parent.alertMessage(resources_Warning, "${tr.PleaseFillRequiredFields}", resources_Ok);
		}

	else {
		
		var folderId = getQuerystring('folderId');
		var qry = getQuerystring('query');
		var contentTypeId = getQuerystring('strContentId');
		var includeSubFolders = getQuerystring('includeSubFolders');
		var strTableName = getQuerystring('strTableName');

		var data = {
			"s_cmd" : "saveQuery",
			QUERY : qry,
			NODE_ID : folderId,
			CONTENT_TYPE_ID : contentTypeId,
			QUERY_NAME : $("#txtqueryName").val(),
			QUERY_DESC : $("#txtqueryDescription").val(),
			INCLUDE_SUB : includeSubFolders,
			TABLENAME : strTableName,
		};
		CallWebMethod(j2eServerConnector, data, function(retVal) {
			window.parent.CloseDialog(0);
			window.parent.alertMessage(resources_Finish,
					resources_QuerySavedSuccess, resources_Ok);
		}, function(response) {
			window.parent.alertMessage(resources_Warning,
					response.responseText, resources_Ok);
		});

	}
}

function executeQuery(obj)
{
	var queryId = obj.id.toString().split("_")[0].toString();
	var tableName = obj.id.toString().substring(
		(obj.id.toString().split("_")[0].toString() + "_" + obj.id.toString().split("_")[1].toString() + "_").length, obj.id.toString().length);
	var queryName = $("#" + queryId + "_name").html();
	if (parent.document.getElementById("li_" + queryId + "ExecuteQuery") != null)
	{
		parent.UpdateTabData("<span class='Bold'>" + queryName + " </span>" + resources_Query, queryId + "ExecuteQuery", "Search/Search.html?queryId=" + queryId);
	}
	else
	{
		parent.CreateTab("<span class='Bold'>" + queryName + " </span>" + resources_Query, queryId + "ExecuteQuery", "apps/dms/templates/Search&queryId=" + queryId + "&TableName=" + tableName, undefined, queryName + " " + resources_Query, null, true);
	}
}

function DeleteQueries()
{
	var flag = false;
	$('.toDelete').each(function ()
	{
		if ($(this).is(":checked"))
		{
			flag = true;
		}
	});
	if (flag)
	{
		window.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, false, function ()
		{
			$('.toDelete').each(function ()
			{
				if ($(this).is(":checked"))
				{
					var data = {
						"s_cmd": "deleteSavedQuery",
						queryId: this.id.split('_')[0]
					};
					CallWebMethod(j2eServerConnector, data, function (retVal)
					{
						retVal = retVal.d;
						// window.parent.hideLoading();
						window.parent.alertMessage(resources_Finish, resources_DeleteSuccess, resources_Ok);
					}, function (response)
					{
						// window.parent.hideLoading();
						window.parent.alertMessage(resources_Warning, retVal.responseText, resources_Ok);
					});
				}
			});
		});
		setTimeout(function ()
		{
			Redirect(window.location.href);
		}, 1500);
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectOneQueryToDelete, resources_Ok);
	}
}

function DrawListOfQueries(listOfQueries)
{
	var html = "<ul class='dialog-box-toolbar menu'><li onclick='DeleteQueries();' class='dialog-input-button menu'><a><i title='" + resources_Delete + "' class='icon fa fa-lg DeleteIcon'></i>" + resources_Delete + "</a></li></ul>";
	html += "<div class='SavedQueryTableContainer ContainerWithoutToolbar'><table class='savedQueryTable'><tr><th></th><th>" + resources_QueryName + "</th><th>" + "${tr.QueryDesc}" + "</th><th>" + resources_IsRecursive + "</th><th></th></tr>";
	if (listOfQueries != undefined)
	{
		for (var i = 0; i < listOfQueries.length; i++)
		{
			html += "<tr><td><input type='checkbox' class='toDelete' id='" + listOfQueries[i].QueryId + "_QueryId' /></td>";
			html += "<td><span id='" + listOfQueries[i].QueryId + "_name'>" + listOfQueries[i].Name + "</span></td>";
			html += "<td><span id='" + listOfQueries[i].QueryId + "_desc'>" + ((listOfQueries[i].Desc == undefined) ? "${tr.EMPTY}" : listOfQueries[i].Desc) + "</span></td>";
			html += "<td><span>" + ((listOfQueries[i].Scope == "") ? resources_No : resources_Yes) + "</span></td>";
			html += "<td><i class='icon fa fa-lg ExecuteIcon Pointer' id='" + listOfQueries[i].QueryId + "_exe_" + listOfQueries[i].TableName + "' onclick='executeQuery(this);' title='" + resources_ExecuteQuery + "' ></i></td>";
			html += "</tr>";
		}
	}
	html += "</table></div>";
	if (listOfQueries != undefined && listOfQueries.length == 0)
	{
		$("#MainDiv").html(resources_NoQueriesFound);
	}
	else
	{
		$("#MainDiv").html(html);
	}
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}


