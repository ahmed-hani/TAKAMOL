var enableMinorVersion = "true";
var canDeleteVersion = "true";

function innerDone(innerTable)
{
	window.parent.hideLoading();
}

$(document).ready(function ()
{
	

	$('#addLinksDataTable').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&itemId="+getQuerystring("itemId")
			+"&DBName=DMS&TableName=HDSDATALST_ALL_LINKS&l_tableparams=HDSDATALST_ALL_LINKS&hasSelectAll=true&extraColumnsLeft=Icon&extraColumnsRight=&JSADDON=apps/dms/scripts/js/Link/datatable_addlinkgrid_addon.js");




});


function CreateContentType()
{
	var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D&contentType=new";
	OpenDialog('DialogIframe', 'DialogDiv', url, '650', '450', '${tr.CreateUpdateProfile}', false,function(){/* close handler*/},true);

}


function editContentType(obj)
{
	
	var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D&contentType="+obj.id;	
	OpenDialog('DialogIframe', 'DialogDiv', url, '650', '450', '${tr.CreateUpdateProfile}', false,function(){/* close handler*/},true);

}


function openContentLinks()
{
	if(getQuerystring("isLink") == "true")		
	{
	
		selectDocsToLink()
	
	}
	else
	{
		var url = "apps/dms/templates/Link/LinkProperties.html&UseFM=yes&itemId="+getQuerystring("itemId");
		OpenDialog('DialogIframe', 'DialogDiv', url, '800', '400', '${tr.AddLinks}', false,function(){/* close handler*/},true);
	}
	
}

function selectLinks(contentId)
{
	
	
	
	var items = $("#addLinksDataTable")[0].contentWindow.table.rows('.selected').data();
	var itemsToSend = [];
	if (items.length > 0)
	{
		for (var i = 0; i < items.length; i++) {			
			itemsToSend.push({docLinkId:items[i].DKEY,docLinkTableName:items[i].TABLE_NAME});
		}
		
		
		var data = {
				"s_cmd": "selectDocumentsLink",
				itemId: getQuerystring("itemId"),
				addItems : JSON.stringify(itemsToSend),
				contentLnkId :contentId
				
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				window.parent.alertMessage(resources_Warning, "${tr.LinksAdded}", resources_Ok);
				$("#addLinksDataTable")[0].contentWindow.Reload();
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				$("#addLinksDataTable")[0].contentWindow.Reload();
				
			});
		
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
		$("#ContentTypesGrid")[0].contentWindow.Reload();
	}

}


function selectDocsToLink()
{
	
	
	var items = $("#addLinksDataTable")[0].contentWindow.table.rows('.selected').data();
	var itemsToSend = [];
	if (items.length > 0)
	{
		for (var i = 0; i < items.length; i++) {			
			itemsToSend.push({docLinkId:items[i].DKEY,docLinkTableName:items[i].TABLE_NAME});
		}
		
		
		var data = {
				"s_cmd": "selectDocumentstoLink",
				itemId: getQuerystring("itemId"),
				addItems : JSON.stringify(itemsToSend),
				
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				window.parent.alertMessage(resources_Warning, "${tr.LinksAdded}", resources_Ok);
				$("#addLinksDataTable")[0].contentWindow.Reload();
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				$("#addLinksDataTable")[0].contentWindow.Reload();
				
			});
		
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
		$("#ContentTypesGrid")[0].contentWindow.Reload();
	}

}

