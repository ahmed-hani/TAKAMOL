if (!es) {
	var es = {};
}

$.datepicker.setDefaults({dateFormat: "yy-mm-dd"}); 

$(document).ready(function() {
	es.getSchema(CORE_NAME);
	$("#main").change(es.handleSelectOption);
	
	$("button").button();
	if (window.opener) {
		$("#open").hide();
	} else {
		$("#open").click(es.list);
	}
	$("#save").click(es.save);
	$("#qry").click(es.calcFTQuery);
	$("#search").click(es.search);
});

es.prepEmptyQuery = function() {
	$("#main").append(es.addFieldDiv({}));
};

es.prepSubQueryLayOut = function(options) {
	var span = $("<span class='block' />");
	if (options.del) {
		$("<span class='left'>&nbsp;</span>").appendTo(span);
	}
	$("<span class='right' />").appendTo(span);
	return span;
};

es.addFieldDiv = function(options) {
	var span = es.prepSubQueryLayOut(options);
	var right = $("span.right", span);
	right.append(es.addNewField(options));
	return span;
};

es.addNewField = function(options) {
	var div = $("<div />");
	var img = $("<img class='delete' src='" + ES_CONTEXT + "/icons/icon12/delete.gif' />");
	img.click(es.handleDelete);
	if (options.del) {
		div.append(img);
	}
	div.append(es.prepSelect(options));
	return div;
};



es.prepSelect = function(options) {
	var sel = $("<select class='fields' />");
	sel.append("<option value=''></option>");
	sel.append("<optgroup label='" + OPERATORS + "'>"
		+ "<option value='_AND' class='oper'>" + AND_OPER + "</option>"
	    + "<option value='_OR' class='oper'>" + OR_OPER + "</option>"
	    + "</optgroup>");
	
	if (es && es.fields) {
		var grp = $("<optgroup label='" + FIELDS + "' />");
		sel.append(grp);
		for (name in es.fields) {
			var fn = name;
			var field = es.fields[name];
			var label = field.label || name;
			if (es.coreInfo.fields[name + "_dt"]) {
				fn = name + "_dt";
			} else if (es.coreInfo.fields[name + "_lbl"]) {
				fn = name + "_lbl";
			}
			grp.append("<option class='field' value='" + fn + "'>" + label + "</option>");
		}
	}
	if (options && options.value) {
		sel.val(options.value);
	}
	return sel;
};

es.prepOperSelect = function(options) {
	var sel = $("<select class='operators' />");
	sel.append("<option value='='>=</option>");
	sel.append("<option value='!='>! =</option>");
	sel.append("<option value='[]'>[ ]</option>");
	sel.append("<option value='![]'>! [ ]</option>");
	sel.append("<option value='>'>&gt;</option>");
	sel.append("<option value='<'>&lt;</option>");
	if (options && options.value) {
		sel.val(options.value);
	}
	return sel;
};

es.prepCritSpan = function(sel) {
	var fields = es.coreInfo.fields;
	var span = $("<span class='criteria' />");
	span.append(es.prepOperSelect());
	var fieldName = sel.val();
	var solrField = fields[fieldName];
	var fieldType = solrField != null ? solrField.type : "string";
	var inp = $("<input class='inp1' />");
	inp.attr("_fn", fieldName);
	inp.attr("_type", fieldType);
	if (fieldType == "date") {
		inp.datepicker();
	} else {
		inp.on("input", es.getTerms);
	}
	span.append(inp);
	sel.after(span);
};

es.getTerms = function(event) {
	var inp = $(event.target);
	var ft = inp.attr("_type");
	if (ft.indexOf("string") == -1 && ft.indexOf("text") == -1) {
		return;
	}
	inp.attr("list", "suggestions");
	$("datalist").html("");
	var coreName = es.core.replace(/\//g, "");
	var fn = inp.attr("_fn");
	var val = inp.val();
	$.get(ES_CONTEXT + "/rest/collections/" + coreName + "/terms?wt=json&shards.qt=/terms&terms.fl=" + fn + "&terms.prefix=" + encodeURIComponent(val), function(data) {
		var a = [];
		var terms = data.terms[fn];
        if ($.isArray(terms)) {
            for (var i = 0; i < terms.length; i = i+2) {
                a.push("<option>" + terms[i] + "</option>");
            }
        } else {
            for (term in terms) {
                a.push("<option>" + term + "</option>");
            }
        }		
        $("datalist").html("<select>" + a.join("") + "</select>");
	}, "json");
};

es.getSchema = function(coreName) {
	$.get(ES_CONTEXT + "/" + coreName + "/admin/luke?numTerms=0&wt=json", function(data) {
		es.coreInfo = data;
		es.getSchemaOK = true;
		es.loadTranslations();
		es.prepEmptyQuery();
		if (window.opener && window.opener.esOpenerField && es.loadTranslationsOK) {
			es.drawQuery($("#main"), window.opener.esOpenerField.val());
		}
	}, "json");
};

es._addPlusButton = function(parent) {
	var img = $("<img class='add' src='" + ES_CONTEXT + "/icons/icon12/add.gif' />");
	img.click(es.handleAdd);
	parent.append($("<div />").append(img));
	
};

es.handleSelectOption = function(event) {
	var elt = event.target;
	if (elt.value == "") return;
	
	var sel = $(elt);
	var parent = $(elt).parent();
	
	if (sel.hasClass("fields")) {
		// handle "fields" select value change
		if (elt.value == "_AND" || elt.value == "_OR") {
			var sib = $(".block, .criteria", parent);
			if (sib && sib.length > 0 && sib.hasClass("criteria")) {
				sib.remove();
				sib = null;
			}
			if (!sib || sib.length == 0) {
				var span = es.addFieldDiv({del: true});
				var right = $(".right", span);
				right.append(es.addNewField({del: true}));
				es._addPlusButton(right);
				sel.parent().append(span);
			}
		} else {
			var sib = $(".block, .criteria", parent);
			if (sib && sib.length > 0) {
				if (sib.hasClass("block") || sib.hasClass("criteria")) {
					sib.remove();
					es.prepCritSpan(sel);
				} else {
					sib.show();
				}
			} else {
				es.prepCritSpan(sel);
			}
		}
		sel.data("previous", sel.val());
	} else if (sel.hasClass("operators")) {
		// handle "operators" select value change
		var inp2 = $(".inp2", parent);
		if (elt.value == "[]") {
			if (inp2.length == 0) {
				inp2 = es._cloneInputField(parent);
				parent.append(inp2);
			}
		} else {
			if (inp2.length > 0) {
				inp2.remove();
			}
		}
	}
};

es.handleAdd = function(event) {
	var elt = $(event.target).parent();
	var span = es.addNewField({del: true});
	elt.before(span);
};

es.handleDelete = function(event) {
	$(event.target).parent().remove();
};

es.calcQuery = function() {
	$("span.right", "#main").data("proc", false);
	es.qryObj = [];
	es.doOneStep($("#main"), es.qryObj);
	return es.qryObj;
};

es.doOneStep = function(elt, obj) {
	if ($(elt).is("span.criteria") 
		|| $(elt).is("img") 
		|| ($(elt).is("span.left")) 
		|| ($(elt).is("span.right") && $(elt).data("proc"))) {
		return;
	}

	if ($(elt).is("select")) {
		var option = $("option:selected", elt);
		if (option.hasClass("oper")) {
			objOper = {type: "oper", value: $(elt).val().substr(1), subQuery: []};
			obj.push(objOper);
			var next = $(elt).next();
			es.doOneStep(next, objOper.subQuery);
			next.data("proc", true);
		} else if (option.hasClass("field")) {
			var fldObj = {};
			fldObj.type = "field";
			fldObj.fieldName = $(elt).val();
			var sel = $("select", $(elt).next());
			fldObj.oper = sel.val();
			var inp = $("input", $(elt).next());
			es._handleStringValues(inp[0]);
			fldObj.inp1 = inp[0].value;
			if (inp.length == 2) {
				es._handleStringValues(inp[1]);
				fldObj.inp2 = inp[1].value;
			}
			if (inp.attr("_type") == "date") {
				fldObj.date = true;
			}
			obj.push(fldObj);
		}
	} else {
		if ($(elt).is("span.right")) {
			$(elt).data("proc", true);
		}
		var children = $(elt).children(); 
		for (var i = 0; i < children.length; i++) {
		    var child = children[i];
			es.doOneStep($(child), obj);
		}
	}

};

es._handleStringValues = function(inp) {
	if ($(inp).attr('_type').indexOf('string') > - 1 && !inp.value.match(/^".*"$/)) {
		inp.value = '"' + inp.value + '"';
	}
};

es.getFTQuery = function(obj, oper) {
	if ($.isArray(obj)) {
		var a = [];
		obj.forEach(function(item) {
			a.push(es.getFTQuery(item, oper));
		});
		var str = "(" + a.join(" " + oper + " ") + ")";
		return str;
	} else {
		if (obj.type == "oper") {
			return es.getFTQuery(obj.subQuery, obj.value);
		} else {
			if (obj.oper == "<") {
				obj.inp2 = obj.inp1;
				obj.inp1 = "*";
			} else if (obj.oper == ">") {
				obj.inp2 = "*";
			} 
			
			if (obj.date) {
				if (!obj.inp2) {
					obj.inp2 = obj.inp1;
				}
				if (obj.inp1.length == 10) {
					obj.inp1 += "T00:00:00Z";
				}
				if (obj.inp2.length == 10) {
					obj.inp2 += "T24:00:00Z";
				}
			}
			
			var crit = "";
			if (obj.inp2) {
				crit = "[" + obj.inp1 + " TO " + obj.inp2 + "]";
			} else {
				crit = "(" + obj.inp1 + ")";
			}
			var str = obj.fieldName + ":" + crit;
			if (obj.oper.substr(0,1) == "!") {
				str = "-" + str;
			}
			return str;
		}
	}
};

es.calcFTQuery = function() {
	$("span.right", "#main").data("proc", false);
	es.qryObj = [];
	es.doOneStep($("#main"), es.qryObj);
	var str = "";
	if (es.qryObj.length > 0) {
		str = es.getFTQuery(es.qryObj[0], "");
	}
	$("#calc-query").html(str);
	return str;
};

es.save = function() {
	var content = JSON.stringify(es.calcQuery(), null, 4);
	if (window.opener && window.opener.esOpenerField) {
		window.opener.esOpenerField.val(content);
		window.close();
		return;
	}
	
	if (!es.queryId) {
		es.queryName = prompt(QUERY_NAME + " ?");
	}
	if (es.queryName) {
		var coreName = es.core.replace(/\//g, "");
		
		var params = {
			dbName: "",
            tableName: "",
			indexName: coreName,
			queryName: es.queryName,
			type: "structured",
			content: content,
			filters: ""
		};
		var url = ES_CONTEXT + "/rest/query";
		if (es.queryId) {
			url += "/" + es.queryId + "/save";
		} else {
			url += "/save";
		}
		$.post(url, params, function(data) {
			if (data.type == "error") {
				alert(SERVER_ERROR + "\n" + data.text);
			} else {
				if (data.text == "New Key") {
					es.queryId = data.value;
				}
				alert(QUERY_SAVED);
			}
			console.log(data);
		}, "json");
	}
};

es.list = function() {
	$.get(ES_CONTEXT + "/rest/query" + CORE_NAME + "/structured/list", function(data) {
		if (data && data.length > 0) {
			es.dlg = $("<div />");
			data.forEach(function(q) {
				es.dlg.append("<div><a href='javascript: es.load(" + q.id + ")'>" + q.queryName + "</a></div>");
			});
			es.dlg.dialog({width: "400px", title: QUERY_LIST});
		}
	}, "json");
};

es.load = function(id) {
	$.get(ES_CONTEXT + "/rest/query/" + id, function(data) {
		es.dlg.dialog("close");
		es.queryId = id;
		es.queryName = data.queryName;
		es.drawQuery($("#main"), data.content);
		/*
		var qryObj = JSON.parse(data.content);
		if (qryObj && qryObj.length > 0) {
			$("#main").html("");
			es.buildQueryElts(qryObj[0],$("#main"));
		}
		*/
	}, "json");
};

es.drawQuery = function(elt, content) {
	if (!content) return;
	var qryObj = JSON.parse(content);
	if (qryObj && qryObj.length > 0) {
		$(elt).html("");
		es.buildQueryElts(qryObj[0], $(elt));
	}
};

es._cloneInputField = function(parent) {
	var inp1 = $(".inp1", parent);
	var inp2 = $("<input class='inp2' />");
	inp2.attr("_fn", inp1.attr("_fn"));
	inp2.attr("_type", inp1.attr("_type"));
	inp2.attr("class", "inp2");
	if (inp2.attr("_type") == "date") {
		inp2.datepicker();
	}
	return inp2;
};

es.buildQueryElts = function(obj, parent) {
	var selValue = obj.type == "oper" ? "_" + obj.value : obj.fieldName;
	if (parent.attr("id") == "main") {
		obj.elt = es.addFieldDiv({value: selValue});
	} else {
		obj.elt = es.addNewField({del: true, value: selValue});
	}
	if (obj.type == "field") {
		var sel = $("select.fields", obj.elt);
		es.prepCritSpan(sel);
		var operSel = $("select.operators", obj.elt);
		operSel.val(obj.oper);
		var inp1 = $(".inp1", obj.elt);
		inp1.val(obj.inp1);
		if (obj.inp2) {
			var span = $("span.criteria", obj.elt);
			var inp2 = es._cloneInputField(span);
			inp2.val(obj.inp2);
			span.append(inp2);
		}
	}
	parent.append(obj.elt);
	if (obj.subQuery) {
		var layOut = es.prepSubQueryLayOut({del: true});
		var selPar = $("select.fields", obj.elt).parent();
		selPar.append(layOut);
		var span = $("span.right", layOut);
		obj.subQuery.forEach(function(sub) {
			es.buildQueryElts(sub, span);
		});
		es._addPlusButton(span);
	}
};


es.loadTranslations = function () {
	if (!es.core) return;
	var coreName = es.core.replace(/\//g, "");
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
		es.loadTranslationsOK = true;
		if (window.opener && window.opener.esOpenerField && es.getSchemaOK) {
			es.drawQuery($("#main"), window.opener.esOpenerField.val());
		}
	}, "json");
};

es.search = function() {
	$("span.right", "#main").data("proc", false);
	es.qryObj = [];
	es.doOneStep($("#main"), es.qryObj);
	var str = "";
	if (es.qryObj.length > 0) {
		str = es.getFTQuery(es.qryObj[0], "");
	}
	if (str) {
		var url = "index.est?name=" + CORE_NAME + "&esAccess=true#oq=" + str;
		window.open(url, "_blank", "width=" + $(window).width() + ", height=" + $(window).height());
	}
};