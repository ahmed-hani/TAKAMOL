var cipWin;
function showButtons(id){
  document.getElementById(id).style.display="";
}
function hideButtons(id){
  document.getElementById(id).style.display="none";
}
function showCIP(item, checked){
document.forms.work.cip.value=checked;
		if(checked){
			cipWin.show();
		}else{
			cipWin.hide();
		}

}


