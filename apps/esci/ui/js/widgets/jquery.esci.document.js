/*
 * jQuery ESCI Results
 *
 * http://docs.jquery.com/UI/Button
 *
 * Depends:
 *	jquery.ui.core.js
 *	jquery.ui.widget.js
 */
(function($) {
	$.widget("esci.document", $.extend({
		// default options
		options : {
			mainQuery : null,
			template : "#docTmpl",
	        //Access to standard ES templates
	        esAccess: null,
	        //ViewName : if present, il replaces the table name part in the key of and indexed document
	        viewName: null,
			rw : {query: null, results : null}
		},

		_create : function() {
			var self = this;
			var o = self.options;
			this.element.addClass("esci esci-document");
			self.element.click(function(event) {
				var resObj = o.rw.results;
				var isAction = resObj.results("procClick", event);
				if (isAction) {
					self.element.dialog("close");
				}				
			});
			 var vns = {};
			 if (o.viewName) {
				 var a = o.viewName.split(",");
				 for (var i = 0; i < a.length; i++) {
					 var parts = a[i].split(":");
					 if (parts.length == 2) {
						 vns[parts[0]] = parts[1];
					 }
				 }
			 }
			 self.viewNames = vns;
		},

		destroy : function() {
			$.Widget.prototype.destroy.apply(this, arguments); // default destroy
		},

		load : function(results) {
			var doc = results.docs[0];
			this._displayDoc(doc);
		},

		_displayDoc : function(doc) {
			if (!doc.id)
				return;
			if ($.isArray(doc.id)) {
				doc.id = doc.id[0];
			}
			var uri = doc.id;
			var parts = (uri.indexOf("#0;") > -1) ? uri.split("#0;") : uri.split("-");
			if (parts.length == 3 ) {
				this.element.empty();

				var dbname = parts[0];
				var tablename = this.viewNames[parts[1]] || parts[1];
				var code = parts[2];
				
				var esTmpl = window.ES_ACCESS_TMPL || "Records/frmOneRecord";
				var url = "../../../../ShowPage?UseFM=yes&Template=" + esTmpl;
                url += "&CSRFId=${se.CSRFId}";
				url += "&DBName=" + dbname;
				url += "&TableName=" + tablename;
				url += "&Code=" + code;
				url += "&Mode=VIEW";

				var $iframe = $('<iframe></iframe>').attr("border", "0").attr("style", "margin:0; padding:0; border-width:0; border-style:none; scrolling:none").attr("width",
						"100%").attr("height", "99%").attr("src", url);

				this.element.append($iframe);

			} else {
				this.element.html($(this.options.template).tmpl({
					results : [ doc ]
				}));
			}
			this.element.find(".esci-result").data("item.result", doc);
			this.dlg = this.element.dialog({width: $("body").width() - 200, height: $("body").height() - 160});
		},

	}, es.baseClass));
}(jQuery));
