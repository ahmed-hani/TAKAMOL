$(document).ready(function () {
	$("#DocumentIdHidden").val(GetQueryString('DocumentId'));  
	$("#TransferIdHidden").val(GetQueryString('TransferId')); 
	$("#StatusIdHidden").val(GetQueryString('StatusId'));  
	$("#DocumentCatgeoryHidden").val(GetQueryString('DocumentCategoryId'));  
	$("#ViewModeHidden").val(GetQueryString('ViewMode'));  
	$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'));  
	$("#DelegatedUserStcGtIdHidden").val(GetQueryString('delegationDeptId')); 
	
    ShowMask();
    if (GetQueryString('RefreshTree') == 'True') {
        window.parent.RefreshTree();
        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
            window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
        }
    }
    LoadTabs();
    HideMask();
    if (calendarLanguage.toLowerCase() == "ar") {
        $("#ShowAnchor i").addClass("previous");
        $("#HideAnchor i").addClass("next");
        $("#ShowAnchor i").removeClass("next");
        $("#HideAnchor i").removeClass("previous");
    }
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&transferId=' + $('#TransferIdHidden').val() + '&fromWhere=documentMainPage'
    }).then(function () {
    }).fail(function () {
    });
});

$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ContactGcIdHidden").val("${se.ctsUserId}");


function LoadTabs() {
    var documentId = GetQueryString('DocumentId');
    var transferId = GetQueryString('TransferId');
    var mode = GetQueryString('StatusId');
    if (transferId != '') {
        var delegatedUserGctId = "";
        if ($('#DelegatedUserGtIdHidden').val() !== '') {
            delegatedUserGctId = $('#DelegatedUserGtIdHidden').val();
        }
        var delegateDept;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
        	delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
        	delegateDept = "";
        }
        
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'CheckDocumentUserPermission&token=' + document.getElementById("TokenHidden").value + '&documentId=' + documentId  + '&transferId=' + transferId + '&mode='+mode+'&delegatedUserGctId=' + delegatedUserGctId + '&delegatedDeptId=' + delegateDept
        }).then(function (result) {
            if (result == 'true') {
                var viewMode = document.getElementById('ViewModeHidden').value;
                var statusId = GetQueryString('StatusId');
                var categoryId = GetQueryString('DocumentCategoryId'); 
                var frameName = GetQueryString('FrameName');
                var referenceNumber = GetQueryString('ReferenceNumber');
                var oldDocument = '';
                if (GetQueryString('OldDocument') != '' && GetQueryString('OldDocument') != null) {
                    oldDocument = GetQueryString('OldDocument');
                }
                var queryString = "FrameName=" + frameName + "&DocumentId=" + documentId 
                				+ "&DocumentCategoryId=" + categoryId + "&ViewMode=" + viewMode 
                				+ "&StatusId=" + statusId + "&TransferId=" + transferId 
                				+ "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() 
                				+ "&delegationDeptId=" + $('#DelegatedUserStcGtIdHidden').val() 
                				+ "&FolderView="+ GetQueryString('FolderView') 
                				+ "&ReferenceNumber="+ referenceNumber
                				+ '&OldDocument=' + oldDocument + "&time=" + new Date().getTime().toString()
                                + "&FromManageCorrespondence="+GetQueryString('FromManageCorrespondence');
                var taskUrl = showPage + "Templates/Tasks.html&UseFM=yes&" + queryString;
                var attributesUrl = showPage + "Templates/IndexesFormDynamic.html&UseFM=yes&" + queryString;
                var attachementsUrl = showPage + "Templates/Attachements.html&UseFM=yes&" + queryString;
                var attendanceUrl = showPage + "Templates/Attendance.html&UseFM=yes&" + queryString;
                var linkedMailsUrl = showPage + "Templates/LinkedMailList.html&UseFM=yes&" + queryString;
                var agendaUrl = showPage + "Templates/AgendaList.html&UseFM=yes&" + queryString;
                var voteUrl = showPage + "Templates/VoteList.html&UseFM=yes&" + queryString;
                var fromIcon = GetQueryString('fromIcon');

                LoadViewer();
                if (statusId != "Created" && transferId != '0' && categoryId=="Meeting") {
                    CreateTabInCustomPanel('div_TabsIframes', resources_MeetingData, 'TaskTab', taskUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                }
            	//CreateTabInCustomPanel('div_TabsIframes', resources_Attributes, 'AttributesTab', attributesUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
//                if(mode == 'managecorrespondence')
//                {
//                	attributesUrl = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&" + queryString + "&ViewMode=false";
//                }
//                else
//                {
//                	attributesUrl = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&" + queryString + "&ViewMode=True";
//                }
                attributesUrl = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&App=MMSC&UseFM=yes&UseDF=yes&" + queryString;
                CreateTabInCustomPanel('div_TabsIframes', resources_Attributes, 'AttributesTab', attributesUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                if(categoryId=="Meeting"){
                    CreateTabInCustomPanel('div_TabsIframes', resources_Attendance, 'AttendanceTab', attendanceUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                    CreateTabInCustomPanel('div_TabsIframes', resources_Agenda, 'AgendaTab', agendaUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                	CreateTabInCustomPanel('div_TabsIframes', resources_voteResult, 'VoteListTab', voteUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                	$("#li_VoteListTab").hide();
                	CreateTabInCustomPanel('div_TabsIframes', resources_Attachments, 'AttachementsTab', attachementsUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
					CreateTabInCustomPanel('div_TabsIframes', resources_LinkedMails, 'LinkedMailsTab', linkedMailsUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                }else{
					CreateTabInCustomPanel('div_TabsIframes', resources_Attachments, 'AttachementsTab', attachementsUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
				}
                //CreateTabInCustomPanel('div_TabsIframes','...', 'OtherOptionsTab', '', true, 'apps/ctsc/images/Resources/CloseGrey.png', '', false);
                if(statusId != "Created" && transferId != '0' && categoryId=="Meeting") {
                    $('#li_TaskTab').click();
                }else {
                    $('#li_AttributesTab').click();
                }
                var documentHeight = "calc(100% + 12px)";
                if("${se.language1}".toLowerCase()=="ar"){
                    documentHeight = "100%";
                }else{
                    if(GetQueryString('ViewMode')=="True" || GetQueryString('StatusId')!="Created"){
                        documentHeight = "calc(100% + 55px)";
                    }
                }
                $("#div_TabsIframes").css("height", documentHeight);
            } else {
                Alert(resources_NoRightsToViewDocument);
            }
        }).fail(function (error) {
            HideMask();
            Alert(resources_CallFailed);
        });
    }
}


function LoadViewer(referenceNumber) {
    $.ajax({
        url: 'MMSC?C=GetOriginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&loadContent=false',
        cache: false
    }).then(function (data) {
        if (data.ItemId != undefined) {
        	//JMS -- add referenceNumber in register event
//            RefreshViewer(data.ItemId, data.Id,referenceNumber);
        	openPDFViewer(data.ItemId, data.Id);
        }
    });
}


/*function LoadViewer(referenceNumber) {
	debugger;
var loadExt = "";
var itemId = "";
var listId = "";
var url = document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements';
var data = JSON.stringify({
  token: $("#TokenHidden").val(),
  documentId: $("#DocumentIdHidden").val()
});
CallWebMethod(url, data, function (data) {
  currentDataObj = TreeObjects(data.GetDocumentAttachementsResult);
  currentDataObj.sort(compare);
  for(var i=0;i<currentDataObj.length;i++){
        if(currentDataObj[i].data.IsFile=="true"){
            if(currentDataObj[i].data.IsOriginalMail=="true"){
                var ext = currentDataObj[i].text.substr(currentDataObj[i].text.lastIndexOf('.') + 1).toLowerCase();
                itemId = currentDataObj[i].data.ItemId;
                listId = currentDataObj[i].data.ListId;
                loadExt = ext;
            }else{
                if(itemId=="" && listId=="" && loadExt == ""){
                    var ext = currentDataObj[i].text.substr(currentDataObj[i].text.lastIndexOf('.') + 1).toLowerCase();
                    itemId = currentDataObj[i].data.ItemId;
                    listId = currentDataObj[i].data.ListId;
                    loadExt = ext;
                }
            }
      }
  }
  if(loadExt!="doc" && loadExt!="docx" && loadExt!="xls" && loadExt!="xlsx"){
    if(loadExt!=""){
        RefreshViewer(itemId, listId,referenceNumber);
    }
  }else{
    RefreshViewer(itemId, listId,referenceNumber, true);
  }
}, function (error) { });
}*/

function UnloadViewerAfterDelete() {
    $(".DocumentMainPageRightPanel").find("iframe")[0].src = "";
}

function RefreshViewer(itemId, listId,referenceNumber, openViewer) 
{ 

		var UserToken="${se.usercode}";
		var Language=$('#LanguageHidden').val().toLowerCase();
		
	    ShowMask();
	
	    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';
	    var params = JSON.stringify({
	        documentId: $("#DocumentIdHidden").val()
	    });
	
	        var viewMode = '';
	        if (document.getElementById('ViewModeHidden').value == 'True') {
	            viewMode = 'view';
	        }

	        var barcode = '';
	        var captionAbove = '';
	        var captionBelow = '';

	        
	        barcode = GetQueryString('ReferenceNumber');
	
	        var viewerUrl = $('#ViewerUrlHidden').val() + '&ItemId=' + itemId + '&ListId=' + listId + '&barcodeItemId=' + document.getElementById('DocumentIdHidden').value + '&viewerMode=' + viewMode + '&language=EN&BarcodeText=' + barcode + '&CaptionBelowText=' + captionBelow + '&CaptionAboveText=' + captionAbove;
		        
	        if(itemId!=undefined){
	        	var ReNbr = "12BB56789AA";
	        	if(GetQueryString('ReferenceNumber')!="" && GetQueryString('ReferenceNumber')!="undefined" && GetQueryString('ReferenceNumber')!=null)
	        	{
	        		ReNbr = GetQueryString('ReferenceNumber');
	        	} //JMS -- add Reference Number in register event
	        	else if(referenceNumber!=undefined && referenceNumber!="" && referenceNumber!=0)
	        	{
	        		ReNbr = referenceNumber;
	        	}
	        	var mode="Inbox";//GetQueryString('mode');
	        	
	        	var viewMode = document.getElementById('ViewModeHidden').value;
	        	//$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId');
	        	$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + "&folderId=" + GetQueryString('DocumentId') + "&transferId=" + document.getElementById("TransferIdHidden").value +"&comingFrom='MainViewer'"+"&viewMode='"+viewMode+"'";
	        	
	        	
	        	HideMask();
	        }

}

function openPDFViewer(itemId, attachmentId) {
	var mode = "Inbox";//GetQueryString('mode');
	//var language = $('#LanguageHidden').val().toLowerCase();
	var language = $('#LanguageHidden').val();
	//var viewMode = document.getElementById('ViewModeHidden').value;

	var viewMode = "true";
	var documentId = $("#DocumentIdHidden").val()
	var token = "${se.usercode}";
	var transferId = $("#TransferIdHidden").val();
	
	var url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId=" + itemId + "&AttachmentId=" + attachmentId + "&UserToken=" + token + "&Language=" + language + "&documentMode='" + mode + "'&folderId=" + documentId + "&documentId="+documentId+"&transferId=" + transferId + "&comingFrom='MainViewer'&viewMode=" + viewMode + "&documentCategory=" + $('#DocumentCatgeoryHidden').val();
	$(".DocumentMainPageRightPanel").find("iframe")[0].src = url;
}
/*function RefreshViewer(itemId, listId,referenceNumber, openViewer) {
    ShowMask();
    debugger;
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
        if (result.GetDocumentByIdResult.ViewerCaptionAbove != 'null') {
            captionAbove = result.ViewerCaptionAbove;
        }

        if (result.GetDocumentByIdResult.ViewerCaptionBelow != 'null') {
            captionBelow = result.GetDocumentByIdResult.ViewerCaptionBelow;
        }

        if (result.GetDocumentByIdResult.ReferenceNumber != 'null') {
            barcode = result.GetDocumentByIdResult.ReferenceNumber;
        }

        var viewerUrl = $('#ViewerUrlHidden').val() + '&ItemId=' + itemId + '&ListId=' + listId + '&barcodeItemId=' + document.getElementById('DocumentIdHidden').value + '&viewerMode=' + viewMode + '&language=EN&BarcodeText=' + barcode + '&CaptionBelowText=' + captionBelow + '&CaptionAboveText=' + captionAbove;
       // $(".DocumentMainPageRightPanel").find("iframe")[0].src = viewerUrl;
      //  $(".DocumentMainPageRightPanel").find("iframe")[0].src = "http://ajdlap:8080/es/apps/Viewer/files/vwr/Viewr.html&id=";
        
        if(itemId!=undefined){
        	var ReNbr = "12BB56789AA";
        	if(GetQueryString('ReferenceNumber')!="" && GetQueryString('ReferenceNumber')!="undefined" && GetQueryString('ReferenceNumber')!=null)
        	{
        		ReNbr = GetQueryString('ReferenceNumber');
        	} //JMS -- add Reference Number in register event
        	else if(referenceNumber!=undefined && referenceNumber!="" && referenceNumber!=0)
        	{
        		ReNbr = referenceNumber;
        	}
        	 //JMS -- add Reference Number in register event
        	if(openViewer || haveAnnotation(itemId)){
        		$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&ViewMode=true&id=getdocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr;
        	}
        	else{
        		$(".DocumentMainPageRightPanel").find("iframe")[0].src = "AisManager?Action=ViewDoc&Location=getDocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr;
        	}
            // hide pdf viewer on alert show >>
            if($('.sweet-alert', window.top.document).hasClass("visible")){
                var ua = window.navigator.userAgent;
                var msie = ua.indexOf("MSIE ");
                if (msie > 0 || !!navigator.userAgent.match(/Trident.*rv\:11\./)){
                    $(".DocumentMainPageRightPanel").hide();
                }
            }
            // hide pdf viewer on alert show <<
            //console.log("AisManager?Action=ViewDoc&Location=getDocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr);
            // $(".DocumentMainPageRightPanel").find("iframe")[0].src = "GetPart?Resource=b264ef1de8fc226823067e5bd75b6597&ResourceB=&SysTime=1509624806876";
        	// $(".DocumentMainPageRightPanel").find("iframe")[0].src = "http://localhost:8080/es/apps/Viewer/files/vwr/Viewr.html&id=";
            HideMask();
        }
    }, function (error) {
    });

  }*/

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

function CompleteCorrespondence() {
    LoadViewer();
    messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
        if (inputValue !== false) {
            Complete(inputValue);
        }
    });
 }

function Complete(text) {
    var delegate;
    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    } else {
        delegate = 0;
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CompeletDraftCorrespondence&token=' + document.getElementById("TokenHidden").value
            + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&note=' + text + '&delegatedUserGctId=' + delegate
            + '&transferId=' + document.getElementById("TransferIdHidden").value 
    }
    ).then(function () {
        window.parent.sweetAlert.close();
        window.parent.RefreshTree();
        window.parent.CloseDialog();
    });
}

function SendEntities() {
    LoadViewer();
    messagePrompt(resources_SendToReceivingEntities, resources_SendToReceivingEntitiesConfirmation, "", function (inputValue) {
        if (!inputValue) {
        	inputValue = "";
        }
            var delegate;
            if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                delegate = document.getElementById("DelegatedUserGtIdHidden").value;
            } else {
                delegate = "";
            }
            
            var delegateDept;
            if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
            	delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
            } else {
            	delegateDept = "";
            }
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'SendToReceivingEnities&token=' + document.getElementById("TokenHidden").value
                    + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&note=' + inputValue + '&delegatedUserGctId=' + delegate + '&delegatedDeptId=' + delegateDept
                    + '&transferId=' + document.getElementById("TransferIdHidden").value 
            }).then(function (result) {
                if (result == '') {
                    window.parent.sweetAlert.close();
                    window.parent.RefreshTree();
                    window.parent.CloseDialog();
                } else {
                    Alert(result.toString());
                }
            });
    });
}

function CompleteDocumentOrTask() {
    var documentId = document.getElementById('DocumentIdHidden').value;
    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';

    var params = JSON.stringify({
        documentId: documentId
    });

    CallWebMethod(getDocUrl, params, function (data) {
        //console.log(data);
        var sequence = data.GetDocumentByIdResult.ReferenceNumber
        if (sequence === null || sequence === "") {
            Alert(resources_CompleteValidationAlert);
        }
        else 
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
            
            var token = document.getElementById("TokenHidden").value;
            var transferId = document.getElementById("TransferIdHidden").value ;
        	
        	OpenWindow('DialogIframe', 'DialogDiv', 'ShowPage?Template=apps/SPA/templates/Templates/closeCorrespondence.html&UseFM=yes&delegate='+delegate
        			+"&token="+token+"&documentId="+documentId+"&transferId="+transferId, 800, 500, resources_CompleteConfirmation, false, false,refreshAfterComplete);
//        		selectPromptSPACloseTrans(resources_Complete, resources_CompleteConfirmation, function (text,publicCheck) {
//                    CompleteDocumentOrTaskFunction(text,publicCheck);
//                    updateCircular(publicCheck);
//            });
        }
    }, function (error) {
        Alert("Error on GetDocumentById");
    });
}
function refreshAfterComplete()
{
	window.parent.RefreshTree();
    if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
    	// mfd - issue m293
        //window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
        window.parent.frames[GetQueryString('FrameName')].refreshGrid();
    }
    window.parent.CloseDialog();	
}

function CompleteDocumentOrTaskFunction(text,publicCheck) {
    var delegate;
    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    } else {
        delegate = 0;
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask&token=' + document.getElementById('TokenHidden').value 
          + '&transferId=' + document.getElementById("TransferIdHidden").value + '&delegatedUserGctId=' + delegate + '&closureComments=' + text
    }).then(function () {
        window.parent.sweetAlert.close();
        window.parent.RefreshTree();
        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
        	// mfd - issue m293
            //window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
            window.parent.frames[GetQueryString('FrameName')].refreshGrid();
        }
        window.parent.CloseDialog();
    });
}

function updateCircular(publicCheck) {
	 $.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'updatecircular&token=' + document.getElementById('TokenHidden').value 
	          + '&transferId=' + document.getElementById("TransferIdHidden").value + '&closureComments='
	          + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&publicCheck='+publicCheck
	    }).then(function () {});
}
// InstrutionMultiLine >>
function ReplyPreviousUser(userName) {

    /*swal({
        title: resources_ReplyToPreviousUser,
        text: resources_ReplyToPreviousUserConfirmation + '[' + userName + '] ?',
        type: "input",
        showCancelButton: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        closeOnConfirm: true,
        animation: "slide-from-top"
        //inputPlaceholder: "Write something"
    },
function (inputValue) {
    	top.hideShowIframIeIssue('false');
    if (inputValue === false) {

    } else {
        var delegate;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegate = "";
        }
        
        var delegateDept;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
        	delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
        	delegateDept = "";
        }
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'Reply&token=' + document.getElementById("TokenHidden").value +
                '&transferId=' + document.getElementById("TransferIdHidden").value +
                '&instruction=' + inputValue +
                '&delegatedUserGctId=' + delegate +
                '&delegatedDeptId=' + delegateDept +
                '&publicInstruction=false'
        }).then(function () {
            window.parent.sweetAlert.close();
            window.parent.RefreshTree();
            // mfd - issue m481 ->
            if(delegate!=''){
                window.parent.RefreshDelegationTreeByCode(delegate);
            }
            // mfd - issue m481 <-
            window.parent.CloseDialog();
        });
    }
});
    top.hideShowIframIeIssue('true');*/
    swal({
        title: resources_ReplyToPreviousUser,
        html:true,
        text: "<p style='display: block;'>"+resources_ReplyToPreviousUserConfirmation + "[" + userName + "] ?</p>" +
            "<textarea id='replyText' style='width:100%;min-width:100%;max-width:100%;'></textarea>",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        top.hideShowIframIeIssue('false');
        if (inputValue === false) {
        } else {
            var text = $("#replyText").val().split("\n");
            var instruction = "";
            for(var i = 0;i < text.length;i++){
                instruction += text[i]+"</br>";
            }
            var delegate;
            if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                delegate = document.getElementById("DelegatedUserGtIdHidden").value;
            } else {
                delegate = "";
            }            
            var delegateDept;
            if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
                delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
            } else {
                delegateDept = "";
            }
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'Reply&token=' + document.getElementById("TokenHidden").value +
                    '&transferId=' + document.getElementById("TransferIdHidden").value +
                    '&instruction=' + instruction +
                    '&delegatedUserGctId=' + delegate +
                    '&delegatedDeptId=' + delegateDept +
                    '&publicInstruction=false'
            }).then(function () {
                window.parent.sweetAlert.close();
                window.parent.RefreshTree();
                if(delegate!=''){
                    window.parent.RefreshDelegationTreeByCode(delegate);
                }
                window.parent.CloseDialog();
            });
        }
    });
    top.hideShowIframIeIssue('true');
}

function ReplyPreviousStructure(structureName) {
    /*swal({
        title: resources_ReplyToPreviousStructure,
        text: resources_ReplyToPreviousStructureConfirmation + '[' + structureName + ']?',
        type: "input",
        showCancelButton: true,
        closeOnConfirm: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        animation: "slide-from-top"
        //inputPlaceholder: "Write something"
    },
function (inputValue) {
    	top.hideShowIframIeIssue('false');
    if (inputValue === false) {

    } else {
        var delegate;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegate = "";
        }
        
        var delegateDept;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
        	delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
        	delegateDept = "";
        }
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'ReplyToStructure&token=' + document.getElementById("TokenHidden").value +
                '&transferId=' + document.getElementById("TransferIdHidden").value +
                '&instruction=' + inputValue +
                '&delegatedUserGctId=' + delegate +
                '&delegatedDeptId=' + delegateDept +
                '&publicInstruction=false'
        }).then(function () {
            window.parent.sweetAlert.close();
            window.parent.RefreshTree();
            // mfd - issue m481 ->
            if(delegate!=''){
                window.parent.RefreshDelegationTreeByCode(delegate);
            }
            // mfd - issue m481 <-
            window.parent.CloseDialog();
        });
    }
});
    top.hideShowIframIeIssue('true');*/

    swal({
        title: resources_ReplyToPreviousStructure,
        html:true,
        text: "<p style='display: block;'>"+resources_ReplyToPreviousStructureConfirmation + "[" + structureName + "]?</p>" +
            "<textarea id='replyText' style='width:100%;min-width:100%;max-width:100%;'></textarea>",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        top.hideShowIframIeIssue('false');
        if (inputValue === false) {
        } else {
            var text = $("#replyText").val().split("\n");
            var instruction = "";
            for(var i = 0;i < text.length;i++){
                instruction += text[i]+"</br>";
            }
            var delegate;
            if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                delegate = document.getElementById("DelegatedUserGtIdHidden").value;
            } else {
                delegate = "";
            }            
            var delegateDept;
            if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
                delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
            } else {
                delegateDept = "";
            }
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'ReplyToStructure&token=' + document.getElementById("TokenHidden").value +
                    '&transferId=' + document.getElementById("TransferIdHidden").value +
                    '&instruction=' + instruction +
                    '&delegatedUserGctId=' + delegate +
                    '&delegatedDeptId=' + delegateDept +
                    '&publicInstruction=false'
            }).then(function () {
                window.parent.sweetAlert.close();
                window.parent.RefreshTree();
                if(delegate!=''){
                    window.parent.RefreshDelegationTreeByCode(delegate);
                }
                window.parent.CloseDialog();
            });
        }
    });
    top.hideShowIframIeIssue('true');
}

function ReplyAll() {
    /*swal({
        title: resources_ReplyToAll,
        text: resources_ReplyToAllConfirmation,
        type: "input",
        showCancelButton: true,
        closeOnConfirm: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        animation: "slide-from-top"
        //inputPlaceholder: "Write something"
    },
function (inputValue) {
    	top.hideShowIframIeIssue('false');
    if (inputValue === false) {

    } else {
        var delegate;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegate = "";
        }
        
        var delegateDept;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
        	delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
        	delegateDept = "";
        }
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'ReplyAll&token=' + document.getElementById("TokenHidden").value +
                '&transferId=' + document.getElementById("TransferIdHidden").value +
                '&instruction=' + inputValue +
                '&delegatedUserGctId=' + delegate +
                '&delegatedDeptId=' + delegateDept +
                '&publicInstruction=false'
        }).then(function () {
            window.parent.sweetAlert.close();
            window.parent.RefreshTree();
            // mfd - issue m481 ->
            if(delegate!=''){
                window.parent.RefreshDelegationTreeByCode(delegate);
            }
            // mfd - issue m481 <-
            window.parent.CloseDialog();
        });
    }
});
    top.hideShowIframIeIssue('true');*/
    swal({
        title: resources_ReplyToAll,
        html:true,
        text: "<p style='display: block;'>"+resources_ReplyToAllConfirmation + "</p>" +
            "<textarea id='replyText' rows='5' style='width:100%;min-width:100%;max-width:100%;'></textarea>",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        top.hideShowIframIeIssue('false');
        if (inputValue === false) {
        } else {
            var text = $("#replyText").val().split("\n");
            var instruction = "";
            for(var i = 0;i < text.length;i++){
                instruction += text[i]+"</br>";
            }
            var delegate;
            if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                delegate = document.getElementById("DelegatedUserGtIdHidden").value;
            } else {
                delegate = "";
            }            
            var delegateDept;
            if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
                delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
            } else {
                delegateDept = "";
            }
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'ReplyAll&token=' + document.getElementById("TokenHidden").value +
                    '&transferId=' + document.getElementById("TransferIdHidden").value +
                    '&instruction=' + instruction +
                    '&delegatedUserGctId=' + delegate +
                    '&delegatedDeptId=' + delegateDept +
                    '&publicInstruction=false'
            }).then(function () {
                window.parent.sweetAlert.close();
                window.parent.RefreshTree();
                if(delegate!=''){
                    window.parent.RefreshDelegationTreeByCode(delegate);
                }
                window.parent.CloseDialog();
            });
        }
    });    
    top.hideShowIframIeIssue('true');
}
// InstrutionMultiLine <<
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

function InternalBoradCast() {
    LoadViewer();
    swal({
        title: resources_SendInternalBroadCast,
        text: resources_SendToReceivingEntitiesConfirmation,
        type: "input",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: true,
        animation: "slide-from-top"
        //inputPlaceholder: "Write something"
    },
function (inputValue) {
    	top.hideShowIframIeIssue('false');
    if (inputValue === false) {

    } else {
        var delegate;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegate = 0;
        }
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'SendInternalBroadCast?token=' + document.getElementById("TokenHidden").value
                + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&note=' + inputValue + '&delegatedUserGctId=' + delegate
        }).then(function (result) {
            if (result == '') {
                window.parent.sweetAlert.close();
                window.parent.RefreshTree();
                window.parent.CloseDialog();

            } else {
                Alert(result.toString());
            }

        });
    }
});
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
        if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
                $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
            } else {
                $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
                $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
            }
        } else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
        }
    }
    top.hideShowIframIeIssue('true');
}

function ConfirmDeleteNote(id, documentId, transferId) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DeleteNote&token=' + document.getElementById("TokenHidden").value + '&noteId=' + id + '&documentId=' + documentId + '&transferId=' + transferId
    }).then(function (result) {
        if (result == 'true') {
            sweetAlert.close();
            var frame = document.getElementById('ifr_NotesTab');
            frame.src = frame.src;
        } else {
            Alert(resources_NoPermissionToDeleteNote);
        }
    }).fail(function () {
    });

}

function ConfirmDeleteLink(listFolderIds,listLinkedFolderIds) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DeleteLinkedMail&token=' + document.getElementById("TokenHidden").value + '&listFolderIds=' + listFolderIds + '&listLinkedFolderIds=' + listLinkedFolderIds
    }).then(function (result) {
        if (result == 'true') {
            sweetAlert.close();
            var frame = document.getElementById('ifr_LinkedMailsTab');
            frame.src = frame.src;
            //window.frames['ifr_LinkedMailsTab'].location = window.frames['ifr_LinkedMailsTab'].location;
        } else {
            Alert(resources_NoPermissionToDeleteLinkedMail);
        }
    }).fail(function () {
    });

}

function AddTag() {
    messagePrompt(resources_AddTag, "", "", function (inputValue) {
        if (inputValue !== false) {
            if (!ValidateStringCharacters(inputValue)) {
                Alert(resources_InvalidCharactersString);
                sweetAlert.close();
                return false;
            }
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'AddTags&tag=' + inputValue
            }).then(function (data) {

                var tags = [];
                var selectedTag = null;
                for (var i = 0; i < data.length; i++) {
                    var obj = { "value": data[i].toString().replace(' ', ''), "text": data[i] };
                    if (data[i] == inputValue) {
                        selectedTag = obj;
                    }
                    tags.push(obj);
                }
                window.frames['ifr_AttributesTab'].FillTag(tags);
                window.frames['ifr_AttributesTab'].SelectNewTag(selectedTag);

                sweetAlert.close();

            });
        }
    }, null, '', true);
}

function Proceed(transferId) {
    var delegation = 0;
    if ($('#DelegatedUserGtIdHidden').val() != '') {
        delegation = $('#DelegatedUserGtIdHidden').val();
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ProceedTo&token=' + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&delegatedUserGctId=' + delegation + '&currentTransfer=' + transferId
    }).then(function (result) {
        window.ShowConfirmation(resources_Proceed, resources_ProceedConfirmation + '[' + result.FullName + '] ?', function () {
            ConfirmProceed(transferId);
        }, null, true);
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function ConfirmProceed(transferId) {
    var delegation = 0;
    if ($('#DelegatedUserGtIdHidden').val() != '') {
        delegation = $('#DelegatedUserGtIdHidden').val();
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'Proceed&token=' + $('#TokenHidden').val() + '&documentId=' + $('#DocumentIdHidden').val() + '&delegatedUserGctId=' + delegation + '&currentTransfer=' + transferId
    }).then(function (result) {
        if (result == true) {
            window.parent.RefreshTree();
            window.parent.CloseDialog();
        } else {
            Alert(resources_NoAvailableWorkflow);
        }
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function CloseDetailsPage() {
    $("#DocumentMainPageLeftPanel").hide();
    $("#DocumentMainPageRightPanel").show();
    //if (document.body.clientWidth < 767) {
    $("#DocumentMainPageRightPanel").css("width", "calc(100% - 2px)");
    //} else {
    //    $("#DocumentMainPageRightPanel").css("width", "calc(63% - 1px)");
    //}
    $(".DocumentMainPage .PanelSwitcher").find("i").css("left", "-10px");
    $(".DocumentMainPage .PanelSwitcher").find("i").css("right", "auto");
    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        $(".DocumentMainPage .PanelSwitcher").find("i").css("transform", "rotate(90deg)");
    } else {
        $(".DocumentMainPage .PanelSwitcher").find("i").css("transform", "rotate(-90deg)");
    }
    $(".DocumentMainPage .PanelSwitcher").attr("onclick", "OpenDetailsPage();");
}

function OpenDetailsPage() {
    $("#DocumentMainPageLeftPanel").show();
    //if (document.body.clientWidth < 767) {
    //    $("#DocumentMainPageRightPanel").hide();
    //    $("#DocumentMainPageLeftPanel").css("width", "calc(100% - 1px)");
    //} else {
    $("#DocumentMainPageLeftPanel").css("width", "calc(37% - 1px)");
    $("#DocumentMainPageRightPanel").css("width", "calc(63% - 2px)");
    //}
    $(".DocumentMainPage .PanelSwitcher").find("i").css("right", "-10px");
    $(".DocumentMainPage .PanelSwitcher").find("i").css("left", "auto");
    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        $(".DocumentMainPage .PanelSwitcher").find("i").css("transform", "rotate(-90deg)");
    } else {
        $(".DocumentMainPage .PanelSwitcher").find("i").css("transform", "rotate(90deg)");
    }
    $(".DocumentMainPage .PanelSwitcher").attr("onclick", "CloseDetailsPage();");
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
};

function HideTabs() {
    $('#DocumentMainPageLeftPanel').animate({ width: '20px' }, function () { ResizeMiddleSection(); });
    if (calendarLanguage.toLowerCase() == "ar") {
        $("#ShowAnchor i").addClass("previous");
        $("#HideAnchor i").addClass("next");
        $("#ShowAnchor i").removeClass("next");
        $("#HideAnchor i").removeClass("previous");
    }
    $("#ShowAnchor").show();
    $("#HideAnchor").hide();
    $(".chrometabs").hide();
    $("#div_TabsIframes").hide();
    $("#DocumentMainPageLeftPanel > div > span").hide();
}

function ShowTabs() {
    $('#DocumentMainPageLeftPanel').animate({ width: '37%' }, function () { ResizeMiddleSection(); });
    if (calendarLanguage.toLowerCase() == "ar") {
        $("#ShowAnchor i").addClass("previous");
        $("#HideAnchor i").addClass("next");
        $("#ShowAnchor i").removeClass("next");
        $("#HideAnchor i").removeClass("previous");
    }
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

function ConfirmDeleteOtherAttachement(id) {

    var data = {
        token: document.getElementById("TokenHidden").value,
        id: id
    };
    var postedData = JSON.stringify(data);
    CallWebMethod(document.getElementById("ActionsUrlHidden").value + 'DeleteOtherAttachment', postedData, function () {
        sweetAlert.close();
        window.frames['ifr_NonarchivedTab'].BuildGrid();
    }, null);
}

function SaveAndEdit() {
    SaveToDraf();
    $("#EditInOfficeButton").trigger('click');
}
$.fn.tabIndex = function () {
    return $(this).parent().find(this).index() - 1;
};
$.fn.selectTabByID = function (tabID) {
    $(this).tabs("option", "active", $('#' + tabID).tabIndex());
};
$.fn.selectTabByIndex = function (tabIndex) {
    $(this).tabs("option", "active", tabIndex);
};

var isOpened = true;
function ToggleLeftDetails() {
    if (isOpened) {
        $("#DocumentMainPageLeftPanel").addClass("Closed");
        $("#DocumentMainPageRightPanel").addClass("FullView");
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            $(".PanelSwitcher").addClass("DirectedToRight");
        } else {
            $(".PanelSwitcher").addClass("DirectedToRight");
        }
		$(".icon-slideViewerPanelArrow").hide();
        isOpened = false;
    } else {
        $("#DocumentMainPageLeftPanel").removeClass("Closed");
        $("#DocumentMainPageRightPanel").removeClass("FullView");
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            $(".PanelSwitcher").removeClass("DirectedToRight");
        } else {
            $(".PanelSwitcher").removeClass("DirectedToRight");
        }
		$(".icon-slideViewerPanelArrow").show();
        isOpened = true;
    }
    if ($(".OtherOptionsTabDropdown").is(":visible") == true) {
        $(".OtherOptionsTabDropdown").toggle("blind");
    }
}
var rightPanelOpened = true;
function ToggleRightDetails() {
    if (rightPanelOpened) {
        $("#DocumentMainPageRightPanel").addClass("Closed");
        $("#DocumentMainPageLeftPanel").addClass("FullView");
		$(".PanelSwitcher").addClass("DirectedToLeft");
		$(".icon-slidePanelArrow").hide();
        rightPanelOpened = false;
    } else {
        $("#DocumentMainPageRightPanel").removeClass("Closed");
        $("#DocumentMainPageLeftPanel").removeClass("FullView");
		$(".PanelSwitcher").removeClass("DirectedToLeft");
		$(".icon-slidePanelArrow").show();
        rightPanelOpened = true;
    }
    // if ($(".OtherOptionsTabDropdown").is(":visible") == true) {
        // $(".OtherOptionsTabDropdown").toggle("blind");
    // }
}


function TreeObjects(data) {
    var arrayCollection = [];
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
            if(data[i].FolderId=="1S")
                continue;
                
            var extraParams = {};
            extraParams.IsFile = data[i].IsFile;
            extraParams.FullPath = data[i].FullPath;
            extraParams.IsOriginalMail = data[i].IsOriginalMail;
            extraParams.ItemId = data[i].ItemId;
            extraParams.SiteId = data[i].SiteId;
            extraParams.ListId = data[i].ListId;
            extraParams.FileGuid = data[i].FileGuid;
            extraParams.WebId = data[i].WebId;
            // mfd-21-09-18 post transfer id
            extraParams.TransferId = data[i].transferId;
            // extraParams.ParentAttachmentId = data[i].ParentAttachmentId;
            extraParams.ParentAttachmentId = "2S";//SAU all in one attachment folder
            extraParams.CreatedBy = data[i].CreatedBy;
            extraParams.SiteUrl = data[i].SiteUrl;
    
            var obj = {};
            if (data[i].Id == '-1') {
                extraParams.Id = data[i].FolderId;
                obj.id = 'folder_' + data[i].FolderId;
            } else {
                extraParams.Id = data[i].Id;
                obj.id = 'file_' + data[i].Id;
            }
    
            if (data[i].ParentAttachmentId != null) {
                // obj.parent = 'folder_' + data[i].ParentAttachmentId;
                obj.parent = 'folder_2S';//SAU all in one attachment folder
            } else {
                obj.parent = "#";
            }
    
            if (data[i].Name == "Original Mail") {
                obj.text = resources_OriginalMail;
            }
            else if (data[i].Name == "Attachments") {
                obj.text = resources_Attachments;
            }  else if (data[i].Name == "Delivery Note") {
                obj.text = resources_DeliveryNote;
            } else {
                obj.text = data[i].Name;
            } 
    
            if (data[i].IsFile == "true") {
                obj.icon = 'apps/ctsc/images/Resources/PDF.svg';
            } else {
                obj.icon = 'apps/ctsc/images/Resources/FolderTree.svg';
            }
            
            obj.data = extraParams;

            arrayCollection.push(obj);
        }

    }
    return arrayCollection;
}

function compare(a, b) {
    if (a.data && b.data) {
        if (a.data.IsFile && !b.data.IsFile) {
            return 1;
        }
        if (!a.data.IsFile && b.data.IsFile) {
            return -1;
        }
        if ((a.data.IsFile && b.data.IsFile) || (!a.data.IsFile && !b.data.IsFile)) {
            if (a.parent === '#' && b.parent === '#') {
                if (a.text === resources_Attachments) {
                    //a > b so b will appear first b is the Original Mail
                    return 1;
                }
                else {
                    return -1;
                }
            }
            if (a.id.toLowerCase() < b.id.toLowerCase()) {
                return 1;
            }
            if (a.id.toLowerCase() > b.id.toLowerCase()) {
                return -1;
            }
            return 0;
        }
    }
}
function actionVoteTab(action){
	if(action == "show"){
		$("#li_VoteListTab").show();
	}else if(action == "remove"){
		$("#li_VoteListTab").remove();
	}
}
function reloadVoteTab(){
	$('#ifr_VoteListTab')[0].contentWindow.init();
}