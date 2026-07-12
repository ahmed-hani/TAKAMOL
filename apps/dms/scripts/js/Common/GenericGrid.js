var SearchFields = [];
var currentUser = "${se.usercode}";
var isNormalView = true;
var isSimpleView = false;
var isDetailedView = false;
var obj;
var browserInfo = getBrowserInfo();
var isChrome = browserInfo.indexOf("Chrome") != -1 ? true : false;
var isFirefox = browserInfo.indexOf("Firefox") != -1 ? true : false;
var CounterOfNextRow = 0;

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

function GetResourceValue(key)
{
 //TODO FIX IT !!!
 var retVal = key;
 var resource = "resources_" + retVal;
 retVal = $(this).attr(resource);
 return retVal;
}

function BuildULMenu(controlsList, ulMenu, lvl)
{
	
	if(controlsList){
		for (var i = 0; i < controlsList.length; i++)
		{
			if (controlsList[i].ResourceKey == "ExplorerViewer" && (isFirefox || isChrome))
			{
				continue;
			}
			else
			{
				var mainLi = document.createElement("li");
				mainLi.setAttribute("class", "dialog-input-button SeparatorBorder");
				var mainAnchor = document.createElement('a');
				mainAnchor.setAttribute("id", controlsList[i].DKEY);
				$(mainAnchor).text(controlsList[i].CAPTION);
				if((typeof controlsList[i].JSBLOC) != 'object')
					mainLi.setAttribute("onclick", controlsList[i].JSBLOC);
				var mainIcon = document.createElement('i');
				mainIcon.setAttribute("class", "mainGridMenuIcons icon visibleIcon fa fa-lg " + controlsList[i].ICON.split(".")[0]);
				mainIcon.setAttribute("title", controlsList[i].CAPTION);
				$(mainAnchor).append($(mainIcon));
				$(mainLi).append($(mainAnchor));
				if (controlsList[i].CHILDREN.length == 0)
				{
					/*if (controlsList[i].ActionName.toLowerCase() == "newdocument")
					{
						var ulSubMenu = document.createElement('ul');
						ulSubMenu.setAttribute("id", "newdocumentChilds");
						$(ulSubMenu).addClass("ui-menu");
						for (var j = 0; j <= controlsList[i].Childrens.length - 1; j++)
						{
							var subMainLi = document.createElement("li");
							var subMainAnchor = document.createElement('a');
							subMainLi.setAttribute("class", "ui-menu-item");
							subMainAnchor.setAttribute("id", controlsList[i].Childrens[j].ControlId);
							$(subMainAnchor).text(controlsList[i].Childrens[j].ResourceKey);
							subMainLi.setAttribute("onclick", controlsList[i].Childrens[j].JsAction);
							var subMainIcon = document.createElement('i');
							subMainIcon.setAttribute("class", "mainGridMenuIcons icon visibleIcon fa fa-lg"); // +
							$(subMainIcon).append($(imgRenderer(controlsList[i].Childrens[j].Icon)));
							$(subMainIcon).css("float", "left");
							subMainIcon.setAttribute("title", controlsList[i].Childrens[j].ResourceKey);
							$(subMainLi).append($(subMainIcon));
							$(subMainLi).append($(subMainAnchor));
							$(ulSubMenu).append($(subMainLi));
						}
						if (ulSubMenu.innerHTML != "")
						{
							mainLi.setAttribute("onclick", "");
							$(mainLi).append($(ulSubMenu));
						}
					}*/
					$(ulMenu).append($(mainLi));
				}
				else
				{
					
					buildSubMenus(ulMenu, controlsList[i],true);
				}
			}
		}
	}
	else
	{
		var mainLi = document.createElement("li");
		mainLi.setAttribute("class", "dialog-input-button SeparatorBorder");
		$(ulMenu).append($(mainLi));
	}
}

function buildSubMenus(ulMenu, menu,first){

	 var childMenus = menu.CHILDREN;
		
	 var mainLi = document.createElement("li");
	 mainLi.setAttribute("id", "Id12");
	 var mainAnchor = document.createElement('a');
		
	 if(!first)
		 {
		 mainLi.setAttribute("class", "");
		 mainAnchor.setAttribute("class", "newArror");
		 }
		
	 else{
		 mainLi.setAttribute("class", "menu-a-parentA  submenu1 SeparatorBorder gridmenu ");
	
		
	 }
		
	
	 $(mainAnchor).text(menu.CAPTION);
	 var mainIcon = document.createElement('i');
	 mainIcon.setAttribute("class", "mainGridMenuIcons icon fa fa-lg");
	 mainIcon.setAttribute("title", menu.CAPTION);
	 $(mainIcon).css('background-image', 'url(apps/dms/scripts/css/images/'+menu.ICON+')');
	 var ulSubMenu = document.createElement('ul');
	/* ulSubMenu.setAttribute("class","vakata-context");
	*/
	 ulSubMenu.setAttribute("id",name);
		$(ulSubMenu).addClass("vakata-context");
		 /*$(ulSubMenu).addClass("ui-menu menu-a-parent "+name);*/
		
	 // Add the submenus
	 $(childMenus).each(function(){
	  
	  
	  
	  var subAnchor
	  
	  if(this.DKEY)
	  {
		  if (this.CHILDREN && this.CHILDREN.length > 0) {

			buildSubMenus($(ulSubMenu), this)
		} else {
			// alert
			// (this.id.lastIndexOf("-Seperator")+this.id.length);
			if (this.NAME.indexOf("Seprator") != -1) {
				subAnchor = document.createElement('p');
				$(subAnchor).append(
						"<hr class='separator' style='padding-top: 0px !important;width: 100%; margin-bottom: 0px !important;margin-top: 0px !important;'>");
			} else {
				textToDisplay = this.CAPTION;
				subAnchor = document.createElement('a');
				$(subAnchor).text(this.CAPTION);
			}
			var subLi = document.createElement("li");
			subLi.setAttribute("id", "Id" + this.CAPTION);
			$(subLi).addClass("ui-menu-item ");


			if (this.NAME.indexOf("Seprator") != -1) {
				subLi.setAttribute("style","width: 84%;margin-top: 0px;padding-top: 0px !important;padding-left: 11px !important;padding-bottom: 0px !important; height: 1px;  opacity: 0.3;");
			}
		
			
			if((typeof this.JSBLOC != 'object'))
			{
			if(this.JSBLOC.toLowerCase().indexOf('paste') != -1 && pasteItemDisabled == 'true')
			{
				subLi.setAttribute("class", "ui-state-disabled");
			}
			else if((this.JSBLOC.toLowerCase().indexOf('paste') != -1 && pasteFolderId == true) || !this.JSBLOC.toLowerCase().indexOf('paste') != -1)
			{
				subLi.setAttribute("onclick", this.JSBLOC);
			}
			else
			{
				subLi.setAttribute("class", "ui-state-disabled");
			}
			}


			$(subLi).append($(subAnchor));
			$(ulSubMenu).append($(subLi));
		}
	}
	 })
	 //~
	  if(first)
		  $(mainAnchor).append($(mainIcon));
	 $(mainLi).append($(mainAnchor));
	 $(mainLi).append($(ulSubMenu));
	 $(ulMenu).append($(mainLi)); 
	}
//function buildSubMenus(ulMenu, menu){
//
//	var childMenus = menu.Childrens;
//	
//	var mainLi = document.createElement("li");
//	mainLi.setAttribute("id", "Id12");
//	mainLi.setAttribute("class", "dialog-input-button SeparatorBorder");
//	var mainAnchor = document.createElement('a');
//	$(mainAnchor).text(menu.ResourceKey);
//	var mainIcon = document.createElement('i');
//	mainIcon.setAttribute("class", "mainGridMenuIcons icon fa fa-lg");
//	mainIcon.setAttribute("title", menu.ResourceKey);
//	$(mainIcon).css('background-image', 'url(apps/dms/scripts/css/images/'+menu.Icon+')');
//	var ulSubMenu = document.createElement('ul');
//	ulSubMenu.setAttribute("id", "DocumentActionsOptionsList");
//	$(ulSubMenu).addClass("ui-menu DocumentActionsOptionsList");
//	
//	
//	//Add the submenus
//	$(childMenus).each(function(){
//		var subAnchor
//		if(this.id)
//			{
//				if(this.id.endsWith("-Seperator")){
//					subAnchor = document.createElement('p');
//					$(subAnchor).append("<hr class='separator'>");
//				}else{
//					textToDisplay=this.text;
//					 subAnchor = document.createElement('a');
//					 $(subAnchor).text(this.text);
//				}
//				 var subLi = document.createElement("li");
//				 subLi.setAttribute("id", "Id"+this.ResourceKey);
//				 $(subLi).addClass("ui-menu-item submenu1 menuSeparator");
//				 subLi.setAttribute("onclick", this.JsAction);
//				 
//		
//				 
//				 $(subLi).append($(subAnchor));
//				 $(ulSubMenu).append($(subLi));
//			}
//	
//	})
//	//~
//	
//	$(mainAnchor).append($(mainIcon));
//	$(mainLi).append($(mainAnchor));
//	$(mainLi).append($(ulSubMenu));
//	$(ulMenu).append($(mainLi));	
//}

function PrintButton_GridX() {
	var ifrm = document.getElementById('DataTableDiv');
	ifrm.contentWindow.PrintButton_Grid();
    //$($(".buttons-print")[0]).click();
}

function BuildMoreOptionsButton(ulMenu)
{
	var mainLi = document.createElement("li");
	mainLi.setAttribute("id", "MoreDropdown");
	mainLi.setAttribute("class", "dialog-input-button SeparatorBorder");
	var mainAnchor = document.createElement('a');
	$(mainAnchor).text(resources_More);
	var mainIcon = document.createElement('i');
	mainIcon.setAttribute("class", "mainGridMenuIcons icon fa fa-lg MoreIcon");
	mainIcon.setAttribute("title", "More Options");
	var ulSubMenu = document.createElement('ul');
	ulSubMenu.setAttribute("id", "MoreOptionsList");
	$(ulSubMenu).addClass("ui-menu MoreOptionsList");
	$(mainAnchor).append($(mainIcon));
	$(mainLi).append($(mainAnchor));
	$(mainLi).append($(ulSubMenu));
	$(ulMenu).append($(mainLi));
    $("li#MoreDropdown").hover(function () {
        var moreDropdownWidth = $("ul#MoreOptionsList").clientWidth;
        var moreDropdownLeft = $("ul#MoreOptionsList").offset().left;
        $('ul:first', this).css("position", "fixed");
        $('ul:first', this).css("left", (moreDropdownWidth + moreDropdownLeft) + "px");
    }, function () {
    });
}

function RefreshToolbar()
{
	
	var moreChildNodes = document.getElementById("MoreOptionsList");
	// MMA
	if (moreChildNodes != null)
	{
		var moreChildNodes = document.getElementById("MoreOptionsList").childNodes;
		var moreButton;
		
		if($("#MoreDropdown") == undefined)
		{
			moreButton = $("#MoreDropdown").detach();	
		}
		
		for (var i = 0; i <= moreChildNodes.length - 1; i++)
		{
			$(moreChildNodes[i]).addClass("dialog-input-button");
			$(moreChildNodes[i]).addClass("SeparatorBorder");
			$(moreChildNodes[i]).removeClass("MoreOptionsItem");
			$(moreChildNodes[i]).removeClass("ui-menu-item");
			$(moreChildNodes[i]).find("i").addClass("mainGridMenuIcons");
			$(moreChildNodes[i]).find("i").removeClass("ui-icon");
			$(moreChildNodes[i]).find("a").removeClass("MoreOptionsAnchor");
			$("#mainMenu").append(moreChildNodes[i]);
		}
		var i = 0;
		while (moreChildNodes.length > i)
		{
			$(moreChildNodes[0]).addClass("dialog-input-button");
			$(moreChildNodes[0]).addClass("SeparatorBorder");
			$(moreChildNodes[0]).removeClass("MoreOptionsItem");
			$(moreChildNodes[0]).removeClass("ui-menu-item");
			$(moreChildNodes[0]).find("i").addClass("mainGridMenuIcons");
			$(moreChildNodes[0]).find("i").removeClass("ui-icon");
			$(moreChildNodes[0]).find("a").removeClass("MoreOptionsAnchor");
			$("#mainMenu").append(moreChildNodes[0]);
			i++;
			// moreChildNodes =
			// document.getElementById("MoreOptionsList").childNodes;
		}
		
		if( moreButton)
		{
			$("#mainMenu").append(moreButton);
		}
			
		ResizeToolbarButtons();
	}
}

function ResizeToolbarButtons()
{
	var toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	if($("#MoreDropdown") != undefined)
	{
		$("#MoreDropdown").css("display", "block");
	}
	
	var menuChildNodes = document.getElementById("mainMenu").childNodes;
	while (toolbarHeight > 42)
	{
		if (menuChildNodes.length > 1)
		{
			$(menuChildNodes[menuChildNodes.length - 2]).removeClass("dialog-input-button");
			$(menuChildNodes[menuChildNodes.length - 2]).removeClass("SeparatorBorder");
			$(menuChildNodes[menuChildNodes.length - 2]).addClass("ui-menu-item MoreOptionsItem");
			$(menuChildNodes[menuChildNodes.length - 2]).find("i").removeClass("mainGridMenuIcons");
			$(menuChildNodes[menuChildNodes.length - 2]).find("i").addClass("ui-icon");
			$(menuChildNodes[menuChildNodes.length - 2]).find("a").addClass("MoreOptionsAnchor");
			$("#MoreOptionsList").prepend(menuChildNodes[menuChildNodes.length - 2]);
			menuChildNodes = document.getElementById("mainMenu").childNodes;
			toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
		}
      		else {
            	     break;
        	}
	}
	if (document.getElementById("MoreOptionsList").childNodes.length > 0) 
	{
		$("#MoreDropdown").css("display", "block");
	}
	else 
	{
		$("#MoreDropdown").css("display", "none");
	}
}

function BuildToolbarButtons(toolbarControls2)
{
	var i;
	var ulMenu = document.createElement('ul');
	ulMenu.setAttribute("class", "menu mainMenu");
	ulMenu.setAttribute("id", "mainMenu");
	var lvl = 1;
	if(toolbarControls2)
	BuildULMenu(toolbarControls2, ulMenu, lvl);
	else 
	BuildULMenu(toolbarControls, ulMenu, lvl);
	//BuildMoreOptionsButton(ulMenu);
	if (ulMenu.innerHTML == "")
	{
		$("#ToolBarDiv").hide();
		$("#views").hide();
	}
	else
	{
		$("#buttonsAction").prepend($(ulMenu));
		$("#ToolBarDiv").show();
		$("#views").show();
	}
	$('.menu').jqsimplemenu();
}

var viewIdOld;

function SaveOldValue(obj)
{
    viewIdOld = $(obj).val();
}

var menuItems;
var specificMenu;
var customMenuObject = [];
var sameItemClick;
var firstClick = false;
var table;


//--------------Search AJD Updated -----------------//
function BuildDynamicSearchGrid(data,folderId){

	
	var columns = [];
	var renderCol = [];
        var rows_selected = [];
	var customMenu = [];
	var orderIndex = 0;
	var ordering = "desc";
	var createdVisibility = true;
	
	
	//Get the headers
	$.ajax({
        type: "POST",
        url: "GetDMSRecords",
        
        data: {
        	DBName:"dPortal",
        	TableName:data.tableName,
        	MaxRows: 1
    		},
        dataType: "xml",
        FieldList: "min",
        success: function(retVal){
        	
            var html = '';
            html += "<thead><tr class='Header'>";
            html += '<th><input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox"></th>';
            html += '<th></th>';
            html += '<th></th>';
            
            
            var rec = $(retVal).find("record")[0].children;
            $(rec).each(function(index){
            	if(!$(this).attr("plain_label")){
                	var fieldLabel = $(this).attr("label");
                	if(fieldLabel != "" && fieldLabel != "min" && fieldLabel != undefined && fieldLabel != "CSUKFIELD"){
                		html += "<th DBFIELD="+$(this).prop('tagName')+">" + fieldLabel + "</th>";
                	}
            	}
            	renderCol.push(index + 1);
            });
            
            html += "</tr></thead><tbody>";
            
    	    html += '</tbody>';
    	    $('#DataTable123').html(html);
    	    
    	    BuildDataTableSearch(data,folderId);
        },
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
        }
    });
    
    
}

function BuildDataTableSearch(data,folderId){

	var rows_selected = [];
	table = $('#DataTable123').DataTable({
		"bJQueryUI": true, 
	    "processing": true,
	    "pagingType": "input",
	    "language": {
            "sSearch": " " + resources_Search + " ",
            "zeroRecords": resources_NoMatchingRecordsFound,
            "info": resources_Of + " _TOTAL_ " + resources_PagingItems,
            "infoFiltered": resources_Of + " _TOTAL_ " + resources_PagingItems,
            "sLengthMenu": " _MENU_ ",
            "infoEmpty": resources_ShowingZeroEntries,
            "sEmptyTable": resources_NoDataInTable,
            //"sProcessing": "<img src='Style/" + imagePath + "/Resources/Images/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
            oPaginate: {
                "sFirst": "",
                "sLast": "",
                "sNext": "",
                "sPrevious": ""
            }
        },
        
	    "serverSide": true,
	    "ajax":  "DMSC?Count=yes&lang=EN&folderId="+folderId+"&TableName="+data.tableName+"&querySearchData="+escape(data.query)+"&s_cmd=getdatatablerecordssearch",

	    dom: '<"top">rt<"bottom">ilBp<"clear">',
	    //"bDestroy": true,
	      "scrollY": "70vh",
	 //     "scrollCollapse": false,
	      

        createdRow: function (row, data, index)
		{
			var listPermission = "0x7fffffffffffffff";
			if (typeof (data.PermMask) == "undefined" || typeof (listPermission) == "undefined" || listPermission == '' || listPermission.toLowerCase() != data.PermMask)
			{
				$(row).addClass("hasCustomMenu");
			}
			else
			{
				$(row).addClass("hasmenu");
				$(document).contextmenu(
				{
					delegate: ".hasmenu",
					menu: menuItems,
					select: function (event, ui)
					{
						window[ui.cmd]();
					},
					beforeOpen: function (event, ui)
					{
						var rowData = table.row(".selected").data();
						var checkedOutUser = rowData.CheckoutUser;
						if(!rowData.FileRef)
							$(document).contextmenu("enableEntry", "ViewDocumentGrid", false);
						else
							$(document).contextmenu("enableEntry", "ViewDocumentGrid", true);
							
						if (checkedOutUser == "")
						{
							$(document).contextmenu("enableEntry", "CheckIn_Click", false);
							$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
							$(document).contextmenu("enableEntry", "CheckOut_Click", true);
							$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
							$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
							$(document).contextmenu("enableEntry", "Delete_Document", true);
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
									$(document).contextmenu("enableEntry", "CheckIn_Click", false);
									$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
									$(document).contextmenu("enableEntry", "CheckOut_Click", true);
									$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
									$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
									$(document).contextmenu("enableEntry", "Delete_Document", true);
								}
								else
								{
									if (retVal.d != currentUser)
									{
										$(document).contextmenu("enableEntry", "CheckIn_Click", false);
										$(document).contextmenu("enableEntry", "CheckOut_Click", false);
										$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
										$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
										$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
										$(document).contextmenu("enableEntry", "Delete_Document", false);
									}
									else
									{
										$(document).contextmenu("enableEntry", "CheckOut_Click", false);
										$(document).contextmenu("enableEntry", "CheckIn_Click", true);
										$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
										$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
										$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
										$(document).contextmenu("enableEntry", "Delete_Document", true);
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
								$(document).contextmenu("enableEntry", "CheckIn_Click", false);
								$(document).contextmenu("enableEntry", "CheckOut_Click", false);
								$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
								$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
								$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
								$(document).contextmenu("enableEntry", "Delete_Document", false);
							}
							else
							{
								$(document).contextmenu("enableEntry", "CheckOut_Click", false);
								$(document).contextmenu("enableEntry", "CheckIn_Click", true);
								$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
								$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
								$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
								$(document).contextmenu("enableEntry", "Delete_Document", true);
							}
						}
					}
				});
			}
			
			$('td', row).eq(1).html(imgRenderer(data.DocIcon, data.CheckoutUser));
		},
	    columnDefs: [{
 			'targets': 0,
 			'searchable': false,
 			'orderable': false,
 			'className': 'dt-body-center checkBoxWidth',
 			'render': function (data, type, full, meta)
 			{
 				return '<input type="checkbox">';
 			}
 		},
 		{
	 		'targets': 1,
	 		'searchable': false,
	 		'orderable': false,
	 		'className': 'dt-body-center checkBoxWidth',
	 		'render': function (data, type, full, meta)
	 		{
	 			
	 			if(full["Icon"])
					/*	return "<span style='display:none;'>" + full["ContentTypeId"] + "</span>";
					else*/					
						return "<span style='display:none;'>" + full["DocIcon"] + "</span>";
	 			else
	 				return "";
					
				
	 		}
 		},
 		{
			"orderable": false,
			'searchable': false,
			"targets": 2,
			'render': function (data, type, full, meta){

				if(full["FileRef"]){
					var DBName = full["DBName"];
					var tableName = full["TableName"];
					var code = full["UniqueId"].split("%%")[1];
					
				//	return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButtonDynamic(\""+DBName+"\", \""+tableName+"\", \""+code+"\");'><i title='" + resources_Preview + "' class=\"fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
					return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButton(\""+DBName+"\", \""+tableName+"\", \""+code+"\");'><i title='" + resources_Preview + "' class=\"icon fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
				}
				else{
					return "";
				}
				
				
			}
		},
		{
			"orderable": false,
			'searchable': false,
			"targets": 2,
			'render': function (data, type, full, meta){

				if(full["FileRef"]){
					var DBName = full["DBName"];
					var tableName = full["TableName"];
					var code = full["UniqueId"].split("%%")[1];
					
				//	return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButtonDynamic(\""+DBName+"\", \""+tableName+"\", \""+code+"\");'><i title='" + resources_Preview + "' class=\"fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
					return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButton(\""+DBName+"\", \""+tableName+"\", \""+code+"\");'><i title='" + resources_Preview + "' class=\"icon fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
				}
				else{
					return "";
				}
				
				
			}
		}
	    
	    ]

	});
	
	 /*  // Handle click on "Select all" control
	   $('#SelectAllCheckBox').on('click', function(){
		   console.log("SelectAllCheckBox");
	      // Check/uncheck all checkboxes in the table for the current page
	      var rows = table.rows({ 'search': 'applied' , 'page': 'current'}).nodes();
	      $('input[type="checkbox"]', rows).prop('checked', this.checked);
	   });*/
	
	
	   $('#SelectAllCheckBox').on('click', function (e) {
	        if (this.checked) {
	            $('#DataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
	        } else {
	            $('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
	        }
	        // Prevent click event from propagating to parent
	        e.stopPropagation();
	    });
	   // Handle click on checkbox to set state of "Select all" control
		$('#DataTable123 tbody').on('click', 'input[type="checkbox"]', function (e){
			
			var $row = $(this).closest('tr');
			var data = table.row($row).data();
			$row.addClass('selected');
			var rowId = data[0];
			// Determine whether row ID is in the list of selected row IDs
			var index = $.inArray(rowId, rows_selected);
			// If checkbox is checked and row ID is not in list of selected row IDs
			if (this.checked && index === -1)
			{
				rows_selected.push(rowId);
				// Otherwise, if checkbox is not checked and row ID is in list of
				// selected row IDs
			}
			else if (!this.checked && index !== -1)
			{
				rows_selected.splice(index, 1);
			}
			if (this.checked)
			{
				$row.addClass('selected');
			}
			else
			{
				$row.removeClass('selected');
			}
			updateSelectAllCheckBox();
			e.stopPropagation();
		});
		
		$('#DataTable123').on('mousedown', 'tbody td, thead th:first-child', function (e)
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
														$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
													}
													else
													{
														$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
														$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
														$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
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
												$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
											}
											else
											{
												$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
												$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
												$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
												$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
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
						// var folderId = getQuerystring("id");
						// var folderId =
						// "710d8001-ce44-44ad-9163-165de6097449";
						if (data != "undefined" && data != null)
						{
							$("#fileId").val(UniqueIdParser(data.UniqueId));
							$("#filePath").val(data.FileRef);
							$("#folderId").val(data.nodeId);
							sameItemClick = $(this).parent().closest('tr').hasClass('selected') && table.rows('.selected').data().length == 1;
							if ($("#PreviewDiv").is(":visible") && !sameItemClick)
							{
								// window.parent.showLoading();
								LoadProperties();
								//SelectPropertiesTab();
								
							}
							if (!$("#PreviewDiv").is(":visible"))
							{
								firstClick = true;
							}
						}
					}
					if (!$(this).children().is("input[type='checkbox']"))
					{
						$('#DataTable123 tbody input[type="checkbox"]:checked').trigger('click');
						$(this).parent().find('input[type="checkbox"]').trigger('click');
					}
					// var folderId = getQuerystring("folderId");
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
				});
}


//--------------------------------Search End=------------------------------//


function buildDynamicGrid(tableName,folderId){
	
	
	var columns = [];
	var renderCol = [];
	var customMenu = [];
	var orderIndex = 0;
	var ordering = "desc";
	var createdVisibility = true;
	
	var headCount = $('.Header th').length;
	$('#DataTableDiv').show();
    ResizeDataTableDiv();
	   
}

function ExpandComments(obj) {
	
    //var rowItem = table.rows('.selected').data()[0];
    var tr = $(obj.parentElement.parentElement);
	//var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();
	 var row = $('#DataTableDiv')[0].contentWindow.table.row(tr);
   // var row = table.row(tr);
    if (row.child.isShown()) {
        // This row is already open - close it
        row.child.hide();
        tr.children()[0].setAttribute("class", "CommentRow");
        tr.children()[2].children['1'].src = "apps/dms/scripts/css/images/toggle_plus.svg";
        tr.children()[2].children['1'].title = resources_ShowComment;
    }
    else {
        // Open this row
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
    		
    	for (var key in rowData) {
    
    			
    			 newtr = document.createElement("tr"); 
     	    	
     	    	tdField = document.createElement("td");
     	    	tdValue = document.createElement("td");
     	    	
     	    	//tdField.appendChild(bullet);
     	    	//tdField.innerHTML="<i class='icon-bullet'></i>"+expandArray[int].Field;	    	
     	    	//tdValue.innerHTML=expandArray[int].value;
     
     	    	tdField.innerHTML="<i class='icon-bullet'></i> "+ key ;	    	
     	    	tdValue.innerHTML=rowData[key];
     	    	
     	    	newtr.appendChild(tdField);
     	    	newtr.appendChild(tdValue);
     	    	
     	    	if(toggle){
     	    		tableBody.appendChild(newtr);
     	    		toggle = false;
     	    	}
     	    	else{
     	    		tableBody2.appendChild(newtr);
     	    		toggle = true;
     	    	}
  
    			
    		
    		
	    	
	    	
	    	
		}  	


    	tableExpand.appendChild(tableBody);
    	tableExpand2.appendChild(tableBody2);
    	leftDiv.appendChild(tableExpand);
    	rightDiv.appendChild(tableExpand2);
    	thumbDiv.innerHTML= "<img id='thumbDoc"+row[0][0]+"' src='temp/DocMapCSDOCS.dPortal-2189/mainview/2_1.png' style=' border: 1px; border-style: solid;border-color: #00AE8D; float: left ;margin: 15px; height: 110px; width: 100px;'/>";
    	thumbDiv.innerHTML+= "<img id='popupImage"+row[0][0]+"' src='temp/DocMapCSDOCS.dPortal-2189/mainview/2_1.png' style=' display:none; width :300px; height:340px ;border: 1px; border-style: solid;border-color: #00AE8D;'/>";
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
		    	
		    	console.log( window.innerWidth);
		    	console.log( window.innerHeight);
		    	console.log( event.pageX);
		    	 console.log( event.pageY);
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

function ExpandOrLocation(type,data){
	if(type == "searchFolders" || type == "savedsearchfolder")
	{
		return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='OpenLocation_Click();' />";
		
	}
		
	if(type == "recent" || type == "search" || type == "savedsearch" )
		return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocation(\""+data+"\");' />";
	else
		return "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />"
	
		
		
}

function BuildGrid(dataSource)
{
	var columns = [];
	var renderCol = [];
	var rows_selected = [];
	var customMenu = [];
	var orderIndex = 0;
	var ordering = "desc";
	var createdVisibility = true;
	columns.push(
	{
		"title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox">',
		"data": '',
		"DataType": ''
	});
	for (var i = 0; i < dataSource.ColumnsHeader.length; i++)
	{
		columns.push(
		{
			"title": dataSource.ColumnsHeader[i].Name,
			"data": dataSource.ColumnsHeader[i].Value,
			"DataType": dataSource.ColumnsHeader[i].Type
		});
		if (typeof (orderingField) == "undefined" || orderingField == "")
		{
			orderingField = "Modified";
		}
		if (dataSource.ColumnsHeader[i].Value == orderingField)
		{
			orderIndex = i + 1;
			ordering = "desc";
			createdVisibility = !dataSource.ColumnsHeader[i].Hidden;
		}
		renderCol.push(i + 1);
	}
	table = $('#DataTable').DataTable(
	{
		data: dataSource.DataSource,
		columns: columns,
		
		createdRow: function (row, data, index)
		{
			var listPermission = "0x7fffffffffffffff";
			if (typeof (data.PermMask) == "undefined" || typeof (listPermission) == "undefined" || listPermission == '' || listPermission.toLowerCase() != data.PermMask)
			{
				$(row).addClass("hasCustomMenu");
			}
			else
			{
				$(row).addClass("hasmenu");
				$(document).contextmenu(
				{
					delegate: ".hasmenu",
					menu: menuItems,
					select: function (event, ui)
					{
						window[ui.cmd]();
					},
					beforeOpen: function (event, ui)
					{
						var rowData = table.row(".selected").data();
						var checkedOutUser = rowData.CheckoutUser;
						if(!rowData.FileRef)
							$(document).contextmenu("enableEntry", "ViewDocumentGrid", false);
						else
							$(document).contextmenu("enableEntry", "ViewDocumentGrid", true);
							
						if (checkedOutUser == "")
						{
							$(document).contextmenu("enableEntry", "CheckIn_Click", false);
							$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
							$(document).contextmenu("enableEntry", "CheckOut_Click", true);
							$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
							$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
							$(document).contextmenu("enableEntry", "Delete_Document", true);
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
									$(document).contextmenu("enableEntry", "CheckIn_Click", false);
									$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
									$(document).contextmenu("enableEntry", "CheckOut_Click", true);
									$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
									$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
									$(document).contextmenu("enableEntry", "Delete_Document", true);
								}
								else
								{
									if (retVal.d != currentUser)
									{
										$(document).contextmenu("enableEntry", "CheckIn_Click", false);
										$(document).contextmenu("enableEntry", "CheckOut_Click", false);
										$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
										$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
										$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
										$(document).contextmenu("enableEntry", "Delete_Document", false);
									}
									else
									{
										$(document).contextmenu("enableEntry", "CheckOut_Click", false);
										$(document).contextmenu("enableEntry", "CheckIn_Click", true);
										$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
										$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
										$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
										$(document).contextmenu("enableEntry", "Delete_Document", true);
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
								$(document).contextmenu("enableEntry", "CheckIn_Click", false);
								$(document).contextmenu("enableEntry", "CheckOut_Click", false);
								$(document).contextmenu("enableEntry", "DiscardCheckout_Click", false);
								$(document).contextmenu("enableEntry", "Grid_ManagePermissions", false);
								$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", false);
								$(document).contextmenu("enableEntry", "Delete_Document", false);
							}
							else
							{
								$(document).contextmenu("enableEntry", "CheckOut_Click", false);
								$(document).contextmenu("enableEntry", "CheckIn_Click", true);
								$(document).contextmenu("enableEntry", "DiscardCheckout_Click", true);
								$(document).contextmenu("enableEntry", "Grid_ManagePermissions", true);
								$(document).contextmenu("enableEntry", "Grid_EditProperties_Click", true);
								$(document).contextmenu("enableEntry", "Delete_Document", true);
							}
						}
					}
				});
			}
			$('td', row).eq(1).html(imgRenderer(data.DocIcon, data.CheckoutUser,data.nodeType));
		},
		scrollX: true,
		scrollCollapse: false,
		scrollY: "calc(100% - (40px))",
		bAutoWidth: false,
		deferRender: true,
		bLengthChange: false,
		
		pageLength: 20,
		order: [
			[orderIndex, ordering]
		],
		responsive: false,"pagingType": "input",
		"language": {
            "sSearch": " " + resources_Search + " ",
            "zeroRecords": resources_NoMatchingRecordsFound,
            "info": " _TOTAL_ "+resources_Of + " _TOTAL_ " + resources_PagingItems,
            "infoFiltered": "_START_"+resources_Of + " _TOTAL_ " + resources_PagingItems,
            "sLengthMenu": " _MENU_ ",
            "infoEmpty": resources_ShowingZeroEntries,
            "sEmptyTable": resources_NoDataInTable,
            //"sProcessing": "<img src='Style/" + imagePath + "/Resources/Images/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
            oPaginate: {
                "sFirst": "",
                "sLast": "",
                "sNext": "",
                "sPrevious": ""
            }
        },
		columnDefs: [
		{
			'className': 'fixingWidth',
			"autoWidth": false,
			"bAutoWidth": false,
			"width" : "150px", 
			render: function (data, type, row, meta)
			{
				
				if(data)
				if(data.length>=20)
					return "<p title='"+data+"'>"+data.substring(0, 20) +"...</p>";
				else
					return data;
				
				var searchedVal = "";
				for (var i = 0; i < SearchFields.length; i++)
				{
					var fieldName = (meta.settings.aoColumns[meta.col].data == "LinkFilename") ? "FileLeafRef" : meta.settings.aoColumns[meta.col].data;
					if (SearchFields[i].FieldName == fieldName)
					{
						if (SearchFields[i].Operator == "Eq" || SearchFields[i].Operator == "Contains" || SearchFields[i].Operator == "BeginsWith")
						{
							searchedVal = SearchFields[i].FieldValue;
						}
						break;
					}
				}
				switch (meta.settings.aoColumns[meta.col].DataType)
				{
				case "DateOnly":
					return dateOnlyRenderer(data, searchedVal);
					break;
				case "DateTime":
					return dateRenderer(data, searchedVal);
					break;
				case "User":
					return userParser(data, searchedVal);
					break;
				case "Choice":
					return choiceParser(data, searchedVal);
					break;
				case "Icon":
					if ((typeof (row.DocIcon) == "undefined"))
					{
						return "<span style='display:none;'>" + row.ContentTypeId + "</span>";
					}
					else
					{
						return "<span style='display:none;'>" + row.DocIcon + "</span>";
					}
					// <i title=\"Preview\"
					// class=\"nav-preview\"
					// onclick='NavigateFormGridButton();togglePreview=true;'
					// ></i>";
					// return "<img/><i
					// title=\"Preview\"
					// class=\"nav-preview\"
					// onclick='NavigateFormGridButton();togglePreview=true;'
					// ></i>";
					break;
				case "Computed":
					var parseVal = nameParser(data, searchedVal);
					if (meta.settings.aoColumns[meta.col].title == resources_Name || meta.settings.aoColumns[meta.col].title == "Name")
					{
						var docIconVal = "";
						if (row.DocIcon == null || row.DocIcon == "Undefined")
						{
							return parseVal;
						}
						// return "<a href='#'
						// onclick=\"return
						// openDocument(this,event,'" +
						// UniqueIdParser(row.UniqueId)
						// + "','" +
						// row.DocIcon.toLowerCase() +
						// "','" + row.PermMask + "');
						// return false;\" >" + parseVal
						// + "</a>";
						var permMask = row.PermMask;
						// var HasOpenPerm = false;
						// if (menuItems != "") {
						// $.each(menuItems, function
						// (index, value) {
						// if (value.cmd ==
						// "ViewDocument_Click") {
						// HasOpenPerm = true;
						// }
						// });
						// }
						if (typeof (permMask) == "undefined")
						{
							permMask = "0x7FFFFFFFFFFFFFFF";
						}
						// if (IsImage(row.DocIcon) ||
						// row.DocIcon.toLowerCase() ==
						// "pdf" ||
						// row.DocIcon.toLowerCase() ==
						// "txt") {
						// return "<a href='#'
						// style='text-decoration:
						// underline !important;'
						// onclick=\"window.open('" +
						// currentWebURL.split('/')[0] +
						// "//" +
						// currentWebURL.split('/')[2] +
						// "/" + nameParser(row.FileRef,
						// "") + "');\" >" + parseVal +
						// "</a>";
						// } else {
						// return "<a href='" +
						// currentWebURL.split('/')[0] +
						// "//" +
						// currentWebURL.split('/')[2] +
						// "/" + nameParser(row.FileRef,
						// "") + "'
						// style='text-decoration:
						// underline !important;'
						// onclick=\"return DispEx(this,
						// event, 'TRUE', 'FALSE',
						// 'FALSE',
						// 'SharePoint.OpenDocuments.3',
						// '1',
						// 'SharePoint.OpenDocuments',
						// '', '', '', '1', '0', '0', '"
						// + permMask + "'); return
						// false;\" >" + parseVal +
						// "</a>";
						// }
						if(data.length>=20)
							return "<a href='#' style='text-decoration: underline !important;' onclick=\"openDocument(this,event,'" + row.UniqueId + "','" + row.DocIcon.toLowerCase() + "','" + permMask + "');\" >" +"<p title='"+data+"'>"+data.substring(0, 20) +"...</p>" + "</a>";
						else
							
							return "<a href='#' style='text-decoration: underline !important;' onclick=\"openDocument(this,event,'" + row.UniqueId + "','" + row.DocIcon.toLowerCase() + "','" + permMask + "');\" >" + parseVal + "</a>";
					}
					else if (meta.settings.aoColumns[meta.col].title.toLowerCase() == resources_FileSize.toLowerCase())
					{
						parseVal = Math.round(parseInt(parseVal) / 1000);
					}
					return parseVal;
					break;
				case "Path":
					return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButton();'><i title='" + resources_Preview + "' class=\"icon fa fa-lg  GreyViewIcon GridIconLeft\"></i></a><span id='separator'><div></div></span><a href=\"#\" onclick=\"OpenLocation_Click();\"><img title='" + resources_GoToLocation + "' src='apps/dms/scripts/css/images/GoToLocation.svg' /></a>";
					break;
				case "FolderPath":
					return "<a href=\"#\" onclick=\"OpenLocation_Click();\"><img title='" + resources_GoToLocation + "' src='apps/dms/scripts/css/images/GoToLocation.svg' /></a>";
					break;
				case "Preview":
					if(row.FileRef)
					return "<a class='GridPreviewIcon' href=\"#\" onclick='togglePreview=true;NavigateFormGridButton();'><i title='" + resources_Preview + "' class=\"icon fa fa-lg GreyViewIcon GridIconLeft\"></i></a>";
					else
					return "<div></div>";
					break;
				case "RouteActions":
					return "<span class='GridIconSpan' onclick=\"RedirectToClose('" + row.RouteId + "');\" ><i title='Close Route' class='icon -lg CloseIcon'></i></span><span id='separator'><div></div></span><span class='GridIconSpan' onclick=\"RouteAgain('" + row.RouteId + "','" + row.RouteDocumentId + "');\" ><i title='Route' class='fa fa-lg ContextMenu-Route'></i></span><span id='separator'><div></div></span><span class='GridIconSpan' onclick=\"ReplyRoute('" + row.RouteId + "');\" ><i title='Reply' class='icon fa fa-lg ReplyIcon'></i></span><span id='separator'><div></div></span><span class='GridIconSpan' onclick=\"ViewInViewer('" + row.RouteDocumentId + "');\" ><i title='View' class='icon fa fa-lg ViewIcon'></i></span><span id='separator'><div></div></span><span class='GridIconSpan' onclick=\"StartVisualTracking('" + row.RouteUniqueId + "');\"><i title='Visual Tracking' class='icon fa fa-lg Tracking'></i></span>";
					break;
				case "Editor":
					if (data == null || typeof (data) == "undefined")
					{
						return "";
					}
					if (data.indexOf("|") > -1)
					{
						return data.split("|")[1];
					}
					return data;
					break;
				case "Author":
					if (data == null || typeof (data) == "undefined")
					{
						return "";
					}
					if (data.indexOf(";") > -1)
					{
						return data.split(";")[1];
					}
					return data;
					break;
				case "fileRef":
					var parseVal = nameParser(data, "");
					return parseVal;
					break;
				case "File":
					var parseVal = nameParser(data, searchedVal);
					if (meta.settings.aoColumns[meta.col].title == resources_Name || meta.settings.aoColumns[meta.col].title == "Name")
					{
						var docIconVal = "";
						if (row.DocIcon == null || row.DocIcon == "Undefined")
						{
							return parseVal;
						}
						var permMask = row.PermMask;
						if (permMask == "Undefined")
						{
							permMask = "0x7FFFFFFFFFFFFFFF";
						}
						// if (IsImage(row.DocIcon) ||
						// row.DocIcon.toLowerCase() ==
						// "pdf" ||
						// row.DocIcon.toLowerCase() ==
						// "txt") {
						// return "<a href='#'
						// style='text-decoration:
						// underline !important;'
						// onclick=\"window.open('" +
						// currentWebURL.split('/')[0] +
						// "//" +
						// currentWebURL.split('/')[2] +
						// "/" + nameParser(row.FileRef,
						// "") + "');\" >" + parseVal +
						// "</a>";
						// } else {
						// return "<a href='" +
						// currentWebURL.split('/')[0] +
						// "//" +
						// currentWebURL.split('/')[2] +
						// "/" + nameParser(row.FileRef,
						// "") + "'
						// style='text-decoration:
						// underline !important;'
						// onclick=\"return DispEx(this,
						// event, 'TRUE', 'FALSE',
						// 'FALSE',
						// 'SharePoint.OpenDocuments.3',
						// '1',
						// 'SharePoint.OpenDocuments',
						// '', '', '', '1', '0', '0', '"
						// + permMask + "'); return
						// false;\" >" + parseVal +
						// "</a>";
						// }
						return "<a href='#' style='text-decoration: underline !important;' onclick=\"openDocument(this,event,'" + row.UniqueId + "','" + row.DocIcon.toLowerCase() + "','" + permMask + "');\" >" + parseVal + "</a>";
						// return "<a href='" +
						// currentWebURL + "/" +
						// currentListPath + "/" + data
						// + "'
						// onclick=\"DispEx(this,event,'TRUE','FALSE','FALSE','SharePoint.OpenDocuments.2','0','SharePoint.OpenDocuments','','','','1','1','0','0x7fffffffffffffff')\"
						// >" + parseVal + "</a>";
					}
					return parseVal;
					break;
				default:
					if (data == "Undefined" || data == null)
					{
						return "";
					}
					if (meta.settings.aoColumns[meta.col].data == "Modified_x0020_By" || meta.settings.aoColumns[meta.col].data == "Created_x0020_By")
					{
						return userParser(data, searchedVal);
					}
					return highlightText(data, searchedVal);
					break;
				}
				

			},
			targets: renderCol
		},
		{
			'targets': 0,
			'searchable': false,
			'orderable': false,
			'className': 'dt-body-center checkBoxWidth',
			'render': function (data, type, full, meta)
			{
				return '<input type="checkbox">';
			}
		},
		{
			"orderable": false,
			"targets": [0, 2]
		},
		{
			"targets": orderIndex,
			"orderable": true,
			"visible": createdVisibility
		}]
	});
	// Adding filters
	var headRow = document.createElement('tr');
	headRow.setAttribute("id", "FilterRow");
	var firstHeaderRow = $('tr', table.table().header());
	$(headRow).append($(document.createElement('th')));
	for (var i = 0; i < dataSource.ColumnsHeader.length; i++)
	{
		var inputElement = document.createElement('input');
		var thRow = document.createElement('th');
		if (i > 1 && i < dataSource.ColumnsHeader.length)
		{
			if (dataSource.ColumnsHeader[i].Value == orderingField)
			{
				if (!dataSource.ColumnsHeader[i].Hidden)
				{
					inputElement.setAttribute("id", dataSource.ColumnsHeader[i].Value + "_Filter");
					inputElement.setAttribute("type", "text");
					inputElement.setAttribute("class", "dialog-input-text");
					inputElement.setAttribute("colIndex", i);
					$(thRow).append($(inputElement));
					$(headRow).append($(thRow));
				}
			}
			else
			{
				inputElement.setAttribute("id", dataSource.ColumnsHeader[i].Value + "_Filter");
				inputElement.setAttribute("type", "text");
				inputElement.setAttribute("class", "dialog-input-text");
				inputElement.setAttribute("colIndex", i);
				$(thRow).append($(inputElement));
				$(headRow).append($(thRow));
			}
		}
		else
		{
			$(headRow).append($(thRow));
		}
	}
	$(headRow).insertAfter(firstHeaderRow);
	$("input[id$='Filter']").on('input', function ()
	{
		$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		FilterByColumnIndex($(this).attr("colIndex"), $(this).val());
	});
	var toggleFilter = true;
	$("#ToggleFilter").click(function ()
	{
		if (toggleFilter)
		{
			$("#FilterRow").hide();
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollHead").css("height", "30px");
			toggleFilter = !toggleFilter;
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").addClass("NoFilter");
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").css({'height':''});
			var style= $(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").attr('style');
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").css('cssText',style+'height: calc(100% - 40px);')
		}
		else
		{
			$("#FilterRow").show();
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollHead").css("height", "60px");
			toggleFilter = !toggleFilter;
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").removeClass("NoFilter");
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").css({'height':''});
			var style= $(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").attr('style');
			$(".GenericGridMainContainer .dataTables_wrapper .dataTables_scrollBody").css('cssText',style+'height: calc(100% - 62px) !important;')
		}
	});
	// end adding filters
	// handling checkboxes
	$('#DataTable tbody').on('click', 'input[type="checkbox"]', function (e)
	{
		var $row = $(this).closest('tr');
		var data = table.row($row).data();
		$row.addClass('selected');
		var rowId = data[0];
		// Determine whether row ID is in the list of selected row IDs
		var index = $.inArray(rowId, rows_selected);
		// If checkbox is checked and row ID is not in list of selected row IDs
		if (this.checked && index === -1)
		{
			rows_selected.push(rowId);
			// Otherwise, if checkbox is not checked and row ID is in list of
			// selected row IDs
		}
		else if (!this.checked && index !== -1)
		{
			rows_selected.splice(index, 1);
		}
		if (this.checked)
		{
			$row.addClass('selected');
		}
		else
		{
			$row.removeClass('selected');
		}
		updateSelectAllCheckBox();
		e.stopPropagation();
	});
	$('#DataTable').on('mousedown', 'tbody td, thead th:first-child', function (e)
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
											$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
										}
										else
										{
											$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
											$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
											$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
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
									$(document).customContextMenu("enableEntry", "Grid_EditProperties_Click", false);
								}
								else
								{
									$(document).customContextMenu("enableEntry", "CheckOut_Click", false);
									$(document).customContextMenu("enableEntry", "CheckIn_Click", true);
									$(document).customContextMenu("enableEntry", "DiscardCheckout_Click", true);
									$(document).customContextMenu("enableEntry", "Grid_ManagePermissions", true);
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
			// var folderId = getQuerystring("id");
			// var folderId =
			// "710d8001-ce44-44ad-9163-165de6097449";
			if (data != "undefined" && data != null)
			{
				$("#fileId").val(UniqueIdParser(data.UniqueId));
				$("#DBName").val(UniqueIdParser(data.DBName));
				$("#TableName").val(UniqueIdParser(data.TableName));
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
		// var folderId = getQuerystring("folderId");
		if (data != null)
		{
			$("#fileId").val(UniqueIdParser(data.UniqueId));
			$("#DBName").val(UniqueIdParser(data.DBName));
			$("#TableName").val(UniqueIdParser(data.TableName));
			$("#filePath").val(data.FileRef);
			$("#folderId").val(data.nodeId);
		}
		if (window.location.href.toLowerCase().indexOf("ContentSearchResult.aspx") > -1)
		{
			$("#listId").val(UniqueIdParser(data.ListId));
		}
	});
	// Handle click on "Select all" control
	$('#SelectAllCheckBox').on('click', function (e)
	{
		if (this.checked)
		{
			$('#DataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
		}
		else
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		}
		// Prevent click event from propagating to parent
		e.stopPropagation();
	});
	// Handle table draw event
	table.on('draw', function ()
	{
		// Update state of "Select all" control
		updateSelectAllCheckBox(table);
	});
}

function FilterByColumnIndex(index, text)
{
	$("#DataTable").DataTable().column(parseInt(index) + 1).search(text, false, true).draw();
	for (var i = 0; i < $("#DataTable").DataTable().rows().nodes().length; i++)
	{
		$('td', $("#DataTable").DataTable().rows().nodes()[i]).eq(parseInt(index) + 1).unhighlight();
		$('td', $("#DataTable").DataTable().rows().nodes()[i]).eq(parseInt(index) + 1).highlight(text);
	}
	$("#DataTable").DataTable().on('draw', function ()
	{
		for (var i = 0; i < $("#DataTable").DataTable().rows().nodes().length; i++)
		{
			$('td', $("#DataTable").DataTable().rows().nodes()[i]).eq(parseInt(index) + 1).unhighlight();
			$('td', $("#DataTable").DataTable().rows().nodes()[i]).eq(parseInt(index) + 1).highlight(text);
		}
	});
}

function NextRow()
{
	var actualTable;
	if(table == undefined)
	{
		actualTable = frames["DataTableDiv"].contentWindow.table;
	}
	else
	{
		actualTable = table;
	}


	
	var index = actualTable.rows(
	{
		order: 'applied',
		search: 'applied'
	}).nodes().indexOf(actualTable.row('.selected').node());
	// var index = Math.max.apply(Math, table.rows('.selected', { order:
	// 'applied' }).indexes());
	if (!isFinite(index) || index < 0)
	{
		index = 0;
	}
	var maxNumberOfRows = actualTable.page.info().recordsTotal;
	var rowsDisplayed = actualTable.page.info().recordsDisplay;
	if (rowsDisplayed < 20)
	{
		maxNumberOfRows = rowsDisplayed;
	}
	if (index != maxNumberOfRows - 1)
	{
		index += 1;
	}
        var row = $(actualTable.rows({ order: 'applied', search: 'applied' }).nodes()[index]);
        var data = actualTable.row(row).data();
        if (typeof (data) != "undefined" && data.DocIcon != null) {
		if (index % 20 == 0)
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
			actualTable.page('next').draw('page');
		}
		var selectRow = $(actualTable.rows(
		{
			order: 'applied',
			search: 'applied'
		}).nodes()[index]);
		PreviewChange(selectRow);	
	}

}

function PreviousRow()
{

	var actualTable;
	if(table == undefined)
	{
		actualTable = frames["DataTableDiv"].contentWindow.table;
	}
	else
	{
		actualTable = table;
	}
	
	var index = actualTable.rows(
	{
		order: 'applied',
		search: 'applied'
	}).nodes().indexOf(actualTable.row('.selected').node());
	if (!isFinite(index) || index < 0)
	{
		index = 0;
	}
	if (index != 0)
	{
		index -= 1;
	}
        var row = $(actualTable.rows({ order: 'applied', search: 'applied' }).nodes()[index]);
        var data = actualTable.row(row).data();
        if (typeof (data) != "undefined" && data.DocIcon != null) {
		if (index % 19 == 0 && index != 0)
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
			actualTable.page('previous').draw('page');
		}
		var selectRow = $(actualTable.rows(
		{
			order: 'applied',
			search: 'applied'
		}).nodes()[index]);
	
		PreviewChange(selectRow);	
	}

}


function PreviewChange(row)
{

	
	var selectedRow = null;
	var data = null;
	data=row;

	if (data != undefined)
	{
		$("#previewedSubject").text(data["DCS_DOCNAME"]);
		
	}
}


function PreviewChange(row)
{
	if ($("#PreviewDiv").length > 0)
	{
		var actualTable;
		if(table == undefined)
		{
			actualTable = frames["DataTableDiv"].contentWindow.table;
		}
		else
		{
			actualTable = table;
		}

		var data = actualTable.row(row).data();
		var folderId = getQuerystring("id");
		if (data != "undefined" && data != null)
		{
			$("#fileId").val(UniqueIdParser(data["HDT_DKEY"]));
			$("#DBName").val(UniqueIdParser(data["HDT_OBJ_DBNAME"]));
			$("#TableName").val(UniqueIdParser("HDSDATALST"));
			$("#filePath").val(data["URIGETDOCS"]);
			$("#folderId").val(data["HDT_NODE_ID"]);
			/*
			$("#fileId").val(UniqueIdParser(data.UniqueId));
			$("#DBName").val(UniqueIdParser(data.DBName));
			$("#TableName").val(UniqueIdParser(data.TableName));
			$("#filePath").val(data.FileRef);
			$("#folderId").val(data.nodeId);*/
			sameItemClick = row.hasClass('selected') && actualTable.rows('.selected').data().length == 1;
			if ($("#PreviewDiv").is(":visible") && !sameItemClick)
			{
				// window.parent.showLoading();
				LoadProperties();
				viewerLoaded = false;
				var tableName = "HDSDATALST";
				var DBName =data["HDT_OBJ_DBNAME"];
				var code =data["HDT_DKEY"];
				/*
				var tableName = data.TableName;
				var DBName = data.DBName;
				var code = data.ID.split("%%")[1];
				*/
				LoadViewer(tableName, DBName, code,data);
				$("#previewedSubject").text(data["DCS_DOCNAME"]);
				//LoadAttachmentsCombo(row);
				//viewerLoaded = true;
				firstClick = false;
			}
			if (!$("#PreviewDiv").is(":visible"))
			{
				firstClick = true;
			}
		}
	}
	
	row.parent().find('input[type="checkbox"]:checked').trigger('click');		
	row.find('input[type="checkbox"]').trigger('click');
	if (data != null)
	{
		/*$("#fileId").val(UniqueIdParser(data.UniqueId));
		$("#DBName").val(UniqueIdParser(data.DBName));
		$("#TableName").val(UniqueIdParser(data.TableName));
		$("#filePath").val(data.FileRef);
		*/
		
		$("#fileId").val(UniqueIdParser(data["HDT_DKEY"]));
		$("#DBName").val(UniqueIdParser(data["HDT_OBJ_DBNAME"]));
		$("#TableName").val(UniqueIdParser("HDSDATALST"));
		$("#filePath").val(data["URIGETDOCS"]);
		$("#folderId").val(data["HDT_NODE_ID"]);
		
		
	
	
	
	}
	if (window.location.href.toLowerCase().indexOf("ContentSearchResult.aspx") > -1)
	{
		$("#listId").val(UniqueIdParser(data.ListId));
	}
}

function Delete_Document()
{
	parent.confirmMessage(resources_Confirm, resources_DeleteConfirmation, resources_Yes, false, function ()
	{	window.parent.showLoading();
		debugger;
		var ifrm = document.getElementById('DataTableDiv');	
		var table=ifrm.contentWindow.table;
		var rowItem = table.rows('.selected').data();
		var itemIds = [];
		itemIds.push(rowItem[0]['HDT_DKEY']);
		
		var url = j2eServerConnector;
		var data = {
				filesIds : JSON.stringify(itemIds),
				nodeId : rowItem[0]['HDT_NODE_ID'],
				type : rowItem[0].TYPE,
			"s_cmd": "softdeleteRecords"
		};
		
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "0"){
				if(retVal.notDelete == undefined){
					window.parent.alertMessage("${tr.DeleteSuccess}", "${tr.FileDeletedSuccessfully}", "${tr.Ok}");
			}else{
				alertMessage("${tr.Warning}", retVal.notDelete +" ${tr.DocumentNotDelete} ", "${tr.Ok}");
			}
				
				ifrm.contentWindow.Refresh_Click();
				if(parent.document.getElementById('ifr_recyclebin'))
					parent.document.getElementById('ifr_recyclebin').contentWindow.location.reload();
                if(parent.document.getElementById('ifr_recentfiles'))
                	parent.document.getElementById('ifr_recentfiles').contentWindow.location.reload();
				window.parent.hideLoading();
			}			
			else 	if (retVal.d == "1"){
				if(retVal.notDelete == undefined){
					window.parent.alertMessage("${tr.DeleteSuccess}", "${tr.FileDeletedSuccessfully}", "${tr.Ok}");
			}else{
				alertMessage("${tr.Warning}", retVal.notDelete +" ${tr.DocumentNotDelete} ", "${tr.Ok}");
			}
				
				ifrm.contentWindow.Refresh_Click();
				if(parent.document.getElementById('ifr_recyclebin'))
					parent.document.getElementById('ifr_recyclebin').contentWindow.location.reload();
                if(parent.document.getElementById('ifr_recentfiles'))
                	parent.document.getElementById('ifr_recentfiles').contentWindow.location.reload();
				window.parent.hideLoading();
			}
			else
			{
				window.parent.alertMessage("${tr.Warning}", "${tr.FailedToDeleteFiles}", "${tr.Ok}");
				ifrm.contentWindow.Refresh_Click();
				window.parent.hideLoading();
			}
		}, function (retVal)
		{
			window.parent.hideLoading();
			window.parent.alertMessage("${tr.Warning}", "${tr.FailedToDeleteFiles}", "${tr.Ok}");
			alertMessage("${tr.Warning}", retVal.responseText, "${tr.Ok}");

		});
	});
}

function Export()
{
	parent.confirmMessage(resources_Confirm, resources_DeleteConfirmation, resources_Yes, true, function ()
	{
		window.parent.showLoading();
		var ifrm = document.getElementById('DataTableDiv');	
		var table=ifrm.contentWindow.table;
		var rowItem = table.rows('.selected').data()[0];
		var data = {
			itemIds: [UniqueIdParser(rowItem.UniqueId)],
			nodeId: $("li[class=active]", window.parent.document).attr("id").split('_')[1],
			"s_cmd": "deleteRecords"
		};
		itemIds = data;
		CallWebMethod(j2eServerConnector, itemIds, function (retVal)
		{
			if (retVal.d == "success")
			{
				window.parent.alertMessage(resources_Finish, resources_DeleteSuccess, resources_Ok);
				if (!togglePreview)
				{
					$("#PreviewDiv").hide();
					$("#GridControlDiv").show();
					togglePreview = true;
					$("#GridControlDiv").css("width", "100%");
					RefreshToolbar();
					ResizeDataTableDiv();
					$('#tabs').tabs('destroy');
				}
				ReBuildGrid();
				window.parent.hideLoading();

			}
			else
			{
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
				ReBuildGrid();
			}
		}, function (retVal)
		{
			window.parent.hideLoading();
			window.parent.alertMessage(resources_Warning, resources_FailedToDelete, resources_Ok);
		});
	});
}

function Delete_Folder()
{
	parent.confirmMessage(resources_Confirm, resources_DeleteConfirmation, resources_Yes, true, function ()
	{
		var ifrm = document.getElementById('DataTableDiv');	
		var table=ifrm.contentWindow.table;
		var rowItem = table.rows('.selected').data()[0];
		var data = {
			itemIds: [UniqueIdParser(rowItem.UniqueId)]
		};
		itemIds = JSON.stringify(data);
		var locationS = window.location.href.toLocaleLowerCase().split("dms2013/")[1].split("?")[0].split("/");
		var currentPageName = locationS[locationS.length - 1];
		CallWebMethod(currentPageName + "/DeleteItems", itemIds, function (retVal)
		{
			if (retVal.d == "success")
			{
				window.parent.alertMessage(resources_Finish, resources_DeleteSuccess, resources_Ok);
				// setTimeout(function () {
				// window.location.href =
				// window.location.href;
				/**
				 * ************Need To be Implemented in the page that contains
				 * the UserControl*****************
				 */
				ReBuildGrid();
				if (currentPageName.toLowerCase() == "foldersearch.aspx")
				{
					var folderId;
					if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
					{
						folderId = getQuerystring("folderId");
					}
					else
					{
						folderId = selectedFolderId;
					}
					if (folderId == "00000000-0000-0000-0000-000000000000")
					{
						window.parent.$("#jstree").jstree("refresh");
					}
					else
					{
						window.parent.$("#jstree").jstree(true).refresh_node(folderId);
					}
				}
			}
			else
			{
				window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
			}
		}, function (retVal)
		{
			window.parent.alertMessage(resources_Warning, resources_FailedToDelete, resources_Ok);
		});
	});
}

function Grid_AlertMe()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length == 1) {

		var url = "AlertMe/AlertMe.html?folderId=" + dataSelected[0].UniqueId
				+ "&type=Document" + "&UseFM=yes&nodeName=" + dataSelected[0].DOCNAME;
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '850',
				'500', "${tr.AlertMe}");

	} else {

		window.parent.alertMessage(resources_Warning,resources_SelectRow, resources_Ok);
	}
}
function DeleteRows()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length > 0)
	{
		parent.confirmMessage(resources_Confirm, resources_DeleteConfirmation, resources_Yes, false, function ()
		{
			var itemIds = [];
			for (var i = 0; i < dataSelected.length; i++)
			{
				itemIds.push(UniqueIdParser(dataSelected[i]['HDT_DKEY']));
			}
			var data = {
				"filesIds":JSON.stringify(itemIds) ,
				nodeId: dataSelected[0]['HDT_NODE_ID'],
				type: dataSelected[0].TYPE,
				"s_cmd": "softDeleteRecords"
			};
			itemIds = data;

			CallWebMethod(j2eServerConnector, itemIds, function (retVal)
			{
				if (retVal.d == "0")
				{
					window.parent.alertMessage("${tr.DeleteSuccess}", "${tr.FileDeletedSuccessfully}", "${tr.Ok}");
	
					ifrm.contentWindow.Refresh_Click();
					if(parent.document.getElementById('ifr_recyclebin'))
						parent.document.getElementById('ifr_recyclebin').contentWindow.location.reload();
	                if(parent.document.getElementById('ifr_recentfiles'))
	                	parent.document.getElementById('ifr_recentfiles').contentWindow.location.reload();
				}
				else if (retVal.d == "1")
				{
					window.parent.alertMessage(resources_Finish,"${tr.PermissionError}", resources_Ok);
	
					ifrm.contentWindow.Refresh_Click();
					if(parent.document.getElementById('ifr_recyclebin'))
						parent.document.getElementById('ifr_recyclebin').contentWindow.location.reload();
	                if(parent.document.getElementById('ifr_recentfiles'))
	                	parent.document.getElementById('ifr_recentfiles').contentWindow.location.reload();
				}
				else
				{
					window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
				}
			}, function (retVal)
			{
				window.parent.alertMessage(resources_Warning, resources_FailedToDelete, resources_Ok);
				 alertMessage(resources_Warning, retVal.responseText, resources_Ok);
			});
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function Grid_Properties_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	sessionStorage.removeItem("editItems");
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length != 1)
	{
		window.parent.alertMessage(resources_Warning,"${tr.SelectOneRow}" , resources_Ok);
	}
	else
	{
		// window.parent.showLoading();
		var rowItem = table.rows('.selected').data()[0];
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		sessionStorage.setItem("SearchFields", JSON.stringify(SearchFields));
		if (typeof (rowItem.ListId) != "undefined")
		{
			window.parent.openPropertiesDialog(UniqueIdParser(rowItem["HDT_DKEY"]), rowItem.ListId);
		}
		else
		{
			//window.parent.openPropertiesDialog(UniqueIdParser(rowItem["HDT_DKEY"]), folderId);
			if(rowItem.TYPE == 'document')
			{
				var url = "apps/dms/templates/Properties/NewViewItemProperties.html&DBName=DMS&TableName=" +
					rowItem.ContentTableName+"&choosenContent="
			    	+rowItem.ContentTypeId+"&DocumentTitleLabel="
			    	+rowItem.DocumentInfosLabel+"&icon="+rowItem["DocIcon"]
					+"&DocumentInfosLabel="+rowItem["HDT_DATECREAT"]
					+"&CreatedBy="+rowItem["HDT_USERCREAT"]
					+"&CreatedOn="+rowItem["HDT_DATECREAT"]
					+"&CreatedOn="+rowItem["HDT_DATECREAT"]
					+"&LastModifiedBy="+""
					+"&LastModifiedOn="+rowItem["HDT_DATEMODIF"]
					+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="
			    	+getQuerystring("folderId", "")+"&Code="
			    	+rowItem["HDT_OBJ_DKEY"]+"&hdsListRecord="
			    	+rowItem["HDT_DKEY"]
					+"&HideToolBar=true";
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.ViewProperties}', false,function(){/* close handler*/},true);
			}
			else
			{
				var url = "apps/dms/templates/Properties/NewViewItemProperties.html&DBName=DMS&TableName=" +
					rowItem.TableName+"&choosenContent="
			    	+rowItem.contentTypeId+"&DocumentTitleLabel="
			    	+"&icon=link"
					+"&DocumentInfosLabel="+rowItem["HDT_DATECREAT"]
					+"&CreatedBy="+rowItem["HDT_USERCREAT"]
					+"&CreatedOn="+rowItem["HDT_DATECREAT"]
					+"&CreatedOn="+rowItem["HDT_DATECREAT"]
					+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="
			    	+getQuerystring("folderId", "")+"&Code="
			    	+rowItem["HDT_OBJ_DKEY"]+"&hdsListRecord="
			    	+rowItem["HDT_DKEY"]
					+"&HideToolBar=true";
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.ViewProperties}', false,function(){/* close handler*/},true);
			}
		}
	}
}

function CopyFiles_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();
//	var rowItem =  document.getElementById('DataTableDiv').innerHTML.table.rows('.selected').data()[0];
	//var dataSelected =  table.rows('.selected').data();
	if (rowItem.length > 0) 
	{
		var itemIds = [];
		var fileRefs = [];
		//itemIds.push(UniqueIdParser(rowItem.UniqueId));
		for (var i = 0; i < rowItem.length; i++) {
	
			itemIds.push(rowItem[i]['HDT_DKEY']);
		}
		fileRefs.push(rowItem.FileRef);
		var url = j2eServerConnector;
		var data = {
			filesIds: JSON.stringify(itemIds),
		
			nodeId:	  rowItem[0]['HDT_NODE_ID'],
			/*tblName:  rowItem.TableName,
			fileRef : fileRefs,*/
			"s_cmd": "copyDocument"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "1") window.parent.alertMessage(resources_Finish, resources_CopyDocumentSuccess, resources_Ok);
		}, function (response)
		{
			window.parent.alertMessage(resources_Warning,response.responseText, resources_Ok);
	//	window.parent.alertMessage(resources_Warning, response.Message, resources_Ok);
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function CopyDocument_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();
//	var rowItem =  document.getElementById('DataTableDiv').innerHTML.table.rows('.selected').data()[0];
	//var dataSelected =  table.rows('.selected').data();
	var itemIds = [];
	var fileRefs = [];
	//itemIds.push(UniqueIdParser(rowItem.UniqueId));
	
	itemIds.push(rowItem[0]['HDT_DKEY']);
	fileRefs.push(rowItem.FileRef);
	var url = j2eServerConnector;
	var data = {
		filesIds: JSON.stringify(itemIds),
	
		nodeId:	  rowItem[0]['HDT_NODE_ID'],
		/*tblName:  rowItem.TableName,
		fileRef : fileRefs,*/
		"s_cmd": "copyDocument"
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d == "1") window.parent.alertMessage(resources_Finish, resources_CopyDocumentSuccess, resources_Ok);
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning,response.responseText, resources_Ok);
//	window.parent.alertMessage(resources_Warning, response.Message, resources_Ok);
	});
}

function CutDocument_Click()
{
	debugger;
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();
	//var rowItem = table.rows('.selected').data()[0];
	var itemIds = [];
	var fileRefs = [];
	for (var i = 0; i < rowItem.length; i++) {
		itemIds.push(rowItem[i]['HDT_DKEY']);
	}

	fileRefs.push(rowItem.FileRef);
	var url = j2eServerConnector;
	var data = {
		filesIds: JSON.stringify(itemIds),
		nodeId:	   rowItem[0]['HDT_NODE_ID'],
		/*
		fileRef : fileRefs,
		tblName:  rowItem.TableName,*/
		"s_cmd": "cutDocument"
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d = "1") {
			if (retVal.notCut = undefined) {
				alertMessage("${tr.CutSucceded}", "${tr.CutSucceded}","${tr.Ok}");
			} else {

				alertMessage("${tr.Warning}", retVal.notCut +" ${tr.FileNotCut} ", "${tr.Ok}");
			}
		} else {
			alertMessage("${tr.Warning}", "${tr.CutFileFailed}", "${tr.Ok}");
		}
		
		
		
		if (retVal.d == "1") window.parent.alertMessage(resources_Finish, resources_CutDocumentSuccess, resources_Ok);
		else
		{
			alertMessage(resources_Warning, resources_CutDocumentFailed, resources_Ok);
		}
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}

function Download_Documents_Zip()
{
	
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	var rowItem = table.rows('.selected').data();
	//var id=rowItem['HDT_DKEY'];
	var itemIds=[];
	for (var i = 0; i < rowItem.length; i++) {
		itemIds.push(rowItem[i]['HDT_DKEY']);
	}
	
	 //var id=escape(JSON.stringify([rowItem['HDT_DKEY']]));
	var id=escape(JSON.stringify(itemIds));
	window.location.href ="DMSC?s_cmd=downloaddocumentszip&folderId="+getQuerystring("folderId")+"&documentIds="+id;
}

function CutFiles_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();
	if (rowItem.length > 0) 
	{
	//var rowItem = table.rows('.selected').data()[0];
	var itemIds = [];
	var fileRefs = [];
	for (var i = 0; i < rowItem.length; i++) {
		itemIds.push(rowItem[i]['HDT_DKEY']);
	}

	fileRefs.push(rowItem.FileRef);
	var url = j2eServerConnector;
	var data = {
		filesIds: JSON.stringify(itemIds),
		nodeId:	   rowItem[0]['HDT_NODE_ID'],
		/*
		fileRef : fileRefs,
		tblName:  rowItem.TableName,*/
		"s_cmd": "cutDocument"
	};
	CallWebMethod(url, data, function (retVal)
	{
		if (retVal.d == "1") window.parent.alertMessage(resources_Finish, resources_CutDocumentSuccess, resources_Ok);
		else
		{
			alertMessage(resources_Warning, resources_CutDocumentFailed, resources_Ok);
		}
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function ExportRecordAndDocs()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	var rowItem = table.rows('.selected').data();
	//var id=rowItem['HDT_DKEY'];
	var itemIds=[];
	if(rowItem.length == 0)
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	else
	{
		for (var i = 0; i < rowItem.length; i++) {
			itemIds.push(rowItem[i]['HDT_DKEY']);
		}
		var id=escape(JSON.stringify(itemIds));
		window.location.href ="DMSC?s_cmd=exportdocs&folderId="+getQuerystring("folderId")+"&documentIds="+id;
	}
}

function PasteFiles_Click()
{
	var nodeId =getQuerystring("folderId");
	var url = "Clipboard/PasteAction.html&UseFM=yes&folderId=" + nodeId + "&fromMain=1&CSRFId=${CSRFId}";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '450', '350', resources_PasteAction, false);
	//ifrm.contentWindow.Refresh_Click();
}
// function SendByEmailGridButton(node) { //takes the folderId and the itemId
function SendByEmailGridButton()
{ 
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
//	var rowItem = table.rows('.selected').data();
	
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length >=1)
	{
		/*var folderId = getQuerystring("folderId");
		var dataSelected = table.rows('.selected').data();*/
		var folderId =	 dataSelected[0]['HDT_NODE_ID']
		//var dataSelected = table.rows('.selected').data();
	 /* itemIds.push(rowItem[0]['HDT_DKEY']);
		fileRefs.push(rowItem.FileRef);
		nodeId:	  rowItem[0]['HDT_NODE_ID'],
	 */
		var itemIds = [];
		var fileRefs = [];
		for (var i = 0; i < dataSelected.length; i++)
		{
			itemIds.push(dataSelected[i]['HDT_DKEY']);
			fileRefs.push(dataSelected[i]['URIGETDOCS']);
			/*
			 * 
				itemIds.push(UniqueIdParser(dataSelected[i].UniqueId));
			fileRefs.push(dataSelected[i].FileRef);
			 */
		}
		var width = 780;
		var height = 500;
		var url = "SendByEmail/SendByEmail.html?UseFM=yes&folderId=" + folderId + "&itemIds=" + itemIds;
		var parentFrame = window.parent;
		while (parentFrame.frames['DialogIframe'] == undefined)
		{
			parentFrame = parentFrame.parent;	
		}
		parentFrame.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_SendByEmail, false);
	}
	else{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}
}

function ViewDocument_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data()[0];
	var ahref = document.createElement("a");
	// var event = new Event();
	return openDocument(ahref, null, UniqueIdParser(rowItem.UniqueId), rowItem.DocIcon.toLowerCase(), rowItem.PermMask);
}

function CheckOut_Click()
{
	// window.parent.showLoading();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data()[0];
	var listInfo = {
		hdsDataKey:rowItem['HDT_DKEY'],
		"s_cmd": "new_checkout_click"
	};
	
	CallWebMethod(j2eServerConnector, listInfo, function (retVal)
	{
		// Refresh tab panel
		if (retVal.d == "success")
		{
			LoadViewer("", "", "",rowItem);
			table.ajax.reload();
			// window.location.href = window.location.href
		}
		else
		{
			// window.parent.hideLoading();
			window.parent.alertMessage(resources_Warning, resources_Warning + ": " + retVal.d, resources_Ok);
		}
	}, function (response)
	{
		// window.parent.hideLoading();
		window.parent. alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}

function DiscardCheckout_Click()
{
	//multipleDiscardCheckout_Click();
	window.parent.showLoading();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	
	var rowItem = table.rows('.selected').data()[0];
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	
	if (!rowItem)
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	
	else if(rowItem.CheckoutUser == '')
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, "${tr.CHECKOUTDISCARDED}", resources_Ok);
	}
	
	else
	{
		var listInfo = {
				hdsDataKey:rowItem['HDT_DKEY'],
				fileuri:rowItem['URIGETDOCS'],
				nodeId: folderId,
				s_cmd: "new_discardcheckout"
			};
		
			CallWebMethod(j2eServerConnector, listInfo, function (retVal)
			{
				// Refresh tab panel
				if (retVal.d == "success")
				{
					window.parent.hideLoading();
					//window.parent.alertMessage(resources_Finish, resources_UndoCheckoutSuccess, resources_Ok);
					// alert("Discard checkout successful.");
					table.ajax.reload();
					LoadViewer("", "", "",rowItem);
				}
				else
				{
					window.parent.hideLoading();
					window.parent.alertMessage(resources_Warning, resources_Warning + ": " + retVal.d, resources_Ok);
				}
			}, function (response)
			{
				 window.parent.hideLoading();
				//window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
			});
	}
}

function CheckIn_Click()
{
	// window.parent.showLoading();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data()[0];
	var listInfo = {
			hdsDataKey:rowItem['HDT_DKEY'],
			fileuri:rowItem['URIGETDOCS'],
		"s_cmd": "new_checkin_click"
	};
	
	CallWebMethod(j2eServerConnector, listInfo, function (retVal)
	{
		// Refresh tab panel
		if (retVal.d == "success")
		{
			table.ajax.reload();
			//ReBuildGrid();
			// window.location.href = window.location.href
			LoadViewer("", "", "",rowItem);
		}
		else
		{
			// window.parent.hideLoading();
			window.parent.alertMessage(resources_Warning, resources_Warning + ": " + retVal.d, resources_Ok);
		}
	}, function (response)
	{
		// window.parent.hideLoading();
		window.parent. alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}

function multipleDiscardCheckout_Click()
{
	
	window.parent.showLoading();
	var selectedItems = $("#DataTableDiv")[0].contentWindow.table.rows('.selected').data();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	
	var rowItem = table.rows('.selected').data()[0];
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	
	if (!rowItem)
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	
	else if(rowItem.CheckoutUser == '')
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, "${tr.CHECKOUTDISCARDED}", resources_Ok);
	}
	
	else
	{
		
		
		var records = new Array();;
		if (selectedItems.length != 0)
	 	{
			for (var i = 0; i < selectedItems.length; i++) {
				
					records.push(selectedItems[i]['HDT_DKEY']);
				
			}
			var data = {
				records: records
				//folders : folders
			};
			var params = JSON.stringify(data);
	 	}
	
		
		CallWebMethod("DMSC?s_cmd=multiple_discard_checkout", 
				{data : params},
			function (retVal)
 			{
			// Refresh tab panel
			if (retVal.d == "success") {
				window.parent.hideLoading();
				// window.parent.alertMessage(resources_Finish,
				// resources_UndoCheckoutSuccess, resources_Ok);
				// alert("Discard checkout successful.");
				table.ajax.reload();
			} else {
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, resources_Warning
						+ ": " + retVal.d, resources_Ok);
			}
 			}, 
 			function (response)
			{
				 window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);

			
			});
	}}
function multipleCheckout_Click()
{
	
	
	window.parent.showLoading();
	var selectedItems = $("#DataTableDiv")[0].contentWindow.table.rows('.selected').data();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	
	var rowItem = table.rows('.selected').data()[0];
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	
	if (!rowItem)
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	
	else if(rowItem.CheckoutUser == '')
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, "${tr.CHECKOUTDISCARDED}", resources_Ok);
	}
	
	else
	{
		
		
		var records = new Array();;
		if (selectedItems.length != 0)
	 	{
			for (var i = 0; i < selectedItems.length; i++) {
				
					records.push(selectedItems[i]['HDT_DKEY']);
				
			}
			var data = {
				records: records
				//folders : folders
			};
			var params = JSON.stringify(data);
	 	}
	
		
		CallWebMethod("DMSC?s_cmd=multiple_checkout", 
				{data : params},
			function (retVal)
 			{
			// Refresh tab panel
			if (retVal.d == "success") {
				window.parent.hideLoading();
				// window.parent.alertMessage(resources_Finish,
				// resources_UndoCheckoutSuccess, resources_Ok);
				// alert("Discard checkout successful.");
				table.ajax.reload();
			} else {
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, resources_Warning
						+ ": " + retVal.d, resources_Ok);
			}
 			}, 
 			function (response)
			{
				 window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);

			
			});
	}

}
function multipleCheckin_Click()
{
	
	
	window.parent.showLoading();
	var selectedItems = $("#DataTableDiv")[0].contentWindow.table.rows('.selected').data();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	
	var rowItem = table.rows('.selected').data()[0];
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	
	if (!rowItem)
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	
	else if(rowItem.CheckoutUser == '')
	{
		window.parent.hideLoading();
		window.parent.alertMessage(resources_Warning, "${tr.CHECKOUTDISCARDED}", resources_Ok);
	}
	
	else
	{
		
		
		var records = new Array();;
		if (selectedItems.length != 0)
	 	{
			for (var i = 0; i < selectedItems.length; i++) {
				
					records.push(selectedItems[i]['HDT_DKEY']);
				
			}
			var data = {
				records: records
				//folders : folders
			};
			var params = JSON.stringify(data);
	 	}
	
		
		CallWebMethod("DMSC?s_cmd=multiple_checkin", 
				{data : params},
			function (retVal)
 			{
			// Refresh tab panel
			if (retVal.d == "success") {
				window.parent.hideLoading();
				// window.parent.alertMessage(resources_Finish,
				// resources_UndoCheckoutSuccess, resources_Ok);
				// alert("Discard checkout successful.");
				table.ajax.reload();
			} else {
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, resources_Warning
						+ ": " + retVal.d, resources_Ok);
			}
 			}, 
 			function (response)
			{
				 window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);

			
			});
	}

}




function Download_Click()
{
	window.parent.showLoading();
	
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	var rowItem = table.rows('.selected').data();
	//var id=rowItem['HDT_DKEY'];
	var itemIds=[];
	for (var i = 0; i < rowItem.length; i++) {
		itemIds.push(rowItem[i]['HDT_DKEY']);
	}
	
	 //var id=escape(JSON.stringify([rowItem['HDT_DKEY']]));
	var id=escape(JSON.stringify(itemIds));
	window.location.href ="DMSC?s_cmd=downloaddocuments&documentIds="+id;
	
	
	window.parent.hideLoading();
}
function Old_Download_Click()
{
	
	window.parent.showLoading();
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	var rowItem = table.rows('.selected').data()[0];
	var currentLocation = window.location.href.toLocaleLowerCase();
	if (currentLocation.split("/").length > 1)
	{
		currentLocation = currentLocation.split("/")[currentLocation.split("/").length - 1];
	}

	currentLocation = currentLocation.replace(/\#$/, "");
	var url = currentLocation + "/GetFileFullPath";
	CallWebMethod(url, JSON.stringify(
	{
		fileId: UniqueIdParser(rowItem.UniqueId)
	}), function (retVal)
	{
		window.location.href = siteUrl + "/_layouts/download.aspx?SourceUrl=" + retVal.d;
		window.parent.hideLoading();
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning, response.error.toString(), resources_Ok);
	});
	window.parent.hideLoading();
}

function NewFolder_Click()
{
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	var url = "/Properties/ItemProperties.html?folderId=" + folderId + "&mode=New";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', resources_NewFolder, false);
}

function ScanFileGridButton()
{
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	var url = "/Upload/ScanDocument.html?folderId=" + folderId+"&UseFM=yes"+ "&showtype=false";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_ScanFiles, false);
}
function ScanFileGridOnButton()
{/*
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length ==1)
	{
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		var url = "/Upload/ScanDocumentOnRecord.html?folderId=" + folderId + "&OnRecord="+UniqueIdParser(dataSelected[0].UniqueId);
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_ScanFiles, false);
	}
	else{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}
*/
	ScanMultiOnRecordMenu();

}


var isNewDocClicked = false;
var newDocNodeId;

function NewDocumentGridButton()
{
	swal(
	{
		title: "Please Enter File Name",
		html: true,
		type: "input",
		confirmButtonText: "Create",
		cancelButtonText: "Cancel",
		showCancelButton: true,
		closeOnConfirm: false,
		closeOnCancel: true
	}, function (inputValue)
	{
		if (inputValue === false || inputValue === "") return false;
		else
		{
			sweetAlert.close();
			var folderId;
			if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
			{
				folderId = getQuerystring("folderId");
			}
			else
			{
				folderId = selectedFolderId;
			}

			var data = {
				"s_cmd": "createdoc",
				folderId: folderId,
				fileName: inputValue
			};
			itemIds = data;
			CallWebMethod(j2eServerConnector, itemIds,
				function (retVal)
				{
					var objWord;
					objWord = new ActiveXObject('Word.Application');
					objWord.Visible = true;
					objWord.Documents.Open(retVal.filename);
					var WIN_MAX = 1;
					var WIN_MIN = 2;
					objWord.WindowState = WIN_MIN;
					setTimeout(function ()
					{
						window.parent.ReloadActiveTab();
						objWord.WindowState = WIN_MAX;
					}, 500);
				},
				function(response){
					
					 alertMessage(resources_Warning, response.responseText, resources_Ok);
				});
		}
	});
}
$(window).focus(function ()
{
	if (isNewDocClicked)
	{
		isNewDocClicked = false;
		if (window.parent.$("#ifr_" + newDocNodeId).length > 0)
		{
			window.parent.ReBuildGridInActiveTab();
		}
	}
});

function UploadSingleFileGrid()
{
    var width;
    var height;
    /*if (window.parent.defaultUploadForm == "False") {
        width = $(window.parent).width();
        height = $(window.parent).height();
    }
    else {
        width = 500;
        height = 350;
    }*/
    
    width = 500;
    height = 350;
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	var defaultContentTypeId = "";
	var url = "";
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"folderId": folderId,
			"s_cmd": "getcontenttypeorder"
		},
		dataType: "json",
		success: function (retVal)
		{
			var data = retVal.d;
			if (data != "error")
			{
				for (var i = 0; i < data.DataSource.length; i++)
				{
					if (data.DataSource[i].Order == "1")
					{
						defaultContentTypeId = data.DataSource[i].ContentTypeId;
						url = "Upload/UploadFile.html?folderId=" + folderId + "&UseFM=yes&ContentTypeId=" + defaultContentTypeId +"&TableName="+tableName+"&Versioning="+data.versioning;
					}
				}
				if (url == "")
				{
					url = "Upload/UploadFile.html?folderId=" + folderId +"&UseFM=yes&TableName="+tableName+"&Versioning="+data.versioning;
				}
			}
			else
			{
				url = "Upload/UploadFile.html?folderId=" + folderId +"&UseFM=yes&TableName="+tableName+"&Versioning="+data.versioning;
			}


			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_UploadSingleFile, false);
		},
		error: function (response)
		{
			alertMessage(resources_Warning, response.d, resources_Ok);
		}
	});
}

function UploadMultipleFileGridButton()
{
    var browserInfo = getBrowserInfo();
    if (browserInfo === "MSIE 9") {
        GetMainParentWindow(window).alertMessage(resources_Warning, resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	}
    else
    {
	var folderId;
	var url = "";
	var defaultContentTypeId = "";
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	// Get Default content type
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"folderId": folderId,
			"s_cmd": "getcontenttypeorder"
		},
		dataType: "json",
		success: function (retVal)
		{
			var data = retVal.d;
			if (data != "error")
			{
				for (var i = 0; i < data.DataSource.length; i++)
				{
					if (data.DataSource[i].Order == "1")
					{
						defaultContentTypeId = data.DataSource[i].ContentTypeId;
						url = "/Upload/UploadMultiple.html?folderId=" + folderId + "&UseFM=yes&ContentTypeId=" + defaultContentTypeId;;
					}
				}
				if (url == "")
				{
					url = "/Upload/UploadMultiple.html?folderId=" + folderId +"&UseFM=yes";
				}
			}
			else
			{
				url = "/Upload/UploadMultiple.html?folderId=" + folderId+"&UseFM=yes";
			}
			url= url + "&showtype=false";
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false);
		},
		error: function (response)
		{
			alertMessage(resources_Warning, response.d, resources_Ok);
		}
	});    
    }	
}


function UploadMultipleFileOnGridButton()
{/*
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	
    var browserInfo = getBrowserInfo();
    if (browserInfo === "MSIE 9") {
        GetMainParentWindow(window).alertMessage(resources_Warning, resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} 

    else
    {	
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length ==1)
	{
		var folderId;
		var url = "";
		var defaultContentTypeId = "";
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		// Get Default content type
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			data:
			{
				"folderId": folderId,
				"s_cmd": "getcontenttypeorder"
			},
			dataType: "json",
			success: function (retVal)
			{
				var data = retVal.d;
				if (data != "error")
				{
					for (var i = 0; i < data.DataSource.length; i++)
					{
						if (data.DataSource[i].Order == "1")
						{
							defaultContentTypeId = data.DataSource[i].ContentTypeId;
							url = "/Upload/UploadMultipleOnRecord.html?folderId=" + folderId + "&ContentTypeId=" + defaultContentTypeId + "&UploadOnRecord="+ UniqueIdParser(dataSelected[i].UniqueId);
						}
					}
					if (url == "")
					{
						url = "/Upload/UploadMultipleOnRecord.html?folderId=" + folderId + "&UploadOnRecord="+ UniqueIdParser(dataSelected[i].UniqueId);
					}
				}
				else
				{
					url = "/Upload/UploadMultipleOnRecord.html?folderId=" + folderId + "&UploadOnRecord="+ UniqueIdParser(dataSelected[i].UniqueId);
				}
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', resources_UploadMultipleFiles, false);
			},
			failure: function (response)
			{
				alertMessage(resources_Warning, response.d, resources_Ok);
			}
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}    
    }	
*/
	
	var ifrm = document.getElementById('DataTableDiv');	
	table=ifrm.contentWindow.table;
	if (table.rows('.selected').data().length == 1)
	{
			var rowItem = table.rows('.selected').data()[0];
			
			
			var browserInfo = getBrowserInfo();
			if (browserInfo === "MSIE 9") {
				GetMainParentWindow(window).alertMessage(resources_Warning,
						resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
			} else {
				var folderId;
				var url = "";
				var defaultContentTypeId = "";
				if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "") {
					folderId = getQuerystring("folderId");
				} else {
					folderId = selectedFolderId;
				}
		
				url = "/Upload/UploadMultiple.html?hdsDatalst="+rowItem['HDT_DKEY']+"&folderId=" + folderId + "&UseFM=yes&close=FromMenu&RecordMulti=yes";
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900',
						'600', resources_UploadMultipleFiles, false);
		
			}
			
		}
		else
		{
			window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
		}    
	}

var ClickEvent = function ()
{
	var shiftKey;
	var ctrlKey;
	var cancelBubble;
	var returnValue;
	var button;
};

function openDocument(a, e, uniqueId, docType, permMask)
{
	var currentLocation = window.location.href.toLocaleLowerCase().split("dms2013/")[1].split("?")[0];
	if (currentLocation.split("/").length > 1)
	{
		currentLocation = currentLocation.split("/")[currentLocation.split("/").length - 1];
	}
	var url = currentLocation + "/GetFileFullPath";
	CallWebMethod(url, JSON.stringify(
	{
		fileId: UniqueIdParser(uniqueId)
	}), function (retVal)
	{
		if (retVal.d.indexOf("</viewerOnly>") > -1 && (docType.toLowerCase() == "dwg" || docType.toLowerCase() == "xls" || docType.toLowerCase() == "xlsx" || docType.toLowerCase() == "jpeg" || docType.toLowerCase() == "png" || docType.toLowerCase() == "jpg" || docType.toLowerCase() == "bmp" || docType.toLowerCase() == "gif" || docType.toLowerCase() == "pdf" || docType.toLowerCase() == "pptx" || docType.toLowerCase() == "ppt" || docType.toLowerCase() == "tif" || docType.toLowerCase() == "tiff" || docType.toLowerCase() == "doc" || docType.toLowerCase() == "docx"))
		{
			ViewDocumentGrid();
		}
		else
		{
			if (IsImage(docType) || docType.toLowerCase() == "pdf" || docType.toLowerCase() == "txt")
			{
				window.open(siteUrl + "/" + retVal.d.split("</viewerOnly>")[0]);
			}
			else
			{
				a.href = siteUrl + "/" + retVal.d.split("</viewerOnly>")[0];
				var event = new ClickEvent();
				if (permMask == "Undefined")
				{
					permMask = "0x7FFFFFFFFFFFFFFF";
				}
				DispEx(a, event, 'TRUE', 'FALSE', 'FALSE', 'SharePoint.OpenDocuments.3', '1', 'SharePoint.OpenDocuments', '', '', '', '1', '0', '0', permMask);
			}
		}
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning, response.error.toString(), resources_Ok);
	});
}

function showPath(uniqueId)
{
	var currentLocation = window.location.href.toLocaleLowerCase().split("dms2013/")[1].split("?")[0];
	if (currentLocation.split("/").length > 1)
	{
		currentLocation = currentLocation.split("/")[currentLocation.split("/").length - 1];
	}

	currentLocation = currentLocation.replace(/\#$/, "");	
	var url = currentLocation + "/GetFileFullPath";
	CallWebMethod(url, JSON.stringify(
	{
		fileId: uniqueId
	}), function (retVal)
	{
		var currentPath = retVal.d;
		if (currentPath == "")
		{
			window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
		}
		else
		{
			if (currentPath.indexOf("#") > -1)
			{
				currentPath = currentPath.split('#')[1];
			}
			var path = "<ul style='padding:0px; margin:0px;list-style-type:none'><li class='panelTitle'>" + webTitle + "&nbsp" + "</li> ";
			if (currentPath.indexOf("/") > -1)
			{
				var pathArray = currentPath.split('/');
				for (var i = 0; i < pathArray.length - 1; i++)
				{
					if (pathArray[i] != "" && pathArray[i] != "Undefined" && pathArray[i] != null)
					{
						path += "<li class='panelTitle'>&nbsp>> " + pathArray[i];
					}
				}
			}
			path += "</ul>";
			window.parent.alertMessage("Item Path", path, resources_Ok);
		}
	}, function (fail) {});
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
			window.parent.$("#jstree").jstree(true).toggle_node(dataNodes[dataNodes.length - 1].Id);
			window.parent.$("#jstree").bind("open_node.jstree", function (e, data)
			{
				for (var i = dataNodes.length - 2; i >= 0; i--)
				{
					var position = 'inside';
					var parentNode = window.parent.$("#jstree").jstree(true).get_node(dataNodes[i].ParentId);
					window.parent.$("#jstree").jstree(true).open_node(dataNodes[i].ParentId);
				}
				if (dataNodes.length - 2 >= 0)
				{
					dataNodes.splice(dataNodes.length - 2, 1);
					window.parent.$("#jstree").jstree("deselect_all");
					window.parent.$("#jstree").jstree('select_node', dataNodes[0].Id);
				}
				// dataNodes = [];
			});
			window.parent.$("#jstree").jstree('select_node', dataNodes[dataNodes.length - 1].Id);
			}
		
	}, function (fail) {
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);

	});
}

function Refresh_Click()
{
	window.parent.showLoading();
	window.parent.ReloadActiveTab();
}
function Refresh_Grid()
{
	
	var ifrm = document.getElementById('DataTableDiv');
	ifrm.contentWindow.Refresh_Click();
}

function IsImage(ext)
{
	ext = ext.toLowerCase();
	if (ext == "jpg" || ext == "anim" || ext == "apng" || ext == "bmp" || ext == "gif" || ext == "hdri" || ext == "hevc" || ext == "icer" || ext == "icns" || ext == "jng" || ext == "jpeg" || ext == "png" || ext == "xpm")
	{
		return true;
	}
	else
	{
		return false;
	}
}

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

function imgRenderer(DocIcon, checkoutUser, contentTypeId)
{
	if (typeof (DocIcon) == "undefined" || DocIcon == "" || DocIcon == null)
	{
	        var svgName = "Leaf.svg";
	        if (!isNormalView) {
	            svgName = "lg_leaf.svg"
	        }	
		var retVal = "<img src='" + j2eServerHtml + "Images/" +svgName+"'/>";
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

function dateOnlyRenderer(value, searchedVal)
{
	var retVal = "";
	if (value != null && value != "")
	{
		retVal = "<span style='display:none'>" + value + "</span>";
		var dateSeparator = '/';
		var timeSeparator = ":";
		var date;
		if (value.split("-").length == 3)
		{
			date = new Date(value.replace(/-/g, "/"));
		}
		else
		{
			date = new Date(value.match(/\d+/)[0] * 1);
		}
		var day = date.getDate();
		day = (day < 10 ? '0' : '') + day;
		retVal += day + dateSeparator;
		var month = (date.getMonth() + 1);
		month = (month < 10 ? '0' : '') + month;
		retVal += month + dateSeparator;
		retVal += date.getFullYear();
	}
	if (searchedVal != "")
	{
		retVal = highlightText(retVal, retVal);
	}
	return retVal;
}

function dateRenderer(value, searchedVal)
{
	var retVal = "";
	if (value != null && value != "")
	{
		retVal = "<span style='display:none'>" + value + "</span>";
		var dateSeparator = '/';
		var timeSeparator = ":";
		var date;
		if (value.split("-").length == 3)
		{
			date = new Date(value.replace(/-/g, "/"));
		}
		else
		{
			date = new Date(value.match(/\d+/)[0] * 1);
		}
		var day = date.getDate();
		day = (day < 10 ? '0' : '') + day;
		retVal += day + dateSeparator;
		var month = (date.getMonth() + 1);
		month = (month < 10 ? '0' : '') + month;
		retVal += month + dateSeparator;
		retVal += date.getFullYear();
		var hours = date.getHours();
		var amPm = "AM";
		if (hours > 12)
		{
			retVal += " " + (hours - 12) + timeSeparator;
			amPm = "PM";
		}
		else if (hours == 12)
		{
			retVal += " 12" + timeSeparator;
			amPm = "PM";
		}
		else
		{
			retVal += " " + (hours < 10 ? '0' : '') + hours + timeSeparator;
			amPm = "AM";
		}
		var minutes = date.getMinutes();
		minutes = (minutes < 10 ? '0' : '') + minutes;
		retVal += minutes + " " + amPm;
		// var seconds = date.getSeconds();
		// seconds = (seconds < 10 ? '0' : '') + seconds;
		// retVal += "00" + timeSeparator;
		// retVal = retVal.substring(0, retVal.lastIndexOf(timeSeparator));
	}
	if (typeof (searchedVal) != "undefined" && searchedVal != "")
	{
		retVal = highlightText(retVal, retVal);
	}
	return retVal;
}

function highlightText(innerHTML, text)
{
	innerHTML = innerHTML.toString();
	// var index = innerHTML.toLowerCase().indexOf(text.toLowerCase());
	var tmp = innerHTML;
	var retVal = innerHTML;
	var splitedText;
	if (text != "")
	{
		if (text.toLowerCase().indexOf(" ") > -1)
		{
			splitedText = text.toLowerCase().split(" ");
		}
		else
		{
			splitedText = [text];
		}
		var counter = 0;
		$.each(splitedText, function (i, textVal)
		{
			var highlightedVal = "";
			while (tmp.toLowerCase().indexOf(textVal.toLowerCase()) >= 0)
			{
				var index = tmp.toLowerCase().indexOf(textVal.toLowerCase());
				highlightedVal += tmp.substring(0, index) + "<span class='highlight'>" + tmp.substring(index, index + textVal.length) + "</span>";
				tmp = tmp.substring(index + textVal.length);
			}
			if (highlightedVal != "")
			{
				tmp = highlightedVal + tmp;
			}
		});
		retVal = tmp;
	}
	return retVal;
}

function userParser(value, searchedVal)
{
	var retVal = "";
	if (value != null && value != "")
	{
		var choices = new Array();
		for (var i = 0; i < window.parent.allUsers.length; i++)
		{
			if (value == window.parent.allUsers[i].Key)
			{
				if (searchedVal != "")
				{
					retVal = highlightText(window.parent.allUsers[i].Value, window.parent.allUsers[i].Value);
				}
				else
				{
					retVal = window.parent.allUsers[i].Value;
				}
				return retVal;
			}
		}
		if (value.indexOf("w|") > -1)
		{
			retVal = value.split("w|")[1];
		}
		else if (value.indexOf('#') > -1)
		{
			choices = value.split(';#');
			for (var i = 0; i < choices.length; i++)
			{
				choices[i] = choices[i].replace(/\d/g, "");
				if (choices[i] != " " && choices[i] != "") retVal += choices[i] + ',';
			}
			retVal = retVal.substring(0, retVal.length - 1);
		}
		else
		{
			retVal = value;
		}
	}
	if (searchedVal != "")
	{
		retVal = highlightText(retVal, retVal);
	}
	return retVal;
}

function choiceParser(value, searchedVal)
{
	var retVal = "";
	if (value != null && value != "")
	{
		var choices = new Array();
		if (value.indexOf('#') > -1)
		{
			choices = value.split(';#');
			for (var i = 0; i < choices.length; i++)
			{
				if (choices[i] != " ") retVal += choices[i] + ',';
			}
			retVal = retVal.substring(1, retVal.length - 2);
		}
		else
		{
			retVal = value;
		}
	}
	if (searchedVal != "")
	{
		retVal = highlightText(retVal, retVal);
	}
	return retVal;
}

function nameParser(value, searchedVal)
{
	if (value != null)
	{
		if (typeof (value) != "undefined")
		{
			if (value.indexOf(";#") > -1)
			{
				value = value.substring(value.indexOf(";#") + 2);
			}
			if (searchedVal != "")
			{
				value = highlightText(value, searchedVal);
			}
		}
		else
		{
			value = "";
		}
	}
	else
	{
		value = "";
	}
	return value;
}

function NameParser(name)
{
    if (value != null) {
        if (typeof (value) != "undefined") {
            if (value.indexOf(";#") > -1) {
                value = value.substring(value.indexOf(";#") + 2);
            }
            if (searchedVal != "") {
                value = highlightText(value, searchedVal);
            } else {
                if (value.length > 25) {
                    value = "<span title='" + value + "'>" + value.substring(0, 25) + " ... </span>"
                }
            }
        } else {
            value = "";
        }
    } else {
        value = "";
    }

    return value;
}

function AuditTrailItem_Click()
{
	
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	
	var rowItem = table.rows('.selected').data()[0];
	
	var itemId=rowItem['HDT_DKEY'];
	var OBJID=rowItem['HDT_OBJ_DKEY'];
	var tblName=rowItem['HDT_NAME'];
	var itemURI=rowItem['URIGETDOCS'];
	
	var width = $(window.parent).width();
	var height = $(window.parent).height();
	var url = "/AuditTrail/ManageAuditTrail.html?CSRFId=${CSRFId}&DBName=${DBName}&itemId=" + itemId + "&itemType=2&UseFM=yes&itemURI="+itemURI+"&OBJID="+OBJID+"&tblName="+tblName;
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_AuditTrail + " - " + tblName, false);
}

function RouteItem()
{
	var ifrm = document.getElementById('DataTableDiv');
	var table=ifrm.contentWindow.table;
	 var rowItem = table.rows('.selected').data()[0];
	    
	    
     var dataSelected = table.rows('.selected').data();
     if (dataSelected.length == 1) 
	{
		var docName;
		
		var rowItem = table.rows('.selected').data()[0];
		docName=rowItem['HDT_NAME'];
		var url = "Route/AddRoute.html?fileId=" + rowItem['HDT_DKEY']+"&UseFM=yes&DBName="+rowItem['HDT_OBJ_DBNAME']+"&TableName="+rowItem['HDT_OBJ_TABLENAME']+"&FilePath="+rowItem['URIGETDOCS']+"&FileRef="+rowItem['URIGETDOCS']+"&DOCNAME="+docName+"&USER="+currentUser+"&CSRFId=${CSRFId}&folderId="+getQuerystring("folderId");
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '700', '500', "${tr.AddRoutes} - "+docName, false ,function () {
	        
	    });		
	}
	else
	{
		window.parent.alertMessage(resources_Warning,"${tr.SelectOneRow}", resources_Ok);
	}

}

function ShowVersionHistory()
{
	

	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();
	var recordTableName = "";

	$.ajax({
		type: "POST",
		url: j2eServerConnector,
		data: {"hdsKey" : rowItem[0]['HDT_DKEY'] ,"s_cmd":"getrecorddbname"},
		async: false,
		success: function (response) {
			recordTableName  = response.recordTableName;
		},
		failure: function (response) {
			alertMessage(resources_Warning, response.d, resources_Ok);
		},
		error:function(response){
			alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
	});
	
	var folderId;
	var DocumentId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId= rowItem[0]['HDT_NODE_ID'];
		DocumentId=rowItem[0]['HDT_DKEY'];
	}
	else
	{
		folderId = selectedFolderId;
	}
	var url;
	if(rowItem[0].TYPE == 'document')
	{
		
		url = "Versions/ManageVersions.html?UseFM=yes&TableName=CSDOCS&DBName=dPortal&folderId=" + folderId + "&fileId=" + DocumentId + "&hasSelectAll=false";
		
	}
	else
	{
		url = "ShowPage?UseFM=yes&DBName=DMS&TableName=" + recordTableName + "&Code=" + rowItem[0]['HDT_OBJ_DKEY'] + "&Template=vRecordFrm.htm&ContextParams=R.ProfileURI=;R.ProfileContext=PRF&Mode=VIEW&DisplayMode=VIEW";
//		url = "Versions/ManageVersions.html?UseFM=yes&isRecord=true&TableName=CSVERSIONS&DBName=dPortal&folderId=" + folderId + "&fileId=" + rowItem[0]['HDT_DKEY'] + "&hasSelectAll=false";
	
	}
	//http://localhost:8080/es/GetDMSRecords?Template=apps/dms/templates/Versions/ManageVersions.html&DBName=dPortal&TableName=CSDOCS&Count=no&fileId=290&hasSelectAll=false
	
	/*
	if(rowItem.CTType =="MULTI")
	{
		url = "Versions/ManageVersions.html?UseFM=yes&folderId=" + folderId + "&record=" + rowItem.UniqueId;
	}
	else if(rowItem.CTType =="SINGLE")
	{
		rowItem.UniqueId.split("%%")[0];
		url = "ShowPage?UseFM=yes&DBName=dPortal&TableName="+rowItem.UniqueId.split("%%")[0]+"&Code="+rowItem.UniqueId.split("%%")[1]+"&Template=vRecordFrm.htm&Mode=UPDATE";
	}*/
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', resources_VersionHistory + " - " + rowItem[0]["HDT_NAME"], false);
}

function CreateNewDocumentByTemplate(templateUrl, folderUrl)
{
	CreateNewWordDocument(siteUrl + templateUrl, siteUrl + "/" + folderUrl, 'SharePoint.OpenDocuments', false, true);
}

function Object_Permission_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	//table = document.getElementById('DataTableDiv').contentWindow.table;
	var url = "";
	var rowItem = table.rows('.selected').data();
	 if (rowItem.length == 1) 
		{
	         //url = "apps/dms/templates/Permissions/PermissionsList.html&permType=item&itemPRF="+rowItem[0]['HDT_OBJ_TABLENAME']+"&hdsDataLstKey="+ rowItem[0]['HDT_DKEY']+"&itemObjId=" + rowItem[0]['HDT_OBJ_DKEY']+"&folderId="+ getQuerystring("folderId") +"&UseFM=yes";
	         //url += "&DBName="+rowItem[0]['HDT_OBJ_DBNAME']+"&TableName=V_DMS_NODE_PERMISSIONS&listId="+rowItem[0]['HDT_NODE_ID'];
	         url = "apps/dms/templates/Permissions/PermissionsList.html&permType=item&itemPRF="+rowItem[0]['HDT_OBJ_DBNAME']
	         url += "&hdsDataLstKey="+ rowItem[0]['HDT_DKEY']+"&itemObjId=" + rowItem[0]['HDT_OBJ_DKEY']
	         url += "&itemTableName="+ rowItem[0]['HDT_OBJ_TABLENAME']+"&itemObjId=" + rowItem[0]['HDT_OBJ_DKEY']
	         url += "&folderId="+ getQuerystring("folderId") +"&UseFM=yes";
             window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '780', '600', "${tr.ManagePermissions} ["+ rowItem[0]['HDT_NAME']+"]", false, function () { /* on close listner Handler*/   },true);
        }
	     else
		{
			window.parent.alertMessage(resources_Warning,"${tr.SelectOneRow}", resources_Ok);
		}


	}	 
	 
	 
	 
function Grid_EditProperties_Click()
{
	
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	// table = document.getElementById('DataTableDiv').contentWindow.table;
	sessionStorage.removeItem("editItems");
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length != 1)
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	else
	{
		var rowItem = table.rows('.selected').data()[0];
		var url =  "";
		if(rowItem.TYPE == 'document')
		{
			
		
			if(rowItem["DCS_LOCKUSER"] == "${se.usercode}")
			{
				
				var requestData = {
						s_cmd : 'getDocumentLockedInfo',
						hdsObjectDkey : rowItem["HDT_DKEY"]					
				}
				
				CallWebMethod(j2eServerConnector, requestData, function (retVal){
					
					var url = "apps/dms/templates/Properties/NewItemProperties.html&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
				    	+rowItem.ContentTypeId+"&DocumentTitleLabel="
				    	+rowItem.DocumentInfosLabel+"&icon="+rowItem["DocIcon"]/* iconsList[rowItem["DocIcon"]] */+"&DocumentInfosLabel="+rowItem["DocumentInfosLabel"]
						+"&CreatedBy="+rowItem["HDT_CREATEDBY"]
						+"&CreatedOn="+rowItem["HDT_DATECREAT"]
						+"&LastModifiedOn="+rowItem["HDT_CREATEDBY"]
						+"&LastModifiedBy="+rowItem["HDT_DATEMODIF"]
						+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="
						
				    	+getQuerystring("folderId", "")+"&IsEdit=editProperties&Code="
				    	+retVal.contentTypeRecordKey+"&hdsListRecord="
				    	+rowItem["HDT_DKEY"]+"&LockedDoc=true";
					
					window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.EditProperties}', false,function(){/*
																																		 * close
																																		 * handler
																																		 */},true);
					
					
				},function(response){
					
					window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
					
				});			
				window.parent.openPropertiesDialog(UniqueIdParser(rowItem["HDT_DKEY"]), rowItem.ListId);
			}
			// else if(rowItem.rowItem[rowItem.HdsDataLstTable+"^LOCKED_BY"] == "")
			else if(rowItem["DCS_LOCKUSER"] == null || rowItem["DCS_LOCKUSER"] == undefined || !rowItem["DCS_LOCKUSER"] || rowItem["DCS_LOCKUSER"] == "" || rowItem["DCS_LOCKUSER"] == "${tr.EMPTY_FIELD}")
			{
				
				var url = "apps/dms/templates/Properties/NewItemProperties.html&DBName=DMS&TableName=DMS_CTTYPE2&choosenContent="
			    	+rowItem.ContentTypeId+"&DocumentTitleLabel="
			    	+rowItem.DocumentInfosLabel+"&icon="+rowItem["DocIcon"]/* iconsList[rowItem["DocIcon"]] */+"&DocumentInfosLabel="+rowItem["DocumentInfosLabel"]
					+"&CreatedBy="+rowItem["HDT_USERCREAT"]
					+"&CreatedOn="+rowItem["HDT_DATECREAT"]
					+"&LastModifiedBy="+""
					+"&LastModifiedOn="+rowItem["HDT_DATEMODIF"]
					+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]+"&NODEID="					
			    	+getQuerystring("folderId", "")
			    	+"&IsEdit=editProperties&Code="
			    	+rowItem["HDT_OBJ_DKEY"]+"&hdsListRecord="
			    	+rowItem["HDT_DKEY"];
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.properties}', false,function(){/* closehande*/},true);
				
			}	
		}
		else
		{
			var url = "apps/dms/templates/Properties/RecordItemProperties.html&hdsDkey="
				+rowItem["HDT_DKEY"]
			    +"&Code="
				+rowItem["HDT_OBJ_DKEY"]
			    +"&choosenContent="
				+rowItem.contentTypeId+"&UseFM=yes&Mode=Edit&folderId="
				+"&CreatedBy="+rowItem["HDT_USERCREAT"]
				+"&CreatedOn="+rowItem["HDT_DATECREAT"]
				/*+"&LastModifiedBy="+rowItem["CNCT^MODIFIED_BY"]*/
				+"&LastModifiedOn="+rowItem["HDT_DATEMODIF"]
				+"&CheckedOutLabel="+rowItem["CheckedOutLabel"]
				+getQuerystring("folderId")
				+"&NODEID="+getQuerystring("folderId")
				+"&DBName=DMS&TableName=DMS_CTTYPE2";
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.EditProperties}', false,function(){/* closehande*/},true);
			
		}
	}
}

function SendByEmail()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length > 0)
	{
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		var itemIds = "";
		for (var i = 0; i < dataSelected.length; i++)
		{
			itemIds += UniqueIdParser(dataSelected[i].UniqueId);
			if (i != dataSelected.length - 1)
			{
				itemIds += ",";
			}
		}
		var width = 780; // $(window).width() - $(window).width() / 4;
		var height = 500; // $(window).height() - $(window).height() / 4;
		var url = "SendByEmail/SendByEmail.html?UseFM=yes&folderId=" + folderId + "&itemIds=" + itemIds;
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_SendByMail, false);
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function MultiCheckIn_Grid()
{
	var folderSelected = false;
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length > 0)
	{
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		var itemIds = [];
		for (var i = 0; i < dataSelected.length; i++)
		{
			if (dataSelected[i].CheckoutUser != "") itemIds.push(UniqueIdParser(dataSelected[i].UniqueId));
			else
			{
                		folderSelected = true;
		                break;				
			}
		}
		if (itemIds.length > 0)
		{
			sessionStorage.setItem("checkInItems", JSON.stringify(itemIds));
			var url = "Actions/CheckInPage.html?multi=1";
			window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '250', resources_CheckIn, false);
		}
		else
		{
			window.parent.alertMessage(resources_Warning, resources_fileCheckedIn, resources_Ok);
		}
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}


/*function UploadToRecordGrid()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length ==1)
	{
		
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		var defaultContentTypeId = "";
		var url = "";
		// EAS Get default Content Type ID
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			data:
			{
				"folderId": folderId,
				"s_cmd": "getcontenttypeorder"
			},
			dataType: "json",
			success: function (retVal)
			{
				var data = retVal.d;
				if (data != "error")
				{
					for (var i = 0; i < data.DataSource.length; i++)
					{
						if (data.DataSource[i].Order == "1")
						{
							defaultContentTypeId = data.DataSource[i].ContentTypeId;
							url = "Upload/UploadOnRecord.html?folderId=" + folderId + "&ContentTypeId=" + defaultContentTypeId +"&UploadOnRecord="+UniqueIdParser(dataSelected[i].UniqueId) ;
						}
					}
					if (url == "")
					{
						url = "Upload/UploadOnRecord.html?folderId=" + folderId+"&UploadOnRecord="+UniqueIdParser(dataSelected[i].UniqueId) ;
					}
				}
				else
				{
					url = "Upload/UploadOnRecord.html?folderId=" + folderId+"&UploadOnRecord="+UniqueIdParser(dataSelected[i].UniqueId) ;
				}
				window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500', '350', resources_UploadSingleFile, false);
			},
			failure: function (response)
			{
				alertMessage(resources_Warning, response.d, resources_Ok);
			}
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}
}*/

function MultipleEdit_Click()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var dataSelected = table.rows('.selected').data();
	if (dataSelected.length > 0)
	{
		var folderId;
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
		{
			folderId = getQuerystring("folderId");
		}
		else
		{
			folderId = selectedFolderId;
		}
		var itemIds = [];
		for (var i = 0; i < dataSelected.length; i++)
		{
			itemIds.push(UniqueIdParser(dataSelected[i].UniqueId));
		}
		if (dataSelected.length == 1)
		{
			Grid_EditProperties_Click();
		}
		else
		{
			window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
			/*
			 * CallWebMethod("DisplayItems.aspx/MatchFilesContentType", {
			 * filesId: itemIds }, function (retVal) { if (retVal.d == "0") {
			 * window.parent.alertMessage(resources_Warning,
			 * resources_NotSameContentType, resources_Ok); } else {
			 * sessionStorage.setItem("editItems", JSON.stringify(itemIds)); var
			 * url = "/Properties/ItemProperties.aspx?multi=1&folderId=" +
			 * folderId + "&ContentTypeId=" + retVal.d + "&mode=edit&itemId=" +
			 * itemIds[0]; window.parent.OpenDialog('DialogIframe', 'DialogDiv',
			 * url, '550', '600', resources_Properties, false, function () {
			 * sessionStorage.removeItem("editItems"); }); } }, function (fail) {
			 * alertMessage(resources_Warning, fail.error.toString(),
			 * resources_Ok); });
			 */
		}
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function Grid_ExportToExcel_Click()
{
	var ifrm = document.getElementById('DataTableDiv');
	ifrm.contentWindow.excelButton_Grid();
	}

function Grid_ExportToPDF_Click()
{
	var ifrm = document.getElementById('DataTableDiv');
	ifrm.contentWindow.pdfButton_Grid();
}

function OpenFolderFromBreadCrumb(folderStructure)
{
	window.parent.$('#jstree').jstree("deselect_all");
	
	var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
	folderStructure.splice(folderStructure.length - 1, 1);
	var currentNode = node;
	while (folderStructure.length > 0 && node && node.state.loaded)
	{
		node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
		if (node)
		{
			folderStructure.splice(folderStructure.length - 1, 1);
			currentNode = node;
		}
	}
	sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
	if (folderStructure.length == 0)
	{
		window.parent.$('#jstree').jstree("select_node", node);
	}
	// findPosition(window.parent.document.getElementById(currentNode.id))[1]
	// - window.parent.$("#jstree")[0].offsetHeight / 2);
	// if (!currentNode.state.opened) {
	window.parent.$("#jstree").jstree("open_node", currentNode);
	if (typeof (window.screen.width) == 'number')
	{
		if ((window.screen.width) < 767)
		{
			treeOpen = false;
			ToggleTreePanel();
		}
	}	

}

function OpenLocation_Click()
{	

	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
    if (obj != undefined) {
        var tr = $(obj.parentElement.parentElement);
        var data = table.row(tr);
        var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
        if (checkedItemsNumber.length == 0) {
            $(tr).find('input[type = "checkbox"]').trigger('click');
        } else {
            $('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
            $(tr).find('input[type = "checkbox"]').trigger('click');
        }
	var rowItem = table.rows('.selected').data()[0];
	sessionStorage.setItem("LocationRowId", UniqueIdParser(rowItem.UniqueId).toString().toLowerCase());
	var folderId;
	var data = {
		itemId: UniqueIdParser(rowItem.UniqueId),
		"s_cmd": "GetFolderHeirarchyById"
	};
	var rootNode = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + webId));
	window.parent.$("#jstree").jstree("open_node", rootNode);
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		window.parent.$('#jstree').jstree("deselect_all");
		folderStructure = retVal.d;
		var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
		folderStructure.splice(folderStructure.length - 1, 1);
		var currentNode = node;
		while (folderStructure.length > 0 && node && node.state.loaded)
		{
			node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
			if (node)
			{
				folderStructure.splice(folderStructure.length - 1, 1);
				currentNode = node;
			}
		}
		sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
		if (folderStructure.length == 0)
		{
			window.parent.$('#jstree').jstree("select_node", node);
		}
		// if (!currentNode.state.opened) {
		window.parent.$("#jstree").jstree("open_node", currentNode);
		if (typeof (window.screen.width) == 'number')
		{
			if ((window.screen.width) < 767)
			{
				treeOpen = false;
				ToggleTreePanel();
			}
		}
		// }
	}, function (fail) {
		 alertMessage(resources_Warning, fail.responseText, resources_Ok);
			
	});
    }
}
function GetCurrentPageName() {
    var locationS = window.location.href.toLocaleLowerCase();
    var currentPageName = locationS[locationS.length - 1];
    currentPageName = currentPageName.replace(/\#$/, "");
    return currentPageName;
}

function UploadMultiOnRecordMenu() {
	
	var ifrm = document.getElementById('DataTableDiv');	
	table=ifrm.contentWindow.table;
	
	var rowItem = table.rows('.selected').data()[0];
	
	
	var browserInfo = getBrowserInfo();
	if (browserInfo === "MSIE 9") {
		GetMainParentWindow(window).alertMessage(resources_Warning,
				resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} else {
		var folderId;
		var url = "";
		var defaultContentTypeId = "";
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "") {
			folderId = getQuerystring("folderId");
		} else {
			folderId = selectedFolderId;
		}

		url = "/Upload/UploadMultiple.html?hdsDatalst="+rowItem['HDT_DKEY']+"&folderId=" + folderId + "&UseFM=yes&close=FromMenu&RecordMulti=yes"+"&CSRFId="+getQuerystring("CSRFId","");
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900',
				'600', resources_UploadMultipleFiles, false);

	}

}



function ScanMultiOnRecordMenu() {
	
	var ifrm = document.getElementById('DataTableDiv');	
	table=ifrm.contentWindow.table;
	
	var rowItem = table.rows('.selected').data()[0];
	
	
	 var dataSelected = table.rows('.selected').data()
	var browserInfo = getBrowserInfo();
	if (browserInfo === "MSIE 9") {
		GetMainParentWindow(window).alertMessage(resources_Warning,
				resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} else {
		var folderId;
		var url = "";
		var defaultContentTypeId = "";
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "") {
			folderId = getQuerystring("folderId");
		} else {
			folderId = selectedFolderId;
		}
		
		window.parent.sessionStorage.backToUrl = window.location.href;
		   if (dataSelected.length == 1) {
		url = "Upload/ScanDocument.html?hdsDataList="+rowItem['HDT_DKEY']+"&folderId=" + folderId + "&close=Menu&UseFM=yes&RecordScan=true"+"&CSRFId="+getQuerystring("CSRFId","");
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900',
				'600', resources_UploadMultipleFiles, false);
		   }else{
	            window.parent.alertMessage(resources_Warning,resources_SelectRow, resources_Ok);
	        }
	}
	
}
	
function addSingleFileButton() {
	
	var url = "apps/dms/templates/Properties/RecordItemProperties.html&UseFM=yes&folderId="+getQuerystring("folderId")+"&NODEID="+getQuerystring("folderId")+"&DBName=DMS&TableName=DMS_CTTYPE2"+"&CSRFId="+getQuerystring("CSRFId","");
	// parent.OpenDialog('DialogIframe', 'DialogDiv', url, '900', '600', '${tr.Record}', false,function(){/* close handler*/},true);
	parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window.top).width(), $(window.top).height(), '${tr.Record}', false,function(){Refresh_Click();/* close handler*/},true);
	 
    hideLoading();
	
	
}

//Ajd 
function GoToLocationMenu()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	var rowItem = table.rows('.selected').data();

	ifrm.contentWindow.GoToLocations(rowItem[0]['PATH_ID'],rowItem[0]['HDT_DKEY'],true);

}

function AddDocumentLink()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data()[0];
	var dataSelected = table.rows('.selected').data();
	
	if (dataSelected.length == 1) {
		if($('#ShowOnlyLinks').is(":checked"))
		{
			var url = "apps/dms/templates/Link/LinkGridView.html&UseFM=yes&itemId="+rowItem['HDSDATALST^OBJ_DKEY']+"&isLink="+$('#ShowOnlyLinks').is(":checked")+"&CSRFId="+"${CSRFId}";
			parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1200', '600', '${tr.DocumentLinks}', false,function(){/* close handler*/},true);
		}	
		else
		{
			var url = "apps/dms/templates/Link/LinkGridView.html&UseFM=yes&itemId="+rowItem['HDSDATALST^DKEY']+"&isLink="+$('#ShowOnlyLinks').is(":checked")+"&CSRFId="+"${CSRFId}";
			parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1200', '600', '${tr.DocumentLinks}', false,function(){/* close handler*/},true);
		}
	}else{
		window.parent.alertMessage(resources_Warning,resources_SelectRow, resources_Ok);
	}
}

function AddDocumentLink()
{
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data()[0];
	var dataSelected = table.rows('.selected').data();
	
	if (dataSelected.length == 1) {
		var url = "apps/dms/templates/FileHistory.html&type=2&UseFM=yes&DocumentId=" +rowItem['HDT_DKEY']+"&readOnly=false";
		parent.OpenDialog('DialogIframe','DialogDiv', url, '1000','400', resources_FileHistory, false,function () {/*window.location.href = window.location.href;*/});
//		if($('#ShowOnlyLinks').is(":checked"))
//		{
//			var url = "apps/dms/templates/Link/LinkGridView.html&UseFM=yes&itemId="+rowItem['HDSDATALST^OBJ_DKEY']+"&isLink="+$('#ShowOnlyLinks').is(":checked")+"&CSRFId="+"${CSRFId}";
//			parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1200', '600', '${tr.DocumentLinks}', false,function(){/* close handler*/},true);
//		}	
//		else
//		{
//			var url = "apps/dms/templates/Link/LinkGridView.html&UseFM=yes&itemId="+rowItem['HDSDATALST^DKEY']+"&isLink="+$('#ShowOnlyLinks').is(":checked")+"&CSRFId="+"${CSRFId}";
//			parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1200', '600', '${tr.DocumentLinks}', false,function(){/* close handler*/},true);
//		}
	}else{
		window.parent.alertMessage(resources_Warning,resources_SelectRow, resources_Ok);
	}
}

function ImportExcel()
{
    var width;
    var height;
    
    width = 500;
    height = 350;
	var folderId;
	if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "")
	{
		folderId = getQuerystring("folderId");
	}
	else
	{
		folderId = selectedFolderId;
	}
	
	var url = "Upload/ImportExcel.html?folderId=" + folderId +"&UseFM=yes&TableName="+tableName;
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_ImportExcel, false,function(){Refresh_Click();/* close handler*/});
	
}
 
function locateNode(nodeId, relatedColumn){
	var ifrm = document.getElementById('DataTableDiv');	
	var table=ifrm.contentWindow.table;	
	var rowItem = table.rows('.selected').data();
	if(rowItem.length == 0)
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	else{
		var text = "";
		if(relatedColumn.indexOf("-")){
			var columnsArray = relatedColumn.split("-");
			for(var i=0; i < columnsArray.length; i++){
				if(rowItem[0][columnsArray[i]] != undefined){
					if(i > 0)
						text += "-";
					if(columnsArray[i].indexOf("_DATE") > -1)
						text += rowItem[0][columnsArray[i]].substring(6);
					else
						text +=  rowItem[0][columnsArray[i]];
				}
			}
			if(text=="-")
				text = "";
		}
		else
			if(rowItem[0][relatedColumn] != undefined)
				text = rowItem[0][relatedColumn];
		top.$("#txtSearchFolder").val(text);
		top.searchTree(nodeId, text, false, true);
//		var currentNode = top.$('#jstree').jstree(true).get_node(nodeId);
//		for(var i = 0; i < currentNode.children.length; i++){
//			currentNode = top.$('#jstree').jstree(true).get_node(currentNode.children[i]);
//			console.log(currentNode);
//			top.$("#jstree").jstree("open_node", currentNode.children[i]);
//		};
	}
}

function RMSLoanRequest()
{
	var ifrm = document.getElementById('DataTableDiv');
	var table = ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();

	if (rowItem.length > 0) {
		var RMSitemIds = [];
		var itemIds = [];
		var fileRefs = [];
		// itemIds.push(UniqueIdParser(rowItem.UniqueId));
		for (var i = 0; i < rowItem.length; i++) {
			if (rowItem[i]['HDT_RMS_DOCUMENT_ID'] != null && rowItem[i]['HDT_RMS_DOCUMENT_ID'] != "") 
			{
				RMSitemIds.push(rowItem[i]['HDT_RMS_DOCUMENT_ID']);
			} else 
			{
				window.parent.alertMessage("not found", "Some Records Not Found In RMS", resources_Ok);
				return;
			}
		}

		var page = "GetRecords?DBName=dPortal&TableName=PRET&Template=/apps/ARCHIVES/Templates/core_ui/comm/pretAddElem&elemType=DOCUMENT&keys="
				+ RMSitemIds;

		var $dialog = $('<div></div>').html('<iframe style="border: 0px; " src="' + page 
				+ '" width="100%" height="100%"></iframe>').dialog({
			autoOpen : false,
			modal : true,
			height : 600,
			width : 800,
			title : ""
		});
		$dialog.dialog('open');
	}
	else 
	{
		window.parent.alertMessage("not found", "please select items", resources_Ok);
		return;
	}
}

function addRMSDocumentRecord(dbName, tableName, context, target) 
{
	var ifrm = document.getElementById('DataTableDiv');
	var table = ifrm.contentWindow.table;
	var rowItem = table.rows('.selected').data();
	
//	if (rowItem.length > 0 ) {
	if (rowItem.length == 1) {
		var itemIds = [];
		var fileRefs = [];
		// itemIds.push(UniqueIdParser(rowItem.UniqueId));
		for (var i = 0; i < rowItem.length; i++) {
			    var xmlHttp = XmlHttp.create();
			    var bAsync = false;
			    var xml = '';                
			    var xml = '<?xml version="1.0"?>\n';
			    xml += '<methodCall>\n';
			    xml += '<methodName>INSERTDATA</methodName>\n';
			    xml += '  <' + 'params>\n';
			    xml += '    <param>\n';
			    xml += '      <value>\n';
			    xml += '      <struct>\n';
			    xml += '        <member>\n';
			    xml += '          <name>Data</name>\n';
			    xml += '          <value><string><![CDATA[\n';
			    xml += '<DOCUMENT>\n'
			    xml += '<record UniqueKeyValue="">\n';
			    xml += '<DMS_NODE_ID>' + "[[[[[[" + rowItem[i]['HDT_NODE_ID']  + ']]]]]]</DMS_NODE_ID>\n';
			    xml += '<DMS_HDS_ID>' + "[[[[[[" + rowItem[i]['HDT_DKEY'] + ']]]]]]</DMS_HDS_ID>\n';
			    xml += '<APPLICATION>DMS</APPLICATION>\n';
			    xml += '</record>\n';

			    xml += "</DOCUMENT>" +
			    		"]]></string></value></member><member><name>TableName</name><value><string>DOCUMENT</string></value></member><member><name>DBName</name><value><string>dPortal</string></value></member><member><name>ProfileContext</name><value><string>PRF</string></value></member></struct></value></param></params> </methodCall>";
			    //alert(xml);
			    xmlHttp.open('POST', 'Modify?DBName=dPortal&TableName=DOCUMENT&Mode=INSERT', bAsync);
			    xmlHttp.setRequestHeader('charset', 'UTF-8');
			    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			    xmlHttp.send(xml);
			    console.log (xmlHttp.response);
			    var vStr = xmlHttp.responseText;
			    var resarray = vStr.split("="); 
			    var NewKey = '';
			    if(resarray[1])
			    	NewKey = resarray[1].replace('\r','').replace('\n','');

			    if (vStr != '' && resarray != null && resarray.length>1 && resarray[0] == 'NewKey' &&  resarray[1] != '' ){
	                var xmlHttp2 = XmlHttp.create();
	                var bAsync = false;
	                var xml = '';                
	                var xml = '<?xml version="1.0"?>\n';
	                xml += '<methodCall>\n';
	                xml += '<methodName>UpdateData</methodName>\n';
	                xml += '  <' + 'params>\n';
	                xml += '    <param>\n';
	                xml += '      <value>\n';
	                xml += '      <struct>\n';
	                xml += '        <member>\n';
	                xml += '          <name>Data</name>\n';
	                xml += '          <value><string><![CDATA[\n';
	                xml += '<HDSDATALST>\n'
	                xml += '<record UniqueKeyValue="' + rowItem[i]['HDT_DKEY'] + '">\n';
	                xml += '<RMS_DOCUMENT_ID>' + "[[[[[[" + parseInt(resarray[1])  + ']]]]]]</RMS_DOCUMENT_ID>\n';
	                 xml += '</record>\n';
	                xml += "</HDSDATALST>]]></string></value></member><member><name>TableName</name><value><string>HDSDATALST</string></value></member><member><name>DBName</name><value><string>DMS</string></value></member><member><name>ProfileContext</name><value><string>PRF</string></value></member></struct></value></param></params> </methodCall>";
							  
	                xmlHttp2.open('POST', 'Modify?DBName=DMS&TableName=HDSDATALST&Mode=update', bAsync);
	                xmlHttp2.setRequestHeader('charset', 'UTF-8');
	                xmlHttp2.setRequestHeader('RequestType', 'XmlHttpStream');
	                xmlHttp2.send(xml);
	                var vStr2 = xmlHttp2.responseText;
			    }
			    ifrm.contentWindow.Refresh_Click();
			    
//			    NewKey = '3';
				var page = "ShowPage?UseFM=yes&DBName=dPortal&TableName=DOCUMENT&Code=" + NewKey
						+ "&Template=Records/frmUpdate.htm&IsUKFieldAlpha=false&DisplayToolbar=true&BasketType=";
				
				var windowHeight = $(window).height();
				
				var $dialog = $('<div></div>').html('<iframe style="border: 0px; " src="' + page + '" width="100%" height="100%"></iframe>')
				.dialog({
					autoOpen : false,
					modal : true,
					height : windowHeight - 50,
					width : 1000,
					title : ""
				});
				$dialog.dialog('open');
		}		 
	} 
	else 
	{
//		window.parent.alertMessage("not found", "please select items", resources_Ok);
		window.parent.alertMessage("not found", "Select One Row", resources_Ok);
		return;
	}
}

function ApprovedFilters(){
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}&containsSearch=true&HDSAuditFilter=Approved");
}

function DisapprovedFilters(){
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}&containsSearch=true&HDSAuditFilter=Disapproved");
}

function ALLRecFilters(){
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}");
}

function WithoutAuditFilters(){
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}&containsSearch=true&HDSAuditFilter=Without");
}

function NeedReviewFilters(){
	$('#DataTableDiv').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&showLinks=true&viewId="+$("#ViewsSelect").find(":selected").val()+"&customView=true&SpecificName=yes&CSRFId="+getQuerystring("CSRFId")+"&folderId="+getQuerystring("folderId")+"&DBName=DMS&TableName="+getQuerystring("TableName2")+"&l_tableparams="+getQuerystring("l_tableparams")+"&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&CSRFId=${CSRFId}&containsSearch=true&HDSAuditFilter=NeedReview");
}

function OpenTableProperties(){
	var folderId = getQuerystring("folderId");
    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: {"folderId" : folderId,"s_cmd":"getnodetablename"},
        async: false,
        success: function (response) {
        	if(response != null && response != '' && response != 'null'){
		    	var url = "ShowPage?UseFM=yes&Template=Records/description/frmDescription.htm&DBName=DMS&TableName="+ response;
		    	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, top.$("body").width(), top.$("body").height(), "${tr.AlertMe}");
        	}
        },
        failure: function (response) {
            alertMessage(resources_Warning, response.d, resources_Ok);
        },
		error:function(response){
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
    }); 
}
