
/*$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
var language = document.getElementById("LanguageIdHidden").value; */
var NonArcivedAttachmentsList = [];
var nonArcivedTypes = [];
var table = '';
var actionUrl = 'WorkspaceServlet?C=';


function viewNonArcievedAttachments() {
	if($("#LoadNonArchivedHidden").val()=="yes"){
		$('.transaction_data').addClass('sk-loading');
      if ($.fn.dataTable.isDataTable('#NonArchivedAttachmentTable')) {
			$('#NonArchivedAttachmentTable').DataTable().clear();
			$('#NonArchivedAttachmentTable').DataTable().destroy();
		}

		$('#nonArchived_quantity').val('');
		$('#nonArchived_description').val('');
		$('#NonArcivedTypes').val(1);
		$('#NonArcivedTypes').trigger('change');
		$("#nonArchived_quantity").on("input", function() {
		    this.value = this.value.replace(/[^0-9.]/g, '');     // remove non-numeric and non-dot
		    if ((this.value.match(/\./g) || []).length > 1) {    // allow only one dot
		        this.value = this.value.substring(0, this.value.lastIndexOf("."));
		    }
		});
		if(nonArcivedTypes.length == 0) {
			$.ajax({
				url : actionUrl+ 'gettypes',
				type: "POST",
				cache : false
			}).then(function(data) {
				nonArcivedTypes = data;
				for (var i = 0; i < data.length; i++) {
					var type = data[i].Text;
//					// if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
						type = data[i].TextAr;
//					}		
					var o = new Option(type, data[i].Value);
					$(o).html(type);
					$("#NonArcivedTypes").append(o);
				}
				
				for (var i = 0; i < data.length; i++) {
					var type = data[i].Text;
//						// if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
					type = data[i].TextAr;
//							}					
					var o = new Option(type, data[i].Value);
					$(o).html(type);
					$("#edit_nonArchived_type").append(o);
				}	
			}).fail(function(error) {
				Swal.fire({
					title: resources_error,
					text: resources_CallFailed,
					icon: 'error',
					confirmButtonText: resources_ok,
					allowOutsideClick: false
				});
      		});
		}
		
		NonArcivedAttachmentsList = [];
		var data = {
			token: $("#TokenHidden").val(),
			docId: $('#DocumentIdHidden').val()
		};
		
		$.ajax({
			url: actionUrl + 'GetOtherAttachments',
			type: "POST",
			data: data,
			processData: true
		}).then(function (result) {
			var rslt = result.GetOtherAttachmentsResult;
			
			for (var i = 0; i < rslt.length; i++) {
				NonArcivedAttachmentsList.push({ Type: rslt[i].Type.TextAr, Quantity: rslt[i].Quantity,  Description: rslt[i].Description, Id: rslt[i].Id });
			}
			
			viewNonArchivedAttachmentTable();
			$("#LoadNonArchivedHidden").val("no");
			$('.transaction_data').removeClass('sk-loading');
		});
     
	}
}

function viewNonArchivedAttachmentTable() {

	var display = "";

	if (MenuMode == "Inbox") {
		if (globalRow.ACCEPTED == "1") {
			display = "block";
		} else {
			display = "none";
		}
	} else if (MenuMode == "Created") {
		display = "block";
	} else {
		display = "none";
	}

	var columns = [{
			data: "Type",
			title: nonar_type,
			width: "100px"
		},
		{
			data: "Quantity",
			title: nonar_quantity,
			width: "50px"
		},
		{
			data: "Description",
			title: nonar_desc,
			width: "200px"
		}
	];

	if (display == "block") {

		columns.push({
			data: "Id",
			title: resources_procedures,
			width: "300px",
			render: function (Id) {
				if (display == "block") {
					return '<a id="' + Id + '" href="#editNonAcrivedAttachment" onclick="viewNonArchivedAttachment(' + Id + ');" class="editBtn" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="' + new_corr_update + '"></i></a>' +
						'<a id="' + Id + '" href="#" onclick="deleteNonArchivedAttachement(' + Id + ');" class="deleteBtn" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="' + del_delete + '"></i></a>';
				} else {
					return '';
				}
			}
		});
	}


	table = $('#NonArchivedAttachmentTable').DataTable({
		language: {
			"url": "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt"
		},
		destroy: true,
		pageLength: 10,
		responsive: true,
		dom: '<"html5buttons"B>lTfgitp',
		ordering: false,
		filter: false,
		//=============================
		data: NonArcivedAttachmentsList,
		columns: columns,
		columnDefs: [ 
			{
				targets: 1,
				render: function ( data, type, row ) {
					return data.length > 7 ? data.substr(0, 6) + '�' : data;
				}
			},
			{
				targets: 2,
				render: function ( data, type, row ) {
					return data.length > 18 ? data.substr(0, 18) + '�' : data;
				}
			}
		]
	});
}

function addNonArchivedAttachment() {
debugger;
	if ($('#nonArchived_quantity').val()) {

		var typeText = $('#NonArcivedTypes option:selected').text();
		if (isNonArchivedTypeExists(typeText)) {
			Swal.fire({
				title: new_corr_warning,
				text: resources_type_found || "This attachment type already exists.",
				icon: 'warning',
				confirmButtonText: resources_ok
			});
			return;
		}


		var data = {
			token: $("#TokenHidden").val(),
			quantity: $('#nonArchived_quantity').val(),
			description: $('#nonArchived_description').val(),
			docId: $('#DocumentIdHidden').val(),
			transferId: $('#TransferIdHidden').val(),
			type: $('#NonArcivedTypes').find(":selected").val()
		};
		var url = actionUrl + 'AddOtherAttachment';

		$.ajax({
			url: url,
			type: "POST",
			data: data
		}).then(function (result) {
			$('#nonArchived_quantity').val('');
			$('#nonArchived_description').val('');
			$('#NonArcivedTypes').val(0);
			$('#NonArcivedTypes').trigger('change');

			$("#LoadNonArchivedHidden").val("yes");
			viewNonArcievedAttachments();
			$('#showScreen7').click();

			Swal.fire({
				title: new_corr_scss_title,
				text: new_corr_scss_desc,
				icon: 'success',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
		});

	} else {
		Swal.fire({
			title: resources_error,
			text: resources_fill_required_fields,
			showCloseButton: true,
			confirmButtonText: resources_ok,
			icon: 'warning'
		});
	}
}

function editNonArchivedAttachment() {
	debugger;
	
	$("#edit_nonArchived_quantity").on("input", function() {
	    this.value = this.value.replace(/[^0-9.]/g, '');     // remove non-numeric and non-dot
	    if ((this.value.match(/\./g) || []).length > 1) {    // allow only one dot
	        this.value = this.value.substring(0, this.value.lastIndexOf("."));
	    }
	});
	
	
	

	if ($('#edit_nonArchived_quantity').val()) {
		
		
		var typeText = $('#edit_nonArchived_type option:selected').text();
		var currentId = $('#edit_nonArchived_id').val();

		if (isNonArchivedTypeExistsForEdit(typeText, currentId)) {
			Swal.fire({
				title: new_corr_warning,
				text: resources_type_found || "This attachment type already exists.",
				icon: 'warning',
				confirmButtonText: resources_ok
			});
			return;
		}
		
		
		
		var data = {
			token: $("#TokenHidden").val(),
			quantity: $('#edit_nonArchived_quantity').val(),
			description: $('#edit_nonArchived_description').val(),
			id: $('#edit_nonArchived_id').val(),
			type: $('#edit_nonArchived_type').find(":selected").val(),
			docId: $('#DocumentIdHidden').val(),
			transferId: $('#TransferIdHidden').val(),
		};

		var url = actionUrl + 'EditOtherAttachment';

		$.ajax({
			url: url,
			type: "POST",
			data: data,
			processData: true
		}).then(function (result) {

			$("#LoadNonArchivedHidden").val("yes");
			viewNonArcievedAttachments();
			$('#showScreen7').click();

			$('#editNonAcrivedAttachment').modal('toggle');

			Swal.fire({
				title: new_corr_scss_title,
				text: new_corr_scss_desc,
				icon: 'success',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});

		});
	} else {
		Swal.fire({
			title: resources_error,
			text: resources_fill_required_fields,
			showCloseButton: true,
			confirmButtonText: resources_ok,
			icon: 'warning'
		});
	}
}

function viewNonArchivedAttachment(id) {

	for (var i = 0; i < NonArcivedAttachmentsList.length; i++) {
		if (NonArcivedAttachmentsList[i].Id == id) {
			$('#edit_nonArchived_quantity').val(NonArcivedAttachmentsList[i].Quantity);
			$('#edit_nonArchived_description').val(NonArcivedAttachmentsList[i].Description);
			$('#edit_nonArchived_id').val(NonArcivedAttachmentsList[i].Id);

			for (var j = 0; j < nonArcivedTypes.length; j++) {
				if (nonArcivedTypes[j].TextAr == NonArcivedAttachmentsList[i].Type) {

					$('#edit_nonArchived_type').val(nonArcivedTypes[j].Value);
					$('#edit_nonArchived_type').trigger('change');
				}
			}
		}
	}
}

function deleteNonArchivedAttachement(id) {

	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: resources_yes,
		cancelButtonText: resources_no,
		showLoaderOnConfirm: true,
		preConfirm: function () {
			return new Promise(function (resolve, reject) {

				if (resolve) {
					var data = {
						token: document.getElementById("TokenHidden").value,
						id: id
					};

					$.ajax({
						url: actionUrl + 'DeleteOtherAttachment',
						type: "POST",
						data: data,
						processData: true
					}).then(function (result) {
						$("#LoadNonArchivedHidden").val("yes");
						viewNonArcievedAttachments();
						$('#showScreen7').click();

						Swal.fire({
							title: new_corr_scss_title,
							text: new_corr_scss_desc,
							icon: 'success',
							confirmButtonText: resources_ok,
							allowOutsideClick: false
						});
					});
				}
			});
		},
	});
}
function isNonArchivedTypeExists(typeId) {
	var exists = false;

	$("#NonArchivedAttachmentTable tbody tr").each(function () {
		var existingType = $(this).find("td").eq(0).text().trim();
			if (existingType == typeId) {
			exists = true;
			return false;
		}
	});

	return exists;
}
function isNonArchivedTypeExistsForEdit(typeId, currentId) {
	debugger;
	var exists = false;

	$("#NonArchivedAttachmentTable tbody tr").each(function () {
		var rowId = $(this).find(".editBtn").attr("id");
		var existingType = $(this).find("td").eq(0).text().trim();

		if (rowId != currentId && existingType == typeId) {
			exists = true;
			return false;
		}
	});

	return exists;
}

