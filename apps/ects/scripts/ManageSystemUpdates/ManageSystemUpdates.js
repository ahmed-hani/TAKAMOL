var updateId = "";
var updates = [];

$(document).ready(function() {
	getAllSystemUpdates();
	
	$(document).on("click", ".editUpdateBtn", function(e) {
		clearForm();
		var index = $(e.target.parentNode)[0].id.split("_")[1];
		fillForm(index);
	});
	
	$(document).on("click", ".deleteUpdateBtn", function(e) {
		clearForm();
		var index = $(e.target.parentNode)[0].id.split("_")[1];
		deleteUpdate(index);
	});
});

function saveUpdate() {
	if ($("#updateName").val() != '' && $('#updateDetails').val() != '') {
	    var updateName = $('#updateName').val().trim();
	    var updateDetails = $('#updateDetails').val().trim();		
		
	    if (updateName.length >= 200 || updateDetails.length >= 200) {
	        Swal.fire({
	            title: new_corr_warning,
	            text: recource_200_char,
	            showCloseButton: true,
	            confirmButtonText: new_corr_ok,
	            icon: 'warning'
	        });
	        return;
	    }		
		
		var postedData;
		var data = {};
		data.token = $("#TokenHidden").val();
		data.updateName = updateName;
		data.updateDetails = updateDetails;
		
		if (updateId != '') {
			data.updateId = updateId;
			postedData = JSON.stringify(data);
			$.ajax({
				url: "CTSC?C=EditSystemUpdate",
				type: 'POST',
				data: JSON.parse(postedData),
				processData: true,
			}).then(function (editResult) {
				if (editResult == "success") {
					refreshTable();
					Swal.fire({
						title: del_update_done,
						text: del_updt_done_success,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
				} else {
					Swal.fire({
						title: new_corr_warning,
						text: resources_UpdateFailed,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'warning'
					});
				}
				$('.ibox-content').removeClass('sk-loading');
			}).fail(function (xhr) {
				alert(xhr);
			});
		} else {
			postedData = JSON.stringify(data);
			$.ajax({
				url: "CTSC?C=AddSystemUpdate",
				type: 'POST',
				data: JSON.parse(postedData)
			}).then(function (addResult) {
				if (addResult == "success") {
					refreshTable();
					Swal.fire({
						title: del_added_done,
						text: del_done_added_success,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
				} else {
					Swal.fire({
						title: new_corr_warning,
						text: resources_AddFailed,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'warning'
					});
				}
				$('.ibox-content').removeClass('sk-loading');
			}).fail(function (xhr) {
				alert(xhr);
			});
		}
    } else {
        Swal.fire({
			title: new_corr_warning,
			text: del_all_required,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
    }
}

function getAllSystemUpdates() {
	var Store = [];
    return $.ajax({
        url: 'CTSC?C=SystemUpdatesList&token=' + $("#TokenHidden").val(),
        cache: false
    }).then(function (data) {
        if (data.length > 0) {
            for (var i = 0; i < data.length; i++) {
				updates.push(data[i]);
				
				var updateName = data[i].updateName;
				var updateDetails = data[i].updateDetails;
				var updateDate = data[i].updateDate;
				
				var row = '<tr>' + 
						  '<td>' + updateName + '</td>' + 
						  '<td>' + updateDetails + '</td>' + 
						  '<td>' + updateDate + '</td>' +
						  '<td><a class="editUpdateBtn editBtn ml-2" id="editUpdateButton_' + i + '" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="تعديل"></i></a>&nbsp;&nbsp;<a href="javascript:void(0)" class="deleteUpdateBtn deleteBtn" id="deleteUpdateButton_' + i + '" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="حذف"></i></a></td>' +
						  '</tr>';
						  
				$("#updatesTable tbody").append($(row));
			}
        } else {
            
        }
    }).fail(function (xhr) {
        alert(xhr);
    });
}

function clearForm() {
	$("#updateName").val('');
	$("#updateDetails").val('');
}

function fillForm(index) {
	var update = updates[index];
	updateId = update.Id;
	
	$("#updateName").val(update.updateName);
	$("#updateDetails").val(update.updateDetails);
}

function refreshTable() {
	updateId = "";
	updates = [];
	clearForm();
	$("#updatesTable tbody").empty();
	getAllSystemUpdates();
}

function deleteUpdate(index) {
	Swal.fire({
		title: del_wanna_delete,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: del_yes_delete,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: false,
		closeOnCancel: false
	}).then(function(result) {
		if (result.value) {
			debugger;
			$('.ibox-content').addClass('sk-loading');
			updateId = updates[index].Id;
			$.ajax({
				url: 'CTSC?C=DeleteSystemUpdate&token=' + $("TokenHidden").val() + '&updateId=' + updateId
			}).then(function (data) {
				refreshTable();
				$('.ibox-content').removeClass('sk-loading');
				Swal.fire({
					title: del_deleted,
					text: del_deleted_success,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});
			});
		}
	})
}