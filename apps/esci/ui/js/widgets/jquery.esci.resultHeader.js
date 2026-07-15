/*
 * jQuery ESCI Results
 *
 * http://docs.jquery.com/UI/Button
 *
 * Depends:
 *	jquery.ui.core.js
 *	jquery.ui.widget.js
 */
(function( $ ) {
    $.widget("esci.resultsHeader", $.extend({
       // default options
       options: {
    		template : "#resultHdrTmpl",
    		rw : {results: null}
       },
       
       _create: function() {
    	   this.element.addClass("esci esci-resultsHeader");
       },
       
       destroy: function() {
           $.Widget.prototype.destroy.apply(this, arguments); // default destroy
       },
       
       load: function(result) {
           var self = this;
           var o = self.options;
           self.element
           .fadeOut("fast", function() {
               self.element
               .html($(o.template).tmpl(result));
               self._addRows(result.params.rows);
               $("input[type=checkbox]", self.element).click(function(event) {
            	   self._initRelatedWidgets();
            	   self.$results.results("checkAll", event.target.checked);
               });
               self.setNbrOfSelectedItems();
               $("#sel-span button").button().click(function(event) {
            	   $("input[type=checkbox]", self.element).attr("checked", false);
            	   self._initRelatedWidgets();
            	   self.$results.results("uncheckAll");
               });
           })
           .fadeIn("fast");
       },
       
       
       //Triggers
       doSetRows: function(event, rows) {
           this._initRelatedWidgets();
           $(this.$query).query('setRows', event, rows);
       },
       
       setNbrOfSelectedItems: function() {
    	   var nbr = es.selArray.length;
    	   $("#sel-nbr").html(nbr);
    	   if (nbr > 0) {
    		   $("#sel-span").show();
    	   } else {
    		   $("#sel-span").hide();
    	   }
       },

       _addRows : function(rows) {
           var self = this;
           
           var target = self.element;
           var div = self.element.children(".res-count");
           
           if (div) {
               target =  $("<span></span>");
               div.append(target);
           }
           
           if ($("#esci-rows").length == 0) {
               $("<label style='margin-left:3%'>" + es.$t("Number of lines / page") + "</label>")
		   .appendTo(target);
               $("<select>" +
                 "<option value=\"20\">20</option>" +
                 "<option value=\"50\">50</option>" +
		 		"<option value=\"100\">100</option>" +
		 		"<option value=\"200\">200</option>" +
                 "</select>")
                   .val(rows)
                   .change(function(event) {
                       self._checkTrigger("setRows", event, $(this).val());
                       
                   })
                   .appendTo(target);
           }
       }
	
	
    }, es.baseClass));
}( jQuery ) );
