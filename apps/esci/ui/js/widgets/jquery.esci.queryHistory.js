/* jQuery ESCI Query 
 *
 * Depends on :
 *	jquery.ui.core.js
 *	jquery.ui.widget.js
 *  jquery.ui.autocomplete.js
 */

(function($) {

	$.widget("esci.queryHistory", $.extend({
		// default options
		options : {

		},

		_create : function() {
			var self = this;

			self.element.addClass("esci esci-queryHistory").append($("<div class='esci-queryHistory-header'>history</div>").click(function(event) {
				self._open(event);
				return false;
			}));

			self.ul = $("<ul class='ui-dialog-content ui-widget-content ui-corner-all' style='display: block; z-index: 10001; position: absolute;'></ul>").click(
					function(event) {
						self._close(event);
						return false;
					}).appendTo(self.element).hide();

		},

		add : function(query) {
			var self = this;
			var li = $("<li></li>");
			$("<a></a>").attr("href", query).html(query).click(function(event) {
				self._checkTrigger("setQuery", event, $(this).data("query"));
				return false;
			}).data("query", query).appendTo(li);
			self.ul.append(li);
		},

		// Triggers
		doSetQuery : function(event, query) {
			this._initRelatedWidgets();
			$(this.$query).query('search', event, query);
		},

		_open : function(event) {
			$(this.ul).show();
		},

		_close : function(event) {
			$(this.ul).hide();
		}

	}, es.baseClass));
}(jQuery));
