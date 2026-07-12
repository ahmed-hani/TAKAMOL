var queryString;
$(document).ready(function ()
{
	
	
	window.parent.hideLoading();
});

function openCreateTable(){

	parent.CreateTab("Add New table", 
			'AddNewTable', 
			'apps/core/templates/wzd/table/TBConfigDMS.htm', 
			false,
			null,
			null,true,false,false,true);
}

function reloadTable() {
	
	CallWebMethodSync("DMSC?s_cmd=reloadtable", '', function(retVal) {
		window.parent.alertMessage(resources_Success,
				"${tr.Refresh}", resources_Ok);

	}, function(response) {

		alertMessage(resources_Warning, response.responseText, resources_Ok);
	}

	);
}
function reloadContentType() {
	
	CallWebMethodSync("DMSC?s_cmd=reloadcontenttype", '', function(retVal) {
		window.parent.alertMessage(resources_Success,
				"${tr.Refresh}", resources_Ok);

	}, function(response) {

		alertMessage(resources_Warning, response.responseText, resources_Ok);
	}

	);
}
function reloadMenus() {
	
	CallWebMethodSync("DMSC?s_cmd=reloadmenus", '', function(retVal) {
		window.parent.alertMessage(resources_Success,
				"${tr.Refresh}", resources_Ok);

	}, function(response) {

		alertMessage(resources_Warning, response.responseText, resources_Ok);
	}

	);
}


function reloadAllStaticData() {
	
	CallWebMethodSync("DMSC?s_cmd=reloadaddstaticdata", '', function(retVal) {
		window.parent.alertMessage(resources_Success,
				"${tr.Refresh}", resources_Ok);

	}, function(response) {

		alertMessage(resources_Warning, response.responseText, resources_Ok);
	}

	);
}
function openCreateContentType() {
	var url = "apps/dms/templates/ContentTypes/ManageContentTypesGrid.html"
	//var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.ContentTypes}', false,function(){/* close handler*/},true);
}
function openCreateAttachmentType() {
	var url = "apps/dms/templates/ContentTypes/ManageAttachmentTypesGrid.html"
		//var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D";
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.AttachmentTypes}', false,function(){/* close handler*/},true);
}
function openPermissionLevels() {
	var url = "apps/dms/templates/Permissions/PermissionLevelsGrid.html"
		//var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D";
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.ContentTypes}', false,function(){/* close handler*/},true);
}

function openFilingPlan() {
	 //var url = "apps/dms/templates/FilingPlan/FilingPlan.html&UseFM=yes";
	 //HDSUtilities?HDSDBName=DMS&HDSService=HDSRules&Command=ListObjRule&Template=/apps/hds/prf/templates/IndexRules.htm&ServiceName=HDS&UseFM=yes
//	 var url = "HDSUtilities?HDSDBName=DMS&HDSService=HDSRules&Command=ListObjRule&Template=/apps/hds/prf/templates/IndexRules.htm&ServiceName=HDS&UseFM=yes&ShowPage=dummy";
	 var url = "HDSUtilities?HDSDBName=DMS&HDSService=HDSRules&Command=ListObjRule&Template=/apps/dms/templates/Rule/IndexRules.htm&ServiceName=HDS&UseFM=yes&ShowPage=dummy";
	 window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '850', '500', "${tr.FilingPlan}",false,function(){},false);
}
function uplodSeprator() {
	var url = "apps/dms/templates/Upload/SeparatoUpload.html&UseFM=yes";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '500', "${tr.separatorimage}",false,function(){},true);
}

function openAuditTrailReport(){
	var url = "apps/dms/templates/AuditTrail/AuditTrailReport.html&UseFM=yes"
		//var url = "apps/dms/templates/ContentTypes/ContentTypeForm.html&UseFM=yes&type=D";
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.AuditTrailReport}', false,function(){/* close handler*/},false);	
}

function openMigrationForm()
{
	parent.CreateTab("Start migration", 
			'StartMigration', 
			'apps/dmig/templates/dmsmig.html', 
			false,
			null,
			null,true,false,false,false);
}


