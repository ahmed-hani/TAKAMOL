var ActionsUrlHidden = 'CTSC?C=';
var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var table;
var jsonArray = [];
var totalDataTableRecords = "";
var searchFields = "";
var parentTableNodeName = "AdvancedSearchResult_NEW";
var subTableNodeName = "CTS_FOLDER_TRANSFER_INTOUT_AR";
var formData = {};
var isSolrReady = '';
var rownNum = -1;
var homeSearch = "false";

var lang;
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  lang = "ar";
}else{
	  lang = "en";
}

$(document).ready(function () {

	// to build our hmtl criteria when open page
	buildSearchCriteria();
	$("#PRIVACY").val('0').trigger('change');
	$("#SERVICE_TYPE").val('0').trigger('change');

	$("#searchCriteria").submit(function (e) {

		e.preventDefault();

		document.getElementById("searchfield").value = '';
		searchFields = "";

		formData = serializeFormJSON($(this));
		formData.NodeName = parentTableNodeName;
		formData.PRIVACY = $("#PRIVACY").val();
		formData.FROMINTERNAL = $("#FROMINTERNAL").val();
		formData.TOINTERNAL = $("#TOINTERNAL").val();
		formData.SOURCE = $("#SOURCE").val();
		formData.TARGET = $("#TARGET").val();
		formData.SERVICE_TYPE=$("#SERVICE_TYPE").val();
//		formData.FROMDATE = $("#FROMDATE").val();
//		formData.TODATE = $("#TODATE").val();
		if($("#FROMDATE").data() != undefined && $("#FROMDATE").val() != ""){
			formData.FROMDATE = $("#FROMDATE").data().HijriDatePicker.date().format("iYYYY-iMM-iDD");
		}else{
			formData.FROMDATE = "";
		}
		
		if($("#TODATE").data() != undefined && $("#TODATE").val() != ""){
			formData.TODATE = $("#TODATE").data().HijriDatePicker.date().format("iYYYY-iMM-iDD");
		}else{
			formData.TODATE = "";
		}
		
		formData.EXACTREFNUM =  $("#EXACT_REF_NUM").is(":checked");		
		
		if($("#NATIONALITY").val())
		{
			formData.NATIONALITY = $("#NATIONALITY").select2('data')[0].text;
		}
		
		formData.NATIONAL_ID = $("#NATIONAL_ID").val();
		
		formData.PERSON_NATIONAL_ID = $("#PERSON_NATIONAL_ID").val();
		formData.MAIN_SUBJECT = $("#MAIN_SUBJECT").val();
		formData.Attachment_Content = $("#Attachment_Content").val();
		// formData.CASE_NUMBER = $("#CASE_NUMBER").val();
		// formData.CASE_DATE = $("#CASE_DATE").val();
		// formData.CASE_SUBJECT = $("#CASE_SUBJECT").val();
		if($("#CREATED_BY").val()) {
			formData.CREATED_BY = $("#CREATED_BY").val();
		}
		if($("#EXTERNAL_REFERENCE").val()) {
			formData.EXTERNAL_REFERENCE = $("#EXTERNAL_REFERENCE").val();
		}
		debugger;
		buildDataTableColumnsDef(formData);
	});


	/* ===select2=== */
	$(".select2_demo_1").select2({
		theme: 'bootstrap4',
		language: 'ar'
	});
	var datee = new Date();
	//var resss = convertDatess('gregorian', 'ummalqura', datee.getFullYear(), datee.getMonth() + 1, datee.getDate());
	
	//$("#YEAR").attr("value", resss.split("/")[2]);
	
	var gregorianYear = datee.getFullYear();

	$("#YEAR").val(gregorianYear);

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

		$("#TODATE").data().HijriDatePicker.destroy();
		$('#TODATE').removeData('HijriDatePicker');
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
		var res = convertDatess('gregorian', 'ummalqura', date.getFullYear(), date.getMonth() + 1, date.getDate());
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
		debugger;
		var language = $('#language').val();
		var selectedRow = table.row($(this).parents('tr')).data();

		var inputValue = "Main";
		var branchId = document.getElementById("branchId").value;
		var paramNames = "folderId,branchId,ImagePath";
		var paramValues = selectedRow.DKEY + "~~" + branchId+"~~false";

		var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=Barcode_Main_Search_"+language+"&paramNames=" +
			paramNames + "&paramValues=" + paramValues;

		window.open(url);
	});


	// Add event listener for opening and closing details
	$('#dataTables-cts').on('click', '.details-control', function () {

		var tr = $(this).closest('tr');
		var row = table.row(tr);

		if (row.child.isShown()) {
			// This row is already open - close it
			destroyChild(row);
			tr.removeClass('shown');
		} else {
			// Open this row
			// row.child( format(row.data()) ).show();
			createChild(row); // class is for background colour
			tr.addClass('shown');
			$('.sub_tbl').parent('td').css({
				'background': '#fff',
				'font-size': '12px',
				'padding': '20px'
			});
		}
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

    $("#advanced_search_btn").click(function(){
        $('#advanced_search').toggle('slow');
    });

	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	
	FillUserDepartments();
	$("#PRIVACY").on('change', function (data) {
		FillUserDepartments();
	});

	var filter = GetQueryString('filter');
	if(filter != "" && filter != null) {
		homeSearch = "true";
		document.getElementById("searchfield").value = '';
		searchFields = "";

		formData.NodeName = parentTableNodeName;
		formData.REFERENCE_NUMBER = filter;
		formData.LABEL = filter;
		formData.PRIVACY = $("#PRIVACY").val();
		formData.UserlevelDepartments = $("#UserlevelDepartments").val();
		formData.YEAR = $("#YEAR").val();
		buildDataTableColumnsDef(formData);
	}

});


function buildDataTableColumnsDef(formData) {
	
	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: formData,
		success: function (data) {
			
			var jsonArray = [];

			var firstObject = {
				className: 'details-control',
				orderable: false,
				data: null,
				defaultContent: '',
				width: "10px"
			};

			jsonArray.push(firstObject);
			
			for (var y = 0; y < data.ColumnsDef.length; y++) {
				var obj = {};
				 obj["data"] = data.ColumnsDef[y].Name;
				 obj["title"] = data.ColumnsDef[y].Description;
				 obj["width"] =  data.ColumnsDef[y].width + 'px';
				jsonArray.push(obj);
			}


			var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "400px",
				title: resources_procedures,
				render: function (data, type, row) {
					var returnedButtons = "";
					if(data.TYPE != 'Circular'){
					returnedButtons += '<button type="button" class="btn btn-warning btn-circle data_a3" data-toggle="tooltip" title="' + resources_VisualTracking + '"><i class="fa fa-sliders"></i></button>';
					}
					returnedButtons += '<button type="button" class="btn btn-danger btn-circle data_a4" data-toggle="tooltip" title="' + resources_printBarcode + '"><i class="fa fa-barcode"></i></button>'
						+'<button type="button" class="btn btn-primary btn-circle data_modal workspace_btn" data-toggle="tooltip" title="' + resources_open + '" onclick=openWorkSpace(' + row.DKEY + ')><i class="fa fa-envelope-open-o"></i></button>';
					
					if(data.TYPE == 'Incoming'){
						returnedButtons+='<button type="button" class="btn btn-primary btn-circle data_modal workspace_btn" data-toggle="tooltip" title="' + resources_printReviewCard + '" onclick=PrintReviewCard(' + row.DKEY + ')><i class="fa fa-barcode"></i></button>'; 
					}
					
					return returnedButtons;
				}
			};

			jsonArray.push(lastObject);
			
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
				responsive: true,
				dom: '<"html5buttons"B>BlTfgitp',
				buttons: [
					{
						extend: 'print',
						text: '<i class="fa fa-print"></i>',
						title: '',
						titleAttr: resources_print,
						exportOptions: {
							columns: [ 1, 2, 3, 4, 5],

							format: {
							      body: function (data, row, column, node) {
									debugger;
							        if (column === 4) { 
							          switch (data.trim()) {
							            case 'Incoming': return 'وارد خارجي';
							            case 'Internal_Draft': return 'مسودة داخلية';
							            case 'Internal': return 'معاملة داخلية';
							            case 'Outgoing': return 'صادر خارجي';
							            case 'Circular': return 'تعميم';
							            default: return data;
							          }
							        }
							        return data;
							      }
							    }
	
						}
	
					},
					{
						extend: 'excelHtml5',
						text: '<i class="fa fa-file-excel-o"></i>',
						titleAttr: resources_export_to_excel,
						exportOptions: {
							columns: [ 1, 2, 3, 4, 5 ],

							format: {
							      body: function (data, row, column, node) {
									debugger;
							        if (column === 4) { 
							          switch (data.trim()) {
							            case 'Incoming': return 'وارد خارجي';
							            case 'Internal_Draft': return 'مسودة داخلية';
							            case 'Internal': return 'معاملة داخلية';
							            case 'Outgoing': return 'صادر خارجي';
							            case 'Circular': return 'تعميم';
							            default: return data;
							          }
							        }
							        return data;
							      }
							    }
			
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
					"url": "GetSearchRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": parentTableNodeName,
							"Count": "no",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": totalDataTableRecords,
							"additionalFilter": searchFields,
							"LinkType": "both",
							"TableType": "Parent",
							"form": formData,
							"isSolrReady": isSolrReady,
							"homeSearch": homeSearch
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
					$("#dataTables-cts_wrapper > .dt-buttons").remove();
					$("#dataTables-cts_wrapper > .html5buttons").css("margin-top", "10px");
					homeSearch = "false";
				},

				createdRow: function (row, data, dataIndex) {
					
					// Assuming reference number is the 4th td in the row
//					var refNumElement = $(row).find('td:nth-child(4)');
//					var referenceNumber = refNumElement.text();
//					
//					if("${se.language1}"== "AR"){
//						var referenceNumberAr = convertNumberToArabic(referenceNumber);
//				    	if(data['PRIVACY'] != 'عادي')
//				    	{
//				    		referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
//				    	}
//				    	refNumElement.html(referenceNumberAr);
//					}
//					else{
//						refNumElement.html(referenceNumber);
//					}
			   // 	refNumElement.addClass("refNumAr");
			    	
			    	var documentType = $(row).find('td:nth-child(6)').text();
			    	var documentTypeText = '';
			    	
			    	if(language == "AR"){
				    	switch(documentType)
				    	{
				    		case 'Incoming':
				    		{
				    			documentTypeText = 'وارد خارجي';
				    			break;
				    		}
				    		case 'Internal_Draft':
				    		{
				    			documentTypeText = 'مسودة داخلية';
				    			break;
				    		}
				    		case 'Internal':
				    		{
				    			documentTypeText = 'معاملة داخلية';
				    			break;
				    		}
				    		case 'Outgoing':
				    		{
				    			documentTypeText = 'صادر خارجي';
				    			break;
				    		}
				    		case 'Circular':
				    		{
				    			documentTypeText = 'تعميم';
				    			break;
				    		}
				    	}
			    	}
			    	else{
			    		documentTypeText = documentType;
			    	}

			    	$(row).find('td:nth-child(6)').html(documentTypeText);
			    	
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

function createChild(row) {

	var formDataSub = {};
	formDataSub.NodeName = subTableNodeName;
	var parent = row.data();
	var index = row.index();

	var totalDBRecList = [];
	totalDBRecList[index] = '';

	var jsonArraySub = [];

	// This is the table we'll convert into a DataTable
	var subTable = $('<table class="sub_tbl table table-striped table-bordered nowrap cts_dataTable nowrap" width="100%"/>');

	// Display it the child row
	row.child(subTable).show();

	$.ajax({
		type: "POST",
		url: "AdvancedSearchColumnsDef",
		data: formDataSub,
		success: function (data) {

			var jsonArraySub = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {
debugger;
				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].width + 'px';
				jsonArraySub.push(obj);
			}

			jsonArraySub.push({
				data: "CorresPlace",
				title: resources_correspondencePlace,
				width: "100px"
			});
			
//			var lastObjectSub = {
//				className: "text-center actions",
//				orderable: false,
//				data: null,
//				width: "300px",
//				title: resources_procedures,
//				render: function (data, type, row) {
//
//					var obj = {};
//					obj.FOLDER_ID = row.FOLDER_ID;
//					obj.ACCEPTED = row.ACCEPTED;
//					obj.TRANSFER_TO_DEPT = row.TRANSFER_TO_DEPT;
//					obj.TRANSFER_STATUS = row.TRANSFER_STATUS;
//					obj.IS_ELECTRONIC = row.IS_ELECTRONIC;
//					obj.PRIVACY_ID = row.PRIVACY_ID;
//					obj.SERVICE_TYPE = row.SERVICE_TYPE;
//					obj.PRIORITY = row.PRIORITY;
//					obj.LOCKEDBY = row.LOCKEDBY;
//					obj.TRANSFER_TYPE = row.TRANSFER_TYPE;
//					obj.TRANSFER_PURPOSE = row.TRANSFER_PURPOSE;
//					obj.TRANSFER_STATUS = row.TRANSFER_STATUS;
//					obj.TYPE = row.TYPE;
//					obj.TRANSFER_ID = row.TRANSFER_ID;
//					obj.PRIORITY_ID = row.PRIORITY_ID;
//					obj.TRANSFER_TO = row.TRANSFER_TO;
//					obj.REFERENCE_NUMBER = row.REFERENCE_NUMBER;
//					obj.INDEX = index;
//					obj.NATIONALITY = row.NATIONALITY;
//					obj.CorresPlace = row.CorresPlace;
//						
//					return '<button type="button" class="btn btn-success btn-xs btn-rounded " onclick=MultiTransfer(\'' + JSON.stringify(obj) + '\');><i class="fa fa-check"></i> ' + resources_Transfer + '</button>' +
//						   '<button type="button" class="btn btn-danger btn-xs btn-rounded " onclick=Complete(\'' + JSON.stringify(obj) + '\');><i class="fa fa-times"></i> ' + resources_CloseSearch + '</button>'
//
//					/*return '<button type="button" class="btn btn-secondary btn-xs btn-rounded " onclick=acceptTransfer(\'' + JSON.stringify(obj) + '\');><i class="fa fa-link"></i> ' + resources_accept + '</button>' +
//						'<button type="button" class="btn btn-success btn-xs btn-rounded "  onclick=rejectedTransfer(\'' + JSON.stringify(obj) + '\');><i class="fa fa-check"></i> ' + resources_reject + '</button>' +
//						'<button type="button" class="btn btn-danger btn-xs btn-rounded " onclick=MultiTransfer(\'' + JSON.stringify(obj) + '\');><i class="fa fa-times"></i> ' + resources_Transfer + '</button>' +
//						'<button type="button" class="btn btn-danger btn-xs btn-rounded " onclick=Complete(\'' + JSON.stringify(obj) + '\');><i class="fa fa-times"></i> ' + resources_CloseSearch + '</button>';*/
//				}
//			};
//
//			jsonArraySub.push(lastObjectSub);

			var usersTable = subTable.DataTable({
				language: {
		            "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
		        },
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTgitp',
				buttons: [
				    {
				        extend: 'excel',
				        text: lang == 'ar' ? ' إكسل ' : ' Excel '
				    },
				    {
				        extend: 'csv',
				        text: lang == 'ar' ? ' تصدير إلى CSV ' : ' Export to CSV ',
				        enabled: false  
				    },
				    {
				        extend: 'copy',
				        text: lang == 'ar' ? ' نسخ ' : ' Copy '
				    },
				    {
				        extend: 'print',
				        text: lang == 'ar' ? ' طباعة ' : ' Print ',
						messageTop: '', 
						title: ''       
				    }
				],

				columnDefs: [{
					targets: 2,
					render: $.fn.dataTable.render.ellipsis(40, true)
				}],

				columns: jsonArraySub,
				"processing": true,
				"serverSide": true,
				"deferRender": true,

				"ajax": {
					"url": "GetSearchRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": subTableNodeName,
							"Count": "no",
							"FieldList": "min",
							"FolderId": parent.DKEY,
							"totalDataTableRecords": totalDBRecList[index],
							"LinkType": "both",
							"TableType": "Child",
							"isSolrReady": isSolrReady
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDBRecList[index] = json.totalDataTableRecords;
				}
			});
		}
	});
}

function destroyChild(row) {
	var tableSub = $("table", row.child());
	tableSub.detach();
	tableSub.DataTable().destroy();

	// And then hide the row
	row.child.hide();
}

function rebuildChild(row) {
	var tableSub = $("table", row.child());
	tableSub.DataTable().destroy();
	createChild(row);

}

function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}

function acceptTransfer(data) {

	var transfer = JSON.parse(data);

	var exist = checkToDept(transfer.TRANSFER_TO_DEPT);
	var transferType = transfer.TRANSFER_TYPE;
	var status = transfer.TRANSFER_STATUS;
	var transferId = transfer.TRANSFER_ID;

	if (exist == true && status == "Inbox") {

	} else {
		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;
	}

	if (transfer.ACCEPTED == 1) {

		Swal.fire({
			title: resources_Alert,
			text: resources_transferAlreadyAccepted,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;

	} else {

		var transferIds = [];
		transferIds.push(transferId);

		var data = JSON.stringify(transferIds);

		Swal.fire({
			title: resourcse_ask_accept_transfer,
			text: '( ' + transfer.REFERENCE_NUMBER + ' )',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: resources_yes,
			cancelButtonText: resources_no,
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {

				$.ajax({
					url: ActionsUrlHidden + 'accepttransfers&transferIds=' + data,
					cache: false,
					type: "POST",
					success: function (data) {

						Swal.fire({
							title: resources_done,
							text: resources_transfer_correspondence_sucess,
							icon: 'success',
							confirmButtonText: resources_ok,
							allowOutsideClick: false
						});

						var table = $('#dataTables-cts').DataTable();
						rebuildChild(table.row(transfer.INDEX));
					}
				}).fail(function (xhr) {

					Swal.fire({
						title: resources_error,
						text: resources_CallFailed,
						icon: 'error',
						confirmButtonText: resources_ok,
						allowOutsideClick: false
					});
				});
			}
		})
	}
}

function rejectedTransfer(data) {

	var transfer = JSON.parse(data);
	var transferIds = [];

	if (transfer.ACCEPTED != 1)
		transferIds.push(transfer.TRANSFER_ID);

	var exist = checkToDept(transfer.TRANSFER_TO_DEPT);
	var transferType = transfer.TRANSFER_TYPE;
	var status = transfer.TRANSFER_STATUS;
	var transferId = transfer.TRANSFER_ID;

	if (exist == true && transferType == "TO" && status == "Inbox") {

	} else {

		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;
	}

	if (transfer.ACCEPTED == 1) {

		Swal.fire({
			title: resources_Alert,
			text: resources_transferAlreadyAccepted,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;

	} else {

		var transferIds = [];
		transferIds.push(transferId);

		var data = JSON.stringify(transferIds);

		Swal.fire({
			title: resources_reject_transfer,
			text: '( ' + transfer.REFERENCE_NUMBER + ' )',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: resources_yes,
			cancelButtonText: resources_no,
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {

				$.ajax({
					url: ActionsUrlHidden + 'rejecttransfers&transferIds=' + data,
					cache: false,
					type: "POST",
					success: function (data) {

						if (data == "true") {

							Swal.fire({
								title: resources_done,
								text: resources_reject_correspondence_sucess,
								icon: 'success',
								confirmButtonText: resources_ok,
								allowOutsideClick: false
							});

							var table = $('#dataTables-cts').DataTable();
							rebuildChild(table.row(transfer.INDEX));
						} else {

							Swal.fire({
								title: resources_error,
								text: resources_CallFailed,
								icon: 'error',
								confirmButtonText: resources_ok,
								allowOutsideClick: false
							});
						}
					}

				});
			}
		})
	}
}

function MultiTransfer(data) {

	var accept = "true";
	var transfer = JSON.parse(data);

	var delegate = "";

	var documentId = transfer.FOLDER_ID;
	var transferId = transfer.TRANSFER_ID;
	var categoryName = transfer.TYPE;
	var accepted = transfer.ACCEPTED;
	var transferType = transfer.TRANSFER_TYPE;
	var status = transfer.TRANSFER_STATUS;
	var isElectronic = transfer.IS_ELECTRONIC;
	var privacy = transfer.PRIVACY_ID;
	var serviceType = transfer.SERVICE_TYPE;
	var priority = transfer.PRIORITY;

	rowNum = transfer.INDEX;

	var exist = checkToDept(transfer.TRANSFER_TO_DEPT);

	if (exist == true && transferType == "TO" && status == "Inbox") {

	} else {

		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;
	}


	if (accepted != 1) {

		accept = "false";
	}

	var checkedOut = CheckUserTransferPermission(transferId);

	if (!checkedOut) {

		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;

	} else {

		var isValid = true;

		if (isValid) {

			var gctId = '';

			if (transfer.LOCKEDBY != null && transfer.LOCKEDBY != "") {

				gctId = transfer.LOCKEDBY;
			}

			if ($('#DelegatedUserGtIdHidden').val() != "") {

				delegate = $('#DelegatedUserGtIdHidden').val();
				delegateDept = $('#DelegatedDeptIdHidden').val();
			}

			if (transfer.TRANSFER_PURPOSE != "29" && transfer.TRANSFER_TYPE != "CC") {

			} else {

				Swal.fire({
					title: resources_Alert,
					text: resource_ThisCorrespondenceClosed,
					icon: 'warning',
					confirmButtonText: resources_ok,
					allowOutsideClick: false
				});

				return false;
			}
		}
	}

	if (accept == "true") {

		$('#transferModal').modal();

		$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&transferId=" + transferId + "&documentId=" + documentId + "&category=" + categoryName + "&commingFrom=search");

		$('#iframe_container_inside_transfer').on('load', function () {
			$(this).contents().find(".page-heading").hide();
		});

	} else {

		var transferIdss = [];

		transferIdss.push(transfer.TRANSFER_ID);

		var data = JSON.stringify(transferIdss);

		$.ajax({
			url: ActionsUrlHidden + 'accepttransfers&transferIds=' + data,
			cache: false,
			type: "POST",
			success: function (data) {

				Swal.fire({
					title: resources_done,
					text: resources_sucess_accept,
					icon: 'success',
					confirmButtonText: resources_ok,
					allowOutsideClick: false
				});


				$('#transferModal').modal();

				$('#iframe_container_inside_transfer').attr('src', "ShowPageTransfer?Template=apps/ects/templates/Transfer/Transfer.html&UseFM=yes&transferId=" + transferId + "&documentId=" + documentId + "&category=" + categoryName + "&commingFrom=search");

				$('#iframe_container_inside_transfer').on('load', function () {
					$(this).contents().find(".page-heading").hide();
				});
			}
		}).fail(function (xhr) {

			Swal.fire({
				title: resources_error,
				text: resources_CallFailed,
				icon: 'error',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
		});
	}
}

function Complete(data) {

	var transfer = JSON.parse(data);

	var exist = checkToDept(transfer.TRANSFER_TO_DEPT);
	var transferType = transfer.TRANSFER_TYPE;
	var status = transfer.TRANSFER_STATUS;

	if (exist == true && transferType == "TO" && status == "Inbox") {

	} else {

		Swal.fire({
			title: resources_Alert,
			text: resource_ThisCorrespondenceClosed,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});

		return false;
	}

	if (transfer.ACCEPTED) {

		var isValid = false;
		var locked = "false";
		var language = $('#language').val();

		if (locked == "true") {

			gctId = transfer.LOCKEDBY_ID;
			var receiverName = transfer["LOCKEDNAME_" + language];
			if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
				isValid = true;
			} else {

				Swal.fire({
					title: resources_Alert,
					text: resources_LockedBy + transfer.LOCKEDBY,
					icon: 'warning',
					confirmButtonText: resources_ok,
					allowOutsideClick: false
				});

				return false;
			}
		} else {

			isValid = true;
		}

		var checkedOut = CheckUserTransferPermission(transfer.TRANSFER_ID);

		if (!checkedOut) {

			Swal.fire({
				title: resources_Alert,
				text: resource_ThisCorrespondenceClosed,
				icon: 'warning',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});

			return false;

		}
		
		
		if (isValid) {

			var gctId = '';

			if (transfer.TRANSFER_TO != null && transfer.TRANSFER_TO != "") {
				gctId = transfer.TRANSFER_TO;
			}


			if (transfer.TRANSFER_PURPOSE_ID != 29 && transfer.TRANSFER_TYPE != 'CC') {

				var delegate = '';

				if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
					delegate = document.getElementById("DelegatedUserGtIdHidden").value;
				} else {
					delegate = 0;
				}

				var referenceNumber = transfer.REFERENCE_NUMBER;

				if (referenceNumber == null) {

					Swal.fire({
						title: resources_Alert,
						text: resources_register_first,
						icon: 'warning',
						confirmButtonText: resources_ok,
						allowOutsideClick: false
					});

					return false;

				} else {

					var innerHtml = '<h2 class="m-b-md">' + resources_close_reason + '</h2>';
					innerHtml += '<input id="closeReasonId" type="text" class="form-control">';
					innerHtml += '<p  id="warnDivId" class=" m-t-sm alert alert-danger" style = "display: none"> ' + resources_close_reason + '</p>';
					$("#warnDivId").hide();

					var reason = '';
					var postedData;


					swal.fire({
						title: resources_CompleteConfirmation,
						text: '( ' + transfer.REFERENCE_NUMBER + ' )',
						confirmButtonText: resources_yes,
						cancelButtonText: resources_no,
						showCancelButton: true,
						confirmButtonColor: "#DD6B55",
						showLoaderOnConfirm: true,
						allowOutsideClick: false,
						html: innerHtml,
						preConfirm: function() {

							reason = $("#closeReasonId").val();

							if (reason == '') {
								$("#warnDivId").show();
								return false
							} else {
								$("#warnDivId").hide();

								var delegate;

								if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
									delegate = document.getElementById("DelegatedUserGtIdHidden").value;
								} else {
									delegate = 0;
								}

								postedData = {
									token: document.getElementById("TokenHidden").value,
									documentId: transfer.FOLDER_ID,
									note: reason,
									transferId: transfer.TRANSFER_ID,
									delegatedUserGctId: delegate
								};

								return true;
							}
						}
					}).then(function(result) {

						if (result.value) {

							$.ajax({
								type: "POST",
								url: ActionsUrlHidden + 'CompeletDraftCorrespondence',
								data: postedData,
								processData: true,
								success: function (data) {

									if (data == "true") {

										Swal.fire({
											title: resources_done,
											text: resources_close_correspondence_success,
											icon: 'success',
											confirmButtonText: resources_ok,
											allowOutsideClick: false
										});

										var table = $('#dataTables-cts').DataTable();
										rebuildChild(table.row(transfer.INDEX));

									} else {
										Swal.fire({
											title: resources_error,
											text: resources_repeat,
											icon: 'error',
											confirmButtonText: resources_ok,
											allowOutsideClick: false
										});
									}
								}
							});
						}
					});
				}
			}
		} else {

			Swal.fire({
				title: resources_Alert,
				text: resources_CcedAlert,
				icon: 'warning',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
			return false;
		}
	} else {

		Swal.fire({
			title: resources_Alert,
			text: resources_documentNotAccepted,
			icon: 'warning',
			confirmButtonText: resources_ok,
			allowOutsideClick: false
		});
		return false;
	}
}

function isCheckedOut(documentId) {
	var checkResult = "";
	$.ajax({
		url: ActionsUrlHidden + 'IsCheckedOut&documentId=' + documentId,
		cache: false,
		type: "GET",
		async: false,
		success: function (data) {
			if (data.isLocked == true) {
				checkResult = "1";
			} else {
				checkResult = "0";
			}
		}
	}).fail(function (xhr) {
		Alert(resources_CallFailed);
	});
	return checkResult;
}

function CompeletDraftCorrespondence(text, data) {

	var ctsUserId = document.getElementById("ctsUserId").value;
	var delegate;

	if (document.getElementById("DelegatedUserGtIdHidden").value != '') {

		delegate = document.getElementById("DelegatedUserGtIdHidden").value;
	} else {
		delegate = 0;
	}
	var data = {
		token: ctsUserId,
		documentId: data.FOLDER_ID,
		note: text,
		transferId: data.TRANSFER_ID,
		delegatedUserGctId: delegate
	};
	var postedData = JSON.stringify(data);
	$.ajax({
		type: "POST",
		url: ActionsUrlHidden + 'CompeletDraftCorrespondence',
		data: JSON.parse(postedData),
		processData: true,
	}).then(function () {
		sweetAlert.close();
		var table = $('#dataTables-cts').DataTable();
		rebuildChild(table.row(transfer.INDEX));

		if (delegate != "" && delegate != "0") {
			window.parent.RefreshDelegationTreeByCode(delegate);
		}

	});
}

function openWorkSpace(folderId) {

	var documentId = folderId;
	var transferId = "";
	var documentCategory = "";

	$('#workspaceModal').modal();

	var url = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId=" + transferId + "&documentId=" + documentId + "&documentCatgeory=" + documentCategory + "&nodeId=30210&SearchPage=true";

	$('#iframe_container_workspace').attr('src', url);

}

function PrintReviewCard(folderId){


	var date = new Date();
	var res = convertDatess('gregorian', 'ummalqura', date.getFullYear(), date.getMonth() + 1, date.getDate());
	var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	var reportName = "reviewCard";

	var paramNames = "folderCode,currentHijriDate";
	var paramValues = folderId + "~~" + currentHijriStr;
	var url = "CTSC?C=showreport&UseFM=yes&output=PDF" +
		"&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" +
		reportName + "&paramNames=" + paramNames + "&paramValues=" +
		paramValues;

	window.open(url);
}


function checkToDept(obj) {

	var exist = false;
	var allDepartment = document.getElementById("ctsDepartments").value;

	var dept = allDepartment.split(",");

	for (var i = 0; i < dept.length; i++) {
		if (parseInt(obj) === parseInt(dept[i].replace("'", "").replace("'", ""))) {
			exist = true;
			break;
		}
	}

	return exist;
}

function closeTransferModal() {

	$("#transferModal").modal('hide');

	if (rowNum >= 0) {
		var table = $('#dataTables-cts').DataTable();
		rebuildChild(table.row(rowNum))
	}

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
	
	$('.cts_validation .select2_normal').val($('.cts_validation .select2_normal option:eq(0)').val()).trigger('change');
	$("#PRIVACY").val('0').trigger('change');
	$("#PRIORITY").val('0').trigger('change');
	$("#SERVICE_TYPE").val('0').trigger('change');
	$("#SECRECY").val('0').trigger('change');
	$("#IMPORTANCE").val('0').trigger('change');
	$("#NATIONALITY").val('0').trigger('change');
	$("input:radio").prop('checked', false);
	$("input:checkbox").prop('checked', false);
	var datee = new Date();
	//var resss = convertDatess('gregorian', 'ummalqura', datee.getFullYear(), datee.getMonth() + 1, datee.getDate());
   //$("#YEAR").val(resss.split("/")[2]);
	var gregorianYear = datee.getFullYear();
	$("#YEAR").val(gregorianYear);

	//$(".cts_validation .select2_normal").val('').trigger('change');
}

function FillUserDepartments()
{
	  var privacy = $("#PRIVACY").val();
	  var userId = $("#ctsUserId").val();
	  $.ajax({
		  type: "POST",
	      url: 'OrganizationServlet?C=getuserdepartments&filter=' + privacy+'&userId=' + userId, 
	      async: false,
	      success: function (data) {
	    	   var name = data.name;
	    	   if(name)
	    	   {
	    		   $("#UserlevelDepartments").val(name);
	    	   }
	    	   else
	    	   {
	    		   $("#UserlevelDepartments").val("''");
	    	   } 
			}
	  });
}

function CheckUserTransferPermission(transferId) {
	var checkResult = false;
	$.ajax({
		url: 'Correspondence?C=checkusertransferpermission&transferId=' + transferId,
		cache: false,
		type: "POST",
		async: false,
		success: function (data) {
			
			checkResult = data.result;
		}
	}).fail(function (xhr) {
		Alert(resources_CallFailed);
	});
	return checkResult;
}
