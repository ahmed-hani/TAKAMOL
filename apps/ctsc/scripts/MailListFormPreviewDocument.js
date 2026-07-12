var statusId;
var categoryId;

function LoadTabs() {
    var documentId = document.getElementById('DocumentIdHidden').value;
    if (documentId != '') {

        var delegatedUserGctId = 0;
        if ($('#DelegatedUserGtIdHidden').val() !== '') {
            delegatedUserGctId = $('#DelegatedUserGtIdHidden').val();
        }
 
                var viewMode = document.getElementById('ViewModeHidden').value;
                statusId = document.getElementById('StatusIdHidden').value;
                categoryId = document.getElementById('DocumentCatgeoryHidden').value;
                var transferId = document.getElementById('TransferIdHidden').value;
                var frameName = GetQueryString('FrameName');

                var objectName = GetQueryString('FormObjectName', '');
                if (objectName === '') {
                    objectName = 'CTS_DOCUMENTS';
                }

                var viewName = GetQueryString('FormViewName', '');

                if (viewName === '') {
                    if (categoryId === "1") {
                        viewName = 'IncomingDraftMode';
                    }
                    if (categoryId === "5") {
                        viewName = 'OutGoingDraftMode';
                    }
                    if (categoryId === "7") {
                        viewName = 'InternalDraftMode';
                    }
                    if (categoryId === "11") {
                        viewName = 'IntBroadCastDraftMode';
                    }
                    if (categoryId === "12") {
                        viewName = 'ExtBroadCastDraftMode';
                    }
                    if (categoryId === "13") {
                        viewName = 'MemoDraftMode';
                    }

                }
                var keyName = GetQueryString('KeyName', '');
                if (keyName === '') {
                    keyName = 'DOC_ID';
                }
                var formMode = GetQueryString('FormMode', '');
                if (formMode === '') {
                    formMode = 'U';
                }
                var dbName = GetQueryString('DbName', '');
                if (dbName === '') {
                    dbName = 'AppDb';
                }

                var oldDocument = '';
                if (GetQueryString('OldDocument') != '' && GetQueryString('OldDocument') != null) {
                    oldDocument = GetQueryString('OldDocument');
                }
                var queryString = "FrameName=" + frameName + "&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&ViewMode=" + viewMode + "&StatusId=" + statusId + "&TransferId=" + transferId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + '&OldDocument=' + oldDocument + "&time=" + new Date().getTime().toString() + '&FormObjectName=' + objectName + '&FormViewName=' + viewName + '&DbName=' + dbName + '&KeyName=' + keyName + '&FormMode=' + formMode;
                var taskUrl = "Tasks.aspx?" + queryString;
                var attributesUrl;
                if ($('#GenericFormsHidden').val() === 'True') {
                    attributesUrl = "DynamicIndexesForm.aspx?" + queryString;
                } else {
                    attributesUrl = "IndexesForm.aspx?" + queryString;
                }
                //var attachementsUrl = "Attachements.aspx?" + queryString;
                //var notesUrl = "NotesList.aspx?" + queryString;
                //var linkedMailsUrl = "LinkedMailList.aspx?" + queryString;
                //var visualTracksUrl = "VisualTrackList.aspx?" + queryString;



                if (transferId != '' && transferId != '0') {
                    CreateTabInCustomPanel('div_TabsIframes', resources_MyTask, 'TaskTab', taskUrl, true, '../Style/' + imagePath + '/Resources/Images/CloseGrey.png');
                } else {
                    CreateTabInCustomPanel('div_TabsIframes', resources_Attributes, 'AttributesTab', attributesUrl, true, '../Style/' + imagePath + '/Resources/Images/CloseGrey.png');
                }
                //CreateTabInCustomPanel('div_TabsIframes', resources_Attachments, 'AttachementsTab', attachementsUrl, true, '../Style/' + imagePath + '/Resources/Images/CloseGrey.png');
                //CreateTabInCustomPanel('div_TabsIframes', resources_Notes, 'NotesTab', notesUrl, true, '../Style/' + imagePath + '/Resources/Images/CloseGrey.png');
                //CreateTabInCustomPanel('div_TabsIframes', resources_LinkedMails, 'LinkedMailsTab', linkedMailsUrl, true, '../Style/' + imagePath + '/Resources/Images/CloseGrey.png');

                if (transferId != '' && transferId != '0') {
                    //    CreateTabInCustomPanel('div_TabsIframes', resources_Tracking, 'TrackingTab', visualTracksUrl, true, '../Style/' + imagePath + '/Resources/Images/CloseGrey.png');

                    $('#li_TaskTab').click();
                } else {

                    $('#li_AttributesTab').click();
                }

                //var table = $("#MailDataTable");
                var table = window.parent.table;
                var tr = table.row(".selected");
                var row = table.row(tr);
                var data = row.data();
                if (data.BaseDocument.ReferenceNumber != null
                    && data.BaseDocument.ReferenceNumber != undefined
                    && data.BaseDocument.ReferenceNumber != 0
                    && data.BaseDocument.ReferenceNumber != "") {
                    setTimeout(function () {
                        CheckPreviewButtonVisibility(data);
                    }, 500);
                }
        
    }
}

function haveAnnotation(docId){
	var count = 0;
	var select1 = "select count(1) as annotCount from CSVIEWER_ANNOTS where docuri = 'getdocs:///DocMapCSDOCS.dPortal/"+docId+"'";
	$.ajax({
		url: "GetRecords",
		dataType: "xml",
		data:{
			 DBName: 'dPortal'
			,TableName: 'CSVIEWER_ANNOTS'
			,command: select1
			,CharSet:"UTF-8"
		},
		cache: false ,
		async:   false,
		contentType: "application/xml; charset=utf-8" ,
		success: function( xmlResponse ) {
			var Counts = $(xmlResponse).find('record');
			var c = $(Counts[0]);
			count = c.children('annotCount').text();
		}
	});
	if(count>0)
		return true;
	else
		return false;
}

function LoadViewer(itemId) {
	
	
	 //var ifr_Download = document.getElementById("ifr_Download");
	//url="AisManager?Action=ViewDoc&Location=getdocs:///DocMapCSDOCS.dPortal/"+window.parent.$("#AttachmentsCombobox").find(":selected").attr("ItemId")+"&TableName=csdocs&DBName=dPortal&ContextParams=";
//	url="AisManager?Action=ViewDoc&Location="+$("#filePath").val()+"&TableName="+$("#TableName").val()+"&DBName="+$("#DBName").val()+"&ContextParams=";
	 
	if(haveAnnotation(window.parent.$("#AttachmentsCombobox").find(":selected").attr("ItemId"))){
		url = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&id=getdocs:///DocMapCSDOCS.dPortal/"+window.parent.$("#AttachmentsCombobox").find(":selected").attr("ItemId");
	}
	else{
		url = "AisManager?Action=ViewDoc&Location=getDocs:///DocMapCSDOCS.dPortal/"+window.parent.$("#AttachmentsCombobox").find(":selected").attr("ItemId");
	}
	
	
	$(".DocumentMainPageRightPanel").find("iframe")[0].src  = url;
	
	/*    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetOrginalMail?token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&loadContent=false',
        cache: false
    }).then(function (data) {
        if (data != null && data !== "") {
            var allowedExtension = GetViewerAllowedExtensions();
            var existExt = $.grep(allowedExtension, function (ext) { return (ext == ("." + data.Name.split(".")[data.Name.split(".").length - 1]).toLowerCase()); });
            if (existExt.length > 0) {
                RefreshViewer(data.ItemId, data.ListId);
            } else {
                //ifr_Download
                var ifr_Download = document.getElementById("ifr_Download");
                ifr_Download.src = data.FullPath;
            }
        } else {
            if ($.isNumeric(window.parent.$("#AttachmentsCombobox").find(":selected").attr("ItemId"))) {
                RefreshViewer(window.parent.$("#AttachmentsCombobox").find(":selected").attr("ItemId"), window.parent.$("#AttachmentsCombobox").find(":selected").attr("ListId"));
            } else {
                Alert(resources_NoDocuments);
            }
        }
    });*/
}

function LoadAttachmentsCombo() {

    var data = JSON.stringify({
    	C:"GetDocumentAttachements",
        token: "",//document.getElementById("TokenHidden").value,
        documentId: GetQueryString("DocumentId","")//document.getElementById("DocumentIdHidden").value
    });
    CallWebMethod("CTSC", data, function (result) {
//debugger;
        var data = result.GetDocumentAttachementsResult;
        var htmlDocumentType = "";//"<option value='0'></option>";
        var htmlOriginalMail = "";
        var htmlAttachmentMail = "";
        var htmlDeliveryNote = "";
        var originalMailCount = 0;
        var attachmentMailCount = 0;

        for (var i = 0; i < data.length; i++) {
            var isValid = true;
            if (GetQueryString("export", "") == "1") {
                if (data[i].Name.indexOf(".") > -1) {
                    var ext = "." + data[i].Name.split(".")[data[i].Name.split(".").length - 1];
                    var allowedExt = GetViewerAllowedExtensions();
                    if ($.inArray(ext, allowedExt) < 0) {
                        isValid = false;
                    }
                }
            }
            if (data[i].IsFile=="true") {

                if (data[i].IsOriginalMail=="true") {
                    originalMailCount++;
                } else {
                    attachmentMailCount++;
                }
            }
        }
        //var arrayCollection = [];
        var originalMailId = 0;
        var attachmentId = 0;
        var deliveryNoteId = 0;
        originalMailId = ($.grep(data, function (e) { return e.IsOriginalMail; }))[0].FolderId;
        var attachment = ($.grep(data, function (e) { return e.Name.toLowerCase() == "attachments" && !e.IsFile; }));
        var deliveryNote = $.grep(data, function (e) { return e.Name.toLowerCase() == "delivery note" && !e.IsFile; });
        if (deliveryNote.length > 0) {
            deliveryNoteId = deliveryNote[0].FolderId;
        }
        if (attachment.length > 0) {
            attachmentId = attachment[0].FolderId;
        }
        for (var i = 0; i < data.length; i++) {
            var isValid = true;
            if (GetQueryString("export", "") == "1") {
                if (data[i].Name.indexOf(".") > -1) {
                    var ext = "." + data[i].Name.split(".")[data[i].Name.split(".").length - 1];
                    var allowedExt = GetViewerAllowedExtensions();
                    if ($.inArray(ext, allowedExt) < 0) {
                        isValid = false;
                    }
                }
            }
            if (isValid) {
                var extraParams = {};
                extraParams.IsFile = data[i].IsFile;
                extraParams.FullPath = data[i].FullPath;
                extraParams.IsOriginalMail = data[i].IsOriginalMail;
                extraParams.ItemId = data[i].ItemId;
                extraParams.SiteId = data[i].SiteId;
                extraParams.ListId = data[i].ListId;
                extraParams.FileGuid = data[i].FileGuid;
                extraParams.WebId = data[i].WebId;
                extraParams.ParentAttachmentId = data[i].ParentAttachmentId;
                extraParams.CreatedBy = data[i].CreatedBy;
                extraParams.SiteUrl = data[i].SiteUrl;

                var obj = {};


                if (data[i].Name == "Original Mail") {
                    htmlOriginalMail += "<optgroup label='" + resources_OriginalMail + "(" + parseInt(parseInt(originalMailCount)) + ")'>";
                }
                else if (data[i].Name == "Attachments") {
                    htmlAttachmentMail += "<optgroup label='" + resources_Attachments + "(" + parseInt(parseInt(attachmentMailCount)) + ")' >";
                }
                else if (data[i].Name.toLowerCase() == "delivery note") {
                    htmlDeliveryNote += "<optgroup label='" + resources_DeliveryNote + "' >";
                } else {
                    if (extraParams.IsFile=="true") {
                        if (data[i].ParentAttachmentId == originalMailId) {
                            htmlOriginalMail += "<option value='" + data[i].Name + "' ItemId='" + data[i].ItemId + "' ListId='" + data[i].ListId + "' >" + data[i].Name + "</option>";
                        } else if (data[i].ParentAttachmentId == deliveryNoteId) {
                            htmlDeliveryNote += "<option value='" + data[i].Name + "' ItemId='" + data[i].ItemId + "' ListId='" + data[i].ListId + "' >" + data[i].Name + "</option>";;
                        } else {
                            htmlAttachmentMail += "<option value='" + data[i].Name + "' ItemId='" + data[i].ItemId + "' ListId='" + data[i].ListId + "' >" + data[i].Name + "</option>";
                        }
                    }
                }

            }

        }
        htmlOriginalMail += "</optgroup>";
        htmlAttachmentMail += "</optgroup>";
        htmlDeliveryNote += "</optgroup>";
        htmlDocumentType += htmlOriginalMail + "" + htmlAttachmentMail + "" + htmlDeliveryNote;
        var attach = $(window.parent.document.getElementById("AttachmentsCombobox"));
        attach.html(htmlDocumentType);

        if (parseInt(parseInt(originalMailCount)) == 0 && parseInt(parseInt(attachmentMailCount)) == 0) {
            Alert(resources_NoDocuments);
            return false;
        }
        LoadViewer();

    }, function (error) { });

}

function UnloadViewerAfterDelete() {
    $(".DocumentMainPageRightPanel").find("iframe")[0].src = "";
}

function RefreshViewer(itemId, listId) {
    ShowMask();

    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';
    var params = JSON.stringify({
        documentId: $("#DocumentIdHidden").val()
    });

    CallWebMethod(getDocUrl, params, function (result) {
        var viewMode = '';
        if (document.getElementById('ViewModeHidden').value == 'True') {
            viewMode = 'view';
        }
        //"&language=Ar-Sa"
        var barcode = '';
        var captionAbove = '';
        var captionBelow = '';
        if (result.GetDocumentByIdResult.ViewerCaptionAbove != null && typeof (result.GetDocumentByIdResult.ViewerCaptionAbove) != "undefined") {
            captionAbove = result.GetDocumentByIdResult.ViewerCaptionAbove;
        }

        if (result.GetDocumentByIdResult.ViewerCaptionBelow != null && typeof (result.GetDocumentByIdResult.ViewerCaptionBelow) != "undefined") {
            captionBelow = result.GetDocumentByIdResult.ViewerCaptionBelow;
        }

        if (result.GetDocumentByIdResult.ReferenceNumber != null && typeof (result.GetDocumentByIdResult.ReferenceNumber) != "undefined") {
            barcode = result.GetDocumentByIdResult.ReferenceNumber;
        }
        var viewerLanguageThread = "en-us";
        if (calendarLanguage.toLowerCase() == "ar") {
            viewerLanguageThread = "ar-sa";
        }

        var delegate = "";
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            var url = document.getElementById("ActionsUrlHidden").value + "DelegatedUserCanSign";
            var postedData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                delegatedUserGctId: document.getElementById("DelegatedUserGtIdHidden").value
            });
            CallWebMethod(url, postedData, function (retVal) {
                var delegateFullName = "";
                if (retVal.DelegatedUserCanSignResult != null) {
                    delegateFullName = retVal.DelegatedUserCanSignResult.FullName;
                    if (calendarLanguage.toLowerCase() == "ar") {
                        delegateFullName = retVal.DelegatedUserCanSignResult.FullNameAr;
                    }
                }
                var viewerUrl = $('#ViewerUrlHidden').val() + '&ItemId=' + itemId + '&ListId=' + listId + '&barcodeItemId=' + document.getElementById('DocumentIdHidden').value + '&viewerMode=' + viewMode + '&language=' + viewerLanguageThread + '&BarcodeText=' + escape(barcode) + '&CaptionBelowText=' + escape(captionBelow) + '&CaptionAboveText=' + escape(captionAbove) + "&obo=" + encodeURIComponent(delegateFullName) + "&time=" + new Date().getTime().toString();

                $(".DocumentMainPageRightPanel").find("iframe")[0].src = viewerUrl;
            }, function (fail) {

            });
        } else {
            var viewerUrl = $('#ViewerUrlHidden').val() + '&ItemId=' + itemId + '&ListId=' + listId + '&barcodeItemId=' + document.getElementById('DocumentIdHidden').value + '&viewerMode=' + viewMode + '&language=' + viewerLanguageThread + '&BarcodeText=' + escape(barcode) + '&CaptionBelowText=' + escape(captionBelow) + '&CaptionAboveText=' + escape(captionAbove) + "&time=" + new Date().getTime().toString();
            $(".DocumentMainPageRightPanel").find("iframe")[0].src = viewerUrl;
        }

        HideMask();
    }, function (error) {
    });

    //$.ajax({
    //    url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentById?documentId=' + document.getElementById("DocumentIdHidden").value
    //}).then(function (result) {

    //    var viewMode = '';
    //    if (document.getElementById('ViewModeHidden').value == 'True') {
    //        viewMode = 'view';
    //    }
    //    //"&language=Ar-Sa"
    //    var barcode = '';
    //    var captionAbove = '';
    //    var captionBelow = '';
    //    if (result.ViewerCaptionAbove != null) {
    //        captionAbove = result.ViewerCaptionAbove;
    //    }

    //    if (result.ViewerCaptionBelow != null) {
    //        captionBelow = result.ViewerCaptionBelow;
    //    }

    //    if (result.ReferenceNumber != null) {
    //        barcode = result.ReferenceNumber;
    //    }

    //    var viewerUrl = $('#ViewerUrlHidden').val() + '&ItemId=' + itemId + '&ListId=' + listId + '&barcodeItemId=' + document.getElementById('DocumentIdHidden').value + '&viewerMode=' + viewMode + '&language=EN&BarcodeText=' + barcode + '&CaptionBelowText=' + captionBelow + '&CaptionAboveText=' + captionAbove;

    //    $(".OD_Right").find("iframe")[0].src = viewerUrl;
    //    HideMask();
    //});
}

//function CompleteCorrespondence() {
//    //LoadViewer();
//    //messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
//    //    if (inputValue !== false) {
//    //        Complete(inputValue);
//    //    }
//    //});
//    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';

//    var params = JSON.stringify({
//        documentId: $("#DocumentIdHidden").val()
//    });

//    CallWebMethod(getDocUrl, params, function (data) {
//        var referenceNumber = data.GetDocumentByIdResult.ReferenceNumber;
//        if (referenceNumber == null) {
//            Alert('Save before complete');
//        }
//        else {
//            LoadViewer();
//            messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
//                if (inputValue !== false) {
//                    Complete(inputValue);
//                }
//            });
//        }
//    }, function (error) {
//        Alert("Error on GetDocumentById");
//    });
//}

//function Complete(text) {
//    var delegate;
//    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
//        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
//    } else {
//        delegate = 0;
//    }
//    var data = {
//        token: document.getElementById("TokenHidden").value,
//        documentId: document.getElementById("DocumentIdHidden").value,
//        note: text,
//        delegatedUserGctId: delegate
//    };
//    var postedData = JSON.stringify(data);
//    $.ajax({
//        type: "POST",
//        url: document.getElementById("ActionsUrlHidden").value + 'CompeletDraftCorrespondence',
//        data: postedData,
//        contentType: "application/json; charset=utf-8",
//        dataType: "json",
//        processData: true,
//    }).then(function () {
//        window.parent.sweetAlert.close();
//        window.parent.RefreshTree();
//        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
//            window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
//        }
//        window.parent.CloseDialog();
//    });
//}

function SendEntities() {

    //var url = 'Templates/ReplyForm.aspx?FrameName=' + GetQueryString('FrameName')
    // + '&DocumentId=' + $('#DocumentIdHidden').val()
    // + '&TransferId=' + $('#TransferIdHidden').val()
    // + '&StatusId=' + +$('#StatusIdHidden').val()
    // + '&CategoryId=' + $('#DocumentCatgeoryHidden').val()
    // + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val()
    // + "&ReplyType=3"
    // + "&Name=" + $("#ReceivingEntityHidden", $("#ifr_AttributesTab").contents()).val();
    //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 300, resources_SendToReceivingEntities, false, false);
    var tr = table.row(".selected");
    var row = table.row(tr);
    var data = row.data();
    if (data.BaseDocument.ReferenceNumber != null
        && data.BaseDocument.ReferenceNumber != undefined
        && data.BaseDocument.ReferenceNumber != 0
        && data.BaseDocument.ReferenceNumber != "") {
        var delegate = (data.BaseDocument.DelegatedUser.GctId == 0 || data.BaseDocument.DelegatedUser.GctId == "0") ? "" : data.BaseDocument.DelegatedUser.GctId;
        var turl = 'Templates/ReplyForm.aspx?FrameName=' +
            '&DocumentId=' + data.BaseDocument.DocumentId
            + '&TransferId=' + data.TransferId
            + '&StatusId=' + data.BaseDocument.Status
            + '&CategoryId=' + data.BaseDocument.DocumentCategory.Id
            + '&delegationGctId=' + delegate
            + '&ReplyType=3'
            + '&Name=' + data.BaseDocument.Recipient[0].GctId;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', turl, 950, 400, resources_SendToReceivingEntities, false, false);
    }
}

function CompleteDocumentOrTask() {
    var documentId = document.getElementById('DocumentIdHidden').value;
    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';

    var params = JSON.stringify({
        documentId: documentId
    });

    CallWebMethod(getDocUrl, params, function (data) {
        var sequence = data.GetDocumentByIdResult.ReferenceNumber
        if (sequence === null || sequence === "") {
            Alert(resources_CompleteValidationAlert);
        }
        else {
            messagePrompt(resources_Complete, resources_CompleteConfirmation + '"' + sequence, "", function (inputValue) {
                if (inputValue !== false) {
                    CompleteDocumentOrTaskFunction(inputValue);
                }
            });
        }
    }, function (error) {
        //Alert("Error on GetDocumentById");
        Alert(resources_AnErrorOccured);
    });


}



function CompleteDocumentOrTaskFunction(text) {
    var delegate;
    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    } else {
        delegate = 0;
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask?token=' + document.getElementById('TokenHidden').value + '&transferId=' + document.getElementById("TransferIdHidden").value + '&delegatedUserGctId=' + delegate + '&closureComments=' + text
    }).then(function () {
        window.parent.sweetAlert.close();
        window.parent.RefreshTree();
        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
            window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
        }
        window.parent.CloseDialog();
    });
}

function ReplyPreviousUserPreview(userName) {

    var documentFrame = document.getElementById("DocumentFrame");
    var documentFrameContents = (documentFrame.contentWindow || documentFrame.contentDocument);
    if (documentFrameContents.document) documentFrameContents = documentFrameContents.document;
    documentFrameContents.getElementById("ifr_TaskTab").contentWindow.ReplyPreviousUser();
}

function ReplyPreviousUser(userName) {
    var url = 'Templates/ReplyForm.aspx?FrameName=' + GetQueryString('FrameName')
        + '&DocumentId=' + $('#DocumentIdHidden').val()
        + '&TransferId=' + $('#TransferIdHidden').val()
        + '&StatusId=' + +$('#StatusIdHidden').val()
        + '&CategoryId=' + $('#DocumentCatgeoryHidden').val()
        + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val()
        + "&ReplyType=0"
        + "&Name=" + userName;

    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 350, resources_ReplyToPreviousUser + '[' + userName + ']', false, false);
}

function ReplyPreviousStructure(structureName) {

    //    swal({
    //        title: resources_ReplyToPreviousStructure,
    //        text: resources_ReplyToPreviousStructureConfirmation + '[' + structureName + ']?',
    //        type: "input",
    //        showCancelButton: true,
    //        closeOnConfirm: true,
    //        confirmButtonText: resources_Ok,
    //        cancelButtonText: resources_Cancel,
    //        animation: "slide-from-top"
    //        //inputPlaceholder: "Write something"
    //    },
    //function (inputValue) {
    var url = 'Templates/ReplyForm.aspx?FrameName=' + GetQueryString('FrameName')
      + '&DocumentId=' + $('#DocumentIdHidden').val()
      + '&TransferId=' + $('#TransferIdHidden').val()
      + '&StatusId=' + +$('#StatusIdHidden').val()
      + '&CategoryId=' + $('#DocumentCatgeoryHidden').val()
      + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val()
      + "&ReplyType=1"
      + "&Name=" + structureName;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 350, resources_ReplyToPreviousStructure + '[' + structureName + ']', false, false);
    //    if (inputValue === false) {

    //    } else {
    //        var delegate;
    //        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
    //            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    //        } else {
    //            delegate = 0;
    //        }
    //        var data = {
    //            token: document.getElementById("TokenHidden").value,
    //            transferId: document.getElementById("TransferIdHidden").value,
    //            instruction: inputValue,
    //            delegateGctID: delegate,
    //            publicInstruction: false
    //        };
    //        var postedData = JSON.stringify(data);
    //        $.ajax({
    //            type: "POST",
    //            url: document.getElementById("ActionsUrlHidden").value + 'ReplyToStructure',
    //            data: postedData,
    //            contentType: "application/json; charset=utf-8",
    //            dataType: "json",
    //            processData: true,
    //        }).then(function () {
    //            window.parent.sweetAlert.close();
    //            window.parent.RefreshTree();
    //            if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
    //                window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
    //            }
    //            window.parent.CloseDialog();
    //        });
    //    }
    //});

}

function ReplyAll() {
    var url = 'Templates/ReplyForm.aspx?FrameName=' + GetQueryString('FrameName')
     + '&DocumentId=' + $('#DocumentIdHidden').val()
     + '&TransferId=' + $('#TransferIdHidden').val()
     + '&StatusId=' + +$('#StatusIdHidden').val()
     + '&CategoryId=' + $('#DocumentCatgeoryHidden').val()
     + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val()
     + "&ReplyType=2"
     + "&Name=";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 350, resources_ReplyToAll, false, false);
    //    swal({
    //        title: resources_ReplyToAll,
    //        text: resources_ReplyToAllConfirmation,
    //        type: "input",
    //        showCancelButton: true,
    //        closeOnConfirm: true,
    //        confirmButtonText: resources_Ok,
    //        cancelButtonText: resources_Cancel,
    //        animation: "slide-from-top"
    //        //inputPlaceholder: "Write something"
    //    },
    //function (inputValue) {
    //    if (inputValue === false) {

    //    } else {
    //        var delegate;
    //        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
    //            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    //        } else {
    //            delegate = 0;
    //        }
    //        var data = {
    //            token: document.getElementById("TokenHidden").value,
    //            transferId: document.getElementById("TransferIdHidden").value,
    //            instruction: inputValue,
    //            delegateGctID: delegate,
    //            publicInstruction: false
    //        };
    //        var postedData = JSON.stringify(data);
    //        $.ajax({
    //            type: "POST",
    //            url: document.getElementById("ActionsUrlHidden").value + 'ReplyAll',
    //            data: postedData,
    //            contentType: "application/json; charset=utf-8",
    //            dataType: "json",
    //            processData: true,
    //        }).then(function () {
    //            window.parent.sweetAlert.close();
    //            window.parent.RefreshTree();
    //            if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
    //                window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
    //            }
    //            window.parent.CloseDialog();
    //        });
    //    }
    //});
}

function RefreshAttachementTreeWithoutClosePopup() {
    window.frames['ifr_AttachementsTab'].RefreshTree();
    window.frames['ifr_AttachementsTab'].RefreshSelected();
}

function RefreshAttachementTree(isCloseDialog) {
    if (typeof (isCloseDialog) == "undefined" || isCloseDialog) {
        CloseDialog();
    }
    window.frames['ifr_AttachementsTab'].RefreshTree();
    window.frames['ifr_AttachementsTab'].RefreshSelected();
}

function ExpandNode(nodeId) {
    window.frames['ifr_AttachementsTab'].ExpandNodeById(nodeId);
}

function ConfirmDeleteNote(idsList) {

    var data = {
        token: document.getElementById("TokenHidden").value,
        noteId: idsList
    };
    var postedData = JSON.stringify(data);
    CallWebMethod(document.getElementById("ActionsUrlHidden").value + 'DeleteNote', postedData, function () {
        sweetAlert.close();
        window.frames['ifr_NotesTab'].Refresh();
    }, null);
}

function ConfirmDeleteLink(ids) {
    var url = document.getElementById("ActionsUrlHidden").value + 'DeleteLinkedMail';
    var postedData = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
        linkIds: ids
    });
    CallWebMethod(url, postedData, function (retVal) {
        if (retVal.DeleteLinkedMailResult == true) {
            sweetAlert.close();
            var frame = document.getElementById('ifr_LinkedMailsTab');
            frame.src = frame.src;
        } else {
            Alert(resources_NoPermissionToDeleteLinkedMail);
        }
    }, function (fail) {

    });

    //$.ajax({
    //    url: document.getElementById("ActionsUrlHidden").value + 'DeleteLinkedMail?token=' + document.getElementById("TokenHidden").value + '&linkIds=' + id
    //}).then(function (result) {
    //    if (result == true) {
    //        sweetAlert.close();
    //        var frame = document.getElementById('ifr_LinkedMailsTab');
    //        frame.src = frame.src;
    //        //window.frames['ifr_LinkedMailsTab'].location = window.frames['ifr_LinkedMailsTab'].location;
    //    } else {
    //        Alert(resources_NoPermissionToDeleteLinkedMail);
    //    }
    //}).fail(function () {
    //});

}

//function AddTag() {
//    messagePrompt(resources_AddTag, "", "", function (inputValue) {
//        if (inputValue !== false) {
//            if (!ValidateStringCharacters(inputValue)) {
//                Alert(resources_InvalidCharactersString);
//                sweetAlert.close();
//                return false;
//            }
//            $.ajax({
//                url: document.getElementById("ActionsUrlHidden").value + 'AddTags?tag=' + encodeURI(inputValue)
//            }).then(function (data) {

//                var tags = [];
//                var selectedTag = null;
//                for (var i = 0; i < data.length; i++) {
//                    var obj = { "value": data[i].toString().replace(' ', ''), "text": data[i] };
//                    if (data[i] == inputValue) {
//                        selectedTag = obj;
//                    }
//                    tags.push(obj);
//                }
//                window.frames['ifr_AttributesTab'].FillTag(tags);
//                window.frames['ifr_AttributesTab'].SelectNewTag(selectedTag);

//                sweetAlert.close();

//            });
//        }
//    }, null, '', true);
//}

//function Proceed(transferId) {
//    var delegation = 0;
//    if ($('#DelegatedUserGtIdHidden').val() != '') {
//        delegation = $('#DelegatedUserGtIdHidden').val();
//    }
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'ProceedTo?token=' + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&delegatedUserGctId=' + delegation + '&currentTransfer=' + transferId
//    }).then(function (result) {
//        if (result != null && result != '') {
//            var name;
//            name = result.FullName;
//            if (calendarLanguage.toLowerCase() == "ar") {
//                name = result.FullNameAr;
//            }
//            window.ShowConfirmation(resources_Proceed, resources_ProceedConfirmation + '[' + name + '] ?', function () {
//                ConfirmProceed(transferId);
//            }, null, true);
//        } else {
//            Alert(resources_NoAvailableWorkflow);
//        }
//    }).fail(function (xhr) {
//        Alert(resources_CallFailed);
//    });
//}

//function ConfirmProceed(transferId) {
//    var delegation = 0;
//    if ($('#DelegatedUserGtIdHidden').val() != '') {
//        delegation = $('#DelegatedUserGtIdHidden').val();
//    }
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'Proceed?token=' + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&delegatedUserGctId=' + delegation + '&currentTransfer=' + transferId
//    }).then(function (result) {
//        if (result == true) {
//            window.parent.RefreshTree();
//            if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
//                window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
//            }
//            window.parent.CloseDialog();
//        } else {
//            Alert(resources_NoAvailableWorkflow);
//        }
//    }).fail(function (xhr) {
//        Alert(resources_CallFailed);
//    });
//}

function CloseDetailsPage() {
    $("#DocumentMainPageLeftPanel").hide();
    $("#DocumentMainPageRightPanel").show();
    $("#DocumentMainPageRightPanel").css("width", "calc(100% - 8px)");
    $(".DocumentMainPage .PanelSwitcher").css("float", "left");
    $(".DocumentMainPage .PanelSwitcher").css("border-right", "2px solid #030640");
    $(".DocumentMainPage .PanelSwitcher").css("border-left", "none");
    $(".DocumentMainPage .PanelSwitcher").attr("onclick", "OpenDetailsPage();");
    $(".DocumentMainPage .PanelSwitcher").find("img").attr("src", "../Style/" + imagePath + "/Resources/Images/OpenPanel.png");
    $(".DocumentMainPage .PanelSwitcher").find("img").attr("onclick", "OpenDetailsPage();");
    $(".DocumentMainPage .PanelSwitcher").find("img").css("left", "2px");
    $(".DocumentMainPage .PanelSwitcher").find("img").css("right", "auto");
}

function OpenDetailsPage() {
    $("#DocumentMainPageRightPanel").hide();
    $("#DocumentMainPageLeftPanel").show();
    $("#DocumentMainPageLeftPanel").css("width", "calc(100% - 8px)");
    $(".DocumentMainPage .PanelSwitcher").css("float", "right");
    $(".DocumentMainPage .PanelSwitcher").css("border-left", "2px solid #030640");
    $(".DocumentMainPage .PanelSwitcher").css("border-right", "none");
    $(".DocumentMainPage .PanelSwitcher").attr("onclick", "CloseDetailsPage();");
    $(".DocumentMainPage .PanelSwitcher").find("img").attr("src", "../Style/" + imagePath + "/Resources/Images/ClosePanel.png");
    $(".DocumentMainPage .PanelSwitcher").find("img").attr("onclick", "CloseDetailsPage();");
    $(".DocumentMainPage .PanelSwitcher").find("img").css("right", "12px");
    $(".DocumentMainPage .PanelSwitcher").find("img").css("left", "auto");
}

function RefreshNote() {
    window.frames['ifr_NotesTab'].Refresh();
}

function SendToReceivingEntityDialog() {
    //if ($("#SendToReceivingEntityInstructions").val().toString().trim() == "") {
    //    Alert(resources_EnterInstructions);
    //}
    //else {
    document.getElementById("ifr_AttributesTab").contentWindow.Save(true, "window.parent.LoadViewer(); window.parent.SendEntities('" + $("#SendToReceivingEntityInstructions").val() + "');");
    //}
}

function HideTabs() {
    $('#DocumentMainPageLeftPanel').animate({ width: '0px' }, function () { ResizeMiddleSection(); });
    $("#ShowAnchor").show();
    $('#DocumentMainPageLeftPanel').hide();
    $("#HideAnchor").hide();
    $(".chrometabs").hide();
    $("#div_TabsIframes").hide();
    $("#DocumentMainPageLeftPanel > div > span").hide();
}

function ShowTabs() {
    $('#DocumentMainPageLeftPanel').animate({ width: '100%' }, function () { ResizeMiddleSection(); });
    $("#ShowAnchor").hide();
    $("#HideAnchor").show();
    $(".chrometabs").show();
    $("#div_TabsIframes").show();
    $("#DocumentMainPageLeftPanel > div > span").show();
}

function ResizeMiddleSection() {
    var thumbnailsDivWidth = document.getElementById("DocumentMainPageLeftPanel").clientWidth;
    $("#DocumentMainPageRightPanel").css("width", "calc(100% - (" + thumbnailsDivWidth + "px + 2px))");
}

$("#CloseDivDialog").click(function () {
    window.CloseDialog();
});

function CheckPreviewButtonVisibility(data) {
    if (statusId === 46 || statusId === 59) {
        var obj = window.parent.document.getElementById("PreviewDiv");
        $("#ReplyPreviewButton", obj).hide();
        $("#TransferPreviewButton", obj).hide();
        $("#SendPreviewButton", obj).hide();
        //$("#SendPreviewButton", obj).hide();
    }

    if (statusId != 59 && statusId != null && statusId != undefined && (categoryId != "5" && categoryId != 5) && (categoryId != "1" && categoryId != 1)) {
        var obj = window.parent.document.getElementById("PreviewDiv");
        //$("#TransferPreviewButton", obj).show();

        //if (data.TransferId != 0) {
        //    $("#ReplyPreviewButton", obj).show();
        //} else {
        //    $("#ReplyPreviewButton", obj).hide();
        //}


        //$("#SendPreviewButton", obj).show();
        //$("#SendPreviewButton", obj).hide();
    }
}

function TransferPreviewTab() {
    var tr = table.row(".selected");
    var row = table.row(tr);
    var data = row.data();
    if (data.BaseDocument.ReferenceNumber != null
        && data.BaseDocument.ReferenceNumber != undefined
        && data.BaseDocument.ReferenceNumber != 0
        && data.BaseDocument.ReferenceNumber != "") {
        var delegate = (data.BaseDocument.DelegatedUser.GctId == 0 || data.BaseDocument.DelegatedUser.GctId == "0") ? "" : data.BaseDocument.DelegatedUser.GctId;
        var turl = 'Templates/TransfersInlineForm.aspx?FrameName=&DocumentId='
            + data.BaseDocument.DocumentId + '&TransferId='
            + data.TransferId + '&StatusId='
            + data.BaseDocument.Status + '&CategoryId='
            + data.BaseDocument.DocumentCategory.Id
            + '&delegationGctId=' + delegate;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', turl, 800, 520, resources_MultipleTransfer, false, false);
    }
}

function SendReceivingEntityPreview() {
    var documentFrame = document.getElementById("DocumentFrame");
    var documentFrameContents = (documentFrame.contentWindow || documentFrame.contentDocument);
    if (documentFrameContents.document) documentFrameContents = documentFrameContents.document;
    if (documentFrameContents.getElementById("ifr_AttributesTab").length > 0)
        documentFrameContents.getElementById("ifr_AttributesTab").contentWindow.SendToReceivingEntity();
    else if (documentFrameContents.getElementById("ifr_TaskTab").length > 0) {
        documentFrameContents.getElementById("ifr_TaskTab").contentWindow.SendToReceivingEntity();
    }
    //documentFrameContents.getElementById("ifr_AttributesTab").contentWindow.SendToReceivingEntity();
}

function FullViewDocument() {
    var index = table.rows({ order: 'applied', search: 'applied' }).nodes().indexOf(table.row('.selected').node());
    if (index > -1) {
        var selectRow = $(table.rows({ order: 'applied', search: 'applied' }).nodes()[index]);
        if (selectRow.length > 0) {
            $(selectRow).trigger('dblclick');
            NavigateFormGridButton();
        }
    }
}

function ViewFileChanged(element) {
    var documentFrame = document.getElementById("DocumentFrame");
    var documentFrameContents = (documentFrame.contentWindow || documentFrame.contentDocument);
    //if (documentFrameContents.document) documentFrameContents = documentFrameContents.document;
//    documentFrameContents.RefreshViewer($(element).find(":selected").attr("ItemId"), $(element).find(":selected").attr("ListId"));
    documentFrameContents.LoadViewer($(element).find(":selected").attr("ItemId"), $(element).find(":selected").attr("ListId"));
}