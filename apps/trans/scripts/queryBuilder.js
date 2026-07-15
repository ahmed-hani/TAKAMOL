if (!es) {
    var es = {};
}

var RECORD;

$.datepicker.setDefaults( {
    dateFormat : "yy-mm-dd"
} );

$( document ).ready( function() {
    es.getSchema();
    $( "#main" ).change( es.handleSelectOption );

} );

es.setloadRecord = function( bVal ) {
    $( "#bLoadRecord" ).val( bVal );
};

es.isRecordLoaded = function() {
    return $( "#bLoadRecord" ).val();
};

es.prepEmptyQuery = function() {
    $( "#main" ).append( es.addFieldDiv( {} ) );
};

es.prepSubQueryLayOut = function( options ) {
    var span = $( "<span class='block' />" );
    if (options.del) {
        $( "<span class='left'>&nbsp;</span>" ).appendTo( span );
    }
    $( "<span class='right' />" ).appendTo( span );
    return span;
};

es.addFieldDiv = function( options ) {
    var span = es.prepSubQueryLayOut( options );
    var right = $( "span.right", span );
    right.append( es.addNewField( options ) );
    return span;
};

es.addNewField = function( options ) {
    var div = $( "<div />" );
    var img = $( "<img class='delete' src='" + ES_CONTEXT + "/icons/icon12/delete.gif' />" );
    img.click( es.handleDelete );
    if (options.del) {
        div.append( img );
    }
    div.append( es.prepSelect( options ) );
    return div;
};

es.prepSelect = function( options ) {
    var select = "<select class='fields'";
    if (_MODE == 'edit') {
        select += " disabled='true' ";
    }
    select += "/>";
    var sel = $( select );
    sel.append( "<option value=''></option>" );
    sel.append("<optgroup label='" + OPERATORS + "'>"
        + "<option value='_AND' class='oper'>" + AND_OPER + "</option>"
        + "<option value='_OR' class='oper'>" + OR_OPER + "</option>"
        + "</optgroup>");

    if (es && es.coreInfo) {
        var grp = $( "<optgroup label='" + FIELDS + "' />" );
        sel.append( grp );
        var fields = es.coreInfo.getElementsByTagName( 'Field' );
        for (var i = 0; i < fields.length; i++) {
            var field = fields[i].getElementsByTagName( 'name' )[0].firstChild.nodeValue;
            grp.append( "<option class='field' value='" + field + "'>" + field + "</option>" );
        }
        var isLoaded = es.isRecordLoaded();
        if (isLoaded == "false" && es.coreInfo.getElementsByTagName( 'table' )[0]) {
            var tablefields = es.coreInfo.getElementsByTagName( 'table' )[0].getElementsByTagName( 'field' );
            var divRecord = document.getElementById( "Record.R2" );
            for (var i = 0; i < tablefields.length; i++) {
                var group = "";
                var control = "";
                var separ = "";
                var name = tablefields[i].getElementsByTagName( 'name' )[0].firstChild.nodeValue;
                var desc = tablefields[i].getElementsByTagName( 'desc' )[0].firstChild.nodeValue;
                if (tablefields[i].getElementsByTagName( 'group' )[0].firstChild) {
                    group = tablefields[i].getElementsByTagName( 'group' )[0].firstChild.nodeValue;
                }
                if (tablefields[i].getElementsByTagName( 'control' )[0].firstChild) {
                    control = tablefields[i].getElementsByTagName( 'control' )[0].firstChild.nodeValue;
                }
                var type = tablefields[i].getElementsByTagName( 'type' )[0].firstChild.nodeValue;
                var sqlType = tablefields[i].getElementsByTagName( 'sqlType' )[0].firstChild.nodeValue;
                var size = tablefields[i].getElementsByTagName( 'size' )[0].firstChild.nodeValue;
                var multi = tablefields[i].getElementsByTagName( 'multi' )[0].firstChild.nodeValue;
                if (tablefields[i].getElementsByTagName( 'separ' )[0].firstChild) {
                    separ = tablefields[i].getElementsByTagName( 'separ' )[0].firstChild.nodeValue;
                }
                var mandatory = tablefields[i].getElementsByTagName( 'mandatory' )[0].firstChild.nodeValue;
                var counter = i + 1;
                var hiddenfields = "<table><tr>";
                hiddenfields += " <td   id='Record.R2.F" + counter + "'   csDesc='" + desc + "' csName='" + name + "'";
                hiddenfields += " csGroup='" + group + "'";
                hiddenfields += " csControl='" + control + "'";
                hiddenfields += " csType='" + type + "'";
                hiddenfields += " csSqlType='" + sqlType + "'";
                hiddenfields += " csSqlSize='" + size + "'";
                hiddenfields += " csMulti='" + multi + "'";
                hiddenfields += " csSep='" + separ + "'";
                hiddenfields += "  csMandatory='" + mandatory + "'>" + counter;
                hiddenfields += " </td></tr></table>";
                divRecord.innerHTML += hiddenfields;
                es.setloadRecord( true );

            }
            RECORD = new Record();
            RECORD.init( 'R2', Record.MODE_SEARCH_SQL );
        }

    }
    if (options && options.value) {
        sel.val( options.value );
    }
    return sel;
};

es.prepOperSelect = function( options ) {
    var select = "<select class='operators'";
    if (_MODE == 'edit') {
        select += " disabled='true' ";
    }
    select += "/>";
    var sel = $( select );
    sel.append( "<option value='EQ'>=</option>" );
    sel.append( "<option value='NEQ'>! =</option>" );
    sel.append( "<option value='[]'>[ ]</option>" );
    sel.append( "<option value=']['>] [</option>" );
    sel.append( "<option value='GT'>&gt;</option>" );
    sel.append( "<option value='GTE'>&gt;=</option>" );
    sel.append( "<option value='LT'>&lt;</option>" );
    sel.append( "<option value='LTE'>&lt;=</option>" );
    sel.append( "<option value='ISNULL'>Null</option>" );
    sel.append( "<option value='ISNOTNULL'>NotNull</option>" );
    if (options && options.value) {
        sel.val( options.value );
    }
    return sel;
};

var counter = 0;
es.prepCritSpan = function( sel, critVal ) {
    counter++;
    var span = $( "<span class='criteria' />" );
    span.append( es.prepOperSelect() );
    var fieldName = sel.val();
    var solrField = es.getFieldType( fieldName );
    var fieldType = solrField != null ? solrField : "string";
    var fieldControl = es.getControlProp( fieldName, 'control' );
    var input = "<input class='inp1'";
    if (_MODE == 'edit') {
        input += " disabled='true' ";
    }
    input += "/>";
    var inp = $( input );
    inp.attr( "_fn", fieldName );
    inp.attr( "id", fieldName + "_" + counter );
    if (fieldType == "date" || fieldControl == "date") {
        var dFormat = es.getControlProp( fieldName, 'visibleFormat' );
        if (dFormat.indexOf( "yyyy" ) > -1) {
            dFormat = dFormat.replace( "yyyy", "yy" );
        }
        $.datepicker.setDefaults( {
            dateFormat : dFormat.toLowerCase()
        } );
        inp.datepicker();
        inp.attr( "_type", "date" );
        inp.attr( "control", "date" );
        span.append( inp );
    }
    else if (fieldControl == "list") {
        var view = es.getControlProp( fieldName, 'view' );
        if (view == "combo") {
            var select = "<select";
            if (_MODE == 'edit') {
                select += " disabled='true' ";
            }
            select += "/>";
            var sele = $( select );
            sele.attr( "_type", fieldType );
            sele.attr( "control", "list" );
            if (es && es.coreInfo) {
                var grp = $( "<optgroup label='" + _CONTROL_LIST + "' />" );
                sele.append( grp );
                var fields = es.coreInfo.getElementsByTagName( 'Field' );
                for (var i = 0; i < fields.length; i++) {
                    if (fields[i].getElementsByTagName( 'name' )[0].firstChild.nodeValue == fieldName) {
                        var items = fields[i].getElementsByTagName( 'item' );
                        for (var i = 0; i < items.length; i++) {
                            var item = items[i].getElementsByTagName( 'value' )[0].firstChild.nodeValue;
                            var option = "";
                            option += "<option class='field' value='" + item + "'";
                            if (critVal == item) {
                                option += "selected";
                            }
                            option += ">" + item + "</option>";
                            grp.append( option );
                        }
                    }
                }
            }
            span.append( sele );
        }
        else if (view == "standard") {
            inp.on( "input", es.getTerms );
            inp.attr( "_type", fieldType );
            inp.attr( "readOnly", "true" );
            inp.attr( "control", "list" );

            var img1 = $( "<img class='crtlImg'>" );
            img1.attr( "src", "icons/icon16/cancel.gif" );
            if (_MODE != 'edit') {
                img1.attr( "onclick", 'es.clearField("' + fieldName + '_' + counter + '")' );
            }

            var img2 = $( "<img class='crtlImg'>" );
            img2.attr( "src", "icons/icon16/help.gif" );
            if (_MODE != 'edit') {
                img2.attr( "onclick", 'es.openListCtrl("' + fieldName + '", "' + fieldName + '_' + counter + '")' );
            }
            span.append( inp );
            span.append( img1 );
            span.append( img2 );
        }
    }
    else if (fieldControl == "link") {
        var view = es.getControlProp( fieldName, 'view' );
        if (view == "combo") {
            var select = "<select";
            if (_MODE == 'edit') {
                select += " disabled='true' ";
            }
            select += "/>";
            var sele = $( select );
            sele.attr( "_type", fieldType );
            sele.attr( "control", "link" );
            if (es && es.coreInfo) {
                var grp = $( "<optgroup label='" + _CONTROL_LINK + "' />" );
                sele.append( grp );
                var fields = es.coreInfo.getElementsByTagName( 'Field' );
                for (var i = 0; i < fields.length; i++) {
                    if (fields[i].getElementsByTagName( 'name' )[0].firstChild.nodeValue == fieldName) {
                        var items = fields[i].getElementsByTagName( 'item' );
                        for (var i = 0; i < items.length; i++) {
                            var item = items[i].getElementsByTagName( 'value' )[0].firstChild.nodeValue;
                            var option = "";
                            option += "<option class='field' value='" + item + "'";
                            if (critVal == item) {
                                option += "selected";
                            }
                            option += ">" + item + "</option>";
                            grp.append( option );
                        }
                    }
                }
            }
            span.append( sele );
        }
        else if (view == "standard") {
            inp.attr( "readOnly", "true" );
            inp.on( "input", es.getTerms );
            inp.attr( "_type", fieldType );
            inp.attr( "control", "link" );

            var img1 = $( "<img class='crtlImg'>" );
            img1.attr( "src", "icons/icon16/cancel.gif" );
            if (_MODE != 'edit') {
                img1.attr( "onclick", 'es.clearField("' + fieldName + '_' + counter + '")' );
            }
            var img2 = $( "<img class='crtlImg'>" );
            img2.attr( "src", "icons/icon16/application_go.gif" );
            if (_MODE != 'edit') {
                img2.attr( "onclick", 'es.openLinkCtrl("' + fieldName + '", "' + fieldName + '_' + counter + '")' );
            }

            span.append( inp );
            span.append( img1 );
            span.append( img2 );
        }
    }
    else {
        inp.on( "input", es.getTerms );
        inp.attr( "_type", fieldType );
        inp.attr( "control", "" );
        span.append( inp );
    }
    sel.after( span );
};

function openNewWindow( url, title, width, height ) {
    var left = (screen.width - width) / 2;
    var top = (screen.height - height) / 2;
    var wd;

    var features = 'left=' + left + ',top=' + top;
    features += ',width=' + width + ',height=' + height;
    features += ',toolbar=no,menubar=no,status=no,scrollbars=no,resizable=yes';

    wd = window.open( url, title, features );
    wd.focus();
    return wd;
}

es.openLinkCtrl = function( obj, id ) {

    var field = RECORD.getField( obj );
    // field.assist();
    try {
        var control = field.getControl( ControlLink, 0 );
        field_setCurrent( field );

        field.setCurrentControl( control );
    }
    catch (e) {
        alert( e );
    }
    var tbname = es.getControlProp( obj, 'tbname' );
    var dbname = es.getControlProp( obj, 'dbname' );
    var ismulti = "false";
    if (es.getControlProp( obj, 'ismulti' ) == "checked") {
        ismulti = "true";
    }
    openNewWindow( "ShowPage?UseFM=yes&Template=apps/trans/templates/link/frmLink.htm&DBName=" + dbname + "&IsMulti=" + ismulti + "&id=" + id + "&TableName=" + tbname + "&objId=",
                    "${tr.SelectionLink}", 700, 360 );
};

es.clearField = function( obj ) {
    document.getElementById( obj ).value = '';
};


es.openListCtrl = function( obj, id ) {
    var listname = es.getControlProp( obj, 'listname' );
    var dbname = es.getControlProp( obj, 'dbname' );
    var ismulti = "no";
    if (es.getControlProp( obj, 'ismulti' ) == "checked") {
        ismulti = "yes";
    }
    openNewWindow( "ControlManager?command=getList&Template=apps/trans/Templates/list/list.htm&ListName=" + listname + "&DBName=" + dbname + "&Multi=" + ismulti + "&Sep=/&values=&id=" + id
                    + "&FieldName=" + obj + "&FieldDesc=", "${tr.SelectionList}", 700, 360 );
};

es.getFieldType = function( fieldName ) {
    var type = "";
    var fields = es.coreInfo.getElementsByTagName( 'Field' );
    for (var i = 0; i < fields.length; i++) {
        var field = fields[i].getElementsByTagName( 'name' )[0].firstChild.nodeValue;
        if (field == fieldName) {
            type = fields[i].getAttribute( 'type' );
        }
    }
    return type;
};

es.getControlProp = function( fieldName, property ) {
    var ret = "";
    var fields = es.coreInfo.getElementsByTagName( 'Field' );
    for (var i = 0; i < fields.length; i++) {
        var field = fields[i].getElementsByTagName( 'name' )[0].firstChild.nodeValue;
        if (field == fieldName) {
            var prop = fields[i].getElementsByTagName( 'control' )[0].getAttribute( property );
            if (prop) {
                ret = prop;
            }
        }
    }
    return ret;
};


es.getTerms = function( event ) {
    var inp = $( event.target );
    var ft = inp.attr( "_type" );
    if (ft.indexOf( "string" ) == -1 && ft.indexOf( "text" ) == -1) {
        return;
    }
    inp.attr( "list", "suggestions" );
    $( "datalist" ).html( "" );
    var coreName = es.core.replace( /\//g, "" );
    var fn = inp.attr( "_fn" );
    var val = inp.val();
    $.get( ES_CONTEXT + "/apps/esci/" + coreName + "/terms?wt=json&shards.qt=/terms&terms.fl=" + fn + "&terms.prefix=" + encodeURIComponent( val ), function( data ) {
        var a = [];
        var terms = data.terms[fn];
        if ($.isArray( terms )) {
            for (var i = 0; i < terms.length; i = i + 2) {
                a.push( "<option>" + terms[i] + "</option>" );
            }
        }
        else {
            for (term in terms) {
                a.push( "<option>" + term + "</option>" );
            }
        }
        $( "datalist" ).html( "<select>" + a.join( "" ) + "</select>" );
    }, "json" );
};

es.getSchema = function() {
    try {
        $.get( "TransUtilities?srvAction=getAllTableFields&tbname=" + _TABLENAME + "&getDescFields=" + _GetDescFields, function( data ) {
            es.coreInfo = data;
            es.getSchemaOK = true;
            es.loadTranslations();
            es.prepEmptyQuery();
            if (_MODE == 'edit' || _MODE == 'define') {
                es.drawQuery( $( "#main" ), $( "#qryWhere" ).html() );
            }
        }, "xml" );
    }
    catch (e) {
        alert( e );
    }
};

es._addPlusButton = function( parent ) {
    var img = $( "<img class='add' src='" + ES_CONTEXT + "/icons/icon12/add.gif' />" );
    img.click( es.handleAdd );
    parent.append( $( "<div />" ).append( img ) );

};

es.handleSelectOption = function( event ) {
    var elt = event.target;
    var sel;
    if (elt) {
        if (elt.value == "")
            return;
        sel = $( elt );
    }
    else {
        sel = event;
    }


    var sel = $( elt );
    var parent = $( elt ).parent();

    if (sel.hasClass( "fields" )) {
        // handle "fields" select value change
        if (elt.value == "_AND" || elt.value == "_OR") {
            var sib = $( ".block, .criteria", parent );
            if (sib && sib.length > 0 && sib.hasClass( "criteria" )) {
                sib.remove();
                sib = null;
            }
            if (!sib || sib.length == 0) {
                var span = es.addFieldDiv( {
                    del : true
                } );
                var right = $( ".right", span );
                right.append( es.addNewField( {
                    del : true
                } ) );
                es._addPlusButton( right );
                sel.parent().append( span );
            }
        }
        else {
            var sib = $( ".block, .criteria", parent );
            if (sib && sib.length > 0) {
                if (sib.hasClass( "block" ) || sib.hasClass( "criteria" )) {
                    sib.remove();
                    es.prepCritSpan( sel );
                }
                else {
                    sib.show();
                }
            }
            else {
                es.prepCritSpan( sel );
            }
        }
        sel.data( "previous", sel.val() );
    }
    else if (sel.hasClass( "operators" )) {
        // handle "operators" select value change
        var inp2 = $( ".inp2", parent );
        if (elt.value == "[]" || elt.value == "][") {
            if (inp2.length == 0) {
                inp2 = es._cloneInputField( parent );
                parent.append( inp2 );
            }
        }
        else {
            if (inp2.length > 0) {
                inp2.remove();
            }
        }
    }
};

es.handleAdd = function( event ) {
    if (_MODE != 'edit') {
        var elt = $( event.target ).parent();
        var span = es.addNewField( {
            del : true
        } );
        elt.before( span );
    }
};

es.handleDelete = function( event ) {
    if (_MODE != 'edit') {
        $( event.target ).parent().remove();
    }
};

es.calcQuery = function() {
    $( "span.right", "#main" ).data( "proc", false );
    es.qryObj = [];
    div = document.createElement( "div" );
    es.doOneStep( $( "#main" ), es.qryObj );
    return es.qryObj;
};

es.setAttribute = function( obj, name, value ) {
    newatt = document.createAttribute( name );
    newatt.nodeValue = value;
    obj.setAttributeNode( newatt );
}

es.createCriterion = function( oper, field, value ) {
    var criterion = document.createElement( "criterion" );
    es.setAttribute( criterion, "oper", oper );
    es.setAttribute( criterion, "field", field );
    newtext = document.createTextNode( value );
    criterion.appendChild( newtext );
    return criterion;
};

var div;
es.doOneStep = function( elt, obj, crit_obj ) {
    if ($(elt).is("span.criteria") 
        || $(elt).is("img") 
        || ($(elt).is("span.left")) 
        || ($(elt).is("span.right") && $(elt).data("proc"))) {
        return;
    }
   var simpleCrit = true;
    if ($( elt ).is( "select" )) {
        var option = $( "option:selected", elt );
        if (option.hasClass( "oper" )) {
            var criteria = document.createElement( "criteria" );
            es.setAttribute( criteria, "oper", $( elt ).val().substr( 1 ) );
            if (crit_obj) {
                crit_obj.appendChild( criteria );
            }
            objOper = {
                type : "oper",
                value : $( elt ).val().substr( 1 ),
                subQuery : []
            };
            obj.push( objOper );
            var next = $( elt ).next();
            es.doOneStep( next, objOper.subQuery, criteria );
            if (crit_obj) {
                div.appendChild( crit_obj );
            }
            else {
                div.appendChild( criteria );
            }
            next.data( "proc", true );
        }
        else if (option.hasClass( "field" )) {
            var fldObj = {};
            fldObj.type = "field";
            fldObj.fieldName = $( elt ).val();
            var sel = $( "select", $( elt ).next() );
            fldObj.oper = sel.val();
            var inp = $( "input", $( elt ).next() );
            if ($( inp[0] ).attr( 'control' )) {
                if ($( inp[0] ).attr( 'control' ).indexOf( 'link' ) > -1 || $( inp[0] ).attr( 'control' ).indexOf( 'list' ) > -1) {
                    var vals = inp[0].value.split( '/' );
                    var criterion = document.createElement( "criteria" );
                    if (vals.length > 1) {
                        es.setAttribute( criterion, "oper", "OR" );
                    }
                    simpleCrit = false;
                    for (var i = 0; i < vals.length; i++) {
                        var subCriterion = es.createCriterion( "EQ", $( elt ).val(), vals[i] );
                        criterion.appendChild( subCriterion );
                    }
                }
            }
            else if (sel.next().is( "select" )) {
                if (sel.next().attr( 'control' ).indexOf( 'link' ) > -1 || sel.next().attr( 'control' ).indexOf( 'list' ) > -1) {
                    var criterion = document.createElement( "criteria" );
                    var val = sel.next().val();
                    simpleCrit = false;
                    var subCriterion = es.createCriterion( "EQ", $( elt ).val(), val );
                    criterion.appendChild( subCriterion );
                }
            }
            else {
                fldObj.inp1 = inp[0].value;
                if (inp.length == 2) {
                    fldObj.inp2 = inp[1].value;
                    var criterion = document.createElement( "criteria" );
                    es.setAttribute( criterion, "oper", "AND" );
                    if (sel.val() == '[]') {
                        var subCriterion = es.createCriterion( "gt;", $( elt ).val(), fldObj.inp1 );
                        criterion.appendChild( subCriterion );

                        var subCriterion = es.createCriterion( "lt;", $( elt ).val(), fldObj.inp2 );
                        criterion.appendChild( subCriterion );
                    }
                    else if (sel.val() == '][') {
                        var subCriterion = es.createCriterion( "lt;", $( elt ).val(), fldObj.inp1 );
                        criterion.appendChild( subCriterion );

                        var subCriterion = es.createCriterion( "gt;", $( elt ).val(), fldObj.inp2 );
                        criterion.appendChild( subCriterion );
                    }
                }
                else {
                    var criterion = es.createCriterion( sel.val(), $( elt ).val(), fldObj.inp1 );
                }
            }
            if (inp.attr( "_type" ) == "date") {
                fldObj.date = true;
                var criterion = es.createCriterion( sel.val(), $( elt ).val(), inp[0].value );
            }
            if (crit_obj) {
                crit_obj.appendChild( criterion );
            }
            else if (simpleCrit) {
                var criteria = document.createElement( "criteria" );
                criteria.appendChild( criterion );
                div.appendChild( criteria );
            }
            else {
                div.appendChild( criterion );
            }

            obj.push( fldObj );
        }
    }
    else {
        if ($( elt ).is( "span.right" )) {
            $( elt ).data( "proc", true );
        }
        var children = $( elt ).children();
        for (var i = 0; i < children.length; i++) {
            var child = children[i];
            es.doOneStep( $( child ), obj, crit_obj );
        }
    }
    return div.innerHTML.replace( /"/g, "'" );
};

es.calcFTQuery = function() {
    $( "span.right", "#main" ).data( "proc", false );
    es.qryObj = [];
    div = document.createElement( "div" );
    var xml = es.doOneStep( $( "#main" ), es.qryObj );
    return xml;
};

es.drawQuery = function( elt, content ) {
    if (!content)
        return;
    var parseXml;

    if (window.DOMParser) {
        parseXml = function( xmlStr ) {
            return (new window.DOMParser()).parseFromString( xmlStr, "text/xml" );
        };
    }
    else if (typeof window.ActiveXObject != "undefined" && new window.ActiveXObject( "Microsoft.XMLDOM" )) {
        parseXml = function( xmlStr ) {
            var qryObj = new window.ActiveXObject( "Microsoft.XMLDOM" );
            qryObj.async = "false";
            qryObj.loadXML( xmlStr );
            return qryObj;
        };
    }
    else {
        parseXml = function() {
            return null;
        }
    }

    var qryObj = parseXml( content );
    if (qryObj) {
        $( elt ).html( "" );
        var criteria = qryObj.getElementsByTagName( 'criteria' )[0];
        if (criteria) {
            es.buildQueryElts( criteria, $( elt ) );
        }
    }
};

es._cloneInputField = function( parent ) {
    var inp1 = $( ".inp1", parent );
    var inp2 = $( "<input class='inp2' />" );
    inp2.attr( "_fn", inp1.attr( "_fn" ) );
    inp2.attr( "_type", inp1.attr( "_type" ) );
    inp2.attr( "class", "inp2" );
    if (inp2.attr( "_type" ) == "date") {
        inp2.datepicker();
    }
    return inp2;
};

es.buildQueryElts = function( obj, parent ) {
    var selValue;
    if (obj.tagName == "criteria" && obj.getAttribute( 'oper' )) {
        selValue = "_" + obj.getAttribute( 'oper' );
    }
    else if (obj.tagName == "criterion") {
        selValue = obj.getAttribute( 'field' );
    }
    else {
        obj = obj.childNodes[0];
        selValue = obj.getAttribute( 'field' );
    }
    if (parent.attr( "id" ) == "main") {
        obj.elt = es.addFieldDiv( {
            value : selValue
        } );
    }
    else {
        obj.elt = es.addNewField( {
            del : true,
            value : selValue
        } );
    }

    if (obj.tagName == "criterion") {
        var sel = $( "select.fields", obj.elt );
        sel.val( obj.getAttribute( 'field' ) );
        var criterion = obj.firstChild.nodeValue;
        es.prepCritSpan( sel, criterion );
        var operSel = $( "select.operators", obj.elt );
        var oper = obj.getAttribute( 'oper' );

        operSel.val( oper );
        var inp1 = $( ".inp1", obj.elt );
        var criterion = obj.firstChild.nodeValue;
        inp1.val( criterion );
    }
    parent.append( obj.elt );
    if (obj.tagName == "criteria") {

        var layOut = es.prepSubQueryLayOut( {
            del : true
        } );
        var selPar = $( "select.fields", obj.elt ).parent();
        selPar.append( layOut );
        var span = $( "span.right", layOut );
        var childObj = obj.childNodes;
        for (var i = 0; i < childObj.length; i++) {
            es.buildQueryElts( childObj[i], span );
        }
        es._addPlusButton( span );
    }



    // es.buildQueryElts(criteria[0], parent)

    /*var selValue = obj.type == "oper" ? "_" + obj.value : obj.fieldName;
    if (parent.attr("id") == "main") {
        obj.elt = es.addFieldDiv({value: selValue});
    } else {
        obj.elt = es.addNewField({del: true, value: selValue});
    }
    if (obj.type == "field") {
        var sel = $("select.fields", obj.elt);
        es.prepCritSpan(sel);
        var operSel = $("select.operators", obj.elt);
        operSel.val(obj.oper);
        var inp1 = $(".inp1", obj.elt);
        inp1.val(obj.inp1);
        if (obj.inp2) {
            var span = $("span.criteria", obj.elt);
            var inp2 = es._cloneInputField(span);
            inp2.val(obj.inp2);
            span.append(inp2);
        }
    }
    parent.append(obj.elt);
    if (obj.subQuery) {
        var layOut = es.prepSubQueryLayOut({del: true});
        var selPar = $("select.fields", obj.elt).parent();
        selPar.append(layOut);
        var span = $("span.right", layOut);
        obj.subQuery.forEach(function(sub) {
            es.buildQueryElts(sub, span);
        });
        es._addPlusButton(span);
    }*/
};


es.loadTranslations = function() {
    if (!es.core)
        return;
    var coreName = es.core.replace( /\//g, "" );
    $.get( ES_CONTEXT + "/rest/esci/" + coreName + "/trans", function( data ) {
        function trans( obj ) {
            for (key in obj) {
                if (typeof obj[key] == "function" || key == "graph")
                    continue;
                if (typeof obj[key] == "object") {
                    trans( obj[key] );
                }
                else {
                    if (key == "label" || key == "title") {
                        var lbl = obj[key];
                        var val = data[lbl];
                        obj[key] = val ? val : lbl;
                    }
                }
            }
        }
        trans( es );
        $( ".tr-label" ).each( function() {
            var lbl = $( this ).html();
            var val = data[lbl];
            $( this ).html( val || lbl );
        } );
        es.loadTranslationsOK = true;
        if (window.opener && window.opener.esOpenerField && es.getSchemaOK) {
            es.drawQuery( $( "#main" ), window.opener.esOpenerField.val() );
        }
    }, "json" );
};