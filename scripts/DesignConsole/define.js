
/*
 * load values from the properties Window
 *
*/
var defineorigin; 
var prewindow;

function loadvalues()
{

prewindow=window.dialogArguments;

 var define=prewindow.document.forms.properties.elements.definepar
 
 
 defineorigin=define.definesource;
 document.title=define.definetitle;
 document.forms.Definition.elements.definearea.value=define.definetxt
 
 document.all.definelb.innerText=define.definelb;
 
 }
 
 function cancel()
 {
 window.close();
 }
 
 /*
  * Save back to the original window
 */
 
 function ok()
 
 {
   var define=prewindow.document.forms.properties.elements[defineorigin]
 	 
	 define.definetxt=document.forms.Definition.elements.definearea.value;
 
 window.close();
 }
