// dataAjaxUrl : the Url requesting the data from server ( build the requested info in queryString
// and parsed as freeMarker
var dataAjaxUrl =  "DMSC?Count=yes&lang=EN&s_cmd=contentSearchDataTableRecords&searchText="+encodeURI(getQuerystring("searchText"));
var pasteItemDisabled;
var pasteFolderId;

//dom data for rendering datatable components (In Datatable => dom)
var domData = 'C<"clear">BRZfrtpli';

// buttons objects array  (In Datatable => buttons)
var buttonsArray = [
{
	extend: 'print',
	text: "<a class='buttons-print' tabindex='0' aria-controls='DataTable' style='' disabled></a>"
}];

// on datatable Complete (In Datatable => fnInitComplete )
var fnComplete = function ()
{

	$("#datatableHead").css("opacity","1");
	$("#DataTable_wrapper").append(
			"<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>"
					+ "<a class=\"RefreshButton\"><span></span></a>"
					+ "<a class=\"PrintButton\"><span></span></a></div>");
	var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
	if ("${se.language1}" == "AR") {
		$(".buttonDiv").css("margin-right", parentWidth + "px");
	} else {
		$(".buttonDiv").css("margin-left", parentWidth + "px");
	}
	$(".ExcelButton").prop("title", resources_ExportToExcel);
	$(".RefreshButton").prop("title", resources_Refresh);
	$(".PrintButton").prop("title", resources_Refresh);
	$(".RefreshButton").click(function() {
		Refresh_Click();
		return false;
	});
	$(".PrintButton").click(function() {
		PrintButton_Grid();
		return false;
	});
	
	
	
	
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
	cols = cols.unshift(2);
	//parent.innerDone(table);
	
});


/*
 * 
 * ******************************************Custom Functions ***************************************************************/
function imgRenderer(DocIcon, checkoutUser, contentTypeId)
{
	if (typeof (DocIcon) == "undefined" || DocIcon == "" || DocIcon == null)
	{
		var retVal = "<img src='" + j2eServerHtml + "Images/leaf.svg'/>";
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
		var retVal = "<img src='" + j2eServerHtml + "Images/" + iconName.toLowerCase() + "'/>";
		if (typeof (checkoutUser) != "undefined" && checkoutUser != "")
		{
			retVal += "<img src='" + j2eServerHtml + "Images/checkoutoverlay.gif' title='" + resources_FileCheckedoutBy + "${tr.By} (" + checkoutUser + ")' style='left:-7; width:9px; height:9px;bottom:-2px;/*position:relative;*/'>";
		}
	}
	return retVal;
}

function ExpandOrLocation(type, data)
{
	if (type == "searchFolders" || type == "savedsearchfolder")
	{
		return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='OpenLocation_Click();' />";
	}
	if (type == "recent" || type == "search" || type == "savedsearch") return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocation(\"" + data + "\");' />";
	else return "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />"
}


$("#DataTable_wrapper").append("<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>" +
		"<a class=\"RefreshButton\"><span></span></a>" +
		"<a class=\"PrintButton\"><span></span></a></div>");

function imgRenderer(imageUrl) {
    return "<img src='" + imageUrl + "'/>";
}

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
var queryToSend;
// on data row created method used for rendering before row creationg (In Datatable => createdRowFunction )
function createdRowFunction(row, data, index)
{
	
	
	$(row).addClass("hasmenu");
		$(row).dblclick(function ()
		{
			var rowItem = table.row(".selected").data();
			queryToSend = rowItem.FILTER;
			/*queryToSend = rowItem.FILTER.replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&apos;')*/
		    $.ajax({
		        type: "POST",
		        url: j2eServerConnector,
		        // The key needs to match your method's input parameter (case-sensitive).
		        dataType: "json",
		        data: {
		            "menuType": "grid",
		            "s_cmd": "getmenus",
		            "folderId": rowItem.NODE_ID
		        },
		        success: function(retVal) {
		            toolbarControls = retVal.GRID;
		            menuItems = retVal.GRID;
		            contextMenuItems = retVal.CONTEXT;
		            
		            $('#SearchDataTableDiv').show();
		            $.when($.getScript('ShowPage?Template=apps/dms/scripts/js/Common/GenericGrid.js&UseFM=yes')).done(function() {
/*		                if(contentType && contentType.toLowerCase() == 'r')
		                {
		                	showLinks = 'true';
		                }
*/		                	
		            	showLinks = 'true';
		                $("#SearchDataTableDiv").show();
		                BuildToolbarButtons();
		               // document.getElementById("DataTableDiv").src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+contentTypeIdToSend+"&searchContentTypeTable=" + tableToSend + "&searchConditions=" + encodeURI(queryToSend) + "&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend + "&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId=&showLinks="+showLinks;
		              var newUrl = UpdateQueryString("searchContentTypeId",rowItem.PROFILE_ID);
		              newUrl = UpdateQueryString("searchContentTypeTable",rowItem.PROFILE_TABLE,newUrl);
		              newUrl = UpdateQueryString("SpecificName","yes",newUrl);
		              newUrl = UpdateQueryString("containsSearch","true",newUrl);
		              newUrl = UpdateQueryString("folderId",rowItem.NODE_ID,newUrl);
		              newUrl = UpdateQueryString("DBName","DMS",newUrl);
		              newUrl = UpdateQueryString("TableName","HDSDATALST",newUrl);
		              newUrl = UpdateQueryString("l_tableparams","HDSDATALST",newUrl);
		              newUrl = UpdateQueryString("hasSelectAll","true",newUrl);
		              newUrl = UpdateQueryString("extraColumnsLeft","icons,preivewIconGridEye",newUrl);
		              newUrl = UpdateQueryString("JSADDON","apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js",newUrl);
		              newUrl = UpdateQueryString("UseFM","yes",newUrl);
		              newUrl = UpdateQueryString("issearch","true",newUrl);
		              newUrl = UpdateQueryString("customView","true",newUrl);
		              newUrl = UpdateQueryString("SpecificName","yes",newUrl);        
		              newUrl = UpdateQueryString("showLinks" ,showLinks,newUrl);
		              newUrl = UpdateQueryString("searchConditions" ,queryToSend,newUrl);
		              
		              window.history.pushState('page2', 'Title',newUrl);
		                CallWebMethod("GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+rowItem.PROFILE_ID+
		                		"&searchContentTypeTable=" + rowItem.PROFILE_TABLE +
		                		"&SpecificName=yes&containsSearch=true&folderId=" + rowItem.NODE_ID +"&searchConditions="+encodeURI(queryToSend)+
		                		"&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSD	ATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId="+rowItem.VIEW_ID+"&showLinks="+showLinks,	
		                		{"searchConditions":  encodeURI(rowItem.FILTER) }, function(retVal) {
		                	
		                	
		                }
		                ,function(retVal,retVal1,retVal2){
			                
			                parent.$("#ToggleFilter").click();
			                parent.$("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
			                parent.$("#resultDiv").hide();
			                parent.$("#DisplaySearchResult").css("height", "100%");
			                parent.$("#DisplaySearchResult").css("display", "block");
			                parent.$("#SearchResult").css("height", "100%");
			                parent.$("#SearchDataTableDiv").css("height", "calc(100% - 47px)");
			                parent.$("#SearchDataTableDiv").css("display", "block");
			                parent.$("#buttonsAction").html("");
			                BuildToolbarButtons();
			               // buildDynamicGrid("${TableName}", $.getUrlVars('folderId').folderId);
			               // RefreshToolbar();
			                
		                	var iframe = parent.document.getElementById('SearchDataTableDiv');
		                	iframe = iframe.contentWindow || ( iframe.contentDocument.document || iframe.contentDocument);

		                	iframe.document.open();
		                	iframe.document.write(retVal.responseText);
		                	iframe.document.close();
		                	window.parent.hideLoading();
		                });
		/*              queryToSend = decodeURIComponent(queryToSend).replace(/\n/g, "");
		              CallWebMethod("GetDMSRecords?Template=apps/dms/templates/Search/DisplayItems.html&searchContentTypeId="+contentTypeIdToSend+
		              		"&searchContentTypeTable=" + tableToSend +
		              		"&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend +
		              		"&DBName=DMS&TableName2=HDSDATALST&l_tableparams=HDSDATALST,DMS_CTTYPE_ATTACH,DMS_ATTACHMENT&folderType=0&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId="+getQuerystring("viewId")+"&showLinks="+showLinks+"&searchConditions="+ encodeURIComponent(queryToSend),
		              		
		              		{"searchConditions":  encodeURI(queryToSend) }, function(retVal) {
		              	
		              	
		              }
		              ,function(retVal,retVal1,retVal2){

		              	var iframe = document.getElementById('DataTableDiv');
		              	iframe = iframe.contentWindow || ( iframe.contentDocument.document || iframe.contentDocument);

		              	iframe.document.open();
		              	iframe.document.write(retVal.responseText);
		              	iframe.document.close();
		              });   */           

		            }); /*Will soon never use the generic Grid AJD Modification*/
		        }
		    });
		});
		
	
};
// Column Definitions for datatables (In Datatable => columnDefs )
var hitCount;
var displayCount;
var term = decodeURI(getQuerystring("searchText"));
if (term.match("^\\*") && term.match("\\*$")) {

	term = term.slice(1, -1);
}

term = term.replace(/(\s+)/,"(<[^>]+>)*$1(<[^>]+>)*");

var pattern = new RegExp("("+escapeRegExp(term)+")", "gi");

		var columnDefsArray =[
		                      {
		              			'targets' : 0,
		              			'searchable' : false,
		              			'width' : "40px",
		              			'orderable' : false,
		              			'className' : 'dt-body-center checkBoxWidth',

		              			'render' : function(data, type, full, meta) {
		              				return '<input type="checkbox">';
		              			}
	},
	{
		"orderable": true,
		'searchable': true,
		"targets": 1,
		width:"",
		'render': function (data, type, full, meta){
					return full.NODE_NAME;
		}
	},
	{
		"orderable": true,
		'searchable': true,
		"targets": 2,
		width:"",
		'render': function (data, type, full, meta){
					return full.PROFILE_DESC;
		}
	}
];

		
		
		
		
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

function mouseDownMethod(e)
{


	var small = false;
	if (typeof (window.screen.width) == 'number')
	{
		if ((window.screen.width) < 767)
		{
			small = true;
		}
	}
	if (e.which == 3 || small)
	{
		if ($(this).closest('tr').hasClass('hasCustomMenu'))
		{}
		$(this).parent().find('input[type="checkbox"]').trigger('click');
		// }
		if (specificMenu == "")
		{
			window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
		}
		else if (typeof (specificMenu) == "undefined" && $(this).closest('tr').hasClass('hasCustomMenu'))
		{
			window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
		}
	}
	if ($("#PreviewDiv").length > 0)
	{
		var $row = $(this).closest('tr');
		var data = table.row($row).data();
		if (data != "undefined" && data != null)
		{
			$("#fileId").val(UniqueIdParser(data.UniqueId));
			$("#filePath").val(data.FileRef);
			$("#folderId").val(data.nodeId);
			sameItemClick = $(this).parent().closest('tr').hasClass('selected') && table.rows('.selected').data().length == 1;
			if ($("#PreviewDiv").is(":visible") && !sameItemClick)
			{
				LoadProperties();
			}
			if (!$("#PreviewDiv").is(":visible"))
			{
				firstClick = true;
			}
		}
	}
	if (!$(this).children().is("input[type='checkbox']"))
	{
		$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		$(this).parent().find('input[type="checkbox"]').trigger('click');
	}
	if (data != null)
	{
		$("#fileId").val(UniqueIdParser(data.UniqueId));
		$("#filePath").val(data.FileRef);
		$("#folderId").val(data.nodeId);
	}
	if (window.location.href.toLowerCase().indexOf("ContentSearchResult.aspx") > -1)
	{
		$("#listId").val(UniqueIdParser(data.ListId));
	}
}

function UpdateQueryString(key, value, url) {
    if (!url) url = window.location.href;
    var re = new RegExp("([?&])" + key + "=.*?(&|#|$)(.*)", "gi"),
        hash;

    if (re.test(url)) {
        if (typeof value !== 'undefined' && value !== null)
            return url.replace(re, '$1' + key + "=" + value + '$2$3');
        else {
            hash = url.split('#');
            url = hash[0].replace(re, '$1$3').replace(/(&|\?)$/, '');
            if (typeof hash[1] !== 'undefined' && hash[1] !== null) 
                url += '#' + hash[1];
            return url;
        }
    }
    else {
        if (typeof value !== 'undefined' && value !== null) {
            var separator = url.indexOf('?') !== -1 ? '&' : '?';
            hash = url.split('#');
            url = hash[0] + separator + key + '=' + value;
            if (typeof hash[1] !== 'undefined' && hash[1] !== null) 
                url += '#' + hash[1];
            return url;
        }
        else
            return url;
    }
}

function escapeRegExp(str) {
	  return str.replace(/[\-\[\]\/\{\}\(\)\*\+\?\.\\\^\$\|]/g, "\\$&");
	}