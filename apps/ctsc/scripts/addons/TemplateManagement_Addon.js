
var data = [];
	data.push({"Function":"AddTemplate()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":"Add"});
	data.push({"Function":"EditTemplate()","Image":"Edit.svg","FunctionType":"Javascript","Name":"Edit","Parameters":" ","ParentId":" ","Text":"Edit"});
	data.push({"Function":"Delete()","Image":"Delete.svg","FunctionType":"Javascript","Delete":"Save","Parameters":" ","ParentId":" ","Text":"Delete"});

			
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
            	        tableName:"CTS_DOCUMENT_CATEGORY"
            	    });
            	    var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';
            	    CallWebMethod(url, data, function (data) {
            	    	window.parent.HideMask();
            	        RefreshGroup();
            	        //window.frames[window.name].RemoveSelectedRow();
            	    }, function (error) {
            	    	
            	    	window.parent.HideMask();
            	    },false);
            	
                RefreshGroup();
                //table.rows('.selected').remove();
           });
        } 
        else 
        {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
        }
    }	
function AddTemplate()
{
	// mfd - issue 123 ->
	/*window.top.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
					+ "${DBName}" + "&TableName=" + "${TableName}"+ "&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}",
			false, false, RefreshGroup, window.name);*/
	window.top.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=apps/ctsc/templates/Records/ctsc/frmOneRecord.htm&DBName=CTS&TableName=CTS_DOCUMENT_CATEGORY&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}",
			false, false, RefreshGroup, window.name);
	// mfd - issue m123 <-
}

	

function EditTemplate()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length > 1)
	{
		window.top.Alert("${tr.SelectOnly1Record}")
	}
	else
	{
		for (var i = 0; i < selectedRow.length; i++)
	    {
			window.top.OpenWindow("DialogIframe", "DialogDiv",
					"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&"
							+ "DBName=CTS&TableName=CTS_DOCUMENT_CATEGORY&parentFrame=" + window.name+"&Code="+selectedRow[0].DKEY, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Modify}",
					false, false, RefreshGroup, window.name);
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


/**
 * JMS 
 * override the OpenSelected (double click event) of the genericDataTable 
 * @param obj
 */
function OpenSelected(obj)
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length > 1)
	{
		window.top.Alert("${tr.SelectOnly1Record}")
	}
	else
	{
		for (var i = 0; i < selectedRow.length; i++)
	    {
			window.top.OpenWindow("DialogIframe", "DialogDiv",
					"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
							+ "${DBName}" + "&TableName=" + "${TableName}"+"&parentFrame=" + window.name+"&Code="+selectedRow[0].DKEY, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Modify}",
					false, false, RefreshGroup, window.name);
	    }
    }
}
