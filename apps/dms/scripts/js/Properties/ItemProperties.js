var iconPath;
var contentTypesEnabled = 'True';
var isFolderProperties = 'False';
var oldContentType;
var contentTypeFieldId; // = 'c042a256-787d-4a6f-8a8a-cf6ab767f12d'; 
var itemContentTypeId; // = '0x010100717CEE31360D824F8B23406EDD11AD39';
var contentTypes; // = '[{"Id":"0x010100950D1E5AF4308B45ACA7A436B2A4B119","Title":"Document"},{"Id":"0x010101007120636CD20DDF429992CD479B5D960A","Title":"Form"},{"Id":"0x0101006C8F2C9DDA33E9468003087D7901030A00879CA7757768FE47909CAB9741C82E18","Title":"Invoice"}]'; 
//var fields = '[{\"FieldId\":\"c042a256-787d-4a6f-8a8a-cf6ab767f12d\",\"ValueAsHTML\":\"Document\",\"JsonClientFormFieldSchema\":{\"Id\":\"c042a256-787d-4a6f-8a8a-cf6ab767f12d\",\"Title\":\"Content Type\",\"Hidden\":false,\"IMEMode\":null,\"Name\":\"ContentType\",\"Required\":false,\"Direction\":\"none\",\"FieldType\":\"Computed\",\"Description\":\"\",\"ReadOnlyField\":false,\"Type\":\"Computed\"},\"Include\":true},{\"FieldId\":\"8553196d-ec8d-4564-9861-3dbe931050c8\",\"ValueAsHTML\":\"BrowseIcon.png\",\"JsonClientFormFieldSchema\":{\"Id\":\"8553196d-ec8d-4564-9861-3dbe931050c8\",\"Title\":\"Name\",\"Hidden\":false,\"IMEMode\":null,\"Name\":\"FileLeafRef\",\"Required\":true,\"Direction\":\"none\",\"FieldType\":\"File\",\"Description\":\"\",\"ReadOnlyField\":false,\"Type\":\"File\"},\"Include\":true},{\"FieldId\":\"fa564e0f-0c70-4ab9-b863-0177e6ddd247\",\"ValueAsHTML\":\"Thiiiiiiiis\",\"JsonClientFormFieldSchema\":{\"Id\":\"fa564e0f-0c70-4ab9-b863-0177e6ddd247\",\"Title\":\"Title\",\"Hidden\":false,\"IMEMode\":null,\"Name\":\"Title\",\"Required\":false,\"Direction\":\"none\",\"FieldType\":\"Text\",\"Description\":\"\",\"ReadOnlyField\":false,\"Type\":\"Text\",\"MaxLength\":255},\"Include\":true}]';
//var hasEditItemPermission =  !getQuerystring("fromVersionHistory",'True');
var hasEditItemPermission = !getQuerystring("fromVersionHistory", false); //modified on line 419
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
	showLoading();
	
	var isFolderProperties = getQuerystring("isFolderProperties", "false");
	if (isFolderProperties.toLowerCase() == "true")
	{
		$("#TitleDiv").hide();
		$("#BarDiv").hide();
		$(".PropertiesMainContainer .ButtonsContainer").css("height", "100%")
	}
	else
	{
		DisplayDocumentImage();
	}
	mode = getQuerystring("mode", "View");
	if (isFolderProperties.toLowerCase() == "true")
	{
		loadFolderProperties();
	}
	else loadItemProperties();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});
function loadFolderProperties()
{
	var Params = {
		"s_cmd": "FolderFormEdit",
		"node": getQuerystring("folderId", ""),
		"record": getQuerystring("itemId", ""),
		"fromUpload": getQuerystring("fromUpload", "0"),
		"contentTypeId": getQuerystring("ContentTypeId", ""),
		"formType": getQuerystring("formType", ""),
		"mode": getQuerystring("mode", "")
	};
	CallWebMethod(j2eServerConnector, Params,function (responseData)
			{
		folderContentTypes = responseData.contentTypes;
		renderFolderForm(folderContentTypes);
	} ,function (errMsg)
	{
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
	
}

function renderFolderForm(contentTypesObject)
{
	var html;
	if (mode === "View") html = "<div class='TableContainer'><table><tr><td style='display:none' ><span style='padding-right:40px'>&nbsp;${tr.ChooseContentType}</span>";
	else html = "<div class='TableContainer'><table><tr><td style='display:none' ><span style='padding-right:40px'>&nbsp;${tr.ChooseContentType}</span>";
	$("#EditButton").css("display", "none");
	$("#SecondEditButton").css("display", "none");
	$(".SecondEditButton").css("display", "none");
	var controlId; //html += "<tr class='multiEditFiles' id='multiEditFiles' style='display: none;'><td></td><td class='LabelColumn'><label>" + resources_Items + "</label></td><td class='DescColumn'></td></tr>";
	if (mode === "View") controlId = "<select style='display:none' id='contentChanger' onChange =  'ctChange();'>";
	else controlId = "<select style='display:none' id='contentChanger' onChange =  'ctChange();'>";
	for (var j = 0; j < contentTypesObject.length; j++)
	{
		if (contentTypesObject[j].isCurr == "yes" && getQuerystring("formType", "") != "insert")
		{
			controlId += "<option value='" + contentTypesObject[j].ContentType.DKEY + "' selected='selected'>" + contentTypesObject[j].ContentType.CT_DESCRIPTION + "</option>";
		/*	itemContentTypeId = contentTypesObject[j].dKey;
			currentContentTypesInsert[contentTypesObject[j].dKey] = contentTypesObject[j].TemplateUpdate;
			currentContentTypesUpdate[contentTypesObject[j].dKey] = contentTypesObject[j].TemplateUpdate;*/
		}
		else
		{
			controlId += "<option value='" + contentTypesObject[j].ContentType.DKEY + "'>" + contentTypesObject[j].ContentType.CT_DESCRIPTION + "</option>";
			/*currentContentTypesInsert[contentTypesObject[j].dKey] = contentTypesObject[j].TemplateInsert;
			currentContentTypesUpdate[contentTypesObject[j].dKey] = contentTypesObject[j].TemplateInsert;*/
		}
	}
	controlId += "</select></td><tr>";
	html += controlId;
	html += "<tr><td colspan ='2'><iframe frameBorder='0' style='padding-top:5px;width: 100%; height: " + getHieght(120) + "px' name='ct-Container' id='ct-Container' ></iframe></td></tr></table></div>";
	$(html).appendTo('#MainDiv');
	$('#ct-Container').load(function ()
	{
		console.log('asdasdas')
	});
	ctChange();
}

function getHieght(value)
{
	if (value == null || value == "") value = 0;
	return $(document).height() - value;
}

function loadItemProperties()
{
	var Params = {
		"s_cmd": "FormEdit",
		"node": getQuerystring("folderId", ""),
		"record": getQuerystring("itemId", ""),
		"fromUpload": getQuerystring("fromUpload", "0"),
		"contentTypeId": getQuerystring("ContentTypeId", ""),
		"formType": getQuerystring("formType", ""),
		"mode": getQuerystring("mode", "")
	};
	
	
	CallWebMethod(j2eServerConnector, Params, function (responseData)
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
		$("#DocumentInfosLabel").html(responseData.DocumentInfos);
		$("#DocumentIcon").attr("src", j2eServerHtml + responseData.DocumentIcon);
		try
		{
			GetMainParentWindow().hideLoading();
		}
		catch (e)
		{
			window.top.hideLoading();
		}
	}, function (errMsg)
	{
		 alertMessage(resources_Warning, response.responseText, resources_Ok);
			
	});
		
}

function renderForm(fields, mode)
{
	if (fields != "")
	{
		var html;
		if (mode === "View") html = "<div class='TableContainer'><table><tr><td style='display:none' ><span style='padding-right:40px'>&nbsp;${tr.ChooseContentType}</span>";
		else html = "<div class='TableContainer'><table><tr><td style='display:none' ><span style='padding-right:40px'>&nbsp;${tr.ChooseContentType}</span>";
		//fieldsObject = JSON.parse(fields);
		fieldsObject = fields;
		if (mode.toLowerCase() == "edit" || mode.toLowerCase() == "new")
		{
			$("#EditButton").css("display", "none");
			$("#SecondEditButton").css("display", "none");
			$(".SecondEditButton").css("display", "none");
			
			var controlId; //html += "<tr class='multiEditFiles' id='multiEditFiles' style='display: none;'><td></td><td class='LabelColumn'><label>" + resources_Items + "</label></td><td class='DescColumn'></td></tr>";
			if (mode === "View") controlId = "<select style='display:none' id='contentChanger' onChange =  'ctChange();'>";
			else controlId = "<select style='display:none' id='contentChanger' onChange =  'ctChange();'>";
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
						if (getQuerystring("formType", "") == "insert")
						{
							for (var j = 0; j < contentTypesObject.length; j++)
							{
								/* 	if (contentTypesObject[j].Id == itemContentTypeId ) {  */
								if (j == 0)
								{
									controlId += "<option value='" + contentTypesObject[j].Id + "' selected='selected'>" + contentTypesObject[j].Title + "</option>";
									itemContentTypeId = contentTypesObject[j].Id;
								}
								else
								{
									controlId += "<option value='" + contentTypesObject[j].Id + "'>" + contentTypesObject[j].Title + "</option>";
								}
								currentContentTypesInsert[contentTypesObject[j].Id] = contentTypesObject[j].TemplateInsert;
								currentContentTypesUpdate[contentTypesObject[j].Id] = contentTypesObject[j].TemplateUpdate;
							}
						}
						else
						{
							for (var j = 0; j < contentTypesObject.length; j++)
							{
								if (contentTypesObject[j].Id == itemContentTypeId)
								{
									/* if(j==0)
									{ */
									controlId += "<option value='" + contentTypesObject[j].Id + "' selected='selected'>" + contentTypesObject[j].Title + "</option>";
									itemContentTypeId = contentTypesObject[j].Id;
								}
								else
								{
									controlId += "<option value='" + contentTypesObject[j].Id + "'>" + contentTypesObject[j].Title + "</option>";
								}
								currentContentTypesInsert[contentTypesObject[j].Id] = contentTypesObject[j].TemplateInsert;
								currentContentTypesUpdate[contentTypesObject[j].Id] = contentTypesObject[j].TemplateUpdate;
							}
						}
						controlId += "</select></td><tr>";
					}
				}
			}
			html += controlId;
			//                         html += "<tr><td colspan ='2'><iframe id='contentTypeFields' style= 'height:200px;' src='ShowPage?UseFM=yes&Template=apps/testing/templates/UploadSingleFile.html'/></td></tr></table></div>";
			html += "<tr><td colspan ='2'><iframe frameBorder='0' style='padding-top:5px;width: 100%; height: " + getHieght(260) + "px' name='ct-Container' id='ct-Container'></iframe></td></tr></table></div>";
			/* for (var i = 0; i < fields.length; i++) {
			        var controlId = "";
			        var schema = fieldsObject[i].JsonClientFormFieldSchema;
			        var description = "";
			        if (typeof (schema.Description) != "undefined") {
			            description = schema.Description;
			        }
						
			        if (fieldsObject[i].FieldId == contentTypeFieldId) {
			            if (contentTypesEnabled.toLowerCase() == "true" && contentTypes != "") {
						
			                var contentTypesObject = JSON.parse(contentTypes);
			                controlId = "<select class='dialog-input-text' id='" + schema.Id + "' SPType='SPFieldValue' value='" + itemContentTypeId + "' onchange='ChangeContentType(this);' FieldIndex='" + i + "'>";
						
			                for (var j = 0; j < contentTypesObject.length; j++) {
			                    if (contentTypesObject[j].Id == itemContentTypeId) {
			                        controlId += "<option value='" + contentTypesObject[j].Id + "' selected='selected'>" + contentTypesObject[j].Title + "</option>";
			                    }
			                    else {
			                        controlId += "<option value='" + contentTypesObject[j].Id + "'>" + contentTypesObject[j].Title + "</option>";
			                    }
			                }
			                controlId += "</select>";
			            }
			        }
			        else {
			            switch (schema.Type.toLowerCase()) {
			                case "url":
			                    var fieldValue = fieldsObject[i].ValueAsHTML == "" ? 'http://' : fieldsObject[i].ValueAsHTML.split(',')[0];
			                    var fieldDesc = fieldsObject[i].ValueAsHTML == "" ? "" : fieldsObject[i].ValueAsHTML.split(',')[1];
			                    controlId = "<span dir='none'><span class='ms-formdescription'>Type the Web address:&nbsp;(<a id='Hyperlink_" + schema.Id + "' href=javascript:TestURL('Hyperlink_" + schema.Id + "_UrlFieldUrl') target='_self'>Click here to test</a>)<br></span><input SPType='SPFieldValue' title='" + schema.Title + "' class='ms-long' id='Hyperlink_" + schema.Id + "_UrlFieldUrl'  value='" + fieldValue + "' FieldIndex='" + i + "' dir='ltr' type='text'><br><span class='ms-formdescription'>Type the description:&nbsp;<br></span><input title='Description' class='ms-long' id='Hyperlink_" + schema.Id + "_UrlFieldDescription' type='text' maxlength='255' value='" + fieldDesc + "'><br></span>";
			                    break;
						
			                case "lookup":
			                    var lookupValues = null;
			                    if (fieldsObject[i].ValueAsHTML.indexOf(";") > -1) {
			                        lookupValues = fieldsObject[i].ValueAsHTML.split("; ");
			                    }
			                    controlId = "<table id='" + schema.Id + "_MultiLookup_topTable' border='0' cellspacing='0' cellpadding='0'>";
			                    controlId += "<tr><td ><select class='dialog-input-text SelectCandidate' id='" + schema.Id + "_SelectCandidate' multiple='multiple' onchange='OnSelectionChange(\"" + schema.Id + "\",\"SelectCandidate\");'>";
						
			                    var hasOptions = false;
			                    if (typeof (schema.Choices) != "undefined") {
			                        hasOptions = true;
			                        for (var j = 0; j < schema.Choices.length; j++) {
			                            if (lookupValues != null && lookupValues.indexOf(schema.Choices[j].LookupValue) < 0) {
			                                controlId += "<option value='" + schema.Choices[j].LookupId + "'>" + schema.Choices[j].LookupValue + "</option>";
			                            }
			                        }
			                    }
			                    controlId += "</select></td>";
			                    controlId += "<td class='TableColumn'>";
			                    controlId += "<td align='center'  valign='middle'>";
			                    controlId += "<input id='" + schema.Id + "_AddButton' type='button' value='" + resources_Add + " >' onclick='AddItem(\"" + schema.Id + "\");'><br><br>";
			                    controlId += "<input disabled='' id='" + schema.Id + "_RemoveButton' type='button' value='< " + resources_Remove + "'  onclick='RemoveItem(\"" + schema.Id + "\");'></td>";
			                    controlId += "<td class='TableColumn'>";
			                    controlId += "<td ><select class='dialog-input-text SelectResult' id='" + schema.Id + "_SelectResult' SPType='SPFieldValue' type='lookup' multiple='multiple' onchange='OnSelectionChange(\"" + schema.Id + "\",\"SelectResult\");'  value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'>";
			                    if (lookupValues != null) {
			                        for (var k = 0; k < lookupValues.length; k++) {
			                            var returnedData = $.grep(schema.Choices, function (element, index) {
			                                return element.LookupValue == lookupValues[k];
			                            });
						
			                            if (returnedData.length > 0) {
			                                controlId += "<option value='" + returnedData[0].LookupId + "'>" + returnedData[0].LookupValue + "</option>";
			                            }
			                        }
			                    }
			                    controlId += "</select></td>";
			                    controlId += "</tr></table></div>";
			                    break;
						
			                case "datetime":
			                    var dateValue = fieldsObject[i].ValueAsHTML.split(" ")[0];
			                    if (dateValue != "") {
			                        var dateValueArray = dateValue.split("/");
			                        dateValue = dateValueArray[1] + "/" + dateValueArray[0] + "/" + dateValueArray[2];
			                    }
						
			                    controlId = "<input type='text' SPType='SPFieldValue' class='dateField dialog-input-text' id='" + schema.Id + "' value='" + dateValue + "' FieldIndex='" + i + "'/>";
						
			                    if (schema.DisplayFormat == 1) {
			                        var dateTimeParts = fieldsObject[i].ValueAsHTML.split(" ");
			                        var hours = 0;
			                        var minutes = 0;
			                        if (dateTimeParts.length > 1) {
			                            hours = parseInt(dateTimeParts[1].split(":")[0]);
			                            minutes = parseInt(dateTimeParts[1].split(":")[1]);
						
			                            if (dateTimeParts.length > 2 && dateTimeParts[2].toLowerCase() == "pm" && hours != "12") {
			                                hours = hours + 12;
			                            }
			                        }
			                        controlId += "<select class='SelectHours' id='" + schema.Id + "_hours'  >";
			                        controlId += "<option value='0'>12 AM</option>";
			                        for (var j = 1; j < 24; j++) {
			                            var isSelected = "";
			                            if (hours == j) {
			                                isSelected = "selected='selected'";
			                            }
			                            if (j < 12) {
			                                controlId += "<option value='" + j + "' " + isSelected + " >" + j + " AM</option>";
			                            } else if (j == 12) {
			                                controlId += "<option value='" + j + "' " + isSelected + " >" + j + " PM</option>";
			                            } else {
			                                controlId += "<option value='" + j + "' " + isSelected + " >" + (j - 12) + " PM</option>";
			                            }
			                        }
			                        controlId += "</select>";
						
			                        controlId += "<select class='SelectMinutes' id='" + schema.Id + "_minutes'  >";
			                        for (var j = 0; j < 60; j++) {
			                            var isSelected = "";
			                            if (minutes == j) {
			                                isSelected = "selected='selected'";
			                            }
			                            if (j < 10) {
			                                controlId += "<option value='" + j + "' " + isSelected + " >0" + j + "</option>";
			                            } else {
			                                controlId += "<option value='" + j + "' " + isSelected + " >" + j + "</option>";
			                            }
			                        }
			                        controlId += "</select>";
			                    }
						
			                    // html += "<td>" + input + "<span>" + description + "</span></td>";
			                    break;
						
			                case "hijridate":
			               	 
			               	 
			                 controlId = "<input class='dialog-input-text hijriDateField' type='text' SPType='SPFieldValue' id='" + schema.Id + "' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'";
			// 	                                     controlId = "<input type='text' id='toHijri' class='dialog-input-text hijriDateField' ";
			                    if (fieldsObject[i].ValueAsHTML.toLowerCase() == "yes") {
			                        controlId += " checked ";
			                    }
			                    controlId += "/>";
			        			
			                    break;
			                    
			                    
			                case "boolean":
			                    var choiceValue = false;
						
			                    if (fieldsObject[i].ValueAsHTML.toLowerCase() == "yes") {
			                        choiceValue = true;
			                    }
			                    controlId = "<input type='checkbox' SPType='SPFieldValue' id='" + schema.Id + "' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'";
			                    if (fieldsObject[i].ValueAsHTML.toLowerCase() == "yes") {
			                        controlId += " checked ";
			                    }
			                    controlId += "/>";
			                    // html += "<td>" + input + "<span>" + description + "</span></td>";
			                    break;
						
			                case "choice":
			                    if (typeof (schema.FormatType) != "undefined" && schema.FormatType == 1) {
			                        var choices = schema.MultiChoices;
			                        controlId = "<table SPType='SPFieldValue' type='radioButton'  FieldIndex='" + i + "' id='" + schema.Id + "' cellspacing='1' cellpadding='0'><tr>";
			                        for (var l = 0; l < choices.length; l++) {
			                            controlId += "</tr><td><span><input name='" + schema.Id + "' id='" + schema.Id + "_$RadioButtonChoiceField" + l + "' type='radio' value='" + choices[l] + "'";
			                            if (fieldsObject[i].ValueAsHTML == choices[l]) {
			                                controlId += " checked ";
			                            }
			                            controlId += "><label for='" + schema.Id + "_$RadioButtonChoiceField" + l + "'>" + choices[l] + "</label></span></td>";;
			                        }
			                        controlId += "</tbody></table> <span id='" + schema.Id + "_notif'></span>";
						
			                        //html += "<td>" + table + "<span>" + description + "</span></td>";
			                    }
			                    else {
			                        controlId = "<select class='dialog-input-text' id='" + schema.Id + "' SPType='SPFieldValue' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'>";
			                        for (var j = 0; j < schema.Choices.length; j++) {
			                            if (schema.Choices[j] == fieldsObject[i].ValueAsHTML) {
			                                controlId += "<option value='" + schema.Choices[j] + "' selected='selected'>" + schema.Choices[j] + "</option>";
			                            }
			                            else {
			                                controlId += "<option value='" + schema.Choices[j] + "'>" + schema.Choices[j] + "</option>";
			                            }
			                        }
			                        controlId += "</select>";
			                        //html += "<td>" + select + "<span>" + description + "</span></td>";
			                    }
			                    break;
						
			                case "user":
			                    controlId = "<div class='userField' id='" + schema.Id + "' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'></div> <span id='" + schema.Id + "_notif' ></span>";
						
			                    //html += "<td>" + div + "<span>" + description + "</span></td>";
			                    break;
						
			                case "note":
			                    controlId = "<textarea class='dialog-input-text'  SPType='SPFieldValue' rows='" + schema.NumberOfLines + "' id='" + schema.Id + "'  FieldIndex='" + i + "'>" + fieldsObject[i].ValueAsHTML + "</textarea>";
			                    html += "<td>" + textarea + "<span>" + description + "</span></td>";
			                    break;
						
			                case "multichoice":
			                    var choices = schema.MultiChoices;
			                    controlId = "<table id='" + schema.Id + "'  SPType='SPFieldValue' type='checkboxes'  FieldIndex='" + i + "' cellspacing='1' cellpadding='0'>";
			                    for (var m = 0; m < choices.length; m++) {
			                        controlId += "<tr><td><span><input name='" + schema.Id + "' id='" + schema.Id + "_MultiChoiceOption_" + m + "' type='checkbox'";
			                        if (fieldsObject[i].ValueAsHTML.indexOf(choices[m]) > -1) {
			                            controlId += " checked ";
			                        }
			                        controlId += "><label>" + choices[m] + "</label></span></td></tr>";
			                    }
			                    controlId += "</table><span id='" + schema.Id + "_notif' ></span>";
						
			                    //html += "<td>" + checkBoxesTable + "<span>" + description + "</span></td>";
			                    break;
						
			                    //case "number":
			                    //    if (schema.ShowAsPercentage) {
			                    //        controlId = "<input type='text' style='width:320px' id='" + schema.Id + "' SPType='SPFieldValue' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'/><span>%</span>";
			                    //    }
			                    //    else {
			                    //        controlId = "<input type='text' id='" + schema.Id + "' SPType='SPFieldValue' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "'/>";
			                    //    }
			                    //    break;
						
			                default:
			                    if (typeof (schema.Name) != "undefined" && schema.Name == "FileLeafRef") {
			                        var inputValue = fieldsObject[i].ValueAsHTML;
			                        var extension = "";
			                        if (isFolderProperties.toLowerCase() != "true" && fieldsObject[i].ValueAsHTML.indexOf(".") > -1) {
			                            inputValue = fieldsObject[i].ValueAsHTML.substring(0, fieldsObject[i].ValueAsHTML.lastIndexOf("."));
			                            extension = fieldsObject[i].ValueAsHTML.substring(fieldsObject[i].ValueAsHTML.lastIndexOf("."));
			                        }
						
			                        controlId = "<span><input class='dialog-input-text' class='TableColumn' type='text' id='" + schema.Id + "' SPType='SPFieldValue' value='" + inputValue + "' FieldIndex='" + i + "'/><span class='TableColumn'>" + extension + "</span></span>";
			                    }
			                    else {
			                        maxlength = 255;
			                        if (typeof (schema.MaxLength) != "undefined" && schema.MaxLength != null && schema.MaxLength != "") {
			                            maxlength = schema.MaxLength;
			                        }
			                        controlId = "<input class='dialog-input-text' type='text' id='" + schema.Id + "' SPType='SPFieldValue' value='" + fieldsObject[i].ValueAsHTML + "' FieldIndex='" + i + "' maxlength='" + schema.MaxLength + "' />";
			                    }
			                    // html += "<td>" + input + "<span>" + description + "</span></td>";
			                    break;
			            }
			        }
						
			        if (controlId != "") {
			            html += "<tr>";
			            if (getQuerystring("multi", "") == "1") {
			                if (schema.Id != contentTypeFieldId) {
			                    html += "<td><input type='checkbox' id='" + schema.Id + "_chkMulti' class='chkMulti' /></td>";
			                } else {
			                    html += "<td></td>";//maybe checkall later
			                }
			                $("#multiEditFiles").show();
			            }
			            html += "<td class='LabelColumn'><div><label>" + schema.Title + (schema.Required ? "<span class='RedStar'>*</span>" : "") + "</label></div></td>";
			            html += "<td class='DescColumn'>" + controlId + "<span class='DescriptionLabel'>" + description + "</span></td>";
			            html += "</tr>";
			        }
			} */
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
			{ //added 1==0
				// var properties = sessionStorage.getItem("VersionProperties");
				var versionProperties = fieldsObject; //JSON.parse(properties);
				for (var j in fieldsObject)
				{
					var fieldValue = "";
					if (typeof (versionProperties[fieldsObject[j].JsonClientFormFieldSchema.Title]) != "undefined")
					{
						fieldValue = versionProperties[fieldsObject[j].JsonClientFormFieldSchema.Title];
					} //itemContentTypeName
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
		if (document.getElementById("contentChanger") != undefined)
		{
			oldContentType = document.getElementById("contentChanger").value;
			ctChange();
		}
		// Hijri Dates initialization
		/* $(".hijriDateField").each(function() {
			<if "${se.language}"=="AR">
			$(this).calendarsPicker($.extend({
				calendar : $.calendars.instance('UmmAlQura', 'ar')
			}, $.calendarsPicker.regionalOptions['ar']));
			<else>
			$(this).calendarsPicker($.extend({
				calendar : $.calendars.instance('UmmAlQura')
			}, $.calendarsPicker.regionalOptions['en-GB']));
			</if>
		}); */
		//~
		$(".userField").each(function ()
		{
			var index = $(this).attr("FieldIndex");
			initializePeoplePicker($(this).attr("id"), $(this).attr("value"), fieldsObject[Number(index)]);
		});
		//$("[SPType='SPFieldValue']").each(function () {
		//    if (typeof ($(this).attr("Type")) != "undefined" && $(this).attr("Type").toLowerCase() == "checkbox") {
		//        var choiceValue = false;
		//        if ($(this).attr("value").toLowerCase() == "yes") {
		//            choiceValue = true;
		//        }
		//        $(this).prop('checked', choiceValue);
		//    }
		//    else {
		//        $(this).val($(this).attr("value"));
		//    }
		//});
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
						return [
							true, "grayHighlight", ''
						];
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
	//if (typeof (window.parent.parent.hideLoading) != "undefined") {
	//    window.parent.parent.hideLoading();
	//} else {
	//    window.parent.hideLoading();
	//}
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
	//window.parent.hideLoading();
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
	//  window.parent.showLoading();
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
	// window.parent.showLoading();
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
	/*  this.SPClientPeoplePicker_InitStandaloneControlWrapper(peoplePickerElementId, null, schema);
	 if (value != "") {
	     var peoplePicker = this.SPClientPeoplePicker.SPClientPeoplePickerDict[peoplePickerElementId + "_TopSpan"];
	     peoplePicker.AddUserKeys(value);
	 } */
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
	//var peoplePicker = this.SPClientPeoplePicker.SPClientPeoplePickerDict[id + '_TopSpan'];
	//return peoplePicker.GetAllUserKeys();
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
	//FormType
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
	//if ((getQuerystring("isPreview", "") == "1") || (getQuerystring("source", "") == "batch")) {
	//    window.parent.parent.showLoading();
	//} else {
	//    window.parent.showLoading();
	//}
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
		//$("#" + itemField.JsonClientFormFieldSchema.Id + "_notif").html("");
		$("#" + itemField.JsonClientFormFieldSchema.Id + "_TopSpan").css("border-color", "");
		if (itemField.JsonClientFormFieldSchema.Required && users == "")
		{
			isValid = false;
			//$("#" + itemField.JsonClientFormFieldSchema.Id + "_TopSpan").html("You can't leave this blank.");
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
		
		var Params = 
		{
			"contentTypeId": itemContentTypeId,
			"folderId": getQuerystring("folderId", ""),
			"itemIds": itemsIds,
			"UploadOn": RecordKey,
			"fromUpload": getQuerystring("fromUpload", ""),
			"isViewProp": getQuerystring("isViewProp", ""),
			"formType": getQuerystring("formType", ""),
			"s_cmd": "save"
		};
		CallWebMethod(j2eServerConnector, Params, function (retVal)
				{
			if (retVal)
				if (retVal.ID == "0" && retVal.nodeName == "exists")
				{
					mainWindow.hideLoading();
					mainWindow.alertMessage(resources_Warning, "${tr.FileExists}", resources_Ok);
					mainWindow.CloseDialog(0);
				}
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
					setTimeout(function ()
					{
						mainWindow.hideLoading();
						parent.hideLoading();
						mainWindow.CloseDialog(0);
						mainWindow.hideLoading();
						parent.hideLoading();
					}, 1000);
					//mainWindow.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
				}
				else
				{
					CloseAndReloadTab();
					mainWindow.hideLoading();
					/* mainWindow.ReBuildGridInActiveTab();
										
					setTimeout(function() {
						mainWindow.CloseDialog(0);
					}, 1000); */
				}
				//mainWindow.alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
			}
		}, function (response)
		{
			mainWindow.hideLoading();
			mainWindow.alertMessage(resources_Warning, retVal.d, resources_Ok);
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
	var tableName = null;
	var tree = null;
	var doublePopup = true;
	if (window.parent.$("#jstree").text() != '')
	{
		tree = window.parent.$("#jstree");
		doublePopup = false;
	}
	else
	{
		tree = window.parent.parent.$("#jstree");
		doublePopup = true;
	}
	tableName = tree.jstree(true).get_node(folderId).original.tableName;
	var url = "apps/dms/templates/DisplayItems.html&folderId=" + folderId + "&UseFM=yes&TableName2=" + tableName;
	var node = tree.jstree(true).get_node(folderId);
	var rootNode = tree.jstree(true).get_path(node, "/");
	url = url + '&l_command=' + node.original.command + '&l_tableparams=' + node.original.tableParams;
	if (!doublePopup)
	{
		window.parent.CreateTab(node.text, folderId, url, undefined, rootNode, node, true);
	}
	else
	{
		window.parent.parent.CreateTab(node.text, folderId, url, undefined, rootNode, node, true);
	}
	setTimeout(function ()
	{
		window.parent.CloseDialog(0);
	}, 1000);
}

function DisplayDocumentImage()
{
	//var iconPath = "../Images/lg_icpng.gif";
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
		//if (!currentNode.state.opened) {
		window.parent.$("#jstree").jstree("open_node", currentNode);
		//}
	}, function (fail) {});
}

function UniqueIdParser(uniqueId)
{
	//EAS Removed this function 
	//because it is not used yet
	//and because the ItemProperties.html will not open when i add &UseFM=yes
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
	//alert("done")
	var name = returnRec.getField('NAME');
	if (getQuerystring("isFolderProperties", false) == "true")
	{
		
		
		var data=
		{
			s_cmd: "renamecontainerandcheckchange",
			newName: name.getRealValue(),
			newRecord: returnRec.key,
			oldName: name.getInitialValue(),
			ContentType: itemContentTypeId,
			/*  document.getElementById("contentChanger").value */
			containerId: getQuerystring("folderId", "")
		};
		CallWebMethod(j2eServerConnector, data, function (responseData)
				{
			window.parent.$("#jstree").jstree("refresh");
		}, function (errMsg)
		{
			
			 alertMessage(resources_Warning, response.responseText, resources_Ok);
				
		});
			
	}
	RecordKey = returnRec.key;
	//document.getElementById("ct-Container").src = "http://localhost:8080/es/ShowPage?UseFM=yes&Template=REcords/frmIdents&DBName=dPortal&TableName=TEST";
}
var errorDialoge = function (returnRec)
{
	alert("error")
		//document.getElementById("ct-Container").src = "http://localhost:8080/es/ShowPage?UseFM=yes&Template=REcords/frmIdents&DBName=dPortal&TableName=TEST";
}

function ctChange(ctC)
{
	var ct;
	if (ctC) ct = ctC;
	else ct = document.getElementById("contentChanger").value;
	if (getQuerystring("isFolderProperties", false) == "true" && ctC)
	{
		for (var i = 0; i < folderContentTypes.length; i++)
		{
			if (folderContentTypes[i].dKey === ctC) folderContentTypes[i].isCurr = "yes";
			else folderContentTypes[i].isCurr = "no";
		}
	}
	var thurl = "";
	var oldName = "";
	if (getQuerystring("formType", "") === "insert") thurl = "GetDMSRecords?UseFM=yes&Template=" + currentContentTypesInsert[ct];
	else if ((getQuerystring("formType", "") === "update"))
		if (oldContentType !== ct) thurl = "GetDMSRecords?UseFM=yes&Template=" + currentContentTypesInsert[ct];
		else thurl = "GetDMSRecords?UseFM=yes&Template=" + currentContentTypesUpdate[ct];
	if (getQuerystring("formType", "") === "update" && getQuerystring("isFolderProperties", false) != "true") thurl += "&Code=" + getQuerystring("itemId", "").split("%%")[1];
	if (document.getElementById("ct-Container").contentWindow.RECORD)
	{
		var rec = document.getElementById("ct-Container").contentWindow.RECORD;
		oldFolderName = rec.getField('NAME').getRealValue();
		document.getElementById("ct-Container").src = thurl + "&oldName=" + oldFolderName;
	}
	else
	{
		document.getElementById("ct-Container").src = thurl;
	}
}

function replaceName()
{
	if (oldFolderName != "")
	{
		var rec = document.getElementById("ct-Container").contentWindow.RECORD;
		rec.getField('NAME').setRealValue(oldFolderName);
	}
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
		window.parent.alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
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
