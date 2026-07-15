var calendarLanguage = "${se.language1}".toLowerCase(); 
var calendarType = 'islamic'; 

$(document).ready(function () {
	FillCombos();
	var Store = [];
	var SelectedIndex;
    ShowReportBlock();
    var lang = $("#LanguageHidden").val();
    InitializeDatePicker(calendarType, calendarLanguage);
    
	var userDepartments 	= document.getElementById('UserDepartments').value;
    var userDep 			= userDepartments.substr(1,userDepartments.length-2);
    var arrayDepartments 	= userDep.split(',');
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
//            Search();
            e.preventDefault();
        }
    });
	
	$('#UsersInput').on('select2:select', function (e) {
		 $("#allEmps").prop("checked", false);
	});
			
	$('#allEmps').on('change', function(){ // on change of state
	    if(this.checked) // if changed state is "CHECKED"
	    {
	    	$("#UsersInput").select2().val('0').trigger("change");
	    }
	})
})

function FillCombos() {
	var dataSetSendingEntity = [];
	var dataCategories = [];
	var dataServices = [];
	var integratedCTS = "${sd.Permission_Integrated_CTS}";
	var conditionCTSInteg = "";
	debugger;
	if(integratedCTS != null && integratedCTS == 'true')
	{
		conditionCTSInteg = " NAME in (select ROLE_NAME from TAKAMOL_CTS..CTS_ROLE_ORG where ROLE_NAME <> 'CTS_ROLE')";
		if($("#ContactGcIdHidden").val() != 'admin'){
			conditionCTSInteg += " and dkey in (select ROLEKEY from TAKAMOL_PORTAL..CSUSERROLES where USERKEY = "+$("#TokenHidden").val()+" and ACTIVE = 'true')";
		}
	}
	else{
		conditionCTSInteg = " APPNAME = 'DMS'";
	}

    $('#DepartmentsInput').select2({
    	minimumInputLength: 2,
        ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url : "GetRecords",
            type : "POST",
            dataType : "xml",
            headers : {
                  "X-Requested-With" : "ajaxcall"
            },            	
            params: { contentType: 'application/json; charset=utf-8' },
            delay: 250,
            data: function (params) {
				var deptWhere = "";
				if (params.term && params.term != "" &&  params.term  != "undefined"){
					deptWhere = " AND (UPPER(DESCRIPTION) LIKE UPPER('%"+params.term +"%') OR UPPER(DESCRIPTION_AR) LIKE UPPER('%"+params.term +"%') OR UPPER(CODE) LIKE UPPER('%"+params.term +"%') "
								+ "OR UPPER(NAME) LIKE UPPER('%"+params.term +"%'))";
				}
				var query = {
	              "DBName" : 'dPortal',
		          "TableName" : "CSROLE",
		          "FieldLabel" : 'DESCRIPTION',
		          "Indicator" : 'DESCRIPTION',
		          "FieldList" : 'DESCRIPTION',
		          "FilterQuery" : '',
		          "Distinct" : "no",
		          "ContextParams" : "",
		          "MaxRows" : "5000",                  
		          "command": "SELECT DKEY, CONCAT(DESCRIPTION${se.ctsUserLanguageForm},'-',CODE) ACTOR_NAME FROM CSROLE WHERE"+conditionCTSInteg+deptWhere+" ORDER BY ACTOR_NAME",
				  "Where" : '',
		          "Mode" : 'query'    
				}
				return query;
            },
            processResults: function (result) { // parse the results into the format expected by Select2.
            	data =[];
                $(result).find("record").each(function(){
                    data.push({
                        text:$(this).find("ACTOR_NAME").text(),
                        id:$(this).find("DKEY").text()
                    });
                });
                return { results: data };
            },
            error: function() {
//               alert("${tr.QUERY_BUILD_ERROR}"); 
            },
            cache: false
        }
    });
    
    var nameVar = "NAME";
    if($("#LanguageHidden").val() == 'ar' || $("#LanguageHidden").val() == 'AR')
    	nameVar = "NAME_AR";
    
    $('#CategoryInput').select2({
    	minimumInputLength: 2,
        ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url : "GetRecords",
            type : "POST",
            dataType : "xml",
            headers : {
                  "X-Requested-With" : "ajaxcall"
            },            	
            params: { contentType: 'application/json; charset=utf-8' },
            delay: 250,
            data: function (params) {
                var query = {
                  "DBName" : 'DMS',
                  "TableName" : "DMS_CTTYPE2",
                  "FieldLabel" : '',
                  "Indicator" : '',
                  "FieldList" : '',
                  "FilterQuery" : '',
                  "Distinct" : "no",
                  "ContextParams" : "",
                  "MaxRows" : "5000",
                  "command": "select T1.HDSPROFILE, T2.NODE_ID, T1.CT_DESCRIPTION, HDSNODE.NAME," 
                	  + "concat(T1.HDSPROFILE,'_',T2.NODE_ID) CATID1, concat(T1.CT_DESCRIPTION, ' - ', HDSNODE." + nameVar + ") CATTEXT  " 
                	  + ",ct.TABLENAME CATID from DMS_CTTYPE2 T1, DMSNODE_CTTYPE2 T2, HDSNODE , TAKAMOL_PORTAL..CSTABLES ct " 
                	  + "WHERE T1.DKEY = T2.CONTENTTYPE_ID AND T2.NODE_ID = HDSNODE.DKEY AND T1.TABLE_ID = ct.dkey AND T1.TYPE = 'R' " 
                	  + "and HDSNODE.FATHER_ID not in (4) AND (UPPER(T1.CT_DESCRIPTION) LIKE UPPER('%"+params.term +"%') " 
                	  + "OR UPPER(HDSNODE." + nameVar + ") LIKE UPPER('%"+params.term +"%')) ORDER BY CATTEXT",
                  "Where" : '',
                  "QueryMode" : 'INSERT'    
                }
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
            	data =[];
                $(result).find("record").each(function(){
                    data.push({
                        text:$(this).find("CATTEXT").text(),
                        id:$(this).find("NODE_ID").text()
                    });
                });
                return { results: data };
            },
            error: function() {
//               alert("${tr.QUERY_BUILD_ERROR}"); 
            },
            cache: false
        }
    });
       
    $('#UsersInput').select2({
    	minimumInputLength: 2,
        ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url : "GetRecords",
            type : "POST",
            dataType : "xml",
            headers : {
                  "X-Requested-With" : "ajaxcall"
            },            	
            params: { contentType: 'application/json; charset=utf-8' },
            delay: 250,
            data: function (params) {
                var query = {
                  "DBName" : 'dPortal',
                  "TableName" : "CSUSER",
                  "FieldLabel" : '',
                  "Indicator" : '',
                  "FieldList" : '',
                  "FilterQuery" : '',
                  "Distinct" : "yes",
                  "ContextParams" : "",
                  "MaxRows" : "5000",
                  "command": "SELECT DISTINCT CU.DKEY, CU.USERCODE, CONCAT(CU.FIRSTNAME${se.ctsUserLanguageForm} ,' ', CU.LASTNAME${se.ctsUserLanguageForm} ,' - ', CU.USERCODE) AS ACTOR_NAME " 
//            	  "command": "SELECT DISTINCT CU.DKEY, CU.USERCODE, CU.FIRSTNAME${se.ctsUserLanguageForm} ||' '|| CU.LASTNAME${se.ctsUserLanguageForm} ||' - '|| CU.USERCODE AS ACTOR_NAME " 
                	 + "FROM CSUSER  CU INNER JOIN CSUSERROLES CUR ON CUR.USERKEY = CU.DKEY INNER JOIN CSROLE CR " 
            	     + "ON CR.DKEY = CUR.ROLEKEY WHERE CR.DKEY IN ("+$('#DepartmentsInput').select2().val()+") " 
            	     + "AND (UPPER(CU.FIRSTNAME${se.ctsUserLanguageForm}) LIKE UPPER('%"+params.term +"%') " 
            	     + "OR UPPER(CU.LASTNAME${se.ctsUserLanguageForm}) LIKE UPPER('%"+params.term +"%')" 
            	     + " OR UPPER(CU.USERCODE) LIKE UPPER('%"+params.term +"%'))",
                  "Where" : '',
                  "QueryMode" : 'INSERT'    
                }
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
            	data =[];
                $(result).find("record").each(function(){
                    data.push({
                        text:$(this).find("ACTOR_NAME").text(),
                        id:"'"+$(this).find("USERCODE").text()+"'"
                    });
                });
                return { results: data };
            },
            error: function() {
//               alert("${tr.QUERY_BUILD_ERROR}"); 
            },
            cache: false
        }
    });
}

function Clear() {
    $('#ToDateInput').val('');
    $('#FromDateInput').val('');
    $("#DepartmentsInput").select2().val('0').trigger("change");
    $("#UsersInput").select2().val('0').trigger("change");
    $("#CategoryInput").select2().val('0').trigger("change");
	$("#allEmps").prop("checked", true);
 //    Search();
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

function Print()
{
	var departmentsSelected  = $('#DepartmentsInput').select2().val();
	var usersSelected  = $('#UsersInput').select2().val();
	var allEmp = $('#allEmps').is(':checked');
 	var fromHijri, toHijri, fromGreg, toGreg = '';
	var deptNames = "";
	var categoriesSelected = $('#CategoryInput').select2().val();
	var catNames = "";
	
	if(categoriesSelected == null || categoriesSelected == '0')
		categoriesSelected = '';
 
	if( /*categoriesSelected =='' || */ departmentsSelected == null || departmentsSelected =='' || $('#ToDateInput').val() == '' || $('#FromDateInput').val() == '' )
	{
		window.parent.alertMessage(resources_Warning, resources_PleaseFillRequired, '');
		FillCombos();
		return;
	}
	
	if(CompareDates()){
		var inputValue = "Pdf"; 
	    var fromDate = $("#FromDateInput").val();
	    var toDate = $('#ToDateInput').val();
	    
	    if(calendarType == 'gregorian')
		{
	    	fromGreg = fromDate;
	    	toGreg = toDate;
		    var resFrom = convertDates('gregorian', 'islamic', fromDate.split("/")[2], fromDate.split("/")[1], fromDate.split("/")[0]);
		    fromHijri = resFrom.split("/")[2] + "-" + resFrom.split("/")[1] + "-" + resFrom.split("/")[0];
		    var resTo = convertDates('gregorian', 'islamic', toDate.split("/")[2], toDate.split("/")[1], toDate.split("/")[0]);
		    toHijri = resTo.split("/")[2] + "-" + resTo.split("/")[1] + "-" + resTo.split("/")[0];
		}
	    else{
	    	fromHijri = fromDate.split("/")[2] + "-" + fromDate.split("/")[1] + "-" + fromDate.split("/")[0];
	    	toHijri = toDate.split("/")[2] + "-" + toDate.split("/")[1] + "-" + toDate.split("/")[0];
	    	fromGreg = convertDates('islamic', 'gregorian', fromDate.split("/")[2], fromDate.split("/")[1], fromDate.split("/")[0]);;
	    	toGreg = convertDates('islamic', 'gregorian', toDate.split("/")[2], toDate.split("/")[1], toDate.split("/")[0]);;// to be updated
	    }
		
		if(departmentsSelected == null || departmentsSelected == '0')
			departmentsSelected = '';
		else{
			for(var u=0; u< departmentsSelected.length; u++){
				if(u+1 == departmentsSelected.length)
					deptNames += (($('#DepartmentsInput').select2('data')[u].text).split(" - "))[0];
				else
					deptNames += (($('#DepartmentsInput').select2('data')[u].text).split(" - "))[0]+" , ";
			}
		}
		
		//departmentsSelected = 'and h.CREATED_BY_DEPT in (' + departmentsSelected + ') ';
		departmentsSelected = "and ( h.CREATED_BY_DEPT in (" + departmentsSelected + ") OR  h.CREATED_BY_DEPT  IS NULL  OR  h.CREATED_BY_DEPT  IN  ( '' ) )";
		if(categoriesSelected !='')
			categoriesSelected  = 'and h.NODE_ID in (' + categoriesSelected + ') ';
		
		var lang = $("#LanguageHidden").val();
	    var date = new Date();
	    var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	    var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	    
	    selectPrompt(resources_ChooseFileFormat, "", function (inputValue) {
	    	var paramNames="fromGreg,toGreg,from,to,todayHijri,lang,usersSelected,departmentsSelected,userSelectedSql1,userSelectedSql2,categoriesSelected,createdUser,deptNames,imagePath";
	    	var userSelectedSql1 = "";
			var userSelectedSql2 = "";
				
	    	if(usersSelected != null && usersSelected != "") {
	    		userSelectedSql1 = " AND c.CREUSER in ("+usersSelected+")";
				userSelectedSql2 = " AND h.USERCREAT in ("+usersSelected+")";
			}
	    	
	    	var paramValues=fromGreg +"~~"+toGreg+"~~"+fromHijri+"~~"+toHijri+"~~"+currentHijriStr+ "~~" + lang+"~~"+usersSelected+"~~"+departmentsSelected+"~~"+userSelectedSql1+"~~"+userSelectedSql2
	    	+"~~"+categoriesSelected+"~~"+"${se.FIRSTNAME}"+"~~"+deptNames+"~~"+"${sd.core-contextpath}"+"/apps/dms/scripts/css/images/";
	    	var reportName = 'StatisticalReport';
	    	var url = document.getElementById("ActionsUrlHidden").value + "showreport&UseFM=yes&output="+inputValue
	    	+"&SignatureInfo=false&UserInfo=true&ImagePath=false&code=" + reportName + "&paramNames="+paramNames+"&paramValues="+paramValues
	    	window.open(url);
	    });
	}
	FillCombos();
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
        try 
        {
        	gregorianFromDate = convertDates(calendarType, 'gregorian', $("#FromDateInput").val().split("/")[2], $("#FromDateInput").val().split("/")[1], $("#FromDateInput").val().split("/")[0]);
            fromDate = new Date(gregorianFromDate.split("/")[2], gregorianFromDate.split("/")[1] * 1 - 1, gregorianFromDate.split("/")[0]);
            fromDate.setDate(fromDate.getDate());
            var fromDateCompare = fromDate;
        } catch (e) {
            window.parent.alertMessage(resources_Warning, resources_InvalidDateFormat, '');
            return false;
        }
    }
    if ($('#ToDateInput').val() != '') {
        var gregorianToDate = null;
        var toDate = null;
        try 
        {
        	gregorianToDate = convertDates(calendarType, 'gregorian', $("#ToDateInput").val().split("/")[2], $("#ToDateInput").val().split("/")[1], $("#ToDateInput").val().split("/")[0]);
            toDate = new Date(gregorianToDate.split("/")[2], gregorianToDate.split("/")[1] * 1 - 1, gregorianToDate.split("/")[0]);
            toDate.setDate(toDate.getDate());
            var toDateCompare = toDate;

            if (toDateCompare < fromDateCompare) {
//                Alert(resources_FromRegisterDateLessThanToRegisterDate);
                window.parent.alertMessage(resources_Warning, resources_FromDateLessThanToDate, '');
                return false;
            }
        } catch (e) {
//            Alert(resources_InvalidDateFormat);
            window.parent.alertMessage(resources_Warning, resources_InvalidDateFormat, '');
            return false;
        }
    }
    return true;
}

function selectPrompt(title, text, confirmFunction, cancelFunction, inputType, required) {
    swal({
        title: title,
        html:true,
        text: "<select id='fileformat'><option value='Pdf'>Pdf</option>" +
        		"<option value='doc'>Doc</option>" +
        		"<option value='xls'>xls</option>" +
        		"</select>",
        inputType: "select",
        confirmButtonText: "${tr.OK}",
        cancelButtonText: "${tr.CancelQuery}",
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }
        else {
                confirmFunction($('#fileformat').val());
                sweetAlert.close();
        }
    });
}