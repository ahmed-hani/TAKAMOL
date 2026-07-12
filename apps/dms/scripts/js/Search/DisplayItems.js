var togglePreview = true;
var toggleGrid = true;
var viewerLoaded = false;
var toolbarHeight;
var toolbarControls;
var menuItems;
var tableName;
window.onresize = function ()
{
	try
	{
		RefreshToolbar();
	}
	catch (err)
	{}
	if ($('#DataTable tbody tr').length > 0)
	{
		ResizeDataTableDiv();
	}
};
$.extend(
{
	getUrlVars: function ()
	{
		var vars = [],
			hash;
		var hashes = window.location.href.slice(window.location.href.indexOf('?') + 1).split('&');
		for (var i = 0; i < hashes.length; i++)
		{
			hash = hashes[i].split('=');
			vars.push(hash[0]);
			vars[hash[0]] = hash[1];
		}
		return vars;
	},
	getUrlVar: function (name)
	{
		return $.getUrlVars()[name];
	}
});

function NavigateFormGridButtonDynamic(DBName, tableName, code)
{
	$("#PreviewDiv").show();
	$("#tabs").tabs();
	if ("${se.language1}"=="AR")
	{
		$("#viewerToggleIcon").attr("title", resources_MinPreview);
		$("#viewerToggleIcon").removeClass("fa-angle-double-up");
		$("#viewerToggleIcon").addClass("fa-angle-double-down");
	}
	$("#GridControlDiv").css("width", "75%");
	LoadViewer(tableName, DBName, code);
	$("#tabs").tabs("option", "active", 3);
	togglePreview = false;
}

function NavigateFormGridButton()
{
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	var data = table.row(".selected");
	if (checkedItemsNumber.length == 1)
	{
		if (table.row(".selected").data().DocIcon != null)
		{
			if (togglePreview)
			{
				// window.parent.showLoading();
				$("#PreviewDiv").show();
				/* $("#tabs").tabs(); */
				if ((isFirefox || isChrome) &&  ("${se.language1}"=="AR"))
				{
					$(".ui-tabs .ui-tabs-nav li").css("float", "right");
					$("#viewerToggleIcon").css("transform", "rotate(0deg)");
				}
				if ("${se.language1}"=="AR")
				{
					$("#viewerToggleIcon").attr("title", resources_MinPreview);
					$("#viewerToggleIcon").removeClass("fa-angle-double-up");
					$("#viewerToggleIcon").addClass("fa-angle-double-down");
				}
				$("#GridControlDiv").css("width", "50%");
				//ResizeDataTableContainer(50);
				$("#topBar").hide();
				RefreshToolbar();
				ResizeDataTableDiv();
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
					//LoadProperties();
					viewerLoaded = false;
					var tableName = data.data().TableName;
					var DBName = data.data().DBName;
					var code = data.data().ID.split("%%")[1];
					LoadViewer(tableName, DBName, code);
					//viewerLoaded = true;
					firstClick = false;
				}
				/* $("#tabs").tabs("option", "active", 2); */
				togglePreview = false;
			}
			else
			{
				$("#PreviewDiv").hide();
				$("#GridControlDiv").show();
				togglePreview = true;
				$("#GridControlDiv").css("width", "100%");
				//ResizeDataTableContainer(100);
				RefreshToolbar();
				ResizeDataTableDiv(true);
				$("#topBar").show();
				/* $('#tabs').tabs('destroy'); */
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
	else
	{
		if (togglePreview)
		{
			window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
		}
		else
		{
			$("#PreviewDiv").hide();
			$("#GridControlDiv").show();
			togglePreview = true;
			$("#GridControlDiv").css("width", "100%");
			//ResizeDataTableContainer(100);
			$("#topBar").show();
			RefreshToolbar();
			ResizeDataTableDivUnPreview();
			$('#tabs').tabs('destroy');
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

function ResizeDataTableDiv(isClose)
{
	
	var topBarSize = document.getElementById("searchfield").clientHeight;
	toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	var diveSize = topBarSize + toolbarHeight;
	if (diveSize > 50) diveSize = 83;
	if (isClose) diveSize = 83;
	$("#DataTableDiv").css("height", "calc(100% - " + diveSize + "px");
	//$("#DataTableDiv").css("height", "100%");
	/* 	var table = $('#DataTable').DataTable(); */
	/* table.columns.adjust().draw(false); */
	CheckGridScrollbar();
}

function ResizeDataTableDivUnPreview()
{
	var topBarSize = document.getElementById("searchfield").clientHeight;
	toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	var diveSize = topBarSize + toolbarHeight;
	$("#DataTableDiv").css("height", "calc(100% - " + 83 + "px");
	//$("#DataTableDiv").css("height", "100%");
	/* var table = $('#DataTable').DataTable(); */
	/* table.columns.adjust().draw(false); */
	CheckGridScrollbar();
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

function SelectPropertiesTab()
{
	viewerLoaded = false;
	$("#tabs").tabs("option", "active", 3);
	$("#viewerFrame").attr('src', '');
	//$("#ItemPropertiesFrame").attr('src', '');
	LoadViewer();
}

function ResizeDataTableContainer(percent)
{
	var genericGridContainerSize = document.getElementById("MainContainer").clientWidth;
	genericGridContainerSize = genericGridContainerSize * (percent / 100);
	$('#DataTableDiv').css("width", genericGridContainerSize);
	//var table = $('#DataTable').DataTable();
	//table.columns.adjust().draw();
	//CheckGridScrollbar();
	//CheckGridEmpty();
}

function OpenFullViewerPanel()
{
	//   window.parent.showLoading();
	if (toggleGrid)
	{
		$("#GridControlDiv").hide();
		$("#PreviewDiv").css("width", "100%");
		$("#tabs > ul").css("cssText", "left:0 !important");
		if ("${se.language1}"=="AR")
		{
			$("#viewerToggleIcon").attr("title", resources_MaxPreview);
			$("#viewerToggleIcon").removeClass("fa-angle-double-down");
			$("#viewerToggleIcon").addClass("fa-angle-double-up");
		}
		else
		{
			$("#viewerToggleIcon").attr("title", resources_MinPreview);
			$("#viewerToggleIcon").removeClass("fa-angle-double-up");
			$("#viewerToggleIcon").addClass("fa-angle-double-down");
		}
		//if ($(".ui-state-active a").attr("href") == "#fullViewerTab") {
		//    $("#tabs").tabs("option", "active", 3);
		//}
		//else {
		//    $("#tabs").tabs("option", "active", 2);
		//}
		//$("#tabs").tabs("option", "active", 2);
		if ($(".ui-state-active").attr("id") != "closeId")
		{
			$(".ui-state-active").click();
		}
		toggleGrid = false;
	}
	else
	{
		$("#GridControlDiv").show();
		$("#GridControlDiv").css("width", "50%");
		$("#tabs > ul").css("cssText", "left:50% !important");
		//ResizeDataTableContainer(50);
		$("#PreviewDiv").css("width", "calc(50% - 1px)");
		if ("${se.language1}"=="AR")
		{
			$("#viewerToggleIcon").attr("title", resources_MinPreview);
			$("#viewerToggleIcon").removeClass("fa-angle-double-up");
			$("#viewerToggleIcon").addClass("fa-angle-double-down");
		}
		else
		{
			$("#viewerToggleIcon").attr("title", resources_MaxPreview);
			$("#viewerToggleIcon").removeClass("fa-angle-double-down");
			$("#viewerToggleIcon").addClass("fa-angle-double-up");
		}
		//if ($(".ui-state-active a").attr("href") == "#fullViewerTab") {
		//    $("#tabs").tabs("option", "active", 3);
		//}
		//else {
		//    $("#tabs").tabs("option", "active", 2);
		//}
		//$("#tabs").tabs("option", "active", 2);
		if ($(".ui-state-active").attr("id") != "closeId")
		{
			$(".ui-state-active").click();
		}
		toggleGrid = true;
	}
}

function ViewFileChanged(Element)
{
	var frmthumbnailsFrame = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&UseFM=yes&id=getdocs:///DocMapCSDOCS.dPortal/" + $(Element).val() + "&DBName=" + DBName+"&fromDMS=true";
	$("#viewerFrame").attr('src', frmthumbnailsFrame);
}

function LoadViewer(tableName, DBName, code)
{
	if (!viewerLoaded)
	{
		var frmthumbnailsFrame = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&UseFM=yes&id=" + $("#filePath").val() + "&DBName=" + DBName+"&fromDMS=true";
		console.log(frmthumbnailsFrame);
		$("#viewerFrame").attr('src', frmthumbnailsFrame);
		viewerLoaded = true;
	}
}

function LoadProperties()
{
	var propertiesUrl = j2eServerIframe + "Properties/ItemProperties.html&folderId=" + getQuerystring("folderId") + "&itemId=" + $("#fileId").val() + "&isPreview=1";
	$("#ItemPropertiesFrame").attr('src', propertiesUrl);
}
// START ===== ajd build the navigation breadcrumb---------- 2:01PM 9-5-2016
function buildCrumbs()
{
	var crumb = document.getElementById("navCrumbs");
	crumb.innerHtml = "";
	$.ajax(
	{
		type: "POST",
		url: "DMSC",
		data:
		{
			s_cmd: "getfolderpath",
			"folderId": $.getUrlVars('folderId').folderId
		},
		dataType: "json",
		success: function (retVal)
		{
			var li;
			var a;
			for (var pathIndex = 0; pathIndex < retVal.headers.length; pathIndex++)
			{
				/* li = document.createElement("li"); */
				a = document.createElement("a");
				a.setAttribute("href", "#");
				a.setAttribute("onClick", "OpenFolderFromBreadCrumb(" + JSON.stringify([retVal.headers[pathIndex]]) + ")");
				a.setAttribute("z-index", "pathIndex");
				a.setAttribute("class", "cumbA");
				a.innerHTML = retVal.headers[pathIndex].Name;
				crumb.appendChild(a);
				if (pathIndex != retVal.headers.length - 1) crumb.innerHTML += "<div class='cumbA'>&nbsp >> &nbsp </div>"
					/* crumb.appendChild(li); */
			}
		},
		error: function (errorRetVal) {}
	});
}

function LoadLink()
{
	var linkUrl = siteUrl + "/_layouts/15/DMS2013/Links/DisplayLinks.aspx?fileId=" + $("#fileId").val() + "&isPreview=1";
	$("#linkFrame").attr('src', linkUrl);
}

function LoadDiscussion()
{
	var discussionUrl = siteUrl + "/_layouts/15/DMS2013/Comments/ViewComment.aspx?fileId=" + $("#fileId").val() + "&isPreview=1";
	$("#discussionFrame").attr('src', discussionUrl);
}
/* mab */
$(document).ready(function() {

	tableName = "${TableName}";
	buildCrumbs();
	if ("${se.language1}" == "AR")
	{
		$("head").append('<link href="apps/dms/scripts/css/jquery.dataTables.ar-SA.css" rel="stylesheet" />');
	}
	else
	{
		$("head").append('<link href="apps/dms/scripts/css/jquery.dataTables.min.css" rel="stylesheet" />');
	}
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		// The key needs to match your method's input parameter (case-sensitive).
		dataType: "json",
		data:
		{
			"menuType": "grid",
			"s_cmd": "getmenus",
			"folderId": $.getUrlVars('folderId').folderId
		},
		success: function (retVal)
		{
			toolbarControls = retVal.d.toolbar;
			menuItems = retVal.d.menuItems;
			$.when($.getScript('ShowPage?Template=apps/dms/scripts/js/Common/GenericGrid.js&UseFM=yes')).done(function ()
			{
				//$("#views").html(LoadViews());
				BuildToolbarButtons();
				buildDynamicGrid("${TableName}", $.getUrlVars('folderId').folderId);
				RefreshToolbar();

			});
		}
	});
});

function GetCustomContextMenu(itemId)
{
	var customMenu;
	var menuObject;
	var fileId = JSON.stringify(itemId);
	$.ajax(
	{
		type: "POST",
		url: "DisplayItems.aspx/GetSpecificMenuItems",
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
			window.parent.alertMessage(resources_Warning, resources_Failed, resources_Ok);
		}
	});
	menuObject = {
		fileId: itemId.fileId,
		menu: customMenu
	};
	return menuObject;
}

function ReBuildGrid()
{
	var table = $('#DataTable').DataTable();
	$("#DataTableDiv").show();
	table.columns.adjust().draw();
}

function alertMessage(title, message, buttontext)
{
	window.parent.alertMessage(title, message, buttontext);
}

function ViewDocumentGrid()
{
	window.parent.maximize = true;
	var width = $(window.parent).width();
	var height = $(window.parent).height();
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length != 1)
	{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}
	else
	{
		var rowItem = table.rows('.selected').data()[0];
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		if (typeof (GetMainParentWindow(window).custom_viewerMode) != "undefined")
		{
			viewerMode = GetMainParentWindow(window).custom_viewerMode;
		}
		//var url = "/_layouts/15/EverSuite.Viewer/MainViewer.aspx?isDlg=1&displaymode=fitwidth&ItemGuid=" + rowItem.UniqueId;
		var url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&id=" + $("#filePath").val() + "&isDlg=1&displaymode=fitwidth&UseFM=yes&id=" + rowItem.UniqueId+"&fromDMS=true";
		url = "AisManager?Action=ViewDoc&Location=" + $("#filePath").val() + "&TableName=" + $("#TableName").val() + "&DBName=" + $("#DBName").val() + "&ContextParams=";
		url = "ShowPage?Template=Records/frmThumbnails.htm&DBName=" + $("#DBName").val() + "&TableName=" + $("#TableName").val() + "&Code=" + rowItem.UniqueId.split("%%")[1];
		url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&UseFM=yes&id=" + $("#filePath").val()+"&fromDMS=true";
		if (rowItem.ListId != undefined)
		{
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + rowItem.ListId, width, height, resources_DocumentView + " - " + rowItem.FileLeafRef, false, function ()
			{
				window.parent.maximize = false;
			});
		}
		else
		{
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + folderId, width, height, resources_DocumentView + " - " + rowItem.FileLeafRef, false, function ()
			{
				window.parent.maximize = false;
			});
		}
	}
}

function AddToFavoriteClicked()
{
	//var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	//if (checkedItemsNumber.length != 1) {
	//    window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	//}
	//else {
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	var rowItem = table.rows('.selected').data()[0];
	var url = "Favorites/AddFavorites.html?NewFolder=0&UseFM=yes&nodeId=" + folderId + "&recordId=" + rowItem.UniqueId + "&recordName=" + rowItem.FileLeafRef;
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '600', resources_AddToFavorite, false);
	//}
}

function addSingleFileButton(node)
{
	var defaultContentTypeId = "";
	var url = "";
	var nodeId = getQuerystring("folderId");
	//EAS Get default Content Type ID
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"folderId": nodeId,
			"s_cmd": "getcontenttypeorder"
		},
		dataType: "json",
		success: function (retVal)
		{
			var data = retVal.d;
			/*if(data != "error"){
                    		for (var i = 0; i < data.DataSource.length; i++) {
                    			if(data.DataSource[i].Order == "1"){
                    				defaultContentTypeId = data.DataSource[i].ContentTypeId;
                    				url = "Upload/UploadFile.html?folderId=" + node.id + "&ContentTypeId="+defaultContentTypeId;
                    			}
                    		}
                    		if(url == ""){
                    			url = "Upload/UploadFile.html?folderId=" + node.id;
                    		}
                        }
                        else{
                            url = "Upload/UploadFile.html?folderId=" + node.id;
                        }*/
			if (data != "error")
			{
				var contentType = data.DataSource[0].ContentTypeId;
				var url = j2eServerIframe + "Properties/ItemPropertiesForSingleFile.html&mode=Edit&folderId=" + nodeId + "&ContentTypeId=" + contentType + "&UseFM=yes&formType=insert";
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500', '300', resources_AddRecord, false);
				window.parent.ResizeDialog(800, 550);
				window.parent.hideLoading();
			}
		},
		failure: function (response)
		{
			alertMessage(resources_Warning, response.d, resources_Ok);
		}
	});
	//                var url = "Upload/UploadFile.html?folderId=" + node.id;
	//                OpenDialog('DialogIframe', 'DialogDiv', url, '500', '300', resources_UploadSingleFile, false);
}

function AddBatchFiles()
{
	var defaultContentTypeId = "";
	var url = "";
	//EAS Get default Content Type ID
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"folderId": getQuerystring("folderId"),
			"s_cmd": "getcontenttypeorder"
		},
		dataType: "json",
		success: function (retVal)
		{
			var data = retVal.d;
			if (data != "error")
			{
				for (var i = 0; i < data.DataSource.length; i++)
				{
					if (data.DataSource[i].Order == "1")
					{
						defaultContentTypeId = data.DataSource[i].ContentTypeId;
						url = "Upload/BatchChooser.html?folderId=" + getQuerystring("folderId") + "&ContentTypeId=" + defaultContentTypeId;
					}
				}
				if (url == "")
				{
					url = "Upload/BatchChooser.html?folderId=" + getQuerystring("folderId");
				}
			}
			else
			{
				url = "Upload/BatchChooser.html?folderId=" + getQuerystring("folderId");
			}
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '200', resources_AddBatch, false, function ()
			{
				ReBuildGrid();
				if ($("#DialogIframe").length > 0)
				{
					if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
					{
						$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
					}
				}
			});
		},
		failure: function (response)
		{
			alertMessage(resources_Warning, response.d, resources_Ok);
		}
	});
}
var cacheGuid = guid();

function GoToScanFile()
{
	var url;
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + guid();
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false, function ()
	{
		ReBuildGrid();
		if ($("#DialogIframe").length > 0)
		{
			if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
			{
				$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
			}
		}
	});
}

function GoToUploadFiles()
{
	cacheGuid = guid();
	var defaultContentTypeId = "";
	var url = "";
	//EAS Get default Content Type ID
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"folderId": getQuerystring("folderId"),
			"s_cmd": "getcontenttypeorder"
		},
		dataType: "json",
		success: function (retVal)
		{
			var data = retVal.d;
			if (data != "error")
			{
				for (var i = 0; i < data.DataSource.length; i++)
				{
					if (data.DataSource[i].Order == "1")
					{
						defaultContentTypeId = data.DataSource[i].ContentTypeId;
						url = j2eServerIframe + "Upload/UploadMultiple.html&CSRFId=${CSRFId}&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromMultiple=1&ContentTypeId=" + defaultContentTypeId;
					}
				}
				if (url == "")
				{
					url = j2eServerIframe + "Upload/UploadMultiple.html&CSRFId=${CSRFId}&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromMultiple=1";
				}
			}
			else
			{
				url = j2eServerIframe + "Upload/UploadMultiple.html&CSRFId=${CSRFId}&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromMultiple=1";
			}
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false, function ()
			{
				ReBuildGrid();
				if ($("#DialogIframe").length > 0)
				{
					if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
					{
						$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
					}
				}
			});
		},
		failure: function (response)
		{
			alertMessage(resources_Warning, response.d, resources_Ok);
		}
	});
}

function GoToScanWithSeperator()
{
	var url;
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromScanSeperator=1";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false, function ()
	{
		ReBuildGrid();
		if ($("#DialogIframe").length > 0)
		{
			if (typeof ($("#DialogIframe")[0].contentWindow.DeleteFolderOnClose) != "undefined")
			{
				$("#DialogIframe")[0].contentWindow.DeleteFolderOnClose();
			}
		}
	});
}
