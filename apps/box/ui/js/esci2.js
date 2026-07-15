window.$ajaxCtr = 0;

function setResHeight() {
	var mainHeight = $("#main").height();
	var resTop = $("#results").position().top;
	if (mainHeight != null && resTop != null) {
		var h = (mainHeight - resTop) + "px";
		$("#results").css({height: h});
	}
}

function setFacetsHeight() {
    /*
	var h = $("#left").height() - $("#range-facets").position().top - 30;
	$("#range-facets").css("height", h + "px");
	*/
}

function setRowNbr(event) {
	if (event.type == "keypress" && event.keyCode == 13 || event.type == "change") {
		var r = $("#esci-rows").val();
		if (!isNaN(r)) {
			localStorage["esci.search.rows"] = r;
			$query.query("setRows", null, r);
		}
	}
}

$(document).ready(function() {

	function setBackGround() {
		if (bgColor != "transparent") {
			var colparts = bgColor.split(/[,\(\)]/);
			if (colparts.length > 3) {
				var rgba = "rgba(" + colparts[1] + "," + colparts[2] + "," + colparts[3] + ", 1.0)";
				$("#left,#main,#footer").css({"background-color": rgba});
			} else {
				$("#left,#main,#footer").css({"background-color": $("#search-div").css("background-color"), opacity: 1});
			}
		}
	}
	
	var loc = window.location.href;
	if (!es.core) {
		$.get(ES_CONTEXT + "/rest/esci/first-index", function(resp) {
			if (resp == "_none_") {
				alert(UNAVAILABLE_INDEX);
			} else {
			    var p = loc.indexOf("?name=");
			    if (p > -1) {
			        loc = loc.substr(0, p);
			    }
				window.location = loc + "?name=/" + resp;
			}
		});
	}
	
	$.get(ES_CONTEXT + "/rest/tools/viewmap", function(resp) {
		eval(resp);
	});
	
	$("#go-home").button({icons: {primary: "ui-icon-home"}}).click(function() {
		window.location='#';
		location.reload();
	});

	$("#btn-facets").button().click(function() {

        $("#home-filters").fadeIn();
        $("#main").hide();
        $("#paging").hide();
        $("#filters").fadeIn();
        $(".headerTools").hide();
		$("#left").addClass("facets");
		$("#left").fadeIn();
		$("#left").css('float' , 'left');
	});
	$("#btn-all").button().click(function() {
	    $("#paging").fadeIn();
        $("#home-filters").hide();
        $("#main").fadeIn();
        $("#filters").fadeIn();
        $(".headerTools").fadeIn();
		$("#left").css('float' , 'right');
		$("#left").removeClass("facets");
	});
	$("#btn-results").button().click(function() {
        $("#home-filters").fadeOut();
	    $("#main").fadeIn();
	    $("#filters").fadeIn();
	    $(".headerTools").fadeIn();
		$("#main").css({width : '72%', left: '26%'});
		$("#left").css({left : '0', width : '25%'});
		$("#left").animate({left: '-27%'});
		$("#left").removeClass("facets");
		$("#main").animate({width : '98%', left: '0'}, 'slow');
	});
	
	$("#view-type").change(function(event) {
		localStorage["esci.search.view-type"] = $("#view-type").val(); 
		if ($("#view-type").val() == "tiles") {
			$("#results").addClass("tiles");
		} else {
			$("#results").removeClass("tiles");
		}
	});
	
	var doAfterSearch = function (event, result) {
		if (result.historic.length == 0) {
			$('#start-menu').fadeOut('slow', function() {});
			search_div_is_moved = true;
		}
	};

	window.$docQuery = $("#docQry").query({
		rw : {
			filters : "none",
			results : "none",
			resultsHeader : "none",
			facets : "none",
			relatedSearches : "none",
			modes : "none",
			pages : "none",
			queryHistory : "none",
			trends : "none",
			pivot : "none"
		},
		useHistory: false
	});
	

	// handle the nbr of rows / page
	var rows = localStorage["esci.search.rows"];
	if (rows) {
		$("#esci-rows").val(rows);
	}
	
	
	window.$query = $("#q").query({rows: rows,
		search : function(event, result) {
			doAfterSearch(event, result);
			$(this).query("doSearch", event, result);
		},
		getTrends : function(event, result) {
			doAfterSearch(event, result);
			$(this).query("doGetTrends", event, result);
		},
		onAddFilter : function(event, filter) {
			$("#btn-all").click();
			setFacetsHeight();
		},
		onRemoveFilter : function(event, filter) {
			$("#btn-all").click();
			setFacetsHeight();
		}
	});
	

	$("#modes").modes();
	$("#modes").modes("setWidget", "query", window.$query);
	
	$("#actions").actions();
	$("#actions").actions("setWidget", "query", window.$query);
	
	$("#sort").sort();
	$("#sort").sort("setWidget", "query", window.$query);
	
	var esAccess = window.ES_ACCESS || null;
	if (esAccess == "${esAccess}") esAccess = null; 
	var viewName = window.VIEW_NAME || null;
	if (viewName == "${ViewName}") viewName = null; 
	window.$results = $("#results").results({docQuery: window.$docQuery, esAccess: esAccess, viewName: viewName});
	$("#results").results("setWidget", "query", window.$query);
	$("#docRes").document({mainQuery: window.$query, esAccess: esAccess, viewName: viewName, rw: {query: window.$docQuery, results: window.$results}});
	
	$("#trends").trends();
	$("#trends").trends("setWidget", "query", window.$query);
	
	$("#pivot").pivot();
	$("#pivot").pivot("setWidget", "query", window.$query);
	
	var timeIds = [];
	var rangeIds = [];
	$(es.staticFilters).each(function(index, obj) {
		if (obj.type == "time") {
			timeIds.push(obj.id);
		} else {
			rangeIds.push(obj.id);
		}
	});
	
	if (timeIds.length > 0) {
	    $("#timeline").staticFilters({filters : es.staticFilters, ids: timeIds});
		$("#timeline").staticFilters("setWidget", "query", window.$query);
	}
	if (rangeIds.length > 0) {
		$("#rangeFilters").staticFilters({filters : es.staticFilters, ids: rangeIds});
		$("#rangeFilters").staticFilters("setWidget", "query", window.$query);
	}

	$("#relatedSearches").relatedSearches({rw: {query: window.$query}});
	
	
	$("#resultsHeader").resultsHeader();

	$("#facets").facets();
	$("#facets").facets("setWidget", "query", window.$query);
	
	$("#filters").filters();
	$("#filters").filters("setWidget", "query", window.$query);

	$("#paging").pages();
	$("#paging").pages("setWidget", "query", window.$query);

	$("#search-icon").click(function() {
		$query.query("search", null, null, true);
		hideLayers();
	    $("#layout").fadeIn();
	});
	$("#accordion").accordion();
	
	$(window).resize(setResHeight);
	esLoadTranslations();
	
	// handle the theme setting and switching
	$("#themeSelector").change(function(event) {
		$("#theme").attr("href", "../themes/" + $(event.target).val() + "/jquery.ui.theme.css");
		localStorage["esci.search.theme"] = $(event.target).val();
		setTimeout(setBackGround, 500);
	});
	
	var theme = localStorage["esci.search.theme"];
	if (theme) {
		$("#themeSelector").val(theme);
		$("#themeSelector").change();
	}
	
	var viewType = localStorage["esci.search.view-type"];
	if (viewType) {
		$("#view-type").val(viewType);
		$("#view-type").change();
	}
	
	$("#esci-rows").keypress(setRowNbr);
	$("#esci-rows").change(setRowNbr);
	
	// load the selection from localStorage
	var sel = localStorage["esci.selection"];
	if (sel) {
		es.selArray = sel.split(",");
	} else {
	    es.selArray = [];
    }
	
	
	// for comptability with IE 
	if ($.browser.msie) {
		$("html").addClass("msie");
	}
	
	if (!Modernizr.svg) {
		$(function() {
		       var zIndexNumber = 1000;
		       // Put your target element(s) in the selector below!
		       $("div").each(function() {
		               $(this).css('zIndex', zIndexNumber);
		               zIndexNumber -= 10;
		       });
		});
	}
	
	// define the "loading.." message handling
	$("#waiting-win").ajaxStart(function() {
		$(this).show();
	});
	$("#waiting-win").ajaxStop(function() {
		$(this).hide();
	});
	
	// handle ajaxError
	$(document).ajaxError(function(event, xhr, settings, exception) {
		var div = $("<div style='display: none;' />");
		var msg = JSON.parse(xhr.responseText || "{}");
		var html = "<div>" + xhr.statusText + ". Exception : " + exception + "</div>";
		if (ES_SEC_MSG != "true") {
	        if (msg && msg.error && msg.error.msg) {
	            html += "<div>" + msg.error.msg + "</div>";
	        } else {
	            html += "<div>" + xhr.responseText + "</div>";
	        }
		}
		div.html(html);
		$("body").append(div);
		$(div).dialog({width: 700}).dialog("open");
	});
	
	if (es.staticFilters && es.staticFilters.length > 0) {
	    var sf = es.staticFilters[0];
	    var lastCrit = sf.criterias[sf.criterias.length - 1];
	    var filter = {
	        criteria: lastCrit.criteria,
	        field: sf.field,
	        id: sf.id,
	        label: sf.label,
	        type: "static",
	        visibleValue: lastCrit.label
	    };
	    $("#q").query("addFilter", null, filter, true);
	}
	$("#q").query("search", null, "*:*", true, "list");

    $("#btn-facets").click();
});

function esLoadTranslations() {
	if (!es.core) return;
	var coreName = es .core.replace(/\//g, "");
	$.get(ES_CONTEXT + "/rest/esci/" + coreName + "/trans", function(data) {
		function trans(obj) {
			for (key in obj) {
				if (typeof obj[key] == "function" || key == "graph") continue;
				if (typeof obj[key] == "object") {
					trans(obj[key]); 
				} else {
					if (key == "label" || key == "title") {
						var lbl = obj[key]; 
						var val = data[lbl];
						obj[key] = val ? val : lbl;
					}
				} 
			}
		}
		trans(es);
		$(".tr-label").each(function() {
			var lbl = $(this).html();
			var val = data[lbl];
			$(this).html(val || lbl);
		});
	}, "json");
}

$(window).unload(function() {
	if (es.selArray && es.selArray.length > 0) {
		localStorage["esci.selection"] = es.selArray;
	} else {
		delete localStorage["esci.selection"];
	}
});