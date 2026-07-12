
var dataAjaxUrl =  "DMSC?Count=yes&lang=EN&s_cmd=get_route_datatable&routeChoice="+getQuerystring("routeChoice")+"&Route="+getQuerystring("Route");
var canDeleteVersion = "true";
//dom data for rendering datatable components (In Datatable => dom)
var domData = 'C<"clear">BRZfrtpli';

// buttons objects array  (In Datatable => buttons)
/*var buttonsArray = [
{
	extend: 'print',
	text: "<a class='buttons-print' tabindex='0' aria-controls='DataTable' style='' disabled></a>"
}];*/
var buttonsArray = ['excel','print'];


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
	$(".PrintButton").prop("title", "${tr.Print}");
	$(".RefreshButton").click(function() {
		Refresh_Click();
		return false;
	});
	$(".PrintButton").click(function() {
		PrintButton_Grid();
		return false;
	});
	$(".ExcelButton").click(function() {
		ExcelButton_Grid();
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
function ExcelButton_Grid() {
    $($(".buttons-excel")[0]).click();
}
function alertOOO()
{
	alert("Asdasdasd");
}
function PrintButton_Grid() {
    $($(".buttons-print")[0]).click();
}

// on data row created method used for rendering before row creationg (In Datatable => createdRowFunction )
function createdRowFunction(row, data, index)
{
	
		$(row).dblclick(function ()
		{
			
		});
		
	
};
// Column Definitions for datatables (In Datatable => columnDefs )
var columnDefsArray =[
              		{
              		
            			/*'className': 'fixingWidth',*/
            			"autoWidth": false,
            			"bAutoWidth": false,
            			render: function (data, type, row, meta)
            			{
            				debugger;

	            				/*switch (data)
	            				{
	            				case "DateTime":
	            					return dateRenderer(data);
	            					break;
	            				case "RouteActions":
	            					*/
            				if (getQuerystring("Route")=="0") {
            						
    											
            					var icons= "<img title='" + resources_ShowComment + "' class='fa fa-lg icons details-control' src='apps/dms/scripts/css/images/comment.svg' onclick='parent.ExpandComments(this);' />";
								if (row.STATUS!=="CLOSED"){
								icons+=	"<span class='GridIconSpan' onclick=\"parent.RedirectToClose('" + row.DKEY + "');\" >" +
    							"<i title=' " + resources_CloseRoute + "' class='fa fa-lg CloseIcon icon'></i></span>" 
            				}
							icons+=		"<span class='GridIconSpan' onclick=\"parent.StartVisualTracking('" + row.DOC_ID + "');\">" +
    							"<i title='" + resources_VisualTracking + "' class='fa fa-lg Tracking icon'></i></span>";
								return icons;
							}
            				else
            				{
	            					var icons =  "<img title='" + resources_ShowComment + "' class='fa fa-lg icons details-control' src='apps/dms/scripts/css/images/comment.svg' onclick='parent.ExpandComments(this);' />";
        							if (row.STATUS!=="CLOSED"){
	            						icons +=	"<span class='GridIconSpan' onclick=\"parent.RedirectToClose('" + row.DKEY + "');\" >" +
	            							"<i title=' " + resources_CloseRoute + "' class='fa fa-lg CloseIcon icon'></i></span>" 
	            							}
//	            							"<span class='GridIconSpan' onclick=\"parent.RouteAgain('" + row.DKEY + "','" + row.DOC_ID + "','" + row.ROUTE_TRACK + "','" + row.ROUTE_TO + "');\" >" +
//	            							"<i title='" + resources_Route + "' class='fa fa-lg Routes icon'></i></span>" +
	            											
	            					icons+= "<span class='GridIconSpan' onclick=\"parent.ReplyRoute('" + row.DKEY + "');\" >" +
	            							"<i title='" + resources_Reply + "' class='fa fa-lg ReplyIcon icon'></i></span>" ;
	            							if(row.DocURI == "ISRECORD"){
	            								icons += "<span class='GridIconSpan' onclick=\"openAttachmmentsGrid(this);\" >" +
	            								"<i title='" + resources_View + "' class='fa fa-lg ViewIcon icon'></i></span>";
	            							}
	            							else
            								{
	            								icons += "<span class='GridIconSpan' onclick=\"parent.ViewInViewer('" + row.DOC_ID +"' , '"+row.DocURI + "');\" >" +
	            								"<i title='" + resources_View + "' class='fa fa-lg ViewIcon icon'></i></span>";
	            							
            								}
	            							icons += "<span class='GridIconSpan' onclick=\"parent.StartVisualTracking('" + row.DOC_ID + "');\">" +
	            							"<i title='" + resources_VisualTracking + "' class='fa fa-lg Tracking icon'></i></span>";
	            							
	            							
	            							return icons;
	            			}
            					
            					
            			},
            			
            			"orderable": false,
             			'searchable': false,
            			targets:0
            		},
//            		{
//             			"orderable": true,
//             			'searchable': true,
//             			"targets": 1,
//             			 width : "",
//             			'render': function (data, type, full, meta){             				
//             				return full.ROUTE_ON;
//             			}
//            		},
              		{
             			"orderable": true,
             			'searchable': true,
             			"targets": cols,
             			 width : "",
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
             						if( (columnName =="DOCNAME" || columnName =="NAME") && full.FileRef && full.FileRef!="")
             							return titleTooltip+"'><a class = 'greenLink' href='AisManager?Action=ViewDoc&Location="+full.FileRef+"'  target='_blank'>" +data.substring(0, 20)+"...</a></p>";
             						return titleTooltip+"'>" +data.substring(0, 20)+"...</p>";	
             					}
             							
             				else
             					{
             					if( (columnName =="DOCNAME" || columnName =="NAME") && full.FileRef && full.FileRef!="")
             							return titleTooltip +"'><a class = 'greenLink' href='AisManager?Action=ViewDoc&Location="+full.FileRef+"'  target='_blank'>" +data +"</a></p>";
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
		{
			
			var $row = $(this).closest('tr');
			var data = table.row($row).data();
			if (typeof (data.UniqueId) == "undefined")
			{
				return false;
			}
			var itemId = {
				fileId: UniqueIdParser(data.UniqueId)
			};
			var isMenuLoaded = false;
			for (var i = 0; i < customMenuObject.length; i++)
			{
				if (customMenuObject[i].fileId == UniqueIdParser(data.UniqueId))
				{
					specificMenu = customMenuObject[i].menu;
					isMenuLoaded = true;
					break;
				}
			}
			if (!isMenuLoaded)
			{
				var menuObject = GetCustomContextMenu(itemId);
				customMenuObject.push(menuObject);
				specificMenu = menuObject.menu;
				$(document).customContextMenu(
				{
					delegate: ".hasCustomMenu",
					menu: specificMenu,
					select: function (event, ui)
					{
						window[ui.cmd]();
					},
					beforeOpen: function (event, ui)
					{
						
						var rowData = table.row(".selected").data();
						var checkedOutUser = rowData.CheckoutUser;
						if (checkedOutUser == "")
						{
							$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
							$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
							$(document).customContextMenu("enableEntry", "CheckOut_Click", true);
							$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
							$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
						}
						else if (checkedOutUser == undefined)
						{
							var data = JSON.stringify(
							{
								fileId: UniqueIdParser(rowData.UniqueId)
							});
							var locationS = window.location.href.toLocaleLowerCase().split("dms2013/")[1].split("?")[0].split("/");
							var currentPageName = locationS[locationS.length - 1];
							CallWebMethod(currentPageName + "/GetCheckOutUser", data, function (retVal)
							{
								if (retVal.d == "")
								{
									$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
									$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
									$(document).customContextMenu("enableEntry", "CheckOut_Click", true);
									$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
									$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
								}
								else
								{
									if (retVal.d != currentUser)
									{
										$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
										$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
										$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
										$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", false);
										$(document).customContextMenu("enableEntry", "CutDocument_Click", false);
										$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
									}
									else
									{
										$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
										$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
										$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
										$(document).customContextMenu("enableEntry", "CutDocument_Click", true);
										$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
										$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
									}
								}
							}, function (fail) {});
						}
						else
						{
							if (checkedOutUser.indexOf("#") > -1)
							{
								checkedOutUser = checkedOutUser.split("#")[1];
							}
							if (checkedOutUser != currentUser)
							{
								$(document).customContextMenu("enableEntry", "CheckIn_Click", false);
								$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
								$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", false);
								$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", false);
								$(document).customContextMenu("enableEntry", "CutDocument_Click", false);
								$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
							}
							else
							{
								$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
								$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
								$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
								$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
								$(document).customContextMenu("enableEntry", "CutDocument_Click", true);
								$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", true);
							}
						}
					}
				});
			}
			if (typeof (specificMenu) == "object")
			{
				$(document).customContextMenu("replaceMenu", specificMenu);
			}
		}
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

function openAttachmmentsGrid(ele)
{
	var data = table.row(ele.closest("tr")).data();
	
//	var url = "apps/dms/templates/Link/LinkGridView.html&UseFM=yes&itemId="+hdsDataListDKey+"&isLink=true&CSRFId="+"${CSRFId}";
//	parent.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1200', '600', '${tr.DocumentLinks}', false,function(){/* close handler*/},true);
	var itemPropertiesUrL = "DMSC?CSRFId=${CSRFId}&s_cmd=workspacefilter&Template=apps/dms/templates/Properties/ViewRecordWorkSpace.html" 
	+"&DBName=DMS&TableName="+data.TABLENAME+"&choosenContent="+data.CNTNTID
//	+"&DocumentTitleLabel="+rowItem.DocumentInfosLabel+"&icon="+rowItem["DocIcon"]
	+"&DocumentInfosLabel="+data.DATECREAT +"&CreatedBy="+data.USERCREAT
	+"&CreatedOn="+data.DATECREAT +"&LastModifiedOn="+data.DATEMODIF
//	+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]
	+"&NODEID="+data.NODE_ID+"&hdsListRecord="+data.DOC_ID
	+"&fileRef=" +"&Code="+data.CODE +"&ShowPage=dummy"
	+"&RecordPermissionId=-1";//+data.PERMISSION;
	
	window.parent.parent.OpenDialog('DialogIframe', 'DialogDiv',itemPropertiesUrL, '1400', '650', "${tr.ViewDoc}", false, function ()
	{
//		window.parent.maximize = false;
	},false);

}





