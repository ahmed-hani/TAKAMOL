function ClearFilter() {
    //Ext.getCmp('CmbStructures').clear();
    //Ext.getCmp('CmbContacts').clear();
    //Ext.getCmp('CmbCategory').clear();
    //Ext.getCmp('CmbSchedule').clear();
    //Ext.getCmp('DFToDate').clear();
    //Ext.getCmp('DFFromDate').clear();
    //Ext.getCmp('DFToDate').minDate = null;
    //Ext.getCmp('DFFromDate').minDate = null;
    //Ext.getCmp('DFToDate').maxDate = null;
    //Ext.getCmp('DFFromDate').maxDate = null;
    //Filter();
    $("#categoriesInput").scombobox('val', '0');
    $("#FromDateField").val('');
    $("#ToDateField").val('');
    $("#structureInput").scombobox('val', '0');
    $("#userInput").scombobox('val', '0');
    $("#scheduleInput").scombobox('val', '0');
    Filter(true);
}

function buildScheduleComboBox() {

    $("#scheduleInput").scombobox({
        data: [{
            value: '0', text: resources_All, selected: true
        }, {
            value: 'today', text: resources_Today
        }, {
            value: 'week', text: resources_Thisweek
        }, {
            value: 'month', text: resources_ThisMonth
        }, {
            value: 'year', text: resources_ThisYear
        }],
        beforeOpen: function () {
            ScomboboxRelativeToParent(this);
        }
    });
}


$(document).ready(function () {
    var imagePath = GetQueryString("imagePath");
    var urlRoot = GetQueryString("urlRoot");

    var url = urlRoot + "apps/ctsc/css/BamOverwrite.css";
    $("#Head1").append($("<link/>", { rel: "stylesheet", href: url, type: "text/css" }));

    $(window).focus();
    if (imagePath.toLowerCase() == "green") {
        $(".inbox_Menu").css('background', '#848484 !important');
        $(".site-toolbar i").removeClass("paddingIDiv");
    } else {
/*        $(".icon-filter").css('background-image', 'url(apps/ctsc/images/Resources/Search.svg)');
        $(".icon-clear").css('background-image', 'url(apps/ctsc/images/Resources/clear.svg)');
        $(".icon-close").css('background-image', 'url(apps/ctsc/images/Resources/Cancel.svg)');*/
    }

    ShowReportBlock();
    
    fillCategories();
    fillStructureAndUsers();
	 buildScheduleComboBox();
  //  $("#scheduleInput").scombobox();
//    InitializeDatePicker(calendarType, calendarLanguage, false);
    InitializeDatePicker();

    $("#scheduleInput").change(function () {
        switch ($("#scheduleInput").scombobox('val')) {
            case "today":
                var currentDate = new Date();
                $("#FromDateField").val(convertDates('gregorian', calendarType, currentDate.getFullYear(), currentDate.getMonth() + 1, currentDate.getDate()));
                $("#ToDateField").val(convertDates('gregorian', calendarType, currentDate.getFullYear(), currentDate.getMonth() + 1, currentDate.getDate()));
                break;
            case "week":
                var startOfWeek = moment().startOf('isoweek').toDate();
                var endOfWeek = moment().endOf('isoweek').toDate();
                $("#FromDateField").val(convertDates('gregorian', calendarType, startOfWeek.getFullYear(), startOfWeek.getMonth() + 1, startOfWeek.getDate()));
                $("#ToDateField").val(convertDates('gregorian', calendarType, endOfWeek.getFullYear(), endOfWeek.getMonth() + 1, endOfWeek.getDate()));
                //var currentDate = new Date().getWeek();
                //$("#FromDateField").val(convertDates('gregorian', calendarType, currentDate[0].getFullYear(), currentDate[0].getMonth() + 1, currentDate[0].getDate()));
                //$("#ToDateField").val(convertDates('gregorian', calendarType, currentDate[1].getFullYear(), currentDate[1].getMonth() + 1, currentDate[1].getDate()));
                break;
            case "month":
                var date = new Date();
                var firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
                var lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0);
                $("#FromDateField").val(convertDates('gregorian', calendarType, firstDay.getFullYear(), firstDay.getMonth() + 1, firstDay.getDate()));
                $("#ToDateField").val(convertDates('gregorian', calendarType, lastDay.getFullYear(), lastDay.getMonth() + 1, lastDay.getDate()));
                break;
            case "year":
                var firstDay = new Date(new Date().getFullYear(), 1, 1);
                var lastDay = new Date(new Date().getFullYear(), 12, 31);
                $("#FromDateField").val(convertDates('gregorian', calendarType, firstDay.getFullYear(), firstDay.getMonth() + 1, firstDay.getDate()));
                $("#ToDateField").val(convertDates('gregorian', calendarType, lastDay.getFullYear(), lastDay.getMonth() + 1, lastDay.getDate()));
                break;
            default:
                $("#FromDateField").val('');
                $("#ToDateField").val('');
                break;
        }
    });

    $(window).keypress(function (event) {
        if (event.which == 13) {
            Filter(false);
            event.preventDefault();
        }
    });

    Filter(true);
    
   /* if(GetQueryString("BAMPageName")=="BAMChartsByMonth" || GetQueryString("BAMPageName")=="BAMChartsOverdueDocuments" || GetQueryString("BAMPageName")=="BAMChartsOverdueTransfers")
	{
  	$("#categoriesInput").hide();
	$("#scheduleInput").hide();
	$("#FromDateField").hide();
	$("#ToDateField").hide();
	$("#CategoriesLabel").hide();
	$("#ScheduleLabel").hide();
	$("#FromDateLabel").hide();
	$("#ToDateLabel").hide();
	if(GetQueryString("BAMPageName")=="BAMChartsOverdueDocuments" || GetQueryString("BAMPageName")=="BAMChartsOverdueTransfers")
		{
		$("#scheduleInput").hide();
		$("#YearLabel").hide();
		}
	fillDepartments();
	fillUsers();
	}
    */
  
});

//daf
function fillCategories() {
//	$.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'GetCategories&token=' + document.getElementById('TokenHidden').value
//    }).then(function (data) {
//        HideMask();
//        Store = data;
//        
//        var htmlCategory = "<option value='0'>" + resources_All + "</option>";
//        for (var iCategory = 0; iCategory < data.Categories.length ; iCategory++) {
//            var category = data.Categories[iCategory].Name;
////            var transCat = '${tr.'+category+'}';
////            alert('${tr.Incoming}');
//            if(data.Categories[iCategory].Code!="All")
//            	htmlCategory += "<option value=" + data.Categories[iCategory].Name + ">" + category + "</option>";
//        }
//        $('#categoriesInput').html(htmlCategory);
//        $("#categoriesInput").scombobox({
//            /*data: categoriesArr,*/
//            sort: false,
//            sortAsc: false,
//            beforeOpen: function () {
//                ScomboboxRelativeToParent(this);
//            }
//        });
//        
//    }).fail(function () {
//        HideMask();
//    });
	 $("#categoriesInput").scombobox({
         /*data: categoriesArr,*/
         sort: false,
         sortAsc: false,
         beforeOpen: function () {
             ScomboboxRelativeToParent(this);
         }
     });
}

//daf
function fillDepartments() {
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetDepartments&token=' + document.getElementById('TokenHidden').value
    }).then(function (data) {
        HideMask();
        Store = data;
        
        var htmlDepartment = "<option value='0'>" + resources_All + "</option>";
        for (var iDepartment = 0; iDepartment < data.length ; iDepartment++) {
            var department = data[iDepartment].FullName;
            htmlDepartment += "<option value=" + data[iDepartment].Id + ">" + department + "</option>";
        }
        $('#departmentInput').html(htmlDepartment);
        $('#departmentInput').scombobox();
        
    }).fail(function () {
        HideMask();
    });
}
//daf
function fillUsers() {
	alert(1)
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetUsers&token=' + document.getElementById('TokenHidden').value
	}).then(function (data) {
		alert(12)
		HideMask();
		Store = data;
		var lang = $("#LanguageHidden").val();
		var htmlUser = "<option value='0'>" + resources_All + "</option>";
		for (var iUser = 0; iUser < data.length ; iUser++) {
//			alert(lang);
        	if(lang=="AR")
        		htmlUser += "<option value=" + data[iUser].Id + ">" + data[iUser].FullNameAr + "</option>";
        	else
        		htmlUser += "<option value=" + data[iUser].Id + ">" + data[iUser].FullName + "</option>";
		}
		$('#userInput').html(htmlUser);
		$('#userInput').scombobox();
		
	}).fail(function () {
		HideMask();
	});
}
function fillStructureAndUsers() {
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getallroles&token=' + document.getElementById('TokenHidden').value
    }).then(function (data) {
        HideMask();
        Store = data;
        var lang 			= $("#LanguageHidden").val();
        var htmlDepartment 	= "<option value='0'>" + resources_All + "</option>";
        for (var iDepartment = 0; iDepartment < data.length ; iDepartment++) {
//            var department = data[iDepartment].FullNameAr;
//            htmlDepartment += "<option value=" + data[iDepartment].Id + ">" + department + "</option>";
            if(parseInt(data[iDepartment].GctId) > 100)
            {
            	if(lang=="AR")
    				htmlDepartment += "<option value='" + data[iDepartment].Id + "'>" + data[iDepartment].FullNameAr + "</option>";
            	else
            		htmlDepartment += "<option value='" + data[iDepartment].Id + "'>" + data[iDepartment].FullName + "</option>";
            }
        }
        $('#structureInput').html(htmlDepartment);
        $("#structureInput").scombobox({
            sort: false,
            sortAsc: false,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });        
    }).fail(function () {
        HideMask();
    });
 
    $.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetUsers&token=' + document.getElementById('TokenHidden').value
	}).then(function (data) {
		debugger;
		HideMask();
		Store = data;
		var lang 		= $("#LanguageHidden").val();
		var htmlUser 	= "<option value='0'>" + resources_All + "</option>";
		for (var iUser = 0; iUser < data.length ; iUser++) {
			
			if(parseInt(data[iUser].GctId) > 100)
	        {
					if(lang=="AR")
		        		htmlUser += "<option value=" + data[iUser].Code + ">" + data[iUser].FullNameAr + "</option>";
		        	else
		        		htmlUser += "<option value=" + data[iUser].Code + ">" + data[iUser].FullName + "</option>";
	        }
//			var user = data[iUser].FullName;
//			htmlUser += "<option value=" + data[iUser].Code + ">" + user + "</option>";
		}
		$('#userInput').html(htmlUser);
		  $("#userInput").scombobox({
		        sort: false,
		        sortAsc: false,
		        beforeOpen: function () {
		            ScomboboxRelativeToParent(this);
		        }
		    });
		
	}).fail(function () {
		HideMask();
	});
    


}
function Filter(onLoad) {
    if (onLoad) {
        var iframChar = document.getElementById("chart_ifr");
        iframChar.src = showPage +"Templates/Charts/"+ GetQueryString("BAMPageName") + "&WhereCondition=" + $("#HdWhereCondition").val();
        $(iframChar).css("overflow", "auto");
	// iframChar.src = $("#HdBAMPageName").val() + "?WhereCondition=" + $("#HdWhereCondition").val();// + "&contactId=" + $("#userInput").scombobox('val');
    } else {
        var fromDate = '';
        if ($("#FromDateField").val() !== '') {
            fromDate = new Date($("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1] - 1, $("#FromDateField").val().split("/")[0]);
        }
        var toDate = '';
        if ($("#ToDateField").val() !== '') {
            toDate = new Date($("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1] - 1, $("#ToDateField").val().split("/")[0]);
        }
//        if(GetQueryString("BAMPageName")=="BAMCharts" ||GetQueryString("BAMPageName")=="BAMChartByCategory")
//        	{
        	var iframChar = document.getElementById("chart_ifr");
                $(iframChar).css("overflow", "auto");
        	iframChar.src = showPage + "Templates/Charts/"+GetQueryString("BAMPageName") + "&Category=" + $("#categoriesInput").scombobox('val')+"&fromDate="+$("#FromDateField").val()+"&toDate="+$("#ToDateField").val()+"&Department=" + $("#structureInput").scombobox('val')+"&User="+$("#userInput").scombobox('val');
//        	}
//        else
//        	{
//        	var iframChar = document.getElementById("chart_ifr");
//        	alert($("#userInput").scombobox('val'));
//        	iframChar.src = showPage + "Templates/Charts/"+GetQueryString("BAMPageName") + "&Department=" + $("#departmentInput").scombobox('val')+"&User="+$("#userInput").scombobox('val')+"&Year="+$("#scheduleInput").scombobox('val');
//        	}
    }

}
function ScomboboxRelativeToParent(ComboItem) {
    $(".scombobox").scombobox('close');
    var scomboboxWidth = ComboItem[0].clientWidth;
    var scomboboxOffset = $(ComboItem).offset();
    $(ComboItem).find("div.scombobox-list").css("width", scomboboxWidth + 2);
    $(ComboItem).find("div.scombobox-list").css("top", /*scomboboxOffset.top + 27*/30);
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $(".SearchForm").slideDown("medium", function () {
            $(".SearchForm").show();
            $(".site-toolbar > li:first-child, .site-toolbar > li:nth-child(2)").show();
            $("#ResultsIcon").addClass("icon-maximizeSearch");
            $("#ResultsIcon").removeClass("icon-minimizeSearch");
            $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
            ShowReportBlock();
        });
        isOpened = false;
    } else {
        $(".SearchForm").slideUp("medium", function () {
            $(".SearchForm").hide();
            $(".site-toolbar > li:first-child, .site-toolbar > li:nth-child(2)").hide();
            $("#ResultsIcon").removeClass("icon-maximizeSearch");
            $("#ResultsIcon").addClass("icon-minimizeSearch"); 
            $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
            ShowReportBlock();
        });
        isOpened = true;
    }
}

function ShowReportBlock() {
    var calculatedHeight = document.getElementById('FullBamReport').clientHeight - document.getElementById('SearchForm').clientHeight;
    $("#DisplaySearchResult").css("height", calculatedHeight);
    $("#DisplaySearchResult").show();
}

function CompareDates() {
    var fromDateCompare = null;
    if ($('#FromDateField').val() != '') {
        var gregorianDate = null;
        var fromDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1], $("#FromDateField").val().split("/")[0])
            fromDateCompare = new Date(gregorianDate.split("/")[2], gregorianDate.split("/")[1] - 1, gregorianDate.split("/")[0]);
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
    }
    if ($('#ToDateField').val() != '') {
        var gregorianDate = null;
        var toDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1], $("#ToDateField").val().split("/")[0])
            toDate = new Date(gregorianDate.split("/")[2], gregorianDate.split("/")[1] - 1, gregorianDate.split("/")[0]);

            if (toDate.setHours(0, 0, 0, 0) < fromDateCompare.setHours(0, 0, 0, 0)) {
                Alert(resources_FromRegisterDateLessThanToRegisterDate);
                return false;
            }
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
    }
    return true;
}

