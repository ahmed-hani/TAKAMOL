﻿var Store = [];
var max_data_count = 0;
var isTransferEdit = false;
var isNoteEdit = false;
var transferData;
var AttachementFolderId;

$(document).ready(function () {
    $("#correspondenceTitle").text(getQuerystring('subject'));
    $("#documentId").val(getQuerystring('documentId', ''));
    //LoadViewer();
    if (getQuerystring('viewMode', '') == "true") {
        $("#TransferButton, #CompleteButton, #PrepareForSignatureButton").hide();
        $("#noteUl").hide();
        $("#tb_Actions").hide();
        $("#linkUl").hide();
        //$(".toggleMenu > div:nth-child(3)").hide();
        //$(".toggleMenu > div:nth-child(4)").hide();
        //$(".notesForm .container > div:nth-child(2) > .noteInputList").hide();
    }
    //Get the correspondence data
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetTransferById&token=' + document.getElementById("TokenHidden").value + '&transferId=' + getQuerystring('transferId', '') + '&loadDocument=true',
        cache: false
    }).then(function (data) {
        transferData = data;
        $("#correspondenceTitle").text(data.BaseDocument.Subject);
        $("#correspondenceTitle").attr("title", data.BaseDocument.Subject);
        $("#correspondenceTitle").dotdotdot({
            height: null
        });
        for (var i = 1; i < 8; i++) {
            var listLi = document.createElement("li");
            listLi.setAttribute("class", "list-group-item");
            var listLiRow = document.createElement("div");
            listLiRow.setAttribute("class", "row");
            var listPropertyNameColumn = document.createElement("div");
            listPropertyNameColumn.setAttribute("class", "col-xs-12");
            var propertyName = document.createElement("span");
            var listPropertyValueColumn = document.createElement("div");
            listPropertyValueColumn.setAttribute("class", "col-xs-12");
            var propertyValue = document.createElement("span");
            switch (i) {
                case 1:
                    propertyName.innerText = resources_ReferenceNumber;
                    propertyValue.innerText = data.BaseDocument.ReferenceNumber;
                    break;
                case 2:
                    propertyName.innerText = resources_Sender;
                    propertyValue.innerText = data.BaseDocument.Sender.FullName;
                    if (document.getElementById("LanguageHidden").value.toLowerCase() == "ar") {
                        propertyValue.innerText = data.BaseDocument.Sender.FullNameAr;
                    }
                    break;
                case 3:
                    propertyName.innerText = resources_TransferDate;
                    propertyValue.innerText = getDate(data.TransferDate);
                    break;
                case 4:
                    propertyName.innerText = resources_TransferDueDate;
                    propertyValue.innerText = getDate(data.TransferDueDate);
                    break;
                case 5:
                    propertyName.innerText = resources_DueDate;
                    propertyValue.innerText = getDate(data.BaseDocument.DueDate);
                    break;
                case 6:
                    propertyName.innerText = resources_Subject;
                    propertyValue.innerText = data.BaseDocument.Subject;
                    break;
                case 7:
                    propertyName.innerText = resources_Instructions;
                    propertyValue.innerText = data.TransferDescription;
                    break;
            };
            $(listPropertyNameColumn).append(propertyName);
            $(listPropertyValueColumn).append(propertyValue);
            $(listLiRow).append(listPropertyNameColumn);
            $(listLiRow).append(listPropertyValueColumn);
            $(listLi).append(listLiRow);
            $("#indexesList").append(listLi);
        }

        if ($('#CompleteButton').is(':visible')) {
            $('#CompleteButton').on("click", function () {
                GetMainParentWindow(window).CompleteFromGrid(data);
            })
        };

        if (transferData.BaseDocument.DocumentCategory.Id == 1) {
            $("#PrepareForSignatureButton").addClass("hideElement");
        }
    });
    //Get the correspondence attachments
    GetAttachments(true);

    //Get the correspondence notes
    GetNotes();

    //Get the linked mails
    GetLinkedMails();

    InitializeDatePicker(calendarType, calendarLanguage);
    //Fill Receiving Entities Combobox
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllInternalStructuresAndContacts&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        var contactsObj = [];
        contactsObj.push({ value: '0', text: resources_SelectAReceivingEntity, selected: true });
        for (var i = 0; i < data.length ; i++) {
            if (data[i].ForGrouping != true && $('#ContactGcIdHidden').val() != data[i].GctId.toString()) {
                var name = data[i].FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    name = data[i].FullNameAr;
                }
                contactsObj.push({ value: data[i].GctId, text: name });
                Store.push({GctId: data[i].GctId, IsContact :  data[i].IsContact });
            }
        }
        $('#ReceivingEntitiesInput').scombobox({
            sort: false,
            sortAsc: false,
            placeholder: resources_SelectAReceivingEntity,
            data: contactsObj,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
        $('#ReceivingEntitiesInput > input').focus().val('');
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    //Get Purposes Combobox
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
        var purposesObj = [];
        purposesObj.push({ value: '0', text: resources_SelectAPurpose, selected: true });
        for (var i = 0; i < result.length ; i++) {
            var puporse = result[i].Text;
//            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
//                var puporse = result[i].TextAr;
//            }
            purposesObj.push({ value: result[i].Value, text: puporse });
        }
        $('#PurposeInput').scombobox({
            sort: false,
            sortAsc: true,
            data: purposesObj,
            placeholder: resources_SelectAPurpose,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
        $('#PurposeInput > input').focus().val('');
        window.parent.HideMask();
    });

    $("#TransferDueDateInput").attr("placeholder", resources_SelectTransferDueDate);

    if (isBreakpoint("xs")) {
        $("#AttachmentForm, #NotesForm, #IndexesForm, #LinkedMails").hide();//, #TransferForm
        $("#CorrespondenceForm").show();
    }



    //Note Editor Initialize
    $('.jqte-test').jqte({
        'titletext': varsTitle,
    });
    var jqteStatus = true;
    $(".status").click(function () {
        jqteStatus = jqteStatus ? false : true;
        $('.jqte-test').jqte({
            "status": jqteStatus,
            'titletext': varsTitle
        });
    });
    FillTemplate();
    //var noteId = GetQueryString('noteId');
    //if (noteId != null) {
    //    $.ajax({
    //        url: document.getElementById("ActionsUrlHidden").value + 'GetNote?token=' + document.getElementById('TokenHidden').value + '&noteId=' + noteId,
    //        cache: false
    //    }).then(function (data) {
    //        if (data != null) {
    //            $('#PrivateInput').prop('checked', data.Private);
    //            $('.jqte_editor').html(data.Text);
    //        }
    //    });
    //}
    //setTimeout(function () { $('.jqte_editor').focus(); }, 500);


});
$(document).mouseup(function (e) {
    if (e.target == document.getElementById('PrepareForSignatureButton') || e.target.id == "spanId") {
        if ($("#generateUlId").hasClass("hideElement")) {
            $("#generateUlId").removeClass("hideElement");
        } else {
            $("#generateUlId").addClass("hideElement");
        }
    } else {
        $("#generateUlId").addClass("hideElement");
    }
});

$(window).resize(function () {
    if (!isBreakpoint("xs")) {
        $("#CorrespondenceForm, #AttachmentForm, #NotesForm, #LinkedMails, #IndexesForm").fadeOut("medium").promise().done(function () {//, #TransferForm
            $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
            $("#CorrespondenceForm, #IndexesForm").fadeIn("medium");//, #AttachmentForm
        });
    } else {
        $("#CorrespondenceForm, #AttachmentForm, #NotesForm, #LinkedMails, #IndexesForm").fadeOut("medium").promise().done(function () {//, #TransferForm
            $("#CorrespondenceForm").fadeIn("medium");
        });
    }
    $("#correspondenceTitle").dotdotdot({
        height: null
    });
});

function ScomboboxRelativeToParent(ComboItem) {
    $(".scombobox").scombobox('close');
    var scomboboxWidth = ComboItem[0].clientWidth;
    var scomboboxOffset = $(ComboItem).offset();
    $(ComboItem).find("div.scombobox-list").css("width", scomboboxWidth);

    if (($(ComboItem).closest('form')[0].clientHeight - ($(ComboItem).offset().top + $(ComboItem)[0].clientHeight)) > $(ComboItem).children("div.scombobox-list").height()) {
        $(ComboItem).find("div.scombobox-list").css("top", scomboboxOffset.top + 33);
        $(ComboItem).find("div.scombobox-list").css("bottom", "auto");
    }
    else {
        $(ComboItem).find("div.scombobox-list").css("bottom", $(ComboItem).closest('form')[0].clientHeight - $(ComboItem).offset().top);
        $(ComboItem).find("div.scombobox-list").css("top", "auto");
    }
}

function isBreakpoint(alias) {
    return $('.device-' + alias).is(':visible');
}
function HideForm(formToHide) {
    $('#' + formToHide).fadeOut("medium",
        function () {
            if (!isBreakpoint("xs")) {
                //if ($("#CorrespondenceForm").hasClass("col-sm-6")) {
                //    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                //} else 
                if ($("#CorrespondenceForm").hasClass("col-sm-9")) {
                    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-12");
                    $("#noDocument").removeClass("initialImage");
                    $("#noDocument").addClass("HideFormImage");
                }
            }
            else {
                $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                $("#CorrespondenceForm").fadeIn("medium");
            }
        });
}

function ShowForm(formToShow) {
    $("#noDocument").removeClass("HideFormImage");
    $("#noDocument").addClass("initialImage");
    if (formToShow == "NotesForm") {
        GetNotes();
    }
    if (formToShow == "AttachmentForm") {
        GetAttachments('attachmentsClick');
    }
    if (formToShow == "LinkedMails") {
        GetLinkedMails();
    }
    if ($('#' + formToShow).is(':visible')) return;
    else {
        if (!isBreakpoint("xs")) {
            if (formToShow == "NotesForm" || formToShow == "AttachmentForm" || formToShow == "LinkedMails") {//|| formToShow == "TransferForm"
                $('#IndexesForm').addClass("hideElement");
                $('#IndexesForm').fadeOut("medium");
                if ($('#NotesForm').is(':visible')) {
                    $('#NotesForm').fadeOut("medium",
                            function () {
                                $('#' + formToShow).fadeIn("medium");
                                return;
                            });
                }
                else {
                    if ($('#LinkedMails').is(':visible')) {
                        $('#LinkedMails').fadeOut("medium",
                                function () {
                                    $('#' + formToShow).fadeIn("medium");
                                    return;
                                });
                    }
                    else {
                        if ($('#AttachmentForm').is(':visible')) {
                            $('#AttachmentForm').fadeOut("medium",
                                    function () {
                                        $('#' + formToShow).fadeIn("medium");
                                        return;
                                    });
                        }
                        else {
                            if ($("#CorrespondenceForm").hasClass("col-sm-12")) {
                                $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                            }
                            //if ($("#CorrespondenceForm").hasClass("col-sm-9")) {
                            //    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-6");
                            //} else {
                            //    if ($("#CorrespondenceForm").hasClass("col-sm-12")) {
                            //        $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                            //    }
                            //}
                            $('#' + formToShow).fadeIn("medium");
                        }
                    }
                }
            }
            else {
                if ($("#CorrespondenceForm").hasClass("col-sm-12")) {
                    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                }
                //if ($("#CorrespondenceForm").hasClass("col-sm-9")) {
                //    $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-6");
                //} else {
                //    if ($("#CorrespondenceForm").hasClass("col-sm-12")) {
                //        $("#CorrespondenceForm").attr("class", "col-xs-12 col-sm-9");
                //    }
                //}
                $('#NotesForm').fadeOut("medium");
                //$('#TransferForm').fadeOut("medium");
                $('#LinkedMails').fadeOut("medium");
                $('#AttachmentForm').fadeOut("medium");
                $('#' + formToShow).fadeIn("medium");
                $('#IndexesForm').removeClass("hideElement");
            }
        }
        else {
            $("#CorrespondenceForm, #AttachmentForm, #NotesForm, #LinkedMails, #IndexesForm").fadeOut("medium").promise().done(function () {//, #TransferForm
                $('#' + formToShow).fadeIn("medium");
            });
        }
    }
}

function ExpandData(element, expand) {
    var $input = $(element);
    if ($input.attr("src") == "apps/ctsVIP/Resources/Images/ExpandButton.png") {
        $input.closest(".row").next(".row").slideDown("slow", function () {
            $input.attr("src", "apps/ctsVIP/Resources/Images/CollapseButton.png");
        });
    }
    else {
        if (expand !== true) {
        $input.closest(".row").next(".row").slideUp("slow", function () {
            $input.attr("src", "apps/ctsVIP/Resources/Images/ExpandButton.png");
        });
        } else {
            $input.closest(".row").next(".row").slideDown("slow", function () {
                $input.attr("src", "apps/ctsVIP/Resources/Images/CollapseButton.png");
            });
        }
    }
}

function ClearTransferForm() {
    $('#ReceivingEntitiesInput').scombobox('val', '0');
    $('#PurposeInput').scombobox('val', '0');
    $('#TransferDueDateInput').val('');
    $('#InstructionsInput').val('');
    $("#PublicInstructionInput").prop("checked", true);
    $("#CcedInput").prop("checked", false);
}

function RemoveTransferContact(element) {
    ShowConfirmation(resources_Title, resources_DeleteContactConfirmation, function () {
        var $input = $(element);
        $input.closest("li").remove();
        //$("#TransferContactList > li").each(function () {
        //    var index = $(this).index() + 1;
        //    $(this).data('count', index);
        //    //$(this).attr('data-count', index);
        //});
    }, null, true);
}

function EditTransferContact(element) {
    var $input = $(element);
    var liElement = $input.closest("li");
    $('#ReceivingEntitiesInput').scombobox('val', $(liElement).data('entityvalue'));
    $('#PurposeInput').scombobox('val', $(liElement).data('purposevalue'));
    $('#TransferDueDateInput').val($(liElement).data('duedatevalue'));
    $('#InstructionsInput').val($(liElement).data('instructionsvalue'));
    $("#PublicInstructionInput").prop("checked", $(liElement).data('publicvalue'));
    $("#CcedInput").prop("checked", $(liElement).data('ccedvalue'));
    $("#TransferContactNumber").val($(liElement).data('count'));
    $('#TransferForm > div > div > div > div:nth-child(2)').scrollTop(0);
    isTransferEdit = true;
}

function CheckTransferDate(date) {
    var transferDueDate = null;
    var transferDueDate = convertDates(calendarType, 'gregorian', $("#TransferDueDateInput").val().split("/")[2], $("#TransferDueDateInput").val().split("/")[1], $("#TransferDueDateInput").val().split("/")[0]);
    var chunk0 = transferDueDate.split('-');
    var chunks = chunk0[0].split('/');
    var formattedDate = chunks[1] + '/' + chunks[0] + '/' + chunks[2];
    if (new Date() < new Date(formattedDate) || ((new Date()).getDate() == (new Date(formattedDate)).getDate() && (new Date()).getMonth() == (new Date(formattedDate)).getMonth() && (new Date()).getFullYear() == (new Date(formattedDate)).getFullYear())) return true
    else return false;
}

function CloseCorrespondencePage(element) {
	debugger;
    window.parent.$("#MainIframe").fadeOut("medium", function () {
        window.parent.$("#LogoContainer").fadeIn("medium", function () {
            window.parent.$("#MailboardButtons").fadeIn("medium", function () {
                if (window.parent.$(".searchHomeButton").hasClass("activeThumbnail")) {
                    window.parent.$("#MailboardSearch").addClass("DisplayBlock");
                    //thumbnail searchHomeButton activeThumbnail
                }
                window.parent.$("#GridContainer").show();
                window.parent.ResizeMainContainer();
                window.parent.$("#MainIframe").attr("src", "");
                parent.BuildGrid(1);
            });
        });
    });
}

function DiscardCheckOutButtonVIP_Click() {
	DiscardCheckOutVIPFunction();
}

function DiscardCheckOutVIPFunction()
{
	    var data = JSON.stringify({
            docId : getQuerystring('documentId', ''),
            sessionDescription: null,
            viewerOpenMode: 0,
            dmshdsdkey : null
	    });
	    CallWebMethod("CTSC?C=discardcheckoutvipviewer", data, function (data) {
	    	
	    });
}

function CheckInButtonVIP_Click(){
	var data = JSON.stringify({
        docId : getQuerystring('documentId', '')
    });
	CallWebMethod("CTSC?C=checkinvipviewer",data, function (data) {
    	
    });
}

function Transfer() {
    var documentId = getQuerystring('documentId', '');
    var transferId = getQuerystring('transferId', '');
    //var url = showPage+"Transfer.html&documentId=" + documentId + "&transferId=" + transferId + "&CategoryId=" + getQuerystring('documentCategoryId', '') + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
    
  	var jsAddOn =  "apps/ctsVIP/scripts/CtsVip/TransfersInlineForm.js";
  /* var  url = CtsWebUrl + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName='+window.name+'&DocumentIds=' + documentId  + '&TransferIds=' + transferId  + '&StatusId=&CategoryId=' + getQuerystring("documentCategoryId", "") + '&delegationGctId=' + $("#DelegatedUserGtIdHidden").val() + '&delegationDeptId='+$('#DelegatedUserGtIdHidden').val()+"&JSADDON="+jsAddOn+"&appName=ctsVIP";
    OpenDialog('DialogIframe', 'DialogDiv', url, $(window.parent).width()-100, 560, resources_MultipleTransfer, false);

    */

   var url = 'ShowTransferPage?Template=apps/ctsVIP/templates/DynamicTransferPage.html&UseFM=yes&UseDF=yes&Mode='+''+'&DocumentIds=' + documentId + '&TransferIds=' + transferId + '&StatusIds=' + '' + '&DocumentCategoryId=' + getQuerystring("documentCategoryId", "") + "&delegationGctId=" + $("#DelegatedUserGtIdHidden").val()+"&delegationDeptId="+$('#DelegatedUserGtIdHidden').val()+"&applicationName=ctsVIP";
   OpenDialog('DialogIframe', 'DialogDiv', url, 1250, 650, resources_MultipleTransfer, false);


}


function DoMultiTransfer(postedData) {
    var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    CallWebMethod(requestUrl,JSON.stringify({data:postedData}) , function (retVal) {
        GetHomeParentWindow(window).HideMask();
        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
            Alert(resources_SuccessfullyTransferred);
            CloseCorrespondencePage($(".navbar .actionMenu div:first-child"));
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
        Alert(resources_CallFailed)
    });
}

//Dismiss Copy
function DissmissCopy() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var isValid = false;
        if (data.IsLocked) {
            var receiverName = '';
            if (data.TransferReceivedByUser != null) {
                var gctId = data.TransferReceivedByUser.GctId;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    receiverName = data.TransferReceivedByUser.FullNameAr;
                } else {
                    receiverName = data.TransferReceivedByUser.FullName;
                }
                if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                    isValid = true;
                }
                else {
                    Alert(resources_LockedBy + ": " + receiverName);
                }
            }
        } else {
            isValid = true;
        }
        if (isValid) {
            if (data.Purpose.Value != CCedPurpose) {
                Alert(resources_CantDismissTransfer);
            } else {
                window.parent.ShowConfirmation(resources_DismissLetter, resources_DismissTransferConfirmation, function () {
                    window.parent.DissmissCopy(data.TransferId, window.name);
                });
            }
        }
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function ClearNotesForm() {
    $('#NotesInput').scombobox('val', '0');
    $("#PrivateInput").prop("checked", false);
    $(".jqte_editor").text("");
}

function RemoveNote(element) {
	parent.reappearIframeIeIssue("true");
    var $input = $(element);
    var liElement = $input.closest("li");
    if ($('#TokenHidden').val() != $(liElement).data('userid')) {
    	AlertIE(resources_NoPermissionToDeleteNote);
        return;
    }
    ShowConfirmationIEIssue(resources_DeleteNote, resources_DeleteNoteConfirmation, function () {
        var data = {
            token: document.getElementById("TokenHidden").value,
            noteId: parseInt($(liElement).data('noteid'))
        };
        var postedData = JSON.stringify(data);
        CallWebMethod(document.getElementById("ActionsUrlHidden").value + 'DeleteNote', postedData, function () {
            $("#EditedNoteIdHidden").val('');
        	var ua = window.navigator.userAgent;
            var msie = ua.indexOf("MSIE ");
            if (msie > 0 || !!navigator.userAgent.match(/Trident.*rv\:11\./))  // If Internet Explorer, return version number
            {}
            else{
            	AlertIE(resources_NoteDeletedSuccessfully);
            }
            GetNotes();
        }, null);
    }, null);
}

var isEdit = false;
function EditNote(element) {
    var $input = $(element);
    var liElement = $input.closest("li");
    if ($('#TokenHidden').val() != $(liElement).data('userid')) {
        Alert(resources_NoPermissionToEditNote);
        return;
    } else {
        isNoteEdit = true;
       // var url = showPage+"NotesForm.html&EditedNoteIdHidden=" + $(liElement).data('noteid') + "&PrivateInput=" + $(liElement).data('status') + "&isNoteEdit=true&viewMode=" + getQuerystring('viewMode', '');
       var JSADDON = "apps/ctsVIP/scripts/CtsVip/NotesForm.js";
       var url = CtsWebUrl + 'Templates/NotesForm.html&UseFM=yes&DocumentId=' + getQuerystring('documentId', '') + '&noteId=' + $(liElement).data('noteid') + "&delegationGctId="+"&appName=ctsVIP"+"&JSADDON="+JSADDON;
        
        window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, 800, 400, resources_AddNote, false, function () {
            GetNotes();
        });

        //$("#EditedNoteIdHidden").val($(liElement).data('noteid'));
        //$("#PrivateInput").prop("checked", $(liElement).data('status'));
        //$.ajax({
        //    url: document.getElementById("ActionsUrlHidden").value + 'GetNote?token=' + document.getElementById("TokenHidden").value + '&noteId=' + $(liElement).data('noteid')
        //}).then(function (data) {
        //    $('.jqte_editor').html(data.Text);
        //});
    }
}

//Functions for Notes form

var NoteStore = [];
function FillTemplate() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'NotesTemplates',
        cache: false
    }).then(function (data) {
        var htmlTempalte = "";
        for (var i = 0; i < data.length ; i++) {
            htmlTempalte += "<option value='" + i + "'>" + data[i].Key + "</option>";
            NoteStore.push({ Id: i, Value: data[i].Value });
        }
        $('#NotesInput').html(htmlTempalte);
        $('#NotesInput').scombobox({
            placeholder: resources_NoteTemplates,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
        $('#NotesInput').change(function () {
            var noteIndex = $('#NotesInput').find(":selected").val();
            $('.jqte_editor').html(NoteStore[noteIndex].Value);
        });
    });
}

function GetNotes() {
    $("#notesList").html("");
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetNotes&token=' + document.getElementById("TokenHidden").value + '&docId=' + getQuerystring('transferId'),
    }).then(function (data) {
        var noteCount = 0;
        var html = "";
        var author;
        var isPrivate;
        for (var i = 0; i < data.length; i++) {
            noteCount++;
            if (document.getElementById("LanguageHidden").value.toLowerCase() == "ar") { author = data[i].UserNameAr }
            else {
                author = data[i].UserName;
            }
            html += '<li class="list-group-item" data-author="' + author + '" data-status="' + data[i].Private +
                '" data-date="' + getDate(data[i].Date) +
                '" data-count="' + noteCount +
                '" data-userid="' + data[i].UserId +
                '" data-noteid="' + data[i].Id + '">' +
                '<div class="row"><div class="col-xs-12" style="font-size: 14px;">' +
                '<span>' + resources_Author + ' : </span><span>' + author + '</span>' +
                '<img id="ExpandButtonId" title="Expand" class="iconExpandButton" onclick="ExpandData(this)" src="apps/ctsVIP/Resources/Images/ExpandButton.png">' +
                '</div></div>' +
                '<div class="row hideElement">' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_Date + ' : </span><span>' + getDate(data[i].Date) + '</span></div>';
            if (data[i].Private) {
                isPrivate = resources_Yes;
            }
            else {
                isPrivate = resources_No;
            }
            html +=
                '<div class="col-xs-12 linkedMailsClass" linkedMailsClass><span>' + resources_Private + ' : </span><span>' + isPrivate + '</span></div>' +
                '<div class="col-xs-12 linkedMailsClass" linkedMailsClass><span>' + resources_Note + ' : </span><span>' + data[i].Text + '</span></div>' +
                '</div>';
            if (getQuerystring('viewMode', '') != "true") {
                html += '<div class="row"><div class="col-xs-12">' +
                '<img id="RemoveButtonId" title="' + resources_Delete + '" class="iconButton" onclick="RemoveNote(this)" src="apps/ctsVIP/Resources/Images/RemoveButton.png"><img id="EditButtonId" title="Edit" class="iconButton" onclick="EditNote(this)" src="apps/ctsVIP/Resources/Images/EditButton.png"></div>' +
                '</div>';
            }
            html += '</li>';
        }
        $("#notesList").append(html);
        if (noteCount > 0) {
            $("span[resourcekey='resources_Notes']").html($("span[resourcekey='resources_Notes']").html().split('<')[0] + ' <span class="spanNotification pinkNot blink-image notesBlink" >' + noteCount + '</span>');
            $("#notesFormBlink").html($("span[resourcekey='resources_Notes']").html().split('<')[0] + '');
        } else {
            $("span[resourcekey='resources_Notes']").html($("span[resourcekey='resources_Notes']").html().split('<')[0]);
        }
        ExpandData($('.iconExpandButton'), true);
    });
    parent.reappearIframeIeIssue("false");
}

function GetLinkedMails() {
    $("#LinkedList").html("");
    var url = document.getElementById("ActionsUrlHidden").value + 'LinkedMailsList';
    url='CTSC?C=LinkedMailsList';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: getQuerystring('documentId', '')
    });
    CallWebMethod(url, data, function (data) {
        var linkCount = 0;
        var html = "";
        var author;
        var isPrivate;
        for (var i = 0; i < data.LinkedMailsListResult.length; i++) {
            linkCount++;
            //var DocumentCategory = document.getElementById("LanguageHidden").value.toLowerCase() == "ar" ? data.LinkedMailsListResult[i].LinkedDocumentInfo.DocumentCategory.NameAr : data.LinkedMailsListResult[i].LinkedDocumentInfo.DocumentCategory.Name;
            var LinkedBy = document.getElementById("LanguageHidden").value.toLowerCase() == "ar" ? data.LinkedMailsListResult[i].LinkedByAr : data.LinkedMailsListResult[i].LinkedBy;
            html += '<li class="list-group-item" data-ReferenceNumber="' + data.LinkedMailsListResult[i].ReferenceNumber + '" data-date="' + new Date(data.LinkedMailsListResult[i].Date.match(/\d+/)[0] * 1).toISOString().slice(0, 10).replace(/-/g, "/") +
                /*'" data-docCategoryName="' + DocumentCategory +*/
                '" data-linkedBy="' + LinkedBy +
                '" data-userid="' + data.LinkedMailsListResult[i].UserId +
                '" data-documentId="' + data.LinkedMailsListResult[i].LinkedDocumentId +
                '" data-linkid="' + data.LinkedMailsListResult[i].Id + '">' +
                '<div class="row"><div class="col-xs-12" style="font-size: 14px;">' +
                '<span>' + resources_ReferenceNumber + ' : </span><span>' + data.LinkedMailsListResult[i].ReferenceNumber + '</span>' +
                '<img id="ExpandButtonId" title="Expand" class="iconExpandButton" onclick="ExpandData(this)" src="apps/ctsVIP/Resources/Images/ExpandButton.png">' +
                '</div></div>' +
                '<div class="row hideElement">' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_LinkedDate + ' : </span><span>' + new Date(data.LinkedMailsListResult[i].Date.match(/\d+/)[0] * 1).toISOString().slice(0, 10).replace(/-/g, "/") + '</span></div>' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_Category + ' : </span><span>' + 'DocumentCategory' + '</span></div>' +
                '<div class="col-xs-12 linkedMailsClass"><span>' + resources_LinkedBy + ' : </span><span>' + LinkedBy + '</span></div>';
            var imgDiv = '<div class="row"><div class="col-xs-12">';
            if (getQuerystring('viewMode', '') != "true") {
                imgDiv += '<img id="RemoveButtonId" title="' + resources_Delete + '" class="iconButton" onclick="RemoveLink(this)" src="apps/ctsVIP/Resources/Images/RemoveButton.png">';
            }
            imgDiv += '<img id="OpenButtonId" title="' + resources_Open + '" class="iconButton" onclick="OpenLink(this)" src="apps/ctsVIP/Resources/Images/Read.svg">';
            html += imgDiv + '</div></div></li>';
        }
        $("#LinkedList").append(html);
        if (linkCount > 0) {
            $("span[resourcekey='resources_LinkedMails']").html($("span[resourcekey='resources_LinkedMails']").html().split('<')[0] + ' <span class="spanNotification pinkNot blink-image linksBlink" >' + linkCount + '</span>');
            $("#LinkedMailsForm").html($("span[resourcekey='resources_LinkedMails']").html().split('<')[0] + '');
        } else {
            $("span[resourcekey='resources_LinkedMails']").html($("span[resourcekey='resources_LinkedMails']").html().split('<')[0]);
        }
        ExpandData($('.iconExpandButton'), true);
    });
}

function OpenLink(element) {
    var $input = $(element);
    var liElement = $input.closest("li");

    var documentId = $(liElement).data('documentid');
    
/*	String token 		= getParamS("token", "");
    String transferId   = getParamS("transferId", "");
    String  canOpen   	= "true";
    String mode         = getParamS("mode","");
    String delegatedUserGctId  = getParamS("delegatedUserGctId", "");*/
//    var url = document.getElementById("ActionsUrlHidden").value + 'CheckDocumentUserPermissionLink';
     
            var url = showPage+"OpenLinkedMail.html&token=" + $("#TokenHidden").val() + "&documentId=" + documentId + "&viewMode=true";
            window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), "", false);
        
}

function SaveNote(element) {
    if ($('.jqte_editor').text() == '') {
        Alert(resources_EnterANote);
    } else {
        //if (!doubleClick) {
        //    doubleClick = true;
        //var elementCount = $("#notesList > li").length;
        GetHomeParentWindow(window).ShowMask();
        var delegateUser = 0;
        if ($("#EditedNoteIdHidden").val() == "" || $("#EditedNoteIdHidden").val() == null || $("#EditedNoteIdHidden").val() == undefined) {
            isNoteEdit = false;
        }
        else {
            isNoteEdit = true;
        }
        var noteId = $("#EditedNoteIdHidden").val();
        var data = null;
        var postedData = '';
        var methodName = 'AddNote';
        if (isNoteEdit) {
            data = {
                token: document.getElementById('TokenHidden').value,
                noteId: noteId,
                noteText: $('.jqte_editor').html(),
                isPrivate: $('#PrivateInput').prop('checked')
            };
            postedData = JSON.stringify(data);
            methodName = 'EditNote';
        } else {
            data = {
                token: document.getElementById('TokenHidden').value,
                documentId: getQuerystring('documentId', ''),
                transferId: getQuerystring('transferId', ''),
                note: $('.jqte_editor').html(),
                isPrivate: $('#PrivateInput').prop('checked'),
                delegatedUserGctId: ($('#DelegatedUserGtIdHidden').val() != "" ? $('#DelegatedUserGtIdHidden').val() : "")
            };
            postedData = JSON.stringify(data);
        }
        $.ajax({
            type: "POST",
            url: document.getElementById("ActionsUrlHidden").value + methodName,
            data: JSON.parse(postedData),
            error: function (xhr) {
            }
        }).then(function () {
            if (isNoteEdit) {
                isNoteEdit = false;
                $("#EditedNoteIdHidden").val('');
                $(".jqte_editor").text("");
                Alert(resources_NoteEditedSuccessfully);
            }
            else {
                isNoteEdit = true;
                $(".jqte_editor").text("");
                Alert(resources_NoteAddedSuccessfully);
            }
            GetNotes();
            GetHomeParentWindow(window).HideMask();
        }).fail(function (xhr) {
            GetHomeParentWindow(window).HideMask();
            Alert(xhr);
        });
    }
}

function GetAttachments(onLoad) {
    $('#attachmentsList').html("");
    
    var itmID = '';
    var lstID = '';
    var firstItmID = '';
    var firstLstID = '';
    var AttachmentID = '';
    var methodName = document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements';
    var data = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
        documentId: getQuerystring('documentId', '')
    });
    CallWebMethod(methodName, data, function (data) {
        var resultData = data.GetDocumentAttachementsResult;
        var fileCount = 0;
        var isOriginalMail = false;
        for (var i = 0; i < resultData.length; i++) {
            if (resultData[i].IsFile !== "true") {
                if (resultData[i].Name === 'Attachments') {
                    AttachementFolderId = resultData[i].FolderId;
                }
                continue;
            }
            if(firstItmID=='' && firstLstID ==''){
        		firstItmID = resultData[i].ItemId;
        		firstLstID = resultData[i].ListId;
        	}
            
            if (resultData[i].IsFile === "true") {
                fileCount++;
            } 
            if (resultData[i].IsOriginalMail === "true") {
            	itmID = resultData[i].ItemId;
            	lstID = resultData[i].ListId;
                isOriginalMail = true;
            }
            AttachmentID=resultData[i].Id;
//            else 
//            {
//            	isOriginalMail = false;
//            }
            var listLi = document.createElement("li");
            listLi.setAttribute("class", "list-group-item");
            listLi.setAttribute("data-listid", resultData[i].ListId);
            listLi.setAttribute("data-itemid", resultData[i].ItemId);
            listLi.setAttribute("data-documentid", resultData[i].documentId);
            listLi.setAttribute("data-fileid", resultData[i].Id);
            listLi.setAttribute("data-fileguid", resultData[i].FileGuid);

            //$(listLi).click(function () {
            //    RefreshViewer($(this).data("itemid"), $(this).data("listid"))
            //});

            var listLiRow = document.createElement("div");
            listLiRow.setAttribute("class", "row");
            var listNumberColumn = document.createElement("div");
            listNumberColumn.setAttribute("class", "col-xs-3 col-sm-2");
            var clipImage = document.createElement("img");
            clipImage.src = "apps/ctsVIP/Resources/Images/Clip.png"
            
        	var historyImage = document.createElement("img");
            historyImage.src = "apps/ctsVIP/Resources/Images/history_grey_192x192.png"
//        	historyImage.setAttribute("class", "HistoryClass");
            historyImage.setAttribute("title", resources_history);
            historyImage.setAttribute('height', '30px');
            historyImage.setAttribute('width', '30px');

            var viewerImage = document.createElement("img");
            viewerImage.src = "apps/ctsVIP/Resources/Images/viewer.png"
        	viewerImage.setAttribute("title", resources_viewerVIP);
            viewerImage.setAttribute('height', '30px');
            viewerImage.setAttribute('width', '30px');
            
            var signImage = document.createElement("img");
            signImage.src = "apps/ctsVIP/Resources/Images/signing.png"
        	signImage.setAttribute("title", resources_Sign);
            signImage.setAttribute('height', '30px');
            signImage.setAttribute('width', '30px');
            	
            var listNumber = document.createElement("span");
            if (resultData[i].IsOriginalMail !== true) {
                listNumber.innerText = fileCount;
            }
            
//            var buttonViewer = document.createElement('input');
//            buttonViewer.setAttribute('type', 'button');
//            buttonViewer.setAttribute('value', 'View');

//            var buttonHistory = document.createElement("BUTTON");
//            var historyLabel = document.createTextNode("History"); // Create a text node
//            buttonHistory.appendChild(historyLabel);               // Append the text to <button>
            
            
            var listThumbnailColumn = document.createElement("div");
            listThumbnailColumn.setAttribute("class", "col-xs-9 col-sm-10");
            var thumbnailImageAnchor = document.createElement("a");
            thumbnailImageAnchor.setAttribute("class", "thumbnail");

            $(thumbnailImageAnchor).click(function () {
//                RefreshPDF($(this).closest("li").data("itemid"), $(this).closest("li").data("listid"))
            	debugger;
                RefreshViewerFn($(this).closest("li").data("itemid"), $(this).closest("li").data("fileid"), "" ,false,"checkIn");
            });
            
            var thumbnailImage = document.createElement("img");
            //thumbnailImage.setAttribute("src", "Resources/Images/" + resultData[i].AttachmentImage);
            thumbnailImage.setAttribute("src", "apps/ctsVIP/Resources/Images/SingleReportIcon.png");
            thumbnailImage.setAttribute("id", "singleReportId");
            var thumbnailCaptionAnchor = document.createElement("div");
            thumbnailCaptionAnchor.setAttribute("class", "caption");
            var thumbnailCaption = document.createElement("p");
            $(thumbnailCaption).text(resultData[i].Name);
            $(thumbnailCaptionAnchor).append(thumbnailCaption);
            $(thumbnailImageAnchor).append(thumbnailImage);
            $(listThumbnailColumn).append(thumbnailImageAnchor);
            $(listThumbnailColumn).append(thumbnailCaptionAnchor);
            $(listNumberColumn).append(clipImage);
            $(listNumberColumn).append(listNumber);
            $(listNumberColumn).append("<br>");
            $(listNumberColumn).append("<br>");
            $(listNumberColumn).append(historyImage);
            $(listNumberColumn).append(viewerImage);
            $(listNumberColumn).append(signImage);
//            $(listNumberColumn).append(buttonViewer);
//            $(listNumberColumn).append(buttonHistory);
            $(listLiRow).append(listNumberColumn);
            $(listLiRow).append(listThumbnailColumn);
            $(listLi).append(listLiRow);
            $("#attachmentsList").append(listLi);
            
//            if(isOriginalMail)
//            {
//                RefreshViewer(resultData[i].ItemId, resultData[i].ListId);
//                $("#viewerIframe").show();
//                $("#noDocument").hide();
//            }
            
            $(viewerImage).click(function () {     
//            	RefreshViewer($(this).closest("li").data("itemid"), $(this).closest("li").data("listid"));
            	debugger;
            	RefreshViewerFn($(this).closest("li").data("itemid"), $(this).closest("li").data("fileid"), "" ,true,"checkOut");
            });
            
            $(signImage).click(function () {  
            	var selectedItemId = $(this).closest("li").data("itemid");
            	var selectedListId = $(this).closest("li").data("Id");
            	
                window.parent.ShowConfirmation(resources_SignDocument, resources_SignDocumentConfirmation +'?', function () {
                	var docURI = window.location.href.substring(0, window.location.href.indexOf("ShowPage"))+"AisManager?Action=ViewDoc&Location=getDocs:///DocMapCSDOCS.dPortal/"+selectedItemId;
                	
                	var c=document.getElementById("appletContainer");
                	c.innerHTML=makeApplet(docURI);
                	callAppletToSignDoc(selectedItemId,selectedListId);
                    
                	
                }, null, true);
            });
            
           function callAppletToSignDoc(selectedItemId,selectedListId){
        	   try{
					signApplet = document.getElementById('XSignApplet');
					signApplet.setDebug(true);
					signApplet.SetCertificate();
//       	        signApplet.getCertInfo();
					window.parent.HideMask();
                  if(signApplet.CertificateIsOk()){                               
                      if(signApplet.signPDF()){                                      
                           Alert(resources_SignDocumentSuccess);
						   if(signApplet.IsTypeBytes()){
								var bytes = signApplet.GetFileAsBytes();
								
								saveSignedVersion(bytes,selectedItemId,selectedListId);
							}
                      }else{                                                      
                          Alert(resources_SignDocumentFail);                                   
                      }                                                           
                  }else{                                                          
                	  Alert(resources_SignDocumentCertificate);           
                  }                                                               
              }catch(e){  
            	  alert(e.message);
            	  window.parent.HideMask();
                  Alert(resources_SignDocumentBrowserIssue);                                               
              } 
           }
            
           function makeApplet(inputFile){
    			return '<applet id="XSignApplet" name="XSignApplet" jnlp_href="apps/ctsVIP/templates/sign.jnlp" width="0" height="0">'+
                '<param name="inputfile" value="'+inputFile+'" >'+
    			'<param name="inputtype" value="uri" >'+
    			'<param name="outputtype" value="byte" >'+
    			'<param name="byPassGUI" value="true" >'+
    			'<param name="visible" value="false" >'+
    			'<param name="metadata" value="" >'+
    			'<param name="reasoncaption" value="NewReasonCaption: " >'+
    			'<param name="locationcaption" value="NewLocationCaption: " >'+
    			'</applet> ';
    		}
           
		    function saveSignedVersion(bytes,selectedItemId,selectedListId){
			   
		    	var docURI = "getDocs:///DocMapCSDOCS.dPortal/"+selectedItemId;
			   	var data = {
					docURI: docURI,
					arrayB: JSON.stringify(bytes)
			   	};
			   	
	              $.ajax({
		              type: "POST",
		              async: false,
		              url: "CTSC?C=addingsignedversionvip" ,
		              data: data,
		              success: function(retVal) 
		              {
		            	  if(retVal == 'true'){
		            		  Alert(resources_SignDocumentSuccess);
		            		  ShowForm('AttachmentForm');
		            		  debugger;
		            		  RefreshViewerFn(selectedItemId, selectedListId, "" ,false,"checkIn");
		            	  }else{
		            		  Alert(resources_SignDocumentFail);
		            	  }
					   		
		              },  error: function(fail) 
		              {
		            	  Alert(resources_SignDocumentFail);
		              }
		          });
	              window.parent.HideMask();
		    }

            
        	$(historyImage).click(function () {
        		parent.reappearIframeIeIssue("true");
            	var url = 'ShowPage?Template=apps/ctsc/templates/'
                	/*showPage*/ +'Templates/FileHistory.html&UseFM=yes&DocumentId=' + $(this).closest("li").data("documentid")
                                   + '&fileId=' + $(this).closest("li").data("fileid")
                                   + '&readOnly=true'
                                   + '&FileGuid=' + $(this).closest("li").data("fileguid");
                OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 400, resources_FileHistory, false, false);
            });
            
        }
        //alert();
        if (fileCount > 0) {
            $("span[resourcekey='resources_Attachments']").html($("span[resourcekey='resources_Attachments']").html().split('<')[0] + ' <span class="spanNotification pinkNot blink-image attachementBlink" >' + fileCount + '</span>');
            //$("span[resourcekey='resources_TheAttachments']").html($("span[resourcekey='resources_TheAttachments']").html().split('<')[0] + ' <span class="notificationNumber" >' + fileCount + '</span>');

            $("#attachmentsNumber").html(resources_ThereAre + " " + fileCount + " " + resources_Attachmentss);
        } else {
            $("span[resourcekey='resources_Attachments']").html($("span[resourcekey='resources_Attachments']").html().split('<')[0]);
            $("span[resourcekey='resources_TheAttachments']").html($("span[resourcekey='resources_TheAttachments']").html().split('<')[0]);
            $("#attachmentsNumber").html(resources_ThereAre + " " + fileCount + " " + resources_Attachmentss);
        }

        if(onLoad && onLoad != "attachmentsClick"){
	        if (!isOriginalMail) {
	            if (fileCount > 0 && firstItmID !='' && firstLstID !='') {
	            	debugger;
	            	RefreshViewerFn(firstItmID,firstLstID, "" ,false,"checkIn");
	                $("#viewerIframe").show();
	                $("#noDocument").hide();
	            } else {
	                var noDocumentImg;
	                if (calendarLanguage == "ar") {
	                    noDocumentImg = "apps/ctsVIP/Resources/Images/NoDocument-Ar.png";
	                } else {
	                    noDocumentImg = "apps/ctsVIP/Resources/Images/NoDocument-En.png";
	                }
	                $("#viewerIframe").hide();
	                $("#noDocument").show();
	                $("#noDocument").attr("src", noDocumentImg);
	            }
	        } else {
	            var obj = $.grep(resultData, function (e) { return e.IsFile == true && e.IsOriginalMail == true; });
	            if (obj.length > 0) {
	            	debugger;
	                RefreshViewerFn(obj[0].ItemId,obj[0].Id, "" ,false,"checkIn");
	                $("#viewerIframe").show();
	                $("#noDocument").hide();
	            }
	        }
        }
        
        if(itmID != '')
        {
    	  if(onLoad && onLoad != "attachmentsClick")
		  {
    		  debugger;
    		  RefreshViewerFn(itmID, AttachmentID, "" ,false,"checkIn");
		  }
          $("#viewerIframe").show();
          $("#noDocument").hide();
        }

    }, function (error) {
        GetMainParentWindow(window).ShowAlert("error", resources_Error, resources_AnErrorOccured);
    });
    parent.reappearIframeIeIssue("false");
}

function AddNote() {
    var documentId = getQuerystring('documentId', '');
    var transferId = getQuerystring('transferId', '');
    //var url = showPage+"NotesForm.html&documentId=" + documentId + "&transferId=" + transferId;
    var url = CtsWebUrl+"Templates/NotesForm.html&UseFM=yes&TransferId=" + transferId + "&DocumentId=" + documentId + "&delegationGctId=";
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, 800, 400, resources_AddNote, false, function () {
        GetNotes();
    });
}

function AddAttachment() {
    var documentId = getQuerystring('documentId', '');
    //var url = showPage+"UploadForm.html&DocumentId=" + documentId + "&folderId=" + AttachementFolderId;
    var url= CtsWebUrl+ 'Templates/Capture.html&UseFM=yes&DocumentId=' + documentId  + '&folderId=' + AttachementFolderId;
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, 850, 450, resources_AddAttachment, false, function () {
        GetAttachments();
    });
}

function GenerateSingle() {
    PrepareForSignature(false);
}

function GenerateMultiple() {
    PrepareForSignature(true);
}

function PrepareForSignature(generateMultiple) {

    window.parent.ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetOrginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + getQuerystring('documentId', '') + '&loadContent=false',
        cache: false
    }).then(function (data) {
        if (data != null && data !== "") {
            if (data.Name.slice((data.Name.lastIndexOf(".") - 1 >>> 0) + 2).toLowerCase() != "pdf" || generateMultiple) {
                if (generateMultiple && window.parent.receipients.length < 2) {
                    Alert(resources_SelectMultiReceivingEntity);
                    window.parent.HideMask();
                    return false;
                }

                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'PrepareForSignature?token=' + document.getElementById("TokenHidden").value + '&documentId=' + getQuerystring('documentId', '') + '&generateMultiple=' + generateMultiple,
                }).then(function () {
                    GetAttachments();
                    LoadViewer();
                    window.parent.HideMask();
                });
            } else {
                Alert(resources_alreadyGenerated);
                window.parent.HideMask();
            }
        }
    });
}

function AddLink() {
	var url=showPage+'SearchLinkedMail.html&DocumentId=' + getQuerystring('documentId', '') + "&delegationGctId=" + getQuerystring("delegationGctId", "");
	url=CtsWebUrl+"Templates/SearchLinkedMail.html&UseFM=yes&DocumentId="+ getQuerystring('documentId', '') +"&delegateId="+getQuerystring("delegationGctId", "");
    window.parent.OpenDialog('DialogIframe', 'DialogDiv', url , 1000, 450, resources_LinkedMails, false, function () {
        GetLinkedMails();
    });
}

function RemoveLink(element) {
    var $input = $(element);
    var liElement = $input.closest("li");

    var isValid = true;
    var linksIds = [];
    var linksSubjects = [];

    if ($('#ContactUserIdHidden').val() != $(liElement).data('userid')) {
        isValid = false;
    }
    linksIds.push($(liElement).data('linkid'));
    linksSubjects.push($(liElement).data('referencenumber'));
    if (!isValid) {
        Alert(resources_NoPermissionToDeleteLinkedMail);
    } else {
        window.parent.ShowConfirmation(resources_DeleteLinkedMail, resources_DeleteLinkedMailConfirmation + linksSubjects.join("") + '] ?', function () {
            var url = document.getElementById("ActionsUrlHidden").value + 'DeleteLinkedMail';
            var postedData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                linkIds: linksIds
            });
            CallWebMethod(url, postedData, function (retVal) {
                if (retVal.DeleteLinkedMailResult == true) {
                    GetLinkedMails();
                } else {
                    Alert(resources_NoPermissionToDeleteLinkedMail);
                }
            }, function (fail) {

            });
        }, null, true);
    }
}

function OpenTracking() {
    if (CtsWebUrl == null) {
        Alert(resources_ConfigCTSWEB);
    } else {
        $("#MailboardSearch").removeClass("DisplayBlock");
        var url = showPage+"VisualTracking.html&token=" + document.getElementById('TokenHidden').value + "&DocumentId=" + getQuerystring('documentId', '') + "&CtsWebUrl=" + CtsWebUrl + "&UserLangage=" + $("#LanguageHidden").val() + "&fromCorrespondence=1";
        url=CtsWebUrl+"Templates/TransferVisualTracking.html&UseFM=yes&DKey="+getQuerystring('documentId', '');
        window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTracking, false);
    }
}

function OpenTrackingTbl() 
{
	var url = "GetRecords?UseFM=yes&Template=apps/PSD/templates/Templates/transferTrackingTable.htm&DocumentId=" +getQuerystring('documentId', '');
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTrackingTbl, false);
}

function OpenWindow(iframeId, divId, url, width, height, title, resizable, draggable, closeEventHandler,curIframeId, classes, modal) {
	currentDialog = $("#" + divId).dialog({
      /*  dialogClass: classes,*/
        autoOpen: false,
        draggable: draggable,
        height: height,
        width: width,
        modal: true,
        title: title,
        resizable: resizable,
        minimizeLocation: "left",
        close: function (event, ui) {
          /*  $("#" + iframeId).prop('src', '');
            doCallBack(closeEventHandler,curIframeId,window.parent);
            $(this).dialog('destroy');*/ /*CTS J2EE*/
	    setTimeout(function () {
                $("#" + iframeId).prop('src', '');
                if (typeof (closeEventHandler) != "undefined") {
                    dialogCLosedHandler = closeEventHandler;
                    closeEventHandler();
                }
            }, 100);
            currentDialog.dialog('close');
        }
    });
    if (url.indexOf("?") > -1) {
        url += "&time=" + new Date().getTime().toString();
    } else {
        url += "?time=" + new Date().getTime().toString();
    }
    $("#" + iframeId).prop('src', url);
    currentDialog.dialog("open");
}
