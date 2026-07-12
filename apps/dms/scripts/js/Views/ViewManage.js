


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
	if(unescape(getQuerystring("mode")) != 'add')
		{
		$("#txtViewName").val(unescape(getQuerystring("viewName")));	
		}
	
	BuildGrid();
	window.parent.hideLoading();
	if(getQuerystring("isSelected")== 'true')
	{
		$('#chkboxDeafult').prop('checked', true);
	}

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
						if(row.TARGET == "")
							row.TARGET="1";
						if(!row.RANK || row.RANK == "")
							row.RANK="1";
						
						selectedMenues.push(fieldId+"^"+row.RANK+"^"+row.TARGET);
						if(!insertMenus.contains(fieldId+"^"+row.RANK+"^"+row.TARGET))
							insertMenus.push(fieldId+"^"+row.RANK+"^"+row.TARGET);
						return "<input type='checkbox' value='" + fieldId+ "' onclick='addToSelectedMenues(this); enableDisableSelect(this);' checked/>";
					}
					return "<input type='checkbox' value='" + fieldId+ "' onclick='addToSelectedMenues(this); enableDisableSelect(this);' />";
				
				
			},
			targets: [0]
		},	
		
		{
			"orderable": true,
			'searchable': true,
			"targets": 4,
			'render': function (data, type, row, meta)
			{
				
				var fieldId =  row.f_tableName +"^"+row.f_fieldName;
				if(row.field_selc != "true")
				{
					var result = "<select disabled id='" + fieldId + "_Order' class='orderSelect' onchange='Reorder(this);' onfocus='SetOldValue(this);' >";	
				}
				else
				{
					var result = "<select id='" + fieldId + "_Order' class='orderSelect' onchange='Reorder(this);' onfocus='SetOldValue(this);' >";
				}
				if( -1 == row.RANK)
				{
					result += "<option value='" + -1 + "'> " +    "</option>";
				}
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
		},
		{
			"orderable": true,
			'searchable': true,
			"targets": 3,
			'render': function (data, type, row, meta)
			{
				var result;
				var fieldId =  row.f_tableName +"^"+row.f_fieldName;
				if(row.field_selc == "true")
				{
					result = "<select id='"+fieldId+"_TARGET' onchange='Reorder(this);'>";
				}
				else
				{
					result = "<select disabled id='"+fieldId+"_TARGET'  onchange='Reorder(this);'>";
				}
				if(row.TARGET == "1" || row.TARGET == ""){
					result += "<option id='"+row.DKEY+"_"+row.TARGET+"_GRID' value='1' selected>${tr.GRID}</option>";}else{
					result += "<option id='"+row.DKEY+"_"+row.TARGET+"_GRID' value='1'>${tr.GRID}</option>";}
				if(row.TARGET == "0" ){
				result += "<option id='"+row.DKEY+"_"+row.TARGET+"_DETAIL' value='0' selected>${tr.DETAIL}</option>";}else{
				result += "<option id='"+row.DKEY+"_"+row.TARGET+"_DETAIL' value='0'>${tr.DETAIL}</option>";}				
				if(row.TARGET == "2"){
				result += "<option id='"+row.DKEY+"_"+row.TARGET+"_BOTH' value='2' selected >${tr.BOTH}</option>";}else{
				result += "<option id='"+row.DKEY+"_"+row.TARGET+"_BOTH' value='2'>${tr.BOTH}</BOTH>";}
				
				result +="</select>"
					return result;
			}
		}
		
		
		
		]
	});
}

function enableDisableSelect(field)
{	
	if($(field).is(":checked"))
	{
		$(document.getElementById($(field).val()+'_TARGET')).removeAttr("disabled");
		$(document.getElementById($(field).val()+'_Order')).removeAttr("disabled");
		$(document.getElementById($(field).val()+'_Order')).val("1");
	}
	else
	{
		$(document.getElementById($(field).val()+'_Order')).prop('disabled', 'disabled');
		$(document.getElementById($(field).val()+'_TARGET')).prop('disabled', 'disabled');
		$(document.getElementById($(field).val()+'_Order')).val("");
	}
}

function addToSelectedMenues(toAdd)
{
	
	var orderSelect = document.getElementById(toAdd.value+"_Order");
	var order = $(orderSelect).val();
	var targetSelect = document.getElementById(toAdd.value+"_TARGET"); 
	var target = $(targetSelect).val();
	if (toAdd.checked)
	{
		if(!order || order == "" || order == "-1")
		{
			order = "1";
		}
		for (var i = 0; i < insertMenus.length; i++) 
		{
			if( insertMenus[i].contains(toAdd.value))
			{
				insertMenus.splice(insertMenus.indexOf(insertMenus[i]), 1);
			}
		}
		if(target == "")
		{
			target  = "1";
		}
		insertMenus.push(toAdd.value +"^"+ order +"^"+ target);

		for (var i = 0; i < deleteMenus.length; i++) 
		{
			if( deleteMenus[i].contains(toAdd.value))
			{
				deleteMenus.splice(deleteMenus.indexOf(deleteMenus[i]), 1);
			}
		}
	}
	else
	{

		for (var i = 0; i < deleteMenus.length; i++) 
		{
			if( deleteMenus[i].contains(toAdd.value))
			{
				deleteMenus.splice(deleteMenus.indexOf(deleteMenus[i]), 1);
			}
		}
		deleteMenus.push(toAdd.value +"^"+ order +"^"+ target);		

		for (var i = 0; i < insertMenus.length; i++) 
		{
			if( insertMenus[i].contains(toAdd.value))
			{
				insertMenus.splice(insertMenus.indexOf(insertMenus[i]), 1);
			}
		}		
	}
}

function SaveFields()
{
	/*window.parent.showLoading();*/
	if($('#txtViewName').val() != "")
	{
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
			window.parent.ReloadActiveTab();
		}, function (response){
			 window.parent.hideLoading();
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
	
		});
	}
	else
	{
		alertMessage(resources_Warning, "${tr.FillViewName}", resources_Ok);
	}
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
		 window.parent.hideLoading();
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
	
	var specialId = obj.id.substring(0,obj.id.lastIndexOf("_"));
	
	var order = document.getElementById(specialId+"_Order").value
	var target = document.getElementById(specialId+"_TARGET").value
	var menu = specialId+"^"+order+"^"+target;
	if (insertMenus.contains(menu)) 
	{
		insertMenus.splice(menu, 1);
		insertMenus.push(menu);
	}
	
	
	for (var i = 0; i < insertMenus.length; i++) 
	{
		if(insertMenus[i].contains(specialId))
		{
			insertMenus.splice(insertMenus.indexOf(insertMenus[i]), 1);
			insertMenus.push(menu);
		}
				
	}
	
	
/*	if (newVal > oldVal)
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
	}*/
	$(obj).blur();
}
