/*
Méthodes statiques essentielles et attributs

    * getElementById(x). Retourne la balise dont l'ID est x.
    * innerHTML. Attribut pour lire ou assigner le contenu d'un ID.
    * getElementsByName(x). Retourne la NodeList (liste de noeuds), dont les Nodes (noeuds) sont créés à partir des balises dont la classe (ou nom de balise pour XML) est x.
    * item(n). Retourne l'élément en position n dans une NodeList.
    * firstChild. Attribut désignant le premier élément enfant dans le Node, lequel est retourné par item(n).
    * nextSibling. L'élément suivant. S'utilise après firstChild.

Méthodes dynamiques essentielles

    * createElement(type, nom). Crée un élément et retourne un objet Element (un type de Node).
    * appendChild(Node). Ajoute un élément à l'instance, en tant que dernier enfant.
    * insertBefore(Node, Node).
    * removeChild(Node).
    * setAttribute(nom, valeur). Ajoute un attribut à l'élément.

Exemple d'utilisation avec JavaScript

var anchorList = document.getElementsByTagName("a") ; 
for (var i = 0; i < anchorList.length ; i++)
{ 
 alert("href: " + anchorList[i].href + "\n"); 
}
*/

//------ Command result
var TAG_RESULT            = "CaptureResult";
//------ Job tags
var TAG_JOB               = "Job";
var TAG_DESCRIPTION       = "Description";
var TAG_STARTPRIORITY     = "StartPriority";
var TAG_THREADPRIORITY    = "ThreadPriority";
var TAG_MODIFIED          = "Modified";
var TAG_STEPS             = "Steps";
//------ Step tags
var TAG_STEP              = "Step";
var TAG_INDEX             = "Index";
var TAG_NAME              = "Name";
var TAG_STOPONERROR       = "StopOnError";
var TAG_DELINONSUCCESS    = "DeleteInputOnSuccess";
var TAG_DELOUTONERROR     = "DeleteOutputOnError";
var TAG_INPUT             = "Input";
var TAG_DTU               = "DTU";
var TAG_OUTPUT            = "Output";
var TAG_VALIDATIONMESSAGE = "ValidationMessage";
//------ Dataset tags
var TAG_DATASET           = "Dataset";
var TAG_NAME              = "Name";
var TAG_CLASSNAME         = "ClassName";
var TAG_URI               = "URI";
var TAG_VALIDATIONMESSAGE = "ValidationMessage";
var TAG_POSSIBLETYPES     = "PossibleTypes";
var TAG_TYPE              = "Type";
//------ DTU tags
var TAG_DTU               = "DTU";
var TAG_NAME              = "Name";
var TAG_CLASSNAME         = "ClassName";
var TAG_DEFDBNAME         = "DefDBName";
var TAG_DEFTABLENAME      = "DefTableName";
var TAG_DEFPROFILENAME    = "DefProfileName";
var TAG_VALIDATIONMESSAGE = "ValidationMessage";
var TAG_POSSIBLETYPES     = "PossibleTypes";
var TAG_TYPE              = "Type";
//------ Common tags
var TAG_PROPERTIES        = "Properties";


//-------- Show / Hide menus, windows, ...

function fOpenWindow( div_id ) {
    fCloseCurrentWindow();
    if (div_id) {
        document.getElementById( div_id ).style.display = "block";
        document.getElementById('dialogBoxBg').style.display = "block";
        fMakeWindowCurrent( div_id );
        s_JustOpenedWindowId = div_id;
    }
}

function fCloseWindow( div_id ) {
    var old_current = fCloseCurrentWindow();
    if (old_current != div_id) {
        document.getElementById( div_id ).style.display = "none";
        document.getElementById('dialogBoxBg').style.display = "none";
    }
}

function IsWindowOpen( div_id ) {
	return (div_id == s_OpenedWindowId) ? true : false;
}

var s_OpenedWindowId = null;
var s_JustOpenedWindowId = null;

document.onclick = fOnDocumentClick;
function fOnDocumentClick( modz_event ) {
    var event
    var elt;
    
    if (modz_event) {
        event = modz_event;
        elt = event.target;
    }
    else {
        event = window.event;
        elt = event.srcElement;
    }
    
    if (s_JustOpenedWindowId != null) {
        s_JustOpenedWindowId = null;
    }
    else if (elt && s_OpenedWindowId != null) {
        var opened = document.getElementById( s_OpenedWindowId );
        if (opened != elt && !fIsChildOf( elt, opened )) {
            fCloseCurrentWindow();
        }
    }
}

function fMakeWindowCurrent( div_id ) {
    s_OpenedWindowId = div_id;
}

function fCloseCurrentWindow() {
    var id_to_close = s_OpenedWindowId;
    
    if (id_to_close != null) {
        s_OpenedWindowId = null;

        var obj = document.getElementById( id_to_close );
        if (obj) {
            obj.style.display = "none";
            document.getElementById('dialogBoxBg').style.display = "none";
        }
    }
    
    return id_to_close;
}


//-------- Send commands to server

/**
 * Ask the definition of the current edited job
 */
function fGetCurrentJob() {
    var form = document.getElementById( "Form_GetCurrentJob" );
    fSendCommand_Form( url, form, null );
}


/**
 * Save the current job definition into the job store.
 */
function fSaveCurrentJobDef() {
    fSendCommand_Method( "Capture?Action=Build&Cmd=PutJob", fSaveCurrentJobDef_Result, TAG_RESULT );
}

function fSaveCurrentJobDef_Result( result ) {
    // Do not display Save button
    var tlbbut_attrs_up = document.getElementById( "But_SaveJobDef_up" );
    var tlbbut_attrs_down = document.getElementById( "But_SaveJobDef_down" );
    tlbbut_attrs_up.style.display = "none";
    tlbbut_attrs_down.style.display = "none";
}


/**
 * Insert a step into the job
 */
function fInsertNewStep( step_index, insert_location ) {
    var form = document.getElementById( "Form_InsertStep" );
    form.StepIndex.value = step_index;
    form.Location.value = insert_location;
    fSendCommand_Form( null, form, null );
}


/**
 * Delete a step into the job
 */
function fDeleteStep( step_index, delete_location ) {
    var form = document.getElementById( "Form_DeleteStep" );
	form.StepIndex.value = step_index;
	form.Location.value = delete_location;
    fSendCommand_Form( null, form, null );
}

function fTestJobAndLaunch(){
    fSubmitJobByName( "" );
}


//-------- Events for Property change

function fSuffix( step_index, inout ) {
	var suffix;

	if (step_index == "")
		suffix = "";
	else if (inout == "")
		suffix = "_" + step_index;
	else
		suffix = "_" + step_index + "_" + inout;

	return suffix;
}

function fBuildDisplayPropId( owner, prop_name, step_index, inout ) {
	
	var suffix = fSuffix( step_index, inout );
	var disp_id = "Disp_" + owner + prop_name + suffix;
	
	return disp_id;
}

function fBuildInputPropId( owner, prop_name, step_index, inout ) {
	
	var suffix = fSuffix( step_index, inout );
	var input_id = "Input_" + owner + prop_name + suffix;
	
	return input_id;
}

function fURL( owner, step_index, inout ) {
	var url;
	
	if (owner == "Job") {
		url = "Capture?Action=Build&Cmd=ChangeJob";
	}
	else if (owner == "Step") {
		url = "Capture?Action=Build&Cmd=ChangeStep&StepIndex=" + step_index;
	}
	else if (owner == "DTU") {
		url = "Capture?Action=Build&Cmd=ChangeDTU&StepIndex=" + step_index;
	}
	else if (owner == "DS") {
		url = "Capture?Action=Build&Cmd=ChangeDataset&StepIndex=" + step_index + "&InOut=" + inout;
	}
	else {
		alert( "Unknown element's owner to send property change (jobcreation.sj - fUrl" );
		url = "";
	}
	
	return url;
}


/**
 * Change a property
 */
function fPropertyChanged( disptype, owner, prop_name, step_index, inout ) {
	
    var url = fURL( owner, step_index, inout );
    var input_id = fBuildInputPropId( owner, prop_name, step_index, inout );
    var prop_value;
    
    if (disptype == "check") {
    	prop_value = document.getElementById( input_id ).checked;
    }
    else {
    	prop_value = document.getElementById( input_id ).value;
    }
    
	url += "&PropertyName=" + prop_name + "&PropertyValue=" + prop_value;
	
    fSendCommand_Method( url, fRefreshJob, TAG_JOB );
}


/**
 * Change the type of the DTU
 */
function fChangeDTUType( step_index, name, classname ) {
	/*
	var url = "Capture?Action=Build&Cmd=ChangeDTUType&StepIndex=" + step_index + "&Name=" + name + "&ClassName=" + classname;
    fSendCommand_Method( url, fRefreshJob, TAG_JOB );
    fCloseCurrentWindow();
    */
    var form = document.getElementById( "Form_GetCurrentJob" );
	var url = "Capture?Action=Build&Cmd=ChangeDTUType&StepIndex=" + step_index + "&Name=" + name + "&ClassName=" + classname;
    fSendCommand_Form( url, form, null );

}


/**
 * Change the type of the Dataset
 */
function fChangeDatasetType( step_index, inout, name, classname ) {
	/*
    var url = "Capture?Action=Build&Cmd=ChangeDatasetType&StepIndex=" + step_index + "&InOut=" + inout + "&Name=" + name + "&ClassName=" + classname;
    fSendCommand_Method( url, fRefreshJob, TAG_JOB );
    fCloseCurrentWindow();
    */
    var form = document.getElementById( "Form_GetCurrentJob" );
    var url = "Capture?Action=Build&Cmd=ChangeDatasetType&StepIndex=" + step_index + "&InOut=" + inout + "&Name=" + name + "&ClassName=" + classname;
    fSendCommand_Form( url, form, null );
}


//-------- General HTML refresh

/**
 * Refresh the HTML DOM job tree from the XML JobDef received from the server
 */
function fRefreshJob( job_node ) {
    var val;

    // Refresh Job Properties
    var properties = fGetChildren( job_node, TAG_PROPERTIES );
    for (var i=0; i < properties.length; i++) {
    	
    	var node = properties.item(i);
        if (node.nodeType == 1) {
            fRefreshProperty( "Job", node, "", "" );
        }
    }

    // Refresh steps
    var steps = fGetChildren( job_node, TAG_STEPS );
    for (var i=0; i < steps.length; i++) {
        
        var step = steps.item(i);
        if (step.nodeType == 1 && step.nodeName == TAG_STEP) {
            fRefreshStep( step );
        }
    }
    
    // Refresh Save button
    var tlbbut_attrs_up = document.getElementById( "But_SaveJobDef_up" );
    var tlbbut_attrs_down = document.getElementById( "But_SaveJobDef_down" );
    var modif = fGetChildText( job_node, TAG_MODIFIED );
    tlbbut_attrs_up.style.display = (modif == "true") ? "block" : "none";
    tlbbut_attrs_down.style.display = (modif == "true") ? "block" : "none";
}

/**
 * Refresh one step
 */
function fRefreshStep( step_node ) {
    var step_index = fGetChildText( step_node, TAG_INDEX );
    var node;
    var val;

    // Refresh Step Properties
    var properties = fGetChildren( step_node, TAG_PROPERTIES );
    for (var i=0; i < properties.length; i++) {
    	
    	var node = properties.item(i);
        if (node.nodeType == 1) {
        	fRefreshProperty( "Step", properties.item(i), step_index, "" );
        }
    }

    // Update the components
    node = fGetChild( fGetChild( step_node, TAG_INPUT ), TAG_DATASET );
    if (node) {
        fRefreshDataset( node, step_index, "In" );
    }
    node = fGetChild( step_node, TAG_DTU );
    if (node) {
        fRefreshDTU( node, step_index );
    }
    node = fGetChild( fGetChild( step_node, TAG_OUTPUT ), TAG_DATASET );
    if (node) {
        fRefreshDataset( node, step_index, "Out" );
    }
}


function fRefreshDTU( dtu, step_index ) {
    var suffix = step_index;
    var xml_val;
    
    var Id_Img_DTU         = "Img_DTU_" + suffix;
    var Id_Div_Name        = "Div_Name_" + suffix;
    var Id_TlbBut_Attrs    = "TlbBut_Attrs_" + suffix;
    var Id_TlbBut_Types    = "TlbBut_Types_" + suffix;
    var Id_CtxMnu_DTU      = "CtxMnu_DTU_" + suffix;

    var div_img = document.getElementById( Id_Img_DTU );
    if (div_img) {
        
        // The given DTU exists, modify it
        var xml_name = fGetChildText( dtu, TAG_NAME );
        var xml_classname = fGetChildText( dtu, TAG_CLASSNAME );
        var xml_validmsg = fGetChildText( dtu, TAG_VALIDATIONMESSAGE );
        var xml_nodelist_types = fGetChildren( dtu, TAG_POSSIBLETYPES );
        
        var div_name = document.getElementById( Id_Div_Name );
        var tlbbut_attrs = document.getElementById( Id_TlbBut_Attrs );
        var tlbbut_types = document.getElementById( Id_TlbBut_Types );
        var ctxmnu_dtu = document.getElementById( Id_CtxMnu_DTU );
        
        //------------ If the DTU type is not defined (no name),
        if (xml_name.length == 0 || xml_classname.length == 0) {
            // It is grey and has no attribute
            div_img.className = "DTU_Grey";
            div_img.title = "${tr.Cpt_DataTransformationUnit}";
            fSetText( div_name, "." );
            tlbbut_attrs.style.display = "none";
        }
        else {
            // If known, display its name, image (blue or yellow depending on error),
            //  and button to open attributes window
            div_img.className = (xml_validmsg.length == 0) ? "DTU_Blue" : "DTU_Blue_Error";
            div_img.title = (xml_validmsg.length == 0) ? "${tr.Cpt_DataTransformationUnit}" : xml_validmsg;
            fSetText( div_name, xml_name );
            tlbbut_attrs.style.display = "block";
        }
        
        //------------ Remove all context menu items if "ul" exists, else create an empty one
        var ul_parent = fGetChild( ctxmnu_dtu, "ul" );
        if (ul_parent) {
            fRemoveChildren( ul_parent );
        }
        else {
            ul_parent = document.createElement( "ul" );
            ctxmnu_dtu.appendChild( ul_parent );
        }
        
        //------------ Add new if possible types are given
        if (! xml_nodelist_types || xml_nodelist_types.length == 0) {
            // If no possible type, do not display the button to open the types list
            tlbbut_types.style.display = "none";
        }
        else {
            // Display the button to open the window to choose a type
            tlbbut_types.style.display = "block";
            
            // Add the menus items
            var item, content, type, typename, typeclass;
            for (var i=0; i < xml_nodelist_types.length; i++) {

                type = xml_nodelist_types[i];
                if (type.nodeType == 1 && type.nodeName == TAG_TYPE) {
                    
                    typename = type.attributes.getNamedItem( "Name" ).nodeValue;
                    typeclass = type.attributes.getNamedItem( "Class" ).nodeValue;
                    content = "<a href=\"javascript:fChangeDTUType( '" + step_index + "', '" + typename + "', '" + typeclass + "' );\">" + typename + "</a>";
                    item = document.createElement( "li" );
                    item.innerHTML = content;
                    ul_parent.appendChild( item );
                }
            }
        }
        
        //------------ Refresh DTU properties
        var properties = fGetChildren( dtu, TAG_PROPERTIES );
        for (var i=0; i < properties.length; i++) {
        	
        	var node = properties.item(i);
            if (node.nodeType == 1) {
            	fRefreshProperty( "DTU", properties.item(i), step_index, "" );
            }
        }
    }
}


/**
 * The image of each component reflect its state:
 * grey, no button		: no name or no classname, cannot be activated, so no possible type
 * grey, "v" button	    : no name or no classname, list of possible types
 * blue, "+ v" buttons	: name and classname, and no validation message, list of possible types
 * yell, "+ v" buttons	: name and classname, validation error message, list of possible types
 */
function fRefreshDataset( ds, step_index, inout ) {
    var suffix = fSuffix( step_index, inout );
    var xml_val;
    
    var Id_Img_Dataset     = "Img_Dataset" + suffix;
    var Id_Div_Name        = "Div_Name" + suffix;
    var Id_TlbBut_Attrs    = "TlbBut_Attrs" + suffix;
    var Id_TlbBut_Types    = "TlbBut_Types" + suffix;
    var Id_CtxMnu_Dataset  = "CtxMnu_Dataset" + suffix;

    var div_img = document.getElementById( Id_Img_Dataset );
    if (div_img) {
        
        // The given Dataset exists, modify it
        var xml_name = fGetChildText( ds, TAG_NAME );
        var xml_classname = fGetChildText( ds, TAG_CLASSNAME );
        var xml_validmsg = fGetChildText( ds, TAG_VALIDATIONMESSAGE );
        var xml_nodelist_types = fGetChildren( ds, TAG_POSSIBLETYPES );
        
        var div_name = document.getElementById( Id_Div_Name );
        var tlbbut_attrs = document.getElementById( Id_TlbBut_Attrs );
        var tlbbut_types = document.getElementById( Id_TlbBut_Types );
        var ctxmnu_dataset = document.getElementById( Id_CtxMnu_Dataset );
        
        //------------ If the dataset type is not defined (no name),
        if (xml_name.length == 0 || xml_classname.length == 0) {
            // It is grey and has no attribute
            div_img.className = "Dataset_Grey";
            div_img.title = "${tr.Cpt_Dataset}";
            fSetText( div_name, "." );
            tlbbut_attrs.style.display = "none";
        }
        else {
            // If known, display its name, image (blue or yellow depending on error error),
            //  and button to open attributes window
            div_img.className = (xml_validmsg.length == 0) ? "Dataset_Blue" : "Dataset_Blue_Error";
            div_img.title = (xml_validmsg.length == 0) ? "${tr.Cpt_Dataset}" : xml_validmsg;
            fSetText( div_name, xml_name );
            tlbbut_attrs.style.display = "block";
        }
        
        //------------ Remove all context menu items if "ul" exists, else create an empty one
        var ul_parent = fGetChild( ctxmnu_dataset, "ul" );
        if (ul_parent) {
            fRemoveChildren( ul_parent );
        }
        else {
            ul_parent = document.createElement( "ul" );
            ctxmnu_dataset.appendChild( ul_parent );
        }

        //------------ Add new if possible types are given
        if (! xml_nodelist_types || xml_nodelist_types.length == 0) {
            // If no possible type, do not display the button to open the types list
            tlbbut_types.style.display = "none";
        }
        else {
            // Display the button to open the window to choose a type
            tlbbut_types.style.display = "block";
            
            // Add the menus items
            var item, content, type, typename, typeclass;
            for (var i=0; i < xml_nodelist_types.length; i++) {

                type = xml_nodelist_types[i];
                if (type.nodeType == 1 && type.nodeName == TAG_TYPE) {
                    
                    typename = type.attributes.getNamedItem( "Name" ).nodeValue;
                    typeclass = type.attributes.getNamedItem( "Class" ).nodeValue;
                    content = "<a href=\"javascript:fChangeDatasetType( '" + step_index + "', '" + inout + "', '" + typename + "', '" + typeclass + "' );\">" + typename + "</a>";
                    item = document.createElement( "li" );
                    item.innerHTML = content;
                    ul_parent.appendChild( item );
                }
            }
        }
        
        //------------ Refresh DTU properties
        var properties = fGetChildren( ds, TAG_PROPERTIES );
        for (var i=0; i < properties.length; i++) {
        	
        	var node = properties.item(i);
            if (node.nodeType == 1) {
            	fRefreshProperty( "DS", properties.item(i), step_index, inout );
            }
        }
    }
}

function fRefreshProperty( owner, property, step_index, inout ) {
	
	var name = property.nodeName;
	var val  = fGetText( property );

	var disp_id = fBuildDisplayPropId( owner, name, step_index, inout );    	
	var input_id = fBuildInputPropId( owner, name, step_index, inout );    	
	
	// Refresh a button if exists
	if (name == TAG_NAME) {
		var suffix = fSuffix( step_index, inout );
	    document.getElementById( "Button_Dialog_" + owner + "Properties" + suffix ).value = val;
	}

	// Depending on control type
	var displaytype = property.attributes.getNamedItem( "Display" ).nodeValue;
	if (displaytype == "edit") {
		fSetTextById( disp_id, val );
	    document.getElementById( input_id ).value = val;
	}
	else if (displaytype == "check") {
	    document.getElementById( input_id ).checked = (val == "true");
	}
	else if (displaytype == "combo") {
		// TODO: implement combo sontrol
		fSetTextById( disp_id, val );
	    document.getElementById( input_id ).value = val;
	}
}
