var fileId;
var nodeId;
$(document).ready(function ()
{
	$("#folders").hide();
	$("#files").hide();
	if (getQuerystring("NewFolder", "") == "1")
	{
		$("#folders").show();
	}
	else
	{
		fileId = getQuerystring("recordId", "");
		nodeId = getQuerystring("nodeId", "");
		
		var fileName = decodeURIComponent(getQuerystring("recordName", "")); //"TAW";
		
		if (fileName.indexOf(".") > -1)
		{
			//fileName = fileName.substring(0, fileName.lastIndexOf("."));
		}
		$("#txtFileName").val(fileName);
		
		$("ul.dropdown li").hover(function ()
		{
			$('ul:first', this).slideDown("medium");
		}, function ()
		{
			$('ul:first', this).slideUp("medium");
		});
		$("ul.dropdown li ul li:has(ul)").find("a:first").append("<img class='dropImage' src='apps/dms/scripts/css/images/DropArrow.png' />");
		$.jstree.defaults.core.themes.responsive = true;
		$('#a_cabinets').css("background", "#eaeaea url('apps/dms/scripts/css/images/Minimize.png') 95% no-repeat");
		$("#cabinets").slideDown();
		$(".accordions .ul_accordion .li_accordion .a_accordion").click(function ()
		{
			$(".accordions .ul_accordion .li_accordion").css("height", "2.3em");
			$(this).parent().css("height", "calc(100% - (4.9em))");
			$("." + $(this).next().attr("class")).slideUp();
			$($(this).attr("href")).slideDown();
			$(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "#eaeaea url('apps/dms/scripts/css/images/Maximize.png') 95% no-repeat")
			$(this).css("background", "#eaeaea url('apps/dms/scripts/css/images/Minimize.png') 95% no-repeat");
		});
		LoadFavoritesTree();
		$("#files").show();
	}
	$("#txtFileName").focus();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function LoadFavoritesTree()
{
	$('#FavoritesTree').jstree(
		{
			plugins: ["contextmenu", "wholerow"], 
			"contextmenu":
			{
				"items": GetFavoriteTreeContextMenu,
				"select_node": false
			},
			'core':
			{
				'data':
				{
					'type': 'POST',					
					'url': j2eServerConnector,
					"data": function (node)
					{
						return node.id === '#' ?
						{
							"nodeId": "",
							"s_cmd": "getFavoritesTree"
						} :
						{
							"nodeId": node.id,
							"s_cmd": "getFavoritesTree"
						};
											},
					"success": function (new_data)
					{
						return new_data.d;
					}
				}
			}
		}).on('select_node.jstree', function (e, data)
		{
			if (data.node.parent != "#")
			{
				//CreateTab("<span style='font-weight: bolder;'> " + data.node.text + "</span>", data.node.id, 'DisplayItems.aspx?folderId=' + data.node.id);
			}
		})
		// window.parent.hideLoading();
}

function GetFavoriteTreeContextMenu(node)
{
	if (node.parent != '#')
	{
		var rootMenusItem = {};
		if (node.text.indexOf("</a>") < 0)
		{
			rootMenusItem["NewFolder"] = {
				"label": resources_AddFolder,
				"icon": "add-folder",
				"functionName": "AddNewFolder",
				"action": function (menu)
				{
					window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
				}
			};
			rootMenusItem["DeleteFolder"] = {
				"label": resources_Delete,
				"icon": "TreeContextMenu-Delete-Folder",
				"functionName": "DeleteFolder",
				"action": function (menu)
				{
					window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
				}
			};
		}
		else
		{
			rootMenusItem["DeleteFolder"] = {
				"label": resources_Delete,
				"icon": "TreeContextMenu-Delete-Item",
				"functionName": "DeleteFolder",
				"action": function (menu)
				{
					window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
				}
			};
		}
		return rootMenusItem;
	}
	else
	{
		var rootMenusItem = {};
		rootMenusItem["NewFolder"] = {
			"label": resources_AddFolder,
			"icon": "add-folder",
			"functionName": "AddNewFolder",
			"action": function (menu)
			{
				window[menu.item.functionName]($.jstree.reference(menu.reference).get_node(menu.reference));
			}
		};
		return rootMenusItem;
	}
}

function DeleteFolder(node)
{
	window.parent.parent.confirmMessage(resources_Confirm, resources_DeleteFavQuestion, resources_Yes, false, function ()
	{
		var url = j2eServerConnector;
		var data = {
			folderId: node.id,
			"s_cmd": "deletefavfolder"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d != "1")
			{
				window.parent.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
			}
			else
			{
				window.parent.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
				var node1 = window.parent.$('#jstreeFavorites').jstree(true).get_node(node.parent);
				if (node1.parent == "#")
				{
					$("#FavoritesTree").jstree("refresh");
					window.parent.$("#jstreeFavorites").jstree("refresh");
				}
				else
				{
					$("#FavoritesTree").jstree(true).refresh_node(node1.parent);
					window.parent.$("#jstreeFavorites").jstree(true).refresh_node(node1.parent);
				}
			}
		}, function (fail) {});
	});
}
var favoriteListId = "",
	currentLanguage = "${se.lanuguage1}".toUpperCase();

function SaveFolder()
{
	var folderName = $("#txtFolderName").val();
	$("#txtFolderName").css("border-color", "");
	if (folderName.trim() == "")
	{
		$("#txtFolderName").css("border-color", "red");
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		return false;
	}
	var url = j2eServerConnector;
	var data = {
		listId: favoriteListId,
		folderId: getQuerystring("parenFolderId", ""),
		name: folderName,
		lang: currentLanguage,
		"s_cmd": "newFavFolder"
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d != "1")
		{
			GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.replace("</invalid>", resources_TheFileOrFolderName + resources_InvalidCharacters).replace("</exists>", resources_TheFileOrFolderName + resources_AlreadyExist), resources_Ok);
		}
		else
		{
			if (getQuerystring("fromMain", "") == "0")
			{
				window.parent.parent.$("#jstreeFavorites").jstree(true).refresh_node(getQuerystring("parenFolderId", ""));
				$("#FavoritesTree").jstree(true).refresh_node(getQuerystring("parenFolderId", ""));
				window.parent.$("#FavoritesTree").jstree(true).refresh_node(getQuerystring("parenFolderId", ""));
			}
			else
			{
				window.parent.$("#jstreeFavorites").jstree(true).refresh_node(getQuerystring("parenFolderId", ""));
				$("#FavoritesTree").jstree(true).refresh_node(getQuerystring("parenFolderId", ""));
			}
			window.parent.CloseDialog(0);
		}
	}, function (fail) {});
}
var addingFromEnter = false;

function AddNewFolder(node)
{
	
	$("#" + node.id).append("<ul ><li class=\"jstree-node\"><input type=\"text\" id='txtNewFavFolder' onkeypress=\"SaveFavFolderKeyPress(this,event,'" + node.id + "');\" onblur=\"NewFavFolderFocusOut(this,'" + node.id + "');\"  autofocus></li></ul>");
	var strLength = $("#txtNewFavFolder").val().length * 2;
	$("#txtNewFavFolder")[0].setSelectionRange(strLength, strLength);
	$("#txtNewFavFolder").focus();
}

function SaveFavFolderKeyPress(obj, event, id)
{
	event.stopImmediatePropagation();
	if (event.keyCode == 13)
	{
		
		if ($(obj).val().trim() == "")
		{
			$(obj).css("border-color", "red");
			event.preventDefault();
			return false;
		}
		
		addingFromEnter = true;
		NewFavFolderKeyPressing(obj, id);
	}
}

function NewFavFolderFocusOut(obj, id)
{
	if (addingFromEnter)
	{
		addingFromEnter = false;
		event.preventDefault();
		return false;
	}
	if ($(obj).val().trim() != "")
	{
		var url = j2eServerConnector;
		var data = {
			listId: favoriteListId,
			folderId: id,
			name: $(obj).val().trim(),
			lang: currentLanguage,
			"s_cmd": "newFavFolder"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d != "1")
			{
				GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.replace("</invalid>", resources_TheFileOrFolderName + resources_InvalidCharacters).replace("</exists>", resources_TheFileOrFolderName + resources_AlreadyExist), resources_Ok);
			}
			else
			{
				$("#FavoritesTree").jstree(true).refresh_node(id);
				window.parent.$("#jstreeFavorites").jstree("refresh");
			}
		}, function (fail) {
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);

		});
	}
}

function NewFavFolderKeyPressing(obj, id)
{
	if ($(obj).val().trim() != "")
	{
		var url = j2eServerConnector;
		var data = {
			listId: favoriteListId,
			folderId: id,
			name: $(obj).val().trim(),
			lang: currentLanguage,
			"s_cmd": "newFavFolder"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d != "1")
			{
				GetMainParentWindow(window).alertMessage(resources_Warning, retVal.d.replace("</invalid>", resources_TheFileOrFolderName + resources_InvalidCharacters).replace("</exists>", resources_TheFileOrFolderName + resources_AlreadyExist), resources_Ok);
			}
			else
			{
				$("#FavoritesTree").jstree(true).refresh_node(id);
				window.parent.$("#jstreeFavorites").jstree("refresh");
			}
		}, function (fail) {});
	}
}

function SaveFavorite()
{
	window.parent.showLoading();
	var fileName = $("#txtFileName").val();
	var flag = false;
	var id;
	var favoriteListId = "";
	$(".jstree-anchor.jstree-clicked").each(function ()
	{
		flag = true;
		id = this.id.split('_')[0].toString();
	});
	if (!flag)
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_ChooseAFolder, resources_Ok);
		return false;
	}
	if (!fileName)
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_PleaseFillRequired , resources_Ok);
		return false;
	}
	var url = j2eServerConnector;
	var data = {
		"fileId": getQuerystring("recordId", ""),
		"listId": favoriteListId,
		"folderId": id,
		"name": fileName,
		"nodeId": nodeId,
		"TYPE":  getQuerystring("TYPE", ""),
		"s_cmd": "savefavorites"
	};
	CallWebMethod(url, data, function (retVal)
	{
		window.parent.hideLoading();
		if (retVal.d == "2")
		{
			window.parent.alertMessage(resources_Warning, resources_NameAlreadyExists, resources_Ok);
		}
		else if (retVal.d == "1")
		{
			var node1 = window.parent.$('#jstreeFavorites').jstree(true).get_node(id);
			if (node1.parent != "#")
			{
				window.parent.$("#jstreeFavorites").jstree(true).refresh_node(node1.parent);
				$("#FavoritesTree").jstree(true).refresh_node(node1.parent);
			}
			else
			{
				window.parent.$("#jstreeFavorites").jstree("refresh");
				$("#FavoritesTree").jstree("refresh");
			}
			window.parent.CloseDialog(0);
		}
		else
		{
			window.parent.alertMessage(resources_Warning, "${tr.ThisFileHasBeenAlreadeyAddedToMyFavoriteslist}" , resources_Ok);
		}
	}, function (fail)
	{
		alertMessage(resources_Warning, fail.responseText, resources_Ok);
		window.parent.hideLoading();
	});
}

function CancelDialog()
{
	window.parent.CloseDialog(0);
}

function OpenFavoriteFile(obj, event, id)
{
	var data = {
		fileId: id,
		"s_cmd": "openfavoritefile"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		if (retVal.d == "1")
		{
			window.open("AisManager?Action=ViewDoc&Location=" + id, 'Download', '_BLANK');
		}
		else
		{
			alertMessage(resources_Warning, resources_FileDoesntExist, resources_Ok);
		}
	}, function (fail)
	{
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);
			
	});
}
/* function OpenFileInWindow(fileUrl, id) {
     var url = "AddFavorites.aspx/IsFileExist";
     var data = JSON.stringify({ fileId: id });
     CallWebMethod(url, data, function (retVal) {
         if (retVal.d == "1") {
             window.open(fileUrl);
         } else {
             window.parent.alertMessage(resources_Warning, resources_FileDoesntExist, resources_Ok);
         }
     }, function (fail) {
         alertMessage(resources_Warning, fail.Message, resources_Ok);
     });
 }*/
