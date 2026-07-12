var cipWin;

function fSetPagingInfos(iNewPage) {
  var page = iNewPage;
  var newTPP;

  if (page== null) {
      try {
        page = document.body.getAttribute("csPage");
      } catch (e) {page =0}
  }
 
  try {
    newTPP = document.getElementById("TPP").value;
  } catch (e) { }
  
  document.forms.send.Page.value = page;
  document.forms.send.Limit.value = newTPP;
}

function fSetPage(iPage) {
  fSetPagingInfos(iPage);
  document.forms.send.submit();
}

function fRefresh() {
  fSetPagingInfos();
  document.forms.send.submit();
}

function verifyNum(event) {
	var ret = false;
	if (event == undefined) {
		event = window.event;
	}
	if (event.keyCode == 13) {
		fRefresh();
	}
	else if (event.keyCode == 8) {
		ret = true;
	}
	else {
		var obj = document.getElementById('TPP');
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