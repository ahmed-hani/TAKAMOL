var sel;
var selArray = new Array();
var qryArray = new Array();
var actArray = new Array();  
var sortable;

function popAll() {
  while(true) {
    var id = selArray.pop();
    var qryId = qryArray.pop();
    if (id == undefined || qryId == undefined) break;
    var elt = $("item-" + qryId + "-" + id);
    if (elt != undefined) {
      Element.removeClassName(elt, "trSelected");
      elt.removeAttribute("csSel");
    }
  }
}
 
function doRowClick(event) {
  var elt = Event.findElement(event, "TR");
  if (selArray.length > 0 && !event.ctrlKey && !event.metaKey && vKeyCode != 224) {
    popAll();
  }
  Element.addClassName(elt, "trSelected");
  elt.setAttribute("csSel", "true");
  selArray.push(elt.getAttribute("csItemKey"));
  qryArray.push(elt.getAttribute("csQryId"));
  if (selArray.length == 1) {
    if (!Element.visible("rightSpan")) {
      showRightSpan();
    }
    var id = selArray[0];
    var qryId = qryArray[0];
    $("selItems").value = id;
    var url = "Feeds?FeedsService=ServiceChannels&action=getSelectedItems&Template=apps/feeds/templates/detail&idList=" + id;
    window.open(url, "detFrame");
    markAsRead(elt.getAttribute("csItemKey"), elt.getAttribute("csQryId"));
  } else {
    
  }
}

function markAsRead(id, qryId) {
  var elt = $("item-" + qryId + "-" + id);
  if (!Element.hasClassName(elt, "read-1")) {
    Element.removeClassName(elt, "read-0");
    Element.addClassName(elt, "read-1");
  }
}
 
function showSelectedItems() {
  //var rows = document.getElementsByTagName("TR");
  var idList = "";
  for (var i = 0; i < selArray.length; i++) {
    if (idList.length > 0) idList += ",";
    var id = selArray[i];
    var qryId = qryArray[i];
    idList += id;
    markAsRead(id, qryId);
  }
  if (idList.length > 0) {
	$("selItems").value = idList; 
	var url = "Feeds?FeedsService=ServiceChannels&action=getSelectedItems&Template=apps/feeds/templates/detail&idList=" + idList;
	window.open(url, "detFrame");
  }
}
 
function copyDetail() {
  var str = frames["detFrame"].document.body.innerHTML;
}

function doRowMouseOver(elt) {
  Element.addClassName(elt, "trMouseOver");
}

function doRowMouseOut(elt) {
  Element.removeClassName(elt, "trMouseOver");
}
 
function hideFilter(ucId) {
  if (ucId != "global" && ucId != "0") {
    new Ajax.Request("Feeds", {method: 'get', parameters: "FeedsService=ServiceChannels&action=hideFilter&ucId=" + ucId});
  }
  Element.remove($("uc-" + ucId));
}
 
function showFilter(ucId) {
  if (!$("uc-" + ucId)) {
    new Insertion.Bottom("visible", "<div id=uc-" + ucId + "></div>");
    new Ajax.Updater("uc-" + ucId, "Feeds", {method: 'get', evalScripts: true, parameters: "FeedsService=ServiceChannels&action=getUserFilters&Template=apps/feeds/templates/filterWindow&GlobalQuery=&idList=" + ucId,
      onComplete: function() {
        Sortable.destroy($("visible"));
        Sortable.create('visible',{tag:'div', handle: 'handle', ghosting:false, constraint: 'vertical', onUpdate: setFiltersOrder});
        Element.update("span-" + ucId, trShow);
      }
    });
    new Ajax.Request("Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=showFilter&ucId=" + ucId});
  }
}
 
function setFiltersOrder() {
  var elts = $("visible").childNodes;
  var str = "";
  for (var i = 0; i < elts.length; i++) {
    if (elts[i].tagName != "DIV") continue;
    if (i > 0) str += ",";
    str += elts[i].id.substr(3);
  }
  new Ajax.Request("Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=setFiltersOrder&idList=" + str});
}
 
function showMailForm() {
  if (Element.visible("mailForm")) {
    Element.hide("mailForm");
  } else {
    Element.show("mailForm");
  }
}
 
function sendMail() {
  new Ajax.Request("Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=mailSelectedItems&idList=" + $F("selItems") + "&To=" + $F("to") + "&Subject=" + $F("subject")});
  Element.hide($("mailForm"));
  Form.reset($("detForm"));
}
 
function cancelMailSending() {
  Element.hide("mailForm");
  Form.reset($("mailForm"));
}
 
function toggleActivation(event) {
  var elt = Event.element(event);
  var st = elt.getAttribute("csStatus");
  if (st == "playing") {
    pause(elt);
  } else {
    play(elt);
  }
}
 
function play(elt) {
  if (!elt) return;
  var st = elt.getAttribute("csStatus");
  if (st != null && st == "playing") return;
  elt.setAttribute("csStatus", "playing");
  Element.removeClassName(elt, "img-play");
  Element.addClassName(elt, "img-pause");
  elt.title = trPause;
  var queryId = elt.getAttribute("csQueryId");
  var ajax = actArray[queryId];
  if (ajax != null) {
    ajax.start();
    Element.hide("pause-" + queryId);
  }
  Element.hide("queryForm-" + queryId);
}
 
function pause(elt) {
  if (!elt) return;
  elt.setAttribute("csStatus", "pause");
  Element.removeClassName(elt, "img-pause");
  Element.addClassName(elt, "img-play");
  //elt.src = "apps/feeds/images/control_play_blue.png";
  elt.title = trPlay;
  var queryId = elt.getAttribute("csQueryId");
  var ajax = actArray[queryId];
  if (ajax != null) {
    ajax.stop();
    Element.show("pause-" + queryId);
  }
}
 
function printDetail() {
  frames['detFrame'].focus();
  frames['detFrame'].print();
}
 
function getAncestorUsingClass(obj, className) {
  var elt = obj.parentNode;
  while (elt != null) {
    if (elt.nodeType == 1 && elt.className == className) break;
    elt = elt.parentNode;
  }
  return elt;
}
 
function doPaginate(page, queryId) {
  var pageCount = $F("pageCount-" + queryId) * 1;
  var curPage = $F("page-" + queryId) * 1;
  if (page == "next") {
    page = curPage + 1;
  } else if (page == "previous") {
    page = curPage - 1;
  }

  var crit = $F("qu-" + queryId);
  var url = $F("search-url-" + queryId) + crit + "&Page=" + page;
  new Ajax.Updater("items-" + queryId, "Feeds", {method: 'get', evalScripts: true, parameters: url});
}

function setPauseStatus(page, queryId) {
  if (queryId == "global" || queryId == "0") return;
  var elt = $("st-" + queryId);
  if (elt != null) {
    var crit = $F("qu-" + queryId);
    if (page == 1 && crit == "") {
      play(elt);
    } else {
	  pause(elt);
    }
  }
}

function setItemStatus(tableId) {
  var idList = "," + selArray.join() + ",";
  var trs = $(tableId).getElementsByTagName("TR");
  for (var i = 0; i < trs.length; i++) {
    var elt = trs[i];
    var id = elt.getAttribute("csItemKey");
    if (idList.indexOf("," + id + ",") != -1) {
  	  Element.addClassName(elt, "trSelected");
  	  elt.setAttribute("csSel", "true");
    }
  }
}

function getQueryId(event) {
  var qf = Event.element(event);
  var fwin = getAncestorUsingClass(qf, "filterWindow");
  var qid = fwin.getAttribute("csQueryId");
  return qid;
}
 
function getUcId(event) {
  var qf = Event.element(event);
  var fwin = getAncestorUsingClass(qf, "filterWindow");
  var qid = fwin.getAttribute("csUcId");
  return qid;
}
 
function openAndCloseQueryForm(event) {
  var qid = getQueryId(event);
  var divId = "queryForm-" + qid;
  if (Element.visible(divId)) {
    Element.hide(divId);
  } else {
    Element.show(divId);
  }
}
 
function addCriteriaAndSearch(event) {
  var qid = getQueryId(event);
  var crit = $F("qu-" + qid);
  var elt = $("st-" + qid);
  pause(elt);
  var url = $F("search-url-" + qid) + crit;
  new Ajax.Updater("items-" + qid, "Feeds", {method: 'get', parameters: url, 
      onComplete: function() {Element.show("pause-" + qid); } });
}

function doGlobalQuery() {
  if ($("global-uc") == null) {
    alert("Global query record not found in the [Query] table");  
	return;
  }
  var ucId = $F("global-uc");
  if (!$("uc-" + ucId)) {
    new Insertion.Top("visible", "<div id='uc-" + ucId + "'></div>");
  }
  //var pars = 'Template=apps/feeds/templates/globalSearchWindow&UseFM=yes&CompQuery=' + escape(escape($F('globalQuery')));
  var pars = 'FeedsService=ServiceChannels&action=getUserFilters&Template=apps/feeds/templates/filterWindow&idList=' + ucId + '&GlobalQuery=' + $F('globalQuery');
  new Ajax.Updater('uc-' + ucId, 'Feeds', {method: 'post', evalScripts: true, parameters: pars});
}

function toggleFilterStatus(event) {
  var elt = Event.element(event);
  var qid = getQueryId(event);
  var fwin = $("items-" + qid);
  if (Element.visible(fwin)) {
    elt.src = "images/other/plus.gif";
    Element.hide(fwin);
	var stElt = $("st-" + qid);
	pause(stElt);
  } else {
    elt.src = "images/other/minus.gif";
    Element.show(fwin);
	var stElt = $("st-" + qid);
	play(stElt);
  }
}

var currentQueryId = null;
var onClose;
var doUpdateAction = false;

function editQuery(event, title) {
  var qid = getQueryId(event);
  currentQueryId = qid;
  doUpdateAction = false;
  
  var url = "Feeds?FeedsService=ServiceChannels&action=getQuery&Template=apps/feeds/templates/filterFields&QueryId=" + qid;    
  filterWindow = new Window('filterFields', {className: "alphacube", title: title, width:400, height:400, opacity: 1, url: url,
    showEffect: Element.show, hideEffect: Element.hide}); 
  filterWindow.setDestroyOnClose(); 
  filterWindow.showCenter(true);
  if (onClose == null) {
    onClose = { onDestroy: doWinDestroy };
  }
  Windows.addObserver(onClose);
}

function doWinDestroy(eventName, win) {
  if (currentQueryId == null || !doUpdateAction) return;
  var elt = $("st-" + currentQueryId);
  pause(elt); 
  play(elt);
  currentQueryId = null;
  alert(trQueryUpdateInfo);
}

function closeQuery() {
  if ($("filterFields")) {
    Element.remove("filterFields");
  }
}

function addFilter(title) {
  var url = "Feeds?FeedsService=ServiceChannels&action=getQuery&Template=apps/feeds/templates/filterFields&AddUC=yes";    
  var filterWindow = new Window('filterFields', {className: "alphacube", title: title, width:400, height:400, opacity: 1, url: url,
    showEffect: Element.show, hideEffect: Element.hide}); 
  filterWindow.setDestroyOnClose(); 
  filterWindow.showCenter(true); 
}

function showFilters(title) {
  var win = new Window('window_id', {className: "alphacube", title: title, width:400, height:320, opacity: 1, 
    showEffect: Element.show, hideEffect: Element.hide}); 
  new Ajax.Updater(win.getContent(), "Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=getUserFilters&Template=apps/feeds/templates/availableUserFilters"});
  win.setDestroyOnClose(); 
  win.showCenter(true); 
}

function showAvailableFilters(title) {
  var win = new Window('window_id', {className: "alphacube", title: title, width:400, height:320, opacity: 1,
    showEffect: Element.show, hideEffect: Element.hide}); 
  new Ajax.Updater(win.getContent(), "Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=getAvailableFilters&Template=apps/feeds/templates/availableFilters"});
  win.setDestroyOnClose(); 
  win.showCenter(true); 
}

function subscribe(queryId) {
  new Ajax.Request("Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=addUserQuery&queryId=" + queryId});
  Element.remove("tr-" + queryId);
}

function unsubscribe(ucId) {
  new Ajax.Request("Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=removeUserQuery&ucId=" + ucId});
  Element.remove("tr-" + ucId);
}
  
function deleteQuery(queryId, ucId) {
  if (confirm(trConfDel)) {
    new Ajax.Request("Feeds", {method: "get", parameters: "FeedsService=ServiceChannels&action=deleteQuery&queryId=" + queryId});
    Element.remove("tr-" + ucId);
  }
}

function createSortable() {
  if (sortable != null) {
    sortable = null;
  }
  sortable = Sortable.create('visible', {tag: 'div', handle: 'handle', containment:['visible'], ghosting:false, constraint: 'vertical', onUpdate: setFiltersOrder});
}

function hideRightSpan() {
  Element.hide("rightSpan");
  $("leftSpan").style.width = "96%";
}

function showRightSpan() {
  $("leftSpan").style.width = "48%";
  Element.show("rightSpan");
}

function doMTBOver(event) {
  var elt = Event.element(event);
  if (elt.className == "tbb") {
    elt.className = "tbb-hover";
  }
}

function doMTBOut(event) {
  var elt = Event.element(event);
  if (elt.className == "tbb-hover") {
    elt.className = "tbb";
  }
}
 
function enableFilter(ucId) {
  new Ajax.Request("Feeds", {
    method: "get", 
  	parameters: "FeedsService=ServiceChannels&action=enableFilter&ucId=" + ucId, 
  	onSuccess: function(resp) {
  	  Element.update("act-" + ucId, linkDisable.replace(/\?/, ucId));
  	}, 
  	onFailure: function(resp) {
  	  Element.update("act-" + ucId, linkEnable.replace(/\?/, ucId));
  	} 
  });
  Element.update("act-" + ucId, "Processing...");
} 

function disableFilter(ucId) {
  new Ajax.Request("Feeds", {
    method: "get", 
  	parameters: "FeedsService=ServiceChannels&action=disableFilter&ucId=" + ucId, 
  	onSuccess: function(resp) {
  	  Element.update("act-" + ucId, linkEnable.replace(/\?/, ucId));
  	}, 
  	onFailure: function(resp) {
  	  Element.update("act-" + ucId, linkDisable.replace(/\?/, ucId));
  	} 
  });
  Element.update("act-" + ucId, "Processing...");
} 

function storeKeyCode(event) {
  var e = event || window.event;
  vKeyCode = e.keyCode;
}
