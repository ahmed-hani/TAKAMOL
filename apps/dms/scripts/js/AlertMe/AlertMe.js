$(document)
		.ready(
				function() {
					$("#AlertOnTextBox").val(
							getQuerystring("type", "") + " [ "
									+ unescape(getQuerystring("nodeName", ""))
									+ " ] ");
					if (getQuerystring("type", "") == "Folder"
							|| getQuerystring("type", "") == "Document") {
						$("#SendMeAnAlertWhenFieldset").css("display", "none");
					}
					$("#SaveButton").click(function() {
						// window.parent.showLoading();
						Save_Click();
					});
					if (getQuerystring("itemsIds", "") != "") {
						$("#FrequencyComboBox").scombobox();
					} else {
						$("#FrequencyComboBox").scombobox({
							beforeOpen : function() {
								ScomboboxRelativeToParent(this);
							}
						});
					}
				});

function CancelDialog() {
	window.parent.CloseDialog(0);
}

function Save_Click() {
	var name = $("#AlertNameTextBox").val();
	var frequency = $("#FrequencyComboBox").find(":selected").val();
	var eventType = $("input[name='EventsRadios']:checked").val();
	var changeType = $("input[name='AlertMeWhen']:checked").val();
	if (name.trim() != "") {
		var url = "DMSC?s_cmd=folder_alertme";
		var data = {
			itemIds : getQuerystring("itemsIds"),
			nodeType : getQuerystring("type", ""),
			folderId : getQuerystring("folderId"),
			name : name,
			eventType : eventType,
			changeType : changeType,
			frequency : frequency
		};
		CallWebMethod(url, data, function(retVal) {
			if (retVal.d == "1") {
				window.parent.CloseDialog(0);
			} else {
				if (retVal.d.indexOf("</error>") > -1) {
					window.parent.alertMessage(resources_Warning, retVal.d
							.split("</error>")[0], resources_Ok);
				} else {
					window.parent.alertMessage(resources_Warning,
							resources_AlertFailed, resources_Ok);
				}
			}
		},
				function(response) {

					alertMessage(resources_Warning, response.responseText,
							resources_Ok);
				});
	} else {
		window.parent.alertMessage(resources_Warning,
				resources_PleaseFillRequired, resources_Ok);
	}
}
