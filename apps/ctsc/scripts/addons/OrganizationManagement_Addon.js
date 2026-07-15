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
	
	if("${se.cts_amana_admin}" == "true")
	{
		data.push({
			"Function" : "SearchRules()",
			"Image" : "Organization.svg",
			"FunctionType" : "Javascript",
			"Name" : "AddUser",
			"Parameters" : " ",
			"ParentId" : " ",
			 "Text" : "${tr.Search_Assign_Structure}" //skl - issue m596
		});
	}
	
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
		"Function" : "EditUser()",
		"Image" : "Draft.svg",
		"FunctionType" : "Javascript",
		"Name" : "EditUser",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.EditUser}"
	});
}
if (toolbar.indexOf("M") >= 0) {
	data.push({
		"Function" : "EditGroup()",
		"Image" : "Edit.svg",
		"FunctionType" : "Javascript",
		"Name" : "Edit",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "Edit"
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

if (toolbar.indexOf("R") >= 0) {
	data.push({
		"Function" : "addRoot()",
		"Image" : "Save.svg",
		"FunctionType" : "Javascript",
		"Delete" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Add}"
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

// /*mab*/
// function Delete()
// {
// var selectedRow = table.rows('.selected').data();
// if (selectedRow.length > 0) {
// var Ids = [];
// for (var i = 0; i < selectedRow.length; i++)
// {
// Ids.push(selectedRow[i].DKEY);
// }
// window.parent.parent.ShowConfirmation(resources_Delete,
// resources_DeleteConfirmation, function ()
// {
// window.parent.parent.ShowMask();
// var data = JSON.stringify({
// token: $("#TokenHidden").val(),
// Ids: Ids,
// dbName:"DPORTAL",
// tableName:"CSUSERROLEVIEW"
// });
// var url = document.getElementById("ActionsUrlHidden").value +
// 'admindeleterecord';
// CallWebMethod(url, data, function (data) {
// window.parent.parent.HideMask();
// RefreshGrid();
// //window.frames[window.name].RemoveSelectedRow();
// }, function (error) {
//            	    	
// window.parent.parent.HideMask();
// },false);
//            	
// RefreshGrid();
// //table.rows('.selected').remove();
// });
// }
// else
// {
// window.parent.ShowAlert('error', resources_Warning,
// resources_SelectAtLeastOneRow);
// }
// }
function UserProperties() {
	var selectedRow = table.rows('.selected').data();
	var data = selectedRow[0];
	if (data.length == 0) {
		Alert(resources_SelectOneRow);
	} else {
		var viewName  = 'CSUSERROLES';
		window.top.OpenWindow(
						"DialogIframe",
						"DialogDiv",
						"ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&DBName=dPortal&FolderView="+viewName+"&DKEY="
								+ data['DKEY'] + "&parentFrame=" + window.name,
						$(window.parent).width(), $(window.parent).height(),
						"${tr.Edit} - ("+ data['FIRSTNAME_AR'] + " " +data['LASTNAME_AR']+")", false, false, null, window.name);
	

	}
}
function AddStructure() {
	var id = parent.window.document.getElementById("structureIdHidden").value;
	id = GetQueryString("Where", "").split("=")[1];

	var itemObjJson = {};
	itemObjJson.id = id;
	itemObjJson.toolbar = "U";

	var win = window.top;
	win.itemObj = itemObjJson;

	var insertWindow = window.top
			.OpenWindow(
					"DialogIframe",
					"DialogDiv",
					"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CSROLE&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=DKEY NOT IN (SELECT ENTITY_ID FROM PSD_CTS.CTS_GROUP_DETAILS WHERE GROUP_ID = "
							+ id + " AND ENTITY_TYPE=1)", $(window.parent)
							.width() - 350, $(window.parent).height() - 70,
					"${tr.Add}", false, false, RefreshGrid, window.name);
	
	win.closeWindow = function() {
		win.CloseDialog();
	};
}

function AddUsers() {
	var id = parent.window.document.getElementById("structureIdHidden").value;

	var branchId = "${se.branch_id}";
	var urll = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&NodeName=CSUSER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagement_Addon.js&Where=dkey not in (select userkey  from csuserroles where rolekey  = "+ id + ")";
	
	if(branchId != "1")
		urll += " AND BRANCH_ID = " + branchId;
		
	var itemObjJson = {};
	itemObjJson.id = id;
	itemObjJson.toolbar = "U";

	var win = window.top;
	win.itemObj = itemObjJson;

	var insertWindow = window.top.OpenWindow("DialogIframe", "DialogDiv",urll, $(window.parent).width() - 350, $(window.parent).height() - 70, "${tr.Add}", false,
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
					"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
							+ "${DBName}" + "&TableName=" + "${TableName}"
							+ "&parentFrame=" + window.name + "&Code="
							+ selectedRow[0].DKEY, $(window.parent).width(), $(
							window.parent).height(), "${tr.Modify}", false,
					false, RefreshGrid, window.name);
		}
	}

}

function addRoot() {
	var obj = parent.itemObj;
	var roleId = [];
	var selectedRow = table.rows('.selected').data();
	for (var i = 0; i < selectedRow.length; i++) {
		roleId.push(selectedRow[i].NAME_EN)
	}

	// ShowMask();
	var data = JSON.stringify({
		token : $("#TokenHidden").val(),
		parentRole : null,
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

function SearchRules() {
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length == 0) {
		Alert(resources_SelectOneRow);
	} else {
		var data = selectedRow[0];
		var insertWindow = window.top
				.OpenWindow("DialogIframe", "DialogDiv",
						"GetRecords?Template=apps/ctsc/templates/Templates/SearchRules.html&usercode="
								+ data['USERCODE'] + "&userId="
								+ data['USERDKEY'] + "", $(window.parent)
								.width() - 500,
						$(window.parent).height(), "${tr.Add}", false,
						false, null, window.name);
	}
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
    var obj = parent.itemObj;
    roleId = obj.id;
    window.top.OpenWindow("DialogIframe","DialogDiv",
        "ShowPage?Template=apps/ctsc/templates/StructureUsersForm.html&UseFM=yes&RoleId="+roleId, 
        $(window.parent).width() - 350,
        $(window.parent).height() - 70, 
        "${tr.AddNewUser}", false,false, RefreshGrid, window.name);
}
function EditUser(){
	var selectedRow = table.rows('.selected').data();
		
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		var data = selectedRow[0];
		console.log(data);
		window.top.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
				+ "dPortal" + "&TableName=" + "CSUSER_EDIT"+ "&CSRFId=" + 
				"${CSRFId}"+ "&Code="+data.USERDKEY+"&Mode=Update&HideToolbar=yes&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}", false, false);
    }
}
//mfd - issue m636 <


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