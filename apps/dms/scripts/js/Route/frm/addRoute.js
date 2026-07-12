

function SaveRoute()
{
	debugger;
	$("#PURPOSE_NAME").val($("#PURPOSE").text());
	$("#ROUTE_COMMENTS").val("#8226; "+$("#ROUTE_COMMENTS").val());
	//
	//sendAndInsert();
/*	sendAndModify();
	$("#ROUTE_TRACK").val($("#DKEY").val());*/
	sendAndConfirmOK();
}
function getQuerystring(key, default_) {
    if (default_ == null) default_ = "";
    key = key.replace(/[\[]/, "\\\[").replace(/[\]]/, "\\\]");
    var regex = new RegExp("[\\?&]" + key + "=([^&#]*)");
    var qs = regex.exec(window.location.href);
    if (qs == null)
        return default_;
    else
        return qs[1];
}

function CallWebMethod(url, data, onSuccess, onError) {
	debugger;
	$.ajax({
		type : "POST",
		url : url,
		data : data,
		dataType : "json",
		success : onSuccess,
		error : onError
	});
}
$(document).ready(function() {
	//
/*	ShowPage?Template=apps/dms/templates/records/frmInsert.htm&UseFM=yes&DBName=dPortal&TableName=DMSROUTE&&
			FileRef=getdocs:///DocMapCSDOCS.dPortal/1969&
				DOCNAME=undefined&USER=admin&
				DOCID=DMSHREQ%%171
				&parentRouteId=0&
				JSADDON=apps/dms/scripts/addons/addRoute/addRoute.js*/
	var DOCID=getQuerystring("DOCID","" );
	var TABLENAME=getQuerystring("TableName","" );
	var STATUS="NEW";
	var FileRef=getQuerystring("FileRef","");
	var DOCNAME=getQuerystring("DOCNAME","");
	var CheckoutUser=getQuerystring("USER","");
	$("#DOC_ID").val(DOCID);
	$("#TABLE_NAME").val(TABLENAME);
	$("#DOC_URI").val(FileRef);
	$("#ROUTE_FROM").val(CheckoutUser);
	$("#ROUTE_PARENT_ID").val(getQuerystring("parentRouteId","0"));
	$("#ROUTE_TRACK").val(getQuerystring("RouteTrack","0"));
	$("#STATUS").val(STATUS);
/*						$("#fieldsTable_R1").find('td[id*="DOC_ID"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="TABLE_NAME"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="DOC_URI"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="ROUTE_FROM"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="ROUTE_PARENT_ID"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="STATUS"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="PURPOSE_NAME"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="ROUTE_TRACK"]').closest("tr").hide();*/
			
					});


/*
$(document).ready(function() {
	
	//
	ShowPage?Template=apps/dms/templates/records/frmInsert.htm&UseFM=yes&DBName=dPortal&TableName=DMSROUTE&&
			FileRef=getdocs:///DocMapCSDOCS.dPortal/1969&
				DOCNAME=undefined&USER=admin&
				DOCID=DMSHREQ%%171
				&parentRouteId=0&
				JSADDON=apps/dms/scripts/addons/addRoute/addRoute.js
	var DOCID=getQuerystring("DOCID","" ).split("%%")[1];
	var TABLENAME=getQuerystring("DOCID","" ).split("%%")[0];
	var STATUS="NEW";
	var FileRef=getQuerystring("FileRef","");
	var DOCNAME=getQuerystring("DOCNAME","");
	var CheckoutUser=getQuerystring("USER","");
	$("#DOC_ID").val(DOCID);
	$("#TABLE_NAME").val(TABLENAME);
	$("#DOC_URI").val(FileRef);
	$("#ROUTE_FROM").val(CheckoutUser);
	$("#ROUTE_PARENT_ID").val(getQuerystring("parentRouteId","0"));
	$("#ROUTE_TRACK").val(getQuerystring("RouteTrack","0"));
	$("#STATUS").val(STATUS);
						$("#fieldsTable_R1").find('td[id*="DOC_ID"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="TABLE_NAME"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="DOC_URI"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="ROUTE_FROM"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="ROUTE_PARENT_ID"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="STATUS"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="PURPOSE_NAME"]').closest("tr").hide();
						$("#fieldsTable_R1").find('td[id*="ROUTE_TRACK"]').closest("tr").hide();
			
					});*/