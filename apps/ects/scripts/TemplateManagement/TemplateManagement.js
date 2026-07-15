var ActionsUrlHidden = 'TemplateManagementServlet?C=';
var languageUrl = "";
var tableNodeName = 'CTS_TEMPLATE_GRID';
var roleTableNodeName = 'CTS_TEMPLATE_RIGHTS_GRID';
var table;
var rolesTable;
var totalDataTableRecords = "";
var rolesTotalDataTableRecords = "";
var searchFields = "";
var formData = {};
var rolesFormData = {};
var isCreatee;
var isReply;
var selectedId = 0;
var lang;
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  lang = "ar";
	  languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
}else{
	  lang = "en";
	  languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt";
}

$(document).ready(function () {
	document.getElementById("searchfield").value = '';
	searchFields = "";

	formData.NodeName = tableNodeName;	
	rolesFormData.NodeName = roleTableNodeName;
	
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
	
	$("#addTemplateFormId").submit(function (e) {
		e.preventDefault();
		if($('#CREATEE').is(':checked') || $('#REPLY').is(':checked')) {
			if ((($("#fileUploadInput").val() !== '' && $("#txt_BrowsedFileName").html() !== '') || selectedId > 0) && $("#TEMPLATE_NAME").val() !== "") {
				$('.ibox-content').addClass('sk-loading');
				var xhr = new XMLHttpRequest();
				var fd = new FormData();
				fd.append("DKEY", selectedId);
				fd.append("TEMPLATE_NAME", $("#TEMPLATE_NAME").val());
				fd.append("TYPE", $("#TYPE").is(":checked") ? 'C' : 'G');
				if($('#CREATEE').is(':checked')) {
					fd.append("CREATEE", 'true');
				//	fd.append("C_VIEW_NAME", $("#C_VIEW_NAME").val());
					fd.append("C_VIEW_NAME", 'CSFOLDER_INTERNAL_TEMP_AR');
					//fd.append("C_INCOMING", $("#C_INCOMING").is(":checked") ? 'true' : 'false');
					//fd.append("C_INTERNAL", $("#C_INTERNAL").is(":checked") ? 'true' : 'false');
					//fd.append("C_OUTGOING", $("#C_OUTGOING").is(":checked") ? 'true' : 'false');
					fd.append("C_APPEAR_ALL", $("#C_APPEAR_ALL").is(":checked") ? 'true' : 'false');
				}
				
				if($('#REPLY').is(':checked')) {
					fd.append("REPLY", 'true');
					fd.append("R_VIEW_NAME", $("#R_VIEW_NAME").val());
					fd.append("R_VIEW_NAME",'CSFOLDER_INTERNAL_REPLY_TEMP_AR');
				//	fd.append("R_INCOMING", $("#R_INCOMING").is(":checked") ? 'true' : 'false');
				//	fd.append("R_INTERNAL", $("#R_INTERNAL").is(":checked") ? 'true' : 'false');
				//	fd.append("R_OUTGOING", $("#R_OUTGOING").is(":checked") ? 'true' : 'false');
					fd.append("R_APPEAR_ALL", $("#R_APPEAR_ALL").is(":checked") ? 'true' : 'false');
				}
				fd.append("FilePath", document.getElementById('fileUploadInput').value);
				fd.append("fileToUpload", document.getElementById('fileUploadInput').files[0]);
			
				xhr.open("POST", selectedId > 0 ?ActionsUrlHidden + 'edittemplate' : ActionsUrlHidden + 'SaveTemplate');
				xhr.onreadystatechange = function() {
					
					if (xhr.readyState == 4 && xhr.status == 200) {
						$('.ibox-content').removeClass('sk-loading');
						$("#addTemplateModal").modal('hide');
						Swal.fire({
							title: '${tr.TemplateSaved}',
							text: '${tr.TemplateSavedSuccessfully}',
							showCloseButton: true,
							confirmButtonText: '${tr.Resource_OK}',
							icon: 'success'
						});
						$('#dataTables-cts').DataTable().clear();
						$('#dataTables-cts').DataTable().destroy();
						buildDataTableColumnsDef(formData);
					}
				}
				xhr.send(fd);
			}
			else{
				Swal.fire({
					title: '${tr.Warning}',
					text: '${tr.ChooseFileAndTemplateName}',
					showCloseButton: true,
					confirmButtonText: '${tr.Resource_OK}',
					icon: 'warning'
				});
			}
		}
		else{
			Swal.fire({
				title: '${tr.Warning}',
				text: '${tr.ChooseCreateOrReply}',
				showCloseButton: true,
				confirmButtonText: '${tr.Resource_OK}',
				icon: 'warning'
			});
		}
	});
	
	$('#dataTables-cts').on('click', '.edit_btn', function (e) {
	debugger;
		var row = table.row($(this).parents('tr'));
		selectedId = row.data().DKEY;
		
		$.ajax({
			type: "POST",
			url: ActionsUrlHidden + "gettemplatebyid&id=" + selectedId
		}).then(function (result) {
			
			var template = result.template;
			debugger;
			$("#addTemplateModal").modal('show');
			$("#TEMPLATE_NAME").val(template.TEMPLATE_NAME);
			$("#txt_BrowsedFileName").text(template.DOCNAME);
		//	$("#C_VIEW_NAME").val(template.C_VIEW_NAME);
		//	$("#R_VIEW_NAME").val(template.R_VIEW_NAME);
			
			if(template.TYPE == "C"){
				$("#TYPE").trigger("click")
			}

			if(template.CREATEE == "true"){
				$("#CREATEE").prop("checked", true);
			}
			
			if(template.REPLY == "true"){
				$("#REPLY").prop("checked", true);
			}
			
			/*if(template.C_INCOMING == "true"){
				$("#C_INCOMING").trigger("click")
			}
			
			if(template.C_INTERNAL == "true"){
				$("#C_INTERNAL").trigger("click")
			}
			
			if(template.C_OUTGOING == "true"){
				$("#C_OUTGOING").trigger("click")
			}*/
			
			if(template.C_APPEAR_ALL == "true"){
				$("#C_APPEAR_ALL").trigger("click")
			}
			
			/*if(template.R_INCOMING == "true"){
				$("#R_INCOMING").trigger("click")
			}
			
			if(template.R_INTERNAL == "true"){
				$("#R_INTERNAL").trigger("click")
			}
			
			if(template.R_OUTGOING == "true"){
				$("#R_OUTGOING").trigger("click")
			}*/
			
			if(template.R_APPEAR_ALL == "true"){
				$("#R_APPEAR_ALL").trigger("click")
			}
			
			
		}).fail(function (xhr) {
			alert(xhr);
		});
	});
	
	$('#dataTables-cts').on('click', '.delete_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var template = row.data();

		Swal.fire({
			title: '${tr.ConfirmDeleteTemplate}',
			text: '${tr.Undone}',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: '${tr.ConfirmButton}',
			cancelButtonText: '${tr.CancelButton}',
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {
				
				$.ajax({
					type: "POST",
					url: ActionsUrlHidden + "deletetemplate&id=" + template.DKEY
				}).then(function (result) {
				
					if(result == "true"){
						
						Swal.fire({
							title: '${tr.TemplateDeleted}',
							text: '${tr.TemplateDeletedSuccessfully}',
							showCloseButton: true,
							confirmButtonText: '${tr.ConfirmButton}',
							icon: 'success'
						});
						
						$('#dataTables-cts').DataTable().clear();
						$('#dataTables-cts').DataTable().destroy();
						buildDataTableColumnsDef(formData);
					
					}else{
						
						Swal.fire({
							title: '${tr.Error}',
							text: '${tr.Repeat}',
							icon: 'error',
							confirmButtonText: '${tr.ConfirmButton}',
							allowOutsideClick: false
						});
					}
					
				}).fail(function (xhr) {
					alert(xhr);
				});
			}
		})
	});

	
	$('#dataTables-cts').on('click', '.assign_roles_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var template = row.data();
		selectedId = template.DKEY;
		isCreatee = template.CREATEE;
		isReply = template.REPLY;
		$("#departmentsList").val(null).trigger('change');
		$("#inherit").prop('checked', false);
		$("#assignRolesModal").modal('show');
		fillDepartments();
		if ($.fn.dataTable.isDataTable('#dataTables-roles')) {
			$('#dataTables-roles').DataTable().clear();
			$('#dataTables-roles').DataTable().destroy();
		}
		buildRolesDataTableColumnsDef(rolesFormData);
	});
	
	$("#assignRolesFormId").submit(function (e) {
		e.preventDefault();
		if($("#departmentsList").val() == "") {
			Swal.fire({
				title: '${tr.Warning}',
				text: '${tr.PleaseChooseDepartment}',
				showCloseButton: true,
				confirmButtonText: '${tr.Resource_OK}',
				icon: 'warning'
			});
		}
		else {
			$('.ibox-content').addClass('sk-loading');
			$.ajax({
				type: "POST",
				url: ActionsUrlHidden + "assignroles&templateId=" + selectedId + "&roleName=" + $("#departmentsList").val() + "&inherit=" + $("#inherit").is(':checked') + "&isCreatee=" + isCreatee + "&isReply=" + isReply
			}).then(function (result) {
				$('.ibox-content').removeClass('sk-loading');
				$("#assignRolesModal").modal('hide');
				if(result == "success") {
					Swal.fire({
						title: '${tr.RolesAssigned}',
						text: '${tr.RolesAssignedSuccessfully}',
						showCloseButton: true,
						confirmButtonText: '${tr.Resource_OK}',
						icon: 'success'
					});
				}
				else {
					Swal.fire({
						title: '${tr.Error}',
						text: '${tr.CallFailed}',
						icon: 'error',
						confirmButtonText: '${tr.Resource_OK}',
						allowOutsideClick: false
					});
				}
			}).fail(function (xhr) {
				alert(xhr);
			});
		}
	});
	
	$('#dataTables-roles').on('click', '.delete_role_btn', function (e) {
		var row = rolesTable.row($(this).parents('tr'));
		var role = row.data();

		Swal.fire({
			title: '${tr.ConfirmDeleteDepartment}',
			text: '${tr.Undone}',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: '${tr.Resource_OK}',
			cancelButtonText: '${tr.CancelButton}',
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {
				
				$.ajax({
					type: "POST",
					url: ActionsUrlHidden + "deleterole&id=" + role.DKEY
				}).then(function (result) {
					Swal.fire({
						title: '${tr.DepartmentDeleted}',
						text: '${tr.DepartmentDeletedSuccessfully}',
						showCloseButton: true,
						confirmButtonText: '${tr.Resource_OK}',
						icon: 'success'
					});
					
					$('#dataTables-roles').DataTable().clear();
					$('#dataTables-roles').DataTable().destroy();
					buildRolesDataTableColumnsDef(rolesFormData);
				}).fail(function (xhr) {
					alert(xhr);
				});
			}
		})
	});
	
	
	$("#addTemplateModal").on('show.bs.modal', function () {
		clearForm();
	});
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
				title: '${tr.Procedures}',
				render: function (data, type, row) {
					var buttons = "";
					
					buttons += '<button type="button" class="btn btn-info btn-circle  assign_roles_btn" title="${tr.AssignRoles}"><i class="fa fa-check"></i></button>' +
							   '<button type="button" class="btn btn-success btn-circle  edit_btn" title="${tr.EditTemplateManagement}"><i class="fa fa-pencil"></i></button>' +
							   '<button type="button" class="btn btn-danger btn-circle  delete_btn" title="${tr.Delete Template}"><i class="fa fa-trash"></i></button>';
													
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
							"Where": "",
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

function addNewTemplate(tempId) {
	
	selectedId = tempId;	
	clearUploadForm();
}

function serializeFormJSON(form) {
debugger;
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

function clearFileName() {
    $("#txt_BrowsedFileName").html("");
}

function clearUploadForm() {
	$("#fileUploadInput").val('');
	if($("#fileInputDiv").hasClass("fileinput-exists")) {
		$("#fileInputDiv").removeClass("fileinput-exists");
		$("#fileInputDiv").addClass("fileinput-new");
	}
	clearFileName();
}

function clearFileNameEdit() {
    $("#txt_BrowsedFileName_edit").html("");
}

function clearUploadFormEdit() {
	$("#fileUploadInput_edit").val('');
	if($("#fileInputDiv_edit").hasClass("fileinput-exists")) {
		$("#fileInputDiv_edit").removeClass("fileinput-exists");
		$("#fileInputDiv_edit").addClass("fileinput-new");
	}
	clearFileNameEdit();
}

function fillDepartments() {
	if($("#departmentsList").length != 0)
		return;
	
	var add = new LinkControl(window,document);
	add.setCtrlType('autocomplete');
	add.setLinkType('autocomplete');
	add.setName('departmentsList');
	add.setParent($("#departmentsDiv"));
	add.setDBName('CTS');
	add.setTableName('CTS_ROLE_ORG_LAN');
	add.setSrcFields('ROLENAME_AR');
	add.setReturnField('ROLE_NAME');
	add.initiate();
}

function buildRolesDataTableColumnsDef(rolesFormData) {

	rolesTotalDataTableRecords = "";
	var rolesWhereCondition = " TEMPLATE_ID = '" + selectedId + "'";

	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: rolesFormData,
		success: function (data) {
			var jsonArray = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {
				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].Width;
				if(lang === "ar") {
				    obj.render = function (data, type, row) {
				        if (data === true || data === "true") {
				            return "\u0646\u0639\u0645"; // نعم
				        } 
				        if (data === false || data === "false" || data == null) {
				            return "\u0644\u0627"; // لا
				        }
				        return data; // أي قيمة ثانية تعرض كما هي
				    };
				}
				jsonArray.push(obj);

				
			}
			
			var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "100px",
				title: '${tr.Procedures}',
				render: function (data, type, row) {
					var buttons = "";
					
					buttons += '<button type="button" class="btn btn-danger btn-circle dtooltip delete_role_btn" data-original-title="${tr.Delete}"><i class="fa fa-trash"></i></button>';
													
					return buttons;
				}
			};
			jsonArray.push(lastObject);
			
			if ($.fn.dataTable.isDataTable('#dataTables-roles')) {
				$('#dataTables-roles').DataTable().clear();
				$('#dataTables-roles').DataTable().destroy();
			}
			debugger;
			rolesTable = $('#dataTables-roles').DataTable({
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
							"NodeName": rolesFormData.NodeName,
							"Count": "no",
							"JSONCTS": "true",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": rolesTotalDataTableRecords,
							"additionalFilter": "",
							"LinkType": "both",
							"TableType": "Parent",
							"Where": rolesWhereCondition,
							"OrderBy" : "DKEY DESC"
						});
					}
				},
				"initComplete": function (settings, json) {
					rolesTotalDataTableRecords = json.rolesTotalDataTableRecords;
				},
				"fnDrawCallback": function (oSettings) {
		            $('.dtooltip').tooltip({placement : 'right'});
				},
				createdRow: function ( row, data, index ) {
					
				},
				"columnDefs": [{
					
				}]
			});
		}
	});
}



function clearForm() {

	$('#addTemplateFormId .js-switch').each(function () {
		if($(this).is(':checked')){
			$(this).trigger("click")
		}
	});
	
	document.getElementById("addTemplateFormId").reset();
	clearUploadForm();
}
$(".modal").on('shown.bs.modal', function(){
	$(document).off('focusin.modal');
});