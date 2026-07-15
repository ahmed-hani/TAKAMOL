function contentTypeChange() {
	var choosen = document.getElementById("contentTypeSelect").value;
	if (selectedContentType == choosen && getQuerystring("fromUpload") != "true")
		document.getElementById("contentTypeFrame").src = availbleContentTypes[choosen].updateTemplate;
	else
		document.getElementById("contentTypeFrame").src = availbleContentTypes[choosen].insertTemplate;
	window.parent.parent.hideLoading()
}

$(document).ready(function() {
	contentTypeChange();
});

// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
var iconPath;
var contentTypesEnabled = 'True';
var isFolderProperties = 'False';
var oldContentType;
var contentTypeFieldId; // = 'c042a256-787d-4a6f-8a8a-cf6ab767f12d';
var itemContentTypeId; // = '0x010100717CEE31360D824F8B23406EDD11AD39';
var contentTypes; // =
// '[{"Id":"0x010100950D1E5AF4308B45ACA7A436B2A4B119","Title":"Document"},{"Id":"0x010101007120636CD20DDF429992CD479B5D960A","Title":"Form"},{"Id":"0x0101006C8F2C9DDA33E9468003087D7901030A00879CA7757768FE47909CAB9741C82E18","Title":"Invoice"}]';
// var fields =
// '[{\"FieldId\":\"c042a256-787d-4a6f-8a8a-cf6ab767f12d\",\"ValueAsHTML\":\"Document\",\"JsonClientFormFieldSchema\":{\"Id\":\"c042a256-787d-4a6f-8a8a-cf6ab767f12d\",\"Title\":\"Content
// Type\",\"Hidden\":false,\"IMEMode\":null,\"Name\":\"ContentType\",\"Required\":false,\"Direction\":\"none\",\"FieldType\":\"Computed\",\"Description\":\"\",\"ReadOnlyField\":false,\"Type\":\"Computed\"},\"Include\":true},{\"FieldId\":\"8553196d-ec8d-4564-9861-3dbe931050c8\",\"ValueAsHTML\":\"BrowseIcon.png\",\"JsonClientFormFieldSchema\":{\"Id\":\"8553196d-ec8d-4564-9861-3dbe931050c8\",\"Title\":\"Name\",\"Hidden\":false,\"IMEMode\":null,\"Name\":\"FileLeafRef\",\"Required\":true,\"Direction\":\"none\",\"FieldType\":\"File\",\"Description\":\"\",\"ReadOnlyField\":false,\"Type\":\"File\"},\"Include\":true},{\"FieldId\":\"fa564e0f-0c70-4ab9-b863-0177e6ddd247\",\"ValueAsHTML\":\"Thiiiiiiiis\",\"JsonClientFormFieldSchema\":{\"Id\":\"fa564e0f-0c70-4ab9-b863-0177e6ddd247\",\"Title\":\"Title\",\"Hidden\":false,\"IMEMode\":null,\"Name\":\"Title\",\"Required\":false,\"Direction\":\"none\",\"FieldType\":\"Text\",\"Description\":\"\",\"ReadOnlyField\":false,\"Type\":\"Text\",\"MaxLength\":255},\"Include\":true}]';
// var hasEditItemPermission = !getQuerystring("fromVersionHistory",'True');
var hasEditItemPermission = !getQuerystring("fromVersionHistory", false); // modified
// on
// line
// 419
var g_presenceEnabled = true;
var mode;
var fieldsObject;
var currentContentTypesInsert = [];
var currentContentTypesUpdate = [];
var oldFolderName = "";
var contentTypesObject;
var folderContentTypes;
var currentUser = "${se.usercode}";
$(document).ready(function() {
	/*showLoading();
	var isFolderProperties = getQuerystring("isFolderProperties", "false");
	if (isFolderProperties.toLowerCase() == "true") {
		$("#TitleDiv").hide();
		$("#BarDiv").hide();
		$(".PropertiesMainContainer .ButtonsContainer").css("height", "100%")
	} else {
		DisplayDocumentImage();
	}
	mode = getQuerystring("mode", "View");
	if (isFolderProperties.toLowerCase() == "true") {
		loadFolderProperties();
	} else
		loadItemProperties();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();*/
});
function getHieght(value) {
	if (value == null || value == "")
		value = 0;
	return $(document).height() - value;
}

function CancelDialog() {
	if(getQuerystring("fromWorkspace")!="true")
	{
		if (getQuerystring("isPreview", "") == "1") {
			window.location.href = window.location.href.replace(/(mode=)[^\&]+/,
					'$1view');
		} else {
			window.parent.CloseDialog(0);
		}		
	}
	else
	{
		window.parent.LoadViewProperties();	
	}
	
}

function CloseAndReloadTab() {
	var folderId = getQuerystring("folderId", "");
	var tableName = null;
	var tree = null;
	var doublePopup = true;
	if (window.parent.$("#jstree").text() != '') {
		tree = window.parent.$("#jstree");
		doublePopup = false;
	} else {
		tree = window.parent.parent.$("#jstree");
		doublePopup = true;
	}
	tableName = tree.jstree(true).get_node(folderId).original.tableName;
	var url = "apps/dms/templates/DisplayItems.html&folderId=" + folderId
			+ "&UseFM=yes&TableName2=" + tableName;
	var node = tree.jstree(true).get_node(folderId);
	var rootNode = tree.jstree(true).get_path(node, "/");
	url = url + '&l_command=' + node.original.command + '&l_tableparams='
			+ node.original.tableParams;
	if (!doublePopup) {
		window.parent.CreateTab(node.text, folderId, url, undefined, rootNode,
				node, true);
	} else {
		window.parent.parent.CreateTab(node.text, folderId, url, undefined,
				rootNode, node, true);
	}
	setTimeout(function() {
		window.parent.CloseDialog(0);
	}, 1000);
}

var RecordKey;
var showgrid = function(returnRec) {
	var name = returnRec.getField('NAME');
	if (getQuerystring("isFolderProperties", false) == "true") {

		var data = {
			s_cmd : "renamecontainerandcheckchange",
			newName : name.getRealValue(),
			newRecord : returnRec.key,
			oldName : name.getInitialValue(),
			ContentType : itemContentTypeId,
			/* document.getElementById("contentChanger").value */
			containerId : getQuerystring("folderId", "")
		};
		CallWebMethod(j2eServerConnector, data, function(responseData) {
			window.parent.$("#jstree").jstree("refresh");
		}, function(errMsg) {
			console.log(errMsg);
		});

	}
	RecordKey = returnRec.key;
	// document.getElementById("ct-Container").src =
	// "http://localhost:8080/es/ShowPage?UseFM=yes&Template=REcords/frmIdents&DBName=dPortal&TableName=TEST";
}
var errorDialoge = function(returnRec) {
	alert("error")
	// document.getElementById("ct-Container").src =
	// "http://localhost:8080/es/ShowPage?UseFM=yes&Template=REcords/frmIdents&DBName=dPortal&TableName=TEST";
}
function SaveBatch() {

	try {

		
		 if(getQuerystring("LockedDoc")!="true"){
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
		 }
		document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
		return RecordKey;
	} catch (e) {
		
		window.parent.alertMessage(resources_Warning,
				resources_PleaseFillRequired, resources_Ok);
		return null;
	}

}
function SaveBatchSeparator() {

	try {
		 if(getQuerystring("LockedDoc")!="true"){
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
		 }
		document.getElementById('contentTypeFrame').contentWindow.RECORD.insertSeparator(saveSuccessFunction, saveFailFunction);
		return RecordKey;
	} catch (e) {
		window.parent.alertMessage(resources_Warning,resources_PleaseFillRequired, resources_Ok);
		return null;
	}

}
function Save() {
	try 
	{
		if($("#contentTypeFrame").attr('src').indexOf('frmUpdate')== -1)
		 {
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
		 }
		 //
		 if(getQuerystring("fromWorkspace")!="true")
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
		 else
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunctionWorkspace, saveFailFunctionWorkspace);
//		parent.showLoading();
		return RecordKey;
	} catch (e) {
		window.parent.alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		return null;
	}	
}
function SavePlan() {
	try {
		 if(getQuerystring("LockedDoc")!="true"){
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
		 }
		document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunctionPlan, saveFailFunction);
		return RecordKey;
	} 
	catch (e) {
		window.parent.alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		return null;
	}
}
function saveFailFunction(returnData) {
	parent.hideLoading();
	window.parent.alertMessage(resources_Warning,
			resources_PleaseFillRequired, resources_Ok);
	 window.parent.CloseDialog(0);
	 
}
function saveFailFunctionWorkspace(returnData) {

	window.parent.alertMessage(resources_Warning,
			resources_PleaseFillRequired, resources_Ok);

	 
}
function saveSuccessFunction(returnData) {
	parent.showLoading();
	 if(getQuerystring("LockedDoc")=="true"){
		 window.parent.$("#jstree").jstree("refresh");
		window.parent.CloseDialog(0);
		
	 }
	if (getQuerystring("fromUpload") == "true") {

		var data = {
				s_cmd : "doupload",
				newContentDkey : returnData.getKey(),
				folderId : getQuerystring("folderId", ""),
				newContentTypeId : document.getElementById("contentTypeSelect").value
			};
			CallWebMethod(j2eServerConnector, data, function(responseData) {
				parent.hideLoading();
				window.parent.$("#jstree").jstree("refresh");
				window.parent.CloseDialog(0);
				
				if(getQuerystring("dblClick")=="true")
				{
					window.parent.parent.$("#jstree").jstree("refresh");
					window.parent.parent.ReloadActiveTab(0);
				}
			}, function(errMsg) {
				//console.log(errMsg);
				//window.parent.CloseDialog(0);parent.hideLoading();
				window.parent.alertMessage(resources_Warning, errMsg.responseText, resources_Ok);
			});
			
	} else {
		var data = {
			s_cmd : "contenttypechange",
			newContentDkey : returnData.getKey(),
			plan : "withoutplan",
			dataListKey : getQuerystring('hdsListRecord'),
			newContentTypeId : document.getElementById("contentTypeSelect").value
		};
		CallWebMethod(j2eServerConnector, data, function(responseData) {
			parent.hideLoading();
			window.parent.$("#jstree").jstree("refresh");
			window.parent.CloseDialog(0);
			if(getQuerystring("dblClick")=="true")
			{
				window.parent.parent.$("#jstree").jstree("refresh");
				window.parent.parent.ReloadActiveTab(0);
			}
		}, function(errMsg) {
			//console.log(errMsg);
			parent.hideLoading();
			window.parent.alertMessage(resources_Warning, errMsg.responseText, resources_Ok);
			
			//window.parent.CloseDialog(0);
		});
	}
}

function saveSuccessFunctionWorkspace(returnData) {
	if(returnData.key){
		var data = {
			s_cmd : "updateretentiondate",
			recordKey    : returnData.key,
			tableName    : returnData.tableName,
			contentTypeId: document.getElementById("contentTypeSelect").value
		};
		CallWebMethod(j2eServerConnector, data, function(responseData) {
		}, function(errMsg){
		});
	} 
	window.parent.LoadViewProperties();
}
    
	function saveSuccessFunctionPlan(returnData) {
	
		if (getQuerystring("fromUpload") == "true") {
			
			var data = {
					s_cmd : "doupload",
					plan : "withplan",
					newContentDkey : returnData.getKey(),
					folderId : getQuerystring("folderId", ""),
					newContentTypeId : document.getElementById("contentTypeSelect").value
			};
			CallWebMethod(j2eServerConnector, data, function(responseData) {
				parent.hideLoading();
				window.parent.$("#jstree").jstree("refresh");
				
				window.parent.CloseDialog(0);
			}, function(errMsg) {
				console.log(errMsg);
				window.parent.alertMessage(resources_Warning, errMsg.responseText, resources_Ok);
				
				parent.hideLoading();
			});
			
		} else {
			var data = {
					s_cmd : "contenttypechange",
					newContentDkey : returnData.getKey(),
					dataListKey : getQuerystring('hdsListRecord'),
					newContentTypeId : document.getElementById("contentTypeSelect").value
			};
			CallWebMethod(j2eServerConnector, data, function(responseData) {
				parent.hideLoading();
				window.parent.$("#jstree").jstree("refresh");
				window.parent.CloseDialog(0);
			}, function(errMsg) {
				parent.hideLoading();
				window.parent.alertMessage(resources_Warning, errMsg.responseText, resources_Ok);
				
				console.log(errMsg);
				
			});
		}
	}

	
/*
 *  if (getQuerystring('choosenContent') != document
 * .getElementById("contentTypeSelect").value) { var data = { s_cmd :
 * "contenttypechange", dataListKey : getQuerystring('hdsListRecord'),
 * newContentTypeId : document.getElementById("contentTypeSelect").value };
 * CallWebMethod(j2eServerConnector, data, function(responseData) {
 * window.parent.$("#jstree").jstree("refresh"); }, function(errMsg) {
 * console.log(errMsg); });
 *  } else { setTimeout(function() { window.parent.CloseDialog(0); }, 500); }
 */

