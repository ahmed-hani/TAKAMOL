var table;
$(document).ready(function(){
	window.parent.hideLoading();
});
function innerDone(innerTable)
{
	window.parent.hideLoading();
}
function Invite()
{
	
	var url = "apps/dms/templates/Privilege/InviteDocumentTypePrivilage.html&isEdit=0&permType="
		+getQuerystring("permType","")
		+"&itemObjId="+getQuerystring("itemObjId", "")
		+"&itemId="+getQuerystring("itemId", "")
		+"&TableName=DMSHDS_PERMLVL&permType=item&DBName=DMS&UseFM=yes&listId=" + getQuerystring("listId", "") 
		+ "&folderId=" + getQuerystring("folderId", "") 
		+ "&fileId=" + getQuerystring("fileId", "") 
		+ "&hdsDataLstKey=" + getQuerystring("hdsDataLstKey", "") 
		+ "&fromPatterns=" + getQuerystring("fromPatterns", "") 
		+ "&itemPRF="+getQuerystring("itemPRF","");
	if(parent.window && parent.window.location.href.indexOf('ManagePatternsPage') !=-1)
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

function DeletePrivilege()
{
	var ids = [];
	var deleteChk = document.getElementById('privilegeBaseGrid').contentWindow.document.getElementsByClassName('deleteChk');
	for(var i=0;i<deleteChk.length;i++){
		if($(deleteChk[i]).is(":checked")){
			ids.push($(deleteChk[i]).data("id"));
		}
	}
	// $(".deleteChk").each(function ()
	// {
	// 	if ($(this).is(":checked"))
	// 	{
	// 		ids.push($(this).data("id"));
	// 	}
	// });
	if (ids.length == 0)
	{
        window.parent.parent.alertMessage("${tr.SelectRoleUser}", "${tr.PleaseSelectUserRole}");
		return false;
	}
	window.parent.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, true, function ()
	{
		var data =  {
			'privilegeIds' : ids
		}
		var postedData = JSON.stringify(data);
		$.ajax({
			url: 'DMSC?s_cmd=DeletePrivilegeById',
			cache: false,
			async: false,
			data:{"data" :postedData},
			success: function(data) {
				console.log(data);
				if (data.d == "1"){
					window.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
					window.location.href = window.location.href;
				}
			}
		});
	});
}