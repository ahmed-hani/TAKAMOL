
$(document).ready(function () {
 	var ctx2 = document.getElementById("BarChartOverdueByContact") ;
 	var closed = [];
	var inbox = [];
    var labels = [];
	$.ajax({
		url : document.getElementById("ActionsUrlHidden").value + 'getcorrespondencebyoveremdepvip&token=' + document.getElementById('TokenHidden').value + '&Department=' + GetQueryString('Department') + '&fromDate=' + GetQueryString('fromDate') + '&toDate=' + GetQueryString('toDate')
	}).then(function (data) {
		HideMask();
		debugger;
		debugger;
 		
		
        for (var i = 0; i < data.length; i++) {
        	labels[i] = data[i].name
        	closed[i] = data[i].Closed;
        	inbox[i] = data[i].inbox;
         }
        debugger;
  	  /*labels= ["Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune"]
    	closed= [5427, 5243, 5514, 3933, 1326, 687, 1271, 1638]
	  inbox= [547, 687, 5514, 1326, 5514, 687, 5427, 5427]*/

        drawBarChartDouble(ctx2, labels, closed,inbox);
		debugger;
	}).fail(function () {
		HideMask();
	});
	
});


