
var n = (document.all)? false:true


function findPosX(obj){
  var curleft = 0;
  if (obj.offsetParent){
    while (obj.offsetParent){
    	curleft += obj.offsetLeft;
    	obj = obj.offsetParent;
    }
  }else if (obj.x){
    curleft += obj.x;
  }
  return curleft;
}
  
function findPosY(obj){
  var curtop = 0;
  if (obj.offsetParent){
    while (obj.offsetParent){
      curtop += obj.offsetTop;
      obj = obj.offsetParent;
    }
  }else if (obj.y){
    curtop += obj.y;
  }
  return curtop;
}


/* -------------------------------------------------- */
//* recuperation de la position de souris */
/* var Souris = null;
document.onmousemove = function(event){ //IE
  Souris = new PointSouris(event);
}
document.onMouseDown = "Souris = new PointSouris(event); return false;" //Mozilla

function PointSouris(evt){
  var curBrowser = navigator.appName;
  if(curBrowser.indexOf("Microsoft")!=-1){
    this.Top=event.clientY;
    this.Left=event.clientX;
  }else if(curBrowser.indexOf("Netscape")!=-1){
    this.Top=parseInt(evt.clientY);
    this.Left=parseInt(evt.clientX);
  }
} */


//*****************************************************************************
// Do not remove this notice.
//
// Copyright 2001 by Mike Hall.
// See http://www.brainjar.com for terms of use.
//*****************************************************************************
// Determine browser and version.
function Browser() {

  var ua, s, i;

  this.isIE    = false;
  this.isNS    = false;
  this.version = null;

  ua = navigator.userAgent;

  s = "MSIE";
  if ((i = ua.indexOf(s)) >= 0) {
    this.isIE = true;
    this.version = parseFloat(ua.substr(i + s.length));
    return;
  }

  s = "Netscape6/";
  if ((i = ua.indexOf(s)) >= 0) {
    this.isNS = true;
    this.version = parseFloat(ua.substr(i + s.length));
    return;
  }

  // Treat any other "Gecko" browser as NS 6.1.

  s = "Gecko";
  if ((i = ua.indexOf(s)) >= 0) {
    this.isNS = true;
    this.version = 6.1;
    return;
  }
}

var browser = new Browser();

// Global object to hold drag information.

var dragObj = new Object();
dragObj.zIndex = 0;

var dragDoc = null;

function dragStart(event, id) {
  var el;
  var x, y;

  // If an element id was given, find it. Otherwise use the element being clicked on.
  if (id){
    dragObj.elNode = document.getElementById(id);
  }else {
    if (browser.isIE){
      dragObj.elNode = window.event.srcElement;
    }
    if (browser.isNS){
      dragObj.elNode = event.target;
    }
    // If this is a text node, use its parent element.
    if (dragObj.elNode.nodeType == 3){
      dragObj.elNode = dragObj.elNode.parentNode;
    }
  }

  // Get cursor position with respect to the page.
  if (browser.isIE) {
    x = window.event.clientX + document.documentElement.scrollLeft
      + document.body.scrollLeft;
    y = window.event.clientY + document.documentElement.scrollTop
      + document.body.scrollTop;
  }
  if (browser.isNS) {
    x = event.clientX + window.scrollX;
    y = event.clientY + window.scrollY;
  }

  // Save starting positions of cursor and element.
  dragObj.cursorStartX = x;
  dragObj.cursorStartY = y;
  dragObj.elStartLeft  = parseInt(dragObj.elNode.style.left, 10);
  dragObj.elStartTop   = parseInt(dragObj.elNode.style.top,  10);

  if (isNaN(dragObj.elStartLeft)) dragObj.elStartLeft = 0;
  if (isNaN(dragObj.elStartTop))  dragObj.elStartTop  = 0;

  // Update element's z-index.
  dragObj.elNode.style.zIndex = ++dragObj.zIndex;

  // Capture mousemove and mouseup events on the page.
  if (browser.isIE) {
    document.attachEvent("onmousemove", dragGo);
    document.attachEvent("onmouseup",   dragStop);
    window.event.cancelBubble = true;
    window.event.returnValue = false;
  }
  if (browser.isNS) {
    document.addEventListener("mousemove", dragGo,   true);
    document.addEventListener("mouseup",   dragStop, true);
    event.preventDefault();
  }
  try{
    doAfterDragStart();
  } catch (e) {
    void(0);
  }
}

function dragGo(event) {
  var x, y;

  // Get cursor position with respect to the page.
  if (browser.isIE) {
    x = window.event.clientX + document.documentElement.scrollLeft
      + document.body.scrollLeft;
    y = window.event.clientY + document.documentElement.scrollTop
      + document.body.scrollTop;
  }
  if (browser.isNS) {
    x = event.clientX + window.scrollX;
    y = event.clientY + window.scrollY;
  }

  // Move drag element by the same amount the cursor has moved.
  dragObj.elNode.style.left = (dragObj.elStartLeft + x - dragObj.cursorStartX) + "px";
  dragObj.elNode.style.top  = (dragObj.elStartTop  + y - dragObj.cursorStartY) + "px";

  if (browser.isIE) {
    window.event.cancelBubble = true;
    window.event.returnValue = false;
  }
  if (browser.isNS){
    event.preventDefault();
  }
}

function dragStop(event) {
  // Stop capturing mousemove and mouseup events.
  if (browser.isIE) {
    document.detachEvent("onmousemove", dragGo);
    document.detachEvent("onmouseup",   dragStop);
  }
  if (browser.isNS) {
    document.removeEventListener("mousemove", dragGo,   true);
    document.removeEventListener("mouseup",   dragStop, true);
  }
  try{
    doAfterDragStop();
  } catch (e) {
    void(0);
  }
}
//*****************************************************************************
//*****************************************************************************



/* --------------------------------------------------------------------------- */
// Fonctions pour le contournement du BUG Internet Explorer sur les <SELECT ...>

function fDomOffset (oObj, sProp){
  var iVal = 0;
  while (oObj && oObj.tagName != 'BODY'){
    eval('iVal += oObj.' + sProp + ';');
    oObj = oObj.offsetParent;
  }
  return iVal;
}

function fSwapSelect(sId){
  oObj = document.getElementById(sId); 
  Top_Element  = fDomOffset(oObj, 'offsetTop'); 
  Left_Element  = fDomOffset(oObj, 'offsetLeft'); 
  Largeur_Element  = oObj.offsetWidth; 
  Hauteur_Element  = oObj.offsetHeight; 
  oSelects = document.getElementsByTagName('SELECT'); 
  if (oSelects.length > 0) { 
    for (i = 0; i < oSelects.length; i++) { 
      oSlt = oSelects[i]; 
      Top_Select = fDomOffset(oSlt, 'offsetTop'); 
      Left_Select = fDomOffset(oSlt, 'offsetLeft'); 
      Largeur_Select = oSlt.offsetWidth; 
      Hauteur_Select = oSlt.offsetHeight; 
      isLeft = false; 
      if ((Left_Element > (Left_Select - Largeur_Element)) && (Left_Element < (Left_Select + Largeur_Select))) { 
        isLeft = true; 
      } 
      isTop = false; 
      if ((Top_Element > (Top_Select - Hauteur_Element)) && (Top_Element < (Top_Select + Hauteur_Select))) { 
        isTop = true; 
      } 
      if (isLeft && isTop) { 
        sVis = (oObj.style.visibility == 'hidden') ? 'visible' : 'hidden'; 
        if (oSlt.style.visibility != sVis) {oSlt.style.visibility = sVis;} 
      } else { 
        if (oSlt.style.visibility != 'visible') {oSlt.style.visibility = 'visible';} 
      } 
    } 
  } 
} 

function forceVisibleSelect(){
  oSelects = document.getElementsByTagName('SELECT');
  if (oSelects.length > 0) {
    for (i = 0; i < oSelects.length; i++) { 
      oSlt = oSelects[i]; 
      if (oSlt.style.visibility != 'visible') {
        oSlt.style.visibility = 'visible';
      }
    }
  }
}
/* --------------------------------------------------------------------------- */
