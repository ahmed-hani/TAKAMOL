(function($) {
	$.widget("esci.views", $.extend({
		// default options
		options : {
			views : [],
			template : null,
			display: "div",
			rw : {
				query : null,
				results : null
			}
		},

		_create : function() {
			var self = this;
			self.hviews = {};

			var o = self.options;
			if (o.views.length == 0) {
                o.views.push({type: "all", title : es.$t("all")});
                o.views.push({type: "facets", title : es.$t("facets")});
				o.views.push({type: "results", title : es.$t("results")});
			}
			if (o.display == "div") {
				this._initviewsDiv(o.views);
			} else {
				this._initButtons(o.views);
			}
			self.element.addClass("esci esci-views");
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

		_initviewsDiv : function(views) {
			var self = this;
			var btn = $(self.element); 
			btn.button({icons: {secondary: "ui-icon-triangle-1-s"}}).click(function(event) {
				self.viewsDiv.css({left: btn.position().left + "px", top: btn.position().top + btn.height() + 3 + "px"});
				self.viewsDiv.toggle(300);
			});
			self.viewsDiv = self.viewsDiv || $("<div id='views-menu' />").css({
				display: "none",
				position: "absolute",
				cursor: "pointer",
				top: "55px",
				"z-index": 10000
			}).addClass("ui-widget-content menu-div")
			.data("relatedButton", btn[0])
			.appendTo(btn.parent());
			
			$(views).each(function(index, mode) {
				$("<div/>").html(mode.title).appendTo(self.viewsDiv).click(function(event) {
					btn.button("option", "label", mode.title);
					self._checkTrigger("select", event, $(this).data("item.mode"));
					self.viewsDiv.hide();
				}).data("item.mode", mode);
			});

			self._hideOnDocumentClick(btn[0], self.viewsDiv);
			self._hideOnDocumentKeyPress(self.viewsDiv);
		},
		
		_initButtons : function(views) {
			var self = this;
			$(views).each(function(index, mode) {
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

			this.hviews[mode.type] = input[0];
		},

		doSelect : function(event, mode) {
            if(mode.type == 'home'){
                window.location='#';
                location.reload();
            }else if(mode.type == 'facets'){
                $("#main").css({"width" : "72%", left: "26%"});
                $("#left").css({"left" : "0", "width" : "25%"});
                $("#paging").css("left" , "5px");
                $("#main").animate({"left" : "101%"});
                $("#left").addClass("facets");
                $("#left").animate({"left": "0",  "width" : "98%"}, "slow");

            }else if(mode.type == 'all'){
                $("#left").removeClass("facets");
                $("#main").animate({"width" : "72%", left: "26%"}, "slow");
                $("#left").animate({"left" : "0", "width" : "25%"}, "slow");
                $("#paging").css("left" , "27%");
            }else if(mode.type =='results'){
                $("#main").css({"width" : "72%", left: "26%"});
                $("#left").css({"left" : "0", "width" : "25%"});
                $("#left").animate({"left": "-27%"});
                $("#left").removeClass("facets");
                $("#main").animate({"width" : "98%", left: "0"}, "slow");
                $("#paging").css("left" , "5px");
            }

			this._initRelatedWidgets();
			mode.view = "all";
			this.element.button("option", "label", mode.title);

		},

		refresh : function() {
			$("label", this.element).removeClass("ui-state-active");
			if (this.options.display == "div") {
				this.element.button("option", "label", es.$t("all"));
			}
		},
		
		_getViews : function(modeName) {
			var self = this;
			var o = self.options;
			if (!self.hash) {
				self.hash = {};
				for (var i = 0; i < o.views.length; i++) {
					var view = o.views[i];
					self.hash[mode.type] = mode;
				}
			}
			return self.hash[modeName];
		}

	}, es.baseClass));
}(jQuery));
