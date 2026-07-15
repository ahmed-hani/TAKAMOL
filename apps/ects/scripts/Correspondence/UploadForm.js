var delegatedUserGctCode = "";
$(document).ready(function () {
	
	$('.emptyOverlay').css('display', 'flex');
	
	loadScript("apps/ctsc/scripts/jstree.js", function() {
	});
	loadScript("apps/ctsc/scripts/jstree.min.js", function() {
	});
	/* ALS - Issue 69
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + GetQueryString('DocumentId') + '&fromWhere=uploadForm'
    }).then(function () {
    }).fail(function () {
    });*/
	
});
SetFileName = function (name) {
    if (name != '') {
        if (!/(\.docx|\.doc|\.png|\.jpg|\.jpeg|\.tif|\.tiff|\.pdf|\.dxf|\.dwg|\.mp4|\.xlsx|\.csv)$/i.test(name.substring(name.lastIndexOf('\\') + 1))) {
        	 window.parent.ShowAlert("error",resources_Error, resources_ChooseValidFileType);
        } else {
            var filename = name.substring(name.lastIndexOf('\\') + 1);
            $("#BrowsedFileNameHidden").val(filename);
            $("#txt_BrowsedFileName").html(filename);
        }
    }
};
TriggerBrowse = function () {
    $('#fileUploadInput').click();
};

function __doPostBack(eventTarget, eventArgument) {
	  
    var xhr = new XMLHttpRequest();
    var fd = new FormData();
	debugger ;
    fd.append("token", document.getElementById('Token').value);
    fd.append("folderId", $("#attachmentStructureList").val() + "S");
    //fd.append("AttId", document.getElementById('AttIdHidden').value); //
    fd.append("AttId", ""); //
    fd.append("documentId", $("#DocumentIdHidden").val() ? $("#DocumentIdHidden").val() : $("#documentId").val());
    fd.append("documentCategory", $("#DocumentCatgeoryHidden").val() ? $("#DocumentCatgeoryHidden").val() : $("#category").val());
    fd.append("FilePath", document.getElementById('fileUploadInput').value);
    //fd.append("fromWhere", document.getElementById('fromWhere').value); //
    fd.append("fromWhere", ""); //
    //fd.append(document.getElementById("ActionsUrlHidden").value , "Upload");
    fd.append("CTSC?C=" , "Upload");
    fd.append("fileToUpload", document.getElementById('fileUploadInput').files[0]);
    //fd.append("Reupload", document.getElementById('ReuploadHidden').value); //
    fd.append("Reupload", ""); //
    //fd.append("DocumentIdTask", document.getElementById('DocumentIdTaskHidden').value); //
    fd.append("DocumentIdTask", ""); //
    fd.append("TransferId", $("#TransferIdHidden").val() ? $("#TransferIdHidden").val() : $("#transferId").val());
    //fd.append("nodeId", document.getElementById("NodeId").value); //
    fd.append("nodeId", ""); //
    //fd.append("delegatedUserGctId", GetQueryString('delegatedUserGctId')); //
    fd.append("delegatedUserGctId", ""); //
    //delegatedUserGctCode = GetQueryString('delegatedUserGctId');
    delegatedUserGctCode = "";
    // mfd - issue m168 ->
    if(sessionStorage.archiveConfirm == "true"){
        fd.append("archiveConfirm", sessionStorage.archiveConfirm);
    }
	else
	debugger;
		fd.append("archiveConfirm", "false")
    sessionStorage.archiveConfirm="false";
    
    fd.append("attachmentCategory", $("#attachment_type").val()); //
	
    fd.append("privacyId", $("#PrivacyIdHidden").val() ? $("#PrivacyIdHidden").val() : $("#PRIVACY").val());
    
    // mfd - issue m168 <-
    var CurrentPathName = unescape(location.pathname); // get current PathName in plain ASCII	
    var CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1); 
    var originalAttchNum = 0;
	var fileInput = document.getElementById('fileUploadInput');
	var file = fileInput.files[0];
	var maxSize = 200 * 1024 * 1024; // 200 MB in bytes
    if($("#OriginalAttachNum").length)
    	originalAttchNum = $("#OriginalAttachNum").val();
    
    if(originalAttchNum > 0 && $("#attachmentStructureList").val() == 1){
    	
		Swal.fire({
			title: new_corr_warning,
			text: new_corr_cnt_upload_m,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
		$('.ibox-content').removeClass('sk-loading');
		xhr.abort(); 
		return;

    } 	else  if (file.size ==0) {
	debugger;		   
			        Swal.fire({
			            title: new_corr_warning,
			            text: resource_file_damaged,
			            icon: 'warning',
			            confirmButtonText: new_corr_ok
			        });
					$('.ibox-content').removeClass('sk-loading');
							xhr.abort(); 
							return;
			       
			    }
	
	
	else  if (file.size > maxSize) {
debugger;		   
		        Swal.fire({
		            title: new_corr_warning,
		            text: resource_max_size_attach,
		            icon: 'warning',
		            confirmButtonText: new_corr_ok
		        });
				$('.ibox-content').removeClass('sk-loading');
						xhr.abort(); 
						return;
		       
		    }
	
	
	else{
    	
    	xhr.open("POST", CurrentPath+'UploadFile');
    	xhr.onreadystatechange = function() {
    		if (xhr.readyState == 4 && xhr.status == 200) {
    			var response = jQuery.parseJSON(xhr.responseText);
    			if((response.error != null && response.error != "") || response.documentID == "") {
    				
    				Swal.fire({
    					title: resources_error,
    					text: resource_UploadError,
    					showCloseButton: true,
    					confirmButtonText: new_corr_ok,
    					icon: 'error'
    				});
    				$('.ibox-content').removeClass('sk-loading');
    				xhr.abort(); 
    				return;
    				
    			}
    			else if(response.isOriginalMailEmpty == "false") {
    				
    				Swal.fire({
    					title: new_corr_warning,
    					text: new_corr_cnt_upload_m,
    					showCloseButton: true,
    					confirmButtonText: new_corr_ok,
    					icon: 'warning'
    				});
    				$('.ibox-content').removeClass('sk-loading');
    				xhr.abort(); 
    				return;
    				
    			}
    			else if(response.isPrivateDocument == "true") {
    				
    				Swal.fire({
    					title: new_corr_warning,
    					text: resource_private_document,
    					showCloseButton: true,
    					confirmButtonText: new_corr_ok,
    					icon: 'warning'
    				});
    				$('.ibox-content').removeClass('sk-loading');
    				xhr.abort(); 
    				return;
    				
    			}
    			UploadSuccess(response.documentID,document.getElementById('fileUploadInput').value,response.CreateFromFile,response.TransferId,response.FolderView,response.attachmentID);
				debugger;
				$("#FOLDER_DUEDATE").val($("#folderDuedate").val());
    		}
    	}
    	xhr.send(fd);
    }
}

function loadScript(url, callback)
{
    // Adding the script tag to the head as suggested before
    var head = document.getElementsByTagName('head')[0];
    var script = document.createElement('script');
    script.type = 'text/javascript';
    script.src = url;

    // Then bind the event to the callback function.
    // There are several events for cross browser compatibility.
    script.onreadystatechange = callback;
    script.onload = callback;

    // Fire the loading
    head.appendChild(script);
}

function UploadSuccess(itemId, folderName,CorrespondenceChecker,TransferId,forlderView, attachmentId) {
    $('.ibox-content').removeClass('sk-loading');
    clearUploadForm();
    loadLatestAttachment();

    ManageAttachmentDetails(attachmentId);
    if($("#OriginalAttachNum").length){    	
    	$("#OriginalAttachNum").val("1") ;
    }
	/*$.when(
		refreshAttachments(),
		clearUploadForm()
	).done(function(a) {
		Swal.fire({
			title: new_corr_scss_title,
			text: new_corr_attach_sucs,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'success'
		});
		if(allAttachments.length == 1)
			openViewer(itemId, attachmentId);
	});*/
}

function UploadAttachment() {
	if ($("#fileUploadInput").val() !== '' && $("#txt_BrowsedFileName").html() !== '') {
	 var FileTypeAccept = [ 'doc','docx','gif','jpeg','jpg','png','mp3','mp4','pdf','pps','ppsx','ppt','ppts','xls','xlsx'];

     		var fileInput = document.getElementById('fileUploadInput');
     		var filename = fileInput.files[0].name;
     		var arr = filename.split(".");
     		var filetype = arr.pop();

     		if(FileTypeAccept.includes(filetype)){

     /*	 var fname=$("#txt_BrowsedFileName").html();
     	 if (fname.indexOf('\u0650') > -1 || fname.indexOf('\u0651') > -1 || fname.indexOf('\u0652') > -1 || fname.indexOf('\u0653') > -1 ||
     			 fname.indexOf('\u0654') > -1 || fname.indexOf('\u0655') > -1 || fname.indexOf('\u0656') > -1 || fname.indexOf('\u0657') > -1 ||
     			 fname.indexOf('\u0658') > -1 || fname.indexOf('\u0659') > -1 || fname.indexOf('\u065A') > -1 || fname.indexOf('\u065B') > -1 ||
     			 fname.indexOf('\u065C') > -1 || fname.indexOf('\u065D') > -1 || fname.indexOf('\u065E') > -1 || fname.indexOf('\u065F') > -1  )
     	 {
     		 Swal.fire({
     				title: new_corr_warning,
     				text: resources_FileNameContainsSpecialCharacters,
     				showCloseButton: true,
     				confirmButtonText:new_corr_ok,
     				icon: 'warning'
     			});
     	   return;
     	 }
     	*/
     		$('.ibox-content').addClass('sk-loading');

     	    /*$("#DocumentIdHidden").val(GetQueryString('DocumentId'));
     	    $("#FileIdHidden").val(GetQueryString('folderId'));
     	    $("#AttIdHidden").val(GetQueryString('fileId'));
     	    $("#DocumentCategoryHidden").val(GetQueryString('documentCategory'));
     	    $("#ReuploadHidden").val(GetQueryString('Reupload'));
     	    $("#DocumentIdTaskHidden").val(GetQueryString('DocumentIdTask'));
     	    $("#TransferIdHidden").val(GetQueryString('TransferId'));
     	    $("#fromWhere").val(GetQueryString('fromWhere'));*/
     	    __doPostBack('SaveButton','');

     		}else{
     			Swal.fire({
     				title: new_corr_warning,
     				text: resource_FileTypeMsg,
     				showCloseButton: true,
     				confirmButtonText:new_corr_ok,
     				icon: 'warning'
     			});
     		}
/*	 var fname=$("#txt_BrowsedFileName").html();
	 if (fname.indexOf('\u0650') > -1 || fname.indexOf('\u0651') > -1 || fname.indexOf('\u0652') > -1 || fname.indexOf('\u0653') > -1 || 
			 fname.indexOf('\u0654') > -1 || fname.indexOf('\u0655') > -1 || fname.indexOf('\u0656') > -1 || fname.indexOf('\u0657') > -1 || 
			 fname.indexOf('\u0658') > -1 || fname.indexOf('\u0659') > -1 || fname.indexOf('\u065A') > -1 || fname.indexOf('\u065B') > -1 || 
			 fname.indexOf('\u065C') > -1 || fname.indexOf('\u065D') > -1 || fname.indexOf('\u065E') > -1 || fname.indexOf('\u065F') > -1  )
	 {
		 Swal.fire({
				title: new_corr_warning,
				text: resources_FileNameContainsSpecialCharacters,
				showCloseButton: true,
				confirmButtonText:new_corr_ok,
				icon: 'warning'
			});
	   return;
	 }
	*/
//		$('.ibox-content').addClass('sk-loading');
		
	    /*$("#DocumentIdHidden").val(GetQueryString('DocumentId'));
	    $("#FileIdHidden").val(GetQueryString('folderId'));
	    $("#AttIdHidden").val(GetQueryString('fileId'));
	    $("#DocumentCategoryHidden").val(GetQueryString('documentCategory'));
	    $("#ReuploadHidden").val(GetQueryString('Reupload'));
	    $("#DocumentIdTaskHidden").val(GetQueryString('DocumentIdTask'));
	    $("#TransferIdHidden").val(GetQueryString('TransferId'));
	    $("#fromWhere").val(GetQueryString('fromWhere'));*/
//	    __doPostBack('SaveButton','');
	}
	else{
		Swal.fire({
			title: new_corr_warning,
			text: new_corr_insert_file,
			showCloseButton: true,
			confirmButtonText:new_corr_ok,
			icon: 'warning'
		});
	}

}

function clearFileName() {
    $("#txt_BrowsedFileName").html("");
}

function clearUploadForm() {
	$('#attachmentStructureList').val(1).trigger('change');
	$("#fileUploadInput").val('');
	if($("#fileInputDiv").hasClass("fileinput-exists")) {
		$("#fileInputDiv").removeClass("fileinput-exists");
		$("#fileInputDiv").addClass("fileinput-new");
	}
	clearFileName();
}



function openViewer(newItemId, attachmentId,approvalStatus) {
	var mode = "Inbox";//GetQueryString('mode');
	var token = $("#usercode").val();
	//var language = $('#LanguageHidden').val().toLowerCase();
	var language = $("#language").val();
	//var viewMode = document.getElementById('ViewModeHidden').value;
	var viewMode = "";
	var folderId = $("#DocumentIdHidden").val() ? $("#DocumentIdHidden").val() : $("#documentId").val()
	var menuMode = $("#MenuMode").val();
	var searchPage = $("#SearchPage").val();
	var transferId = $("#TransferIdHidden").val()!="" ?  $("#TransferIdHidden").val() : globalRow.PARENT_TRANSFER;
	
	//url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId=" + newItemId + 
	url = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId=" + newItemId + 
	"&AttachmentId=" + attachmentId + "&UserToken=" + token + "&Language=" + language + "&documentMode='" + mode +
	"'&folderId=" + folderId + "&transferId=" + transferId + "&comingFrom='MainViewer'&viewMode='" + viewMode +
	"'&documentCategory=" + $('#DocumentCatgeoryHidden').val() +"&isApproveRequired="+approvalStatus;
	
	$("#pdfContent").find("iframe")[0].src = url;
	$('.emptyOverlay').css('display', 'none');
}