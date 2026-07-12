var Store = [];
var SelectedIndex;
var selectedInexes = [];

$(document).ready(function () {
    $('#PageNumber').change(function () {
        Search();
    });
    BuildGridHeader();

    $('#SearchInput').keypress(function (e) {
        var key = e.which;
        if (key == 13)  // the enter key code
        {
            Search();
            return false;
        }
    });

    setTimeout(function () { $("#SearchInput").focus(); }, 300);
});

function BuildGridHeader() {
    var html = '';
    html += "<thead><tr class='Header'>";
    /**/
    html += "<th><input type='checkbox' id='LinkedMailMultiSelectCheckbox' /></th>";

    html += "<th style='width:120px;'>" + resources_ReferenceNumber + "</th>";
    html += "<th>" + resources_Subject + "</th>";
    html += "<th style='width:120px;'>" + resources_SendingEntity + "</th>";
    html += "<th style='width:120px;'>" + resources_ReceivingEntity + "</th>";
    html += "<th>" + resources_From + "</th>";
    html += "<th>" + resources_To + "</th>";
    html += "<th>" + resources_Priority + "</th>";
    html += "<th>" + resources_Date + "</th>";
    html += "<th>" + resources_Category + "</th>";

    html += "<th class='hidden'>Id</th>";
    html += "</tr></thead><tbody>";
    html += '</tbody>';
    $('#table').html(html);
}

function CheckIfDocExistInStore(docId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].DocumentId == docId) {
            return true;
        }
    }
    return false;
}

function Search() {
    if (document.getElementById("SearchInput").value != '') {
        window.parent.ShowMask();
        SelectedIndex = null;
        Store = [];
        var url = document.getElementById("ActionsUrlHidden").value + 'LinkedMailSearchVIP';
        var data = JSON.stringify({
            token: $("#TokenHidden").val(),
            documentId: getQuerystring('DocumentId', ''),
            filter: $("#SearchInput").val(),
            recordNumber: 0,
            pageSize: 501
        });

        CallWebMethod(url, data, function (data) {
            if (data.LinkedMailSearchVIPResult == null || data.LinkedMailSearchVIPResult.length == 0) {
                BuildGridHeader();
                //Alert(resources_NoRecordsFound);
            }
            else {
                $('#PageSizeLabel').show();
                $('#PageNumber').show();
                Store = [];
                var html = '';
                var count = 0;
                html += "<thead><tr class='Header'>";
                /**/
                html += "<th ><input type='checkbox' id='LinkedMailMultiSelectCheckbox' onclick='CheckAllCtrl(this);' /></th>";
                /**/
                html += "<th style='width:120px;'>" + resources_ReferenceNumber + "</th>";
                html += "<th>" + resources_Subject + "</th>";
                html += "<th style='width:120px;'>" + resources_SendingEntity + "</th>";
                html += "<th style='width:120px;'>" + resources_ReceivingEntity + "</th>";
                html += "<th>" + resources_From + "</th>";
                html += "<th>" + resources_To + "</th>";
                html += "<th>" + resources_Priority + "</th>";
                html += "<th>" + resources_Date + "</th>";
                html += "<th>" + resources_Category + "</th>";

                html += "<th class='hidden'>Id</th>";
                html += "</tr></thead><tbody>";
                var recordCount = $('#PageNumber').val();
                for (var i = 0; i < data.LinkedMailSearchVIPResult.length; i++) {
                    if (data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentId != getQuerystring('DocumentId', '')) {
                        if (!CheckIfDocExistInStore(data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentId)) {
                            var gctId;
                            if (data.LinkedMailSearchVIPResult[i].TransferReceivedByUser != null) {
                                gctId = data.LinkedMailSearchVIPResult[i].TransferReceivedByUser.GctId;
                            } else {
                                gctId = '';
                            }

                            var date = '';
                            if (data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentDate != null) {
                                var tmpDate = new Date(data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentDate.match(/\d+/)[0] * 1);
                                date = convertDates('gregorian', calendarType, tmpDate.getFullYear(), tmpDate.getMonth() + 1, tmpDate.getDate());
                            }

                            Store.push({
                                ReferenceNumber: data.LinkedMailSearchVIPResult[i].BaseDocument.ReferenceNumber,
                                Subject: data.LinkedMailSearchVIPResult[i].BaseDocument.Subject,
                                StructureSenderName: data.LinkedMailSearchVIPResult[i].TransferSentByStructure.FullName,
                                StructureReceiverName: data.LinkedMailSearchVIPResult[i].TransferReceivedByStructure.FullName,
                                PurposeText: data.LinkedMailSearchVIPResult[i].Purpose.Text,
                                PriorityText: data.LinkedMailSearchVIPResult[i].BaseDocument.Priority.Text,
                                DocumentDate: date,
                                TransferId: data.LinkedMailSearchVIPResult[i].TransferId,
                                DocumentId: data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentId,
                                ReceivedByUser: gctId,
                                IsLocked: data.LinkedMailSearchVIPResult[i].IsLocked,
                                CategoryName: data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentCategory.Name,
                                PurposeValue: data.LinkedMailSearchVIPResult[i].Purpose.Value,
                                CategoryId: data.LinkedMailSearchVIPResult[i].BaseDocument.Category,
                                TransferredToContact: data.LinkedMailSearchVIPResult[i].TransferredToContact
                            });

                            var receipients = '';
                            for (var z = 0; z < data.LinkedMailSearchVIPResult[i].BaseDocument.Recipient.length; z++) {
                                if (receipients == '') {
                                    receipients = data.LinkedMailSearchVIPResult[i].BaseDocument.Recipient[z].FullName;
                                } else {
                                    receipients += ',' + data.LinkedMailSearchVIPResult[i].BaseDocument.Recipient[z].FullName;
                                }
                            }

                            if (i > recordCount) {
                                html += "<tr class='body hiddens' id='trbody_" + count + "'>";
                            } else {
                                html += "<tr class='body' id='trbody_" + count + "'>";
                            }

                            html += "<td class='chkGroup' > <input type='checkbox' class='SearchLinkedMailCheckbox' onchange='ValidateCheckboxes(this);' id='cho_" + count + "'/></td>";
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].BaseDocument.ReferenceNumber + '</td>';
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].BaseDocument.Subject + '</td>';
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].BaseDocument.Sender.FullName + '</td>';
                            html += "<td class='body'>" + receipients + '</td>';
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].TransferSentByStructure.FullName + "/" + data.LinkedMailSearchVIPResult[i].TransferSentByUser.FullName + '</td>';
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].TransferReceivedByStructure.FullName + ((data.LinkedMailSearchVIPResult[i].TransferReceivedByUser != null) ? "/" + data.LinkedMailSearchVIPResult[i].TransferReceivedByUser.FullName : "") + '</td>';
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].BaseDocument.Priority.Text + '</td>';
                            html += "<td class='body'>" + date + '</td>';
                            html += "<td class='body'>" + data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentCategory.Name + '</td>';
                            html += "<td class='body hidden'>" + data.LinkedMailSearchVIPResult[i].BaseDocument.DocumentId + '</td>';
                            html += '</tr>';

                            count++;
                        }
                    }
                }
                html += '</tbody>';

                $('#table').html(html);

                var htmlDiv = '';
                htmlDiv += "<i class='icon previouss' id='PreviousImage' title='" + resources_Previous + "'></i>" + resources_Page + "<select class='pagingSelects' id='PagingSelect'> ";

                var length = Store.length;
                var liCount;
                if (length % recordCount == 0) {
                    liCount = length / recordCount;
                } else {
                    var realCount = length / recordCount;
                    liCount = parseInt(realCount.toString().split(".")[0]) + 1;
                }
                var options = '';
                for (var j = 0; j < liCount; j++) {
                    var page = j + 1;
                    options += "<option value=" + page + ">" + page + "</option>";
                }

                htmlDiv += options + "</select>" + resources_Of + " " + liCount;
                htmlDiv += "<i class='icon nexts' id='NextImage' title='" + resources_Next + "'></i>";
                $('#footerDiv .Pagings').html(htmlDiv);
                $('#PreviousImage').click(function () {

                    var number = parseInt($('#PagingSelect').find(":selected").val());
                    if (number > 1 && number <= liCount) {
                        Paging(number - 1);
                        $('#PagingSelect').val(number - 1);
                    }

                });


                $('#NextImage').click(function () {
                    var number = parseInt($('#PagingSelect').find(":selected").val());
                    if (number < liCount && number >= 1) {
                        Paging(number + 1);
                        $('#PagingSelect').val(number + 1);
                    }

                });

                $('#PagingSelect').change(function () {
                    var number = parseInt($('#PagingSelect').find(":selected").val());
                    if (number <= liCount && number >= 1) {
                        Paging(number);
                    }

                });

                $('#table').find('tr').find('td').click(function () {
                    if ($(this).parent()[0].className != 'Header' && $(this).parent()[0].className != 'footer' && this.className != 'chkGroup') {
                        $('#table tbody tr').removeClass("active");
                        var id = $(this).parent()[0].id.split('_')[1];
                        $(this).parent().addClass("active");
                        selectedInexes = [id];
                        $(".SearchLinkedMailCheckbox").prop("checked", false);
                        $($(this).parent().find("input[type='checkbox']")).prop("checked", true);
                        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", true);
                    }
                });

                //$('#table').find('tr').dblclick(function () {
                //    if (this.className != 'Header' && this.className != 'footer') {
                //        var id = this.id.split('_')[1];
                //        var documentId = Store[id].DocumentId;
                //        var categoryId = Store[id].CategoryId;
                //        var transferId = Store[id].TransferId;

                //        var url = "DocumentMainPage.aspx?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=true";
                //        window.parent.OpenWindow('OpenCorrespondenceIframe', 'OpenCorrespondenceDiv', url, $(window.parent).width(), $(window.parent).height(), resources_LinkedMail, false, false);

                //    }
                //});
                /***************************************************************************************************/
                //$('#table tbody').on('click', function (e) {
                //    var totalchecked = $("input.SearchLinkedMailCheckbox:checked").length;
                //    var totalcheckbox = $("input.SearchLinkedMailCheckbox").length;
                //    if (totalcheckbox > totalchecked) {
                //        $("#LinkedMailMultiSelectCheckbox").prop("checked", false);
                //    }
                //    if (totalcheckbox == totalchecked) {
                //        $("#LinkedMailMultiSelectCheckbox").prop("checked", true);
                //    }
                //});
                /***************************************************************************************************/
            }
            window.parent.HideMask();

        }, function (error) {
            window.parent.HideMask();
            Alert(resources_CallFailed);
        });
    } else {
        Alert(resources_FillSearchCriteria);
    }
}

var clickedAdd = false;
function Add(event) {
    if (selectedInexes.length > 0) {
        if (!clickedAdd) {
            clickedAdd = true;
            event.preventDefault();
            $("#add_li").prop("disabled", true);
            window.parent.ShowMask();

            var url = document.getElementById("ActionsUrlHidden").value + 'AddLinkedMail';
            linkedDocIds = [];
            $.each(selectedInexes, function (index, value) {
                linkedDocIds.push(Store[parseInt(value)].DocumentId);
            });
            //var delegateUserId = 0;
            //if (getQuerystring('delegationGctId', '') != "") {
            //    delegateUserId = getQuerystring('delegationGctId');
            //}
            //if (document.getElementById("DelegatedUserHidden").value !== "") {
            //    delegateUserId = document.getElementById("DelegatedUserHidden").value;
            //}
            var data = JSON.stringify({
                token: $("#TokenHidden").val(),
                currentDocumentId: getQuerystring('DocumentId', ''),
                linkedDocumentIds: linkedDocIds,
                delegateUserGctId: ($('#DelegatedUserGtIdHidden').val() != "" ? $('#DelegatedUserGtIdHidden').val() : 0)
            });
            CallWebMethod(url, data, function (data) {
                window.parent.HideMask();
                window.parent.CloseDialog();
                //var frame = window.parent.document.getElementById('ifr_LinkedMailsTab');
                //frame.src = frame.src;
                //window.parent.frames['ifr_LinkedMailsTab'].location = window.parent.frames['ifr_LinkedMailsTab'].location;

            }, function (error) {
                Alert(resources_CallFailed);
            });

        }
    } else {
        Alert(resources_NoRowsSelected);
    }
}

function Paging(number) {
    var recordCount = $('#PageNumber').val();
    var pageNumber = number * recordCount;
    $('#table tbody tr').each(function () {
        $(this).hide();
    });
    for (var z = pageNumber - recordCount; z < pageNumber ; z++) {
        if ($('#trbody_' + z).length > 0) {
            $('#trbody_' + z).show();
        }
    }
}
/**/
function Clear() {
    $('#SearchInput').val('');
    selectedInexes = [];
    $('#table').html('');
    BuildGridHeader();
}

function ValidateCheckboxes(obj) {
    var allChecked = true;
    var allUnchecked = true;
    selectedInexes = [];
    $(".SearchLinkedMailCheckbox").each(function () {
        if (!$(this).is(":checked")) {
            $(this).parent().parent().removeClass("active");
            allChecked = false;
            $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", true);
        }
        if ($(this).is(":checked")) {
            $(this).parent().parent().addClass("active");
            allUnchecked = false;
            selectedInexes.push($(this).parent().parent()[0].id.split('_')[1]);
        }
    });
    if (allChecked) {
        $(".SearchLinkedMailCheckbox").addClass("active");
        $("#LinkedMailMultiSelectCheckbox").prop("checked", true);
        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", false);
    }
    if (allUnchecked) {
        $(".SearchLinkedMailCheckbox").removeClass("active");
        $("#LinkedMailMultiSelectCheckbox").prop("checked", false);
        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", false);
    }
}

function CheckAllCtrl(obj) {
    selectedInexes = [];
    if ($(obj).is(':checked')) {
        $(".SearchLinkedMailCheckbox").prop("checked", true);
        $('#table tbody tr').addClass("active");
        $(".SearchLinkedMailCheckbox").each(function () {
            selectedInexes.push($(this).parent().parent()[0].id.split('_')[1]);
        });
    }
    else {
        $(".SearchLinkedMailCheckbox").prop("checked", false);
        $('#table tbody tr').removeClass("active");

    }
}
