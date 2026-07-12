var mode= $("#Mode").val();
var showPage = "ShowPage?Template=apps/ctsc/templates/";
var hideBtnReceiptNote  = "${decode(ContextParams,R_RECEIPTNOTE, R_RECEIPTNOTE)}"!="1"; //unused
var hihglight           = "${decode(ContextParams,R_HIGHLIGHT, R_HIGHLIGHT)}"=="1"; //unused
var hideBtnReceived     = "${decode(ContextParams,R_RECEIVE, R_RECEIVE)}"!="1"; //unsused
var hideBtnNewTransfer  = "${decode(ContextParams,R_TRANSFER, R_TRANSFER)}"!="1";
var hideBtnHold         = "${decode(ContextParams,R_HOLD, R_HOLD)}"!="1";//unsused
var hideBtnMerge        = "${decode(ContextParams,R_MERGE, R_MERGE)}"!="1";//unsused
var hideBtnClose        = "${decode(ContextParams,R_CLOSE, R_CLOSE)}"!="1";
var hidebtnViewCorresp  = "${decode(ContextParams,R_VIEW, R_VIEW)}"!="1"; //to be added open in view mode
var hideBtnPrint        = "${decode(ContextParams,R_PRINT, R_PRINT)}"!="1";//unsused
var hidebtnMail         = "${decode(ContextParams,R_EMAIL, R_EMAIL)}"!="1";
var hidebtnTracker      = "${decode(ContextParams,R_TRACKER, R_TRACKER)}"!="1";
var hidebtnExport       = "${decode(ContextParams,R_EXPORT, R_EXPORT)}"!="1";//unsused
var hideBtnCreateOut    = "${decode(ContextParams,R_CREATEOUTGOING, R_CREATEOUTGOING)}"!="1";
var hideBtnSend         = "${decode(ContextParams,R_SEND, R_SEND)}"!="1";//unsused
var hideBtnRecall       = "${decode(ContextParams,R_RECALL, R_RECALL)}"!="1";
var hideBtnFollowUp     = "${decode(ContextParams,R_FOLLOWUP, R_FOLLOWUP)}"!="1";
var hideBtnFilter       = "${decode(ContextParams,R_FILTER, R_FILTER)}"!="1";
var hideBtnDelete       = "${decode(ContextParams,R_Delete, R_Delete)}"!="1";
var hideBtnRegister     = "${decode(ContextParams,R_Register, R_Register)}"!="1";//unsused
var hideBtnArchive      = "${decode(ContextParams,R_Archive, R_Archive)}"!="1";
var hideBtnUnlock       = "${decode(ContextParams,R_UNLOCK, R_UNLOCK)}"!="1";
var hideBtnSignature    = "${decode(ContextParams,R_SIGNATURE, R_SIGNATURE)}"!="1";//unsused
var hideBtnRestore      = "${decode(ContextParams,R_RESTORE, R_RESTORE)}"!="1";//unsused
var hideBtnReply        = "${decode(ContextParams,R_REPLY, R_REPLY)}"!="1";//unsused
var hideBtnAdditionalAction  = "${decode(ContextParams,R_ADDITIONALACTION, R_ADDITIONALACTION)}"!="1";//unsused
var CCedPurpose = 29;
var language = $('#LanguageHidden').val();


function SetFollowupDueDate()
{
	debugger;
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
    	var url = showPage + 'Templates/FollowupDueDate.html&UseFM=yes&TransferId=' + selectedRow[0].TRANSFER_ID;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 400, 400, resources_SetDueDate, false, false,refreshGrid);
    	
    } else {
        Alert(resources_SelectOnlyOneRow);
    }

}

/**
 * JMS
 * ADD FOLLOWUP MENUS
 */
function corresAddOn_complete() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
    	CompleteConfirmation(selectedRow[0].TRANSFER_ID);
    } else {
        Alert(resources_SelectOnlyOneRow);
    }
}
/**
 * JMS
 * ADD FOLLOWUP MENUS
 */
function CompleteConfirmation(transferId) {
	
	window.parent.messagePrompt(resources_Confirm, resources_CompleteFollowUpConfirmation, "", function (inputValue) {
		
		window.parent.ShowMask();
	    var params = {};
	    params.transferId = transferId;
	    params.comment = inputValue;
	    var postedData = JSON.stringify(params);
	    postedData = JSON.parse(postedData);
	    $.ajax({
	    	 url: document.getElementById("ActionsUrlHidden").value + 'completefollowup',
	         type: "POST",
	         data: postedData,
	         processData: true,
	    }).then(function (result) {
	        window.parent.HideMask();
	        if (result.CompleteResult == true) {
	            window.parent.RefreshTree();
	            refreshGrid();
	        } else {
	            Alert(resources_CallFailed);
	        }
	    }).fail(function (xhr) {
	        HideMask();
	        Alert(resources_CallFailed);
	    });
    });
}

/**
 * JMS 
 * override the OpenSelected (double click event) of the genericDataTable 
 * @param obj
 */
function OpenSelected(obj)
{
	 var dkey = obj.DKEY;
	 var statusID =  obj.FU_STATUSID;
	 var folderId =  obj.FOLDER_ID;
	//myo - m222, m235, m236, m237 -->
	 var title;
	 switch(mode)
	 {
	 	case "Delayed":
	 		title = "${tr.FollowUp_Delayed}";
	 		break;
	 	case "In Process":
	 		title = "${tr.FollowUp_InProcess}";
	 		break;
	 	case "Postponed":
			title = "${tr.FollowUp_Postponed}";
		 	break;
	 	case "Completed":
	 		title = "${tr.FollowUp_Completed}";
	 		break;
	 	 		
	 }
	 //myo <--
	//Bug- Metadata JMS -- 2017-01-13_14-19-01
	 var correspondenceType = obj.CORRESPONDENCE_TYPE;
	//Bug- Metadata JMS -- 2017-01-13_14-19-01
	 
	 //Bug 2017-01-11_15-55-56 -- JMS
	 if("58" == statusID)
	 {
		 ViewMode = 'True';
	 }
	 else
	 {
		 
		 ViewMode = 'False';
	 }
	 //Bug 2017-01-11_15-55-56 -- JMS
	 
	 if(dkey !=null && dkey!=undefined && dkey != '')
		{
		    var url = showPage +'Templates/FollowupForm.html&UseFM=yes&FollowupId=' +dkey+"&ViewMode="+ViewMode+"&correspondenceType="+correspondenceType+"&folderId="+folderId;
		    window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false);
	    }
	    else
	    {
	    	window.top.Alert("${tr.SelectOnly1Record}");
	    }
}

/**
 * JMS 
 * Bug: 2017-01-19_1739 
 */
function VisualTrack() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {	
        var data = table.rows('.selected').data()[0];
        var url = showPage +"Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + data.FOLDER_ID;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

