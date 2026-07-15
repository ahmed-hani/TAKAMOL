﻿﻿﻿var Store = [];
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
    
    FillEntitiesCombos();
    FillPhysicalRecipient();
     
 
    $("#DisplaySearchResult, .ShowHideIcon").hide();
    
    //Print Reports
    $("#hidden_print").click(function(){ 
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
            
            var selDep = $("#StructureInput").select2('data');
            if(!selDep[0])
            {
                Alert(resources_FillSearchCriteria);
                return;
            }
            var selDepNames='';
            var selDepText = selDep[0].text;

                                                    
            for (var i = 0; i < selDep.length; i++) {
                                            if ( i != (selDep.length-1) ) {
                                                selDepNames += "\'"
                                                        + selDep[i].id + "\'"
                                                        + "/COMMA/";
                                            } else {
                                                selDepNames += "\'"
                                                        + selDep[i].id + "\'";
                                            }
                
              
            }
            var includeSubDepartments = $("#IncludeSubDepartments").prop("checked");
            var showDetails = $("#ShowDetails").prop("checked");
            
            var paramNames ,paramValues;
            
            var reportName = getReportName(includeSubDepartments, showDetails);
//            paramNames="currentHijriDate,currentGregDate,fullName,depName,selecteddepName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,depId,recipientFilter,flag,type,originalOrCC";
            paramNames="selDepNames,fullName,currentHijriDate,currentGregDate,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri";
            paramValues  = selDepNames+','+sessionUser+','+res +','+gregDate+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri ;
            //           paramValues= res + "," + gregDate + "," + sessionUser+","+depName+","+selDepText+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri + "," + selDepName +
            
//            "," + recipientFilter+ "," +  $('#TypeInput').val()  + "," + $('#TypeInput').val()+","  +originalOrCC;
//            if(reportName === 'transferFollowup_sum'){
//                var paramNames="currentHijriDate,currentGregDate,fullName,depName,selecteddepName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,depId,recipientFilter,flag,type";
//                var paramValues= res + "," + gregDate + "," + sessionUser+","+depName+","+selDepText+","+fromDateGreg+","+toDateGreg+"," + fromDateHijri + "," + toDateHijri + "," + selDepName +
//                "," + recipientFilter+ "," +  $('#TypeInput').val()  + "," + $('#TypeInput').val();
//                   
//               }            

            var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="+paramNames+"&paramValues="+paramValues;

            window.open(url);
        });
});

function getReportName(includeSubDepartments, showDetails) {
	if (includeSubDepartments && showDetails) {
		reportName = 'InOut_Detail_WithSubDepts';
	} else if (includeSubDepartments && !showDetails) {
		reportName = 'InOut_Summary_WithSubDepts';
	} else if (!includeSubDepartments && showDetails) {
		reportName = 'InOut_Detail_WithoutSubDepts';
	} else {
		reportName = 'InOut_Summary_WithoutSubDepts';
	}
	return reportName;
}

function FillPhysicalRecipient()
{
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
//              transfersContacts.push({ id: '0', text: " ", selected: true });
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
    width : "500 px",
    multiple : 'multiple',
    data: [{ id: UserDefaultDepartment, text: UserDefaultDepartment + " - " + departmentName }]
}) ;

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
        width : "500 px",
        multiple : 'multiple',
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
//              transfersContacts.push({ id: '0', text: " ", selected: true });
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
