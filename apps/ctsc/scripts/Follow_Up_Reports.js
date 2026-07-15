﻿﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];

$(document).ready(function () {
    ShowReportBlock();
	debugger;
    $('#cmbToTransfer').hide();
	$('#StructureInput').hide();
	$('#CorrespondenceCategory').hide();
    InitializeDatePicker('islamic', calendarLanguage);
    debugger
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
    
    /*FillEntitiesCombos();
    FillPhysicalRecipient();*/
    
    var type = [];
    type.push({ id: '0', text: resources_NewForAcceptence , selected: true });
    type.push({ id: '1', text: resources_InProcessIncoming });
    type.push({ id: '2', text: resources_InProcessInternal });
    type.push({ id: '3', text: resources_InProcessOutgoing });
    type.push({ id: '4', text: resources_FollowUp_Completed });
     $('#TypeInput').select2({
        data: type
    });
     
     
	  var typescategory = [];
      
	  typescategory.push({ id: '4', text: resources_followup_individuals });
	  typescategory.push({ id: '5', text: resources_followup_compancies });
	  typescategory.push({ id: '6', text: resources_followup_Diwan });
	  typescategory.push({ id: '7', text: resources_followup_fasad });
	  typescategory.push({ id: '8', text: resources_followup_moarkba });
	  typescategory.push({ id: '9', text: resources_followup_takeak });
	  typescategory.push({ id: '1', text: resources_followup_takhsees_araadi });
	  typescategory.push({ id: '2', text: resources_followup_monah });
	  // type.push({ id: '3', text: resources_followup_all, selected: true });
	  
	$('#TypeInputcategory').select2({
		data : typescategory
	});
	
	/*
	     var typees = [];
    typees.push({ id: '0', text: resources_General  , selected: true});
    typees.push({ id: '1', text: resources_Incoming });
    typees.push({ id: '2', text: resources_Internal });
    typees.push({ id: '3', text: resources_Outgoing });
      $('#CorrespondenceCategory').select2({
        data: typees
    });
	
	// FillExternalCombo();
	 //    FillEntitiesCombos();
    debugger;
	
    */
    $("#DisplaySearchResult, .ShowHideIcon").hide();
     $('#cmbToTransfer').hide();
	$('#StructureInput').hide();
	$('#CorrespondenceCategory').hide();
    //Print Reports
    $("#hidden_print").click(function(){ 
        /*window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  */
        	
    	var fromDateHijri = $('#FromDueDateInput').val();
	    var toDateHijri = $('#ToDueDateInput').val();
	    
	    var dateFilter = '';
	    var fromDateGreg = '';
	    if(fromDateHijri)
	    {
	    	fromDateGreg = convertDates('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0])
	    }
	    
	    var toDateGreg = '';
	    if(toDateHijri)
	    {
	    	toDateGreg = convertDates('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0])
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
		    
		    var reportName = 'followup-fallow_acc';
			  var type =$('#TypeInput').val()
		    if ($('#TypeInput').val() =='0')
		    {
		    	reportName = 'followup-fallow_acc';
		    }
			 if ($('#TypeInput').val() =='1')
		    {
		    	reportName = 'followup-InProcessIncoming';
		    }
			if ($('#TypeInput').val() =='2')
		    {
		    	reportName = 'followup-InProcessInternal';
		    }
			if ($('#TypeInput').val() =='3')
		    {
		    	reportName = 'followup-InProcessOutgoing';
		    }
			if ($('#TypeInput').val() =='4')
		    {
		    	reportName = 'followup-fallow_Done';
		    }
			debugger;
			  type = $('#TypeInputcategory').val();
			var Category = resources_followup_takhsees_araadi;
			switch (type) {
			case '1':
				Category = resources_followup_takhsees_araadi;
				break;
			case '2':
				Category = resources_followup_monah;
				break;
			case '3':
				Category = resources_followup_all;
				break;
			case '4':
				Category = resources_followup_individuals;
				break;
			case '5':
				Category = resources_followup_compancies;
				break;
			case '7':
				Category = resources_followup_fasad;
				break;
			case '8':
				Category = resources_followup_moarkba;
				break;
			case '9':
				Category = resources_followup_takeak;
				break;
			default:
				Category = resources_followup_Diwan;
			}
			debugger;			
		    debugger
            var paramNames="currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,Fallowup_Category,Category";
	        var paramValues= res + "," + gregDate + "," + sessionUser+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri + "," + type + "," + Category ;;
	        var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="+paramNames+"&paramValues="+paramValues
	        window.open(url);
        });
});

function FillPhysicalRecipient(index)
{
	$('#cmbPhysicalRecipient').select2({
		data: []
	});
	$('#cmbPhysicalRecipient').select2({
		minimumInputLength: 2,
		placeholder: PhysicalRecipientHolder ,
		dir: "rtl",
		ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
			url: document.getElementById("ActionsUrlHidden").value + 'physicalrecipient',
			params: { contentType: 'application/json; charset=utf-8' },
			dataType: 'json',
			type:'POST',
			delay: 250,
			data: function (params) {
				var query = {
						search: params.term,
						page: params.page || 1
				} // Query parameters will be ?search=[term]&page=[page]
				return query;
			},
			processResults: function (result) { // parse the results into the format expected by Select2.
				// since we are using custom formatting functions we do not need to alter the remote JSON data
//            	transfersContacts.push({ id: '0', text: " ", selected: true });
				// bea - issue m225 ->
				physicalRecipient = [];
				// bea - issue m225 <-
				for (var i = 0; i < result.length ; i++) {
					physicalRecipient.push({ id: result[i].Value, text: result[i].Text});
				}
				return { results: physicalRecipient };
			},
			cache: true
		}
	});
}

function FillExternalCombo() {
	debugger;
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
    	sendingURL += 'externalorganizations';
    sendingURL += '&token=' + document.getElementById("TokenHidden").value;

    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbToTransfer').select2({
        data: []
    });

    $('#cmbToTransfer').select2({
    	minimumInputLength: 2,
        placeholder: TransferSearchStruCont ,
        dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: sendingURL,
            params: { contentType: 'application/json; charset=utf-8' },
            dataType: 'json',
            type:'POST',
            delay: 250,
            data: function (params) {
                var query = {
                  search: params.term,
                  page: params.page || 1
                } // Query parameters will be ?search=[term]&page=[page]
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
                // since we are using custom formatting functions we do not need to alter the remote JSON data
            	transfersToContacts = [];
            	transfersToContacts.push({ id: '0', text: " ", selected: true });
                for (var i = 0; i < result.length ; i++) {
                	transfersToContacts.push({ id: result[i].id, text: result[i].name + " - " + result[i].id  , isExternal: result[i].isExternal.toString()});
                }
                return { results: transfersToContacts };
            },
            cache: true
        }
    });
}

function FillEntitiesCombos() {
	
	var departments = document.getElementById("userDepartments").value;
	var depArray  = departments.split(",");
	var url = document.getElementById("ActionsUrlHidden").value;
	url += 'addressbookinternalstructureswithagencies';
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#StructureInput').select2({
        data: []
    });
    $('#StructureInput').select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStruCont ,
        dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: url,
            params: { contentType: 'application/json; charset=utf-8' },
            dataType: 'json',
            type:'POST',
            delay: 250,
            data: function (params) {
                var query = {
                  search: params.term,
                  page: params.page || 1
                } // Query parameters will be ?search=[term]&page=[page]
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
                // since we are using custom formatting functions we do not need to alter the remote JSON data
//            	transfersContacts.push({ id: '0', text: " ", selected: true });
                // bea - issue m225 ->
            	transfersContacts = [];
        		var delegationGctId = GetQueryString('delegationGctId');
        		// bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
                	var name = result[i].FullName;
	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
	                    name = result[i].FullNameAr;
	                }
	                
	                if(depArray.indexOf("'" + result[i].roleNumber + "'") > -1)
	                {
	                	transfersContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber });
	                }
                }
            	
                return { results: transfersContacts };
            },
            cache: true
        }
    });
}

function Clear() {
    $('#FromDueDateInput').val('');
    $('#ToDueDateInput').val('');
    
    $("#StructureInput").val('').trigger('change');
    $("#cmbPhysicalRecipient").val('').trigger('change');
        $("#cmbToTransfer").val('').trigger('change');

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
