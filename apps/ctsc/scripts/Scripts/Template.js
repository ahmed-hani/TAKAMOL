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
	 
    BuildForm();
    HideMask();
     //$("#imgDownAdd").attr("src", $("#imgDownAdd").attr("src").replace("{StyleFolderName}", imagePath));

//    setTimeout(function () {
//
//        $("#cmbToTransfer_0").select2('open');
//
//    }, 1000);
    debugger;
    transferId = GetQueryString("TransferIds");
    documentId = GetQueryString("DocumentIds");
    debugger;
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
            
          
                debugger;
            
            
            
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
                 BuildReplyGrid();
           
            

             
                debugger;
              
                
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'getBookmarksForTransferAttachment&token=' + document.getElementById("TokenHidden").value+'&TransferId='+transferId+'&DocumentId='+documentId
                }).then(function (result) {
                	
                if(result.length>0){
                	
                	
                	   debugger;
                	      	
                	$("#AttachemntDescriptionInput").val(result[0].ATTCHMENT_DESCRIPTION);
                	$("#SubjectInput").val(result[0].LABEL);
                //	$("#descriptionInput").val(result[0].DESCRIPTION);
                	   debugger;
                
                	
                	$(".summernote").append(result[0].DESCRIPTION);
                	
                	
                	   debugger;
                	$('#cmbToTransfer_replyTarget').find(":selected").val();
                
                	$('#cmbToTransfer_replySending').find(":selected").val();
                	
                	
                	$('#replyPrivacy').find(":selected").val();
                	
                	
                	$('#replyPriority').find(":selected").val();
                	
                	   debugger;
                	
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
                	    
                	    debugger;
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
        
   
        
        
     });
}

function BuildReplyGrid() {

    showGeneralMask();

    
    debugger;
     
       FillPriorityCombo('replyPriority');
        FillPrivacyCombo('replyPrivacy');
        
        
        FillContatsCombo("replyTarget");
    	FillContatsCombo("replySending");
    	FillContatsCombo("replycc");
    	
     
       
        
        //bea - PI
        hideGeneralMask();
//    });
}
function getTargetOnChange(selc){ }

function getSenderOnChange(selc){ }

function BuildTransferGrid() {
    //bea - PI >
    showGeneralMask();
 
          FillPurposeCombo('cmbPurposeTransfer_0');
        FillPurposeCombo('purposeTransfer');
        FillPriorityCombo('priorityTransfer');
        FillContatsCombo(0);
         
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
	 
    debugger;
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
 	
	
	
	
	
	
	
	
	
	
	
	
	
	
	


function generateRepy(){
	
	  debugger;
	
	 var DocumentId          = GetQueryString("DocumentId");
	    var TransferId          = GetQueryString("TransferId");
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

	  debugger;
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
	
	
	
	
	
	  debugger;
	

	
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
		  debugger;
		var documentIdsarray = DocumentId.split(',');
		var transferIdsarray = TransferId.split(',');
		//alert("create ATTACHEMNT HEREEEEEEEEEEE"+dynamicTemplateArray);
		  if(dynamicTemplateArray!=""){// && GetQueryString('DocumentCategoryId')=="Internal_Draft"
           //  attachTemplateWithOutReload(0);
          
			 DocumentId          = documentIdsarray[0];
			 TransferId          = transferIdsarray[0];
			    var DocumentCategoryId  = GetQueryString("DocumentCategoryId");
			    var StatusId            = GetQueryString("StatusId");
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

            
                debugger;   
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
                
                debugger;
                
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