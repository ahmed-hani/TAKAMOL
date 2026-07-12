var purposes = '[{ "Name": "For Approval", "Value": "1" }, { "Name": "For Information", "Value": "2" }, { "Name": "Approved", "Value": "3" }, { "Name": "For Validation", "Value": "4" }, { "Name": "For Signing", "Value": "5" }]';

$(document)
		.ready( 
				function() {
					debugger;
					var url = "GetDMSRecords?Template=apps/dms/templates/records/frmInsert.htm&UseFM=yes&DBName=DMS&TableName=DMSROUTE&Code=${Code}&"
							+ "&FileRef="
							+ getQuerystring("FileRef", "")
							+ "&DOCNAME="
							+ getQuerystring("DOCNAME", "")
							+ "&USER="
							+ getQuerystring("USER", "")
							+ "&DOCID="
							+ getQuerystring("fileId", "")
							+ "&RouteTrack="
							+ getQuerystring("RouteTrack", "0")
							+ "&parentRouteId="
							+ getQuerystring("parentRouteId", "0")
							+ "&CSRFId=${CSRFId}&JSADDON=apps/dms/scripts/js/Route/frm/addRoute.js";
					$("#content").attr("src", url);
				});

function initializePeoplePicker(peoplePickerElementId) {
	var schema = {};
	schema['PrincipalAccountType'] = 'User';
	schema['SearchPrincipalSource'] = 15;
	schema['ResolvePrincipalSource'] = 15;
	schema['AllowMultipleValues'] = false;
	schema['MaximumEntitySuggestions'] = 50;
	schema['Width'] = '188px';
}

function getUserId(loginName) {
	var context = new SP.ClientContext.get_current();
	this.user = context.get_web().ensureUser(loginName);
	context.load(this.user);
	context.executeQueryAsync(Function.createDelegate(null, ensureUserSuccess),
			Function.createDelegate(null, onFail));
}

function getUserInfo(id) {
	if (peoplePicker.TotalUserCount == 0) {
		return "";
	}
	return peoplePicker.GetAllUserInfo()[0].DisplayText;
}

function getuserInfoLoginName(id) {
	if (peoplePicker.TotalUserCount == 0) {
		return "";
	}
	return peoplePicker.GetAllUserInfo()[0].Key;
}

function CancelDialog() {
	window.parent.CloseDialog(0);
}

function CloseAndReloadTab() {

	var folderId = getQuerystring("folderId", "");
	var tableName = window.parent.$("#jstree").jstree(true).get_node(folderId).original.tableName;
	var url = "apps/dms/templates/DisplayItems.html&folderId=" + folderId
			+ "&UseFM=yes&TableName2=" + tableName;
	var node = window.parent.$('#jstree').jstree(true).get_node(folderId);
	var rootNode = window.parent.$('#jstree').jstree(true).get_path(node, "/");
	url = url + '&l_command=' + node.original.command + '&l_tableparams='
			+ node.original.tableParams;
	window.parent.CreateTab(node.text, folderId, url, undefined, rootNode,
			node, true);
	setTimeout(function() {
		window.parent.CloseDialog(0);
	}, 1000);
}

function SaveRoute() {
	debugger;
	var saveRouteOk = true;
	window.content.confirm = function() {
		window.parent.alertMessage("${tr.finish}", "${tr.RouteSuccess}",
				"${tr.finish}");
		saveRouteOk = true;
		return true;
	};
	/*
	 * if (window.content.$("#ROUTE_TO").val() != "") {
	 */
	// var save = window.content.SaveRoute();
	try {
		document.getElementById('content').contentWindow.RECORD.insert(
				function saveSuccessFunctionPlan(returnData) {
					window.parent.CloseDialog(0);
				}, function saveFailFunction(returnData) {
					window.parent.alertMessage(resources_Warning,
							resources_PleaseFillRequired, resources_Ok);
				});
	} catch (e) {

		if(e.indexOf("'yyyyMMdd' >") > 0)
			window.parent.alertMessage(resources_Warning, "${tr.GreaterThanToday}", resources_Ok);
		else		
			window.parent.alertMessage(resources_Warning, e, resources_Ok);
	}

	/*
	 * } else window.parent.alertMessage(resources_Warning,
	 * resources_PleaseFillRequired, resources_Ok);
	 */
}

function convertToDate(date) {
	var parts = date.split("/");
	return new Date(parts[2], parts[1] - 1, parts[0]);
}
