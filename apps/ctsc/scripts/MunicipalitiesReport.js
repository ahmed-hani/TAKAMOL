﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];
var currentDate;
var currentUser;

$(document).ready(function () {
    ShowReportBlock();
    
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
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
 
function printPdf() {
	var branchId = $('#branchId').val();
	var searchAll = $('#searchAll').val();
	var paramNames ="BRANCH_ID,currentUser,SHOW_ALL,currentHijriDate";
    var paramValues = branchId +  "," + currentUser + "," + searchAll + "," + currentDate;
    var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=MunicipalitiesReport&paramNames=" + paramNames + "&paramValues=" + paramValues;
    window.open(url);
}

function printExcel() {
	var branchId = $('#branchId').val();
	var searchAll = $('#searchAll').val();
	var paramNames="currentUser,BRANCH_ID,SHOW_ALL,currentHijriDate";
    var paramValues= currentUser + "," + branchId +  "," + searchAll + "," + currentDate;
	var url = "CTSC?C=showreport&UseFM=yes&output=XLS&SignatureInfo=false&UserInfo=false&ImagePath=false&code=MunicipalitiesReport&paramNames" + paramNames + "&paramValues=" + paramValues;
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
