
$(function() {
    $.ajax({
        type : 'GET',
        contentType : 'application/json',
        url : 'rest/stats/' + $("body").attr("csConfId"),
        dataType : "json",
        success : function(conf, textStatus, jqXHR) {
            $(conf.queries).each(createDiv);
        },
        error : function(jqXHR, textStatus, errorThrown) {
            // alert('hihi error: ' + textStatus);
        }
    })
})

function createDiv(index) {
    var div = $("<div id=\"chart" + index + "\"/>").addClass("chart").css(
            "margin-top", "20px").css("margin-left", "20px").css("width",
            "800px").css("height", "300px").data("params", this);

    $('body').append(div);
    post(div);
}

function post(obj) {
    var params = $(obj).data("params");
    $.ajax({
        type : 'POST',
        contentType : 'application/json',
        url : 'rest/stats',
        dataType : "json",
        data : $.toJSON(params),

        success : function(jso) {
            var ticks = [];
            var series = [];
            var data = [];

            $(jso.table.cols).each(function(i, c) {
                ticks.push(c.label);
            });

            var rows = $(jso.table.rows).each(function(i, r) {
                series.push({
                    label : r.id
                });

                if (!$.isArray(r.values)) {
                    r.values = [ r.values ]
                }
                var values = [];
                $(r.values).each(function() {
                    values.push(parseFloat(this))
                })

                data.push(values)
            });

            var plot = drawbarCharts($(obj).attr("id"), params, series, data,
                    ticks);
            $(plot).data("params", params);

            $(obj).find(".jqplot-xaxis-tick").each(function(i) {
                var col = jso.table.cols;
                if ($.isArray(jso.table.cols)) {
                    col = jso.table.cols[i];
                }
                $(this).data("value", col.id)
            }).data("plot", plot).css({
                cursor : "pointer",
                zIndex : "1"
            })

            // var plot = $(this).data("plot");
            .click(function() {
                var params = $(plot).data("params");

                var interval = params.interval;
                var duration = interval.duration;

                if (duration == 1 || duration == 2) {

                    // init from and to
                    interval.from = interval.to = 0;

                    var filters = params.filters;
                    if (!filters) {
                        filters = [];
                        params.filters = filters;
                    }

                    var duration = interval.duration;
                    if (duration == 1) {
                        interval.duration = 2;
                        filters.push({
                            field : {
                                "name" : interval.fieldname,
                                "duration" : 1
                            },
                            operator : "EQ",
                            value : $(this).data("value")
                        })
                    } else if (duration == 2) {
                        interval.duration = 4;
                        filters.push({
                            field : {
                                "name" : interval.fieldname,
                                "duration" : 2
                            },
                            operator : "EQ",
                            value : $(this).data("value")
                        })
                    }

                    plot.destroy();
                    post(obj);
                }
            });

            $(obj).find(".jqplot-xaxis-label").data("plot", plot).css({
                cursor : "pointer",
                zIndex : "1"
            }).click(function() {
                var plot = $(this).data("plot");
                alert(plot);
            })

        },
        dataType : "json"
    });
}

function drawbarCharts(id, params, series, data, ticks) {
    var xlabel = "";
    var filters = jQuery.parseJSON(params.filters);
    $(filters).each(function(i, filter) {
        xlabel += " " + filter.value;
    })

    var plot1 = $.jqplot(id, data, {
        // The "seriesDefaults" option is an options object that will
        // be applied to all series in the chart.
        title : params.title,

        animate : !$.jqplot.use_excanvas,

        seriesDefaults : {
            renderer : $.jqplot.BarRenderer,
            rendererOptions : {
                fillToZero : true
            }
        },

        series : series,
        // Custom labels for the series are specified with the "label"
        // option on the series option. Here a series option object
        // is specified for each series.

        // Show the legend and put it outside the grid, but inside the
        // plot container, shrinking the grid to accomodate the legend.
        // A value of "outside" would not shrink the grid and allow
        // the legend to overflow the container.
        legend : {
            show : true,
            placement : 'outsideGrid'
        },
        axes : {
            // Use a category axis on the x axis and use our custom ticks.
            xaxis : {
                label : xlabel,
                renderer : $.jqplot.CategoryAxisRenderer,
                ticks : ticks
            },
            yaxis : {
                label : '${tr.Number}',
                labelRenderer : $.jqplot.CanvasAxisLabelRenderer
            }

        },
        highlighter : {
            show : true,
            sizeAdjust : 7.5
        },
        cursor : {
            show : false
        }
    });

    return plot1;

}
