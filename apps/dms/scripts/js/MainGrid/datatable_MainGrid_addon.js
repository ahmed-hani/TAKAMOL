	// dataAjaxUrl : the Url requesting the data from server ( build the requested info in queryString
// and parsed as freeMarker
var dataAjaxUrl =  "DMSC?Count=yes&lang=EN&folderId="+getQuerystring("folderId")+"&s_cmd=getdatatablerecords";
var paramInBody = "";

if(getQuerystring("isrecent") == 'true')
{
	var orderable = true;
}
else
{
	var orderable = false;
}

dataAjaxUrl += "&showLinks="+getQuerystring("showLinks");

if (getQuerystring("containsSearch") == "true") {
	if(getQuerystring("searchConditions") == "" || getQuerystring("searchConditions") == " "){
		dataAjaxUrl += "&containsSearch=true&searchConditions=";//+parent.queryToSend;
		paramInBody = parent.queryToSend;
	}
	else{
		dataAjaxUrl += "&containsSearch=true&searchConditions=";//+getQuerystring("searchConditions");
		paramInBody = getQuerystring("searchConditions");
	}
	dataAjaxUrl += "&searchContentTypeTable="+getQuerystring("searchContentTypeTable");
	dataAjaxUrl += "&searchContentTypeId="+getQuerystring("searchContentTypeId");

}
var contextMenuItems;
if (getQuerystring("isrecent") == "true") {
	dataAjaxUrl += "&isrecent="+getQuerystring("isrecent");
}
if(getQuerystring("HDSAuditFilter")){
	dataAjaxUrl += "&HDSAuditFilter="+getQuerystring("HDSAuditFilter");
}


//dom data for rendering datatable components (In Datatable => dom)
// var domData = 'C<"clear">BRZfrtpli';
var domData = 'C<"clear">Bfrtpli';

// buttons objects array  (In Datatable => buttons)
var buttonsArray = ['copy', 'csv', 'excel', 'pdf', 'print'];

// on datatable Complete (In Datatable => fnInitComplete )
var fnComplete = function ()
{
	
	$("#datatableHead").css("opacity","1");
	$("#DataTable_wrapper").append(
			"<div class=\"buttonDiv\">"
			+"<a class=\"RefreshButton\"><span></span></a>"
			+"<a class=\"ExcelButton\"><span></span></a>"
			+"<a class=\"PdfButton\"><span></span></a>"
			+"<a class=\"PrintButton\"><span></span></a>"
			+"<a class=\"GirdLayoutButton\"><span></span></a>"
			+"</div>");
	var parentWidth = $(".buttonDiv").parent().parent().width() * 0.125;
	if ("${se.language1}" == "AR") {
		$(".buttonDiv").css("margin-right", parentWidth + "px");
	} else {
		$(".buttonDiv").css("margin-left", parentWidth + "px");
	}
	$(".ExcelButton").prop("title","${tr.ExportToExcel}" );
	$(".PdfButton").prop("title","${tr.ExportToPDF}" );
	$(".RefreshButton").prop("title", "${tr.Refresh}");
	$(".PrintButton").prop("title", "${tr.Print}");
	$(".RefreshButton").click(function() {
		Refresh_Click();
		return false;
	});
	$(".PrintButton").click(function() {
		printButton_Grid();
		return false;
	});
	$(".ExcelButton").click(function() {
		excelButton_Grid();
		return false;
	});
	$(".PdfButton").click(function() {
		pdfButton_Grid();
		return false;
	});
	
	  parent.$('#searchfield').keypress(function (e) {
	    	
    	  if (e.which == 13) {
    		  table.search( this.value ).draw();
    	    return false;    
    	  }
    	});
	  
	  
		if (window.parent.sessionStorage.dmsGridSelect) {
			if (window.parent.sessionStorage.dmsHdsItem) {
				parent.$("#searchfield").css("color", "transparent");
				parent.$("#searchfield").val("KEY::"+window.parent.sessionStorage.dmsHdsItem);
				window.parent.sessionStorage.removeItem("dmsGridSelect");
				window.parent.sessionStorage.removeItem("dmsHdsItem");
				var e = jQuery.Event("keypress");
				e.which = 13; //choose the one you want
				e.keyCode = 13;
				setTimeout(function(){ 
					parent.$("#searchfield").trigger(e);
				}, 100);
				 
				
				/*$(table.row("#" + window.parent.sessionStorage.dmsHdsItem).node()).find( ":checkbox" ).each(function(){    
					$(this).attr('checked', true);

				});

				$(table.row("#" + window.parent.sessionStorage.dmsHdsItem).node()).addClass('selected');*/
//				window.parent.sessionStorage.dmsGridSelect = undefined;
//				window.parent.sessionStorage.dmsHdsItem = undefined;
				
				
			}
		}
};


//custom variables
var type = "";
var colWidth = "";
var specificMenu;
var j2eServerHtml = "apps/dms/templates/";
var iconsList = {
		"accdt": "icaccdb.png",
		"accdc": "icaccdb.png",
		"accde": "icaccde.gif",
		"accdr": "icaccde.gif",
		"asax": "icasax.gif",
		"ascx": "icascx.gif",
		"asmx": "icasmx.gif",
		"asp": "ichtm.gif",
		"aspx": "ichtm.gif",
		"bmp": "icbmp.gif",
		"cat": "iccat.gif",
		"chm": "icchm.gif",
		"cmp": "ProjectManageDeliverables.16x16x32.png",
		"config": "icconfig.gif",
		"css": "iccss.gif",
		"db": "icdb.gif",
		"dib": "icdib.gif",
		"disc": "icdisc.gif",
		"doc": "icdoc.png",
		"docm": "icdocm.png",
		"docx": "icdocx.png",
		"dot": "icdot.png",
		"dotm": "icdotm.png",
		"dotx": "ICDOTX.PNG",
		"dvd": "icdvd.gif",
		"dwp": "icdwp.gif",
		"dwt": "icdwt.gif",
		"eml": "iceml.gif",
		"est": "icest.gif",
		"fwp": "icfwp.gif",
		"gif": "icgif.gif",
		"hdp": "ichdp.gif",
		"hlp": "ichlp.gif",
		"hta": "lg_ichtml.png",
		"htm": "lg_ichtml.png",
		"html": "lg_ichtml.png",
		"htt": "ichtt.gif",
		"inf": "icinf.gif",
		"ini": "icini.gif",
		"jfif": "icjfif.gif",
		"jpe": "icjpe.gif",
		"jpeg": "icjpeg.gif",
		"jpg": "icjpg.gif",
		"js": "icjs.gif",
		"jse": "icjse.gif",
		"log": "iclog.gif",
		"master": "icmaster.gif",
		"mht": "icmht.gif",
		"mhtml": "lg_ichtml.png",
		"mpd": "icmpd.png",
		"mpp": "icmpp.png",
		"mps": "icmps.gif",
		"mpt": "icmpt.png",
		"mpw": "icmpw.gif",
		"mpx": "icmpx.gif",
		"msg": "icmsg.png",
		"msi": "icmsi.gif",
		"msp": "icmsp.gif",
		"ocx": "icocx.gif",
		"odc": "icodc.gif",
		"odp": "icodp.png",
		"odt": "icodt.png",
		"ods": "icods.png",
		"one": "icone.png",
		"onepkg": "iconp.png",
		"onetoc2": "icont.png",
		"pdf": "icpdf.png",
		"png": "icpng.gif",
		"pot": "icpot.png",
		"potm": "icpotm.png",
		"potx": "icpotx.png",
		"ppa": "icppa.png",
		"ppam": "icppam.png",
		"ppt": "icppt.png",
		"pptm": "icpptm.png",
		"pptx": "icpptx.png",
		"pps": "icpps.png",
		"ppsdc": "icppsdc.png",
		"ppsm": "icppsm.png",
		"ppsx": "icppsx.png",
		"psp": "icpsp.gif",
		"psd": "icbmp.gif",
		"ptm": "icptm.gif",
		"ptt": "icptt.gif",
		"pub": "icpub.png",
		"rdl": "doc_sp16.gif",
		"rsapplication": "newreport_sp.gif",
		"rsc": "component_sp16.gif",
		"rsd": "dataset_sp16.gif",
		"rsds": "datasource.gif",
		"rtf": "icrtf.gif",
		"smdl": "model_sp16.gif",
		"stp": "icstp.gif",
		"stt": "icstt.gif",
		"thmx": "icthmx.gif",
		"tif": "ictif.gif",
		"tiff": "ictiff.gif",
		"txt": "ictxt.gif",
		"vbe": "icvbe.gif",
		"vbs": "icvbs.gif",
		"vdw": "icvdw.gif",
		"vdx": "icvdx.gif",
		"vsd": "icvsd.gif",
		"vsl": "icvsl.gif",
		"vss": "icvss.gif",
		"vst": "icvst.gif",
		"vsu": "icvsu.gif",
		"vsw": "icvsw.gif",
		"vsx": "icvsx.gif",
		"vtx": "icvtx.gif",
		"vsdx": "icvsdx.gif",
		"vsdm": "icvsdm.gif",
		"vssm": "icvssm.gif",
		"vssx": "icvssx.gif",
		"vstm": "icvstm.gif",
		"vstx": "icvstx.gif",
		"wdp": "ichdp.gif",
		"webpart": "icdwp.gif",
		"wm": "icwm.gif",
		"wma": "icwma.gif",
		"wmd": "icwmd.gif",
		"wmp": "icwmp.gif",
		"wms": "icwms.gif",
		"wmv": "icwmv.gif",
		"wmx": "icwmx.gif",
		"wmz": "icwmz.gif",
		"wsf": "icwsf.gif",
		"xla": "icxla.png",
		"xlam": "icxlam.png",
		"xls": "icxls.png",
		"xlsb": "icxlsb.png",
		"xlsm": "icxlsm.png",
		"xlsx": "icxlsx.png",
		"xlt": "icxlt.png",
		"xltb": "icxltx.gif",
		"xltm": "icxltm.png",
		"xltx": "icxltx.png",
		"xml": "icxml.gif",
		"xps": "icxps.gif",
		"xsd": "icxsd.gif",
		"xsl": "icxsl.gif",
		"xsn": "icxsn.png",
		"xslt": "icxslt.gif",
		"zip": "iczip.gif"
};


/*Menu Variables*/
var toolbarControls;
var menuItems;



$(document).ready(function ()
{
    //mhm
	parent.window.addEventListener("click", removeContextStyleFrame);
	parent.parent.window.addEventListener("click", removeContextStyleFrame);
});


//mhm
function removeContextStyleFrame(){
	$(".ui-helper-hidden").hide();
}


/*
 * 
 * ******************************************Custom Functions ***************************************************************/
function imgRenderer(DocIcon, checkoutUser, contentTypeId)
{
	if(DocIcon =='link')
	{
		return "<img class='fa fa-lg icon' src='apps/dms/scripts/css/images/LinksTabActive.svg'/>";
	}
	if (typeof (DocIcon) == "undefined" || DocIcon == "" || DocIcon == null)
	{
		var retVal = "<img class='fa fa-lg icon' src='" + j2eServerHtml + "Images/record.svg'/>";
		if (contentTypeId == "cabinet")
		{
			retVal = "<img src='" + j2eServerHtml + "css/images/ClosedMainFolder.svg'/>";
		}
	}
	else
	{
		var docIconsPaths = iconsList;
		var iconName = docIconsPaths[DocIcon];
		if (typeof (iconName) == "undefined")
		{
			// iconName = defaultIcon;
			iconName = "ICGEN.GIF";
		}
		var retVal = "<img class='fa fa-lg icon' src='" + j2eServerHtml + "Images/" + iconName.toLowerCase() + "'/>";
		if (typeof (checkoutUser) != "undefined" && checkoutUser != "" && checkoutUser!="${tr.EMPTY_FIELD}")
		{
			retVal += "<img class='fa fa-lg icon' src='" + j2eServerHtml + "Images/checkoutoverlay.gif' title='" + resources_FileCheckedoutBy + "${tr.By} (" + checkoutUser + ")' style='left:-7; width:9px; height:9px;bottom:-2px;/*position:relative;*/'>";
		}
	}
	return retVal;
}

function ExpandOrLocation(type, data)
{
	
	if (type == "searchFolders" || type == "savedsearchfolder")
	{
		return "<img title='${tr.GoToLocation}' class='fa fa-lg icon' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='OpenLocation_Click();' />";
	}
	if (type == "recent" || type == "search" || type == "savedsearch") 
		return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocation(\"" + data + "\");' />";
	
	else return "<img title='" + resources_ShowComment + "' class='fa fa-lg icon imgShowComment' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />"
}



function ExpandComments(obj) {
	
    //var rowItem = table.rows('.selected').data()[0];
    var tr = $(obj.parentElement.parentElement);
	//var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();
	// var row = $('#DataTableDiv')[0].contentWindow.table.row(tr);
   var row = table.row(tr);
    if (row.child.isShown()) {
        // This row is already open - close it
        row.child.hide();
        tr.children()[0].setAttribute("class", "CommentRow");
        tr.children()[2].children['1'].src = "apps/dms/scripts/css/images/toggle_plus.svg";
        tr.children()[2].children['1'].title = resources_ShowComment;
    }
    else {
    	
        // Open this row
    	
    	var translatedFiledsMAP = table.ajax.json().TranslatedFields;
    	var rowData = row.data();
    	
    	var newtr,tdField,tdValue;
    	var thumbDiv = document.createElement("div");
    	var leftDiv = document.createElement("div");
    	var rightDiv = document.createElement("div");
    	
    	var tableExpand = document.createElement("table");
    	var tableBody = document.createElement("tbody");
    	var tableExpand2 = document.createElement("table");
    	var tableBody2 = document.createElement("tbody");
    	var bullet = document.createElement("i");
        bullet.className += "icon-bullet";
    	var toggle=true;
    	
    	//var expandArray = JSON.parse(rowData.Expand);
    //	for (var int = 0; int < expandArray.length; int++) {
    		
		   for ( var key in rowData) {
			if (detailsFields.length > 0) {
				if (detailsFields.contains(key)) {

					newtr = document.createElement("tr");

					tdField = document.createElement("td");
					tdValue = document.createElement("td");

					// tdField.appendChild(bullet);
					// tdField.innerHTML="<i
					// class='icon-bullet'></i>"+expandArray[int].Field;
					// tdValue.innerHTML=expandArray[int].value;

					tdField.innerHTML = "<i class='icon-bullet'></i> "
							+ translatedFiledsMAP[key];
					tdValue.innerHTML = rowData[key];

					newtr.appendChild(tdField);
					newtr.appendChild(tdValue);

					if (toggle) {
						tableBody.appendChild(newtr);
						toggle = false;
					} else {
						tableBody2.appendChild(newtr);
						toggle = true;
					}

				}

			}

		}  	


    	tableExpand.appendChild(tableBody);
    	tableExpand2.appendChild(tableBody2);
    	leftDiv.appendChild(tableExpand);
    	rightDiv.appendChild(tableExpand2);
    	thumbDiv.innerHTML= "<img id='thumbDoc"+row[0][0]+"' src='temp/admingetdocs----DocMapCSDOCS.dPortal-595/mainview/3_1.png' style=' border: 1px; border-style: solid;border-color: #00AE8D; float: left ;margin: 15px; height: 110px; width: 100px;'/>";
    	thumbDiv.innerHTML+= "<img id='popupImage"+row[0][0]+"' src='temp/admingetdocs----DocMapCSDOCS.dPortal-595/mainview/3_1.png' style=' display:none; width :300px; height:340px ;border: 1px; border-style: solid;border-color: #00AE8D;'/>";
    	leftDiv.className += "DetailsSection";
    	rightDiv.className += "DetailsSection MoreDetails";
    	row.child("<div class='DetailsSectionParent'>"+ thumbDiv.innerHTML + leftDiv.outerHTML +  rightDiv.outerHTML + "</div>").show();
       /* row.child("<div  class='dublinBoxfirst'> <ul><li><label class='headExpand'>${tr.FileLeafRef}: </label>"+rowData.FileLeafRef+"</li><li><label class='headExpand'>${tr.Created}: </label>"+rowData.Created+"</li><li><label class='headExpand' >${tr.E xtension}:</label>"+rowData.Icon+"</li></ul></div>"
        			+"<div  class='dublinBox'><ul><li><label class='headExpand'>${tr.CheckoutUser}:</label>"+rowData.CheckoutUser+"</li><li><label class='headExpand' >${tr.PathFromRoot}:</label> "+rowData.PathFromRoot+"</li><li><label class='headExpand' >${tr.FileSize}:</label> "+rowData.FileSize+"</li></ul></div>"
        			+"<div  class='dublinBox'><ul><li><label class='headExpand'>${tr.Version}: </label>"+rowData.Version+"</li><li></li><li></li></ul></div>").show();
      */  tr.children()[0].setAttribute("class", "CommentRow");
        tr.children()[2].children['1'].src = "apps/dms/scripts/css/images/toggle_minus.svg";
        tr.children()[2].children['1'].title = resources_HideComment;
        $(".DetailsSection").closest("tr").attr("style","background-color: rgb(256, 256, 256);");
        $("#thumbDoc"+row[0][0]).hover(function() {
		    $(document).mousemove(function(event) {
		    	
		        $("#popupImage"+row[0][0]).css({"z-index":"999999 !important","position":"fixed","left":event.clientX + 3 ,"top":event.clientY-150}).show();   
		        $('#thumbDoc'+row[0][0]).css('cursor', 'none');
		    });    
		});

		//end movement with click on the div.
		$("#thumbDoc"+row[0][0]).mouseleave("click",function(){
		    $(document).unbind("mousemove");
		    $("#popupImage"+row[0][0]).hide();
		    $('#thumbDoc'+row[0][0]).css('cursor', '');
		});
    }
}

/*$("#DataTable_wrapper").append("<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>" +
		"<a class=\"RefreshButton\"><span></span></a>" +
		"<a class=\"PrintButton\"><span></span></a></div>");*/

/*function imgRenderer(imageUrl) {
    return "<img src='" + imageUrl + "'/>";
}
*/
function convertBytesToKb(bytes) {
    return parseFloat(bytes) / 1000;
}

function Refresh_Click()
{
	table.ajax.reload();
}
function PrintButton_Grid() {
    $($(".buttons-print")[0]).click();
}

function pdfButton_Grid() {
    $($(".buttons-pdf")[0]).click();
}
function copyButton_Grid() {
    $($(".buttons-copy")[0]).click();
}
function excelButton_Grid() {
    $($(".buttons-excel")[0]).click();
}
function csvButton_Grid() {
    $($(".buttons-csv")[0]).click();
}

function excelButton_Grid() {
	    var keyslist = [];
		var rowItem = parent.document.getElementById('DataTableDiv').contentWindow.table.rows('.selected').data();
		for (var i = 0; i < rowItem.length; i++) {

			keyslist.push(rowItem[i]['HDT_OBJ_DKEY']);
		}
		var keys=keyslist.toString();
	    if(keys==""){
//	    	alert("${tr.YouMustSelectAtLeastOneRecord}");
	    	window.parent.alertMessage("${tr.Warning}", "${tr.SelectOneRow}", "${tr.Ok}")
	    }else{
	      var formXLS = document.forms.sendXLS;
	      // workaround IE9, formXLS is not the form element, have to get the item()
	      if (!formXLS.tagName) {
	          formXLS = formXLS.item();
	      }
	      formXLS.action= "GetRecords?DisplayMode=DisplayCode&Template=Records/idents.xls";
	      formXLS.Keys.value=keys;
	      formXLS.DBName.value=rowItem[0]['HDT_OBJ_DBNAME'];
	      formXLS.TableName.value=rowItem[0]['TableName'];

		  var fields = '';
		    for(var i =0; i<document.getElementById('datatableHead').rows[0].cells.length; i++){
		    	var filedName = document.getElementById('datatableHead').rows[0].cells[i].getAttribute('dbfield');
		    	if(filedName  && filedName.indexOf('HDT_')!=0 && filedName.indexOf('preivewIconGridEye')!=0 && filedName.indexOf('icons')!=0){
		    		if(fields == '')
		    			fields = filedName;
		    		else
		    			fields = fields+","+filedName;
		    	}
		  }
	    
	      formXLS.FieldList.value=  fields;
	      formXLS.Indicator.value= "FieldList";
	      formXLS.submit();
	    }
	}

function pdfButton_Grid() {
	var keyslist = [];
	var rowItem = parent.document.getElementById('DataTableDiv').contentWindow.table.rows('.selected').data();
	for (var i = 0; i < rowItem.length; i++) {
		
		keyslist.push(rowItem[i]['HDT_OBJ_DKEY']);
	}
	var keys=keyslist.toString();
	if(keys==""){
//		alert("${tr.YouMustSelectAtLeastOneRecord}");
		window.parent.alertMessage("${tr.Warning}", "${tr.SelectOneRow}", "${tr.Ok}")
	}
	else
	{
		var url = "GetRecords?Template=apps/dms/templates/Reports/GridReport.htm&Action=MergeFromRecord&DBName=DMS" +
				"&TableName="+ rowItem[0]['TableName'] + "&Keys="+keys + "&mode=PDF"; 
		window.parent.parent.OpenDialog("DialogIframe","DialogDiv",url,"1200","500", "${tr.ExportToPDF}", false, function (){},true);		
	}
}

function printButton_Grid(){
	var keyslist = [];
	var rowItem = parent.document.getElementById('DataTableDiv').contentWindow.table.rows('.selected').data();
	for (var i = 0; i < rowItem.length; i++) {
		keyslist.push(rowItem[i]['HDT_OBJ_DKEY']);
	}
	var keys=keyslist.toString();
	if(keys==""){
		window.parent.alertMessage("${tr.Warning}", "${tr.SelectOneRow}", "${tr.Ok}")
	}
	else
	{
		var url = "GetRecords?Template=apps/dms/templates/Reports/GridReport.htm&Action=MergeFromRecord&DBName=DMS" +
				"&TableName="+ rowItem[0]['TableName'] + "&Keys="+keys + "&mode=Print"; 
		window.parent.parent.OpenDialog("DialogIframe","DialogDiv",url,"1200","500", "${tr.Print}", false, function (){},true);		
	}
}

var createdRowFunction = function (row, data, index)
{
	var listPermission;
		$(row).dblclick(function() {
			var rowItem = table.row(".selected").data();
			if(rowItem.TYPE == 'document')
			{
				var viewerUrl ;
				
				
				if(rowItem.URIGETDOCS =="" || rowItem.URIGETDOCS==null){
			
					var data = {
						"itemId":rowItem["HDT_DKEY"],
						"s_cmd": "geturlrecord"
					};
	
					CallWebMethod(j2eServerConnector, data, function (retVal)
					{
						if (retVal.URIGETDOCS != undefined)
						{
							
							viewerUrl = rowItem.URIGETDOCS;
							var itemPropertiesUrL = "apps/dms/templates/Properties/ViewItemProperties.html&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
						    	+rowItem.ContentTypeId+"&DocumentTitleLabel="+rowItem.DocumentInfosLabel
						    	+"&icon="+rowItem["DocIcon"]+"&DocumentInfosLabel="+rowItem["HDT_DATECREAT"]
								+"&CreatedBy="+rowItem["HDT_USERCREAT"]
								+"&CreatedOn="+rowItem["HDT_DATECREAT"]
								+"&LastModifiedBy="+""
								+"&LastModifiedOn="+rowItem["HDT_DATEMODIF"]
								+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="
						    	+getQuerystring("folderId", "")+"&Code="
						    	+rowItem["HDT_OBJ_DKEY"]+"&hdsListRecord="
						    	+rowItem["HDT_DKEY"]+"&fileRef="+retVal.URIGETDOCS+"&CSRFId=${CSRFId}&UseFM=yes";
							itemPropertiesUrL += "&RecordPermissionId="+rowItem['RECORD_PERMISSION_DKEY'];
							window.parent.parent.OpenDialog('DialogIframe', 'DialogDiv',itemPropertiesUrL, '1100', '700', "${tr.ViewDoc}", false, function ()
							{
							},true);
							
						
						}
						else
						{
							alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
						}
					}, function (retVal)
					{
						alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
					});
					
				}	
			    
					
			}
			else
			{
				/*var itemPropertiesUrL = "apps/dms/templates/Properties/ViewRecordWorkSpace.html&DBName=DMS&TableName="+rowItem.TableName+"&choosenContent="
			    	+rowItem.contentTypeId+"&DocumentTitleLabel="+rowItem.DocumentInfosLabel
			    	+"&icon="+rowItem["DocIcon"]+"&DocumentInfosLabel="+rowItem["HDT_DATECREAT"]
					+"&CreatedBy="+rowItem["HDT_USERCREAT"]
					+"&CreatedOn="+rowItem["HDT_DATECREAT"]
					+"&LastModifiedOn="+rowItem["HDT_DATEMODIF"]
					+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="
			    	+getQuerystring("folderId", "")+"&hdsListRecord="
			    	+rowItem["HDT_DKEY"]+"&fileRef="
			    	+"&Code="+rowItem["HDT_OBJ_DKEY"];*/
				var itemPropertiesUrL = "DMSC?CSRFId=${CSRFId}&s_cmd=workspacefilter&Template=apps/dms/templates/Properties/ViewRecordWorkSpace.html&DBName=DMS&TableName="+rowItem.TableName+"&choosenContent="
		    	+rowItem.contentTypeId+"&DocumentTitleLabel="+rowItem.DocumentInfosLabel
		    	+"&icon="+rowItem["DocIcon"]+"&DocumentInfosLabel="+rowItem["HDT_DATECREAT"]
				+"&CreatedBy="+rowItem["HDT_USERCREAT"]
				+"&CreatedOn="+rowItem["HDT_DATECREAT"]
				+"&LastModifiedOn="+rowItem["HDT_DATEMODIF"]
				+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="
		    	+getQuerystring("folderId", "")+"&hdsListRecord="
		    	+rowItem["HDT_DKEY"]+"&fileRef="
		    	+"&Code="+rowItem["HDT_OBJ_DKEY"]
				+"&ShowPage=dummy";
				itemPropertiesUrL += "&RecordPermissionId="+rowItem['RECORD_PERMISSION_DKEY'];
				window.parent.parent.OpenDialog('DialogIframe', 'DialogDiv',itemPropertiesUrL, '1400', '650', "${tr.ViewDoc}", false, function ()
				{
					window.parent.maximize = false;
					Refresh_Click();
				},false);
			}
			
		});
		if(getQuerystring("isrecent") != "true"){
			$(row).addClass("hasmenu");
			var menu = $(document).contextmenu({

////////////////////////////////////////////////////////////////////////////////////
///	mhm					MY ADDITIONS		
////////////////////////////////////////////////////////////////////////////////////
			//className: "limit-context-size",
			//$("<style type='text/css'> .limit-context-size { max-height: 300px; overflow-y: scroll; } </style>").appendTo("head");
			//.limit-context-size { max-height: 300px; overflow-y: scroll; }

			
			
			
			delegate: ".hasmenu",
			menu: parent.contextMenuItems,
			select: function (event, ui)
			{	
				parent.window[ui.cmd]();
				
			},
			
			beforeOpen: function (event, ui)
			{
				var rowData = table.row(".selected").data();
				var checkedOutUser = data['DCS_LOCKUSER'];
			/*	if(!rowData.FileRef)
					$(document).contextmenu("enableEntry", "ViewDocumentGrid", false);
				else
					$(document).contextmenu("enableEntry", "ViewDocumentGrid", true);
					*/
				if (checkedOutUser == undefined || checkedOutUser== null ||checkedOutUser =="EMPTY_FIELD" )
				{

					$(document).contextmenu("enableEntry", "CheckIn_Click", false);
					$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
					$(document).contextmenu("enableEntry", "CheckOut_Click", true);
					$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
					$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
					$(document).contextmenu("enableEntry", "Delete_Document", true);
				}
				else
				{
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////	mhm					MY ADDITIONS		
//					$(document).contextmenu.addClass("limit-context-size");					
					
				/*	if (checkedOutUser.indexOf("#") > -1)
					{
						checkedOutUser = checkedOutUser.split("#")[1];
					}*/
					if (checkedOutUser == '${se.usercode}')
					{
						$(document).contextmenu("enableEntry", "CheckIn_Click", true);
						$(document).contextmenu("enableEntry", "CheckOut_Click", false);
						$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
						
						
						$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
						$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
						$(document).contextmenu("enableEntry", "CutDocument_Click", true);
						$(document).contextmenu("enableEntry", "Delete_Document", true);
					}
					else
					{
						$(document).contextmenu("enableEntry", "CheckIn_Click", false);
						$(document).contextmenu("enableEntry", "CheckOut_Click", false);
						$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
						
						
						$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
						$(document).contextmenu("enableEntry", "CutDocument_Click", false);
						$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
						$(document).contextmenu("enableEntry", "Delete_Document", false);
					}
				}
			}
		});
	}
	else
	{

		$(row).addClass("hasCustomMenu");
	}
	
	
	
	var sigToolTip;
	if(data)
	{
		if(data.containsSignature == "true"){
			if(data.verifiedContent == "NO_SIGNATURE")
			{
				sigToolTip = "${tr.ContentSign} ${tr.NoSignature}</br>";
			}
			else
			{
				if(data.verifiedContent == "VERIFIED_FALSE")
					{
				
						sigToolTip = "${tr.ContentSign}<img class=\"fa fa-lg icon\" src=\"images/Records/img_notverified.png\" /></br>";
					}
				else if(data.verifiedContent ==  "VERIFIED_TRUE" )
					{
						sigToolTip = "${tr.ContentSign} <img class=\"fa fa-lg icon\" src=\"images/Records/img_verified.png\" /></br>";
					}
			}
			
			if(data.verifiedAttachment == "NO_SIGNATURE")
			{
				sigToolTip += "${tr.AttachmentSign} ${tr.NoSignature}</br>";
			}
			else
			{
				if(data.verifiedAttachment == "VERIFIED_FALSE")
					{
				
						sigToolTip += "${tr.AttachmentSign} <img class=\"fa fa-lg icon\" src=\"images/Records/img_notverified.png\" /></br>";
					}
				else if(data.verifiedAttachment ==  "VERIFIED_TRUE" )
					{
						sigToolTip += "${tr.AttachmentSign} <img class=\"fa fa-lg icon\" src=\"images/Records/img_verified.png\" /></br>";
					}
			}
			/*
			if(data.verifiedConnector == "NO_SIGNATURE")
			{
				sigToolTip += "${tr.ConnectorSign} ${tr.NoSignature}</br>";
			}
			else
			{
				if(data.verifiedConnector == "VERIFIED_FALSE")
					{
				
						sigToolTip += "${tr.ConnectorSign}<img class=\"fa fa-lg icon\" src=\"images/Records/img_notverified.png\" /></br>";
					}
				else if(data.verifiedConnector ==  "VERIFIED_TRUE" )
					{
						sigToolTip += "${tr.ConnectorSign} <img class=\"fa fa-lg icon\" src=\"images/Records/img_verified.png\" /></br>";
					}
			}
			
			if(data.verifiedHdsDataLst == "NO_SIGNATURE")
			{
				sigToolTip += "${tr.HdsDataLstSign} ${tr.NoSignature}";
			}
			else
			{
				if(data.verifiedHdsDataLst == "VERIFIED_FALSE")
					{
				
						sigToolTip += "${tr.HdsDataLstSign} <img class=\"fa fa-lg icon\" src=\"images/Records/img_notverified.png\" />";
					}
				else if(data.verifiedHdsDataLst ==  "VERIFIED_TRUE" )
					{
						sigToolTip += "${tr.HdsDataLstSign} <img class=\"fa fa-lg icon\" src=\"images/Records/img_verified.png\" />";
					}
			}
			*/
			
			var verifiedIcon ="";
			if( data.verifiedContent  ==  "VERIFIED_TRUE" && data.verifiedAttachment   ==  "VERIFIED_TRUE")
				verifiedIcon ="<img class='fa fa-lg icon signatureIcon' src='images/Records/img_verified.png' title='"+sigToolTip+"' />"; 
			else /*if(data.verifiedHdsDataLst ==  "VERIFIED_FALSE" || data.verifiedConnector  ==  "VERIFIED_FALSE" || data.verifiedContent  ==  "VERIFIED_FALSE" || data.verifiedAttachment   ==  "VERIFIED_FALSE")*/
				verifiedIcon ="<img class='fa fa-lg icon signatureIcon' src='images/Records/img_notverified.png' title='"+sigToolTip+"' />"; 
			
		}
		
	}
	if(verifiedIcon)
		$('td', row).eq(1).html(imgRenderer(data.DocIcon, data['DCS_LOCKUSER'])+verifiedIcon);
	else
		$('td', row).eq(1).html(imgRenderer(data.DocIcon, data['DCS_LOCKUSER']));
}


if(colCount>5)
	colWidth = "190";
// Column Definitions for datatables (In Datatable => columnDefs )
var pageLength=25;
var columnDefsArray =[
		 		

          {
			'targets' : 0,
			'searchable' : false,
			'width' : "40px",
			'orderable' : false,
			'className' : 'dt-body-center checkBoxWidth',

			'render' : function(data, type, full, meta) {
				
				var previewGo = ""
				if(getQuerystring("isrecent") == "true" || getQuerystring("issearch") == "true")
				{
					if(full.PATH_ID == undefined ||full.PATH_ID == null ||full.PATH_ID == ""  ){
						previewGo= "<img title='${tr.GoToLocation}' class='fa fa-lg icon' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocations(\""+full["HDT_NODE_ID"]+"\",\""+full["HDT_DKEY"]+"\");' />";

						}
					else{
						previewGo= "<img title='${tr.GoToLocation}' class='fa fa-lg icon' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocations(\""+full.PATH_ID+"\",\""+full["HDT_DKEY"]+"\");' />";
						
						}
				}
				return '<input type="checkbox">'+previewGo;
			}
		},
  		 {
 	 		'targets': 1,
 	 		'searchable': false,
 	 		'width' : "50px",
 	 		'orderable': false,
 	 		'className': 'dt-body-center checkBoxWidth',
 	 		
 	 		'render': function (data, type, full, meta)
 	 		{
 	 			
 	 			if(full["DocIcon"])
 					/*	return "<span style='display:none;'>" + full["ContentTypeId"] + "</span>";
 					else*/					
 						return "<span style='display:none;'>" + full["DocIcon"] + "</span>";
 	 			else
 	 				return "";
 	 			//return "<span style='display:none;'><i class='icon fa fa-lg GreyViewIcon GridIconLeft' ></i></span>";
 	 						
 	 		}
  		},
  		{
  			'targets': 2,
 	 		'searchable': false,
 	 		'width' : "50px",
 	 		'orderable': false,
 	 		'className': 'dt-body-center checkBoxWidth',
 	 		
 			"defaultContent" : "<img class='details-control ' src='apps/dms/scripts/css/images/toggle_plus.svg />"+"<img title='"+ resources_ShowComment + "' class='fa fa-lg icon' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />",
 			
 			'render': function (data, type, full, meta){
 				/*if(full["URIGETDOCS"]){*/
 					var DBName = full["HDT_OBJ_DBNAME"];
 					var tableName = "HDSDATALST";
 					var code = full["HDT_DKEY"];
 					var comment ="";
 				//	return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButtonDynamic(\""+DBName+"\", \""+tableName+"\", \""+code+"\");'><i title='" + resources_Preview + "' class=\"fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
 					var preview ="";
 					if(full.TYPE == 'document')
 					{
 						
 					if(getQuerystring("isrecent") == 'true')
 						preview="<a  onclick='openPreviewTab(\""+full["HDT_DKEY"]+"\");	'><i title='" + resources_Preview + "' class=\"fa fa-lg GreyViewIcon icon\"></i></a>";
 					else
 						preview="<a  onclick='togglePreview=true;parent.NavigateFormGridButton(\""+full["HDT_DKEY"]+"\");'><i title='" + resources_Preview + "' class=\"fa fa-lg GreyViewIcon icon\"></i></a>";

 						
 						comment= "<img title='"+ resources_ShowComment + "' class='fa fa-lg icon' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />";
 					}
 					else
 					{
// 						preview="<a  onclick='togglePreview=true;parent.NavigateFormGridButton(\""+full["HDT_DKEY"]+"\");'><i title='" + resources_Preview + "' class=\"fa fa-lg GreyViewIcon icon\"></i></a>";
 						if(full.NumberOfAttachments > 0){
 							preview ="<img title='${tr.HasAttachments} "+full.NumberOfAttachments+" - "+ resources_ClickToPreview +"' class='fa fa-lg icon' src='apps/dms/scripts/css/images/attachmentsRecord.svg' onclick='togglePreview=true;parent.NavigateFormGridButton(\""+full["HDT_DKEY"]+"\");' />"
 						}
 						
						 if (full.HDT_RMS_DOCUMENT_ID != null){
 							preview +="<img title='${tr.Archived} "+full.HDT_RMS_DOCUMENT_ID +" ' class='fa fa-lg icon' src='apps/dms/scripts/css/images/Folders.svg' />"
						 }
						 
						 if (full.HDT_AUDIT_STATUS != null){
							 if(full.HDT_AUDIT_STATUS =='Approved')
//								 preview +="<img title='${tr.AUDITED_BY} "+full.HDT_AUDITED_BY +" ' class='fa fa-lg icon' src='apps/dms/css/images/approved.svg' />"
								 preview +='<i class="fa fa-check fa-lg fa-grid-dms"></i>';
							 else if(full.HDT_AUDIT_STATUS =='Disapproved')
//								 preview +="<img title='${tr.AUDITED_BY} "+full.HDT_AUDITED_BY +" ' class='fa fa-lg icon' src='apps/dms/css/images/AuditTrail.svg' />"
								 preview +='<i class="fa fa-ban fa-lg fa-grid-dms"></i>';
							 else if(full.HDT_AUDIT_STATUS =='NeedReview')
//								 preview +="<img title='${tr.AUDITED_BY} "+full.HDT_AUDITED_BY +" ' class='fa fa-lg icon' src='apps/dms/css/images/approved.svg' />"
								 preview +='<i class="fa fa-question-circle fa-lg fa-grid-dms"></i>';
						 }
 					}
 	 				
 	 				return preview+""+comment;
 				
 			/*	}
 				else{
 					return "";
 				}*/
 			}	
 		
  		//targets : 2
 		},
  		{
 			

 			"orderable": !orderable,
 			
 			'searchable': true,
 			"targets": cols,
 			 width : colWidth,
 			'render': function (data, type, full, meta){

 				var columnName = table.column(meta.col).header().getAttribute("dbfield")
 		
 				var toolTip = full.ToolTip;
 				var titleTooltip="<p class='toolTipDir' title='"+data;		
 			
 				if(toolTip)
 				for(var i=0 ; i < toolTip.length ; i++)
 					{
 						titleTooltip += toolTip[i].head + ": " + toolTip[i].value + " &#13;";
 					}
 				
 				if(data == undefined)
 					return titleTooltip +"'></p>";
 				
 				if(data.length>=20)
 					{
 						if( (columnName =="HDT_NAME") && full.URIGETDOCS && full.URIGETDOCS!="")
 							return titleTooltip+"'><a class = 'greenLink' href='AisManager?Action=ViewDoc&Location="+full.URIGETDOCS+"'  target='_blank'>" +data.substring(0, 20)+"...</a></p>";
 						return titleTooltip+"'>" +data.substring(0, 20)+"...</p>";	
 					}
 							
 				else
 					{
 					if( (columnName =="HDT_NAME") && full.URIGETDOCS && full.URIGETDOCS!="")
 						return titleTooltip +"'><a class = 'greenLink' href='AisManager?Action=ViewDoc&Location="+full.URIGETDOCS+"'  target='_blank'>" +data +"</a></p>";
 						return titleTooltip +"'>" +data +"</p>";
 					}
 					
 				
 			}
  		}];

function updateSelectAllCheckBox()
{
	var $table = table.table().node();
	var $chkbox_all = $('tbody input[type="checkbox"]', $table);
	var $chkbox_checked = $('tbody input[type="checkbox"]:checked', $table);
	var chkbox_select_all = $('#SelectAllCheckBox', $table).get(0);
	if ($chkbox_checked.length === 0)
	{
		$('thead input[name="select_all"]').prop("checked", false);
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", false);
		}
		// If all of the checkboxes are checked
	}
	else if ($chkbox_checked.length === $chkbox_all.length)
	{
		$('thead input[name="select_all"]').prop("checked", true);
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", false);
		}
		// If some of the checkboxes are checked
	}
	else
	{
		chkbox_select_all.checked = true;
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", true);
		}
	}
}
// function defined for mouse click on a datatable row
function mouseDownMethod(e){
	if (e.which == 3){
		parent.parent.$.vakata.context.hide();//for tree menu menus
		var $row = $(this).closest('tr');
		var data = table.row($row).data();
		var ndata = table.row($row).data();
		/*if (typeof (data['CNCT^LOCKED_BY']) == "undefined"){
			return false;
		}*/
		var itemId = {
			fileId: UniqueIdParser(data['HDT_DKEY'])
		};
/////////////////////////////////////////////////
		//mhm
		var isMenuLoaded = false;
		if (!isMenuLoaded){
			var newContxt;
			if (getQuerystring("isrecent") == "true"){
				$.ajax({
					type: "POST",
					url: j2eServerConnector,
					// The key needs to match your method's input parameter (case-sensitive).
					dataType: "json",
					async: false,
					data:{
						"menuType": "grid",
						"s_cmd": "getmenus",
						"folderId": data['HDT_NODE_ID']
					},
					success: function (retVal){
						newContxt  = retVal.CONTEXT.slice();
					}
				});
			}else if(data.CUSTOM_PERMISSION == "1"){
				$.ajax({
					type: "POST",
					url: j2eServerConnector,
					dataType: "json",
					async: false,
					data:{
						"menuType": "grid",
						"s_cmd": "getmenus",
						"folderId": data['HDT_NODE_ID'],
						"recordPermissionId": data['RECORD_PERMISSION_DKEY']
					},
					success: function (retVal){
//						retVal.CONTEXT = retVal.CONTEXT.splice(1,3);
						newContxt = retVal.CONTEXT.slice();
					}
				});			
			}else{
				newContxt = (parent.contextMenuItems).slice();		
			}
			//check if the dialog box is grater than the frame
			var windowHeight = $(window).height();
			var parentWindowHeight = parent.$(window).height();
			var classType =  "";
			//if (parentWindowHeight > windowHeight) {
			//if($(window).height() < $(parent).height()/2){
			if($(window).height() < 400){
				classType = "limit-context-size"
				for (var int = 0; int < newContxt.length; int++) {
					var children = newContxt[int].children;
					if(children!=undefined && children.length >0){
						for (var childIndex = 0; childIndex < children.length; childIndex++) {
							newContxt.push(children[childIndex]);
						}
						newContxt.splice(newContxt.indexOf(newContxt[int]),1);
					}
				}
			}
			$(document).contextmenu({
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
///						mhm: MY ADDITIONS		
				//className: "limit-context-size", 		//does not work
				//addClassName:  "limit-context-size", 	//does not work
				addClass: classType,
				delegate: ".hasCustomMenu",
				menu:newContxt,
				select: function (event, ui){
					parent.window[ui.cmd]();
				},
				beforeOpen: function (event, ui){
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////			mhm					MY ADDITIONS		
					//$(document).menu.addClass("limit-context-size");					
					//document.ui;	
					//console.log(ui);
					checkedOutUser = ndata['DCS_LOCKUSER'];
					if (checkedOutUser == "${tr.EMPTY_FIELD}" || checkedOutUser == undefined ||checkedOutUser == null){
						$(document).contextmenu("enableEntry", "CheckIn_Click", false);
						$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
						$(document).contextmenu("enableEntry", "CheckOut_Click", true);
						$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
						$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
					}else{
						if (checkedOutUser != '${se.usercode}'){
							$(document).contextmenu("enableEntry", "CheckIn_Click", false);
							$(document).contextmenu("enableEntry", "CheckOut_Click", false);
							$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
							$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
							$(document).contextmenu("enableEntry", "CutDocument_Click", false);
							$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
						}else{
							$(document).contextmenu("enableEntry", "CheckOut_Click", false);
							$(document).contextmenu("enableEntry", "CheckIn_Click", true);
							$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
							$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
							$(document).contextmenu("enableEntry", "CutDocument_Click", true);
							$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
						}
					}
				}
			});
		}
		if (typeof (specificMenu) == "object"){
			$(document).customContextMenu("replaceMenu", specificMenu);
			$(this).parent().find('input[type="checkbox"]').trigger('click');
		}
		if (specificMenu == ""){
			window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
		}
		/*else if (typeof (specificMenu) == "undefined" && $(this).closest('tr').hasClass('hasCustomMenu')){
			window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
		}*/
	}
	if (!$(this).children().is("input[type='checkbox']")){
		$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		$(this).parent().find('input[type="checkbox"]').trigger('click');
	}
}


function GoToLocation(uniqueId,adv)
{

	var data = {
		itemId: UniqueIdParser(uniqueId),
		"s_cmd": "gotolocation"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		
		try
		{
			var dataNodes = JSON.parse(retVal.d);
		}
		catch (e)
		{
			var dataNodes = retVal.d;
		}
		if(adv)
			{
			window.parent.parent.$("#jstree").jstree("deselect_all");
			for (var i = dataNodes.length - 2; i >= 0; i--)
				window.parent.parent.$("#jstree").jstree(true).open_node(dataNodes[i].Id);
					
					
			window.parent.parent.$("#jstree").jstree(true).toggle_node(dataNodes[dataNodes.length - 1].Id);
			window.parent.parent.$("#jstree").bind("open_node.jstree", function (e, data)
			{
				for (var i = dataNodes.length - 2; i >= 0; i--)
				{
					var position = 'inside';
					var parentNode = window.parent.parent.$("#jstree").jstree(true).get_node(dataNodes[i].ParentId);
					window.parent.parent.$("#jstree").jstree(true).open_node(dataNodes[i].ParentId);
				}
				if (dataNodes.length - 2 >= 0)
				{
					dataNodes.splice(dataNodes.length - 2, 1);
					window.parent.parent.$("#jstree").jstree("deselect_all");
					window.parent.parent.$("#jstree").jstree('select_node', dataNodes[0].Id);
				}
			});

			}
		else
			{
			window.parent.$("#jstree").jstree("deselect_all");
			for (var i = dataNodes.length - 2; i >= 0; i--)
				window.parent.parent.$("#jstree").jstree(true).open_node(dataNodes[i].Id);
			window.parent.parent.$("#jstree").jstree(true).toggle_node(dataNodes[dataNodes.length - 1].Id);
			window.parent.parent.$("#jstree").bind("open_node.jstree", function (e, data)
			{
				for (var i = dataNodes.length - 2; i >= 0; i--)
				{
					var position = 'inside';
					var parentNode = window.parent.parent.$("#jstree").jstree(true).get_node(dataNodes[i].ParentId);
					window.parent.parent.$("#jstree").jstree(true).open_node(dataNodes[i].ParentId);
				}
				if (dataNodes.length - 2 >= 0)
				{
					dataNodes.splice(dataNodes.length - 2, 1);
					window.parent.parent.$("#jstree").jstree("deselect_all");
					window.parent.parent.$("#jstree").jstree('select_node', dataNodes[0].Id);
				}
				// dataNodes = [];
			});
			window.parent.parent.$("#jstree").jstree('select_node', dataNodes[dataNodes.length - 1].Id);
			}
		
	}, function (fail) {});
}

function UniqueIdParser(uniqueId)
{
	if(!uniqueId)
		return;
	if (uniqueId.indexOf(";#") > -1)
	{
		return uniqueId.split(";#")[1];
	}
	return uniqueId;
}

function GoToLocations(folderStructure,code,doNotSelect)
{
	
	window.parent.sessionStorage.dmsGridSelect = true;
	window.parent.sessionStorage.dmsHdsItem = code;
	
	
	if((typeof folderStructure) == "string"){
		window.parent.parent.$('#jstree').jstree("deselect_all");
		folderStructure = folderStructure.split("/");
		
	}

	var nodeCounter = 0;
	
		var node = window.parent.parent.$('#jstree').jstree(true).get_node(window.parent.parent.$("#" + folderStructure[nodeCounter]));
		
		if(node)
		{
			if(folderStructure.length == 1)
			{

				if(doNotSelect != true)
				window.parent.parent.$('#jstree').jstree("select_node", node);
			}
			else
			{
				window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2){ folderStructure.shift();GoToLocations(folderStructure,code,doNotSelect)});
			}
		}
		else
		{
			window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2){folderStructure.shift();GoToLocations(folderStructure,code,doNotSelect)});
		}
		


}

function openPreviewTab(itemDkey)
{
	parent.$("#div_TabsIframes").css("width", "50%");	
	parent.$("#PreviewDiv").css("display", "block");	
	
	var data = {
			"itemId": itemDkey,
			"s_cmd": "geturlrecord"
		};

		CallWebMethod(j2eServerConnector, data, function (retVal)
		{
			if (retVal.URIGETDOCS != undefined)
			{
				url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + retVal.URIGETDOCS +"&ItemGuidHiddenField="+itemDkey+"&fromDMS=true"+"&DmsHdsDkey="+itemDkey;
				parent.$("#viewerFrame").attr('src', url);
			}
			else
			{
				alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
			}
		}, function (retVal)
		{
			alertMessage("${tr.Warning}", "${tr.ViewFailed}", "${tr.Ok}");
		});
	
		
		
	
}

function closePreviewTab()
{
	parent.$("#div_TabsIframes").css("width", "100%");	
	parent.$("#PreviewDiv").css("display", "none");	
	
}