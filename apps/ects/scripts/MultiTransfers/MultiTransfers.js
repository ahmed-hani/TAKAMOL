var ActionsUrlHidden = 'CTSC?C=';
var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var table;
var jsonArray = [];
var totalDataTableRecords = "";
var searchFields = "";
var parentTableNodeName = "AdvancedSearchMultiTransfersResult_NEW";
var subTableNodeName = "CTS_FOLDER_TRANSFER_INTOUT_AR";
var formData = {};
var isSolrReady = '';
var rownNum = -1;
var transfersCount = 0;
var addedTransfers = [];
var OriginalTransfer = 0;

$(document).ready(function () {

	// to build our hmtl criteria when open page
	buildSearchCriteria();

	$("#searchCriteria").submit(function (e) {

		e.preventDefault();

		document.getElementById("searchfield").value = '';
		searchFields = "";

		formData = serializeFormJSON($(this));
		formData.NodeName = parentTableNodeName;
		formData.PRIVACY = $("#PRIVACY").val();
		formData.FROMINTERNAL = $("#FROMINTERNAL").val();
		formData.TOINTERNAL = $("#TOINTERNAL").val();
		formData.SOURCE = $("#SOURCE").val();
		formData.TARGET = $("#TARGET").val();
		formData.FROMDATE = $("#FROMDATE").val();
		formData.TODATE = $("#TODATE").val();
		formData.NATIONALITY = $("#NATIONALITY").val();
		formData.NATIONAL_ID = $("#NATIONAL_ID").val();

		buildDataTableColumnsDef(formData);

		addedTransfers = [];
		transfersCount = 0
		$('#TransfersTable tbody').empty();
	});


	/* ===select2=== */
	$(".select2_demo_1").select2({
		theme: 'bootstrap4',
		language: 'ar'
	});


	$("#YEAR").attr("value", "1441");

	/* ===hijriDatePicker=== */
	$(".hijri-date").hijriDatePicker({
		locale: "ar-sa",
		allowInputToggle: true,
		isRTL: true,
		// viewMode:'months',
		keepOpen: false,
		useCurrent: false,
		hijri: true,
		// debug: true,
		showClear: false,
		showTodayButton: false,
		showClose: false,
		showSwitcher: false,
		icons: {
			previous: '<i class="fa fa-angle-double-right"></i>',
			next: '<i class="fa fa-angle-double-left"></i>',
			today: resources_date_of_day,
			clear: resoursec_clear,
			close: resources_close
		}
	});

	/* === event betwwen from and to date === */
	$("#FROMDATE").on('dp.change', function (data) {
		let date = data.date;

		$("#TODATE").data().HijriDatePicker.destroy();
		$('#TODATE').removeData('HijriDatePicker');
		$('#TODATE').hijriDatePicker({
			locale: "ar-sa",
			allowInputToggle: true,
			isRTL: true,
			// viewMode:'months',
			keepOpen: false,
			hijri: true,
			// debug: true,
			showClear: false,
			showTodayButton: false,
			showClose: false,
			showSwitcher: false,
			icons: {
				previous: '<i class="fa fa-angle-double-right"></i>',
				next: '<i class="fa fa-angle-double-left"></i>',
				today: resources_date_of_day,
				clear: resoursec_clear,
				close: resources_close
			},
			minDate: date.format("YYYY/M/D")
		});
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

	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	
	// double click event
	$(document).on("dblclick", "#dataTables-cts tbody tr", function () {
		var data = table.row(this).data();
		if(CheckIfDocumentExist(data.TRANSFER_ID)) {
			Swal.fire({
				title: resources_Alert,
				text: resources_DocumentAlreadyExists,
				icon: 'warning',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
			return;
		}
		transfersCount++;
		var referenceNumber = data.REFERENCE_NUMBER;
		var transferToHtml = "<div id='transferToDiv_" + transfersCount + "' class='form-group'></div>";
		var purposeHtml = "<div id='purposeDiv_" + transfersCount + "' class='form-group'></div>";
		var commentsHtml = "<div class='form-group'>" +
								"<textarea id='notes_" + transfersCount + "' class='form-control' rows='2' placeholder='" + resources_WriteYourCommentHere + "'></textarea>" +
						   "</div>";
		
		var tr = "<tr id='tr_" + transfersCount + "'>" +
					"<td>" + referenceNumber + "</td>" +
					"<td>" + transferToHtml + "</td>" +
					"<td>" + purposeHtml + "</td>" +
					"<td>" + commentsHtml + "</td>" +
					"<td>" +
						"<a onclick=\"deleteRecord('" + transfersCount + "')\" class='deleteBtn' data-toggle='modal'><i class='fa fa-trash-o' data-toggle='tooltip' title='"+new_corr_delete+"'></i></a>" +
					"</td>" +
					"<td style='display: none;'>" +
						"<input type='hidden' id='txtTransferId_" + transfersCount + "' value='" + data.TRANSFER_ID + "' />" +
					"</td>" +
					"<td style='display: none;'>" +
						"<input type='hidden' id='txtFolderId_" + transfersCount + "' value='" + data.FOLDER_ID + "' />" +
					"</td>" +
				 "</tr>";
		
		$("#TransfersTable").append($(tr));
		addedTransfers.push(data.TRANSFER_ID);
		fillContactsCombo("transferToList_" + transfersCount, "transferToDiv_" + transfersCount);
		fillPurposes("purposeList_" + transfersCount, "purposeDiv_" + transfersCount);
	});

});


function buildDataTableColumnsDef(formData) {

	$.ajax({
		type: "POST",
		url: 'AdvancedSearchMultiTransfersColumnsDef',
		data: formData,
		success: function (data) {

			var jsonArray = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {

				var obj = {};
				 obj["data"] = data.ColumnsDef[y].Name;
				 obj["title"] = data.ColumnsDef[y].Description;
				 obj["width"] =  data.ColumnsDef[y].width + 'px';

				jsonArray.push(obj);
			}
			
			if ($.fn.dataTable.isDataTable('#dataTables-cts')) {
				$('#dataTables-cts').DataTable().clear();
				$('#dataTables-cts').DataTable().destroy();
			}


			table = $('#dataTables-cts').DataTable({
				ordering: true,
				filter: false,
				language: {
					"url": language
				},
				pageLength: 10,
				bLengthChange : false,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				"scrollX": true,
//				"scrollY": '70vh',
//				"scrollCollapse": true,
				columnDefs: [{
					targets: 2,
					render: $.fn.dataTable.render.ellipsis(30, true)
				}, {
					targets: 3,
					render: $.fn.dataTable.render.ellipsis(20, true)
				}, {
					targets: 4,
					render: $.fn.dataTable.render.ellipsis(20, true)
				}],

				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,

				"ajax": {
					"url": "GetSearchMultiTransfersRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": parentTableNodeName,
							"Count": "no",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": totalDataTableRecords,
							"additionalFilter": searchFields,
							"LinkType": "both",
							"TableType": "Parent",
							"form": formData,
							"isSolrReady": isSolrReady
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
				},

				createdRow: function (row, data, dataIndex) {
					if (data['PRIORITY'] == 1) {
						$(row).addClass('success-element-details');
					}
					if (data['PRIORITY'] == 4) {
						$(row).addClass('info-element-details');
					}
					if (data['PRIORITY'] == 5) {
						$(row).addClass('warning-element-details');
					}
					if (data['PRIORITY'] == 13) {
						$(row).addClass('danger-element-details');
					}
				},
				"fnDrawCallback": function (oSettings) {
		            $('[data-toggle="tooltip"]').tooltip({placement : 'top'});
		        }
			});
		}
	});
}

function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}

function MultiTransfer(data) {

	var accept = "true";
	var transfer = JSON.parse(data);

	var delegate = "";

	var documentId = transfer.FOLDER_ID;
	var transferId = transfer.TRANSFER_ID;
	var categoryName = transfer.TYPE;
	var accepted = transfer.ACCEPTED;
	var transferType = transfer.TRANSFER_TYPE;
	var status = transfer.TRANSFER_STATUS;
	var isElectronic = transfer.IS_ELECTRONIC;
	var privacy = transfer.PRIVACY_ID;
	var serviceType = transfer.SERVICE_TYPE;
	var priority = transfer.PRIORITY;

	rowNum = transfer.INDEX;

	var exist = checkToDept(transfer.TRANSFER_TO_DEPT);

	if (exist == true && transferType == "TO" && status == "Inbox") {

	} else {

		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;
	}


	if (accepted != 1) {

		accept = "false";
	}

	var checkedOut = isCheckedOut(documentId);

	if (checkedOut == "1") {

		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;

	} else {

		var isValid = true;

		if (isValid) {

			var gctId = '';

			if (transfer.LOCKEDBY != null && transfer.LOCKEDBY != "") {

				gctId = transfer.LOCKEDBY;
			}

			if ($('#DelegatedUserGtIdHidden').val() != "") {

				delegate = $('#DelegatedUserGtIdHidden').val();
				delegateDept = $('#DelegatedDeptIdHidden').val();
			}

			if (transfer.TRANSFER_PURPOSE != "29" && transfer.TRANSFER_TYPE != "CC") {

			} else {

				Swal.fire({
					title: resources_Alert,
					text: resource_ThisCorrespondenceClosed,
					icon: 'warning',
					confirmButtonText: resources_ok,
					allowOutsideClick: false
				});

				return false;
			}
		}
	}

	if (accept == "true") {

		$('#transferModal').modal();

		$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&transferId=" + transferId + "&documentId=" + documentId + "&category=" + categoryName + "&commingFrom=search");

		$('#iframe_container_inside_transfer').on('load', function () {
			$(this).contents().find(".page-heading").hide();
		});

	} else {

		var transferIdss = [];

		transferIdss.push(transfer.TRANSFER_ID);

		var data = JSON.stringify(transferIdss);

		$.ajax({
			url: ActionsUrlHidden + 'accepttransfers&transferIds=' + data,
			cache: false,
			type: "POST",
			success: function (data) {

				Swal.fire({
					title: resources_done,
					text: resources_sucess_accept,
					icon: 'success',
					confirmButtonText: resources_ok,
					allowOutsideClick: false
				});


				$('#transferModal').modal();

				$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&transferId=" + transferId + "&documentId=" + documentId + "&category=" + categoryName + "&commingFrom=search");

				$('#iframe_container_inside_transfer').on('load', function () {
					$(this).contents().find(".page-heading").hide();
				});
			}
		}).fail(function (xhr) {

			Swal.fire({
				title: resources_error,
				text: resources_CallFailed,
				icon: 'error',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
		});
	}
}

function isCheckedOut(documentId) {
	var checkResult = "";
	$.ajax({
		url: ActionsUrlHidden + 'IsCheckedOut&documentId=' + documentId,
		cache: false,
		type: "GET",
		async: false,
		success: function (data) {
			if (data.isLocked == true) {
				checkResult = "1";
			} else {
				checkResult = "0";
			}
		}
	}).fail(function (xhr) {
		Alert(resources_CallFailed);
	});
	return checkResult;
}

function checkToDept(obj) {

	var exist = false;
	var allDepartment = document.getElementById("ctsDepartments").value;

	var dept = allDepartment.split(",");

	for (var i = 0; i < dept.length; i++) {
		if (parseInt(obj) === parseInt(dept[i].replace("'", "").replace("'", ""))) {
			exist = true;
			break;
		}
	}

	return exist;
}

function closeTransferModal() {

	$("#transferModal").modal('hide');

	if (rowNum >= 0) {
		var table = $('#dataTables-cts').DataTable();
		rebuildChild(table.row(rowNum))
	}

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

function Clear() {
	$('.cts_validation .form-control').val('');
	$(".cts_validation .select2_normal").val('').trigger('change');
}

function CheckIfDocumentExist(dkey) {
    for (var i = 0; i < addedTransfers.length; i++) {
        if (addedTransfers[i] === dkey) {
        	return true;
        }
    }
    return false;
}

function deleteRecord(id) {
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
	}).then(function(result) {
		if (result.value) {
			var transferId = $('#txtTransferId_' + id).val();
			var index = addedTransfers.indexOf(transferId);
			if (index > -1) {
				addedTransfers.splice(index, 1);
			}
			$("#tr_" + id).remove();
		}
	})
}

function SendMultipleTransfers() {
	$('.ibox-content').addClass('sk-loading');
	if(addedTransfers.length == 0) {
		Swal.fire({
			title: resources_Alert,
			text: new_corr_mst_add,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});
		$('.ibox-content').removeClass('sk-loading');
	}
	else if(!isValidForm()) {
		$('.ibox-content').removeClass('sk-loading');
	}
	else {
        var commendStg  = 'multitransferswithstringdocumentids';
        var cced = true;
        var transfers = [];
        var receipientGctIds = [];
        var toCounter = 0;
		var delegateUser = "";
		var delegateStructure = "";
		
        var data = {};
        var postedData;
        for (var i = 0; i < Store.length; i++) {
        	transfers = [];
        	receipientGctIds = [];
            receipientGctIds.push(Store[i].ToGctId);
            
            var priority = 1;
            if(Store[i].PriorityId != null)
            {
            	priority = Store[i].PriorityId;
            }
            
            if(correspPrivacyLevel == null) correspPrivacyLevel = 1;
            
			transfers.push({
				CCed: Store[i].CCed,
				PublicComment: Store[i].PublicInstruction,
				Comments: Store[i].Instruction,
				TransferDueDate: Store[i].DueDate,
				Purpose: Store[i].PurposeId,
				Priority: priority,
				RecipientGctId: Store[i].ToGctId,
				RecipientIsContact: Store[i].IsContact,
				RecipientIsGroup : Store[i].ForGrouping,
				PhysicPaper :Store[i].PhysicPaper,
				OriginalTransfer:OriginalTransfer,
				DirectResponsibleId: Store[i].DirectResponsibleId,
				DeliveryTypeId: Store[i].DeliveryTypeId,
				PhysicalRecipientId: Store[i].PhysicalRecipientId,
				AttachmentNb: Store[i].AttachmentNb,
				FileNb: Store[i].FileNb,
				correspPrivacyLevel: correspPrivacyLevel,
				genericId: Store[i].ToGctId
			});
            
			/*if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                cced = false;
            }
            if (Store[i].CCed !== true) {
            	toCounter = toCounter+1;
            }*/
            
            var transferIds = Store[i].TransferId;
            var documentIds = Store[i].FolderId;
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentIds;
            data.parentTransfer = transferIds;
			data.CConly = "false";
            data.transfers = transfers;
            //data.fromWhere = fromWhere;
            data.isRetransfer = 0;
            
            postedData = JSON.stringify(data);
            /*var mode = GetQueryString('Mode');
            var validCC = true;
            
            if(cced) {
            	if( mode == 'Sent') {
            		if(isRetransfer == 1) {
            			validCC = false;
            		}
            	}
            	else {
            		validCC = false;
            	}
            }*/

            var requestUrl2 = 'Correspondence?C=' + commendStg;
			$.ajax({
				type: "POST",
				url: requestUrl2,
				async: true,
				data: {"data" : postedData },
				processData: true,
				success: function(retVal) {
					if(retVal.MultiTransfersWithStringDocumentIdsResult != "") {
						Swal.fire({
							title: "تحذير",
							text: resources_error,
							showCloseButton: true,
							confirmButtonText: 'حسنا',
							icon: 'warning'
						});
						$('.ibox-content').removeClass('sk-loading');
					}
					else {
						if(i ==  Store.length) {
							$('.ibox-content').removeClass('sk-loading');
							addedTransfers = [];
							transfersCount = 0
							location.reload();
						}
					}
				},
				error: function(fail) {
					$('.ibox-content').removeClass('sk-loading');
					alert(fail);
				}
			});
        }
	}
}

function isValidForm() {
	var isValid = true;
    Store = [];
    var index = 0;
    var currentBranchId = $("#branchId").val();
    IsDuplicated = false;
    DuplicatedNames = [];
    var i;
    var idRow;
	$('#TransfersTable tbody').find('tr').each(function() {
		idRow = this.id;
		index =  idRow.split('_')[1]; 
		if ($('#transferToList_' + index).find(":selected").val() != undefined && $('#transferToList_' + index).find(":selected").val() !== '' && $('#transferToList_' + index).find(":selected").val() !== '0') {
			var isContactVal = $('#transferToList_'+ index).select2("data")[0].isContact;
			var isExternalVal = $('#transferToList_' + index).select2("data")[0].isExternal;
			if(isExternalVal == '' || isExternalVal == undefined || isExternalVal == 'undefined') {
				isExternalVal = 0;
			}
			var toBranchId = $('#transferToList_' + index).select2("data")[0].branchId;
			var serviceArr=[20,201,202,203];
			
			if(toBranchId != null && toBranchId != currentBranchId) {
				OriginalTransfer = 1 ;
			}
			Store.push({ TransferId:$('#txtTransferId_' + index).val(), FolderId:$('#txtFolderId_' + index).val(), ToGctId: $('#transferToList_' + index).find(":selected").val(), PhysicPaper: false, DueDate: getTodayGregDate(), PurposeId: $('#purposeList_' + index).find(":selected").val(), Instruction: $('#notes_' + index).val(), PublicInstruction: true, CCed: false, IsContact: isContactVal, isExternal: isExternalVal , ForGrouping : $('#transferToList_' + index).select2("data")[0].forGrouping, PriorityId: 1, DirectResponsibleId: "", DeliveryTypeId: "", PhysicalRecipientId: "", AttachmentNb: null, FileNb: null, OriginalTransfer:OriginalTransfer});
			isValid =  true;
		} else {
			Swal.fire({
				title: resources_Alert,
				text: resources_FillMandatoryFields,
				icon: 'warning',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
			isValid =  false;
		}
	});
    return isValid;
}

function getTodayGregDate() {
	var d = new Date();

	var day = d.getDate();
	var month = d.getMonth()+1;

	var today = (day < 10 ? '0' : '') + day + '/' + (month < 10 ? '0' : '') + month + '/' + d.getFullYear();
	return today;
}