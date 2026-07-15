var mode= $("#Mode").val();
//bea - var wasn't committed for 279
var fromWhere=GetQueryString('fromWhere');

function Delete() 
{
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length > 0) {
        var documentIds = [];
        for (var i = 0; i < selectedRow.length; i++)
        {
        	if(selectedRow[i].REFERENCE_NUMBER != "")
    		{
        		 window.parent.ShowAlert('error', resources_Warning, resources_AlreadyRegistered);
        		 return;
    		}
            documentIds.push(selectedRow[i].FOLDER_ID);
        }
        window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
		{
            window.parent.DeleteCorrespondence(documentIds, window.name);
            refreshGrid();
        });
    } 
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function OpenSelected(obj)
{
//	 var obj  = JSON.parse($(data).attr('data'));
	 var subject        = obj.LABEL;
	 var folderView     = obj.FolderView;
	 var folderId       = obj.FOLDER_ID ;
	 var referenceNum   = obj.REFERENCE_NUMBER ;
	 var transferTo     = obj.TRANSFER_TO == ""?"false":"true" ;
	 var isNew          = obj.IS_NEW =="1"?"false":"true";
	 var transferId     = obj.TRANSFER_ID;
	 var transferStatus = obj.TRANSFER_STATUS;
	 var tTo            = obj.TRANSFER_TO;
	 var type           = obj.TYPE;
	 var purpose        = obj.TRANSFER_PURPOSE;
	 var transferType   = obj.TRANSFER_TYPE;
	 var transferStatus = obj.TRANSFER_STATUS;
	 var categoryId     = obj.TYPE;
	 var locked         = obj.LOCKEDBY == ""?"false":"true" ;
	 var lockedBy       = obj.LOCKEDBY;
	 var transferToContact  = obj.TRANSFER_TO == ""?"false":"true" ;
	 var purposeId  = obj.TRANSFER_PURPOSE_ID ;
     var isRead     = obj.IS_NEW == "1"?"false":"true" ;
	 var isMigrated     = obj.IS_MIGRATED == "1"?"true":"false";
     //var isReady     = obj.IS_READY == "1"?"true":"false";
     var fromManageCorrespondence = "false";
	//JMS -- Add an icon to distinguish linked correspondences from ordinary correspondences
	 var fromIcon = obj.fromIcon;
	 // mfd - issue m480
	 // aaa: m155,m212 ->
	 //if(locked=="true" && lockedBy !=undefined && lockedBy!="${se.usercode}"){
	 var delegator= $('#DelegatedUserGtIdHidden').val();
	 if(locked=="true" && lockedBy !=undefined && (lockedBy!="${se.usercode}" && lockedBy!=delegator)){
		 Alert(resources_LockedBy +lockedBy);
	 }
	 //aaa: m155,m212 <-
	if(folderView.indexOf("{TYPE}") !== -1)
	{
		folderView = folderView.replace("{TYPE}", type.toUpperCase());
	}
    if(folderView.indexOf("[TYPE]") !== -1)
    {
        folderView = folderView.replace("[TYPE]", type.toUpperCase());
    }

    if(GetQueryString("JSADDON").indexOf("ManageCorrespondence_Addon.js")!=-1){
        fromManageCorrespondence = "true";
    }
	 OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,isMigrated,fromManageCorrespondence);
}
function OpenSelected(obj,clickedMode)
{
//   var obj  = JSON.parse($(data).attr('data'));
     var subject        = obj.LABEL;
     var folderView     = obj.FolderView;
     var folderId       = obj.FOLDER_ID ;
     var referenceNum   = obj.REFERENCE_NUMBER ;
     var transferTo     = obj.TRANSFER_TO == ""?"false":"true" ;
     var isNew          = obj.IS_NEW =="1"?"false":"true";
     var transferId     = obj.TRANSFER_ID;
     var transferStatus = obj.TRANSFER_STATUS;
     var tTo            = obj.TRANSFER_TO;
     var type           = obj.TYPE;
     var purpose        = obj.TRANSFER_PURPOSE;
     var transferType   = obj.TRANSFER_TYPE;
     var transferStatus = obj.TRANSFER_STATUS;
     var categoryId     = obj.TYPE;
     var locked         = obj.LOCKEDBY == ""?"false":"true" ;
     var lockedBy       = obj.LOCKEDBY;
     var transferToContact  = obj.TRANSFER_TO == ""?"false":"true" ;
     var purposeId  = obj.TRANSFER_PURPOSE_ID ;
     var isRead     = obj.IS_NEW == "1"?"false":"true" ;
     var isMigrated     = obj.IS_MIGRATED == "1"?"true":"false";
     //var isReady     = obj.IS_READY == "1"?"true":"false";
     var fromManageCorrespondence = "false";
    //JMS -- Add an icon to distinguish linked correspondences from ordinary correspondences
     var fromIcon = obj.fromIcon;
     // mfd - issue m480
     // aaa: m155,m212 ->
     //if(locked=="true" && lockedBy !=undefined && lockedBy!="${se.usercode}"){
     var delegator= $('#DelegatedUserGtIdHidden').val();
     if(locked=="true" && lockedBy !=undefined && (lockedBy!="${se.usercode}" && lockedBy!=delegator)){
         Alert(resources_LockedBy +lockedBy);
     }
     //aaa: m155,m212 <-
    if(folderView.indexOf("{TYPE}") !== -1)
    {
        folderView = folderView.replace("{TYPE}", type.toUpperCase());
    }
    if(folderView.indexOf("[TYPE]") !== -1)
    {
        folderView = folderView.replace("[TYPE]", type.toUpperCase());
    }

    if(GetQueryString("JSADDON").indexOf("ManageCorrespondence_Addon.js")!=-1){
        fromManageCorrespondence = "true";
    }
    mode = clickedMode;
    OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,isMigrated,fromManageCorrespondence);
}


function OpenCTSDocument(documentId, transferId, statusId, categoryId, categoryName, transferto, locked, transferToContact, purposeId, isRead, transferType ,referenceNum, folderView, subject,lockedBy,fromIcon,isMigrated,fromManageCorrespondence) 
{
    var title = "${tr.CreateMeetingCorrespondences}";
    var delegator= $('#DelegatedUserGtIdHidden').val();
	//bea - issue m412 ->
	if (folderView==undefined){
		folderView = "";
	}
	//bea - issue m412 <-
	 // mfd - issue m203-207 ->
	 var linkedViewMode = "False";
	 if(folderView==""){
        if(categoryName=="Incoming"){
            folderView = "CSFOLDER_INCOMING_AR";
        }else if(categoryName=="Internal"){
            folderView = "CSFOLDER_INTERNAL_AR";
        }else if(categoryName=="Outgoing"){
            folderView = "CSFOLDER_OUTGOING_AR";
        }
        linkedViewMode = "True";
    }
    if(mode!=undefined){
        if(mode=="Created"){
            title = "${tr.MeetingCreated}";
        }else if(mode=="Inbox"){
            title = "${tr.MeetingPending}";
        }else if(mode=="Sent"){
            title = "${tr.MeetingSent}";
        }else if(mode=="Closed"){
            title = "${tr.MeetingClosed}";
        }else if(mode=="Pending"){
            title = "${tr.MeetingNew}";
        }
    }
	// mfd - issue m203-207 <-
	if(typeof(referenceNum)!= undefined && referenceNum!= null && referenceNum!= "")
	{
		title = title + " | " + referenceNum ;
	}
	if(typeof(subject)!= undefined && subject!= null && subject!= "")
	{
        title = title + " | " + subject ; 
	}
	var url = "ShowPage?Template=apps/mmsc/templates/Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&ReferenceNumber=" +  referenceNum +"&mode="+mode+"&FolderView=" +  folderView + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&delegationDeptId=" + $('#DelegatedDeptIdHidden').val()+"&fromIcon="+fromIcon;   
	//  var url = "Templates/DocumentMainPage.html?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
    url += "&IsMigrated="+isMigrated; 
    var viewMode = GetQueryString("ViewMode");
 
    //myo - m279 
    if((transferToContact == "false" && statusId == "Sent") || mode == "Sent" || mode == "Closed" || fromWhere=="LinkedSearch")
    {
    	viewMode = 'True';
        // if(fromManageCorrespondence){
        //     viewMode = "";
        // }
        url += "&ViewMode=" + viewMode;
        url += "&FromManageCorrespondence="+fromManageCorrespondence;
    	// mfd - issue m279 ->
    	//window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
    	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
    	// mfd - issue m279 <-
    }
    //myo - m279 
    else
    {
    if ((transferToContact =="true" || statusId == "Created" || ($('#DelegatedUserGtIdHidden').val() == transferto && transferto !== '' && transferto != null) || transferto == "${se.ctsUserId}")) {
    	if (purposeId == 29 || transferType == "CC") {
            //SAUVIPUPDATE viewMode = 'True';
            viewMode = '';
        }
    	/*bea - issue m285
    	//bea - this causing attachments action menu to be hidden when locked by is undefined
        //aaa -> m213
    	//if("${se.usercode}" != lockedBy && delegator != lockedBy)
    	if(lockedBy != undefined && "${se.usercode}" != lockedBy && delegator != lockedBy)*/
    	if(lockedBy != undefined && "${se.usercode}" != lockedBy && delegator != lockedBy && transferto != delegator)
		{
    		viewMode = 'True';
		}
        //aaa m213 <-
        // mfd - issue m207 ->
        if(linkedViewMode=="True"){
            viewMode = 'True';
        }
		
		if(categoryId=="Appointment" && statusId=="Completed"){
            viewMode = 'True';
		}
        // mfd - issue m207 <-
        // if(fromManageCorrespondence){
        //     viewMode = "";
        // }
        url += "&ViewMode=" + viewMode;
        url += "&FromManageCorrespondence="+fromManageCorrespondence;
        //mfd - issue 181
        //window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        // mfd - issue m203 ->
        //window.parent.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        // mfd - issue m203 <-
    } 
    else 
    {
    	//SAUVIPUPDATE if(transferType == "CC")
    	//{
    	//	url += "&ViewMode=true";
    	//}
    	window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
    	
        /*if ((locked == "true" && transferto != "${se.ctsUserId}" && transferto !== '') || viewMode == 'True' || purposeId == 29)
        {
        	window.parent.ShowConfirmation(resources_ViewMode, resources_OpenInViewModeConfirmation, function () {
                url += "&ViewMode=true";
                window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
            }, null, true);
        }
        else if (locked == "true" && (transferto == "${se.ctsUserId}"|| transferto === '' || transferto == null) ) 
        {
        	//bea - issue m213
        	//if("${se.usercode}" != lockedBy)
        	// mhd - issue m301
        	//if(lockedBy != undefined && "${se.usercode}" != lockedBy && delegator != lockedBy && transferto != delegator)
        	if(lockedBy != undefined && "${se.usercode}" != lockedBy && delegator != lockedBy && (transferto != delegator || (transferto==""&&delegator=='')))
        	{
        		viewMode = 'True';
    		}
        	url += "&ViewMode=" + viewMode;
            window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        } 
        else
        {
        	var data = {
        	        documentId: documentId,
        	        transferId: transferId
        	    };
        	    var postedData = JSON.stringify(data);
        	    $.ajax({
        	        type: "POST",
        	        url: document.getElementById("ActionsUrlHidden").value + 'CheckLockCorrespondence',
        	        data: JSON.parse(postedData)
        	    }).then(function (count){
        	    	//Bug 2017-01-11_16-04-47 -- JMS
        	    	if(count === "0" && transferType != "CC")
            		{
                		//replace category by title. The title of the opened window was displaying the category in case the dialoge confirmation of Lock/Unlock appears--[author: JSM] 
                        window.top.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                            window.top.LockUnlock(documentId,
                                transferId,
                                statusId,
                                categoryId,
                                title,
                                transferto, true, false, window.name, purposeId, $('#DelegatedUserGtIdHidden').val(),$('#DelegatedDeptIdHidden').val(),referenceNum,folderView,mode,title);
                        },
                                function () {
                                    window.top.LockUnlock(documentId,
                                    transferId,
                                    statusId,
                                    categoryId,
                                    title,
                                    transferto, true, true, window.name, purposeId, $('#DelegatedUserGtIdHidden').val(),$('#DelegatedDeptIdHidden').val(),referenceNum,folderView,mode);
                                },undefined,true); //JMS Send CloseOnComfirm = true
            		
            		}
                	else
            		{
        	        	window.parent.ShowConfirmation(resources_ViewMode, resources_OpenInViewModeConfirmation, function () {
        	                url += "&ViewMode=true";
        	                window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        	            }, null, true);
                	        
            		}
        	    });
        }*/
    }
    }
}

function FilterByStatus(vmode) {
    switch (vmode) {
        case "Overdue": {
            var dbType = "${se.cts_db_type}";
            if(dbType == "sqlserver"){
                additionalWhere = " and (DUEDATE < getdate())";
            }else{
                additionalWhere = " and ((DUEDATE < sysdate) and (DUEDATE is not null))";
            }
            break;
        }
        case "To": {
            additionalWhere = " and (TRANSFER_TYPE='TO') and TRANSFER_PURPOSE != '29'";
            break;
        }
        case "CC": {
            additionalWhere = " and (TRANSFER_TYPE='CC')";
            break;
        }
        case "Read": {
            additionalWhere = " and (IS_NEW='0')";
            break;
        }
        case "New": {
            additionalWhere = " and (IS_NEW='1')";
            break;
        }
        case "Search":{
            var searchFields = document.getElementById("searchfield").value;
            additionalWhere = " and (LABEL LIKE '%"+searchFields+"%' or REFERENCE_NUMBER LIKE '%"+searchFields+"%')";
            break;
        }
        case "Fixed": {
		    additionalWhere = " and (TRANSFER_ID in (select TRANSFER_ID from CTS_TRANSFER_FIXED where user_id = '"+$("#TokenHidden").val()+"'))";
		    break;
	    }
        case "All": {
            additionalWhere = "";
            break;
        }
        // transfer to user and dept
        case "TransferToUser": {
            additionalWhere = " and TRANSFER_TO is not null and TRANSFER_TO = '${se.usercode}' ";
            break;
        }
        case "TransferToDepartment": {
            additionalWhere = " and TRANSFER_TO is null";
            break;
        }
        default: {
            additionalWhere = "";
            break;
        }
    }
	if ($('#MailDataTable tbody tr').length > 0) {
		totalDataTableRecords = "";
		var table = $('#MailDataTable').DataTable();
		table.destroy();
	}

	BuildDataTable();
	additionalWhere="";
}

function ShowAll() {
    FilterByStatus("All");
}

function ShowRead() {
    FilterByStatus("Read");
}

function ShowFixed() {
	FilterByStatus("Fixed");
}

function ShowNew() {
    FilterByStatus("New");
}

function ShowCced() {
    FilterByStatus("CC");
}

function ShowOverdue() {
    FilterByStatus("Overdue");
}

function ShowTo() {
   FilterByStatus("To");
}
// transfer to user and dept
function ShowTransferToUser() {
    FilterByStatus("TransferToUser");
}
function ShowTransferToDepartment() {
    FilterByStatus("TransferToDepartment");
}

/*
MAB
*/
var togglePreview = true;
var toolbarHeightBeforeToggle;
function NavigateFormGridButton(isSearch) {
  if (table.rows('.selected').data().length == 1)
  {
    var checkedItemsNumber = $('tbody input[type="checkbox"]:checked', table.table().node());
    var tr = table.row(".selected");
    var row = table.row(tr);
    var data = row.data();
    toolbarHeightBeforeToggle= document.getElementById("tb_Actions").clientHeight;

    if (checkedItemsNumber.length == 1) {
        var url = document.getElementById("ActionsUrlHidden").value + "getextracorrespondencedata";
        var postedData = {
        	folderId: data.FOLDER_ID
        };
        $.ajax({
            url: url,
            type: "POST",
            data: postedData,
            dataType: "json",
            processData: true
        }).then(function (retVal) {
        	
        	  if (retVal.numberOfAttachments > 0) {
        var obj = window.parent.document.getElementById("PreviewDiv");
        //$("#TransferPreviewButton", obj).hide();
        //$("#ReplyPreviewButton", obj).hide();
        //$("#SendPreviewButton", obj).hide();
        if (togglePreview) {
            $("#PreviewDiv").show();

            $("#GridControlDiv").css("width", "50%");
            //RefreshToolbar();
            //ResizeDataTableDiv();
            //ReDrawGridColumns();
            ResizeToolbarButtons();
            if (typeof (sameItemClick) != "undefined" && (!sameItemClick || firstClick)) {
            	   if (data.LABEL.length > 60) {
                       $("#previewedSubject").html(data.LABEL.substring(0, 60).trim() + "...");
                   } else {
                       $("#previewedSubject").html(data.LABEL);
                   }
                   $("#previewedSubject").attr("title", data.LABEL)
                LoadDocumentPreview(data, isSearch);
                firstClick = false;
            }
            //$("#tabs").tabs("option", "active", 3);
            togglePreview = false;
        }
        else {
            $("#PreviewDiv").hide();
            $("#AttachmentsCombobox option").remove();
            $("#GridControlDiv").show();
            togglePreview = true;
            $("#GridControlDiv").css("width", "100%");
            //RefreshToolbar();
            //ResizeDataTableDiv();
            //ReDrawGridColumns();
            ResizeToolbarButtons();
        } 
        	  } else {
                  window.parent.ShowAlert("error", resources_Warning, resources_NoDocuments);
              }
        	  });
    }
    else {
        if (togglePreview) {
            window.parent.alertMessage(resources_Warning, resources_SelectOneRow, resources_Ok);
        }
        else {
            $("#PreviewDiv").hide();
            //var attach = $(window.parent.document.getElementById("AttachmentsCombobox"));
            //attach.html(htmlDocumentType);
            $("#AttachmentsCombobox option").remove();
            $("#GridControlDiv").show();
            togglePreview = true;
            $("#GridControlDiv").css("width", "100%");
            //RefreshToolbar();
            // ResizeDataTableDiv();
            // $('#tabs').tabs('destroy');
            // ReDrawGridColumns();
            ResizeToolbarButtons();
        }
    }
  }
  else
  {
      window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
  }
}

function refreshGrid()
{
    window.top.RefreshTree();
    window.top.RefreshCalendar();
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.ajax.reload();
}



function LoadDocumentPreview(data, isSearch) {
	var documentId=data.FOLDER_ID;
	$.ajax({
		url: "CTSC",
		data: {
	    	"C" : "getoriginalmail",
	    	"documentId" : data.FOLDER_ID, 
			"token"  :  $("#TokenHidden").val()
    	},
        type: 'POST',
        cache: false,
	    success: function(data)
	    {
    
   
    var categoryId = "";//data.BaseDocument.Category;
    var transferId = data.documentId;

    var statusId ="1"; //data.BaseDocument.Status;

   var viewMode="preview";
    var url = "ShowPage?Template=apps/ctsc/templates/Templates/PreviewDocument.html&UseFM=yes&FrameName=DocumentFrame&DocumentId=" + documentId;
   // if (viewMode === 'True') {
        url += "&ViewMode=" + viewMode;
//        url  = "AisManager?Action=ViewDoc&Location="+$("#filePath").val()+"&TableName="+$("#TableName").val()+"&DBName="+GetQueryString('DbName')+"&ContextParams=";
       // url  = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&id=getdocs:///DocMapCSDOCS.dPortal/"+documentId;
        $("#DocumentFrame").attr('src', url);
    /*} else {
        if ((transferToContact || statusId == 46 || ($('#DelegatedUserGtIdHidden').val() == transferto && transferto !== '') || transferto == parseInt(document.getElementById('ContactGcIdHidden').value))) {
            if (purposeId == 29) {
                viewMode = 'True';
            }
            url += "&ViewMode=" + viewMode;
            //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false);
            $("#DocumentFrame").attr('src', url);
        } else {
            if ((locked == true && transferto != parseInt(document.getElementById('ContactGcIdHidden').value) && transferto !== '') || viewMode == 'True' || purposeId == 29) {
                window.parent.ShowConfirmation(resources_ViewMode, '"' + referenceNumber + '" ' + resources_OpenInViewModeConfirmation, function() {
                    url += "&ViewMode=true";
                    $("#DocumentFrame").attr('src', url); //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false);
                }, null, true);
            } else if (locked == true && (transferto == parseInt(document.getElementById('ContactGcIdHidden').value) || transferto === '')) {
                url += "&ViewMode=" + viewMode;
                $("#DocumentFrame").attr('src', url); //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false);
            } else {
                window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation + '"' + referenceNumber + '" ?', function() {
                        window.parent.LockUnlock(documentId,
                            transferId,
                            statusId,
                            categoryId,
                            categoryName,
                            transferto, true, false, window.name, purposeId, $('#DelegatedUserGtIdHidden').val());
                    },
                    function() {
                        window.parent.LockUnlock(documentId,
                            transferId,
                            statusId,
                            categoryId,
                            categoryName,
                            transferto, true, true, window.name, purposeId, $('#DelegatedUserGtIdHidden').val());
                    });
            }
        }
    }*/
    /*if (!isRead) {
        if ((transferto === '' || transferto == parseInt(document.getElementById('ContactGcIdHidden').value)) && statusId == "1") {
            var methodName = document.getElementById("ActionsUrlHidden").value + "OpenTransfer";
            var data = JSON.stringify({
                token: $("#TokenHidden").val(),
                transferId: transferId
            });
            CallWebMethod(methodName, data, function (data) {
                ChangeStatusIcon(true);
            }, function (error) {
                window.parent.ShowAlert("error", resources_Error, resources_AnErrorOccured);
            });
        }
    }*/
		},
    	failure: function(errMsg) 
    	{
    	}
	});
	    }


function ResizeToolbarButtons() {
    var toolbarHeight = document.getElementById("tb_Actions").clientHeight;
    //$("#tb_Actions li:last-child.has-children").css("display", "block");
    var menuChildNodes = document.getElementById("site-toolbarId").childNodes;
    if (togglePreview && toolbarHeight > toolbarHeightBeforeToggle) {
        if ($("#tb_Actions li:last-child.has-children").length == 0) {
            //BuildMoreButton($("#site-toolbarId"));
            var mainLi = document.createElement("li");
            mainLi.setAttribute("class", "has-children");
            var mainAnchor = document.createElement('a');
            mainAnchor.setAttribute("id", 9999);
            $(mainAnchor).text(window["resources_OtherActions"]);

            var mainUl = document.createElement('ul');
            $(mainLi).append($(mainAnchor));
            $(mainLi).append($(mainUl));
            $("#site-toolbarId").append($(mainLi));
            $(mainLi).mouseup(function (e) {
                $("ul", $(this)).toggle();
            });
        }

        while (toolbarHeight > toolbarHeightBeforeToggle) {
            if (menuChildNodes.length > 1) {
                $("#tb_Actions li:last-child.has-children").find("ul").prepend(menuChildNodes[menuChildNodes.length - 2]);
                menuChildNodes = document.getElementById("site-toolbarId").childNodes;
                $(menuChildNodes).find("img").hide();
                toolbarHeight = document.getElementById("tb_Actions").clientHeight;
            } else {
                break;
            }
        }


        //if (toolbarHeight > 42) {
        if ($("#searchfield").length > 0) {
            $("#searchfield").css("width", "134px");
        }
        //}
    } else {
        if ($("#tb_Actions li:last-child.has-children").find("ul").length > 0) {
            $("#site-toolbarId").html('');
            BuildMainMenu();
            if ($("#searchfield").length > 0) {
                $("#searchfield").css("width", "150px");
            }
        }
    }

}

function ClosePreview() {
    $("#PreviewDiv").hide();
    $("#GridControlDiv").show();
    togglePreview = true;
    toolbarHeightBeforeToggle= document.getElementById("tb_Actions").clientHeight;

    $("#GridControlDiv").css("width", "100%");
    $("#AttachmentsCombobox option").remove();
    //RefreshToolbar();
    // ResizeDataTableDiv();
    // $('#tabs').tabs('destroy');
    ReDrawGridColumns();
    ResizeToolbarButtons();
}
function ReDrawGridColumns() {
    table.columns.adjust().draw();
}

function NextRow(isSearch) {
    var index = table.rows({ order: 'applied', search: 'applied' }).nodes().indexOf(table.row('.selected').node());
    //var index = Math.max.apply(Math, table.rows('.selected', { order: 'applied' }).indexes());
    if (!isFinite(index) || index < 0) {
        index = 0;
    }
    var maxNumberOfRows = table.page.info().recordsTotal;
    var rowsDisplayed = table.page.info().recordsDisplay;
    if (rowsDisplayed < 20) {
        maxNumberOfRows = rowsDisplayed;
    }
    if (index != maxNumberOfRows - 1) {
        index += 1;
    }
    $('tbody input[type="checkbox"]:checked', table.table().node()).trigger('click');
    if (index % maxNumberOfRows == 0 && table.rows().length != 1) {
        //$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
        table.page('next').draw('page');
    }
    var selectRow = $(table.rows({ order: 'applied', search: 'applied' }).nodes()[index]);
    PreviewChange(selectRow, isSearch);
}

function PreviousRow(isSearch) {
    var index = table.rows({ order: 'applied', search: 'applied' }).nodes().indexOf(table.row('.selected').node());
    if (!isFinite(index) || index < 0) {
        index = 0;
    }
    if (index != 0) {
        index -= 1;
    }
    var maxNumberOfRows = table.page.info().recordsTotal;
    $('tbody input[type="checkbox"]:checked', table.table().node()).trigger('click');
    if (index % (maxNumberOfRows - 1) == 0 && index != 0) {
        //$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
        table.page('previous').draw('page');
    }
    var selectRow = $(table.rows({ order: 'applied', search: 'applied' }).nodes()[index]);
    PreviewChange(selectRow, isSearch);
}


function PreviewChange($row, isSearch) {
    if ($("#PreviewDiv").length > 0) {
        var data = table.row($row).data();
        if (data != "undefined" && data != null) {
            sameItemClick = $row.hasClass('selected') && table.rows('.selected').length == 1;
            if ($("#PreviewDiv").is(":visible") && !sameItemClick) {
            	  var subject = data.LABEL;
                  if (subject.length > 60) {
                      $("#previewedSubject").html(subject.substring(0, 60).trim() + "...");
                  } else {
                      $("#previewedSubject").html(subject);
                  }
                  $("#previewedSubject").attr("title", subject)
            	$("#AttachmentsCombobox option").remove();
                LoadDocumentPreview(data, isSearch);
            }
            if (!$("#PreviewDiv").is(":visible")) {
                firstClick = true;
            }
        }
    }
    //$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
    $row.find('input[type="checkbox"]').trigger('click');
}
/*
MAB
*/
function rebuildAdditionalWhere(){
    if($("li[data-name='FilterDropdown'] .SelectedStatus").length>0){
        var filter = $("li[data-name='FilterDropdown'] .SelectedStatus").attr("onclick");
        switch (filter) {
            case "ShowOverdue": {
                var dbType = "${se.cts_db_type}";
                if(dbType == "sqlserver"){
                    additionalWhere = "and (DUEDATE < getdate())";
                }else{
                    additionalWhere = "and ((DUEDATE < sysdate) and (DUEDATE is not null))";
                }
                break;
            }
            case "ShowTo()": {
                additionalWhere = "and (TRANSFER_TYPE='TO') and TRANSFER_PURPOSE != '29'";
                break;
            }
            case "ShowCced()": {
                additionalWhere = "and (TRANSFER_TYPE='CC')";
                break;
            }
            case "ShowRead()": {
                additionalWhere = "and (IS_NEW='0')";
                break;
            }
            case "ShowNew()": {
                additionalWhere = "and (IS_NEW='1')";
                break;
            }
            case "ShowFixed()": {
                additionalWhere = "and (TRANSFER_ID in (select TRANSFER_ID from CTS_TRANSFER_FIXED where user_id = '"+$("#TokenHidden").val()+"'))";
                break;
            }
            case "ShowAll()": {
                additionalWhere = "";
                break;
            }
            // transfer to user and dept
            case "ShowTransferToUser()": {
                additionalWhere = " and TRANSFER_TO is not null and TRANSFER_TO = '${se.usercode}' ";
                break;
            }
            case "ShowTransferToDepartment()": {
                additionalWhere = " and TRANSFER_TO is null ";
                break;
            }
            default: {
                additionalWhere = "";
                break;
            }
        }
    }
}
