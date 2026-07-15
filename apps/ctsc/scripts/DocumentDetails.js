$(document).ready(function () {
    ShowMask();
    ShowReportBlock();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AdvanceSearchInterface?token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        HideMask();
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    setTimeout(function () { $("#StructureInput").focus(); }, 300);
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });

    $("#DisplaySearchResult").hide();
})

function Clear() {
    $('#ReferenceNumberInput').val('');

    isOpened = true;
    MaximizeSearchResults();
    $("#DisplaySearchResult").hide();
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $(".SearchForm").show();
        $(".SearchForm").slideDown("medium");
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/MaximizeSearchResults.png");
        $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
        ShowReportBlock();
        isOpened = false;
    } else {
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/MinimizeSearchResults.png");
        $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        $(".SearchForm").slideUp("medium");
        $(".SearchForm").hide();
        ShowReportBlock();
        isOpened = true;
    }
}

function LoadReportIframe(IframeSrc) {
    document.getElementById("ReportIframe").src = window.location.href.substring(0, window.location.href.indexOf("ReportForms")) + IframeSrc;
}

function Search() {
    if ($('#ReferenceNumberInput').val() === '') {
        Alert(resources_EnterReferenceNumber);
        return false;
    }
    $("#DisplaySearchResult").show();
    document.getElementById('SaveButton').click();
    
    $("#hidden_print").show();
    
    
    $("#hidden_print").click(function(){ 
    		 
    	
    window.parent.selectPrompt(resources_ChooseFileFormat, "", function (inputValue) {  
    	 var paramNames="folderCode";
         var paramValues=$('#ReferenceNumberInput').val();
         var url = "CTSC?C=showreport&UseFM=yes&output="+inputValue+"&SignatureInfo=false&UserInfo=false&ImagePath=true&code=DocumentDetails&paramNames="+paramNames+"&paramValues="+paramValues
          
          	$.ajax({
                url: url
            });
    });
    });
    var iframReport = document.getElementById("ReportIframe");

      var paramNames="folderCode";
      var paramValues=$('#ReferenceNumberInput').val();
     var 	urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=true&code=DocumentDetails&paramNames="+paramNames+"&paramValues="+paramValues
      iframReport.src = urltemp;
      
      
      
}

function SearchKeyPress(event) {

    //if (event.which == 13) {
    //    Search();
    //    event.stopPropagation();
    //    event.preventDefault();
    //}
}

function ShowReportBlock() {
    $('#ReportIframe').contents().find('body').find('form').css('overflow', 'auto');
    var calculatedHeight = document.getElementById('FullReportBlock').clientHeight - document.getElementById('SearchForm').clientHeight;
    $("#DisplaySearchResult").css("height", calculatedHeight);
    $("#DisplaySearchResult").show();
}