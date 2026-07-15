var sendingEntities = [];
var receivingEntities = [];
var isCurrentStructureDefaultSender = null;
var isFileExtensionSupported = false;

$('#ActionsUrlHidden').val('CTSC?C=')
$('#TokenHidden').val("${se.ctsUserId}")
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#TransferIdHidden').val(GetQueryString('TransferId'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
$(document).ready(function () {
    FillFromToInternal();
    ShowMask();
    ShowHideControls();
    InitializeDatePickers();
    BuildMainMenu();
    var d = new Date();
    d.getTime();
    var ina = d.getHours() + ':' + d.getMinutes() + ':' + d.getSeconds() + ':' + d.getMilliseconds();

    $.ajax({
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

        HideMask();
        //alert(ina + '-' + out);
        $('#form1').show();
    }).fail(function (xhr) {
        alert(resources_CallFailed);
    });

    $('#PriorityInput').change(function () {
        FillDueDate();
    });
    
//    hideUnusedFields(); //Miled
    SetViewMode();
    $('#2167').hide(); 
    $('#2168').hide();
    $('#3176').hide();
    setTimeout(function () { $("#SendingEntityInput").focus(); $('#2162').hide();}, 300);
});


function hideUnusedFields()
{
	var categoryId = GetQueryString('DocumentCategoryId');
	if('Incoming' == categoryId)
	{
		$('#SingleReceivingEntity').hide();
//		$('#MultiReceivingEntity').hide();
		$('#SenderTr').hide();
		$('#ReceivererTr').hide();
		$('#TrCarbonCopy').hide();
		$('#TrCarbonCopyList').hide();
		$('#archivePlan').hide();
		$('#note').hide();
		$('#comment').hide();
	}
	else if('Outgoing'== categoryId)
	{
		$("#SingleReceivingEntity").prop("readonly", true);
		$('#SenderTr').hide();
		$('#dueDateField').hide();
		$('#ReceivererTr').hide();
		$('#TrCarbonCopy').hide();
		$('#TrCarbonCopyList').hide();
		$('#archivePlan').hide();
		$('#note').hide();
		$('#comment').hide();
		$('#Description').hide();
		
	}
	else if('Internal' == categoryId)
		{
			$('#SingleReceivingEntity').hide();
			$('#MultiReceivingEntity').hide();
			$('#container').hide();
			$('#SenderTr').hide();
			$('#ReceivererTr').hide();
			$('#TrCarbonCopy').hide();
			$('#TrCarbonCopyList').hide();
			$('#archivePlan').hide();
			$('#note').hide();
			$('#comment').hide();
		}
	if("Incomming" != categoryId){
		$('#ExternalReferenceDateField').hide();
		$("#AttachedContentTr").hide();
	}

}

 function FillFromToInternal()
{
	var categoryId = GetQueryString('DocumentCategoryId');
	if(categoryId == 'Incoming')
	{
		$('#FromInternalHidden').val('False');
		$('#ToInternalHidden').val('True');
        $('#MultiReceivingEntity').hide();
        $('#container').hide();
	}else
		if(categoryId == 'Outgoing')
		{
			$('#FromInternalHidden').val('True');
			$('#ToInternalHidden').val('False');
//	        $('#SingleReceivingEntity').hide(); 
	        $("#SendingEntityInput").prop("readonly", true);
	        $("#SendingEntityInput").prop("style", "background-color: transparent;");
			$("#AddSendingEntityBtn").hide();
			$("#MultiReceivingEntity").hide();
			$("#container").hide();
		}else
			{
				$('#FromInternalHidden').val('True');
				$('#ToInternalHidden').val('True');
		        $('#SingleReceivingEntity').hide();
			}
	
}									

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
        $("#PrivacyLevelInput select.inputWithAction option[value=" + data.GetDocumentByIdResult.PrivacyLevel + "]").attr("selected", true);
        $("#PrivacyLevelInput input.scombobox-value").attr("value", data.GetDocumentByIdResult.PrivacyLevel);
        $("#PrivacyLevelInput input.scombobox-display").val($('#PrivacyLevelInput').find(":selected").text());

        $("#PriorityInput select.inputWithAction option[value=" + data.GetDocumentByIdResult.PriorityId + "]").attr("selected", true);
        $("#PriorityInput input.scombobox-value").attr("value", data.GetDocumentByIdResult.PriorityId);
        $("#PriorityInput input.scombobox-display").val($('#PriorityInput').find(":selected").text());
    }, function (error) { });

    //$.ajax({
    //    url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentById?documentId=' + GetQueryString('OldDocument')
    //}).then(function (data) {
    //    var senderName = data.Recipient[0].FullName;
    //    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
    //        var senderName = data.Recipient[0].FullNameAr;
    //    }
    //    $('#SendingEntityInput').val(senderName);
    //    $('#SendingEntityHidden').val(data.Recipient[0].GctId);

    //    var receiverName = data.Sender.FullName;
    //    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
    //        var receiverName = data.Sender.FullNameAr;
    //    }

    //    writeReceivingdiv(receiverName, data.Sender.GctId);

    //    $('#ReceivingNamesEntityHidden').val(receiverName);
    //    $('#ReceivingEntityHidden').val(data.Sender.GctId);

    //    $('#SubjectInput').val(data.Subject);
    //});
}

function SetViewMode() {

    if ($("#ViewModeHidden").val() == 'True' || $("#StatusIdHidden").val() != 'Created') {
        SetReadOnly();
        $("#DocumentDateField").prop("readonly", true);
        $("#DueDateField").prop("readonly", true);
        $("#TagsInput").prop("readonly", true);


        $("#SubjectInput").prop("readonly", true);
        $("#BodyInput").prop("readonly", true);
        $("#NoteInput").prop("readonly", true);
        $("#CommentInput").prop("readonly", true);
        $("#ExternalReferenceInput").prop("readonly", true);
        $('#tb_Actions').hide();

        $('#MultiReceivingEntity').hide();
        $('#MultiReceivingContainer').hide();
        $('#container').hide();
        $('#SingleReceivingEntity').hide();
        $('#SendingEntityTr').hide();

        $('#SenderTr').hide();
        $('#ReceivererTr').hide();
        $('#TrCarbonCopy').hide();
        $('#TrCarbonCopyList').hide();

        $("#fillingPlanAction").hide();
        $("#addTagsAction").hide();
        $("#addFillingPlan").hide();
        $("#clearFillingPlan").hide();


    }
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
        //    //$("#DueDateField").datepicker({
        //    //    changeMonth: true,
        //    //    changeYear: true,
        //    //    //give date range here
        //    //    minDate: 0,
        //    //    //maxDate: "+1M +10D",
        //    //    //format date here
        //    //    dateFormat: 'dd-mm-yy'
        //    //});

        //    //$("#DocumentDateField").datepicker({
        //    //    changeMonth: true,
        //    //    changeYear: true,
        //    //    //give date range here
        //    //    minDate: 0,
        //    //    //maxDate: "+1M +10D",
        //    //    //format date here
        //    //    dateFormat: 'dd-mm-yy'
        //    //});
        //    var cal = $.calendars.instance(calendarType, calendarLanguage);
        //    if (calendarLanguage == "en") {
        //        calendarLanguage = '';
        //        cal = $.calendars.instance(calendarType);
        //    }
        //    $("#DueDateField").calendarsPicker({ calendar: cal });

        //    $("#DocumentDateField").calendarsPicker({ calendar: cal });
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
    if (data.ReferenceNumber != '' && data.ReferenceNumber != null) {
        //if ($('#2099').length > 0) {
        //    $('#2099').hide();
        //}
        $('#BarCodeButton').css('display', 'block');
    }
    if (data.Sender.FullName != null) {
        $('#SendingEntityInput').val(data.Sender.FullName);
        if (calendarLanguage == "ar") {
            $('#SendingEntityInput').val(data.Sender.FullNameAr);
        }
        $('#SendingEntityHidden').val(data.Sender.GctId);
    } else {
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
            if (calendarLanguage == "ar") {
                $('#ReceivingEntityInput').val(data.Recipient[0].FullNameAr);
                $('#ReceivingNamesEntityHidden').val(data.Recipient[0].FullNameAr);
            }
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

    CallWebMethod(getDocUrl, params, function (data) {
        FillForm(data.GetDocumentByIdResult);
        if (jsFunction != '' && jsFunction != null) {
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
        BuildMenu(document.getElementById('TokenHidden').value, 'IndexesForm.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    }
}

function ValidateOriginalMail(afterValidation, isWordFile) {
    $.ajax({
      	url: document.getElementById("ActionsUrlHidden").value + 'GetOriginalMail&documentId=' + document.getElementById("DocumentIdHidden").value + '&loadContent=false',
        cache: false,
        error: function (fail) {
            Alert(resources_CallFailed);
        }
      	}).then(function (data) {
        if (data == null || data === "") {
            Alert(resources_NoOriginalMailFound);
        } else {
            var isValid = true;
            var ext = data.Name.split(".")[data.Name.split(".").length - 1].toLowerCase();
            if(typeof (isWordFile) != "undefined" && isWordFile && ext == "pdf"){
            	Alert(resources_FileTypeCannotBePreparedForSignTryRestoringOriginalMail);
            	return false;
            }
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

    if (document.getElementById("SendingEntityHidden").value == '' || document.getElementById("ReceivingNamesEntityHidden").value == '' || document.getElementById("SubjectInput").value == '' || document.getElementById("SubjectInput").value.trim() == '' 
        || document.getElementById("DocumentDateField").value == '' || document.getElementById("DueDateField").value == '' || $('#PrivacyLevelInput').find(":selected").val() == '0' || $('#PriorityInput').find(":selected").val() == '0') {
        Alert(resources_FillMandatoryFields);
        return false;
    }
    if ($('#DocumentCatgeoryHidden').val() == 11 || $('#DocumentCatgeoryHidden').val() == 11) {
        if ($('#BroadCastTypeInput').find(":selected").val() == '' || $('#BroadCastTypeInput').find(":selected").val() == 0) {
            Alert(resources_FillMandatoryFields);
            return false;
        }
    }

    return true;
}

function SaveToDraf() {
    Save(false, "window.parent.LoadViewer();Alert('" + resources_SuccessfullySaved + "');");
}

function Register() {

    if (IsValidForm()) {
        Save(true, "window.parent.LoadViewer();Alert(resources_RegisteredSuccessfully);");
    }
}

function SendToReceivingEntity() {
    if (IsValidForm()) {
        Save(true, "window.parent.SendEntities();");
    }
}

function InternalBoradCast() {
    if (IsValidForm()) {
        Save(true, "window.parent.InternalBoradCast();");
    }
}

function Transfer() {
    if (IsValidForm()) {
        var url = showPage + 'Templates/TranfersForm.html&UseFM=yes&FrameName=' + GetQueryString('FrameName') +'&DocumentId=' + $('#DocumentIdHidden').val() + '&TransferId=' + $('#TransferIdHidden').val() + '&StatusId=' + +$('#StatusIdHidden').val() + '&CategoryId=' + $('#DocumentCatgeoryHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
        Save(true, "window.parent.LoadViewer();window.parent.OpenWindow('DialogIframe', 'DialogDiv', '" + url + "', 750, 520,'"+ tr_MultipleTransfer +"', false, false);");
    }
}

function Complete() {
    if (IsValidForm()) {
        Save(true, "window.parent.CompleteCorrespondence();");
    }
}

function GenerateSingle() {
	  ValidateOriginalMail(function () { PrepareForSignature(false) }, true);
   
}
function GenerateMultiple() {
	  ValidateOriginalMail(function () { PrepareForSignature(true) }, true);
}

function PrepareForSignature(generateMultiple) {
    if (IsValidForm()) {
        var data = PostedData(generateMultiple);
        if (typeof data == "boolean") {
            Alert(resources_SelectMultiReceivingEntity);
        } else {
            window.parent.ShowMask();
            data.generateMultiple = generateMultiple;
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

function Save(register, jsFunctionName) {

    var functionName = 'SaveDocument';
    var data = PostedData();
    if (typeof data != "boolean") {
        if (register) {
            functionName = "RegisterDocument";
            data.registerByStructure = false;
        }
        var postedData = JSON.stringify(data);
        window.parent.ShowMask();
        $.ajax({
            type: "POST",
            url: document.getElementById("ActionsUrlHidden").value + functionName,
        data: {"data": postedData},
//        contentType: "application/json; charset=utf-8",
            dataType: "json",
            processData: true,
            error: function (xhr) {
            }
        }).then(function (data) {
            window.parent.HideMask();
            if (data.DocumentId == 0) {
                Alert(resources_AnErrorOccured);

            } else {
                FillData(jsFunctionName);
                var iframes = window.top.frames;
        		for(var i = 0; i < iframes.length; i++){
        			
        				try{
        					iframes[i].RebuildGrid();
        				}catch (err){
//        					console.log(err)
        				}
        		}
            }

        }).fail(function (xhr) {
            window.parent.HideMask();
            Alert(resources_SaveFailed);

        });
    }
}

function PostedData(generateMultiple) {
    var receipients = [];

    var ids = document.getElementById("ReceivingEntityHidden").value.toString().split(',');

    if($("#DocumentDateField").val()==""){
    	Alert(resources_InvalidDateFormat);
    }
    else{
    	var gregorianDocumentDate = convertDates(calendarType, 'gregorian', $("#DocumentDateField").val().split("/")[2], $("#DocumentDateField").val().split("/")[1], $("#DocumentDateField").val().split("/")[0]);
    	var documentDate = new Date(gregorianDocumentDate.split("/")[2], gregorianDocumentDate.split("/")[1] - 1, gregorianDocumentDate.split("/")[0]);
    }

    if($("#DueDateField").val()==""){
    	Alert(resources_InvalidDateFormat);
    }
    else{
	    var gregorianDueDate = convertDates(calendarType, 'gregorian', $("#DueDateField").val().split("/")[2], $("#DueDateField").val().split("/")[1], $("#DueDateField").val().split("/")[0]);
	    var dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
    }
    
    if (document.getElementById("ReceivingEntityHidden").value != '') {
        for (var i = 0; i < ids.length; i++) {
            if (ids[i] != '') {
                var obj = { GctId: ids[i] };
                receipients.push(obj);
            }
        }
    }
    if (typeof generateMultiple != "undefined") {
        if (generateMultiple && receipients.length < 2) {
            Alert(resources_SelectMultiReceivingEntity);
            return false;
        }
    }
    var documentInfo = {
        DocumentId: document.getElementById("DocumentIdHidden").value,
        Category: document.getElementById("DocumentCatgeoryHidden").value,
        PriorityId: $('#PriorityInput').find(":selected").val(),
        Subject: document.getElementById("SubjectInput").value,
        AttachedContent: document.getElementById("AttachedContentInput").value,
        Comments: document.getElementById("CommentInput").value,
        PrivacyLevel: $('#PrivacyLevelInput').find(":selected").val(),
        DocumentType: $('#DocumentTypeInput').find(":selected").val(),
        Classification: $('#ClassificationInput').find(":selected").val(),
        Tags: document.getElementById("TagsValuesHidden").value,
        Note: $('#NoteInput').val(),
        Body: $('#BodyInput').val(),
        BroadCastReference: $('#BroadCastReferenceInput').val(),
        BroadCastType: $('#BroadCastTypeInput').find(":selected").val(),
        ExternalReferenceDate:$('#ExternalReferenceDate').val(),

    };
    if ($('#FilingPlanHidden').val() != '') {
        documentInfo.FillingPlanId = $('#FilingPlanHidden').val();
        documentInfo.FillingPlan = $('#FilingPlanInput').val().replace(/\//g, "#");
        //documentInfo.FillingPlan = $('#CabinetInput').val() + '#' + $('#ShelveInput').val() + '#' + $('#BoxInput').val() + '#' + $('#BinderInput').val();
    }
    if (document.getElementById("SenderHidden").value != '') {
        var gctId = document.getElementById("SenderHidden").value;
        if (gctId.indexOf(',') > -1) {
            gctId = gctId.split(',')[0];
        }
        var objSender = { GctId: gctId };
        documentInfo.SenderDesignatedPersons = objSender;
    } else {
        var objSender = { GctId: 0 };
        documentInfo.SenderDesignatedPersons = objSender;
    }

    if (document.getElementById("CarbonCopyIdsHidden").value != '') {
        var cced = [];
        var ccedIds = document.getElementById("CarbonCopyIdsHidden").value.toString().split(',');
        var ccedContacts = document.getElementById("CarbonCopyIsContactHidden").value.toString().split('/'); //MHA
        console.log(ccedContacts)
        for (var iCced = 0; iCced < ccedIds.length; iCced++) {
            if (ccedIds[iCced] != '') {
                var objCced = { GctId: ccedIds[iCced] , IsContact :ccedContacts[iCced]};
                cced.push(objCced);
            }
        }
        documentInfo.CCed = cced;
    }

    if (document.getElementById("ReceiverHidden").value != '') {
        var receivers = [];
        var receipientsIds = document.getElementById("ReceiverHidden").value.toString().split('/');
        for (var ireceipient = 0; ireceipient < receipientsIds.length; ireceipient++) {
            if (receipientsIds[ireceipient] != '') {
                var objreceipient = { GctId: receipientsIds[ireceipient] };
                receivers.push(objreceipient);
            }
        }
        documentInfo.ReceipientDesignatedPersons = receivers;

    }

    if (documentDate != 'Invalid Date') {
        documentInfo.DocumentDate = new Date(documentDate.setDate(documentDate.getDate() )).toMSJSON();
    }
    if (dueDate != 'Invalid Date') {
        documentInfo.DueDate = new Date(dueDate.setDate(dueDate.getDate() )).toMSJSON();
    }
    if($("#ExternalReferenceDate").val()){
    	var gregorianExternalDate = convertDates(calendarType, 'gregorian', $("#ExternalReferenceDate").val().split("/")[2], $("#ExternalReferenceDate").val().split("/")[1], $("#ExternalReferenceDate").val().split("/")[0]);
	    var externalDate = new Date(gregorianExternalDate.split("/")[2], gregorianExternalDate.split("/")[1] - 1, gregorianExternalDate.split("/")[0]);
	    if (externalDate != 'Invalid Date') {
	        documentInfo.ExternalReferenceDate = new Date(externalDate.setDate(externalDate.getDate() )).toMSJSON();
	    }
    }
    if (document.getElementById('SendingEntityHidden').value != '') {
        documentInfo.Sender = {
            GctId: document.getElementById('SendingEntityHidden').value
        };
    }

    if (document.getElementById("ReceivingEntityHidden").value != '') {
        documentInfo.Recipient = receipients;
    }

    var data = {};
    data.token = document.getElementById("TokenHidden").value;
    data.document = documentInfo;
    data.registerByStructure = false;
    return data;
}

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
                writediv(suggestion.text, suggestion.value, 'DivTagsDiv', 'TagsValuesHidden', resources_Tag);
            }
            $('#TagsInput').val('');
        }
    });
}

function SelectNewTag(suggestion) {
    if ($('#TagsValuesHidden').val().toString().split(',').contains(suggestion.text) == false) {
        if ($('#TagsValuesHidden').val() == '') {
            $('#TagsValuesHidden').val(suggestion.text);
        } else {
            $('#TagsValuesHidden').val($('#TagsValuesHidden').val() + ',' + suggestion.text);
        }
        writediv(suggestion.text, suggestion.value, 'DivTagsDiv', 'TagsValuesHidden', resources_Tag);
    }
    $('#TagsInput').val('');
}

function remove(id, hidden, prefix, splitter) {
    $('#' + prefix + id).remove();
    document.getElementById(hidden).value = document.getElementById(hidden).value.toString().replace(id, '');
}

function writediv(text, value, container, hidden, prefix) {

    if ($('#' + prefix + value).length == 0) {
        var html = "<div id=\"" + prefix + value + "\" style=\"width:50%; float:left\"><p style=\"float: left\">" + text + "</p>";
        if ($("#ViewModeHidden").val() == 'True' || $("#StatusIdHidden").val() != 'Created') {
            html += "</div>";
        } else {
            html += "<img id='img_" + prefix + value + "' src='apps/ctsc/images/Resources/CloseGreySmall.png' /></div>";
        }
        $('#' + container).append(html);

        $('#img_' + prefix + value).click(function () {
            remove(value, hidden, prefix);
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
    $('#FilingPlanHidden').val('');
    $('#FilingPlanInput').val('');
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
