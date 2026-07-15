/* CreateLicense.js - Version $Revision: 1.22 $ */


/**
 * This is the same method to send the command CreateLicense and CreateLicense52,
 *  because it refers to the Form_CreateLicense of this document, which directs
 *  to the right command and template.
 */
function fCreateLicense() {
    
    try {
// Now the creator cannot be known by the client since its certificate is read by the server
//   ${tr.LicenseCreatorName}
//        var creatorname = document.getElementById( "CreatorName" ).value;
//        if (creatorname.length == 0) {
//            alert( "${tr.LicenseCreatorNameEmpty}" );
//        }
//        else {
            var license_owner = document.getElementById( "LicenseOwner" ).value;
            if (license_owner.length == 0) {
                alert( "${tr.LicenseOwnerEmpty}" );
            }
            else {
                // Build the license XML from HTML document
                var license_xml = fBuildLicenseXML();
                // Show the xml sent
                document.getElementById( "LicenseXML" ).value = license_xml;
    
                // Call server to create the license
                var form = document.getElementById( "Form_CreateLicense" );
//                form.UserName.value = creatorname;
                form.Data.value = license_xml;
                fSendCommand_Form( null, form, null );
            }
//        }
    }
    catch (e) {
        alert( "Error during fCreateLicense(): " + e.name + " - " + e.message );
    }
}

function fAddRestraint( tableid, rowindex, restname, label ) {
    var cell_input;
    
    var table = document.getElementById( tableid );
    var row = table.insertRow( rowindex );

    var cell_label = row.insertCell( 0 );
    cell_label.innerHTML = label;
    
    cell_input = row.insertCell( 1 );
    var input = document.createElement( 'INPUT' );
    input.setAttribute( 'type', 'text' );
    input.setAttribute( 'id', tableid + '_rest_' + rowindex );
    input.setAttribute( 'name', restname );
    cell_input.appendChild( input );
    
    return cell_input;
}

function fAddRestraintMaxUsersPerRole( tableid ) {

    var table = document.getElementById( tableid );
    var rowindex = table.rows.length;
    
    var cell_input = fAddRestraint( tableid, rowindex, 'maxusersperrole', '${tr.LicAttr_maxusersperrole}' );
    
    cell_input.appendChild( document.createTextNode(" ") );
    
    var input = document.createElement( 'INPUT' );
    input.setAttribute( 'type', 'text' );
    input.setAttribute( 'id', tableid + '_rest_' + rowindex + '_max' );
    input.setAttribute( 'name', 'maxusersperrole_max' );
    input.setAttribute( 'size', '5' );
    input.setAttribute( 'value', '' );
    input.setAttribute( 'onkeypress', 'return fInputOnlyDigits( event );' );
    cell_input.appendChild( input );
}

function fInputOnlyDigits( evt ) {
    var isdigit = false;
    
    if (evt) {
        var charcode = (evt.which) ? evt.which : evt.keyCode;
        if (charcode >= 48 && charcode <= 57) {
            isdigit = true;
        }
    }
    
    return isdigit;
}

function fBuildLicenseXML() {

    var xmlstr;
    var elt;
    var xml_srv;
    var srv_added;
    var i, r;
    
    xmlstr = "<?xml version=\"1.0\"?>\n";
    xmlstr += "<license>\n";
    
    xmlstr += "  <creatordn>" + document.getElementById( "CreatorDN" ).value + "</creatordn>\n";
    xmlstr += "  <creationdate>" + document.getElementById( "CreationDate" ).value + "</creationdate>\n";
    xmlstr += "  <esversion>" + document.getElementById( "ESVersion" ).value + "</esversion>\n";
    if (document.getElementById( "LicenseType" )) {
        // In license 5.2 (roles) but not in 5.1 (session)
        xmlstr += "  <licensetype>" + document.getElementById( "LicenseType" ).value + "</licensetype>\n";
    }
    xmlstr += "  <licenseowner><![CDATA[" + document.getElementById( "LicenseOwner" ).value + "]]></licenseowner>\n";

    xmlstr += "  <services>\n";

    for (i=0; (elt = document.getElementById( "service_" + i )); i++) {

        xml_srv = "    <service name=\"" + elt.getAttribute( "name" ) + "\">\n";
        srv_added = false;
        for (r=0; (elt = document.getElementById( "service_" + i + "_rest_" + r )); r++) {
        
            if (elt.value.length != 0) {
                if (srv_added == false) {
                    xmlstr += xml_srv;
                    srv_added = true;
                }
                
                xmlstr += "      <restraint ";
                if (elt.name == 'maxusersperrole') {
                    var idmax = "service_" + i + "_rest_" + r + "_max";
                    var eltmax = document.getElementById( idmax );
                    xmlstr += 'max="' + eltmax.value +'" ';
                }
                xmlstr += "name=\"" + elt.name + "\"><![CDATA[" + elt.value + "]]></restraint>\n";
            }
        }
        if (srv_added == true) {
            xmlstr += "    </service>\n";
        }
    }

    xmlstr += "  </services>\n";
    xmlstr += "</license>\n";
    
    return xmlstr;
}


function openStep( vstep ) {
    if (vstep == '2') {
        document.getElementById('DivStepLicenseEditExisting').style.display = "none";
        document.getElementById('DivStepLicenseCreate').style.display = "none";
        document.getElementById('DivStepLicenseGlobalAttrs').style.display = "block";
        document.getElementById('DivStepLicenseServicesSpecific').style.display = "block";
    }
    if (vstep == '3') {
        document.getElementById('LicenseXML').value = "";
        document.getElementById('DivStepLicenseCreate').style.display = "block";
        document.getElementById('DivStepLicenseGlobalAttrs').style.display = "none";
        document.getElementById('DivStepLicenseServicesSpecific').style.display = "none";
        document.getElementById('DivStepLicenseEditExisting').style.display = "none";
    }
}

var DivServiceList = "closed";
var XMLLogs = "opened";

function openServiceList() {
    if (DivServiceList == "closed") {
        document.getElementById('divChooseServiceList').style.display = "block";
        DivServiceList = "closed";
    }
    else {
        document.getElementById('divChooseServiceList').style.display = "none";
        DivServiceList = "opened";  
    }
}

function selectServiceToAdd(srv) {
	var divSelect = "divChooseServiceList";
    var divService = "divService_"+srv;
    
    document.getElementById(divSelect).style.display = "none";
    document.getElementById(divService).style.display = "block";
}

function showHideXML() { 
    if (XMLLogs == "closed") {
        document.getElementById('LicenseXML').style.display = 'block';
        XMLLogs = "opened";
    }
    else {
        document.getElementById('LicenseXML').style.display = 'none';
        XMLLogs = "closed";  
    }
}

function showServiceIfValue( value, service ) {
    if (value != "") {
        document.getElementById("divService_"+service).style.display = "block";
    }
}

function importLicense() { 
    document.forms.Form_ReadLicense.submit();
}
