

var btnreeval = '<img src="icons/icon16/icon_refresh.png"';
btnreeval +=    '   onclick="findFrame(\'FRM_OPENER\').reEvaluerElem(\'KEYKEY\');"';
btnreeval +=    '   title="${tr.refresh}"';
btnreeval +=    '   style="vertical-align:middle;cursor:pointer;"/>&nbsp;&nbsp;';

var btnpassedroit = '<img src="icons/icon16/icon_signatureNotVerified.png"';
btnpassedroit +=    '   onclick="findFrame(\'FRM_OPENER\').passeDroitElem(\'KEYKEY\');"';
btnpassedroit +=    '   title="${tr.byPass}"';
btnpassedroit +=    '   style="vertical-align:middle;cursor:pointer;"/>&nbsp;&nbsp;';

var btnsortiedef = '';
if ("${hasModuleRight(ELIMINATION.UTILISATION.SORTIEDEFINITIVE.PRETELEM.,ARCHIVES,${sd.ArchiveDatabase},user,${se.usercode})}" == "yes") {
	btnsortiedef +=    '<img src="icons/icon16/icon_bin.png"';
	btnsortiedef +=    '   onclick="findFrame(\'FRM_OPENER\').sortieDefElem(\'KEYKEY\');"';
	btnsortiedef +=    '   title="${tr.DefinitiveExit}"';
	btnsortiedef +=    '   style="vertical-align:middle;cursor:pointer;"/>';
}

function addSpecial( frmOpener, elemid, ukval, vname , vval) {
//     var doc  = findFrame("pret_elems").document;
     var elem  = document.getElementById( elemid);

     var title = "";
     if ((vval != "0") && (vval != "-10")) {
        var txt = btnreeval.replace("KEYKEY", ukval);
        if ((vval == "-6") || (vval == "-5") || (vval == "-11"))  {
            txt += btnpassedroit.replace("KEYKEY", ukval, 'g');
        }
        if ((vval != "-10")) {
            txt += btnsortiedef.replace("KEYKEY", ukval, 'g');
        }
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       elem.innerHTML = txt ; 
     }
      
     
}

