
var data = [];
	data.push({"Function":"VisualTracking()","Image":"VisualTracking.svg","FunctionType":"Javascript","Name":"VisualTracking","Parameters":" ","ParentId":" ","Text":"Visual Tracking"});
	

			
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
    
function VisualTracking()
{
	//ShowPage?Template=apps/ctsc/templates/Templates/TransferVisualTracking.html&UseFM=yes&DKey=205

	var selectedRow = table.rows('.selected').data();
	var data = selectedRow[0];
	if(data==undefined)
		Alert(resources_SelectOneRow);
	else
	window.top.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?Template=apps/ctsc/templates/Templates/TransferVisualTracking.html&UseFM=yes&DKey="+data['FOLDER_ID']+"&parentFrame=" + window.name, $(window.parent)
					.width(), $(window.parent).height(), "${tr.Add}",
			false, false, RefreshGroup, window.name);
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

