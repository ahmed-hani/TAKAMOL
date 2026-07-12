function setfont(fontname)
{
//alert(fontname);
alert(window.parent.document.all("mainform").innerHTML);
//window.parent.document.all("new table").focus();

//window.parent.document.execCommand('FontName',false,fontname);
//window.parent.document.execCommand("Bold");
//alert(window.document.all("aze").innerHTML);
window.parent.document.all("tools").style.display="none";

}

function switchCol(color)
{
//alert(color);
obj=window.parent.getactiveelement();
alert(obj.id);
obj.bgColor=color;
window.parent.document.all("tools").style.display="none";

}



/*
Select Font:
<table border=1>
<tr><td onclick="setfont('Arial');">Arial</td></tr>
<tr><td onclick="setfont('Arial Black');">Arial Black</td></tr>
<tr><td onclick="setfont('Verdana');">Verdana</td></tr>
<tr><td onclick="setfont('Times New Roman');">Times New Roman</td></tr>
<tr><td onclick="setfont('Courier');">Courier</td></tr>
</table>
*/
