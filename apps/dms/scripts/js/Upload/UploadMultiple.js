//var resources_BlockedFilesAlert_FR = "Ces fichiers ont été supprimés en raison de Type ou Fichier restrictions de taille: ";
//var resources_BlockedFilesAlert_AR = "الملفات التالية قد حذفت نتيجة القيود على نوع أو حجم الملف: ";
//var resources_BlockedFilesAlert = "These file(s) were removed due to File Type or File Size restrictions: ";
//var FilesBlockedAlert;
var uploader;
var url;
var filters = [];
var filelist;
var fileTable;
var nodeVersion;
var containsError;
var myAttachNames = [];
var myAttachArray = [];
var showType = "true";
if(getQuerystring("showtype", "") != "")
	showType = getQuerystring("showtype", "");

if(showType == "true"){
	var data = {
			s_cmd: "getattachmentnamesandtypes",
			nodeId: getQuerystring("folderId", ""),
			itemIds: getQuerystring("hdsDatalst", "")
	};
	CallWebMethod(j2eServerConnector, data, function (response)
			{
				myAttachArray = response.atachments;
				var contact = '';
				comboList=response.atachmentTypes;
				var htmlContact = "<option value=''></option>";
				for (var i = 0; i < comboList.length ; i++) {
					if ("${se.language1}"=="AR")
					{ contact = comboList[i].attachTypeAr; }
					else
					{ contact = comboList[i].attachTypeEn; }
					
					htmlContact += "<option value=" + comboList[i].attachTypeId + ">" + contact + "</option>";
				}
				$('#AttachmentType').html(htmlContact);
				if(comboList.length == 0)
				{
					$('#AttachmentTypeLi').hide();
				}
		
			}, function (fail) {
				alertMessage(resources_Warning, fail.responseText, resources_Ok);
			});
}
else{
	$('#AttachmentTypeLi').hide();
}
	

$(document).ready(function ()
{
	var data = {
		nodeId :  getQuerystring("folderId", ""),
		s_cmd : "checkcabinetversion"
	}
	CallWebMethodSync("DMSC", data, function (retVal) {
		nodeVersion = retVal.versioning;
		if(nodeVersion == "REPLACE")
		$("#NewVersionCheckboxLabel").text("${tr.OverwriteExistingdocument}")
    },
    function (retVal) {            
       // alertMessage(resources_Warning, retVal.responseText, resources_Ok); 

    });
	$("#CancelButton").click(function ()
	{
		if( getQuerystring("close", "")  == 'FromMenu')
		{
			window.parent.CloseDialog(0);
		}
			else
		{			
		/*	if(window.parent.sessionStorage.backToUrl)
			{
				window.location.href = window.parent.sessionStorage.backToUrl;						
			
			}
			else
			{*/
				window.parent.CloseDialog(0);
			/*}*/
		}
		window.parent.ReloadActiveTab();
	});
	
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
//	if (lang == "ar-SA")
//	{
//		FilesBlockedAlert = resources_BlockedFilesAlert_AR;
//	}
//	else if (lang == "fr-FR")
//	{
//		FilesBlockedAlert = resources_BlockedFilesAlert_FR;
//	}
//	else
//	{
//		FilesBlockedAlert = resources_BlockedFilesAlert;
//	}
	var node = getQuerystring("folderId", "");
	if (getQuerystring("source", "") == "")
	{
		//url = window.location.href.split("DMS2013")[0] + "DMS2013/Upload/UploadPageOld.html?folderId=" + getQuerystring("folderId", "") + "&Overwrite=" + $("#OverwriteCheckBox").is(":checked") + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked") + "&confidential=false";
		url = "DMSC?s_cmd=multipleupload&hdsDatalst="+getQuerystring("hdsDatalst")+"&RecordMulti="+ getQuerystring("RecordMulti", "")+"&ContentTypeId=" + getQuerystring("ContentTypeId") + "&nodeId=" + node + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked"); //j2eServerIframe + "Upload/UploadPageOld.html?folderId=" + getQuerystring("folderId", "") + "&Overwrite=" + $("#OverwriteCheckBox").is(":checked") + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked") + "&confidential=false";
	}
	else
	{
		//url = window.location.href.split("DMS2013")[0] + "DMS2013/Upload/SaveScannedImages.html?folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
		//url = "DMSC?s_cmd=savescannedimages";//j2eServerIframe + "Upload/SaveScannedImages.html?folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
		url = "DMSC?s_cmd=uploadimages&nodeId=" + node + "&cacheGuid=" + getQuerystring("cacheGuid", "");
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
					if ((e._state.data.size.value) < '${sd.UploadMaxSize}')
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
						/*window.parent.alertMessage(resources_Warning, "${tr.FileMaxSizeExceeded}", resources_Ok);*/
						e.sizeExeced = "true";
						retVal = true;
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
			uploader.after("uploaderror", function (event,DB)
			{
				var fileRow = Y.one("#" + event.file.get("id") + "_row");
				uploader.set("enabled", true);
				Y.one("#uploadFilesButtonContainer").removeClass("yui3-button-disabled");
				Y.one("#CancelButton").removeClass("yui3-button-disabled");
				$("#CancelButton").click(function ()
				{
					if( getQuerystring("close", "")  == 'FromMenu')
					{
						window.parent.CloseDialog(0);
					}
					else
					{			
						/*if(window.parent.sessionStorage.backToUrl)
						{
							window.location.href = window.parent.sessionStorage.backToUrl;						
						}
						else
						{*/
							window.parent.CloseDialog(0);
						/*}*/
					}
				});
				$("#uploadFilesButtonContainer").click( function ()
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
					
				$("#ClearButton").show();
				$(".icon span").show();
				if(event.status==666)
				fileRow.one(".notification").set("text", "${tr.FileAlreadyExist}");
				else
				fileRow.one(".notification").set("text", "${tr.ERROR}");
				//alertMessage(resources_Warning, event.statusText, resources_Ok);
			});						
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

				Y.each(fileList, function (fileInstance)
				{
					if(fileInstance.sizeExeced == "true")
						fileTable.append("<tr id='" + fileInstance.get("id") + "_row" + "'>" + "<td class='filename'>" + fileInstance.get("name") + "</td>" + "<td class='filesize'>" + Math.ceil(parseInt(fileInstance.get("size")) / 1024) + " KB</td>" + "<td class='percentdone redText'>${tr.FileWontbeUploaded}</td>" + "<td class='notification'>" + "${tr.FileSizeIsExceeded}"+Math.floor(('${sd.UploadMaxSize}')/1024)+ " KB</td>" + "<td class='icon'><span><i onclick=\"RemoveItem(this, '" + fileInstance.get("id") + "')\" resourcekey='resources_Delete' id='resourcesDelete' resourceattribute='title' class='icon fa fa-lg Delete-gray'></i></td>");
					else
					{
						if(myAttachArray.includes(fileInstance.get("name"))){
							
							if(!$("#NewVersionCheckBox").is(":checked")){
								fileTable.append("<tr id='" + fileInstance.get("id") + "_row" + "'>" + "<td class='filename'>" + fileInstance.get("name") + "</td>" + "<td class='filesize'>" + Math.ceil(parseInt(fileInstance.get("size")) / 1024) + " KB</td>" + "<td class='percentdone redText'>"+"${tr.NameAlreadyExists}"+"</td>" + "<td class='notification'>" + "${tr.NameWillBeReplaced}"+ "</td>" + "<td class='icon'><span><i onclick=\"RemoveItem(this, '" + fileInstance.get("id") + "')\" resourcekey='resources_Delete' id='resourcesDelete' resourceattribute='title' class='icon fa fa-lg Delete-gray'></i></td>");
							}
						}
						else
							fileTable.append("<tr id='" + fileInstance.get("id") + "_row" + "'>" + "<td class='filename'>" + fileInstance.get("name") + "</td>" + "<td class='filesize'>" + Math.ceil(parseInt(fileInstance.get("size")) / 1024) + " KB</td>" + "<td class='percentdone redText'>" + resources_HasntStartedYet + "</td>" + "<td class='notification'>" + resources_Waiting + "</td>" + "<td class='icon'><span><i onclick=\"RemoveItem(this, '" + fileInstance.get("id") + "')\" resourcekey='resources_Delete' id='resourcesDelete' resourceattribute='title' class='icon fa fa-lg Delete-gray'></i></td>");
					}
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
				Y.one("#CancelButton").addClass("yui3-button-disabled");
				$("#CancelButton").off("click");
				Y.one("#uploadFilesButtonContainer").detach("click");
			});
			uploader.on("uploadcomplete", function (event)
			{
				var fileRow = Y.one("#" + event.file.get("id") + "_row");
				fileRow.one(".percentdone").removeClass("redText");
				fileRow.one(".percentdone").addClass("greenText");
				fileRow.one(".percentdone").set("text", "100%");
				
				if(event.data != "")
				{
					if(window[event.data]){
						fileRow.one(".notification").set("text",window[event.data]);						
					}
				}
				
				if(event.data != "" && canParseToJson(event.data))
						containsError = JSON.parse(event.data).uploadStatus == "0";
				
				if(event.data != "" && canParseToJson(event.data) ){
					if(window[JSON.parse(event.data).uploadMessage]){
						fileRow.one(".notification").set("text", window[JSON.parse(event.data).uploadMessage]);
					}
					else
					{
						fileRow.one(".notification").set("text",JSON.parse(event.data).uploadMessage);
					}
				}
				else
				{
					fileRow.one(".notification").set("text","${tr.UploadSucssesfull}");
				}
			});
			uploader.on("alluploadscomplete", function (event)
			{
				uploader.set("enabled", false);
				uploader.set("fileList", []);
				Y.one("#uploadFilesButtonContainer").removeClass("yui3-button-disabled");
				Y.one("#CancelButton").removeClass("yui3-button-disabled");
				$("#CancelButton").click(function ()
				{
					if( getQuerystring("close", "")  == 'FromMenu')
					{
						if(!containsError)
							window.parent.CloseDialog(0);
					}
					else
					{			
						/*if(window.parent.sessionStorage.backToUrl)
						{
							window.location.href = window.parent.sessionStorage.backToUrl;						
						
						}
						else
						{*/
						if(!containsError)
							window.parent.CloseDialog(0);
						/*}*/
					}
					window.parent.ReloadActiveTab();
				});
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
						window.parent.ReloadActiveTab();
					});
				
					//window.parent.ReBuildGridInActiveTab();
					$("#uploaderContainer").attr('disabled', true);
					$("#NewVersionCheckBox").attr("disabled", true);
					$("#OverwriteCheckBox").attr("disabled", true);
					// $("#resourcesDelete").hide();
					$("i[resourcekey='resources_Delete']").hide();
					var folderId = getQuerystring("folderId", "");
					if(window.parent.$("#jstree").length >0 && window.parent.$("#jstree").jstree)
					var tableName = window.parent.$("#jstree").jstree(true).get_node(folderId).original.tableName;
					
					if(getQuerystring("RecordMulti") != 'yes'){
						if(!containsError){
							window.parent.CloseDialog();
						}
						window.parent.ReloadActiveTab();
						window.parent.hideLoading();
					}
					else
					{
						if( getQuerystring("close", "")  == 'FromMenu')
						{
							window.parent.CloseDialog(0);
						}
						window.parent.CloseDialog();
						window.parent.ReloadActiveTab()
						/*else if(window.parent.sessionStorage.backToUrl)
						{
							window.location.href = window.parent.sessionStorage.backToUrl;						
						}
						window.parent.ReloadActiveTab();*/
					}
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
					uploader.uploadAll(url + "&attachmentType=" + $("#AttachmentType").val());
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
	window.parent.hideLoading();
});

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

function GoToIndexing()
{
	//var siteUrl = window.location.href.split("DMS2013")[0];
	//var url = siteUrl + "DMS2013/Upload/IndexingPage.aspx?folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
	var url = j2eServerIframe + "Upload/IndexingPage.html&UseFM=yes&fromMultiple=1&CSRFId=${CSRFId}&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "") + "&ContentTypeId=" + getQuerystring("ContentTypeId");
	this.frameElement.src = url;
}

function overwriteChanged(obj)
{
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
/*setInterval(function ()
{
	//var siteUrl = location.href.substring(0, location.href.indexOf("/_layouts"));
	var xhr = new XMLHttpRequest();
	//xhr.open("POST", siteUrl + "/_layouts/15/DMS2013/Upload/UploadPageOld.aspx", true);
	//xhr.open("POST", j2eServerIframe + "Upload/UploadPageOld.html", true);
	var node = getQuerystring("folderId", "");
	xhr.open("POST", "DMSC?s_cmd=multipleuploadsimul&hdsDatalst="+getQuerystring("hdsDatalst")+"nodeId=" + node + "&NewVersion=" + $("#NewVersionCheckBox").is(":checked"), true);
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
}, 30000);*/

function ReturnToBatch()
{
	//  window.parent.showLoading();
	//var siteUrl = window.location.href.split("DMS2013")[0];
	var url;
	url = j2eServerIframe + "Upload/BatchChooser.html?&CSRFId=${CSRFId}folderId=" + getQuerystring("folderId", "");
	window.parent.ResizeDialog(400, 200);
	window.location.href = url;
}

function ClearFiles_Click()
{
	window.location.href = window.location.href;
}

function canParseToJson(toParse){
	try {
		JSON.parse(toParse);		
	}catch(e)
	{
		return false;
	}
}