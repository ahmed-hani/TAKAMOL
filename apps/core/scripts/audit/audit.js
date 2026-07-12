	function showHideDiv(img,id){
		if(!img.src){
			img=document.getElementById(img);
		}
		var plus="images/other/plus.gif";
		var minus="images/other/minus.gif";
		var obj=document.getElementById(id);
		if(obj){	
			if(obj.style.display=="none"){
				img.src=minus;
				obj.style.display="";
			}else{		
				img.src=plus;
				obj.style.display="none";
			}
		}
	}
    function refresh() {	
		var formSend = document.forms.refreshForm;
		formSend.Command.value = "getResult";
        var bool = false;
		var maxESResult = "0";
		var maxServerResult="0";
		var maxLogResult="0";
		if(document.getElementById('txtESLimit')){
			maxESResult = document.getElementById('txtESLimit').value;
		}
		if(document.getElementById('txtServerLimit')){
			maxServerResult= document.getElementById('txtServerLimit').value;
		}
		if(document.getElementById('txtLogLimit')){
			maxLogResult = document.getElementById('txtLogLimit').value;
		}
		if(maxESResult!="" && maxServerResult!="" && maxLogResult!="" ){
			formSend.maxESResult.value = LTrim(maxESResult);
			formSend.maxServerResult.value = LTrim(maxServerResult);
			formSend.maxLogResult.value = LTrim(maxLogResult);
			formSend.submit();	
			bool = true;
		}	
		if(bool == false){
			alert("${tr.PleaseInsertANumberToShowFiles}");
		}
	}
	
	function deleteTmpFiles(type){	
		
		var ids = "";
		var check = "chk_" + type;
		var ch = document.getElementsByName(check);;
		for (i = 0; i < ch.length; i++){
			if(ch[i].checked == true){
				if(ids!=""){
					ids = ids + "," + (i+1);
				}else{
					ids = (i+1);
				}				
			}
		}
		if(ids!=""){
			if(confirm("${tr.AreYouSureYouWantToDelete?}")){
				var formSend = document.forms.refreshForm;
				formSend.Ids.value = ids;
				formSend.Command.value = "delete";
				formSend.Type.value = type;
				formSend.submit();
			}
		}else{
			alert("${tr.PleaseCheckAtLeastOneFile}")
		}		
	}
	
	function checkUncheckAll(type){
	    var checkAll = "chk_" + type + "_all";
		var chk = document.getElementById(checkAll);
		var check = "chk_" + type;
		var ch = document.getElementsByName(check);;
		if(chk.checked==true){
			for (i = 0; i < ch.length; i++){
				ch[i].checked = true ;
			}
		}else{
			for (i = 0; i < ch.length; i++){
				ch[i].checked = false ;
			}
		}
	}
	
	function verifyNumeric(event,type,limitObj) {
		var ret = false;
		if (event == undefined) {
			event = window.event;
		}
		if (event.keyCode == 13) {
			refresh();
		}
		else if (event.keyCode == 8) {
			ret = true;
		}
		else {
			var obj = document.getElementById(limitObj);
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
	function LTrim( value ) {
		var re = /^\s+|\s+$/g;
		return value.replace(re, '');
	}