var SearchFields = [];
var currentLanguage = "EN";
var toolbarControls;
var isOpened = true;
var pasteItemDisabled;
var pasteFolderId;
var queryToSend;
function openFullSearchResult() {
    if (isOpened) {
        $("#resultDiv").css("height", "50%");
        $("#resultDiv").slideDown("medium");
        $("#DisplaySearchResult").css("height", "50%");
        $("#SearchResult").css("height", "100%");
        $("#SearchDataTableDiv").css("height", "calc(100% - 47px)");
        $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Up.svg");
        isOpened = false;
    } else {
        $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
        $("#resultDiv").slideUp("medium");
        $("#DisplaySearchResult").css("height", "100%");
        $("#SearchResult").css("height", "100%");
        $("#SearchDataTableDiv").css("height", "calc(100% - 47px)");
        isOpened = true;
    }
}

$(document).ready(function () {

	showLoading();
	createTreeMap();
	var content = getQuerystring('content');
	var transColumnObj = {
			"folder" :"${tr.FolderName}",
			"ContentType" :"${tr.ContentType}"
	}
	
	//document.getElementById("DataTableSearch").src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&transColumnObj="+/*encodeURIComponent*/escape(JSON.stringify(transColumnObj))+"&uniqueKeyFieldName=UKID&contentSearch=yes&contentSearchText=&extraColumnsLeft=folder,ContentType&extraColumnsRight=&DBName=DMS&TableName=DMS_ATTACHMENT_CS&l_tableparams=DMS_RECORD_CS&hasSelectAll=true&JSADDON=apps/dms/scripts/js/Search/datatable_contentSearch_addon.js&UseFM=yes&searchText="+getQuerystring('searchText');
    
	/*$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		dataType: "json",
		
		data:
		{
			"menuType": "contentSearch",
			"s_cmd": "getmenus",
			folderId:"330"
		},
		success: function (retVal)
		{
			toolbarControls = retVal.GRID;
			$.when($.getScript('apps/dms/scripts/js/Common/GenericGrid.js')).done(function ()
			{
				BuildToolbarButtons(toolbarControls);
				ResizeDataTableDiv();
			})
			
		},
		error:function(response){
			
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
	});*/

	$("#FolderContainer").on("click", ".folder", function(){
		var data = $(this).data("data");
		chartClick(data)
	})
});



function createTreeMap(){
	
	var container = $("#TreeMap");
	
	var data = {
			searchText: getQuerystring('searchText'),
			searchOCR: getQuerystring('searchOCR'),
	        "s_cmd": "contentsearchdatatablerecords"
	    };
	CallWebMethod("DMSC", data, function(retVal) {
		if(1==1){
			var data = retVal.aaData;
			container = $("#FolderContainer");
			if(data.length > 0){		
				debugger;
				for(var i = 0; i < data.length; i++){
					var text = data[i].text
					var title = data[i].PROFILE_DESC
					var count = text.replace(data[i].PROFILE_DESC + " - ", "").replace(data[i].NODE_NAME + " ", "").replace(")", "").replace("(", "")
					var node = `<div class="folder">
									<div class="folder-icon">
										<img src="apps/dms/scripts/css/images/ClosedMainFolder.svg" alt="Folder Icon">
									</div>
									<div class="folder-title">${title}</div>
									<div class="folder-count">${count}</div>
								</div>`
					var jNode = $(node);
					jNode.data("data", data[i])
					container.append(jNode);
				}
			}else{
				var node = `<div class="folder-empty">
								<div class="folder-title">${tr.EmptyTable}</div>
							</div>`
				container.append(node);
			}
		}else{
			var a = retVal.aaData;
			if(a.length != 0)
			{
				var data = {name: "TreeMap", children: a};
				eschart.createTreeMap(container.get(0), 1050, 550, {data: data});
				$(container).unbind('click').click(function(event) {
					var eltData = event.target.__data__;
					if("${sd.RecycleBinNode}"!= eltData.NODE_ID)
						chartClick(eltData);
					else
					{
						recycleBinClick(eltData);
					}
				});			
			}
			
			else
			{		
				//a.push({name: "${tr.EmptyTable}", size: 1, color: "#FFFFFF", text: "${tr.EmptyTable}"});
				var data = {name: "${tr.EmptyTable}", children: a};
				eschart.createTreeMap(container.get(0), 1050, 280, {data: data});
			}	
		}	

	});
	
/*	var a = [];
  	a.push({name: "first", size: 6, color: eschart.color(6), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "first", size: 6, color: eschart.color(6), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "first", size: 6, color: eschart.color(6), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "first", size: 5, color: eschart.color(5), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "first", size: 5, color: eschart.color(5), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "first", size: 5, color: eschart.color(5), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "first", size: 5, color: eschart.color(5), text: "first : 5", filter:" where 1 = 1"});
  	a.push({name: "second", size: 15, color: eschart.color(15), text: "second : 15"});
  	a.push({name: "second", size: 15, color: eschart.color(15), text: "second : 15"});
  	a.push({name: "second", size: 15, color: eschart.color(15), text: "second : 15"});
  	a.push({name: "second", size: 15, color: eschart.color(15), text: "second : 15"});
  	a.push({name: "third", size: 25, color: eschart.color(25), text: "third : 25"});
  	a.push({name: "third", size: 25, color: eschart.color(25), text: "third : 25"});
  	a.push({name: "third", size: 25, color: eschart.color(25), text: "third : 25"});*/
//	var items = [];
//	items.push({label: "dPortal", value: "dPortal", count: 4});
//	items.push({label: "dPortal2", value: "dPortal2", count: 7});
//	
//	var o = {
//			field: "DBName,",
//			items: items
//		};
//  	
//	createTreeView(o);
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

function recycleBinClick(eltData)
{
	document.getElementById("SearchDataTableDiv").src = "ShowPage?UseFM=yes&Template=apps/dms/templates/RecycleBin/RecycleBin.html&DBName=DMS&TableName=V_DMS_RECYCLEBIN_VIEW&Count=yes&filterConditions="+eltData.FILTER;
	$("#SearchDataTableDiv").show();
    $("#ToggleFilter").click();
    $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
    $("#resultDiv").hide();
    $("#DisplaySearchResult").css("height", "100%");
    $("#DisplaySearchResult").css("display", "block");
    $("#SearchResult").css("height", "100%");
    $("#SearchDataTableDiv").css("height", "calc(100% - 47px)");
    $("#SearchDataTableDiv").css("display", "block");
    $("#buttonsAction").html("");
}

function chartClick(rowItem)
{
	//var rowItem = table.row(".selected").data();
	queryToSend = rowItem.FILTER;
	var filter = queryToSend.substring(queryToSend.indexOf("(") + 1, queryToSend.lastIndexOf(")"));
	filter = filter.split(',');
	
	queryToSend = "<CRITERIA><INTRAOPERATOR>OR</INTRAOPERATOR>";
	for(var i = 0; i < filter.length; i++){
		var filterVal = filter[i].replace("(", "").replace(")", "")
		queryToSend += "<CRITERION><FIELD>DKEY</FIELD><OPERATOR><![CDATA[=]]></OPERATOR><VALUE><FROM><REAL><![CDATA["+filterVal+"]]></REAL><VISIBLE><![CDATA["+filterVal+"]]></VISIBLE></FROM></VALUE><INTEROPERATOR><![CDATA[OR]]></INTEROPERATOR></CRITERION>";
	}
	queryToSend += "</CRITERIA>";
	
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
            
            // $('#SearchDataTableDiv').show();
            // $.when($.getScript('ShowPage?Template=apps/dms/scripts/js/Common/GenericGrid.js&UseFM=yes')).done(function() {
// /*		                if(contentType && contentType.toLowerCase() == 'r')
                // {
                	// showLinks = 'true';
                // }
// */		                	
            	// showLinks = 'true';
                // $("#SearchDataTableDiv").show();
                // BuildToolbarButtons();
               // // document.getElementById("DataTableDiv").src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+contentTypeIdToSend+"&searchContentTypeTable=" + tableToSend + "&searchConditions=" + encodeURI(queryToSend) + "&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend + "&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId=&showLinks="+showLinks;
              // var url = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm";  
              // var newUrl = UpdateQueryString("searchContentTypeId",rowItem.PROFILE_ID,url);
              // newUrl = UpdateQueryString("searchContentTypeTable",rowItem.PROFILE_TABLE,newUrl);
              // newUrl = UpdateQueryString("SpecificName","yes",newUrl);
// //              newUrl = UpdateQueryString("containsSearch","true",newUrl);
              // newUrl = UpdateQueryString("folderId",rowItem.NODE_ID,newUrl);
              // newUrl = UpdateQueryString("DBName","DMS",newUrl);
              // newUrl = UpdateQueryString("TableName","HDSDATALST",newUrl);
              // newUrl = UpdateQueryString("l_tableparams","HDSDATALST",newUrl);
              // newUrl = UpdateQueryString("hasSelectAll","true",newUrl);
              // newUrl = UpdateQueryString("extraColumnsLeft","icons,preivewIconGridEye",newUrl);
              // newUrl = UpdateQueryString("JSADDON","apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js",newUrl);
              // newUrl = UpdateQueryString("UseFM","yes",newUrl);
              // newUrl = UpdateQueryString("issearch","true",newUrl);
              // newUrl = UpdateQueryString("customView","true",newUrl);
              // newUrl = UpdateQueryString("SpecificName","yes",newUrl);        
// //              newUrl = UpdateQueryString("showLinks" ,showLinks,newUrl);
              // newUrl = UpdateQueryString("showLinks" ,'false',newUrl);
              // newUrl = UpdateQueryString("searchConditions" ,"",newUrl);
              // newUrl = UpdateQueryString("viewId" ,rowItem.VIEW_ID,newUrl);
              // newUrl = UpdateQueryString("refreshIframe" ,"SearchDataTableDiv",newUrl);
              
              // $("#SearchDataTableDiv").attr("src", newUrl);
              // //window.history.pushState('page2', 'Title',newUrl);
                // CallWebMethod(/*"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+rowItem.PROFILE_ID+
                		// "&searchContentTypeTable=" + rowItem.PROFILE_TABLE +
                		// "&SpecificName=yes&containsSearch=true&folderId=" + rowItem.NODE_ID +"&searchConditions="+encodeURI(queryToSend)+
                		// "&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId="+rowItem.VIEW_ID+"&showLinks="+showLinks*/newUrl,
                		// { }, function(retVal) {
                // }
                // ,function(retVal,retVal1,retVal2){
	                
	                // $("#ToggleFilter").click();
	                // $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
	                // $("#resultDiv").hide();
	                // $("#DisplaySearchResult").css("height", "100%");
	                // $("#DisplaySearchResult").css("display", "block");
	                // $("#SearchResult").css("height", "100%");
	                // $("#SearchDataTableDiv").css("height", "calc(100% - 47px)");
	                // $("#SearchDataTableDiv").css("display", "block");
	                // $("#buttonsAction").html("");
	                // BuildToolbarButtons();

                // });
// /*              queryToSend = decodeURIComponent(queryToSend).replace(/\n/g, "");
              // CallWebMethod("GetDMSRecords?Template=apps/dms/templates/Search/DisplayItems.html&searchContentTypeId="+contentTypeIdToSend+
              		// "&searchContentTypeTable=" + tableToSend +
              		// "&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend +
              		// "&DBName=DMS&TableName2=HDSDATALST&l_tableparams=HDSDATALST,DMS_CTTYPE_ATTACH,DMS_ATTACHMENT&folderType=0&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId="+getQuerystring("viewId")+"&showLinks="+showLinks+"&searchConditions="+ encodeURIComponent(queryToSend),
              		
              		// {"searchConditions":  encodeURI(queryToSend) }, function(retVal) {
              	
              	
              // }
              // ,function(retVal,retVal1,retVal2){

              	// var iframe = document.getElementById('DataTableDiv');
              	// iframe = iframe.contentWindow || ( iframe.contentDocument.document || iframe.contentDocument);

              	// iframe.document.open();
              	// iframe.document.write(retVal.responseText);
              	// iframe.document.close();
              // });   */           

            // }); /*Will soon never use the generic Grid AJD Modification*/
			
			
			
			
            $('#SearchDataTableDiv').show();
			$("#buttonsAction").html("")
            
            $.when($.getScript('ShowPage?Template=apps/dms/scripts/js/Common/GenericGrid.js&UseFM=yes')).done(function() {
                // if(contentType && contentType.toLowerCase() == 'r')
                // {
                	// showLinks = 'true';
                // }
				
			
				$("#SearchDataTableDiv").attr("src", "");
				$("#SearchDataTableDiv").attr("src", "");
                	showLinks = 'true';
                $("#SearchDataTableDiv").show();
               // document.getElementById("DataTableDiv").src = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+contentTypeIdToSend+"&searchContentTypeTable=" + tableToSend + "&searchConditions=" + encodeURI(queryToSend) + "&SpecificName=yes&containsSearch=true&folderId=" + folderIdToSend + "&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&viewId=&showLinks="+showLinks;
              var url = "GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm";  
              var newUrl = UpdateQueryString("searchContentTypeId",rowItem.PROFILE_ID,url);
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
              newUrl = UpdateQueryString("showLinks" ,'false',newUrl);
//              newUrl = UpdateQueryString("searchConditions" ,"",newUrl);
              newUrl = UpdateQueryString("viewId" ,rowItem.VIEW_ID,newUrl);

              //newUrl = UpdateQueryString("searchConditions" ,encodeURI(queryToSend) ,newUrl);
              
			  //queryToSend = "<CRITERIA><INTRAOPERATOR>OR</INTRAOPERATOR><CRITERION><FIELD>DKEY</FIELD><OPERATOR><![CDATA[=]]></OPERATOR><VALUE><FROM><REAL><![CDATA[6897]]></REAL><VISIBLE><![CDATA[6897]]></VISIBLE></FROM></VALUE><INTEROPERATOR><![CDATA[AND]]></INTEROPERATOR></CRITERION></CRITERIA>";
			  
              window.history.pushState('page2', 'Title',newUrl);
                CallWebMethod(newUrl,
                		
                		{"searchConditions":  encodeURI(queryToSend) }, function(retVal) {
                	
                	
                }
//        		CallWebMethod("GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&searchContentTypeId="+rowItem.PROFILE_ID+
//                		"&searchContentTypeTable=" + rowItem.PROFILE_TABLE +
//                		"&SpecificName=yes&containsSearch=true&folderId=" + rowItem.NODE_ID +
//                		"&viewId=" + rowItem.VIEW_ID + 
//                		"&DBName=DMS&TableName=HDSDATALST&l_tableparams=HDSDATALST&hasSelectAll=true&extraColumnsLeft=icons,preivewIconGridEye&JSADDON=apps/dms/scripts/js/MainGrid/datatable_MainGrid_addon.js&UseFM=yes&issearch=true&customView=true&SpecificName=yes&showLinks="+showLinks,
//                		
//                		{"searchConditions":  encodeURI(queryToSend) }, function(retVal) {
//                	
//                	
//                }
                ,function(retVal,retVal1,retVal2){

                	var iframe = document.getElementById('SearchDataTableDiv');
                	iframe = iframe.contentWindow || ( iframe.contentDocument.document || iframe.contentDocument);

                	iframe.document.open();
                	iframe.document.write(retVal.responseText);
                	iframe.document.close();
                });
                
                $("#ToggleFilter").click();
                $("#arrowUpDown").attr("src", "apps/dms/scripts/css/images/Down.svg");
                $("#resultDiv").hide();
                $("#DisplaySearchResult").css("height", "100%");
                $("#DisplaySearchResult").css("display", "block");
                $("#SearchResult").css("height", "100%");
                $("#SearchDataTableDiv").css("height", "calc(100% - 47px)");
                $("#buttonsAction").html("");
                BuildToolbarButtons();
               // buildDynamicGrid("${TableName}", $.getUrlVars('folderId').folderId);
               // RefreshToolbar();
                window.parent.hideLoading();
            }); /*Will soon never use the generic Grid AJD Modification*/
		}	
    });	
}


var togglePreview = true;
var toggleGrid = true;
var viewerLoaded = false;
var toolbarHeight;

function NavigateFormGridButton()
{
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length == 1)
	{
		var data = table.row(".selected");
		if (togglePreview)
		{
			var url = "ContentSearchResult.aspx/IsFileExist";
			var params = JSON.stringify(
			{
				fileId: UniqueIdParser(data.data().UniqueId),
				textToHighlight: ""
			});
			CallWebMethod(url, params, function (retVal)
			{
				if (retVal.d == "1")
				{
					$("#PreviewDiv").show();
					$("#tabsPreview").tabs();
					/* if (typeof (LCID) != "undefined" && (LCID == "1025" || LCID == "12289")) {
					    $("#viewerToggleIcon").attr("title", resources_MinPreview);
					    $("#viewerToggleIcon").removeClass("fa-angle-double-up");
					    $("#viewerToggleIcon").addClass("fa-angle-double-down");
					} */
					$("#GridControlDiv").css("width", "50%");
					RefreshToolbar();
					ResizeDataTableDiv();
					if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick))
					{
						//LoadProperties();
						viewerLoaded = false;
						LoadViewer();
						firstClick = false;
					}
					$("#tabsPreview").tabs("option", "active", 3);
					togglePreview = false;
				}
				else
				{
					window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
				}
			}, function (fail) {});
		}
		else
		{
			$("#PreviewDiv").hide();
			$("#GridControlDiv").show();
			togglePreview = true;
			$("#GridControlDiv").css("width", "100%");
			RefreshToolbar();
			ResizeDataTableDiv();
			$('#tabsPreview').tabs('destroy');
		}
	}
	else
	{
		if (togglePreview)
		{
			window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
		}
		else
		{
			$("#PreviewDiv").hide();
			$("#GridControlDiv").show();
			togglePreview = true;
			$("#GridControlDiv").css("width", "100%");
			RefreshToolbar();
			ResizeDataTableDiv();
			$('#tabsPreview').tabs('destroy');
		}
	}
}

function ResizeDataTableDiv()
{
	toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	$("#DataTableDiv").css("height", "calc(100% - (" + toolbarHeight + "px))");
	var table = $('#DataTable').DataTable();
	table.columns.adjust().draw();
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
	if ($("#DataTableDiv .dataTables_scrollBody").get(0).scrollHeight > $("#DataTableDiv .dataTables_scrollBody").height())
	{
		$("#DataTableDiv .dataTables_scrollHead").css("width", "calc(100% - 15px)");
		//if (typeof (LCID) != "undefined" && (LCID == "1025" || LCID == "12289")) {
		//    $("#DataTableDiv .dataTables_scrollHead").css("margin-left", "15px");
		//}
		//else {
		$("#DataTableDiv .dataTables_scrollHead").css("margin-right", "15px");
		//}
	}
	else
	{
		$("#DataTableDiv .dataTables_scrollHead").css("width", "100%");
		//   if (typeof (LCID) != "undefined" && (LCID == "1025" || LCID == "12289")) {
		$("#DataTableDiv .dataTables_scrollHead").css("margin-left", "0px");
		//  }
		// else {
		//    $("#DataTableDiv .dataTables_scrollHead").css("margin-right", "0px");
		//}
	}
}

function SelectPropertiesTab()
{
	viewerLoaded = false;
	$("#tabsPreview").tabs("option", "active", 3);
	$("#ItemPropertiesFrame").attr('src', '');
	LoadViewer();
}

function OpenFullViewerPanel()
{
	if (toggleGrid)
	{
		$("#GridControlDiv").hide();
		$("#PreviewDiv").css("width", "100%");
		//if (typeof (LCID) != "undefined" && (LCID == "1025" || LCID == "12289")) {
		$("#viewerToggleIcon").attr("title", resources_MaxPreview);
		$("#viewerToggleIcon").removeClass("fa-angle-double-down");
		$("#viewerToggleIcon").addClass("fa-angle-double-up");
		//}
		//else {
		//    $("#viewerToggleIcon").attr("title", resources_MinPreview);
		//    $("#viewerToggleIcon").removeClass("fa-angle-double-up");
		//    $("#viewerToggleIcon").addClass("fa-angle-double-down");
		//}
		//if ($(".ui-state-active a").attr("href") == "#fullViewerTab") {
		//    $("#tabsPreview").tabs("option", "active", 3);
		//}
		//else {
		//    $("#tabsPreview").tabs("option", "active", 2);
		//}
		$("#tabsPreview").tabs("option", "active", 3);
		toggleGrid = false;
	}
	else
	{
		$("#GridControlDiv").show();
		$("#GridControlDiv").css("width", "50%");
		$("#PreviewDiv").css("width", "50%");
		//  if (typeof (LCID) != "undefined" && (LCID == "1025" || LCID == "12289")) {
		$("#viewerToggleIcon").attr("title", resources_MinPreview);
		$("#viewerToggleIcon").removeClass("fa-angle-double-up");
		$("#viewerToggleIcon").addClass("fa-angle-double-down");
		//}
		//else {
		//   $("#viewerToggleIcon").attr("title", resources_MaxPreview);
		//  $("#viewerToggleIcon").removeClass("fa-angle-double-down");
		// $("#viewerToggleIcon").addClass("fa-angle-double-up");
		//}
		//if ($(".ui-state-active a").attr("href") == "#fullViewerTab") {
		//    $("#tabsPreview").tabs("option", "active", 3);
		//}
		//else {
		//    $("#tabsPreview").tabs("option", "active", 2);
		//}
		$("#tabsPreview").tabs("option", "active", 3);
		toggleGrid = true;
	}
}

function LoadViewer()
{
	window.parent.showLoading();
	//var rowItem = table.rows('.selected').data()[0];
	var content = getQuerystring('content');
	var url = "ContentSearchResult.aspx/IsFileExist";
	var params = JSON.stringify(
	{
		fileId: $("#fileId").val(),
		textToHighlight: content
	});
	CallWebMethod(url, params, function (retVal)
	{
		if (retVal.d != "0")
		{ //  == "1"){|| retVal.d.indexOf("</fileId>") > -1) {
			if (!viewerLoaded)
			{
				if (retVal.d == "1")
				{
					var viewerUrl = siteUrl + "/_layouts/15/EverSuite.Viewer/MainViewer.aspx?isDlg=1&displaymode=fitwidth&ItemGuid=" + $("#fileId").val() + "&ListId=" + $("#listId").val(); //+ UniqueIdParser(retVal.d.split("</listId>")[1].split("</fileId>")[0]) + "&ListId=" + UniqueIdParser(retVal.d.split("</listId>")[0]);//
					$("#viewerFrame").attr('src', viewerUrl);
					viewerLoaded = true;
				}
				else if (retVal.d == "2")
				{
					window.parent.alertMessage(resources_Warning, resources_ConfigureDMSCache, resources_Ok);
					var viewerUrl = siteUrl + "/_layouts/15/EverSuite.Viewer/MainViewer.aspx?isDlg=1&displaymode=fitwidth&ItemGuid=" + $("#fileId").val() + "&ListId=" + $("#listId").val(); //+ UniqueIdParser(retVal.d.split("</listId>")[1].split("</fileId>")[0]) + "&ListId=" + UniqueIdParser(retVal.d.split("</listId>")[0]);//
					$("#viewerFrame").attr('src', viewerUrl);
					viewerLoaded = true;
				}
				else
				{
					var viewerUrl = siteUrl + "/_layouts/15/EverSuite.Viewer/MainViewer.aspx?isDlg=1&displaymode=fitwidth&FilePath=" + retVal.d.replace("c:", "\\"); //ItemGuid=" + UniqueIdParser(rowItem.UniqueId) + "&ListId=" + UniqueIdParser(rowItem.ListId); //+ UniqueIdParser(retVal.d.split("</listId>")[1].split("</fileId>")[0]) + "&ListId=" + UniqueIdParser(retVal.d.split("</listId>")[0]);//
					$("#viewerFrame").attr('src', viewerUrl);
					viewerLoaded = true;
				}
			}
		}
		else
		{
			window.parent.alertMessage(resources_Warning, resources_ItemsDoNotExists, resources_Ok);
			//SelectPropertiesTab();
		}
		window.parent.hideLoading();
	}, function (fail) {});
}
window.onresize = function ()
{
	if ($('#DataTable tbody tr').length > 0)
	{
		ResizeDataTableDiv();
		RefreshToolbar();
	}
};

function LoadProperties()
{
	// if (typeof (rowItem) != "undefined") {
	var url = "ContentSearchResult.aspx/IsFileExist";
	var params = JSON.stringify(
	{
		fileId: $("#fileId").val(),
		textToHighlight: ""
	});
	CallWebMethod(url, params, function (retVal)
	{
		if (retVal.d == "1")
		{
			sessionStorage.setItem("SearchFields", JSON.stringify(SearchFields));
			var propertiesUrl = siteUrl + "/_layouts/15/DMS2013/Properties/ItemProperties.aspx?folderId=" + $("#listId").val() + "&itemId=" + $("#fileId").val() + "&isPreview=1";
			$("#ItemPropertiesFrame").attr('src', propertiesUrl);
		}
		else
		{
			window.parent.alertMessage(resources_Warning, resources_FileDoesntExist, resources_Ok);
		}
	}, function (fail) {});
	//}
}

function ViewDocumentGrid()
{
	window.parent.maximize = true;
	var width = $(window.parent).width();
	var height = $(window.parent).height();
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length != 1)
	{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
		//$("#PreviewDiv").css("display", "none");
	}
	else
	{
		var rowItem = table.rows('.selected').data()[0];
		var url = "/_layouts/15/EverSuite.Viewer/MainViewer.aspx?isDlg=1&displaymode=fitwidth&ItemGuid=" + UniqueIdParser(rowItem.UniqueId);
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url + "&ListId=" + UniqueIdParser(rowItem.ListId), width, height, resources_DocumentView, false, function ()
		{
			window.parent.maximize = false;
		});
	}
}

function AddToFavoriteClicked()
{
	var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
	if (checkedItemsNumber.length != 1)
	{
		window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
	}
	else
	{
		var rowItem = table.rows('.selected').data()[0];
		var url = "/_layouts/15/DMS2013/Favorites/AddFavorites.aspx?fileId=" + UniqueIdParser(rowItem.UniqueId) + "&NewFolder=0";
		window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '400', '600', resources_AddToFavorites, false);
	}
}

function OpenLocation_Click()
{
	var rowItem = table.rows('.selected').data()[0];
	//sessionStorage.setItem("LocationRowId", UniqueIdParser(rowItem.UniqueId).toString().toLowerCase());
	var folderId;
	var data = JSON.stringify(
	{
		itemId: UniqueIdParser(rowItem.UniqueId)
	});
	var rootNode = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + webId));
	window.parent.$("#jstree").jstree("open_node", rootNode);
	CallWebMethod("Search.aspx/GetParentFolderId", data, function (retVal)
	{
		if (retVal.d != "")
		{
			window.parent.$('#jstree').jstree("deselect_all");
			folderStructure = JSON.parse(retVal.d);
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
			window.parent.$("#jstree").jstree("open_node", currentNode);
			if (typeof (window.screen.width) == 'number')
			{
				if ((window.screen.width) < 767)
				{
					treeOpen = false;
					ToggleTreePanel();
				}
			}
			//for (var i = data.length - 2 ; i >= 0; i--) {
			//}
			//window.parent.$("#jstree").jstree("deselect_all");
			//window.parent.$('#jstree').jstree("select_node", data[0].Id);
			//window.parent.CreateTab(currentNode.text, currentNode.id, 'DisplayItems.aspx?folderId=' + currentNode.id);
			//window.parent.$("#jstree").jstree("deselect_all");
			// window.parent.$("#jstree").jstree('select_node', data[0].Value);
		}
	}, function (fail) {});
}

function SendByEmail()
{
	var ifrm = document.getElementById('DataTableSearch');	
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
			itemIds += UniqueIdParser(dataSelected[i]["HDS_DATALST_KEY"]);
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