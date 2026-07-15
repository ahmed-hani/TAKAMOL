$(document).ready(function ()
{
	$("#MainDiv").show();
	$("#txtName").focus();
	// window.parent.hideLoading();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
	
	$('#renameTo').attr('disabled', true);
	$("#renameTo").attr("placeholder", "NOT '" + unescape(getQuerystring('oldName')) + "'");
	$('input:radio[name=ExistAction]').change(function ()
	{
		if ($("input[name='ExistAction']:checked").val() == '2')
		{
			$('#renameTo').attr('disabled', false);
		}
		else
		{
			$('#renameTo').val("");
			$('#renameTo').attr('disabled', false);
		}
	});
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
		addFolderAccordingToAction();
	});
});

function getResult()
{
	var retVal = "";
	$("#ChooseFieldTable tr").each(function (index)
	{
		var currentRowField = $(this).find("#selectField option:selected").val();
		var currentRowOperator = "";
		if (index == 0)
		{
			currentRowOperator = $(this).find("#operatorSelect option:selected").val();
		}
		else
		{
			currentRowOperator = $(this).find(".operatorTd").text();
		}
		retVal += currentRowField + currentRowOperator;
	});
	return retVal;
}


function addFolderAccordingToAction()
{
	var resultNamingConvention = getResult();
	var url = j2eServerConnector;
	var actionType = $("input[name=ExistAction]:checked").val();
	var isContent=$("input[name='iscontent']:checked").val();
	if($("input[name='iscontent']:checked").val()==0)
	{
		isContent=1;
	}
	else
	{
		isContent=0;
	}
	var data = {
		"MCType": "${MCType}",
		"action": actionType,
		"isContent": isContent,
		"parentFolder": "${parentFolder}",
		"newName": $('#renameTo').val(),
		"oldName": unescape(getQuerystring('oldName')),
		"s_cmd": "savenewfolderexist",
	};
	if (getQuerystring('oldName') != $('#renameTo').val())
	{
		window.parent.showLoading();
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d != "1")
			{
				switch (retVal.d)
				{
				case "-1":
					alertMessage(resources_Warning, "${tr.FOLDER_ADD_ERROR}", resources_Ok);
					break;
				case "-2":
					alertMessage(resources_Warning, "${tr.SAME_NAME_ERROR}", resources_Ok);
					break;
				case "-3":
					alertMessage(resources_Warning, "${tr.FOLDER_DELETE_ERROR}", resources_Ok);
					break;
				}
				parent.$('#jstree').jstree("refresh");
				window.parent.hideLoading();
			}
			else
			{
				alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
				parent.$('#jstree').jstree("refresh");
				window.parent.CloseDialog(0);
				if (parent.document.getElementById('ifr_recyclebin')) parent.document.getElementById('ifr_recyclebin').contentWindow.location.reload();
				window.parent.hideLoading();
			}
		}, function (fail)
		{
			window.parent.hideLoading();
		},function(response){
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
		);
	}
	else
	{}
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}
