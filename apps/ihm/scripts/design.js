var selArray = [];
var handleArray = [];
var sizeHandle, moveHandle, srHandle, sdHandle;
var drag, srDrag, sdDrag, move;
var sel;
var posMode = "rel";
var sorting = false;
var fieldSetCount = 0;
var tabCount = 0;
var tabs;
var designMode = true;
var tblSS;
var styleDlg;
var bdArrows = [];
var borders = ["borderTop", "borderRight", "borderBottom", "borderLeft"];

window.onresize = hideHandles;
_ie = (/MSIE/.test(navigator.userAgent) && !window.opera);
_moz = /Gecko/.test(navigator.userAgent);
 


function doMouseOver(event) {
    var elt = Event.element(event);
    if (elt.getAttribute("csMod") == "this" || elt.parentNode && elt.parentNode.getAttribute && elt.parentNode.getAttribute("csMod") == "child") {
        Element.addClassName(elt, "mo");
    }
}
    
function doMouseOut(event) {
    var elt = Event.element(event);
    if (elt.getAttribute("csMod") == "this" || elt.parentNode && elt.parentNode.getAttribute && elt.parentNode.getAttribute("csMod") == "child") {
        Element.removeClassName(elt, "mo");
    }
}

function doClick(event) {
    var elt = Event.element(event);
    if (!Element.hasClassName(elt, "mo")) {
        if (elt != sizeHandle && elt != moveHandle) {
            hideHandles();
            unselect();
        }
        return;
    }
    var e = event || window.event;
    if (!e.ctrlKey) {
        unselect();
    }
    hideHandles();
    Element.removeClassName(elt, "mo");
    if (!sorting) {
        sel = elt;
        posHandles(elt);
        Element.addClassName(elt, "sel");
        selArray.push(elt);
    } else {
        sorting = false;
    }
}

function unselect() {
    while (true) {
        var one = selArray.pop();
        if (one == undefined) break;
        Element.removeClassName(one, "sel");
    }
}

function posHandles(elt) {
    posSizeHandles(elt);
    posMoveHandle(elt);
    showHandles();
}

function posSizeHandles(elt) {
    var id = elt.id;
    var pos = Position.cumulativeOffset(elt);
    var dim = Element.getDimensions(elt);
    var x1 = pos[0] + dim.width - 4;
    var xd = pos[0] + (dim.width / 2) - 4;
    var y1 = pos[1] + dim.height - 4 - 60;
    var yr = pos[1] + (dim.height / 2) - 4 - 60;
    Element.setStyle(sizeHandle, {left: x1 + "px", top: y1 + "px"});
    Element.setStyle(srHandle, {left: x1 + "px", top: yr + "px"});
    Element.setStyle(sdHandle, {left: xd + "px", top: y1 + "px"});
}

function posMoveHandle(elt) {
    var id = elt.id;
    var pos = Position.cumulativeOffset(elt);
    Element.setStyle(moveHandle, {left: (pos[0]) + "px", top: (pos[1] - 60) + "px"});
}

function setDragResize(handle, constr) {
    var x1, y1, sw, sh, initPos;
    
    var drg = new Draggable(handle, {
        constraint: constr,
        snap: function(x, y) {
            if (x < initPos[0]) x = initPos[0];
            if (y < initPos[1]) y = initPos[1];
            return[x, y];
        },
        
        onStart: function() {
            initPos = Position.cumulativeOffset(sel);
            var pos = Position.cumulativeOffset(handle);
            x1 = pos[0];
            y1 = pos[1];
            var dim = Element.getDimensions(sel);
            sw = dim.width;
            sh = dim.height;
            hideOtherHandles(handle);
        },
        
        onDrag: function() {
            var pos = Position.cumulativeOffset(handle);
            var x2 = pos[0];
            var y2 = pos[1];
            if (x2 == x1 && y2 == y1) return;
            for (var i = 0; i < selArray.length; i++) {
                var elt = selArray[i];
                var nw, nh;
                var styleWidth = elt.getStyle("width");
                var styleHeight = elt.getStyle("height");
                var dim = Element.getDimensions(elt);
                if (handle == sizeHandle || handle == srHandle) {
                    if (styleWidth != null && styleWidth.indexOf("%") == -1) {
                        nw = parseInt(styleWidth) - x1 + x2;
                    } else {
                        nw = dim.width - x1 + x2;
                    }
                    Element.setStyle(elt, {width: nw + "px"});
                }
                if (handle == sizeHandle || handle == sdHandle) {
                    if (styleHeight != null && styleHeight.indexOf("%") == -1) {
                        nh = parseInt(styleHeight) - y1 + y2;
                    } else {
                        nh = dim.height - y1 + y2;
                    }
                    Element.setStyle(elt, {height: nh + "px"});
                }
            }
            x1 = x2;
            y1 = y2;
        },
        onEnd: function() {
            posSizeHandles(sel);
            showHandles();
        }
    });
    return drg;
}

function setDragMove() {
    var x1, y1;
    
    move = new Draggable(moveHandle, {
        onStart: function() {
            var pos = Position.cumulativeOffset(moveHandle);
            x1 = pos[0];
            y1 = pos[1];
            hideOtherHandles(moveHandle);
        },
        onDrag: function() {
            var pos = Position.cumulativeOffset(moveHandle);
            var x2 = pos[0];
            var y2 = pos[1];
            if (x2 == x1 && y2 == y1) return;
            for (var i = 0; i < selArray.length; i++) {
                var elt = selArray[i];
                var nl, nt;
                var styleLeft = elt.getStyle("left");
                var styleTop = elt.getStyle("top");
                if (styleLeft != null && styleTop != null) {
                    nl = parseInt(styleLeft) + x2 - x1;
                    nt = parseInt(styleTop) + y2 - y1;
                } else {
                    var posElt = Position.cumulativeOffset(elt);
                    nl = posElt[0] + (x2 - x1);
                    nt = posElt[1] + (y2 - y1);
                }
                Element.setStyle(elt, {position: "absolute", left: nl + "px", top: nt + "px"});
            }
            x1 = x2;
            y1 = y2;
        },
        onEnd: function() {
            posHandles(sel);
            showHandles();
        }
    });
}

function showHandles() {
    for (var i = 0; i < handleArray.length; i++) {
        var hdl = handleArray[i];
        if (hdl != moveHandle || (sel != null && Element.getStyle(sel, "position") == "absolute")) {
            Element.show(handleArray[i]);
        }
    }
}

function hideHandles() {
    hideOtherHandles(null);
}

function hideOtherHandles(handle) {
    for (var i = 0; i < handleArray.length; i++) {
        if (handleArray[i] != handle) {
            Element.hide(handleArray[i]);
        }
    }
}

function createHandle(tag) {
    var handle = document.createElement(tag);
    Element.hide(handle);
    $("fieldsTable").appendChild(handle);
    handleArray.push(handle);
    return handle;
}

function initDesigner() {
    var forms = document.forms;
    for (var i = 0; i < forms.length; i++) {
        var elts = forms[i].elements;
        for (var j = 0; j < elts.length; j++) {
            elts[j].onblur = null;
        }
    }
    
    //$("fieldsTable").style.height = document.documentElement.clientHeight - 60 + "px";
    sizeHandle = createHandle("tt");
    drag = setDragResize(sizeHandle, null);

    srHandle = createHandle("tt");
    srHandle.style.cursor = "e-resize";
    srDrag = setDragResize(srHandle, "horizontal");

    sdHandle = createHandle("tt");
    sdHandle.style.cursor = "s-resize";
    sdDrag = setDragResize(sdHandle, "vertical");

    moveHandle = createHandle("dl");
    setDragMove();
    loadFields();
    
    makeSortableFields();
    Sortable.create("fieldsTable",{tag: "div", ghosting:false});
    
    // new Draggable("toolbar");
    fieldSetCount = $("fieldsTable").getElementsByClassName("fieldset").length;
    
    var elts = document.getElementsByClassName("legend2");
    for (var i = 0; i < elts.length; i++) {
        if (elts[i].innerHTML == "") {
            Element.update(elts[i], "+++++");
       }
    }
}

function loadFields() {
    if (typeof _loadFields != "undefined") {
        _loadFields();
    } else {
        var elts = $("hiddenFields").childNodes;
        var len = elts.length;
        for (var i = 0; i < len; i++) {
            var elt = elts[0];
            if (elt.nodeType == 1) {
                elt.className = "fieldset";
            }
            $("fieldsTable").appendChild(elt);
        }
    }
    if (typeof _loadTabs != "undefined") {
        if (tabs == null) {
            tabs = new Ext.TabPanel('tab-panel', {resizeTabs: true, minTabWidth: 20, preferredTabWidth: 150});
            tabs.on('tabchange', hideTabFieldSets);
        }
        _loadTabs();
        tabs.activate(0);
    }
    Ext.get("hiddenFields").remove();
    var ss = getStyleSheet();
    tblSS = ss;
    applyCssRules(ss);
}

function prepPositions() {
    var elts = document.getElementsByClassName("fieldset");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        saveOffsets(elt);
        var flds = Element.getElementsByClassName(elt, "field");
        for (var j = 0; j < flds.length; j++) {
            saveOffsets(flds[j]);
        }
    }
}

function saveOffsets(elt) {
    var pos = Position.positionedOffset(elt);
    var dim = Element.getDimensions(elt);
    elt.setAttribute("_x", pos[0]);
    elt.setAttribute("_y", pos[1]);
    elt.setAttribute("_w", dim.width);
    elt.setAttribute("_h", dim.height);
}

function absolutize(event) {
    if (posMode == "abs") return;
    prepPositions();
    var elts = document.getElementsByClassName("fieldset");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        absolutizeFields(elt);
        pos_absolutize(elt);
    }
    posMode = "abs";
    setSortables();
}

function semiRelativize(event) {
    if (posMode == "srel") return;
    prepPositions();
    var elts = document.getElementsByClassName("fieldset");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        if (posMode == "rel") {
            pos_absolutize(elt);
        } else {
            relativizeFields(elt);
        }
    }
    posMode = "srel";
    setSortables();
}

function relativize(event) {
    if (posMode == "rel") return;
    var elts = document.getElementsByClassName("fieldset");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        relativizeFields(elt);
        Element.setStyle(elt, {position: "relative", left: "", top: ""});
        changeCSSRule("#" + elt.id, {position: "relative", left: "", top: ""});
        resetOriginalMargin(elt);
    }    
    posMode = "rel";
    setSortables();
}

function absolutizeFields(fs) {
    var elts = Element.getElementsByClassName(fs, "field");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        pos_absolutize(elt);
    }    
}

function relativizeFields(fs) {
    var elts = Element.getElementsByClassName(fs, "field");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        Position.relativize(elt);
        resetOriginalMargin(elt);
    }    
}

function changeCSSRule(ruleName, style) {
    var rule;
    for (var i = 0; i < tblSS.cssRules.length; i++) {
        var r = tblSS.cssRules[i];
        if (r.selectorText == ruleName) {
            rule = r;
            break;
        }
    }

    var text = "";
    for (var name in style) {
        var value = style[name];
        if (rule) {
            rule.style[name] = value;
        } else {
            text += name + ":" + value + ";"
        }
    }
    if (!rule) {
        if (tblSS.insertRule) {
            tblSS.insertRule(ruleName + "{" + text + "}", tblSS.cssRules.length);
       } else if (tblSS.addRule) {
            tblSS.addRule(ruleName, text);
       }
    }
}
    

function resetOriginalMargin(elt) {
    var om = elt._originalMargin;
    if (om != null) {
        elt.style.margin = om;
    }
}

function makeSortableFields() {
    var fsNames = [];
    var elts = document.getElementsByClassName("fieldset");
    for (var i = 0; i < elts.length; i++) {
        fsNames.push(elts[i].id);
    }    
    for (var i = 0; i < elts.length; i++) {
        var elt = elts[i];
        Sortable.create(elts[i], {tag: "div", ghosting: false, containment: fsNames, dropOnEmpty: true, 
        onChange: flagSorting});
    }    
}

function flagSorting() {
    sorting = true;
}

function doMerge(event) {
    if (posMode == "abs" || selArray.length > 4 || selArray.length < 2) return;
    var e = event || window.event;
    var val = (98 / selArray.length) - 1;
    multWidth(e, val);
}

function doSplit(event) {
    if (posMode == "abs") return;
    var e = event || window.event;
    multWidth(e, 100);
}

function multWidth(event, val) {
    hideHandles();
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        var w = Element.getStyle(elt, "width");
        if (w == null || elt.parentNode != sel.parentNode) continue;
        var nw = val;
        if (i > 0) {
            if (nw != 100) {
               Element.setStyle(elt, {marginLeft: "5px"});
            } else {
               Element.setStyle(elt, {marginLeft: ""});
            }
        }
        Element.setStyle(elt, {width: nw + "%"});
    }
    Event.stop(event);
}

function changeLegend(event) {
    var elt = Event.element(event);
    /*
    Ext.Msg.show({msg: trNewLegend, width: 300, buttons: Ext.MessageBox.OKCANCEL, value: elt.innerHTML, prompt: true,
        fn: function(btn, text) {
            if (btn == "ok") {
                Element.update(elt, text);
            }
        }
    });
    */
    var leg = prompt(trNewLegend, elt.innerHTML);
    Element.update(elt, leg);
}    

function addFieldSet() {
    var fs = createFieldSet();
    setSortables();
    Element.scrollTo(fs);
}

function createFieldSet(id, leg) {
    var fs = document.createElement("div");
    Element.addClassName(fs, "fieldset")
    fieldSetCount++;
    if (id == null) {
        fs.id = "fg_" + fieldSetCount;
    } else {
        fs.id = id;
    }
    fs.setAttribute("csMod", "this");
    var lab = trNewFieldSet;
    if (leg != null) lab = leg;
    Element.update(fs, "<span class='legend1'><span class='legend2'>" + lab + "</span></span>");
    if (posMode != "rel") {
        Element.setStyle(fs, {position: "absolute"});
    }
    if (posMode != "rel") {
        var y = calcNewFieldSetPosition() + 20;
        Element.setStyle(fs, {left: "0px", top: y + "px"});
    }
    Event.observe(fs, "dblclick", changeLegend);
    $("fieldsTable").appendChild(fs);
    return fs;    
}

function setSortables() {
    Sortable.destroy("fieldsTable");
    var elts = document.getElementsByClassName("fieldset");
    for (var i = elts.length - 1; i >= 0; i--) {
        Sortable.destroy(elts[i]);
    }    
    if (posMode != "abs") {
        makeSortableFields();
    }
    if (posMode == "rel") {
        Sortable.create("fieldsTable",{tag: "div", ghosting:false});
    } 
}

function calcNewFieldSetPosition() {
    var elts = document.getElementsByClassName("fieldset");
    var max = 0;
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        var pos = Position.cumulativeOffset(elt);
        var h = Element.getHeight(elt);
        var bot = pos[1] + h;
        if (max < bot) {
            max = bot;
        }
    }    
    return max;
}

function deleteFieldSet() {
    if (sel == null || !sel.hasClassName("fieldset")) return;
    var elts = sel.getElementsByClassName("field");
    if (elts.length > 0) {
        alert(trFieldSetNotEmpty);
    } else {
        Element.remove(sel);
        sel = null;
        setSortables();
    }
}

function leftAlign() {
    var min = 999999;
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        if (Element.getStyle(elt, "position") != "absolute") continue;
        var pos = Position.cumulativeOffset(elt);
        if (pos[0] < min) {
            min = pos[0];
        }
    }
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        if (Element.getStyle(elt, "position") != "absolute") continue;
        Element.setStyle(elt, {left: min + "px"});
    }
}

function rightAlign() {
    var max = 0;
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        if (Element.getStyle(elt, "position") != "absolute") continue;
        var pos = Position.cumulativeOffset(elt);
        var x = pos[0] + Element.getWidth(elt);
        if (x > max) {
            max = x;
        }
    }
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        if (Element.getStyle(elt, "position") != "absolute") continue;
        Element.setStyle(elt, {left: (max - Element.getWidth(elt))  + "px"});
    }
}

function pos_absolutize(element) {
    var dif = 0;
    if (_moz) dif = 6;
    if (_ie) dif = 2;
    element = $(element);
    if (element.style.position == 'absolute') return;
    Position.prepare();

    var offsets = Position.positionedOffset(element);
    var top     = element.getAttribute("_y");
    var left    = element.getAttribute("_x");
    var width   = element.getAttribute("_w");
    var height  = element.getAttribute("_h");

    element._originalLeft   = left - parseFloat(element.style.left  || 0);
    element._originalTop    = top  - parseFloat(element.style.top || 0);
    element._originalWidth  = element.style.width;
    element._originalHeight = element.style.height;
    element._originalMargin = element.style.margin;

    element.style.position = 'absolute';
    element.style.top    = top + 'px';
    element.style.left   = left + 'px';
    element.style.width  = (width - dif) + 'px';
    element.style.height = (height - dif) + 'px';
    element.style.margin = "0px";
}

function save(event) {
    var css = [];
    var sets = document.getElementsByClassName("fieldset");
    for (var i = 0; i < sets.length; i++) {
        var fs = sets[i];
        writeEltStyle(css, fs);
        var fields = fs.getElementsByClassName("field");
        for (var j = 0; j < fields.length; j++) {
            var field = fields[j];
            writeEltStyle(css, field);
            var vals = field.getElementsByClassName("value");
            for (var k = 0; k < vals.length; k++) {
                var val = vals[k];
                for (var l = 0; l < val.childNodes.length; l++) {
                    var elt = val.childNodes[l];
                    if (elt.nodeType != 1) continue;
                    writeEltStyle(css, elt);
                }
            }
        }
    }
    var cnt = css.join("\n");
    var filePath = "/formManager/" + dbName + "_" + tableName + "_";
    if (mode == "") mode = "insert";
    saveFile("css" +  filePath + mode + ".css", cnt);
    var str = makeScript();
    if (str != "") {
       saveFile("scripts" + filePath + mode + ".js", str);
    }
    Ext.MessageBox.alert("Status", trFilesSaved);
}

function writeEltStyle(css, elt) {
    var str = "";
    var pos = elt.style.position;
    var l = elt.style.left;
    var t = elt.style.top;
    var w = elt.style.width;
    var h = elt.style.height;
    
    if (posMode == "abs" || (posMode == "srel" && Element.hasClassName(elt, "fieldset"))) {
        str += "position:absolute;";
        if (l != null && l != "") {
            str += "left:" + l + ";";
        }
        if (t != null && t != "") {
            str += "top:" + t + ";";
        }
    }
    if (w != null && w != "") {
        str += "width:" + w + ";";
    }
    if (h != null && h != "") {
        str += "height:" + h + ";";
    }
    if (elt.style.border != "") {
        str += "border:" + elt.style.border + ";";
    }
    if (elt.style.background != "") {
        str += "background:" + elt.style.background + ";";
    }
    
    if (str != "") {
        css.push("#" + elt.id + "{" + str + "}");
    }
}

function makeScript() {
    var sc = [];
    sc.push("function _loadFields() {");
    sc.push("  if (posMode != null) posMode = '" + posMode + "';");
    sc.push("  var fs;");
    var sets = document.getElementsByClassName("fieldset");
    for (var i = 0; i < sets.length; i++) {
        var fs = sets[i];
        var elt = fs.getElementsByClassName("legend2")[0];
        sc.push("  fs = createFieldSet('" + fs.id + "', '" + elt.innerHTML + "');");
        var fields = fs.getElementsByClassName("field");
        for (var j = 0; j < fields.length; j++) {
            var field = fields[j];
            sc.push("  fs.appendChild(document.getElementById('" + field.id + "'));")
        }
    }
    sc.push("}");

    if (tabs != null) {
        sc.push("function _loadTabs() {");
        for (var i = 0; i < tabs.getCount(); i++) {
            var tab = tabs.getTab(i);
            var hid = tab.inner.dom.getAttribute("_hid");
            sc.push("  _addTab('" + tab.id + "', '" + tab.getText() + "', '" + hid + "');");
        }
        sc.push("}");
    }
    var str = sc.join("\n");
    return str;
}

function saveFile(path, str) {
    new Ajax.Request("Exec?DataFlow=apps/ihm/flows/SaveFile.dfl", {
        method: "post", 
        postBody: "Path=" + path + "&Content=" + escape(str),
        encoding: "iso-8859-1",
        onSuccess: function(resp) {
          if (resp.responseText.indexOf("<ERROR>") > -1) {
            alert(getErrorMsg(resp.responseText));
          }
        }, 
        onFailure: function(resp) {
          alert("Error : " + resp.responseText);
        } 
    });
}

function getErrorMsg(xml) {
  var str = xml;
  var p1 = xml.indexOf("<![CDATA[");
  var p2 = xml.indexOf("]]>");
  if (p1 > -1 && p2 > p1) {
    str = xml.substring(p1 + 9, p2);
  }
  return str;
}

function addTab() {
    if (tabs == null) {
        tabs = new Ext.TabPanel("tab-panel", {resizeTabs: true, minTabWidth: 20, preferredTabWidth: 150});
        tabs.on("tabchange", hideTabFieldSets);
        var tab = tabs.addTab("main-tab", "**");
        tab.setContent = $("fieldsTable");
        tabs.activate(0);
    } else {
        _addTab(Ext.id(), "New Tab", "");
    }
}

function _addTab(id, text, hid) {
    var tab = tabs.addTab(id, text, "", true);
    tab.inner.on("dblclick", changeTabLabel);
    tab.inner.dom.setAttribute("_hid", hid);
}

function changeTabLabel(event) {
    var elt = Event.element(event);
    var tab = tabs.getActiveTab();
    var lab = prompt(trNewLabel, tab.getText());
    tab.setText(lab);
}    

function hideFieldSet() {
    var tabElt = tabs.getActiveTab().inner.dom;
    var hid = tabElt.getAttribute("_hid");
    if (hid == null || hid == "") hid = ",";
    for (var i = 0; i < selArray.length; i++) {
        var fs = selArray[i];
        if (!fs.hasClassName("fieldset")) continue;
        Element.hide(fs);
        hid += fs.id + ",";
    }
    tabElt.setAttribute("_hid", hid);
}

function hideTabFieldSets() {
    hideHandles();
    var tabElt = tabs.getActiveTab().inner.dom;
    var hid = tabElt.getAttribute("_hid");
    if (hid == null || hid == "") hid = ",";
    var elts = document.getElementsByClassName("fieldset");
    for (var i = 0; i < elts.length; i++) {
        var fs = elts[i];
        if (hid.indexOf("," + fs.id + ",") == -1) {
           Element.show(fs);
        } else {
           Element.hide(fs) ;
        }
    }
}

function showAll() {
    var elts = document.getElementsByClassName("fieldset");
    for (var i = 0; i < elts.length; i++) {
        var fs = elts[i];
        Element.show(fs);
    }
    tabs.getActiveTab().inner.dom.setAttribute("_hid", "");
}

function getStyleSheet() {
    var ss;
    var sheets = document.styleSheets;
    for (var i = 0; i < sheets.length; i++) {
        var sheet = sheets[i];
        var href = sheet.href;
        if (href.indexOf("css/formManager/") > -1) {
            ss = sheet;
            break;
        }
    }
    if (ss == null) {
        var styleElement = document.createElement('style');
        styleElement.type = 'text/css';
        document.getElementsByTagName('head')[0].appendChild(styleElement);
        ss = styleElement.sheet;
    }
    return ss;
}

function applyCssRules(ss) {
    var rules = ss.cssRules || ss.rules;
    for (var i = 0; i < rules.length; i++) {
        var rule = rules[i];
        var id = rule.selectorText.substr(1);
        var elt = $(id);
        applyOneRule(elt, rule.style, "left");
        applyOneRule(elt, rule.style, "top");
        applyOneRule(elt, rule.style, "width");
        applyOneRule(elt, rule.style, "height");
        applyOneRule(elt, rule.style, "border");
        applyOneRule(elt, rule.style, "background");
    }
}

function applyOneRule(elt, style, prop) {
    var value = style[prop];
    if (value != null && value != "") {
        elt.style[prop] = value;
    }
}

function generateColors() {
    var col = [];
    //var arr = ["00", "11", "22", "33", "44", "55", "66", "77", "88", "99", "AA", "BB", "CC", "DD", "EE", "FF"];
    var arr = ["00", "33", "66", "99", "CC", "FF"];
    col.push("<table border='0' style='border-collapse: collapse;'><tr height='4'>");
    var ctr = 0;
    for (var i = 0; i < 6; i++) {
        for (var j = 0; j < 6; j++) {
            for (var k = 0; k < 6; k++) {
                ctr++;
                col.push("<td bgcolor='#" + arr[i] + arr[j] + arr[k] + "'>&nbsp;</td>");
                if (ctr >= 16) {
                    col.push("</tr><tr>");
                    ctr = 0;
                }
           }
        }
    }
    col.push("</tr>");
    col.push("</table>");
    var elt = document.createElement("div");
    elt.id = "color-table";
    Element.setStyle(elt, {position: "absolute", left: "0", top: "0", zIndex: "50"});
    Element.update(elt, col.join(""));
    document.body.appendChild(elt);
    return elt;
}

function showStyleDialog() {
    if (styleDlg == null) {
        styleDlg = new Ext.BasicDialog("style-dlg", {
            height: 350,
            width: 550,
            minHeight: 100,
            minWidth: 150,
            modal: true,
            shadow: true,
            autoTabs: true
        });
        styleDlg.addKeyListener(27, styleDlg.hide, styleDlg); 
        styleDlg.addButton('OK', applyStyles, styleDlg);
        styleDlg.addButton('Reset', resetStyle, styleDlg);
        styleDlg.addButton('Cancel', styleDlg.hide, styleDlg);
        
        var tp = styleDlg.getTabs();
        var borderTab = tp.getTab(0);
        var borderUpdater = borderTab.getUpdateManager();
        borderUpdater.setDefaultUrl("ShowPage?Template=apps/ihm/templates/border.htm&type=border");
        borderUpdater.refresh();
        
        var bgTab = tp.getTab(1);
        var bgUpdater = bgTab.getUpdateManager();
        bgUpdater.setDefaultUrl("ShowDir?Template=apps/ihm/templates/bg.htm&path=images/formsBg&type=bg");
        bgUpdater.refresh();
    }
    styleDlg.show();    
}

function resetStyle() {
    if (styleDlg.getTabs().getActiveTab() == styleDlg.getTabs().getTab(0)) {
        $("border-design-form").reset();
        $("bd-rect").style.border = "";
    } else {
        $("bg-design-form").reset();
        $("bg-rect").style.background = "";
    }
}

function applyStyles() {
    bdPreviewStyle();
    bdApplyBorderStyle();
    bdApplyBGStyle();
    styleDlg.hide();
}

///////////////////////////////////////////////////
// border style dialog handling
///////////////////////////////////////////////////

function bdInitArrows() {
    if (bdArrows.length == 0) {
        bdArrows = [$("bd-up"), $("bd-right"), $("bd-down"), $("bd-left")];
    }
}

function bdRectHandle(event) {
    bdInitArrows();
    var elt = Event.element(event);
    if (elt.tagName == "IMG") {
        if (elt._sel) {
            bdSelectBorder(elt, 0.4);
        } else {
            bdSelectBorder(elt, 1);
        }
        if (elt.id == "bd-all") {
            if (elt._sel) {
                for (var i = 0; i < 4; i++) {
                    bdSelectBorder(bdArrows[i], 1);
                }
            } else {
                for (var i = 0; i < 4; i++) {
                    bdSelectBorder(bdArrows[i], 0.4);
                }
            }
        }
   }
   bdPreviewStyle();
}

function bdSelectBorder(elt, op) {
    Element.setOpacity(elt, op);
    if (op == 1) {
        elt._sel = true;
    } else {
        elt._sel = false;
    }
}

function bdPreviewStyle() {
    bdInitArrows();
    var ctr = 0;
    for (var i = 0; i < 4; i++) {
        if (bdArrows[i]._sel) ctr++;
    }
    var style = $F("bd-size") + " " + $F("bd-line") + " " + $("color-preview-border").style.backgroundColor;
    if (ctr == 4) {
        Element.setStyle("bd-rect", {border: style});
    } else {
        if ($("bd-up")._sel) Element.setStyle("bd-rect", {borderTop: style});
        if ($("bd-right")._sel) Element.setStyle("bd-rect", {borderRight: style});
        if ($("bd-down")._sel) Element.setStyle("bd-rect", {borderBottom: style});
        if ($("bd-left")._sel) Element.setStyle("bd-rect", {borderLeft: style});
    }
}

function colorSelect(event) {
    var elt = Event.element(event);
    if (elt.tagName == "TD") {
        var type = elt.parentNode.parentNode.parentNode.getAttribute("csType");
        if (type == null) type = "";
        Element.setStyle($("color-preview-" + type), {backgroundColor: elt.getAttribute("bgColor")});
    }
    if (type == "border") {
        bdPreviewStyle();
    } else {
        $("bg-rect").style.backgroundColor = elt.getAttribute("bgColor");
    }
}

function bdApplyBorderStyle() {
    bdPreviewStyle();
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        elt.style.border = $("bd-rect").style.border;
    }
}


///////////////////////////////////////////////////
// background style dialog handling
///////////////////////////////////////////////////

function bgFileListMouseOver(event) {
    var elt = Event.element(event);
    if (elt.tagName == "IMG") {
        Element.addClassName(elt, "bgMO");
    }
}

function bgFileListMouseOut(event) {
    var elt = Event.element(event);
    if (elt.tagName == "IMG") {
        Element.removeClassName(elt, "bgMO");
    }
}

function bgImageSelect(event) {
    var elt = Event.element(event);
    if (elt.tagName == "IMG") {
        var len = (window.location.protocol + "//" + window.location.host).length;
        var url = "";
        if (elt.src.length > len) {
            url = elt.src.substr(len);
        } else {
            url = elt.src;
        }
        $("bg-rect").style.backgroundImage = "url('" + url + "')";
    }
}

function bgUseSelectedFile() {
    var app = window.location.pathname.replace(/GetForm/g, "");
    var imgUrl = app + $F("bg-filePath").replace(/\\/g, "/");
    $("bg-rect").style.backgroundImage = "url('" + imgUrl + "')";
}

function bgSetImagePosition() {
    $("bg-rect").style.backgroundPosition = $F("bg-position-y") + " " + $F("bg-position-x");
}

function bdApplyBGStyle() {
    for (var i = 0; i < selArray.length; i++) {
        var elt = selArray[i];
        elt.style.background = $("bg-rect").style.background;
    }
}


function showDir(textBoxId) {
  var url = 'ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&AccessMode=open&NextAction=window.opener.bgUseSelectedFile()&OpenerField=' + textBoxId;
  window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
}
