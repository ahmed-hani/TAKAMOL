var Store = [];
var SelectedIndex;
var physicalRecipient = [];

$(document)
		.ready(
				function() {
					ShowReportBlock();

					InitializeDatePicker('islamic', calendarLanguage);

					$(window).keypress(function(e) {
						if (e.which == 13) {
							Search();
							e.preventDefault();
						}
					});
					var typees = [];
					typees.push({
						id : '0',
						text : resources_incoimg_fallowup,
						selected : true
					});

					$('#TypesInputDOC').select2({
						data : typees
					});

					var type = [];
					type.push({
						id : '0',
						text : ReportType_all,
						selected : true
					});
					type.push({
						id : '1',
						text : resources_Privacy_usual
					});
					type.push({
						id : '2',
						text : resources_Privacy_secret
					});
					type.push({
						id : '3',
						text : resources_Privacy_topsecret
					});
					$('#TypeInput').select2({
						data : type
					});

					var fallowupReplied = [];
					fallowupReplied.push({
						id : '0',
						text : ReportType_all,
						selected : true
					});
					fallowupReplied.push({
						id : '1',
						text : resources_incoimg_fallowupReplied
					});
					fallowupReplied.push({
						id : '2',
						text : resources_incoimg_fallowupNOReplied
					});
					 
					$('#fallowupReplied').select2({
						data : fallowupReplied
					});

					var AttachmentType = [];
					AttachmentType.push({
						id : '0',
						text : ReportType_all,
						selected : true
					});
					AttachmentType.push({
						id : 'false',
						text : resources_incoimg_fallowupPaper
					});
					AttachmentType.push({
						id : 'true',
						text : resources_incoimg_fallowupElectronic
					});
					$('#AttachmentType').select2({
						data : AttachmentType
					});

					FillPriority();
					FillExternalCombo();
 					FillfallowupTOAgency();
					FillfallowupTOAgencyDep();
					FillPhysicalRecipient();

					debugger;
					$("#DisplaySearchResult, .ShowHideIcon").hide();
				});

function FillPriority() {

 
	debugger;
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
	sendingURL += 'allpriority';
	sendingURL += '&token=' + document.getElementById("TokenHidden").value;

	var rtlVal = "ltr";
	if ($("#LanguageHidden").val().toUpperCase() == "AR")
		rtlVal = "rtl";

	$('#TypeInputPriority').select2({
		data : []
	});

	$('#TypeInputPriority').select2({
 		placeholder : resources_Priority,
		dir : rtlVal,
		ajax : { // instead of writing the function to execute the request we
					// use Select2's convenient helper
			url : sendingURL,
			params : {
				contentType : 'application/json; charset=utf-8'
			},
			dataType : 'json',
			type : 'GET',
			delay : 250,
			data : function(params) {
				var query = {
					search : params.term,
					page : params.page || 1
				} // Query parameters will be ?search=[term]&page=[page]
				return query;
			},
			processResults : function(result) { // parse the results into the
												// format expected by Select2.
				// since we are using custom formatting functions we do not need
				// to alter the remote JSON data
				transfersToContacts = [];
				transfersToContacts.push({
					id : '0',
					text :ReportType_all ,
					selected : true
				});
				for (var i = 0; i < result.length; i++) {
					transfersToContacts.push({
						id : result[i].id,
						text : result[i].name
					});
				}
				return {
					results : transfersToContacts
				};
			},
			cache : true
		}
	});
}

function FillExternalCombo() {
	debugger;
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
	sendingURL += 'externalorganizations';
	sendingURL += '&token=' + document.getElementById("TokenHidden").value;

	var rtlVal = "ltr";
	if ($("#LanguageHidden").val().toUpperCase() == "AR")
		rtlVal = "rtl";

	$('#cmbToTransfer').select2({
		data : []
	});

	$('#cmbToTransfer').select2({
		minimumInputLength : 1,
		placeholder : TransferSearchStruCont,
		dir : rtlVal,
		ajax : { // instead of writing the function to execute the request we
					// use Select2's convenient helper
			url : sendingURL,
			params : {
				contentType : 'application/json; charset=utf-8'
			},
			dataType : 'json',
			type : 'POST',
			delay : 250,
			data : function(params) {
				var query = {
					search : params.term,
					page : params.page || 1
				} // Query parameters will be ?search=[term]&page=[page]
				return query;
			},
			processResults : function(result) { // parse the results into the
												// format expected by Select2.
				// since we are using custom formatting functions we do not need
				// to alter the remote JSON data
				transfersToContacts = [];
				transfersToContacts.push({
					id : '0',
					text : " ",
					selected : true
				});
				for (var i = 0; i < result.length; i++) {
					transfersToContacts.push({
						id : result[i].id,
						text : result[i].name + " - " + result[i].id,
						isExternal : result[i].isExternal.toString()
					});
				}
				return {
					results : transfersToContacts
				};
			},
			cache : true
		}
	});
}

function printReport(output)
{
	alert(output);
		/*
		 * window.parent.selectPrompt("resources_ChooseFileFormat",
		 * "", function (inputValue) {
		 */

		var fromDateHijri = $(
				'#FromDueDateInput').val();
		var toDateHijri = $('#ToDueDateInput')
				.val();

		var dateFilter = '';
		var fromDateGreg = '';
		if (fromDateHijri) {
			fromDateGreg = convertDates(
					'islamic',
					'gregorian',
					fromDateHijri.split("/")[2],
					fromDateHijri.split("/")[1],
					fromDateHijri.split("/")[0])
		}

		var toDateGreg = '';
		if (toDateHijri) {
			toDateGreg = convertDates(
					'islamic', 'gregorian',
					toDateHijri.split("/")[2],
					toDateHijri.split("/")[1],
					toDateHijri.split("/")[0])
		}

		fromDateHijri = fromDateHijri
				.split("/")[2]
				+ '-'
				+ fromDateHijri.split("/")[1]
				+ '-'
				+ fromDateHijri.split("/")[0];
		toDateHijri = toDateHijri.split("/")[2]
				+ '-'
				+ toDateHijri.split("/")[1]
				+ '-'
				+ toDateHijri.split("/")[0];
		debugger
		var date = new Date();
		var res = convertDates('gregorian',
				'islamic', date.getFullYear(),
				date.getMonth() + 1, date
						.getDate());
		var gregDate = date.getFullYear() + "-"
				+ (date.getMonth() + 1) + "-"
				+ date.getDate();
		res = res.split("/")[2] + "-"
				+ res.split("/")[1] + "-"
				+ res.split("/")[0];
		var sessionUser = $('#username').val();
		var sessionUserCode = $(
				'#ContactGcIdHidden').val();
		var depName = document
				.getElementById("departmentName").value;
		var userDepartments = document
				.getElementById("userDepartments").value;

		var cmbToTransfer = $("#cmbToTransfer")
				.select2('data');
		var cmbToTransferval = '0';
		if (cmbToTransfer[0]) {
			cmbToTransferval = cmbToTransfer[0].id;
		}
		var StructureInput = $(
				"#StructureInput").select2(
				'data');
		var StructureInputval = '0';
		if ( StructureInput  != null && StructureInput[0]) {
			StructureInputval = StructureInput[0].id;
		}
		var fallowupTOAgency = $(
				"#fallowupTOAgency").select2(
				'data');
		var fallowupTOAgencyval = '0';
		if (fallowupTOAgency[0]) {
			fallowupTOAgencyval = fallowupTOAgency[0].id;
		}
		var fallowupTOAgencyDep = $(
				"#fallowupTOAgencyDep")
				.select2('data');
		var fallowupTOAgencyDepval = '0';
		if (fallowupTOAgencyDep[0]) {
			fallowupTOAgencyDepval = fallowupTOAgencyDep[0].id;
		}
		var fallowupTOAgencyDepEm = $(
				"#fallowupTOAgencyDepEm")
				.select2('data');
		var fallowupTOAgencyDepEmval = '0';
		if (fallowupTOAgencyDepEm[0]) {
			fallowupTOAgencyDepEmval = fallowupTOAgencyDepEm[0].id;
		}
		var TypeInput = $("#TypeInput")
				.select2('data');
		var TypeInputEmval = '0';
		if (TypeInput[0]) {
			TypeInputEmval = TypeInput[0].id;
		}
		var TypeInputPriority = $(
				"#TypeInputPriority").select2(
				'data');
		var TypeInputPriorityval = '0';
		if (TypeInputPriority[0]) {
			TypeInputPriorityval = TypeInputPriority[0].id;
		}
		var fallowupReplied = $(
				"#fallowupReplied").select2(
				'data');
		var fallowupRepliedval = '0';
		if (fallowupReplied[0]) {
			fallowupRepliedval = fallowupReplied[0].id;
		}
		var AttachmentType = $(
				"#AttachmentType").select2(
				'data');
		var AttachmentTypeval = '0';
		if (AttachmentType[0]) {
			AttachmentTypeval = AttachmentType[0].id;
		}
		 
		
		var TypeInputpercetageval  = $('#TypeInputpercetage').val();
		var Inputpercetageval =0;
		if(TypeInputpercetageval != null){
			Inputpercetageval  = TypeInputpercetageval/100;
		}
		var status  = document.querySelector('input[name="status"]:checked').value;


		var	 reportName = 'incoimg_fallowup';

		debugger;
		var paramNames = "currentHijriDate,currentGregDate,fullName,FromDueDateInput,ToDueDateInput,fromDateHijri,toDateHijri,cmbToTransferval,StructureInputval,fallowupTOAgencyval,fallowupTOAgencyDepval,fallowupTOAgencyDepEmval,TypeInputEmval,TypeInputPriorityval,fallowupRepliedval,AttachmentTypeval,TypeInputpercetageval,status";
		var paramValues = res + "," + gregDate
				+ "," + sessionUser + ","
				+ fromDateGreg + ","
				+ toDateGreg + ","
				+ fromDateHijri + ","
				+ toDateHijri + ","
				+ cmbToTransferval + ","
				+ StructureInputval + ","
				+ fallowupTOAgencyval + ","
				+ fallowupTOAgencyDepval + ","
				+ fallowupTOAgencyDepEmval + ","
				+ TypeInputEmval + ","
				+ TypeInputPriorityval + ","
				+ fallowupRepliedval + ","
				+ AttachmentTypeval + ","
				+ Inputpercetageval + ","
					+ status;

		var url = "CTSC?C=showreport&UseFM=yes&output="+output+"&SignatureInfo=false&UserInfo=false&ImagePath=false&code="
				+ reportName
				+ "&paramNames="
				+ paramNames
				+ "&paramValues="
				+ paramValues

		// alert(url)
		debugger;
		window.open(url);
}

function FillfallowupTOAgency() {
	debugger;
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
	sendingURL += 'getallagencyes';
	sendingURL += '&token=' + document.getElementById("TokenHidden").value;

	var rtlVal = "ltr";
	if ($("#LanguageHidden").val().toUpperCase() == "AR")
		rtlVal = "rtl";

	$('#fallowupTOAgency').select2({
		data : []
	});

	$('#fallowupTOAgency')
			.select2(
					{
						minimumInputLength : 1,
						placeholder : TransferSearchStruCont,
						dir : rtlVal,
						ajax : { // instead of writing the function to
									// execute the request we use Select2's
									// convenient helper
							url : sendingURL,
							params : {
								contentType : 'application/json; charset=utf-8'
							},
							dataType : 'json',
							type : 'POST',
							delay : 250,
							data : function(params) {
								var query = {
									search : params.term,
									page : params.page || 1
								} // Query parameters will be
									// ?search=[term]&page=[page]
								return query;
							},
							processResults : function(result) { // parse the
																// results into
																// the format
																// expected by
																// Select2.
								// since we are using custom formatting
								// functions we do not need to alter the remote
								// JSON data
								transfersToContacts = [];
								transfersToContacts.push({
									id : '0',
									text : " ",
									selected : true
								});
								for (var i = 0; i < result.length; i++) {
									transfersToContacts.push({
										id : result[i].id,
										text : result[i].name + " - "
												+ result[i].id
									});
								}
								document.getElementById('fallowupTOAgencyDep').innerHTML = "";

								document.getElementById('fallowupTOAgencyDep').options.length = 0;

								document
										.getElementById('fallowupTOAgencyDepEm').innerHTML = "";

								document
										.getElementById('fallowupTOAgencyDepEm').options.length = 0;
								return {
									results : transfersToContacts
								};
							},
							cache : true
						}
					});
}

function FillfallowupTOAgencyDep() {
	debugger;
	var selDep = $("#fallowupTOAgency").select2('data');
	var selectedPhysReceiv;

	if (selDep == null || selDep[0] == null) {
		document
		.getElementById('fallowupTOAgencyDepEm').innerHTML = "";

document
		.getElementById('fallowupTOAgencyDepEm').options.length = 0;
	} else {
		var selDepName = selDep[0].id;
		var selDepText = selDep[0].text;
		selectedPhysReceiv = $("#fallowupTOAgency").val();

	}

	$('#fallowupTOAgencyDep').select2({
		data : []
	});

	$('#fallowupTOAgencyDep')
			.select2(
					{
						minimumInputLength : 1,
						placeholder : TransferSearchStruCont,
						dir : "rtl",
						ajax : { // instead of writing the function to
									// execute the request we use Select2's
									// convenient helper
							url : document.getElementById("ActionsUrlHidden").value
									+ 'getalldepartmentsinagencyes&ctsDepartmentID='
									+ selectedPhysReceiv,
							params : {
								contentType : 'application/json; charset=utf-8'
							},
							dataType : 'json',
							type : 'POST',
							delay : 250,
							data : function(params) {
								var query = {
									search : params.term,
									page : params.page || 1
								} // Query parameters will be
									// ?search=[term]&page=[page]
								return query;
							},
							processResults : function(result) { // parse the
																// results into
																// the format
																// expected by
																// Select2.
								// since we are using custom formatting
								// functions we do not need to alter the remote
								// JSON data
								// transfersContacts.push({ id: '0', text: " ",
								// selected: true });
								// bea - issue m225 ->
								physicalRecipient = [];
								// bea - issue m225 <-

								for (var i = 0; i < result.length; i++) {
									physicalRecipient.push({
										id : result[i].id,
										text : result[i].name + " - "
												+ result[i].id
									});
								}
								document
										.getElementById('fallowupTOAgencyDepEm').innerHTML = "";

								document
										.getElementById('fallowupTOAgencyDepEm').options.length = 0;
								return {
									results : physicalRecipient
								};
							},
						}
					});
}

function FillPhysicalRecipient() {
	debugger;
	var selDep = $("#fallowupTOAgencyDep").select2('data');
	var selectedPhysReceiv;

	if (selDep == null || selDep[0] == null) {
	} else {
		var selDepName = selDep[0].id;
		var selDepText = selDep[0].text;
		selectedPhysReceiv = $("#fallowupTOAgencyDep").val();

	}

	$('#fallowupTOAgencyDepEm').select2({
		data : []
	});

	$('#fallowupTOAgencyDepEm')
			.select2(
					{
						minimumInputLength : 1,
						placeholder : PhysicalRecipientHolder,
						dir : "rtl",
						ajax : { // instead of writing the function to
									// execute the request we use Select2's
									// convenient helper
							url : document.getElementById("ActionsUrlHidden").value
									+ 'addressbookinternalstructureswithuser&ctsDepartmentID='
									+ selectedPhysReceiv,
							params : {
								contentType : 'application/json; charset=utf-8'
							},
							dataType : 'json',
							type : 'POST',
							delay : 250,
							data : function(params) {
								var query = {
									search : params.term,
									page : params.page || 1
								} // Query parameters will be
									// ?search=[term]&page=[page]
								return query;
							},
							processResults : function(result) { // parse the
																// results into
																// the format
																// expected by
																// Select2.
								// since we are using custom formatting
								// functions we do not need to alter the remote
								// JSON data
								// transfersContacts.push({ id: '0', text: " ",
								// selected: true });
								// bea - issue m225 ->
								physicalRecipient = [];
								// bea - issue m225 <-

								for (var i = 0; i < result.length; i++) {
									var name = result[i].FullNameAr;
									physicalRecipient.push({
										text : name,
										id : result[i].Code.toString()
									});
								}
								return {
									results : physicalRecipient
								};
							},
						}
					});
}

function FillEntitiesCombos() {

	var departments = document.getElementById("userDepartments").value;
	var depArray = departments.split(",");
	var url = document.getElementById("ActionsUrlHidden").value;
	url += 'addressbookinternalstructureswithagencies';
	url += '&token=' + document.getElementById("TokenHidden").value;

	var rtlVal = "ltr";
	if ($("#LanguageHidden").val().toUpperCase() == "AR")
		rtlVal = "rtl";

	$('#StructureInput').select2({
		data : []
	});
	$('#StructureInput')
			.select2(
					{
						minimumInputLength : 1,
						placeholder : TransferSearchStruCont,
						dir : rtlVal,
						ajax : { // instead of writing the function to
									// execute the request we use Select2's
									// convenient helper
							url : url,
							params : {
								contentType : 'application/json; charset=utf-8'
							},
							dataType : 'json',
							type : 'POST',
							delay : 250,
							data : function(params) {
								var query = {
									search : params.term,
									page : params.page || 1
								} // Query parameters will be
									// ?search=[term]&page=[page]
								return query;
							},
							processResults : function(result) { // parse the
																// results into
																// the format
																// expected by
																// Select2.
								// since we are using custom formatting
								// functions we do not need to alter the remote
								// JSON data
								// transfersContacts.push({ id: '0', text: " ",
								// selected: true });
								// bea - issue m225 ->
								transfersContacts = [];
								var delegationGctId = GetQueryString('delegationGctId');
								// bea - issue m225 <-
								for (var i = 0; i < result.length; i++) {
									var name = result[i].FullName;
									if ($('#LanguageHidden').val()
											.toLocaleLowerCase() === 'ar') {
										name = result[i].FullNameAr;
									}

									if (depArray.indexOf("'"
											+ result[i].roleNumber + "'") > -1) {
										transfersContacts.push({
											id : result[i].roleNumber,
											text : name + " - "
													+ result[i].roleNumber
										});
									}
								}

								return {
									results : transfersContacts
								};
							},
							cache : true
						}
					});
}

function allDtas() {
	debugger
	var fromDateHijri = $('#FromDueDateInput').val();
	var toDateHijri = $('#ToDueDateInput').val();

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

	fromDateHijri = fromDateHijri.split("/")[2] + '-'
			+ fromDateHijri.split("/")[1] + '-' + fromDateHijri.split("/")[0];
	toDateHijri = toDateHijri.split("/")[2] + '-' + toDateHijri.split("/")[1]
			+ '-' + toDateHijri.split("/")[0];
	debugger

	var url = "CTSC?C=generatecustomreport&fromDateGreg=' " + fromDateGreg
			+ "'&toDateGreg='" + toDateGreg + "'";
	window.open(url);
}

function Clear() {
	$('#FromDueDateInput').val('');
	$('#ToDueDateInput').val('');

	$("#cmbToTransfer").val('').trigger('change');
 	$("#fallowupTOAgency").val('').trigger('change');
	$("#fallowupTOAgencyDep").val('').trigger('change');
	$("fallowupTOAgencyDepEm").val('').trigger('change');
	$("#TypeInput").val('').trigger('change');
	$("#TypeInputPriority").val('').trigger('change');
	$("#fallowupReplied").val('').trigger('change');
	$("#AttachmentType").val('').trigger('change');

	// Search();

	isOpened = true;
	MaximizeSearchResults();
	$("#DisplaySearchResult, .ShowHideIcon").hide();
}

var isOpened = false;
function MaximizeSearchResults() {
	if (isOpened) {
		$(".SearchForm").slideDown("medium", function() {
			$(".SearchForm, .site-toolbar").show();
			$("#ResultsIcon").removeClass("icon-minimizeSearch");
			$("#ResultsIcon").addClass("icon-maximizeSearch");
			ShowReportBlock();
		});
		isOpened = false;
	} else {
		$(".SearchForm").slideUp("medium", function() {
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
	document.getElementById("ReportIframe").src = window.location.href
			.substring(0, window.location.href.indexOf("ReportForms"))
			+ IframeSrc;
	MaximizeSearchResults();
}

function Search() {
	if (CompareDates()) {
		// document.getElementById("SaveButton").click();
		MaximizeSearchResults();
	}
	;

	var iframReport = document.getElementById("ReportIframe");
	var paramNames = "fromDate,toDate,structure";
	var paramValues = $('#FromDueDateInput').val().split("/").reverse().join(
			"-")
			+ ","
			+ $('#ToDueDateInput').val().split("/").reverse().join("-")
			+ "," + $('#cmbToTransferHidden').val();
	var urltemp = "CTSC?C=showreport&UseFM=yes&output=Html&SignatureInfo=false&UserInfo=false&ImagePath=false&code=overduedoc"
			+ ($("#LanguageHidden").val().toLowerCase() == "ar" ? "AR" : "")
			+ "&paramNames=" + paramNames + "&paramValues=" + paramValues

	iframReport.src = urltemp;
}

function ShowReportBlock() {
	$("#DisplaySearchResult").css(
			"height",
			"calc(100% - " + document.getElementById("SearchForm").clientHeight
					+ "px)").show();
}

function CompareDates() {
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
