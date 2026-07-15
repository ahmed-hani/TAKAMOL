var calendarType = 'gregorian';
var isUserCanConfigure = "1";
window.alert = function () {};
$(document).ready(function ()
{
	console.log(getQuerystring("itemType", ""));
	//	$("#DialogDiv",parent.document).parent().css("display", "block");
	//window.parent.hideLoading();
	//
	$("#AuditTrailManagement").tabs();
	var iframeAuditConfiguration = document.getElementById("ifr_AuditConfiguration");
	var iframeAuditTrail = document.getElementById("ifr_AuditTrail");
	if (isUserCanConfigure == "1")
	{
		//iframeAuditConfiguration.src = siteUrl + "apps/dms/files/AuditTrail/AuditTrailConfiguration.html&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "")+"&UseFM=yes&itemURI=" + getQuerystring("itemURI", "");
		//alert(j2eServerGetRecord + "AuditTrail/AuditTrailConfiguration.html&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "")+"&OBJID="+getQuerystring("OBJID", "")+"&UseFM=yes&itemURI=" + getQuerystring("itemURI", ""));
		iframeAuditConfiguration.src = j2eServerGetRecord + "AuditTrail/AuditTrailConfiguration.html&DBName=${DBName}&CSRFId=${CSRFId}&UseFM=yes&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "") + "&OBJID=" + getQuerystring("OBJID", "0") + "&UseFM=yes&itemURI=" + getQuerystring("itemURI", "") + "&tblName=" + getQuerystring("tblName", "");
		$("#AuditTrailManagement").tabs("option", "active", 1);
	}
	else
	{
		$("#manageConfig").hide();
		//$("#AuditTrailManagement").tabs("option", "active", 1);
		iframeAuditTrail.src = j2eServerIframe + "AuditTrail/AuditTrailTracking.html&DBName=${DBName}&CSRFId=${CSRFId}&UseFM=yes&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "") + "&itemURI=" + getQuerystring("itemURI", "") + "&tblName=" + getQuerystring("tblName", "");
	}
});

function ShowAuditTrail()
{
	var iframeAuditTrail = document.getElementById("ifr_AuditTrail");
	iframeAuditTrail.src = j2eServerIframe + "AuditTrail/AuditTrailTracking.html&DBName=${DBName}&CSRFId=${CSRFId}&UseFM=yes&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "") + "&itemURI=" + getQuerystring("itemURI", "") + "&tblName=" + getQuerystring("tblName", "");
	//iframeAuditTrail.src = siteUrl + "apps/dms/files/AuditTrail/AuditTrailTracking.html&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "");
}

function ShowConfigAuditTrail()
{
	var iframeAuditConfiguration = document.getElementById("ifr_AuditConfiguration");
	iframeAuditConfiguration.src = siteUrl + "apps/dms/templates/AuditTrail/AuditTrailConfiguration.html&DBName=${DBName}&CSRFId=${CSRFId}&UseFM=yes&itemId=" + getQuerystring("itemId", "") + "&itemType=" + getQuerystring("itemType", "") + "&OBJID=" + getQuerystring("OBJID", "0") + "&UseFM=yes&itemURI=" + getQuerystring("itemURI", "") + "&tblName=" + getQuerystring("tblName", "");
}
