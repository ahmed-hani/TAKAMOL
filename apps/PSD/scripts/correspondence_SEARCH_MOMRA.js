function acceptTransfer() 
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

function rejectedTransfer() 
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
		            url: document.getElementById("ActionsUrlHidden").value + 'rejecttransfers&transferIds='+data,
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
	        
	    } 
}

function refreshGrid()
{
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
}

function OpenSelectedSearch(obj)
{
	 var documentId;
	 documentId = obj.DKEY;
	 parent.showNewGrid(documentId);

}

function OpenSelected(obj)
{

	 var subject        = obj.LABEL;
	 var folderView     = obj.FolderView;
	 var templateView   = obj.TEMPLATE_VIEW
	 
	 if(templateView != undefined && templateView != "")
	 {
		 folderView = templateView;
	 }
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
	var accepted = obj.ACCEPTED;
	 checkAcceptedStatus(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted);
}

function checkAcceptedStatus(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted)
{
	if(accepted == 1)
	{
		OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted) 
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
			            	OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject,lockedBy,fromIcon,accepted) 
//			            }
//						}).fail(function (xhr) {
//			            Alert(resources_CallFailed);
//			        });
//			    } 
//        }, null, true);
	}
	

}



function OpenCTSDocument(documentId, transferId, statusId, categoryId, categoryName, transferto, locked, transferToContact, purposeId, isRead, transferType ,referenceNum, folderView, subject,lockedBy,fromIcon,accepted) 
{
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

	var url = "ShowPageCustom?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&ReferenceNumber=" +  referenceNum +"&mode="+mode+"&FolderView=" +  folderView + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&delegationDeptId=" + $('#DelegatedDeptIdHidden').val()+"&fromIcon="+fromIcon+"&transferType="+transferType+"&subject="+subject;   
	//  var url = "Templates/DocumentMainPage.html?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
	url += "&NodeId="+GetQueryString("NodeId");
    url += "&NodeName="+GetQueryString("NodeName");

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
    	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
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
        if(linkedViewMode=="True"){
            viewMode = 'True';
        }
        if(accepted != 1 && mode != 'Created')
    	{
        	viewMode = 'True';
    	}
        // mfd - issue m207 <-
        url += "&ViewMode=" + viewMode;
        //mfd - issue 181
        //window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        // mfd - issue m203 ->
        //window.parent.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false,refreshGrid);
        // mfd - issue m203 <-
    } 
    else 
    {
    	if(accepted != 1 || transferType == "CC")
    	{
    		url += "&ViewMode=true";
    	}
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
	        var url = "ShowPage?Template=apps/PSD/templates/DocumentVisualTracking.html&UseFM=yes&DocumentId="+data.FOLDER_ID+ "&transferId=" + data.TRANSFER_ID;
	        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
	    }
	    else 
	    {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}




function Retransfer()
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
            if(data.ACCEPTED)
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
	                var isValid = false;
	                
	                if (data.LOCKEDBY  != ""  && data.LOCKEDBY !=null) 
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
	                }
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
        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGrid);
    }
}

function SendCC()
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
		var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&Mode='+$("#Mode").val()+'&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&DocumentCategoryId=' + categoryIds[0] + "&delegationGctId=" + delegate+"&isRetransfer=0&delegationDeptId="+delegateDept;
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, "${tr.MultipleTransfer}", false, false ,refreshGrid);
	}
}


function PrintBarcodeDocument()
{
	var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
    	var comboxHtml = "<select id='barcodeTemplateCombo'>" +
		"<option value='Main' selected>" + resources_MainBarcode + "</option>" +
		"<option value='Private'>" + resources_PrivateBarcode + "</option>" +
	"</select>"

			window.parent.selectPromptGeneric(resources_ChooseBarcodeTemplate, comboxHtml, function (inputValue) {
			if("Private" == inputValue)
			{
				var data = table.rows('.selected').data()[0];
		    	var paramNames="folderId";
		        var paramValues=data.DKEY;
				var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=Barcode_Private_Dash&paramNames="+paramNames+"&paramValues="+paramValues;
				window.open(url);
			}
			else
			{
				var data = table.rows('.selected').data()[0];
		    	var paramNames="folderId,branchId";
		        var paramValues=data.DKEY + "," + "${se.branch_id}";
				var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=BarcodeMainDashboard&paramNames="+paramNames+"&paramValues="+paramValues;
				window.open(url);
			}
			},null,'barcodeTemplateCombo');
	}
    	
    	
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function printInternalreview()
{
	debugger;
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].DKEY;
		 
        var reportName = "internalreview";
         
        
		/*window.parent.selectPrompt("resources_ChooseFileFormat",
						"",
						function(inputValue) {*/
							var paramNames = "folderId";
							var paramValues = folderId;
							var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
									+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="
									+ paramNames + "&paramValues="
									+ paramValues;
							window.open(url);
						/*});*/

	} 
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}

}

function printTransfer_memo()
{
	debugger;
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].DKEY;
		 
        var reportName = "transfer_memo";
         
        
		 
        var reportName = "transfer_memo";
    	var paramNames = "folderId";
		var paramValues = folderId;
    	var comboxHtml = "<select id='transfer_memoTemplateCombo'>" +
		"<option value='transfer_memo_1' selected>" + resources_Transfer_Memo_1 + "</option>" +
		"<option value='transfer_memo_2'>" + resources_Transfer_Memo_2 + "</option>" +
		"<option value='transfer_memo_3'>" + resources_Transfer_Memo_3 + "</option>" +
		"<option value='transfer_memo_4'>" + resources_Transfer_Memo_4 + "</option>" +
		"<option value='transfer_memo_5'>" + resources_Transfer_Memo_5 + "</option>" +
	"</select>"

			window.parent.selectPromptGeneric(resources_ChooseTransfer_Memo, comboxHtml, function (inputValue) {
				debugger;
 			 
				switch(inputValue) {
				  case "transfer_memo_1":
					  reportName = "transfer_memo";
				    break;
				  case "transfer_memo_2":
					  reportName = "transfer_memo_2";
				    break;
				  case "transfer_memo_3":
					  reportName = "transfer_memo_3";
				    break;
				  case "transfer_memo_4":
					  reportName = "transfer_memo_4";
				    break;
				  case "transfer_memo_5":
					  reportName = "transfer_memo_5";
				    break;				    
				}
			
			var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
				+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="
				+ paramNames + "&paramValues="
				+ paramValues;
			window.open(url);
			},null,'transfer_memoTemplateCombo');
	}
    	
    	
    else 
    {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function reviewCard()
{
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].DKEY;
		
		var date = new Date();
        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
        var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];;
		
        var reportName = "reviewCard";
        if(selectedRows[0].TYPE_ID == 'Outgoing')
        {
        	reportName += "_out";
        }
        else
        {
        	if(selectedRows[0].TYPE_ID == 'Internal')
            {
            	reportName += "_int";
            }
        }
        
		/*window.parent.selectPrompt("resources_ChooseFileFormat",
						"",
						function(inputValue) {*/
							var paramNames = "folderCode,link,currentHijriDate";
							var paramValues = folderId+ ","+link + "," + currentHijriStr;
							var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
									+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="
									+ paramNames + "&paramValues="
									+ paramValues;
							window.open(url);
						/*});*/

	} 
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}

}

function VisualTrackingReportDash()
{
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].DKEY;
		  var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var currentHijriStr = res;
		var paramNames = "transferIds,folderIds,username,depName,fullName,currentHijriDate";
		var paramValues = transferId+ ","+ folderId + "," + document.getElementById("ContactGcIdHidden").value+","+"${se.ctsDepartment_ar}" + "," + "${se.ctsUserFullName}" + "," + currentHijriStr;
			
		var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
				+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=VisualTrackingReport&paramNames="
				+ paramNames + "&paramValues="
				+ paramValues;
		window.open(url);
		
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
        var url = showPage +"Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + (data.DKEY==undefined?data.FOLDER_ID:data.DKEY)+"&DocumentCategory="+data.TYPE_ID;
        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
    }
    else 
    {
        window.top.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function EditPhoneNumber()
{
	var selectedRow = table.rows('.selected').data();
		
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		window.top.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
				+ "CTS" + "&TableName=" + "CSFOLDER_ADMINSTRATIVE_COMM"+ "&CSRFId=" + 
				"${CSRFId}"+ "&Code="+selectedRow[0].DKEY+"&Mode=Update&HideToolbar=no&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}", false, false);
    }
}

function OpenUsersTransferDialog()
{
	
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length >= 1) {
		var role = selectedRow[0].TRANSFER_FROM_DEPT_ID;
		var selectedUser = selectedRow[0].TRANSFER_TO;
//		alert( JSON.stringify(selectedRow[0]));
		
		 var fldrId = [];
		 for (var i = 0; i < selectedRow.length; i++) {
			fldrId.push(selectedRow[i].FOLDER_ID);
		 }

			window.parent.parent.selectUsersByRoleWithoutSelectedUser(
					resources_Transfere_To,
					function(inputValue) {			
						var data = JSON.stringify({
							roleId : role,
							selectedUser : selectedRow[0].TRANSFER_TO,
							folderId : fldrId.join(","),
							takenUser : inputValue
						});
						var url = "CTSC?C=transactionassignmentto";
						CallWebMethod(
							url, 
							data, 
							function(data) {
								if (data.STATUS == 'ERROR') {
									alert(data.MESSAGE);
								} 
								else {
									   window.parent.CloseDialog();
	                                     window.parent.parent.CloseDialog();
									RefreshGrid();
								}
							}, 
							function(error) {}, 
							false);
					},
					null,
					role,
					selectedUser);
		} else {
			window.parent.ShowAlert('error', resources_Warning,
					resources_SelectOneRow);
		}

}



function selectUsersByRoleWithoutSelectedUser(title, confirmFunction, cancelFunction,selectedRole,selectedUser) {
	
debugger;
	
    var htmlCategory = "";
    var text = resources_allSentAndClosedTransferWouldSentTo;
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getUsersByRoleWithoutSelectedUser&roleId=' + document.getElementById("UserDefaultDepartment").value + '&selectedUser=' + selectedUser,
        async: false,
        data:JSON.parse(data)
    }).then(function (result) {
        if(result.hasOtherRole==false){
            text = resources_allSentAndClosedAndInboxTransferWouldSentTo;
        }
        for (var i = 0; i < result.userslist.length; i++) {
            htmlCategory += '<option value="'+ result.userslist[i].userdkey+'">' + result.userslist[i].firstname_ar+'</option>';
        }
    });
    swal({
        title: title,
        html:true,
        text: "<p style='display: block;'>"+text+"</p>" +
                "<select id='userList' class='description-sweet-alert'><option value='0'>---</option>"+htmlCategory+"</select>",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        hideShowIframIeIssue("false");
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }else{
            var resVal = "";
            if($('#userList').val()!="0"){
                resVal = $('#userList').val();
                confirmFunction(resVal);
                sweetAlert.close();
            }
        }
    });
    
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
        }
        else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
    hideShowIframIeIssue("true");
}








//function OpenUsersTransferDialog()
//{
//	var formData = {};

//	
//	var selectedRow = table.rows('.selected').data();
//	alert(selectedRow.length);
//	if(selectedRow.length > 0){
//		for (var i = 0; i < selectedRow.length; i++) {
//			var data = table.rows('.selected').data()[0];
//			var transfers = [];
//			 transfers.push({
//                 folderId: selectedRow[i].FOLDER_ID ,
//                 dkey:selectedRow[i].DKEY,
//                 type:selectedRow[i].TYPE_ID
//             });
//			
//			
//			alert("inside "+data.FOLDER_ID);
//			alert("DKEY  "+data.DKEY);
//			alert("TYPE_ID  "+data.TYPE_ID);
//		}
//	}
////	Transfer() ;
//}


function Transfer() 
{
	var formData = {};
//  	 if(!processData(formData)) return;
  	formData.folderId = document.getElementById("FolderId").value;
  	var data = {};
  	data.form = formData;
	parent.window.ShowMask();
        $.ajax({
            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
            url         : 'CTSC?C=registerupdateddocument', // the url where we want to POST
            data        : JSON.stringify(data), // our data object
            dataType    : 'json', // what type of data do we expect back from the server
             encode          : true,
             contentType: 'application/json; charset=utf-8' 
        }).then(function (data) {
        	
        	var url = showPage+ 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName='+ GetQueryString('FrameName') + '&DocumentIds='+ document.getElementById("FolderId").value + '&TransferIds='
			+ document.getElementById("TransferIdHidden").value+'&StatusIds='
			+ $('#StatusIdHidden').val() + '&DocumentCategoryId='
			+ $('#DocumentCatgeoryHidden').val() + "&delegationGctId="
			+ $('#DelegatedUserGtIdHidden').val();
        	parent.window.HideMask();
        	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 1200, 520, resources_MultipleTransfer, false, false,null);
        }).fail(function (xhr) {
           // Alert(resources_CallFailed);
        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	        Alert(node.innerHTML);
        });
}	



function SendDocumentToFollowup()
{
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.top.Alert(resources_SelectOneRow);
	}
	else
	{
		window.parent.ShowConfirmation(resources_ViewMode, resources_DoYouWantToContinue, function () {
			var documentId = selectedRow[0].DKEY;
			var user = "${se.usercode}";
			var department = "12";
			$.ajax({
	            url: document.getElementById("ActionsUrlHidden").value + 'senddocumenttofollowup&documentId='+documentId + '&user=' + user + '&department=' + department,
	            cache: false,
	            type:"POST",
	            success:function(data)
	            {	
	            	Alert(resources_SuccessfullySaved);
		            refreshGrid();
	            }
				}).fail(function (xhr) {
					Alert(resources_CallFailed);
				});
        }, null, true);
    }
}
/**
 * CREATED BY ABUGHAZALEH 2/6/2020
 * */

function AddToUserFav(){
	

	  var selectedRow = table.rows('.selected').data();
		if(selectedRow.length == 0 || selectedRow.length > 1)
		{
			window.top.Alert(resources_SelectOneRow);
		}
		else{
	        var transferIds = '';
	        for (var i = 0; i < selectedRow.length; i++)
	        {
	        	if(selectedRow.length == (i+1) ){
	        		transferIds += selectedRow[i].DKEY;
	        	}else{
	        		
	        		transferIds += selectedRow[i].DKEY+","; 
	        	}
	        	
	        }
	        console.log(document.getElementById("ActionsUrlHidden").value + 'addtouserfav');
	        console.log(selectedRow);
	      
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
	  
	        
	    }
}