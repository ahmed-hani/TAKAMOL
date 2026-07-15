var Store = [];
var SelectedIndex;

$(document).ready(function () {
    //ShowMask();
    ShowReportBlock();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AdvanceSearchInterface&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        FillEntitiesCombos(data);
        InitializeDatePicker(calendarType, calendarLanguage);
        //HideMask();
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        //HideMask();
    });
    setTimeout(function () { $("#StructureInput").focus(); }, 300);
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });

});

function FillEntitiesCombos(result) {
    var htmlStructures = "";
    var currentStructure = $.grep(result.Contacts, function (e) { return e.GctId == document.getElementById("StructureGcIdHidden").value; });
    if (currentStructure.length > 0) {
        var name = currentStructure[0].FullName;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            name = currentStructure[0].FullNameAr;
        }
        htmlStructures += "<option value='0'>" + resources_SelectAStructure + "</option><option value=" + currentStructure[0].GctId + ">" + name + "</option>";
    }
    $('#StructureInput').html(htmlStructures);
    $('#StructureInput').scombobox({
        placeholder: resources_SelectAStructure,
        beforeOpen: function () {
            ScomboboxRelativeToParent(this);
        }
        //mode: 'checkboxes'
    });
    $('#StructureInput').scombobox('change', function () {
        FillUserCombos(result);
    });
}

function Clear() {
    $('#StructureInput').scombobox('val', '0');
    $('#StructureInputHidden').val('');
    $('#FromDateInput').val('');
    $('#ToDateInput').val('');
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $("#ReportFilterForm").fadeIn("medium", function () {
            $("#ResultsIcon").attr("src", "apps/ctsVIP/Resources/Images/MaximizeSearchResults.png");
            $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
            ShowReportBlock();
        });
        isOpened = false;
    } else {
        $("#ReportFilterForm").fadeOut("medium", function () {
            $("#ResultsIcon").attr("src", "apps/ctsVIP/Resources/Images/MinimizeSearchResults.png");
            $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
            ShowReportBlock();
        });
        isOpened = true;
    }
}

function Search() {
    if (CompareDates()) {
        document.getElementById("SearchButton").click();
        
    };
    var iframReport = document.getElementById("ReportIframe");


    var paramNames="fromDate,toDate,structure";
    var paramValues=$('#FromDateInput').val().split("/").reverse().join("-")+","+$('#ToDateInput').val().split("/").reverse().join("-")+","+$('#StructureInputHidden').val();
      var urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=true&code=overduedoc&paramNames="+paramNames+"&paramValues="+paramValues
      
      iframReport.src = urltemp;
}

function ShowReportBlock() {
    var calculatedHeight = document.getElementById('ReportForm').clientHeight - document.getElementById('ReportFilterForm').clientHeight;
    $("#DisplaySearchResult").css("height", calculatedHeight);
    $("#DisplaySearchResult").show();
}

function SaveStructureInput() {
    if (document.getElementById('StructureInput').innerText == undefined || document.getElementById('StructureInput').innerText == null) {
        $("#StructureInputHidden").val(null);
    }
    else {
        $('#StructureInputHidden').val($('#StructureInput').scombobox('val'));
    }
}

function CompareDates() {
    var fromDateCompare = null;
    if ($('#FromDateInput').val() != '') {
        var gregorianDate = null;
        var fromDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#FromDateInput").val().split("/")[2], $("#FromDateInput").val().split("/")[1], $("#FromDateInput").val().split("/")[0])
            fromDateCompare = gregorianDate;
            fromDate = gregorianDate.split("/")[1] + '/' + gregorianDate.split("/")[0] + '/' + gregorianDate.split("/")[2];
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
    }
    if ($('#ToDateInput').val() != '') {
        var gregorianDate = null;
        var toDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#ToDateInput").val().split("/")[2], $("#ToDateInput").val().split("/")[1], $("#ToDateInput").val().split("/")[0])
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

function ScomboboxRelativeToParent(ComboItem) {
    $(".scombobox").scombobox('close');
    var scomboboxWidth = ComboItem[0].clientWidth;
    var scomboboxOffset = $(ComboItem).offset();
    $(ComboItem).find("div.scombobox-list").css("width", scomboboxWidth);

    if (($(ComboItem).closest('form')[0].clientHeight - ($(ComboItem).offset().top + $(ComboItem)[0].clientHeight)) > $(ComboItem).children("div.scombobox-list").height()) {
        $(ComboItem).find("div.scombobox-list").css("top", scomboboxOffset.top + 30);
        $(ComboItem).find("div.scombobox-list").css("bottom", "auto");
    }
    else {
        $(ComboItem).find("div.scombobox-list").css("bottom", $(ComboItem).closest('form')[0].clientHeight - $(ComboItem).offset().top);
        $(ComboItem).find("div.scombobox-list").css("top", "auto");
    }
}
