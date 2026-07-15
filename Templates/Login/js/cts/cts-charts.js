$(document).ready(function() {

  // $(this.canvas).css({width: this.pixelWidth, height: this.pixelHeight});
  // let sp_w =  $("#sparkline1").width();
  // sparklineCharts
  var sparklineCharts = function(){
    $("#sparkline1").sparkline([34, 43, 43, 35, 44, 32, 44, 52], {
      type: 'line',
      width: '100%',
      height: '70',
      lineColor: '#1ab394',
      fillColor: "#ecfffb"
    });

    $("#sparkline2").sparkline([24, 43, 43, 55, 44, 62, 44, 72], {
      type: 'line',
      width: '100%',
      height: '70',
      lineColor: '#1872ac',
      fillColor: "#f0f9ff"
    });

    $("#sparkline3").sparkline([74, 43, 23, 55, 54, 32, 24, 12], {
      type: 'line',
      width: '100%',
      height: '70',
      lineColor: '#ed5565',
      fillColor: "#ffe8ea"
    });

    $("#sparkline4").sparkline([24, 43, 33, 55, 64, 72, 44, 22], {
      type: 'line',
      width: '100%',
      height: '70',
      lineColor: '#F8AC59',
      fillColor: "#ffefdd"
    });
  };

  var sparkResize;

  $(window).resize(function(e) {
    clearTimeout(sparkResize);
    sparkResize = setTimeout(sparklineCharts, 100);
  });

  sparklineCharts();
  // END sparklineCharts

  // START gauge
  c3.generate({
    bindto: '#gauge',
    data:{
      columns: [
        ['data', 74.4]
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
        ['data', 34.2]
      ],
      type: 'gauge'
    },
    color:{
      pattern: ['#F8AC59', '#a6ddff']

    }
  });

  c3.generate({
    bindto: '#lineChart',
    data:{
      columns: [
        ['data1', 30, 200, 100, 400, 150, 250],
        ['data2', 50, 20, 10, 40, 15, 25]
      ],
      colors:{
        data1: '#1ab394',
        data2: '#F8AC59'
      }
    }
  });

  c3.generate({
    bindto: '#slineChart',
    data:{
      columns: [
        ['data1', 30, 200, 100, 400, 150, 250],
        ['data2', 130, 100, 140, 200, 150, 50]
      ],
      colors:{
        data1: '#41aef1',
        data2: '#999'
      },
      type: 'spline'
    }
  });

  var chart = c3.generate({
    bindto: '#barChart',
    // labels: ["January", "February", "March", "April", "May", "June", "July", "Aug", "Sep", "Oct", "Nov", "Des"],
    data: {
      columns: [
        ['data1', 30, 200, 100, 400, 150, 250, 40, 66, 240, 90, 54, 280]
      ],
      colors:{
        data1: '#1ab394',
        data2: '#f8c691'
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
        categories:["Jan", "Feb", "Mar", "Apr","May","Jun","Jul","Aug","Sepr","Oct","Nov","Des"],
        tick: {
          rotate: 30,
        }
      }
    }
  });
  setTimeout(function () {
    chart.load({
      columns: [
        ['data2', 130, 100, 140, 200, 150, 50, 30, 46, 180, 190, 154, 210]
      ]
    });
  }, 1000);
  // END gauge



});