(function($) {
	$.widget("esci.actions", $.extend({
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

			var o = self.options;
			if (o.actions.length == 0) {
				o.actions = [ {
					type : "csvExport",
					title : es.$t("CSV Export"),
					wt : "csv",
					extra: ""
				}, {
					type : "excelExport",
					title : es.$t("Excel Export"),
					wt : "excel",
					extra: "&csv.separator=;"
//					extra: "&csv.separator=%09"
				}, {
					type : "docExport",
					title : es.$t("Documents Export"),
					wt : "docs",
					extra: ""
				} ];
			}
			if (es.actions) {
				for (var i = 0; i < es.actions.length; i++) {
					var action = es.actions[i];
					action.cls = "param-" + i;
					o.actions.push(action);
				}
			}
			
			this._initActionsDiv(o.actions);
			self.element.addClass("esci esci-actions");
		},

		_initActionsDiv : function(actions) {
			var self = this;
			var btn = $(self.element); 
			btn.button({icons: {secondary: "ui-icon-triangle-1-s"}}).click(function(event) {
				self.actionsDiv.css({left: btn.position().left + "px", top: btn.position().top + btn.height() + 3 + "px"});
				self.actionsDiv.toggle(300);
			});
			self.actionsDiv = self.actionsDiv || $("<div />").css({
				display: "none",
				position: "absolute",
				cursor: "pointer",
				"z-index": 10
			}).addClass("ui-widget-content menu-div")
			.data("relatedButton", btn[0])
			.appendTo(btn.parent());
			
			$(actions).each(function(index, action) {
				var actionHtml = action.title; 
				var div = $("<div/>"); 
				$(div).html(actionHtml).appendTo(self.actionsDiv).click(function(event) {
					self._checkTrigger("select", event, $(this).data("item.action"));
					self.actionsDiv.hide();
				}).data("item.action", action);
				if (action.cls) {
					$(div).addClass(action.cls);
				}
			});
			
			self._hideOnDocumentClick(btn[0], self.actionsDiv);
			self._hideOnDocumentKeyPress(self.actionsDiv);
		},

		doSelect : function(event, action) {
			this._initRelatedWidgets();
			var base = window.location.protocol + "//" + window.location.host + ES_CONTEXT;
			if (action.text) {
				var text = $.tmpl("<div>" + action.text + "</div>", {context: base, ids: es.selArray.join(",")}).text();
				if (action.type == "javascript") {
					eval(text);
				} else if (action.type == "url") {
					if (action.target == "New Window") {
						var form = this._getFormFromUrl(text);
						form.appendTo($("body")).hide();
						form.submit();
					} else if (action.target == "Dialog Box") {
						var parts = text.split("?");
						var div = $("<div />");
						var params = parts.length <= 1 ? null : parts[1];
						$.post(parts[0], params, function(data, status, resp) {
							$(div).html(resp.responseText);
							$(div).dialog({width: 600});
						}, "html");
					}
				}
			} else if (action.wt != "docs") {
				$(this.$query).query('listExport', action);
			} else {
				if (es.selArray && es.selArray.length > 0) {
					var params = "indexName=" + es.core.substr(1) + "&ids=" + es.selArray.join(",") + "&uris=" + es.exportParams.URIs;
					var url = base + "/rest/esca/export";
	                $.post(url, params, function(data) {
	                    var csrf = "";
	                    <if "${se.CSRFId}" != "">
	                    csrf = "&CSRFId=${se.CSRFId}";
	                    </if>
	                	var path = data.replace(/\\/g, "/");
	                	var html = "<p>" + es.$t("Click To Get Results") + "</p>"
	                			 + "<p><a href='" + base + "/" + data + csrf + "'  target='_blank'>${tr.DownloadFile}</a></p>";
	                	$("<div class='download-dlg' />").html(html).dialog();
	                });
					
				}
			}
		},
		
		_getFormFromUrl: function(url) {
			var form = null;
			
			var parts = url.split("?");
			var app = parts[0];
			if (parts.length <= 1) {
				alert("The action must have at least 1 parameter");
			} else {
				form = $("<form />");
				form.attr("action", app);
				form.attr("method", "post");
				form.attr("target", "_blank");
				var params = parts[1].split("&");
				$(params).each(function(index, param) {
					var p = param.indexOf("=");
					if (p > -1) {
						var name = param.substr(0, p);
						var value = param.substr(p + 1);
						$("<input type='hidden' />")
							.attr("name", name)
							.val(value)
							.appendTo(form);
					}
				});
			}
			return form;
		},

		refresh : function() {
			$("label", this.element).removeClass("ui-state-active");
		},
		
		_getAction : function(actionName) {
			var self = this;
			var o = self.options;
			if (!self.hash) {
				self.hash = {};
				for (var i = 0; i < o.actions.length; i++) {
					var action = o.actions[i];
					self.hash[action.type] = action;
				}
			}
			return self.hash[actionName];
		}

	}, es.baseClass));
}(jQuery));
