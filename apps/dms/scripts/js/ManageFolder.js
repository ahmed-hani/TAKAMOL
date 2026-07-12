var allowMultiContentTypes;

$(document).ready(function ()
		{	$("#MainDiv").show();
	document.getElementById('ctl00').addEventListener('keypress', function (event)
	{
		if (event.keyCode == 13)
		{
			event.preventDefault();
			SaveFolder();
		}
	});
	var folderId = getQuerystring('folderId');
	var mod = getQuerystring('mode').toLowerCase();
	if (mod == "edit")
	{
		var propData = {
			nodeId: folderId,
			nodeType: "folder",
			"s_cmd": "getnodeprop"
		};
		CallWebMethod(j2eServerConnector, propData, function (retVal)
		{
			allowMultiContentTypes = retVal.d.allowMultiContentType;
			$("#txtName").val(retVal.d.folderName);
			$("#hfName").val(retVal.d.folderName);
			$("#txtNameAR").val(retVal.d.folderNameAR);
			$("#hfNameAR").val(retVal.d.folderNameAR);
			var $radios = $('input:radio[name=multiContentType]');
			if (allowMultiContentTypes == "0")
			{
				$radios.filter('[value=0]').prop('checked', true);
			}
			else
			{
				$radios.filter('[value=1]').prop('checked', true);
			}
		});
	}
	$("#btnSave").click(function ()
	{
		// window.parent.showLoading();
		SaveFolder();
	});
	$("#txtName").focus();
	//window.parent.hideLoading();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function SaveFolder()
{
	// setTimeout(function () {
	
	var FolderName = $("#txtName").val();
	var FolderNameAR = $("#txtNameAR").val();
	var multiContentType = $("input[name='multiContentType']:checked").val();
	var folderPermission = $("input[name='folder_permission']:checked").val();
	var hfName = (getQuerystring('mode').toLowerCase() == "edit" ? $("#hfName").val() : FolderName);
	var hfNameAR = (getQuerystring('mode').toLowerCase() == "edit" ? $("#hfNameAR").val() : FolderNameAR);
	var restrictedChars = getRestrictedChars();
	var isContent=$("input[name='iscontent']:checked").val();
	if($("input[name='iscontent']:checked").val()==0)
	{
		isContent=1;
	}
	else
	{
		isContent=0;
	}
	$("#nameNotif").html('');
	$("#txtName").css('border-color', '');
	$("#nameNotifAR").html('');
	$("#txtNameAR").css('border-color', '');
	if (FolderName == "")
	{
		$("#nameNotif").html(resources_YouCantLeaveThisBlank);
		$("#txtName").css('border-color', 'red');
		$("#txtName").focus();
		// window.parent.hideLoading();
		return false;
	}
	if (FolderName.length > 250)
	{
		window.parent.alertMessage(resources_Warning, "${tr.FolderNameTooLong}", resources_Ok);
		$("#txtName").focus();
		$("#txtName").css('border-color', 'red');
		//    window.parent.hideLoading();
		return false;
	}
	if (FolderNameAR == "")
	{
		$("#nameNotifAR").html(resources_YouCantLeaveThisBlank);
		$("#txtNameAR").css('border-color', 'red');
		$("#txtNameAR").focus();
		// window.parent.hideLoading();
		return false;
	}
	if (FolderNameAR.length > 250)
	{
		window.parent.alertMessage(resources_Warning, "${tr.FolderNameTooLong}", resources_Ok);
		$("#txtNameAR").focus();
		$("#txtNameAR").css('border-color', 'red');
		//    window.parent.hideLoading();
		return false;
	}
	for (var i = 0; i < restrictedChars.length; i++)
	{
		if (FolderName.indexOf(restrictedChars[i]) > -1)
		{
			window.parent.alertMessage(resources_Warning, resources_TheFileOrFolderName + FolderName + resources_InvalidCharacters, resources_Ok);
			var strLength = $("#txtName").val().length * 2;
			$("#txtName").focus();
			$("#txtName")[0].setSelectionRange(strLength, strLength);
			$("#txtName").css('border-color', 'red');
			//    window.parent.hideLoading();
			return false;
		}
	}
	callME(FolderName, multiContentType, folderPermission,isContent,FolderNameAR);
}

function callME(FolderName, multiContentType, folderPermission,isContent,FolderNameAR)
{
	return $.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		//      contentType: "application/json; charset=utf-8",
		data:
		{
			folderPerm: folderPermission,
			parentFolderId: getQuerystring('folderId'),
			folderName: FolderName,
			folderNameAR: FolderNameAR,
			allowMultiContentType: multiContentType,
			isContent:isContent,
			isEditMode: (getQuerystring('mode').toLowerCase() == "edit" ? true : false),
			"s_cmd": "SaveFolder"
		},
		dataType: "json",
		async: false,
		success: function (retVal)
		{
			if (retVal.d == "1")
			{
				$("#hfName").val(FolderName);
				$("#hfNameAR").val(FolderNameAR);
				var tree = window.parent.$("#jstree");
				tree.jstree(true);
				window.parent.$("#jstree").jstree("deselect_all");
				/*window.parent.$("#jstree").on("refresh.jstree", function ()
				{  window.parent.$('#jstree').jstree("refresh"); 
					tree.jstree("select_node", retVal.childNodeId);
				});
				window.parent.$('#jstree').jstree("refresh");*/
				window.parent.CloseDialog(0);
			}
			else
			{
				var data = retVal.d;
				if (data == "Exist")
				{
					window.parent.hideLoading();
					window.parent.alertMessage(resources_Warning, resources_CabinetAlreadyExists, resources_Ok);
				}
				else
				{
					//  window.parent.hideLoading();
					if (data == "ExistRecycleBin")
					{
						var url = "apps/dms/templates/FolderExist/FolderExistOptions.html" + "?UseFM=yes" + "&oldName=" + $("#txtName").val() + "&parentFolder=" + getQuerystring('folderId') + "&MCType=" + multiContentType;
						window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '550', '250', "${tr.FileAlreadyExist}", null, function () {}, true);
					}
				}
			}
		},
		error: function (response)
		{
			//  window.parent.hideLoading();
			window.parent.alertMessage(resources_Warning,"${tr.PermissionError}", resources_Ok);
		}
	});
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}