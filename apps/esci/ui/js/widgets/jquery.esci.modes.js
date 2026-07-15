(function($) {
	$.widget("esci.modes", $.extend({
		// default options
		options : {
			modes : [],
			template : null,
			display: "div",
			rw : {
				query : null,
				results : null
			}
		},

		_create : function() {
			var self = this;
			self.hmodes = {};

			var o = self.options;
			if (o.modes.length == 0) {
				o.modes = [{type : "list", title : es.$t("List")}];
				if (es.clusters && es.clusters["carrot.title"] && es.clusters["carrot.snippet"]) {
					o.modes.push({type: "clusters", title : es.$t("Clusters")});
				}
				if (Modernizr.svg) {
					if (es.graph && es.graph.title && es.graph.facet) {
						o.modes.push({type: "graph", title : es.$t("Graph")});
					}
					if (es.calendar && es.calendar.fieldName) {
						o.modes.push({type: "calendar", title : es.$t("Calendar")});
					}
					if (es.treeMap && es.treeMap.facets) {
						o.modes.push({type: "treeMap", title : es.$t("TreeMap")});
					}
					if (es.trends && es.trends.dateField) {
						o.modes.push({type: "trends", title : es.$t("Trends")});
					}
				}
				
			}
			o.modes = o.modes.concat(self._getPivots());
			o.modes = o.modes.concat(self._getMotions());
			if (o.display == "div") {
				this._initModesDiv(o.modes);
			} else {
				this._initButtons(o.modes);
			}
			self.element.addClass("esci esci-modes");
		},

		_getPivots : function() {
			var a = [];
			if (es.pivots) {
				for (name in es.pivots) {
					if (name != "_params") {
						var pivot = es.pivots[name];
						pivot.type = name;
						pivot.isPivot = true;
						a.push(pivot);
					}
				}
			}
			return a;
		},

		_getMotions : function() {
			var a = [];
			if (es.motions) {
				for (name in es.motions) {
					var motion = es.motions[name];
					motion.type = name;
					motion.isPivot = false;
					a.push(motion);
				}
			}
			return a;
		},

		_initModesDiv : function(modes) {
			var self = this;
			var btn = $(self.element); 
			btn.button({icons: {secondary: "ui-icon-triangle-1-s"}}).click(function(event) {
				self.modesDiv.css({left: btn.position().left + "px", top: btn.position().top + btn.height() + 3 + "px"});
				self.modesDiv.toggle(300);
			});
			self.modesDiv = self.modesDiv || $("<div id='modes-menu' />").css({
				display: "none",
				position: "absolute",
				cursor: "pointer",
				top: "55px",
				"z-index": 10000
			}).addClass("ui-widget-content menu-div")
			.data("relatedButton", btn[0])
			.appendTo(btn.parent());
			
			$(modes).each(function(index, mode) {
				var modeHtml = mode.isPivot && Modernizr.svg ? "<span class='normal tr-label'>" + mode.title + "</span><span class='chart'>" + es.$t("Chart") + "</span>" : mode.title; 
				$("<div/>").html(modeHtml).appendTo(self.modesDiv).click(function(event) {
					btn.button("option", "label", mode.title);
					self._checkTrigger("select", event, $(this).data("item.mode"));
					self.modesDiv.hide();
				}).data("item.mode", mode);
			});
			
			self._hideOnDocumentClick(btn[0], self.modesDiv);
			self._hideOnDocumentKeyPress(self.modesDiv);
		},
		
		_initButtons : function(modes) {
			var self = this;
			$(modes).each(function(index, mode) {
				self._addMode(index, mode);
			});
			self.element.buttonset();
		},

		_addMode : function(index, mode) {
			var self = this;

			var input = $("<input name='mode' type='radio'></input>")

			.attr("id", "mode" + index).appendTo(this.element);

			$("<label/></label>").html(mode.title).attr("for", "mode" + index).click(function(event) {
				self._checkTrigger("select", event, $(this).data("item.mode"));
			}).data("item.mode", mode)

			.appendTo(this.element);

			this.hmodes[mode.type] = input[0];
		},

		select : function(mode) {
			var input = this.hmodes[mode];
			if (input) {
				input.checked = true;
			}
			if (this.options.display == "div") {
				var modeObj = this._getMode(mode);
				if (modeObj) {
					this.element.button("option", "label", modeObj.title);
				}
			} else {
				this.element.buttonset("refresh");
				
			}

		},

		doSelect : function(event, mode) {
			this._initRelatedWidgets();
			mode.view = $(event.target).hasClass("chart") ? "chart" : "normal";
			this.element.button("option", "label", mode.title);
			$(this.$query).query('setMode', event, mode);
		},

		refresh : function() {
			$("label", this.element).removeClass("ui-state-active");
			if (this.options.display == "div") {
				this.element.button("option", "label", es.$t("List"));
			}
		},
		
		_getMode : function(modeName) {
			var self = this;
			var o = self.options;
			if (!self.hash) {
				self.hash = {};
				for (var i = 0; i < o.modes.length; i++) {
					var mode = o.modes[i];
					self.hash[mode.type] = mode;
				}
			}
			return self.hash[modeName];
		}

	}, es.baseClass));
}(jQuery));
