var allRules = [];
var allFields;
var isListShown = false;
var folderPathControl;
var objectPathControl;


$(document).ready(function () {
	

	

});



function openTreeSlide() {
	if (!isListShown) {
		$("#jsChooseContainer").slideDown("medium");

		isListShown = true;
	} else {
		$("#jsChooseContainer").slideUp("medium");

		isListShown = false;
	}
}


function addPermission()
{
	document.getElementById('permInsert').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
}

function saveSuccessFunction()
{
	window.parent.CloseDialog(0);
}


function saveFailFunction()
{
	window.parent.alertMessage(resources_Warning,
			"ERROR", resources_Ok);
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
