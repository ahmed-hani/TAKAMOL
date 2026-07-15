/*
<!-- Module : DesignConsole -->
<!-- Template : ${Template} -->
<!-- Version : $Revision$ -->
 */

function loadhtml(){
//ok 	document.all.htmlText.innerText = window.parent.frames(2).document.all.tmpHTML.innerTEXT;

/*
alert("test");
alert(window.parent.frames(2).document.all.champHtml.value);
alert(window.parent.frames(2).document.forms[0].length);
for (i =0; i < window.parent.frames(2).document.forms[0].length;i++){
		alert(window.parent.frames(2).document.forms[0].item(i).name);
		alert(window.parent.frames(2).document.forms[0].item(i).value);
}
*/
  document.all.htmlText.innerText = window.parent.frames(2).document.all.champHtml.value;

	
//  alert(window.parent.frames(2).document.all.tmpHTML.innerTEXT);
//  alert('1');
//  alert(document.all.htmlText.innerText);
/*	
 document.all["htmlText"].innerTEXT=window.parent.frames[2].document.all["tmpHTML"].innerTEXT;
   alert(window.parent.frames(1).document.all[0].outerHTML);
	 alert(window.parent.frames[2].document.all["tmpHTML"].innerTEXT);
	 alert(window.parent.frames[2].document.all["tmpHTML"].innerHTML);
// document.all["htmlText"].innerTEXT=window.parent.frames[2].document.all["tmpHTML"].innerTEXT;
*/
}
function submitHtml() {
    alert("html : " + document.all.htmlText.innerHTML);
    alert("texte : " + document.all.htmlText.innerTEXT);
    document.all.OUTPUT.value = document.all.htmlText.innerHTML;
    alert (document.all.OUTPUT.value);
}

