var obj = parent.itemObj;
if (obj == null) {
	var toolbar = parent.window.document.getElementById("FileIdHidden").value;
} else {
	var toolbar = obj.toolbar;
}
;

var data = [];
if (toolbar.indexOf("A") >= 0) {
	data.push({
		"Function" : "Escalation()",
		"Image" : "AddOwner.svg",
		"FunctionType" : "Javascript",
		"Name" : "AddUser",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Escalation}"
	});
	 
	data.push({
		"Function" : "UpdatPROCSDURE()",
		"Image" : "Draft.svg",
		"FunctionType" : "Javascript",
		"Name" : "UserProperties",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.UpdateEscalation}"
	});
	data.push({
		"Function" : "AddPROCSDURE()",
		"Image" : "Draft.svg",
		"FunctionType" : "Javascript",
		"Name" : "UserProperties",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Add}"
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
		"Function" : "AddBRANCHESCLATION()",
		"Image" : "AddOwner.svg",
		"FunctionType" : "Javascript",
		"Name" : "AddUser",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Add}"
	});
	 
	
	data.push({
		"Function" : "UpdatESCLATION()",
		"Image" : "Draft.svg",
		"FunctionType" : "Javascript",
		"Name" : "UserProperties",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.UpdateEscalation}"
	});
	data.push({
		"Function" : "DeleteEsclation()",
		"Image" : "Delete.svg",
		"FunctionType" : "Javascript",
		"Delete" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Delete}"
	});
	// mfd - issue m636 <
};
if (toolbar.indexOf("D") >= 0) {
	data.push({
		"Function" : "DeleteProcedure()",
		"Image" : "Delete.svg",
		"FunctionType" : "Javascript",
		"Delete" : "Save",
		"Parameters" : " ",
		"ParentId" : " ",
		"Text" : "${tr.Delete}"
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

function DeleteProcedure() {

	var selectedRow = table.rows('.selected').data();
	
	if (selectedRow.length > 0) {

		var procedureIds = [];
		for (var i = 0; i < selectedRow.length; i++) {
			procedureIds.push(selectedRow[i].DKEY)
		}

		window.parent.parent.ShowConfirmation(resources_Delete,
				resources_DeleteConfirmation, function() {

					var data = JSON.stringify({
						token : $("#TokenHidden").val(),
						dKeys : procedureIds.join(",")
					});

					var url = "CTSC?C=softdeletebranchprocedure";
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
 
function DeleteEsclation() {

	var selectedRow = table.rows('.selected').data();
	
	if (selectedRow.length > 0) {

		var esclationIds = [];
		for (var i = 0; i < selectedRow.length; i++) {
			esclationIds.push(selectedRow[i].DKEY)
		}

		window.parent.parent.ShowConfirmation(resources_Delete,
				resources_DeleteConfirmation, function() {

					var data = JSON.stringify({
						token : $("#TokenHidden").val(),
						dKeys : esclationIds.join(",")
					});

					var url = "CTSC?C=softdeleteesclation";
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

function UpdatESCLATION() {
	
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length == 0) {
		Alert(resources_SelectOneRow);
	} else {
		
		var data = selectedRow[0]; 
		var url = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&PROCEDURE_ID="+GetQueryString('PROCEDURE_ID')+"&UseFM=yes&UseDF=yes&JSADDON=apps/ctsc/scripts/addons/ManageEscalation_Addon.js&DBName=CTS&FolderView=CTS_BRANCH_ESCLATION&DKEY=" + data['DKEY'] + "&parentFrame=" + window.name
		window.OpenWindow("DialogIframe","DialogDiv",url, $(window.parent).width() - 760, 690,"${tr.Modify}", false, false, RefreshGrid, window.name);		
	}
}


function UpdatPROCSDURE() {
	
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length == 0) {
		Alert(resources_SelectOneRow);
	} else {
		
		var data = selectedRow[0]; 
		var url  = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&DBName=CTS&FolderView=BRANCH_PROCSDURE&DKEY="+ data['DKEY']+ "&parentFrame=" + window.name;
		window.top.OpenWindow("DialogIframe","DialogDiv",url, $(window.parent).width() - 350, $(window.parent).height()- 70,
				"${tr.Modify} - ( " + data['PROCEDURE_NAME'] + " )", false, false, RefreshGrid, window.name);	
	}
}


function AddPROCSDURE() {
	var url  = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&DBName=CTS&FolderView=BRANCH_PROCSDURE&DKEY=0"+ "&parentFrame=" + window.name;
	window.top.OpenWindow("DialogIframe","DialogDiv",url, $(window.parent).width() - 350, $(window.parent).height()- 70,
			"${tr.Add}", false, false, RefreshGrid, window.name);		
}

function AddBRANCHESCLATION() {
		var url = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&PROCEDURE_ID="+GetQueryString('PROCEDURE_ID')+"&iconsToDisplay=0&UseFM=yes&&UseDF=yes&JSADDON=apps/ctsc/scripts/addons/ManageEscalation_Addon.js&DBName=CTS&FolderView=CTS_BRANCH_ESCLATION&DKEY=0&parentFrame=" + window.name
		window.OpenWindow("DialogIframe","DialogDiv",url, $(window.parent).width() - 760, 690,"${tr.Add}" , false, false, RefreshGrid, window.name);		
}
 

function Escalation() {
	
	var selectedRow = table.rows('.selected').data();
	
	if (selectedRow.length == 0) {
		Alert(resources_SelectOneRow);
	} else {

		var data = selectedRow[0];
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
						"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&PROCEDURE_ID=" + data['DKEY'] + "&NodeName=CTS_BRANCH_ESCLATION&iconsToDisplay=0&UseFM=yes&"
								+ "hideToolbar=true&JSADDON=apps/ctsc/scripts/addons/OrganizationManagementProcdures_Addon.js&Where"
								+ "=PROCEDURE_ID = " + data['DKEY'] + " AND IS_DELETED is null ", $(
								window.parent).width() - 300, $(window.parent)
								.height(), "${tr.Add} - ( " + data['PROCEDURE_NAME'] + " )", false, false,
						RefreshGrid, window.name);

		win.closeWindow = function() {
			win.CloseDialog();
		};

	}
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
        "ShowPage?Template=apps/ctsc/templates/StructureOrganizationProcdures.html&UseFM=yes&RoleId="+roleId, 
        $(window.parent).width() - 350,
        $(window.parent).height() - 300, 
        "${tr.AddNewUser}", false,false, RefreshGrid, window.name);
}
//mfd - issue m636 <
