//
// Graphic.MixedVMLRenderer render class. 
//
Graphic.MixedVMLRenderer = Class.create();

//
// Graphic.MixedVMLRenderer "static" data and functions
//
Object.extend(Graphic.MixedVMLRenderer, {
  init: false,
  
  createNode:  function(nodeName) {
    return document.createElement(nodeName);;
  },
  
  initBrowser: function () {  
    if (!Graphic.MixedVMLRenderer.init && document.readyState == "complete") {                        
      // create xmlns
      if (!document.namespaces["v"]) {
        document.namespaces.add("v", "urn:schemas-microsoft-com:vml");
      }

      // setup default css
      var ss = document.createStyleSheet();
      ss.cssText = "v\\:* {behavior:url(#default#VML);}";
      Graphic.MixedVMLRenderer.init = true;
    }
  }
})

Object.extend(Graphic.MixedVMLRenderer.prototype, Graphic.AbstractRender.prototype);
Graphic.MixedVMLRenderer.prototype._parentInitialize = Graphic.AbstractRender.prototype.initialize; 
Graphic.MixedVMLRenderer.prototype._parentSetSize = Graphic.AbstractRender.prototype.setSize; 

Object.extend(Graphic.MixedVMLRenderer.prototype, {
  initialize: function(element) {
    Graphic.MixedVMLRenderer.initBrowser();
    
    this._parentInitialize(element);
    
    this.element = Graphic.MixedVMLRenderer.createNode("div");
    this.element.style.height = this.bounds.h + "px";   
    this.element.style.width  = this.bounds.w + "px";    

    this._setViewing();

    this.element.graphicNode = this;
    $(element).appendChild(this.element);   
  },
  
  destroy: function() {  
    $A(this.element.childNodes).each(function(node) {
      if (node.shape) {
        node.shape.destroy();
      } else {
        node.parentNode.removeChild(node);
      }
    })
    this.element.parentNode.removeChild(this.element);
  },
  
  setSize: function(width, height) { 
    this._parentSetSize(width, height);
    this.element.style.height = this.bounds.h + "px";   
    this.element.style.width  = this.bounds.w + "px";
    //this.zoom(this.viewing.sx, this.viewing.sy)
  },

  createShape: function(shape){    
    var node = null;           
    switch (shape.nodeName) {
      case "rect":
        node = Graphic.MixedVMLRenderer.createNode("v:roundrect"); 
        node.arcsize = 0;
        break;        
      case "ellipse":
      case "circle":
        node = Graphic.MixedVMLRenderer.createNode("v:oval");
        break;        
      case "polygon":
      case "polyline":
        node = Graphic.MixedVMLRenderer.createNode("v:shape");
        node.style.height = this.bounds.h + "px";   
        node.style.width  = this.bounds.w + "px";    
        //node.coordsize = this.bounds.w + ", " + this.bounds.h;
        node.coordsize = "1600,1200";
        node.coordorigin = "0, 0";        
        break; 
      case "line":
        node = Graphic.MixedVMLRenderer.createNode("v:line");   
        break; 
      case "text":
        node = Graphic.MixedVMLRenderer.createNode("span");   
        break; 
      case "image":
        //node = document.createElement("div");
        //node.style.filter = "progid:DXImageTransform.Microsoft.Matrix(M11=1, M12=0, M21=0, M22=1, Dx=100, Dy=0)";
        var node = document.createElement("div");
        //node.appendChild(img);
        break; 
      case "g":
        node = Graphic.MixedVMLRenderer.createNode("div");  
        node.style.height = this.bounds.w + "px";   
        node.style.width = this.bounds.h + "px";    
        break;  
      default:
        console.log("shape " + shape.nodeName + " not yet implemented for VML renderer");
        break;
    }
    if (!node)
      return null;
    
    if (shape.nodeName != "g" && shape.nodeName != "image" && shape.nodeName != "text") {
      // Create a fill node
      var fill =  Graphic.MixedVMLRenderer.createNode("v:fill"); 
      fill.on = "false";
      node.appendChild(fill);
      node.fill = fill;
    
      // Create a stroke node
      var stroke =  Graphic.MixedVMLRenderer.createNode("v:stroke"); 
      stroke.on = "false";
      node.appendChild(stroke);
      node.stroke = stroke;  
    }
    
    return node;
  },
  
  add: function(shape) {
    if (shape.parent) {    
      shape.parent.getRendererObject().appendChild(shape.getRendererObject());
      // Why IE lost node attributes!!!
      this.updateAttributes(shape, shape.attributes);
    }
    else {
      if (shape && shape.getRendererObject())
        this.element.appendChild(shape.getRendererObject());
    }
  },
  
  remove:function(shape) {
    if (shape.parent) 
      shape.parent.getRendererObject().removeChild(shape.getRendererObject());
    else
      this.element.removeChild(shape.getRendererObject());
  },

  get: function(id) {
    var element = $(id)
    return element && element.shape ? element.shape : null;
  },
  
  shapes: function() {
    return $A(this.element.childNodes).collect(function(element) {return element.shape});
  },
  
  clear: function() {
    $A(this.element.childNodes).each(function(element)  {
      element.shape.destroy();
    })
  },

  updateAttributes:function(shape, attributes) {
    var element = shape.element;
    if (!element)
      return;
      
    $H(attributes).keys().each(function(key) {     
      switch (key) {
        case "width":
        case "w":
          element.style.width = attributes[key] + "px";
          break;
        case "height":
        case "h":
          element.style.height = attributes[key] + "px";
          break; 
        case "cx":
        case "cy":
        case "rx":
        case "ry": 
        case "r": 
          if (element.nodeName != "roundrect") {
            var rx =  typeof shape.attributes.rx != "undefined" ? shape.attributes.rx : shape.attributes.r;
            var ry =  typeof shape.attributes.ry != "undefined" ? shape.attributes.ry : shape.attributes.r;
            element.style.left   = (shape.attributes.cx - rx).toFixed(); 
            element.style.top    = (shape.attributes.cy - ry).toFixed();
            element.style.width  = (rx * 2).toFixed();
            element.style.height = (ry * 2).toFixed();
          } else {
            if (key == "rx") {
              element.arcsize = attributes[key] / 50;
            }
          }
          break; 
        case "x":
          element.style["left"] = attributes[key] + "px";
          break;
        case "y":
          element.style["top"] = attributes[key] + "px";
          break;
        case "fill":
          if (element.fill) {
            element.fill.color = attributes[key].parseColor();
            element.fill.on = "true";
          }
          break;  
        case "fill-opacity":
          if (element.fill) {
            if (attributes[key] == "none") {
              element.fill.on = "false";            
            }
            else {                         
              element.fill.opacity = attributes[key]; 
              element.fill.on = "true";
            }
          }
          break;
        case "stroke":
          if (element.stroke) {
            if (attributes[key] == "none") {
              element.stroke.on = "false";            
            }
            else {
              element.stroke.color = attributes[key].parseColor();
              element.stroke.on = "true";
            }
          }
          break;  
        case "stroke-opacity":
          if (element.stroke) {
            element.stroke.opacity = attributes[key]; 
            element.stroke.on = "true";
          }
          break;
        case "stroke-width":
          if (element.stroke) {
            element.stroke.weight = attributes[key] + "px"; 
            element.stroke.on = "true";
          }
          break; 
        case "points":  
          var p =  shape.getPoints();  
          var attr = [];
          if (p.length > 0) {
            attr.push("m");
            attr.push(p[0][0].toFixed());
            attr.push(p[0][1].toFixed());
            if (p.length > 1) {
              attr.push("l");
              for (var i = 1; i < p.length; ++i) {
                attr.push(p[i][0].toFixed());
                attr.push(p[i][1].toFixed());
              }
            }
          }            
          if (shape.getType() == "polygon") 
            attr.push("x");      
          else                     
            attr.push("e");      
          element.path = attr.join(" ");     
          break;        
        case "x1": //x2, y1, y2   
          element.from = shape.attributes.x1.toFixed() + " " + shape.attributes.y1.toFixed();
          element.to   = shape.attributes.x2.toFixed() + " " + shape.attributes.y2.toFixed();
          break
        case "id":
          element.id = attributes[key]
          break;
        case "class":
          // Nothing to do  
          element.id = attributes[key]
          break;
        case "href":
          if (!element.firstChild.src.endsWith(attributes[key])) {
            element.firstChild.src = attributes[key]
          }
          break;
        default:
          //console.log("updateAttributes: key " + key + "/" +  attributes[key] + " not supported")
          break;
      }
    });           
  },
  
  updateTransform:function(shape) {

  },
  
  _updateSkew:function(shape, matrix) { 
    if (!shape.element.skew)
      return;
      
    var bounds = shape.getBounds();
    shape.element.skew.on = "false";
    shape.element.skew.matrix = matrix.xx.toFixed(8) + " " + matrix.xy.toFixed(8) + " " + matrix.yx.toFixed(8) + " " + matrix.yy.toFixed(8) + " 0 0";  
    // TODO: Fix it with renderer viewing
    //var pt = Matrix.invert(this.viewingMatrix).multiplyPoint(matrix.dx, matrix.dy)
    pt = {x:matrix.dx, y:matrix.dy}
    shape.element.skew.offset = Math.floor(pt.x).toFixed() + "px " + Math.floor(pt.y).toFixed() + "px";         
    shape.element.skew.origin =  ((bounds.w != 0 ? -bounds.x / bounds.w : 1) - 0.5).toFixed(8) + " " + ((bounds.h != 0 ? -bounds.y / bounds.h : 1) - 0.5).toFixed(8);  
    shape.element.skew.on = "true";    
  },
  
  nbShapes: function() {
    return this.element.childNodes.length;
  },
  
  moveToFront: function(node) {
    if (this.nbShapes() > 0) {
      //this.element.removeChild(node.element);
      this.element.appendChild(node.element);
    }
  },
  
  moveToBack: function(node) {
    if (this.nbShapes() > 0) {
      this.element.insertBefore(node.element, this.element.firstChild);  
    }
  },

  show:function(shape) {
    shape.element.style.display = "block";
  },
  
  hide:function(shape) {
    shape.element.style.display = "none";    
  },
  
  draw: function() {
    // Nothing to do in VML
  },
  
  pick: function(event) {
    var element = Event.element(event); 
    return element == this.element.parent ? null : element.shape;
  },
  
  position: function() {
    if (this.offset == null)
      this.offset = Position.cumulativeOffset(this.element.parentNode);
    return this.offset;
  },
  
  addComment: function(shape, text) {
  	shape.element.appendChild(document.createComment(text));
  },                   
  
  addText: function(shape, text) {
  	shape.element.appendChild(document.createTextNode(text));
  },                   

  _setViewing: function() {  
    var bounds = this.viewingMatrix.multiplyBounds(this.bounds);
    this.element.coordsize   = bounds.w + ", " + bounds.h;
    this.element.coordorigin = bounds.x + ", " + bounds.y;
  }
});