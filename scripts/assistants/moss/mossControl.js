function ControlFactory_getSpecificControl(controlTypeUpper, controlParams) {
	var control = null;

	switch (controlTypeUpper) {
	case "MOSS":
		control = new ControlMoss(controlParams);
		break;

	}
	return control;
}

/*-------------   ControlMapping --------------*/

try {

	ControlMoss.prototype = new ControlGeneric;
	ControlMoss.prototype.constructor = ControlMoss;
	ControlMoss.superclass = ControlGeneric.prototype;

}

catch(e) {}

ControlMoss.CONTROLTYPE = "moss";
/**
 * Creates a new instance of ControlMoss.
 * 
 * 
 */
function ControlMoss(controlValue) {
	this.location =null;
	this.pathvalue=null;
	this.pathlabel=null;

	this.init(controlValue);
}



//location
ControlMoss.prototype.getlocation = function() {
	if (this.location == null) {
	      this.location = decodeURIComponent(this.getParam("location", ""));
	    }
	return this.location;
} 
//pathvalue
ControlMoss.prototype.getpathvalue = function() {
	if (this.pathvalue == null) {
	      this.pathvalue = this.getParam("pathvalue", "");
	    }
	return this.pathvalue;
} 
//pathlabel column name in moss
ControlMoss.prototype.getpathlabel = function() {
	if (this.pathlabel == null) {
	      this.pathlabel = this.getParam("pathlabel", "");
	    }
	return this.pathlabel;
} 

/**
 * Set value from string.
 * 
 * @param {ESField}
 *            field the field to treat
 * @param {String}
 *            obj the value to set
 * 
 * @see ESField#setValueFromString
 */
ControlMoss.prototype.setValue = function(field, obj) {

	if(this.getpathvalue()){
		field.getRecord().getField(this.getpathvalue()).setValueFromString(obj.pathvalue);
	}
	if(this.getpathlabel()){
		field.getRecord().getField(this.getpathlabel()).setValueFromString(obj.pathlabel);
	}
	
}

/**
 * This method display Moss assistance via apps/esnet/templates/mossControl.htm template
 * 
 * @param {ESField}
 *            field the field which need assistance
 */
ControlMoss.prototype.display = function(field) {
	var url = "ESNETUtilities?Command=showMossControl&Template=apps/esnet/templates/mossControl.htm";
	    url+="&location="+this.getlocation();	
		url+="&pathvalue="+this.getpathvalue();
		url+="&pathlabel="+this.getpathlabel();
		
	showAssistant(url, "ChooseMoosFolder", field.getAssistObj(), 420,420 );
}



