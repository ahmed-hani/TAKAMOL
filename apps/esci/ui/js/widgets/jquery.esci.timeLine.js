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
                        .css("background", "none repeat scroll 0% 0% #f2f2f2")
                        .css("margin-bottom", "4px")
                        .css("margin-bottom", "8px")
                        .css("padding", "5px")
                        .css("font-size", "1.2em")
                        .append("<span class=\"esci-timeLine-resetLabel\"></span>")
                        .hide();
                        
                        self.element
                        .addClass( "esci esci-staticFilter esci-timeLine ui-widget")
                        .attr("_filterId", o.id)
                        .append($reset);
                        
                        var $table = $("<table></table>")
                        .addClass("esci-timeLine-container")
                        .attr("width", "100%")
                        .attr("cellpadding", "0")
                        .attr("cellspacing", "0")
                        .appendTo(self.element);
                        
                        var trLabel = $("<tr></tr>")
                        .addClass( "esci-timeLine-row")
                        .appendTo($table);
                        
                        var trBorder = $("<tr></tr>")
                        .addClass( "esci-timeLine-row")
                        .appendTo($table);
                        
                        var width = 100/(o.criterias.length*2);
                        
                        
                        $(o.criterias).each(function(index, criteria){
                            $( "<td></td>" )
                            .html("<a href='#' class='tr-label'>" + criteria.label + "</a>")
                            .addClass( "esci-timeLine-label")
                            .attr("colspan", "2")
                            .attr("align", "center")
                            .appendTo(trLabel)
                            .data("criteria", criteria);
                            
                            
                            $("<td>&nbsp;</td>")
                            .addClass( "esci-timeLine-border")
                            .appendTo(trBorder)
                            .attr( "width",  width + "%");
                            
                            
                            $("<td>&nbsp;</td>")
                            .addClass( "esci-timeLine-border")
                            .appendTo(trBorder)
                            .attr( "width",  width + "%");
                            
                        });
                        
                        
                        $( ".esci-timeLine-border:not(:last)", this.element )
                        .css( "border-right",  "1px solid #99999a");
                     
                        
                        $( ".esci-timeLine-container", this.element )
                        .css( "border-left",  "1px solid #99999a")
                        .css( "border-right",  "1px solid #99999a")
                        .css( "border-bottom",  "1px solid #99999a");
                        
                        $(".esci-timeLine-label").click(function (event) {
                        	var lbl = $(this).data("criteria").label;
                            self._hideContainer(lbl);
                            self._checkTrigger("select", event, {id:o.id, field : o.field, label: o.label, criteria:$(this).data("criteria").criteria, visibleValue: lbl, type: "static"});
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