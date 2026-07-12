var ctx = "apps/graph";

var showURLAction="es.cls.flow.workflow.action.AddURL";
var SET_ATTRIBUTES_ACTION="es.cls.flow.workflow.action.task.SetAttributes";
////////////////////////////////////////////////////////
// WFShape
////////////////////////////////////////////////////////

Graphic.WFShape = Class.create();
Object.extend(Graphic.WFShape.prototype, Graphic.Group.prototype);

Graphic.WFShape.prototype._groupInitialize = Graphic.Group.prototype.initialize;

Object.extend(Graphic.WFShape.prototype, {
  initialize: function(renderer, mainChild) {
   
    this._groupInitialize(renderer);
    this.nodeType = "WFShape";
    this.canHoldText = true;
    this.canResize = true;
    this.canLink = true;
    this.inLinks = [];
    this.maxInLinks = 1;
    this.maxOutLinks = 1;
    this.mainChild = mainChild || new Graphic.Rectangle(renderer);
    this.mainChild.setFill({r: 200, g: 230, b: 255, a: 96});
    this.mainChild.setStroke({r: 0, g: 0, b: 255, a: 255, w: 0.5});
    this.setSize(10, 10);
    this.add(this.mainChild);
    
    //name
    this.textString = "";
    //Transitions array
    this.outLinks = [];
    //Link Points positions
    this.linkPoints = this._setLinkPoints();    
    
    return this;
  },
  
  getName: function() {
    return this.textString;
  },
  
  getBounds: function() {
    return Object.extend(this.getSize(), this.getLocation());
  },
  
  setBounds: function(x, y, w, h) {
    this.setLocation(x, y);
    this.setSize(w, h);
    if (this.mainChild) this.mainChild.setBounds(0, 0, w, h);
    return this;
  },

  getSize: function() {
    return {w: this.attributes.w || 0, h: this.attributes.h || 0};
  },
  
  getLocation: function() {
    var loc = {};
    if (this.renderer instanceof Graphic.MixedVMLRenderer) {
      loc = {x: this.attributes.x || 0, y: this.attributes.y || 0}; 
    } else {
      loc = {x: this.matrix.dx || 0, y: this.matrix.dy || 0};
    }
    return loc;
  },
    
  setSize: function(w, h) {
    this._setAttributes({w: w, h: h});
    if (this.mainChild) this.mainChild.setSize(w, h);
    this._centerText();
    return this;
  },
  
  setLocation: function(x, y) {
    this._setAttributes({x: x, y: y});
    this.translate(x, y);
  },
  
  setFill: function(attributes) {
    if (this.mainChild) this.mainChild.setFill(attributes);
    return this;
  },
  
  setStroke: function(attributes) {
    if (this.mainChild) this.mainChild.setStroke(attributes);
    return this;
  },

  setText: function(text) {
    if (this.text) {
      if (this.text.element.innerText) {
        this.text.element.innerText = text;
      } else {
        this.text.element.firstChild.nodeValue = text;
      }
    } else {
      this.text = new Graphic.Text(renderer);
      this.text.setTextValue(text);
      //this.text.setStroke({r: 255, g: 255, b: 255, a: 255, w: 0.1});
      this.text.setFill({r: 0, g: 0, b: 255});
      this.text.setFont(12, "sans-serif", "normal");
      this.add(this.text);
    }
    this.textString = text;
    this._centerText();
  },
  
  addInLink: function(link) {
    this.inLinks.push(link);
  },
  
  removeInLink: function(link) {
    var i = this.inLinks.indexOf(link);
    if (i > -1) {
      this.inLinks[i] = null;
    }
    this.inLinks = this.inLinks.compact();
  },
  
  getOutLinks: function(link) {
    return this.outLinks;
  },
  
  addOutLink: function(link) {
    this.outLinks.push(link);
  },
  
  removeOutLink: function(link) {
    var i = this.outLinks.indexOf(link);
    if (i > -1) {
      this.outLinks[i] = null;
    }
    this.outLinks = this.outLinks.compact();
  },
  
  cleanLinks: function() {
    for (var i = 0; i < this.inLinks.length; i++) {
      this.renderer.remove(this.inLinks[i]);
      this.inLinks[i].startShape.removeOutLink(this.inLinks[i]);
    }
    this.inLinks = [];  
    for (var i = 0; i < this.outLinks.length; i++) {
      this.renderer.remove(this.outLinks[i]);
      this.outLinks[i].endShape.removeInLink(this.outLinks[i]);
    }  
    this.outLinks = [];  
  },
  
  updateLinkPositions: function() {
    for (var i = 0; i < this.inLinks.length; i++) {
      var link = this.inLinks[i];
      var pos = this._getPosUsingSide(link, "end"); 
      link.drawLink();
    }
    for (var i = 0; i < this.outLinks.length; i++) {
      var link = this.outLinks[i];
      var pos = this._getPosUsingSide(link, "start");
      link.drawLink();
    }  
  },
  
  getLinkPoint: function(side) {
    var b = this.getBounds();
    var point;
    switch (side) {
    	case "n":
    		point = {x: b.x + b.w/2, y: b.y};
    		break;
    	case "e":
    		point = {x: b.x + b.w, y: b.y + b.h/2};
    		break;
    	case "s":
    		point = {x: b.x + b.w/2, y: b.y + b.h};
    		break;
    	case "w":
    		point = {x: b.x, y: b.y + b.h/2};
    		break;
    }
    return point;
  },
  
  setImage: function(url) {
    if (this.image) this.image.destroy();  
    this.image = new Graphic.Image(renderer);
    this.image.setSource(url, true);
    if (this.renderer instanceof Graphic.MixedVMLRenderer) {
      this.image.getRendererObject().appendChild(this.image.image);
    }
    this.add(this.image);
  },
  
  showLinkPoints: function() {
    var lp = this.linkPoints;
    for (var i = 0; i < lp.length; i++) {
      var clp = lp[i];
      var rect;
      if (clp.rect == null) {
        rect = new Graphic.Rectangle(this.renderer);
        rect.setFill({r: 0, g: 0, b: 255, a: 64});
        rect.setStroke({r: 0, g: 0, b: 255, a: 10, w: 5});
        var b = this.getBounds();
        var x = b.x + (b.w * clp.x / 100) - 2;
        var y = b.y + (b.h * clp.y / 100) - 2;
        rect.setBounds(x, y, 5, 5);
        rect.setClassName("linkPoint");
        this.renderer.add(rect);
        rect._lp = clp;
        clp.rect = rect;
        clp.shapeRef = this;
      } else {
        lp[i].rect.show();
      }
    }
  }, 
  
  hideLinkPoints: function() {
    if (this._MouseOver) return;
    var lp = this.linkPoints;
    for (var i = 0; i < lp.length; i++) {
      if (lp[i].rect != null) {
        this.renderer.remove(lp[i].rect);
        lp[i].rect = null;
      }
    }
  },
  
  _setLinkPoints: function() {
      var lp = [];
      lp.push({x: 50, y: 0, side: "n"});
      lp.push({x: 100, y: 50, side: "e"});
      lp.push({x: 50, y: 100, side: "s"});
      lp.push({x: 0, y: 50, side: "w"});
      return lp;
  },
  
  _getPosUsingSide: function(link, type) {
    var side, shape;
    if (type == "start") {
      side = link.startSide;
      shape = link.startShape;
    } else {
      side = link.endSide;
      shape = link.endShape;
    }
    var b = shape.getBounds();
    var pos;
    if (side == "n") {
      pos = {x: b.x + b.w/2, y: b.y};
    } else if (side == "e") {
      pos = {x: b.x + b.w, y: b.y + b.h/2};
    } else if (side == "s") {
      pos = {x: b.x + b.w/2, y: b.y + b.h};
    } else if (side == "w") {
      pos = {x: b.x, y: b.y + b.h/2};
    }
    return pos;
  },
  
  _centerText: function() {
    if (this.text) { 
      var b = this.getBounds();
      var tw = 0;
      try {
	      if (this.text.element.getComputedTextLength) {
	        tw = this.text.element.getComputedTextLength();
	      }
      }
      catch(e){}
      if (tw == 0 && this.textString.length > 0) tw = this.textString.length * 5;

      var tx = (b.w - tw)/2;
      var ty = this.renderer instanceof Graphic.MixedVMLRenderer ? b.h/2 - 5 : b.h/2 + 5;
      if (tx < 2) tx = 2;
      if (ty < 10) ty = 10; 
      this.text.setLocation(tx, ty);
      Element.setStyle(this.element, {textAlign: "center"});
      
      if (this.image) {
        this.image.setLocation(5, 5);
      }
    }
  },
  
  setNewShapeName: function(renderer) {
      var nt = this.nodeType.substr(2);
      var shapes = renderer.shapes();
      var names = [];
      var newName = this.nodeType;
      for (var i = 0; i < shapes.length; i++) {
          var shape = shapes[i];
          if (shape.textString) {
              var text = shape.textString;
              names[text] = "ok";
          }
      }
      for (var i = 1; i < 1000; i++) {
          if (names[nt + i] != "ok") {
              newName = nt + i;
              break;
          }
      }
      this.setText(newName);
  },
  
  addAction: function(action, before) {
      var jpdlNode = action.getJpdlNode();
      var event = jpdlNode.getEvent("");
      event.addAction(action);
  },
  
  getData: function() {
    return this.data;
  },
  
  setData: function(object) {
    this.data = object;
  },
  
  //TODO LPE REDEPLACER DANS WF.JS
  select:function() {
    $("shapeName").value = this.textString;
    selShape = this;
    $("shapeName").focus();
    $("shapeDesc").value = this.data.getDescription();
  },
  
  showDialog:function() {
    $("nodeForm").reset();
    $("dlg-content").appendChild($("node-div"));
    TabsNode.activate(0);
    $("nodeName").value = this.textString;
    $("nodeDesc").value = this.data.getDescription();
    this.prefix = 'node';
  },
  
  
  update:function() {
    this.textString = $F("nodeName");
    this.data.setDescription($F("nodeDesc"));
  },
  
  close:function() {
    $("hidden-divs").appendChild($("node-div"));
  }
  //FIN
  
});


////////////////////////////////////////////////////////
// WFTask
////////////////////////////////////////////////////////

Graphic.WFTask = Class.create();
Object.extend(Graphic.WFTask.prototype, Graphic.WFShape.prototype);

Graphic.WFTask.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFTask.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFTask";
    this.eltName = "task-node";
    this.maxInLinks = 10;
    this.maxOutLinks = 10;
    this.setSize(100, 50);
    this.setText("Task");
    this.setImage(ctx + "/images/wf/task.gif");
    
    this.data = new Jpdl.TaskNode();
    
    return this;
  },
  
  setRoundCorner: function(rx, ry) {
    if (this.mainChild) this.mainChild.setRoundCorner(rx, ry);
    return this;
  },
  
  showDialog:function() {
    $("taskForm").reset();
    $("dlg-content").appendChild($("task-div"));
    TabsTask.activate(0);
    $("taskName").value = this.textString;
    $("taskDesc").value = this.data.getDescription();
    TabsTask.unhideTab(2);
    TabsTask.unhideTab(3);
    TabsTask.unhideTab(5);
    
    var task = this.data.getTask();
    var assignment = task.getAssignment();
    $("assignment").value = assignment.getParameterValue("expression");
    
    var duedate = task.duedate;
    if (duedate) {
        duedateParams = duedate.split(" ");
        if (duedateParams.length > 2) {
            $("dueDate").value = duedateParams[0];
            $("dueDate-unit").value = duedateParams[2];
        }
    }
    //initialisation 
    showHideTMParameters();
    showHideTBParameters();
    $("tm-dbname").value = ""; 
    $("tm-tablename").value = ""; 
    
    var event  = task.getEvent("task-create");
    if (event) {
       var action = event.getAction("es.cls.flow.workflow.action.ModifyRecord");
       if (action) {
           $("tm-activate").checked = true;
           showHideTMParameters();
           var parameterDBName = action.getParameter("dbname");
           if (parameterDBName) {
                $("tm-dbname").value = parameterDBName.value;
           }
           
           var parameterTableName = action.getParameter("tablename");
           if (parameterTableName) {
                $("tm-tablename").value = parameterTableName.value;
           }
       } 
       //basket
       action = event.getAction(SET_ATTRIBUTES_ACTION);
       if(action) {
           $("tb-activate").checked = true;
           showHideTBParameters(); 
           copyFromActionToField(action,"dbname","tb-dbname");
           copyFromActionToField(action,"tablename","tb-tablename");
           copyFromActionToField(action,"code","tb-code");
           copyFromActionToField(action,"basket","tb-basket");
       }
       //add url management
       action = event.getAction(showURLAction);
       if (action) {
    	   var url = action.getParameter("value");
    	   $("taskURL").value=url.value;
    	   var display = action.getParameter("name");
    	   $("taskURLDisplay").value = display.value;
       }
    
    }
    this.prefix = 'task-node';
  },
  
  update:function() {
    this.textString = $F("taskName");
    this.data.setDescription($F("taskDesc"));
    
    var task = this.data.getTask();
    var assignment = new Jpdl.Assignment("es.cls.flow.workflow.bpm.ESAssignmentHandler");
    var parameter = new Jpdl.Parameter("expression", $F("assignment"));
    assignment.setParameters([parameter]);
    
    task.assignment = assignment;
    task.setDuedate($F("dueDate"), $F("dueDate-unit"), true);
    //add management of task url
    if(!$("tm-activate").checked && $("taskURL").value=="" && !$("tb-activate").checked) {
        var event  = task.getEvent("task-create");
        if (event) {
            task.removeEvent(event);
        }
        var eventEnd = task.getEvent("task-end");
        if (eventEnd) 
        	 task.removeEvent(eventEnd);
    } else {
        var event  = task.getEvent("task-create");
    	if (!event) {
            event = new Jpdl.Event("task-create");
            task.addEvent(event);
        }
    	if($("taskURL").value!="") {
	    	var action = event.getAction(showURLAction);
	    	if(action == null) {
	            action = new Jpdl.Action();
	            action.setClassName(showURLAction);
	            event.addASCC(action);
	    	}
	        action.setParameter(new Jpdl.Parameter("value", $("taskURL").value));
	        action.setParameter(new Jpdl.Parameter("name", $("taskURLDisplay").value));
    	} else {
	    	event.removeASCC(showURLAction);
    	}
    	if($("tm-activate").checked) {
	        var action = event.getAction("es.cls.flow.workflow.action.ModifyRecord");
	        if (action == null) {
	            action = new Jpdl.Action();
	            action.setClassName("es.cls.flow.workflow.action.ModifyRecord");
	            event.addASCC(action);
	        }
	        action.setParameter(new Jpdl.Parameter("dbname", $F("tm-dbname")));
	        action.setParameter(new Jpdl.Parameter("tablename", $F("tm-tablename")));
        
	        var eventEnd = task.getEvent("task-end");
	        if (!eventEnd) {
	            eventEnd = new Jpdl.Event("task-end");
	            task.addEvent(eventEnd);
	        }
	        var actionEnd = eventEnd.getAction("es.cls.flow.workflow.action.SetRecordAttributes");
	        if (actionEnd == null) {
	            actionEnd = new Jpdl.Action();
	            actionEnd.setClassName("es.cls.flow.workflow.action.SetRecordAttributes");
	            eventEnd.addASCC(actionEnd);
	        }
    	} else {
	        event.removeASCC("es.cls.flow.workflow.action.ModifyRecord");
	        var eventEnd = task.getEvent("task-end");
	        if (eventEnd)
	        	task.removeEvent(eventEnd);
    	}
    	if($("tb-activate").checked) {
    		var action = event.getAction(SET_ATTRIBUTES_ACTION);
 	        if (action == null) {
 	            action = new Jpdl.Action();
 	            action.setClassName(SET_ATTRIBUTES_ACTION);
 	            event.addASCC(action);
 	        }
 	        action.setParameter(new Jpdl.Parameter("dbname", $F("tb-dbname")));
 	        action.setParameter(new Jpdl.Parameter("tablename", $F("tb-tablename")));
 	        action.setParameter(new Jpdl.Parameter("code", $F("tb-code")));
 	        action.setParameter(new Jpdl.Parameter("basket", $F("tb-basket")));
    	} else {
	    	event.removeASCC(SET_ATTRIBUTES_ACTION);
    	}
    }    

  },
  
  close:function() {
    $("hidden-divs").appendChild($("task-div"));
  },
  
  _setLinkPoints: function() {
      var lp = [];
      lp.push({x: 25, y: 0, side: "n"});
      lp.push({x: 50, y: 0, side: "n"});
      lp.push({x: 75, y: 0, side: "n"});
      lp.push({x: 100, y: 25, side: "e"});
      lp.push({x: 100, y: 50, side: "e"});
      lp.push({x: 100, y: 75, side: "e"});
      lp.push({x: 75, y: 100, side: "s"});
      lp.push({x: 50, y: 100, side: "s"});
      lp.push({x: 25, y: 100, side: "s"});
      lp.push({x: 0, y: 75, side: "w"});
      lp.push({x: 0, y: 50, side: "w"});
      lp.push({x: 0, y: 25, side: "w"});
      return lp;
  }
    
});

////////////////////////////////////////////////////////
// WFStart
////////////////////////////////////////////////////////

Graphic.WFStart = Class.create();
Object.extend(Graphic.WFStart.prototype,  Graphic.WFShape.prototype);

Graphic.WFStart.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFStart.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFStart";
    this.eltName = "start-state";
    this.maxInLinks = 0;
    this.setSize(100, 30);
    this.setText("Start");
    this.canResize = false;
    if (this.mainChild) this.mainChild.setRoundCorner(10, 10);
    this.setImage(ctx + "/images/wf/start.gif");
    
    this.data = new Jpdl.StartState();
    
    return this;
  },
  
   
  showDialog:function() {
    $("taskForm").reset();
    $("dlg-content").appendChild($("task-div"));
    TabsTask.activate(0);
    $("taskName").value = this.textString;
    $("taskDesc").value = this.data.getDescription();
    TabsTask.hideTab(2);
    TabsTask.hideTab(3);
    TabsTask.hideTab(5);
    
    
    var task = this.data.getTask();
    var event  = task.getEvent("task-create");
    if (event) {
       var action = event.getAction("es.cls.flow.workflow.action.ModifyRecord");
       if (action) {
           $("tm-activate").checked = true;
           showHideTMParameters();
           var parameterDBName = action.getParameter("dbname");
           if (parameterDBName) {
                $("tm-dbname").value = parameterDBName.value;
           }
           var parameterTableName = action.getParameter("tablename");
           if (parameterTableName) {
                $("tm-tablename").value = parameterTableName.value;
           }
           
       } 
       //manage task url
       action = event.getAction(showURLAction);
       if (action) {
    	   var url = action.getParameter("value");
    	   $("taskURL").value=url.value;
    	   var display = action.getParameter("name");
    	   $("taskURLDisplay").value = display.value;
       }
    }
    
    this.prefix = 'task-node';
  },
  
  
  update:function() {
    this.textString = $F("taskName");
    this.data.setDescription($F("taskDesc"));
    
    var task = this.data.getTask();
    task.setDuedate($F("dueDate"), $F("dueDate-unit"), true);

    var event  = task.getEvent("task-create");
    if(!$("tm-activate").checked && $("taskURL").value=="") {
        if (event) {
            task.removeEvent(event);
        }
    } else {
    	if (!event) {
            event = new Jpdl.Event("task-create");
            task.addEvent(event);
        }
        if($("taskURL").value!="") {
        	var action = event.getAction(showURLAction);
        	if(action == null) {
                action = new Jpdl.Action();
                action.setClassName(showURLAction);
                event.addASCC(action);
        	}
            action.setParameter(new Jpdl.Parameter("value", $("taskURL").value));
	        action.setParameter(new Jpdl.Parameter("name", $("taskURLDisplay").value));
        } else {
        	event.removeASCC(showURLAction);
        }
		if(!$("tm-activate").checked) {
	    	event.removeASCC("es.cls.flow.workflow.action.ModifyRecord");
	    } else {
	        //management of taskURL
	        var action = event.getAction("es.cls.flow.workflow.action.ModifyRecord");
	        if (action == null) {
	            action = new Jpdl.Action();
	            action.setClassName("es.cls.flow.workflow.action.ModifyRecord");
	            event.addASCC(action);
	        }
	        action.setParameter(new Jpdl.Parameter("dbname", $F("tm-dbname")));
	        action.setParameter(new Jpdl.Parameter("tablename", $F("tm-tablename")));
	    }
    }
    
    
    var eventEnd = task.getEvent("task-end");
    if (!eventEnd) {
        eventEnd = new Jpdl.Event("task-end");
        task.addEvent(eventEnd);
    }
    var actionEnd = eventEnd.getAction("es.cls.flow.workflow.action.SetRecordAttributes");
    if (actionEnd == null) {
        actionEnd = new Jpdl.Action();
        actionEnd.setClassName("es.cls.flow.workflow.action.SetRecordAttributes");
        eventEnd.addASCC(actionEnd);
    }
    
   
    
  },
  
  close:function() {
    TabsTask.unhideTab(2);
    TabsTask.unhideTab(4);
    Graphic.WFTask.prototype.close();
  }
});

////////////////////////////////////////////////////////
// WFEnd
////////////////////////////////////////////////////////

Graphic.WFEnd = Class.create();
Object.extend(Graphic.WFEnd.prototype, Graphic.WFShape.prototype);

Graphic.WFEnd.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;
Graphic.WFEnd.prototype._showDialog = Graphic.WFShape.prototype.showDialog;
Graphic.WFEnd.prototype._close = Graphic.WFShape.prototype.close;

Object.extend(Graphic.WFEnd.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFEnd";
    this.eltName = "end-state";
    this.maxInLinks = 10;
    this.maxOutLinks = 0;
    this.setSize(100, 30);
    this.setText("End");
    this.canResize = false;
    if (this.mainChild) this.mainChild.setRoundCorner(10, 10);
    this.setImage(ctx + "/images/wf/end.gif");
    
    this.data = new Jpdl.EndState();
    
    return this;
  },
  
  showDialog:function() {
    this._showDialog();
    TabsNode.hideTab(2);
  },
  
  close:function() {
    TabsNode.unhideTab(2);
    this._close();
  }
});


////////////////////////////////////////////////////////
//CFSEnd
////////////////////////////////////////////////////////


Graphic.WFCFSEnd = Class.create();
Object.extend(Graphic.WFCFSEnd.prototype, Graphic.WFEnd.prototype);

Graphic.WFCFSEnd.prototype._wfEndInitialize = Graphic.WFEnd.prototype.initialize;

Object.extend(Graphic.WFCFSEnd.prototype, {
  initialize: function(renderer, taskType) {
      
      this._wfEndInitialize(renderer);
      var event = this.data.getEvent("node-enter");
      
      var jpdlAction = new Jpdl.Action();
      jpdlAction.setClassName("es.cls.cfs.workflow.actions.CallAPI");
      jpdlAction.addParameter(new Jpdl.Parameter("treatment_key", "#{TREATMENT_DKEY}"));
      jpdlAction.addParameter(new Jpdl.Parameter("operation", "END"));
      event.addASCC(jpdlAction);
      
      return this;
  }
});


////////////////////////////////////////////////////////
// WFState
////////////////////////////////////////////////////////

Graphic.WFState = Class.create();
Object.extend(Graphic.WFState.prototype, Graphic.WFShape.prototype);

Graphic.WFState.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFState.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFState";
    this.eltName = "state";
    this.setSize(100, 50);
    this.setText("State");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/state.gif");
    
    this.data = new Jpdl.State();
    
    return this;
  }
});

////////////////////////////////////////////////////////
// WFFork
////////////////////////////////////////////////////////

Graphic.WFFork = Class.create();
Object.extend(Graphic.WFFork.prototype, Graphic.WFShape.prototype);

Graphic.WFFork.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFFork.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFFork";
    this.eltName = "fork";
    this.maxInLinks = 10;
    this.maxOutLinks = 10;
    this.setSize(140, 30);
    this.setText("Fork");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/fork.gif");
    
    this.data = new Jpdl.Fork();
    
    return this;
  },
  
  _setLinkPoints: function() {
      var lp = [];
      lp.push({x: 25, y: 0, side: "n"});
      lp.push({x: 50, y: 0, side: "n"});
      lp.push({x: 75, y: 0, side: "n"});
      lp.push({x: 100, y: 25, side: "e"});
      lp.push({x: 100, y: 50, side: "e"});
      lp.push({x: 100, y: 75, side: "e"});
      lp.push({x: 75, y: 100, side: "s"});
      lp.push({x: 50, y: 100, side: "s"});
      lp.push({x: 25, y: 100, side: "s"});
      lp.push({x: 0, y: 75, side: "w"});
      lp.push({x: 0, y: 50, side: "w"});
      lp.push({x: 0, y: 25, side: "w"});
      return lp;
  }
  
});

////////////////////////////////////////////////////////
// WFJoin
////////////////////////////////////////////////////////

Graphic.WFJoin = Class.create();
Object.extend(Graphic.WFJoin.prototype, Graphic.WFShape.prototype);

Graphic.WFJoin.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFJoin.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFJoin";
    this.eltName = "join";
    this.maxInLinks = 10;
    this.setSize(140, 30);
    this.setText("Join");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/join.gif");
    
    this.data = new Jpdl.Join();
    
    return this;
  },
  
  _setLinkPoints: function() {
      var lp = [];
      lp.push({x: 25, y: 0, side: "n"});
      lp.push({x: 50, y: 0, side: "n"});
      lp.push({x: 75, y: 0, side: "n"});
      lp.push({x: 100, y: 25, side: "e"});
      lp.push({x: 100, y: 50, side: "e"});
      lp.push({x: 100, y: 75, side: "e"});
      lp.push({x: 75, y: 100, side: "s"});
      lp.push({x: 50, y: 100, side: "s"});
      lp.push({x: 25, y: 100, side: "s"});
      lp.push({x: 0, y: 75, side: "w"});
      lp.push({x: 0, y: 50, side: "w"});
      lp.push({x: 0, y: 25, side: "w"});
      return lp;
  }
  
});

////////////////////////////////////////////////////////
// WFDecision
////////////////////////////////////////////////////////

Graphic.WFDecision = Class.create();
Object.extend(Graphic.WFDecision.prototype, Graphic.WFShape.prototype);

Graphic.WFDecision.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFDecision.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Polygon(renderer));
    this.nodeType = "WFDecision";
    this.eltName = "decision";
    this.maxInLinks = 10;
    this.maxOutLinks = 10;
    this.setSize(100, 50);
    this.setText("Decision");
    
    this.data = new Jpdl.Decision();
    
    return this;
  },
  
  setSize: function(w, h) {
    this._setAttributes({w: w, h: h});
    if (this.mainChild) {
      var b = this.getBounds();
      if (isNaN(b.x)) b.x = 0;
      if (isNaN(b.y)) b.y = 0;
      this._setChildBounds(0, 0, w, h);
    }
    this._centerText();
    return this;
  },
  
  setBounds: function(x, y, w, h) {
    this.setLocation(x, y);
    this.setSize(w, h);
    return this;
  },
  
  _setChildBounds: function(x, y, w, h) {
    if (this.mainChild) {
      this.mainChild._setAttributes({w: 1600, h: 1200});
      this.mainChild.setPoints([ [x, y + h/2], [x + w/2, y], [x + w, y + h/2], [x + w/2, y + h] ]);
    }
  },
  
  _setLinkPoints: function() {
      var lp = [];
      lp.push({x: 50, y: 0, side: "n"});
      lp.push({x: 75, y: 25, side: "n"});
      lp.push({x: 100, y: 50, side: "e"});
      lp.push({x: 75, y: 75, side: "s"});
      lp.push({x: 50, y: 100, side: "s"});
      lp.push({x: 25, y: 75, side: "s"});
      lp.push({x: 0, y: 50, side: "w"});
      lp.push({x: 25, y: 25, side: "n"});
      return lp;
  }
  
});

////////////////////////////////////////////////////////
// WFNode
////////////////////////////////////////////////////////

Graphic.WFNode = Class.create();
Object.extend(Graphic.WFNode.prototype, Graphic.WFShape.prototype);

Graphic.WFNode.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFNode.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFNode";
    this.eltName = "node";
    this.maxInLinks = 10;
    this.setSize(100, 50);
    this.setText("Node");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/node.gif");
    
    this.data = new Jpdl.Node();
    
    return this;
  }
  
});

////////////////////////////////////////////////////////
// WFProcState
////////////////////////////////////////////////////////

Graphic.WFProcState = Class.create();
Object.extend(Graphic.WFProcState.prototype, Graphic.WFShape.prototype);

Graphic.WFProcState.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFProcState.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFProcState";
    this.maxInLinks = 10;
    this.eltName = "process-state";
    this.setSize(100, 50);
    this.setText("Process State");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/process_state.gif");
    
    this.data = new Jpdl.ProcessState();
    
    return this;
  },
  
  showDialog:function() {
    $("process-state-Form").reset();
    $("dlg-content").appendChild($("process-state-div"));
    TabsProcessState.activate(0);
    $("process-state-Name").value = this.textString;
    $("process-state-Desc").value = this.data.getDescription();
    var subProcess = this.data.getSubProcess();
    if (subProcess) {
        $("process-state-Proc").value  = subProcess.name;
    }
     
    this.prefix = "process-state";
  },
  
  update:function() {
    this.textString = $F("process-state-Name");
    this.data.setDescription($F("process-state-Desc"));
    var subProcessName = $F("process-state-Proc");
    if (subProcessName) {
        var subProcess =  new Jpdl.SubProcess(subProcessName);
        this.data.setSubProcess(subProcess);
    }
    $("hidden-divs").appendChild($("process-state-div"));
  },
  
  close:function() {
    $("hidden-divs").appendChild($("process-state-div"));
  }
  
});

////////////////////////////////////////////////////////
// WFSuperState
////////////////////////////////////////////////////////

Graphic.WFSuperState = Class.create();
Object.extend(Graphic.WFSuperState.prototype, Graphic.WFShape.prototype);

Graphic.WFSuperState.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFSuperState.prototype, {
  initialize: function(renderer) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFSuperState";
    this.maxInLinks = 10;
    this.eltName = "super-state";
    this.setSize(100, 50);
    this.setText("Super State");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/process_state.gif");
    
    
    this.data = new Jpdl.ProcessState();

    return this;
  }
});



////////////////////////////////////////////////////////
// CFSTask
////////////////////////////////////////////////////////

Graphic.WFCFSTask = Class.create();
Object.extend(Graphic.WFCFSTask.prototype, Graphic.WFProcState.prototype);

Graphic.WFCFSTask.prototype._wfshapeInitialize = Graphic.WFShape.prototype.initialize;

Object.extend(Graphic.WFCFSTask.prototype, {
  initialize: function(renderer, taskType) {
    this._wfshapeInitialize(renderer, new Graphic.Rectangle(renderer));
    this.nodeType = "WFCFSTask";
    this.maxInLinks = 10;
    this.eltName = "cfs-task";
    this.setSize(100, 50);
    this.setText("CFSTask");
    this.canResize = true;
    this.setImage(ctx + "/images/wf/process_state.gif");

    if(taskType) {
        this.taskType = taskType;
    }
    else {
        this.setNewTaskType(renderer);
    }


    //Initialisation en dur du composant
    var processState = new Jpdl.ProcessState();
    var subProcess = new Jpdl.SubProcess("CFSProc");
    processState.setSubProcess(subProcess);

    var varTretamentKey = new Jpdl.Variable("TREATMENT_DKEY", "read");
    processState['variable'].push(varTretamentKey);

    var varDemandKey = new Jpdl.Variable("DEMAND_DKEY", "read");
    processState['variable'].push(varDemandKey);

    var varAction = new Jpdl.Variable("action", "write");
    processState['variable'].push(varAction);

    var varTaskType = new Jpdl.Variable("task_type", "read");
    processState['variable'].push(varTaskType);
    
    var varStatus = new Jpdl.Variable("status", "read");
    processState['variable'].push(varStatus);

    var varBasket = new Jpdl.Variable("basket", "read");
    processState['variable'].push(varBasket);
    
    var varBasketPrefix = new Jpdl.Variable("basketPrefix", "read");
    processState['variable'].push(varBasketPrefix);


    var varParams = new Jpdl.Variable("params", "write");
    processState['variable'].push(varParams);


    var event = processState.getEvent("node-enter");
    var jpdlScript = new Jpdl.Script();
    jpdlScript.setExpression("task_type = \"" + this.taskType + "\"");
    jpdlScript.addVariable(new Jpdl.Variable("task_type", "write"));
    event.addASCC(jpdlScript);

    this.data = processState;

    return this;
  },

  showDialog:function() {
    $("nodeForm").reset();
    //var params = "ShowPage?UseFM=yes&Template=apps/cfs/templates/workflow/graph/cfstask.htm&ProcessName=" + curProcName + "&TaskType=" + this.taskType;
    var params = "GetRecords?Template=apps/cfs/templates/workflow/graph/cfstask.htm&ProcessName=" + curProcName + "&TaskType=" + this.taskType;
    //alert(params);
    //new Ajax.Updater($("dlg-content"), "ShowPage", {method: 'get', evalScripts: true, parameters: params});
    new Ajax.Updater($("dlg-content"), "GetRecords", {method: 'get', evalScripts: true, parameters: params});
    dialog.resizeTo(900, 700);
  },

  update:function() {
      return cfstask.save();
  },

  setNewTaskType: function(renderer) {
      var nt = curProcName;
      var shapes = renderer.shapes();
      var tasksType = [];
      var newTaskType;

      for (var i = 0; i < shapes.length; i++) {

          var shape = shapes[i];
          if (shape.taskType) {
              var taskType = shape.taskType;
              tasksType[taskType] = "ok";
          }
      }
      for (var i = 1; i < 1000; i++) {
          if (tasksType[nt + "_" + i] != "ok") {
              newTaskType = nt + "_" + i;
              break;
          }

      }

      this.taskType = newTaskType;
  }
});


////////////////////////////////////////////////////////
// WFLink
////////////////////////////////////////////////////////

Graphic.WFLink = Class.create();
Object.extend(Graphic.WFLink.prototype, Graphic.Polyline.prototype);

Graphic.WFLink.prototype._plInitialize = Graphic.Polyline.prototype.initialize;

Object.extend(Graphic.WFLink.prototype, {
  initialize: function(renderer) {
    this._plInitialize(renderer);
    this.nodeType = "WFLink";
    this.dir = "";
    this.canLink = false;
    
    //name
    this.textString = "";
    //to
    this.endShape = null;
    
    this.data = new Jpdl.Transition();
    
    return this;
  },
  
  
  getData: function() {
    return this.data;
  },
  
  setData: function(object) {
    this.data = object;
  },
  
  setStartShape: function(shape, pos) {
    this.startShape = shape;
    this.startLinkPoint = pos;
   
    if (pos) {
      this.startSide = this._getSide(shape, pos);
    }
  },
  
  setEndShape: function(shape, pos) {
    this.endShape = shape;
    this.endLinkPoint = pos;
    if (pos) {
      this.endSide = this._getSide(shape, pos);
    }
  },
  
  drawLink: function() {
    this.updatePoints();
    this._positionText();
  },
  
  updatePoints: function() {
    var sp, ep;
    if (this.startLinkPoint && this.endLinkPoint) {
      sp = this._getAbsPos(this.startShape, this.startLinkPoint);
      ep = this._getAbsPos(this.endShape, this.endLinkPoint);
    } else {
      sp = this.startShape.getLinkPoint(this.startSide);
      ep = this.endShape.getLinkPoint(this.endSide);
    }
      
    var ss = this.startSide;
    var es = this.endSide;      
    if ((ss == "s" && es == "n") || (ss == "n" && es == "s")) {
      points = [ [sp.x, sp.y], [sp.x, sp.y + (ep.y - sp.y)/2], [ep.x, sp.y + (ep.y - sp.y)/2], [ep.x, ep.y] ];
    } else if ((ss == "e" && es == "w") || (ss == "w" && es == "e")) {
      points = [ [sp.x, sp.y], [sp.x + (ep.x - sp.x)/2, sp.y], [sp.x + (ep.x - sp.x)/2, ep.y], [ep.x, ep.y] ];
    } else if ((ss == "w" || ss == "e") && (es == "n" || es == "s")) {
      points = [ [sp.x, sp.y], [ep.x, sp.y], [ep.x, ep.y] ];
    } else if ((ss == "n" || ss == "s") && (es == "w" || es == "e")) {
      points = [ [sp.x, sp.y], [sp.x, ep.y], [ep.x, ep.y] ];
    } else if (ss == es) {
      if (ss == "n") {
        var ny = Math.min(sp.y, ep.y) - 20;
        points = [ [sp.x, sp.y], [sp.x, ny], [ep.x, ny], [ep.x, ep.y] ];
      } else if (ss == "e") {
        var nx = Math.max(sp.x, ep.x) + 20;
        points = [ [sp.x, sp.y], [nx, sp.y], [nx, ep.y], [ep.x, ep.y] ];
      } else if (ss == "s") {
        var ny = Math.max(sp.y, ep.y) + 20;
        points = [ [sp.x, sp.y], [sp.x, ny], [ep.x, ny], [ep.x, ep.y] ];
      } else if (ss == "w") {
        var nx = Math.min(sp.x, ep.x) - 20;
        points = [ [sp.x, sp.y], [nx, sp.y], [nx, ep.y], [ep.x, ep.y] ];
      }
    }
    var n = points.length;
    var x = points[n - 1][0];
    var y = points[n - 1][1];
    this.setPoints(points);
    if (es == "n") {
      this.addPoints([ [x, y - 2], [x - 5, y - 8], [x + 5, y - 8], [x, y - 2]]);
    } else if (es == "e") {
      this.addPoints([ [x + 2, y], [x + 8, y - 5], [x + 8, y + 5], [x + 2, y]]);
    } else if (es == "s") {
      this.addPoints([ [x, y + 2], [x - 5, y + 8], [x + 5, y + 8], [x, y + 2]]);
    } else if (es == "w") {
      this.addPoints([ [x - 2, y], [x - 8, y - 5], [x - 8, y + 5], [x - 2, y]]);
    }
  },
  
  cleanLinks: function() {
    if (this.startShape) this.startShape.removeOutLink(this);
    if (this.endShape) this.endShape.removeInLink(this);
  },
  
  setNewShapeName: function(renderer) {
      var nt = "Link";
      var shapes = renderer.shapes();
      var names = [];
      var newName = this.nodeType;
      for (var i = 0; i < shapes.length; i++) {
          var shape = shapes[i];
          if (shape.textString) {
              var text = shape.textString;
              shapes[text] = "ok";
          }
      }
      for (var i = 1; i < 1000; i++) {
          if (shapes[nt + i] != "ok") {
              newName = nt + i;
              break;
          }
      }
      this.setText(newName);
  },

  removeText: function() {
    if (this.text) {
      this.renderer.remove(this.text);
      this.text = null;
    }  
    if (this.bg) {
      this.renderer.remove(this.bg);
      this.bg = null;
    }
  },
  
  setText: function(text) {
    this.removeText();    
    this.textString = text;
    if (text != "" && !text.startsWith("Link") && !text.match(/tr\d/)) {
        this.bg = new Graphic.Rectangle(renderer);
        this.bg.setFill({r: 255, g: 255, b: 255, a: 128});
        this.renderer.add(this.bg);
        
        this.text = new Graphic.Text(renderer);
        this.text.setTextValue(text);
        this.text.setStroke({r: 255, g: 255, b: 255, a: 255, w: 0.1});
        this.text.setFill({r: 0, g: 0, b: 255});
        this.text.setFont(12, "sans-serif", "normal");
        this.renderer.add(this.text);
        this._positionText();
    }
  },

  _getAbsPos: function(shape, lp) {
    var b = shape.getBounds();
    var px = b.x + (b.w * lp.x / 100);
    var py = b.y + (b.h * lp.y / 100);
    return {x: px, y: py};
  },

  _getSide: function(shape, pos) {
    var side = "";
    if (pos && pos.side) {
      side = pos.side;
    } else {
      var b = shape.getBounds();
      if (pos.y == b.y) {
        side = "n";
      } else if (pos.x == b.x + b.w) {
        side = "e";
      } else if (pos.y == b.y + b.h) {
        side = "s";
      } else if (pos.x == b.x) {
        side = "w";
      }
    }
    return side;
  },
  
  _positionText: function() {
      var tw = this.textString.length * 6;
      
      // set the text position using the link start point 
      var fp = this.getPoints()[0];
      var x = fp[0];
      var y = fp[1];
      
      var tx, ty;
      switch (this.startSide) {
        case "n":
          tx = x  - (tw / 2);
          ty = y - 20;
          break;
        case "e":
          tx = x + 10;
          ty = y - 15;
          break;
        case "s":
          tx = x  - (tw / 2);
          ty = y + 5;
          break;
        case "w":
          tx = x - tw - 15;
          ty = y - 15;
          break;
      }
      var by = ty;
      if (!(this.renderer instanceof Graphic.MixedVMLRenderer)) {
        ty += 11;
      }
      
      /*      
      // set the text position in the link virtual rectangle center
      var b = this.getBounds();
      var tx = b.x + (b.w - tw)/2;
      var ty = 0;
      var by = 0;
      if (this.renderer instanceof Graphic.MixedVMLRenderer) {
        ty = b.y + b.h/2 - 5;
        by = ty;
      } else {
        ty = b.y + b.h/2 + 5;
        by = ty - 11;
      }
      */
      if (this.bg) {
        this.bg.setBounds(tx, by, tw, 11);
      }
      if (this.text) {
        this.text.setLocation(tx, ty);
      }
  },
  
  select:function() {
    $("shapeName").value = this.textString;
    $("shapeDesc").value = this.data.getDescription();
    selShape = this;
    $("shapeName").focus();
  },
  
  showDialog:function() {
    $("linkForm").reset();
    $("dlg-content").appendChild($("link-div"));
    $("linkName").value = this.textString;
    $("linkDesc").value = this.data.getDescription();
    
    if (this.startShape instanceof Graphic.WFDecision) {
        $("linkCondition").up(1).show();
    }
    else {
        $("linkCondition").up(1).hide();
    }
    $("linkCondition").value = this.data.getCondition();
  },
  
  update:function() {
    this.textString = $("linkName").value;
    this.data.setDescription($F("linkDesc"));
    
    this.data.setCondition($F("linkCondition"));
  },
  
  close:function() {
    $("hidden-divs").appendChild($("link-div"));
  }
  
});

function copyFromActionToField(action,paramName,fieldName) {

    var parameterValue = action.getParameter(paramName);
    if (parameterValue) {
         $(fieldName).value = parameterValue.value;
    }
}
