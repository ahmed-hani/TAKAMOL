﻿﻿﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];

$(document).ready(function () {
    ShowReportBlock();
    
    InitializeDatePicker('islamic', calendarLanguage);
    
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
         
    	
    $("#DisplaySearchResult, .ShowHideIcon").hide();
    
    //Print Reports
    $("#hidden_print").click(function(){ 
        /*window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  */
        	debugger;
    	var fromDateHijri = $('#FromDueDateInput').val();
	    var toDateHijri = $('#ToDueDateInput').val();
	    
	    var dateFilter = '';
	    var fromDateGreg = '';
	    if(fromDateHijri)
	    {
	    	fromDateGreg = convertDates('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0])
	    }
	    
	    var toDateGreg = '';
	    if(toDateHijri)
	    {
	    	toDateGreg = convertDates('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0])
	    }
	    

	    fromDateHijri = fromDateHijri.split("/")[0]  + '-' + fromDateHijri.split("/")[1] + '-' + fromDateHijri.split("/")[2] ;	    
	    toDateHijri = toDateHijri.split("/")[0]  + '-' + toDateHijri.split("/")[1] + '-' + toDateHijri.split("/")[2] ;
	    
	        var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();	        
	        res = res.split("/")[0]  + '-' + res.split("/")[1] + '-' + res.split("/")[2] ;
	        var sessionUser = $('#username').val();
		    var depName = document.getElementById("UserDefaultDepartment").value;
		   
		    var paramNames="currentHijriDate,currentGregDate,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,USER_NAME,ROLE_NAME";
	        var paramValues= res + "," + gregDate +","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri + "," + sessionUser + "," + depName;
	       
	        var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=storedTransactions&paramNames="+paramNames+"&paramValues="+paramValues
	        window.open(url);
        });
});


function Clear() {
    $('#FromDueDateInput').val('');
    $('#ToDueDateInput').val('');
    
    $("#StructureInput").val('').trigger('change');
    $("#cmbPhysicalRecipient").val('').trigger('change');
    
   // Search();

    isOpened = true;
    MaximizeSearchResults();
    $("#DisplaySearchResult, .ShowHideIcon").hide();
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $(".SearchForm").slideDown("medium", function () {
            $(".SearchForm, .site-toolbar").show();
            $("#ResultsIcon").removeClass("icon-minimizeSearch");
            $("#ResultsIcon").addClass("icon-maximizeSearch");
            ShowReportBlock();
        });
        isOpened = false;
    } else {
        $(".SearchForm").slideUp("medium", function () {
            $(".SearchForm, .site-toolbar").hide();
            $("#ResultsIcon").removeClass("icon-maximizeSearch");
            $("#ResultsIcon").addClass("icon-minimizeSearch");
            $(".ShowHideIcon").show();
            ShowReportBlock();
        });
        isOpened = true;
    }
}
function LoadReportIframe(IframeSrc) {
    document.getElementById("ReportIframe").src = window.location.href.substring(0, window.location.href.indexOf("ReportForms")) + IframeSrc;
    MaximizeSearchResults();
}

function Search() {
    if (CompareDates()) {
        //document.getElementById("SaveButton").click();
        MaximizeSearchResults();
    };
    
    $("#hidden_print").show();

      var iframReport = document.getElementById("ReportIframe");
      var paramNames="fromDate,toDate,structure";
      var paramValues=$('#FromDueDateInput').val().split("/").reverse().join("-")+","+$('#ToDueDateInput').val().split("/").reverse().join("-")+","+$('#StructureInputHidden').val();
      var urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=false&code=overduedoc"+($("#LanguageHidden").val().toLowerCase()=="ar"?"AR":"")+"&paramNames="+paramNames+"&paramValues="+paramValues
      
      iframReport.src = urltemp;
}

function ShowReportBlock() {
	 $("#DisplaySearchResult").css("height", "calc(100% - " + document.getElementById("SearchForm").clientHeight + "px)").show();
}

function CompareDates() {
    var fromDateCompare = null;
    if ($('#FromDueDateInput').val() != '') {
        var gregorianDate = null;
        var fromDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#FromDueDateInput").val().split("/")[2], $("#FromDueDateInput").val().split("/")[1], $("#FromDueDateInput").val().split("/")[0])
            fromDateCompare = gregorianDate;
            fromDate = gregorianDate.split("/")[1] + '/' + gregorianDate.split("/")[0] + '/' + gregorianDate.split("/")[2];
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
    }
    if ($('#ToDueDateInput').val() != '') {
        var gregorianDate = null;
        var toDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#ToDueDateInput").val().split("/")[2], $("#ToDueDateInput").val().split("/")[1], $("#ToDueDateInput").val().split("/")[0])
            toDate = gregorianDate.split("/")[1] + '/' + gregorianDate.split("/")[0] + '/' + gregorianDate.split("/")[2];

            if (gregorianDate < fromDateCompare) {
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
