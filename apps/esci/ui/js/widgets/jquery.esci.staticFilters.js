(function( $ ) {
            $.widget("esci.staticFilters", $.extend({
            
            // default options
            options: {
                filters : [], 
                ids : null,
                rw : {query: null}
            },
            
            _create: function() {
                var self = this;
                var o = self.options;
                
                self.element.addClass("esci esci-staticFilter ui-widgets");
                
                self.element.empty();
                $(o.filters).each(function( index, filter ) {
                      var toAdd = true;
                      var id = filter.id;
                      
                      if (id && o.ids) {
                          toAdd = false;
                          $(o.ids).each(function( index, item) {
                              if (id == item) {
                                  toAdd = true;                                      
                              }    
                          });
                      }
                      
                      if (toAdd) {
                        self.addFilter(filter);
                      }
                });
            },
            
            addFilter: function(filter) {
                var self = this;
                
                var staticFilter = $('<div class="ui-widget-content"></div>')
                .appendTo(self.element);
                
                if (filter.type == "range") {
                    staticFilter.rangeFilter(
                        $.extend({}, filter, {
                            change: function (event, filter) {
                            	self._checkTrigger("change", event, filter);
                            },
                            init : function (event, filter) {
                            	self._checkTrigger("init", event, filter);
                            }
                        })
                    );
                }
                else if (filter.type == "time"){
                    staticFilter.timeLine(
                        $.extend({}, filter, {
                            select:function (event, filter) {
                            	self._checkTrigger("change", event, filter);
                            },
                            reset:function (event, filter) {
                            	self._checkTrigger("reset", event, filter);
                            }
                        })
                    );   
                }
            },
            
            resetFilter : function(filterId) {
                var elt = $("[_filterId=" + filterId + "]");
                if ($(elt).hasClass("esci-rangeFilter")) {
                	$(elt).rangeFilter("reset");
                } else {
                	$(elt).timeLine("reset");
                }
            },
            
            doChange : function (event, filter) {
            	this._initRelatedWidgets();
            	filter.type = "static";
                $(this.$query).query('setStaticFilter', event, filter);
            },
            
            doReset : function (event, filter) {
            	this._initRelatedWidgets();
                $(this.$query).query('resetStaticFilter', event, filter);
            },
            
            doInit : function (event, filter) {
            	this._initRelatedWidgets();
               	$(this.$query).query('initStaticFilter', event, filter);
            }
            
    	}, es.baseClass));
}( jQuery ));
