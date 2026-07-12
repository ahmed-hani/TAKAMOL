var purposes = [];
var priorities = [];
var privacies=[];
var transfersContacts = [];
var TransferRows = [];
var FavoritesSelectedIndexTable = [];
var Store = [];
var x = 0;
var IsDuplicated = false;
var DuplicatedNames = [];
var transferId = "";
var documentId = "";
var CurrentAttachmentsId  = [];
var date;
var correspPrivacyLevel;
var isRetransfer  = 0;
var bookmarkId="";
var attachmentId="";
var managerId="";
$(document).ready(function () {
	debugger;
	  $('#Li_CreateReply').siblings().removeClass("active");
      $('#Li_CreateReply').addClass("active");
      $('#ReplyContainer').show();
      $('#tb_ReplyActions').show();
  
    HideMask();
    //$("#imgDownAdd").attr("src", $("#imgDownAdd").attr("src").replace("{StyleFolderName}", imagePath));

//    setTimeout(function () {
//
//        $("#cmbToTransfer_0").select2('open');
//
//    }, 1000);
        transferId = GetQueryString("TransferIds");
        documentId = GetQueryString("DocumentIds");
   
    debugger
    if(GetQueryString('DocumentCategoryId')=="Internal_Draft"){
        dynamicTemplate();
    }
    dynamicTemplate();
});

 
function BuildReplyGrid() {

    showGeneralMask();


     
       FillPriorityCombo('replyPriority');
        FillPrivacyCombo('replyPrivacy');
        
        
        FillContatsCombo("replyTarget");
    	FillContatsCombo("replySending");
    	FillContatsCombo("replycc");
    	
       /* 
        if(GetQueryString("DocumentCategoryId")=="Incoming"){
        	
        	FillContatsCombo("replyTarget");
             FillExternalCombo("replySending");
             
          
             
        }else  if(GetQueryString("DocumentCategoryId")=="Outgoing"){
        	
        	FillExternalCombo("replyTarget");
        	FillContatsCombo("replySending");
             
        }else  if(GetQueryString("DocumentCategoryId")=="Internal"){
        	
        	FillContatsCombo("replyTarget");
        	FillContatsCombo("replySending");
             
        }*/
       
        
        //bea - PI
        hideGeneralMask();
//    });
}
function getTargetOnChange(selc){
	
	
	//alert(selc.value);
	

}

function getSenderOnChange(selc){
	
	
	
	

	if(selc.value!=""){
	
		
		 if ($('#replyManager').data('select2')) {
			   $('#replyManager').select2('destroy');
			   $('#replyManager').empty();
			 }
		FillManagerCombo(selc.value);

	
	}
	
}

 
function FillPurposeCombo(name) {
    //$('#' + name).scombobox({
    //    data: purposes,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});

    $('#' + name).select2({
        data: purposes
    });
    $('#' + name).val(13);
    $('#' + name).trigger('change.select2');
}

function FillManagerCombo(roleId){
	
	
	
	   $.ajax({
           url: document.getElementById("ActionsUrlHidden").value + 'getUsersByRole&token=' + document.getElementById("TokenHidden").value+'&roleId='+roleId  
       }).then(function (result) {
    	   
    	  
       debugger;
       
       var usersList= result.userslist;
       var usersArray=[];
       for(var i=0;i<usersList.length;i++){
    	   
    	   var jsonn={};
    	   
    	   jsonn.id=usersList[i].userdkey;
    	   jsonn.text=usersList[i].firstname_ar;
    	   
    	   usersArray.push(jsonn);
    	   
       }
      
       $('#replyManager').select2({
           data: usersArray
       });
       
       debugger
       
       if(managerId!=""){
    	   
        	$('#replyManager').val(managerId);
    	    $('#replyManager').trigger('change.select2');
       }
       
       });
	
	
}

function FillPriorityCombo(name) {
    //$('#' + name).scombobox({
    //    data: purposes,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});
   
    $('#' + name).select2({
        data: priorities
    });
    
  $('#' + name).val(1);
  $('#' + name).trigger('change.select2');
}

function FillPrivacyCombo(name) {
    //$('#' + name).scombobox({
    //    data: purposes,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});
    
    $('#' + name).select2({
        data: privacies
    });
    
    $('#' + name).val(1);
    $('#' + name).trigger('change.select2');
}

function FillContatsCombo(index) {
    //$('#cmbToTransfer_' + index).scombobox({
    //    data: transfersContacts,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});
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
//              transfersContacts.push({ id: '0', text: " ", selected: true });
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
                            transfersContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                        }
                   }
                }
                
                return { results: transfersContacts };
            },
//            error: function() {
//               alert("error fetching data"); 
//            },
            cache: true
        }
    });
}



function FillExternalCombo(index) {
	
    //$('#cmbToTransfer_' + index).scombobox({
    //    data: transfersContacts,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
    	sendingURL += 'externalorganizations';
    sendingURL += '&token=' + document.getElementById("TokenHidden").value;
    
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
            url: sendingURL,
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
        		// bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
        	                transfersContacts.push({ id: result[i].id, text: result[i].name + " - " + result[i].id  , isExternal: result[i].isExternal.toString()});
                }
                return { results: transfersContacts };
            },
//            error: function() {
//               alert("error fetching data"); 
//            },
            cache: true
        }
    });
}


function FillHiddenValues(index){
/*  alert(JSON.stringify(transfersContacts))
    $('#cmbIsContact_' + index).val();
    $('#cmbIsContact_' + index).val();*/

}

//function 

function BuildFavoriteGrid() {
    var url = document.getElementById("ActionsUrlHidden").value + "GetFavorites";
    var data = JSON.stringify({
        token: document.getElementById('TokenHidden').value

    });
    CallWebMethod(url, data, function (retVal) {
        var rslt = retVal.GetFavoritesResult;
        $("#FavoriteTable tbody").html('');
        FavoritesSelectedIndexTable = [];
        for (var i = 0; i < rslt.length; i++) {
            var gctId = '';
            var name = '';
            if (rslt[i].GctId !== null && rslt[i].GctId !== undefined) {
                gctId = rslt[i].GctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].FirstNameAr + ' ' + rslt[i].LastNameAr;
                } else {
                    name = rslt[i].FirstName + ' ' + rslt[i].LastName;
                }
            } else {
                gctId = rslt[i].StructureGctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].StructureNameAr;
                } else {
                    name = rslt[i].StructureName;
                }
            }

            $('#FavoriteTable tbody').append('<tr id="trFavorite_' + i + '" class="UnderlineRow"><td><input name="checkbox" type="checkbox" id="cho_' + i + '"></td><td class="body Hidden"><input type="text" class=""  id="txtGctIdFavorite_' + i + '" value="' + gctId + '" /></td><td class="body"><input type="text"    value="' + name + '" readonly/></td><td><input type="text" class="input calendarPicker"  id="txtDueDateFavorite_' + i + '" value="" /></td><td><select id="cmbPurposeFavorite_' + i + '"></select></td><td><input type="text" id="txtInstructionFavorite_' + i + '" value="" /></td><td><input type="checkbox" id="choPublicInstructionFavorite_' + i + '" value="" /></td><td><input type="checkbox" id="choCcedFavorite_' + i + '" value="" /></td></tr><input type="hidden"  id="cmbIsContact_' + i + '" /><input type="hidden"  id="cmbForGrouping_' + i + '" />');
            FillPurposeCombo('cmbPurposeFavorite_' + i);
        }
         AddFavoriteEvents();
    }, function (fail) {

    });
}

 
 

 
function DeleteRow(buttonID, CanBeDeleted) {
    if ($('#TransferTable tr:visible').length > 1) {
        var currentIndex = parseInt(buttonID.split('_')[1]);
        if (currentIndex !== x) {
            $('#trTransfer_' + currentIndex).hide();
            TransferRows[currentIndex].deleted = true;
        }
    }
}

 
 
 
function ValidForm() {
    Store = [];
    var index = 0;
    IsDuplicated = false;
    DuplicatedNames = [];
    var i;
    debugger
    if (FavoritesSelectedIndexTable.length > 0) {
        for (i = 0; i < FavoritesSelectedIndexTable.length; i++) {
            index = FavoritesSelectedIndexTable[i];
         
            //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
            var isContactVal =$('#cmbIsContact_' + index).val();
            //if the user doesn't click on multiple transfer directly he choses from the dropdown
            if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
            {
                isContactVal = $('#cmbToTransfer_'+ index).select2("data")[0].isContact;
            }
            
            if ($('#txtDueDateFavorite_' + index).val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '0') {
                Store.push({ ToGctId: $('#txtGctIdFavorite_' + index).val(), DueDate: $('#txtDueDateFavorite_' + index).val(), PurposeId: $('#cmbPurposeFavorite_' + index).find(":selected").val(), Instruction: $('#txtInstructionFavorite_' + index).val(), PublicInstruction: $('#choPublicInstructionFavorite_' + index).prop('checked'), CCed: $('#choCcedFavorite_' + index).prop('checked') , IsContact:isContactVal, ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val(), GroupName: $('#txtGroupName_' + index).val()  });
            } else {
                 if ($('#cmbToTransfer_' + index).find(":selected").val()==='0')
                     Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
                 else if($('#txtDueDateTransfer_' + index).val()===''){
                     Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
                 }
                 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
                     Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
                return false;
            }
        }
    }
    if (TransferRows.length - 1 > 0) {
        //bea - issue m514
        for (i = 0; i < TransferRows.length - 1; i++) {
    
//      for (i = 1; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
                    // without duedate
                if ((($('#txtDueDateTransfer_' + index).val() !== '') || ($('#txtDueDateTransfer_' + index).val()==='' && date=='')) && $('#cmbToTransfer_' + index).find(":selected").val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '0' && $('#cmbToTransfer_' + index).find(":selected").val() !== undefined && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '0') 
                {
                    if (CheckIfContactExist($('#cmbToTransfer_' + index).find(":selected").val())) {
                        IsDuplicated = true;
                        DuplicatedNames.push($('#cmbToTransfer_' + index).find(":selected").text());
                    }
                    //Bug: unable to send a correspondence from user to a specific user
                    //The parameter:, IsContact : $('#cmbIsContact_' + index).val() was undefined so the fix is applied by retreiving the selected value by the below expression:
                    //IsContact:$('#cmbToTransfer_'+ index).select2("data")[0].isContact
                  
                    
                    //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
                    var isContactVal =$('#cmbIsContact_' + index).val();
                    //if the user doesn't click on multiple transfer directly he choses from the dropdown
                    if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
                    {
                        isContactVal = $('#cmbToTransfer_'+ index).select2("data")[0].isContact;
                    }
                    
                    var isExternal =$('#cmbIsContact_' + index).val();
                    if(isExternal == '' || isExternal == undefined || isExternal == 'undefined')
                	{
                    	var isExternalVal =$('#cmbToTransfer_' + index).select2("data")[0].isExternal;
                    	if($('#cmbToTransfer_' + index).select2("data")[0].isExternal != null)
                    	{
                    		isExternalVal = $('#cmbToTransfer_' + index).select2("data")[0].isExternal;
                    	}
                    	else
                		{
                    		isExternalVal = 0;
                		}
                	}
                    
                    // without duedate
                    if(date==""){
                       Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val(), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked'),IsContact:isContactVal ,isExternal:isExternalVal, ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val(), GroupName: $('#txtGroupName_' + index).val()  });
                    }else{
                        Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val(), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked'),IsContact:isContactVal ,isExternal:isExternalVal, ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val(), GroupName: $('#txtGroupName_' + index).val()  });
                    }
                } else {
                 if ($('#cmbToTransfer_' + index).find(":selected").val()==='0' || $('#cmbToTransfer_' + index).find(":selected").val()==undefined)
                     Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
                 else if($('#txtDueDateTransfer_' + index).val()==='')
                     Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
                 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
                     Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
                    return false;
                }
            }
        }
    }
    return true;
    }

function CheckIfContactExist(gctId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].ToGctId === gctId) {
    return true;
}
    }
    return false;
}

function DoMultiTransfer(postedData) {
    var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    CallWebMethod(requestUrl, postedData, function (retVal) {
        window.parent.HideMask();
        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
            window.parent.parent.RefreshTree();
            if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
                window.parent.parent.frames[GetQueryString('FrameName')].RebuildGrid();
            }
            //window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
        } else {
            Alert(retVal.MultiTransfersWithMovingFillingPlanResult
                .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
        }
    }, function (fail) {
        window.parent.HideMask();
        alert(fail);
    });

}
//aaa issue -> m240
function changeNodeCounterInDelegationTree() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
        // cache: false 
    }).then(function (contacts) {
        for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
             var delegatedId = contacts[contactsIndex].GctId;
             window.parent.parent.RefreshDelegationTree(delegatedId,$("#delegatedDeprtmentHidden").val());
        }
    });
}
// aaa issue m240 <-

 
 
function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) 
{
    var DelegatedUserGtIdHidden   = "";
    var DelegatedDeptIdHidden = "";
    if($('#DelegatedUserGtIdHidden').val() != "")
    {
        DelegatedUserGtIdHidden   = $('#DelegatedUserGtIdHidden').val();
        DelegatedDeptIdHidden = $('#DelegatedDeptIdHidden').val();
    }
    
    var url = showPage + 'Templates/AddressbookTreeTransfer.html&UseFM=yes&FrameName=' + window.name + '&ShowContact=' + showContact +'&DelegatedUserGtIdHidden='+DelegatedUserGtIdHidden+'&DelegatedDeptIdHidden='+DelegatedDeptIdHidden+ '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true&DocumentCategoryId=' + GetQueryString("CategoryId", "") + '&isTransferMultipleForm=true';
    OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, "${tr.AddressBook}", false, false);
}

function BuildGridMultiple(checked_ids, isDelegationSelection, Store) {
    var names = '';
    var ids = '';
    var r = '';
//    var today = new Date();
//    var dd = today.getDate();
//    var mm = today.getMonth() + 1; //January is 0!
//    var yyyy = today.getFullYear();
//
//    if (dd < 10) {
//        dd = '0' + dd
//    }
//
//    if (mm < 10) {
//        mm = '0' + mm
//    }
//    today = dd + '/' + mm + '/' + yyyy;
    
    for (var i = 0; i < checked_ids.length; i++) {

        
        var currentObj = null;

        if (isDelegationSelection) {
            currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i].split('_')[1]; });
        } else  
        {
            currentObj = $.grep(Store, function (e) {
            	
                if(e.IsContact== "true")
                { 
                	debugger
                     return e.Id == checked_ids[i];// e.GctId ==checked_ids[i].split('_')[1]; 
                }else
                {
                    return e.GctId == checked_ids[i];
                }  
            });
        }
     
        ids = currentObj[0].GctId; //Store[SelectedIndex[i]].GctId;
        names = currentObj[0].Name;
        sisContact= currentObj[0].IsContact;
        sforGrouping= currentObj[0].ForGrouping;
        var trId = $('#TransferTable tr:last').attr('id');
        var id = trId.split("_")[1];
        BuildRow(id);
        //$("#cmbToTransfer_" + id).scombobox('val', ids);
        
//        $("#cmbToTransfer_" + id).select2({
//            data: [{ id: ids, text: names   , isContact: sisContact , forGrouping : sforGrouping}]
//        });
        
//      $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
        var option = new Option(names, ids, true, true);
        $("#cmbToTransfer_" + id).append(option).trigger('change');
        
//        $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
//        $("#txtDueDateTransfer_" + id).val(today);
        
        var userId= $('#TokenHidden').val();
        if(date!=""){
        	  if(isHijriSelectedForUser(userId) || "${se.ctsShowHijri}" == "both"){
                $('#txtDueDateTransfer_' + id).val(getHijriTodayDate());
            }
            else{
            //skl - issue m490 <-
                $('#txtDueDateTransfer_' + id).val(getTodaysDate());//bea
            }//skl - issue m490
        }
        $("#cmbIsContact_" + id).val(currentObj[0].IsContact);
        $("#cmbForGrouping_" + id).val(currentObj[0].ForGrouping);
    }
}

/**
 * JMS
 * BuildTransferGridFrom favorite Grid
 * @param checked_ids
 * @param isDelegationSelection
 * @param Store
 */
function buildTransferGridFromFavorite(isDelegationSelection, selectedRows,groupFilter) {
    var names = '';
    var ids = '';
    var r = '';
    var today = new Date();
    var dd = today.getDate();
    var mm = today.getMonth() + 1; //January is 0!
    var yyyy = today.getFullYear();

    if (dd < 10) {
        dd = '0' + dd;
    }

    if (mm < 10) {
        mm = '0' + mm;
    }
    today = dd + '/' + mm + '/' + yyyy;
    for (var i = 0; i < selectedRows.length; i++) {
        ids = selectedRows[i].GCTID; //Store[SelectedIndex[i]].GctId;
        names = selectedRows[i].FULLNAME;
        var trId = $('#TransferTable tr:last').attr('id');
        var id = trId.split("_")[1];
        BuildRow(id);
        //$("#cmbToTransfer_" + id).scombobox('val', ids);
        var option = new Option(names, ids, true, true);
        $("#cmbToTransfer_" + id).append(option).trigger('change');
        
//        $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
        $("#txtDueDateTransfer_" + id).val(today);
        $("#cmbIsContact_" + id).val(selectedRows[i].ISCONTACT);
        $("#cmbForGrouping_" + id).val(selectedRows[i].FORGROUPING);
        $("#txtGroupName_" + id).val(groupFilter);
        
    }
}

function SetPurposeForAll() {
    var purposeTransfer = $("#purposeTransfer").select2().val();//.scombobox('val');
    if (TransferRows.length - 1 > 0) {
        for (i = 0; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
                 try {
                     $('#cmbPurposeTransfer_' + index).select2().val(purposeTransfer).trigger("change");
                 } catch (e) {

                 }
              //  $('#cmbPurposeTransfer_' + index).select2().val(purposeTransfer);//.scombobox('val', purposeTransfer);
                //if ($('#txtDueDateTransfer_' + index).val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '0' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '0') {
                //    Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val(), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked') });
                //} else {
                //    return false;
                //}
            }
        }
    }
}

function OpenInstructions(id) {
    var index = id.split('_')[1];
    var url = showPage+'Templates/InstructionsForm.html&UseFM=yes&ContactId=' + $('#ContactGcIdHidden').val() + '&Multi=True&Index=' + index;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 350, 250, "${tr.ChooseInstruction}", false, false);
}


function SetInstruction(index, text) {
    $('#txtInstructionTransfer_' + index).val(text);
    BuildRow(index);
}


//daf
function AttachFile(){
    if(GetQueryString('DocumentId')=="")
        $('#DocumentIdHidden').val(GetQueryString('DocumentIds'));
    var url = showPage+ 'Templates/Capture.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=2S';
  OpenWindow('DialogIframe', 'DialogDiv', url, 700, 520, "", false, true);
}

//daf
function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'TranfersForm.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions');
}

//daf
function AttachTemplate(){
    if(GetQueryString('DocumentId')=="")
        $('#DocumentIdHidden').val(GetQueryString('DocumentIds'));
    var url = showPage + 'Templates/TemplatesForm.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&documentCategory='+GetQueryString('DocumentCategoryId')+'&fromTransferForm=true';
  OpenWindow('DialogIframe', 'DialogDiv', url, 700, 520, "", false, true);
}

//daf
function GetColumns() {
  var columns = [];
  columns.push({
      "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
      "data": '',
      "type": "text",
      "searchable": false,
      "visible": true
  });

  columns.push({
      "title": '<img />',
      "data": '',
      "type": "text",
      "searchable": false,
      "visible": false
  });

  columns.push({
      "title": "${tr.Name}",
      "data": 'Name',
      "type": "text",
      "searchable": true,
      "visible": true
  });
  columns.push({
    "title": "${tr.ReferenceNumber}",
    "data": 'referenceNumber',
    "type": "text",
    "searchable": true,
    "visible": true
  });
  columns.push({
    "title": "${tr.Type}",
    "data": 'attachmentType',
    "type": "text",
    "searchable": true,
    "visible": true
  });

  return columns;
}

 
 
  
 

var dynamicTemplateArray = "";
function dynamicTemplate(){

    if(dynamicTemplateArray==""){
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'getDynamicTemplateByCategory&category=' + GetQueryString('DocumentCategoryId') + '&status='+GetQueryString('StatusId'),
            async:false,
        }).then(function (data) {
            if(data.length>0){
                dynamicTemplateArray = data;
            }
        });
    }
}
function attachTemplateWithOutReload(index){
   
		
		  
		
		 var DocumentId          = GetQueryString("DocumentIds");
		    var TransferId          = GetQueryString("TransferIds");
		var AttachemntDescriptionInput=$("#AttachemntDescriptionInput").val();
		
		var SendingEntityInputId=$('#cmbToTransfer_replySending option:last-child').val();//$('#cmbToTransfer_replySending').find(":selected").val();//$("#SendingEntityInputId").val();
		var SendingEntityInputText=$('#cmbToTransfer_replySending option:last-child').text();//$("#cmbToTransfer_replySending").text();//$("#SendingEntityInput").val();
		
		var RecievingEntityId=$('#cmbToTransfer_replyTarget option:last-child').val();//$('#cmbToTransfer_replyTarget').find(":selected").val();
		var RecievingEntityText=$('#cmbToTransfer_replyTarget option:last-child').text();//$("#cmbToTransfer_replyTarget").text();

		var SubjectInput=$("#SubjectInput").val();
		
		var PrivacyEntityInputId=$('#replyPrivacy').find(":selected").val();
		var PrivacyEntityInputText=$('#replyPrivacy').find(":selected").text();
		
		var PriorityEntityInputId=$('#replyPriority').find(":selected").val();
		var PriorityEntityInputText=$('#replyPriority').find(":selected").text();
	/*var PrivacyEntityInputText="";
		
		if(PrivacyEntityInputId>1){
			PrivacyEntityInputText="${tr.Privacy_text}";//window.frames['correspondence_form'].$("#PRIVACY").text();
		}*/

		
		var PrivacyEntityInputTextnew="";
		
		if(PrivacyEntityInputId>1){
			PrivacyEntityInputTextnew=PrivacyEntityInputText; 
		}

		
		if(PriorityEntityInputId>1){
			
			if(PrivacyEntityInputId>1){
				PrivacyEntityInputTextnew=PrivacyEntityInputTextnew+"/"+PriorityEntityInputText;
			}else{
				
				PrivacyEntityInputTextnew=PriorityEntityInputText;
			}
			
			
		}
		
		
		
		
		
		
		

		
		var ManagerId="";
		//var ManagerId=$('#replyManager').find(":selected").val();
		//var ManagerName=$('#replyManager').find(":selected").text();
		
		var LetterTitleHead=$("#LetterTitleHeadInput").val();
		var ManagerName=$("#ManagerNameInput").val();
 		var ManagerDepartment=$("#ManagerDepartmentInput").val();
		
		//var descriptionInput=$("#descriptionInput").val();
		
		
		
		var descriptionInput=$(".note-editable").html();
		
		 var descriptionInputarray = descriptionInput.split("<style>"); 
		 
		 if(descriptionInputarray.length>0)
		 descriptionInput=descriptionInputarray[0];
		 else{
			 descriptionInput="";
		 }
		
		
		debugger
		
		
		if(DocumentId=="" || TransferId==""){
			
				  window.parent.ShowAlert('error', resources_Warning, resources_UnKnownErrorOccured);
				  
			 
			
		}else if(RecievingEntityId==undefined || RecievingEntityId==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_RecievingEntityismissing);
			
		}else if(SendingEntityInputId==undefined || SendingEntityInputId==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_SendingEntityismissing);
			
		}else if(SubjectInput==null || SubjectInput==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_Subjectismissing);
			
		}else if(descriptionInput==null || descriptionInput==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_DescriptionEntityismissing);
			
		}else if(ManagerName==null || ManagerName==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_ManagerNameEntityismissing);
			
		}else if(ManagerDepartment==null || ManagerDepartment==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_ManagerDepartmentEntityismissing);
			
		}else{
			
			var documentIdsarray = DocumentId.split(',');
			var transferIdsarray = TransferId.split(',');
			//alert("create ATTACHEMNT HEREEEEEEEEEEE"+dynamicTemplateArray);
			  if(dynamicTemplateArray!=""){// && GetQueryString('DocumentCategoryId')=="Internal_Draft"
	           //  attachTemplateWithOutReload(0);
	          
				 DocumentId          = documentIdsarray[0];
				 TransferId          = transferIdsarray[0];
				    var DocumentCategoryId  = GetQueryString("DocumentCategoryId");
				    var StatusId            = GetQueryString("StatusIds");
				    // var folderView          = GetQueryString("FolderView");
				    var name = dynamicTemplateArray[0].Name;
				    var path = dynamicTemplateArray[0].Path;
				  
				    var templateId = dynamicTemplateArray[0].TemplateId;
				    var language = $("#language1").val();
				    
				    
				   
				    var category = $('#DocumentCatgeoryHidden').val();
			  
				 
			  
			
				    var MultipleEntityHidden_CARBON_COPY="";	    
	                var ccarray=$('#cmbToTransfer_replycc').val();
	                if(ccarray!=null){
	                	for(var ee=0;ee<ccarray.length;ee++){

	                		MultipleEntityHidden_CARBON_COPY=MultipleEntityHidden_CARBON_COPY+","+ccarray[ee];

	                	}

	                }

	            
	                
	                var data = {};

	                var postedData;

	                data.token = document.getElementById("TokenHidden").value;
	                data.templatePath = path;
	                data.DocumentId = DocumentId;
	                data.TransferId = TransferId;
	                data.templateName = name;
	                data.templateId = templateId;
	                data.bookmarkId=bookmarkId;
	                
	                data.attachmentId=attachmentId;
	                data.DocumentCategoryId=DocumentCategoryId;
	                data.InternalOnsave="no";
	                data.MultipleEntityHidden_CARBON_COPY=MultipleEntityHidden_CARBON_COPY;
	                
	                data.SUBJECT=SubjectInput;
	                data.ATTACHMENT_DESCRIPTION=AttachemntDescriptionInput;
	                
	                data.SENDER_DESC=SendingEntityInputText;
	                data.TARGET_DESC=RecievingEntityText;
	                data.SENDER_ID=SendingEntityInputId;
	                data.TARGET_ID=RecievingEntityId;
	                data.DESCRIPTION_BODY=descriptionInput;
	                data.PRIORITY=PriorityEntityInputText;
	                data.PRIVACY=PrivacyEntityInputTextnew;
	                
	                data.PRIORITY_ID=PriorityEntityInputId;
	                data.PRIVACY_ID=PrivacyEntityInputId;
	                data.MANAGER_ID=ManagerId;
	                data.LETTER_TITLE_HEAD=LetterTitleHead;
	                data.MANAGER_NAME=ManagerName;
 	                data.MANAGER_DEPARTMENT=ManagerDepartment;
	                
	                postedData = JSON.stringify(data);
	                
	                
	                
	  			  var requestUrl = document.getElementById("ActionsUrlHidden").value + 'AttachTemplateToOriginalTransfer';
	                  $.ajax({
	                      type: "POST",
	                      url: requestUrl,
	                      async: false,
	                      data: {"data" : postedData },
	                      processData: true,
	                          success: function(data) {
	                         
	                        	  attachmentId = data.attachmentId;
	          			    	bookmarkId = data.bookmarkId;
	          			    	
	          			    	Alert(resources_SuccessfullySaved);
	                   
	                      },
	                          error: function(fail) {
	                        	  HideMask();
	                          alert(fail);
	                      }
	                  });

			  
			  
			  
			  
			  
			  }
			
		}
		
		
		
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	


function generateRepy(){
	
	  
	
	 var DocumentId          = GetQueryString("DocumentIds");
	    var TransferId          = GetQueryString("TransferIds");
	var AttachemntDescriptionInput=$("#AttachemntDescriptionInput").val();
	
	var SendingEntityInputId=$('#cmbToTransfer_replySending option:last-child').val();//$('#cmbToTransfer_replySending').find(":selected").val();//$("#SendingEntityInputId").val();
	var SendingEntityInputText=$('#cmbToTransfer_replySending option:last-child').text();//$("#cmbToTransfer_replySending").text();//$("#SendingEntityInput").val();
	
	var RecievingEntityId=$('#cmbToTransfer_replyTarget option:last-child').val();//$('#cmbToTransfer_replyTarget').find(":selected").val();
	var RecievingEntityText=$('#cmbToTransfer_replyTarget option:last-child').text();//$("#cmbToTransfer_replyTarget").text();

	var SubjectInput=$("#SubjectInput").val();
	
	var PrivacyEntityInputId=$('#replyPrivacy').find(":selected").val();
	var PrivacyEntityInputText=$('#replyPrivacy').find(":selected").text();
	
	var PriorityEntityInputId=$('#replyPriority').find(":selected").val();
	var PriorityEntityInputText=$('#replyPriority').find(":selected").text();
/*var PrivacyEntityInputText="";
	
	if(PrivacyEntityInputId>1){
		PrivacyEntityInputText="${tr.Privacy_text}";//window.frames['correspondence_form'].$("#PRIVACY").text();
	}*/

	
	var PrivacyEntityInputTextnew="";
	
	if(PrivacyEntityInputId>1){
		PrivacyEntityInputTextnew=PrivacyEntityInputText; 
	}

	
	if(PriorityEntityInputId>1){
		
		if(PrivacyEntityInputId>1){
			PrivacyEntityInputTextnew=PrivacyEntityInputTextnew+"/"+PriorityEntityInputText;
		}else{
			
			PrivacyEntityInputTextnew=PriorityEntityInputText;
		}
		
		
	}
	
	
	
	
	
	
	

	
	var ManagerId="";
	//var ManagerId=$('#replyManager').find(":selected").val();
	//var ManagerName=$('#replyManager').find(":selected").text();
	
	var LetterTitleHead=$("#LetterTitleHeadInput").val();
	var ManagerName=$("#ManagerNameInput").val();
 	var ManagerDepartment=$("#ManagerDepartmentInput").val();
	
	//var descriptionInput=$("#descriptionInput").val();
	
	
	
	var descriptionInput=$(".note-editable").html();
	
	 var descriptionInputarray = descriptionInput.split("<style>"); 
	 
	 if(descriptionInputarray.length>0)
	 descriptionInput=descriptionInputarray[0];
	 else{
		 descriptionInput="";
	 }
	
	
	debugger
	
	
	if(DocumentId=="" || TransferId==""){
		
			  window.parent.ShowAlert('error', resources_Warning, resources_UnKnownErrorOccured);
			  
		 
		
	}else if(RecievingEntityId==undefined || RecievingEntityId==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_RecievingEntityismissing);
		
	}else if(SendingEntityInputId==undefined || SendingEntityInputId==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_SendingEntityismissing);
		
	}else if(SubjectInput==null || SubjectInput==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_Subjectismissing);
		
	}else if(descriptionInput==null || descriptionInput==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_DescriptionEntityismissing);
		
	}else if(ManagerName==null || ManagerName==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_ManagerNameEntityismissing);
		
	} else if(ManagerDepartment==null || ManagerDepartment==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_ManagerDepartmentEntityismissing);
		
	}else{
		
		var documentIdsarray = DocumentId.split(',');
		var transferIdsarray = TransferId.split(',');
		//alert("create ATTACHEMNT HEREEEEEEEEEEE"+dynamicTemplateArray);
		  if(dynamicTemplateArray!=""){// && GetQueryString('DocumentCategoryId')=="Internal_Draft"
           //  attachTemplateWithOutReload(0);
          
			 DocumentId          = documentIdsarray[0];
			 TransferId          = transferIdsarray[0];
			    var DocumentCategoryId  = GetQueryString("DocumentCategoryId");
			    var StatusId            = GetQueryString("StatusIds");
			    // var folderView          = GetQueryString("FolderView");
			    var name = dynamicTemplateArray[0].Name;
			    var path = dynamicTemplateArray[0].Path;
			  
			    var templateId = dynamicTemplateArray[0].TemplateId;
			    var language = $("#language1").val();
			    
			    
			   
			    var category = $('#DocumentCatgeoryHidden').val();
		  
			 
		  
		
			    var MultipleEntityHidden_CARBON_COPY="";	    
                var ccarray=$('#cmbToTransfer_replycc').val();
                if(ccarray!=null){
                	for(var ee=0;ee<ccarray.length;ee++){

                		MultipleEntityHidden_CARBON_COPY=MultipleEntityHidden_CARBON_COPY+","+ccarray[ee];

                	}

                }

            
                
                var data = {};

                var postedData;

                data.token = document.getElementById("TokenHidden").value;
                data.templatePath = path;
                data.DocumentId = DocumentId;
                data.TransferId = TransferId;
                data.templateName = name;
                data.templateId = templateId;
                data.bookmarkId=bookmarkId;
                
                data.attachmentId=attachmentId;
                data.DocumentCategoryId=DocumentCategoryId;
                data.InternalOnsave="no";
                data.MultipleEntityHidden_CARBON_COPY=MultipleEntityHidden_CARBON_COPY;
                
                data.SUBJECT=SubjectInput;
                data.ATTACHMENT_DESCRIPTION=AttachemntDescriptionInput;
                
                data.SENDER_DESC=SendingEntityInputText;
                data.TARGET_DESC=RecievingEntityText;
                data.SENDER_ID=SendingEntityInputId;
                data.TARGET_ID=RecievingEntityId;
                data.DESCRIPTION_BODY=descriptionInput;
                data.PRIORITY=PriorityEntityInputText;
                data.PRIVACY=PrivacyEntityInputTextnew;
                
                data.PRIORITY_ID=PriorityEntityInputId;
                data.PRIVACY_ID=PrivacyEntityInputId;
                data.MANAGER_ID=ManagerId;
                data.LETTER_TITLE_HEAD=LetterTitleHead;
                data.MANAGER_NAME=ManagerName;
                 data.MANAGER_DEPARTMENT=ManagerDepartment;
                
                postedData = JSON.stringify(data);
                
                
                
  			  var requestUrl = document.getElementById("ActionsUrlHidden").value + 'AttachTemplateToOriginalTransfer';
                  $.ajax({
                      type: "POST",
                      url: requestUrl,
                      async: false,
                      data: {"data" : postedData },
                      processData: true,
                          success: function(data) {
                         
                        	  attachmentId = data.attachmentId;
          			    	bookmarkId = data.bookmarkId;
          			    	
          			    	Alert(resources_SuccessfullySaved);
                   
                      },
                          error: function(fail) {
                        	  HideMask();
                          alert(fail);
                      }
                  });
             
			/*    $.ajax({
			        url: document.getElementById("ActionsUrlHidden").value + 'AttachTemplateToOriginalTransfer&token=' + document.getElementById("TokenHidden").value
			        + '&templatePath=' + path + '&DocumentId=' + DocumentId  + '&TransferId=' + TransferId + '&templateName=' 
			        + name + '&templateId=' + templateId+'&bookmarkId=' + bookmarkId
			        + '&attachmentId=' + attachmentId+'&DocumentCategoryId='+DocumentCategoryId+'&InternalOnsave=no'
			        +'&MultipleEntityHidden_CARBON_COPY='+MultipleEntityHidden_CARBON_COPY+ '&SUBJECT='+ SubjectInput+
			          '&ATTACHMENT_DESCRIPTION='+ AttachemntDescriptionInput+
			          '&SENDER_DESC='+SendingEntityInputText+
			          '&TARGET_DESC='+RecievingEntityText+
			          '&SENDER_ID='+SendingEntityInputId+
			          '&TARGET_ID='+RecievingEntityId+
			          '&DESCRIPTION_BODY='+descriptionInput+
			          '&PRIORITY='+PriorityEntityInputText+
			          '&PRIVACY='+PrivacyEntityInputText+
			          '&PRIORITY_ID='+PriorityEntityInputId+
			          '&PRIVACY_ID='+PrivacyEntityInputId+
			          '&MANAGER_ID='+ManagerId+
			          '&MANAGER_NAME='+ManagerName+
			          '&MANAGER_POST='+ManagerPost+
			          '&MANAGER_DEPARTMENT='+ManagerDepartment,
			        cache: false,
			        async: false,
			    }).then(function (data) {
			    	
			    	attachmentId = data.attachmentId;
			    	bookmarkId = data.bookmarkId;
			    	
			    	Alert(resources_SuccessfullySaved);
			    }).fail(function (xhr) {
			        HideMask();
			    });*/
		  
		  
		  
		  
		  
		  
		  
		  }
		
	}
	
	
	
	
	
}