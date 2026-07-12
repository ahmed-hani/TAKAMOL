var table;
var transfersCount = 0;
var transferArray = [];
var store = [];
var correspPrivacyLevel;
var isRetransfer  = 0;
var menuMode;

var lang;
var language = $(window.parent.document).find('#UserLanguage').val();
if(!language){
	var language = $(window.parent.parent.document).find('#UserLanguage').val();
}
if (language == 'ar' || language == 'AR') {
  lang = "ar";
}else{
  lang = "en";
	  
}

$(document).ready(function () {
	
	menuMode = $("#MenuMode", parent.document).val();
	if(!menuMode)
		menuMode = "Created";
	
	transferArray.push({
		"index": 0, 
		"isDeleted": false,
	    "transferToId": null,
	    "transferTo": null,
		"purposeId": null,
		"purpose": null,
		"priorityId": null,
		"priority": null,
		"dueDate": null,
		"notes": null,
		"isPrivateValue": null,
		"isPrivateText": null,
		"NonArchivedValue": null,
		"NonArchivedText": null,
		"ccedValue": null,
		"ccedText": null,
		"isContact": null,
		"forGrouping": null
	});

//	console.log(transferArray);
    
	var mode = $('#Mode').val();
	
    if(mode == 'Sent')
    {
    	isCCsend();
    }
   
    if($("#category").val() == "Internal_Draft"){
//    	$('#multiTransferId').hide();
    }
    
    
	fillPurposes("purposeList_0", "purposeDiv_0");
	fillPriorities("priorityList_0", "priorityDiv_0"); 
	fillContactsCombo("transferToList_0", "transferToDiv_0");
	// hijriDate();
	gregorianDate();
	debugger;
	var folderDueDate = $("#FOLDER_HIJRIDUEDATE").val() || $("#duedate").val();
	if((folderDueDate && folderDueDate != "undefined") && 1!=1)
	{
		if(folderDueDate.includes("/")){
			// folderDueDate = folderDueDate.split('/').reverse().join('/');
			var day = parseInt(folderDueDate.split("/")[2]);
			var month = parseInt(folderDueDate.split("/")[1]);
			var year = parseInt(folderDueDate.split("/")[0]);
			folderDueDate = day + '-' + month + '-' + year;
		}
		var splitDueDate = folderDueDate.split("-");
		folderDueDate = splitDueDate[2] + "-" + (splitDueDate[1].length == 1 ? '0' + splitDueDate[1] : splitDueDate[1]) + "-" + (splitDueDate[0].length == 1 ? '0' + splitDueDate[0] : splitDueDate[0]);
		
		if(moment(folderDueDate, 'YYYY-MM-DD',true).isValid()===true){
			folderDueDate = folderDueDate.split('-').reverse().join('-');
		}
		
		$("#dueDateCalendar_0").val(folderDueDate);
	}
	else
	{
		var duedate = getNextDate();
		$("#dueDateCalendar_0").val(duedate);
	}
	
	// add tr event
	$("#add_tr").on("click", function () {
		
		transfersCount++;
        BuildTransferRow(transfersCount);
//		console.log(transferArray);

	});
	$(document).on("click", '.deleteTransferBtn', function () {
		var id = $(this)[0].id.split("_")[1];		
		Swal.fire({
			title: new_corr_fire_title,
			text: grid_cannot_revert,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#DD6B55',
			confirmButtonText: del_yes_delete,
			cancelButtonText: new_corr_cncl
		}).then(function(result) {
			if (result.value) {
				$("#tr_" + id).remove();
				transferArray[id].isDeleted = true;
//				console.log(transferArray);
			}
		});
	});

	$('#saveStructure').on('click', function () {
    debugger;
		var checked_tree_nodes = $('#treeStructure').treeview('getChecked');
		var checked_nodes = checked_tree_nodes;
		
		var documentType = $("#category").val();
		if(!documentType || documentType != 'Internal_Draft')
		{
			var checked_fav_nodes = $('#treeFavorites').treeview('getChecked');
			var checked_groups_nodes = $('#treeGroups').treeview('getChecked');
			checked_nodes = checked_nodes.concat(checked_fav_nodes).concat(checked_groups_nodes);
		}

		var names = '';
	    var ids = '';
	    
		if (checked_nodes.length > 0){
			$("#structureModal").modal('hide');
			$('.full_loading').addClass('sk-loading');
			
			for (var i = 0; i < checked_nodes.length; i++) {
				
		        ids = checked_nodes[i]['dkey'];
		        names = checked_nodes[i]['text'];
		        
		        if(($("#transferToList_" + transfersCount) && $("#transferToList_" + transfersCount).val() != null && $("#transferToList_" + transfersCount).val() != '') || transferArray[transfersCount].isDeleted == true)
		        {
		        	// If last inserted record is not empty, then add a new transfer record.
		        	transfersCount++;
		        	BuildTransferRow(transfersCount);
		        }
		        
		        var option = new Option(names, ids, true, true);
		        $("#transferToList_" + transfersCount).append(option).trigger('change');
		        
		        $("#transferToList_" + transfersCount).select2("data")[0].isContact = checked_nodes[i].isContact;
				$("#transferToList_" + transfersCount).select2("data")[0].forGrouping = checked_nodes[i].forGrouping;
			}
			$('.full_loading').removeClass('sk-loading');
	
		}else{
			Swal.fire({
				title: new_corr_warning,
				text: resources_Select_One_Item_Atleast,
				showCloseButton: true,
				confirmButtonText: 'حسنا',
				icon: 'warning'
			});
		}
	});
	
	var TRANSFER_FROM_DEPT_ID=$("#TRANSFER_FROM_DEPT_ID").val();
	var TRANSFER_FROM_DEPT_AR=$("#TRANSFER_FROM_DEPT_AR").val();
	
	
	if(TRANSFER_FROM_DEPT_ID!=undefined && TRANSFER_FROM_DEPT_ID!="" && TRANSFER_FROM_DEPT_ID!="undefined"){
	
    var option = new Option(TRANSFER_FROM_DEPT_AR, TRANSFER_FROM_DEPT_ID, true, true);
    $("#transferToList_0").append(option).trigger('change');
    $("#transferToList_0").select2("data")[0].isContact = "false";
	$("#transferToList_0").select2("data")[0].forGrouping = "false";
   
	}

});

function SendTransfers() {
	//$('.ibox-content').addClass('sk-loading');
	setTimeout(function() {
		if (isValidForm() === false) {
			// enter here if not valid fields
			//$('.ibox-content').removeClass('sk-loading');
		} else if(isValidRules() === false) {
			// enter here if not valid rules
			//$('.ibox-content').removeClass('sk-loading');
	    } else {
	    	filterTransferArray();
	    	// store use
	    	
			var mode = $('#Mode').val();//'Inbox';
			if(mode=='')
			mode='Inbox';
			var commendStg  = 'multitransferswithstringdocumentids';
			if(mode == 'Sent') {
				commendStg = 'multitransferswithstringdocumentids';//'multitransferswithstringdocsent';
			} 
			
			var cced = true;
			var transfers = [];
			var receipientGctIds = [];
			for (var i = 0; i < store.length; i++) {
				var gregorianDateDueDate = store[i].DueDate;//var hijriDate
				// alert(moment(hijriDate, 'DD/MM/YYYY',true).isValid());
				if(moment(gregorianDateDueDate, 'DD/MM/YYYY',true).isValid()===true){//check this format 'DD/MM/YYYY'
					gregorianDateDueDate = gregorianDateDueDate.split('/').reverse().join('/');
				}
				var day = parseInt(gregorianDateDueDate.split("/")[2]);//hijriDate.split
				var month = parseInt(gregorianDateDueDate.split("/")[1]);//hijriDate.split
				var year = parseInt(gregorianDateDueDate.split("/")[0]);//hijriDate.split
				// var gregorianDate = hijriGregorianConvert(day, month, year);
				// var dueDate = gregorianDate.day + "/" + gregorianDate.month + "/" + gregorianDate.year;
				var dueDate = day + "/" + month + "/" + year;
				
				receipientGctIds.push(store[i].ToGctId);
				
				var priority = 1;
				if(store[i].PriorityId != null)
				{
					priority = store[i].PriorityId;
				}
				
				var MSJOSNDueDate = "";
				if(correspPrivacyLevel == null) 
					correspPrivacyLevel = 1;
				if(store[i].isExternal == 1)//isExternal 
				{
					transfers.push({
						CCed: store[i].CCed,
						PublicComment: '',
						Comments: store[i].Instruction,
						TransferDueDate: dueDate,
						Purpose: store[i].PurposeId,
						Priority: priority,
						RecipientGctId: store[i].ToGctId,
						genericId: store[i].ToGctId,
						RecipientIsContact: store[i].IsContact,
						RecipientIsGroup : store[i].ForGrouping,
						GroupName: store[i].GroupName,
						FollowUpText: store[i].FollowUpText,
						FolowUpCheck: store[i].FolowUpCheck,
						correspPrivacyLevel: correspPrivacyLevel,
						isFollowUp: store[i].isFollowUp,
						isPrivate: store[i].isPrivate,
						NonArchived: store[i].NonArchived,
						followUpDays: store[i].followUpDays,
						isExternal :"true"
					});
				}else {
					
					transfers.push({
						CCed: store[i].CCed,
						PublicComment: '',
						Comments: store[i].Instruction,
						TransferDueDate: dueDate,
						Purpose: store[i].PurposeId,
						Priority: priority,
						RecipientGctId: store[i].ToGctId,
						genericId: store[i].ToGctId,
						RecipientIsContact: store[i].IsContact,
						RecipientIsGroup : store[i].ForGrouping,
						GroupName: store[i].GroupName,
						FollowUpText: store[i].FollowUpText,
						FolowUpCheck: store[i].FolowUpCheck,
						correspPrivacyLevel: correspPrivacyLevel,
						isFollowUp: store[i].isFollowUp,
						isPrivate: store[i].isPrivate,
						NonArchived: store[i].NonArchived,
						followUpDays: store[i].followUpDays
					});
				}
				if (store[i].CCed !== true && store[i].PurposeId !== 29) {
					cced = false;
				}
			}

				var delegateUser = "";
				var delegateStructure = "";
				var data = {};
			 
				var postedData;
				var transferIds = $("#transferId").val();
				var documentIds = $("#documentId").val();
				data.token = $("#Token").val();
				data.document = documentIds;
				data.parentTransfer = transferIds;
				data.transfers = transfers;
				data.delegateUserGctId = delegateUser;
				data.delegateStructureGctId = delegateStructure;
				if(mode == 'Sent' && isRetransfer == 1)
				{
					data.isRetransfer = 1;
				}
				else
				{
					data.isRetransfer = 0;
				}
				data.CConly='false';
				if(mode == 'Sent'){
					data.CConly='true';
				}

				data.type = $("#category").val();
				data.toType = $("#category").val();
				
				data.menuMode = menuMode;
				
				postedData = JSON.stringify(data);
				if (cced && !(mode == 'Sent' && isRetransfer == 0)) {
					Swal.fire({
						title: new_corr_warning,
						text: resources_select_one_original,
						showCloseButton: true,
						confirmButtonText: resources_ok,
						icon: 'warning'
					});
					store = [];
					return false;
					
				} else {
					
					var requestUrl2 = 'Correspondence?C=' + commendStg;
					$('.transaction_data').addClass('sk-loading');					
					$.ajax({
						type: "POST",
						url: requestUrl2,
						async: false,
						data: {"data" : postedData },
						processData: true,
						success: function(retVal) {
							if(retVal.result.error != undefined && (retVal.result.error != null || retVal.result.error != ""))
							{
								if(retVal.result.error == "Closed"){
									
									Swal.fire({
										title: new_corr_warning,
										text: resources_TransferClosedAlready,
										showCloseButton: true,
										confirmButtonText: resources_ok,
										icon: 'warning'
									});

									$('.transaction_data').removeClass('sk-loading');
									
								}else{									
									Swal.fire({
										title: new_corr_warning,
										text: resources_error,
										showCloseButton: true,
										confirmButtonText: resources_ok,
										icon: 'warning'
									});
								}
							}
							else
							{
								var commingFrom=$("#commingFrom").val();
								if(commingFrom=='grid'){									
									window.parent.closeTransferModal();
								} else if(commingFrom =='search'){
									window.parent.closeTransferModal();
									$('.transaction_data').removeClass('sk-loading');
									return ;
								}else{
									$('.transaction_data').removeClass('sk-loading');
									LoadWorkspace($("#transferId").val(),$("#documentId").val());
								}
								
								clearTable();
							}														
						},
							error: function(fail) {
							//alert(fail);
						}
					});
				}
				$('.transaction_data').removeClass('sk-loading');
			return false;

		}
	}, 1);
}

function isValidForm() {
	
	var isValid = true;
    var index = 0;
    var idRow;
	$('#transfersTable tbody').find('tr').each(function() {
		idRow = this.id;
		index =  Number(idRow.split('_')[1]); 
		
		// validate required inputs
		var transferToId = $("#transferToList_" + index).val();
		var purposeId = $("#purposeList_" + index).val();
		var priorityId = $("#priorityList_" + index).val();
		var dueDate = $("#dueDateCalendar_" + index).val().replace(/-/g, "/");
		var ccedValue = $("#ccedTransfer_" + index).is(":checked");
		var isFollowUpValue = $("#followupTransfer_" + index).is(":checked");
		var isPrivateValue= $("#isPrivate_" + index).is(":checked");
		var NonArchivedValue= $("#NonArchived_" + index).is(":checked");

		if(transferToId !== '' && transferToId !== null && purposeId !== '' && priorityId !== '' && dueDate !== '') {

			if(dueDate.length != 10) {
				Swal.fire({
					title: resources_error,
					text: new_corr_err_date,
					confirmButtonText: resources_ok,
					icon: 'error',
					allowOutsideClick: false
				});
				
				isValid = false;
				
			}
				
				var transferTo = $("#transferToList_" + index).select2('data')[0].text;
				var purpose = $("#purposeList_" + index).select2('data')[0].text;
				var priority = $("#priorityList_" + index).select2('data')[0].text;
				var notes = $("#u_notes_" + index).val();
				var ccedText = "";
				var isPrivateText="";
				var NonArchivedText="";
				if (ccedValue) {
					ccedText = "نعم";
				} else {
					ccedText = "لا";
				}
					if (isPrivateValue) {
					isPrivateText = "نعم";
				} else {
					isPrivateText = "لا";
				}
				
					if (NonArchivedValue) {
					NonArchivedText = "نعم";
				} else {
					NonArchivedText = "لا";
				}
				
				var isFollowUpText = "";
				if (isFollowUpValue) {
					isFollowUpText = "نعم";
				} else {
					isFollowUpText = "لا";
				}
				var isContact = $("#transferToList_" + index).select2("data")[0].isContact;
				var forGrouping = $("#transferToList_" + index).select2("data")[0].forGrouping;
				var isExternal = $("#transferToList_" + index).select2("data")[0].isExternal;
							
				// update transferArray
				transferArray[index].isDeleted = false;
				transferArray[index].transferToId = transferToId;
				transferArray[index].transferTo = transferTo;
				transferArray[index].purposeId = purposeId;
				transferArray[index].purpose = purpose;
				transferArray[index].priorityId = priorityId;
				transferArray[index].priority = priority;
				transferArray[index].dueDate = dueDate;
				transferArray[index].notes = notes;
				transferArray[index].ccedValue = ccedValue;
				transferArray[index].ccedText = ccedText;
				transferArray[index].isContact = isContact;
				transferArray[index].isPrivateValue = isPrivateValue;
				transferArray[index].NonArchivedValue = NonArchivedValue;
				transferArray[index].isPrivateText = isPrivateText;
				transferArray[index].forGrouping = forGrouping;
				transferArray[index].isExternal = isExternal;
				transferArray[index].isFollowUpValue = isFollowUpValue;
				transferArray[index].isFollowUpText = isFollowUpText;
			
		} else {
			Swal.fire({
				title: resources_MandatoryFields,
				text: resources_MandatoryFieldsMsg,
				confirmButtonText: resources_ok,
				icon: 'error',
				allowOutsideClick: false
			});
			
			isValid = false;
		}
	});
	
    return isValid;
}

function isValidRules() {
	debugger;
	var documentType = $("#category").val();
//	console.log(transferArray);
	var isValidR = true;
	var isDuplicated = false;
	var isGroupTo = false;
	var countTO = 0;
	var countOriginalExternal = 0;
	
	for (var i = 0; i < transferArray.length ; i++) {
		
		var isExternal = transferArray[i].isExternal;
		if(isExternal == 1 && transferArray[i].ccedValue  == false)
		{
			countOriginalExternal++;
			break;
		}
		
        if (transferArray[i].isDeleted == false) {
        	var count = 0;
        	var obj1 = transferArray[i];
        	if(obj1.ccedValue == false && (obj1.forGrouping == true || obj1.forGrouping == "true"))
			{
				isGroupTo = true;
				break;
			}
        	
        	if(obj1.ccedValue  == false){
        		countTO++;
        	}
        		            	
        	for (var y = 0; y < transferArray.length ; y++) {
        		if (transferArray[y].isDeleted == false) {
        			
        			var obj2 = transferArray[y];
        			if(obj1.transferToId == obj2.transferToId)
        				count++;
        		}
        		
        		if(count >= 2)
        			isDuplicated = true;
    		}
        }
	}

	if (isDuplicated) {
		Swal.fire({
			title: resources_error,
			text: new_corr_duplicate_p,
			confirmButtonText: resources_ok,
			icon: 'error',
			allowOutsideClick: false
		});
		
		isValidR = false;
		
	} else if(countTO > 1){
		if(documentType != 'Circular' && documentType != 'Decision'){
			Swal.fire({
				title: resources_error,
				text: new_corr_snd_org_mul,
				confirmButtonText: resources_ok,
				icon: 'error',
				allowOutsideClick: false
			});
			
			isValidR = false;
		}
	}
	else
	{
		if(isGroupTo)
		{
			Swal.fire({
				title: new_corr_warning,
				text: new_corr_snd_org_mul,
				showCloseButton: true,
				confirmButtonText: resources_Ok,
				icon: 'warning'
			});
			isValidR = false;
		}
		else if(countOriginalExternal > 1)
		{
			Swal.fire({
				title: new_corr_warning,
				text: new_corr_snd_org_mul,
				showCloseButton: true,
				confirmButtonText: resources_Ok,
				icon: 'warning'
			});
			isValidR = false;
		}
	}
	return isValidR;
}

function filterTransferArray(){
		if (transferArray.length > 0) {
			for (i = 0; i < transferArray.length; i++) {
				if (transferArray[i].isDeleted === false) {
					store.push({ 
						ToGctId: transferArray[i].transferToId, 
						isFollowUp: transferArray[i].isFollowUpValue, 
						isPrivate: transferArray[i].isPrivateValue,
						NonArchived: transferArray[i].NonArchivedValue,
						FollowUpText: "1", 
						FolowUpCheck: null, 
						followUpDays: "", 
						DueDate: transferArray[i].dueDate, 
						PurposeId: transferArray[i].purposeId, 
						Instruction: transferArray[i].notes, 
						PublicInstruction: null, 
						CCed: transferArray[i].ccedValue, 
						IsContact:transferArray[i].isContact,
						isExternal:transferArray[i].isExternal, 
						ForGrouping : transferArray[i].forGrouping, 
						PriorityId: transferArray[i].priorityId, 
						GroupName: null, 
						ParentId: null 
					});
				}
			}
		}
}

function clearTable() {
	$("#transfersTable > tbody").empty();
	transfersCount = 0;
	transferArray = [];
	store = [];
}

function hijriDate(){
	let $picker = $('.hijri-date-2');
	
	$picker.hijriDatePicker({
		locale: lang == 'ar' ? "ar-sa" : "",
        allowInputToggle: true,
        isRTL: lang == 'ar' ? true : false,
        keepOpen: false,
        useCurrent: false,
        hijri: true,
        showClear: false,
        showTodayButton: false,
        showClose: false,
        showSwitcher: false,
        minDate: getToday(),
        icons: {
            previous: '<i class="fa fa-angle-double-right"></i>',
            next: '<i class="fa fa-angle-double-left"></i>',
			today: new_corr_today,
			clear: new_corr_clear,
		    close: new_corr_close
        }
	});
	
	$picker.hijriDatePicker().on('dp.show', function() {
		var datepicker = $('body').find('.bootstrap-datetimepicker-widget:last'),
	    position = datepicker.offset();

		// Move Date Picker to the exact same place it was but attached to body
		datepicker.appendTo('body');
		datepicker.css({
		    position: 'absolute',
		    top: position.top,
		    bottom: 'auto',
		    left: position.left,
		    right: 'auto'
		});
	}).on('dp.hide', function() {
		//
	});
}

function isCCsend(){
	$('.checkCCsend').prop('checked', true);
	$('.checkCCsend').attr("disabled", true);
}

function AddToFavorites(){
	var checked_nodes = $('#treeStructure').treeview('getChecked');
	var names = '';
    var ids = '';
    
	if (checked_nodes.length > 0){
		
		$('#structureModal .modal-body').addClass('sk-loading');
		
		var favorites = [];
		for(var i in checked_nodes)
		{
			var node = checked_nodes[i];
			var isContact = node.isContact;
			var id = node.dkey;
			
			var favorite = {};
			favorite['type'] = (isContact == false || isContact == 'false') ? 'dept' : 'user';
			favorite['id'] = id;
			
			favorites.push(favorite);
		}
		
		$.ajax({
			type: "POST",
			url: "OrganizationServlet?C=saveuserfavorite",
			data: {"data" : JSON.stringify(favorites) },
			processData: true,
			success: function (data) {
				MultiFavorites();
				$('.modal-body').removeClass('sk-loading');
			}
		});
		
	}else{
		Swal.fire({
				title: new_corr_warning,
				text: resources_Select_One_Item_Atleast,
				showCloseButton: true,
				confirmButtonText: 'OK',
				icon: 'warning'
			});
	}
}

function RemoveFromFavorites(){
	var checked_nodes = $('#treeFavorites').treeview('getChecked');
	
	if (checked_nodes.length > 0){
		
		$('#structureModal .modal-body').addClass('sk-loading');
		
		var favorites = [];
		for(var i in checked_nodes)
		{
			var node = checked_nodes[i];
			var favorite = {};
			favorite['dkey'] = node.id;
			
			favorites.push(favorite);
		}
		
		$.ajax({
			type: "POST",
			url: "OrganizationServlet?C=removefavorite",
			data: {"data" : JSON.stringify(favorites) },
			processData: true,
			success: function (data) {
				MultiFavorites();
				$('.modal-body').removeClass('sk-loading');
			}
		});
		
	}else{

		Swal.fire({
			title: new_corr_warning,
			text: resources_Select_One_Item_Atleast,
			showCloseButton: true,
			confirmButtonText: resources_Ok,
			icon: 'warning'
		});
	}
}

function BuildTransferRow(nextID) {
	var transferToHtml = "<div id='transferToDiv_" + nextID + "' class='form-group recipient-div'></div>";
	var purposeHtml = "<div id='purposeDiv_" + nextID + "' class='form-group'></div>";
	var priorityHtml = "<div id='priorityDiv_" + nextID + "' class='form-group'></div>";
	var dueDateHtml = "<div class='form-group'>"+
					        "<div class='input-group'>"+
					            "<input id='dueDateCalendar_" + nextID + "' type='text' class='form-control gregorian-date gregorian-date'  placeholder='" + resources_DueDate + "' />"+
					            "<span class='input-group-addon'><i class='fa fa-calendar'></i></span>"+
					        "</div>"+
					   "</div>";//hijri-date-2
	var commentsHtml = "<div class='form-group'>" +
							"<textarea id='u_notes_" + nextID + "' class='form-control' rows='1' placeholder='" + resources_WriteYourCommentHere + "'></textarea>" +
					   "</div>";
					   
	var isPrivateHtml = "<div class='form-group'>"+
		                        "<div class='form-check abc-checkbox abc-checkbox-warning'>"+
		                            "<input id='isPrivate_" + nextID + "' name='isPrivate_" + nextID + "' class='form-check-input ' type='checkbox'/>"+
		                            "<label class='form-check-label' for='isPrivate_" + nextID + "'><span class='form-check-text'>" + resources_CC + "</span></label>"+
		                        "</div>"+
		                    "</div>";
		                    
	var NonArchivedHtml = "<div class='form-group'>"+
		                        "<div class='form-check abc-checkbox abc-checkbox-warning'>"+
		                            "<input id='NonArchived_" + nextID + "' name='NonArchived_" + nextID + "' class='form-check-input ' type='checkbox'/>"+
		                            "<label class='form-check-label' for='NonArchived_" + nextID + "'><span class='form-check-text'>" + resources_CC + "</span></label>"+
		                        "</div>"+
		                    "</div>";	                    
		                    				   
	var ccedTransferHtml = "<div class='form-group'>"+
		                        "<div class='form-check abc-checkbox abc-checkbox-warning'>"+
		                            "<input id='ccedTransfer_" + nextID + "' name='ccedTransfer_" + nextID + "' class='form-check-input checkCCsend' type='checkbox'/>"+
		                            "<label class='form-check-label' for='ccedTransfer_" + nextID + "'><span class='form-check-text'>" + resources_CC + "</span></label>"+
		                        "</div>"+
		                    "</div>";
							
	var followupHtml = "<div class='form-group'>"+
		                        "<div class='form-check abc-checkbox abc-checkbox-warning'>"+
		                            "<input id='followupTransfer_" + nextID + "' name='followupTransfer_" + nextID + "' class='form-check-input' type='checkbox'/>"+
		                            "<label class='form-check-label' for='followupTransfer_" + nextID + "'><span class='form-check-text'>" + resources_Followup + "</span></label>"+
		                        "</div>"+
		                    "</div>";
	
	var tr = "<tr id='tr_" + nextID + "'>" +
				"<td>" + transferToHtml + "</td>" +
				"<td>" + purposeHtml + "</td>" +
				"<td>" + priorityHtml + "</td>" +
				"<td>" + dueDateHtml + "</td>" +
				"<td>" + commentsHtml + "</td>" +
				"<td>" + isPrivateHtml + "</td>" +
				"<td>" + NonArchivedHtml + "</td>" +
				"<td>" + ccedTransferHtml + "</td>" +
//				"<td>" + followupHtml + "</td>" +
				"<td>" +
					"<a href='javascript:void(0)' class='deleteTransferBtn deleteBtn' id='deleteTransferButton_" + nextID + "'><i class='fa fa-trash-o' data-toggle='tooltip' title='حذف'></i></a>" +
				"</td>" +
			 "</tr>";

	
	$("#transfersTable").append($(tr).hide().fadeIn());
	
	fillPurposes("purposeList_" + nextID, "purposeDiv_" + nextID);
	fillPriorities("priorityList_" + nextID, "priorityDiv_" + nextID); 
	fillContactsCombo("transferToList_" + nextID, "transferToDiv_" + nextID);
	// hijriDate();
	gregorianDate();
	
	var folderDueDate = $("#FOLDER_DUEDATE").val() || $("#duedate").val();//$("#FOLDER_HIJRIDUEDATE").val()
	if((folderDueDate && folderDueDate != "undefined") && 1!=1)
	{
		if(folderDueDate.includes("/")){
			// folderDueDate = folderDueDate.split('/').reverse().join('/');
			var day = parseInt(folderDueDate.split("/")[2]);
			var month = parseInt(folderDueDate.split("/")[1]);
			var year = parseInt(folderDueDate.split("/")[0]);
			folderDueDate = day + '-' + month + '-' + year;
		}
		var splitDueDate = folderDueDate.split("-")
		folderDueDate = splitDueDate[2] + "-" + (splitDueDate[1].length == 1 ? '0' + splitDueDate[1] : splitDueDate[1]) + "-" + (splitDueDate[0].length == 1 ? '0' + splitDueDate[0] : splitDueDate[0]);
			
		if(($("#FOLDER_DUEDATE").val()!="") && ($("#FOLDER_DUEDATE").val()!=undefined)){
				folderDueDate = folderDueDate.split('-').reverse().join('-');
		 //display this format dd-mm-yyyy for column due date after click on "+" 'new row' for two cases (new correspondence internal/external.
		}
		if(moment(folderDueDate, 'YYYY-MM-DD',true).isValid()===true){
			folderDueDate = folderDueDate.split('-').reverse().join('-');
		}
		$("#dueDateCalendar_" + nextID).val(folderDueDate);
	}
	else
	{
		var duedate = getNextDate();
		$("#dueDateCalendar_" + nextID).val(duedate);
	}
	
	var mode = $('#Mode').val();
    if(mode == 'Sent')
    {
    	isCCsend();
    }
	
    // here push transferArray
	transferArray.push({
		"index": nextID, 
		"isDeleted": false,
        "transferToId": null,
		"transferTo": null,
		"purposeId": null,
		"purpose": null,
		"priorityId": null,
		"priority": null,
		"dueDate": null,
		"notes": null,
		"ccedValue": null,
		"ccedText": null,
		"isContact": null,
		"forGrouping": null,
		"isExternal":null
	});
	
}

function getNextDate() {

	var currentDate = new Date();
	currentDate.setDate(currentDate.getDate() + 1);	
	var monthStr = (currentDate.getMonth()+1);
	if((monthStr+"").length == 1)
		monthStr = "0"+monthStr;
	var dayStr = currentDate.getDate();
	if((dayStr+"").length == 1)
		dayStr = "0"+dayStr;
	
//	var res = gregorianHijriConvertt(currentDate.getDate(),currentDate.getMonth()+1,currentDate.getFullYear());
//	return res.year + "-" + res.month + "-" + res.day;
	var res = dayStr + "-" + monthStr + "-" + currentDate.getFullYear();
	return res;
}

function MapingNodes (data) {
	
	var map = new Map();
	for (var i = 0; i < data.length; i++) {
		
		var node = data[i];

		if (node.disabledCheck == true) {
			node.checkable = false;
			node.hideCheckbox = true;
			node.class = 'text-muted';
		}
		
		map.set(node.id, node);
	}
	
	return map;
}

function MultiStructureLazyLoad() {
	$("#treeStructure").empty();
	$('#structureModal .modal-body').addClass('sk-loading');
	
	var documentType = $("#category").val();
	var deptType = $("#deptType").val();
	if(documentType && documentType == 'Internal_Draft' && deptType == '5')
	{
//		$("#addToFavBtn").hide();
//		$("#favGroupDiv").hide();
		
		$.ajax({
			type: "POST",
			url: "OrganizationServlet?C=getstructuresforjstreedraft",
			success: function (data) {
				if (data.length > 0) {
					var treeCheck = $('#treeStructure').treeview({
						data: data,
						expandIcon: 'fa fa-angle-left',
						collapseIcon: 'fa fa-angle-down',
						checkedIcon: 'fa fa-check-circle',
						uncheckedIcon: 'fa fa-circle-o',
						showBorder: false,
						showCheckbox: true
					});
				}
				$('.modal-body').removeClass('sk-loading');
			}
		});
	}
	else
	{
		var privacy = $("#privacy").val();
		$.ajax({
			type: "POST",
			url: "OrganizationServlet?C=getstructuresforjstree&privacy="+privacy,
			success: function (data) {
				
				var map = MapingNodes(data);

				var res = [];
				res.push(map.entries().next().value[1]);

				if (res.length > 0) {
					var treeStructure = $('#treeStructure').treeview({
						data: res,
					    //nodeIcon: set from backend,
						expandIcon: 'fa fa-angle-left',
						collapseIcon: 'fa fa-angle-down',
						checkedIcon: 'fa fa-check-circle',
						uncheckedIcon: 'fa fa-circle-o',
						showBorder: false,
						showCheckbox: true,
						lazyLoad: function (node, display) {
//							console.log(node);
							$.ajax({
								type: "POST",
								url: "OrganizationServlet?C=getstructuresforjstree&privacy=" + privacy + "&id=" + node.id,
								success: function (data) {
									
									var map = MapingNodes(data);

									// display
									setTimeout(function() {
										display(data);
									}, 100);
								}
							});
						},
					});
				}
				$('.modal-body').removeClass('sk-loading');
			}
		});	
		
		if(documentType && documentType == 'Internal_Draft')
		{
//			$("#addToFavBtn").hide();
//			$("#favGroupDiv").hide();
		}
		else
		{
			MultiFavorites();
			MultiGroups();
		}
	}
}

function MultiStructureNoLazyLoad() {
	
	$(".treeCheck").empty();
	
	$('#structureModal .modal-body').addClass('sk-loading');
	
	$.ajax({
		type: "POST",
		url: "OrganizationServlet?C=getstructuresforjstreenolazyload",
		success: function (data) {
			if (data.length > 0) {
				var treeCheck = $('#treeStructure').treeview({
					data: data,
					expandIcon: 'fa fa-angle-left',
					collapseIcon: 'fa fa-angle-down',
					checkedIcon: 'fa fa-check-circle',
					uncheckedIcon: 'fa fa-circle-o',
					showBorder: false,
					showCheckbox: true
				});
			}
			$('.modal-body').removeClass('sk-loading');
		}
	});	
	
	MultiFavorites();
	MultiGroups();
}

function MultiFavorites() {
	$("#treeFavorites").empty();
	
    var treeFavorites = $('#treeFavorites').treeview({
    	nodeIcon: "fa fa-heart text-info",
    	expandIcon: 'fa fa-angle-left',
		collapseIcon: 'fa fa-angle-down',
		checkedIcon: 'fa fa-check-circle',
		uncheckedIcon: 'fa fa-circle-o',
		showBorder: false,
		showCheckbox: true,
        dataUrl: {
			type: "POST",
			url: "OrganizationServlet?C=getuserfavorites", // fake url for Favorites demo only
			success: function (data) {
				
				// instead of var and for loop, you can set node.selectable(false); in response
				var map = new Map();
				for (var i = 0; i < data.length; i++) {
					var node = data[i];
					node.selectable = false;
					map.set(node.id, node);
				}
				//================================
								
				return map;
			}
		},
    }); 	
}

function MultiGroups() {
	$("#treeGroups").empty();
	
    var treeFavorites = $('#treeGroups').treeview({
    	nodeIcon: "fa fa-group text-info",
    	expandIcon: 'fa fa-angle-left',
		collapseIcon: 'fa fa-angle-down',
		checkedIcon: 'fa fa-check-circle',
		uncheckedIcon: 'fa fa-circle-o',
		showBorder: false,
		showCheckbox: true,
        dataUrl: {
			type: "POST",
			url: "OrganizationServlet?C=getusergroups", // fake url for Favorites demo only
			success: function (data) {
				
				var map = new Map();
				for (var i = 0; i < data.length; i++) {
					var node = data[i];
					node.selectable = false;
					map.set(node.id, node);
				}
				//================================
								
				return map;
			}
		},
    }); 	
}

function gregorianDate(){
	debugger;
	let $picker = $('.gregorian-date');
	var duedate=$("#FOLDER_DUEDATE").val();
	if(duedate==null){
		duedate= $("#duedate").val();
	}else{
	var parts = duedate.split("-");
	 duedate = parts[2] + "-" + parts[1] + "-" + parts[0];
	 }
	$picker.hijriDatePicker({
		locale: lang == 'ar' ? "ar-sa" : "",
        allowInputToggle: true,
        isRTL: lang == 'ar' ? true : false,
        keepOpen: false,
        useCurrent: false,
        hijri: false,//true
        showClear: false,
        showTodayButton: false,
        showClose: false,
        showSwitcher: false,
        minDate: getToday(),
	//	maxDate: duedate, 
        icons: {
            previous: '<i class="fa fa-angle-double-right"></i>',
            next: '<i class="fa fa-angle-double-left"></i>',
            today: 'تاريخ اليوم',
            clear: 'حذف',
            close: 'اغلاق'
        }
	});
	
	$picker.hijriDatePicker().on('dp.show', function() {
		var datepicker = $('body').find('.bootstrap-datetimepicker-widget:last'),
	    position = datepicker.offset();

		// Move Date Picker to the exact same place it was but attached to body
		datepicker.appendTo('body');
		datepicker.css({
		    position: 'absolute',
		    top: position.top,
		    bottom: 'auto',
		    left: position.left,
		    right: 'auto'
		});
	}).on('dp.hide', function() {
		//
	});
}