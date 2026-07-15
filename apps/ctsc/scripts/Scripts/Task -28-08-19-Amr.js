var PreviousStructureName;
var PreviousUserName;
 //MHA
var calendarLanguage = 'en';    
var calendarType = 'gregorian';  
var CurrentBaseDocument = [];

//MHA
 

$(document).ready(function () {
	$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
	$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
	$('#StatusIdHidden').val(GetQueryString('StatusId'))
	$('#TransferIdHidden').val(GetQueryString('TransferId'))
	$('#ViewModeHidden').val(GetQueryString('ViewMode'))
	$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
	$("#DelegatedUserStcGtIdHidden").val(GetQueryString('delegationDeptId'))
    ShowMask();
	//skl- issue m458
	var userId= $('#TokenHidden').val();
    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMainMenu();
    } else {
        $('#tb_Actions').hide();
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetTransferById&token=' + document.getElementById('TokenHidden').value + '&transferId=' + document.getElementById("TransferIdHidden").value + '&loadDocument=true' + '&delegateId='+ $('#DelegatedUserGtIdHidden').val() + '&documentId='+ $('#DocumentIdHidden').val()
    }).then(function (result) {
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') 
        {
            PreviousStructureName = result.TransferSentByStructure.FullNameAr;
        }
        else 
        {
            PreviousStructureName = result.TransferSentByStructure.FullName;
        }

        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') 
        {
            PreviousUserName = result.TransferSentByUser.FullNameAr;
        }
        else 
        {
            PreviousUserName = result.TransferSentByUser.FullName;
        }

      /*  var url = showPage + 'Barcodes/BarcodePage.html&UseFM=yes&BarcodeText=' + result.BaseDocument.ReferenceNumber + '&CaptionAboveText=' + result.BaseDocument.CaptionAbove + '&CaptionBelowText=' + result.BaseDocument.CaptionBelow;
        var iframe = document.createElement("iframe");
        iframe.id = "ifr_barcode";
        iframe.name = "ifr_barcode";
        iframe.height = "150px";
        iframe.src = url;
        $('#BarcodeTd').html(iframe);
*/
        //sessionStorage.setItem("IncomingBaseDocument", result.BaseDocument);
        CurrentBaseDocument = result.BaseDocument;

        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            $('#SendingEntityInput').text(result.BaseDocument.Sender.FullNameAr == '' ? "----" : result.BaseDocument.Sender.FullNameAr);
        }
        else {
            $('#SendingEntityInput').text(result.BaseDocument.Sender.FullName == '' ? "----" : result.BaseDocument.Sender.FullName);
        }

        if (result.BaseDocument.DueDate != null && result.BaseDocument.DueDate != "") {
            var date = new Date(result.BaseDocument.DueDate.replace(/-/g, "/"));
          //skl - issue m458 ->
			if(isHijriSelectedForUser(userId)){
				 var hirjriTransferDate= convertDates('gregorian', calendarType, date.getFullYear(), date.getMonth() + 1, date.getDate());
				$('#DueDateField').text(getHijriTransferDate(hirjriTransferDate));
			}
			else
			{
			//skl - issue m458 <-
				$('#DueDateField').text(convertDates('gregorian', calendarType, date.getFullYear(), date.getMonth() + 1, date.getDate()));
			}//skl - issue m458 
			} else {
            $('#DueDateField').text("----");
        }
        var receipients = '';

        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            for (var i = 0; i < result.BaseDocument.Recipient.length; i++) {
                if (receipients == '') {
                    receipients = result.BaseDocument.Recipient[i].FullNameAr;
                } else {
                    receipients += ' - ' + result.BaseDocument.Recipient[i].FullNameAr;
                }
            }
        }
        else {
            for (var i = 0; i < result.BaseDocument.Recipient.length; i++) {
                if (receipients == '') {
                    receipients = result.BaseDocument.Recipient[i].FullName;
                } else {
                    receipients += ' - ' + result.BaseDocument.Recipient[i].FullName;
                }
            }
        }

        $('#ReceivingEntityInput').text(receipients == '' ? "----" : receipients);
        //$('#TransferFromPosition').text(result.Position == '' ? "----" : result.Position);
        //by layal
        /*if (result.BaseDocument.CCed != '') {
            var cced = '';
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                for (var iCced = 0; iCced < result.BaseDocument.CCed.length; iCced++) {
                    if (cced == '') {
                        cced = result.BaseDocument.CCed[iCced].FullNameAr;
                    } else {
                        cced += ' - ' + result.BaseDocument.CCed[iCced].FullNameAr;
                    }
                }
            }
            else {
                for (var iCced = 0; iCced < result.BaseDocument.CCed.length; iCced++) {
                    if (cced == '') {
                        cced = result.BaseDocument.CCed[iCced].FullName;
                    } else {
                        cced += ' - ' + result.BaseDocument.CCed[iCced].FullName;
                    }
                }
            }
            $('#CcedInput').text(cced);
        } else {
            $('#CcedInput').text("----");
        }*/

        if (result.BaseDocument.SenderDesignatedPersons != null) {
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                $('#SenderInput').text(result.BaseDocument.SenderDesignatedPersons.FullNameAr);
            }
            else {
                $('#SenderInput').text(result.BaseDocument.SenderDesignatedPersons.FullName);
            }
        } else {
            $('#SenderInput').text("----");
        }

        if (result.BaseDocument.ReceipientDesignatedPersons != null) {
            var receivers = '';
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                for (var iReceiver = 0; iReceiver < result.BaseDocument.ReceipientDesignatedPersons.length; iReceiver++) {
                    if (receivers == '') {
                        receivers = result.BaseDocument.ReceipientDesignatedPersons[iReceiver].FullNameAr;
                    } else {
                        receivers += ' - ' + result.BaseDocument.ReceipientDesignatedPersons[iReceiver].FullNameAr;
                    }
                }
            }
            else {
                for (var iReceiver = 0; iReceiver < result.BaseDocument.ReceipientDesignatedPersons.length; iReceiver++) {
                    if (receivers == '') {
                        receivers = result.BaseDocument.ReceipientDesignatedPersons[iReceiver].FullName;
                    } else {
                        receivers += ' - ' + result.BaseDocument.ReceipientDesignatedPersons[iReceiver].FullName;
                    }
                }
            }
            $('#ReceiverInput').text(receivers);
        } else {
            $('#ReceiverInput').text("----");
        }

        var delegateOnBehalf = "";

        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            if (result.TransferDelegateFrom != null) {
                delegateOnBehalf = result.TransferSentByUser.FullNameAr + " " + resources_OnBehalfOf + " ";
                $("#TransferFrom").text(result.TransferSentByStructure.FullNameAr + "/" + delegateOnBehalf + result.TransferDelegateFrom.FullNameAr);
            }
            else
            {
            	$("#TransferFrom").text(result.TransferSentByStructure.FullNameAr + "/" + result.TransferSentByUser.FullName);
            }

            var receiverTransferUser = "";
            if (result.TransferReceivedByUser.FullNameAr != null) {
                receiverTransferUser = "/" + result.TransferReceivedByUser.FullNameAr;
            }
            $("#TransferTo").text(result.TransferReceivedByStructure.FullNameAr!=null?result.TransferReceivedByStructure.FullNameAr:"" + receiverTransferUser);
            $('#PurposeField').text(result.Purpose.TextAr);
        }
        else {
            if (result.TransferDelegateFrom != null) {
            	delegateOnBehalf = result.TransferSentByUser.FullName  + " " + resources_OnBehalfOf + " ";
            	$("#TransferFrom").text(result.TransferSentByStructure.FullName + "/" + delegateOnBehalf + result.TransferDelegateFrom.FullName);
            }
            else
            {
            	$("#TransferFrom").text(result.TransferSentByStructure.FullName + "/" + result.TransferSentByUser.FullName);
            }
            
            var receiverTransferUser = "";
            if (result.TransferReceivedByUser.FullName != null) {
                receiverTransferUser = "/" + result.TransferReceivedByUser.FullName
            }
            $("#TransferTo").text(result.TransferReceivedByStructure.FullName!=null?result.TransferReceivedByStructure.FullName:"" + receiverTransferUser);
            $('#PurposeField').text(result.Purpose.Text);
        } 
       /* var urlProf = document.getElementById("ActionsUrlHidden").value + "GetProfessionByUser";
        var postedData = JSON.stringify({
            token: document.getElementById('TokenHidden').value,
            gctId: result.TransferSentByUser.GctId
        });
        CallWebMethod(urlProf, postedData, function (retVal) {
            if (retVal.GetProfessionByUserResult != null) {
                var position = retVal.GetProfessionByUserResult.Text;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    position = retVal.GetProfessionByUserResult.TextAr;
                }
                $("#TransferFromPosition").text(position);
            } else {
                $("#TransferFromPosition").text("----");
            }
        });
*/
        if (result.TransferDueDate != null && result.TransferDueDate != "") {
            var transferDate = new Date(result.TransferDueDate.replace(/-/g, "/"));
          //skl - issue m458 ->
			if(isHijriSelectedForUser(userId)){
				 var hirjriTransferDate= convertDates('gregorian', calendarType, transferDate.getFullYear(), transferDate.getMonth() + 1, transferDate.getDate());
				$('#TransferDueDateField').text(getHijriTransferDate(hirjriTransferDate));
			}
			else
			{
			//skl - issue m458 <-
				$('#TransferDueDateField').text(convertDates('gregorian', calendarType, transferDate.getFullYear(), transferDate.getMonth() + 1, transferDate.getDate()));
			}//skl - issue m458
		} else {
            $('#TransferDueDateField').text("----");
        }
        if (result.TransferDate != null && result.TransferDate != "") {
            var actualTrasferDate = new Date(result.TransferDate.replace(/-/g, "/"));
          //skl - issue m458 ->
			if(isHijriSelectedForUser(userId)){
				 var hirjriTransferDate= convertDates('gregorian', calendarType, actualTrasferDate.getFullYear(), actualTrasferDate.getMonth() + 1, actualTrasferDate.getDate());
				$('#TransferDateField').text(getHijriTransferDate(hirjriTransferDate));
				}
			else
			{
			//skl - issue m458 <-
				$('#TransferDateField').text(convertDates('gregorian', calendarType, actualTrasferDate.getFullYear(), actualTrasferDate.getMonth() + 1, actualTrasferDate.getDate()));
			}//skl - issue m458 
		} else {
            $('#TransferDateField').text("----");
        }
        if (result.TransferDescription != '') 
        {
            $('#InstrutionInput').text(result.TransferDescription);
        } else 
        {
            $('#InstrutionInput').text("----");
        }
        //By Layal
//        if (result.TransferNote != '') 
//        {
//            $('#transferNote').text(result.TransferNote);
//        } 
//        else 
//        {
//            $('#transferNote').text("----");
//        }
        
        
        HideMask();
        $('#form1').show();
    });
    $('#tb_Actions > ul > li ul > li.has-children').hover(function () {
        if (($(this).closest('form')[0].clientWidth - ($(this).parent("ul")[0].clientWidth + $(this).parent().offset().left)) > $(this).children('ul')[0].clientWidth) {
            $(this).find('ul').css("right", "auto");
            $(this).find('ul').css("left", "calc(100%)");
        }
        else {
            $(this).find('ul').css("left", "auto");
            $(this).find('ul').css("right", "calc(100%)");
        }
    });
    $('#2167').hide(); 
    $('#2168').hide();
    var categoryDoc = $('#DocumentCatgeoryHidden').val();
    if(categoryDoc == "Decision" || categoryDoc =="Circular")
	{
    	 $('#SingleReceivingEntity').hide();
    	 $('#TransferFromPos').hide();
    	 $('#TransferToTr').hide();
    	 $('#Tr3').hide();
    	 $('#DueDateTr').hide();
    	 $('#TransferDueDateTr').hide();
    	 $('#PurposeTr').hide();
    	 $('#InstrutionTr').hide();
	}
    
    if ($("#tb_Actions").is(':hidden')) {
        $("#TasksMainContainer").css("height", "calc(100% - 20px)");
    }
    });

function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'Tasks.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
}

function ReplyPreviousUser() {
    window.parent.ReplyPreviousUser(PreviousUserName);
}

function ReplyPreviousStructure() {
    window.parent.ReplyPreviousStructure(PreviousStructureName);
}

function ReplyAll() {
    window.parent.ReplyAll();
}

function Complete() {
    window.parent.CompleteDocumentOrTask();
}

function CreateOutgoingFromIncomingByFile() {
	// mfd - issue m168 ->
	/*window.parent.ShowConfirmation(resources_Recall, resources_ArchiveIncomingCorrespondece, function () {
	    var width = $(window.parent).width();
	    var height = $(window.parent.parent).height();
	    //2017-01-11_12-14-58 [GNE]
	    var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromWhere="+$("#DocumentCatgeoryHidden").val()+"&DocumentIdTask=fromInbox&nodeId="+$("#DelegatedUserGtIdHidden").val()+"&fromIncoming=1";
	    window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	}, null);*/
	sessionStorage.archiveConfirm="false";
	window.parent.ShowConfirmation(resources_Recall, resources_ArchiveIncomingCorrespondece, function () {
		sessionStorage.archiveConfirm="true";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromWhere="+$("#DocumentCatgeoryHidden").val()+"&DocumentIdTask=fromInbox&nodeId="+$("#DelegatedUserGtIdHidden").val()+"&fromIncoming=1";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	}, function () {
		sessionStorage.archiveConfirm="false";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromWhere="+$("#DocumentCatgeoryHidden").val()+"&DocumentIdTask=fromInbox&nodeId="+$("#DelegatedUserGtIdHidden").val()+"&fromIncoming=1";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	});
	// mfd - issue m168 <-
}
function CreateInternalFromIncoming() {
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(CurrentBaseDocument));
    var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Internal&TemplateFolderEntryName=InternalTemplatesPath&HeaderText=" + resources_NewInternalCorrespondence + "&NodeRootText=Internal&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=1";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewInternalCorrespondence, false, false);
}


//daf
function CreateOutgoingFromInternalByFile() {
	// mfd - issue m168 ->
	/*var width = $(window.parent).width();
	 var height = $(window.parent).height();
	 var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
	 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);*/
	sessionStorage.archiveConfirm="false";
	window.parent.ShowConfirmation(resources_Recall, resources_ArchiveInternalCorrespondece, function () {
		sessionStorage.archiveConfirm="true";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	}, function () {
		sessionStorage.archiveConfirm="false";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	});
	// mfd - issue m168 <-
}


//daf
function CreateOutgoingFromInternalByTemplate() {
	 var width = $(window.parent).width();
	 var height = $(window.parent).height();
	 var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + resources_NewIncomingCorrespondence + "&NodeRootText=Outgoing&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
//	 sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(CurrentBaseDocument));
	 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
}

function Transfer() {
	var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName=' + GetQueryString('FrameName') + '&DocumentIds=' + $('#DocumentIdHidden').val() + '&TransferIds=' + $('#TransferIdHidden').val() + '&StatusId=' + +$('#StatusIdHidden').val() + '&CategoryId=' + $('#DocumentCatgeoryHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&delegationDeptId=" + $('#DelegatedUserStcGtIdHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, resources_MultipleTransfer, false, false);
}

function GenerateSingle() {
	//2017-01-09_11-36-35 [GNE]
	if(window.parent.frames['ifr_AttachementsTab'].OriginalMailExists() == false)
		window.parent.ShowAlert('warning', resources_Warning, resources_NoOriginalMailFound);
	else
        PrepareForSignature(false);
		
}

function GenerateMultiple() {
	//2017-01-09_11-36-35 [GNE]
	if(window.parent.frames['ifr_AttachementsTab'].OriginalMailExists() == false)
		window.parent.ShowAlert('warning', resources_Warning, resources_NoOriginalMailFound);
	else
        PrepareForSignature(true);
}

function PrepareForSignature(generateMultiple) {

    window.parent.ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrepareForSignature&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&generateMultiple=' + generateMultiple,
    }).then(function () {
        window.parent.HideMask();
        window.parent.LoadViewer();
        window.parent.RefreshAttachementTree();
    });

}

function RestoreOriginalMail() {
    window.parent.ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'RestoreOriginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&categoryId=' + document.getElementById("DocumentCatgeoryHidden").value
    }).then(function (result) {
        if (result == 'true') {
            window.parent.LoadViewer();
            window.parent.RefreshAttachementTree();
        } else {
            Alert(resources_OriginalMailIsntPDF);
        }
        window.parent.HideMask();
    }).fail(function () {
        Alert(resources_OriginalMailIsntPDF);
        window.parent.HideMask();
    });
}

function Proceed() {
    window.parent.Proceed($('#TransferIdHidden').val());
}
//
//function CreateOutgoingFromIncoming() {
//    var url = showPage + "Templates/TemplatesForm.html&DocumentCategoryId=5&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=New Outgoing Correspondence&NodeRootText=Outgoing&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val();
//    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_NewOutgoingCorrespondence, false, false);
//}

/*function CreateOutgoingFromIncoming() { //TODO NEW
    var url = "TemplatesForm.html&DocumentCategoryId=5&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=New Outgoing Correspondence&NodeRootText=Outgoing&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val();
    sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(CurrentBaseDocument));
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_NewOutgoingCorrespondence, false, false);
}*/
function CreateOutgoingFromIncoming() {
//	if (GetQueryString('DocumentId') != '' && GetQueryString('DocumentId') != null) {
//	    //templatePath = path;
//	    ShowConfirmation(resources_Complete, resources_CompleteIncomingDocumentConfirmation, function () { CompleteDocumentOrTaskFunction(true); }, function () { CompleteDocumentOrTaskFunction(false); });
//	} else {
	    ShowMask();
	    var category = $('#DocumentCatgeoryHidden').val();
	    $.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'CreateCorrespondenceByTemplate&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category + '&transferID=' + $('#TransferIdHidden').val() ,
	        cache: false
	    }).then(function (data) {
//	        window.parent.RefreshTree();
	        HideMask();
	        var url = showPage + 'Templates/DocumentMainPage.html&UseFM=yes&DocumentId=' + data + '&DocumentCategoryId=' + category + '&StatusId=46';
	        window.location = url;

	    }).fail(function (xhr) {
	        HideMask();
	    });
//	}

}

function CreateOutgoingFromIncomingByTemplate() {
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + resources_NewIncomingCorrespondence + "&NodeRootText=Outgoing&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=1";
    sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(CurrentBaseDocument));
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
}


function PrintReceipt() {
    var url = 'ReportViewer.html&UseFM=yes&ReportName=ReceiptReport&ShowParameter=False&Params=DocumentId=' + $('#DocumentIdHidden').val() + '$ContactGctId=' + $('#ContactGcIdHidden').val() + '$StructureGctId=' + $('#StructureGcIdHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 580, resources_ReceiptForm, false, false);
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
function CompleteAndArchive() {
//    if (isAdUser == "true") {
        var url = showPage + "Templates/ArchiveToDMSPage.html&UseFM=yes&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&DocumentCategoryId=" + document.getElementById("DocumentCatgeoryHidden").value + "&TransferId=" + $('#TransferIdHidden').val();
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 600, resources_CompleteAndArchive, false, false);
//    } else {
//        Alert(resources_NotActiveDirectoryUser);
//    }
}

//skl - issue m458 ->
function getHijriTransferDate(gregorianTransferDate)
{  
	var gregorianTransferedDate = gregorianTransferDate;
	var array = new Array();
	array = gregorianTransferedDate.split('/');
	var getHijriDate = gregorianHijriConvert(array[0],array[1],array[2]);
	var hijriDueDateTransfer= getHijriDate.day+ "/" + getHijriDate.month+ "/" + getHijriDate.year;
	return hijriDueDateTransfer;
}
//skl - issue m458 <-






function CreateOutgoing()
{
		 var delegate;
         
             if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
             {
                 delegate = document.getElementById("DelegatedUserGtIdHidden").value;
             }
             else
             {
                 delegate = 0;
             }
             
     		 var continueProcess = 0;
     		 sessionStorage.archiveConfirm="false";
              window.parent.ShowConfirmation(resources_Recall, resources_ArchiveIncomingCorrespondece, function () {
                  sessionStorage.archiveConfirm="true";
                  continueProcess = 1;

          		 var width = $(window.parent).width();
          		 var height = $(window.parent).height();
//          		 var nodeId = document.getElementById("NodeIdHidden").value;
          		 var type = GetQueryString('DocumentCategoryId');
          		 
     	    	$.ajax({
     	            url: document.getElementById("ActionsUrlHidden").value + 'createoutgoingnofile&token='+$("#TokenHidden").val()+'&TransferId='+GetQueryString('TransferId')+'&delegatedUserGctId='+delegate+'&fromWhere='+type+'&archiveConfirm='+sessionStorage.archiveConfirm,
     	            cache: false,
     	            type:"POST",
     	            success:function(response)
     	            {
     	            	var urlTemp = 'ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId='+response.documentID+'&TransferId='+response.TransferId+'&FolderView='+response.FolderView+'&DocumentCategoryId=Outgoing&StatusId=Created';
     	            	window.parent.parent.OpenWindow("DialogIframe","DialogDiv", urlTemp, width, height,window["resources_NewOutgoingCorrespondence"], false, false);
     	            	window.parent.parent.parent.parent.RefreshTree();
     	            	}
     				}).fail(function (xhr) {
     	            Alert(resources_CallFailed);
     	        });
              }, function () {
                  continueProcess = 1;

          		 var width = $(window.parent).width();
          		 var height = $(window.parent).height();
//          		 var nodeId = document.getElementById("NodeIdHidden").value;
          		 var type = GetQueryString('DocumentCategoryId');
          		 
     	    	$.ajax({
     	            url: document.getElementById("ActionsUrlHidden").value + 'createoutgoingnofile&token='+$("#TokenHidden").val()+'&TransferId='+GetQueryString('TransferId')+'&delegatedUserGctId='+delegate+'&fromWhere='+type+'&archiveConfirm='+sessionStorage.archiveConfirm,
     	            cache: false,
     	            type:"POST",
     	            success:function(response)
     	            {
     	            	var urlTemp = 'ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId='+response.documentID+'&TransferId='+response.TransferId+'&FolderView='+response.FolderView+'&DocumentCategoryId=Outgoing&StatusId=Created';
     	            	window.parent.parent.OpenWindow("DialogIframe","DialogDiv", urlTemp, width, height,window["resources_NewOutgoingCorrespondence"], false, false);
     	            	window.parent.parent.parent.parent.RefreshTree();
     	            	}
     				}).fail(function (xhr) {
     	            Alert(resources_CallFailed);
     	        });
              });
              
              if(continueProcess == 1)
            {
            	  
            
            }
}