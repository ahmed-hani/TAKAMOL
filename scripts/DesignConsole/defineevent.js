
/*
 * load values from the properties Window
 *
*/
var defineorigin; 
var prewindow;

function loadvalues()
{
prewindow=window.dialogArguments;
 var sel=prewindow.document.forms.properties.elements.eventspecifications;
  
 var selected=prewindow.document.forms.properties.elements.eventselection.value
  
 str="Enter JavaScript for event "+selected;
 document.all.defineeventlb.innerHTML=str;
 
  eventtext=selected;
 if(sel[eventtext]!=undefined)
 {document.forms.Definition.elements.definearea.value=sel[eventtext];}
 else
 {document.forms.Definition.elements.definearea.value="";}
 
 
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
  var sel=prewindow.document.forms.properties.elements.eventspecifications;
 
 var selected=prewindow.document.forms.properties.elements.eventselection.value
 
 eventtext=selected;
 sel[eventtext]=document.forms.Definition.elements.definearea.value;
    
 window.close();
 }
