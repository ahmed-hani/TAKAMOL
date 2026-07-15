
var MenuMode=document.getElementById("MenuMode").value;

var globalRow={};
globalRow.ACCEPTED="0";
$(document).ready(function() {
	
    $('.toggle_file_form').on('click', function(){
		$('.file_form').toggleClass('hide');
		fillAttachmentStructures("attachmentStructureList", "attachmentStructureDiv");
		fillAttachmentTypes();
	});
    
	
    // Change div Size
    $('#block_lg').on('click', function(){
        $('.file-box').removeClass('col-lg-3');
        $('.file-box').addClass('col-lg-12');
    });
    $('#block_sm').on('click', function(){
        $('.file-box').removeClass('col-lg-12');
        $('.file-box').addClass('col-lg-3');
    });
    $('.block_expand').on('click', function(){
        var block = $(this).parents(".file-box");
        if(block.hasClass('col-lg-3')){
            block.removeClass('col-lg-3');
            block.addClass('col-lg-12');
        }else{
            block.removeClass('col-lg-12');
            block.addClass('col-lg-3');
        }
    });
    
    
    
    /*===sweetalert===*/
    $('.successSweet').click(function () {
        swal({
			title: new_corr_scss_title,
			text: new_corr_scss_desc,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'success'
        });
    });

    $('.deleteBtn').click(function () {
        swal({
                title: new_corr_fire_title,
                text: new_corr_fire_desc,
                type: "warning",
                showCancelButton: true,
                confirmButtonColor: "#DD6B55",
                confirmButtonText: del_yes_delete,
                cancelButtonText: new_corr_cncl,
                closeOnConfirm: false,
                closeOnCancel: false
            },
            function (isConfirm) {
                if (isConfirm) {
                    swal({title: del_deleted, text: del_deleted_success, type: "success", confirmButtonText:new_corr_ok});
                } else {
                    swal({title: new_corr_cancel, text: grid_not_deleted, type: "error", confirmButtonText:new_corr_ok});
                }
            });
    });

        
    });





function EditMode(type) 
{
    if (type === true) {
        // then active edit mode
        // $('.do_receive').hide();
        $("#expand2 form :input").prop("disabled", false);
        $("#expand2 tr td:last-child").show();
        $("#expand2 tr th:last-child").show();
        // $("#expand2 .cts_btns").css('display', 'inline-block');
        $("#expand2 form").prop("hidden", false);
    } else {
        // then read only mode
        // $('.do_receive').show();
        $("#expand2 form :input").prop("disabled", true);
        $("#expand2 tr td:last-child").hide();
        $("#expand2 tr th:last-child").hide();
        // $("#expand2 .cts_btns").hide();
        $("#expand2 form").prop("hidden", true);
    }
}

function BuildMainMenu(ContainerDiv) 
{
	$.ajax(
			{
				url : 'CTSC?C=ViewActions&token=108740&viewName=CTS_GRID&categoryId='+nodeId,
				async : false
			}).then(
			function(data) {
				var taskActionBarDiv = "";
				$("#taskActionBar").html("");
				for (var i = 0; i < data.length; i++) {
					if (ContainerDiv == "tb_Actions_AcceptedButon" && data[i].Function == "acceptTransferIn()") 
					{
						if (data[i].ParentId == 0
								&& ((sessionStorage.isResponsive == '1' && data[i].Name != 'Preview') || sessionStorage.isResponsive == '0')
								&& data[i].Name != "visualTracking"
								&& data[i].Name != "SaveRank") {

							taskActionBarDiv=taskActionBarDiv + '<a class="btn btn-sm btn-secondary" onClick="'+data[i].Function+'"><i class="'+data[i].Image+'"></i> '+data[i].Text+'</a>';
						}
					} 
					else 
					{
						if (data[i].ParentId == 0) 
						{
							taskActionBarDiv=taskActionBarDiv + '<a class="btn btn-sm btn-secondary" onClick="'+data[i].Function+'"><i class="'+data[i].Image+'"></i> '+data[i].Text+'</a>';
						}
					}
				}
				$("#taskActionBar").append(taskActionBarDiv);
			}).fail(function(xhre) {
		alert(1);
	});
}


function LoadTransfer(result){
	
	$("#transferInfo").html("");
	$("#folderInfo").html("");
	var li = "";
	var obj = result[0];
	var li2 = "";
	var obj2 = result[1];
	/*for (var i = 0; i < obj.length; i++) 
	{
		for ( var index in obj[i]) 
		{
				li += '<li><strong>'
						+ index
						+ '</strong>&nbsp;<span>'
						+ obj[i][index]
						+ '</span></li>';
		}
	}*/
	for (var i = 0; i < obj2.length; i++) 
	{
		for ( var index in obj2[i]) 
		{
				li2 += '<li><strong>'
						+ index
						+ '</strong>&nbsp;<span>'
						+ obj2[i][index]
						+ '</span></li>';
		}
    }
	//$("#transferInfo").append(li);
	$("#folderInfo").append(li2);
			
}


function BuildIhalati(JArray){
	 debugger;
	$("#LoadLinkTableHidden").val("yes");
	$("#LoadAttachmentsHidden").val("yes");
	$("#LoadReplyTemplatesHidden").val("yes");
	$("#LoadReplyTemplatesHidden2").val("yes");
	$("#LoadNotesHidden").val("yes");
	$("#LoadVisualTrackHidden").val("yes");
	$("#LoadNonArchivedHidden").val("yes");
	 $('.nav-tabs a[href="#screen-1"]').tab('show');
 	$("#taskActionBar").html("");
   var obj = JArray[2];
   for (var i = 0; i < obj.length; i++) 
	{
		for ( var index in obj[i]) 
		{
				var key=index;
				var value=obj[i][index];
				
				if(key=="LABEL"){
					 $("#expand2 .transaction_title").text(value);
					
				}else if(key=="REFERENCE_NUMBER"){
					
					 $("#expand2 .transaction_id").text(value);
					 $('#ReferenceNumberHidden').val(value);
						
				}else if(key=="SOURCE"){
					 $("#expand2 .from_department").text(value);
						
				}else if(key=="TARGET"){
					 $("#expand2 .to_department").text(value);
						
				}else if(key=="PRIORITY"){
					 $("#expand2 .c_priority").text(value);
					 
						
				}else if(key=="PRIVACY"){
					 $("#expand2 .c_privacy").text(value);
						
				}else if(key=="PRIORITY_ID"){
					 $('#PriorityHidden').val(value);
						
				}else if(key=="PRIVACY_ID"){
					 $('#PrivacyIdHidden').val(value);
						
				}
				else if(key=="ACCEPTED"){
					globalRow.ACCEPTED=value;
					 $('#AcceptedHidden').val(value);
					 
					 
				}else if(key=="FolderView"){
			
					 $('#FolderViewHidden').val(value);
				}
				else if(key=="TEMPLATE_VIEW"){
					
					 $('#TemplateViewHidden').val(value);
					 
				}else if(key=="LOCKEDBY"){
					
					 $('#LockedByHidden').val(value);
					 
				}else if(key=="IS_NEW"){
					
					 $('#IsNewHidden').val(value);
					 
				}else if(key=="TRANSFER_TO"){
					
					 $('#TransferToHidden').val(value);
				}
				
		}
	}
   
   var referenceNumber = $('#ReferenceNumberHidden').val();
	var referenceNumberAr = convertNumberToArabic(referenceNumber);
	if($("#PrivacyIdHidden").val() > 1)
	{
		referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
	}
   	$("#expand2 .transaction_id").html(referenceNumberAr);
   
/*     $("#expand2 .transaction_title").text(transaction_data.LABEL);
     $("#expand2 .transaction_id").text(transaction_data.REFERENCE_NUMBER);
     $("#expand2 .from_department").text(transaction_data.SOURCE);
     $("#expand2 .to_department").text(transaction_data.TARGET);
     $('.c_flags li.c_priority .btn').html(transaction_data.PRIORITY);
     $('.c_flags li.c_privacy .btn').text(transaction_data.PRIVACY);
     
     
     */
     
     
     
     
     //
     if ( $('#PriorityHidden').val() == "1" ) 
     {
         $("#expand2 .mail-box-header").attr('class', 'mail-box-header success-element-details');
         $('#only_transaction').attr('class','btn btn_cbig2 btn-circle btn-primary');

     }
     if ( $('#PriorityHidden').val() == "2" ) 
     {
         $("#expand2 .mail-box-header").attr('class', 'mail-box-header info-element-details');
         $('#only_transaction').attr('class','btn btn_cbig2 btn-circle btn-success');
     }
     if ( $('#PriorityHidden').val() == "3" ) {
         $("#expand2 .mail-box-header").attr('class', 'mail-box-header warning-element-details');
         $('#only_transaction').attr('class','btn btn_cbig2 btn-circle btn-warning');
     }
     if ( $('#PriorityHidden').val() == "4" ) {
         $("#expand2 .mail-box-header").attr('class', 'mail-box-header danger-element-details');
         $('#only_transaction').attr('class','btn btn_cbig2 btn-circle btn-danger');
     }
     //
    /* if ( transaction_data['c_late'] == "1" ) {
         $('.mail-box-header h2 .badge-danger').css('display','inline-block');
     }else{
         $('.mail-box-header h2 .badge-danger').css('display','none');
     }

     if ( transaction_data['c_attachment'] == "1" ) {
         $('.c_flags li.is_attachment').css('display','inline-block');
     }else{
         $('.c_flags li.is_attachment').css('display','none');
     }*/

     
     $('.transaction_data').removeClass('no_transaction');
     $('.transaction_data').addClass('sk-loading');
     if(MenuMode=="Inbox")
     {
     	if($('AcceptedHidden').val() == "1" )
     	{
     		$('.c_flags li.is_received').css('display','inline-block');
     		$('.do_receive').hide();
     		$('.do_reject').hide();
             EditMode(true);
     		BuildMainMenu('tb_Actions');
     	} 
     	else 
     	{
     		$('.c_flags li.is_received').css('display','none');
     		$('.do_receive').show();
     		$('.do_reject').show();
             EditMode(false);
     	}
     } 
     else if(MenuMode=="Created")
     {
     	$('.do_receive').hide();
     	$('.do_reject').hide();
         EditMode(true);
 		BuildMainMenu('tb_Actions');
     } 
     else 
     {
     	$('.do_receive').hide();
     	$('.do_reject').hide();
         EditMode(false);
 		BuildMainMenu('tb_Actions');
     }
     
  
		LoadTransfer(JArray);
     setTimeout(function(){ $('.transaction_data').removeClass('sk-loading'); }, 500);
     
     loadLatestAttachment();
	
}
