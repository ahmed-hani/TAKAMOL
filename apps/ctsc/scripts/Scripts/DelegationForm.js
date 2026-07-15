﻿﻿var Store = [];
﻿﻿var MyStore = [];
var SelectedIndex;
var SelectedContactName = "";
$(document).ready(function () {
    InitializeDatePicker(calendarType, calendarLanguage, 1);
    FillForm();
    FillPrivacyStates();
     BuildGrid();
    MyBuildGrid();
    ResizeDelegationGrid();
    $('#form1').show();
});
function FillPrivacyStates() {

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrivacyList'
    }).then(function (data) {
        //var privacies = [];
        //privacies.push({ id: '0', text: " ", selected: false });
        for (var iPrivacy = 0; iPrivacy < data.length ; iPrivacy++) {
            var privacy = data[iPrivacy].Text;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                privacy = data[iPrivacy].TextAr;
            }

            var liElement = document.createElement("li");
            var checkBoxElement = document.createElement("input");
            $(checkBoxElement).attr("type", "checkbox");
            $(checkBoxElement).attr("id", data[iPrivacy].Value);
            $(checkBoxElement).addClass("checkboxAutoHeight");
            var spanElement = document.createElement("span");
            $(spanElement).html(privacy);
            $(spanElement).addClass("GreenFont");
            $(liElement).append($(checkBoxElement));
            $(liElement).append($(spanElement));
            $("#privacyInput").append($(liElement));

            //privacies.push({ id: data[iPrivacy].Value, text: privacy });
        };
        //$('#privacyInput').select2({
        //    data: privacies
        //});

    }).fail(function () {
        Alert(resources_CallFailed);
    });

}

function BuildGrid() {
	debugger;
    Store = [];
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DelegationList&token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
    	debugger;
        if (data.length > 0) {
            $('#DelegationSearchResults').show();
            
            var html = '';
            html += "<thead><tr class='Header'>";
            //html += "<th > </th>";
            html += "<th >" + resources_DelegateTo + "</th>";
            html += "<th>" + resources_FromDate + "</th>";
            html += "<th>" + resources_ToDate + "</th>";

            html += "<th>" + resources_RequiredPrivacy + "</th>";
            html += "<th>" + resources_CanSign + "</th>";
            html += "<th>" + resources_Draft + "</th>";
            html += "<th>" + resources_New + "</th>";
            html += "<th>" + resources_Sent + "</th>";
            html += "<th>" + resources_FollowUp + "</th>";
            html += "<th class='Hidden' >ID</th>";
            html += "<th > </th>";
            html += "</tr></thead><tbody>";

            for (var i = 0; i < data.length; i++) {
                html += "<tr class='body' id='trbody_" + i + "'>";
                var gctId;
                if (data[i].ToContact != null) {
                    gctId = data[i].ToContact.GctId;
                } else {
                    gctId = '';
                }

            var fromDate = new Date(data[i].FromDate.replace(/-/g, "/"));
            var toDate = new Date(data[i].ToDate.replace(/-/g, "/"));


                var contact = data[i].ToContact.FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    contact = data[i].ToContact.FullNameAr;
                }

            var reqPrivacyText = "";
            if (data[i].RequiredPrivacy.length > 0) {
                for (var iprivacy = 0; iprivacy < data[i].RequiredPrivacy.length; iprivacy++) {
                    //reqPrivacyText += data[i].RequiredPrivacy[iprivacy].Text + ",";
                    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                            reqPrivacyText += data[i].RequiredPrivacy[iprivacy].TextAr + ",";
                    } else {
                        reqPrivacyText += data[i].RequiredPrivacy[iprivacy].Text + ",";
                    }
                }
            }
            Store.push({
                Id: data[i].Id,
                ToContactName: contact,
                ToContactGctID: gctId,
                FromDate: fromDate,
                ToDate: toDate,
                CanSign: data[i].CanSign,
                RequiredPrivacy: data[i].RequiredPrivacyStr,
                draftsEnabled: data[i].DraftEnabled,
                inboxEnabled: data[i].InboxEnabled,
                sentEnabled: data[i].SentEnabled,
                followUpEnabled: data[i].FollowUpEnabled
            });
            
            //html += "<td > <input type='checkbox' id='cho_" + i + "'/></td>";
            html += "<td class='body'>" + contact + '</td>';
            html += "<td class='body'>" + convertDates('gregorian', calendarType, fromDate.getFullYear(), fromDate.getMonth() + 1, fromDate.getDate()) + '</td>';
            html += "<td class='body'>" + convertDates('gregorian', calendarType, toDate.getFullYear(), toDate.getMonth() + 1, toDate.getDate()) + '</td>';
            
            html += "<td class='body'>" + (data[i].RequiredPrivacy.length == 0 ? resources_NoPrivacy : reqPrivacyText) + '</td>';
            html += "<td class='body'>" + (data[i].CanSign ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].DraftEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].InboxEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].SentEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].FollowUpEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body Hidden'>" + data[i].Id + '</td>';
            //mfd - issue m183 ->
            var today = new Date();
			var dd = today.getDate();
			var mm = today.getMonth()+1;
			var yyyy = today.getFullYear();
			if(dd<10) {
				dd = '0'+dd
			} 
			if(mm<10) {
				mm = '0'+mm
			}
			debugger;
			 today = dd + '/' + mm + '/' + yyyy;
			 var startDate = convertDates('gregorian', calendarType, yyyy, mm, dd);
			var endDate = convertDates('gregorian', calendarType, toDate.getFullYear(), toDate.getMonth() + 1, toDate.getDate());
			var d1 = new Date(yyyy, mm, dd);
			var d2 = new Date(toDate.getFullYear(), toDate.getMonth() + 1, toDate.getDate());
			// mfd - issue m245
			//if(today<endDate){
			if(d1<=d2){
				html += "<td class='body'><i class='icon icon-editDelegation' id='btnEdit_" + data[i].Id + "_" + i + "'/> &nbsp;<i class='icon icon-deleteDelegation' id='btnDelete_" + data[i].Id + "_" + i + "'/></td>";
			}else{
				html += "<td class='body'></td>";
			}
			//html += "<td class='body'><i class='icon icon-editDelegation' id='btnEdit_" + data[i].Id + "_" + i + "'/> &nbsp;<i class='icon icon-deleteDelegation' id='btnDelete_" + data[i].Id + "_" + i + "'/></td>";
			//mfd - issue m183 <-
			// html += "<td class='body'><img src='apps/ctsc/images/Resources/Edit.svg' class='edit icon' id='btnEdit_" + data[i].Id + "_" + i + "'/></td><td><img src='apps/ctsc/images/Resources/Delete.svg' class='delete icon' id='btnDelete_" + data[i].Id + "_" + i + "'/></td>";
            html += '</tr>';
        }

        html += '</tbody>';

        $('#table').html(html);

        HideMask();

        $('#table').find('tr').click(function () {
            if (this.className != 'Header') {
                $('#table tbody tr').removeClass("active");
                $(this).addClass("active");


                    var id = this.id.split('_')[1];
                    SelectedIndex = id;
                    $('#table tbody tr td input[type="checkbox"]').each(function () {
                        if (this.id != 'cho_' + id) {
                            $(this).prop('checked', false);
                        } else {
                            $(this).prop('checked', true);
                        }
                    });

            }
        });

            $('.icon-editDelegation').click(function () {
                ConfirmationEdit(this.id.split('_')[2]);
            });

            $('.icon-deleteDelegation').click(function () {
                Delete(this.id.split('_')[2]);
            });

        } else {
            $('#DelegationSearchResults').hide();
            HideMask();
        }
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function MyBuildGrid() {
	debugger;
	var  UserID  ='';
    Store = [];
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'userdelegationlist&UserID='+UserID,
        cache: false
    }).then(function (data) {
    	debugger;
        if (data.length > 0) {
            $('#MyDelegationSearchResults').show();
          
            var html = '';
            html += "<thead><tr class='Header'>";
            //html += "<th > </th>";
            html += "<th >" + resources_DelegateFrom + "</th>";
            html += "<th>" + resources_FromDate + "</th>";
            html += "<th>" + resources_ToDate + "</th>";

            html += "<th>" + resources_RequiredPrivacy + "</th>";
            html += "<th>" + resources_CanSign + "</th>";
            html += "<th>" + resources_Draft + "</th>";
            html += "<th>" + resources_New + "</th>";
            html += "<th>" + resources_Sent + "</th>";
            html += "<th>" + resources_FollowUp + "</th>";
            html += "<th class='Hidden' >ID</th>";
            html += "<th > </th>";
            html += "</tr></thead><tbody>";

            for (var i = 0; i < data.length; i++) {
                html += "<tr class='body' id='trbody_" + i + "'>";
                var gctId;
                if (data[i].ToContact != null) {
                    gctId = data[i].FromContact.GctId;
                } else {
                    gctId = '';
                }

            var fromDate = new Date(data[i].FromDate.replace(/-/g, "/"));
            var toDate = new Date(data[i].ToDate.replace(/-/g, "/"));


                var contact = data[i].FromContact.FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    contact = data[i].FromContact.FullNameAr;
                }

            var reqPrivacyText = "";
            if (data[i].RequiredPrivacy.length > 0) {
                for (var iprivacy = 0; iprivacy < data[i].RequiredPrivacy.length; iprivacy++) {
                    //reqPrivacyText += data[i].RequiredPrivacy[iprivacy].Text + ",";
                    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                            reqPrivacyText += data[i].RequiredPrivacy[iprivacy].TextAr + ",";
                    } else {
                        reqPrivacyText += data[i].RequiredPrivacy[iprivacy].Text + ",";
                    }
                }
            }
            MyStore.push({
                Id: data[i].Id,
                FromContactName: contact,
                FromContactGctID: gctId,
                FromContactGctCode: data[i].FromContact.Code,
                FromDate: fromDate,
                ToDate: toDate,
                CanSign: data[i].CanSign,
                RequiredPrivacy: data[i].RequiredPrivacyStr,
                draftsEnabled: data[i].DraftEnabled,
                inboxEnabled: data[i].InboxEnabled,
                sentEnabled: data[i].SentEnabled,
                followUpEnabled: data[i].FollowUpEnabled
            });
            
            //html += "<td > <input type='checkbox' id='cho_" + i + "'/></td>";
            html += "<td class='body'>" + contact + '</td>';
            html += "<td class='body'>" + convertDates('gregorian', calendarType, fromDate.getFullYear(), fromDate.getMonth() + 1, fromDate.getDate()) + '</td>';
            html += "<td class='body'>" + convertDates('gregorian', calendarType, toDate.getFullYear(), toDate.getMonth() + 1, toDate.getDate()) + '</td>';
            
            html += "<td class='body'>" + (data[i].RequiredPrivacy.length == 0 ? resources_NoPrivacy : reqPrivacyText) + '</td>';
            html += "<td class='body'>" + (data[i].CanSign ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].DraftEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].InboxEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].SentEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body'>" + (data[i].FollowUpEnabled ? resources_Yes : resources_No) + '</td>';
            html += "<td class='body Hidden'>" + data[i].Id + '</td>';
            //mfd - issue m183 ->
            var today = new Date();
			var dd = today.getDate();
			var mm = today.getMonth()+1;
			var yyyy = today.getFullYear();
			if(dd<10) {
				dd = '0'+dd
			} 
			if(mm<10) {
				mm = '0'+mm
			}
			today = dd + '/' + mm + '/' + yyyy;
			var endDate = convertDates('gregorian', calendarType, toDate.getFullYear(), toDate.getMonth() + 1, toDate.getDate());
			// mfd - issue m245
			//if(today<endDate){
			if(today<=endDate){
				html += "<td class='body'><i class='icon icon-activeDelegation' id='MybtnEdit_" + data[i].Id + "_" + i + "'/> &nbsp;</td>";
			}else{
				html += "<td class='body'></td>";
			}
			//html += "<td class='body'><i class='icon icon-editDelegation' id='btnEdit_" + data[i].Id + "_" + i + "'/> &nbsp;<i class='icon icon-deleteDelegation' id='btnDelete_" + data[i].Id + "_" + i + "'/></td>";
			//mfd - issue m183 <-
			// html += "<td class='body'><img src='apps/ctsc/images/Resources/Edit.svg' class='edit icon' id='btnEdit_" + data[i].Id + "_" + i + "'/></td><td><img src='apps/ctsc/images/Resources/Delete.svg' class='delete icon' id='btnDelete_" + data[i].Id + "_" + i + "'/></td>";
            html += '</tr>';
        }

        html += '</tbody>';

        $('#MYtable').html(html);


        HideMask();

        $('#MYtable').find('tr').click(function () {
            if (this.className != 'Header') {
                $('#table tbody tr').removeClass("active");
                $(this).addClass("active");


                    var id = this.id.split('_')[1];
                    SelectedIndex = id;
                    $('#MYtable tbody tr td input[type="checkbox"]').each(function () {
                        if (this.id != 'cho_' + id) {
                            $(this).prop('checked', false);
                        } else {
                            $(this).prop('checked', true);
                        }
                    });

            }
        });

            $('.icon-activeDelegation').click(function () {
                ConfirmationEditMy(this.id.split('_')[2]);
            });

           

 
      

        } else {
            $('#MyDelegationSearchResults').hide();
            HideMask();
        }
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}
function FillForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetStructureContacts&structureGctId=' + document.getElementById("StructureGcIdHidden").value + '&fromWhere=delegationForm'
    }).then(function (data) {
        var dataSetSendingEntity = [];
        dataSetSendingEntity.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < data.length ; i++) {
            var name = data[i].FullName;// + " (" + data[i].Position + ")";
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                name = data[i].FullNameAr;// + " (" + data[i].PositionAr + ')';
            }
            if (data[i].GctId.toString() != document.getElementById("ContactGcIdHidden").value) {
                var obj = { text: name, id: data[i].GctId.toString() };
                dataSetSendingEntity.push(obj);
            }
        }
        dataSetSendingEntity.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
debugger;
        $('#ContactsInput').select2({
            data: dataSetSendingEntity
        });
        $('#ContactsInput').on('change', function (e) {
            SelectedContactName = $(this).select2('data')[0]['text'];
            //FillDueDate();

        }).trigger("change");


    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function LoadStructuresCombo(userId)
{
	var departments = [];
	if(userId != null && userId != "")
	{
	   $.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'DepartmentsDelegationList&delegateToId='+userId
	    }).then(function (data) {
	        var departments = [];
	        for (var iDepartment = 0; iDepartment < data.length ; iDepartment++) {
	            var department = data[iDepartment].Text;
	            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
	            	department = data[iDepartment].TextAr;
	            }
	            departments.push({ id: data[iDepartment].Value, text: department });
	        };
	        $('#delegateToDepartmentInput').select2({
	            data: departments
	        }); 
	    }).fail(function () {
	        Alert(resources_CallFailed);
	    });
	}
	else
	{
		 $('#delegateToDepartmentInput').select2({
	            data: departments
	        }); 
	}
}

function Save() {
    if ($('#ContactsInput').select2().val() != '' && $('#ContactsInput').select2().val() != '0' && $('#FromDateField').val() != '' && $('#ToDateField').val() != '') {
        if ($('#ContactsInput').select2().val() != '' && SelectedContactName == $('#ContactsInput').select2('data')[0]['text']) {

            var draftNode = $("#chkDrafts").is(":checked");
            var newNode = $("#chkInbox").is(":checked");
            var sentNode = $("#chkSent").is(":checked");
            var followupNode = $("#chkFollowup").is(":checked");
             //commented due to the Bug --2016-12-28_17-01-07-- JMS
        /*    if ($("#chkDrafts").is(":checked") === false && $("#chkInbox").is(":checked") === false && $("#chkSent").is(":checked") === false && $("#chkFollowup").is(":checked") === false) {
                //Alert(resources_AtLeastInbox);
                //return false;
                draftNode = true;
                newNode = true;
                sentNode = true;
                followupNode = true;

             }*/
        	try {
                var gregorianFromDate = convertDates(calendarType, 'gregorian', $("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1], $("#FromDateField").val().split("/")[0]);//new Date($("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1] - 1, $("#FromDateField").val().split("/")[0]);
                var fromDate = new Date(gregorianFromDate.split("/")[2], gregorianFromDate.split("/")[1] * 1 - 1, gregorianFromDate.split("/")[0]);
                fromDate.setDate(fromDate.getDate() /*+ 1*/);
                var fromDateCompare = fromDate;
                fromDate = fromDate.toMSJSON();

            //var toDate = new Date($("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1] - 1, $("#ToDateField").val().split("/")[0]);

                var gregorianToDate = convertDates(calendarType, 'gregorian', $("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1], $("#ToDateField").val().split("/")[0]);
                var toDate = new Date(gregorianToDate.split("/")[2], gregorianToDate.split("/")[1] * 1 - 1, gregorianToDate.split("/")[0]);
                toDate.setDate(toDate.getDate() /*+ 1*/);
                var toDateCompare = toDate;
                toDate = toDate.toMSJSON();

                if (fromDateCompare >= toDateCompare) {
                    Alert(resources_FromDateLessThanToDate);
                    return false;
                }
            } catch (e) {
                Alert(resources_InvalidDateFormat);
                return false;
            }

            var postedData;
            var data = {};
            data.token = document.getElementById("TokenHidden").value;
            data.delegationId = $('#DelegationIdHidden').val();
            data.toContactGctId = $('#ContactsInput').select2().val();
       // data.toDepartmentId =  $('#delegateToDepartmentInput').select2().val() == null? $('#delegateToDepartmentInput').select2().val():$('#delegateToDepartmentInput').select2().val().join();
            data.fromDate = fromDate;
            data.toDate = toDate;
            data.canSign = $("#chkCanSign").is(":checked");
            data.draftEnabled = draftNode;
            data.inboxEnabled = newNode;
            data.sentEnabled = sentNode;
            data.followUpEnabled = followupNode;
        //data.requiredPrivacy = $('#privacyInput').select2().val() == null? $('#privacyInput').select2().val(): $('#privacyInput').select2().val().join();
            var joinedIds = [];
            $("#privacyInput > li > input").each(function () {
                if ($(this).is(":checked")) {
                    joinedIds.push($(this).attr("id"));
                }
            });
            data.requiredPrivacy = joinedIds.join();
        if ($('#DelegationIdHidden').val() != '') {
            data.delegationId = $('#DelegationIdHidden').val();
            postedData = JSON.stringify(data);
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'EditDelegation',
                type: 'POST',
                data: JSON.parse(postedData),
//                contentType: "application/json; charset=utf-8",
                dataType: "json",
                processData: true,
            }).then(function (editResult) {
                if (editResult.EditDelegationResult == true) {
                    window.location = window.location;
                } else {
                    Alert(resources_DelegationOverlaps);
                }
            }).fail(function (x) {
                Alert(resources_CallFailed);
            });

            } else {
                postedData = JSON.stringify(data);
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'CallDelegation',
                    type: 'POST',
                    data: JSON.parse(postedData),
//                    contentType: "application/json; charset=utf-8",
                    dataType: "json"
                }).then(function (addResult) {
                    if (addResult.CallDelegationResult != 0) {
                        window.location = window.location;
                    } else {
                        Alert(resources_DelegationOverlaps);
                    }

                }).fail(function (xhr) {
                    Alert(resources_CallFailed);
                });
            }
        } else {
            Alert(resources_WrongUser);
        }
    } else {
        Alert(resources_AllFieldsAreRequired);
    }
}

function Delete(index) {
	debugger;
    var selectedRow = Store[index];
    window.parent.ShowConfirmation(resources_StopDelegation, resources_StopDelegationConfirmation + selectedRow.ToContactName + '" ?', function () {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'StopDelegation&token=' + document.getElementById("TokenHidden").value + '&delegationId=' + selectedRow.Id + '&delegateTo=' + selectedRow.ToContactName
        }).then(function (data) {
            window.location = window.location;
        });
    }, null, true);
}

function ConfirmationEdit(index) {
	debugger;
	var selectedRow = Store[index];
	 window.parent.ShowConfirmation(resources_EditDelegation, resources_EditDelegationConfirmation, function () {
        $('icon-editDelegation').prop("disabled", true);
        SelectedContactName = selectedRow.ToContactName;
        $('#ContactsInput').select2().val(selectedRow.ToContactGctID).trigger("change");
        var fromDate = selectedRow.FromDate;//.split('/')[0] + '/' + selectedRow.FromDate.split('/')[1] + '/' + selectedRow.FromDate.split('/')[2];
        var todate = selectedRow.ToDate;//.split('/')[0] + '/' + selectedRow.ToDate.split('/')[1] + '/' + selectedRow.ToDate.split('/')[2];

        $('#FromDateField').val(convertDates('gregorian', calendarType, fromDate.getFullYear(), fromDate.getMonth() + 1, fromDate.getDate()));
        $('#ToDateField').val(convertDates('gregorian', calendarType, todate.getFullYear(), todate.getMonth() + 1, todate.getDate()));
        $('#DelegationIdHidden').val(selectedRow.Id);
        $("#chkCanSign").prop("checked", selectedRow.CanSign);
        $("#chkDrafts").prop("checked", selectedRow.draftsEnabled);
        $("#chkInbox").prop("checked", selectedRow.inboxEnabled);
        $("#chkSent").prop("checked", selectedRow.sentEnabled);
        $("#chkFollowup").prop("checked", selectedRow.followUpEnabled);
        var reqPrivacy = selectedRow.RequiredPrivacy.split(",");
        //$('#privacyInput').select2().val(reqPrivacy).trigger("change");

        for (var i = 0; i < reqPrivacy.length ; i++) {
            $("#" + reqPrivacy[i]).prop("checked", true);
        }
    }, null, true);
}
 

function ConfirmationEditMy(index) {
	debugger;
	var selectedRow = MyStore[index];
	 window.parent.ShowConfirmation(resources_EditDelegation, resources_ِActiveConfirmation+' '+ selectedRow.FromContactName, function () { 

	        $.ajax({
	            url: document.getElementById("ActionsUrlHidden").value + 'setdelegation&token=' + document.getElementById("TokenHidden").value + '&delegationId=' + selectedRow.Id + '&delegateTo=' + selectedRow.ToContactName+ '&delegateFrom=' + selectedRow.FromContactGctCode
	        }).then(function (data) {
	        	window.parent.location.reload();
	        });
	    
	 }, null, true);
}

function Delete(index) {
    var selectedRow = Store[index];
    window.parent.ShowConfirmation(resources_StopDelegation, resources_StopDelegationConfirmation + selectedRow.ToContactName + '" ?', function () {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'StopDelegation&token=' + document.getElementById("TokenHidden").value + '&delegationId=' + selectedRow.Id + '&delegateTo=' + selectedRow.ToContactName
        }).then(function (data) {
            window.location.reload();
        });
    }, null, true);
}

function ConfirmationEdit(index) {
	debugger;
	var selectedRow = Store[index];
	 window.parent.ShowConfirmation(resources_EditDelegation, resources_EditDelegationConfirmation, function () {
        $('icon-editDelegation').prop("disabled", true);
        SelectedContactName = selectedRow.ToContactName;
        $('#ContactsInput').select2().val(selectedRow.ToContactGctID).trigger("change");
        var fromDate = selectedRow.FromDate;//.split('/')[0] + '/' + selectedRow.FromDate.split('/')[1] + '/' + selectedRow.FromDate.split('/')[2];
        var todate = selectedRow.ToDate;//.split('/')[0] + '/' + selectedRow.ToDate.split('/')[1] + '/' + selectedRow.ToDate.split('/')[2];

        $('#FromDateField').val(convertDates('gregorian', calendarType, fromDate.getFullYear(), fromDate.getMonth() + 1, fromDate.getDate()));
        $('#ToDateField').val(convertDates('gregorian', calendarType, todate.getFullYear(), todate.getMonth() + 1, todate.getDate()));
        $('#DelegationIdHidden').val(selectedRow.Id);
        $("#chkCanSign").prop("checked", selectedRow.CanSign);
        $("#chkDrafts").prop("checked", selectedRow.draftsEnabled);
        $("#chkInbox").prop("checked", selectedRow.inboxEnabled);
        $("#chkSent").prop("checked", selectedRow.sentEnabled);
        $("#chkFollowup").prop("checked", selectedRow.followUpEnabled);
        var reqPrivacy = selectedRow.RequiredPrivacy.split(",");
        //$('#privacyInput').select2().val(reqPrivacy).trigger("change");

        for (var i = 0; i < reqPrivacy.length ; i++) {
            $("#" + reqPrivacy[i]).prop("checked", true);
        }
    }, null, true);
}
var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $("#DelegationForm").slideDown("medium", function () {
            $("#ResultsIcon").removeClass("icon-minimizeSearch");
            $("#ResultsIcon").addClass("icon-maximizeSearch");
            ResizeDelegationGrid();
        });
        isOpened = false;
    } else {
        $("#DelegationForm").slideUp("medium", function () {
            $("#ResultsIcon").removeClass("icon-maximizeSearch");
            $("#ResultsIcon").addClass("icon-minimizeSearch");
            ResizeDelegationGrid();
        });
        isOpened = true;
    }
}

function ResizeDelegationGrid() {
    var calculatedHeight = document.getElementById('FullDelegationForm').clientHeight - document.getElementById('DelegationForm').clientHeight;
    $("#DelegationSearchResults").css("height", calculatedHeight);
}

function SelectFromAddressBook() {
	  OpenAddressBook(resources_DelegationAddressBook, true, false, false, true, 'ContactsInput', 'ContactsHidden', 'ContactsHiddenName', '');
}

function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) {
    if (typeof isCarbon == "undefined") {
        isCarbon = false;
    }
  /*  var url = showPage+ 'Templates/Capture.html&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=' + document.getElementById("FileIdHidden").value;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_AttachDocument, false, false);
    */
    var url = showPage+ 'Templates/AddressbookTree.html&UseFM=yes&FrameName=' + window.name + '&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + "&isDelegation=1&structureGctId=" + document.getElementById("StructureGcIdHidden").value+"&eval=LoadStructuresCombo()";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, title, false, false);
}
 
