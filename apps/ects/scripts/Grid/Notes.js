var noteId = "";
var notes = [];

$(document).ready(function() {
	
	$('a[data-toggle="tab"]').on('shown.bs.tab', function (e) {
     	var target = $(e.target).attr("href")
     	if(target == "#screen-5") {
     		if($("#LoadNotesHidden").val()=="yes"){
     		
     			$("#c_note").val('');
     			$('#c_note_private').prop("checked", false);
     			
				$("#NotesTable").find("tbody").empty();
				getAllNotes()
			}
		}
	});

	$(document).on("click", ".editUpdateBtn", function (e) {
		var index = $(e.target.parentNode)[0].id.split("_")[1];

		noteId = notes[index].Id;
		var note = notes[index].Text;
		var isPrivate = notes[index].Private;

		$("#c_note_edit").val(note);
		if (isPrivate) {
			$("#c_note_private_edit").prop("checked", true);
		} else {
			$("#c_note_private_edit").prop("checked", false);
		}
	});

	$(document).on("click", ".deleteUpdateBtn", function (e) {
		index = $(this)[0].id.split("_")[1];

		Swal.fire({
			title: new_corr_fire_title,
			text: new_corr_fire_desc,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#DD6B55',
			confirmButtonText: del_yes_delete,
			cancelButtonText: new_corr_cncl,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function (result) {
			if (result.value) {
				deleteNote(index);
			}
		})
	});
});













function getAllNotes() {
	$("#LoadNotesHidden").val("no");
	$('.transaction_data').addClass('sk-loading');
	var delegatedId = "";
	
	
	return $.ajax({
		url: 'CTSC?C=getnotes&token=' + $('#TokenHidden').val() + '&docId=' + $('#DocumentIdHidden').val() + '&delegatedId=' + delegatedId,
		cache: false
	}).done(function (rslt) {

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
				var UserNames = "";
				var delegateOnBehalf = "";
				if (rslt[i].DelegateFor != null && rslt[i].DelegateFor != "") {
					delegateOnBehalf = rslt[i].UserName + " " + resources_OnBehalfOf + " ";
					UserNames = delegateOnBehalf + rslt[i].DelegateFor;
				} else {
					UserNames = delegateOnBehalf;
					UserNames += rslt[i].UserNameAr;
				}

				notes.push({
					Id: rslt[i].Id,
					Text: rslt[i].Text,
					Date: new Date(rslt[i].Date.replace(/-/g, "/")).toString("dd-MM-yyyy"),
					UserName: UserNames,
					UserId: rslt[i].UserId,
					Private: rslt[i].Private
				});

				var privacyTxt = rslt[i].Private ? resources_add_note_private : resources_add_note_public;

				var row = '<tr>' +
					'<td>' + rslt[i].Text + '</td>' +
					'<td>' + privacyTxt + '</td>' +
					'<td>';

				if (display == "block") {
					row += '<a href="#edit_c_note" class="editUpdateBtn editBtn ml-2" id="editNoteButton_' + i + '" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="تعديل"></i></a>' +
						'<a href="javascript:void(0)" class="deleteUpdateBtn deleteBtn" id="deleteNoteButton_' + i + '" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="حذف"></i></a>';
				}

				row += '</td>' + '</tr>';

				$("#NotesTable tbody").append($(row));
			}
		} else {

			if (display == "block") {
				$("#NotesTable tbody").append('<tr class="odd"><td valign="top" colspan="3" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
			} else {
				$("#NotesTable tbody").append('<tr class="odd"><td valign="top" colspan="2" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
			}
		}
		$('.transaction_data').removeClass('sk-loading');
    });
}

function saveNote() {
	var note = $("#c_note").val();
	var isPrivate = $('#c_note_private').is(":checked");
	
	if (note.trim() == '') {
        Swal.fire({
			title: resources_Alert,
			text: resources_please_add_note,
			showCloseButton: true,
			confirmButtonText: resources_ok,
			icon: 'warning',
			allowOutsideClick: false
		});
    }
    else if(note.length > 2000) {
		Swal.fire({
			title: resources_error,
			text: resources_add_note_note,
			showCloseButton: true,
			confirmButtonText: resources_ok,
			icon: 'error',
			allowOutsideClick: false
		});
    } 
    else {
		$('.transaction_data').addClass('sk-loading');
		var delegateUser = 0;
		var methodName = 'AddNote';
		var data = {
			token: $('#TokenHidden').val(),
			documentId: $('#DocumentIdHidden').val(),
			transferId: $('#TransferIdHidden').val(),
			note: note,
			isPrivate: isPrivate,
			delegatedUserGctId: delegateUser
		};
		var postedData = JSON.stringify(data);
		
		$.ajax({
			type: "POST",
			url: 'CTSC?C=' + methodName,
			data:{"data" :postedData},
			processData: true,
			error: function (xhr) {
			}
		}).then(function () {
			$('.transaction_data').removeClass('sk-loading');
			$("#LoadNotesHidden").val("yes");
			$.when(
				refreshTable()
			).done(function(a) {
				Swal.fire({
					title: resources_Saved,
					text: resources_SuccessfullySaved,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});					
			});
		}).fail(function (xhr) {
			alert(xhr);
		});
    }
}

function editNote() {
	var note = $("#c_note_edit").val();
	var isPrivate = $('#c_note_private_edit').is(":checked");
	
	if (note.trim() == '') {
        Swal.fire({
			title: new_corr_warning,
			text: resources_PleaseAddNote,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
    }
    else if(note.length > 2000) {
		Swal.fire({
			title: resources_error,
			text: resources_PleaseWriteLessThan2000Char,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
    } 
    else {
		$('.transaction_data').removeClass('sk-loading');
		/*var delegateUser;
		if ($("#DelegatedUserGtIdHidden").val() != '') {
			delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
		} else {
			delegateUser = 0;
		}*/
		var delegateUser = 0;
		var data = {
			token: $('#TokenHidden').val(),
			noteId: noteId,
			documentId: $('#DocumentIdHidden').val(),
			noteText: note,
			isPrivate: isPrivate
		};
		var postedData = JSON.stringify(data);
		methodName = 'EditNote';
		
		$.ajax({
			type: "POST",
			url: 'CTSC?C=' + methodName,
			data:{"data" :postedData},
			processData: true,
			error: function (xhr) {
			}
		}).then(function () {
			$('.transaction_data').removeClass('sk-loading');
			$("#LoadNotesHidden").val("yes");
			$.when(
				refreshTable()
			).done(function(a) {
				$('#edit_c_note').modal('toggle');
				Swal.fire({
					title: resources_Saved,
					text: resources_SuccessfullySaved,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});					
			});
		}).fail(function (xhr) {
			alert(xhr);
		});
	}
}

function deleteNote(index) {
	var documentId = $('#DocumentIdHidden').val();
	var transferId = $('#TransferIdHidden').val();
	noteId = notes[index].Id;
	
	if ($('#TokenHidden').val() != notes[index].UserId) {
		Swal.fire({
			title: resources_error,
			text: resources_DontHaveDeletePermission,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	} else {
		$('.transaction_data').addClass('sk-loading');
		$.ajax({
			url: 'CTSC?C=DeleteNote&token=' + $("#TokenHidden").val() + '&noteId=' + noteId + '&documentId=' + documentId + '&transferId=' + transferId
		}).then(function (result) {
			$('.transaction_data').removeClass('sk-loading');
			if (result == 'true') {
				$("#LoadNotesHidden").val("yes");
				$.when(
					refreshTable()
				).done(function(a) {
					Swal.fire({
						title: del_deleted,
						text: del_deleted_success,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});				
				});
			} else {
				Swal.fire({
					title: resources_error,
					text: resources_DontHaveDeletePermission,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'error'
				});
			}
		}).fail(function (xhr) {
			alert(xhr);
		});
	}
}

function refreshTable() {
	noteId = "";
	notes = [];
	var note = $("#c_note").val('');
	var isPrivate = $('#c_note_private').prop("checked", false);
	$("#NotesTable tbody").empty();
	return getAllNotes();
}