var documentBookmarks ;
var documentBookmarksId ;
var DocumentId 			= GetQueryString("DocumentId");
var TransferId 			= GetQueryString("TransferId");
var DocumentCategoryId 	= GetQueryString("DocumentCategoryId");
var StatusId 			= GetQueryString("StatusId");
var folderView          = GetQueryString("FolderView");

$(document).ready(function () {
	BuildMainMenu();
	var postedData = {
            token: document.getElementById('TokenHidden').value,
            filePath: GetQueryString("templatePath", "")
        };
    
	$.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentBookmarks',
        data: postedData,
        dataType: "json",
        processData: true
    }).then(function (result) {
    	documentBookmarks = result.TranslatedNames;
    	documentBookmarksId = result.IdNames;
    	CreateBookmarkLabels(documentBookmarks,documentBookmarksId);
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
	
	$('#form1').show();
});

function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'FillBookmarksPage.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_Actions');
}

function CreateBookmarkLabels(bookmarksArray,bookmarksId){
	for(var i=0; i<bookmarksArray.length ; i++){
		var table = document.getElementById('bookmarksTable');
		var row = table.insertRow(table.rows.length);
		for (var j = 0; j < 2; j+=2) {
	        createLabel(row.insertCell(j), j, 'row',documentBookmarks[i]);
	        createInput(row.insertCell(j+1), j+1, 'row',documentBookmarks[i],bookmarksId[i]);
	    }
	}
}
	
function createLabel(cell, text, style, bookmark) {
    var span = document.createElement('span');
    var text = document.createTextNode(bookmark);
    span.appendChild(text);
    cell.appendChild(span);
}

function createInput(cell, text, style, bookmark, bookmarkId) {
	var span = document.createElement('input');
	span.setAttribute('type','text');
	span.setAttribute('class','input');
	span.setAttribute('id','idBookmark_'+bookmarkId);
	cell.appendChild(span);
}
	
function Skip() {
	  debugger
	if(GetQueryString('fromTransferForm')=='true'){
		window.parent.CloseDialog();
		window.parent.GetTransferAttachments();
	}
	else{
		if(GetQueryString('fromCreateDraft')=='true'){
			var language = $("#language1").val();
			if(DocumentCategoryId == 'Internal'){
				window.parent.parent.OpenDocument(DocumentId, TransferId, DocumentCategoryId, resources_NewInternalCorrespondence,'CSFOLDER_INTERNAL_'+language);
			}
			else{
				window.parent.parent.OpenDocument(DocumentId, TransferId, DocumentCategoryId, resources_NewOutgoingCorrespondence,'CSFOLDER_OUTGOING_'+language);
			}
		}
		else{
			  debugger
			var url = showPage + 'Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&FolderView='+folderView+'&DocumentId=' +DocumentId + '&TransferId='+TransferId+'&DocumentCategoryId=' + DocumentCategoryId + '&StatusId='+StatusId;
			window.location = url;
		}
	}
}

function Save(){
	ShowConfirmation(resources_SaveBookmarks, resources_SaveBookmarksConfirmation, function () { SaveConfirmation(); }, function () {});
}

function SaveConfirmation(){
	//JMS - QA_Bug 2016-12-22_11-32-05
	var language = $("#language1").val();
	var all = document.getElementsByTagName("*");
	var key=[];
	var value=[];
	var attachIds=[];
	if(GetQueryString("attachIds") != '')
		attachIds = GetQueryString("attachIds");
	for (var i=0; i < all.length; i++) {
		if(all[i].innerHTML.indexOf('idBookmark_') > -1 && all[i].innerHTML.startsWith('<input')){
			var ids = all[i].innerHTML.split('idBookmark_');
			var id = ids[1].split('\"');
			key.push(id[0]);
			value.push(all[i+1].value);
		}
	}
	
	
	var postedData = {
            token: document.getElementById('TokenHidden').value,
            documentId: DocumentId,
            keys: key,
            values: value,
            attachmentIds: attachIds
        };
	postedData = JSON.stringify(postedData);
	
	$.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'FillManualBookmarks',
        data: {"data": postedData},
        dataType: "json",
        processData: true
    }).then(function (result) {
    	if(result=="True"){
    		var url = showPage + 'Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&DocumentId=' +DocumentId + '&TransferId='+TransferId+'&FolderView='+folderView+'&DocumentCategoryId=' + DocumentCategoryId + '&StatusId='+StatusId;
    		window.location = url;
    	}
    }).fail(function (xhr) {
//        Alert(resources_CallFailed);
    	if(GetQueryString('fromTransferForm')=='true'){
    		window.parent.CloseDialog();
    		window.parent.GetTransferAttachments();
    	}
    	else{
    		if(GetQueryString('fromCreateDraft')=='true'){
    			if(DocumentCategoryId == 'Internal'){
    				//JMS - QA_Bug 2016-12-22_11-32-05
    				window.parent.parent.OpenDocument(DocumentId, TransferId, DocumentCategoryId, resources_NewInternalCorrespondence,'CSFOLDER_INTERNAL_'+language);
    			}
    			else{
    				//JMS - QA_Bug 2016-12-22_11-32-05
    				window.parent.parent.OpenDocument(DocumentId, TransferId, DocumentCategoryId, resources_NewOutgoingCorrespondence,'CSFOLDER_OUTGOING_'+language);
    			}
    		}
    		else{
    			var url = showPage + 'Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&DocumentId=' +DocumentId + '&TransferId='+TransferId+'&FolderView='+folderView+'&DocumentCategoryId=' + DocumentCategoryId + '&StatusId='+StatusId;
    			window.location = url;
    		}
    	}
    });
	
}
	
