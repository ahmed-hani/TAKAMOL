/*
<!-- Module : DesignConsole -->
<!-- Template : ${Template} -->
<!-- Version : $Revision$ -->
 */


document.onclick = doMouseclick;

var oldselect=1; // indicate which mode we are currently in (default is design Mode)
var undo_state=0;
var image =new Array();


/*
 * this function is bounded to the onload event
 * it loads all the images needed to construct the bottombar
*/
function bottombarload(){
	image[1]=new Image(); image[1].src="images/DesignConsole/leftend.gif";
	image[2]=new Image(); image[2].src="images/DesignConsole/leftendselect.gif";
	image[3]=new Image(); image[3].src="images/DesignConsole/noselect.gif";
	image[4]=new Image(); image[4].src="images/DesignConsole/leftselect.gif";
	image[5]=new Image(); image[5].src="images/DesignConsole/rightselect.gif";
	image[6]=new Image(); image[6].src="images/DesignConsole/rightend.gif";
	image[7]=new Image(); image[7].src="images/DesignConsole/rightendselect.gif";
}


/*
 * this funcion is bounded to the onmouseclick event
*/
function doMouseclick(){
 	window.parent[0].document.all.subtable.style.visibility="hidden";
	window.parent[0].document.all.tabledesign.style.visibility="hidden";
}


/*
 * this function is called whenever we click on a mode in the bottombar
 * it first draw the appropiate shape for the mode by changing borders colors etc....
 * and it also calls the appropriate function accrding to the mode that we have clicked on.
 * nb defines the mode that the user has selected
*/
function changestyle(nb){
	totalnb=2;
	for (i=1;i<=totalnb;i++){
		label="label" + i;
		if (i==nb){
			document.all[label].style.backgroundColor="white";
			document.all[label].style.borderTopColor="white";
			if (i==1){
				document.all["img"+i].src=image[2].src;
				document.all["img"+(i+1)].src=image[5].src;
			}else if (i==totalnb){
				document.all["img"+i].src=image[4].src;
				document.all["img"+(i+1)].src=image[7].src;
			}else{
				document.all["img"+i].src=image[4].src;
				document.all["img"+(i+1)].src=image[5].src;
			}
			document.all["tdimg"+i].style.borderTopColor="white";
			document.all["tdimg"+(i+1)].style.borderTopColor="white";
		} else {
			document.all[label].style.backgroundColor="";
			document.all[label].style.borderTopColor="#848284";
			if (i==1){
				if (i!=nb+1) 
					document.all["img"+i].src=image[1].src;
				document.all["img"+(i+1)].src=image[3].src;
			}else if (i==totalnb){
				if (i!=nb+1)
					document.all["img"+i].src=image[3].src;
				document.all["img"+(i+1)].src=image[6].src;
			}else{
				if (i!=nb+1)
					document.all["img"+i].src=image[3].src;
				document.all["img"+(i+1)].src=image[3].src;
			}
			if (i!=nb+1)
			document.all["tdimg"+i].style.borderTopColor="#848284";
			document.all["tdimg"+(i+1)].style.borderTopColor="#848284";
		}
	}
/*
 * newopen is set by the OPEN command in the menubar. it is used to retreive the content of the
 * of the newly opened page into the bottombar specified area. this job is done by the openNewPage function
*/
	if (document.all.tmpHTML.newopen==1){
		openNewPage();
		document.all.tmpHTML.newopen=0;
	}
	if (oldselect!=nb){
		switch (nb){
			case(1):
		 		design2();
				//HCL  débloquer le mode Edit 
				reactivate(window.parent[0].document.all["edit_img"]);
				break;
			case(2):
	        	viewhtml2();
				//HCL  bloquer le mode Edit
				deactivate(window.parent[0].document.all["edit_img"]);
				break;
		}
		oldselect=nb;
	}
}


/*
 * this function is called whenever the user Opens a newfile
 * it simply gets the HTML of the page and get also other information like filename and.......;
*/
function openNewPage(){

	temp=document.all.tmpHTML;
	form1=window.parent[1].document.all.tags("BODY")[0];
	if(window.parent[1].document.all.preview==undefined)
		temp.innerHTML=form1.innerHTML;
	else
		temp.innerHTML=window.parent[1].document.all.preview.innerHTML;

	if (form1.FileName!=undefined)
		temp.FileName=form1.FileName;
	else
		temp.FileName="";

	if (form1["description"]!=undefined)
		temp["description"]=form1["description"];
	else
		temp["description"]="";

	temp.FormTitle=window.parent[1].document.title;

	if (form1.BndSrv!=undefined)
		temp.BndSrv=form1.BndSrv;
	else
		temp.BndSrv="";

	if(window.parent[1].document.all.csslink!=undefined)
		temp.csslink=window.parent[1].document.all.csslink.href;
	else
		temp.csslink="";
}

function refreshHTML () {
   window.parent[1].document.body.contentEditable = false;
   //HCL version 1
   //	document.all.champHtml.value = window.parent.frames("tablearea").document.all("formgenerated").outerHTML;
   for (i = 0; i <= window.parent.frames("tablearea").document.all.length; i++){
      if (window.parent.frames("tablearea").document.all(i).tagName == "HTML") {
         document.all.champHtml.value = window.parent.frames("tablearea").document.all(i).outerHTML;
	 break;
      }
   }
}
function checkAddSecurityToken() {
    if (!window.__ESSecurity){
        window.__ESSecurity = {};
     }
    if (!window.__ESSecurity.addSecurityToken) {
        window.__ESSecurity.addSecurityToken = donothing;
    }
  }
  function donothing(url) {
     return url;
  }
// HCL 03/09/2001
function viewhtml2(){
   refreshHTML ();
//DS   window.parent[1].location.href="viewhtml.htm";
   checkAddSecurityToken();
   window.parent[1].location.href=window.__ESSecurity.addSecurityToken("ShowPage?UseFM=YES&Template=DesignConsole/viewhtml");
   deactivatemenu();
}


function design2(){
//OK 04/09/2001 18h HCL
	window.parent.frames(1).document.all.OUTPUT.value = window.parent.frames(1).document.all.htmlText.innerText;
	window.parent.frames(1).document.forms[0].submit();
//  window.parent[1].document.body.contentEditable = true;
//11-09-2001  reactivatemenu();
	deactivatemenu();
	window.parent[0].deactivatemenu2();
}


/*
 * this function is called when the user switches to the HTML mode
 * it calls the loadhtml function
*/
function viewhtml(){
//  var indHtml = -1;
	if (oldselect==1) {
		window.parent[1].document.body.contentEditable = false;
//  	indHtml = getHtmlTagIndex(window.parent[1].document);
//  	if (indHtml == -1) { return; }
		tmpHTML.innerHTML = window.parent[1].document.body.innerHTML;
		checkAddSecurityToken();
		window.parent[1].location.href=window.__ESSecurity.addSecurityToken("ShowPage?UseFM=YES&Template=DesignConsole/viewhtml");
//  loadhtml();
	}

	if (oldselect==1){  //saving the status of the undo/redo buttons
		undo_state=0;
		if (window.parent[0].document.all["undo_img"].onclick!="donothing") undo_state=1;
		if (window.parent[0].document.all["redo_img"].onclick!="donothing") undo_state=2;
	}
	deactivatemenu();
//window.parent.frames(1).location.href="ShowPage?UseFM=YES&Template=DesignConsole/viewhtml";
}



/*
 * this function is called if we were in design mode and have switched to the other modes
 * it takes the content (HTML code) of the design mode function and put them in the tmpHTML element with is
 * a DIV object contained in the bottombar.htm and make changes to them.
 * it removes the class nothing which is used to draw an empty table
 * it apply the free marker rules... etc....;
*/
function loadhtml(){

	tables= window.parent[1].document.all.tags("TABLE");
	loadformprop();
	if (tables.length!=0) unselect();
	tablearea=window.parent.frames[1].document.all;
	temp=document.all.tmpHTML;
	temp.innerHTML=tablearea["new table"].innerHTML;

//changes to be done
Dcollec=temp.all.tags("DIV");
for (i=0;i<Dcollec.length;i++)
   if (Dcollec[i].type=="wordpro")
//esV3edit        Dcollec[i].children(1).contentEditable="true";
tabcollec=temp.all.tags("TABLE");

for (i=0;i<tabcollec.length;i++)
		if (tabcollec[i].className=="nothing")
			 	tabcollec[i].removeAttribute("className");
tdcollection=temp.all.tags("TD");

for (i=0;i<tdcollection.length;i++)
		if (tdcollection[i].className=="nothing")
			 	tdcollection[i].removeAttribute("className");
tdcollection=temp.all.tags("TH");

for (i=0;i<tdcollection.length;i++)
		if (tdcollection[i].className=="nothing")
			 	tdcollection[i].removeAttribute("className");

//Changes For the free Marker;
Inpcollec=temp.all.tags("INPUT");
for (i=0;i<Inpcollec.length;i++)
		 if(Inpcollec[i].type=="text" || Inpcollec[i].type=="password" || Inpcollec[i].type=="hidden")
		      applyFM(Inpcollec[i],"value");
		 else if(Inpcollec[i].type=="checkbox" || Inpcollec[i].type=="radio")
		      applyFM(Inpcollec[i],"checked");

textcollec=temp.all.tags("TEXTAREA");
	for (i=0;i<textcollec.length;i++)
	    applyFM(textcollec[i],"value");

tagid=new Array();

tagid[0]="H1";
tagid[1]="H2";
tagid[2]="H3";
tagid[3]="H4";
tagid[4]="H5";
tagid[5]="H6";
tagid[6]="LABEL";

for (i=0;i<tagid.length;i++){
	collec=temp.all.tags(tagid[i]);
	for (j=0;j<collec.length;j++)
		if (collec[j].bndColumn!=undefined)
	applyFM(collec[j],"innerText");
}


		////////Apply ForEach for the TR elements
	/*
	trcollec=temp.all.tags("TR");
	oElement=document.createElement("<DIV></DIV><FOREACH>");
	//insertAdjacentHTML
	//object.replaceNode(oNewNode)
	//oElement.innerHTML="<FOREACH record>";
	//alert(oElement.outerHTML);
		for (i=0;i<trcollec.length;i++)
	  {
	      if(trcollec[i].repetitive!=undefined && trcollec[i].repetitive==1)
				 {
					tet=trcollec[i].insertAdjacentElement("beforeBegin",oElement )
					//tet.innerHTML="hello";
					//tet.insertAdjacentHTML("afterEnd","");
				 //tet=trcollec[i].insertAdjacentElement("afterBegin",oElement);
				// trcollec[i].swapNode(tet);
				   //tet.appendChild(trcollec[i])";
				 }
		}
	*/

}


/*
 * this function is used to apply the freeMaker rule on an Object;
 * el: is the object in question
 * prop is the property that it must be set for this object like (value,innerHTML or any other one
*/
function applyFM(el,prop){

	tab=Bndtable(el);
	if (tab!=null && tab.BndTable!=undefined && tab.BndTable!="" && el.bndColumn!=undefined && el.bndColumn!="") {
		if (isrepetitive(el)){
			el[prop]="${record." + el.bndColumn + "}";
		}else{
			el[prop]="${" + tab.BndTable + "." + el.bndColumn + "}";
		}
	}else{
		el[prop]=el.outDefault;
	}
}


/*
 * this function is called from the applyFM function and test if the element is contained in an
 * repetitive row
*/
function isrepetitive(vSrc){
	while (vSrc!=null && vSrc.tagName!="TR")
  		vSrc = vSrc.parentElement;

if (vSrc!=null && vSrc.repetitive==1)
	return true;
else
	return false;
}


/*
 * returns the table that bound the element in question
 * it returns null whenever the element is contained in a table
*/
function Bndtable(vSrc){
	while (vSrc!=null && vSrc.tagName!="TABLE")
		vSrc = vSrc.parentElement;
	return vSrc;
}


/*
 * this function is used to load the page properties from design mode and save them in the tmpHTML object
*/
function loadformprop(){
	temp=document.all.tmpHTML;
	var form1=window.parent[1].document.forms[0];
	temp.empty=form1.empty;
	temp.FileName=form1.FileName;
	temp["description"]=form1["description"];
	temp.FormTitle=form1.FormTitle;
	temp.BndSrv=form1.BndSrv;
	temp.csslink=window.parent[1].document.all.csslink.href;
}


/*
 * do the same job as the unselect function of the tablearea.js
*/
function unselect(){
var cellpointer=window.parent[0].document.all.tempcell;

	if (cellpointer.cellstart==null || cellpointer.cellfinish==null || cellpointer.cellstart.parentElement==undefined)
	return;

	row_start=  cellpointer.cellstart.parentElement.rowIndex;
	col_start=  cellpointer.cellstart.cellIndex;
	row_finish= cellpointer.cellfinish.parentElement.rowIndex;
	col_finish= cellpointer.cellfinish.cellIndex;

	var pretable=cellpointer.cellstart.parentElement.parentElement.parentElement;

	bigrow=(row_finish>row_start?row_finish:row_start);
	smallrow=(row_finish<row_start?row_finish:row_start);
	bigcolumn=(col_finish>col_start?col_finish:col_start);
	smallcolumn=(col_finish<col_start?col_finish:col_start);

	totalcol=bigcolumn-smallcolumn+1;

 	for (x=0,i=smallrow;i<=bigrow;x++,i++){
		pretable.rows(i).cells(smallcolumn).style.cssText=cellpointer.oldstyle[totalcol*x];
		pretable.rows(i).cells(bigcolumn).style.cssText=cellpointer.oldstyle[totalcol*x+totalcol-1];
	}

	for (x=0,i=smallcolumn;i<=bigcolumn;x++,i++){
		pretable.rows(smallrow).cells(i).style.cssText=cellpointer.oldstyle[x];
		pretable.rows(bigrow).cells(i).style.cssText=cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x];
	}
}



function doLoadDesign(){
//  var indHtml = -1;
var doc = window.parent[1].document;
	if (doc.body.id == 'formbody') {
//    indHtml = getHtmlTagIndex(doc);
//    if (indHtml == -1) { return; }
//esV3edit    doc.body.contentEditable = true;
    doc.body.innerHTML = document.all.tmpHTML.innerHTML;
//ef    window.parent[1].document.body.innerHTML = document.all.tmpHTML.innerHTML;
    return;
  } else {
    window.setTimeout("doLoadDesign();", 100);
  }
}


/*
 * save the content of the HTML mode and switches to the design mode by loading the tablearea.htm page
*/
function design(){
	//save();
	checkAddSecurityToken();
window.parent[1].location.href=window.__ESSecurity.addSecurityToken("ShowPage?UseFM=YES&Template=DesignConsole/tablearea");
document.all.tmpHTML.innerHTML = window.parent[1].document.all.htmltext.innerText;
doLoadDesign();
reactivatemenu();
/*
/////
reactivate(window.parent[0].document.all["alignleft_img"]);
reactivate(window.parent[0].document.all["aligncenter_img"]);
reactivate(window.parent[0].document.all["alignright_img"]);
reactivate(window.parent[0].document.all["bold_img"]);
reactivate(window.parent[0].document.all["italic_img"]);
reactivate(window.parent[0].document.all["underline_img"]);
reactivate(window.parent[0].document.all["indent_img"]);
reactivate(window.parent[0].document.all["outdent_img"]);
reactivate(window.parent[0].document.all["font_img"]);
reactivate(window.parent[0].document.all["fontsize_img"]);
reactivate(window.parent[0].document.all["backcolor_img"]);
reactivate(window.parent[0].document.all["fontfrontcol_img"]);
reactivate(window.parent[0].document.all["fontbackcol_img"]);
reactivate(window.parent[0].document.all["numbering_img"]);
reactivate(window.parent[0].document.all["dots_img"]);
reactivate(window.parent[0].document.all["horizontal_img"]);

*/

if (undo_state==1) reactivate(window.parent[0].document.all["undo_img"]);
if (undo_state==2) reactivate(window.parent[0].document.all["redo_img"]);
}


/*
 * this function make changes to the content of tmpHTML object that contains the HTML code
 * it restores the nothing class where it is needed
*/
function save(){

temp=document.all.tmpHTML;
if (oldselect==2)
	temp.innerHTML=window.parent.frames[1].document.all["htmltext"].innerText;

tabcollec=temp.all.tags("TABLE");
for (i=0;i<tabcollec.length;i++)
	if (tabcollec[i].border<1){
		if (tabcollec[i].className=="")
			tabcollec[i].className="nothing";
		for (j=0;j<tabcollec[i].cells.length;j++)
			if (tabcollec[i].cells(j).className=="")
		tabcollec[i].cells(j).className="nothing";
	}

	Dcollec=temp.all.tags("DIV");
	for (i=0;i<Dcollec.length;i++)
		if (Dcollec[i].type=="wordpro")
    		Dcollec[i].children(1).contentEditable="false";
}


/*
 * same as deactivate function of the menubar.js and tablearea.js
*/
function deactivate(imageId){
	if (imageId == undefined ) {return;}
	if(imageId.onclick!="donothing"){
		imageId.style.cssText="filter:Alpha(Opacity=30)";
		imageId.style.borderStyle="solid";
		imageId.style.borderWidth=1;
		imageId.style.borderColor="#c6c3c6";
		imageId.oldonclick=imageId.onclick;
		imageId.oldonmouseover=imageId.onmouseover;
		imageId.oldonmouseup=imageId.onmouseup;
		imageId.oldonmousedown=imageId.onmousedown;
		imageId.onclick="donothing";
		imageId.onmouseover="donothing";
		imageId.onmouseup="donothing";
		imageId.onmousedown="donothing";
	}
}


/*
 * same as reactivate function of the menubar.js and tablearea.js
*/
function reactivate(imageId){
	if (imageId == undefined ) {return;}

	imageId.style.cssText="";
	imageId.style.borderStyle="solid";
	imageId.style.borderWidth=1;
	imageId.style.borderColor="#c6c3c6";
	if (imageId.oldonclick!=undefined) imageId.onclick=imageId.oldonclick;
	if (imageId.oldonmouseover!=undefined) imageId.onmouseover=imageId.oldonmouseover;
	if (imageId.oldonmouseup!=undefined) imageId.onmouseup=imageId.oldonmouseup;
	if (imageId.oldonmousedown!=undefined) imageId.onmousedown=imageId.oldonmousedown;
}


/*
 * loads the HTML code from the design mode to be used by the preview page
 * and then load the preview.htm page
*/
function preview(){

	if (oldselect==2)
	    temp.innerHTML=window.parent.frames[1].document.all["htmltext"].innerText;
	else
	    loadhtml();

	if (oldselect==1){  //saving the status of the undo/redo buttons
		undo_state=0;
		if(window.parent[0].document.all["undo_img"].onclick!="donothing") undo_state=1;
		if(window.parent[0].document.all["redo_img"].onclick!="donothing") undo_state=2;
	}
	deactivatemenu();
	checkAddSecurityToken();
	window.parent.frames(1).location.href=window.__ESSecurity.addSecurityToken("ShowPage?UseFM=YES&Template=DesignConsole/preview");
}


/*
 * same as deactivatemenu function of the menubar.js and tablearea.js
*/
function deactivatemenu(){

    deactivate(window.parent[0].document.all["save_img"]);
    deactivate(window.parent[0].document.all["formprop_img"]);
    deactivate(window.parent[0].document.all["preview_img"]);
    deactivate(window.parent[0].document.all["addtable_img"]);
    deactivate(window.parent[0].document.all["inserttable_img"]);
//esV3    deactivate(window.parent[0].document.all["object_img"]);
    deactivate(window.parent[0].document.all["deletetable_img"]);
    deactivate(window.parent[0].document.all["tableprop_img"]);
//esV3    deactivate(window.parent[0].document.all["repeatrow_img"]);
    deactivate(window.parent[0].document.all["addrow_img"]);
    deactivate(window.parent[0].document.all["insertrow_img"]);
    deactivate(window.parent[0].document.all["deleterow_img"]);
    deactivate(window.parent[0].document.all["addcol_img"]);
    deactivate(window.parent[0].document.all["insertcol_img"]);
    deactivate(window.parent[0].document.all["deletecol_img"]);
    deactivate(window.parent[0].document.all["cellprop_img"]);
    deactivate(window.parent[0].document.all["selectColor_img"]);
	//deactivate(window.parent[0].document.all["clearcell_img"]);
    deactivate(window.parent[0].document.all["cut_img"]);
    deactivate(window.parent[0].document.all["copy_img"]);
    deactivate(window.parent[0].document.all["paste_img"]);
    deactivate(window.parent[0].document.all["undo_img"]);
    deactivate(window.parent[0].document.all["redo_img"]);
    
    deactivate(window.parent[0].document.all["alignleft_img"]);
    deactivate(window.parent[0].document.all["aligncenter_img"]);
    deactivate(window.parent[0].document.all["alignright_img"]);
    deactivate(window.parent[0].document.all["bold_img"]);
    deactivate(window.parent[0].document.all["italic_img"]);
    deactivate(window.parent[0].document.all["underline_img"]);
    deactivate(window.parent[0].document.all["indent_img"]);
    deactivate(window.parent[0].document.all["outdent_img"]);
    deactivate(window.parent[0].document.all["font_img"]);
    deactivate(window.parent[0].document.all["fontsize_img"]);
    deactivate(window.parent[0].document.all["backcolor_img"]);
    deactivate(window.parent[0].document.all["fontfrontcol_img"]);
    deactivate(window.parent[0].document.all["fontbackcol_img"]);
    deactivate(window.parent[0].document.all["numbering_img"]);
    deactivate(window.parent[0].document.all["dots_img"]);
    deactivate(window.parent[0].document.all["horizontal_img"]);
}


// ----------------------//
//     HCL 03/09/2001    //
// ----------------------//
function reactivatemenu(){

	reactivate(window.parent[0].document.all["save_img"]);
	reactivate(window.parent[0].document.all["formprop_img"]);
    reactivate(window.parent[0].document.all["preview_img"]);
	reactivate(window.parent[0].document.all["addtable_img"]);
	reactivate(window.parent[0].document.all["inserttable_img"]);
//esV3	reactivate(window.parent[0].document.all["object_img"]);
	reactivate(window.parent[0].document.all["deletetable_img"]);
	reactivate(window.parent[0].document.all["tableprop_img"]);
//esV3	reactivate(window.parent[0].document.all["repeatrow_img"]);
	reactivate(window.parent[0].document.all["addrow_img"]);
	reactivate(window.parent[0].document.all["insertrow_img"]);
	reactivate(window.parent[0].document.all["deleterow_img"]);
	reactivate(window.parent[0].document.all["addcol_img"]);
	reactivate(window.parent[0].document.all["insertcol_img"]);
	reactivate(window.parent[0].document.all["deletecol_img"]);
	reactivate(window.parent[0].document.all["cellprop_img"]);
	reactivate(window.parent[0].document.all["selectColor_img"]);
	//reactivate(window.parent[0].document.all["clearcell_img"]);
	reactivate(window.parent[0].document.all["cut_img"]);
	reactivate(window.parent[0].document.all["copy_img"]);
	reactivate(window.parent[0].document.all["paste_img"]);
	reactivate(window.parent[0].document.all["undo_img"]);
	reactivate(window.parent[0].document.all["redo_img"]);

	reactivate(window.parent[0].document.all["alignleft_img"]);
	reactivate(window.parent[0].document.all["aligncenter_img"]);
	reactivate(window.parent[0].document.all["alignright_img"]);
	reactivate(window.parent[0].document.all["bold_img"]);
	reactivate(window.parent[0].document.all["italic_img"]);
	reactivate(window.parent[0].document.all["underline_img"]);
	reactivate(window.parent[0].document.all["indent_img"]);
	reactivate(window.parent[0].document.all["outdent_img"]);
	reactivate(window.parent[0].document.all["font_img"]);
	reactivate(window.parent[0].document.all["fontsize_img"]);
	reactivate(window.parent[0].document.all["backcolor_img"]);
	reactivate(window.parent[0].document.all["fontfrontcol_img"]);
	reactivate(window.parent[0].document.all["fontbackcol_img"]);
	reactivate(window.parent[0].document.all["numbering_img"]);
	reactivate(window.parent[0].document.all["dots_img"]);
	reactivate(window.parent[0].document.all["horizontal_img"]);

}




/*
function getHtmlTagIndex(var doc)
{
  var indHtml = -1;
  for (var i = 0; i <  doc.all.length; i++) {
    if (doc.all[i].tagName == 'HTML') {
      indHtml = i;
      break;
    }
  }
  return indHtml;
}
*/

/*============================================================
Script:    Basic No-Right-Click Script
Functions: Blocks right-click on mouse and shows alert box
Browsers:  NS & IE 4.0 & later; degrades gracefully
Author:    etLux
============================================================*/
// (C) 2000 www.CodeLifter.com
// http://www.codelifter.com
// Free for all users, but leave in this  header

// Set the message for the alert box
am = "This function is disabled !";
// ===========================
bV  = parseInt(navigator.appVersion)
bNS = navigator.appName=="Netscape"
bIE = navigator.appName=="Microsoft Internet Explorer"
function nrc(e) {
   if (bNS && e.which > 1){
      alert(am)
      return false
   } else if (bIE && (event.button >1)) {
     alert(am)
     return false;
   }
}
document.onmousedown = nrc;
if (document.layers) window.captureEvents(Event.MOUSEDOWN);
if (bNS && bV<5) window.onmousedown = nrc;
//============================================================
