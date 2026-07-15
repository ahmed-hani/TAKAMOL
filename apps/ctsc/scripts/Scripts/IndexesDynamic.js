var sendingEntities = [];
var receivingEntities = [];

var isRegistered = false;

$('#ActionsUrlHidden').val('CTSC?C=')
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#TransferIdHidden').val(GetQueryString('TransferId'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))


var bookmarkId="";
var attachmentId="";
var openTransferForm = 0;
var AttachemntDescriptionInput="";
var SendingEntityInputId="";
var SendingEntityInputText="";

var RecievingEntityId="";
var RecievingEntityText="";

var SubjectInput="";

var PrivacyEntityInputId="";

var PrivacyEntityInputText="";

var ManagerEntityInputText="";

var PriorityEntityInputId="";
var PriorityEntityInputText="";


var descriptionInput=""


var MultipleEntityHidden_CARBON_COPY="";

var LetterTitleHead="";
var ManagerName="";
var ManagerPost="";
var ManagerDepartment="";



$(document).ready(function () {
	/*
    window.parent.ShowMask();
    ShowHideControls();
    InitializeDatePickers();*/
    BuildMainMenu();
   debugger;
    dynamicTemplate();
   // var d = new Date();
    //d.getTime();
   // var ina = d.getHours() + ':' + d.getMinutes() + ':' + d.getSeconds() + ':' + d.getMilliseconds();
//    BuildBarcode();
    
    /*     $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'Indexes&token=' + document.getElementById("TokenHidden").value
          //  + '&documentId=' + document.getElementById("DocumentIdHidden").value
            + '&transferId=' + document.getElementById("TransferIdHidden").value
            + '&fromInternal=' + $('#FromInternalHidden').val()
            + '&toInternal=' + $('#ToInternalHidden').val()
            + '&showContacts=false',
        cache: false
    }).then(function (data) {

      FillCombos(data);
        FillSendingAndReceivingEntities(data);
        FillMultipleControl(data.CCed, true, 'CarbonCopyInput', 'CarbonCopyIdsHidden', 'CarbonCopyNamesHidden', 'Carbon', 'CarbonCopy');
        if (GetQueryString('OldDocument') != '') {
            FillOldDocumentInfo();
        } else {
            FillForm(data.DocumentInfo);
        }

        DatePickerMinDate(calendarType, calendarLanguage, "DueDateField", $("#DocumentDateField").val());

        var d1 = new Date();
        var out = d1.getHours() + ':' + d1.getMinutes() + ':' + d1.getSeconds() + ':' + d1.getMilliseconds();

        window.parent.HideMask();
        //alert(ina + '-' + out);
      
    }).fail(function (xhr) {
        alert(resources_CallFailed);
    });

    $('#PriorityInput').change(function () {
        FillDueDate();
    });*/
    $('#form1').show();
//    hideUnusedFields(); //Miled
//    SetViewMode();
    $('#2167').hide(); 
    $('#2168').hide();
    $('#3176').hide();
    
//    setTimeout(function () { $("#SendingEntityInput").focus(); $('#2162').hide();}, 300);
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&transferId=' + $('#TransferIdHidden').val() + '&fromWhere=indexesDynamic'
    }).then(function () {
    }).fail(function () {
    });
});


function FillOldDocumentInfo() {
    var from = new Date();
    var to = new Date();
    to.setDate(from.getDate() + 10); // Tue Nov 19 2013 (WRONG!)
    var month = to.getMonth() + 1;
    //var dueDate = to.getDate() + '/' + month + '/' + to.getFullYear();
    $('#DueDateField').val(convertDates('gregorian', calendarType, to.getFullYear(), month, to.getDate()));

    var today = new Date();
    var dd = today.getDate();
    var mm = today.getMonth() + 1; //January is 0!
    var yyyy = today.getFullYear();
    //var currentTime = dd + '/' + mm + '/' + yyyy;
    $('#DocumentDateField').val(convertDates('gregorian', calendarType, yyyy, mm, dd));

    var url = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';
    var data = JSON.stringify({
        documentId: GetQueryString('OldDocument')
    });

    CallWebMethod(url, data, function (data) {
        var senderName = data.GetDocumentByIdResult.Recipient[0].FullName;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            var senderName = data.GetDocumentByIdResult.Recipient[0].FullNameAr;
        }
        $('#SendingEntityInput').val(senderName);
        $('#SendingEntityHidden').val(data.GetDocumentByIdResult.Recipient[0].GctId);

        var receiverName = data.GetDocumentByIdResult.Sender.FullName;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            var receiverName = data.GetDocumentByIdResult.Sender.FullNameAr;
        }

        writeReceivingdiv(receiverName, data.GetDocumentByIdResult.Sender.GctId);

        $('#ReceivingNamesEntityHidden').val(receiverName);
        $('#ReceivingEntityHidden').val(data.GetDocumentByIdResult.Sender.GctId);

        $('#SubjectInput').val(data.GetDocumentByIdResult.Subject);
    }, function (error) { });
 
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
        //var dueDate = to.getDate() + '-' + month + '-' + to.getFullYear();
        $('#DueDateField').val(convertDates('gregorian', calendarType, to.getFullYear(), month, to.getDate()));
    }
}

function InitializeDatePickers() {

    if ($("#ViewModeHidden").val() != 'True' && $("#StatusIdHidden").val() == 'Created') {
        InitializeDatePicker(calendarType, calendarLanguage);
    }
}

function FillCombos(result) {

    var htmlPrivacy = "<option value='0'></option>";
    for (var iPrivacy = 0; iPrivacy < result.PrivacyLevels.length ; iPrivacy++) {

        var privacy = result.PrivacyLevels[iPrivacy].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            privacy = result.PrivacyLevels[iPrivacy].TextAr;
        }
        htmlPrivacy += "<option value=" + result.PrivacyLevels[iPrivacy].Value + ">" + privacy + "</option>";
    }
    $('#PrivacyLevelInput').html(htmlPrivacy);
    $('#PrivacyLevelInput').scombobox();


    var htmlPriority = "<option value='1'></option>";
    for (var iPriority = 0; iPriority < result.Priorties.length ; iPriority++) {
        var priority = result.Priorties[iPriority].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            priority = result.Priorties[iPriority].TextAr;
        }
        htmlPriority += "<option value=" + result.Priorties[iPriority].Value + ">" + priority + "</option>";
    }
    $('#PriorityInput').html(htmlPriority);
    $('#PriorityInput').scombobox();

    var htmlDocumentType = "<option value='0'></option>";
    for (var iDocumentType = 0; iDocumentType < result.DocumentTypes.length ; iDocumentType++) {
        var types = result.DocumentTypes[iDocumentType].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            types = result.DocumentTypes[iDocumentType].TextAr;
        }
        htmlDocumentType += "<option value=" + result.DocumentTypes[iDocumentType].Value + ">" + types + "</option>";
    }
    $('#DocumentTypeInput').html(htmlDocumentType);
    $('#DocumentTypeInput').scombobox();

    var htmlClassification = "<option value='0'></option>";
    for (var iClassification = 0; iClassification < result.Classifications.length ; iClassification++) {
        var classification = result.Classifications[iClassification].Text;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            classification = result.Classifications[iClassification].TextAr;
        }

        htmlClassification += "<option value=" + result.Classifications[iClassification].Value + ">" + classification + "</option>";
    }
    $('#ClassificationInput').html(htmlClassification);
    $('#ClassificationInput').scombobox();

    if ($('#DocumentCatgeoryHidden').val() == 11 || $('#DocumentCatgeoryHidden').val() == 12) {
        var bhtmlBoadCast = "<option value='0'></option>";
        for (var iBoadCast = 0; iBoadCast < result.BroadCastTypes.length ; iBoadCast++) {
            var broadcast = result.BroadCastTypes[iBoadCast].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                broadcast = rresult.BroadCastTypes[iBoadCast].TextAr;
            }
            bhtmlBoadCast += "<option value=" + result.BroadCastTypes[iBoadCast].Value + ">" + broadcast + "</option>";
        }
        $('#BroadCastTypeInput').html(bhtmlBoadCast);
        $('#BroadCastTypeInput').scombobox();
    }

    if ($("#ViewModeHidden").val() == 'True' || $("#StatusIdHidden").val() != 'Created') {
        $('.scombobox-display').prop("disabled", true);

    } else {
        var tags = [];
        for (var i = 0; i < result.Tags.length; i++) {

            var obj = { "value": result.Tags[i].toString().replace(' ', ''), "text": result.Tags[i] };
            tags.push(obj);
        }
        $('#TagsInput').autocomplete({
            lookup: tags,
            onSelect: function (suggestion) {
                if ($('#TagsValuesHidden').val().toString().split(',').contains(suggestion.text) == false) {
                    if ($('#TagsValuesHidden').val() == '') {
                        $('#TagsValuesHidden').val(suggestion.text);
                    } else {
                        $('#TagsValuesHidden').val($('#TagsValuesHidden').val() + ',' + suggestion.text);
                    }
                    writediv(suggestion.value, suggestion.text, 'DivTagsDiv', 'TagsValuesHidden', 'Tag');
                }
                $('#TagsInput').val('');
            }
        });
    }
}

$('#TagsInput').keypress(function (e) {
    ResizeTagsInputBox();
});

function FillSendingAndReceivingEntities(data) {
    sendingEntities = data.SendingEntities;
    receivingEntities = data.ReceivingEntities;
    var dataSetReceivingEntity = [];
    if(GetQueryString('DocumentCategoryId') != "Outgoing"){
    	for (var i = 0; i < receivingEntities.length ; i++) {
    		if (receivingEntities[i].Disabled == 'false') {
    			if (receivingEntities[i].ForGrouping != 'true' && receivingEntities[i].IsCustomStructure != 'true') {
    				var name = receivingEntities[i].FullName;
    				if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
    					name = receivingEntities[i].FullNameAr;
    				}
    				if ($('#StructureGcIdHidden').val() == receivingEntities[i].GctId.toString()) {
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
    	}
    	else {
    		if ($('#DocumentCatgeoryHidden').val() == '13') {
    			FillMultipleReceivingControl(data.CurrentStructureContacts, true);
    		} else {
    			FillInternalReceivingEntityCombo(dataSetReceivingEntity);
    		}
    	}
    }
    else{
    	FillSendingEntityCombo(data.SendingEntities);
    	if ($('#ToInternalHidden').val() == 'False') {
    		FillMultipleReceivingControl(receivingEntities, false);
    		FillInternalInput(receivingEntities, 'ReceivingEntityInput', 'ReceivingEntityHidden', 'ReceivingNamesEntityHidden');
    	}
    	else {
    		if ($('#DocumentCatgeoryHidden').val() == '13') {
    			FillMultipleReceivingControl(data.CurrentStructureContacts, true);
    		} else {
    			FillInternalReceivingEntityCombo(receivingEntities);
    		}
    	}
    }
    
}

function FillSendingEntityCombo(result) {
    var dataSetSendingEntity = [];
    for (var i = 0; i < result.length ; i++) {
    	if(GetQueryString('DocumentCategoryId')=="Internal"){
    		if(result[i].Type == "Role"){
    			if (result[i].ForGrouping != 'true' && result[i].IsCustomStructure != 'true') {
    				
    				var name = result[i].FullName;
    				if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
    					name = result[i].FullNameAr;
    				}
    				var obj = { value: name, data: result[i].GctId.toString() };
    				dataSetSendingEntity.push(obj);
    			}
    		}
    	}
    	else
    		{
    			if (result[i].ForGrouping != 'true' && result[i].IsCustomStructure != 'true') {
	    			var name = result[i].FullName;
	    			if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
	    				name = result[i].FullNameAr;
	    			}
	    			var obj = { value: name, data: result[i].GctId.toString() };
	    			dataSetSendingEntity.push(obj);
    			}	
    		}
    }
    $('#SendingEntityInput').autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            $('#SendingEntityHidden').val(suggestion.data);
        }
    });
    $("#SendingEntityInput").on("input", function (val) {
        if ($(this).val() === "") {
            $('#SendingEntityHidden').val('');
        }
    });
}


function FillInternalInput(result, input, hidden, NamesHidden) {
    var dataSetSendingEntity = [];
    for (var i = 0; i < result.length ; i++) {
        if (result[i].IsContact != 'true') {
            if (result[i].ForGrouping != 'true' && result[i].IsCustomStructure != 'true') {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    name = result[i].FullNameAr;
                }
                if ($('#StructureGcIdHidden').val() == result[i].GctId.toString()) {
                    $('#' + hidden).val(result[i].GctId);
                    if (NamesHidden != '') {
                        $('#' + NamesHidden).val(name);
                    }
                    $('#' + input).val(name);
                }
                var obj = { value: name, data: result[i].GctId.toString() };
                dataSetSendingEntity.push(obj);
            }
        }
    }
    $('#' + input).autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            $('#' + hidden).val(suggestion.data);
            if (NamesHidden != '') {
                $('#' + NamesHidden).val(suggestion.value);
            }

        }
    });
}

function FillInternalReceivingEntityCombo(result) {

    if ($('#FromInternalHidden').val() == 'False') {
        FillInternalInput(result, 'ReceivingEntityInput', 'ReceivingEntityHidden', 'ReceivingNamesEntityHidden');
    } else {
        FillMultipleReceivingControl(result, false);
    }
}

function writeReceivingdiv(text, value) {
    writediv(text, value, 'container', 'ReceivingEntityHidden', 'Receiving');
}

function FillMultipleControl(result, showUsers, control, hiddenValue, hiddenName, prefix, container) {
    if (showUsers == null) {
        showUsers = false;
    }
    var dataSetSendingEntity = [];
    if (showUsers) {
        for (var i = 0; i < result.length; i++) {
            if (result[i].ForGrouping != 'true' && result[i].IsCustomStructure != 'true') {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    name = result[i].FullNameAr;
                }
                var obj = { "value": name, "text": result[i].GctId.toString()};
                dataSetSendingEntity.push(obj);
            }
        }
    } else {
        for (var j = 0; j < result.length; j++) {
            if (result[j].IsContact != 'true') {
                if (result[j].ForGrouping != 'true' && result[j].IsCustomStructure != 'true') {
                    var name = result[j].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        name = result[j].FullNameAr;
                    }
                    var objStruct = { "value": name, "text": result[j].GctId.toString() };
                    dataSetSendingEntity.push(objStruct);
                }
            }
        }
    }
    $('#' + control).autocomplete({
        lookup: dataSetSendingEntity,
        onSelect: function (suggestion) {
            if ($('#' + hiddenValue).val().toString().split(',').contains(suggestion.text) == false) {
                if ($('#' + hiddenValue).val() == '') {
                    $('#' + hiddenValue).val(suggestion.text);
                    $('#' + hiddenName).val(suggestion.value);
                } else {
                    $('#' + hiddenValue).val($('#' + hiddenValue).val() + ',' + suggestion.text);
                    $('#' + hiddenName).val($('#' + hiddenName).val() + '/' + suggestion.value);
                }
                writediv(suggestion.value, suggestion.text, container, hiddenValue, prefix);
            }
            $('#' + control).val('');
        }
    });


}

function FillMultipleReceivingControl(result, showUsers) {
    FillMultipleControl(result, showUsers, 'MultipleReceivingEntityInput', 'ReceivingEntityHidden', 'ReceivingNamesEntityHidden', 'Receiving', 'container');
}

function FillForm(data) {
	/*
    if (data.ReferenceNumber != '' && data.ReferenceNumber != null) 
    {
    	
    	document.getElementById("correspondence_form").contentDocument.getElementById("REFERENCE_NUMBER").value = data.ReferenceNumber;
//    	$('#REFERENCE_NUMBER').val(data.ReferenceNumber);
    }*/
    if (data.Sender.FullName != null) 
    {
    	if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
    		$('#SendingEntityInput').val(data.Sender.FullNameAr);
    	}
    	else
		{
    		$('#SendingEntityInput').val(data.Sender.FullName);
		}
        $('#SendingEntityHidden').val(data.Sender.GctId);
    } 
    else {
        if ($('#DocumentCatgeoryHidden').val() != 'Incoming') {
            if ($('#DelegatedUserStcGtIdHidden').val() != '') {
                $('#SendingEntityInput').val($('#DelegatedUserStcNameHidden').val());
                $('#SendingEntityHidden').val($('#DelegatedUserStcGtIdHidden').val());
            } else {
                $('#SendingEntityInput').val($('#StructureNameHidden').val());
                $('#SendingEntityHidden').val($('#StructureGcIdHidden').val());
            }

        }
    }
    FillFilingPlan(data.FillingPlanId, data.FillingPlan);
    if (data.Recipient != 'null') {
        if ($('#FromInternalHidden').val() == 'False' && data.Recipient[0].FullName != '') {
            $('#ReceivingEntityInput').val(data.Recipient[0].FullName);
            $('#ReceivingNamesEntityHidden').val(data.Recipient[0].FullName);
            $('#ReceivingEntityHidden').val(data.Recipient[0].GctId);
        } else {
            if ($("#ViewModeHidden").val() != 'True' && $("#StatusIdHidden").val() == 'Created') {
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

    if (data.CCed != null && $("#ViewModeHidden").val() != 'True' && $("#StatusIdHidden").val() == 'Created') {
    	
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
            writediv(name, data.CCed[iCCed].GctId, 'CarbonCopy', 'CarbonCopyIdsHidden', 'Carbon');
        }
        if (names != '') {
            $('#CarbonCopyNamesHidden').val(namesCCed);
            $('#CarbonCopyIdsHidden').val(idsCCed);
        }
    }


    if (data.ReceipientDesignatedPersons != null && $("#ViewModeHidden").val() != 'True' && $("#StatusIdHidden").val() == 'Created') {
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
                receipientIds = receipientIds + '/' + data.ReceipientDesignatedPersons[iRecipient].GctId;
            }
            writediv(name, data.ReceipientDesignatedPersons[iRecipient].GctId, 'ReceiverDiv', 'ReceiverHidden', 'RecDesi', '/');
        }
        $('#ReceiverInput').val(receipientNames);
        $('#ReceiverHidden').val(receipientIds);

    }

    if (data.SenderDesignatedPersons != null && $("#ViewModeHidden").val() != 'True' && $("#StatusIdHidden").val() == 'Created') {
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
        $("#PriorityInput select.inputWithAction option[value=" + data.PriorityId + "]").attr("selected", true);
        $("#PriorityInput input.scombobox-value").attr("value", data.PriorityId);
        $("#PriorityInput input.scombobox-display").val($('#PriorityInput').find(":selected").text());
    }
    if (data.PrivacyLevel != null) {
        $("#PrivacyLevelInput select.inputWithAction option[value=" + data.PrivacyLevel + "]").attr("selected", true);
        $("#PrivacyLevelInput input.scombobox-value").attr("value", data.PrivacyLevel);
        $("#PrivacyLevelInput input.scombobox-display").val($('#PrivacyLevelInput').find(":selected").text());
    } else {
        $("#PrivacyLevelInput select.inputWithAction option[value=" + $('#ContactPrivacyHiddenden').val() + "]").attr("selected", true);
        $("#PrivacyLevelInput input.scombobox-value").attr("value", $('#ContactPrivacyHiddenden').val());
        $("#PrivacyLevelInput input.scombobox-display").val($('#PrivacyLevelInput').find(":selected").text());

    }

    if (data.DocumentType != null) {
        $("#DocumentTypeInput select.inputWithAction option[value=" + data.DocumentType + "]").attr("selected", true);
        $("#DocumentTypeInput input.scombobox-value").attr("value", data.DocumentType);
        $("#DocumentTypeInput input.scombobox-display").val($('#DocumentTypeInput').find(":selected").text());
    }
    if (data.Classification != null) {
        $("#ClassificationInput select.inputWithAction option[value=" + data.Classification + "]").attr("selected", true);
        $("#ClassificationInput input.scombobox-value").attr("value", data.Classification);
        $("#ClassificationInput input.scombobox-display").val($('#ClassificationInput').find(":selected").text());
    }
    if (data.DocumentDate != null && data.DocumentDate != "") {
        var documentDateField = new Date(data.DocumentDate.replace(/-/g, "/"));
        var dd = documentDateField.getDate();
        var mm = documentDateField.getMonth() + 1;
        var yyyy = documentDateField.getFullYear();
        $('#DocumentDateField').val(convertDates('gregorian', calendarType, yyyy, mm, dd));//dd + '/' + mm + '/' + yyyy);
        $('#DocumentDateField').trigger("change");
    } else {
        var today = new Date();
        var dd = today.getDate();
        var mm = today.getMonth() + 1; //January is 0!
        var yyyy = today.getFullYear();
        var currentTime = dd + '/' + mm + '/' + yyyy;
        $('#DocumentDateField').val(convertDates('gregorian', calendarType, yyyy, mm, dd));//currentTime);
        $('#DocumentDateField').trigger("change");
    }

    if (data.DueDate != null && data.DueDate != "") {
        var date = new Date(data.DueDate.replace(/-/g, "/"));//.toString("dd-MM-yyyy");
        var dd = date.getDate();
        var mm = date.getMonth() + 1;
        var yyyy = date.getFullYear();
        $('#DueDateField').val(convertDates('gregorian', calendarType, yyyy, mm, dd));
        $('#DueDateField').trigger("change");
    } else {
        var from = new Date();
        var to = new Date();
        to.setDate(from.getDate() + 10); // Tue Nov 19 2013 (WRONG!)
        var month = to.getMonth() + 1;
        //var dueDate = to.getDate() + '/' + month + '/' + to.getFullYear();
        $('#DueDateField').val(convertDates('gregorian', calendarType, to.getFullYear(), month, to.getDate()));
        $('#DueDateField').trigger("change");
    }
    if (data.ExternalReferenceDate != null && data.ExternalReferenceDate != "") {
        var date = new Date(data.ExternalReferenceDate.replace(/-/g, "/"));//.toString("dd-MM-yyyy");
        var dd = date.getDate();
        var mm = date.getMonth() + 1;
        var yyyy = date.getFullYear();
        $('#ExternalReferenceDate').val(convertDates('gregorian', calendarType, yyyy, mm, dd));
        $('#ExternalReferenceDate').trigger("change");
    } else {
        var from = new Date();
        var to = new Date();
        to.setDate(from.getDate() + 10); // Tue Nov 19 2013 (WRONG!)
        var month = to.getMonth() + 1;
        //var dueDate = to.getDate() + '/' + month + '/' + to.getFullYear();
        $('#ExternalReferenceDate').val(convertDates('gregorian', calendarType, to.getFullYear(), month, to.getDate()));
        $('#ExternalReferenceDate').trigger("change");
    }

    if (data.Tags != '' && data.Tags != null) {
        $('#TagsValuesHidden').val(data.Tags);
        var tags = data.Tags.split(',');
        for (var iTag = 0; iTag < tags.length; iTag++) {
            if (tags[iTag] != '') {
                writediv(tags[iTag].toString().replace(' ', ''), tags[iTag], 'DivTagsDiv', 'TagsValuesHidden', 'Tag');
            }
        }
    }

    $('#BodyInput').val(data.Body);
    $('#NoteInput').val(data.Note);
    $('#AttachedContentInput').val(data.AttachedContent);
    $('#ExternalReferenceInput').val(data.ExternalReference);
    $('#BroadCastReferenceInput').val(data.BroadCastReference);
    if (data.BroadCastType != null) {
        $("#BroadCastTypeInput select.inputWithAction option[value=" + data.BroadCastType + "]").attr("selected", true);
        $("#BroadCastTypeInput input.scombobox-value").attr("value", data.BroadCastType);
        $("#BroadCastTypeInput input.scombobox-display").val($('#BroadCastTypeInput').find(":selected").text());
    }

    if (data.ReferenceNumber != '' && data.ReferenceNumber != null) {
        var url = showPage + 'Barcodes/BarcodePage.html&UseFM=yes&BarcodeText=' + encodeURI(data.ReferenceNumber) + '&CaptionAboveText=' + data.CaptionAbove + '&CaptionBelowText=' + data.CaptionBelow;
        var iframe = document.createElement("iframe");
        iframe.id = "ifr_barcode";
        iframe.name = "ifr_barcode";
        iframe.height = "150px";
        iframe.src = url;
        $('#BarcodeTd').html(iframe);
    }
}

function FillData(jsFunction) {
    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';

    var params = JSON.stringify({
        documentId: $("#DocumentIdHidden").val()
    });

    CallWebMethod(getDocUrl, params, function (data) 
	{
        FillForm(data.GetDocumentByIdResult);
        if (jsFunction != '' && jsFunction != null) {
        	//JMS -- Add Reference Number
        	if(jsFunction.indexOf("LoadViewer"))
        	{
        		var referenceNumber = data.GetDocumentByIdResult.ReferenceNumber;
                var refUpd = jsFunction.substring(0,jsFunction.indexOf("(")+1)+"'"+referenceNumber+"')";
                jsFunction = refUpd+jsFunction.substring(jsFunction.indexOf("(")+2);
        	}
        	//JMS -- Add Reference Number
            eval(jsFunction);
            RefreshTreeMails();
        }
    }, function (error) {
        //Alert("Error on GetDocumentById");
        Alert(resources_AnErrorOccured);
    });

    //$.ajax({
    //    url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentById?documentId=' + document.getElementById("DocumentIdHidden").value,
    //    cache: false
    //}).then(function (data) {
    //    FillForm(data);
    //    if (jsFunction != '' && jsFunction != null) {
    //        eval(jsFunction);
    //    }
    //});

}

function RefreshTreeMails() {
    window.parent.parent.RefreshTree();
    if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
        window.parent.parent.frames[GetQueryString('FrameName')].RebuildGrid();
    }
}

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True' || $("#StatusIdHidden").val() != 'Created') {
    	var htmlName = 'IndexesForm.html';
    	if(GetQueryString('mode') == 'managecorrespondence')
    	{
    		htmlName = 'managecorrespondence.html';
    	}
        BuildMenu(document.getElementById('TokenHidden').value, htmlName, document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    }
}

function ValidateOriginalMail(afterValidation, isWordFile) {
    $.ajax({
      	url: document.getElementById("ActionsUrlHidden").value + 'GetOriginalMail&documentId=' + document.getElementById("DocumentIdHidden").value + '&loadContent=false'
      	}).then(function (data) {
        if (data == null || data === "") {
            Alert(resources_NoOriginalMailFound);
        } else {
            var isValid = true;
            var ext = data.Name.split(".")[data.Name.split(".").length - 1].toLowerCase();
            if(typeof (isWordFile) != "undefined" && isWordFile && ext == "pdf"){
            	// mfd - issue m249
            	//Alert(resources_FileTypeCannotBePreparedForSignTryRestoringOriginalMail);
            	afterValidation();
            	return false;
            }
            // mhd - issue m191 ->
            if (typeof (isWordFile) != "undefined" && isWordFile && (ext == "png" || ext == "jpg" || ext == "jpeg" || ext == "bmp" || ext == "gif")) {
                afterValidation();
				return false;
            }
            // mhd - issue m191 <-
            if (typeof (isWordFile) != "undefined" && isWordFile && ext != "doc" && ext != "docx"/* && ext != "pdf"*/) {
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

    /*if (document.getElementById("SendingEntityHidden").value == '' || document.getElementById("ReceivingNamesEntityHidden").value == '' || document.getElementById("SubjectInput").value == '' || document.getElementById("SubjectInput").value.trim() == '' 
        || document.getElementById("DocumentDateField").value == '' || document.getElementById("DueDateField").value == '' || $('#PrivacyLevelInput').find(":selected").val() == '0' || $('#PriorityInput').find(":selected").val() == '0') {
        Alert(resources_FillMandatoryFields);
        return false;
    }
    if ($('#DocumentCatgeoryHidden').val() == 11 || $('#DocumentCatgeoryHidden').val() == 11) {
        if ($('#BroadCastTypeInput').find(":selected").val() == '' || $('#BroadCastTypeInput').find(":selected").val() == 0) {
            Alert(resources_FillMandatoryFields);
            return false;
        }
    }*/

    return true;
}

function SaveToDraf() {
    /*Save("window.parent.LoadViewer();Alert('" + resources_SuccessfullySaved + "');");*/
	try
	{
        //aaa - issue m72
        sessionStorage.setItem('isDraftSave', true);
		
        Save(onSuccessSave);
		
		$.ajax({
			url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&documentId=" + $('#DocumentIdHidden').val() + '&transferId=' + $('#TransferIdHidden').val() + '&fromWhere=saveToDraft'
		}).then(function () {
		}).fail(function () {
		});
	}
	catch(e)
	{
		Alert(e);
	}
	
}

//skl - issue m485
var registerClicked=0;

function Register() 
{
    //aaa - issue m72
    sessionStorage.setItem('isDraftSave', false);
    
	var actionUrl = "window.parent.LoadViewer();";
	
	//skl - issue m485
	registerClicked= 1;
	
	executeAction(actionUrl, onSuccessReg);
	
	//skl - issue m485
	registerClicked= 0;
}
var prepareForSignatureClicked = 0;//skl - issue m533
//mfd - issue m249
function RegisterBeforePrepareForSignature(){
	prepareForSignatureClicked = 1;//skl - issue m533
	sessionStorage.setItem('isDraftSave', false);
	var actionUrl = "";
	executeAction(actionUrl, onSuccessReg);
	prepareForSignatureClicked = 0;//skl - issue m533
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
var transferClicked = "";
var cancelTransfer = 0;
//skl - issue m493 <-

function Transfer() {
    //aaa - issue m72
    sessionStorage.setItem('isDraftSave', false);
    
    
    
	var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName=' + GetQueryString('FrameName')+'&DocumentIds=' + $('#DocumentIdHidden').val() + '&TransferIds=' + $('#TransferIdHidden').val() + '&StatusIds=' +$('#StatusIdHidden').val() + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
	var actionUrl = "window.parent.LoadViewer();window.parent.OpenWindow('DialogIframe', 'DialogDiv', '" + url + "', 1000, 520, '${tr.Multiple Transfer}', false, false,parent.refreshGrid);";
	
	// skl - issue m493 
	transferClicked = 1;
	
	executeAction(actionUrl,onSuccessReg);
	
	// skl - issue m493 ->
	transferClicked = 0;
    cancelTransfer = 0;
    // skl - issue m493 <-
}
function TransferAll()
{
	transferAllClicked = 1;
	
	Save(onSuccessReg);
	if(cancelTransfer != 1 && (transferAllClicked == 1 || registerConfirm == 1)){
          if(transferAllClicked == 1 && cancelTransfer != 1){
            registerConfirm =1;
          }
		if(!isRegistered)
        {
        	RegisterDocument();
        }
	}
	
	window.ShowMask();
    $.ajax({
        type: "POST",
        async: false,
        url: document.getElementById("ActionsUrlHidden").value + 'transferall&TransferIds=' + $('#TransferIdHidden').val(),
        success: function(retVal) {
            window.HideMask();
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
	transferAllClicked = 0;
    cancelTransfer = 0;
    
    return false;
}
var completeClicked = 0;//skl - issue m529
function Complete() {
    //aaa - issue m72
    sessionStorage.setItem('isDraftSave', false);
    completeClicked = 1; //skl - issue m529
	var actionUrl = "window.parent.CompleteCorrespondence();";
	executeAction(actionUrl);
	completeClicked = 0;//skl - issue m529
}

function executeAction(actionUrl, onSaveSuccess) {
	
	try
	{
		Saves(onSaveSuccess);
		// skl - issue m493 ->
		//if(cancelTransfer != 1 && (transferClicked == 1 || registerConfirm == 1)){
		if((cancelTransfer != 1 && (transferClicked == 1 || registerConfirm == 1)) || completeClicked == 1 || prepareForSignatureClicked == 1 || 1 == 1 ){ //skl- issue m533
			//skl - issue m529 & m533 ->
			 registerConfirm =1;
			if((transferClicked == 1 || prepareForSignatureClicked == 1) && cancelTransfer != 1 ){ 
			//if(transferClicked == 1 && cancelTransfer != 1){
			//skl - issue m533 <-
	            registerConfirm =1;
	          }
	    // skl - issue m493 <-
			if(!isRegistered)
	        {
	        	RegisterDocument();
	        }
			FillData(actionUrl);
		}// skl - issue m493 
	}
	catch(e)
	{
		Alert(e);
	}

}


function GenerateSingle() {
	  ValidateOriginalMail(function () { PrepareForSignature(false) }, true);
   
}
function GenerateMultiple() {
	  ValidateOriginalMail(function () { PrepareForSignature(true) }, true);
}

function PrepareForSignature(generateMultiple) {
	// mfd - issue m249 ->
	RegisterBeforePrepareForSignature();
    if(isRegistered){
	// mfd - issue m249 <-
	    if (IsValidForm()) {
	        var data = PostedData(generateMultiple);
	        if (typeof data == "boolean") {
	            Alert(resources_SelectMultiReceivingEntity);
	        } else {
	            window.parent.ShowMask();
	            // mhd - issue m191 ->
	            //data.generateMultiple = generateMultiple;
	            data = generateMultiple;
	            // mhd - issue m191 <-
	            var postedData = JSON.stringify(data);
	            $.ajax({ 
	            	url: document.getElementById("ActionsUrlHidden").value + 'PrepareForSignatureWithSave&documentId=' + document.getElementById("DocumentIdHidden").value+'&generateMultiple='+postedData
	            	}).then(function (data) {
	                window.parent.HideMask();
	                FillData('');
	                window.parent.LoadViewer();
	                window.parent.RefreshAttachementTree();
	                window.parent.Alert(resources_GeneratedSuccessfully);
	            }).fail(function () {
	                window.parent.HideMask();
	            });
	        }
	    }
    // mfd - issue m249 ->
    }
    // mfd - issue m249 <-
}

function RestoreOriginalMail() {
    ValidateOriginalMail(function () {
        window.parent.ShowMask();
        $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'RestoreOriginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&categoryId=' + document.getElementById("DocumentCatgeoryHidden").value

        }).then(function (result) {
        if (result == 'true') {
                window.parent.LoadViewer();
                window.parent.RefreshAttachementTree(false);
                Alert(resources_SuccessInRestoringOriginalMail);
            } else {
//                Alert(resources_OriginalMailIsntPDF + " " + resources_Or + " " + resources_ItIsSigned);
                Alert(resources_ThisDocumentHasNoEarlierVersion);
            }
            window.parent.HideMask();
        }).fail(function () {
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
	//aaa - issue m80
	/*if(!isRegistered){
		Alert(resources_RegisteredSuccessfully);
    }*/
	//Alert(resources_RegisteredSuccessfully);
	window.frames['correspondence_form'].BuildBarcode(true);
	reloadFrames();
}

function reloadFrames()
{
	document.getElementById('correspondence_form').contentDocument.location.reload(true);
	parent.document.getElementById('ifr_BarcodeTab').contentDocument.location.reload(true);
}

function onError(responseText) {
	Alert(responseText);
}

//skl - issue m485
var registerConfirm = 0;

function Save(onSuccess) {
	Saves(onSuccess);
}

function checkCorrespondence()
{
	var externalReferenceNumber = window.frames['correspondence_form'].document.getElementById("EXTERNAL_REFERENCE").value;
	var EXTERNAL_REF_DATE_HIJRI = window.frames['correspondence_form'].document.getElementById("EXTERNAL_REF_DATE_HIJRI").value;
 	var sendingEntity   = window.frames['correspondence_form'].document.getElementById("SingleEntityInput_SOURCE").value;
    var date = new Date();
	  var currentHijriDate = gregorianHijriConvert( date.getDate(),date.getMonth()+1, date.getFullYear());
	  var hijriYear = currentHijriDate.year;
	  var res; 
	  
	  $.ajax({
		   url: document.getElementById('ActionsUrlHidden').value+"checkDocumentExisting&externalReferenceNumber=" + externalReferenceNumber+ "&EXTERNAL_REF_DATE_HIJRI="+EXTERNAL_REF_DATE_HIJRI+ "&sendingEntity="+sendingEntity+"&hijriYear=" + hijriYear,
		   cache: false,
		   async: false,
		   success: function(data) {
		   res = data
		   }
		  });
	  
	  return res;
}

function Saves(onSuccess)
{
	 try{
		 
	    	if(window.frames['correspondence_form'].document.getElementById('MultipleEntityHidden_CARBON_COPY'))
	    	{
	    		var ccValue = window.frames['correspondence_form'].document.getElementById('MultipleEntityHidden_CARBON_COPY').value;
	        	if( ccValue != null && ccValue != "")
	    		{
	        		window.frames['correspondence_form'].saveCC();
	    		}
	    	}
		    saved = window.frames['correspondence_form'].RECORD.update(onSuccess, onError);
		    //skl - issue m485 ->
		    if(saved == true && registerClicked == 1){
	            registerConfirm=1;
	        } 
		    //skl - issue m485 <-
		    //skl - issue m493 ->
		    if(saved == false){
	            cancelTransfer = 1;
		    }
		    //skl - issue m493 <-
	    }
		catch(e){
		   throw e;
		}	
}

function RegisterDocument() {
	//skl - issue m485 - add "if(registerConfirm == 1){"
	if(registerConfirm == 1){
		var record = window.frames['correspondence_form'].RECORD;
		var referenceNumber = record.fields.REFERENCE_NUMBER.initialValue;
		if(!referenceNumber && "Incoming" == GetQueryString('DocumentCategoryId'))
		{
			var exists = checkCorrespondence();
			if(exists != '0')
			{
				if (confirm(resources_CheckCorrespondence + exists +resources_CheckCorrespondenceCorrespondences) == false) {
			    	 return false;
			    }
			}
		}
		
		var data = new Object();
        functionName = "RegisterDocument";
        data.FolderId = GetQueryString('DocumentId')
        data.registerByStructure = false;
        data.referenceNumber=referenceNumber;
        window.parent.ShowMask();
        $.ajax({
            type: "POST",
            url: document.getElementById("ActionsUrlHidden").value + functionName,
            data: data, 
            processData: true,
            async: false,
            error: function (xhr) {
            }
	    }).then(function (data) {
	        window.parent.HideMask();
	        if (data  == "Error") {
	        	throw new Error(resources_AnErrorOccured);
	
	        } else {
	            isRegistered = true;
	        }
	
	    }).fail(function (xhr) {
	        window.parent.HideMask();
	        throw new Error(resources_SaveFailed);
	    });
	}//skl - issue m485
}


function PostedData(generateMultiple) {}

function ShowHideControls() {
    if ($('#DocumentCatgeoryHidden').val() != 'Incoming') {
        $('#ExternalReferenceTr').hide();
    }

    if ($('#DocumentCatgeoryHidden').val() == 11 || $('#DocumentCatgeoryHidden').val() == 12) {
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
    $('#TagsInput').autocomplete({
        lookup: tags,
        onSelect: function (suggestion) {
            if ($('#TagsValuesHidden').val().toString().split(',').contains(suggestion.text) == false) {
                if ($('#TagsValuesHidden').val() == '') {
                    $('#TagsValuesHidden').val(suggestion.text);
                } else {
                    $('#TagsValuesHidden').val($('#TagsValuesHidden').val() + ',' + suggestion.text);
                }
                writediv(suggestion.value, suggestion.text, 'DivTagsDiv', 'TagsValuesHidden', resources_Tag);
            }
            $('#TagsInput').val('');
        }
    });
}

function remove(id, hidden, prefix) {
	$('#' + prefix + id).remove();
    document.getElementById(hidden).value = document.getElementById(hidden).value.toString().replace(id, '');
}

function writediv(text, value, container, hidden, prefix) {
    if ($('#' + prefix + value).length == 0) {
        var html = "<span class='MultiEntityDiv' id=\"" + prefix + value + "\"><p>" + text;
        if ($("#ViewModeHidden").val() == 'True' || $("#StatusIdHidden").val() != 'Created') {
            html += "</p></span>";
        } else {
            html += "<img id='img_" + prefix + value + "' src='apps/ctsc/images/Resources/DeleteName.svg' /></p></span>";
        }
        //$('#' + container).append(html);
        var containerDiv=document.getElementById(container);
        $(containerDiv).append(html);
        var img_close=document.getElementById('img_' + prefix + value);
        $(img_close).click(function () {
            remove(value, hidden, prefix, frame);
        });
    }
}
function removefromAddressBook(id, hidden, prefix, frame) {
	window.parent.frames['ifr_AttributesTab'].frames[frame].$('#' + prefix + id).remove();
    window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(hidden).value = window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(hidden).value.toString().replace(id, '');
}

function writedivfromAddressBook(text, value, container, hidden, prefix, frame) {
    if (window.parent.frames['ifr_AttributesTab'].frames[frame].$('#' + prefix + value).length == 0) {
        var html = "<span class='MultiEntityDiv' id=\"" + prefix + value + "\"><p>" + text;
        if ($("#ViewModeHidden").val() == 'True' || $("#StatusIdHidden").val() != 'Created') {
            html += "</p></span>";
        } else {
            html += "<img id='img_" + prefix + value + "' src='apps/ctsc/images/Resources/DeleteName.svg' /></p></span>";
        }
        //$('#' + container).append(html);
        var containerDiv=window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById(container);
        $(containerDiv).append(html);
        var img_close=window.parent.frames['ifr_AttributesTab'].frames[frame].document.getElementById('img_' + prefix + value);
        $(img_close).click(function () {
            removefromAddressBook(value, hidden, prefix, frame);
        });
    }
}
function AddSender() {
    if ($('#SendingEntityHidden').val() != '' && $('#SendingEntityHidden').val() != '0') {
        var internal = false;
        if ($('#FromInternalHidden').val().toLowerCase() == 'true') {//internal category
            internal = true;
        }
        var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DesignatedPersonForm.html&UseFM=yes&From=sender&structures=' + $('#SendingEntityHidden').val() + '&Ids=' + $('#SenderHidden').val() + "&isInternal=" + internal;
        url += '&DocumentCategoryId=' + GetQueryString('DocumentCategoryId');
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_DesignatedPerson, false, false);
    } else {
        Alert(resources_SelectSendingEntity);
    }
}

function AddReceiver() {
    if ($('#ReceivingEntityHidden').val() != '' && $('#ReceivingEntityHidden').val() != '0' && $('#ReceivingEntityHidden').val() != ',') {
    	if($('#DocumentCatgeoryHidden').val() == "Incoming" && $('#ReceivingEntityInput').val() == ""){
    		Alert(resources_SelectReceivingEntity);
    	}
    	else {
    		var internal = false;
    		if ($('#ToInternalHidden').val().toLowerCase() == 'true') {//internal category
    			internal = true;
    		}
    		var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DesignatedPersonForm.html&UseFM=yes&From=receiver&structures=' + $('#ReceivingEntityHidden').val() + '&Ids=' + $('#ReceiverHidden').val() + "&isInternal=" + internal;
    		url += '&DocumentCategoryId=' + GetQueryString('DocumentCategoryId'); 
    		window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_DesignatedPerson, false, false);
    	}
    } else {
        Alert(resources_SelectReceivingEntity);
    }
}

function ChooseFillingPlan() {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv',  showPage +'Templates/FillingPlanForm.html&UseFM=yes', 500, 500, resources_ChooseFilingPlan, false, false);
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
        $.ajax({
            type: "POST",
            url: document.getElementById("ActionsUrlHidden").value + 'RegisterDocument',
//            data: postedData,
            data: {"data": postedData},
         //   contentType: "application/json; charset=utf-8",
            dataType: "json",
            processData: true,
            error: function (xhr) {
            }
        }).then(function (result) {
            if (result.DocumentId == 0) {
                window.parent.HideMask();
                Alert(resources_AnErrorOccured);

            } else {
                FillData('window.parent.LoadViewer();');
                window.parent.HideMask();
                ConfirmProceed();
            }
        }).fail(function (xhr) {
            window.parent.HideMask();
            Alert(resources_SaveFailed);
        });
    }
}

function ConfirmProceed() {
    window.parent.Proceed('0');
}

function PrintReceipt() {
    var url = 'ReportViewer.html?ReportName=ReceiptReport&ShowParameter=False&Params=DocumentId=' + $('#DocumentIdHidden').val() + '$ContactGctId=' + $('#ContactGcIdHidden').val() + '$StructureGctId=' + $('#StructureGcIdHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 580, resources_ReceiptForm, false, false);
}

function AddCCed() {
    OpenAddressBook(resources_CarbonCopyAddressBook, true, true, false, true, 'CarbonCopyNamesHidden', 'CarbonCopyIdsHidden', 'CarbonCopy', 'Carbon', true);
}

function AddMultiReceivingEntity() {
    var internal = true;
    if ($('#ToInternalHidden').val() == 'False') {
        internal = false;
    }
    OpenAddressBook(resources_ReceivingEntityAddressBook, false, true, false, internal, 'ReceivingNamesEntityHidden', 'ReceivingEntityHidden', 'container', 'Receiving');

}

function AddSendingEntity() {
    var internal = true;
    if ($('#FromInternalHidden').val() == 'False') {
        internal = false;
    }

    OpenAddressBook(resources_SendingEntityAddressBook, false, false, false, internal, 'SendingEntityInput', 'SendingEntityHidden', '', '');
}

function AddReceivingEntity() {
	var internal = true;
	if(GetQueryString('DocumentCategoryId') == "Outgoing")
		internal = false;
    OpenAddressBook(resources_ReceivingEntityAddressBook, false, false, false, internal, 'ReceivingEntityInput', 'ReceivingEntityHidden', 'ReceivingNamesEntityHidden', '');
}

function ClearMultiSelect(container) {
    $('#' + container).empty();
}

function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) {
	 if (typeof isCarbon == "undefined") {
	        isCarbon = false;
	    }
	    var url = showPage + 'Templates/AddressBookTree.html&UseFM=yes&FrameName=' + window.name + '&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val();
	    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, title, false, false);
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

$('.ContentWithoutToolbar').on('scroll', function (e) {
    $('.autocomplete-suggestions').hide();
    $(".scombobox").scombobox('close');
});

window.onresize = function (event) {
    ResizeRightPanelContent();
};

function ClearMemoReceivingEntity() {
    $('#ReceivingEntityHidden').val('');
    $('#ReceivingNamesEntityHidden').val('');
    $('#container').html('');
}

function AddAllMemoReceivingEntity() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'StructureContacts?token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        if (data != null) {
            for (var i = 0; i < data.length; i++) {
                if ($('#ContactGcIdHidden').val() != data[i].GctId) {
                    var name = data[i].FullName;
                    if ($('#LanguageHidden').val() == 'AR') {
                        name = data[i].FullNameAr;
                    }
                    if ($('#ReceivingEntityHidden').val().toString().split(',').contains(data[i].GctId) == false) {
                        if ($('#ReceivingEntityHidden').val() == '') {
                            $('#ReceivingEntityHidden').val(data[i].GctId);
                            //$('#' + hiddenName).val(value);
                        } else {
                            $('#ReceivingEntityHidden').val($('#ReceivingEntityHidden').val() + ',' + data[i].GctId);
                            //$('#' + hiddenName).val($('#' + hiddenName).val() + '/' + value);
                        }
                    }
                    writeReceivingdiv(name, data[i].GctId);
                }
            }
        }
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function Complete() {
	var actionUrl = "window.parent.SendEntities();";
	executeAction(actionUrl);
}

function assignValuesFromFrame(){
	
	AttachemntDescriptionInput=window.frames['correspondence_form'].$("#ATTACHMENT_DESCRIPTION").val();
	 SendingEntityInputId=window.frames['correspondence_form'].$("#EntityHidden_SOURCE").val();
	 SendingEntityInputText=window.frames['correspondence_form'].$("#SingleEntityInput_SOURCE").val();
	
	 RecievingEntityId=window.frames['correspondence_form'].$('#EntityHidden_TARGET').val();
	 RecievingEntityText=window.frames['correspondence_form'].$("#SingleEntityInput_TARGET").val();
	
	 SubjectInput=window.frames['correspondence_form'].$("#LABEL").val();
	
	 PrivacyEntityInputId=window.frames['correspondence_form'].$('#PRIVACY_real').val();
	
	 PrivacyEntityInputText=window.frames['correspondence_form'].$("#PRIVACY").text();
	
	 ManagerEntityInputText=window.frames['correspondence_form'].$("#MANAGER_ID").text();
	
	 PriorityEntityInputId=window.frames['correspondence_form'].$('#PRIORITY_real').val();
	 PriorityEntityInputText=window.frames['correspondence_form'].$("#PRIORITY").text();
	
	
	 descriptionInput=window.frames['correspondence_form'].$(".note-editable").html();
	
	
	 MultipleEntityHidden_CARBON_COPY=window.frames['correspondence_form'].$('#MultipleEntityHidden_CARBON_COPY_INTERNAL').val();
	
	if($('#DocumentCatgeoryHidden').val() == 'Outgoing'){
		
		 MultipleEntityHidden_CARBON_COPY=window.frames['correspondence_form'].$('#MultipleEntityHidden_CARBON_COPY_EXTERNAL').val();
	}
	
	 LetterTitleHead="dasd";//window.frames['correspondence_form'].$('#LETTER_TITLE_HEAD').val();
	 ManagerName="dasd";//window.frames['correspondence_form'].$('#MANAGER_NAME').val();
	 ManagerPost="dasd";//window.frames['correspondence_form'].$('#MANAGER_POST').val();
	 ManagerDepartment="dasd";//window.frames['correspondence_form'].$('#MANAGER_DEPARTMENT').val();
	
	
	
	
	 if(ManagerName =="" || ManagerName ==null || ManagerName ==undefined){
			
			Alert(resources_ManagerNameEntityismissing);
			return false;
		}else if(ManagerDepartment =="" || ManagerDepartment ==null || ManagerDepartment ==undefined){
			
			Alert(resources_ManagerDepartmentEntityismissing);
			return false;
			
		}else if( ManagerPost =="" || ManagerPost ==null || ManagerPost ==undefined ){
			
			
			Alert(resources_ManagerPostEntityismissing);
			return false;
		}else{
			return true;
		}
	
}





var dynamicTemplateArray = "";
var migratedTemplateName = "";
function dynamicTemplate() {
	if (dynamicTemplateArray == "") {
		debugger;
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
							if (data.length > 0 && GetQueryString('DocumentCategoryId')
									.toLowerCase() == "internal") {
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
									if (data.length == 1 ) {
										var menu = "<li  onclick='attachTemplate(0)'>"
												+ "<a><object data='apps/ctsc/images/Resources/PDF.svg' class='iconNoFloat' type='image/svg+xml'></object>"
												+ "<span>"
												+ data[0].CategoryName
												+ "</span></a>" + "</li>";
									/*	$(".inbox_Menu .site-toolbar").append(
												menu);*/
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
								dynamicTemplateArray = data;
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


function GenerateInternalLetter() {
    //aaa - issue m72
    sessionStorage.setItem('isDraftSave', false);
    
	var url = showPage + 'Templates/TransfersInlineForm2.html&UseFM=yes&FrameName=' + GetQueryString('FrameName')+'&DocumentIds=' + $('#DocumentIdHidden').val() + '&TransferIds=' + $('#TransferIdHidden').val() + '&StatusIds=' +$('#StatusIdHidden').val() + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
	var actionUrl = "window.parent.LoadViewer();window.parent.OpenWindow('DialogIframe', 'DialogDiv', '" + url + "', 1000, 520, '${tr.CreateReply}', false, false,parent.refreshGrid);";
	
	// skl - issue m493 
	transferClicked = 1;
	
	executeAction(actionUrl,onSuccessReg);
	
	// skl - issue m493 ->
	transferClicked = 0;
    cancelTransfer = 0;
    // skl - issue m493 <-
}



function GenerateInternalLetterold()
{
	try {
		var furtherProcess=assignValuesFromFrame();
		if(furtherProcess){
		//Save(onSuccessReg);
		Register();
		attachTemplateOnRegister(0);
		var actionUrl = "window.parent.LoadViewer();";
		FillData(actionUrl);
		}
	} catch (e) {
		Alert(e);
	}
}


function attachTemplateOnRegister(index){
	
	if($('#DocumentCatgeoryHidden').val() == 'Internal_Draft' || $('#DocumentCatgeoryHidden').val() == 'Internal' || $('#DocumentCatgeoryHidden').val() == 'Outgoing')
	{

	
	var DocumentId = GetQueryString("DocumentId");
	var TransferId = GetQueryString("TransferId");
	var DocumentCategoryId = GetQueryString("DocumentCategoryId");
	var StatusId = GetQueryString("StatusId");
	var folderView = GetQueryString("FolderView");
	debugger;
	var name = dynamicTemplateArray[index].Name;
	var path = dynamicTemplateArray[index].Path;

	var templateId = dynamicTemplateArray[index].TemplateId;
	var language = $("#language1").val();
	var key = [];
	var value = [];
	var attachIds = [];
	var category = $('#DocumentCatgeoryHidden').val();
	
	
	
	

	var PrivacyEntityInputTextnew="";
	
	if(PrivacyEntityInputId>1){
		PrivacyEntityInputTextnew=PrivacyEntityInputText; //"${tr.Privacy_text}";
	}

	
	if(PriorityEntityInputId>1){
		
		if(PrivacyEntityInputId>1){
			PrivacyEntityInputTextnew=PrivacyEntityInputTextnew+"/"+PriorityEntityInputText;
		}else{
			
			PrivacyEntityInputTextnew=PriorityEntityInputText;
		}
		
		
	}
	
	var ManagerEntityInputId= "";
	

	if(descriptionInput!=undefined){
	 var descriptionInputarray = descriptionInput.split("<style>"); 
	 
	 if(descriptionInputarray.length>0)
	 descriptionInput=descriptionInputarray[0];
	 else{
		 descriptionInput="";
	 }
	}else{
		 descriptionInput="";
		
	}
	
	
	
	

		
		var documentIdsarray = DocumentId.split(',');
		var transferIdsarray = TransferId.split(',');
	
		  if(dynamicTemplateArray!=""){
			 
          
			 DocumentId          = documentIdsarray[0];
			 TransferId          = transferIdsarray[0];
			    var DocumentCategoryId  = GetQueryString("DocumentCategoryId");
			    var StatusId            = GetQueryString("StatusIds");
			
			    var name = dynamicTemplateArray[0].Name;
			    var path = dynamicTemplateArray[0].Path;
			  
			    var templateId = dynamicTemplateArray[0].TemplateId;
			    var language = $("#LanguageHidden").val();
			   
			   
		  
		
			     
                var data = {};

                var postedData;

                data.token = document.getElementById("TokenHidden").value;
                data.templatePath = path;
                data.DocumentId = DocumentId;
                data.TransferId = TransferId;
                data.templateName = name;
                data.templateId = templateId;
                data.bookmarkId=bookmarkId;
                
                data.attachmentId=attachmentId;
                data.DocumentCategoryId=DocumentCategoryId;
                data.InternalOnsave="yes";
                data.MultipleEntityHidden_CARBON_COPY="";//MultipleEntityHidden_CARBON_COPY;
                
                data.SUBJECT=SubjectInput;
                data.ATTACHMENT_DESCRIPTION="12";//AttachemntDescriptionInput;
                
                data.SENDER_DESC=SendingEntityInputText;
                data.TARGET_DESC=RecievingEntityText;
                data.SENDER_ID=SendingEntityInputId;
                data.TARGET_ID=SendingEntityInputId;//RecievingEntityId;
                data.DESCRIPTION_BODY=descriptionInput;
                data.PRIORITY=PriorityEntityInputText;
                data.PRIVACY=PrivacyEntityInputTextnew;
                
                data.PRIORITY_ID=PriorityEntityInputId;
                data.PRIVACY_ID=PrivacyEntityInputId;
                data.MANAGER_ID=ManagerEntityInputId;
                data.LETTER_TITLE_HEAD=resources_testusman1;//LetterTitleHead;
                data.MANAGER_NAME=resources_testusman2;//ManagerName;
                data.MANAGER_POST=resources_testusman3;//ManagerPost;
                data.MANAGER_DEPARTMENT=resources_testusman4;//ManagerDepartment;
                
                postedData = JSON.stringify(data);
                
		  debugger;
                
    			  var requestUrl = document.getElementById("ActionsUrlHidden").value + 'AttachTemplateToOriginalTransfer';
                    $.ajax({
                        type: "POST",
                        url: requestUrl,
                        async: false,
                        data: {"data" : postedData },
                        processData: true,
                            success: function(result) {
                           
                            	attachmentId = result.attachmentId;
    					    	bookmarkId = result.bookmarkId;
    							if (openTransferForm == 0 && 1==2) {
    								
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
    										window.parent.HideMask();
    									}
    									window.parent.HideMask();
    							}
                     
                        },
                            error: function(xhr) {
                            	if (openTransferForm == 0 && 1==2) {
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
									window.parent.HideMask();
									openTransferForm = 0;
								}
                        }
                    });
             
		  
		  }
		

	
	
	}
}
