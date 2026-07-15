var roleDefinitions;

$(document).ready(function () {
	$('#SelectAllCheckBox').on('click', function (e)
	{
		if (this.checked)
		{
			$('#DataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
		}
		else
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		}
		// Prevent click event from propagating to parent
		e.stopPropagation();
	});
	roleDefinitions = {
		"ColumnsHeader": [
		{
			"Name": "NODE_NAME",
			"Value": "NODE_NAME",
			"Type": "text",
			"Hidden": false
		},
		{
			"Name": "HDSPROFILE",
			"Value": "HDSPROFILE",
			"Type": "text",
			"Hidden": false
		},
		{
			"Name": "",
			"Value": "ManageMenu",
			"Type": "ManageMenu",
			"Hidden": false
		}]
	};

	BuildGrid(roleDefinitions);
	window.hideLoading();
	
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.hideLoading();
});

function ChangeItemsByLocation(obj)
{
	window.location.href = window.location.href.replace(/(itemsLocation=)[^\&]+/, '$1' + $(obj).val());
}

function ManageCheckAll(obj)
{
	if ($(obj).is(":checked"))
	{
		$(".chkVisible").prop("checked", true);
	}
	else
	{
		$(".chkVisible").prop("checked", false);
	}
}

function ManageCheckVisible()
{
	var counter = 0;
	$(".chkVisible").each(function ()
	{
		if ($(this).is(":checked"))
		{
			counter++;
		}
	});
	if (counter == $(".chkVisible").length)
	{
		$("#checkAll").prop("indeterminate", false);
		$("#checkAll").prop("checked", true);
	}
	else if (counter > 0)
	{
		$("#checkAll").prop("indeterminate", true);
	}
	else
	{
		$("#checkAll").prop("checked", false);
	}
}
var table;
var dom;
var size;
var L_page;
var selectedTypes = [];
var deleteTypes = [];
var insertTypes = [];

function BuildGrid(dataSource)
{
	var dataAjaxURL = ""
	selectedTypes = [];
	if ("${isTypeSelect}" == "true")
	{
		dataAjaxURL = "DMSC?Count=yes&lang=EN&s_cmd=nodeprofilepermissionlist&attachmentType=" + getQuerystring("attachmentType", "");
		dom = "RZfrt";
		size = "calc(100% - (31px))";
		$("head").append('<style>.dataTables_wrapper .dataTables_scroll {    height: -webkit-calc(100% - 41px) !important; height: -moz-calc(100% - 41px) !important; height: calc(100% - 41px) !important; width: 100%;</style>');
		L_page = "";
	}
	var columns = [];
	var renderCol = [];
	for (var i = 0; i < dataSource.ColumnsHeader.length; i++)
	{
		columns.push(
		{
			"title": dataSource.ColumnsHeader[i].Name,
			"data": dataSource.ColumnsHeader[i].Value,
			"DataType": dataSource.ColumnsHeader[i].Type
		});
		renderCol.push(i);
	}
	var columnsCust = [];
	var k = 0;
	$("#DataTable th").each(function (index)
	{
		if ($(this).attr("DBField"))
		{
			var obj = {};
			var columnName = $(this).attr("DBField");
			obj["data"] = columnName;
			columnsCust.push(obj);
			renderCol.push(k);
			k++;
		}
	});
	table = $('#DataTable').DataTable(
	{
		"bJQueryUI": true,
		"processing": true,
		"serverSide": true,
		"columns": columnsCust,
		"ajax": dataAjaxURL,
		"pagingType": "input",
		"fnInitComplete": function ()
		{
			$("#dataTableHeader1").attr("style", "opacity :1;");
		},
		"language":
		{
			"sSearch": " " + resources_Search + " ",
			"zeroRecords": resources_NoMatchingRecordsFound,
			"info": resources_Of + " _TOTAL_ " + resources_PagingItems,
			"infoFiltered": resources_Of + " _TOTAL_ " + resources_PagingItems,
			"sLengthMenu": " _MENU_ ",
			"infoEmpty": resources_ShowingZeroEntries,
			"sEmptyTable": resources_NoDataInTable,
			//"sProcessing": "<img src='Style/" + imagePath + "/Resources/Images/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
			oPaginate:
			{
				"sFirst": "",
				"sLast": "",
				"sNext": "",
				"sPrevious": ""
			}
		},
		dom: 'C<"clear">' + dom,
		scrollCollapse: false,
		scrollY: size,
		bAutoWidth: false,
		deferRender: true,
		bLengthChange: true,
		searching: false,
		pageLength: L_page,
		responsive: true,
		columnDefs: [
		{
			"autoWidth": false,
			"bAutoWidth": false,
			"orderable": false,
			'searchable': false,
			render: function (data, type, row, meta)
			{
				if ("${isTypeSelect}" == "true")
				{
					if (row.CHECKI == "1")
					{
						selectedTypes.push(row.DKEY);
						return "<input type='checkbox' value='" + row.DKEY + "' onclick='addToselectedTypes(this);' checked/>";
					}
					return "<input type='checkbox' value='" + row.DKEY + "' onclick='addToselectedTypes(this);' />";
				}
				return data;
			},
			targets: [0]
		}]
	});
}

function addToselectedTypes(toAdd)
{
	
	if (toAdd.checked)
	{
		if (!insertTypes.contains(toAdd.value))
		{
			if (!selectedTypes.contains(toAdd.value))
			{
				insertTypes.push(toAdd.value);
			}
		}
		if (deleteTypes.contains(toAdd.value))
		{
			deleteTypes.splice(deleteTypes.indexOf(toAdd.value), 1);
		}
	}
	else
	{
		if (!deleteTypes.contains(toAdd.value))
		{
			if (selectedTypes.contains(toAdd.value))
			{
				deleteTypes.push(toAdd.value);
			}
		}
		if (insertTypes.contains(toAdd.value))
		{
			insertTypes.splice(insertTypes.indexOf(toAdd.value), 1);
		}
	}
}

function SavePermissions()
{
	window.showLoading();
	var data = { "s_cmd": "saveattachmenttypepermission",
			attachmentType: getQuerystring("attachmentType", ""),
			deleteTypes: JSON.stringify(deleteTypes),
			insertTypes: JSON.stringify(insertTypes)
	};
	CallWebMethod("DMSC", data, function (response)
	{
		if (response.d == "1")
		{
			CancelDialog();
		}
		window.hideLoading();
	}, function (response){
		 alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}

function ManageMenuByRole(attachmentType)
{
	var url = "apps/dms/templates/Permissions/ManageMenuPermission.html&UseFM=yes&attachmentType=" + attachmentType + "&isTypeSelect=true";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500', '500', resources_ManageMenu, false, CancelDialog, true);
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}
window.onresize = function ()
{
	if ($('#menuManager table tbody tr').length > 0)
	{
		ResizeDataTableDiv();
	}
};

function ResizeDataTableDiv()
{
	var table = $('#DataTable').DataTable();
	table.columns.adjust().draw();
	CheckGridScrollbar();
	//CheckGridEmpty();
}

function CheckGridEmpty()
{
	if ($('#DataTable tbody tr').length == 1 && $('#DataTable tbody tr td').hasClass("dataTables_empty"))
	{
		$("#ToggleFilter").click();
	}
}

function CheckGridScrollbar()
{
	if ($("#DataTableDiv .dataTables_scrollBody").get(0).scrollHeight > $("#DataTableDiv .dataTables_scrollBody").height())
	{
		$("#DataTableDiv .dataTables_scrollHead").css("width", "calc(100% - 15px)");
		if ("${se.language1}"=="AR")
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-left", "15px");
		}
		else
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-right", "15px");
		}
	}
	else
	{
		$("#DataTableDiv .dataTables_scrollHead").css("width", "100%");
	}
}

function saveMenuItemsPermission()
{
	//GetMainParentWindow(window).showLoading();
	var ItemsIds = [];
	var removeItemId = [];
	var roleId = getQuerystring("roleId", "");
	$(".chkVisible").each(function ()
	{
		if ($(this).is(":checked"))
		{
			var ids = this.id.split(',');
			$.each(ids, function (index, value)
			{
				if (jQuery.inArray(value, ItemsIds) == -1) ItemsIds.push(value);
			});
		}
		else
		{
			var ids = this.id.split(',');
			$.each(ids, function (index, value)
			{
				if (jQuery.inArray(value, removeItemId) == -1) removeItemId.push(value);
			});
		}
	});
	if (ItemsIds.length == 0)
	{
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_NoItemsSelected, resources_Ok);
		return false;
	}
	//var url = "ManageMenuPermission.html/SaveMenuItemsPermission";
	var url = j2eServerConnector;
	//var data = JSON.stringify({ roleId: roleId, itemIds: ItemsIds, itemToRemove: removeItemId, location: getQuerystring("itemsLocation", "") });
	var data = {
		roleId: roleId,
		itemIds: ItemsIds,
		itemToRemove: removeItemId,
		location: getQuerystring("itemsLocation", ""),
		"s_cmd": "savemenuitempermission"
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d != "1")
		{
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_OperationFailed, resources_Ok);
		}
		else
		{
			GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
		}
		GetMainParentWindow(window).hideLoading();
	}, function (response)
	{
		GetMainParentWindow(window).alertMessage(resources_Warning, response.responseText, resources_Ok);
		GetMainParentWindow(window).hideLoading();
	});
}
