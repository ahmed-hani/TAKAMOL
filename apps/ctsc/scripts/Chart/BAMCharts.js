$(document).ready(function () {
	
	//By Structure
	var ctx = document.getElementById("PieChartTemplate1").getContext("2d");
	var legend = document.getElementById("legend");
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStructure&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category') 
    }).then(function (data) {
        HideMask();
        drawDoughnutChart(ctx,legend, data);
    }).fail(function () {
        HideMask();
    });
	//UcAvgMailCompletionDuration
	var ctx0 = document.getElementById("UcAvgMailCompletionDuration").getContext("2d");
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStructure&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category') 
    }).then(function (data) {
        HideMask();
        DrawPieChartByAvg(ctx0, data);
    }).fail(function () {
        HideMask();
    });
	//UcAvgTaskCompletionDuration
	var ctx1 = document.getElementById("UcAvgTaskCompletionDuration").getContext("2d");
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStructure&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category') 
    }).then(function (data) {
        HideMask();
        DrawPieChartByAvg(ctx1, data);
    }).fail(function () {
        HideMask();
    });
	//By Status
	var ctx2 = document.getElementById("BarChartTemplate1").getContext("2d");
	var legend2 = document.getElementById("legend2");
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStatus&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category')+'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')
	}).then(function (data) {
		HideMask();
		Store = data;
        for (var i = 0; i < data.length; i++) {
        	labels[i] = data[i].label
            datas[i] = data[i].value;
        }
		drawBarChart(ctx2, legend2, labels, datas);
	}).fail(function () {
		HideMask();
	});
	
});


