/**
 * This widget is a container of a pivot object options are : rw Related widgets
 * (needs only query widget). If no query widget defined, the system uses all
 * query widgets present on the page.
 */
(function($) {
	$.widget("esci.pivot", $.extend({
		// default options
		options : {
			template : "#pivotTmpl",
			rw : {
				query : null,
				results : null,
				modes: null
			}
		},

		_create : function() {
		    var self = this;
			var parDiv = $("<div class='pivot-params' />");

			parDiv.append("<label>" + es.$t("Left Facet") + "</label>");
			this.leftList = this._getFacetList();
			parDiv.append(this.leftList);

			parDiv.append("<label>" + es.$t("Top Facet") + "</label>");
			this.topList = this._getFacetList();
			parDiv.append(this.topList);

			parDiv.append("<label>" + es.$t("Display") + "</label>");
			this.dispList = this._getDisplayOptions();
			parDiv.append(this.dispList);

			$(this.dispList).change(this._handleDisplayEvent.bind(this));

			var dispBtn = $("<button>" + es.$t("Display") + "</button>");
			parDiv.append(dispBtn);
			var chartBtn = $("<button>" + es.$t("Chart") + "</button>");
			parDiv.append(chartBtn);
			self.pivotTable = this._getEmptyTable();

			$(dispBtn).button().click(self.showDynamicPivot.bind(this));
			$(chartBtn).button().click(self.showChart.bind(this));

			self.element.addClass("esci esci-pivots");
			self.element.append(parDiv);
			self.element.append(self.pivotTable);
		},

		_getFacetList : function() {
			var sel = $("<select />");
			sel.html("<option />");
			this._getTypeFacets("querySets", sel);
			this._getTypeFacets("ranges", sel);
			this._getTypeFacets("fields", sel);
			return sel;
		},

		_getDisplayOptions : function() {
			var sel = $("<select />");
			var a = [];
			a.push("<option value='none' />");
			a.push("<option value='pivot'>" + es.$t("Pivot") + "</option>");
			a.push("<option value='lineChart'>" + es.$t("Line Chart") + "</option>");
			a.push("<option value='treemap'>" + es.$t("Treemap") + "</option>");
			a.push("<option value='linkGraph'>" + es.$t("Link Graph") + "</option>");
			sel.html(a.join(""));
			return sel;
		},

		_getTypeFacets : function(type, sel) {
			if (es.facets[type]) {
				var typeObj = es.facets[type];
				for (key in typeObj) {
					if (key != "_param") {
						sel.append("<option value='" + type + "." + key + "' class='tr-label'>" + typeObj[key].title + "</option>");
					}
				}
			}
		},

		_handleDisplayEvent : function(event) {
			var self = this;
			var elt = event.target;
			if (!self.resultsData) return;
			var val = $(elt).val();
			if (val == "pivot") {
				self._showPivotTable(self.resultsData);
			} else if (val == "lineChart") {
				self._showLineChart(self.resultsData);
			} else if (val == "treemap") {
				self._showTreeMap(self.resultsData);
			} else if (val == "barChart") {
				self._showBarChart(self.resultsData);
			} else if (val == "linkGraph") {
				self._showLinkGraph(self.resultsData);
			}
		},

		_getEmptyTable : function() {
			return $("<div class='pivot-data' />");
		},



		/**
		 * This function is called from the related query widget
		 */
		load : function(results) {
			var self = this;
//			var o = self.options;
			self.resultsData = results;
			self.dispList.val("pivot");

			// get the facet names and select the right options in the <select> elements
			var params = results.data.responseHeader.params;
			var parts = params["pf"].split(",");
			if (parts.length == 2) {
				self.leftList.val(parts[0]);
				self.topList.val(parts[1]);
			}

			// show the pivot chart
 		    if (results.params.view == "chart") {
			    this._showLineChart(results);
			    return;
		    } else if (results.params.view == "chart-treemap") {
		    	this._showTreeMap(results);
		    	return;
		    }

			// show the pivot values
 		    self._showPivotTable(results);
		},

		_showPivotTable : function(results) {
			var self = this;
			var o = self.options;
			self.pivotTable.fadeOut("fast", function() {
				$(this).html($(o.template).tmpl(results.pivots));
				$(".pivotBody tr:nth-child(2n+2)", this).addClass("ui-widget-content");
				$(".pivotBody").click(function(event) {
					self._filterOnCell(event);
				});
				self._checkTrigger("pivot", null, results);
			}).fadeIn("fast");
			self.show();
	        if (self.options.onShow && typeof self.options.onShow == "function") {
	            self.options.onShow(results);
	        }
		},

	    doPivot: function(event, results) {
	        this._initRelatedWidgets();
			$(this.$pages).hide();
			var vertType = results.pivots.cp.vert.info.type;
			$(".pivotBody tr td:last-child").each(function(i) {
				if (i < results.pivots.pivot.length) {
					var values = results.pivots.pivot[i].values;
					$(this).sparkline(values, {
						type : vertType == "ranges" ? "line" : "bar",
						width : vertType == "ranges" ? 50 : 100,
						height: 12
					});
				}
			});
	    },

	   _filterOnCell: function(event) {
		    var elt = event.target;
		    var col = elt.cellIndex - 1;
			var tr = $(elt).parents("tr");
			var row =  tr.index();
			var data = $(elt).parents(".pivot").data("tmplItem").data;

			if (col < 0 || col > (data.cols.length - 1) || row > data.pivot.length) return;
			var vert = {
				realValue : data.cp.vert.nameArray[col],
				visibleValue : data.cp.vert.titles[col],
				gap : data.cp.vert.info.gap,
				field : data.cp.vert.info.name,
				label : data.cp.vert.info.title
			};
			var horz = {
				realValue : data.pivot[row].name,
				visibleValue : data.pivot[row].title,
				gap : data.cp.horz.info.gap,
				field : data.cp.horz.info.name,
				label : data.cp.horz.info.title
			};

	 	    if (this.options.select) {
			    self._trigger("select", event, [vert, horz]);
		    } else {
			    this.doSelect(event, [vert, horz]);
		    }
	   },

	   doSelect: function(event, filters) {
		   this._initRelatedWidgets();
		   if (this.options.onSelect && typeof this.options.onSelect == "function") {
			   this.options.onSelect(event, filters);
		   }
		   var qry = $(this.$results).results("qry");
		   if (!event || !event.ctrlKey) {
			   $(this.$results).results("setMode", "list");
			   $(this.$modes).modes("refresh");
			   $(qry).query("changeModeValue", {type: "list", title: "List"});
		   }
		   $(qry).query("addFilter", event, filters);
	   },

	   showDynamicPivot : function(event) {
		   var params = this._getPivotParams("normal");
		   this.$query.query("setMode", event, params);
	   },

	   showChart : function(event) {
		   var params = this._getPivotParams("chart");
		   this.$query.query("setMode", event, params);
	   },

	   showTreeMap : function(event) {
		   var params = this._getPivotParams("chart-treemap");
		   this.$query.query("setMode", event, params);
	   },

	   _getPivotParams : function(view) {
		   var horzName = this.leftList.val();
		   var vertName = this.topList.val();
		   if (!horzName || !vertName) return;

		   var horzLabel = $("option:selected", this.leftList).text();
		   var vertLabel = $("option:selected", this.topList).text();
		   this._initRelatedWidgets();
		   var params = {
		       fields: horzName + "," + vertName,
		       isPivot: true,
		       title: horzLabel + " / " + vertLabel,
		       type: "pivot",
		       view: view
		   };
		   return params;
	   },

	   _showLineChart: function(results) {
		   this.pivotTable.empty();
		   var horzField = results.pivots.cp.horz.info.name;
		   var vertField = results.pivots.cp.vert.info.name;
		   var w = Math.max(this.pivotTable.width() - 240, 300);
		   var h = Math.max((this.pivotTable.height()) - 50, 200);
	       eschart.createLineChart(this.pivotTable.get(0), w, h, {
				rows : results.pivots.pivot,
				cols : results.pivots.cols,
				horzField : horzField,
				vertField : vertField,
				showLabels: true,
				labelsPos: -180,
				margins: {top: 20, right: 20, bottom: 20, left: 200}
		   });
	       this.show();
	   },

	   _showTreeMap: function(results) {
		   var self = this;
		   this.pivotTable.empty();
		   var rows = [];
		   var max = results.pivots.pivot.length > 20 ? 20 : results.pivots.pivot.length;
		   for (var i = 0; i < max; i++) {
			   var pivot = results.pivots.pivot[i];
			   var row = {name: pivot.name, label: pivot.title, value: pivot.count};
			   var children = [];
			   for (var j = 0; j < pivot.values.length; j++) {
				   var value = pivot.values[j];
				   if (value) {
					   var col = results.pivots.cols[j];
					   var child = {name: col.name, label: col.title, size: value, text: pivot.title + "-" + col.title + " : " + value};
					   children.push(child);
				   }
			   }
			   if (children.length > 0) {
				   row.children = children;
				   rows.push(row);
			   }
		   }
		   if (rows.length > 0) {
			   this.horzLabel = $("option:selected", this.leftList).text();
			   this.vertLabel = $("option:selected", this.topList).text();
			   var data = {name: this.horzLabel + " / " + this.vertLabel, children: rows};
			   var w = Math.max(this.pivotTable.width() - 100, 300);
			   var h = Math.max((this.pivotTable.height()) - 50, 250);
			   eschart.createZoomableTreeMap(this.pivotTable.get(0), w, h, {data: data});
		   }
		   $("svg g.cell", this.pivotTable).click(function(event) {
			   if (event.ctrlKey) return;
			   var elt = d3.select(event.target);
			   var data = elt.datum();
			   if (data && !data.children) {
				    var infoData = self.resultsData.pivots;
					var vert = {
						realValue : data.name,
						visibleValue : data.label,
						gap : infoData.cp.vert.info.gap,
						field : infoData.cp.vert.info.name,
						label : infoData.cp.vert.info.title
					};
					var par = data.parent;
					var horz = {
						realValue : par.name,
						visibleValue : par.label,
						gap : infoData.cp.horz.info.gap,
						field : infoData.cp.horz.info.name,
						label : infoData.cp.horz.info.title
					};
				    if (self.options.select) {
					   self._trigger("select", event, [vert, horz]);
				    } else {
					   self.doSelect(event, [vert, horz]);
				    }
			   }
		   });
	   },

	   _showBarChart: function(results) {
		   this.pivotTable.empty();
		   var left = $("<div class='row-labels' />");
		   var max = results.pivots.pivot.length > 20 ? 20 : results.pivots.pivot.length;
		   for (var i = 0; i < max; i++) {
			   var pivot = results.pivots.pivot[i];
			   left.append("<div>" + pivot.title + "</div>");
		   }
		   this.pivotTable.append(left);

		   this.right = $("<div class='chart' />");
		   this.pivotTable.append(this.right);

	   },

	   _showLinkGraph: function(results) {
		   this.pivotTable.empty();

		   var maxRowsCols = 15;

		   var horzField = results.pivots.cp.horz.info.name;
		   var vertField = results.pivots.cp.vert.info.name;

		   var maxNodeScale = 0;
		   $.each(results.pivots.cols, function(iCols, vCols) {
			   if(iCols > maxRowsCols) return;
			   var size = 0;
			   $.each(results.pivots.pivot, function(i, value) {
				   if(i > maxRowsCols) return;
				   size += value.values[iCols];
			   });
			   maxNodeScale = (maxNodeScale < size) ? size : maxNodeScale;
		   });
		   maxNodeScale = (results.pivots.pivot[0].count > maxNodeScale) ? results.pivots.pivot[0].count : maxNodeScale;

		   var nodeScale =  d3.scale.sqrt().domain([1,maxNodeScale]).range([10,30]);
	       var linkScale =  d3.scale.linear().domain([1,results.pivots.pivot[0].count]).range([1,10]);

		   // Prepare data
		   var d3nodes = [];
	       var d3links = [];

	       var nodesHash = {};
	       $.each(results.pivots.cols, function(iCols, vCols) {
	    	   if(iCols > maxRowsCols) return;
	    	   var size = 0;
			   $.each(results.pivots.pivot, function(i, value) {
				   if(i > maxRowsCols) return;
				   size += value.values[iCols];
			   });
	    	   var nodesIndex = d3nodes.push({id: vCols.name, title: vCols.title, type: "group", size: nodeScale(size), field: horzField});
	    	   nodesHash[vCols.name] = nodesIndex - 1;

	       });

	       $.each(results.pivots.pivot, function(iPivot, vPivot) {
	    	   if(iPivot > maxRowsCols) return;
	    	   if(!nodesHash[vPivot.name] && nodesHash[vPivot.name] != 0) {
	    		   var nodesIndex = d3nodes.push({id: vPivot.name, title: vPivot.title, type: "doc", size: nodeScale(vPivot.count), field: vertField});
	    		   nodesHash[vPivot.name] = nodesIndex - 1;
	    	   }
	    	   $.each(vPivot.values, function(i, value) {
	    		   if(i > maxRowsCols) return;
	    		   if(value != 0) {
	    			   var isExistLinks = false;
	    			   $.each(d3links, function(iLinks, vLinks) {
	    				  if(vLinks.source == i && vLinks.target == nodesHash[vPivot.name]) {
	    					  if(vLinks.value < linkScale(value))
	    						  vLinks = linkScale(value);
	    					  vLinks.title += "<br />" + vPivot.name + "->" + results.pivots.cols[i].name + " : " + value;

	    					  isExistLinks = true;
	    					  return;
	    				  }
	    			   });
	    			   if(!isExistLinks)
	    				   d3links.push({source: nodesHash[vPivot.name], target: i, value: linkScale(value), title: vPivot.name + "->" + results.pivots.cols[i].name + " : " + value});
	    		   }
	    	   });
	       });

		   var w = Math.max(this.pivotTable.width() - 30, 400);
		   var h = Math.max((this.pivotTable.height()) - 30, 400);
	       eschart.createForceDirectedChart(this.pivotTable.get(0), w, h, {nodes: d3nodes, links: d3links});
	   }

	}, es.baseClass));
}(jQuery));
