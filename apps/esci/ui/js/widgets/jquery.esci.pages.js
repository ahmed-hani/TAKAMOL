(function( $ ) {
			$.widget("esci.pages", $.extend({
			// default options
     	    options: {
				pageCount :0,
				currentPage : 1,
		        template : "#pagingTmpl",
				select :"",
				rw : {query: null}
	 	    },
   
			_create: function() {
				var self = this;
				var o = self.options;
				
				self.element.addClass("esci esci-pages ui-state-default");
				this.load(o);
			},
			
			load: function(pages) {
				var self = this;
			    var o = self.options;
				
				o.pageCount = pages.pageCount;
				o.currentPage = pages.currentPage;
				var firstVis =1;
				if (o.currentPage > 10) {
				    firstVis = o.currentPage - 10;
				}
				
				var lastVis = firstVis + 20;
				var items = [];
				for (var i = 1; i <= o.pageCount; i++) {
					if ((i >= firstVis && i <= lastVis) || i == 1 || i == o.pageCount) {
						items.push({index: i});
					}
				}
				
				var obj = $.extend({}, o ,{pages:items});
				self.element
				.html($(o.template).tmpl(obj))
				.find(".esci-page-item").each(function( index, item ) {
						$(item).click(function(event) {
						    var pg = $(this).text() ? $(this).text() * 1 : $(this).data("item.page").index;  
						    self._gotoPage(event, pg);
						    return false;
						} )
						.data("item.page", items[index]);
 				});

				self.element
				.find(".esci-page-prev").each(function( index, item ) {
                    $(item).click(function(event) {
                        self.previous();  
                        return false;
                    });
                });
				
				self.element
				.find(".esci-page-next").each(function( index, item ) {
                    $(item).click(function(event) {
                        self.next(event);  
                        return false;
                    });
                });
			},
			
			doSelect: function(event, index) {
				this._initRelatedWidgets();
				$(this.$query).query('gotoPage', event, index);
			},
			
			next: function(event) {
			    var self = this;
                var o = self.options;
				if (o.currentPage < o.pageCount) {
				    self._gotoPage(event,  o.currentPage +1);
				}
			},
			
			previous: function(event) {
			    var self = this;
                var o = self.options;
				if (o.currentPage > 1) {
				    self._gotoPage(event, o.currentPage -1);
				}
				
			},
			
			_gotoPage: function(event, index) {
			    var self = this;
			    var o = self.options; 
				if (index <= o.pageCount) {
					self._checkTrigger("select", event, index);
				}
			},
			
			destroy: function() {
			   $.Widget.prototype.destroy.apply(this, arguments); // default destroy
			}
		}, es.baseClass));
	}( jQuery ) );