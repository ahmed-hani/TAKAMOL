var zoomIndex = 100;
var width = '';
var height = '';

function zoomIn()
{
	if (zoomIndex < 140)
	{
		zoomIndex += 10;
		if (width == '') width = $('#infovis-canvaswidget').parent().width();
		if (height == '') height = $('#infovis-canvaswidget').parent().height() - 42;
		$('#infovis-canvaswidget').animate(
		{
			'zoom': zoomIndex + "%"
		}, 400);
		$('#infovis-canvaswidget').parent().width(width);
		$('#infovis-canvaswidget').parent().height(height + "px");
	}
}

function zoomOut()
{
	if (zoomIndex > 80)
	{
		zoomIndex -= 10;
		if (width == '') width = $('#infovis-canvaswidget').parent().width();
		if (height == '') height = $('#infovis-canvaswidget').parent().height();
		$('#infovis-canvaswidget').animate(
		{
			'zoom': zoomIndex + "%"
		}, 400);
		$('#infovis-canvaswidget').parent().width(width);
		$('#infovis-canvaswidget').parent().height(height);
	}
}

$(document).ready(function() {
	var data = {
		routeId: getQuerystring("routeUniqueId", ""),
		"s_cmd": "getTrackingHistory"
	};
	CallWebMethod(j2eServerConnector, data, function (data)
	{
		beforeInit(data);
	}, function (response)
	{
		 alertMessage(resources_Warning, response.responseText, resources_Ok);

//		alert(data.d);
	});
	jQuery(window).bind('resize', function ()
	{
		expandCanvas();
	});
	var extraArea = document.getElementById("tb_Actions").clientHeight - ((32 + 1) * 4);
	$("#dropdown i").each(function ()
	{
		$(this).css("margin-top", (extraArea / 10) + "px");
		$(this).css("margin-bottom", (extraArea / 10) + "px");
	});
});
