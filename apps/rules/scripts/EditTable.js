if (es == null) {
  var es = {};
}
var es_etArray = [];

es.EditTable = function(tableId, options) {
  this.tableId = tableId;
  this.table = $(tableId);
  
  if (this.table.getAttribute("csEditing") == "true") {
    alert("this table is already in edit mode");
    return es_etArray[tableId];
  } else {
    this.table.setAttribute("csEditing", "true");
  }
  if (!document.all && this.table.getAttribute("tabIndex") == null) {
    this.table.setAttribute("tabIndex", "0");
  }
  this.thead = this.table.getElementsByTagName("thead")[0];
  this.tbody = this.table.getElementsByTagName("tbody")[0];

  this.firstRow = options.firstRow || 0;
  this.lastRow  = options.lastRow  || (this.tbody.rows.length - 1);
  this.firstCol = options.firstCol || 0;
  this.lastCol  = options.lastCol  || (this.tbody.rows[0].cells.length - 1);
  this.insertURL = options.insertURL || null;
  this.updateURL = options.updateURL || null;
  this.deleteURL = options.deleteURL || null;
  this.keyAttribute = options.keyAttribute || "csUKValue";
  this.iconPath = options.iconPath || "images/EditTable/";
  this.saveElement = options.saveElement || null;
  this.allowColOper = options.allowColOper || false;
  this.addToTop = options.addToTop || 0;
  this.addToLeft = options.addToLeft || 0;
  this.hideButtons = options.hideButtons || false;
  this.parent = options.parent || null;

  //user events  
  this.onRowChange = options.onRowChange || null;
  this.onAddRow = options.onAddRow || null;
  this.onDuplicateRow = options.onDuplicateRow || null;
  this.onDeleteRow = options.onDeleteRow || null;
  this.onSave = options.onSave || null;
  
  //private fields
  this.curRow = this.firstRow;
  this.curCol = this.firstCol;
  this.nav = true;
  this.curElt = null;
  this.inp = null;
  this.editDiv = null;
  this.imgAddRow = null;
  this.imgDelRow = null;
  this.imgDupRow = null;
  this.imdAddCol = null;
  this.imgDelCol = null;
  this.imgHeader = null;
  this.headerEditing = false;
  this.xmlLoading = false;
  this.par = null;
  this.mouseDown = false;
  this.multiSel = [];
  this.leftDiv = null;
  if (this.parent == null) {
    this.par = document.body;
  } else {
    this.par = $(this.parent);
  }
  this.inp = null;
  this.defInp = null;
  this.comps = [];
    
  this.positionElement = function (row, col) {
  	if (row == -1) row = 0;
	if (col == -1) col = 0;
    var td = this._getCell(row, col);
    this.curElt = td;
    Element.hide(this.inp.inp);
    this.inp = this.defInp;
    if (this.comps[col] != null) {
      this.inp = this.comps[col];
    }
    this.inp.alignOnElement(td);
    var val = td.innerHTML.unescapeHTML();
    if (td.getAttribute("csVal") != null) {
      val = td.getAttribute("csVal");
    }
    this.inp.setValue(val);
    Element.show(this.inp.inp);
    try {
        Field.activate(this.inp.inp);
    } catch (e) {}
  };

  this.handleMouseDown = function (event) {
    var e = event || window.event;
    if (e.ctrlKey) {
      var elt = Event.findElement(e, "tr");
      Element.addClassName(elt, "selRow");
	} else {
	  while(true) {
	    var elt = this.multiSel.pop();
	    if (elt == undefined) break;
	    Element.removeClassName(elt, "et-multiSel");
	    elt._sel = false;
	  }
	}
	this.mouseDown = true;
	this.handleMouseOver(event);
  };

  this.handleMouseUp = function (event) {
    var e = event || window.event;
    if (e.ctrlKey) {
      var elt = Event.findElement(e, "tr");
      Element.removeClassName(elt, "selRow");
    }
	this.mouseDown = false;
  };

  this.handleMouseOver = function (event) {
    var e = event || window.event;
	var elt = Event.element(event);
    if (this.mouseDown && !elt._sel) {
	  Element.addClassName(elt, "et-multiSel");
	  elt._sel = true;
	  this.multiSel.push(elt);
    }
  };
  
  this.handleSelectStart = function (event) {
  	Event.stop(event);
  };
  
  this.handleKeyDown = function (event) {
    var e = event || window.event;
  
    if (e.keyCode == Event.KEY_HOME || e.keyCode == Event.KEY_END) {
      this.nav = false;
      return;
    }
    
    if (e.keyCode == Event.KEY_RETURN) {
      this.nav = true;
      this._updateCurrentCell();
      Field.activate(this.inp.inp);
      return;
    }
    
    if (e.keyCode == Event.KEY_DOWN || e.keyCode == Event.KEY_UP 
    || e.keyCode == Event.KEY_LEFT && this.nav || e.keyCode == Event.KEY_RIGHT && this.nav
    || e.keyCode == Event.KEY_TAB ||  e.keyCode == Event.KEY_RETURN ||  e.keyCode == Event.KEY_ESC) {
      this.nav = true;
      if (e.keyCode == Event.KEY_ESC) {
        Event.stop(event);
        this.inp.setValue(this._getCell(this.curRow, this.curCol).innerHTML.unescapeHTML());
      } else {
        this._updateCurrentCell();
        if (e.keyCode == Event.KEY_DOWN && this.curRow < this.lastRow) {
          this.fireRowChange(this.curRow, this.curRow + 1);
          this.curRow++;
        } else if (e.keyCode == Event.KEY_UP && this.curRow > this.firstRow) {
          this.fireRowChange(this.curRow, this.curRow - 1);
          this.curRow--;
        } else if ((e.keyCode == Event.KEY_RIGHT || e.keyCode == Event.KEY_TAB && !e.shiftKey) && this.curCol < this.lastCol) {
          this.curCol++;
        } else if ((e.keyCode == Event.KEY_LEFT || e.keyCode == Event.KEY_TAB && e.shiftKey) && this.curCol > this.firstCol) {
          this.curCol--;
        } else if (e.keyCode == Event.KEY_TAB && !e.shiftKey && this.curCol >= this.lastCol) {
          if (this.curRow >= this.lastRow) {
            this.addRow();
          }
          this.fireRowChange(this.curRow, this.curRow + 1);
          this.curRow++;
          this.curCol = this.firstCol;
        } else if (e.keyCode == Event.KEY_TAB && e.shiftKey && this.curCol == this.firstCol && this.curRow > this.firstRow) {
          this.curRow--;
          this.curCol = this.lastCol;
        }
        this.positionElement(this.curRow, this.curCol);
        Event.stop(event);
      }
    }
  };

  this.handleTableClick = function (event) {
    var e = event || window.event;
    if (e.ctrlKey || e.shiftKey || e.altKey) return;
    var td = Event.element(e);
    var c = td.cellIndex;
    var r = td.parentNode.rowIndex - this.thead.rows.length;
    if (c >= this.firstCol && c <= this.lastCol && r >= this.firstRow && r <= this.lastRow) {
      this._updateCurrentCell();
      if (this.curRow != r) {
        this.fireRowChange(this.curRow, r);
      }
      this.curCol = c;
      this.curRow = r;
      this.positionElement(this.curRow, this.curCol);
    }
  };

  this.fireRowChange = function (fromRow, toRow) {
    if (this.updateURL != null) {
      this.updateData(fromRow);
    }
    if (this.onRowChange != null) {
      this.onRowChange(fromRow, toRow);
    }
  };

  this.addRow = function (where) {
    if (this.table.rows.length > 1) {
      var newRow = this.duplicateRow(where);
      var cells = newRow.cells;
      for (var i = this.firstCol; i <= this.lastCol; i++) {
        Element.update(cells[i], "&nbsp;");
        var att = cells[i].getAttribute("csVal");
        if (att != null && att != "") {
          cells[i].setAttribute("csVal", "");
        }
      }
      if (this.onAddRow != null) {
        this.onAddRow(newRow);
      }
    }
  };

  this.duplicateRow = function (where) {
    var row = this.tbody.rows[this.curRow];
    var cellNbr = row.cells.length;
    var pos = this.lastRow + 1;
    if (where != null) {
      if (where == "before") {
        pos = this.curRow;
      } else if (where == "after") {
        pos = this.curRow + 1;
      }
    }
    var newRow = this.tbody.insertRow(pos);
    for (var i = 0; i < cellNbr; i++) {
      newRow.insertCell(-1);
    }
    Element.update(newRow, row.innerHTML);
    this.lastRow++;
    if (this.onDuplicateRow != null) {
      this.onDuplicateRow(newRow);
    }
    return newRow;
  };
  
  this.moveDown = function () {
    if (this.curRow >= this.lastRow) return;
    var html = this.tbody.rows[this.curRow + 1].innerHTML;
    Element.update(this.tbody.rows[this.curRow + 1], this.tbody.rows[this.curRow].innerHTML);
    Element.update(this.tbody.rows[this.curRow], html);
    this.curRow++;
    this.positionElement(this.curRow, this.curCol);
  };

  this.moveUp = function () {
    if (this.curRow <= 0) return;
    var html = this.tbody.rows[this.curRow - 1].innerHTML;
    Element.update(this.tbody.rows[this.curRow - 1], this.tbody.rows[this.curRow].innerHTML);
    Element.update(this.tbody.rows[this.curRow], html);
    this.curRow--;
    this.positionElement(this.curRow, this.curCol);
  };



  this.deleteRow = function () {
    if (this.xmlLoading || confirm("Do you really want delete the current row ?")) {
      var row = this.tbody.rows[this.curRow];
      if (this.onDeleteRow != null) {
        this.onDeleteRow(this.curRow, row);
      }
      var key = row.getAttribute(this.keyAttribute);
      if (key != null && this.deleteURL != null) {
        var t = this;
        var url = this.deleteURL.replace(/#key#/, key);
              
        new Ajax.Request(url, {
          method: "get", 
          onSuccess: function(resp) {
            if (resp.responseText.indexOf("<ERROR>") > -1) {
              alert(resp.responseText.stripTags());
            } else {
              t.tbody.deleteRow(t.curRow);
              t.lastRow--;
              if (t.curRow > t.lastRow) {
                t.curRow--;
              }
              t.positionElement(t.curRow, t.curCol);
            }
          }, 
          onFailure: function(resp) {
            alert("Can't delete this row on the server side");
          } 
        });
      } else {
        if (this.tbody.rows.length <= 1) {
          this.addRow();
        }
        this.tbody.deleteRow(this.curRow);
        this.lastRow--;
        if (this.curRow > this.lastRow) {
          this.curRow--;
        }
        this.positionElement(this.curRow, this.curCol);
      }
    }
  };
  
  this.addColumn = function (header, attributes) {
    var hdr;
    if (this.xmlLoading) {
      hdr = "";
    } else if (header != null) {
        hdr = header;
    } else {
      hdr = prompt("Please enter the new column header", "");
      if (hdr == null || hdr == "") {
        alert("The header is mandatory");
        return;
      }
    }
    
    for (var i = 0; i < this.thead.rows.length; i++) {
      if (document.all) {
        var elt = this.thead.rows[i].cells[0];
        var cell = this.thead.rows[i].insertCell(this.curCol + 1);
        Element.update(cell, hdr);
        if (attributes != null) {
            for (var j = 0; j < attributes.length; j++) {
                var att = attributes[j];
                cell.setAttribute(att.name, att.value);
            }
        }
      } else {
        var cell;
        var str = "";
        if (attributes != null) {
            for (var j = 0; j < attributes.length; j++) {
                var att = attributes[j];
                str += " " + att.name + "='" + att.value + "'";
            }
        }
		if (this.curCol == -1) {
			cell = this.thead.rows[i].cells[0];
			new Insertion.Before(cell, "<th" + str + ">" + hdr + "</th>");
		} else {
			cell = this.thead.rows[i].cells[this.curCol];;
			new Insertion.After(cell, "<th" + str + ">" + hdr + "</th>");
		}
      }
    }
    
    for (var i = 0; i < this.tbody.rows.length; i++) {
      var cell = this.tbody.rows[i].insertCell(this.curCol + 1);
      if (header != null) {
          Element.update(cell, "&nbsp;");
      }
    }
    this.lastCol++;
    this.positionElement(this.curRow, this.curCol);
  }
  
  this.deleteColumn = function (col) {
    if (this.xmlLoading || col != null || confirm("Are you sure you want to delete this column ?")) {
      if (col != null) this.curCol = col;
      for (var i = 0; i < this.table.rows.length; i++) {
        var cell = this.table.rows[i].deleteCell(this.curCol);
      }
      this.lastCol--;
      if (this.curCol > this.lastCol) {
        this.curCol = this.lastCol;
      }
      this.positionElement(this.curRow, this.curCol);
    }
  }
  
  this.changeColHeader = function () {
    var hdr = prompt("Please enter the column header", this.thead.rows[0].cells[this.curCol].innerHTML);
    if (hdr == null || hdr == "") {
      alert("The header is mandatory");
      return;
    }
    Element.update(this.thead.rows[0].cells[this.curCol], hdr);
    this.positionElement(this.curRow, this.curCol);
  }
  
  this.save = function () {
    $(this.saveElement).value = this.getXmlData();
    this.onSave(this);
  }

  this.serializeRow = function (rowNum) {
    var head = this.table.tHead.rows[0];
    var row = this.tbody.rows[rowNum];
    var str = "";
    var keyValue = row.getAttribute(this.keyAttribute);
    if (keyValue != null) {
      str = "#ukvalue#=" + keyValue;
    }
    for (var i = 0; i < row.cells.length; i++) {
      var cell = row.cells[i];
      var hc = head.cells[i];
      var key = hc.getAttribute("csFieldName");
      if (key == null) {
        key = hc.innerHTML.stripTags();
      }
      var val = encodeURIComponent(cell.innerHTML);
      var att = cell.getAttribute("csVal");
      if (att != null) {
        val = att;
      }
      if (str != "") str+= "&";
      str += key + "=" + val;
    }
    return str;
  };

  this.getRowAsXML = function (rowNum, rowEltName) {
    var head = this.table.tHead.rows[0];
    var row = this.tbody.rows[rowNum];
    var arr = new Array();
    var keyValue = row.getAttribute(this.keyAttribute);
    var str = "";
    if (keyValue != null) {
      str = ' ukvalue="' + keyValue + '"';
    }
    arr.push("<" + rowEltName + str + ">");
    for (var i = 0; i < row.cells.length; i++) {
      var cell = row.cells[i];
      var hc = head.cells[i];
      var key = hc.getAttribute("csFieldName");
      if (key == null) {
        key = hc.innerHTML.stripTags();
      }
      var val = encodeURIComponent(cell.innerHTML);
      arr.push("<" + key + ">" + val + "</" + key + ">");
    }
    arr.push("</" + rowEltName + ">");
    return arr.join("");
  }

  this.getTableAsXML = function (tableEltName, rowEltName) {
    var arr = new Array();
    arr.push("<" + tableEltName + ">");
    for (var i = this.firstRow; i <= this.lastRow; i++) {
      arr.push(this.getRowAsXML(i, rowEltName));
    }
    arr.push("</" + tableEltName + ">");
    return arr.join("");
  }

  this.updateData = function (rowNum) {
    var row = this.tbody.rows[rowNum];
    var changed = row.getAttribute("csChanged");
    if (changed == null || changed != "true") return;
    
    var ins = true;
    var url = null;
    if (row.getAttribute(this.keyAttribute) == null) {
      url = this.insertURL;
    } else {
      url = this.updateURL;
      ins = false;
    }
    if (url == null) {
      alert("Please use the updateURL / insertURL options");
      return;
    }
  
    var et = this;
    var keyAttr = this.keyAttribute;
    var pb = this.serializeRow(rowNum);
    new Ajax.Request(url, {
      method: "post", 
      postBody: pb,
      onSuccess: function(resp) {
        var text = resp.responseText.stripTags();
        if (resp.responseText.indexOf("<ERROR>") > -1) {
          alert(text);
        } else {
          if (ins) {
            text = resp.responseText;
            var nk = et._getTagText(text, "NewKey");
            row.setAttribute(keyAttr, nk);
          }
          row.setAttribute("csChanged", "false");
        }
      }, 
      onFailure: function(resp) {
        alert("Error : " + resp.responseText);
      } 
    });
  }
  
  this._serializeAttributes = function (elt) {
      var str = "";
      for (var i = 0; i < elt.attributes.length; i++) {
          var att = elt.attributes[i];
		  if (att.nodeValue != null && typeof(att.nodeValue) == "string" && att.nodeValue != "" && att.nodeName.substr(0, 2) == "cs") {
			  str += ' ' + att.nodeName.toLowerCase() + '="' + att.nodeValue + '"';		  	
		  }
      }
      return str;
  }
  
  this.getXmlData = function () {
    var xml = [];
    xml.push("<xml>");
    
    // get header data
    xml.push("<header><row>");
    var hdrRow = this.thead.rows[this.thead.rows.length - 1];
    var colNbr = hdrRow.cells.length;
    for (var i = 0; i < colNbr; i++) {
      var cell = hdrRow.cells[i];
      xml.push('<col name="' + cell.innerHTML + '"' + this._serializeAttributes(cell) + '/>');
    }
    xml.push("</row></header>");
    
    // get data
    xml.push("<data>");
    for (var i = 0; i < this.tbody.rows.length; i++) {
      var row = this.tbody.rows[i];
      xml.push('<row num="' + i + '">');
      for (var j = 0; j < row.cells.length; j++) {
	  	var cell = row.cells[j];
        xml.push('<col ' + this._serializeAttributes(cell) + '>' + cell.innerHTML.replace(/^(&nbsp;)+/, '').replace(/(&nbsp;)+$/, '').strip() + '</col>');
      }
      xml.push("</row>");
    }
    xml.push("</data>");

    xml.push("</xml>");
    return xml.join("").replace(/&nbsp;/g, "&#160;");
  }
  
  this.loadXmlData = function(xmlString) {
    this.xmlLoading = true;
    var doc = XmlDocument.create();
    var str = xmlString.replace(/&nbsp;/g, "&#160;");
    doc.loadXML(str);
    var root = doc.firstChild;
    var hdr = root.childNodes[0];
    var row = hdr.childNodes[0];

    // adjust the number of columns in the table
    var xmlColNbr = row.childNodes.length;
    var tblColNbr = this.thead.rows[0].cells.length;
    if (xmlColNbr < tblColNbr) {
      for (var i = 0; i < (tblColNbr - xmlColNbr); i++) {
        this.deleteColumn();
      }
    } else if (xmlColNbr > tblColNbr) {
      for (var i = 0; i < (xmlColNbr - tblColNbr); i++) {
        this.addColumn();
      }
    }
    for (var i = 0; i < row.childNodes.length; i++) {
      Element.update(this.thead.rows[0].cells[i], row.childNodes[i].getAttribute("name"));
    }
    
    // adjust the number of rows in the table
    var data = root.childNodes[1];
    var rowNbr = data.childNodes.length;
    if (rowNbr > this.tbody.rows.length) {
      var diff = rowNbr - this.tbody.rows.length;
      for (var i = 0; i < diff; i++) {
        this.addRow();
      }
    } else if (rowNbr < this.tbody.rows.length) {
      var diff = this.tbody.rows.length - rowNbr;
      for (var i = 0; i < diff; i++) {
        this.deleteRow();
      }
    }
    
    // fill xml data into table cells
    for (var i = 0; i < data.childNodes.length; i ++) {
      var dataRow = data.childNodes[i];
      var row = this.tbody.rows[i];
      for (var j = 0; j < dataRow.childNodes.length; j++) {
        var elt = dataRow.childNodes[j];
        var str = elt.text || elt.textContent;
        if (str == null) {
          str = "";
        }
        Element.update(row.cells[j], str);
      }
    }
    
    this.firstCol = 0;
    this.lastCol = this.tbody.rows[0].cells.length - 1;
    this.firstRow = 0;
    this.lastRow = this.tbody.rows.length - 1;
    this.curCol = 0;
    this.curRow = 0;
    this.positionElement(this.curRow, this.curCol);

    this.xmlLoading = false;
  }

  this.stopEditing = function () {
    this.nav = false;
    Event.stopObserving(this.table, "keydown", this.tableKeyDownHandler);
    Event.stopObserving(this.tbody, "click", this.tableClickHandler);
    this.tableKeyDownHandler = null;
    this.tableClickHandler = null;
    this.defInp.close();
    for(var i = 0; i < this.comps.length; i++) {
      var comp = this.comps[i];
      if (comp != null) {
        comp.close();
      }
    }
    Element.remove(this.editDiv); 
    this.table.removeAttribute("csEditing") ;
    es_etArray[this.tableId] = null;
  }
  
  this.getCurRow = function () {
    return this.curRow;
  }
  
  this._getCell = function (row, col) {
    var r = this.tbody.rows[row];
    var c = r.cells[col];
    return c;
  }

  this._findPos = function (obj) {
    var curleft = 0;
    var curtop = 0;
    if (obj.offsetParent) {
      curleft = obj.offsetLeft
      curtop = obj.offsetTop
      while (obj = obj.offsetParent) {
        if (this.par != null && obj == this.par) break;
        curleft += obj.offsetLeft
        curtop += obj.offsetTop
      }
    }
    curleft += this.addToLeft;
    curtop += this.addToTop;
    return [curleft,curtop];
  }

  this._updateCurrentCell = function () {
    var retVal = this.inp.getValue();
    var val = "";
    var lab = "";
    if (typeof retVal != 'string') {
        val = retVal[0];
        lab = retVal[1];
    } else {
        val = retVal;
        lab = retVal;
    }
    if (lab == " ") lab = "&nbsp;";
    if (this.curElt.innerHTML != lab) {
      Element.update(this.curElt, lab);
      if (typeof retVal != 'string') {
        this.curElt.setAttribute("csVal", val);
      }
      this.tbody.rows[this.curRow].setAttribute("csChanged", "true");
    }
    Element.setStyle(this.inp.getOuterElement(), {border: "1px solid transparent"});
  }

  this._addButton = function (src, title) {
    var img = document.createElement("img");
    img.src = src;
    img.title = title;
    img.style.margin = "2px";
    this.editDiv.appendChild(img);
    return img;
  }

  this._createButtons = function () {
    var width = 66;
    if (this.allowColOper) {
      width += 66;
    }
    if (this.saveElement != null) {
      width += 22;
    }
    
    //var pos = Position.cumulativeOffset(this.table);
    var pos = this._findPos(this.table);
    this.editDiv = document.createElement("div");
    Element.setStyle(this.editDiv, {cursor: "pointer", backgroundColor: "#ccffcc", position: "absolute", 
        width: width + "px", textAlign: "center", border: "1px dotted green", 
        left: pos[0] + 10 + "px", top: pos[1] - 15 + "px", opacity: "0.85", filter: "alpha(opacity=85)" });
    
    this.imgAddRow = this._addButton(this.iconPath + "row-insert-under.gif", "Add Row");
    this.imgDelRow = this._addButton(this.iconPath + "row-delete.gif", "Delete Row");
    this.imgDupRow = this._addButton(this.iconPath + "table_multiple.png", "Duplicate Row");
    if (this.allowColOper) {
      this.imgAddCol = this._addButton(this.iconPath + "col-insert-after.gif", "Add Column");
      this.imgDelCol = this._addButton(this.iconPath + "col-delete.gif", "Delete Column");
      this.imgHeader = this._addButton(this.iconPath + "calendar_edit.png", "Change Column Header");
    }
    if (this.saveElement != null) {
      this.imgSave = this._addButton(this.iconPath + "disk.png", "Save & Close");
    }    
    this.par.appendChild(this.editDiv);
  }

  this._getTagText = function (str, tagName) {
    var p1 = str.indexOf("<" + tagName + ">");
    var p2 = str.indexOf("</" + tagName + ">", p1);
    var ret = "";
    if ((p1 > -1) && (p2 > p1)) {
      ret = str.substring(p1 + tagName.length + 2, p2);
    }
    return ret;
  }

  this._createDivs = function () {
    this.leftDiv = document.createElement("div");
    var pos = this._findPos(this.tbody);
    var dim = Element.getDimensions(this.tbody);
    Element.setStyle(this.leftDiv, {position: "absolute",  left: (pos[0] - 8) + "px", top: pos[1] + "px", width: "8px", 
            height: dim.height + "px", backgroundColor: "transparent", border: "1px solid green"});
    this.par.appendChild(this.leftDiv);
  
    var div = document.createElement("div");
    var r = this.tbody.rows[this.firstRow];
    pos = this._findPos(r);
    var dim = Element.getDimensions(r);
    Element.setStyle(div, {position: "absolute",  left: "0px", top: pos[1] + "px", width: "6px", 
            height: dim.height + "px", backgroundColor: "green", borderLeft: "1px solid green"});
    this.par.appendChild(div);
  
  }

  if (!this.hideButtons) {
    this._createButtons();
  }
  //Sortable.create(this.tbody, {tag:'tr', hoverclass: "selRow", constraint: 'vertical'});

  this.tableKeyDownHandler = this.handleKeyDown.bindAsEventListener(this);
  this.tableClickHandler = this.handleTableClick.bindAsEventListener(this);
  
  Event.observe(this.table, "keydown", this.tableKeyDownHandler);
  Event.observe(this.tbody, "click", this.tableClickHandler);
  
  Event.observe(this.tbody, "mousedown", this.handleMouseDown.bindAsEventListener(this));
  Event.observe(this.tbody, "mouseup", this.handleMouseUp.bindAsEventListener(this));
  Event.observe(this.tbody, "mouseover", this.handleMouseOver.bindAsEventListener(this));
  Event.observe(this.tbody, "selectstart", this.handleSelectStart.bindAsEventListener(this));

  if (!this.hideButtons) {
    Event.observe(this.imgAddRow, "click", this.addRow.bindAsEventListener(this));
    Event.observe(this.imgDupRow, "click", this.duplicateRow.bindAsEventListener(this));
    Event.observe(this.imgDelRow, "click", this.deleteRow.bindAsEventListener(this));
 
    if (this.allowColOper) {
      Event.observe(this.imgAddCol, "click", this.addColumn.bindAsEventListener(this));
      Event.observe(this.imgDelCol, "click", this.deleteColumn.bindAsEventListener(this));
      Event.observe(this.imgHeader, "click", this.changeColHeader.bindAsEventListener(this));
    }
  
    if (this.saveElement != null) {
      Event.observe(this.imgSave, "click", this.save.bindAsEventListener(this));
    }
  }
  
  // initialize special components
  var elts = this.thead.rows[0].cells;
  for(var i=0; i < elts.length; i++) {
  	var comp = elts[i].getAttribute("csComp");
  	var eltId = elts[i].getAttribute("csElt");
  	if (comp != null && eltId != null) {
  	    if (comp == "es.ComboBox") {
  	        this.comps[i] = new es.ComboBox(this, $(eltId));
  	    }
  	}
  }

  this.defInp = new es.TextBox(this);
  this.inp = this.defInp;
  this.positionElement(this.firstRow, this.firstCol);
  this.tbody.setAttribute("unselectable", "on");
  
  es_etArray[tableId] = this;
}

//////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////

es.TextBox = function(editTable) {
  this.editTable = editTable;
  this.inp = document.createElement("input");
  this.inp.type = "text";
  this.inp.style.position = "absolute";
  this.inp.style.border = "1px solid transparent";
  this.inp.style.backgroundColor= "#ffffbb";
  this.inp.style.zIndex = 100;
  this.inp.style.display = "none";
  
  this.handleKeyPress = function (event) {
    var e = event || window.event;
    if (e.charCode && e.charCode > 0 || e.keyCode > 40) {
      this.inp.style.border = "1px dashed green";
    }
  };
  
  this.handleInpClick = function (event) {
    editTable.nav = false;
  };
  
  Event.observe(this.inp, "keydown", editTable.handleKeyDown.bindAsEventListener(editTable));
  Event.observe(this.inp, "keypress", this.handleKeyPress.bindAsEventListener(this));
  Event.observe(this.inp, "click", this.handleInpClick.bindAsEventListener(this));
  
  editTable.par.appendChild(this.inp);
  
  this.getValue = function() {
    return $F(this.inp);
  }
  
  this.setValue = function(value) {
    this.inp.value = value;
  }
  
  this.getOuterElement = function () {
    return this.inp;
  }
  
  this.alignOnElement = function(elt) {
    Position.prepare();
    var pos = this.editTable._findPos(elt);
    var dim = Element.getDimensions(elt);
    Element.setStyle(this.inp, {left: (pos[0]) + "px", top: (pos[1]) + "px", width: (dim.width - 1) + "px", height: (dim.height - 1) + "px"});
    if (elt.getStyle) {
      Element.setStyle(this.inp, {fontFamily: elt.getStyle("font-family"), fontSize: elt.getStyle("font-size") });
    }
  }
  
  this.close = function() {
    Element.remove(this.inp);
  }
}

//////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////

es.ComboBox = function(editTable, selElt) {
  this.editTable = editTable;
  if (selElt == null) {
    this.inp = document.createElement("select");
  } else {
    this.inp = $(selElt);
  }
  this.inp.style.position = "absolute";
  this.inp.style.border = "1px solid green";
  this.inp.style.backgroundColor= "#ffffbb";
  this.inp.style.zIndex = 100;
  this.inp.style.display = "none";
  
  this.handleKeyPress = function (event) {
    var e = event || window.event;
    if (e.charCode && e.charCode > 0 || e.keyCode > 40) {
      this.inp.style.border = "1px dashed green";
    }
  };
  
  this.handleInpClick = function (event) {
    editTable.nav = false;
  };
  
  Event.observe(this.inp, "keydown", editTable.handleKeyDown.bindAsEventListener(editTable));
  Event.observe(this.inp, "keypress", this.handleKeyPress.bindAsEventListener(this));
  Event.observe(this.inp, "click", this.handleInpClick.bindAsEventListener(this));
  
  if (selElt == null) {
    editTable.par.appendChild(this.inp);
  }
  
  this.getValue = function() {
    var option = this.inp.options[this.inp.selectedIndex];
    return [option.value, option.text];
  }
  
  this.setValue = function(value) {
    this.inp.value = value;
  }
  
  this.getOuterElement = function () {
    return this.inp;
  }
  
  this.alignOnElement = function(elt) {
    Position.prepare();
    var pos = this.editTable._findPos(elt);
    var dim = Element.getDimensions(elt);
    Element.setStyle(this.inp, {left: pos[0] + "px", top: pos[1] + "px", width: (dim.width - 1) + "px", height: (dim.height - 1) + "px"});
    if (elt.getStyle) {
      Element.setStyle(this.inp, {fontFamily: elt.getStyle("font-family"), fontSize: elt.getStyle("font-size") });
    }
  }
  
  this.close = function() {
    Element.remove(this.inp);
  }
}
