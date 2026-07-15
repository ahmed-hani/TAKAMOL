var itemsName = "Attachments";
$(document).ready(function ()
{
	$(".editor").jqte();
	$("#txtAttachment").prop("readonly", true);
	var emails = "[]";
	var emailsPicked = JSON.parse(emails);
	$(".autocompleteEmails").autocomplete(
	{
		source: function (request, response)
		{
			var emailsRequested = [];
			var textSearched = request.term.split(";");
			$.each(emailsPicked, function (index, value)
			{
				if (value.Email.toLowerCase().indexOf(textSearched[textSearched.length - 1].toLowerCase().trim()) > -1)
				{
					var y = jQuery.grep(textSearched, function (email)
					{
						return email.toLowerCase().trim() == value.Email.toLowerCase();
					});
					if (y.length == 0)
					{
						emailsRequested.push(value);
					}
				}
			});
			response($.map(emailsRequested, function (item)
			{
				return {
					label: item.Email,
					val: item.Email
				}
			}))
		},
		select: function (e, i)
		{
			var text = this.value.split(/;\s*/);
			text.pop();
			text.push(i.item.value);
			text.push("");
			this.value = text.join("; ");
			var value = $("#hftoId").val().split(/;\s*/);
			value.pop();
			value.push(i.item.val);
			value.push("");
			$("#hftoId")[0].value = value.join("; ");
			return false;
		},
		minLength: 1
	});
	$("#txtTo").focus();
	 if ( getQuerystring("fromFolder","")=="true" ||	itemsName == "") {
		
	    $("[id$=itemType]").attr("disabled", "disabled");
	    $("#itemType").val(2);
	    ChangeFileType($("[id$=itemType]"));
	    itemIds = [];
	} 
	// if (getQuerystring("itemIds", "").indexOf("%%") == -1)
  if(getQuerystring("itemIds", "")== 'undefined'|| getQuerystring("itemIds", "")=="" || getQuerystring("itemIds", "").length < 0)
	{
		$("[id$=itemType]").attr("disabled", "disabled");
		$("#itemType").val(2);
		ChangeFileType($("[id$=itemType]"));
	}
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();
});

function OpenEmailPicker(type)
{
	var url = "SendByEmail/EmailPicker.html?type=" + type;
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, "350", "300", resources_SendByEmail, false);
}
var usersSelected;

function fillSelectedUsers(users, type)
{
	if (type == "to")
	{
		var old = $("#txtTo").val();
		if (old.trim() != "")
		{
			var olds = old.split(";");
			for (var i = olds.length - 1; i >= 0; i--)
			{
				if (users.indexOf(olds[i]) < 0)
				{
					users = olds[i] + ";" + users;
				}
			}
		}
		$("#txtTo").val(users);
	}
	else if (type == "cc")
	{
		var old = $("#txtCc").val();
		if (old.trim() != "")
		{
			var olds = old.split(";");
			for (var i = olds.length - 1; i >= 0; i--)
			{
				if (users.indexOf(olds[i]) < 0)
				{
					users = olds[i] + ";" + users;
				}
			}
		}
		$("#txtCc").val(users);
	}
	else if (type == "bcc")
	{
		var old = $("#txtBcc").val();
		if (old.trim() != "")
		{
			var olds = old.split(";");
			for (var i = olds.length - 1; i >= 0; i--)
			{
				if (users.indexOf(olds[i]) < 0)
				{
					users = olds[i] + ";" + users;
				}
			}
		}
		$("#txtBcc").val(users);
	}
}

function SendByEmail()
{
	if (validateToEmails() && validateSubject())
	{
		var withAttach = false;
		var zippedAttach = false;
		if ($("#itemType").val() == "1")
		{
			withAttach = true;
		}
		if ($("#itemType").val() == "3")
		{
			zippedAttach = true;
		}
		if (!ValidateEmailFormat())
		{
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_InvalidEmail, resources_Ok);
			return false;
		}
		$("#itemType").css("border-color", "");
		if ($("#itemType").val() == "Selecttype")
		{
			$("#itemType").css("border-color", "red");
			GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
			return false;
		}
		//var url = "SendByEmail.html/SendEmail";
		var url = j2eServerConnector;
		//var data = JSON.stringify({
		var data = {
			itemIds: getQuerystring("itemIds", ""),
			to: $("#txtTo").val(),
			cc: $("#txtCc").val(),
			bcc: $("#txtBcc").val(),
			subject: $("#txtSubject").val(),
			body: $("#contentEmail").val(),
			folderId: getQuerystring("folderId", ""),
			itemType: $("#itemType").val(),
			withAttachments: withAttach,
			zippedAttachments: zippedAttach,
			"s_cmd": "sendmail"
		};
		GetMainParentWindow(window).showLoading();
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "1")
			{
				GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
			}
			else if (retVal.d == "0")
			{
				GetMainParentWindow(window).alertMessage(resources_Finish, resources_EmailSentWithIssue, resources_Ok);
			}
			else if (retVal.d == "SmtpException")
			{
				GetMainParentWindow(window).alertMessage(resources_Warning, resources_SendingFailed, resources_Ok);
			}
			else
			{
				GetMainParentWindow(window).alertMessage(resources_Warning, resources_OperationFailed, resources_Ok);
			}
			GetMainParentWindow(window).hideLoading();
			GetMainParentWindow(window).CloseDialog(0);
		}, function (fail)
		{
			
			GetMainParentWindow(window).hideLoading();
			GetMainParentWindow(window).alertMessage(resources_Warning, fail.responseText, resources_Ok);
			
		});
	}
}

function ValidateEmailFormat()
{
	var toEmails = $("#txtTo").val();
	var ccEmails = $("#txtCc").val();
	var bccEmails = $("#txtBcc").val();
	$("#txtTo").css("border-color", "");
	$("#txtCc").css("border-color", "");
	$("#txtBcc").css("border-color", "");
	var splitedTo = toEmails.split(";");
	var IsValid = true;
	if (toEmails.trim() != "")
	{
		$.each(splitedTo, function (index, value)
		{
			if (!isValidEmailAddress(value.trim()) && value.trim() != "")
			{
				$("#txtTo").css("border-color", "red");
				IsValid = false;
			}
		});
	}
	if (ccEmails.trim() != "")
	{
		var splitedcc = ccEmails.split(";");
		$.each(splitedcc, function (index, value)
		{
			if (!isValidEmailAddress(value.trim()) && value.trim() != "")
			{
				$("#txtCc").css("border-color", "red");
				IsValid = false;
			}
		});
	}
	if (bccEmails.trim() != "")
	{
		var splitedbcc = bccEmails.split(";");
		$.each(splitedbcc, function (index, value)
		{
			if (!isValidEmailAddress(value.trim()) && value.trim() != "")
			{
				$("#txtBcc").css("border-color", "red");
				IsValid = false;
			}
		});
	}
	return IsValid;
}

function Cancel()
{
	GetMainParentWindow(window).CloseDialog(0);
}

function validateToEmails()
{
	$("#txtTo").css("border-color", "");
	if ($("#txtTo").val().trim() != "")
	{
		return true;
	}
	$("#txtTo").css("border-color", "red");
	GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
	return false;
}

function validateSubject()
{
	$("#txtSubject").css("border-color", "");
	if ($("#txtSubject").val().trim() != "")
	{
		return true;
	}
	$("#txtSubject").css("border-color", "red");
	GetMainParentWindow(window).alertMessage(resources_Warning, resources_PleaseFillRequired, resources_Ok);
	return false;
}

function ChangeFileType(obj)
{
	if ($(obj).val() == "Selecttype")
	{
		$("#txtAttachment").val('');
		$(".AttachmentRow").hide();
	}
	else if ($(obj).val() == "1" || $(obj).val() == "3")
	{ //attachment 
		debugger;
		$("#contentEmail").jqteVal("");
		if (typeof (foldersUrl) != "undefined")
		{
			$("#contentEmail").jqteVal(foldersUrl);
		}
		var data = {
			"s_cmd": "getattachmentnames",
			"folderId": getQuerystring("folderId", ""),
			"itemIds": getQuerystring("itemIds", "")
		};
		CallWebMethod(j2eServerConnector, data, function (response)
		{
			if (response.atachments)
			{
				$(".AttachmentRow").show();
				$("#txtAttachment").html("");
				for (var int = 0; int < response.atachments.length; int++)
				{
					$("#txtAttachment").append(response.atachments[int] + "</br>");
				}
			}
			else
			{
				alert("error")
			}
		}, function (fail) {
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);
				
		});
	}
	else if ($(obj).val() == "2")
	{ //link
		var data = {
			"s_cmd": "getPageUrl",
			"folderId": getQuerystring("folderId", ""),
			"itemIds": getQuerystring("itemIds", ""),
			"fileRefs": getQuerystring("fileRefs", "")
		};
		CallWebMethod(j2eServerConnector, data, function (response)
		{
			if (response.d != "error")
			{
				var itemsUrs;
				if (response.d == "attachments") itemsUrl = response.url;
				else itemsUrl = response.d; //JSON.parse(permissionsList);
				$("#txtAttachment").val('');
				$("#contentEmail").jqteVal(itemsUrl);
				$(".AttachmentRow").hide();
				$("#txtAttachment").val('');
			}
			else
			{
				alert("error")
			}
		}, function (fail) {
			
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);
	
		});
	}
}
