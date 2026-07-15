var delegationId = "";
var delegations = [];

$(document).ready(function() {	
	if($('#UsersForDelegationList').length == 0) {
		$('.ibox-content').addClass('sk-loading');
		$.when(
			getUsersForDelegation(),
			getPrivacies(),
			getAllDelegations()
		).done(function(a1, a2, a3) {	  
			$('.ibox-content').removeClass('sk-loading');
		});
	}
	
	var d = new Date();
	var day = d.getDate();
	var month = d.getMonth()+1;
	var year = d.getFullYear();
	var today = year + "-" + pad(month) + "-" + pad(day);
	
	$(".hijri-date").hijriDatePicker({
		locale: "ar-sa",
		allowInputToggle: true,
		isRTL: true,
		// viewMode:'months',
		keepOpen: false,
		useCurrent: false,
		hijri: true,
		//debug: true,
		showClear: false,
		showTodayButton: false,
		showClose: false,
		showSwitcher: false,
		icons: {
			previous: '<i class="fa fa-angle-double-right"></i>',
			next: '<i class="fa fa-angle-double-left"></i>',
			today: del_today,
			clear: del_delete,
			close: del_close
		},
		minDate: today
	});
	
	$(document).on("click", ".editDelegationBtn", function(e) {
		clearForm();
		var index = $(e.target.parentNode)[0].id.split("_")[1];
		fillForm(index);
	});
	
	$(document).on("click", ".deleteDelegationBtn", function(e) {
		clearForm();
		var index = $(e.target.parentNode)[0].id.split("_")[1];
		deleteDelegation(index);
	});
	
	$('#allCheckbox').change(function() {
        if ($(this).is(':checked')) {
            $("#newCheckbox").attr("disabled", true);
            $("#sentCheckbox").attr("disabled", true);
            $("#draftCheckbox").attr("disabled", true);
        }
		else {
			$("#newCheckbox").removeAttr("disabled");
			$("#sentCheckbox").removeAttr("disabled");
			$("#draftCheckbox").removeAttr("disabled");
		}
    });
});

function getUsersForDelegation() {
	
	var extraParams = {
		"url": 	"HomePageServlet?C=GetStructureContacts&token=" + $("#TokenHidden").val()
	};
	
	var controlObj = {
		"Type": "addressbook",
		"IdField": "GctId-Id",
		"TextField": "FullNameAr"
	}

	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName("UsersForDelegationList");
	add.setParent($("#UsersForDelegationDiv"));
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.setExtraParams(extraParams);
	add.initiate();

	var add2 = new LinkControl(window,document);
	add2.setCtrlType(controlObj.Type);
	add2.setLinkType(controlObj.Type);
	add2.setName("FromUsersDelegationList");
	add2.setParent($("#FromUsersDelegationDiv"));
	add2.setSrcFields(controlObj.IdField);
	add2.setReturnField(controlObj.TextField);
	add2.setUrl(controlObj.url);
	add2.setExtraParams(extraParams);
	add2.initiate();
	
	return;
}

function getPrivacies() {
	return $.ajax({
		type: "POST",
		url:"CTSC?C=PrivacyList",
		data: {},
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		for (var iPrivacy = 0; iPrivacy < result.length ; iPrivacy++) {
        	//if(data[iPrivacy].Value <= $('#ctsMaxUserPrivacy').val()) 
    		//{
				var liElement = createPrivacyCheckbox(result[iPrivacy]);
        		
        		$("#privacyDiv").append($(liElement));
    		//}
        };
	}).fail(function (xhr) {
		alert(xhr);
	});
}

function createPrivacyCheckbox(object) {
	var liElement = "<div class='form-check abc-checkbox abc-checkbox-info'>" +
				  "<input id='Checkbox_" + object.Value + "' name='delegationTransfersPrivacy' value='" + object.TextAr + "' class='form-check-input' type='checkbox'/>" +
				  "<label class='form-check-label' for='Checkbox_" + object.Value + "'>" +
							object.TextAr +
				  "</label>" +
				  "</div>";
	return liElement;
}

function saveDelegation() {
	if ($("#UsersForDelegationList").val() != '' && $("#UsersForDelegationList").val() != null && $("#FromUsersDelegationList").val() != '' && $("#FromUsersDelegationList").val() != null && $('#startDateCalendar').val() != '' && ($('#endDateCalendar').val() != '' || $('#infiniteCheckbox').is(":checked"))) {
		if($('#UsersForDelegationList').val() == $("#FromUsersDelegationList").val()) {
			Swal.fire({
				title: new_corr_warning,
				text: del_different_users,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
			return;
		}
		var isInfinite = $('#infiniteCheckbox').is(":checked");
		
		var startDateStr = $('#startDateCalendar').val().replace(/-/g, "");
		var startDateInt = parseInt(startDateStr);
		
		var startHijriDate = $("#startDateCalendar").val();
		var startDay = parseInt(startHijriDate.split("-")[2]);
		var startMonth = parseInt(startHijriDate.split("-")[1]);
		var startYear = parseInt(startHijriDate.split("-")[0]);
		var startGregorianDate = hijriGregorianConvert(startDay, startMonth, startYear);
		
		if(isInfinite == false) {
			var endDateStr = $('#endDateCalendar').val().replace(/-/g, "");
			var endDateInt = parseInt(endDateStr);
			if(startDateInt > endDateInt) {
				Swal.fire({
					title: new_corr_warning,
					text: del_warning_txt,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'warning'
				});
				return;
			}
		}
		
		$('.ibox-content').addClass('sk-loading');
		var isAll = $('#allCheckbox').is(":checked");
		var isNew = $('#newCheckbox').is(":checked");
		var isSent = $('#sentCheckbox').is(":checked");
		var isDraft = $('#draftCheckbox').is(":checked");
		var canSign = $('#signCheckbox').is(":checked");
		var transfersPrivacies = [];
		
		var endHijriDate;
		var endDay;
		var endMonth;
		var endYear;
		var endGregorianDate;
		if(isInfinite == false) {
			endHijriDate = $("#endDateCalendar").val();
			endDay = parseInt(endHijriDate.split("-")[2]);
			endMonth = parseInt(endHijriDate.split("-")[1]);
			endYear = parseInt(endHijriDate.split("-")[0]);
			endGregorianDate = hijriGregorianConvert(endDay, endMonth, endYear);
		}
		
		var postedData;
		var data = {};
		data.token = $("#TokenHidden").val();
		data.delegationId = delegationId;
		var delegatedUser=$('#UsersForDelegationList').val();
		if(delegatedUser.includes("_")){
			delegatedUser=delegatedUser.split("_")[1];
		}
		data.toContactGctId = delegatedUser;//$('#UsersForDelegationList').val();
		
		var delegatingUser = $('#FromUsersDelegationList').val();
		if(delegatingUser.includes("_")){
			delegatingUser=delegatingUser.split("_")[1];
		}
		data.fromContactGctId = delegatingUser;
		
		data.fromDate =  startGregorianDate.day + "/" + startGregorianDate.month + "/" + startGregorianDate.year;
		if(isInfinite == true) {
			data.toDate = null;
		}
		else {
			data.toDate = endGregorianDate.day + "/" + endGregorianDate.month + "/" + endGregorianDate.year;
		}
		data.canSign = canSign;
		data.allEnabled = isAll;
		data.draftEnabled = isDraft;
		data.inboxEnabled = isNew;
		data.sentEnabled = isSent;
		data.followUpEnabled = false; //
		data.closedEnabled = false; //
		
		$("input[name='delegationTransfersPrivacy']").each(function() {
			if($(this).is(":checked")) {
				transfersPrivacies.push($(this).attr('id').split("_")[1]);
			}
		});
		
		data.requiredPrivacy = transfersPrivacies.join(",");
		if (delegationId != '') {
			data.delegationId = delegationId;
			postedData = JSON.stringify(data);
			$.ajax({
				url: "HomePageServlet?C=EditDelegation",
				type: 'POST',
				data: JSON.parse(postedData),
				dataType: "json",
				processData: true,
			}).then(function (editResult) {
				if (editResult.EditDelegationResult == true) {
					$("#newCheckbox").removeAttr("disabled");
					$("#sentCheckbox").removeAttr("disabled");
					$("#draftCheckbox").removeAttr("disabled");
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
						text: del_warning_desc,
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
				url: "HomePageServlet?C=calldelegation",
				type: 'POST',
				data: JSON.parse(postedData),
				dataType: "json"
			}).then(function (addResult) {
				if (addResult.CallDelegationResult != 0) {
					$("#newCheckbox").removeAttr("disabled");
					$("#sentCheckbox").removeAttr("disabled");
					$("#draftCheckbox").removeAttr("disabled");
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
						text: del_warning_desc,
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

function getAllDelegations() {
	var Store = [];
    return $.ajax({
        url: 'CTSC?C=AdminDelegationList&token=' + $("#TokenHidden").val(),
        cache: false
    }).then(function (data) {
        if (data.length > 0) {
            for (var i = 0; i < data.length; i++) {
				delegations.push(data[i]);
				
                var fromContact = data[i].FromContact.FullName;
                var toContact = data[i].ToContact.FullName;

				var reqPrivacyText = "";
				var reqPrivacyList = []
				if (data[i].RequiredPrivacy.length > 0) {
					for (var iprivacy = 0; iprivacy < data[i].RequiredPrivacy.length; iprivacy++) {
						reqPrivacyList.push(data[i].RequiredPrivacy[iprivacy].TextAr);
					}
					reqPrivacyText = reqPrivacyList.join(",");
				}
				
				var isAllText = data[i].AllEnabled ? new_corr_yes : new_corr_no;
				var isNewText = data[i].InboxEnabled ? new_corr_yes : new_corr_no;
				var isSentText = data[i].SentEnabled ? new_corr_yes : new_corr_no;
				var isDraftText = data[i].DraftEnabled ? new_corr_yes : new_corr_no;
				var canSignText = data[i].CanSign ? new_corr_yes : new_corr_no;
				
				var gregorianFromDate = data[i].FromDate.split(" ")[0];
				var hijriStartDate = gregorianHijriConvert(gregorianFromDate.split("-")[1], gregorianFromDate.split("-")[0], gregorianFromDate.split("-")[2]);
				var hijriStartDateStr = hijriStartDate.day + "/" + hijriStartDate.month + "/" + hijriStartDate.year;
				
				var gregorianToDate;
				var hijriEndDate;
				var hijriEndDateStr;
				
				if(data[i].ToDate != null && data[i].ToDate != "") {
					gregorianToDate = data[i].ToDate.split(" ")[0];
					hijriEndDate = gregorianHijriConvert(gregorianToDate.split("-")[1], gregorianToDate.split("-")[0], gregorianToDate.split("-")[2]);
					hijriEndDateStr = hijriEndDate.day + "/" + hijriEndDate.month + "/" + hijriEndDate.year;
				}
				else {
					hijriEndDateStr = resource_InfiniteEndDate;
				}
				
				//console.log(hijriStartDateStr + " " + hijriEndDateStr);
				var row = '<tr>' + 
						  '<td>' + fromContact + '</td>' + 
						  '<td>' + toContact + '</td>' + 
						  '<td>' + hijriStartDateStr + '</td>' + 
						  '<td>' + hijriEndDateStr + '</td>' + 
						  '<td>' + reqPrivacyText + '</td>' + 
						  '<td>' + isAllText + '</td>' + 
						  '<td>' + isNewText + '</td>' + 
						  '<td>' + isSentText + '</td>' + 
						  '<td>' + isDraftText + '</td>' +
						  '<td>' + canSignText + '</td>' +
						  '<td><a class="editDelegationBtn" id="editDelegationButton_' + i + '" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="تعديل"></i></a><a href="javascript:void(0)" class="deleteDelegationBtn" id="deleteDelegationButton_' + i + '" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="حذف"></i></a></td>' +
						  '</tr>';
						  
				$("#delegationsTable tbody").append($(row));
			}

            $('.editDelegationBtn').click(function () {
                //ConfirmationEdit(this.id.split('_')[2]);
            });

            $('.deleteDelegationBtn').click(function () {
                //Delete(this.id.split('_')[2]);
            });

        } else {
            
        }
    }).fail(function (xhr) {
        alert(xhr);
    });
}

function clearForm() {
	$("#UsersForDelegationList").val('');
	$("#UsersForDelegationList").trigger('change');
	$("#FromUsersDelegationList").val('');
	$("#FromUsersDelegationList").trigger('change');
	$("#startDateCalendar").val('');
	$("#endDateCalendar").val('');
	$("#infiniteCheckbox").prop("checked", false);
	$("input[name='delegationTransfersType']").prop("checked", false);
	$("input[name='delegationTransfersPrivacy']").prop("checked", false);
	$("#newCheckbox").removeAttr("disabled");
	$("#sentCheckbox").removeAttr("disabled");
	$("#draftCheckbox").removeAttr("disabled");
	$("#signCheckbox").prop("checked", false);
}

function fillForm(index) {
	var delegation = delegations[index];
	delegationId = delegation.Id;
	
	$("#UsersForDelegationList").append("<option selected value='" + delegation.ToContact.GctId + "'>" + delegation.ToContact.FullNameAr + "</option>");
	$("#UsersForDelegationList").trigger('change.select2');
	
	$("#FromUsersDelegationList").append("<option selected value='" + delegation.FromContact.GctId + "'>" + delegation.FromContact.FullNameAr + "</option>");
	$("#FromUsersDelegationList").trigger('change.select2');

	var gregorianFromDate = delegation.FromDate.split(" ")[0];
	var hijriStartDate = gregorianHijriConvert(gregorianFromDate.split("-")[1], gregorianFromDate.split("-")[0], gregorianFromDate.split("-")[2]);
	var hijriStartDateStr = hijriStartDate.year + "-" + hijriStartDate.month + "-" + hijriStartDate.day;
	$("#startDateCalendar").val(hijriStartDateStr);
	
	if(delegation.ToDate != null && delegation.ToDate != "") {
		var gregorianToDate = delegation.ToDate.split(" ")[0];
		var hijriEndDate = gregorianHijriConvert(gregorianToDate.split("-")[1], gregorianToDate.split("-")[0], gregorianToDate.split("-")[2]);
		var hijriEndDateStr = hijriEndDate.year + "-" + hijriEndDate.month + "-" + hijriEndDate.day;
		$("#endDateCalendar").val(hijriEndDateStr);
	}
	else {
		$("#infiniteCheckbox").prop("checked", true);
	}
	
	if(delegation.AllEnabled) {
		$("#allCheckbox").prop("checked", true);
		$("#newCheckbox").attr("disabled", true);
		$("#sentCheckbox").attr("disabled", true);
		$("#draftCheckbox").attr("disabled", true);
	}
	if(delegation.InboxEnabled) {
		$("#newCheckbox").prop("checked", true);
	}
	if(delegation.SentEnabled) {
		$("#sentCheckbox").prop("checked", true);
	}
	if(delegation.DraftEnabled) {
		$("#draftCheckbox").prop("checked", true);
	}
	if(delegation.CanSign) {
		$("#signCheckbox").prop("checked", true);
	}
	
	var privacies = delegation.RequiredPrivacyStr.split(",");
	for(var i=0; i<privacies.length; i++) {
		$("#Checkbox_" + privacies[i]).prop("checked", true);
	}
}

function refreshTable() {
	delegationId = "";
	delegations = [];
	clearForm();
	$("#delegationsTable tbody").empty();
	getAllDelegations();
}

function deleteDelegation(index) {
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
			$('.ibox-content').addClass('sk-loading');
			delegationId = delegations[index].Id;
			$.ajax({
				url: 'HomePageServlet?C=StopDelegation&token=' + $("TokenHidden").val() + '&delegationId=' + delegationId + '&delegateTo=' + delegations[index].ToContact.FullNameAr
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

function gregorianHijriConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);
	var delta = 0;

	var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("ummalqura").fromJD(JD);

	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function hijriGregorianConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);

	var JD = $.calendars.instance("ummalqura").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("gregorian").fromJD(JD);
	
	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}