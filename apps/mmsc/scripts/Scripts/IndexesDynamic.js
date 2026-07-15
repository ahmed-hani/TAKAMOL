var sendingEntities = [];
var receivingEntities = [];
var openTransferForm = 0;

$('#ActionsUrlHidden').val('MMSC?C=')
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#TransferIdHidden').val(GetQueryString('TransferId'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
$(document).ready(function(){
	BuildMainMenu();
	dynamicTemplate();
	$('#form1').show();
	$('#2167').hide();
	$('#2168').hide();
	$('#3176').hide();

	$.ajax(
			{
				url : document.getElementById('ActionsUrlHidden').value
						+ "uploadformtrail&token="
						+ $('#TokenHidden').val() + '&documentId='
						+ $('#DocumentIdHidden').val() + '&transferId='
						+ $('#TransferIdHidden').val()
						+ '&fromWhere=indexesDynamic'
			}).then(function() {
	}).fail(function() {
	});
});

function FillOldDocumentInfo() {
    var from = new Date();
    var to = new Date();
    to.setDate(from.getDate() + 10); // Tue Nov 19 2013 (WRONG!)
    var month = to.getMonth() + 1;
    // var dueDate = to.getDate() + '/' + month + '/' + to.getFullYear();
    $('#DueDateField').val(
            convertDates('gregorian', calendarType, to.getFullYear(), month, to
                    .getDate()));

    var today = new Date();
    var dd = today.getDate();
    var mm = today.getMonth() + 1; // January is 0!
    var yyyy = today.getFullYear();
    // var currentTime = dd + '/' + mm + '/' + yyyy;
    $('#DocumentDateField').val(
            convertDates('gregorian', calendarType, yyyy, mm, dd));

    var url = document.getElementById("ActionsUrlHidden").value
            + 'GetDocumentById';
    var data = JSON.stringify({
        documentId : GetQueryString('OldDocument')
    });

    CallWebMethod(
            url,
            data,
            function(data) {
                var senderName = data.GetDocumentByIdResult.Recipient[0].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    var senderName = data.GetDocumentByIdResult.Recipient[0].FullNameAr;
                }
                $('#SendingEntityInput').val(senderName);
                $('#SendingEntityHidden').val(
                        data.GetDocumentByIdResult.Recipient[0].GctId);

                var receiverName = data.GetDocumentByIdResult.Sender.FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    var receiverName = data.GetDocumentByIdResult.Sender.FullNameAr;
                }

                writeReceivingdiv(receiverName,
                        data.GetDocumentByIdResult.Sender.GctId);

                $('#ReceivingNamesEntityHidden').val(receiverName);
                $('#ReceivingEntityHidden').val(
                        data.GetDocumentByIdResult.Sender.GctId);

                $('#SubjectInput').val(data.GetDocumentByIdResult.Subject);
            }, function(error) {
            });

}

function FillDueDate() {
    var priority = $('#PriorityInput').find(":selected").val();
    var from = new Date();

    var to = new Date();

    if (priority == 1) {
        to.setDate(from.getDate() + 10);
    }
    if (priority == 2) {
        to.setDate(from.getDate() + 5);
    }
    if (priority == 3) {
        to.setDate(from.getDate() + 1);
    }
    var month = to.getMonth() + 1;
    if (priority != 0) {
        // var dueDate = to.getDate() + '-' + month + '-' + to.getFullYear();
        $('#DueDateField').val(
                convertDates('gregorian', calendarType, to.getFullYear(),
                        month, to.getDate()));
    }
}

function InitializeDatePickers() {

    if ($("#ViewModeHidden").val() != 'True'
            && $("#StatusIdHidden").val() == 'Created') {
        InitializeDatePicker(calendarType, calendarLanguage);
    }
}

function FillCombos(result) {

    var htmlPrivacy = "<option value='0'></option>";
    for (var iPrivacy = 0; iPrivacy < result.PrivacyLevels.length; iPrivacy++) {

        var privacy = result.PrivacyLevels[iPrivacy].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            privacy = result.PrivacyLevels[iPrivacy].TextAr;
        }
        htmlPrivacy += "<option value=" + result.PrivacyLevels[iPrivacy].Value
                + ">" + privacy + "</option>";
    }
    $('#PrivacyLevelInput').html(htmlPrivacy);
    $('#PrivacyLevelInput').scombobox();

    var htmlPriority = "<option value='1'></option>";
    for (var iPriority = 0; iPriority < result.Priorties.length; iPriority++) {
        var priority = result.Priorties[iPriority].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            priority = result.Priorties[iPriority].TextAr;
        }
        htmlPriority += "<option value=" + result.Priorties[iPriority].Value
                + ">" + priority + "</option>";
    }
    $('#PriorityInput').html(htmlPriority);
    $('#PriorityInput').scombobox();

    var htmlDocumentType = "<option value='0'></option>";
    for (var iDocumentType = 0; iDocumentType < result.DocumentTypes.length; iDocumentType++) {
        var types = result.DocumentTypes[iDocumentType].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            types = result.DocumentTypes[iDocumentType].TextAr;
        }
        htmlDocumentType += "<option value="
                + result.DocumentTypes[iDocumentType].Value + ">" + types
                + "</option>";
    }
    $('#DocumentTypeInput').html(htmlDocumentType);
    $('#DocumentTypeInput').scombobox();

    var htmlClassification = "<option value='0'></option>";
    for (var iClassification = 0; iClassification < result.Classifications.length; iClassification++) {
        var classification = result.Classifications[iClassification].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            classification = result.Classifications[iClassification].TextAr;
        }

        htmlClassification += "<option value="
                + result.Classifications[iClassification].Value + ">"
                + classification + "</option>";
    }
    $('#ClassificationInput').html(htmlClassification);
    $('#ClassificationInput').scombobox();

    if ($('#DocumentCatgeoryHidden').val() == 11
            || $('#DocumentCatgeoryHidden').val() == 12) {
        var bhtmlBoadCast = "<option value='0'></option>";
        for (var iBoadCast = 0; iBoadCast < result.BroadCastTypes.length; iBoadCast++) {
            var broadcast = result.BroadCastTypes[iBoadCast].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                broadcast = rresult.BroadCastTypes[iBoadCast].TextAr;
            }
            bhtmlBoadCast += "<option value="
                    + result.BroadCastTypes[iBoadCast].Value + ">" + broadcast
                    + "</option>";
        }
        $('#BroadCastTypeInput').html(bhtmlBoadCast);
        $('#BroadCastTypeInput').scombobox();
    }

    if ($("#ViewModeHidden").val() == 'True'
            || $("#StatusIdHidden").val() != 'Created') {
        $('.scombobox-display').prop("disabled", true);

    } else {
        var tags = [];
        for (var i = 0; i < result.Tags.length; i++) {

            var obj = {
                "value" : result.Tags[i].toString().replace(' ', ''),
                "text" : result.Tags[i]
            };
            tags.push(obj);
        }
        $('#TagsInput').autocomplete(
                {
                    lookup : tags,
                    onSelect : function(suggestion) {
                        if ($('#TagsValuesHidden').val().toString().split(',')
                                .contains(suggestion.text) == false) {
                            if ($('#TagsValuesHidden').val() == '') {
                                $('#TagsValuesHidden').val(suggestion.text);
                            } else {
                                $('#TagsValuesHidden').val(
                                        $('#TagsValuesHidden').val() + ','
                                                + suggestion.text);
                            }
                            writediv(suggestion.value, suggestion.text,
                                    'DivTagsDiv', 'TagsValuesHidden', 'Tag');
                        }
                        $('#TagsInput').val('');
                    }
                });
    }
}

$('#TagsInput').keypress(function(e) {
    ResizeTagsInputBox();
});

function FillSendingAndReceivingEntities(data) {
    sendingEntities = data.SendingEntities;
    receivingEntities = data.ReceivingEntities;
    var dataSetReceivingEntity = [];
    if (GetQueryString('DocumentCategoryId') != "Outgoing") {
        for (var i = 0; i < receivingEntities.length; i++) {
            if (receivingEntities[i].Disabled == 'false') {
                if (receivingEntities[i].ForGrouping != 'true'
                        && receivingEntities[i].IsCustomStructure != 'true') {
                    var name = receivingEntities[i].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        name = receivingEntities[i].FullNameAr;
                    }
                    if ($('#StructureGcIdHidden').val() == receivingEntities[i].GctId
                            .toString()) {
                        $('#' + hidden).val(receivingEntities[i].GctId);
                        if (NamesHidden != '') {
                            $('#' + NamesHidden).val(name);
                        }
                        $('#' + input).val(name);
                    }
                    dataSetReceivingEntity.push(receivingEntities[i]);
                }
            }
        }
        FillSendingEntityCombo(data.SendingEntities);
        if ($('#ToInternalHidden').val() == 'False') {
            FillMultipleReceivingControl(dataSetReceivingEntity, false);
        } else {
            if ($('#DocumentCatgeoryHidden').val() == '13') {
                FillMultipleReceivingControl(data.CurrentStructureContacts,
                        true);
            } else {
                FillInternalReceivingEntityCombo(dataSetReceivingEntity);
            }
        }
    } else {
        FillSendingEntityCombo(data.SendingEntities);
        if ($('#ToInternalHidden').val() == 'False') {
            FillMultipleReceivingControl(receivingEntities, false);
            FillInternalInput(receivingEntities, 'ReceivingEntityInput',
                    'ReceivingEntityHidden', 'ReceivingNamesEntityHidden');
        } else {
            if ($('#DocumentCatgeoryHidden').val() == '13') {
                FillMultipleReceivingControl(data.CurrentStructureContacts,
                        true);
            } else {
                FillInternalReceivingEntityCombo(receivingEntities);
            }
        }
    }
}

function FillSendingEntityCombo(result) {
    var dataSetSendingEntity = [];
    for (var i = 0; i < result.length; i++) {
        if (GetQueryString('DocumentCategoryId') == "Internal") {
            if (result[i].Type == "Role") {
                if (result[i].ForGrouping != 'true'
                        && result[i].IsCustomStructure != 'true') {

                    var name = result[i].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        name = result[i].FullNameAr;
                    }
                    var obj = {
                        value : name,
                        data : result[i].GctId.toString()
                    };
                    dataSetSendingEntity.push(obj);
                }
            }
        } else {
            if (result[i].ForGrouping != 'true'
                    && result[i].IsCustomStructure != 'true') {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    name = result[i].FullNameAr;
                }
                var obj = {
                    value : name,
                    data : result[i].GctId.toString()
                };
                dataSetSendingEntity.push(obj);
            }
        }
    }
    $('#SendingEntityInput').autocomplete({
        lookup : dataSetSendingEntity,
        onSelect : function(suggestion) {
            $('#SendingEntityHidden').val(suggestion.data);
        }
    });
    $("#SendingEntityInput").on("input", function(val) {
        if ($(this).val() === "") {
            $('#SendingEntityHidden').val('');
        }
    });
}

function FillInternalInput(result, input, hidden, NamesHidden) {
    var dataSetSendingEntity = [];
    for (var i = 0; i < result.length; i++) {
        if (result[i].IsContact != 'true') {
            if (result[i].ForGrouping != 'true'
                    && result[i].IsCustomStructure != 'true') {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    name = result[i].FullNameAr;
                }
                if ($('#StructureGcIdHidden').val() == result[i].GctId
                        .toString()) {
                    $('#' + hidden).val(result[i].GctId);
                    if (NamesHidden != '') {
                        $('#' + NamesHidden).val(name);
                    }
                    $('#' + input).val(name);
                }
                var obj = {
                    value : name,
                    data : result[i].GctId.toString()
                };
                dataSetSendingEntity.push(obj);
            }
        }
    }
    $('#' + input).autocomplete({
        lookup : dataSetSendingEntity,
        onSelect : function(suggestion) {
            $('#' + hidden).val(suggestion.data);
            if (NamesHidden != '') {
                $('#' + NamesHidden).val(suggestion.value);
            }

        }
    });
}

function FillInternalReceivingEntityCombo(result) {

    if ($('#FromInternalHidden').val() == 'False') {
        FillInternalInput(result, 'ReceivingEntityInput',
                'ReceivingEntityHidden', 'ReceivingNamesEntityHidden');
    } else {
        FillMultipleReceivingControl(result, false);
    }
}

function writeReceivingdiv(text, value) {
    writediv(text, value, 'container', 'ReceivingEntityHidden', 'Receiving');
}

function FillMultipleControl(result, showUsers, control, hiddenValue,
        hiddenName, prefix, container) {
    if (showUsers == null) {
        showUsers = false;
    }
    var dataSetSendingEntity = [];
    if (showUsers) {
        for (var i = 0; i < result.length; i++) {
            if (result[i].ForGrouping != 'true'
                    && result[i].IsCustomStructure != 'true') {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    name = result[i].FullNameAr;
                }
                var obj = {
                    "value" : name,
                    "text" : result[i].GctId.toString()
                };
                dataSetSendingEntity.push(obj);
            }
        }
    } else {
        for (var j = 0; j < result.length; j++) {
            if (result[j].IsContact != 'true') {
                if (result[j].ForGrouping != 'true'
                        && result[j].IsCustomStructure != 'true') {
                    var name = result[j].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        name = result[j].FullNameAr;
                    }
                    var objStruct = {
                        "value" : name,
                        "text" : result[j].GctId.toString()
                    };
                    dataSetSendingEntity.push(objStruct);
                }
            }
        }
    }
    $('#' + control).autocomplete(
            {
                lookup : dataSetSendingEntity,
                onSelect : function(suggestion) {
                    if ($('#' + hiddenValue).val().toString().split(',')
                            .contains(suggestion.text) == false) {
                        if ($('#' + hiddenValue).val() == '') {
                            $('#' + hiddenValue).val(suggestion.text);
                            $('#' + hiddenName).val(suggestion.value);
                        } else {
                            $('#' + hiddenValue).val(
                                    $('#' + hiddenValue).val() + ','
                                            + suggestion.text);
                            $('#' + hiddenName).val(
                                    $('#' + hiddenName).val() + '/'
                                            + suggestion.value);
                        }
                        writediv(suggestion.value, suggestion.text, container,
                                hiddenValue, prefix);
                    }
                    $('#' + control).val('');
                }
            });
}

function FillMultipleReceivingControl(result, showUsers) {
    FillMultipleControl(result, showUsers, 'MultipleReceivingEntityInput',
            'ReceivingEntityHidden', 'ReceivingNamesEntityHidden', 'Receiving',
            'container');
}

function FillForm(data) {
    if (data.Sender.FullName != null) {
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            $('#SendingEntityInput').val(data.Sender.FullNameAr);
        } else {
            $('#SendingEntityInput').val(data.Sender.FullName);
        }
        $('#SendingEntityHidden').val(data.Sender.GctId);
    } else {
        if ($('#DocumentCatgeoryHidden').val() != 'Incoming') {
            if ($('#DelegatedUserStcGtIdHidden').val() != '') {
                $('#SendingEntityInput').val(
                        $('#DelegatedUserStcNameHidden').val());
                $('#SendingEntityHidden').val(
                        $('#DelegatedUserStcGtIdHidden').val());
            } else {
                $('#SendingEntityInput').val($('#StructureNameHidden').val());
                $('#SendingEntityHidden').val($('#StructureGcIdHidden').val());
            }
        }
    }

    FillFilingPlan(data.FillingPlanId, data.FillingPlan);
    if (data.Recipient != 'null') {
        if ($('#FromInternalHidden').val() == 'False'
                && data.Recipient[0].FullName != '') {
            $('#ReceivingEntityInput').val(data.Recipient[0].FullName);
            $('#ReceivingNamesEntityHidden').val(data.Recipient[0].FullName);
            $('#ReceivingEntityHidden').val(data.Recipient[0].GctId);
        } else {
            if ($("#ViewModeHidden").val() != 'True'
                    && $("#StatusIdHidden").val() == 'Created') {
                var names = '';
                var ids = '';
                for (var i = 0; i < data.Recipient.length; i++) {
                    var name = data.Recipient[i].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        name = data.Recipient[i].FullNameAr;
                    }
                    if (names = '') {
                        names = name;
                        ids = data.Recipient[i].GctId;
                    } else {
                        names = names + '/' + name;
                        ids = ids + ',' + data.Recipient[i].GctId;
                    }

                    writeReceivingdiv(name, data.Recipient[i].GctId);
                }
                if (names != '') {
                    $('#ReceivingNamesEntityHidden').val(names);
                    $('#ReceivingEntityHidden').val(ids);
                }
            }
        }
    }

    if (data.CCed != null && $("#ViewModeHidden").val() != 'True'
            && $("#StatusIdHidden").val() == 'Created') {

        var namesCCed = '';
        var idsCCed = '';
        for (var iCCed = 0; iCCed < data.CCed.length; iCCed++) {
            var name = data.CCed[iCCed].FullName;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                name = data.CCed[iCCed].FullNameAr;
            }
            if (namesCCed = '') {
                namesCCed = name;
                idsCCed = data.CCed[iCCed].GctId;
            } else {
                names = namesCCed + '/' + name;
                idsCCed = idsCCed + ',' + data.CCed[iCCed].GctId;
            }
            writediv(name, data.CCed[iCCed].GctId, 'CarbonCopy',
                    'CarbonCopyIdsHidden', 'Carbon');
        }
        if (names != '') {
            $('#CarbonCopyNamesHidden').val(namesCCed);
            $('#CarbonCopyIdsHidden').val(idsCCed);
        }
    }

    if (data.ReceipientDesignatedPersons != null
            && $("#ViewModeHidden").val() != 'True'
            && $("#StatusIdHidden").val() == 'Created') {
        var receipientNames = '';
        var receipientIds = '';
        ClearReceiver();
        for (var iRecipient = 0; iRecipient < data.ReceipientDesignatedPersons.length; iRecipient++) {
            var name = data.ReceipientDesignatedPersons[iRecipient].FullName;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                name = data.ReceipientDesignatedPersons[iRecipient].FullNameAr;
            }

            if (receipientNames == '') {
                receipientNames = name;
                receipientIds = data.ReceipientDesignatedPersons[iRecipient].GctId;
            } else {
                receipientNames = receipientNames + ',' + name;
                receipientIds = receipientIds + '/'
                        + data.ReceipientDesignatedPersons[iRecipient].GctId;
            }
            writediv(name, data.ReceipientDesignatedPersons[iRecipient].GctId,
                    'ReceiverDiv', 'ReceiverHidden', 'RecDesi', '/');
        }
        $('#ReceiverInput').val(receipientNames);
        $('#ReceiverHidden').val(receipientIds);

    }

    if (data.SenderDesignatedPersons != null
            && $("#ViewModeHidden").val() != 'True'
            && $("#StatusIdHidden").val() == 'Created') {
        var name = data.SenderDesignatedPersons.FullName;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            name = data.SenderDesignatedPersons.FullNameAr;
        }

        $('#SenderInput').val(name);
        $('#SenderHidden').val(data.SenderDesignatedPersons.GctId);
    }

    $('#SubjectInput').val(data.Subject);
    $('#CommentInput').val(data.Comments);

    if (data.PriorityId != null) {
        $(
                "#PriorityInput select.inputWithAction option[value="
                        + data.PriorityId + "]").attr("selected", true);
        $("#PriorityInput input.scombobox-value")
                .attr("value", data.PriorityId);
        $("#PriorityInput input.scombobox-display").val(
                $('#PriorityInput').find(":selected").text());
    }
    if (data.PrivacyLevel != null) {
        $(
                "#PrivacyLevelInput select.inputWithAction option[value="
                        + data.PrivacyLevel + "]").attr("selected", true);
        $("#PrivacyLevelInput input.scombobox-value").attr("value",
                data.PrivacyLevel);
        $("#PrivacyLevelInput input.scombobox-display").val(
                $('#PrivacyLevelInput').find(":selected").text());
    } else {
        $(
                "#PrivacyLevelInput select.inputWithAction option[value="
                        + $('#ContactPrivacyHiddenden').val() + "]").attr(
                "selected", true);
        $("#PrivacyLevelInput input.scombobox-value").attr("value",
                $('#ContactPrivacyHiddenden').val());
        $("#PrivacyLevelInput input.scombobox-display").val(
                $('#PrivacyLevelInput').find(":selected").text());
    }

    if (data.DocumentType != null) {
        $(
                "#DocumentTypeInput select.inputWithAction option[value="
                        + data.DocumentType + "]").attr("selected", true);
        $("#DocumentTypeInput input.scombobox-value").attr("value",
                data.DocumentType);
        $("#DocumentTypeInput input.scombobox-display").val(
                $('#DocumentTypeInput').find(":selected").text());
    }
    if (data.Classification != null) {
        $(
                "#ClassificationInput select.inputWithAction option[value="
                        + data.Classification + "]").attr("selected", true);
        $("#ClassificationInput input.scombobox-value").attr("value",
                data.Classification);
        $("#ClassificationInput input.scombobox-display").val(
                $('#ClassificationInput').find(":selected").text());
    }
    if (data.DocumentDate != null && data.DocumentDate != "") {
        var documentDateField = new Date(data.DocumentDate.replace(/-/g, "/"));
        var dd = documentDateField.getDate();
        var mm = documentDateField.getMonth() + 1;
        var yyyy = documentDateField.getFullYear();
        $('#DocumentDateField').val(
                convertDates('gregorian', calendarType, yyyy, mm, dd));// dd +
                                                                        // '/' +
                                                                        // mm +
                                                                        // '/' +
                                                                        // yyyy);
        $('#DocumentDateField').trigger("change");
    } else {
        var today = new Date();
        var dd = today.getDate();
        var mm = today.getMonth() + 1; // January is 0!
        var yyyy = today.getFullYear();
        var currentTime = dd + '/' + mm + '/' + yyyy;
        $('#DocumentDateField').val(
                convertDates('gregorian', calendarType, yyyy, mm, dd));// currentTime);
        $('#DocumentDateField').trigger("change");
    }

    if (data.DueDate != null && data.DueDate != "") {
        var date = new Date(data.DueDate.replace(/-/g, "/"));// .toString("dd-MM-yyyy");
        var dd = date.getDate();
        var mm = date.getMonth() + 1;
        var yyyy = date.getFullYear();
        $('#DueDateField').val(
                convertDates('gregorian', calendarType, yyyy, mm, dd));
        $('#DueDateField').trigger("change");
    } else {
        var from = new Date();
        var to = new Date();
        to.setDate(from.getDate() + 10); // Tue Nov 19 2013 (WRONG!)
        var month = to.getMonth() + 1;
        // var dueDate = to.getDate() + '/' + month + '/' + to.getFullYear();
        $('#DueDateField').val(
                convertDates('gregorian', calendarType, to.getFullYear(),
                        month, to.getDate()));
        $('#DueDateField').trigger("change");
    }
    if (data.ExternalReferenceDate != null && data.ExternalReferenceDate != "") {
        var date = new Date(data.ExternalReferenceDate.replace(/-/g, "/"));// .toString("dd-MM-yyyy");
        var dd = date.getDate();
        var mm = date.getMonth() + 1;
        var yyyy = date.getFullYear();
        $('#ExternalReferenceDate').val(
                convertDates('gregorian', calendarType, yyyy, mm, dd));
        $('#ExternalReferenceDate').trigger("change");
    } else {
        var from = new Date();
        var to = new Date();
        to.setDate(from.getDate() + 10); // Tue Nov 19 2013 (WRONG!)
        var month = to.getMonth() + 1;
        // var dueDate = to.getDate() + '/' + month + '/' + to.getFullYear();
        $('#ExternalReferenceDate').val(
                convertDates('gregorian', calendarType, to.getFullYear(),
                        month, to.getDate()));
        $('#ExternalReferenceDate').trigger("change");
    }

    if (data.Tags != '' && data.Tags != null) {
        $('#TagsValuesHidden').val(data.Tags);
        var tags = data.Tags.split(',');
        for (var iTag = 0; iTag < tags.length; iTag++) {
            if (tags[iTag] != '') {
                writediv(tags[iTag].toString().replace(' ', ''), tags[iTag],
                        'DivTagsDiv', 'TagsValuesHidden', 'Tag');
            }
        }
    }

    $('#BodyInput').val(data.Body);
    $('#NoteInput').val(data.Note);
    $('#AttachedContentInput').val(data.AttachedContent);
    $('#ExternalReferenceInput').val(data.ExternalReference);
    $('#BroadCastReferenceInput').val(data.BroadCastReference);
    if (data.BroadCastType != null) {
        $(
                "#BroadCastTypeInput select.inputWithAction option[value="
                        + data.BroadCastType + "]").attr("selected", true);
        $("#BroadCastTypeInput input.scombobox-value").attr("value",
                data.BroadCastType);
        $("#BroadCastTypeInput input.scombobox-display").val(
                $('#BroadCastTypeInput').find(":selected").text());
    }

    if (data.ReferenceNumber != '' && data.ReferenceNumber != null) {
        var url = showPage + 'Barcodes/BarcodePage.html&UseFM=yes&BarcodeText='
                + encodeURI(data.ReferenceNumber) + '&CaptionAboveText='
                + data.CaptionAbove + '&CaptionBelowText=' + data.CaptionBelow;
        var iframe = document.createElement("iframe");
        iframe.id = "ifr_barcode";
        iframe.name = "ifr_barcode";
        iframe.height = "150px";
        iframe.src = url;
        $('#BarcodeTd').html(iframe);
    }
}

function FillData(jsFunction) {
    var getDocUrl = document.getElementById("ActionsUrlHidden").value
            + 'GetDocumentById';

    var params = JSON.stringify({
        documentId : $("#DocumentIdHidden").val()
    });

    CallWebMethod(
            getDocUrl,
            params,
            function(data) {
                FillForm(data.GetDocumentByIdResult);
                if (jsFunction != '' && jsFunction != null) {
                    // JMS -- Add Reference Number
                    if (jsFunction.indexOf("LoadViewer") != -1) {
                        var referenceNumber = data.GetDocumentByIdResult.ReferenceNumber;
                        var refUpd = jsFunction.substring(0, jsFunction
                                .indexOf("(") + 1)
                                + "'" + referenceNumber + "')";
                        jsFunction = refUpd
                                + jsFunction
                                        .substring(jsFunction.indexOf("(") + 2);
                    }
                    // JMS -- Add Reference Number
                    eval(jsFunction);
                    RefreshTreeMails();
                }
            }, function(error) {
                Alert(resources_AnErrorOccured);
            });
}

function RefreshTreeMails() {
    window.parent.parent.RefreshTree();
    if (GetQueryString('FrameName') != ''
            && GetQueryString('FrameName') != undefined) {
        window.parent.parent.frames[GetQueryString('FrameName')].RebuildGrid();
    }
}

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True'
            || $("#StatusIdHidden").val() != 'Created'
            || $("#StatusIdHidden").val() != 'Inbox') {
        if (window.parent.GetQueryString('FromManageCorrespondence') == "true") {
            BuildMenu(document.getElementById('TokenHidden').value,
                    'IndexesForm.html', document
                            .getElementById('DocumentCatgeoryHidden').value,
                    "Created", 'apps/ctsc/images/Resources/', 'tb_Actions');
            $("#correspondence_form").css("height", "calc(100% - 43px)");
            // $(".inbox_Menu li[onclick!='SaveToDraf()']").remove();
            $(".inbox_Menu li[onclick!='Register()']").remove();
        } else {
            BuildMenu(document.getElementById('TokenHidden').value,
                    'IndexesForm.html', document
                            .getElementById('DocumentCatgeoryHidden').value,
                    document.getElementById('StatusIdHidden').value,
                    'apps/ctsc/images/Resources/', 'tb_Actions');
        }
    }
}

function ValidateOriginalMail(afterValidation, isWordFile) {
    $
            .ajax(
                    {
                        url : document.getElementById("ActionsUrlHidden").value
                                + 'GetOriginalMail&documentId='
                                + document.getElementById("DocumentIdHidden").value
                                + '&loadContent=false'
                    })
            .then(
                    function(data) {
                        if (data == null || data === "") {
                            Alert(resources_NoOriginalMailFound);
                        } else {
                            var isValid = true;
                            var ext = data.Name.split(".")[data.Name.split(".").length - 1]
                                    .toLowerCase();
                            if (typeof (isWordFile) != "undefined"
                                    && isWordFile && ext == "pdf") {
                                // mfd - issue m249
                                // Alert(resources_FileTypeCannotBePreparedForSignTryRestoringOriginalMail);
                                afterValidation();
                                return false;
                            }
                            // mhd - issue m191 ->
                            if (typeof (isWordFile) != "undefined"
                                    && isWordFile
                                    && (ext == "png" || ext == "jpg"
                                            || ext == "jpeg" || ext == "bmp" || ext == "gif")) {
                                afterValidation();
                                return false;
                            }
                            // mhd - issue m191 <-
                            if (typeof (isWordFile) != "undefined"
                                    && isWordFile && ext != "doc"
                                    && ext != "docx"/* && ext != "pdf" */) {
                                Alert(resources_FileTypeCannotBePreparedForSign);
                                return false;
                            }
                            if (typeof (afterValidation) != "undefined") {
                                afterValidation();

                            }
                        }
                    });
}

function IsValidForm() {

    /*
     * if (document.getElementById("SendingEntityHidden").value == '' ||
     * document.getElementById("ReceivingNamesEntityHidden").value == '' ||
     * document.getElementById("SubjectInput").value == '' ||
     * document.getElementById("SubjectInput").value.trim() == '' ||
     * document.getElementById("DocumentDateField").value == '' ||
     * document.getElementById("DueDateField").value == '' ||
     * $('#PrivacyLevelInput').find(":selected").val() == '0' ||
     * $('#PriorityInput').find(":selected").val() == '0') {
     * Alert(resources_FillMandatoryFields); return false; } if
     * ($('#DocumentCatgeoryHidden').val() == 11 ||
     * $('#DocumentCatgeoryHidden').val() == 11) { if
     * ($('#BroadCastTypeInput').find(":selected").val() == '' ||
     * $('#BroadCastTypeInput').find(":selected").val() == 0) {
     * Alert(resources_FillMandatoryFields); return false; } }
     */

    return true;
}

function SaveToDraf() {
    /*
     * Save("window.parent.LoadViewer();Alert('" + resources_SuccessfullySaved +
     * "');");
     */
    try {
		
        // aaa - issue m72
        sessionStorage.setItem('isDraftSave', true);

        Save(onSuccessSave);

        $.ajax(
                {
                    url : document.getElementById('ActionsUrlHidden').value
                            + "uploadformtrail&documentId="
                            + $('#DocumentIdHidden').val() + '&transferId='
                            + $('#TransferIdHidden').val()
                            + '&fromWhere=saveToDraft'
                }).then(function() {
        }).fail(function() {
        });
    } catch (e) {
        Alert(e);
    }

}

// skl - issue m485
var registerClicked = 0;

function Register() {
    try {
        Save(onSuccessReg);
        RegisterDocument();
        attachTemplateOnRegister(0);

        var actionUrl = "window.parent.LoadViewer();";
        FillData(actionUrl);
    } catch (e) {
        Alert(e);
    }

}
//var prepareForSignatureClicked = 0;// skl - issue m533
// mfd - issue m249
function RegisterBeforePrepareForSignature() {
//    prepareForSignatureClicked = 1;// skl - issue m533
    sessionStorage.setItem('isDraftSave', false);
    var actionUrl = "";
    executeAction(actionUrl, onSuccessReg);
//    prepareForSignatureClicked = 0;// skl - issue m533
}
function SendToReceivingEntity() {
    var actionUrl = "window.parent.SendEntities();";
    executeAction(actionUrl);
}

function InternalBoradCast() {
    var actionUrl = "window.parent.InternalBoradCast();";
    executeAction(actionUrl);
}

// skl - issue m493 ->
//var transferClicked = "";
//var cancelTransfer = 0;
// skl - issue m493 <-

function Transfer() {

    var url = showPage
            + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName='
            + GetQueryString('FrameName') + '&DocumentIds='
            + $('#DocumentIdHidden').val() + '&TransferIds='
            + $('#TransferIdHidden').val() + '&StatusIds='
            + $('#StatusIdHidden').val() + '&DocumentCategoryId='
            + $('#DocumentCatgeoryHidden').val() + "&delegationGctId="
            + $('#DelegatedUserGtIdHidden').val();

    var actionUrl = "window.parent.OpenWindow('DialogIframe', 'DialogDiv', '"
            + url
            + "', 1200, 520, '${tr.Multiple Transfer}', false, false,reloadMainFrame)";

    
    openTransferForm = 1;

    try {
        $.ajax({
        url : document.getElementById('ActionsUrlHidden').value
            + "getLastAttachment&documentId=" + $('#DocumentIdHidden').val(),
        async: false
        }).then(function(result){
            Save();
            RegisterDocument();
            if(result.attachment!="null"){
                if(result.attachment.description!="fromWord"){
                    attachTemplateOnRegister(0);
                    actionUrl = "window.parent.OpenWindowWithMaximize('DialogIframe', 'DialogDiv', '"
                    + url + "', 1200, 520, '${tr.Multiple Transfer}', false, false,reloadMainFrameWithAttachTemplate)";
                }
            }else{
                attachTemplateOnRegister(0);
                actionUrl = "window.parent.OpenWindowWithMaximize('DialogIframe', 'DialogDiv', '"
                + url + "', 1200, 520, '${tr.Multiple Transfer}', false, false,reloadMainFrameWithAttachTemplate)";
            }
            eval(actionUrl);
        }).fail(function(){});

    } catch (e) {
        Alert(e);
    }

    openTransferForm = 0;
}

function TransferAll()
{
 window.parent.ShowMask();
 try {
        Save();
        RegisterDocument();;
    } catch (e) {
        Alert(e);
        window.parent.HideMask();
        return;
    }
    window.parent.ShowMask();
 
    $.ajax({
        type: "POST",
        async: false,
        url: document.getElementById("ActionsUrlHidden").value + 'transferall&TransferIds=' + $('#TransferIdHidden').val(),
        success: function(retVal) {
            
            window.top.CloseDialog();
            window.ReBuildGridInActiveTab();
            try
            {
                if(window.RefreshTree() != undefined)
                {
                    window.RefreshTree();
                }
            }
            catch(e)
            {
                if(window.parent.RefreshTree() != undefined)
                {
                    window.parent.RefreshTree();
                }
            }
        },
            error: function(fail) {
            window.HideMask();
            alert(fail);
        }
    });
    
    window.parent.HideMask();
    return false;
}

//var completeClicked = 0;// skl - issue m529
function Complete() {
    // aaa - issue m72
    sessionStorage.setItem('isDraftSave', false);
//    completeClicked = 1; // skl - issue m529
    var actionUrl = "window.parent.CompleteCorrespondence();";
    executeAction(actionUrl);
//    completeClicked = 0;// skl - issue m529
}

function executeAction(actionUrl, onSaveSuccess, functionName) {
    try {
        Save(onSaveSuccess);
        if (functionName == "Register") {
            RegisterDocument();
        }

        FillData(actionUrl);
    } catch (e) {
        Alert(e);
    }
}

function GenerateSingle() {
    ValidateOriginalMail(function() {
        PrepareForSignature(false)
    }, true);
}

function GenerateMultiple() {
    ValidateOriginalMail(function() {
        PrepareForSignature(true)
    }, true);
}

function PrepareForSignature(generateMultiple) {
    // mfd - issue m249 ->
    RegisterBeforePrepareForSignature();
//    if (isRegistered) {
        // mfd - issue m249 <-
        if (IsValidForm()) {
            var data = PostedData(generateMultiple);
            if (typeof data == "boolean") {
                Alert(resources_SelectMultiReceivingEntity);
            } else {
                window.parent.ShowMask();
                // mhd - issue m191 ->
                // data.generateMultiple = generateMultiple;
                data = generateMultiple;
                // mhd - issue m191 <-
                var postedData = JSON.stringify(data);
                $.ajax(
	                    {
	                        url : document.getElementById("ActionsUrlHidden").value + 'PrepareForSignatureWithSave&documentId=' 
	                        + document.getElementById("DocumentIdHidden").value + '&generateMultiple=' + postedData
	                    })
	            .then(
	                    function(data) {
	                        window.parent.HideMask();
	                        FillData('');
	                        window.parent.LoadViewer();
	                        window.parent.RefreshAttachementTree();
	                        window.parent.Alert(resources_GeneratedSuccessfully);
	                    }).fail(function() {
	                window.parent.HideMask();
	            });
            }
        }
        // mfd - issue m249 ->
//    }
    // mfd - issue m249 <-
}

function RestoreOriginalMail() {
    ValidateOriginalMail(function() {
        window.parent.ShowMask();
        $
                .ajax(
                        {
                            url : document.getElementById("ActionsUrlHidden").value
                                    + 'RestoreOriginalMail&token='
                                    + document.getElementById("TokenHidden").value
                                    + '&documentId='
                                    + document
                                            .getElementById("DocumentIdHidden").value
                                    + '&categoryId='
                                    + document
                                            .getElementById("DocumentCatgeoryHidden").value

                        }).then(function(result) {
                    if (result == 'true') {
                        window.parent.LoadViewer();
                        window.parent.RefreshAttachementTree(false);
                        Alert(resources_SuccessInRestoringOriginalMail);
                    } else {
                        // Alert(resources_OriginalMailIsntPDF + " " +
                        // resources_Or + " " + resources_ItIsSigned);
                        Alert(resources_ThisDocumentHasNoEarlierVersion);
                    }
                    window.parent.HideMask();
                }).fail(function() {
                    Alert(resources_OriginalMailIsntPDF);
                    window.parent.HideMask();
                });
    });
}

function onSuccessSave(rec) {
    Alert('${tr.SavedSuccessfully}');
    reloadFrames();
}

function onSuccessReg(rec) {

    Alert(resources_RegisteredSuccessfully);
    reloadFrames();
}

function reloadFrames() {
    document.getElementById('correspondence_form').contentDocument.location
            .reload(true);
    parent.document.getElementById('ifr_BarcodeTab').contentDocument.location
            .reload(true);
}

function reloadMainFrame() {
    window.parent.location.reload(true);
}
function reloadMainFrameWithAttachTemplate() {
    attachTemplateWithOutReload(0);
    window.parent.location.reload(true);
}

function onError(responseText) {
    Alert(responseText);
}

var validForm = true;
function Save(onSuccess) {// done elias
    try {
        validForm = true;
        if (window.frames['correspondence_form'].document.getElementById('MultipleEntityHidden_CARBON_COPY')) {
            var ccValue = window.frames['correspondence_form'].document
                    .getElementById('MultipleEntityHidden_CARBON_COPY').value;
            if (ccValue != null && ccValue != "") {
                window.frames['correspondence_form'].saveCC();
            }
        }
		if(window.frames['correspondence_form'].document.getElementById("Date_RECEIVE_DATE")){
			var dateReceive = window.frames['correspondence_form'].document.getElementById("Date_RECEIVE_DATE").value;
			var dateReceiveDate = new Date(dateReceive.split("/")[2],dateReceive.split("/")[1]-1,dateReceive.split("/")[0],"23","59");
			var now = new Date();
			if(now.getTime() > dateReceiveDate.getTime()){
				validForm = false;
				Alert(resources_CanNotSelectAPreviousDay);
			}else{
				if (window.frames['correspondence_form'].document.getElementById("BEGIN_TIME_real") && window.frames['correspondence_form'].document.getElementById("END_TIME_real")){
					var beginTime = window.frames['correspondence_form'].document.getElementById("BEGIN_TIME_real").value;
					var endTime = window.frames['correspondence_form'].document.getElementById("END_TIME_real").value;
					if(beginTime=="" || endTime==""){
                        validForm = false;
                        Alert(resources_FillMandatoryFields);
                    }else{
                        var beginTimeDate = convertTimeFrom12to24(beginTime,dateReceive);
    					var endTimeDate = convertTimeFrom12to24(endTime,dateReceive);
    					if(beginTimeDate.getTime()< now.getTime()){
    						validForm = false;
    						Alert(resources_TheBeginningOfTheMeetingCanNotBeSelectedAtPastTime);
    					}else{
    						if(beginTimeDate.getTime() > endTimeDate.getTime()){
    							validForm = false;
    							Alert(resources_TheEndTimeOfTheMeetingCanNotBeSelectedBeforeItStarts);
    						}
    					}
                    }
                    if(validForm){
                        var conflictData = checkConflictWithMeetingAndAppointment(dateReceive,beginTime,endTime);
						if(conflictData.Conflict==true){
							validForm = false;
							var confirmText = resources_YouHaveConflictWith+" "+conflictData.ConflictSubject+" "+resources_From+" "+conflictData.ConflictStartTime+" "+resources_To+" "+conflictData.ConflictEndTime+" "+resources_DoYouWantToContinue;
							ShowConfirmation("Conflict", confirmText , function(){
								saveConflictWithMeetingAndAppointment();
								saved = window.frames['correspondence_form'].RECORD.update(onSuccess, onError);
								if(GetQueryString("DocumentCategoryId")=="Appointment"){
									window.parent.parent.CloseDialog();
								}
							}, function(){}, true,false);
					    }
                    }
				}
			}
		}
		if(validForm){
            saved = window.frames['correspondence_form'].RECORD.update(onSuccess, onError);
			if(GetQueryString("DocumentCategoryId")=="Appointment"){
				window.parent.parent.CloseDialog();
			}
		}
    } catch (e) {
        throw e;
    }
}
function convertTimeFrom12to24(time,date){
	var AMPM = "AM";
	if(time.indexOf('AM') >= 0){
		AMPM = "AM";
		time = time.replace('AM','');
	}else{
		AMPM = "PM";
		time = time.replace('PM','');
	}
	var hours = Number(time.match(/^(\d+)/)[1]);
	var minutes = Number(time.match(/:(\d+)/)[1]);
	if(AMPM == "PM" && hours<12){
		hours = hours+12;
	}
	if(AMPM == "AM" && hours==12){
		hours = hours-12;
	}
	var sHours = hours.toString();
	var sMinutes = minutes.toString();
	if(hours<10){
		sHours = "0" + sHours;
	}
	if(minutes<10){
		sMinutes = "0" + sMinutes;
	}
	time = new Date(date.split("/")[2],date.split("/")[1]-1,date.split("/")[0],sHours,sMinutes);
	return time;
}
function checkConflictWithMeetingAndAppointment(date,beginTime,endTime){
    var conflictData = new Object();
    if(GetQueryString("DocumentCategoryId")=="Appointment"){
        var data = new Object();
        data.Date = date;
        data.BeginTime = beginTime;
        data.EndTime = endTime;
        data.TransferId = GetQueryString("TransferId");
        $.ajax({
            type : "POST",
            url : document.getElementById("ActionsUrlHidden").value + "checkConflictWithMeetingAndAppointment" ,
            data : data,
            processData : true,
            async : false,
            error : function(xhr) {}
        }).then(function(data) {
			conflictData = data;
        });
    }
    return conflictData;
}
function saveConflictWithMeetingAndAppointment(date,beginTime,endTime){
    if(GetQueryString("DocumentCategoryId")=="Appointment"){
        var data = new Object();
        data.TransferId = GetQueryString("TransferId");
        $.ajax({
            type : "POST",
            url : document.getElementById("ActionsUrlHidden").value + "saveConflictWithMeetingAndAppointment" ,
            data : data,
            processData : true,
            async : false,
            error : function(xhr) {}
        }).then(function(data) {
        });
    }
}
function completeAppointment(){
    var data = new Object();
    data.TransferId = GetQueryString("TransferId");
    $.ajax({
        type : "POST",
        url : document.getElementById("ActionsUrlHidden").value + "completeAppointment" ,
        data : data,
        processData : true,
        async : false,
        error : function(xhr) {}
    }).then(function(data) {
		Alert(resources_CompletedSuccessfully);
		window.parent.parent.CloseDialog();
    });
}
function deleteAppointment(){
    var data = new Object();
    data.DocumentId = GetQueryString("DocumentId");
    $.ajax({
        type : "POST",
        url : document.getElementById("ActionsUrlHidden").value + "deleteAppointment" ,
        data : data,
        processData : true,
        async : false,
        error : function(xhr) {}
    }).then(function(data) {
		Alert(resources_DeletedSuccessfully);
		window.parent.parent.CloseDialog();
    });
}

function RegisterDocument() {
    var data = new Object();
    var record = window.frames['correspondence_form'].RECORD;
    functionName = "RegisterDocument";
    data.FolderId = GetQueryString('DocumentId')
    data.registerByStructure = false;
    data.referenceNumber = record.fields.REFERENCE_NUMBER.initialValue;

    if (record.fields.REFERENCE_NUMBER.initialValue == "") {
//      window.parent.ShowMask();frd
        $.ajax(
                {
                    type : "POST",
                    url : document.getElementById("ActionsUrlHidden").value
                            + functionName,
                    data : data,
                    processData : true,
                    async : false,
                    error : function(xhr) {
                    }
                }).then(function(data) {
//          window.parent.HideMask();frd
        }).fail(function(xhr) {
//          window.parent.HideMask();frd
            throw new Error(resources_SaveFailed);
        });
    }
}

function PostedData(generateMultiple) {
}

function ShowHideControls() {
    if ($('#DocumentCatgeoryHidden').val() != 'Incoming') {
        $('#ExternalReferenceTr').hide();
    }

    if ($('#DocumentCatgeoryHidden').val() == 11
            || $('#DocumentCatgeoryHidden').val() == 12) {
        $('#BroadCastTypeTr').show();
        $('#BroadCastReferenceTr').show();
    } else {
        $('#BroadCastTypeTr').hide();
        $('#BroadCastReferenceTr').hide();
    }
}

function AddTag() {
    window.parent.AddTag();
}

function FillTag(tags) {
    $('#TagsInput')
            .autocomplete(
                    {
                        lookup : tags,
                        onSelect : function(suggestion) {
                            if ($('#TagsValuesHidden').val().toString().split(
                                    ',').contains(suggestion.text) == false) {
                                if ($('#TagsValuesHidden').val() == '') {
                                    $('#TagsValuesHidden').val(suggestion.text);
                                } else {
                                    $('#TagsValuesHidden').val(
                                            $('#TagsValuesHidden').val() + ','
                                                    + suggestion.text);
                                }
                                writediv(suggestion.value, suggestion.text,
                                        'DivTagsDiv', 'TagsValuesHidden',
                                        resources_Tag);
                            }
                            $('#TagsInput').val('');
                        }
                    });
}

function remove(id, hidden, prefix) {
    $('#' + prefix + id).remove();
    document.getElementById(hidden).value = document.getElementById(hidden).value
            .toString().replace(id, '');
}

function writediv(text, value, container, hidden, prefix) {
    if ($('#' + prefix + value).length == 0) {
        var html = "<span class='MultiEntityDiv' id=\"" + prefix + value
                + "\"><p>" + text;
        if ($("#ViewModeHidden").val() == 'True'
                || $("#StatusIdHidden").val() != 'Created') {
            html += "</p></span>";
        } else {
            html += "<img id='img_"
                    + prefix
                    + value
                    + "' src='apps/ctsc/images/Resources/DeleteName.svg' /></p></span>";
        }
        // $('#' + container).append(html);
        var containerDiv = document.getElementById(container);
        $(containerDiv).append(html);
        var img_close = document.getElementById('img_' + prefix + value);
        $(img_close).click(function() {
            remove(value, hidden, prefix, frame);
        });
    }
}
function removefromAddressBook(id, hidden, prefix, frame) {
    window.parent.frames['ifr_AttributesTab'].frames[frame]
            .$('#' + prefix + id).remove();
    window.parent.frames['ifr_AttributesTab'].frames[frame].document
            .getElementById(hidden).value = window.parent.frames['ifr_AttributesTab'].frames[frame].document
            .getElementById(hidden).value.toString().replace(id, '');
}
function removefromAddressBook(id, hidden, prefix, frame, container) {
    // window.parent.frames['ifr_AttributesTab'].frames[frame].$("#"+container+' #' + prefix + id).remove();
    // window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(hidden).value = window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(hidden).value.toString().replace(id, '');
    var realInput = hidden.split(/_(.+)/)[1]+"_real";
    window.parent.frames['ifr_AttributesTab'].frames[frame].$("#"+container+' #' + prefix + id).remove();
    var arr = window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(hidden).value.split(",");
    arr.splice($.inArray(id ,arr),1);
    window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(hidden).value = arr;
    window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(realInput).value = arr;
}

function writedivfromAddressBook(text, value, container, hidden, prefix, frame) {
	// 24-09-18
    if (window.parent.frames['ifr_AttributesTab'].frames[frame].$("#"+container+' #' + prefix
            + value).length == 0) {
        var html = "<span class='MultiEntityDiv' id=\"" + prefix + value
                + "\"><p>" + text;
        if ($("#ViewModeHidden").val() == 'True'
                || $("#StatusIdHidden").val() != 'Created') {
            html += "</p></span>";
        } else {
            html += "<img id='img_"
                    + prefix
                    + value
                    + "' src='apps/ctsc/images/Resources/DeleteName.svg' class='img_"+prefix+value+container+"'/></p></span>";
        }
        // $('#' + container).append(html);
        var containerDiv = window.parent.frames['ifr_AttributesTab'].frames[frame].document
                .getElementById(container);
        $(containerDiv).append(html);
        // var img_close = window.parent.frames['ifr_AttributesTab'].frames[frame].document
        //         .getElementById('img_' + prefix + value);
        var img_close = window.parent.frames['ifr_AttributesTab'].frames[frame].document
                .getElementsByClassName("img_"+prefix+value+container);
        $(img_close).click(function() {
            removefromAddressBook(value, hidden, prefix, frame, container);
        });
    }
}
function AddSender() {
    if ($('#SendingEntityHidden').val() != ''
            && $('#SendingEntityHidden').val() != '0') {
        var internal = false;
        if ($('#FromInternalHidden').val().toLowerCase() == 'true') {// internal
                                                                        // category
            internal = true;
        }
        var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DesignatedPersonForm.html&UseFM=yes&From=sender&structures='
                + $('#SendingEntityHidden').val()
                + '&Ids='
                + $('#SenderHidden').val() + "&isInternal=" + internal;
        url += '&DocumentCategoryId=' + GetQueryString('DocumentCategoryId');
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520,
                resources_DesignatedPerson, false, false);
    } else {
        Alert(resources_SelectSendingEntity);
    }
}

function AddReceiver() {
    if ($('#ReceivingEntityHidden').val() != ''
            && $('#ReceivingEntityHidden').val() != '0'
            && $('#ReceivingEntityHidden').val() != ',') {
        if ($('#DocumentCatgeoryHidden').val() == "Incoming"
                && $('#ReceivingEntityInput').val() == "") {
            Alert(resources_SelectReceivingEntity);
        } else {
            var internal = false;
            if ($('#ToInternalHidden').val().toLowerCase() == 'true') {// internal category
                internal = true;
            }
            var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DesignatedPersonForm.html&UseFM=yes&From=receiver&structures='
                    + $('#ReceivingEntityHidden').val()
                    + '&Ids='
                    + $('#ReceiverHidden').val() + "&isInternal=" + internal;
            url += '&DocumentCategoryId='
                    + GetQueryString('DocumentCategoryId');
            window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750,
                    520, resources_DesignatedPerson, false, false);
        }
    } else {
        Alert(resources_SelectReceivingEntity);
    }
}

function ChooseFillingPlan() {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage
            + 'Templates/FillingPlanForm.html&UseFM=yes', 500, 500,
            resources_ChooseFilingPlan, false, false);
}

function FillFilingPlan(id, name) {
    if (id != null) {
        $('#FilingPlanHidden').val(id);
        $('#FilingPlanInput').val(name.replace(/#/gi, "/"));
    }
}

function Proceed() {
    if (IsValidForm()) {
        var data = PostedData();
        data.ByStructure = false;
        var postedData = JSON.stringify(data);
        window.parent.ShowMask();
        $.ajax(
                {
                    type : "POST",
                    url : document.getElementById("ActionsUrlHidden").value
                            + 'RegisterDocument',
                    // data: postedData,
                    data : {
                        "data" : postedData
                    },
                    // contentType: "application/json; charset=utf-8",
                    dataType : "json",
                    processData : true,
                    error : function(xhr) {
                    }
                }).then(function(result) {
            if (result.DocumentId == 0) {
                window.parent.HideMask();
                Alert(resources_AnErrorOccured);

            } else {
                FillData('window.parent.LoadViewer();');
                window.parent.HideMask();
                ConfirmProceed();
            }
        }).fail(function(xhr) {
            window.parent.HideMask();
            Alert(resources_SaveFailed);
        });
    }
}

function ConfirmProceed() {
    window.parent.Proceed('0');
}

function PrintReceipt() {
    var url = 'ReportViewer.html?ReportName=ReceiptReport&ShowParameter=False&Params=DocumentId='
            + $('#DocumentIdHidden').val()
            + '$ContactGctId='
            + $('#ContactGcIdHidden').val()
            + '$StructureGctId='
            + $('#StructureGcIdHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 580,
            resources_ReceiptForm, false, false);
}

function AddCCed() {
    OpenAddressBook(resources_CarbonCopyAddressBook, true, true, false, true,
            'CarbonCopyNamesHidden', 'CarbonCopyIdsHidden', 'CarbonCopy',
            'Carbon', true);
}

function AddMultiReceivingEntity() {
    var internal = true;
    if ($('#ToInternalHidden').val() == 'False') {
        internal = false;
    }
    OpenAddressBook(resources_ReceivingEntityAddressBook, false, true, false,
            internal, 'ReceivingNamesEntityHidden', 'ReceivingEntityHidden',
            'container', 'Receiving');

}

function AddSendingEntity() {
    var internal = true;
    if ($('#FromInternalHidden').val() == 'False') {
        internal = false;
    }

    OpenAddressBook(resources_SendingEntityAddressBook, false, false, false,
            internal, 'SendingEntityInput', 'SendingEntityHidden', '', '');
}

function AddReceivingEntity() {
    var internal = true;
    if (GetQueryString('DocumentCategoryId') == "Outgoing")
        internal = false;
    OpenAddressBook(resources_ReceivingEntityAddressBook, false, false, false,
            internal, 'ReceivingEntityInput', 'ReceivingEntityHidden',
            'ReceivingNamesEntityHidden', '');
}

function ClearMultiSelect(container) {
    $('#' + container).empty();
}

function OpenAddressBook(title, showContact, multi, showCustomStructure,
        internal, textField, valueField, divName, prefix, isCarbon) {
    if (typeof isCarbon == "undefined") {
        isCarbon = false;
    }
    var url = showPage + 'Templates/AddressBookTree.html&UseFM=yes&FrameName='
            + window.name + '&ShowContact=' + showContact + '&Multi=' + multi
            + '&ShowCustomStructure=' + showCustomStructure + '&Internal='
            + internal + '&TextField=' + textField + '&ValueField='
            + valueField + '&DivName=' + divName + '&Prefix=' + prefix
            + '&isCarbon=' + isCarbon + '&DocumentCategoryId='
            + $('#DocumentCatgeoryHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, title,
            false, false);
}
var isShown = false;
function ShowBarcode() {
    if (isShown) {
        $("#BarCodeTr").hide();
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/down.png");
        $("#ResultsText").text(resources_ShowBarcode);
        isShown = false;
    } else {
        $("#BarCodeTr").show();
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/up.png");
        $("#ResultsText").text(resources_HideBarcode);
        isShown = true;
    }
}

function ClearSender() {
    $('#SenderInput').val('');
    $('#SenderHidden').val('');
}

function ClearReceiver() {
    $('#ReceiverInput').val('');
    $('#ReceiverHidden').val('');
    $('#ReceiverDiv').html('');
}

function ClearFillingPlan() {
    $('#CabinetInput').val('');
    $('#ShelveInput').val('');
    $('#BoxInput').val('');
    $('#BinderInput').val('');
}

$('.ContentWithoutToolbar').on('scroll', function(e) {
    $('.autocomplete-suggestions').hide();
    $(".scombobox").scombobox('close');
});

window.onresize = function(event) {
    ResizeRightPanelContent();
};

function ClearMemoReceivingEntity() {
    $('#ReceivingEntityHidden').val('');
    $('#ReceivingNamesEntityHidden').val('');
    $('#container').html('');
}

function AddAllMemoReceivingEntity() {
    $.ajax(
                    {
                        url : document.getElementById("ActionsUrlHidden").value
                                + 'StructureContacts?token='
                                + document.getElementById("TokenHidden").value,
                        cache : false
                    })
            .then(
                    function(data) {
                        if (data != null) {
                            for (var i = 0; i < data.length; i++) {
                                if ($('#ContactGcIdHidden').val() != data[i].GctId) {
                                    var name = data[i].FullName;
                                    if ($('#LanguageHidden').val() == 'AR') {
                                        name = data[i].FullNameAr;
                                    }
                                    if ($('#ReceivingEntityHidden').val()
                                            .toString().split(',').contains(
                                                    data[i].GctId) == false) {
                                        if ($('#ReceivingEntityHidden').val() == '') {
                                            $('#ReceivingEntityHidden').val(
                                                    data[i].GctId);
                                            // $('#' + hiddenName).val(value);
                                        } else {
                                            $('#ReceivingEntityHidden').val(
                                                    $('#ReceivingEntityHidden')
                                                            .val()
                                                            + ','
                                                            + data[i].GctId);
                                            // $('#' + hiddenName).val($('#' +
                                            // hiddenName).val() + '/' + value);
                                        }
                                    }
                                    writeReceivingdiv(name, data[i].GctId);
                                }
                            }
                        }
                    }).fail(function(xhr) {
                Alert(resources_CallFailed);
            });
}

function directTransfer() {
    directTransferToInternalClicked = 1;
    window.parent.ShowMask();
    try {
        Save();
        RegisterDocument();
    } catch (e) {
        Alert(e);
        window.parent.HideMask();
        return;
    }
    window.parent.ShowMask();
//    setTimeout( function() {
                sessionStorage.setItem('isDraftSave', false);
                var actionUrl = "window.parent.LoadViewer();";
                registerClicked = 1;
                executeAction(actionUrl, onSuccessReg);

                if (window.frames['correspondence_form']) {
                    var targetEntities = "";
                    var inputValue = "";

                    var singleEntities = window.frames['correspondence_form'].document
                            .getElementById('EntityHidden_TARGET').value;
                    var multiEntites = window.frames['correspondence_form'].document
                            .getElementById('MultipleEntityHidden_TARGET').value;

                    if (singleEntities != "") {
                        targetEntities = singleEntities;
                        inputValue = "SingleEntityInput_TARGET";
                    }
                    if (multiEntites != "") {
                        targetEntities = multiEntites;
                        inputValue = "MultipleEntityInput_TARGET";
                    }

                    var dueDateForm = window.frames['correspondence_form'].document
                            .getElementById('Date_FOLDER_DUEDATE').value;
                    var purpose = window.frames['correspondence_form'].document
                            .getElementById('FOLDER_PURPOSE_real').value;
                    var priority = window.frames['correspondence_form'].document
                            .getElementById('PRIORITY_real').value;
                    if (targetEntities.indexOf(",") == 0) {
                        targetEntities = targetEntities.substring(1);
                    }

                    if (validFormDirectTransfer(targetEntities, dueDateForm,
                            purpose, priority) === false) {
                    } else {
                        var transfers = [];
                        var gregorianDueDate = null;
                        var dueDate = null;
                        if (dueDateForm != "" && priority != "44") {
                            try {
                                // fix convert of duedate >>
                                // gregorianDueDate = convertDates(calendarType,
                                //         'gregorian', dueDateForm.split("/")[2],
                                //         dueDateForm.split("/")[1], dueDateForm
                                //                 .split("/")[0]);
                                // dueDate = new Date(
                                //         gregorianDueDate.split("/")[2],
                                //         gregorianDueDate.split("/")[1] - 1,
                                //         gregorianDueDate.split("/")[0]);
                                dueDate = new Date(
                                        dueDateForm.split("/")[2],
                                        dueDateForm.split("/")[1] - 1,
                                        dueDateForm.split("/")[0]);
                                // fix convert of duedate <<
                            } catch (e) {
                                Alert("${tr.InvalidDateFormat}");
                                return false;
                            }
                            dueDate.setDate(dueDate.getDate() + 1);
                        }

                        var correspPrivacyLevel = window.frames['correspondence_form'].document
                                .getElementById('PRIVACY_real').value;
                        var DocumentIds = $('#DocumentIdHidden').val();
                        var TransferIds = $('#TransferIdHidden').val();
                        var valueCC = "";
                        if (window.frames['correspondence_form'].document
                                .getElementById('MultipleEntityHidden_CARBON_COPY')) {
                            valueCC = window.frames['correspondence_form'].document
                                    .getElementById('MultipleEntityHidden_CARBON_COPY').value;
                        }
                        if (valueCC.indexOf(",") == 0) {
                            valueCC = valueCC.substring(1);
                        }
//                        if(window.parent.GetQueryString("DocumentCategoryId")=="Outgoing"){
//                        	if(valueCC == "")
//                        		valueCC += "${se.ctsDepartment}";
//                        	else
//                        		valueCC += ",${se.ctsDepartment}";
//                        }
                        if(window.parent.GetQueryString("DocumentCategoryId")!="Outgoing"){
	                        var isInternal = window.frames['correspondence_form'].document
	                                .getElementById(inputValue).getAttribute(
	                                        "isinternal");
	                        if (isInternal + "" != "false") {
	                            var data = new Object();
	                            data.IsInternal = isInternal;
	                            data.TransferId = TransferIds;
	                            data.EntityId = targetEntities;
	                            data.IsCC = "false";
	                            data.filter = null;
	                            $.ajax({
	                                type : "POST",
	                                async : false,
	                                url : "CTSC?C=getEntities",
	                                data : data,
	                                dataType : "json",
	                                processData : true,
	                                success : function(retVal) {
	                                    if (retVal.Recipient != 'null') {
	                                        fillTransferObject(retVal.Recipient,
	                                                dueDate, transfers, purpose,
	                                                correspPrivacyLevel, false,
	                                                true);
	                                    }
	                                },
	                                error : function(retVal) {
	                                }
	                            });
	                        }
                        }
                        if (valueCC != "") {
                            var data = new Object();
                            data.IsInternal = true;
                            data.TransferId = TransferIds;
                            data.EntityId = valueCC;
                            data.IsCC = "false";
                            data.filter = null;

                            $.ajax({
                                type : "POST",
                                async : false,
                                url : "CTSC?C=getEntities",
                                data : data,
                                dataType : "json",
                                processData : true,
                                success : function(retVal) {
                                    if (retVal.Recipient != 'null') {
                                        fillTransferObject(retVal.Recipient,
                                                dueDate, transfers, purpose,
                                                correspPrivacyLevel, true,
                                                false);
                                    }
                                },
                                error : function(retVal) {
                                }
                            });
                        }

                        var delegateUser;
                        if (document.getElementById("DelegatedUserGtIdHidden").value !== '') {
                            delegateUser = document
                                    .getElementById("DelegatedUserGtIdHidden").value;
                        } else {
                            delegateUser = "";
                        }
                        var delegateStructure;
                        if (document
                                .getElementById("DelegatedUserStcGtIdHidden").value !== '') {
                            delegateStructure = document
                                    .getElementById("DelegatedUserStcGtIdHidden").value;
                        } else {
                            delegateStructure = "";
                        }
                        var data = {};
                        var postedData;

                        // TransferIds="";
                        if (TransferIds !== "") {
                            data.token = document.getElementById("TokenHidden").value;
                            data.delegateUserGctId = delegateUser;
                            data.delegateStructureGctId = delegateStructure;
                            data.document = DocumentIds;
                            data.parentTransfer = TransferIds;
                            data.transfers = transfers;
                            postedData = JSON.stringify(data);

                            var requestUrl2 = document
                                    .getElementById("ActionsUrlHidden").value
                                    + 'multitransferswithstringdocumentids';
                            $.ajax({
                                        type : "POST",
                                        url : requestUrl2,
                                        async : false,
                                        data : {
                                            "data" : postedData
                                        },
                                        processData : true,
                                        success : function(retVal) {
                                            // window.parent.HideMask();
                                            try {
                                                if (window.parent.RefreshTree() != undefined) {
                                                    window.parent.RefreshTree();
                                                }
                                            } catch (e) {
                                                if (window.parent.parent
                                                        .RefreshTree() != undefined) {
                                                    window.parent.parent
                                                            .RefreshTree();
                                                }
                                            }
                                            window.parent.CloseDialog();
                                            window.parent.parent.CloseDialog();
                                            window.parent.ReBuildGridInActiveTab();

                                        },
                                        error : function(fail) {
                                            // window.parent.HideMask();
                                            alert(fail);
                                        }
                                    });
                            changeNodeCounterInDelegationTree();
                        }
                    }// valid form
                }
                window.parent.HideMask();
//            }, 1);
}
var directTransferToInternalClicked = 0;
function directTransferToInternal() {
    directTransferToInternalClicked = 1;
    window.parent.ShowMask();
    try {
        $.ajax({
        url : document.getElementById('ActionsUrlHidden').value
            + "getLastAttachment&documentId=" + $('#DocumentIdHidden').val(),
        async: false
        }).then(function(result){
            Save();
            RegisterDocument();
            if(result.attachment!="null"){
                if(result.attachment.description!="fromWord"){
                    attachTemplateOnRegister(0);
                }
            }else{
                attachTemplateOnRegister(0);
            }
        }).fail(function(){});
    } catch (e) {
        Alert(e);
        window.parent.HideMask();
        return;
    }
    try {
        if (window.frames['correspondence_form']) {
            var targetEntities = "";
            var inputValue = "";
            var singleEntities = window.frames['correspondence_form'].document
                    .getElementById('EntityHidden_TARGET').value;
            var multiEntites = window.frames['correspondence_form'].document
                    .getElementById('MultipleEntityHidden_TARGET').value;

            if (singleEntities != "") {
                targetEntities = singleEntities;
                inputValue = "SingleEntityInput_TARGET";
            }
            if (multiEntites != "") {
                targetEntities = multiEntites;
                inputValue = "MultipleEntityInput_TARGET";
            }
            var dueDateForm = window.frames['correspondence_form'].document
                    .getElementById('Date_FOLDER_DUEDATE').value;
            var purpose = window.frames['correspondence_form'].document
                    .getElementById('FOLDER_PURPOSE_real').value;
            var priority = window.frames['correspondence_form'].document
                    .getElementById('PRIORITY_real').value;
            if (targetEntities.indexOf(",") == 0) {
                targetEntities = targetEntities.substring(1);
            }
            if (validFormDirectTransfer(targetEntities, dueDateForm, purpose,
                    priority) === false) {

            } else {
                var transfers = [];
                var gregorianDueDate = null;
                var dueDate = null;
                if (dueDateForm != "" && priority != "44") {
                    try {
                        gregorianDueDate = convertDates(calendarType,
                                'gregorian', dueDateForm.split("/")[2],
                                dueDateForm.split("/")[1], dueDateForm
                                        .split("/")[0]);
                        dueDate = new Date(gregorianDueDate.split("/")[2],
                                gregorianDueDate.split("/")[1] - 1,
                                gregorianDueDate.split("/")[0]);
                    } catch (e) {
                        Alert("${tr.InvalidDateFormat}");
                        window.parent.HideMask();
                        return false;
                    }
                    dueDate.setDate(dueDate.getDate() + 1);
                }
                var correspPrivacyLevel = window.frames['correspondence_form'].document
                        .getElementById('PRIVACY_real').value;
                var DocumentIds = $('#DocumentIdHidden').val();
                var TransferIds = $('#TransferIdHidden').val();
                var valueCC = "";
                if (window.frames['correspondence_form'].document
                        .getElementById('MultipleEntityHidden_CARBON_COPY')) {
                    valueCC = window.frames['correspondence_form'].document
                            .getElementById('MultipleEntityHidden_CARBON_COPY').value;
                }
                if (valueCC.indexOf(",") == 0) {
                    valueCC = valueCC.substring(1);
                }
                var isInternal = window.frames['correspondence_form'].document
                        .getElementById(inputValue).getAttribute("isinternal");
                if (isInternal + "" != "false") {
                    var data = new Object();
                    data.IsInternal = isInternal;
                    data.TransferId = TransferIds;
                    data.EntityId = targetEntities;
                    data.IsCC = "false";
                    data.filter = null;
                    $.ajax({
                        type : "POST",
                        async : false,
                        url : "CTSC?C=getEntities",
                        data : data,
                        dataType : "json",
                        processData : true,
                        success : function(retVal) {
                            if (retVal.Recipient != 'null') {
                                fillTransferObject(retVal.Recipient, dueDate,
                                        transfers, purpose,
                                        correspPrivacyLevel, false, true);
                            }
                        },
                        error : function(retVal) {
                        }
                    });
                }
                
                if (valueCC != "") {
                    var data = new Object();
                    data.IsInternal = true;
                    data.TransferId = TransferIds;
                    data.EntityId = valueCC;
                    data.IsCC = "false";
                    data.filter = null;

                    $.ajax({
                        type : "POST",
                        async : false,
                        url : "CTSC?C=getEntities",
                        data : data,
                        dataType : "json",
                        processData : true,
                        success : function(retVal) {
                            if (retVal.Recipient != 'null') {
                                fillTransferObject(retVal.Recipient, dueDate,
                                        transfers, purpose,
                                        correspPrivacyLevel, true, false);
                            }
                        },
                        error : function(retVal) {
                        }
                    });
                }

                var delegateUser;
                if (document.getElementById("DelegatedUserGtIdHidden").value !== '') {
                    delegateUser = document
                            .getElementById("DelegatedUserGtIdHidden").value;
                } else {
                    delegateUser = "";
                }
                var delegateStructure;
                if (document.getElementById("DelegatedUserStcGtIdHidden").value !== '') {
                    delegateStructure = document
                            .getElementById("DelegatedUserStcGtIdHidden").value;
                } else {
                    delegateStructure = "";
                }
                var data = {};
                var postedData;

                if (TransferIds !== "") {
                    data.token = document.getElementById("TokenHidden").value;
                    data.delegateUserGctId = delegateUser;
                    data.delegateStructureGctId = delegateStructure;
                    data.document = DocumentIds;
                    data.parentTransfer = TransferIds;
                    data.transfers = transfers;
                    data.type = "Internal_Draft";
                    data.toType = "Internal";
                    data.GroupName = "";
                    postedData = JSON.stringify(data);
                    var requestUrl2 = document
                            .getElementById("ActionsUrlHidden").value
                            + 'multitransferswithstringdocumentids';
                        $.ajax({
                                type : "POST",
                                url : requestUrl2,
                                async : false,
                                data : {
                                    "data" : postedData
                                },
                                processData : true,
                                success : function(retVal) {
                                    Alert(resources_SuccessfullyTransferred);//;frd
                                    try {
                                        if (window.parent.RefreshTree() != undefined) {
                                            window.parent.RefreshTree();
                                        }
                                    } catch (e) {
                                        if (window.parent.parent.RefreshTree() != undefined) {
                                            window.parent.parent.RefreshTree();
                                        }
                                    }
                                    window.parent.CloseDialog();
                                    window.parent.parent.CloseDialog();
                                    window.parent.ReBuildGridInActiveTab();

                                },
                                error : function(fail) {
                                    alert(fail);
                                }
                            });
                    changeNodeCounterInDelegationTree();
                }
            }
        }
    } catch (e) {
        Alert(e);
    }
    window.parent.HideMask();
}

function fillTransferObject(result, dueDate, transfers, purpose,
        correspPrivacyLevel, ccValue, publicInstruction) {
    var priority = 1;
    for (var i = 0; i < result.length; i++) {
        var transferDueDate = dueDate;
        if (dueDate != "" && dueDate != null) {
            transferDueDate = dueDate.toMSJSON();
        }
        debugger;
        transfers.push({
            CCed : ccValue,
            PublicComment : publicInstruction,
            Comments : "",
            TransferDueDate : transferDueDate,
            Purpose : purpose,
            Priority : priority,
            // RecipientGctId : result[i].GctId,
            RecipientGctId:  result[i].Id,
            RecipientIsContact : result[i].IsContact,
            RecipientIsGroup : result[i].ForGrouping,
            correspPrivacyLevel : correspPrivacyLevel
        });
    }
}

function validFormDirectTransfer(targetEntities, dueDate, purpose) {
    var returnType = true;

    if (targetEntities == '') {
        Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
        returnType = false;
    } else if (dueDate == '') {
        Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
        returnType = false;
    } else if (purpose == '0' || purpose == '') {
        Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
        returnType = false;
    }
    return returnType;
}
function validFormDirectTransfer(targetEntities, dueDate, purpose, priority) {
    var returnType = true;

    if (targetEntities == '') {
        Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
        returnType = false;
    } else if (dueDate == '' && priority != '44') {
        Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
        returnType = false;
    } else if (purpose == '0' || purpose == '') {
        Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
        returnType = false;
    }
    return returnType;
}

function changeNodeCounterInDelegationTree() {
    $
            .ajax(
                    {
                        url : document.getElementById("ActionsUrlHidden").value
                                + 'ContactsThoseDelegateYou&token='
                                + document.getElementById("TokenHidden").value,
                    // cache: false
                    })
            .then(
                    function(contacts) {
                        for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
                            var delegatedId = contacts[contactsIndex].GctId;
                            window.parent.parent.RefreshDelegationTree(
                                    delegatedId, $("#delegatedDeprtmentHidden")
                                            .val());
                        }
                    });
}
// mfd - get dynamic template
var dynamicTemplateArray = "";
var migratedTemplateName = "";
function dynamicTemplate() {
    if (dynamicTemplateArray == "") {
        $
                .ajax(
                        {
                            url : document.getElementById("ActionsUrlHidden").value
                                    + 'getDynamicTemplateByCategory&category='
                                    + GetQueryString('DocumentCategoryId')
                                    + '&status=' + GetQueryString('StatusId'),
                            async : false,
                        })
                .then(
                        function(data) {
                            if (data.length > 0) {
                                dynamicTemplateArray = data;
                                if (GetQueryString('DocumentCategoryId')
                                        .toLowerCase() == "internal"
                                        && GetQueryString('StatusId')
                                                .toLowerCase() == "inbox") {
                                    $("li[onclick='dynamicTemplate()']")
                                            .remove();
                                } else {
                                    $("li[onclick='dynamicTemplate()']")
                                            .remove();
                                    if (data.length == 1) {
                                        var menu = "<li onclick='attachTemplate(0)'>"
                                                + "<a><object data='apps/ctsc/images/Resources/PDF.svg' class='iconNoFloat' type='image/svg+xml'></object>"
                                                + "<span>"
                                                + data[0].CategoryName
                                                + "</span></a>" + "</li>";
                                        $(".inbox_Menu .site-toolbar").append(
                                                menu);
                                    } else if (data.length > 0) {
                                        buildDynamicTemplateMenu();
                                        for (var i = 0; i < data.length; i++) {
                                            $(
                                                    "li[onclick='dynamicTemplate()'] ul")
                                                    .append(
                                                            "<li onclick='attachTemplate("
                                                                    + i
                                                                    + ")'><a><span>"
                                                                    + data[i].CategoryName
                                                                    + "</span></a></li>");
                                        }
                                    }
                                }
                            } else {
                                $("li[onclick='dynamicTemplate()']").remove();
                            }
                            // $("li[onclick='dynamicTemplate()']
                            // ul").slideToggle("fast");
                        });
    } else {
        // $("li[onclick='dynamicTemplate()'] ul").show("fast");
    }
}

function attachTemplate(index) {
    try {
        Register();
    } catch (e) {
        Alert(e);
        return;
    }
}

function attachTemplateOnRegister(index) {
    if($('#DocumentCatgeoryHidden').val() == 'Internal_Draft' || $('#DocumentCatgeoryHidden').val() == 'Internal')
    {
        var DocumentId = GetQueryString("DocumentId");
        var TransferId = GetQueryString("TransferId");
        var DocumentCategoryId = GetQueryString("DocumentCategoryId");
        var StatusId = GetQueryString("StatusId");
        var folderView = GetQueryString("FolderView");
        var name = dynamicTemplateArray[index].Name;
        var path = dynamicTemplateArray[index].Path;
        var templateId = dynamicTemplateArray[index].TemplateId;
        var language = $("#language1").val();
        var key = [];
        var value = [];
        var attachIds = [];
        var category = $('#DocumentCatgeoryHidden').val();
        var data = {
            keys : key,
            values : value,
        };
        data = JSON.stringify(data);
        $.ajax({
            url : document.getElementById("ActionsUrlHidden").value
            + 'AttachTemplateToOriginalMail&token='
            + document.getElementById("TokenHidden").value
            + '&templatePath=' + path + '&DocumentId='
            + DocumentId + '&templateName=' + name
            + '&templateId=' + templateId,
            cache : false,
            async : false,
            data : {
                "data" : data
            },
            processData : true
        }).then(function(data) {
            attachIds = data.toString();
        }).fail(function(xhr) {
//      HideMask();frd
        });
        
        var postedData = {
                token : document.getElementById('TokenHidden').value,
                documentId : DocumentId,
                keys : key,
                values : value,
                attachmentIds : attachIds
        };
        postedData = JSON.stringify(postedData);
        $.ajax({
            type : "POST",
            url : document.getElementById("ActionsUrlHidden").value + 'FillManualBookmarks',
            data : {
                "data" : postedData
            },
            dataType : "json",
            async : false,
            processData : true
        })
        .then(
                function(result) {
                    if (openTransferForm == 0) {
                        if (result == "True") {
                            if (directTransferToInternalClicked == 0) {
                                var url = showPage
                                + 'Templates/DocumentMainPage.html&CSRFId=&UseFM=yes&DocumentId='
                                + DocumentId + '&TransferId='
                                + TransferId + '&FolderView='
                                + folderView
                                + '&DocumentCategoryId='
                                + DocumentCategoryId + '&StatusId='
                                + StatusId;
                                window.parent.location = url;
                            }
                        }
                    }
                })
                .fail(
                    function(xhr) {
                        if (openTransferForm == 0) {
                            if (directTransferToInternalClicked == 0) {
                                var url = showPage
                                + 'Templates/DocumentMainPage.html&CSRFId=&UseFM=yes&DocumentId='
                                + DocumentId + '&TransferId='
                                + TransferId + '&FolderView='
                                + folderView + '&DocumentCategoryId='
                                + DocumentCategoryId + '&StatusId='
                                + StatusId;
                                window.parent.location = url;
                            }
                            openTransferForm = 0;
                        }
                    });
    }
}
function attachTemplateWithOutReload(index) {
    if($('#DocumentCatgeoryHidden').val() == 'Internal_Draft' || $('#DocumentCatgeoryHidden').val() == 'Internal')
    {
        var DocumentId = GetQueryString("DocumentId");
        var TransferId = GetQueryString("TransferId");
        var DocumentCategoryId = GetQueryString("DocumentCategoryId");
        var StatusId = GetQueryString("StatusId");
        var folderView = GetQueryString("FolderView");
        var name = dynamicTemplateArray[index].Name;
        var path = dynamicTemplateArray[index].Path;
        var templateId = dynamicTemplateArray[index].TemplateId;
        var language = $("#language1").val();
        var key = [];
        var value = [];
        var attachIds = [];
        var category = $('#DocumentCatgeoryHidden').val();
        $.ajax(
                        {
                            url : document.getElementById("ActionsUrlHidden").value
                                    + 'AttachTemplateToOriginalMail&token='
                                    + document.getElementById("TokenHidden").value
                                    + '&templatePath=' + path + '&DocumentId='
                                    + DocumentId + '&templateName=' + name
                                    + '&templateId=' + templateId,
                            cache : false,
                            async : false,
                        }).then(function(data) {
                    attachIds = data.toString();
                }).fail(function(xhr) {
                    HideMask();
                });
        var postedData = {
            token : document.getElementById('TokenHidden').value,
            documentId : DocumentId,
            keys : key,
            values : value,
            attachmentIds : attachIds
        };
        postedData = JSON.stringify(postedData);
        $.ajax(
                {
                    type : "POST",
                    url : document.getElementById("ActionsUrlHidden").value
                            + 'FillManualBookmarks',
                    data : {
                        "data" : postedData
                    },
                    dataType : "json",
                    processData : true
                }).then(function(result) {
        }).fail(function(xhr) {
        });
    }
}

function convertToInternal() {
    window.parent.ShowConfirmation(resources_ViewMode, resources_DraftToIntConfirmation, function () {
        window.parent.ShowMask();
//        setTimeout(function () {
            directTransferToInternal();
            window.parent.HideMask();
//        },1);
    }, null, true);
}

function buildDynamicTemplateMenu() {
    if ($(".inbox_Menu .site-toolbar").length == -1) {
        $(".inbox_Menu").append(
                "<ul id='site-toolbarId' class='site-toolbar'></ul>");
        $(".inbox_Menu").show();
    }
    var menu = "<li class='has-children' onclick='dynamicTemplate()'>"
            + "<a><span>" + "${tr.dynamicTemplate}"
            + "</span><i class='hasChildrenIcon'></i></a>"
            + "<ul style='top: 42px; display: none;'></ul>" + "</li>";
    $(".inbox_Menu .site-toolbar").append(menu);
}

function transferMeeting(){
    window.parent.ShowMask();
    try {
        Save();
        RegisterDocument();
    } catch (e) {
        Alert(e);
        window.parent.HideMask();
        return;
    }
    window.parent.ShowMask();
    if(validForm){
        $.ajax({
            type : "POST",
            async: false,
            url : document.getElementById("ActionsUrlHidden").value + 'TransferMeeting',
            data : {
                documentId : window.parent.GetQueryString('DocumentId'),
                transferId : window.parent.GetQueryString('TransferId')
            },
            dataType : "json",
            processData : true
        }).then(function(result) {
            window.parent.HideMask();
            if(result.AttendanceRequired==true){
                Alert(resources_PleaseAddAtLeastOneUserToAttendance);
            }else if(result.AgendaRequired==true){
                Alert(resources_PleaseAddAtLeastOneTaskToAgenda);
            }else{
                window.parent.CloseDialog();
                window.parent.parent.CloseDialog();
                window.parent.ReBuildGridInActiveTab();
            }
        }).fail(function(xhr) {
        });
    }else{
        window.parent.HideMask();
    }
}