var delegatedUserGctCode = "";
$(document).ready(function () {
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
		if (!/(\.docx|\.doc|\.png|\.jpg|\.jpeg|\.tiff|\.pdf)$/i.test(name.substring(name.lastIndexOf('\\') + 1))) {
			window.parent.ShowAlert("error",resources_Error, resources_ChooseValidFileType);
		} else {
			var filename = name.substring(name.lastIndexOf('\\') + 1);
			document.getElementById("BrowsedFileNameHidden").value=filename;
			document.getElementById("txt_BrowsedFileName").value=filename;
		}
	}
};
TriggerBrowse = function () {
	$('#fileUploadInput').click();
};

function __doPostBack(eventTarget, eventArgument) {
	var xhr = new XMLHttpRequest();
	var fd = new FormData();
	fd.append("token", document.getElementById('TokenHidden').value);
	fd.append("folderId", document.getElementById('FileIdHidden').value);
	fd.append("AttId", document.getElementById('AttIdHidden').value);
	fd.append("documentId", document.getElementById('DocumentIdHidden').value);
	fd.append("documentCategory", document.getElementById('DocumentCategoryHidden').value);
	fd.append("FilePath", document.getElementById('fileUploadInput').value);
	fd.append("fromWhere", document.getElementById('fromWhereHidden').value);
	fd.append(document.getElementById("ActionsUrlHidden").value , "Upload");
	fd.append("fileToUpload", document.getElementById('fileUploadInput').files[0]);
	fd.append("Reupload", document.getElementById('ReuploadHidden').value);
	fd.append("DocumentIdTask", document.getElementById('DocumentIdTaskHidden').value);
	fd.append("TransferId", document.getElementById('TransferIdHidden').value);
	fd.append("delegatedUserGctId", GetQueryString('delegatedUserGctId'));
	delegatedUserGctCode = GetQueryString('delegatedUserGctId');
	// mfd - issue m168 ->
	if(sessionStorage.archiveConfirm=="true"){
		fd.append("archiveConfirm", sessionStorage.archiveConfirm);
	}
	sessionStorage.archiveConfirm="false";
	// mfd - issue m168 <-

var userCodee=document.getElementById('userCodeHidden').value;

	var myFormData = { key: document.getElementById('keyHidden').value,
			userCode: userCodee,
			dkey: document.getElementById('dkeyHidden').value,
			attachmentId: document.getElementById('attachmentIdHidden').value,
			pageId: document.getElementById('pageIdHidden').value,   
			nodeId: parent.parent.document.getElementById('hd_nodeId').value,   
			fileUploadInput: document.getElementById('fileUploadInput').files[0]};
	var formData = new FormData();
	debugger;
	for (var key in myFormData) {  
	
		formData.append(key, myFormData[key]);
	}
	
	 var CurrentPathName = unescape(location.pathname); // get current PathName in plain ASCII	
	    var CurrentPath = CurrentPathName.substring(0, CurrentPathName.lastIndexOf("/") + 1); 
	$.ajax({
		url : CurrentPath+'EctsmUploadFileViewer',
		type : 'POST',
		data : formData,    
		processData: false, 
		contentType: false, 
		success : function(data) {
			
		    	 var itsID = data.newdkey;
			  
              var attachId = document.getElementById('attachmentIdHidden').value;
			var pageIdd=document.getElementById('pageIdHidden').value;
			var keyy=document.getElementById('keyHidden').value;
            if(keyy==="appendfilebelow"){
            	pageIdd=parseInt(pageIdd)+1;
            }
            window.parent.parent.openAnnotViewer(itsID,attachId,pageIdd);
           // window.parent.parent.find('#iframe_container_inside').CloseDialog();
		},
		failure : function(data) {

		}
	});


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





function UploadAttachment() {
	
	if (document.getElementById("fileUploadInput").value !== '' && $("#txt_BrowsedFileName").val() !== '') {
		ShowMask();
		debugger;
		$("#DocumentIdHidden").val(GetQueryString('DocumentId'));
		$("#FileIdHidden").val(GetQueryString('folderId'));
		$("#AttIdHidden").val(GetQueryString('fileId'));
		$("#DocumentCategoryHidden").val(GetQueryString('documentCategory'));
		$("#ReuploadHidden").val(GetQueryString('Reupload'));
		$("#DocumentIdTaskHidden").val(GetQueryString('DocumentIdTask'));
		$("#TransferIdHidden").val(window.parent.GetQueryString('TransferId'));
		$("#fromWhereHidden").val(GetQueryString('fromWhere'));
		$("#pageIdHidden").val(GetQueryString('pageId'));
		$("#keyHidden").val(GetQueryString('method'));
		$("#dkeyHidden").val(GetQueryString('dkey'));
		$("#attachmentIdHidden").val(GetQueryString('attachmentId'));
		$("#userCodeHidden").val(GetQueryString('userCode'));
		__doPostBack('SaveButton','');
	}
	else{
		Alert(resources_InsertFileFirst);
	}

}

function clearFileName() {
	document.getElementById("txt_BrowsedFileName").value = "";
}