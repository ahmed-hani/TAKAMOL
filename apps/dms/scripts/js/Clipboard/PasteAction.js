var isClipboardEmpty;
$(document).ready(function() {
	if ("${se.Items001}".length == 0) {
		$("#doPaste").prop("disabled", true);
		$("#notification").html("${tr.ClipboardIsEmpty}" + "!");
	} else {
		$("#doPaste").prop("disabled", false);
		$("#notification").html("");
	}
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function DoPaste() {
	window.parent.showLoading();
	if ("${se.Items001}".length == 0) {
		GetMainParentWindow(window).hideLoading();
		GetMainParentWindow(window).alertMessage(resources_Warning,
				"${tr.ClipboardIsEmpty}", resources_Ok);
		return false;
	}
	var actionVal = $("input[type='radio'][name='action']:checked").val();
	var listId = getQuerystring("listId", "");
	var folderId = getQuerystring("folderId", "");
	var emptyClipboard = $("#chkEmptyClipboard").is(":checked")
	var url = j2eServerConnector;
	var data = {
		action : actionVal,
		listId : listId,
		folderId : folderId,
		emptyClipboard : emptyClipboard,
		"s_cmd" : "pasteactions"
	};

	CallWebMethod(url,data,function(retVal) {
				if (retVal.d=="1") {
					parent.$('#jstree').jstree("deselect_all");
					parent.$("#jstree").jstree("select_node",folderId);
				}
				else{
					window.parent.alertMessage("${tr.Warning}", "${tr.PasteFailed}", "${tr.Ok}");
				}

				GetMainParentWindow(window).hideLoading();
				GetMainParentWindow(window).CloseDialog(0);
				 parent.$("#jstree").jstree(true).refresh_node(folderId);
				 parent.$("#jstree").jstree(true).open_node(folderId);
				 
				 if(retVal.fromNode)
				 {
					 parent.$("#jstree").jstree(true).refresh_node(retVal.fromNode);
				 }	
			}, function(response) {
				alertMessage("${tr.Warning}", response.responseText,"${tr.Ok}");
				GetMainParentWindow(window).hideLoading();
			});
}

function CancelPaste() {
	window.parent.CloseDialog(0);
}