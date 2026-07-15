var Store = [];
var SelectedIndex;

$(document).ready(function () {
    GetHomeParentWindow(window).ShowMask();
    ShowReportBlock();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AdvanceSearchInterface&token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        FillEntitiesCombos(data);
        $('#UserInput').scombobox();
        FillUserCombos(data);
        FillPrivacyCombo();
        InitializeDatePicker(calendarType, calendarLanguage);
        FillPriorityCombo(data);
        GetHomeParentWindow(window).HideMask();
    }).fail(function (xhr) {
        GetHomeParentWindow(window).HideMask();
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
    $("#FromDateInput").attr("placeholder", resources_FromRegisterDate);
    $("#ToDateInput").attr("placeholder", resources_ToRegisterDate);
});

$(window).resize(function () {
    ShowReportBlock();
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

var allContacts = "";
function FillUserCombos(result) {
    var htmlContacts;
    var isDisabled;
    if (result == null) {
        htmlContacts = "";
        isDisabled = true;
    }
    else {
        allContacts = "";
        $('#UserInput').scombobox('toSelect');
        $('#UserInput').html('');
        htmlContacts = "<option value='0'>" + resources_SelectAUser + "</option>";
        var currentStructure = $.grep(result.Contacts, function (e) { return e.GctId == document.getElementById("StructureGcIdHidden").value; });
        if (currentStructure.length > 0) {
            for (var i = 0; i < result.Contacts.length ; i++) {
                if (result.Contacts[i].ForGrouping != "true" && result.Contacts[i].IsCustomStructure != "true" && result.Contacts[i].IsContact == "true"
                    && result.Contacts[i].ParentId == currentStructure[0].GctId) {
                    var name = result.Contacts[i].FullName;
                    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                        name = result.Contacts[i].FullNameAr;
                    }
                    var isSelected = "";
                    if (document.getElementById("UserInputHidden").value == result.Contacts[i].GctId) {
                        isSelected = "selected='selected'";
                    }
                    allContacts += result.Contacts[i].GctId + ",";
                    htmlContacts += "<option value='" + result.Contacts[i].GctId + "' " + isSelected + ">" + name + "</option>";
                }
            }
        }
        var isSelected = "";
        if (document.getElementById("UserInputHidden").value == document.getElementById("ContactGcIdHidden").value) {
            isSelected = "selected='selected'";
        }
        allContacts += document.getElementById("ContactGcIdHidden").value;
        htmlContacts += "<option value='" + document.getElementById("ContactGcIdHidden").value + "' " + isSelected + " >"+document.getElementById("username").value+"</option>";
        isDisabled = false;
    }
    $('#UserInput').html(htmlContacts);
    $('#UserInput').scombobox({
        placeholder: resources_SelectAUser,
        beforeOpen: function () {
            ScomboboxRelativeToParent(this);
        },
        disabled: isDisabled
    });
}

function FillPrivacyCombo() {
    var data = [{ "Value": 1, "Text": "Normal", "TextAr": "عادي" },
        { "Value": 2, "Text": "Confidential", "TextAr": "سري" },
        { "Value": 3, "Text": "High Confidential", "TextAr": "سري جدا" }];
    var htmlPrivacyType = "<option value='0'>" + resources_SelectPrivacyLevel + "</option>";
    for (var iPrivacyType = 0; iPrivacyType < data.length ; iPrivacyType++) {
        var type = data[iPrivacyType].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            type = data[iPrivacyType].TextAr;
        }
        var isSelected = "";
        if (document.getElementById("PrivacyInputHidden").value == data[iPrivacyType].Value) {
            isSelected = "selected='selected'";
        }
        htmlPrivacyType += "<option value=" + data[iPrivacyType].Value + " " + isSelected + ">" + type + "</option>";
    }
    $('#PrivacyTypeInput').html(htmlPrivacyType);
    $('#PrivacyTypeInput').scombobox({
        beforeOpen: function () {
            placeholder: resources_SelectPrivacyLevel,
            ScomboboxRelativeToParent(this);
        }
    });
}

function FillPriorityCombo(result) {
    var htmlPriority = "<option value='0'>" + resources_SelectPriorityLevel + "</option>";
    for (var iPriority = 0; iPriority < result.Priorties.length ; iPriority++) {
        var priority = result.Priorties[iPriority].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            priority = result.Priorties[iPriority].TextAr;
        }
        var isSelected = "";
        if (document.getElementById("PriorityInputHidden").value == result.Priorties[iPriority].Value) {
            isSelected = "selected='selected'";
        }
        htmlPriority += "<option value=" + result.Priorties[iPriority].Value + " " + isSelected + ">" + priority + "</option>";
    }
    $('#PriorityTypeInput').html(htmlPriority);
    $('#PriorityTypeInput').scombobox({
        placeholder: resources_SelectPriorityLevel,
        beforeOpen: function () {
            ScomboboxRelativeToParent(this);
        }
    });
}

function Clear() {
    $('#UserInput').scombobox('val', '0');
    $('#UserInputHidden').val('');
    $("#PriorityTypeInput").scombobox('val', '0');
    $('#PriorityInputHidden').val('');
    $("#PrivacyTypeInput").scombobox('val', '0');
    $('#PrivacyInputHidden').val('');
    $("#StructureInput").scombobox('val', '0');
    $('#StructureInputHidden').val('');
    $('#FromDateInput').val('');
    $('#ToDateInput').val('');
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $("#ReportFilterForm").fadeIn("fast", function () {
            ShowReportBlock();
            $("#ResultsIcon").attr("src", "../../Resources/Images/MaximizeSearchResults.png");
            $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
        });
        isOpened = false;
    } else {
        $("#ReportFilterForm").fadeOut("fast", function () {
            ShowReportBlock();
            $("#ResultsIcon").attr("src", "../../Resources/Images/MinimizeSearchResults.png");
            $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        });
        isOpened = true;
    }
}

function LoadReportIframe(IframeSrc) {
    document.getElementById("ReportIframe").src = window.location.href.substring(0, window.location.href.indexOf("Templates")) + IframeSrc;
    ShowReportBlock();
    MaximizeSearchResults();
    Clear();
}

function Search() {
    if ($('#FromDateInput').val() == '' && $('#ToDateInput').val() == ''
        && $('#UserInput').scombobox('val') == '0' && $('#UserInputHidden').val() == 0
        && $("#PriorityTypeInput").scombobox('val') == '0' && $('#PriorityInputHidden').val() == 0
        && $("#PrivacyTypeInput").scombobox('val') == '0' && $('#PrivacyInputHidden').val() == 0
        && $("#StructureInput").scombobox('val') == '0' && $('#StructureInputHidden').val() == 0) {
            Alert(resources_NoFieldsAreFilled);
    }
    else {
    if ($("#UserInput").scombobox('val') == '0') {
        $('#AllUsersGctId').val(allContacts);
    }
    if (CompareDates()) {
        document.getElementById("SearchButton").click();
    };
    }
    var iframReport = document.getElementById("ReportIframe");

    var paramNames="fromDate,toDate,structure,contact,priority,privacy";
  var paramValues=$('#FromDateInput').val().split("/").reverse().join("-")+","+$('#ToDateInput').val().split("/").reverse().join("-")+","+$('#StructureInputHidden').val()+","+$('#UserInputHidden').val()+","+$('#PriorityInputHidden').val()+","+$('#PrivacyInputHidden').val();
    var urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=true&code=CorrespondenceReport&paramNames="+paramNames+"&paramValues="+paramValues
    console.log(paramValues);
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

function SaveUserInput() {
    if (document.getElementById('UserInput').innerText == undefined || document.getElementById('UserInput').innerText == null) {
        $("#UserInputHidden").val(null);
    }
    else {
        $('#UserInputHidden').val($('#UserInput').scombobox('val'));
    }
}

function SavePriorityInput() {
    if (document.getElementById('PriorityTypeInput').innerText == undefined || document.getElementById('PriorityTypeInput').innerText == null) {
        $("#PriorityInputHidden").val(null);
    }
    else {
        $('#PriorityInputHidden').val($('#PriorityTypeInput').scombobox('val'));
    }
}

function SavePrivacyInput() {
    if (document.getElementById('PrivacyTypeInput').innerText == undefined || document.getElementById('PrivacyTypeInput').innerText == null) {
        $("#PrivacyInputHidden").val(null);
    }
    else {
        $('#PrivacyInputHidden').val($('#PrivacyTypeInput').scombobox('val'));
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