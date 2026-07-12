function innerDone(innerTable)
{
	window.parent.hideLoading();
}

$(document).ready(function ()
{});

function CreateAttachmentType()
{
	var url = "apps/dms/templates/ContentTypes/AttachmentTypeForm.html&UseFM=yes&type=D&attachmentType=new";
	OpenDialog('DialogIframe', 'DialogDiv', url, '650', '450', '${tr.CreateUpdateAttachmentType}', true,function(){/* close handler*/},true);
}

function editAttachmentType(obj,type)
{
	var url = "apps/dms/templates/ContentTypes/AttachmentTypeForm.html&UseFM=yes&type="+type+"&attachmentType="+obj.id;	
	OpenDialog('DialogIframe', 'DialogDiv', url, '650', '450', '${tr.CreateUpdateAttachmentType}', true,function(){/* close handler*/},true);
}

function manageAttachmentTypePermission(obj)
{
	var url = "apps/dms/templates/Permissions/ManageAttachmentTypePermission.html&UseFM=yes&attachmentType=" + obj.id + "&isTypeSelect=true";
	OpenDialog('DialogIframe', 'DialogDiv', url, '500', '500', '${tr.manageAttachmentTypePermission}', false, function(){/* close handler*/}, true);
}

function DeleteAttachmentType(obj)
{
	var items = $("#AttachmentTypesGrid")[0].contentWindow.table.rows('.selected').data();
	if (items.length == 1)
	{
		var data = {
				"s_cmd": "deleteattachmenttype",
				contentTypeId : items[0].DKEY
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				window.parent.alertMessage("${tr.Avertissement}", "${tr.DeleteSuccess}", "${tr.OK}");
				$("#AttachmentTypesGrid")[0].contentWindow.Reload();
			},
			function (fail) {
				window.parent.alertMessage("${tr.Avertissement}", fail.responseText, "${tr.OK}");
				$("#AttachmentTypesGrid")[0].contentWindow.Reload();
			});
	}
	else
	{
		window.parent.alertMessage("${tr.Avertissement}", "${tr.SelectRow}", "${tr.OK}");
		$("#AttachmentTypesGrid")[0].contentWindow.Reload();
	}
}