var purposes = [];
var transfersContacts = [];
var TransferRows = [];
var FavoritesSelectedIndexTable = [];
var Store = [];
var x = 0;
var IsDuplicated = false;
var DuplicatedNames = [];
var correspPrivacyLevel="";


$(document).ready(function () {
    $("#TransfersTabs").tabs();
    $('#TransferContainer').show();
    $('#FavoriteContainer').hide();
    $('#Li_Transfer').click(function () {
        $('#Li_Transfer').siblings().removeClass("active");
        $('#Li_Transfer').addClass("active");
        $('#TransferContainer').show();
        $('#FavoriteContainer').hide();
    });
    $('#Li_Favorite').click(function () {
        $('#Li_Favorite').siblings().removeClass("active");
        $('#Li_Favorite').addClass("active");
        $('#FavoriteContainer').show();
        $('#TransferContainer').hide();
    });
    BuildForm();
    HideMask();

    //setTimeout(function () {

    //    $("#cmbToTransfer_0").select2('open');

    //}, 1000);
   var transferId = getQuerystring("transferId");
   var documentId = getQuerystring("documentId");
	 if(transferId != "")
		 {
	    	var getTransferUrl = document.getElementById("ActionsUrlHidden").value + 'GetTransferById&transferId='+transferId;

	    $.ajax({
	        type: "POST",
	        url: getTransferUrl,
	        dataType: "json",
	        processData: true,
	        success: function (retVal) {
	        	debugger;
	        	var date = retVal.BaseDocument.DueDate.replace(/-/g, "/");
	        	correspPrivacyLevel = retVal.BaseDocument.PrivacyLevel;
	        }
		});
		 }
});

function BuildForm() {
    $.ajax({
        url: $("#ActionsUrlHidden").val()+ 'getpurposes&token=' + $("#TokenHidden").val() 
    }).then(function (result) {
        purposes.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	 puporse = result[i].TextAr;
            if (result[i].Value !== 29) {
                purposes.push({ id: result[i].Value, text: puporse });
            }
        }
        purposes.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
        $('#btnDeleteTransfer_0').val(resources_Delete);
        $('#InstructionImage_0').val(resources_ThreePoints);
        var currentDate = new Date(new Date().getTime() + 24 * 60 * 60 * 1000);
        var day = currentDate.getDate();
        var month = currentDate.getMonth() + 1;
        if (month < 10) {
            month = "0" + month;
        }
        var year = currentDate.getFullYear();
        var date = day + "/" + month + "/" + year;
        $("#txtDueDateTransfer_0").val(date);
        BuildTransferGrid();
        BuildFavoriteGrid();
    });
}

function BuildTransferGrid() {
    var url = document.getElementById("ActionsUrlHidden").value;
    if (getQuerystring('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'AddressBookAllInternalStructuresAndContacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    $.ajax({
        url: url
    }).then(function (result) {
        transfersContacts.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length ; i++) {
            if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
                    name = result[i].FullNameAr;
                }
                transfersContacts.push({ id: result[i].GctId, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
            }
        }
        transfersContacts.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
        TransferRows.push({ index: 0, deleted: false });
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_0');
        FillPurposeCombo('purposeTransfer');
        FillContatsCombo(0);
        AddTransferEvents(0);

    });
}

function InitializeDatePickers() {
    InitializeDatePicker(calendarType, calendarLanguage, 1);
}

function FillPurposeCombo(name) {
    $('#' + name).select2({
        data: purposes
    });
    $('#' + name).select2().val("20").trigger("change");
}

function FillContatsCombo(index) {
    $('#cmbToTransfer_' + index).select2({
        data: transfersContacts
    });
}

function AddTransferEvents(index) {

    $("#cmbToTransfer_" + index).change(function () {
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0') {
            BuildRow(index);
        }
    });

    $("#txtDueDateTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#cmbPurposeTransfer_" + index).change(function () {
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0') {
            BuildRow(index);
        }
    });
    $("#txtInstructionTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#choPublicInstructionTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#choCcedTransfer_" + index).change(function () {
        BuildRow(index);
    });
}

function BuildRow(currentRow) {
    if ((x === 0) || parseInt(currentRow) === x) {
        x++;
        var y = x;
        TransferRows.push({ index: x, deleted: false });
        $('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow"><td class="transferToTd"><select id="cmbToTransfer_' + y + '"></select></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker inputDesign" style="width:150px;"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" style="width:150px;" class="inputDesign" id="txtInstructionTransfer_' + y + '" value="" /><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td></tr>');
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_' + y);
        FillContatsCombo(y);
        AddTransferEvents(y);
        var currentDate = new Date(new Date().getTime() + 24 * 60 * 60 * 1000);
        var day = currentDate.getDate();
        var month = currentDate.getMonth() + 1;
        if (month < 10) {
            month = "0" + month;
        }
        var year = currentDate.getFullYear();
        var date = day + "/" + month + "/" + year;
        $("#txtDueDateTransfer_" + y).val(date);
    }
}

function OpenInstructions(id) {
    var index = id.split('_')[1];
    var url = '/InstructionsForm.html?ContactId=' + $('#ContactGcIdHidden').val() + '&Multi=True&Index=' + index;
    window.OpenDialog('DialogIframe', 'DialogDiv', url, 350, 250, resources_ChooseInstruction, false);
}

function DeleteRow(buttonID, CanBeDeleted) {
    if ($('#TransferTable tr:visible').length > 1) {
        var currentIndex = parseInt(buttonID.split('_')[1]);
        if (currentIndex !== x) {
            $('#trTransfer_' + currentIndex).hide();
            TransferRows[currentIndex].deleted = true;
        }
    }
}

function SetPurposeForAll() {
    var purposeTransfer = $("#purposeTransfer").select2().val();
    if (TransferRows.length - 1 > 0) {
        for (i = 0; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
                $('#cmbPurposeTransfer_' + index).select2().val(purposeTransfer).trigger("change");
            }
        }
    }
}

function SetInstruction(index, text) {
    $('#txtInstructionTransfer_' + index).val(text);
    BuildRow(index);
}

function BuildFavoriteGrid() {
    var url = document.getElementById("AddressBookUrlHidden").value + "GetFavorites";
    var data = JSON.stringify({
        token: document.getElementById('TokenHidden').value

    });
    CallWebMethod(url, data, function (retVal) {
        var rslt = retVal.GetFavoritesResult;
        $("#FavoriteTable tbody").html('');
        FavoritesSelectedIndexTable = [];
        for (var i = 0; i < rslt.length; i++) {
            var gctId = '';
            var name = '';
            if (rslt[i].GctId !== null && rslt[i].GctId !== undefined) {
                gctId = rslt[i].GctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].FirstNameAr + ' ' + rslt[i].LastNameAr;
                } else {
                    name = rslt[i].FirstName + ' ' + rslt[i].LastName;
                }
            } else {
                gctId = rslt[i].StructureGctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].StructureNameAr;
                } else {
                    name = rslt[i].StructureName;
                }
            }

            $('#FavoriteTable tbody').append('<tr id="trFavorite_' + i + '" class="UnderlineRow"><td><input name="checkbox" type="checkbox" id="cho_' + i + '"></td><td class="body Hidden"><input type="text" class=""  id="txtGctIdFavorite_' + i + '" value="' + gctId + '" /></td><td class="body"><input type="text"    value="' + name + '" readonly/></td><td><input type="text" class="input calendarPicker inputDesign"  id="txtDueDateFavorite_' + i + '" value="" /></td><td><select id="cmbPurposeFavorite_' + i + '"></select></td><td><input class="inputDesign" type="text" id="txtInstructionFavorite_' + i + '" value="" /></td><td><input type="checkbox" id="choPublicInstructionFavorite_' + i + '" value="" /></td><td><input type="checkbox" id="choCcedFavorite_' + i + '" value="" /></td></tr>');
            FillPurposeCombo('cmbPurposeFavorite_' + i);
        }
        InitializeDatePickers();
        AddFavoriteEvents();
    }, function (fail) {

    });
}

function AddFavoriteEvents() {

    $('#FavoriteTable').find('tr').click(function () {
        if (isInArray(this.id.split('_')[1], FavoritesSelectedIndexTable)) {
            $(this).removeClass("active");
            var index = FavoritesSelectedIndexTable.indexOf(this.id.split('_')[1]);
            FavoritesSelectedIndexTable.splice(index, 1);
            $("#cho_" + this.id.split('_')[1]).prop("checked", false);
        }
        else {
            $(this).addClass("active");
            FavoritesSelectedIndexTable.push(this.id.split('_')[1]);
            $("#cho_" + this.id.split('_')[1]).prop("checked", true);
        }

        var totalchecked = $("#FavoriteTable tbody tr td input[name='checkbox']:checked").length;
        var totalcheckbox = $("#FavoriteTable tbody tr td input[name='checkbox']").length;
        if (totalcheckbox > totalchecked) {
            $("#CheckAllContact").prop("checked", false);
        }
        if (totalcheckbox === totalchecked) {
            $("#CheckAllContact").prop("checked", true);
        }
    });
    $("#CheckAllContact").click(function () {
        var totalchecked = $("#FavoriteTable tbody tr td input[name='checkbox']").length;
        if ($("#CheckAllContact").is(':checked')) {
            for (var i = 0; i < totalchecked; i++) {
                $("#cho_" + i).prop("checked", true);
                $("#trFavorite_" + i).addClass("active");
                if (isInArray(("cho_" + i).split('_')[1], FavoritesSelectedIndexTable)) {

                }
                else {
                    FavoritesSelectedIndexTable.push(("cho_" + i).split('_')[1]);
                }
            }
        }
        else {
            for (var i = 0; i < totalchecked; i++) {
                $("#cho_" + i).prop("checked", false);
                $("#trFavorite_" + i).removeClass("active");
                var index = FavoritesSelectedIndexTable.indexOf(("cho_" + i).split('_')[1]);
                FavoritesSelectedIndexTable.splice(index, 1);
            }
        }
    });
}

function HasRows() {
    if (FavoritesSelectedIndexTable.length > 0) {
        return true;
    } else {
        if (TransferRows.length > 0) {
            for (var i = 0; i < TransferRows.length - 1; i++) {
                if (TransferRows[i].deleted === false) {
                    return true;
                }
            }
        }
    }
    return false;
}

function ValidForm() {
    Store = [];
    var index = 0;
    IsDuplicated = false;
    DuplicatedNames = [];
    var i;
    if (FavoritesSelectedIndexTable.length > 0) {
        for (i = 0; i < FavoritesSelectedIndexTable.length; i++) {
            index = FavoritesSelectedIndexTable[i];
            
            //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
            var isContactVal =$('#cmbIsContact_' + index).val();
            //if the user doesn't click on multiple transfer directly he choses from the dropdown
            if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
            {
            	isContactVal = $('#cmbToTransfer_'+ index).select2("data")[0].isContact;
            }
            
            if ($('#txtDueDateFavorite_' + index).val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '0') {
                Store.push({ ToGctId: $('#txtGctIdFavorite_' + index).val(), DueDate: $('#txtDueDateFavorite_' + index).val(), PurposeId: $('#cmbPurposeFavorite_' + index).find(":selected").val(), Instruction: $('#txtInstructionFavorite_' + index).val(), PublicInstruction: $('#choPublicInstructionFavorite_' + index).prop('checked'), CCed: $('#choCcedFavorite_' + index).prop('checked') });
            } else {
            	
             	 if ($('#cmbToTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
               	 else if($('#txtDueDateTransfer_' + index).val()==='')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
               	 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
                return false;
            }
        }
    }
    if (TransferRows.length - 1 > 0) {
        for (i = 0; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
                if ($('#txtDueDateTransfer_' + index).val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '0' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '0') {
                    if (CheckIfContactExist($('#cmbToTransfer_' + index).find(":selected").val())) {
                        IsDuplicated = true;
                        DuplicatedNames.push($('#cmbToTransfer_' + index).find(":selected").text());
                    }
                    //Bug: unable to send a correspondence from user to a specific user
                    //The parameter:, IsContact : $('#cmbIsContact_' + index).val() was undefined so the fix is applied by retreiving the selected value by the below expression:
                    //IsContact:$('#cmbToTransfer_'+ index).select2("data")[0].isContact
                  
                    
                    //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
                    var isContactVal =$('#cmbIsContact_' + index).val();
                    //if the user doesn't click on multiple transfer directly he choses from the dropdown
                    if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
                    {
                    	isContactVal = $('#cmbToTransfer_'+ index).select2("data")[0].isContact;
                    }
                    
                    Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val(), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked'),IsContact:isContactVal , ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val() });
                } else {
               	 if ($('#cmbToTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
               	 else if($('#txtDueDateTransfer_' + index).val()==='')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
               	 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
                    return false;
                }
            }
        }
    }
    return true;
}

function CheckIfContactExist(gctId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].ToGctId === gctId) {
            return true;
        }
    }
    return false;
}

/**
 * JMS Duplicate method
 */
/*function DoMultiTransfer(postedData) {
	debugger;
    var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    $.ajax({
        url: requestUrl,
        data:postedData
    }).then(function (retVal) {
	    	window.parent.HideMask();
	        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
	            window.parent.parent.RefreshTree();
	            if (getQuerystring('FrameName') != '' && getQuerystring('FrameName') != undefined) {
	                window.parent.parent.frames[getQuerystring('FrameName')].RebuildGrid();
	            }
	            //window.parent.CloseDialog();
	            window.parent.parent.CloseDialog();
	        } else {
	            Alert(retVal.MultiTransfersWithMovingFillingPlanResult
	                .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
	                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
	                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
	        }
    }).fail(function (xhr) {
    	window.parent.HideMask();
        Alert("${tr.CallFailed}");
    });*/
    
    
   /* CallWebMethod(requestUrl, postedData, function (retVal) {
        window.parent.HideMask();
        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
            window.parent.parent.RefreshTree();
            if (getQuerystring('FrameName') != '' && getQuerystring('FrameName') != undefined) {
                window.parent.parent.frames[getQuerystring('FrameName')].RebuildGrid();
            }
            //window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
        } else {
            Alert(retVal.MultiTransfersWithMovingFillingPlanResult
                .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
        }
    }, function (fail) {
        window.parent.HideMask();
        alert(fail);
    });

}*/

function SendTransfers() {
	debugger;
    if (HasRows() === false) {
        Alert(resources_MustAddAtLeastOneTransfer);
    } else if (ValidForm() === false) {
        Alert(resources_FillMandatoryFields);
    } else {
        if (IsDuplicated === true) {
            Alert(resources_Duplication + DuplicatedNames.toString() + ']');
        } else {
            var cced = true;
            var transfers = [];
            var receipientGctIds = [];
            for (var i = 0; i < Store.length; i++) {
                var gregorianDueDate = null;
                var dueDate = null;
                try {
                    gregorianDueDate = convertDates(calendarType, 'gregorian', Store[i].DueDate.split("/")[2], Store[i].DueDate.split("/")[1], Store[i].DueDate.split("/")[0]);
                    dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
                } catch (e) {
                    Alert(resources_InvalidDateFormat);
                    return false;
                }


                receipientGctIds.push(Store[i].ToGctId);
                dueDate.setDate(dueDate.getDate() + 1);
            var priority = 1;
            if(Store[i].PriorityId != null)
            {
            	priority = Store[i].PriorityId;
            }
                transfers.push({
                    CCed: Store[i].CCed,
                    PublicComment: Store[i].PublicInstruction,
                    Comments: Store[i].Instruction,
                    TransferDueDate: dueDate.toMSJSON(),
                    Purpose: Store[i].PurposeId,
                    Priority: priority,
                    RecipientGctId: Store[i].ToGctId,
                    RecipientIsContact: Store[i].IsContact,
                    RecipientIsGroup : Store[i].ForGrouping,
                    //JSA
                    correspPrivacyLevel: correspPrivacyLevel
                    
                });
                if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                    cced = false;

                }
            }

            var delegateUser = ($("#DelegatedUserGtIdHidden").val() != "" ? $("#DelegatedUserGtIdHidden").val() : "");
            var delegateStructure = ($("#DelegateStructureGtIdHidden").val() != "" ? $("#DelegateStructureGtIdHidden").val() : "");
            var data = {};
            var postedData;
	    
	if (getQuerystring('transferId', '') !== "") {
	
            var transferIds = getQuerystring('transferId', '');
            var documentIds = getQuerystring('documentId', '');
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentIds;
            data.parentTransfer =transferIds
            data.transfers = transfers;
            postedData = JSON.stringify(data);
            if (cced) {
                Alert("${tr.MustAddAtLeastOneTransferNotCC}");
                return false;
            } else {
                window.parent.ShowMask();
                var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithStringDocumentIds';
                $.ajax({
                    type: "POST",
                    url: requestUrl,
                    async: false,
                    data: {"data" : postedData },
//                    contentType: "application/json; charset=utf-8",
//                    dataType: "json",
                    processData: true,
                        success: function(retVal) {
                        window.parent.HideMask();
//                        if (retVal.MultiTransfersWithStringDocumentIdsResult === '') {
                        	try
                        	{
                        		debugger;
                        		//JSA
                        		if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
                        		{
                        			//2017-01-06_14-20-02 GNE
                        			Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                        		}
                                  
                        		 
                        	}
                        	catch(e)
                        	{
                        		/*if(window.parent.parent.RefreshTree() != undefined)
                            	{
                            		window.parent.parent.RefreshTree();
                            	}*/
                        	}
                        	  Alert(resources_SuccessfullyTransferred);
                              CloseCorrespondencePage();
                              GetHomeParentWindow(window).RefreshCounterLabels();
                              GetHomeParentWindow(window).GetGridData();
                              $("#TransferContactList").html('');
//                        } else {
//                            Alert(retVal.MultiTransfersWithStringDocumentIdsResult);
//                        }
                    },
                        error: function(fail) {
                        window.parent.HideMask();
                        alert(fail);
                    }
                });
            }

            return false;
        }

        data.token = document.getElementById("TokenHidden").value;
        data.delegateUserGctId = delegateUser;
        data.delegateStructureGctId = delegateStructure;
        data.document = document.getElementById("DocumentIdHidden").value;
        data.parentTransfer = document.getElementById("TransferIdHidden").value;
        data.transfers = transfers;
        postedData = JSON.stringify(data);
        if (cced) {
            Alert("${tr.MustAddAtLeastOneTransferNotCC}");
        } else {
            window.parent.ShowMask();
            var validationRequest = document.getElementById("ActionsUrlHidden").value + 'ValidateMultiTransferPossibility';
            var validationData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                documentId: document.getElementById("DocumentIdHidden").value,
                receiptientGctIds: receipientGctIds
            });

                CallWebMethod(validationRequest, validationData, function (retVal) {
                    if (retVal.ValidateMultiTransferPossibilityResult === '') {
                        DoMultiTransfer(postedData);
                    } else {
                        window.parent.HideMask();
                        var result = retVal.ValidateMultiTransferPossibilityResult;
                        if (result.indexOf('No_Structure_Receivers') > -1) {
                            Alert(result.replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                                    .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                                    .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
                        } else {
                            window.parent.ShowConfirmation(resources_Proceed, result.replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                                    .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences) + " " + resources_TransferConfirmation, function () {
                                        window.parent.ShowMask();
                                        DoMultiTransfer(postedData);
                                    }, null, true);
                        }
                    }

                }, function() {
                Alert("${tr.CallFailed}");
            });
        }
    }
    }

}

function AddMultiple() {
    OpenAddressBook("${tr.TransferToAddressBook}", true, true, false, true, 'TransferToNameHidden', 'TransferToHidden', '', '', false);
}

function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) {
var DelegatedUserGtIdHidden   = "";
	var DelegatedDeptIdHidden = "";
	if($('#DelegatedUserGtIdHidden').val() != "")
	{
		DelegatedUserGtIdHidden   = $('#DelegatedUserGtIdHidden').val();
		DelegatedDeptIdHidden = $('#DelegatedDeptIdHidden').val();
	}
    var url = '/AddressbookTree.html?FrameName=' + window.name + '&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true&DocumentCategoryId=' + getQuerystring("CategoryId", "") + '&isTransferMultipleForm=true';
    window.OpenDialog('DialogIframe', 'DialogDiv', url, 750, 520, resources_AddressBook, false);
}

function BuildGridMultiple(checked_ids, isDelegationSelection, Store) {
    var names = '';
    var ids = '';
    //var today = new Date();
    //var dd = today.getDate();
    //var mm = today.getMonth() + 1; //January is 0!
    //var yyyy = today.getFullYear();

    //if (dd < 10) {
    //    dd = '0' + dd
    //}

    //if (mm < 10) {
    //    mm = '0' + mm
    //}

    //today = dd + '/' + mm + '/' + yyyy;
    var currentDate = new Date(new Date().getTime() + 24 * 60 * 60 * 1000);
    var day = currentDate.getDate();
    var month = currentDate.getMonth() + 1;
    if (month < 10) {
        month = "0" + month;
    }
    var year = currentDate.getFullYear();
    var today = day + "/" + month + "/" + year;
    for (var i = 0; i < checked_ids.length; i++) {
        var currentObj = null;
        if (isDelegationSelection) {
            currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i].split('_')[1]; });
        } else  
    	{
            currentObj = $.grep(Store, function (e) {
            	if(e.IsContact== "true")
	        	{ 
	        		 return e.GctId == checked_ids[i].split('_')[1]; 
	         	}else
	    		{
	    			return e.GctId == checked_ids[i];
	    		}  
    	    });
        }
        ids = currentObj[0].GctId; //Store[SelectedIndex[i]].GctId;
        names = currentObj[0].Name;
        var trId = $('#TransferTable tr:last').attr('id');
        var id = trId.split("_")[1];
        BuildRow(id);
        //$("#cmbToTransfer_" + id).scombobox('val', ids);
        $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
        $("#txtDueDateTransfer_" + id).val(today);
        $("#cmbIsContact_" + id).val(currentObj[0].IsContact);
        $("#cmbForGrouping_" + id).val(currentObj[0].ForGrouping);
    }
}

function CloseCorrespondencePage() {
    window.parent.$("#MainIframe").fadeOut("medium", function () {
        window.parent.$("#LogoContainer").fadeIn("medium", function () {
            window.parent.$("#MailboardButtons").fadeIn("medium", function () {
                window.parent.$("#GridContainer").show();
                window.parent.ResizeMainContainer();
                window.parent.$("#MainIframe").attr("src", "");
                window.parent.CloseDialog();
            });
        });
    });
}

/**
 * JMS
 * @param postedData
 */
function DoMultiTransfer(postedData) {
	debugger;
    var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    $.ajax({
        url: requestUrl,
        data:{"data" : postedData }
    }).then(function (retVal) {
        GetHomeParentWindow(window).HideMask();
        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
            //window.parent.CloseDialog();
            Alert(resources_SuccessfullyTransferred);
            CloseCorrespondencePage();
            GetHomeParentWindow(window).RefreshCounterLabels();
            GetHomeParentWindow(window).GetGridData();
            $("#TransferContactList").html('');
        } else {
            Alert(retVal.MultiTransfersWithMovingFillingPlanResult
                .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
        }
    }).fail(function (xhr) {
    	 GetHomeParentWindow(window).HideMask();
         Alert(resources_CallFailed);
         CloseCorrespondencePage();
    });
	
 /*   var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    CallWebMethod(requestUrl, postedData, function (retVal) {
        GetHomeParentWindow(window).HideMask();
        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
            //window.parent.CloseDialog();
            Alert(resources_SuccessfullyTransferred);
            CloseCorrespondencePage();
            GetHomeParentWindow(window).RefreshCounterLabels();
            GetHomeParentWindow(window).GetGridData();
            $("#TransferContactList").html('');
        } else {
            Alert(retVal.MultiTransfersWithMovingFillingPlanResult
                .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
        }
    }, function (fail) {
        GetHomeParentWindow(window).HideMask();
        Alert(resources_CallFailed);
        CloseCorrespondencePage();
    });*/
}

function ClearTransfers() {
    //$('table#TransferTable > tbody > tr').not(':last').remove();
    for (var i = 0; i < TransferRows.length - 1; i++) {
        if (i !== x) {
            $('#trTransfer_' + i).hide();
            TransferRows[i].deleted = true;
        }
    }
}