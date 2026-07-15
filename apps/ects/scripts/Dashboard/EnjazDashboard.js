
var colors = [ "#02d18f" , "#f9e071"];
var colorsBar  = [ 
	window.chartColors.blue,
	window.chartColors.red,
    window.chartColors.orange,
    window.chartColors.yellow,
    window.chartColors.green,
]
var label1 = [];
var data1 = [];
var data2 = [];
var monthlyNames = [];
var monthlyClosedList = [];
var monthlyTotalList = [];
var monthlyClosedList2 = [];
var monthlyTotalList2 = [];

var yearlyNames = [];
var yearlyClosedList = [];
var yearlyTotalList = [];
var yearlyClosedList2 = [];
var yearlyTotalList2 = [];
var yearlyClosedPercent = [];



$(document).ready(function() {

	InitializeDatePicker('gregorian', calendarLanguage);
	$("#submit").attr('value', resources_Search);

	$(window).keypress(function(e) {
		if (e.which == 13) {
			e.preventDefault();
		}
	});

	fillCharts();
	fillRoles();

	$("#selectedRole").change(function() {
		var selectedRole = $(this).children("option:selected").val();
		fillEmps(selectedRole);
	});
});

function Search() {

//	if ($('#FromDueDateInput').val() != '' && $('#ToDueDateInput').val() != '' && !CompareDates()) {
		
		fillCharts();
//	}
}

function fillCharts() {

	clearValues();
	buildCharts();

	var selectedRole = document.getElementById("selectedRole").value;
	var selectedEmp = document.getElementById("selectedEmp").value;

	var fromDateHijri = $('#FromDueDateInput').val();
	var toDateHijri = $('#ToDueDateInput').val();

	var fromDateGreg = '';
	if (fromDateHijri) {
		fromDateGreg = convertDatess('islamic', 'gregorian', fromDateHijri.split("/")[2], fromDateHijri.split("/")[1], fromDateHijri.split("/")[0])
	}

	var toDateGreg = '';
	if (toDateHijri) {
		toDateGreg = convertDatess('islamic', 'gregorian', toDateHijri.split("/")[2], toDateHijri.split("/")[1], toDateHijri.split("/")[0])
	}

	var url = 'GetSolrFacet?chartName='+ document.getElementById("chartName").value + '&selectedRole='+ selectedRole+ '&selectedEmp='+ selectedEmp+ '&fromDateGreg='+ fromDateGreg+ '&toDateGreg=' + toDateGreg + '&UserDefaultDepartment=' +  document.getElementById("UserDefaultDepartment").value;

	
	
	$.ajax({
		url : url,
		type : "POST",
		data : null,
		processData : true,
	}).then(function(result) {

		// total closed trx
		 closedEnjCorrespon = result.enjazTrx.correspondence[0].closed;
		 inboxEnjCorrespon = result.enjazTrx.correspondence[0].inbox;
		 totalEnjCorrespon = result.enjazTrx.correspondence[0].total;
		 
		 closedEnjTransfer = result.enjazTrx.transfers[0].closed;
		 inboxEnjTransfer = result.enjazTrx.transfers[0].inbox;
		 totalEnjTransfer = result.enjazTrx.transfers[0].total;
		 
		$("#totalCorres").text(closedEnjCorrespon);
		 $("#totalTrx").text(closedEnjTransfer);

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
			monthlyTotalList.push(obj.total)
		}

		for (var x = 0; x < result.enjazTrx.monthlyStatistical2.length; x++) {
			var obj2 = result.enjazTrx.monthlyStatistical2[x];
			monthlyClosedList2.push(obj2.closed);
			monthlyTotalList2.push(obj2.total)
		}
		
		
		for (var y = 0; y < result.enjazYearTrx.yearlyStatistical.length; y++) {
			var obj3 = result.enjazYearTrx.yearlyStatistical[y];
			yearlyNames.push(obj3.label);
			yearlyClosedList.push(obj3.closed);
			yearlyTotalList.push(obj3.total)
		}

		for (var z = 0; z < result.enjazYearTrx.yearlyStatistical.length; z++) {
			var obj4 = result.enjazYearTrx.yearlyStatistical2[z];
			yearlyClosedList2.push(obj4.closed);
			yearlyTotalList2.push(obj4.total)
			yearlyClosedPercent.push((obj4.closed/obj4.total) * 100);
		}
		
		 var ctx = document.getElementById('closed_transfer').getContext('2d');
		 var ctx2 = document.getElementById('transfer').getContext('2d');
		 var ctx3 = document.getElementById('canvas3').getContext('2d');
		 var ctx6 = document.getElementById('depts_done').getContext('2d');
		 var ctx8 = document.getElementById('morslat_done_yearly').getContext('2d');
		 var ctx9 = document.getElementById('transfers').getContext('2d');
		 var ctx10 = document.getElementById('transfer_done_yearly').getContext('2d');

		 new Chart(ctx2, config_transfers2);
		 new Chart(ctx3, config_closed_transfer);
		 new Chart(ctx6, config_depts_done);
		 new Chart(ctx8, config_transfer_done_yearly2);
		 new Chart(ctx10, config_transfer_done_yearly);
		 new Chart(ctx, config_correspondence);
		 new Chart(ctx9, config_transfers);
		
	});
}

function buildCharts(){
	
	  $('#transfer_done_yearly').remove(); 
	  $('#transfer_done_yearly_div').append('<canvas id="transfer_done_yearly" style="width: 100%; height: 300px; background-color: white;"></canvas>');

	  $('#morslat_done_yearly').remove(); 
	  $('#morslat_done_yearly_div').append('<canvas id="morslat_done_yearly" style="width: 100%; height: 300px; background-color: white;"></canvas>');

	  $('#depts_done').remove(); 
	  $('#depts_done_div').append('<canvas id="depts_done" style="width: 100%; height: 150px; background-color: white;"></canvas>');

	  $('#transfer').remove(); 
	  $('#transfer_div').append('<canvas id="transfer" style="width: 100%; height: 300px; background-color: white;"></canvas>');

	  $('#transfers').remove(); 
	  $('#transfers_div').append('<canvas id="transfers" style="width: 100%; height: 300px; background-color: white;"></canvas>');

	  $('#closed_transfer').remove(); 
	  $('#closed_transfer_div').append('<canvas id="closed_transfer" style="width: 100%; height: 300px; background-color: white;"></canvas>');

	  $('#canvas3').remove(); 
	  $('#canvas3_div').append('<canvas id="canvas3" style="width: 100%; height: 300px; background-color: white;"></canvas>');
  
	  $('#totalCorres').html("");
	  $('#totalTrx').html("");
}

function clearValues(){

	label1.length = 0;
	data1.length = 0;
	data2.length = 0;

	monthlyNames.length = 0;
	monthlyClosedList.length = 0;
	monthlyTotalList.length = 0;
	monthlyClosedList2.length = 0;
	monthlyTotalList2.length = 0;
	
	yearlyNames.length = 0;
	yearlyClosedList.length = 0;
	yearlyTotalList.length = 0;
	yearlyClosedList2.length = 0;
	yearlyTotalList2.length = 0;
	yearlyClosedPercent.length = 0;

}

function fillRoles() {

	var selectRoles = document.getElementById("selectedRole");

	$.ajax({
			url : document.getElementById("ActionsUrlHidden").value
				  + 'getallSubRolesbyParentRoleName&ctsDepartmentID='+ document.getElementById("UserDefaultDepartment").value,
			type : "POST",
			data : null,
			dataType : 'json'
		 }).then(function(roles) {

			var el = document.createElement("option");
			el.textContent = resources_All;
			el.value = 0;
			selectRoles.appendChild(el);

			for (var i = 0; i < roles.length; i++) {
				var opt = roles[i];
				var el = document.createElement("option");
				el.textContent = opt.name;
				el.value = opt.id;
				selectRoles.appendChild(el);
			}
	});
}

function fillEmps(selectedRole) {

	var selectedEmp = document.getElementById("selectedEmp");
	$('#selectedEmp').empty()

	$.ajax({
			url : document.getElementById("ActionsUrlHidden").value+ 'getdepartmentuserslist&roleName=' + selectedRole , 
			type : "POST",
			data : null,
			dataType : 'json'
		}).then(function(emps) {

		var el = document.createElement("option");
		el.textContent = resources_All;
		el.value = 0;
		selectedEmp.appendChild(el);

		for (var i = 0; i < emps.length; i++) {
			var opt = emps[i];
			var el = document.createElement("option");
			el.textContent = opt.text;
			el.value = opt.id;
			selectedEmp.appendChild(el);
		}
	});
}

function CompareDates() {
	var fromDateCompare = null;
	if ($('#FromDueDateInput').val() != '') {
		var gregorianDate = null;
		var fromDate = null;
		try {
			gregorianDate = convertDatess(calendarType, 'gregorian', $("#FromDueDateInput").val().split("/")[2], $(
					"#FromDueDateInput").val().split("/")[1], $("#FromDueDateInput").val().split("/")[0])
			fromDateCompare = gregorianDate;
			fromDate = gregorianDate.split("/")[1] + '/'
					+ gregorianDate.split("/")[0] + '/'+ gregorianDate.split("/")[2];
		} catch (e) {
			Alert(resources_InvalidDateFormat);
			return false;
		}
	}
	if ($('#ToDueDateInput').val() != '') {
		var gregorianDate = null;
		var toDate = null;
		try {
			gregorianDate = convertDatess(calendarType, 'gregorian', $("#ToDueDateInput").val().split("/")[2],
					$("#ToDueDateInput").val().split("/")[1], $("#ToDueDateInput").val().split("/")[0])
			toDate = gregorianDate.split("/")[1] + '/'
					+ gregorianDate.split("/")[0] + '/'+ gregorianDate.split("/")[2];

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

var config_correspondence = {
	type : 'doughnut',
	data : {
		labels : label1,
		datasets : [ {
			data : data1,
			backgroundColor : colors,
			borderWidth : 1,
			borderColor : '#777',
		} ]
	},
	  options: {
		    responsive: true,
		    legend: {
		      display: false
		    },
		    cutoutPercentage: 80,
		    title: {
		      display: true,
		      text: resources_EnjazCorrespondenceTitle,
		      fontSize: 18
		    }
		  }
};

var config_closed_transfer = {
		type : 'doughnut',
		data : {
			labels : label1,
			datasets : [ {
				data : data2,
				backgroundColor : colors,
				borderWidth : 1,
				borderColor : '#777',
			} ]
		},
		  options: {
			    responsive: true,
			    legend: {
			      display: false
			    },
			    cutoutPercentage: 80,
			    title: {
			      display: true,
			      text: resources_EnjazTransfersTitle,
			      fontSize: 18
			    }
			  }
	};


var config3 = {
	type : 'doughnut',
	data : {
		labels : label1,
		datasets : [ {
			label : 'population',
			data : data1,
			backgroundColor : colors,
			borderWidth : 1,
			borderColor : '#777',
			hoverBorderWidth : 3,
			hoverBorderColor : '#000'
		} ]
	},
	options : {
		title : {
			display : true,
			text : eng_num_corr_all,
			fontSize : 18
		}
	},
	layout : {
		padding : {
			left : 0,
			right : 0,
			bottom : 0,
			top : 0
		}
	},
	tooltips : {
		enabled : true
	},
	responsive : true,
	maintainAspectRatio : false
};

var config_depts_done = {
	type : 'bar',
	data : {
		labels : yearlyNames,
		datasets : [ {
			label : eng_depts,

			borderColor : window.chartColors.red,
			fill : false,
			data : yearlyClosedPercent,
			backgroundColor : colorsBar,
		} ]
	},
	options : {
		responsive : true,
		title : {
			display : true,
			text : eng_pers_depts,
			fontSize : 18
		},
		scales : {
			xAxes : [ {
				display : true,
			} ],
			yAxes : [ {
				display : false,
			} ]
		}
	}
};

var config_transfer_done_yearly = {
	type : 'horizontalBar',
	data : {
		labels : yearlyNames,
		datasets : [ {
			label : eng_corr_done_year,
			borderColor : window.chartColors.red,
			fill : false,
			data : yearlyClosedList,
			backgroundColor : colorsBar,
		} ]
	},
	options : {
		responsive : true,
		title : {
			display : true,
			text : eng_corr_done_year,
			fontSize : 18
		},
		scales : {
			xAxes : [ {
				display : true,
			} ],
			yAxes : [ {
				display : true,

			} ]
		}
	}
};

var config_transfer_done_yearly2 = {
		type : 'horizontalBar',
		data : {
			labels : yearlyNames,
			datasets : [ {
				label : eng_trans_close_year,
				borderColor : window.chartColors.red,
				fill : false,
				data : yearlyClosedList2,
				backgroundColor : colorsBar,
			} ]
		},
		options : {
			responsive : true,
			title : {
				display : true,
				text : eng_trans_close_year,
				fontSize : 18
			},
			scales : {
				xAxes : [ {
					display : true,
				} ],
				yAxes : [ {
					display : true,

				} ]
			}
		}
	};

var config_transfers = {
	type : 'line',
	data : {
		labels : monthlyNames,
		datasets : [ {
			label : eng_done_corres,
	        backgroundColor: window.chartColors.red,
	        borderColor: window.chartColors.red,
			fill : false,
			data : monthlyClosedList,
			backgroundColor : [ '#0B7474', '#CCC0C0' ],
		}, {
			label : eng_correspondences,
			backgroundColor : window.chartColors.blue,
			borderColor : window.chartColors.blue,
			fill : false,
			data : monthlyTotalList,
		} ]
	},
	options : {
		responsive : true,
		scales : {
			xAxes : [ {
				display : true,
			} ],
			yAxes : [ {
				display : true,

			} ]
		}
	}
};


var config_transfers2 = {
		type : 'line',
		data : {
			labels : monthlyNames,
			datasets : [ {
				label : eng_closed_transfers,
		        backgroundColor: window.chartColors.red,
		        borderColor: window.chartColors.red,
				fill : false,
				data : monthlyClosedList2,
				backgroundColor : [ '#0B7474', '#CCC0C0' ],
			}, {
				label : eng_transfers,
		        backgroundColor: window.chartColors.green,
		        borderColor: window.chartColors.green,
				fill : false,
				data : monthlyTotalList2,
			} ]
		},
		options : {
			responsive : true,
			scales : {
				xAxes : [ {
					display : true,
				} ],
				yAxes : [ {
					display : true,

				} ]
			}
		}
	};