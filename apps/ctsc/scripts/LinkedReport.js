$(document).ready(function () {
	var Store = [];
	var SelectedIndex;
   /* ShowReportBlock();*/
    
//    InitializeDatePicker('islamic', calendarLanguage);
    InitializeForm();
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
})

function InitializeForm()
{
	var date = new Date();
	var currentHijriDate = gregorianHijriConvert( date.getDate(),date.getMonth(), date.getFullYear());
	var currentYear = currentHijriDate.year;
	$('#YearInput').val(currentYear);
	
}

function Clear() {
//    $('#FromDateInput').val('');
//    $('#ToDateInput').val('');
//    $('#FromRefInput').val('');
//    $('#ToRefInput').val('');
}

function LoadReportIframe(IframeSrc) {
    document.getElementById("ReportIframe").src = window.location.href.substring(0, window.location.href.indexOf("ReportForms")) + IframeSrc;
}

function Search() {
    
	if(selectedYear != "")
	{
		$("#hidden_print").show();
	    
	    var sessionUser = $('#username').val();
	    var sessionUserCode = $('#ContactGcIdHidden').val();
	    var departments 	= document.getElementById("userDepartments").value;
	    
	    var selectedYear = $('#YearInput').val();
	    
//	    var whereStatement = ' year = ' + selectedYear;
	    var whereStatement = '';
		if ($('#ReferenceNumberInput').val().trim() != '' && $('#YearInput').val().trim() != '') {
			searchedRefNb = $('#YearInput').val().trim() +'/%'+$('#ReferenceNumberInput').val().trim();
			whereStatement = "  REFERENCE_NUMBER like '" + searchedRefNb + "%'";
		}
		if ($('#LabelInput').val().trim() != '') {
			if (whereStatement != '') {
				whereStatement += " and  LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
			} else {
				whereStatement = "LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
			}
		}
		
		if($('#YearInput').val().trim() !=""){
			if (whereStatement != '') {
				whereStatement += " and YEAR = " + $('#YearInput').val().trim() + " ";
			} else {
				whereStatement = " YEAR = " + $('#YearInput').val().trim() + " ";
			}
		}
		
		
	    if ($('#ExReferenceNumberInput').val() != '') {
	        if (whereStatement != '') {
	        	whereStatement += " and  EXTERNAL_REFERENCE like '%" + $('#ExReferenceNumberInput').val() + "%'";
	        } else {
	        	whereStatement = "EXTERNAL_REFERENCE like '%" + $('#ExReferenceNumberInput').val() + "%'";
	        }
	    }		
		
	    var where = whereStatement;
//	    where = " 1=1 ";
	    
	    $("#hidden_print").click(function(){
	        var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
	        res = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	        var sessionUser = $('#username').val();
		    var sessionUserCode = $('#ContactGcIdHidden').val();
		    var depName = document.getElementById("departmentName").value;
		    
		    var whereReportStr = '';
			if ($('#ReferenceNumberInput').val().trim() != '' && $('#YearInput').val().trim() != '') {
				searchedRefNb = $('#YearInput').val().trim() +'/%'+$('#ReferenceNumberInput').val().trim();
				whereReportStr = "  REFERENCE_NUMBER like '" + searchedRefNb + "%'";
			}
			if ($('#LabelInput').val().trim() != '') {
				if (whereReportStr != '') {
					whereReportStr += " and  LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
				} else {
					whereReportStr = "LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
				}
			}
			
			if($('#YearInput').val().trim() !=""){
				if (whereReportStr != '') {
					whereReportStr += " and YEAR = " + $('#YearInput').val().trim() + " ";
				} else {
					whereReportStr = " YEAR = " + $('#YearInput').val().trim() + " ";
				}
			}
			
			
		    if ($('#ExReferenceNumberInput').val() != '') {
		        if (whereReportStr != '') {
		        	whereReportStr += " and  EXTERNAL_REFERENCE like '%" + $('#ExReferenceNumberInput').val() + "%'";
		        } else {
		        	whereReportStr = "EXTERNAL_REFERENCE like '%" + $('#ExReferenceNumberInput').val() + "%'";
		        }
		    }	
//		    whereReportStr = "1 = 1";
		    
    		var reportWhere = "";
    		if (whereReportStr != "")
    			reportWhere = " and " + whereReportStr ;

	        var paramNames="link,currentHijriDate,currentGregDate,fullname,depName,where";
	        var paramValues= "" + "," + res + "," + gregDate + "," + sessionUser+","+depName+","+reportWhere;
	        var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=LinkedReport&paramNames="+paramNames+"&paramValues="+paramValues

	        window.open(url);
	    });
	    
	    document.getElementById('grid_ifr').name=where;
	    var url = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName=CTS_FOLDLINK_REPORT&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=false&Where="+where;
	    document.getElementById("grid_ifr").src=url;//CTS_FOLDLINK_V
	    
	    GetHomeParentWindow(window).HideMask();
      $("#DisplaySearchResult").show();
      isOpened = false;
      MaximizeSearchResults();
	}
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
        $('#tb_Actions').css('display', 'block');
        $('#FullSearchPage').css('height', 'calc(100% - 42px)');
        $('#SearchDataTable_wrapper').css('height', 'calc(100% - 22px)');
        $('.TabbedForm').css('display', 'block');
        $('.TabbedForm').css('height', '91%');
        $('#site-toolbarId').css('display', 'none');
        $("#div_TabsIframes").slideDown("medium", function () {
            ShowSearchResultsBlock();
        });
        $("#ResultsIcon").addClass("icon-maximizeSearch");
        $("#ResultsIcon").removeClass("icon-minimizeSearch");
        $("#ResultsIcon").parent().addClass("Alone");
        $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);

        isOpened = false;
    } else {
    	$("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        $('#DisplaySearchResult').css('height', '100%');
        $('#FullSearchPage').css('height', '100%');
        $('#SearchDataTable_wrapper').css('height', 'calc(100% - 2px)');
        $('.TabbedForm').css('display', 'none');
        $("#div_TabsIframes").slideUp("medium", function () {
            ShowSearchResultsBlock();
        });
        $("#ResultsIcon").removeClass("icon-maximizeSearch");
        $("#ResultsIcon").addClass("icon-minimizeSearch");
        $("#ResultsIcon").parent().removeClass("Alone");
        $('#site-toolbarId').css('display', 'block');
        $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        isOpened = true;
    }
}

function ShowSearchResultsBlock() {
    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
    $("#DisplaySearchResult").css("height", calculatedHeight);
    $("#DisplaySearchResult").show();
}
function ToggleSearchResultsBlock() {
    if ($("#SearchDataTable").find("tr").length > 0) {
        if (isOpened) {
            $("#TabbedForm, #DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            $("#TabbedForm").css("height", "calc(100% - 42px)");
            $("#DisplaySearchResult").css("height", "42px");
            $("#DisplaySearchResult").hide();
            isOpened = false;
        } else {
            $("#DisplaySearchResult").css("height", "100%");
            $("#DisplaySearchResult #tb_GridActions #site-toolbarId").show();
            $("#DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            $("#TabbedForm").hide();
            isOpened = true;
        }
    } else {
        $("#TabbedForm").css("height", "100%");
        $("#TabbedForm").show();
        $("#DisplaySearchResult").hide();
        isOpened = false;
    }
}