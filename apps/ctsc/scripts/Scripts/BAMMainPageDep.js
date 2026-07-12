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
    
     fillStructureAndUsers();
   //  $("#scheduleInput").scombobox();
//    InitializeDatePicker(calendarType, calendarLanguage, false);
    InitializeDatePicker();

 
    $(window).keypress(function (event) {
        if (event.which == 13) {
            Filter(false);
            event.preventDefault();
        }
    });

    Filter(true);
    
   
  
});

//daf
 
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
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetUsers&token=' + document.getElementById('TokenHidden').value
	}).then(function (data) {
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
	debugger;
     if (onLoad) {
        var iframChar = document.getElementById("chart_ifr");
        iframChar.src = showPage +"Templates/Charts/"+ GetQueryString("BAMPageName") + "&WhereCondition=" + $("#HdWhereCondition").val();
        $(iframChar).css("overflow", "auto");
	// iframChar.src = $("#HdBAMPageName").val() + "?WhereCondition=" + $("#HdWhereCondition").val();// + "&contactId=" + $("#userInput").scombobox('val');
    } else {
    	debugger;
        var fromDate = '';
        if ($("#FromDateField").val() !== '') {
            fromDate = new Date($("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1] - 1, $("#FromDateField").val().split("/")[0]);
        }
        var toDate = '';
        if ($("#ToDateField").val() !== '') {
            toDate = new Date($("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1] - 1, $("#ToDateField").val().split("/")[0]);
        }
        var dep = $("#structureInput").scombobox('val');
         if( fromDate ==  null  ||   fromDate  == '' || toDate ==  null  ||   toDate  == '' ||  dep ==  null  ||   dep  == '0'  ){
        	 alert("بيانات ناقصه")
         	return false;
        }
         debugger;
//        if(GetQueryString("BAMPageName")=="BAMCharts" ||GetQueryString("BAMPageName")=="BAMChartByCategory")
//        	{
          	var iframChar = document.getElementById("chart_ifr");
                $(iframChar).css("overflow", "auto");
        	iframChar.src = showPage + "Templates/Charts/"+GetQueryString("BAMPageName") + "&fromDate="+$("#FromDateField").val()+"&toDate="+$("#ToDateField").val()+"&Department=" + $("#structureInput").scombobox('val');
        	debugger;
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

