$(document).ready(function(){
	if($("#usersDefinition").length>0){
		$("#usersDefinition").select2({
			'data': roleArray
		});
		$("#userGroupCheckBox").change(function() {
	        if(this.checked) {
	        	$(".UserGroup").html("${tr.User}");
	        	$("#usersDefinition").html('');
	        	$("#usersDefinition").select2({
	        		'data': userArray
	        	});
	        }else{
	        	$(".UserGroup").html("${tr.Groups}");
	        	$("#usersDefinition").html('');
	        	$("#usersDefinition").select2({
	        		'data': roleArray
	        	});
	        }
		});
	}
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


function InviteUser()
{
	var users = [];
	var notUser = false;
	var checkAllVar = false;
	var userChosen = "";
	var permissionLevelId = "";
	if("${sd.Permission_Integrated_CTS}" == "true"){
		userChosen = $("#EntityHidden_fromOrg").val();
		permissionLevelId = $("#EntityHidden_fromOrg").val();
	}else{
		if ($("#usersDefinition").val() == "selectPermission"){
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_SelectPermission, resources_Ok);
			return false;
		}
		if (notUser){
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_SelectUser, resources_Ok);
			return false;
		}
//		var checkAllVar = false;
//		if($("#checkAll")){
//			checkAllVar = $("#checkAll").is(':checked');
//		}
		userChosen = $("#usersDefinition").select2('val');
		permissionLevelId = $("#usersDefinition").select2('val');
	}
	var url = j2eServerConnector;
	var data = {
		"s_cmd": "inviteUser",
		permissionLevel: $("#rolesDefinition").val(),
		checkAll: checkAllVar,
		userChosen: userChosen,
		userIsContact: $("#IsContactHidden").val(),
		permissionLevelId: permissionLevelId,
		listId: getQuerystring("listId", ""),
		folderId: getQuerystring("folderId", ""),
		fileId: getQuerystring("fileId", ""),
		itemObjId: getQuerystring("itemObjId", ""),
		hdsDataLstKey: getQuerystring("hdsDataLstKey", ""),
		allowExpiryDate: false,
		type: '${permType}',
		expiryDate: "",
		withNotification: getQuerystring("fromPatterns", "")
	};
	CallWebMethod(url, data, function (retVal)
	{
			setTimeout(function ()
			{
				window.parent.CloseDialog(0);
			}, 1000);
		
	}, function (fail) {
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);
			
	});
}

function SaveEditPermission()
{
	if ($("#usersDefinition").val() == "selectPermission")
	{
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_SelectPermission, resources_Ok);
		return false;
	}
	var user = sessionStorage.getItem("user");
	sessionStorage.removeItem("user");
	var listRoles = document.getElementById("usersDefinition");
	var userChosen = listRoles.options[listRoles.selectedIndex].text;
	var role;
	var actorId;
	for (var i = 0; i < userDef.length; i++)
	{
		if (userChosen == userDef[i].UserName)
		{
			actorId = userDef[i].UserId;
		}
	}
	var url = j2eServerConnector;
	var data = {
		"s_cmd": "inviteUser",
//		checkAll: $("#checkAll").checked,
		checkAll: false,
		permissionLevel: $("#permissionsList").val(),
		userLoginName: user,
		actorId: actorId,
		userChosen: userChosen,
		permissionLevelId: $("#usersDefinition").val(),
		listId: getQuerystring("listId", ""),
		folderId: getQuerystring("folderId", ""),
		fileId: getQuerystring("fileId", ""),
		itemId: getQuerystring("itemId", ""),
		allowExpiryDate: false,
		type: '${permType}',
		expiryDate: "",
		withNotification: getQuerystring("fromPatterns", "")
	};
	CallWebMethod(url, data, function (retVal)
	{
		
			GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
			setTimeout(function ()
			{
				window.parent.CloseDialog(0);
			}, 1000);
		
	}, function (fail) {
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}
