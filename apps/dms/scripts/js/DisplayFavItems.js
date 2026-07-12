$.extend(
{
	getUrlVars: function ()
	{
		var vars = [],
			hash;
		var hashes = window.location.href.slice(window.location.href.indexOf('?') + 1).split('&');
		for (var i = 0; i < hashes.length; i++)
		{
			hash = hashes[i].split('=');
			vars.push(hash[0]);
			vars[hash[0]] = hash[1];
		}
		return vars;
	},
	getUrlVar: function (name)
	{
		return $.getUrlVars()[name];
	}
});

$(document).ready(function () {	

	$.when($.getScript('apps/dms/scripts/js/Common/GenericGrid.js'), $.Deferred(function (deferred)
	{
		$(deferred.resolve);
	})).done(function ()
	{
		var data = {
			"maxRows": "100",
			"lang": "EN",
			"folderId": $.getUrlVars('folderId').folderId,
			"s_cmd": "getFavRecords"
		};
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			// The key needs to match your method's input parameter (case-sensitive).
			dataType: "json",
			data: data,
			success: function (retVal)
			{
				BuildFavGrid(retVal);
				//BuildGrid(favoriteItems);
				window.parent.hideLoading();
				window.parent.hideLoading();
			},
			failure: function (response)
			{
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, response.error.toString(), resources_Ok);
			},
			error: function (response)
			{
				window.parent.hideLoading();
				window.parent.alertMessage(resources_Warning, response.responseText, resources_Ok);
			}			
		});
	});
	
	
	$("#FavoritesGridFrame").attr("src","GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm&folderId="+ $.getUrlVars('folderId').folderId+"&TableName=DMSFAVORITESTABLE&DBName=DMS&l_tableparams=DMSFAVORITESTABLE&hasSelectAll=false&extraColumnsLeft=icons&JSADDON=apps/dms/scripts/js/FavGrid/datatable_favGrid_addon.js&CSRFId=${CSRFId}");
});
var table;

function BuildFavGrid(dataSource)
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
		renderCol.push(i);
	}
	table = $('#DataTable').DataTable(
	{
		data: dataSource.DataSource,
		"bJQueryUI": true,
		columns: columns,
		scrollX: true,
		scrollCollapse: false,
		scrollY: "100%",
		bAutoWidth: false,
		deferRender: true,
		bLengthChange: false,
		searching: false,
		pageLength: 20,
		responsive: true,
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
		columnDefs: [
		{
			'className': 'fixingWidth',
			"autoWidth": false,
			"bAutoWidth": false,
			render: function (data, type, row, meta)
			{
				//switch (meta.settings.aoColumns[meta.col].DataType) {
				//    case "FavoriteActions":
				//        return "<a href='#' onclick='DeleteFavorite('" + row.ItemId + "')' ><img title='" + resources_GoToLocation + "' src='/_layouts/15/DMS2013/apps/dms/scripts/css/images/Delete-gray.png' /></a> <a href='#' onclick='goToLocation('" + row.ItemId + "')' ><img title='" + resources_GoToLocation + "' src='/_layouts/15/DMS2013/apps/dms/scripts/css/images/GoToLocation.png' /></a>";
				//        break;
				//    default:
				return data;
				//        break;
				//}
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
				//return "<a href='#' onclick=\"DeleteFavorite('" + row.ItemId + "')\" ><img title='" + resources_Delete + "' src='apps/dms/scripts/css/images/Delete.png' /></a> <a href='#' onclick=\"GoToLocation('" + row.HDSDATALST_ID + "," + row.NODE_ID + "')\" ><img title='" + resources_GoToLocation + "' src='apps/dms/scripts/css/images/GoToLocation.png' /></a>";;
			}
		}]
	});
	table.order([1, "desc"]).draw();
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
				ReBuildGrid();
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
