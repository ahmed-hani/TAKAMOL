function checkAll(input){
	var all=document.getElementsByTagName("input");
	for(var j=0;j<all.length;j++){
		var inputObj=all[j];
		if(inputObj.type=="checkbox"){
			inputObj.checked=input.checked;
		}
			
	}
}
	
function getChecked(){
	var keys=[];
	var all=document.getElementsByTagName("input");
	for(var j=0;j<all.length;j++){
		var inputObj=all[j];
		 if(inputObj.type=="checkbox"){
			if(inputObj.id!="All"){
				if(inputObj.checked){
					keys.push(inputObj.value);
					}
				}
				
			}
			
		}
	return keys;
}
	
function doAction(){
	var action=window.parent.frmdocclipboard_tlb.action;
	if (action=="delete") {
		deletedocs();
    }
	else {
        paste();
    }
}
	
function paste(){
	window.parent.frmThumbnails.frmThumbnails_tlb.CheckAndPasteDocs(getChecked());
}
	
function deletedocs(){
    document.forms.del.keys.value = getChecked();
    document.forms.del.submit();
}
	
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
  document.forms.send.MaxPerPage.value = newTPP;
}

function fSetPage(iPage) {
  fSetPagingInfos(iPage);
  document.forms.send.submit();
}

function fRefresh() {
  fSetPagingInfos();
  document.forms.send.submit();
}