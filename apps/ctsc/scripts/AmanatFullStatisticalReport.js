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
					$('input.chk').on('change', function() {
					    $('input.chk').not(this).prop('checked', false);  
					});
//					$("#ChAsMain").on('change', function() {
//						$("#userRow").style.display = 'none';
//						$("#cmbPhysicalRecipient").combobox("option", "disabled", true);
//					});
//					$("#AsMainDetailed").on('change', function() {
//						Alert(33);
//					});
//					if($("#ChAsMain").is(":checked")||$("#AsMainDetailed").is(":checked")){
//						alert('Checked');
//						
//					}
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
					
//					FillExternalCombo();
					FillEntitiesCombos();
					FillFromRecipient();
//					FillToRecipient();
					
					debugger;
					$("#DisplaySearchResult, .ShowHideIcon").hide();

					// Print Reports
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
												.split("/")[0]
												+ '-'
												+ fromDateHijri.split("/")[1]
												+ '-'
												+ fromDateHijri.split("/")[2];
										
										toDateHijri = toDateHijri.split("/")[0]
												+ '-'
												+ toDateHijri.split("/")[1]
												+ '-'
												+ toDateHijri.split("/")[2];

//										alert("fromDateHijri "+fromDateHijri);
//										alert("toDateHijri "+toDateHijri);
										
										if($("#FromDueDateInput").val() == '' ){
											Alert("الرجاء إدخال من تاريخ");
											return false;
										}
										if($("#ToDueDateInput").val() == '' ){
											Alert("الرجاء إدخال إلى تاريخ");
											return false;
										}
										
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
										var sessionUserCode = $('#ContactGcIdHidden').val();
										var depName = document
												.getElementById("departmentName").value;
										var userDepartments = document
												.getElementById("userDepartments").value;

										var selectedPhysReceiv = $("#cmbPhysicalRecipient").val();
										
										var selectedPhysReceiv1 = $("#cmbPhysicalRecipient").select2('data');
										
									    var recipientFilter = '1=1';
										if ( selectedPhysReceiv != '' && selectedPhysReceiv != undefined) {
											recipientFilter = " f.transfer_to_ar = '" + selectedPhysReceiv[0].text + "'";
										}
										
										var fromDateHijriDisplay = $('#FromDueDateInput').val();
										fromDateHijriDisplay = fromDateHijriDisplay.split("/")[2] + "-"+ fromDateHijriDisplay.split("/")[1] + "-" + fromDateHijriDisplay.split("/")[0];
										
										var toDateHijriDisplay = $('#ToDueDateInput').val();
										toDateHijriDisplay = toDateHijriDisplay.split("/")[2] + "-"+ toDateHijriDisplay.split("/")[1] + "-" + toDateHijriDisplay.split("/")[0];
								
										var StructureFromInput = $("#StructureFromInput").select2('data');
										var StructureInputval = '0';
										if ( StructureFromInput  != null && StructureFromInput[0]) {
											StructureInputval = StructureFromInput[0].id;
										}

										
										
										
										var fromdate = $('#FromDueDateInput').val();
										var todate = $('#ToDueDateInput').val();
										var StructureFromInput = $(
										"#StructureFromInput").select2(
										'data');
										var StructureFromInputVal = '0';
										if (StructureFromInput[0]) {
											StructureFromInputVal = StructureFromInput[0].id;
										}
										 var selDep = $("#StructureFromInput").select2('data');
										    if(!selDep[0])
										    {
										    	Alert(resources_FillSearchCriteria);
										    	return;
										    }
										    var selDepName = selDep[0].id;
										    var selDepText = selDep[0].text;
//									
										
										
										
										
									var ele = document.getElementsByTagName('input'); 
									var depName = document.getElementById("departmentName").value;
									var	 reportName;
									var branchid = document.getElementById("branchId").value;
//									alert(res);
									if(!$("#ChAsMain").is(":checked") && !$("#Choutgoing").is(":checked") && !$("#ChNew").is(":checked")&& !$("#ChSent").is(":checked")&& !$("ChClosed").is(":checked")){
										Alert(resources_Select_Report);	
									}
									if(!$("#ChAsMain").is(":checked") ){
										 reportName = 'AmanatSummaryReport';
										 }
									if(!$("#Choutgoing").is(":checked") ){
										 reportName = 'AmanaOutGoingReport';
										 }
									if(!$("#ChNew").is(":checked") ){
										 reportName = 'AmanaNewReport';
										 }
									if(!$("#ChSent").is(":checked") ){
										 reportName = 'AmanaSentReport';
										 }
									if(!$("#ChClosed").is(":checked") ){
										 reportName = 'AmanaClosedReport';
										 }
									var paramNames = "maindept,deptname,fromDateGreg,toDateGreg,branchid";
									 var paramValues = selDepName + "," + selDepText + "," + fromDateGreg + "," + toDateGreg + "," + branchid ;
								
									var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="+paramNames+"&paramValues="+paramValues	

										window.open(url);
									});
				});

function allDtas() {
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

	var url = "CTSC?C=generatecustomreport&fromDateGreg=' " + fromDateGreg
			+ "'&toDateGreg='" + toDateGreg + "'";
	window.open(url);
}

function FillFromRecipient()
{
 	debugger;
	   var selDep = $("#StructureFromInput").select2('data');
	   var selectedPhysReceiv ;
	    
	    if(selDep == null  || selDep[0] == null ){
			      selectedPhysReceiv = document.getElementById("UserDefaultDepartment").value;
	      }else{
	    	  var selDepName = selDep[0].id;
	  	    var selDepText = selDep[0].text;
	  	  selectedPhysReceiv = $("#StructureFromInput").val();
	  	       
	      }
		 
	$('#cmbPhysicalRecipient').select2({
		data: []
	});
	
	
	
	$('#cmbPhysicalRecipient').select2({
		minimumInputLength: 2,
		placeholder: amanat_statistical_report_placeholder_employees ,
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


$('#StructureFromInput').select2({
    data: [{ id: UserDefaultDepartment, text: UserDefaultDepartment + " - " + departmentName }]
}) ;

	var departments = document.getElementById("userDepartments").value;
	var depArray  = departments.split(",");
	var url = document.getElementById("ActionsUrlHidden").value;
	url += 'addressbookinternalstructureswithagenciesreportsamanat';
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#StructureFromInput').select2({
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
                
//                document.getElementById('cmbPhysicalRecipient').innerHTML = "";

//                document.getElementById('cmbPhysicalRecipient').options.length = 0;

                return { results: transfersContacts };
            },
            cache: true
        }
    });
    
}

function Clear() {
	$('#FromDueDateInput').val('');
	$('#ToDueDateInput').val('');
//	$("#cmbToTransfer").val('').trigger('change');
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

	$("#hidden_print").show();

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
