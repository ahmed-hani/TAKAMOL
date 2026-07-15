﻿﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];

$(document).ready(function () {
   // ShowReportBlock();
    
    InitializeDatePicker('islamic', calendarLanguage);
    
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
    
    /*FillEntitiesCombos();
    FillPhysicalRecipient();*/
    
   // $("#DisplaySearchResult, .ShowHideIcon").hide();
});

function Clear() {
    $('#FromDueDateInput').val('');
    $('#ToDueDateInput').val('');
}

function Search() {
    $("#hidden_print").show();
    
    var fromDateHijri = $('#FromDueDateInput').val();
    var toDateHijri = $('#ToDueDateInput').val();
    
    if(!fromDateHijri && !toDateHijri)
    {
    	Alert(resources_FillSearchCriteria);
    	return;
    }
    
    var dateFilter = '';
    var fromDateGreg = '';
    if(fromDateHijri)
    {
    	fromDateGreg = convertDates('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0])
    }
    else
    {
    	var date = new Date();
    	fromDateGreg = date.getDate() + "/" + (date.getMonth() + 1) + "/" + date.getFullYear();
    }
    
    var toDateGreg = '';
    if(toDateHijri)
    {
    	toDateGreg = convertDates('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0])
    }
    else
    {
    	var date = new Date();
    	toDateGreg = date.getDate() + "/" + (date.getMonth() + 1) + "/" + date.getFullYear();
    }
    
    
    fromDateHijri = fromDateHijri.split("/")[2] + '-' + fromDateHijri.split("/")[1] + '-' + fromDateHijri.split("/")[0];
    toDateHijri = toDateHijri.split("/")[2] + '-' + toDateHijri.split("/")[1] + '-' + toDateHijri.split("/")[0];
    
    var date = new Date();
    var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
    var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
    res = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
    var sessionUser = $('#username').val();
    var sessionUserCode = $('#ContactGcIdHidden').val();
    var depName = document.getElementById("departmentName").value;

  //Print Reports
    $("#hidden_print").click(function(){ 
        /*window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  */
    	
		var folderId = '';
        var table = document.getElementById("grid_ifr").contentWindow.table;
        var selectedRows = table.rows('.selected').data();
	        
        if(selectedRows.length > 0)
        {
	        for(var i=0;i<selectedRows.length;i++)
	    	{
				if (folderId != '') {
					// This will be replaced by "," in server side. Workarround for a current bug
					folderId += "/COMMA/";
				}
				folderId += selectedRows[i].FOLDER_ID;
	    	}
    		  
	        var paramNames="currentHijriDate,currentGregDate,fullName,fromDateHijri,toDateHijri,folderIds";
	        var paramValues= res + "," + gregDate + "," + sessionUser+"," + fromDateHijri + "," + toDateHijri + "," + folderId;
	        var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=maktabKhas&paramNames="+paramNames+"&paramValues="+paramValues
	        window.open(url);
        }
        else
        {
        	Alert(resources_SelectAtLeastOneRow);
        }
     });
    
    var where = " to_date(CREATION_DATE, 'dd/MM/yyyy') between to_date('"+fromDateGreg+"','dd/MM/yyyy') and to_date('"+toDateGreg+"','dd/MM/yyyy')";
    
    document.getElementById('grid_ifr').name=where;
    var url = "GetCTSRecords?Template=apps/ctsc/templates/genericDataTable.html&NodeName=MAKTAB_KHAS_REPORT&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=false&disableHeaderWhere=true&OrderBy=reference_number asc&Where="+where;
    document.getElementById("grid_ifr").src=url
    GetHomeParentWindow(window).HideMask();
	  $("#DisplaySearchResult").show();
	  isOpened = false;
	  MaximizeSearchResults();
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
       // $('#DisplaySearchResult').css('height', 'calc(100% - 42px)');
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
       // $('#tb_Actions').css('display', 'none');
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
//    if ($("#MailDataTable").find("tr").length > 0) 
//    {
	    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
	    $("#DisplaySearchResult").css("height", calculatedHeight);
	    $("#DisplaySearchResult").show();
//    } 
//    else 
//    {
//    	
////        $("#DisplaySearchResult").hide();
//    }
}
function ToggleSearchResultsBlock() {
    if ($("#SearchDataTable").find("tr").length > 0) {
        if (isOpened) {
            //if ($(window).height() < 767) {
            //if (document.getElementById('div_TabsIframes').clientHeight > document.getElementById('TabbedForm').clientHeight) {
            //$("#TabbedForm").css("height", "calc(100% - 42px)");
            //$("#DisplaySearchResult").css("height", "42px");
            //$("#DisplaySearchResult > .inbox_Menu > .site-toolbar").hide();
            //$("#TabbedForm, #DisplaySearchResult").show();
            //isOpened = false;
            //} else {
            //$("#TabbedForm").css("height", "auto");
            $("#TabbedForm, #DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            //if (isDeliveryNoteSearch()) {
            //    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
            //    $("#DisplaySearchResult").css("height", calculatedHeight);
            //} else {
            $("#TabbedForm").css("height", "calc(100% - 42px)");
            $("#DisplaySearchResult").css("height", "42px");
            $("#DisplaySearchResult").hide();
            //};
            isOpened = false;
            //}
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
