var emptyFolder = false;
$(document).ready(function (){
	window.parent.hideLoading();	
});
function GeneratePdf()
{
	//Retrieve selected images
	if ($.trim($('#FileNameTextBox').val()) != "")
	{
		window.parent.showLoading();
		var imageIds = [];
		if (getQuerystring("fromScanSeperator", "") != "1")
		{
			if ($('#PreviewTable tbody tr td input[type="checkbox"]:checked').length > 0)
			{
				$('#PreviewTable tbody tr td input[type="checkbox"]:checked').each(function ()
				{
					if ($(this).closest("tr").find('img').length > 0)
					{
						
						var idImage=  $(this).closest("tr").find('img').prop("id");
						var item = idImage.substring(idImage.indexOf("-")+1, idImage.length);;
						imageIds.push(item);
						$(this).removeAttr("checked");
					}
				});
			}
			else
			{
				window.parent.alertMessage(resources_Warning, resources_NoImagesSelected, resources_Ok);
				return false;
			}
		}
		else
		{
			// window.parent.showLoading();
			$('#PreviewTable tbody tr').each(function ()
			{
				if ($(this).find('img').length > 0)
				{
					var id = $(this).find('img').prop("id").split(/-(.+)/)[1];
					imageIds.push(id);
				}
			});
		}
		var data = {
			imageIds: imageIds,
			listId: getQuerystring("folderId", ""),
			fileName: $("#FileNameTextBox").val(),
			cacheGuid: getQuerystring("cacheGuid", ""),
			//fromMultiple: "1",
			fromMultiple: getQuerystring("fromMultiple", ""),
			"s_cmd": "SaveScannedImagesToPDF"
				//, confidential: $("#chkConfidential").is(":checked")
		};
		var url = j2eServerConnector;
		//data = JSON.stringify(data);
		CallWebMethod(url, data, function (retVal)
		{
			//CallWebMethod("IndexingPage.html/MakeBatch", data, function (retVal) {
			var url = "GetDMSRecords?Template=apps/dms/templates/Properties/NewItemProperties.html&CSRFId=${CSRFId}&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
				+retVal.contentType
				+"&DocumentTitleLabel="+retVal.fileName
				+"&DocumentInfosLabel=${se.CreationTimestamp}" +
						"&CreatedBy=${se.usercode}" +
						"&CreatedOn=${se.CreationTimestamp}" +
						"&LastModifiedBy=${tr.EMPTY_FIELD}" +
						"&LastModifiedOn=${tr.EMPTY_FIELD}" +
						"&CheckedOutLabel=${tr.EMPTY_FIELD}&NODEID="+getQuerystring("folderId", "")+"&icon="+retVal.extension
				+"&fromUpload=true&folderId="+getQuerystring("folderId", "")+"&hideSaveButtons=true";
			
			
				//check if batch is empty
				// var siteUrl = window.location.href.split("DMS2013")[0];
				//$("#PreviewFrame").attr("src", j2eServerIframe + "Properties/ItemProperties.html&folderId=" + getQuerystring("folderId", "") + "&mode=Edit&itemId=" + retVal.d.ID + "&source=batch&fromUpload=1&ContentTypeId=" + getQuerystring("ContentTypeId") + "&UseFM=yes&formType=insert");
				//Hide all rows that are deleted				
				$("#PreviewFrame").attr("src",url);
				//window.location.href = url;
				//window.parent.ResizeDialog(800, 550);
				hideLoading();
				
				
				
				
				for (var i = 0; i < imageIds.length; i++)
				{
					if (getQuerystring("fromScanSeperator", "") != "1")
					{
						$(document.getElementById("PreviewCheckbox-" + imageIds[i])).prop("checked", false);
					}
					$(document.getElementById("PreviewImage-" + imageIds[i])).parent().parent().remove();
				}
				if (getQuerystring("fromScanSeperator", "") != "1")
				{
					updateSelectAllCheckBox();
				}
				//Clear textbox
				$("#FileNameTextBox").val("");
				$("#PreviewFrame").show();
				$("#ImagePreview").hide();
				$("#ImagePreviewContainer").hide();
				//$("#PagesDiv").hide();
				$("#PreviewDiv").css("width", "100%");
				$("#Next").removeAttr("disabled");
				$("#GeneratePDF").attr("disabled", true);
				$("#FileNameTextBox").attr("disabled", true);
				$("#FileNameSection").hide();
				$("#FullContainer").css("height", "calc(100% - (40px))");
				$("#BackButton").show();
				$("#PDFButton").hide();
				$("#SkipButton").hide();
				$("#ReturnToScan").hide();
				//if (retVal.d[1] == "emptyfolder") {
				if (retVal.lastFolder == "emptyfolder")
				{
					emptyFolder = true;
					$("#FinishButton").show();
					$("#BackButton").hide();
				}
			
			//  window.parent.hideLoading();
		}, function (retVal)
		{
			// window.parent.hideLoading();
			//alert(retVal.d);
			
			 alertMessage(resources_Warning, retVal.responseText, resources_Ok);

		});
	}
	else
	{
		$("#FileNameTextBox").css("border-color", "red");
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
	}
}

function CloseDialog()
{
	window.parent.hideLoading();
	window.parent.CloseDialog(0);
}

function ShowTableAndPreview()
{
	//  window.parent.showLoading();
	//$('#PreviewFrame').contents().find("#SaveButton").click();
	//This will be used instead in ie8
//	window.frames['PreviewFrame'].contentWindow.SaveBatch();
	document.getElementById("PreviewFrame").contentWindow.SaveBatchSeparator();
	$("#PreviewFrame").hide();
	$("#ImagePreviewContainer").show();
	$("#ImagePreview").show();
	$("#ReturnToScan").show();
	$("#ImagePreview").attr("src", "");
	$('#SelectAllCheckBox').removeAttr("checked");
	$('#SelectAllCheckBox').prop("indeterminate", false);
	$("#FileNameTextBox").removeAttr("disabled");
	$('#SelectAllCheckBox').prop("indeterminate", false);
	$('#SelectAllCheckBox').removeAttr("checked");
	$("#FileNameSection").show();
	$("#FullContainer").css("height", "calc(100% - (80px))");
	$("#PreviewDiv").css("width", "75%");
	$("#BackButton").hide();
	$("#PDFButton").show();
	if (getQuerystring("fromScanSeperator", "") != "")
	{
		window.location.href = window.location.href;
	}
	else
	{
		//updateSelectAllCheckBox();
		// window.parent.hideLoading();
	}
}

function DeleteImages()
{
	if ($('#PreviewTable tbody input[type="checkbox"]:checked').length > 0)
	{
		window.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, false, function ()
		{
			//  window.parent.showLoading();
			var imageIds = [];
			$('#PreviewTable tbody input[type="checkbox"]:checked').each(function ()
			{
				if ($(this).closest("tr").find('img').length > 0)
				{
					var id = $(this).closest("tr").find('img').prop("id").split("-")[1];
					imageIds.push(id);
				}
			});
			var data = {
				imageIds: imageIds,
				cacheGuid: getQuerystring("cacheGuid", ""),
				"s_cmd": "DeleteSingleScanImage"
			};
			//data = JSON.stringify(data);
			var url = j2eServerConnector;
			//CallWebMethod("IndexingPage.html/DeleteImages", data, function (retVal) {
			CallWebMethod(url, data, function (retVal)
			{
				for (var i = 0; i < imageIds.length; i++)
				{
					$(document.getElementById("PreviewCheckbox-" + imageIds[i])).prop("checked", false);
					$(document.getElementById("PreviewImage-" + imageIds[i])).parent().parent().remove();
				}
				updateSelectAllCheckBox();
				$("#ImagePreview").attr("src", "");
				if (retVal.d == "emptyfolder")
				{
					window.parent.alertMessage(resources_Finish, resources_AllImagesDeletion, resources_Ok);
					window.parent.CloseDialog(0);
				}
				else
				{
					window.parent.alertMessage(resources_Finish, resources_ImageDeletion, resources_Ok);
				}
				//window.parent.hideLoading();
			}, function (retVal)
			{
				// window.parent.hideLoading();
				//alert(retVal.d);
				
				 alertMessage(resources_Warning, retVal.responseText, resources_Ok);
		
			});
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_NoImagesSelected, resources_Ok);
	}
}

function DeleteFolderOnClose()
{
	var data = JSON.stringify(
	{
		cacheGuid: getQuerystring("cacheGuid", "")
	});
	CallWebMethod("IndexingPage.html/DeleteFolderOnClose", data, function (retVal) {}, function (retVal)
	{
		alert(retVal.d);
	});
}
var imageDeletedCount = 0;

$(document).ready(function () {
	var url = j2eServerConnector;
	var data = {
		"path": getQuerystring("path", ""),
		"s_cmd": "GetImagesFromDirectory",
		"fromSeparator": +getQuerystring("fromScanSeperator", ""),
		"frommultiple": getQuerystring("fromMultiple", "")
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d != "1")
		{
			//window.parent.parent.alertMessage(resources_Warning, retVal, resources_Ok);
			$("#PreviewTable").append(retVal.d);
			renderPage();
		}
		else
		{}
	}, function (fail)
	{
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);
				});
});

function renderPage()
{
	$("#PreviewFrame").hide();
	$("#FinishButton").hide();
	$("#BackButton").hide();
	$("#ReturnToScan").show();
	$("#ImagePreviewContainer").show();
	$(".PreviewTableContainer").css("height", "calc(100% - (42px))");
	var image = document.createElement("img");
	image.id = "ImagePreview";
	$(image).height("100%");
	$(image).width("100%");
	$("#PreviewDiv").append($(image));
	if (getQuerystring("fromScanSeperator", "") != "1")
	{
		$('#PreviewTable tbody').on('click', 'input[type="checkbox"]', function (e)
		{
			updateSelectAllCheckBox();
		});
		$("#PreviewTable tbody img").click(function ()
		{
			var $row = $(this);
			if (!$row.hasClass('selected'))
			{
				$(".selected").removeClass("selected");
				image.src = $(this).attr("src").replace("\\Thumbnails", "");
				$row.addClass('selected');
			}
			else
			{
				$row.removeClass('selected');
				//image.src = "";
			}
		});
		$('#SelectAllCheckBox').on('click', function (e)
		{
			if (this.checked)
			{
				$('#PreviewTable tbody input[type="checkbox"]:not(:checked)').prop("checked", true);
			}
			else
			{
				$('#PreviewTable tbody input[type="checkbox"]:checked').prop("checked", false);
				//image.src = "";
			}
			// Prevent click event from propagating to parent
			e.stopPropagation();
		});
	}
	else
	{
		$("#SelectAllCheckBox").hide();
		$('#PreviewTable tbody').on('click', 'img', function (e)
		{
			var $row = $(this);
			if (!$row.hasClass('selected'))
			{
				$(".selected").removeClass("selected");
				image.src = $(this).attr("src").replace("\\Thumbnails", "");
				$row.addClass('selected');
			}
			else
			{
				$row.removeClass('selected');
				//image.src = "";
			}
		});
	}
	var previewTable = $('#PreviewTable');
	previewTable.find('tr').each(function ()
	{
		var trow = $(this);
		trow.prepend('<td>' + trow.index().toString() + '.</td>');
		if (getQuerystring("fromScanSeperator", "") != "")
		{
			trow.append('<td><i title="' + resources_DeleteImages + '" class="icon fa fa-2x Delete-gray" onclick="DeleteSingleImage(\'' + $(this).find('img').prop("id").split("-")[1] + '\');" /></td>');
		}
	});
	if (getQuerystring("fromScanSeperator", "") != "")
	{
		$("#SkipButton").show();
		$("#DeleteAllButton").hide();
		$('.PreviewTableContainer').css("height", "calc(100% - 42px)");
		$('#PreviewTable tbody tr th:nth-child(2), #PreviewTable tbody tr td:nth-child(2)').remove();
	}
	if ($($('#PreviewTable').find('tr')[$('#PreviewTable').find('tr').length - 1]).find('img').prop("id").indexOf("seperator") > -1)
	{
		imageDeletedCount = 0;
	}
	$('#PreviewTable tbody tr:nth-child(2)').find('img').trigger('click');
	if ("${se.language1}"=="AR")
	{
		$('#BackButton>a>i').attr('class', 'icon fa fa-lg BackIcon');
		$('#FinishButton>a>i').attr('class', 'icon fa fa-lg BackIcon');
		$('#PDFButton>a>i').attr('class', 'icon fa fa-lg BackIcon');
	}
	$("#FileNameTextBox").focus();
};

function updateSelectAllCheckBox()
{
	var $table = $("#PreviewTable");
	var $chkbox_all = $('tbody tr td input[type="checkbox"]', $table);
	var $chkbox_checked = $('tbody tr td input[type="checkbox"]:checked', $table);
	var chkbox_select_all = $('#SelectAllCheckBox');
	if ($chkbox_checked.length === 0)
	{
		$('#SelectAllCheckBox').prop("indeterminate", false);
		$('#SelectAllCheckBox').prop("checked", false);
		//if ('indeterminate' in chkbox_select_all) {
		//    $('#SelectAllCheckBox').prop("indeterminate", false);
		//}
		// If all of the checkboxes are checked
	}
	else if ($chkbox_checked.length === $chkbox_all.length)
	{
		$('#SelectAllCheckBox').prop("indeterminate", false);
		$('#SelectAllCheckBox').prop("checked", true);
		//if ('indeterminate' in chkbox_select_all) {
		//    $('#SelectAllCheckBox').prop("indeterminate", false);
		//}
		// If some of the checkboxes are checked
	}
	else
	{
		$('#SelectAllCheckBox').prop("indeterminate", true);
		//if ('indeterminate' in $('#SelectAllCheckBox')) {
		//    $('#SelectAllCheckBox').prop("indeterminate", true);
		//}
	}
}

function SkipScan()
{
	//  window.parent.showLoading();
	var imageIds = [];
	$('#PreviewTable tbody tr').each(function ()
	{
		if ($(this).find('img').length > 0)
		{
			var id = $(this).find('img').prop("id").split("-")[1];
			imageIds.push(id);
		}
	});
	var data = {
		imageIds: imageIds,
		cacheGuid: getQuerystring("cacheGuid", ""),
		pathFolder: getQuerystring("path", ""),
		"s_cmd": "SkipScan"
	};
	var url = j2eServerConnector;
	//data = JSON.stringify(data);
	//CallWebMethod("IndexingPage.html/DeleteImages", data, function (retVal) {
	CallWebMethod(url, data, function (retVal)
	{
		for (var i = 0; i < imageIds.length; i++)
		{
			$(document.getElementById("PreviewCheckbox-" + imageIds[i])).prop("checked", false);
			$(document.getElementById("PreviewImage-" + imageIds[i])).parent().parent().remove();
		}
		if (retVal.d == "emptyfolder")
		{
			window.parent.CloseDialog(0);
		}
		else
		{
			window.location.href = window.location.href;
		}
		//window.parent.hideLoading();
	}, function (retVal)
	{
		//  window.parent.hideLoading();
	//alert(retVal.d);
		 alertMessage(resources_Warning, retVal.responseText, resources_Ok);
	
	});
}

function DeleteSingleImage(imageId)
{
	//  window.parent.showLoading();
	var imageIds = [];
	imageIds.push(imageId);
	var data = {
		imageIds: imageIds,
		cacheGuid: getQuerystring("cacheGuid", ""),
		"s_cmd": "DeleteSingleScanImage"
	};
	//data = JSON.stringify(data);
	var url = j2eServerConnector;
	//CallWebMethod("IndexingPage.html/DeleteImages", data, function (retVal) {
	CallWebMethod(url, data, function (retVal)
	{
		var nextRow = $(document.getElementById("PreviewImage-" + imageId)).parent().parent().next();
		if ((getQuerystring("fromScanSeperator", "") != "" && $(document.getElementById("PreviewImage-" + imageId)).parent().parent().index() == $("#PreviewTable tr").length - 2) || $(document.getElementById("PreviewImage-" + imageId)).parent().parent().index() == $("#PreviewTable tr").length - 1)
		{
			nextRow = $(document.getElementById("PreviewImage-" + imageId)).parent().parent().prev();
		}
		nextRow.find('img').trigger('click');
		nextRow.addClass('selected');
		$(document.getElementById("PreviewImage-" + imageId)).parent().parent().hide();
		imageDeletedCount++;
		if (retVal.d == "emptyfolder")
		{
			window.parent.CloseDialog(0);
		}
		if ($('#PreviewTable').find('tbody').find('tr').length == imageDeletedCount)
		{
			SkipScan();
			imageDeletedCount = 0;
		}
		if ($('#PreviewTable').find('tbody').find('tr').length == imageDeletedCount)
		{
			SkipScan();
		}
		//window.parent.hideLoading();
	}, function (retVal)
	{
		//alert("this" + retVal.d);
		// window.parent.hideLoading();
		
		 alertMessage(resources_Warning, retVal.responseText, resources_Ok);

	});
}

function ReturnToScan()
{
	DeleteFolderOnClose();
	if (getQuerystring("fromScanSeperator", "") != "1")
	{
		GoToScanFile();
	}
	else
	{
		GoToScanWithSeperator();
	}
}

function saveItemsProperties()
{
//	document.getElementById("PreviewFrame").contentWindow.Save();
	document.getElementById("PreviewFrame").contentWindow.SaveBatch();
}

function GoToScanFile()
{
	DeleteFolderOnClose();
	//var siteUrl = window.location.href.split("DMS2013")[0];
	var url;
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "");
	window.parent.ResizeDialog(900, 600);
	window.location.href = url;
}

function GoToScanWithSeperator()
{
	DeleteFolderOnClose();
	//var siteUrl = window.location.href.split("DMS2013")[0];
	var url;
	url = j2eServerIframe + "Upload/ScanDocument.html&UseFM=yes&source=batch&folderId=" + getQuerystring("folderId", "") + "&cacheGuid=" + getQuerystring("cacheGuid", "") + "&fromScanSeperator=1";
	window.parent.ResizeDialog(900, 650);
	window.location.href = url;
}
