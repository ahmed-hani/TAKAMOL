﻿﻿﻿﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];
var physicalRecipient = [];
var currentDate;
var currentUser;
var fromDateHijri;
var toDateHijri;
var fromDateGreg;
var toDateGreg;
var reportName;
var currentDateGreg;

var TypeInputval;
var StructureInputFromBranchval;
var StructureInputToBranchval;
var StructureInputFromDeptval;
var StructureInputToDeptval;
var originalOrCCval;
var IsAcceptedval;

$(document).ready(function () {
    ShowReportBlock();
    
    
    var typees = [];
    typees.push({ id: '-1', text: resources_General  , selected: true});
    typees.push({ id: 'TO', text: resources_Original_Transfer  });
    typees.push({ id: 'CC', text: resources_CC_Transfer });
       $('#originalOrCC').select2({
        data: typees
    });
       
       
       var TypeInput = [];
       TypeInput.push({ id: '-1', text: resources_General  , selected: true});
       TypeInput.push({ id: 'Incoming', text: resources_Incoming  });
       TypeInput.push({ id: 'Interna', text: resources_Internal });
       TypeInput.push({ id: 'Outgoing', text: resources_Outgoing });
          $('#TypeInput').select2({
           data: TypeInput
       });
          var IsAccepted = [];
          IsAccepted.push({ id: '-1', text: resources_General  , selected: true});
          IsAccepted.push({ id: '1', text: resources_Accepted2  });
          IsAccepted.push({ id: '0', text: resources_NotAccepted });
              $('#IsAccepted').select2({
              data: IsAccepted
          });
    debugger;
    
    InitializeDatePicker('islamic', calendarLanguage);
    
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
    
    FillStructureInputFromBranch();
    FillStructureInputToBranch();

    FillStructureInputFromDept();
    FillStructureInputToDept();
  
    debugger;
	
    $("#DisplaySearchResult, .ShowHideIcon").hide();
    
    $("#hidden_print").click(function(){
    	printPdf();
    });
    $("#print_excel").click(function(){
    	printExcel();
    });
    currentUser = $("#username").val();
    var tempDate = new Date();
    currentDate = convertDates('gregorian', 'islamic', tempDate.getFullYear(), tempDate.getMonth() + 1, tempDate.getDate());
    currentDate = currentDate.split("/").reverse().join("/");
});
function printPdf() {
	setParameters();

	var paramNames ="currentUser,currentHijriDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg,type,TRANSFER_FROM_BRANCH_ID,TRANSFER_TO_BRANCH_ID,Transfer_From_Dept,Transfer_To_Dept,Transfer_Type,Accepted";
	var paramValues = currentUser + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg + "," + TypeInputval + "," + StructureInputFromBranchval + "," + StructureInputToBranchval + "," + StructureInputFromDeptval + "," + StructureInputToDeptval+ "," + originalOrCCval + "," + IsAcceptedval;
	var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
    window.open(url);
}

function printExcel() {
	setParameters();

	var paramNames ="currentUser,currentHijriDate,fromDateHijri,toDateHijri,fromDateGreg,toDateGreg,type,TRANSFER_FROM_BRANCH_ID,TRANSFER_TO_BRANCH_ID,Transfer_From_Dept,Transfer_To_Dept,Transfer_Type,Accepted";
	var paramValues = currentUser + "," + currentDate + "," + fromDateHijri + "," + toDateHijri + "," + fromDateGreg + "," + toDateGreg + "," + TypeInputval + "," + StructureInputFromBranchval + "," + StructureInputToBranchval + "," + StructureInputFromDeptval + "," + StructureInputToDeptval+ "," + originalOrCCval + "," + IsAcceptedval;
	var url = "CTSC?C=showreport&UseFM=yes&output=XLS&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;
    window.open(url);
}

function setParameters() {
	debugger;
	reportName = "BranchesAcceptedStatus";
 	fromDateHijri = $('#FromTransferDateInput').val();
    fromDateGreg = '';
    if(fromDateHijri != null && fromDateHijri.trim() != "") {
    	fromDateGreg = convertDates('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0]);
    	fromDateHijri = fromDateHijri.split("/")[2] + '/' + fromDateHijri.split("/")[1] + '/' + fromDateHijri.split("/")[0];
    } else {
    	//fromDateGreg = moment().format('DD/MM/YYYY');
    	fromDateHijri = "";
    }

    toDateHijri = $('#ToTransferDateInput').val();
    toDateGreg = '';
    if(toDateHijri != null && toDateHijri.trim() != "") {
    	toDateGreg = convertDates('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0]);
        toDateHijri = toDateHijri.split("/")[2] + '/' + toDateHijri.split("/")[1] + '/' + toDateHijri.split("/")[0];
    } else {
    	//toDateGreg = moment().format('DD/MM/YYYY');
    	toDateHijri = "";
    }
		var TypeInput = $("#TypeInput").select2('data');
             TypeInputval = '-1';
		if (TypeInput[0]) {
			TypeInputval = TypeInput[0].id;
		}
		var StructureInputFromBranch = $("#StructureInputFromBranch").select2('data');
             StructureInputFromBranchval = '-1';
		if (StructureInputFromBranch[0]) {
			StructureInputFromBranchval = StructureInputFromBranch[0].id;
		}
		var StructureInputToBranch = $("#StructureInputToBranch").select2('data');
             StructureInputToBranchval = '-1';
		if (StructureInputToBranch[0]) {
			StructureInputToBranchval = StructureInputToBranch[0].id;
		}
		var StructureInputFromDept = $("#StructureInputFromDept").select2('data');
             StructureInputFromDeptval = '-1';
		if (StructureInputFromDept[0]) {
			StructureInputFromDeptval = StructureInputFromDept[0].id;
		}
		var StructureInputToDept = $("#StructureInputToDept").select2('data');
             StructureInputToDeptval = '-1';
		if (StructureInputToDept[0]) {
			StructureInputToDeptval = StructureInputToDept[0].id;
		}
		var originalOrCC = $("#originalOrCC").select2('data');
             originalOrCCval = '-1';
		if (originalOrCC[0]) {
			originalOrCCval = originalOrCC[0].id;
		}
		var IsAccepted = $("#IsAccepted").select2('data');
             IsAcceptedval = '-1';
		if (IsAccepted[0]) {
			IsAcceptedval = IsAccepted[0].id;
		}
}
function FillStructureInputFromDept()
 {
	
	 
	debugger;
	   var selDep = $("#StructureInputFromBranch").select2('data');
	   var selectedPhysReceiv ;
	    
	    if(selDep == null  || selDep[0] == null ){
			      selectedPhysReceiv = document.getElementById("UserDefaultDepartment").value;
	      }else{
	    	  var selDepName = selDep[0].id;
	  	    var selDepText = selDep[0].text;
	  	  selectedPhysReceiv = $("#StructureInputFromBranch").val();
	  	       
	      }
		
		

		
		 
	$('#StructureInputFromDept').select2({
		data: []
	});
	
	  
	
	$('#StructureInputFromDept').select2({
		minimumInputLength: 2,
		placeholder: TransferSearchStru ,
		dir: "rtl",
		ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
			url: document.getElementById("ActionsUrlHidden").value + 'getbranchdepts&branch_id=' +selectedPhysReceiv,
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
//          	transfersContacts.push({ id: '0', text: " ", selected: true });
				// bea - issue m225 ->
				physicalRecipient = [];
				// bea - issue m225 <-
				
				for (var i = 0; i < result.length ; i++) {
					physicalRecipient.push({ id: result[i].code, text:  result[i].description + " - " + result[i].code });
				}
				return { results: physicalRecipient };
			},
		}
	});
}

function FillStructureInputFromBranch() {
	
	var branchId = document.getElementById("branchId").value;
var branchName = document.getElementById("branchName").value;


$('#StructureInputFromBranch').select2({
    data: [{ id: -1, text: resources_General + " - " + 0 }]
}) ;

 

	
	debugger;
 
	var url = document.getElementById("ActionsUrlHidden").value;
	url += 'getbrancheslist';
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    
    $('#StructureInputFromBranch').select2({
    	minimumInputLength: 1,
        placeholder: resources_FromBranch ,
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
            processResults: function (result) {  
            	debugger;
            	transfersContacts = [];
            	transfersContacts.push({ id: 0, text:  resources_General + " -  0"     });

                  for (var i = 0; i < result.length ; i++) {
                	 
 	                 
	                	transfersContacts.push({ id: result[i].BRANCH_ID, text:  result[i].BRANCH_NAME + " - " + result[i].BRANCH_ID });
	                
                }
                
                document.getElementById('StructureInputFromDept').innerHTML = "";

                document.getElementById('StructureInputFromDept').options.length = 0;

                return { results: transfersContacts };
            },
            cache: true
        }
    });
    
}
 
////////////////////////////////////////////////////////////////////


function FillStructureInputToDept()
 {
	
	 
 	debugger;
	   var selDep = $("#StructureInputToBranch").select2('data');
	   var selectedPhysReceiv ;
	    
	    if(selDep == null  || selDep[0] == null ){
			      selectedPhysReceiv = document.getElementById("UserDefaultDepartment").value;
	      }else{
	    	  var selDepName = selDep[0].id;
	  	    var selDepText = selDep[0].text;
	  	  selectedPhysReceiv = $("#StructureInputToBranch").val();
	  	       
	      }
		
		
 
		
		 
	$('#StructureInputToDept').select2({
		data: []
	});
	
	  
	
	$('#StructureInputToDept').select2({
		minimumInputLength: 2,
		placeholder: TransferSearchStru ,
		dir: "rtl",
		ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
			url: document.getElementById("ActionsUrlHidden").value + 'getbranchdepts&branch_id=' +selectedPhysReceiv,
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
//           	transfersContacts.push({ id: '0', text: " ", selected: true });
				// bea - issue m225 ->
				physicalRecipient = [];
				// bea - issue m225 <-
				
				for (var i = 0; i < result.length ; i++) {
					physicalRecipient.push({ id: result[i].code, text:  result[i].description + " - " + result[i].code });
				}
				return { results: physicalRecipient };
			},
		}
	});
}

 

function FillStructureInputToBranch() {
	
	var branchId = document.getElementById("branchId").value;
var branchName = document.getElementById("branchName").value;


$('#StructureInputToBranch').select2({
    data: [{ id: -1, text: resources_General + " - " + 0 }]
}) ;

 

	
	debugger;
 
	var url = document.getElementById("ActionsUrlHidden").value;
	url += 'getbrancheslist';
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    
    $('#StructureInputToBranch').select2({
    	minimumInputLength: 1,
        placeholder: resources_FromBranch ,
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
            processResults: function (result) {  
            	debugger;
            	transfersContacts = [];
            	transfersContacts.push({ id: 0, text:  resources_General + " -  0"     });

                  for (var i = 0; i < result.length ; i++) {
                	 
 	                 
	                	transfersContacts.push({ id: result[i].BRANCH_ID, text:  result[i].BRANCH_NAME + " - " + result[i].BRANCH_ID });
	                
                }
                
                document.getElementById('StructureInputToDept').innerHTML = "";

                document.getElementById('StructureInputToDept').options.length = 0;

                return { results: transfersContacts };
            },
            cache: true
        }
    });
    
}

function Clear() {
    $('#FromDueDateInput').val('');
    $('#ToDueDateInput').val('');
    
    $("#TypeInput").val('').trigger('change');
    $("#originalOrCC").val('').trigger('change');
    $("#IsAccepted").val('').trigger('change');
    

    $("#StructureInputFromBranch").val('').trigger('change');
    $("#StructureInputToBranch").val('').trigger('change');
    $("#StructureInputFromDept").val('').trigger('change');
    $("#StructureInputToDept").val('').trigger('change');
     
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
//	 $("#DisplaySearchResult").css("height", "calc(100% - " + document.getElementById("SearchForm").clientHeight + "px)").show();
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
