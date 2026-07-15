$(document).ready(function() {
	var data = {
		RouteId : getQuerystring("routeId", ""),
		"s_cmd" : "getroutedata"
	};
	CallWebMethod(j2eServerConnector, data, function(data) {
		
		$("#FromLabel").text(data.d[0]["RouteFromName"]);
		$("#ToLabel").text(data.d[0]["RouteToName"]);
		$("#lblExpiryDate").text(data.d[0]["ExpieryDate"]);
		$("#sendDateText").text(data.d[0]["SendDate"]);
		$("#closeDateText").text(data.d[0]["CloseDate"]);
		$("#PurposeLabel").text(data.d[0]["PurposeDisplayName"]);
		$("#CommentLabel").html(data.d[0]["Comment"]);
	}, function(response) {
//		alert(response.d);
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

	});

});
