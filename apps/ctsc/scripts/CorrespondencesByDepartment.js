var Store = [];
var SelectedIndex;
var physicalRecipient = [];
var currentDate;
var currentUser;
var fromDateHijri;
var toDateHijri;
var fromDateGreg;
var toDateGreg;
var includeLinkedFolders;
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
    $('#departments').select2();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + "getctsdepartments",
    	dataType: 'json',
        success: function(data) {
        	for(var i = 0; i < data.userDepartment.length; i++) {
                if(data.userDepartment[i]!=null) {
                	var id = data.userDepartment[i].RoleKey.trim();
                	var text = data.userDepartment[i].RoleNameAR;
                	//selectData[i] = {"id" : id, "text" : text}
                	var option = new Option(text, id, false, false);
                	$('#departments').append(option).trigger("change");
                }
            }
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
	reportName = ($("#includeLinkedFolders").prop("checked") == true ? "CorrespondencesByDepartment2" : "CorrespondencesByDepartment");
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
	var selectedDepartments = $('#departments').val();
	var paramNames="currentUser,currentHijriDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg,DEPARTMENTS";
	var paramValues = currentUser + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg + ",";
	for (var i = 0; i < selectedDepartments.length; i++) {
		paramValues += "'" + selectedDepartments[i] + "'";
		if (i != (selectedDepartments.length - 1)) {
			paramValues += "/COMMA/";
		}
	}
    var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
    window.open(url);
}

function printExcel() {
	setParameters();
	var selectedDepartments = $('#departments').val();
	var paramNames="currentUser,currentHijriDate,DEPARTMENTS";
	var paramValues = "'" + currentUser + "'," + currentDate + ",";
	for (var i = 0; i < selectedDepartments.length; i++) {
		paramValues += "'" + selectedDepartments[i] + "'";
		if (i != (selectedDepartments.length - 1)) {
			paramValues += "/COMMA/";
		}
	}
	var url = "CTSC?C=showreport&UseFM=yes&output=XLS&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
	window.open(url);
}
 
function Clear() {
    $('#departments').val('');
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
    MaximizeSearchResults();
    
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
