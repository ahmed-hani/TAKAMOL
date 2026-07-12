function checkContext() {
    if (window.parent.parent.document.getElementsByClassName("ui-dialog").length == 0) {
        //Context is not Analytics, we can redirect from this template
        $("#save_button").show();
    }
}

function getViewManager() {
    var ret = null;
    if (window.parent.frames['tlb']) {
        ret = window.parent.frames['tlb'].getViewManager();
    }
    return ret;
}

function displayList() {
    var VM = getViewManager();
    if (VM) {
        VM.setView(VM.VIEW_NOPREVIEW);
        // called after modifying departement in records solution 
        if (window.parent.parent.doAfterCloseWindow) {
            window.parent.parent.doAfterCloseWindow();
        }
    } else if (window.parent.vURL && window.parent.vURL.indexOf("frmTables") != -1) {
        window.open('GetRecords?Template=DataBases', '_self');
    } else if (window.parent.doAfterCloseWindow) {
        window.parent.doAfterCloseWindow();
    }
}

$(document).ready(function() {
    $("#saved_anim").fadeIn();
});