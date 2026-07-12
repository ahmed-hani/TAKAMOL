function verifyNumeric(event) {
  var ret = false;
  if (event == undefined) {
    event = window.event;
  }
  if (event.keyCode == 13) {
   gSendfaq();
  }
  else if (event.keyCode == 8) {
    ret = true;
  }
  else {
    var obj = document.getElementById('faq_lineperpage');
    var filter = '0123456789';
    if (obj.value == "")
      filter = '123456789';
    var charCode = -1;
    if (document.all) {
      charCode = event.keyCode;
    }
    else {
      charCode = event.charCode;
    }
    if (filter.indexOf(String.fromCharCode(charCode))>-1) {
        ret =true;
    }
  }
  return ret;
}

function setAction(e){ 
	 if(e.keyCode == '13'){
			 gSendfaq(); 
		 }
}