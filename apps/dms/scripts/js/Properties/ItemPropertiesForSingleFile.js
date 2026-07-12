var iconPath;
var isFolderProperties = 'False';
var contentTypesEnabled = 'True';
var oldContentType;
var contentTypeFieldId;
var itemContentTypeId;
var contentTypes;
var hasEditItemPermission = !getQuerystring("fromVersionHistory", false);
var g_presenceEnabled = true;
var mode;
var fieldsObject;
var currentContentTypesInsert = [];
var currentContentTypesUpdate = [];
var contentTypesObject;

$(document).ready(function () {	 
	showLoading();
	var isFolderProperties = "false";
	if (isFolderProperties.toLowerCase() == "true")
	{
		$("#GeneralInfoDiv").hide();
		$("#BarDiv").hide();
		$(".PropertiesMainContainer .ButtonsContainer").css("height", "100%")
	}
	else
	{
		DisplayDocumentImage();
	}
	mode = getQuerystring("mode", "View");
	loadItemProperties();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});


function loadItemProperties()
{
	var Params = {
		"s_cmd": "FormEdit",
		"node": getQuerystring("folderId", ""),
		"record": getQuerystring("itemId", ""),
		"fromUpload": getQuerystring("fromUpload", "1"),
		"contentTypeId": getQuerystring("ContentTypeId", ""),
		"formType": getQuerystring("formType", "")
	};
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		dataType: "json",
		data: Params,
		success: function (responseData)
		{
			
			contentTypeFieldId = responseData.contentTypeFieldId;
			itemContentTypeId = responseData.itemContentTypeId;
			contentTypes = JSON.stringify(responseData.contentTypes);
			if (responseData.CheckOutUser != "" && responseData.CheckOutUser != null)
			{
				if (responseData.CheckOutUser != currentUser)
				{
					console.log("NO PERM")
					hasEditItemPermission = false;
				}
			}
			renderForm(responseData.JSON, mode);
			$("#CreatedByLabel").html(responseData.CreatedBy);
			$("#LastModifiedLabel").html(responseData.LastModified)
			$("#CheckedOutLabel").html(responseData.CheckedOut)
			$("#DocumentTitleLabel").html(responseData.DocumentTitle);
			$("#DocumentIcon").attr("src", j2eServerHtml + responseData.DocumentIcon);
			try
			{
				GetMainParentWindow().hideLoading();
			}
			catch (e)
			{
				window.top.hideLoading();
			}
		},
		failure: function (errMsg)
		{
			console.log(errMsg);
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
				
		},
		error: function (errMsg)
		{
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
				
		}
	});
}

function renderForm(fields, mode)
{
	if (fields != "")
	{
		var html = "<div class='TableContainer'><table><tr><td>";
		fieldsObject = fields;
		if (mode.toLowerCase() == "edit" || mode.toLowerCase() == "new")
		{
			$("#EditButton").css("display", "none");
			$("#SecondEditButton").css("display", "none");
			$(".SecondEditButton").css("display", "none");
			var controlId = "<select id='contentChanger' onChange =  'ctChange();' style='display:none'>";
			for (var i = 0; i < fields.length; i++)
			{
				var schema = fieldsObject[i].JsonClientFormFieldSchema;
				var description = "";
				if (typeof (schema.Description) != "undefined")
				{
					description = schema.Description;
				}
				if (fieldsObject[i].FieldId == contentTypeFieldId)
				{
					if (contentTypesEnabled.toLowerCase() == "true" && contentTypes != "")
					{
						contentTypesObject = JSON.parse(contentTypes);
						for (var j = 0; j < contentTypesObject.length; j++)
						{
							if (contentTypesObject[j].Id == itemContentTypeId)
							{
								controlId += "<option value='" + contentTypesObject[j].Id + "' selected='selected'>" + contentTypesObject[j].Title + "</option>";
							}
							else
							{
								controlId += "<option value='" + contentTypesObject[j].Id + "'>" + contentTypesObject[j].Title + "</option>";
							}
							
							currentContentTypesInsert[contentTypesObject[j].Id] = contentTypesObject[j].TemplateInsert;
							currentContentTypesUpdate[contentTypesObject[j].Id] = contentTypesObject[j].TemplateUpdate;
						}
						controlId += "</select></td><tr>";
					}
				}
			}
			html += controlId;
			html += "<tr><td colspan ='2'><iframe frameBorder='0' style='width: 750px; height: 230px' name='ct-Container' id='ct-Container'></iframe></td></tr></table></div>";
			if (getQuerystring("source", "") == "batch")
			{
				$(".dialog-box-toolbar").hide();
			}
		}
		else
		{
			if (hasEditItemPermission.toString().toLowerCase() == "false")
			{
				$("#EditButton").css("display", "none");
				$("#SecondEditButton").css("display", "none");
				$(".SecondEditButton").css("display", "none");
			}
			$("#SaveButtonSpan").css("display", "none");
			if (isFolderProperties.toLowerCase() == "false")
			{
				$(".dialog-box-toolbar").css("display", "none");
			}
			if (getQuerystring("fromVersionHistory", "") == "true" && 1 == 0)
			{
				var versionProperties = fieldsObject;
				for (var j in fieldsObject)
				{
					var fieldValue = "";
					if (typeof (versionProperties[fieldsObject[j].JsonClientFormFieldSchema.Title]) != "undefined")
					{
						fieldValue = versionProperties[fieldsObject[j].JsonClientFormFieldSchema.Title];
					}
					var addField = true;
					switch (fieldsObject[j].JsonClientFormFieldSchema.Name)
					{
					case "ContentType":
						if (contentTypesEnabled.toLowerCase() == "true")
						{
							fieldValue = typeof (versionProperties["ContentTypeName"]) != "undefined" ? versionProperties["ContentTypeName"] : "";
						}
						else
						{
							addField = false;
						}
						break;
					case "FileLeafRef":
						fieldValue = typeof (versionProperties["Name"]) != "undefined" ? versionProperties["Name"] : "";
						break;
					case "Title":
						fieldValue = typeof (versionProperties["vti_title"]) != "undefined" ? versionProperties["vti_title"] : "";
						break;
					}
					if (addField)
					{
						html += "<tr>";
						html += "<td class='LabelColumn'><div class='fieldTitle'><label>" + fieldsObject[j].JsonClientFormFieldSchema.Title + "</label></div></td>";
						html += "<td class='DescColumn'><div class='LabelContainer'><label>" + fieldValue + "</label></div></td>";
						html += "</tr>";
					}
				}
			}
			else
			{
				for (var i = 0; i < fieldsObject.length; i++)
				{
					var schema = fieldsObject[i].JsonClientFormFieldSchema;
					var searchedVal = "";
					if (typeof (SearchFields) != "undefined" && SearchFields != null)
					{
						for (var k = 0; k < SearchFields.length; k++)
						{
							if (SearchFields[k].FieldName == schema.Name)
							{
								if (SearchFields[k].Operator == "Eq" || SearchFields[k].Operator == "Contains" || SearchFields[k].Operator == "BeginsWith")
								{
									searchedVal = SearchFields[k].FieldValue;
								}
								break;
							}
						}
					}
					if (fieldsObject[i].FieldId != contentTypeFieldId || contentTypesEnabled.toLowerCase() == "true")
					{
						html += "<tr>";
						html += "<td class='LabelColumn'><div class='fieldTitle'><label>" + schema.Title + "</label></div></td>";
						if (schema.Type.toLowerCase() == "datetime")
						{
							var dateValue = "";
							if (fieldsObject[i].ValueAsHTML != "" && fieldsObject[i].ValueAsHTML.indexOf(" ") > -1)
							{
								dateValue = fieldsObject[i].ValueAsHTML.split(" ")[0];
								if (typeof (dateValue) != "undefined" && dateValue != "")
								{
									var dateValueArray = dateValue.split("/");
									dateValue = dateValueArray[1] + "/" + dateValueArray[0] + "/" + dateValueArray[2];
									if (schema.DisplayFormat != 0)
									{
										dateValue = dateValue + " " + fieldsObject[i].ValueAsHTML.substring(fieldsObject[i].ValueAsHTML.indexOf(" "));
									}
								}
							}
							if (searchedVal != "")
							{
								searchedVal = dateValue;
							}
							html += "<td class='DescColumn'><div class='LabelContainer'><label>" + highlightText(dateValue, searchedVal) + "</label></div></td>";
						}
						else
						{
							html += "<td class='DescColumn'><div class='LabelContainer'><label>" + highlightText(fieldsObject[i].ValueAsHTML, searchedVal) + "</label></div></td>";
						}
						html += "</tr>";
					}
				}
			}
		}
		html += "</table></div>";
		$(html).appendTo('#MainDiv');
		oldContentType = document.getElementById("contentChanger").value;
		ctChange();
		$(".hijriDateField").each(function ()
		{
			if ("${se.language}" == "AR")
			{
				$(this).calendarsPicker($.extend(
				{
					calendar: $.calendars.instance('UmmAlQura', 'ar')
				}, $.calendarsPicker.regionalOptions['ar']));
			}
			else
			{
				$(this).calendarsPicker($.extend(
				{
					calendar: $.calendars.instance('UmmAlQura')
				}, $.calendarsPicker.regionalOptions['en-GB']));
			}
		});
		$(".userField").each(function ()
		{
			var index = $(this).attr("FieldIndex");
			initializePeoplePicker($(this).attr("id"), $(this).attr("value"), fieldsObject[Number(index)]);
		});
		var dp1 = [new Date().setHours(0, 0, 0, 0)];
		$("body").on("click", ".dateField", function ()
		{
			var datefieldObj = $(this);
			$(this).datepicker(
			{
				dateFormat: 'dd/mm/yy',
				onSelect: function (d)
				{
					dp1 = [];
					dp1.push(new Date(d.split("/")[2], parseInt(d.split("/")[1]) - 1, d.split("/")[0]).setHours(0, 0, 0, 0));
				},
				beforeShowDay: function (date)
				{
					if (date.setHours(0, 0, 0, 0) == dp1[0])
					{
						return [true, "grayHighlight", ''];
					}
					return [true, '', ''];
				}
			});
			$(this).datepicker("show");
			$(this).datepicker('setDate', $(this).val());
			$(this).datepicker().css("top", "-100");
			$('.ui-datepicker-today a').removeClass('ui-state-highlight');
		});
	}
	var toolbarHeight = document.getElementById("ToolBarDiv").clientHeight;
	$(".TableContainer").css("height", "calc(100% - (" + toolbarHeight + "px + 20px))");
	if (getQuerystring("multi", "") == "1")
	{
		var itemIds = JSON.parse(sessionStorage.getItem("editItems"));
		CallWebMethod("ItemProperties.aspx/GetItemsName", JSON.stringify(
		{
			itemIds: itemIds,
			folderId: getQuerystring("folderId", "")
		}), function (retVal)
		{
			if (retVal.d != "")
			{
				$("#multiEditFiles td:nth-child(3)").append(retVal.d);
			}
		}, function (retVal)
		{
			window.parent.alertMessage(resources_Warning, resources_OperationFailed, resources_Ok);
		});
	}
}

function TestURL(elementId)
{
	var stURL = "";
	var elem = document.getElementById(elementId);
	if (elem != null)
	{
		stURL = StURLNormalize(TrimWhiteSpaces(elem.value));
	}
	if (stURL == "") return;
	var idx = stURL.indexOf("://");
	if (idx + 3 == stURL.length) return;
	if (stURL.substr(0, 7) == "mailto:") open(stURL, "_self");
	else open(stURL, "_blank");
}

function StURLNormalize(stURL)
{
	if (stURL.substr(0, 2) == "\\\\" || stURL.substr(0, 2) == "\/\/") stURL = "file:" + stURL;
	if (stURL.substr(0, 5) == "file:") stURL = stURL.replace(/\\/g, "\/");
	return stURL;
}

function TrimWhiteSpaces(str)
{
	var st;
	var end;
	str = str.toString();
	var len = str.length;
	var ch;
	for (st = 0; st < len; st++)
	{
		ch = str.charAt(st);
		if (ch != ' ' && ch != '\t' && ch != '\n' && ch != '\r' && ch != '\f') break;
	}
	if (st == len) return "";
	for (end = len - 1; end > st; end--)
	{
		ch = str.charAt(end);
		if (ch != ' ' && ch != '\t' && ch != '\n' && ch != '\r' && ch != '\f') break;
	}
	end++;
	return str.substring(st, end);
}

function OnSelectionChange(fieldId, controlId)
{
	if (controlId == "SelectCandidate")
	{
		if ($("#" + fieldId + "_SelectCandidate option").size() > 0)
		{
			$("#" + fieldId + "_AddButton").removeAttr("disabled");
			$("#" + fieldId + "_RemoveButton").attr("disabled", "disabled");
			var selectedResultsOptions = $("#" + fieldId + "_SelectResult option:selected");
			for (var i = 0; i < selectedResultsOptions.length; i++)
			{
				$(selectedResultsOptions[i]).removeAttr("selected");
			}
		}
	}
	else
	{
		if ($("#" + fieldId + "_SelectResult option").size() > 0)
		{
			$("#" + fieldId + "_RemoveButton").removeAttr("disabled");
			$("#" + fieldId + "_AddButton").attr("disabled", "disabled");
			var selectedCandidateOptions = $("#" + fieldId + "_SelectCandidate option:selected");
			for (var i = 0; i < selectedCandidateOptions.length; i++)
			{
				$(selectedCandidateOptions[i]).removeAttr("selected");
			}
		}
	}
}

function AddItem(fieldId)
{
	DoItemAction(fieldId, "SelectCandidate", "SelectResult");
}

function RemoveItem(fieldId)
{
	DoItemAction(fieldId, "SelectResult", "SelectCandidate");
}

function CancelDialog()
{
	if (getQuerystring("isPreview", "") == "1")
	{
		window.location.href = window.location.href.replace(/(mode=)[^\&]+/, '$1view');
	}
	else
	{
		window.parent.CloseDialog(0);
	}
}

function DoItemAction(fieldId, fromId, toId)
{
	var selectResult = $("#" + fieldId + "_" + toId);
	var selectedOptions = $("#" + fieldId + "_" + fromId + " option:selected");
	for (var i = 0; i < selectedOptions.length; i++)
	{
		var selectedOption = $(selectedOptions[i]);
		selectResult.append(new Option(selectedOption.text(), selectedOption.val(), true, true));
		selectedOption.remove();
	}
	OnSelectionChange(fieldId, toId);
}

function ChangeContentType(obj)
{
	var location = window.location.href;
	if (location.indexOf("ContentTypeId=") > -1)
	{
		location = window.location.href.replace(/(ContentTypeId=)[^\&]+/, '$1' + $(obj).val());
	}
	else
	{
		location += "&ContentTypeId=" + $(obj).val();
	}
	window.location.href = location;
}

function initializePeoplePicker(peoplePickerElementId, value, schema)
{
	$("#" + peoplePickerElementId).html('<input id="' + peoplePickerElementId + '_TopSpan" class="dialog-input-text" type="text" maxlength="undefined" fieldindex="1" value="' + value + '" placeholder="Enter names or email addresses..." />');
	$("#" + peoplePickerElementId + "_TopSpan").autocomplete(
	{
		source: function (request, response)
		{
			$.ajax(
			{
				url: j2eServerConnector,
				dataType: "json",
				data:
				{
					q: request.term,
					s_cmd: "users"
				},
				success: function (data)
				{
					response(data);
				}
			});
		},
		minLength: 1,
		select: function (event, ui)
		{
			console.log(ui.item ? "Selected: " + ui.item.label : "Nothing selected, input was " + this.value);
		},
		open: function () {},
		close: function () {}
	});
}

function getUserInfo(id)
{
	return $("#" + id + "_TopSpan").val();
}

function Edit()
{
	if (getQuerystring("isPreview", "") == "1")
	{
		window.parent.parent.showLoading();
	}
	else
	{
		window.parent.showLoading();
	}
	mode = 'edit';
	var location = window.location.href;
	if (location.indexOf("mode=") > -1)
	{
		location = window.location.href.replace(/(mode=)[^\&]+/, '$1Edit');
	}
	else
	{
		location += "&mode=Edit";
	}
	if (location.indexOf("formType=") > -1)
	{
		location = window.location.href.replace(/(formType=)[^\&]+/, '$1update');
	}
	else
	{
		location += "&formType=update";
	}
	window.location.href = location;
}

function Save()
{
	var mainWindow = GetMainParentWindow();
	mode = "View";
	
	mainWindow.showLoading();
	var RecordKey = save();
	var fieldsValues = new Array();
	var isValid = true;
	var emptyVal = false;
	$("[SPType='SPFieldValue']").each(function ()
	{
		var index = $(this).attr("FieldIndex");
		var itemField = fieldsObject[Number(index)];
		var type = $(this).attr("type");
		if (typeof (type) == "undefined")
		{
			type = "";
		}
		var value = this.value;
		switch (type.toLowerCase())
		{
		case "lookup":
			var selectedOptions = $("#" + $(this).attr("id") + " option");
			var lookupValues = new Array();
			for (var i = 0; i < selectedOptions.length; i++)
			{
				var selectedOption = $(selectedOptions[i]);
				var lookupValue = {
					"value": selectedOption.val(),
					"text": selectedOption.text()
				};
				lookupValues[lookupValues.length] = lookupValue;
			}
			$("#" + $(this).attr("id")).css("border-color", "");
			if (itemField.JsonClientFormFieldSchema.Required && lookupValues.length == 0)
			{
				$("#" + $(this).attr("id")).css("border-color", "red");
				emptyVal = true;
				isValid = false;
			}
			value = JSON.stringify(lookupValues);
			break;
		case "radiobutton":
			value = $("input[type='radio'][name='" + $(this).attr("id") + "']:checked").val();
			break;
		case "checkboxes":
			var checkBoxValue = "";
			$("input[type='checkbox'][name='" + $(this).attr("id") + "']:checked").each(function ()
			{
				checkBoxValue += $(this).siblings().text() + ";";
			});
			value = checkBoxValue;
			break;
		case "checkbox":
			value = this.checked;
			break;
		case "text":
			if ($(this).attr("class").indexOf("dateField") > -1)
			{
				if ($(this).val() != "")
				{
					var selectedDate = $(this).val().split("/");
					var selectedHours = $("#" + this.id + "_hours").val();
					var selectedMinutes = $("#" + this.id + "_minutes").val();
					if (selectedHours < 10)
					{
						selectedHours = "0" + selectedHours;
					}
					if (selectedMinutes < 10)
					{
						selectedMinutes = "0" + selectedMinutes;
					}
					var day = selectedDate[0];
					var month = selectedDate[1];
					var year = selectedDate[2];
					var fdate;
					var toValidate;
					if (itemField.JsonClientFormFieldSchema.DisplayFormat == 1)
					{
						fdate = year + "-" + month + "-" + day + " " + selectedHours + ":" + selectedMinutes + ":00";
					}
					else
					{
						fdate = year + "-" + month + "-" + day;
					}
					toValidate = day + "/" + month + "/" + year;
					value = fdate;
					if (isDate(toValidate) == false)
					{
						isValid = false;
					}
				}
			}
			if (itemField.JsonClientFormFieldSchema.Name == "FileLeafRef")
			{
				if (!ValidateFileName(value))
				{
					window.parent.alertMessage(resources_Warning, resources_TheFileOrFolderName + value + resources_InvalidCharacters, resources_Ok);
					isValid = false;
				}
			}
			else if (itemField.JsonClientFormFieldSchema.Type.toLowerCase() == "url")
			{
				var description = $("#" + $(this).attr("id").replace("_UrlFieldUrl", "_UrlFieldDescription"));
				description = description.val() == "" ? " " : "," + description.val();
				value = this.value + description;
			}
			break;
		}
		$("#" + itemField.JsonClientFormFieldSchema.Id).css("border-color", "");
		if ($("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").length > 0)
		{
			$("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").html("");
		}
		if (itemField.JsonClientFormFieldSchema.Required && ((type.toLowerCase() != "radiobutton" && value.trim() == "") || typeof (value) == "undefined"))
		{
			isValid = false;
			if (typeof (value) == "undefined")
			{
				$("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").css("color", "red");
				$("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").html(resources_YouCantLeaveThisBlank);
			}
			else
			{
				$("#" + itemField.JsonClientFormFieldSchema.Id).css("border-color", "red");
				emptyVal = true;
				if ($("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").length > 0)
				{
					$("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").css("color", "red");
					$("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").html(resources_YouCantLeaveThisBlank);
				}
			}
		}
		else if (itemField.JsonClientFormFieldSchema.FieldType == "Number" && value != "")
		{
			var msg = "";
			if (!jQuery.isNumeric(value))
			{
				msg = resources_OnlyNumber;
			}
			else
			{
				var minimumValue = itemField.JsonClientFormFieldSchema.MinimumValue;
				var maximumValue = itemField.JsonClientFormFieldSchema.MaximumValue;
				if (minimumValue != "" && maximumValue != "")
				{
					if (Number(value) < Number(minimumValue) || Number(value) > Number(maximumValue))
					{
						msg = resources_ValueBetween + minimumValue + " " + resources_And + " " + maximumValue + ".";
					}
				}
				else if (minimumValue != "" && Number(value) < Number(minimumValue))
				{
					msg = resources_ValueGreater + minimumValue + ".";
				}
				else if (maximumValue != "" && Number(value) > Number(maximumValue))
				{
					msg = resources_ValueLess + maximumValue + ".";
				}
			}
			var numberErrorId = "NumberError_" + itemField.FieldId;
			if (msg != "")
			{
				if ($("#" + numberErrorId).length > 0)
				{
					$("#" + numberErrorId).text(msg).css("color", "red");
				}
				else
				{
					$("#" + itemField.JsonClientFormFieldSchema.Id).parent().append("<span id='" + numberErrorId + "' class='RedStar'>" + msg + "</span>");
				}
				isValid = false;
			}
			else
			{
				itemField.ValueAsHTML = value.trim();
				if (getQuerystring("multi", "") == "1")
				{
					itemField.Include = $("#" + itemField.JsonClientFormFieldSchema.Id + "_chkMulti").is(":checked");
				}
				fieldsValues[fieldsValues.length] = itemField;
			}
		}
		else
		{
			if (itemField.JsonClientFormFieldSchema.FieldType.toLowerCase() != "boolean")
			{
				itemField.ValueAsHTML = (typeof (value) == "undefined") ? "" : value.trim();
			}
			else
			{
				itemField.ValueAsHTML = value;
			}
			if (itemField.JsonClientFormFieldSchema.Id == contentTypeFieldId)
			{
				itemField.Include = true;
			}
			else
			{
				if (getQuerystring("multi", "") == "1")
				{
					itemField.Include = $("#" + itemField.JsonClientFormFieldSchema.Id + "_chkMulti").is(":checked");
				}
			}
			fieldsValues[fieldsValues.length] = itemField;
		}
	});
	$(".userField").each(function ()
	{
		var users = getUserInfo(this.id);
		var index = $(this).attr("FieldIndex");
		var itemField = fieldsObject[index];
		$("#" + itemField.JsonClientFormFieldSchema.Id + "_TopSpan").css("border-color", "");
		if (itemField.JsonClientFormFieldSchema.Required && users == "")
		{
			isValid = false;
			$("#" + itemField.JsonClientFormFieldSchema.Id + "_TopSpan").css("border-color", "red");
			emptyVal = true;
		}
		else
		{
			itemField.ValueAsHTML = users;
			if (getQuerystring("multi", "") == "1")
			{
				itemField.Include = $("#" + itemField.JsonClientFormFieldSchema.Id + "_chkMulti").is(":checked");
			}
			fieldsValues[fieldsValues.length] = itemField;
		}
	});
	var itemsIds = [];
	if (sessionStorage.getItem("editItems") == null)
	{
		itemsIds.push(getQuerystring("itemId", ""));
	}
	else
	{
		itemsIds = JSON.parse(sessionStorage.getItem("editItems"));
	}
	if (isValid && RecordKey != null)
	{
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			data:
			{
				"contentTypeId": document.getElementById("contentChanger").value,
				"folderId": getQuerystring("folderId", ""),
				"itemIds": itemsIds,
				"UploadOn": RecordKey,
				"fromUpload": getQuerystring("fromUpload", ""),
				"isViewProp": getQuerystring("isViewProp", ""),
				"formType": getQuerystring("formType", ""),
				"s_cmd": "save"
			},
			dataType: "json",
			success: function (retVal)
			{
				if (retVal.d.indexOf("Exception") > -1)
				{
					mainWindow.hideLoading();
					var message = retVal.d.substring(11, retVal.d.length);
					mainWindow.alertMessage(resources_Warning, message, resources_Ok);
				}
				else
				{
					mainWindow.hideLoading();
					if (getQuerystring("itemId", "") == "" || getQuerystring("itemId", "") == null)
					{
						mainWindow.$("#jstree").jstree(true).refresh_node(getQuerystring("folderId", ""));
						OpenFolder(retVal.d);
					}
					if (isFolderProperties.toLowerCase() == "true")
					{
						mainWindow.$("#jstree").jstree(true).refresh_node(getQuerystring("folderId", ""));
					}
					if (getQuerystring("isPreview", "") == "1")
					{
						mainWindow.ReBuildGridInActiveTab();
						var location = window.location.href;
						if (location.indexOf("mode=") > -1)
						{
							location = window.location.href.replace(/(mode=)[^\&]+/, '$1View');
						}
						else
						{
							location += "&mode=View";
						}
						window.location.href = location;
					}
					else if (getQuerystring("source", "") == "batch")
					{
						mainWindow.hideLoading();
					}
					else
					{
						CloseAndReloadTab();
					}
				}
			},
			failure: function (response)
			{
				mainWindow.hideLoading();
				mainWindow.alertMessage(resources_Warning, retVal.d, resources_Ok);
			}
		});
	}
	else
	{
		if (emptyVal)
		{
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
		}
		mainWindow.hideLoading();
	}
}

function CloseAndReloadTab()
{
	var folderId = getQuerystring("folderId", "");
	var tableName = window.parent.$("#jstree").jstree(true).get_node(folderId).original.tableName;
	var url = "apps/dms/templates/DisplayItems.html&folderId=" + folderId + "&UseFM=yes&TableName2=" + tableName;
	var node = window.parent.$('#jstree').jstree(true).get_node(folderId);
	var rootNode = window.parent.$('#jstree').jstree(true).get_path(node, "/");
	url = url + '&l_command=' + node.original.command + '&l_tableparams=' + node.original.tableParams;
	window.parent.CreateTab(node.text, folderId, url, undefined, rootNode, node, true);
	setTimeout(function ()
	{
		window.parent.CloseDialog(0);
	}, 1000);
}

function DisplayDocumentImage()
{
	if (typeof (iconPath) != "undefined")
	{
		$("#DocumentIcon").attr("src", iconPath);
	}
}

function highlightText(innerHTML, text)
{
	innerHTML = innerHTML.toString();
	var index = innerHTML.toLowerCase().indexOf(text.toLowerCase());
	if (index >= 0)
	{
		innerHTML = innerHTML.substring(0, index) + "<span class='highlight'>" + innerHTML.substring(index, index + text.length) + "</span>" + innerHTML.substring(index + text.length);
	}
	return innerHTML;
}

function OpenFolder(folderId)
{
	var data = JSON.stringify(
	{
		folderId: UniqueIdParser(folderId)
	});
	var rootNode = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + webId));
	window.parent.$("#jstree").jstree("open_node", rootNode);
	CallWebMethod("ItemProperties.aspx/GetFolderHierarchyById", data, function (retVal)
	{
		window.parent.$('#jstree').jstree("deselect_all");
		folderStructure = JSON.parse(retVal.d);
		var node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
		folderStructure.splice(folderStructure.length - 1, 1);
		var currentNode = node;
		while (folderStructure.length > 0 && node && node.state.loaded)
		{
			node = window.parent.$('#jstree').jstree(true).get_node(window.parent.$("#" + folderStructure[folderStructure.length - 1].Id));
			if (node)
			{
				folderStructure.splice(folderStructure.length - 1, 1);
				currentNode = node;
			}
		}
		sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
		if (folderStructure.length == 0)
		{
			window.parent.$('#jstree').jstree("select_node", node);
		}
		window.parent.$("#jstree").jstree("open_node", currentNode);
	}, function (fail) {});
}

function UniqueIdParser(uniqueId)
{
	return uniqueId;
}
var MoreInfo = false;

function MoreInfoToogle()
{
	if (MoreInfo)
	{
		$("#GeneralInfoDiv").hide();
		$(".ButtonsContainer").show();
		$("#MoreInfoIcon").removeClass("UpArrow");
		$("#MoreInfoIcon").addClass("DownArrow");
		MoreInfo = false;
	}
	else
	{
		$(".ButtonsContainer").hide();
		$("#GeneralInfoDiv").show();
		$("#MoreInfoIcon").removeClass("DownArrow");
		$("#MoreInfoIcon").addClass("UpArrow");
		MoreInfo = true;
	}
}
var RecordKey;
var showgrid = function (returnRec)
{
	RecordKey = returnRec.key;
}
var errorDialoge = function (returnRec)
{
	alert("error")
}

function ctChange()
{
	
	var ct = document.getElementById("contentChanger").value;
	var thurl = "";
	if (getQuerystring("formType", "") === "insert") thurl = "ShowPage?UseFM=yes&CSRFId=${CSRFId}&Template=" + currentContentTypesInsert[ct];
	else if ((getQuerystring("formType", "") === "update"))
		if (oldContentType !== ct) thurl = "ShowPage?UseFM=yes&Template=" + currentContentTypesInsert[ct];
		else thurl = "ShowPage?UseFM=yes&CSRFId=${CSRFId}&Template=" + currentContentTypesUpdate[ct];
	if (getQuerystring("formType", "") === "update") thurl += "&Code=" + getQuerystring("itemId", "").split("%%")[1];
	document.getElementById("ct-Container").src = thurl;
}

function save()
{
	try
	{
		document.getElementById('ct-Container').contentWindow.RECORD.insert(showgrid, errorDialoge);
		return RecordKey;
	}
	catch (e)
	{
		alert(e)
		return null;
	}
}

function updateContols(controls)
{
	var select = document.getElementById("contentChanger");
	var option;
	for (var i = 0; i < controls.length; i++)
	{
		option = document.createElement("option");
		option.text = controls[i].Title;
		option.value = controls[i].Id;
		select.appendChild(option);
	}
}
