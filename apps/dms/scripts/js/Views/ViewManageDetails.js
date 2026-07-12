
$(document).ready(function () {
	$('#SelectAllCheckBox').on('click', function (e)
	{
		/* 	   insertMenus = [] ;      		
					deleteMenus = [];
				 */
		if (this.checked)
		{
			$('#DataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
		}
		else
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		}
		// Prevent click event from propagating to parent
		e.stopPropagation();
	});
	$("#txtViewName").val(unescape(getQuerystring("viewName")));
	BuildGrid();
	window.parent.hideLoading();
	//GetMainParentWindow(window).hideLoading();
	// });
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function ChangeItemsByLocation(obj)
{
	window.location.href = window.location.href.replace(/(itemsLocation=)[^\&]+/, '$1' + $(obj).val());
}

function ManageCheckAll(obj)
{
	if ($(obj).is(":checked"))
	{
		$(".chkVisible").prop("checked", true);
	}
	else
	{
		$(".chkVisible").prop("checked", false);
	}
}

function ManageCheckVisible()
{
	var counter = 0;
	$(".chkVisible").each(function ()
	{
		if ($(this).is(":checked"))
		{
			counter++;
		}
	});
	if (counter == $(".chkVisible").length)
	{
		$("#checkAll").prop("indeterminate", false);
		$("#checkAll").prop("checked", true);
	}
	else if (counter > 0)
	{
		$("#checkAll").prop("indeterminate", true);
	}
	else
	{
		$("#checkAll").prop("checked", false);
	}
}
var table;
var dom;
var size;
var L_page;
var selectedMenues = [];
var deleteMenus = [];
var insertMenus = [];

function BuildGrid(dataSource)
{
	var dataAjaxURL = ""
	selectedMenues = [];

		dataAjaxURL = "DMSC?Count=yes&lang=EN&s_cmd=getAllViews&viewId="+getQuerystring("viewId")+"&folderId="+getQuerystring("folderId");
		dom = "RZfrt";
		size = "calc(100% - (31px))";
		$("head").append('<style>.dataTables_wrapper .dataTables_scroll {    height: -webkit-calc(100% -67px) !important; height: -moz-calc(100% -67px) !important; height: calc(100% - 67px) !important; width: 100%;</style>');
		L_page = 10;
	
	var columns = [];
	var renderCol = [];
	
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
			renderCol.push(k);
			k++;
		}
	});
	table = $('#DataTable').DataTable(
	{
		"bJQueryUI": true,
		"processing": true,
		"serverSide": true,
		"columns": columnsCust,
		"ajax": dataAjaxURL,
		"pagingType": "input",
		"fnInitComplete": function ()
		{
			
			$("#dataTableHeader1").attr("style", "opacity :1;");
		},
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
		dom: 'C<"clear">' + dom,
		scrollCollapse: false,
		scrollY: size,
		bAutoWidth: false,
		deferRender: true,
		bLengthChange: true,
		searching: false,
		pageLength: L_page,
		responsive: true,
		columnDefs: [
		{
			"autoWidth": false,
			"bAutoWidth": false,
			"orderable": false,
			'searchable': false,
			render: function (data, type, row, meta)
			{
			
					var fieldId =  row.f_tableName +"^"+row.f_fieldName; 
					
					if (row.field_selc == "true")
					{
						selectedMenues.push(fieldId+"^"+row.RANK);
						if(!insertMenus.contains(fieldId+"^"+row.RANK))
							insertMenus.push(fieldId+"^"+row.RANK);
						return "<input type='checkbox' value='" + fieldId+ "' onclick='addToSelectedMenues(this);' checked/>";
					}
					return "<input type='checkbox' value='" + fieldId+ "' onclick='addToSelectedMenues(this);' />";
				
				
			},
			targets: [0]
		},
		
		{
			"orderable": true,
			'searchable': true,
			"targets": 2,
			'render': function (data, type, row, meta)
			{
				var fieldId =  row.f_tableName +"^"+row.f_fieldName; 
				var result = "<select id='" + fieldId + "_Order' class='orderSelect' onchange='Reorder(this);' onfocus='SetOldValue(this);' >";
				for (var i = 1; i <= table.ajax.json().iTotalRecords; i++)
				{
					if (i == row.RANK)
					{
						result += "<option value='" + i + "' selected='selected'>" + i + "</option>";
					}
					else
					{
						result += "<option value='" + i + "'>" + i + "</option>";
					}
				}
				result += "</select>";
				return result;
			}
		}]
	});
}

function addToSelectedMenues(toAdd)
{
	
	var orderSelect = document.getElementById(toAdd.value+"_Order"); 
	var order = orderSelect[orderSelect.selectedIndex].text;
	if (toAdd.checked)
	{
		if (!insertMenus.contains(toAdd.value +"^"+ order))
		{
			if (!selectedMenues.contains(toAdd.value +"^"+ order))
			{
				insertMenus.push(toAdd.value +"^"+ order);
			}
		}
		if (deleteMenus.contains(toAdd.value +"^"+ order))
		{
			deleteMenus.splice(deleteMenus.indexOf(toAdd.value +"^"+ order), 1);
		}
	}
	else
	{
		if (!deleteMenus.contains(toAdd.value +"^"+ order))
		{
			if (selectedMenues.contains(toAdd.value +"^"+ order))
			{
				deleteMenus.push(toAdd.value +"^"+ order);
			}
		}
		if (insertMenus.contains(toAdd.value +"^"+ order))
		{
			insertMenus.splice(insertMenus.indexOf(toAdd.value +"^"+ order), 1);
		}
	}
}

function SaveFields()
{
	window.parent.showLoading();
	
	var data = {
			"s_cmd": "savefields",
			viewId: getQuerystring("viewId"),
			viewName : $('#txtViewName').val(), 
			makeDefault : document.getElementById('chkboxDeafult').checked, 
			mode : getQuerystring("mode"),
			folderId : getQuerystring("folderId"),
			deleteMenus: JSON.stringify(deleteMenus),
			insertMenus: JSON.stringify(insertMenus)
		};
	CallWebMethod("DMSC", data, function (response)
		{
			CancelDialog();
		
		window.parent.hideLoading();
	}, function (response){
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}


function DeleteView()
{
	window.parent.showLoading();
	
	var data = {
			"s_cmd": "deleteView",
			viewId: getQuerystring("viewId"),
		};
	CallWebMethod("DMSC", data, function (response)
			{
		
			CancelDialog();
		
		window.parent.hideLoading();
	}, function (response){
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}


function CancelDialog()
{
	window.parent.CloseDialog(0);
}


var previous;

function SetOldValue(obj)
{
	
	previous = $(obj).val();
}

function Reorder(obj)
{
	
	var newVal = parseInt($(obj).val());
	var oldVal = parseInt(previous);
	
	if (insertMenus.contains(obj.id.replace("_Order", "^"+ oldVal))) 
	{
		insertMenus.splice(insertMenus.indexOf(obj.id.replace("_Order", "^" + oldVal)), 1);
		insertMenus.push(obj.id.replace("_Order", "^"+ (newVal)));
	}
	
	
	if (newVal > oldVal)
	{
		$(".orderSelect").each(function ()
		{
			var changeVal = parseInt($(this).val());
			if (changeVal > oldVal && changeVal < newVal + 1 && obj.id != this.id)
			{
				if (insertMenus.contains(this.id.replace("_Order", "^"+ changeVal))) 
				{
					insertMenus.splice(insertMenus.indexOf(this.id.replace("_Order", "^" + changeVal)), 1);
					insertMenus.push(this.id.replace("_Order", "^"+ (changeVal - 1)));
				}
				$(this).val(changeVal - 1);
				
			}
		});
	}
	else if (newVal < oldVal)
	{
		$(".orderSelect").each(function ()
		{
			var changeVal = parseInt($(this).val());
			if (changeVal > newVal - 1 && changeVal < oldVal && obj.id != this.id)
			{
				if(insertMenus.contains(this.id.replace("_Order","^"+changeVal)))
				{
					insertMenus.splice(insertMenus.indexOf(this.id.replace("_Order","^"+changeVal)),1);
					insertMenus.push(this.id.replace("_Order","^"+ (changeVal+1)));
				}
				$(this).val(changeVal + 1);
			}
		});
	}
	$(obj).blur();
}
