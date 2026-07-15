var enableMinorVersion = "true";
var canDeleteVersion = "true";

function innerDone(innerTable)
{
	window.parent.hideLoading();
}

$(document).ready(function ()
{	
	$('#linkGridViewDatatable').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&itemId="+getQuerystring("itemId")+"&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsRight=&JSADDON=apps/dms/scripts/js/Link/datatable_allLinks_addon.js");

});


function AddToLink()
{
	var items = $("#linkGridViewDatatable")[0].contentWindow.table.rows('.selected').data();
	if (items.length == 1)
	{
		var data = {
				"s_cmd": "addtosinglelink",
				itemId : getQuerystring("itemId"),
				hdsLinkDkey : items[0].DKEY
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				window.parent.alertMessage(resources_Warning, "${tr.DeleteCttypeSucess}", resources_Ok);
				$("#ContentTypesGrid")[0].contentWindow.Reload();
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				$("#ContentTypesGrid")[0].contentWindow.Reload();
				
			});
		
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
		$("#ContentTypesGrid")[0].contentWindow.Reload();
	}
}


function editContentType(obj)
{
	
	var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D&contentType="+obj.id;	
	OpenDialog('DialogIframe', 'DialogDiv', url, '600', '400', '${tr.CreateUpdateProfile}', false,function(){/* close handler*/},true);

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
				window.parent.alertMessage(resources_Warning, "${tr.DeleteCttypeSucess}", resources_Ok);
				$("#ContentTypesGrid")[0].contentWindow.Reload();
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				$("#ContentTypesGrid")[0].contentWindow.Reload();
				
			});
		
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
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
				window.parent.alertMessage(resources_Warning, "${tr.setCttypeDefSucess}", resources_Ok);
				$("#ContentTypesGrid")[0].contentWindow.Reload();
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				$("#ContentTypesGrid")[0].contentWindow.Reload();				
			});
		
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
		$("#ContentTypesGrid")[0].contentWindow.Reload();
	}	

}