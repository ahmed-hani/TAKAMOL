var languageUrl = "";
var tableNodeName = 'CTS_EXT_ORGANIZATION';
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
var idNum = 1;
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
    
	//save new external organization
    
	$("#newExternalOrganizationFormId").submit(function (e) {
		e.preventDefault();
		var formJson = serializeFormJSON($(this));
		debugger;
		var org_name_en = formJson.ORG_NAME;
		var org_name_ar =formJson.ORG_NAME_AR;

		if (org_name_ar.length > 0 && org_name_en.length > 0) {
		$.ajax({
			type: "POST",
			url: 'ExternalOrganizationServlet?C=SaveExternalOrganization', 
			data: formJson,
			success: function (data) {
				$("#newExternalOrganizationModal").modal('hide');
				
				Swal.fire({
					title: '${tr.ExternalOrganizationSaved}',
					text: '${tr.ExtOrganizationSavedSuccessfully}',
					showCloseButton: true,
					confirmButtonText: '${tr.Resource_OK}',
					icon: 'success'
				});
				
				$('#dataTables-cts').DataTable().clear();
				$('#dataTables-cts').DataTable().destroy();
				buildDataTableColumnsDef(formData);
			}
		});
			}else{
					Swal.fire({
							title:resources_error,
							text: resources_FillMandatoryFields,
							showCloseButton: true,
							confirmButtonText: '${tr.Resource_OK}',
							icon: 'error'
						});
						}
	});
// end 	save new external organization
	
	
//	save edit new external organization
	$("#editExternalOrganizationFormId").submit(function (e) {
		e.preventDefault();
		var formJson = serializeFormJSON($(this));
	
			$.ajax({
				type: "POST",
				url: "ExternalOrganizationServlet?C=EditExternalOrganization",
				data: formJson,
				success: function (data) {
					$("#editExternalOrganizationModal").modal('hide');
					
					Swal.fire({
						title: '${tr.ExternalOrganizationSaved}',
						text: '${tr.ExtOrganizationSavedSuccessfully}',
						showCloseButton: true,
						confirmButtonText: '${tr.Resource_OK}',
						icon: 'success'
					});
					
					$('#dataTables-cts').DataTable().clear();
					$('#dataTables-cts').DataTable().destroy();
					buildDataTableColumnsDef(formData);
				}
			});
			
	});
	
    // end save edit new external organization
	
	// Edit external organization

	$('#dataTables-cts').on('click', '.edit_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var externalorganization = row.data();
		dkey = externalorganization.DKEY;
		$("#editExternalOrganizationDivId").empty();
		document.getElementById("hiddenExtOrgDkey").value = dkey;
		$("#editExternalOrganizationModal .modal_item_name").text(externalorganization.ORG_NAME_AR);

		if (dkey != "") {

			var parentElement = document.getElementById("editExternalOrganizationDivId");

			var data = {
				DKEY: dkey,
				FolderView: 'CTS_EXT_ORGANIZATION_EDIT',
				DBName: 'CTS',
				UseFM: 'yes',
				UseDF: 'yes'
			};

			$.ajax({
				type: "POST",
				url: 'ShowOrganization',
				data: data,
				success: function (data) {
					var firstElem = [data[0], data[5]];
					var secondElem = [data[1], data[2]];
					var thirdElem = [data[3], data[4]];

					appendElements(firstElem, parentElement, idNum);
					appendElements(secondElem, parentElement, idNum);
					appendElements(thirdElem, parentElement, idNum);

				}
			});
		}
		$("#editExternalOrganizationModal").modal('show');

	});

	//Delete External Organization
	$('#dataTables-cts').on('click', '.delete_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var externalorganization = row.data();

		Swal.fire({
			title: '${tr.ConfirmDeleteExternalOrganization}',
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
					url:"ExternalOrganizationServlet?C=deleteexternalorganization&id=" + externalorganization.DKEY
				}).then(function (result) {
					Swal.fire({
						title:org_deleted_title,
						text: org_deleted,
						showCloseButton: true,
						confirmButtonText: '${tr.Resource_OK}',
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
				obj.width = data.ColumnsDef[y].width;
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
						
					//	buttons += '<button type="button" class="btn btn-success btn-circle dtooltip edit_btn" data-original-title="${tr.Edit}"><i class="fa fa-pencil"></i></button>' +
					//			   '<button type="button" class="btn btn-danger btn-circle dtooltip delete_btn" data-original-title="${tr.Delete}"><i class="fa fa-trash"></i></button>';
								   buttons += '<button type="button" class="btn btn-success btn-circle edit_btn" title="${tr.Edit}"><i class="fa fa-pencil"></i></button>' +
								              '<button type="button" class="btn btn-danger btn-circle delete_btn" title="${tr.Delete}"><i class="fa fa-trash"></i></button>';
					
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

function addNewExternalOrganization() {
	$("#EXTERNA_ORGANIZATION_NAME_AR").val('');
	$("#externalorganizationFormId .select2_normal").val('1').trigger('change');
	$('#externalorganizationFormId .js-switch').each(function () {
		if($(this).is(':checked')){
			$(this).trigger("click")
		}
	});
}

function clearEditExternalOrganizationForm() {
	$("#PERMISSION_NAME_edit").val('');
	$("#editExternalOrganizationFormId .select2_normal").val('1').trigger('change');
	$('#editExternalOrganizationFormId .js-switch').each(function () {
		if($(this).is(':checked')){
			$(this).trigger("click")
		}
	});
}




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

$("#newExternalOrganizationModal").on('show.bs.modal', function () {

	$("#newExternalOrganizationDivId").empty();

	var parentElement = document.getElementById("newExternalOrganizationDivId");

	var data = {
		FolderView: 'CTS_EXT_ORGANIZATION_NEW',
		DKEY: '0',
		DBName: 'CTS',
		UseFM: 'yes',
		UseDF: 'yes'
	};

	$.ajax({
		type: "POST",
		url: 'ShowOrganization',
		data: data,
		success: function (data) {
			var arr1 = [data[0], data[1]];
			var arr2 = [data[2], data[3]];
			var arr3 = [data[4], data[5], data[6]];

			appendElements(arr1, parentElement, idNum);
			appendElements(arr2, parentElement, idNum);
			appendElements(arr3, parentElement, idNum);
	
		}
	});
});


function appendElements(elements, parentElement, idNum, colsNum = 6) {

	var orderElement = new Array();

	var td1 = document.createElement("div");
	td1.className = "row";

	for (var i = 0; i < elements.length; i++) {

		var element = elements[i];

		if (element != null) {

			var td2 = document.createElement("div");
			td2.className = "col-lg-" + colsNum + " form-group";

			var label = document.createElement("label");
			label.innerHTML = element.name;

			if (element.isMand == 1)
				label.className = "required_mark";

			if (element.ctrltype == "text") {

				if (element.formType == "ES_TextArea") {

					var input = document.createElement("textarea");
					input.id = element.columnname + idNum;
					input.name = element.columnname;
					input.setAttribute("class", "form-control");
					input.setAttribute("rows", "5");

					if (element.isMand == 1)
						input.setAttribute("required", true);

					if (element.filleddata != "" && element.filleddata != null) {
						input.value = element.filleddata;
					} else {
						input.setAttribute("placeholder", '${tr.PleaseWrite} ' + element.name + ' ...');
					}

					td2.appendChild(label);
					td2.appendChild(input);
					orderElement[Number(element.order)] = td2;

				} else if (element.formType == "ES_TextBox") {

					var input = document.createElement("input");
					input.id = element.columnname + idNum;
					input.name = element.columnname;
					input.setAttribute("class", "form-control");

					if (element.isMand == 1)
						input.setAttribute("required", true);

					if (element.filleddata != "" && element.filleddata != null) {
						input.value = element.filleddata;
					} else {
						input.setAttribute("placeholder", '${tr.PleaseWrite} ' + element.name + ' ...');
					}

					td2.appendChild(label);
					td2.appendChild(input);
					orderElement[Number(element.order)] = td2;

				} else if (element.formType == "ES_CheckBox") {

					//td1.className = "row txt_switch";
					td2.className = "col-lg-" + colsNum + " form-group p-md";
					var input = document.createElement("input");
					input.setAttribute("type", "checkbox");
					input.setAttribute("id", element.columnname + idNum);
					input.setAttribute("name", element.columnname);
					input.className = 'js-switch';
					if (element.filleddata != "" && element.filleddata != null) {
						if (element.filleddata == "1" || element.filleddata == "true")
							input.setAttribute("checked", "checked");
					}

					label.setAttribute("for", element.columnname + +idNum);
					label.setAttribute("class", "form-check-label");
					td2.appendChild(input);
					td2.appendChild(label);
					orderElement[Number(element.order)] = td2;

					var switchery = new Switchery(input, {
						size: "small",
						color: "#1c84c6"
					});

				} else if (element.formType == "ES_Hidden") {

					var input = document.createElement("input");
					input.id = element.columnname + idNum;
					input.name = element.columnname;
					input.setAttribute("type", "hidden");
					input.value = element.filleddata;

					parentElement.appendChild(input);
				}
			} else if (element.ctrltype == "cts_addressbook") {

				td2.appendChild(label);

				var values = element.values != null ? element.values : "";
				var add = new AddressBookDynamic(window, document);
				add.setIsInternal(values.IsInternal);
				add.setIsMulti(values.IsMulti);
				add.setShowContacts(values.ShowContacts)
				add.setIsMand(element.isMand)
				add.setName(element.columnname);
				add.setId(element.columnname + idNum)
				add.setTranslatedName(element.name);
				add.setReadOnly(element.readOnly);
				add.setParent(td2);
				if (element.filleddata != "" && element.filleddata != null) {
					add.setObjectValue(element.filleddata);
				}
				add.initiate();

				orderElement[Number(element.order)] = td2;

			}
			if (element.ctrltype == "list" || element.ctrltype == "link") {

				td2.appendChild(label);

				var values = element.values != null ? element.values : "";
				var add = new LinkControl(window, document);
				add.setCtrlType(element.ctrltype);
				add.setLinkType('combo');
				if (values) {
					add.setValues(values);
				}

				if (element.filleddata != "" && element.filleddata != null) {

					add.setFilleddata(element.filleddata);
					add.setSelectedValues(element.filleddata);
				}

				add.setName(element.columnname);
				add.setParent(td2);
				add.setIsMand(element.isMand);
				add.initiate();
				orderElement[Number(element.order)] = td2;
			}
		}
	}

	orderElement.forEach(function (ele) {
		td1.appendChild(ele);
	});

	parentElement.appendChild(td1);

	idNum++;
}
