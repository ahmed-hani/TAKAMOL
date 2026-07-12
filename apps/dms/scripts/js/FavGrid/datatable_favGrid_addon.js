	// dataAjaxUrl : the Url requesting the data from server ( build the requested info in queryString
// and parsed as freeMarker
var dataAjaxUrl =  "DMSC?Count=yes&lang=EN&s_cmd=getfavdatatablerecords&folderId="+getQuerystring("folderId");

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
	/*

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
	});*/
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
	if (type == "recent" || type == "search" || type == "savedsearch") return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocation(\""  + data.HDSDATALST_ID + ",''" + data.NODE_ID + "\");' />";
	else return "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />"
}


/*$("#DataTable_wrapper").append("<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>" +
		"<a class=\"RefreshButton\"><span></span></a>" +
		"<a class=\"PrintButton\"><span></span></a></div>");*/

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

var createdRowFunction = function()
{
	}
// Column Definitions for datatables (In Datatable => columnDefs )
var columnDefsArray =[
              		{
            			'className': 'fixingWidth',
            			"autoWidth": false,
            			"bAutoWidth": false,
            			render: function (data, type, row, meta)
            			{
            				if(row.DATA_URI)
            				{
            					return '<a class="greenLink" href="AisManager?Action=ViewDoc&amp;Location='+row.DATA_URI+'" target="_blank">'+data+'</a>';	
            				}
            				else
            				{
            					return data;	
            				}
            				
            			
            				
            			},
            			targets: 1
            		},
            		{
            			'targets': 0,
            			'searchable': false,
            			'orderable': false,
            			'className': 'dt-body-center ActionWidth',
            			'render': function (data, type, row, meta)
            			{
            				
            				return "<div class='favIcons'/><a href='#' onclick=\"DeleteFavorite('" + row.DKEY + "')\" ><img title='" + resources_Delete + "' src='apps/dms/scripts/css/images/Delete.png' /></a> <a href='#' onclick=\"GoToLocation('" + row.HDSDATALST_ID + "','" + row.NODE_ID + "')\" ><img title='" + resources_GoToLocation + "' src='apps/dms/scripts/css/images/GoToLocation.svg' /></a></div>";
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




function DeleteFavorite(favoriteId)
{
	
	window.parent.confirmMessage(resources_Confirm, resources_DeleteFavQuestion, resources_Yes, false, function ()
	{
		var url = j2eServerConnector; //"DisplayFavorites.aspx/DeleteFavorite";
		var data = {
			folderId: favoriteId,
			"s_cmd": "deletefavfolder"
		};
		CallWebMethod(url, data, function (retVal)
		{
			
			if (retVal.d.indexOf("</error>") > -1)
			{
				window.parent.alertMessage(resources_Warning, retVal.d.split("</error>")[1], resources_Ok);
			}
			else
			{
				table.ajax.reload();	
				window.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
				var node = window.parent.$('#jstreeFavorites').jstree(true).get_node(retVal.d);
				//var count = parseInt(node.text.split("(")[1].split(")")[0]);
				//count = count - 1;
				//var html = window.parent.$("#" + node.id + "_anchor").html();
				//window.parent.$("#" + node.id + "_anchor").html(html.split("(")[0] + "(" + count + ")")
				window.parent.$("#jstreeFavorites").jstree(true).refresh_node(node.parent);
				//window.parent.$("#jstreeFavorites").jstree("refresh");
			}
		}, function (fail) {});
	});
}

function GoToLocationFolder(folderStructure,deep)
{
		
	/*window.parent.sessionStorage.dmsGridSelect = true;
	 window.parent.sessionStorage.dmsHdsItem = ukid;*/ //for selected object in Display Item Grid
	if(!deep)
		{
		window.parent.parent.$('#jstree').jstree("deselect_all");
		}
	
	 var nodeCounter = 0;
	 
	  var node = window.parent.parent.$('#jstree').jstree(true).get_node(window.parent.parent.$("#" + folderStructure[nodeCounter].Id));
	  
	  if(node)
	  {
	   if(folderStructure.length == 1)
	   {
	    window.parent.parent.$('#jstree').jstree("select_node", node);
	   }
	   else
	   {
	    window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2)
	    	{ 
	    		folderStructure.shift();
	    		GoToLocationFolder(folderStructure,true);
	    	});
	   }
	  }
	  else
	  {
	   window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2)
			   {
		   			folderStructure.shift();
		   			GoToLocationFolder(folderStructure,true);
		   		});
	  }
	  
	 
	 
	
}
function GoToLocation(itemId,nodeId,adv)
 {
	var data = {
		// itemId: UniqueIdParser(uniqueId),
		itemId : itemId,
		nodeId : nodeId,
		"s_cmd" : "gotolocation"
	};
	CallWebMethod(j2eServerConnector, data, function(retVal) {
		var dataNodes;
		 dataNodes =  retVal.d;
		 GoToLocationFolder(dataNodes);

	}, function(fail) {
		alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
}


function GoToLocation_old(itemId,nodeId,adv)
{
	var data = {
		// itemId: UniqueIdParser(uniqueId),
		itemId : itemId,
		nodeId : nodeId,
		"s_cmd" : "gotolocation"
	};
	CallWebMethod(j2eServerConnector, data, function(retVal) {
		try {
			var dataNodes = JSON.parse(retVal.d);
		} catch (e) {
			var dataNodes = retVal.d;
		}
		if (adv) {
			window.parent.parent.$("#jstree").jstree("deselect_all");
			for (var i = dataNodes.length; i >= 0; i--)
				window.parent.parent.$("#jstree").jstree(true).open_node(
						dataNodes[i].Id);

			window.parent.parent.$("#jstree").jstree(true).toggle_node(
					dataNodes[dataNodes.length - 1].Id);
			window.parent.parent.$("#jstree").bind(
					"open_node.jstree",
					function(e, data) {
						for (var i = dataNodes.length; i >= 0; i--) {
							var position = 'inside';
							var parentNode = window.parent.parent.$("#jstree")
									.jstree(true).get_node(
											dataNodes[i].ParentId);
							window.parent.parent.$("#jstree").jstree(true)
									.open_node(dataNodes[i].ParentId);
						}
						if (dataNodes.length - 2 >= 0) {
							dataNodes.splice(dataNodes.length - 2, 1);
							window.parent.parent.$("#jstree").jstree(
									"deselect_all");
							window.parent.parent.$("#jstree").jstree(
									'select_node', dataNodes[0].Id);
						}
					});

		} else {
			window.parent.$("#jstree").jstree("deselect_all");
			for (var i = dataNodes.length - 1; i >= 0; i--)
				window.parent.parent.$("#jstree").jstree(true).open_node(
						dataNodes[i].Id);
			window.parent.parent.$("#jstree").jstree(true).toggle_node(
					dataNodes[dataNodes.length - 1].Id);
			window.parent.parent.$("#jstree").bind(
					"open_node.jstree",
					function(e, data) {
						for (var i = dataNodes.length - 1; i >= 0; i--) {// alert(i);
																			// alert(dataNodes[i].Id);
							var position = 'inside';
							var parentNode = window.parent.parent.$("#jstree")
									.jstree(true).get_node(
											dataNodes[i].ParentId);
							window.parent.parent.$("#jstree").jstree(true)
									.open_node(dataNodes[i].ParentId);
						}
						/*
						 * if (dataNodes.length - 1 >= 0) {
						 * dataNodes.splice(dataNodes.length -1 , 1);
						 * window.parent.parent.$("#jstree").jstree("deselect_all");
						 * window.parent.parent.$("#jstree").jstree('select_node',
						 * dataNodes[0].Id); }
						 */
						// dataNodes = [];
					});
			window.parent.parent.$("#jstree").jstree('select_node',
					dataNodes[dataNodes.length - 1].Id);
		}

	}, function(fail) {
		alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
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
