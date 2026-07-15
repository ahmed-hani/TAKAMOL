$(document).ready(function () {
    $("#DisplaySearchResult").hide();
    FillCombos();
    setTimeout(function () { $("#ReferenceInput").focus(); }, 300);
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
        }
    });
    CallWebMethod(document.getElementById("ActionsUrlHidden").value + 'GetOwnersData', JSON.stringify({ token: document.getElementById("TokenHidden").value }),
        function (data) {
            FillOwnerNameInput(data.GetOwnersDataResult.CurrentStructureContacts);
            HideMask();
        },
        function (xhr) {
            Alert(resources_CallFailed);
        });
    InitializeDatePicker(calendarType, calendarLanguage);
});

function FillOwnerNameInput(result) {
    var dataSetSendingEntity = [];
    dataSetSendingEntity.push({ id: '0', text: " ", selected: true });
    for (var i = 0; i < result.length ; i++) {
        if (result[i].ForGrouping != true && result[i].IsCustomStructure != true) {
            var isValid = true;
            if (result[i].ParentId != null) {
                var parentIsForGrouping = $.grep(result, function (e) { return (e.Id == result[i].ParentId && !e.ForGrouping); });
                if (parentIsForGrouping.length == 0) {
                    isValid = false;
                }
            }
            if (isValid) {
                var name = result[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    name = result[i].FullNameAr;
                }
                var obj = { text: name, id: name };
                dataSetSendingEntity.push(obj);
            }
        }
    }
    dataSetSendingEntity.sort(function (a, b) {
        return ((a.text).trim()).localeCompare((b.text).trim());
    });
    $('#OwnerNameInput').select2({
        data: dataSetSendingEntity
    });
}

function FillCombos() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties'
    }).then(function (data) {
        var priorities = [];
        priorities.push({ id: '0', text: " ", selected: true });
        for (var iPriority = 0; iPriority < data.length; iPriority++) {
            var priority = data[iPriority].Text;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                priority = data[iPriority].TextAr;
            }
            priorities.push({ id: data[iPriority].Value, text: priority });
        };
        $('#PriorityInput').select2({
            data: priorities
        });
    });

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetFollowupStatus'
    }).then(function (data) {
        var statuses = [];
        statuses.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < data.length; i++) {
            var status = data[i].Text;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                status = data[i].TextAr;
            }
            statuses.push({ id: data[i].Value, text: status });
        };
        //statuses.push({ id: 'delayed', text: resources_Delayed, selected: true });
        $('#StatusInput').select2({
            data: statuses
        });
    });
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $('#tb_Actions').css('display', 'block');
        $('#FullSearchPage').css('height', 'calc(100% - 42px)');
        $("#ResultsIcon").addClass("icon-maximizeSearch");
        $("#ResultsIcon").removeClass("icon-minimizeSearch");
        $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
        $("#div_TabsIframes").slideDown("medium", function () {
            ToggleSearchResultsBlock();
        });
    } else {
        $('#tb_Actions').css('display', 'none');
        $('#FullSearchPage').css('height', '100%');
        $("#ResultsIcon").removeClass("icon-maximizeSearch");
        $("#ResultsIcon").addClass("icon-minimizeSearch");
        $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        $("#div_TabsIframes").slideUp("medium", function () {
            ToggleSearchResultsBlock();
        });
    }
}

function ToggleSearchResultsBlock() {
    if ($("#grid_ifr").contents().find("body").length > 0) {
        if (isOpened) {
            //if (document.body.clientWidth < 767) {
            //    $("#TabbedForm").css("height", "calc(100% - 42px)");
            //    $("#DisplaySearchResult").css("height", "30px");
            //    $("#DisplaySearchResult > .inbox_Menu > .site-toolbar").hide();
            //    $("#TabbedForm, #DisplaySearchResult").show();
            //    isOpened = false;
            //} else {

            //$("#TabbedForm, #DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            //var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
            //$("#DisplaySearchResult").css("height", calculatedHeight);
            $("#TabbedForm, #DisplaySearchResult").show();
            $("#TabbedForm").css("height", "calc(100% - 42px)");
            $("#DisplaySearchResult").css("height", "42px");
            isOpened = false;
            //}
        } else {
            $("#TabbedForm").hide();
            $("#DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
            $("#DisplaySearchResult").css("height", calculatedHeight);
            //$("#DisplaySearchResult").css("height", "100%");         
            isOpened = true;
        }
    } else {
        //$("#TabbedForm").css("height", "calc(100% - 42px)");
        $("#TabbedForm").css("height", "100%");
        $("#TabbedForm").show();
        $("#DisplaySearchResult").hide();
        isOpened = false;
    }
}

function Clear() {
    $('#ReferenceInput').val('');
    $('#SummuryInput').val('');
    $('#OwnerNameHidden').val('');
    $('#SubjectInput').val('');
    $('#StatusInput').select2().val(0).trigger("change");
    $('#OwnerNameInput').select2().val(0).trigger("change");
    $('#PriorityInput').select2().val(0).trigger("change");
    $("#StartDateInput").val('');
    $("#EndDateInput").val('');
    $("#div_TabsIframes").slideDown("medium", function () {
        var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight;
        $("#DisplaySearchResult").css("height", calculatedHeight);
        $("#DisplaySearchResult").hide();
    });
}

function WhereStatement() {

    var where = '';
    if ($('#SubjectInput').val() != '') {
        where = "FU_SUBJECT like N'%" + $("#SubjectInput").val() + "%'";
    }
    
    
    if ($('#OwnerNameInput').select2().val() != '' && $('#OwnerNameInput').select2().val() != '0') {
        if (where != '') {
        	if(document.getElementById("LanguageHidden").value == 'EN'){
        		where += " AND FULLNAME_EN like '%" + $('#OwnerNameInput').select2('data')[0].text + "%'";
        	}
        	if(document.getElementById("LanguageHidden").value == 'AR'){
        		where += " AND FULLNAME_AR like '%" + $('#OwnerNameInput').select2('data')[0].text + "%'";
        	}
        } else {
        	if(document.getElementById("LanguageHidden").value == 'EN'){
        		where = "FULLNAME_EN like '%" + $('#OwnerNameInput').select2('data')[0].text + "%'";
        	}
        	if(document.getElementById("LanguageHidden").value == 'AR'){
        		where = "FULLNAME_AR like '%" + $('#OwnerNameInput').select2('data')[0].text + "%'";
        	}
        }
    }


    if ($('#SummuryInput').val() != '') {
    	if (where != '') {
            where += " AND FU_SUMMARY like '%" + $('#SummuryInput').val() + "%'";
        } else {
            where = "FU_SUMMARY like '%" + $('#SummuryInput').val() + "%'";
        }
    }


    if ($('#ReferenceInput').val() != '') {
    	if (where != '') {
            where += " AND REFERENCE_NUMBER like '%" + $('#ReferenceInput').val() + "%'";
        } else {
            where = "REFERENCE_NUMBER like '%" + $('#ReferenceInput').val() + "%'";
        }
    }

    if ($('#StatusInput').select2().val() != '' && $('#StatusInput').select2().val() != '0') {

        if (where != '') {
            if ('delayed' == $('#StatusInput').select2().val()) {

                where += " AND  FU_ENDDATE < convert(datetime,'" + new Date().getFullYear() + "-" + (new Date().getMonth() + 1) + "-" + new Date().getDate() + " 00:00:00',120)";
            } else {
                where += " AND  FU_STATUSID ='" + $('#StatusInput').select2().val() + "'";
            }
        } else {
            if ('delayed' == $('#StatusInput').select2().val()) {
                where = "FU_ENDDATE < convert(datetime,'" + new Date().getFullYear() + "-" + (new Date().getMonth() + 1) + "-" + new Date().getDate() + " 00:00:00',120)";
            } else {
                where = "FU_STATUSID ='" + $('#StatusInput').select2().val() + "'";
            }
        }
    }

    if ($('#PriorityInput').select2().val() != '' && $('#PriorityInput').select2().val() != '0') {
        if (where != '') {
            where += " AND FU_PRIORITYID ='" + $('#PriorityInput').select2().val() + "'";
        } else {
            where = "FU_PRIORITYID ='" + $('#PriorityInput').select2().val() + "'";
        }
    }

   var fromDateCompare = null;
    if ($("#StartDateInput").val() !== "") {
        var gregorianDate = null;
        var fromDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#StartDateInput").val().split("/")[2], $("#StartDateInput").val().split("/")[1], $("#StartDateInput").val().split("/")[0]);
            fromDateCompare = gregorianDate;
            fromDate =  gregorianDate.split("/")[0] + '/' + gregorianDate.split("/")[1] + '/' + gregorianDate.split("/")[2];
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
        if (where != '') {
            where += " AND  FU_STARTDATE >=  TO_DATE('" + fromDate + "','DD/MM/YYYY')";
        } else {
            where = "FU_STARTDATE >= TO_DATE('"  + fromDate + "','DD/MM/YYYY')";
        }
    }

    if ($("#EndDateInput").val() !== "") {
        var gregorianDate = null;
        var toDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#EndDateInput").val().split("/")[2], $("#EndDateInput").val().split("/")[1], $("#EndDateInput").val().split("/")[0]);
            toDate = gregorianDate.split("/")[0] + '/' + gregorianDate.split("/")[1] + '/' + gregorianDate.split("/")[2];

            if (gregorianDate < fromDateCompare) {
                Alert(resources_FromDateLessThanToDate);
                return false;
            }
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
        if (where != '') {
            where += " AND FU_ENDDATE <= TO_DATE('"  + toDate + "','DD/MM/YYYY')";
        } else {
            where = "FU_ENDDATE <= TO_DATE('"+ toDate + "','DD/MM/YYYY')";
        }
    }

    return where;
}

function Search() {
    var where = WhereStatement();
    if (where != '') {

//        var dat = {};
//        dat.token = document.getElementById("TokenHidden").value;
//        dat.where = where;
//        dat.recordNumber = 0;
//        dat.pageSize = 501;
//        var postedData = JSON.stringify(dat);
//        GetHomeParentWindow(window).ShowMask();
        document.getElementById('grid_ifr').name=where;
        /*&fromWhere=FollowupSearch*/
        var url = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=CTS&TableName=FOLLOWUPVIEW&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&fromWhere=followupSearch&LinkType=both";
        document.getElementById("grid_ifr").src=url;
        
        GetHomeParentWindow(window).HideMask();
        MaximizeSearchResults();
        
//        $.ajax({
//            type: "POST",
//            url: document.getElementById("ActionsUrlHidden").value + 'FollowupSearch',
//            data: JSON.parse(postedData),
//            processData: true
//        }).then(function (result) {
//            $("#DisplaySearchResult").show();
//            var data = result.FollowupSearchResult;
//            var columns = GetColumns();
//            IsFollowup = true;
//            BuildDataGrid(columns, data, "SearchDataTable");
//            ReDrawGridColumns();
//
//        }).fail(function (xhr) {
//            Alert(resources_CallFailed);
//        });
    } else {
        Alert(resources_FillSearchCriteria);
    }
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
        "title": resources_Subject,
        "data": 'Subject',
        "type": "correspondenceSubject",
        "searchable": true,
        "visible": true

    });

    columns.push({
        "title": resources_Reference,
        "data": 'DocumentReference',
        "searchable": true,
        "type": "text",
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
        "title": resources_Summary,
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

    columns.push({
        "title": resources_Status,
        "data": 'StatusText',
        "searchable": true,
        "type": "text",
        "visible": true
    });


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

function Open(data) {
	var data = table.rows('.selected').data()[0];
    var url = showPage + 'Templates/FollowupForm.html&UseFM=yes&FollowupId=' + data.Id + '&ViewMode=True' + '&transferId=' + data.TransferId;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_FollowUp, false, false);
}
