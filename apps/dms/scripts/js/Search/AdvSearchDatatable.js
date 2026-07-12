var toolbarControls;
var menuItems;
$(document).ready(function ()
{
	var data = {
		"menuType": "search",
		"s_cmd": "getmenus"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		toolbarControls = retVal.d.toolbar;
		menuItems = retVal.d.menuItems;
		$.when($.getScript('apps/dms/scripts/js/Common/GenericGrid.js')).done(function ()
		{
			BuildToolbarButtons();
			RefreshToolbar();
			ResizeDataTableDiv();
		});
	},function(response){
		
		 alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
});

function RestoreItem()
{
	var restoreItems = table.rows('.selected').data();
	if (restoreItems.length != 0)
	{
		var indexes = new Array();
		for (var i = 0; i < restoreItems.length; i++)
		{
			indexes.push(restoreItems[i].DKEY);
		}
		var data = {
			itemsToRestore: indexes
		}
		var params = JSON.stringify(data);
		window.parent.confirmMessage(resources_Restore, resources_RestoreConfirmation, resources_Yes, false, function ()
		{
			CallWebMethod("DMSC?s_cmd=restoredeleteditems",
			{
				data: params
			}, function (retVal)
			{
				switch (retVal.d)
				{
				case "ItemsDoNotExist":
					window.parent.alertMessage(resources_Warning, resources_ItemDoesntExist, resources_Ok);
					break;
				case "FailedToRestoreItems":
					window.parent.alertMessage(resources_Warning, resources_FailedToRestoreItems, resources_Ok);
					break;
				case "Refresh":
					window.parent.alertMessage(resources_Success, resources_ItemRestored, resources_Ok);
					window.parent.$("#jstree").jstree("refresh");
					RefreshGrid();
					break;
				default:
					if (retVal.d.indexOf("</error>") < 0)
					{
						window.parent.alertMessage(resources_Success, resources_ItemRestored, resources_Ok);
						var refreshTabs = JSON.parse(retVal.d);
						for (var i = 0; i < refreshTabs.length; i++)
						{
							if (GetMainParentWindow(window).$("#ifr_" + refreshTabs[i]).length > 0)
							{
								GetMainParentWindow(window).$("#ifr_" + refreshTabs[i])[0].contentWindow.ReBuildGrid();
							}
						}
						RefreshGrid();
					}
					else
					{
						window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
					}
					break;
				}
			}, function (fail) {});
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function DeleteItem()
{
	var deleteItems = table.rows('.selected').data();
	var folders = new Array();
	var records = new Array();;
	if (deleteItems.length != 0)
	{
		for (var i = 0; i < deleteItems.length; i++)
		{
			if (deleteItems[i].TYPE == "record") records.push(deleteItems[i].DKEY);
			else folders.push(deleteItems[i].DKEY);
		}
		var data = {
			records: records,
			folders: folders
		};
		var params = JSON.stringify(data);
		window.parent.confirmMessage(resources_Delete, resources_DeleteConfirmation, resources_Yes, true, function ()
		{
			CallWebMethod("DMSC?s_cmd=permadeleteitems",
			{
				data: params
			}, function (retVal)
			{
				switch (retVal.d)
				{
				case "success":
					window.parent.alertMessage(resources_Success, resources_FilesDeletedSuccessfully, resources_Ok);
					RefreshGrid();
					break;
				case "ItemsDoNotExists":
					window.parent.alertMessage(resources_Warning, resources_ItemDoesntExist, resources_Ok);
					break;
				case "FailedToDeleteFiles":
					window.parent.alertMessage(resources_Warning, resources_FailedToDeleteFiles, resources_Ok);
					break;
				}
			}, function (fail) {});
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function ExpandOrLocation(data)
{
	return "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocation(\"" + data + "\",true);' />";
}

function DeleteAllItem()
{
	window.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, true, function ()
	{
		CallWebMethod("DMSC?s_cmd=emptyrecyclebin", "", function (retVal)
		{
			if (retVal.d == "")
			{
				window.parent.alertMessage(resources_Warning, resources_OperationSucceeded, resources_Ok);
				RefreshGrid();
			}
			else
			{
				window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
				RefreshGrid();
			}
		}, function (response) {
			alertMessage(resources_Warning, response.responseText, resources_Ok);
			
		});
	});
}
var recycleBinData = []; 
$(document).ready(function ()
{
	
	var headCount = $('.Header th').length;
	BuildDataTable(headCount - 3, null, "recent");
	ResizeDataTableDiv();
	window.parent.hideLoading();
});
var table;

function BuildDataTable(renderCol, folderId)
{
	var folderSearch = 'no';
	var recordSearch = 'no';
	if (getQuerystring("parentContentType") == '2')
	{
		folderSearch = 'yes';
	}
	if (getQuerystring("parentContentType") == '3')
	{
		recordSearch = 'yes';
	}
	dataAjaxUrl = "DMSC?Count=yes&lang=EN&s_cmd=getsearchrecords&isFolderSearch=" + folderSearch + "&folderId=" + getQuerystring("folderId") + "&data=" + getQuerystring("searchData") + "&isCSDOCS=" + getQuerystring("isCSDOCS") + "&savedQuery=" + getQuerystring("savedQuery") + '&parentContentType=' + getQuerystring("parentContentType") + '&mode=' + getQuerystring("mode") + "&isRecordSearch=" + recordSearch + "&includeSubs=" + getQuerystring("includeSubs");
	var cols = [];
	var orderIndex = 0;
	var ordering = "desc";
	for (var int = 0; int < renderCol - 1; int++)
	{
		cols.push(int + 4);
	}
	var rows_selected = [];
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
		}
		else
		{
			if ($(this).find('#SelectAllCheckBox').attr("id") == "SelectAllCheckBox")
			{
				var obj = {};
				obj["data"] = "CHECKBOX";
				columnsCust.push(obj);
			}
		}
	});
	var colWidth = "";
	/*
	 * if(renderCol >=8) colWidth = "190px";
	 */
	table = $('#DataTable').DataTable(
	{
		"bJQueryUI": true,
		"processing": true,
		"serverSide": true,
		"columns": columnsCust,
		"ajax": dataAjaxUrl,
		// "bLengthChange": true,
		// scrollCollapse: false,
		/*
		 * bAutoWidth: false, deferRender: true,
		 */
		/*
		 * order: [ [renderCol, ordering] ],
		 */
		"scrollY": "100%",
		"scrollX": true,
		// "scrollCollapse": true,
		"fnInitComplete": function ()
		{
			/*
			 * $("#DataTable_wrapper .Header th > div >
			 * span").each(function(index ){
			 * if($(this).parent().text()!="")
			 * $(this).addClass("icon"); });
			 */
		},
		"pagingType": "input",
		createdRow: function (row, data, index)
		{
			var listPermission;
			listPermission = "0x7fffffffffffffff";
			if (typeof (data.PermMask) == "undefined" || typeof (listPermission) == "undefined" || listPermission == '' || listPermission.toLowerCase() != data.PermMask)
			{
				$(row).addClass("hasCustomMenu");
			}
			else
			{
				/*
				 * $(row).dblclick(function() {
				 * 
				 * var rowData = table.row(".selected").data();
				 * var itemPropertiesUrL =
				 * "Properties/ViewItemProperties.html&nodeId="+rowData.nodeId+"&itemId="+rowData.UniqueId+"&fileRef="+rowData.FileRef+"&UseFM=yes";
				 * window.parent.OpenDialog('DialogIframe',
				 * 'DialogDiv',itemPropertiesUrL, '1400', '700',
				 * resources_ViewPanel, false);
				 * 
				 * 
				 * });
				 */
				$(row).addClass("hasmenu");
				$(document).contextmenu(
				{
					delegate: ".hasmenu",
					menu: menuItems,
					select: function (event, ui)
					{
						window[ui.cmd]();
					},
					beforeOpen: function (event, ui)
					{
						var rowData = table.row(".selected").data();
						var checkedOutUser = rowData.CheckoutUser;
						if (!rowData.FileRef) $(document).contextmenu("enableEntry", "ViewDocumentGrid", false);
						else $(document).contextmenu("enableEntry", "ViewDocumentGrid", true);
						if (checkedOutUser == "")
						{
							$(document).contextmenu("enableEntry", "CheckIn_Click", false);
							$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
							$(document).contextmenu("enableEntry", "CheckOut_Click", true);
							$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
							$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
							$(document).contextmenu("enableEntry", "Delete_Document", true);
						}
						else if (checkedOutUser == undefined)
						{
							var data = JSON.stringify(
							{
								fileId: UniqueIdParser(rowData.UniqueId)
							});
							var locationS = window.location.href.toLocaleLowerCase().split("dms2013/")[1].split("?")[0].split("/");
							var currentPageName = locationS[locationS.length - 1];
							CallWebMethod(currentPageName + "/GetCheckOutUser", data, function (retVal)
							{
								if (retVal.d == "")
								{
									$(document).contextmenu("enableEntry", "CheckIn_Click", false);
									$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
									$(document).contextmenu("enableEntry", "CheckOut_Click", true);
									$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
									$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
									$(document).contextmenu("enableEntry", "Delete_Document", true);
								}
								else
								{
									if (retVal.d != currentUser)
									{
										$(document).contextmenu("enableEntry", "CheckIn_Click", false);
										$(document).contextmenu("enableEntry", "CheckOut_Click", false);
										$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
										$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
										$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
										$(document).contextmenu("enableEntry", "CutDocument_Click", false);
										$(document).contextmenu("enableEntry", "Delete_Document", false);
									}
									else
									{
										$(document).contextmenu("enableEntry", "CheckOut_Click", false);
										$(document).contextmenu("enableEntry", "CheckIn_Click", true);
										$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
										$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
										$(document).contextmenu("enableEntry", "CutDocument_Click", true);
										$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
										$(document).contextmenu("enableEntry", "Delete_Document", true);
									}
								}
							}, function (fail) {});
						}
						else
						{
							if (checkedOutUser.indexOf("#") > -1)
							{
								checkedOutUser = checkedOutUser.split("#")[1];
							}
							if (checkedOutUser != currentUser)
							{
								$(document).contextmenu("enableEntry", "CheckIn_Click", false);
								$(document).contextmenu("enableEntry", "CheckOut_Click", false);
								$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
								$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
								$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
								$(document).contextmenu("enableEntry", "CutDocument_Click", false);
								$(document).contextmenu("enableEntry", "Delete_Document", false);
							}
							else
							{
								$(document).contextmenu("enableEntry", "CheckOut_Click", false);
								$(document).contextmenu("enableEntry", "CheckIn_Click", true);
								$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
								$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
								$(document).contextmenu("enableEntry", "CutDocument_Click", true);
								$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
								$(document).contextmenu("enableEntry", "Delete_Document", true);
							}
						}
					}
				});
			}
			$('td', row).eq(1).html(imgRenderer(data.DocIcon, data.CheckoutUser));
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
			"sProcessing": "",
			oPaginate:
			{
				"sFirst": "",
				"sLast": "",
				"sNext": "",
				"sPrevious": ""
			}
		},
		dom: 'C<"clear">BRZfrtpli',
		buttons: [
		{
			extend: 'print',
			text: "<a class='buttons-print' tabindex='0' aria-controls='DataTable' style='' disabled></a>"
		}],
		responsive: true,
		columnDefs: [
		{
			"className": 'toggleColumn',
			"orderable": false,
			"data": null,
			// "defaultContent": "<img title='" +
			// resources_ShowComment + "'
			// class='details-control'
			// src='apps/dms/scripts/css/images/toggle_plus.svg'
			// onclick='ExpandComments(this);' />",
			'render': function (data, type2, full, meta)
			{
				return ExpandOrLocation(full.UniqueId, getQuerystring("parentContentType"));
			},
			targets: 3
		},
		{
			'targets': 0,
			'searchable': false,
			'orderable': false,
			'className': 'dt-body-center checkBoxWidth',
			'render': function (data, type, full, meta)
			{
				return '<input type="checkbox">';
			}
		},
		{
			'targets': 1,
			'searchable': false,
			'orderable': false,
			'className': 'dt-body-center checkBoxWidth',
			'render': function (data, type, full, meta)
			{
				if (full["Icon"])
				/*
				 * return "<span
				 * style='display:none;'>" +
				 * full["ContentTypeId"] + "</span>";
				 * else
				 */
					return "<span style='display:none;'>" + full["DocIcon"] + "</span>";
				else return "";
			}
		},
		{
			"orderable": false,
			'searchable': false,
			"targets": 2,
			'render': function (data, type, full, meta)
			{
				if (full["FileRef"])
				{
					var DBName = full["DBName"];
					var tableName = full["TableName"];
					var code = full["UniqueId"].split("%%")[1];
					// return "<a
					// class='GridPreviewIcon'
					// href=\"#\"
					// onclick='togglePreview=true;NavigateFormGridButtonDynamic(\""+DBName+"\",
					// \""+tableName+"\",
					// \""+code+"\");'><i title='" +
					// resources_Preview + "' class=\"fa
					// fa-lg GreyViewIcon
					// GridIconLeft\"></i></a>";
					return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButton(\"" + DBName + "\", \"" + tableName + "\", \"" + code + "\");'><i title='" + resources_Preview + "' class=\"icon fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
				}
				else
				{
					return "";
				}
			}
		},
		{
			"orderable": true,
			'searchable': true,
			"targets": cols,
			width: colWidth,
			'render': function (data, type, full, meta)
			{
				var titleTooltip = "<p title='" + data + "&#13; ------ &#13;";
				if (full.FileSize) titleTooltip += "Size :" + full.FileSize + " &#13;";
				if (full.Version) titleTooltip += "Version:" + full.Version + " &#13;";
				if (data == undefined) return titleTooltip + "'></p>";
				if (data.length >= 20) return titleTooltip + "'>" + data.substring(0, 20) + "...</p>";
				else return titleTooltip + "'>" + data + "</p>";
			}
		}]
	});
	/*
	 * // Handle click on "Select all" control
	 * $('#SelectAllCheckBox').on('click', function(){ // Check/uncheck all
	 * checkboxes in the table for the current page var rows = table.rows({
	 * 'search': 'applied' , 'page': 'current'}).nodes();
	 * $('input[type="checkbox"]', rows).prop('checked', this.checked); });
	 */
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
	// Handle click on checkbox to set state of "Select all" control
	$('#DataTable tbody').on('click', 'input[type="checkbox"]', function (e)
	{
		var $row = $(this).closest('tr');
		var data = table.row($row).data();
		$row.addClass('selected');
		var rowId = data[0];
		// Determine whether row ID is in the list of selected row IDs
		var index = $.inArray(rowId, rows_selected);
		// If checkbox is checked and row ID is not in list of selected row IDs
		if (this.checked && index === -1)
		{
			rows_selected.push(rowId);
			// Otherwise, if checkbox is not checked and row ID is in list of
			// selected row IDs
		}
		else if (!this.checked && index !== -1)
		{
			rows_selected.splice(index, 1);
		}
		if (this.checked)
		{
			$row.addClass('selected');
		}
		else
		{
			$row.removeClass('selected');
		}
		updateSelectAllCheckBox();
		e.stopPropagation();
	});
	$('#DataTable').on('mousedown', 'tbody td, thead th:first-child', function (e)
	{
		var small = false;
		if (typeof (window.screen.width) == 'number')
		{
			if ((window.screen.width) < 767)
			{
				small = true;
			}
		}
		if (e.which == 3 || small)
		{
			if ($(this).closest('tr').hasClass('hasCustomMenu'))
			{
				var $row = $(this).closest('tr');
				var data = table.row($row).data();
				if (typeof (data.UniqueId) == "undefined")
				{
					return false;
				}
				var itemId = {
					fileId: UniqueIdParser(data.UniqueId)
				};
				var isMenuLoaded = false;
				for (var i = 0; i < customMenuObject.length; i++)
				{
					if (customMenuObject[i].fileId == UniqueIdParser(data.UniqueId))
					{
						specificMenu = customMenuObject[i].menu;
						isMenuLoaded = true;
						break;
					}
				}
				if (!isMenuLoaded)
				{
					var menuObject = GetCustomContextMenu(itemId);
					customMenuObject.push(menuObject);
					specificMenu = menuObject.menu;
					$(document).customContextMenu(
					{
						delegate: ".hasCustomMenu",
						menu: specificMenu,
						select: function (event, ui)
						{
							window[ui.cmd]();
						},
						beforeOpen: function (event, ui)
						{
							var rowData = table.row(".selected").data();
							var checkedOutUser = rowData.CheckoutUser;
							if (checkedOutUser == "")
							{
								$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
								$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
								$(document).customContextMenu("enableEntry", "CheckOut_Click", true);
								$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
								$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
							}
							else if (checkedOutUser == undefined)
							{
								var data = JSON.stringify(
								{
									fileId: UniqueIdParser(rowData.UniqueId)
								});
								var locationS = window.location.href.toLocaleLowerCase().split("dms2013/")[1].split("?")[0].split("/");
								var currentPageName = locationS[locationS.length - 1];
								CallWebMethod(currentPageName + "/GetCheckOutUser", data, function (retVal)
								{
									if (retVal.d == "")
									{
										$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
										$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
										$(document).customContextMenu("enableEntry", "CheckOut_Click", true);
										$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
										$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
									}
									else
									{
										if (retVal.d != currentUser)
										{
											$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
											$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
											$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
											$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", false);
											$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
										}
										else
										{
											$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
											$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
											$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
											$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
											$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
										}
									}
								}, function (fail) {});
							}
							else
							{
								if (checkedOutUser.indexOf("#") > -1)
								{
									checkedOutUser = checkedOutUser.split("#")[1];
								}
								if (checkedOutUser != currentUser)
								{
									$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
									$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
									$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
									$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", false);
									$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
								}
								else
								{
									$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
									$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
									$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
									$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
									$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
								}
							}
						}
					});
				}
				if (typeof (specificMenu) == "object")
				{
					$(document).customContextMenu("replaceMenu", specificMenu);
				}
			}
			$(this).parent().find('input[type="checkbox"]').trigger('click');
			// }
			if (specificMenu == "")
			{
				window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
			}
			else if (typeof (specificMenu) == "undefined" && $(this).closest('tr').hasClass('hasCustomMenu'))
			{
				window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
			}
		}
		if (window.parent.$("#PreviewDiv").length > 0)
		{
			var $row = $(this).closest('tr');
			var data = table.row($row).data();
			// var folderId = getQuerystring("id");
			// var folderId =
			// "710d8001-ce44-44ad-9163-165de6097449";
			if (data != "undefined" && data != null)
			{
				$("#fileId").val(UniqueIdParser(data.UniqueId));
				$("#filePath").val(data.FileRef);
				$("#folderId").val(data.nodeId);
				sameItemClick = $(this).parent().closest('tr').hasClass('selected') && table.rows('.selected').data().length == 1;
				if (window.parent.$("#PreviewDiv").is(":visible") && !sameItemClick)
				{
					// window.parent.showLoading();
					// LoadProperties();
					// SelectPropertiesTab();
				}
				if (!window.parent.$("#PreviewDiv").is(":visible"))
				{
					firstClick = true;
				}
			}
		}
		if (!$(this).children().is("input[type='checkbox']"))
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
			$(this).parent().find('input[type="checkbox"]').trigger('click');
		}
		// var folderId = getQuerystring("folderId");
		if (data != null)
		{
			$("#fileId").val(UniqueIdParser(data.UniqueId));
			$("#filePath").val(data.FileRef);
			$("#folderId").val(data.nodeId);
		}
		if (window.location.href.toLowerCase().indexOf("ContentSearchResult.aspx") > -1)
		{
			$("#listId").val(UniqueIdParser(data.ListId));
		}
	});
	$("#DataTable_wrapper").append("<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>" + "<a class=\"RefreshButton\"><span></span></a>" + "<a class=\"PrintButton\"><span></span></a></div>");
	var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
	if ("${se.language1}"!="AR")
	{
		$(".buttonDiv").css("margin-right", parentWidth + "px");
	}
	else
	{
		$(".buttonDiv").css("margin-left", parentWidth + "px");
	}
	$(".ExcelButton").prop("title", resources_ExportToExcel);
	$(".RefreshButton").prop("title", resources_Refresh);
	$(".PrintButton").prop("title", resources_Refresh);
	$(".ExcelButton").click(function ()
	{
		Grid_ExportToExcel_Click();
		return false;
	});
	$(".RefreshButton").click(function ()
	{
		Refresh_Click();
		return false;
	});
	$(".PrintButton").click(function ()
	{
		PrintButton_Grid();
		return false;
	});
	$('#searchfield').on('keyup', function () {});
	$('#searchfield').keypress(function (e)
	{
		if (e.which == 13)
		{
			table.search(this.value).draw();
			return false;
		}
	});
}

function BuildGrid(dataSource)
{
	var columns = new Array();
	columns = GetColumns();
	var rows_selected = [];
	table = $("#DataTable").DataTable(
	{
		data: dataSource,
		columns: columns,
		scrollX: true,
		scrollCollapse: false,
		// scrollY: "300px",
		bAutoWidth: false,
		deferRender: true,
		bLengthChange: false,
		searching: false,
		pageLength: 20,
		// searching: false,
		responsive: true,
		createdRow: function (row, data, index)
		{
			$('td', row).eq(1).html(imgRenderer(data.ImageUrl));
		},
		columnDefs: [
		{
			'targets': 0,
			'searchable': false,
			'orderable': false,
			'className': 'dt-body-center checkBoxWidth',
			'render': function (data, type, full, meta)
			{
				return '<input type="checkbox">';
			}
		},
		{
			"autoWidth": false,
			"bAutoWidth": false,
			'targets': 1,
			'orderable': false,
			'render': function (data, type, row, meta)
			{
				return '</img>'
			}
		},
		{
			"autoWidth": false,
			"bAutoWidth": false,
			'targets': 5,
			'render': function (data, type, row, meta)
			{
				return dateRenderer(data);
			}
		},
		{
			"autoWidth": false,
			"bAutoWidth": false,
			'targets': -2,
			'render': function (data, type, row, meta)
			{
				return convertBytesToKb(data) + " kb";
			}
		},
		{
			"autoWidth": false,
			"bAutoWidth": false,
			'searchable': false,
			'orderable': false,
			'targets': -1,
			'render': function (data, type, row, meta)
			{
				return "<a href=\"#\" onclick='RestoreItem()'><i title='" + resources_Restore + "' style='cursor:pointer;' class=\"icon fa fa-lg Restore\"></i></a>";
			}
		}],
	});
	table.order([5, "desc"]).draw();
	$('#DataTable tbody').on('click', 'input[type="checkbox"]', function (e)
	{
		var $row = $(this).closest('tr');
		var data = table.row($row).data();
		$row.addClass('selected');
		var rowId = data[0];
		// Determine whether row ID is in the list of selected row IDs
		var index = $.inArray(rowId, rows_selected);
		// If checkbox is checked and row ID is not in list of selected row IDs
		if (this.checked && index === -1)
		{
			rows_selected.push(rowId);
			// Otherwise, if checkbox is not checked and row ID is in list of
			// selected row IDs
		}
		else if (!this.checked && index !== -1)
		{
			rows_selected.splice(index, 1);
		}
		if (this.checked)
		{
			$row.addClass('selected');
		}
		else
		{
			$row.removeClass('selected');
		}
		updateSelectAllCheckBox();
		e.stopPropagation();
	});
	$('#DataTable').on('mousedown', 'tbody td, thead th:first-child', function (e)
	{
		if (!$(this).children().is("input[type='checkbox']"))
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
			$(this).parent().find('input[type="checkbox"]').trigger('click');
		}
	});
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
	// Handle table draw event
	table.on('draw', function ()
	{
		// Update state of "Select all" control
		updateSelectAllCheckBox(table);
	});
}

function GetColumns()
{
	var cols = new Array();
	cols.push(
	{
		"title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox">',
		"data": ''
	});
	cols.push(
	{
		"title": "",
		"data": "Icon"
	});
	cols.push(
	{
		"title": resources_Name,
		"data": "Name"
	});
	cols.push(
	{
		"title": resources_OriginalLocation,
		"data": "OriginalLocation"
	});
	cols.push(
	{
		"title": resources_CreatedBy,
		"data": "CreatedBy"
	});
	cols.push(
	{
		"title": resources_Deleted,
		"data": "Deleted"
	});
	cols.push(
	{
		"title": resources_Size,
		"data": "Size"
	});
	cols.push(
	{
		"title": "",
		"data": "Restore"
	});
	return cols;
}

function updateSelectAllCheckBox()
{
	var $table = table.table().node();
	var $chkbox_all = $('tbody input[type="checkbox"]', $table);
	var $chkbox_checked = $('tbody input[type="checkbox"]:checked', $table);
	var chkbox_select_all = $('#SelectAllCheckBox', $table).get(0);
	if ($chkbox_checked.length === 0)
	{
		$('thead input[name="select_all"]').prop("checked", false);
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", false);
		}
		// If all of the checkboxes are checked
	}
	else if ($chkbox_checked.length === $chkbox_all.length)
	{
		$('thead input[name="select_all"]').prop("checked", true);
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", false);
		}
		// If some of the checkboxes are checked
	}
	else
	{
		chkbox_select_all.checked = true;
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", true);
		}
	}
}

function RefreshGrid()
{
	
	table.ajax.reload();
}

function dateRenderer(value)
{
	var retVal = "";
	if (value != null && value != "")
	{
		retVal = "<span class='Hidden'>" + value + "</span>";
		var dateSeparator = '/';
		var timeSeparator = ":";
		var date;
		if (value.split("-").length == 3)
		{
			date = new Date(value.replace(/-/g, "/"));
		}
		else
		{
			date = new Date(value.match(/\d+/)[0] * 1);
		}
		var day = date.getDate();
		day = (day < 10 ? '0' : '') + day;
		retVal += day + dateSeparator;
		var month = (date.getMonth() + 1);
		month = (month < 10 ? '0' : '') + month;
		retVal += month + dateSeparator;
		retVal += date.getFullYear();
		var hours = date.getHours();
		var amPm = "AM";
		if (hours > 12)
		{
			retVal += " " + (hours - 12) + timeSeparator;
			amPm = "PM";
		}
		else if (hours == 12)
		{
			retVal += " 12" + timeSeparator;
			amPm = "PM";
		}
		else
		{
			retVal += " " + (hours < 10 ? '0' : '') + hours + timeSeparator;
			amPm = "AM";
		}
		var minutes = date.getMinutes();
		minutes = (minutes < 10 ? '0' : '') + minutes;
		retVal += minutes + " " + amPm;
	}
	return retVal;
}

function convertBytesToKb(bytes)
{
	return parseFloat(bytes) / 1000;
}

function Refresh_Click()
{
	window.parent.ReloadActiveTab();
}

function PrintButton_Grid()
{
	$($(".buttons-print")[0]).click();
}

function ResizeDataTableDiv()
{
	$("#RecycleBinDiv").css("height", "calc(100% - (" + 53 + "px))");
	var table = $('#DataTable').DataTable();
	table.columns.adjust().draw();
	CheckGridScrollbar();
	CheckGridEmpty();
}

function CheckGridEmpty()
{
	if ($('#RecycleBinDiv tbody tr').length == 1 && $('#RecycleBinDiv tbody tr td').hasClass("dataTables_empty"))
	{
		$("#ToggleFilter").click();
	}
}

function CheckGridScrollbar()
{
	if ($("#RecycleBinDiv .dataTables_scrollBody").get(0).scrollHeight > $("#DataTableDiv .dataTables_scrollBody").height())
	{
		$("#RecycleBinDiv .dataTables_scrollHead").css("width", "calc(100% - 15px)");
		if ("${se.language1}"=="AR")
		{
			$("#RecycleBinDiv .dataTables_scrollHead").css("margin-left", "15px");
		}
		else
		{
			$("#RecycleBinDiv .dataTables_scrollHead").css("margin-right", "15px");
		}
	}
	else
	{
		$("#RecycleBinDiv .dataTables_scrollHead").css("width", "100%");
		if ("${se.language1}"=="AR")
		{
			$("#RecycleBinDiv .dataTables_scrollHead").css("margin-left", "0px");
		}
		else
		{
			$("#RecycleBinDiv .dataTables_scrollHead").css("margin-right", "0px");
		}
	}
}

function imgRenderer(DocIcon, checkoutUser, contentTypeId)
{
	if (typeof (DocIcon) == "undefined" || DocIcon == "" || DocIcon == null)
	{
		var retVal = "<img src='" + j2eServerHtml + "Images/leaf.svg'/>";
		if (contentTypeId == "cabinet")
		{
			retVal = "<img src='" + j2eServerHtml + "css/images/ClosedMainFolder.svg'/>";
		}
	}
	else
	{
		var docIconsPaths = iconsList;
		var iconName = docIconsPaths[DocIcon];
		if (typeof (iconName) == "undefined")
		{
			// iconName = defaultIcon;
			iconName = "ICGEN.GIF";
		}
		var retVal = "<img src='" + j2eServerHtml + "Images/" + iconName.toLowerCase() + "'/>";
		if (typeof (checkoutUser) != "undefined" && checkoutUser != "")
		{
			// if (typeof (LCID) != "undefined" && LCID == "1025" || LCID ==
			// "12289") {
			// retVal += "<img src='/_layouts/15/images/checkoutoverlay.gif'
			// title='" + resources_FileCheckedoutBy + " " + checkoutUser + "'
			// style='right:-7; width:9px;
			// height:9px;bottom:-2px;position:relative;'>";
			// }
			// else {
			retVal += "<img src='" + j2eServerHtml + "Images/checkoutoverlay.gif' title='" + resources_FileCheckedoutBy + " " + checkoutUser + "' style='left:-7; width:9px; height:9px;bottom:-2px;/*position:relative;*/'>";
			// }
		}
	}
	return retVal;
}

function NavigateFormGridButton()
{
	LoadAttachmentsCombo();
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	var data = table.row(".selected");
	if (checkedItemsNumber.length == 1)
	{
		if (table.row(".selected").data().DocIcon != null)
		{
			if (togglePreview)
			{
				window.parent.$('#PreviewDiv').show();
				parent.$("#tabs").tabs();
				if ((isFirefox || isChrome) && "${se.language1}"=="AR" )
				{
					$(".ui-tabs .ui-tabs-nav li").css("float", "right");
					$("#viewerToggleIcon").css("transform", "rotate(0deg)");
				}
				if ("${se.language1}"=="AR")
				{
					parent.$("#viewerToggleIcon").attr("title", resources_MinPreview);
					parent.$("#viewerToggleIcon").removeClass("fa-angle-double-up");
					parent.$("#viewerToggleIcon").addClass("fa-angle-double-down");
				}
				$(parent.document.getElementById('GridControlDiv')).css("width", "50%");
				// ResizeDataTableContainer(50);
				// RefreshToolbar();
				// ResizeDataTableDiv();
				var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
				if ("${se.language1}"=="AR")
				{
					$(".buttonDiv").css("margin-right", parentWidth / 8 + "px");
				}
				else
				{
					$(".buttonDiv").css("margin-left", parentWidth / 8 + "px");
				}
				if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
				{
					// LoadProperties();
					viewerLoaded = false;
					var tableName = data.data().TableName;
					var DBName = data.data().DBName;
					var code = data.data().FileRef;
					LoadViewer(tableName, DBName, code);
					// viewerLoaded = true;
					firstClick = false;
				}
				parent.$("#tabs").tabs("option", "active", 2);
				togglePreview = false;
			}
			else
			{
				parent.$("#PreviewDiv").hide();
				parent.$("#GridControlDiv").show();
				togglePreview = true;
				parent.$("#GridControlDiv").css("width", "100%");
				// ResizeDataTableContainer(100);
				RefreshToolbar();
				ResizeDataTableDiv();
				parent.$('#tabs').tabs('destroy');
				var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
				if ("${se.language1}"=="AR")
				{
					window.parent.$("#openSearchResult").css("left", "0%");
					$(".buttonDiv").css("margin-right", parentWidth + "px");
				}
				else
				{
					window.parent.$("#openSearchResult").css("right", "0%");
					$(".buttonDiv").css("margin-left", parentWidth + "px");
				}
			}
		}
	}
	else
	{
		if (togglePreview)
		{
			window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
		}
		else
		{
			parent.$("#PreviewDiv").hide();
			parent.$("#GridControlDiv").show();
			togglePreview = true;
			parent.$("#GridControlDiv").css("width", "100%");
			// ResizeDataTableContainer(100);
			parent.$("#topBar").show();
			RefreshToolbar();
			ResizeDataTableDivUnPreview();
			parent.$('#tabs').tabs('destroy');
			var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
			if ("${se.language1}"=="AR")
			{
				$(".buttonDiv").css("margin-right", parentWidth + "px");
			}
			else
			{
				$(".buttonDiv").css("margin-left", parentWidth + "px");
			}
		}
	}
}

function LoadAttachmentsCombo(row)
{
	var selectedRow = null;
	var data = null;
	if (row != undefined)
	{
		selectedRow = table.rows(row).data();
		data = selectedRow[0];
		parent.$("#previewedSubject").text(data["DOCNAME"]);
	}
	else
	{
		selectedRow = table.rows('.selected').data();
		data = selectedRow[0];
		parent.$("#previewedSubject").text(data["DOCNAME"]);
	}
	if (data != undefined)
	{
		var ID = data["UniqueId"];
		var CTType = data["CTType"];
		if (CTType == "MULTI")
		{
			var attach = window.parent.$("#AttachmentsCombobox");
			attach.html("<option value='" + data["FileRef"] + "'>" + data["DOCNAME"] + "</option>");
		}
		else
		{
			var data = {
				s_cmd: "GetDocumentAttachements",
				"ID": ID,
				"CTType": CTType
			};
			CallWebMethod("DMSC", data, function (result)
			{
				var data = result.d;
				if (data.length > 0)
				{
					var html = "";
					data.forEach(function (entry)
					{
						html += "<option value='" + entry.docId + "'>" + entry.fileName + "</option>";
					});
					var attach = $(document.getElementById("AttachmentsCombobox"));
					attach.html(html);
				}
				else
				{
					var attach = $(document.getElementById("AttachmentsCombobox"));
					attach.html("<option value=''>No Attachments</option>");
				}
			}, function (response) {
				 alertMessage(resources_Warning, response.responseText, resources_Ok);

			});
		}
	}
}

function ReBuildGrid()
{
	table.ajax.reload();
}

function LoadViewer(tableName, DBName, code)
{
	if (!viewerLoaded)
	{
		var frmthumbnailsFrame = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&UseFM=yes&id=" + code + "&DBName=" + DBName;
		window.parent.$("#viewerFrame").attr('src', frmthumbnailsFrame);
		viewerLoaded = true;
		if ("${se.language1}"=="AR")
		{
			window.parent.$("#openSearchResult").css("left", "51%");
		}
		else
		{
			window.parent.$("#openSearchResult").css("right", "51%");
		}
	}
}
