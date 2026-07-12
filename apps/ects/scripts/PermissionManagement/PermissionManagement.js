var ActionsUrlHidden = 'RequestOriginalServlet?C=';
var languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var tableNodeName = 'CSPERMISSIONS_GRID';
var table;
var jsonArray = [];
var totalDataTableRecords = "";
var searchFields = "";
var formData = {};
var isSolrReady = '';
var rownNum = -1;
var whereCondition = "";
var privacies = [];
var secrecies = [];
var selectedId;

var lang;
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  lang = "ar";
}else{
	  lang = "en";
}

$(document).ready(function () {
	document.getElementById("searchfield").value = '';
	searchFields = "";

	formData.NodeName = tableNodeName;
	formData.roleId = $("#UserDepartmentId").val();
	
	buildDataTableColumnsDef(formData)
	
	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	
	// Change Size
    $("#increase").click(function(){
        $('.table-responsive').css({'font-weight': "bold", "font-size": "14px"});
        $('.sub_tbl').css({'font-weight': "bold", "font-size": "14px"});
        return false;
    });

    $("#decrease").click(function(){
        $('.table-responsive').css({'font-weight': "normal", "font-size": "13px"});
        $('.sub_tbl').css({'font-weight': "normal", "font-size": "12px"});
        return false;
    });
	
	$("#permissionsFormId").submit(function (e) {
		e.preventDefault();

		var formJson = serializeFormJSON($(this));

		$.ajax({
			type: "POST",
			url: 'PermissionServlet?C=SavePermission',
			data: formJson,
			success: function (data) {
				$("#permissionsModal").modal('hide');
				
				Swal.fire({
					title: resources_Permission_Saved,
					text: resources_Permission_Saved_Successfully,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});
				
				$('#dataTables-cts').DataTable().clear();
				$('#dataTables-cts').DataTable().destroy();
				buildDataTableColumnsDef(formData);
			}
		});
	});
	
	$("#editPermissionsFormId").submit(function (e) {
		e.preventDefault();

		var updateUsersPermissions = false;
		var formJson = serializeFormJSON($(this));
		formJson.DKEY = selectedId;

		Swal.fire({
			title: resources_Wanna_Update_Users_Permissions,
			text: new_corr_fire_desc,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonText: new_corr_yes,
			cancelButtonText: new_corr_no,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function (result) {
			if (result.value) {
				updateUsersPermissions = true;
			}
			formJson.updateUsersPermissions = updateUsersPermissions
			$.ajax({
				type: "POST",
				url: 'PermissionServlet?C=EditPermission',
				data: formJson,
				success: function (data) {
					$("#editPermissionsModal").modal('hide');
					
					Swal.fire({
						title: resources_Permission_Saved,
						text: resources_Permission_Saved_Successfully,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
					
					$('#dataTables-cts').DataTable().clear();
					$('#dataTables-cts').DataTable().destroy();
					buildDataTableColumnsDef(formData);
				}
			});
		})
	});
	
	$('#dataTables-cts').on('click', '.edit_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var permission = row.data();
		selectedId = permission.DKEY;
		
		$.ajax({
			type: "POST",
			url:"PermissionServlet?C=getpermissionbyid&id=" + permission.DKEY
		}).then(function (result) {
			debugger;
			var permission = result.permission;
			console.log(permission);
			$("#editPermissionsModal").modal('show');
			clearEditPermissionForm();
			$("#PERMISSION_NAME_edit").val(permission.PERMISSION_NAME);
			$("#PRIVACY_edit").val(permission.PRIVACY).trigger('change');
//			$("#SECRECY_edit").val(permission.SECRECY).trigger('change');
			if(permission.STRUC_RECEIVER == "1"){
				$("#STRUC_RECEIVER_edit").trigger("click")
			}
			if(permission.STRUC_SENDER == "1"){
				$("#STRUC_SENDER_edit").trigger("click")
			}
			if(permission.ACTIVE == "1"){
				$("#ACTIVE_edit").trigger("click")
			}
			if(permission.IS_MANAGER == "1"){
				$("#IS_MANAGER_edit").trigger("click")
			}
			if(permission.IS_PERMISSION_MANAGER == "1"){
				$("#IS_PERMISSION_MANAGER_edit").trigger("click")
			}
			if(permission.CREATE_OUTGOING == "1"){
				$("#CREATE_OUTGOING_edit").trigger("click")
			}
			if(permission.CREATE_INCOMING == "1"){
				$("#CREATE_INCOMING_edit").trigger("click")
			}
			if(permission.CREATE_CIRCULAR == "1"){
				$("#CREATE_CIRCULAR_edit").trigger("click")
			}
			if(permission.VIEW_ATTACHMENT == "1"){
				$("#VIEW_ATTACHMENT_edit").trigger("click")
			}
			if(permission.MANAGECORRESPONDENCE == "1"){
				$("#MANAGECORRESPONDENCE_edit").trigger("click")
			}
			if(permission.IS_PRINT_PERMISSION == "1"){
				$("#IS_PRINT_PERMISSION_edit").trigger("click")
			}
			if(permission.WITHOUT_PRINT_WATERMARK == "1"){
				$("#WITHOUT_PRINT_WATERMARK_edit").trigger("click")
			}
			if(permission.IS_SEND_OUTGOING == "1"){
				$("#IS_SEND_OUTGOING_edit").trigger("click")
			}
		}).fail(function (xhr) {
			alert(xhr);
		});
	});
	
	$('#dataTables-cts').on('click', '.delete_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var permission = row.data();

		Swal.fire({
			title: resources_ConfirmDeletePermission,
			text: resources_Undone,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: resources_yes,
			cancelButtonText: resources_no,
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {
				
				$.ajax({
					type: "POST",
					url:"PermissionServlet?C=deletepermission&id=" + permission.DKEY
				}).then(function (result) {
					Swal.fire({
						title: resources_Permission_Deleted,
						text: resources_Permission_Deleted_Successfully,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
					
					$('#dataTables-cts').DataTable().clear();
					$('#dataTables-cts').DataTable().destroy();
					buildDataTableColumnsDef(formData);
				}).fail(function (xhr) {
					alert(xhr);
				});
			}
		})
	});
	
	fillPrivacies("PRIVACY", "privacyDiv");
//	fillSecrecies("SECRECY", "secrecyDiv");
	
	fillPrivacies("PRIVACY_edit", "privacyDiv_edit");
//	fillSecrecies("SECRECY_edit", "secrecyDiv_edit");
});

function buildDataTableColumnsDef(formData) {

	totalDataTableRecords = ""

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
				obj.width = data.ColumnsDef[y].Width;
				jsonArray.push(obj);
			}
			
			var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "100px",
				title: resources_procedures,
				render: function (data, type, row) {
					var buttons = "";
					
					buttons += '<button type="button" class="btn btn-success btn-circle dtooltip edit_btn" data-original-title="' + resources_edit + '"><i class="fa fa-pencil"></i></button>' +
							   '<button type="button" class="btn btn-danger btn-circle dtooltip delete_btn" data-original-title="' + resources_Delete + '"><i class="fa fa-trash"></i></button>';
													
					return buttons;
				}
			};
			jsonArray.push(lastObject);
			
			if ($.fn.dataTable.isDataTable('#dataTables-cts')) {
				$('#dataTables-cts').DataTable().clear();
				$('#dataTables-cts').DataTable().destroy();
			}

			table = $('#dataTables-cts').DataTable({
				ordering: false,
				filter: false,
				language: {
					"url": languageUrl
				},
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				buttons: [],
				"scrollX": true,
				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,
				
				"ajax": {
					"url": "GetCTSRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": formData.NodeName,
							"Count": "no",
							"JSONCTS": "true",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": totalDataTableRecords,
							"additionalFilter": searchFields,
							"LinkType": "both",
							"TableType": "Parent",
							"Where": whereCondition,
							"OrderBy" : "DKEY DESC"
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
				},
				"fnDrawCallback": function (oSettings) {
		            $('.dtooltip').tooltip({placement : 'right'});
				},
				createdRow: function ( row, data, index ) {
					if ( data.STRUC_SENDER == 1 ) {
						$('td', row).eq(3).text(new_corr_yes);
					} else {
						$('td', row).eq(3).text(new_corr_no);
					}
					if ( data.STRUC_RECEIVER == 1 ) {
						$('td', row).eq(4).text(new_corr_yes);
					} else {
						$('td', row).eq(4).text(new_corr_no);
					}
					if ( data.ACTIVE == 1 ) {
						$('td', row).eq(5).text(new_corr_yes);
					} else {
						$('td', row).eq(5).text(new_corr_no);
					}
					if ( data.IS_MANAGER == 1 ) {
						$('td', row).eq(6).text(new_corr_yes);
					} else {
						$('td', row).eq(6).text(new_corr_no);
					}
				},
				"columnDefs": [{
					
				}]
			});
		}
	});
}

function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}

function addNewPermission() {
	$("#PERMISSION_NAME").val('');
	$("#permissionsFormId .select2_normal").val('1').trigger('change');
	$('#permissionsFormId .js-switch').each(function () {
		if($(this).is(':checked')){
			$(this).trigger("click")
		}
	});
}

function clearEditPermissionForm() {
	$("#PERMISSION_NAME_edit").val('');
	$("#editPermissionsFormId .select2_normal").val('1').trigger('change');
	$('#editPermissionsFormId .js-switch').each(function () {
		if($(this).is(':checked')){
			$(this).trigger("click")
		}
	});
}

function fillPrivacies(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	
	if(privacies.length == 0)
	{
		$.ajax({
			url: 'CTSC?C=privacylist',
			async: false,
			success: function (result) {
				for (var i = 0; i < result.length; i++) {
					var privacy = result[i].TextAr;
					
					privacies.push({ id: result[i].Value, text: privacy });
				}
			}
		});
	}
	
	var controlObj = {
		"Type": "list",
		"DBName": "CTS",
		"TableName": "CTS_PRIVACY",
		"IdField": "DKEY",
		"TextField": "PRIVACY_NAME_AR",
		"values": privacies
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	if(values) {
		add.setValues(jsonArrayToHashmap(values));
	}
	add.setName(fieldId);
	add.setParent($("#" + parentId));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.initiate();
}

//function fillSecrecies(fieldId, parentId) {
//	if($('#' + fieldId).length != 0)
//		return;
//	
//	if(secrecies.length == 0)
//	{
//		$.ajax({
//			url: 'CTSC?C=GetSecrecies',
//			async: false,
//			success: function (result) {
//				for (var i = 0; i < result.length; i++) {
//					var secrecy = result[i].TextAr;
//					
//					secrecies.push({ id: result[i].Value, text: secrecy });
//				}
//			}
//		});
//	}
//	
//	var controlObj = {
//		"Type": "list",
//		"DBName": "CTS",
//		"TableName": "CTS_SECRECY",
//		"IdField": "DKEY",
//		"TextField": "NAME_AR",
//		"values": secrecies
//	}
//	
//	var values = controlObj.values != null ? controlObj.values : [];
//	var add = new LinkControl(window,document);
//	add.setCtrlType(controlObj.Type);
//	add.setLinkType(controlObj.Type);
//	if(values) {
//		add.setValues(jsonArrayToHashmap(values));
//	}
//	add.setName(fieldId);
//	add.setParent($("#" + parentId));
//	add.setIsMand("true");
//	add.setDBName(controlObj.DBName);
//	add.setTableName(controlObj.TableName);
//	add.setSrcFields(controlObj.IdField);
//	add.setReturnField(controlObj.TextField);
//	add.initiate();
//}

function serializeFormJSON(form) {

	var _serializeArray = $.fn.serializeArray;
	var results = _serializeArray.call(form);

	//Now, find all the checkboxes and append their "checked" state to the results.
	form.find('input[type=checkbox]').each(function (id, item) {
		var $item = $(item);
		var item_value = $item.is(":checked") ? 1 : 0;
		var item_name = $item.attr('name');
		var result_index = null;
		$.each(results, function (index, value) {
			if (value.name == item_name) {
				result_index = index;
			}
		});

		if (result_index != null) {
			// FOUND replace previous value
			results[result_index].value = item_value;
		} else {
			// NO value has been found add new one
			results.push({
				name: item_name,
				value: item_value
			});
		}
	});

	var object = {};
	$.each(results, function (index, item) {
		object[item.name] = item.value;
	});

	return object;

}
