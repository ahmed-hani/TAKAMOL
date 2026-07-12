es_createDiv();
function es_createDiv(host, cn) {
  if(window.name=="menu_tree"){
    alert("DNDFavoriteLink");
    return;
  }
  pageframes=document.getElementsByTagName("frameset");
  var url = "";

  var ie = false;
  var p = "fixed";
  if (navigator.appName.indexOf("Microsoft") != -1) {
    ie = true;
     p = "absolute";
  }
  url = window.eshost + "BookMark?doAction=getFavorite&Template=favorite/addnewfav.htm&WinUrl="+escape(location.href)+"&winTitle="+escape(document.title);
  if(pageframes[0]) {
    var the_window=window.open(url,"addBookmark",'resizable=no;Heigth=60px')
    the_window.focus();
  } else {
    var dw = document.body.clientWidth * 1;
    var dh = document.body.clientHeight * 1;
    if (dw > screen.availWidth) dw = screen.availWidth;
    if (dh > screen.availHeight) dh = screen.availHeight - 100;
    var wl = (dw - 500) / 2;
    var wh = (dh - 400) / 2;

    addStyleSheet();

    var shad = document.createElement("div");
    shad.id = "esDiscoverShad";
    var ss = shad.style;

    if (ie) {
      setStyle(ss, "520px", "260px", (wl - 10) + "px", (wh - 10) + "px", p);
    } else {
      setStyle(ss, "100%", "100%", "0px", "0px", p);
    }
    document.body.appendChild(shad);

    var div = document.createElement("div");
    div.id = "esDiscover";
    var s = div.style;

    setStyle(s, "500px", "240px", wl + "px", wh + "px", p);
    document.body.appendChild(div);

    var cd = document.createElement("div");
    cd.style.borderBottom = "1px solid blue";
    cd.style.textAlign = "right";
    cd.innerHTML = "<a href='javascript: doClose();'>[X]</a>&nbsp;";
    div.appendChild(cd);

    var i = document.createElement("iframe");
    i.id = "esIframe";
    i.width = "480";
    i.height = "200";
    i.frameBorder = 0;
    i.scrolling="no";
    i.src = url;
    div.appendChild(i);
  }
}

function addStyleSheet() {
  var style = document.createElement('link');
  style.href = window.eshost + "css/favorite/discover.css";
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



 function doClose() {
  var div = document.getElementById("esDiscover");
  if (div != null) {
    div.parentNode.removeChild(div, true);
  }
  div = document.getElementById("esDiscoverShad");
  if (div != null) {
    div.parentNode.removeChild(div, true);
  }
}

function ESAltLink() {
  this.link = "";
  this.title = "";
  this.type = "";
}



function addCSSRule(selector, declarations) {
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
