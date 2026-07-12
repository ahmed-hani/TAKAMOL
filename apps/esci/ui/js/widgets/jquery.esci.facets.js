/**
 * This widget is a container of facets
 * options are :
 * 	rw	Related widgets (needs only query widget). If no query widget defined, the system uses all query 
 * 		widgets present on the page.
 * 	template
 * 		It may be a string that applies to all contained facets
 * 		Or an object that provides a template for each facet : {field1: tmpl1, field2: tmpl2 ...}  
 */
(function($) {
	$.widget("esci.facets", $.extend({
		// default options
		options : {
			facets : "",
			select : "", // not used
			template : null,
			rw: {query: null}
		},

		_create : function() {
			var self = this;
			var o = self.options;
			this.load(o.facets);
			self.element.addClass("esci esci-facets");
		},

			/**
			 * This function is called from the related query widget
			 * @param facets 	
			 * 		Array of calculated facets. The relative structure is 
			 * 		{
			 * 			field: "a_field",
			 * 		 	items: [{label: "a_label", value: "a_value", count: a_count],...],
			 * 		 	label: "facet_label",
			 * 		 	mode: "bar | pie | ...",
			 * 		 	type: "field | range | querySets"
			 * 		}
			 */
		load : function(facets) {
			var self = this;
			var o = self.options;

			self.element.empty();

			$(facets).each(function(index, facet) {
				var tmplName = null;
				if (o.template) {
					if (typeof o.template == "object") {
						tmplName = o.template[facet.field];
					} else {
						tmplName = o.template;
					}
				}
				var obj = $.extend({}, facet, {select:o.select, template:tmplName, rw: o.rw, parentWidget: self});
			 	$('<div></div>')
			 	.appendTo(self.element)
				.facet(obj, o.template);
			});
		}
		
	}, es.baseClass));
}(jQuery));

/**
 * Facet widget
 * 
 */
(function($) {
	$.widget("esci.facet", $.extend({
		// default options
		options : {
			field : "", // facet field name
			label : "", // facet label
			type : "", // range | field | querySets
			gap : "", // useful for ranges
			items : "", // {label: .., value: .., count: ..}
			index: 0,   //facet present position
			template : "#facetTmpl",
			select : "", // not used
			rw: {query: null}	// related query widget
		},

		getCounts : function() {
			var o = this.options;
			var counts = [];
			$(o.items).each(function(index, item) {
				counts.push(item.count);
			});
			return counts;
		},

		getLabels : function(addCount) {
			var o = this.options;
			var labels = [];
			$(o.items).each(function(index, item) {
				var label = item.label;
				var max = addCount ? 14 - (("" + item.count).length + 1) : 14;
				if (label.length > max) {
					label = label.substr(0, max) + "...";
				}
				if (addCount) {
					label += " (" + item.count + ")";
				}
				labels.push(label);
			});
			return labels;
		},

		/**
		 * This trigger is called when a facet valued is selected
		 * 
		 * @param event
		 *            event object, may be null
		 * @param data
		 * 		{facet: ...,  // the current facet object
		 * 		 item: {count:.., label:.., value:..}
		 */
		doSelect : function(event, data) {
            this.$query = this.options.parentWidget.$query;
			this._initRelatedWidgets();
			var field = data.facet.type == "querySets" ? "querySets" : data.facet.field;
			$(this.$query).query('addFilter', event, {
				field : field,
				label : data.facet.label,
				realValue : data.item.value,
				visibleValue : data.item.label,
				gap : data.facet.gap
			});
		},

		getParams: function(o) {
		    var arr = o.field.split(",");
			var params = {
        			"wt": "json",
        			"start": 0,
        			"rows": 15,
		            "q" : $query[0].value,
		            "facet": "true",
		            "facet.limit" : es.params["facet.limit"] || 15,
		            "facet.offset" : o.index,
		            "facet.field": arr[0],
		            "facet.mincount" : es.params["facet.mincount"] || 1,
		            "facet.sort": "count",
		            "fq": ""
		    };
			return params;
		},

		_create : function() {
			var self = this;
			var o = self.options;

			if (!o.template) {
				o.template = "#facetTmpl";
			}
			self.element.addClass("esci esci-facet");
            var md = self.options.mode;
			if (md == "dynTree" || o.items.length > 1) {

				if (typeof o.template == "string") {
					if (o.template.substr(0, 1) != "#") {
						o.template = "#" + o.template;
					}
					self.element.html($(o.template).tmpl(o));
				} else if (typeof o.template == "function") {
					self.element.html(o.template(o));
				}

				if (md != "path") {
					var limit = (es.params["facet.limit"] || 15) * 1;
					o.items = o.items.slice(0, limit);
				}
				
				
				if (!Modernizr.svg) {
					if (md == "pie" || md == "bar" || md == "treeMap") {
						md = "list";
					}
				}
				if (self.element.find(".facetGraph").length > 0) {

	            	self.element.find(".prev").hide();
	            	if(o.items.length < es.params["facet.limit"]) {
	            		self.element.find(".next").hide();
	            	}
	            	self.func = null;
					var container = self.element.find(".facetGraph")[0] || self.element[0];
					
					switch (md) {
					case 'pie':
						self.func = this._createPie;
						break;

					case 'bar':
						self.func = this._createBar;
						break;

					case 'palette':
						self.func = this._createPalette;
						break;

					case 'colorMap':
						self.func = this._createColorMap;
						break;

					case 'treeMap':
						self.func = this._createTreeMap;
						break;

					case 'list':
						self.func = this._createList;
						break;

					case 'path':
						self.func = this._createTreeView;
						break;
						
					case 'dynTree' :
						self.func = this._createDynTreeView;
						break;
					}
					
					self.func();
					self._checkTrigger("create", self.element);
					self.element.find(".next").click(function(event) {
		     			self.next(self.options, container, self.func);
		     		});
					 
					self.element.find(".prev").click(function(event) {
		     			self.previous(self.options, container, self.func);
		     		});
				}

			}
			//self._checkTrigger("create", self.element);
		},
		
		next: function(o, container, func){
			
			var self = this;

           	self.$query = self.options.parentWidget.$query;
			self._initRelatedWidgets();
			
			var _lastParams = $(self.$query).query('getLatestParams');
			
			
    		self.element.find(".prev").show();

        	o.index += parseInt(es.params["facet.limit"]);
        	var array = [];
        	
        	var params = self.getParams(o);
        	params.fq = _lastParams.fq;

			$.post(ES_CONTEXT + "/rest/collections" + es.core + "/select/", params, function(data) {
			    var arr = o.field.split(",");
				var facets = data.facet_counts.facet_fields[arr[0]];

				
	            if (facets) {

	            	if(facets.length / 2 < es.params["facet.limit"] )
                    	self.element.find(".next").hide();
	            	
                	$(container).empty();

		            $(facets).each(function( index, item ) {
		            	if(index % 2 != 0)
		            		return true;
		            	array.push({label: facets[index], count: facets[index+1], value :facets[index] });
		            });

		          }
	            
	            self.options.items = array;
	            
				self.func();
				
				
				
			}, "json");
			
			
		},
		
		previous: function(o, container, funct) {
			self = this ;
			self.$query = self.options.parentWidget.$query;
			self._initRelatedWidgets();
			
			var _lastParams = $(self.$query).query('getLatestParams');
			o.index -= es.params["facet.limit"];
        	self.element.find(".next").show();
        	var params = self.getParams(o);
        	params.fq = _lastParams.fq;
        	
			var array = [];
			$.post(ES_CONTEXT + "/rest/collections" + es.core + "/select/", params, function(data) {
			    var arr = o.field.split(",");
				var facets = data.facet_counts.facet_fields[arr[0]];
	            if (facets) {
                	if(o.index == 0) {
                    	self.element.find(".prev").hide();
                    }
	    			$(container).empty();

		            $(facets).each(function( index, item ) {
		            	if(index % 2 != 0) {
		            		return true;
		            	}
		            	array.push({label: facets[index], count: facets[index+1], value: item});
		            });
		        }
	            self.options.items = array;
				self.func();
				
			}, "json");
			
		},
		
		
		

		_createPie : function() {
			var self = this;
			var o = self.options;
			var container = self.element.find(".facetGraph")[0] || self.element[0];
			eschart.createPieChart(container, 250, 200, {data: o.items});
           	$(container).click(function(event) {
          		var eltData = event.target.__data__;
           		if (eltData && eltData.data) {
               		self._checkTrigger("select", null, { facet:o, item: eltData.data });
           		}
           	});
			
		},

		_createBar : function() {
			var self = this;
			var o = self.options;

			var container = self.element.find(".facetGraph")[0] || self.element[0];
			eschart.createBarChart(container, 250, 200, {data: o.items});
			
           	$(container).unbind('click').click(function(event) {
          		var eltData = event.target.__data__;
           		if (eltData) {
               		self._checkTrigger("select", null, { facet:o, item: eltData });
           		}
           	});
			
        },

		_createPalette : function() {
			var self = this;
			var o = self.options;

			var container = self.element.find(".facetGraph") || self.element;
			$(o.items).each(function(index, item) {
            	$("<span>")
                .data("item.facet", o.items[index])
           		.addClass("pal-color")
                .css({"background-color": item.label})
                .attr("title", item.count)
                .html(item.count)
                .appendTo(container)
                .unbind('click').click(function (event) {
                    self._checkTrigger("select", event, { facet:o, item: $(this).data("item.facet") });
				});
			});
		},

		_createColorMap : function() {
           	var self = this;
            var o = self.options;
          	var container = self.element.find(".facetGraph") || self.element;
            var a = [];
            $(o.items).each(function( index, item ) {
              	a.push({name: item.label, size: item.count, color: item.label, text: item.label + " : " + item.count, item: item});
            });
            var data = {name: "Color Map", children: a};
          	eschart.createTreeMap(container.get(0), 250, 200, {data: data});
           	$(container).unbind('click').click(function(event) {
           		var eltData = event.target.__data__;
           		if (eltData && eltData.item) {
               		self._checkTrigger("select", null, { facet:o, item: eltData.item });
           		}
           	});
		},

		_createTreeMap : function() {
			var self = this;
			var o = self.options;
			//var color = d3.scale.category10();
			var container = self.element.find(".facetGraph") || self.element;
			var a = [];
            $(o.items).each(function( index, item ) {
              	a.push({name: item.label, size: item.count, color: eschart.color(item.label), text: item.label + " : " + item.count, item: item});
            });
            var data = {name: "TreeMap", children: a};
          	eschart.createTreeMap(container.get(0), 250, 200, {data: data});
           	$(container).unbind('click').click(function(event) {
          		var eltData = event.target.__data__;
           		if (eltData && eltData.item) {
               		self._checkTrigger("select", null, { facet:o, item: eltData.item });
           		}
           	});
		},

		_createList : function() {
                var self = this;
                var o = self.options;
                
                var container = self.element.find(".facetGraph") || self.element;
                var facetList = $("<table>");
                $(container).append(facetList);
                
                if(o.items.length < es.params["facet.limit"]) {
                	self.element.find(".next").hide();
                }
                $(o.items).each(function( index, item ) {
                    $("<tr>")
                    .data("item.facet", o.items[index])
                    .append($("<td class='label'>").append($("<div>").html(item.label)))
                    .append($("<td class='value'>").html(item.count))
                    .attr("title", item.label)
                    .appendTo(facetList)
                    .unbind('click').click(function (event) {
                        self._checkTrigger("select", event, { facet:o, item: $(this).data("item.facet") });
                    });
                });
		},

		_createTreeView : function() {
			var self = this;
			var o = self.options;

			var container = self.element.find(".facetGraph") || self.element;
			var root = $("<ul/>");
			var refs = [];
			$(o.items).each(function(index, item) {
				var label = item.label;
				var parent = item.label;
				var visLabel = item.label;
				var parElt = root;
				var p = label.lastIndexOf("/");
				if (p > 0) {
					parent = label.substr(0, p);
					parElt = refs[parent] || root;
					visLabel = label.substr(p + 1);
				}
				var oc = label.split("/").length > 1 ? "closed" : "open";
				var elt = $("<li class='" + oc + "'><a href='#'>" + visLabel + "</a><span>(" + item.count + ")</span></li>");
				var li = elt.find("a");
				li.data("item.facet", o.items[index]).unbind('click').click(function(event) {
                    self._checkTrigger("select", event, { facet:o, item: $(this).data("item.facet") });
					event.stopPropagation();
				});
				refs[label] = elt;
				var ul = parElt;
				if (parElt.get(0).tagName != "UL") {
					ul = $("<ul/>");
					parElt.append(ul);
					refs[parent] = ul;
				}
				ul.append(elt);
			});
			container.append(root);
			root.treeview();
		},

		_createDynTreeView : function() {
			var self = this;
			var o = self.options;
			var container = self.element.find(".facetGraph") || self.element;
			var root = $("<ul dynTree-root='true' />");
			var refs = [];
			var fields = o.field.split(",");
			var field = fields[0];
			
			$(o.items).each(function(index, item) {
				var label = item.label;
				var parent = item.label;
//				var visLabel = item.label;
				var parElt = root;
				
				var oc = field == fields[fields.length - 1] ? "none" : "closed";
				var elt = $("<li dynTree-field='" + field + "'><a href='#' class='" + oc + "'>&nbsp;&nbsp;&nbsp;</a><a href='#'>" + label + "</a><span>(" + item.count + ")</span></li>");
				elt.attr("dynTree-value", label);
				var li = elt.find("a:first");
				li.data("item.facet", o.items[index]).unbind('click').click(function(event) {
					if(fields.length > 1) {
						self._createDynTreeLevel(self, elt, field, label, fields, 1);						
					}
					$(this).attr("class", this.className == "closed" ? "open" : "closed");
					event.stopPropagation();
				});
				var as = elt.find("a:last");
            	$(as).click(function(event) {
					self._search(self, event, elt);
            	});
				
				refs[label] = elt;
				var ul = parElt;
				if (parElt.get(0).tagName != "UL") {
					ul = $("<ul/>");
					parElt.append(ul);
					refs[parent] = ul;
				}
				ul.append(elt);
			});
			container.append(root);
			root.treeview();
		},
		
		_createDynTreeLevel : function(self, elt, field, label, fieldDynTree, deep) {
            this.$query = this.options.parentWidget.$query;
			this._initRelatedWidgets();
			var fieldFacets = fieldDynTree[deep].trim();
			var ul = elt.find("ul");
			if(ul.length > 0) {
				if(ul[0].style.display == "" || ul[0].style.display == "block")
					ul.hide();
				else
					ul.show();
			}
			else {
				var params = {
			            "wt": "json",
			            "start": 0,
			            "rows": "20",
			            "fl": "id",
			            "facet": "true",
			            "facet.limit" : es.params["facet.limit"] || 15,
			            "facet.mincount" : es.params["facet.mincount"] || 1,
			            "fq": [],
			            "facet.field": fieldFacets,
			            "q" : $query[0].value
			    };
				
				params.fq.push($query.query("getFilterQuery"));
				
				var dynTreeRoot = false;
				var parent = elt.parent();
				while(!dynTreeRoot) {
					if($(parent).attr("dynTree-root"))
						dynTreeRoot = true;
					else if($(parent)[0].tagName == 'LI') {
						var parentField = $(parent).attr("dynTree-field");
						var parentValue = $(parent).attr("dynTree-value");
						params.fq.push(parentField + ':("' + parentValue + '")');
					}
					parent = $(parent).parent();
				}

				params.fq.push(field + ':("' + label + '")');
				
				$.post(ES_CONTEXT + "/rest/collections" + es.core + "/select/", params, function(data) {
					var facets = data.facet_counts.facet_fields[fieldFacets];
		            
		            if (facets) {
		            	var ulChild = $("<ul/>");
		            	$(facets).each(function(index, item) {
		            		if(index%2 == 0) {
			                	var label = facets[index];
			                	var valCount = facets[index+1];
			                	var oc = fieldFacets == fieldDynTree[fieldDynTree.length - 1] ? "none" : "closed";
								var child = $("<li dynTree-field='" + fieldFacets + "'><a href='#' class='" + oc + "'>&nbsp;&nbsp;&nbsp;</a><a href='#'>" + label + "</a>(" + valCount + ")</li>");
								child.attr("dynTree-value", label);
								ulChild.append(child);
			                	var li = child.find("a:first");
			                	$(li).unbind('click').click(function(event) {
			    					if(fieldDynTree.length > deep + 1)
			    						self._createDynTreeLevel(self, $(child), fieldFacets, label, fieldDynTree, deep + 1);
			    					$(this).attr("class", this.className == "closed" ? "open" : "closed");
			    					event.stopPropagation();
			                	});
			                	var as = child.find("a:last");
			                	$(as).unbind('click').click(function(event) {
		    						self._search(self, event, child);
			                	});
		            		}
		            	});
		                elt.append(ulChild);
		            }
		            
				}, "json");
			}
		},
		
		_search : function(self, event, parent) {
			var filtersQuery = [];
			var dynTreeRoot = false;
			while(!dynTreeRoot) {
				if($(parent).attr("dynTree-root"))
					dynTreeRoot = true;
				else if($(parent)[0].tagName == 'LI') {
					var parentField = $(parent).attr("dynTree-field");
					var parentValue = $(parent).attr("dynTree-value");
					var label = parentField;
					if(es.fields[parentField])
						label = es.fields[parentField].label;
					filtersQuery.push({
						field : parentField,
						label : label,
						realValue : parentValue,
						visibleValue : parentValue,
						gap : ""
					});
				}
				parent = $(parent).parent();
			}
            this.$query = this.options.parentWidget.$query;
			self._initRelatedWidgets();
			$(self.$query).query('addFilter', event, filtersQuery);
		},
		
		destroy : function() {
		   $.Widget.prototype.destroy.apply(this, arguments); // default destroy
		}
	}, es.baseClass));
}(jQuery));