var ActionsUrlHidden = 'RequestOriginalServlet?C=';
var languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var tableNodeName = 'REQUEST_ORIGINAL_GRID';
var table;
var jsonArray = [];
var totalDataTableRecords = "";
var searchFields = "";
var formData = {};
var isSolrReady = '';
var rownNum = -1;
var whereCondition = "";

var lang;
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  lang = "ar";
}else{
	  lang = "en";
}

$(document).ready(function () {
	document.getElementById("searchfield").value = '';
	searchFields = "";

	formData.NodeName = tableNodeName;
	formData.roleId = $("#UserDepartmentId").val();
	
	if($("#mode").val() == "sent") {
		whereCondition = " REQUESTED_BY = '" + $("#TokenHidden").val() + "' AND TRANSFER_TO_DEPT_ID = '" + formData.roleId + "' AND (ACCEPTED is null OR ACCEPTED = 1) AND (CONFIRMED is null OR CONFIRMED = 0)";
	}
	else if($("#mode").val() == "inbox") {
		whereCondition = " TRANSFER_FROM_DEPT_ID = '" + formData.roleId + "' AND ACCEPTED is null OR ACCEPTED = 1 AND (CONFIRMED is null OR CONFIRMED = 0)";
	}
	
	buildDataTableColumnsDef(formData)
	
	
	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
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
});

function buildDataTableColumnsDef(formData) {

	totalDataTableRecords = ""

	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: formData,
		success: function (data) {

			var jsonArray = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {

				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].Width;
				jsonArray.push(obj);
			}
			
			if($("#mode").val() == "inbox") {
				var lastObject = {
					className: "text-center actions",
					orderable: false,
					data: null,
					width: "100px",
					title: resources_procedures,
					render: function (data, type, row) {
						var buttons = "";
						if(data.ACCEPTED == "1")
							buttons += '<button type="button" class="btn btn-success btn-circle dtooltip print_btn" data-original-title="' + resources_print + '"><i class="fa fa-print"></i></button>';
						else
							buttons += '<button type="button" class="btn btn-info btn-circle dtooltip accept_btn" data-original-title="' + resources_accept + '"><i class="fa fa-check"></i></button>' +
									   '<button type="button" class="btn btn-danger btn-circle dtooltip reject_btn" data-original-title="' + resources_reject + '"><i class="fa fa-close"></i></button>';
														
						return buttons;
					}
				};
				jsonArray.push(lastObject);
			}
			
			if ($.fn.dataTable.isDataTable('#dataTables-cts')) {
				$('#dataTables-cts').DataTable().clear();
				$('#dataTables-cts').DataTable().destroy();
			}

			table = $('#dataTables-cts').DataTable({
				ordering: false,
				filter: false,
				language: {
					"url": languageUrl
				},
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				buttons: [],
				"scrollX": true,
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
							"NodeName": formData.NodeName,
							"Count": "no",
							"JSONCTS": "true",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": totalDataTableRecords,
							"additionalFilter": searchFields,
							"LinkType": "both",
							"TableType": "Parent",
							"Where": whereCondition,
							"OrderBy" : "DKEY DESC"
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
					var api = this.api();
					api.column(0).visible( false );
					if ($("#mode").val() == "inbox") {
						api.column(4).visible( false );
					}
				},
				"fnDrawCallback": function (oSettings) {
		            $('.dtooltip').tooltip({placement : 'right'});
				},
				"columnDefs": [{
					"targets": 4,
					"createdCell": function (td, cellData, rowData, row, col) {
						if ( col == 4 && rowData.ACCEPTED == 1 ) {
							$(td).html('<button type="button" class="btn btn-info btn-circle dtooltip confirm_btn" data-original-title="' + resources_Confirm + '"><i class="fa fa-check"></i></button>')
						}
					}
				}]
			});
		}
	});
	
	$('#dataTables-cts').on('click', '.accept_btn', function (e) {
		var tr = $(this).parents('tr');
		Swal.fire({
			title: resources_Wanna_Accept_Request,
			text: new_corr_fire_desc,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonText: new_corr_yes,
			cancelButtonText: new_corr_no,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function (result) {
			if (result.value) {
				var selectedRow = table.row($(tr)).data();

				$.ajax({
					type: "POST",
					url:"RequestOriginalServlet?C=acceptrequest&id=" + selectedRow.DKEY
				}).then(function (result) {
					Swal.fire({
						title: resources_Request_Accepted,
						text: resources_Request_Successfully_Accepted,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
					
					$('#dataTables-cts').DataTable().clear();
					$('#dataTables-cts').DataTable().destroy();
					buildDataTableColumnsDef(formData);
				}).fail(function (xhr) {
					alert(xhr);
				});
			}
		})
	});
	
	$('#dataTables-cts').on('click', '.reject_btn', function (e) {
		var tr = $(this).parents('tr');
		Swal.fire({
			title: resources_Wanna_Reject_Request,
			//text: new_corr_fire_desc,
			text: resources_Undone,
			   html: '<input type="text" class="form-control" id="reject-reason">',
			   inputAttributes: {
				 autocapitalize: 'off'
			},
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#DD6B55',
			confirmButtonText: new_corr_yes,
			cancelButtonText: grid_cannot_revert,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function (result) {
			if (result.value) {
				var rejectReason = $('#reject-reason').val();
				if(rejectReason.trim() == "") {
					Swal.fire({
						title: new_corr_warning,
						text: resources_reject_reason,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'warning'
					});
				}
				else {
					var selectedRow = table.row($(tr)).data();
					
					$.ajax({
						type: "POST",
						url:"RequestOriginalServlet?C=rejectrequest&id=" + selectedRow.DKEY + "&reason=" + rejectReason
					}).then(function (result) {
						Swal.fire({
							title: resources_Request_Rejected,
							text: resources_Request_Successfully_Rejected,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'success'
						});
						
						$('#dataTables-cts').DataTable().clear();
						$('#dataTables-cts').DataTable().destroy();
						buildDataTableColumnsDef(formData);
					}).fail(function (xhr) {
						alert(xhr);
					});
				}
			}
		})
	});
	
	$('#dataTables-cts').on('click', '.confirm_btn', function (e) {
		var tr = $(this).parents('tr');
		Swal.fire({
			title: resources_Wanna_Confirm_Request,
			text: new_corr_fire_desc,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonText: new_corr_yes,
			cancelButtonText: new_corr_no,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function (result) {
			if (result.value) {
				var selectedRow = table.row($(tr)).data();
				
				$.ajax({
					type: "POST",
					url:"RequestOriginalServlet?C=confirmrequest&id=" + selectedRow.DKEY
				}).then(function (result) {
					Swal.fire({
						title: resources_Request_Confirmed,
						text: resources_Request_Successfully_Confirmed,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
					
					$('#dataTables-cts').DataTable().clear();
					$('#dataTables-cts').DataTable().destroy();
					buildDataTableColumnsDef(formData);
				}).fail(function (xhr) {
					alert(xhr);
				});
			}
		})
	});
	
	$('#dataTables-cts').on('click', '.print_btn', function (e) {
		var tr = $(this).parents('tr');
		Swal.fire({
			title: resources_Wanna_Print,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonText: new_corr_yes,
			cancelButtonText: new_corr_no,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function (result) {
			if (result.value) {
				var selectedRow = table.row($(tr)).data();
				
				var date = new Date();
				var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
				var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
				
				var paramNames = "username,depName,fullName,currentHijriDate,dkey";
				var paramValues = document.getElementById("ContactGcIdHidden").value+","+document.getElementById("departmentName").value + "," + document.getElementById("username").value + "," + currentHijriStr + "," + selectedRow.DKEY;
				
				var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
					+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=recieptNote_original&paramNames="
					+ paramNames + "&paramValues="
					+ paramValues;
				window.open(url);
			}
		})
	});
}

function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}