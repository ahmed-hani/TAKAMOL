
var curtable;

function getactiveelement(){
    var sel = prewindow.document.selection;
    var rng = sel.createRange();
    if (sel.type!="Control") {
    	rng.expand("character");
    	el = rng.parentElement();
   	} else {
   		el=rng.item(0);
   	}
   	return el;
}


function gettdelement(){
    vSrc=getactiveelement();
	while (vSrc!=null && vSrc.tagName!="TD")
        vSrc = vSrc.parentElement;
    return vSrc;
}


function retrieve() {   
	prewindow=window.dialogArguments;
	cellpointer=prewindow.parent[0].document.all.tempcell;
	if ( cellpointer.cellstart == null || cellpointer.cellfinish == null){
		selcell=gettdelement();
		if(selcell==null) {
			window.close()
			return;
		}
	} else {
        selcell=cellpointer.cellstart; 
    }
	curtable=selcell.parentElement.parentElement.parentElement;
	var format=document.forms.format.elements;
	
	format.width.value = curtable.width;
	format.border.value = curtable.border;

//esV3    if (curtable.csTableName != undefined) {format.csTableName.value = curtable.csTableName; }
//esV3    if (curtable.csDataBase != undefined) {format.csDataBase.value = curtable.csDataBase; }
}



function save(){ 
	prewindow.parent[0].document.all.undoactivate.click();
	curtable.width = format.width.value;
	curtable.border = format.border.value;
    
//esV3    curtable.csTableName = format.csTableName.value;
//esV3    curtable.csDataBase = format.csDataBase.value;

//HCL 18/10/2001	
	if (format.border.value==0){
	    if (curtable.className != "nothing"){
         	cellnumber = curtable.cells.length;
	        for (i=0;i<cellnumber;i++)
	            curtable.cells(i).className="nothing";
            curtable.className="nothing";
		 }
	} else {
    	if (curtable.className != "")	{
    		cellnumber = curtable.cells.length;
    		for (i=0;i<cellnumber;i++)
    			curtable.cells(i).removeAttribute("className");
			curtable.className = "";
		}
	}
    window.close();
}

function cancel(){
    window.close();
}


function validateaction1(){
    if (window.event.keyCode == 13)
       if (window.event.srcElement!="undefined")
    	  	document.all.ok.click();
}

