/*
Méthodes statiques essentielles et attributs

    * getElementById(x). Retourne la balise dont l'ID est x.
    * innerHTML. Attribut pour lire ou assigner le contenu d'un ID.
    * getElementsByName(x). Retourne la NodeList (liste de noeuds), dont les Nodes (noeuds) sont créés à partir des balises dont la classe (ou nom de balise pour XML) est x.
    * item(n). Retourne l'élément en position n dans une NodeList.
    * firstChild. Attribut désignant le premier élément enfant dans le Node, lequel est retourné par item(n).
    * nextSibling. L'élément suivant. S'utilise après firstChild.
    * lastChild
    * parentNode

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

function fIsReturn( event ) {
    var is_return = false;
    
    if (event == undefined || event == null) {
        event = window.event;
    }
    if (event.keyCode == 13) {
        is_return = true;
    }

    return is_return;
}

function fGetRootElement( doc ) {
    return doc.documentElement;
}

/**
 * Starting into given node, get the children of the given tagname
 */
function fGetChildren( node, tagname ) {
    var children = null;
    
    if (node) {
        var list = node.getElementsByTagName( tagname );
        if (list.length > 0) {
            children = list.item(0).childNodes;
        }
    }
    
    return children;
}

/**
 * Returns true is 'son' node is a child of the 'opened' node
 */
function fIsChildOf( son, opened ) {
    var is_child = false;
    
    var current = son;
    
    while (current) {
        if (current.parentNode && current.parentNode.id && current.parentNode.id == opened.id) {
            is_child = true;
            break;
        }
        current = current.parentNode;
    }
    
    return is_child;
}

/**
 * Starting into given node, get the child named tagname
 */
function fGetChild( node, tagname ) {
    var child = null;
    
    if (node) {
        var list = node.getElementsByTagName( tagname );
        if (list) {
            child = list.item(0);
        }
    }
        
    return child;
}

function fSetTextById( id, text ) {
    
    fSetText( document.getElementById( id ), text );
}

function fSetText( node, text ) {
    
    if (node) {
        node.innerHTML = text;
    }
}

function fGetTextById( id ) {
    
    return fGetText( document.getElementById( id ) );
}

function fGetText( node ) {
    var text = "";
    
    if (node && node.firstChild) {
        text = node.firstChild.nodeValue;
    }
    
    return text;
}

function fGetChildText( node, tagname ) {
    var text = "";
    
    var node = fGetChild( node, tagname );
    if (node) {
        text = fGetText( node );
    }
    
    return text;
}

//---------------------------------

function fRemoveChildren( parent ) {
    
    if (parent) {
        var children = parent.childNodes;
        var count = children.length;
        for (var i=0; i < count; i++) {
            parent.removeChild( children[0] );
        }
    }
}

//---------------------------------

function fPrefix_IEFFClassName( tagname ) {
    var list = document.getElementsByTagName( tagname );

    if (document.all) {
        for (var i=0; i < list.length ; i++) { 
            list[i].className = "IE_" + list[i].className;
        }
    }
    else {
        for (var i=0; i < list.length ; i++) { 
            list[i].className = "FF_" + list[i].className;
        }
    }
}

/**
 * Send a request to the server. When the request returns, if a form was
 *  given it is submitted.<br>
 * 
 * @param url       The command and parameters to send to the server
 * @param form      The form to submit on response. Can be null.
 * @param err_form  The form to submit if error. Can be null.
 */
function fSendCommand_Form( url, form, err_form )
{
    if (! url) {
        form.submit();
    }
    else {
        var xmlhttp = XmlHttp.create();
    
        try {
            xmlhttp.open( "POST", url, false );
            xmlhttp.onreadystatechange = function() {
            
                    if (xmlhttp.readyState == 4) {
                        
                        var root = fGetRootElement( xmlhttp.responseXML );
                        var resultcode = fGetChildText( root, 'ResultCode' );
                        var resultmsg = fGetChildText( root, 'ResultMsg' );

                        if (resultcode != "0" && resultcode != "1") {
                            // If error, display the error message
                            if (resultmsg != "" ) {
                                alert( resultmsg );
                            }
                            // If a form must be submitted
                            if (err_form) {
                                err_form.submit();
                            }
                        }
                        else if (resultcode == "1") {
                            // If confirmation is required, verify that a display message is given
                            var display_text = resultmsg;
                            if (display_text == "" ) {
                                display_text = "${tr.Cpt_ConfirmActionPlease}";
                            }
                            // Ask confirmation to the user
                            if (confirm( display_text )) {
                                // If confirmation obtained from the user, send the command again
                                //  with the confirmation parameter appended
                                fSendCommand_Form( url + "&Confirmation=true", form, err_form );
                            }
                            else {
                                // Do not want change: reload the current job
                                var form_reload_current = document.getElementById( "Form_GetCurrentJob" );
                                form_reload_current.submit();
                            }
                        }
                        else {
                            // If OK
                            if (resultmsg != "" ) {
                                // Display an info message if present
                                alert( resultmsg );
                            }
                            // If a form must be submitted
                            if (form) {
                                form.submit();
                            }
                        }
                    }
                }
                    
            xmlhttp.send( null );
        }
        catch (e) {
            alert( "${tr.CptServerConnError}" );
            // If connection is not possible, do not try to submit the error form
        }
    }
}

/**
 * Send a request to the server. When the request returns, if a method was
 *  given it is called with the node corresponding to the given tag name.<br>
 * If the method is called, the requested node exists: so the method do not
 *  need to do the test nor to display an error message.<br>
 * 
 * @param url       The command and parameters to send to the server
 * @param method    The command to call. Can be null.
 * @param tagname   The tag to search for into the response. Can be null.
 * @param param     Any client parameter
 */
function fSendCommand_Method( url, method, tagname, param )
{
    var xmlhttp = XmlHttp.create();

    try {
        xmlhttp.open( "POST", url, false );
        xmlhttp.onreadystatechange = function () {

                if (xmlhttp.readyState == 4) {

                    var root = fGetRootElement( xmlhttp.responseXML );
                    var resultcode = fGetChildText( root, 'ResultCode' );
                    var resultmsg = fGetChildText( root, 'ResultMsg' );

                    if (resultcode != "0" && resultcode != "1") {
                        // If error, display the error message
                        if (resultmsg != "" ) {
                            alert( resultmsg );
                        }
                    }
                    else if (resultcode == "1") {
                        // If confirmation is required, verify that a display message is given
                        var display_text = resultmsg;
                        if (display_text == "" ) {
                            display_text = "${tr.Cpt_ConfirmActionPlease}";
                        }
                        // Ask confirmation to the user
                        if (confirm( display_text )) {
                            // If confirmation obtained from the user, send the command again
                            //  with the confirmation parameter appended
                            fSendCommand_Method( url + "&Confirmation=true", method, tagname, param );
                        }
                        else {
                            // Do not want change: reload the current job
                            var form_reload_current = document.getElementById( "Form_GetCurrentJob" );
                            form_reload_current.submit();
                        }
                    }
                    else {
                        // If OK
                        if (resultmsg != "" ) {
                            // Display an info message if present
                            alert( resultmsg );
                        }
                        // If a method must be called
                        if (method) {
                            // Give result                    
                            if (!tagname || tagname == root.tagName) {
                                // If no subtree wanted, call method with the root node
                                method( root, param );
                            }
                            else {
                                // A subtree starting with 'tagname' is wanted
                                var wanted_node = fGetChild( root, tagname );
                                if (! wanted_node) {
                                    alert( "${tr.CptServerTagMissing} " + tagname );
                                }
                                else {
                                    // Call the method with the wanted node, or root
                                    method( wanted_node, param );
                                }
                            }
                        }
                    }
                }
            }
                
        xmlhttp.send( null );
    }
    catch (e) {
        alert( "${tr.CptServerConnError}" );
    }
}
