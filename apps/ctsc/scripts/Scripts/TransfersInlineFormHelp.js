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
	
	if(GetQueryString('mode')==="edit"){
		
		$("#Li_CreateReply").hide();
	}else{
		
		$("#Li_CreateReply").show();
	}
	
	
	 if( "${se.ctsShowHijri}" == "both"){
			
		 calendarType = "islamic";
	}
	else 
		if("${se.ctsShowHijri}" == "true")
		 calendarType = 'islamic'; 
	else
		 calendarType = 'gregorian';
		
    $('#DelegatedUserGtIdHidden').val(GetQueryString('delegationGctId'));
    $('#DelegatedUserStcGtIdHidden').val(GetQueryString('delegationDeptId'));
    $("#TransfersTabs").tabs();
    $('.tab-container ').show();   
    $('#TransferContainer').show();
    $('#FavoriteContainer').hide();
    $('#AttachmentContainer').hide();
    $('#ReplyContainer').hide();
    $('#tb_ReplyActions').hide();
    $('.purposeTransferClass').hide();
    if(GetQueryString('isRetransfer') == 1) isRetransfer =1;
    $('#Li_Transfer').click(function () {
        $('#Li_Transfer').siblings().removeClass("active");
        $('#Li_Transfer').addClass("active");
        $('#TransferContainer').show();
        $('#FavoriteContainer').hide();
        $('#AttachmentContainer').hide();
        $('#ReplyContainer').hide();
        $('#tb_ReplyActions').hide();
        $('#tb_Actions').show();
        $('#tb_GridActions').hide();
      //  $('.purposeTransferClass').show();
    });
    $('#Li_Favorite').click(function () {
        $('#Li_Favorite').siblings().removeClass("active");
        $('#Li_Favorite').addClass("active");
        $('#FavoriteContainer').show();
        $('#TransferContainer').hide();
        $('#ReplyContainer').hide();
        $('#tb_ReplyActions').hide();
        $('#AttachmentContainer').hide();
    }); 
    $('#Li_Attachments').click(function () {
        $('#Li_Attachments').siblings().removeClass("active");
        $('#Li_Attachments').addClass("active");
        $('#AttachmentContainer').show();
        $('#TransferContainer').hide();
        $('#FavoriteContainer').hide();
        $('#ReplyContainer').hide();
        $('#tb_ReplyActions').hide();
        $('#tb_Actions').hide();
        $('#tb_GridActions').show();
        $('.purposeTransferClass').hide();
    }); 
    $('#Li_CreateReply').click(function () {
        $('#Li_CreateReply').siblings().removeClass("active");
        $('#Li_CreateReply').addClass("active");
        $('#ReplyContainer').show();
        $('#tb_ReplyActions').show();
        $('#TransferContainer').hide();
        $('#FavoriteContainer').hide();
        $('#AttachmentContainer').hide();
        $('#tb_Actions').hide();
        $('#tb_GridActions').hide();
        $('.purposeTransferClass').hide();
    }); 
    $("#TabbedForm").css("overflow","auto");
    BuildForm();
    HideMask();
    //$("#imgDownAdd").attr("src", $("#imgDownAdd").attr("src").replace("{StyleFolderName}", imagePath));

//    setTimeout(function () {
//
//        $("#cmbToTransfer_0").select2('open');
//
//    }, 1000);
        transferId = GetQueryString("TransferIds");
        documentId = GetQueryString("DocumentIds");
         if(transferId != "")
             {
                var getTransferUrl = document.getElementById("ActionsUrlHidden").value + 'GetTransferById&transferId='+transferId;

            $.ajax({
                type: "POST",
                url: getTransferUrl,
                dataType: "json",
                processData: true,
                async : false,
                success: function (retVal) {
                	
                    date = retVal.BaseDocument.DueDate;
                    if(date!=""){
                        date = date.replace(/-/g, "/");
                        date = date.split(" ")[0];
                    }
                    correspPrivacyLevel = retVal.BaseDocument.PrivacyLevel;
                    
                   var sourceName= retVal.TransferSentByStructure.FullNameAr;
                   var sourceId= retVal.TransferSentByStructure.GctId;
                   $("#SendingEntityInput").val(sourceName);
                   $("#SendingEntityInputId").val(sourceId);
                }
            });
             }
    //bea - issue m109
    $('#Li_Attachments').hide();
    var mode = GetQueryString('Mode');
    if(mode == 'Sent' && isRetransfer == 0)
    {
    	document.getElementById("choCcedTransfer_0").checked = true;
    	document.getElementById("choCcedTransfer_0").disabled= true;
    }
    if(GetQueryString('DocumentCategoryId')=="Internal_Draft"){
        dynamicTemplate();
    }
    dynamicTemplate();
});

function BuildForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
        purposes.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
                 puporse = result[i].TextAr;
            if (result[i].Value !== 29) {
                purposes.push({ id: result[i].Value, text: puporse });
            }
        }
      
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties&token=' + document.getElementById("TokenHidden").value
        }).then(function (result) {
        	
          //  priorities.push({ id: '0', text: " ", selected: true });
            for (var i = 0; i < result.length; i++) {
                var priority = result[i].Text;
                if($("#LanguageHidden").val().toUpperCase()=="AR")
                    priority = result[i].TextAr;
                priorities.push({ id: result[i].Value, text: priority });
            }
            
          
                
            
            
            
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'PrivacyList&token=' + document.getElementById("TokenHidden").value
            }).then(function (result) {
            	
             //   privacies.push({ id: '0', text: " ", selected: true });
                for (var i = 0; i < result.length; i++) {
                	
                    var privacy = result[i].Text;
                    if($("#LanguageHidden").val().toUpperCase()=="AR")
                    	privacy = result[i].TextAr;
                    privacies.push({ id: result[i].Value, text: privacy });
                }
                
                $('#btnDeleteTransfer_0').val('${tr.Delete}');
                $('#InstructionImage_0').val('${tr.ThreePoints}');
              
                BuildTransferGrid();
                GetTransferAttachments();
                BuildReplyGrid();
           
            

             
                  
              
                
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'getBookmarksForTransferAttachment&token=' + document.getElementById("TokenHidden").value+'&TransferId='+transferId+'&DocumentId='+documentId
                }).then(function (result) {
                	
                if(result.length>0){
                	
                	
                	
                	      	
                	$("#AttachemntDescriptionInput").val(result[0].ATTCHMENT_DESCRIPTION);
                	$("#SubjectInput").val(result[0].LABEL);
                //	$("#descriptionInput").val(result[0].DESCRIPTION);
                	
                
                	
                	$(".summernote").append(result[0].DESCRIPTION);
                	
                	
                	
                	$('#cmbToTransfer_replyTarget').find(":selected").val();
                
                	$('#cmbToTransfer_replySending').find(":selected").val();
                	
                	
                	$('#replyPrivacy').find(":selected").val();
                	
                	
                	$('#replyPriority').find(":selected").val();
                	
                	
                	
                	 $('#replyPrivacy').val(result[0].PRIVACY);
                	    $('#replyPrivacy').trigger('change.select2');
                	    
                	    $('#replyPriority').val(result[0].PRIORITY);
                	    $('#replyPriority').trigger('change.select2');
                	
                	    if(GetQueryString("DocumentCategoryId")!="Outgoing"){
                	    $('#cmbToTransfer_replyTarget').append('<option value="'+result[0].TARGET_ID+'">'+result[0].TARGET_NAME+'</option>')
                	    
                	    $('#cmbToTransfer_replyTarget').val(result[0].TARGET_ID);
                	    $('#cmbToTransfer_replyTarget').trigger('change.select2');
                	    }
                	    
 $('#cmbToTransfer_replySending').append('<option value="'+result[0].SENDER_ID+'">'+result[0].SENDER_NAME+'</option>')
                	    
                	    $('#cmbToTransfer_replySending').val(result[0].SENDER_ID);
                	    $('#cmbToTransfer_replySending').trigger('change.select2');
                	  
                	    var cc_ids=result[0].CC_IDS;
                	    var carbonCopyNames=result[0].carbonCopyNames;
                	    debugger
                	    if(carbonCopyNames!=""){
$('#cmbToTransfer_replycc').append(carbonCopyNames);
                	    
                	  //  $('#cmbToTransfer_replycc').val(result[0].CC_ID);
                	    $('#cmbToTransfer_replycc').trigger('change.select2');
                	  
                	    }
                	
                	    managerId=result[0].MANAGER_ID;
                	    
                	    $("#LetterTitleHeadInput").val(result[0].LETTER_TITLE_HEAD);
                	    $("#ManagerNameInput").val(result[0].MANAGER_NAME);
                	    $("#ManagerPostInput").val(result[0].MANAGER_POST);
                	    $("#ManagerDepartmentInput").val(result[0].MANAGER_DEPARTMENT);
                	    
                	    
                	    bookmarkId=result[0].DKEY;
                	    attachmentId=result[0].ATTACHMENT_ID;
                	
                }
            
                $(".summernote").summernote({
            		  height: 250,
            		  placeholder:'',
            		  toolbar: [
            		            // [groupName, [list of button]]
            		            ['style', ['bold', 'clear']],
            		            
            		          
            		          
            		            ['para', ['ul',  'paragraph']]
            		          
            		          ]
            		 
            		});
              	
            
            
                });
                
           
            
            
            });
            
            
        });
        
   
        
        
//        BuildFavoriteGrid();
    });
}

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

function BuildTransferGrid() {
    //bea - PI >
    showGeneralMask();

//  var url = document.getElementById("ActionsUrlHidden").value;
//    if (GetQueryString('CategoryId') === '13') {
//        url += 'StructureContacts';
//    } else {
//        url += 'AddressBookAllInternalStructuresAndContacts';
//    }
//    url += '&token=' + document.getElementById("TokenHidden").value;
//    $.ajax({
//        url: url
//    }).then(function (result) {
//        transfersContacts.push({ id: '0', text: " ", selected: true });
//        // bea - issue m225 ->
//      var delegationGctId = GetQueryString('delegationGctId');
//      // bea - issue m225 <-
//        for (var i = 0; i < result.length ; i++) {
//            if(result[i].Disabled!="true"){
//              // bea - issue m225
//              //if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
//              if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
//                      && result[i].Code != delegationGctId) {
//                  var name = result[i].FullName;
//                  if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
//                      name = result[i].FullNameAr;
//                  }
//                  transfersContacts.push({ id: result[i].GctId, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
//              }
//           }
//        }
        TransferRows.push({ index: 0, deleted: false });
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_0');
        FillPurposeCombo('purposeTransfer');
        FillPriorityCombo('priorityTransfer');
        FillContatsCombo(0);
        AddTransferEvents(0);
        
        //bea - PI
        hideGeneralMask();
//    });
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
        InitializeDatePickers();
        AddFavoriteEvents();
    }, function (fail) {

    });
}

function InitializeDatePickers() 
{
    InitializeDatePicker(calendarType, calendarLanguage, 1, date);
    if(date==""){
        $("#TransferTable .Header th:eq(2) font").html("");
    }
}
function changeURl()
{
	var checked = document.getElementById("externalcheck").checked;
	  if(checked == false)
	  	{
	      	FillContatsCombo(x);
	  	}
	      else
	  	{
	      	FillExternalCombo(x)
	  	}

}

function BuildRow(currentRow) {
    if ((x === 0) || parseInt(currentRow) === x) {
        x++;
        var y = x;
        TransferRows.push({ index: x, deleted: false });
        var mode = GetQueryString('Mode');
      /*  if(mode == 'Sent' && isRetransfer == 0){
        $('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow"><td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td><td><input type="text" id="txtGroupName_' + y + '"  readonly="readonly" /></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" disabled="disabled" checked="checked"  /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td><td><input type="hidden"  id="cmbIsContact_' + y + '" /></td><td><input type="hidden"  id="cmbForGrouping_' + y + '" /></td></tr>');
    }else{
        $('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow"><td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td><td><input type="text" id="txtGroupName_' + y + '"  readonly="readonly" /></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td><td><input type="hidden"  id="cmbIsContact_' + y + '" /></td><td><input type="hidden"  id="cmbForGrouping_' + y + '" /></td></tr>');

   }*/
        if(mode == 'Sent' && isRetransfer == 0){
            $('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow">'
            		+'<td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td>'
            		+'<td><select id="cmbPurposeTransfer_' + y + '"></select></td>'
            		+'<td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td>'
            		+'<td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /></td> '
            		+'<td ><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td>'
            		+'<td style="display:none"><input type="text" id="txtGroupName_' + y + '"  readonly="readonly" /></td>'
            		+'<td style="display:none"><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td>'
            		+'<td ><input type="checkbox" id="choCcedTransfer_' + y + '" value="" disabled="disabled" checked="checked"  /></td>'
            		+'<td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td>'
            		+'<td><input type="hidden"  id="cmbIsContact_' + y + '" /></td>'
            		+'<td><input type="hidden"  id="cmbForGrouping_' + y + '" /></td></tr>');
        }else{
        	$('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow">'
            		+'<td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td>'
            		+'<td><select id="cmbPurposeTransfer_' + y + '"></select></td>'
            		+'<td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td>'
            		+'<td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /></td>'
            		+'<td ><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td>'
            		+'<td style="display:none"><input type="text" id="txtGroupName_' + y + '"  readonly="readonly" /></td>'
            		+'<td style="display:none"><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td>'
            		+'<td ><input type="checkbox" id="choCcedTransfer_' + y + '" value="" /></td>'
            		+'<td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td>'
            		+'<td><input type="hidden"  id="cmbIsContact_' + y + '" /></td>'
            		+'<td><input type="hidden"  id="cmbForGrouping_' + y + '" /></td></tr>');
       }
        
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_' + y);
        var checked = document.getElementById("externalcheck").checked;
        if(checked == false)
    	{
        	FillContatsCombo(y);
    	}
        else
    	{
        	FillExternalCombo(y)
    	}
       // FillContatsCombo(y);
        AddTransferEvents(y);
        FillHiddenValues(y);//MHA
        //skl - issue m490 ->
        var userId= $('#TokenHidden').val();
        if(date!=""){
            if(isHijriSelectedForUser(userId) || "${se.ctsShowHijri}" == "both"){
                $('#txtDueDateTransfer_' + y).val(getHijriTodayDate());
            }
            else{
            //skl - issue m490 <-
                $('#txtDueDateTransfer_' + y).val(getTodaysDate());//bea
            }//skl - issue m490
        }
    }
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

function AddFavoriteEvents() {

    $('#FavoriteTable').find('tr').click(function () {
        if (isInArray(this.id.split('_')[1], FavoritesSelectedIndexTable)) {
            $(this).removeClass("active");
            var index = FavoritesSelectedIndexTable.indexOf(this.id.split('_')[1]);
            FavoritesSelectedIndexTable.splice(index, 1);
            $("#cho_" + this.id.split('_')[1]).prop("checked", false);
        }
        else {
            $(this).addClass("active");
            FavoritesSelectedIndexTable.push(this.id.split('_')[1]);
            $("#cho_" + this.id.split('_')[1]).prop("checked", true);
        }

        var totalchecked = $("#FavoriteTable tbody tr td input[name='checkbox']:checked").length;
        var totalcheckbox = $("#FavoriteTable tbody tr td input[name='checkbox']").length;
        if (totalcheckbox > totalchecked) {
            $("#CheckAllContact").prop("checked", false);
        }
        if (totalcheckbox === totalchecked) {
            $("#CheckAllContact").prop("checked", true);
        }
    });
    $("#CheckAllContact").click(function () {
        var totalchecked = $("#FavoriteTable tbody tr td input[name='checkbox']").length;
        if ($("#CheckAllContact").is(':checked')) {
            for (var i = 0; i < totalchecked; i++) {
                $("#cho_" + i).prop("checked", true);
                $("#trFavorite_" + i).addClass("active");
                if (isInArray(("cho_" + i).split('_')[1], FavoritesSelectedIndexTable)) {

                }
                else {
                    FavoritesSelectedIndexTable.push(("cho_" + i).split('_')[1]);
                }
            }
        }
        else {
            for (var i = 0; i < totalchecked; i++) {
                $("#cho_" + i).prop("checked", false);
                $("#trFavorite_" + i).removeClass("active");
                var index = FavoritesSelectedIndexTable.indexOf(("cho_" + i).split('_')[1]);
                FavoritesSelectedIndexTable.splice(index, 1);
            }
        }
    });
}

function AddTransferEvents(index) {
    
    $("#cmbToTransfer_" + index).change(function () {
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0') {
            $('#txtGroupName_' + index).val("");
            BuildRow(index);
        }
    });

    $("#txtDueDateTransfer_" + index).change(function () 
            {
        var gregorianDueDate = convertDates(calendarType, 'gregorian', $("#txtDueDateTransfer_" + index).val().split("/")[2], $("#txtDueDateTransfer_" + index).val().split("/")[1], $("#txtDueDateTransfer_" + index).val().split("/")[0]);
        var dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
        if (dueDate.getTime() > new Date(date).getTime() && new Date(date).getTime() > new Date().getTime())
        {
            Alert("${tr.TransferDueDateLessThanDocumentDueDate} ( "+ date +" ) ");
            $("#txtDueDateTransfer_" + index).val("");
            return;
        }
        else
        {
        BuildRow(index);
        }// returnValues();
    });
    $("#cmbPurposeTransfer_" + index).change(function () {
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0') {
            BuildRow(index);
        }
    });
    $("#txtInstructionTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#choPublicInstructionTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#choCcedTransfer_" + index).change(function () {
        BuildRow(index);
    });
}

function HasRows() {
    if (FavoritesSelectedIndexTable.length > 0) {
        return true;
    } else {
        if (TransferRows.length > 0) {
            for (var i = 0; TransferRows.length - 1; i++) {
                if (TransferRows[i].deleted === false) {
                    return true;
                }
            }
        }
    }
    return false;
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

function SendTransfers() {
    ShowMask();
   
    setTimeout(function(){ 
    if (HasRows() === false) {
        Alert("${tr.MustAddAtLeastOneTransfer}");
    } else if (ValidForm() === false) {
//        Alert("${tr.pleasefillmandatoryfields}");
    } else {
    	
        if (IsDuplicated === true) {
            Alert("${tr.Duplication}" + DuplicatedNames.toString() + ']');
        } else {
        
        	   var mode = GetQueryString('Mode');
               var commendStg  = 'multitransferswithstringdocumentids';
               if(mode == 'Sent')
               {
               	commendStg = 'multitransferswithstringdocsent';
               } 
          
        var cced = true;
        var transfers = [];
        var receipientGctIds = [];
        for (var i = 0; i < Store.length; i++) {
            var gregorianDueDate = null;
            var dueDate = null;
            // without duedate
            if(Store[i].DueDate){
                try {
                    gregorianDueDate = convertDates(calendarType, 'gregorian', Store[i].DueDate.split("/")[2], Store[i].DueDate.split("/")[1], Store[i].DueDate.split("/")[0]);
                    dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
                } catch (e) {
                    Alert("${tr.InvalidDateFormat}");
                    HideMask();
                    return false;
                }
            }
            receipientGctIds.push(Store[i].ToGctId);
//            dueDate.setDate(dueDate.getDate() + 1);
            
            var priority = 1;
            if(Store[i].PriorityId != null)
            {
                priority = Store[i].PriorityId;
            }
            // without duedate
            var MSJOSNDueDate = "";
            if(Store[i].DueDate){
                MSJOSNDueDate = dueDate.toMSJSON()
            }
          
            if(Store[i].isExternal == 1)//isExternal
            	{
            	
            	transfers.push({
                    CCed: Store[i].CCed,
                    PublicComment: Store[i].PublicInstruction,
                    Comments: Store[i].Instruction,
                    TransferDueDate: MSJOSNDueDate,// without duedate
                    Purpose: Store[i].PurposeId,
                    Priority: priority,
                    RecipientGctId: Store[i].ToGctId,
                    RecipientIsContact: Store[i].IsContact,
                    RecipientIsGroup : Store[i].ForGrouping,
                    GroupName: Store[i].GroupName,
                    //JSA
                    isExternal :"true",
                    correspPrivacyLevel: correspPrivacyLevel
                });
            }else{
            	
            	transfers.push({
                    CCed: Store[i].CCed,
                    PublicComment: Store[i].PublicInstruction,
                    Comments: Store[i].Instruction,
                    TransferDueDate: MSJOSNDueDate,// without duedate
                    Purpose: Store[i].PurposeId,
                    Priority: priority,
                    RecipientGctId: Store[i].ToGctId,
                    RecipientIsContact: Store[i].IsContact,
                    RecipientIsGroup : Store[i].ForGrouping,
                    GroupName: Store[i].GroupName,
                    //JSA
                    
                    correspPrivacyLevel: correspPrivacyLevel
                });
            }
            if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                cced = false;
            }
        }

        var delegateUser;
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
        if (GetQueryString('TransferIds', "") !== "") {
            var transferIds = GetQueryString('TransferIds');
            var documentIds = GetQueryString('DocumentIds');
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentIds;
            data.parentTransfer = transferIds;
            data.transfers = transfers;
             
            if(mode == 'Sent' && isRetransfer == 1)
            {
            	data.isRetransfer = 1;
            }
            else
            {
            	data.isRetransfer = 0;
            }
            //SAUUPDATE29032018
            data.type = GetQueryString("DocumentCategoryId");
            data.toType = GetQueryString("toDocumentCategoryId");
            postedData = JSON.stringify(data);
            if (cced && !(mode == 'Sent' && isRetransfer == 0)) {
                Alert("${tr.MustAddAtLeastOneTransferNotCC}");
                HideMask();
                return false;
            } else {
                // aaa - issue m131, m200 ->
                // window.parent.ShowMask();
                var requestUrl = document.getElementById("ActionsUrlHidden").value + 'getnonconfidantialusers';
                $.ajax({
                    type: "POST",
                    url: requestUrl,
                    async: false,
                    data: {"data" : postedData },
                    processData: true,
                        success: function(retVal) {
                        // window.parent.HideMask();
                            try
                            {
                                if(retVal.getnonconfidantialusersnames != "")
                                {
                                	
                                    //aaa: issue -> m242 
//                                  window.parent.ShowConfirmation(resources_DeleteFolder, resources_TransferLowerPrivacyAlert +retVal.getnonconfidantialusersnames, function () {
                                    ShowConfirmation(resources_DeleteFolder, resources_TransferLowerPrivacyAlert +retVal.getnonconfidantialusersnames, function () {
                                        //aaa: issue  m242 <-
                                        var requestUrl2 = document.getElementById("ActionsUrlHidden").value + commendStg;
                                        $.ajax({
                                                type: "POST",
                                                url: requestUrl2,
                                                async: false,
                                                data: {"data" : postedData },
                                                processData: true,
                                                    success: function(retVal) {
                                                    	Alert(resources_SuccessfullyTransferred);//;frd
                                                    // window.parent.HideMask();
                                                        try
                                                        {
//                                                          if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
//                                                          {
//                                                              Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
//                                                          }
                                                              
                                                            if(window.parent.RefreshTree() != undefined)
                                                            {
                                                                window.parent.RefreshTree();
                                                            
                                                            }
                                                        }
                                                        catch(e)
                                                        {
                                                            if(window.parent.parent.RefreshTree() != undefined)
                                                            {
                                                                window.parent.parent.RefreshTree();
                                                            }
                                                        }
                                                         window.parent.CloseDialog();
                                                         window.parent.parent.CloseDialog();
                                                         window.parent.ReBuildGridInActiveTab();

                                                },
                                                    error: function(fail) {
                                                    // window.parent.HideMask();
                                                    alert(fail);
                                                }
                                            });
                                            // aaa: issue m240-> 
                                            changeNodeCounterInDelegationTree();
                                            //aaa: issue m240 <-
                                        }, function (){

                                        // alert('cancel')
                                        }, true);
                                    //Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                                }else{
                                	
                                    var requestUrl2 = document.getElementById("ActionsUrlHidden").value + commendStg;
                                        $.ajax({
                                                type: "POST",
                                                url: requestUrl2,
                                                async: false,
                                                data: {"data" : postedData },
                                                processData: true,
                                                    success: function(retVal) {
                                                    // window.parent.HideMask();
                                                        try
                                                        {
                                                            if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
                                                            {
                                                                Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                                                            }
                                                            else
                                                        	{
                                                            	Alert(resources_SuccessfullyTransferred);//;frd
                                                        	}
                                                              
                                                            if(window.parent.RefreshTree() != undefined)
                                                            {
                                                                window.parent.RefreshTree();
                                                            
                                                            }
                                                        }
                                                        catch(e)
                                                        {
                                                            if(window.parent.parent.RefreshTree() != undefined)
                                                            {
                                                                window.parent.parent.RefreshTree();
                                                            }
                                                        }
                                                         window.parent.CloseDialog();
                                                         window.parent.parent.CloseDialog();
                                                         window.parent.ReBuildGridInActiveTab();

                                                },
                                                    error: function(fail) {
                                                    // window.parent.HideMask();
                                                    alert(fail);
                                                }
                                            });
                                        // aaa -> m240
                                        changeNodeCounterInDelegationTree();
                                        // aaa m240 <-
                                }
                               
                             
                                if(dynamicTemplateArray!="" && GetQueryString('DocumentCategoryId')=="Internal_Draft"){
                                    attachTemplateWithOutReload(0);
                                }
                                if(window.parent.RefreshTree() != undefined)
                                {
                                    window.parent.RefreshTree();
                                
                                }
                            }
                            catch(e)
                            {
                                if(window.parent.parent.RefreshTree() != undefined)
                                {
                                    window.parent.parent.RefreshTree();
                                }
                            }
                 //aaa - issue m131, m200 <-
                /*issue 131
                window.parent.ShowMask();
                var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithStringDocumentIds';
                $.ajax({
                    type: "POST",
                    url: requestUrl,
                    async: false,
                    data: {"data" : postedData },
//                    contentType: "application/json; charset=utf-8",
//                    dataType: "json",
                    processData: true,
                        success: function(retVal) {
                        window.parent.HideMask();
//                        if (retVal.MultiTransfersWithStringDocumentIdsResult === '') {
                            try
                            {
                                //JSA
                                if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
                                {
                                    //2017-01-06_14-20-02 GNE
                                    Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                                }
                                  
                                if(window.parent.RefreshTree() != undefined)
                                {
                                    window.parent.RefreshTree();
                                
                                }
                            }
                            catch(e)
                            {
                                if(window.parent.parent.RefreshTree() != undefined)
                                {
                                    window.parent.parent.RefreshTree();
                                }
                            }
                             window.parent.CloseDialog();
                             window.parent.parent.CloseDialog();
                             window.parent.ReBuildGridInActiveTab();
//                        } else {
//                            Alert(retVal.MultiTransfersWithStringDocumentIdsResult);
//                        }
*/
                    },
                        error: function(fail) {
                        // window.parent.HideMask();
                        alert(fail);
                    }
                });
            }

            HideMask();
            return false;
        }

        data.token = document.getElementById("TokenHidden").value;
        data.delegateUserGctId = delegateUser;
        data.delegateStructureGctId = delegateStructure;
        data.document = document.getElementById("DocumentIdHidden").value;
        data.parentTransfer = document.getElementById("TransferIdHidden").value;
        data.transfers = transfers;
        postedData = JSON.stringify(data);
        if (cced) {
            Alert("${tr.MustAddAtLeastOneTransferNotCC}");
        } else {
            // window.parent.ShowMask();
            var validationRequest = document.getElementById("ActionsUrlHidden").value + 'ValidateMultiTransferPossibility';
            var validationData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                documentId: document.getElementById("DocumentIdHidden").value,
                receiptientGctIds: receipientGctIds
            });

                CallWebMethod(validationRequest, validationData, function(retVal) {
                if (retVal.ValidateMultiTransferPossibilityResult === '') {
                    DoMultiTransfer(postedData);
                } else {
                    // window.parent.HideMask();
                    var result = retVal.ValidateMultiTransferPossibilityResult;
                    if (result.indexOf('No_Structure_Receivers') > -1) {
                        Alert(result.replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
                    } else {
                        window.parent.ShowConfirmation(resources_Proceed, result.replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences) + " " + resources_TransferConfirmation, function() {
                                     // window.parent.ShowMask();
                                     DoMultiTransfer(postedData);
                                 }, null, true);
                    }
                }

                }, function() {
                Alert("${tr.CallFailed}");
            });
        }
    }
    }
    HideMask();
    }, 1);

}

function AddMultiple() {
    // mfd - PI
    showGeneralMask();
    OpenAddressBook("${tr.TransferToAddressBook}", true, true, false, true, 'TransferToNameHidden', 'TransferToHidden', '', '', false);
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + documentId + '&transferId=' + transferId + '&fromWhere=multipleTransfer'
    }).then(function () {
    }).fail(function () {
    });
}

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

//daf
function GetTransferAttachments(){
    var postedData = '';
    transferId = GetQueryString("TransferIds");
    documentId = GetQueryString("DocumentIds");

    data = {
          token: document.getElementById('TokenHidden').value,
          documentId: documentId,
          currentAttachments: CurrentAttachmentsId
      };
  postedData = JSON.stringify(data);
    $.ajax({
      type: "POST",
      url: document.getElementById("ActionsUrlHidden").value + 'GetTransferAttachments',
      data:{"data" :postedData},
      dataType: "json",
      processData: true
  }).then(function (result) {
      $("#DisplaySearchResult").show();
      var columns = [];
      columns = GetColumns(result);
      if ($('#SearchDataTable tbody tr').length > 0) {
          var table = $('#SearchDataTable').DataTable();
          table.destroy();
          $('#SearchDataTable').empty();
      }
      BuildDataGrid(columns, result, "SearchDataTable");
      
  }).fail(function (xhr) {
      Alert("${tr.CallFailed}");
  });
}

function DeleteAttachment(){
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length != 1) {
        window.parent.ShowAlert('error', "${tr.Warning}", "${tr.SelectOnlyOneRow}");
    }
    else {
        var data = table.rows('.selected').data()[0];
        window.parent.ShowConfirmation("${tr.DeleteAttachment}", "${tr.DeleteAttachmentConfirmation}", function () { $.ajax({
          url: document.getElementById("ActionsUrlHidden").value + 'DeleteAttachement&token=' + document.getElementById("TokenHidden").value+'&attachementId=' + data.Id,
          cache: false
      }).then(function (data) {
//          Alert("${tr.deletedSuccessfully}");
        window.parent.parent.ShowAlert('error', "${tr.Info}",resources_SuccessfullyDeleted);
        GetTransferAttachments();
      }).fail(function (xhr) {
          Alert("${tr.CallFailed}");
      });
        }, null, true);
        
    }
}
//skl - issue m490
function getHijriTodayDate()
{
    var dueDateGregorian = getTodaysDate(); //xml nodeValue from time element
    var array = new Array();
    array = dueDateGregorian.split('/');
    var getHijriDate = gregorianHijriConvert(array[0],array[1],array[2]);
    var hijriDueDateTransfer= getHijriDate.day+ "/" + getHijriDate.month+ "/" + getHijriDate.year;
    return hijriDueDateTransfer;
}

function setDueDateVal(y){
	var userId= $('#TokenHidden').val();
    if(isHijriSelectedForUser(userId)){
        $('#txtDueDateTransfer_' + y).val(getHijriTodayDate());
    }
    else{
	//skl - issue m490 <-
    	$('#txtDueDateTransfer_' + y).val(getTodaysDate());//bea
    }//skl - issue m490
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
		var ManagerPost=$("#ManagerPostInput").val();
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
			
		}else if(ManagerPost==null || ManagerPost==""){
			
			 window.parent.ShowAlert('error', resources_Warning, resources_ManagerPostEntityismissing);
			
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
	                data.MANAGER_POST=ManagerPost;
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
	var ManagerPost=$("#ManagerPostInput").val();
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
		
	}else if(ManagerPost==null || ManagerPost==""){
		
		 window.parent.ShowAlert('error', resources_Warning, resources_ManagerPostEntityismissing);
		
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
                data.MANAGER_POST=ManagerPost;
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