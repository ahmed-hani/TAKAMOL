
var btnvalide = '';
<if "${hasRight(ELIMINATION.ADMINISTRATION.ELEMENTS.SUIVI.VALIDER.,ARCHIVES,user,${se.usercode})}" == "yes" >
btnvalide += '    <img src="icons/icon16/icon_check.png"';
btnvalide += '      onclick="findFrame(\'FRM_OPENER\').valideElem(\'KEYKEY\')"';
btnvalide +=    '   title="${tr.Accept}"';
btnvalide +=    '   style="vertical-align:middle;cursor:pointer;"/>';
</if>

var btnpassdroit = '';
<if "${hasRight(ELIMINATION.ADMINISTRATION.ELEMENTS.SUIVI.CHANGE_DATE.,ARCHIVES,user,${se.usercode})}" == "yes" >
btnpassdroit += '<img src="icons/icon16/icon_signatureNotVerified.png"';
btnpassdroit += '      onclick="findFrame(\'FRM_OPENER\').passeDroitElem(\'KEYKEY\')"';
btnpassdroit +=    '   title="${tr.OperationForce}"';
btnpassdroit +=    '   style="vertical-align:middle;cursor:pointer;"/>';
</if>

var btncancel = '';
<if "${hasRight(ELIMINATION.ADMINISTRATION.ELEMENTS.SUIVI.REFUSER.,ARCHIVES,user,${se.usercode})}" == "yes" >
btncancel += '<img src="icons/icon16/icon_cancel.png"';
btncancel += '      onclick="findFrame(\'FRM_OPENER\').cancelElem(\'KEYKEY\')"';
btncancel +=    '   title="${tr.Refuse}"';
btncancel +=    '   style="vertical-align:middle;cursor:pointer;"/>';
</if>

var btndelete = '';
<if "${hasRight(ELIMINATION.ADMINISTRATION.ELEMENTS.SUIVI.ENLEVEELEM.,ARCHIVES,user,${se.usercode})}" == "yes" >
btndelete +=    '<img src="icons/icon16/icon_bin.png"'; 
btndelete +=    '   onclick="findFrame(\'FRM_OPENER\').removeElem(\'KEYKEY\')"';
btndelete +=    '   title="${tr.Remove}"';
btndelete +=    '   style="vertical-align:middle;cursor:pointer;"/>';
</if>


var changeSort = "";
<if "${hasRight(ELIMINATION.ADMINISTRATION.ELEMENTS.SUIVI.CHANGE_SORT_FINAL.,ARCHIVES,user,${se.usercode})}" == "yes" >
changeSort += "<select id=\"CKEYKEY\" onChange=\"findFrame(\'FRM_OPENER\').changeSort(\'KEYKEY\', this.value)\">OPTOPT</select>";
</if>







var emptyCol = "&nbsp;&nbsp;&nbsp;";


function warnAndCancel( aa, bb) {
	if (confirm("${tr.CancellingCouldBeInefficientIfProviderHasAlreadyDestroyedThisItem}")) {
		findFrame(aa).cancelElem(bb);
	}
}


function addSpecial( frmOpener, elemid, ukval, vname , vval) {
//     var doc  = findFrame("pret_elems").document;
     var elem  = document.getElementById( elemid);

     var frmm = findFrame(frmOpener);
     var sortsFinalsOptions = frmm.getSortsOptions();

     var idbase = elemid.substring(0, elemid.lastIndexOf('F')+1);
     for(var i = 1; i < 999; i++) {
    	 var el = document.getElementById(idbase+i);
         if (el != undefined) {
             var col = el.getAttribute('csName');
             if ((col == "DC_SORTFINAL")||(col == "BT_SORTFINAL")) {
                 var val = el.innerHTML.trim();
                 var rval = el.getAttribute("csRealValue");
                 if (rval != null) {
                     if (rval != "") {
                         val = rval;
                     }
                 }


                 var txtsel = changeSort;
                 txtsel = txtsel.replace("OPTOPT", sortsFinalsOptions, 'g');
                 txtsel = txtsel.replace("FRM_OPENER", frmOpener, 'g');
                 txtsel = txtsel.replace("FRM_OPENER", frmOpener, 'g');
                 txtsel = txtsel.replace("KEYKEY", ukval, 'g');
                 txtsel = txtsel.replace("KEYKEY", ukval, 'g');
                 txtsel = txtsel.replace("KEYKEY", ukval, 'g');
                 txtsel = txtsel.replace("VALVAL", val  , 'g');

                 el.innerHTML = txtsel;

                 var sele = document.getElementById("C"+ukval);
                 for (var i = 0; i < sele.options.length;i++) {
                     if (sele.options[i].value == val) {
                         sele.selectedIndex = i;
                         break;
                     }
                 }
                 i = 999;
             }
         }
         else {
             i = 999;
         }
     }


     var txt = "";

     if (vval == "0") {
         txt += btnvalide;
     }
     else {
        if (vval == "5")  {
            txt += btnvalide;
        }
        if ((vval == "3") || (vval == "7"))   {
            txt += btnpassdroit;
        }
        if (vval == "9")   {
            txt += emptyCol;
        }
        if (vval == "10")   {
            txt += btncancel;
        }
        if (vval == "8")   {
            txt += emptyCol;
        }
        if (vval == "20")   {
            txt += tiersDetruit;
        }
     }
     txt += btndelete;
     
     if (txt != "") {
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("KEYKEY", ukval, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       txt = txt.replace("FRM_OPENER", frmOpener, 'g');
       elem.innerHTML = txt ;
     }


}

