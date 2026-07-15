var mdtrDkey=0;

function ManageAttachmentDetails(uploadedAttachmentId){
	
	$("#uploadedAttachmentId").val(uploadedAttachmentId);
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
	
	setDefaultDate();
	
    $("#madTBody").empty();
    $("#uploadedAttachmentId").val('');
    mdtrDkey=0;
    refreshAttachments();
    loadLatestAttachment();
	// refreshDetailsTable();

	/*$('#manageAttachmentDetailsModal').modal({
	    backdrop: 'static',
	    keyboard: false
	})*/
}

function setDefaultDate() {
	var currentDate = new Date();

//	var res = gregorianHijriConvert(currentDate.getDate(),currentDate.getMonth()+1,currentDate.getFullYear());
	var monthh=currentDate.getMonth()+1;
	$(".gregorian-date").val(currentDate.getDate() + "-" + monthh + "-" + currentDate.getFullYear());
}

function gregorianHijriConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);
	var delta = 0;

	var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("Islamic").fromJD(JD);

	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}
function addAttachPagesDeatailsButton(){
	var pageRangeField=$("#pageRange-mad").val();
	var pageRangeSubject=$("#pageRangeSubject-mad").val();
	
	if(pageRangeField.trim()!="" && pageRangeSubject.trim()!=""){
	
	var tr='<tr id="madtr-'+mdtrDkey+'">'+
	'<td>'+$("#pageRange-mad").val()+'</td>'+
	'<td>'+$("#pageRangeSubject-mad").val()+'</td>'+
	'<td>'+
	'<a  onclick="DeleteAttachmentPagesDetails('+mdtrDkey+')" class="deleteBtn" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="حذف"></i></a>'+
	'</td>'+
	'</tr>';
	
	
      $("#madTBody").append(tr);
	
      mdtrDkey++;
      $("#pageRange-mad").val('');
      $("#pageRangeSubject-mad").val('');
	}else{
		
		$("#pagesdetailsForm").validate();
		$("#pagesdetailsForm").submit();
		return false;	
	}
}
function DeleteAttachmentPagesDetails(trDkey){
	
	$("#madtr-"+trDkey).remove();
	
	
}


function saveAttachDeatailsButton(){
	var rowCount = $('#madTBody >tr').length;
	
	if(rowCount>0){
		
		var PagesDetailsArray=[];
		 
		$('#madTBody tr').each(function(){
			var countt=0;
			 var jsonn={};
		    $(this).find('td').each(function(){
		    	
		    	if(countt==0){
		    		jsonn.Pages=$(this).text();
		    	}else if(countt==1){
		    		jsonn.Subject=$(this).text();
		    	}
		    	
		    	countt++;
		    });
		    PagesDetailsArray.push(jsonn);
		});
		
		var referenceNumber= $("#ReferenceNumberHidden").val();
		if(referenceNumber==undefined)
			referenceNumber=$("#referenceNumber").val();
		 var MAinjsonn={};
		 MAinjsonn.PagesDetailsArray=PagesDetailsArray;
		 MAinjsonn.referenceNumber=referenceNumber;

		 var attachmentId=$("#uploadedAttachmentId").val();
		 MAinjsonn.attachmentId=attachmentId;
		 var data = JSON.stringify(MAinjsonn);
	    	$.ajax({
	    		type: 'POST',
	            url: 'WorkspaceServlet?C=saveattachmentdetails&AttachmentDetailsArray='+data,
             dataType: 'json',
             encode: true,
             contentType: 'application/json; charset=utf-8',
	            success:function(data)
	            {
	            	
	            	
	                  	Swal.fire({
	                  		title: new_corr_scss_title,
	            			text: new_corr_attach_sucs,
	                          icon: 'success',
	                          confirmButtonText: new_corr_ok,
	                      });
	                  	
	                 
	                 $("#madTBody").empty();
	                 $("#uploadedAttachmentId").val('');
	                 $('#manageAttachmentDetailsModal').modal('toggle');
	                 mdtrDkey=0;
	                 refreshAttachments();
	                 loadLatestAttachment();
					 refreshDetailsTable();
	            }
				}).fail(function (xhr) {
					Swal.fire({
                     title: 'خطأ',
                     text: 'هناك بعض الأخطاء',
                     icon: 'warning',
                     confirmButtonText: new_corr_ok,
                 });
	        });
		
		 
      
	}else{
		
		 $("#pageRange-mad").val('');
	     $("#pageRangeSubject-mad").val('');
		 $("#pagesdetailsForm").validate();
		 $("#pagesdetailsForm").submit();
	}
}


function closeAttachmentDetailsModel(){
	
	var attachmentId=$("#uploadedAttachmentId").val();
	 $.ajax({
	        url: 'WorkspaceServlet?C=deleteattachement&attachmentId=' + attachmentId,
	            type        : 'POST'
	    }).then(function (result) {
              $("#madTBody").empty();
              $("#uploadedAttachmentId").val('');
              mdtrDkey=0;
	        	 refreshAttachments();
	        	 loadLatestAttachment();
	    }).fail(function () {
	        HideMask();
	    });
	
	
}

