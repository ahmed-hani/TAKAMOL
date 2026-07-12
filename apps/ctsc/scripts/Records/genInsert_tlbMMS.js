var actualFrameSize = 'open';

function doAfterLoad_Toolbar() {
    doOnchangeTemplate();
    var frameIdent = window.parent.frames['gIdent'];
    if(frameIdent){
        var RS = frameIdent.getRecordSet();
        if(RS) {
            document.getElementById('back_button').style.display = "";
        }
    }
}

function doOnchangeTemplate() {
    var formSend = document.forms.send;
    setTemplate(formSend);
    sendForm();
}

function setTemplate(formSend) {
    var templateObj = document.getElementById("UserForms");
    if (templateObj) {
        var template = templateObj.value;
        if (template) {
            formSend.Template.value = template;
            var activeformdesc = templateObj.options[templateObj.options.selectedIndex].getAttribute("csFormDesc");
            if(activeformdesc && formSend.UserSelectedForm){
                formSend.UserSelectedForm.value = activeformdesc;
            }
        }
    }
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

function getViewManager() {
    var vm = null;
    var viewtlb =  findFrame('tlb');
    if (viewtlb) {
        vm = viewtlb.getViewManager();
    }
    return vm;
}

function addRecord() {
    var checked = true;
    var record = getRecord();
    if (record) {
        checked = record.autoSave();
        if (checked) {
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
}

function copy() {
    var formSave = document.forms.save;
    var record = getRecord();
    record.copy(null, formSave)
}

function paste() {
    var record = getRecord();
    record.paste(null);
}


function callResize() {
    changeSize(actualFrameSize);
    var imgToClick = document.getElementById('OpenCloseTlb');
    if(actualFrameSize == 'close'){
        imgToClick.src = 'images/Records/tlb_close.gif';
        actualFrameSize = 'open';
    }
    else {
        imgToClick.src = 'images/Records/tlb_open.gif';
        actualFrameSize = 'close';
    }
}

function changeSize(currState) {
    var currLink = parent.document.getElementById('frmInsert_main');
    var divToDisplay = parent.frames['frmInsert_tlb'];
    if(currState == 'open'){
        currLink.rows = '13,*';
        divToDisplay.hideAllIcons();
    }
    else if (currState == 'close') {
        currLink.rows = '40,*';
        divToDisplay.showAllIcons();
    }
}

function hideAllIcons() {
    document.getElementById('iconsTable').style.display = 'none';
    document.getElementById('div_validation').style.display = 'none';
}

function showAllIcons() {
    document.getElementById('iconsTable').style.display = 'block';
    document.getElementById('div_validation').style.display = 'block';
}


function sendAndConfirmOK() {
    send();
}


function resetRecord() {
    doOnchangeTemplate();
}


function updateButton() {

    var imag = document.getElementById('SendAndUpdate');
    if (imag) {

        var record = getRecord();
        var useCounter = record.getAttribute('UseCounter');
        if (useCounter == "yes") {

            imag.style.display = "";
            imag.style.cursor = "pointer";
            imag.onclick = sendAndUpdate;
            imag.src = "icons/icon22/docKeep.gif";
        }
        else {
            imag.style.display = "none";
        }
    }
}

function closeUpdateAfterCancel(){
    var msgConfirm = confirm("${tr.ConfirmQuitWithoutSave}");
    if(msgConfirm == true){
        manageView(VM.VIEW_NOPREVIEW);
        var frameIdent = window.parent.frames['gIdent'];
        var rs = frameIdent.getRecordSet();
        if(rs) {
            rs.refresh();
        }
    }
}





 function upload(dbName, tableName, code) {
    var record = getRecord();
    if (record.key) {
        displayUploadView(true);
        record.upload();
    }else{
    	sendAndConfirmOK();
    }
}