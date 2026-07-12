var es_frame = null;

function es_checkFrames(win) {
    if (win == null) {
        win = window;
    }
    if (win.frames.length > 0) {
        var f = [];
        for (var i = 0; i < win.frames.length; i++) {
            
        }
    }
}

function es_createDiv(host, cn) {
  var dw = document.body.clientWidth * 1;
  var dh = document.body.clientHeight * 1;
  if (dw > screen.availWidth) dw = screen.availWidth;
  if (dh > screen.availHeight) dh = screen.availHeight - 100;
  var wl = (dw - 750) / 2;
  var wh = (dh - 400) / 2;

  addStyleSheet();
  
  var url = window.eshost + "Exec?Template=apps/ewh/templates/List&DataFlow=ras/List.dfl&ForceLogin=true&URI=" + escape(window.location);
  var ie = false;
  var p = "fixed";
  if (navigator.appName.indexOf("Microsoft") != -1) {
    ie = true;
    p = "absolute";
  }
  var shad = document.createElement("div");
  shad.id = "esShadow";
  var ss = shad.style;
  
  if (ie) {
    setStyle(ss, "770px", "420px", (wl - 10) + "px", (wh - 10) + "px", p);
  } else {
    setStyle(ss, "100%", "100%", "0px", "0px", p);
  }
  document.body.appendChild(shad);
  
  var div = document.createElement("div");
  div.id = "esWindow";
  var s = div.style;
  setStyle(s, "750px", "400px", wl + "px", wh + "px", p);
  document.body.appendChild(div);
  
  var cd = document.createElement("div");
  cd.style.borderBottom = "1px solid blue";
  cd.style.textAlign = "right";
  cd.innerHTML = "<a href='javascript: doClose();'>[X]</a>&nbsp;";
  div.appendChild(cd);
  
  var i = document.createElement("iframe");
  i.id = "esIframe";
  i.width = "730";
  i.height = "380";
  i.frameBorder = 0;

  i.src = url;
  div.appendChild(i);
}

function addStyleSheet() {
  var style = document.createElement('link');
  style.href = window.eshost + "apps/ewh/css/ew.css";
  style.rel = "stylesheet";
  style.type = "text/css";
  document.getElementsByTagName('head')[0].appendChild(style);
}

function setStyle(s, w, h, l, t, p) {
  s.position = p;
  s.height = h;
  s.width = w;
  s.left = l;
  s.top = t;
}

es_createDiv();

function doClose() {
  var div = document.getElementById("esWindow");
  if (div != null) {
    div.parentNode.removeChild(div, true);
  }
  div = document.getElementById("esShadow");
  if (div != null) {
    div.parentNode.removeChild(div, true);
  }
}
