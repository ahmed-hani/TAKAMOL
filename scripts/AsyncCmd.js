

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
            xmlhttp.open( "POST", url, true );
            xmlhttp.onreadystatechange = function() {
            
                    if (xmlhttp.readyState == 4) {
                        
                        var root = fGetRootElement( xmlhttp.responseXML );
                        var resultcode = fGetChildText( root, 'ResultCode' );
                        var resultmsg = fGetChildText( root, 'Result' );
    
                        if (resultcode != 0) {
                            // If error, display the error message
                            if (resultmsg != "" ) {
                                alert( resultmsg );
                            }
                            // If a form must be submitted
                            if (err_form) {
                                err_form.submit();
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
        xmlhttp.open( "POST", url, true );
        xmlhttp.onreadystatechange = function () {

                if (xmlhttp.readyState == 4) {

                    var root = fGetRootElement( xmlhttp.responseXML );
                    var resultcode = fGetChildText( root, 'ResultCode' );
                    var resultmsg = unescape( fGetChildText( root, 'Result' ) );
                    resultmsg = resultmsg.replace( /\+/g, ' ' );

                    if (resultcode != "0") {
                        // If error, display the error message
                        if (resultmsg != "" ) {
                            alert( resultmsg );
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
            };
                
        xmlhttp.send( null );
    }
    catch (e) {
        alert( "${tr.CptServerConnError}" );
    }
}
