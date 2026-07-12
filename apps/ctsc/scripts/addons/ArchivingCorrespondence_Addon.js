
var data = [];
	data.push({"Function":"Restore()","Image":"Restore.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":"Restore"});

			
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
    
function Restore()
{
	  var selectedRow = table.rows('.selected').data();
	    if (selectedRow.length > 0) {
	        var Ids = [];
	        for (var i = 0; i < selectedRow.length; i++)
	        {
	        	Ids.push(selectedRow[i].DKEY);
	        }
	        window.parent.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
			{
			window.parent.parent.ShowMask();
	        	    var data = JSON.stringify({
	        	        token: $("#TokenHidden").val(),
	        	        Ids: Ids
	        	    });
	        	    var url = document.getElementById("ActionsUrlHidden").value + 'restorecorrespondences';
	        	    CallWebMethod(url, data, function (data) {
	        	    	window.parent.parent.HideMask();
	        	        RefreshGroup();
	        	        //window.frames[window.name].RemoveSelectedRow();
	        	    }, function (error) {
	        	    	
	        	    	window.parent.parent.HideMask();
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

	

function EditTempalte()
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
					"ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm&DBName="
							+ "${DBName}" + "&TableName=" + "${TableName}"+"&parentFrame=" + window.name+"&Code="+selectedRow[0].DKEY, $(window.parent)
							.width(), $(window.parent).height(), "${tr.Modify}",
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

