var allRules = [];
var allFields;
var isListShown = false;
var folderPathControl;
var objectPathControl;


$(document).ready(function () {
	
	
	contentTypeChange();
	

	if ("${se.language1}" == 'AR') {
		$('#tableName').select2({
			dir : "rtl"
		});
		$('#profileSelect').select2({
			dir : "rtl"
		});

	}
	
	

});

function contentTypeChange()
{

	/*var ctTypeSelect = document.getElementById("contentTypes");
	var ctt = ctTypeSelect.options[ctTypeSelect.selectedIndex].value;*/
	
	var ctt = getQuerystring('contentType');
	
	if(ctt != "new")
	{	
		var data = 
	    {
			contentTypeId : ctt,
			s_cmd : 'getContentTypeInfo'
		}
		CallWebMethod("DMSC", data, function(retVal) {			
			$("#cttName").val(retVal.ct_info.CT_NAME);
			$("#cttLabel").val(retVal.ct_info.CT_DESCRIPTION);
			$("#tableName").select2().val(retVal.ct_info.TABLE_ID).trigger('change');			
			$("#profileSelect").select2().val(retVal.ct_info.HDSPROFILE).trigger('change');
			if(retVal.ct_info.ATTACHMENT_MANDATORY.toLowerCase() == 'true')
			{
				$("#ATTACHMENT_MANDATORY").attr('checked', true);
			}
					
		}, function(response) {
			
			alertMessage(resources_Warning, response.responseText, resources_Ok);
		});	
	}
	else
	{
		$("#cttName").val("");
		$("#cttLabel").val("");
		$("#tableName").select2().val("").trigger('change');
		$("#profileSelect").select2().val("").trigger('change');
	}
}

function changeType(obj){
	
	var url = window.location.href ;
	var ctTypeSelect = document.getElementById("cttType");
	var cttTypE = ctTypeSelect.options[ctTypeSelect.selectedIndex].value;
	window.location.href = updateQueryStringParameter(url,"type",cttTypE);
}

function saveContentType() {

	var data = {
//		contentTypeId : $('#contentTypes').val(),
		contentTypeId : getQuerystring('contentType'),
		cttypeName : $("#cttName").val(),
		cttypeLabel : $("#cttLabel").val(),
		type : getQuerystring('type'),		
		tableId : $("#tableName").select2().val(),
		profileCode : $("#profileSelect").select2().val(),
		ATTACHMENT_MANDATORY : $("#ATTACHMENT_MANDATORY").is(':checked'),
		s_cmd : 'savemodifyContentType'
	}

	CallWebMethod("DMSC", data, function(retVal) {
		window.parent.CloseDialog(0);
		parent.$("#ContentTypesGrid")[0].contentWindow.Reload();
	}, function(response) {
		parent.$("#ContentTypesGrid")[0].contentWindow.Reload();
		alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}

function openTreeSlide() {
	if (!isListShown) {
		$("#jsChooseContainer").slideDown("medium");

		isListShown = true;
	} else {
		$("#jsChooseContainer").slideUp("medium");

		isListShown = false;
	}
}



function checkChange() {
	if ($("#isRelative").is(':checked')) {
		$("#desttree").hide();
		$("#destNode").hide();
		$("#desticon").hide();
	} else {
		$("#desttree").show();
		$("#destNode").show();
		$("#desticon").show();
	}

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
