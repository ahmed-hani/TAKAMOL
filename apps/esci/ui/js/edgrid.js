// Global functions
if (!edgrid) {
	var edgrid = {};
}

edgrid.duplicateRow = function(table, curRow, options) {
	var o = options || {};
	var tbody = $("tbody", table);
	if (tbody.size() == 0) return;
	tbody = tbody[0];
	var row = tbody.rows[curRow];
	var cellNbr = row.cells.length;
	var newRow = tbody.insertRow(curRow + 1);
	for ( var i = 0; i < cellNbr; i++) {
		newRow.insertCell(-1);
	}
	$(newRow).html(row.innerHTML);
	if (o.onDuplicateRow != null) {
		o.onDuplicateRow(newRow);
	}
	return newRow;
};

edgrid.addRow = function (table, options) {
	var o = options || {};
	var newRow = null;
	if (o.html) {
		newRow = $(o.html);
	} else {
		var nbr = table.rows[0].cells.length;
		newRow = $("<tr />");
		if (o.cls) {
			newRow.addClass(o.cls);
		}
		var a = [];
		for (var i = 0; i < nbr; i++) {
			var cb = $("th:nth-child(" + (i+1) + ") input[type=checkbox]", table);
			if (cb.length > 0) {
				a.push("<td><input type='checkbox' /></td>");
			} else {
				var val = o.emptyValue == null ? "&nbsp;" : o.emptyValue;
				if (o.values && o.values[i] != null) {
					val = o.values[i];
				}
				a.push("<td>" + val + "</td>");
			}
		}
	}
	$(newRow).append(a.join(""));
	if (o.data) {
		for (f in o.data) {
			$(newRow).data(f, o.data[f]);
		}
	}
	
	$(table).append(newRow);
	if (o.onAddRow != null) {
		o.onAddRow(newRow);
	}
	return newRow;
};


(function($) {
    $.fn.makeEditable = function(options) {
    	
    	//constants
    	var keys = {
			KEY_BACKSPACE: 8,
			KEY_TAB:       9,
			KEY_RETURN:   13,
			KEY_ESC:      27,
			KEY_LEFT:     37,
			KEY_UP:       38,
			KEY_RIGHT:    39,
			KEY_DOWN:     40,
			KEY_DELETE:   46,
			KEY_HOME:     36,
			KEY_END:      35,
			KEY_PAGEUP:   33,
			KEY_PAGEDOWN: 34
    	};

    	
        //Settings list and the default values
        var defaults = {
            firstRow: 0,
            lastRow: 0,
            firstCol: 0,
            lastCol: 0,
            parent: null,
            onDeleteRow: null,
            afterDeleteRow: null,
            onChange: null,
            fireRowChange: null
        };
        
        var initialOptions = options;
        var options = $.extend(defaults, options);
        
    	return this.each(function() {
    		var o = options;
    		var me = this;
    		var pf = {};
    		
    		if ($(me).hasClass("editMode")) {
    			$(me).unbind();
    		}
    		
    		$(me).addClass("editMode");
    		$(me).data("options", initialOptions);
    		//private fields
    		var heads = $("thead", this);
    		if (heads.length > 0) {
        		pf.thead = $("thead", this)[0];
    		} else {
    			alert("A table must have a [thead] element in order to be made editable");
    			return;
    		}
    		pf.tbody = $("tbody", this)[0];
		    if (pf.tbody.rows.length == 0) {
		    	edgrid.addRow(me, {emptyValue: o.emptyValue});
		    }
		    pf.curRow = pf.firstRow = o.firstRow || 0;
		    pf.curCol = pf.firstCol = o.firstCol || 0;
		    pf.lastRow = o.lastRow || pf.tbody.rows.length - 1;
		    pf.lastCol = o.lastCol || this.rows[0].cells.length - 1;
		    
		    pf.nav = true;
		    pf.curElt = null;
		    pf.xmlLoading = false;
		    pf.inp = null;
		    pf.defInp = null;
		    pf.comps = o.comps || [];
		    pf.compTypes = [];
		    pf.autoNewRow = o.autoNewRow == false ? false : true; 
		    

		    function selectText(elt) {
		    	if (elt.tagName == "INPUT") {
		    		elt.focus();
		    		elt.select();
		    	} else if ($.browser.msie) {
		            var range = document.body.createTextRange();
		            range.moveToElementText(elt);
		            range.select();
		        } else if ($.browser.mozilla || $.browser.opera) {
		            var selection = window.getSelection();
		            var range = document.createRange();
		            range.selectNodeContents(elt);
		            selection.removeAllRanges();
		            selection.addRange(range);
		        } else if ($.browser.safari) {
		            var selection = window.getSelection();
		            selection.setBaseAndExtent(elt, 0, elt, 1);
		        }
		    }
		    
		    function _getCell (row, col) {
		        var r = $("tbody", me)[0].rows[row];
		        var c = r.cells[col];
		        return c;
		    };

		    function deleteRow() {
		    	if (pf.xmlLoading || confirm("Do you really want delete the current row ?")) {
		    		$(pf.hiddenDiv).append(pf.inp);
		    		var row = pf.tbody.rows[pf.curRow];
		    		if (o.onDeleteRow) {
		    			try {
			    			o.onDeleteRow(pf.curRow, row);
		    			} catch (e) {}
		    		}
		    		var key = row.getAttribute(pf.keyAttribute);
		    		pf.tbody.deleteRow(pf.curRow);
				    if (pf.tbody.rows.length == 0) {
				    	edgrid.addRow(me, {emptyValue: o.emptyValue});
				    }
		    		pf.lastRow--;
		    		if (pf.curRow > pf.lastRow) {
		    			pf.curRow--;
		    		}
		    		positionElement(pf.curRow, pf.curCol);
		    		if (o.afterDeleteRow) {
		    			try {
			    			o.afterDeleteRow(pf.curRow, row);
		    			} catch (e) {}
		    		}
		    		
		    	}
		    }


		    function fireRowChange(fromRow, toRow) {
		    	if (o.onRowChange != null) {
		    		try {
			    		o.onRowChange(fromRow, toRow);
	    			} catch (e) {}
		    	}
		    }
		    
		    function prepComps() {
		    	pf.hiddenDiv = $("<div style='display: none' />");
		    	$(me).data("hiddenDiv", pf.hiddenDiv);
		    	$(document.body).append(pf.hiddenDiv);
		    	
		        pf.defInp = pf.inp = $("<input type='textbox' size='1' />");
		        pf.compTypes["textbox"] = pf.inp;
		        var ta = $("<textarea />");
		        pf.compTypes["textarea"] = ta;
		        var cb = $("<input type='checkbox' />");
		        pf.compTypes["checkbox"] = cb;
		        
		        if (o.comps) {
		        	for (key in o.comps) {
		        		var comp = o.comps[key];
		        		if (!(typeof comp == "string")) {
		        			comp.css({width: "100%", height: "100%", fontFamily: $(me).css("font-family"), fontSize: $(me).css("font-size")});
		        			comp.addClass("es-comp");
		        			$(pf.hiddenDiv).append(comp);
		        		}
		        	}
		        }
		        
		        for (type in pf.compTypes) {
		        	var comp = pf.compTypes[type];
		        	comp.attr("_editComp", "true");
			        comp.css({position: "relative", left: 0, top: 0, border: 0, color: "blue"});
			        if (type != "checkbox") {
				        comp.css({width: "100%", height: "100%", fontFamily: $(me).css("font-family"), fontSize: $(me).css("font-size")});
			        } else {
			        	comp.change(function(event) {
			        		comp.val(event.target.checked);
			        	});
			        }
			        $(pf.hiddenDiv).append(comp);
			        comp.addClass("es-comp");
		        }
		    }
		    
		    function getComp(col) {
	            var comp = null;
	            if (pf.comps[col]) {
	            	comp = pf.comps[col];
	            	if (typeof comp == "string") {
	            		comp = pf.compTypes[comp];
	            	}
	            }
            	if (!comp) {
            		comp = pf.defInp;
            	}
	            return comp;
		    }
		    
		    function updateCurrentCell() {
	        	var value = null;
	        	var cell = pf.inp.parent();
	        	if (cell.length > 0 && cell[0].tagName == "TD") {
	        		value = $(pf.inp).val();
	        	}
	            $(pf.hiddenDiv).append(pf.inp);
	            if (value != null) {
		            $(cell).text(value);
	            }
	            var dataValue = $(cell).data("_val"); 
	            if (dataValue && dataValue != value && o.onChange) {
	            	var td = cell.get(0);
	            	$(cell).removeData("_val");
	            	try {
		            	o.onChange(td, dataValue, value); 
	            	} catch (e) {}
	            }
	            $(cell).removeData("_val");
		    }
		    
		    $(me).data("updateCurrentCell", updateCurrentCell);
		    
	        function positionElement (row, col) {
	        	updateCurrentCell();
	            var td = _getCell(row, col);
	            pf.inp = getComp(col);
	            $(me).data("pf", pf);
	            pf.inp.css({height: $(td).height() - 2, width: $(td).width() - 2, fontFamily: $(td).css("font-family"), fontSize: $(td).css("font-size")});
	            pf.curElt = td;
	            var val = $(td).text();
	            $(pf.inp).val(val);
	            if (pf.inp.attr("type") == "checkbox") {
	            	pf.inp[0].checked = val == "true" ? true : false;
	            }
	            $(td).html(pf.inp);
	            $(pf.inp).focus();
	            selectText(pf.inp[0]);
	            $(td).data("_val", val);
	        };
	        
	        function handleInputKeydown(event) {
				if (event.keyCode == keys.KEY_HOME || event.keyCode == keys.KEY_END) {
					pf.nav = false;
					return;
				}
    			var elt = event.target.parentNode;
				pf.curCol = elt.cellIndex;
				pf.curRow = elt.parentNode.sectionRowIndex;
				var oldRow = pf.curRow;
				var oldCol = pf.curCol;
				
    		    if (event.keyCode == keys.KEY_RETURN) {
    		        pf.nav = true;
    		        $(pf.inp).focus();
    		        return;
    		    }
    		    
    		    if (event.keyCode == keys.KEY_DOWN && pf.nav || event.keyCode == keys.KEY_UP && pf.nav || event.keyCode == keys.KEY_DELETE
    		        || event.keyCode == keys.KEY_LEFT && event.ctrlKey || event.keyCode == keys.KEY_RIGHT && event.ctrlKey
    		        || event.keyCode == keys.KEY_TAB ||  event.keyCode == keys.KEY_RETURN ||  event.keyCode == keys.KEY_ESC) {
    		        pf.nav = true;
    		        if (event.keyCode == keys.KEY_ESC) {
    		        	event.stopPropagation();
    		        	//var text = $(elt).text();
    		        	text = $(elt).data("_val");
    		        	$(pf.inp).val(text);
    		        } else {
    		        	if (event.keyCode == keys.KEY_DOWN && pf.curRow < pf.lastRow && !pf.inp.data("autocomplete")) {
	    		            fireRowChange(pf.curRow, pf.curRow + 1);
	    		            pf.curRow++;
    		        	} else if (event.keyCode == keys.KEY_UP && pf.curRow > pf.firstRow && !pf.inp.data("autocomplete")) {
	    		            fireRowChange(pf.curRow, pf.curRow - 1);
	    		            pf.curRow--;
    		        	} else if ((event.keyCode == keys.KEY_RIGHT || event.keyCode == keys.KEY_TAB && !event.shiftKey) && pf.curCol < pf.lastCol) {
    		        		event.preventDefault();
    		        		pf.curCol++;
    		        	} else if ((event.keyCode == keys.KEY_LEFT || event.keyCode == keys.KEY_TAB && event.shiftKey) && pf.curCol > pf.firstCol) {
    		        		event.preventDefault();
    		        		pf.curCol--;
    		        	} else if (event.keyCode == keys.KEY_TAB && !event.shiftKey && pf.curCol >= pf.lastCol) {
    		        		event.preventDefault();
    		        		if (pf.curRow >= pf.lastRow && pf.autoNewRow) {
    		        			edgrid.addRow(me, {emptyValue: o.emptyValue});
    		        			pf.lastRow++;
    		        		}
    		        		if (pf.curRow < pf.lastRow) {
    	    		            fireRowChange(pf.curRow, pf.curRow + 1);
    	    		            pf.curRow++;
    	    		            pf.curCol = pf.firstCol;
    		        		}
    		        	} else if (event.keyCode == keys.KEY_TAB && event.shiftKey && pf.curCol == pf.firstCol && pf.curRow > pf.firstRow) {
	    		            pf.curRow--;
	    		            pf.curCol = pf.lastCol;
    		        	} else if (event.keyCode == keys.KEY_DELETE && event.ctrlKey && pf.curRow <= pf.lastRow) {
    		        		deleteRow();
    		        	}
    		        	if (pf.curRow != oldRow || pf.curCol != oldCol) {
        		            positionElement(pf.curRow, pf.curCol);
    		        	}
    		        	event.preventDefault();
    		            event.stopPropagation();
    		        }
    		    } else {
    		    	if ($(event.target).attr("type") != "checkbox") {
        		    	pf.nav = false;
    		    	}
    		    }
	        }

	        prepComps();

	        $(".es-comp[_bound!=true]", pf.hiddenDiv).keydown(handleInputKeydown);
	        $(".es-comp[_bound!=true]", pf.hiddenDiv).attr("_bound", "true");
	        
		    $(this).click(function(event) {
		    	if (event.ctrlKey || event.shiftKey || event.altKey) return;
		    	var td = event.target;
		    	if (td.tagName != "TD") return;
		    	var c = td.cellIndex;
		    	var r = td.parentNode.sectionRowIndex;
		    	if (c >= pf.firstCol && c <= pf.lastCol && r >= pf.firstRow && r <= pf.lastRow) {
		    		if (pf.curRow != r) {
		    			fireRowChange(pf.curRow, r);
		    		}
		    		pf.curCol = c;
		    		pf.curRow = r;
		    		positionElement(pf.curRow, pf.curCol);
		    	}
		    }); 
		    
	        
	        $(this).focusin(function(event) {
    			if (event.target.tagName == "TD") {
    				selectText(event.target);
    			}
    		});
    		
	        fireRowChange(o.firstRow, o.firstRow);
    		positionElement(o.firstRow, o.firstCol);
    	});
    };
})(jQuery);

(function($) {
    $.fn.loadData = function(data, options) {
        var defaults = {
            firstRow: 1,
            firstCol: 0,
            replace: true
        };
         
        var options = $.extend(defaults, options);
        
    	return this.each(function() {
    		var o = options;
    		var me = this;
    		if (o.replace) {
    			for (var i = me.rows.length - 1; i >= o.firstRow; i--) {
    				me.deleteRow(i);
    			}
    		}
    		$(data.rows).each(function(r, row) {
    			var tr = edgrid.addRow(me)[0];
    			$(tr).data("_data", row.data);
    			if (o.colNames) {
        			for (var i = o.firstCol; i < tr.cells.length; i++) {
        				$(tr.cells[i]).text(row[o.colNames[(i+1)]]);
        			}
    			} else {
        			var cols = row.cols;
        			for (var i = o.firstCol; i < tr.cells.length; i++) {
        				$(tr.cells[i]).text(cols[i - o.firstCol]);
        			}
    			}
    		});
    		
    	});
    };
})(jQuery);


(function($) {
    $.fn.getData = function(options) {
        var defaults = {
            firstRow: 1,
            firstCol: 0
        };
         
        var options = $.extend(defaults, options);
        var data = {};
        
    	this.each(function(index) {
    		var o = options;
    		var me = this;
			var tableId = me.id || index;
			var table = {id: tableId, rows: []};
			for (var r = o.firstRow; r < me.rows.length; r++) {
				var row = {};
				var tr = me.rows[r];
				var containsData = false;
    			if (o.colNames) {
        			for (var i = o.firstCol; i < tr.cells.length; i++) {
        				var value = $(tr.cells[i]).data("_val") || $(tr.cells[i]).text();
        				var name = o.colNames[i] || ("col" + i);
        				row[name] = value.trim();
        				if (value.trim()) {
        					containsData = true;
        				}
        			}
        			var d = $(tr).data("_data");
        			if (d) {
            			row.data = d;
        			}
    			} else {
    				var a = [];
        			for (var i = o.firstCol; i < tr.cells.length; i++) {
        				var value = $(tr.cells[i]).data("_val") || $(tr.cells[i]).text();
        				a.push(value.trim());
        				if (value.trim()) {
        					containsData = true;
        				}
        			}
        			row.cols = a;

        			var d = $(tr).data("_data");
        			if (d) {
        				row.data = d;
        			}
    			}
    			if (containsData) {
        			table.rows.push(row);
    			}
    		}
			data[tableId] = table;
    	});
    	
    	return data;
    };
})(jQuery);


(function($) {
    $.fn.handleSelections = function() {

    	return this.each(function() {
    		var me = this;
    		$("th input[type=checkbox]", me).click(function(event) {
    			var cb = event.target;
    			var th = cb.parentNode;
    			var i = th.cellIndex;
    			$("tr:visible td:nth-child(" + (i + 1) + ") input[type=checkbox]", me).each(function(index, elt) {
    				elt.checked = cb.checked;
    			});
    		});
    		
    	});
    };
})(jQuery);

(function($) {
    $.fn.makeNormal = function() {
    	return this.each(function() {
    		var me = this;
    		if ($(me).data("hiddenDiv")) {
    			$(me).data("updateCurrentCell")();
    			//var hd = $(me).data("hiddenDiv");
    			$(me).removeData();
    			$(me).removeClass("editMode");
    			$(me).unbind();
    		}
    	});
    };
})(jQuery);

(function($) {
    $.fn.hideEditor = function() {
    	return this.each(function() {
    		var me = this;
    		if ($(me).data("hiddenDiv")) {
    			$(me).data("updateCurrentCell")();
    		}
    	});
    };
})(jQuery);

(function($) {
    $.fn.addNewRow = function(options) {
    	
    	return this.each(function() {
    		var o = options;
    		var me = this;
    		
    		edgrid.addRow(me, o);
    		var pf = $(me).data("pf"); 
    		if (pf) {
    			pf.lastRow++;
    		}
    	});
    };
})(jQuery);
