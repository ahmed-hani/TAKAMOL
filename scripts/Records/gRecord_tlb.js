var actualFrameSize = 'open';

function doAfterLoad_Toolbar() {
    doOnchangeTemplate();
    ds = getDocSet();
    onInitDocSet(ds);

    var frameIdent = window.parent.frames['gIdent'];
    if(frameIdent) {
        var rs = frameIdent.getRecordSet();
        if ( rs ) {
            var browserecord = document.getElementById("browserecord");
            browserecord.style.display = "";
            document.getElementById('back_button').style.display = "";

            var record = rs.getCurrentRecord();
            var selected = false;
            if(rs.getSelectedCount() > 0) {
                selected = true;
            }
            var prevRecord = rs.getPrevRecordFromStartRecord(record, selected);
            var nextRecord = rs.getNextRecordFromStartRecord(record, selected);

            if(!prevRecord){
                var bimg = document.getElementById("browserecord_previous");
                var bimgAction = bimg.getAttribute("onclick"); 
                bimg.className = "inactive";
                bimg.setAttribute("csAction",bimgAction);
                bimg.setAttribute("onclick","");
            }
            if(!nextRecord){
                var bimg = document.getElementById("browserecord_next");
                var bimgAction = bimg.getAttribute("csAction"); 
                bimg.className = "inactive";
                bimg.setAttribute("onclick",bimgAction);
            }
        }
    } else if (window.backToList && current_url.indexOf("frmRecord") == -1) {
        $("#back_button").click(window.backToList);
        $("#back_button").show();
    }
}

function onInitDocSet(ds) {
    if (ds && ds.getCount()>0) {
        //Record is not loaded, so use JQUERY selector contains
        $("div[id*='.TB10']").show();

        $("#btnSignatureNF461").show();
        $("#btnRelatedLogsNF461").show();
    }
}

function doOnchangeTemplate() {
    var formSend = document.forms.send;
    setTemplate(formSend);
    sendForm();
}

function doOnchangeView(){
    var formSend = document.forms.send;
    setTableName(formSend);
    if(formSend.TableName.value != "false"){
        sendForm();
    }
}

function setTableName(formSend){
    var TableNameObj = document.getElementById("allViews");
    if (TableNameObj) {
        var TableName = TableNameObj.value;
        formSend.TableName.value = TableName;
    }
}

function displayDynamicButtons(record) {
    displayInsertAndUpdateButtons(record);
    displayVersionButton(record);
}

function displayVersionButton(record) {
    var isVersionCtrl = record.getAttribute("VersionControl");
    if (isVersionCtrl == "yes" && hasVersionManagement(record.getDBName(), record.getDBTable()) ) {
        $("#tdVersion").show();
    }
    else {
        $("#tdVersion").hide();
    }
    
}

function displayInsertAndUpdateButtons(record) {
    var displayButtons = true;
    try {
        var rs=getRecordSet();
        if (rs  && rs.getDBName() == record.getDBName() && rs.getTableName() == record.getTableName()) {
            displayButtons = false;
        }
    }
    catch (e) {}

    if (displayButtons) {
        var btnAdd = document.getElementById("btnAdd");
        var btnUpdate = document.getElementById("btnUpdate");
        if (btnAdd) {
            btnAdd.style.display="";
        }
        if (btnUpdate) {
            btnUpdate.style.display="";
        }
    }
}

function setTemplate(formSend) {
    var templateObj = document.getElementById("UserForms");
    if (templateObj) {
        var template = templateObj.value;
        formSend.Template.value = template;
    }
}

function getRecordSet() {
    var frameIdent = findFrame('gIdent');
    var RS = frameIdent.getRecordSet();
    return RS;
}

function getRecord() {
    var record = null;
    var frmRecord_container = findFrame('frmRecord_container');
    if (frmRecord_container) {
        try {
            record = frmRecord_container.getRecord();
        }
        catch (e) {}
    }
    if (!record) {
        var RS=getRecordSet();
        if (RS) {
            record = RS.getCurrentRecord();
        }
    }
    return record;
}

function getViewManager() {
    var vm = null;
    var viewtlb =  findFrame('tlb');
    if (viewtlb && viewtlb.location) {
        vm = viewtlb.getViewManager();
    }
    return vm;
}

function addToBasket() {
    var record = getRecord();
    if (record) {
        var basketName = $("#UserBaskets2").val();
        if (basketName == "default" || basketName == "") {
            alert("${tr.YouMustSelectABasket}");
            $("#UserBaskets2").val('default');
        } else {
            record.addToBasket(basketName);
        }
    }
}


function sendMail () {
    var record = getRecord();
    if (record) {
        record.sendMail();
    }
}

function publish () {
    var record = getRecord();
    if (record) {
        record.publish();
    }
}

function printPDF ( printable, printAnnots) {
    var record = getRecord();
    if (record) {
        record.printPDF ( printable, printAnnots);
    }
}

function docReport () {
    var record = getRecord();
    if (record) {
        record.docReport();
    }
}

function annot() {
    var record = getRecord();
    if (record) {
        record.annot();
    }
}

function listURILinks() {
    var record = getRecord();
    if (record) {
        record.listURILinks();
    }
}

function addRecord() {
    var record = getRecord();
    if (record) {
        var vm = getViewManager();
        if (vm) {
            var frmView = vm.getFrame('frmView');
            if (frmView) {
                frmView.cols= "*,0";
            }
        }
        record.add();
    }
}

function setModeUpdate() {
    var record = getRecord();
    if (record) {
        var frame = findFrame('recordView');
        var frameContainer = findFrameRec(frame, 'frmRecord_container');
        if (frameContainer) {
            frame = frameContainer;
        }
        record.show("UPDATE", frame);
    }
}

function showVersion(record) {
    var record = getRecord();
    if (record) {
        var container = document;
        record.showVersion(container);
    }
}

function browseRecord( rNav ) {
    var frameIdent = window.parent.frames['gIdent'];
    var rs = frameIdent.getRecordSet();
    var browserecord;
    if (rNav == "next") {
        browserecord = rs.getNextRecord();
    }else {
        browserecord = rs.getPrevRecord();
    }
    if (browserecord) {
        browserecord.show();
        browserecord.showDocs();
    }
}
