$(document).ready(function ()
{
/*	var saveQuery = getQuerystring('saveQuery');
	if (saveQuery == "1")
	{
		var html = "<ul class='dialog-box-toolbar menu'><li onclick='SaveQuery();' class='dialog-input-button'><a><i title='" + resources_Save + "' class='icon fa fa-lg SaveButtonIcon'></i>" + resources_Save + "</a></li><li id='separator'><div></div></li><li onclick='CancelDialog();' class='dialog-input-button'><a><i title='" + resources_Cancel + "' class='icon fa fa-lg CancelButtonIcon'></i>" + resources_Cancel + "</a></li></ul>"
		html += "<table class='SaveQueryTable'>";
		html += "<tr><td>" + resources_Name + "<span class=\"RedStar\">*</span></td><td class='QueryNameColumn'><input class='dialog-input-text' type='text' id='txtqueryName' /><span id='notification'></span></td></tr>";
		html += "<tr><td class='DescTitleColumn'>" + resources_Description + "</td><td class='QueryDescColumn'><textarea class='dialog-input-text' type='textarea' id='txtqueryDescription' maxlength='50'/></td></tr>";
		html += "</table>";
		$("#MainDiv").html(html);
		$("#txtqueryName").focus();
	}
	else
	{
		var data = {
			"s_cmd": "getQueries"
		}
		CallWebMethod(j2eServerConnector, data, function (retVal)
		{
			var data = retVal.d;
			DrawListOfQueries(data);
			window.parent.hideLoading();
		}, function (response)
		{
//			window.parent.hideLoading();
			window.parent. alertMessage(resources_Warning, response.responseText, resources_Ok);

		});
	}*/
	
	$('#displayQueries').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&CSRFId=${CSRFId}&DBName=DMS&TableName=V_DMS_SAVED_QUERY&l_tableparams=V_DMS_SAVED_QUERY&extraColumnsRight=activateQuery&hasSelectAll=true&JSADDON=apps/dms/scripts/js/Search/datatable_SavedQueries_addon.js");
	
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function SaveQuery()
{
	
	var queryName = $("#txtqueryName").val();
	var Desc = $("#txtqueryDescription").val();
	var metachecked = getQuerystring('isCSDOCS');
	$("#txtqueryName").css("border-color", "");
	$("#notification").html("");
	if (queryName == "")
	{
		$("#txtqueryName").css("border-color", "red");
		$("#notification").html(resources_YouCantLeaveThisBlank);
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		// window.parent.hideLoading();
		return false;
	}
	var qryId = getQuerystring('queryId');
	var viewId = getQuerystring("viewId", "");
	var queryCamlLst = JSON.parse(sessionStorage.getItem("queries"));
	var viewFields = JSON.parse(sessionStorage.getItem("viewFields"));
	var queryDescription = sessionStorage.getItem("queryDescription");
	var qry = "";
	var parentContentType = getQuerystring('parentContentType');
	var viewFieldsXML = "";
	for (var i = 0; i < queryCamlLst.length; i++)
	{
		if (queryCamlLst[i].key == getQuerystring('queryId'))
		{
			qry = queryCamlLst[i].value;
			viewFieldsXML = viewFields[i].value;
			break;
		}
	}
	var folderId = getQuerystring('folderId');
	var contentTypeId = getQuerystring('contentTypeId');
	var includeSubFolders = getQuerystring('includeSubFolders');
	var data = {
		"s_cmd": "saveQuery",
		queryCaml: qry,
		viewFields: viewFieldsXML,
		folderId: folderId,
		contentTypeId: contentTypeId,
		queryName: queryName,
		queryDescription: Desc,
		includeSubFolders: includeSubFolders,
		viewId: viewId,
		isCSDOCS: metachecked,
		parentContentType: parentContentType
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		window.parent.CloseDialog(0);
		window.parent.alertMessage(resources_Finish, resources_QuerySavedSuccess, resources_Ok);
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning, retVal.responseText, resources_Ok);
	});
}

function executeQuery(obj)
{
	var viewId = "";
	if(obj.getAttribute("viewId")){
		viewId = "&viewId="+obj.getAttribute("viewId");
	}
		parent.CreateTab("<span class='Bold'>" +  obj.getAttribute("name") + " </span>" + resources_Query, null, "apps/dms/templates/Search/Search.html&TableName=CSDOCS&UseFM=yes&fromDisplayQueries=yes&tableToSend="+obj.getAttribute("tableName")
				+"&queryToSend="+obj.getAttribute("query")
				+"&contentTypeIdToSend="+obj.getAttribute("cid")
				+"&folderIdToSend="+obj.getAttribute("folderId")				
				+"&folderId="+obj.getAttribute("folderId")
				+viewId
				, true, undefined,null,true,false,false);
	
}

function DeleteQueries()
{
	var selectedQueries = $("#displayQueries")[0].contentWindow.table.rows('.selected').data();
	if (selectedQueries.length >0)
 	{
		window.parent.confirmMessage("${tr.confirm}",
				"${tr.AreYouSureYouWantToDelete}", resources_Yes, false,
				function() {
					var toDelete = new Array();
					for (var i = 0; i < selectedQueries.length; i++) {
						toDelete.push(selectedQueries[i].DKEY);

					}

					var data = {
						"s_cmd" : "deleteSavedQuery",
						queryIds : JSON.stringify(toDelete)
					};
					CallWebMethod(j2eServerConnector, data, function(retVal) {

						$("#displayQueries")[0].contentWindow.Reload()
						window.parent.alertMessage(resources_Finish,
								resources_DeleteSuccess, resources_Ok);
					}, function(response) {
						$("#displayQueries")[0].contentWindow.Reload()
						window.parent.alertMessage(resources_Warning,
								response.responseText, resources_Ok);
					});
				});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, "${tr.SelectQueriesToDelete}", resources_Ok);
	}
}

