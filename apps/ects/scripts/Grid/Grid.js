var totalDataTableRecords = "";
var searchFields = ""; 
var additionalWhere = "";
var managefolderCondition = "";
var orderBy = "TRANSFER_DATE DESC";
var nodeId = document.getElementById("nodeId").value;
var MenuMode = document.getElementById("MenuMode").value;

var PreviousStructureName;
var PreviousUserName;
var nodeName; 
var FolderView;
var DocumentId;
var documentCatgeory;
var transferId;
var ViewMode;
var imagesRootFolder;
var containerDivId;
var isAccepted;
var transactions_table;
var globalRow;
var lang;
var language = $(window.parent.document).find('#UserLanguage').val();
if (!language) {
	var language = $(window.parent.parent.document).find('#UserLanguage').val();
}
if (language == 'ar' || language == 'AR') {
	lang = "ar";
} else {
	lang = "en";
}
$(window).resize(function() {
//	jsPlumb.repaintEverything();
});
$(document).ready(function() {

	document.getElementById("searchfield").value = '';
	searchFields = "";
	imagesRootFolder = 'apps/ctsc/images/Resources/';
	containerDivId = 'taskActionBar';

	var manageFolderId = $("#manageFolderId").val();
	var manageFolderType = $("#manageFolderType").val();
	if (manageFolderType == "internal") {
			managefolderCondition = "  and (TRANSFER_FROM_DEPT_ID in (select value AS LIST FROM STRING_SPLIT( (select DEPTS_ID from CTS_MANAGEFOLDER where dkey=" + manageFolderId + ") , ',')) )";

	} else if (manageFolderType == "external") {
			managefolderCondition = "  and (SOURCE in (select value AS LIST FROM STRING_SPLIT( (select DEPTS_ID from CTS_MANAGEFOLDER where dkey=" + manageFolderId + ") , ','))) and Type='Incoming'";
	}


	createDataTable();
	BuildMainMenu("multiselect");
	if (MenuMode != "Inbox")
		$(".multiselectAcceptReject").hide();
	// $(window.parent.document).find("#iframe_container_inside")[0].src="ShowPage?Template=apps/ects/templates/Correspondence/TransactionType.html&category=Internal&main-section=3525_Main&extra-section=3525_Sub&physAttachments-section=3272&links-section=3053";
	// $(window.parent.document).find('#genericModal').modal()

	$("#searchfield").keypress(function(event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});


	$('.toggle_file_form').on('click', function() {
		$('.file_form').toggleClass('hide');
		fillAttachmentStructures("attachmentStructureList", "attachmentStructureDiv");
		fillAttachmentTypes();
	});


	//
	$('#expand_screen_height').on('click', function() {
		$('.dataTables_scroll').toggleClass('max_height100');
	});

	$("#expand_screen").on("click", function() {
		if ($('#expand1').hasClass('col-lg-3')) {
			$('#expand1').addClass("col-lg-12").removeClass("col-lg-3");
			$('#expand2').addClass("col-lg-12").removeClass("col-lg-9");
			$("#only_transaction").hide();
		} else {
			$("#only_transaction").show();
			$('#expand2').hide("");// slow
			$('#expand1').addClass("col-lg-3").removeClass("col-lg-12");
			$('#expand2').addClass("col-lg-9").removeClass("col-lg-12");
			$('#expand2').show("");// slow
			$('.dataTables_scroll .slimScrollDiv').removeClass('max_height100');
		}
	});

	$("#only_transaction").on("click", function() {
		$("#only_transaction .fa").toggleClass('fa-compress');
		if ($('#expand1').hasClass('col-lg-3')) {
			$('#expand1').hide()
			$('#expand1').removeClass("col-lg-3");
			$('#expand2').addClass("col-lg-12").removeClass("col-lg-9");
		} else {
			$('#expand1').show();
			$('#expand1').addClass("col-lg-3").removeClass("col-lg-12");
			$('#expand2').addClass("col-lg-9").removeClass("col-lg-12");
			$('.dataTables_scroll .slimScrollDiv').removeClass('max_height100');
		}
	});

	if ($("#nodeName").val() != "AllCorrespondencesNewPersonal_NEW") {
		$(".Certified").hide();
	}

	// Change div Size
	$('#block_lg').on('click', function() {
		$('.file-box').removeClass('col-lg-3');
		$('.file-box').addClass('col-lg-12');
	});
	$('#block_sm').on('click', function() {
		$('.file-box').removeClass('col-lg-12');
		$('.file-box').addClass('col-lg-3');
	});
	$('.block_expand').on('click', function() {
		var block = $(this).parents(".file-box");
		if (block.hasClass('col-lg-3')) {
			block.removeClass('col-lg-3');
			block.addClass('col-lg-12');
		} else {
			block.removeClass('col-lg-12');
			block.addClass('col-lg-3');
		}
	});



	/*===sweetalert===*/
	$('.successSweet').click(function() {
		swal({
			title: new_corr_scss_title,
			text: new_corr_scss_desc,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'success'
		});
	});

	$('#followUpTrackingInformation').on('hidden.bs.modal', function() {
		$("#followUpTrackingInformation .modal-body .vertical-container").html("");
	});

	$('.deleteBtn').click(function() {
		swal({
			title: new_corr_fire_title,
			text: new_corr_fire_desc,
			type: "warning",
			showCancelButton: true,
			confirmButtonColor: "#DD6B55",
			confirmButtonText: del_yes_delete,
			cancelButtonText: new_corr_cncl,
			closeOnConfirm: false,
			closeOnCancel: false
		},
			function(isConfirm) {
				if (isConfirm) {
					swal({ title: del_deleted, text: del_deleted_success, type: "success", confirmButtonText: new_corr_ok });
				} else {
					swal({ title: new_corr_cancel, text: grid_not_deleted, type: "error", confirmButtonText: new_corr_ok });
				}
			});
	});

	if ($("#MenuMode").val() != "Sent") {
		$(".sentByMeLi").hide();
	}
	if(nodeId == 40247) {
		$("#screen-8-tab").show()
	}
});


function SearchFields() {
	totalDataTableRecords = "";
	searchFields = document.getElementById("searchfield").value;
	createDataTable();
}



function BuildMainMenu(ContainerDiv) {
	$.ajax(
		{
			url: 'CTSC?C=ViewActions&token=108740&viewName=CTS_GRID&categoryId=' + nodeId,
			async: false
		}).then(
			function(data) {
				var taskActionBarDiv = "";
				$("#taskActionBar").html("");
				for (var i = 0; i < data.length; i++) {
debugger;
					if ($('#DocumentCatgeoryHidden').val() == "Outgoing" && data[i].Name == "CreateOutgoing")
						continue;
					
					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "CreateOutgoing")
						continue;
					
					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "Send_By_Email")
						continue;
					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "EditCor")
						continue;
					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "ReplyUser")
						continue;
					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "MultipleTransfer")
						continue;
					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "PrintBarcode")
						continue;

					if ($('#TransferTypeViewHidden').val() == "CC" && data[i].Name == "CreateInternal")
						continue;
					
					if ($('#DocumentCatgeoryHidden').val() == "Internal" && data[i].Name == "CreateInternal")
											continue;
					if ( data[i].Name == "Archive" && $('#TransferTypeViewHidden').val() == "CC" )
						continue;
						if ( data[i].Name == "Archive" && MenuMode=="Sent" && $('#DocumentCatgeoryHidden').val() != "Outgoing" )
						continue;
					if ($("#sendOutGoingPermission").val() != "true" && data[i].Name == "SendOutGoingDirectly")
						continue;
					if ($('#DocumentCatgeoryHidden').val() != "Outgoing" && data[i].Name == "SendOutGoingDirectly")
						continue;
					if ($('#createOutGoingPermission').val() != "true" && data[i].Name == "CreateOutgoing")
						continue;
					if ($('#cts_managecorrespondence').val() != "true" && data[i].Name == "EditCor" && MenuMode=="Inbox")
						continue;
					if (data[i].Name == "CreateCircular")
											continue;
					
					if(ContainerDiv!="multiselect" 
						&& globalRow.WORKFLOW_CURRENT_OPERATORS != undefined && globalRow.WORKFLOW_CURRENT_OPERATORS != ""){
					
					if(data[i].Name=="EditCor"){
						continue;
					}
					}
					
					if ($("#cts_workflow_end").val() != "true" && data[i].Name == "WorkflowEnd")
						continue;
					if ($("#cts_workflow_reject").val() != "true" && data[i].Name == "Workflow_Reject")
						continue;
					if ($("#cts_workflow_accept").val() != "true" && data[i].Name == "Workflow_Accept")
						continue;
					if ($("#cts_workflow_return").val() != "true" && data[i].Name == "WorkflowReturn")
						continue;
					
					
					var btnClass;
					switch (data[i].Name) {
						case "StatusFilter": // تصفية الحالة
							btnClass = "btn-primary";
							break;
						case "Accept": // إستلام
							btnClass = "btn-primary";
							break;
						case "sendCC": // تحويل صور
							btnClass = "btn-primary";
							break;
						case "MultipleTransfer": // تحويل
							btnClass = "btn-primary";
							break;
						case "EditCor": // تحرير
							btnClass = "btn-warning";
							break;
						case "Deny": // رفض
							btnClass = "btn-danger";
							break;
						case "PrintBarcode": // طباعة الباركود
							btnClass = "btn-primary";
							break;
						case "Visual Track": // تتبع احالات
							btnClass = "btn-primary";
							break;
						case "GenerateTransferTemplate": // نموذج إحالة
							btnClass = "btn-primary";
							break;
						case "OpenLaserficheAttachment": // فتح مرفق النظام القديم
							btnClass = "btn-warning";
							break;
						case "CompleteCorrespondence": // اغلاق للحفظ
							btnClass = "btn-primary";
							break;
						case "OthersGrid": // غيره
							btnClass = "btn-primary";
							break;
						default:
							btnClass = "btn-primary";
					}

					if (ContainerDiv != "multiselect" || (ContainerDiv == "multiselect" && data[i].MultiSelect == "true")) {


						if (ContainerDiv == "tb_Actions_AcceptedButon" && data[i].Function == "acceptTransferIn()") {
							if (data[i].ParentId == 0
								&& ((sessionStorage.isResponsive == '1' && data[i].Name != 'Preview') || sessionStorage.isResponsive == '0')
								&& data[i].Name != "visualTracking"
								&& data[i].Name != "SaveRank") {

								taskActionBarDiv = taskActionBarDiv + '<button class="btn btn-sm ' + btnClass + '" onClick="' + data[i].Function + '"><i class="' + data[i].Image + '"></i> ' + data[i].Text + '</button>';
							}
						}
						else {
							if (data[i].ParentId == 0) {
								if ((MenuMode == "FU_INC" || MenuMode == "FU_OUT") && ContainerDiv != "multiselect") {
									var extensionRequest = "";
									var statementRequest = "";
									if (globalRow.EXTENSION_REQUEST != undefined) {
										extensionRequest = globalRow.EXTENSION_REQUEST;
									}
									if (globalRow.STATEMENT_REQUEST != undefined) {
										statementRequest = globalRow.STATEMENT_REQUEST;
									}
									if (data[i].Name == "RequestExtension" && extensionRequest == "1") {
										continue;
									}
									if (data[i].Name == "ReplyStatementRequest" && statementRequest != "1") {
										continue;
									}
									if ((data[i].Name == "RejectExtensionRequest" || data[i].Name == "AcceptExtensionRequest") && extensionRequest != "1") {
										continue;
									}
								}
								
								taskActionBarDiv = taskActionBarDiv + '<button id="'+data[i].Name+'" class="btn btn-sm ' + btnClass + '" onClick="' + data[i].Function + '"><i class="' + data[i].Image + '"></i> ' + data[i].Text + '</button>';
							}
						}

					}
				}

				if (ContainerDiv == "multiselect") {

					$("#MultipleTaskActionBar").append(taskActionBarDiv);



				} else {
					$("#taskActionBar").append(taskActionBarDiv);
				}


			}).fail(function(xhre) {
				alert(1);
			});
}


function EditMode(type) {
	if (type === true) {
		// then active edit mode
		// $('.do_receive').hide();
		$("#expand2 form :input").prop("disabled", false);
		$("#expand2 tr td:last-child").show();
		$("#expand2 tr th:last-child").show();
		// $("#expand2 .cts_btns").css('display', 'inline-block');
		$("#expand2 form").prop("hidden", false);
		$("#expand2 .write-action").show();
	} else {
		// then read only mode
		// $('.do_receive').show();
		$("#expand2 form :input").prop("disabled", true);
		$("#expand2 tr td:last-child").hide();
		$("#expand2 tr th:last-child").hide();
		// $("#expand2 .cts_btns").hide();
		$("#expand2 form").prop("hidden", true);
		$("#expand2 .write-action").hide();
	}
}




function LoadTransfer(folderId, transferId, type) {
	debugger;
	showViewer();
	$.ajax({ url: 'WorkspaceServlet?C=GetTransferById&transferId=' + transferId + '&documentCatgeory=' + type + '&documentId=' + folderId, type: 'POST' })
		.then(
			function(result) {
				$("#transferInfo").html("");
				$("#folderInfo").html("");
				var li = "";
				var obj = result[0];
				var li2 = "";
				var obj2 = result[1];
				for (var i = 0; i < obj.length; i++) {
					for (var index in obj[i]) {
						li += '<li><strong>'
							+ index
							+ '</strong>&nbsp;<bdi>'
							+ obj[i][index]
							+ '</bdi></li>';
					}
				}
				for (var i = 0; i < obj2.length; i++) {
					for (var index in obj2[i]) {
						li2 += '<li><strong>'
							+ index
							+ '</strong>&nbsp;<bdi>'
							+ obj2[i][index]
							+ '</bdi></li>';
					}
				}
				$("#transferInfo").append(li);
				$("#folderInfo").append(li2);

				var obj3 = result[2];
				for (var i = 0; i < obj3.length; i++) {
					for (var index in obj3[i]) {
						if (index == 'CREATOR_DEPT_TYPE') {
							$("#creatorDeptType").val(obj3[i][index]);
						}
					}
				}

				var persons = result[3];
				buildPersonsTable(persons);

				//M3amer --- getAttachmentDetails
				var attachmentDetails = result[4];

				var itemId = attachmentDetails.itemId;
				var attachmentId = attachmentDetails.attachmentId;
				var isApproveRequired = attachmentDetails.isApproveRequired;
				if (itemId != '' && attachmentId != '') {
					openGridViewer(itemId, attachmentId, isApproveRequired);
					$('.emptyOverlay').css('display', 'none');
				}
				else {
					document.getElementById("iframe_container_inside").src = '';
					$('.emptyOverlay').css('display', 'flex');
				}
			});
}

function createDataTable() {

	totalDataTableRecords = "";

	if ($.fn.dataTable.isDataTable('#transactions_list')) {
		$('#transactions_list').DataTable().clear();
		$('#transactions_list').DataTable().destroy();
	}


	/* ===dataTables-cts=== */
	transactions_table = $('#transactions_list').DataTable({
		ordering: false,
		filter: false,
		language: {
			"url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
		},
		pagingType: 'full',
		pageLength: 10,
		responsive: true,
		dom: '<"html5buttons"B>lTfgitp', //lTfgitp >> i to show information summary
		// =============================
		/* ajax: "test_files/transactions-ar.txt", */
		'bJQueryUI': true,
		"processing": true,
		"serverSide": true,
		"deferRender": true,

		"ajax": {
			"url": "GetCTSRecords",
			"type": "POST",
			"data": function(d) {
				return $.extend({}, d, {
					"NodeId": nodeId,
					"NodeName": "",
					"delegationGctId": null,
					"delegatedDepartment": null,
					"Where": "",
					"OrderBy": orderBy,
					"JSONCTS": "true",
					"FieldList": "min",
					"totalDataTableRecords": totalDataTableRecords,
					"additionalFilter": searchFields,
					"iconsToDisplay": 1,
					"additionalWhere": additionalWhere + managefolderCondition,
					"DocCount": "no",
					"LinkType": "both",
					"auditOperation": "",
					"auditToken": "",
					"fromWhere": ""
				});
			}
		},
		"initComplete": function(settings, json) {
			totalDataTableRecords = json.totalDataTableRecords;
		},
		createdRow: function(row, data, dataIndex) {
			if (data.PRIVACY_ID == '1') {
				$(row).addClass('success-element');
			}
			else if (data.PRIVACY_ID == '2') {
				$(row).addClass('info-element');
			}
			else if (data.PRIVACY_ID == '3') {
				$(row).addClass('warning-element');
			}
			else if (data.PRIVACY_ID == '4') {
				$(row).addClass('danger-element');
			}

			if (data.REJECTED == '1') {
				//
			}

			if (data.ATTACHMENT_NUM != undefined && data.ATTACHMENT_NUM != '' && data.ATTACHMENT_NUM.trim() != '') {
				$(row).addClass('is_attachment');
			}
			if (data.ACCEPTED != undefined && data.ACCEPTED == "1") {
				$(row).addClass('is_received');
			}


		},
		columns: [
			{
				class: 'td_row',
				data: function(row) {

					var referenceNumber = row.REFERENCE_NUMBER;
					var referenceNumberAr = convertNumberToArabic(referenceNumber);
					if (row.PRIVACY_ID > 2) {
						referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
					}

					var returnStr = "<label class='chech_container'><input type='checkbox' class='tr_check'  name='item_" + row.FOLDER_ID + "' /><span class='checkmark'></span></label>" +
						"<div class='item_info'><p><span>" + row.LABEL + "</span>&nbsp;<span class='badge badge-danger'>" + grid_late + "</span></p>" +
						"<div class='agile-detail'>";
					if (lang == "ar") {
						returnStr = returnStr + "<p><i class='fa fa-slack'></i><span class='refNumAr'>&nbsp;" + referenceNumberAr + "&nbsp;</span>";
					}
					else {
						returnStr = returnStr + "<p><i class='fa fa-slack'></i><span class='refNumAr'>&nbsp;" + referenceNumber + "&nbsp;</span>";
					}
					if (lang == "ar") {
						if (row.PRIVACY_ID > 2) {
							returnStr = returnStr + "<span class='badge badge-red'>" + row.TYPE_NAME_AR + "</span></p>";
						}
						else {
							returnStr = returnStr + "<span class='badge badge-success'>" + row.TYPE_NAME_AR + "</span></p>";
						}
					}
					else {
						if (row.PRIVACY_ID > 2) {
							returnStr = returnStr + "<span class='badge badge-red'>" + row.TYPE + "</span></p>";
						}
						else {
							returnStr = returnStr + "<span class='badge badge-success'>" + row.TYPE + "</span></p>";
						}
					}

					if (row.IS_MIGRATED == 1) {
						returnStr = returnStr + "<p><span class='badge badge-red'> مهجر</span></p></p>";
					}

					//                    returnStr=returnStr+ "<p><i class='fa fa-desktop'></i>&nbsp;" + row.SOURCE_DESC + "</p>";
					if (lang == "ar") {
						returnStr += "<p><i class='fa fa-desktop'></i>&nbsp;" + row.SOURCE_DESC + "</p>";
					} else {
						returnStr += "<p><i class='fa fa-desktop'></i>&nbsp;" + row.SOURCE_DESC_EN + "</p>";
					}
					if (MenuMode == "Inbox") {
						if (lang == "ar") {
							returnStr += "<p><i class='fa fa-hand-o-left'></i>&nbsp;" + row.TRANSFER_FROM_DEPT_AR + "</p>";
						} else {
							returnStr += "<p><i class='fa fa-hand-o-left'></i>&nbsp;" + row.TRANSFER_FROM_DEPT_EN + "</p>";
						}
					}
					else {
						//                		returnStr += "<p><i class='fa fa-hand-o-left'></i>&nbsp;" + row.TRANSFER_RECIPIENT_AR + "</p>";
						if (lang == "ar") {
							returnStr += "<p><i class='fa fa-hand-o-left'></i>&nbsp;" + row.TRANSFER_RECIPIENT_AR + "</p>";
						} else {
							returnStr += "<p><i class='fa fa-hand-o-left'></i>&nbsp;" + row.TRANSFER_RECIPIENT_EN + "</p>";
						}
					}

					returnStr += "</div>";
					returnStr += "<div class='ass_icons'>";
					returnStr += "<p class='attachment_p'><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + grid_attach_founded + "'><i class='fa fa-paperclip'></i></span></p>";
					var iconCount = 0;
					if (row.EXTENSION_REQUEST != undefined) {
						iconCount = iconCount + 1;
						if (row.EXTENSION_REQUEST == '1') {
							returnStr += "<p><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_requestExtension + "'><i class='fa fa-calendar-plus-o'></i></span></p>";
						} else if (row.EXTENSION_REQUEST == '2') {
							returnStr += "<p><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_acceptExtensionRequest + "'><i class='fa fa-calendar-check-o'></i></span></p>";
						} else if (row.EXTENSION_REQUEST == '3') {
							returnStr += "<p><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_rejectExtensionRequest + "'><i class='fa fa-calendar-times-o'></i></span></p>";
						}
					}
					if (row.STATEMENT_REQUEST != undefined) {
						iconCount = iconCount + 1;
						if (row.STATEMENT_REQUEST == '1') {
							returnStr += "<p><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_requestStatement + "'><i class='fa fa-comments-o'></i></span></p>";
						} else if (row.STATEMENT_REQUEST == '2') {
							returnStr += "<p><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_replyStatementRequest + "'><i class='fa fa-comments'></i></span></p>";
						}
					}
					if (row.FINISH_REQUEST != undefined) {
						iconCount = iconCount + 1;
						if (row.FINISH_REQUEST == '1') {
							returnStr += "<p><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_finishRequest + "'><i class='fa fa-flag-o'></i></span></p>";
						}
					}



					if (row.TRANSFER_TYPE == 'CC') {
						returnStr += "<p class='carbon_copy_p'><i class='fa fa-cc' data-toggle='tooltip' data-placement='right' title='" + resources_CarbonCopy + "'></i></p>";
					}
					if (row.IS_ELECTRONIC === "4") {
						returnStr += "<p ><i class='fa fa-file'  data-toggle='tooltip' data-placement='right' title='" + resources_Archive + "' ></i></p>";
					}
					if (row.TRANSFER_FOLLOWUP == '1' && !(nodeId == 6635 || nodeId == 6637)) {
						returnStr += "<p class='is_followup_p'><i class='fa fa-eye' data-toggle='tooltip' data-placement='right' title='" + resources_FollowupGrid + "'></i></p>";
					}

					if (row.REJECTED == '1') {
						returnStr += "<p class='is_rejected_p'><i class='fa fa-ban' data-toggle='tooltip' data-placement='right' title='" + resources_RejectedNotification + "'></i></p>";
					}
					returnStr += "<p class='received_p'><span class='btn btn-xs btn-white' data-toggle='tooltip' data-placement='right' title='" + resources_Accepted + "'><i class='fa fa-lock'></i></span></p>";
					returnStr += "</div></div>";

					return returnStr;
				}
			}
		],
		order: [[0, 'asc']],
		scrollY: "600px",
		select: {
			style: 'multi',
			selector: 'td:first-child .tr_check'
		},
		"fnDrawCallback": function(oSettings) {
			$('[data-toggle="tooltip"]').tooltip();
		}
	});

	top.refreshMainMenuCount();
 
	$('#transactions').on('click', 'tbody .td_row', function(e) {

		$("#LoadLinkTableHidden").val("yes");
		$("#LoadAttachmentsHidden").val("yes");
		$("#LoadNotesHidden").val("yes");
		$("#LoadVisualTrackHidden").val("yes");
		$("#LoadNonArchivedHidden").val("yes");
		$("#LoadAttachmentPagesDetailsHidden").val("yes");

		$('.nav-tabs a[href="#screen-1"]').tab('show');
		$("#taskActionBar").html("");
		var transaction_data = transactions_table.row($(this).closest('tr')).data();
		LoadTransfer(transaction_data.FOLDER_ID, transaction_data.TRANSFER_ID, transaction_data.TYPE);

		globalRow = transaction_data;
		transferId = transaction_data.TRANSFER_ID;
		if (transaction_data.TYPE == 'Circular') {
			$("#screen-6-tab").hide();
		}
		/*		if(transaction_data.ACCEPTED == 0 && $("#MenuMode").val() == "Inbox" && ( $("#nodeName").val().toLowerCase().indexOf("personal") !== -1 )) {
					$('.transaction_data').addClass('sk-loading');
					acceptTransferIn();
					setTimeout(function() { $('.transaction_data').removeClass('sk-loading'); }, 1000);
				}*/
		if (transaction_data.ACCEPTED == 0 && $("#MenuMode").val() == "Inbox" && ($("#nodeName").val().toLowerCase().indexOf("personal") !== -1 || $("#nodeName").val().toLowerCase().indexOf("workflow") !== -1)) {
			$('.transaction_data').addClass('sk-loading');
			acceptTransferIn();
			setTimeout(function() { $('.transaction_data').removeClass('sk-loading'); }, 1000);
		}
        console.log(">>>>>>>>>>>>>> " + transaction_data.ACCEPTED);
		$("#LoadReplyTemplatesHidden").val(transaction_data.ACCEPTED == 1 || $("#nodeId").val() == 40212 || $("#nodeId").val() == 40223  ? "yes" : "no");
		$("#LoadReplyTemplatesHidden2").val(transaction_data.ACCEPTED == 1 || $("#nodeId").val() == 40212 || $("#nodeId").val() == 40223  ? "yes" : "no");

		$('#DocumentIdHidden').val(transaction_data.FOLDER_ID);
		$('#TransferTypeViewHidden').val(transaction_data.TRANSFER_TYPE);
		$('#TransferIdHidden').val(transaction_data.TRANSFER_ID);
		$('#DocumentCatgeoryHidden').val(transaction_data.TYPE);
		console.log("data: ", transaction_data)
		if (transaction_data.TYPE == "Outgoing") {
			$("#dueDateDiv").hide();
		}
		else {
			$("#dueDateDiv").show();
		}

		$('#PrivacyIdHidden').val(transaction_data.PRIVACY_ID);
		$('#FolderViewHidden').val(transaction_data.FolderView);
		$('#TemplateViewHidden').val(transaction_data.TEMPLATE_VIEW);
		$('#DocumentCategoryIdHidden').val(transaction_data.DOCUMENT_CATEGORY_ID);
		$('#LockedByHidden').val(transaction_data.LOCKEDBY);
		$('#AcceptedHidden').val(transaction_data.ACCEPTED);
		$('#RejectedHidden').val(transaction_data.REJECTED);
		$('#IsNewHidden').val(transaction_data.IS_NEW);
		$('#TransferToHidden').val(transaction_data.TRANSFER_TO);
		$('#ReferenceNumberHidden').val(transaction_data.REFERENCE_NUMBER);

		$('#transferFromIdHidden').val(transaction_data.TRANSFER_FROM_ID);
		$('#transferToIdHidden').val(transaction_data.TRANSFER_TO_ID);
		$('#transferFromDeptIdHidden').val(transaction_data.TRANSFER_FROM_DEPT_ID);
		$('#transferToDeptIdHidden').val(transaction_data.TRANSFER_TO_DEPT_ID);

		var referenceNumber = transaction_data.REFERENCE_NUMBER;
		var referenceNumberAr = convertNumberToArabic(referenceNumber);
		if (transaction_data.PRIVACY_ID > 2) {
			referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
		}
		$("#expand2 .transaction_title").text(transaction_data.LABEL);

		if (lang == "ar") {
			$("#expand2 .transaction_id").html(referenceNumberAr);
			$("#expand2 .from_department").text(transaction_data.SOURCE_DESC);
			if (transaction_data.TRANSFER_RECIPIENT_AR) {
				$("#expand2 .to_department").text(transaction_data.TRANSFER_RECIPIENT_AR);
			}
			else {
				$("#expand2 .to_department").hide();
			}
		}
		else {
			$("#expand2 .transaction_id").html(referenceNumber);
			$("#expand2 .from_department").text(transaction_data.SOURCE_DESC_EN);
			if (transaction_data.TRANSFER_RECIPIENT_EN) {
				$("#expand2 .to_department").text(transaction_data.TRANSFER_RECIPIENT_EN);
			}
			else {
				$("#expand2 .to_department").hide();
			}
		}



		$('.c_flags li.c_priority .btn').html(transaction_data.PRIORITY);
		$('.c_flags li.c_privacy .btn').text(transaction_data.PRIVACY);
		var folderDueDateStr = transaction_data.DUEDATE;
		if (folderDueDateStr != undefined) {
			var folderDueDate = new Date(folderDueDateStr.split("/")[2] + "-" + folderDueDateStr.split("/")[1] + "-" + folderDueDateStr.split("/")[0]);
			var currentDate = new Date();
			var today = new Date(currentDate.getFullYear() + "/" + (currentDate.getMonth() + 1) + "/" + currentDate.getDate());
		//	var dueDateDiff = new Date(folderDueDate - today > 0 ? folderDueDate - today : 0);
		//	var remainingDays = dueDateDiff / 1000 / 60 / 60 / 24;
		
		var remainingDays = 0;
		if (folderDueDate > today) {
		    remainingDays = calculateRemainingWorkingDays(today, folderDueDate);
		}
		
		
			$("#remainingDays").html($("#RemainingDaysHidden").val().replace("{0}", parseInt(remainingDays, 10)));
			$("#folderDueDate").html(folderDueDateStr);
			var percentage = "0";
			if (parseInt(remainingDays) <= 0) {
				percentage = "100"
			}
			else {
				var creationDateStr = transaction_data.CREATION_DATE;
				var creationDate = new Date(creationDateStr.split("/")[2] + "-" + creationDateStr.split("/")[1] + "-" + creationDateStr.split("/")[0]);
				var creationDateDiff = new Date(folderDueDate - creationDate);
				var totalDays = creationDateDiff / 1000 / 60 / 60 / 24;
				var percentage = ((totalDays - remainingDays) / totalDays) * 100;
			}
			$("#dueDateProgress").css("width", percentage + "%");

		}

		if (transaction_data.PRIORITY_ID == "1") {
			$("#expand2 .mail-box-header").attr('class', 'mail-box-header success-element-details');
			$('#only_transaction').attr('class', 'btn btn_cbig2 btn-circle btn-primary');

		}
		if (transaction_data.PRIORITY_ID == "2") {
			$("#expand2 .mail-box-header").attr('class', 'mail-box-header info-element-details');
			$('#only_transaction').attr('class', 'btn btn_cbig2 btn-circle btn-success');
		}
		if (transaction_data.PRIORITY_ID == "3") {
			$("#expand2 .mail-box-header").attr('class', 'mail-box-header warning-element-details');
			$('#only_transaction').attr('class', 'btn btn_cbig2 btn-circle btn-warning');
		}
		if (transaction_data.PRIORITY_ID == "4") {
			$("#expand2 .mail-box-header").attr('class', 'mail-box-header danger-element-details');
			$('#only_transaction').attr('class', 'btn btn_cbig2 btn-circle btn-danger');
		}
		//
		if (transaction_data['c_late'] == "1") {
			$('.mail-box-header h2 .badge-danger').css('display', 'inline-block');
		} else {
			$('.mail-box-header h2 .badge-danger').css('display', 'none');
		}

		if (transaction_data['c_attachment'] == "1") {
			$('.c_flags li.is_attachment').css('display', 'inline-block');
		} else { 
			$('.c_flags li.is_attachment').css('display', 'none');
		}

		$('.transaction_data').removeClass('no_transaction');
		$('.transaction_data').addClass('sk-loading');
		if (MenuMode == "Inbox") {
			$('.do_receive').hide();
			$('.do_reject').hide();
			$('.do_receive_original').hide();

			if (transaction_data.TRANSFER_STATUS != 'InboxAll') {
				if (transaction_data.ACCEPTED == "1") {
					$("#pdfContent").show(); 
					$("#viewPDF").show();
					$("#screen-3-tab").show();
					$("#screen-5-tab").show();
					$("#screen-6-tab").show();
					$("#screen-7-tab").show();
					$('.c_flags li.is_received').css('display', 'inline-block');
					$('.do_receive').hide();
					$('.do_reject').hide();
					$('.do_receive_original').hide();
					EditMode(true);
					BuildMainMenu('tb_Actions');
				}
				else {
					$("#pdfContent").hide(); 
					$("#viewPDF").hide();
					 $("#screen-3-tab").hide();
					 $("#screen-5-tab").hide();
					 $("#screen-6-tab").hide();
					 $("#screen-7-tab").hide();
					$('.c_flags li.is_received').css('display', 'none');
					$('.do_reject').show();

					if (transaction_data.ACCEPT_ORIGINAL == 1)
						$('.do_receive_original').show();
					else
						$('.do_receive').show();

					EditMode(false);
				}
			}
		}
		else if (MenuMode == "Created") {
			$('.do_receive').hide();
			$('.do_reject').hide();
			$('.do_receive_original').hide();
			EditMode(true);
			BuildMainMenu('tb_Actions');
		}
		else {
			$('.do_receive').hide();
			$('.do_reject').hide();
			$('.do_receive_original').hide();
			EditMode(false);
			BuildMainMenu('tb_Actions');
		}

		
		if(globalRow.WORKFLOW_CURRENT_OPERATORS != undefined && globalRow.WORKFLOW_CURRENT_OPERATORS != ""){
		var statuss=prviousnodeExists();
		}
		if (transaction_data.TRANSFER_FOLLOWUP == "1") {
			clearFollowUpNotifications(transaction_data.TRANSFER_ID);
		}
		setTimeout(function() { $('.transaction_data').removeClass('sk-loading'); }, 300);
		$('#transactions_list tr').removeClass("selectedTrx");
		$(this).closest('tr').addClass('selectedTrx')
		//loadLatestAttachment();
		
		
		if(MenuMode=="Sent" && transaction_data.TYPE == "Outgoing"){
					$('#box_viewer .cts_validation').removeAttr('hidden');
					$('#box_viewer .cts_validation .col-md-12 ul.list-inline button[onclick="openScanner()"]').removeAttr('disabled');
					$('#box_viewer .cts_validation .col-md-12 ul.list-inline .toggle_file_form').removeAttr('disabled');
					
					$('#box_viewer .cts_validation .file_form #attachmentTypesDiv select#attachment_type').removeAttr('disabled');
					$('#box_viewer .cts_validation .file_form #attachmentStructureDiv select#attachmentStructureList').removeAttr('disabled');
					
					$('#box_viewer .cts_validation .file_form .form-group #fileInputDiv input#fileUploadInput').removeAttr('disabled');
					$('#box_viewer .cts_validation .file_form .form-group button[onclick="UploadAttachment()"]').removeAttr('disabled');			
					// $('#box_viewer .cts_validation .col-md-12 ul.list-inline .btn-success.toggle_file_form').removeAttr('disabled');
				}//gazar
		
		
		
	});


	
	
	
	function calculateRemainingWorkingDays(startDate, endDate) {
	    var count = 0;
	    var current = new Date(startDate);

	    while (current <= endDate) {
	        var day = current.getDay(); 
	        // 5 = Friday, 6 = Saturday
	        if (day !== 5 && day !== 6) {
	            count++;
	        }
	        current.setDate(current.getDate() + 1);
	    }
	    return count;
	}

	
	
	
	
	
	$(document).on('change', '.tr_check', function() {
		var columns = transactions_table.rows({ selected: true }).data();
		if (columns.length < 1) {
			// disaple row click & show multi actions div
			$('.transaction_data').removeClass('multi_select');
			$('#transactions td').removeClass('td_multi_select');

		} else {
			// enaple row click & hide multi actions div
			$('.transaction_data').addClass('multi_select');
			$('#transactions td').addClass('td_multi_select');
		}
	});

	$('#close_multi_select').click(function() {
		transactions_table.rows().deselect();
		$('.tr_check').prop('checked', false);

		var columns = transactions_table.rows({ selected: true }).data();
		if (columns.length < 1) {
			// disaple row click & show multi actions div
			$('.transaction_data').removeClass('multi_select');
			$('#transactions td').removeClass('td_multi_select');

		} else {
			// enaple row click & hide multi actions div
			$('.transaction_data').addClass('multi_select');
			$('#transactions td').addClass('td_multi_select');
		}
	});

}

$('.do_receive').on('click', function() {
	Swal.fire({
		title: grid_wanna_recieve,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: grid_yes_recieve,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() {
			return new Promise(function(resolve, reject) {
				// here should be AJAX request
				acceptTransferIn();
				setTimeout(function() {
					resolve();
				}, 1000);
			});
		},
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {

			EditMode(true);
		}
	});
});

$('.do_reject').on('click', function() {
	var transferIds = [];
	transferIds.push(globalRow.TRANSFER_ID);
	showRejectTransferModel(transferIds);
});
function clearFollowUpNotifications(transferId) {

	if (nodeId == 6635) {
		$.ajax({
			url: 'HomePageServlet?C=ClearNotifications&transferId=' + transferId
		}).then(function(data) {
			window.parent.fNotifCounter = data.count;
			window.parent.totalNotifCounter = parseInt(window.parent.delegationCounter) + parseInt(window.parent.fNotifCounter);
			if (window.parent.totalNotifCounter > 0) {
				window.parent.$("#notCounter").html(window.parent.totalNotifCounter);
				window.parent.$(".notificationSection").show();
			}
			else {
				window.parent.$(".notificationSection").hide();
			}
			window.parent.$(".notifTransfer-" + transferId).remove();
		});

	}
}

function showRejectTransferModel(transferIds) {

	Swal.fire({
		title: "هل تريد رفض المعاملة؟",
		text: "لا يمكن التراجع عن ذلك!",
		html: '<input type="text" class="form-control"  id="reject-reason">',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: "نعم، !",
		cancelButtonText: "لا، تراجع عن ذلك!",
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {

		if (result.value) {

			var regectReason = $('#reject-reason').val();
			if (regectReason.trim() == "") {
				Swal.fire({
					title: new_corr_warning,
					text: resources_reject_reason,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'warning'
				});
			}
			else {
				result = rejectedTransfer(regectReason, transferIds);
			}
		}

	});


}

function acceptTransferIn() {
	var transferIds = [];
	transferIds.push(transferId);
	var data = JSON.stringify(transferIds);
	$.ajax({
		url: 'WorkspaceServlet?C=accepttransfers&transferIds=' + data,
		cache: false,
		type: "POST",
		success: function(data) {
			globalRow.ACCEPTED = 1;
			$("#AcceptedHidden").val(globalRow.ACCEPTED);
			$('.c_flags li.is_received').css('display', 'inline-block');
			$('.do_receive').hide();
			$('.do_reject').hide();
			$('.do_receive_original').hide();
			
			$("#pdfContent").show(); 
			$("#viewPDF").show();
			$("#screen-3-tab").show();
			$("#screen-5-tab").show();
			$("#screen-6-tab").show();
			$("#screen-7-tab").show();
			
			//loadLatestAttachment();
			EditMode(false);
			BuildMainMenu('tb_Actions');
			$("#transactions_list tr.selectedTrx").addClass('is_received');
			$("#LoadReplyTemplatesHidden").val("yes");
			$("#LoadReplyTemplatesHidden2").val("yes");


			var s = document.getElementById("iframe_container_inside").src;
			debugger;
			if(globalRow.TRANSFER_TYPE != 'CC' ){
			s = s.replace("viewMode=true", "viewMode=false");}
			document.getElementById("iframe_container_inside").src = s;
			

		}
	}).fail(function(xhr) {
		Alert(resources_CallFailed);
	});
}


function rejectedTransfer(rejectReason, transferIds) {

	if (transferIds.length > 0) {
		var data = JSON.stringify(transferIds);
		$.ajax({
			type: 'POST',
			url: 'WorkspaceServlet?C=rejecttransfers&transferIds=' + data + "&rejectReason=" + encodeURI(rejectReason),
			dataType: 'json',
			encode: true,
			contentType: 'application/json; charset=utf-8',
			success: function(data) {
				$("#RejectedHidden").val(globalRow.REJECTED);
				$('.transaction_data').addClass('no_transaction');
				$('.transaction_data').removeClass('multi_select');
				$('#transactions td').removeClass('td_multi_select');
				createDataTable();
				Swal.fire({
					title: 'نجاح',
					text: 'تم رفض المراسلة!',
					icon: 'success',
					confirmButtonText: new_corr_ok,
				})

			}
		}).fail(function(xhr) {
			Swal.fire({
				title: 'فشل',
				text: 'فشل رفض المراسلة!',
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			})
		});
	}
}
function acceptedFilter(isaccepted) {
	if (isaccepted == 1) {
		$("#t_accepted_no").prop("checked", false);
	} else {
		$("#t_accepted_yes").prop("checked", false);
	}

	filetrGrid();
}
function filetrGrid() {
	additionalWhere = "";
	var t_outgoing = $("#t_outgoing").is(':checked');
	var t_coming = $("#t_coming").is(':checked');
	var t_inner = $("#t_inner").is(':checked');
	var p_normal = $("#p_normal").is(':checked');
	var p_secret = $("#p_secret").is(':checked');
	var p_toosecret = $("#p_toosecret").is(':checked');
	var p_sosecret = $("#p_sosecret").is(':checked');
	var prio_1 = $("#prio_1").is(':checked');
	var prio_2 = $("#prio_2").is(':checked');
	var prio_3 = $("#prio_3").is(':checked');
	var prio_4 = $("#prio_4").is(':checked');
	var t_followup_yes = $("#t_followup_yes").is(':checked');
	var t_accepted_yes = $("#t_accepted_yes").is(':checked');
	var t_accepted_no = $("#t_accepted_no").is(':checked');
	var t_sent_by_me_yes = $("#t_sent_by_me_yes").is(':checked');

	var filters = "";
	var typefilter = "";
	if (t_outgoing == true) {
		typefilter = typefilter + " 'Outgoing' ";
	}
	if (t_coming == true) {
		if (typefilter != "") {
			typefilter = typefilter + " ,'Incoming' ";
		} else {
			typefilter = typefilter + " 'Incoming' ";
		}
	}
	if (t_inner == true) {
		if (typefilter != "") {
			typefilter = typefilter + " ,'Internal' ";
		} else {
			typefilter = typefilter + " 'Internal' ";
		}
	}
	if (typefilter != "") {
		typefilter = " TYPE in (" + typefilter + ") ";
	}
	filters = filters + typefilter;
	/*
	 * *************************************TYPE FILTER
	 * Ended************************************
	 */
	var privacyfilter = "";
	if (p_normal == true) {
		privacyfilter = privacyfilter + " '1' ";
	}
	if (p_secret == true) {
		if (privacyfilter != "") {
			privacyfilter = privacyfilter + " ,'2' ";
		} else {
			privacyfilter = privacyfilter + " '2' ";
		}
	}
	if (p_toosecret == true) {
		if (privacyfilter != "") {
			privacyfilter = privacyfilter + " ,'3' ";
		} else {
			privacyfilter = privacyfilter + " '3' ";
		}
	}
	if (p_sosecret == true) {
		if (privacyfilter != "") {
			privacyfilter = privacyfilter + " ,'4' ";
		} else {
			privacyfilter = privacyfilter + " '4' ";
		}
	}
	if (privacyfilter != "") {
		privacyfilter = " PRIVACY in (" + privacyfilter + ") ";
		if (filters != "") {
			filters = filters + " AND " + privacyfilter;
		} else {
			filters = filters + privacyfilter;
		}
	}
	/*
	 * *************************************PRIVACY FILTER
	 * Ended************************************
	 */
	var priorityfilter = "";
	if (prio_1 == true) {
		priorityfilter = priorityfilter + " '1' ";
	}
	if (prio_2 == true) {
		if (priorityfilter != "") {
			priorityfilter = priorityfilter + " ,'2' ";
		} else {
			priorityfilter = priorityfilter + " '2' ";
		}
	}
	if (prio_3 == true) {
		if (priorityfilter != "") {
			priorityfilter = priorityfilter + " ,'3' ";
		} else {
			priorityfilter = priorityfilter + " '3' ";
		}
	}

	if (prio_4 == true) {
		if (priorityfilter != "") {
			priorityfilter = priorityfilter + " ,'4' ";
		} else {
			priorityfilter = priorityfilter + " '4' ";
		}
	}

	if (priorityfilter != "") {
		priorityfilter = " PRIORITY in (" + priorityfilter + ") ";
		if (filters != "") {
			filters = filters + " AND " + priorityfilter;
		} else {
			filters = filters + priorityfilter;
		}
	}
	/*
	 * *************************************PRIORITY FILTER
	 * Ended************************************
	 */

	var followupFilter = "";
	if (t_followup_yes == true) {
		followupFilter += " TRANSFER_FOLLOWUP = '1' ";
		if (filters != "") {
			filters = filters + " AND " + followupFilter;
		} else {
			filters = filters + followupFilter;
		}
	}
	/*
	 * *************************************FOLLOWUP FILTER
	 * Ended************************************
	 */

	var acceptedFilter = "";
	if (t_accepted_yes == true) {
		acceptedFilter += " ACCEPTED = '1' ";
		if (filters != "") {
			filters = filters + " AND " + acceptedFilter;
		} else {
			filters = filters + acceptedFilter;
		}
	}
	var acceptedFilterNo = "";
	if (t_accepted_no == true) {
		acceptedFilterNo += " (ACCEPTED is null or ACCEPTED = 0 )  ";
		if (filters != "") {
			filters = filters + " AND " + acceptedFilterNo;
		} else {
			filters = filters + acceptedFilterNo;
		}
	}
	/*
	 * *************************************ACCEPTED FILTER
	 * Ended************************************
	 */

	var sentByMeFilter = "";
	if (t_sent_by_me_yes == true) {
		sentByMeFilter += " TRANSFER_FROM = '" + $("#usercode").val() + "' ";
		if (filters != "") {
			filters = filters + " AND " + sentByMeFilter;
		} else {
			filters = filters + sentByMeFilter;
		}
	}
	/*
	 * *************************************TRANSFER_FROM FILTER
	 * Ended************************************
	 */

	if (filters != "") {
		additionalWhere = " and( " + filters + " )";
	}


	//totalDataTableRecords = "";
	createDataTable();

}

function orderByGrid(param, liOrder) {
	$(".orderli").removeClass("active");
	$(liOrder).addClass("active");

	orderBy = param;

	totalDataTableRecords = "";
	createDataTable();
}


function openScanner() {
	var DocumentId = $("#DocumentIdHidden").val();
	var FolderId = $("#manageFolderId").val();
	var DocumentCategory = $("#DocumentCatgeoryHidden").val();
	var transferId = $("#TransferIdHidden").val();

	$('#scannerModal').modal();

	//	var url = "ShowPage?Template=apps/ctsc/templates/Templates/Resources/ScanForm.html&UseFM=yes&DocumentId=" + DocumentId + "&folderId=" + FolderId + "&time=" + new Date().getTime().toString();
	var url = "ShowPage?Template=apps/ects/scanner/ScanForm.html&UseFM=yes&DocumentId=" + DocumentId + "&FolderId=" + FolderId + "&DocumentCategory=" + DocumentCategory + "&TransferId=" + transferId + "&time=" + new Date().getTime().toString();

	$('#scannerIframe').attr('src', url);
}


function do_multiTransfer() {
	var columns = transactions_table.rows({ selected: true }).data();
	var selectedFolderIds = [];
	var selectedTransferIds = [];
	var categoryName = "";
	var hasAccepted = "true";
	$.each(columns, function(key, value) {

		selectedFolderIds[key] = (value['FOLDER_ID']);
		selectedTransferIds[key] = (value['TRANSFER_ID']);
		//categoryName=(value['TYPE']);
		var accepted = (value['ACCEPTED']);

		if (accepted != "1") {
			hasAccepted = "false";
		}
	});

	var folderId = selectedFolderIds;
	var transferId = selectedTransferIds;

	if (hasAccepted == "false") {
		Swal.fire({
			title: 'إنذار',
			text: 'بعض المراسلات غير مقبولة ، يرجى قبولها أولاً.',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		});

	} else {

		$('#transferModal').modal();

		var duedate = globalRow.FOLDER_DUEDATE;//FOLDER_DUEDATE_HIJRI
		if (duedate.includes("/")) {
			duedate = duedate.split('/').reverse().join('/');
		} else {
			duedate = duedate.split('-').reverse().join('-');
		}
		$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&transferId=" + transferId + "&documentId=" + folderId + "&category=" + categoryName + "&commingFrom=grid&duedate=" + duedate);

		$('#iframe_container_inside_transfer').on('load', function() {
			$(this).contents().find(".page-heading").hide();
		});

	}








}



function do_multiTransferCC() {
	var columns = transactions_table.rows({ selected: true }).data();
	var selectedFolderIds = [];
	var selectedTransferIds = [];
	var categoryName = "";
	var hasAccepted = "true";
	$.each(columns, function(key, value) {

		selectedFolderIds[key] = (value['FOLDER_ID']);
		selectedTransferIds[key] = (value['TRANSFER_ID']);
		//categoryName=(value['TYPE']);
		var accepted = (value['ACCEPTED']);

		if (accepted != "1") {
			hasAccepted = "false";
		}
	});

	var folderId = selectedFolderIds;
	var transferId = selectedTransferIds;

	if (hasAccepted == "false" && MenuMode == "Inbox") {
		Swal.fire({
			title: 'إنذار',
			text: 'بعض المراسلات غير مقبولة ، يرجى قبولها أولاً.',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		});

	} else {

		$('#transferModal').modal();

		var duedate = globalRow.FOLDER_DUEDATE_HIJRI;
		$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&Mode=Sent&TransferAsCopy=no&transferId=" + transferId + "&documentId=" + folderId + "&category=" + categoryName + "&commingFrom=grid&duedate=" + duedate);

		$('#iframe_container_inside_transfer').on('load', function() {
			$(this).contents().find(".page-heading").hide();
		});

	}

}




function do_multiReject() {

	var columns = transactions_table.rows({ selected: true }).data();

	var selectedTransferIds = [];
	var hasAccepted = "false";
	$.each(columns, function(key, value) {


		selectedTransferIds[key] = (value['TRANSFER_ID']);
		var accepted = (value['ACCEPTED']);

		if (accepted == "1") {
			hasAccepted = "true";
		}

	});
	if (hasAccepted == "true") {
		Swal.fire({
			title: 'إنذار',
			text: 'تم قبول بعض المراسلات بالفعل!',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})

	} else {
		showRejectTransferModel(selectedTransferIds);
	}
}

function do_multiReply() {

	var columns = transactions_table.rows({ selected: true }).data();

	var selectedTransferIds = [];
	var hasAccepted = "false";
	$.each(columns, function(key, value) {


		selectedTransferIds[key] = (value['TRANSFER_ID']);
		var accepted = (value['ACCEPTED']);

		if (accepted == "1") {
			hasAccepted = "true";
		}

	});
	if (hasAccepted == "true") {
		Swal.fire({
			title: 'إنذار',
			text: 'تم قبول بعض المراسلات بالفعل!',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})

	} else {
		showReplyModel(selectedTransferIds);
	}
}


function do_multiAccept() {
	var columns = transactions_table.rows({ selected: true }).data();

	var selectedTransferIds = [];
	var hasAccepted = "false";
	$.each(columns, function(key, value) {


		selectedTransferIds[key] = (value['TRANSFER_ID']);
		var accepted = (value['ACCEPTED']);

		if (accepted == "1") {
			hasAccepted = "true";
		}

	});
	if (hasAccepted == "true") {
		Swal.fire({
			title: 'إنذار',
			text: 'تم قبول بعض المراسلات بالفعل!',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})

	} else {

		Swal.fire({
			title: grid_wanna_recieve,
			text: new_corr_fire_desc,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: grid_yes_recieve,
			cancelButtonText: grid_cannot_revert,
			showLoaderOnConfirm: true,
			preConfirm: function() { return true },
			allowOutsideClick: function() { !Swal.isLoading() }
		}).then(function(result) {

			if (result.value) {
				//		    		alert("disabled:::::");
				//		    		return;
				//Need Fix, send ACCEPT_ORIGINAL for all transfers also here
				result = acceptMultipleTransfers(selectedTransferIds, "0");
			}

		});
	}

}


function acceptMultipleTransfers(transferIds, ACCEPT_ORIGINAL) {

	if (transferIds.length > 0) {
		var data = JSON.stringify(transferIds);
		$.ajax({
			type: 'POST',
			url: 'WorkspaceServlet?C=accepttransfers&transferIds=' + data + '&ACCEPT_ORIGINAL=' + ACCEPT_ORIGINAL,
			dataType: 'json',
			encode: true,
			contentType: 'application/json; charset=utf-8',
			success: function(data) {
				$('.transaction_data').addClass('no_transaction');
				$('.transaction_data').removeClass('multi_select');
				$('#transactions td').removeClass('td_multi_select');
				createDataTable();
				Swal.fire({
					title: 'نجاح',
					text: 'تم استلام المراسلة!',
					icon: 'success',
					confirmButtonText: new_corr_ok,
				})

			}
		}).fail(function(xhr) {
			Swal.fire({
				title: 'خطأ',
				text: 'هناك بعض الأخطاء',
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			});
		});
	}
}


function do_multiComplete() {

	var columns = transactions_table.rows({ selected: true }).data();

	var selectedFolderIds = [];
	var selectedTransferIds = [];
	var checkTransferPurposeId = "true";
	var hasAccepted = "true";
	$.each(columns, function(key, value) {


		selectedFolderIds[key] = (value['FOLDER_ID']);
		selectedTransferIds[key] = (value['TRANSFER_ID']);
		var TRANSFER_PURPOSE_ID = (value['TRANSFER_PURPOSE_ID']);

		if (TRANSFER_PURPOSE_ID == "29") {
			checkTransferPurposeId = "false";
		}

		var accepted = (value['ACCEPTED']);

		if (accepted != "1") {
			hasAccepted = "false";
		}


	});

	if (hasAccepted == "false") {
		Swal.fire({
			title: 'إنذار',
			text: 'بعض المراسلات غير مقبولة ، يرجى قبولها أولاً.',
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		});

	} else
		if (checkTransferPurposeId == "false") {
			Swal.fire({
				title: new_corr_warning,
				text: resources_CcedAlert,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});

		} else {
			var delegate = '';
			if ($("#DelegatedUserGtIdHidden").val() != '') {
				delegate = $("$DelegatedUserGtIdHidden").val();
			}
			else {
				delegate = 0;
			}

			Swal.fire({
				title: resources_wanna_complete_transfers,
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
				cancelButtonText: grid_cannot_revert,
				showLoaderOnConfirm: true,
				preConfirm: function() { return true },
				allowOutsideClick: function() { !Swal.isLoading() }
			}).then(function(result) {
				if (result.value) {
					var completeComment = $('#complete-comment').val();
					var delegate;
					if ($("#DelegatedUserGtIdHidden").val() != '') {
						delegate = $("#DelegatedUserGtIdHidden").val();
					}
					else {
						delegate = 0;
					}

					$.ajax({
						type: 'POST',
						url: "WorkspaceServlet?C=CompeletCorrespondence&documentIds=" + JSON.stringify(selectedFolderIds) + "&note=" + completeComment + "&transferIds=" + JSON.stringify(selectedTransferIds) + "&delegatedUserGctId=" + delegate + "&token=" + $("#TokenHidden").val(),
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
								text: resources_transfers_completed,
								icon: 'success',
								confirmButtonText: new_corr_ok,
							})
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
			});
		}
}




$('.do_receive_original').on('click', function() {
	Swal.fire({
		title: grid_wanna_recieve,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: grid_yes_recieve,
		cancelButtonText: grid_cannot_revert,
		showLoaderOnConfirm: true,
		preConfirm: function() { return true },
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {

		if (result.value) {
			var transferIds = [];
			transferIds.push(globalRow.TRANSFER_ID);
			result = acceptMultipleTransfers(transferIds, globalRow.ACCEPT_ORIGINAL);
		}

	});
});

function exportToExcel() {
	var columns = transactions_table.rows({ selected: true }).data();
	if (columns.length != 0) {
		var array = [];

		$.each(columns, function(key, value) {
			var obj = {};
			obj[resources_LABEL] = value["LABEL"];
			obj[resources_REFERENCE_NUMBER] = value["REFERENCE_NUMBER"];
			obj[resources_TYPE_NAME_AR] = value["TYPE_NAME_AR"];
			obj[resources_PRIVACY] = value["PRIVACY"];
			obj[resources_SOURCE_DESC] = value["SOURCE_DESC"];
			debugger;
			array.push(obj);
		});
		JSONToCSVConvertor(array, $("#nodeNameLabel").val(), true)
	}
	else {
		Swal.fire({
			title: new_corr_warning,
			text: resources_Select_One_Item_Atleast,
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})
	}
}

function exportToPdf() {
	var columns = transactions_table.rows({ selected: true }).data();

	if (columns.length != 0) {
		var transferIds = [];

		$.each(columns, function(key, value) {
			transferIds.push(value["TRANSFER_ID"]);
		});
		transferIds = transferIds.join("/COMMA/");
		//console.log(transferIds);
		var date = new Date();
		var res = gregorianHijriConvertt(date.getDate(), date.getMonth() + 1, date.getFullYear());
		var currentHijriStr = res.year + "-" + res.month + "-" + res.day;
		var link = $("#core-contextpath").val() + "/apps/ects/images/bisha";

		var paramNames = "link, currentDept,fullName,currentHijriDate,ids";
		var paramValues = link + "~~" + $("#UserDefaultDepartment", window.parent.document).val() + "~~" + $("#FirstNameHiddenAr", window.parent.document).val() + " " + $("#LastNameHiddenAr", window.parent.document).val() + "~~" + currentHijriStr + "~~" + transferIds;

		var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
			+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=TransfersReport&paramNames="
			+ paramNames + "&paramValues="
			+ paramValues;
		window.open(url);
	}
	else {
		Swal.fire({
			title: new_corr_warning,
			text: resources_Select_One_Item_Atleast,
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})
	}
}

function JSONToCSVConvertor(JSONData, ReportTitle, ShowLabel) {
	//If JSONData is not an object then JSON.parse will parse the JSON string in an Object
	var arrData = typeof JSONData != 'object' ? JSON.parse(JSONData) : JSONData;

	var CSV = '';
	//Set Report title in first row or line

	CSV += ReportTitle + '\r\n\n';

	//This condition will generate the Label/Header
	if (ShowLabel) {
		var row = "";

		//This loop will extract the label from 1st index of on array
		for (var index in arrData[0]) {

			//Now convert each value to string and comma-seprated
			row += index + ',';
		}

		row = row.slice(0, -1);

		//append Label row with line break
		CSV += row + '\r\n';
	}

	//1st loop is to extract each row
	for (var i = 0; i < arrData.length; i++) {
		var row = "";

		//2nd loop will extract each column and convert it in string comma-seprated
		for (var index in arrData[i]) {
			row += '"' + arrData[i][index] + '",';
		}

		row.slice(0, row.length - 1);

		//add a line break after each row
		CSV += row + '\r\n';
	}

	if (CSV == '') {
		alert("Invalid data");
		return;
	}

	//Generate a file name
	var fileName = "Report_";
	//this will remove the blank-spaces from the title and replace it with an underscore
	fileName += ReportTitle.replace(/ /g, "_");

	//Initialize file format you want csv or xls
	var uri = 'data:text/csv;charset=utf-8,\uFEFF' + encodeURI(CSV);

	// Now the little tricky part.
	// you can use either>> window.open(uri);
	// but this will not work in some browsers
	// or you will not get the correct file extension    

	//this trick will generate a temp <a /> tag
	var link = document.createElement("a");
	link.href = uri;

	//set the visibility hidden so it will not effect on your web-layout
	link.style = "visibility:hidden";
	link.download = fileName + ".csv";

	//this part will append the anchor tag and remove it after automatic click
	document.body.appendChild(link);
	link.click();
	document.body.removeChild(link);
}

function addPerson(nationalId, name, nationality, mobileNumber, citizenId) {
	var index = $("#persons-table").find("tbody").find('tr').length + 1;
	debugger;
	var record = "<tr id='person_" + index + "' citizen-id='" + citizenId + "'>" +
		"<td id='nationalId_" + index + "'>" + nationalId + "</td>" +
		"<td id='name_" + index + "'>" + name + "</td>" +
		"<td id='mobile_" + index + "'>" + (mobileNumber == null ? "" : mobileNumber) + "</td>" +
		"<td id='nationality_" + index + "'>" + nationality + "</td>" +
		"</tr>";
	$("#persons-table").find("tbody").append(record);
}

function buildPersonsTable(personArray) {

	$("#persons-table tbody").empty();
	
debugger;
	if (personArray.length > 0) {
		$("#persons-table").show();//gazar

		for (var i in personArray) {
			var person = personArray[i];
			var personName = person['CITIZEN_NAME'];
			var nationalId = person['CITIZEN_NATIONAL_ID'];
			var nationality = person['CITIZEN_NATIONALITY'];
			var mobileNumber = person['CITIZEN_MOBILE_NUM'];
			var citizenId = person['CITIZEN_ID'];
			addPerson(nationalId, personName, nationality, mobileNumber, citizenId);
		}
	} else {
		$("#persons-table").hide();
//		$("#persons-table tbody").append('<tr class="odd"><td valign="top" colspan="4" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
	}
	//$("#persons-table").show();
}


function prviousnodeExists() {
	var folderId = globalRow.FOLDER_ID;
	var transferId = globalRow.TRANSFER_ID;
	var status="false";
			$.ajax({
				type: 'POST',
				url: "WorkflowManagementServlet?C=checkworkflowpreviousnode&folderId=" + folderId + "&transferId=" + transferId ,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function(data) {
					
					status=data.status ;
					debugger;
//if(status=="false"){
//	$("#WorkflowReturn").remove();
//}
					
				}
			});
			
		return status;
}
