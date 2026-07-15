$(document).ready(function () {
	var Store = [];
	var SelectedIndex;
   /* ShowReportBlock();*/
    
    InitializeDatePicker('islamic', calendarLanguage);
    InitializeForm();
    $(window).focus();
    $(window).keypress(function (e) {
        if (e.which == 13) {
            Search();
            e.preventDefault();
        }
    });
    
    FillFromCombo();
    FillExternalCombo();
    FillInternalTo();
    FillUsersCombo();
})

function InitializeForm()
{
	var currentDateS = new Date();
    var day = currentDateS.getDate();
    var month = currentDateS.getMonth();
    var year = currentDateS.getFullYear();
    var hijriss = gregorianHijriConvert(day, month+1, year);
    searchYear = hijriss.year;
	$('#yearInput').val(hijriss.year);
	
	/*$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getrecieptNotecombos&token=' + document.getElementById("TokenHidden").value + "&category=Outgoing" 
    }).then(function (result) {
    	FillSourceCombo(result.From);
    	FillTargetCombo(result.To);
    	FillSideFlagCombo(result.SideFlags);
    	FillDeliveryTypeCombo(result.DeliveryTypes);
    	FillSignedByCombo(result.SignedBy);
    });
	
	FillTransactionTypeCombo();*/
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
    $('#FromRefInput').val('');
    $('#ToRefInput').val('');
//    $("#cmbFromTransfer").select2().val('0').trigger("change");
//    $("#cmbToTransfer").select2().val('0').trigger("change");
    $("#cmbToTransfer").val('').trigger('change');
    $("#cmbToTransferInt").val('').trigger('change');
    //Search();
}

/*var isOpened = false;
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
}*/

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
	    var departments 	= document.getElementById("userDepartments").value;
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
			        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
			        var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];;
		    		  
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
	    
	    var whereStatement = ' year = ' + selectedYear;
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
	    
	    var referenceFilter = "";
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
		    	//referenceFilter = "reference_number = '" + fromRef + "' "; 
		    	referenceFilter = "(  REFERENCE_NUMBER like '%" + fromRef + "%' OR (REFERENCE_NUMBER = '"+$('#FromRefInput').val().trim()+"' and YEAR = "+selectedYear+")) ";
	    	}
	    	else
	    	{
	    		if(toRef)
	    		{
	    			toRef = selectedYear + "/" + toRef;
	    	    	//referenceFilter = "reference_number = '" + toRef + "' ";
	    	    	referenceFilter = "(  REFERENCE_NUMBER like '%" + toRef + "%' OR (REFERENCE_NUMBER = '"+$('#ToRefInput').val().trim()+"' and YEAR = "+selectedYear+")) ";
	    		}
	    	}
	    }
	    
//	    var sourceFilter = "TRANSFER_FROM_DEPT like ('%%') ";
	    var sourceFilter = "";
	    if(source != '0')
	    {
	    	sourceFilter = "TRANSFER_FROM_DEPT = '" + source + "' ";
	    }
	    
//	    var targetFilter = "transfer_to_dept like ('%%') ";
	    var targetFilter = "";
	    if(target != '0')
	    {
	    	targetFilter = "transfer_to_dept = '" + target + "' ";
	    }
	    
//	    var sideFlagFilter = "to_side_flag like ('%%') ";
	    var sideFlagFilter = "";
	    if(sideFlag != '0')
	    {
	    	sideFlagFilter = "to_side_flag = " + sideFlag + " ";
	    }
	    
//	    var transactionTypeFilter = "transfer_type like ('%%') ";
	    var transactionTypeFilter = "";
	    if(transactionType != '0')
	    {
	    	transactionTypeFilter = "transfer_type = '" + transactionType + "' ";
	    }
	    
//	    var deliveryTypeFilter = "to_delivery_type like ('%%') ";
	    var deliveryTypeFilter = "";
	    if(dateFilter != "")
	    {
	    	whereStatement += " and " +  dateFilter ;
	    }
	    if(referenceFilter != "")
	    {
	    	whereStatement += " and " +  referenceFilter ;
	    }
	    
	    /*whereStatement = dateFilter + " and " + referenceFilter ;
	    if(sourceFilter != "")
	    	whereStatement += " and " +  sourceFilter;
	    if(targetFilter != "")
	    	whereStatement += " and " + targetFilter; 
	    if(sideFlagFilter != "")
		    whereStatement += " and " + sideFlagFilter ;
	    if(transactionTypeFilter != "")
		    whereStatement += " and " + transactionTypeFilter; 
	    if(deliveryTypeFilter != "")
		    whereStatement += " and " + deliveryTypeFilter ;
	    if(signedByFilter != "")
		    whereStatement += " and " + signedByFilter;*/
	    
	    /*var array = [];
	    array  = departments.split(",")
	    
	    var where = "";
	    if(array.length > 100)
	    {
	    	where = " type = 'Outgoing' and transfer_to_dept is not null and " + whereStatement;
	    }
	    else
	    {
	    	where = " type = 'Outgoing' and transfer_from_dept in (" + departments + ") and transfer_to_dept is not null and " + whereStatement;
	    }*/
	    
	    if ($("#cmbToTransfer").val() != null  && $("#cmbToTransfer").val() != '' && $("#cmbToTransfer").val() != 'null' && $("#cmbToTransfer").val() != '0')
    	{
	    	whereStatement+= " and transfer_to_dept = '" +$("#cmbToTransfer").val()+"' and isexternal = 1 ";
    	}
	    if ($("#cmbToTransferInt").val() != null  && $("#cmbToTransferInt").val() != '' && $("#cmbToTransferInt").val() != 'null' && $("#cmbToTransferInt").val() != '0')
	    {
	    	whereStatement+= " and transfer_to_dept = '" + $("#cmbToTransferInt").val()+"' ";
	    }
	    if ($("#cmbFromTransfer").val() != null  && $("#cmbFromTransfer").val() != '' && $("#cmbFromTransfer").val() != 'null' && $("#cmbFromTransfer").val() != '0')
    	{
	    	whereStatement+= " and transfer_from_dept = '"+$("#cmbFromTransfer").val()+"' ";
    	}
	    if ($("#cmbFromUserTransfer").val() != null  && $("#cmbFromUserTransfer").val() != '' && $("#cmbFromUserTransfer").val() != 'null' && $("#cmbFromUserTransfer").val() != '0')
	    {
	    	whereStatement+= " and transfer_from = '"+$("#cmbFromUserTransfer").val()+"'";
	    }

	    document.getElementById('grid_ifr').name=whereStatement;
	    //var url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName=CTS_FOLDER_TRANSFER_RECIEPT_AR&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=false&disableHeaderWhere=true&OrderBy=FOLDER_ID ASC&Where="+where;
        var url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=CTS_FOLDER_TRANSFER_RECIEPT_OUT&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=false&disableHeaderWhere=true&OrderBy=FOLDER_ID ASC&Where="+whereStatement;

	    document.getElementById("grid_ifr").src=url
	    GetHomeParentWindow(window).HideMask();
//      var data = result.AdvancedSearchGlobalResult;
      $("#DisplaySearchResult").show();
//      var columns = [];
//      columns = GetColumns(data);
//      if ($('#SearchDataTable tbody tr').length > 0) {
//          var table = $('#SearchDataTable').DataTable();
//          table.destroy();
//          $('#SearchDataTable').empty();
//      }
//      BuildDataGrid(columns, data, "SearchDataTable");
      isOpened = false;
      MaximizeSearchResults();
	}
}

/*function ShowReportBlock() {
    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('SearchForm').clientHeight;
    $("#DisplaySearchResult").css("height", calculatedHeight);
    $("#DisplaySearchResult").show();
}*/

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

function FillFromCombo() 
{
	var url = document.getElementById("ActionsUrlHidden").value;
    if (GetQueryString('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'addressbookallinternalstructuresandcontacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbFromTransfer').select2({
        data: []
    });
    $('#cmbFromTransfer').select2({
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
            	transfersContacts = [];
            	transfersContacts.push({ id: '0', text: " ", selected: true });
        		var delegationGctId = GetQueryString('delegationGctId');
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                transfersContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
        	            }
                   }
                }
                return { results: transfersContacts };
            },
            cache: true
        }
    });
}

function FillExternalCombo() {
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


function FillInternalTo() 
{
	var url = document.getElementById("ActionsUrlHidden").value;
    if (GetQueryString('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'addressbookallinternalstructuresandcontacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbToTransferInt').select2({
        data: []
    });
    $('#cmbToTransferInt').select2({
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
            	transfersToIntContacts = [];
            	transfersToIntContacts.push({ id: '0', text: " ", selected: true });
        		var delegationGctId = GetQueryString('delegationGctId');
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
        	            }
                   }
                }
                return { results: transfersToIntContacts };
            },
            cache: true
        }
    });
}

function FillUsersCombo() {
	var sendingURL = document.getElementById("ActionsUrlHidden").value + 'getallusers';
	sendingURL += '&token=' + document.getElementById("TokenHidden").value;
	var rtlVal = "ltr";
	if($("#LanguageHidden").val().toUpperCase()=="AR")
		rtlVal = "rtl";
	
	$('#cmbFromUserTransfer').select2({
		data: []
	});
	
	$('#cmbFromUserTransfer').select2({
		minimumInputLength: 2,
		placeholder: TransferSearchCont ,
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
					transfersToContacts.push({ id: result[i].usercode, text: result[i].firstname_ar+" "+ result[i].lastname_ar + " - " + result[i].usercode});
				}
				return { results: transfersToContacts };
			},
			cache: true
		}
	});
}
