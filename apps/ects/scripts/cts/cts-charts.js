
var label1 = [];
var data1 = [];
var data2 = [];
var data3 = [];
var monthlyNames = [];
var monthlyClosedList = [];
var monthlyTotalList = [];
var monthlyClosedList2 = [];
var monthlyTotalList2 = [];
var monthlySignList = [];
var monthlyCompleteList = [];
var monthlyDelayedList = [];
var monthlyElectronicList = [];
var monthlyTotalClosedList = [];

var yearlyNames = [];
var yearlyClosedList = [];
var yearlyTotalList = [];
var yearlyClosedList2 = [];
var yearlyTotalList2 = [];
var yearlyClosedPercent = [];

var closedEnjCorrespon = 0;
var inboxEnjCorrespon = 0;
var totalEnjCorrespon = 0;
var closedEnjTransfer = 0;
var inboxEnjTransfer = 0;
var totalEnjTransfer = 0;
var totalElectronics = 0;
var totalNumCorrespNeedSign = 0;
var totalNumCorrespNeedComplete = 0;
var totalNumCorrespDelayed= 0;
var isManagerOnSelectedRole = false;
var privacylevel=1;
var whereCondition = "";
var languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var table;
var totalDataTableRecords = "";
var searchFields = "";
var tableNodeName = "CTS_FOLDER_TRANSFER_DASHBOARD";
var formData = {};

$(document).ready(function() {
	
	searchFields = "";
	formData.NodeName = tableNodeName;
	
	$('.full_loading').addClass('sk-loading');
	 privacylevel=$("#PrivacyLevel").val();
	
	var isManager = $("#UserIsManager").val();	
	
	// m3amer -- show user criteria depend on permission
	 ShowCriteria(isManager);
	 const date = new Date();
	    const day = String(date.getDate()).padStart(2, '0'); // Ensure two digits
	    const month = String(date.getMonth() + 1).padStart(2, '0'); // Months are zero-based
	    const year = date.getFullYear();
	    
	//m3amer set default date 1 week
	var datee = new Date();
	var toDateConvert = gregorianHijriConvertt(datee.getDate() , datee.getMonth() + 1 , datee.getFullYear());
	var datee2 = new Date();
    datee2.setDate(datee2.getDate() - 7);
    var fromDateConvert = gregorianHijriConvertt(datee2.getDate() , datee2.getMonth() + 1 , datee2.getFullYear());
//	$('#FROMDATE').val(fromDateConvert.year + '-' + fromDateConvert.month + '-' +  fromDateConvert.day);
//	$('#TODATE').val(toDateConvert.year + '-' + toDateConvert.month + '-' +  toDateConvert.day);
	$('#FROMDATE').val(day+"-"+month+"-"+year);
	$('#TODATE').val(day+"-"+month+"-"+year);
	//m3amer get user roles --- start
	var departments = $("#UserDepartments").val();	
	departments = departments.replace('{','');	
	departments = departments.replace('}','');
		
	var arr = departments.split(',');
	
	arr.forEach(function(item){		 
	
		var s = item.split('=');		
		$('#departmentsId').append($("<option></option>").attr("value", s[0].replace(' ','')).text(s[1] + ' - ' + s[0].replace(' ',''))); 
	
	});

	$('#departmentsId').val($("#UserDefaultDepartment").val());		
	
	// get user roles -- end
	
	displayDashboardInfo(true);
	 

  var sparkResize;

  $(window).resize(function(e) {
    clearTimeout(sparkResize);
    sparkResize = setTimeout(sparklineCharts, 100);
  });

  $('.full_loading').removeClass('sk-loading');
  
	/* ===hijriDatePicker=== */
	$(".hijri-date").hijriDatePicker({
		locale: "ar-sa",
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
			showSwitcher: false,
			icons: {
				previous: '<i class="fa fa-angle-double-right"></i>',
				next: '<i class="fa fa-angle-double-left"></i>',
				today: resources_date_of_day,
				clear: resoursec_clear,
				close: resources_close
			},
			minDate: date.format("YYYY/MM/D")
		});
	});
  

	$('#searchId').click(function() {
		
		$('.full_loading').addClass('sk-loading');
		
		 displayDashboardInfo(false);
		 
		 $('.full_loading').removeClass('sk-loading');
		 
	});

	
	$("#departmentsId").change(function() {
		
		$('.full_loading').addClass('sk-loading');
		
		$.ajax({
			type: "POST",
			url: 'OrganizationServlet?C=isusermanageronrole&selectedRoleName='+this.value,
			success: function (data) {				
				// m3amer -- show user criteria depend on permission
				 ShowCriteria(data.result);

				$('.full_loading').removeClass('sk-loading');
			}
		});
	});

	// get users on select2
	$('#user_key').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 0,
		ajax: {
			url: "OrganizationServlet?C=getuserbyrolename&roleName=" + $("#departmentsId").val(),
			params: {
				contentType: 'application/json; charset=utf-8'
			},
			dataType: 'json',
			type: 'POST',
			delay: 250,
			data: function (params) {
				var query = {
					search: params.term,
					page: params.page || 1
				}
				return query;
			},
			processResults: function (result) {

				users = [];				
				users.push({
					id: 'ALL',
					text: resource_IncludeAllRoleEmp,
					value: true
				});				
				
				for (var i = 0; i < result.length; i++) {
					users.push({
						id: result[i].id,
						text: result[i].name ,
						value: true
					});
				}
				return {
					results: users
				};
			}
		}
	});
	
	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	
	$('#totalCorrespNeedCompleteDiv').click(function() {
		buildDataTableWhereCondition(1);
	});

	$('#totalCorrespDelayedDiv').click(function() {
		buildDataTableWhereCondition(2);
	});

	$('#totalCorrespNeedSignDiv').click(function() {
		buildDataTableWhereCondition(3);
	});

	$('#CorrespondenceNumDiv').click(function() {
		buildDataTableWhereCondition(4);
	});

});


function displayDashboardInfo(isFirstLogin){	
	debugger;
	var includeSubRoles = isManagerOnSelectedRole ? $("#IncludeSubRole").is(':checked') : 'false';
	var fromDateHijri = $("#FROMDATE").val();
	var toDateHijri = $("#TODATE").val();
	var selectedRole = $("#departmentsId").val();
	
	var selectedEmp ;
	
	if(isManagerOnSelectedRole){		
		selectedEmp = $("#user_key" ).val();
	}else{
		selectedEmp = $("#userkey").val();
	}
//		
//	var fromDateGreg = convertDatess('islamic', 'gregorian', fromDateHijri.split("-")[0], fromDateHijri.split("-")[1], fromDateHijri.split("-")[2]);
//	var toDateGreg = convertDatess('islamic', 'gregorian', toDateHijri.split("-")[0], toDateHijri.split("-")[1], toDateHijri.split("-")[2]);

	var url = 'GetDashboardInfo?chartName='+ document.getElementById("chartName").value + '&selectedRole='+ selectedRole+'&includeSubRoles='+includeSubRoles+ '&selectedEmp='+ selectedEmp +'&fromDateGreg='+ fromDateHijri+ '&toDateGreg=' + toDateHijri ;

	$.ajax({
		url : url,
		type : "POST",
		data : null,
		processData : true,
	}).then(function(result) {

	    label1 = [];
		data1 = [];
		data2 = [];
		data3 = [];
		monthlyNames = [];
		monthlyClosedList = [];
		monthlyTotalList = [];
		monthlyClosedList2 = [];
		monthlyTotalList2 = [];
		monthlySignList = [];
		monthlyCompleteList = [];
		monthlyDelayedList = [];
		monthlyElectronicList = [];
		monthlyTotalClosedList = [];
		yearlyNames = [];
		yearlyClosedList = [];
		yearlyTotalList = [];
		yearlyClosedList2 = [];
		yearlyTotalList2 = [];
		yearlyClosedPercent = [];

		// total closed trx
		 closedEnjCorrespon = result.enjazTrx.correspondence[0].closed;
		 inboxEnjCorrespon = result.enjazTrx.correspondence[0].inbox;
		 totalEnjCorrespon = result.enjazTrx.correspondence[0].total;

		 closedEnjTransfer = result.enjazTrx.transfers[0].closed;
		 inboxEnjTransfer = result.enjazTrx.transfers[0].inbox;
		 totalEnjTransfer = result.enjazTrx.transfers[0].total;
		 
		 totalElectronics = result.enjazTrx.totalElectronicCorrespondences[0].total;
		 totalNumCorrespNeedSign = result.enjazTrx.correspondence[0].sign;
		 totalNumCorrespNeedComplete = result.enjazTrx.correspondence[0].needComplete;
		 totalNumCorrespDelayed= result.enjazTrx.correspondence[0].delayed;

		 
		label1.push(resources_EnjazTrx);
		label1.push(resources_NonEnjazTrx);
		data1.push(closedEnjCorrespon);
		data1.push(inboxEnjCorrespon);
		
		data2.push(closedEnjTransfer);
		data2.push(inboxEnjTransfer);


		for (var i = 0; i < result.enjazTrx.monthlyStatistical.length; i++) {
			var obj = result.enjazTrx.monthlyStatistical[i];
			monthlyNames.push(obj.label);
			monthlyClosedList.push(obj.closed);
			monthlyTotalList.push(obj.inbox)
		}

		for (var x = 0; x < result.enjazTrx.monthlyStatistical2.length; x++) {
			var obj2 = result.enjazTrx.monthlyStatistical2[x];
			monthlyClosedList2.push(obj2.closed);
			monthlyTotalList2.push(obj2.total)
			monthlyTotalClosedList.push(((obj2.closed/obj2.total) * 100).toFixed(2));
			monthlySignList.push(obj2.sign);
			monthlyCompleteList.push(obj2.needComplete);
			monthlyDelayedList.push(obj2.delayed);

		}

		for (var x = 0; x < result.enjazTrx.monthlyElectronicStatistical.length; x++) {
			var obj3 = result.enjazTrx.monthlyElectronicStatistical[x];
			monthlyElectronicList.push(obj3.total)
		}


		$("#CorrespondenceNumId").html(inboxEnjCorrespon);		
		$("#TransfersNumId").html(inboxEnjTransfer + closedEnjTransfer);				
		$("#totalElectronicId").html(totalElectronics);
		$("#totalCorrespNeedSignId").html(totalNumCorrespNeedSign);	
		$("#totalCorrespNeedCompleteId").html(totalNumCorrespNeedComplete);	
		$("#totalCorrespDelayedId").html(totalNumCorrespDelayed);	
		
//		var closedEnjTransfer = closedEnjTransfer == 0 ? 0 : ((closedEnjTransfer/totalEnjTransfer)*100).toFixed(2) ;
//		$("#totalClosedId").html('% ' + closedEnjTransfer);
	
		// animate increment ===================
			Number.prototype.format = function(n) {
			    var r = new RegExp('\\d(?=(\\d{3})+' + (n > 0 ? '\\.' : '$') + ')', 'g');
			    return this.toFixed(Math.max(0, Math.floor(n))).replace(r, '$&,');
			};
			
			$('.conuterInc').each(function () {
			    $(this).prop('counter', 0).animate({
			        counter: $(this).html()
			    }, {
			        duration: 5000,
			        easing: 'easeOutExpo',
			        step: function (step) {
			            $(this).text(step.format());
			        }
			    });
			});
		// ====================================
		
		

		  // START gauge
		  c3.generate({
		    bindto: '#gauge',
		    data:{
		      columns: [
		        [resources_EnjazCorrespondenceTitle, (closedEnjCorrespon/totalEnjCorrespon) * 100]
		      ],
		      type: 'gauge'
		    },
		    color:{
		      pattern: ['#1ab394', '#a6ddff']
		    }
		  });

		  c3.generate({
		    bindto: '#gauge2',
		    data:{
		      columns: [
		        [resources_EnjazTransfersTitle, (closedEnjTransfer/totalEnjTransfer) * 100]
		      ],
		      type: 'gauge'
		    },
		    color:{
		      pattern: ['#F8AC59', '#a6ddff']

		    }
		  });
		  
		  var chart = c3.generate({
			    bindto: '#barChart',
			    data: {
			      columns: [
			        [resources_EnjazCorrespondence].concat(monthlyClosedList)
			      ],
			      colors:{
			    	  [resources_EnjazCorrespondence]: '#1ab394',
			    	  [resources_ClosedTransfers]: '#f8c691'
			      },
			      type:'bar'
			    },
			    bar: {
			      width: {
			        ratio: 0.9
			      }
			    },
			    axis: {
			      x: {
			        type: 'category',
			        categories:monthlyNames,
			        tick: {
			          rotate: 30,
			        }
			      },
				y: {
			          tick: {
			              format: d => parseInt(d)
			          }
					}
			    }
			  });
			  setTimeout(function () {
			    chart.load({
			      columns: [
			        [resources_ClosedTransfers].concat(monthlyClosedList2)
			      ]
			    });
			  }, 1000);
			  
			  c3.generate({
				    bindto: '#lineChart',
				    data:{
				      columns: [
					        [resources_Correspondence].concat(monthlyTotalList),
					        [resources_EnjazCorrespondence].concat(monthlyClosedList)
				      ],
				      colors:{
				    	  [resources_Correspondence]: '#1ab394',
				    	  [resources_EnjazCorrespondence]: '#41aef1'
				      }
				    },
 				    axis: {
					  x: {
						  type: 'category',
						  categories: monthlyNames,//gazar
						  tick: {
							  rotate: 30,
						  }
					  },
					  y: {
			          tick: {
			              format: function (d) {
			                  return Number.isInteger(d) ? d : "";
			              }
			          }
					}
				  }
				  });


				  c3.generate({
				    bindto: '#slineChart',
				    data:{
				      columns: [
				        [resources_Transfers].concat(monthlyTotalList2),
				        [resources_ClosedTransfers].concat(monthlyClosedList2)
				      ],
				      colors:{
				    	  [resources_Transfers]: '#41aef1',
				    	  [resources_ClosedTransfers]: '#999'
				      },
				      type: 'spline'
				    },
					axis: {
					  x: {
						  type: 'category',
						  categories: monthlyNames,//gazar
						  tick: {
							  rotate: 30,
						  }
					  },
					y: {
			          tick: {
			              format: function (d) {
			                  return Number.isInteger(d) ? d : "";
			              }
			          }
					}
				  }
					 
				  });

		
				  sparklineCharts();								  
	});
}

// sparklineCharts
function sparklineCharts(){
		
   $("#sparkline1").sparkline(monthlyCompleteList, {
     type: 'line',
     width: '100%',
     height: '70',
     lineColor: '#1ab394',
     fillColor: "#ecfffb"
   });

   $("#sparkline5").sparkline(monthlySignList, {
       type: 'line',
       width: '100%',
       height: '70',
       lineColor: '#1ab394',
       fillColor: "#ecfffb"
     });

   $("#sparkline2").sparkline(monthlyTotalList, {
     type: 'line',
     width: '100%',
     height: '70',
     lineColor: '#1872ac',
     fillColor: "#f0f9ff"
   });

/*   $("#sparkline3").sparkline(monthlyTotalList2, {
     type: 'line',
     width: '100%',
     height: '70',
     lineColor: '#ed5565',
     fillColor: "#ffe8ea"
   });*/

   $("#sparkline4").sparkline(monthlyDelayedList, {
     type: 'line',
     width: '100%',
     height: '70',
     lineColor: '#F8AC59',
     fillColor: "#ffefdd"
   });
 }; 

 
 function ShowCriteria(isManager){
	 
	 isManagerOnSelectedRole = isManager;
	 debugger;
	 $('#IncludeSubRole').prop('checked', false);
	 $('#user_key').empty().append('<option value="'+$("#userkey").val()+'">'+$("#FirstNameHiddenAr").val() +' '+ $("#LastNameHiddenAr").val() +'</option>');

	 
	 if(isManager=='true' || isManager==true){
		 $("#SelectedEmpId").show();
		 $("#IncludeSubRoleId").show();
	 }else{		 
		 $("#SelectedEmpId").hide();
		 $("#IncludeSubRoleId").hide();
	 }
 }
 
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
			
			/*var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "100px",
				title: resources_procedures,
				render: function (data, type, row) {
					var buttons = "";
					
					buttons += '<button type="button" class="btn btn-info btn-circle dtooltip assign_roles_btn" data-original-title="' + resources_AssignRoles + '"><i class="fa fa-check"></i></button>' +
							   '<button type="button" class="btn btn-success btn-circle dtooltip edit_btn" data-original-title="' + resources_edit + '"><i class="fa fa-pencil"></i></button>' +
							   '<button type="button" class="btn btn-danger btn-circle dtooltip delete_btn" data-original-title="' + resources_Delete + '"><i class="fa fa-trash"></i></button>';
													
					return buttons;
				}
			};
			jsonArray.push(lastObject);*/
			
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
				dom: '<"html5buttons"B>lfrtip',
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
							"OrderBy" : "FOLDER_ID DESC"
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
					$('.ibox-content').removeClass('sk-loading');
				},
				"fnDrawCallback": function (oSettings) {
		            $('.dtooltip').tooltip({placement : 'right'});
				},
				createdRow: function ( row, data, index ) {
					//
				},
				"columnDefs": [{
					
				}]
			});
		}
	});
}

function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}

function buildDataTableWhereCondition(index) {
	debugger;
	$('.ibox-content').addClass('sk-loading');
	var includeSubRoles = 'false';
	var fromDateHijri = $("#FROMDATE").val();
	var toDateHijri = $("#TODATE").val();
	var selectedRole = $("#departmentsId").val();
	var selectedEmp =0;
	var currentDept=$("#departmentId").val();
	var structReveiver='false';
	if($("#userkey").val()=== $("#user_key" ).val() 
	&& $("#departmentsId").val()=== currentDept){
		structReveiver = $("#structReveiver").val();
		includeSubRoles = isManagerOnSelectedRole ? $("#IncludeSubRole").is(':checked') : 'false';
		}
		if(includeSubRoles === 'true')
		{
		$.ajax({
			type: "POST",
			url: 'OrganizationServlet?C=getallsubrolesbyparentrolename&ctsDepartmentID=' + $("#departmentsId").val(),
			dataType: "json",
			async:false,
			success: function (data) {
		
				selectedRole = data.map(function(item){
					return item.id;
				}).join("','");
		
				console.log(selectedRole);
			}
		});
		}
		
		
	if(isManagerOnSelectedRole){		
		selectedEmp = $("#user_key" ).val();
	}else{
		selectedEmp = $("#userkey").val();
	}
	if(selectedEmp=='ALL'){
		selectedEmp=0;
	}
//	var fromDateGreg = convertDatess('islamic', 'gregorian', fromDateHijri.split("-")[0], fromDateHijri.split("-")[1], fromDateHijri.split("-")[2]);
//	var toDateGreg = convertDatess('islamic', 'gregorian', toDateHijri.split("-")[0], toDateHijri.split("-")[1], toDateHijri.split("-")[2]);
//	
	var fromDateSql = fromDateHijri;//.split("/")[2] + "-" + fromDateHijri.split("/")[1] + "-" + fromDateHijri.split("/")[0];
	var toDateSql = toDateHijri;//.split("/")[2] + "-" + toDateHijri.split("/")[1] + "-" + toDateHijri.split("/")[0];
	toDateSql=toDateSql+" 23:59:00:000";
	
	if(index == 1) {
		$("#modalTitle").html(resources_TotalCorrespNeedComplete);
		if($("#DbType").val() == "sqlserver") {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox'  AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND CAST(DUEDATE AS DATE) = CAST(GETDATE() AS DATE)";
		}
		else {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox'  AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND TO_CHAR(DUEDATE, 'YYYY-MM-DD')  = TO_CHAR(SYSDATE , 'YYYY-MM-DD')";			
		}
	} else if(index == 2) {
		$("#modalTitle").html(resources_TotalCorrespDelayed);
		if($("#DbType").val() == "sqlserver") {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox'  AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND CAST(DUEDATE AS DATE) < CAST(GETDATE() AS DATE)";
		}
		else {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox'  AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND TO_CHAR(DUEDATE, 'YYYY-MM-DD')  < TO_CHAR(SYSDATE , 'YYYY-MM-DD')";
		}
	} else if(index == 3) {
		$("#modalTitle").html(resources_TotalCorrespNeedSign);
		if($("#DbType").val() == "sqlserver") {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL  AND TRANSFER_STATUS  = 'Inbox' AND TRANSFER_PURPOSE = 6   AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND TRANSFER_DATE >= CONVERT(DATETIME, '" + fromDateSql + "', 103)  AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDateSql + "', 103)";
		}
		else {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL  AND TRANSFER_STATUS  = 'Inbox' AND TRANSFER_PURPOSE = 6   AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND TRANSFER_DATE >= TO_DATE('" + fromDateSql + "' , 'DD-MM-YYYY')  AND TRANSFER_DATE <= TO_DATE('" + toDateSql + "' , 'DD-MM-YYYY')";
		}
	} else if(index == 4) {
		$("#modalTitle").html(resources_TotalCorrespondences);
		if($("#DbType").val() == "sqlserver") {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed'  and COALESCE(privacy,'0') <= '"+privacylevel+"' AND REFERENCE_NUMBER IS NOT NULL  AND TRANSFER_STATUS  = 'Inbox' AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND TRANSFER_DATE >= CONVERT(DATETIME, '" + fromDateSql + "', 103)  AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDateSql + "', 103)";
		}
		else {
			whereCondition = "TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacylevel+"'  AND REFERENCE_NUMBER IS NOT NULL  AND TRANSFER_STATUS  = 'Inbox' AND ((TRANSFER_TO_DEPT IN ('" + selectedRole + "') and transfer_to is null and '" + structReveiver+ "'='true') or ( TRANSFER_TO_DEPT IN ('" + selectedRole + "') and (transfer_to_id = " + selectedEmp + " or " + selectedEmp + "=0))) AND TRANSFER_DATE >= TO_DATE('" + fromDateSql + "' , 'DD-MM-YYYY')  AND TRANSFER_DATE <= TO_DATE('" + toDateSql + "' , 'DD-MM-YYYY')";					
		}
	}
	
	$("#correspondencesModal").modal("show");
	
	buildDataTableColumnsDef(formData);
}