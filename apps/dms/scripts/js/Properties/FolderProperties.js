var frameOldName = "";
function contentTypeChange() {
	
	var nameField ;
	if(document.getElementById("contentTypeFrame").contentWindow.RECORD)
	 nameField = document.getElementById("contentTypeFrame").contentWindow.RECORD.getField("NAME");
	 if(nameField)
		 frameOldName = nameField.getRealValue();
	var choosen = document.getElementById("contentTypeSelect").value;
	if (selectedContentType == choosen)
		document.getElementById("contentTypeFrame").src = availbleContentTypes[choosen].updateTemplate+"&oldName="+frameOldName;
		else
		document.getElementById("contentTypeFrame").src = availbleContentTypes[choosen].insertTemplate +"&oldName="+frameOldName;

		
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
var hasEditItemPermission = !getQuerystring("fromVersionHistory", false); // modified

var g_presenceEnabled = true;
var mode;
var fieldsObject;
var currentContentTypesInsert = [];
var currentContentTypesUpdate = [];
var oldFolderName = "";
var contentTypesObject;
var folderContentTypes;

var GlobalName;
var currentUser = "${se.usercode}";
$(document).ready(function() {

});


function getHieght(value) {
	if (value == null || value == "")
		value = 0;
	return $(document).height() - value;
}

function CancelDialog() {

	if (getQuerystring("isPreview", "") == "1") {
		window.location.href = window.location.href.replace(/(mode=)[^\&]+/,
				'$1view');
	} else {
		window.parent.CloseDialog(0);
	}
}



var RecordKey;
var showgrid = function(returnRec) {
	
	var name = returnRec.getField('NAME');
	if (getQuerystring("isFolderProperties", false) == "true") {

		var data = {
			s_cmd : "renamecontainerandcheckchange",
			newName   : name.getRealValue(),
			newRecord : returnRec.key,
			oldName   : name.getInitialValue(),
			ContentType : itemContentTypeId,
			containerId : getQuerystring("folderId", "")
		};

		CallWebMethod(j2eServerConnector, data, function(responseData) {
			window.parent.$("#jstree").jstree("refresh");
		}, function(errMsg) {
			console.log(errMsg);
		});

	}
	RecordKey = returnRec.key;
}
var errorDialoge = function(returnRec) {
	alert("error")
}

function Save() {

	var choosenName = document.getElementById('contentTypeFrame').contentWindow.RECORD.getField("NAME").getRealValue();
	var restrictedChars = getRestrictedChars();
	$("#nameNotif").html('');
	$("#txtName").css('border-color', '');
	if (choosenName == "")
	{
		$("#nameNotif").html(resources_YouCantLeaveThisBlank);
		$("#txtName").css('border-color', 'red');
		$("#txtName").focus();
		return false;
	}
	for (var i = 0; i < restrictedChars.length; i++)
	{
		if (choosenName.indexOf(restrictedChars[i]) > -1)
		{
			window.parent.alertMessage(resources_Warning, resources_TheFileOrFolderName + choosenName + resources_InvalidCharacters, resources_Ok);
			var strLength = $("#txtName").val().length * 2;
			$("#txtName").focus();
			$("#txtName")[0].setSelectionRange(strLength, strLength);
			$("#txtName").css('border-color', 'red');
			//    window.parent.hideLoading();
			return false;
		}
	}
	
	try {
		document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
		return RecordKey;
	} catch (e) {
		window.parent.alertMessage(resources_Warning,
				resources_PleaseFillRequired, resources_Ok);
		return null;
	}

}

function saveFailFunction(returnData) {

}

function saveSuccessFunction(returnData) {

	var name = returnData.getField('NAME');
	
	if (getQuerystring('choosenContent') != document.getElementById("contentTypeSelect").value) {
		var data = {
			s_cmd : "renamecontainerandcheckchange",
			folderNode : getQuerystring('NODEID'),
			
			newName : name.getRealValue(),
			oldName : name.getInitialValue(),
			
			record_Key :  getQuerystring('Code'),
			
			ContentType : itemContentTypeId,
			newContentTypeId : document.getElementById("contentTypeSelect").value
		};
		CallWebMethod(j2eServerConnector, data, function(responseData) {
			window.parent.$("#jstree").jstree("refresh");
			if("${isPattern}" != "1")
				{
				setTimeout(function() {
					window.parent.CloseDialog(0);
				}, 500);				
				}

		}, function(errMsg) {
			console.log(errMsg);
		});

	} else {
		setTimeout(function() {
			window.parent.CloseDialog(0);
		}, 500);
	}
}
