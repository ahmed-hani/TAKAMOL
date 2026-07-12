var tabs;
var tables = [];
var tableNames = [];

function initDecTable() {
    //var toolBar = new Ext.Toolbar('toolbar');
    //toolBar.addButton({icon: "images/rules/add.gif", text: "Add"});
    tabs = new Ext.TabPanel("tab-panel", {resizeTabs: true, minTabWidth: 20, preferredTabWidth: 150});
    loadRules();
    if (tabs.getCount() == 0) {
        addTab();
    }
    tabs.activate(0);
}

function addTab() {
    if (tabs.getCount() == 0) {
        var tab = tabs.addTab("main-tab", "Table 1");
        _setTabContent(tab);
        tabs.activate(0);
    } else {
        var tabId = Ext.id();
        _addTab(tabId, "Table " + (tabs.getCount() + 1));
        tabs.activate(tabId);
    }
}

function _addTab(id, text, tableStr, tableId) {
    var tab = tabs.addTab(id, text, "", true);
    tab.inner.on("dblclick", changeTabLabel);
    if (tableStr == null) {
        _setTabContent(tab);
    } else {
        tab.inner.dom._tableId = tableId;
        tab.setContent(tableStr);
        tableNames.push(tableId);
    }
}

function _setTabContent(tab) {
    var id = "tab-" + tabs.getCount();
    tab.inner.dom._tableId = id;
    tab.setContent(getEmptyTable(id));
    var cells = $(id).tHead.rows[0].cells;
    cells[0].setAttribute("csType", "pr-e");
    cells[1].setAttribute("csType", "conc");
    var et = new es.EditTable(id, {parent: $("div-" + id), hideButtons: true});
    tables[id] = et;
}

function changeTabLabel(event) {
    var elt = Event.element(event);
    var tab = tabs.getActiveTab();
    var lab = prompt(trNewLabel, tab.getText());
    tab.setText(lab);
}    

function getEmptyTable(id) {
    var tab = _getTableString(["prerequisit", "conclusion"], id, true);
    return tab;
}

function getTable(names, atts) {
  var id = names.join("-");
  var tab = $(id);
  if (tab == null) {
    var div = document.createElement("div");
    var str = _getTableString(names, id, false, atts);
    //Element.update(div, str);
    //$("tables").appendChild(div);
    _addTab(Ext.id(), "Table " + (tabs.getCount() + 1), str, id);
    tab = $(id);
  }
  return tab;
}

function _getTableString(names, id, withEmptyRow, atts) {
    var str = '<div id="div-' + id + '" class="cnt"><table id="' + id + '" border="1"><thead><tr>';
    for (var i = 0; i < names.length; i++) {
      var attStr = "";
      if (atts != null) {
        attStr += ' csPred="' + atts[i].pred + '" csType="' + atts[i].type + '" csPredName="' + atts[i].predName + '"';
      }
      str += '<th csSlot="' + names[i] + '"' + attStr + '>' + names[i] + '</th>';
    }
    str += '</tr></thead><tbody>';
    if (withEmptyRow) {
      str += '<tr>';
      for (var i = 0; i < names.length; i++) {
        str += '<td>&nbsp;</td>';
      }
      str += '</tr>';
    }
    str += '</tbody></table></div>';
    return str;
}

function loadRules() {
  var rows = $("hid-rules").getElementsByTagName("tr");
  var len = rows.length;
  for (var i = 0; i < len; i++) {
    var cols = rows[0].getElementsByTagName("td");
    var names = [];
    var atts = [];
    for (var j = 0; j < cols.length; j++) {
      var col = cols[j];
      names.push(col.getAttribute("csSlot"));
      atts.push({pred: col.getAttribute("csKey"), type: col.getAttribute("csType"), predName: col.getAttribute("csPR")});
      col.removeAttribute("csPR");
      col.removeAttribute("csKey");
      col.removeAttribute("csType");
      col.removeAttribute("csSlot");
    }
    var id = names.join("-");
    var tab = getTable(names, atts);
    var row = rows[0];
    tab.tBodies[0].appendChild(rows[0]);
  }
  
  for (var i = 0; i < tableNames.length; i++) {
    var id = tableNames[i];
    var et = new es.EditTable(id, {parent: $("div-" + id), hideButtons: true});
    tables[id] = et;
	_setPredHeader(et.table);
	et.positionElement(et.curRow, et.curCol);
  }
}

function _getActiveET() {
    var tab = tabs.getActiveTab();
    var id = tab.inner.dom._tableId;
    var et = tables[id];
    return et;
}

function _findColByType(type) {
    var cells = _getActiveET().thead.rows[0].cells;
    var col = -1;
    for (var i = 0; i < cells.length; i++) {
        if (cells[i].getAttribute("csType") == type) {
            col = i;
            break;
        }
    }
    return col;
}

function _findConclusionCol() {
    return _findColByType("conc");
}

function _addRulePart(type) {
    var ind = $("predCombo").selectedIndex;
    var opt = $("predCombo").options[ind];
    var prKey = opt.getAttribute("csKey");
    var prName = opt.value;
    var slots = opt.getAttribute("csSlots").split(",");
    var et = _getActiveET();
    var atts = [];
    atts[0] = {name: "csType", value: type};
    atts[1] = {name: "csPred", value: prKey};
    atts[2] = {name: "csPredName", value: prName};
    for (var i = 0; i < slots.length; i++) {
        if (slots[i] != "") {
            atts[3] = {name: "csSlot", value: slots[i]};
            et.addColumn(slots[i], atts);
            et.curCol++;
        }
    }
}

function _setPredHeader(table) {
    var thead = table.tHead;
    if (thead.rows.length == 2) {
        thead.deleteRow(0);
    }
    var row = thead.rows[0];
    var hdr = thead.insertRow(0);
    var ctr = 0;
    var refName = "";
    var predCol;
    for (var i = 0; i < row.cells.length; i++) {
        var cell = row.cells[i];
        var predName = cell.getAttribute("csPredName");
        if (predName == null) predName = "--";
        if (predName != refName) {
            if (refName != "" && ctr > 0) {
                predCol.colSpan = ctr;
            }
            if (predName != refName) {
                refName = predName;
                predCol = hdr.insertCell(-1);
                Element.update(predCol, refName);
				predCol.colSpan = 1;
                ctr = 0;
            }
        }
        ctr++;
		predCol.colSpan = ctr;
    }
    if (refName != "" && i == row.cells.length - 1) {
        predCol.colSpan = ctr;
    }
}

function addPrerequisit() {
	if (!_checkPredAbsent()) return;
    var et = _getActiveET();
    if (et.thead.rows.length > 1) {
        et.thead.deleteRow(0);
    }
    var col = _findConclusionCol();
    if (et.curCol >= col) {
        et.curCol = col - 1;
    }
    _addRulePart("pr");
    col = _findColByType("pr-e");
    if (col != -1) {
        et.deleteColumn(col);
    }
    _setPredHeader(et.table);
    et.positionElement(et.curRow, et.curCol);
}

function deletePrerequisit() {
	var et = _getActiveET();
	var hdrRow = et.thead.rows[et.thead.rows.length - 1];
	var hdrCol = hdrRow.cells[et.curCol];
	if (hdrCol.getAttribute("csType") == "pr") {
		var predName = hdrCol.getAttribute("csPredName");
	    if (et.thead.rows.length > 1) {
	        et.thead.deleteRow(0);
	    }
		var len = hdrRow.cells.length;
		for (var i = len - 1; i >= 0; i--) {
			if (hdrRow.cells[i].getAttribute("csPredName") == predName) {
				et.deleteColumn(i);
			}
		}
	    _setPredHeader(et.table);
	    et.positionElement(et.curRow, et.curCol);
	}
}

function _checkPredAbsent() {
	var ret = true;
    var ind = $("predCombo").selectedIndex;
    var opt = $("predCombo").options[ind];
    var prKey = opt.getAttribute("csKey");

	var et = _getActiveET();
    var cells = et.thead.rows[0].cells;
    for (var i = cells.length - 1; i > 0; i--)     {
        if (cells[i].getAttribute("csPred") == prKey) {
            ret = false;
			break;
        }
    }
	return ret;
}

function setConclusion() {
    var et = _getActiveET();
	if (_checkPredAbsent()) {
	    if (et.thead.rows.length > 1) {
	        et.thead.deleteRow(0);
	    }
	    var cells = _getActiveET().thead.rows[0].cells;
	    for (var i = cells.length - 1; i > 0; i--)     {
	        if (cells[i].getAttribute("csType") == "conc") {
	            et.deleteColumn(i);
	        }
	    }
	    _addRulePart("conc");
	}
    _setPredHeader(et.table);
    et.positionElement(et.curRow, et.curCol);
}

function save() {
    var vals = [];
    vals.push('<?xml version="1.0" encoding="UTF-8"?>');
    vals.push("<tables>");
    
    
    for (var i = 0; i < tabs.getCount(); i++) {
        var tab = tabs.getTab(i);
        var id = tab.inner.dom._tableId;
        var et = tables[id];
        vals.push(et.getXmlData());
    }
    vals.push("</tables>");
    var str = vals.join("\n");
    saveFile($F("kbPath") + ".xml", str);
}

function saveFile(path, str) {
    new Ajax.Request("SaveXml.dfl", {
        method: "post", 
        postBody: "Path=" + path + "&XmlString=" + escape(str),
        onSuccess: function(resp) {
          if (resp.responseText.indexOf("<ERROR>") > -1) {
            alert(getErrorMsg(resp.responseText));
          } else {
              Ext.MessageBox.alert("Status", trFilesSaved);
              createRules(str);
          }
        }, 
        onFailure: function(resp) {
          alert("Error : " + resp.responseText);
        } 
    });
}

function createRules(xml) {
    new Ajax.Request("Exec", {
        method: "post", 
        postBody: "DataFlow=apps/rules/flows/decTableUpdate.dfl&KBName=" + $F("kbName") + "&Tables=" + escape(xml),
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

function moveDown() {
    var et = _getActiveET();
    et.moveDown();
}

function moveUp() {
    var et = _getActiveET();
    et.moveUp();
}

function insertRow() {
    var et = _getActiveET();
    et.addRow("after");
}

function deleteRow() {
    var et = _getActiveET();
    et.deleteRow();
}

function duplicate() {
    var et = _getActiveET();
    et.duplicateRow();
}

function makeConstant() {
    var et = _getActiveET();
	var elts = et.multiSel;
	for (var i = 0; i < elts.length; i++) {
		var elt = elts[i];
		elt.setAttribute("csConst", "true");
		Element.removeClassName(elt, "const-false");
		Element.addClassName(elt, "const-true");
	}
}

function makeVariable() {
    var et = _getActiveET();
	var elts = et.multiSel;
	for (var i = 0; i < elts.length; i++) {
		var elt = elts[i];
		elt.setAttribute("csConst", "false");
		Element.removeClassName(elt, "const-true");
		Element.addClassName(elt, "const-false");
	}
}

/////////////////////////////////////////////////////
// End of file //////////////////////////////////////
/////////////////////////////////////////////////////
