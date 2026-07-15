var Store = [];
var SelectedIndex;
var CurrentPage = 1;

$(document).ready(function () {
    BuildGrid();
    $('#PageNumber').change(function () {
        BuildGrid();
    });
    //BuildMainMenu();
    Search();
    setTimeout(function () {
        var winHeight = screen.height;
        $('.datagrid').css('height', (winHeight * 45 / 100) + "px");
    }, 200);

    if (GetQueryString('NodeId', "") == "58") {//Completed
        $("#CompleteLi").hide();
        $("#PostPoneLi").hide();
        $("#CancelLi").hide();
    } else if (GetQueryString('NodeId', "") == "59") {//Postponed
        $("#PostPoneLi").hide();
    }
});

function RebuildGrid() {
    var table = $('#MailDataTable').DataTable();
    if ($('#MailDataTable tbody tr').length > 0) {
        table.destroy();
        $('#MailDataTable').empty();
    }
    BuildGrid();
    //table.columns.adjust().draw();
}

function BuildGrid() {

    Store = [];
    var delegationId = 0;
    var recordCount = $('#PageNumber').val();
    if ($('#DelegatedUserGtIdHidden').val() != '') {
        delegationId = $('#DelegatedUserGtIdHidden').val();
    }
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.nodeId = GetQueryString('NodeId');
    params.recordNumber = '0';
    params.pageSize = '500';
    params.delegationGctId = delegationId;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'FollowupList',//document.getElementById("ActionsUrlHidden").value + methodName + '&nodeId=' + document.getElementById("NodeIdHidden").value + '&recordNumber=0&pageSize=' + records
        type: "POST",
        data: postedData,
        processData: true,
    }).then(function (result) {
        var data = result.FollowupListResult;
        var columns = GetColumns();
        IsFollowup = true;
        BuildDataGrid(columns, data, "MailDataTable");
        ReDrawGridColumns();


    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function GetColumns() { // this function is temporary until we retrieve the columns from the view
    var columns = [];
    columns.push({
        "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });
    columns.push({
        "title": '',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });



    columns.push({
        "title": 'Id',
        "data": 'Id',
        "type": "text",
        "searchable": false,
        "visible": false
    });

    columns.push({
        "title": resources_Reference,
        "data": 'DocumentReference',
        "searchable": true,
        "type": "text",
        "visible": true

    });

    columns.push({
        "title": resources_Subject,
        "data": 'Subject',
        "type": "text",
        "searchable": true,
        "visible": true
    });

    columns.push({
        "title": resources_StartDate,
        "data": 'StartDate',
        "type": "date",
        "searchable": true,
        "visible": true
    });

    columns.push({
        "title": resources_EndDate,
        "data": 'EndDate',
        "searchable": true,
        "type": "date",
        "visible": true
    });

    columns.push({
        "title": resources_Instructions,
        "data": 'Instruction',
        "searchable": true,
        "type": "text",
        "visible": true
    });

    columns.push({
        "title": resources_CompletionDate,
        "data": 'CompletionDate',
        "searchable": true,
        "type": "date",
        "visible": true
    });

    //columns.push({
    //    "title": resources_Status,
    //    "data": 'Status',
    //    "searchable": true,
    //    "type": "text",
    //    "visible": true
    //});

    
    columns.push({
        "title": resources_Priority,
        "data": 'PriorityText',
        "searchable": true,
        "type": "text",
        "visible": true

    });
    columns.push({
        "title": resources_Privacy,
        "data": 'PrivacyText',
        "searchable": true,
        "type": "text",
        "visible": true

    });
    return columns;
}

function OpenFollowup() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        Open(selectedRow[0]);
    }
}

function Open(data) {
    var url = showPage + 'Templates/FollowupForm.html&UseFM=yes&FollowupId=' + data.Id + '&ViewMode=' + GetQueryString('ForceViewMode')+ '&transferId=' + data.TransferId;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_FollowUp, false, false);
}



function Complete() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        window.parent.ShowConfirmation(resources_Confirm, resources_CompleteFollowUpConfirmation, function () { CompleteConfirmation(selectedRow[0].Id); }, null, true);
    } else {
        Alert(resources_SelectOnlyOneRow);
    }
}

function CompleteConfirmation(followupId) {
    window.parent.ShowMask();
    var delegationId = 0;
    if ($('#DelegatedUserGtIdHidden').val() != '') {
        delegationId = $('#DelegatedUserGtIdHidden').val();
    }
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    params.delegationGctId = delegationId;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
    	 url: document.getElementById("ActionsUrlHidden").value + 'Complete',
         type: "POST",
         data: postedData,
         processData: true,
    }).then(function (result) {
        window.parent.HideMask();
        if (result.CompleteResult == true) {
            window.parent.RefreshTree();
            window.parent.ReBuildGridInActiveTab();
        } else {
            Alert(resources_CallFailed);
        }
    }).fail(function (xhr) {
        HideMask();
        Alert(resources_CallFailed);
    });
}

function Cancel() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        window.parent.ShowConfirmation(resources_Confirm, resources_CancelFollowUpConfirmation, function () { CancelConfirmation(selectedRow[0].Id); }, null, true);
    } else {
        Alert(resources_SelectOnlyOneRow);
    }

}

function CancelConfirmation(followupId) {
    window.parent.ShowMask();
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
    	url: document.getElementById("ActionsUrlHidden").value + 'Cancel',
        type: "POST",
        data: postedData,
        processData: true,
    }).then(function (result) {
        window.parent.HideMask();
        if (result.CancelResult == true) {
            window.parent.RefreshTree();
            window.parent.ReBuildGridInActiveTab();
        } else {
            Alert(resources_CallFailed);
        }
    }).fail(function (xhr) {
        HideMask();
        Alert(resources_CallFailed);
    });
}


function PostPone() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var startDate = new Date(selectedRow[0].StartDate.replace(/-/g, "/"));
        var endDate = new Date(selectedRow[0].EndDate.replace(/-/g, "/"));
        sessionStorage.setItem("startDate", startDate.getDate() + "/" + (startDate.getMonth() + 1) + "/" + startDate.getFullYear());
        sessionStorage.setItem("endDate", endDate.getDate() + "/" + (endDate.getMonth() + 1) + "/" + endDate.getFullYear());
        var url = showPage + 'Templates/PostPone.html&UseFM=yes&FollowupId=' + selectedRow[0].Id;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 400, 400, resources_PostPone, false, false);
    } else {
        Alert(resources_SelectOnlyOneRow);
    }

}

var filterText = "";

function Search() {
    $('#searchfield').on('keyup', function () {
        if ($("#MailDataTable tbody tr").length > 0) {
            filterText = this.value;
            $("#MailDataTable").DataTable().draw();
        }
    });
}

$.fn.dataTable.ext.search.push(
    function (settings, data, dataIndex) {
        var isValidFilter = false;
        if (filterText != '') {
            isValidFilter = false;
            for (var i = 0; i < generalSearchIndexes.length; i++) {
                if (data[generalSearchIndexes[i]].toLowerCase().indexOf(filterText.toLowerCase()) > -1) {
                    isValidFilter = true;
                }
            }
        } else {
            isValidFilter = true;
        }

        return isValidFilter;
    }
);