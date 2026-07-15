var actualFrameSize = 'open';
function field_onchangeField(field){
    enableSendButonsOnModifiedRecord(field.getRecord());

}


function enableSendButonsOnModifiedRecord(record) {
    var isEnabled = record.getModifiedFields().length>0;
    enableSendButons(isEnabled);
}

function enableSendButons(isEnabled) {
    $("input[type^='button']").each(function( index, item ) {
        if (isEnabled) {
            if ($(item).hasClass("disabled")) {
                $(item).removeClass( "disabled" )
                .attr("onclick", $(item).attr("csonclick"));
            }
        }
        else {
            if (!$(item).hasClass("disabled")) {
                $(item).addClass( "disabled" )
                .attr("csonclick", $(item).attr("onclick"))
                .attr("onclick", "");
            }
        }
    });

    $("img[name^='submit']").each(function( index, item ) {
        if (isEnabled) {
            if ($(item).hasClass("disabled")) {
                $(item).removeClass( "disabled" )
                .mouseover(function(){this.className = 'over';})
                .mouseout(function(){this.className = 'out';})
                .attr("onclick", $(item).attr("csonclick"));
            }
        }
        else {
            if (!$(item).hasClass("disabled")) {
                $(item).addClass( "disabled" )
                .mouseover(function(){this.className='out disabled';})
                .mouseout(function(){this.className='out disabled';})
                .attr("csonclick", $(item).attr("onclick"))
                .attr("onclick", "");
            }
        }
    });
}




function doAfterLoad_Toolbar() {
    doOnchangeTemplate();
    ds = getDocSet();
    onInitDocSet(ds);
    
    var frameIdent = window.parent.frames['gIdent'];
    if(frameIdent){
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
    }
}

function onInitDocSet(ds) {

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
        formSend.Template.value = template;
    }
}


function getRecordSet() {
    return findFrame('frmIdents_container').getRecordSet();
}

function getViewManager()  {
    return findFrame('tlb').getViewManager();
}


function getRecord() {
    var record = null;
    var frmUpdate_container = findFrame('frmUpdate_container');
    if (frmUpdate_container) {
        try {
            record = frmUpdate_container.getRecord();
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


function copy(key) {
    var form = document.forms.work;
    var formSave = document.forms.save;
    var record = getRecord();
    if (record) {
        record.copy(form, formSave);
    }
}

function upload(dbName, tableName, code) {
    displayUploadView(true);
    var record = getRecord();
    if (record) {
        record.upload();
    }
}



function paste(key) {
    var form = document.forms.work;
    var record = getRecord();
    if (record) {
        record.paste(form);
    }
}




function setLinkView() {
    var docsView = findFrame('docsView');
    var frmView = docsView.parent.document.getElementById('frmView');
    if (frmView.cols == "*,0" || frmView.cols == "*,250" || frmView.cols == "*,555" || docsView.document.body.offsetWidth < 500) {
        frmView.cols = '*,680';
    }

    var frmThmb = docsView.document.getElementById('frmDocs');
    if(frmThmb.cols == "0,*,0" || frmThmb.cols == "0,0,*"){
        frmThmb.cols = "250,*,0";
    }
}

function scan( mode, force) {
    var docsView = findFrame('docsView');
    var frmView = docsView.parent.document.getElementById('frmView');
    frmView.cols = '*,0';
    
    displayUploadView(true);
    var record = getRecord();
    if (record) {
        record.scan(mode, force);
    }
}


function showVersion(record) {
    var record = getRecord();
    if (record) {
        var container = document;
        record.showVersion(container);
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


function annot(dbName, tableName, code) {
    var record = getRecord();
    if (record) {
        record.annot();
    }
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





function sendAndConfirmOK() {
    send();
}

function sendAndUpdate() {
    findFrame('frmUpdate_container').sendAndUpdate();
}

function resetRecord() {
    document.forms[0].reset();
    reset();
}


function setModeView() {
    var record = getRecord();
    if (record) {
        var frame = findFrame('recordView');
        var frameContainer = findFrameRec(frame, 'frmUpdate_container');
        if (frameContainer) {
            frame = frameContainer;
        }
        record.show("VIEW", frame);
    }
}




function setUpdDefaultVersion(defVersion){
    var tdVersionType=document.getElementById("tdVersionType");
    if (tdVersionType) {
        var versionArray=tdVersionType.getElementsByTagName("option");
        for(var i=0;i<versionArray.length;i++){
            if(versionArray[i].value==defVersion){
                versionArray[i].selected="true";
            }
        }
        setVersion(defVersion)
    }
}

function displayDynamicButtons(record) {
	//debugger;
    displayViewButton(record);
    displayDocumentButtons(record);
    displayVersionButton(record);
}



function displayDocumentButtons(record) {
    var isDocuments = record.getAttribute("documents");
    var divDocuments = document.getElementById(record.getId()+".TB2");
    if (divDocuments) {
        var styleD = (isDocuments == "yes")?"":"none";
        divDocuments.style.display=styleD;
    }
}



function displayVersionButton(record) {
    var isVersionCtrl = record.getAttribute("VersionControl");
    if (isVersionCtrl == "yes" && hasVersionManagement(record.getDBName(), record.getDBTable())) {
        $("#tdVersion").show();
        $("#tdVersionType").show();
    }
    else {
        $("#tdVersion").hide();
        $("#tdVersionType").hide();
    }
}





function displayViewButton(record) {
    var displayButton = true;
    try {
        var rs=getRecordSet();
        if (rs  && rs.getDBName() == record.getDBName() && rs.getTableName() == record.getTableName()) {
            displayButton = false;
        }
    }
    catch (e) {}

    if (displayButton) {
        var btnView = document.getElementById("btnView");
        if (btnView) {
            btnView.style.display="";
        }
    }
}

function getTags(){
    var objUri = getUri();
    var url = 'ESTAG?srvAction=getCategories&Template=apps/core/templates/tags/taggedCategories.htm&uri='+objUri;
    var left = (screen.width - 500)/2;
    var top = (screen.height - 500)/2;
    var width = '440';
    var height = '350';
    window.open(url,'Categories');

}


function openLinkURI(){
    setLinkView();
    var objUri = getUri();
    var url = 'ESURIUtilities?command=getLinkUri&Template=apps/core/templates/uri/frmLinkURI.htm&URI='+objUri;
    var docsView = findFrame('docsView');
    var frmThmb = docsView.document.getElementById('frmDocs');
    frmThmb.cols = "0,*,0";
    window.open(url, 'frmDoc');

}

function getUri(){
    var record = getRecord();
    var objUri = "esdb:///"+record.getDBName()+"/"+record.getTableName()+"/"+record.getCleanKey();
    var prfuri = record.getProfileURI();
    if(prfuri != null && prfuri!=""){
        var lastSep = prfuri.lastIndexOf("/") +1;
        var prfLength = prfuri.length;
        if(prfLength<=lastSep){
            prfuri+=record.getCleanKey();
        }
        objUri = prfuri;
    }
    return objUri;
}

function modalWin(url, winName, left, top, width, height) {
    if (window.showModalDialog) {
        var features = 'dialogHeight:' + height + 'px';
        features += ';dialogLeft:' + left + 'px';
        features += ';dialogTop:' + top + 'px';
        features += ';dialogWidth:' + width + 'px';
        features += ';status:no';
        features += ';help:no';
        wd = window.showModalDialog(url, this, features);
    } else {
        var features = 'left=' +left+ ',top='+ top;
        features+= ',width=' + width + ',height=' + height;
        features+= ',toolbar=no,menubar=no,status=no,resizable=no,modal=yes';
        wd = window.open(url, winName, features);
        wd.focus();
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

function browseRecord( rNav ) {
    var frameIdent = window.parent.frames['gIdent'];
    var rs = frameIdent.getRecordSet();
    var checked = true;
    var record = getRecord();
    if (record) {
        checked = record.autoSave();
    }
    if (checked) {
        if (rNav == "next") {
            var browserecord = rs.getNextRecord();
        }else {
            var browserecord = rs.getPrevRecord();
        }
        if (browserecord) {
            browserecord.show(Record.MODE_UPDATE);
            browserecord.showDocs();
        }
    }
}

