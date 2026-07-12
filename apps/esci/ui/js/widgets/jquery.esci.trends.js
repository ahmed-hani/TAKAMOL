/**
 * This widget is a container of a trend object
 * options are :
 * 	rw	Related widgets (needs only query widget). If no query widget defined, the system uses all query 
 * 		widgets present on the page.
 */
(function($) {
	$.widget("esci.trends", $.extend({
		// default options
		options : {
			dateField : "",
			fields : "", 
			rw: {query: null}
		},

		_create : function() {
			var self = this;
			var o = self.options;
			
			if (o.result) {
				this.load(o.result);
			}
			self.element.addClass("esci esci-trends");
		},

		/**
		 * This function is called from the related query widget
		 */
		load : function(result) {
			var self = this;
			var o = self.options;
			var main = self.element;
			
			var params = result.params;
			self.gap = params["trends.gap"] || "DAY";
			self.nbr = params["trends.nbr"] || 6;
			self.minus = (params["trends.minus"] || 0) * -1;
			self.fl = (params["trends.fl"]) || "";

			var html = $("#trendsHeaderTmpl").tmpl({nbr: self.nbr, minus: self.minus});
			main.html(html);
			
			self.gapElt = $("[_id=gap]", main); 
			self.gapElt.val(self.gap).change(function(event) {
				self.gap = $(event.target).val();  
				self._updateVisibleValue("nbr", $(".nbr.slider").parent(), self.nbr);
				self._showPeriod(self.minus - self.nbr, self.minus);
			});
			$(".nbr.slider", main).slider({
				min : 5,
				max : 15,
				value : self.nbr,
				slide : self._handleSlider.bind(self)
			});
			self._updateVisibleValue("nbr", $(".nbr.slider").parent(), self.nbr);
			
			$(".minus.slider", main).slider({
				min : -10,
				max : 0,
				value : self.minus,
				slide : self._handleSlider.bind(self)
			});
			self._updateVisibleValue("minus", $(".minus.slider").parent(), self.minus);
			
			self.period = $("[_id=from-to]", main);
			
			$(".period.slider", main).slider({
				range : true,
				min : -25,
				max : 0,
				values : [self.minus - self.nbr, self.minus],
				slide : self._handlePeriodSlider.bind(self)
			});
			self._showPeriod(self.minus - self.nbr, self.minus);

			$("legend", main).click(function(event) {
				$(event.target).next().toggle();
			});
			
			$("input[type=button]", main).button().click(function(event) {
				self._initRelatedWidgets();
				$(self.$query).query("searchForTrends", self.gap, self.nbr, (self.minus * -1), self.fl);
			});
			
			var df = result.data.responseHeader.params["trends.df"];
			var pivots = result.data.facets;
			for (key in pivots) {
				var pivot = pivots[key];
				if (pivot && typeof pivot != "number" && pivot.buckets && pivot.buckets.length > 0) {
				    var trendDiv = $("<div></div>");
				    trendDiv.appendTo(self.element);
                    trendDiv.trend({data: pivot.buckets, params: result.params, rw: o.rw, dateField: df, fieldName: key});
				}
			}
			self.show();
		},

		_handlePeriodSlider : function(event, ui) {
			this.minus = ui.values[1];
			this.nbr = (ui.values[0] - ui.values[1]) * -1;
			this._showPeriod(ui.values[0], ui.values[1]);
		},

		_showPeriod : function(from, to) {
			$("[_id=from-to]", this.element).text(this.getVisRelDate(from) + "    \u21d2   " + this.getVisRelDate(to));
		},
		
		_handleSlider: function(event, ui) {
			var type = $(ui.handle.parentElement).hasClass("minus") ? "minus" : "nbr";
			this._updateVisibleValue(type, $(ui.handle).parents("td"), ui.value);
		},
		
		_updateVisibleValue: function(type, elt, value) {
			var next = $(elt).next();
			if (type == "minus") {
				var date = this.getRelativeDate(value);
				next.text(this.getDateString(date));
			} else {
				var select = $("[_id=gap]", this.element)[0];
				var i = select.selectedIndex;
				var opt = select.options[i];
				var unit = $(opt).attr("_label");
				next.text(value + " " + unit);
			}
		},
		
		getDateString: function(date) {
			var format = $("option:selected", this.gapElt).attr("_format");
			var dateStr = $.datepicker.formatDate(format, date);
			return dateStr;
		},
		
		getVisRelDate: function(value) {
			var date = this.getRelativeDate(value);
			return this.getDateString(date);
		},
		
		getRelativeDate: function(value) {
			var d = new Date();
			if (this.gap == "DAY") {
				d.setDate(d.getDate() + value); 
			} else if (this.gap == "MONTH") {
				d.setMonth(d.getMonth() + value);
			} else if (this.gap == "YEAR") {
				d.setFullYear(d.getFullYear() + value);
			}
			return d;
		}
		

	}, es.baseClass));
}(jQuery));

/**
 * Trend widget
 * 
 */
(function($) {
	$.widget("esci.trend", $.extend({
		// default options
		options : {
			dateField : "", 
			field : "", 
			gap : "", // DAY, MONTH, YEAR ...
			nbrOfPeriods : 6,
			template : "#trendsTableTmpl",
			data : {},
			rw: {query: null}	// related query widget
		},


		_create : function() {
			var self = this;
			var o = self.options;
			var params = o.params;
			
			var rows = o.data;
			if (rows.length == 0) return;
			var wst = es.trends.strongSignalThreshold || 75;
			self.threshold = Math.round(rows.length * wst / 100) ;
			
			self.fieldName = o.fieldName; 
			var field = es.fields[self.fieldName];
			self.label = field ? field.label : self.fieldName;

			var main = self.element;
			var mainHtml = $("#trendsTmpl").tmpl({label: self.label});
			$(mainHtml).appendTo(main);
			
			$(".strongSignalThreshold.slider", main).slider({
				min : 50,
				max : 90,
				value : wst,
				slide : self._updateVisibleValue.bind(this),
				stop : self.dispatchRows.bind(this)
			});
			self.strongPercElt = $(".top-div caption span");
			self.WeakPercElt = $(".pws-div caption span");
			self.showPercents(wst);
			
			var html = $("#trendsTableTmpl").text();
			self.top = $(".top-div table", main);			// top values
			self.pws = $(".pws-div table", main);			// possible weak signals
			self.top.append(html);
			self.pws.append(html);
			
			self.topBody = $("tbody", self.top);
			self.pwsBody = $("tbody", self.pws);
			var rowHtml = $("#trendsRowTmpl").text();
			var rowTmpl = $.template(null, rowHtml);
			
			$("th:first-child", main).text(self.label);

			self.makeSortable();

			var periods = [];
			for (var i = 0; i < rows.length; i++) {
				var row = rows[i];
				var values = [];
				$(row[o.dateField].buckets).each(function (index, elt) {
					if (i == 0) {
						periods.push(elt.val);
					}
					values.push(elt.count);
				});
				if (row.rslope > 0) {
					row.cls = "trend-up";
				} else if (row.rslope < 0) {
					row.cls = "trend-down";
				}
				var tr = $.tmpl(rowTmpl, row);
				if (i < self.threshold) {
					self.topBody.append(tr);
				} else {
					self.pwsBody.append(tr);
				}
				tr.data("values", values);
				tr.data("info", {a: row.a, b: row.b});
			}
			$(".trends-table").trigger("update");
			self.drawSparkLines();
			self.top.addClass("ten-rows");
			self.pws.addClass("ten-rows");
			
			$(".trends-table select", main).change(function(event) {
				var i = event.target.selectedIndex;
				var opt = event.target.options[i];
				var sort = [[[$(opt).attr("_col"), $(opt).attr("_sort")]]];
				$(event.target).parents("table").trigger("sorton", sort);
				self.drawSparkLines();
			});
			
			self.prepTooltip(periods);
			$(".trends-table tbody", self.element).click(self.selectItem.bind(self));
			
			self._checkTrigger("create", self.element);
		},
		
		prepTooltip: function(periods) {
			var format = $(".trends-controls select option[value=" + this.options.params["trends.gap"] + "]").attr("_format");
			var chartCols = [];
			for (var i = 0; i < periods.length; i++) {
				var date = new Date(periods[i]); 
				periods[i] = $.datepicker.formatDate(format, date);
				chartCols.push({name: periods[i], title: i});
			}
			this.chartCols = chartCols;
			var html = $("#trendsTooltipTmpl").tmpl({periods: periods});
			$("#trends-tooltip").html(html);
//			$(".spark").mouseenter(this.feedTooltip.bind(this));
			$(".spark").click(function(event) {
				this.feedTooltip(event);
				$("#trends-tooltip").dialog({width: 600, show: "scale", hide: "explode"});
			}.bind(this));
		},
		
		feedTooltip: function(event) {
			var elt = $(event.target).parents("tr");
			var values = elt.data("values");
			var tr = $("#trends-tooltip tr");
			for (var i = 0; i < tr.length; i++) {
				var td = $("td:last-child", tr[i]);
				td.text(values[i]);
			}
			var rows = [];
			var a = elt.data("info").a;
			var b = elt.data("info").b;
			var mm = new Array(values.length);
			var y = new Array(values.length);
			for (var x = 0; x < values.length; x++) {
				y[x] = a * x + b;
				if (x == 0) {
					mm[0] = values[0];
				} else if (x == 1) {
					mm[1] = (values[0] + values[1]) / 2;
				} else {
					mm[x] = (values[x - 2] + values[x - 1] + values[x]) / 3;
				}
			}
			rows.push({title: es.$t("Values"), values: values});
			rows.push({title: es.$t("Moving Average"), values: mm});
			rows.push({title: es.$t("Linear regression"), values: y});
			this._showLineChart(rows);
		},
		
	    _showLineChart: function(rows) {
		    var self = this;
		    var horzField = "Period"; 
		    var vertField = this.label; 
		    var w = 200;
		    var h = 200;
		    var elt = $(".trends-chart", "#trends-tooltip");
		    elt.empty();
	        eschart.createLineChart(elt.get(0), w, h, {
				rows : rows,
				cols : self.chartCols,
				horzField : horzField,
				vertField : vertField,
				showLabels: true,
				labelsPos: -130,
				margins: {top: 20, right: 20, bottom: 20, left: 150},
				strokeWidth: 2,
				labelsFontSize: "0.8em"
			});
        },
		   
		selectItem: function(event) {
			var self = this;
			var elt = event.target;
			if (elt.tagName == "TD" && elt.cellIndex == 0) {
				var value = $(elt).text();
				if (value) {
					this._initRelatedWidgets();
					$(this.$query).query('addFilter', event, {
						field : self.fieldName,
						label : self.label,
						realValue : value,
						visibleValue : value
					});
				}
			}
		},
		
		drawSparkLines: function() {
			$(".trends-table", this.element).each(function(index, table) {
				$("tbody tr:nth-child(-n+10)", table).each(function(i, tr) {
					if ($(".spark canvas", tr).length == 0) {
						var values = $(tr).data("values");
						$(".spark", tr).sparkline(values, {
							type : "line",
							width : 50,
							height: 15
						});
					}
				});
			});
		},

		_updateVisibleValue: function(event, ui) {
			this.showPercents(ui.value);
		},
		
		showPercents: function(value) {
			this.strongPercElt.text(value + "%");
			this.WeakPercElt.text((100 - value) + "%");
		},
		
		dispatchRows: function(event, ui) {
			$(".trends-table tbody").each(function() {
				if (this.rows.length > 0) {
					$(this).parent().trigger("sorton", [[[1, 1]]]);
				}
			});
			
			$(".trends-table select").val("freq");
			var totalNbr = this.options.data.length;
			var topNbr = this.topBody[0].childNodes.length;
			var pwsNbr = this.pwsBody[0].childNodes.length;
			var topNbr2 = Math.round(totalNbr * ui.value / 100);
			var pwsNbr2 = totalNbr - topNbr2;
			if (topNbr > topNbr2) {
				var rows = this.topBody.find("tr");
				for (var i = topNbr - 1; i >= topNbr2; i--) {
					this.pwsBody.prepend(rows[i]);
				}
			} else if (topNbr < topNbr2) {
				var rows = this.pwsBody.find("tr");
				for (var i = 0; i < pwsNbr - pwsNbr2; i++) {
					this.topBody.append(rows[i]);
				}
			}
			$(".trends-table").trigger("update");
			this.drawSparkLines();
		},
		
		moveRows: function(from, fromRow, toRow) {
			var rows = from.find("tr");
			var table = $("<table />");
			var tbody = $("<tbody />").appendTo(table);
			for (var i = toRow; i >= fromRow; i--) {
				tbody.prepend(rows[i]);
			}
			return tbody;
		},
		
		makeSortable: function() {
			$(".trends-table", this.element).tablesorter({
				headers : {
					0 : {sorter : false},
					1 : {sorter : false},
					4 : {sorter : false},
					5 : {sorter : false}
				},
		        textExtraction: function(node) {
		        	var value = $(node).attr("_value") || $(node).html();
		            return value; 
		        } 
			})
			.addClass("tablesorter");
		},

		destroy : function() {
		   $.Widget.prototype.destroy.apply(this, arguments); // default destroy
		}
	}, es.baseClass));
}(jQuery));