(function($) {
	$.widget("esci.sort", $.extend({
		// default options
		options : {
			actions : [],
			template : null,
			display: "div",
			rw : {
				query : null,
				results : null
			}
		},

		_create : function() {
			var self = this;
			self.hactions = {};
			if (es.sort == null) {
				es.sort = {};
			}
			
			var o = self.options;
			if (o.actions.length == 0) {
				var a = [];
				a.push({label: es.$t("Default Sort"), fields: es.sort.defaultFields || "", type: "defaultFields"});
				if (es.sort.predefined && es.sort.predefined.length > 0) {
					$(es.sort.predefined).each(function(index, item) {
						a.push({label: item.label, fields: item.fields, type: "predefined"});
					});
				}
				if (es.sort.fieldSelection && es.sort.availSortFields) {
					$(es.sort.availSortFields).each(function(index, item) {
						a.push({label: item.label, fields: item.fields, type: "availSortField"});
					});
				}
				o.actions = a;
			}
			this._initActionsDiv(o.actions);
			self.element.addClass("esci esci-sort");
		},

		_initActionsDiv : function(actions) {
			var self = this;
			var btn = $(self.element); 
			btn.button({icons: {secondary: "ui-icon-triangle-1-s"}}).click(function(event) {
				self.actionsDiv.css({left: btn.position().left + "px", top: btn.position().top + btn.height() + 3 + "px"});
				self.actionsDiv.toggle(300);
			});
			self.actionsDiv = self.actionsDiv || $("<div id='sort-div' />").css({
				display: "none",
				position: "absolute",
				cursor: "pointer",
				"z-index": 10
			}).addClass("ui-widget-content menu-div")
			.data("relatedButton", btn[0])
			.appendTo(btn.parent());
			
			$(actions).each(function(index, action) {
				var actionHtml = $("<span/>").html(action.label);
				var icon = $("<span />");
				icon.addClass("ui-button-icon-primary ui-icon");
				if (action.type != "availSortField") {
					icon.addClass("ui-icon-gear");
				} else {
					icon.addClass("ui-icon-arrow-1-n desc");
					action.ad = "asc";
				}
				$("<div/>")
					.append(icon)
					.append(actionHtml)
					.addClass(action.type)
					.appendTo(self.actionsDiv)
					.click(function(event) {
						self._checkTrigger("select", event, $(this).data("item.action"));
						self.actionsDiv.hide();
					})
					.data("item.action", action);
			});
			
			self._hideOnDocumentClick(btn[0], self.actionsDiv);
			self._hideOnDocumentKeyPress(self.actionsDiv);
		},

		doSelect : function(event, action) {
			this._initRelatedWidgets();
			$("div", this.actionsDiv).removeClass("ui-state-hover");
			
			var sf = action.fields;
			if (action.type == "availSortField") {
				var span = $("span:first-child", event.currentTarget);
				var ad = span.hasClass("asc") ? "desc" : "asc";
				if (ad == "desc") {
					span.removeClass("ui-icon-arrow-1-s asc");
					span.addClass("ui-icon-arrow-1-n desc");
				} else {
					span.removeClass("ui-icon-arrow-1-n desc");
					span.addClass("ui-icon-arrow-1-s asc");
				}
				sf += " " + ad;
			}
			$(event.currentTarget).addClass("ui-state-hover");
			$(this.$query).query('setSortFields', sf);
		},

		refresh : function() {
			$("label", this.element).removeClass("ui-state-active");
		}
		
	}, es.baseClass));
}(jQuery));
