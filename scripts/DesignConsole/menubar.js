/*
<!-- Version : $Revision$ -->
*/

var oPopup=window.createPopup();
var font_or_back_color=0;

//HCL 04/09/2001
var vTop = 0;
var vLeft = 0;

tableid=0;

var subtab_flag=0;
var subtab_tmp=0;
var tagid=new Array();
var attr=new Array();
var range;
var acflag=0;

//HCL 09/2001
  var doc = window.parent.frames['tablearea'].document;
//esV3  if (doc.body != undefined) {  doc.body.contentEditable = true; }

/*
 * this function returns the element that is below the active cursor.
*/
function getactiveelement(){
    if (event != null && event.srcElement.id == 'edit_img') { return; }
    var sel = window.parent[1].document.selection;
    var rng = sel.createRange();
    if (sel.type!="Control"){
        rng.expand("character");
        el = rng.parentElement();
    }else{
        el=rng.item(0);
    }
    parente=Getparent(el);
    if (parente.id!="menubar" && parente.id!="bottombar"){
    	  return el;
    }else{
        return null;
    }

}


/*
 * this function is bounded the onmousedown event it gets the actual selection of the tablearea frame
 * to restore it later
*/
function getactiverange(){

    if (event != null && event.srcElement.id == 'edit_img') { return; }
    el=window.event.srcElement;
    if(el.name=="rows" || el.name=="columns"){
        acflag=1;
        return;
    }else if (document.all.tabledesign.style.visibility!="hidden" && acflag==1){
        acflag=0;
        return;
    }else{
        acflag=0;
    }

    try {
        var sel = window.parent[1].document.selection;
        range = sel.createRange();
    }catch (e) {
        return; 
    }
}


/*
 * this function is bounded the onmousedup event it restores the active selection of the tablearea frame
 * this selection is provided by the getactiverange() function
*/
function setactiverange(){
    el=window.event.srcElement;
    if(el.name=="rows" || el.name=="columns"){  return; }
    if (range != undefined) { range.select(); }
}


/*
 * returns the parent element
 */
function Getparent(vSrc){
    while (vSrc.tagName!="BODY"){
        vSrc = vSrc.parentElement;
    }
    return vSrc;
}


/*
 * The onload function. Makes all the unneeded pictures grayed.
 *
 */
function loadvalue(){
    var vImg = document.all.tags("IMG");
	for (var i=0; i<vImg.length; i++){
        vImg[i].style.borderWidth=1;
    	vImg[i].style.borderStyle="solid";
    	vImg[i].style.borderColor="#c6c3c6";
	}

    /////////////////// deactivation of certain images and commands
    //deactivate(document.all["inserttable_img"]);
    deactivate(document.all["deletetable_img"]);
    deactivate(document.all["tableprop_img"]);
//esV3    deactivate(document.all["repeatrow_img"]);
    deactivate(document.all["addrow_img"]);
    deactivate(document.all["insertrow_img"]);
    deactivate(document.all["deleterow_img"]);
    deactivate(document.all["addcol_img"]);
    deactivate(document.all["insertcol_img"]);
    deactivate(document.all["deletecol_img"]);
    deactivate(document.all["cellprop_img"]);
    //deactivate(document.all["clearcell_img"]);
    deactivate(document.all["cut_img"]);
    deactivate(document.all["copy_img"]);
    deactivate(document.all["paste_img"]);
    deactivate(document.all["undo_img"]);
    deactivate(document.all["redo_img"]);

    ////////////////////// Tag with ids used for copy and paste////////
    tagid[0]="INPUT";
    tagid[1]="BUTTON";
    tagid[2]="TEXTAREA";
    tagid[3]="SELECT";
    tagid[4]="H1";
    tagid[5]="H2";
    tagid[6]="H3";
    tagid[7]="H4";
    tagid[8]="H5";
    tagid[9]="H6";
    tagid[10]="LABEL";
    
    attr[0]="width";
    attr[1]="height";
    attr[2]="class";

}


/*
 * makes button appear as clickable when mouse hovers on them
 */
function changestyle(img){
    img.style.borderLeftColor="white";
    img.style.borderTopColor="white";
    img.style.borderRightColor="black";
    img.style.borderBottomColor="black";
}


/*
 * normal look of the button
 */
function changestyleout(img){
    img.style.borderColor="#c6c3c6";
}

/*
 * makes button appear as clicked
 */
function changestyleclick(img){
    img.style.borderLeftColor="black";
    img.style.borderTopColor="black";
    img.style.borderRightColor="white";
    img.style.borderBottomColor="white";
}

/*
 * In the subtable for the graphical selection of the size of the table, colors the selected cells blue
 * and the unselected ones white
 */
function cellmodify(cell){
    row=  cell.parentElement.rowIndex;
    col=  cell.cellIndex;
 	//HCL
	//table=cell.parentElement.parentElement.parentElement;
	if (getTable(cell) == cell ) {
        return;
    }else{
        table = getTable(cell);
    }
	 rows1=table.rows.length;
	 cols1=table.rows(0).cells.length;
	 for (i=0; i<rows1-1;i++)
	 		 for(j=0;j<cols1;j++)
			 			if (i<=row && j<=col)
						     table.rows(i).cells(j).style.backgroundColor="#000084";
						else
						     table.rows(i).cells(j).style.backgroundColor="white";
}


/*
 * Used when the user manually enters the values for the table to be created.
 */
function define_row_col(){
//document.all.tabledesign.style.visibility="hidden";
oPopup.hide();
    switch (subtab_flag) {
        case(1):
            addtable(0,0);
            break;
        case(2):
            insert_table_between(0,0);
            break;
        case(3):
            insert_td_table(0,0);
            break;
    }
}


/*
 * In the subtable for the graphical selection of the size of the table, deduces the size
 * of the table to be created from the location of the click
 */
function cellvalue(cell){
//document.all.subtable.style.visibility="hidden";
oPopup.hide();
 if (cell==null){
    subtab_tmp=1;
    document.all.tabledesign.style.top=26;
    switch (subtab_flag){
       case(1):
          document.all.tabledesign.style.left=253;
          break;
        case(2):
          document.all.tabledesign.style.left=278;
          break;
    }
    //document.all.tabledesign.style.visibility="visible";
    oPopupBody=oPopup.document.body;
    oPopupBody.innerHTML=document.all("tabledesign").innerHTML;
    oPopupBody.style.border = "0px black solid";

//HCL 04/09/2001
    oPopup.show(vLeft, vTop, 124, 124);
    return;
 }else{
     row=  cell.parentElement.rowIndex+1;
     col=  cell.cellIndex+1;
 }

 switch (subtab_flag){
    case(1):
		addtable(row,col);
    break;
		case(2):
		insert_table_between(row,col);
    break;
 }
 
}


/*
 * shows the subtable that lets the user graphically determine the size of the table to be created.
 * the position of this subtable varies depending on the calling function.
 */
function showsubtable(obj, flag){
    oPopup.hide();
    //document.all.tabledesign.style.visibility="hidden";
    subtab_flag=flag;
    
    document.all.subtable.style.top=26;
    switch (flag) {
        case(1):
          document.all.subtable.style.left=event.x;
          break;
        case(2):
          document.all.subtable.style.left=event.x;
          break;
     }
    
    
    oPopupBody=oPopup.document.body;
    oPopupBody.innerHTML=document.all("subtable").innerHTML;
    oPopupBody.style.border = "0px black solid";
    
    //HCL 04/09/2001
    vTop = window.screenTop + event.y;
    vLeft =  window.screenLeft + event.x;
    
    // oPopup.show(253,145,70,102);
    //OK oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 70, 102);
    oPopup.show(vLeft, vTop, 70, 102);
    
    //document.all.subtable.style.visibility="visible";
    subtab_tmp=1;
}

/*
 * hides the subtables for the definition of new tables
 */
function hideobjects(){
    var vElem;
    vElem = GetElement(window.event.srcElement);
 	if (subtab_tmp==0 && (vElem==null || (vElem.name!="tabledesign" && vElem.name!="rowcolumn"))){
        document.all.subtable.style.visibility="hidden";
        document.all.tabledesign.style.visibility="hidden";
    }else{
        subtab_tmp=0;
    }
}


/*
 * bubbles up until a table is reached. otherwise null is returned.
 */
function GetElement(vSrc){
    while (vSrc!=null && vSrc.tagName !="TABLE"){
        vSrc = vSrc.parentElement;
    }
    return vSrc;
}

/*
 * bubbles up until a td is reached. otherwise null is returned.
 */
function gettdelement(){
    vSrc=getactiveelement();
	while (vSrc!=null && vSrc.tagName!="TD"){
        vSrc = vSrc.parentElement;
    }
    return vSrc;
}


/*
 * Calls insertrow() to insert a row to the active table. If last=1 add one row to the end of the table.
 * last=0 insert row(s) above selected row(s). last=2 when inserting row because of a paste operation.
 * (in that case undo is already actvated by the paste function)
 */
function insert_row(last){
    if (last!=2){
//230403        activateundo();
    }
    var bigrow,smallrow;
    var cellpointer=window.parent[0].document.all.tempcell;
    var onetdflag=0;

if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
    onetd=gettdelement();
    if (onetd==null)    return;
    onetdflag=1;
    cellpointer.cellstart=onetd;
    cellpointer.cellfinish=onetd;
}

    row_start=  cellpointer.cellstart.parentElement.rowIndex;
	 row_finish= cellpointer.cellfinish.parentElement.rowIndex;

	 if (row_finish>row_start){
    	 bigrow=row_finish;
    	 smallrow=row_start;
    	 cell=cellpointer.cellstart;
	 }else{
    	 bigrow=row_start;
    	 smallrow=row_finish;
    	 cell=cellpointer.cellfinish;
	 }
	 if (last==1 || last==2)
	    insertrow(cell,last);
	 else
	    for (j=smallrow;j<=bigrow;j++)
					 insertrow(cell,last);

	if(onetdflag==1){
        cellpointer.cellstart=null;
        cellpointer.cellfinish=null;
	 }
}


/*
 * Inserts the rows and initializes the cells
 */
function insertrow(cell,last){
var indx;
selcell=cell;
//HCL
//  curtable=selcell.parentElement.parentElement.parentElement;
	if (getTable(selcell) == selcell ) {
	    return;
    }else {
        curtable = getTable(selcell);
    }
    totalcols=curtable.rows(0).cells.length;

	if (last==1 || last==2)
    indx=-1;
     else{
        indx=selcell.parentElement.rowIndex;
     }
    new_row=curtable.insertRow(indx);
    str="&nbsp";
    for (i3=0; i3 < totalcols; i3++){
        new_cell=new_row.insertCell();
        new_cell.innerHTML = str;
        new_cell.className=curtable.className;
    }

}



/*
 * Calls insertcol() to insert a col to the active table. If last=1 add one col to the end of the table.
 * last=0 insert col(s) left of selected col(s). last=2 when inserting col because of a paste operation.
 * (in that case undo is already actvated by the paste function)
 */
function insert_col(last){

var cellpointer=window.parent[0].document.all.tempcell;
var onetdflag=0;

if (last!=2){
//230403 activateundo();
}
if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
    onetd=gettdelement();
    if (onetd==null)
    return;
    onetdflag=1;
    cellpointer.cellstart=onetd;
    cellpointer.cellfinish=onetd;
}
    var cellpointer=window.parent[0].document.all.tempcell;
	 col_start=  cellpointer.cellstart.cellIndex;
	 col_finish= cellpointer.cellfinish.cellIndex;

	 if (col_finish>col_start){
    	 bigcol=col_finish;
    	 smallcol=col_start;
    	 cell=cellpointer.cellstart;
	 }else{
    	 bigcol=col_start;
    	 smallcol=col_finish;
    	 cell=cellpointer.cellfinish;
	 }

	 if (last==1 || last==2)
	    insertcol(cell,last);
	 else
	    for (j=smallcol;j<=bigcol;j++)
					 insertcol(cell,last);

    if(onetdflag==1){
        cellpointer.cellstart=null;
        cellpointer.cellfinish=null;
    }


}



/*
 * Inserts the rows and initialises the cells
 *
 */
function insertcol(cell,last){
    var indx;
    selcell=cell;
//curtable=selcell.parentElement.parentElement.parentElement;
//HCL
	if (getTable(selcell) == selcell ){
        return;
    }else{
        curtable = getTable(selcell);
    }

    totalrows=curtable.rows.length;
    totalcols=curtable.rows(0).cells.length;

    //after last cell in row
    if (last==1 || last==2){
        indx=-1;
    }else{ //get cell nmuber
        indx=selcell.cellIndex;
    }

    for(;indx>=totalcols;){ // get cell position relative to beginning of row
        indx-=totalcols;
    }

    str="&nbsp";

    for(i=0;i<totalrows;i++) //insert a cell in each row
    {
        new_cell=curtable.rows[i].insertCell(indx);
        new_cell.innerHTML = str;
        new_cell.className=curtable.className;
    }
}


/*
 * calls deletecol to delete all selected columns.
 * if all the columns of the table are selected then then delete_table() is called.
 */
function delete_col(){
    var cellpointer=window.parent[0].document.all.tempcell;
    var onetdflag=0;
    if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
        onetd=gettdelement();
        if (onetd==null){
            return;
        }
        onetdflag=1;
        cellpointer.cellstart=onetd;
        cellpointer.cellfinish=onetd;
    }

    col_start=  cellpointer.cellstart.cellIndex;
    col_finish= cellpointer.cellfinish.cellIndex;
    currentrow=cellpointer.cellstart.parentElement;

//	 curtable=cellpointer.cellstart.parentElement.parentElement.parentElement;
//HCL
    if (getTable(cellpointer.cellstart) == cellpointer.cellstart ) {
	  return;
    }else{
        curtable = getTable(cellpointer.cellstart);
    }

	if (col_finish>col_start){
        bigcol=col_finish;
        smallcol=col_start;
    }else{
        bigcol=col_start;
        smallcol=col_finish;
    }

    if (bigcol-smallcol+1>=curtable.rows(0).cells.length){
        if(onetdflag==1){
            cellpointer.cellstart=null;
            cellpointer.cellfinish=null;
        }
        delete_table(curtable.rows(0).cells(0));
        return;
    }else{
        if(onetdflag==1){
            cellpointer.cellstart=null;
            cellpointer.cellfinish=null;
        }
//230403		activateundo();
        if(onetdflag==1){
            cellpointer.cellstart=onetd;
            cellpointer.cellfinish=onetd;
        }
    }
    for (j=bigcol;j>=smallcol;j--){
        deletecol(curtable.rows(0).cells(j));
    }
    totalcols=curtable.rows(0).cells.length;
    cellpointer.cellstart=null;
    cellpointer.cellfinish=null;
    if (smallcol<totalcols){
		currentrow.cells(smallcol).click(currentrow.cells(smallcol));
		currentrow.cells(smallcol).click(currentrow.cells(smallcol));
    }else{
		currentrow.cells(smallcol-1).click(currentrow.cells(smallcol-1));
		currentrow.cells(smallcol-1).click(currentrow.cells(smallcol-1));
    }
    if(onetdflag==1){
        cellpointer.cellstart=null;
        cellpointer.cellfinish=null;
    }
}


/*
 * deletes the column to which the cell belongs
 */
function deletecol(cell){
var indx;
var hiddenobj=window.parent[0].document.all.tempcell;
selcell=cell;

//curtable=selcell.parentElement.parentElement.parentElement;
//HCL
    if (getTable(selcell) == selcell ) {
    return;
    }else{
        curtable = getTable(selcell);
    }
    totalrows=curtable.rows.length;
    totalcols=curtable.rows(0).cells.length;
    row_pos=selcell.parentElement.rowIndex;
    cell_pos=selcell.cellIndex;
    var col_pos;
    for (col_pos=cell_pos;col_pos>=totalcols;){ // get cell position relative to beginning of row
        col_pos-=totalcols;
    }
    for(i=0;i<totalrows;i++){ //deletes a cell in each row
        curtable.rows[i].deleteCell(col_pos);
    }
}


/*
 * calls deleterow to delete all selected rows.
 * if all the rows of the table are selected then then delete_table() is called.
 */
function delete_row(){
var cellpointer=window.parent[0].document.all.tempcell;
var onetdflag=0;
if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
    onetd=gettdelement();
    if (onetd==null) { return; }
    onetdflag=1;
    cellpointer.cellstart=onetd;
    cellpointer.cellfinish=onetd;
}
row_start=  cellpointer.cellstart.parentElement.rowIndex;
row_finish= cellpointer.cellfinish.parentElement.rowIndex;
currentcol=cellpointer.cellstart.cellIndex;
//	 curtable=cellpointer.cellstart.parentElement.parentElement.parentElement;
//HCL
    if (getTable(cellpointer.cellstart) == cellpointer.cellstart ) {
        return;
    }else{
        curtable = getTable(cellpointer.cellstart);
    }

	if (row_finish>row_start){
        bigrow=row_finish;
        smallrow=row_start;
    }else{
        bigrow=row_start;
        smallrow=row_finish;
	}
    if (bigrow-smallrow+1>=curtable.rows.length){
        delete_table(curtable.rows(0).cells(0))
        if(onetdflag==1){
            cellpointer.cellstart=null;
            cellpointer.cellfinish=null;
        }
		return;
	}else{
//230403		activateundo();
    }

    for (j=bigrow;j>=smallrow;j--){
        deleterow(curtable.rows(j).cells(0));
    }
    totalrows=curtable.rows.length;
    cellpointer.cellstart=null;
    cellpointer.cellfinish=null;

    if (smallrow<totalrows){
		curtable.rows(smallrow).cells(currentcol).click(curtable.rows(smallrow).cells(currentcol));
		curtable.rows(smallrow).cells(currentcol).click(curtable.rows(smallrow).cells(currentcol));
    }else{
		curtable.rows(smallrow-1).cells(currentcol).click(curtable.rows(smallrow-1).cells(currentcol));
		curtable.rows(smallrow-1).cells(currentcol).click(curtable.rows(smallrow-1).cells(currentcol));
    }
    if(onetdflag==1){
        cellpointer.cellstart=null;
        cellpointer.cellfinish=null;
    }
}



/*
 * deletes the row to which the cell belongs
 */
function deleterow(cell){
selcell=cell;
row_pos=selcell.parentElement.rowIndex;
//curtable=selcell.parentElement.parentElement.parentElement;
//HCL
	 if (getTable(selcell) == selcell ) {
	  return;}
		else {
		curtable = getTable(selcell);
		}

curtable.deleteRow(row_pos);
}

/*
 * When enter is pressed while the user is in the Define Rows and Columns windows when creating a table,
 * the OK button is clicked.
 */
function validateaction(){
if (window.event.keyCode==13)
  if (window.event.srcElement!="undefined" && (window.event.srcElement.name=="columns" || window.event.srcElement.name=="rows"))
	  document.all.ok.click();

}

/*
 * Deletes all objects and resets the style in the selected cell(s)
 */
function clearcell(){
//230403 activateundo();
// HCL modifier 09/2001
// ne fonctionne pas. (n'a pas d'utilité.)
selcell=event.srcElement.parentElement;
return;
//alert(event.srcElement.parentElement.parentElement.tagName);

var pointer=window.parent[0].document.all.tempcell;
//var curtable=pointer.cellstart.parentElement.parentElement.parentElement;
//HCL
/*
	 if (getTd(pointer.cellstart) == pointer.cellstart ) {
	  return;}
		else {
		var curtable = getTable(pointer.cellstart);
		}
*/

	 if (getTd(event.srcElement) == event.srcElement ) {
	  return;}
		else {
		var curtable = getTable(event.srcElement);
		}

row_start= pointer.cellstart.parentElement.rowIndex;
col_start= pointer.cellstart.cellIndex;
row_finish=pointer.cellfinish.parentElement.rowIndex;
col_finish=pointer.cellfinish.cellIndex;

bigrow=(row_finish>row_start?row_finish:row_start);
smallrow=(row_finish<row_start?row_finish:row_start);
bigcolumn=(col_finish>col_start?col_finish:col_start);
smallcolumn=(col_finish<col_start?col_finish:col_start);

for (i=smallrow;i<=bigrow;i++){
    for (j=smallcolumn;j<=bigcolumn;j++){
        selcell=curtable.rows(i).cells(j);
        selcell.style.cssText="";
        selcell.innerHTML="&nbsp";
    }
}
selectcell_again();

}

/*
 * calls create_table then inserts the produced "tablestr"
 * rem:buttons relating to tables functions are activated.
 */
function addtable(rows,columns){
    var cellpointer=window.parent[0].document.all.tempcell;
//230403	activateundo();
	tablestr=create_table(rows,columns);
	tablename="table" + tableid;
	range.select();
	if (cellpointer.cellstart==null && cellpointer.cellfinish==null){
        act=getactiveelement()
			if (act==null || act.tagName=="INPUT" || act.tagName=="SELECT" || act.tagName=="TEXTAREA" || act.tagName=="BUTTON")
			  return;
			else
		    range.pasteHTML(tablestr);
	 }else
	cellpointer.cellstart.innerHTML=tablestr;

	window.parent[1].document.all[tablename].flag=0;
	tableid++;
	//activation (or reactivation) of certain images and commands
    
    //reactivate(document.all["inserttable_img"]);
    reactivate(document.all["deletetable_img"]);
    reactivate(document.all["tableprop_img"]);
//esV3    reactivate(document.all["repeatrow_img"]);
    reactivate(document.all["addrow_img"]);
    reactivate(document.all["insertrow_img"]);
    reactivate(document.all["deleterow_img"]);
    reactivate(document.all["addcol_img"]);
    reactivate(document.all["insertcol_img"]);
    reactivate(document.all["deletecol_img"]);
    reactivate(document.all["cellprop_img"]);
    reactivate(document.all["selectColor_img"]); //HCL
    //reactivate(document.all["clearcell_img"]);
    reactivate(document.all["cut_img"]);
    reactivate(document.all["copy_img"]);

    if(document.all.clipboard.innerHTML!="")
        reactivate(document.all["paste_img"]);

}


/*
 * The following functions open the windows for numerous pages.
 */
function format(){
	window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/formatcell",window.self, "dialogWidth: 280px; dialogHeight: 120px; scroll:no; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}

function tableprop(){
      window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/tableprop",window.self, "dialogWidth: 280px; dialogHeight: 110px; scroll:no; edge: raised; status: no; unadorned: yes; help:no; center: yes");
//test v3 Design Console
//ok     window.open("ShowPage?UseFM=YES&Template=DesignConsole/tableprop", null ,"toolbar=no, location=no, directories=no, status=yes, menubar=no, scrollbars=yes, width=500, height=400, left=250, top=250", "_new");
}


function addobject(){
//# window.showModalDialog("properties.htm",window.self, "dialogWidth: 260px; dialogHeight: 420px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
    window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/properties",window.self, "dialogWidth: 230px; dialogHeight: 400px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}


function formprop(){
    window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/formproperties",window.self, "dialogWidth: 380px; dialogHeight: 210px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}


/*
 * creates the code for a new table and stores in in variable "tablestr"
 */
function create_table(rows,columns){
    tablename="table" + tableid;
    if (rows==0 && columns==0){
        //rows=window.parent.frames["menubar"].document.forms["menu"].elements["rows"].value;
        //columns=window.parent.frames["menubar"].document.forms["menu"].elements["columns"].value;
        rows=oPopup.document.all("rows").value;
        columns=oPopup.document.all("columns").value;
    }
    tablestr="<table class='nothing' border=1 cellpadding=0 cellspacing=0 width=100% id='" + tablename +"'> ";


    for(i=1;i<=rows;i++){
	    tablestr=tablestr + "<tr> ";
		for(j=1;j<=columns;j++){
            tablestr=tablestr + "<td class='nothing'>&nbsp;</td> "
        }
        tablestr=tablestr + "</tr>";
	}
    tablestr=tablestr + "</table>";
    return tablestr;
}

/*
 * Deletes the table to which the selected cell(s) belong
 * then selects the following table
 */
function delete_table(cell){
  cellpointer=window.parent[0].document.all.tempcell;
  if (cell==null){
	 if (cellpointer.cellstart==null || cellpointer.cellfinish==null)
	 curcell=getactiveelement();
	 else
	 curcell=cellpointer.cellstart;
	}
	else
	curcell=cell;

	if (curcell==null)
	  return;

//	curtable=curcell.parentElement.parentElement.parentElement;
//HCL
	 if (getTable(curcell) == curcell ) {
	  return;}
		else {
		curtable = getTable(curcell);
		}

if (curtable.id=="formgenerated" || curtable.id=="formbody") return;

//230403 activateundo();
tables= window.parent[1].document.all.tags("TABLE");
	if (tables!=null)
		 for (i=0;i<tables.length;i++)
		 {
	 	 		 if(curtable==tables[i])
	  		  break;
			}

  tableindex=i;

	if (curtable.parentElement.tagName=="TD")
		curtable.outerHTML="&nbsp";
	else
	  curtable.outerHTML="";

	cellpointer.cellstart=null;
	cellpointer.cellfinish=null;

	if(tables.length!=0)

	if (tables.length-1<tableindex){
    	tables[tables.length-1].rows(0).cells(0).click();
    	tables[tables.length-1].rows(0).cells(0).click();
	}
	else
	if(tableindex==0){
    	tables[tableindex].rows(0).cells(0).click();
    	tables[tableindex].rows(0).cells(0).click();
	}else{
    	tables[tableindex-1].rows(0).cells(0).click();
    	tables[tableindex-1].rows(0).cells(0).click();
	}else{
    //this is the last table
    //	deactivate(document.all["inserttable_img"]);
    	deactivate(document.all["deletetable_img"]);
    	deactivate(document.all["tableprop_img"]);
//esV3    	deactivate(document.all["repeatrow_img"]);
    	deactivate(document.all["addrow_img"]);
    	deactivate(document.all["insertrow_img"]);
    	deactivate(document.all["deleterow_img"]);
    	deactivate(document.all["addcol_img"]);
    	deactivate(document.all["insertcol_img"]);
    	deactivate(document.all["deletecol_img"]);
    	deactivate(document.all["cellprop_img"]);
        deactivate(document.all["selectColor_img"]); //HCL
    //	deactivate(document.all["clearcell_img"]);
    	deactivate(document.all["copy_img"]);
    	deactivate(document.all["cut_img"]);
    	deactivate(document.all["paste_img"]);
	}

}

/*
 * calls create_table and inserts the received string above the currently selected table
 */
function insert_table_between(rows,columns){
    cellpointer=window.parent[0].document.all.tempcell;
    if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
        curcell=gettdelement();
        if (curcell==null) { return; }
    }else{
        curcell=cellpointer.cellstart;
    }
//230403	 activateundo();

//curtable=curcell.parentElement.parentElement.parentElement;
//HCL
	if (getTable(curcell) == curcell ){
        return;
    }else{
        curtable = getTable(curcell);
    }

    name_under=curtable.id;

    tablestr=create_table(rows,columns);
    tablename="table" + tableid;
    
    window.parent[1].document.all[name_under].insertAdjacentHTML("beforeBegin",tablestr);
    window.parent[1].document.all[tablename].flag=0;
    
    selcell=window.parent[1].document.all[tablename].rows(0).cells(0);
    selcell.click(selcell);
    tableid++;
}


/*
 * removes the coulored border from the previously selected area
 */
function unselect(){
 try {
   var cellpointer=window.parent[0].document.all.tempcell;
   if (cellpointer == undefined) {return;}
	 
	 if (cellpointer.cellstart==null || cellpointer.cellfinish==null )
	   return;

	 row_start=  cellpointer.cellstart.parentElement.rowIndex;
	 col_start=  cellpointer.cellstart.cellIndex;
	 row_finish= cellpointer.cellfinish.parentElement.rowIndex;
	 col_finish= cellpointer.cellfinish.cellIndex;

//	 var pretable=cellpointer.cellstart.parentElement.parentElement.parentElement;
//HCL
	 if (getTable(cellpointer.cellstart) == cellpointer.cellstart ) {
	  return;}
		else {
		var pretable = getTable(cellpointer.cellstart);
		}

	 bigrow=(row_finish>row_start?row_finish:row_start);
   smallrow=(row_finish<row_start?row_finish:row_start);
   bigcolumn=(col_finish>col_start?col_finish:col_start);
   smallcolumn=(col_finish<col_start?col_finish:col_start);

	 totalcol=bigcolumn-smallcolumn+1;

 	 for (x=0,i=smallrow;i<=bigrow;x++,i++)
	 	 {
				pretable.rows(i).cells(smallcolumn).style.cssText=cellpointer.oldstyle[totalcol*x];
				pretable.rows(i).cells(bigcolumn).style.cssText=cellpointer.oldstyle[totalcol*x+totalcol-1];

		}

		for (x=0,i=smallcolumn;i<=bigcolumn;x++,i++)
		{
		   	 	pretable.rows(smallrow).cells(i).style.cssText=cellpointer.oldstyle[x];
					pretable.rows(bigrow).cells(i).style.cssText=cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x];
		}
 }
 catch (e) { return; }

}


/*
 * Used to set the stat of any selected row(s) to "repetitive" or "non repetitive"
 */
function repetitive()
{

var cellpointer=window.parent[0].document.all.tempcell;

var onetdflag=0;

if (cellpointer.cellstart==null || cellpointer.cellfinish==null)
{
onetd=gettdelement();
if (onetd==null)
return;
onetdflag=1;
cellpointer.cellstart=onetd;
cellpointer.cellfinish=onetd;
}

   row_start = cellpointer.cellstart.parentElement.rowIndex;
	 row_finish = cellpointer.cellfinish.parentElement.rowIndex;

var situation=-1;

if (row_start==row_finish)
	 {if ((cellpointer.cellstart.parentElement.repetitive==undefined) || (cellpointer.cellstart.parentElement.repetitive==0))
	 		 {situation=0;str="${tr.RowNotRepetitiveWantItToBeRepetitive}";}
		else
			 {situation=1;str="${tr.RowRepetitiveWantItNonRepetitive}";}
	 }

else  //multiple selection
   {
	 if (row_finish>row_start)
	 		{
	 		bigrow=row_finish;
	 		smallrow=row_start;
	 		cell=cellpointer.cellstart;
	 		}
	 else
	 		{
	 		bigrow=row_start;
	 		smallrow=row_finish;
	 		cell=cellpointer.cellfinish;
	 		}

//	 curtable=cell.parentElement.parentElement.parentElement;
//HCL
	 if (getTable(cell) == cell ) {
	  return;}
		else {
		curtable = getTable(cell);
		}

	 // 3 cases: all non repetitive (2), all repetitive(3), mixed (4)
	 var findout;
	 if ((curtable.rows(smallrow).repetitive==undefined) || (curtable.rows(smallrow).repetitive==0))
	 findout=0;
	 else findout=1;

	 for (j=smallrow+1;j<=bigrow;j++)
	 		 {
			 if ( ((curtable.rows(j).repetitive==undefined) || (curtable.rows(smallrow).repetitive==0)) && (findout==1))
			 	 {situation=4;}
 	 		 if ( (findout==0) && (curtable.rows(j).repetitive==1))
			   {situation=4;}
			 }

	 if (situation==4) str="${tr.SomeRowsRepetitiveWantThemAllRepetitive}";
	 else
	 		{
	 		if (findout==0) {situation=2;str="${tr.SelectedRowsNonRepetitiveWantThemRepetitive}";}
	 		if (findout==1) {situation=3;str="${tr.SelectedRowsRepetitiveWantThemNonRepetitive}";}
	 		}
	 }

var change = window.confirm(str);

if (change==1)
{
switch (situation)
{

case (0):
		 cellpointer.cellstart.parentElement.repetitive=1;
		 break;

case (1):
		 cellpointer.cellstart.parentElement.repetitive=0;
		 break;

case (2):
case (4):
		 for (j=smallrow;j<=bigrow;j++){
	 	 		 {curtable.rows(j).repetitive=1;}
		 }
		 break;

case (3):
		 for (j=smallrow;j<=bigrow;j++){
	 	 		 {curtable.rows(j).repetitive=0;}
		 }
		 break;
}

}

if (onetdflag==1)
{
cellpointer.cellstart=null;
cellpointer.cellfinish=null;
}


}

/*
 * Renders the button gray an inactivates its events
 */
function deactivate(imageId)
{
  if (imageId != undefined) {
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
}
/*
 * Returns the button to a clearly visible state and activates its events
 */
function reactivate(imageId)
{
//HCL
if (imageId == undefined ){return;}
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
 * cut: calls copy_object() and clears the selected cell(s).
 */
function cut_object()
{

copy_object();
clearcell();
}

/*
 * copies content of selected cells to the clipboard
 * activates the paste image
 */
function copy_object(){
    clip = document.all.clipboard;
    cellpointer = window.parent[0].document.all.tempcell;
    if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
       return;
    }

//tabpointer=cellpointer.cellstart.parentElement.parentElement.parentElement;
//HCL
	if (getTable(cellpointer.cellstart) == cellpointer.cellstart ) {
	    return;}
    else {
        tabpointer = getTable(cellpointer.cellstart);
    }

    row_start = cellpointer.cellstart.parentElement.rowIndex;
    col_start = cellpointer.cellstart.cellIndex;
    row_finish = cellpointer.cellfinish.parentElement.rowIndex;
    col_finish = cellpointer.cellfinish.cellIndex;

    bigrow = (row_finish>row_start?row_finish:row_start);
    smallrow = (row_finish<row_start?row_finish:row_start);
    bigcolumn = (col_finish>col_start?col_finish:col_start);
    smallcolumn = (col_finish<col_start?col_finish:col_start);

    tabstr = create_table(bigrow-smallrow+1,bigcolumn-smallcolumn+1)
    clip.innerHTML = tabstr;
    
    tabclip = clip.children(0);

    totalcols = bigcolumn-smallcolumn+1;

    i2 = 0;
    for (i = smallrow; i <= bigrow; i++){
        j2=0;
   		for (j = smallcolumn; j <= bigcolumn; j++){
            tabclip.rows(i2).cells(j2).innerHTML = tabpointer.rows(i).cells(j).innerHTML;
            for (n = 0; n < attr.length; n++){
                if (tabpointer.rows(i).cells(j)[attr[n]]!=undefined){
                    tabclip.rows(i2).cells(j2)[attr[n]]=tabpointer.rows(i).cells(j)[attr[n]];
                }
            }

            if(cellpointer.oldstyle[i2*totalcols+j2]==undefined){
                tabclip.rows(i2).cells(j2).style.cssText=tabpointer.rows(i).cells(j).style.cssText;
            }else{
                tabclip.rows(i2).cells(j2).style.cssText=cellpointer.oldstyle[i2*totalcols+j2];
            }
            j2++;
        }
	    i2++;
    }
    reactivate(document.all["paste_img"]);
}

/*
 * pastes the contents of the clipboard starting from the selected cell.
 * will also add rows/columns if necessary.
 * also if seleced area has n times the width or length of the contents of the clipboard these contents are pasted n times
 */
function paste_object(){
    var i, j, k, l, m, n, o, bigrow;
    cellpointer = window.parent[0].document.all.tempcell;
    var onetdflag = 0;
    if (cellpointer.cellstart == null || cellpointer.cellfinish == null){
        onetd = gettdelement();
        if (onetd == null){
            return;
        }
        onetdflag = 1;
        cellpointer.cellstart=onetd;
        cellpointer.cellfinish=onetd;
    }
//230403	 activateundo();

// tabpointer=cellpointer.cellstart.parentElement.parentElement.parentElement;
//HCL
    if (getTable(cellpointer.cellstart) == cellpointer.cellstart ) {
        return;
    }else{
        tabpointer = getTable(cellpointer.cellstart);
    }
    row_start = cellpointer.cellstart.parentElement.rowIndex;
    col_start = cellpointer.cellstart.cellIndex;
    row_finish = cellpointer.cellfinish.parentElement.rowIndex;
    col_finish = cellpointer.cellfinish.cellIndex;

    bigrow=(row_finish>row_start?row_finish:row_start);
    smallrow=(row_finish<row_start?row_finish:row_start);
    bigcolumn=(col_finish>col_start?col_finish:col_start);
    smallcolumn=(col_finish<col_start?col_finish:col_start);

    tabclip = document.all.clipboard.children(0);
    
    Crows = tabclip.rows.length;
    Ccols = tabclip.rows(0).cells.length;

    if ((bigrow!=smallrow && (bigrow-smallrow+1)%Crows!=0) || (bigcolumn!=smallcolumn && (bigcolumn-smallcolumn+1)%Ccols!=0)){
        alert("${tr.ErrorSelectedCellsDifferentWidthFromCopiedCells}");
        return;
    }

    if (bigrow==smallrow){
        Rrow=1; //repeated rows
    } else{
        Rrow=(bigrow-smallrow+1)/Crows;
    }
    if (bigcolumn==smallcolumn){
        Rcol=1; //repeated Cols
    }else{
        Rcol=(bigcolumn-smallcolumn+1)/Ccols;
    }
    bigcolumn = smallcolumn+Ccols-1;
    for (n=0;n<Rcol;n++){
        smallrow1=smallrow;
        bigrow=smallrow+Crows-1;
        for (m=0;m<Rrow;m++){
            check_object();
            tabclip2=document.all.clipboard2.children(0);
            for (i2=0,k=smallrow1;k<=bigrow;k++,i2++)
                for (j2=0,l=smallcolumn;l<=bigcolumn;l++,j2++){
                    if(k>=tabpointer.rows.length){
                        insert_row(2);
                    }
                    if (l>=tabpointer.rows(0).cells.length){
                        insert_col(2);
                    }
                    tabpointer.rows(k).cells(l).innerHTML=tabclip2.rows(i2).cells(j2).innerHTML;
                    for (o=0;o<attr.length;o++)
                        if (tabclip2.rows(i2).cells(j2)[attr[o]]!=undefined){
                            tabpointer.rows(k).cells(l)[attr[o]]=tabclip2.rows(i2).cells(j2)[attr[o]];
                        }
                tabpointer.rows(k).cells(l).style.cssText=tabclip2.rows(i2).cells(j2).style.cssText;
                }
            smallrow1 = bigrow + 1;
            bigrow = smallrow1 + Crows - 1;
		}
        smallcolumn = bigcolumn + 1;
        bigcolumn = smallcolumn + Ccols - 1;
    }
    if (onetdflag==1){
        cellpointer.cellstart=null;
        cellpointer.cellfinish=null;
    }else{
        selectcell_again();
    }
}
// paste_object


/*
 * redraws border for the selected area after any operation which needs to make the border
 * diseappear temporarily (ex: activate_undo, paste, etc...)
 *
 */
function selectcell_again(){
    var cellpointer = window.parent[0].document.all.tempcell;
    if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
        return;
    }
   cellpointer.oldstyle = new Array();
//	var curtable=cellpointer.cellstart.parentElement.parentElement.parentElement;
//HCL
	if (getTable(cellpointer.cellstart) == cellpointer.cellstart ) {
        return;
    }else{
        var curtable = getTable(cellpointer.cellstart);
    }

    row_start=  cellpointer.cellstart.parentElement.rowIndex;
    col_start=  cellpointer.cellstart.cellIndex;
    row_finish= cellpointer.cellfinish.parentElement.rowIndex;
    col_finish= cellpointer.cellfinish.cellIndex;

    bigrow=(row_finish>row_start?row_finish:row_start);
    smallrow=(row_finish<row_start?row_finish:row_start);
    bigcolumn=(col_finish>col_start?col_finish:col_start);
    smallcolumn=(col_finish<col_start?col_finish:col_start);
    
    totalcol=bigcolumn-smallcolumn+1;
    
    cellpointer.oldstyle=new Array();
    for (x=0,i=smallrow;i<=bigrow;x++,i++){
        //nb=(i*smallcolumn)
		//tester= tester+ ";;;cell "+ nb +": " + curtable.rows(i).cells(smallcolumn).style.cssText + ", " + x +"\n" ;
        if(cellpointer.oldstyle[totalcol*x]==undefined){
            cellpointer.oldstyle[totalcol*x]=curtable.rows(i).cells(smallcolumn).style.cssText;
        }
        if (curtable.rows(i).cells(smallcolumn).style.borderLeftWidth==null || curtable.rows(i).cells(smallcolumn).style.borderLeftWidth=="0px"){
            curtable.rows(i).cells(smallcolumn).style.borderLeftWidth=1;
        }
        curtable.rows(i).cells(smallcolumn).style.borderLeftColor="red";
        curtable.rows(i).cells(smallcolumn).style.borderLeftStyle="solid";

        //nb=(i*bigcolumn)
        //tester= tester+ ";;;cell "+ nb +": " + curtable.rows(i).cells(bigcolumn).style.cssText + ", " + x +"\n" ;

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
        //nb=smallrow*i;
        //tester= tester+ ";;;cell "+ nb +": " + curtable.rows(smallrow).cells(i).style.cssText + ", " + x +"\n" ;
		if(cellpointer.oldstyle[x]==undefined){
            cellpointer.oldstyle[x]=curtable.rows(smallrow).cells(i).style.cssText;
        }
		if (curtable.rows(smallrow).cells(i).style.borderTopWidth==null || curtable.rows(smallrow).cells(i).style.borderTopWidth=="0px"){
            curtable.rows(smallrow).cells(i).style.borderTopWidth=1;
        }                                    
        curtable.rows(smallrow).cells(i).style.borderTopColor="red";
        curtable.rows(smallrow).cells(i).style.borderTopStyle="solid";

		//nb=i*bigrow
		//tester= tester+ ";;;cell "+ nb +": " + curtable.rows(bigrow).cells(i).style.cssText + ", " + x +"\n" ;
    	if(cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x]==undefined){
            cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x]=curtable.rows(bigrow).cells(i).style.cssText;
        }
		if (curtable.rows(bigrow).cells(i).style.borderBottomWidth==null || curtable.rows(bigrow).cells(i).style.borderBottomWidth=="0px"){
            curtable.rows(bigrow).cells(i).style.borderBottomWidth=1;
        }
		curtable.rows(bigrow).cells(i).style.borderBottomColor="red";
		curtable.rows(bigrow).cells(i).style.borderBottomStyle="solid";
    }
}//selectcell_again


/*
 * creates a new id for an object that is being pasted
 * (ex: obj1 becomes obj1_1)
 *
 */
function check_object(){
    clip=document.all.clipboard;
    clip2=document.all.clipboard2;
    clip2.innerHTML=clip.innerHTML;
    docpointer=window.parent[1].document.all;
    for (i=0;i<tagid.length;i++){
	    obj=clip2.children(0).all.tags(tagid[i]);
        for (j=0;j<obj.length;j++) {
            idname=obj[j].id;
            fixname=obj[j].id;
            idnb=1;
            while (docpointer[idname]!=undefined){
                obj[j].id=fixname + "_" + idnb;
                idname=obj[j].id;
                idnb++;
            }
        }
    }
}


/*
 * saves the current status of the tablearea to the clipboard
 */
function activateundo(){
    tables= window.parent[1].document.all.tags("TABLE");
    if (tables.length!=0) unselect();
    document.all["undo data"].innerHTML=window.parent[1].document.body.innerHTML;

    selectcell_again();
    reactivate(document.all["undo_img"]);
    deactivate(document.all["redo_img"]);
}


/*
 * restores previous state
 */
function undo(){
//copy redo information
    var cellpointer=window.parent[0].document.all.tempcell;
    tables= window.parent[1].document.all.tags("TABLE");
    
    if (tables.length!=0) unselect();
    
    document.all["redo data"].innerHTML=window.parent[1].document.body.innerHTML;
    window.parent[1].document.body.innerHTML=document.all["undo data"].innerHTML;
    
    applymenu();
    deactivate(document.all["undo_img"]);
    reactivate(document.all["redo_img"]);
}


/*
 * cancels undo
 */
function redo(){
    var cellpointer=window.parent[0].document.all.tempcell;
    window.parent[1].document.body.innerHTML=document.all["redo data"].innerHTML;
    tab=window.parent[1].document.all.tags("TABLE");
    applymenu();
    reactivate(document.all["undo_img"]);
    deactivate(document.all["redo_img"]);
}


/*
 * determines what icons should be activated
 */
function applymenu(){
    var cellpointer=window.parent[0].document.all.tempcell;
    tab=window.parent[1].document.all.tags("TABLE");
    cellpointer.cellstart=null;
    cellpointer.cellfinish=null;
    if (tab.length!=0){
        //reactivate(document.all["inserttable_img"]);
        //esV3 reactivate(document.all["object_img"]);
        reactivate(document.all["deletetable_img"]);
        reactivate(document.all["tableprop_img"]);
        //esV3 reactivate(document.all["repeatrow_img"]);
        reactivate(document.all["addrow_img"]);
        reactivate(document.all["insertrow_img"]);
        reactivate(document.all["deleterow_img"]);
        reactivate(document.all["addcol_img"]);
        reactivate(document.all["insertcol_img"]);
        reactivate(document.all["deletecol_img"]);
        reactivate(document.all["cellprop_img"]);
        reactivate(document.all["selectColor_img"]); //HCL
        //reactivate(document.all["clearcell_img"]);
        reactivate(document.all["cut_img"]);
        reactivate(document.all["copy_img"]);
        tab(0).rows(0).cells(0).click();
        tab(0).rows(0).cells(0).click();


        if(document.all.clipboard.innerHTML!=""){
            reactivate(document.all["paste_img"]);
        }
    }else{
        //deactivate(document.all["inserttable_img"]);
        deactivate(document.all["deletetable_img"]);
        deactivate(document.all["tableprop_img"]);
        //esV3 deactivate(document.all["repeatrow_img"]);
        deactivate(document.all["addrow_img"]);
        deactivate(document.all["insertrow_img"]);
        deactivate(document.all["deleterow_img"]);
        deactivate(document.all["addcol_img"]);
        deactivate(document.all["insertcol_img"]);
        deactivate(document.all["deletecol_img"]);
        deactivate(document.all["cellprop_img"]);
        deactivate(document.all["selectColor_img"]); //HCL
        //deactivate(document.all["clearcell_img"]);
        deactivate(document.all["cut_img"]);
        deactivate(document.all["copy_img"]);
        deactivate(document.all["paste_img"]);
    }
}



/*
 * save to server
 * sends a string to the server
 */
function savefuncOLD(){
    form1=window.parent[1].document.forms[0];
    name=form1.FileName;
    if (name==null || name=="undefined" || name==""){
    	alert("You Must specify a File Name");
    	return;
    }
    window.parent[2].document.all.label3.click();
    document.forms.saveinfo.action="InsertPage";
    bodytag="<body FileName='" + form1.FileName+ "' description='" + form1["description"] + "' BndSrv='" + form1.BndSrv + "'>";
    header="<html><head><title>" + name + "</title></script><script language='JavaScript' src='functions.js'></script>";
    header=header + "<link id='csslink' rel='stylesheet' href='" + window.parent[1].document.all.csslink.href + "'></head>" + bodytag + "<form  name='mainform'><div id='preview'>";
    htmlCode=header + window.parent[2].document.all.tmpHTML.innerHTML + "</div></form></body></html>"
}



/*
 * clears all info
 */
function newfunc(){
    oPopup.hide(); //EF
//230403    activateundo();
    window.parent[2].document.body.innerHTML = "";
    window.parent.frames(0).document.forms["saveModel"].UserCode.value = "" ;
    window.parent.frames(0).document.forms["saveModel"].ParamSeq.value = "" ;
    window.parent.frames(0).document.forms["saveModel"].Description.value = "" ;
}


//----------------------------------------------------// 
//-- Fonction de sélection du background de la page --//
//----------------------------------------------------// 
function backColorPopup(){
    font_or_back_color = 2;
    oPopupBody = oPopup.document.body;
    oPopupBody.innerHTML = document.all("colors").innerHTML;
    oPopupBody.all("requestLabel").innerHTML="${tr.SelectPageBackgroundColor}";
    oPopupBody.all("requestLabel").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6"
    oPopupBody.all("noColortext").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6";
    //HCL  innerHTML=document.all("colors").innerHTML;
    oPopupBody.style.border = "1px black solid";
    //alert (oPopupBody.innerHTML);
    oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 300, 105);
}


//------------------------------------------------------// 
//-- Fonction de sélection de la couleur de la police --//
//------------------------------------------------------// 
function fontColorPopup(){
    font_or_back_color=1;
    oPopupBody=oPopup.document.body;
    oPopupBody.innerHTML=document.all("colors").innerHTML;
    oPopupBody.all("requestLabel").innerHTML="${tr.SelectFontColor}";
    oPopupBody.all("requestLabel").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6"
    oPopupBody.all("noColortext").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6";
    oPopupBody.style.border = "1px black solid";
    //alert (oPopupBody.innerHTML);
    oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 300, 105);
}


//------------------------------------------------------// 
//-- Fonction de sélection du background de la police --//
//------------------------------------------------------// 
function textBackColorPopup(){
    font_or_back_color=3;
    oPopupBody=oPopup.document.body;
    oPopupBody.innerHTML=document.all("colors").innerHTML;
    oPopupBody.all("requestLabel").innerHTML="${tr.SelectDesiredBackColor}";
    oPopupBody.all("requestLabel").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6"
    oPopupBody.all("noColortext").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6";
    oPopupBody.style.border = "1px black solid";
    //alert (oPopupBody.innerHTML);
    oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 300, 105);
}


function switchCol(color){
// HCL 05/09/2001 PB avec la vealeur null ou vide du bgColor de l'object.
// IE prends toujours une valeur par défaut !!! ????

  obj = getactiveelement()
//HCL 09/2001 D
  if (color == "aucun"){
	   if (obj == undefined ) { return;}
//		 alert(window.parent[1].document.activeElement.tagName);
//		 alert(obj.tagName);
		 if (font_or_back_color==1){ 
		 bSuccess = window.parent[1].document.activeElement.removeAttribute('ForeColor');
//		 bSuccess = window.parent[1].document.removeAttribute('color');
		 }
		 		else if  (font_or_back_color == 2){ bSuccess = window.parent[1].document.body.removeAttribute("bgColor");}
						 else if (font_or_back_color == 4){bSuccess = obj.removeAttribute("bgColor");} 
						 			else if (font_or_back_color == 3){ bSuccess = window.parent[1].document.activeElement.removeAttribute('BackColor');}

  oPopup.hide();
/* alert(obj.tagName);
alert(font_or_back_color);
alert(bSuccess); */
  return;
  }
//HCL 09/2001 F
//alert(obj.tagName);
//alert(font_or_back_color);

if (font_or_back_color==1){ window.parent[1].document.execCommand('ForeColor',false,color);}
else if  (font_or_back_color == 2){ window.parent[1].document.bgColor = color;}
		else if (font_or_back_color == 4){ obj.bgColor=color;} //HCL 09/2001
				 else if (font_or_back_color == 3) {
				 window.parent[1].document.execCommand('BackColor',false,color);
				 //KO window.parent[1].document.activeElement.setAttribute("BackColor", color);
				 //rien window.parent[1].document.setAttribute('bgColor',false,color);
				 //style window.parent[1].document.execCommand('BackColor',false,color);
				 //dans <p> obj.setAttribute("bgColor",color);
				 //obj.setAttribute("backgroundColor",color);
				 }
oPopup.hide();
//	alert(font_or_back_color);
}


function viewColor(obj, color){
//  window.document.all.viewColorTd.bgColor=color;
	obj.bgColor=color;
//	alert(obj.bgColor);
}


function fontPopup(){
    oPopupBody = oPopup.document.body;
    oPopupBody.innerHTML = document.all("fonts").innerHTML;
    oPopupBody.style.border = "1px black solid";
    //alert (oPopupBody.innerHTML);
    oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 140, 255);
}


//---------------------------------------------// 
//-- Fonction de sélection du type de police --//
//---------------------------------------------// 
function setFont(fontname){
    window.parent[1].document.execCommand('FontName',false,fontname);
    oPopup.hide();
}


//---------------------------------------------------// 
//-- Fonction de sélection de la taille de la page --//
//---------------------------------------------------// 
function fontSizePopup(){
    oPopupBody=oPopup.document.body;
    oPopupBody.innerHTML=document.all("fontsizes").innerHTML;
    oPopupBody.style.border = "1px black solid";
    oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 350, 260);
}

function setFontSize(size){
    window.parent[1].document.execCommand('FontSize',false,size);
    oPopup.hide();
}

function hover(cell){
  //HCL
  if (cell == undefined ){ return;}
	if (cell.tagName != "TABLE") {
		 if (cell.tagName == "TD" ){
 	     cell.style.borderColor="red";
    }
  }
}

function hoverOut(cell){
  //HCL
  if (cell == undefined ){ return;}
	if (cell.tagName != "TABLE") {
		 if (cell.tagName == "TD" ){
		   cell.style.borderColor="white";
		}
	}
}

function incrementValue(obj,amount){
  amount=-amount;
  if (obj.value-amount<200) obj.value-=amount;
}

function decrementValue(obj,amount){
  {if (obj.value-amount>0) obj.value-=amount;}
}

//--------------------------------------------//
//-- Modif HCL 09/2001 -----------------------//
//--------------------------------------------//
function getTable(obj) {
    var ret;
    ret = obj;
    if (ret == undefined) { return obj; }
	while (ret.tagName != 'TABLE') {
        if (ret.tagName == 'BODY') { return obj; }
        ret = ret.parentElement;
	}
	return ret;
} 

//---------------------------------------------------//
//-- Fonction de mise recupérartion du TD encours ---//
//---------------------------------------------------//
function getTd(obj) {
    var ret;
    ret = obj;
    if (ret == undefined) { return obj; }
	while (ret.tagName != 'TD') {
        if (ret.tagName == 'BODY') { return obj; }
        ret = ret.parentElement;
	}
	return ret;
} 


//------------------------------------------------------------------// 
//-- Fonction de sélection du background de la sélection en cours --//
//------------------------------------------------------------------// 
function selectBackColorPopup(){
    font_or_back_color=4;
    oPopupBody=oPopup.document.body;
    oPopupBody.innerHTML=document.all("colors").innerHTML;
    oPopupBody.all("requestLabel").innerHTML="${tr.SelectDesiredSelectionBackgroundColor}";
    oPopupBody.all("requestLabel").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6";
    oPopupBody.all("noColortext").style.cssText="font-family:Ms Sans Serif;font-size:8 pt;border-color:#c6c3c6";
    
    //HCL  innerHTML=document.all("colors").innerHTML;
    oPopupBody.style.border = "1px black solid";
    //alert (oPopupBody.innerHTML);
    oPopup.show(window.screenLeft + event.x, window.screenTop + event.y, 300, 105);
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

//-------------------------------------------------------//
// EF 
// fonction de génération de template à partir des table //
//-------------------------------------------------------//
//esV3 function getTables(){
function getTables(vMode){
  oPopup.hide();
  checkAddSecurityToken();
  window.parent[1].location = window.__ESSecurity.addSecurityToken("GetRecords?Template=TmplTableList&CreateMode=" + vMode);
	
//HCL 19-09-01
	window.parent.frames(0).document.forms["saveModel"].UserCode.value = ""; 
	window.parent.frames(0).document.forms["saveModel"].ParamSeq.value = ""; 
	window.parent.frames(0).document.forms["saveModel"].Description.value = ""; 
	window.parent.frames(0).document.forms["saveModel"].Content.value = ""; 

	checkAddSecurityToken();
	window.parent.frames(2).document.location=window.__ESSecurity.addSecurityToken("ShowPage?UseFM=YES&Template=DesignConsole/bottombar");
	reactivate(window.parent.frames(0).document.all["edit_img"]); //HCL 24-10

//esV3
    window.parent.frames[0].deactivatemenu();
    window.parent.frames[0].deactivatemenu2();
	deactivate(window.parent.frames(0).document.all["edit_img"]);
    deactivate(window.parent.frames(0).document.all["save_img"]);
    deactivate(window.parent.frames(0).document.all["formprop_img"]);
    deactivate(window.parent.frames(0).document.all["preview_img"]);

}


// -------------------------------------------------- //
// HCL Génération de Template à partir des tables ES  //
// -------------------------------------------------- //
function newESDynamicForm(){
    getTables("dynamic");
}

function newESStaticForm(){
    getTables("static");
}


//HCL 14-09-01
/* cancel */
function cancel(){
	oPopup.hide();
}



//-------------------------------------------------------//
// HCL 	(modifiee par WKA)																								 //
// save to server function 															 //
//-------------------------------------------------------//
function savefunc(){
	form1 = window.parent.frames(0).document.forms["saveModel"];
	name = window.parent.frames(0).document.forms["saveModel"].UserCode.value;

	if (name == null || name == "undefined" || name==""){
		name = "default";
		vUser = "default";	
	//  alert("You Must specify a File Name");
	//	 return;
	}else{
		vUser = form1.UserCode.value;	
	}
	
	//HCL 17/04/02
	//contentEditable
	if (window.parent.frames("tablearea").document.body.getAttribute('contentEditable') == 'true') { 
	  window.parent.frames("tablearea").document.body.setAttribute('contentEditable', 'false'); 
	}

	//FormTitle
	if (form1["ParamSeq"].value == undefined || form1["ParamSeq"].value == null  || form1["ParamSeq"].value == "" ){
		alert("${tr.YouMustSpecifyAName}");
		return;
	}
	vNom = form1.ParamSeq.value;
	
	//Description
	if (form1["Description"].value == undefined || form1["Description"] == null || form1["Description"].value == "" ){
		vDescription = form1["Description"];
	}else{
		vDescription = form1.Description.value
	}
//HCL 24-10
	for (i = 0; i <= window.parent.frames("tablearea").document.all.length; i++){
		if (window.parent.frames("tablearea").document.all(i).tagName == "HTML") {
			var vSaveModel = window.parent.frames("tablearea").document.all(i).outerHTML;
			break;
		}
	}
//var vSaveModel = window.parent.frames(1).document.all[0].outerHTML;

	window.parent.frames(0).document.forms["saveModel"].UserCode.value = vUser; 
	window.parent.frames(0).document.forms["saveModel"].ParamSeq.value = vNom; 
	window.parent.frames(0).document.forms["saveModel"].Description.value = vDescription; 
	window.parent.frames(0).document.forms["saveModel"].Content.value = vSaveModel; 
	window.parent.frames(0).document.forms["saveModel"].SaveType.value = "DB"; 

/* le nouveau parametre SaveType prend la valeur "DB" pour indique que
 l'engeristrement se fait sur la base de donnee */

	window.parent.frames(0).document.forms["saveModel"].submit();
	
	oPopup.hide();
	changeView();

//esV3
    window.parent.frames[0].deactivatemenu();
    window.parent.frames[0].deactivatemenu2();
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["edit_img"]);
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["save_img"]);
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["formprop_img"]);
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["preview_img"]);
	
}

//-------------------------------------------------------//
// HCL                                                   //
// save Template to server esV3                          //
// with dynamic or static model                          //
//-------------------------------------------------------//
function saveTemplate(){
  var vDoc = window.parent.frames("tablearea").document;
  if (vDoc != undefined ){  
    var vAllDiv = vDoc.getElementsByTagName('DIV');
    var vElt = null;
    for (i = 0; i < vAllDiv.length; i++) {
        vElt = vAllDiv[i];
        if (vElt.getAttribute('csDCType') != undefined ) {
            if (vElt.getAttribute('csDCType') != null) {
                vCreateMode  = vElt.getAttribute('csDCType') ;
                if(vCreateMode == "dynamic"){
                    var vFieldName = vElt.getAttribute('csField');
                    if (vFieldName != ""){
                        var csMode = vElt.getAttribute('csTmplMode');
                        var vMode = "";
                        if(csMode != "insert"){
                          vMode = "record.";
                        }
                        vElt.innerHTML = "${" + vMode + vFieldName + "_html}";
//                        var vText = "&nbsp;<!-- </noparse> <if DCMode == \"edit\"> -->${field.htmlElement}<!-- <else> -->${record." + vFieldName + "_html}<!-- </if><noparse> -->";
//                        vElt.innerHTML = vText;
                    }
                }
            }
        }
    }
    savefunc();
  }
}




//-------------------------------------------------------//
// WKa 																									 //
// save to file                                          //
//-------------------------------------------------------//
function savefunc2(){
	form1 = window.parent.frames(0).document.forms["saveModel"];
	name = window.parent.frames(0).document.forms["saveModel"].UserCode.value;
	
	if (name == null || name == "undefined" || name == ""){
		name = "default";
		vUser = "default";	
//        alert("You Must specify a File Name");
//	      return;
	}else{
		vUser = form1.UserCode.value;	
	}

	//HCL 17/04/02
	//contentEditable
	if (window.parent.frames("tablearea").document.body.getAttribute('contentEditable') == 'true') { 
	  window.parent.frames("tablearea").document.body.setAttribute('contentEditable', 'false'); 
	}

	//FormTitle
	if (form1["ParamSeq"].value == undefined || form1["ParamSeq"].value == null  || form1["ParamSeq"].value == "" ){
	   alert("${tr.YouMustSpecifyAName}");
		 return;
	}
	vNom = form1.ParamSeq.value;

	if (form1["Description"].value == undefined || form1["Description"] == null || form1["Description"].value == "" ){
		vDescription = form1["Description"];
	}else{
		vDescription = form1.Description.value
	}
	//HCL 24-10
	for (i = 0; i <= window.parent.frames("tablearea").document.all.length; i++){
		if (window.parent.frames("tablearea").document.all(i).tagName == "HTML") {
			var vSaveModel = window.parent.frames("tablearea").document.all(i).outerHTML;
			break;
		}
	}
//var vSaveModel = window.parent.frames(1).document.all[0].outerHTML;

	window.parent.frames(0).document.forms["saveModel"].UserCode.value = vUser; 
	window.parent.frames(0).document.forms["saveModel"].ParamSeq.value = vNom; 
	window.parent.frames(0).document.forms["saveModel"].Description.value = vDescription; 
	window.parent.frames(0).document.forms["saveModel"].Content.value = vSaveModel; 
	window.parent.frames(0).document.forms["saveModel"].SaveType.value = "FILE"; 

/* le nouveau parametre SaveType prend la valeur "FILE" pour indique
 que l'engeristrement se fait sur la base de donnee */

	window.parent.frames(0).document.forms["saveModel"].submit();

//esV3
    window.parent.frames[0].deactivatemenu();
    window.parent.frames[0].deactivatemenu2();
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["edit_img"]);
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["save_img"]);
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["formprop_img"]);
    window.parent.frames[0].deactivate(window.parent.frames(0).document.all["preview_img"]);

}




/*============================================================
Script:    Basic No-Right-Click Script
Functions: Blocks right-click on mouse and shows alert box
Browsers:  NS & IE 4.0 & later; degrades gracefully
============================================================*/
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



