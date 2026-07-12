//var color = ["#6E8B3D","#104EAB","#8B1A1A","#00FF00","#ffbf00","#00bfff","#bf00ff","#8000ff","#ffff00","#00ffff","#996633","#ff66ff"];
var color = ["#007D3F","#FAA43A","#DECF3F","#A6A6A6","#7fcc99","#006699","#00ced1","#8000ff","#ffff00","#00ffff","#996633","#ff66ff"];
function drawDoughnutChart(ctx, legend1, data) {
    var listData = [];
    	for(var i =0;i<data.length; i++){
        if (data.label != 0) {
            var obj = {};
            obj.color = color[i];
            obj.value = data[i].value;
            obj.label = data[i].label;
            obj.labelColor = 'white';
            obj.labelFontSize = '16';
            
            listData.push(obj);
        }
        

    };
    debugger;
    if (listData[listData.length - 1].value != undefined) {
        var chart = new Chart(ctx).Doughnut(listData, {
            animationSteps: 100,
           tooltipTemplate: "<%= numeral(circumference / 6.283).format('(0[.][00]%)') %>",
            /*tooltipTemplate: "<%= value %>",*/
//            onAnimationComplete: function () {
//                this.showTooltip(this.segments, true);
//            },

//            tooltipEvents: [],

            showTooltips: true
        });//, options);
        legend(legend1, listData, chart);
        
    }
    else {
    	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = Chart.defaults.global.scaleFontColor;
        ctx.fillText("No data Available", 50, 10);
    }
}

function drawBarChart(ctx,legend, labels, datas) {
	
    var data = {
        labels: labels,
        datasets: [
            {
                label: "Correspondences By emp",
                backgroundColor: "rgb(79,129,189)",
                borderColor: "rgba(220,220,220,0.8)",
                hoverBackgroundColor: "rgba(220,220,220,0.75)",
                hoverBorderColor: "rgba(220,220,220,1)",
                data: datas
            }
        ]
    };
    
    if (datas[datas.length-1]!= undefined) {
    var myBarChart1 = new Chart(ctx).Bar(data, {
    	animationSteps: 100,
    	scaleStartValue: 0,
        tooltipTemplate: "<%= value %>",
        onAnimationComplete: function () {
        	this.showTooltip(this.datasets[0].bars);
        },
        tooltipEvents: [],
        showTooltips: true,
        scaleBeginAtZero : true,
    });
    
    legendBar(legend, data.labels, myBarChart1);
    
    var length = myBarChart1.datasets[0].bars.length;
    
    for(var i = 0; i<length ; i++)
    	{
    	myBarChart1.datasets[0].bars[i].fillColor = color[i]; //bar 1
    	}
    }
    else {
    	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = Chart.defaults.global.scaleFontColor;
        ctx.fillText("No data Available", 50, 10);
    }
}

function drawBarChartDoubleqq(ctx, labels, datas ,val) { 
	
 
	Chart.defaults.global.defaultFontFamily = "Lato";
	Chart.defaults.global.defaultFontSize = 18;

	var densityData = {
	  label: 'Density of Planet (kg/m3)',
	  data: [5427, 5243, 5514, 3933, 1326, 687, 1271, 1638],
	  backgroundColor: 'rgba(0, 99, 132, 0.6)',
	  borderWidth: 0,
	  yAxisID: "y-axis-density"
	};

	var gravityData = {
	  label: 'Gravity of Planet (m/s2)',
	  data: [3.7, 8.9, 9.8, 3.7, 23.1, 9.0, 8.7, 11.0],
	  backgroundColor: 'rgba(99, 132, 0, 0.6)',
	  borderWidth: 0,
	  yAxisID: "y-axis-gravity"
	};

	var planetData = {
	  labels: ["Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune"],
	  datasets: [densityData, gravityData]
	};

	var chartOptions = {
	  scales: {
	    xAxes: [{
	      barPercentage: 1,
	      categoryPercentage: 0.6
	    }],
	    yAxes: [{
	      id: "y-axis-density"
	    }, {
	      id: "y-axis-gravity"
	    }]
	  }
	};

	var barChart = new Chart(ctx, {
	  type: 'bar',
	  data: planetData,
	  options: chartOptions
	});
	
}

 

function drawBarChartDouble(ctx, labels, closed ,inbox) { 
	
 
	Chart.defaults.global.defaultFontFamily = "Lato";
	Chart.defaults.global.defaultFontSize = 18;

	var closedData = {
	  label: resources_DocumentClosed,
	  data:  closed,
	  backgroundColor: 'rgba(0, 99, 132, 0.6)',
	  borderWidth: 0,
 	};

	var inboxData = {
	  label: resources_DocumentPending,
	  data: inbox,
	  backgroundColor: 'rgba(99, 132, 0, 0.6)',
	  borderWidth: 0,
 	};

	var planetData = {
	  labels:labels,
	  datasets: [closedData, inboxData]
	};

	var chartOptions = {
	  scales: {
	     
	    yAxes: [{
	      id: "y-axis-closed"
	    }, {
	      id: "y-axis-inbox"
	    }]
	  }
	};

	var barChart = new Chart(ctx, {
	  type: 'bar',
	  data: planetData,
	  options: chartOptions
	});
	
}

function DrawPieChartByAvg(ctx, data) {
	
    var listData = [];
	for(var i =0;i<data.length; i++){
    if (data.label != 0) {
        var obj = {};
        obj.color = color[i];
        obj.value = data[i].value;
        obj.label = data[i].label;
        obj.labelColor = 'white';
        obj.labelFontSize = '16';
        
        listData.push(obj);
    }
    

};
if (listData[listData.length - 1].value != undefined) {
    var chart = new Chart(ctx).Doughnut(listData, {
        animationSteps: 100,
        percentageInnerCutout: 70,
       //tooltipTemplate: "<%= numeral(circumference / 6.283).format('(0[.][00]%)') %>",
        /*tooltipTemplate: "<%= value %>",*/
        onAnimationComplete: function () {
        	var canvasWidthvar = ctx.canvas.width;
            var canvasHeight = ctx.canvas.height;
            var constant = 114;
            var fontsize = (canvasHeight / constant).toFixed(2);
            ctx.font = fontsize + "em Verdana";
            ctx.textBaseline = "middle";
            var total = 0;
            $.each(listData, function () {
                total += parseInt(this.value, 10);
            });
            var tpercentage = total;//((listData[0].value / total) * 100).toFixed(2) + "%";
            var textWidth = ctx.measureText(tpercentage).width;

            var txtPosx = Math.round((canvasWidthvar - textWidth) / 2);
            ctx.fillText(tpercentage, txtPosx, canvasHeight / 2);
        },

        tooltipEvents: [],

    });//, options);
    
}
else {
	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillStyle = Chart.defaults.global.scaleFontColor;
    ctx.fillText("No data Available", 50, 10);
}

  /*  var ctx = document.getElementById("UcAvgTaskCompletionDuration").getContext("2d");
    var listData = [];
    var obj = {};
    obj.color = "#000000".replace(/0/g, function () { return (~~(Math.random() * 16)).toString(16); });
    obj.value = avgTaskCompletion;
    listData.push(obj);
    var chart = new Chart(ctx).Doughnut(listData, {
        animationSteps: 100,
        percentageInnerCutout: 70,
        onAnimationComplete: function () {

            //var canvasWidthvar = $('#UcAvgTaskCompletionDuration').width();
            //var canvasHeight = $('#UcAvgTaskCompletionDuration').height();
            var constant = 114;
            var fontsize = (canvasHeight / constant).toFixed(2);
            ctx.font = fontsize + "em Verdana";
            ctx.textBaseline = "middle";
            var total = 0;
            $.each(listData, function () {
                total += parseInt(this.value, 10);
            });
            var tpercentage = total;//((listData[0].value / total) * 100).toFixed(2) + "%";
            var textWidth = ctx.measureText(tpercentage).width;

            //var txtPosx = Math.round((canvasWidthvar - textWidth) / 2);
            //ctx.fillText(tpercentage, txtPosx, canvasHeight / 2);
        },
        tooltipEvents: []
        //tooltipTemplate: "<%= value %>",
    });*/
}
    
//    myBarChart = new Chart(ctx, {
//        type: 'bar',
//        data: data,
//        responsive: true,
//        maintainAspectRatio: false,
//        isFixedWidth: true,
//        barWidth: 40
//    });
//
//    for (var i = 0; i < myBarChart1.datasets.length; i++) {
//
//    	myBarChart1.datasets[i].backgroundColor = "#" + ((1 << 24) * Math.random() | 0).toString(16); //bar i
//    	myBarChart1.datasets[i].hoverBackgroundColor = "rgba(220,220,220,0.75)";
//        myBarChart1.update();
//
//    }

//    GetMainParentWindow(window).hideLoading();


 /* document.getElementById("myChart").onclick=

		    function (evt) {
		        var activePoints = myChart.getSegmentsAtEvent(evt);
		        var activeLabel = activePoints[0].label;

		        if (activeLabel == "Red") {
		            while (myChart.segments.length > 0) {
		                myChart.removeData()
		            }
		            for (i = 0; i < data2.length; i++) {
		                myChart.addData(data2[i])
		            }
		        }

		    }; */