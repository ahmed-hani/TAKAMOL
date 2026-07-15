/**
 * 
 */

$(document).ready(function () {
	var Store = [];
	var departments = [];
	var SelectedIndex;
	var htmlCategory 		= "";
	ShowReportBlock();
    var lang = $("#LanguageHidden").val();
    InitializeDatePicker(calendarType, calendarLanguage);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getallroles'
    }).then(function (result) {
    	departments.push({ id: '0', text: " ", selected: true });
    	htmlCategory += "<option value=" + 0 + " selected>" + resources_All + "</option>";
        for (var i = 0; i < result.length; i++) {
        	if(result[i].Code > 100)
        	{
        		if(lang=="AR")
            		htmlCategory += "<option value=" + result[i].Code + ">" + result[i].FullNameAr + "</option>";
            	else
            		htmlCategory += "<option value=" + result[i].Code + ">" + result[i].FullName + "</option>";
        	}
        }
        
        
        $('#DepartmentInput').html(htmlCategory);
        $("#DepartmentInput").scombobox({
            /*data: categoriesArr,*/
            sort: false,
            sortAsc: false,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
        
    });
    
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
})

function Clear() {
    $('#FromDateInput').val('');
    /*$('#UserInputHidden').val('0');*/
   /* $("#UserInput").scombobox('val', 'All');*/
    $('#ToDateInput').val('');
    Search();
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $(".SearchForm").show();
        $(".SearchForm").slideDown("medium");
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/up.png");
        $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
        ShowReportBlock();
        isOpened = false;
    } else {
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/down.png");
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

function ViewChart()
{
	
	if($('#FromDateInput').val() == '' || $('#ToDateInput').val() == '')
	{
		Alert(resources_FillMandatoryFields);
		return;
	}
	
	CompareDates();
    /*window.parent.selectPrompt(resources_ChooseFileFormat, "", function (inputValue) {*/
    	 var link 			= $('#projectPath').val();
    	 var username		=  $('#ContactGcIdHidden').val();
    	 var departmentId 	= $('#DepartmentInput').scombobox('val');
    	 var status		 	= document.getElementById('statusInput').value;
    	 
    	 var type =document.getElementById('categoriesInput').value;
    	 
    	 if(departmentId == '0')
    	 {
    		 Alert(resources_ViewChartAllDeps);
    		 return;
    	 }
    	 
    	 var paramNames="roleName,fromDate,toDate,userName,type,status";
         var paramValues=departmentId+","+$("#FromDateInput").val()+","+$("#ToDateInput").val()+","+username+","+type+","+status;
         
 	    var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=ChartForAdmin&paramNames="+paramNames+"&paramValues="+paramValues
 	        window.open(url);
    /*});*/

}



function Print()
{
	if($('#FromDateInput').val() == '' || $('#ToDateInput').val() == '')
	{
		Alert(resources_FillMandatoryFields);
		return;
	}
	CompareDates();
    /*window.parent.selectPrompt(resources_ChooseFileFormat, "", function (inputValue) {*/
    	 var link 			= $('#projectPath').val();
    	 var username		=  $('#ContactGcIdHidden').val();
    	 var departmentId 	= $('#DepartmentInput').scombobox('val');
    	 var status		 	= document.getElementById('statusInput').value;
    	 
    	 var type =document.getElementById('categoriesInput').value;
    	 
    	 var roles = "";
    	 if(departmentId == '0')
    	 {
//    		 for(i = 1; i < $('#DepartmentInput option').length; i++) {
//    			 if(roles.length != 0)
//    			 {
//    				 roles += "/COMMA/";
//    			 }
//    			 roles += $('#DepartmentInput option')[i].value;
//    		 }
//    		 roles = "(" + roles + ")";
    		 roles = " ";
    	 }
    	 else
    	 {
    		 roles = " WHERE dkey in(" + departmentId + ")";
    	 }
        var paramNames="roles,fromDate,toDate,userName,type,status";
        var paramValues=roles+","+$("#FromDateInput").val()+","+$("#ToDateInput").val()+","+username+","+type+","+status;
        
        var reportName = 'DepTransfersForAdmin';
            if($("#LanguageHidden").val() == 'EN')
           	{
           	 	reportName += '_EN';
           	}
	    var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames="+paramNames+"&paramValues="+paramValues
	        window.open(url);
    /*});*/
}

function ShowReportBlock() {
    var calculatedHeight = document.getElementById('FullReportBlock').clientHeight - document.getElementById('SearchForm').clientHeight;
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
    if ($('#FromDateInput').val() != '') {
        var gregorianFromDate = null;
        var fromDate = null;
        try {
        	
        	gregorianFromDate = convertDates(calendarType, 'gregorian', $("#FromDateInput").val().split("/")[2], $("#FromDateInput").val().split("/")[1], $("#FromDateInput").val().split("/")[0]);
            fromDate = new Date(gregorianFromDate.split("/")[2], gregorianFromDate.split("/")[1] * 1 - 1, gregorianFromDate.split("/")[0]);
            fromDate.setDate(fromDate.getDate());
            var fromDateCompare = fromDate;
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
    }
    if ($('#ToDateInput').val() != '') {
        var gregorianToDate = null;
        var toDate = null;
        try {
        	
        	gregorianToDate = convertDates(calendarType, 'gregorian', $("#ToDateInput").val().split("/")[2], $("#ToDateInput").val().split("/")[1], $("#ToDateInput").val().split("/")[0]);
            toDate = new Date(gregorianToDate.split("/")[2], gregorianToDate.split("/")[1] * 1 - 1, gregorianToDate.split("/")[0]);
            toDate.setDate(toDate.getDate());
            var toDateCompare = toDate;

            if (toDateCompare < fromDateCompare) {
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
