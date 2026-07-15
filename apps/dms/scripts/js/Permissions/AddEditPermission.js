var roleDef;
var user = sessionStorage.getItem("user");
sessionStorage.removeItem("user");

$(document).ready(function () {
	var htmlMain = "";
	var toolBarHtml = "";
	var selectOption = "";
	htmlMain = "<table>";
	if (getQuerystring("isEdit", "") == "1")
	{
//		if ("${permType}" != "item") {
//			var url = j2eServerConnector;
//			var data = {
//					"s_cmd": "loadeditpermission",
//					listId: getQuerystring("listId", ""),
//					folderId: getQuerystring("folderId", ""),
//					userLoginName: unescape(getQuerystring("loginName", ""))
//				};
//				CallWebMethod(url, data, function (retVal)
//				{
//					if (retVal.d == "1")
//					{
//						if($("#checkAll"))
//						{
//							$("#checkAll").prop("checked", true);
//						}
//
//					}
//				}, function (fail) {
//					
//					 alertMessage(resources_Warning, fail.responseText, resources_Ok);
//
//				});
//		}
		toolBarHtml = "<li  onclick='SaveEditPermission();' class='dialog-input-button'><a><i class='icon fa fa-lg SaveButtonIcon'></i>${tr.Save}</a></li>";
		toolBarHtml += "<li  class='dialog-input-button SeparatorBorder' onclick='CancelDialog();'><a><i  class='icon fa fa-lg CancelButtonIcon'></i>${tr.Cancel}</a> </li>";
	}
	$("#toolBarButtons").html(toolBarHtml);

	var dp1 = [new Date().setHours(0, 0, 0, 0)];
	$("body").on("click", ".dateField", function ()
	{
		var datefieldObj = $(this);
		$(this).datepicker(
		{
			dateFormat: 'dd/mm/yy',
			minDate: 0,
			onSelect: function (d)
			{
				dp1 = [];
				dp1.push(new Date(d.split("/")[2], parseInt(d.split("/")[1]) - 1, d.split("/")[0]).setHours(0, 0, 0, 0));
			},
			beforeShowDay: function (date)
			{
				if (date.setHours(0, 0, 0, 0) == dp1[0])
				{
					return [true, "grayHighlight", ''];
				}
				return [true, '', ''];
			}
		});
		$(this).datepicker("show");
		$(this).datepicker('setDate', $(this).val());
		$('.ui-datepicker-today a').removeClass('ui-state-highlight');
	});
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function enableExpiryDatefn(obj)
{
	if ($(obj).is(":checked"))
	{
		$("#ExpiryDateRow").show();
		$("#expiryDate").prop("disabled", false);
	}
	else
	{
		$("#ExpiryDateRow").hide();
		$("#expiryDate").prop("disabled", true);
	}
}

function SaveEditPermission()
{
//	if ("${permType}" == "item") {
		//alert("${permType}")
//	}
	if ($("#rolesDefinition").val() == "selectPermission")
	{
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_SelectPermission, resources_Ok);
		return false;
	}

	var user = sessionStorage.getItem("user");
	sessionStorage.removeItem("user");
	var listRoles = document.getElementById("rolesDefinition");
	var roleChosen = unescape(listRoles.options[listRoles.selectedIndex].text);
	var role;
	var url = j2eServerConnector;
	var checkAllVar = false;
//	if($("#checkAll"))
//	{
//		checkAllVar = $("#checkAll").is(':checked');
//	}
	var data = {
		"s_cmd": "saveeditpermission",
		userLoginName: unescape(getQuerystring("loginName", "")),
		permissionLevelId: $("#rolesDefinition").val(),
		checkAll: checkAllVar,
		listId: getQuerystring("listId", ""),
		folderId: getQuerystring("folderId", ""),
		fileId: getQuerystring("fileId", ""),
		permType :getQuerystring('permType',""),
		itemId :getQuerystring('itemObjId',""),
		allowExpiryDate: false,
		expiryDate: "",
		withNotification: getQuerystring("fromPatterns", "")
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d == "1")
		{
			GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
			setTimeout(function (){window.parent.CloseDialog(0);}, 1000);
		}
	}, function (fail) {
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);
	});
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}