var purposes = [];
var queryString;
$(document).ready(function ()
{
	var currentUserName = "System Account";
	var routeComment = "<span style='font-style:italic'>"+resources_NoComments+"</span>";
//	var purposes = '[{ "Name": "For Approval", "Value": "1" }, { "Name": "For Information", "Value": "2" }, { "Name": "Approved", "Value": "3" }, { "Name": "For Validation", "Value": "4" }, { "Name": "For Signing", "Value": "5" },{ "Name": " rejected criteria", "Value": "6" }]';
	var allRoutes;
	if (getQuerystring("closeRoute", "") == "1")
	{
		$("#dialog-box-toolbar").show();
		$("#closetoolButton").show();
		$("#separator").show();
		$("#gridView").hide();
		var html = "<textarea class='Comment' id='comment'></textarea>";
		$("#content").append(html);
		$("#comment").focus();
	}
	else if (getQuerystring("replyRoute", "") == "1")
	{
		var retVal;
		if (retVal) var comments = retVal.d[0].Comment;
		if (comments && comments != "No Comment") routeComment = "<span style='font-style:italic'>" + comments + "</span>";
		$("#closetoolButton").hide();
		$("#separator").hide();
		$("#dialog-box-toolbar").show();
		$("#replyToolButton").show();
		$("#gridView").hide();
		var html = "<table><tr><td class='TitleField'>" + resources_Purpose + "<span class='RedStar'>*</span></td><td>";
		html += "<select class='dialog-input-select PurposeInput' id='purposes'>";
		var htmlValues = [];
		htmlValues.push(
		{
			'value': 'selecteOption',
			'text': resources_SelectPurpose,
			selected: true
		});
		loadPurpose();
//		var purposesObj = JSON.parse(purposes);
			$.each(purposes, function (index, obj)
			{
				htmlValues.push(
				{
					'value': obj.Id,
					'text': obj.Text
				});
			});
		html += "</select></td></tr>";
		html += "<tr><td class='TitleField'>" + resources_Comments + "</td><td><label>" + routeComment + "</label></td></tr>";
		html += "<tr><td class='TitleField'>" + resources_ReplyComments + "</td><td><textarea id='replyComment' class='ReplyComment dialog-input-text' ></textarea></td></tr>";
		html += "</table>";
		$("#content").append(html);
		$("#purposes").scombobox(
		{
			data: htmlValues,
			beforeOpen: function ()
			{
				ScomboboxRelativeToParent(this);
			}
		});
	}
	else
	{
		$("#dialog-box-toolbar").hide();
		$("#closetoolButton").hide();
		$("#separator").hide();
		$("#replyToolButton").hide();
		$("#gridView").show();
		var allRoutesObj = allRoutes;
		var htmlValues = "";
		var choiceRoutes = "<select id='choiceSelect'>";
		if (getQuerystring("inbox", "") == "1")
		{
			htmlValues += "<option value='All'>" + resources_All + "</option>";
			htmlValues += "<option value='New'>" + resources_New + "</option>";
			htmlValues += "<option value='Replies'>" + resources_Replies + "</option>";
			htmlValues += "<option value='Overdue'>" + resources_Overdue + "</option>";
		}
		else
		{
			htmlValues += "<option value='All'>" + resources_All + "</option>";
			htmlValues += "<option value='Sent'>" + resources_Sent + "</option>";
			htmlValues += "<option value='Closed'>" + resources_Closed + "</option>";
		}
		choiceRoutes += "</select>";
		var headCount = $('.Header th').length;
		$("#routeChoices").append(choiceRoutes);
		$("#choiceSelect").html(htmlValues);
		$("#choiceSelect").scombobox(
		{
			beforeOpen: function ()
			{
				ScomboboxRelativeToParent(this);
			}
		});
		$("#choiceSelect").scombobox('val', getQuerystring("routeChoice", ""));
		$("#choiceSelect").on('change', function ()
		{
			changeRouteView($(this).scombobox('val'));
		});
	}
	if ("${se.language1}" == "AR")
	{
		$('link[id="DataTableStyleSheet"]').attr('href', 'apps/dms/scripts/css/jquery.dataTables.ar-SA.css');
	}
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function CloseRoute()
{
	var comment = $("#comment").val();
	var data = {
		routeId: getQuerystring("routeId", ""),
		comment: comment,
		"s_cmd": "CloseRoute"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		if (retVal.d == "0")
		{
			window.parent.alertMessage(resources_Warning, resources_OperationFailed, resources_Ok);
		}
		else if (retVal.d == "1")
		{
			window.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
		}
		else
		{
			window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
		}
		//alert("Hello"); 
		//setTimeout(function(){ alert("Hello"); 	ifrm.contentWindow.Refresh_Click(); alert('Time Out'); }, 1000);
		var ifrm=document.getElementById('RouteDataTable');
		ifrm.contentWindow.table.ajax.reload();
		window.parent.CloseDialog(0);
	
	

		//ifrm.location.reload();
	}, function (response) {
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}

function RedirectToClose(routeId)
{
	var url = "apps/dms/templates/Route/ManageRoutes.html&param1=DMS&routeId=" + routeId + "&closeRoute=1" + "&UseFM=yes&CSRFId=${CSRFId}&param2=DMSROUTE";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '600', '600', resources_Route, false, function ()
	{
		ReBuildGrid();
	}, true);
}

function RouteAgain(parentRouteId, fileId, RouteTrack,UserCodeFrom, DOCNAME)
{
	//var url = "apps/dms/templates/Route/AddRoute.html?CSRFId=${CSRFId}&fileId=" + fileId + "&tableName="+tableName+"&UseFM=yes&parentRouteId=" + parentRouteId + "&UseFM=yes";
	var url = "apps/dms/templates/Route/AddRoute.html?CSRFId=${CSRFId}&fileId=" + fileId + "&tableName=DMSROUTE&UseFM=yes&DBName=DMS&DOCNAME=" + DOCNAME + "&USER=" + UserCodeFrom + "&parentRouteId=" + parentRouteId + "&RouteTrack=" + RouteTrack + "&FileRef=";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '600', '600', resources_Route, false, function ()
	{
		ReBuildGrid();
	}, true);
}

function ReplyRoute(routeId)
{
	
	//sessionStorage.setItem("comment", $("#comment").html());
	var url = "apps/dms/templates/Route/ManageRoutes.html?routeId=" + routeId + "&param1=DMS&replyRoute=1" + "&UseFM=yes" + "&UseFM=yes&param2=DMSROUTE&CSRFId=${CSRFId}";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '600', '600', resources_Route, false, function ()
	{
		ReBuildGrid();
	}, true);
}

function ViewInViewer(fileId,docURI)
{
	
	var width = $(window.parent).width();
	var height = $(window.parent).height();
	var table = $('#DataTable').DataTable();
	//console.log(fileId.split("%%")[1]);
	var rows = table.rows().data();
	console.log(rows.length);
	var row = $.grep(rows, function (e)
	{
		return e.DOC_ID == fileId;
	});
	var url = "AisManager?Action=ViewDoc&Location=" + $("#filePath").val() + "&TableName=" + $("#TableName").val() + "&DBName=DMS&ContextParams=";
	url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&ViewMode=true&CSRFId=${CSRFId}&UseFM=yes&id=" + docURI+"&fromDMS=true";
	
	console.log(url);
	
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_ViewDocument, false, function ()
	{
		window.parent.maximize = false;
	});
}

function ReplyToRoute()
{
	
	var routeId = getQuerystring("routeId", "");
	var purposeId = $("#purposes :selected").val()
	var purposeText = $("#purposes :selected").text()
	var comment = $("#replyComment").val();
	$("#purposes").css("border-color", "");
	if (purposeId == "selecteOption")
	{
		$("#purposes").css("border-color", "red");
		GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		return false;
	}
	var data = {
		routeId: routeId,
		purpose: purposeId,
		purposeText: purposeText,
		comment: comment,
		"s_cmd": "ReplyRoute"
	};
	CallWebMethod(j2eServerConnector, data, function (retVal)
	{
		if (retVal.d == "0")
		{
			window.parent.alertMessage(resources_Warning, resources_OperationFailed, resources_Ok);
		}
		else if (retVal.d == "1")
		{
			window.parent.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
		}
		else
		{
			window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
		}
		
		window.parent.CloseDialog(0);
	}, function (response) {
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}

function changeRouteView(obj)
{
	
	srcValue="GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&CSRFId=${CSRFId}&DBName=DMS&TableName=V_DMSROUTE&l_tableparams=V_DMSROUTE&hasSelectAll=false&extraColumnsLeft=route_icons&JSADDON=apps/dms/scripts/js/Route/datatable_route_addon.js&routeChoice="+obj+"&Route="+getQuerystring("inbox")
	
	var iframe=document.getElementById("RouteDataTable");
	iframe.setAttribute("src", srcValue);
	//window.location.href = window.location.href.replace(/(routeChoice=)[^\&]+/, '$1' + obj);
	
}

function dateRenderer(value)
{
	var retVal = "";
	if (value != null && value != "")
	{
		retVal = "<span class='Hiddens'>" + value + "</span>";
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
	return retVal;
}

function StartVisualTracking(uniqueId)
{
	var width = $(window.parent).width();
	var height = $(window.parent).height();
	var url = "Route/VisualTracking.html?CSRFId=${CSRFId}&routeUniqueId=" + uniqueId+"&UseFM=yes";
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, width, height, resources_VisualTracking, false, function ()
	{
		window.parent.maximize = false;
	});
}
var table;

function ReBuildGrid()
{
//	table.ajax.reload();
    var frameId = "#RouteDataTable";
    if($(frameId).contents().find("a.RefreshButton").length == 1){
    	viewId = $(frameId).contents().find("a.RefreshButton")[0].click();
    }
	
}

function BuildGrid(dataSource)
{
	var columns = [];
	var renderCol = [];
	for (var i = 0; i < dataSource.ColumnsHeader.length; i++)
	{
		columns.push(
		{
			"title": dataSource.ColumnsHeader[i].Name,
			"data": dataSource.ColumnsHeader[i].Value,
			"DataType": dataSource.ColumnsHeader[i].Type
		});
		if (i < dataSource.ColumnsHeader.length - 1)
		{
			renderCol.push(i + 1);
		}
	}
	table = $('#DataTable').DataTable(
	{
		"bJQueryUI": true,
		"pagingType": "input",
		"language":
		{
			"sSearch": " " + resources_Search + " ",
			"zeroRecords": resources_NoMatchingRecordsFound,
			"info": resources_Of + " _TOTAL_ " + resources_PagingItems,
			"infoFiltered": resources_Of + " _TOTAL_ " + resources_PagingItems,
			"sLengthMenu": " _MENU_ ",
			"infoEmpty": resources_ShowingZeroEntries,
			"sEmptyTable": resources_NoDataInTable,
			//"sProcessing": "<img src='Style/" + imagePath + "/Resources/Images/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
			oPaginate:
			{
				"sFirst": "",
				"sLast": "",
				"sNext": "",
				"sPrevious": ""
			}
		},
		dom: 'C<"clear">RZfrtpli',
		data: dataSource.DataSource,
		columns: columns,
		scrollX: true,
		scrollCollapse: false,
		/*     scrollY: "calc(100% - (130px))", */
		bAutoWidth: false,
		deferRender: true,
		bLengthChange: true,
		lengthMenu: [10, 25, 50, 75, 100],
		searching: false,
		pageLength: 20,
		responsive: true,
		columnDefs: [
		{
			"className": 'toggleColumn',
			"orderable": false,
			"data": null,
			"defaultContent": "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />",
			targets: 0
		},
		{
			'className': 'fixingWidth',
			"autoWidth": false,
			"bAutoWidth": false,
			render: function (data, type, row, meta)
			{
				switch (meta.settings.aoColumns[meta.col].DataType)
				{
				case "DateTime":
					return dateRenderer(data);
					break;
				case "RouteActions":
					
					return "<span class='GridIconSpan' onclick=\"RedirectToClose('" + row.RouteId + "');\" >" +
							"<i title=' " + resources_CloseRoute + "' class='fa fa-lg CloseIcon icon'></i>" +"</span>" +
							
							"<span class='GridIconSpan' onclick=\"RouteAgain('" + row.RouteId + "','" + row.RouteDocumentId + "','" + row.RouteTrack + "');\" >" +
							"<i title='" + resources_Route + "' class='fa fa-lg ContextMenu-Route icon'></i></span>" +
							
							"<span class='GridIconSpan' onclick=\"ReplyRoute('" + row.RouteId + "');\" >" +
							"<i title='" + resources_Reply + "' class='fa fa-lg ReplyIcon icon'></i></span>" +
							
							"<span class='GridIconSpan' onclick=\"ViewInViewer('" + row.RouteDocumentId + "');\" >" +
							"<i title='" + resources_View + "' class='fa fa-lg ViewIcon icon'></i></span>" +
							
							"<span class='GridIconSpan' onclick=\"StartVisualTracking('" + row.RouteUniqueId + "');\">" +
							"<i title='" + resources_VisualTracking + "' class='fa fa-lg Tracking icon'></i></span>";
					break;
				case "Icon":
					return "";
					break;
				case "VisualTracking":
					return "<span class='GridIconSpan' onclick=\"StartVisualTracking('" + row.RouteUniqueId + "');\"><i title='" + resources_VisualTracking + "' class='fa fa-lg Tracking icon'></i></span>";
					break;
				default:
					return data;
					break;
				}
			},
			targets: renderCol
		}]
	});
	table.order([0, "desc"]).draw();
}

function ExpandComments(obj)
{
	var tr = $(obj.parentElement.parentElement);
	var ifrm = document.getElementById('RouteDataTable');	
	var table=ifrm.contentWindow.table;	
	var row = table.row(tr);
	if (row.child.isShown())
	{
		// This row is already open - close it
		row.child.hide();
		tr.children()[0].setAttribute("class", "CommentRow");
		tr.children()[0].children['0'].src = "apps/dms/scripts/css/images/toggle_plus.svg";
		tr.children()[0].children['0'].title = resources_ShowComment;
	}
	else
	{
		// Open this row
		
		row.child("<div class='commentExpand'> ${tr.Comments}:<br>" + row.data().ROUTE_COMMENTS + "</div>").show();
		tr.children()[0].setAttribute("class", "CommentRow");
		tr.children()[0].children['0'].src = "apps/dms/scripts/css/images/toggle_minus.svg";
		tr.children()[0].children['0'].title = resources_HideComment;
		$(".CommentSection").closest("tr").addClass("CommentDetails");
	}
}
//------------------------------New Build DataTable------------
var urlData;
if (getQuerystring("inbox", "") == "1" || getQuerystring("inbox", "") == "0")
{
	urlData = {
		Route: ((getQuerystring("inbox", "") == "1") ? "INBOX" : "OUTBOX"),
		routeChoice: getQuerystring("routeChoice", ""),
		"s_cmd": "GetRoutes"
	};
}
else if (getQuerystring("replyRoute", "") == "1" || getQuerystring("closeRoute", "") == "1")
{
	urlData = {
		RouteId: getQuerystring("routeId", ""),
		"s_cmd": "GetRouteData"
	};
}

function BuildDataTable(renderCol, folderId)
{
	
	var cols = [];
	var orderIndex = 0;
	var ordering = "desc";
	for (var int = 0; int < renderCol; int++)
	{
		cols.push(int + 1);
	}
	var rows_selected = [];
	var columnsCust = [];
	var k = 0;
	$("#DataTable th").each(function (index)
	{
		if ($(this).attr("DBField"))
		{
			var obj = {};
			var columnName = $(this).attr("DBField");
			obj["data"] = columnName;
			columnsCust.push(obj);
		}
		else
		{
			if ($(this).find('#SelectAllCheckBox').attr("id") == "SelectAllCheckBox")
			{
				var obj = {};
				obj["data"] = "CHECKBOX";
				columnsCust.push(obj);
			}
		}
	});
	table = $('#DataTable').DataTable(
	{
		"bJQueryUI": true,
		"processing": true,
		"serverSide": true,
		"columns": columnsCust,
		"ajax": "DMSC?Count=yes&lang=EN&Route=" + urlData.Route + "&s_cmd=" + urlData.s_cmd + "&routeChoice=" + urlData.routeChoice,
		// "bLengthChange": true,
		//scrollCollapse: false,
		bAutoWidth: false,
		deferRender: true,
		/* 
				    order: [
							[renderCol, ordering]
						], */
		"scrollY": "100%",
		"scrollX": true,
		//"scrollCollapse": true,
		"fnInitComplete": function ()
		{
			$("#DataTable_wrapper .Header th > div > span").each(function (index)
			{
				if (index != renderCol - 1)
					if ($(this).parent().text() != "") $(this).addClass("icon");
			});
		},
		"pagingType": "input",
		"language":
		{
			"sSearch": " " + resources_Search + " ",
			"zeroRecords": resources_NoMatchingRecordsFound,
			"info": resources_Of + " _TOTAL_ " + resources_PagingItems,
			"infoFiltered": resources_Of + " _TOTAL_ " + resources_PagingItems,
			"sLengthMenu": " _MENU_ ",
			"infoEmpty": resources_ShowingZeroEntries,
			"sEmptyTable": resources_NoDataInTable,
			//"sProcessing": "<img src='Style/" + imagePath + "/Resources/Images/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
			oPaginate:
			{
				"sFirst": "",
				"sLast": "",
				"sNext": "",
				"sPrevious": ""
			}
		},
		dom: 'C<"clear">BRZfrtpli',
		buttons: [
		{
			extend: 'print',
			text: "<a class='buttons-print' tabindex='0' aria-controls='DataTable' style='' disabled></a>"
		}],
		responsive: true,
		columnDefs: [
		{
			"className": 'toggleColumn',
			"orderable": false,
			"data": null,
			"defaultContent": "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />",
			targets: 0
		},
		{
			'className': 'routeIconWidth',
			"autoWidth": true,
			"orderable": false,
			"bAutoWidth": true,
			render: function (data, type, row, meta)
			{
				switch (data)
				{
				case "DateTime":
					return dateRenderer(data);
					break;
				case "RouteActions":
					
					return 	"<span class='GridIconSpan' onclick=\"RedirectToClose('" + row.RouteId + "');\" >" +
							"<i title=' " + resources_CloseRoute + "' class='fa fa-lg CloseIcon icon'></i></span>" +
							
							"<span class='GridIconSpan' onclick=\"RouteAgain('" + row.RouteId + "','" + row.TABLE_NAME + "','" + row.DOC_ID + "','" + row.RouteTrack + "');\" >" +
							"<i title='" + resources_Route + "' class='fa fa-lg Routes icon'></i></span>" +
											
							"<span class='GridIconSpan' onclick=\"ReplyRoute('" + row.RouteId + "');\" >" +
							"<i title='" + resources_Reply + "' class='fa fa-lg ReplyIcon icon'></i></span>" +
									
							"<span class='GridIconSpan' onclick=\"ViewInViewer('" + row.TABLE_NAME + "','" + row.DOC_ID + "');\" >" +
							"<i title='" + resources_View + "' class='fa fa-lg ViewIcon icon'></i></span>" +
											
						    "<span class='GridIconSpan' onclick=\"StartVisualTracking('" + row.RouteUniqueId + "');\">" +
							"<i title='" + resources_VisualTracking + "' class='fa fa-lg Tracking icon'></i></span>";
					break;
				case "Icon":
					return "";
					break;
				case "VisualTracking":
					return "<span class='GridIconSpan' onclick=\"StartVisualTracking('" + row.RouteUniqueId + "');\"><i title='" + resources_VisualTracking + "' class='fa fa-lg Tracking icon'></i></span>";
					break;
				default:
					return data;
					break;
				}
			},
			targets: 1
		}]
	});
}


function loadPurpose(){
	$.ajax({
        type: "POST",
        url: j2eServerConnector,
        data: {"s_cmd":"GetRoutePurpose"},
        dataType: "json",
        async: false,
        success: function (response) {
        	purposes = response;
        },
        failure: function (response) {
//            alertMessage(resources_Warning, response.d, resources_Ok);
        },
		error:function(response){
//			 alertMessage(resources_Warning, response.responseText, resources_Ok);
		}
    });   
}
