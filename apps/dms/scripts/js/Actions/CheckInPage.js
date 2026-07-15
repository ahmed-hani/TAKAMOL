var commentData ;

$(document).ready(function () {	 
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});
function CancelDialog() {
	window.parent.CloseDialog(0);
}



function SaveButton_Click() {
	window.parent.showLoading();
	
	if (getQuerystring("multi", "") == 1) {
		commentData = {
			"itemIds" : [ sessionStorage.getItem("checkInItems") ],
			"comment" : $("#AddCommentTextBox").val(),
			"nodeId" : $("li[class=active]", window.parent.document).attr("id")
					.split("_")[1],
			"s_cmd" : "checkin_click"
		};
	} else {
		commentData = {
			"itemIds" : [ getQuerystring("itemId") ],
			"comment" : $("#AddCommentTextBox").val(),
			"nodeId" : $("li[class=active]", window.parent.document).attr("id")
					.split("_")[1],
			"s_cmd" : "checkin_click"
		};
	}
	
	
	 CallWebMethod(j2eServerConnector, commentData, function(retVal) {
			if (retVal.d == "") {
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Finish,
						resources_CheckInSuccess, resources_Ok);
			} else {
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, retVal.d.replace(
						"</checkedoutbyother>",
						resources_FailedThisFileIsCheckedOutByAnother).replace(
						"</nopermission>", resources_NoPermissions).replace(
						"</notcheckedout>", resources_NotCheckedOut).replace(
						"</requiredfields>", resources_CheckInRequiredFields),
						resources_Ok);
			}
	 	}, function(retVal) {
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, retVal.responseText, resources_Ok);

			}) ;
	
	CancelDialog();
	window.parent.ReBuildGridInActiveTab();
}