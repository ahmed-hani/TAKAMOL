
var moused=0;
var flag2=1;
var flag3=1;  // these 2 flags are used to syncronise between the onmouseclick and the onselectstart event
var dragflag=0;


function doLoad(){
  var doc = window.parent.frames['tablearea'].document;
  doc.onclick = doMouseclick;
  doc.onmouseover = doMouseOver;
  doc.onselectstart = doSelectStart;
  doc.onmousedown=setmousedown;
  doc.onmouseup=setmouseup;

  deactivatemenu
  deactivatemenu2

}

/*
 * function bounded to the onmouseclick event.
 * Checks where the user has clicked in the document and places the cursor in the appropiate place.
 *
*/

function doMouseclick()
{
  var doc = window.parent.frames['tablearea'].document
	doc.parentWindow.event.cancelBubble = true;
	
	window.parent[0].document.all.subtable.style.visibility="hidden";
	window.parent[0].document.all.tabledesign.style.visibility="hidden";
	
var cellpointer=window.parent[0].document.all.tempcell;
	
if (flag2==1)
{
	unselect();
  cellpointer.cellstart=null;
	cellpointer.cellfinish=null;
	
	
element=getactiveelement();
	if (element!=null && (element.tagName=="BODY" || element.tagName=="FORM"))
	    {
		   	var rng = doc.body.createTextRange( );
        rng.move("character");
        rng.select();
			}
			
}

if(flag3==1)
 flag2=1; 
 
}

/*
 * bounded to the ondblclick event.
 * launches the Property dialogBox
*/


function doMouseDblclick()
{
  var vElem;

 vElem = GetElement(window.parent.frames['tablearea'].document.parentWindow.event.srcElement);
  
	if (vElem!=null)
	properties(vElem)
}

/*
 * bounded to the selectstart event
 * checks if  the element in question is a TD element and calls the selectionstart function
*/

function doSelectStart()
{
  var vElem;
  var doc = window.parent.frames['tablearea'].document;
  doc.parentWindow.event.cancelBubble = true;
  vElem = GetElement(doc.parentWindow.event.srcElement);
  
	if (vElem!=null)
	selectionstart(vElem)
}


/*
 * bounded to the onmouseover event.
 * searches for the TD element that is below the srcElement and that is also in the table 
 * of the TD element that launches the selectStart event.
 * it is needed for the multiple selection.
*/


function doMouseOver(){
 	if (flag2==0){
	    var vElem=null;
	    curtable=window.parent.frames['tablearea'].document.parentWindow.event.srcElement;
			do
			{   vElem = GetElement(curtable);
					if (vElem==null)
					break;
					curtable=vElem.parentElement.parentElement.parentElement;
			}	while (curtable.flag==0)
	}	
	if (vElem!=null){
        selectionfinish(vElem)
    }
}



/*
 * this function returns the element that is below the active cursor.
*/
function getactiveelement(){
    var sel = window.parent.frames['tablearea'].document.selection;
    var rng = sel.createRange();
    if (sel.type!="Control"){
        rng.expand("character");
        el = rng.parentElement();
    }else{
        el=rng.item(0);
    }
    return el;
}



/*
 * this functions is called to get a cell element that is present under an specific object
 * returns a reference to the cell element of type TD or TH 
*/
function GetElement(vSrc){
    while (vSrc!=null && vSrc.tagName!="TD" && vSrc.tagName!="TH"){
        vSrc = vSrc.parentElement;
    }
    return vSrc;
}



/*
 * this function is responsible for unselecting the multipe cell selection
 * It restores the style of each cell that was saved in the oldstyle array that is present in the tempcell
 * tempcell is a hidden element of type input present in the tablearea.htm
*/
function unselect(){
    var cellpointer=window.parent[0].document.all.tempcell;
    if (cellpointer.cellfinish==null || cellpointer.cellstart==null || cellpointer.cellstart.parentElement==undefined){
        return;
    }			 
    row_start=  cellpointer.cellstart.parentElement.rowIndex;
    col_start=  cellpointer.cellstart.cellIndex;
    row_finish= cellpointer.cellfinish.parentElement.rowIndex;
    col_finish= cellpointer.cellfinish.cellIndex;
	 
    var pretable=cellpointer.cellstart.parentElement.parentElement.parentElement;
    if (pretable==null){
        return;
    }
			 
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
    cellpointer.oldstyle=new Array();
}



/*
 * this function was previously used to select one element.
 * it is now called from the selectstart function and accept a cell element as an argument
 * it is present for the simple reason that the program will have bug without it
*/
function selectcell(curcell){
    if (curcell.tagName != 'TD') {return;}
    if(flag2==1){
    	var cellpointer=window.parent[0].document.all.tempcell;
        if (cellpointer.cellstart!=null && cellpointer.cellstart!="null" && cellpointer.cellfinish!="null"){
            unselect();
        }

        cellpointer.oldstyle=new Array();
        var curtable=curcell.parentElement.parentElement.parentElement;
        row=  curcell.parentElement.rowIndex;
        col=  curcell.cellIndex;
        totalcol=curtable.rows(0).cells.length;
	 
    	cellpointer.oldstyle[0]=curcell.style.cssText;
        cellpointer.cellstart=curcell;
        cellpointer.cellfinish=null;
    }
    if(flag3==1){
        flag2=1;
    }
}



/*
 * a function that is responsible to launch the properties dialog box
*/
function properties(curcell){
    window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/properties",window.self, "dialogWidth: 230px; dialogHeight: 400px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}


/*
 * an empty function that is used to resolve bugs
 * NOT USED ANYMORE. it can be removed
*/
function donothing(){
}


/* 
 * cell: is a cell reference
 * this function is the first function called when the user begins a multiple selection  
 * it first select the first cell by calling the selectcell function and then set the 
 * the flag of the table in question to 1 so that we can know later in wich table we are working
*/
function selectionstart(cell){
    var curtable=cell.parentElement.parentElement.parentElement;
    if (cell.tagName != 'TD') { return; }
    curtable.flag=1;
    flag2=1;
    selectcell(cell);
    flag2=0;
    flag3=0;
}



/*
 * this function finishes the multiple selection it is primarly called by the onmouseover event 
 * it accept as argument the end cell
 * it draws the red border for the selected cells and saves their styles in the oldstyle array  
*/
function selectionfinish(cell){
    window.parent.frames['tablearea'].document.execCommand("Unselect");
    var curtable=cell.parentElement.parentElement.parentElement;
 
    if (moused==1 && curtable.flag==1){
        var cellpointer=window.parent[0].document.all.tempcell;
        if (cellpointer.cellstart!=null && cellpointer.cellstart!="null"){
            unselect();
        }
    
    	cellpointer.oldstyle=new Array();
    	row_start=  cellpointer.cellstart.parentElement.rowIndex;
    	col_start=  cellpointer.cellstart.cellIndex;
    	row_finish= cell.parentElement.rowIndex;
        col_finish= cell.cellIndex;
    		
        bigrow=(row_finish>row_start?row_finish:row_start);
        smallrow=(row_finish<row_start?row_finish:row_start);
        bigcolumn=(col_finish>col_start?col_finish:col_start);
        smallcolumn=(col_finish<col_start?col_finish:col_start);
        totalcol=bigcolumn-smallcolumn+1;
        
        cellpointer.oldstyle=new Array();
	 
		for (x=0,i=smallrow;i<=bigrow;x++,i++){		
		  	if(cellpointer.oldstyle[totalcol*x]==undefined){
                cellpointer.oldstyle[totalcol*x]=curtable.rows(i).cells(smallcolumn).style.cssText;
            }
				
            if (curtable.rows(i).cells(smallcolumn).style.borderLeftWidth==null || curtable.rows(i).cells(smallcolumn).style.borderLeftWidth=="0px"){
                curtable.rows(i).cells(smallcolumn).style.borderLeftWidth=1;
            }
            curtable.rows(i).cells(smallcolumn).style.borderLeftColor="red";
            curtable.rows(i).cells(smallcolumn).style.borderLeftStyle="solid";
				
            if(cellpointer.oldstyle[totalcol*x+totalcol-1]==undefined){
                cellpointer.oldstyle[totalcol*x+totalcol-1]=curtable.rows(i).cells(bigcolumn).style.cssText;
            }
								
            if (curtable.rows(i).cells(bigcolumn).style.borderRightWidth==null || curtable.rows(i).cells(bigcolumn).style.borderRightWidth=="0px"){
                curtable.rows(i).cells(bigcolumn).style.borderRightWidth=1;
            }
            curtable.rows(i).cells(bigcolumn).style.borderRightColor="red";
            curtable.rows(i).cells(bigcolumn).style.borderRightStyle="solid";
		}	
		
		for (x=0,i=smallcolumn;i<=bigcolumn;x++,i++){
				
    		if(cellpointer.oldstyle[x]==undefined){
                cellpointer.oldstyle[x]=curtable.rows(smallrow).cells(i).style.cssText;
            }
				
            if (curtable.rows(smallrow).cells(i).style.borderTopWidth==null || curtable.rows(smallrow).cells(i).style.borderTopWidth=="0px"){
                curtable.rows(smallrow).cells(i).style.borderTopWidth=1;
            }
            
            curtable.rows(smallrow).cells(i).style.borderTopColor="red";
            curtable.rows(smallrow).cells(i).style.borderTopStyle="solid";
		
            if(cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x]==undefined){
                cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x]=curtable.rows(bigrow).cells(i).style.cssText;
            }
			
            if (curtable.rows(bigrow).cells(i).style.borderBottomWidth==null || curtable.rows(bigrow).cells(i).style.borderBottomWidth=="0px"){
                curtable.rows(bigrow).cells(i).style.borderBottomWidth=1;
            }
        
            curtable.rows(bigrow).cells(i).style.borderBottomColor="red";
            curtable.rows(bigrow).cells(i).style.borderBottomStyle="solid";
		}	
        cellpointer.cellfinish=cell;
    }
}


/*
 * this function is bounded to the onmousedown and is used to set the moused flag for later use
*/
function setmousedown(){
    moused=1;
}


/*
 * this function is bounded to the onmouseup event and it clears the moused flag 
 * it also clears the flag of the table that have been set by the functions of the multiple selection
*/
function setmouseup(){
    flag3=1;
    var doc = window.parent[0].document;
    if(doc.all.tempcell.cellstart!=null && doc.all.tempcell.cellstart!="null" && doc.all.tempcell.cellstart.parentElement!=undefined){
        var curtable=doc.all.tempcell.cellstart.parentElement.parentElement.parentElement;
        curtable.flag=0;
    }
    moused=0;
}


/*
 * this function is bounded to the onload event.
 * it initialize some attributes and loads the content of the page from the bottombar
 * this way we can navigate from design to preview freely.
*/
function loadvalue(){
    var doc = window.parent[0].document;
    var cellpointer=doc.all.tempcell;
    cellpointer.cellstart=null;
    cellpointer.cellfinish=null;
    cellpointer.oldstyle=new Array();
    doc.body.innerHTML=window.parent[2].document.all.tmpHTML.innerHTML;
    reactivatemenu();
    saveformprop();
    var rng = window.parent[1].document.body.createTextRange( );
    rng.move("character")
    rng.select();
}



/*
 * this function activate a single button in the menu bar
 * it accept the ID of the button in question
*/
function reactivate(imageId){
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
 * this function retreives the page properties like FILENAME, PAGETITLE from the bottombar
 * and saves them in the design mode.
*/
function saveformprop(){
    var doc = window.parent.frames['tablearea'].document;
    temp=window.parent[2].document.all.tmpHTML;
    var form1=document.forms[0];
 
    form1.empty=0;
    if (temp.FileName!=undefined && temp.FileName!="undefined"){
        form1.FileName=temp.FileName;
    }

    if (temp["description"]!=undefined && temp["description"]!="undefined"){
        form1["description"]=temp["description"];
    }

    if (temp.FormTitle!=undefined && temp.FormTitle!="undefined"){
        form1.FormTitle=temp.FormTitle;
    }

    if (temp.BndSrv!=undefined && temp.BndSrv!="undefined"){
        form1.BndSrv=temp.BndSrv;
    }
					 
	if (temp.csslink!=undefined && temp.csslink!="undefined"){
        doc.all.csslink.href=temp.csslink;
    }
}


/*
 * this function deactivate a single button in the menu bar
 * it accept the ID of the button in question
*/
function deactivate(imageId){
    if (imageId != undefined){
        if(imageId.onclick!="donothing" ){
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
}


/*
 * this function activate the menubar according to the content of the page.
 * it is called when the page loads or when the user was in another mode (preview or HTML)
 * and returned to the design mode.
*/
function reactivatemenu(){
var doc = window.parent.frames['tablearea'].document; 

reactivate(window.parent[0].document.all["save_img"]);
reactivate(window.parent[0].document.all["formprop_img"]);
reactivate(window.parent[0].document.all["preview_img"]);
reactivate(window.parent[0].document.all["addtable_img"]);
//esV3 reactivate(window.parent[0].document.all["object_img"]);

tables= doc.all.tags("TABLE");
//alert(tables.length); //HCL
    if (tables.length != 0){
        //reactivate(window.parent[0].document.all["inserttable_img"]);
        reactivate(window.parent[0].document.all["deletetable_img"]);
        reactivate(window.parent[0].document.all["tableprop_img"]);
        //esV3 reactivate(window.parent[0].document.all["repeatrow_img"]);
        reactivate(window.parent[0].document.all["addrow_img"]);
        reactivate(window.parent[0].document.all["insertrow_img"]);
        reactivate(window.parent[0].document.all["deleterow_img"]);
        reactivate(window.parent[0].document.all["addcol_img"]);
        reactivate(window.parent[0].document.all["insertcol_img"]);
        reactivate(window.parent[0].document.all["deletecol_img"]);
        reactivate(window.parent[0].document.all["cellprop_img"]);
        reactivate(window.parent[0].document.all["selectColor_img"]); //HCL
        reactivate(window.parent[0].document.all["clearcell_img"]);
        reactivate(window.parent[0].document.all["cut_img"]);
        reactivate(window.parent[0].document.all["copy_img"]);
        if (window.parent[0].document.all.clipboard.innerHTML!=""){ reactivate(window.parent[0].document.all["paste_img"]); }
    }
}



/*
 * this function deactivate the menubar according to the content of the page.
 * it is called when the page loads or when the user was in another mode (preview or HTML)
 * and returned to the design mode.
*/
function deactivatemenu(){
    //deactivate(window.parent[0].document.all["save_img"]); //HCL
    //deactivate(window.parent[0].document.all["formprop_img"]); //HCL
    deactivate(window.parent[0].document.all["addtable_img"]);
    //deactivate(window.parent[0].document.all["inserttable_img"]);
    //esV3 deactivate(window.parent[0].document.all["object_img"]);
    
    //deactivate(window.parent[0].document.all["inserttablcell_img"]);
    deactivate(window.parent[0].document.all["deletetable_img"]);
    deactivate(window.parent[0].document.all["tableprop_img"]);
    //esV3 deactivate(window.parent[0].document.all["repeatrow_img"]);
    deactivate(window.parent[0].document.all["addrow_img"]);
    deactivate(window.parent[0].document.all["insertrow_img"]);
    deactivate(window.parent[0].document.all["deleterow_img"]);
    deactivate(window.parent[0].document.all["addcol_img"]);
    deactivate(window.parent[0].document.all["insertcol_img"]);
    deactivate(window.parent[0].document.all["deletecol_img"]);
    deactivate(window.parent[0].document.all["selectColor_img"]); //HCL
    deactivate(window.parent[0].document.all["cellprop_img"]);
    deactivate(window.parent[0].document.all["clearcell_img"]);
    deactivate(window.parent[0].document.all["cut_img"]);
    deactivate(window.parent[0].document.all["copy_img"]);
    deactivate(window.parent[0].document.all["paste_img"]);
    deactivate(window.parent[0].document.all["undo_img"]);
    deactivate(window.parent[0].document.all["redo_img"]);
}


//------------------------------------------------------------//
//--- Ajout modification du fichier par HCL Septembre 2001 ---//
//------------------------------------------------------------//


//--------------------------------//
//-- Reactivate the second menu --//  
//--------------------------------//
function reactivatemenu2(){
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


//---------------------------------//
//-- Desactivate the second menu --//  
//---------------------------------//
function deactivatemenu2(){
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


// HCL 09/2001
doLoad();
