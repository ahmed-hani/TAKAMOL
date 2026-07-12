
var data = [];
	data.push({"Function":"Add()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":"Add"});
	
			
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

function Add()
{
	var inputId = "${inputid}";
	var multi   = "${Multi}";
	
	 var selectedRow = table.rows('.selected').data();
   if (selectedRow.length > 0) 
	{
	   if (multi == "true")
  	 {
		   debugger;
			 for(var j=0 ; j< selectedRow.length;j++)
			 {
        		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).append("<option selected value='"+selectedRow[j].DKEY+"'>"+selectedRow[j].ORG_NAME_AR+"</option>");
			 }
    		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).trigger('change.select2');
    		 window.parent.CloseDialog()
  	 }
  	 else
		 {
  		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).append("<option selected value='"+selectedRow[0].DKEY+"'>"+selectedRow[0].ORG_NAME_AR+"</option>");
  		 window.parent.frames['ifr_AttributesTab'].$("#"+inputId).trigger('change.select2');
		 window.parent.CloseDialog()
		 }
	}
   else 
   {
       Alert(resources_NoRowsSelected);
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

