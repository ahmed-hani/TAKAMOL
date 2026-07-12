$(document).ready(function () {

	var ctx = document.getElementById("BarChartOverdueByStructure").getContext("2d");
	var legend = document.getElementById("legend");
	var ctx2 = document.getElementById("BarChartOverdueByContact").getContext("2d");
	var legend2 = document.getElementById("legend2");
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'getcorrespondencebyoverduevip&token=' + document.getElementById('TokenHidden').value+'&Department='+GetQueryString('Department')+'&User='+GetQueryString('User')+'&Year='+GetQueryString('Year')+'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')+'&Category='+GetQueryString('Category') 
	}).then(function (data) {
		HideMask();
		drawDoughnutChart(ctx,legend, data);
		
        for (var i = 0; i < data.length; i++) {
        	labels[i] = data[i].label
            datas[i] = data[i].value;
        }
        
		drawBarChart(ctx2, legend2, labels, datas);
	}).fail(function () {
		HideMask();
	});
	
});


