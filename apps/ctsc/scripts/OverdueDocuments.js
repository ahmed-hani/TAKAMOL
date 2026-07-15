﻿﻿var Store = [];
var SelectedIndex;

$(document).ready(function () {
    ShowMask();
    ShowReportBlock();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AdvanceSearchInterface&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        FillEntitiesCombos(data);
        InitializeDatePicker(calendarType, calendarLanguage);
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
    $("#DisplaySearchResult, .ShowHideIcon").hide();
    
    //Print Reports
    $("#hidden_print").click(function(){ 
        window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  
        	  var paramNames="fromDate,toDate,structure";
            var paramValues=$('#FromDueDateInput').val().split("/").reverse().join("-")+","+$('#ToDueDateInput').val().split("/").reverse().join("-")+","+$('#StructureInputHidden').val();
            var url = "CTSC?C=showreport&UseFM=yes&output="+inputValue+"&SignatureInfo=false&UserInfo=false&ImagePath=true&code=overduedoc"+($("#LanguageHidden").val().toLowerCase()=="ar"?"AR":"")+"&paramNames="+paramNames+"&paramValues="+paramValues;
            window.open(url);
            //        alert("paramValues >>> "+paramValues);
//              	$.ajax({
//                    url: url
//                });
            
//            var iframReport = document.getElementById("ReportIframe");
            
//            iframReport.src = url;
        });
        });
});

function FillEntitiesCombos(result) {
	  var htmlStructures = "";
      htmlStructures += "<option value='0'> </option>";

	    var currentStructure = $.grep(result.Contacts, function (e) { return e.GctId == document.getElementById("StructureGcIdHidden").value; });
	    if (currentStructure.length > 0) {
	        var name = currentStructure[0].FullName;
	        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
	            name = currentStructure[0].FullNameAr;
	        }
	        htmlStructures += "<option value=" + currentStructure[0].GctId + ">" + name + "</option>";
	    }
	    $('#StructureInput').html(htmlStructures);
	    $('#StructureInput').scombobox({
	        beforeOpen: function () {
	            ScomboboxRelativeToParent(this);
	        }
	    });
	/* var currentStructure = $.grep(result.Contacts, function (e) { return e.GctId == document.getElementById("StructureGcIdHidden").value; });
    var structures = [];
    structures.push({ id: '0', text: " ", selected: true });
    if (currentStructure.length > 0) {
        var name = currentStructure[0].FullName;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            name = currentStructure[0].FullNameAr;
        }
        structures.push({ id: currentStructure[0].GctId, text: name });
    };
    $('#StructureInput').select2({
        data: structures
    });*/
}

function Clear() {
    $('#FromDueDateInput').val('');
    $('#ToDueDateInput').val('');
    $("#StructureInput").scombobox('val', '0');
    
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
