$(document).ready(function ()
{
	var toolBarButtonHtml = " <li class='dialog-input-button' onclick='InviteUser();'> <a><i class='icon fa fa-lg Invite'></i> ${tr.Invite}</a> </li> <li class='dialog-input-button SeparatorBorder' onclick='DeletePermission();'> <a><i class='icon fa fa-lg DeleteUser'></i> ${tr.DeleteUser}</a> </li>";
	$("#toolBarButtons").html(toolBarButtonHtml);
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});





var isFavoritesListShown = false;
function OpenFavoritesList() {
    if (!isFavoritesListShown) {
    	$("#favoritesTreeContainer").stop()
        $("#favoritesTreeContainer").slideDown("medium");
        isFavoritesListShown = true;
    } else {
    	$("#favoritesTreeContainer").stop()
        $("#favoritesTreeContainer").slideUp("medium");
        isFavoritesListShown = false;
    }
}


function InviteUser()
{
	
	var url = "apps/dms/templates/Permissions/InviteUserPermission.html&isEdit=0&permType="
		+getQuerystring("permType","")
		+"&itemObjId="+getQuerystring("itemObjId", "")
		+"&itemId="+getQuerystring("itemId", "")
		+"&TableName=DMSHDS_PERMLVL&permType=item&DBName=DMS&UseFM=yes&listId=" + getQuerystring("listId", "") 
		+ "&folderId=" + getQuerystring("folderId", "") 
		+ "&fileId=" + getQuerystring("fileId", "") 
		+ "&hdsDataLstKey=" + getQuerystring("hdsDataLstKey", "") 
		+ "&fromPatterns=" + getQuerystring("fromPatterns", "") 
		+ "&itemPRF="+getQuerystring("itemPRF","");
	if(parent.window && parent.window.location.href.indexOf('ManagePatternsPage')!=-1 )
	{
		parent.OpenDialog('DialogIframe', 'DialogDiv', url, window.innerWidth, window.innerHeight, resources_Invite, false, function ()
				{
					window.location.href = window.location.href;
				}, true);		
	}
	else
	{
		OpenDialog('DialogIframe', 'DialogDiv', url, window.innerWidth, window.innerHeight, resources_Invite, false, function ()
				{
					window.location.href = window.location.href;
				}, true);		
		
	}
	

}

function EditPermission(loginName, permDkey)
{
	loginName = loginName.replace('${tr.ROLE}','ROLE');
	loginName = loginName.replace('${tr.USER}','USER');
	
	var url = "apps/dms/templates/Permissions/AddEditPermission.html&UseFM=yes&DBName=DMS&permType="+getQuerystring("permType","")+"&itemObjId="+getQuerystring("hdsDataLstKey", "")+"&itemId="+getQuerystring("itemId", "")+"&loginName=" + loginName + "&TableName=DMSHDS_PERMLVL&isEdit=1&permission=" + permDkey + "&listId=" + getQuerystring("listId", "") + "&folderId=" + getQuerystring("folderId", "") + "&fileId=" + getQuerystring("fileId", "") + "&fromPatterns=" + getQuerystring("fromPatterns", "");
	if(parent.window && parent.window.location.href.indexOf('ManagePatternsPage')!=-1 )
	{
		parent.OpenDialog('DialogIframe', 'DialogDiv', url, '450', '300', resources_Edit, false, function ()
				{
					window.location.href = window.location.href;
				}, true);		
	}
	else
	{
		OpenDialog('DialogIframe', 'DialogDiv', url, '450', '300', resources_Edit, false, function ()
				{
					window.location.href = window.location.href;
				}, true);		
	}
	

}

function DeletePermission()
{
	var ids = [];
	var deleteChk = document.getElementById('permissionBaseGrid').contentWindow.document.getElementsByClassName('deleteChk');
	for(var i=0;i<deleteChk.length;i++){
		if($(deleteChk[i]).is(":checked")){
			ids.push($(deleteChk[i]).data("id"));
		}
	}
	// $(".deleteChk").each(function ()
	// {
	// 	if ($(this).is(":checked"))
	// 	{
	// 		ids.push($(this).val());
	// 	}
	// });
	if (ids.length == 0)
	{
		window.parent.parent.alertMessage("${tr.SelectRoleUser}", "${tr.PleaseSelectUserRole}");
		return false;
	}
	window.parent.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, true, function ()
	{
		var url = j2eServerConnector;
		var data = {
			"s_cmd": "DeleteUserFromFolderPermission",
			usersLoginName: ids,
			listId: getQuerystring("listId", ""),
			folderId: getQuerystring("folderId", ""),
			fileId: getQuerystring("fileId", ""),
			itemObjId: getQuerystring("itemObjId", ""),
			hdsDataLstKey : getQuerystring("hdsDataLstKey", "") ,
			itemPRF : getQuerystring("itemPRF",""),
			permType : getQuerystring("permType",""),
			withNotification: getQuerystring("fromPatterns", "")
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "1")
			{
				window.parent.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
				window.location.href = window.location.href;
			}
		}, function (fail) {});
	});
}

function StopInheritance()
{
	var url = "PermissionsList.html/StopInheritancePermission";
	var data = JSON.stringify(
	{
		listId: getQuerystring("listId", ""),
		folderId: getQuerystring("folderId", ""),
		fileId: getQuerystring("fileId", ""),
		withNotification: getQuerystring("fromPatterns", "")
	});
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d == "")
		{
			window.location.href = window.location.href;
		}
	}, function (fail) {});
}

function RestoreInheritance()
{
	var url = "PermissionsList.html/RestoreInheritancePermission";
	var data = JSON.stringify(
	{
		listId: getQuerystring("listId", ""),
		folderId: getQuerystring("folderId", ""),
		fileId: getQuerystring("fileId", ""),
		withNotification: getQuerystring("fromPatterns", "")
	});
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d == "")
		{
			window.location.href = window.location.href;
		}
	}, function (fail) {});
}
