
var btnTiers = '<img src="icons/icon16/icon_publish.png"';
btnTiers +=    '   title="${tr.RequestSentToProvider}"/>';


function addSpecial( frmOpener, elemid, ukval, vname , vval) {
     var elem  = document.getElementById( elemid);
     if ((vval == "PRET") ||  (vval == "RETOUR")) {
        var txt = btnTiers.replace("ELEMKEY", ukval, 'g');
        txt = txt.replace("FRM_OPENER", frmOpener, 'g');
        txt = txt.replace("FRM_OPENER", frmOpener, 'g');
        txt = txt.replace("FRM_OPENER", frmOpener, 'g');

       elem.innerHTML = txt;
     }


}

