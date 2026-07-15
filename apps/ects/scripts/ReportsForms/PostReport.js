var ActionsUrlHidden = 'CTSC?C=';
var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var table;
var jsonArray = [];
var totalDataTableRecords = "";
var searchFields = "";
var parentTableNodeName = "CTS_FOLDER_TRANSFER_RECIEPT_POST";

var formData = {};
var isSolrReady = '';
var rownNum = -1;
var whereStatement = '';

var lang = document.getElementById("language").value;
    lang=lang.toLocaleLowerCase();

$(document).ready(function () {

	// to build our hmtl criteria when open page
	buildSearchCriteria();

	//m3amer set default date 2 days
	var datee = new Date();
	var toDateConvert = gregorianHijriConvertt(datee.getDate() , datee.getMonth() + 1 , datee.getFullYear());
	var datee2 = new Date();
//    datee2.setDate(datee2.getDate() - 1);
//    var fromDateConvert = gregorianHijriConvertt(datee2.getDate() , datee2.getMonth() + 1 , datee2.getFullYear());
//	$('#FROMDATE').val(fromDateConvert.year + '-' + fromDateConvert.month + '-' +  fromDateConvert.day);
//	$('#TODATE').val(toDateConvert.year + '-' + toDateConvert.month + '-' +  toDateConvert.day);
    datee2.setDate(datee2.getDate() + 1);
    var fromDateConvert = gregorianHijriConvertt(datee2.getDate() , datee2.getMonth() + 1 , datee2.getFullYear());
	$('#FROMDATE').val(datee.getDate() + '-' + (datee.getMonth() + 1) + '-' +  datee.getFullYear());
	$('#TODATE').val(datee2.getDate() + '-' + (datee2.getMonth() + 1) + '-' +  datee2.getFullYear());

	$("#searchCriteria").submit(function (e) {
debugger;
		e.preventDefault();

		document.getElementById("searchfield").value = '';
		searchFields = "";
		
	
		formData = serializeFormJSON($(this));
		formData.NodeName = parentTableNodeName;
				if($('#FROMDATE').val() !='' && $('#FROMDATE').val() != null && $('#TODATE').val() !='' && $('#TODATE').val() != null ){

		  var fromDateHijri = $("#FROMDATE").data().HijriDatePicker.date().format("iYYYY-iMM-iDD");//formData.FROMDATE;
		  var toDateHijri = $("#TODATE").data().HijriDatePicker.date().format("iYYYY-iMM-iDD");//formData.TODATE;
		   }
		    var sessionUser = $('#username').val();
		    var sessionUserCode = $('#ContactGcIdHidden').val();
		    var departments 	= document.getElementById("userDepartments").value;
		   
		   // var selectedYear = formData.YEAR;
		    var refNum = formData.REFERENCE_NUMBER;
		    var source = formData.TRANSFER_FROM_DEPT;
		   
		    var privacyCheck=formData.PRIVACY_CHECK;
		    
		   
		
		     // whereStatement = ' year = ' + selectedYear;
		     whereStatement = ' 1 = 1';
		    var dateFilter = '';
		    
		    var fromDateGreg = '';
		    if(fromDateHijri)
		    {
		    	
		    	fromDateGreg = convertDatess('islamic', 'gregorian', fromDateHijri.split("-")[0], fromDateHijri.split("-")[1], fromDateHijri.split("-")[2])
		    }
		    
		    var toDateGreg = '';
		    if(toDateHijri)
		    {
		    	
		    	toDateGreg = convertDatess('islamic', 'gregorian', toDateHijri.split("-")[0], toDateHijri.split("-")[1], toDateHijri.split("-")[2])
		    }
		    
		    if(fromDateGreg && toDateGreg)
		    {
		    	if($("#DbType").val() == "sqlserver") {
		    		dateFilter = "CONVERT(DATE, transfer_date, 103) >= CONVERT(DATE, '"+fromDateGreg+"', 103)"  + " and CONVERT(DATE, transfer_date, 103) <= CONVERT(DATE, '"+toDateGreg+"', 103)";
		    	}
		    	else {
		    		dateFilter = "TO_DATE(transfer_date,'DD-MM-YY') >= TO_DATE('"+fromDateGreg+"','DD-MM-YY')"  + " and TO_DATE(transfer_date,'DD-MM-YY') <= TO_DATE('"+toDateGreg+"','DD-MM-YY')";		    		
		    	}
		    }
		    else
		    {
		    	if(fromDateGreg)
		    	{
		    		if($("#DbType").val() == "sqlserver") {
		    			dateFilter = "CONVERT(DATE, transfer_date, 103) >= CONVERT(DATE, '"+fromDateGreg+"', 103)";
			    	}
			    	else {
			    		dateFilter = "TO_DATE(transfer_date,'DD-MM-YY') >= TO_DATE('"+fromDateGreg+"','DD-MM-YY')";
			    	}
		    	}
		    	else
		    	{
		    		if(toDateGreg)
		    		{
		    			if($("#DbType").val() == "sqlserver") {
		    				dateFilter = "CONVERT(DATE, transfer_date, 103) <= CONVERT(DATE, '"+toDateGreg+"', 103)";
				    	}
				    	else {
				    		dateFilter = "TO_DATE(transfer_date,'DD-MM-YY') <= TO_DATE('"+toDateGreg+"','DD-MM-YY')";
				    	}
		    		}
		    	}
		    }
		    debugger;
			var exactRefNum = $("#EXACT_REF_NUM").is(":checked");		    
		    var referenceFilter = "";
			if (refNum != '' ) {
				if(exactRefNum){
					referenceFilter = " REFERENCE_NUMBER = '" + refNum +"' ";
				}else{
					
					searchedRefNb = refNum.trim();
					referenceFilter = "(  REFERENCE_NUMBER like '%" + searchedRefNb + "%' OR (REFERENCE_NUMBER = '"+refNum.trim()+"')) ";
				}
			}

		   
		    if(dateFilter != "")
		    {
		    	whereStatement += " and " +  dateFilter ;
		    }
		    if(referenceFilter != "")
		    {
		    	whereStatement += " and " +  referenceFilter ;
		    }
		
		
		    if (formData.TRANSFER_FROM_DEPT != null  && formData.TRANSFER_FROM_DEPT != '' && formData.TRANSFER_FROM_DEPT != 'null' && formData.TRANSFER_FROM_DEPT != '0')
	    	{
		    	whereStatement+= " and source = '" +formData.TRANSFER_FROM_DEPT+"'  ";
	    	}
		    if (formData.TARGET != null  && formData.TARGET != '' && formData.TARGET != 'null' && formData.TARGET != '0')
		    {
		    	whereStatement+= " and transfer_to_dept_id = '" + formData.TARGET+"' ";
		    }
		   
		    
		    if(privacyCheck=="1"){
		    	whereStatement+= " and privacy > 1 ";
		    }
		    else
		    {
		    	whereStatement+= " and privacy <= 1 ";
		    }
		debugger;
		    var showPrintedCorrespondence = $("#SHOW_PRINTED_CORESPODENCE").is(":checked");	
		   /* if(!showPrintedCorrespondence){
		    	whereStatement+= " AND RECIEPT_REPORT_COUNTER_ID IS NULL ";
		    }*/
//		    whereStatement = '(  year = 1443  and privacy = 1  AND RECIEPT_REPORT_COUNTER_ID IS NULL )'; 
			if($('#FROMDATE').val() !='' && $('#FROMDATE').val() != null && $('#TODATE').val() !='' && $('#TODATE').val() != null ){
		buildDataTableColumnsDef(formData,whereStatement);
		}
		
	});


	/* ===select2=== */
	$(".select2_demo_1").select2({
		theme: 'bootstrap4',
		language: 'ar'
	});
	var datee = new Date();
	var resss = convertDatess('gregorian', 'islamic', datee.getFullYear(), datee.getMonth() + 1, datee.getDate());
	
	$("#YEAR").attr("value", resss.split("/")[2]);

	/* ===hijriDatePicker=== */
	$(".hijri-date").hijriDatePicker({
		locale: lang == 'ar' ? 'ar-sa' : 'en-us',
		allowInputToggle: true,
		isRTL: true,
		// viewMode:'months',
		keepOpen: false,
		useCurrent: false,
		hijri: false,
		// debug: true,
		showClear: false,
		showTodayButton: false,
		showClose: false,
		showSwitcher: false,
		icons: {
			previous: '<i class="fa fa-angle-double-right"></i>',
			next: '<i class="fa fa-angle-double-left"></i>',
			today: resources_date_of_day,
			clear: resoursec_clear,
			close: resources_close
		}
	});

	/* === event betwwen from and to date === */
	$("#FROMDATE").on('dp.change', function (data) {
		let date = data.date;

	//	$("#TODATE").data().HijriDatePicker.destroy();
	//	$('#TODATE').removeData('HijriDatePicker');
		$('#TODATE').hijriDatePicker({
			locale: "ar-sa",
			allowInputToggle: true,
			isRTL: true,
			// viewMode:'months',
			keepOpen: false,
			hijri: false,
			// debug: true,
			showClear: false,
			showTodayButton: false,
			showClose: false,
			showSwitcher: true,
			icons: {
				previous: '<i class="fa fa-angle-double-right"></i>',
				next: '<i class="fa fa-angle-double-left"></i>',
				today: resources_date_of_day,
				clear: resoursec_clear,
				close: resources_close
			},
			minDate: date.format("YYYY/M/D")
		});
	});

	/* === parent table events=== */
	$('#dataTables-cts').on('click', '.data_a1', function (e) {

		var selectedRow = table.row($(this).parents('tr')).data();

		var comboxHtml2 = "<select id='transferMemoCombo'>" 
			+ "<option value='transfer_memo_1' selected>" + resources_Transfer_Memo_1 + "</option>" 
			+ "<option value='transfer_memo_2'>" + resources_Transfer_Memo_2 + "</option>" 
			+ "<option value='transfer_memo_3'>" + resources_Transfer_Memo_3 + "</option>" 
			+ "<option value='transfer_memo_4'>" + resources_Transfer_Memo_4 + "</option>" 
			+ "<option value='transfer_memo_5'>" + resources_Transfer_Memo_5 + "</option>" 
			+ "</select>";

		swal.fire({
			title: resources_ChooseTransfMemoTemplate,
			confirmButtonText: resources_Ok,
			cancelButtonText: resources_Cancel,
			showCancelButton: true,
			confirmButtonColor: "#DD6B55",
			showLoaderOnConfirm: true,
			allowOutsideClick: false,
			html: comboxHtml2,
			onOpen: function() {
				$('#transferMemoCombo').select2({
					theme: 'bootstrap4',
					language: 'ar'
				})
			}
		}).then(function(result) {
			if (result.value) {

				var inputValue = $("#transferMemoCombo option:selected").val();
				
				var reportName = '';
				
				if('transfer_memo_1' == inputValue){
					reportName += 'transfer_memo';
				}else if('transfer_memo_2' == inputValue){
					reportName += 'transfer_memo_2';
				}else if('transfer_memo_3' == inputValue){
					reportName += 'transfer_memo_3';
				}else if('transfer_memo_4' == inputValue){
					reportName += 'transfer_memo_4';
				}else if('transfer_memo_5' == inputValue){
					reportName += 'transfer_memo_5';
				}

				var folderId = selectedRow.DKEY;
				
				var paramNames = "folderId";
				var paramValues = folderId ;
					
				var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames=" + paramNames
						+ "&paramValues=" + paramValues;

					window.open(url);
			}
		});		
	});


	$('#dataTables-cts').on('click', '.data_a2', function (e) {

		var selectedRows = table.row($(this).parents('tr')).data();
		var folderId = selectedRows.DKEY;

		var date = new Date();
		var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
		var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
		var reportName = "reviewCard";

		if (selectedRows.TYPE == 'Outgoing') {

			reportName += "_out";

		} else if (selectedRows.TYPE == 'Internal') {

				reportName += "_int";			
		}

		var paramNames = "folderCode,currentHijriDate";
		var paramValues = folderId + "~~" + currentHijriStr;
		var url = "CTSC?C=showreport&UseFM=yes&output=PDF" +
			"&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" +
			reportName + "&paramNames=" + paramNames + "&paramValues=" +
			paramValues;

		window.open(url);
	});


	$('#dataTables-cts').on('click', '.data_a3', function (e) {

		var selectedRow = table.row($(this).parents('tr')).data();
		
		$('#workspaceModal').modal();

		var url = "WorkspaceServlet?Template=apps/ects/visualtracking/TransferVisualTracking.html&UseFM=yes&DKey="+selectedRow.DKEY+"&documentId="+selectedRow.DKEY+"&DocumentCategory="+selectedRow.TYPE +"&nodeId=30210" ;

		$('#iframe_container_workspace').attr('src', url);

	});


	$('#dataTables-cts').on('click', '.data_a4', function (e) {

		var selectedRow = table.row($(this).parents('tr')).data();

		var comboxHtml = "<select id='barcodeTemplateCombo'>" +
			"<option value='Main' selected>" + resources_MainBarcode +
			"</option>" + "<option value='Private'>" +
			resources_PrivateBarcode + "</option>" + "</select>";

		swal.fire({
			title: resources_ChooseBarcodeTemplate,
			confirmButtonText: resources_Ok,
			cancelButtonText: resources_Cancel,
			showCancelButton: true,
			confirmButtonColor: "#DD6B55",
			showLoaderOnConfirm: true,
			preConfirm: function() {return true},
			allowOutsideClick: false,
			html: comboxHtml,
			onOpen: function() {
				$('#barcodeTemplateCombo').select2({
					theme: 'bootstrap4',
					language: 'ar'
				})
			}
		}).then(function(result) {
			if (result.value) {

				var inputValue = $("#barcodeTemplateCombo option:selected").val();

				if ("Private" == inputValue) {
					var paramNames = "folderId";
					var paramValues = selectedRow.DKEY;
					var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=Barcode_Private_Dash&paramNames=" +
						paramNames + "&paramValues=" + paramValues;

					window.open(url);

				} else {

					var branchId = document.getElementById("branchId").value;
					var paramNames = "folderId,branchId";
					var paramValues = selectedRow.DKEY + "~~" + branchId;

					var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=BarcodeMainDashboard&paramNames=" +
						paramNames + "&paramValues=" + paramValues;

					window.open(url);

				}
			}
		});
	});



    // Change Size
    $("#increase").click(function(){
        $('.table-responsive').css({'font-weight': "bold", "font-size": "14px"});
        $('.sub_tbl').css({'font-weight': "bold", "font-size": "14px"});
        return false;
    });

    $("#decrease").click(function(){
        $('.table-responsive').css({'font-weight': "normal", "font-size": "13px"});
        $('.sub_tbl').css({'font-weight': "normal", "font-size": "12px"});
        return false;
    });

   /* $("#advanced_search_btn").click(function(){
        $('#advanced_search').toggle('slow');
    });*/

	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
		//	SearchFields();
		}
	});
	
	//add class for row selected 
	$('#dataTables-cts').on('click', '.sorting_1', function (e) {
		if($(this).closest('tr').hasClass('selectedTrx')){
			$(this).closest('tr').removeClass('selectedTrx');
		}else{
			$(this).closest('tr').addClass('selectedTrx');
		}
	});

});


function buildDataTableColumnsDef(formData) {

	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: formData,
		success: function (data) {

			var jsonArray = [];

			/*var firstObject = {
				className: 'details-control',
				orderable: false,
				data: null,
				defaultContent: '',
				width: "10px"
			};

			jsonArray.push(firstObject);*/

			var checkboxObject = {
					
					orderable: false,
					data: null,
					width: "10px",
					render: function (data, type, row) {
						return '<input class="checkboxes" data-folderId="'+row.FOLDER_ID+'" data-transferId="'+row.TRANSFER_ID+'" type="checkbox"  />'
							;
					}
				};

				jsonArray.push(checkboxObject);
			
			
			for (var y = 0; y < data.ColumnsDef.length; y++) {

				var obj = {};
				 obj["data"] = data.ColumnsDef[y].Name;
				 obj["title"] = data.ColumnsDef[y].Description;
				 obj["width"] =  data.ColumnsDef[y].width + 'px';

				jsonArray.push(obj);
			}


	/*		var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "400px",
				title: resources_procedures,
				render: function (data, type, row) {
					return '<button type="button" class="btn btn-secondary btn-circle data_a1" data-toggle="tooltip" title="' + resources_Transfer_memo + '"><i class="fa fa-mail-reply-all"></i></button>' +
						'<button type="button" class="btn btn-success btn-circle data_a2" data-toggle="tooltip" title="' + resources_ReviewCard + '"><i class="fa fa-address-card-o"></i></button>' +
						'<button type="button" class="btn btn-warning btn-circle data_a3" data-toggle="tooltip" title="' + resources_VisualTracking + '"><i class="fa fa-sliders"></i></button>' +
						'<button type="button" class="btn btn-danger btn-circle data_a4" data-toggle="tooltip" title="' + resources_printBarcode + '"><i class="fa fa-barcode"></i></button>' +
						'<button type="button" class="btn btn-primary btn-circle data_modal workspace_btn" data-toggle="tooltip" title="' + resources_open + '" onclick=openWorkSpace(' + row.DKEY + ')><i class="fa fa-envelope-open-o"></i></button>';
				}
			};

			jsonArray.push(lastObject);*/
			
			if ($.fn.dataTable.isDataTable('#dataTables-cts')) {
				$('#dataTables-cts').DataTable().clear();
				$('#dataTables-cts').DataTable().destroy();
			}


			table = $('#dataTables-cts').DataTable({
				ordering: true,
				filter: false,
				language: {
		            "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
		        },
				pageLength: 50,
				"lengthMenu": [[10, 50, 100, 500], [10, 50, 100, 500]],
				responsive: true,
				dom: '<"html5buttons"B>BlTfgitp',
				buttons: [
					// {
						// extend: 'print',
						// text: '<i class="fa fa-print"></i>',
						// title: '',
						// titleAttr: resources_print,
						// exportOptions: {
							// columns: [ 1, 2, 3, 4, 5, 6 ]
						// }
					// },
					{
						extend: 'excelHtml5',
						text: '<i class="fa fa-file-excel-o" onclick="exportPostReportToExcel()"></i>',
						titleAttr: resources_export_to_excel,
						exportOptions: {
							columns: [ 1, 2, 3, 4, 5, 6 ]
						}
					}
				],
				"scrollX": true,
//				"scrollY": '70vh',
//				"scrollCollapse": true,
				columnDefs: [{
					targets: 2,
					render: $.fn.dataTable.render.ellipsis(30, true)
				}, {
					targets: 3,
					render: $.fn.dataTable.render.ellipsis(20, true)
				}, {
					targets: 4,
					render: $.fn.dataTable.render.ellipsis(20, true)
				}],

				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,

				"ajax": {
					"url": "GetCTSRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": parentTableNodeName,
							"Count": "no",
							"FieldList": "min",
							"JSONCTS":"true",
							"DocCount": '',
							"additionalFilter": searchFields,
							"LinkType": "both",
							"Where": whereStatement
							});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
					$("#dataTables-cts_wrapper > .dt-buttons").remove();
					$("#dataTables-cts_wrapper > .html5buttons").css("margin-top", "10px");
				},

				createdRow: function (row, data, dataIndex) {

					// Assuming reference number is the 4th td in the row
					var refNumElement = $(row).find('td:nth-child(2)');
					var referenceNumber = refNumElement.text();
			    	var referenceNumberAr = convertNumberToArabic(referenceNumber);
			    	if(data['PRIVACY'] && data['PRIVACY'] != 'عادي')
			    	{
			    		referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
			    	}
			    	refNumElement.html(referenceNumberAr);
			    	refNumElement.addClass("refNumAr");
			    	
					if (data['PRIORITY'] == 1) {
						$(row).addClass('success-element-details');
					}
					if (data['PRIORITY'] == 4) {
						$(row).addClass('info-element-details');
					}
					if (data['PRIORITY'] == 5) {
						$(row).addClass('warning-element-details');
					}
					if (data['PRIORITY'] == 13) {
						$(row).addClass('danger-element-details');
					}
				},
				"fnDrawCallback": function (oSettings) {
		            $('[data-toggle="tooltip"]').tooltip({placement : lang == 'ar' ? 'right': 'left'});
		        }
			});
		}
	});
}





function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}







function serializeFormJSON(form) {

	var _serializeArray = $.fn.serializeArray;
	var results = _serializeArray.call(form);

	//Now, find all the checkboxes and append their "checked" state to the results.
	form.find('input[type=checkbox]').each(function (id, item) {
		var $item = $(item);
		var item_value = $item.is(":checked") ? 1 : 0;
		var item_name = $item.attr('name');
		var result_index = null;
		$.each(results, function (index, value) {
			if (value.name == item_name) {
				result_index = index;
			}
		});

		if (result_index != null) {
			// FOUND replace previous value
			results[result_index].value = item_value;
		} else {
			// NO value has been found add new one
			results.push({
				name: item_name,
				value: item_value
			});
		}
	});

	var object = {};
	$.each(results, function (index, item) {
		object[item.name] = item.value;
	});

	return object;

}



function Clear() {
	
	$('.cts_validation .form-control').val('');
	$(".cts_validation .select2_normal").val('').trigger('change');
	whereStatement="";
	buildSearchCriteria();
	
	/* ===hijriDatePicker=== */
	$(".hijri-date").hijriDatePicker({
		locale: lang == 'ar' ? 'ar-sa' : 'en-us',
		allowInputToggle: true,
		isRTL: true,
		// viewMode:'months',
		keepOpen: false,
		useCurrent: false,
		hijri: false,
		// debug: true,
		showClear: false,
		showTodayButton: false,
		showClose: false,
		showSwitcher: true,
		icons: {
			previous: '<i class="fa fa-angle-double-right"></i>',
			next: '<i class="fa fa-angle-double-left"></i>',
			today: resources_date_of_day,
			clear: resoursec_clear,
			close: resources_close
		}
	});

	/* === event betwwen from and to date === */
	$("#FROMDATE").on('dp.change', function (data) {
		let date = data.date;

	//	$("#TODATE").data().HijriDatePicker.destroy();
	//	$('#TODATE').removeData('HijriDatePicker');
		$('#TODATE').hijriDatePicker({
			locale: "ar-sa",
			allowInputToggle: true,
			isRTL: true,
			// viewMode:'months',
			keepOpen: false,
			hijri: false,
			// debug: true,
			showClear: false,
			showTodayButton: false,
			showClose: false,
			showSwitcher: true,
			icons: {
				previous: '<i class="fa fa-angle-double-right"></i>',
				next: '<i class="fa fa-angle-double-left"></i>',
				today: resources_date_of_day,
				clear: resoursec_clear,
				close: resources_close
			},
			minDate: date.format("YYYY/M/D")
		});
	});
}


function PrintReport(){
	
	 let transferIds = [];
	   
	    var transferId = '';
		var folderId = '';
		    $(".checkboxes:checked").each(function() {
		    	
		    	
		    	transferIds.push(this.getAttribute("data-transferId"));
		   
		    	
		    	if (transferId != '') {
					// This will be replaced by "," in server side. Workarround for a current bug
					transferId += "/COMMA/";
				}
				if (folderId != '') {
					// This will be replaced by "," in server side. Workarround for a current bug
					folderId += "/COMMA/";
				}
				transferId += this.getAttribute("data-transferId");
				folderId += this.getAttribute("data-folderId");
		    	
		    	
		    });
	    
	    
	    
	    if(transferIds.length>0){
	    	debugger;
			var delegateName = '     ';
			var date = new Date();
			var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
			var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
			var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
			var sessionUser = $('#username').val();
			var depName = document.getElementById("departmentName").value;
			var paramNames = "transferIds,currentHijriDate,currentGregDate,fullname,depName";
			var paramValues = transferIds + "~~" + currentHijriStr + "~~" + gregDate
				 + "~~" + sessionUser + "~~" + depName;
			saveRecieptReportCounter(transferIds, "PostReport", paramNames, paramValues);


		} else {

			Swal.fire({
	            title: 'إنذار',
	            text: 'إختر صفّ على الأقل',
	            icon: 'warning',
	            confirmButtonText: new_corr_ok,
	        })
	    	
	    }
	 
}

function PrintAllReport(){
	 let transferIds = [];
	   
	    var transferId = '';
		var folderId = '';
		    $(".checkboxes").each(function() {
		    	
		    	transferIds.push(this.getAttribute("data-transferId"));
		   
		    	if (transferId != '') {
					// This will be replaced by "," in server side. Workarround for a current bug
					transferId += "/COMMA/";
				}
				if (folderId != '') {
					// This will be replaced by "," in server side. Workarround for a current bug
					folderId += "/COMMA/";
				}
				transferId += this.getAttribute("data-transferId");
				folderId += this.getAttribute("data-folderId");
		    	
		    	
		    });
	    
	    if(transferIds.length>0){
			debugger;
			var date = new Date();

		
			var delegateName = '     '
			var date = new Date();
			var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
			var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
			var gregDate = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
			var sessionUser = $('#username').val();
			var depName = document.getElementById("departmentName").value;
					
			var paramNames = "transferIds,currentHijriDate,currentGregDate,fullname,depName";
			var paramValues =  transferIds +"~~"+currentHijriStr + "~~" + gregDate
				 + "~~" + sessionUser + "~~" + depName;
			var date = new Date();

			saveRecieptReportCounter(transferIds, "PostReport", paramNames, paramValues);

		
	    }else{
	    	
	    	Swal.fire({
	            title: 'إنذار',
	            text: 'لا يوجد سجل للطباعة',
	            icon: 'warning',
	            confirmButtonText: new_corr_ok,
	        })
	    	
	    }
	
}

function exportPostReportToExcel(){
	var columns = table.rows('.selectedTrx').data();
	if(columns.length != 0) {
		var array = [];
		
		$.each(columns, function (key, value) {
			var obj = {};
			obj[resources_LABEL] = value["LABEL"];
			obj[resources_REFERENCE_NUMBER ] = value["REFERENCE_NUMBER"];
			obj[resources_Transfer_From_Dept_Ar] = value["TRANSFER_FROM_DEPT_ID"];
			obj[resources_TARGET] = value["TRANSFER_TO_DEPT_ID"];
			array.push(obj);
		});
		JSONToCSVConvertor(array, resources_PostReport, true)
	}
	else {
		Swal.fire({
			title: new_corr_warning,
			text: resources_Select_One_Item_Atleast,
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})
	}
}

function JSONToCSVConvertor(JSONData, ReportTitle, ShowLabel) {
	//If JSONData is not an object then JSON.parse will parse the JSON string in an Object
	var arrData = typeof JSONData != 'object' ? JSON.parse(JSONData) : JSONData;

	var CSV = '';
	//Set Report title in first row or line

	CSV += ReportTitle + '\r\n\n';

	//This condition will generate the Label/Header
	if (ShowLabel) {
		var row = "";

		//This loop will extract the label from 1st index of on array
		for (var index in arrData[0]) {

			//Now convert each value to string and comma-seprated
			row += index + ',';
		}

		row = row.slice(0, -1);

		//append Label row with line break
		CSV += row + '\r\n';
	}

	//1st loop is to extract each row
	for (var i = 0; i < arrData.length; i++) {
		var row = "";

		//2nd loop will extract each column and convert it in string comma-seprated
		for (var index in arrData[i]) {
			row += '"' + arrData[i][index] + '",';
		}

		row.slice(0, row.length - 1);

		//add a line break after each row
		CSV += row + '\r\n';
	}

	if (CSV == '') {
		alert("Invalid data");
		return;
	}

	//Generate a file name
	var fileName = "Report_";
	//this will remove the blank-spaces from the title and replace it with an underscore
	fileName += ReportTitle.replace(/ /g, "_");

	//Initialize file format you want csv or xls
	var uri = 'data:text/csv;charset=utf-8,\uFEFF' + encodeURI(CSV);

	// Now the little tricky part.
	// you can use either>> window.open(uri);
	// but this will not work in some browsers
	// or you will not get the correct file extension    

	//this trick will generate a temp <a /> tag
	var link = document.createElement("a");
	link.href = uri;

	//set the visibility hidden so it will not effect on your web-layout
	link.style = "visibility:hidden";
	link.download = fileName + ".csv";

	//this part will append the anchor tag and remove it after automatic click
	document.body.appendChild(link);
	link.click();
	document.body.removeChild(link);
}

