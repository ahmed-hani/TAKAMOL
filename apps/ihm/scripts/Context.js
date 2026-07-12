  /**
   * @fileoverview This file describes Context class
   * @version $Revision
   */
  
  /**
   * Creates a new instance of Context from one HTML obj.    
   *
   * @class This class is a parameters container. 
   * @constructor
   * @param {DOM Object} obj    an HTML object 
   * 
   */  
  
   
  function Context(obj) {
    this.SEP_PARAMETER = ";";
    this.SEP_VALUE = "=";
    
    this.params = new Array();
    var params = obj.getAttribute("csParams");
    if (params) {
      //trim
      params=params.replace(/^[\s]+/g,"");
      params=params.replace(/[\s]+$/g,"");
      
      
      if (params.indexOf("[") == 0) {
        var idxSeparators = params.indexOf(this.SEP_PARAMETER);
        if (idxSeparators >0) {
          var separators = params.substring(0, idxSeparators);
          separators=separators.replace(/^[\s]+/g,"");
          separators=separators.replace(/[\s]+$/g,"");
          if (separators.length>2) {
            this.SEP_PARAMETER = separators.substring(1,2);
          }
          params = params.substring(idxSeparators+1);
        }
      }  
      
      var arrayParams = params.split(this.SEP_PARAMETER);
      for (var i=0; i<arrayParams.length; i++) {
         var idx = arrayParams[i].indexOf(this.SEP_VALUE);
         if (idx>0) {
           var aParamsName = arrayParams[i].substring(0, idx);
           var aParamsValue = arrayParams[i].substring(idx+1);
           this.params[aParamsName] = new Parameter(aParamsName, aParamsValue);         
        }      
      }
    }
  }  
  
  Context.prototype.getSeparatorString = function () {
    var sRet = "";
    if (this.SEP_PARAMETER != ";") {
      sRet+= "[" + this.SEP_PARAMETER + "];";
    }
    return sRet;
  }
  
  
  /**
   * Determine if context is empty.
   *                         
   * @return true if there is at least one parameter, false otherwise
   * @type boolean
   */
  Context.prototype.isEmpty = function () {
    var params =this.getAllParams();
    return  params.length==0;
  }
  
  /**
   * Get a parameter value  from its name.
   * @param {String} paramName  a paramName
   *                         
   * @return the parameter value
   * @type String
   */
  Context.prototype.getParam = function (paramName) {
    var paramValue = null;
    var param = this.params[paramName];
    if (param) {
      paramValue = param.getValue();
    }
    return paramValue;
  }
  

  Context.prototype.getAllParams = function () {
    var params = new Array();
    for (var i in this.params) {
        var param = this.params[i];
        if (param != null && param instanceof Parameter) {
            params.push(param);
        }
    }
    return params;
  }
  
  
  Context.prototype.setParams = function (paramName, paramValue) {
    var parameter  = new Parameter (paramName, paramValue);
    this.params[paramName]= parameter;
  }
  
  
  Context.prototype.getAllParamsString = function () {
    var sRet="";
    var params = this.getAllParams();
    for (var i=0; i<params.length; i++) {
      var param = params[i];
      if (param != null && param instanceof Parameter) {
        if (sRet.length>0) {
          sRet+=this.SEP_PARAMETER;
        }
        sRet+=param.getName() + this.SEP_VALUE + param.getValue();
      }
    }
    sRet = this.getSeparatorString() + sRet; 
    return sRet;
  }
  
  Context.prototype.updateForm = function (form) {
    var params = this.getAllParams();
    for (var i=0; i<params.length; i++) {
      var paramName = params[i].getName()
      var oInput =  form[paramName];
      if (!oInput) {
        if (document.all) {
          oInput = form.ownerDocument.createElement("<INPUT name=\"" + paramName + "\"/>");
        } 
        else {
          oInput = document.createElement("INPUT");
          oInput.setAttribute("name",paramName);
        }
        form.appendChild(oInput);
      }
      if (!oInput.value) {
        oInput.value = params[i].getValue();
      }
    }
  }
  
  

  
  
  function Parameter(name, value) {
    this.name = name;
    this.value = value;
    this.frm = null;
  }
  
  Parameter.prototype.getName = function () {
    return this.name;
  }
  
  Parameter.prototype.getValue = function () {
    return this.value;
  }
  
  
  