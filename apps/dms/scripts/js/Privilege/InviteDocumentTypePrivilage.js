$(document).ready(function(){
	fillNodeCategory();
});
function InviteUser()
{
 
	if ($("#fromOrg_real").val() == "" || $("#toOrg_real").val() == "" || $("#roleCategory").val() == "")
	{
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_SelectPermission, resources_Ok);
		return false;
	}
	var data = {
		categoryChosen: $("#roleCategory").val(),
		fromOrg: $("#fromOrg_real").val(),
		toOrg: $("#toOrg_real").val()
	};
	var postedData = JSON.stringify(data);
	$.ajax({
		url: 'DMSC?s_cmd=inviteDocumentTypePrivilege',
		cache: false,
		async: false,
		data:{"data" :postedData},
		success: function(data) {
			GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
			setTimeout(function ()
			{
				window.parent.CloseDialog(0);
			}, 1000);
		}
	});
}
function fillNodeCategory(){
	var data =  {
		'fromOrg' : $("#fromOrg_real").val()
	}
	var postedData = JSON.stringify(data);
	$.ajax({
		url: 'DMSC?s_cmd=GetCategoryByOrganizationId',
		cache: false,
		async: false,
		data:{"data" :postedData},
		success: function(data) {
			$("#roleCategory").html("<option>${tr.SelectCategory}</option>");
			for(var i=0;i<data.Category.length;i++){
				$("#roleCategory").append("<option value='"+data.Category[i].docTypeId+"'>"+data.Category[i].docTypeName+"</option>");
			}
		}
	});
}
function CancelDialog()
{
	window.parent.CloseDialog(0);
}
