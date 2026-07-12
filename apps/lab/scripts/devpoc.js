function initLinks() {
	$("module > name").each(function() {
		var name = $(this).html();
		var str = '<a href="javascript: doAction(\'admin/actionList?module=' + name + '\')">' + name +  '</a>';
		$(this).html(str);
	});

	$("action > name").each(function() {
		var name = $(this).html();
		var str = '<a href="javascript: doAction(\'' + name + '?help\')">' + name + '</a>'
				+ '<a style="margin-left: 10px;" href="javascript: es.doAction(\'' + name + '\')">(Test)</a>';
		$(this).html(str);
	});

	$("action > method").each(function() {
		var name = $(this).html();
		var str = '<a href="#" onclick="showJavaDoc(this)">' + name + '</a>';
		$(this).html(str);
	});
}

function doAction(action) {
	var p = action.indexOf(":");
	if (action.indexOf("?help") > -1) {
		$("#main").load("ws/" + action);
	} else if (p > -1) {
		var method = action.substr(0, p);
		var url = action.substr(p + 1);
	} else {
		$("#left").load("ws/" + action, initLinks);
		$("#main").empty();
	}
}

function showJavaDoc(elt) {
	var method = $(elt).text();
	var cls = method.replace(/\.[^.]+$/, "");
	var sign = $(elt).parent().attr("name");
	var p = sign.indexOf(method);
	var anc = sign.substring(p + cls.length + 1).replace(/,/g, ", ").replace(/throws.*/, "");
	var url = "Doc/javadoc/" + cls.replace(/\./g, "/") + ".html#" + anc;
	window.open(url, "_blank");
}

es.doAction = function(action, pars, force) {
	$("#menu").hide();
	var objName = $("#hid-actions [_action=" + action + "]").attr("_obj");
	if (!pars) {
		pars = {};
	}

	if (es.global.curAction && es.global.curAction != action) {
		es.global.lastAction = es.global.curAction;
	}
	es.global.curAction = action;
	
	var params = es.actions[action];
	if (params.length == 0) {
		es.loadData(action);
		return;
	}
	
	var p = {};
	var ok = true;
	for (var i = 0; i < params.length; i++) {
		var param = params[i];
		var name = param.name;
		var value = pars[name] || $("#main [name=" + name + "]").val() || "";
		if (!value) {
			ok = false;
		} else {
			p[param.name] = value;
		}
		var tm = es.global.templates[action];
		if (tm && tm != "null") {
			p["tm"] = tm;
		}
	}
	if (!ok && !force) {
		es.prepForm(action, pars);
	} else {
		var out = $("#out-sel").val();
		var ac = es.prepAjaxCall(action);
		/*
		var httpMethod = "get";
		var httpAction = action;
		var prefix = "ws/";
		var pos = action.indexOf(":");
		if (pos > -1) {
			httpMethod = action.substr(0, pos);
			httpAction = action.substr(pos + 1);
			prefix = "rest";
		}
		*/
		
		$("#main form *[_type=Path]").each(function(index, elt) {
			ac.action = ac.action.replace("{" + $(elt).attr("name") + "}", $(elt).val());
			$(elt).removeAttr("name");
		});
		if (out == "new") {
			$("#main form").attr("method", ac.method);
			$("#main form").attr("action", ac.prefix + ac.action);
			$("#main form").get(0).submit();
		} else {
			var elt = $("#main");
			if (out == "out-ta") {
				$("#main").html("<textarea id='main-ta'></textarea>");
				elt = $("#main-ta");
			}
			setTimeout(function() {
				$.ajax({url: ac.prefix + ac.action, type: ac.method, data: p, success: function(data, status, xhr) {
					var resp = typeof data == "string" ? data : xhr.responseText;
					if (elt.id == "main-ta") {
						$(elt).val(resp);
					} else {
						$(elt).html(resp);
					}
					console.log(status, xhr);
				}});
			}, 100);
		}
	}
};

es.prepAjaxCall = function(action) {
	var httpMethod = "get";
	var httpAction = action;
	var prefix = "ws/";
	var pos = action.indexOf(":");
	if (pos > -1) {
		httpMethod = action.substr(0, pos);
		httpAction = action.substr(pos + 1);
		prefix = "rest";
	}
	return {method: httpMethod, action: httpAction, prefix: prefix};
};

es.prepForm = function(action, pars) {
	var objName = $("#hid-actions [_action=" + action + "]").attr("_obj");
	var params = es.actions[action];
	if (!pars) {
		pars = {};
	}
	if (params) {
		var form = document.createElement("form");
		$(form).attr("_obj", objName);
		$(form).attr("target", "_blank");
		var table = document.createElement("table");
		var a = []; 
		for (var i = 0; i < params.length; i++) {
			var param = params[i];
			var tr = document.createElement("tr");
			$(tr).append("<td width='10%'>" + param.name + "</td>");
			$(tr).append("<td width='20%'>" + param.desc + "</td>");
			var elt = (param.comp.toLowerCase() == "textarea") ? $(document.createElement("textarea")) : $(document.createElement("input")).attr("type", "textbox");
			elt.val(pars[param.name] || param.defValue);
			elt.attr("name", param.name);
			elt.attr("_req", param.required);
			elt.attr("_type", param.type);
			var td = document.createElement("td");
			$(td).append(elt);
			$(tr).append(td);
			$(table).append(tr);
		}
		var div = document.createElement("div");
		$(form).append(div);
		$(div).append(table);
		
		var sel = "<select id='out-sel'>"
				+ "<option></option>"
				+ "<option value='out-ta'>TextArea</option>"
				+ "<option value='new'>New Window</option>"
				+ "</select>";
		$(form).append("<div class='buttons'><input type='button' value='OK' /><input type='button' value='Cancel' />&nbsp;&nbsp;Output " + sel + "</div>");
		$(form).find("input[type=button]").filter("[value=OK]").click(function() {
			if (es.checkReqFields()) {
				es.global.selElt = this;
				es.doAction(action, null, true);
			} else {
				alert("Please enter all required fields");
			}
		});
		$(form).find("input[type=button]").filter("[value=Cancel]").click(es.back);
		$("#main").empty();
		$("#main").append(form);
	}
}; 

es.checkReqFields = function() {
	var ok = true;
	$("form [_req=true]").each(function() {
		if (!$(this).val()) {
			ok = false;
		}
	});
	return ok;
};