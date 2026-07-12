///////////////////////////////////////////////////////////
// WFSelectTool
///////////////////////////////////////////////////////////

Graphic.WFSelectTool = Class.create();
Object.extend(Graphic.WFSelectTool.prototype, Graphic.Tool.prototype);
Object.extend(Graphic.WFSelectTool.prototype, {
  initialize: function() {  
    this.renderer = null;
    this.shape    = null;
    this.handles  = [];
    this.nodeType = null;
    this.selLink = null;
    this.grid = 10;
    this.onSelect = null;
  },

  activate: function(manager) {
    this.renderer = manager.renderer;
    if (!this.selRect) {
        this._createSelRect();
    }
  },
  
  unactivate: function(manager) {
    this._hideHandles();
    this.renderer = null;
  }, 
  
  initDrag: function(x, y, event) {
    this._getCurrentShape(event);    
    if (this.shape && this.shape.notSelectable)
      this.shape = null;
      
    if (this.shape && this.shape.nodeType != "WFLink") {
      this.shape.moveToFront();
      this.x = x;
      this.y = y;
      this.loc = this.shape.getLocation();
      if (this.shape.getClassName() != "handle") {
        this._hideHandles();
      } else {
        this.relShape = this.shape._shape;
        this.relSize = this.shape._shape.getSize();  
      }
      this.renderer.draw();
    }
  },  
  
  drag: function(x, y, dx, dy, ddx, ddy, event) {    
    if (this.shape && this.shape.nodeType != "WFLink") {           
      //this.shape.preTransform(Matrix.translate(ddx, ddy));
      var nx = this.loc.x + dx;
      var ny = this.loc.y + dy;
      var cn = this.shape.getClassName(); 
      if (cn == "handle") {
        var cursor = this.shape.element.style.cursor;
        if (cursor == "e-resize") {
          ny = this.loc.y;
        } else if (cursor == "s-resize") {
          nx = this.loc.x;  
        }
        this.shape.setLocation(nx, ny);
        var w = this.relSize.w + nx - this.loc.x;
        var h = this.relSize.h + ny - this.loc.y;
        if (w < 20) w = 20;
        if (h < 20) h = 20;
        this.shape._shape.setSize(this._round(w), this._round(h));
        if (this.shape._shape.updateLinkPositions) this.shape._shape.updateLinkPositions();
        this._posHandles();
      } else {
        nx = this._round(nx);
        ny = this._round(ny);
        if (this.renderer instanceof Graphic.MixedVMLRenderer) {
          this.shape.setLocation(nx, ny);
        } else {
          this.shape.setLocation(ddx, ddy);
        }
        
        if (this.shape.updateLinkPositions) this.shape.updateLinkPositions();
      }
      
      
      this.renderer.draw();
    }
  },
  
  endDrag: function(x, y, event) {
    if (this.shape && this.shape.nodeType != "WFLink") {
      EventNotifier.send(this, "shapeHasBeenMoved", {shape: this.shape, dx: x - this.x, dy: y - this.y});
      if (this.shape.getClassName() != "handle") {
        var pos = this.shape.getLocation();
        var nx = 0;
        var ny = 0;
        if (this.renderer instanceof Graphic.MixedVMLRenderer) {
          nx = this._round(pos.x);
          ny = this._round(pos.y);
        } else {
          nx = this._step(pos.x % 10);
          ny = this._step(pos.y % 10);
        }
        this.shape.setLocation(nx, ny);
        this._moveHandles();
        this._showHandles();
      } else {
        this._posHandles(true);
      }
      if (this.shape.canLink) {
        this.shape.updateLinkPositions();
      }
      this.shape = null;
    }
  },
  
  _step: function(v) {
    var r = 0;
    if (v >= 5) {
      r = 10 - v;
    } else {
      r = v * -1;
    }
    return r;
  },
  
  click: function(x, y, event) {
    this._getCurrentShape(event);    
    this._hideHandles();
    if (this.selLink) {
      this.selLink.setStroke({r: 128, g: 128, b: 128, a: 128, w: 2});
      this.selLink = null;
    }
    if (this.shape) {
      if (this.shape.canLink) {
        this._showSelRect();
      }
      if (this.shape.getClassName() != "handle" && this.shape.canResize) {
        this._moveHandles();           
        this._showHandles();
      } else if (this.shape.nodeType &&  this.shape.nodeType == "WFLink") {
        this.selLink = this.shape;
        this.shape.setStroke({r: 255, g: 0, b: 0, a: 128, w: 2}); 
      }
      if (this.onSelect) this.onSelect(this.shape);
    } else {
      if (this.nodeType) {
        var wfShape = new this.nodeType(this.renderer);
        wfShape.setNewShapeName(this.renderer);
        this.renderer.add(wfShape);    
        wfShape.setLocation(this._round(x), this._round(y));
        wfShape.select();
      }
    }
    
  },
  
  doubleClck: function(x, y, event) {
    this._getCurrentShape(event);    
    if (this.shape && this.shape.getClassName() != "handle" && this.shape.canHoldText) {
      var curText = this.shape.textString || "";
      var text = window.prompt("Description", curText);
      this.shape.setText(text);
    }
  },

  keyUp: function(keyCode, event) {
    if (this.shape && keyCode == Event.KEY_DELETE && event.ctrlKey && !event.shiftKey && !event.altKey) {
      this._hideHandles();
      if (this.shape.cleanLinks) this.shape.cleanLinks();
      if (this.shape.removeText) this.shape.removeText();
      this.renderer.remove(this.shape);
   }
  },
  
  _round: function(n) {
    var mid = this.grid / 2;
    var dif = n % this.grid;
    var val = n;
    if (dif <= mid) {
      val -= dif;
    } else {
      val = val - dif + this.grid;
    }
    return val;
  },
  
  _createHandle: function(x, y) {
    var rect = new Graphic.Rectangle(this.renderer);
    rect.setFill({r: 230, g: 230, b: 230, a: 128});
    rect.setStroke({r: 0, g: 0, b: 255, a: 255, w: 1});
    rect.setBounds(x, y, 7, 7);
    rect.setClassName("handle");
    this.renderer.add(rect)
    return rect;      
  },
  
  _hideHandles: function() {
    for (var i = 0; i < this.handles.length; i++) {
      Element.hide(this.handles[i].element);
    }
    this.selRect.hide();
  },
 
  _showHandles: function() {
    this.selRect.show();
    for (var i = 0; i < this.handles.length; i++) {
      Element.show(this.handles[i].element);
      this.handles[i].moveToFront();
    }
  },
  
  _moveHandles: function() {
    if (this.handles.length == 0) {
      this.handles[0] = this._createHandle(-10, -10);
      Element.setStyle(this.handles[0].element, {cursor: "e-resize"});
      this.handles[1] = this._createHandle(-10, -10);
      Element.setStyle(this.handles[1].element, {cursor: "se-resize"});
      this.handles[2] = this._createHandle(-10, -10);
      Element.setStyle(this.handles[2].element, {cursor: "s-resize"});
    }

    var b = this.shape.getBounds();
    this.handles[0].setLocation(b.x + b.w - 4, b.y + (b.h / 2) - 4);
    this.handles[1].setLocation(b.x + b.w - 4, b.y + b.h - 4);
    this.handles[2].setLocation(b.x + (b.w / 2) - 4, b.y + b.h - 4);
    
    for (var i = 0; i < this.handles.length; i++) {
      this.handles[i]._shape = this.shape;
    }
    this.selRect.setBounds(b.x - 2, b.y - 2, b.w + 4, b.h + 4);  
  },
  
  _posHandles: function(force) {
    var relShape = this.shape._shape;
    var b = relShape.getBounds();
    if (this.handles[0] != this.shape || force) this.handles[0].setLocation(b.x + b.w - 4, b.y + (b.h / 2) - 4);
    if (this.handles[1] != this.shape || force) this.handles[1].setLocation(b.x + b.w - 4, b.y + b.h - 4);
    if (this.handles[2] != this.shape || force) this.handles[2].setLocation(b.x + (b.w / 2) - 4, b.y + b.h - 4);
    this.selRect.setBounds(b.x - 2, b.y - 2, b.w + 4, b.h + 4);  
  },
  
  _getCurrentShape: function(event) {
    this.shape = this.renderer.pick(event);
    if (this.shape && this.shape.parent && this.shape.parent.nodeName == "g") {
        this.shape = this.shape.parent;
    }    
  },
  
  _createSelRect: function() {
    if (this.renderer) {
      var ind = new Graphic.Rectangle(this.renderer);
      ind.setStroke({r: 255, g: 0, b: 0, a: 255, w: 1});
      ind.setBounds(-100, -100, 9, 9);
      ind._setAttributes({"stroke-dasharray": "2, 2"});
      Element.setStyle(ind.getRendererObject(), {border: "1px dotted red"});
      this.renderer.add(ind);
      this.selRect = ind;
    }
  },
  
  _showSelRect: function() {
    var b = this.shape.getBounds();
    this.selRect.setBounds(b.x - 2, b.y - 2, b.w + 4, b.h + 4);  
    this.selRect.show();
  }
 
});

///////////////////////////////////////////////////////////
// WFLinkTool
///////////////////////////////////////////////////////////

Graphic.WFLinkTool = Class.create();
Object.extend(Graphic.WFLinkTool.prototype, Graphic.Tool.prototype);
Object.extend(Graphic.WFLinkTool.prototype, {
  initialize: function() {  
    this.renderer = null;
    this.shape    = null;
    this.handles  = [];
    this.nodeType = null;
    this.lpMO = false;
    this.lastPointedShape = null;
  },

  activate: function(manager) {
    this.renderer = manager.renderer;
    if (!this.selPoint) {
      this._prepLinking();
    }
  },
  
  unactivate: function(manager) {
    var shapes = this.renderer.shapes();
    for (var i = 0; i < shapes.length; i++) {
      var shape = shapes[i];
      if (shape.hideLinkPoints) {
        shape.hideLinkPoints();
      }
    }
    if (this.selPoint) {
      this.selPoint.setLocation(-100, -100);    
    }
    this.renderer = null;
  }, 
  
  initDrag: function(x, y, event) {
    this.shape = this._getCurrentShape(event);
    if (!this.shape) return;
    if (this.shape.nodeType == "WFLink") return;
    var lpShape = this.linkPoint;
    this.shape = this.lastPointedShape;
    if (this.shape.outLinks.length < this.shape.maxOutLinks && lpShape) {
      this.startShape = this.shape;
      this.link = new Graphic.WFLink(this.renderer);
      this.link.setStroke({r: 128, g: 128, b: 128, a: 128, w: 2});
      this.startPos = this._getNearestPoint(x, y, this.shape, lpShape);
      this.startLinkPoint = lpShape._lp;
      this.dirLine.setPoints([[this.startPos.x, this.startPos.y], [x, y]]);
      this.shape.hideLinkPoints();
      this.renderer.draw();
    }
  },  
  
  drag: function(x, y, dx, dy, ddx, ddy, event) {    
    var shape = this._getCurrentShape(event);
    if (this.link) {
      var lpShape;
      if (shape && shape._lp) {
        lpShape = shape;
        shape = this.lastPointedShape;
      }
      this.dirLine.setPoints([[this.startPos.x, this.startPos.y], [x, y]]);
      this.renderer.draw();
    }
  },
  
  endDrag: function(x, y, event) {
    this.shape = this._getCurrentShape(event);
    if (!this.linkPoint) return;
    var lpShape = this.linkPoint;
    this.shape = lpShape._lp.shapeRef;
    if (this.shape && (this.shape.nodeType == null || this.shape.nodeType == "WFLink")) this.shape = null;    
    this.dirLine.setPoints([[-100, -100], [-100, -100]]);
    this.selPoint.setLocation(-100, -100);
    if (this.shape && this.shape != this.startShape && this.shape.inLinks.length < this.shape.maxInLinks && this.link) {
      this.renderer.add(this.link);
      this.endShape = this.shape;
      this.endLinkPoint = lpShape._lp;
      this.link.setStartShape(this.startShape, this.startLinkPoint);
      this.link.setEndShape(this.endShape, this.endLinkPoint);
      this.startShape.addOutLink(this.link);
      this.endShape.addInLink(this.link);
      this.link.setNewShapeName(this.renderer);
      this.link.drawLink();
      this.link.select();
      this.shape.hideLinkPoints();
      this.shape = null;
      this.link = null;
    } else {
      this.link = null;
      this.startShape = null;
      this.shape.hideLinkPoints();
    }
  },
  
  mouseOver: function(x, y, event) {
    this.shape = this._getCurrentShape(event);
    if (this.shape) {
      if (this.shape.canLink) {
        this.shape._MouseOver = true;
        this.lastPointedShape = this.shape;
	    EventNotifier.send(this, "wfShapeMouseOver", {shape: this.shape, x: Event.pointerX(event), y: Event.pointerY(event)});
        this.shape.showLinkPoints();
      } else if (this.shape._lp) {
        this.lpMO = true;
        var loc = this.shape.getLocation();
        this.selPoint.setLocation(loc.x - 2, loc.y - 2);
        this.linkPoint = this.shape;
      }
    }
  },
  
  mouseOut: function(event) {
    this.shape = this._getCurrentShape(event);
    var shape = this.shape;    
    if (this.shape) {
      if (this.shape.canLink) {
        this.shape._MouseOver = false;
        EventNotifier.send(this, "wfShapeMouseOut", {shape: this.shape});
        if (!this.lpMO) {
          if (this.selPoint) {
            this.selPoint.setLocation(-100, -100);
          }
          setTimeout(function() {shape.hideLinkPoints()}, 500);
        }
      } else if (this.shape._lp) {
        this.selPoint.setLocation(-100, -100);
        this.linkPoint = null;
        this.lpMO = false;
      }
    }
  },
  
  click: function(x, y, event) {
    this._getCurrentShape(event);    
    if (this.selLink) {
      this.selLink.setStroke({r: 128, g: 128, b: 128, a: 128, w: 2});
      this.selLink = null;
    }
    if (this.shape) {
      if (this.shape.nodeType &&  this.shape.nodeType == "WFLink") {
        this.selLink = this.shape;
        this.shape.setStroke({r: 255, g: 0, b: 0, a: 128, w: 2}); 
      }
      if (this.onSelect) this.onSelect(this.shape);
    }
  },
  
  doubleClck: function(x, y, event) {
    this._getCurrentShape(event);    
    if (this.shape && this.shape.nodeType == "WFLink" && this.shape.getClassName() != "handle" && this.shape.canHoldText) {
      var curText = this.shape.textString || "";
      var text = window.prompt("Description", curText);
      this.shape.setText(text);
    }
  },

  keyUp: function(keyCode, event) {
    if (this.shape && this.shape.nodeType == "WFLink" && keyCode == Event.KEY_DELETE && !event.ctrlKey && !event.shiftKey) {
      if (this.shape.removeText) this.shape.removeText();
      this.renderer.remove(this.shape);
   }
  },
  
  _getNearestPoint: function(x, y, shape, lpShape) {
    var b = shape.getBounds();
    var px = b.x + (b.w * lpShape._lp.x / 100);
    var py = b.y + (b.h * lpShape._lp.y / 100);
    return {x: px, y: py};
  },
  
  _getCurrentShape: function(event) {
    var shape = this.renderer.pick(event);
    if (shape && shape.parent && shape.parent.nodeName == "g") {
        shape = shape.parent;
        if (!shape.canLink) {
          shape = null;
        }
    }
    return shape;    
  },
  
  _prepLinking: function() {
    if (this.renderer) {
      var ind = new Graphic.Rectangle(this.renderer);
      ind.setStroke({r: 255, g: 0, b: 0, a: 255, w: 2});
      ind.setFill({r: 255, g: 0, b: 0, a: 100});
      ind.setBounds(-100, -100, 9, 9);
      this.renderer.add(ind);
      this.selPoint = ind;
      
      var line = new Graphic.Polyline(this.renderer);
      line.setPoints([[-100, -100], [-100, -100]]);
      line.setStroke({r: 255, g: 0, b: 0, a: 255, w: 1});
      line._setAttributes({"stroke-dasharray": "2, 2"});
      Element.setStyle(line.getRendererObject(), {border: "1px dotted red"});
      this.renderer.add(line);
      this.dirLine = line;
    }
      
  }
 
});

///////////////////////////////////////////////////////////
// WFPanTool
///////////////////////////////////////////////////////////

Graphic.WFPanTool = Class.create();
Object.extend(Graphic.WFPanTool.prototype, Graphic.Tool.prototype);
Object.extend(Graphic.WFPanTool.prototype, {
  initialize: function() {  
    this.renderer = null;
  },

  activate: function(manager) {
    this.renderer = manager.renderer;
  },
  
  unactivate: function(manager) {
    this.renderer = null;
  }, 
  
  initDrag: function(x, y, event) {
    this.viewing = this.renderer.getViewing();
    this.tx = this.viewing.tx;
    this.ty = this.viewing.ty;
  },  
  
  drag: function(x, y, dx, dy, ddx, ddy, event) {
    this.viewing.tx = this.tx - dx;     
    this.viewing.ty = this.ty - dy;
    this.renderer.setViewing(this.viewing);     
  },
  
  endDrag: function(x, y, event) {
  },
  
  keyUp: function(keyCode, event) {
    this.viewing = this.renderer.getViewing();
    switch (keyCode) {
    	case Event.KEY_UP:
            this.viewing.ty += 20;    		
    		break;
    	case Event.KEY_DOWN:
            this.viewing.ty -= 20;    		
    		break;
    	case Event.KEY_LEFT:
            this.viewing.tx += 20;    		
    		break;
    	case Event.KEY_RIGHT:
            this.viewing.tx -= 20;    		
    		break;
    	default:
    		break;
    }
    this.renderer.setViewing(this.viewing);     
  }
  
});

