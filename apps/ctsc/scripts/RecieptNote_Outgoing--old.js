$(document).ready(function () {
	var Store = [];
	var SelectedIndex;
    ShowReportBlock();
    
    InitializeDatePicker('islamic', calendarLanguage);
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
	var currentHijriDate = gregorianHijriConvert( date.getDate(),date.getMonth()+1, date.getFullYear());
	var currentYear = currentHijriDate.year;
	$('#yearInput').val(currentYear);
	
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getrecieptNotecombos&token=' + document.getElementById("TokenHidden").value + "&category=Outgoing" 
    }).then(function (result) {
    	FillSourceCombo(result.From);
    	FillTargetCombo(result.To);
    	FillSideFlagCombo(result.SideFlags);
    	FillDeliveryTypeCombo(result.DeliveryTypes);
    	FillSignedByCombo(result.SignedBy);
    });
	
	FillTransactionTypeCombo();
}

function FillSourceCombo(data)
{
	var htmlCategory = "";
    htmlCategory += "<option value='0' selected>" + resources_All + "</option>";
    for (var i = 0; i < data.length; i++) {
        	/*if(result[i].Code > 100)
        	{*/
        		htmlCategory += "<option value='" + data[i].Id + "'>" + data[i].FullNameAr + "</option>";
        	/*}*/
    }
        
    $('#sourceInput').html(htmlCategory);
}

function FillTargetCombo(data)
{
	var htmlCategory = "";
    	htmlCategory += "<option value='0' selected>" + resources_All + "</option>";
        for (var i = 0; i < data.length ; i++) {
            if (data[i].ForGrouping != true && data[i].IsCustomStructure != true) {
               htmlCategory += "<option value='" + data[i].Id + "'>" + data[i].FullNameAr + "</option>";
            }
        }
        
        $('#targetInput').html(htmlCategory);
}

function FillSideFlagCombo(data)
{
	var htmlCategory = "";
		htmlCategory += "<option value='0' selected>" + resources_All + "</option>";
		for (var i = 0; i < data.length ; i++) {
			htmlCategory += "<option value='" + data[i].Value + "'>" + data[i].TextAr + "</option>";
		}
		
		$('#organizationTypeInput').html(htmlCategory);
}

function FillDeliveryTypeCombo(data)
{
	var htmlCategory = "";
	htmlCategory += "<option value='0' selected>" + resources_All + "</option>";
	for (var i = 0; i < data.length ; i++) {
		htmlCategory += "<option value='" + data[i].Value + "'>" + data[i].TextAr + "</option>";
	}
	
	$('#deliveryTypeInput').html(htmlCategory);
}

function FillSignedByCombo(data)
{
	var htmlCategory = "";
	htmlCategory += "<option value='0' selected>" + resources_All + "</option>";
	for (var i = 0; i < data.length ; i++) {
		htmlCategory += "<option value='" + data[i].Value + "'>" + data[i].TextAr + "</option>";
	}
	
	$('#signedByInput').html(htmlCategory);
}

function FillTransactionTypeCombo(data)
{
	var htmlCategory = "";
	htmlCategory += "<option value='0' selected>" + resources_All + "</option>";
	htmlCategory += "<option value='TO' >" + resources_TO + "</option>";
	htmlCategory += "<option value='CC'>" + resources_CC + "</option>";
	
	$('#transactionTypeInput').html(htmlCategory);
}

function Clear() {
    $('#FromDateInput').val('');
    /*$('#UserInputHidden').val('0');*/
   /* $("#UserInput").scombobox('val', 'All');*/
    $('#ToDateInput').val('');
    Search();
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

function Search() {
    
	if(CompareDates())
	{
		$("#hidden_print").show();
	    
	    var fromDateHijri = $('#FromDateInput').val();
	    var toDateHijri = $('#ToDateInput').val();
	    var sessionUser = $('#username').val();
	    var sessionUserCode = $('#ContactGcIdHidden').val();
	    var userDepartments 	= document.getElementById("userDepartments").value;
	    var selectedYear = $('#yearInput').val();
	    var fromRef = $('#FromRefInput').val();
	    var toRef = $('#ToRefInput').val();
	    var source = $('#sourceInput').val();
	    var target = $('#targetInput').val();
	    var sideFlag = $('#organizationTypeInput').val();
	    var transactionType = $('#transactionTypeInput').val();
	    var deliveryType = $('#deliveryTypeInput').val();
	    var signedBy = $('#signedByInput').val();
	    var category = $('#CategoryInput').val();
	    
	    $("#hidden_print").click(function(){ 
	    	var transferId = '';
			var folderId = '';
		        var table = document.getElementById("grid_ifr").contentWindow.table;
		        var selectedRows = table.rows('.selected').data();
		        
		        if(selectedRows.length > 0)
		        {
			        for(var i=0;i<selectedRows.length;i++)
			    	{
			        	if (transferId != '') {
							// This will be replaced by "," in server side. Workarround for a current bug
							transferId += "/COMMA/";
						}
						if (folderId != '') {
							// This will be replaced by "," in server side. Workarround for a current bug
							folderId += "/COMMA/";
						}
						transferId += selectedRows[i].TRANSFER_ID;
						folderId += selectedRows[i].FOLDER_ID;
			    	}
			        
			        var date = new Date();
					  var currentHijriDate = gregorianHijriConvert( date.getDate(),date.getMonth()+1, date.getFullYear());
					  var currentHijriStr = currentHijriDate.year+"/"+currentHijriDate.month+"/"+currentHijriDate.day
		    		  
			        var paramNames = "transferIds,folderIds,username,depName,fullName,currentHijriDate";
					var paramValues = transferId+ ","+ folderId + "," + document.getElementById("ContactGcIdHidden").value+","+document.getElementById("departmentName").value + "," + document.getElementById("username").value + "," + currentHijriStr;
					
					var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
						+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=recieptNote_Outgoing&paramNames="
						+ paramNames + "&paramValues="
						+ paramValues;
					window.open(url);
		        }
		        else
		        {
		        	Alert(resources_SelectAtLeastOneRow);
		        }
	    });
	    
	    var whereStatement = '';
	    var dateFilter = ' 1=1 ';
	    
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
	    
	    if(fromDateGreg && toDateGreg)
	    {
	    	dateFilter = "TO_DATE(transfer_date,'DD-MM-YY') >= TO_DATE('"+fromDateGreg+"','DD-MM-YY')"  + " and TO_DATE(transfer_date,'DD-MM-YY') <= TO_DATE('"+toDateGreg+"','DD-MM-YY')";
	    }
	    else
	    {
	    	if(fromDateGreg)
	    	{
	    		dateFilter = "TO_DATE(transfer_date,'DD-MM-YY') >= TO_DATE('"+fromDateGreg+"','DD-MM-YY')"; 
	    	}
	    	else
	    	{
	    		if(toDateGreg)
	    		{
	    			dateFilter = "TO_DATE(transfer_date,'DD-MM-YY') <= TO_DATE('"+toDateGreg+"','DD-MM-YY')";
	    		}
	    	}
	    }
	    
	    var referenceFilter = "reference_number like ('" + selectedYear + "/%')";
	    if(fromRef && toRef)
	    {
	    	fromRef = selectedYear + "/" + fromRef;
	    	toRef = selectedYear + "/" + toRef;
	    	referenceFilter = "reference_number >= '" + fromRef + "' and reference_number <= '" + toRef + "' "; 
	    }
	    else
	    {
	    	if(fromRef)
	    	{
	    		fromRef = selectedYear + "/" + fromRef;
		    	referenceFilter = "reference_number = '" + fromRef + "' "; 
	    	}
	    	else
	    	{
	    		if(toRef)
	    		{
	    			toRef = selectedYear + "/" + toRef;
	    	    	referenceFilter = "reference_number = '" + toRef + "' ";
	    		}
	    	}
	    }
	    
	    var sourceFilter = "TRANSFER_FROM_DEPT like ('%%') ";
	    if(source != '0')
	    {
	    	sourceFilter = "TRANSFER_FROM_DEPT = '" + source + "' ";
	    }
	    
	    var targetFilter = "transfer_to_dept like ('%%') ";
	    if(target != '0')
	    {
	    	targetFilter = "transfer_to_dept = '" + target + "' ";
	    }
	    
	    var sideFlagFilter = "to_side_flag like ('%%') ";
	    if(sideFlag != '0')
	    {
	    	sideFlagFilter = "to_side_flag = " + sideFlag + " ";
	    }
	    
	    var transactionTypeFilter = "transfer_type like ('%%') ";
	    if(transactionType != '0')
	    {
	    	transactionTypeFilter = "transfer_type = '" + transactionType + "' ";
	    }
	    
	    var deliveryTypeFilter = "to_delivery_type like ('%%') ";
	    if(deliveryType != '0')
	    {
	    	deliveryTypeFilter = 'to_delivery_type = ' + deliveryType + " ";
	    }
	    
	    var signedByFilter = "signed_by like ('%%') ";
	    if(signedBy != '0')
	    {
	    	signedByFilter = "signed_by = " + signedBy + " ";
	    }
	    
	    whereStatement = dateFilter + " and " + referenceFilter + " and " +  sourceFilter + " and " + targetFilter + " and " + sideFlagFilter + " and " + transactionTypeFilter + " and " + deliveryTypeFilter + " and " + signedByFilter;
	    
	    var where = " type = 'Outgoing' and ((transfer_from_dept in (" + userDepartments + ") and transfer_status = 'Closed') OR (transfer_to_dept in ("+userDepartments+") and transfer_status = 'Inbox')) and " + whereStatement;
	    //alert(where);
	    document.getElementById('grid_ifr').name=where;
	    var url = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName=CTS_FOLDER_TRANSFER_" + $('#LanguageHidden').val() + "&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=true&Where="+where;
	    document.getElementById("grid_ifr").src=url
	}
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

/*function SaveUserInput() {
    if (document.getElementById('UserInput').innerText == undefined || document.getElementById('UserInput').innerText == null) {
        $("#UserInputHidden").val(null);
    }
    else {
        $('#UserInputHidden').val($('#UserInput').scombobox('val'));
    }
}*/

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
            Alert(resources_InvalidDateFormat);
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
