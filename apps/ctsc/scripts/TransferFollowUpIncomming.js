﻿﻿var Store = [];
var SelectedIndex;
var physicalRecipient = [];

$(document).ready(function () {
     
    
	   var typeesElectronic = [];
	   typeesElectronic.push({ id: '-1', text: resources_General  , selected: true});
	   typeesElectronic.push({ id: '0', text: resources_incoimg_fallowupElectronic  });
	   typeesElectronic.push({ id: '1', text: resources_incoimg_fallowupPaper });
	       $('#Electronic').select2({
	        data: typeesElectronic
	    });
	    debugger;
	    
    var typees = [];
    typees.push({ id: '-1', text: resources_General  , selected: true});
    typees.push({ id: 'TO', text: resources_Original_Transfer  });
    typees.push({ id: 'CC', text: resources_CC_Transfer });
       $('#originalOrCC').select2({
        data: typees
    });
    debugger;
    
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
             
            e.preventDefault();
        }
    });
    
    FillEntitiesCombos();
    FillPhysicalRecipient();
     
    
    debugger;
	
     
    //Print Reports
    $("#hidden_print").click(function(){ 
        /*window.parent.selectPrompt("resources_ChooseFileFormat", "", function (inputValue) {  */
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
	    var fromDateHijriYear = fromDateHijri.split("/")[2] ;
	    var toDateHijriYear = toDateHijri.split("/")[2];
	    fromDateHijri = fromDateHijri.split("/")[2] + '-' + fromDateHijri.split("/")[1] + '-' + fromDateHijri.split("/")[0];
	    toDateHijri = toDateHijri.split("/")[2] + '-' + toDateHijri.split("/")[1] + '-' + toDateHijri.split("/")[0];
	    
	        var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
	        res = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	        var sessionUser = $('#username').val();
		    var sessionUserCode = $('#ContactGcIdHidden').val();
		    var depName = document.getElementById("departmentName").value;
		    
		    var selDep = $("#StructureInput").select2('data');
		    if(!selDep[0])
		    {
		    	Alert(resources_FillSearchCriteria);
		    	return;
		    }
		 
		    var selDepName = selDep[0].id;
		    var selDepText = selDep[0].text;
		    var selectedPhysReceiv = $("#cmbPhysicalRecipient").val();
			
			
			 if ($('#totalDep').is(":checked"))
		    {
		    	reportName = 'transferFollowup_sum'; 
  			
		    }else{
				reportName = 'transferFollowUp'; 
			}
			 var selectedPhysReceiv = $("#cmbPhysicalRecipient").select2('data');
			
		    var recipientFilter = '1=1';
			if ( selectedPhysReceiv != '' && selectedPhysReceiv != undefined) {
				recipientFilter = ' t.transfer_to= '+ "'" + selectedPhysReceiv[0].id + "'";
			}
			var originalOrCC  = $("#originalOrCC").val() ;
			var IsAccepted  = $("#IsAccepted").val()  ;
			var Electronic  = $("#Electronic").val()  ;
			
			var recipientName = selectedPhysReceiv[0] ? selectedPhysReceiv[0].text : "undefined";
            var paramNames="currentHijriDate,currentGregDate,fullName,depName,selecteddepName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,fromDateHijriYear,toDateHijriYear,depId,recipientFilter,flag,type,originalOrCC,IsAccepted,Electronic";
	        var paramValues= res + "," + gregDate + "," + sessionUser+","+depName+","+selDepText+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri + "," + fromDateHijriYear + "," + toDateHijriYear + "," + selDepName +
	        "," + recipientFilter+ "," +  $('#TypeInput').val()  + "," + $('#TypeInput').val()+","  +$("#originalOrCC").val() + "," + $("#IsAccepted").val() + "," +$("#Electronic").val();
	        var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="+paramNames+"&paramValues="+paramValues
	        window.open(url);
        });
});

function FillPhysicalRecipient()
{
 	debugger;
	   var selDep = $("#StructureInput").select2('data');
	   var selectedPhysReceiv ;
	    
	    if(selDep == null  || selDep[0] == null ){
			      selectedPhysReceiv = document.getElementById("UserDefaultDepartment").value;
	      }else{
	    	  var selDepName = selDep[0].id;
	  	    var selDepText = selDep[0].text;
	  	  selectedPhysReceiv = $("#StructureInput").val();
	  	       
	      }
		
		
		 
	$('#cmbPhysicalRecipient').select2({
		data: []
	});
	
	  
	
	$('#cmbPhysicalRecipient').select2({
		minimumInputLength: 2,
		placeholder: PhysicalRecipientHolder ,
		dir: "rtl",
		ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
			url: document.getElementById("ActionsUrlHidden").value + 'addressbookinternalstructureswithuser&ctsDepartmentID=' +selectedPhysReceiv,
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
				physicalRecipient.push({ text: $('#username').val(), id: $('#TokenHidden').val() });
				// bea - issue m225 <-
				
				for (var i = 0; i < result.length ; i++) {
					var name = result[i].FullNameAr;
					physicalRecipient.push({ text: name, id: result[i].Code.toString()});
				}
				return { results: physicalRecipient };
			},
 		}
	});
}

function FillEntitiesCombos() {
	
	var departmentName = document.getElementById("departmentName").value;
var UserDefaultDepartment = document.getElementById("UserDefaultDepartment").value;


$('#StructureInput').select2({
    data: [{ id: UserDefaultDepartment, text: UserDefaultDepartment + " - " + departmentName }]
}) ;

 

	
	debugger;
	var departments = document.getElementById("userDepartments").value;
	var depArray  = departments.split(",");
	var url = document.getElementById("ActionsUrlHidden").value;
	url += 'addressbookinternalstructureswithagenciesreports';
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    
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
 	                 
	                	transfersContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber });
	                
                }
                
                document.getElementById('cmbPhysicalRecipient').innerHTML = "";

                document.getElementById('cmbPhysicalRecipient').options.length = 0;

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
    
  

    isOpened = true;
  }

var isOpened = false;
  

 

 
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
