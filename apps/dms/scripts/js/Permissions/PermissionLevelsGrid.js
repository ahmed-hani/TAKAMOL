var enableMinorVersion = "true";
var canDeleteVersion = "true";

function innerDone(innerTable) {
	window.parent.hideLoading();
}

$(document).ready(function() {

});

function addPermission() {
	var url = "apps/dms/templates/Permissions/PermissionLevelsForm.html&UseFM=yes";
	OpenDialog('DialogIframe', 'DialogDiv', url, '600', '400',
			'${tr.CreateUpdateProfile}', false, function() {$("#PermissionGrid")[0].contentWindow.Reload();}, true);

}

function editPermission(permKey) {
	var url = "apps/dms/templates/Permissions/PermissionLevelsForm.html&UseFM=yes&permKey="+permKey;
	OpenDialog('DialogIframe', 'DialogDiv', url, '600', '400',
			'${tr.CreateUpdateProfile}', false, function() {$("#PermissionGrid")[0].contentWindow.Reload();}, true);
	
}


function delelePermission() {
	var items = $("#PermissionGrid")[0].contentWindow.table.rows('.selected')
			.data();
	if (items.length == 1) {
		var data = {
			"s_cmd" : "deletepermission",
			permissionId : items[0].DKEY
		};
		CallWebMethod("DMSC", data, function(retVal) {
			window.parent.alertMessage(resources_Warning,
					"${tr.DeletePermissionSucess}", resources_Ok);
			$("#PermissionGrid")[0].contentWindow.Reload();
		},

		function(fail) {
			window.parent.alertMessage(resources_Warning, fail.responseText,
					resources_Ok);
			$("#PermissionGrid")[0].contentWindow.Reload();

		});

	} else {
		window.parent.alertMessage(resources_Warning, "${tr.SelectRow}",
				resources_Ok);
		$("#PermissionGrid")[0].contentWindow.Reload();
	}

}
