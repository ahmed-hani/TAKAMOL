var Store = [];
var CurrentAttachmentsId = [];
var singleTransferId;
var multipleTransferIds;
var singleDocumentId;
var multipleDocumentIds;
var Index = 0;
var RecordCount = 0;
var filterText = "";
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#TransferIdHidden').val(GetQueryString('TransferId'))
$('#DelegatedUserGtIdHidden').val(GetQueryString('delegationGctId'))
var date;
var correspPrivacyLevel;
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
    
    $('#searchfield').on('keydown', function(e) {
	    if (e.which == 13) {
	    	e.preventDefault();
	    }
	});
    
    $('#searchfield').on('input', function () {
        if ($("#SearchDataTable tbody tr").length > 0) {
            filterText = this.value;
            $("#SearchDataTable").DataTable().draw();
        }
    });
    
    BuildMainMenu();
    InitializeDatePickers();
    FillCombos();
    $('#form1').show();
    //window.parent.parent.HideMask();
    var calculatedHeight = document.getElementById('FullTransferForm').clientHeight - document.getElementById('TransferForm').clientHeight;
    $("#TransferList").css("height", calculatedHeight);
    setTimeout(function () { $("#TransferToInput").focus(); }, 300);
    if(GetQueryString('TransferId') != "")
    	var getTransferUrl = document.getElementById("ActionsUrlHidden").value + 'GetTransferById&transferId='+GetQueryString("TransferId");
    else
    	var getTransferUrl = document.getElementById("ActionsUrlHidden").value + 'GetTransferById&transferId='+GetQueryString("TransferIds");

    $.ajax({
        type: "POST",
        url: getTransferUrl,
        dataType: "json",
        processData: true,
        success: function (retVal) {
        	date = retVal.BaseDocument.DueDate.replace(/-/g, "/");
        	correspPrivacyLevel = retVal.BaseDocument.PrivacyLevel;
        }
	});
    
    if(GetQueryString("TransferId")!=""){
    	singleTransferId = GetQueryString("TransferId");
    	singleDocumentId = GetQueryString("DocumentId");
    }
    else{
    	multipleTransferIds = GetQueryString("TransferIds");
    	multipleDocumentIds = GetQueryString("DocumentIds");
    }
    
    var postedData = '';
    data = {
            token: document.getElementById('TokenHidden').value,
            documentIds: GetQueryString("DocumentIds", "").split(","),
            transferIds: GetQueryString("TransferIds", "").split(","),
            documentId: GetQueryString("DocumentId", ""),
            transferId: GetQueryString("TransferId", "")
        };
    postedData = JSON.stringify(data);
    
	$.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetCurrentAttachmentsIds',
        data:{"data" :postedData},
        dataType: "json",
        processData: true
    }).then(function (result) {
    	CurrentAttachmentsId = result.CurrentAttachments;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
    
});

function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'TranfersForm.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions');
}

$.fn.dataTable.ext.search.push(
		function (settings, data, dataIndex) {
			var isValidFilter = true;
			 if (isValidFilter) {
		            if (filterText != '') {
		                isValidFilter = false;
		                for (var i = 0; i < generalSearchIndexes.length; i++) {
		                    if (data[generalSearchIndexes[i]].toLowerCase().indexOf(filterText.toLowerCase()) > -1) {
		                        isValidFilter = true;
		                    }
		                }
		            } else {
		                isValidFilter = true;
		            }
		        }
		        return isValidFilter;
		}
);

function Alert(message) {
    setTimeout(function () {
        window.parent.parent.ShowAlert("error", resources_Alert, message);
    }, 300);
}

function ClearControls() {
    $('#TransferToInput').val('');
    $('#TransferToHidden').val('');
    $('#TransferToTypeHidden').val('');
    $('#TransferToGroupHidden').val('');
    $('#DueDateField').val('');
    $('#InstructionInput').val('');
    $("#PurposeInput select.input option[value=0]").attr("selected", true);
    $("#PurposeInput input.scombobox-value").attr("value", '');
    $("#PurposeInput input.scombobox-display").val('');
    $('#PublicInstructionInput').prop('checked', true);
    $('#CcedInput').prop('checked', false);
}

var userPrivacyLevel=[];
var userId = [];
function FillCombos() {
	alert('apps-ctsc-scripts-Scripts-Transfers.js - FillCombos'); 
    var url = document.getElementById("ActionsUrlHidden").value;
//    if(GetQueryString('CategoryId') == 'Outgoing'){
//    	url += 'AddressBookAlliExternalStructures';
//    }
//    else{
    	if (GetQueryString('CategoryId') == '13') {//MHA InternalMemo
    		url += 'StructureContacts';
    	} else {
    		url += 'AddressBookAllInternalStructuresAndContacts';
    	}
//    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    $.ajax({
        url: url
    }).then(function (result) {
        var dataSetSendingEntity = [];
        for (var i = 0; i < result.length ; i++) {
        	if((result[i].Disabled == "false" && result[i].Type == "Role") || result[i].Type == "User" || result[i].Type == "Group"){
        		userPrivacyLevel[i] = result[i].PrivacyLevel;
        		userId[i] = result[i].GctId;
        		if ($('#ContactGcIdHidden').val() != result[i].GctId.toString()) {
        			var name = result[i].FullName;
        			if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
        				var name = result[i].FullNameAr;
        			}
        			var obj = { value: name, data: result[i].GctId.toString() , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping};
        			dataSetSendingEntity.push(obj);
        		}
        	}
        }
        $('#TransferToInput').autocomplete({
            lookup: dataSetSendingEntity,
            onSelect: function (suggestion) {
                $('#TransferToHidden').val( suggestion.data);
                $('#TransferToTypeHidden').val( suggestion.isContact);
                $('#TransferToGroupHidden').val( suggestion.forGrouping);
            }
        });
    });

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
        var html = "<option value='0'></option>";
        for (var i = 0; i < result.length ; i++) {
            var puporse = result[i].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                var puporse = result[i].TextAr;
            }

            html += "<option value=" + result[i].Value + ">" + puporse + "</option>";
        }
        $('#PurposeInput').html(html);
        $('#PurposeInput').scombobox({
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });

        window.parent.HideMask();
    });

}

function InitializeDatePickers() {
    InitializeDatePicker(calendarType, calendarLanguage, 1);
    //$("#DueDateField").datepicker({
    //    changeMonth: true,
    //    changeYear: true,
    //    //give date range here
    //    minDate: 0,
    //    //maxDate: "+1M +10D",
    //    //format date here
    //    dateFormat: 'dd-mm-yy'
    //});
}

function SendTransfers() {
    if (RecordCount == 0) {
        Alert(resources_MustAddAtLeastOneTransfer);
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

            if (!Store[i].Deleted) {
                receipientGctIds.push(Store[i].ToGctId);
                dueDate.setDate(dueDate.getDate() )
                transfers.push({
                    CCed: Store[i].CCed,
                    PublicComment: Store[i].PublicInstruction,
                    Comments: Store[i].Instruction,
                    TransferDueDate: dueDate.toMSJSON(),
                    Purpose: Store[i].PurposeId,
                    RecipientGctId: Store[i].ToGctId,
                    RecipientIsContact: Store[i].IsContact,
                    RecipientIsGroup : Store[i].ForGrouping,
//                    isExternal : Store[i].isExternal
                });
                if (Store[i].CCed != true && Store[i].PurposeId != 29) {
                    cced = false;
                }
            }
        }

        var delegateUser;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegateUser = 0;
        }
        var delegateStructure;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
            delegateStructure = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
            delegateStructure = 0;
        }

        if (GetQueryString('TransferIds', "") !== "") {

            var transferIds = GetQueryString('TransferIds');
            var documentIds = GetQueryString('DocumentIds');
            var categoryIds = [];
            var statusIds = [];
            //for (var i = 0; i < transferIds.length; i++) {
            var data = {};
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentIds;
            data.parentTransfer = transferIds;
            data.transfers = transfers;
            data.delegateFor = GetQueryString("delegationGctId");
            var postedData = JSON.stringify(data);
            if (cced) {
                Alert(resources_MustAddAtLeastOneTransferNotCC);
                return false;
            } else {
                window.parent.ShowMask();
                var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithStringDocumentIds';
                $.ajax({
                    type: "POST",
                    url: requestUrl,
//                    async: false,
                    data:{"data" :postedData},
//                    data : postedData,
//                    contentType: "application/json; charset=utf-8",
//                    dataType: "json",
                    processData: true,
                    success: function (retVal) {
                        window.parent.HideMask();
                        if (retVal == '') {
                            window.parent.RefreshTree();
                            window.parent.ReBuildGridInActiveTab();
                            window.parent.CloseDialog();
                        } else {
                            Alert(retVal.MultiTransfersWithStringDocumentIdsResult);
                        }
                    },
                    error: function (fail) {
                        window.parent.HideMask();
                        alert(fail);
                    }
                });
            }

            return false;
        }


        var data = {};
        data.token = document.getElementById("TokenHidden").value;
        data.delegateUserGctId = delegateUser;
        data.delegateStructureGctId = delegateStructure;
        data.document = document.getElementById("DocumentIdHidden").value;
        data.parentTransfer = document.getElementById("TransferIdHidden").value;
        data.transfers = transfers;
        data.delegateFor = GetQueryString("delegationGctId");
        var postedData = JSON.stringify(data);
        if (cced) {
            Alert(resources_MustAddAtLeastOneTransferNotCC);
        } else {
            window.parent.ShowMask();
            var validationRequest = document.getElementById("ActionsUrlHidden").value + 'ValidateMultiTransferPossibility';
            var validationData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                documentId: document.getElementById("DocumentIdHidden").value,
                receiptientGctIds: receipientGctIds
            });
            CallWebMethod(validationRequest, validationData, function (retVal) {
                var IsValid = false;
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

            }, function (fail) {
                Alert(resources_CallFailed);
            });
        }
    }
}

function DoMultiTransfer(postedData) {
    var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    $.ajax({
        type: "POST",
        url: requestUrl,
/*mha*/    data: { "data" : postedData},
   //     contentType: "application/json; charset=utf-8",
        dataType: "json",
        processData: true,
        success: function (retVal) {
            window.parent.HideMask();
            if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
                window.parent.parent.RefreshTree();
                if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
                    window.parent.parent.frames[GetQueryString('FrameName')].refreshGrid();
                }
                window.parent.parent.CloseDialog();
            } else {
                Alert(retVal.MultiTransfersWithMovingFillingPlanResult
                    .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                    .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                    .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
            }
        },
        error: function (fail) {
            window.parent.HideMask();
            alert(fail);
        }});
}

function Remove(index) {
	window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function () {
		RecordCount = RecordCount - 1;
	    Store[index].Deleted = true;
	    $('#trbody_' + index).remove();
    });
}

function RemoveForEdit(index) {
	RecordCount = RecordCount - 1;
    Store[index].Deleted = true;
    $('#trbody_' + index).remove();
}

function Edit(index) {

    $('#TransferToInput').val(Store[index].ToName);
    $('#TransferToHidden').val(Store[index].ToGctId);
    $('#TransferToTypeHidden').val(Store[index].IsContact);
    $('#TransferToGroupHidden').val(Store[index].ForGrouping);
    $('#DueDateField').val(Store[index].DueDate);
    $('#InstructionInput').val(Store[index].Instruction);
    $("#PurposeInput select.input option[value=" + Store[index].PurposeId + "]").attr("selected", true);
    $("#PurposeInput input.scombobox-value").attr("value", Store[index].PurposeId);
    $("#PurposeInput input.scombobox-display").val(Store[index].PurposeText);
    $('#PublicInstructionInput').prop('checked', Store[index].PublicInstruction);
    $('#CcedInput').prop('checked', Store[index].CCed);
    RemoveForEdit(index);//
}

function AddTransferPlus(){
	var gregorianDueDate = convertDates(calendarType, 'gregorian', $('#DueDateField').val().split("/")[2], $('#DueDateField').val().split("/")[1], $('#DueDateField').val().split("/")[0]);
    var dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
	if (dueDate.getTime() > new Date(date).getTime() && new Date(date).getTime() > new Date().getTime()){
		Alert(resources_TransferDueDateLessThanDocumentDueDate + " ( "+ date +" ) ");
		return;
	}
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].ToGctId == $('#TransferToHidden').val() && !Store[i].Deleted) {
            Alert(resources_CantAddRecipientMoreThanOnce);
            return;
        }
    }
    var External;
    if(GetQueryString('CategoryId') == 'Outgoing')
    	External = true;
    
    Store.push({
        ToName: $('#TransferToInput').val(), ToGctId: $('#TransferToHidden').val(), IsContact :  $('#TransferToTypeHidden').val() , ForGrouping :  $('#TransferToGroupHidden').val() , DueDate: $('#DueDateField').val(), PurposeText: $('#PurposeInput').find(":selected").text(), PurposeId: $('#PurposeInput').find(":selected").val(), Instruction: $('#InstructionInput').val(),
        PublicInstruction: $('#PublicInstructionInput').prop('checked'), CCed: $('#CcedInput').prop('checked'), Deleted: false/*, isExternal : External*/
    });
    RecordCount = RecordCount + 1;
    var tr = document.createElement("tr");
    tr.id = 'trbody_' + Index;
    tr.className = "UnderlineRow";

    var instruction = '';
    if ($('#InstructionInput').val() != null && $('#InstructionInput').val() != undefined) {
        instruction = $('#InstructionInput').val();
    }
    CreateTd(tr, $('#TransferToInput').val());
    CreateTd(tr, $('#DueDateField').val());
    CreateTd(tr, $('#PurposeInput').find(":selected").text());
    CreateTd(tr, instruction);
    if ($('#PublicInstructionInput').prop('checked')) {
        CreateTd(tr, resources_True);
    }
    else {
        CreateTd(tr, resources_False);
    }

    if ($('#CcedInput').prop('checked')) {
        CreateTd(tr, resources_Yes);
    }
    else {
        CreateTd(tr, resources_No);
    }
    var deleteImageTd = document.createElement("td");
    deleteImageTd.className = "body";

    var deleteImage = document.createElement("img");
    deleteImage.src = 'apps/ctsc/images/Resources/CloseGrey.png';
    deleteImage.id = "deleteimage_" + Index;
    deleteImageTd.appendChild(deleteImage);

    tr.appendChild(deleteImageTd);


    var editImageTd = document.createElement("td");
    editImageTd.className = "body";

    var editImage = document.createElement("img");
    editImage.src = 'apps/ctsc/images/Resources/EditPin.png';
    editImage.id = "editimage_" + Index;
    editImageTd.appendChild(editImage);

    tr.appendChild(editImageTd);

    CreateHiddenTd(tr, $('#TransferToHidden').val());
    CreateHiddenTd(tr,  $('#TransferToTypeHidden').val());
    CreateHiddenTd(tr,  $('#TransferGroupTypeHidden').val());
    CreateHiddenTd(tr, $('#PurposeInput').find(":selected").val());

    $("#table tbody").append(tr);

    $(tr).click(function () {
        $('#table tbody tr').removeClass("active");
        $(this).addClass("active");
        var trId = this.id.split('_')[1];
    });

    $(deleteImage).click(function () {
        Remove(this.id.split('_')[1]);
    });
    $(editImage).click(function () {
        Edit(this.id.split('_')[1]);
    });


    ClearControls();
    Index++;
}

function AddTransfer() {
	if ($('#TransferToHidden').val() != '' && $('#TransferToInput').val() != ''){
		if($('#PurposeInput').find(":selected").val() != '' && $('#PurposeInput').find(":selected").val() != 0){
			if($('#DueDateField').val() != ''){
				var k;
				for(var i = 0 ; i < userId.length ; i++){
					if($('#TransferToHidden').val() == userId[i]){
						k = i;
					}
				}
				
				var userPrivacy = userPrivacyLevel[k];
				if(userPrivacy != null){
					userPrivacy = parseInt(userPrivacy);
				}
				
				if(correspPrivacyLevel != undefined && parseInt(correspPrivacyLevel) > userPrivacy && userPrivacy != null){
					window.parent.ShowConfirmation(resources_Alert, resources_UserCantSeeThisDocumentDueToPrivacyLevel, function () {
						AddTransferPlus();
					} , function(){return;});
				}
				else{
					AddTransferPlus();
				}
			}else{
				Alert(resources_DueDateMandatoryFields);
			}
		}else{
			Alert(resources_PurposeMandatoryFields);
		}
	}else{
		Alert(resources_TransferToMandatoryFields);
	}
}

//daf
function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) {
    if (typeof isCarbon == "undefined") {
        isCarbon = false;
    }
    var url = showPage + 'Templates/AddressbookTreeTransfer.html&UseFM=yes&DocumentCategoryId='+GetQueryString('CategoryId')+'&FrameName=DialogIframe&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true';
    OpenWindow('DialogIframe', 'DialogDiv', url, 700, $(this).height(), title, false, true);
}

//daf
function openTree(){
    OpenAddressBook(resources_TransferToAddressBook, true, false, false, true, 'TransferToInput', 'TransferToHidden', '', '', true);
}

//daf
function AttachFile(){
	if(GetQueryString('DocumentId')=="")
		$('#DocumentIdHidden').val(GetQueryString('DocumentIds'));
	var url = showPage+ 'Templates/Capture.html&CSRFID=${se.CSRFID}&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=2S';
    OpenWindow('DialogIframe', 'DialogDiv', url, 700, 520, "", false, true);
}

//daf
function AttachTemplate(){
	if(GetQueryString('DocumentId')=="")
		$('#DocumentIdHidden').val(GetQueryString('DocumentIds'));
	var url = showPage + 'Templates/TemplatesForm.html&CSRFID=${CSRFID}&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&documentCategory='+GetQueryString('DocumentCategoryId')+'&fromTransferForm=true';
    OpenWindow('DialogIframe', 'DialogDiv', url, 700, 520, "", false, true);
}

//daf
function GetColumns() {
    var columns = [];
    columns.push({
        "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });

    columns.push({
        "title": '<img />',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": false
    });

    columns.push({
        "title": resources_Name,
        "data": 'Name',
        "type": "text",
        "searchable": true,
        "visible": true
    });
    columns.push({
    	"title": resources_ReferenceNumber,
    	"data": 'referenceNumber',
    	"type": "text",
    	"searchable": true,
    	"visible": true
    });
    columns.push({
    	"title": resources_Type,
    	"data": 'attachmentType',
    	"type": "text",
    	"searchable": true,
    	"visible": true
    });

    return columns;
}

//daf
function GetTransferAttachments(){
	var postedData = '';
	if(singleTransferId == undefined){
		documentId = multipleDocumentIds;
	}
	else{
		documentId = singleDocumentId;
	}
    data = {
            token: document.getElementById('TokenHidden').value,
            documentId: documentId,
            currentAttachments: CurrentAttachmentsId
        };
    postedData = JSON.stringify(data);
	$.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetTransferAttachments',
        data:{"data" :postedData},
        dataType: "json",
        processData: true
    }).then(function (result) {
        $("#DisplaySearchResult").show();
        var columns = [];
        columns = GetColumns(result);
        if ($('#SearchDataTable tbody tr').length > 0) {
            var table = $('#SearchDataTable').DataTable();
            table.destroy();
            $('#SearchDataTable').empty();
        }
        BuildDataGrid(columns, result, "SearchDataTable");
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function DeleteAttachment(){
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length != 1) {
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}
	else {
		var data = table.rows('.selected').data()[0];
		window.parent.ShowConfirmation(resources_DeleteAttachment, resources_DeleteAttachmentConfirmation, function () { $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'DeleteAttachement&token=' + document.getElementById("TokenHidden").value+'&attachementId=' + data.Id,
            cache: false
        }).then(function (data) {
        	Alert(resources_DeletedSuccessfully);
        	GetTransferAttachments()
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
		}, null, true);
		
	}
}

