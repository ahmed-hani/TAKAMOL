$(document).ready(function ()
{
	$("#MainDiv").show();
	$("#txtName").focus();
	// window.parent.hideLoading();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
	$("#renameTo").attr("placeholder", "NOT '" + unescape(getQuerystring('oldName')) + "'");
	document.getElementById("renameTo").focus();
	$("#MainDiv").hide();
	// handle image Add click event
	$(".addImgField").click(function ()
	{
		var selectCTValue = $("#selectCT option:selected").val();
		var namingConventionType = $("input[name=NamingConventionType]:checked").val();
		if (selectCTValue != -1 && namingConventionType == "1")
		{
			var $newRow = $('#ChooseFieldTable tr:eq(0)').clone();
			$($newRow).find("a").removeClass("addImgField").addClass("minusImgField");
			var operatorChosen = $('#ChooseFieldTable tr:eq(0)').find("#operatorSelect option:selected").val();
			$($newRow).find(".operatorTd").text(operatorChosen);
			$($newRow).find("#operatorSelect").remove();
			$("#ChooseFieldTable").append($newRow);
		}
	});
	//
	// handle image Remove click event
	$(document).on('click', ".minusImgField", function ()
	{
		$(this).closest("tr").remove();
	});
	//
	// handle Select Operator
	$("#operatorSelect").change(function ()
	{
		var operatorValue = $("#operatorSelect option:selected").val();
		$("#ChooseFieldTable").find("tr:gt(0)").each(function ()
		{
			$(this).find(".operatorTd").empty();
			$(this).find(".operatorTd").text(operatorValue);
		})
	});
	//
	// handle save naming convention
	$("#btnSave").click(function ()
	{
		RenameFolder();
	});
});



function RenameFolder()
{
	var url = j2eServerConnector;
	var data = {
		"containerId": getQuerystring('folderId'),
		"newName": $('#renameTo').val(),
		"oldName": unescape(getQuerystring('oldName')),
		"s_cmd": "renamecontainer",
	};
	if (getQuerystring('oldName') != $('#renameTo').val())
	{
		window.parent.showLoading();
		CallWebMethod(url, data, function (retVal)
		{
			var data = retVal.d;
			if (data.length == 3)
			{
				if (data[2].Value == "List")
				{
					window.parent.alertMessage(resources_Warning, resources_CabinetAlreadyExists, resources_Ok);
					window.parent.$("#jstree").jstree(true).refresh_node(nodeid);
				}
				else if (data[2].Value == "Folder")
				{
					alertMessage(resources_Warning, resources_TheFileOrFolderName + data[1].Value + " " + resources_AlreadyExist, resources_Ok);
					window.parent.$("#jstree").jstree(true).refresh_node(nodeid);
				}
				else if (data[2].Key == "Error")
				{
					alertMessage(resources_Warning, data[2].Value, resources_Ok);
					window.parent.$("#jstree").jstree(true).refresh_node(nodeid);
				}
				else
				{
					window.parent.$("#jstree").jstree(true).refresh_node(data[0].Value);
					window.parent.$("#jstree").jstree('set_text', data[0].Value, data[1].Value);
					// UpdateTabData(data[1].Value, data[0].Value,
					// 'DisplayItems.html?Tree=true&folderId=' +
					// data[0].Value);
					var node = window.parent.$('#jstree').jstree(true).get_node(getQuerystring('folderId'));
					var rootNode = window.parent.$('#jstree').jstree(true).get_path(node, "/");
					window.parent.hideLoading();
					CancelDialog();
					url = 'DisplayItems.html?folderId=' + data[0].Value + "&UseFM=yes&TableName2=" + data[0].TableName;
					url = url + '&l_command=' + node.original.command + '&l_tableparams=' + node.original.tableParams;
					CreateTab(data[1].Value, data[0].Value, url, undefined, rootNode);
				}
			}
			else
			{
				alertMessage(resources_Warning, data[0].Value, resources_Ok);
				$("#jstree").jstree(true).refresh_node(nodeid);
			}
		}, function (fail)
		{
			window.parent.hideLoading();
		});
	}
	else
	{}
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}
