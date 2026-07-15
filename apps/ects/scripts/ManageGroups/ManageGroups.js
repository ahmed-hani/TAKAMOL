// var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var language = "";
var searchFields = "";
var mainSearchFields = "";
var mainFormData = {};
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
}else{
	  language = "apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt";
}
$(document).ready(function() {
	$("#searchfield").keypress(function (event) {
		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	
	$("#mainSearchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			MainSearchFields();
		}
	});
	
	
	
	
	
	
	// load treeview of groups
	buildTreeview();
    
	// delete group
	$('#deleteGroupBtn').click(function(){
		let node = $('#treeview_json').treeview(true).getSelected()[0];
		if(node) {
			Swal.fire({
				title: del_wanna_delete,
				text: false,
				icon: 'error',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: del_yes_delete,
				cancelButtonText: resources_DontDelete,
				showLoaderOnConfirm: true,
				preConfirm: function() {
					return new Promise(function(resolve) {
						deleteGroup(node.id);
						resolve();
					});
				},
				allowOutsideClick: function() { !Swal.isLoading() }
			}).then(function(result) {
				if (result.value) {
					//Node should be deleted in DB first by node['id'] then update the tree.
					$('.tree').treeview(true).removeNode(node);
					
					Swal.fire({
						title: del_deleted,
						text: false,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					})
				}
			});
		}
		else{
			Swal.fire({
				title: resources_ChooseNode,
				text: false,
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			})
		}
	});
	// =============================
	
	// delete management from group
	$('#dataTable_group_managements').on('click', '.delete_management_btn', function (e) {
		var row = dataTable_group_managements.row($(this).parents('tr'));
		var management = row.data();

		Swal.fire({
			title: resources_AskForDelete + resources_questionMark,
			text: management['NAME_AR'] ,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: resources_yes,
			cancelButtonText: resources_no,
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {
				
				var Ids = [];
				Ids.push(management['DKEY']);
				
				var data = JSON.stringify({
        	        token: $("#TokenHidden").val(),
        	        Ids: Ids,
        	        dbName:"CTS",
        	        tableName:"CTS_GROUP_DETAILS"
        	    });
				
        	    var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';

				$.ajax({
					type: 'POST',
					async: false,
					url: url,
					data: JSON.parse(data),
					dataType: 'json',
					processData: true,
					success: function (data) {
						
							Swal.fire({
								title: resources_done,
								text: false,
								icon: 'success',
								confirmButtonText: resources_ok,
								allowOutsideClick: false
							});

							totalDataTableRecords = totalDataTableRecords - 1;
							dataTable_group_managements.page.info().recordsTotal = totalDataTableRecords;

							row.remove();
							dataTable_group_managements.draw('page');
					}
				});
				
			}
		});
		
	});
	// =============================
	
	// load assign managements to group datatable
	$('#assignToGroup').on('click', function (e) {
		let node = $('#treeview_json').treeview(true).getSelected()[0];
		
		var GROUP_ID = node.id;
		var departmentId = document.getElementById("ctsDepartmentID").value;
		var ctsSchema = "${se.ctsSchema}";
		var portalSchema = "${se.portalSchema}";
//		if($("#DBType").val() == "sqlserver") {
//			ctsSchema = "BISHA_CTS.dbo";
//			portalSchema = "BISHA_PORTAL.dbo";
//		}
//		else {			
//			ctsSchema = "BISHA_CTS";
//			portalSchema = "BISHA_PORTAL";
//		}
		var Where = "DKEY NOT IN (SELECT ENTITY_ID FROM " + ctsSchema + ".CTS_GROUP_DETAILS WHERE GROUP_ID = "+GROUP_ID+" AND ENTITY_TYPE=1)"+
		            " AND DKEY IN (SELECT dkey FROM " + portalSchema + ".CSROLE WHERE IS_ACTIVE = 1";
            if("86" != departmentId)
    		{
    			Where += " AND DKEY != 250 "
    		}
    	  		Where +=	")";
    	  		
    	  		
		var formTData = {
			NodeName: 'CSROLE_MANAGE_GROUPS',
			Where: btoa(Where),
		};

		buildAssignToGroupDataTableColumnsDef(formTData);

	});

	$("#check_all").on('change', function () {
		if ($(this).is(':checked')) {
			dataTables_assign_to_group.rows().select();
		} else {
			dataTables_assign_to_group.rows().deselect();
		}
	});
	
	// save selected managements assigned to group
	$('#assignToGroupSave').on('click', function (e) {
		var node = $('#treeview_json').treeview(true).getSelected()[0];

		var columns = dataTables_assign_to_group.rows({
			selected: true
		}).data();
		
		var selectedManagementIds = [];

		$.each(columns, function (key, value) {
			selectedManagementIds[key] = (value['DKEY']);
		});

		if (selectedManagementIds.length <= 0) {
			swal.fire({
				icon: 'warning',
				text: resources_Select_One_Item_Atleast,
				confirmButtonText: resources_ok
			});
		} else {

			var data = {
		          token: $("#TokenHidden").val(),
		          groupId: node.id,
		          entityType: 1,
		          selectedEntities:selectedManagementIds
		    };
			
			$.ajax({
				type: 'POST',
				url: "OrganizationServlet?C=saveassigntogroup",
				data: JSON.stringify(data),
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function (data) {
					if (data.STATUS == "OK") {

						// refresh group managements datatable
						document.getElementById("mainSearchfield").value = '';
						mainSearchFields = "";
						let node = $('#treeview_json').treeview(true).getSelected()[0];
						mainFormData = {
							NodeName: 'GROUP_MGT',
							GROUP_ID: node.id,
						};
						buildDataTableColumnsDef(mainFormData);
						
						// close modal
						$("#assignToGroupModal").modal('hide');
						
						Swal.fire({
							title: resources_done,
							text: false,
							icon: 'success',
							confirmButtonText: resources_ok,
							allowOutsideClick: false
						});

					} else {
						Swal.fire({
							title: resources_error,
							text: resources_repeat,
							icon: 'error',
							confirmButtonText: resources_ok,
							allowOutsideClick: false
						});
					}
				}
			});

		}

	});
	//==================================
	
});

function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	let node = $('#treeview_json').treeview(true).getSelected()[0];
	
	var GROUP_ID = node.id;
	var departmentId = document.getElementById("ctsDepartmentID").value;
	var ctsSchema = "${se.ctsSchema}";
	var portalSchema = "${se.portalSchema}";
//	if($("#DBType").val() == "sqlserver") {
//		ctsSchema = "BISHA_CTS.dbo";
//		portalSchema = "BISHA_PORTAL.dbo";
//	}
//	else {			
//		ctsSchema = "BISHA_CTS";
//		portalSchema = "BISHA_PORTAL";
//	}
	var Where = "DKEY NOT IN (SELECT ENTITY_ID FROM " + ctsSchema + ".CTS_GROUP_DETAILS WHERE GROUP_ID = "+GROUP_ID+" AND ENTITY_TYPE=1)"+
	  			" AND DKEY IN (SELECT dkey FROM " + portalSchema + ".CSROLE WHERE IS_ACTIVE = 1 ";
	
		if("86" != departmentId)
		{
			Where += " AND DKEY != 250 "
		}
	  		Where +=	")";

	var formTData = {
		NodeName: 'CSROLE',
		Where: Where,
	};
	buildAssignToGroupDataTableColumnsDef(formTData);
}

function buildTreeview (){
    var tree = $('#treeview_json').treeview({
        emptyIcon: "fa fa-group",
        expandIcon: 'fa fa-folder',
        collapseIcon: 'fa fa-folder-open',
        showBorder:false,
        dataUrl: {
			type: "POST",
			url: "OrganizationServlet?C=getgrouptreenode",
			success: function (data) {
				setTimeout(function() {
					return data;
				}, 30);
			}
		},
        onNodeSelected: function(event, data) {
            //console.log(data);
        	document.getElementById("mainSearchfield").value = '';
			mainSearchFields = "";
			
        	SelectDeselectGroup("select", data);
        },
        onNodeUnselected: function(event, data) {
            //console.log(data);
        	document.getElementById("mainSearchfield").value = '';
			mainSearchFields = "";
			
        	SelectDeselectGroup("deselect", null);
        }
    });
}


function addGroup(){
	var group_name= $("#group_name").val();
	var group_name_ar= $("#group_name_ar").val();
	var group_name_en= $("#group_name_en").val();
	
	if (group_name =="" || group_name_ar =="" ) {
		Swal.fire({
			title: resources_error,
			text: resources_fill_required_fields,
			icon: 'error',
			confirmButtonText: new_corr_ok,
		})
	}else{
		var formTData = {
				group_name: group_name,
				group_name_ar: group_name_ar,
				group_name_en: group_name_en
			};
		
		var data = {group_name: group_name, group_name_ar:group_name_ar,group_name_en:group_name_en};
		$.ajax({
		    type: "POST",
		    url: "OrganizationServlet?C=addgroup",
		    data: data,
		    async: false,
		    dataType: 'json',
		    success: function (result) {
		    	buildTreeview();
		    	// close Modal
		    	$('#addGroupModal').modal('hide');
		    	// reset form fields
		    	$('#addGroupForm').trigger("reset");
		    }
		});
	}

}


function openEditGroup(){
	let node = $('#treeview_json').treeview(true).getSelected()[0];
	$("#edit_group_name").val(node.name);
	$("#edit_group_name_ar").val(node.name_ar);
	$("#edit_group_name_en").val(node.name_en);
}

function editGroup(){
	var edit_group_name= $("#edit_group_name").val();
	var edit_group_name_ar= $("#edit_group_name_ar").val();
	var edit_group_name_en= $("#edit_group_name_en").val();
	
	if (edit_group_name =="" || edit_group_name_ar =="") {
		Swal.fire({
			title: resources_error,
			text: resources_fill_required_fields,
			icon: 'error',
			confirmButtonText: new_corr_ok,
		});
	}else{
		let node = $('#treeview_json').treeview(true).getSelected()[0];
		var DKEY = node.id;
		var formTData = {
				DKEY: DKEY,
				group_name: edit_group_name,
				group_name_ar: edit_group_name_ar,
				group_name_en: edit_group_name_en
			};
			
			$.ajax({
				type: "POST",
				async: false,
				url: "OrganizationServlet?C=editgroup",
				data: JSON.stringify(formTData),
			    dataType: 'json',
				processData: true,
				
				encode: true,
				contentType: 'application/json; charset=utf-8',
				
			    success: function (result) {
			    	// reloda treeview
			    	buildTreeview();
			    	// close Modal
			    	$('#editGroupModal').modal('hide');
			    	// reset form fields
			    	$('#editGroupForm').trigger("reset");
			    	// refresh
			    	SelectDeselectGroup("deselect", null);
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
		url: "OrganizationServlet?C=deletegroup",
		data: JSON.parse(data),
	    dataType: 'json',
		processData: true,
	    success: function (result) {
	    	// Deleted
	    	SelectDeselectGroup("deselect", null);
	    }
	});
}

function SelectDeselectGroup(option, data) {
	// console.log(data);
	if(option == "select"){
		$(".transaction_data #groupMainName").text(data['text']);
        $(".modal_item_name").text(data['text']);
        //
        $('.transaction_data').removeClass('no_transaction');
        
        // generate datatable
		mainFormData = {
			NodeName: 'GROUP_MGT',
			GROUP_ID: data.id,
		};
		buildDataTableColumnsDef(mainFormData);
	}else{
		$(".transaction_data #groupMainName").text('');
	    $(".modal_item_name").text('');
	    //
	    $('.transaction_data').addClass('no_transaction');

	    // destroy datatable
		if ($.fn.dataTable.isDataTable('#dataTable_group_managements')) {
			$('#dataTable_group_managements').DataTable().clear();
			$('#dataTable_group_managements').DataTable().destroy();
		}
	}
}

function buildDataTableColumnsDef(formData) {
	//console.log(formData);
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
				title: resources_procedures,
				render: function (data, type, row) {
					var buttons = '<button type="button" class="btn btn-danger btn-circle dtooltip delete_management_btn" data-original-title="'+resources_RemoveFromGroup+'"><i class="fa fa-trash"></i></button>';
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
						render: $.fn.dataTable.render.ellipsis(20, true)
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
				             "additionalFilter"		 : mainSearchFields,
				             "additionalWhere"       : "",
				             "DocCount"	        	 : "",
				             "LinkType" 			 : "both",
				             "auditOperation" 		 : "",
				             "auditToken" 		     : "",
				             "fromWhere"             :""
			             } );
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
				pagingType: 'full',
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				columnDefs: [
					{
						targets: 1,
						render: $.fn.dataTable.render.ellipsis(20, true)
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

function MainSearchFields() {
	mainSearchFields = document.getElementById("mainSearchfield").value;
	buildDataTableColumnsDef(mainFormData);
}