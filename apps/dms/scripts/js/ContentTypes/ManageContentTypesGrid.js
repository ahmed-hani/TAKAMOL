var enableMinorVersion = "true";
var canDeleteVersion = "true";

function innerDone(innerTable)
{
	window.parent.hideLoading();
}

$(document).ready(function ()
{});


function CreateContentType()
{
	var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D&contentType=new";
	OpenDialog('DialogIframe', 'DialogDiv', url, '650', '450', '${tr.CreateUpdateProfile}', true,function(){/* close handler*/},true);

}


function editContentType(obj,type)
{
	var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type="+type+"&contentType="+obj.id;	
	OpenDialog('DialogIframe', 'DialogDiv', url, '650', '450', '${tr.CreateUpdateProfile}', true,function(){/* close handler*/},true);

}


function deleteContentType(obj)
{
	var items = $("#ContentTypesGrid")[0].contentWindow.table.rows('.selected').data();
	if (items.length == 1)
	{
		var data = {
				"s_cmd": "deletecontenttype",
				contentTypeId : items[0].DKEY
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				window.parent.alertMessage("${tr.Avertissement}", "${tr.DeleteCttypeSucess}", "${tr.OK}");
				$("#ContentTypesGrid")[0].contentWindow.Reload();
			},
			
			function (fail) {
				debugger;
				window.parent.alertMessage("${tr.Avertissement}", fail.responseText, "${tr.OK}");
				$("#ContentTypesGrid")[0].contentWindow.Reload();
				
			});
		
	}
	else
	{
		window.parent.alertMessage("${tr.Avertissement}", "${tr.SelectRow}", "${tr.OK}");
		$("#ContentTypesGrid")[0].contentWindow.Reload();
	}

}


function makeDefaultContentType(obj)
{
	
	var items = $("#ContentTypesGrid")[0].contentWindow.table.rows('.selected').data();
	if (items.length == 1)
	{
		var data = {
				"s_cmd": "setdefaultcontenttypes",
				contentTypeId : items[0].DKEY
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				window.parent.alertMessage("${tr.Avertissement}", "${tr.setCttypeDefSucess}", "${tr.OK}");
				$("#ContentTypesGrid")[0].contentWindow.Reload();
			},
			
			function (fail) {
				window.parent.alertMessage("${tr.Avertissement}", fail.responseText, "${tr.OK}");
				$("#ContentTypesGrid")[0].contentWindow.Reload();				
			});
		
	}
	else
	{
		window.parent.alertMessage("${tr.Avertissement}", "${tr.SelectRow}", "${tr.OK}");
		$("#ContentTypesGrid")[0].contentWindow.Reload();
	}	

}