﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];
var currentDate;
var currentUser;
var fromDateHijri;
var toDateHijri;
var fromDateGreg;
var toDateGreg;
var reportName;
var currentDateGreg;

$(document).ready(function () {
    ShowReportBlock();

    InitializeDatePicker('islamic', calendarLanguage);
    $(window).keypress(function (e) {
        if (e.which == 13) {
            printPdf();
            e.preventDefault();
        }
    });
    $("#DisplaySearchResult, .ShowHideIcon").hide();
    $("#hidden_print").click(function(){
    	printPdf();
    });
    $("#print_excel").click(function(){
    	printExcel();
    });
    currentUser = $("#username").val();
    var tempDate = new Date();
    currentDate = convertDates('gregorian', 'islamic', tempDate.getFullYear(), tempDate.getMonth() + 1, tempDate.getDate());
    currentDate = currentDate.split("/").reverse().join("/");
});

function setParameters() {
	reportName = ($("#includeLinkedFolders").prop("checked") == true ? "CorrespondencesByBranch2" : "CorrespondencesByBranch");
	fromDateHijri = $('#FromTransferDateInput').val();
    fromDateGreg = '';
    if(fromDateHijri != null && fromDateHijri.trim() != "") {
    	fromDateGreg = "'" + convertDates('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0]) + "'";
    	fromDateHijri = fromDateHijri.split("/")[2] + '/' + fromDateHijri.split("/")[1] + '/' + fromDateHijri.split("/")[0];
    } else {
    	fromDateGreg = "BRANCH.START_DATE";
    	fromDateHijri = "";
    }

    toDateHijri = $('#ToTransferDateInput').val();
    toDateGreg = '';
    if(toDateHijri != null && toDateHijri.trim() != "") {
    	toDateGreg = "'" + convertDates('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0]) + "'";
        toDateHijri = toDateHijri.split("/")[2] + '/' + toDateHijri.split("/")[1] + '/' + toDateHijri.split("/")[0];
    } else {
    	toDateGreg = "'" + moment().format('DD/MM/YYYY') + "'";
    	toDateHijri = "";
    }
    
    
}
 
function printPdf() {
	setParameters();
	var branchId = $('#branchId').val();
	var searchAll = $('#searchAll').val();
	var paramNames ="BRANCH_ID,currentUser,SHOW_ALL,currentHijriDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg";
    var paramValues = branchId +  "," + currentUser + "," + searchAll + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg;
    var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
    window.open(url);
}

function printExcel() {
	setParameters();
	var branchId = $('#branchId').val();
	var searchAll = $('#searchAll').val();
	var paramNames="currentUser,BRANCH_ID,SHOW_ALL,currentHijriDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg";
    var paramValues= currentUser + "," + branchId +  "," + searchAll + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg;
	var url = "CTSC?C=showreport&UseFM=yes&output=XLS&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
	window.open(url);
}

function Clear() {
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
