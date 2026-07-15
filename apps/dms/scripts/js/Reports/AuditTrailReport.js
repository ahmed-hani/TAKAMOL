var calendarLanguage = "${se.language1}".toLowerCase(); 
if("${se.ctsShowHijri}" == "both"){
	var calendarType = "gregorian";
}
else if("${se.ctsShowHijri}" == "true")
	var calendarType = 'islamic'; 
else
	var calendarType = 'gregorian';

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
})

function FillCombos() {
        $('#Users1Input').select2({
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
                      "FieldLabel" : 'USERCODE',
                      "Indicator" : 'USERCODE',
                      "FieldList" : 'USERCODE',
                      "FilterQuery" : '',
                      "Distinct" : "no",
                      "ContextParams" : "",
                      "MaxRows" : "5000",
                      "command": "SELECT DKEY, CONCAT(FIRSTNAME,' - ',USERCODE) ACTOR_NAME  FROM CSUSER WHERE USERCODE LIKE UPPER(N'%"+params.term +"%') OR FIRSTNAME LIKE UPPER(N'%"+params.term +"%') ORDER BY ACTOR_NAME",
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
                            id:$(this).find("DKEY").text()
                        });
                    });
                    return { results: data };
                },
                error: function() {
                   alert("${tr.QUERY_BUILD_ERROR}"); 
                },
                cache: true
            }
        });
        
        $('#Users2Input').select2({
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
                      "FieldLabel" : 'USERCODE',
                      "Indicator" : 'USERCODE',
                      "FieldList" : 'USERCODE',
                      "FilterQuery" : '',
                      "Distinct" : "no",
                      "ContextParams" : "",
                      "MaxRows" : "5000",
                      "command": "SELECT USERCODE, CONCAT(FIRSTNAME,' - ',USERCODE) ACTOR_NAME  FROM CSUSER WHERE USERCODE LIKE UPPER(N'%"+params.term +"%') OR FIRSTNAME LIKE UPPER(N'%"+params.term +"%') ORDER BY ACTOR_NAME",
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
                            id:$(this).find("USERCODE").text()
                        });
                    });
                    return { results: data };
                },
                error: function() {
                   alert("${tr.QUERY_BUILD_ERROR}"); 
                },
                cache: true
            }
        });
        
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
                      "command": "select T1.HDSPROFILE, T2.NODE_ID, T1.CT_DESCRIPTION, HDSNODE.NAME, CONCAT(T1.HDSPROFILE,'_',T2.NODE_ID) CATID,CONCAT(T1.CT_DESCRIPTION,' - ',HDSNODE.NAME) CATTEXT  from DMS_CTTYPE2 T1, DMSNODE_CTTYPE2 T2, HDSNODE WHERE T1.DKEY = T2.CONTENTTYPE_ID AND T1.TYPE = 'R' AND T2.NODE_ID = HDSNODE.DKEY AND T1.CT_DESCRIPTION LIKE UPPER(N'%"+params.term +"%') OR HDSNODE.NAME LIKE UPPER(N'%"+params.term +"%') ORDER BY CATTEXT",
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
                            id:$(this).find("CATID").text()
                        });
                    });
                    return { results: data };
                },
                error: function() {
                   alert("${tr.QUERY_BUILD_ERROR}"); 
                },
                cache: true
            }
        });

        $('#ServiceInput').select2({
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
                      "TableName" : "COM_DEPARTMENTS",
                      "FieldLabel" : '',
                      "Indicator" : '',
                      "FieldList" : '',
                      "FilterQuery" : '',
                      "Distinct" : "no",
                      "ContextParams" : "",
                      "MaxRows" : "5000",
                      "command": "select DEPARTMENT_NO ID, CONCAT(DEPARTMENT_NAME_ARB,' - ',DEPARTMENT_NO) TEXT FROM COM_DEPARTMENTS WHERE NEW_DEPARTMENT_NO IS NOT NULL AND DEPARTMENT_NAME_ARB LIKE UPPER(N'%"+params.term +"%')  ORDER BY TEXT",
                      "Where" : '',
                      "QueryMode" : 'INSERT'    
                    }
                    return query;
                  },
                processResults: function (result) { // parse the results into the format expected by Select2.
                	data =[];
                    $(result).find("record").each(function(){
                        data.push({
                            text:$(this).find("TEXT").text(),
                            id:$(this).find("ID").text()
                        });
                    });
                    return { results: data };
                },
                error: function() {
                   alert("${tr.QUERY_BUILD_ERROR}"); 
                },
                cache: true
            }           
        });
        
        $('#ActionsInput').select2({
        /*	data: function(){
        		var query = [];
        		query.push({text:"${tr.softdeleterecords}",id:'softdeleterecords'});
        		query.push({text:"${tr.deleteattachemnts}",id:'deleteattachemnts'});
        		query.push({text:"${tr.editlink}",id:'editlink'});
        		console.log(query);
        		
        		return query; 
        	}*/
        	data:[{text:"${tr.softdeleterecords}",id:'softdeleterecords'}, {text:"${tr.deleteattachemnts}",id:'deleteattachemnts'}, {text:"${tr.editlink}",id:'editlink'}]
        });        

}

function Clear() {
    $('#FromDateInput').val('');
    $('#ToDateInput').val('');
    $("#ContactsInput").select2().val('0').trigger("change");
    $("#ServiceInput").select2().val('0').trigger("change");
    $("#CategoryInput").select2().val('0').trigger("change");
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
	var users1Selected = $('#Users1Input').select2().val();
	var user1Names="";
	var users2Selected = $('#Users2Input').select2().val();
	var user2Names="";
	var categoriesSelected = $('#CategoryInput').select2().val();
	var catNames = "";
	var servicesSelected = $('#ServiceInput').select2().val();
	var deptNames = "";
	var actionsSelected = $('#ActionsInput').select2().val();
	var actionsNames = "";
	var fromHijri, toHijri, fromGreg, toGreg = '';
	
	if(users1Selected == null || users1Selected == '0')
		users1Selected = '';
	else{
		for(var u=0; u< users1Selected.length; u++){
			if(u+1 == users1Selected.length)
				user1Names += (($('#Users1Input').select2('data')[u].text).split(" - "))[0];
			else
				user1Names += (($('#Users1Input').select2('data')[u].text).split(" - "))[0]+" , ";
		}
	}
	
	if(users2Selected == null || users2Selected == '0')
		users2Selected = '';
	else{
		for(var u=0; u< users2Selected.length; u++){
			if(u+1 == users2Selected.length)
				user2Names += (($('#Users2Input').select2('data')[u].text).split(" - "))[0];
			else
				user2Names += (($('#Users2Input').select2('data')[u].text).split(" - "))[0]+" , ";
		}
	}

	if(servicesSelected == null || servicesSelected == '0')
		servicesSelected = '';
	else{
		for(var u=0; u< servicesSelected.length; u++){
			if(u+1 == servicesSelected.length)
				deptNames += (($('#ServiceInput').select2('data')[u].text).split(" - "))[0];
			else
				deptNames += (($('#ServiceInput').select2('data')[u].text).split(" - "))[0]+" , ";
		}
	}
	
	if($('#FromDateInput').val() == '' || $('#ToDateInput').val() == '' || categoriesSelected =='')
	{
		window.parent.alertMessage(resources_Warning, resources_PleaseFillRequired, '');
		return;
	}
	CompareDates();
	
	var inputValue = "Pdf"; 
//    var link 			= $('#projectPath').val();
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
    
	var hdsprofiles,nodeIds='';
	var categoriesSelectedTmp = '';
	if(actionsSelected == null || actionsSelected == '0')
		actionsSelected = '';
	else{
	    for(var u=0; u< actionsSelected.length; u++)
		{
	    	if(u+1 == actionsSelected.length)
	    		actionsNames += (($('#ActionsInput').select2('data')[u].text).split(" - "))[0];
			else
				actionsNames += (($('#ActionsInput').select2('data')[u].text).split(" - "))[0]+" , ";
		}
	}	
	categoriesSelectedTmp = [];
	if(categoriesSelected == null || categoriesSelected == '0')
		categoriesSelected = '';
	else{
	    for(var u=0; u< categoriesSelected.length; u++)
		{
	    	categoriesSelectedTmp.push($('#CategoryInput').select2('data')[u].id);
	    	if(u+1 == categoriesSelected.length)
	    		catNames += (($('#CategoryInput').select2('data')[u].text).split(" - "))[0];
			else
				catNames += (($('#CategoryInput').select2('data')[u].text).split(" - "))[0]+" , ";
	    	
	    	if(actionsSelected.indexOf("softdeleterecords")!=-1 || actionsSelected == '')
	    	{
	    		categoriesSelectedTmp.push((($('#CategoryInput').select2('data')[u].id).split("_"))[0]+"_"+"${sd.RecycleBinNode}");
	    	}
		}
	}
	    
    var date = new Date();
    var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
    var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
    
    selectPrompt(resources_ChooseFileFormat, "", function (inputValue) {
    	var user1SelectedSql = " and 1=1 ";
    	if(users1Selected != null && users1Selected != "") 
    		user1SelectedSql = " and t3.dkey in ("+users1Selected+")";
    	var user2SelectedSql = " and 1=1 ";
    	if(users2Selected != null && users2Selected != "") 
    		user2SelectedSql = " and t4.usercode in ("+users2Selected+")";    	
    	
    	var servicesSelectedSql = " and 1=1 ";
    	if(servicesSelected != null && servicesSelected != "") 
    		servicesSelectedSql = " and t3.DEPARTMENT_NO in ('"+servicesSelected.toString().replace(",","','") + "'"+")";
    	if(actionsSelected != null && actionsSelected != "") 
    		actionsSelectedSql = " T1.ACTION_NAME in ('"+actionsSelected.toString().replace(",","','") + "'"+")";
    	else
    		{
    		actionsSelectedSql = " T1.ACTION_NAME in ('softdeleterecords','deleteattachemnts','editlink')";
    		}
    	var paramNames="fromGreg~~toGreg~~from~~to~~todayHijri~~users1Selected~~users2Selected~~servicesSelected~~categoriesSelected~~actionsSelected~~createdUser~~deptNames~~user1Names~~user2Names~~catNames~~actionsNames~~imagePath";
    	var paramValues=fromGreg +"~~"+toGreg+"~~"+fromHijri+"~~"+toHijri+"~~"+currentHijriStr+"~~"+user1SelectedSql+"~~"+user2SelectedSql+
    	"~~"+servicesSelectedSql+"~~'"+categoriesSelectedTmp.toString().replace(",","','") + "'"+"~~"+actionsSelectedSql+"~~"+"${se.firstname}"
    	+"~~"+deptNames+"~~"+user1Names+"~~"+user2Names+"~~"+catNames+"~~"+actionsNames+"~~"+"${sd.core-contextpath}"+"/apps/core/images/frameset/home/";
    	var reportName = 'AuditTrailReport';
    	var url = document.getElementById("ActionsUrlHidden").value + "showreport&UseFM=yes&output="+inputValue
    	+"&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" + reportName + "&paramNames="+paramNames+"&paramValues="+paramValues
    	window.open(url);
    });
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
            window.parent.alertMessage(resources_Warning, resources_InvalidDateFormat, '');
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
        cancelButtonText: "${tr.Cancel}",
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