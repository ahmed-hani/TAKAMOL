$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'));
$('#StatusIdHidden').val(GetQueryString('StatusId'));
$('#ViewModeHidden').val(GetQueryString('ViewMode'));
var viewAttahcment = null;
var language = document.getElementById("LanguageIdHidden").value;
$(document).ready(function () { 
	if (GetQueryString('abType') == "merge") {
		$('#openExportFormButtonSpace').hide();
		$('#GenerateTemplate').hide();
		$('#ui-dialog-title').html("دمج الملفات");
	}
	// mfd  - issue m414 ->
	if(GetQueryString('ViewMode')=="true"){
        $('#tb_Actions1').hide();
    }
	// mfd - issue m414 <-
    $('#tb_Actions ul > li.has-children > a').click(function () {
        $(this).parent().siblings().find('ul').slideUp(300);
        $(this).next('ul').stop(true, false, true).slideToggle(300);
        return false;
    });
    $('#tb_Actions ul > li.has-children').hover(function () {
    	
        $(this).siblings().find('ul').hide();
        $(this).find('ul').show();
        return false;
    }, function () {
        $(this).find('ul').hide();
        return false;
    });

    $(".site-toolbar > li > ul > li > a").hover(function () {
        $(this).css("background-color", "#eaeaea");
    }, function () {
        $(this).css("background-color", "transparent");
    });

    $(".site-toolbar > li > ul > li > ul").hover(function () {
        $(this).parent().find(">a").css("background-color", "#eaeaea");
    }, function () {
        $(this).parent().find(">a").css("background-color", "transparent");
    });

    setTimeout(function () {
        if ($("#tb_Actions").is(':hidden')) {
            $("#AttachmentsMainContainer").css("height", "calc(100% - 42px)");
        }
    }, 300);

    if (GetQueryString("export", "") === "1") {
        $('#OtherAttachment').hide();
    }

    if ($("#ViewModeHidden").val() == 'True') {
        $('#tb_Actions1').hide();
        $(".datagrid").css("height", "100%");
    }
    //2016-12-27_16-38-34: GNE
    $("#form1").css("overflow", "auto");
});
var SelectedNodeIsOriginal = false;
var currentDataObj = [];
function LoadTree(data , customAtt) {
	viewAttachment =customAtt.viewAttachment; 
    currentDataObj = data;
    if (GetQueryString("export", "") == "1") {
        CreateTreeWithCheckBoxes("jstreeInbox", TreeObjects(data));
        $("#site-toolbarId").hide();
        $("#exportAction").show();
        $("#otherAttachments").hide();
        $("#treeDiv").css("height", "100%");
        window.parent.HideMask();
        $("#treeDiv").css("height", "calc(100% - 33px)");
        //$("#treeDiv").height($(window).height() - 20);
    } else {
        if (GetQueryString("export", "") == "2") {
            CreateTreeWithCheckBoxes("jstreeInbox", TreeObjects(data));
            $("#site-toolbarId").hide();
            $("#AddAttachAction").show();
            $("#otherAttachments").hide();
            $("#treeDiv").css("height", "100%");
            window.parent.HideMask();
            $("#treeDiv").css("height", "calc(100% - 33px)");
            //$("#treeDiv").height($(window).height() - 20);
        } else {

            CreateTree("jstreeInbox", TreeObjects(data));
            $("#site-toolbarId").show();
            $("#exportAction").hide();
        }
    }

    if($('#viewAttachment').val() == "true")
	{
         $("#openExportForm").show();
         $("#DispatchLetter").show();
         $("#OpenLaserficheAttachment").show();
    }

    window.parent.$(".ui-dialog-titlebar-close").css("cssText", "box-shadow: none; !important");
}


function TreeObjects(data) {
    var arrayCollection = [];
    for (var i = 0; i < data.length; i++) {
        var isValid = true;
        if (GetQueryString("export", "") == "1") {
            if (data[i].Name.indexOf(".") > -1) {
                var ext = "." + data[i].Name.split(".")[data[i].Name.split(".").length - 1];
                var allowedExt = GetViewerAllowedExtensions();
                if ($.inArray(ext, allowedExt) < 0) {
                    isValid = false;
                }
            }
        }
        if (isValid) {
        var extraParams = {};
        extraParams.IsFile = data[i].IsFile;
        extraParams.FullPath = data[i].FullPath;
        extraParams.IsOriginalMail = data[i].IsOriginalMail;
        extraParams.ItemId = data[i].ItemId;
        extraParams.SiteId = data[i].SiteId;
        extraParams.ListId = data[i].ListId;
        extraParams.FileGuid = data[i].FileGuid;
        extraParams.WebId = data[i].WebId;
        extraParams.ParentAttachmentId = data[i].ParentAttachmentId;
        extraParams.CreatedBy = data[i].CreatedBy;
        extraParams.SiteUrl = data[i].SiteUrl;
        extraParams.SERIAL = data[i].SERIAL;
        extraParams.DOCUMENT_CATEGORY_ID = data[i].DOCUMENT_CATEGORY_ID;
        extraParams.VIEW_NAME = data[i].VIEW_NAME;
        var obj = {};
        if (data[i].Id == '-1') {
            extraParams.Id = data[i].FolderId;
            obj.id = 'folder_' + data[i].FolderId;
        } else {
            extraParams.Id = data[i].Id;
            obj.id = 'file_' + data[i].Id;
        }

        if (data[i].ParentAttachmentId != null) {
            obj.parent = 'folder_' + data[i].ParentAttachmentId;
        } else {
            obj.parent = "#";
        }

        if (data[i].Name == "Original Mail") {
            obj.text = resources_OriginalMail;
        }
        else if (data[i].Name == "Attachments") {
            obj.text = resources_Attachments;
        }  else if (data[i].Name == "Delivery Note") {
            obj.text = resources_DeliveryNote;
        }else if (data[i].Name == "Consultants") {
            obj.text = resources_ConsultantAttachments;
        }
        else if (data[i].Name == "Minister's Office") {
            obj.text = resources_MinistryOffice;
        }else if (data[i].Name == "SeretOfficce") {
            obj.text = resources_SeretOfficceList;
        }
        else if (data[i].Name == "Old Attachments") {
            obj.text = resources_OldAttachments;
        }
        
        else {
            obj.text = data[i].Name;
        } 

        if (data[i].IsFile == "true") { //mha
            obj.icon = 'apps/ctsc/images/Resources/PDF.svg';
        } else {
            obj.icon = 'apps/ctsc/images/Resources/FolderTree.svg';
        }
        obj.data = extraParams;

            arrayCollection.push(obj);
        }

    }
    return arrayCollection;
}


function compare(a, b) {
    if (a.data && b.data) {
        if (a.data.IsFile && !b.data.IsFile) {
            return 1;
        }
        if (!a.data.IsFile && b.data.IsFile) {
            return -1;
        }
        if ((a.data.IsFile && b.data.IsFile) || (!a.data.IsFile && !b.data.IsFile)) {
            if (a.parent === '#' && b.parent === '#') {
                if (a.text === resources_Attachments) {
                    //a > b so b will appear first b is the Original Mail
                    return 1;
                }
                else {
                    return -1;
                }
            }
            if (a.text.toLowerCase() < b.text.toLowerCase()) {
                return -1;
            }
            if (a.text.toLowerCase() > b.text.toLowerCase()) {
                return 1;
            }
            return 0;
        }
    }
}

function CreateTree(id, data) {
   //data.sort(compare);
	//data.sort();
    $('#' + id).jstree({
        plugins: //[],
       ["wholerow"],//, "checkbox"],
        'core':
            {
                data: eval(data)
            }
    }).bind("loaded.jstree", function (event, data) {
        //$(this).jstree("open_all");
        $("#jstreeInbox").jstree("open_all");
    }).bind("select_node.jstree", function (event, data) {
    	//alert(viewAttachment);
        if(viewAttachment=="false"){
        	window.parent.$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=apps/ctsc/templates/errors/E403_Page.html";	
        }else{
        
        	ShowMenu(data.node, data.node.data);	
        }
      
        
        
    
       
//viewAttachment
    }); 

    setTimeout(function () {
        $("#jstreeInbox").jstree("open_all");
    }, 1500);
}

function CreateTreeWithCheckBoxes(id, data) {
   // data.sort(compare);
    $('#' + id).jstree({
        plugins: //["checkbox"],
        ["wholerow", "checkbox"],
        'core':
            {
                data: eval(data)
            }
    }).bind("loaded.jstree", function (event, data) {
        //$(this).jstree("open_all");
        $("#jstreeInbox").jstree("open_all");
    }).bind("select_node.jstree", function (event, data) {
        //ShowMenu(data.node, data.node.data);
    });
}

function RefreshTree() {
    var url = document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val()
    });
    CallWebMethod(url, data, function (data) {
        currentDataObj = data.GetDocumentAttachementsResult;
        $('#jstreeInbox').jstree(true).settings.core.data = TreeObjects(data.GetDocumentAttachementsResult);
        $('#jstreeInbox').jstree(true).settings.core.data.sort(compare);
        $('#jstreeInbox').jstree(true).refresh();
        $('#jstreeInbox').jstree("open_all");
    }, function (error) { });

    //$.ajax({
    //    url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements?token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value
    //}).then(function (data) {
    //    $('#jstreeInbox').jstree(true).settings.core.data = TreeObjects(data);
    //    $('#jstreeInbox').jstree(true).refresh();
    //    $('#jstreeInbox').jstree("open_all");
    //});
}

var readOnly = false;
function ShowMenu(node, data) {
	var is_manager=document.getElementById("isManager").value;

    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true' ) {

        if (data.IsFile == "true") {
        	if(data.CreatedBy == $("#UserIdHidden").val()){
        		$('#FileActionLi').show();
        		$('#FolderActionsLi').hide();
        		if(data.ParentAttachmentId != '4S'){
             		$('#addattachementarchieve').hide();
            	}else{
             		$('#addattachementarchieve').show();
            	}
        	}
        	else{
        		$('#FileActionLi').hide();
        		$('#FolderActionsLi').hide();
        	}
        } else {
            $('#FolderActionsLi').show();
            $('#FileActionLi').hide();
        }

        if (data.IsOriginalMail == "true" && data.ParentAttachmentId == null) {
            SelectedNodeIsOriginal = true;
            $('#ReuploadLi').hide();
            $('#AddFolderLi').hide();
            $('#DeleteFolderLi').hide();
            $('#RenameLi').hide();
            $('#DeleteFileLi').hide();
            $('#ViewHistoryLi').hide();
            $('#AttachFromDMSLi').hide();
            if (node.children.length == 0) {
                $('#AttachLi').show();
                $('#GenerateTemplate').show();
                $('#FileActionLi').hide();
                $('#FolderActionsLi').show();
                $('#MultipleAttachLi').hide();
            } else {
                $('#FileActionLi').hide();
                $('#FolderActionsLi').hide();
                $('#AttachLi').hide();
                $('#GenerateTemplate').hide();
                $('#MultipleAttachLi').hide();
            }

        } else if (data.ParentAttachmentId == null) {
            SelectedNodeIsOriginal = false;
            $('#AddFolderLi').show();
            $('#DeleteFolderLi').hide();
            $('#RenameLi').hide();
            $('#DeleteFileLi').hide();
            $('#ViewHistoryLi').hide();
            $('#ReuploadLi').hide();
            $('#AttachLi').show();
            $('#GenerateTemplate').show();
            $('#MultipleAttachLi').show();
            $('#AttachFromDMSLi').show();
        } else if (data.ParentAttachmentId != null && data.IsFile != "true") {
 	    SelectedNodeIsOriginal = false;
            $('#AddFolderLi').show();
            if (data.CreatedBy == $('#TokenHidden').val()) {
                $('#DeleteFolderLi').show();
            } else {
                $('#DeleteFolderLi').hide();
            }
            $('#ReuploadLi').hide();
            $('#RenameLi').hide();
            $('#DeleteFileLi').hide();
            $('#ViewHistoryLi').hide();
            $('#AttachLi').show();
            $('#GenerateTemplate').show();
            $('#MultipleAttachLi').show();
        }
        else if (data.IsFile == "true" && data.IsOriginalMail == "true") {
            SelectedNodeIsOriginal = true;
            $('#AddFolderLi').hide();
            $('#DeleteFolderLi').hide();
            $('#RenameLi').hide();
            $('#DeleteFileLi').hide();
            $('#AttachLi').hide();
            $('#GenerateTemplate').hide();
            $('#MultipleAttachLi').hide();
            $('#EditTemplateLi').hide();
            $('#EditTemplateLi').hide();
            if (data.CreatedBy == $('#UserIdHidden').val() ) {
                $('#ReuploadLi').show();
                $('#ViewHistoryLi').show();
                $('#RenameLi').show();
                $('#DeleteFileLi').show();
                $('#FileActionLi').show();
                $('#FolderActionsLi').hide();
                if((data.SERIAL && data.SERIAL != "" && data.VIEW_NAME != ""))
            	{
                	 $('#EditTemplateLi').show();
            	}
            } else {
                $('#ReuploadLi').hide();
                $('#ViewHistoryLi').hide();
                $('#RenameLi').hide();
                $('#DeleteFileLi').hide();
                $('#FileActionLi').hide();
                $('#FolderActionsLi').hide();
                $('#EditTemplateLi').hide();
            }if( ((data.SERIAL && data.SERIAL != "" && data.VIEW_NAME != "") && (is_manager == "true" || is_manager == "1"))){
				$('#FileActionLi').show();
                $('#FolderActionsLi').hide();
				$('#EditTemplateLi').show();
			}
        }
        else if (data.IsFile == "true" && data.IsOriginalMail != "true") {
	    SelectedNodeIsOriginal = false;
            $('#AddFolderLi').hide();
            $('#DeleteFolderLi').hide();
            $('#AttachLi').hide();
            $('#GenerateTemplate').hide();
            $('#MultipleAttachLi').hide();
            $('#EditTemplateLi').hide();
            if (data.CreatedBy == $('#UserIdHidden').val() ) {
                $('#ReuploadLi').show();
                $('#ViewHistoryLi').show();
                $('#RenameLi').show();
                $('#DeleteFileLi').show();
                $('#FileActionLi').show();
                $('#FolderActionsLi').hide();
                if(data.SERIAL && data.SERIAL != "" && data.VIEW_NAME != "")
            	{
                	 $('#EditTemplateLi').show();
            	}
            } else {
                $('#ReuploadLi').hide();
                $('#ViewHistoryLi').hide();
                $('#RenameLi').hide();
                $('#DeleteFileLi').hide();
                $('#FileActionLi').hide();
                $('#FolderActionsLi').hide();
                $('#EditTemplateLi').hide();
                readOnly = true;
            }if( ((data.SERIAL && data.SERIAL != "" && data.VIEW_NAME != "") && (is_manager == "true" || is_manager == "1"))){
				$('#FileActionLi').show();
                $('#FolderActionsLi').hide();
				$('#EditTemplateLi').show();
			}
        }
    }
    if (data.IsFile == "true" ) {
    	if(getFileType(data.FullPath)==="dxf"
    		||getFileType(data.FullPath)==="dwg"
    		||getFileType(data.FullPath)==="mp4"
    		||getFileType(data.FullPath)==="xlsx")
    	{
    		window.parent.downloadFile(data.ItemId, data.Id);
    	}
    	else{
    		window.parent.RefreshViewer(data.ItemId, data.Id);
    	}
    	
        
    }
}

	/**
	 * Added by abdabughazaleh 
	 * this function added to get file type . 
	 * */
	function getFileType(str) {
		    return str.split('.')[1];
	}

function AddFolder() {
    window.parent.messagePrompt(resources_AddFolderUpTo100Characters, "", resources_FolderName, function (inputValue) {
        if (inputValue === false) {
            HideMask();
        } else {
            if (inputValue !== '') {
                if (ValidateStringCharacters(inputValue)) {
                    window.parent.ShowMask();
                    var url = document.getElementById("ActionsUrlHidden").value + 'AddFolder';
                    var data = JSON.stringify({
                        token: $("#TokenHidden").val(),
                        parentFolder: $('#jstreeInbox').jstree().get_selected(true)[0].data.Id,
                        name: inputValue,
                        documentId: $("#DocumentIdHidden").val()
                    });
                    CallWebMethod(url, data, function (data) {
                        window.parent.HideMask();
                        sweetAlert.close();
                        RefreshTree();
                        RefreshSelected();
                    }, function (error) { window.parent.HideMask(); });
                } else {
                    Alert(resources_InvalidCharactersFolder);
                }
            }else{
            	 Alert(resources_InsertNameFirst);
            }
        }
    });
}

function DeleteFolder() {
    window.parent.ShowConfirmation(resources_DeleteFolder, resources_DeleteFolderConfirmation, function () {
        setTimeout(ShowMask(), 100);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'DeleteFolder&token=' + document.getElementById("TokenHidden").value + '&folderId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id
        }).then(function () {
            setTimeout(HideMask(), 100);
            window.parent.UnloadViewerAfterDelete();
            $('#FolderActionsLi').hide();
            RefreshTree();
        }).fail(function () {
        });
    }, null, true);
}

function Attach() {
    window.parent.ShowMask();
    var width = $(window.parent).width() * 0.9;
    var height = $(window.parent).height() * 0.9;
    $('#FileIdHidden').val($('#jstreeInbox').jstree().get_selected(true)[0].data.Id);
    
    var url = showPage+ 'Templates/Capture.html&UseFM=yes&&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=' + document.getElementById("FileIdHidden").value;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_AttachDocument, false, false);
}

function Rename() {
    window.parent.messagePrompt(resources_RenameFileLessThan40, "", resources_FileName, function (inputValue) {
        if (inputValue === false) {
            HideMask();
        } else if(inputValue === "" || inputValue.trim() ==="") {
        	Alert(resources_RenameFileFirst);
        }
        else {
            if (ValidateStringCharacters(inputValue)) {
                ShowMask();
                $.ajax({
                	//myo - m75
                	url: document.getElementById("ActionsUrlHidden").value + 'RenameAttachement&token=' + document.getElementById("TokenHidden").value + '&attachementId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id + '&name=' + encodeURI(inputValue)
                }).then(function (data) {
                    HideMask();
                    sweetAlert.close();
                    RefreshTree();
                });
            } else {
                Alert(resources_InvalidCharacters);
            }
        }
    });
}

function DeleteFile() {
    window.parent.ShowConfirmation(resources_DeleteFile, resources_DeleteFileConfirmation, function () {
 
        
	setTimeout(ShowMask(), 100);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'DeleteAttachement&token=' + document.getElementById("TokenHidden").value + '&attachementId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id + '&isFile=true'
        }).then(function () {
            setTimeout(HideMask(), 100);
            $('#FileActionLi').hide();
            RefreshTree();
            window.parent.UnloadViewerAfterDelete();
        }).fail(function () {
        });

    }, null, true);
}

function ViewHistory() {
    var url = showPage +'Templates/FileHistory.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&fileId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id + '&readOnly=' + readOnly + '&FileGuid=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.FileGuid;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 400, resources_FileHistory, false, false);
}

function OpenInViewer(){
	window.parent.RefreshViewer($('#jstreeInbox').jstree().get_selected(true)[0].data.ItemId, $('#jstreeInbox').jstree().get_selected(true)[0].data.Id, "" ,true);
}

function Reupload() {
    window.parent.ShowMask();
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    var url = showPage +'Templates/Capture.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&fileId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id+ '&Reupload=true';
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_AttachDocument, false, false);
}

function RefreshSelected() {
    if ($('#jstreeInbox').jstree().get_selected(true)[0] != null) {
        $('#jstreeInbox').jstree().get_selected(true)[0].state.opened = true;
    }
}

function ExpandNodeById(nodeId) {
    var node = $('#jstreeInbox').jstree().get_node(nodeId);
    $("#jstreeInbox").jstree("open_node", node);
}

function MultipleAttach() {
    window.parent.ShowMask();
    var url = showPage+ 'MultipleUpload/MultipleUploadForm.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 600, resources_MultipleAttach, false, false);
}

function AttachFromDMS() {
//    if (isAdUser == "true") {
        sessionStorage.setItem("AttachementsObject", JSON.stringify(currentDataObj));
        var url = showPage + 'Templates/DMSIntegration.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 560, resources_AttachFromDMS, false, false);
//    } else {
//        Alert(resources_NotActiveDirectoryUser);
//    }
}

/*******************************************************************************
 * cmd_exportattachmenttoonepdfandmarge() creatd by abdabughazaleh at 2019/08/28
 * 
 */
function exportattachmenttoonepdfandmarge() {
	// debugger
	console.log("aaaaaaaaaaaaa");
	var attachmentItems = [];

	var checked_ids = $("#jstreeInbox").jstree("get_checked", null, true);
	for (var i = 0; i < checked_ids.length; i++) {
		var currentNode = $("#jstreeInbox").jstree(true).get_node(
				checked_ids[i]);
		if (currentNode.data.IsFile) {
			currentNode.data.Name = currentNode.text;
			attachmentItems.push(currentNode.data);
		}
	}
	console.log("checked_ids.length=" + checked_ids.length);

	if (checked_ids.length < 2) {
		alert(must_select_atleast_two_files);
		return;
	}
	// var url = document.getElementById("ActionsUrlHidden").value +
	// "exportattachmenttoonepdfandmarge"+"&token="+document.getElementById("TokenHidden").value+"&attachmentItems="+JSON.stringify(attachmentItems)
	// + "&documentId=" + $("#DocumentIdHidden").val()+ '&folderId=' +
	// $('#jstreeInbox').jstree().get_selected(true)[0].data.Id+ "&TransferId="
	// + GetQueryString('TransferId');
	// window.parent.CloseDialog();
	// window.parent.frames['ifr_AttachementsTab'].RefreshTree();
	$.ajax({
		url : document.getElementById("ActionsUrlHidden").value
				+ "exportattachmenttoonepdfandmarge" + "&token="
				+ document.getElementById("TokenHidden").value
				+ "&attachmentItems=" + JSON.stringify(attachmentItems)
				+ "&documentId=" + $("#DocumentIdHidden").val()
				+ "&transferId=" + GetQueryString("TransferId"),
		cache : false,
		async : false,
		success : function(result) {
			window.parent.CloseDialog();
			window.parent.frames['ifr_AttachementsTab'].RefreshTree();
		}
	});

}
function ExportAttachmentsToOnPdf() {
    var attachmentItems = [];
    var checked_ids = $("#jstreeInbox").jstree("get_checked", null, true);
    for (var i = 0; i < checked_ids.length; i++) {
        var currentNode = $("#jstreeInbox").jstree(true).get_node(checked_ids[i]);
        if (currentNode.data.IsFile) {
            currentNode.data.Name = currentNode.text;
            attachmentItems.push(currentNode.data);
        }
    }
    //Bug 2016-12-16_11-37-18 -- Print functionality on attachment not working -- [JMS]
    var url = document.getElementById("ActionsUrlHidden").value + "ExportAttachmentToOnePDF"+"&token="+document.getElementById("TokenHidden").value+"&attachmentItems="+JSON.stringify(attachmentItems) + "&documentId=" + $("#DocumentIdHidden").val();
    window.open(url);
    
    /*var url = document.getElementById("ActionsUrlHidden").value + "ExportAttachmentToOnePDF";
    var data = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
     //   attachmentItems: JSON.stringify(attachmentItems),
       // asposeLicensePath: document.getElementById("AsposeLicenseUrl").value
    });

   CallWebMethod(url, data, function (retVal) {
        if (retVal.ExportAttachmentToOnePDFResult != '') {
            var hiddenDownloadIfr = document.getElementById("hiddenDownloadIfr");
            hiddenDownloadIfr.src = "PreviewFile.aspx?FilePath=" + retVal.ExportAttachmentToOnePDFResult + "&download=1";
        }
    }, function (fail) {
        //alert(1);
    });*/
   
}


function openExportForm() {

		var viewattachment=document.getElementById("viewAttachment").value;
		if(viewattachment!=='true'){
			Alert(resources_NoPrintAttachments);
		}else{
    window.parent.ShowMask();
    var width = $(window).width();
    var height = $(window).height();
    var url = 'ShowPage?' + window.location.href.split("?")[1] + "&export=1";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_PrintAttachments, false, false);
		}
}

/*************************************
 * Created by abd abughazaleh 
 *   Created Date :  2019-08-28
 *     
 */
function openExportFormAndMargePDFFiles() {
    window.parent.ShowMask();
    var width = $(window).width();
    var height = $(window).height();
    var url = 'ShowPage?' + window.location.href.split("?")[1] + "&export=1";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_PrintAttachments, false, false);
}

function DispatchLetter() {
    var url = showPage+ "Templates/DispatchLetter.html&UseFM=yes&DocumentId=" + $("#DocumentIdHidden").val()+ "&TransferId=" + GetQueryString('TransferId');
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 560, resources_DispatchLetter, false, false);
}

function DispatchLetterAttachments(withAttachments) {
    var url = showPage+ "Templates/DispatchLetter.html&UseFM=yes&DocumentId=" + $("#DocumentIdHidden").val() + '&withAttachments=' + withAttachments+ "&TransferId=" + GetQueryString('TransferId');
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 560, resources_DispatchLetter, false, false);
}


function AddAttachmentsToParent() {
    window.parent.ShowMask();
    var attachmentItems = [];
    var checked_ids = $("#jstreeInbox").jstree("get_checked", null, true);
    for (var i = 0; i < checked_ids.length; i++) {
        var currentNode = $("#jstreeInbox").jstree(true).get_node(checked_ids[i]);
        if (currentNode.data.IsFile) {
            currentNode.data.Name = currentNode.text;
            attachmentItems.push(currentNode.data);
        }
    }
    if (attachmentItems.length > 0) {
        window.parent.AddAttachments(attachmentItems);
        window.parent.HideMask();
        window.parent.CloseDialog();
    } else {
        window.parent.HideMask();
        Alert(resources_SelectAttachment);
    }

}

function CompleteDeliveryNote() {
    var url = document.getElementById("ActionsUrlHidden").value + "CompleteDeliveryNote";
    var postedData = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
        outgoingDocumentId: $("#DocumentIdHidden").val()
    });
    CallWebMethod(url, postedData, function (retVal) {
        if (retVal.CompleteDeliveryNoteResult) {
            Alert(resources_DeliveryNoteCompleted);
            $('#ReuploadLi').hide();
            $("#CompleteDeliveryNoteLi").hide();
        }
    }, function (fail) {

    });
}

function ViewDeliveryNoteRecipient() {
    //window.parent.ShowMask();
    var width = $(window).width();
    var height = $(window).height();
    var url = 'DeliveryNotePage.aspx?' + window.location.href.split("?")[1] + '&viewRecipient=1';
    //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_ViewRecipients, false, false);
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 600, 450, resources_ViewRecipients, false, false);
}

function EditAttach() {

    if (SelectedIndexTable.length > 1) {
        Alert(resources_SelectOnlyOneRow);
    }
    else {
        if (SelectedIndexTable.length == 1) {
            SelectedIndex = SelectedIndexTable[0];
            if (Store[SelectedIndex].CreatedBy == $('#ContactGcIdHidden').val()) {

                window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage+'Templates/AttachementForm.html&UseFM=yes&DocumentId=' + $('#DocumentIdHidden').val() + '&id=' + Store[SelectedIndex].Id, 400, 320, resources_EditAttachment, false, false, function () {
                    BuildGrid();
                });
            } else {
                Alert(resources_NoPermissionToEditAttachment);
            }
        } else {
            Alert(resources_SelectOneRow);
        }
    }
}

function AddAttach() {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage+'Templates/AttachementForm.html&UseFM=yes&DocumentId=' + GetQueryString('DocumentId') + '&TransferId=' + GetQueryString('TransferId'), 400, 320, resources_NewAttachment, false, false, function () {
        BuildGrid();
    });
}

function DeletAttach() {
    // mfd - issue m383 ->
	/*if (SelectedIndexTable.length == 1) {
        if (Store[SelectedIndexTable[0]].CreatedBy == $('#ContactGcIdHidden').val()) 
        {
            var id = Store[SelectedIndexTable[0]].Id;
            window.parent.ShowConfirmation(resources_DeleteAttachment, resources_DeleteAttachmentConfirmation, function () {
                window.parent.ConfirmDeleteOtherAttachement(id);
            }, null, false);
        } else 
        {
            Alert(resources_NoPermissionToDeleteAttachment);
        }

    } else {
        Alert(resources_SelectOneRow);
    }*/
	if (SelectedIndexTable.length >= 1) {
        var createdByIds = [];
        var notCreatedByIds = [];
        for(var i=0;i<SelectedIndexTable.length;i++){
            if(Store[SelectedIndexTable[i]].CreatedBy == $('#ContactGcIdHidden').val()){
                createdByIds.push(Store[SelectedIndexTable[i]].Id);
            }else{
                notCreatedByIds.push(Store[SelectedIndexTable[i]].Id);
            }
        }
        if(createdByIds.length>0){
            var DeleteAttachmentConfirmation = resources_DeleteAttachmentConfirmation;
            if(notCreatedByIds.length>0){
                DeleteAttachmentConfirmation = DeleteAttachmentConfirmation + resources_AttachmentNotCreatedByYou;
            }
            window.parent.ShowConfirmation(resources_DeleteAttachment, DeleteAttachmentConfirmation, function () {
                window.parent.ConfirmDeleteOtherAttachement(createdByIds.toString());
            }, null, false);
        }else{
            Alert(resources_NoPermissionToDeleteAttachment);
        }
    } else {
        Alert(resources_SelectOneRow);
    }
	// mfd - issue m383 <-
}

var Store = [];
var SelectedIndex;
var SelectedIndexTable = [];
var breaked = false;
var StoreSelectedIndexes = [];
var liCount;
var recordCount;
var length;

function BuildGrid() {
    Store = [];
    SelectedIndex = null;
    SelectedIndexTable = [];
    recordCount = $('#PageNumber').val();
    var data = {
        token: $("#TokenHidden").val(),
        docId: GetQueryString("DocumentId")
    };
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetOtherAttachments',
        type: "POST",
        data: data,
//        contentType: "application/json; charset=utf-8",
//        dataType: "json",
        processData: true
    }).then(function (rsutlt) {
        var rslt = rsutlt.GetOtherAttachmentsResult;
        if (rslt == '' || rslt == null) {
            $("#table").hide();
            $("#footerDiv").hide();
             $(".NoAttachmentsLabel").show(); 
            
        } else {
            $("#table").show();
            $("#footerDiv").show();
            $(".NoAttachmentsLabel").hide();
            $("#table tbody").html('');
            for (var i = 0; i < rslt.length; i++) {
                if ("${se.language1}" == 'AR' || language == "AR") {
                    Store.push({ Id: rslt[i].Id, Quantity: rslt[i].Quantity, Type: rslt[i].Type.TextAr, Description: rslt[i].Description, CreatedBy: rslt[i].CreatedBy });
                }
                else {
                    Store.push({ Id: rslt[i].Id, Quantity: rslt[i].Quantity, Type: rslt[i].Type.Text, Description: rslt[i].Description, CreatedBy: rslt[i].CreatedBy });
                }
                if (i >= recordCount) {
                    var tr = document.createElement("tr");
                    tr.id = 'trbody_' + i;
                    tr.classList.add("UnderlineRow");
                    tr.classList.add("Hidden");
                }
                else {
                    var tr = document.createElement("tr");
                    tr.id = 'trbody_' + i;
                    tr.className = "UnderlineRow";
                }

                ///append check box to table
                var checkBoxTd = document.createElement("td");
                var checkBox = document.createElement("input");
                checkBox.type = 'checkbox';
                checkBox.id = "cho_" + i;
                checkBoxTd.appendChild(checkBox);
                tr.appendChild(checkBoxTd);
                CreateHiddenTd(tr, rslt[i].Id);

                if ("${se.language1}" == 'AR' || language == "AR") {
                    CreateTd(tr, rslt[i].Type.TextAr);
                }
                else {
                    CreateTd(tr, rslt[i].Type.Text);
                }
                CreateTd(tr, rslt[i].Quantity);
                CreateTd(tr, rslt[i].Description);
                $("#table tbody").append(tr);
            }

            $('#table').find('tr').click(function () {
                if (isInArray(this.id.split('_')[1], SelectedIndexTable)) {
                    $(this).removeClass("active");
                    var index = SelectedIndexTable.indexOf(this.id.split('_')[1]);
                    SelectedIndexTable.splice(index, 1);
                    $("#cho_" + this.id.split('_')[1]).prop("checked", false);
                }
                else {
                    $(this).addClass("active");
                    SelectedIndexTable.push(this.id.split('_')[1]);
                    $("#cho_" + this.id.split('_')[1]).prop("checked", true);
                }

                var totalchecked = $("table tbody tr td input[type='checkbox']:checked").length;
                var totalcheckbox = $("table tbody tr td input[type='checkbox']").length;
                if (totalcheckbox > totalchecked) {
                    $("#CheckAllNotes").prop("checked", false);
                }
                if (totalcheckbox == totalchecked) {
                    $("#CheckAllNotes").prop("checked", true);
                }
            });
            /*E**/
            /**************************************Page Navigation***********************/
            var htmlDiv = '';
            htmlDiv += "<i class='icon previous' id='PreviousImage' title='" + resources_Previous + "'></i>" + resources_Page + "<select class='pagingSelect' id='PagingSelect'> ";
            length = Store.length;

            if (length % recordCount == 0) {
                liCount = length / recordCount;
            } else {
                var realCount = length / recordCount;
                liCount = parseInt(realCount.toString().split(".")[0]) + 1;
            }
            var options = '';
            for (var j = 0; j < liCount; j++) {
                var page = j + 1;
                options += "<option value=" + page + ">" + page + "</option>";
            }

            htmlDiv += options + "</select>" + resources_Of + " " + liCount;

            htmlDiv += "<i class='icon next' id='NextImage' title='" + resources_Next + "'></i>";
            $('#footerDiv .Paging').html(htmlDiv);

            $('#PreviousImage').click(function () {
                var number = parseInt($('#PagingSelect').find(":selected").val());
                if (number > 1 && number <= liCount) {
                    Paging(number - 1);
                    $('#PagingSelect').val(number - 1);
                }
            });
            $('#NextImage').click(function () {
                var number = parseInt($('#PagingSelect').find(":selected").val());
                if (number < liCount && number >= 1) {
                    Paging(number + 1);
                    $('#PagingSelect').val(number + 1);
                }
            });
            $('#PagingSelect').change(function () {
                var number = parseInt($('#PagingSelect').find(":selected").val());
                if (number <= liCount && number >= 1) {
                    Paging(number);
                }
            });
            /**************************************Page Navigation***********************/

            /*B***/
            $("#CheckAllNotes").click(function () {
                var totalchecked = $("table tbody tr td input[type='checkbox']").length;
                if ($("#CheckAllNotes").is(':checked')) {
                    for (var i = 0; i < totalchecked; i++) {
                        $("#cho_" + i).prop("checked", true);
                        $("#trbody_" + i).addClass("active");
                        if (isInArray(("cho_" + i).split('_')[1], SelectedIndexTable)) {

                        }
                        else {
                            SelectedIndexTable.push(("cho_" + i).split('_')[1]);
                        }
                    }
                }
                else {
                    for (var i = 0; i < totalchecked; i++) {
                        $("#cho_" + i).prop("checked", false);
                        $("#trbody_" + i).removeClass("active");
                        var index = SelectedIndexTable.indexOf(("cho_" + i).split('_')[1]);
                        SelectedIndexTable.splice(index, 1);
                    }
                }
            });
        }
    });
}

function Paging(number) {
    recordCount = $('#PageNumber').val();
    var pageNumber = number * recordCount;
    $('#table tbody tr').each(function () {
        $(this).hide();
    });
    for (var z = pageNumber - recordCount; z < pageNumber ; z++) {
        if ($('#trbody_' + z).length > 0) {
            $('#trbody_' + z).show();
        }
    }
}

function FileDescription() {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', 'AttachmentDescription.html&id=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id, 400, 320, resources_Description, false, false, function () { });
}
//2017-01-09_11-36-35 [GNE]
function OriginalMailExists() { 
	if($("#jstreeInbox").jstree().get_node('folder_1S_anchor').children.length > 0)
		return true;
	return false;	
}

function OpenLaserficheAttachment()
{
	window.open(document.getElementById("ActionsUrlHidden").value + 'OpenLaserficheAttachment&token=' + document.getElementById("TokenHidden").value + '&folderId=' +$('#DocumentIdHidden').val());
}

function GenerateTemplate() {
	  var  documentId = GetQueryString('DocumentId');
	  var  TransferId = GetQueryString('TransferId');
	  var path=showPage + 'Templates/GenerateTemplatesForm.html&UseFM=yes&Tempalete=yes&DocumentId=' + documentId + "&TransferId=" + TransferId + "&documentCategory=Internal&time=1525784066887";
	  window.parent.OpenWindow('DialogIframe', 'DialogDiv', path, 800, 560, "template", false, false);
}

function OpenInWord()
{
 
	 var selectedFile = $('#jstreeInbox').jstree().get_selected(true)[0];
	
	var attachmentId   = selectedFile.data.Id;
	var attachmentDkey = selectedFile.data.ItemId; 
	var fileName       = selectedFile.text;
	
	debugger;
	$.ajax({
	    url: document.getElementById("ActionsUrlHidden").value + 'getTempurl&attachmentId=' + attachmentId + '&attachmentDkey=' + attachmentDkey
	}).then(function (data) {
	  var path = data.url;
	  var fullUrl = 'ms-word:ofe|u|'+path+"?DUID="+attachmentId + "&fileName=" + fileName.substring(0,fileName.indexOf("."));//+"__"+fileName.substring(0,fileName.indexOf("."));
	  window.location=fullUrl;
	 
	}).fail(function () {
	});
	
	// var path = "http://localhost:9090/es/tmp/Template.docx?DUID=123"
	// 
	
	// if(!selectedFile || !selectedFile.data || selectedFile.data.IsFile == 'false')
	// {
	//  Alert(resources_SelectValidFile);
	// }
	// else
	// {
	//  var itemId = selectedFile.data.ItemId;
	//  var listId = selectedFile.data.ListId;
	//  window.RefreshViewer(itemId, listId);
// }
 
}

function openattachemntindexing(){
	var  documentId = GetQueryString('DocumentId');
	var reportName= "AttachmentIndexing";
	var paramNames ="folderId";
	var paramValues="";

	var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="
	+ paramNames
	+ "&paramValues="
	+ documentId
// alert(url)
window.open(url);
}

function addattachementarchieve() {
    window.parent.ShowConfirmation(resources_DeleteFile, resources_DeleteFileConfirmation, function () {
 
        
	setTimeout(ShowMask(), 100);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'addattachementarchieve&token=' + document.getElementById("TokenHidden").value + '&attachementId=' + $('#jstreeInbox').jstree().get_selected(true)[0].data.Id + '&isFile=true'
        }).then(function () {
            setTimeout(HideMask(), 100);
            $('#FileActionLi').hide();
            RefreshTree();
            window.parent.UnloadViewerAfterDelete();
        }).fail(function () {
        });

    }, null, true);
}

function EditTemplate()
{
	var selectedFile = $('#jstreeInbox').jstree().get_selected(true)[0];
	var serial = selectedFile.data.SERIAL;
	var DOCUMENT_CATEGORY_ID = selectedFile.data.DOCUMENT_CATEGORY_ID;
	var VIEW_NAME = selectedFile.data.VIEW_NAME;
	var  documentId = GetQueryString('DocumentId');
	var  TransferId = GetQueryString('TransferId');
	
	 var queryString = "DKEY=" + serial 
		+"&FolderView=" + VIEW_NAME  //+VIEW_NAME
		+ "&DocumentCategoryId=" + DOCUMENT_CATEGORY_ID 
		+"&folderId="+documentId
		+"&templateId="+DOCUMENT_CATEGORY_ID
		+"&TRANSFER_ID=" + TransferId 
		+ "&time=" + new Date().getTime().toString() + "&UserToken=${se.usercode}";
	
	
	 var url = "ShowPageDF?Template=apps/PSD/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&" + queryString + "&branchId=" + "${se.branch_id}";
 	parent.CreateTabInCustomPanel('div_TabsIframes', resources_EditTemplate, 'replyEditTab', url, true, 'apps/ctsc/images/Resources/CloseGrey.png','HiddenTab', true);
 	parent.$('#li_replyEditTab').click();
 	parent.$("#li_replyEditTab").css("display","list-item");
	


}