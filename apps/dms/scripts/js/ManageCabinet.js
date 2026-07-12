$(document).ready(function () {	 
	$("#MainDiv").show();
	document.getElementById('ctl00').addEventListener('keypress', function (event)
	{
		if (event.keyCode == 13)
		{
			event.preventDefault();
			SaveCabinet();
		}
	});
	var folderId = getQuerystring('folderId');
	var mod = getQuerystring('mode').toLowerCase();
	if (mod == "edit")
	{
		$radios = $('input:radio[name=multiContentType]');
		$radios.filter('[value=0]').prop('disabled', true);
		$radios.filter('[value=1]').prop('disabled', true);
		$("#txtNodeId").val(folderId);
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			//contentType: "application/json; charset=utf-8",
			data:
			{
				cabinetId: folderId,
				"s_cmd": "getcabinet"
			},
			dataType: "json",
			async: false,
			success: function (retVal)
			{
				if (retVal.d != "")
				{
					var data = retVal.d;
					var cabnName = data.cabnName;
					var cabnNameAR = data.cabnNameAR;
					var allowContent = data.allowContent;
					var requiredCheckOut = data.requiredCheckOut;
					var verTypeHist = data.verTypeHist;
					var allowMultiContentType = data.allowMultiContentType;
					var contentTypeName = data.contentTypeName;
					var iscontent = data.iscontent;
					var retention = data.retention;
					var relatedColumn = data.relatedColumn;
					 
					$("#txtName").val(cabnName);
					$("#hfName").val(cabnName);
					$("#txtNameAR").val(cabnNameAR);
					$("#hfNameAR").val(cabnNameAR);
					$("#txtRelatedColumn").val(relatedColumn);
					var $radios = $('input:radio[name=allowcntnt]');
					if (allowContent == "No")
					{
						$radios.filter('[value=No]').prop('checked', true);
					}
					else
					{
						$radios.filter('[value=Yes]').prop('checked', true);
					}
					$radios = $('input:radio[name=needcheck]');
					if (requiredCheckOut == "No")
					{
						$radios.filter('[value=No]').prop('checked', true);
					}
					else
					{
						$radios.filter('[value=Yes]').prop('checked', true);
					}
					$radios = $('input:radio[name=multiContentType]');
					if (allowMultiContentType == "0")
					{
						$radios.filter('[value=0]').prop('checked', true);
						$("#versioningFieldSet").hide();
						$("#documentCttypeSelect").hide();
						$("#recordCttypeSelect").show();
						$("#recordCttypeSelect").val(contentTypeName);
					}
					else
					{
						$radios.filter('[value=1]').prop('checked', true);
						$("#versioningFieldSet").show();
						$("#documentCttypeSelect").show();
						$("#recordCttypeSelect").hide();
						$("#documentCttypeSelect").val(contentTypeName);
					}
					$radios = $('input:radio[name=versionhist]');
					if (verTypeHist == "REPLACE")
					{
						$radios.filter('[value=NoVersionning]').prop('checked', true);
					}
					else if (verTypeHist == "MAJ")
					{
						$radios.filter('[value=CreateMajorVersions]').prop('checked', true);
					}
					else if (verTypeHist == "MIN")
					{
						$radios.filter('[value=CreateMajorMinor]').prop('checked', true);
					}
					$radios = $('input:checkbox[name=iscontent]');
					if(iscontent == "1"){
						$radios.prop('checked', true);
					}else{
						$radios.prop('checked', false);
					}
					$("#retentionSelect").val(retention);
				}
			},
			failure: function (response)
			{
				// window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, response.d, resources_Ok);
			}
		});
	}
	else{
		$("#recordCttypeSelect").hide();
		$("#txtNodeTr").css("display", "none");
	}
	$("#btnSave").click(function ()
	{
		// window.parent.showLoading();
		SaveCabinet();
	});
	$("#txtName").focus();
	//window.parent.hideLoading();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function SaveCabinet()
{
	// setTimeout(function () {
	var cabName = $("#txtName").val();
	var cabNameAR = $("#txtNameAR").val();
	var relatedColumn = $("#txtRelatedColumn").val();
	var allowcntntType = $("input[name='allowcntnt']:checked").val();
	var versionHistory = $("input[name='versionhist']:checked").val();
	var needCheckOut = $("input[name='needcheck']:checked").val();
	var isContent=$("input[name='iscontent']:checked").val();
	var multiContentType = $("input[name='multiContentType']:checked").val();
	var defaultCabCtt ;
	var hfName = (getQuerystring('mode').toLowerCase() == "edit" ? $("#hfName").val() : cabName);
	var hfNameAR = (getQuerystring('mode').toLowerCase() == "edit" ? $("#hfNameAR").val() : cabNameAR);
	var parentNode = getQuerystring('parentNode');
	
	var retentionSelect = document.getElementById("retentionSelect");
	var retention = retentionSelect.options[retentionSelect.selectedIndex].value;;
	
	if($("input[name='iscontent']:checked").val()==0)
	{
		isContent=1;
	}
	else
	{
		isContent=0;
	}
	
//	if(getQuerystring('mode').toLowerCase() != "edit" ){
		if($("input[name='multiContentType']:checked").val() == 1)
		{
			var cttSelect = document.getElementById("documentCttypeSelect");
			defaultCabCtt = cttSelect.options[cttSelect.selectedIndex].value;
		}
		else
		{
			var cttSelect = document.getElementById("recordCttypeSelect");
			defaultCabCtt= cttSelect.options[cttSelect.selectedIndex].value;
		}
//	}
	
	var restrictedChars = getRestrictedChars();
	$("#nameNotif").html('');
	$("#txtName").css('border-color', '');
	$("#nameNotifAR").html('');
	$("#txtNameAR").css('border-color', '');
	if (cabName == "")
	{
		$("#nameNotif").html(resources_YouCantLeaveThisBlank);
		$("#txtName").css('border-color', 'red');
		$("#txtName").focus();
		// window.parent.hideLoading();
		return false;
	}
	if (cabNameAR == "")
	{
		$("#nameNotifAR").html(resources_YouCantLeaveThisBlank);
		$("#txtNameAR").css('border-color', 'red');
		$("#txtNameAR").focus();
		// window.parent.hideLoading();
		return false;
	}
	for (var i = 0; i < restrictedChars.length; i++)
	{
		if (cabName.indexOf(restrictedChars[i]) > -1)
		{
			window.parent.alertMessage(resources_Warning, resources_TheFileOrFolderName + cabName + resources_InvalidCharacters, resources_Ok);
			var strLength = $("#txtName").val().length * 2;
			$("#txtName").focus();
			$("#txtName")[0].setSelectionRange(strLength, strLength);
			$("#txtName").css('border-color', 'red');
			//    window.parent.hideLoading();
			return false;
		}
	}
	callME(hfName, cabName, cabNameAR, allowcntntType, versionHistory, needCheckOut, multiContentType,defaultCabCtt,isContent,parentNode,hfNameAR,retention, relatedColumn);
}

function callME(hfName, cabName,cabNameAR, allowcntntType, versionHistory, needCheckOut, multiContentType,defaultCabCtt,isContent,parentNode,hfNameAR,retention, relatedColumn)
{
	return $.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		//      contentType: "application/json; charset=utf-8",
		data:
		{
			cabinetName: hfName,
			cabinetNameAR: hfNameAR,
			cabinetNewName: cabName,
			cabinetNewNameAR: cabNameAR,
			isContentTypeAllowed: allowcntntType,
			fileVersionHistory: versionHistory,
			isNeedCheckOut: needCheckOut,
			allowMultiContentType: multiContentType,
			defaultCabCtt:defaultCabCtt,
			isContent:isContent,
			parentNode:parentNode,
			retention:retention,
			relatedColumn:relatedColumn,
			isEditMode: (getQuerystring('mode').toLowerCase() == "edit" ? true : false),
			"s_cmd": "manipulatecabinet"
		},
		dataType: "json",
		async: false,
		success: function (retVal)
		{
			if (retVal.d == "")
			{
				$("#hfName").val(cabName);
				window.parent.$('#jstree').jstree("refresh");
				//  window.parent.hideLoading();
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
			window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
		},
		failure: function (response)
		{
			window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
	});
}
    
function radioCtChange() 
{
	if($("input[name='multiContentType']:checked").val() == 1)
	{
		$("#documentCttypeSelect").show();
		$("#recordCttypeSelect").hide();
		$("#versioningFieldSet").show();
	}
	else
	{
		$("#documentCttypeSelect").hide();
		$("#recordCttypeSelect").show();
		$("#versioningFieldSet").hide();
	}
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}