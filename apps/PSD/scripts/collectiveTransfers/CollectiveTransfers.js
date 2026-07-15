var rownumber 	= 0;
var firstIndexRow = 0;
var fromWhere = GetQueryString('fromWhere')!=null?GetQueryString('fromWhere'):"";
var purposes = [];
var directResponsible   = [];
var deliveryType = [];
var physicalRecipient = [];
var priorities = [];
var transfersContacts = [];
var TransferRows = [];
var FavoritesSelectedIndexTable = [];
var Store = [];
var IsDuplicated = false;
var DuplicatedNames = [];
var transferId = "";
var documentId = "";
var CurrentAttachmentsId  = [];
var date;
var correspPrivacyLevel;
var isRetransfer  = 0;
var addedFolders = [];
var OriginalTransfer = 0;
var serviceType;
$(document).ready(function () 
{
	setDefaultHijriYear();
    $('#form1').show();
    BuildForm();
});

function interceptKey(e)
{
    var unicode=e.keyCode? e.keyCode : e.charCode;
    if(unicode == 13){
    	SearchHome();
    }
}

function SearchHome()
{
	 var userId = document.getElementById("TokenHidden").value;
	 var UserCode = document.getElementById("UserCode").value;
	    
	debugger;
	var where = " (isDocumentBelongToUser("+userId+",privacy,Folder_Id, '"+UserCode+"') = 1)";
	if(ValidateSearchClick()){
		if ($('#ReferenceNumberInput').val().trim() != '' && $('#YearInput').val().trim() != '') {
			searchedRefNb = $('#YearInput').val().trim() +'/'+$('#ReferenceNumberInput').val().trim();
			where += " and REFERENCE_NUMBER like '" + searchedRefNb + "'  OR (REFERENCE_NUMBER = '"+$('#ReferenceNumberInput').val().trim()+"' and YEAR = "+$('#YearInput').val().trim()+")";
		}
		
		if ($('#LabelInput').val().trim() != '') {
			if (where != '') {
				where += " and  LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
			} else {
				where = "LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
			}
		}
		
		if($('#YearInput').val().trim() !=""){
			if (where != '') {
				where += " and YEAR = " + $('#YearInput').val().trim() + " ";
			} else {
				where = " YEAR = " + $('#YearInput').val().trim() + " ";
			}
		}
		
		
	    if ($('#ExReferenceNumberInput').val() != '') {
	        if (where != '') {
	            where += " and  EXTERNAL_REFERENCE like '" + $('#ExReferenceNumberInput').val() + "'";
	        } else {
	            where = "EXTERNAL_REFERENCE like '%" + $('#ExReferenceNumberInput').val() + "%'";
	        }
	    }		
	    
	    var departments = "${se.ctsDepartments}";
		
		var prv = '${se.ctsMaxUserPrivacy}';
		if(prv=='')
			prv = '1';
		//${se.ctsUserSearchDepart}
		where +=" and TRANSFER_STATUS = 'Inbox' and TRANSFER_TYPE ='TO'  ";
				" AND (TRANSFER_FOLLOWUP = '0' or TRANSFER_FOLLOWUP IS NULL)";
//		var currentDep      = "${se.ctsUserSearchDepart}";
//		var currentDep      = "CTS_ROLE";
		
//		var incommingFilter = " TYPE = 'Incoming' and TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') and  (TRANSFER_TO_DEPT in(${se.ctsUserSearchDepart}) and COALESCE(privacy,'0') <= '"+prv+"' AND (TRANSFER_FOLLOWUP IS NULL OR TRANSFER_FOLLOWUP = '0')) ";
//		var internalFilter = " TYPE = 'Internal' and TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') and  (TRANSFER_TO_DEPT in(${se.ctsUserSearchDepart}) AND (TRANSFER_FOLLOWUP IS NULL OR TRANSFER_FOLLOWUP = '0') and COALESCE(privacy,'0')  <= '"+prv+"' )";
//		var OutgoingFilter = " TYPE = 'Outgoing' and TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') and (TRANSFER_TO_DEPT in(${se.ctsUserSearchDepart}) AND (TRANSFER_FOLLOWUP IS NULL OR TRANSFER_FOLLOWUP = '0') and COALESCE(privacy,'0')  <= '"+prv+"')";
//		where +=" and ("+incommingFilter+") or ("+internalFilter+") or ("+OutgoingFilter+")";
			document.getElementById("searchGrid").name= " AND "+where;
			//
		  var url = "ShowPageCustom?Template=apps/PSD/templates/collectiveTransfers/collectiveTransfersDataTable.html&NodeName=COLLECTIVE_GRID&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&disableHeaderWhere=true";
          document.getElementById("searchGrid").src=url;
		
		
	}
	else{Alert(resources_FillSearchCriteria);}
}

function setDefaultHijriYear(){
    var currentDateS = new Date();
    var day = currentDateS.getDate();
    var month = currentDateS.getMonth();
    var year = currentDateS.getFullYear();
    var hijriss = gregorianHijriConvert(day, month+1, year);
    searchYear = hijriss.year;
    $("#YearInput").val(hijriss.year);
}

function ValidateSearchClick() {
	if ($('#YearInput').val().trim() == '')
		{return false;}
	return true;
}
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

function BuildRow(data) {
	debugger;
	 	var folderId = data.FOLDER_ID ;
	 	var transferId = data.TRANSFER_ID ;
		var checkedOut = isCheckedOut(folderId);
		var refnumber = data.REFERENCE_NUMBER;
		 serviceType= data.SERVICE_TYPE;
        if(checkedOut == "1"){
            Alert(resource_cantTransferCorrespondanceBczCheckOut);
            return;
        }
        else
        {
        	 var isValid = true;
             /*if (data.LOCKEDBY  != ""  && data.LOCKEDBY !=null) 
             {
                 var receiverName = '';
                     gctId = data.LOCKEDBY ;
//                     receiverName = data.TransferReceivedByUser.FullName;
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
                 var accepted = data.ACCEPTED;
                 var accept = "true";
                 
                 if(accepted != 1)
             	 {
                 	accept = "false";
             	 }
                 
                 if(CheckIfDocumentExist(folderId))
                 {
            		 Alert(document_already_exist);
                     return;
                 }
                 
                 if(accept  == "true")
             	{
                	 buildRowFinal(folderId,transferId,refnumber);
             	}
                 else
             	{
                 	window.parent.ShowConfirmation(resources_ViewMode, resources_Accepted, function () {
                 			var transferIdss = [];
          			        transferIdss.push(transferId);
          			        var data = JSON.stringify(transferIdss);
          			    	$.ajax({
          			            url: document.getElementById("ActionsUrlHidden").value + 'accepttransfers&transferIds='+data,
          			            cache: false,
          			            type:"POST",
          			            success:function(datasuccess)
          			            {
          			            	buildRowFinal(folderId,transferId,refnumber);
          			            }
          						}).fail(function (xhr) {
          			            Alert(resources_CallFailed);
          			        });
                  }, null, true);
             	}
             }
             
        }

}
function transferToChange(selectedCombo)
{
//	var idRow;
//	var index;
//	
//	$('#TransferTable tbody').find('tr').each(function() {
//	    
//		idRow = this.id;
//        index =  idRow.split('_')[1]; 
//        $('#cmbToTransfer_'+index).select2().val(selectedCombo.value);
//	});
//	window.aa = selectedCombo;
//	alert(selectedCombo);
////	alert(selectedCombo.find(":selected").val());
//	alert(selectedCombo.value);
//	alert($('#cmbToTransfer_' + index).find(":selected").val())
	//cmbToTransfer_
}
function buildRowFinal(folderId,transferId,refNumber)
{
	
	var y = rownumber;
    rownumber = rownumber+1;
    
    var firstRowId =    $('#TransferTable').find(' tbody tr:first').attr('id');
    if (typeof firstRowId == "undefined") 
    {
    	firstIndexRow = y;
    }
    $('#TransferTable tbody').append('<tr title="'+y+'" id="trTransfer_' + y + '" class="UnderlineRow"><td style="display:none;"><input type="text" id="txtTransferId_' + y + '" value="" /></td><td style="display:none;"><input type="text"   id="txtFolderId_' + y + '" value="" /></td><td>'+refNumber+'</td><td><select id="cmbToTransfer_' + y + '" onChange="transferToChange(this)"></select></td><td><input type="checkbox" id="choPhysicalPaper_' + y + '" value="" /></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /></td><td><select id="cmbDirectResponsible_' + y + '"></select></td><td><select id="cmbDeliveryType_' + y + '"></select></td><td><select id="cmbPhysicalRecipient_' + y + '"></select></td><td><input type="text" id="txtAttachmentNb_' + y + '" value="" /></td><td><input type="text" id="txtFileNb_' + y + '" value="" /></td><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td></tr><input type="hidden"  id="cmbIsContact_' + y + '" /><input type="hidden"  id="cmbForGrouping_' + y + '" />');
    

    if(firstIndexRow == y)
    {
    	$('#cmbToTransfer_' + y + '').show;
    	FillContatsCombo(y);
    }
    else
    {
    	$('#cmbToTransfer_' + y + '').hide();
    }
    InitializeDatePickers();
    $('#txtFolderId_' + y).val(folderId);
    $('#txtTransferId_' + y).val(transferId);
    FillPurposeCombo('cmbPurposeTransfer_' + y);
	
    FillRemainingCombos(y);
    AddTransferEvents(y);
//    FillHiddenValues(y);//MHA
    //skl - issue m490 ->
	var userId= $('#TokenHidden').val();
    if(isHijriSelectedForUser(userId)){
        $('#txtDueDateTransfer_' + y).val(getHijriTodayDate());
    }
    else{
	//skl - issue m490 <-
    	$('#txtDueDateTransfer_' + y).val(getTodaysDate());//bea
    }//skl - issue m490
    
    addedFolders.push(folderId);

}

function FillPurposeCombo(name) {
    $('#' + name).select2({
        data: purposes
    });
    $('#' + name).select2("val", '2');
}


function BuildForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
    	puporse=[];
        purposes.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	 puporse = result[i].TextAr;
            
            if (result[i].Value !== 29) {
                purposes.push({ id: result[i].Value, text: puporse });
            }
        }
        
//       BuildFavoriteGrid();
    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getremainingcombos',
        async: false
    }).then(function (resultComb) {
    	physicalRecipient = [];
    	directResponsible   = [];
    	deliveryType = [];
    	
    	directResponsible.push({ id: '', text: " ", selected: true });
        for (var i = 0; i < resultComb.DirectResponsibles.length; i++) {
            var responsible = resultComb.DirectResponsibles[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	responsible = resultComb.DirectResponsibles[i].TextAr;
            directResponsible.push({ id: resultComb.DirectResponsibles[i].Value, text: responsible });
        }
        
        deliveryType.push({ id: '', text: " ", selected: true });
        for (var i = 0; i < resultComb.DeliveryTypes.length; i++) {
        	var delivery = resultComb.DeliveryTypes[i].Text;
        	if($("#LanguageHidden").val().toUpperCase()=="AR")
        		delivery = resultComb.DeliveryTypes[i].TextAr;
        	deliveryType.push({ id: resultComb.DeliveryTypes[i].Value, text: delivery });
        }
        
        physicalRecipient.push({ id: '', text: " ", selected: true });
        for (var i = 0; i < resultComb.PhysicalRecipients.length; i++) {
        	var recipient = resultComb.PhysicalRecipients[i].Text;
        	if($("#LanguageHidden").val().toUpperCase()=="AR")
        		recipient = resultComb.PhysicalRecipients[i].TextAr;
        	physicalRecipient.push({ id: resultComb.PhysicalRecipients[i].Value, text: recipient });
        }
    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
    	priorities = [];
    	priorities.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var priority = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	priority = result[i].TextAr;
            priorities.push({ id: result[i].Value, text: priority });
        }
        
//        BuildTransferGrid();
    });
}


function FillContatsCombo(index) {
	var url = document.getElementById("ActionsUrlHidden").value;
    if (GetQueryString('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'AddressBookAllInternalStructuresAndContacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbToTransfer_' + index).select2({
        data: []
    });
    $('#cmbToTransfer_' + index).select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStruCont ,
        dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: url,
            params: { contentType: 'application/json; charset=utf-8' },
            dataType: 'json',
            type:'POST',
            delay: 250,
            data: function (params) {
                var query = {
                  search: params.term,
                  page: params.page || 1
                } // Query parameters will be ?search=[term]&page=[page]
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
                // since we are using custom formatting functions we do not need to alter the remote JSON data
//            	transfersContacts.push({ id: '0', text: " ", selected: true });
                // bea - issue m225 ->
            	transfersContacts = [];
        		var delegationGctId = GetQueryString('delegationGctId');
        		// bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                    	// bea - issue m225
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                transfersContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping,genericId:result[i].Id ,branchId:result[i].branch_id});
        	            }
                   }
                }
            	
                return { results: transfersContacts };
            },
            cache: true
        }
    });
}

function FillRemainingCombos(index) {
    $('#cmbDirectResponsible_' + index).select2({
        data: directResponsible
    });
    
    $('#cmbDeliveryType_' + index).select2({
        data: deliveryType
    });
    
    $('#cmbPhysicalRecipient_' + index).select2({
        data: physicalRecipient
    });
	
	
}

function AddTransferEvents(index) 
{
}

function DeleteRow(buttonID, CanBeDeleted) 
{
        var currentIndex = parseInt(buttonID.split('_')[1]);
        var folderId = $('#txtFolderId_' + currentIndex).val();
            $('#trTransfer_' + currentIndex).remove();
            
        var firstRowId =    $('#TransferTable').find(' tbody tr:first').attr('id');
        if (typeof firstRowId !== "undefined") 
        {
        	firstIndexRow = firstRowId.split('_')[1];
        } 
        
        $('#cmbToTransfer_' + firstIndexRow + '').show;
        FillContatsCombo(firstIndexRow);
        
        debugger;
        var index = addedFolders.indexOf(folderId);
        if (index > -1) {
        	addedFolders.splice(index, 1);
        }
}

function OpenInstructions(id) {
    var index = id.split('_')[1];
    var url = 'ShowPage?Template=apps/ctsc/templates/Templates/InstructionsForm.html&UseFM=yes&ContactId=' + $('#ContactGcIdHidden').val() + '&Multi=True&Index=' + index;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 350, 250, "${tr.ChooseInstruction}", false, false);
}

function InitializeDatePickers() 
{
    InitializeDatePicker(calendarType, calendarLanguage, 1, date);
}

function ValidForm() {
	var isValid = true;
    Store = [];
    var index = 0;
    var currentBranchId = "${se.branch_id}";
    IsDuplicated = false;
    DuplicatedNames = [];
    var i;
    var rowLength = $('#TransferTable tbody').find('tr').length  > 0;
    var idRow;
    if (rowLength  > 0) {
    	//bea - issue m514
    	$('#TransferTable tbody').find('tr').each(function() {
    
    		idRow = this.id;
            index =  idRow.split('_')[1]; 
                if ($('#cmbToTransfer_' + firstIndexRow).find(":selected").val() != undefined && $('#txtDueDateTransfer_' + index).val() !== '' && $('#cmbToTransfer_' + firstIndexRow).find(":selected").val() !== '' && $('#cmbToTransfer_' + firstIndexRow).find(":selected").val() !== '0' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '0') {
//                    if (CheckIfContactExist($('#cmbToTransfer_' + index).find(":selected").val())) {
//                        IsDuplicated = true;
//                        DuplicatedNames.push($('#cmbToTransfer_' + index).find(":selected").text());
//                    }
                    //Bug: unable to send a correspondence from user to a specific user
                    //The parameter:, IsContact : $('#cmbIsContact_' + index).val() was undefined so the fix is applied by retreiving the selected value by the below expression:
                    //IsContact:$('#cmbToTransfer_'+ index).select2("data")[0].isContact
                  
                    
                    //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
                	var isContactVal =$('#cmbIsContact_' + index).val();
                    //if the user doesn't click on multiple transfer directly he choses from the dropdown
                    if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
                    {
                    	isContactVal = $('#cmbToTransfer_'+ firstIndexRow).select2("data")[0].isContact;
                    }
                    var isExternal =$('#cmbIsContact_' + index).val();
                    if(isExternal == '' || isExternal == undefined || isExternal == 'undefined')
                	{
                    	var isExternalVal =$('#cmbToTransfer_' + firstIndexRow).select2("data")[0].isExternal;
                    	if($('#cmbToTransfer_' + firstIndexRow).select2("data")[0].isExternal != null)
                    	{
                    		isExternalVal = $('#cmbToTransfer_' + firstIndexRow).select2("data")[0].isExternal;
                    	}
                    	else
                		{
                    		isExternalVal = 0
                		}
                	}
                    debugger;
                    var toBranchId = $('#cmbToTransfer_0').select2("data")[0].branchId;
                	var serviceArr=[20,201,202,203];
                	
                    if(((toBranchId != null && toBranchId !=currentBranchId)) && (correspPrivacyLevel >2 ||   $.inArray(serviceType, serviceArr)!==-1))
            		{
                		OriginalTransfer = 1 ;
                		Alert(resources_send_original_documents + ' , ' +resources_receive_original);//resources_receive_original
//                		Alert(resources_receive_original);
                		
            		}
                    Store.push({TransferId:$('#txtTransferId_' + index).val(),FolderId:$('#txtFolderId_' + index).val(), ToGctId: $('#cmbToTransfer_' + firstIndexRow).find(":selected").val(),PhysicPaper: $('#choPhysicalPaper_' + index).prop('checked'), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked'),IsContact:isContactVal,isExternal:isExternalVal , ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val(), DirectResponsibleId: $('#cmbDirectResponsible_' + index).find(":selected").val() , DeliveryTypeId: $('#cmbDeliveryType_' + index).find(":selected").val() , PhysicalRecipientId: $('#cmbPhysicalRecipient_' + index).find(":selected").val(), AttachmentNb: $('#txtAttachmentNb_' + index).val(), FileNb: $('#txtFileNb_' + index).val(), genericId :$('#cmbToTransfer_0').select2("data")[0].genericId ,OriginalTransfer:OriginalTransfer});
                    isValid =  true;
                } else {
               	 if ( $('#cmbToTransfer_' + firstIndexRow).find(":selected").val() == undefined || $('#cmbToTransfer_' + firstIndexRow).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
               	 else if($('#txtDueDateTransfer_' + index).val()==='')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
               	 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
               	isValid =  false;
                }
        })
    }
    return isValid;
    }

function SendTransfers() {
	debugger;
    if ($('#TransferTable tbody').find('tr').length == 0) {
        Alert("${tr.MustAddAtLeastOneTransfer}");
    } else if (ValidForm() === false) {
//        Alert("${tr.pleasefillmandatoryfields}");
    } else {
        if (IsDuplicated === true) {
            Alert("${tr.Duplication}" + DupblicatedNames.toString() + ']');
        } else {
        	window.parent.ShowMask();
        	$('#SendLi').css("display","none");
//        	$('#AddMultipleLi').css("display","none");
//        	$('#closedialogId').css("display","none");
        var commendStg  = 'multitransferswithstringdocumentids';
        var cced = true;
        var transfers = [];
        var receipientGctIds = [];
        var toCounter = 0;
        if (document.getElementById("DelegatedUserGtIdHidden").value !== '') {
            delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegateUser = "";
        }
        var delegateStructure;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value !== '') {
            delegateStructure = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
            delegateStructure = "";
        }
        
        
        var data = {};
        var postedData;
        for (var i = 0; i < Store.length; i++) {
        	transfers = [];
        	receipientGctIds = [];
            var gregorianDueDate = null;
            var dueDate = null;
            try {
                gregorianDueDate = convertDates(calendarType, 'gregorian', Store[i].DueDate.split("/")[2], Store[i].DueDate.split("/")[1], Store[i].DueDate.split("/")[0]);
                dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
            } catch (e) {
                Alert("${tr.InvalidDateFormat}");
                return false;
            }
            receipientGctIds.push(Store[i].ToGctId);
            dueDate.setDate(dueDate.getDate() + 1);
            
            var priority = 1;
            if(Store[i].PriorityId != null)
            {
            	priority = Store[i].PriorityId;
            }
            
            if(correspPrivacyLevel == null) correspPrivacyLevel = 1;
            
            	 transfers.push({
                     CCed: Store[i].CCed,
                     PublicComment: Store[i].PublicInstruction,
                     Comments: Store[i].Instruction,
                     TransferDueDate: dueDate.toMSJSON(),
                     Purpose: Store[i].PurposeId,
                     Priority: priority,
                     RecipientGctId: Store[i].ToGctId,
                     RecipientIsContact: Store[i].IsContact,
                     RecipientIsGroup : Store[i].ForGrouping,
                     PhysicPaper :Store[i].PhysicPaper,
                     OriginalTransfer:OriginalTransfer,
                     DirectResponsibleId: Store[i].DirectResponsibleId,
                     DeliveryTypeId: Store[i].DeliveryTypeId,
                     PhysicalRecipientId: Store[i].PhysicalRecipientId,
                     AttachmentNb: Store[i].AttachmentNb,
                     FileNb: Store[i].FileNb,
                     //JSA
                     correspPrivacyLevel: correspPrivacyLevel
                     ,genericId:Store[i].genericId
                 });
           
            
            
            if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                cced = false;
            }
            if (Store[i].CCed !== true)
            {
            	toCounter = toCounter+1;
            }
            
            var transferIds = Store[i].TransferId;// GetQueryString('TransferIds');
            var documentIds = Store[i].FolderId;//GetQueryString('DocumentIds');
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentIds;
            data.parentTransfer = transferIds;
            data.transfers = transfers;
            data.fromWhere = fromWhere;
            data.isRetransfer = 0;
            
            postedData = JSON.stringify(data);
            var mode = GetQueryString('Mode');
            var validCC = true;
            
            if(cced)
            {
            	if( mode == 'Sent')
            	{
            		if(isRetransfer == 1)
            		{
            			validCC = false;
            		}
            	}
            	else
            	{
            		validCC = false;
            	}
            }
            

            var requestUrl2 = document.getElementById("ActionsUrlHidden").value + commendStg;
                $.ajax({
                        type: "POST",
                        url: requestUrl2,
                        async: true,
                        data: {"data" : postedData },
                        processData: true,
                            success: function(retVal) {
                            	if(i ==  Store.length)
                            	{
                            		window.parent.HideMask();
                            		SearchHome();
                            		rownumber = 0;
                            		$('#TransferTable tbody').empty();
                            		addedFolders = [];
                            		Alert(resources_SuccessfullySaved);
                            	}
                        },
                            error: function(fail) {
                            window.parent.HideMask();
                            alert(fail);
                        }
                    });

        	}
        
        }
    }

}


function getHijriTodayDate()
{
    var date = new Date();
    var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
    var currentHijriStr = res.split("/")[0] + "/" + res.split("/")[1] + "/" + res.split("/")[2];
	
    return currentHijriStr;
}

function CheckIfDocumentExist(documentId) {
	debugger;
    for (var i = 0; i < addedFolders.length; i++) {
        if (addedFolders[i] === documentId) {
        	return true;
        }
    }
    return false;
}