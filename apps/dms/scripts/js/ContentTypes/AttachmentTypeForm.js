$(document).ready(function () {
	attachmentTypeChange();

	if ("${se.language1}" == 'AR') {
		$('#tableName').select2({
			dir : "rtl"
		});
		$('#profileSelect').select2({
			dir : "rtl"
		});
	}
});

function attachmentTypeChange()
{
	var ctt = getQuerystring('attachmentType');
	
	if(ctt != "new")
	{	
		var data = 
	    {
			attachmentTypeId : ctt,
			s_cmd : 'getAttachmentTypeInfo'
		}
		CallWebMethod("DMSC", data, function(retVal) {			
			$("#TypeEN").val(retVal.TYPE_EN);
			$("#TypeAR").val(retVal.TYPE_AR);
			$("#description").val(retVal.DESCRIPTION);			
		}, function(response) {
			alertMessage(resources_Warning, response.responseText, resources_Ok);
		});	
	}
	else
	{
		$("#TypeEN").val("");
		$("#TypeAR").val("");
		$("#description").val("");
	}
}

function saveAttachmentType() {

	var data = {
		attachmentTypeId : getQuerystring('attachmentType'),
		TypeEN : $("#TypeEN").val(),
		TypeAR : $("#TypeAR").val(),
		Description : $("#description").val(),		
		s_cmd : 'savemodifyAttachmentType'
	}

	CallWebMethod("DMSC", data, function(retVal) {
		window.parent.CloseDialog(0);
		parent.$("#AttachmentTypesGrid")[0].contentWindow.Reload();
	}, function(response) {
		parent.$("#AttachmentTypesGrid")[0].contentWindow.Reload();
		alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}

function CancelDialog() {
	window.parent.CloseDialog(0);
}

function updateQueryStringParameter(uri, key, value) {
	  var re = new RegExp("([?&])" + key + "=.*?(&|$)", "i");
	  var separator = uri.indexOf('?') !== -1 ? "&" : "?";
	  if (uri.match(re)) {
	    return uri.replace(re, '$1' + key + "=" + value + '$2');
	  }
	  else {
	    return uri + separator + key + "=" + value;
	  }
	}
