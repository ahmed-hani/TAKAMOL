
var selcell;
var prewindow;
var onetd=null;

/*
 * this function retreives the properties of the selected cells
 * it calls 2 other retreive functions 
*/
function retrieve(){
    prewindow=window.dialogArguments;
    var format=document.forms.properties.elements;
    cellpointer=prewindow.parent[0].document.all.tempcell;

    if (cellpointer.cellstart!=null && cellpointer.cellfinish!=null){
        format.width.value=retreive_att("width","");
        format.height.value=retreive_att("height","");
        format.defcss.definetxt=retreive_style();
    }else{ 
        onetd=getactiveelement()
        if (onetd!=null){ 
            format.width.value=onetd.width;
            format.height.value=onetd.height;
            format.defcss.definetxt=onetd.style.cssText;		
        }else{
            window.close()
        }
	}
	  
   
}


/*
 * like the getactiveelement of the tablearea.js file
*/

function getactiveelement(){
    var sel = prewindow.parent[1].document.selection;
    var rng = sel.createRange();

    if (sel.type!="Control"){
        rng.expand("character");
        el = rng.parentElement();
    }else{
        el=rng.item(0);
    }

    while (el!=null && el.tagName!="TD")
        el = el.parentElement;

    return el;
}

/*
 * accepts 2 arguments:
 * att: is the attribute to retreive of the element
 * att2: is the second level of attribute to retreive (optional) (not used anymore)
 * this function return the value of the property in question if it is satisfied by 
 * all the range of cells selected 
*/

function retreive_att(att,att2){
    var cellpointer=prewindow.parent[0].document.all.tempcell;
    var curtable=cellpointer.cellstart.parentElement.parentElement.parentElement;
    row_start =  cellpointer.cellstart.parentElement.rowIndex;
    col_start =  cellpointer.cellstart.cellIndex;
    row_finish = cellpointer.cellfinish.parentElement.rowIndex;
    col_finish = cellpointer.cellfinish.cellIndex;
		
    bigrow=(row_finish>row_start?row_finish:row_start);
    smallrow=(row_finish<row_start?row_finish:row_start);
    bigcolumn=(col_finish>col_start?col_finish:col_start);
    smallcolumn=(col_finish<col_start?col_finish:col_start);
 
    if (att2!=""){
        attValue=cellpointer.cellstart[att][att2]
    }else{
        attValue=cellpointer.cellstart[att]
    }
    for (i=smallrow;i<=bigrow;i++){
        for (j=smallcolumn;j<=bigcolumn;j++){ 
            if (att2!=""){
                tstValue=curtable.rows(i).cells(j)[att][att2]
            }else{
                tstValue=curtable.rows(i).cells(j)[att]
            }
            if (attValue!=tstValue){
                return "";
            }
        }
    }
    return attValue;
}

/*
 * functions the same way as the retreive_att function but retreives the style of the cells
*/

function retreive_style(){
    prewindow=window.dialogArguments;
    var cellpointer=prewindow.parent[0].document.all.tempcell;
    var curtable=cellpointer.cellstart.parentElement.parentElement.parentElement;
 
    row_start=  cellpointer.cellstart.parentElement.rowIndex;
    col_start=  cellpointer.cellstart.cellIndex;
    row_finish= cellpointer.cellfinish.parentElement.rowIndex;
    col_finish= cellpointer.cellfinish.cellIndex;
    
    bigrow=(row_finish>row_start?row_finish:row_start);
    smallrow=(row_finish<row_start?row_finish:row_start);
    bigcolumn=(col_finish>col_start?col_finish:col_start);
    smallcolumn=(col_finish<col_start?col_finish:col_start);
 
    attValue=cellpointer.oldstyle[0]
    totalcols=bigcolumn-smallcolumn+1;
					 
    for (x=0,i=smallrow;i<=bigrow;x++,i++){
        for (y=0,j=smallcolumn;j<=bigcolumn;y++,j++){ 
            if (cellpointer.oldstyle[x*totalcols+y]!=undefined){
                tstValue=cellpointer.oldstyle[x*totalcols+y]
            }else{
                tstValue=curtable.rows(i).cells(j).style.cssText;
            }													
            if (attValue!=tstValue){
                return "";
            }
        }
    }
    return attValue;
}

/*
 * this function saves back the changes made to the cells.
*/

function save()
{ 
var format=document.forms.properties.elements;
prewindow.parent[0].document.all.undoactivate.click();
var pointer=prewindow.parent[0].document.all.tempcell;
var onetdflag=0;

if (onetd!=null){
    onetdflag=1;
    pointer.cellstart=onetd;
    pointer.cellfinish=onetd;
}
 
row_start= pointer.cellstart.parentElement.rowIndex;
col_start= pointer.cellstart.cellIndex;
row_finish=pointer.cellfinish.parentElement.rowIndex;
col_finish=pointer.cellfinish.cellIndex;

bigrow=(row_finish>row_start?row_finish:row_start);
smallrow=(row_finish<row_start?row_finish:row_start);
bigcolumn=(col_finish>col_start?col_finish:col_start);
smallcolumn=(col_finish<col_start?col_finish:col_start);

curtable=pointer.cellstart.parentElement.parentElement.parentElement;
totalcols=curtable.rows(0).cells.length;
 
row_len=curtable.rows.length;
col_len=(curtable.cells.length) / (curtable.rows.length);

for (i=smallrow;i<=bigrow;i++)
{   
    if(format.height.value!="")
 		for (j=0;j<col_len;j++)
		curtable.rows(i).cells(j).height=format.height.value;
		
		if (format.defcss.definetxt!="")
		
		for (j=smallcolumn;j<=bigcolumn;j++)
		{
				curtable.rows(i).cells(j).style.cssText=format.defcss.definetxt;
		}
		
}

if(format.width.value!="")

for (j=smallcolumn;j<=bigcolumn;j++)
{   
   	for (i=0;i<row_len;i++)
		curtable.rows(i).cells(j).width=format.width.value;
}

if (format.defcss.definetxt!="" && onetdflag==0)
selectcell_again();

if (onetdflag==1)
{
pointer.cellstart=null;
pointer.cellfinish=null;
}

window.close();

}

/*
 * this function is called whenever we have multiple selection and we need to draw the red border
 * after we have made changes to the style if the selected cells
*/

function selectcell_again()
{
 var cellpointer=prewindow.parent[0].document.all.tempcell;
 
 if (cellpointer.cellstart==null)
    return;
		
    cellpointer.oldstyle=new Array();
	var curtable=cellpointer.cellstart.parentElement.parentElement.parentElement;
    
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
	 
		for (x=0,i=smallrow;i<=bigrow;x++,i++)
		{		
		    
		   if(cellpointer.oldstyle[totalcol*x]==undefined)
				cellpointer.oldstyle[totalcol*x]=curtable.rows(i).cells(smallcolumn).style.cssText;
				
				
				if (curtable.rows(i).cells(smallcolumn).style.borderLeftWidth==null || curtable.rows(i).cells(smallcolumn).style.borderLeftWidth=="0px")
			          curtable.rows(i).cells(smallcolumn).style.borderLeftWidth=1;
				curtable.rows(i).cells(smallcolumn).style.borderLeftColor="red";
				curtable.rows(i).cells(smallcolumn).style.borderLeftStyle="solid";
				
				if(cellpointer.oldstyle[totalcol*x+totalcol-1]==undefined)
				cellpointer.oldstyle[totalcol*x+totalcol-1]=curtable.rows(i).cells(bigcolumn).style.cssText;
							
				
				if (curtable.rows(i).cells(bigcolumn).style.borderRightWidth==null || curtable.rows(i).cells(bigcolumn).style.borderRightWidth=="0px")
					 				curtable.rows(i).cells(bigcolumn).style.borderRightWidth=1;
				curtable.rows(i).cells(bigcolumn).style.borderRightColor="red";
				curtable.rows(i).cells(bigcolumn).style.borderRightStyle="solid";
		}	
		
		for (x=0,i=smallcolumn;i<=bigcolumn;x++,i++)
		{
		
		if(cellpointer.oldstyle[x]==undefined)
		cellpointer.oldstyle[x]=curtable.rows(smallrow).cells(i).style.cssText;
				
		if (curtable.rows(smallrow).cells(i).style.borderTopWidth==null || curtable.rows(smallrow).cells(i).style.borderTopWidth=="0px")
					 				curtable.rows(smallrow).cells(i).style.borderTopWidth=1;
		curtable.rows(smallrow).cells(i).style.borderTopColor="red";
		curtable.rows(smallrow).cells(i).style.borderTopStyle="solid";
		
		if(cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x]==undefined)
		cellpointer.oldstyle[totalcol*(bigrow-smallrow)+x]=curtable.rows(bigrow).cells(i).style.cssText;
			
		
		if (curtable.rows(bigrow).cells(i).style.borderBottomWidth==null || curtable.rows(bigrow).cells(i).style.borderBottomWidth=="0px")
					 				curtable.rows(bigrow).cells(i).style.borderBottomWidth=1;
		curtable.rows(bigrow).cells(i).style.borderBottomColor="red";
		curtable.rows(bigrow).cells(i).style.borderBottomStyle="solid";
		}	

}

/*
 * cancel
*/
function cancel(){
    window.close();
}

/*
 * opens the define.htm dialog box to write down in this case the style of the cells
*/

function Opendefine(button){
    var define=document.forms.properties.elements.definepar
    define.definesource=button.name;
    define.definetxt=button.definetxt;
    define.definelb=button.definelb;
    define.definetitle=button.definetitle;
 
    window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/define.htm",window.self, "dialogWidth: 390px; dialogHeight: 520px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}

/*
 * click the ok button whenever we pushes the enter key on the keyboard
*/

function validateaction1(){
    if (window.event.keyCode==13)
       if (window.event.srcElement!="undefined")
    	  	document.all.ok.click();
}
