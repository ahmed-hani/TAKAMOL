(function( $ ) {
			$.widget("esci.rangeFilter", $.extend({
			
			// default options
     	    options: {
	 	    },
   
			_create: function() {
				var self = this;
				var o = self.options;
				var step =  o.step || 1;
				var minRange =  (o.minRangeStep || 1) * step;
				self.element.addClass("esci esci-staticFilter esci-rangeFilter facet").attr("_filterId", o.id);
				
				var values = [o.min, o.max];
				
				self.amount = $('<input type="text" id="amount"  size="30"  style="border:0; color:#f6931f; font-weight:bold; margin-left: 8px;" />');
				self.amount.keypress(function(event) {
				    if (event.which === 13) {
				        var values = $(this).val().split(/ *- */);
				        self._checkTrigger("change", event, self._getFilter(values));
				    }
				});
				$("<p></p>")
				.append($('<label for="amount" class="tr-label">' + o.label + '</label>'))
				.append(self.amount)
				.appendTo(self.element);
				
				self.range = $("<div style='width: 92%; margin: 0 0 5px 10px;'></div>")
				.appendTo(self.element)
				.slider({
		            range:true,
		            min: o.min,
                    max: o.max,
                    orientation : o.orientation,
                    step: step,
                    values:values,
                    slide: function(event,ui) {
                        var gap = ui.values[1] - ui.values[0];
                        if (gap <minRange) {
                            return false;
                        }
                        self._processHeader(ui.values);
                        self._checkTrigger("slide", event, ui);
                    },
                    change : function(event, ui) {
                    	if (!self.innerModif) {
                            self._checkTrigger("change", event, self._getFilter(ui.values));
                    	}
                    }
		        });
		        self._processHeader(self.range.slider("values"));
				self._checkTrigger("init", null, self._getFilter(values));
	 	    },	
	 	    
	 	    _getFilter : function(values) {
	 	        var self = this;
                var o = self.options;
                
	 	        var filter =  {id:o.id, field:o.field, label: o.label};
	 	        filter.visibleValue = $(self.amount).val();
	 	        filter.criteria = "[" + values[0] + " TO " + values[1] + "]";
                if (o.criteria) {
                	if ($.isFunction(o.criteria)) {
                        filter.criteria = o.criteria(values);
                	} else {
                		filter.criteria = "(" + "[" + values[0] + " TO " + values[1] + "] " + o.criteria + ")";
                	}
                }
                return filter;
            },
	 	    
	 	    _processHeader : function(values) {
	 	         var self = this;
                 var o = self.options;
                 var unit = o.unit || "";
	 	         self.amount.val( values[ 0 ] + unit + " - "  + values[ 1 ] + unit);
	 	    },
	 	    
	 	    reset: function(event) {
				var self = this;
				var o = self.options;
				self.innerModif = true;
				self.range.slider("values", 0, o.min);
				self.range.slider("values", 1, o.max);
				self._processHeader([o.min, o.max]);
				self.innerModif = false;
	 	    },
	 	    
	 	    doSlide: function(event, obj) {
	 	    	//nothing to do
	 	    },
  
	 	    doChange: function(event, obj) {
	 	    	//nothing to do
	 	    },
  
	 	    doInit: function(event, obj) {
	 	    	//nothing to do
	 	    },
  
			destroy: function() {
			   $.Widget.prototype.destroy.apply(this, arguments); // default destroy
			}
		}, es.baseClass));
	}( jQuery ) );