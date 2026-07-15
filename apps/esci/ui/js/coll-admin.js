var admin = {};  // this is the namesapce which will be used in the admin UI
admin.helper = {}; // a sub namespace form helpers

/**
 * actions that are executed on document loading
 */
$(document).ready(function() {
    $("#fields-table").stickyTableHeaders();
    
	$('#main').tabs({show: function(event, ui) {
//		if (ui.index == 2) {
//			admin.helper.fcts = admin.getSpecificFunctions();
//		}
	}});
	
	$("#error").dialog({autoOpen: false, width: 700, maxHeight: 400, title: "Error Message"});
	$("#error").ajaxError(admin.handleError);
	
	$(".container").show();
	$("button").button();
	$("button").button("enable");
	if (CAN_CREATE != "yes") {
		$("button").button("disable");
		$("#try").button("enable");
	}
	admin.getCores(true);
	$("#import").click(admin.importFields);
	$("#std-fields").click(admin.addStdFields);
	$("#fs-fields").click(admin.addFSFields);
	$("#sp-fields").click(admin.addSPFields);
	$("#web-fields").click(admin.addWebFields);
	$("#ne-fields").click(admin.addNamedEntities);
	$(".col-cb").handleSelections();
	$(".add-btn").click(function(event) {
	    var tagName = event.target.tagName.toLowerCase(); 
	    var btn =  tagName == "img" || tagName == "button" ? event.target : $(event.target).parent("button");
        var tn = $(btn).attr("_table");
		$("#" + tn).addNewRow();
	});
	$(".del-btn").click(function(event) {
	    var tagName = event.target.tagName.toLowerCase(); 
		var btn =  tagName == "img" || tagName == "button" ? event.target : $(event.target).parent("button");
		var tn = $(btn).attr("_table");
		var editMode = $("#" + tn).hasClass("editMode");
		var options = null;
		if (editMode) {
			options = $("#" + tn).data("options"); 
			$("#" + tn).makeNormal();
		}
		$("#" + tn + " tbody tr").each(function (index, tr) {
			if ($("input[type=checkbox]", tr.cells[0]).get(0).checked) {
				$(tr).remove();
			}
		});
		if (editMode) {
			$("#" + tn).makeEditable(options);
		}
	});
	
	$("tbody[id] > tr").live("click", function(event) {
		$(this).siblings().removeClass("selected");
		$(this).addClass("selected");
	});
	

	$(".index-btn").click(admin.doIndex);
	$(".crawl-btn").click(admin.crawl);
	$("#addMissing-btn").click(admin.updateOtherFacetParamsTable);
	
	//create dialog box for index creating
	var name = $( "#name" ),
    allFields = $( [] ).add( name ),
    tips = $( ".validateTips" );
    var btns = {};
    btns[trCreate] = createIndex;
    btns[trCancel] = function() {$(this).dialog( "close" );};
	
	$( "#dialog-form" ).dialog({
        autoOpen: false,
        height: 300,
        width: 550,
        modal: true,
        buttons: btns,
        close: function() {
            allFields.val( "" ).removeClass( "ui-state-error" );
        }
    })
    .keyup(function(e) {
        if (e.keyCode == 13) {
            createIndex();
        }
    });

	
	$( "#dialog-confirm" ).dialog({
	    autoOpen: false,
        resizable: false,
        height:140,
        modal: true,
        buttons: {
	        "Delete": function() {
	            var names= admin.getSelectedCores();
	            $.ajax({url: ES_CONTEXT + "/rest/collections/" + names.join(","), type: "DELETE", success: function(data) {
                    admin.getCores(true);
                }});
                $( this ).dialog( "close" );
            },
            Cancel: function() {
                $( this ).dialog( "close" );
            }
        }
    });

    function createIndex() {
        var bValid = true;
        allFields.removeClass( "ui-state-error" );
    
        bValid = bValid && checkLength( name, "name", 3, 16 );
        
        if ( bValid ) {
            var params = {
            	confName: $("#confName").val(),
                nbrOfShards: $("#nbrOfShards").val(),
                repFactor: $("#repFactor").val()
            };
            $.post(ES_CONTEXT + "/rest/collections/" + name.val(), params, function(data) {
                admin.getCores(false);
                admin.showCoreInfo(name.val());
                $("#dialog-form").dialog( "close" );
            });
        }
    }
	
	function updateTips( t ) {
	    tips
	        .text( t )
	        .addClass( "ui-state-highlight" );
	    setTimeout(function() {
	        tips.removeClass( "ui-state-highlight", 1500 );
	    }, 500 );
	}

	function checkLength( o, n, min, max ) {
	    if ( o.val().length > max || o.val().length < min ) {
	        o.addClass( "ui-state-error" );
	        updateTips( "Length of " + n + " must be between " +
	            min + " and " + max + "." );
	        return false;
	    } else {
	        return true;
	    }
	}
	
	
	
	$("#addIndex").click(function() {
        $( "#dialog-form" ).dialog( "open" );
    });
	
	
	$("#delIndex").click(function() {
	    var names= admin.getSelectedCores();
	    if (names.length>0) {
	       $( "#dialog-confirm" ).dialog( "open" );
         }
    });
	
	
	$("#globalParamsBtn").click(admin.showGlobalParams);
	
	//init save button
    $("#save").click(function(event) {
    	if ($("#mediaConf").is(":visible")) {
    		admin.saveGlobalParams();
    	} else {
        	if (admin.checkLangUsage() && admin.checkDoubledFieldNames()) {
                admin.saveCore();
                admin.saveDataSources();
        	}
    	}
    });
    
    //init cancel button
    $("#cancel").click(function(event) {
    	admin.showCoreInfo(admin.coreId);
    });
    
    //init try button
    $("#try").click(function(event) {
    	var url = window.location.toString();
    	var p = url.indexOf("/coll-admin.est");
    	url = url.substr(0, p) + "/index.est?name=" + es.core + "&esAccess=";
    	window.open(url, "_blank");
    });
    
    //handle dir params change
    $("input, textarea, select", "#dirs-params").change(function(event) {
    	var str = admin.toString("#dirs-params", "\n");
    	var curRow = $("#dirs-table").data("pf").curRow;
    	$($("#dirs-list tr")[curRow]).data("props", str);
    });
    
    // define the "loading.." message handling
    $("#waiting-win").ajaxStart(function() {
        $(this).show();
    });
    $("#waiting-win").ajaxStop(function() {
        $(this).hide();
    });
    
});


admin.coreId;   // selected collection ID

admin.core ={};

// useful components
admin.comps = {
	"{checkbox}" : "<input type='checkbox' />"
};

/**
 * get selected collection names
 */
admin.getSelectedCores = function() {
    var names = [];
    $("#cores-list tr").each(function (index, tr) {
        if (index >0) {
            if ($("input[type=checkbox]", tr.cells[0]).get(0).checked) {
                names.push($("a", tr).html());
            }
        }
    });
    return names;
};

/**
 * get and show existing collections
 * @param displayFirst  if true, display the first collection informations
 */
admin.getCores = function(displayFirst) {
	$.get(ES_CONTEXT + "/rest/solr-config/models", {}, function(data) {
		data.models.forEach(function(model) {
			var opt = $("<option>" + model + "</option>");
			$("#confName").append(opt);
		});
	}, "json");

	$.get(ES_CONTEXT + "/rest/collections", {}, function(data) {
		var tdesc = {
			header : ["{checkbox}", trName, trDirectory],
			rowTmpl : "<tr><td><input type='checkbox' /></td><td><a href='#'>${name}</a></td><td></td></tr>"
		};
		var table = admin.createTable(tdesc, data);
		$("a", table).click(function(event) {
			$("tr", table).removeClass("selected");
			$(event.target).parents("tr").addClass("selected");
			admin.showCoreInfo($(event.target).html());
		});
		
		//display first core
		if (displayFirst) {
			$("tr:nth-child(2)", table).addClass("selected");
    		for (var coreId in data) {
    			admin.showCoreInfo(data[coreId].name);
    			break;
    		}
		}
	}, "json");
	
};

/**
 * create a table to be filled by the previous function
 * @param tableDesc     The table description elements
 * @param data          The data received from the server (collection names)
 */
admin.createTable = function(tableDesc, data) {
	function compare(a, b) {
		if (a.name < b.name)
			return -1;
		if (a.name > b.name)
			return 1;
		return 0;
	}
	
	if (tableDesc.buttons) {
		var buttonsDiv = $("<div class='buttons' />").appendTo("#cores");
		$.each(tableDesc.buttons, function(i, b) {
			var button = $("<button>" + b.label + "</button>").appendTo(buttonsDiv);
			button.click(b.action);
		}); 
	}
	$("#cores-list").empty();
	var table = $("<table border='1'><tr /></table>").appendTo("#cores-list");
	var tr = $("tr", table);
	$.each(tableDesc.header, function(i, label) {
		var html = admin.comps[label] ? admin.comps[label] : label;
		$("<th>" + html + "</th>").appendTo(tr);
	});
	$("input[type=checkbox]", tr).click(admin.table.checkAll);
	if (tableDesc.rowTmpl) {
		data.sort(compare);
		$.tmpl(tableDesc.rowTmpl, data).appendTo(table);
	}
	return table;
};

admin.table = {
	addRow: function() {},
	delRow: function() {},
	checkAll: function(event) {
		var hcb = event.target;
		var th = $(hcb).parent("th");
		var i = th.index();
		$("tr td:nth-child(" + (i + 1) + ") input", $(hcb).parents("table")).each(function(i, inp) {
			inp.checked = hcb.checked;
		});
	}
};

/**
 * show all collection informations / parameters
 * @param coreId        The collection name
 */
admin.showCoreInfo = function(coreId) {
	$("#globalParams").hide();
	$("#main").show();
    $.get(ES_CONTEXT + "/rest/collections/" + coreId + "/schema", function(data) {
        admin.fieldTypes = data.fieldTypes;
    	admin.coreId = coreId;
    	admin.core.schema = data;
        
    	var tbodies = $(".editMode tbody");
    	$(".editMode").makeNormal();
    	$(tbodies).empty();
    	
    	admin.displayConfig();
    	admin.getDataSources();
    	admin.displayFields();
    	admin.displayOtherParams();
        admin.loadAppScript();
        
    }, "json");
    
};

admin.preventDoubleFalse = function(event) {
	var cb = event.target;
	cb.value = cb.checked;
	var td = $(cb).parent("td")[0];
	var ind = td.cellIndex;
	var other;
	if ($(td).parents("table").attr("id") == "fields-table") {
		other = ind == 4 ? $(td).next() : $(td).prev();
	} else {
		other = ind == 3 ? $(td).next() : $(td).prev();
	}
	if (!cb.checked && $(other).text() != "true") {
		$(other).text("true");
	}
};

/**
 * Save the current collection parameters
 */
admin.saveCore = function() {
	//hide the editor on editable tables in order to get values even from current edited cells
	admin.cmds = {};
	
	$(".editMode").hideEditor();
	
	es.languages = admin.core.languages ? admin.core.languages.split(",") : [];  
	
    //update fields
    admin.updateFields();
    
    //update copy fields
    admin.updateCopyFields();
    
    //update es object
    admin.updateObject();
    var js = "es = " + JSON.stringify(es, null, 4) + ";";
    
    //get updated admin.core object  
    var idata = $.toJSON(admin.core);
    
    //get commands string
    var cmds = $.toJSON(admin.cmds);
    
    $.ajax({url: ES_CONTEXT + "/rest/collections/" +  admin.coreId, 
        type: "PUT", 
        contentType: "application/x-www-form-urlencoded; charset=UTF-8", 
        data: {data : idata, js:js, cmds: cmds}, 
        success: function(data) {
            admin.utils.log(data);
            if (data.indexOf("errorMessages") == -1) {
                var ff = admin.prepFieldsHashAndArray();
                admin.fieldsHash = ff.hash;
            }
        }
    });
};

admin.checkLangUsage = function() {
    /*
	var langs = "," + $("#languages").val() + ",";
	var uf = [];
	var map = admin.getFieldMap();
	for (field in map) {
		if (field.substr(0, 5) == "text_" && field.length == 7 || field.substr(0, 11) == "cs_content_" && field.length == 13) {
			var lang = field.substr(field.length - 2);
			if (langs.indexOf("," + lang + ",") == -1) {
				uf.push(field);
			}
		}
	}
	if (uf.length > 0) {
		return confirm("The declared language dependant fields are not consistent with the 'Languages' field in the first tab\n" + uf.join("\n") + "\n\nDo you want to continue ?");
	} else {
		return true;
	}
	*/
	return true;
};

/**
 * Check duplicate field names
 */
admin.checkDoubledFieldNames = function() {
	var map = {};
	var dbl = [];
	var curFields = $("#field-list tr td:nth-child(2)");
	curFields.each(function(index, td) {
		var name = $(td).data("_val") || $(td).text();
		var found = map[name];
		if (found != null) {
			dbl.push(name);
		} else {
			map[name] = index;
		}
	});
	if (dbl.length == 0) {
		return true;
	} else {
		alert("Field names must not be present more than once in Fields tab : " + dbl.join(", "));
		return false;
	}
};

/**
 * Start indexing on a given data source (depending on the clicked button)
 */
admin.doIndex = function(event) {
	admin.utils.log("Start indexing");
	var btn = event.target.tagName.toLowerCase() == "img" ? event.target : $(event.target).parent("img");
	var source = $(btn).attr("_source");
	$.get(ES_CONTEXT + "/rest/collections/" + admin.coreId + "/" + source + "/index", function(data) {
		admin.utils.log(data);
	}, "json");
};

/**
 * Deprecated 
 */
admin.crawl = function(event) {
	admin.utils.log("Start crawling of Web Sources");
	$.get("../../../../rest/admin/" + admin.coreId + "/crawl", function(data) {
		admin.utils.log(data);
	}, "json");
};

//#################################################################################################
//######################################### Utils    ##############################################
//#################################################################################################
admin.utils = {};   // namespace

/**
 * get a clean, trimmed value (from a cell for example)
 * @param obj       A cell object
 */
admin.utils.getString =  function(obj) {
    return $(obj).text().trim();
};

/**
 * get a boolean value from a cell
 */
admin.utils.getBoolean =  function(obj) {
    return (admin.utils.getString(obj) == "true");
};

/**
 * notify the user 
 * @param data      the notification text or object
 */
admin.utils.log = function(data) {
	if (admin.esfctBackup) {
		eval(admin.esfctBackup);
	}
	var a = $.isArray(data) ? data : [data];
	var div = $("<div/>");
	$(a).each(function(index, obj) {
		if (typeof obj == "string") {
		    if (obj.indexOf("errorMessages") > - 1) {
		        var jsObj = eval(data);
		        jsObj.forEach(function(errObj) {
		            errObj.errorMessages.forEach(function(str) {
	                    $(div).append("<div _type='1'>Error : " + str + "</div>");
	                });
		        });
		    } else {
	            $(div).append("<div _type='1'>" + obj + "</div>");
		    }
		} else {
			$(div).append("<div _type='" + obj.msgType + "'>" + obj.msgText + "</div>");
		}
	});
	humanMsg.displayMsg($(div).html());
};

/**
 * Show errors in a dialog box
 */
admin.handleError = function(event, xhr, settings, exception) {
	$("#error-status").text(xhr.status + " : " + xhr.statusText + ". Exception : " + exception);
	$("#error-text").text("Server Error");
	$("#error-html").html(xhr.responseText);
	$("#error").dialog("open");
};

//#################################################################################################
//######################################### Config      ###########################################
//#################################################################################################

admin.displayConfig =  function() {
//	admin.setProperty("languages", "admin.core['languages']");
};

/**
 * set an object value from the javascript object
 * @param id        The element identifier
 * @param jsonPath  The json path
 */
admin.setProperty =  function(id, jsonPath) {
    var inputObj= null;
    if (id) {
        inputObj = $("#" + id);
    }
   
    var property = eval(jsonPath);
    
    
    if (typeof(property) == 'boolean') {
        if (!inputObj) {
            inputObj = $("<input type=\"checkbox\"></input>");
        }
        inputObj.data("jsonPath", jsonPath)
        .click(function(event){
            eval($(this).data("jsonPath") + "=" + $(this).get(0).checked);
        });
        if (property!= null && property!= undefined) {
        	inputObj.get(0).checked = property;
        }
    }
    else {
        if (!inputObj) {
            inputObj = $("<input type=\"text\"></input>");
        }
        inputObj.data("jsonPath", jsonPath)
        .blur(function(event){
            var val = $(this).val();
            if (!parseInt(val) || $(this).attr("_jsonType") == "string" ) {
                val = "'" + val + "'";
            }
            if (val === "") {
            	val = "''";
            }
            
            eval($(this).data("jsonPath") + "=" + val);
        })
        .val(property);
    }
    return inputObj;
};

/**
 * create a cell in a table
 * @param jsonPath      The json path
 */
admin.createCell =  function(jsonPath) {
    var propertyValue = eval(jsonPath);
    
    var cell = $("<td>" + propertyValue + "</td>")
    	.data("jsonPath", jsonPath);
    
    return cell;
};

//#################################################################################################
//######################################### Data Sources ##########################################
//#################################################################################################

/**
 * get datasources from the server
 */
admin.getDataSources = function() {
	$.get(ES_CONTEXT + "/rest/collections/" + admin.coreId + "/ds", function(data) {
		admin.displayDBSources(data);
		admin.buildDBHelper(data);
		admin.helper.indexerCodes = data.indexerCodes;
		admin.helper.fsIndexerCodes = data.fsIndexerCodes;
		var typesInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.dbSources});
		var indCodesInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.indexerCodes});
		$("#tables-table").makeEditable({firstCol: 1, comps: {1: typesInp, 2: indCodesInp, 3: "checkbox", 4: "checkbox", 5: "checkbox"}, emptyValue: ""});
		
		admin.displayFSSources(data);
		var fsIndCodesInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.fsIndexerCodes});
		$("#dirs-table").makeEditable({
			firstCol : 1,
			comps : {
				4 : fsIndCodesInp,
				6 : "checkbox"
			},
			onRowChange : admin.handleDirChange,
			afterDeleteRow : admin.handleDirChange
		});
		
		/*
		admin.displaySPSources(data);
		$("#spsites-table").makeEditable({firstCol: 1});

		admin.displayWebSources(data);
		$("#websites-table").makeEditable({firstCol: 1});
		*/
	}, "json");
};

/**
 * display the database sources 
 * @param data      The data object returned by the server
 */
admin.displayDBSources = function(data) {
	$(data.relatedDBSources).each(function(i, obj) {
		$("#tables-table").addNewRow({values: {1: obj.db + " - " + obj.tbl, 2: obj.indCode, 3: obj.incDoc, 4: obj.annots, 5: obj.entities}});
	});
};

/**
 * build an auto-complete helper for database sources
 * @param data      The data object returned by the server
 */
admin.buildDBHelper = function(data) {
	var a = [];
	$(data.allDBSources).each(function(i, obj) {
		var value = obj.db + " - " + obj.tbl;
		var label = obj.db + " - " + obj.tbl + " [" + obj.desc + "]";
		a.push({label: label, value: value});
	});
	admin.helper.dbSources = a;
};

/**
 * display the file system sources 
 * @param data      The data object returned by the server
 */
admin.displayFSSources = function(data) {
	$(data.fsSources).each(function(i, obj) {
		$("#dirs-table").addNewRow({values: {1: obj.path, 2: obj.desc, 3: obj.ext, 4: obj.alias, 5: obj.delay, 6: obj.entities}, data: {props: obj.params}});
	});
};

/*
admin.displaySPSources = function(data) {
	$(data.spSources).each(function(i, obj) {
		$("#spsites-table").addNewRow({values: {1: obj.site, 2: obj.realm, 3: obj.library, 4: obj.user, 5: obj.pw}});
	});
};

admin.displayWebSources = function(data) {
	$(data.webSources).each(function(i, obj) {
		$("#websites-table").addNewRow({values: {1: obj.site, 2: obj.title, 3: obj.dest, 4: obj.topn, 5: obj.depth, 6: obj.threads}});
	});
};
*/

/**
 * save datasources
 */
admin.saveDataSources = function() {
	$(".editMode").hideEditor();
	var data = {};
	var obj = $("#tables-table").getData({firstCol: 1});
	data.dbSources = [];
	$(obj["tables-table"].rows).each(function(i, row) {
		var parts = row.cols[0].split(" - ");
		data.dbSources.push({db: parts[0], tbl: parts[1], indCode: row.cols[1], incDoc: row.cols[2], annots: row.cols[3], entities: row.cols[4]});
	});

	data.fsSources = [];
	var obj = $("#dirs-table").getData({firstCol: 1});
	$(obj["dirs-table"].rows).each(function(i, row) {
		var params = $("#dirs-list tr:nth-child(" + i + 1 + ")").data("props") || "";
		data.fsSources.push({path: row.cols[0], desc: row.cols[1], ext: row.cols[2], alias: row.cols[3], delay: row.cols[4], entities: row.cols[5], params: params});
	});

	/*
	data.spSources = [];
	var obj = $("#spsites-table").getData({firstCol: 1});
	$(obj["spsites-table"].rows).each(function(i, row) {
		data.spSources.push({site: row.cols[0], realm: row.cols[1], library: row.cols[2], user: row.cols[3], pw: row.cols[4]});
	});

	data.webSources = [];
	var obj = $("#websites-table").getData({firstCol: 1});
	$(obj["websites-table"].rows).each(function(i, row) {
		data.webSources.push({site: row.cols[0], title: row.cols[1], dest: row.cols[2], topn: row.cols[3], depth: row.cols[4], threads: row.cols[5]});
	});
	*/
	
	var json = $.toJSON(data);
	
	$.ajax({
	    url: ES_CONTEXT + "/rest/collections/" + admin.coreId + "/ds", 
	    type: "PUT", 
	    contentType: "application/x-www-form-urlencoded; charset=UTF-8", 
	    data: {json: json}, 
	    success: function(resp) {
	        admin.utils.log(resp);
	    }
	});
	
};


//#################################################################################################
//######################################### Fields ################################################
//#################################################################################################
    
/**
 * display the fields of the selected collection 
 */
admin.displayFields =  function() {
    admin.fieldsHash = {};
    $("#field-list").empty();
    
    $(admin.core.schema.fields).each(function(index, f) {
    	admin.addNewField(index, f.name, f.label, f.type, f, null, true);
    	admin.fieldsHash[f.name] = f;
    });

    var typesInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.fieldTypes});
    var fctsInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.availableFcts});
	var modes = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.facetModes});
    var cb = $("<input type='checkbox' />").click(admin.preventDoubleFalse);
    $("#fields-table").makeEditable({
        firstCol : 1,
        comps : {3: typesInp, 4: cb, 5: cb, 6: "checkbox", 8: "checkbox", 9: "checkbox", 10: "checkbox", 11: fctsInp, 12: modes}
    });

    /** 
     * Handle the consistency between "stored" and other attributes. 
     * If one of these attributes (list mode, doc mode, highlight) is checked, stored bust be checked also
     * Concerned cells are 
     * cell n°8 :Doc Mode / cell n°9:List Mode / cell n° Highlight / cell n°5: Stored .
     **/
    

    $("#field-list").click(function(event) {
        var me = $(event.target).is('input') ? event.target : null;
        if (!me) return;

        var td = $(me).parent();
        var curCellIndex = td[0].cellIndex;
        var row = td.closest('tr')[0];
        if (curCellIndex >= 8 && curCellIndex <= 10) {
            if ($(me).attr('value') != "true") {
                var storedCell = $(row.cells[5]);
                if ($(storedCell).text() == "false") {
                    $(storedCell).text("true");
                    humanMsg.displayMsg(trStoredAutoChecked);
                }
            }
        } else if (curCellIndex == 5) {
            if ($(me).attr('value') == "false") {
                var listModeCell = $(row.cells[8]);
                listModeCell.text("");
                var docModeCell = $(row.cells[9]);
                docModeCell.text("");
                var hlightCell = $(row.cells[10]);
                hlightCell.text("");
            }
        }
    });
       
};

/**
 * handle the add new field action
 */
admin.addNewField = function(index, name, title, type, f, map, loadTime) {
	if (map && map[name] != null) {
		var p = map[name] + 1;
		$("#field-list tr:nth-child(" + p + ")").addClass("dbl-field");
		return;
	}
	var options = {
		values: {
			1: name,
			2: title,
			3: type,
			4: f.indexed,
			5: f.stored,
			6: f.multiValued || f.multivalued,
			7: (f["default"] || "")
		}
	};
	if (!loadTime) {
		options.cls = "new-field";
	}
	/*
    var hiddenFields = ",DBName,TableName,_root_,_version_,";
    if (hiddenFields.indexOf(name) > -1 || name.substr(0, 3) == "cs_") {
	    options.cls = "hidden";
	}
	*/
	
	$("#fields-table").addNewRow(options);
};

/**
 * add common fields to the field list
 */
admin.addCommonFields = function(map) {
	admin.addNewField(-1, "id", "Identifier", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "cs_type", "Content Type", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "cs_lang", "Language", "string", {indexed: true, stored: true, multivalued: true}, map);
	$.each($("#languages").val().split(","), function(index, lang) {
		admin.addNewField(-1, "cs_content_" + lang, "Text", "text_" + lang.toLowerCase(), {indexed: true, stored: false, multivalued: true}, map);
	});
};

/**
 * add text fields
 */
admin.addTextFields = function(map) {
	admin.addNewField(-1, "text", "Text", "text", {indexed: true, stored: true, multivalued: true}, map);
	$.each($("#languages").val().split(","), function(index, lang) {
		admin.addNewField(-1, "text_" + lang, "Text", "text_" + lang.toLowerCase(), {indexed: true, stored: true, multivalued: true}, map);
	});
};

/**
 * add standard fields
 */
admin.addStdFields = function() {
	$("#fields-table tr").removeClass("new-field").removeClass("dbl-field");
	var map = admin.getFieldMap();
	admin.addCommonFields(map);
	admin.addNewField(-1, "cs_annots", "Annotations", "text_fr", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "cs_docs", "Documents", "text_fr", {indexed: true, stored: true, multivalued: true}, map);
};

/**
 * add file system fields
 */
admin.addFSFields = function() {
	$("#fields-table tr").removeClass("new-field").removeClass("dbl-field");
	var map = admin.getFieldMap();
	admin.addCommonFields(map);
	admin.addNewField(-1, "fileName", "File Name", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "fileType", "File Type", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "fileSize", "File Size", "int", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "folder", "Folder", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "folderPath", "Folder Path", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "parent", "Parent", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "cs_modified", "Modified", "date", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "lastModified", "Modif. Date", "date", {indexed: true, stored: true, multivalued: false}, map);
	admin.addTextFields(map);
};

/**
 * add sharepoint fields
 */
admin.addSPFields = function() {
	$("#fields-table tr").removeClass("new-field").removeClass("dbl-field");
	var map = admin.getFieldMap();
	admin.addCommonFields(map);
	admin.addNewField(-1, "cs_site", "Site", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "cs_library", "Library", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addTextFields(map);
};

/**
 * add web pages fields
 */
admin.addWebFields = function() {
	$("#fields-table tr").removeClass("new-field").removeClass("dbl-field");
	var map = admin.getFieldMap();
	admin.addCommonFields(map);
	admin.addNewField(-1, "cs_site", "Site", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "cs_library", "Library", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "page_html", "Page Html", "text", {indexed: false, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "crawler", "Crawler", "string", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "url", "URL", "text", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "title", "Title", "text", {indexed: true, stored: true, multivalued: false}, map);
	admin.addNewField(-1, "cs_modified", "Modified", "date", {indexed: true, stored: true, multivalued: false}, map);
	admin.addTextFields(map);
};

/**
 * add essential names entities fields
 */
admin.addNamedEntities = function() {
	$("#fields-table tr").removeClass("new-field").removeClass("dbl-field");
	var map = admin.getFieldMap();
	admin.addNewField(-1, "NE_ORGANISATION", "Organisation", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_PERSON", "Person", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_LOCATION", "Location", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_NATIONALITY", "Nationality", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_TITLE", "Title", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_EMAIL", "E-Mail", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_URL", "URL", "string", {indexed: true, stored: true, multivalued: true}, map);
	admin.addNewField(-1, "NE_DATE", "Date / Time", "string", {indexed: true, stored: true, multivalued: true}, map);
};

/**
 * prepare and return all fields in an array and a hash object from the fields html table
 */
admin.prepFieldsHashAndArray = function() {
    var a = [];
    var h = {};
    $("#field-list tr").each(function (index, tr) {
        var field = {};
        var cells = tr.cells;
        
        field.name = admin.utils.getString(cells[1]);
        if (field.name) {
            field.type = admin.utils.getString(cells[3]);
            field.indexed = admin.utils.getBoolean(cells[4]);
            field.stored =  admin.utils.getBoolean(cells[5]);
            field.multiValued = admin.utils.getBoolean(cells[6]);
            field["default"] = admin.utils.getString(cells[7]);
            a.push(field);
            h[field.name] = field;
        }
    });
    return {arr: a, hash: h};
};

/**
 * update fields
 */
admin.updateFields = function() {
    $("#fields-table").hideEditor();
    
    // get all fields
    var ff = admin.prepFieldsHashAndArray();
    var a = ff.arr;
    var h = ff.hash;
    
    // find new fields and fields to replace
    a.forEach(function(field) {
    	var obj = admin.fieldsHash[field.name];
    	if (obj) {
    	    obj.indexed = obj.indexed || false;
    	    obj.stored = obj.stored || false;
            obj.multiValued = obj.multiValued || false;
            obj["default"] = obj["default"] || "";
    		if (obj.type != field.type || obj.indexed != field.indexed || obj.stored != field.stored || 
    			obj.multiValued != field.multiValued || obj["default"] != field["default"]) {
                if (field["default"] == "") {
                    delete field["default"]; 
                }
        		admin.addCmd("replace-field", field);
    		}
    	} else {
    	    if (field["default"] == "") {
    	        delete field["default"]; 
    	    }
    		admin.addCmd("add-field", field);
    	}
    });
    
    // find fields to delete
    admin.core.schema.fields.forEach(function(obj) {
    	var field = h[obj.name];
    	if (!field) {
    		admin.addCmd("delete-field", {name: obj.name});
    	}
    });
    
    // update the current object
    admin.core.schema.fields = a;

};


//#################################################################################################
//######################################### Other params ##########################################
//#################################################################################################
/**
 * display other params tab
 */
admin.displayOtherParams =  function() {
	admin.displayCopyFields();
};

/**
 * display copy fields
 */
admin.displayCopyFields =  function() {
    $("#copyFields-list").empty();
    
    $(admin.core.schema.copyFields).each(function(index, f) {
        $("<tr><td><input type=\"checkbox\"></input></td>" +
                "<td>" + f.source + "</td>" +
                "<td>" + f.dest + "</td>" +
                "</tr>")
        .data("copyField", f)
        .data("jsonPath", "admin.core['schema']['copyFields'][" + index + "]")
        .appendTo("#copyFields-list")
        .click(function(event) {
            //admin.displayFieldType(event, $(this).data("fieldDynamic"), $(this).data("jsonPath"))
        });
    });
    
    var namesInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.fieldNames});
    $("#copyFields-table").makeEditable({
        firstCol : 1,
        comps: {1: namesInp, 2: namesInp}
    });
};

/**
 * update copy fields
 */
admin.updateCopyFields = function() {
    $("#copyFields-table").hideEditor();
    
    // get copy fields array
    var a = [];
    $("#copyFields-list tr").each(function (index, tr) {
        var cfield = {};
        var cells = tr.cells;
        cfield.source = admin.utils.getString(cells[1]);
        cfield.dest = admin.utils.getString(cells[2]);
        if (cfield.source && cfield.dest) {
            a.push(cfield);
        }
    });
    
    // find new copy fields
    a.forEach(function(cfield) {
        var found = false;
        admin.core.schema.copyFields.forEach(function(obj) {
        	if (obj.source == cfield.source && obj.dest == cfield.dest) {
        		found = true;
        		return;
        	}
        });
        if (!found) {
        	admin.addCmd("add-copy-field", cfield);
        }
    });
    
    // find copy fields to delete
    admin.core.schema.copyFields.forEach(function(obj) {
    	var found = false;
    	a.forEach(function(cfield) {
        	if (obj.source == cfield.source && obj.dest == cfield.dest) {
        		found = true;
        		return;
        	}
    	});
        if (!found) {
        	admin.addCmd("delete-copy-field", obj);
        }
    });
    
    // update the current object
    admin.core.schema.copyFields = a;

};


//#################################################################################################
//######################################### Import Fields##########################################
//#################################################################################################

/**
 * import fields from declared tables
 */
admin.importFields = function(event) {
	$.get(ES_CONTEXT + "/rest/collections/" + admin.coreId + "/impfields", function(data) {
    	admin.displayImportedFields(data);
    }, "json");
};

/**
 * fill the field map (it will be used by helpers)
 */
admin.getFieldMap = function() {
    var map = {};
    var curFields = $("#field-list tr td:nth-child(2)");
    curFields.each(function(index, td) {
        var name = $(td).data("_val") || $(td).text();
        map[name] = index;
    });
    return map;
};

/**
 * display imported fields
 */
admin.displayImportedFields = function(data) {
    var map = admin.getFieldMap();
    $(data).each(function(index, f) {
        if (map[f.name] == null) {
            admin.addNewField(index, f.name, f.label, f.type, f);
        }
    });
};


//#################################################################################################
//######################################### Load App Script #######################################
//#################################################################################################

/**
 * load the specific collection script
 */
admin.loadAppScript = function() {
	$("[_struct] [_id]").val("");
	$("#sort-list").empty();
	$("#action-list").empty();
	$("#dynTree-list").empty();
	$("#facet-range-list").empty();
	$("#queryset-list").empty();
	$("#query-list").empty();
	$("#pivot-list").empty();
	$("#motions-list").empty();
	$("#sf-fields-list").empty();
	$("#criteria-list").empty();
	$("#ofp-list").empty();
	
    $.get("../js/" + admin.coreId + "-esfct.js?charset=utf-8&escaScript=" + admin.coreId, function(data) {
        esfct = {};
        eval(data);
        admin.helper.fcts = admin.getSpecificFunctions();
    });
    $.get("../js/" + admin.coreId + ".js?charset=utf-8&escaScript=" + admin.coreId, function(data) {
    	es = {};
    	eval(data);
    	var map = admin.getFieldMap();
    	var lines = $("#field-list tr");
    	for (name in es.fields) {
    		var field = es.fields[name];
    		var ind = map[name];
    		if (ind != null) {
        		var cells = $("td", lines[ind]);
        		if (field.label) {
        			$(cells[2]).text(field.label);
        		}
        		var listMode = field.res ? "true" : "";
        		$(cells[8]).text(listMode);
        		var docMode = ("," + es.docFields + ",").indexOf("," + name + ",") > -1 ? "true" : "";
        		$(cells[9]).text(docMode);
        		var hlFields = ("," + es.hlFields + ",").indexOf("," + name + ",") > -1 ? "true" : "";
        		$(cells[10]).text(hlFields);
        		var link = "";
        		if (field.link) {
        			if (typeof field.link == "function") {
        				link = field.link.name;
        			} else {
        				link = field.link;
        			}
        		}
        		$(cells[11]).text(link);
    		}
    	}
        admin.displayAppParams(map, lines);
        admin.displayOtherFacetParams();
    }, "script");
    
};


admin.getObj = function(struct, id) {
	if (!es) return null;
	var objs = struct.split(".");
	var obj = es;
	if (objs.length > 1) {
		for (var i = 1; i < objs.length; i++) {
			obj = obj[objs[i]];
		}
	}
	return obj ? obj[id] : "";
};

/**
 * display application params
 */
admin.displayAppParams = function(map, lines) {
	
	$("[_struct]").each(function(index, fs) {
		$("[_id]", fs).each(function(ind, elt) {
			var struct = $(elt).attr("_spec") || $(fs).attr("_struct");
			var id = $(elt).attr("_id");
			var value = admin.getObj(struct, id);
			if (value == null) {
				value = "";
			}
			$(elt).val(value);
		});
	});
	
	for (field in es.facets.fields) {
		if (field != "_param") {
			var mode = es.facets.fields[field].mode || "pie";
    		var ind = map[field];
    		if (ind != null) {
        		var cells = $("td", lines[ind]);
        		$(cells[12]).text(mode);
    		}
		}
	}
	
	if (es.sort == null) {
		es.sort = {};
	}
	$("#defaultSortFields").val(es.sort.defaultFields || "");
	$("#sortFieldSel").attr("checked", es.sort.fieldSelection == null ? false : es.sort.fieldSelection);
	if (es.sort.predefined) {
		$(es.sort.predefined).each(function(i, item) {
			$("#sort-list").append("<tr><td>" + item.label + "</td><td>" + item.fields + "</td></tr>");
		});
	}
	
	if (es.actions == null) {
		es.actions = [];
	}
	for (key in es.actions) {
		var action = es.actions[key];
		$("#action-list").append("<tr><td>" + action.title + "</td><td>" + action.type + "</td><td>" 
				+ action.text + "</td><td>" + action.target + "</td></tr>");
	}

	for (key in es.facets.dynTree) {
		var dynTree = es.facets.dynTree[key];
		$("#dynTree-list").append("<tr><td>" + dynTree.label + "</td><td>" + dynTree.fields + "</td></tr>");
	}

	for (field in es.facets.ranges) {
		if (field != "_param") {
			var pars = es.facets.ranges[field];
			var valTitleStr = pars.valTitle ? pars.valTitle.toString() : "";
			//var order = $.inArray("ranges." + field, es.facets.used) + 1;
			$("#facet-range-list").append("<tr><td>" + field + "</td><td>" + pars.title + "</td><td>" + pars["facet.range.start"] + "</td><td>" 
					+ pars["facet.range.end"] + "</td><td>" + pars["facet.range.gap"] + "</td><td>"  + (pars.mode || "bar") + "</td><td>"+ valTitleStr + "</td></tr>");
		}
	}
    var namesInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.fieldNames});
	var modes = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.facetModes});
    
	var sortFieldsAutoCompObj = {
			minLength : 0,
			source : function(req, resp) {
				resp($.ui.autocomplete.filter(admin.helper.sortFields(), extractLast(req.term)));
			},
			focus : function() {
				return false;
			},
			select: function(event, ui) {
				var terms = split(this.value);
				terms.pop();
				terms.push(ui.item.value);
				terms.push( "" );
				this.value = terms.join(", ");
				return false;
			}			
		};
	
	var sortInp = $("<input type='text' />").autocomplete(sortFieldsAutoCompObj);
	
    
	$("input[_helper=field]").autocomplete({minLength: 0, source: admin.helper.fieldNames});
	
	function split( val ) {
		return val.split( /,\s*/ );
	}	
	function extractLast( term ) {
		return split( term ).pop();
	}
	
	$("input[_helper=multi-field]")
		.autocomplete({
			minLength : 0,
			source : function(req, resp) {
				resp($.ui.autocomplete.filter(admin.helper.fieldNames(), extractLast(req.term)));
			},
			focus : function() {
				return false;
			},
			select: function(event, ui) {
				var terms = split(this.value);
				terms.pop();
				terms.push(ui.item.value);
				terms.push( "" );
				this.value = terms.join(", ");
				return false;
			}			
		});
	
	$("input[_helper=sortFields]").autocomplete(sortFieldsAutoCompObj);
	
	$("#sort-table").makeEditable({comps: {1: sortInp}});
	
	var actionTypes = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.actionTypes});
	var urlComp = $("<input type='text' title='" + trVariablesHelp + "' />");
	var actionTargets = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.actionTargets});
	$("#action-table").makeEditable({comps: {1: actionTypes, 2: urlComp, 3: actionTargets}});

	$("#dynTree-table").makeEditable({comps: {0: "",1: ""}});
	$("#facet-range-table").makeEditable({comps: {0: namesInp, 5: modes, 6: "textarea"}});
	
	for (qs in es.facets.querySets) {
		if (qs != "_param") {
			//var order = $.inArray("querySets." + field, es.facets.used) + 1;
			var pars = es.facets.querySets[qs];
			var row = $("<tr><td>" + qs + "</td><td>" + pars.title + "</td><td>" + (pars.mode || "pie") + "</td></tr>");
			$(row).data("queries", pars.queries);
			$("#queryset-list").append(row);
		}
	}
	var modes = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.facetModes});
	$("#queryset-table").makeEditable({
		comps: {2: modes},
		emptyValue: "",
		onRowChange: function(from, to) {
			$("#query-table").makeNormal();
			$("#query-list").empty();
			var queries = $($("#queryset-list").get(0).rows[to]).data("queries");
			if (queries) {
				$(queries).each(function(index, qr) {
					$("#query-list").append("<tr><td>" + qr.title + "</td><td>" + qr.q + "</td></tr>");
				});
			}
			$("#query-table").makeEditable({
				onChange: admin.handleQueryChange,
				afterDeleteRow : admin.handleQueryChange
			});
		}
	});

	for (pivot in es.pivots) {
		if (pivot != "_params") {
			var props = es.pivots[pivot];
			var fields = props.fields.split(",");
			$("#pivot-list").append("<tr><td>" + pivot + "</td><td>" + props.title + "</td><td>" + fields[0] + "</td><td>" + fields[1] + "</td></tr>");
		}
	}
	
	for (motion in es.motions) {
		var props = es.motions[motion];
		$("#motions-list").append("<tr><td>" + motion + "</td><td>" + props.title + "</td><td>" + props.xaxis + "</td><td>" + props.yaxis + "</td><td>" + props.facet + "</td><td>" + props.date + "</td><td>" + props.nbPeriods + "</td><td>" + props.gap + "</td></tr>");
	}
	var facetsInp = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.facetNames});
	$("#pivot-table").makeEditable({comps: {2: facetsInp, 3: facetsInp}});
    var namesInp2 = $("<input type='text' />").autocomplete({minLength: 0, source: admin.helper.fieldNames});
	$("#motions-table").makeEditable({comps: {2: namesInp2, 3: namesInp2, 4: namesInp2, 5: namesInp2}});
	
	if (es.staticFilters) {
		$(es.staticFilters).each(function (index, obj) {
			var min = obj.min == null ? "" : obj.min;
			var max = obj.max == null ? "" : obj.max;
			var str = "<tr><td>" + obj.field + "</td><td>" + obj.label + "</td><td>" + obj.type + "</td><td>" + min + "</td><td>" + max + "</td></tr>";
			var row = $(str).data("props", obj);
			$("#sf-fields-list").append(row);
		});
	}
	$("#sf-fields-table").makeEditable({onRowChange: admin.handleSFCriterias, onChange: admin.handleSFChange});
};

/**
 * display other facet parameters
 */
admin.displayOtherFacetParams = function() {
	$(es.facets.used).each(function(index, obj) {
		var parts = obj.split(".");
		var type = parts[0];
		var name = parts[1];
		admin.addOFPRow(type, name);
	});
	if ($.browser.msie) {
		$("#ofp-table").tableDnD();
	} else {
		$("#ofp-list").sortable();
	}
};

/**
 * get a cell value
 */
admin.getCellValue = function(cell) {
	return $(cell).data("_val") || $(cell).text();
};

/**
 * handle query table change (for queryset facets)
 */
admin.handleQueryChange = function() {
	var q = [];
	$("#query-list tr").each(function(index, tr) {
		q.push({title: admin.getCellValue(tr.cells[0]), q: admin.getCellValue(tr.cells[1])});
	});
	var qsCurRow = $("#queryset-table").data("pf").curRow;
	$($("#queryset-list tr")[qsCurRow]).data("queries", q);
};

/**
 * handle static filters table change
 * @param td        the cell element
 * @param oldValue  the old value
 * @param newValue  the new value
 */
admin.handleSFChange = function(td, oldValue, value) {
	var propNames = ["field", "label", "type", "min", "max"];
	var name = propNames[td.cellIndex];
	var row = $(td).parent();
	var props = $(row).data("props");
	props[name] = value;
	$(row).data("props", props);
	if (td.cellIndex == 2 && oldValue != value) {
		var r = row[0].rowIndex - 1;
		admin.handleSFCriterias(r, r);
	}
};

/**
 * handle the table containing the static filters criterias
 */
admin.handleSFCriterias = function(from, to) {
	$("#criterias-table").hide();
	$("#criterias-list").empty();
	$("#criteria-div").hide();
	$("#criteria-ta").val("");
	var row = $("#sf-fields-list").get(0).rows[to];
	var props = $(row).data("props");
	if (!props) {
		props = {
			type: "range",
			criteria: ""
		};
		$(row).data("props", props);
	}
	
	if (props.type == "time") {
		$("#criterias-table").makeNormal();
		$("#criterias-table").show();
		$(props.criterias).each(function(index, obj) {
			$("#criterias-list").append("<tr><td>" + obj.label + "</td><td>" + obj.criteria + "</td></tr>");
		});
		$("#criterias-table").makeEditable({
			onChange: function() {
				var q = [];
				$("#criterias-list tr").each(function(index, tr) {
					q.push({label: admin.getCellValue(tr.cells[0]), criteria: admin.getCellValue(tr.cells[1])});
				});
				var qsCurRow = $("#sf-fields-table").data("pf").curRow;
				var props = $($("#sf-fields-list tr")[qsCurRow]).data("props"); 
				props.criterias = q;
			}
		});
	} else {
		$("#criteria-div").show();
		var crit = typeof props.criteria == "function" ? props.criteria.toString() : props.criteria || "";
		$("#criteria-ta").val(crit);
		$("#criteria-ta").unbind();
		$("#criteria-ta").change(function() {
			var qsCurRow = $("#sf-fields-table").data("pf").curRow;
			var props = $($("#sf-fields-list tr")[qsCurRow]).data("props"); 
			var text = $("#criteria-ta").val();
			if (text.substr(0, 8) == "function") {
				props.criteria = eval(text);
			} else {
				props.criteria = text;
			}
		});
	}
};


//#################################################################################################
//######################################### Save App Script #######################################
//#################################################################################################
/**
 * a utility function used to set unitary values in the collection javascript object
 * @param struct        the data structure information
 * @param id            the element id
 * @param value         the element value
 */
admin.setObj = function(struct, id, value) {
	if (!es) return null;
	var objs = struct.split(".");
	var obj = es;
	if (objs.length > 1) {
		for (var i = 1; i < objs.length; i++) {
			var parent = obj;
			obj = obj[objs[i]];
			if (obj == null) {
				parent[objs[i]] = {};
				obj = parent[objs[i]];
			}
		}
	}
	obj[id] = value;
};

/**
 * update the collection javascript object from the ui elements
 */
admin.updateObject = function() {
	es.core = "/" + admin.coreId;
	
	$(".editMode").each(function() {
		$(this).data("updateCurrentCell")();
	});
	
	var availSortFields = [];
	es.fields = {};
	$("#field-list tr").each(function (index, tr) {
		var cells = tr.cells;
		var field = $(cells[1]).text();
		es.fields[field] = {};
		es.fields[field].label = $(cells[2]).text();
		var type = $(cells[3]).text();
		var mv = $(cells[6]).text();
		var res = $(cells[8]).text().trim();
		var doc = $(cells[9]).text().trim();
		var hl = $(cells[10]).text().trim();
		
		if ((res && res != "false") && (!mv || mv == "false") && type.indexOf("text") == -1) {
			availSortFields.push({label: $(cells[2]).text(), fields: field});
		}
		
		if (res && res != "false") {
			es.fields[field].res = true;
		}
		if (doc && doc != "false") {
			es.fields[field].doc = true;
		}
		if (hl && hl != "false") {
			es.fields[field].hl = true;
		}
		if ($(cells[11]).text().trim()) {
			es.fields[field].link = $(cells[11]).text().trim();
		}
	});
	
	$("[_struct]").each(function(index, fs) {
		$("[_id]", fs).each(function(ind, elt) {
			var struct = $(elt).attr("_spec") || $(fs).attr("_struct");
			var id = $(elt).attr("_id");
			admin.setObj(struct, id, $(elt).val());
		});
	});
	
	if (!es.facets) {
		es.facets = {};
	}
	es.facets.fields = {"_param" : "facet.field"};
	$("#field-list tr").each(function(index, tr) {
		var cells = tr.cells;
		if ($(cells[12]).text().trim()) {
			es.facets.fields[$(cells[1]).text()] = {title: $(tr.cells[2]).text(), mode: $(tr.cells[12]).text()};
		}
	});
	
	es.sort = {};
	es.sort.defaultFields = $("#defaultSortFields").val();
	es.sort.fieldSelection = $("#sortFieldSel").is(':checked'); 
	es.sort.predefined = $("#sort-table").getData({colNames: ["label", "fields"]})["sort-table"].rows;
	es.sort.availSortFields = availSortFields;
	
	es.actions = $("#action-table").getData({colNames: ["title", "type", "text", "target"]})["action-table"].rows;
	
	es.facets.dynTree = $("#dynTree-table").getData({colNames: ["label", "fields"]})["dynTree-table"].rows;
	
	$("#facet-range-table").hideEditor();
	es.facets.ranges = {"_param" : "facet.range"};
	$("#facet-range-list tr").each(function(index, tr) {
		var cells = tr.cells;
		var name = admin.utils.getString(cells[0]);
		if (name) {
			es.facets.ranges[name] = {
				"title" : admin.utils.getString(cells[1]),
				"mode" : admin.utils.getString(cells[5]),
				"facet.range.start" : admin.utils.getString(cells[2]),
				"facet.range.end" : admin.utils.getString(cells[3]),
				"facet.range.gap" : admin.utils.getString(cells[4]),
				valTitle : admin.utils.getString(cells[6])
			};
		}
	});
	
	$("#queryset-table").hideEditor();
	es.facets.querySets = {"_param" : "facet.query"};
	$("#queryset-list tr").each(function(index, tr) {
		var cells = tr.cells;
		var name = admin.utils.getString(cells[0]);
		if (name) {
			es.facets.querySets[name] = {
				title : admin.utils.getString(cells[1]),
				mode : admin.utils.getString(cells[2]),
				queries : $(tr).data("queries")
			};
		}
	});
	
	$("#pivot-table").hideEditor();
	es.pivots = { "_params" : es.pivots["_params"]};
	$("#pivot-list tr").each(function(index, tr) {
		var cells = tr.cells;
		var name = admin.utils.getString(cells[0]);
		if (name) {
			es.pivots[name] = {
				title : admin.utils.getString(cells[1]),
				fields : admin.utils.getString(cells[2]) + "," + admin.utils.getString(cells[3])
			};
		}
	});
	
	$("#motions-table").hideEditor();
	if (!es.motions) {
	    es.motions = {};
	}
	$("#motions-list tr").each(function(index, tr) {
		var cells = tr.cells;
		var name = admin.utils.getString(cells[0]);
		if (name) {
			es.motions[name] = {
				title : admin.utils.getString(cells[1]),
				xaxis : admin.utils.getString(cells[2]),
				yaxis : admin.utils.getString(cells[3]),
				facet : admin.utils.getString(cells[4]),
				date : admin.utils.getString(cells[5]),
				nbPeriods : admin.utils.getString(cells[6]),
				gap : admin.utils.getString(cells[7])
			};
		}
	});
	
	es.staticFilters = [];
	$("#sf-fields-table").hideEditor();
	var sfCtr = 0;
	var list = $("#sf-fields-list tr");
	if (list.length > 0) {
		$(list).each(function(index, tr) {
			var cells = tr.cells;
			var name = admin.utils.getString(cells[0]);
			if (name) {
				if (!es.staticFilters) {
					es.staticFilters = {};
				}
				var filter = {
					id : "sf" + sfCtr++,
					field : admin.utils.getString(cells[0]),
					label : admin.utils.getString(cells[1]),
					type : admin.utils.getString(cells[2])
				};
				var min = admin.utils.getString(cells[3]);
				var max = admin.utils.getString(cells[4]);
				if (min) {
					filter.min = min; 
				}
				if (max) {
					filter.max = max; 
				}
				if (filter.type == "time") {
					filter.criterias = $(tr).data("props").criterias;
				} else {
					filter.criteria = $(tr).data("props").criteria;
				}
				es.staticFilters.push(filter);
			}
		});
	}
	
	var resFields = [], docFields = [], hlFields = [];
	for (name in es.fields) {
		var field = es.fields[name];
		if (field.res && name != "id" && name != "score") {
			resFields.push(name);
		}
		if (field.doc) docFields.push(name);
		if (field.hl)  hlFields.push(name);
	}
	es.params.fl = "score,id," + resFields.join(",");
	es.docFields = docFields.join(",");
	es.hlFields = hlFields.join(",");

	var usedFacetNames = [];
	$("#ofp-list tr").each(function(index, tr) {
		var facet = $(tr.cells[1]).text() + "." + $(tr.cells[2]).text();
		usedFacetNames.push(facet);
	});
	
	es.facets.used = usedFacetNames; 
};


///////////////////////////////////////////////////////////////////////////////////////
/// Other Facet Params Management /////////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////
/**
 * prepare the facets object
 */
admin.updateOtherFacetParamsTable = function() {
	$(".editMode").hideEditor();
	var facets = [];
	$("#field-list tr").each(function(index, tr) {
		var ok = $(tr.cells[12]).text().trim();
		if (ok) {
			var f = admin.addOFPRow("fields", $(tr.cells[1]).text());
			facets[f] = "yes";
		}
	});
	
	$("#facet-range-list tr").each(function(index, tr) {
		var name = $(tr.cells[0]).text().trim();
		if (name) {
			var f = admin.addOFPRow("ranges", name);
			facets[f] = "yes";
		}
	});
	
	$("#queryset-list tr").each(function(index, tr) {
		var name = $(tr.cells[0]).text().trim();
		if (name) {
			var f = admin.addOFPRow("querySets", name);
			facets[f] = "yes";
		}
	});
	
	$("#dynTree-list tr").each(function(index, tr) {
		var name = $(tr.cells[1]).text().trim();
		if (name) {
			var f = admin.addOFPRow("dynTree", name);
			facets[f] = "yes";
		}
	});
	
	$("#ofp-list tr").each(function(index, tr) {
		if (!facets[tr.id]) {
			$(tr).remove();
		} 
	});
	
	if ($.browser.msie) {
		$("#ofp-table").tableDnD();
	} else {
		$("#ofp-list").sortable();
	}
};

admin.addOFPRow = function(type, name) {
	var id = 'fct.' + type + '.' + name; 
	if ($("#ofp-list [id='" + id + "']").length == 0) {
		var str = '<tr id="' + id + '"><td><input type="checkbox"></input></td><td>' +  type + '</td><td>' + name + '</td></tr>';
		$("#ofp-list").append(str);
	}
	return id;
};

///////////////////////////////////////////////////////////////////////////////////////
/// Helpers ///////////////////////////////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////

/**
 * get collection specific functions : those whose name starts with "esfct."
 */
admin.getSpecificFunctions = function() {
//	eval(admin.editor.getValue());
	var a = ["true"];
	for (fct in esfct) {
		a.push("esfct." + fct);
	}
	return a;
};

/**
 * get available facets for the auto-complete element
 * @param obj   the object containing the term
 * @param add   the function reference that adds an element to the list
 */
admin.helper.availableFcts = function(obj, add) {
	var a = $.grep(admin.helper.fcts, function(n, i) {
		return n.indexOf(obj.term) + 1;
	});
	add(a);
};

/**
 * get available field types for the auto-complete element
 * @param obj   the object containing the term
 * @param add   the function reference that adds an element to the list
 */
admin.helper.fieldTypes = function(obj, add) {
	var a = [];
	admin.fieldTypes.forEach(function(ft) {
	   var name = ft.attributes.name;
	   if (name && name.indexOf(obj.term) != -1) {
	       a.push(name);
	   }
	});
	add(a);
};

/**
 * get available field names for the auto-complete element
 * @param obj   the object containing the term
 * @param add   the function reference that adds an element to the list
 */
admin.helper.fieldNames = function(obj, add) {
	var a = [];
	$("#fields-table").hideEditor();
	var tds = obj ? $("#field-list td:nth-child(2):contains('" + obj.term + "')") : $("#field-list td:nth-child(2)");
	$(tds).each(function(index, td) {
		a.push($(td).text());
	});
	if (add) {
		add(a);
	} else {
		return a;
	}
};

/**
 * get available sort field for the auto-complete element
 * @param obj   the object containing the term
 * @param add   the function reference that adds an element to the list
 */
admin.helper.sortFields = function(obj, add) {
	var a = [];
	a.push("score asc");
	a.push("score desc");
	$("#fields-table").hideEditor();
	var tds = obj ? $("#field-list td:nth-child(2):contains('" + obj.term + "')") : $("#field-list td:nth-child(2)");
	$(tds).each(function(index, td) {
		var tr = td.parentNode;
		var fieldType = $(tr.cells[3]).text();
		var mv = $(tr.cells[6]).text();
		if (fieldType.indexOf("text") == -1 && (mv == "" || mv == "false")) {
			var text = $(td).text(); 
			a.push(text + " asc");
			a.push(text + " desc");
		}
	});
	if (add) {
		add(a);
	} else {
		return a;
	}
};

admin.helper.actionTypes = ["javascript", "url"];
admin.helper.actionTargets = ["New Window", "Dialog Box"];

admin.helper.facetModes = ["bar", "list", "pie", "palette", "colorMap", "treeMap", "path"];

/**
 * get available facet names for the auto-complete element
 * @param obj   the object containing the term
 * @param add   the function reference that adds an element to the list
 */
admin.helper.facetNames = function(obj, add) {
	var a = [];
	$("#fields-table, #facet-range-table, #queryset-table").hideEditor();
	
	var rows = $.grep($("#field-list tr"), function(n, i) {
		return $(n.cells[12]).text().trim();
	});
	$(rows).each(function(index, tr) {
		if ($(tr.cells[1]).text().indexOf(obj.term) > -1) {
			a.push("fields." + $(tr.cells[1]).text());
		}
	});
	
	$("#facet-range-list tr").each(function(index, tr) {
		var value = admin.getCellValue(tr.cells[0]);
		if (value.indexOf(obj.term) > -1) {
			a.push("ranges." + value);
		}
	});
	
	$("#queryset-list tr").each(function(index, tr) {
		var value = admin.getCellValue(tr.cells[0]);
		if (value.indexOf(obj.term) > -1) {
			a.push("querySets." + value);
		}
	});
	
    $("#dynTree-list tr").each(function(index, tr) {
        var name = $(tr.cells[1]).text().trim();
        if (name) {
               a.push("dynTree." + name);
        }
    });	
	
	add(a);
};

admin.toString = function(root, sep) {
	var a = [];
	$("input, textarea, select", root).each(function(index, elt) {
		var name = $(elt).attr("id") || $(elt).attr("name");
		var value = $(elt).val();
		a.push(name + "=" + value);
	});
	return a.join(sep);
};

admin.initFields = function(root) {
//	var a = [];
	$("input, textarea, select", root).each(function(index, elt) {
		$(elt).val("");
	});
};

admin.toFields = function(root, str, sep) {
	var a = str.split(sep);
	$(a).each(function(index, item) {
		var p = item.indexOf("=");
		if (p > -1) {
			var name = item.substr(0, p);
			var value = item.substr(p + 1);
			$("#" + name).val(value);
		}
	});
};

admin.handleDirChange = function(from, to) {
	var row = $("#dirs-list").get(0).rows[to];
	var props = $(row).data("props");
	admin.initFields("#dirs-params");
	if (props) {
		admin.toFields("#dirs-params", props, "\n");
	}
};

admin.addCmd = function(cmdName, cmdObj) {
	if (!admin.cmds[cmdName]) {
    	admin.cmds[cmdName] = [];
	}
	admin.cmds[cmdName].push(cmdObj);
};

/////////////////////////////////////////////////////////////////////////////////////////////////
// Copied from the internet : handle a sticky thead element
/////////////////////////////////////////////////////////////////////////////////////////////////
(function ($) {
    $.StickyTableHeaders = function (el, options) {
        // To avoid scope issues, use 'base' instead of 'this'
        // to reference this class from internal events and functions.
        var base = this;

        // Access to jQuery and DOM versions of element
        base.$el = $(el);
        base.el = el;

        // Add a reverse reference to the DOM object
        base.$el.data('StickyTableHeaders', base);

        base.init = function () {
            base.options = $.extend({}, $.StickyTableHeaders.defaultOptions, options);

            base.$el.each(function () {
                var $this = $(this);
                $this.wrap('<div class="divTableWithFloatingHeader" style="position:relative"></div>');

                var originalHeaderRow = $('thead:first', this);
                base.marginTop = $(originalHeaderRow).position().top;
                originalHeaderRow.before(originalHeaderRow.clone());
                var clonedHeaderRow = $('thead:first', this);

                clonedHeaderRow.addClass('tableFloatingHeader');
                clonedHeaderRow.css('position', 'fixed');
                clonedHeaderRow.css('top', '0px');
                clonedHeaderRow.css('left', $this.css('margin-left'));
                clonedHeaderRow.css('display', 'none');

                originalHeaderRow.addClass('tableFloatingHeaderOriginal');

                // enabling support for jquery.tablesorter plugin
                $this.bind('sortEnd', function (e) { base.updateCloneFromOriginal(originalHeaderRow, clonedHeaderRow); });
            });

            base.updateTableHeaders();
            $("#fields-div").scroll(base.updateTableHeaders);
            $(window).resize(base.updateTableHeaders);
        };

        base.updateTableHeaders = function () {
            base.$el.each(function () {
                var $this = $(this);
                var $window = $(window);

                var fixedHeaderHeight = isNaN(base.options.fixedOffset) ? base.options.fixedOffset.height() : base.options.fixedOffset;

                var originalHeaderRow = $('.tableFloatingHeaderOriginal', this);
                var floatingHeaderRow = $('.tableFloatingHeader', this);
                var offset = $this.offset();
                var scrollTop = $("fields-div").scrollTop() + fixedHeaderHeight;
                var scrollLeft = $("fields-div").scrollLeft();

                if ((scrollTop > offset.top) && (scrollTop < offset.top + $this.height())) {
                    floatingHeaderRow.css('top', fixedHeaderHeight + 'px');
                    floatingHeaderRow.css('margin-top', '90px');
                    floatingHeaderRow.css('left', (offset.left - scrollLeft) + 'px');
                    floatingHeaderRow.css('display', 'block');

                    base.updateCloneFromOriginal(originalHeaderRow, floatingHeaderRow);
                }
                else {
                    floatingHeaderRow.css('display', 'none');
                }
            });
        };

        base.updateCloneFromOriginal = function (originalHeaderRow, floatingHeaderRow) {
            // Copy cell widths and classes from original header
            $('th', floatingHeaderRow).each(function (index) {
                $this = $(this);
                var origCell = $('th', originalHeaderRow).eq(index);
                $this.removeClass().addClass(origCell.attr('class'));
                $this.css('width', origCell.width());
            });

            // Copy row width from whole table
            floatingHeaderRow.css('width', originalHeaderRow.width());
        };

        // Run initializer
        base.init();
    };

    $.StickyTableHeaders.defaultOptions = {
        fixedOffset: 0
    };

    $.fn.stickyTableHeaders = function (options) {
        return this.each(function () {
            (new $.StickyTableHeaders(this, options));
        });
    };

})(jQuery);
