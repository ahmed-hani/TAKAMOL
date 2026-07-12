
var btnremove = '<img src="icons/icon16/icon_cancel.png""';
btnremove +=    '   onclick="findFrame(\'FRM_OPENER\').deletePretElem(  \'ELEMKEY\')"';
btnremove +=    '   title="${tr.Remove}"';
btnremove +=    '   style="cursor:pointer;"/>';


function addSpecial( frmOpener, elemid, ukval, vname , vval) {
     var elem  = document.getElementById( elemid);
     if ((vval == "0") ||  (vval == "-5")) {
        var txt = btnremove.replace("ELEMKEY", ukval, 'g');
        txt = txt.replace("FRM_OPENER", frmOpener, 'g');
        txt = txt.replace("FRM_OPENER", frmOpener, 'g');
        txt = txt.replace("FRM_OPENER", frmOpener, 'g');
     
       elem.innerHTML = txt; 
     }
      

}

