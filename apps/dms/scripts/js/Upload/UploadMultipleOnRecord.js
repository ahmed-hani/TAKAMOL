var resources_BlockedFilesAlert_FR = "Ces fichiers ont été supprimés en raison de Type ou Fichier restrictions de taille: ";
var resources_BlockedFilesAlert_AR = "الملفات التالية قد حذفت نتيجة القيود على نوع أو حجم الملف: ";
var resources_BlockedFilesAlert = "These file(s) were removed due to File Type or File Size restrictions: ";
var FilesBlockedAlert;
var uploader;
var url;
var filters = [];
var filelist;
var fileTable;
var newNamesIds = {};

$(document).ready(function ()
		{
	$("#DialogDiv", parent.document).parent().css("display", "block");
	if ("${se.language1}"=="AR")
	{
		$($("#BottomToolbar").children()[0]).append("<a type='button' id='BackButton'><i title='" + resources_Back + "' class='icon fa fa-lg NextIcon'></i>" + resources_Back + "</a>");
	}
	else
	{
		$($("#BottomToolbar").children()[0]).append("<a type='button' id='BackButton'><i title='" + resources_Back + "' class='icon fa fa-lg BackIcon'></i>" + resources_Back + "</a>");
	}
	$('.MultipleUploadBody').height($(document).height());
	if (getQuerystring("source", "") == "batch")
	{
		$("#uploadFilesButton").prop("value", resources_Next);
		$("#uploadFilesButton").css("padding", "5px 5px 0px 3px !important");
		$("#UploadIcon").removeClass("add-white-page");
		if ("${se.language1}"=="AR")
		{
			$("#UploadIcon").addClass('BackIcon');
		}
		else
		{
			$("#UploadIcon").addClass('NextIcon');
		}
		$(".UploadSeparator").hide();
		$("#uploadFilesButtonContainer").detach().appendTo('#BottomToolbar');
		if ("${se.language1}"=="AR")
		{
			$("#uploadFilesButtonContainer").css('float', 'left');
		}
		else
		{
			$("#uploadFilesButtonContainer").css('float', 'right');
		}
		$(".dialog-label").hide();
	}
	else
	{
		$("#BottomToolbar").hide();
		$("#filelist").css('height', 'calc(100% - (42px))');
	}
	var direction = "ltr";
	var lang;
	if (direction == "True") lang = "ar-SA";
	else lang = "en-US";
	if (lang == "ar-SA")
	{
		FilesBlockedAlert = resources_BlockedFilesAlert_AR;
	}
	else if (lang == "fr-FR")
	{
		FilesBlockedAlert = resources_BlockedFilesAlert_FR;
	}
	else
	{
		FilesBlockedAlert = resources_BlockedFilesAlert;
	}
	var node = getQuerystring("folderId", "");
	if (getQuerystring("source", "") == "")
	{
		//url = window.location.href.split("DMS2013")[0] + "DMS2013/Upload/UploadPageOld.html?folderId=" + getQuerystring("folderId", "") + "&Overwrite=" + $("#OverwriteCheckBox").is(":checked") + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked") + "&confidential=false";
		url = "DMSC?s_cmd=multipleuploadon&ContentTypeId=" + getQuerystring("ContentTypeId") + "&nodeId=" + node + "&UploadOnRecord=" + escape(getQuerystring("UploadOnRecord", "")) + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked"); //j2eServerIframe + "Upload/UploadPageOld.html?folderId=" + getQuerystring("folderId", "") + "&Overwrite=" + $("#OverwriteCheckBox").is(":checked") + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked") + "&confidential=false";
	}
	else
	{
		//url = window.location.href.split("DMS2013")[0] + "DMS2013/Upload/SaveScannedImages.html?folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
		//url = "DMSC?s_cmd=savescannedimages";//j2eServerIframe + "Upload/SaveScannedImages.html?folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
		url = "DMSC?s_cmd=uploadimageson&nodeId=" + node + "&UploadOnRecord=" + escape(getQuerystring("UploadOnRecord", "")) + "&cacheGuid=" + getQuerystring("cacheGuid", "");
		filters.push("image/jpeg");
		//filters.push("image/tiff");
		filters.push("image/bmp");
		filters.push("image/gif");
		filters.push("image/x-icon");
		filters.push("image/png");
		//filters.push("image/x-tiff");
	}
	//  window.parent.hideLoading();
	// });
	YUI(
	{
		filter: "raw"
	}).use("uploader", function (Y)
	{
		Y.one("#overallProgress");
		if (Y.Uploader.TYPE != "none" && !Y.UA.ios)
		{
			uploader = new Y.Uploader(
			{
				width: "auto",
				height: "auto",
				multipleFiles: true,
				swfURL: "flashuploader.swf?t=" + Math.random(),
				//j2eServerIframe + "Upload/flashuploader.swf?t=" + Math.random(),
				uploadURL: url,
				simLimit: 1,
				withCredentials: false,
				fileFilters: filters,
				fileFilterFunction: function (e)
				{
					var retVal = true;
					var maxFileSize = parseInt($("[id$=MaxFileSizeHidden]").val());
					if ((e._state.data.size.value / 1000000) < maxFileSize)
					{
						var ext = e._state.data.name.value.substring(e._state.data.name.value.lastIndexOf(".") + 1, e._state.data.name.value.length).toLowerCase();
						if (getQuerystring("source", "") == "batch")
						{
							var validFilesTypes = [];
							validFilesTypes.push("png");
							validFilesTypes.push("jpg");
							validFilesTypes.push("jpeg");
							validFilesTypes.push("bmp");
							validFilesTypes.push("gif");
							//validFilesTypes.push("tiff");
							//validFilesTypes.push("tif");
							if (validFilesTypes.indexOf(ext) == -1)
							{
								retVal = false;
							}
						}
						else
						{
							var blockedFileTypes = ['ade', 'adp', 'asa', 'ashx', 'asmx', 'asp', 'bas', 'bat', 'cdx', 'cer', 'chm', 'class', 'cmd', 'cnt', 'com', 'config', 'cpl', 'crt', 'csh', 'der', 'dll', 'exe', 'fxp', 'gadget', 'grp', 'hlp', 'hpj', 'hta', 'htr', 'htw', 'ida', 'idc', 'idq', 'ins', 'isp', 'its', 'jse', 'json', 'ksh', 'lnk', 'mad', 'maf', 'mag', 'mam', 'maq', 'mar', 'mas', 'mat', 'mau', 'mav', 'maw', 'mcf', 'mda', 'mdb', 'mde', 'mdt', 'mdw', 'mdz', 'msc', 'msh', 'msh1', 'msh1xml', 'msh2', 'msh2xml', 'mshxml', 'msi', 'ms-one-stub', 'msp', 'mst', 'ops', 'pcd', 'pif', 'pl', 'prf', 'prg', 'printer', 'ps1', 'ps1xml', 'ps2', 'ps2xml', 'psc1', 'psc2', 'pst', 'reg', 'rem', 'scf', 'scr', 'sct', 'shb', 'shs', 'shtm', 'shtml', 'soap', 'stm', 'svc', 'url', 'vb', 'vbe', 'vbs', 'vsix', 'ws', 'wsc', 'wsf', 'wsh', 'xamlx'];
							var invalidFilesTypes = blockedFileTypes; //JSON.parse(blockedFileTypes);
							if (invalidFilesTypes.indexOf(ext) != -1)
							{
								retVal = false;
							}
						}
					}
					else
					{
						retVal = false;
					}
					return retVal;
				}
			});
			var uploadDone = false;
			if (Y.Uploader.TYPE == "html5")
			{
				uploader.set("dragAndDropArea", "body");
				Y.one("#ddmessage").setHTML("<strong>" + resources_DropFiles + "</strong>");
				uploader.on(
					["dragenter", "dragover"],
					function (event)
					{
						var ddmessage = Y.one("#ddmessage");
						if (ddmessage)
						{
							ddmessage.setHTML("<strong>" + resources_FilesDetected + "</strong>");
							ddmessage.addClass("yellowBackground");
						}
					});
				uploader.on(
					["dragleave", "drop"],
					function (event)
					{
						var ddmessage = Y.one("#ddmessage");
						if (ddmessage)
						{
							ddmessage.setHTML("<strong>" + resources_DropFiles + "</strong>");
							ddmessage.removeClass("yellowBackground");
						}
					});
			}
			uploader.render("#selectFilesButtonContainer");
			uploader.after("fileselect", function (event)
			{
				fileList = event.fileList;
				var tempList = [];
				var fileTable = Y.one("#filenames tbody");
				if (fileList.length > 0 && Y.one("#nofiles"))
				{
					Y.one("#nofiles").remove();
				}
				if (uploadDone)
				{
					uploadDone = false;
					fileTable.setHTML("");
				}
				//var index = 0;
				//var maxFileSize = parseInt($("[id$=MaxFileSizeHidden]").val());
				//if (getQuerystring("source", "") != "batch") {
				//    var invalidFilesTypes = JSON.parse(blockedFileTypes);
				//    var blockedFiles = [];
				//    Y.each(fileList, function (fileInstance) {
				//        var ext = fileInstance.get("name").substring(fileInstance.get("name").lastIndexOf(".") + 1, fileInstance.get("name").length).toLowerCase();
				//        if ((fileInstance.get("size") / 1000000) < maxFileSize) {
				//            var isValidFile = true;
				//            if (invalidFilesTypes.indexOf(ext) != -1) {
				//                isValidFile = false;
				//            }
				//            if (!isValidFile) {
				//                //fileList.splice(index, 1);
				//                blockedFiles.push(fileInstance.get("name"));
				//            }
				//            else {
				//                tempList.push(fileInstance);
				//            }
				//        }
				//        else {
				//            blockedFiles.push(fileInstance.get("name"));
				//        }
				//        index++;
				//    });
				//    if (blockedFiles.length > 0) {
				//        window.parent.showNotification("", "", FilesBlockedAlert + blockedFiles.toString());
				//    }
				//}
				//else {
				//    var validFilesTypes = [];
				//    validFilesTypes.push("png");
				//    validFilesTypes.push("jpg");
				//    validFilesTypes.push("jpeg");
				//    validFilesTypes.push("bmp");
				//    validFilesTypes.push("gif");
				//    var blockedFiles = [];
				//    Y.each(fileList, function (fileInstance) {
				//        var ext = fileInstance.get("name").substring(fileInstance.get("name").lastIndexOf(".") + 1, fileInstance.get("name").length).toLowerCase();
				//        if ((fileInstance.get("size") / 1000000) < maxFileSize) {
				//            var isValidFile = true;
				//            if (validFilesTypes.indexOf(ext) == -1) {
				//                isValidFile = false;
				//            }
				//            if (!isValidFile) {
				//                //fileList.splice(index, 1);
				//                blockedFiles.push(fileInstance.get("name"));
				//            }
				//            else {
				//                tempList.push(fileInstance);
				//            }
				//        }
				//        else {
				//            blockedFiles.push(fileInstance.get("name"));
				//        }
				//        index++;
				//    });
				//    if (blockedFiles.length > 0) {
				//        window.parent.showNotification("", "", FilesBlockedAlert + blockedFiles.toString());
				//    }
				//}
				//fileList = tempList;
				//var savedList = uploader.get("fileList");
				//var newList = jQuery.merge(savedList, tempList);
				//uploader.set("fileList", newList);
				Y.each(fileList, function (fileInstance)
				{
					//console.log(fileInstance);
					fileTable.append("<tr id='" + fileInstance.get("id") + "_row" + "'>" + "<td class='filename'><span><i onclick=\"ChangeItem(this, '" + fileInstance.get("id") + "')\" id='resourcesEdit'  class='icon fa fa-lg Edit-gray'></i></span>" + fileInstance.get("name") + "</td>" + "<td class='filesize'>" + Math.ceil(parseInt(fileInstance.get("size")) / 1024) + " KB</td>" + "<td class='percentdone redText'>" + resources_HasntStartedYet + "</td>" + "<td class='notification'>" + resources_Waiting + "</td>" + "<td class='icon'><span><i onclick=\"RemoveItem(this, '" + fileInstance.get("id") + "')\" resourcekey='resources_Delete' id='resourcesDelete' resourceattribute='title' class='icon fa fa-lg Delete-gray'></i></span></td>");
				});
			});
			uploader.on("uploadprogress", function (event)
			{
				var fileRow = Y.one("#" + event.file.get("id") + "_row");
				fileRow.one(".percentdone").set("text", event.percentLoaded + "%");
			});
			uploader.on("uploadstart", function (event)
			{
				$("#ClearButton").hide();
				$(".icon span").hide();
				uploader.set("enabled", false);
				uploader.set("enabled", false);
				$("#uploaderContainer").attr('disabled', true);
				$("#NewVersionCheckBox").attr("disabled", true);
				$("#OverwriteCheckBox").attr("disabled", true);
				Y.one("#uploadFilesButtonContainer").addClass("yui3-button-disabled");
				Y.one("#uploadFilesButtonContainer").detach("click");
			});
			uploader.on("uploadcomplete", function (event)
			{
				var fileRow = Y.one("#" + event.file.get("id") + "_row");
				fileRow.one(".percentdone").removeClass("redText");
				fileRow.one(".percentdone").addClass("greenText");
				fileRow.one(".percentdone").set("text", "100%");
				fileRow.one(".notification").set("text", window[event.data]);
			});
			uploader.on("alluploadscomplete", function (event)
			{
				uploader.set("enabled", false);
				uploader.set("fileList", []);
				Y.one("#uploadFilesButtonContainer").removeClass("yui3-button-disabled");
				$("#ClearButton").show();
				$(".icon span").show();
				if (getQuerystring("source", "") == "")
				{
					Y.one("#uploadFilesButtonContainer").on("click", function ()
					{
						if (!uploadDone && uploader.get("fileList").length > 0)
						{
							uploader.uploadAll();
						}
						else
						{
							window.parent.alertMessage(resources_Warning, resources_NoFilesSelected, resources_Ok);
						}
					});
					window.parent.ReBuildGridInActiveTab();
					$("#uploaderContainer").attr('disabled', true);
					$("#NewVersionCheckBox").attr("disabled", true);
					$("#OverwriteCheckBox").attr("disabled", true);
					// $("#resourcesDelete").hide();
					$("i[resourcekey='resources_Delete']").hide();
					var folderId = getQuerystring("folderId", "");
					var tableName = window.parent.$("#jstree").jstree(true).get_node(folderId).original.tableName;
					var url = "apps/dms/templates/DisplayItems.html&folderId=" + folderId + "&UseFM=yes&param2=" + tableName;
					var node = window.parent.$('#jstree').jstree(true).get_node(getQuerystring("folderId", ""));
					var rootNode = window.parent.$('#jstree').jstree(true).get_path(node, "/");
					url = url + '&l_command=' + node.original.command + '&l_tableparams=' + node.original.tableParams;
					window.parent.CreateTab(node.text, folderId, url, undefined, rootNode, node, true);
					setTimeout(function ()
					{
						window.parent.CloseDialog(0);
					}, 1000);
				}
				else
				{
					GoToIndexing();
				}
			});
			Y.one("#uploadFilesButtonContainer").on("click", function ()
			{
				if (!uploadDone && uploader.get("fileList").length > 0)
				{
					uploader.uploadAll(url, getFileList(uploader.get("fileList")));
				}
				else
				{
					window.parent.alertMessage(resources_Warning, resources_NoFilesSelected, resources_Ok);
				}
			});
		}
		else
		{
			Y.one("#uploaderContainer").set("text", resources_UploaderHTML5_Flash);
		}
		document.getElementById('selectFilesButtonContainer').getElementsByTagName('div')[0].getElementsByTagName('div')[0].getElementsByTagName('button')[0].innerHTML = "<i class='icon fa fa-lg word-document'></i>" + resources_Add;
	});
	$(".yui3-uploader-content .yui3-button i").attr("style", "padding: 0px 5px 0px 0px;");
	//});
	//$("#DialogDiv",parent.document).parent().show();
	window.parent.hideLoading();
});

function getFileList(list)
{
	var retObj = {};
	var oldList = {};
	for (var i = 0; i < list.length; i++)
	{
		oldList[list[i].get('id')] = list[i].get('name');
	}
	retObj.oldlist = oldList;
	retObj.newlist = newNamesIds;
	return {
		d: JSON.stringify(retObj)
	};
}

function searchFileList(nameKey, myArray)
{
	for (var i = 0; i < myArray.length; i++)
	{
		if (myArray[i]._state.data.id.value === nameKey)
		{
			return i;
		}
	}
}

function RemoveItem(obj, rowItem)
{
	if (uploader._fileList.length > 0 && rowItem != null)
	{
		var resultIndex = searchFileList(rowItem, uploader._fileList);
		//fileList.splice(resultIndex, 1);//.pop(resultObject);
		uploader._fileList.splice(resultIndex, 1); //.pop(resultObject);
		uploader._state.data.fileList.value.splice(resultIndex, 1); //.pop(resultObject);
		$("#filenames").find("tr#" + rowItem + "_row").remove();
	}
}

function textChange(rowId, item)
{
	newNamesIds[item.id] = item.value;
}

function ChangeItem(obj, rowItem)
{
	if (uploader._fileList.length > 0 && rowItem != null)
	{
		var filename = $("#filenames").find("tr#" + rowItem + "_row td.filename").text();
		$("#filenames").find("tr#" + rowItem + "_row td.filename").html("<input type='text' id='" + rowItem + "' onkeyup='textChange(" + rowItem + ",this)' value='" + filename + "'/>");
	}
}

function GoToIndexing()
{
	//var siteUrl = window.location.href.split("DMS2013")[0];
	//var url = siteUrl + "DMS2013/Upload/IndexingPage.aspx?folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
	var url = j2eServerIframe + "Upload/IndexingPage.html&fromMultiple=1&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "") + "&ContentTypeId=" + getQuerystring("ContentTypeId");
	window.location.href = url;
}

function overwriteChanged(obj)
{
	console.log(obj);
	if (url.indexOf("Overwrite") > -1)
	{
		url = url.replace(/(Overwrite=)[^\&]+/, '$1' + $("#OverwriteCheckBox").is(":checked"));
	}
	else
	{
		url = url + "&Overwrite=" + $("#OverwriteCheckBox").is(":checked");
	}
}

function newVersionChanged(obj)
{
	if (url.indexOf("NewVersion") > -1)
	{
		url = url.replace(/(NewVersion=)[^\&]+/, '$1' + $("#NewVersionCheckBox").is(":checked"));
	}
	else
	{
		url = url + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked");
	}
}

function confidentialCheck(obj)
{
	if (url.indexOf("confidential") > -1)
	{
		url = url.replace(/(confidential=)[^\&]+/, '$1' + $("#chkConfidential").is(":checked"));
	}
	else
	{
		url = url + "&confidential=" + $("#chkConfidential").is(":checked");
	}
}
setInterval(function ()
{
	//var siteUrl = location.href.substring(0, location.href.indexOf("/_layouts"));
	var xhr = new XMLHttpRequest();
	//xhr.open("POST", siteUrl + "/_layouts/15/DMS2013/Upload/UploadPageOld.aspx", true);
	//xhr.open("POST", j2eServerIframe + "Upload/UploadPageOld.html", true);
	var node = getQuerystring("folderId", "");
	xhr.open("POST", "DMSC?s_cmd=multipleuploadsimul&nodeId=" + node + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked"), true);
	headers = {
		"Accept": "application/json",
		"Cache-Control": "no-cache",
		"X-Requested-With": "XMLHttpRequest"
	};
	for (headerName in headers)
	{
		headerValue = headers[headerName];
		xhr.setRequestHeader(headerName, headerValue);
	}
	return xhr.send();
}, 30000);

function ReturnToBatch()
{
	//  window.parent.showLoading();
	//var siteUrl = window.location.href.split("DMS2013")[0];
	var url;
	url = j2eServerIframe + "Upload/BatchChooser.html?folderId=" + getQuerystring("folderId", "");
	window.parent.ResizeDialog(400, 200);
	window.location.href = url;
}

function ClearFiles_Click()
{
	window.location.href = window.location.href;
}
