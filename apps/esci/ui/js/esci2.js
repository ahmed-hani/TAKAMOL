window.$ajaxCtr = 0;

function setResHeight() {
	var mainHeight = $("#main").height();
	var resTop = $("#results").position().top;
	if (mainHeight != null && resTop != null) {
		var h = (mainHeight - resTop - 35) + "px";
		$("#results").css({height: h});
	}
}

function setFacetsHeight() {
	var h = $("#left").height() - $("#range-facets").position().top - 30;
    $("#range-facets").css("top", "0");
    $("#range-facets").css("bottom", "24");
	/*$("#range-facets").css("height", h + "px");*/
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

    var loc = window.location.href;
    if (!es.core) {
        $.get(ES_CONTEXT + "/rest/esci/first-index", function(resp) {
            if (resp == "_none_") {
                alert(UNAVAILABLE_INDEX);
            }
            else {
                var sep = "&";
                var idx = loc.indexOf("?");
                if (idx > -1) { // there already have an another parameter
                    sep = "&";
                }
                else {
                    sep = "?";
                }

                var p = loc.indexOf(sep+"name=");
                if (p > -1) {
                    loc = loc.substr(0, p);
                }
                window.location = loc + sep+"name=/" + resp;
            }
        });
    }
	if(window.location.href.indexOf('name') != -1){
	    $('.loader').fadeOut();
	    $('#search-div').fadeIn();
	}
	
	$.get(ES_CONTEXT + "/rest/tools/viewmap", function(resp) {
		eval(resp);
	});
	
//    esLoadTranslations();

	var doAfterSearch = function (event, result) {
		if (result.historic.length == 0) {
            $('.search-title').fadeOut();
			$('#start-menu').fadeOut('fast', function() {});
			$('#search-div').animate({
			    "top" : "0",
			    "left" : "0",
			    "padding-left" : "5px"
	        }, "fast");
			$('#layout').fadeIn('fast', function() {
				$('#layout').animate({
					"top" : "60px"
				}, "slow", setResHeight);
			});
            $('#icn-navig').fadeIn('fast');

            $('#icn-navig').animate({
                "top" : "0",
                "right" : "0"
            }, "fast");

			search_div_is_moved = true;
		}
	};

    $("#view-type").change(function(event) {
	        localStorage["esci.search.view-type"] = $("#view-type").val(); 
        if ($("#view-type").val() == "tiles") {
            $("#results").addClass("tiles");
        } else {
            $("#results").removeClass("tiles");
        }
    });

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
	
    $("#views").views();
    $("#views").views("setWidget", "query", window.$query);
    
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

	$("#facets").facets({rw: {query: window.$query}});
//	$("#facets").facets("setAllFacetsWidget", "query", window.$query);
	
	$("#filters").filters();
	$("#filters").filters("setWidget", "query", window.$query);

	$("#paging").pages();
	$("#paging").pages("setWidget", "query", window.$query);

	$("#search-icon").click(function() {
		$query.query("search", null, null, true);
	});
	$("#accordion").accordion();
	
	$(window).resize(setResHeight);
	
	// handle the theme setting and switching
	$("#themeSelector").change(function(event) {
		$("#theme").attr("href", "../themes/" + $(event.target).val() + "/jquery.ui.theme.css");
		localStorage["esci.search.theme"] = $(event.target).val();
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
        var html = "<div>" + xhr.statusText + ". Exception : " + exception + "</div>";
		var msg = "";
		if (xhr.status == 500) {
		    html = xhr.responseText.indexOf("Bad Request") > -1 ? "<div>" + BAD_REQUEST + "</div" : "<div>" + SERVER_ERROR + "</div";
		}
		if (xhr.status == 200) {
    		try {
    		    msg = JSON.parse(xhr.responseText || "{}");
    		} catch (e) {
    		    msg = xhr.responseText;
    		}
            if (ES_SEC_MSG != "true") {
                if (msg && msg.error && msg.error.msg) {
                    html += "<div>" + msg.error.msg + "</div>";
                } else {
                    html += "<div>" + xhr.responseText + "</div>";
                }
            }
		}
        if (xhr.status == 403) {
            html = "<div style=\"text-align:center;\">"
                + "<h1>${tr.SessionLost}</h1>"
                + "<img alt=\"\" style=\"display:inline-block;margin:10px;cursor:pointer;\" onclick=\"window.open('${sd.ContextName}/start', '_top')\" src=\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAAGXRFWHRTb2Z0d2FyZQBBZG9iZSBJbWFnZVJlYWR5ccllPAAAAyJpVFh0WE1MOmNvbS5hZG9iZS54bXAAAAAAADw/eHBhY2tldCBiZWdpbj0i77u/IiBpZD0iVzVNME1wQ2VoaUh6cmVTek5UY3prYzlkIj8+IDx4OnhtcG1ldGEgeG1sbnM6eD0iYWRvYmU6bnM6bWV0YS8iIHg6eG1wdGs9IkFkb2JlIFhNUCBDb3JlIDUuMy1jMDExIDY2LjE0NTY2MSwgMjAxMi8wMi8wNi0xNDo1NjoyNyAgICAgICAgIj4gPHJkZjpSREYgeG1sbnM6cmRmPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5LzAyLzIyLXJkZi1zeW50YXgtbnMjIj4gPHJkZjpEZXNjcmlwdGlvbiByZGY6YWJvdXQ9IiIgeG1sbnM6eG1wPSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvIiB4bWxuczp4bXBNTT0iaHR0cDovL25zLmFkb2JlLmNvbS94YXAvMS4wL21tLyIgeG1sbnM6c3RSZWY9Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC9zVHlwZS9SZXNvdXJjZVJlZiMiIHhtcDpDcmVhdG9yVG9vbD0iQWRvYmUgUGhvdG9zaG9wIENTNiAoV2luZG93cykiIHhtcE1NOkluc3RhbmNlSUQ9InhtcC5paWQ6RkQ3MkQxODEyQ0ZFMTFFNEJGRTlEOUQzQzVCQUZDQkQiIHhtcE1NOkRvY3VtZW50SUQ9InhtcC5kaWQ6RkQ3MkQxODIyQ0ZFMTFFNEJGRTlEOUQzQzVCQUZDQkQiPiA8eG1wTU06RGVyaXZlZEZyb20gc3RSZWY6aW5zdGFuY2VJRD0ieG1wLmlpZDpGRDcyRDE3RjJDRkUxMUU0QkZFOUQ5RDNDNUJBRkNCRCIgc3RSZWY6ZG9jdW1lbnRJRD0ieG1wLmRpZDpGRDcyRDE4MDJDRkUxMUU0QkZFOUQ5RDNDNUJBRkNCRCIvPiA8L3JkZjpEZXNjcmlwdGlvbj4gPC9yZGY6UkRGPiA8L3g6eG1wbWV0YT4gPD94cGFja2V0IGVuZD0iciI/PiA+zkUAAAM9SURBVHjaxFdNSBtBFJ6UKgZsEG2DpCUxpqDG1oASoodexB8KUkTxoDTEq4KX0pt49GCSNjeVtiA0vXkULOrBQ6ogqYe25qKtUiUFkyrY2EZF8vpmultiurM/yYY++EJg3s737ds338wYiPq4hXiIeIBwImoQN4SxH4iviBjiHeItIkl0inuIV4ifCFCJU8RLRGOh5EENpDwE8iF2ID7pQC7iI6JWLblLKCHoDDpnkxL5HUS6COQi6Ny3swkNOQK+KJXKZrORrq4u0traSiwWCzEYDCSRSJCNjQ2yvLxMdnZ2lF6SctyVGgjJqa+srISpqSmIx+PAi6OjI5iZmQEUplSJZ7nkNXIPtLS0QCwWYyS7u7sQDAahu7sbnE4nNDQ0QHt7O0xOTv7NOTg4YOMKImzZAt7wEj0eDxwfH7OJA4EAVFdXcyetqKiA8fFxlnt+fg49PT1yAsIiuQmRkUoym82wvb3NJhweHlbdbL29vZBOpyGZTILdbuflZQRu4uVNFAqFGLnf79fc8WNjY+zZ+fl5ubzHVMCc1KDD4WBNhV0NVVVVmgWUlZXB+vo6XFxcQHNzMy9v7hr+3JdaEm1tbQQ7n8zOzhIUotlKz87OSDgcJiUlJaSzs5O7z1ABlis26HKR/v5+0tfX96dBTCbidrvZetcaq6urBL8CwUbmpTDuVHZZ6uvrYW9v78r6HhgYyMv5ysvL2QqKRqO8nNQ/Aijq6upgf3+fkQ8ODuZtvUajEdAlYXNzU1bAN6nBjo4OmJiYKMj76RK8vLyEhYUFXk6cCnhfrM1naGiIVZG6JCcnSptwixQhaNP6fD72f2VlhZe2JWtEhYA2Lg0kh9LSUlkjMulNTvcPasP0+6OfyFmxeKhlG4Mu5HTVHB4esrcfHR2Vy3195ZyRLyEtr9VqBa/XC4uLi4w4k8nAyMiI0rPW3IZ4no+A6elpRijG0tKSXNlFBEXS61kCniAeCSdi1XFyckLW1tZYp0ciEWa/CvEZ8fR/HUp/5R5KpaKpSMfylJpjuRi1wmVCL/IPCHs+hhbQgdxfqKs2ChfNU43lfiHcouUtW4OQm1nX80bBO0wS1/OIcD3/rmbS3wIMAPPnhkGaQ2u5AAAAAElFTkSuQmCC\" />"
                + "</div>";
		}
		div.html(html);
		$("body").append(div);
		$(div).dialog({width: 700}).dialog("open");
	});

	$("#q").focus();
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

/* Modes de visualisation */
function visuModes(mode){
    if(mode == 'home'){
        window.location='#';
        location.reload();
    }else if(mode == 'facets'){
		$("#viewBtnTitle").text("Facets");
        $("#main").css({"width" : "72%", left: "26%"});
        $("#left").css({"left" : "0", "width" : "25%"});
        $("#main").animate({"left" : "101%"});
        $("#left").addClass("facets");
        $("#left").animate({"left": "0",  "width" : "98%"}, "slow");
    }else if(mode == 'all'){
		$("#viewBtnTitle").text("All");
        $("#left").removeClass("facets");
        $("#main").animate({"width" : "72%", left: "26%"}, "slow");
        $("#left").animate({"left" : "0", "width" : "25%"}, "slow");
    }else if(mode =='results'){
		$("#viewBtnTitle").text("Results");
        $("#main").css({"width" : "72%", left: "26%"});
        $("#left").css({"left" : "0", "width" : "25%"});
        $("#left").animate({"left": "-27%"});
        $("#left").removeClass("facets");
        $("#main").animate({"width" : "98%", left: "0"}, "slow");
    }
}

function esFormat(value) {
	var ret = value;
	if (value.length == 20 && value.match(/\d\d\d\d-\d\d-\d\dT\d\d:\d\d:\d\dZ/)) {
		var dt = new Date(value);
		ret = dt.toLocaleDateString();
	}
	return ret;
}

function toggleModes() {
	if ($("#viewsList").css('display') == 'none' ){
		$("#viewsList").show();
		$("#viewsList").animate({
			"width": "106px",
			"height":"94px"
		});
	}
	else{
		$("#viewsList").animate({
			"width": "0px",
			"height":"0px"
		}).hide();
	}
}
$(document).click(function (e) {
	if(!(e.target.id=="views")){
		$("#viewsList").animate({
			"width": "0px",
			"height":"0px"
		}).hide();
	}
});
