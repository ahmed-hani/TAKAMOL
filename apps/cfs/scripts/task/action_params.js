function sendAction() {
  var form = document.forms.output;
  if (!opener) {
    opener =  window.parent.dialogArguments;
  }
  opener.submitWithFormParams(form);
  close();
}
