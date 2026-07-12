var templateView = "";
var	documentCategoryId = "";
var cts_folder_template_id="";
var sectionsJson=null ;


function laodTemplates(){

	if(globalRow.ACCEPTED != "1") {
		$("#templatesList").empty();
	}
	if($("#LoadReplyTemplatesHidden").val()=="yes"){
		
		$("#templatesList").empty();
	
		cancelLetterReply();
	
	cts_folder_template_id="";
	 var documentCategory = $('#DocumentCatgeoryHidden').val();
		var documentId = $('#DocumentIdHidden').val();
		var transferId = $('#TransferIdHidden').val();
	
    $.ajax({
        url:'TemplateManagementServlet?C=TemplatesNew&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + documentCategory + '&documentId=' + documentId  + '&transferId=' + transferId+'&IsTemplate=false&Type=G',
        cache: false
        ,type        : 'POST'
    }).then(function (data) {
    	
    	$("#LoadReplyTemplatesHidden").val("no");
    	
		
    	for(var i = 0 ; i < data.length ; i++){
			var path = data[i].Path;
			var name = data[i].Name;
			var viewName = data[i].VIEW_NAME;
			var id = data[i].ID;
			
			$("#templatesList").append('<li class="active" ><a href="#" onclick="viewTemplate(\'' + path + '\',\'' + name + '\','+ id +',\''+ viewName +'\');" >'+ name +'</a></li>');
		}
    });
	} 
}

function viewTemplate(path, name, id, viewName) {
	 debugger;
	 	var documentCategory = $('#DocumentCatgeoryHidden').val();
        var token = $("#TokenHidden").val();
        templateView = viewName;
		    documentCategoryId = id;
		var url = 'WorkspaceServlet?C=templatesiew&token=' + token + '&documentCategory=' + documentCategory + '&viewName=' + viewName + '&cts_folder_template_id=' + cts_folder_template_id ;
        $.ajax({
            url: url,
            cache: false
            ,type        : 'POST'
        }).then(function (data) {
			$('#templatesList').hide();
			$("#generateLetterGoing").prop("hidden", false);
			$("#cancelLetterGoing").prop("hidden", false);
			sectionsJson=JSON.parse(data.sections);
			populateForm(JSON.parse(data.sections));
			
			$(".hijri-date").hijriDatePicker({
				locale: "ar-sa",
				allowInputToggle: true,
				isRTL: true,
				// viewMode:'months',
				keepOpen: false,
				useCurrent: false,
				hijri: true,
				//debug: true,
				showClear: false,
				showTodayButton: false,
				showClose: false,
				showSwitcher: false,
				icons: {
					previous: '<i class="fa fa-angle-double-right"></i>',
					next: '<i class="fa fa-angle-double-left"></i>',
					today: 'تاريخ اليوم',
					clear: 'حذف',
					close: 'اغلاق'
				}
			});
			$(".gregorian-date").hijriDatePicker({
				locale: "ar-sa",
				allowInputToggle: true,
				isRTL: true,
				// viewMode:'months',
				keepOpen: false,
				useCurrent: false,
				hijri: false,
				//debug: true,
				showClear: false,
				showTodayButton: false,
				showClose: false,
				showSwitcher: false,
				icons: {
					previous: '<i class="fa fa-angle-double-right"></i>',
					next: '<i class="fa fa-angle-double-left"></i>',
					today: 'تاريخ اليوم',
					clear: 'حذف',
					close: 'اغلاق'
				}
			});
        });
		
		    
		
        
$("#replyLetterForm").removeAttr('hidden');

}

function generateLetterReply() {
	
  

	$("#replyLetterForm").validate().settings.ignore = ":disabled,:hidden";
    
    var isValid = $("#replyLetterForm").valid();
        
	if(!isValid){
		$("#generateLetterGoing").show();		
		return true;
	}else{
		$("#generateLetterGoing").hide();
	}
	
	$('.transaction_data').addClass('sk-loading');  
	var metadata = {};

	metadata=getMetadataofSections(sectionsJson);
	
	
	var MULTIPLE_LETTER=$("#MULTIPLE_LETTER").is(":checked");
	var data = {documentCategoryId: documentCategoryId, 
	             templateView:templateView,
	             documentId: $('#DocumentIdHidden').val() ,
			transferId: $('#TransferIdHidden').val(),
			folderTemplateId:cts_folder_template_id,
			type:'G',
			MULTIPLE_LETTER: MULTIPLE_LETTER,
			recipientEntitiesCount: recipientEntitiesCount,
	     	metadata: JSON.stringify(metadata)  };

	
	
	$.ajax({
		type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
		url         : 'TemplateManagementServlet?C=createletterreply', // the url where we want to POST
		data        :data, // our data object
		 async: false,
		    dataType: 'json',
	}).then(function (data) {
		$('.transaction_data').removeClass('sk-loading');  
		$('#templatesList').show();
		$('#main-section').empty();
		$("#replyLetterForm").attr('hidden',true);
		$("#generateLetterGoing").prop("hidden", true);
		$("#cancelLetterGoing").prop("hidden", true);
		openGridViewer(data.itemId,data.attachmentId,data.approvalStatus);
		cts_folder_template_id="";
		$("#LoadAttachmentsHidden").val("yes");
		swal.fire({
			title: new_corr_scss_title,
			text: new_corr_scss_desc,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'success'
		});
		
		$("#generateLetterGoing").show();

	});
}


function populateForm(sections) {
debugger;
	$(".section").each(function() {
		var tableId = $(this).data("tableid");
		var sectionId = $(this).attr("id");
		var sectionMetadata = sections[sectionId];
		populateSection($(this), sectionMetadata);
		$("#CREATION_DATE_HIJRI").val(moment().format('iYYYY/iMM/iDD'));
	});
}

function cancelLetterReply(){
	
	$('#templatesList').show();
	$('#generateLetter-section').empty();
	$('#main-section').empty();
	$("#generateLetterGoing").prop("hidden", true);
	$("#cancelLetterGoing").prop("hidden", true);
	$("#replyLetterForm").attr('hidden',true);
}

function EditReplyLetter(attachmentId){
	
	
	 $.ajax({
	        url:'WorkspaceServlet?C=gettemplatedetails&attachmentId=' + attachmentId,
	        cache: false
	        ,type        : 'POST'
	    }).then(function (data) {
	    	documentCategoryId=data.document_catgory_id;
			 templateView=data.view_name;
	    	 cts_folder_template_id=data.cts_folder_template_id;
	    	 cancelLetterReply();
	    	 $('.nav-tabs a[href="#screen-4"]').tab('show');
	    	 
	    	 viewTemplate("","",documentCategoryId,templateView);
	    });
	
}
