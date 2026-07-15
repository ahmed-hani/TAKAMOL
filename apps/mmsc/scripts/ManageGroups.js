var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var searchFields = "";
var groups = [];
$(document).ready(function() {
	buildGroupList();
	$("#searchfield").keypress(function (event) {
		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	$(".manage-group").on("click", ".list-group-item", function(){
		$(".manage-group .list-group-item").removeClass("active");
		$(this).addClass("active");
		var index = $(this).index();
    	$(".group-table .group-name").html(groups[index].text);
    	$(".group-table").addClass("processing");
    	var formData = {
			NodeName: 'MMS_GROUP_MGT',
			GROUP_ID: groups[index].id,
		};
		buildDataTableColumnsDef(formData);
		$(".group-table").fadeIn();
    	$(".group-table").removeClass("processing");
	});
	$('#assignToGroup').on('click', function (e) {
		var index = $(".manage-group .list-group-item.active").index();
		var GROUP_ID = groups[index].id;
		var Where = "DKEY NOT IN (SELECT ENTITY_ID FROM CTS_RC.MMS_GROUP_DETAILS WHERE GROUP_ID = "+GROUP_ID+" AND ENTITY_TYPE=2)";
		var formTData = {
			NodeName: 'MMSUSERS',
			Where: Where,
		};
		buildAssignToGroupDataTableColumnsDef(formTData);
	});
	$('#assignToGroupSave').on('click', function (e) {
		var index = $(".manage-group .list-group-item.active").index();
		var columns = dataTables_assign_to_group.rows({
			selected: true
		}).data();
		var selectedManagementIds = [];
		$.each(columns, function (key, value) {
			selectedManagementIds.push(value['DKEY']);
		});
		if (selectedManagementIds.length <= 0) {
			window.ShowAlert('warning', resources_Error, resources_NoRowsSelected);
		} else {
			var data = {
			    groupId: groups[index].id,
			    entityType: 2,
			    selectedEntities: selectedManagementIds
			};
			$.ajax({
				type: 'POST',
				url: "MMSC?C=saveassigntogroup",
				data: {data: JSON.stringify(data)},
				success: function (data) {
					if (data.STATUS == "OK") {
						var formData = {
							NodeName: 'MMS_GROUP_MGT',
							GROUP_ID: groups[index].id,
						};
						buildDataTableColumnsDef(formData);
						$("#assignToGroupModal").modal('hide');
						window.ShowAlert('warning', resources_Done, resources_SuccessfullySaved);
					} else {
						window.ShowAlert('warning', resources_Error, fixedError);
					}
				}
			});
		}
	});
	$('#deleteGroupBtn').click(function(){
		var index = $(".manage-group .list-group-item.active").index();
		ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function (){
			deleteGroup(groups[index].id);
		});
	});
	$('#dataTable_group_managements').on('click', '.delete_management_btn', function (e) {
		var row = dataTable_group_managements.row($(this).parents('tr'));
		var management = row.data();
		ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function (){
			var Ids = management['DKEY'];
			var index = $(".manage-group .list-group-item.active").index();
			var groupId = groups[index].id;
			var data = JSON.stringify({
    	        Ids: Ids,
    	        groupId : groupId
    	    });
			var url = 'MMSC?C=deleteGroupItem';
			$.ajax({
				type: 'POST',
				async: false,
				url: url,
				data: {data:  data},
				success: function (data) {
					if(data){
						window.ShowAlert('warning', resources_Done, resources_SuccessfullySaved);
						totalDataTableRecords = totalDataTableRecords - 1;
						dataTable_group_managements.page.info().recordsTotal = totalDataTableRecords;
						row.remove();
						dataTable_group_managements.draw('page');
					}
				}
			});
		});
	});
});

function buildGroupList(){
	$(".group-list").addClass("processing");
	$.ajax({
		type: "POST",
		async: false,
		url: "MMSC?C=getGroupList",
	    dataType: 'json',
		processData: true,
		encode: true,
		contentType: 'application/json; charset=utf-8',
	    success: function (result) {
	    	groups = result;
	    	$(".manage-group .list-group").empty();
	    	for(var i=0; i<result.length; i++){
	    		$(".manage-group .list-group").append('<a class="list-group-item list-group-item-action"><i class="fa fa-users"></i> '+result[i].text+'</a>');
	    	}
	    	$('#addGroupForm').trigger("reset");
	    	$(".group-list.processing").removeClass("processing");
	    }
	});
}
function addGroup(){
	var group_name_ar= $("#group_name_ar").val();
	var group_name_en= $("#group_name_en").val();
	
	if (group_name_ar =="" || group_name_en =="") {
		window.ShowAlert('error', resources_Error, resources_FillMandatoryFields);
	}else{
		var formTData = {
			group_name_ar: group_name_ar,
			group_name_en: group_name_en
		};
		$.ajax({
			type: "POST",
			async: false,
			url: "MMSC?C=addGroup",
			data: formTData,
		    success: function (result) {
		    	buildGroupList();
		    	$('#addGroupModal').modal('hide');
		    	$('#addGroupForm').trigger("reset");
		    }
		});
	}
}
function buildAssignToGroupDataTableColumnsDef(formTData) {
	totalDataTableRecords2 = "";
	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: formTData,
		success: function (data) {
			var jsonArray = [];
			for (var y = 0; y < data.ColumnsDef.length; y++) {
				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].width + 'px';
				jsonArray.push(obj);
			}
			if ($.fn.dataTable.isDataTable('#dataTables_assign_to_group')) {
				$('#dataTables_assign_to_group').DataTable().clear();
				$('#dataTables_assign_to_group').DataTable().destroy();
			}
			dataTables_assign_to_group = $('#dataTables_assign_to_group').DataTable({
				ordering: false,
				filter: false,
				language: {
					"url": language
				},
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				columnDefs: [
					{
						targets: 1,
						render: $.fn.dataTable.render.ellipsis(40, true)
					},
					{
						targets: 2,
						render: $.fn.dataTable.render.ellipsis(40, true)
					},{
						targets: 3,
						render: $.fn.dataTable.render.ellipsis(40, true)
					}
				],
				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,
				"scrollX": true,
				"ajax": {
					"url": "GetCTSRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
			                 "DBName"                : "",
			                 "TableName"             : "",
				             "NodeId"             	 : "",
				             "NodeName"				 : formTData.NodeName,
			            	 "delegationGctId"		 : "",
			            	 "delegatedDepartment"	 : "",
			                 "Where"         		 : formTData.Where,
				             "JSONCTS"				 : "true",
				             "Count"       			 : "no",
				             "FieldList"   			 : "min",
				             "totalDataTableRecords" : totalDataTableRecords2,
				             "iconsToDisplay"        : "0", 
				             "additionalWhere"       : "",
				             "DocCount"	        	 : "",
				             "LinkType" 			 : "both",
				             "TableType"		     : "Parent",
				             "auditOperation" 		 : "",
				             "auditToken" 		     : "",
				             "fromWhere"             :"",
				             "additionalFilter": searchFields,
						});
					}
				},
				select: {
					style: 'multi'
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords2 = json.totalDataTableRecords;
				}
			});
		}
	});
}
function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	var index = $(".manage-group .list-group-item.active").index();
	var GROUP_ID = groups[index];
	var Where = "DKEY NOT IN (SELECT ENTITY_ID FROM CTS_RC.CTS_GROUP_DETAILS WHERE GROUP_ID = "+GROUP_ID+" AND ENTITY_TYPE=1)";
	var formTData = {
		NodeName: 'MMSUSERS',
		Where: Where,
	};
	buildAssignToGroupDataTableColumnsDef(formTData);
}
function buildDataTableColumnsDef(formData){
	totalDataTableRecords = "";
	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: formData,
		success: function (data) {
			var jsonArray = [];
			for (var y = 0; y < data.ColumnsDef.length; y++) {
				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].width + 'px';
				jsonArray.push(obj);
			}
			var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "50px",
				title: "",
				render: function (data, type, row) {
					var buttons = '<button type="button" class="btn btn-danger btn-circle dtooltip delete_management_btn" data-original-title="'+resources_RemoveLink+'"><i class="fa fa-trash"></i></button>';
					return buttons;
				}
			};
			jsonArray.push(lastObject);
			if ($.fn.dataTable.isDataTable('#dataTable_group_managements')) {
				$('#dataTable_group_managements').DataTable().clear();
				$('#dataTable_group_managements').DataTable().destroy();
			}
			dataTable_group_managements = $('#dataTable_group_managements').DataTable({
				ordering: false,
				filter: false,
				language: {
					"url": language
				},
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				"scrollX": true,
				columnDefs: [
					{
						targets: 1,
						render: $.fn.dataTable.render.ellipsis(40, true)
					},
					{
						targets: 2,
						render: $.fn.dataTable.render.ellipsis(40, true)
					}
				],
				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,
				"ajax": {
					"url": "GetCTSRecords",
					"type": "POST",
					"data": function ( d ) {
						return $.extend( {}, d, {
							"DBName"                : "",
			                "TableName"             : "",
				            "NodeId"             	 : "",
				            "NodeName"              : formData.NodeName,
			            	"delegationGctId"		 : "",
			            	"delegatedDepartment"	 : "",
			                "Where"         		 : "GROUP_ID='" + formData.GROUP_ID + "'",
				            "JSONCTS"				 : "true",
				            "Count"       			 : "no",
				            "FieldList"   			 : "min",
				            "totalDataTableRecords" : totalDataTableRecords,
				            "iconsToDisplay"        : "0", 
				            "additionalFilter"		 : "",
				            "additionalWhere"       : "",
				            "DocCount"	        	 : "",
				            "LinkType" 			 : "both",
				            "auditOperation" 		 : "",
				            "auditToken" 		     : "",
				            "fromWhere"             :""
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
				},
				"fnDrawCallback": function (oSettings) {
					$('.dtooltip').tooltip({placement : 'right'});
				}
			});
		}
	});
}
function openEditGroup(){
	var index = $(".manage-group .list-group-item.active").index();
	$("#edit_group_name").val(groups[index].name);
	$("#edit_group_name_ar").val(groups[index].name_ar);
	$("#edit_group_name_en").val(groups[index].name_en);
}

function editGroup(){
	var edit_group_name_ar= $("#edit_group_name_ar").val();
	var edit_group_name_en= $("#edit_group_name_en").val();
	if (edit_group_name_ar =="" || edit_group_name_en =="") {
		window.ShowAlert('error', resources_Error, resources_FillMandatoryFields);
	}else{
		var index = $(".manage-group .list-group-item.active").index();
		var DKEY = groups[index].id;
		var formTData = {
			DKEY: DKEY,
			group_name_ar: edit_group_name_ar,
			group_name_en: edit_group_name_en,
		};
		$.ajax({
			type: "POST",
			async: false,
			url: "MMSC?C=editGroup",
			data: formTData,
		    success: function (result) {
		    	$('#editGroupModal').modal('hide');
		    	$('#editGroupForm').trigger("reset");
		    	buildGroupList();
		    	$(".group-table").fadeOut();
		    }
		});
	}
}
function deleteGroup(nodeId) {
	var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        groupId: nodeId
    })
	return $.ajax({
		type: "POST",
		async: false,
		url: "MMSC?C=deleteGroup",
		data: {data:  data},
	    success: function (result) {
	    	buildGroupList();
	    	$(".group-table").fadeOut();
	    }
	});
}