var posMode = "rel";
var sorting = false;
var tabCount = 0;
var tabs;
var designMode = true;

_ie = (/MSIE/.test(navigator.userAgent) && !window.opera);
_moz = /Gecko/.test(navigator.userAgent);


function manageForm() {
    loadFields();
}

function loadFields() {
    var sets = [];
    if (typeof _loadFields != "undefined") {
        _loadFields();
    } else {
        var elts = Ext.get("hiddenFields").dom.getElementsByTagName("fieldset");
        var len = elts.length;
        for (var i = 0; i < len; i++) {
            var elt = elts[0];
            Ext.get("fieldsTable").dom.appendChild(elt);
            sets.push(elt);
        }
    }
    Ext.get("hiddenFields").remove();
    if (typeof _loadTabs != "undefined") {
        if (tabs == null) {
            tabs = new Ext.TabPanel('tab-panel', {resizeTabs: true, minTabWidth: 20, preferredTabWidth: 150});
            tabs.on('tabchange', hideTabFieldSets);
        }
        _loadTabs();
        tabs.activate(0);
    } else {
        if (sets.length <= 1) {
            var elt = document.getElementById("fieldsTable");
            elt.style.top = "0px";
            elt.style.height = "100%";
        } else {
            tabs = new Ext.TabPanel('tab-panel', {resizeTabs: true, minTabWidth: 20, preferredTabWidth: 150});
            tabs.on('tabchange', hideTabFieldSets);
            _addTab('main-tab', '**', 'null');
            for (var i = 0; i < sets.length; i++) {
                var fs = sets[i];
                var leg = fs.getElementsByTagName("legend")[0].innerHTML;
                if (leg == "") {
                    leg = "...";
                }
                _addNonDesignedTab(Ext.id(), leg, "," + fs.id + ",");
            }
            tabs.activate(0);
        }
    }
}

function prepPositions() {
    var elts = document.getElementsByTagName("fieldset");
    for (var i = elts.length - 1; i >= 0; i--) {
        var elt = elts[i];
        saveOffsets(elt);
        var flds = elt.select(".field");
        for (var j = 0; j < flds.length; j++) {
            saveOffsets(flds[j]);
        }
    }
}

function createFieldSet(id, leg) {
    var fs = document.createElement("fieldset");
    fs.id = id;
    fs.innerHTML = "<legend>" + leg + "</legend>";
    if (posMode != "rel") {
        fs.style.position = "absolute";
    }
    Ext.get("fieldsTable").appendChild(fs);
    return fs;    
}

function _addTab(id, text, hid) {
    var tab = tabs.addTab(id, text);
    tab.inner.dom.setAttribute("_hid", hid);
}

function _addNonDesignedTab(id, text, vis) {
    var tab = tabs.addTab(id, text);
    tab.inner.dom.setAttribute("_vis", vis);
}

function hideTabFieldSets() {
    var tabElt = tabs.getActiveTab().inner.dom;
    var hid = tabElt.getAttribute("_hid");
    var vis = tabElt.getAttribute("_vis");
    var elts = document.getElementsByTagName("fieldset");
    for (var i = 0; i < elts.length; i++) {
        var fs = elts[i];
        if ((hid != null && hid.indexOf("," + fs.id + ",") == -1) || (vis != null && vis.indexOf("," + fs.id + ",") > -1)) {
           fs.style.display = "";
        } else {
           fs.style.display = "none";
        }
    }
}

function showAll() {
    var elts = document.getElementsByTagName("fieldset");
    for (var i = 0; i < elts.length; i++) {
        var fs = elts[i];
        Element.show(fs);
    }
    tabs.getActiveTab().inner.dom.setAttribute("_hid", "");
}
