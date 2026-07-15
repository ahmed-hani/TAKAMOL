var obj = parent.itemObj;
if (obj == null) {
	var toolbar = parent.window.document.getElementById("FileIdHidden").value;
} else {
	var toolbar = obj.toolbar;
}

var data = [];
if (toolbar.indexOf("A") >= 0) {
	data.push({
		"Function" : "AddUsers()",
		"Image" : "AddOwner.svg",
		"FunctionType" : "Javascript",
		"Name" : "AddUser",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.AddUser}"
	});
	 
	data.push({
		"Function" : "UserProperties()",
		"Image" : "Draft.svg",
		"FunctionType" : "Javascript",
		"Name" : "UserProperties",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.User Properties}"
	});
	
	data.push({
		"Function" : "TransactionAssignment()",
		"Image" : "shuffle.svg",
		"FunctionType" : "Javascript",
		"Name" : "TransactionAssignment",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.TransactionAssignment}"
	});
}
 if (toolbar.indexOf("S") >= 0) {
	data.push({
		"Function" : "save()",
		"Image" : "Save.svg",
		"FunctionType" : "Javascript",
		"Name" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Save}"
	});
};

if (toolbar.indexOf("U") >= 0) {
	data.push({
		"Function" : "saveUser()",
		"Image" : "Save.svg",
		"FunctionType" : "Javascript",
		"Name" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Save}"
	});
	
	// mfd - issue m636 >
	data.push({
        "Function" : "AddNewUser()",
        "Image" : "AddOwner.svg",
        "FunctionType" : "Javascript",
        "Name" : "New",
        "Parameters" : " ",
        "ParentId" : " ",
        "Text" : "${tr.AddNewUser}"
    });
	// mfd - issue m636 <
	
	data.push({
        "Function" : "CloseWindow()",
        "Image" : "close-window.svg",
        "FunctionType" : "Javascript",
        "Name" : "New",
        "Parameters" : " ",
        "ParentId" : " ",
        "Text" : "${tr.Close}"
    });
};
if (toolbar.indexOf("D") >= 0) {
	data.push({
		"Function" : "Delete()",
		"Image" : "Delete.svg",
		"FunctionType" : "Javascript",
		"Delete" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Delete}"
	});
};

if (toolbar.indexOf("T") >= 0) {
	data.push({
		"Function" : "TransactionAssignmentTo()",
		"Image" : "shuffle.svg",
		"FunctionType" : "Javascript",
		"Delete" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.TransactionAssignment}"
	});
};


 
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
 
function UserProperties() {
	var secrt = parent.window.document.getElementById("isSecratery").value;
	var selectedRow = table.rows('.selected').data();
	var data = selectedRow[0];
	if (data.length == 0||data==undefined) {
		Alert(resources_SelectOneRow);
	} else {
		var viewName;
		if(secrt == 'true'){
			viewName = 'CSUSERROLES_SECRETARY';
		}else{
			viewName = 'CSUSERROLES';
		}
		window.top.OpenWindow(
						"DialogIframe",
						"DialogDiv",
						"ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&DBName=dPortal&FolderView="+viewName+"&DKEY="
								+ data['DKEY'] + "&parentFrame=" + window.name,
						$(window.parent).width(), $(window.parent).height(),
						"${tr.Edit} - ("+ data['FIRSTNAME_AR'] + " " +data['LASTNAME_AR']+")", false, false, null, window.name);
	}
}


 
function AddUsers() {
	var id = parent.window.document.getElementById("structureIdHidden").value;

	var itemObjJson = {};
	itemObjJson.id = id;
	itemObjJson.toolbar = "U";

	var win = window.top;
	win.itemObj = itemObjJson;
	var insertWindow = window.top
			.OpenWindow(
					"DialogIframe",
					"DialogDiv",
					"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CSUSER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementEmplyee_Addon.js&Where=dkey not in (select userkey  from csuserroles where rolekey  = "
							+ id + ")", $(window.parent).width() - 350, $(
							window.parent).height() - 70, "${tr.Add}", false,
					false, RefreshGrid, window.name);

	win.closeWindow = function() {
		win.CloseDialog();
	};
}

function EditGroup() {
	var selectedRow = table.rows('.selected').data();

	if (selectedRow.length > 1) {
		window.top.Alert("${tr.SelectOnly1Record}")
	} else {
		for (var i = 0; i < selectedRow.length; i++) {
			window.top.OpenWindow("DialogIframe", "DialogDiv",
					"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecordManager.htm&DBName="
							+ "${DBName}" + "&TableName=" + "${TableName}"
							+ "&parentFrame=" + window.name + "&Code="
							+ selectedRow[0].DKEY, $(window.parent).width(), $(
							window.parent).height(), "${tr.Modify}", false,
					false, RefreshGrid, window.name);
		}
	}

}

 
function save() {
	var obj = parent.itemObj;
	var roleId = [];
	var selectedRow = table.rows('.selected').data();
	for (var i = 0; i < selectedRow.length; i++) {
		roleId.push(selectedRow[i].NAME)
	}

	// ShowMask();
	var data = JSON.stringify({
		token : $("#TokenHidden").val(),
		parentRole : obj.id,
		selectedstructure : roleId.join(",")
	});
	var url = "CTSC?C=savetreestructure";
	CallWebMethod(url, data, closeWindow, function(data) {
		// HideMask();
		// refreshGroupTree();
		// window.frames[frameName].RemoveSelectedRow();
	}, function(error) {
		// HideMask();
	}, false);

	// window.close;

}

function saveUser() {
	var obj = parent.itemObj;
	var userId = [];
	var selectedRow = table.rows('.selected').data();
	for (var i = 0; i < selectedRow.length; i++) {
		userId.push(selectedRow[i].DKEY)
	}
	// ShowMask();
	var data = JSON.stringify({
		token : $("#TokenHidden").val(),
		roleId : obj.id,
		selectedUsers : userId.join(",")
	});
	var url = "CTSC?C=saveusertorolebysendingroleid";
	CallWebMethod(url, data, closeWindow, function(data) {
	}, function(error) {
	}, false);

}

function deleteUser() {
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
	var url = "CTSC?C=deleteroleuser";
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
// mfd - issue m636 >
function AddNewUser(){
//	var idqqq = parent.window.document.getElementById("structureIdHidden").value;
    var obj = parent.itemObj;
    roleId = obj.id;
    window.top.OpenWindow("DialogIframe","DialogDiv",
        "ShowPage?Template=apps/ctsc/templates/StructureUsersFormManager.html&UseFM=yes&RoleId="+roleId, 
        $(window.parent).width() - 350,
        $(window.parent).height() - 300, 
        "${tr.AddNewUser}", false,false, RefreshGrid, window.name);
}
//mfd - issue m636 <

function TransactionAssignment(){
	var id = parent.window.document.getElementById("structureIdHidden").value;
	var itemObjJson = {};
	itemObjJson.id = id;
	itemObjJson.toolbar = "T";
	var win = window.top;
	win.itemObj = itemObjJson;
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length > 1) {
		Alert(resources_SelectOnlyOneRow);
	} else {
		var data = selectedRow[0];
		if (data == undefined) {
			Alert(resources_SelectOneRow);
		} else {
			win.OpenWindow(
							"DialogIframe",
							"DialogDiv",
							"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CTS_FOLDER_TRANSFER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementEmplyee_Addon.js&Where=TRANSFER_TO ='" 
							+ data['USERCODE'] + "' AND TRANSFER_STATUS IN('Inbox' , 'Created') AND TRANSFER_TO_DEPT= '" + data['NAME']+"'",
							$(window.parent).width(), $(window.parent).height(),
							"${tr.TransactionAssignment}", false, false, RefreshGrid, window.name);
		}
	}
}


function TransactionAssignmentTo() {
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length >= 1) {
		var role = selectedRow[0].TRANSFER_TO_DEPT;
		
		 var fldrId = [];
		 for (var i = 0; i < selectedRow.length; i++) {
			fldrId.push(selectedRow[i].FOLDER_ID);
		 }
		window.parent.parent.selectUsersByRoleWithoutSelectedUser(resources_Transfere_To,
				function(inputValue) {
					var data = JSON.stringify({
						roleId : role,
						selectedUser : selectedRow[0].TRANSFER_TO,
						folderId : fldrId.join(","),
						takenUser : inputValue
					});
					var url = "CTSC?C=transactionassignmentto";
					CallWebMethod(url, data, function(data) {
						if (data.STATUS == 'ERROR') {
							alert(data.MESSAGE);
						} else {
							RefreshGrid();
						}
					}, function(error) {
					}, false);
				},null,role,selectedRow[0].TRANSFER_TO,selectedRow[0].FOLDER_ID);
	} else {
		window.parent.ShowAlert('error', resources_Warning,
				resources_SelectOneRow);
	}
}

function CloseWindow() {
	var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length > 0 ){
		 window.parent.ShowConfirmation( 	'',"${tr.SureToCloseWindow}", 
											function () {
												 window.top.CloseDialog();
												 parent.$(".ui-state-default").css('visibility','visible');
											},
											function () {
												return false;
											}
								        );
		 
		
	 } else {
		 window.top.CloseDialog();
		 parent.$(".ui-state-default").css('visibility','visible');
	 }
	
}