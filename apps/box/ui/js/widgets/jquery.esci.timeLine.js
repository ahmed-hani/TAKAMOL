(function( $ ) {
			$.widget("esci.timeLine", $.extend({
			// default options
     	    options: {
			    filter : {},
			    select : {},
			    rw: {query: null}
	 	    },
   
			_create: function() {
					var self = this;
					var o = self.options;
					
                    if (o.criterias) {
                        var $reset = $("<div class=\"esci-timeLine-resetFilter\"></div>")
                        .css("background", "none repeat scroll 0% 0% rgb(235, 239, 249)")
                        .css("margin-bottom", "4px")
                        .css("margin-bottom", "8px")
                        .append("<span class=\"esci-timeLine-resetLabel\"></span>")
                        .hide();
                        
                        self.element
                        .addClass( "esci esci-staticFilter esci-timeLine ui-widget")
                        .attr("_filterId", o.id)
                        .append($reset);

                        $("<label>Période : </label>").appendTo(self.element);

                        var $table = $("<select></select>")
                        .addClass("esci-timeLine-container")
                        .attr("width", "200px")
                        .appendTo(self.element);
                        
                        $("<option></option>")
                        .appendTo($table);

                        $(o.criterias).each(function(index, criteria){
                            $( "<option></option>" )
                            .text(criteria.label)
                            .data("criteria", criteria)
                            .appendTo($table);
                        });
                        
                        $(".esci-timeLine-container").change(function (event) {
                            var crit = $(this).find("option:selected").data("criteria");
                            if (crit) {
                                var lbl = crit.label;
//                                self._hideContainer(lbl);
                                self._checkTrigger("select", event, {id:o.id, field : o.field, label: o.label, criteria: crit.criteria, visibleValue: lbl, type: "static"});
                            }
                        });
                    }
	 	    },
	 	    
	 	    _hideContainer: function(label){
	 	       var self = this;
	 	       self.element.find(".esci-timeLine-container").hide();
	 	       
	 	       self.element.find(".esci-timeLine-resetLabel")
	 	       .html("<b>" + label + "</b>");
	 	       
	 	       self.element.find(".esci-timeLine-resetFilter").show();
	 	    },

	 	    reset : function(event) {
	 	    	this._resetFilter(event);
	 	    },
	 	    
            _resetFilter: function(event){
	 	       	var self = this;
            	this._initRelatedWidgets();
	 	       	self.element.find(".esci-timeLine-resetFilter").hide();
	 	       	self.element.find(".esci-timeLine-resetLabel").empty();
	 	       	self.element.find(".esci-timeLine-container").show();
	 	    },
	 	    
	 	    doSelect: function(event, obj) {
	 	    	//nothing to do
	 	    },
	 	   
			destroy: function() {
			   $.Widget.prototype.destroy.apply(this, arguments); // default destroy
			}
		}, es.baseClass));
	}( jQuery ) );