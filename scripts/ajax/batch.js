Dynamic.require('scripts/ajax/prototype.js'); 
Dynamic.require('scripts/ajax/YAHOO.js'); 
Dynamic.require('scripts/ajax/connection.js'); 

Batch = function() {};

Batch.prototype = {
  win: null,
  target: null,
  hid: null,
  per: null,
  req: null,
  
  execute: function(event, code, title, url, target, x, y) {
      var callback = {
		  success: this.doComplete,
		  failure: this.handleFailure,
		  scope: this
      };
  
	  //this.win = target;
	  this.target = target;
	  if (target.tagName != 'DIV') {
	    var left = x || '0';
	    var top = y || '0';
		if (event != null) {
		  left = Event.pointerX(event);
		  top = Event.pointerY(event);
		}
		this.win = getDiv(code, left, top, '300', '120');
		this.win.style.position = 'absolute';
		this.win.style.border = '2px solid green';
		target.body.appendChild(this.win);
	  } else {
	    Element.show(this.win);
	  }
	  this.per = new Ajax.PeriodicalUpdater(this.win, "jsp/progress.jsp", {method: "get", parameters: "code=" + code, frequency: 1, decay: 2});  
	  //this.req = new Ajax.Request(url, {method: 'get', onComplete: this.doComplete});
	  this.req = YAHOO.util.Connect.asyncRequest('GET', url, callback);
  },
  
  doComplete: function() {
	  //alert(this.req.responseText);
	  this.per.stop();
	  this.newId = this.win.id + '-end';
	  this.win.id = this.newId;
	  // alert('fin de batch');
	  var closediv = '<p align="center" style="cursor: pointer; text-decoration: underline; color: blue; font-size: 0.9em;"  onclick="var elt=document.getElementById(\'' + this.newId + '\'); elt.parentNode.removeChild(elt);">close</p>';
	  this.win.innerHTML = this.req.conn.responseText + closediv;
	  // Element.remove(this.hid);
	  /*
	  if (this.target == null) {
	    //Element.remove(this.win);
	    Element.hide(this.win);
	  } else {
	    Element.hide(this.win);
	  }
	  */
  },
  
  handleFailure: function() {
    alert('failure');
  }
}

function getDiv(id, left, top, width, height) {
  var div = document.createElement('DIV');
  div.id = id;
  div.style.left = left;
  div.style.top = top;
  div.style.width = width;
  div.style.height = height;
  div.style.backgroundColor = 'white';
  return div;
}

function removeNode(eltName) {
  element = $(eltName);
  element.parentNode.removeChild(element)
}