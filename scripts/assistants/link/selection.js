var RS = null;

function getRecordSet() {
  return RS;
}

function doOnload() {
  RS = new RecordSet('RS1');
  var table = RS.getObj();
  var rows = table.rows;
  if (rows.length >1) {
    var firstRow = table.rows[1];
    var firstIndex = firstRow.getAttribute('csIndex');
    RS.setFirstRecordIndex(parseInt(firstIndex));
    RS.selectAllRecords(true); 
  }
}

function deleteRecord(obj) {
  var table = RS.getObj();
  var record = Record.getFromObj(obj);
  var row = record.getObj();
  var rowIndex = row.rowIndex;
  table.deleteRow(rowIndex);
  
  reinit(table);
  RS.setFirstRecordIndex(1);
}

function reinit(table) {
    var rows = table.rows;
    for (var i=1; i<rows.length; i++) {
        changeCriteriaIds(rows[i], rows[i].getAttribute('csIndex'), i);
        rows[i].setAttribute('csIndex', i);  
    }
}

function changeCriteriaIds(obj, oldRecordIndex, newRecordIndex) {
  if (obj.id) {
    
    obj.id = obj.id.replace("RecordSet.RS1.R" + oldRecordIndex, "RecordSet.RS1.R" + newRecordIndex);
  }
  var child = obj.firstChild;
  while (child) {
    changeCriteriaIds(child, oldRecordIndex, newRecordIndex);
    child = child.nextSibling;
  }
}


function moveUpRecord(obj) {
   var table = RS.getObj();
   var record = Record.getFromObj(obj);
   var row = record.getObj();
   var rowIndexBefore = row.rowIndex-1;
   moveRecord(table, row, rowIndexBefore);
}


function moveDownRecord(obj) {
  var table = RS.getObj();
  var record = Record.getFromObj(obj);
  var row = record.getObj();
  var rowIndexBefore = row.rowIndex;
  row = table.rows[rowIndexBefore+1];
  moveRecord(table, row, rowIndexBefore);
}

function moveRecord(table, row, rowIndexBefore) {
  if (rowIndexBefore > 0 && row) {
    var rowBefore = table.rows[rowIndexBefore];
    row.parentNode.insertBefore(row, rowBefore);
    if (rowIndexBefore == 1) {
      RS.setFirstRecordIndex(parseInt(row.getAttribute('csIndex')));
    }
  }
}

function addRecord(record) {
  if (RS && !RS.contains(record)) {
    var table = RS.getObj();
    
    if (table.tBodies[0].rows.length ==0) {
      RS.setFirstRecordIndex(1);
      RS.setCount(1);
    }
    else {
      RS.incCount();
    }
    
    var labelField = RS.getAttribute("FieldLabel");
    var recordObj = createRecordObj(record, labelField);
    var tool = document.getElementById(RS.getId() +".TOOL.DOWN").cloneNode(true);
    recordObj.insertBefore(tool, recordObj.firstChild);
    tool = document.getElementById(RS.getId() +".TOOL.UP").cloneNode(true);
    recordObj.insertBefore(tool, recordObj.firstChild);
    tool = document.getElementById(RS.getId() +".TOOL.DELETE").cloneNode(true);
    recordObj.insertBefore(tool, recordObj.firstChild);

    table.tBodies[0].appendChild(recordObj);
    RS.selectOneRecord( RS.getCount(),true);
  }
}


function createRecordObj(record, labelField) {
  var row = document.createElement("TR");
  row.id = RS.getId() + ".R" + RS.getCount();
  row.setAttribute("csCode", record.getKey());
  row.setAttribute("csIndex", RS.getCount());

  var col = document.createElement("TD");
  col.setAttribute("align", "left");
  row.appendChild(col);

  var fieldLabelObj;
  var Nav=navigator.appName;
  var Ver=parseInt(navigator.appVersion);
  if((Nav == "Microsoft Internet Explorer") && (Ver < 4)) {//This is for internet explorer less than ie9
    fieldLabelObj = document.createElement("<PRE style=\"font-family:Trebuchet MS;font-size:11px;padding:0px;margin:0px;\">");
  } else {
    fieldLabelObj = document.createElement("PRE");
    fieldLabelObj.setAttribute("style","font-family:Trebuchet MS;font-size:11px;padding:0px;margin:0px;");
  }

  fieldLabelObj.id = row.id + ".F1";
  fieldLabelObj.setAttribute("csName", labelField);
  if(fieldLabelObj.innerText !== undefined) {
    fieldLabelObj.innerText = record.getField(labelField).getRealValue();
  } else { 
    fieldLabelObj.textContent = record.getField(labelField).getRealValue();
  }
  
  col.appendChild(fieldLabelObj);
  
  return row;
}


