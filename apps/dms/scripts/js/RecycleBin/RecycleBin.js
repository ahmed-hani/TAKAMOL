var table;

function innerDone(innerTable)
{
	window.parent.hideLoading();
}

function RestoreItem()
{
	
	var restoreItems = $("#recycleBaseGrid")[0].contentWindow.table.rows('.selected').data();
	if (restoreItems.length != 0)
	{
		var indexes = new Array();
		for (var i = 0; i < restoreItems.length; i++)
		{
			indexes.push(restoreItems[i].DKEY);

		}
		var data = {
			itemsToRestore: indexes
			
		}
		var params = JSON.stringify(data);
		window.parent.confirmMessage(resources_Restore, resources_RestoreConfirmation, resources_Yes, false, function ()
		{
			CallWebMethod("DMSC?s_cmd=restoredeleteditems",
			{
				data: params
			}, function (retVal)
			{
				switch (retVal.d)
				{
				case "FailedToRestoreItems":
					window.parent.alertMessage("${tr.Warning}", "${tr.FailedToRestoreItems}", "${tr.Ok}");
					RefreshGrid();
					break;
				case "success":
					window.parent.alertMessage("${tr.Success}", "${tr.ItemRestored}", "${tr.Ok}");
					/*window.parent.$("#jstree").jstree("refresh");*/
					RefreshGrid();
					break;
				default:
					if (retVal.d.indexOf("</error>") < 0)
					{
						window.parent.alertMessage("${tr.Success}", "${tr.ItemRestored}", "${tr.Ok}");
						var refreshTabs = JSON.parse(retVal.d);
						for (var i = 0; i < refreshTabs.length; i++)
						{
							if (GetMainParentWindow(window).$("#ifr_" + refreshTabs[i]).length > 0)
							{
								GetMainParentWindow(window).$("#ifr_" + refreshTabs[i])[0].contentWindow.ReBuildGrid();
							}
						}
						RefreshGrid();
					}
					else
					{
						window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
					}
					break;
				}
			}, function (fail) {
				
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);

			});
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}


function RestoreSingleItem(item)
{	
		var indexes = new Array();
		indexes.push(item);

		var data = {
			itemsToRestore: indexes
			
		}
		var params = JSON.stringify(data);
		window.parent.confirmMessage(resources_Restore, resources_RestoreConfirmation, resources_Yes, false, function ()
		{
			CallWebMethod("DMSC?s_cmd=restoredeleteditems",
			{
				data: params
			}, function (retVal)
			{
				switch (retVal.d)
				{
				case "FailedToRestoreItems":
					window.parent.alertMessage("${tr.Warning}", "${tr.FailedToRestoreItems}", "${tr.Ok}");
					RefreshGrid();
					break;
				case "success":
					window.parent.alertMessage("${tr.Success}", "${tr.ItemRestored}", "${tr.Ok}");
					/*window.parent.$("#jstree").jstree("refresh");*/
					RefreshGrid();
					break;
				default:
					if (retVal.d.indexOf("</error>") < 0)
					{
						window.parent.alertMessage("${tr.Success}", "${tr.ItemRestored}", "${tr.Ok}");
						var refreshTabs = JSON.parse(retVal.d);
						for (var i = 0; i < refreshTabs.length; i++)
						{
							if (GetMainParentWindow(window).$("#ifr_" + refreshTabs[i]).length > 0)
							{
								GetMainParentWindow(window).$("#ifr_" + refreshTabs[i])[0].contentWindow.ReBuildGrid();
							}
						}
						RefreshGrid();
					}
					else
					{
						window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
					}
					break;
				}
			}, function (fail) {
				
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);

			});
		});
	
}

function Old_RestoreItem()
{
	var restoreItems = $("#recycleBaseGrid")[0].contentWindow.table.rows('.selected').data();
	if (restoreItems.length != 0)
	{
		var indexes = new Array();
		for (var i = 0; i < restoreItems.length; i++)
		{
			indexes.push(restoreItems[i].DKEY);
		}
		var data = {
			itemsToRestore: indexes
		}
		var params = JSON.stringify(data);
		window.parent.confirmMessage(resources_Restore, resources_RestoreConfirmation, resources_Yes, false, function ()
		{
			CallWebMethod("DMSC?s_cmd=restoredeleteditems",
			{
				data: params
			}, function (retVal)
			{
				switch (retVal.d)
				{
				case "ItemsDoNotExist":
					window.parent.alertMessage(resources_Warning, resources_ItemDoesntExist, resources_Ok);
					break;
				case "FailedToRestoreItems":
					window.parent.alertMessage(resources_Warning, resources_FailedToRestoreItems, resources_Ok);
					break;
				case "Refresh":
					window.parent.alertMessage(resources_Success, resources_ItemRestored, resources_Ok);
					window.parent.$("#jstree").jstree("refresh");
					RefreshGrid();
					break;
				default:
					if (retVal.d.indexOf("</error>") < 0)
					{
						window.parent.alertMessage(resources_Success, resources_ItemRestored, resources_Ok);
						var refreshTabs = JSON.parse(retVal.d);
						for (var i = 0; i < refreshTabs.length; i++)
						{
							if (GetMainParentWindow(window).$("#ifr_" + refreshTabs[i]).length > 0)
							{
								GetMainParentWindow(window).$("#ifr_" + refreshTabs[i])[0].contentWindow.ReBuildGrid();
							}
						}
						RefreshGrid();
					}
					else
					{
						window.parent.alertMessage(resources_Warning, retVal.d, resources_Ok);
					}
					break;
				}
			}, function (fail) {
				 alertMessage(resources_Warning, fail.responseText, resources_Ok);

			});
		});
	}
	else
	{
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
}

function DeleteItem()
{
	parent.showLoading();
	var deleteItems = $("#recycleBaseGrid")[0].contentWindow.table.rows('.selected').data();
	var folders = new Array();
	var records = new Array();;
	if (deleteItems.length != 0)
 	{
		for (var i = 0; i < deleteItems.length; i++) {
			if (deleteItems[i].TYPE == "record")
				records.push(deleteItems[i].DKEY);
			else
				folders.push(deleteItems[i].DKEY);
		}
		var data = {
			// records: records
			folders : folders
		};
		var params = JSON.stringify(data);
		window.parent.confirmMessage(resources_Delete,
				resources_DeleteConfirmation, resources_Yes, true, function() {
					CallWebMethod("DMSC?s_cmd=permadeleteitems", {
						data : params
					}, function(retVal) {
						
						switch (retVal.d) {
						case "success":
							window.parent.alertMessage(resources_Success,
									resources_FilesDeletedSuccessfully,
									resources_Ok);							
							parent.RefreshFavTree_Click();
							RefreshGrid();
							break;
						case "ItemsDoNotExists":
							window.parent.alertMessage(resources_Warning,
									resources_ItemDoesntExist, resources_Ok);
							RefreshGrid();
							break;
						case "FailedToDeleteFiles":
							window.parent
									.alertMessage(resources_Warning,
											resources_FailedToDeleteFiles,
											resources_Ok);
							RefreshGrid();
							break;
						}
						
						parent.hideLoading();
						RefreshGrid()
					}, function(fail) {
						parent.hideLoading();
						window.parent.alertMessage(resources_Warning,
								fail.responseText, resources_Ok);
					});
				});
	}
	else
	{
		parent.hideLoading();
		window.parent.alertMessage(resources_Warning, resources_SelectRow, resources_Ok);
	}
	
}

function DeleteAllItem()
{
	
	var deleteItems = $("#recycleBaseGrid")[0].contentWindow.table.rows().data();
	var folders = new Array();
	var records = new Array();;

		var data = {
			//records:   records
			folders: folders
		};
		var params = JSON.stringify(data);
		
		window.parent.confirmMessage(resources_Delete, resources_DeleteQuestion, resources_Yes, true, function ()
		{
			CallWebMethod("DMSC?s_cmd=permadeleteallitems",
			{
				data: params
			}, function (retVal)
			{
				
				switch (retVal.d)
				{
				case "success":
					window.parent.alertMessage(resources_Success, resources_FilesDeletedSuccessfully, resources_Ok);
					RefreshGrid();
					break;
				case "ItemsDoNotExists":
					window.parent.alertMessage(resources_Warning, resources_ItemDoesntExist, resources_Ok);
					RefreshGrid();
					break;
				case "FailedToDeleteFiles":
					window.parent.alertMessage(resources_Warning, resources_FailedToDeleteFiles, resources_Ok);
					RefreshGrid();
					break;
				}
				Refresh_Click();
			}, function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);

			});
		});
	
}

var recycleBinData = []

function RefreshGrid()
{
	
	$("#recycleBaseGrid")[0].contentWindow.table.ajax.reload();

}
