﻿﻿var Store = [];
var SelectedIndex;
var reportCode = "";

$(document).ready(function () {
    ShowMask();
    ShowReportBlock();
    //Initialize Calendars
    InitializeDatePicker(calendarType, calendarLanguage);
    HideMask();
    reportCode =  GetQueryString("code", "");
    
    setTimeout(function () { $("#StructureInput").focus(); }, 300);
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
    $("#DisplaySearchResult, .ShowHideIcon").hide();

});


/**
 * JMS
 * This method is to fill the dynamic parameters values and names required for the report
 */
function ShowJasperReport_fillDynamicParamNamesAndValues()
{
	 var paramNames = "";
     var paramValues = "";
     var dateFieldsExist = "false";
     
	for (var i = 0; i < reportParamsList.length ; i++) 
	{
		paramNames += reportParamsList[i].paramName+",";
		
		if(reportParamsList[i].paramType == "Date")
		{
			dateFieldsExist = "true";
			//paramValues += $('#'+reportParamsList[i].paramId).val().split("/").reverse().join("-")+",";
			paramValues += $('#'+reportParamsList[i].paramId).val().split("/").join("-")+",";
		
		}
		else if(reportParamsList[i].paramType == "String" ||  reportParamsList[i].paramType == "Integer")
		{
			if(reportParamsList[i].paramDescription == "combo")
			{
				
				paramValues += $('#'+reportParamsList[i].paramId).select2().val()+",";
			}
			else
			{
				paramValues += $('#'+reportParamsList[i].paramId).val()+",";
				
			}
			
		}
	}
	//these methods (repolace()) are for replacing the first and last comma from the string
	paramNames = paramNames.replace(/^,|,$/g,'');
	paramValues =paramValues.replace(/^,|,$/g,'');
	
	$("#paramNames").val(paramNames);
	$("#paramValues").val(paramValues);
	$("#dateFieldsExist").val(dateFieldsExist);
	
}


//Print Reports
$("#hidden_print").click(function(){ 
    window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  
    	
    	var dateFieldsExist = false;
        $("#hidden_print").show();
        
        var paramNames = "";
        var paramValues = "";
        
        ShowJasperReport_fillDynamicParamNamesAndValues();
        
        if(!isEmptyOrNull($("#paramNames").val()) && !isEmptyOrNull($("#paramValues").val()))
        {
        	paramNames =$("#paramNames").val();
            paramValues=$("#paramValues").val();
        }
    	var url = "CTSC?C=showreport&UseFM=yes&output="+inputValue+"&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportCode+"&paramNames="+paramNames+"&paramValues="+paramValues;
        window.open(url);
       /*$.ajax({
              url: url
            });
        
        var iframReport = document.getElementById("ReportIframe");
        
       	iframReport.src = url;*/
    });
    });
//Print Reports


function Clear() {
	for (var i = 0; i < reportParamsList.length ; i++) 
	{
		if(reportParamsList[i].paramType == "Date" ||  reportParamsList[i].paramType == "Integer")
		{
			$('#'+reportParamsList[i].paramId).val('');
		
		}
		else if(reportParamsList[i].paramType == "String" )
		{
			if(reportParamsList[i].paramDescription == "combo")
			{
				$('#'+reportParamsList[i].paramId).select2().val('').trigger('change');
			}
			else
			{
				$('#'+reportParamsList[i].paramId).val('');
			}
			
		}
	}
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
    
    $("#hidden_print").show();

    var paramNames="";
    var paramValues="";
    var dateFieldsExist = "";
    
    ShowJasperReport_fillDynamicParamNamesAndValues();
	
    if(!isEmptyOrNull($("#paramNames").val()) && !isEmptyOrNull($("#paramValues").val()))
    {
    	paramNames =$("#paramNames").val();
        paramValues=$("#paramValues").val();
        dateFieldsExist = $("#dateFieldsExist").val();
    }
    
    
	if(dateFieldsExist == "true")
	{
		//CompareDates()
	  /*if (CompareDates()) {
	        //document.getElementById("SaveButton").click();
	        MaximizeSearchResults();
	    };*/
		MaximizeSearchResults();
	}
	else
	{
		 MaximizeSearchResults();
	}
	
    var url = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportCode+"&paramNames="+paramNames+"&paramValues="+paramValues;

      var iframReport = document.getElementById("ReportIframe");
      iframReport.src = url;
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

/**
 * JMS
 * @param comboId
 * @returns
 */
function ShowJasperReport_fillDynamicCombo(comboId)
{
	var displayField = "";
	var valueField = "";
	var dBName = "";
	var tableName = "";
	
	//search for properties related to the selected comboId
	for (var i = 0; i < reportPropertiesList.length ; i++) 
	{
		if(comboId == reportPropertiesList[i].comboId)
		{
			displayField = reportPropertiesList[i].DisplayField;
			valueField = reportPropertiesList[i].ValueField;
			dBName = reportPropertiesList[i].DBName;
			tableName = reportPropertiesList[i].TableName;
			
			break;
		}
	}
	$.ajax({
    	///cmd_getcombodata
		url: document.getElementById("ActionsUrlHidden").value + 'getcombodata&DisplayField='+ displayField+"&ValueField="+valueField+"&DBName="+dBName+"&TableName="+tableName
    }).then(function (data) {
    	ShowJasperReport_fillComboWithData(data,comboId);
    	 $("#"+comboId).select2('open');
        HideMask();
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
	
}

/**
 * 
 * @param result
 * @returns
 */
function ShowJasperReport_fillComboWithData(result,comboId) {
	 var dynamicComboArr = [];
	    dynamicComboArr.push({ id: '0', text: " ", selected: true });
	    if(result!=null)
	    {
	    	   for (var i = 0; i < result.length ; i++) {
	   	        var displayField = result[i].displayField;
	   	        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
	   	            displayField = result[i].displayField;
	   	        }
	   	        dynamicComboArr.push({ id: result[i].valueField, text: displayField });
	   	    };
	    }
	    $('#'+comboId).select2({
	        data: dynamicComboArr
	    });
}