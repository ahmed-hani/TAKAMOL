var btndelete = '';
<if "${hasRight(ELIMINATION.ADMINISTRATION.ELEMENTS.SUIVI.ENLEVEELEM.,ARCHIVES,user,${se.usercode})}" == "yes" >
btndelete +=    '<img src="icons/icon16/icon_bin.png"'; 
btndelete +=    '   onclick="findFrame(\'FRM_OPENER\').removeElem(\'KEYKEY\')"';
btndelete +=    '   title="${tr.Remove}"';
btndelete +=    '   style="vertical-align:middle;cursor:pointer;"/>';
</if>

function addSpecial( frmOpener, elemid, ukval, vname , vval) {
//     var doc  = findFrame("pret_elems").document;
     var elem  = document.getElementById( elemid);

     var txt = btndelete;
     if (txt != "") {
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       elem.innerHTML = txt ; 
     }
      
     
}

