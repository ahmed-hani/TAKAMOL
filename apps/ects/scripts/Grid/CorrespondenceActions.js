var createCorrespondenceType;
function EditCorrespondence() {

	var folderId = $('#DocumentIdHidden').val();
	var transferId = $('#TransferIdHidden').val();
	var categoryName = $('#DocumentCatgeoryHidden').val();
	var privacy = $('#PrivacyIdHidden').val();
	var folderView = $('#FolderViewHidden').val();
	var documentCategoryId = $('#DocumentCategoryIdHidden').val();
	var templateView = $('#TemplateViewHidden').val();
	if (folderView == undefined) {
		folderView = "";
	}


	var transferType = globalRow.TRANSFER_TYPE;
	if (transferType == 'TO') {
		if (folderView.indexOf("{TYPE}") !== -1) {
			folderView = folderView.replace("{TYPE}", categoryName.toUpperCase());
		}


		if (privacy == 1) {
			if (categoryName == "Incoming") {
				folderView = "CSFOLDER_INCOMING_AR2";
			} else if (categoryName == "Internal") {
				folderView = "CSFOLDER_INTERNAL_AR2";
			} else if (categoryName == "Outgoing") {
				folderView = "CSFOLDER_OUTGOING_AR2";
			}
			else if (categoryName == "Circular") {
				folderView = "CSFOLDER_CIRCULAR_INCOMING_AR";
			}
			else if (categoryName == "Decision") {
				folderView = "CSFOLDER_DECISION_INCOMING_AR";
			}
		}
		else {
			if (categoryName == "Incoming") {
				folderView = "CSFOLDER_INCOMING_AR2";
			} else if (categoryName == "Internal") {
				folderView = "CSFOLDER_INTERNAL_AR2";
			} else if (categoryName == "Outgoing") {
				folderView = "CSFOLDER_OUTGOING_AR2";
			}
			else if (categoryName == "Circular") {
				folderView = "CSFOLDER_CIRCULAR_INCOMING_AR";
			}
			else if (categoryName == "Decision") {
				folderView = "CSFOLDER_DECISION_INCOMING_AR";
			}
		}

		if (templateView != undefined && templateView != "") {

			folderView = templateView;
		}

		$('#wizardModal').modal();
		//$('#iframe_container_inside').attr('src', "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&main-section=3525_Main&extra-section=3525_Sub&physAttachments-section=3272&links-section=3053&category=Internal&status=Inbox&dkey="+folderId);
		$('#iframe_container_inside_edit').attr('src', "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&main-section=folderView&extra-section=6614_Sub&physAttachments-section=6615&links-section=6616&category=" + categoryName + "&status=" + MenuMode + "&dkey=" + folderId + "&transferId=" + transferId + "&folderView=" + folderView + "&documentCategoryId=" + documentCategoryId);

		$('#iframe_container_inside_edit').on('load', function() {
			debugger;
		//	$(this).contents().find(".page-heading").hide();
		var iframeContents = $(this).contents();

		    
		    iframeContents.find(".page-heading").hide();

		    
		    iframeContents.find("#faq1").collapse("show");
		    iframeContents.find("#collapse-faq1").attr("aria-expanded", "true");
			var interval = setInterval(function () {
        var $workflowInput = iframeContents.find('#WORKFLOW_ID');

        if ($workflowInput.length && $workflowInput.val()) {
            clearInterval(interval);

            var workflowId = $workflowInput.val();
            console.log('WORKFLOW_ID =', workflowId);

            // أخفي الحقل كله
            $workflowInput.closest('.form-group').hide();

            // استخدم القيمة
            initializeWorkflowsList(iframeContents, workflowId);
        }
		debugger;
	var createdby= iframeContents.find('#CREATED_BY').val();
	
		if(createdby !=$("#usercode").val()){
		var privacyField = iframeContents.find('#PRIVACY');

        // disable
        privacyField.prop('disabled', true);
			}

    }, 100);
			
		});
	
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}
}

function closeEditModal() {

	/*$('.transaction_data').addClass('no_transaction');
	  createDataTable(); 
	$("#viewer").modal('hide');*/

	loadLatestAttachment();
}



function Recall() {
	var locked = $('#LockedByHidden').val() == "" ? "false" : "true";
	var isRead = $('#IsNewHidden').val() == "1" ? "false" : "true";
	var toContact = $('#TransferToHidden').val() == "" ? "false" : "true";
	var accepted = $('#AcceptedHidden').val() == "" ? "false" : "true";
	var rejected = $('#RejectedHidden').val() == "" ? "false" : "true";

	if (accepted == "false" && rejected == "false") {
		Swal.fire({
			title: resources_AreYouSure,
			text: resources_NoReverse,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: new_corr_ok,
			cancelButtonText: new_corr_cancel
		}).then(function(result) {
			if (result.value) {
				$('.transaction_data').addClass('sk-loading');
				$.ajax({
					url: 'WorkspaceServlet?C=recalltransfer&token=' + document.getElementById("TokenHidden").value
						+ '&documentId=' + $('#DocumentIdHidden').val()
						+ '&transferId=' + $('#TransferIdHidden').val()
						+ '&referenceNumber=' + $('#ReferenceNumberHidden').val(),
					type: 'POST'
				}).then(function(result) {
					if (result == "true") {
						$('.transaction_data').removeClass('sk-loading');

						Swal.fire(
							resources_Recalled,
							resources_YourTransactionHaseBeenRecalled,
							'success'
						);
						$('.transaction_data').addClass('no_transaction');
						createDataTable();
						// window.parent.document.getElementById('iframe_container').src = window.parent.document.getElementById('iframe_container').src;
					} else {
						$('.transaction_data').removeClass('sk-loading');
						setTimeout(function() {
							Swal.fire({
								icon: 'error',
								title: resources_Recall,
								text: resources_CantRecallTransfer
							});
						}, 300);
					}
				}).fail(function() {
					HideMask();
				});
			}
		});
	}
	else {
		Swal.fire({
			icon: 'info',
			title: resources_CantRecallTransfer,
			text: $('#ReferenceNumberHidden').val() + ". " + resources_Accepted
		});
	}
}


function TransferForm() {
	var transferType = globalRow.TRANSFER_TYPE;

	if (transferType == 'TO' || (transferType == 'CC' && MenuMode != 'Sent')) {
		if ($("#MultipleTaskActionBar").is(':visible')) {

			do_multiTransfer();
		} else {

			var folderId = $('#DocumentIdHidden').val();
			var transferId = $('#TransferIdHidden').val();
			var categoryName = $('#DocumentCatgeoryHidden').val();
			$('#transferModal').modal();

			var urlTF = "ShowTransferPage?Template=apps/ects/templates/Transfer/DynamicTransferPage.html&UseFM=yes&UseDF=yes&commingFrom=grid&DocumentIds=" + folderId + "&TransferIds=" + transferId + "&DocumentCategoryId=" + categoryName + "";

			if (transferType == 'CC') {
				urlTF += "&mode=Sent&TransferAsCopy=no";
			}

			var duedate = globalRow.FOLDER_DUEDATE_HIJRI;
			$('#iframe_container_inside_transfer').attr('src', urlTF);

			$('#iframe_container_inside_transfer').on('load', function() {
				$(this).contents().find(".page-heading").hide();
			});
		}
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}


}


function MultiTransfer() {
	var transferType = globalRow.TRANSFER_TYPE;
	debugger;
	if (transferType == 'TO' || (transferType == 'CC' && MenuMode != 'Sent')) {
		if ($("#MultipleTaskActionBar").is(':visible')) {

			do_multiTransfer();
		} else {
			var TRANSFER_FROM_DEPT_ID = globalRow.TRANSFER_FROM_DEPT_ID;
			var TRANSFER_FROM_DEPT_AR = globalRow.TRANSFER_FROM_DEPT_AR;
			var folderId = $('#DocumentIdHidden').val();
			var transferId = $('#TransferIdHidden').val();
			var categoryName = $('#DocumentCatgeoryHidden').val();
			$('#transferModal').modal();
			var duedate = globalRow.FOLDER_DUEDATE;//FOLDER_DUEDATE_HIJRI
			if (duedate.includes("/")) {
				duedate = duedate.split('/').reverse().join('/');
			} else {
				duedate = duedate.split('-').reverse().join('-');
			}

			var urlTrf = "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&transferId=" + transferId + "&documentId=" + folderId
				+ "&category=" + categoryName + "&commingFrom=grid&creatorDeptType=" + $("#creatorDeptType").val() + "&duedate=" + duedate
				+ "&TRANSFER_FROM_DEPT_ID=" + TRANSFER_FROM_DEPT_ID + "&TRANSFER_FROM_DEPT_AR=" + TRANSFER_FROM_DEPT_AR;

			if (transferType == 'CC') {
				urlTrf += "&Mode=Sent&TransferAsCopy=no";
			}

			// var duedate = globalRow.FOLDER_DUEDATE_HIJRI;
			$('#iframe_container_inside_transfer').attr('src', urlTrf);

			$('#iframe_container_inside_transfer').on('load', function() {
				$(this).contents().find(".page-heading").hide();
			});
		}
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}
}

function closeTransferModal() {

	$('.transaction_data').addClass('no_transaction');
	$('.transaction_data').removeClass('multi_select');
	$('#transactions td').removeClass('td_multi_select');
	createDataTable();
	$("#transferModal").modal('hide');


}

// Dont allow to send CC out of CC in the SENT grid.
function SendCC() {
	var transferType = globalRow.TRANSFER_TYPE;
	//	if(transferType == 'TO' || (transferType == 'CC' && MenuMode != 'Sent'))
	//	{
	if ($("#MultipleTaskActionBar").is(':visible')) {
		do_multiTransferCC();
	} else {
		var folderId = $('#DocumentIdHidden').val();
		var transferId = $('#TransferIdHidden').val();
		var categoryName = $('#DocumentCatgeoryHidden').val();
		$('#transferModal').modal();

		var duedate = globalRow.FOLDER_DUEDATE;//FOLDER_DUEDATE_HIJRI
		if (duedate.includes("/")) {
			duedate = duedate.split('/').reverse().join('/');
		} else {
			duedate = duedate.split('-').reverse().join('-');
		}

		$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&Mode=Sent&TransferAsCopy=no&transferId=" + transferId + "&documentId=" + folderId + "&category=" + categoryName + "&commingFrom=grid&creatorDeptType=" + $("#creatorDeptType").val() + "&duedate=" + duedate);
		//	$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&Mode=Sent&TransferAsCopy=no&transferId="+transferId+"&documentId="+folderId+"&category="+categoryName+"&commingFrom=grid&creatorDeptType=" + $("#creatorDeptType").val() + "&duedate=" + duedate);
		$('#iframe_container_inside_transfer').on('load', function() {
			$(this).contents().find(".page-heading").hide();
		});
	}
	//	}
	//	else
	//	{
	//		Swal.fire({
	//			title: resources_Alert,
	//			text: resources_CantDoActionOnCC,
	//			showCloseButton: true,
	//			confirmButtonText: new_corr_ok,
	//			icon: 'error'
	//		});
	//	}
}

function Complete() {
	var nodeIdd = $('#nodeId').val();


var Confirmmessage=resources_wanna_complete_transfer;
var donemessage=resources_transfer_completed;
var closeReasonmessage=resources_close_reason;
if(nodeIdd==30212){
	Confirmmessage=resources_wanna_delete_transfer;
	donemessage=resources_transfer_deleted;
	closeReasonmessage=resources_delete_reason;
	
}
	if ($("#MultipleTaskActionBar").is(':visible')) {

		do_multiComplete();
	} else {
		if (globalRow.TRANSFER_PURPOSE_ID != 29) {
			var delegate = '';
			if ($("#DelegatedUserGtIdHidden").val() != '') {
				delegate = $("$DelegatedUserGtIdHidden").val();
			}
			else {
				delegate = 0;
			}
			var referenceNumber = globalRow.REFERENCE_NUMBER;
			if (referenceNumber == null) {
				Swal.fire({
					title: new_corr_warning,
					text: resources_register_before_complete,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'warning'
				});
			}
			else {
				Swal.fire({
					title: Confirmmessage,
					text: resources_Undone,
					html: '<input type="text" class="form-control" id="complete-comment">',
					inputAttributes: {
						autocapitalize: 'off'
					},
					icon: 'warning',
					showCancelButton: true,
					confirmButtonColor: '#3085d6',
					cancelButtonColor: '#d33',
					confirmButtonText: new_corr_yes,
					cancelButtonText: new_corr_cncl,
					showLoaderOnConfirm: true,
					preConfirm: function() { return true },
					allowOutsideClick: function() { !Swal.isLoading() }
				}).then(function(result) {
					if (result.value) {
						var completeComment = $('#complete-comment').val();
						if (completeComment.trim() == "") {
							Swal.fire({
								title: new_corr_warning,
								text: closeReasonmessage,
								showCloseButton: true,
								confirmButtonText: new_corr_ok,
								icon: 'warning'
							});
						}
						else {
							var delegate;
							if ($("#DelegatedUserGtIdHidden").val() != '') {
								delegate = $("#DelegatedUserGtIdHidden").val();
							}
							else {
								delegate = 0;
							}
							var transferIds = [];
							transferIds.push(globalRow.TRANSFER_ID);
							var folderIds = [];
							folderIds.push(globalRow.FOLDER_ID);
							$.ajax({
								type: 'POST',
								url: "WorkspaceServlet?C=CompeletCorrespondence&documentIds=" + JSON.stringify(folderIds) + "&note=" + completeComment + "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId=" + delegate + "&token=" + $("#TokenHidden").val(),
								dataType: 'json',
								encode: true,
								contentType: 'application/json; charset=utf-8',
								success: function(data) {
									$('.transaction_data').addClass('no_transaction');
									createDataTable();
									Swal.fire({
										title: grid_success,
										text: donemessage,
										icon: 'success',
										confirmButtonText: new_corr_ok,
									})
									if($('#DocumentCatgeoryHidden').val() != 'Outgoing' && MenuMode != 'Created' ){
									archiveCorrespondence();		
									}							
								}
							}).fail(function(xhr) {
								Swal.fire({
									title: resources_failed,
									text: resources_complete_transfer_failed,
									icon: 'warning',
									confirmButtonText: new_corr_ok,
								})
							});
						}
					}
				});
			}
		} else {
			Swal.fire({
				title: new_corr_warning,
				text: resources_CcedAlert,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
		}

	}

}

function CreateOutgoing() {
	createCorrespondenceType = "Outgoing";
	var folderId = globalRow.FOLDER_ID;
	var transferId = globalRow.TRANSFER_ID;
	var categoryName = globalRow.TYPE;
	var fromIncoming;
	var moveAttachments;

	var transferType = globalRow.TRANSFER_TYPE;

	if (categoryName == "Internal_Draft") {
		Swal.fire({
			title: resources_Alert,
			text: resources_DontHaveCreateOutgoingPermission,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
		return;
	}

	if (transferType == 'TO') {
		var createOutGoingPermission = $("#createOutGoingPermission").val();

		if (categoryName == 'Outgoing') {
			Swal.fire({
				title: resources_Alert,
				text: resources_CannotCreateOutgoingFromOutGoing,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'error'
			});

		}
		else if (createOutGoingPermission != 'true') {
			Swal.fire({
				title: resources_Alert,
				text: resources_DontHaveCreateOutgoingPermission,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'error'
			});

		} else {

			if (categoryName == "Incoming")
				fromIncoming = 1;
			else
				fromIncoming = 0;

			Swal.fire({
				title: resources_CreateOutgoing,
				text: resources_CreateOutgoingAlert,
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#DD6B55',
				confirmButtonText: new_corr_yes,
				cancelButtonText: new_corr_cncl,
				closeOnConfirm: true,
				closeOnCancel: true
			}).then(function(result) {
				if (result.value) {

					$('#moveAttachmentModal').modal('show');
					CreateTreeforMoveAttachments();


					/*	Swal.fire({
						title: resources_MoveAttachments,
						text: resources_WannaMoveAttachments,
						icon: 'warning',
						showCancelButton: true,
						confirmButtonColor: '#DD6B55',
						confirmButtonText: new_corr_yes,
						cancelButtonText: new_corr_cncl,
						closeOnConfirm: true,
						closeOnCancel: true
					}).then(function(result) {
						if (result.value) {
							moveAttachments = "true";
						}
						else {
							moveAttachments = "false";
						}
						$.ajax({
							url: "WorkspaceServlet?C=createoutgoingdraft&token=" + $("#TokenHidden").val() + "&folderId=" + folderId + "&transferId=" + transferId + "&moveAttachments=" + moveAttachments + "&delegatedUserGctId=" + $("#DelegatedUserGtIdHidden").val(),
							cache: false,
							type:"POST",
							success:function(data) {
								if(data.documentId) {
									var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category=Outgoing&main-section=6618_Main&extra-section=6618_Sub&physAttachments-section=6615&links-section=6616&dkey=" + data.documentId + "&transferId=" + data.transferId + "&folderView=" + data.FolderView;
									$(window.parent.document).find("#iframe_container")[0].src = url;
								}
								else {
									Swal.fire({
										title: resources_failed,
										text: resources_CreateOutgoingFailed,
										showCloseButton: true,
										confirmButtonText: new_corr_ok,
										icon: 'error'
									});
								}
							}
						}).fail(function (xhr) {
							Alert(resources_CallFailed);
						});
					});
			
				*/


				}
			});
		}
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}
}

function CreateTreeforMoveAttachments() {
	$("#treeCtsAttachments").empty();

	var menuMode = $("#MenuMode").val();
	var searchPage = $("#SearchPage").val();
	var data = {
		token: $("#Token").val(),
		documentId: $("#DocumentIdHidden").val(),
		transferId: $("#TransferIdHidden").val() != "" ? $("#TransferIdHidden").val() : globalRow.PARENT_TRANSFER,
		viewMode: 'Inbox',
		onlyTransferAttachments: ''
	};

	$('#treeCtsAttachments').treeview({
		nodeIcon: "fa fa-file text-info",
		expandIcon: 'fa fa-angle-left',
		collapseIcon: 'fa fa-angle-down',
		checkedIcon: 'fa fa-check-circle',
		uncheckedIcon: 'fa fa-circle-o',
		showBorder: false,
		showCheckbox: true,
		dataUrl: {
			type: "POST",
			data: data,
			url: "EctsPDFC?C=getallattachmentsofcorres",
			success: function(data) {

				var map = new Map();
				for (var i = 0; i < data.length; i++) {
					var node = data[i];
					node.selectable = false;
					node.state = {
						checked: true,
						disabled: false,
						expanded: true,
						selected: true
					};
					map.set(node.id, node);
				}
				//================================

				return map;
			}
		},
	});

}

function saveMoveAttachments() {
	var checkedAttach_nodes = $('#treeCtsAttachments').treeview('getChecked');
	var menuMode = $("#MenuMode").val();
	var searchPage = $("#SearchPage").val();

	if (createCorrespondenceType == null || createCorrespondenceType == "" || createCorrespondenceType == undefined) {
		Swal.fire({
			title: resources_failed,
			text: createCorrespondenceType == 'Outgoing' ? resources_CreateOutgoingFailed : createCorrespondenceType == 'Internal' ? resources_CreateInternalFailed : resources_CreateCircularFailed,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	} else {


		var folderId = globalRow.FOLDER_ID;
		var transferId = globalRow.TRANSFER_ID;
		var categoryName = globalRow.TYPE;

		//if (checkedAttach_nodes.length > 0 ){

		$('#moveAttachmentModal .modal-body').addClass('sk-loading');
		$("#saveMoveachmentsBtn").prop('disabled', true);
		var AttachSelected = [];
		for (var i in checkedAttach_nodes) {
			var Attachnode = checkedAttach_nodes[i];
			var AttachMove = {};
			AttachMove['csDocId'] = Attachnode.csDocId;
			AttachMove['id'] = Attachnode.id;
			AttachMove['tag'] = Attachnode.tag;
			AttachMove['transferId'] = Attachnode.transferId;
			AttachMove['name'] = Attachnode.name;
			AttachSelected.push(AttachMove);
		}


		$.ajax({
			url: "WorkspaceServlet?C=createdraftcorrespondence",
			cache: false,
			type: "POST",
			data: {
				"AttachSelected": JSON.stringify(AttachSelected)
				, "folderId": folderId
				, "transferId": transferId
				, "categoryName": categoryName
				, "token": $("#TokenHidden").val()
				, "delegatedUserGctId": $("#DelegatedUserGtIdHidden").val()
				, "createCorrespondenceType": createCorrespondenceType

			},
			processData: true,
			success: function(data) {
				if (data.documentId) {

					//Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&main-section=folderView&extra-section=6614_Sub&physAttachments-section=6615&links-section=6616&category=Outgoing&status=Created&dkey=100005044&transferId=100009214&folderView=CSFOLDER_OUTGOING_EDIT_AR&documentCategoryId=
					var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category=" + createCorrespondenceType + "&main-section=6618_Main&extra-section=6618_Sub&physAttachments-section=6615&links-section=6616&dkey=" + data.documentId + "&transferId=" + data.transferId + "&folderView=" + data.FolderView;

					var folderId = data.documentId;
					var transferId = data.transferId;
					var privacy = $('#PrivacyIdHidden').val();
					var folderView = "";


					if (createCorrespondenceType == "Internal") {
						folderView = "CSFOLDER_INTERNAL_EDIT_AR";
						url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html" +
							"&main-section=6617_Main&extra-section=6617_Sub&physAttachments-section=6615&links-section=6616" +
							"&category=Internal&status=Created&dkey=" + folderId + "&transferId=" + transferId + "&NodeId=30204";

					} else if (createCorrespondenceType == "Outgoing") {
						folderView = "CSFOLDER_OUTGOING_EDIT_AR";
						url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html" +
							"&main-section=6618_Main&extra-section=6618_Sub&physAttachments-section=6615&links-section=6616" +
							"&category=" + createCorrespondenceType + "&status=Created&dkey=" + folderId + "&transferId=" + transferId + "&NodeId=30205";
					}
					else if (createCorrespondenceType == "Circular") {
						url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html" +
							"&main-section=5330_Main&extra-section=5330_Sub&physAttachments-section=6615&links-section=6616" +
							"&category=" + createCorrespondenceType + "&status=Created&dkey=" + folderId + "&transferId=" + transferId + "&NodeId=7103";
						;
					}






					$(window.parent.document).find("#iframe_container")[0].src = url;
				}
				else {
					Swal.fire({
						title: resources_failed,
						text: createCorrespondenceType == 'Outgoing' ? resources_CreateOutgoingFailed : createCorrespondenceType == 'Internal' ? resources_CreateInternalFailed : resources_CreateCircularFailed,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'error'
					});
				}
			}
		}).fail(function(xhr) {
			Alert(resources_CallFailed);
		});

	}
}

function PrintBarcode() {
	debugger;
	var language = $('#language').val();

	var inputValue = "Main";
	var transferId = $('#TransferIdHidden').val();
	var documentId = $('#DocumentIdHidden').val();
	var nodeId = $('#nodeId').val();
	var branchId = document.getElementById("branchId").value;
	var paramNames = "folderId,branchId,transferId";
	var paramValues = documentId + "~~" + branchId + "~~" + transferId;

		url = "CTSC?C=showbarcodewithimage&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=Barcode_Main_"+language+"&paramNames=" +
			paramNames + "&paramValues=" + paramValues + '&transferId=' + transferId + '&documentId=' + documentId + '&nodeId=' + nodeId + "&ImagePath=false";


	
	window.open(url);
}


function PrintAttachDetails() {
	var refNum = $('#ReferenceNumberHidden').val();
	var folderId = $('#DocumentIdHidden').val();

	var date = new Date();
	var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];;

	var paramNames = "folderId,refNum,currentHijriDate";
	var paramValues = folderId + "~~" + refNum + "~~" + currentHijriStr;


	var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
		+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=attachmentDetails&paramNames="
		+ paramNames + "&paramValues="
		+ paramValues;
	window.open(url);
}

function convertDates(fromCalendarType, toCalendareType, year, month, day) {
	var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
	return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
}


function Delete() {
	var categoryName = $('#DocumentCatgeoryHidden').val();
	var documentIds = [];
	if ($("#MultipleTaskActionBar").is(':visible')) {
		var columns = transactions_table.rows({ selected: true }).data();
		var refrencenumberempty = "yes";
		$.each(columns, function(key, value) {
			documentIds.push(value['FOLDER_ID']);
			if (value['REFERENCE_NUMBER'] != "" && value['TYPE'] != "Internal_Draft") {
				refrencenumberempty = "no";
			}
		});
		if (refrencenumberempty == "no") {
			Swal.fire({
				title: new_corr_warning,
				text: resources_AlreadyRegistered,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
			return;
		}
	} else {
		if (globalRow.REFERENCE_NUMBER != "" && categoryName != "Internal_Draft") {
			Swal.fire({
				title: new_corr_warning,
				text: resources_AlreadyRegistered,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
			return;
		}
		documentIds.push(globalRow.FOLDER_ID);
	}
	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: new_corr_yes,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			var posteddata = JSON.stringify({
				token: $("#TokenHidden").val(),
				documentIds: documentIds
			});
			$.ajax({
				url: "WorkspaceServlet?C=DeleteMultipleCorrespondences",
				cache: false,
				data: JSON.parse(posteddata),
				type: "POST",
				success: function(data) {
					$('.transaction_data').addClass('no_transaction');
					createDataTable();
					Swal.fire({
						title: grid_success,
						text: resources_delete_completed,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					})
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_delete_completedFailed,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'error'
				});
			});
		}
	})
}





function reactivateCorrespondence() {
	Swal.fire({
		title: resources_reactivate_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: new_corr_ok,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {

			var reactivateGridList = [];


			if ($("#MultipleTaskActionBar").is(':visible')) {
				var columns = transactions_table.rows({ selected: true }).data();
				$.each(columns, function(key, value) {

					reactivateGridList.push({ documentId: value['FOLDER_ID'], transferId: value['TRANSFER_ID'] });
				});


			} else {
				reactivateGridList.push({ documentId: globalRow.FOLDER_ID, transferId: globalRow.TRANSFER_ID });
			}


			reactivateGridList = '{"reactivateGridList":' + JSON.stringify(reactivateGridList) + '}';
			var formData = {
				"token": $("#TokenHidden").val(),
				"reactivateGridList": reactivateGridList
			};

			$.ajax({
				url: "WorkspaceServlet?C=reactivatecorrespondence",
				data: formData,
				cache: false,
				type: "POST",
				success: function(data) {
					if ((data == "false") && (globalRow.ACCEPTED == "")) {
						;
						Swal.fire({
							title: resources_failed,
							text: resources_reactivate_Failed_Linked,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'error'
						});
					} else if ((data == "false")) {
						;
						Swal.fire({
							title: resources_failed,
							text: resources_reactivate_Failed,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'error'
						});
					}
					else if (data == "DocumentLink") {
						Swal.fire({
							title: resources_failed,
							text: resources_reactivate_Link,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'error'
						});
					}
					else {
						$('.transaction_data').addClass('no_transaction');
						createDataTable();
						Swal.fire({
							title: grid_success,
							text: resources_reactivate,
							icon: 'success',
							confirmButtonText: new_corr_ok,
						});
					}

				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_reactivate_Failed,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'error'
				});
			});
		}
	})


}

function SendEmail() {
	var folderId = $('#DocumentIdHidden').val();
	var Subject = $(".transaction_title").text();
	var transferId = $('#TransferIdHidden').val();
 
	$('#sendEmailModal').modal();
	$('#iframe_sendEmail')
			.attr(
					'src',
					"ShowPageTransfer?Template=apps/ects/templates/Grid/SendEmail.html&UseFM=yes&DocumentId="
							+ folderId
							+ "&token="
							+ $("#TokenHidden").val()
							+ "&Subject="
							+ Subject
							+ "&TransferId="
							+ transferId);
 
	$('#iframe_sendEmail').on('load', function() {
		$(this).contents().find(".page-heading").hide();
	});
}

function replyTransfer() {
	var transferType = globalRow.TRANSFER_TYPE;
	if (transferType == 'TO') {
		var transferId = $('#TransferIdHidden').val();
		showReplyModel(transferId);
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}
}

function showReplyModel(transferIds) {
	Swal.fire({
		title: resources_DoYouWantToReply,
		text: grid_cannot_revert,//"لا يمكن التراجع عن ذلك!",
		html: '<input type="text" class="form-control" id="reply-comment">',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,//"نعم، !",
		cancelButtonText: grid_cannot_revert,//"لا، تراجع عن ذلك!",
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {

		if (result.value) {
			var replyComment = $('#reply-comment').val();
			result = replyToUser(replyComment, transferIds);
		}

	});
}

function replyToUser(comment, transferId) {
	$.ajax({
		type: 'POST',
		url: 'WorkspaceServlet?C=replytouser&transferIds=' + transferId + "&replyComment=" + comment,
		dataType: 'json',
		encode: true,
		contentType: 'application/json; charset=utf-8',
		success: function(data) {
			$('.transaction_data').addClass('no_transaction');
			$('.transaction_data').removeClass('multi_select');
			$('#transactions td').removeClass('td_multi_select');
			createDataTable();
			Swal.fire({
				title: grid_success,
				text: resources_sucess_reply,
				icon: 'success',
				confirmButtonText: new_corr_ok,
			})

		}
	}).fail(function(xhr) {
		Swal.fire({
			title: 'فشل',
			text: 'فشل في رد المعاملة',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})
	});
}

function SendOutGoingDirectly() {
	debugger;
	var sendOutGoingPermission = $("#sendOutGoingPermission").val();
	var categoryName = $('#DocumentCatgeoryHidden').val();
	if (categoryName == 'Outgoing' && sendOutGoingPermission == "true") {
		var transferId = $('#TransferIdHidden').val();
		var data = {
			token: $("#Token").val(),
			documentId: $("#DocumentIdHidden").val(),
			transferId: $("#TransferIdHidden").val(),
			from: "Grid"
		};
		$.ajax({
			url: "Correspondence?C=sendtoreceivingentities",
			data: data,
			type: "POST",
		}).then(function(result) {
			if (result == 'true') {
				Swal.fire({
					title: "تم بنجاح!",
					text: "تم ارسال المعاملة بنجاح",
					showCloseButton: true,
					confirmButtonText: 'حسنا',
					icon: 'success'
				});
				LoadWorkspace($("#TransferIdHidden").val(), $("#DocumentIdHidden").val());
			}
		});
	} else {

		Swal.fire({
			title: resources_Alert,
			text: resources_cannotperformthisaction,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});

	}
}

function LoadWorkspace(transferId, documentId) {
	var documentCategory = document.getElementById("DocumentCatgeoryHidden").value;

	$(window.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId=" + transferId + "&documentId=" + documentId + "&documentCatgeory=" + documentCategory + "&nodeId=30210&SearchPage=true";//Here using Node Id of Sent 
}

function RequestOriginal() {
	Swal.fire({
		title: resource_request_original,
		text: resources_Undone,
		html: '<input type="text" class="form-control" id="request-comment">',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: resources_yes,
		cancelButtonText: resources_dont_request,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {

		if (result.value) {
			var requestComment = $('#request-comment').val();

			$.ajax({
				type: 'POST',
				url: 'WorkspaceServlet?C=requestoriginal&folderId=' + $("#DocumentIdHidden").val() + '&transferId=' + $("#TransferIdHidden").val() + "&requestComment=" + requestComment + "&userId=" + $("#TokenHidden").val(),
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					if (data.result == "success") {
						Swal.fire({
							title: grid_success,
							text: resources_done,
							icon: 'success',
							confirmButtonText: new_corr_ok,
						})
					}
					else if (data.result == "pending") {
						Swal.fire({
							title: resources_failed,
							text: resources_pending_request,
							icon: 'warning',
							confirmButtonText: new_corr_ok,
						})
					}
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_send_request_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
		}

	});
}

function printReceiptNote() {
	let transferIds = [];

	var date = new Date();
	var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	var categoryName = $('#DocumentCatgeoryHidden').val();
	var reportname = "recieptNote_Internal";
	if (categoryName == 'Outgoing') {
		reportname = "recieptNote_Outgoing";

	} else if (categoryName == 'Incoming') {
		reportname = "recieptNote_Incoming";
	}
	var transferId = $('#TransferIdHidden').val();
	transferIds.push(transferId);
	var folderId = $('#DocumentIdHidden').val();

	var paramNames = "transferIds,folderIds,username,depName,fullName,currentHijriDate";
	var paramValues = transferId + "~~" + folderId + "~~" + $("#usercode").val() + "~~" + document.getElementById("departmentName").value + "~~" + document.getElementById("username").value + "~~" + currentHijriStr;

	$.ajax({
		type: 'POST',
		url: "WorkspaceServlet?C=saveRecieptReportCounter&transferIds=" + JSON.stringify(transferIds) + "&reportName=" + reportname,
		dataType: 'json',
		encode: true,
		contentType: 'application/json; charset=utf-8',
		success: function(data) {
			if (data.REPORT_COUNT != 0) {
				paramNames = paramNames + ",ReportCount";
				paramValues = paramValues + "~~" + data.REPORT_COUNT;
				var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
					+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportname + "&paramNames="
					+ paramNames + "&paramValues="
					+ paramValues;
				window.open(url);
			} else {

				Swal.fire({
					title: resources_failed,
					text: "Error in Printing Report",
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			}

		}
	}).fail(function(xhr) {
		Swal.fire({
			title: resources_failed,
			text: "Error in Printing Report",
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})
	});
}


function CreateInternal() {
	createCorrespondenceType = "Internal";
	var folderId = globalRow.FOLDER_ID;
	var transferId = globalRow.TRANSFER_ID;
	var categoryName = globalRow.TYPE;
	var fromIncoming;
	var moveAttachments;

	var transferType = globalRow.TRANSFER_TYPE;
	if (transferType == 'TO') {

		if (categoryName == 'Outgoing') {
			Swal.fire({
				title: resources_Alert,
				text: resources_CannotCreateInternalFromOutGoing,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'error'
			});

		}
		else {

			if (categoryName == "Incoming")
				fromIncoming = 1;
			else
				fromIncoming = 0;

			Swal.fire({
				title: resources_CreateInternal,
				text: resources_CreateInternalAlert,
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#DD6B55',
				confirmButtonText: new_corr_yes,
				cancelButtonText: new_corr_cncl,
				closeOnConfirm: true,
				closeOnCancel: true
			}).then(function(result) {
				if (result.value) {

					$('#moveAttachmentModal').modal('show');
					CreateTreeforMoveAttachments();


				}
			});
		}
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}
}

function CreateCircular() {
	createCorrespondenceType = "Circular";
	var folderId = globalRow.FOLDER_ID;
	var transferId = globalRow.TRANSFER_ID;
	var categoryName = globalRow.TYPE;
	var fromIncoming;
	var moveAttachments;

	var transferType = globalRow.TRANSFER_TYPE;
	var createOCircularPermission = $("#createCircularPermission").val();

	if (transferType == 'TO') {

		if (categoryName == 'Outgoing') {
			Swal.fire({
				title: resources_Alert,
				text: resources_CannotCreateCircularFromOutGoing,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'error'
			});

		}
		else if (createOCircularPermission != 'true') {
			Swal.fire({
				title: resources_Alert,
				text: resources_DontHaveCreateCircularPermission,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'error'
			});

		}
		else {

			if (categoryName == "Incoming")
				fromIncoming = 1;
			else
				fromIncoming = 0;

			Swal.fire({
				title: resources_CreateCircular,
				text: resources_CreateCircularAlert,
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#DD6B55',
				confirmButtonText: new_corr_yes,
				cancelButtonText: new_corr_cncl,
				closeOnConfirm: true,
				closeOnCancel: true
			}).then(function(result) {
				if (result.value) {

					$('#moveAttachmentModal').modal('show');
					CreateTreeforMoveAttachments();


				}
			});
		}
	}
	else {
		Swal.fire({
			title: resources_Alert,
			text: resources_CantDoActionOnCC,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'error'
		});
	}
}

function TrackFollowUpInformation() {
	$('#followUpTrackingInformation').modal();
	$("#followUpTrackingInformation .modal-body .vertical-container").html("");
	if ($("#followUpTrackingInformation .modal-body .empty-tracking").length > 0) {
		$("#followUpTrackingInformation .modal-body .empty-tracking").remove();
	}
	$.ajax({
		type: 'POST',
		url: "WorkspaceServlet?C=GetFollowUpTrackingInformation&transferId=" + globalRow.TRANSFER_ID + "&nodeId=" + $("#nodeId").val(),
		dataType: 'json',
		encode: true,
		contentType: 'application/json; charset=utf-8',
		success: function(data) {
			if (data.length > 0) {
				$("#followUpTrackingInformation .modal-body .vertical-container").show();
				for (var i = 0; i < data.length; i++) {
					$("#followUpTrackingInformation .modal-body .vertical-container").append(generateTimelineItem(data[i]));
				}
			} else {
				$("#followUpTrackingInformation .modal-body .vertical-container").hide();
				$("#followUpTrackingInformation .modal-body").append("<div class='empty-tracking'>" + resource_NoActionWasRequestedOnThisFollowUp + "</div>");
			}
		}
	});
}
function RequestCloseFollowUp() {
	Swal.fire({
		title: resources_DoYouWantToRequestACloesOfFollowUp,
		text: resources_Undone,
		html: '<div id="CloseReasonDiv" class="mb-2">'
			+ '<label>' + resources_Reason + '</label>'
			+ '</div>'
			+ '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() },
		onOpen: function() {
			getCloseReason();
		}
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {
				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				var closeReason = $("#CloseReasonList").val();
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=RequestCloseFollowUp&documentIds=" + JSON.stringify(folderIds)
						+ "&comment=" + comment + "&transferIds=" + JSON.stringify(transferIds)
						+ "&closeReason=" + closeReason + "&delegatedUserGctId=" + delegate + "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							createDataTable();
							Swal.fire({
								title: grid_success,
								text: resources_RequestSent,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_FailedToSentTheRequest,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});

			}
		}
	});
}
function ReplyStatementRequest() {
	Swal.fire({
		title: resources_DoYouWantToReplyStatementRequest,
		text: resources_Undone,
		html: '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {

				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=ReplyStatementRequest&documentIds=" + JSON.stringify(folderIds)
						+ "&comment=" + comment + "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId="
						+ delegate + "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							$("button[onclick='ReplyStatementRequest()']")[0].remove();
							createDataTable();
							Swal.fire({
								title: grid_success,
								text: resources_RequestSent,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_FailedToSentTheRequest,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});

			}
		}
	});
}
function RequestExtension() {
	Swal.fire({
		title: resources_DoYouWantToRequestExtension,
		text: resources_Undone,
		html: '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {

				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=RequestExtension&documentIds=" + JSON.stringify(folderIds) + "&comment="
						+ comment + "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId=" + delegate
						+ "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							$("button[onclick='RequestExtension()']")[0].remove();
							createDataTable();
							Swal.fire({
								title: grid_success,
								text: resources_RequestSent,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_FailedToSentTheRequest,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});
			}
		}
	});
}
function RejectExtensionRequest() {
	Swal.fire({
		title: resources_DoYouWantToRejectTheExtensionRequest,
		text: resources_Undone,
		html: '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {
				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=RejectExtensionRequest&documentIds=" + JSON.stringify(folderIds) + "&comment=" + comment
						+ "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId=" + delegate
						+ "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							$("button[onclick='RejectExtensionRequest()']")[0].remove();
							$("button[onclick='AcceptExtensionRequest()']")[0].remove();
							createDataTable();
							Swal.fire({
								title: grid_success,
								text: resources_TheRequestWasRejected,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_complete_transfer_failed,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_complete_transfer_failed,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});
			}
		}
	});
}
function AcceptExtensionRequest() {
	Swal.fire({
		title: resources_DoYouWantToAcceptExtensionRequest,
		text: resources_Undone,
		html: '<input class="form-control" id="duedate" ><br>'
			+ '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() },
		onOpen: function() {
			var d = new Date();
			var day = d.getDate();
			var month = d.getMonth() + 1;
			var year = d.getFullYear();
			var today = year + "-" + pad(month) + "-" + pad(day);
			$("#duedate").hijriDatePicker({
				locale: "ar-sa",
				allowInputToggle: true,
				isRTL: false,
				// viewMode:'months',
				keepOpen: false,
				useCurrent: false,
				hijri: false,
				//debug: true,
				showClear: false,
				showTodayButton: false,
				showClose: true,
				showSwitcher: false,
				orientation: "top auto",
				icons: {
					previous: '<i class="fa fa-angle-double-right"></i>',
					next: '<i class="fa fa-angle-double-left"></i>',
					today: del_today,
					clear: del_delete,
					close: del_close
				},
				minDate: today
			}).keydown(false);

		}
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {
				var dueDate = $('#duedate').val();
				if (dueDate == "") {
					Swal.fire({
						title: resources_failed,
						text: resources_PleaseSelectDate,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					});
					return;
				}
				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=AcceptExtensionRequest&documentIds=" + JSON.stringify(folderIds) + "&comment="
						+ comment + "&dueDate=" + dueDate + "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId="
						+ delegate + "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							$("button[onclick='RejectExtensionRequest()']")[0].remove();
							$("button[onclick='AcceptExtensionRequest()']")[0].remove();
							createDataTable();
							Swal.fire({
								title: grid_success,
								text: resources_RequestSent,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_FailedToSentTheRequest,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});
			}
		}
	});
}
function CloseFollowUp() {
	Swal.fire({
		title: resources_DoYouWantToCloseOfFollowUp,
		text: resources_Undone,
		html: '<div id="CloseReasonDiv" class="mb-2">'
			+ '<label>' + resources_Reason + '</label>'
			+ '</div>'
			+ '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() },
		onOpen: function() {
			getCloseReason();
		}
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {
				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				var folderIds = [];
				if (transactions_table != undefined) {
					var selectedTransfers = transactions_table.rows('.selected').data();
					if (selectedTransfers.length > 1) {
						for (var i = 0; i < selectedTransfers.length; i++) {
							transferIds.push(selectedTransfers[i].TRANSFER_ID);
							folderIds.push(selectedTransfers[i].FOLDER_ID);
						}
					} else {
						if (selectedTransfers.length == 1) {
							transferIds.push(selectedTransfers[0].TRANSFER_ID);
							folderIds.push(selectedTransfers[0].FOLDER_ID);
						} else {
							if (globalRow != undefined) {
								transferIds.push(globalRow.TRANSFER_ID);
								folderIds.push(globalRow.FOLDER_ID);
							}
						}
					}
				}
				var closeReason = $("#CloseReasonList").val();
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=CloseFollowUp&documentIds=" + JSON.stringify(folderIds) + "&comment="
						+ comment + "&transferIds=" + JSON.stringify(transferIds) + "&closeReason=" + closeReason + "&delegatedUserGctId="
						+ delegate + "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							$('.transaction_data').addClass('no_transaction');
							$("#close_multi_select").click();
							createDataTable();
							top.refreshMainMenuCount();
							Swal.fire({
								title: grid_success,
								text: resources_RequestSent,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_FailedToSentTheRequest,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});
			}
		}
	});
}
function RequestStatement() {
	Swal.fire({
		title: resources_DoYouWantToRequestStatement,
		text: resources_Undone,
		html: '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {
				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=RequestStatement&documentIds=" + JSON.stringify(folderIds) + "&comment="
						+ comment + "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId=" + delegate
						+ "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							createDataTable();
							Swal.fire({
								title: grid_success,
								text: resources_RequestSent,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_FailedToSentTheRequest,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});
			}
		}
	});
}
function OpenFollowUp() {
	Swal.fire({
		title: resources_reactivateFollowUpConfirmation,
		text: resources_Undone,
		html: '<textarea rows="5" class="form-control" id="comment-area"></textarea>',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_yes,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {
			var comment = $('#comment-area').val();
			if (comment == "") {

				Swal.fire({
					title: resources_failed,
					text: resources_PleasefillComment,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				});
				return;

			} else {
				var delegate;
				if ($("#DelegatedUserGtIdHidden").val() != '') {
					delegate = $("#DelegatedUserGtIdHidden").val();
				}
				else {
					delegate = 0;
				}
				var transferIds = [];
				transferIds.push(globalRow.TRANSFER_ID);
				var folderIds = [];
				folderIds.push(globalRow.FOLDER_ID);
				$.ajax({
					type: 'POST',
					url: "WorkspaceServlet?C=OpenFollowUp&documentIds=" + JSON.stringify(folderIds) + "&comment="
						+ comment + "&transferIds=" + JSON.stringify(transferIds) + "&delegatedUserGctId=" + delegate
						+ "&token=" + $("#TokenHidden").val()
						+ "&transferFromId=" + $("#transferFromIdHidden").val()
						+ "&transferToId=" + $("#transferToIdHidden").val()
						+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
						+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
						+ "&referenceNumber=" + $("#ReferenceNumberHidden").val(),
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function(data) {
						if (data.Success) {
							$('.transaction_data').addClass('no_transaction');
							$("#close_multi_select").click();
							createDataTable();
							top.refreshMainMenuCount();
							Swal.fire({
								title: grid_success,
								text: resources_reactivatedSuccessfully,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
						} else {
							Swal.fire({
								title: resources_failed,
								text: resources_reactivate_Failed,
								icon: 'warning',
								confirmButtonText: new_corr_ok,
							})
						}
					}
				}).fail(function(xhr) {
					Swal.fire({
						title: resources_failed,
						text: resources_FailedToSentTheRequest,
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				});
			}
		}
	});
}
function getCloseReason() {
	$.ajax({
		type: 'POST',
		url: "WorkspaceServlet?C=getFollowUpCloseReason",
		dataType: 'json',
		encode: true,
		async: false,
		contentType: 'application/json; charset=utf-8',
		success: function(data) {
			var hash = new Object();
			for (var i = 0; i < data.length; i++) {
				var key = data[i].Id;
				hash[key] = data[i].Reason;
			}
			var add = new LinkControl(window, document);
			add.setCtrlType("combo");
			add.setLinkType("combo");
			add.setName("CloseReasonList");
			add.setParent($("#CloseReasonDiv"));
			add.setValues(hash);
			add.initiate();
		}
	});
}

function generateTimelineItem(data) {
	var icon = "fa fa-briefcase";
	var color = "bg-primary";
	if (data.ActionIcon != undefined && data.ActionIcon != null && data.ActionIcon != "") {
		icon = data.ActionIcon;
	}
	if (data.ActionColor != undefined && data.ActionColor != null && data.ActionColor != "") {
		color = data.ActionColor;
	}
	var item = '';
	item += '<div class="vertical-timeline-block">'
	item += '<div class="vertical-timeline-icon ' + color + '">'
	item += '<i class="' + icon + '"></i>'
	item += '</div>'
	item += '<div class="vertical-timeline-content">'
	item += '<h2>' + data.Action + '</h2>'
	if (data.CloseReason != undefined) {
		item += '<p><b>' + resources_ClosureReason + ' : </b>' + data.CloseReason + '</p>'
	}
	if (data.ActionComment != undefined) {
		item += '<p><b>' + resources_Comment + ' : </b>' + data.ActionComment + '</p>'
	}
	item += '<p><b>' + resources_FromUser + ' : </b>' + data.ActionFrom + '</p>'
	item += '<p><b>' + resources_Date + ' : </b>' + data.ActionTime + ' ' + data.ActionDate.split(" ")[0] + '</p>'
	item += '</div>'
	item += '</div>';
	return item;
}

function SendFollowUpEmail() {
	var folderId = $('#DocumentIdHidden').val();
	var Subject = $(".transaction_title").text();
	var transferId = $('#TransferIdHidden').val();
	var nodeId = $('#nodeId').val();
	$('#sendEmailModal').modal();
	$('#iframe_sendEmail').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Grid/SendFollowUpEmail.html&UseFM=yes&TransferId="
		+ transferId + "&DocumentId=" + folderId + "&token=" + $("#TokenHidden").val() + "&Subject=" + Subject
		+ "&transferFromId=" + $("#transferFromIdHidden").val()
		+ "&transferToId=" + $("#transferToIdHidden").val()
		+ "&transferFromDeptId=" + $("#transferFromDeptIdHidden").val()
		+ "&transferToDeptId=" + $("#transferToDeptIdHidden").val()
		+ "&referenceNumber=" + $("#ReferenceNumberHidden").val()
		+ "&nodeId=" + nodeId);

	$('#iframe_sendEmail').on('load', function() {
		$(this).contents().find(".page-heading").hide();
	});
}

function showViewer() {
	if ($("#transfer-detail").length > 0) {
		$('#transfer-detail').addClass("col-lg-7").removeClass("col-lg-12");
		$('#box_viewer').show();
	}
}
function hideViewer() {
	if ($("#transfer-detail").length > 0) {
		$('#transfer-detail').addClass("col-lg-12").removeClass("col-lg-7");
		$('#box_viewer').hide();
	}
}

function WorkflowAccept() {
	debugger;
	Swal.fire({
		title: resources_Accept_Correspondence,
		text: resources_Wanna_Accept_Correspondence,
		html: '<input type="text" class="form-control"  id="accept-reason">',
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#DD3333',
		confirmButtonText: new_corr_yes,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			var folderId = globalRow.FOLDER_ID;
			var transferId = globalRow.TRANSFER_ID;
			var accept = $('#accept-reason').val();
			$.ajax({
				type: 'POST',
				url: "WorkflowManagementServlet?C=WorkflowAccept&folderId=" + folderId + "&transferId=" + transferId + "&transferComment=" + accept,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					$('.transaction_data').addClass('no_transaction');
					createDataTable();
					Swal.fire({
						title: resources_Request_Accepted,
						text: resources_Request_Successfully_Accepted,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					});
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
		}
	});
}

function WorkflowReject() {
	Swal.fire({
		title: `${resources_reject_reason} <span style="color: red;">*</span>`,
		text: resources_reject_transfer,
		html: '<input type="text" class="form-control" id="reject-reason">',
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#DD3333',
		confirmButtonText: new_corr_yes,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true,
		preConfirm: () => {
        const reason = document.getElementById('reject-reason').value;
	        if (!reason) {
	            Swal.showValidationMessage(resources_reject_reason);
	            return false;
	        }
	        return reason;
    	}
	}).then(function(result) {
		if (result.value) {
			var folderId = globalRow.FOLDER_ID;
			var transferId = globalRow.TRANSFER_ID;
			var reject = $('#reject-reason').val();
			$.ajax({
				type: 'POST',
				url: "WorkflowManagementServlet?C=WorkflowReject&folderId=" + folderId + "&transferId=" + transferId + "&transferComment=" + reject,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					$('.transaction_data').addClass('no_transaction');
					createDataTable();
					Swal.fire({
						title: del_rejected,
						text: resources_sucess_reject,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					});
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
		}
	});
}

function WorkflowReturn() {
	Swal.fire({
		title: `${resources_return_reason} <span style="color: red;">*</span>`,
		text: resources_reject_transfer,
		html: '<input type="text" class="form-control"  id="return-reason">',
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#DD3333',
		confirmButtonText: new_corr_yes,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true,
		preConfirm: () => {
        const reason = document.getElementById('return-reason').value;
	        if (!reason) {
	            Swal.showValidationMessage(resources_return_reason);
	            return false;
	        }
	        return reason;
    	}		
	}).then(function(result) {
		if (result.value) {
			var folderId = globalRow.FOLDER_ID;
			var transferId = globalRow.TRANSFER_ID;
			var wf_return = $('#return-reason').val();
			$.ajax({
				type: 'POST',
				url: "WorkflowManagementServlet?C=WorkflowReturn&folderId=" + folderId + "&transferId=" + transferId + "&transferComment=" + wf_return,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					console.log(data)
					if(data.status =="First_node"){
						Swal.fire({
							title: resources_firstnode ,
							text: resources_endnotreturn,
							icon: 'warning',
							confirmButtonText: new_corr_ok,
						});
					}else{
						Swal.fire({
							title: resources_sucess_return ,
							text: resources_sucess_return,
							icon: 'success',
							confirmButtonText: new_corr_ok,
						});
						$('.transaction_data').addClass('no_transaction');
						createDataTable();
					}

					
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
		}
	});
}

function WorkflowEnd() {
	// alert('WorkflowEnd ' + globalRow.FOLDER_ID)
	Swal.fire({
		title: `${resources_end_reason} <span style="color: red;">*</span>`,
		text: resources_reject_transfer,
		html: '<input type="text" class="form-control"  id="end-reason">',
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#DD3333',
		confirmButtonText: new_corr_yes,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true,
		preConfirm: () => {
        const reason = document.getElementById('end-reason').value;
	        if (!reason) {
	            Swal.showValidationMessage(resources_end_reason);
	            return false;
	        }
	        return reason;
    	}
	}).then(function(result) {
		if (result.value) {
			var folderId = globalRow.FOLDER_ID;
			var transferId = globalRow.TRANSFER_ID;
			var wf_end = $('#end-reason').val();
			$.ajax({
				type: 'POST',
				url: "WorkflowManagementServlet?C=WorkflowEnd&folderId=" + folderId + "&transferId=" + transferId + "&transferComment=" + wf_end,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					$('.transaction_data').addClass('no_transaction');
					createDataTable();
					Swal.fire({
						title: resources_sucess_end,
						text: resources_sucess_end,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					});
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
		}
	});
}


function archiveCorrespondence(){
	debugger;
	var categoryName = $('#DocumentCatgeoryHidden').val();
	if(categoryName==='Outgoing'){
		archiveCorrespondenceOutgoing();
	}else{
			var Label=globalRow.LABEL;
			var H_date=globalRow.FOLDER_DUEDATE_HIJRI;
			var G_date=globalRow.FOLDER_DUEDATE;
			var Notes=globalRow.TRANSFER_NOTE;
			var transferId = globalRow.FOLDER_ID;
			$.ajax({
				type: 'POST',
				url: "Correspondence?C=archivecorrespondence&transferId="+transferId+"&Label=" + Label + "&H_date=" + H_date + "&G_date=" + G_date+ "&Notes=" + Notes,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					$('.transaction_data').addClass('no_transaction');
					createDataTable();
					Swal.fire({
						title: resource_archived_done,
						text: resource_archived_done,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					});
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
			}
		}
		
		function archiveCorrespondenceOutgoing(){
	debugger;
	var categoryName = $('#DocumentCatgeoryHidden').val();
			var Label=globalRow.LABEL;
			var H_date=globalRow.FOLDER_DUEDATE_HIJRI;
			var G_date=globalRow.FOLDER_DUEDATE;
			var Notes=globalRow.TRANSFER_NOTE;
			var transferId = globalRow.FOLDER_ID;
			$.ajax({
				type: 'POST',
				url: "Correspondence?C=archiveoutgoingcorrespondence&transferId="+transferId+"&Label=" + Label + "&H_date=" + H_date + "&G_date=" + G_date+ "&Notes=" + Notes,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					$('.transaction_data').addClass('no_transaction');
					createDataTable();
					Swal.fire({
						title: resource_archived_done,
						text: resource_archived_done,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					});
				}
			}).fail(function(xhr) {
				Swal.fire({
					title: resources_failed,
					text: resources_failed,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			});
		}
		
	
	

			function initializeWorkflowsList(iframeContents, selectedWorkflowId) {

			    var $workflowSelect = iframeContents.find('#workflow-list');

			    if (selectedWorkflowId) {
			        // نحتاج نجيب اسم workflow عشان نحدده في select2
			        $.ajax({
			            url: "WorkflowManagementServlet?C=getworkflowsbyuserenabled",
			            type: "POST",
			            dataType: "json",
			            data: { search: "" }, // ممكن تمرر مصطلح بحث فارغ
			            success: function(result) {
			                var selectedWorkflow = result.find(w => w.DKEY == selectedWorkflowId);
			                if (selectedWorkflow) {
			                    // نضيف العنصر المختار للـ select2 إذا مش موجود
			                    var option = new Option(selectedWorkflow.NAME, selectedWorkflow.DKEY, true, true);
			                    $workflowSelect.append(option).trigger('change');
			                }
			            }
			        });
			    }
			}



