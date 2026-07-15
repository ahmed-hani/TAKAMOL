/**
 * This widget contains the filters list. It allows the user to manage them by choosing AND / OR / NOT operators 
 * and to delete or clear filters
 */
(function( $ ) {
			$.widget("esci.filters", $.extend({
			// default options
     	    options: {
			    filters:[],
				template: "#filtersTmpl",
				rw: {query: null}
	 	    },
			
			_create: function() {
				var self = this;
				var o = self.options;
				self.multi = false;
				this.refresh(o.filters);
				self.element.addClass("esci esci-filters");
			},
			
			doRemove: function(event, data) {
				this._initRelatedWidgets();
				$(this.$query).query('removeFilter', event, data.index);
			},
			
			toggleActive: function(event) {
				this._initRelatedWidgets();
				if (this.multi) {
					$("#filters-oper").button("enable");
					$("#filters-apply").button("enable");
				} else {
					$("#filters-oper").button("disable");
					$("#filters-apply").button("disable");
				}
			},
			
			/**
			 * Refresh the filters list using the "filters" argument
			 * 
			 * @param filters
			 * 		Array of filters having the following structure :
			 * 		{
			 * 			field: .. ,			// field name 
			 * 			gap: .. ,			// for ranges 
			 * 			index: .. ,			// position in the array
			 * 			label: .. , 		// field label
			 * 			realValue: .. , 	// the value which be used for filtering
			 * 			visibleValue: .. ,	// the visible value that will be displayed
			 * 		}		
			 */
			
			getFilters: function() {
				return this.options.filters;	
			},
			
			refresh: function(filters) {
			    var self = this;
				var o = self.options;
				self.element.empty();

				$(self.$query).query('setFilters', filters);
				self.options.filters = filters;

				for (var i = 0; i < filters.length; i++) {
					var curFilter = filters[i];
					if (curFilter.visibleValues) {
						var oper = (curFilter.oper && curFilter.oper == " && ") ? " +  " : " , ";
						var separ = "</span>" + oper + "<span class='val'>";
						curFilter.visibleValue = "<span class='val'>" + curFilter.visibleValues.join(separ) + "</span>";
					}
				}

                if (filters.length >= 0) {      // we use now >= in order to show the filters bloc even if it is empty
    				self.element
    					.html($(o.template).tmpl({filters:filters}))
    					
    					.find(".delFilter").each(function( index, item ) {
    					    var filter = filters[index];
    					    filter.index = index;
    					    $(item).click(function(event) {
    					    	self._checkTrigger("remove", event, $(this).data("item.filter"));
    						})
    						.data("item.filter",filter);
    					});
    				$("#filters-multi").button({text: false, icons: {primary: "ui-icon-suitcase"}}).click(function(event) {
    					self._initRelatedWidgets();
    					self.multi = !self.multi;
                        $(self.$query).query('setMulti', event, self.multi);
    					self.toggleActive(event);
    				});
    				$("#filters-oper").button({text: false, icons: {primary: "ui-icon-refresh"}}).click(function(event) {
    					var tr = $("tr.selected", "#filters-table");
    					if (tr.length == 0) {
    						alert("Please select a filter");
    					} else {
    						var index = $(tr).index();
    						var oper = $("div.ui-widget-content", "#filters").tmplItem("data").data.filters[index].oper || " || ";
    						oper = oper == " || " ? " && " : " || ";
    						$("div.ui-widget-content", "#filters").tmplItem("data").data.filters[index].oper = oper;
    						$(self.$query).query("setFilterOperator", index, oper);
    						self.refresh($(self.$query).query("getFilters"));
    					}
    				});
    				$("#filters-not").button({text: false, icons: {primary: "ui-icon-cancel"}}).click(function(event) {
    					var tr = $("tr.selected", "#filters-table");
    					if (tr.length == 0) {
    						alert("Please select a filter");
    					} else {
    						$(tr).toggleClass("not-operator");
    						var isNegated = $(tr).hasClass("not-operator"); 
    						$("div.ui-widget-content", "#filters").tmplItem("data").data.filters[$(tr).index()].negated = isNegated;
    						$(self.$query).query("setFilterNegated", $(tr).index(), isNegated);
    					}
    				});
    				$("#filters-clear").button({text: false, icons: {primary: "ui-icon-closethick"}}).click(function(event) {
    					$(self.$query).query("clearFilters");
    				});
    				$("#filters-apply").button({text: false, icons: {primary: "ui-icon-check"}}).click(function(event) {
    					$(self.$query).query("search", null, null, true);
    				});

    				var multi = $(this.$query).query('getMulti', null); // get the multi value from the query widget
    				$("#filters-multi")[0].checked = multi; // apply it to the checkbox button
    				$("#filters-multi").button("refresh");
    				self.toggleActive(null);
    				
    				$("#filters tr.item-filter").click(function(event, tr) {
    					$(this).siblings().removeClass("selected");
    					$(this).addClass("selected");
    				});
				}				
			
			}
			
		}, es.baseClass));
}( jQuery ) );
