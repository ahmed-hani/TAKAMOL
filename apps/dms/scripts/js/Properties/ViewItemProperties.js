$(document).ready(function ()
{
	loadMenuToolbar();
	window.parent.parent.$("#DialogIframe").show();
	LoadViewProperties();
	var frmthumbnailsFrame;

	if (getQuerystring("fileRef") == "" || getQuerystring("fileRef") == null  ) 
		frmthumbnailsFrame = "ShowPage?UseFM=yes&Template=Templates/blank.htm";
	else 
//		frmthumbnailsFrame = "GetDMSRecords?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + getQuerystring("fileRef")+"&ItemGuidHiddenField="+getQuerystring("hdsListRecord")+"&fromDMS=true"+"&DmsHdsDkey="+getQuerystring("hdsListRecord");
//		frmthumbnailsFrame = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+getQuerystring("fileRef")+"'&UserToken=${se.usercode}&Language=ar&documentMode='Created'"
		frmthumbnailsFrame = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId='"+getQuerystring("fileRef")+"'&UserToken=${se.usercode}&Language=ar&viewMode=false&documentMode=Created"
		+ "&nodeId=" + getQuerystring("NODEID", "");
	
	$("#viewerFrame").attr('src', frmthumbnailsFrame);
	$("#viewerDiv").css("height", "100%");
	
});

function LoadViewProperties()
{	
	debugger;
		var url = "GetDMSRecords?Template=apps/dms/templates/Properties/NewItemProperties.html&CSRFId=${CSRFId}&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="+getQuerystring("choosenContent", "")
		+"&DocumentTitleLabel="+getQuerystring("DocumentTitleLabel", "")
    	+"&icon="+getQuerystring("icon", "")+"&DocumentInfosLabel="+getQuerystring("DocumentInfosLabel", "")
    	+"&CreatedBy="+getQuerystring("CreatedBy", "")
    	+"&CreatedOn="+getQuerystring("CreatedOn", "")
    	+"&LastModifiedBy="+getQuerystring("LastModifiedBy", "")
    	+"&LastModifiedOn="+getQuerystring("LastModifiedOn", "")
    	+"&CheckedOutLabel="+getQuerystring("CheckedOutLabel", "")
    	+"&NODEID="+getQuerystring("NODEID", "")+"&Code="+getQuerystring("Code", "")
    	+"&hdsListRecord="+getQuerystring("hdsListRecord", "")+"&dblClick=true&UseFM=yes";
	
		$("#metadataFrame").attr('src', url);
		$("#metadataFrame").show();
		$("#attachmentsFrame").hide();		
		$("#li_Properties").addClass("active");
		$("#li_Attachs").removeClass("active");
		//$("#li_Discussions").removeClass("active");
}

function loadAttachments()
{
	var url = "GetDMSRecords?Template=apps/dms/templates/Properties/Attachments.html&CSRFId=${CSRFId}&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="+getQuerystring("choosenContent", "")
	+"&DocumentTitleLabel="+getQuerystring("DocumentTitleLabel", "")
	+"&icon="+getQuerystring("icon", "")+"&DocumentInfosLabel="+getQuerystring("DocumentInfosLabel", "")
	+"&CreatedBy="+getQuerystring("CreatedBy", "")
	+"&CreatedOn="+getQuerystring("CreatedOn", "")
	+"&LastModifiedBy="+getQuerystring("LastModifiedBy", "")
	+"&LastModifiedOn="+getQuerystring("LastModifiedOn", "")
	+"&CheckedOutLabel="+getQuerystring("CheckedOutLabel", "")
	+"&NODEID="+getQuerystring("NODEID", "")+"&Code="+getQuerystring("Code", "")
	+"&hdsListRecord="+getQuerystring("hdsListRecord", "")+"&dblClick=true&UseFM=yes";

	$("#attachmentsFrame").attr('src', url);
	$("#attachmentsFrame").show();
	$("#metadataFrame").hide();		
	$("#li_Properties").addClass("active");
	$("#li_Attachs").removeClass("active");	
}

function EditProperties(){
	var url = "apps/dms/templates/Properties/NewItemProperties.html&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
    	+getQuerystring("choosenContent", "")
    	+"&DocumentTitleLabel="+getQuerystring("DocumentTitleLabel", "")
    	+"&icon="+getQuerystring("icon", "")
    	+"&DocumentInfosLabel="+getQuerystring("DocumentInfosLabel", "")
    	+"&CreatedBy="+getQuerystring("CreatedBy", "")
    	+"&CreatedOn="+getQuerystring("CreatedOn", "")
    	+"&LastModifiedBy="+getQuerystring("LastModifiedBy", "")
    	+"&LastModifiedOn="+getQuerystring("LastModifiedOn", "")
    	+"&CheckedOutLabel="+getQuerystring("CheckedOutLabel", "")
    	+"&NODEID="+getQuerystring("NODEID", "")
    	+"&Code="+getQuerystring("Code", "")
    	+"&hdsListRecord="+getQuerystring("hdsListRecord", "")+"&dblClick=true&LockedDoc=true";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.EditProperties}', false,function(){/* close handler*/},true);
}

function CancelDialog() {
		window.parent.CloseDialog(0);
}

function loadMenuToolbar(){
	var menus = parent.menusObj? parent.menusObj.WORKSPACE_PROPETIES_TOOLBAR:[];
	if(menus.length==0){
		$("#ToolBarDiv").hide();
	}else{
		for(var i=0; i<menus.length; i++){
			$("#ToolBarDiv").append("<li id='"+menus[i].NAME+"' onclick='"+menus[i].JSBLOC+"'"
				+" class='dialog-input-button'><a>"
				+"<i class='mainGridMenuIcons icon fa fa-lg' title="+menus[i].CAPTION
				+" style='background-image: url(&quot;apps/dms/scripts/css/images/"+menus[i].ICON+"&quot;);'></i> "+menus[i].CAPTION+"</a></li>");
		}
	}
}