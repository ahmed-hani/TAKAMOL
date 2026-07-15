function acceptTransfer() 
{
	  var selectedRow = table.rows('.selected').data();
	  if (selectedRow.length > 0) 
	  {
	        var transferIds = [];
	        for (var i = 0; i < selectedRow.length; i++)
	        {
	        	if(selectedRow[i].ACCEPT_ORIGINAL != 0){
	        		Alert(resources_cant_accept_before_original);
	        		return;
	        	}else{
	        	if(selectedRow[i].ACCEPTED != 1)
	            transferIds.push(selectedRow[i].TRANSFER_ID);
	        }
	        	}
	        
	        if(transferIds.length > 0)
	        {
	        	var data = JSON.stringify(transferIds);
		    	$.ajax({
		            url: document.getElementById("ActionsUrlHidden").value + 'accepttransfers&transferIds='+data,
		            cache: false,
		            type:"POST",
		            success:function(data)
		            {
		            	
			            refreshGrid();
		            }
					}).fail(function (xhr) {
		            Alert(resources_CallFailed);
		        });
	        }
	        else
	        {
	        	Alert(resources_transferAlreadyAccepted);
	        }
	        
	    } 
}
function acceptOriginalTransfer() 
{
	  var selectedRow = table.rows('.selected').data();
	  if (selectedRow.length > 0) 
	  {
	        var transferIds = [];
	        for (var i = 0; i < selectedRow.length; i++)
	        {
	        	if(selectedRow[i].ACCEPT_ORIGINAL != 0)
	            transferIds.push(selectedRow[i].TRANSFER_ID);
	        }
	        
	        if(transferIds.length > 0)
	        {
	        	var data = JSON.stringify(transferIds);
		    	$.ajax({
		            url: document.getElementById("ActionsUrlHidden").value + 'acceptoriginaltransfers&transferIds='+data,
		            cache: false,
		            type:"POST",
		            success:function(data)
		            {
			            refreshGrid();
		            }
					}).fail(function (xhr) {
		            Alert(resources_CallFailed);
		        });
	        }
	        else
	        {
	        	Alert(resources_originalTransferAlreadyAccepted);
	        }
	        
	    } 
}

function AddToUserFav(){
	

	  var selectedRow = table.rows('.selected').data();
	  if (selectedRow.length > 0) 
	  {
	        var transferIds = '';
	        for (var i = 0; i < selectedRow.length; i++)
	        {
	        	if(selectedRow.length == (i+1) ){
	        		transferIds += selectedRow[i].TRANSFER_ID;
	        	}else{
	        		
	        		transferIds += selectedRow[i].TRANSFER_ID+","; 
	        	}
	        	
	        }
	        console.log(document.getElementById("ActionsUrlHidden").value + 'addtouserfav');
	      
	        if(transferIds.length > 0)
	        {
	     
		    	$.ajax({
		            url: document.getElementById("ActionsUrlHidden").value + 'addtouserfav',
		            cache: false,
		            data :{data:transferIds},
		            dataType :'json' ,
		            type:"POST",
		            success:function(data)
		            {
		            	if(data.HttpStatus=="200" && data.SystemMessage =="SUCCESS_ADDED"){
		            		
		            		 refreshGrid();
		            			Alert(resources_success_add_to_fav_menu);
		            	}else if(data.SystemMessage =="DELETE_TRANSFER_EXIST"){
		            		Alert(resources_delete_transfer_exist);
		            		
		            		refreshGrid();
		            	}else{
		            		Alert(resources_CallFailed);
		            	}
			           
		            }
					});
	        }
	        else
	        {
	        	Alert(resources_transferAlreadyAccepted);
	        }
	        
	    }
}
function rejectedTransfer() 
{
	var selectedRow = table.rows('.selected').data();
	  if (selectedRow.length > 0) 
	  {
		  window.parent.messagePrompt(resources_Title,resources_RejectTransferConfirmation, '', function (inputValue) {rejectedTransferConfirmed(inputValue) }, null, '', false);
	  }else{
		  window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
	  }
}

function rejectedTransferConfirmed(inputValue) 
{
	
	  var selectedRow = table.rows('.selected').data();
	  if (selectedRow.length > 0) 
	  {
	        var transferIds = [];
	        for (var i = 0; i < selectedRow.length; i++)
	        {
	        	if(selectedRow[i].ACCEPTED != 1)
	            transferIds.push(selectedRow[i].TRANSFER_ID);
	        }
	        
	        if(transferIds.length > 0)
	        {
	        	var data = JSON.stringify(transferIds);
		    	$.ajax({
		            url: document.getElementById("ActionsUrlHidden").value + 'rejecttransfers&transferIds='+data+'&rejectReason='+inputValue,
		            cache: false,
		            type:"POST",
		            success:function(data)
		            {
		            	 
			            refreshGrid();
			            window.top.RefreshTree();
		            }
					}).fail(function (xhr) {
		            Alert(resources_CallFailed);
		        });
	        }
	        else
	        {
	        	Alert(resources_transferAlreadyAccepted);
	        }
	        
	    }else{
			  window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
			  
		  } 
}

function OpenSelected(obj)
{
	var isElectronic;
	if (obj.IS_ELECTRONIC == 1) {
		isElectronic = 'true';
	} else if (obj.IS_ELECTRONIC == 0) {
		isElectronic = 'false';
	} else {
		isElectronic = obj.IS_ELECTRONIC;
	}
	
	 var subject        = obj.LABEL;
	 var folderView     = obj.FolderView;
	 var folderId       = obj.FOLDER_ID ;
	 var referenceNum   = obj.REFERENCE_NUMBER ;
	 var isAccepted   = obj.ACCEPTED ;
	 
	 
	 var templateView=obj.TEMPLATE_VIEW;
	 
	 if(templateView!=undefined && templateView!="")
		 {
		 
		 folderView=templateView;
		 }
		 
	 
	 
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
	 var tableName = obj.tableName;
	 
	//JMS -- Add an icon to distinguish linked correspondences from ordinary correspondences
	 var fromIcon = obj.fromIcon;
	 // mfd - issue m480
	 // aaa: m155,m212 ->
	 //if(locked=="true" && lockedBy !=undefined && lockedBy!="${se.usercode}"){
	 var delegator= $('#DelegatedUserGtIdHidden').val();
	 /*if(locked=="true" && lockedBy !=undefined && (lockedBy!="${se.usercode}" && lockedBy!=delegator)){
		 Alert(resources_LockedBy +lockedBy);
	 }*/
	 //aaa: m155,m212 <-
	if(folderView.indexOf("{TYPE}") !== -1)
	{
		folderView = folderView.replace("{TYPE}", type.toUpperCase());
	}
	var accepted = obj.ACCEPTED;
	 checkAcceptedStatus(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted, tableName,obj,isElectronic);
}

function checkAcceptedStatus(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted, tableName,obj,isElectronic)
{
	if(accepted == 1)
	{
		OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted, tableName,obj,isElectronic) 
	}
	else
	{
//		window.parent.ShowConfirmation(resources_ViewMode, resources_Accepted, function () {
//			  var selectedRow = table.rows('.selected').data();
//			  if (selectedRow.length > 0) 
//			  {
//			        var transferIds = [];
//			        for (var i = 0; i < selectedRow.length; i++)
//			        {
//			        	if(selectedRow[i].ACCEPTED != 1)
//			            transferIds.push(selectedRow[i].TRANSFER_ID);
//			        }
//			        var data = JSON.stringify(transferIds);
//			    	$.ajax({
//			            url: document.getElementById("ActionsUrlHidden").value + 'accepttransfers&transferIds='+data,
//			            cache: false,
//			            type:"POST",
//			            success:function(data)
//			            {
//			            	refreshGrid();
//			            	locked = "true";
//			            	lockedBy = "${se.usercode}";
			            	OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted, tableName,obj,isElectronic) 
//			            }
//						}).fail(function (xhr) {
//			            Alert(resources_CallFailed);
//			        });
//			    } 
//        }, null, true);
	}
	

}
function refreshGrid()
{
	
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
	
}

function refreshGridCoditioned()
{
	var refreshWindoww=  localStorage['refreshWindow'];
	//alert(refreshWindoww);
	if(refreshWindoww==="true"){
		  localStorage['refreshWindow']='false';
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
	}
}

function OpenCTSDocument(documentId, transferId, statusId, categoryId, categoryName, transferto, locked, transferToContact, purposeId, isRead, transferType ,referenceNum, folderView, subject,lockedBy,fromIcon,accepted, tableName,obj,isElectronic) 
{
	
	localStorage['refreshWindow']='false';
	
	 var title = "${tr.Incoming}";
	    //aaa -> m213
	    var delegator= $('#DelegatedUserGtIdHidden').val();
	    //aaa m213 <-
	 if(categoryName=="Internal")
	 {
		title = "${tr.Internal}";
	 }
	 else if(categoryName=="Outgoing")
	 {
		title = "${tr.Outgoing}";
	 }
	 else if(categoryName=="InternalBC")
	 {
		title = "${tr.InternalBC}";
	 }
	 else if(categoryName=="ExternalBC")
	 {
		title = "${tr.ExternalBC}";
	 }else if(categoryName=="InternalMemo")
	 {
		title = "${tr.InternalMemo}";
	 }else if (categoryName=="Decision")
	 {
		title = "${tr.Decisions}";
	 }
	 else if (categoryName=="Circular") //circular
	 {
		title = "${tr.Circular}";
	 }
	 
	//bea - issue m412 ->
	if (folderView==undefined){
		folderView = "";
	}
	//bea - issue m412 <-
	 // mfd - issue m203-207 ->
	 var linkedViewMode = "False";
	 if(folderView=="" || folderView==undefined || folderView=="undefined"){
        if(categoryName=="Incoming"){
            folderView = "CSFOLDER_INCOMING_${se.language1}";
        }else if(categoryName=="Internal"){
            folderView = "CSFOLDER_INTERNAL_${se.language1}";
        }else if(categoryName=="Outgoing"){
            folderView = "CSFOLDER_OUTGOING_${se.language1}";
        }
        linkedViewMode = "True";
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
	
	if(mode == 'managecorrespondence')//ManagedCorrespondence
	{
		statusId = "Created"
	}
	disableRefresh=false;
	var nodeName = GetQueryString("NodeName");
	debugger;
	if (nodeName.includes("ESCTS-OriginalFolderRequests")) {
		var data = JSON.stringify(obj);
		var dkey = obj.DKEY;
		var url  = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&viewMode=false&DBName=CTS&FolderView=OF_REQUESTS&DocumentId="+ dkey+"&iselectronic="+ isElectronic + "&parentFrame=" + window.name + "&data=" + data;
		window.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width()-300, $(window.parent).height()-200, title, false, false,disableRefresh == false ? refreshGrid : true);
		return;
	}else{
		var url = "ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId +"&Electronic="+ isElectronic+ "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&ReferenceNumber=" +  referenceNum +"&mode="+mode+"&FolderView=" +  folderView + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&delegationDeptId=" + $('#DelegatedDeptIdHidden').val()+"&fromIcon="+fromIcon+"&transferType="+transferType+"&subject="+subject+"&accepted="+accepted+"&isElectronic="+isElectronic;   
	url += "&NodeId="+GetQueryString("NodeId");
    url += "&NodeName="+GetQueryString("NodeName");
   }//  var url = "Templates/DocumentMainPage.html?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
    
	var viewMode = GetQueryString("ViewMode");
    
    // Don't refresh advanced search and followup grids after closing document
    var disableRefresh = tableName.indexOf('ADVANCED_SEARCH') > -1 || tableName.indexOf('FOLLOWUP') > -1;
    
    //myo - m279 
    if((transferToContact == "false" && statusId == "Sent") || mode == "Sent" || mode == "Closed" || fromWhere=="LinkedSearch")
    {
    	viewMode = 'True';
    	url += "&ViewMode=" + viewMode;
    	// mfd - issue m279 ->
    	//window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
    	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGridCoditioned );
    	// mfd - issue m279 <-
    }
    //myo - m279 
    else
    {
    if ((transferToContact =="true" || statusId == "Created" || ($('#DelegatedUserGtIdHidden').val() == transferto && transferto !== '' && transferto != null) || transferto == "${se.ctsUserId}")) {
    	if (purposeId == 29 || transferType == "CC") {
            viewMode = 'True';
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
        /*if(linkedViewMode=="True"){
            viewMode = 'True';
        }*/
        if(accepted != 1 && mode != 'Created')
    	{
        	viewMode = 'True';
    	}
        // mfd - issue m207 <-
        url += "&ViewMode=" + viewMode;
        //mfd - issue 181
        var nodename1=GetQueryString("NodeName");
//        alert(nodename1);
        if(nodename1=="ADVANCED_SEARCH_VIEW"||nodename1=="ADVANCED_SEARCH_PRIVILEGE_VIEW"){
            window.parent.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,false);
        }else{
        	window.parent.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGridCoditioned);

        }
        //window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        // mfd - issue m203 ->
//        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,disableRefresh == false ? '' : '');
        // mfd - issue m203 <-
    } 
    else 
    {
    	if(accepted != 1 || transferType == "CC")
    	{
    		url += "&ViewMode=true";
    	}
    	window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGridCoditioned);
    	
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
        	  if(accepted != 1)
          	{
              	viewMode = 'True';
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
                                      transferto, true, false, window.name, purposeId, $('#DelegatedUserGtIdHidden').val(),$('#DelegatedDeptIdHidden').val(),referenceNum,folderView,mode,title, transferType);
                              },
                                      function () {
                                          window.top.LockUnlock(documentId,
                                          transferId,
                                          statusId,
                                          categoryId,
                                          title,
                                          transferto, true, true, window.name, purposeId, $('#DelegatedUserGtIdHidden').val(),$('#DelegatedDeptIdHidden').val(),referenceNum,folderView,mode, transferType);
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
    		  
    		  }
        	
        }*/
    }
    }
}


function documentVisualTracking()
{
	 var selectedRow = table.rows('.selected').data();
	    if (selectedRow.length == 1) 
	    {	
	        var data = table.rows('.selected').data()[0];
	        var url = "ShowPage?Template=apps/PSD/templates/DocumentVisualTracking.html&UseFM=yes&DocumentId="+data.FOLDER_ID+ "&transferId=" + data.TRANSFER_ID+"&DocumentCategory="+data.TYPE;
	        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
	    }
	    else 
	    {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}




function Retransfer()
{
	 localStorage['refreshWindow']='false';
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
            var sendtoInetgeratedamanat = is_sendtoInetgeratedamanat(data.TRANSFER_TO_DEPT);
        	if(  data.ISEXTERNAL == '1' && sendtoInetgeratedamanat != ''   ){
         		window.parent.ShowAlert('error', resources_Warning, resources_cantEditDocument);
                return;
        	}
            // skl - issue m328 ->
            if(data.ACCEPTED == '1' )
            {
            	Alert(resources_transferAlreadyAccepted);
                return;
            }
            var documentId = data.FOLDER_ID;
            var checkedOut = isCheckedOut(documentId);
            if(checkedOut == "1"){
                //Alert(resource_cantTransferCorrespondanceBczCheckOut+" - "+ data.REFERENCE_NUMBER);
                Alert(resource_cantTransferCorrespondanceBczCheckOut);
                return;
            }
            else
            {
//                alert(mode);
////              alert(data.IS_NEW);
	        	/*if(mode == 'Sent' && data.IS_NEW == 0)
	        	{
	        		Alert(resource_cantTransferCorrespondanceBczOpened);
	                return;
	        	}
	        	else
        		{*/
	                // skl - issue m328 <-
	                var isValid = true;
	                
	                /*if (data.LOCKEDBY  != ""  && data.LOCKEDBY !=null) 
	                {
	                    var receiverName = '';
	                        gctId = data.LOCKEDBY ;
//	                        receiverName = data.TransferReceivedByUser.FullName;
	                        if (gctId == "${se.usercode}" || gctId == $('#DelegatedUserGtIdHidden').val()) 
	                        {
	                            isValid = true;
	                        }
	                        else 
	                        {
	                         	if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
	                         	{
	                         		receiverName = data.LOCKEDNAME_AR;
	                         	}
	                         	else 
	                         	{
	                         		receiverName = data.LOCKEDNAME_EN;
	                         	}
	                        	// mfd - issue m351
	                            // Alert(resources_LockedBy + receiverName);
	                            Alert(resources_LockedBy + data.LOCKEDBY);
	                            return;
	                        }
	                } 
	                else 
	                {
	                    isValid = true;
	                }*/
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
	                    
	                    
	                    if (data.TRANSFER_PURPOSE != "29" && data.TRANSFER_TYPE != "CC") 
	                    {
	                        transferIds.push(data.TRANSFER_ID);
	                        var documentId = data.FOLDER_ID;
	                        documentIds.push(documentId);
	                        statusIds.push(data.TRANSFER_STATUS);
	                        var categoryId =data.TYPE;
	                        categoryIds.push(categoryId);
	                        //console.log(delegate);
	                    } 
	                    else 
	                    {
	                    	window.top.Alert(resource_CcCrAlert);
	                        return;
	                    }
	                }
	                
        		/*}*/
            }//skl - issue m328
        }
        var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&Mode='+$("#Mode").val()+'&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&DocumentCategoryId=' + categoryIds[0] + "&delegationGctId=" + delegate+"&isRetransfer=1&delegationDeptId="+delegateDept;
        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGridCoditioned);
    }
}

function SendCC()
{
	 localStorage['refreshWindow']='false';
	debugger;
	//GenerateTransferTemplate();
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
			/*if(data.ACCEPTED)
			{
				Alert(resources_transferAlreadyAccepted);
				return;
			}*/
			var documentId = data.FOLDER_ID;
			var checkedOut = isCheckedOut(documentId);
			if(checkedOut == "1"){
				//Alert(resource_cantTransferCorrespondanceBczCheckOut+" - "+ data.REFERENCE_NUMBER);
				Alert(resource_cantTransferCorrespondanceBczCheckOut);
				return;
			}
			else
			{
//                alert(mode);
////              alert(data.IS_NEW);
				/*if(mode == 'Sent' && data.IS_NEW == 0)
				{
					Alert(resource_cantTransferCorrespondanceBczOpened);
					return;
				}
				else
				{*/
					// skl - issue m328 <-
					var isValid = true;
					
					/*if (data.LOCKEDBY  != ""  && data.LOCKEDBY !=null) 
					{
						var receiverName = '';
						gctId = data.LOCKEDBY ;
//	                        receiverName = data.TransferReceivedByUser.FullName;
						if (gctId == "${se.usercode}" || gctId == $('#DelegatedUserGtIdHidden').val()) 
						{
							isValid = true;
						}
						else 
						{
							if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
							{
								receiverName = data.LOCKEDNAME_AR;
							}
							else 
							{
								receiverName = data.LOCKEDNAME_EN;
							}
							// mfd - issue m351
							// Alert(resources_LockedBy + receiverName);
							Alert(resources_LockedBy + data.LOCKEDBY);
							return;
						}
					} 
					else 
					{
						isValid = true;
					}*/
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
						
						transferIds.push(data.TRANSFER_ID);
						var documentId = data.FOLDER_ID;
						documentIds.push(documentId);
						statusIds.push(data.TRANSFER_STATUS);
						var categoryId =data.TYPE;
						categoryIds.push(categoryId);
						
						/*if (data.TRANSFER_PURPOSE != "29" && data.TRANSFER_TYPE != "CC") 
						{
							transferIds.push(data.TRANSFER_ID);
							var documentId = data.FOLDER_ID;
							documentIds.push(documentId);
							statusIds.push(data.TRANSFER_STATUS);
							var categoryId =data.TYPE;
							categoryIds.push(categoryId);
							//console.log(delegate);
						} 
						else 
						{
							window.top.Alert(resource_CcCrAlert);
							return;
						}*/
					}
					
				/*}*/
			}//skl - issue m328
		}
		var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&Mode=Sent&TransferAsCopy=no&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&DocumentCategoryId=' + categoryIds[0] + "&delegationGctId=" + delegate+"&isRetransfer=0&delegationDeptId="+delegateDept;
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGridCoditioned);
	}
}


function UpdateTransfer()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		var viewName = "CTS_TRANSFER";
		var currentDep = "${se.ctsDepartment}";
		if(selectedRow[0].TRANSFER_TO_DEPT == currentDep && selectedRow[0].TRANSFER_FROM_DEPT != currentDep)
		{
			viewName = "CTS_TRANSFER_INBOX";
		}
		
		window.top.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
				+ "CTS" + "&TableName=" + viewName + "&CSRFId=" + 
				"${CSRFId}"+ "&Code="+selectedRow[0].TRANSFER_ID+"&Mode=Update&HideToolbar=no&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}", false, false);
    }
}

function AddTask()
{
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		var url = "https://task.momra.gov.sa/Instructions/DataPages/NewDirective.aspx?DocumentID=" + selectedRow[0].FOLDER_ID;
		var win = window.open(url);
	}
}

function AddOrder()
{
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		var url = "https://task.momra.gov.sa/Instructions/DataPages/NewOrder.aspx?DocumentID=" + selectedRow[0].FOLDER_ID;
		var win = window.open(url);
	}
}

function GetTasks()
{
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		$.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'gettasks&documentId=' + selectedRow[0].FOLDER_ID,
	        cache: false,
	        type:"POST",
	        success:function(data)
	        {
	        	var output = tasks_title;
	        	for(var i=0; i<data.length; i++)
	        	{
	        		output += "\n" + data[i].text;
	        	}
	        	Alert(output);
	        }
			}).fail(function (xhr) {
	        Alert(resources_CallFailed);
	    });
	}
}

function GetOrders()
{
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		$.ajax({
			url: document.getElementById("ActionsUrlHidden").value + 'getorders&documentId=' + selectedRow[0].FOLDER_ID,
	        cache: false,
	        type:"POST",
	        success:function(data)
	        {
	        	var output = orders_title;
	        	for(var i=0; i<data.length; i++)
	        	{
	        		output += "\n" + data[i].text;
	        	}
	        	Alert(output);
	        }
			}).fail(function (xhr) {
	        Alert(resources_CallFailed);
	    });
	}
}

function FollowupCategoryType()
{
    var selectedRow = table.rows('.selected').data();
               
    if(selectedRow.length == 0 || selectedRow.length > 1)
    {
            window.top.Alert(resources_SelectOneRow);
    }
    else
    {
            window.top.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecordManager.htm&DBName="
                                                            + "CTS" + "&TableName=" + "CSFOLDER_FP"+ "&CSRFId=" + 
                                                            "${CSRFId}"+ "&Code="+selectedRow[0].FOLDER_ID+"&Mode=Update&HideToolbar=no&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}", false, false);
    }
}

function HoldDocument() 
{
	  var selectedRow = table.rows('.selected').data();
	  if (selectedRow.length == 1) 
	  {
		  debugger;
		  var accepted = selectedRow[0].ACCEPTED;
		  if(accepted)
		  {
			  var dept = selectedRow[0].TRANSFER_TO_DEPT;
			  var user = "${se.usercode}";
			  var folderId = selectedRow[0].FOLDER_ID;
			  
			  window.parent.messagePromptHold(resources_HoldConfirmation, resources_HoldConfirmation, "", function (comment) {
	              
				  var input = {
						  holdedByDept: dept,
						  holdedBy: user,
						  folderId: folderId,
						  comment: comment,
						  startDate: new Date()
					    };

				  var inputJson = JSON.stringify(input);
	        	  $.ajax({
	      			url: document.getElementById("ActionsUrlHidden").value + 'holdDocument',
	      	        cache: false,
	      	        type:"POST",
	      	        data: JSON.parse(inputJson),
	      	        processData: true,
	      	        success:function(output)
	      	        {
	      	        	if(output.HoldResult == true)
	      	        	{
	      	        		Alert(resources_SuccessfullySaved);
	      	        	}
	      	        	else
	      	        	{
	      	        		Alert(resources_CallFailed);
	      	        	}
	      	        	
	      	        	refreshGrid();
	      	        }
	      			}).fail(function (xhr) {
	      				Alert(resources_CallFailed);
	      			});
	          });
		  }
		  else
		  {
			  window.top.Alert(resources_documentNotAccepted);
		  }
	}
	else
	{
		  window.top.Alert(resources_SelectOneRow);
	}
}

function UnHoldDocument() 
{
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length == 1) 
	{
		var folderId = selectedRow[0].FOLDER_ID;
		window.parent.messagePromptHold(resources_unHoldConfirmation, resources_unHoldConfirmation, "", function (comment) {
			
			var input = {
					folderId: folderId,
					comment: comment
			};
			
			var inputJson = JSON.stringify(input);
			$.ajax({
				url: document.getElementById("ActionsUrlHidden").value + 'unholdDocument',
				cache: false,
				type:"POST",
				data: JSON.parse(inputJson),
				processData: true,
				success:function(output)
				{
					if(output.HoldResult == true)
					{
						Alert(resources_SuccessfullySaved);
					}
					else
					{
						Alert(resources_CallFailed);
					}
					
					refreshGrid();
				}
			}).fail(function (xhr) {
				Alert(resources_CallFailed);
			});
		});
	}
	else
	{
		window.top.Alert(resources_SelectOneRow);
	}
}

function AcceptIncomingYesser()
{
	var noOfRows = table.rows('.selected').data();
	
	if (noOfRows.length == 1) 
    {
		var folderId = noOfRows[0].FOLDER_ID;
//		alert(folderId);
		window.parent.ShowConfirmation(resources_reactivateCorrespondence, resources_reactivateCorrespondenceConfirmation, function () {	
			$.ajax({
	            url: document.getElementById("ActionsUrlHidden").value + 'acceptincomingyesser&documentId= '+folderId,
	            data:"",
	            cache: false,
	            type:"POST",
	            success:function(data)
	            {
	            	
		            refreshGrid();
		            window.top.RefreshTree();
	            }
				}).fail(function (xhr) {
	            Alert(resources_CallFailed);
	        });
		}, null, true);	
    }else{
    	window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function RejectIncomingYesser()
{
	var noOfRows = table.rows('.selected').data();
	
	if (noOfRows.length == 1) 
    {
		var folderId = noOfRows[0].FOLDER_ID;
		window.parent.messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
            if (inputValue !== false) 
            {
            	var data = {
            	        token: document.getElementById("TokenHidden").value,
            	        documentId: folderId,
            	        rejectedReason: inputValue
            	    };
            	var postedData = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: document.getElementById("ActionsUrlHidden").value + 'rejectincomingyesser&documentId= '+folderId,
                    data: JSON.parse(postedData),
                    processData: true,
                }).then(function () {
                    window.parent.sweetAlert.close();
                	window.parent.RefreshTree();
                	
                	refreshGrid();
                });
            }
        });
    }else{
    	window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function EditOutgoingYesser()
{
var noOfRows = table.rows('.selected').data();
	
	if (noOfRows.length == 1) 
    {
		var folderId = noOfRows[0].FOLDER_ID;
		
		window.parent.messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
            if (inputValue !== false) 
            {
            	var data = {
            	        token: document.getElementById("TokenHidden").value,
            	        documentId: folderId,
            	        rejectedReason: inputValue
            	    };
            	var postedData = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: document.getElementById("ActionsUrlHidden").value + 'rejectincomingyesser&documentId= '+folderId,
                    data: JSON.parse(postedData),
                    processData: true,
                }).then(function () {
                    window.parent.sweetAlert.close();
                	window.parent.RefreshTree();
                	
                	refreshGrid();
                });
            }
        });
    }else{
    	window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function SendOutgoingYesser()
{
var noOfRows = table.rows('.selected').data();
	
	if (noOfRows.length == 1) 
    {
		var folderId = noOfRows[0].FOLDER_ID;
		
		window.parent.ShowConfirmation(resources_reactivateCorrespondence, resources_reactivateCorrespondenceConfirmation, function (inputValue) {
            if (inputValue !== false) 
            {
            	var data = {
            	        token: document.getElementById("TokenHidden").value,
            	        documentId: folderId,
            	        rejectedReason: inputValue
            	    };
            	var postedData = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: document.getElementById("ActionsUrlHidden").value + 'sendoutgoingyesser&documentId= '+folderId,
                    data: JSON.parse(postedData),
                    processData: true,
                }).then(function () {
                    window.parent.sweetAlert.close();
                	window.parent.RefreshTree();
                	
                	refreshGrid();
                });
            }
        });
    }else{
    	window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function is_sendtoInetgeratedamanat(   val){
	debugger;
 	var alriyad_val = '7424';  
	var jeddi_val = '7497';  
	var maka_val = '7568';  
	var dmam_val = '7730';  
	var aseer_val = '7980';  
	var alhasa_val = '8020';  
	var multipleSelectedValues = '';  
 
	var amana =  false;  
 	  	if(val != null)
				{
					  			var inputValue_val = '';
 					   				switch(val) {
 					   				  case alriyad_val:
 					   					inputValue_val=resources_alriyad; 
 					   				    break;
 					   				  case jeddi_val:
 					   					inputValue_val=resources_jeddi; 	
 					   				    break;
 					   				  case maka_val:
 					   					inputValue_val=resources_maka; 	
 					   				    break;
 					   				  case dmam_val:
 					   					inputValue_val=resources_dmam; 	
 					   				    break;
 					   				  case aseer_val:
 					   					inputValue_val=resources_aseer; 	
 					   				    break;	
 					   				case alhasa_val:
 					   				inputValue_val=resources_alhasa;
					   				    break;
 					   				} 	
				}
	  	
	  	 
	  	return inputValue_val;
}

