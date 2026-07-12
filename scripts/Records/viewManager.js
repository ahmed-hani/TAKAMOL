function viewManager(id) {
  this.init(id);
}


/**
 * Get the value of one custom attribute.
 *
 * @param {String} attributeName  the attribute name
 *
 * @return  the custom attribute value, null if the custom attribute doesn't exist
 * @type String
 */
viewManager.prototype.getAttribute = function(attributeName) {
  return document.body.getAttribute('csATTRIBUTE_' + attributeName);
}

/**
 * Set a custom attribute.
 *
 * @param {String} attributeName   the attribute name
 * @param {String} attributeValue  the attribute value
 */
viewManager.prototype.setAttribute = function(attributeName, attributeValue) {
  document.body.setAttribute('csATTRIBUTE_' + attributeName , attributeValue);
}


viewManager.prototype.init = function (id) {        
  this.id = id;
  this.view = null;
  this.oldView = null;
  this.defaultViewCode = null;
  this.configuration =null;
}

  
viewManager.prototype.resetConfiguration = function () {
  var configuration = this.configuration;
  if (configuration) {
    configuration.reset();
  }
}

viewManager.prototype.initConfiguration = function () {
  try { 
    configuration =  viewManager_initConfiguration(this);
    this.configuration = configuration;
  }
  catch(e){}
}

viewManager.prototype.saveConfiguration = function () {
  var configuration = this.configuration;
  if (!configuration) {
    this.initConfiguration();
  }
  if (configuration) {
    configuration.save();
  }
}


viewManager.prototype.getParamConfiguration = function (paramName, defaultValue) {
  var paramValue = null;
  var configuration = this.configuration;
  if (configuration) {
    paramValue = configuration.getParamValue(paramName, defaultValue);
  }
  if (!paramValue && defaultValue) {
    paramValue = defaultValue;
  }
  return paramValue;
}



viewManager.prototype.getFrame = function (frameId) {
  try {
    return viewManager_getFrame(frameId);
  }
  catch (e) {}
}

viewManager.prototype.getId = function () {
  return this.id;
}

viewManager.prototype.getView = function() {
  return this.view;
}

viewManager.prototype.getOldView = function() {
  return this.oldView;
}


viewManager.prototype.getViewCode = function() {
  var viewCode = null;
  var view = this.view;
  if (view) {
    viewCode = view.getViewCode();
  }
  return viewCode;
}

viewManager.prototype.getViewID = function() {
  var viewCode = null;
  var view = this.view;
  if (view) {
    viewCode = view.getViewID();
  }
  return viewCode;
}

viewManager.prototype.getOldViewCode = function() {
  var oldviewCode = null;
  var oldView = this.oldView;
  if (oldView) {
    oldviewCode = oldView.getViewCode();
  }
  return oldviewCode;
}

viewManager.prototype.getOldViewID = function() {
  var oldviewCode = null;
  var oldView = this.oldView;
  if (oldView) {
    oldviewCode = oldView.getViewID();
  }
  return viewCode;
}

viewManager.prototype.setView = function(viewCode) {
  try {
    viewManager_doBeforeSetView(this, viewCode);
  }
  catch (e) {}
  if (viewCode) {
    if (this.getViewCode() != viewCode) {
      this.oldView = this.view;
      this.view= new view(this, viewCode);
      try {
        viewManager_doAfterSetView(this)
      }
      catch (e) {}
    }
  }
}


viewManager.prototype.setAutoView = function(obj) {
  try {
    return viewManager_setAutoView(this, obj)
  }
  catch (e) {}
}

viewManager.prototype.getWidth = function() {
  try {
    return viewManager_getWidth(this)
  }
  catch (e) {}
}

viewManager.prototype.getHeight = function() {
  try {
    return viewManager_getHeight(this)
  }
  catch (e) {}
}

viewManager.prototype.setDefaultViewCode = function(viewCode) {
  this.defaultViewCode = viewCode;
}

viewManager.prototype.getDefaultViewCode = function() {
  return this.defaultViewCode;
}

  

function view(manager, viewCode) {
  this.viewCode = viewCode;
  this.manager = manager;
  this.obj = document.getElementById('ViewManager.' + manager.getId() + '.' + viewCode);
  //alert(this.obj);
  view.prototype.getViewID = function () {
    return this.viewCode;
  }
  
  view.prototype.getViewCode = function () {
    return this.viewCode;
  }
  
  view.prototype.getViewSupCode = function () {
    return this.viewSupCode;
  }
  
  view.prototype.getObj = function() {
    return this.obj;
  }
}


 