es.baseClass = {
	_initRelatedWidgets: function() {
		if (!this.options.rw ) return;
		var rw = this.options.rw;
		for (name in rw) {
			this._initRelatedWidget(name, rw[name]);
		}
	},
	
	_initRelatedWidget: function(name, value) {
		if (!this["$" + name] || this["$" + name].length == 0) {
			if (value != "none") {
				var widget = value || $(".esci-" + name);
				if (!widget || widget.length == 0) {
					//throw ("widget not initialized for [" + name + "]");
				} else {
	                this.setWidget(name, widget);
				}
			}
		}
	},
	
	// function to be used by descendants which use a button & a menu-div
	_hideOnDocumentClick: function(btn, div) {
		$(document).click(function(event) {
			if (event.target != btn && event.target.parentNode != btn) {
				div.hide(300);
			}
		});
	},
	
	// function to be used by descendants which use a button & a menu-div
	_hideOnDocumentKeyPress: function(div) {
		$(document).keyup(function(event) {
			if (event.keyCode == 27) {
				div.hide(300);
			}
		});
	},
	
	setWidget: function(name, widget) {
		this["$" + name] = widget;
		widget[name]("registerMe", this.widgetName, this.element);
	},
	   
	registerMe: function(name, widget) {
		this["$" + name] = widget;
	},
	
	get: function(name) {
		if (name) {
			return this[name];
		} else {
			return this;
		}
	},
	
	show: function() {
		$(this.element).show();
	},
	
	hide: function() {
		$(this.element).hide();
	},
	
    _checkTrigger: function(action, event, obj) {
        var self = this;
        var o = self.options;
        if (o[action])  {
            self._trigger(action, event, obj);
        }
        else {
        	var func = "do" + action.substr(0,1).toUpperCase() + action.substr(1);
        	if ($.isFunction(self[func])) {
                self["do" + action.substr(0,1).toUpperCase() + action.substr(1)](event, obj);
        	}
        }
    }
	
};