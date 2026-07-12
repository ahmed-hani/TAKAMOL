var AttachmentPagesDetailsList = [];
var table = '';
var actionUrl = 'WorkspaceServlet?C=';

function viewAttachmentPagesDetails() {
	$('a[data-toggle="tab"]').on('shown.bs.tab', function (e) {
     	var target = $(e.target).attr("href")
     	if(target == "#screen-8") {
     		if($("#LoadAttachmentPagesDetailsHidden").val()=="yes"){
				$("#AttachmentPagesDetailsTable").find("tbody").empty();
				getAllAttachmentPagesDetails();
			}
		}
	});
}

function getAllAttachmentPagesDetails() {
	AttachmentPagesDetailsList = [];
	$("#LoadAttachmentPagesDetailsHidden").val("no");
	$('.transaction_data').addClass('sk-loading');
	var data = {
		token: $("#TokenHidden").val(),
		docId: $('#DocumentIdHidden').val()
	};
	
	$.ajax({
		url: actionUrl + 'GetAttachmentPagesDetails',
		type: "POST",
		data: data,
		processData: true
	}).then(function (result) {
		var rslt = result.GetAttachmentPagesDetails;
		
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

		if (rslt != "" && rslt.length > 0) {

			for (var i = 0; i < rslt.length; i++) {
				
				AttachmentPagesDetailsList.push({ 
					Id: rslt[i].Id ,
					Name: rslt[i].Name, 
					Pages: rslt[i].Pages,  
					Subject: rslt[i].Subject
				});

				var row = '<tr>' +
					'<td>' + rslt[i].Name + '</td>' +
					'<td>' + rslt[i].Pages + '</td>' +
					'<td>' + rslt[i].Subject + '</td>' +
					'<td>';

				row += '<a style="display: ' + display + '" href="#editAttachmentPagesDetails" onclick="viewAttachmentPagesDetail(' + rslt[i].Id + ');" class="editBtn editDetailBtn write-action" id="editDetailBtn' + i + '" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="?????"></i></a>';
				
				row += '</td>' + '</tr>';

				$("#AttachmentPagesDetailsTable tbody").append($(row));
			}
		} else {

			if (display == "block") {
				$("#AttachmentPagesDetailsTable tbody").append('<tr class="odd"><td valign="top" colspan="3" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
			} else {
				$("#AttachmentPagesDetailsTable tbody").append('<tr class="odd"><td valign="top" colspan="3" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
			}
		}
		$('.transaction_data').removeClass('sk-loading');
	});
}

function editAttachmentPagesDetails() {
	if ($('#edit_pagesDetails_pages').val() && $('#edit_pagesDetails_subject').val()) {
		var data = {
			token: $("#TokenHidden").val(),
			pages: $('#edit_pagesDetails_pages').val(),
			subject: $('#edit_pagesDetails_subject').val(),
			id: $('#edit_pagesDetails_id').val()
		};

		var url = actionUrl + 'EditAttachmentPagesDetails';

		$.ajax({
			url: url,
			type: "POST",
			data: data,
			processData: true
		}).then(function (result) {

			$("#LoadAttachmentPagesDetailsHidden").val("yes");
			$.when(
				refreshDetailsTable()
			).done(function(a) {
				Swal.fire({
					title: resources_Saved,
					text: resources_SuccessfullySaved,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});					
			});

			$('#editAttachmentPagesDetails').modal('toggle');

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

function viewAttachmentPagesDetail(id) {
	for (var i = 0; i < AttachmentPagesDetailsList.length; i++) {
		if (AttachmentPagesDetailsList[i].Id == id) {
			$('#edit_pagesDetails_pages').val(AttachmentPagesDetailsList[i].Pages);
			$('#edit_pagesDetails_subject').val(AttachmentPagesDetailsList[i].Subject);
			$('#edit_pagesDetails_id').val(AttachmentPagesDetailsList[i].Id);
		}
	}
}

function refreshDetailsTable() {
	AttachmentPagesDetailsList = [];
	$("#AttachmentPagesDetailsTable tbody").empty();
	return getAllAttachmentPagesDetails();
}
