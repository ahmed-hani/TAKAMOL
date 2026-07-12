var Store = [];
var SelectedIndex;
var SelectedContactName = "";
var delegationTable;
$(document).ready(function () {
    //InitializeDatePickers();
    $("#FromDateInputDelegtion").attr("placeholder", resources_FromRegisterDate);
    $("#ToDateInputDelegtion").attr("placeholder", resources_ToRegisterDate);
    FillForm();
    FillPrivacyStates();
    BuildDelegationGrid();
    //BuildGrid();
    //ResizeDelegationGrid();
});

function FillPrivacyStates() {
    var privacyInput = [];
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrivacyList'
    }).then(function (data) {
        //var htmlPrivacy = "<option value='0'>" + resources_NoPrivacy + "</option>";
        for (var iPrivacy = 0; iPrivacy < data.length ; iPrivacy++) {
            var privacy = data[iPrivacy].Text;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                privacy = data[iPrivacy].TextAr;
            }
            var obj = { value: data[iPrivacy].Value, text: privacy };
            privacyInput.push(obj);
        }
        privacyInput.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
        $('#privacyInput').scombobox({
            data: privacyInput,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });

    }).fail(function (fail) {
        GetHomeParentWindow(window).HideMask();
        Alert(resources_CallFailed);
    });

}

function DestroyGrid() {

    if ($('#DataTableDelegation tbody tr').length > 0) {
        delegationTable.destroy();
        $('#DataTableDelegation').empty();
    }
}

function BuildDelegationGrid() {
    Store = [];
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DelegationList?token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        Store = [];
        DestroyGrid();
        var columns = new Array();
        columns = GetDelegationColumns();
        var i = 0;

        delegationTable = $("#DataTableDelegation").DataTable({
            dom: 'C<"clear">RZlfrtip',
            data: data,
            columns: columns,
            scrollX: true,
            scrollCollapse: false,
            //scrollY: "300px",
            bAutoWidth: false,
            deferRender: true,
            bLengthChange: false,
            searching: false,
            pageLength: 20,
            searching: false,
            responsive: true,
            columnDefs: [
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    'targets': 0,
                    'orderable': false,
                    "searchable": false,
                    'sortable': false,
                    'render': function (data, type, row, meta) {
                        if (calendarLanguage == 'ar') {
                            return data.FullNameAr;
                        } else {
                            return data.FullName;
                        }
                    }
                },
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    'targets': [1, 2],
                    'orderable': false,
                    'sortable': false,
                    'render': function (data, type, row, meta) {
                        return dateRenderers(data);
                    }
                },
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    'targets': 4,
                    'orderable': false,
                    "searchable": false,
                    'sortable': false,
                    'render': function (data, type, row, meta) {
                        var privacy = '';
                        for (var i = 0; i < data.length; i++) {

                            if (calendarLanguage == 'ar') {
                                privacy += data[i].TextAr + ",";
                            } else {
                                privacy += data[i].Text + ",";
                            }
                        }

                        return privacy.substring(0, privacy.length - 1);
                    }
                },
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    'targets': 5,
                    'orderable': false,
                    "searchable": false,
                    "visible": false,
                    'render': function (data, type, row, meta) {
                        return data;
                    }
                },
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    'targets': 6,
                    'orderable': false,
                    "searchable": false,
                    'sortable': false,
                    'render': function (data, type, row, meta) {
                        return (data ? resources_Yes : resources_No);
                    }
                },
                {
                    "autoWidth": false,
                    "bAutoWidth": false,
                    'targets': 7,
                    'orderable': false,
                    "searchable": false,
                    'render': function (data, type, row, meta) {
                        var contact = '';
                        var gctId = '';
                        if (calendarLanguage == 'ar') {
                            contact = row.ToContact.FullNameAr;
                        } else {
                            contact = row.ToContact.FullName;
                        }
                        if (row.ToContact != null) {
                            gctId = row.ToContact.GctId;
                        } else {
                            gctId = '';
                        }
                        var fromDate = new Date(row.FromDate.match(/\d+/)[0] * 1);
                        var toDate = new Date(row.ToDate.match(/\d+/)[0] * 1);
                        i++;
                        return "<a href=\"#\" class='aEdit' id='aClick' onclick=\"ConfirmationEdit(" + meta.row + ");\"><img src='Styles/" + imagePath + "/Resources/Images/EditPin2.png' class='edit' id='btnEdit_" + row.Id + "_" + i + "'/> </a><a href=\"#\" onclick=\"Delete(" + row.Id + ");\"><img src='Styles/" + imagePath + "/Resources/Images/CloseGreySmall.png' class='delete' id='btnDelete_" + row.Id + "_" + i + "'/></a>";
                    }
                }
            ]

        });
    }).fail(function (fail) {
        GetHomeParentWindow(window).HideMask();
        Alert(resources_CallFailed);
    });
}

function GetDelegationColumns() {
    var cols = new Array();

    cols.push({
        "title": resources_DelegateTo,
        "data": "ToContact"
    });

    cols.push({
        "title": resources_FromDate,
        "data": "FromDate"
    });

    cols.push({
        "title": resources_ToDate,
        "data": "ToDate"
    });

    cols.push({
        "title": resources_CanSign,
        "data": 'CanSign'
    });

    cols.push({
        "title": resources_RequiredPrivacy,
        "data": 'RequiredPrivacy'
    });

    cols.push({
        "title": '',
        "data": 'ToContact.GctId'
    });

    cols.push({
        "title": resources_ShowOldDocuments,
        "data": 'ShowOldDocuments'
    });

    cols.push({
        "title": '',
        "data": ''
    });

    return cols;
}

function dateRenderers(value) {
    var retVal = "";
    if (value != null && value != "") {
        retVal = ""; //"<span class='Hidden'>" + value + "</span>";
        var dateSeparator = '/';
        var timeSeparator = ":";
        var date;
        if (value.split("-").length == 3) {
            date = new Date(value.replace(/-/g, "/"));
        } else {
            date = new Date(value.match(/\d+/)[0] * 1);
        }
        var gregorianDueDate = convertDates('gregorian', calendarType, date.getFullYear(), date.getMonth() + 1, date.getDate());
        var day = parseInt(gregorianDueDate.split('/')[0]); //date.getDate();
        day = (day < 10 ? '0' : '') + day;
        retVal += day + dateSeparator;
        var month = parseInt(gregorianDueDate.split('/')[1]); //(date.getMonth() + 1);
        month = (month < 10 ? '0' : '') + month;
        retVal += month + dateSeparator;
        retVal += parseInt(gregorianDueDate.split('/')[2]);//date.getFullYear();
    }
    return retVal;
}

function FillForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetStructureContacts?structureGctId=' + document.getElementById("StructureGcIdHidden").value
    }).then(function (data) {
        var dataSetSendingEntity = [];
        for (var i = 0; i < data.length ; i++) {
            var name = data[i].FullName;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                name = data[i].FullNameAr;
            }
            if (data[i].GctId.toString() != document.getElementById("ContactGcIdHidden").value) {
                var obj = { value: name, data: data[i].GctId.toString() };
                dataSetSendingEntity.push(obj);
            }
        }
        dataSetSendingEntity.sort(function (a, b) {
            return ((a.value).trim()).localeCompare((b.value).trim());
        });
        $('#ContactsInput').autocomplete({
            lookup: dataSetSendingEntity,
            //maxHeight: $('#ContactsInput').closest('form')[0].clientHeight - $('#ContactsInput').offset().top - $('#ContactsInput')[0].clientHeight - 10,
            onSelect: function (suggestion) {
                $('#ContactsHidden').val(suggestion.data);
                SelectedContactName = suggestion.value;
            }
        });

    }).fail(function (fail) {
        GetHomeParentWindow(window).HideMask();
        Alert(resources_CallFailed);
    });
}

function SaveDelegation() {

    if ($('#ContactsInput').val() != '' && $('#FromDateInputDelegtion').val() != '' && $('#ToDateInputDelegtion').val() != '') {
        if ($('#ContactsHidden').val() != '' && SelectedContactName == $('#ContactsInput').val()) {
            try {
                var gregorianFromDate = convertDates(calendarType, 'gregorian', $("#FromDateInputDelegtion").val().split("/")[2], $("#FromDateInputDelegtion").val().split("/")[1], $("#FromDateInputDelegtion").val().split("/")[0]);//new Date($("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1] - 1, $("#FromDateField").val().split("/")[0]);
                var fromDate = new Date(gregorianFromDate.split("/")[2], gregorianFromDate.split("/")[1] * 1 - 1, gregorianFromDate.split("/")[0]);
                fromDate.setDate(fromDate.getDate() + 1);
                var fromDateCompare = fromDate;
                fromDate = fromDate.toMSJSON();

                var gregorianToDate = convertDates(calendarType, 'gregorian', $("#ToDateInputDelegtion").val().split("/")[2], $("#ToDateInputDelegtion").val().split("/")[1], $("#ToDateInputDelegtion").val().split("/")[0]);
                var toDate = new Date(gregorianToDate.split("/")[2], gregorianToDate.split("/")[1] * 1 - 1, gregorianToDate.split("/")[0]);
                toDate.setDate(toDate.getDate() + 1);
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
            data.toContactGctId = $('#ContactsHidden').val();
            data.fromDate = fromDate;
            data.toDate = toDate;
            data.canSign = $("#chkCanSign").is(":checked");
            data.showOldDocuments = $("#showOldDoc").is(":checked");
            data.requiredPrivacy = $('#privacyInput').scombobox('val').join();
            if ($('#DelegationIdHidden').val() != '') {
                data.delegationId = $('#DelegationIdHidden').val();
                postedData = JSON.stringify(data);
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'EditDelegation',
                    type: 'POST',
                    data: postedData,
                    contentType: "application/json; charset=utf-8",
                    dataType: "json"
                }).then(function (editResult) {
                    if (editResult.EditDelegationResult == true) {
                        //window.location = window.location;
                        BuildDelegationGrid();
                        ClearDelegationForm();
                    } else {
                        Alert(resources_DelegationOverlaps);
                    }
                }).fail(function (fail) {
                    GetHomeParentWindow(window).HideMask();
                    Alert(resources_CallFailed);
                });

            } else {

                postedData = JSON.stringify(data);
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'CallDelegation',
                    type: 'POST',
                    data: postedData,
                    contentType: "application/json; charset=utf-8",
                    dataType: "json"
                }).then(function (addResult) {
                    if (addResult.CallDelegationResult != 0) {
                        //window.location = window.location;
                        BuildDelegationGrid();
                        ClearDelegationForm();
                    } else {
                        Alert(resources_DelegationOverlaps);
                    }

                }).fail(function (fail) {
                    GetHomeParentWindow(window).HideMask();
                    Alert(resources_CallFailed);
                });
            }
        } else {
            Alert(resources_WrongUser);
        }
    } else {
        Alert(resources_FillMandatoryFields);
    }

}

function Delete(Id) {
    //var selectedRow = Store[index];
    window.parent.ShowConfirmation(resources_StopDelegation, resources_StopDelegationConfirmation, function () {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'StopDelegation?token=' + document.getElementById("TokenHidden").value + '&delegationId=' + Id
        }).then(function (data) {
            //window.location = window.location;
            BuildDelegationGrid();
            ClearDelegationForm();
        }).fail(function (fail) {
            Alert(resources_CallFailed);
        });
    }, null, true);
}

function ConfirmationEdit(index) {
    if ($('#aClick').hasClass('test')) return;
    window.parent.ShowConfirmation(resources_EditDelegation, resources_EditDelegationConfirmation, function () {
        ClearDelegationForm();

        $('.edit').attr("disabled", true);
        $('#aClick').attr("class", "aEdit test");

        var selectedRow = delegationTable.rows(index).data()[0];//Store[index];
        if (calendarLanguage == 'ar') {
            SelectedContactName = selectedRow.ToContact.FullNameAr;
            $('#ContactsInput').val(selectedRow.ToContact.FullNameAr);

        } else {
            SelectedContactName = selectedRow.ToContact.FullName;
            $('#ContactsInput').val(selectedRow.ToContact.FullName);

        }
        $('#ContactsHidden').val(selectedRow.ToContact.GctId);
        var fromdate = dateRenderers(selectedRow.FromDate).split('/');
        var fromDate = new Date(fromdate[2] + "/" + fromdate[1] + "/" + fromdate[0]);//.split('/')[0] + '/' + selectedRow.FromDate.split('/')[1] + '/' + selectedRow.FromDate.split('/')[2];
        var todateN = dateRenderers(selectedRow.ToDate).split('/');
        var todate = new Date(todateN[2] + "/" + todateN[1] + "/" + todateN[0]);//.split('/')[0] + '/' + selectedRow.ToDate.split('/')[1] + '/' + selectedRow.ToDate.split('/')[2];

        $('#FromDateInputDelegtion').val(convertDates('gregorian', calendarType, fromDate.getFullYear(), fromDate.getMonth() + 1, fromDate.getDate()));
        $('#ToDateInputDelegtion').val(convertDates('gregorian', calendarType, todate.getFullYear(), todate.getMonth() + 1, todate.getDate()));
        $('#DelegationIdHidden').val(selectedRow.Id);
        $("#chkCanSign").prop("checked", selectedRow.CanSign);
        var reqPrivacyText = '';
        for (var iprivacy = 0; iprivacy < selectedRow.RequiredPrivacy.length; iprivacy++) {
            reqPrivacyText += selectedRow.RequiredPrivacy[iprivacy].Value + ",";
        }
        var reqPrivacy = [];
        reqPrivacy = reqPrivacyText.split(",").filter(function (e) { return e }).map(Number);
        $('#privacyInput').scombobox('val', reqPrivacy);
    }, null, true);
}

function SelectFromAddressBook() {
    OpenAddressBook(resources_DelegationAddressBook, true, false, false, true, 'ContactsInput', 'ContactsHidden', 'ContactsHiddenName', '');
}

function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) {
    if (typeof isCarbon == "undefined") {
        isCarbon = false;
    }
    sessionStorage.removeItem("TreeDataSource");
    var url = 'Templates/AddressbookTree.aspx?FrameName=' + window.name + '&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + "&isDelegation=1&structureGctId=" + document.getElementById("StructureGcIdHidden").value;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, title, false, false);
}