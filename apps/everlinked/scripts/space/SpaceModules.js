function saveModules(){
var chktab=document.getElementById('tab');
var val;
var chks=chktab.getElementsByTagName('input');
for(i=0;i<chks.length;i++){
	if(chks[i].type=="checkbox"){
		if(chks[i].checked){
			val=1;
		}else{
			val=0;
		}
		document.getElementById('V_'+chks[i].name).value=val;
		
	}
	}
	val=0;
	if(document.getElementById("R_RSS_Actions").checked){
		val=1;	
	}
	document.forms.work.RSS_Actions.value=val;
	
	val=0;
	if(document.getElementById("R_RSS_Events").checked){
		val=1;
	}
	document.forms.work.RSS_Events.value=val;
	
	val=0;
	if(document.getElementById("R_RSS_Tasks").checked){
		val=1;
	}
	document.forms.work.RSS_Tasks.value=val;
	
	val=0;
	if(document.getElementById("R_RSS_Blogs").checked){
		val=1;
	}
	document.forms.work.RSS_Blogs.value=val;
	
	if($("sel_STYLESHEET").value!="null"){
		document.forms.work.DEFAULT_CSS.value=$("sel_STYLESHEET").value;
	}
	document.forms.work.submit();
	
}

function CheckAll(btn){

	var chktab=document.getElementById('tab');
	var chks=chktab.getElementsByTagName('input');
	for(i=0;i<chks.length;i++){
		if(chks[i].type=="checkbox"){
		if(btn.ELaction=="check"){
			chks[i].checked=true;
		}else{
			chks[i].checked=false;
		}
			
		}
	}
		if(btn.ELaction=="check"){
			btn.ELaction="uncheck"
		}else{
			btn.ELaction="check";
			
		}
}