$(document).ready(function () {
    InitializeDatePicker("islamic", calendarLanguage, 1);
});

function SetDueDate()
{
	debugger;
	var dueDate = $("#DateField").val();
	var gregorianDate  = '';
	if(dueDate)
	{
       gregorianDate = convertDates("islamic", 'gregorian', dueDate.split("/")[2], dueDate.split("/")[1], dueDate.split("/")[0]);
	 }

		var Final = GetQueryString('Final');
		var method = "";
		if(Final == 'false'){
		method = "SetFollowupDueDate";
		}else{
		method = "setfollowupfinaldate";
		}
	 
		var params = {};
        params.transferId = GetQueryString('TransferId');
        params.dueDate = dueDate;
        params.gregorianDate = gregorianDate;
        var postedData = JSON.stringify(params);
        postedData = JSON.parse(postedData);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + method,
            type: "POST",
            data: postedData,
            processData: true,
        }).then(function (result) {
            HideMask();
            if (result.FollowupDueDateResult == true) {
            	window.parent.parent.RefreshTree();
                window.parent.parent.CloseDialog();
            } else {
                Alert(resources_CallFailed);
            }
        }).fail(function (xhr) {
            HideMask();
            Alert(resources_CallFailed);
        });
	
}

 

function PostPone() {
    if ($("#FromDateField").val() != '' && $("#ToDateField").val() != '') {
        ShowMask();
        var splitedFromDate = $('#FromDateField').val().split("/");
        var fromDate = new Date(splitedFromDate[2], splitedFromDate[1] - 1, splitedFromDate[0], 0, 0, 0, 0);

        var splitedToDate = $('#ToDateField').val().split("/");
        var toDate = new Date(splitedToDate[2], splitedToDate[1] - 1, splitedToDate[0], 0, 0, 0, 0);

        var parentSplitedFromDate = startDateG.split("/");
        var parentFromDate = new Date(parentSplitedFromDate[2], parentSplitedFromDate[1] - 1, parentSplitedFromDate[0], 0, 0, 0, 0);

        var parentSplitedToDate = endDateG.split("/");
        var parentToDate = new Date(parentSplitedToDate[2], parentSplitedToDate[1] - 1, parentSplitedToDate[0], 0, 0, 0, 0);

        if (fromDate >= toDate) {
            Alert(resources_followUpDates);
            return false;
        }
        if (fromDate.getTime() == parentFromDate.getTime() || toDate.getTime() == parentToDate.getTime()) {
            Alert(resources_sameDates);
            return false;
        }
        var params = {};
        var gregorianStartDate = convertDates(calendarType, 'gregorian', $("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1], $("#FromDateField").val().split("/")[0]);
        var gregorianEndDate = convertDates(calendarType, 'gregorian', $("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1], $("#ToDateField").val().split("/")[0]);
        var startDate = new Date(gregorianStartDate.split("/")[2], gregorianStartDate.split("/")[1] - 1, gregorianStartDate.split("/")[0]);
        var endDate = new Date(gregorianEndDate.split("/")[2], gregorianEndDate.split("/")[1] - 1, gregorianEndDate.split("/")[0]);

        params.token = document.getElementById("TokenHidden").value;
        params.followupId = GetQueryString('FollowupId');
        params.startDate = new Date(startDate.setDate(startDate.getDate() )).toMSJSON();
        params.endDate = new Date(endDate.setDate(endDate.getDate() )).toMSJSON();
        var postedData = JSON.stringify(params);
        postedData = JSON.parse(postedData);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'PostPone',
            type: "POST",
            data: postedData,
            processData: true,
        }).then(function (result) {
            HideMask();
            if (result.PostPoneResult == true) {
                if (GetQueryString('FromDashBoard') == 'true') {
                    window.parent.RefreshTree();
                    window.parent.CloseDialog();
                } else {
                    window.parent.parent.RefreshTree();
                    window.parent.parent.CloseDialog();
                }
            } else {
                Alert(resources_CallFailed);
            }
        }).fail(function (xhr) {
            HideMask();
            Alert(resources_CallFailed);
        });
    } else {
        Alert(resources_FillMandatoryFields);
    }
}
