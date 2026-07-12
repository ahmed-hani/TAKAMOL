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



if(mode=="Inbox" || mode=="Sent"){
	if(mode=="Sent" && hideBtnRecall){
		inserttlb("${tr.Recall}","","recall-icon","","Recall();","");
	}

	if(mode!="Sent"){
		
		if(!hideBtnClose)
			inserttlb("${tr.Complete}","","complete-icon","","Complete();","");
		insertdropdowntlb("${tr.OtherOptions}","otheropt","moreopt-icon","","","");
		inserttlb("${tr.CreateInt}","","","otheropt","CreateInternal();","");
		if(!hideBtnCreateOut){
			insertdropdowntlb("${tr.CreateOut}","outgoingcreate","outgoing-icon","otheropt","","");
				inserttlb("${tr.ByTemplate}","","createfollowup-icon","outgoingcreate","CreateOutgoingByTemplate();","");
				inserttlb("${tr.ByFile}","","createfollowup-icon","outgoingcreate","CreateOutgoingByFile();","");
		}
		if(!hideBtnFollowUp)
			inserttlb("${tr.CreateFollowup}","","createfollowup-icon","otheropt","CreateFollowup();","");
		if(!hideBtnArchive)
			inserttlb("${tr.CompleteAndArch}","","completeArchive-icon","otheropt","CompleteAndArchive();","");
		inserttlb("${tr.Note}","","note-icon","otheropt","MultiNote();","");
		if(!hideBtnNewTransfer)
			inserttlb("${tr.Transfer}","","transfer-icon","otheropt","MultiTransfer();","");
	}
	
	
	
	if(!hidebtnMail)
		inserttlb("${tr.DispatchLetter}","","dispatch-icon","","DispatchLetter();","");
	if(!hidebtnTracker)
		inserttlb("${tr.VisualTracking}","","tracking-icon","","VisualTrack();","");
	if(mode!="Sent"){
		inserttlb("${tr.DismissCopy}","","dismiss-icon","","DissmissCopy();","");
		if(!hideBtnUnlock)
			inserttlb("${tr.LockUnlock}","","lockunlock-icon","","","");
	}
	
	if(!hideBtnFilter){
		insertdropdowntlb("${tr.StatusFilter}","statusfilter","search-icon","","","");
			inserttlb("${tr.ShowOverdue}","","overdue-icon","statusfilter","FilterCorrespondence(\"Overdue\");disableFilters(this);","");
			inserttlb("${tr.ShowCced}","","cced-icon","statusfilter","FilterCorrespondence(\"CC\");disableFilters(this);","");
			inserttlb("${tr.ShowNew}","","new-icon","statusfilter","FilterCorrespondence(\"New\");disableFilters(this);","");
			inserttlb("${tr.ShowRead}","","read-icon","statusfilter","FilterCorrespondence(\"Read\");disableFilters(this);","");
			inserttlb("${tr.ShowAll}","","all-icon","statusfilter","FilterCorrespondence(\"All\");disableFilters(this);","ActiveFilter");
			disableFilters(null);
	}
}else if(mode=="Created" && !hideBtnDelete){
	inserttlb("${tr.Delete}","","delete-icon","","deleteDraft();","");
	
}
function setExtraActions(){
	window.frames["idents"].createRS("RS1");
	RS=window.frames["idents"].getRecordSet();
	length=RS.getCount();
	for(var i = 1; i<=length;i++){
		record=RS.getRecord(i);
		var params=getparams(record);
		var actIcons="";
		actIcons+="<a style='display:inline-block;position:relative;' onclick='OpenCTSDocument("+params+");'><i class='icon' style='background-image:url(apps/ctsc/images/Resources/OpenTransfer.svg);background-size:100%;'></i></a>";
		if(mode=="Inbox" || mode=="Sent"){
			if(record.getField("IS_NEW",true).initialValue=="1"){
				
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/images/Resources/NewDocument.svg);background-size:100%;'></i></a>";
			}else{
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/images/Resources/New.svg);background-size:100%;'></i></a>";
			}
			var today = new Date();
			var date = record.getField("DUEDATE",true).initialValue.split("/");
			var duedate = Date.parse(date[1]+"/"+date[0]+"/"+date[2]);
			if(today>duedate){
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/images/Resources/Overdue.svg);background-size:100%;'></i></a>";
			}
			if(record.getField("TRANSFER_TYPE",true).initialValue=="CC"){
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/images/Resources/Cced.svg);background-size:100%;'></i></a>";
			}
		}
		window.frames["idents"].document.getElementById(i+"_actions").innerHTML=actIcons;
//		OpenDocument(documentId, transferId, statusId, categoryId, data.BaseDocument.DocumentCategory.Name, transferReceivedByUser, data.IsLocked, data.TransferredToContact, data.Purpose.Value, isRead, transferType);
	}
}

function getparams(record){
	var params="";
	var tTo=record.getField("TRANSFER_TO",true).initialValue==""?'"",':'"'+record.getField("TRANSFER_TO",true).initialValue+'",';	
	var transferTo='"'+record.getField("TRANSFER_TO",true).initialValue==""?'"false",':'"true",';
	var isNew=record.getField("IS_NEW",true).initialValue=="1"?'"false",':'"true",';
	var folderId ='"'+record.getField("FOLDER_ID",true).initialValue+'",';
	var transferId='"'+record.getField("TRANSFER_ID",true).initialValue+'",';
	var transferStatus='"'+ record.getField("TRANSFER_STATUS",true).initialValue+'",';
	var type ='"'+ record.getField("TYPE",true).initialValue+'",';
	var purpose =record.getField("TRANSFER_PURPOSE",true).initialValue==""?'"",':'"'+record.getField("TRANSFER_PURPOSE",true).initialValue+'",';
	var transferType ='"'+ record.getField("TRANSFER_TYPE",true).initialValue+'"';
	var typeTranslation = '\"${tr.'+record.getField("TYPE",true).initialValue+'}\",';
	params=folderId+transferId+transferStatus +type+ typeTranslation+ tTo+ '"false",'+ transferTo+ purpose+ isNew+ transferType;
	return params;
}

function deleteDraft(){
	RS = window.frames["idents"].getRecordSet();
	record = RS.getSelectedRecords();
	var keys=[];
	for(var i = 0; i<record.length;i++){
		keys.push(record[i].getCleanKey());
	}
	if(keys.length>0){
		var data = JSON.stringify({documentIds:keys});
		var url="CTSC?C=DeleteMultipleCorrespondences";
		CallWebMethod(url, data, function (data) {
	        window.top.RefreshTree();
	        reloadGrid();
	    }, function (error) {
	    },false);
	}
}

function FilterCorrespondence(vmode){
	var where=$("#Where").attr("value");
	switch(vmode){
		case "Overdue":{
			where+=" and (DUEDATE < sysdate)";
			url=$("#idents").attr("src");
			url=url.replace(window.frames["idents"].getRecordSet().getWhere(), where);
			$("#idents").attr("src",url);
			break;
		}
		case "CC":{
			where+=" and (TRANSFER_TYPE='CC')";
			url=$("#idents").attr("src");
			url=url.replace(window.frames["idents"].getRecordSet().getWhere(), where);
			$("#idents").attr("src",url);
			break;
		}
		case "Read":{
			where+=" and (IS_NEW='0')";
			url=$("#idents").attr("src");
			url=url.replace(window.frames["idents"].getRecordSet().getWhere(), where);
			$("#idents").attr("src",url);
			break;
		}
		case "New":{
			where+=" and (IS_NEW='1')";
			url=$("#idents").attr("src");
			url=url.replace(window.frames["idents"].getRecordSet().getWhere(), where);
			$("#idents").attr("src",url);
			break;
		}
		default:{
			url=$("#idents").attr("src");
			url=url.replace(window.frames["idents"].getRecordSet().getWhere(), where);
			$("#idents").attr("src",url);
			break;
		}
	}
	
}

function disableFilters(elt){
	if(elt!=null){
		$(".ActiveFilter").removeClass("ActiveFilter");
		$(elt).addClass("ActiveFilter");
		disableFilters(null);
	}
}



//MBA

function Complete() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        var data = table.rows('.selected').data()[0];
        var isValid = false;
//        var locked = data.LOCKEDBY == ""?"false":"true"
    	var locked = "false";
        if (locked == "true") 
        {
            gctId = data.LOCKEDBY_ID;
            var receiverName = data["LOCKEDNAME_"+language];
            if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) 
            {
                isValid = true;
            }
            else 
            {
            	// mfd - issue m351
                // Alert(resources_LockedBy + receiverName);
                Alert(resources_LockedBy + data.LOCKEDBY);
            }
        }
        else 
        {
            isValid = true;
        }
        if (isValid) 
        {
            var gctId = '';
            if (data.TRANSFER_TO != null && data.TRANSFER_TO != "") 
            {
                gctId = data.TRANSFER_TO;
            }
            //SAUVIPUPDATE if (data.TRANSFER_PURPOSE_ID != 29 && data.TRANSFER_TYPE != 'CC') 
            //SAUVIPUPDATE {
                var delegate = '';
                if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
                {
                    delegate = document.getElementById("DelegatedUserGtIdHidden").value;
                }
                else 
                {
                    delegate = 0;
                }
                var referenceNumber = data.REFERENCE_NUMBER;
                if (referenceNumber == null) 
                {
                    Alert('Register before complete');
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
                    var documentId = data.FOLDER_ID;
                    var transferId = data.TRANSFER_ID ;
                	
                	window.top.OpenWindow('DialogIframe', 'DialogDiv', 'ShowPage?Template=apps/SPA/templates/Templates/closeCorrespondence.html&UseFM=yes&delegate='+delegate
                			+"&token="+token+"&documentId="+documentId+"&transferId="+transferId, 800, 500, resources_CompleteConfirmation, false, false,refreshGrid);
                }


            //SAUVIPUPDATE } else {
            //SAUVIPUPDATE     Alert(resources_CcedAlert);
            //SAUVIPUPDATE }
        }
    }
    else
    {
    	var count = selectedRow.length;
    	if (selectedRow.length > 1) 
    	{
    		 var data = table.rows('.selected').data();
    	        var canComplete = true;
    	        for(var i=0 ; i<data.length ; i++)
    	        {
//    	        	var locked = data[i].LOCKEDBY == ""?"false":"true"
    	        	var locked = "false";
    	        		var currentData = data[i];
    	        	if ((locked == "true" && (currentData["LOCKEDNAME_"+language] !=$('#ContactGcIdHidden').val() && currentData["LOCKEDNAME_"+language]!=$('#DelegatedUserGtIdHidden').val())) || currentData.TRANSFER_PURPOSE_ID == 29 || currentData.TRANSFER_TYPE == 'CC' || currentData.REFERENCE_NUMBER == null) 
    	        	{
    	        		canComplete = false;
    	        	}
    	        }
    	        if (canComplete) 
    	        {
    	            window.parent.messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
    	                if (inputValue !== false) 
    	                {
    	                	for(var i=0 ; i<data.length ; i++)
    	                	{
    	                		CompeletDraftCorrespondence(inputValue, data[i],count);
    	                		count=count-1;
    	                	}
    	                }
    	            });
    	        }
    	        else{
    	        	window.parent.ShowAlert('error', resources_Warning, resources_CannotCompletePleaseCheckTheLockedCorrespondences);
    	        }
    	}
    	else
    	{
    		window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    	}
    }
}

//MBA


function CompeletDraftCorrespondence(text, data,count) 
{
	var publicCheck = "";
    var delegate;
    if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
    {
        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    }
    else
    {
        delegate = 0;
    }
    var data = {
        token: document.getElementById("TokenHidden").value,
        documentId: data.FOLDER_ID,
        note: text,
        publicCheck: publicCheck,
        transferId: data.TRANSFER_ID ,
        delegatedUserGctId: delegate
    };
    var postedData = JSON.stringify(data);
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'CompeletDraftCorrespondence',
        data: JSON.parse(postedData),
        processData: true,
    }).then(function (){
        window.parent.sweetAlert.close();
        // mfd - issue m294 ->
        if(delegate!="" && delegate!="0"){
        	window.parent.RefreshDelegationTreeByCode(delegate);
        }
        // mfd - issue m294 <-
    	window.parent.RefreshTree();
    	refreshGrid();
    });
}


function Recall() {
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        var data      = table.rows('.selected').data()[0];
//        var locked    = data.LOCKEDBY == ""?"false":"true";
        var locked    = "false";
        var isRead    = data.IS_NEW == "1"?"false":"true";
        var toContact = data.TRANSFER_TO == ""?"false":"true";
        var childCount = '0';
        
        var url = document.getElementById("ActionsUrlHidden").value + 'getchildstransfercount&transferId=' + data.TRANSFER_ID;
        $.ajax({
            type: "POST",
            async: false,
            url: url,
            success: function(retVal) 
            {
            	childCount = retVal;
            },  error: function(fail) {window.parent.ShowAlert('error', resources_Warning, fixedError);}
        });
        
        if(childCount != '0'){
            window.parent.ShowAlert('info', resources_Alert,resources_CantRecallTransfer + " " + data.REFERENCE_NUMBER  + " " + resources_transferParent);
        }
        else if ((isRead == "false" && locked =="false") || (toContact == "true" &&  isRead == "false")) 
        {
            window.parent.ShowConfirmation(resources_Recall, resources_RecallTransferConfirmation, function () {
                window.parent.Recall(data.FOLDER_ID, data.TRANSFER_ID, window.name, data.REFERENCE_NUMBER); //MBA
                refreshGrid();
                // mfd - issue m288 ->
                var delegateUserId = $.trim($("#DelegatedUserGtIdHidden").val());
                if(delegateUserId !="" && delegateUserId !="0"){
                    window.parent.RefreshDelegationTreeByCode(delegateUserId);
                }
                // mfd - issue m288 <-
            }, null);
        }
        /* myo - 147, 148
        else 
        {
            window.parent.ShowAlert('info', resources_Alert, resources_CantRecallTransfer);
        }*/
        else if(locked == "true")
        {
            window.parent.ShowAlert('info', resources_Alert,resources_CantRecallTransfer +
            		" " + data.REFERENCE_NUMBER + ". "  + resources_LockedBy + " " + data.LOCKEDBY  );
        }
		else if(isRead = "true")
        {
        	window.parent.ShowAlert('info',  resources_Alert,resources_CantRecallTransfer
        			+ " " + data.REFERENCE_NUMBER + ". " + resources_ItIsRead );
        }
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function checkIfLockedByLoginUser()
{
	var selectedRow = table.rows('.selected').data();
	var data = selectedRow[0];
	return (data.LOCKEDBY  != null && data.LOCKEDBY  != "" && data.LOCKEDBY != "${se.usercode}") ? true:false;	
}

function CreateOutgoingByTemplate() 
{
	var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) 
	 {
		 // mfd - issue m212 ->
		 /*var delegate;
		 var checkIfLocked = checkIfLockedByLoginUser();
			if(checkIfLocked)
			{
				window.parent.ShowAlert('error', resources_Warning, "${tr.TransferLockedByUser}: " +selectedRow[0].LOCKEDBY);
				return;
			}
		    if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
		    {
		        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
		    }
		    else
		    {
		        delegate = 0;
		    }
		 var data = selectedRow[0];*/
		 var delegate;
         var data = selectedRow[0];
         var checkIfLocked = checkIfLockedByLoginUser();
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
        {
            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
        }
        else
        {
            delegate = 0;
        }
        if(checkIfLocked)
        {
            if(data.LOCKEDBY != delegate){
                window.parent.ShowAlert('error', resources_Warning, "${tr.TransferLockedByUser}: " +selectedRow[0].LOCKEDBY);
                return;
            }
        }
        // mfd - issue m212 <-
		 
		//SAUVIPUPDATE  if(data.TRANSFER_TYPE == "CC")
		//SAUVIPUPDATE  {
		//SAUVIPUPDATE 	 Alert(resource_CcCrAlert);
		//SAUVIPUPDATE 	 return;
		 //SAUVIPUPDATE }
		 
		  /*if (data.LOCKEDBY != "${se.usercode}") 
          {
		 	var receiverName = data["LOCKEDNAME_"+language];
            Alert(resources_LockedBy + receiverName);
              return;
          }*/
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 var type = data.TYPE;
		 //JMS 2017-01-05_15-38-55
		 var frameId = this.frames.name;
		 var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&FolderView=CSFOLDER_OUT&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + "${tr.NewIncommingCorrespondence}" + "&NodeRootText=Outgoing&DocumentId=" + data.FOLDER_ID+ "&TransferId=" + data.TRANSFER_ID + "&fromWhere="+type+"&delegatedUserGctId=" + delegate+"&frameId="+frameId;
//		 sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(data.BaseDocument));
		 window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height,"${tr.NewOutgoingCorrespondence}", false, false);
	 } 
	 else 
	 {
		 window.top.Alert(resources_SelectOnlyOneRow);
     }
}


function CreateOutgoingByFile() 
{
	var canCreateOutgoing = "${se.cts_user_create_outgoing}";
	if(canCreateOutgoing != '' && canCreateOutgoing != 'false' && canCreateOutgoing != 'null')
	{
		var selectedRow = table.rows('.selected').data();
		
		if (selectedRow.length == 1) 
		{	 
			// mfd - issue m212 ->
			/*var delegate;
	 var checkIfLocked = checkIfLockedByLoginUser();
		if(checkIfLocked)
		{
			window.parent.ShowAlert('error', resources_Warning, "${tr.TransferLockedByUser}: " +selectedRow[0].LOCKEDBY);
			return;
		}
	    if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
	    {
	        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
	    }
	    else
	    {
	        delegate = 0;
	    }
		 var data = selectedRow[0];*/
			var delegate;
			var data = selectedRow[0];
			var checkIfLocked = checkIfLockedByLoginUser();
			if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
			{
				delegate = document.getElementById("DelegatedUserGtIdHidden").value;
			}
			else
			{
				delegate = 0;
			}
			if(checkIfLocked)
			{
				if(data.LOCKEDBY != delegate){
					window.parent.ShowAlert('error', resources_Warning, "${tr.TransferLockedByUser}: " +selectedRow[0].LOCKEDBY);
					return;
				}
			}
			// mfd - issue m212 <-
			//SAUVIPUPDATE if(data.TRANSFER_TYPE == "CC")
			//SAUVIPUPDATE {
			//SAUVIPUPDATE	 Alert(resource_CcCrAlert);
			//SAUVIPUPDATE	 return;
			//SAUVIPUPDATE }
			
			/*if (data.LOCKEDBY != "${se.usercode}") 
          {
				var receiverName = data["LOCKEDNAME_"+language];
	            Alert(resources_LockedBy + receiverName);
              return;
          }*/
			// mfd - issue m168 ->
			sessionStorage.archiveConfirm="false";
			window.parent.ShowConfirmation(resources_Recall, resources_ArchiveIncomingCorrespondece, function () {
				sessionStorage.archiveConfirm="true";
			}, null);
			// mfd - issue m168 <-
			var width = $(window.parent).width();
			var height = $(window.parent).height();
			var nodeId = document.getElementById("NodeIdHidden").value;
			var type = data.TYPE;
			var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentId=" +data.FOLDER_ID+ "&TransferId=" +data.TRANSFER_ID + "&fromWhere="+type+"&DocumentIdTask=fromInbox&nodeId="+nodeId+"&delegatedUserGctId=" + delegate;
			window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, "${tr.NewOutgoingCorrespondence}", false, false);
		} 
		else 
		{
			window.top.Alert(resources_SelectOnlyOneRow);
		}
	}
	else
	{
		window.top.Alert(resources_createOutgoingRights);
	}
}





function CreateInternal()
{
	var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) 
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
		 var data = selectedRow[0];
		 if(data.TRANSFER_TYPE == "CC")
		 {
			 Alert(resource_CcCrAlert);
			 return;
		 }
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Internal&FolderView=CSFOLDER_INT&TemplateFolderEntryName=InternalTemplatesPath&HeaderText=" + "${tr.NewInternalCorrespondence}" + "&NodeRootText=Internal&DocumentId=" + data.FOLDER_ID + "&TransferId=" + data.TRANSFER_ID + "&fromIncoming=1&delegatedUserGctId=" + delegate;
		 window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, "${tr.NewIndernalCorrespondence}", false, false);
	 }
	 else 
	 {
		 window.top.Alert(resources_SelectOnlyOneRow);
     }
}



function CreateFollowup() 
{
	 var selectedRow = table.rows('.selected').data();
	//bea - issue m261
    //if (selectedRow.length == 1)
    if (selectedRow.length > 0) 
    {	
    	var delegate;
    	//bea - issue m261 ->
		var folderIds = "";
		var transferIds = "";
		//bea - issue m261 <-
	    if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
	    {
	        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
	    }
	    else
	    {
	        delegate = 0;
	    }
	    //bea - issue m261 ->
	    //var data =selectedRow[0];
		for( var i = 0; i<selectedRow.length; i++)
		{
			var data =selectedRow[i];
			if(i != 0)
			{
				folderIds += ",";
				transferIds += ",";
			}			
			folderIds += data.FOLDER_ID;
			transferIds += data.TRANSFER_ID;
		}
		//bea - issue m261 <-
	    
	    //aaa - issue m150 ->
	    //SAUVIPUPDATE if(data.TRANSFER_TYPE!= "CC"){
	    	//aaa - issue m150 <-
	    	
		    //Bug 66 -- the following fields should be automatically filled from the Correspondence and the --[JMS]
		    var subject = "";//data.LABEL;
		    var priority = "";//data.PRIORITY_ID;
		    var privacy = "";//data.PRIVACY_ID;	
		    //Bug 66
		    
		    //Bug- Metadata JMS -- 2017-01-13_14-19-01
		    var correspondenceType = data.TYPE;
		   //Bug- Metadata JMS -- 2017-01-13_14-19-01
		    
		    //bea - issue m261 ->
		    //var url = showPage +'Templates/FollowupForm.html&UseFM=yes&documents=' + data.FOLDER_ID+'&transferId=' + data.TRANSFER_ID+'&delegatedUserGctId=' + delegate+"&subject="+subject+"&priority="+priority+"&privacy="+privacy+"&correspondenceType="+correspondenceType;
			var url = showPage +'Templates/FollowupForm.html&UseFM=yes&documents=' +folderIds +'&transferId=' +transferIds +'&delegatedUserGctId=' + delegate+"&subject="+subject+"&priority="+priority+"&privacy="+privacy+"&correspondenceType="+correspondenceType;
			//bea - issue m261 <-
			
		    window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), "${tr.createFollowup}", false, false);
		 
		 //aaa - issue m150 ->
	    //SAUVIPUPDATE } else {
        //SAUVIPUPDATE      Alert(resources_CCAlertCreateFollowup);
        //SAUVIPUPDATE }
	  //aaa - issue m150 <-
    }
    else
    {
    	window.top.Alert(resources_SelectOnlyOneRow);
    }
}

function CompleteAndArchive() 
{
	 var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
            var data = selectedRow[0]
            //SAUVIPUPDATE if (data.TRANSFER_PURPOSE!= "29" && data.TRANSFER_TYPE!= "CC") 
            //SAUVIPUPDATE {
                var isValid = false;
                if (data.LOCKEDBY != "" && data.LOCKEDBY != null) 
                {
                    var receiverName = '';
                        gctId = data.LOCKEDBY;
//                        receiverName = data.TransferReceivedByUser.FullName;
                        if (gctId == "${se.usercode}" || gctId == $('#DelegatedUserGtIdHidden').val()) 
                        {
                            isValid = true;
                        }
                        else {
                        	window.top.Alert("${tr.ResourceLockedBy} "+gctId);
                            return;
                        }
                        
                } 
                else 
                {
                    isValid = true;
                }
                if (isValid) 
                {
                    var url = showPage + "Templates/ArchiveToDMSPage.html&UseFM=yes&DocumentId=" + data.FOLDER_ID+ "&DocumentCategoryId=" + data.TYPE + "&TransferId=" + data.TRANSFER_ID;
                    window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 600, "${tr.CompleteArchive}", false, false,refreshGrid);
                }
            //SAUVIPUPDATE } 
            //SAUVIPUPDATE else 
            //SAUVIPUPDATE {
            //SAUVIPUPDATE 	window.top.Alert(resource_CcCrAlert);
            //SAUVIPUPDATE }
    }
    else
    {
    	window.top.Alert(resources_SelectOnlyOneRow);
    }
}




function ExportCorrepondenceToPdf() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        window.open(encodeURI(showPage + "Templates/PreviewFile.html&FilePath=&DocumentId=" + selectedRow.data()[0].FOLDER_ID + "&DocumentCategoryId=" + selectedRow.data()[0].TYPE), "_blank");
    }
    else
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}


function MultiNote() 
{
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 0) 
    {
    	window.top.Alert(resources_SelectOnlyOneRow);
    }
    else 
    {
        var delegate = '';
        var transferIds = [];
        var documentIds = [];
        var categoryIds = [];
        var statusIds = [];
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') 
        {
            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
        }
        else
        {
            delegate = 0;
        }
        for (var i = 0; i<selectedRow.length; i++) {
//            if (typeof selectedRow[i] != 'object')
//                break;
            var data = selectedRow[i];
            //Alert(resource_CcCrAlert);
            var isValid = true;
//            if (data.LOCKEDBY  != "" && data.LOCKEDBY  != null) 
//            {
//                var receiverName = '';
//                    gctId = data.LOCKEDBY;
////                    receiverName = data.TransferReceivedByUser.FullName;
//                    if (gctId =="${se.usercode}" || gctId == $('#DelegatedUserGtIdHidden').val()) 
//                    {
//                        isValid = true;
//                    }
//                    else 
//                    {
//                    	window.top.Alert("${tr.ResourceLockedBy} "+gctId);
//                        return;
//                    }
//            }
//            else 
//            {
//                isValid = true;
//            }
            
            if (isValid) 
            {
                var gctId = '';
                if (data.LOCKEDBY  != null && data.LOCKEDBY  != "") {
                	//// myo - m87
                    //gctId = data.getField("LOCKEDBY",true).initialValue;
                	gctId = data.LOCKEDBY
                }
                //SAUVIPUPDATE if (data.TRANSFER_PURPOSE != "29" && data.TRANSFER_TYPE != "CC") 
                //SAUVIPUPDATE {
//                    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
//                        delegate = document.getElementById("DelegatedUserGtIdHidden").value;											MUST ADD DELEGATED USER
//                        delegate = $('#DelegatedUserGtIdHidden').val()
//                    }
                    transferIds.push(data.TRANSFER_ID);
                    var documentId = data.FOLDER_ID;
                    documentIds.push(documentId);
                    statusIds.push(data.TRANSFER_STATUS)
                    var categoryId = data.TYPE;
                    categoryIds.push(categoryId);
                //SAUVIPUPDATE }
                //SAUVIPUPDATE else 
                //SAUVIPUPDATE {
                //SAUVIPUPDATE 	window.top.Alert(resource_CcCrAlert);;
                //SAUVIPUPDATE     return;
                //SAUVIPUPDATE }
            }

        }
        var url = showPage + 'Templates/NotesForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&CategoryIds=' + categoryIds + "&delegationGctId=" + delegate + "&isMulti=1";
        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, "${tr.Notes}", false, false);
    }
}




function MultiTransfer() 
{
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 0) 
    {
    	window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
    else 
    {
        var delegate     = "";
        var delegateDept = "";
        var transferIds  = [];
        var documentIds  = [];
        var categoryIds  = [];
        var statusIds    = [];
        for (var i = 0; i<selectedRow.length; i++) 
        {
//            if (typeof selectedRow[i] != 'object')
//                break;
            var data = selectedRow[i];
            // skl - issue m328 ->
            var documentId = data.FOLDER_ID;
            var checkedOut = isCheckedOut(documentId);
            if(checkedOut == "1"){
                //Alert(resource_cantTransferCorrespondanceBczCheckOut+" - "+ data.REFERENCE_NUMBER);
                Alert(resource_cantTransferCorrespondanceBczCheckOut);
                return;
            }
            else
            {
            // skl - issue m328 <-
            var isValid = true;
            
//            if (data.LOCKEDBY  != ""  && data.LOCKEDBY !=null) 
//            {
//                var receiverName = '';
//                    gctId = data.LOCKEDBY ;
////                    receiverName = data.TransferReceivedByUser.FullName;
//                    if (gctId == "${se.usercode}" || gctId == $('#DelegatedUserGtIdHidden').val()) 
//                    {
//                        isValid = true;
//                    }
//                    else 
//                    {
//                     	if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
//                     	{
//                     		receiverName = data.LOCKEDNAME_AR;
//                     	}
//                     	else 
//                     	{
//                     		receiverName = data.LOCKEDNAME_EN;
//                     	}
//                    	// mfd - issue m351
//                        // Alert(resources_LockedBy + receiverName);
//                        Alert(resources_LockedBy + data.LOCKEDBY);
//                        return;
//                    }
//            } 
//            else 
//            {
//                isValid = true;
//            }
            if (isValid)
            {
                var gctId = '';
                if (data.LOCKEDBY != null && data.LOCKEDBY != "" ) 
                {
                    gctId =data.LOCKEDBY ;
                }
                
                
                if($('#DelegatedUserGtIdHidden').val() != "")
            	{
                	delegate     = $('#DelegatedUserGtIdHidden').val();
                	delegateDept = $('#DelegatedDeptIdHidden').val();
            	}
                
                
                // SAUVIPUPDATE if (data.TRANSFER_PURPOSE != "29" && data.TRANSFER_TYPE != "CC") 
                // SAUVIPUPDATE {
                    transferIds.push(data.TRANSFER_ID);
                    var documentId = data.FOLDER_ID;
                    documentIds.push(documentId);
                    statusIds.push(data.TRANSFER_STATUS);
                    var categoryId =data.TYPE;
                    categoryIds.push(categoryId);
                    //console.log(delegate);
                // SAUVIPUPDATE } 
                // SAUVIPUPDATE else 
                // SAUVIPUPDATE {
                // SAUVIPUPDATE 	window.top.Alert(resource_CcCrAlert);
                // SAUVIPUPDATE     return;
                // SAUVIPUPDATE }
            }
            }//skl - issue m328
        }
        var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&DocumentCategoryId=' + categoryIds[0] + "&delegationGctId=" + delegate+"&delegationDeptId="+delegateDept;
        window.top.OpenWindowWithMaximize('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGrid);
        

// $("#btnHelp").hover(function () {
//         $(this).addClass('ui-state-hover');
//     }, function () {
//         $(this).removeClass('ui-state-hover');
//     }).click(function (e) {
//       // your click code here
//       alert('Help');
//       return false; // to avoid submit if any form
//     });
    }
}


function refreshGrid()
{
    window.top.RefreshTree();
    window.top.RefreshCalendar();
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
}


function DispatchLetter() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        var data = table.rows('.selected').data()[0];
        //SAUVIPUPDATE if(data.TRANSFER_TYPE == "CC")
		//SAUVIPUPDATE  {
		//SAUVIPUPDATE 	 Alert(resource_CcCrAlert);
		//SAUVIPUPDATE 	 return;
		//SAUVIPUPDATE }
		 
        
        var url = showPage +"Templates/DispatchLetter.html&UseFM=yes&TransferId="+data.TRANSFER_ID+"&DocumentId=" + data.FOLDER_ID + '&Subject=' + data.LABEL;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 560, resources_DispatchLetter, false, false);
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function AddToFixTransfer()
{
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        window.parent.messagePrompt(resources_Alert, resources_AddToFixTransfer, "", function (inputValue) {
            if (inputValue !== false) 
            {
            	var data = selectedRow[0];
		    	var url = document.getElementById("ActionsUrlHidden").value + 'fixunfixtransfer&transferId=' + data.TRANSFER_ID+"&cmntValue="+inputValue;
		        $.ajax({
		            type: "POST",
		            async: false,
		            url: url,
		            success: function(retVal) 
		            {
		            	if(retVal == '1') {Alert(unfixedTransfer);/*window.parent.ShowAlert('info', resources_Warning, unfixedTransfer);*/}
		            	else {Alert(fixedTransfer);/*window.parent.ShowAlert('info', resources_Warning, fixedTransfer);*/}
		            },  error: function(fail) {window.parent.ShowAlert('error', resources_Warning, fixedError);}
		        });
            }
        });
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function AddKeyWord(){
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
    	var data = selectedRow[0];
    	window.parent.OpenWindow('DialogIframe','DialogDiv',"GetRecords?UseFM=yes&Template=apps/SPA/templates/Templates/AddKeyWord.html&transferId="+data.TRANSFER_ID 
    			, 500, 400, "${tr.AddKeyWord}", false, false,refreshGrid);
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}


function DissmissCopy() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        var data = table.rows('.selected').data()[0];
            isValid = true;
        if (isValid) 
        {
            if (data.TRANSFER_PURPOSE == CCedPurpose || data.TRANSFER_TYPE == "CC") 
            {
            	 window.parent.ShowConfirmation(resources_DismissLetter, resources_DismissTransferConfirmation, function () {
                     window.parent.DissmissCopy(data.TRANSFER_ID, window.name, data.FOLDER_ID);
                 });
            	 
            	 refreshGrid();
            } 
            else 
            {
            	Alert(resources_CantDismissTransfer);
            }
        }
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function DismissSent() 
{ 
    var selectedRows = table.rows('.selected').data();
    
    if (selectedRows.length > 0) 
    { 
		var dismissSentList = [];
		var referenceNumberList = [];
		
	    for (var i = 0; i < selectedRows.length; i++) 
	    {
	    	dismissSentList.push({ documentId:selectedRows[i].FOLDER_ID , transferId: selectedRows[i].TRANSFER_ID });
	        referenceNumberList.push(selectedRows[i].REFERENCE_NUMBER);
	    }
    		window.parent.ShowConfirmation(resources_DismissLetter, "${tr.DismissSentConfirmation}: " + referenceNumberList, function () {
    			

    		    
    		    dismissSentList = '{"dismissSentList":'+JSON.stringify(dismissSentList)+'}';
    		    
    		    
    		    var formData = {"token":$("#TokenHidden").val(),
    						"dismissSentList":dismissSentList};
    			
    			$.ajax({
    	            url: document.getElementById("ActionsUrlHidden").value + 'dismisssent',
    	            data:formData,
    	            cache: false,
    	            type:"POST",
    	            success:function(data)
    	            {
    		            window.top.RefreshTree();
    		            refreshGrid();
    	            }
    				}).fail(function (xhr) {
    	            Alert(resources_CallFailed);
    	        });
    			}, null, true);
    	}
        
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}




// myo -m228
function LockUnlock() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
      var data = selectedRow[0];
      var transferredToContact = data.TRANSFER_TO == ""?"false":"true" ;
      var locked               = data.LOCKEDBY    == ""?"false":"true" ;
     //skl - issue m338 ->
      var documentId = data.FOLDER_ID;
      var checkedOut = isCheckedOut(documentId);
      if(locked && (checkedOut == "1"))
      {
          Alert(resource_cantUnlockCorrespondanceBczCheckOut);
      }
      else
      {
      // skl- issue m338 <-
      if (data.TRANSFER_PURPOSE != 29 && data.TRANSFER_TYPE != 'CC') 
      {
        if (transferredToContact == "false") 
        {
            if (locked == 'true') 
            {
                var gctId = '';
                var receiverName = '';
               /* if (data.TransferReceivedByUser != null) 
                {
                    gctId = data.TransferReceivedByUser.GctId;
                    if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
                    {
                        receiverName = data.TransferReceivedByUser.FullNameAr;
                    }
                    else 
                    {
                        receiverName = data.TransferReceivedByUser.FullName;
                    }
                }*/
                if (data.LOCKEDBY_ID != null) 
                {
                	gctId = data.LOCKEDBY_ID;
                	if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
                	{
                		receiverName = data.LOCKEDNAME_AR;
                	}
                	else 
                	{
                		receiverName = data.LOCKEDNAME_EN;
                	}
                }
                if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val() || data.LOCKEDBY == $('#DelegatedUserGtIdHidden').val()) 
                {
                          window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function () { window.parent.Lock(data.TRANSFER_ID, false, data.LOCKEDBY, window.name, $('#DelegatedUserGtIdHidden').val(), data.FOLDER_ID); refreshGrid();}, null);
       		    }
                else 
                {
                	// mfd - issue m351
                    // Alert(resources_LockedBy + receiverName);
                    Alert(resources_LockedBy + data.LOCKEDBY);
                }
            }
            else 
            {
                    window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                        window.parent.Lock(data.TRANSFER_ID, true, data.LOCKEDBY, window.name, $('#DelegatedUserGtIdHidden').val(), data.FOLDER_ID);
                        refreshGrid();
                    }, null);
            }
         }
         else
         {
             Alert(resources_TransferSentDirectly);
         }
        }
       else 
       {
          Alert(resources_CantLockCCedTransfer);
       }
     }// skl- issue m338 
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function VisualTrack() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {	
        var data = table.rows('.selected').data()[0];
        var url = showPage +"Templates/TransferVisualTracking.html&UseFM=yes&DocumentId=" + (data.DKEY==undefined?data.FOLDER_ID:data.DKEY) + "&transferId=" + data.TRANSFER_ID;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false,refreshGrid);
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function VisualTrackTbl() 
{
	transferWithMultiTransferIds();
	return;
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length == 1) 
	{	
		var data = table.rows('.selected').data()[0];
		var url = "GetRecords?UseFM=yes&Template=apps/SPA/templates/Templates/transferTrackingTable.htm&DocumentId=" + (data.DKEY==undefined?data.FOLDER_ID:data.DKEY);
		window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
	}
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}
}


/**
 * JMS
 * @param text
 * @param data
 * @param count
 */
function reactivateCorrespondence() 
{
	
	var selectedRows = table.rows('.selected').data();
	
	if (selectedRows.length > 0) 
	{
		window.parent.ShowConfirmation(resources_reactivateCorrespondence, resources_reactivateCorrespondenceConfirmation, function () {
			
			var reactivateGridList = [];
			
		    for (var i = 0; i < selectedRows.length; i++) 
		    {
		    	reactivateGridList.push({ documentId:selectedRows[i].FOLDER_ID , transferId: selectedRows[i].TRANSFER_ID });
		    }
		    
		    reactivateGridList = '{"reactivateGridList":'+JSON.stringify(reactivateGridList)+'}';
		    
		    
		    var formData = {"token":$("#TokenHidden").val(),
						"reactivateGridList":reactivateGridList};
			
			$.ajax({
	            url: document.getElementById("ActionsUrlHidden").value + 'reactivatecorrespondence',//&token=' + document.getElementById("TokenHidden").value+'&type=' + data.TYPE + '&gctId=' + data.GCTID,
	            data:formData,
	            cache: false,
	            type:"POST",
	            success:function(data)
	            {
	            	Alert(resources_reactivatedSuccessfully);
		            window.top.RefreshTree();
		            refreshGrid();
	            }
				}).fail(function (xhr) {
	            Alert(resources_CallFailed);
	        });
			}, null, true);
	}
	else
	{
		Alert(resources_NoRowsSelected);
	}
}

/**
 * Common Method to open a report
 */
function genericDataTable_showReport()
{
    window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  
  	  var paramNames="folderCode,link";
      var paramValues=100+","+"C:/Users/User/Desktop/CTS_520/CTS_520/T520_CTS/images/Glasses-bottom-right.png";
      var url = "CTSC?C=showreport&UseFM=yes&output="+inputValue+"&SignatureInfo=false&UserInfo=false&ImagePath=false&code=asd"+($("#LanguageHidden").val().toLowerCase()=="ar"?"AR":"")+"&paramNames="+paramNames+"&paramValues="+paramValues;
      window.open(url);
    });
	
}


//function RecieptNote()
//{
//	var selectedRow = table.rows('.selected').data();
//    if (selectedRow.length == 1) 
//    {
//        var data = table.rows('.selected').data()[0];
//        window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  
//      	  var paramNames="folderCode,link";
//          var paramValues=data.FODLER_ID+","+"C:/Users/User/Desktop/CTS_520/CTS_520/T520_CTS/images/Glasses-bottom-right.png";
//          var url = "CTSC?C=showreport&UseFM=yes&output="+inputValue+"&SignatureInfo=false&UserInfo=false&ImagePath=false&code=asd"+($("#LanguageHidden").val().toLowerCase()=="ar"?"AR":"")+"&paramNames="+paramNames+"&paramValues="+paramValues;
//          window.open(url);
//        });
//    }
//    else 
//    {
//        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
//    }
//}

function statementReceipt()
{
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].FOLDER_ID;
		var inputValue = "Pdf";
//		window.parent.selectPrompt("resources_ChooseFileFormat",
//						"",
//						function(inputValue) {
							var paramNames = "folderCode,link";
							var paramValues = folderId+ ","+link;
							var url = "CTSC?C=showreport&UseFM=yes&output="
									+ inputValue
									+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=statementreceipt&paramNames="
									+ paramNames + "&paramValues="
									+ paramValues;
							window.open(url);
//						});

	} 
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}

}

function RecieptNote()
{
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
//	link = "D:\\Workspaces-TFS\\SAU-Workspace\\T510_01";
//	if (selectedRows.length > 0) {
	if (selectedRows.length == 1) {
		var transferId = '';
		for (var i = 0; i < selectedRows.length; i++) {
			if (transferId != '') {
				// This will be replaced by "," in server side. Workarround for a current bug
				transferId += "~~";
			}
			transferId += selectedRows[i].TRANSFER_ID;
		}
//		window.parent.selectPrompt("resources_ChooseFileFormat",
//				"",
//				function(inputValue) {
		    var inputValue = "Pdf";
			var paramNames = "transferIds,username,link";
			var paramValues = transferId+ ","+ document.getElementById("ContactNameHidden").value+","+link;
			var url = "CTSC?C=showreport&UseFM=yes&output="
				+ inputValue
				+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=receiptnote&paramNames="
				+ paramNames + "&paramValues="
				+ paramValues;
			window.open(url);
//		});
		
	} 
	
	else {
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}
	
}

function inserttlb(span,id,iconCls,parent,fct,liCls){
	if(parent=="" || parent==null){
		$("#tlblist").prepend("<li class='"+liCls+"' onclick='"+fct+"'><a><i style='background-size:100%;' class='icon "+iconCls+"'></i>"+span+"</a></li>");
	}else{
		$("#"+parent+"_list").prepend("<li class='"+liCls+"' onclick='"+fct+"'><a><i style='background-size:100%;' class='icon "+iconCls+"'></i>"+span+"</a></li>");
	}
}

function insertdropdowntlb(span,id,iconCls,parent,fct,liCls){
	if(parent=="" || parent==null){
		$("#tlblist").prepend("<li class='has-children "+liCls+"' id='"+id+"' onclick='showSubmenu(this)'><a><i style='background-size:100%;' class='icon "+iconCls+"'></i>"+span+"<i class='hasChildrenIcon'></i></a><ul id='"+id+"_list'></ul></li>");
	}else{
		$("#"+parent+"_list").prepend("<li class='has-children isChild "+liCls+"' id='"+id+"' onmouseenter='showSubsubmenu(this)'><a><i style='background-size:100%;' class='icon "+iconCls+"'></i>"+span+"</a><i class='hasChildrenIcon'></i><ul id='"+id+"_list'></ul></li>");
	}
}
//skl- issue m338 ->
function isCheckedOut(documentId){
	var checkResult = "";
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'IsCheckedOut&documentId=' + documentId,
		cache: false,
		type:"GET",
		async: false,
		success:function(data){
			if(data.isLocked==true){
				checkResult = "1";
			}else {
				checkResult = "0";
			}
		}
	}).fail(function (xhr) {
		Alert(resources_CallFailed);
	});
	return checkResult;
}
// skl- issue m338 <-

function printBarCode()
{
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
    	var data = table.rows('.selected').data()[0];
    	window.parent.printBarCode(data.TRANSFER_ID);
    }
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

var transferClicked = "";
var cancelTransfer = 0;

function convertToInternal() {
	var selectedRows = table.rows('.selected').data();
	var alertMessage = resources_TransferConfirmation;
	if(mode == 'Created')
		alertMessage = resources_DraftToIntConfirmation
	
    if (selectedRows.length == 1) 
    {
	    window.parent.ShowConfirmation(resources_ViewMode, alertMessage, function () {
	        sessionStorage.setItem('isDraftSave', false);
	        var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName=ifr_111&DocumentIds=' + selectedRows[0].FOLDER_ID
	        + '&TransferIds=' + selectedRows[0].TRANSFER_ID + '&StatusIds=' + selectedRows[0].TRANSFER_STATUS + '&DocumentCategoryId=' + selectedRows[0].TYPE
	        + "&toDocumentCategoryId=Internal&delegationGctId=";// + $('#DelegatedUserGtIdHidden').val()
	        
	        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1200, 520, "${tr.Multiple Transfer}", false, false,refreshGrid);

	    }, null, true);
	}
	else
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
	}
}


function ready(){
    var selectedRow = table.rows('.selected').data();
    var count = selectedRow.length;
    if (selectedRow.length > 0) {
        var data = table.rows('.selected').data();
        var ids = [];
        for(var i=0 ; i<data.length ; i++){
            var currentData = data[i];
            if (currentData.TRANSFER_PURPOSE_ID != 29 && currentData.TRANSFER_TYPE != 'CC' && currentData.REFERENCE_NUMBER != null){
                ids.push(currentData.TRANSFER_ID);
            }
        }
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'ready',
            cache: false,
            type:"POST",
            data: {ids : JSON.stringify(ids)},
            async: false,
            success:function(data){
            }
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    }else{
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}
function MultiTransferCC(){
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 0){
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }else if (selectedRow.length > 1){
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }else{
        var delegate     = "";
        var delegateDept = "";
        var transferIds  = [];
        var documentIds  = [];
        var categoryIds  = [];
        var statusIds    = [];
        for (var i = 0; i<selectedRow.length; i++){
            var data = selectedRow[i];
            var documentId = data.FOLDER_ID;
            var parentTransferId = data.PARENT_TRANSFER ;
            var checkedOut = isCheckedOut(documentId);
            if(checkedOut == "1"){
                Alert(resource_cantTransferCorrespondanceBczCheckOut);
                return;
            }else{
                var isValid = true;
                if (isValid){
                    var gctId = '';
                    if (data.LOCKEDBY != null && data.LOCKEDBY != "" ){
                        gctId =data.LOCKEDBY ;
                    }
                    if($('#DelegatedUserGtIdHidden').val() != ""){
                        delegate     = $('#DelegatedUserGtIdHidden').val();
                        delegateDept = $('#DelegatedDeptIdHidden').val();
                    }
                    transferIds.push(data.TRANSFER_ID);
                    var documentId = data.FOLDER_ID;
                    documentIds.push(documentId);
                    statusIds.push(data.TRANSFER_STATUS);
                    var categoryId =data.TYPE;
                    categoryIds.push(categoryId);
                }
            }
        }
        var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&DocumentCategoryId=' + categoryIds[0] + "&delegationGctId=" + delegate+"&delegationDeptId="+delegateDept+"&forceCC=true&parentTransferId="+parentTransferId;
        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGrid);
    }
}
// transfer with multi transfer ids
function transferWithMultiTransferIds(){
    var selectedRows = table.rows('.selected').data();
    if(selectedRows.length == 0){
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    } else{
        var privacy = null;
        var dueDate = null;
        var delegate     = "";
        var delegateDept = "";
        var transferIds = [];
        var documentIds = [];
        var statusIds = [];
        var categoryIds = [];
        var isValid = true;
        var message = "";
        for (var i = 0; i<selectedRows.length; i++){
            if((privacy==null || privacy==selectedRows[i].PRIVACY_ID) 
                && (dueDate==null || dueDate==selectedRows[i].DUEDATE)){
                privacy = selectedRows[i].PRIVACY_ID;
                dueDate = selectedRows[i].DUEDATE;
                transferIds.push(selectedRows[i].TRANSFER_ID);
                documentIds.push(selectedRows[i].FOLDER_ID);
                statusIds.push(selectedRows[i].TRANSFER_STATUS);
                categoryIds.push(selectedRows[i].TYPE);
            }else{
                isValid = false;
                if(privacy!=selectedRows[i].PRIVACY_ID && dueDate!=selectedRows[i].DUEDATE){
                    message = resources_SelectTransferWithSamePrivacyAndDueDate;
                }else if(dueDate!=selectedRows[i].DUEDATE){
                    message = resources_SelectTransferWithSameDueDate;
                }else if(privacy!=selectedRows[i].PRIVACY_ID){
                    message = resources_SelectTransferWithSamePrivacy;
                }
                i = selectedRows.length;
            }
        }
        if(isValid){
            if($('#DelegatedUserGtIdHidden').val() != ""){
                delegate = $('#DelegatedUserGtIdHidden').val();
                delegateDept = $('#DelegatedDeptIdHidden').val();
            }
            var url = showPage + 'Templates/MultiTransfersInlineForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds.join(",") + '&DocumentCategoryId=' + categoryIds.join(",") + "&delegationGctId=" + delegate+"&delegationDeptId="+delegateDept;
            window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGrid);
        }else{
            window.parent.ShowAlert('error', resources_Warning, message);
        }
    }
}