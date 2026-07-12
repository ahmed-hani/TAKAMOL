$(document).ready(function ()
{/*
	$("#patternsTree").resizable(
	{
		handles: 'e',
		start: function (e, ui)
		{
			$("#InvisibleBlock").show();
		},
		stop: function (e, ui)
		{
			$("#InvisibleBlock").hide();
		}
	});*/ //{alsoResize: "#bodyContent"}
	$("#PatternTabs").tabs();
	$("ul.dropdown li").hover(function ()
	{
		$('ul:first', this).slideDown("medium");
	}, function ()
	{
		$('ul:first', this).slideUp("medium");
	});
	$("ul.dropdown li ul li:has(ul)").find("a:first").append("<img class='dropImage' src='apps/dms/scripts/css/images/DropArrow.png' />");
	$.jstree.defaults.core.themes.responsive = true;
	$('#a_cabinets').css("background", "#eaeaea url('apps/dms/scripts/css/images/Minimize.svg') 90% no-repeat");
	$("#cabinets").slideDown();
	$(".accordions .ul_accordion .li_accordion .a_accordion").click(function ()
	{
		$(".accordions .ul_accordion .li_accordion").css("height", "2.3em");
		$(this).parent().css("height", "calc(100% - (4.9em))");
		$("." + $(this).next().attr("class")).slideUp();
		$($(this).attr("href")).slideDown();
		$(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "#eaeaea url('apps/dms/scripts/css/images/Maximize.svg') 90% no-repeat");
		$(this).css("background", "#eaeaea url('apps/dms/scripts/css/images/Minimize.svg')  90% no-repeat");
	});
	$("#ManagementTabs").tabs();
	LoadTree();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
	//  window.parent.hideLoading();
});
$("#patternsTree").bind("resize", function ()
{
	//Change the width of the div
	var leftPanelwidth = document.getElementById('patternsTree').clientWidth;
	$('#bodyContent').css('width', 'calc(100% - ' + leftPanelwidth + 'px)');
	//$("#bodyContent").css("width", "calc(100% - " + $("#patternsTree").width() + "px)");
});
var items;

function LoadTree()
{
	$('#jstree').jstree(
	{
		draggable: false,
		plugins: ["contextmenu", "types", "wholerow"],
		"contextmenu":
		{
			"items": GetTreeContextMenu,
			"select_node": false
		},
		'core':
		{
			'data':
			{
				'type': 'POST',
				//'contentType': 'application/json; charset=utf-8',
				'url': j2eServerConnector
					/*  function (node) {
					                                return node.id === '#' ?
					                                   'ManagePatternsPage.html/GetPatterns' :
					                                  'ManagePatternsPage.html/GetPatternFolders'; }*/
					,
				"data":
		function (node)
				{
					
					return node.id == '#' ?
					{
						"nodeId": "#",
						"nodeType": "2",
						"s_cmd": "GetPatternFolders"
									
							
					} :
					{
						"nodeId": node.id,
						"nodeType": "2",
						"s_cmd": "GetPatternFolders"
					};
					
				},
				"success": function (new_data)
				{
					
					return new_data;
				},
				"error":function(response){
					
					 alertMessage(resources_Warning, response.responseText, resources_Ok);
				}
			}
		},
		"types":
		{
			"OpenedSubFolder":
			{
				"icon":
				{
					"image": "OpenedSubFolder"
				}
			},
			"ClosedSubFolder":
			{
				"icon":
				{
					"image": "OpenedSubFolder"
				}
			}
		}
	}).on('select_node.jstree', function (e, data)
	{   
		if (data.node.parent != "#")
		{
			permissionLoaded = false;
			isLoaded = false;
			ManageContentType(data.node.id);
		//	EditAddType(data.node.id);
		
			var ifr_EditForm = document.getElementById("ifr_EditForm");
			
			var contentTypeId=	data.node.original.contentTypeFolder;
			var recordKey=	data.node.original.recordKey;
			//ifr_EditForm.src = siteUrl + "../Patterns/AddEditPattern.html?patternId=" + data.node.id + "&isEditMode=1";
			ifr_EditForm.src = "GetDMSRecords?Template=apps/dms/templates/Properties/FolderProperties.html&isPattern=1&DBName=DMS&TableName=DMSNODE_CTTYPE2&Code="+recordKey+"&CSRFId=${CSRFId}&UseFM=yes&isEditMode=1&NODEID=" + data.node.id+"&CONTENTTYPE="+contentTypeId ;
			
			
			$("#bodyContent").show();
			$("ManagementTabs").removeAttr("disabled");
			$("#ManagementTabs").tabs("option", "active", 0);
			if (typeof (window.screen.width) == 'number')
			{
				if ((window.screen.width) < 767)
				{
					TogglePatternTreePanel();
				}
			}
		}
	})
}


function Old_LoadTree()
{
	$('#jstree').jstree(
	{
		draggable: false,
		plugins: ["contextmenu", "types", "wholerow"],
		"contextmenu":
		{
			"items": GetTreeContextMenu,
			"select_node": false
		},
		'core':
		{
			'data':
			{
				'type': 'POST',
				//'contentType': 'application/json; charset=utf-8',
				'url': j2eServerConnector
					/*  function (node) {
					                                return node.id === '#' ?
					                                   'ManagePatternsPage.html/GetPatterns' :
					                                  'ManagePatternsPage.html/GetPatternFolders'; }*/
					,
				"data": function (node)
				{
					
					return node.id == '#' ?
					{
						"nodeId": "#",
						"nodeType": "2",
						"s_cmd": "GetPatternFolders"
					} :
					{
						"nodeId": node.id,
						"nodeType": "2",
						"s_cmd": "GetPatternFolders"
					};
				},
				"success": function (new_data)
				{
					
					return new_data;
				},
				"error":function(response){
					
					 alertMessage(resources_Warning, response.responseText, resources_Ok);
				}
			}
		},
		"types":
		{
			"OpenedSubFolder":
			{
				"icon":
				{
					"image": "OpenedSubFolder"
				}
			},
			"ClosedSubFolder":
			{
				"icon":
				{
					"image": "OpenedSubFolder"
				}
			}
		}
	}).on('select_node.jstree', function (e, data)
	{
		if (data.node.parent != "#")
		{
			permissionLoaded = false;
			isLoaded = false;
			//EditAddType(data.node.id);
			
			ManageContentType(data.node.id);
		
			var ifr_EditForm = document.getElementById("ifr_EditForm");
			
			var contentTypeId=	data.node.original.contentTypeFolder;
			var recordKey=	data.node.original.recordKey;
			//ifr_EditForm.src = siteUrl + "../Patterns/AddEditPattern.html?patternId=" + data.node.id + "&isEditMode=1";
			ifr_EditForm.src = "GetDMSRecords?Template=apps/dms/templates/Properties/FolderProperties.html&isPattern=1&DBName=DMS&TableName=DMSNODE_CTTYPE2&Code="+recordKey+"&CSRFId=${CSRFId}&UseFM=yes&isEditMode=1&NODEID=" + data.node.id+"&CONTENTTYPE="+contentTypeId ;
			
			$("#bodyContent").show();
			$("ManagementTabs").removeAttr("disabled");
			$("#ManagementTabs").tabs("option", "active", 0);
			if (typeof (window.screen.width) == 'number')
			{
				if ((window.screen.width) < 767)
				{
					TogglePatternTreePanel();
				}
			}
		}
	})
}

function CreatePattern(node)
{
	////var patternListId = "4f76400e-d33c-49a1-9a70-c8b66038e602";
	//var url = "../Patterns/AddEditPattern.html?listId=" + patternListId;
	////OpenDialog('DialogIframe', 'DialogDiv', url, '400', '250', "New Pattern", false);
	//var ifr_EditForm = document.getElementById("ifr_EditForm");
	//ifr_EditForm.src = siteUrl + url;
	//$("#bodyContent").show();
	//$("ManagementTabs").attr("disabled", true);
	//$("#ManagementTabs").tabs("option", "active", 0);
	$("#" + node.id).append("<ul ><li class=\"jstree-node\"><input type=\"text\" id='txtNewFolder' onkeypress=\"SaveFolderKeyPress(this,event,'',1);\" onblur=\"NewFolderFocusOut(this,'',1);\"  autofocus></li></ul>");
	var strLength = $("#txtNewFolder").val().length * 2;
	$("#txtNewFolder")[0].setSelectionRange(strLength, strLength);
	$("#txtNewFolder").focus();
}



function CreateRecordPattern(node)
{
	
	$("#" + node.id).append("<ul ><li class=\"jstree-node\"><input type=\"text\" id='txtNewFolder' onkeypress=\"SaveFolderKeyPress(this,event,'',0);\" onblur=\"NewFolderFocusOut(this,'',0);\"  autofocus></li></ul>");
	var strLength = $("#txtNewFolder").val().length * 2;
	$("#txtNewFolder")[0].setSelectionRange(strLength, strLength);
	$("#txtNewFolder").focus();
}
var flag = false;

function SaveFolderKeyPress(obj, event, id,isRecord)
{
	event.stopImmediatePropagation();
	if (event.keyCode == 13)
	{
		event.preventDefault();
		//flag = true;
		if ($(obj).val().trim() == "")
		{
			$(obj).css("border-color", "red");
			event.preventDefault();
			//return false;
		}
		//NewFolderFocusOut(obj, id);
		$(obj).blur();
	}
}

function NewFolderFocusOut(obj, id,isRecord)
{
	debugger;
	if ($(obj).val().trim() == "")
	{
		if (id == "")
		{
			$("#jstree").jstree("refresh");
		}
		else
		{
			$("#jstree").jstree(true).refresh_node(id);
		}
		return false;
	}
	//var url = j2eServerHtml+"ManagePatternsPage.html";///SavePattern";
	var restrictedChars = getRestrictedChars();
	$("#nameNotif").html('');
	$("#txtName").css('border-color', '');
	if ($(obj).val().trim() == "")
	{
		$("#nameNotif").html(resources_YouCantLeaveThisBlank);
		$("#txtName").css('border-color', 'red');
		$("#txtName").focus();
		return false;
	}
	for (var i = 0; i < restrictedChars.length; i++)
	{
		if ($(obj).val().trim().indexOf(restrictedChars[i]) > -1)
		{
			window.parent.alertMessage(resources_Warning, resources_TheFileOrFolderName + $(obj).val().trim() + resources_InvalidCharacters, resources_Ok);
			var strLength = $("#txtName").val().length * 2;
			$("#txtName").focus();
			$("#txtName")[0].setSelectionRange(strLength, strLength);
			$("#txtName").css('border-color', 'red');
			//    window.parent.hideLoading();
			return false;
		}
	}
	var data = {
		name: $(obj).val().trim(),
		parentFolderId: id /* , listId: patternListId  */ ,
		isRecord:isRecord,
		"s_cmd": "AddPatternFolder"
	};
	CallWebMethodSync(j2eServerConnector, data, function (retVal)
	{
		if (retVal.d != "1")
		{
			window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
			$($(obj)[0].parentNode).remove();
		}
		else
		{
			if (id == "")
			{
				$("#jstree").jstree("refresh");
			}
			else
			{
				$("#jstree").jstree(true).refresh_node(id);
				//var node = $('#jstree').jstree(true).get_node(id);
				//$('#jstree').jstree("select_node", node);
			}
		}
	}, function (response) {
		
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}

function GetTreeContextMenu(node)
{
	if (node.parent === '#')
	{
		var rootMenusItem = {};
		rootMenusItem["NewPattern"] = {
				"label": resources_AddNewPattern,
				"functionName": "CreatePattern",
				"icon": "TreeContextMenu-New-Pattern",
				"action": function (menu)
				{
					window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
				}
			};
			
			rootMenusItem["NewRecordPattern"] = {
					"label":"${tr.AddNewRecordPattern}",
					"functionName": "CreateRecordPattern",
					"icon": "TreeContextMenu-New-Pattern",
					"action": function (menu)
					{
						window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
					}
				};
		return rootMenusItem;
	}
	else
	{
		var rootMenusItem = {};
		rootMenusItem["NewFolder"] = {
			"label": resources_Add + " " + resources_NewFolder,
			"functionName": "AddNewFolder",
			"icon": "TreeContextMenu-Add-Folder",
			"action": function (menu)
			{
				window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
			}
		};
		//rootMenusItem["EditNode"] = {
		//    "label": "Edit",
		//    "functionName": "EditNode",
		//    "action": function (menu) {
		//        window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
		//    }
		//};
		rootMenusItem["DeleteNode"] = {
			"label": resources_Delete,
			"functionName": "DeleteNode",
			"icon": "TreeContextMenu-Delete-Folder",
			"action": function (menu)
			{
				window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
			}
		};
		return rootMenusItem;
	}
}

function AddNewFolder(node)
{
	//var patternListId = "4f76400e-d33c-49a1-9a70-c8b66038e602";
	//var url = "../Patterns/AddEditPattern.html?listId=" + patternListId + "&parenFolderId=" + node.id;
	////OpenDialog('DialogIframe', 'DialogDiv', url, '400', '250', "New Folder", false);
	//var ifr_EditForm = document.getElementById("ifr_EditForm");
	//ifr_EditForm.src = siteUrl + url;
	//$("#bodyContent").show();
	//$("ManagementTabs").attr("disabled", true);
	//$("#ManagementTabs").tabs("option", "active", 0);
	$("#" + node.id).append("<ul ><li class=\"jstree-node\"><input type=\"text\" id='txtNewFolder' onkeypress=\"SaveFolderKeyPress(this,event,'" + node.id + "');\" onblur=\"NewFolderFocusOut(this,'" + node.id + "');\"  autofocus></li></ul>");
	var strLength = $("#txtNewFolder").val().length * 2;
	$("#txtNewFolder")[0].setSelectionRange(strLength, strLength);
	$("#txtNewFolder").focus();
}

function EditNode(node)
{
	

	
	EditAddType(node);
	//var patternListId = "4f76400e-d33c-49a1-9a70-c8b66038e602";
//	var url = j2eServerIframe + "GetDMSRecords?Template=apps/dms/templates/Properties/FolderProperties.html&UseFM=yes&patternId=" + node.id + "&isEditMode=1";
//	OpenDialog('DialogIframe', 'DialogDiv', url, '400', '250', resources_Edit, false);
}

function DeleteNode(node)
{
	window.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, false, function ()
	{
		var data = {
			folderId: node.id,
			"fatherId":node.original.fatherId,
			"s_cmd": "deleteFolder"
		};
		CallWebMethod(j2eServerConnector, data, function (retVal)
		{
			if (retVal.d == "success")
			{
				if (node.parents.length != 2)
				{
					$("#jstree").jstree(true).refresh_node(node.parent);
				}
				else
				{
					$("#jstree").jstree("refresh");
				}
				$("#bodyContent").hide();
				window.parent.alertMessage(resources_Finish, resources_DeleteSuccess, resources_Ok);
			}
			else
			{
				window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
			}
		}, function (fail) {});
	});
}

function EditPattern()
{
	var flag = false;
	$(".jstree-anchor.jstree-clicked").each(function ()
	{
		flag = true;
		if ($(this).html().split("</i>")[1] == "Patterns")
		{
			flag = false;
		}
		else
		{
			var id = this.id.split('_')[0].toString();
			var node = new Object();
			node.id = id;
			EditNode(node);
			EditAddType(node);
		}
	});
	if (!flag)
	{
		window.parent.alertMessage(resources_Warning, resources_ChoosePatternBeforeClickingEdit, resources_Ok);
	}
}
var isLoaded = false;

function EditAddType(nodeId)
{
	var flag = false;
	if (!isLoaded)
	{
		isLoaded = true;
		$(".jstree-anchor.jstree-clicked").each(function ()
		{
			flag = true;
			if ($(this).html().split("</i>")[1] == resources_Patterns)
			{
				flag = false;
			}
			else
			{
				
				//var id = this.id.split('_')[0].toString();
				var id=nodeId;
				//var url = siteUrl + "../Patterns/ManageContentTypes.html?patternId=" + id;
				var url = j2eServerIframe + "Properties/FolderProperties.html&&DBName=DMS&TableName=DMSNODE_CTTYPE2&CSRFId=${CSRFId}&UseFM=yes&NODIEID=" + id;
				var ifr = document.getElementById("ifr_EditForm");
				ifr.src = url;
			}
		});
		if (!flag)
		{
			window.parent.alertMessage(resources_Warning, resources_ChoosePatternBeforeManagingContentTypes, resources_Ok);
		}
	}
}

function ManageContentType(nodeId)
{
	var flag = false;
	if (!isLoaded)
	{
		isLoaded = true;
		$(".jstree-anchor.jstree-clicked").each(function ()
		{
			flag = true;
			if ($(this).html().split("</i>")[1] == resources_Patterns)
			{
				flag = false;
			}
			else
			{
				
				//var id = this.id.split('_')[0].toString();
				var id=nodeId;
				//var url = siteUrl + "../Patterns/ManageContentTypes.html?patternId=" + id;
				var url = j2eServerIframe + "Patterns/ManageContentTypes.html&CSRFId=${CSRFId}&UseFM=yes&patternId=" + id;
				var ifr = document.getElementById("ifr_ManageContentTypes");
				ifr.src = url;
			}
		});
		if (!flag)
		{
			window.parent.alertMessage(resources_Warning, resources_ChoosePatternBeforeManagingContentTypes, resources_Ok);
		}
	}
}
var permissionLoaded = false;

function Permissions()
{
	var flag = false;
	$(".jstree-anchor.jstree-clicked").each(function ()
	{
		flag = true;
		if ($(this).html().split("</i>")[1] == resources_Patterns)
		{
			flag = false;
		}
		else
		{
			if (!permissionLoaded)
			{
				var id = this.id.split('_')[0].toString();
				var url = "GetDMSRecords?Template=apps/dms/templates/Permissions/PermissionsList.html&UseFm=yes&CSRFId=${CSRFId}&folderId=" + id + "&fromPatterns=0";
				var ifr = document.getElementById("ifr_Permissions");
				ifr.src = url;
				permissionLoaded = true;
			}
		}
	});
	if (!flag)
	{
		window.parent.alertMessage(resources_Warning, resources_ChoosePatternBeforeManagingContentTypes, resources_Ok);
	}
}


function SaveContentTypes()
{
	var child = document.getElementById("ifr_ManageContentTypes");
	if (child.contentWindow)
	{
		child = child.contentWindow;
	}
	child.Save();
}

function SaveEditForm()
{
	var child = document.getElementById("ifr_EditForm");
	if (child.contentWindow)
	{
		child = child.contentWindow;
	}
	child.Save();
}

function SaveAll()
{
	//window.parent.showLoading();
//	$.when(SaveContentTypes()).then(SaveEditForm());
	$.when(SaveContentTypes());
	//window.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}
var patternTeeOpen = true;

function TogglePatternTreePanel()
{
	if (patternTeeOpen)
	{
		$(".PatternTree").hide();
		$(".PatternPropertiesContainer").show();
		$(".PatternPropertiesContainer").css("width", "calc(100% - 12px)");
		if ("${se.language1}"=="EN")
		{
			$(".PatternPanelsToggle").css("float", "right");
			$(".PatternPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/Maximize.svg");
			$(".PatternPanelsToggle").find("img").css("left", "auto");
			$(".PatternPanelsCToggle").find("img").css("right", "8px");
		}
		else
		{
			$(".PatternPanelsToggle").css("float", "left");
			$(".PatternPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/MaximizeArabic.svg");
			$(".PatternPanelsToggle").find("img").css("right", "auto");
			$(".PatternPanelsToggle").find("img").css("left", "8px");
		}
		patternTeeOpen = false;
	}
	else
	{
		$(".PatternPropertiesContainer").hide();
		$(".PatternTree").show();
		$(".PatternTree").css("width", "calc(100% - 32px)");
		if ("${se.language1}"=="AR")
		{
			$(".PatternPanelsToggle").css("float", "left");
			$(".PatternPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/MaximizeArabic.svg");
			$(".PatternPanelsToggle").find("img").css("right", "auto");
			$(".PatternPanelsToggle").find("img").css("left", "8px !important");
		}
		else
		{
			$(".PatternPanelsToggle").css("float", "right");
			$(".PatternPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/Maximize.svg");
			$(".PatternPanelsToggle").find("img").css("left", "auto");
			$(".PatternPanelsToggle").find("img").css("right", "12px");
		}
		patternTeeOpen = true;
	}
}
var isOpened = true;

function ToggleDivisions()
{
	if (isOpened)
	{
		$(".EditPatternContainer").css("height", "calc(100% - 84px)");
		$(".EditPatternContainer").slideDown("medium");
		$("#ManagementTabs").css("height", "42px");
		$(".ManagementTabs > .PatternTabs li#ToggleDivisionsButton img").attr("src", "/_layouts/15/DMS2013/css/images/Up.svg");
		$(".ManagementTabs > .PatternTabs li:first-child, .ManagementTabs > .PatternTabs li:nth-child(2)").hide();
		isOpened = false;
	}
	else
	{
		$("#ManagementTabs").css("height", "calc(100% - 42px)");
		$(".EditPatternContainer").slideUp("medium");
		$(".EditPatternContainer").hide();
		$(".ManagementTabs > .PatternTabs li#ToggleDivisionsButton img").attr("src", "/_layouts/15/DMS2013/css/images/Minimize.svg");
		$(".ManagementTabs > .PatternTabs li:first-child, .ManagementTabs > .PatternTabs li:nth-child(2)").show();
		isOpened = true;
	}
}
