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
			if (parts.length == 3 && this.options.esAccess) {
				this.element.empty();

    			var dbname = parts[0];
    			var tablename = this.viewNames[parts[1]] || parts[1];
    			var code = parts[2];
    
    			var esTmpl = window.ES_ACCESS_TMPL || "Records/frmOneRecord";
    			var url = "../../../../ShowPage?UseFM=yes&Template=" + esTmpl;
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
			
			var HTML_doc = "<div class='document-container'>";
			HTML_doc += "<div class='document-docContainer'><a href='javascript:document_Close()'>Ouvrir le menu</a></div>";
			HTML_doc += "<div class='document-actionContainer'><ul>"
				+"<li><a href='javascript:document_Back()'><img src='../images/icons/record_back.png'>Retour à la liste</a></li>"
				+"<li><a href='javascript:document_FullPage()'><img src='../images/icons/record_fullpage.png'>Document en pleine page</a></li>"
				+"<li><a href='../../../../SAEManager?Action=EventLogManagerReportCompareSignatures&Template=apps/sae/Templates/signatures/compare.htm&ObjectURI=esdb:///dPortal/EVERARCHIVES/"+code+"'><img src='../images/icons/record_signature.png'>Signature</a></li>"
				+"<li><a href='#'><img src='../images/icons/record_journal.png'>Journal</a></li>"
				+"</ul></div>";
			HTML_doc += "<div class='document-recordContainer'>";

/*
			HTML_doc += "<div class='document-label1'><b>"+doc.fields[0]+"</b>"+doc.fields[0]+"</div>";
				+"<h1><img src='../images/icons/doctype_facture.png'>"+doc.fields.TYPE_DOSSIER.value+"</h1>";
			HTML_doc += "<div class='document-label1'><b>Description : </b>"+doc.fields.DESCRIPTION.value+"</div>";
			HTML_doc += "<div class='document-label2'><b>Société : </b>"+doc.fields.SOCIETE.value+"</div>";
            HTML_doc += "<div class='document-label2'><b>Date d'archivage : </b>"+doc.fields.DATE_ARCHIVAGE.value+"</div>";
*/
			HTML_doc += "</div>";
			HTML_doc += "</div>";
			this.element.find(".esci-result").html(HTML_doc);

			//this.element.find(".esci-result").data("item.result", doc);
			hideLayers();
	        $("#docRes").fadeIn();
		},

	}, es.baseClass));
}(jQuery));
