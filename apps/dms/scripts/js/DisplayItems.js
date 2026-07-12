var togglePreview = true;
var toggleGrid = true;
var viewerLoaded = false;
var toolbarHeight;
var toolbarControls;
var menuItems;
var contextMenuItems;
var defaultViewName;
var pasteItemDisabled;
var pasteFolderId;
var defaultViewId;
var isDefault;
var oldSelect;
var tableName;
var currentOpendObject;

window.onresize = function ()
{
	try{ RefreshToolbar();}
	catch (err){}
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

function NavigateFormGridButton(objectToOpen)
{
	CounterOfNextRow = 0;
	parent.parent.closePreviewTab();
	var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();
	LoadAttachmentsCombo(data);

	if(objectToOpen == 'close')
	{
		$("#PreviewDiv").hide();
		$("#GridControlDiv").show();
		togglePreview = true;
		$("#GridControlDiv").css("width", "100%");
		ResizeDataTableContainer(100);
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
		$("#views").show();
		return;
	}
	
	if(currentOpendObject == objectToOpen){
			if (togglePreview )
			{
				// window.parent.showLoading();
				$("#PreviewDiv").show();
				// $("#tabs").tabs(); 
				if ((isFirefox || isChrome) && ("${se.language1}"=="AR"))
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
				ResizeDataTableContainer(50);
				//$("#topBar").hide();
				RefreshToolbar();
				ResizeDataTableDiv();
				
				var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
				if ("${se.language1}"=="AR")
				{
					ResizeDataTableDiv();
					$(".buttonDiv").css("margin-right", parentWidth / 8 + "px");
				}
				else
				{
					$(".buttonDiv").css("margin-left", parentWidth / 8 + "px");
				}
				if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
				{
					LoadProperties();
					viewerLoaded = false;
					var tableName = 'HDSDATALST';
					var DBName = data['HDT_OBJ_DBNAME'];
					var code = data['HDT_DKEY'];
					LoadViewer(tableName, DBName, code);
					viewerLoaded = true;
					firstClick = false;
				}
				var tableName = 'HDSDATALST';
				var DBName = data['HDT_OBJ_DBNAME'];
				var code = data['HDT_DKEY'];
				LoadViewer(tableName, DBName, code,data);
				// $("#tabs").tabs("option", "active", 2); 
				togglePreview = false;
				$("#views").hide();
			}
			else
			{
				$("#PreviewDiv").hide();
				$("#GridControlDiv").show();
				togglePreview = true;
				$("#GridControlDiv").css("width", "100%");
				ResizeDataTableContainer(100);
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
				$("#views").show();
			}
		}
		else
		{
			// window.parent.showLoading();
			$("#PreviewDiv").show();
			// $("#tabs").tabs(); 
			if ((isFirefox || isChrome) && ("${se.language1}"=="AR"))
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
			ResizeDataTableContainer(50);
			//$("#topBar").hide();
			RefreshToolbar();
			ResizeDataTableDiv();
			
			var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
			if ("${se.language1}"=="AR")
			{
				ResizeDataTableDiv();
				$(".buttonDiv").css("margin-right", parentWidth / 8 + "px");
			}
			else
			{
				$(".buttonDiv").css("margin-left", parentWidth / 8 + "px");
			}
			if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
			{
				LoadProperties();
				viewerLoaded = false;
				var tableName = 'HDSDATALST';
				var DBName = data['HDT_OBJ_DBNAME'];
				var code = data['HDT_DKEY'];
				LoadViewer(tableName, DBName, code);
				viewerLoaded = true;
				firstClick = false;
			}
			var tableName = 'HDSDATALST';
			var DBName = data['HDT_OBJ_DBNAME'];
			var code = data['HDT_DKEY'];
			LoadViewer(tableName, DBName, code,data);
			// $("#tabs").tabs("option", "active", 2); 
			togglePreview = false;
			$("#views").hide();
		}
			currentOpendObject = objectToOpen;
	}

function Old_NavigateFormGridButton()
{
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();
	//LoadAttachmentsCombo(data);
	if (checkedItemsNumber.length == 1)
	{
		if (table.row(".selected").data().DocIcon != null)
		{
			if (togglePreview)
			{
				// window.parent.showLoading();
				$("#PreviewDiv").show();
				/* $("#tabs").tabs(); */
				if ((isFirefox || isChrome) && ("${se.language1}"=="AR"))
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
				ResizeDataTableContainer(50);
				//$("#topBar").hide();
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
				ResizeDataTableContainer(100);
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
			ResizeDataTableContainer(100);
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
 
 var topBarSize = (document.getElementById("searchfield").clientHeight);
 toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
 //toolbarHeight=35;
 var diveSize = topBarSize + toolbarHeight ;
 //var diveSize =  toolbarHeight+20;
 if (diveSize > 100) diveSize = 91;
 if (isClose) diveSize = 91;
 $("#DataTableDiv").css("height", "calc(100% - " + diveSize + "px )");
// $("#DataTableDiv").css("height", "100%");
   
 var table = $('#DataTable').DataTable(); 
  table.columns.adjust().draw(false); 
 //CheckGridScrollbar();
}

function ResizeDataTableDivUnPreview()
{
	var topBarSize = (document.getElementById("searchfield").clientHeight);
	 toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	 //toolbarHeight=35;
	var diveSize = topBarSize + toolbarHeight;
	//var diveSize =  toolbarHeight+35;
	//$("#DataTableDiv").css("height", "calc(100% - " + diveSize + "px )");
	$("#DataTableDiv").css("height", "100%");
	 var table = $('#DataTable').DataTable(); 
	 table.columns.adjust().draw(false); 
	// ();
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
	var h1=$("#DataTableDiv")[0].contentWindow.$(".dataTables_scrollBody").get(0).scrollHeight;
	var h2=$("#DataTableDiv")[0].contentWindow.$(".dataTables_scrollBody").height();
	
	if (h1 > h2)
	//if ($("#DataTableDiv .dataTables_scrollBody").get(0).scrollHeight > $('#DataTableDiv')[0].height)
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
		ResizeDataTableContainer(50);
		$("#PreviewDiv").css("width", "calc(50% - 3px)");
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
	var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();
	var ID = data["HDT_DKEY"];
	var nodeId = getQuerystring("folderId");
//	url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + Element.value + "&ItemGuidHiddenField=" + ID + "&DmsHdsDkey=" + ID + "&fromDMS=true";
//	url = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+Element.value+"'&UserToken=${se.usercode}&Language=ar&documentMode='Read'"
	url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+Element.value+"'&UserToken=${se.usercode}&Language=ar&viewMode=true&documentMode=Read"
	+"&nodeId=" + nodeId;
	$("#viewerFrame").attr('src', url);
}

function LoadViewer(tableName, DBName, code,data)
{
	if (!viewerLoaded)
	{
		if (typeof (GetMainParentWindow(window).custom_viewerMode) != "undefined")
		{
			viewerMode = GetMainParentWindow(window).custom_viewerMode;
		}
		var data = {
				"itemId":data["HDT_DKEY"],
				"s_cmd": "geturlrecord"
			};

			CallWebMethod(j2eServerConnector, data, function (retVal)
			{
				if (retVal.URIGETDOCS != undefined)
				{
					var nodeId = getQuerystring("folderId");
//					url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + retVal.URIGETDOCS +"&ItemGuidHiddenField="+code+"&fromDMS=true"+"&DmsHdsDkey="+code;
//					url = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+retVal.URIGETDOCS+"'&UserToken=${se.usercode}&Language=ar&documentMode='Read'" 
					url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+retVal.URIGETDOCS+"'&UserToken=${se.usercode}&Language=ar&viewMode=true&documentMode=Read" 
					+"&nodeId=" + nodeId;
					$("#viewerFrame").attr('src', url);
				}
				else
				{
					alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
				}
			}, function (retVal)
			{
				alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
			});
	} 
}

function LoadProperties()
{
	//var propertiesUrl = siteUrl + "/Properties/ItemProperties.aspx?folderId=" + getQuerystring("folderId") + "&itemId=" + $("#fileId").val() + "&isPreview=1";
	var propertiesUrl = j2eServerIframe + "Properties/ItemProperties.html&CSRFId=${CSRFId}&folderId=" + getQuerystring("folderId") + "&itemId=" + $("#fileId").val() + "&isPreview=1";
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
			if("${se.language1}" == 'ar' || "${se.language1}" == 'AR')
			{
				for (var pathIndex = retVal.headers.length-1 ; pathIndex >= 0; pathIndex--)
				{
					/* li = document.createElement("li"); */
					a = document.createElement("a");
					a.setAttribute("href", "#");
					a.setAttribute("onClick", "OpenFolderFromBreadCrumb(" + JSON.stringify([retVal.headers[pathIndex]]) + ")");
					a.setAttribute("z-index", "pathIndex");
					a.setAttribute("class", "cumbA");
					a.innerHTML = retVal.headers[pathIndex].Name;
					if (pathIndex != retVal.headers.length - 1) crumb.innerHTML += "<div class='cumbA'>&nbsp >> &nbsp </div>";
					crumb.appendChild(a);
						/* crumb.appendChild(li); */
				}				
			}	
			else
			{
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
function LoadAttachmentsCombo(row)
{
	var selectedRow = null;
	var data = null;
	data=row;

	if (data != undefined)
	{
		var ID = data["HDT_DKEY"];
		var TableName = data["HDT_OBJ_TABLENAME"];
//		$("#previewedSubject").text(data["DCS_DOCNAME"]);
		var data = { s_cmd: "GetDocumentAttachements",
				"ID": ID,
				"TableName": TableName
		};
		CallWebMethod("DMSC", data, function (result) {
			var data = result;
			if (data.length > 0)
			{
				var html = "";
				data.forEach(function (entry)
				{
					html += "<option value='" + entry.fileURI +"'>" + entry.fileName + "</option>";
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

/* mab */
function closeParentOpenedMenus()
{
	if(parent.CloseFavoritesList)
		parent.CloseFavoritesList();
	if(parent.$.vakata.context.hide)
		parent.$.vakata.context.hide();
	if(parent.CloseUserMenu)
		parent.CloseUserMenu();
}
$(document).ready(function() {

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
			$.when($.getScript('ShowPage?Template=apps/dms/scripts/js/Common/GenericGrid.js&UseFM=yes')).done(function ()
			{
				tableName = "${TableName}";
				buildCrumbs();
				$(document).mousedown(function()
						{
							closeParentOpenedMenus();
							//document.getElementById("DataTableDiv").contentWindow.$.vakata.context.hide();
							$("#DataTable_wrapper").fadeOut("medium");
						/*	$('#DataTableDiv').contextmenu(function() {
							    return true;
							});
				*/
						});		
				if ("${se.language1}" == "AR")
				{
					$("head").append('<link href="apps/dms/scripts/css/jquery.dataTables.ar-SA.css" rel="stylesheet" />');
				}
				else
				{
					$("head").append('<link href="apps/dms/scripts/css/jquery.dataTables.min.css" rel="stylesheet" />');
				}			
				toolbarControls = retVal.GRID;
				menuItems = retVal.GRID;
				pasteItemDisabled = retVal.PASTEITEMDISABLED;
				pasteFolderId = (retVal.NODEDEST005 == $.getUrlVars('folderId').folderId);
				contextMenuItems =retVal.CONTEXT;
				
				//ResizeDataTableDiv();
				//BuildToolbarButtons();
				$('#DataTableDiv').show();				
				//$("#views").html(LoadViews());
				BuildToolbarButtons();
				
				// "&l_command="+getQuerystring("l_command")+
				 
				if(getQuerystring("folderType") == "1")
				{
					$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&uniqueKeyFieldName=HDT_DKEY&showLinks="+$('#ShowOnlyLinks').is(":checked")+"&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes");
				}
				else
				{
					$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
				}
				
				buildDynamicGrid("${TableName}", $.getUrlVars('folderId').folderId);
				RefreshToolbar();
				window.parent.hideLoading();
			}); /*Will soon never use the generic Grid AJD Modification*/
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
	/* $("#DataTableDiv").hide();
	if ($('#DataTable tbody tr').length > 0)
	{
		var table = $('#DataTable').DataTable();
		table.destroy();
		$('#DataTable').empty();
	}
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"s_cmd": "gettablenamefornode",
			"folderId": $.getUrlVars('folderId').folderId
		},
		dataType: "json",
		success: function (retVal)
		{
			var tableName = retVal.d;
			buildDynamicGrid(tableName, $.getUrlVars('folderId').folderId);
			RefreshToolbar();
			// 									
		}
	});
	//var table = $('#DataTable').DataTable();
	$("#DataTableDiv").show();
	//table.columns.adjust().draw(); */
	//ResizeDataTableDiv();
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
	var ifrm = document.getElementById('DataTableDiv');	
	var tableSelected=ifrm.contentWindow.table;
	//var rowItem = tableSelected.rows('.selected').data();
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', tableSelected.table().node());
	if (checkedItemsNumber.length != 1)
	{
		window.parent.alertMessage(resources_Warning, "${tr.SelectAtLeastOneRow}", resources_Ok);
	}
	else
	{
		var rowItem = tableSelected.rows('.selected').data()[0];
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
		var url ="";
		var data = {
				"itemId":rowItem["HDT_DKEY"],
				"s_cmd": "geturlrecord"
			};

			CallWebMethod(j2eServerConnector, data, function (retVal)
			{
				if (retVal.URIGETDOCS != undefined)
				{
					url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + retVal.URIGETDOCS +"&ItemGuidHiddenField="+rowItem["HDT_DKEY"]+"&fromDMS=true"+"&DmsHdsDkey="+rowItem["HDT_DKEY"];
					
					if (rowItem.ListId != undefined)
					{
						window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + rowItem.ListId, width, height, resources_DocumentView + " - " + rowItem.FileLeafRef, false, function ()
						{
							window.parent.maximize = false;
						});
					}
					else
					{
						window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + folderId, width, height, resources_DocumentView + " - " + rowItem["HDT_NAME"], false, function ()
						{
							window.parent.maximize = false;
						});
					}
				}
				else
				{
					alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
				}
			}, function (retVal)
			{
				alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
			});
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
	
	var ifrm = document.getElementById('DataTableDiv');	
	var tableSelected=ifrm.contentWindow.table;
	var rowItem = tableSelected.rows('.selected').data();
	debugger;
	var itemIds = [];
	var fileRefs = [];
	var recordType = rowItem[0].TYPE;
	var name = rowItem[0]['DCS_DOCNAME'];
	if(recordType.toLowerCase() == 'record')
	{
		//name = rowItem[0]['HDT_NAME'];
		//name = rowItem[0]['DOCUMENT_NUMBER'];
		name = rowItem[0]['DOCUMENT_SUBJECT'];
	}	
	if (rowItem.length == 1) {
	var url = "Favorites/AddFavorites.html?NewFolder=0&UseFM=yes&nodeId=" + folderId + "&recordId=" + rowItem[0]['HDT_DKEY'] + "&recordName=" + name+"&URIDocu"+rowItem[0].FileRef+"&TYPE="+rowItem[0].TYPE;

	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '600', resources_AddToFavorite, false);
	//}
}
	else{
        window.parent.alertMessage("{tr.warning}","{tr.SelectAtLeastOneRow}", "{tr.OK}");
    }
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
		error: function (response)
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
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&CSRFId=${CSRFId}&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + guid()
	+ "&showtype=false";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', "${tr.ScanFiles}", false, function ()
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
						url = j2eServerIframe + "Upload/UploadMultiple.html&UseFM=yes&CSRFId=${CSRFId}&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromMultiple=1&ContentTypeId=" + defaultContentTypeId;
					}
				}
				if (url == "")
				{
					url = j2eServerIframe + "Upload/UploadMultiple.html&CSRFId=${CSRFId}&UseFM=yes&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromMultiple=1";
				}
			}
			else
			{
				url = j2eServerIframe + "Upload/UploadMultiple.html&UseFM=yes&source=batch&CSRFId=${CSRFId}&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromMultiple=1";
			}
			url = url + "&showtype=false";
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600',  "${tr.UploadMultipleFilesBatch}", false, function ()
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
	cacheGuid = guid();
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&CSRFId=${CSRFId}&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + cacheGuid + "&fromScanSeperator=1"
	 + "&showtype=false";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', "${tr.ScanFilesWithSeperator}", false, function ()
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

function changeLink()
{
	if($('#ShowOnlyLinks').is(":checked"))
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks="+$('#ShowOnlyLinks').is(":checked")+"&viewId="+15+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
	else
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks="+$('#ShowOnlyLinks').is(":checked")+"&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
}

function reloadAndChangeView(view)
{
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks="+$('#ShowOnlyLinks').is(":checked")+"&viewId="+view+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
}

function ViewChange(obj)
{
	if (obj.value == "addview") {
		var url = "apps/dms/templates/Views/ViewManage.html&UseFM=yes&mode=add&viewId="
				+ defaultViewId
				+ "&viewName="
				+  escape(defaultViewName)
				+ "&folderId="
				+ getQuerystring("folderId", "");

		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500',
				'600', "${tr.ManageViews}", false, function() {
				}, true);
		$("#ViewsSelect").val(oldSelect);
	} else {
		if (obj.value == "modifyview") {
//			isDefault = ($(obj).find(":selected").attr("default") == 'default')?'true':'false';
			 var url = "apps/dms/templates/Views/ViewManage.html&UseFM=yes&mode=modify&viewId="
					+ defaultViewId
					+ "&viewName="
					+ escape(defaultViewName)
					+ "&folderId=" + getQuerystring("folderId", "")
					+ "&isSelected=" + isDefault;
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500',
					'600', "${tr.ManageViews}", false, function() {
					}, true);
			$("#ViewsSelect").val(oldSelect);

		} else {

			oldSelect = $(obj).val();
			defaultViewName = $(obj).find(":selected").text();
			defaultViewId = $(obj).find(":selected").val();
			
			isDefault = ($(obj).find(":selected").attr("default")== 'default')?'true':'false';
			if(getQuerystring("folderType") == "1")
			{
				$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks="+$('#ShowOnlyLinks').is(":checked")+"&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
			}
			else
			{
				$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
			}
		}
	}
}

function SaveSelected(obj)
{
	oldSelect = $(obj).val();
	defaultViewName = $(obj).find(":selected").text();
	defaultViewId = $(obj).find(":selected").val();
	isDefault = ($(obj).find(":selected").attr("default")== 'default')?'true':'false';
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}

function NextRowClick()
{
	var actualTable;
	if(table == undefined)
	{
		actualTable = frames["DataTableDiv"].contentWindow.table;
	}
	else
	{
		actualTable = table;
	}
	
	if(CounterOfNextRow == 0) {
		CounterOfNextRow = actualTable.rows({
			order: 'applied',
			search: 'applied'
		}).nodes().indexOf(actualTable.row('.selected').node());
	}
//	if (!isFinite(CounterOfNextRow) || CounterOfNextRow < 0)
//	{
//		CounterOfNextRow = 0;
//	}
	var maxNumberOfRows = actualTable.page.info().recordsTotal;
	var rowsDisplayed = actualTable.page.info().recordsDisplay;
	if (rowsDisplayed < 20)
	{
		maxNumberOfRows = rowsDisplayed;
	}
	if (CounterOfNextRow != maxNumberOfRows - 1)
	{
		CounterOfNextRow = CounterOfNextRow + 1;
	}
    var row = $(actualTable.rows({ order: 'applied', search: 'applied' }).nodes()[CounterOfNextRow]);
    var data = actualTable.row(row).data();
    
    if (typeof (data) != "undefined" && data.NumberOfAttachments > 0) {
    	test(data.HDT_DKEY,data);
	}

}

function PreviousRowClick()
{
	var actualTable;
	if(table == undefined)
	{
		actualTable = frames["DataTableDiv"].contentWindow.table;
	}
	else
	{
		actualTable = table;
	}
	
	if(CounterOfNextRow == 0) {
		CounterOfNextRow = actualTable.rows(
		{
			order: 'applied',
			search: 'applied'
		}).nodes().indexOf(actualTable.row('.selected').node());
	}

	if (!isFinite(CounterOfNextRow) || CounterOfNextRow < 0)
	{
		CounterOfNextRow = 0;
	}
	if (CounterOfNextRow != 0)
	{
		CounterOfNextRow = CounterOfNextRow - 1;
	}
    var row = $(actualTable.rows({ order: 'applied', search: 'applied' }).nodes()[CounterOfNextRow]);
    var data = actualTable.row(row).data();
    if (typeof (data) != "undefined" && data.NumberOfAttachments > 0) {
    	test(data.HDT_DKEY,data);
	}

}

function test(objectToOpen,data){
	parent.parent.closePreviewTab();
//	var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();
	LoadAttachmentsCombo(data);
	
	// window.parent.showLoading();
	$("#PreviewDiv").show();
	if ((isFirefox || isChrome) && ("${se.language1}"=="AR"))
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
	$("#GridControlDiv").css("width", "calc(50% - 3px)");
	ResizeDataTableContainer(50);
	//$("#topBar").hide();
	RefreshToolbar();
	ResizeDataTableDiv();
	
	var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
	if ("${se.language1}"=="AR")
	{
		ResizeDataTableDiv();
		$(".buttonDiv").css("margin-right", parentWidth / 8 + "px");
	}
	else
	{
		$(".buttonDiv").css("margin-left", parentWidth / 8 + "px");
	}
	if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
	{
		LoadProperties();
		viewerLoaded = false;
		var tableName = 'HDSDATALST';
		var DBName = data['HDT_OBJ_DBNAME'];
		var code = data['HDT_DKEY'];
		LoadViewer(tableName, DBName, code);
		viewerLoaded = true;
		firstClick = false;
	}
	var tableName = 'HDSDATALST';
	var DBName = data['HDT_OBJ_DBNAME'];
	var code = data['HDT_DKEY'];
	LoadViewer(tableName, DBName, code,data);
	// $("#tabs").tabs("option", "active", 2); 
	togglePreview = false;
	$("#views").hide();
}