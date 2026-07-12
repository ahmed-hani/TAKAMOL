(function(){

	/**
	* Extend the document with the method under the given name if it doesn't currently exist.
	*
	* @private
	*/
	function doc_append(name, method)
	{
		if(!document[name])
			document[name] = method;
	}
	
	/**
	* Returns an element with a specific NameSpace.
	*
	* @name 			createElementNS
	* @param ns 		NameSpace string
	* @param eltName	Element name			
	*/
	doc_append("createElementNS", function(ns, eltName){ 
        var elt = this.createElement(eltName); 
        elt.namespaceURI = ns; 
        return elt; 
	});
	
	
	// style prototype
	try {
		if (!CSSStyleDeclaration.prototype.getProperty) {
		    CSSStyleDeclaration.prototype.getProperty = function(a) {
		        return this.getAttribute(a);
		    };
		}
		
		if (!CSSStyleDeclaration.prototype.setProperty) {
		    CSSStyleDeclaration.prototype.setProperty = function(a,b) {
		        return this.setAttribute(a,b);
		    };
		}
		
		if (!CSSStyleDeclaration.prototype.removeProperty) {
		    CSSStyleDeclaration.prototype.removeProperty = function(a) {
		        return this.removeAttribute(a);
		    };
		}
	} catch (e) {
		
	}
	
	
	// date prototype
	if (!Date.prototype.toISOString) {
		Date.prototype.toISOString = function() {
			return this.toJSON();
		};
	}
	
	// Element prototype
	/*
	if (!Element.prototype.addEventListener) {
		Element.prototype.addEventListener = function(type, fct, capture) {
			console.log(type, fct);
			if (type == "DOMContentLoaded") {
				type = "onreadystatechange";
			}
			this.attachEvent(type, fct);
		};
	}
	*/

})();