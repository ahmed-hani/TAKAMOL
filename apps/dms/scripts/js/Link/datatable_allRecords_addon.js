// dataAjaxUrl : the Url requesting the data from server ( build the requested info in queryString
// and parsed as freeMarker
var dataAjaxUrl =  "DMSC?Count=yes&lang=EN&s_cmd=getAllRecords&itemId="+getQuerystring("itemId")+"&selectedContentType="+getQuerystring("selectedContentType");

//dom data for rendering datatable components (In Datatable => dom)
var domData = 'C<"clear">BRZfrtpli';

// buttons objects array  (In Datatable => buttons)
var buttonsArray = [
{
	extend: 'print',
	text: "<a class='buttons-print' tabindex='0' aria-controls='DataTable' style='' disabled></a>"
}];

// on datatable Complete (In Datatable => fnInitComplete )
var fnComplete = function ()
{

	$("#datatableHead").css("opacity","1");
	$("#DataTable_wrapper").append(
			"<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>"
					+ "<a class=\"RefreshButton\"><span></span></a>"
					+ "<a class=\"PrintButton\"><span></span></a></div>");
	var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
	if ("${se.language1}" == "AR") {
		$(".buttonDiv").css("margin-right", 50 + "px");
	} else {
		$(".buttonDiv").css("margin-left", 50 + "px");
	}
	$(".ExcelButton").prop("title", resources_ExportToExcel);
	$(".RefreshButton").prop("title", resources_Refresh);
	$(".PrintButton").prop("title", resources_Refresh);
	$(".RefreshButton").click(function() {
		Refresh_Click();
		return false;
	});
	$(".PrintButton").click(function() {
		PrintButton_Grid();
		return false;
	});
};


//custom variables
var type = "";
var colWidth = "";
var specificMenu;
var j2eServerHtml = "apps/dms/templates/";
var iconsList = {
		
		"record": "record.svg"
};


/*Menu Variables*/
var toolbarControls;
var menuItems;



$(document).ready(function ()
{

	//parent.innerDone(table);
	
});


/*
 * 
 * ******************************************Custom Functions ***************************************************************/
function imgRenderer(DocIcon, checkoutUser, contentTypeId)
{
	var iconName = docIconsPaths["record"];
	var retVal = "<img src='" + j2eServerHtml + "Images/" + iconName.toLowerCase() + "'/>";
	return retVal;
}

//not used
function ExpandOrLocation(type, data)
{
	if (type == "searchFolders" || type == "savedsearchfolder")
	{
		return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='OpenLocation_Click();' />";
	}
	if (type == "recent" || type == "search" || type == "savedsearch") return "<img title='${tr.GoToLocation}' class='details-control' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocation(\"" + data + "\");' />";
	else return "<img title='" + resources_ShowComment + "' class='details-control' src='apps/dms/scripts/css/images/toggle_plus.svg' onclick='ExpandComments(this);' />"
}


$("#DataTable_wrapper").append("<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>" +
		"<a class=\"RefreshButton\"><span></span></a>" +
		"<a class=\"PrintButton\"><span></span></a></div>");

function imgRenderer(imageUrl) {
    return "<img src='" + imageUrl + "'/>";
}

function Refresh_Click()
{
	table.ajax.reload();
}

function PrintButton_Grid() {
    $($(".buttons-print")[0]).click();
}

// on data row created method used for rendering before row creationg (In Datatable => createdRowFunction )
function createdRowFunction(row, data, index)
{
		$(row).dblclick(function ()
		{
			
		});
};
// Column Definitions for datatables (In Datatable => columnDefs )


		var columnDefsArray =[
		   {
			'targets' : 0,
			'searchable' : false,
			'width' : "40px",
			'orderable' : false,
			'className' : 'dt-body-center checkBoxWidth',

			'render' : function(data, type, full, meta) {
				return '<input type="checkbox">';
			}
		},
		
		{
			"orderable": false,
			'searchable': false,
			"targets": 1,
			width:"",
			'render' : function(data, type, full, meta) {
				
				return "<img title='${tr.GoToLocation}' class='fa fa-lg icon' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocations(\""+full.PATH_ID+"\");' />";

			}
		},
		{
			"orderable": false,
			'searchable': false,
			"targets": cols,
			
		}
		];
		
		
		function GoToLocations(folderStructure)
		{
			if((typeof folderStructure) == "string"){
				window.parent.parent.$('#jstree').jstree("deselect_all");
				folderStructure = folderStructure.split("/");
			}
			var nodeCounter = 0;
			
				var node = window.parent.parent.$('#jstree').jstree(true).get_node(window.parent.parent.$("#" + folderStructure[nodeCounter]));
				
				if(node)
				{
					if(folderStructure.length == 1)
					{
						window.parent.parent.$('#jstree').jstree("select_node", node);
					}
					else
					{
						window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2){ folderStructure.shift();GoToLocations(folderStructure)});
					}
				}
				else
				{
					window.parent.parent.$("#jstree").jstree("open_node", node,function(e1,e2){folderStructure.shift();GoToLocations(folderStructure)});
				}

		}
function updateSelectAllCheckBox()
{

	var $table = table.table().node();
	var $chkbox_all = $('tbody input[type="checkbox"]', $table);
	var $chkbox_checked = $('tbody input[type="checkbox"]:checked', $table);
	var chkbox_select_all = $('#SelectAllCheckBox', $table).get(0);
	if ($chkbox_checked.length === 0)
	{
		$('thead input[name="select_all"]').prop("checked", false);
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", false);
		}
		// If all of the checkboxes are checked
	}
	else if ($chkbox_checked.length === $chkbox_all.length)
	{
		$('thead input[name="select_all"]').prop("checked", true);
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", false);
		}
		// If some of the checkboxes are checked
	}
	else
	{
		chkbox_select_all.checked = true;
		if ('indeterminate' in chkbox_select_all)
		{
			$('#SelectAllCheckBox').prop("indeterminate", true);
		}
	}
}
// function defined for mouse click on a datatable row

function mouseDownMethod(e)
{

}



function Reload()
{

	table.ajax.reload();

}


