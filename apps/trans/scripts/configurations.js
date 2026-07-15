var _ID = -1;

function addConf() {
    var action;
    if (_ID > -1) {
        action = 'editconf';
    }
    else {
        action = 'addconf';
    }
    var xmlParam = getXmlPrcHeader( action, 'CSTRANSCONF' );

    var name = document.getElementById( 'Name' ).value;
    var sourceurl = null;
    if (name.length == 0) {
        document.getElementById( 'Name' ).style.backgroundColor = 'red';
        return;
    }
    var protocol = document.getElementById( 'Protocols' ).value;
    if (protocol.length == 0) {
        document.getElementById( 'Protocols' ).style.backgroundColor = 'red';
        return;
    }
    if (document.getElementById( 'Protocols' ).value.indexOf( 'jdbc' ) != -1) {
        sourceurl = document.getElementById( 'sel_database' ).value;
        if (sourceurl.length == 0) {
            document.getElementById( 'sel_database' ).style.backgroundColor = 'red';
            return;
        }
    }
    else {
        sourceurl = document.getElementById( 'SourceURL' ).value;
        if (sourceurl.length == 0) {
            document.getElementById( 'SourceURL' ).style.backgroundColor = 'red';
            return;
        }
        var login = document.getElementById( 'LogIn' ).value;
        if (login.length == 0) {
            document.getElementById( 'LogIn' ).style.backgroundColor = 'red';
            return;
        }
        var password = document.getElementById( 'Password' ).value;
        if (password.length == 0) {
            document.getElementById( 'Password' ).style.backgroundColor = 'red';
            return;
        }
        xmlParam += '<login>' + login + '</login>';
        xmlParam += '<password>' + password + '</password>';
    }


    xmlParam += '<name>' + name + '</name>';
    xmlParam += '<protocol>' + protocol + '</protocol>';
    xmlParam += '<sourceurl>' + sourceurl + '</sourceurl>';
    xmlParam += '<dkey>' + _ID + '</dkey>';
    xmlParam += getXmlPrcFooter( "", 'CSTRANSCONF' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=' + action, xmlParam );
    try {
        if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
            var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
            alert( error );
            return;
        }
        else {
            var frm = document.forms.send;
            frm.srvAction.value = 'getconconf';
            frm.Template.value = 'apps/trans/templates/configurations.htm';
            frm.submit();
        }
    }
    catch (e) {
        e = e.message ? e.message : e;
        alert( e );
    }
}

function deleteConn( id ) {
    if (confirm( "${tr.AreYouSureYouWantToDeleteThisSource?}" )) {
        var xmlParam = getXmlPrcHeader( 'deleteconf', 'CSTRANSCONF' );
        xmlParam += '<id>' + id + '</id>';
        xmlParam += getXmlPrcFooter( "", 'CSTRANSCONF' );
        tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=deleteconf', xmlParam );
        try {
            if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
                var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
                alert( "${tr.SourceNotDeleted}: " + error );
            }
            else {
                document.getElementById( "source_" + id ).style.display = 'none';
            }
        }
        catch (e) {
            alert( e.message );
        }
    }
}

function editConn( id ) {
    clearColor( 'Name' );
    var xmlParam = getXmlPrcHeader( 'getoneconf', 'CSTRANSCONF' );
    xmlParam += '<id>' + id + '</id>';
    xmlParam += getXmlPrcFooter( "", 'CSTRANSCONF' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=getoneconf', xmlParam );
    try {
        var source = tmpXMLDoc.getElementsByTagName( 'source' )[0];
        var name = source.getElementsByTagName( 'name' )[0].firstChild.nodeValue;
        var protocol = source.getElementsByTagName( 'protocol' )[0].firstChild.nodeValue;
        var sourceurl = source.getElementsByTagName( 'url' )[0].firstChild.nodeValue;
        document.getElementById( "Name" ).value = name;
        document.getElementById( "Protocols" ).value = protocol;
        _ID = source.getElementsByTagName( 'dkey' )[0].firstChild.nodeValue;
        if (protocol.indexOf( 'jdbc' ) != -1) {
            var option = document.createElement( "option" );
            option.setAttribute( 'value', sourceurl );
            option.setAttribute( 'selected', 'selected' );
            option.text = sourceurl;
            var sel = document.getElementById( 'sel_database' );
            if (sel.length > 0) {
                sel.removeChild( sel.options[0] );
            }
            sel.add( option );
            sel.disabled = true;
            protocolView();
        }
        else {
            var login = source.getElementsByTagName( 'login' )[0].firstChild.nodeValue;
            var password = source.getElementsByTagName( 'pass' )[0].firstChild.nodeValue;
            document.getElementById( "SourceURL" ).value = sourceurl;
            document.getElementById( "LogIn" ).value = login;
            document.getElementById( "Password" ).value = password;
        }
        document.getElementById( "Protocols" ).disabled = true;
        document.getElementById( "SourceURL" ).disabled = true;
    }
    catch (e) {
        alert( e.message );
    }
}

function reset() {
    _ID = -1;
    protocolView();
    document.getElementById( "Name" ).value = "";
    document.getElementById( "Protocols" ).value = "";
    document.getElementById( "sel_database" ).value = "";
    document.getElementById( "SourceURL" ).value = "";
    document.getElementById( "LogIn" ).value = "";
    document.getElementById( "Password" ).value = "";
    // document.getElementById("Protocols").disabled = false;
    document.getElementById( "SourceURL" ).disabled = false;
    document.getElementById( "sel_database" ).disabled = false;
}

function test() {
    var dbname = document.getElementById( 'sel_database' ).value;
    if (dbname == 'select') {
        alert( '${tr.PleaseSelectAProtocol}' );
        return;
    }
    var xmlParam = getXmlPrcHeader( 'test', 'CSTRANSCONF' );
    xmlParam += '<dbname>' + dbname + '</dbname>';
    xmlParam += getXmlPrcFooter( "", 'CSTRANSCONF' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=test', xmlParam );
    try {
        if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
            var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
            alert( "${tr.ConnectionFailed}: " + error );
            return;
        }
        else {
            alert( "${tr.TestConnectionSucceded}" );
        }
    }
    catch (e) {
        alert( e.message );
    }
}

function connect( id, dbname ) {
    if (confirm( "${tr.AreYouSureYouWantToConnect?}" )) {
        var xmlParam = getXmlPrcHeader( 'connect', 'CSTRANSCONF' );
        xmlParam += '<id>' + id + '</id>';
        xmlParam += '<dbname>' + dbname + '</dbname>';
        xmlParam += getXmlPrcFooter( "", 'CSTRANSCONF' );
        tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=connect', xmlParam );
        try {
            if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
                var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
                alert( "${tr.RequestDenied}: " + error );
            }
            else {
                discOld();
                document.getElementById( "tb_" + id ).className = 'connection_on';
                document.getElementById( "tb_" + id ).setAttribute( '_STATUS', '1' );
            }
        }
        catch (e) {
            alert( e.message );
        }
    }
}

function discOld() {
    var tbs = document.getElementsByTagName( 'table' );
    for (var i = 0; i < tbs.length; i++) {
        var status = tbs[i].getAttribute( '_STATUS' );
        if (status == 1) {
            document.getElementById( tbs[i].id ).className = 'connection_off';
            document.getElementById( tbs[i].id ).setAttribute( '_STATUS', '0' );
        }
    }
}

function checkProtocol() {
    var xmlParam = getXmlPrcHeader( 'getalldatabases', 'CSTRANSCONF' );
    xmlParam += getXmlPrcFooter( "", 'CSTRANSCONF' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=getalldatabases', xmlParam );
    try {
        var database = tmpXMLDoc.getElementsByTagName( 'database' );
        if (database.length > 0) {
            document.getElementById( 'sel_database' ).innerHTML = "";
            for (var i = 0; i < database.length; i++) {
                var option = document.createElement( "option" );
                option.setAttribute( 'value', database[i].firstChild.nodeValue );
                option.text = database[i].firstChild.nodeValue;
                document.getElementById( 'sel_database' ).add( option );
            }
            protocolView();
        }
    }
    catch (e) {
        alert( e.message );
    }
}

function protocolView() {
    document.getElementById( 'databases' ).style.display = "";
    document.getElementById( 'div_srcurl' ).style.display = "none";
    document.getElementById( 'div_login' ).style.display = "none";
    document.getElementById( 'div_password' ).style.display = "none";
}

function standardView() {
    document.getElementById( 'databases' ).style.display = "none";
    document.getElementById( 'div_srcurl' ).style.display = "";
    document.getElementById( 'div_login' ).style.display = "";
    document.getElementById( 'div_password' ).style.display = "";
}

function clearColor( id ) {
    if (document.getElementById( id ).style.backgroundColor == 'red') {
        document.getElementById( id ).style.backgroundColor = '';
    }
}

function clearSavedCriteria() {
    document.getElementById( 'div_criteria' ).innerHTML = '';
}
// /////////////////////////////mapping configurations//////////////////////

function deleteConfiguration( code ) {
    if (confirm( "${tr.AreYouSureYouWantToDeleteThisConfiguration?}" )) {
        var xmlParam = getXmlPrcHeader( 'deleteconfiguration', 'CSTRFCFG' );
        xmlParam += '<CfgCode>' + code + '</CfgCode>';
        xmlParam += getXmlPrcFooter( "", 'CSTRFCFG' );
        tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=deleteconfiguration', xmlParam );
        try {
            if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
                var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
                alert( "${tr.SourceNotDeleted}: " + error );
            }
            else {
                document.getElementById( "id_" + code ).style.display = 'none';
            }
        }
        catch (e) {
            alert( e.message );
        }
    }
}

function viewCfgFields( sCode ) {
    var frm = document.forms.send;
    frm.srvAction.value = 'getCfgFields';
    frm.CfgCode.value = sCode;
    frm.Template.value = 'apps/trans/templates/mngCfgfields.htm';
    frm.submit();
}

function addConfiguration() {
    var frm = document.forms.send;
    frm.srvAction.value = 'addConfiguration';
    frm.Template.value = 'apps/trans/templates/mngTransfer.htm';
    frm.DBs.value = 'true';
    frm.PRFs.value = 'true';
    frm.CfgCode.value = '';
    frm.RefreshFrame.value = '';
    frm.submit();
}

function viewConfiguration( sCode ) {
    var frm = document.forms.send;
    frm.srvAction.value = 'addConfiguration';
    frm.Template.value = 'apps/trans/templates/mngTransfer.htm';
    frm.DBs.value = 'true';
    frm.PRFs.value = 'true';
    frm.CfgCode.value = sCode;
    frm.submit();
}

function refreshLocal() {
    window.location.href = window.location;
}
// /////////////////////////////////query
// functionalities//////////////////////////
function getTableMapping( table, dbname ) {
    var xmlParam = getXmlPrcHeader( 'getmappingandfields', 'CSTRFCFG' );
    xmlParam += '<tablename>' + table + '</tablename>';
    xmlParam += '<dbname>' + dbname + '</dbname>';
    xmlParam += getXmlPrcFooter( "", 'CSTRFCFG' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=getmappingandfields', xmlParam );
    try {
        var mapping = tmpXMLDoc.getElementsByTagName( 'mapping' );
        if (mapping.length > 0) {
            document.getElementById( 'sel_mapping' ).innerHTML = "";
            for (var i = 0; i < mapping.length; i++) {
                var option = document.createElement( "option" );
                option.setAttribute( 'value', mapping[i].firstChild.nodeValue );
                option.text = mapping[i].firstChild.nodeValue;
                document.getElementById( 'sel_mapping' ).add( option );
            }
        }
        var field = tmpXMLDoc.getElementsByTagName( 'Field' );
        if (field.length > 0) {
            document.getElementById( 'sel_field' ).innerHTML = "";
            for (var j = 0; j < field.length; j++) {
                option = document.createElement( "option" );
                option.setAttribute( 'value', field[j].getElementsByTagName( 'name' )[0].firstChild.nodeValue );
                option.text = field[j].getElementsByTagName( 'name' )[0].firstChild.nodeValue;
                document.getElementById( 'sel_field' ).add( option );
                if (field[j].getAttribute( "isukfield" ) == "true") {
                    option.selected = true;
                }
            }
            document.getElementById( 'div_field' ).style.display = "";
        }
    }
    catch (e) {
        alert( e.message );
    }
}

function saveQry() {
    var frm = document.forms.send;
    var qryCode = prompt( "${tr.Query Name} ?" );
    if (qryCode == null) {
    	// Clic cancel on dialog
        return;
    }
    if (! qryCode) {
    	// OK with an empty name
        alert( "${tr.PleaseEnterAQueryName}" );
        return;
    }
    frm.qryCode.value = qryCode;

    var qryTBname = checkEmpty( 'sel_table' );
    if (!qryTBname) {
        return;
    }
    else {
        frm.qryTBname.value = qryTBname;
        var fieldvalue = document.getElementById( "sel_field" ).value;
        frm.ukField.value = fieldvalue;
    }

    var mapCode = checkEmpty( 'sel_mapping' );
    if (!mapCode) {
        return;
    }
    else {
        frm.mapCode.value = mapCode;
    }

    var criteria = "";
    if (window.parent.frames["view"].es) {
        criteria = window.parent.frames["view"].es.calcFTQuery();
    }
    else {
        criteria = document.getElementById( 'div_criteria' ).innerHTML;
    }
    if (! criteria) {
        return;
    }
    
    frm.where.value = criteria;
    frm.srvAction.value = 'addqry';
    frm.submit();
    document.getElementById( 'div_criteria' ).innerHTML = '';
}

function defineQry() {
    var frm = document.forms.initQry;
    var strMode = 'new';
    var crit = document.getElementById( 'div_criteria' ).innerHTML;
    if (crit.length > 0) {
        frm.where_qry.value = crit;
        strMode = 'define';
    }
    frm.mode.value = strMode;
    var qryTBname = checkEmpty( 'sel_table' );
    if (!qryTBname) {
        return;
    }
    else {
        frm.TableName.value = qryTBname;
    }
    frm.DBName.value = _DBName;
    frm.submit();
}

function doQry() {
    var frm = document.forms.qry;
    var qryTBname = checkEmpty( 'sel_table' );
    if (!qryTBname) {
        return;
    }
    else {
        frm.TableName.value = qryTBname;
    }
    var criteria = "";
    if (window.parent.frames["view"].es) {
        criteria = window.parent.frames["view"].es.calcFTQuery();
        frm.Where.value = criteria;
    }
    if (! criteria) {
        return;
    }
    
    frm.submit();
    document.getElementById( 'div_criteria' ).innerHTML = criteria;
}

function checkEmpty( id ) {
    var objName = document.getElementById( id ).value;
    if (objName.length == 0) {
        document.getElementById( id ).style.backgroundColor = 'red';
        alert( "${tr.AllFieldsAreMandatory}" );
        return false;
    }
    return objName;
}
function deleteQuery( id ) {
    if (!document.getElementById( "chk_" + id ).checked) {
        if (confirm( "${tr.AreYouSureYouWantToDeleteThisQuery?}" )) {
            var xmlParam = getXmlPrcHeader( 'deletequery', 'CSTRANSQRY' );
            xmlParam += '<dkey>' + id + '</dkey>';
            xmlParam += getXmlPrcFooter( "", 'CSTRANSQRY' );
            tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=deletequery', xmlParam );
            try {
                if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
                    var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
                    alert( error );
                    return;
                }
                else {
                    document.getElementById( 'tr_' + id ).style.display = 'none';
                }
            }
            catch (e) {
                e = e.message ? e.message : e;
                alert( e );
            }
        }
    }
}

function viewQuery( id, tbname ) {
    var frm = document.forms.defQry;
    frm.dkey_qry.value = id;
    frm.where_qry.value = document.getElementById( 'qry_' + id ).textContent;
    frm.TableName.value = tbname;
    frm.mode.value = 'edit';
    frm.submit();
}

function checkDays( inoutObj, id ) {

    if (inoutObj.value != "") {
        document.getElementById( "chk_scheduler_" + id ).disabled = false;
    }
    else {
        document.getElementById( "chk_scheduler_" + id ).checked = false;
        document.getElementById( "chk_scheduler_" + id ).disabled = true;
    }

}

function checkScheduler( checkObj, id ) {
    var bret = false;
    var action = "start";
    if (checkObj.checked) {
        var schedPeriod = document.getElementById( "schedule_" + id ).value;
        if (schedPeriod != "") {
            if (confirm( "${tr.AreYouSureYouWantToStartTheExecutionOfScheduler?}" )) {
                document.getElementById( "schedule_" + id ).disabled = false;
                bret = true;
                action = "start";
            }
        }
        else {
            alert( "${tr.PleaseFillThePeriodicityOfTheSchedulerBeforeStartingit}" );
            checkObj.checked = false;
        }
    }
    if (!checkObj.checked) {
        if (confirm( "${tr.AreYouSureYouWantToStopTheExecutionOfScheduler?}" )) {
            document.getElementById( "schedule_" + id ).value = "";
            bret = true;
            action = "stop";
        }
    }
    if (bret) {
        var xmlParam = '<dkey>' + id + '</dkey>';
        xmlParam += '<action>' + action + '</action>';
        var schedDay = 0;
        if (document.getElementById( "schedule_" + id ).value != "") {
            schedDay = document.getElementById( "schedule_" + id ).value;
        }
        xmlParam += '<scheduleExec>' + schedDay + '</scheduleExec>';
        editQry( xmlParam, "scheduler", id );
    }
}

function editScheduler( params ) {
    var xmlParam = getXmlPrcHeader( 'editscheduler', 'CSTRANSQRY' );
    xmlParam += params;
    xmlParam += getXmlPrcFooter( "", 'CSTRANSQRY' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=editscheduler', xmlParam );
    try {
        if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
            var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
            throw error;
        }
    }
    catch (e) {
        e = e.message ? e.message : e;
        alert( e );
    }
}

function verifyNumeric( obj, event, id ) {
    var ret = false;
    if (event == undefined) {
        event = window.event;
    }
    var charCode = -1;
    if (document.all) {
        charCode = event.keyCode;
    }
    else {
        charCode = event.charCode;
    }

    if (event.keyCode === 13) {
        setQryScheduler( obj.value, id );
    }
    else if (event.keyCode == 8) {
        ret = true;
    }
    else {
        var filter = '0123456789';
        if (filter.indexOf( String.fromCharCode( charCode ) ) > -1) {
            ret = true;
        }
    }
    return ret;
}

function setQryScheduler( objval, id ) {
    var xmlParam = '<dkey>' + id + '</dkey>';
    if (objval == "") {
        objval = 0;
    }
    xmlParam += '<scheduleExec>' + objval + '</scheduleExec>';
    editQry( xmlParam, "scheduler", id );
}
function setQryStatus( checkObj, id ) {
    var xmlParam = '<dkey>' + id + '</dkey>';
    if (checkObj.checked) {
        xmlParam += '<status>1</status>';
    }
    else {
        xmlParam += '<status>0</status>';
    }

    editQry( xmlParam, "status", id, checkObj );

}

function setMapCode( checkObj, id ) {
    var xmlParam = '<dkey>' + id + '</dkey>';
    xmlParam += '<mappingCode>' + checkObj.value + '</mappingCode>';
    editQry( xmlParam );
}

function enableDisableFields( id, checked ) {
    document.getElementById( "check_oldDataArch_" + id ).disabled = !checked;
    document.getElementById( "check_oldDataDel_" + id ).disabled = !checked;
    document.getElementById( "sel_moveFiles_" + id ).disabled = !checked;
    document.getElementById( "sel_mapCode_" + id ).disabled = !checked;
    document.getElementById( "img_showLog_" + id ).disabled = !checked;
    document.getElementById( "chk_scheduler_" + id ).disabled = !checked;
    document.getElementById( "schedule_" + id ).disabled = !checked;
    document.getElementById( "img_showLog_" + id ).setAttribute( '_status', checked );
    document.getElementById( "img_exec_" + id ).setAttribute( '_status', checked );

}

function setQryOldDataArch( checkObj, id ) {
    var xmlParam = '<dkey>' + id + '</dkey>';
    if (checkObj.checked) {
        xmlParam += '<oldDataArch>1</oldDataArch>';
    }
    else {
        xmlParam += '<oldDataArch>0</oldDataArch>';
    }
    editQry( xmlParam );

}

function setQryOldDataDel( checkObj, id ) {
    var xmlParam = '<dkey>' + id + '</dkey>';
    if (checkObj.checked) {
        xmlParam += '<oldDataDel>1</oldDataDel>';
    }
    else {
        xmlParam += '<oldDataDel>0</oldDataDel>';
    }
    editQry( xmlParam );

}

function setMoveFiles( selObj, id ) {
    var xmlParam = '<dkey>' + id + '</dkey>';
    xmlParam += '<moveFiles>' + selObj.value + '</moveFiles>';
    editQry( xmlParam, "moveFiles", id, selObj );
}

function editQry( params, from, id, obj ) {
    var xmlParam = getXmlPrcHeader( 'editquery', 'CSTRANSQRY' );
    xmlParam += params;
    xmlParam += getXmlPrcFooter( "", 'CSTRANSQRY' );
    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=editquery', xmlParam );
    try {
        if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
            var error = tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
            alert( error );
            return;
        }
        else {
            if (from) {
                if (from == "status") {
                    enableDisableFields( id, obj.checked );
                }
                if (from == "moveFiles") {
                    if (obj.value == "yes") {
                        // Customer wants to "delete source record" by default
                        if (!document.getElementById( "check_oldDataDel_" + id ).checked) {
                            document.getElementById( "check_oldDataDel_" + id ).checked = true;
                        }
                        setQryOldDataDel( document.getElementById( "check_oldDataDel_" + id ), id );
                        // If moving files, "archiving" is of course "yes"
                        if (!document.getElementById( "check_oldDataArch_" + id ).checked) {
                            document.getElementById( "check_oldDataArch_" + id ).checked = true;
                        }
                        setQryOldDataArch( document.getElementById( "check_oldDataArch_" + id ), id );
                    }
                }
                if (from == "scheduler") {
                    editScheduler( params );
                }
            }
        }
    }
    catch (e) {
        alert( e.message );
    }
}

var intervalID;

function isOtherThreadRunning() {
    var bret = false;
    var imgs = document.getElementsByTagName( "img" );
    for (var i = 0; i < imgs.length; i++) {
        if (imgs[i].getAttribute( '_checking' ) && imgs[i].getAttribute( '_checking' ) == "true") {
            bret = true;
            break;
        }
    }
    return bret;
}
function execute( id ) {
    if (document.getElementById( "check_oldDataArch_" + id ).checked || document.getElementById( "check_oldDataDel_" + id ).checked) {
        var img = document.getElementById( "img_exec_" + id );

        if (img.getAttribute( '_status' ) == "true") {
            if (isOtherThreadRunning()) {
                alert( "${tr.OtherThreadAlreadyStarted}" );
            }
            else {
                if (confirm( "${tr.AreYouSureYouWantToStartTheExecution?}" )) {
                    img.src = 'apps/hds/images/cleaner/loading-balls.gif';
                    img.title = '${tr.Executing}';
                    enableDisableFields( id, false );

                    var xmlParam = getXmlPrcHeader( 'executetransfer', 'CSTRANSQRY' );
                    xmlParam += '<dkey>' + id + '</dkey>';
                    xmlParam += getXmlPrcFooter( "", 'CSTRANSQRY' );
                    tmpXMLDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=executetransfer', xmlParam );
                    try {

                        if (tmpXMLDoc.getElementsByTagName( 'error' )[0]) {
                            throw tmpXMLDoc.getElementsByTagName( 'error' )[0].firstChild.nodeValue;
                        }
                        else {
                            img.setAttribute( "_checking", "true" );
                            updateStatusTransfer( id );
                            intervalID = window.setInterval( dosetinterval, 1000, id, intervalID );
                        }
                    }
                    catch (e) {
                        e = e.message ? e.message : e;
                        alert( e );
                    }
                }
            }

        }
    }
    else {
        alert( "${tr.PleaseChooseAtLeastAnActionBeforeStartingTheTransfer}" );
    }
}

function dosetinterval( id, intervalID ) {
    var img = document.getElementById( "img_exec_" + id );
    try {
        if (img.getAttribute( "_checking" ) == "true") {
            updateStatusTransfer( id );
        }
    }
    catch (e) {
        window.clearInterval( intervalID );
    }
}

function updateExecute( id ) {
    var img = document.getElementById( "img_exec_" + id );
    img.src = 'images/arrow_right.gif';
    img.title = "${tr.Execute}";
    img.setAttribute( '_status', true );
}

function updateStatusTransfer( id ) {
    var xmlParam = getXmlPrcHeader( 'getstatustransfer', 'CSTRANSQRY' );
    xmlParam += '<dkey>' + id + '</dkey>';
    xmlParam += getXmlPrcFooter( "", 'CSTRANSQRY' );

    xmlDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=getstatustransfer', xmlParam );
    var res = xmlDoc.getElementsByTagName( 'trans' )[0];

    var stat = res.getAttribute( "status" );
    checkThreadStatus( res, stat, id );
}
function checkThreadStatus( res, stat, id ) {
    var img = document.getElementById( "img_exec_" + id );
    switch (stat) {
        case "RUNNING":// running
            img.setAttribute( "_checking", "true" );
            break;
        case "TERMINATED":// terminated
            img.setAttribute( "_checking", "false" );
            updateExecute( id );
            enableDisableFields( id, true );
            showHistory( res );
            break;
        case "NOTSTARTED":// not started yet
            img.setAttribute( "_checking", "false" );
    }
}

function showHistory( res ) {
    var childHandle; // this needs to be global
    childHandle = window.open( "ShowPage?Template=apps/trans/Templates/transHistory.htm", "_blank", "scrollbars=yes, resizable=yes, top=100, left=200, width=900, height=500" );
    childHandle.onload = function() {
        // This is called by Firefox, but not by IE 11
        setTimeout( function() {
            fillHistory( res, childHandle, 'archive' );
        }, 100 );
        setTimeout( function() {
            fillHistory( res, childHandle, 'delete' );
        }, 100 );
    }
    // This allows IE to display results too, and never mind if FF does it twice
    setTimeout( function() {
        fillHistory( res, childHandle, 'archive' );
    }, 100 );
    setTimeout( function() {
        fillHistory( res, childHandle, 'delete' );
    }, 100 );
}

function fillHistory( res, win, action ) {
    var actions = res.getElementsByTagName( action );
    if (actions.length > 0) {
        var records = actions[0].getElementsByTagName( 'record' );
        if (records.length > 0) {
            var Scontent = "";
            var Fcontent = "";
            for (var i = 0; i < records.length; i++) {
                var rec = records[i];
                if (rec.getAttribute( 'errormessage' ) != "") {
                    Fcontent += "<div> - " + rec.firstChild.nodeValue + "<br/>" + rec.getAttribute( 'errormessage' ) + "</div><br/>";
                }
                else {
                    Scontent += "<div> - " + rec.firstChild.nodeValue + "</div><br/>";
                }
            }
            win.document.getElementById( 'tab_1_' + action ).innerHTML = Scontent;
            win.document.getElementById( 'tab_2_' + action ).innerHTML = Fcontent;
        }

        var totalContent = "<div> - " + "${tr.Total}: " + actions[0].getAttribute( 'total' ) + "</div><br/>";
        totalContent += "<div> - " + "${tr.Success}: " + actions[0].getAttribute( 'success' ) + "</div><br/>";
        totalContent += "<div> - " + "${tr.Fail}: " + actions[0].getAttribute( 'fail' ) + "</div><br/>";
        win.document.getElementById( 'tab_3_' + action ).innerHTML = totalContent;

        if (actions[0].getAttribute( 'success' ) == 0 || records.length == 0) {
            setError( "success", win.document.getElementById( 'tab_1_' + action ), action );
        }
        if (actions[0].getAttribute( 'fail' ) == 0 || records.length == 0) {
            setError( "fail", win.document.getElementById( 'tab_2_' + action ), action );
        }
    }
    else {
        setError( "", win.document.getElementById( 'div_' + action ), action );
    }
}


function setError( tab, obj, action ) {
    var msg;
    if (action == 'archive') {
        if (tab == 'success') {
            msg = "${tr.NoSuccessHistory}";
        }
        else if (tab == 'fail') {
            msg = "${tr.NoFailedHistory}";
        }
        else {
            msg = "${tr.NoActionsAvailable}";
        }
    }
    else {
        if (tab == 'success') {
            msg = "${tr.NoSuccessHistory}";
        }
        else if (tab == 'fail') {
            msg = "${tr.NoFailedHistory}";
        }
        else {
            msg = "${tr.NoActionsAvailable}";
        }
    }
    var content = "<div class='error-div'><img src='icons/icon16/warning.png'/>" + msg + "</div>";
    obj.innerHTML = content;
}

function showLog( code ) {
    var xmlParam = getXmlPrcHeader( 'getlog', 'CSTRANSEXEC' );
    xmlParam += '<queryCode>' + code + '</queryCode>';
    xmlParam += getXmlPrcFooter( "", 'CSTRANSEXEC' );

    xmlDoc = OpenXmlHttpRpcSync( 'TransUtilities?srvAction=getlog', xmlParam );
    var res = xmlDoc.getElementsByTagName( 'trans' )[0];
    showHistory( res );
}

function XMLToString( xml ) {
    var sXml = null;
    if (window.ActiveXObject) {
        sXml = xml.xml;
    }
    else {
        sXml = new XMLSerializer().serializeToString( xml );
    }
    return sXml;
}
// /////////////////////////////////other
// functionalities//////////////////////////
function OpenXmlHttpRpcSync( vServlet, vParam ) {
    var async = false;
    var xmlHttpHdsTpl = XmlHttp.create();
    xmlHttpHdsTpl.open( "POST", vServlet, async );
    // xmlHttpHdsTpl.setRequestHeader('Content-Type',
    // 'application/x-www-form-urlencoded');
    xmlHttpHdsTpl.setRequestHeader( 'charset', 'UTF-8' );
    // xmlHttpHdsTpl.setRequestHeader('Content-Type', 'text/html;
    // charset='+xmlHttpRpcCharset+';');
    xmlHttpHdsTpl.setRequestHeader( 'RequestType', 'XmlHttpStream' );
    if (vParam) {
        xmlHttpHdsTpl.send( vParam );
    }
    else {
        xmlHttpHdsTpl.send( '' );
    }
    var fctXMLDoc = XmlDocument.create();

    fctXMLDoc.loadXML( xmlHttpHdsTpl.responseText );

    return fctXMLDoc;
}