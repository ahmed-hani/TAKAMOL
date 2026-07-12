Ajax.ESAutocompleter = Class.create();
Object.extend(Object.extend(Ajax.ESAutocompleter.prototype, Autocompleter.Base.prototype), {
  initialize: function(element, update, url, options) {
    this.baseInitialize(element, update, options);
    this.options.asynchronous  = true;
    this.options.onComplete    = this.onComplete.bind(this);
    this.options.defaultParams = this.options.parameters || null;
    this.url                   = url;
    this.blankToken            = false;
    Event.observe(this.element, "click", this.doClick.bindAsEventListener(this));
  },

  doClick: function(event) {
    this.changed = false; 
    this.hasFocus = true;  
    this.blankToken = true;
    this.startIndicator();
    this.getUpdatedChoices();
  },
  
  getUpdatedChoices: function() {
    entry = encodeURIComponent(this.options.paramName) + '=';  
    if (!this.blankToken) {
      entry += encodeURIComponent(this.getToken());
    } else {
      this.blankToken = false;
    }

    this.options.parameters = this.options.callback ?
      this.options.callback(this.element, entry) : entry;

    if(this.options.defaultParams) 
      this.options.parameters += '&' + this.options.defaultParams;

    new Ajax.Request(this.url, this.options);
  },

  onComplete: function(request) {
    this.updateChoices(request.responseText);
  }

});
