var esui = {};

function setResHeight() {
	if ($("#res2").is(":visible")) {
		$("#results").css({height: "28%"});
	} else {
		var mainHeight = $("#main").height();
		var resTop = $("#results").position().top;
		if (mainHeight != null && resTop != null) {
			var h = (mainHeight - resTop - 35) + "px";
			$("#results").css({height: h});
		}
	}
}

$(document).ready(function() {

	function setBackGround() {
		var bgColor = $("#search-div").css("background-color");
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
	
	$("#go-home").button({icons: {primary: "ui-icon-home"}}).click(function() {
		window.location='#';
		location.reload();
	});

	$("#btn-facets").button().click(function() {
		$("#main").hide(500);
		$("#left").addClass("facets");
		$("#left").show().animate({"width" : "98%"}, "slow");
	});
	$("#btn-all").button().click(function() {
		$("#res2, #res3, #res1-title").hide();
		$("#layout").animate({top: "80px"});
		$("#header").animate({"margin-top": "0"});
		$("#left").removeClass("facets").animate({"bottom": "24px"});
		$("#main").show().animate({"width" : "72%", left: "26%", "bottom": "24px"}, "slow");
		$("#results").animate({"height": "86%"});
		$("#left").show().animate({"width" : "25%"}, "slow");
		$("#modes").show();
		$("#footer").animate({"height": "22px"});
	});
	$("#btn-results").button().click(function() {
		$("#left").hide(500);
		$("#left").removeClass("facets");
		$("#main").show().animate({"width" : "98%", left: "0"}, "slow");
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
		/*
		if (result.historic.length == 0) {
			$('#start-menu').fadeOut('slow', function() {});
			$("#search-div").animate({"left" : "+=-35%"}, "slow");
			$("#search-div").animate({"top" : "+=-20%"}, "slow");
			$('#layout').fadeIn('slow', function() {
				$("#layout").animate({
					"top" : "80px"
				}, "slow", setResHeight);
			});
			$('#icn-navig').fadeIn('slow');
			search_div_is_moved = true;
		}
		*/
		
		setResHeight();
		
		var q2 = "";
		if ($("#res2").is(":visible")) {
			if (result && result.data && result.data.facet_counts && result.data.facet_counts.facet_fields.NE_PERSON) {
				var pers = result.data.facet_counts.facet_fields.NE_PERSON[0];
				esui.person = pers; 
				q2 = 'NE_PERSON:"' + pers + '"';
				$(".personName").html(pers);
				var filters = $("#q").query("getFilters"); 
				$("#q2").query("setFilters", filters); 
				$("#q2").query("search", null, q2, true, {type: "person/month", view: "chart"});
				$("#q3").query("setFilters", filters); 
				$("#q3").query("search", null, q2, true, "org/month");
			}
			$("#resultsHeader").hide();
		}
		
		
		
	};

	esui.$query = $("#q").query({
		onSearch : function(event, result) {
			doAfterSearch(event, result);
			esui.$query.query("doSearch", event, result);
		},
		getTrends : function(event, result) {
			doAfterSearch(event, result);
			esui.$query.query("doGetTrends", event, result);
		},
		onAddFilter : function(event, filter) {
			$("#res2, #res3").hide();
			$("#btn-all").click();
		},
		onRemoveFilter : function(event, filter) {
			$("#res2, #res3").hide();
			$("#btn-all").click();
		}
	});

	$("#modes").modes();
	$("#actions").actions();
	$("#sort").sort();
	$("#results").results();
	$("#trends").trends();
	$("#results").results("setWidget", "query", esui.$query);

	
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
	}
	if (rangeIds.length > 0) {
		$("#rangeFilters").staticFilters({filters : es.staticFilters, ids: rangeIds});
	}

	$("#relatedSearches").relatedSearches({rw: {query: esui.$query}});
	$("#resultsHeader").resultsHeader({rw: {query: esui.$query}});
	$("#facets").facets({rw: {query: esui.$query}});
	$("#filters").filters({rw: {query: esui.$query}});
	$("#paging").pages({rw: {query: esui.$query}});

	$("#search-icon").button({icons: {primary: "ui-icon-search"}});
	$("#search-icon").click(function() {
		esui.$query.query("search");
	});
	$("#accordion").accordion();
	
	$(window).resize(setResHeight);
	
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
	
	// handle the nbr of rows / page
	var rows = localStorage["esci.search.rows"];
	if (rows) {
		$("#esci-rows").val(rows);
	}
	
	var viewType = localStorage["esci.search.view-type"];
	if (viewType) {
		$("#view-type").val(viewType);
		$("#view-type").change();
	}
	
	$("#esci-rows").change(function() {
		var r = $("#esci-rows").val();
		if (!isNaN(r)) {
			localStorage["esci.search.rows"] = r;
			esui.$query.query("setRows", null, r);
		}
	});
	
	// load the selection from localStorage
	var sel = localStorage["esci.selection"];
	if (sel) {
		es.selArray = sel.split(",");
	} else {
	    es.selArray = [];
    }
	

	esui.initOtherQueries();
	$("#left").addClass("facets");
	if (location.hash.length == 0) {
		$("#q").query("search", null, "IT_CREATED_dt:[NOW/DAY TO NOW]", true, "treeMap");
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
	
	// define the "loding.." message handling
	$("#waiting-win").ajaxStart(function() {
		$(this).show();
	});
	$("#waiting-win").ajaxComplete(function() {
		$(this).hide();
	});
	
});

esui.select = function() {
	var label = "Person";
	if (es.fields.NE_PERSON && es.fields.NE_PERSON.label) {
		label = es.fields.NE_PERSON.label;
	}
	var filter = {
		field : "NE_PERSON",
		label : label,
		realValue : esui.person,
		visibleValue : esui.person
	};
	esui.$query.query("addFilter", null, filter, true);
	$("#q").val("*:*");
//	esui.$query.query("search", null, "*:*", true, "list");
};

esui.initOtherQueries = function () {
	esui.$q2 = $("#q2").query({
		rw : {
			filters : "none",
			results : "none",
			resultsHeader : "none",
			facets : "none",
			relatedSearches : "none",
			modes : "none",
			pages : "none",
			queryHistory : "none"
		},
		useHistory: false
	});
	$("#results2").results({mainQuery: esui.$query, onSelect: function() {
		esui.select();
	}});
	$("#results2").results("setWidget", "query", esui.$q2);

	esui.$q3 = $("#q3").query({
		rw : {
			filters : "none",
			results : "none",
			resultsHeader : "none",
			facets : "none",
			relatedSearches : "none",
			modes : "none",
			pages : "none",
			queryHistory : "none"
		},
		useHistory: false
	});
	$("#results3").results({mainQuery: esui.$query, onSelect: function() {
		esui.select();
	}});
	$("#results3").results("setWidget", "query", esui.$q3);
};


$(window).unload(function() {
	if (es.selArray && es.selArray.length > 0) {
		localStorage["esci.selection"] = es.selArray;
	} else {
		delete localStorage["esci.selection"];
	}
});