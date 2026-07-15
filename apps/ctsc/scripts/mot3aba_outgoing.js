﻿﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];

$(document).ready(function () {
    ShowReportBlock();
    
    InitializeDatePicker('islamic', calendarLanguage);
    
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
       var typees = [];
    typees.push({ id: '0', text: resources_INCOME_DOC  , selected: true});
    typees.push({ id: '1', text: resources_INCOME_AGENCE });
    typees.push({ id: '2', text: resources_INCOME_EXT });
    typees.push({ id: '3', text: resources_OUTGOING_EXT });
    typees.push({ id: '4', text: resources_TRansform_Total });
      $('#TypesInputDOC').select2({
        data: typees
    });
	
	     var type = [];
    type.push({ id: '0', text: ReportType_all  , selected: true});
    type.push({ id: '1', text: resources_Privacy_usual   });
    type.push({ id: '2', text: resources_Privacy_secret });
     $('#TypeInput').select2({
        data: type
    });
    
     FillExternalCombo();
	    FillEntitiesCombos();
    debugger;
    $("#DisplaySearchResult, .ShowHideIcon").hide();
    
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
	    debugger
	        var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
	        res = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	        var sessionUser = $('#username').val();
		    var sessionUserCode = $('#ContactGcIdHidden').val();
		    var depName = document.getElementById("departmentName").value;
		    var userDepartments = document.getElementById("userDepartments").value;
		      debugger;
			  var isDepartment = '0';
			  var e3ala7 = '0';
			   var flag ='1';
			   
			     var selDepName =  '1';
			     var selDepText =  '1';
				   var StructureInputnameid =  '1';
		     var reportName = 'mot3aba_outgoing';
 
			
			   if ($('#TypesInputDOC').val() =='1')
		    {
		    	 reportName = 'mot3aba_outtotal';
		    	isDepartment = '1';
		    }
			   if ($('#TypesInputDOC').val() =='2')
		    {
		    	 reportName = 'mot3aba_Incometotal';
		    	isDepartment = '1';
		    }
			   if ($('#TypesInputDOC').val() =='3')
		    {
		    	 reportName = 'mot3aba_outgo_total';
		    	isDepartment = '1';
		    }
			   if ($('#TypesInputDOC').val() =='4')
		    {
		    	 reportName = 'mot3aba_e3ala7t_Total';
		    	isDepartment = '1';
				e3ala7 = '1';
		    }
			
			
		    var selDep = $("#cmbToTransfer").select2('data');
		   
			  debugger;
		    
			
			 if(selDep[0])
		    {
		         selDepName = selDep[0].id;
		         selDepText = selDep[0].text;
				 flag='0';
		    }else{
				selDepText = 'عام';
				selDepName = '1';
 				 flag='1';
			}
			
		
		var StructureInputname = $("#StructureInput").select2('data');
      
			 if(StructureInputname[0])
		    {
		       StructureInputnameid = StructureInputname[0].id;
		    }
			 var privacyFlag ='0';
		     var privacyusal ='1';
		     var privacyScret ='1';
		      var type =$('#TypeInput').val()
		    if ($('#TypeInput').val() =='2')
		    {
		    	privacyusal = '2';
		    	privacyScret = '3';
		    }else  if ($('#TypeInput').val() =='0'){
				privacyFlag ='1';
				privacyusal = '0';
		    	privacyScret = '0';
			}
			
 		    
 			
		     debugger;
		 if(e3ala7 == '1'){
			  var paramNames="currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,depId,privacyusal,privacyScret,privacyFlag";
	        var paramValues= res + "," + gregDate + "," + sessionUser+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri +"," + StructureInputnameid+"," + privacyusal+"," + privacyScret+"," + privacyFlag;
	       
		 }else{
			       if (isDepartment == '1')
		    {
			 var paramNames="currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,org_Id,org_name,depId,flag,privacyusal,privacyScret,privacyFlag";
	        var paramValues= res + "," + gregDate + "," + sessionUser+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri+ "," + selDepName+ "," + selDepText+ "," + StructureInputnameid+ "," + flag+"," + privacyusal+"," + privacyScret+"," + privacyFlag;;
	      
		    }else{
				 if(!selDep[0] &&  isDepartment == '0')
		    {
				 reportName = 'mot3aba_Ex_Incoming';
		    var paramNames="currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,org_Id,org_name,depId,privacyusal,privacyScret,privacyFlag,flag";
	        var paramValues= res + "," + gregDate + "," + sessionUser+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri+ "," + selDepName+ "," + selDepText+ "," + StructureInputnameid+"," + privacyusal+"," + privacyScret+"," + privacyFlag+"," + '1';
		    	 
		    }else{
				
		    var paramNames="currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,org_Id,org_name,depId,privacyusal,privacyScret,privacyFlag";
	        var paramValues= res + "," + gregDate + "," + sessionUser+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri+ "," + selDepName+ "," + selDepText+ "," + StructureInputnameid+"," + privacyusal+"," + privacyScret+"," + privacyFlag;;
			}
			}
		 }
			
          
		   	
		    
          var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="+paramNames+"&paramValues="+paramValues
	       
		//  alert(url)
	        debugger;
	        window.open(url);
        });
});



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

 function allDtas() {
	 debugger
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
	    debugger
	    
	    
	    var url = "CTSC?C=generatecustomreport&fromDateGreg=' "+fromDateGreg+"'&toDateGreg='"+toDateGreg +"'";
	    window.open(url);
	 }

 
function Clear() {
    $('#FromDueDateInput').val('');
    $('#ToDueDateInput').val('');
    
    $("#cmbToTransfer").val('').trigger('change');
         $("#StructureInput").val('').trigger('change');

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
      var paramValues=$('#FromDueDateInput').val().split("/").reverse().join("-")+","+$('#ToDueDateInput').val().split("/").reverse().join("-")+","+$('#cmbToTransferHidden').val();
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
