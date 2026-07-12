var reportId = "";
var reports = [];
var purposeList = [];
var priorityList = [];
var privacyList = [];
$(document).ready(function() {	
	$('.ibox-content').addClass('sk-loading');
	$.when(
		getAllReports()
	).done(function(a1, a2, a3) {	  
		$('.ibox-content').removeClass('sk-loading');
	});
	
	$(document).on("click", ".report-card", function(e) {
		//clearForm();
		var index = $(this).index();
		fillForm(index);
	});
});

function getAllReports() {
	reports = [];
    return $.ajax({
        url: 'HomePageServlet?C=getAllReports&token=' + $("#TokenHidden").val(),
        cache: false
    }).then(function (data) {
		reports = data;
		$(".reports-grid .ibox-content .row").html("");
		for(var i=0; i< data.length; i++){
			$(".reports-grid .ibox-content .row").append(generateReport(data[i]));
		}
    }).fail(function (xhr) {
        alert(xhr);
    });
}
function generateReport(report){
	debugger;
	var icon = "fa fa-bar-chart-o";
	if(report.Image != undefined && report.Image != "" && report.Image != null){
		if(report.Image.indexOf(".png")==-1){
			icon = report.Image;
		}
	}
	var html = '<div class="col-lg-3 report-card">'
					+'<div class="widget navy-bg p-lg text-center">'
						+'<div class="">'
							+'<i class="'+icon+' fa-3x mb-3"></i>'
							+'<h4 class="font-bold">'+report.Text+'</h4>'
							// +'<h2 class="font-bold">'+report.Text+'</h2>'
						+'</div>'
					+'</div>'
				+'</div>';
	return html;
}
function fillForm(index){
	var report = reports[index];
	$(".reports-grid .collapse-link").click();
	$(".reports-detail .ibox-title h5").html(report.Text);
	$(".reports-detail .ibox-content").addClass('sk-loading');
//	$(".reports-detail .ibox-content .detail").html("");
	//$(".reports-detail").hide();
	$(".reports-detail").removeClass("d-none animated fadeInUp");
	// $(".reports-detail").show();
	// $(".reports-detail").addClass("animated fadeInUp");
	$.when(
		// $(".reports-detail .ibox-content .row").load(report.Function),
		// getAllReports()
		// $(".reports-detail .ibox-content .row").load("apps/ctsVIP/templates/DelegationForm.html"),
//		$(".reports-detail .ibox-content .detail").load("apps/ects/templates/ReportsForms/"+report.Name+".html")
			
			
			
	).done(function(a1, a2, a3) {	  
		$('.ibox-content').removeClass('sk-loading');
	});
	if(report.Function == undefined){
		$(".reports-detail .ibox-content .detail").load("ShowPage?Template=apps/ects/templates/ReportsForms/"+report.Name+".html&UseFM=yes")
	}else{
		$(".reports-detail .ibox-content .detail").html('<iframe class="iframe_internal" frameborder="0" id="iframe_report" src="" ></iframe>');
		$('#iframe_report').attr('src', report.Function);
	}
	//$('#iframe_report').attr('src', "ShowAdvancedSearchPage?Template=apps/ects/templates/ReportsForms/RecieptReport_Out.html&UseFM=yes&UseDF=yes&NodeId=30206&CSRFId=0215149999a3c3f13ced8d7b7ccd686e1a6ca0942cff43a6a4c5b17c2b079630");

}



function gregorianHijriConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);
	var delta = 0;

	var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("ummalqura").fromJD(JD);

	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function hijriGregorianConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);

	var JD = $.calendars.instance("ummalqura").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("gregorian").fromJD(JD);
	
	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function compareDate(startDate, endDate){
	var startDateInt = parseInt(startDate.replace(/-/g, ""));
	var endDateInt = parseInt(endDate.replace(/-/g, ""));
	if(startDateInt > endDateInt) {
		Swal.fire({
			title: new_corr_warning,
			text: del_warning_txt,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
		return false;
	}else{
		return true;
	}
}

function validateRequiredFields(fields){
	var valid = true;
	for(var i=0; i< fields.length; i++){
		var value = "";
		if($("#"+fields[i]).length > 0){
			if($("#"+fields[i]).val() != null){
				value = $("#"+fields[i]).val();
			}
			if(value == ""){
				valid = false;
				i = fields.length;
			}
		}
	}
	if(!valid){
		Swal.fire({
			title: new_corr_warning,
			text: resources_fill_required_fields,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
	}
	return valid;
}

function getPriorityList() {
	return $.ajax({
		url: 'CTSC?C=GetPriorties',
	}).then(function (result) {
		priorityList = [];
		for (var i = 0; i < result.length; i++) {
			var priority = result[i].TextAr;
			if (result[i].Value !== 29) {
				priorityList.push({ id: result[i].Value, text: priority });
			}
		}
	});
}

function getPrivacyList() {
	return $.ajax({
		url: 'CTSC?C=PrivacyList',
	}).then(function (result) {
		privacyList = [];
		privacyList.push({ id: 0, text: "" });
		for (var i = 0; i < result.length; i++) {
			var privacy = result[i].TextAr;
			
			if (result[i].Value !== 29) {
				privacyList.push({ id: result[i].Value, text: privacy });
			}
		}
	});
}

function getPurposeList() {
	return $.ajax({
		url: 'CTSC?C=GetPurposes',
	}).then(function (result) {
		purposeList = [];
		purposeList.push({ id: 0, text: "" });
		for (var i = 0; i < result.length; i++) {
			var purporse = result[i].TextAr;
			
			if (result[i].Value !== 29) {
				purposeList.push({ id: result[i].Value, text: purporse });
			}
		}
	});
}
