/* 
 * This scripts uses function from the jquery library
 */

// check if "es" namespace exists before creating it
if (!es) {
	var es = {};
}

// create other namespaces
es.params = {};
es.global = {};
es.api = {};

es.global.nextActions = [];

// call the init function when the document is loaded and ready
$(document).ready(function() {
	es.init();
});

// call the loadActions function and set ant event on the escape key. This will be useful to hide the menu 
es.init = function() {
	es.loadActions();
	$(window).keydown(function(event) {
		if (event.keyCode == 27) {
			$("#menu").hide();
		}
	});
};

// load actions from the server. I use an xslt in order to transform xml to json
es.loadActions = function() {
	if ($("#hid-actions").length == 0) {
		$("body").prepend("<div id='hid-actions' style='display: none'></div>");
	}
	$.get("ws/admin/actionList", {tm: "apps/lab/templates/xml2json.xslt", withParams: "yes"}, function(data) {
		es.global.actions = data;
		var map = [];
		var a = [];
		var tm = [];
		$.each(data.modules, function(i, module) {
			if (module.actions) {
				$.each(module.actions, function(j, action) {
					map[action.name] = action.esobj;
					tm[action.name] = action.tm;
					a.push("<div _action='" + action.name + "' _obj='" + action.esobj + "' _desc='" + action.desc + "' _tm='" + action.tm + "' />");
				});
			}
		});
		es.global.actionMap = map;
		es.global.templates = tm;
		$("#hid-actions").html(a.join(""));
	});
};


// The following functions are here as samples of what we can do without using the generated javascript
es.loadData = function(action) {
	var ac = es.prepAjaxCall(action);
	$.ajax({url: ac.prefix + ac.action, type: ac.method, success: function(data, status, xhr) {
		var resp = typeof data == "string" ? data : xhr.responseText;
		$("#main").html(resp);
		$("[_obj]", "#main").click(function(event) {
			event.stopImmediatePropagation();
			es.showMenu(event.target, event.pageX, event.pageY);
		});
	}});

	/*
	$("#main").load("ws/" + action, {tm: "def"}, function() {
		$("[_obj]", "#main").click(function(event) {
			event.stopImmediatePropagation();
			es.showMenu(event.target, event.pageX, event.pageY);
		});
	});
	*/
	if (es.showToolbarButtons) {
		es.showToolbarButtons(action);
	}
};

// show menu on clik on a row of data or on the table element (the header for example)
es.showMenu = function(elt, x, y) {
	es.global.selElt = elt;
	var menu = $("#menu").length == 0 ? $(document.createElement("div")).attr("id", "menu") : $("#menu");
	var a = [];
	$(elt).parents("[_obj]").each(function() {
		var objName = $(this).attr("_obj");
		a.push("<h3>" + objName + "</h3>");
		$("[_obj=" + objName + "]", "#hid-actions").each(function() {
			var action = $(this).attr("_action");
			var desc = $(this).attr("_desc");
			a.push("<div><a href='javascript: es.doAction(\"" + action + "\", \"" + objName + "\")'>" + desc + "</a></div>");
		});
	});
	menu.hide();
	menu.html(a.join(""));
	$(document.body).append(menu);
	menu.css({left: x, top: y});
	menu.show();
};

// not completed yet
es.doAction = function(action, objName) {
	$("#menu").hide();

	if (es.global.curAction && es.global.curAction != action) {
		es.global.lastAction = es.global.curAction;
	}
	es.global.curAction = action;
	
	var params = es.actions[action];
	if (params.length == 0) {
		es.loadData(action);
		return;
	}
	
	var elt = es.global.selElt;
	if (elt) {
		var selector = objName ? "[_obj=" + objName + "]" : "[_obj]"; 
		var objElt = $(elt).parents(selector);
		if (objElt.length == 0) return;
		if ($(objElt[0]).find("[_obj]").length > 0) {
			es.prepForm(action, objElt);
		} else {
			var p = {};
			for (var i = 0; i < params.length; i++) {
				var param = params[i];
				var value = objElt[0].getAttribute(param.name);
				if (!value) {
					var elt = objElt.find("[name=" + param.name + "]");
					value = elt.val();
				}
				if (!value && param.required == "true") {
					alert("Please enter all required fields");
					return;
				}
				p[param.name] = value;
				var tm = es.global.templates[action];
				if (tm && tm != "null") {
					p["tm"] = tm;
				}
			}
			$.post("ws/" + action, p, function(resp) {es.procResp(resp);});
		}
	}
};

es.procResp = function(resp) {
	if (resp) {
		$("#main").html(resp);
		$("[_obj]", "#main").click(function(event) {
			event.stopImmediatePropagation();
			es.showMenu(event.target, event.pageX, event.pageY);
		});
	} else {
		var next = es.global.nextActions[es.global.curAction];
		if (next) {
			es.doAction(next);
		} else {
			es.back();
		}
	}
};

es.back = function() {
	if (es.global.lastAction) {
		es.doAction(es.global.lastAction);
	}
};

es.prepForm = function(action, objElt) {
	var params = es.actions[action];
	
	if (params) {
		var form = document.createElement("form");
		$(form).attr("_obj", $(objElt).attr("_obj"));
		var a = []; 
		for (var i = 0; i < params.length; i++) {
			var param = params[i];
			var div = document.createElement("div");
			$(div).append("<label>" + param.desc + "</label>");
			var elt = (param.comp.toLowerCase() == "textarea") ? $(document.createElement("textarea")) : $(document.createElement("input")).attr("type", "textbox");
			elt.val(param.defValue);
			elt.attr("name", param.name);
			elt.attr("_req", param.required);
			$(div).append(elt);
			$(form).append(div);
		}
		$(form).append("<div class='buttons'><input type='button' value='OK' /><input type='button' value='Cancel' /></div>");
		$(form).find("input[type=button]").filter("[value=OK]").click(function() {
			es.global.selElt = this;
			es.doAction(action);
		});
		$(form).find("input[type=button]").filter("[value=Cancel]").click(es.back);
		$("#main").empty();
		$("#main").append(form);
	}
}; 

// this fucntion is called by all of the API functions
// it fills the default values and checks the required fields before launching an ajax call using the action name
// and the parameters (found in the "args" array)
es.api.doAction = function(action, args, xpar) {
	if (!es.actions) return; 
	var method = "get";
	var func;
	var dest;
	var notif;
	if (xpar) {
		method = xpar.method || "get";
		func = xpar.func || null;
		dest = xpar.dest || null;
		notif = xpar.notif || null;
	}
	var actObj = es.actions[action];
	var params = {};
	
	if (actObj) {
		var a = []; 
		for (var i = 0; i < args.length; i++) {
			if (typeof(args[i]) == "object") break;
			var param = actObj[i];
			if (!param) break;
			if (!args[i] && param.defValue) {
				args[i] = param.defValue;
			}
			if (!args[i] && param.required == "true") {
				a.push("The parameter N° " + (i + 1) + " [" + param.name + " : " + param.desc + "] is required");
			}
			params[param.name] = args[i];
		}
		if (a.length > 0) {
			alert(a.join("\n"));
			return;
		}
		if (method && method == "post") {
			$.post("ws/" + action, params, function(data, status, xhr) {es.api.callback(data, status, xhr, func, dest);});
		} else {
			$.get("ws/" + action, params, function(data, status, xhr) {es.api.callback(data, status, xhr, func, dest);});
		}
	}
};

es.api.callback = function(data, status, xhr, func, dest, notif) {
	var result = $("result", data).text().toLowerCase();
	if (es.notify && result != "false") {
		if (!notif) {
			notif = $("notif", data).text();
		}
		if (notif) {
			es.notify(notif);
		}
	}
	if (func) {
		func(data, status, xhr);
	}
	if (dest) {
		dest.html(data);
	}
};