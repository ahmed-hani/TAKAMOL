var contentTypeOrder =[];
var table;
var frame;
$(document).ready(function() {	
	
	frame = document.getElementById("contentTypeOrderIframe");
	
//	frame.src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&DBName=DMS&TableName=DMS_CTTYPE2&l_tableparams=DMSNODE_CTTYPE2&hasSelectAll=false&JSADDON=apps/dms/scripts/js/ContentTypes/datatable_contenttype_addon.js&folderId="+getQuerystring("folderId", "");
	frame.src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&DBName=DMS&TableName=DMSNODE_CTTYPE2&l_tableparams=DMSNODE_CTTYPE2&hasSelectAll=false&JSADDON=apps/dms/scripts/js/ContentTypes/datatable_contenttype_addon.js&folderId="+getQuerystring("folderId", "");
	
	window.parent.hideLoading();

});

function SaveNewOrder()
{
	for (var i = 0; i < contentTypeOrder.length; i++)
	{
		var visibility = frame.contentWindow.$("#" + contentTypeOrder[i].CONTENTTYPE_ID + "_Visible").is(":checked");
		var newOrder = frame.contentWindow.$("#" + contentTypeOrder[i].CONTENTTYPE_ID + "_Order").val();
		contentTypeOrder[i].CT_ORDER = parseInt(newOrder);
		contentTypeOrder[i].VISIBLE = visibility;
	}
	var data = {
		contentTypeNewOrder: JSON.stringify(contentTypeOrder),
		folderId: getQuerystring("folderId", ""),
		"s_cmd": "saveNewContentOrder"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		if (retVal.d == 1)
		{
			GetMainParentWindow(window).alertMessage("${tr.Finish}", "${tr.NewFolderSuccess}","${tr.Ok}");
			
			
		}
		
		else
		{
			GetMainParentWindow(window).alertMessage("${tr.Warning}", "${tr.OperationFailure}","${tr.Ok}");
			
		}
		window.location.href = window.location.href;
	}, function (fail) {
		
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
}
var previous;

function SetOldValue(obj)
{
	previous = $(obj).val();
}

function Reorder(obj)
{
	var newVal = parseInt($(obj).val());
	var oldVal = parseInt(previous);
	if (newVal > oldVal)
	{
		frame.contentWindow.$(".orderSelect").each(function ()
		{
			var changeVal = parseInt($(this).val());
			if (changeVal > oldVal && changeVal < newVal + 1 && obj.id != this.id)
			{
				$(this).val(changeVal - 1);
			}
		});
	}
	else if (newVal < oldVal)
	{
		frame.contentWindow.$(".orderSelect").each(function ()
		{
			var changeVal = parseInt($(this).val());
			if (changeVal > newVal - 1 && changeVal < oldVal && obj.id != this.id)
			{
				$(this).val(changeVal + 1);
			}
		});
	}
	$(obj).blur();
}
