
	
	var statusId     =  GetQueryString('StatusId'); 
	var transferType =  GetQueryString('transferType');
	
	var folderView = "";
	var nodeId = "";
	var documentId = "";
	var documentCategory = "";
	var statusId = "";

$(document).ready(function () {
	$("#DocumentIdHidden").val(GetQueryString('DocumentId'));  
	$("#TransferIdHidden").val(GetQueryString('TransferId')); 
	$("#StatusIdHidden").val(GetQueryString('StatusId'));  
	$("#DocumentCatgeoryHidden").val(GetQueryString('DocumentCategoryId'));  
	$("#Category_name").val(GetQueryString('Category_name'));  
	$("#ViewModeHidden").val(GetQueryString('ViewMode'));  
	$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'));  
	$("#DelegatedUserStcGtIdHidden").val(GetQueryString('delegationDeptId')); 
	
	var statusId     =  GetQueryString('StatusId'); 
	var transferType =  GetQueryString('transferType');
	
    ShowMask();
    if (GetQueryString('RefreshTree') == 'True') {
        window.parent.RefreshTree();
        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
            window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
        }
    }
    loadData();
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
    var subject;
    var mode = GetQueryString('mode');
    var nodeId = GetQueryString("NodeId");
		var	nodeName = GetQueryString("NodeName");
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
        
         
                var viewMode = document.getElementById('ViewModeHidden').value;
                var frameName = GetQueryString('FrameName');
                var referenceNumber = GetQueryString('ReferenceNumber');
                var subject = GetQueryString('subject');
                var isAccepted = GetQueryString('accepted');
         
                var oldDocument = '';
                if (GetQueryString('OldDocument') != '' && GetQueryString('OldDocument') != null) {
                    oldDocument = GetQueryString('OldDocument');
                }
                var queryString = "FrameName=" + frameName + "&DocumentId=" + documentId 
                				+ "&DocumentCategoryId=" + documentCategory + "&ViewMode=" + viewMode 
                				+ "&StatusId=" + statusId + "&TransferId=" + transferId  + "&isAccepted=" + isAccepted 
                				+ "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() 
                				+ "&delegationDeptId=" + $('#DelegatedUserStcGtIdHidden').val() 
                				+ "&mode="+mode+"&FolderView="+ folderView 
                				+ "&ReferenceNumber="+ referenceNumber
                				+ "&subject="+ subject
                				+ "&NodeId="+ nodeId
                				+ '&OldDocument=' + oldDocument + "&time=" + new Date().getTime().toString() + "&UserToken=${se.usercode}";
                var taskUrl = showPage + "Templates/Tasks.html&UseFM=yes&" + queryString;
                var attributesUrl = showPage + "Templates/IndexesFormDynamic.html&UseFM=yes&" + queryString + "&branchId=" + "${se.branch_id}";
              //  if(categoryId == "Incoming")
            	//{
                if(mode == 'managecorrespondence')
                {
                	attributesUrl = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&" + queryString + "&branchId=" + "${se.branch_id}&ViewMode=false&iselectronic=" + GetQueryString('iselectronic');
                }
                else
                {
                	attributesUrl = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&" + queryString + "&branchId=" + "${se.branch_id}&ViewMode=True&iselectronic=" + GetQueryString('iselectronic');
                }
            	//}
                var attachementsUrl = showPage + "Templates/Attachements.html&UseFM=yes&" + queryString;
                var notesUrl = showPage + "Templates/NotesList.html&UseFM=yes&" + queryString;
                var replyURL = showPage + "Templates/ReplyTemplatesForm.html&CSRFID=${CSRFID}&UseFM=yes&documentCategory="+documentCategory+"&DocumentId=" + documentId + "&TransferId=" + transferId +  "&fromTransferForm=true";
                var linkedMailsUrl = showPage + "Templates/LinkedMailList.html&UseFM=yes&" + queryString+"&isLink=1";
                var IcharaMailsUrl = showPage + "Templates/LinkedMailList.html&UseFM=yes&" + queryString+"&isLink=0";
                var classificationLstUrl = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=CLASSIFICATION_GRID&Where=folder_id='" + documentId +"'&JSONCTS=true&UseFM=yes&iconsToDisplay=0&UseFM=yes&hideToolbar=true&DocCount=yes&HideDocs=false&HideSearch=false&JSADDON=apps/ctsc/scripts/addons/Classification_Addon.js&" + queryString;
                var consultantsLstUrl = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=CONSULTANTS_GRID&HideFields=SUBJECT_NEW,CONSULTANT_COMMENT&Where=folder_id='" + documentId +"'&JSONCTS=true&UseFM=yes&iconsToDisplay=0&UseFM=yes&hideToolbar=true&DocCount=yes&HideDocs=false&HideSearch=false&JSADDON=apps/ctsc/scripts/addons/Consultants_Addon.js&&DocumentId=" + documentId+"&TransferId=" + transferId  ;
                
                /*var classificationLstUrl = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName=CTS_DOCUMENT_CLASSIFICATION_V&Where=folder_id='" + documentId +"'&JSONCTS=true&UseFM=yes&iconsToDisplay=0&UseFM=yes&hideToolbar=true&DocCount=yes&HideDocs=false&HideSearch=false&JSADDON=apps/ctsc/scripts/addons/Classification_Addon.js&" + queryString;
                var consultantsLstUrl = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName=CTS_CONSULTANTS_COMMENTS&HideFields=SUBJECT_NEW,CONSULTANT_COMMENT&Where=folder_id='" + documentId +"'&JSONCTS=true&UseFM=yes&iconsToDisplay=0&UseFM=yes&hideToolbar=true&DocCount=yes&HideDocs=false&HideSearch=false&JSADDON=apps/ctsc/scripts/addons/Consultants_Addon.js&" + queryString;
               */ var visualTracksUrl = showPage + "Templates/VisualTrackList.html&UseFM=yes&" + queryString;
                var barcodeUrl = showPage + "Barcodes/BarcodePage.html&UseFM=yes&" + queryString;
                //JMS -- Add an icon to distinguish linked correspondences from ordinary correspondences
                var fromIcon = GetQueryString('fromIcon');
             
                //JMS -- Delete Non Archived Attachments - 2016-12-22_15-46-23 
              var nonArchivedAttUrl = showPage + "Templates/NonArchivedAttachment.html&UseFM=yes&" + queryString;
              var tarnsferMemoUrl = showPage + "Templates/TransferMemo.html&UseFM=yes&" + queryString;
                LoadViewer();
                var NotesTabClass='';
                var TransferMemoTab = '';
                if (statusId != "Created" && transferId != '0' && mode != 'managecorrespondence') {
                    CreateTabInCustomPanel('div_TabsIframes', resources_myTransfer, 'TaskTab', taskUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                    NotesTabClass='HiddenTab';
                }
                
                	CreateTabInCustomPanel('div_TabsIframes', resources_Attributes, 'AttributesTab', attributesUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                	CreateTabInCustomPanel('div_TabsIframes', resources_Attachments, 'AttachementsTab', attachementsUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
                	CreateTabInCustomPanel('div_TabsIframes', resources_LinkedMails, 'LinkedMailsTab', linkedMailsUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
                	CreateTabInCustomPanel('div_TabsIframes', resources_IcharaIla, 'IcharaMailsTab', IcharaMailsUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
                	CreateTabInCustomPanel('div_TabsIframes', resources_Reply, 'replyTab', replyURL, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
	           
                if(mode != 'managecorrespondence')
                {
	               // CreateTabInCustomPanel('div_TabsIframes', '${tr.Barcode}', 'BarcodeTab', barcodeUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','', false);
	                
                	CreateTabInCustomPanel('div_TabsIframes', '${tr.Non Archived Attachments}', 'NonarchivedTab', nonArchivedAttUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
	                CreateTabInCustomPanel('div_TabsIframes', resources_ClassificationList, 'ClassificationsTab', classificationLstUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
	               
	                // Make sure that the document is accepted and the logged in department is "Consultant Department" before showing consultants tab 
	                if("${se.ctsDepartment}" == '5' || "${se.ctsDepartment}" == '8')
	                {
	                	CreateTabInCustomPanel('div_TabsIframes', resources_ConsultantsList, 'ConsultantsTab', consultantsLstUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
	                }
                }
                
                if(NotesTabClass=='HiddenTab'){
                $("#li_NotesTab").css("display","list-item");
                $("#li_NotesTabLink").css("display","none");
                }else{
                	 $("#li_LinkedMailsTab").css("display","list-item");
                     $("#li_LinkedMailsTabLink").css("display","none");
                     
                     $("#li_IcharaMailsTab").css("display","list-item");
                     $("#li_IcharaMailsTabLink").css("display","none");
                	
                }
                //Line added to resolve issue 9
                if(mode != 'managecorrespondence')
                {
                	CreateTabInCustomPanel('div_TabsIframes', resources_Notes, 'NotesTab', notesUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
                	

            	 if("${se.ctsDepartment}" == '2' || "${se.ctsDepartment}" == '6' || "${se.ctsDepartment}" == '19'  || "${se.ctsDepartment}" == '21' || "${se.ctsDepartment}" == '5' || "${se.ctsDepartment}" == '8' || "${se.ctsDepartment}" == '111111' || "${se.ctsDepartment}" == '7'){            		 
            		 CreateTabInCustomPanel('div_TabsIframes', resources_TransferMemo, 'TransferMemoTab', tarnsferMemoUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
            	 }

                }
                	//JMS -- Add an icon to distinguish linked correspondences from ordinary correspondences
            	//bea - issue 483
                //if(statusId != "Created" && transferId != '0' && fromIcon == "hasLinkedCorrIcon") 
            	if(fromIcon == "hasLinkedCorrIcon")
                {
                	$('#li_LinkedMailsTab').click();
                	$("#li_LinkedMailsTab").css("display","list-item");

                	$('#li_IcharaMailsTab').click();
                	$("#li_IcharaMailsTab").css("display","list-item");
                }
				//bea - issue 475 ->
				else if( fromIcon == "hasAttachmentIcon") 
                {
                	$('#li_AttachementsTab').click();
                	$("#li_AttachementsTab").css("display","list-item");
                }
				//bea - issue 475 <-
                else if(statusId != "Created" && transferId != '0' && mode != 'managecorrespondence') {
                	//Line commented to resolve issue 9
                	//CreateTabInCustomPanel('div_TabsIframes', resources_Notes, 'NotesTab', notesUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab');
                    CreateTabInCustomPanel('div_TabsIframes', resources_Tracking, 'TrackingTab', visualTracksUrl, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', false);
                    $('#li_TaskTab').click();
                }
                else {
                    $('#li_AttributesTab').click();
                }
            	 if(mode != 'managecorrespondence')
                 {
            		 CreateTabInCustomPanel('div_TabsIframes','...', 'OtherOptionsTab', '', true, 'apps/ctsc/images/Resources/CloseGrey.png', '', false);
                            $("#div_TabsIframes").css("height", "calc(100% - " + document.getElementById("TabToolbarContainer").clientHeight + "px)");
                 }
                            
    }
}


function LoadViewer(referenceNumber) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetOriginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&loadContent=false',
        cache: false
    }).then(function (data) {
        if (data.ItemId != undefined) {
        	//JMS -- add referenceNumber in register event
            RefreshViewer(data.ItemId, data.Id,referenceNumber);
        }
    });
}

function UnloadViewerAfterDelete() {
    $(".DocumentMainPageRightPanel").find("iframe")[0].src = "";
}
function downloadFile(itemId, listId,referenceNumber, openViewer)
{

	$(".DocumentMainPageRightPanel").find("iframe")[0].src = document.getElementById("ActionsUrlHidden").value + 'downloadFile&token=' + document.getElementById("TokenHidden").value + '&attachmentId=' + itemId;

}

function RefreshViewer(itemId, listId,referenceNumber, openViewer) 
{
	if($('#viewAttachment').val() == "true")
	{
		var UserToken="${se.usercode}";
		var Language=$('#LanguageHidden').val().toLowerCase();
		/*if(("Inbox" == statusId && "CC" == transferType))
		{
			return;
		}*/
		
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
	        	var mode="Inbox";//GetQueryString('mode');
	        	
	        	/*//$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId');
	            
	        	$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId')+"&comingFrom='MainViewer'";
	        	
	        	*/
	        	var viewMode = document.getElementById('ViewModeHidden').value;
	        	//$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId');
	        	$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + "&folderId=" + GetQueryString('DocumentId') + "&transferId=" + document.getElementById("TransferIdHidden").value +"&comingFrom='MainViewer'"+"&viewMode='"+viewMode+"'";
	        	
	        	
	        	HideMask();
	        }
	    }, function (error) {
	    });
	}
}

function openPDFViewer(newitemId,attachmenttId,pageIdd)
{
	var mode="Inbox";//GetQueryString('mode');
	var UserToken="${se.usercode}";
	var Language=$('#LanguageHidden').val().toLowerCase();
	var viewMode = document.getElementById('ViewModeHidden').value;
	//$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+newitemId+"&AttachmentId="+attachmenttId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId')+"#page="+pageIdd;

	
	$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+newitemId+"&AttachmentId="+attachmenttId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId')+ "&transferId=" + document.getElementById("TransferIdHidden").value+"&comingFrom='MainViewer'"+"&viewMode='"+viewMode+"'"+"#page="+pageIdd;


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
        localStorage['refreshWindow']='true';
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
     		    url: document.getElementById("ActionsUrlHidden").value + 'sendtoreceivingenities&token=' + document.getElementById("TokenHidden").value
               + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&note=' + inputValue + '&delegatedUserGctId=' + delegate + '&delegatedDeptId=' + delegateDept
               + '&transferId=' + document.getElementById("TransferIdHidden").value ,
     		   cache: false,
     		   async: false,
     		   success: function(result) {
     			  if (result == '') {
                      window.parent.sweetAlert.close();
                      window.parent.RefreshTree();
                      localStorage['refreshWindow']='true';
                      window.parent.CloseDialog();
                  } else {
                      Alert(result.toString());
                  }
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
        else {
            messagePrompt(resources_Complete, resources_CompleteConfirmation, "", function (inputValue) {
                if (inputValue !== false) {
                    //console.log(inputValue);
                    CompleteDocumentOrTaskFunction(inputValue);
                }
            });
        }
    }, function (error) {
        Alert("Error on GetDocumentById");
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
        url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask&token=' + document.getElementById('TokenHidden').value + '&transferId=' + document.getElementById("TransferIdHidden").value + '&delegatedUserGctId=' + delegate + '&closureComments=' + text
    }).then(function () {
        window.parent.sweetAlert.close();
        window.parent.RefreshTree();
        if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
        	// mfd - issue m293
            //window.parent.frames[GetQueryString('FrameName')].RebuildGrid();
           /* window.parent.frames[GetQueryString('FrameName')].refreshGrid();*/
        }
        localStorage['refreshWindow']='true';
        window.parent.CloseDialog();
    });
}

function ReplyPreviousUser(userName) {

    swal({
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
            localStorage['refreshWindow']='true';
            window.parent.CloseDialog();
        });
    }
});
    top.hideShowIframIeIssue('true');
}

function ReplyPreviousStructure(structureName) {

    swal({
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
            localStorage['refreshWindow']='true';
            window.parent.CloseDialog();
        });
    }
});
    top.hideShowIframIeIssue('true');
}

function ReplyAll() {
    swal({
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
            localStorage['refreshWindow']='true';
            // mfd - issue m481 <-
            window.parent.CloseDialog();
        });
    }
});
    top.hideShowIframIeIssue('true');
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
                localStorage['refreshWindow']='true';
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

function ConfirmDeleteLink(listFolderIds,listLinkedFolderIds,isLinkVar) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DeleteLinkedMail&token=' + document.getElementById("TokenHidden").value + '&listFolderIds=' + listFolderIds + '&listLinkedFolderIds=' + listLinkedFolderIds + '&isLink='+ isLinkVar
    }).then(function (result) {
        if (result == 'true') {
            sweetAlert.close();
            
            if(isLinkVar == '1'){
            	var frame = document.getElementById('ifr_LinkedMailsTab');
            }
            else{
            	var frame = document.getElementById('ifr_IcharaMailsTab');
            }
            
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
            localStorage['refreshWindow']='true';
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
        isOpened = false;
    } else {
        $("#DocumentMainPageLeftPanel").removeClass("Closed");
        $("#DocumentMainPageRightPanel").removeClass("FullView");
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            $(".PanelSwitcher").removeClass("DirectedToRight");
        } else {
            $(".PanelSwitcher").removeClass("DirectedToRight");
        }
        isOpened = true;
    }
    if ($(".OtherOptionsTabDropdown").is(":visible") == true) {
        $(".OtherOptionsTabDropdown").toggle("blind");
    }
}

function loadData(){

	$.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"loadData",
		async: false,
		data:{
			token: $('#TokenHidden').val(),
			transferId: GetQueryString("TransferId"),
			nodeId: GetQueryString("NodeId"),
			nodeName: GetQueryString("NodeName")
		}
    }).then(function (result){
    	
		if(result.DocumentId!=undefined){
			documentId = result.DocumentId;  
		}else{
			documentId = GetQueryString("DocumentId");
		}
		if(result.DocumentCatgeory!=undefined){			
			documentCategory = result.DocumentCatgeory;  
		}else{
			documentCategory = GetQueryString("DocumentCategoryId");
		}
		if(result.Status!=undefined){			
			statusId = result.Status;  
		}else{
			statusId = GetQueryString("StatusId");
		}
		
		if(result.NodeId!=undefined){			
			nodeId = result.NodeId;  
		}else{
			nodeId = GetQueryString("NodeId");
		}
		
		debugger;
		var folderViewTemplate = GetQueryString("FolderView");
		if(folderViewTemplate!=undefined && folderViewTemplate!="undefined" && folderViewTemplate!=""){			
			folderView = folderViewTemplate ;  
		}else{
			folderView = result.FolderView;
		}
		if(result.Classification!=undefined){
			classificationId = result.Classification
		}else{
			classificationId = "0";
		}
		LoadTabs();
    });
}




