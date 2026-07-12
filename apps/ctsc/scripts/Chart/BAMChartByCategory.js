$(document).ready(function () {
	
	//By Structure
//	var ctx = document.getElementById("myChart1").getContext("2d");
	var ctx = document.getElementById("PieChartTemplate1").getContext("2d");
	var legend1 = document.getElementById("legend");
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getcorrespondencebystructurevip&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category') +'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')+'&Department='+GetQueryString('Department')+'&User='+GetQueryString('User')
    }).then(function (data) {
        HideMask();

        drawDoughnutChart(ctx,legend1, data);
        
    }).fail(function () {
        HideMask();
    });
	
	//By Status
/*	var ctx2 = document.getElementById("myChart2").getContext("2d");
	var legend2 = document.getElementById("legend1");
	var ctx3 = document.getElementById("myChart3").getContext("2d");
	var legend3 = document.getElementById("legend2");
*/
		var ctx2 = document.getElementById("PieChartTemplate2").getContext("2d");
	var legend2 = document.getElementById("legend1");
	var ctx3 = document.getElementById("BarChartTemplate1").getContext("2d");
	var legend3 = document.getElementById("legend2");
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'getcorrespondencebystatusbammenuvip&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category')+'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')+'&Department='+GetQueryString('Department')+'&User='+GetQueryString('User')
	}).then(function (data) {
		HideMask();
		drawDoughnutChart(ctx2,legend2, data);
		
		for (var i = 0; i < data.length; i++) {
        	labels[i] = data[i].label
            datas[i] = data[i].value;
        }
		
		drawBarChart(ctx3, legend3, labels, datas);
	}).fail(function () {
		HideMask();
	});
	
});


