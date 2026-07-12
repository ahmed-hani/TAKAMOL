var es = {};
es.links = {
	"www.youtube.com" : "Video",
	"www.dailymotion.com" : "Video"
};
es.types = {
	"application/x-shockwave-flash" : "Flash"
};

es.eltsToKeep = [];

es.params = {actions: []};

function loadJQuery() {
	if (window.$ != null && window.jQuery != null && window.$ == window.jQuery) {
		initProc();
	} else {
		var script = document.createElement("script");
		script.setAttribute("src", "scripts/jquery/jquery-1.3.2.min.js");
		script.addEventListener("load", initProc);
		document.body.appendChild(script);
	}
}

function initProc() {
//	prepCSS();
//	disableLinks();
	removeIFrames();
	removeObjects();
	prepEvents();
	prepVisu();
	checkModels();
}

function prepVisu() {
	var div = $("<div/>");
	var main = $("<div id='es-main'/>");
	div.append(main);
	var links = $("<div/>");
	main.append(links);
	links.append("<a href='javascript: showSelection();'>Selection</a>");
	links.append("<a href='javascript: showActions();'>Actions</a>");
	links.append("<a href='javascript: showHelp();'>?</a>");
	var tbl = $("<table id='es-visu' border='1' />");
	main.append(tbl);
	tbl.append("<tr><td>tag</td><td id='es-sel-tag' _sel='tag' _tmpl='?'></td></tr>");
	tbl.append("<tr><td>id</td><td id='es-sel-id' _sel='id' _tmpl='#?'></td></tr>");
	tbl.append("<tr><td>class</td><td id='es-sel-cls' _sel='class' _tmpl='.?'></td></tr>");
	tbl.append("<tr><td>itemProp</td><td id='es-sel-prop' _sel='itemProp' _tmpl='[itemProp=?]'></td></tr>");
	
	var help = $("<table id='es-help' border='1' />");
	help.append("<tr><td>[Del}</td><td>Delete selected element</td></tr>");
	help.append("<tr><td>[Esc}</td><td>Select parent element</td></tr>");
	help.append("<tr><td>[K}</td><td>Mark element to keep</td></tr>");
	help.append("<tr><td>[I}</td><td>Init marked elements</td></tr>");
	help.append("<tr><td>[Shift + Up}</td><td>Select previous elements</td></tr>");
	help.append("<tr><td>[Shift + Down}</td><td>Select next elements</td></tr>");
	help.append("<tr><td>[Enter}</td><td>Keep only the selected or marked elements</td></tr>");
	help.append("<tr><td>[N}</td><td>New parameters for site</td></tr>");
	help.append("<tr><td>[S}</td><td>Save parameters</td></tr>");
	help.hide();
	main.append(help);

	var actions = $("<table id='es-actions' border='1' />");
	actions.hide();
	main.append(actions);
	
	$("body").append(div.html());
	
	$("#es-sel-tag, #es-sel-id, #es-sel-cls, #es-sel-prop").mouseover(function(event) {
		event.stopPropagation();
		$(".es-hover").removeClass("es-hover");
		var td = null;
		var value = null;
		if (event.target.tagName == "DIV") {
			value = $(event.target).html();
			td = $(event.target).parent();
		} else {
			if (event.target.id == "es-sel-cls") return;
			td = $(event.target);
			value = $(event.target).html();
		}
		if (td && td.length > 0) {
			if (value && value.trim().length > 0) {
				var tmpl = td.attr("_tmpl");
				es.selType = td.attr("_sel");
				var selector = tmpl.replace("?", value);
				$(selector).addClass("es-hover");
				es.selector = selector;
			}
		}
	});
	
	$("#es-visu").mouseout(function(event) {
		$(".es-hover").removeClass("es-hover");
	});
	
	$("#es-visu td:nth-child(2), #es-visu td:nth-child(2) div").click(function(event) {
		$(".es-hover").data("esPref", es.selType).data("esValue", es.selector);
		var elt = $(".es-hover").get(0);
		if (elt) {
			showDesc(elt);
		}
	});
}

function showSelection() {
	$("#es-main table").hide();
	$("#es-visu").show();
}

function showActions() {
	$("#es-main table").hide();
	var actions = $("#es-actions");
	actions.empty();
	$(es.params.actions).each(function(index, action) {
		actions.append("<tr><td>" + action.name + "</td><td>" + action.value + "</td></tr>");
	});
	actions.show();
}

function showHelp() {
	$("#es-main table").hide();
	$("#es-help").show();
}

function disableLinks() {
	var elts = document.querySelectorAll("a");
	if (elts && elts.length > 0) {
		for (var i = 0; i < elts.length; i++) {
			var link = elts[i];
			link.setAttribute("href", "#");
		}
	}
}

function prepEvents() {
	document.body.addEventListener("click", function(evt) {
		evt.stopPropagation();
		var target = evt.target;
		var main = $(target).parents("#es-main");
		if (!main || main.length == 0) {
			selectElts(target);
		}
		return false;
	});
	/*
	document.body.addEventListener("mousemove", function(evt) {
		if (evt.ctrlKey) {
			var target = evt.target;
			selectElts(target);
		}
	});
	*/
	document.body.addEventListener("keyup", processKeyUp);
}

function showDesc(target) {
	$("#es-visu .pref-value").removeClass("pref-value");
	getEltInfo(target);
	$("#es-sel-tag").html((target.tagName || "").toLowerCase());
	$("#es-sel-id").html(target.id || "");
	$("#es-sel-cls").empty();
	var list = target.classList;
	for (var i = 0; i < list.length; i++) {
		var name = list[i];
		if (name != "es-ol" && name != "es-keep" && name != "es-hover") {
			$("#es-sel-cls").append("<div>" + name + "</div>");
		}
	}
	$("#es-sel-prop").html($(target).attr("itemProp") || "");
	var pref = $(target).data("esPref");
	if (pref) {
		var value = $(target).data("esValue").replace(/[#\.]/g, "");
		if (pref == "tag") {
			$("#es-sel-tag").prev().addClass("pref-value");
			$("#es-sel-tag").addClass("pref-value");
		} else if (pref == "id") {
			$("#es-sel-id").prev().addClass("pref-value");
			$("#es-sel-id").addClass("pref-value");
		} else if (pref == "class") {
			$("#es-sel-cls").prev().addClass("pref-value");
			$("#es-sel-cls div").each(function() {
				if ($(this).html() == value) {
					$(this).addClass("pref-value");
				}
			});
		} else if (pref == "itemProp") {
			$("#es-sel-prop").prev().addClass("pref-value");
		}
	}
}

function selectElts(target) {
	if ($(target).parents("#es-visu").length > 0) return;
	releaseSelection();
	showDesc(target);
	var cls = target.className;
	if (cls) {
		var first = target.classList[0];
		var elts = document.querySelectorAll("." + first);
		if (elts && elts.length > 0) {
			for (var i = 0; i < elts.length; i++) {
				elts[i].classList.add("es-ol");
			}
		}
	}
	target.classList.add("es-ol");
}

function getNotOrphan(elt) {
	var done = false;
	while (!done) {
		if (!elt.nextElementSibling && !elt.previousElementSibling) {
			elt = elt.parentNode;
		} else {
			done = true;
		}
	}
	return elt;
}

function processKeyUp(evt) {
	console.log(evt.keyCode);
	if (evt.keyCode == 46) {			// [delete] 
		var elts = document.querySelectorAll(".es-ol");
		if (elts && elts.length > 0) {
			for (var i = 0; i < elts.length; i++) {
				if (i == 0) {
					elts[i].classList.remove("es-ol");
					registerAction("remove", elts[i]);
				}
				elts[i].parentElement.removeChild(elts[i]);
			}
		}
	} else if (evt.keyCode == 27) {		// [Escape]
		var parent = document.querySelectorAll(".es-ol").item(0).parentNode;
		parent = getNotOrphan(parent);
		if (parent) {
			releaseSelection();
			showDesc(parent);
			parent.classList.add("es-ol");
		}
	} else if (evt.keyCode == 13) {		// [Enter]
		var sel = $(".es-keep");
		if (sel.length == 0) {
			sel = $(".es-ol");
		}
		if (sel && sel.length > 0) {
			releaseSelection();
			var a = [];
			$(sel).each(function() {
				a.push(this.outerHTML);
			});
			registerAction("extract", sel);
			document.body.innerHTML = a.join("");
			prepVisu();
		}
	} else if (evt.keyCode == 40 && evt.shiftKey) {		// [Key Down]
		var elts = document.querySelectorAll(".es-ol");
		if (elts && elts.length > 0) {
			var sel = elts[elts.length - 1];
			var sib = sel.nextElementSibling;
			if (sib) {
				sib.classList.add("es-ol");
			}
		}
	} else if (evt.keyCode == 38 && evt.shiftKey) {		// [Key Up]
		var elts = document.querySelectorAll(".es-ol");
		if (elts && elts.length > 0) {
			var sel = elts[0];
			var sib = sel.previousElementSibling;
			if (sib) {
				sib.classList.add("es-ol");
			}
		}
	} else if (evt.keyCode == 75) {		// [K] = keep
		$(".es-ol").addClass("es-keep");
	} else if (evt.keyCode == 73) {		// [I] = init (clean kept elts)
		$(".es-keep").removeClass("es-keep");
	} else if (evt.keyCode == 83) {		// [S] = save
		saveActions();
	} else if (evt.keyCode == 78) {		// [N] = new params
		removeAllParams();
	}
}

function saveActions() {
	var url = calcUrl();
	$.post(url, "params=" + JSON.stringify(es.params), function(data) {
		alert("Parameters saved with success");
	}, "json");
}

function removeAllParams() {
	var url = calcUrl();
	$.ajax({
	    url: url,
	    type: 'DELETE',
	    success: function(data) {
	        if (data.error) {
	        	alert("Error : " + data.error);
	        } else {
	        	window.location.reload();
	        }
	    }
	}, "json");
}

function calcUrl() {
	var url = window.location.protocol + "//" + window.location.host + window.location.pathname;
	var p = url.lastIndexOf("/");
	url = url.substring(0, p + 1);
	url += document.head.getAttribute("_host");
	return url;
}

function releaseSelection() {
	var elts = document.querySelectorAll(".es-ol");
	if (elts && elts.length > 0) {
		for (var i = 0; i < elts.length; i++) {
			elts[i].classList.remove("es-ol");
		}
	}
}

function getEltInfo(elt) {
	var value = "";
	if ($(elt).data("esPref")) {
		value = $(elt).data("esValue");
	} else {
		var elts = document.getElementsByTagName(elt.tagName);
		if (elts && elts.length == 1 && elts[0] == elt) {
			value = elt.tagName;
			$(elt).data("esPref", "tag");
		} else if (elt.id) {
			if (es.model == "blog" && elt.classList.contains("post")) {
				value = ".post";
				$(elt).data("esPref", "class");
			} else {
				value = "#" + elt.id;
				$(elt).data("esPref", "id");
			}
		} else if (elt.hasAttribute("itemProp")) {
			value = "[itemProp=" + elt.getAttribute("itemProp") + "]";
			$(elt).data("esPref", "itemProp");
		} else if (elt.classList.length > 0) {
			value = "." + elt.classList.toString().replace(/ /g, ".");
			$(elt).data("esPref", "class");
		}
		$(elt).data("esValue", value);
	}
	return value;
}

function registerAction(name, elts) {
	var a = [];
	$(elts).each(function() {
		var selector = $(this).data("esValue");
		if (selector) {
			a.push(selector);
		}
	});
	var value = a.join(", ");
	es.params.actions.push({name: name, value: value});
	if ($("#es-actions").is(":visible")) {
		$("#es-actions").append("<tr><td>" + name + "</td><td>" + value + "</td></tr>");
	}
	console.log(name, value);
}

function removeIFrames() {
	var a = document.createElement("a");
	document.querySelectorAll("iframe").forEach(function(elt, i, arr) {
		a.href = elt.src;
		var host = a.host;
		var label = es.links[host] || "iframe";
		elt.insertAdjacentHTML("afterend", "<div class='es-" + label + "'>" + label + " : <a href='" + elt.src + "'>" + host + "</a></div>");
		elt.parentElement.removeChild(elt);
	});
}

function removeObjects() {
	document.querySelectorAll("object").forEach(function(elt, i, arr) {
		var label = es.types[elt.type] || "Object";
		elt.insertAdjacentHTML("afterend", "<div class='es-" + label + "'>" + label + " : <a href='" + window.location + "'>" + "Page web" + "</a></div>");
		elt.parentElement.removeChild(elt);
	});
}

function checkModels() {
	es.model = "";
	var posts = document.querySelectorAll(".post");
	var itemProps = document.querySelectorAll("[itemProp]");
	if (posts && posts.length > 0) {
		es.model = "blog";
		var elt = document.querySelector(".post");
		selectElts(elt);
	} else if (itemProps && itemProps.length > 0) {
		es.model = "microdata";
		var elt = document.querySelector("[itemProp=articleBody]");
		if (elt) {
			selectElts(elt);
		}
	}
}

if (!NodeList.prototype.forEach) {
	  NodeList.prototype.forEach = Array.prototype.forEach;
}

loadJQuery();
