var defSearch = " ${tr.Search}...";

function search(event) {
  var ret = true;
  if (event == undefined) {
    event = window.event;
  }


  if (event.keyCode == 13) {
   doSearch();
   ret=false;
  }
 return ret;
}

function clearSearchText(ele) {

			if (ele.value == defSearch) {
				ele.value="";
			}
		
	}

function resetSearchText(ele) {
	
		if (ele.value == "") {
			ele.value=defSearch;
		}
	
}
function doSearch(npage){

eleSearch = $("q");
eleType = $("t");
if (eleSearch.value != defSearch&&eleSearch.value!="") {
	val=ESencode(eleSearch.value);
	
if(document.forms.work){
document.forms.work.keys.value=val;
if(npage){
document.forms.work.page.value=npage;
}
if($("input_MaxRows")){
document.forms.work.l_max.value=$("input_MaxRows").value;
}

document.forms.work.type.value=eleType.value;

document.forms.work.submit();
}else{

	id=openNewTab("${tr.Search}["+ESformat(eleSearch.value,10)+"]","ShowPage?Template=apps/everlinked/templates/search/searching.htm&keys="+val+"&type="+eleType.value+"&mode="+SEARCHTYPE);

}

}
}

function doLinkSearch() {
eleSearch = $("q");
eleType = $("t");
if (eleSearch.value != defSearch&&eleSearch.value!="") {
	val=ESencode(eleSearch.value);
	
if(document.forms.work){
document.forms.work.keys.value=val;
document.forms.work.type.value=eleType.value;
document.forms.work.submit();
}else{

	id=openNewTab("${tr.Search}["+ESformat(eleSearch.value,10)+"]","ShowPage?Template=apps/everlinked/templates/search/linkSearching.htm&keys="+val+"&type="+eleType.value);

}

}
}

function verifyNumeric(event) {
  var ret = false;
  if (event == undefined) {
    event = window.event;
  }
  if (event.keyCode == 13) {
    doSearch(1);
  }
  else if (event.keyCode == 8) {
    ret = true;
  }
  else {
    var obj = document.getElementById('input_MaxRows');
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