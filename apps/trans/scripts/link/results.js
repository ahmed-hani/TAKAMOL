var RS = null;
var FIELD = null;
function doOnload() {
  RS = new RecordSet("RS1");
  var target =  window.parent;
  FIELD = Assistants.getCurrentField(target);
}


function addRecord(indexRecord) {
  var selectedRecord = RS.getRecord(indexRecord);
  var frmSelection = window.parent.frames['frmAssistantLink_selection'];
  
  if (frmSelection.addRecord) {
      frmSelection.addRecord(selectedRecord);
  }
  else {
	  var fieldSrc = selectedRecord.getField(FIELD.getCurrentControl().getReturnField());
	  window.parent.opener.document.getElementById("${id}").value=fieldSrc.getRealValue();
    FIELD.setControlValue(selectedRecord);
    var target =  window.parent;
    Assistants.closeAssistant(target);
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
