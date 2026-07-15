var delegatedUserGctCode = "";
var AttachmentServiceTypes = [];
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
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'attachmentsservicetypes&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
//        FillEntitiesCombos(data);
//        contactsObj = data.Contacts;
//        FillTransferCombos(contactsObj);
        FillCombos(data);
//        FillForm();
        HideMask();
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
});
SetFileName = function (name) {
    if (name != '') {
        if (!/(\.docx|\.doc|\.png|\.jpg|\.jpeg|\.tif|\.tiff|\.pdf|\.dxf|\.dwg|\.mp4|\.xlsx|\.csv)$/i.test(name.substring(name.lastIndexOf('\\') + 1))) {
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


function FillCombos(result) {
	
	debugger;
	AttachmentServiceTypes.push({ id: '0', text: " ", selected: true });
    for (var iServiceTypes = 0; iServiceTypes < result.AttachmentServiceTypes.length ; iServiceTypes++) {
        var serviceType = result.AttachmentServiceTypes[iServiceTypes].Text
//        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//        	serviceType = result.ServiceTypes[iServiceTypes].TextAr;
//        }
        AttachmentServiceTypes.push({ id: result.AttachmentServiceTypes[iServiceTypes].Value2, text: serviceType });
    };
    
    $('#cmbServiceType').select2({
        data: AttachmentServiceTypes
    });
}
function __doPostBack(eventTarget, eventArgument) {
	  
    var xhr = new XMLHttpRequest();
    var fd = new FormData();
    fd.append("token", document.getElementById('TokenHidden').value);
    fd.append("servicetype", document.getElementById('cmbServiceType').value);
    fd.append("folderId", document.getElementById('FileIdHidden').value);
    fd.append("AttId", document.getElementById('AttIdHidden').value);
    fd.append("documentId", document.getElementById('DocumentIdHidden').value);
    fd.append("documentCategory", document.getElementById('DocumentCategoryHidden').value);
    fd.append("FilePath", document.getElementById('fileUploadInput').value);
    fd.append("fromWhere", document.getElementById('fromWhere').value);
    fd.append(document.getElementById("ActionsUrlHidden").value , "Upload");
    fd.append("fileToUpload", document.getElementById('fileUploadInput').files[0]);
    fd.append("Reupload", document.getElementById('ReuploadHidden').value);
    fd.append("DocumentIdTask", document.getElementById('DocumentIdTaskHidden').value);
    fd.append("TransferId", document.getElementById('TransferIdHidden').value);
    fd.append("nodeId", document.getElementById("NodeId").value);
    fd.append("delegatedUserGctId", GetQueryString('delegatedUserGctId'));
    delegatedUserGctCode = GetQueryString('delegatedUserGctId');
    // mfd - issue m168 ->
    if(sessionStorage.archiveConfirm=="true"){
        fd.append("archiveConfirm", sessionStorage.archiveConfirm);
    }
    sessionStorage.archiveConfirm="false";
    // mfd - issue m168 <-
    xhr.open("POST", document.getElementById("ActionsUrlHidden").value+"Upload");
    xhr.onreadystatechange = function() {
   	  if (xhr.readyState == 4 && xhr.status == 200) {
   		  var response = jQuery.parseJSON(xhr.responseText);
   		  UploadSuccess(response.documentID,document.getElementById('fileUploadInput').value,response.CreateFromFile,response.TransferId,response.FolderView);
   	  }
    }
    xhr.send(fd);
    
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





function UploadSuccess(itemId, folderName,CorrespondenceChecker,TransferId,forlderView) {
    
	if(CorrespondenceChecker=="true")
		{
	var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId='+itemId+'&TransferId='+TransferId+'&FolderView='+forlderView+'&NodeId='+document.getElementById("NodeId").value+'&DocumentCategoryId='+document.getElementById('DocumentCategoryHidden').value+'&StatusId=Created';
	HideMask();
	
	if(GetQueryString('nodeId'))
	{
		// refresh the original inbox from where you initiate create outgoing function.
		var nodeId = GetQueryString('nodeId');
		window.parent.parent.frames['ifr_' + nodeId].refreshGrid();
	}
	// mfd - issue m257 ->
	if(delegatedUserGctCode!='0' && delegatedUserGctCode!=""){
		window.parent.parent.parent.parent.RefreshDelegationTreeByCode(delegatedUserGctCode);
	}
	// mfd - issue m257 <-
	window.parent.parent.OpenWindow("DialogIframe","DialogDiv", url, $(window).width(), $(window.parent.parent).height(),window["resources_New"+ document.getElementById('DocumentCategoryHidden').value+"Correspondence"], false, false);
	window.parent.parent.parent.parent.RefreshTree();
		}	
	else if(CorrespondenceChecker=="OutgoingFromIncByFile"){
		HideMask();
		window.parent.parent.parent.CloseDialog();
		window.parent.parent.parent.parent.RefreshTree();
		}
	else{
		if(typeof window.parent.parent.frames['ifr_AttachementsTab']=="object"){
			HideMask();
			window.parent.parent.RefreshAttachementTree();
			window.parent.parent.ExpandNode(GetQueryString('folderId'));
			window.parent.CloseDialog();
			
			var url = document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements';
			var data = JSON.stringify({
				token: $("#TokenHidden").val(),
				documentId: $("#DocumentIdHidden").val()
			});
			CallWebMethod(url, data, function (data) {
				$('#jstreeInbox').jstree(true).settings.core.data = TreeObjects(data.GetDocumentAttachementsResult);
				$('#jstreeInbox').jstree(true).refresh();
				$('#jstreeInbox').jstree("open_all");
			}, function (error) { });
		}
		else{
			HideMask();
			window.parent.parent.CloseDialog();
			window.parent.parent.GetTransferAttachments();
		}
	}
        

}
function UploadAttachment() {
	
	if (document.getElementById("fileUploadInput").value !== '' && $("#txt_BrowsedFileName").val() !== ''&&$("#cmbServiceType").val() !== "0") {
	    ShowMask();
	    $("#DocumentIdHidden").val(GetQueryString('DocumentId'));
	    $("#FileIdHidden").val(GetQueryString('folderId'));
	    $("#AttIdHidden").val(GetQueryString('fileId'));
	    $("#DocumentCategoryHidden").val(GetQueryString('documentCategory'));
	    $("#ReuploadHidden").val(GetQueryString('Reupload'));
	    $("#DocumentIdTaskHidden").val(GetQueryString('DocumentIdTask'));
	    $("#TransferIdHidden").val(GetQueryString('TransferId'));
	    $("#fromWhere").val(GetQueryString('fromWhere'));
	    __doPostBack('SaveButton','');
	}
	else{
		Alert(resources_InsertFileFirstAndServiceType);
	}

}

function clearFileName() {
    document.getElementById("txt_BrowsedFileName").value = "";
}