function fGetTextByTagName( doc, tagname )
{
    var result = '';
    var node;
    if (doc)
        {
        if (node = doc.getElementsByTagName( tagname ))
            {
            if (node[0] && node[0].firstChild)
                result = node[0].firstChild.nodeValue;
            }
        }
    return result;
}

function fSendCommand_Form( url, formsuccess )
{
    var xmlhttp = XmlHttp.create();

    try {
        xmlhttp.open( "POST", url, true );
        xmlhttp.onreadystatechange = function ()
                {
                    if (xmlhttp.readyState == 4)
                        {
                        var doc = xmlhttp.responseXML;
                        var resultcode = fGetTextByTagName( doc, 'ResultCode' );
                        var resultmsg = fGetTextByTagName( doc, 'ResultMsg' );
                        if (resultcode != 0)
							{
							if (resultmsg != "" )
							  alert( resultmsg );
							}
                        if (formsuccess)
							{
							if (resultmsg != "" )
								alert( resultmsg );
                            formsuccess.submit();
							}
                        }
                }
                
        xmlhttp.send( null );
        }
    catch (e)
        {
        alert( "${tr.OSSServerConError}" );
        document.forms.SitesList.submit();
        }
}

function fSendCommand_Method( url, method )
{
    var xmlhttp = XmlHttp.create();

    try {
        xmlhttp.open( "POST", url, true );
        xmlhttp.onreadystatechange = function ()
                {
                    if (xmlhttp.readyState == 4)
                        {
                        var doc = xmlhttp.responseXML;
                        var resultcode = fGetTextByTagName( doc, 'ResultCode' );
                        var resultmsg = fGetTextByTagName( doc, 'ResultMsg' );
                        if (resultcode != 0)
							{
							if (resultmsg != "" )
							  alert( resultmsg );
							}
                        else if (method)
							{
							if (resultmsg != "" )
							  alert( resultmsg );
                            method( doc );
							}
                        }
                }
                
        xmlhttp.send( null );
        }
    catch (e)
        {
        alert( "${tr.OSSServerConError}" );
        document.forms.SitesList.submit();
        }
}

function fVerifyField( obj, name )
{
    var rc = true;
    
	if (obj) {
		if (obj.value == "") {
			alert( "${tr.OSSFieldMustNotBeEmpty}" + " " + name );
			obj.focus();
			rc = false;
		}
	}
        
    return rc;
}
