es = {version: '2.0-beta1'};

function Dynamic () {
  this.scripts = new Array();
}

// declare dynamically a javascript file
Dynamic.require = function (scriptName) {
  if (this.scripts == null) {
    this.scripts = new Array();
  }
  var sc = this.scripts[scriptName];
  if (sc == null || sc == undefined) {
    this.scripts[scriptName] = 'ok';
    var th = document.getElementsByTagName("HEAD")[0];  
    var s = document.createElement('script');
    s.setAttribute('type','text/javascript');
    s.setAttribute('src',scriptName);
    th.appendChild(s);
  }
}

Dynamic.loadScript = function (scriptName) {
  var elts = document.getElementsByTagName("script");
  var found = false;
  for (var i = 0; i < elts.length; i++) {
    var src = elts[i].getAttribute("src");
    if (src != null && src.indexOf(scriptName) > -1) {
      found = true;
      break;
    }
  }
  if (!found) {
    var s = document.createElement("script");
    s.setAttribute("src", scriptName);
    document.getElementsByTagName("head")[0].appendChild(s);
  }
}

// add dynamically a new css rule
Dynamic.addCSSRule = function (selector, declarations) {
   var styleSheet;
   if (document.styleSheets) {
     if (document.styleSheets.length === 0) {
       var styleElement;
       if (document.createElement && (styleElement = document.createElement('style'))) {
         styleElement.type = 'text/css';
         document.getElementsByTagName('head')[0].appendChild(styleElement);
         styleSheet = styleElement.sheet;
       }
     }
     
     if (document.styleSheets.length > 0) {
       styleSheet = document.styleSheets[document.styleSheets.length - 1];
       if (styleSheet.insertRule) {
         styleSheet.insertRule(
           selector + ' { ' + declarations + ' }',
           styleSheet.cssRules.length
         );
       } else if (styleSheet.addRule) {
         styleSheet.addRule(selector, declarations);
       }
     }
   }
}

// declare dynamically a css file
Dynamic.requireCSS = function (cssName) {
  var links = document.getElementsByTagName("LINK");
  for (var i = 0; i < links.length; i++) {
    var link = links[i];
    if (link.rel == "stylesheet" && (link.href == cssName || link.name == cssName)) return;
  }
  var style = document.createElement('link');
  style.href = cssName;
  style.rel = "stylesheet";
  style.type = "text/css";
  style.name=cssName
  document.getElementsByTagName('head')[0].appendChild(style);
}

/* This is much faster than using (el.innerHTML = str) when there are many
existing descendants, because in some browsers, innerHTML spends much longer
removing existing elements than it does creating new ones. */
function replaceHtml(el, html) {
  var oldEl = (typeof el === "string" ? document.getElementById(el) : el);
  var newEl = document.createElement(oldEl.nodeName);
  
  // Preserve the element's id and class (other properties are lost)
  newEl.id = oldEl.id;
  newEl.className = oldEl.className;
  
  // Replace the old with the new
  newEl.innerHTML = html;
  oldEl.parentNode.replaceChild(newEl, oldEl);
  
  /* Since we just removed the old element from the DOM, return a reference
  to the new element, which can be used to restore variable references. */
  return newEl;
}
