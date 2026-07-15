var obj = parent.itemObj;
if (obj == null) {
	var toolbar = parent.window.document.getElementById("FileIdHidden").value;
} else {
	var toolbar = obj.toolbar;
}

var data = [];
data.push({
	"Function" : "DeleteUser()",
	"Image" : "AddOwner.svg",
	"FunctionType" : "Javascript",
	"Name" : "DeleteUser",
	"Parameters" : " ",
	"ParentId" : " ",
	"Text" : "${tr.DeleteUser}"
});

var rootUl = document.createElement("ul");
rootUl.id = "site-toolbarId";
rootUl.setAttribute("class", "site-toolbar");
$("#tb_Actions").prepend($(rootUl));
CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

var menus = [];

for (var i = 0; i < data.length; i++) {
	var image = data[i].Image;
	var newContextMenu = {
		title : "<a href='#'> <img class='icon' src='apps/ctsc/css/Resources/Images/"
				+ image + "'/> " + data[i].Text + "</a>",
		cmd : data[i].Function
	};
	menus.push(newContextMenu);
}

function Delete() {
	var role = parent.window.document.getElementById("structureIdHidden").value;
	var userId = [];
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length > 0) {
		var Ids = [];
		for (var i = 0; i < selectedRow.length; i++) {
			Ids.push(selectedRow[i].USERDKEY);
		}
		window.parent.parent.ShowConfirmation(resources_Delete,
				resources_DeleteConfirmation, function() {
					// ShowMask();
					var data = JSON.stringify({
						token : $("#TokenHidden").val(),
						roleId : role,
						selectedUsers : Ids.join(",")
					});
					var url = "CTSC?C=deleteroleuser";
					CallWebMethod(url, data, function(data) {
						if (data.STATUS == 'ERROR') {
							alert(data.MESSAGE);
						} else {
							RefreshGrid();
						}
					}, function(error) {

					}, false);
				});
	} else {
		window.parent.ShowAlert('error', resources_Warning,
				resources_SelectAtLeastOneRow);
	}
}

function DeleteUser() {
	var role = parent.window.document.getElementById("structureIdHidden").value;
	var userId = [];
	var selectedRow = table.rows('.selected').data();

	for (var i = 0; i < selectedRow.length; i++) {
		userId.push(selectedRow[i].USERDKEY)
	}
	// ShowMask();
	var data = JSON.stringify({
		token : $("#TokenHidden").val(),
		roleId : role,
		selectedUsers : userId.join(",")
	});
	var url = "CTSC?C=softdeleteroleuser";
	CallWebMethod(url, data, RefreshGrid, function(data) {
	}, function(error) {
	}, false);

}

function closeWindow() {
	parent.closeWindow();
}

function RefreshGrid() {
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
}
