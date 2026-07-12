(function( $ ) {
            $.widget("esci.relatedSearches", $.extend({
            // default options
            options: {
                searches : [],
                select :"",
                rw : {query: null}
            },
  
            _create: function() {
                var self = this;
                var o = self.options;
                
                self.element.addClass("esci esci-relatedSearches");
            },
            
            load: function(searches) {
                var self = this;
                var o = self.options;
                self.element.empty();
                if (!searches || searches.length == 0) {
                	return;
                }

                var $div = $("<div></div>").html("<b>Related Searches : </b>");
                self.element.append($div);
                 
                $(searches).each(function( index, item ) {
                    var $a = $("<a href=\"#\"></a>")
                    .html(item.label)
                    .click(function (event) {
                    	self._checkTrigger("select", event, item.value);
                    })
                    .data("item.search", item )
                    .append("&nbsp;")
                    .appendTo($div);
                });
                
            },
            
            doSelect: function(event, query) {
            	this._initRelatedWidgets();
                $(this.$query).query('search', event, query);
            },
            
            destroy: function() {
               $.Widget.prototype.destroy.apply(this, arguments); // default destroy
            }
    	}, es.baseClass));
    }( jQuery ) );