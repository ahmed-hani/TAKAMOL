var Store = [];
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
var accepted;

$(document).ready(function () {
    ShowReportBlock();
debugger;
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
	
	 var type = [];
      
	    type.push({ id: '1', text: resources_MinistryBranchesExchange });
	   type.push({ id: '2', text: resources_Ministry_TO_Branches });
	   type.push({ id: '3', text: resources_Branches_TO_Ministry });	
	  
	$('#TypeInput').select2({
		data : type
	});


   
       var IsAccepted = [];
          IsAccepted.push({ id: '-1', text: resources_General  , selected: true});
          IsAccepted.push({ id: '1', text: resources_Accepted2  });
          IsAccepted.push({ id: '0', text: resources_NotAccepted });
              $('#accepted').select2({
              data: IsAccepted
          });
  
});

function setParameters() {
	debugger;
	reportName = "MinistryBranchesExchange";
	fromDateHijri = $('#FromTransferDateInput').val();
    fromDateGreg = '';
    if(fromDateHijri != null && fromDateHijri.trim() != "") {
    	fromDateGreg = convertDates('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0]);
    	fromDateHijri = fromDateHijri.split("/")[2] + '/' + fromDateHijri.split("/")[1] + '/' + fromDateHijri.split("/")[0];
    } else {
    	fromDateGreg = "BRANCH.START_DATE";
    	fromDateHijri = "";
    }

    toDateHijri = $('#ToTransferDateInput').val();
    toDateGreg = '';
    if(toDateHijri != null && toDateHijri.trim() != "") {
    	toDateGreg = convertDates('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0]);
        toDateHijri = toDateHijri.split("/")[2] + '/' + toDateHijri.split("/")[1] + '/' + toDateHijri.split("/")[0];
    } else {
    	toDateGreg = "'" + moment().format('DD/MM/YYYY') + "'";
    	toDateHijri = "";
    }
    
    accepted = $('#accepted').val().replace(",","/COMMA/");
	
	
	                       var type = $('#TypeInput').val();
 							switch (type) {
							case '1':
								reportName = 'MinistryBranchesExchange';
								break;
							case '2':
								reportName =  'Ministry_TO_Branches';
								break;
							case '3':
								reportName = 'Branches_TO_Ministry';
								break;
							}
}
 
function printPdf() {
	setParameters();
	var paramNames ="currentUser,currentDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg,acceptedTransfer";
    var paramValues = currentUser + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg + "," + accepted;
    var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
    window.open(url);
}

function printExcel() {
	setParameters();
	var paramNames ="currentUser,currentDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg,acceptedTransfer";
    var paramValues = currentUser + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg + "," + accepted;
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
