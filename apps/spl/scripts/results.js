var RS = null;
var FIELD = null;
function doOnload() {
  RS = new RecordSet("RS1");
  
  FIELD = window.parent.parent.getCurrentField();
}

      
function addRecord(indexRecord, labelField) {
  var selectedRecord = RS.getRecord(indexRecord);
  if (FIELD.isMulti()) {
    window.parent.frames['frmAssistantLink_selection'].addRecord(selectedRecord, labelField);
  }
  else {
    FIELD.setControlValue(selectedRecord);
    window.parent.parent.closeAssistant();    
  }
}

function showPrevPage(postAction) {
  var prevIndex = document.getElementById('prevLastRecIndex').value;
  showPage(prevIndex, postAction);
  
}

      
function showPage(lastRecNbr) {
    var formSend = document.forms.send;
    formSend.Action.value="next";
    formSend.LastRec.value=lastRecNbr;
  	formSend.submit();
}

function showNextPage(postAction) {
  var nextIndex = document.getElementById('nextLastRecIndex').value;
  showPage(nextIndex, postAction);
}
