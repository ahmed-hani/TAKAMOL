var enableMinorVersion = "true";
var canDeleteVersion = "true";

function innerDone(innerTable)
{
	window.parent.hideLoading();
}

$(document).ready(function ()
{	
	$('#linkGridViewDatatable').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&isLink="+getQuerystring("isLink")+"&itemId="+getQuerystring("itemId")+"&DBName=DMS&TableName=HDSDATALST_ALL_LINKS&l_tableparams=HDSDATALST_ALL_LINKS&hasSelectAll=true&extraColumnsLeft=GoToLoC&extraColumnsRight=&JSADDON=apps/dms/scripts/js/Link/datatable_linkgrid_addon.js&CSRFId="+"${CSRFId}");

});


function AddLinks()
{
	var url = "apps/dms/templates/Link/AddLinksGrid.html&UseFM=yes&itemId="+getQuerystring("itemId")+"&isLink="+getQuerystring("isLink");
	OpenDialog('DialogIframe', 'DialogDiv', url, '800', '400', '${tr.AddLinks}', false,function(){/* close handler*/},true);

}


function editContentType(obj)
{
	
	var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D&contentType="+obj.id;	
	OpenDialog('DialogIframe', 'DialogDiv', url, '600', '400', '${tr.CreateUpdateProfile}', false,function(){/* close handler*/},true);

}

function transformToPdf()
{
	var items = $("#linkGridViewDatatable")[0].contentWindow.table.rows('.selected').data();
	if (items.length > 0)
	{
		window.parent.showLoading();
		
		var mergeItems = []
		for (var i = 0; i < items.length; i++) {
			mergeItems.push(items[i].URI_GETDOCS);
		}
		window.location.href ="DMSC?s_cmd=mergePdf&mergeItems="+JSON.stringify(mergeItems)+"&itemId"+getQuerystring("itemId");
		window.parent.hideLoading();
	}
	else
	{
		window.parent.alertMessage(resources_Warning, "${tr.SelectOneRow}", resources_Ok);
		$("#linkGridViewDatatable")[0].contentWindow.Reload();
	}
}


function deleteAttachments(obj)
{
	var items = $("#linkGridViewDatatable")[0].contentWindow.table.rows('.selected').data();
	if (items.length > 0)
	{
		
		var deleteItems = []
		for (var i = 0; i < items.length; i++) {
			deleteItems.push(items[i].DKEY);
		}
		var data = {
				"s_cmd": "deleteAttachemnts",
				deleteItems : JSON.stringify(deleteItems),
				itemId : getQuerystring("itemId")
				
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				
				$("#linkGridViewDatatable")[0].contentWindow.Reload();
				
				
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				$("#linkGridViewDatatable")[0].contentWindow.Reload();
				
			});
		
	}
	else
	{
		window.parent.alertMessage(resources_Warning, "${tr.SelectOneRow}", resources_Ok);
		$("#linkGridViewDatatable")[0].contentWindow.Reload();
	}

}


function closePreview()
{

	$("#DataTableDiv").css('width','100%');
	$("#DataTableDiv").css('float','left');
	$("#DataTableDiv").css('float','left');
	
	$("#preview").show();
}

function openPreview(url)
{
	$("#DataTableDiv").css('width','50%');
	$("#DataTableDiv").css('float','left');
	$("#DataTableDiv").css('float','left');
	
	$("#preview").show();
	
	
	
	$('#previewDoc').attr('src',url);

}