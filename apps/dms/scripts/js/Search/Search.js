var contentTypeFieldId; 
var contentTypes;
var fields;
contentTypeEnabled = true;
listPermission = '';
isWebSearch = 'True';
currentWebURL = 'http://mrelap';
webTitle = 'DMS';
varg_presenceEnabled = true;
varg_wsaEnabled = false;
varg_wsaQoSEnabled = false;
varg_wsaQoSDataPoints = [];
varg_wsaLCID = 1033;
varg_wsaListTemplateId = null;
varg_wsaSiteTemplateId = 'STS#0';
var_fV4UI = true;
var togglePreview = true;
var toggleGrid = true;
var viewerLoaded = false;
var metaChecked = false;
var toolbarHeight;
var currentLanguage = "${se.language1}";
var currentOpendObject;
var pasteItemDisabled;
var pasteFolderId;

function NavigateFormGridButton(objectToOpen)
{
	parent.parent.closePreviewTab();
	var data = $('#DataTableDiv')[0].contentWindow.table.row('.selected').data();

	if(objectToOpen == 'close')
	{

		$("#PreviewDiv").hide();
		$("#GridControlDiv").show();
		togglePreview = true;
		$("#GridControlDiv").css("width", "100%");
		ResizeDataTableContainer(100);
		//RefreshToolbar();
		ResizeDataTableDiv(true);
		$("#topBar").show();
		/* $('#tabs').tabs('destroy'); */
		var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
		if ("${se.language1}"=="AR")
		{
			$(".buttonDiv").css("margin-right", parentWidth + "px");
		}
		else
		{
			$(".buttonDiv").css("margin-left", parentWidth + "px");
		}
		$("#views").show();
		return;
	
	}
	if(currentOpendObject == objectToOpen){
			if (togglePreview )
			{
				// window.parent.showLoading();
				//$("#PreviewDiv").show();
				// $("#tabs").tabs(); 
				if ((isFirefox || isChrome) && ("${se.language1}"=="AR"))
				{
					$(".ui-tabs .ui-tabs-nav li").css("float", "right");
					$("#viewerToggleIcon").css("transform", "rotate(0deg)");
				}
				if ("${se.language1}"=="AR")
				{
					$("#viewerToggleIcon").attr("title", resources_MinPreview);
					$("#viewerToggleIcon").removeClass("fa-angle-double-up");
					$("#viewerToggleIcon").addClass("fa-angle-double-down");
				}
				$("#GridControlDiv").css("width", "50%");
				
				
				ResizeDataTableContainer(50);
				//$("#topBar").hide();

				
				//RefreshToolbar();
				ResizeDataTableDiv();
				
				var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
				if ("${se.language1}"=="AR")
				{
					ResizeDataTableDiv();
					$(".buttonDiv").css("margin-right", parentWidth / 8 + "px");
				}
				else
				{
					$(".buttonDiv").css("margin-left", parentWidth / 8 + "px");
				}
				if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
				{
					LoadProperties();
					viewerLoaded = false;
					var tableName = 'HDSDATALST';
					var DBName = data['HDT_OBJ_DBNAME'];
					var code = data['HDT_DKEY'];
					LoadViewer(tableName, DBName, code);
					viewerLoaded = true;
					firstClick = false;
				}
				var tableName = 'HDSDATALST';
				var DBName = data['HDT_OBJ_DBNAME'];
				var code = data['HDT_DKEY'];
				LoadViewer(tableName, DBName, code,data);
				// $("#tabs").tabs("option", "active", 2); 
				togglePreview = false;
				$("#views").hide();
				
			}
			else
			{
				$("#PreviewDiv").hide();
				$("#GridControlDiv").show();
				togglePreview = true;
				$("#GridControlDiv").css("width", "100%");
				ResizeDataTableContainer(100);
				//RefreshToolbar();
				ResizeDataTableDiv(true);
				$("#topBar").show();
				/* $('#tabs').tabs('destroy'); */
				var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
				if ("${se.language1}"=="AR")
				{
					$(".buttonDiv").css("margin-right", parentWidth + "px");
				}
				else
				{
					$(".buttonDiv").css("margin-left", parentWidth + "px");
				}
				$("#views").show();
			}
			
		}
		else
		{

			// window.parent.showLoading();
			//$("#PreviewDiv").show();
			// $("#tabs").tabs(); 
			if ((isFirefox || isChrome) && ("${se.language1}"=="AR"))
			{
				$(".ui-tabs .ui-tabs-nav li").css("float", "right");
				$("#viewerToggleIcon").css("transform", "rotate(0deg)");
			}
			if ("${se.language1}"=="AR")
			{
				$("#viewerToggleIcon").attr("title", resources_MinPreview);
				$("#viewerToggleIcon").removeClass("fa-angle-double-up");
				$("#viewerToggleIcon").addClass("fa-angle-double-down");
			}
			$("#GridControlDiv").css("width", "50%");
			
			
			ResizeDataTableContainer(50);
			//$("#topBar").hide();

			
			//RefreshToolbar();
			ResizeDataTableDiv();
			
			var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
			if ("${se.language1}"=="AR")
			{
				ResizeDataTableDiv();
				$(".buttonDiv").css("margin-right", parentWidth / 8 + "px");
			}
			else
			{
				$(".buttonDiv").css("margin-left", parentWidth / 8 + "px");
			}
			if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
			{
				LoadProperties();
				viewerLoaded = false;
				var tableName = 'HDSDATALST';
				var DBName = data['HDT_OBJ_DBNAME'];
				var code = data['HDT_DKEY'];
				LoadViewer(tableName, DBName, code);
				viewerLoaded = true;
				firstClick = false;
			}
			var tableName = 'HDSDATALST';
			var DBName = data['HDT_OBJ_DBNAME'];
			var code = data['HDT_DKEY'];
			LoadViewer(tableName, DBName, code,data);
			// $("#tabs").tabs("option", "active", 2); 
			togglePreview = false;
			$("#views").hide();
			
		
		}
			currentOpendObject = objectToOpen;
		
	}


function ResizeDataTableDiv() {
    toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
    $("#DataTableDiv").css("height", "calc(100% - (" + 47 + "px))");
    // var table = $('#DataTable').DataTable();
    // table.columns.adjust().draw();
    CheckGridScrollbar();
    CheckGridEmpty();
}


function CheckGridEmpty()
{
	if ($('#DataTable tbody tr').length == 1 && $('#DataTable tbody tr td').hasClass("dataTables_empty"))
	{
		$("#ToggleFilter").click();
	}
}
function CheckGridScrollbar()
{
	
	var h1=$("#DataTableDiv")[0].contentWindow.$(".dataTables_scrollBody").get(0).scrollHeight;
	var h2=$("#DataTableDiv")[0].contentWindow.$(".dataTables_scrollBody").height();
	
	if (h1 > h2)
	//if ($("#DataTableDiv .dataTables_scrollBody").get(0).scrollHeight > $('#DataTableDiv')[0].height)
	{
	
		$("#DataTableDiv .dataTables_scrollHead").css("width", "calc(100% - 15px)");
		if ("${se.language1}"=="AR")
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-left", "15px");
		}
		else
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-right", "15px");
		}
	}
	else
	{
		$("#DataTableDiv .dataTables_scrollHead").css("width", "100%");
		if ("${se.language1}"=="AR")
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-left", "0px");
		}
		else
		{
			$("#DataTableDiv .dataTables_scrollHead").css("margin-right", "0px");
		}
	}
}
function ResizeDataTableContainer(percent)
{
	
	var genericGridContainerSize = document.getElementById("SearchResult").clientWidth;
	genericGridContainerSize = genericGridContainerSize * (percent / 100);
	$('#DataTableDiv').css("width", genericGridContainerSize);

}
function SelectPropertiesTab() {
    viewerLoaded = false;
    $("#tabsPreview").tabs("option", "active", 3);
    $("#viewerFrame").attr('src', '');
    LoadViewer();
}

function OpenFullViewerPanel() {
    if (toggleGrid) {
        $("#GridControlDiv").hide();
        $("#PreviewDiv").css("width", "100%");
        $("#tabs > ul").css("cssText", "left:0 !important");
        if ("${se.language1}" == "AR") {
            $("#viewerToggleIcon").attr("title", resources_MaxPreview);
            $("#viewerToggleIcon").removeClass("fa-angle-double-down");
            $("#viewerToggleIcon").addClass("fa-angle-double-up");
        } else {
            $("#viewerToggleIcon").attr("title", resources_MinPreview);
            $("#viewerToggleIcon").removeClass("fa-angle-double-up");
            $("#viewerToggleIcon").addClass("fa-angle-double-down");
        }
        if ($(".ui-state-active").attr("id") != "closeId") {
            $(".ui-state-active").click();
        }
        toggleGrid = false;
    } else {
        $("#GridControlDiv").show();
        $("#GridControlDiv").css("width", "50%");
        $("#tabs > ul").css("cssText", "left:50% !important");
        // ResizeDataTableContainer(50);
        $("#PreviewDiv").css("width", "calc(50% - 1px)");
        if ("${se.language1}" == "AR") {
            $("#viewerToggleIcon").attr("title", resources_MinPreview);
            $("#viewerToggleIcon").removeClass("fa-angle-double-up");
            $("#viewerToggleIcon").addClass("fa-angle-double-down");
        } else {
            $("#viewerToggleIcon").attr("title", resources_MaxPreview);
            $("#viewerToggleIcon").removeClass("fa-angle-double-down");
            $("#viewerToggleIcon").addClass("fa-angle-double-up");
        }
        if ($(".ui-state-active").attr("id") != "closeId") {
            $(".ui-state-active").click();
        }
        toggleGrid = true;
    }
}


function LoadViewer(tableName, DBName, code,data)
{

	if (!viewerLoaded)
	{
		if (typeof (GetMainParentWindow(window).custom_viewerMode) != "undefined")
		{
			viewerMode = GetMainParentWindow(window).custom_viewerMode;
		}
		var data = {
				"itemId":data["HDT_DKEY"],
				"s_cmd": "geturlrecord"
			};

			CallWebMethod(j2eServerConnector, data, function (retVal)
			{
				if (retVal.URIGETDOCS != undefined)
				{
					url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + retVal.URIGETDOCS +"&ItemGuidHiddenField="+code+"&fromDMS=true"+"&DmsHdsDkey="+code;
					$("#viewerFrame").attr('src', url);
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



$(window).keypress(function(event) {
    if (event.keyCode == 13) {
        SearchData();
        $("#GridControlDiv").show();
        event.preventDefault();
    }
});
window.onresize = function() {
    if ($('#DataTable tbody tr').length > 0) {
        ResizeDataTableDiv();
       // RefreshToolbar();
    }
};
$(document).ready(function() {
    $("#MainDiv").css("display", "block");
    $("#MainDiv").css("height", "100%");
    $("#MainDiv").css("width", "100%");
    if ("${se.language1}" == "AR") {
        $("head").append('<link href="apps/dms/scripts/css/jquery.dataTables.ar-SA.css" rel="stylesheet" />');
        currentLanguageC = "ar";
    } else {
        $("head").append('<link href="apps/dms/scripts/css/jquery.dataTables.min.css" rel="stylesheet" />');
        currentLanguageC = "en";
    }
    if (getQuerystring("fromDisplayQueries") == "yes") {
        SearchData()
    }
    
    $("#DialogDiv", parent.document).parent().css("display", "block");
    window.parent.hideLoading();
    initFrame($('#contentTypeSearchSelect'));
    
    //mhm
    window.addEventListener("click", removeContextStyleFrame);
	parent.window.addEventListener("click", removeContextStyleFrame);

    
});


//mhm
function removeContextStyleFrame(){
	if(document.getElementById("DataTableDiv").contentWindow && document.getElementById("DataTableDiv").contentWindow.$)
		document.getElementById("DataTableDiv").contentWindow.$(".ui-helper-hidden").hide()
}



function ManageParentContentType(obj) {
    var location = window.location.href.split("&ContentTypeId")[0];
    if (location.indexOf("parentTypeId=") > -1) {
        location = location.replace(/(parentTypeId=)[^\&]+/, '$1' + $(obj).val());
    } else {
        if (location.indexOf("folderId=") > -1) {
            location += "&parentTypeId=" + $(obj).val();
        } else {
            location += "?parentTypeId=" + $(obj).val();
        }
        var parentTypeId = $(obj).val();
        if (parentTypeId != 1) {
            $("#includeSubs").prop('checked', false);
            $("#metasearch").prop('checked', false);
            $("#metasearch").hide();
            $("#includeSubs").hide();
        }
    }
    window.location.href = location;
}

function SelectContentType(obj) {
    var selectedTableName = $("option:selected", obj).attr('tablename');
    // window.parent.showLoading();
    if ($(obj).val() != "selectContentType") {
        var location = window.location.href;
        if (location.indexOf("TableName=") > -1) {
            location = location.replace(/(TableName=)[^\&]+/, '$1' + selectedTableName);
        }
        if (location.indexOf("ContentTypeId=") > -1) {
            location = location.replace(/(ContentTypeId=)[^\&]+/, '$1' + $(obj).val());
        } else {
            if (location.indexOf("folderId=") > -1) {
                location += "&ContentTypeId=" + $(obj).val();
            } else {
                location += "?ContentTypeId=" + $(obj).val();
            }
        }
        if (location.indexOf("parentTypeId=") > -1) {
            location = location.replace(/(parentTypeId=)[^\&]+/, '$1' + $("#parentContentTypes").val());
        } else {
            if (location.indexOf("folderId=") > -1) {
                location += "&parentTypeId=" + "";
            } else {
                location += "?parentTypeId=" + "";
            }
        }
        window.location.href = location;
    }
}

function ChangeCheckingStatus(obj) {
    $('.chk').each(function() {
        this.checked = $(obj).is(':checked');
    });
}

var queryToSend;
var fromDisplayQueries = true;
function SearchData() {
	

	$("#SearchTemplate").height($("#SearchTemplate").height()-$("#searchFieldSet").height())
    
    var tableToSend;
  
    var contentType;
    var showLinks = 'false';
    var contentTypeIdToSend;
    var folderIdToSend;
    if (getQuerystring("fromDisplayQueries") == "yes" && fromDisplayQueries == true) {
        tableToSend = getQuerystring("tableToSend");
        queryToSend = getQuerystring("queryToSend");
        contentTypeIdToSend = getQuerystring("contentTypeIdToSend");
        folderIdToSend = getQuerystring("folderIdToSend");
        fromDisplayQueries = false;
    } else {
        var e = document.getElementById("contentTypeSearchSelect");
        tableToSend = e.options[e.selectedIndex].value;
        contentType = e.options[e.selectedIndex].getAttribute("type");
        queryToSend = encodeURIComponent(document.getElementById("SearchTemplate").contentWindow.getSearchQuery(true));
        contentTypeIdToSend = e.options[e.selectedIndex].getAttribute("cid");
        folderIdToSend = getQuerystring('folderId');
    }
    $.ajax({
        type: "POST",
        url: j2eServerConnector,
        // The key needs to match your method's input parameter (case-sensitive).
        dataType: "json",
        data: {
            "menuType": "grid",
            "s_cmd": "getmenus",
            "folderId": folderIdToSend
        },
        success: function(retVal) {
            toolbarControls = retVal.GRID;
            menuItems = retVal.GRID;
            contextMenuItems = retVal.CONTEXT;
            
            $('#DataTableDiv').show();
            
            $.when($.getScript('ShowPage?Template=apps/dms/scripts/js/Common/GenericGrid.js&UseFM=yes')).done(function() {
                if(contentType && contentType.toLowerCase() == 'r')
                {
                	showLinks = 'true';
                }
                	
                $("#DataTableDiv").show();
               // document.getElementById("DataTableDiv").src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+contentTypeIdToSend+"&searchContentTypeTable=" + tableToSend + "&searchConditions=" + encodeURI(queryToSend) + "&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend + "&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId=&showLinks="+showLinks;
              var newUrl = UpdateQueryString("searchContentTypeId",contentTypeIdToSend);
              newUrl = UpdateQueryString("searchContentTypeTable",tableToSend,newUrl);
              newUrl = UpdateQueryString("SpecificName","yes",newUrl);
              newUrl = UpdateQueryString("containsSearch","true",newUrl);
              newUrl = UpdateQueryString("folderId",folderIdToSend,newUrl);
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
              
              window.history.pushState('page2', 'Title',newUrl);
                CallWebMethod("GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+contentTypeIdToSend+
                		"&searchContentTypeTable=" + tableToSend +
                		"&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend +
                		"&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId="+getQuerystring("viewId")+"&showLinks="+showLinks,
                		
                		{"searchConditions":  encodeURI(queryToSend) }, function(retVal) {
                	
                	
                }
                ,function(retVal,retVal1,retVal2){

                	var iframe = document.getElementById('DataTableDiv');
                	iframe = iframe.contentWindow || ( iframe.contentDocument.document || iframe.contentDocument);

                	iframe.document.open();
                	iframe.document.write(retVal.responseText);
                	iframe.document.close();
                });
                
                $("#ToggleFilter").click();
                $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
                $("#MainDiv").hide();
                $("#DisplaySearchResult").css("height", "100%");
                $("#DisplaySearchResult").css("display", "block");
                $("#SearchResult").css("height", "100%");
                $("#DataTableDiv").css("height", "calc(100% - 47px)");
                $("#buttonsAction").html("");
                BuildToolbarButtons();
               // buildDynamicGrid("${TableName}", $.getUrlVars('folderId').folderId);
               // RefreshToolbar();
                window.parent.hideLoading();
            }); /*Will soon never use the generic Grid AJD Modification*/
        }
    });
}
var isOpened = true;

function openFullSearchResult() {
    if (isOpened) {
        $("#MainDiv").css("height", "80%");
        var searchTemplateHeight = $("#MainDiv").height() - 145;
        $("#MainDiv #SearchTemplate").css("height", searchTemplateHeight + "px");
        $("#MainDiv").slideDown("fast");
        $("#DisplaySearchResult").css("height", "50%");
        $("#SearchResult").css("height", "100%");
        $("#DataTableDiv").css("height", "calc(100% - 47px)");
        $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Up.svg");
        isOpened = false;
    } else {
        $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
        $("#MainDiv").slideUp("fast");
        $("#DisplaySearchResult").css("height", "100%");
        $("#SearchResult").css("height", "100%");
        $("#DataTableDiv").css("height", "calc(100% - 47px)");
        isOpened = true;
    }
}

function ValidateDateFormat(selectedDate) {
    var re = /^\d{1,2}\/\d{1,2}\/\d{4}$/;
    // var r = getLocaleDateString();
    if (selectedDate.value != '' && !selectedDate.value.match(re)) {
        // alert("Invalid date format: " + form.startdate.value);
        $("#" + selectedDate.id + "_notif").html(resources_InvalidDateFormat);
        $(selectedDate).css("border-color", "red");
        // GetMainParentWindow(window).alertMessage(resources_Warning,
        // resources_PleaseFillRequired, resources_Ok);
        selectedDate.focus();
        return false;
    }
    // try {
    Date.parse(selectedDate.value);
    if (new Date(selectedDate.value) == "Invalid Date") {
        $("#" + selectedDate.id + "_notif").html(resources_InvalidDateFormat);
        $("#" + selectedDate.id).css("border-color", "red");
        // GetMainParentWindow(window).alertMessage(resources_Warning,
        // resources_PleaseFillRequired, resources_Ok);
        selectedDate.focus();
        return false;
    } else {
        $("#" + selectedDate.id + "_notif").html("");
        $("#" + selectedDate.id).css("border-color", "");
    }
    // } catch (e) {
    // }
    return true;
}

function ValidateNumber(selectedNumber) {
    if ((!isNaN(parseFloat($(selectedNumber).val())) && isFinite($(selectedNumber).val())) || $(selectedNumber).val().trim() == "") {
        $("#" + selectedNumber.id + "_notif").html("");
        $("#" + selectedNumber.id).css("border-color", "");
        return true;
    }
    $("#" + selectedNumber.id + "_notif").html(resources_InvalidNumber);
    selectedNumber.focus();
    $("#" + selectedNumber.id).css("border-color", "red");
    GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
    return false;
}

function ChangeCheckAll() {
    var flag = false;
    $(".chk").each(function() {
        if (!this.checked) {
            flag = true;
        }
    });
    if (flag) {
        $("#" + contentTypeFieldId + "_inSearch").attr('checked', false);
    }
}

function CheckFilterType(obj) {
    if ($(obj).val() == "IsNull" || $(obj).val() == "IsNotNull") {
        $("#" + obj.id.split('_')[0].toString()).hide();
        $("#" + obj.id.split('_')[0].toString() + "_notif").hide();
    } else {
        $("#" + obj.id.split('_')[0].toString()).show();
        $("#" + obj.id.split('_')[0].toString() + "_notif").show();
    }
}

function openSaveQueryTab() {
    
    var e = document.getElementById("contentTypeSearchSelect");
    var strTableName = e.options[e.selectedIndex].value;
    var strContentId = e.options[e.selectedIndex].getAttribute('cid');
    console.log(document.getElementById("SearchTemplate").contentWindow.getSearchQuery(true));
    var qry = document.getElementById("SearchTemplate").contentWindow.getSearchQuery(true);
    var url = j2eServerIframe + "Search/SaveQueries.html&UseFM=yes&query=" + encodeURIComponent(qry) + "&folderId=" + getQuerystring('folderId') + "&strContentId=" + strContentId + "&includeSubFolders=" + getQuerystring("includeSubFolders") + "&strTableName=" + strTableName + "&CSRFId=${CSRFId}";
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500', '400', resources_SaveQuery);
}
var fieldsViewForSiteSearch = "";
var queryText = "";



function ViewDocumentGrid() {
    window.parent.maximize = true;
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
    if (checkedItemsNumber.length != 1) {
        window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
        // $("#PreviewDiv").css("display", "none");
    } else {
        var rowItem = table.rows('.selected').data()[0];
        var folderId;
        if (typeof(selectedFolderId) == "undefined" || selectedFolderId == "") {
            folderId = $("#folderId").val(); // getQuerystring("folderId");
        } else {
            folderId = selectedFolderId;
        }
        var url = "/_layouts/15/EverSuite.Viewer/MainViewer.aspx?isDlg=1&displaymode=fitwidth&ItemGuid=" + UniqueIdParser(rowItem.UniqueId) + "&mode=integration";
        if (typeof(rowItem.ListId) != "undefined") {
            // LoadViewer(UniqueIdParser(rowItem.UniqueId), rowItem.ListId);
            // window.parent.openPropertiesDialog(, );
            window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + UniqueIdParser(rowItem.ListId), width, height, resources_DocumentView, false, function() {
                window.parent.maximize = false;
            });
        } else {
            // window.parent.openPropertiesDialog(UniqueIdParser(rowItem.UniqueId),
            // folderId);
            // LoadViewer(UniqueIdParser(rowItem.UniqueId), folderId);
            window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + folderId, width, height, resources_DocumentView, false, function() {
                window.parent.maximize = false;
            });
        }
        // $("#PreviewDiv").css("display", "block");
    }
}

function UniqueIdParser(uniqueId) {
    return uniqueId;
}

function NameParser(name) {
    if (name.indexOf(";#") > -1) {
        return name.split(";#")[1];
    }
    return name;
}


function ViewFiles_Click() {
    var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
    if (checkedItemsNumber.length != 1) {
        window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
        // alert("Please chose only one row");
        // $("#PreviewDiv").css("display", "none");
    } else {
        var rowItem = table.rows('.selected').data()[0];
        window.parent.CreateTab(NameParser(rowItem.FileLeafRef), UniqueIdParser(rowItem.UniqueId), 'DisplayItems.html?folderId=' + UniqueIdParser(rowItem.UniqueId) + "&UseFM=yes");
    }
}

function ReBuildGrid() {
    table.ajax.reload();
   
}

var treeOpen = true;

function ToggleTreePanel() {
    if (treeOpen) {
        $(".left-panel").hide();
        $(".right-panel").show();
        $(".home_RightPanel").css("width", "calc(100% - 8px)");
        $(".MainPanelsToggle").css("float", "left");
        $(".MainPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/MaximizeArabic.png");
        $(".MainPanelsToggle").find("img").css("right", "auto");
        $(".MainPanelsToggle").find("img").css("left", "2px");
        resizeRightPanel();
        treeOpen = false;
    } else {
        $(".right-panel").hide();
        $(".left-panel").show();
        $(".left-panel").css("width", "calc(100% - 8px)");
        $(".MainPanelsToggle").css("float", "right");
        $(".MainPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/Maximize.png");
        $(".MainPanelsToggle").find("img").css("left", "auto");
        $(".MainPanelsToggle").find("img").css("right", "12px");;
        treeOpen = true;
    }
}

function OpenLocation_Click() {

    var rowItem = table.rows('.selected').data()[0];
    //sessionStorage.setItem("LocationRowId", UniqueIdParser(rowItem.UniqueId).toString().toLowerCase());
    var folderId;
    //var data = JSON.stringify({ itemId: UniqueIdParser(rowItem.UniqueId) });
    var data = {
        itemId: UniqueIdParser(rowItem.UniqueId)
    };
    var rootNode = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + webId));
    window.parent.$("#jstree").jstree("open_node", rootNode);
    //var data = { itemId: UniqueIdParser(rowItem.UniqueId) ,"s_cmd":"gotolocation"};
    var data = {
        itemId: UniqueIdParser(rowItem.UniqueId),
        "s_cmd": "getfolderheirarchybyid"
    };
    CallWebMethod(j2eServerConnector, data, function(retVal) {
        //CallWebMethod("Search.aspx/GetParentFolderId", data, function (retVal) {
        window.parent.$('#jstree').jstree("deselect_all");
        folderStructure = retVal.d; //JSON.parse(retVal.d);
        var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
        folderStructure.splice(folderStructure.length - 1, 1);
        var currentNode = node;
        while (folderStructure.length > 0 && node && node.state.loaded) {
            node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
            if (node) {
                folderStructure.splice(folderStructure.length - 1, 1);
                currentNode = node;
            }
        }
        //sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
        sessionStorage.setItem("folderStructure", folderStructure);
        if (folderStructure.length == 0) {
            window.parent.$('#jstree').jstree("select_node", node);
        }
        window.parent.$("#jstree").jstree("open_node", currentNode);
        window.parent.hideLoading();
        //for (var i = data.length - 2 ; i >= 0; i--) {
        //}
        //window.parent.$("#jstree").jstree("deselect_all");
        //window.parent.$('#jstree').jstree("select_node", data[0].Id);
        //window.parent.CreateTab(currentNode.text, currentNode.id, 'DisplayItems.aspx?folderId=' + currentNode.id);
        //window.parent.$("#jstree").jstree("deselect_all");
        // window.parent.$("#jstree").jstree('select_node', data[0].Value);
    }, function(fail) {
        alertMessage(resources_Warning, fail.responseText, resources_Ok);
    });
}

function AddToFavoriteClicked() {
    var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
    if (checkedItemsNumber.length != 1) {
        window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
    } else {
        var folderId;
        if (typeof(selectedFolderId) == "undefined" || selectedFolderId == "") {
            folderId = getQuerystring("folderId");
        } else {
            folderId = selectedFolderId;
        }
        var rowItem = table.rows('.selected').data()[0];
        var url = j2eServerIframe + "Favorites/AddFavorites.html&UseFM=yes&fileId=" + UniqueIdParser(rowItem.UniqueId) + "&NewFolder=0";
        window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '600', resources_AddToFavorite, false);
    }
}

var selectedViewId = "";


function resetSearch() {
    window.location.href = window.location.href;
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

function switchToExpert()
{
    initFrameExpert($('#contentTypeSearchSelect'));
    $("#qbeButton").show();
    $("#expertButton").hide();    
    //mhm
    //window.addEventListener("click", removeContextStyleFrame);
	//parent.window.addEventListener("click", removeContextStyleFrame);
}

function switchToQbe()
{
    initFrame($('#contentTypeSearchSelect'));
    $("#qbeButton").hide();
    $("#expertButton").show();
    //mhm
    //window.addEventListener("click", removeContextStyleFrame);
	//parent.window.addEventListener("click", removeContextStyleFrame);
}

function changeFrame(obj) {
    document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/qbe.htm&DBName=DMS&TableName=" + obj.value + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
	//document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/qbe.htm&DBName=DMS&TableName=" + obj.value + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
}

function initFrame(obj) {
    document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/qbe.htm&DBName=DMS&TableName=" + obj.val() + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
	//document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/qbe.htm&DBName=DMS&TableName=" + obj.val() + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
}

function changeFrameExpert(obj) {
    document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/expert.htm&DBName=DMS&TableName=" + obj.value + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
	//document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/qbe.htm&DBName=DMS&TableName=" + obj.value + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
}

function initFrameExpert(obj) {
    document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/expert.htm&DBName=DMS&TableName=" + obj.val() + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
	//document.getElementById("SearchTemplate").src = "GetForm?Template=apps/dms/templates/Search/coreSearch/qbe.htm&DBName=DMS&TableName=" + obj.val() + "&DBTable=&QueryMode=SQL&Group=&BasketType=&ServiceName=&QueryKey=&ContextParams=";
}