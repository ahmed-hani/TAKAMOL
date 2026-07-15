$(document).ready(function () {
    ShowReportBlock();
})

function Search() {
    document.getElementById("SearchButton").click();
    var iframReport = document.getElementById("ReportIframe");

    var paramNames="folderCode";
    var paramValues=$('#ReferenceNumberInput').val();
   var 	urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=true&code=DocumentDetails&paramNames="+paramNames+"&paramValues="+paramValues
//    var paramNames="folderCode,structure";
//    var paramValues=$('#ReferenceNumberInput').val()+",0";
//   var 	urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=true&code=CTSAUDIT&paramNames="+paramNames+"&paramValues="+paramValues
    iframReport.src = urltemp;
}

function LoadReportIframe(IframeSrc) {
    document.getElementById("ReportIframe").src = window.location.href.substring(0, window.location.href.indexOf("Templates")) + IframeSrc;
    ShowReportBlock();
    Clear();
}

function ShowReportBlock() {
    var calculatedHeight = document.getElementById('ReportForm').clientHeight - document.getElementById('ReportFilterForm').clientHeight;
    $("#DisplaySearchResult").css("height", calculatedHeight);
    $("#DisplaySearchResult").show();
}

function Clear() {
    $('#ReferenceNumberInput').val('');
    isOpened = true;
    MaximizeSearchResults();
    $("#DisplaySearchResult").hide();
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $("#ReportFilterForm").fadeIn("medium", function () {
            $("#ResultsIcon").attr("src", "apps/ctsVIP/Resources/Images/MaximizeSearchResults.png");
            //$("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
            ShowReportBlock();
        });
        isOpened = false;
    } else {
        $("#ReportFilterForm").fadeOut("medium", function () {
            $("#ResultsIcon").attr("src", "apps/ctsVIP/Resources/Images/MinimizeSearchResults.png");
            //$("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
            ShowReportBlock();
        });
        isOpened = true;
    }
}