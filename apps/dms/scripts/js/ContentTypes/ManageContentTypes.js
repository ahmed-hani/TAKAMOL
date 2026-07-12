var arrContentTypes;
var arrCurrentContentTypes;
var contentTypeGroups;
var allowMultiContentTypes;
$(document).ready(function ()
{
	$(".dialog-box-toolbar").hide();
	showLoading();
	/*       var propData = {nodeId: getQuerystring("folderId", ""),nodeType:"cabinet","s_cmd": "getnodeprop"};
            	CallWebMethod(j2eServerConnector, propData, function (retVal) {
            	allowMultiContentTypes=retVal.d.allowMultiContentType;
            });
            */
	var data = {
		"folderId": getQuerystring("folderId", ""),
		"s_cmd": "getContentTypes"
	};
	CallWebMethod(j2eServerConnector, data, function (responseData)
	{
		arrContentTypes = JSON.stringify(responseData.arrContentTypes);
		arrCurrentContentTypes = JSON.stringify(responseData.arrCurrentContentTypes);
		contentTypeGroups = JSON.stringify(responseData.contentTypeGroups);
		var ContentTypesJSON = responseData.arrContentTypes; //JSON.parse(arrContentTypes);
		
		var currentContentTypesJSON = responseData.arrCurrentContentTypes; // JSON.parse(arrCurrentContentTypes);
		
		var contenttypeGroupsJSON = responseData.contentTypeGroups; //JSON.parse(contentTypeGroups);
		$("#ContentTypeGroups").empty();
		$("#ContentTypeGroups").append('<option value="All" >' + resources_All + '</option>');
		for (var i = 0; i < contenttypeGroupsJSON.length; i++)
		{
			$("#ContentTypeGroups").append('<option value="' + contenttypeGroupsJSON[i] + '" >' + contenttypeGroupsJSON[i] + '</option>');
		}
		var selectedGroup = $("#ContentTypeGroups").val();
		$("#ContentTypeListBox").empty();
		for (var i = 0; i < ContentTypesJSON.length; i++)
		{
			if ((selectedGroup == "All" || selectedGroup == ContentTypesJSON[i].Group) && !contentTypeIsUsed(ContentTypesJSON[i], currentContentTypesJSON))
			{
				$("#ContentTypeListBox").append('<option value="' + ContentTypesJSON[i].Id + '" group="' + ContentTypesJSON[i].Group + '">' + ContentTypesJSON[i].Title + '</option>');
			}
		}
		$("#ChoosenContentTypesListBox").empty();
		for (var i = 0; i < currentContentTypesJSON.length; i++)
		{
			if(currentContentTypesJSON[i].Type != 'F')
			{
				$("#ChoosenContentTypesListBox").append('<option value="' + currentContentTypesJSON[i].Id + '" group="' + currentContentTypesJSON[i].Group + '">' + currentContentTypesJSON[i].Title + '</option>');	
			}				
		}
		$("#ContentTypeGroups").hide();
		hideLoading();
	}, function (errMsg) {
		 alertMessage(resources_Warning, errMsg.responseText, resources_Ok);

	});
	var isDragging = false;
	$("#ContentTypeListBox").on("click", "option", function(e){
		$('Select[id$=ContentTypeListBox] option').prop('selected', false);
		$('Select[id$=ContentTypeListBox] option[value="' + e.target.value + '"]').prop('selected', true);
	}).mousedown(function(e) {
	    isDragging = false;
	}).mousemove(function() {
	    isDragging = true;
	}).mouseup(function(e) {
	    var wasDragging = isDragging;
	    isDragging = false;
	    if (wasDragging) {
	        e.preventDefault();
	        var selected = $("#ContentTypeListBox").find('option:selected');
	        var values = Array.from(selected).map((el) => el.value);
	        $("#ContentTypeListBox").val(values[0]);
	    }
	});;
});

function addButtonClick()
{
	// remove chosen options
	var selectedContentTypeValue = $('Select[id$=ContentTypeListBox]').val();
	$('Select[id$=ChoosenContentTypesListBox] option').prop('selected', true);
	removeButtonClick();
	$('Select[id$=ContentTypeListBox] option').prop('selected', false);
	$('Select[id$=ContentTypeListBox] option[value="' + selectedContentTypeValue + '"]').prop('selected', true);
	// remove chosen options
	var contentTypeListBox = $('Select[id$=ContentTypeListBox]');
	var currentContentTypeListBox = $('Select[id$=ChoosenContentTypesListBox]');
	var currentContentTypesJSON = JSON.parse(arrCurrentContentTypes);
	var ContentTypesJSON = JSON.parse(arrContentTypes);
	while (contentTypeListBox[0].selectedIndex != -1)
	{
		var option = contentTypeListBox[0].options[contentTypeListBox[0].selectedIndex];
		var contentType = {
			Id: option.value,
			Title: option.text,
			Group: option.getAttribute('group')
		};
		if (!contentTypeIsUsed(contentType, currentContentTypesJSON))
		{
			currentContentTypesJSON.push(contentType);
		}
		ContentTypesJSON = jQuery.grep(ContentTypesJSON, function (value)
		{
			return value.Id != contentType.Id;
		});
		contentTypeListBox[0].remove(contentTypeListBox[0].selectedIndex);
	}
	sortContentTypes(currentContentTypesJSON);
	currentContentTypeListBox.empty();
	for (var i = 0; i < currentContentTypesJSON.length; i++)
	{
		if(currentContentTypesJSON[i].Type != 'F')
		{
			currentContentTypeListBox.append('<option value="' + currentContentTypesJSON[i].Id + '" group="' + currentContentTypesJSON[i].Group + '">' + currentContentTypesJSON[i].Title + '</option>');
		}
		
	}
	if (contentTypeListBox[0].options.length == 0)
	{
		var removeButton = $("input[id$=RemoveButton]");
		var addButton = $("input[id$=AddButton]");
		addButton.attr('disabled', 'disabled');
		currentContentTypeListBox[0].selectedIndex = 0;
		removeButton.removeAttr('disabled');
	}
	else
	{
		contentTypeListBox[0].selectedIndex = 0;
	}
	arrCurrentContentTypes = JSON.stringify(currentContentTypesJSON);
	arrContentTypes = JSON.stringify(ContentTypesJSON);
	fillHiddenField();
}

function removeButtonClick()
{
	var addButton = $("input[id$=AddButton]");
	var contentTypeListBox = $('Select[id$=ContentTypeListBox]');
	var currentContentTypeListBox = $('Select[id$=ChoosenContentTypesListBox]');
	var currentContentTypesJSON = JSON.parse(arrCurrentContentTypes);
	var ContentTypesJSON = JSON.parse(arrContentTypes);
	var groupDropDownList = $("Select[id$=ContentTypeGroups]");
	while (currentContentTypeListBox[0].selectedIndex != -1)
	{
		var option = currentContentTypeListBox[0].options[currentContentTypeListBox[0].selectedIndex];
		var contentType = {
			Id: option.value,
			Title: option.text,
			Group: option.getAttribute('group')
		};
		if (!contentTypeIsUsed(contentType, ContentTypesJSON))
		{
			ContentTypesJSON.push(contentType);
		}
		currentContentTypesJSON = jQuery.grep(currentContentTypesJSON, function (value)
		{
			return value.Id != contentType.Id;
		});
		currentContentTypeListBox[0].remove(currentContentTypeListBox[0].selectedIndex);
	}
	sortContentTypes(ContentTypesJSON);
	contentTypeListBox.empty();
	var selectedGroup = groupDropDownList.val();
	for (var i = 0; i < ContentTypesJSON.length; i++)
	{
		if ((selectedGroup == "All" || selectedGroup == ContentTypesJSON[i].Group) && !contentTypeIsUsed(ContentTypesJSON[i], currentContentTypesJSON))
		{
			contentTypeListBox.append('<option value="' + ContentTypesJSON[i].Id + '" group="' + ContentTypesJSON[i].Group + '">' + ContentTypesJSON[i].Title + '</option>');
		}
	}
	if (currentContentTypeListBox[0].options.length == 0)
	{
		var removeButton = $("input[id$=RemoveButton]");
		removeButton.attr('disabled', 'disabled');
		contentTypeListBox[0].selectedIndex = 0;
		addButton.removeAttr('disabled');
	}
	else
	{
		currentContentTypeListBox[0].selectedIndex = 0;
	}
	arrCurrentContentTypes = JSON.stringify(currentContentTypesJSON);
	arrContentTypes = JSON.stringify(ContentTypesJSON);
	fillHiddenField();
}
function removeByIndex(index)
{
	var addButton = $("input[id$=AddButton]");
	var contentTypeListBox = $('Select[id$=ContentTypeListBox]');
	var currentContentTypeListBox = $('Select[id$=ChoosenContentTypesListBox]');
	var currentContentTypesJSON = JSON.parse(arrCurrentContentTypes);
	var ContentTypesJSON = JSON.parse(arrContentTypes);
	var groupDropDownList = $("Select[id$=ContentTypeGroups]");
	while (index != -1)
	{
		var option = currentContentTypeListBox[0].options[index];
		var contentType = {
			Id: option.value,
			Title: option.text,
			Group: option.getAttribute('group')
		};
		if (!contentTypeIsUsed(contentType, ContentTypesJSON))
		{
			ContentTypesJSON.push(contentType);
		}
		currentContentTypesJSON = jQuery.grep(currentContentTypesJSON, function (value)
		{
			return value.Id != contentType.Id;
		});
		currentContentTypeListBox[0].remove(index);
	}
	sortContentTypes(ContentTypesJSON);
	contentTypeListBox.empty();
	var selectedGroup = groupDropDownList.val();
	for (var i = 0; i < ContentTypesJSON.length; i++)
	{
		if ((selectedGroup == "All" || selectedGroup == ContentTypesJSON[i].Group) && !contentTypeIsUsed(ContentTypesJSON[i], currentContentTypesJSON))
		{
			contentTypeListBox.append('<option value="' + ContentTypesJSON[i].Id + '" group="' + ContentTypesJSON[i].Group + '">' + ContentTypesJSON[i].Title + '</option>');
		}
	}
	if (currentContentTypeListBox[0].options.length == 0)
	{
		var removeButton = $("input[id$=RemoveButton]");
		removeButton.attr('disabled', 'disabled');
		contentTypeListBox[0].selectedIndex = 0;
		addButton.removeAttr('disabled');
	}
	else
	{
		currentContentTypeListBox[0].selectedIndex = 0;
	}
	arrCurrentContentTypes = JSON.stringify(currentContentTypesJSON);
	arrContentTypes = JSON.stringify(ContentTypesJSON);
	fillHiddenField();
}

function contentTypesClick()
{
	var addButton = $("input[id$=AddButton]");
	var removeButton = $("input[id$=RemoveButton]");
	if ($('Select[id$=ContentTypeListBox] option').length != 0)
	{
		addButton.removeAttr('disabled');
	}
	removeButton.attr('disabled', 'disabled');
	$('Select[id$=ChoosenContentTypesListBox]')[0].selectedIndex = -1;
}

function currentContentTypesClick()
{
	var addButton = $("input[id$=AddButton]");
	var removeButton = $("input[id$=RemoveButton]");
	if ($('Select[id$=ChoosenContentTypesListBox] option').length != 0)
	{
		removeButton.removeAttr('disabled');
	}
	else
	{
		addButton.attr('disabled', 'disabled');
		removeButton.attr('disabled', 'disabled');
	}
	$('Select[id$=ContentTypeListBox]')[0].selectedIndex = -1;
	//addButton.attr('disabled', 'disabled');
}

function contentTypeIsUsed(contentType, contentTypes)
{
	var isUsed = false;
	for (var i = 0; i < contentTypes.length; i++)
	{
		if (contentTypes[i].Title == contentType.Title)
		{
			isUsed = true;
			return;
		}
	}
	return isUsed;
}

function fillContentTypes()
{
	var groupDropDownList = $("Select[id$=ContentTypeGroups]");
	var contentTypeListBox = $('Select[id$=ContentTypeListBox]');
	var currentContentTypesJSON = JSON.parse(arrCurrentContentTypes);
	var ContentTypesJSON = JSON.parse(arrContentTypes);
	var selectedGroup = groupDropDownList.val();
	contentTypeListBox.empty();
	for (var i = 0; i < ContentTypesJSON.length; i++)
	{
		if ((selectedGroup == "All" || selectedGroup == ContentTypesJSON[i].Group) && !contentTypeIsUsed(ContentTypesJSON[i], currentContentTypesJSON))
		{
			contentTypeListBox.append('<option value="' + ContentTypesJSON[i].Id + '" group="' + ContentTypesJSON[i].Group + '">' + ContentTypesJSON[i].Title + '</option>');
		}
	}
}

function sortContentTypes(contentTypes)
{
	contentTypes.sort(function (a, b)
	{
		return a.Title == b.Title ? 0 : a.Title < b.Title ? -1 : 1;
	});
}

function Save()
{
	var folderId;
	if (getQuerystring("patternId", "") != "")
	{
		folderId = getQuerystring("patternId", "");
	}
	else
	{
		folderId = getQuerystring("folderId", "");
	}
	//var data = JSON.stringify({ contentTypeToAdd: $("input[type=hidden][id$=SaveSelectedItemsHiddenFields]").val(), folderId: folderId });
	var contentType=$("input[type=hidden][id$=SaveSelectedItemsHiddenFields]").val();
	if (!contentType == "")
	{
		var data = {
				contentTypeToAdd: JSON.parse($("input[type=hidden][id$=SaveSelectedItemsHiddenFields]").val()),
				folderId: folderId,
				"s_cmd": "setcontenttype"
			};
			//if ( /*allowMultiContentTypes=="0" && */ JSON.parse($("input[type=hidden][id$=SaveSelectedItemsHiddenFields]").val()).length > 1)

			if ( allowMultiContentTypes=="0" )
			{
				GetMainParentWindow(window).alertMessage(resources_Warning, resources_OneContentType, resources_Ok);
			}
			else
			{
				CallWebMethod(j2eServerConnector, data, function (retVal)
				{
					if (retVal.d == 1)
					{
						GetMainParentWindow(window).alertMessage("${tr.Finish}", "${tr.NewFolderSuccess}","${tr.Ok}");
						
						//GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
					}
					else if (retVal.d == 2)
					{
						//GetMainParentWindow(window).alertMessage(resources_Finish, "Not Found Content Type Selected", resources_Ok);
						GetMainParentWindow(window).alertMessage("${tr.Warning}", "${tr.SelectAContentType}","${tr.Ok}");
						
					}
					else
					{
						//GetMainParentWindow(window).alertMessage(resources_Warning,  retVal.d.replace("</stillinuse>", resources_ContentTypeInUse), resources_Ok);
						GetMainParentWindow(window).alertMessage("${tr.Warning}", "${tr.OperationFailure}","${tr.Ok}");
					}
				}, function (fail)
				{
					
					GetMainParentWindow(window).alertMessage("${tr.Warning}", "${tr.OperationFailure}","${tr.Ok}");
					
					GetMainParentWindow(window).hideLoading();
				});
			}
	}
	else{
		GetMainParentWindow(window).alertMessage("${tr.Warning}", "${tr.SelectAContentType}","${tr.Ok}");
		
	}
	
}

function fillHiddenField()
{
	var hiddenField = $("input[type=hidden][id$=SaveSelectedItemsHiddenFields]");
	var currentContentTypesJSON = JSON.parse(arrCurrentContentTypes);
	var contentTypeIds = [];
	for (var i = 0; i < currentContentTypesJSON.length; i++)
	{
		contentTypeIds.push(currentContentTypesJSON[i].Id);
	}
	if (contentTypeIds.length > 0)
	{
		//hiddenField.val($.toJSON(contentTypeIds));
		hiddenField.val(JSON.stringify(contentTypeIds));
	}
	else
	{
		hiddenField.val("");
	}
}
