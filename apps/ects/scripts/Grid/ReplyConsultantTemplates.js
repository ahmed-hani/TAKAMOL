var templateView = "";
var	documentCategoryId = "";
var cts_folder_template_id="";
var sectionsJsonA=null ;


function loadConsultantTemplates(){
	if(globalRow.ACCEPTED != "1") {
		$("#templatesList2").empty();
	}
	if($("#LoadReplyTemplatesHidden2").val()=="yes"){
		
		$("#templatesList2").empty();
	
		cancelConsultantReply();
	
	cts_folder_template_id="";
	 var documentCategory = $('#DocumentCatgeoryHidden').val();
		var documentId = $('#DocumentIdHidden').val();
		var transferId = $('#TransferIdHidden').val();
	
    $.ajax({
        url:'TemplateManagementServlet?C=TemplatesNew&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + documentCategory + '&documentId=' + documentId  + '&transferId=' + transferId+'&IsTemplate=false&Type=C',
        cache: false
        ,type        : 'POST'
    }).then(function (data) {

    	$("#LoadReplyTemplatesHidden2").val("no");
    			
    	for(var i = 0 ; i < data.length ; i++){
			var path = data[i].Path;
			var name = data[i].Name;
			var viewName = data[i].VIEW_NAME;
			var id = data[i].ID;
			
			$("#templatesList2").append('<li class="active" ><a href="#" onclick="viewTemplate2(\'' + path + '\',\'' + name + '\','+ id +',\''+ viewName +'\');" >'+ name +'</a></li>');
		}   
    });	
	} 
}

function viewTemplate2(path, name, id, viewName) {
	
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
			$('#templatesList2').hide();
			$("#generateLetterGoing2").prop("hidden", false);
			$("#cancelLetterGoing2").prop("hidden", false);
		debugger;
			sectionsJsonA=JSON.parse(data.sections);
			populateForm2(JSON.parse(data.sections));
			x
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
        
$("#replyLetterForm2").removeAttr('hidden');
}

function generateConsultantReply() {
	
  

	$("#replyLetterForm2").validate().settings.ignore = ":disabled,:hidden";
    
    var isValid = $("#replyLetterForm2").valid();
        
	if(!isValid){
		$("#generateLetterGoing2").show();		
		return true;
	}else{
		$("#generateLetterGoing2").hide();
	}
	
	$('.transaction_data').addClass('sk-loading');  
	var metadata = {};
	sectionsJsonA["main-section2"]=sectionsJsonA["main-section"];
	delete sectionsJsonA['main-section'];
	debugger;
	metadata=getMetadataofSections(sectionsJsonA);
	
	
	metadata["main-section"]= metadata["main-section2"];
	delete metadata['main-section2'];
	
	var data = {documentCategoryId: documentCategoryId, 
	             templateView:templateView,
	             documentId: $('#DocumentIdHidden').val() ,
			transferId: $('#TransferIdHidden').val(),
			folderTemplateId:cts_folder_template_id,
			type:'C',
	     	metadata: JSON.stringify(metadata)  };

	
	
	$.ajax({
		type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
		url         : 'TemplateManagementServlet?C=createletterreply', // the url where we want to POST
		data        :data, // our data object
		 async: false,
		    dataType: 'json',
	}).then(function (data) {
		$('.transaction_data').removeClass('sk-loading');  
		$('#templatesList2').show();
		$('#main-section2').empty();
		$("#replyLetterForm2").attr('hidden',true);
		$("#generateLetterGoing2").prop("hidden", true);
		$("#cancelLetterGoing2").prop("hidden", true);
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
		
		$("#generateLetterGoing2").show();

	});
}

function cancelConsultantReply(){
	
	$('#templatesList2').show();
	$('#generateLetter-section2').empty();
	$('#main-section2').empty();
	$("#generateLetterGoing2").prop("hidden", true);
	$("#cancelLetterGoing2").prop("hidden", true);
	$("#replyLetterForm2").attr('hidden',true);
}

function EditConsultantReply(attachmentId){
	
	
	 $.ajax({
	        url:'WorkspaceServlet?C=gettemplatedetails&attachmentId=' + attachmentId,
	        cache: false
	        ,type        : 'POST'
	    }).then(function (data) {
	    	documentCategoryId=data.document_catgory_id;
			 templateView=data.view_name;
	    	 cts_folder_template_id=data.cts_folder_template_id;
	    	 cancelLetterReply();
	    	 $('.nav-tabs a[href="#screen-9"]').tab('show');
	    	 
	    	 viewTemplate2("","",documentCategoryId,templateView);
	    });
	
}

function populateForm2(sections) {

	$(".section2").each(function() {
		var tableId = $(this).data("tableid");
		var sectionId = $(this).attr("id");
		var sectionMetadata = sections["main-section"];
		populateSection($(this), sectionMetadata);
	});
}
