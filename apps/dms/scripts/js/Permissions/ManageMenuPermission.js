var roleDefinitions;
var securedItems;
var roleSPbasePermissions = ["ViewListItems", "ViewVersions", "ViewFormPages", "Open", "ViewPages", "CreateSSCSite", "BrowseUserInfo", "UseClientIntegration", "UseRemoteAPIs", "CreateAlerts"];
var menuLocations = [
{
	"LocationId": "item",
	"Name": "Item Menus"
},
{
	"LocationId": "site",
	"Name": "Site Menus"
}];
var permList;
var roleMenus;


var data ={
		"s_cmd": "rolePermissionList"
};
CallWebMethod("DMSC", data, function (response)
		{
	if (response.d != "error")
	{
		permList = response.d;
		roleDefinitions = {
			"ColumnsHeader": [
			{
				"Name": "Role",
				"Value": "RoleName",
				"Type": "text",
				"Hidden": false
			},
			{
				"Name": "Description",
				"Value": "Description",
				"Type": "text",
				"Hidden": false
			},
			{
				"Name": "",
				"Value": "ManageMenu",
				"Type": "ManageMenu",
				"Hidden": false
			}],
			"DataSource": permList
		};
	}
	else
	{
		alert("error");
	}
},function(fail){
	
	 alertMessage(resources_Warning, fail.responseText, resources_Ok);

});


$(document).ready(function () {
	$("#searchTable").on("keydown", function(e) {
		if(e.which == 13){
			e.preventDefault();
		}
	});
	$("#searchTable").on("keyup", function(e) {
		var value = $(this).val().toLowerCase();
	    $("#DataTable tbody tr").filter(function() {
	      $(this).toggle($(this).text().toLowerCase().indexOf(value) > -1)
	    });
	});
	$('#SelectAllCheckBox').on('click', function (e)
	{
		/* 	   insertMenus = [] ;      		
					deleteMenus = [];
				 */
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
			"Name": "Role",
			"Value": "RoleName",
			"Type": "text",
			"Hidden": false
		},
		{
			"Name": "Description",
			"Value": "Description",
			"Type": "text",
			"Hidden": false
		},
		{
			"Name": "",
			"Value": "ManageMenu",
			"Type": "ManageMenu",
			"Hidden": false
		}],
		"DataSource": permList
	};
	if (getQuerystring("roleId", "") != "")
	{
		$("#grid").hide();
		var locationsUl = document.createElement("select");
		$(locationsUl).attr("onchange", "ChangeItemsByLocation(this);");
		$(locationsUl).attr("class", "dialog-input-select");
		$.each(menuLocations, function (index, value)
		{
			var locationLi = document.createElement("option");
			$(locationLi).attr("value", value.LocationId);
			if (value.LocationId == getQuerystring("itemsLocation", ""))
			{
				$(locationLi).attr("selected", "selected");
			}
			$(locationLi).append(value.Name);
			$(locationsUl).append($(locationLi));
		});
		var tableLocations = "<ul id='toolBarButtons' class='menu dialog-box-toolbar'>" + "<li onclick='saveMenuItemsPermission();' class='dialog-input-button'>" + "<a><i title='" + resources_Save + "' class='fa fa-lg SaveButtonIcon icon'></i>" + resources_Save + "</a></li><li id='separator'><div></div></li>" + "<li  onclick='CancelDialog()' class='dialog-input-button'>" + "<a><i title='" + resources_Close + "' class='fa fa-lg CancelButtonIcon icon'></i>" + resources_Close + "</a><li id='MenuTypeSelection' class='MenuTypeSelection'></li></ul>" + "<table class='ManageMenuTable'><thead><tr><th><input type='checkbox' id='checkAll' onclick='ManageCheckAll(this);' />" + resources_Visible + "</th><th>" + resources_ItemName + "</th></tr></thead></table><div class='ManageMenuTableBody'><table class='ManageMenuTable'><tbody>";
		var counter = 0;
		
		
		var data = {
				roleId: getQuerystring("roleId", ""),
				"s_cmd": "roleMenuList"
			};
		CallWebMethod(url, data, function (response)
				{
			if (response.d != "error")
			{
				securedItems = response.d; //JSON.parse(permissionsList);  
				roleMenus = response.r;
				$.each(securedItems, function (index, value)
				{
					var chkChecked = "";
					var roleDefinitionsAvailable = value.StrRoleDefinitons.split(",");
					var roleAv = value.ItemName;
					for (var i = 0; i < roleDefinitionsAvailable.length; i++)
					{
						if (getQuerystring("roleId", "") == roleDefinitionsAvailable[i])
						{
							chkChecked = "checked='checked'";
							counter++;
							break;
						}
					}
					if (roleMenus != undefined)
						for (var i = 0; i < roleMenus.length; i++)
						{
							if (roleMenus[i] != null)
								if (roleAv == roleMenus[i].ItemName)
								{
									chkChecked = "checked='checked'";
									counter++;
									break;
								}
						}
						//  if (value.StrRoleDefinitons == "") {
					if (value.StrRequiredPermissions.indexOf(',') === -1) var requiredPermissions = value.StrRequiredPermissions.split(",");
					else var requiredPermissions = value.StrRequiredPermissions;
					for (var i = 0; i < requiredPermissions.length; i++)
					{
						//alert(roleSPbasePermissions);
						//alert(requiredPermissions[i]); 	//it is returning TREE , GRID... but should check if these permissions are true (permissions like: view...)
						//if (roleSPbasePermissions.indexOf(requiredPermissions[i]) > -1 || roleSPbasePermissions == "FullMask" || requiredPermissions[i] == "EmptyMask") {
						tableLocations += "<tr>";
						tableLocations += "<td>";
						tableLocations += "<input type='checkbox' class='chkVisible' " + chkChecked + " onclick='ManageCheckVisible();' id='" + value.ItemIds + "' />";
						tableLocations += "</td>";
						tableLocations += "<td>" + value.ItemName + "</td>";
						tableLocations += "</tr>";
						break;
						//}
					}
					//  }
				}); //end foreach
				tableLocations += "</tbody></table></div>";
				$("#menuManager").show();
				$("#menuManager").append(tableLocations);
				$("#MenuTypeSelection").append($(locationsUl));
				if ($(".chkVisible").length == counter)
				{
					$("#checkAll").prop("indeterminate", false);
					$("#checkAll").attr("checked", "checked");
				}
				else if (counter > 0)
				{
					$("#checkAll").prop("indeterminate", true);
				}
			}
			else
			{
				alert("error")
			}
		},function (retVal){
			
			 alertMessage(resources_Warning, retVal.responseText, resources_Ok);

		});
		
		
	
	}
	else
	{
		BuildGrid(roleDefinitions);
	}
	window.parent.hideLoading();
	//GetMainParentWindow(window).hideLoading();
	// });
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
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
var selectedMenues = [];
var deleteMenus = [];
var insertMenus = [];

function BuildGrid(dataSource)
{
	var dataAjaxURL = ""
	selectedMenues = [];
	if ("${isMenuSelect}" == "true")
	{
		dataAjaxURL = "DMSC?Count=yes&lang=EN&s_cmd=getpermismenues&permissionId=" + getQuerystring("permissionId", "");
		dom = "RZfrt";
		size = "calc(100% - (31px))";
		$("head").append('<style>.dataTables_wrapper .dataTables_scroll {    height: -webkit-calc(100% - 41px) !important; height: -moz-calc(100% - 41px) !important; height: calc(100% - 41px) !important; width: 100%;</style>');
		L_page = "";
	}
	else
	{
		dataAjaxURL = "DMSC?Count=yes&lang=EN&s_cmd=getPermissionLevels";
		dom = "RZfrtpli";
		size = "calc(100% - (45px))";
		$("head").append('<style>.dataTables_wrapper .dataTables_scroll {    height: -webkit-calc(100% -40px) !important; height: -moz-calc(100% -40px) !important; height: calc(100% - 40px) !important; width: 100%;</style>');
		L_page = 25;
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
			/*   $("#DataTable_wrapper .Header th > div > span").each(function(index ){
				  if($(this).parent().text()!="" && $(this).parent().find('#SelectAllCheckBox').attr("id") != "SelectAllCheckBox"){
					  $(this).parent().prepend("<span class='icon DataTables_sort_icon css_right ui-icon ui-icon-carat-2-n-s' style='margin-top:7px;'/>");
				  }
					  
				}); */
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
				if ("${isMenuSelect}" == "true")
				{
					if (row.CHECKI == "1")
					{
						selectedMenues.push(row.DKEY);
						return "<input type='checkbox' value='" + row.DKEY + "' onclick='addToSelectedMenues(this);' checked/>";
					}
					return "<input type='checkbox' value='" + row.DKEY + "' onclick='addToSelectedMenues(this);' />";
				}
				return data;
			},
			targets: [0]
		},
		{
			"autoWidth": false,
			"bAutoWidth": false,
			render: function (data, type, row, meta)
			{
				if ("${isMenuSelect}" != "true") return "<i title='" + resources_ManageMenu + "' class='fa fa-lg icon ManageMenu' onclick=\"ManageMenuByRole('" + row.EDIT_ICON + "');\" ></a>";
				return data;
			},
			targets: k - 1
		},
		{
			"orderable": true,
			'searchable': true,
			"targets": renderCol,
			'render': function (data, type, full, meta)
			{
				return data;
			}
		}]
	});
}

function addToSelectedMenues(toAdd)
{
	
	if (toAdd.checked)
	{
		if (!insertMenus.contains(toAdd.value))
		{
			if (!selectedMenues.contains(toAdd.value))
			{
				insertMenus.push(toAdd.value);
			}
		}
		if (deleteMenus.contains(toAdd.value))
		{
			deleteMenus.splice(deleteMenus.indexOf(toAdd.value), 1);
		}
	}
	else
	{
		if (!deleteMenus.contains(toAdd.value))
		{
			if (selectedMenues.contains(toAdd.value))
			{
				deleteMenus.push(toAdd.value);
			}
		}
		if (insertMenus.contains(toAdd.value))
		{
			insertMenus.splice(insertMenus.indexOf(toAdd.value), 1);
		}
	}
}

function SaveMenus()
{
	window.parent.showLoading();
	
	var data = {
			"s_cmd": "savepermissionmenues",
			permissionId: getQuerystring("permissionId", ""),
			deleteMenus: JSON.stringify(deleteMenus),
			insertMenus: JSON.stringify(insertMenus)
		};
	CallWebMethod("DMSC", data, function (response)
			{
		if (response.d == "1")
		{
			CancelDialog();
		}
		window.parent.hideLoading();
	}, function (response){
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
	
	

}

function ManageMenuByRole(permissionId)
{
	var url = "apps/dms/templates/Permissions/ManageMenuPermission.html&UseFM=yes&permissionId=" + permissionId + "&isMenuSelect=true";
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
