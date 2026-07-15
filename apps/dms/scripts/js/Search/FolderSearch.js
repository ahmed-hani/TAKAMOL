var toolbarControls;
var menuItems;

$(document).ready(function () {	 

	var textSearch = getQuerystring('textSearch');
	$('#folderSearchFrame').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&CSRFId=${CSRFId}&DBName=DMS&TableName=HDSNODE_FOLDER_SEARCH&l_tableparams=HDSNODE_FOLDER_SEARCH&extraColumnsLeft=goTo&searchText="+textSearch+"&hasSelectAll=false&JSADDON=apps/dms/scripts/js/Search/datatable_folderSearch_addon.js");
	
//	SearchFolder(textSearch);
	/*if (getQuerystring("isDMS", "") == "1")
	{
		$("#subFolders").css("display", "none");
	}*/

});

function SearchFolder(textSearch)
{
	//  window.parent.showLoading();
	var textValue = textSearch; //$("#txtSearch").val();
	$("#buttonsAction").html("");
	var includeSubFolders = $("#includeSubFolders").is(":checked");
	if (getQuerystring("isDMS", "") == "1")
	{
		includeSubFolders = true;
	}
	
	var dataS =
	{
			filterText: textValue,
			includeSubFolders: includeSubFolders,
			folderId: getQuerystring('folderId'),
			lang: "${se.language1}",
			"s_cmd": "folderSearch"
		};
	CallWebMethod(j2eServerConnector, dataS, function (retVal)
			{
		var res = JSON.stringify(retVal.d);
		if (res.indexOf("</error>") > -1)
		{
			if (res.split("</error>")[0] == "SPQueryThrottledException")
			{
				if (getQuerystring("isDMS", "") == "1")
				{
					window.parent.alertMessage(resources_Warning, resources_ThrottlingMsgWeb, resources_Ok);
				}
				else
				{
					window.parent.alertMessage(resources_Warning, resources_ThrottlingMsg, resources_Ok);
				}
			}
			else
			{
				window.parent.alertMessage(resources_Warning, resources_QueryInvalid, resources_Ok);
			}
		}
		else
		{
			var griddata = retVal.d; //JSON.parse(retVal.d);
			if ($('#DataTable tbody tr').length > 0)
			{
				var table = $('#DataTable').DataTable();
				table.destroy();
				$('#DataTable').empty();
			}
			
			
			var data =
				{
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
						BuildGrid(griddata);
						ResizeDataTableDiv();
						$("#DataTableDiv").show();
					})
				}, function (fail) {
					 alertMessage(resources_Warning, response.responseText, resources_Ok);
});
		}
		window.parent.hideLoading();
	}, function (fail) {

		 alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
	
	
	
	$("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Minimize.png");
	$("#MainDiv").hide();
	$("#DisplaySearchResult").css("height", "100%");
	$("#DisplaySearchResult").css("display", "block");
	$("#SearchResult").css("height", "calc(100% - 35px)");
	$("#DataTableDiv").css("height", "calc(100% - 40px)");
	isOpened = true;
}
window.onresize = function ()
{
	if ($('#DataTable tbody tr').length > 0)
	{
		ResizeDataTableDiv();
		RefreshToolbar();
	}
};

function ResizeDataTableDiv()
{
	toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	$("#DataTableDiv").css("height", "calc(100% - (" + toolbarHeight + "px))");
	var table = $('#DataTable').DataTable();
	table.columns.adjust().draw();
	CheckGridScrollbar();
	CheckGridEmpty();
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
		if ("${se.language1}"=="AR")
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-left", "0px");
		}
		else
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-right", "0px");
		}
	}
}
/*
function GetCustomContextMenu(itemId)
{
	var customMenu;
	var menuObject;
	itemId["language"] = "${se.language1}";
	var fileId = JSON.stringify(itemId);
	
	
	$.ajax(
	{
		type: "POST",
		url: "FolderSearch.aspx/GetSpecificMenuItems",
		async: false,
		data: fileId,
		contentType: "application/json; charset=utf-8",
		dataType: "json",
		success: function (retVal)
		{
			customMenu = JSON.parse(retVal.d);
		},
		error: function (retVal)
		{
			window.parent.alertMessage(resources_Warning, retVal.error.toString(), resources_Ok);
		}
	});
	menuObject = {
		fileId: itemId.fileId,
		menu: customMenu
	};
	return menuObject;
}*/

function SaveQuery()
{
	//    window.parent.showLoading();
	var filterText = $("#txtSearch").val();
	if (filterText == "")
	{
		//    window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_EnterTextBeforeSave, resources_Ok);
		return false;
	}
	var queryText = "<Where><And><BeginsWith><FieldRef Name='ContentTypeId'/><Value Type='ContentTypeId'>0x0120</Value></BeginsWith><Contains><FieldRef Name='FileLeafRef'/><Value Type='File'>" + filterText + "</Value></Contains></And></Where>";
	var queryGuid = guid();
	//var siteQGuid = guid();
	if (sessionStorage.getItem("queries") == null)
	{
		var queries = [];
		queries.push(
		{
			key: queryGuid,
			value: queryText
		});
		var viewfields = [];
		viewfields.push(
		{
			key: queryGuid,
			value: "<FieldRef Name='Title'/><FieldRef Name='FileLeafRef'/><FieldRef Name='UniqueId'/><FieldRef Name='PermMask'/>"
		});
		sessionStorage.setItem("viewFields", JSON.stringify(viewfields));
		sessionStorage.setItem("queries", JSON.stringify(queries));
	}
	else
	{
		var queries = JSON.parse(sessionStorage.getItem("queries"));
		var viewfields = JSON.parse(sessionStorage.getItem("viewFields"));
		viewfields.push(
		{
			key: queryGuid,
			value: "<FieldRef Name='Title'/><FieldRef Name='FileLeafRef'/><FieldRef Name='UniqueId'/><FieldRef Name='PermMask'/>"
		});
		queries.push(
		{
			key: queryGuid,
			value: queryText
		});
		sessionStorage.setItem("viewFields", JSON.stringify(viewfields));
		sessionStorage.setItem("queries", JSON.stringify(queries));
	}
	var url = "/_layouts/15/DMS2013/Search/DisplayQueries.aspx?saveQuery=1&queryId=" + queryGuid + "&folderId=" + getQuerystring("folderId", "") + "&contentTypeId=0x0120&includeSubFolders=" + $("#includeSubFolders").is(":checked");
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500', '400', resources_SaveQuery);
}

function onkeypressEnterStartSearch(event)
{
	if (event.keyCode == 13)
	{
		SearchFolder();
		event.preventDefault();
		//return true;
	}
	// return false;
}
var isOpened = false;

function openFullSearchResult()
{
	if (isOpened)
	{
		$("#MainDiv").css("height", "20%");
		$("#MainDiv").slideDown("medium");
		$("#DisplaySearchResult").css("height", "80%");
		$("#SearchResult").css("height", "calc(100% - 35px)");
		$("#DataTableDiv").css("height", "calc(100% - 40px)");
		$("#arrowUpDown").attr("src", "/_layouts/15/DMS2013/css/images/Maximize-up.png");
		isOpened = false;
	}
	else
	{
		$("#arrowUpDown").attr("src", "/_layouts/15/DMS2013/css/images/Minimize.png");
		$("#MainDiv").slideUp("medium");
		$("#DisplaySearchResult").css("height", "100%");
		$("#SearchResult").css("height", "calc(100% - 35px)");
		$("#DataTableDiv").css("height", "calc(100% - 40px)");
		isOpened = true;
	}
}

function ViewFiles_Click()
{
	//    window.parent.showLoading();
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length != 1)
	{
		//   window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}
	else
	{
		var rowItem = table.rows('.selected').data()[0];
		window.parent.CreateTab(NameParser(rowItem.FileLeafRef), UniqueIdParser(rowItem.UniqueId), 'DisplayItems.aspx?folderId=' + UniqueIdParser(rowItem.UniqueId));
	}
}

function UniqueIdParser(uniqueId)
{

	return uniqueId;
}

function NameParser(name)
{
	
	return name;
}

function ReBuildGrid()
{
	$("#DataTableDiv").hide();
	if ($('#DataTable tbody tr').length > 0)
	{
		var table = $('#DataTable').DataTable();
		table.destroy();
		$('#DataTable').empty();
	}
	var textSearch = getQuerystring('textSearch');
	SearchFolder(textSearch);
	var table = $('#DataTable').DataTable();
	table.columns.adjust().draw();
	RefreshToolbar();
}

function OpenLocation_Click()
{
	var rowItem = table.rows('.selected').data()[0];
	sessionStorage.setItem("LocationRowId", UniqueIdParser(rowItem.UniqueId).toString().toLowerCase());
	var folderId;
	var data = JSON.stringify(
	{
		itemId: UniqueIdParser(rowItem.UniqueId)
	});
	var rootNode = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + webId));
	window.parent.$("#jstree").jstree("open_node", rootNode);
	CallWebMethod("FolderSearch.aspx/GetFolderHeirarchyById", data, function (retVal)
	{
		window.parent.$('#jstree').jstree("deselect_all");
		folderStructure = JSON.parse(retVal.d);
		var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
		folderStructure.splice(folderStructure.length - 1, 1);
		var currentNode = node;
		while (folderStructure.length > 0 && node && node.state.loaded)
		{
			node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
			if (node)
			{
				folderStructure.splice(folderStructure.length - 1, 1);
				currentNode = node;
			}
		}
		sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
		if (folderStructure.length == 0)
		{
			window.parent.$('#jstree').jstree("select_node", node);
		}
		//findPosition(window.parent.document.getElementById(currentNode.id))[1] - window.parent.$("#jstree")[0].offsetHeight / 2);
		//if (!currentNode.state.opened) {
		window.parent.$("#jstree").jstree("open_node", currentNode);
		if (typeof (window.screen.width) == 'number')
		{
			if ((window.screen.width) < 767)
			{
				treeOpen = false;
				ToggleTreePanel();
			}
		}
		//}
	}, function (fail) {});
}

function DeleteCabinet_Click()
{
	var rowItem = table.rows('.selected').data()[0];
	window.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, true, function ()
	{
		window.parent.showLoading();
		url = "FolderSearch.aspx/DeleteCabinet";
		var data = {
			listId: rowItem.UniqueId
		};
		data = JSON.stringify(data);
		CallWebMethod(url, data, function (retVal)
		{
			//Reload Tree
			//window.location.href = window.location.href;
			window.parent.hideLoading();
			if (retVal.d.indexOf("</nopermission>") > -1)
			{
				window.parent.alertMessage(resources_Warning, resources_NoPermissions, resources_Ok);
			}
			else if (retVal.d.indexOf("</exception>") > -1)
			{
				window.parent.alertMessage(resources_Warning, retVal.d.split("</exception>")[0], resources_Ok);
			}
			else
			{
				window.parent.alertMessage(resources_Finish, resources_DeleteSuccess, resources_Ok);
				window.parent.$("#jstree").jstree("refresh");
				ReBuildGrid();
			}
		}, function (retVal)
		{
			window.parent.hideLoading();
		});
	});
}

function ViewDocuments()
{
	var rowItem = table.rows('.selected').data()[0];
	window.parent.CreateTab(NameParser(rowItem.FileLeafRef), UniqueIdParser(rowItem.UniqueId), 'DisplayItems.aspx?folderId=' + UniqueIdParser(rowItem.UniqueId));
}
