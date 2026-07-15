$(document).ready(function() {
	var Store = [];
	var SelectedIndex;

	InitializeDatePicker('islamic', calendarLanguage);
	InitializeForm();
	$(window).focus();
	$(window).keypress(function(e) {
		if (e.which == 13) {
			Search();
			e.preventDefault();
		}
	});
	BuildMainMenu();
})
function VisualTrack() {
	debugger;
	var table = document.getElementById("grid_ifr").contentWindow.table;
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length == 1) {
        	
        	 var url = showPage +"Templates/TransferVisualTracking.html&UseFM=yes&DocumentId=" + (selectedRow[0].TRANSFER_ID);
             window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
	
	    /*var data = table.rows('.selected').data()[0];
           // var url = showPage + "Templates/TransferVisualTracking.html&UseFM=yes&DocumentId=" + selectedRow[0].BaseDocument.DocumentId;
	    var url = "Templates/TransferVisualTracking.html&UseFM=yes&DocumentId=" + selectedRow[0].FOLDER_ID;
	    var title = resources_ESVisualTracker + " | " + selectedRow[0].REFERENCE_NUMBER + " (" +
            selectedRow[0].BaseDocument.DocumentCategory.Name + ")";
	    // window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
             window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false, undefined, "visualTrackerClass");
        */} else {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
        }
}
function refreshGrid()
{
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	//BuildDataTable();
}
 
 function EditCorrespondence() {
	debugger;
	var table = document.getElementById("grid_ifr").contentWindow.table;
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length == 1) {
        	
    	   var url = showPage + "Templates/Followup_CategoryUpdate.html&UseFM=yes&TransferId=" + (selectedRow[0].TRANSFER_ID);
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 600, 400, resources_SetDueDate, false, false,refreshGrid);
	
	    /*var data = table.rows('.selected').data()[0];
           // var url = showPage + "Templates/TransferVisualTracking.html&UseFM=yes&DocumentId=" + selectedRow[0].BaseDocument.DocumentId;
	    var url = "Templates/TransferVisualTracking.html&UseFM=yes&DocumentId=" + selectedRow[0].FOLDER_ID;
	    var title = resources_ESVisualTracker + " | " + selectedRow[0].REFERENCE_NUMBER + " (" +
            selectedRow[0].BaseDocument.DocumentCategory.Name + ")";
	    // window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
             window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false, undefined, "visualTrackerClass");
        */} else {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
        }
}

 

 

function InitializeForm() {
	  var type = [];
      
	    type.push({ id: '4', text: resources_followup_individuals });
	   type.push({ id: '5', text: resources_followup_compancies });
	   type.push({ id: '6', text: resources_followup_Diwan });
	   type.push({ id: '7', text: resources_followup_fasad });
	   type.push({ id: '8', text: resources_followup_moarkba });
	   type.push({ id: '9', text: resources_followup_takeak });
	   type.push({ id: '1', text: resources_followup_takhsees_araadi });
	   type.push({ id: '2', text: resources_followup_monah });
	  // type.push({ id: '3', text: resources_followup_all, selected: true });
	  
	$('#TypeInput').select2({
		data : type
	});

}
function BuildMainMenu() {
	BuildMenu(document.getElementById('TokenHidden').value, 'CTS_GRID',
			GetQueryString('NodeId'), '0', 'apps/ctsc/images/Resources/',
			'tb_GridActions');
}

 
function Clear() {
	$('#FromDateInput').val('');
	/* $('#UserInputHidden').val('0'); */
	/* $("#UserInput").scombobox('val', 'All'); */
	$('#ToDateInput').val('');
	$('#FromRefInput').val('');
	$('#ToRefInput').val('');
	// $("#cmbFromTransfer").select2().val('0').trigger("change");
	// $("#cmbToTransfer").select2().val('0').trigger("change");
	// Search();
}

function LoadReportIframe(IframeSrc) {
	document.getElementById("ReportIframe").src = window.location.href
			.substring(0, window.location.href.indexOf("ReportForms"))
			+ IframeSrc;
}

function Search() {
	debugger;

	if (CompareDates()) {
		$("#hidden_print").show(); 
		$("#hidden_print_xls").show();
		var fromDateHijri = $('#FromDateInput').val();
		var toDateHijri = $('#ToDateInput').val();
            fromDateHijri = $('#FromDueDateInput').val();
		  toDateHijri = $('#ToDueDateInput').val();
		$("#hidden_print")
				.click(
						function() {
							/*
							 * window.parent.selectPrompt("resources_ChooseFileFormat",
							 * "", function (inputValue) {
							 */

							var fromDateHijri = $('#FromDueDateInput').val();
							var toDateHijri = $('#ToDueDateInput').val();

							var dateFilter = '';
							var fromDateGreg = '';
							if (fromDateHijri) {
								fromDateGreg = convertDates('islamic',
										'gregorian',
										fromDateHijri.split("/")[2],
										fromDateHijri.split("/")[1],
										fromDateHijri.split("/")[0])
							}

							var toDateGreg = '';
							if (toDateHijri) {
								toDateGreg = convertDates('islamic',
										'gregorian', toDateHijri.split("/")[2],
										toDateHijri.split("/")[1], toDateHijri
												.split("/")[0])
							}

							fromDateHijri = fromDateHijri.split("/")[2] + '-'
									+ fromDateHijri.split("/")[1] + '-'
									+ fromDateHijri.split("/")[0];
							toDateHijri = toDateHijri.split("/")[2] + '-'
									+ toDateHijri.split("/")[1] + '-'
									+ toDateHijri.split("/")[0];

							var date = new Date();
							var res = convertDates('gregorian', 'islamic', date
									.getFullYear(), date.getMonth() + 1, date
									.getDate());
							var gregDate = date.getFullYear() + "-"
									+ (date.getMonth() + 1) + "-"
									+ date.getDate();
							res = res.split("/")[2] + "-" + res.split("/")[1]
									+ "-" + res.split("/")[0];
							var sessionUser = $('#username').val();
							var sessionUserCode = $('#ContactGcIdHidden').val();
							var depName = document
									.getElementById("departmentName").value;
							debugger;
							var type = $('#TypeInput').val();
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
							var paramNames = "currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,Fallowup_Category,Category";
							var paramValues = res + "," + gregDate + ","
									+ sessionUser + "," + fromDateGreg + ","
									+ toDateGreg + "," + fromDateHijri + ","
									+ toDateHijri + "," + type + "," + Category ;
							var reportName = 'Fallowup_Category';

							var radioValue = $(
									"input[name='ReportType']:checked").val();
							switch (radioValue) {
							case "ReportType_all":
								reportName = 'Fallowup_Category';
								break;
							case "ReportType_Amant":
								reportName = 'Fallowup_Category_out';
								break;
							default: {
								reportName = 'Fallowup_Category_Edit';
								reportName = 'Fallowup_Category_EditPDF';
							paramNames += ",output"  ;
							paramValues +=   ",PDF" ;
							}
								
							}

 							var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="
									+ reportName
									+ "&paramNames="
									+ paramNames
									+ "&paramValues=" + paramValues
							window.open(url);
						});
		
		$("#hidden_print_xls")
		.click(
				function() {
					/*
					 * window.parent.selectPrompt("resources_ChooseFileFormat",
					 * "", function (inputValue) {
					 */

					var fromDateHijri = $('#FromDueDateInput').val();
					var toDateHijri = $('#ToDueDateInput').val();

					var dateFilter = '';
					var fromDateGreg = '';
					if (fromDateHijri) {
						fromDateGreg = convertDates('islamic',
								'gregorian',
								fromDateHijri.split("/")[2],
								fromDateHijri.split("/")[1],
								fromDateHijri.split("/")[0])
					}

					var toDateGreg = '';
					if (toDateHijri) {
						toDateGreg = convertDates('islamic',
								'gregorian', toDateHijri.split("/")[2],
								toDateHijri.split("/")[1], toDateHijri
										.split("/")[0])
					}

					fromDateHijri = fromDateHijri.split("/")[2] + '-'
							+ fromDateHijri.split("/")[1] + '-'
							+ fromDateHijri.split("/")[0];
					toDateHijri = toDateHijri.split("/")[2] + '-'
							+ toDateHijri.split("/")[1] + '-'
							+ toDateHijri.split("/")[0];

					var date = new Date();
					var res = convertDates('gregorian', 'islamic', date
							.getFullYear(), date.getMonth() + 1, date
							.getDate());
					var gregDate = date.getFullYear() + "-"
							+ (date.getMonth() + 1) + "-"
							+ date.getDate();
					res = res.split("/")[2] + "-" + res.split("/")[1]
							+ "-" + res.split("/")[0];
					var sessionUser = $('#username').val();
					var sessionUserCode = $('#ContactGcIdHidden').val();
					var depName = document
							.getElementById("departmentName").value;
					debugger;
					var type = $('#TypeInput').val();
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
 							var paramNames = "currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,Fallowup_Category,Category";
							var paramValues = res + "," + gregDate + ","
									+ sessionUser + "," + fromDateGreg + ","
									+ toDateGreg + "," + fromDateHijri + ","
									+ toDateHijri + "," + type + "," + Category ;
					var reportName = 'Fallowup_Category';

					var radioValue = $(
							"input[name='ReportType']:checked").val();
					switch (radioValue) {
					case "ReportType_all":
						reportName = 'Fallowup_Category';
						break;
					case "ReportType_Amant":
						reportName = 'Fallowup_Category_out';
						break;
					 	default: {
							reportName = 'Fallowup_Category_Edit';
							paramNames += ",output"  ;
							paramValues +=   ",XLS" ;
							}
					}

					debugger
					 
					var url = "CTSC?C=showreport&UseFM=yes&output=XLS&SignatureInfo=false&UserInfo=false&ImagePath=false&code="
							+ reportName
							+ "&paramNames="
							+ paramNames
							+ "&paramValues=" + paramValues
					window.open(url);
				});
		
		debugger;
		var type = $('#TypeInput').val();
	    var whereStatement = ' FOLLOWUP_CATEGORY_TYPE = ' + type;
		var dateFilter = '';
		

		var fromDateGreg = '';
		if (fromDateHijri) {
			fromDateGreg = convertDates('islamic', 'gregorian', fromDateHijri
					.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri
					.split("/")[0])
		}

		var toDateGreg = '';
		if (toDateHijri) {
			toDateGreg = convertDates('islamic', 'gregorian', toDateHijri
					.split("/")[2], toDateHijri.split("/")[1], toDateHijri
					.split("/")[0])
		}


		if (fromDateGreg && toDateGreg) {
			dateFilter = "TO_DATE(CREATION_DATE,'DD-MM-YY') >= TO_DATE('"
					+ fromDateGreg + "','DD-MM-YY')"
					+ " and TO_DATE(CREATION_DATE,'DD-MM-YY') <= TO_DATE('"
					+ toDateGreg + "','DD-MM-YY')";
		} else {
			if (fromDateGreg) {
				dateFilter = "TO_DATE(CREATION_DATE,'DD-MM-YY') >= TO_DATE('"
						+ fromDateGreg + "','DD-MM-YY')";
			} else {
				if (toDateGreg) {
					dateFilter = "TO_DATE(CREATION_DATE,'DD-MM-YY') <= TO_DATE('"
							+ toDateGreg + "','DD-MM-YY')";
				}
			}
		}
		 if(dateFilter != "")
		    {
		    	whereStatement += " and " +  dateFilter ;
		    }

		debugger;
		GetHomeParentWindow(window).ShowMask();

		document.getElementById('grid_ifr').name = whereStatement;
		  var url ="ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=CTS_FOLLOWUP_CATEGORY&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=true&auditOperation=advancedsearch&&disableHeaderWhere=true&OrderBy=FOLDER_ID ASC&Where="+whereStatement;
	//	var url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=CTS_FOLLOWUP_CATEGORY&iconsToDisplay=1&UseFM=yes&readOnly=true&hideToolbar=true&hideSearch=true&auditOperation=advancedsearch&&disableHeaderWhere=true&OrderBy=FOLDER_ID ASC&Where=true";

		document.getElementById("grid_ifr").src = url;

		GetHomeParentWindow(window).HideMask();
		// var data = result.AdvancedSearchGlobalResult;
		$("#DisplaySearchResult").show();
		// var columns = [];
		// columns = GetColumns(data);
		// if ($('#SearchDataTable tbody tr').length > 0) {
		// var table = $('#SearchDataTable').DataTable();
		// table.destroy();
		// $('#SearchDataTable').empty();
		// }
		// BuildDataGrid(columns, data, "SearchDataTable");
		isOpened = false;
		MaximizeSearchResults();
	}
}

var isOpened = false;
function MaximizeSearchResults() {
	debugger;
	if (isOpened) {
		// $('#DisplaySearchResult').css('height', 'calc(100% - 42px)');
		$('#tb_Actions').css('display', 'block');
		$('#FullSearchPage').css('height', 'calc(100% - 42px)');
		$('#SearchDataTable_wrapper').css('height', 'calc(100% - 22px)');
		$('.TabbedForm').css('display', 'block');
		$('.TabbedForm').css('height', '91%');
		$('#site-toolbarId').css('display', 'none');
		if (isDelegationSearch() != "") {
			$('.DelegationDropDown').css('display', 'block');
		}
		$("#div_TabsIframes").slideDown("medium", function() {
			ShowSearchResultsBlock();
		});
		$("#ResultsIcon").addClass("icon-maximizeSearch");
		$("#ResultsIcon").removeClass("icon-minimizeSearch");
		$("#ResultsIcon").parent().addClass("Alone");
		if (isDelegationSearch() != "") {
			$("#ResultsIcon").attr('title', resources_DelegationList);
		} else {
			$("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
		}

		isOpened = false;
	} else {
		if (isDelegationSearch() != "") {
			$("#ResultsIcon").attr('title', resources_DelegationList);
		} else {
			$("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
		}
		$('#DisplaySearchResult').css('height', '100%');
		$('#tb_Actions').css('display', 'none');
		$('#FullSearchPage').css('height', '100%');
		$('#SearchDataTable_wrapper').css('height', 'calc(100% - 2px)');
		$('.TabbedForm').css('display', 'none');
		if (isDelegationSearch() != "") {
			$('.DelegationDropDown').css('display', 'none');
		}
		$("#div_TabsIframes").slideUp("medium", function() {
			ShowSearchResultsBlock();
		});
		$("#ResultsIcon").removeClass("icon-maximizeSearch");
		$("#ResultsIcon").addClass("icon-minimizeSearch");
		$("#ResultsIcon").parent().removeClass("Alone");
		$('#site-toolbarId').css('display', 'block');
		if (isDelegationSearch() != "") {
			$("#ResultsIcon").attr('title', resources_DelegationList);
		} else {
			$("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
		}
		isOpened = true;
	}
}
function isDelegationSearch() {
	return GetQueryString("isDelegation", "");
}
function ShowSearchResultsBlock() {
	// if ($("#MailDataTable").find("tr").length > 0)
	// {
	var calculatedHeight = document.getElementById('FullSearchPage').clientHeight
			- document.getElementById('TabbedForm').clientHeight
			- $('#FullSearchPage').css("marginTop").replace('px', '');
	$("#DisplaySearchResult").css("height", calculatedHeight);
	$("#DisplaySearchResult").show();
	// }
	// else
	// {
	//    	
	// // $("#DisplaySearchResult").hide();
	// }
}
function ToggleSearchResultsBlock() {
	if ($("#SearchDataTable").find("tr").length > 0) {
		if (isOpened) {
			// if ($(window).height() < 767) {
			// if (document.getElementById('div_TabsIframes').clientHeight >
			// document.getElementById('TabbedForm').clientHeight) {
			// $("#TabbedForm").css("height", "calc(100% - 42px)");
			// $("#DisplaySearchResult").css("height", "42px");
			// $("#DisplaySearchResult > .inbox_Menu > .site-toolbar").hide();
			// $("#TabbedForm, #DisplaySearchResult").show();
			// isOpened = false;
			// } else {
			// $("#TabbedForm").css("height", "auto");
			$(
					"#TabbedForm, #DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar")
					.show();
			// if (isDeliveryNoteSearch()) {
			// var calculatedHeight =
			// document.getElementById('FullSearchPage').clientHeight -
			// document.getElementById('TabbedForm').clientHeight -
			// $('#FullSearchPage').css("marginTop").replace('px', '');
			// $("#DisplaySearchResult").css("height", calculatedHeight);
			// } else {
			$("#TabbedForm").css("height", "calc(100% - 42px)");
			$("#DisplaySearchResult").css("height", "42px");
			$("#DisplaySearchResult").hide();
			// };
			isOpened = false;
			// }
		} else {
			$("#DisplaySearchResult").css("height", "100%");
			$("#DisplaySearchResult #tb_GridActions #site-toolbarId").show();
			$(
					"#DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar")
					.show();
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
function CompareDates() {
	return true;
	var fromDateCompare = null;
	if ($('#FromDueDateInput').val() != '') {
		var gregorianDate = null;
		var fromDate = null;
		try {
			gregorianDate = convertDates(calendarType, 'gregorian', $(
					"#FromDueDateInput").val().split("/")[2], $(
					"#FromDueDateInput").val().split("/")[1], $(
					"#FromDueDateInput").val().split("/")[0])
			fromDateCompare = gregorianDate;
			fromDate = gregorianDate.split("/")[1] + '/'
					+ gregorianDate.split("/")[0] + '/'
					+ gregorianDate.split("/")[2];
		} catch (e) {
			Alert(resources_InvalidDateFormat);
			return false;
		}
	}
	if ($('#ToDueDateInput').val() != '') {
		var gregorianDate = null;
		var toDate = null;
		try {
			gregorianDate = convertDates(calendarType, 'gregorian', $(
					"#ToDueDateInput").val().split("/")[2],
					$("#ToDueDateInput").val().split("/")[1], $(
							"#ToDueDateInput").val().split("/")[0])
			toDate = gregorianDate.split("/")[1] + '/'
					+ gregorianDate.split("/")[0] + '/'
					+ gregorianDate.split("/")[2];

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
