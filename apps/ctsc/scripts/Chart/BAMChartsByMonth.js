$(document).ready(function () {
	
	//Count By Month
	var ctx = document.getElementById("BarChartByStruct").getContext("2d");
	var legend = document.getElementById("legend");
	var ctx2 = document.getElementById("BarChartByContact").getContext("2d");
	var legend2 = document.getElementById("legend2");
	/*var ctx3 = document.getElementById("UcAvgTaskCompletionDuration").getContext("2d");
	var legend3 = document.getElementById("legend3");*/
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByMonth&token=' + document.getElementById('TokenHidden').value+'&Department='+GetQueryString('Department')+'&User='+GetQueryString('User')+'&Year='+GetQueryString('Year')+'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')+'&Category='+GetQueryString('Category') 
	}).then(function (data) {
		HideMask();
		drawDoughnutChart(ctx2,legend2, data);
        
		for (var i = 0; i < data.length; i++) {
        	labels[i] = data[i].label;
            datas[i] = data[i].value;
        }
        
		drawBarChart(ctx, legend, labels, datas);
		//drawBarChart(ctx2, legend2, labels, datas);
	}).fail(function () {
		HideMask();
	});
	
});


