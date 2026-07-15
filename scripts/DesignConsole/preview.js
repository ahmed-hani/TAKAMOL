window.onload=loadhtml;

/*
 * loads the HTML code from the bottombar
*/
function loadhtml()
{
 temp=window.parent.frames[2].document.all.tmpHTML;
 document.all["preview"].innerHTML=temp.innerHTML;
 document.all.csslink.href= temp.csslink;
}
