
$(document).ready(function() {
	
	$('#contentTypeFrame').attr('src',"GetDMSRecords?Template=apps/dms/templates/records/frmInsert&UseFM=yes&DBName=DMS&TableName=DMS_DFLT_LINK");

});

// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

function CancelDialog() {
	if (getQuerystring("isPreview", "") == "1") {
		window.location.href = window.location.href.replace(/(mode=)[^\&]+/,
				'$1view');
	} else {
		window.parent.CloseDialog(0);
	}
}

var RecordKey;
function Save() {

	try {
		
	    document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
		document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
		
	} catch (e) {
		
		window.parent.alertMessage(resources_Warning,
				e, resources_Ok);
		return null;
	}

}

function saveFailFunction(returnData) {
	window.parent.alertMessage(resources_Warning,
			returnData, resources_Ok);
	 window.parent.CloseDialog(0);
}

function saveSuccessFunction(returnData) {
	
	if(getQuerystring("nodeId","")=="" ){
		parent.selectLinks(returnData.key)
		window.parent.CloseDialog(0);
	}
	else
		LinkAddSuccess(returnData.key);
		
	
}



function LinkAddSuccess(key)
{
	var data = {
			"s_cmd": "saveNewLink",
			newLinkId : key,
			nodeId : getQuerystring("nodeId","")
		};
		CallWebMethod("DMSC", data, function (retVal)
		{
			window.parent.alertMessage(resources_Warning, "${tr.AddLinkSuccess}", resources_Ok);
			
			window.parent.CloseDialog(0);
		},
		
		function (fail) {
			window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
			
			
		});
}












    