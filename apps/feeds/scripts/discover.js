function es_createDiv(host, cn) {
  var dw = document.body.clientWidth * 1;
  var dh = document.body.clientHeight * 1;
  if (dw > screen.availWidth) dw = screen.availWidth;
  if (dh > screen.availHeight) dh = screen.availHeight - 100;
  var wl = (dw - 500) / 2;
  var wh = (dh - 400) / 2;

  //alert(dw + " " + dh + " - " + screen.availWidth + " " + screen.availHeight);

  addStyleSheet();
  
  var val = getAlternateLink();
  var url = "";
  if (val.link == "") {
    alert("No RSS found in this page");
    return;
  } else if (val.link == "+++") {
    url = window.eshost + "Feeds?FeedsService=Site&action=FeedsSite&DBName=${sd.Feeds_DBNAME}&TableName=CHANNEL&Mode=insert&Template=/apps/feeds/templates/choose-link.htm&url=" 
    	+ encodeURIComponent(location.href) + "&title=" + encodeURIComponent(document.title);
  } else {
    url = window.eshost + "Feeds?FeedsService=ServiceChannels&action=getChannel&DBName=${sd.Feeds_DBNAME}&TableName=CHANNEL&Mode=insert&Template=/apps/feeds/templates/channelParams.htm&getCurrentUserChannel=true&url=" 
        + encodeURIComponent(location.href) + "&link=" + encodeURIComponent(val.link) + "&title=" + encodeURIComponent(val.title) + "&type=" + encodeURIComponent(val.type);
  }

  var ie = false;
  var p = "fixed";
  if (navigator.appName.indexOf("Microsoft") != -1) {
    ie = true;
    p = "absolute";
  }
  var shad = document.createElement("div");
  shad.id = "esDiscoverShad";
  var ss = shad.style;
  
  if (ie) {
    setStyle(ss, "520px", "420px", (wl - 10) + "px", (wh - 10) + "px", p);
  } else {
    setStyle(ss, "100%", "100%", "0px", "0px", p);
  }
  document.body.appendChild(shad);
  
  var div = document.createElement("div");
  div.id = "esDiscover";
  var s = div.style;
  setStyle(s, "500px", "400px", wl + "px", wh + "px", p);
  document.body.appendChild(div);
  
  var cd = document.createElement("div");
  cd.style.borderBottom = "1px solid blue";
  cd.style.textAlign = "right";
  cd.innerHTML = "<a href='javascript: doClose();'>[X]</a>&nbsp;";
  div.appendChild(cd);
  
  var i = document.createElement("iframe");
  i.id = "esIframe";
  i.width = "480";
  i.height = "380";
  i.frameBorder = 0;

  i.src = url;
  div.appendChild(i);
}

function addStyleSheet() {
  var style = document.createElement('link');
  style.href = window.eshost + "apps/feeds/css/discover.css";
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
 
function getAlternateLink() {
  var links = document.getElementsByTagName("LINK");
  var ctr = 0;
  var ret = new ESAltLink();
  for (var i = 0; i < links.length; i++) {
    var link = links[i];
    if (link.getAttribute("rel").toLowerCase() == "alternate") {
      ctr++;
      ret.link = link.getAttribute("href");
      if (ret.link.substr(0,1) == "/") {
    	  ret.link = location.protocol + "//" + location.host + ret.link;
      }
      ret.title = link.getAttribute("title");
      ret.type = link.getAttribute("type");
    }
  }
  if (ctr > 1) {
    ret.link = "+++";
  }
  return ret;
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