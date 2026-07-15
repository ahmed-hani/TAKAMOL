
$(document).ready(function(){
    console.log('run on page load');
    $('#form1').show();
    var noOfPages = {
    		Closed : '${tr.daem_Status_Closed}'
    	};
    	var selectedVal = $('#sel');
    	$.each(noOfPages, function(val, text) {
    		selectedVal.append(
    	        $('<option></option>').val(val).html(text)
    	    );
    	});
    buildTable();
});

function buildTable(){
	
	$("#sel").on("change",function(){
		$("#tbDetails tbody").closest('tr').remove();
		var i = 0;
		
        $.ajax({
            type: "POST",
            beforeSend: function(){
                $('.ajax-loader').css("visibility", "visible");
              },
            url: document.getElementById("ActionsUrlHidden").value + 'getincidents&selectedValue= '+$("#sel").val() + '&requesterName='+document.getElementById("UserCode").value,
            data: "", //JSON.parse(postedData),
            contentType: "application/json; charset=utf-8",
            dataType: "json",
            success: function (msg) {
            	$("#tbDetails tbody").empty();
            	if(msg.length > 0){
    	            $.each(msg, function (index, obj) {
    	            	$("#tbDetails tbody").append("<tr class='UnderlineRow'><td style='white-space: pre-line;'>" + ++i + "</td><td style='white-space: pre-line;'>" + obj.IncidentID + "</td><td style='white-space:pre;'>" + obj.Description + "</td><td style='white-space: pre-line;'>" + obj.StatusOpen + "</td><td style='white-space: pre-line;'>" + obj.Status+ "</td><td style='white-space: pre;'>" + obj.Solution+ "</td><td style='white-space: pre-line;'>" + obj.IncidentDate + "</td></tr>");
    	            });
            	}
            },
              complete: function(){
            	    $('.ajax-loader').css("visibility", "hidden");
            	  }
        });	
    });
	$.ajax({
        type: "GET",
        url: document.getElementById("ActionsUrlHidden").value + 'getincidents&selectedValue= '+$("#sel").val() + '&requesterName='+document.getElementById("UserCode").value,
        data: "", //JSON.parse(postedData),
        contentType: "application/json; charset=utf-8",
        dataType: "json",
        success: function (msg) {
        	var i = 0;
	            $.each(msg, function (index, obj) {
	            	$("#tbDetails tbody").append("<tr class='UnderlineRow'><td style='white-space: pre-line;'>" + ++i + "</td><td style='white-space: pre-line;'>" + obj.IncidentID + "</td><td style='white-space:pre;'>" + obj.Description + "</td><td style='white-space: pre-line;'>" + obj.StatusOpen + "</td><td style='white-space: pre-line;'>" + obj.Status+ "</td><td style='white-space: pre;'>" + obj.Solution+ "</td><td style='white-space: pre-line;'>" + obj.IncidentDate + "</td></tr>");
	            });
        	}
    });	
}

function getTable(){
	$.ajax({
        type: "GET",
        url: document.getElementById("ActionsUrlHidden").value + 'getincidents&selectedValue= '+$("#sel").val() + '&requesterName='+document.getElementById("UserCode").value,
        data: "", //JSON.parse(postedData),
        cache: false,
        async: false,
        contentType: "application/json; charset=utf-8",
        dataType: "json",
        success: function (msg) {
        	alert($("#sel").val());
        	var i = 0;
	            $.each(msg, function (index, obj) {
	            	$("#tbDetails tbody").append("<tr class='UnderlineRow'><td style='white-space: pre-line;'>" + ++i + "</td><td style='white-space: pre-line;'>" + obj.IncidentID + "</td><td style='white-space:pre;'>" + obj.Description + "</td><td style='white-space: pre-line;'>" + obj.StatusOpen + "</td><td style='white-space: pre-line;'>" + obj.Status+ "</td><td style='white-space: pre;'>" + obj.Solution+ "</td><td style='white-space: pre-line;'>" + obj.IncidentDate + "</td></tr>");
	            });
        	}
    });	
}

function validateDaemInputs(){
	if ($('#txtDescription').val().trim() == '')
	{
		return false;
	}
	if ($('#txtMobileNo').val().trim() == '')
	{
		return false;
	}
return true;
}

function CreateIncident()
{  
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////    
	if(validateDaemInputs()){
		window.parent.ShowConfirmation(resources_Alert, resources_daem_confirmation, function () {
			var data = {
						token: document.getElementById("TokenHidden").value,
						branchName: document.getElementById("txtBranchName").value,
						requesterName: document.getElementById("UserCode").value,
						incidentDescription: document.getElementById("txtDescription").value,
						mobileNo: document.getElementById("txtMobileNo").value,
//						filePath: document.getElementById('fileUploadInput').value,
						urgency: $("#urgency").val(),
						category: $("#category").val(),
					};
			var postedData = JSON.stringify(data);
			$.ajaxSetup({
	            global: false,
	            type: "GET",
	            url: document.getElementById("ActionsUrlHidden").value + 'createincident',
	            beforeSend: function () {
	            	$('.ajax-loader').css("visibility", "visible");
	            },
	            complete: function () {
	            	$('.ajax-loader').css("visibility", "hidden");
	            }
	        });
			$.ajax({
//				  url: document.getElementById("ActionsUrlHidden").value + 'createincident',
//				  type:"POST",
//				  beforeSend: function(){
//		                $('.ajax-loader').css("visibility", "visible");
//		              },
				  data: JSON.parse(postedData),
				  cache: false,
//				  timeout: 30000,
				  success:function(datasuccess)
				  {
					  $('#event').html(datasuccess).delay(2000);
					  var res = JSON.stringify(datasuccess) ;
//					  alert("res "+res);
					  if(res.indexOf("FAILURE") || res == 'FAILURE'){
						  Alert(resources_daem_incident_failer);
					  }
					  if(res.indexOf("SUCCESS")){
						  Alert(resources_daem_incident_success);
						  location.reload();
//						  RefreshGroup();
//						  getTable();
					  }else{
						  Alert(resources_daem_incident_failer);
					  }
				  }
//			, complete: function(){
//            	    $('.ajax-loader').css("visibility", "hidden");
//            	  }
				}).fail(function (xhr) {
				  Alert(resources_CallFailed);
			  });
			});
	}
	else{
		Alert(resources_daem_FillRequeredCriteria);
		}
}
	
TriggerBrowse = function () {
//    $('#fileUploadInput').click();
};

SetFileName = function (name) {
    if (name != '') {
        if (!/(\.docx|\.doc|\.png|\.jpg|\.jpeg|\.tiff|\.pdf|\.dxf|\.dwg|\.mp4)$/i.test(name.substring(name.lastIndexOf('\\') + 1))) {
        	 window.parent.ShowAlert("error",resources_Error, resources_ChooseValidFileType);
        } else {
            var filename = name.substring(name.lastIndexOf('\\') + 1);
            document.getElementById("BrowsedFileNameHidden").value=filename;
            document.getElementById("txt_BrowsedFileName").value=filename;
        }
    }
};


/////********** CreateIncident with Attachment **********/////

//function CreateIncident()
//{
//	var xhr = new XMLHttpRequest();
//    var fd = new FormData();
//	fd.append("token", document.getElementById('TokenHidden').value);
//    fd.append("branchName", document.getElementById("txtBranchName").value);
//    fd.append("requesterName", document.getElementById("ContactGcIdHidden").value);
//    fd.append("incidentDescription", document.getElementById("txtDescription").value);
//    fd.append("mobileNo", document.getElementById('txtMobileNo').value);
//    fd.append("FilePath", document.getElementById('fileUploadInput').value);
//    fd.append("fileToUpload", document.getElementById('fileUploadInput').files[0]);
//    
//    xhr.open("POST", document.getElementById("ActionsUrlHidden").value + 'createincident');
//    xhr.onreadystatechange = function() {
//     	  if (xhr.readyState == 4 && xhr.status == 200) {
//     		  var response = jQuery.parseJSON(xhr.responseText);
//     		  alert(response);
////		     		  UploadSuccess(response.documentID,document.getElementById('fileUploadInput').value,response.CreateFromFile,response.TransferId,response.FolderView);
//     	  }
//      }
//      xhr.send(fd);
//}
