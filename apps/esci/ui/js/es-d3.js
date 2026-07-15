// compatibility with IE8
if (Modernizr.svg) {
	d3.selection.prototype.on = function(type, listener, capture) {
		  if (arguments.length < 3) capture = false;

		  // parse the type specifier
		  var name = "__on" + type, i = type.indexOf(".");
		  if (i > 0) type = type.substring(0, i);

		  // if called with only one argument, return the current listener
		  if (arguments.length < 2) return (i = this.node()[name]) && i._;

		  // remove the old event listener, and add the new event listener
		  return this.each(function(d, i) {
		    var node = this;
		    if (node[name]) {
		    	if (node.detachEvent) {
		    		node.detachEvent(type, node[name]);
		    	} else {
		        	node.removeEventListener(type, node[name], capture);
		    	}
		    }
		    if (listener) {
		    	if (node.attachEvent) {
		    		node.attachEvent(type, node[name] = l);
		    	} else {
		        	node.addEventListener(type, node[name] = l, capture);
		    	}
		    }

		    // wrapped event listener that preserves i
		    function l(e) {
		      var o = d3.event; // Events can be reentrant (e.g., focus).
		      d3.event = e;
		      try {
		        listener.call(node, node.__data__, i);
		      } finally {
		        d3.event = o;
		      }
		    }

		    // stash the unwrapped listener for retrieval
		    l._ = listener;
		  });
		};
}


///////////////////////////////////////////////////

var eschart = {};

if (window.ES_COLORS) {
    eschart.color = function(index) {
        if (isNaN(index)) {
            index = index.length;
        }
        var i = index % 9;
        return ES_COLORS[i];
    };
} else {
    eschart.color = d3.scale.category10();
}

eschart.setColors = function(items) {
    function compareBySize(a,b) {
        if (a.item) {
            return a.item.count > b.item.count ? -1 : 1;
        } else {
            return a.count > b.count ? -1 : 1;
        }
    }
    function compareByOrigIndex(a,b) {
        return a.origIndex < b.origIndex ? -1 : 1;
    }
    
    for (var i = 0; i < items.length; i++) {
        items[i].origIndex = i;
    }
    items.sort(compareBySize);
    for (var i = 0; i < items.length; i++) {
        if (!items[i].color) {
            items[i].color = eschart.color(i);
        }
    }
    items.sort(compareByOrigIndex);
    return items;
};

eschart.showToolTip = function() {
	var target = d3.event.currentTarget;
	var title = d3.select(target).attr("_title");
	if (title) {
		if (title.substr(0,1) == "@") {
			var fields = title.substr(1).split(",");
			var rows = [];
			fields.forEach(function(field) {
				var value = target.__data__[field];
				if (value) {
					rows.push("<tr><td>" + field + "</td><td>" + value + "</td></tr>");
				}
			});
			if (rows.length > 0) {
				title = "<table border=1>" + rows.join("") + "</table>";
			}
		}
		if (!eschart.tooltipDiv) {
			eschart.tooltipDiv = d3.select("body").append("div").attr("class", "d3-tooltip");
		}
		eschart.tooltipDiv.html(title);
		eschart.tooltipDiv.style({
			left: (d3.event.pageX) + "px",
			top: (d3.event.pageY + 20) + "px",
			display: "block"
		});
	}
	if (target && target.classList && target.classList.contains("cell")) {
	    // doNothing
	} else {
	    d3.select(target).attr("filter", "url(#dropshadow)");
	}
//	d3.select(target).attr("filter", "url(#dropshadow)");
};

eschart.hideToolTip = function() {
	if (eschart.tooltipDiv) {
		eschart.tooltipDiv.style({display: "none"});
	}
	var target = d3.event.currentTarget;
	d3.select(target).attr("filter", null);
};

/*
 * TreeMap
 */
eschart.createTreeMap = function(elt, w, h, options) {
	function cell() {
		this
			.style("left", function(d) { return d.x + "px"; })
			.style("top", function(d) { return d.y + "px"; })
			.style("width", function(d) { return (d.dx <= 0 ? 0 : d.dx - 1) + "px"; })
			.style("height", function(d) { return (d.dy <= 0 ? 0 : d.dy - 1) + "px"; });
	}              	
	
    var data = options.data;
    if (data.children) {
        data.children = eschart.setColors(data.children);
    }

    var treemap = d3.layout.treemap().size([w, h]).sticky(true).value(function(d) { return d.size; });
    var div = d3.select(elt)
    		.append("div")
    		.attr("class", "treeMap")
			.style("position", "relative")
			.style("margin", "5px")
			.style("width", w + "px")
			.style("height", h + "px");

	div.data([data]).selectAll("div")
	    .data(treemap.nodes)
	    .enter().append("div")
	    .attr("class", function(d) { return d.children ? "d3-cell-par" : "d3-cell";} )
	    .attr("title", function(d) { return d.children ? null : d.text || d.size;})
	    .style("background", function(d) {
	        return d.children ? d.color || eschart.color(d.name) : d.color; 
	     })
	    .call(cell)
	    .text(function(d) { return d.children ? d.text || d.name || d.size : d.text || d.size; });
};

/*
 * Zoomable TreeMap
 */
eschart.createZoomableTreeMap = function(elt, w, h, options) {
    var chartWidth = w;
    var chartHeight = h;
    var xscale = d3.scale.linear().range([0, chartWidth]);
    var yscale = d3.scale.linear().range([0, chartHeight]);
    var headerHeight = 20;
    var headerColor = "#555555";
    var transitionDuration = 500;
    var root;
    var node;
    var data = options.data;

    var treemap = d3.layout.treemap().round(false).size([w, h]).sticky(true).value(function(d) { return d.size; });
    
    var chart = d3.select(elt)
        .append("svg:svg")
        .attr("width", w)
        .attr("height", h)
        .append("svg:g");
    
    node = root = data;
    var nodes = treemap.nodes(root);

    var children = nodes.filter(function(d) {return !d.children;});
    var parents = nodes.filter(function(d) {return d.children;});

    // create parent cells
    var parentCells = chart.selectAll("g.cell.parent")
        .data(parents, function(d) {return "p-" + d.name;});
    var parentEnterTransition = parentCells.enter()
        .append("g")
        .attr("class", "cell parent clip")
        .on("click", function(d) {
            eschart.hideToolTip(); 
            if (d3.event.ctrlKey || d3.event.metaKey) 
                zoom(d);
        })
//        .append("svg")
//        .attr("class", "clip")
        .attr("width", function(d) {return Math.max(0.01, d.dx);})
        .attr("height", headerHeight)
	    .attr("_title", function(d) { return ((d.label || d.name) + " : " + d.value);})
	    .on("mousemove", eschart.showToolTip)
	    .on("mousedown", eschart.hideToolTip)
	    .on("mouseout", eschart.hideToolTip);
    parentEnterTransition.append("rect")
        .attr("width", function(d) {return Math.max(0.01, d.dx);})
        .attr("height", headerHeight)
        .style("fill", headerColor);
    parentEnterTransition.append('text')
        .attr("class", "label")
        .attr("transform", "translate(3, 13)")
        .attr("width", function(d) {return Math.max(0.01, d.dx);})
        .attr("height", headerHeight)
        .text(function(d) {return d.name;});
    // update transition
    var parentUpdateTransition = parentCells.transition().duration(transitionDuration);
    parentUpdateTransition.select(".cell")
        .attr("transform", function(d) {return "translate(" + d.dx + "," + d.y + ")";});
    parentUpdateTransition.select("rect")
        .attr("width", function(d) {return Math.max(0.01, d.dx);})
        .attr("height", headerHeight)
        .style("fill", headerColor);
    parentUpdateTransition.select(".label")
        .attr("transform", "translate(3, 13)")
        .attr("width", function(d) {return Math.max(0.01, d.dx);})
        .attr("height", headerHeight)
        .text(function(d) {return d.name;});
    // remove transition
    parentCells.exit()
        .remove();

    // create children cells
    var childrenCells = chart.selectAll("g.cell.child")
        .data(children, function(d) {return "c-" + d.parent.name + "-" + d.name;});
    // enter transition
    var childEnterTransition = childrenCells.enter()
        .append("g")
        .attr("class", "cell child clip")
        .on("click", function(d) {
            eschart.hideToolTip(); 
            if (d3.event.ctrlKey || d3.event.metaKey) 
                zoom(node === d.parent ? root : d.parent);
            })
	    .attr("_title", function(d) { return (d.label + " : " + d.size);})
	    .on("mousemove", eschart.showToolTip)
	    .on("mousedown", eschart.hideToolTip)
	    .on("mouseout", eschart.hideToolTip);
//        .append("svg")
//        .attr("class", "clip");
    childEnterTransition.append("rect")
        .classed("background", true)
        .style("fill", function(d) {return eschart.color(d.parent.name);});
    childEnterTransition.append('text')
        .attr("class", "label")
//        .attr('x', function(d) {return d.dx / 2;})
//        .attr('y', function(d) {return d.dy / 2;})
//        .attr("dy", ".35em")
//        .attr("text-anchor", "middle")
        .style("display", "none")
        .text(function(d) {return d.name;});
    // update transition
    var childUpdateTransition = childrenCells.transition().duration(transitionDuration);
    childUpdateTransition.select(".cell")
        .attr("transform", function(d) {return "translate(" + d.x + "," + d.y + ")";});
    childUpdateTransition.select("rect")
        .attr("width", function(d) {return Math.max(0.01, d.dx);})
        .attr("height", function(d) {return d.dy;})
        .style("fill", function(d) {return eschart.color(d.parent.name);});
    childUpdateTransition.select(".label")
//        .attr('x', function(d) {return d.dx / 2;})
//        .attr('y', function(d) {return d.dy / 2;})
        .attr("dy", ".35em")
        .attr("text-anchor", "middle")
        .style("display", "none")
        .text(function(d) {return d.name;});

    // exit transition
    childrenCells.exit().remove();

    zoom(node);


    function size(d) {
        return d.size;
    }


    //and another one
    function textHeight(d) {
        var ky = chartHeight / d.dy;
        yscale.domain([d.y, d.y + d.dy]);
        return (ky * d.dy) / headerHeight;
    }

    function getRGBComponents(color) {
        var r = color.substring(1, 3);
        var g = color.substring(3, 5);
        var b = color.substring(5, 7);
        return {
            R: parseInt(r, 16),
            G: parseInt(g, 16),
            B: parseInt(b, 16)
        };
    }


    function idealTextColor(bgColor) {
        var nThreshold = 105;
        var components = getRGBComponents(bgColor);
        var bgDelta = (components.R * 0.299) + (components.G * 0.587) + (components.B * 0.114);
        return ((255 - bgDelta) < nThreshold) ? "#000000" : "#ffffff";
    }

    function getCalcName(name, w) {
    	var calcName;
    	var nbr = Math.round(w / 7);
    	if (name.length > nbr) {
    		calcName = name.substr(0, nbr - 3) + "...";
    	} else {
    		calcName = name;
    	}
    	return calcName;
    }

    function zoom(d) {
        treemap
            .padding([headerHeight / (chartHeight / d.dy), 0, 0, 0])
            .nodes(d);

        // moving the next two lines above treemap layout messes up padding of zoom result
        var kx = chartWidth / d.dx;
        var ky = chartHeight / d.dy;
        var level = d;

        xscale.domain([d.x, d.x + d.dx]);
        yscale.domain([d.y, d.y + d.dy]);

        if (node != level) {
            chart.selectAll(".cell.child .label")
                .style("display", "none");
        }

        var zoomTransition = chart.selectAll("g.cell").transition().duration(transitionDuration)
            .attr("transform", function(d) {
                return "translate(" + xscale(d.x) + "," + yscale(d.y) + ")";
            })
            .each("start", function() {
                d3.select(this).select("label")
                    .style("display", "none");
            })
            .each("end", function(d, i) {
                if (!i && (level !== root)) {
                    chart.selectAll(".cell.child")
                        .filter(function(d) {return d.parent === node;}) // only get the children for selected group
                        .select(".label")
                        .style("display", "block")
                        .style("fill", function(d) {return idealTextColor(eschart.color(d.parent.name));});
                }
            });

        zoomTransition.select(".clip")
            .attr("width", function(d) {return Math.max(0.01, (kx * d.dx));})
            .attr("height", function(d) {return d.children ? headerHeight : Math.max(0.01, (ky * d.dy));});

        zoomTransition.select(".label")
            .attr("width", function(d) {return Math.max(0.01, (kx * d.dx));})
            .attr ("height", function(d) {return d.children ? headerHeight : Math.max(0.01, (ky * d.dy));})
            .text(function(d) {return getCalcName(d.label || d.name, Math.max(0.01, (kx * d.dx)));});

        zoomTransition.select(".child .label")
            .attr("x", "3")
            .attr("y", "13");
//            .attr("x", function(d) {return kx * d.dx / 2;})
//            .attr("y", function(d) {return ky * d.dy / 2;});

        zoomTransition.select("rect")
            .attr("width", function(d) {return Math.max(0.01, (kx * d.dx));})
            .attr("height", function(d) {return d.children ? headerHeight : Math.max(0.01, (ky * d.dy));})
            .style("fill", function(d) {return d.children ? headerColor : eschart.color(d.parent.name);});

        node = d;

        if (d3.event) {
            d3.event.stopImmediatePropagation();
            d3.event.stopPropagation();
            d3.event.cancelBubble = true;
        }
    }
	
};


/*
 * Calendar
 */
eschart.createCalendar = function(elt, fromYear, toYear, options) {
	var o = options || {};
	var m = o.margins || [19, 20, 20, 19]; // top right bottom left margin
    var w = o.width || 960 - m[1] - m[3]; // width
    var h = o.height || 136 - m[0] - m[2]; // height
    var z = o.cellSize || 17; // cell size

	function monthPath(t0) {
		  var t1 = new Date(t0.getFullYear(), t0.getMonth() + 1, 0),
		      d0 = +day(t0), w0 = +week(t0),
		      d1 = +day(t1), w1 = +week(t1);
		  var pathData = "M" + (w0 + 1) * z + "," + d0 * z
			  + " H" + w0 * z + " V" + 7 * z
			  + " H" + w1 * z + " V" + (d1 + 1) * z
			  + " H" + (w1 + 1) * z + " V" + 0
			  + " H" + (w0 + 1) * z + " Z";
		  return pathData; 
	}
	
	function showToolTip(event, day) {
		es.calToolTip = es.calToolTip || $("<div />").css({"z-index": 1000, "background-color": "#222222", position: "absolute"}).appendTo("body"); 
	}
    
    var day = d3.time.format("%w");
    var week = d3.time.format("%U");
    var format = d3.time.format("%Y-%m-%d");

    var graphDiv = $("<div />").appendTo(elt).get(0);
    var svg = d3.select(graphDiv).selectAll("svg")
	    .data(d3.range(fromYear, toYear + 1))
	    .enter().append("svg")
	    .attr("width", w + m[1] + m[3])
	    .attr("height", h + m[0] + m[2])
	    .attr("class", "year")
	    .append("g")
	    .attr("transform", "translate(" + (m[3] + (w - z * 53) / 2) + "," + (m[0] + (h - z * 7) / 2) + ")");

    svg.append("text")
	    .attr("transform", "translate(-6," + z * 3.5 + ")rotate(-90)")
	    .attr("text-anchor", "middle")
	    .text(String);

	svg.selectAll("rect.day")
	    .data(function(d) { return d3.time.days(new Date(d, 0, 1), new Date(d + 1, 0, 1)); })
	    .enter().append("rect")
	    .attr("class", "day")
	    .attr("width", z)
	    .attr("height", z)
	    .attr("id", function(d) { return d.toISOString().substr(0, 10);})
	    .attr("x", function(d) { return week(d) * z; })
	    .attr("y", function(d) { return day(d) * z; });

	svg.selectAll("path.month")
	    .data(function(d) { 
	    	return d3.time.months(new Date(d, 0, 1), new Date(d + 1, 0, 1)); 
	    })
	    .enter().append("path")
	    .attr("class", "month")
	    .attr("d", monthPath);

	if (o.data) {
		var items = o.data.items;
		for (var i = 0; i < items.length; i++) {
			var item = items[i];
			var date = item.value.substr(0, 10);
			$("#" + date).css({fill: "#00ae8d", opacity: item.opacity})
						 .attr("_title", date + " : " + item.count);
		}
	}
};

/*
 * Line Chart
 */
eschart.createLineChart = function(elt, w, h, options) {
	var o = options || {};
	if (o.rows.length == 0) return;
	var m = o.margins || {top: 20, right: 20, bottom: 20, left: 40}; // top right bottom left margin
	var rows = o.rows;
	var rowNbr = o.rowNbr || 10;
	var colNbr = (o.cols ? o.cols.length : null) || rows[0].values.length || 12;
	var labelsPos = o.labelsPos || -20;
	var labelsFontSize = o.labelsFontSize || "1.1em";
	var strokeWidth = o.strokeWidth || 3;
	
	var maxVal = 0;
	var cols = options.cols || new Array(colNbr);
	var lines = [];
	var svg = null;
	var g = null;
	var fx, fy;
	
	function getLine(interpolation) {
	    return d3.svg.line().x(function(d,i) {
	        return fx(i);
	    }).y(function(d) {
	        return fy(d);
	    }).interpolate(interpolation)
	      .tension(0.9);
	}
	
	function fade(opacity) {
		return function(group, i) {
			g.selectAll("g.item").filter(function(d) {
				return d3.event.target.parentElement != this;
			})
			.transition().style("opacity", opacity);
		};
	}
	
	var prepData = function() {
		for (var i = 0; i < rows.length; i++) {
			var cols = rows[i].values;
			maxVal = Math.max(maxVal, d3.max(cols));
		}
	};
	
	var prepChart = function() {
		// draw the abscissa and ordinate lines
	    svg = d3.select(elt).append("svg")
//	    	.attr("filter", "url(#dropshadow)")
		    .attr("width", w + m.left + m.right)
		    .attr("height", h + m.top + m.bottom)
		    .attr("class", "lineChart");

	    // draw the title
		if (o.title) {
			var titleGroup = svg.append("g");
			titleGroup.append("text")
				.attr("x", m.left + h / 2)
				.attr("y", 10)
				.style("font-size", "1.5em")
				.text(o.title);
		}

	    g = svg.append("g").attr("transform", "translate(" + m.left + "," + m.top + ")");
	    var p = [];
	    p.push("0,0");  				//p.push(m.left + "," + m.top);
	    p.push("0," + h); 				//p.push(m.left + "," + (m.top + h));
	    p.push(w + "," + h);			//p.push((m.left + w) + "," + (m.top + h));
	    g.append("polyline").attr("points", p.join(" ")).style("fill", "none").style("stroke", "#111");

	    // draw the horizontal lines
		var coef = Math.pow(10, String(Math.ceil(maxVal)).length - 1);
		var maxLine = Math.ceil(maxVal / coef) * coef;
	    fy =  d3.scale.linear().domain([0,maxLine]).range([h,0]);
		var horzPart = maxLine / rowNbr;
		for (var i = 0; i <= rowNbr; i++) {
			var val = i * horzPart;
			var y = fy(val);
			lines[i] = y;
			g.append("line")
				.attr("x1", 0)
				.attr("y1", y)
				.attr("x2", w)
				.attr("y2", y)
				.style("stroke", "#ccc")
				.style("stroke-width", "0.5");
			svg.append("text")
				.attr("x", m.left - 5)
				.attr("y", y + m.top)
				.attr("text-anchor", "end")
				.text(Math.round(val * 100) / 100);
		}
		
		//draw the vertical lines
	    fx =  d3.scale.linear().domain([0,colNbr]).range([0,w]);
		vr = w / colNbr;
		for (var i = 0; i <= colNbr; i++) {
			var x = fx(i);
			g.append("line")
				.attr("x1", x)
				.attr("y1", h)
				.attr("x2", x)
				.attr("y2", 0)
				.style("stroke", "#ccc")
				.style("stroke-width", "0.5");
			if (cols[i] && cols[i].title) {
				svg.append("text")
				.attr("x", x + m.left)
				.attr("y", m.top + h + 15)
				.attr("text-anchor", "middle")
				.text(cols[i].title);
			}
		}
	};
	
	// draw the chart according to the row values
	var drawChart = function() {
		var topLabelsPos = h / 2 - 50;
		for (var i = 0; i < rows.length; i++) {
			var row = rows[i];
			var clr = eschart.color(row.title);
			var d = getLine("monotone")(row.values);
			var group = g.append("g")
			    .attr("class", "item")
		        .on("mouseover", fade(.1))
		        .on("mouseout", fade(1));
			group.append("path")
			    .attr("d", d)
		        .style("fill", "none")
		        .style("stroke-width", strokeWidth)
		        .style("stroke", clr);
			if (o.showLabels) {
				var y = topLabelsPos + (i * 20);
				group.append("text")
					.attr("x", labelsPos)
					.attr("y", y)
					.style("font-size", labelsFontSize)
					.style("stroke", clr)
					.text(row.title);
			}
		}
	};
	
	prepData();
	prepChart();
	drawChart();
};

/*
 * Bar Chart
 */
eschart.createBarChart = function(elt, w, h, options) {
	var charLen = 0;
	for (var i = 0; i < options.data.length; i++) {
		var item = options.data[i];
		charLen += item.label.length;
		item.index = i+1; 
	}
	
	options.data = eschart.setColors(options.data);
	
	var margin = {top: 20, right: 20, bottom: 30, left: 40};

	var x = d3.scale.ordinal().rangeRoundBands([0, w], .1);
	var y = d3.scale.linear().range([h, 0]);

	var xAxis = d3.svg.axis().scale(x).orient("bottom");
	var yAxis = d3.svg.axis().scale(y).orient("left").ticks(10, "");

	var svg = d3.select(elt).append("svg")
    	.attr("width", w + margin.left + margin.right)
    	.attr("height", h + margin.top + margin.bottom)
    	.append("g")
    	.attr("transform", "translate(" + margin.left + "," + margin.top + ")");

	if (charLen < 30) {
		x.domain(options.data.map(function(d) { return d.label; }));
	} else {
		x.domain(options.data.map(function(d) { return String.fromCharCode(96 + d.index); }));
	}
	y.domain([0, d3.max(options.data, function(d) { return d.count; })]);
	
	svg.append("g")
    	.attr("class", "x axis")
        .attr("transform", "translate(0," + h + ")")
        .call(xAxis);

	svg.append("g")
      	.attr("class", "y axis")
      	.call(yAxis)
      	.append("text")
      	.attr("transform", "rotate(-90)")
      	.attr("y", 6)
      	.attr("dy", ".71em")
      	.style("text-anchor", "end");

	svg.selectAll(".bar")
		.data(options.data)
		.enter()
		.append("rect")
		.attr("class", "bar")
	    .attr("x", function(d) { return charLen < 30 ? x(d.label) : x(String.fromCharCode(96 + d.index)); })
	    .attr("width", x.rangeBand())
	    .attr("y", function(d) { return y(d.count); })
	    .attr("height", function(d) { return h - y(d.count); })
	    .attr("_title", function(d) { return (d.label + " : " + d.count);})
	    .style("fill", function(d) { return d.color || eschart.color(d.label);})
	    .on("mousemove", eschart.showToolTip)
	    .on("mousedown", eschart.hideToolTip)
	    .on("mouseout", eschart.hideToolTip);
};


/*
 * Pie Chart
 */
eschart.createPieChart = function(elt, w, h, options) {
	var radius = Math.min(w, h) / 2;
	var margin = {top: 20, right: 20, bottom: 30, left: 40};

	for (var i = 0; i < options.data.length; i++) {
		var item = options.data[i];
		item.index = i+1; 
	}

	options.data = eschart.setColors(options.data);
	
	var arc = d3.svg.arc()
    	.outerRadius(radius - 10)
    	.innerRadius(0);
	var pie = d3.layout.pie()
    	.sort(null)
    	.value(function(d) { return d.count; });
	
	var width = w + margin.left + margin.right;
	var height = h + margin.top + margin.bottom;
	
	var svg = d3.select(elt).append("svg")
		.attr("width", w + margin.left + margin.right)
		.attr("height", h + margin.top + margin.bottom)
		.append("g")
		.attr("transform", "translate(" + width / 1.5 + "," + height / 2 + ")");
	
	var group = svg.selectAll(".arc")
      	.data(pie(options.data))
      	.enter()
      	.append("g")
      	.attr("class", "arc");
	group.append("path")
    	.attr("d", arc)
    	.attr("_title", function(d) { return (d.data.label + " : " + d.data.count);})
    	.style("fill", function(d) {
    	    return d.data.color || eschart.color(d.data.label);
    	 })
	    .on("mousemove", eschart.showToolTip)
	    .on("mousedown", eschart.hideToolTip)
	    .on("mouseout", eschart.hideToolTip);
	group.append("text")
		.attr("fill", function(d) {return eschart.color(d.data.label);})
		.text(function(d) {return d.data.label + " : " + d.data.count;})
		.attr("x", - (width / 1.5))
		.attr("y", function(d) {return (d.data.index * 15) - 120;});
	
};

/*
 * Force Directed Chart
 */
eschart.createForceDirectedChart = function(elt, w, h, options) {

    var selects = false;
    
    /*
	var svg = d3.select(elt).append("svg")
		.attr("width", w)
		.attr("height", h)
		.attr("pointer-events", "all");
	*/
    
	var svg = d3.select(elt).append("svg")
        .attr({
          "width": "100%",
          "height": "100%"
        })
        .attr("viewBox", "0 0 " + w + " " + h )
        .attr("preserveAspectRatio", "xMidYMid meet")
        .attr("pointer-events", "all")
        .call(d3.behavior.zoom().on("zoom", redraw));	
	

	svg.on("click", function() {
	    if (d3.event.target.nodeName == "svg" && selects) {
	        svg.selectAll(".link").style("opacity", "1");
	        svg.selectAll(".node").style("opacity", "1");
	        selects = false;
	    }
	});

	
    function redraw() {
        svg.attr("transform",
            "translate(" + d3.event.translate + ")");
//            + " scale(" + d3.event.scale + ")");
    }
	
	
	var gElt = svg.append("g");
	/*
	gElt.append('svg:rect')
        .attr('width', w)
        .attr('height', h)
        .attr('fill', 'white');
	*/
	
	var force = d3.layout.force()
		.gravity(.05)
		.linkDistance(h / 8)
		.linkStrength(0.1)
//		.distance(100)
		.charge(-200)
		.size([w, h]);

	force.nodes(options.nodes).links(options.links).start();
	
	var links = gElt.selectAll(".link").data(options.links)
		.enter().append("line")
		.attr("class", "link")
		.attr("x1", function(d) { return d.source.x; })
		.attr("y1", function(d) { return d.source.y; })
		.attr("x2", function(d) { return d.target.x; })
		.attr("y2", function(d) { return d.target.y; })
		.attr("stroke-width", function(d) { return d.value; })
		.attr("_title", function(d) { return d.title;})
		.attr("_id1", function(d) { return escape(d.source.id); })
		.attr("_id2", function(d) { return escape(d.target.id); })
	    .on("mousemove", eschart.showToolTip)
	    .on("mousedown", eschart.hideToolTip)
	    .on("mouseout", eschart.hideToolTip);

	var nodes =  gElt.selectAll(".node").data(options.nodes)
		.enter().append("circle")
		.attr("class", "node")
		.attr("_type", function(d) { return d.type; })
		.attr("_title", function(d) { return options.titleFields || d.title;})
		.attr("_id", function(d) { return escape(d.id);})
	    .on("mousemove", eschart.showToolTip)
	    .on("mousedown", function(d) {
	    	eschart.hideToolTip;
	    	d.timeStamp = d3.event.timeStamp;
	    })
	    .on("mouseout", eschart.hideToolTip)
	    .on("click", function(d) {
            selects = true;
            svg.selectAll(".link").style("opacity", "0.3");
            svg.selectAll(".node").style("opacity", "0.3");

            svg.selectAll(".link[_id1='" + escape(d.id) + "'],.link[_id2='" + escape(d.id) + "']")
                .style("opacity", "1")
                .each(function(d, i) {
                    svg.selectAll(".node[_id='" + escape(d.source.id) + "']").style("opacity", "1");
                    svg.selectAll(".node[_id='" + escape(d.target.id) + "']").style("opacity", "1");
                });
	    })
	    .on("dblclick", function(d) {
                var filter = {
                    field : d.field,
                    label : es.fields[d.field].label,
                    realValue : d.title,
                    visibleValue : d.title,
                    gap : ""
                };
                $($query).query('addFilter', null, filter);
	    })
		.call(force.drag);
	/*
		.on("mouseup", function(d) {
			if ((d3.event.timeStamp - d.timeStamp) > 100) return;
			if (d3.event.ctrlKey) {
			    selects = true;
				svg.selectAll(".link").style("opacity", "0.3");
				svg.selectAll(".node").style("opacity", "0.3");
	
				svg.selectAll(".link[_id1='" + escape(d.id) + "'],.link[_id2='" + escape(d.id) + "']")
	    			.style("opacity", "1")
	    			.each(function(d, i) {
	    				svg.selectAll(".node[_id='" + escape(d.source.id) + "']").style("opacity", "1");
	    				svg.selectAll(".node[_id='" + escape(d.target.id) + "']").style("opacity", "1");
	    			});
			}
	    	else {
		    	var filter = {
					field : d.field,
					label : es.fields[d.field].label,
					realValue : d.title,
					visibleValue : d.title,
					gap : ""
		    	};
		    	$($query).query('addFilter', null, filter);
	    	}
	});
	*/
    nodes.attr("cx", function(d) { return d.x; })
	    .attr("cy", function(d) { return d.y; })
	    .attr("r", function(d) { return d.size; });

	
	force.on("tick", function() {
		links.attr("x1", function(d) { return d.source.x; })
	        .attr("y1", function(d) { return d.source.y; })
	        .attr("x2", function(d) { return d.target.x; })
	        .attr("y2", function(d) { return d.target.y; });
		nodes.attr("cx", function(d) { return d.x; })
	    	.attr("cy", function(d) { return d.y; });
	});
	
};

eschart.motionChart = function(elt, selectCount, mcData) {
    if (!es) {
        es = {};
    }  
    if (typeof(es.$t) != "function") {
        es.$t = function(key) {return key;};
    }
    var MESSAGE_SCALE_LINEAR = es.$t("Linear");
    var MESSAGE_SCALE_LOG = es.$t("Logarithmic");
    var MESSAGE_SCALE_X = es.$t("Scale X");
    var MESSAGE_SCALE_Y = es.$t("Scale Y");
    
    // prepare scale type select element
    /**
     * @param type      must be xScale or yScale
     * @param label     the label text
     */
    function prepScaleTypeElt(type, label) {
        var scaleElt = $("<span style='margin-right: 20px'>");
        scaleElt.append("<label>" + label + "</label>");
        var sel = $("<select _type='" + type + "' />").on("change", function() {
            eschart.motionChart[$(this).attr("_type")] = $(this).val();
            d3.select(elt).selectAll("*").remove();
            eschart.motionChart(elt, selectCount, mcData);
        });
        sel.append("<option value='linear'>" + MESSAGE_SCALE_LINEAR + "</option>");
        sel.append("<option value='log'>" + MESSAGE_SCALE_LOG + "</option>");
        sel.val(eschart.motionChart[type]);
        scaleElt.append(sel);
        return scaleElt;
    }
    
    // Various accessors that specify the four dimensions of data to visualize.
	function x(d) { return (d.xaxis != '0' || eschart.motionChart.xScale == 'linear') ? d.xaxis : 1; }
	function y(d) { return (d.yaxis != '0' || eschart.motionChart.yScale == 'linear') ? d.yaxis : 1; }
	function radius(d) { return d.radius; }
	
	if(elt.childElementCount != 0)
		return;
	
	var dateStr = mcData.dates[selectCount];
	
	// Chart dimensions.
	var margin = {top: 20, right: 60, bottom: 20, left: 60},
	width = 800 - margin.right,
	height = 350 - margin.top - margin.bottom;
	
	// Various scales. These domains make assumptions of data, naturally.
	var xScale = d3.scale.linear().domain([mcData.xmin, mcData.xmax]).range([0, width]);
	var yScale = d3.scale.linear().domain([mcData.ymin, mcData.ymax]).range([height, 0]);
	
	if(eschart.motionChart.xScale == 'log') {
		xScale = d3.scale.log().range([0, width]).domain([1, mcData.xmax]);
	}
	if(eschart.motionChart.yScale == 'log') {
		yScale = d3.scale.log().range([height, 0]).domain([1, mcData.ymax]);
	}
	
	var radiusScale = d3.scale.sqrt().domain([0, mcData.radiusmax]).range([0, 20]);
	
	// The x & y axes.
	var xAxis = null, yAxis = null;
	if(eschart.motionChart.xScale == 'log') {
		xAxis = d3.svg.axis().orient("bottom").scale(xScale).ticks(1, d3.format(",d"));
	}
	else if(eschart.motionChart.xScale == 'linear') {
		xAxis = d3.svg.axis().orient("bottom").scale(xScale);
	}
	if(eschart.motionChart.yScale == 'log') {
		yAxis = d3.svg.axis().scale(yScale).orient("left").ticks(1, d3.format(",d"));
	}
	else if(eschart.motionChart.yScale == 'linear') {
		yAxis = d3.svg.axis().scale(yScale).orient("left");
	}
	
	// Create the SVG container and set the origin.
	var svg = d3.select(elt).append("svg")
		.attr("width", width + margin.left + margin.right)
		.attr("height", height + margin.top + margin.bottom)
		.append("g")
		.attr("transform", "translate(" + margin.left + "," + margin.top + ")");
	
	// Add the x-axis.
	svg.append("g")
		.attr("class", "x axis")
		.attr("transform", "translate(0," + height + ")")
		.call(xAxis);
	// Add the y-axis.
	svg.append("g")
		.attr("class", "y axis")
		.call(yAxis);
	// Add an x-axis label.
	svg.append("text")
		.attr("class", "x label")
		.attr("text-anchor", "end")
		.attr("x", width)
		.attr("y", height - 6)
		.text(mcData.xlabel);
	// Add a y-axis label.
	svg.append("text")
		.attr("class", "y label")
		.attr("text-anchor", "end")
		.attr("y", 6)
		.attr("dy", ".75em")
		.attr("transform", "rotate(-90)")
		.text(mcData.ylabel);
	// Add the year label; the value is set on transition.
	var label = svg.append("text")
		.attr("class", "year label")
		.attr("text-anchor", "end")
		.attr("y", height - 24)
		.attr("x", width)
		.text(dateStr);
	
	dots(dateStr);
	
	// Add the slider
	d3.select(elt).append("div")
	    .attr("class", "slider-td")
	    .append("div")
		.attr("id", "slider");
	
	$(function() {
		$( "#slider" ).slider({
			value: selectCount,
			min: 0,
			max: mcData.nbPeriods,
			step: 1,
			slide: function(event, ui) {
				selectCount = ui.value;
				var dateStr = mcData.dates[selectCount];
				label.text(dateStr);
				dots(dateStr);
			}
		});
	});

	var scale = $(elt).append("<div id='scale'/>");
	scale.append(prepScaleTypeElt("xScale", MESSAGE_SCALE_X));
    scale.append(prepScaleTypeElt("yScale", MESSAGE_SCALE_Y));
		
	function dots(dateStr) {
		
		//d3.select(elt).selectAll(".dots").remove();
		
	    var mainElt = d3.select(elt); 
		var dots = svg.append("g")
			.attr("class", "dots");
		
		radiusScale = d3.scale.sqrt().domain([0, mcData.radiusmax]).range([0, 20]);
		var items = mcData.data[dateStr];
		
		var circles = mainElt.selectAll("circle[name]")[0];
		circles.forEach(function(x) {
		    var name = x.getAttribute("name");
		    if (!items[unescape(name)]) {
		        var dot = mainElt.select("[name='" + name + "']");
		        dot.remove();
		    }
		});
		
		$.each(mcData.data[dateStr], function(key, value) {

		    var className = (mcData.selectedValues[key]) ? "dot-selected" : "dot";
			
			var dot = mainElt.select("[name='" + escape(key) + "']");
			if (!dot.empty()) {
			    dot.transition()
			    .call(position);
			} else {
	            dot = dots.append("circle")
                .attr("name", escape(key))
                .attr("class", className)
                .style("fill", eschart.color(key))
                .call(position)
                .sort(order)
                .on("mousemove", eschart.showToolTip)
                .on("mousedown", eschart.hideToolTip)
                .on("mouseout", eschart.hideToolTip)
                .on("click", function() {
                    if(d3.event.ctrlKey || d3.event.metaKey) {
                        if(mcData.selectedValues[key]) {
                            mcData.selectedValues[key] = false;
                            $(this).attr("class", "dot");
                        }
                        else {
                            mcData.selectedValues[key] = true;
                            $(this).attr("class", "dot-selected");
                        }
                        
                    }
                    else {
                        var filter = {
                            field : mcData.facet,
                            label : es.fields[mcData.facet].label,
                            realValue : key,
                            visibleValue : key,
                            gap : ""
                        };
                        $($query).query('addFilter', null, filter);
                        $($query).query("changeModeValue", {type: "list", title: "List"});
                        }
                });

            }
            
			dot.attr("_title", key + " <br />" + mcData.xlabel + " : " + value.xaxis 
                    + "<br /> " + mcData.ylabel + " : " + value.yaxis
                    + "<br /> Valeur : " + radius(value)
            );

            function position(dot) {
            	if (value) {
            		dot .attr("cx", xScale(x(value)))
            			.attr("cy", yScale(y(value)))
            			.attr("r", radiusScale(radius(value)));
            	}
            }
			
			function order(a, b) {
				return radius(b) - radius(a);
			}

		});
	}
};
eschart.motionChart.xScale = "linear";
eschart.motionChart.yScale = "linear";