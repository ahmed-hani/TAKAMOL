if (!es) {
	var es = {};
}

$.datepicker.setDefaults({dateFormat: "yy-mm-dd"}); 

$(document).ready(function() {
	
	//the drop down menu ( open , save / save as.. , Edit)
	$("#qry-div").hide();
    $("#qry-form-options").click(function() {
        $("#qry-div").toggle();
    });
	  
	 
	  //initialize query builder
	es.getSchema(CORE_NAME);
	$("#mainQB").change(es.handleSelectOption);
	
	//$("button, #qry").button();
    $("button", "#win-builder").button();
	$("button", "#qry-div").button();
	$("#selectable").selectable();
	
	
	 if (window.opener && window.opener.location.pathname.indexOf("admin.est") == -1) {
         $("#open , #bt-open").hide();
	 } else {
		 $("#open").click(function(event) {
			es.qryType = "structured";
       		es.list(es.qryType);  
		});
         $("#bt-open").click(function(event) {
         	es.qryType = "esca-simple";
         	es.list(es.qryType);  
		});
	 }
	 
	$("#save").click(function(event) {
		es.save("structured");
	});
	$("#bt-save").click(function(event) {
		es.save("esca-simple");
	});
	$("#qry").click(es.calcFTQuery);
	$("#search").click(es.search);
	
	$("#bt-builder").click(es.loadQueryBuilder);
});

es.showToastMsg = function(txt, msgType) {
	var bgClr;
	var timeToHide;
	if(msgType == "success"){
		bgClr = ES_COLORS[1];
		timeToHide = 3000;
	}
	else{
		bgClr = "#ff4c4c";
		timeToHide = false;
	}
	
	$.toast({
	    //heading: 'info',
	    text: txt,
	    position: 'bottom-right',
	    bgColor: bgClr,
	    hideAfter: timeToHide,
	    loader: false,  
	    stack : 10,
	    showHideTransition: 'slide'	
	});
		
};

es.prepEmptyQuery = function() {
	$("#mainQB").append(es.addFieldDiv({}));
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
    function compare(a, b) {
        if (a.label < b.label)
            return -1;
        if (a.label > b.label)
            return 1;
        return 0;
    }    
    
	var sel = $("<select class='fields' />");
	sel.append("<option value=''></option>");
	sel.append("<optgroup label='" + OPERATORS + "'>"
		+ "<option value='_AND' class='oper'>" + AND_OPER + "</option>"
	    + "<option value='_OR' class='oper'>" + OR_OPER + "</option>"
	    + "</optgroup>");
	
	if (es && es.fields) {
	    var a = [];
	    for (name in es.fields) {
	        if (name.match("_.*_")) continue;
            var field = es.fields[name];
            var label = field.label.trim() || name;
            a.push({name: name, label: label});
	    }
	    a.sort(compare);
	    
		var grp = $("<optgroup label='" + FIELDS + "' />");
		sel.append(grp);
		for (var i = 0; i < a.length; i++) {
		    var name = a[i].name;
			var fn = name;
			var label = a[i].label;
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
	$.get(ES_CONTEXT + "/rest/collections/" + coreName + "/terms?wt=json&terms.fl=" + fn + "&terms.prefix=" + encodeURIComponent(val), function(data) {
		var a = [];
		var terms = data.terms[fn];
		for (var i = 0; i < terms.length; i = i+2) {
			a.push("<option>" + terms[i] + "</option>");
		}
		$("datalist").html("<select>" + a.join("") + "</select>");
	}, "json");
};

es.getSchema = function(coreName) {
	$.get(ES_CONTEXT + "/rest/collections" + coreName + "/schema", function(data) {
		es.coreInfo = data;
		es.getSchemaOK = true;
//		es.loadTranslations();
		es.prepEmptyQuery();
		if (window.opener && window.opener.esOpenerField) {
			es.drawQuery($("#mainQB"), window.opener.esOpenerField.val());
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
	$("span.right", "#mainQB").data("proc", false);
	es.qryObj = [];
	es.doOneStep($("#mainQB"), es.qryObj);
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
	if ($(inp).attr('_type').indexOf('string') > - 1 && !inp.value.startsWith('"') && !inp.value.endsWith('"')) {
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
			if (obj.oper.startsWith("!")) {
				str = "-" + str;
			}
			return str;
		}
	}
};

es.calcFTQuery = function() {
	$("span.right", "#mainQB").data("proc", false);
	es.qryObj = [];
	es.doOneStep($("#mainQB"), es.qryObj);
	var str = "";
	if (es.qryObj.length > 0) {
		str = es.getFTQuery(es.qryObj[0], "");
	}
	$("#calc-query").toggle( "Blind");
	$("#calc-query").html(str);

	return str;
};

es.save = function(_type) {

	var _lastParams = $(window.$query).query('getLatestParams');
	var _filters = $(self.$query).query('getFilters');

	var fq = _lastParams.fq;
	
	var content;
	
	if(_type == "structured")
		content = JSON.stringify(es.calcQuery(), null, 4);
	else
		content = $('#q').val();
		
	var filtrs = JSON.stringify(_filters);
	if (window.opener && window.opener.esOpenerField) {
		window.opener.esOpenerField.val(content);
		window.close();
		return;
	}
	var qryName;
	if(es.queryName == null)
	  qryName = prompt(QUERY_NAME + " ?", "");
    else
      qryName = prompt(QUERY_NAME + " ?", es.queryName);
	
	
	if (qryName) {
		var coreName = es.core.replace(/\//g, "");
		
		var params = {
			dbName: "",
			tableName: coreName,
			queryName: qryName,
			type: _type,
			content: content,
			indexName: coreName,
			filters: filtrs
		};
		var url = ES_CONTEXT + "/rest/query";
		if (es.queryName == qryName) {
			url += "/" + es.queryId + "/save";
		} else {
			url += "/save";
		}
		$.post(url, params, function(data) {
			if (data.type == "error") {
				es.showToastMsg(SERVER_ERROR + "\n" + data.text, "error");
			} else {
				if (data.text == "New Key") {
					es.queryId = data.value;
					es.queryName = qryName;
				}
				es.showToastMsg(QUERY_SAVED , "success");
			}
			console.log(data);
		}, "json");
	}
};

es.list = function(type) {
	$.get(ES_CONTEXT + "/rest/query" + CORE_NAME + "/" + type +"/list", function(data) {
	    var queries;
	    if (data && $.isArray(data)) {
	        queries = data;
	    } else if (data && data.query && $.isArray(data.query)) {
	        queries = data.query;
	    } 
	    if(es.dlg) {
	    	es.dlg.dialog("close");
	    }
		if (queries && queries.length > 0) {
		    /*
		    es.dlg = $("<table style='width: 100%'></table>");
            queries.forEach(function(q) {
                var structured = type == "structured" ? true : false;
                
                if(q.type == type)
                es.dlg.append("<tr><td><a href='#' onclick='es.load("+ q.id  +", "+ structured +");' >" + q.queryName + "</a></td>"
                        + "<td><a href='javascript: es.qryDelete(" + q.id + ")'> <img style='float:right' src='" + ES_CONTEXT + "/icons/icon16/icon_bin.png' /> </a></td></tr");
            });
            es.dlg.dialog({height: 400,width: 570,position: "center", title: type == "structured" ? SAVED_QUERIES : SAVED_QUERIES});
            window.location.hash = '';
            */
            
			es.dlg = $("<ol id='selectable' class='qry-list'>");
			
			queries.forEach(function(q) {
				var structured = type == "structured" ? true : false;
				
				if(q.type == type)
				es.dlg.append("<li class='ui-widget-content'>" +
						"<a href='#' onclick='es.load("+ q.id  +", "+ structured +");' >" + q.queryName 
						+ "</a><a href='javascript: es.qryDelete(" + q.id + ")'> <img style='float:right' src='" 
						+ ES_CONTEXT + "/icons/icon16/icon_bin.png' /> </a></li>");
			});
			es.dlg.dialog({height: 400,width: 570,position: "center", title: SAVED_QUERIES});
			window.location.hash = '';
		}
		else{
			es.showToastMsg(EMPTY_RS , "success");
		}
	}, "json");
};

es.qryDelete = function(id){

	var answer = confirm(CONFIRM_CANCEL);
		if (answer)
		{
		  $.ajax({
			    url: ES_CONTEXT + "/rest/query/" + id,
			    type: 'DELETE',
			    dataType: "json",
			    success: function(result) {
			        if (result == null || result.indexOf("error") == -1) {
                        es.showToastMsg(DELETE_OK , "success"); 
                        es.list(es.qryType);
			        } else {
			            es.showToastMsg(SERVER_ERROR, "error");
			        }
			    }
			});
		}
		else
		{
		  console.log('cancel');
		}

};

es.loadfilters = function(filters){
	$('#filters').filters('refresh', filters);
};

es.loadQueryBuilder = function(filters){
	if(!$.isArray(filters))
		filters =  $(self.$query).query('getFilters');
//		window.location.hash = '#win-builder';
		
	$('#QB-filters').html($('#querybuilderFilterTmpl').tmpl({filters:filters})),
 		$("#win-builder").dialog({
        height : 600,
        width : 900,
        position : "center",
        hide : "puff",
        show : "slide",
        closeOnEscape : false,
        title : "Query Builder",
        modal: false
    });
//		es.dlg.dialog({height: 600,width: 900,position: "center", title: QUERY_LIST});

	//es.search();

};

es.cleanQuery = function(){
	es.queryId = null;
	es.queryName = null;
	
	$('.inprogress-query').empty();
	
	$('#save > span').text('Enregistrer sous');
	
	es.prepEmptyQuery();
	$("#mainQB").change(es.handleSelectOption);
} ,	


es.load = function(id, structured) {
	$.get(ES_CONTEXT + "/rest/query/" + id, function(data) {
		es.dlg.dialog("close");
		
		es.queryId = id;
		es.queryName = data.queryName;
		
		var filtersArray = $.parseJSON(data.filters);

		if(structured == true) {
			es.drawQuery($("#mainQB"), data.content);
			es.loadQueryBuilder(filtersArray);
		}
		else {
			$('#q').val(data.content);
			$("#search-icon").trigger("click");

			}
		
	/*	$('#win-builder > div > .inprogress-query , #search-div > .inprogress-query ')
		.empty().append("  <span>>> </span>"
				+ data.queryName +
				"<a href='javascript: es.cleanQuery()'> X </a>"); */
		
		//$('#bt-save > span , #save > span').text('Enregistrer');
		es.loadfilters(filtersArray);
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

/*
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
			es.drawQuery($("#mainQB"), window.opener.esOpenerField.val());
		}
	}, "json");
};
*/

es.search = function() {
	$("span.right", "#mainQB").data("proc", false);
	es.qryObj = [];
	es.doOneStep($("#mainQB"), es.qryObj);
	var str = "";
	if (es.qryObj.length > 0) {
		str = es.getFTQuery(es.qryObj[0], "");
	}
	if (str) {
		$("#q").val(str);
		$("#search-icon").trigger("click");
	}
};