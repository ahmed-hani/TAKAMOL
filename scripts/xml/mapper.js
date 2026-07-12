var curPath = "";
var curNodeName = "";
var curAtt = false;
var curElt;
var doc;

document.onclick = doClick;
document.onmousemove = doMouseMove;
document.onmouseup = doMouseUp;
document.onmouseover = doMouseOver;
document.onmouseout = doMouseOut;

function findFoldSpan(elt) {
    var e = elt;
    for (var i = 0; i < 10; i++) {
        if (e.className == "fold") break;
        e = e.nextSibling;
    }
    return e;
}

function buildPath(elt) {
    var e = elt;
    var path = "";
    var v = "";
    while (true) {
        if (e.id == "root") break;
        if (Element.hasClassName(e, "v")) {
            v = e.innerHTML;
        } else if (Element.hasClassName(e, "tx")) {
            var value = e.innerHTML;
            e = e.parentNode;
            var att = e.getAttribute("csAttName");
            path = "[@" + att + "='" + value + "']";
        } else {
            var att = e.getAttribute("csNodeName");
            if (att != null) {
                path = "/" + att + path;
            } else {
                att = e.getAttribute("csAttName");
                if (att != null) {
                    path = "[@" + att + "]" + path;
                }
            }
        }
        e = e.parentNode;
    }
    if (v != "") {
        var p = path.lastIndexOf("/");
        if (p > -1) {
            path = path.substr(0, p) + "[" + path.substr(p + 1) + ' = "' + v + '"]';
        } else {
            path = '[' + path + ' = "' + v + '"]';
        }
    }
    return path;
}

function doClick(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    if (elt.tagName == "A") {
        var fold = findFoldSpan(elt);
        var val = elt.innerHTML;
        if (val == "-") {
            elt.update("+");
            fold.hide();
        } else {
            elt.update("-");
            fold.show();
        }
        Event.stop(e);
    }
}

function addClassName(tag, att, cls, nodeName, withContent) {
    if (!withContent) tag = "span";
    col = $("xmlDiv").getElementsByTagName(tag);
    for (var i = 0; i < col.length; i++) {
        var elt = col[i];
        if (withContent) {
            if (elt.getAttribute(att) == nodeName) {
                Element.addClassName(elt, cls);
            }
        } else {
            if (elt.innerHTML == nodeName) {
                Element.addClassName(elt, cls);
            }
        }
    }
}

function removeClassName(tag, att, cls, nodeName, withContent) {
    if (!withContent) tag = "span";
    col = $("xmlDiv").getElementsByTagName(tag);
    for (var i = 0; i < col.length; i++) {
        var elt = col[i];
        if (withContent) {
            if (elt.getAttribute(att) == nodeName) {
                Element.removeClassName(elt, cls);
            }
        } else {
            if (elt.innerHTML == nodeName) {
                Element.removeClassName(elt, cls);
            }
        }
    }
}

function getNewName(nodeName, nn) {
    var newName = "";
    if (nn == null || nn == "") {
        newName = window.prompt(trNewName, nodeName);
    } else {
        newName = nn;
    }
    return newName;
}

function abbreviate(path) {
    var str = path;
    if (str.length > 50) {
        var p1 = str.indexOf("/");
        var p2 = str.lastIndexOf("/");
        if (p1 != -1 && p2 != -1 && p1 < p2) {
            str = str.substr(0, p1 + 1) + "..." + str.substr(p2);
        }
    }
    return str;
}

function addParamElt(paramType, nodeName, att, param2) {
    var csType = "node";
    if (!$(paramType + "-" + nodeName)) {
        var attChar = "";
        if (att && nodeName.indexOf("/") == -1) {
            attChar = "@";
            csType = "att";
        }
        var nn = attChar + nodeName;
        var abbr = abbreviate(nn);
        var alt = "";
        if (nn != abbr) {
            alt = " title='" + nn + "' ";
        }
        
        var div = document.createElement("div");
        div.setAttribute("id", paramType + "-" + nodeName);
        div.className = paramType + "-elt";
        div.setAttribute("csType", csType);
        div.setAttribute("csNodeName", nn);
        div.setAttribute("csClass", paramType);

        var img = document.createElement("img");
        img.src = "images/xml/" + paramType + ".png";
        img.style.cursor = "default";
        if (alt != "") img.setAttribute("title", alt);
        div.appendChild(img);
        if (paramType == "ren") {
    	   var newName = getNewName(nodeName, param2);
    	   if (newName == null || newName == "") return;
    	   div.setAttribute("csNewName", newName);
    	   new Insertion.Bottom(div, nodeName + "&nbsp;&nbsp;<img src='icons/icon16/orderRight.gif' style='cursor: default' />&nbsp;&nbsp;" + newName);
        } else {
           new Insertion.Bottom(div, abbr); 
        }
        new Insertion.Bottom(div, "&nbsp;&nbsp;<img src='icons/icon16/delete.gif' onclick='deleteParamElt(event)' />");
        $("items").appendChild(div);
    }
    var withContent = false;
    if (paramType == "exc") {
        withContent = true;
    }
    
    var col;
    if (attChar == "@") {
        addClassName("span", "csAttName", paramType, nodeName, withContent);
    } else {
        addClassName("div", "csNodeName", paramType, nodeName, withContent);
    }
}

function deleteParamElt(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    var par = elt.parentNode;
    var csType = par.getAttribute("csType");
    var cls = par.getAttribute("csClass");
    var name = par.id.substr(4);
    par.remove();
    
    var withContent = false;
    if (cls == "exc") {
        withContent = true;
    }

    if (csType == "att") {
        removeClassName("span", "csAttName", cls, name, withContent);
    } else {
        removeClassName("div", "csNodeName", cls, name, withContent);
    }
}

function showItems(type) {
    var elts = $("items").getElementsByTagName("div");
    var len = elts.length;
    for (var i = 0; i < len; i++) {
        var elt = elts[i];
        if (type == "" || type == elt.className.substr(0, 3)) {
            elt.style.display = "";
        } else {
            elt.style.display = "none";
        }
    }
}

function doMouseOver(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    if (Element.hasClassName(elt, "n")) {
        Element.addClassName(elt, "ov");
    } else if (elt.tagName == "INPUT") {
        Element.addClassName(elt, "inp-ov");
    }
}

function doMouseOut(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    if (Element.hasClassName(elt, "n")) {
        Element.removeClassName(elt, "ov");
    } else if (elt.tagName == "INPUT") {
        Element.removeClassName(elt, "inp-ov");
    }
}

function loadTables(fct) {
    var dbName = $F("dbList");
    var url = "TableName=CSTABLES&Where=DBNAME='" + dbName + "'&rs=records&xml=yes&Template=xml/mapper-tables";
    var tmp = new Ajax.Updater("tables", "GetRecords", {method: 'get', parameters: url, onComplete: fct});
}

function loadFields(fct) {
    var dbName = $F("dbList");
    var tbName = $F("tableList");
    var url = "TableName=CSTABLES&Where=DBNAME='" + dbName + "' and TABLENAME='" + tbName + "'&FieldList=all&rs=records&xml=yes&Template=xml/mapper-fields";
    var tmp = new Ajax.Updater("fields", "GetRecords", {method: 'get', parameters: url, onComplete: fct});
}

function loadXmlFile(fct) {
    var path = $F("xmlFile");
    if (path != "") {
        $("items").update("");
        //$("renamed").update("");
        var url = "Template=xml/xmlViewer.xsl&Path=" + path;
        var tmp = new Ajax.Updater("xmlDiv", "FileContent.dfl", {method: 'get', parameters: url, onComplete: fct});
    }
}

function doMouseDown(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    if (Element.hasClassName(elt, "n")) {
        var di = $("dragIcon");
        di.setStyle({left: (Event.pointerX(e) + 2) + "px", top: (Event.pointerY(e) + 2) + "px"});
        di.show();
        curNodeName = elt.innerHTML;
        curAtt = elt.parentNode.getAttribute("csAttName") != null;
        curPath = buildPath(elt);
        curElt = elt;
        Event.stop(e);
    }    
}

function doMouseMove(event) {
    var e = event || window.event;
    if (curPath != "") {
        var di = $("dragIcon");
        di.setStyle({left: (Event.pointerX(e) + 2) + "px", top: (Event.pointerY(e) + 2) + "px"});
        Event.stop(e);
    }
}

function doMouseUp(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    if (curPath != "") {
        if (elt.tagName == "INPUT") {
            if (elt.id != "docTag") {
                var docTag = $F("docTag");
                if (curPath.length > docTag.length && curPath.substr(0, docTag.length) == docTag) {
                    curPath = curPath.substr(docTag.length);
                } else {
                    curPath = "/" + curPath;
                }
                elt.value = curPath;
            } else {
                elt.value = curPath;
                separateDocs();
            }
        } else if (elt.id == "hdr-exc" || elt.parentNode.id == "hdr-exc") {
            // addExcludedElt(curNodeName, curAtt);
            addParamElt("exc", curNodeName, curAtt);
        } else if ((elt.id == "hdr-ren" || elt.parentNode.id == "hdr-ren") && !curAtt) {
            // addRenamedElt(curNodeName);
            addParamElt("ren", curNodeName, null);
        } else if (elt.id == "hdr-cnt" || elt.parentNode.id == "hdr-cnt") {
            // addControlElt(curPath);
            addParamElt("cnt", curPath, curAtt);
        } else if (elt.id == "hdr-log" || elt.parentNode.id == "hdr-log") {
            // addLogElt(curPath);
            addParamElt("log", curPath, curAtt);
        } 
        curPath = "";
        $("dragIcon").hide();
    }
}

function buildXSL() {
    var docTag = $F("docTag");
    var docName = docTag;
    var p = docName.lastIndexOf("/");
    if (p != -1) {
        docName = docName.substr(p + 1);
    }

    // prepare the exclusions
    var exc = "";
    var wo = "";
    var col = $("items").getElementsByClassName("exc-elt");
    if (col.length > 0) {
        wo = " [not (";
        for (var i = 0; i < col.length; i++) {
            if (exc != "") {
                exc += "|";
                wo += " or "
            }
            if (col[i].getAttribute("csType") == "att") {
                exc += "@";
            }
            exc += col[i].id.substr(4);
            wo += "name() = '" + col[i].id.substr(4) + "'";
        }
        wo += ")]"
    }
    
    // prepare the fields    
    var fldNames = "";
    var fields = "";
    col = $("fields").getElementsByTagName("input");
    if (col.length > 0) {
        for (var i = 0; i < col.length; i++) {
            if (col[i].type == "checkbox" || col[i].value == "") continue;
            var name = col[i].value;
            var newName = col[i].id;
            if (name.substr(0, 1) == "/") {
                name = name.substr(1);
            }
            if (fldNames != "") fldNames += "|";
            fldNames += name;
            if ($("wt-" + newName).checked) {
                fields += '  <xsl:template match="' + name + '">\n'
                    +  '    <xsl:element name="' + newName + '"><xsl:apply-templates select="*|@*|text()"/></xsl:element>\n'
                    +  '  </xsl:template>\n\n';
            } else {
                fields += '  <xsl:template match="' + name + '">\n'
                    +  '    <xsl:element name="' + newName + '"><xsl:call-template name="val" /></xsl:element>\n'
                    +  '  </xsl:template>\n\n';
            }
        }
    }
    
    // build the xsl string
    var xsl = '<?xml version="1.0" encoding="UTF-8"?>\n'
            + '<xsl:stylesheet version="2.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">\n'
            + '  <xsl:output method="xml" encoding="' + sdDefEncoding + '" indent="yes"/>\n'
            + '  <xsl:template match="/">\n'
            + '    <xsl:variable name="int">\n'
            + '      <xsl:copy><xsl:apply-templates select="*|@*|text()" mode="phase1" /></xsl:copy>\n'
            + '    </xsl:variable>\n'
            + '    <records>\n'
            + '      <xsl:for-each select="$int//' + docName + '">\n'
            + '        <record><xsl:apply-templates select="' + fldNames + '"/></record>\n'
            + '      </xsl:for-each>\n'
            + '    </records>\n'
            + '  </xsl:template>\n\n'
            + '  <xsl:template match="*|@*|text()" mode="phase1">\n'
            + '    <xsl:copy><xsl:apply-templates select="*|@*|text()" mode="phase1"/></xsl:copy>\n'
            + '  </xsl:template>\n\n';
    
    xsl += '  <xsl:template name="val">\n'
        +  '    <xsl:choose>\n'
        +  '      <xsl:when test="count(*) &gt; 1"><xsl:for-each select="*"><xsl:value-of select="." /></xsl:for-each></xsl:when>\n'
        +  '      <xsl:otherwise><xsl:value-of select="." /></xsl:otherwise>\n'
        +  '    </xsl:choose>\n'
        +  '  </xsl:template>\n\n';

    if (exc != "") {
        xsl += '  <xsl:template match="' + exc + '" mode="phase1"/>\n\n';
    }

    col = $("items").getElementsByClassName("ren-elt");
    if (col.length > 0) {
        for (var i = 0; i < col.length; i++) {
            var name = col[i].id.substr(4);
            var newName = col[i].getAttribute("csNewName");
            //alert(name + " - " + newName);
            xsl += '  <xsl:template match="' + name + '">\n'
                +  '    <xsl:element name="' + newName + '"><xsl:apply-templates select="*|@*|text()"/></xsl:element>\n'
                +  '  </xsl:template>\n\n';
        }
    }

    xsl += fields;
        
    xsl += '</xsl:stylesheet>';
    return xsl;
}

function buildParams() {
    var xml = '<?xml version="1.0" encoding="UTF-8"?>\n'
            + '<params>\n'
            + '  <DBName>' + $F('dbList') + '</DBName>\n'
            + '  <TableName>' + $F('tableList') + '</TableName>\n'
            + '  <XmlFile>' + $F('xmlFile') + '</XmlFile>\n'
            + '  <DocTag>' + $F('docTag') + '</DocTag>\n';

    var col = $("items").getElementsByClassName("exc-elt");
    xml += '  <excluded>\n';
    for (var i = 0; i < col.length; i++) {
        xml += '    <node>' + col[i].getAttribute('csNodeName') + '</node>\n';
    }
    xml += '  </excluded>\n';
            
    col = $("items").getElementsByClassName("ren-elt");
    xml += '  <renamed>\n';
    for (var i = 0; i < col.length; i++) {
        xml += '    <node newName="' + col[i].getAttribute('csNewName') + '">' + col[i].id.substr(4) + '</node>\n';
    }
    xml += '  </renamed>\n';
    
    var col = $("items").getElementsByClassName("cnt-elt");
    xml += '  <control>\n';
    for (var i = 0; i < col.length; i++) {
        xml += '    <node>' + col[i].getAttribute('csNodeName') + '</node>\n';
    }
    xml += '  </control>\n';
            
    var col = $("items").getElementsByClassName("log-elt");
    xml += '  <log>\n';
    for (var i = 0; i < col.length; i++) {
        xml += '    <node>' + col[i].getAttribute('csNodeName') + '</node>\n';
    }
    xml += '  </log>\n';
            
    col = $("fields").getElementsByTagName("input");
    xml += '  <fields>\n';
    for (var i = 0; i < col.length; i++) {
        if (col[i].type == "checkbox" || col[i].value == "") continue;
        xml += '    <field name="' + col[i].id + '" csWT="' + $('wt-' + col[i].id).checked + '">' + col[i].value + '</field>\n';
    }
    xml += '  </fields>\n';
           
    xml += '</params>';
    return xml;
}

function prepSaving() {
    if ($F("par-title") == "") {
        var url = 'ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&AccessMode=save&OpenerField=par-title&NextAction=window.opener.saveMapFile()';
        window.open(url, null, "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
    } else {
        saveMapFile();
    }
}

function saveMapFile() {
    var path = $F("par-title");
    if (path == "") return;
    path = path.replace(/\.xml$/, "");
    
    var xsl = buildXSL();
    saveFile(path + ".xsl", xsl);
    
    var xml = buildParams();
    saveFile(path + ".xml", xml);
    
    alert(trSaveMsg);
}

function saveFile(path, str) {
    new Ajax.Request("SaveXml.dfl", {
        method: "post", 
        postBody: "Path=" + path + "&XmlString=" + escape(str),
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

function loadMapFile() {
    if ($F("par-title") == "") return;
    var url = "Path=" + $F("par-title");
    new Ajax.Request("FileContent.dfl?" + url, {method: 'get', onComplete: initForm});
}

function initForm(ajax) {
    doc = XmlDocument.create();
    doc.loadXML(ajax.responseText);
    var db = doc.getElementsByTagName("DBName")[0];
    $("dbList").value = db.text || db.textContent;
    loadTables(fillTableValue);
    var xf = doc.getElementsByTagName("XmlFile")[0];
    $("xmlFile").value = xf.text || xf.textContent;
    var docTag = doc.getElementsByTagName("DocTag")[0];
    $("docTag").value = docTag.text || docTag.textContent;
    loadXmlFile(fillParamElts);
}

function fillTableValue() {
    var table = doc.getElementsByTagName("TableName")[0];
    $("tableList").value = table.text || table.textContent;
    loadFields(fillFields);
}

function fillFields() {
    var fields = doc.getElementsByTagName("fields")[0].getElementsByTagName("field");
    for (var i = 0; i < fields.length; i++) {
        var field = fields[i];
        var name = field.getAttribute("name");
        var wt = field.getAttribute("csWT");
        var value = field.text || field.textContent;
        $(name).value = value;
        $("wt-" + name).checked = wt == "true";
    }
}

function fillParamElts() {
    var col = doc.getElementsByTagName("excluded");
    if (col != null && col.length > 0) {
        var nodes = col[0].getElementsByTagName("node");
        for (var i = 0; i < nodes.length; i++) {
            var node = nodes[i];
            var nodeName = node.text || node.textContent;
            var att = nodeName.substr(0, 1) == "@";
            if (att) {
                nodeName = nodeName.substr(1);
            }
            // addExcludedElt(nodeName, att);
            addParamElt("exc", nodeName, att);
        }
    }
    
    
    col = doc.getElementsByTagName("renamed");
    if (col != null && col.length > 0) {
        nodes = col[0].getElementsByTagName("node");
        for (var i = 0; i < nodes.length; i++) {
            var node = nodes[i];
            // addRenamedElt(node.text || node.textContent, node.getAttribute("newName"));
            addParamElt("ren", node.text || node.textContent, false, node.getAttribute("newName"));
        }
    }
    
    col = doc.getElementsByTagName("control");
    if (col != null && col.length > 0) {
        nodes = col[0].getElementsByTagName("node");
        for (var i = 0; i < nodes.length; i++) {
            var node = nodes[i];
            // addControlElt(node.text || node.textContent);
            addParamElt("cnt", node.text || node.textContent, false);
        }
    }
    
    col = doc.getElementsByTagName("log");
    if (col != null && col.length > 0) {
        nodes = col[0].getElementsByTagName("node");
        for (var i = 0; i < nodes.length; i++) {
            var node = nodes[i];
            // addLogElt(node.text || node.textContent);
            addParamElt("log", node.text || node.textContent, false);
        }
    }
    
    separateDocs();
}

function separateDocs() {
    var docTag = $F("docTag");
    if (docTag == "") return;
    var p = docTag.lastIndexOf("/");
    var docName = docTag.substr(p + 1);
    var divs = $("xmlDiv").getElementsByTagName("div");
    for (var i = 0; i < divs.length; i++) {
        var div = divs[i];
        if (docName == div.getAttribute("csNodeName")) {
            Element.addClassName(div, "sel-doc");
        } else {
            Element.removeClassName(div, "sel-doc");
        }
    }
}

function testXsl() {
    prepSaving();
    if ($F("par-title") == "" || $F("xmlFile") == "") return;
    var xsl = $F("par-title");
    xsl = xsl.replace(/\.xml$/, "") + ".xsl";
    var ct = "";
    if (!document.all) {
        ct = "&ContentType=xml";
    }
    var url = "FileContent.dfl?Path=" + $F("xmlFile") + ct + "&Template=../" + xsl;
    window.open(url, "_blank");
}

// copied from TTFunctions
function showDir(obj) {
  var vUrl = '';
  var params = '';
  var ctrl = obj.getAttribute('csControl');
  if (ctrl != null && ctrl.length > 0) {
    var p = ctrl.indexOf(':');
    if (p > -1) {
      params = ctrl.substr(p + 1);
    } else {
      params = ctrl;
    }
  }
  obj.setAttribute('csChanged', 'true');
    vUrl = 'ShowPage?Template=FileSel&UseFM=yes&Path=&View=list&AccessMode=open&OpenerField=' + obj.id ;
  if (params.length > 0) {
    vUrl += '&' + params;
  }
  window.open(vUrl,null,"toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=700, height=500, left=100, top= 100");
}

function getPreviousElement(event) {
    var e = event || window.event;
    var elt = Event.element(e);
    elt = elt.previousSibling;
    while (elt != null) {
        if (elt.nodeType == 1) break;
        elt = elt.previousSibling;
    }
    return elt;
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
