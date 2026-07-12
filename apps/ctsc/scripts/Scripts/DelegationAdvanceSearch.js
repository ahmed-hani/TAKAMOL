var Store = [];
var SelectedIndex;

$(document).ready(function () {
    $(".rightPanelFrame").css("display", "none");
    $('#div_General').css("display", "block");
    $(".tab-container").css("display", "block");

    $('#Li_General').click(function () {
        $(".rightPanelFrame").css("display", "none");
        $("#div_" + this.id.split("_")[1]).css("display", "block");
        $('#Li_General').siblings().removeClass("active");
        $('#Li_General').addClass("active");
    });

    $('#Li_Advanced').click(function () {
        $(".rightPanelFrame").css("display", "none");
        $("#div_" + this.id.split("_")[1]).css("display", "block");
        $('#Li_Advanced').siblings().removeClass("active");
        $('#Li_Advanced').addClass("active");
    });

    $('#Li_General').siblings().removeClass("active");
    $('#Li_General').addClass("active");

    $('#PageNumber').change(function () {
        Search();
    });

    ShowMask();
    //InitializeDatePickers();
    InitializeDatePicker(calendarType, calendarLanguage);
    BuildGridHeader();

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou?token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        var htmlUsers = "<option value='0'></option>";
        for (var i = 0; i < data.length ; i++) {
            var name = data[i].FullName;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                name = data[i].FullNameAr;
            }
            htmlUsers += "<option value=" + data[i].GctId + ">" + name + "</option>";
        }
        $('#DelegatedUserInput').html(htmlUsers);
        $('#DelegatedUserInput').scombobox();

    }).fail(function (xhr) {
        alert(1);
    });

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AdvanceSearchInterface&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        FillEntitiesCombos(data.Entities);
        FillTransferCombos(data.Contacts);
        FillCombos(data);
        HideMask();
    }).fail(function (xhr) {
        alert(1);
        HideMask();
    });
    //Translate();
    setTimeout(function () { $("#DelegatedUserInput").focus(); }, 300);
});

function InitializeDatePickers() {
    //$("#FromdateInput").datepicker({
    //    changeMonth: true,
    //    changeYear: true,
    //    //give date range here
    //    //minDate: 0,
    //    //maxDate: "+1M +10D",
    //    //format date here
    //    dateFormat: 'dd-mm-yy'
    //});

    //$("#TodateInput").datepicker({
    //    changeMonth: true,
    //    changeYear: true,
    //    //give date range here
    //    //minDate: 0,
    //    //maxDate: "+1M +10D",
    //    //format date here
    //    dateFormat: 'dd-mm-yy'
    //});
}

function FillEntitiesCombos(result) {

    var dataSetSendingEntity = [];
    for (var i = 0; i < result.length ; i++) {
        if (result[i].ForGrouping != true && result[i].IsCustomStructure != true) {
            var name = result[i].FullName;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                name = result[i].FullNameAr;
            }
            var obj = { value: name, data: result[i].GctId.toString() };
            dataSetSendingEntity.push(obj);
        }
    }
    $('#SendingEntityInput').autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            $('#SendingEntityHidden').val(suggestion.data);

        }
    });
    $('#ReceivingEntityInput').autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            $('#ReceivingEntityHidden').val(suggestion.data);

        }
    });
}

function FillTransferCombos(result) {

    var dataSetSendingEntity = [];
    for (var i = 0; i < result.length ; i++) {
        if (result[i].ForGrouping != true && result[i].IsCustomStructure != true) {

            var name = result[i].FullName;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                name = result[i].FullNameAr;
            }
            var obj = { value: name, data: result[i].GctId.toString() };
            dataSetSendingEntity.push(obj);
        }
    }
    $('#TransferfromInput').autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            $('#TrasnferFromHidden').val(suggestion.data);

        }
    });
    $('#TransferToInput').autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            $('#TrasnferToHidden').val(suggestion.data);

        }
    });
}

function FillCombos(result) {

    var htmlCategory = "<option value='0'>" + resources_All + "</option>";
    for (var iCategory = 0; iCategory < result.Categories.length ; iCategory++) {
        var category = result.Categories[iCategory].Name;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            category = result.Categories[iCategory].NameAr;
        }
        htmlCategory += "<option value=" + result.Categories[iCategory].Id + ">" + category + "</option>";
    }
    $('#CategoryInput').html(htmlCategory);
    $('#CategoryInput').scombobox();


    var htmlDocumentType = "<option value='0'>" + resources_All + "</option>";
    for (var iDocumentType = 0; iDocumentType < result.DocumentTypes.length ; iDocumentType++) {
        var type = result.DocumentTypes[iDocumentType].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            type = result.DocumentTypes[iDocumentType].TextAr;
        }
        htmlDocumentType += "<option value=" + result.DocumentTypes[iDocumentType].Value + ">" + type + "</option>";
    }
    $('#DocumentTypeInput').html(htmlDocumentType);
    $('#DocumentTypeInput').scombobox();

    var htmlPriority = "<option value='0'>" + resources_All + "</option>";
    for (var iPriority = 0; iPriority < result.Priorties.length ; iPriority++) {
        var priority = result.Priorties[iPriority].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            priority = result.Priorties[iPriority].TextAr;
        }
        htmlPriority += "<option value=" + result.Priorties[iPriority].Value + ">" + priority + "</option>";
    }
    $('#PriorityInput').html(htmlPriority);
    $('#PriorityInput').scombobox();

    var htmlPurpose = "<option value='0'>" + resources_All + "</option>";
    for (var iPurpose = 0; iPurpose < result.Purposes.length ; iPurpose++) {
        var purpose = result.Purposes[iPurpose].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            purpose = result.Purposes[iPurpose].TextAr;
        }
        htmlPurpose += "<option value=" + result.Purposes[iPurpose].Value + ">" + purpose + "</option>";
    }
    $('#PurposeInput').html(htmlPurpose);
    $('#PurposeInput').scombobox();

    var htmlStatus = "<option value='0'>" + resources_All + "</option>";
    for (var iStatus = 0; iStatus < result.Statuses.length ; iStatus++) {
        var status = result.Statuses[iStatus].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            status = result.Statuses[iStatus].TextAr;
        }
        htmlStatus += "<option value=" + result.Statuses[iStatus].Value + ">" + status + "</option>";
    }
    $('#StatusInput').html(htmlStatus);
    $('#StatusInput').scombobox();

    var htmlClassification = "<option value='0'>" + resources_All + "</option>";
    for (var iClassification = 0; iClassification < result.Classifications.length ; iClassification++) {
        var classification = result.Classifications[iClassification].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            classification = result.Classifications[iClassification].TextAr;
        }

        htmlClassification += "<option value=" + result.Classifications[iClassification].Value + ">" + classification + "</option>";
    }
    $('#ClassificationInput').html(htmlClassification);
    $('#ClassificationInput').scombobox();

}

function BuildGridHeader() {
    var html = '';
    html += "<thead><tr class='Header'>";
    html += "<th width='50px'> </th>";
    html += "<th >" + resources_Reference + "</th>";
    html += "<th>" + resources_Subject + "</th>";
    html += "<th>" + resources_From + "</th>";
    html += "<th>" + resources_To + "</th>";
    html += "<th>" + resources_Date + "</th>";
    html += "<th>" + resources_Category + "</th>";
    html += "<th class='Hidden'>Id</th>";
    html += "</tr></thead><tbody>";
    html += '</tbody>';
    $('#table').html(html);
    //$("#table").colResizable({
    //    minWidth: 150,
    //    fixed: false
    //});
}

function WhereStatement() {

    var where = '';
    if ($('#ReferenceNumberInput').val() != '') {
        where = "{ReferenceNumber} like N'%" + $("#ReferenceNumberInput").val() + "%'";
    }

    if ($('#SendingEntityInput').val() != '') {
        if (where != '') {
            where += " and  $ {SendingEntityGctId}=" + $('#SendingEntityHidden').val();
        } else {
            where = "{SendingEntityGctId}=" + $('#SendingEntityHidden').val();
        }
    }

    if ($('#ReceivingEntityInput').val() != '') {

        if (where != '') {
            where += " and  $ {ReceivingEntityName} like N'%" + $('#ReceivingEntityInput').val() + "%'";
        } else {
            where = "{ReceivingEntityName} like N'%" + $('#ReceivingEntityInput').val() + "%'";
        }
    }

    if ($('#SubjectInput').val() != '') {

        if (where != '') {
            where += " and  $ {Subject} like N'%" + $('#SubjectInput').val() + "%'";
        } else {
            where = "{Subject} like N'%" + $('#SubjectInput').val() + "%'";
        }
    }

    if ($('#TagsInput').val() != '') {

        if (where != '') {
            where += " and  $ {TAGS} like N'%" + $('#TagsInput').val() + "%'";
        } else {
            where = "{TAGS} like N'%" + $('#TagsInput').val() + "%'";
        }
    }

    if ($('#CategoryInput').find(":selected").val() != '' && $('#CategoryInput').find(":selected").val() != '0' && $("#CategoryInput input.scombobox-display").val() != '') {

        if (where != '') {
            where += " and  $ {Category} ='" + $('#CategoryInput').find(":selected").val() + "'";
        } else {
            where = "{Category} ='" + $('#CategoryInput').find(":selected").val() + "'";
        }
    }

    if ($('#DocumentTypeInput').find(":selected").val() != '' && $('#DocumentTypeInput').find(":selected").val() != '0' && $("#DocumentTypeInput input.scombobox-display").val() != '') {

        if (where != '') {
            where += " and  $ {DocumentType} ='" + $('#DocumentTypeInput').find(":selected").val() + "'";
        } else {
            where = "{DocumentType} ='" + $('#DocumentTypeInput').find(":selected").val() + "'";
        }
    }

    if ($('#PriorityInput').find(":selected").val() != '' && $('#PriorityInput').find(":selected").val() != '0' && $("#PriorityInput input.scombobox-display").val() != '') {

        if (where != '') {
            where += " and  $ {PriorityId} ='" + $('#PriorityInput').find(":selected").val() + "'";
        } else {
            where = "{PriorityId} ='" + $('#PriorityInput').find(":selected").val() + "'";
        }
    }

    if ($('#PurposeInput').find(":selected").val() != '' && $('#PurposeInput').find(":selected").val() != '0' && $("#PurposeInput input.scombobox-display").val() != '') {

        if (where != '') {
            where += " and  $ {PurposeId} ='" + $('#PurposeInput').find(":selected").val() + "'";
        } else {
            where = "{PurposeId} ='" + $('#PurposeInput').find(":selected").val() + "'";
        }
    }

    if ($('#TransferfromInput').val() != '') {

        if (where != '') {
            where += " and ( $ {SentByStructureGctId} ='" + $('#TrasnferFromHidden').val() + "'";
            where += " or $ {SentByContactGctId} ='" + $('#TrasnferFromHidden').val() + "' )";
        } else {
            where = "( $ {SentByStructureGctId} ='" + $('#TrasnferFromHidden').val() + "'";
            where += " or $ {SentByContactGctId} ='" + $('#TrasnferFromHidden').val() + "' )";
        }
    }

    if ($('#TransferToInput').val() != '') {
        if (where != '') {
            where += " and ( $ {ReceivedByStructureGctId} ='" + $('#TrasnferToHidden').val() + "'";
            where += " or $ {TransferredToContact} ='" + $('#TrasnferToHidden').val() + "' )";
        } else {
            where = "( $ {ReceivedByStructureGctId} ='" + $('#TrasnferToHidden').val() + "'";
            where += " or $ {TransferredToContact} ='" + $('#TrasnferToHidden').val() + "' )";
        }
    }

    if ($('#StatusInput').find(":selected").val() != '' && $('#StatusInput').find(":selected").val() != '0' && $("#StatusInput input.scombobox-display").val() != '') {

        if (where != '') {
            where += " and  $ {Status} ='" + $('#StatusInput').find(":selected").val() + "'";
        } else {
            where = "{Status} ='" + $('#StatusInput').find(":selected").val() + "'";
        }
    }
    if ($('#ClassificationInput').find(":selected").val() != '' && $('#ClassificationInput').find(":selected").val() != '0' && $("#ClassificationInput input.scombobox-display").val() != '') {

        if (where != '') {
            where += " and  $ {ClassificationId} ='" + $('#ClassificationInput').find(":selected").val() + "'";
        } else {
            where = "{ClassificationId} ='" + $('#ClassificationInput').find(":selected").val() + "'";
        }

    }

    if ($('#ContentSearchInput').val() != '') {
        if (where != '') {
            where += " and  $ {ContentText} like N'%" + $('#ContentSearchInput').val() + "%'";
        } else {
            where = "{ContentText} like N'%" + $('#ContentSearchInput').val() + "%'";
        }
    }
    //convert(date,{0})=convert(date,'{1}')
    if ($('#FromdateInput').val() != '') {
        var fromDate = $("#FromdateInput").val().split("/")[1] + '/' + $("#FromdateInput").val().split("/")[0] + '/' + $("#FromdateInput").val().split("/")[2];

        if (where != '') {
            where += " and  $  convert(date,{RegisterDate}) >= convert(date,'" + fromDate + "')";
        } else {
            where = "convert(date,{RegisterDate}) >= convert(date,'" + fromDate + "')";
        }
    }
    if ($('#TodateInput').val() != '') {
        var toDate = $("#TodateInput").val().split("/")[1] + '/' + $("#TodateInput").val().split("/")[0] + '/' + $("#TodateInput").val().split("/")[2];
        if (where != '') {
            where += " and  $  convert(date,{RegisterDate}) <= convert(date,'" + toDate + "')";
        } else {
            where = "convert(date,{RegisterDate}) >= convert(date,'" + toDate + "')";
        }
    }


    return where;
}

function Search() {
    if ($('#DelegatedUserInput').find(":selected").val() != '' && $('#DelegatedUserInput').find(":selected").val() != '0' && $("#DelegatedUserInput input.scombobox-display").val() != '') {

        SelectedIndex = null;
        Store = [];
        var where = WhereStatement();
        if (where != '') {

            var dat = {};
            dat.token = document.getElementById("TokenHidden").value;
            dat.delegatedUserGctId = $('#DelegatedUserInput').find(":selected").val();
            dat.where = where;
            dat.recordNumber = 0;
            dat.pageSize = 501;
            var postedData = JSON.stringify(dat);

            $.ajax({
                type: "POST",
                url: document.getElementById("ActionsUrlHidden").value + 'DelegationAdvancedSearchWithPagingAndWhere',
                data: postedData,
                contentType: "application/json; charset=utf-8",
                dataType: "json",
                processData: true
            }).then(function (result) {
                var data = result.DelegationAdvancedSearchWithPagingAndWhereResult;
                $('#PageSizeLabel').show();
                $('#PageNumber').show();
                Store = [];
                var html = '';
                html += "<thead><tr class='Header'>";
                html += "<th width='50px'> </th>";
                html += "<th >" + resources_Reference + "</th>";
                html += "<th>" + resources_Subject + "</th>";
                html += "<th>" + resources_From + "</th>";
                html += "<th>" + resources_To + "</th>";
                html += "<th>" + resources_Date + "</th>";
                html += "<th>" + resources_Category + "</th>";
                html += "<th class='Hidden'>Id</th>";
                html += "</tr></thead><tbody>";
                var recordCount = $('#PageNumber').val();
                for (var i = 0; i < data.length; i++) {

                    var gctId;
                    if (data[i].TransferReceivedByUser != null) {
                        gctId = data[i].TransferReceivedByUser.GctId;
                    } else {
                        gctId = '';
                    }
                    var date = '';
                    if (data[i].BaseDocument.DocumentDate != null) {
                        date = new Date(data[i].BaseDocument.DocumentDate.match(/\d+/)[0] * 1).toString("dd/MM/yyyy");
                    }
                    var transferSentByStructure = data[i].TransferSentByStructure.FullName;
                    var transferReceivedByStructure = data[i].TransferReceivedByStructure.FullName;
                    var purpose = data[i].Purpose.Text;
                    var priority = data[i].BaseDocument.Priority.Text;
                    var category = data[i].BaseDocument.DocumentCategory.Name;
                    var sender = data[i].BaseDocument.Sender.FullName;
                    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                        transferSentByStructure = data[i].TransferSentByStructure.FullNameAr;
                        transferReceivedByStructure = data[i].TransferReceivedByStructure.FullNameAr;
                        purpose = data[i].Purpose.TextAr;
                        priority = data[i].BaseDocument.Priority.TextAr;
                        category = data[i].BaseDocument.DocumentCategory.NameAr;
                        sender = data[i].BaseDocument.Sender.FullNameAr;
                    }

                    Store.push({
                        ReferenceNumber: data[i].BaseDocument.ReferenceNumber,
                        Subject: data[i].BaseDocument.Subject,
                        StructureSenderName: transferSentByStructure,
                        StructureReceiverName: transferReceivedByStructure,
                        PurposeText: purpose,
                        PriorityText: priority,
                        DocumentDate: date,
                        TransferId: data[i].TransferId,
                        DocumentId: data[i].BaseDocument.DocumentId,
                        ReceivedByUser: gctId,
                        IsLocked: data[i].IsLocked,
                        CategoryName: category,
                        PurposeValue: data[i].Purpose.Value,
                        CategoryId: data[i].BaseDocument.Category,
                        TransferredToContact: data[i].TransferredToContact
                    });

                    var receipients = '';
                    for (var z = 0; z < data[i].BaseDocument.Recipient.length; z++) {
                        if (receipients == '') {

                            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                                receipients = data[i].BaseDocument.Recipient[z].FullNameAr;
                            } else {
                                receipients = data[i].BaseDocument.Recipient[z].FullName;
                            }
                        } else {
                            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                                receipients += ',' + data[i].BaseDocument.Recipient[z].FullNameAr;
                            } else {
                                receipients += ',' + data[i].BaseDocument.Recipient[z].FullName;
                            }
                        }

                    }

                    if (i >= recordCount) {
                        html += "<tr class='body visible' id='trbody_" + i + "'>";
                    } else {
                        html += "<tr class='body' id='trbody_" + i + "'>";
                    }

                    html += "<td > <input type='checkbox' id='cho_" + i + "'/></td>";
                    html += "<td class='body'>" + data[i].BaseDocument.ReferenceNumber + '</td>';
                    html += "<td class='body'>" + data[i].BaseDocument.Subject + '</td>';
                    html += "<td class='body'>" + sender + '</td>';
                    html += "<td class='body'>" + receipients + '</td>';
                    html += "<td class='body'>" + date + '</td>';
                    html += "<td class='body'>" + category + '</td>';
                    html += "<td class='body visible'>" + data[i].BaseDocument.DocumentId + '</td>';
                    html += '</tr>';

                }

                html += '</tbody>';

                $('#table').html(html);

                var htmlDiv = '';
                htmlDiv += "<img src='../Resources/Images/previous.png' style='cursor: pointer; width: 10px;' id='PreviousImage' title='" + resources_Previous + "'/> " + resources_Page + " <select class='pagingSelect' id='PagingSelect'> ";

                var length = data.length + 1;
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

                htmlDiv += options + "</select> " + resources_Of + " " + liCount;

                htmlDiv += " <img src='../Resources/Images/next.png' style='cursor: pointer; width: 10px;' id='NextImage' title='" + resources_Next + "'/>";
                $('#footerDiv .Paging').html(htmlDiv);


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

                $('#table').find('tr').click(function () {
                    if (this.className != 'Header' && this.className != 'footer') {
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

                $('#table').find('tr').dblclick(function () {
                    if (this.className != 'Header' && this.className != 'footer') {
                        var id = this.id.split('_')[1];
                        var documentId = Store[id].DocumentId;
                        var categoryId = Store[id].CategoryId;
                        var transferId = Store[id].TransferId;
                        var url = "Templates/DocumentMainPage.aspx?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=true";
                        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_Search, false, false);
                    }
                });

                setTimeout(function () {
                    var winHeight = screen.height;
                    $('.datagrid').css('height', (winHeight * 64 / 100) + "px");
                }, 200);
            }).fail(function (xhr) {

            });
        } else {
            Alert(resources_FillSearchCriteria);
        }
    } else {
        Alert(resources_SelectDelegatedUser);
    }
}

function Clear() {
    $('#ReferenceNumberInput').val('');
    $('#SendingEntityInput').val('');
    $('#SendingEntityHidden').val('');
    $('#ReceivingEntityInput').val('');
    $('#ReceivingEntityHidden').val('');

    $('#SubjectInput').val('');
    $('#TagsInput').val('');
    $('#FromdateInput').val('');
    $('#FromdateInput').val('');

    $('#CategoryInput').find(":selected").val('0');
    //$("#CategoryInput select.input option[value='0']").attr("selected", true);
    $("#CategoryInput input.scombobox-value").attr("value", '0');
    $("#CategoryInput input.scombobox-display").val(AllText);

    $('#DocumentTypeInput').find(":selected").val('0');
    //$("#DocumentTypeInput select.input option[value='']").attr("selected", true);
    $("#DocumentTypeInput input.scombobox-value").attr("value", '0');
    $("#DocumentTypeInput input.scombobox-display").val(AllText);

    $('#PriorityInput').find(":selected").val('0');
    //$("#PriorityInput select.input option[value='']").attr("selected", true);
    $("#PriorityInput input.scombobox-value").attr("value", '0');
    $("#PriorityInput input.scombobox-display").val(AllText);

    $('#PurposeInput').find(":selected").val('0');
    //$("#PurposeInput select.input option[value='']").attr("selected", true);
    $("#PurposeInput input.scombobox-value").attr("value", '0');
    $("#PurposeInput input.scombobox-display").val(AllText);

    $('#TransferfromInput').val('');
    $('#TrasnferFromHidden').val('');
    $('#TransferToInput').val('');
    $('#TrasnferToHidden').val('');

    $('#StatusInput').find(":selected").val('0');
    //$("#StatusInput select.input option[value='']").attr("selected", true);
    $("#StatusInput input.scombobox-value").attr("value", '0');
    $("#StatusInput input.scombobox-display").val(AllText);

    $('#ClassificationInput').find(":selected").val('0');
    //$("#ClassificationInput select.input option[value='']").attr("selected", true);
    $("#ClassificationInput input.scombobox-value").attr("value", '0');
    $("#ClassificationInput input.scombobox-display").val(AllText);

    $('#ContentSearchInput').val('');
    BuildGridHeader();
    $('#footerDiv').html('');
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