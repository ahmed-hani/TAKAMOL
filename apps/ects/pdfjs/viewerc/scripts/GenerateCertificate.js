$(document).ready(function () {
	var calendarType = 'gregorian';
	var calendarLanguage = '${se.language1}';
	InitializeDatePicker(calendarType, calendarLanguage, true);
});
function InitializeDatePicker(calendarType, calendarLanguage, disableOldDate) {

    var calendar = $.calendars.instance();
    var formats = ['mm/dd/yyyy', 'M d, yyyy', 'MM d, yyyy',
        'mm/dd/yy', 'dd/mm/yyyy', 'mm/dd/yyyy (\'w\'w)',
        '\'Day\' d \'of\' MM, YYYY', calendar.ATOM, calendar.COOKIE,
        calendar.FULL, calendar.ISO_8601, calendar.JULIAN,
        calendar.RFC_822, calendar.RFC_850, calendar.RFC_1036,
        calendar.RFC_1123, calendar.RFC_2822, calendar.RSS,
        calendar.TICKS, calendar.TIMESTAMP, calendar.W3C];

    var cal = $.calendars.instance(calendarType, calendarLanguage);
    if (calendarLanguage == "en-us") {
        calendarLanguage = '';
        cal = $.calendars.instance(calendarType);
    }
    if (typeof disableOldDate != "undefined") {
        var yesterday = new Date();
        //yesterday.setDate(new Date().getDate() - 1);

        var minDateVal = (yesterday.getDate()) + "/" + (yesterday.getMonth() + 1) + "/" + yesterday.getFullYear();

        $(".calendarPicker").calendarsPicker({ calendar: cal, minDate: convertDates('gregorian', calendarType, yesterday.getFullYear(), yesterday.getMonth() + 1, yesterday.getDate()), dateFormat: 'dd/mm/yyyy' });
    } else {
        $(".calendarPicker").calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy' });
    }

}

function convertDates(fromCalendarType, toCalendareType, year, month, day) {
    var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
    var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
    return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}



function alertMessage(title, message, confirmButtonText) {
    swal({
        title: title,
        text: message,
        confirmButtonText: confirmButtonText,
        confirmButtonColor: "#3498DB",
        customClass: "ButtonFullWidth",
        cancelButtonText: resources_Cancel
    });
}

function saveCertficate_click()
{
	if(!validateBeforeGenerate())
		return;
	var userCode = $('#UserComboBox').val();
	var firstName = $('option:selected').attr('custom1');
	var lastName = $('option:selected').attr('custom2');
	var orgUnit = $('#orgUnitInput').val();
	var  organization = $('#organizationInput').val();
	var city = $('#cityInput').val();
	var state = $('#stateInput').val();
	var twoLetters = $('#twoLetterInput').val();
	var password = $('#PwdInput').val();
	var endValidity = $('#validityDate').val();
	
	var data = {
	        pin: "123",
	        userCode:userCode,
	        firstName: firstName,
	        lastName: lastName, 
	        signatureEntryId: "123",
	        organizationUnit: orgUnit,
	        organization: organization,
	        city: city,
	        state: state,
	        twoLetterCC: twoLetters,
	        pswd: password,
	        validity : endValidity
	    }
	var params 	= JSON.stringify(data);
    params 		= JSON.parse(params);
    var pfxPath = "";
	try
	{
		CallWebMethod("EctsPdfjsViewerConnector?C=generatecertificate", params, 
				function (form, action,path,response)
				{
		        	if(action == "success")
		        	{
		        		pfxPath = form.path;
		        	}
		        	
		            $.fileDownload( "EctsPdfjsViewerConnector?C=downloadpfx",
		              	   {  
		                 			data :
		                 			{
		                 				"path": pfxPath
		                 			}
		              	   
		         	          		,successCallback: function(url)
		         	        			{   
		         	          			
		         	          			alertMessage(resources_Success, resources_Success, resources_Okay);
		         	          			window.parent.CloseDialog(0);
		                 		        }
		                 		       ,failCallback: function(html, url)
		                 		        {
		                 		    	   alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);
		                 		        }
		              	   });
			
				}, 
				function (responseText){alertMessage(resources_Error, resources_ErrorHasOccured, resources_Okay);});	
    
	}
	catch(e)
	{
		e.message;
	}

}

function validateBeforeGenerate()
{
	//User is mandatory
	if($('#UserComboBox').val() == '-1' || $('#PwdInput').val() == '' || $('#validityDate').val() == '' )
	{
		//window.parent.parent.alertMessage(resources_Warning, resources_FillAllFields, resources_Okay);
		
		window.parent.alertMessage(resources_Warning, resources_FillAllFields, resources_Okay);
		return false;
	}
	
	else if ($('#PwdInput').val().length < 6)
	{
		window.parent.alertMessage(resources_Warning, "${tr.wrongpassword}", resources_Okay);
		//window.parent.parent.alertMessage(resources_Warning, "${tr.wrongpassword}", resources_Okay);
		return false;
	}
	
	return true;

}