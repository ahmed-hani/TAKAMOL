
var data = [];
	data.push({"Function":"Add()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":"${tr.Add}"});
	data.push({"Function":"Edit()","Image":"Edit.svg","FunctionType":"Javascript","Name":"Edit","Parameters":" ","ParentId":" ","Text":"${tr.Edit}"});
	data.push({"Function":"Delete()","Image":"Delete.svg","FunctionType":"Javascript","Delete":"Save","Parameters":" ","ParentId":" ","Text":"${tr.Delete}"});
	data.push({"Function":"AddNewClassification()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add New","Parameters":" ","ParentId":" ","Text":"${tr.AddNewClassification}"});

	if (GetQueryString('ViewMode') != 'True' && GetQueryString('ViewMode') != 'true') {
		var rootUl = document.createElement("ul");
	    rootUl.id = "site-toolbarId";
	    rootUl.setAttribute("class", "site-toolbar");
	    $("#tb_Actions").prepend($(rootUl));
	    CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

	    var menus = [];

	    for (var i = 0; i < data.length; i++) 
	    {
	            var image = data[i].Image;
	            var newContextMenu = { title: "<a href='#'> <img class='icon' src='apps/ctsc/css/Resources/Images/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
	            menus.push(newContextMenu);
	    }
	}

    function Delete() 
    {   	
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length > 0) {
            var Ids = [];
            for (var i = 0; i < selectedRow.length; i++)
            {
            	Ids.push(selectedRow[i].DKEY);
            }
            window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
    		{
    		window.parent.ShowMask();
            	    var data = JSON.stringify({
            	        token: $("#TokenHidden").val(),
            	        Ids: Ids,
            	        dbName:"CTS",
            	        tableName:"CTS_DOCUMENT_CLASSIFICATION"
            	    });
            	    var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';
            	    CallWebMethod(url, data, function (data) {
            	    	window.parent.HideMask();
            	        RefreshGroup();
            	        //window.frames[window.name].RemoveSelectedRow();
            	    }, function (error) {
            	    	
            	    	window.parent.HideMask();
            	    },false);
            	
           });
        } 
        else 
        {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
        }
    }	

function Add()
{
	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ClassificationForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name, 300, 200, "${tr.Add}", false, false,RefreshGroup);
}

function AddNewClassification()
{
	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
			+ "CTS" + "&TableName=" + "LKP_AGENCY_CLASSIFICATION"+ "&CSRFId=" + 
			"${CSRFId}"+ "&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}", false, false);
}

function Edit()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.parent.Alert(resources_SelectOneRow);
	}
	else
	{
		if (GetQueryString('UserToken') != selectedRow[0].ADDED_BY) {
			window.parent.Alert(resources_NoPermissionToEditNote);
        } else {
        	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ClassificationForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name+ '&classificationId=' + selectedRow[0].CLASSIFICATION_ID_ID + '&classificationType=' + selectedRow[0].CLASSIFICATION_TYPE_ID + "&classificationFolderDkey=" + selectedRow[0].DKEY, 300, 200, "${tr.Edit}", false, false,RefreshGroup);
        }
    }
}


function closeWindow()
{
	parent.closeWindow();
}

function RefreshGroup()
{
    totalDataTableRecords = "";
    var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
}

