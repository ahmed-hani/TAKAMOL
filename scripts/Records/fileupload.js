/*
 * jQuery File Upload Plugin JS Example
 * https://github.com/blueimp/jQuery-File-Upload
 *
 * Copyright 2010, Sebastian Tschan
 * https://blueimp.net
 *
 * Licensed under the MIT license:
 * http://www.opensource.org/licenses/MIT
 */

/* global $, window */

$(function () {
  

    // Initialize the jQuery File Upload widget:
    $('#fileupload').fileupload({
        dataType: 'xml',
        getFilesFromResponse : function (data) {
            var docset = getDocSet();
            if(docset != null){
                docset.refresh(true);
            }
                        
            var eltFile = $(data.result).find("File");
            var eltRevision = $(data.result).find("Revision");
            var uri = eltRevision.children("URI").text();
            var ext = eltFile.children("Extension").text();
            var file = { 
                thumbnailUrl : "AisManager?Action=ViewThumbnail&Location=" + uri + "&Icon=icons/icon48/docType_" + ext + ".png",
                url : "AisManager?Action=ViewDoc&Page=1&Location=" +  uri,
                name : eltFile.children("Name").text(),
                description : eltFile.children("Name").text(),
                error : "",
                size : eltFile.children("Size").text(),
                deleteUrl : "Doc?Action=Delete&TemplateError=Records/docError.htm&DocURI=" + uri,
                deleteType : "POST"
            }
            
            return [file];
        }        
    })
    .bind('fileuploadsubmit', function (e, data) {

        // Add digest of passord for user to sign
        $(".SignId").each( computePswDigest );
        
        // Validate form
        var inputs = data.context.find(':input');
        if (inputs.filter(function () {
                return !this.value && $(this).prop('required');
            }).first().focus().length) {
            data.context.find('button').prop('disabled', false);
            return false;
        }
        data.formData = inputs.serializeArray();
        tmp_files.push(data.formData);
        showThumbnails();
    }).bind('fileuploadfail', function (e, data) {
        var $errormsg = $(data.jqXHR.responseText).find( "h2" ).text();
        if($errormsg){
            alert($errormsg);
        }
    });
    
});


function onOptions(obj){
    $('.files .options').removeClass('visible');
    $(obj).parents(".template-upload").find(".options").toggleClass('visible');
}
function onChangeCategories(obj) {
     var categories = $(obj).val().join( ";");
     $(obj).parents(".template-upload").find("input[name='Category']").val(categories);
}
var tmp_files = new Array();



var globalSavePsw = "";
var globalSaveDigest = "";

/**
 * In some cases, thumbnails list is hidden as there is no document attached (Archives)
 * So after adding document we check if we need to show thumbnails list
 */
function showThumbnails() {
    var frmDocs = findFrame("frmDocs");
    if (frmDocs && frmDocs.cols=="0,*") {
        frmDocs.cols = "250px,*";
    }
}

function back() {
    try {
        var frmRecord = findFrame("recordView");
        if (frmRecord) {
            frmRecord.displayUploadView(false);
        }
    }
    catch (e) {alert(e);}
    
}
/**
 * Called from .bind('fileuploadsubmit'...) above, for each input having class="SignId".
 * Computes the digest of the password if not already set in the value.
 * @param index
 * @param signid
 */
function computePswDigest( index, signid ) {
    
    var psw = document.getElementById( "Password" ).value;
    // If a paswword was entered
    if (psw.length > 0) {
        // If the input parameter is not already set
        if (! signid.value) {
            
            // If password digest is not already computed, compute it
            if (!globalSavePsw || !globalSaveDigest || psw != globalSavePsw) {
                
                // Server will decode bytes as UTF-8, so encode them as this
                var bytespsw = fToUTF8Array( psw );
                // Computes digest of bytes
                var hashpsw = sha256( bytespsw );
                // Encode byte as a string representing hex digits
                var hashstr = fByteArrayToHex( hashpsw );
                
                // Save to not recompute each time
                globalSavePsw = psw;
                globalSaveDigest = hashstr;
            }
            
            // Set parameter to send with upload
            signid.value = globalSaveDigest;
        }
    }
}


// Status of digest calculation is put into the hidden html input and passed to
// the server
var DIGEST_EMPTY   = "";        // No digest for this file to verify
var DIGEST_STARTED = "...";     // Digest is currently computed
var DIGEST_ERROR   = "Error: "; // An error occured, the texte follows
// Image status of digest calculation is put into the src attr of the img tag
var DIGEST_IMG_EMPTY   = "images/blank.png";                  // No digest for this file to verify
var DIGEST_IMG_STARTED = "images/loader_mini.gif";            // Digest is currently computed
var DIGEST_IMG_ENDED   = "apps/pki/images/icon_signatureOK.png"; // Digest isended ok
var DIGEST_IMG_ERROR   = "apps/pki/images/icon_signatureKO.png"; // An erroroccured
// Image for the signature button
var IMAGE_SIGN_OFF = "apps/pki/images/check_off.png";
var IMAGE_SIGN_ON  = "apps/pki/images/check_on.png";

// Read the file part after part to avoid out of memory condition
var DIGEST_BUF_SIZE = 10000;

/**
 * @param digestparam
 * @returns true if a digest must be computed
 */
function mustComputeFileDigest( digestparam ) {
    var result = false;
    
    // How to decide to build the digest:
    // - either the IHM param "DocDigest" is set to true (value is in parameter digestparam)
    // - either the user entered his password to sign uploade files (applet replacement)
    
    if (digestparam && digestparam.toLowerCase() == "true") {
        result = true;
    }
    else {
        // Password is a global element for all files signatures
        var psw = document.getElementById( "Password" ).value;
        if (psw.length > 0) {
            // If the password is filled, the user wants to sign. Since it is the replacement for the
            // applet signature, the file digest must be computed too, to offer the validation
            result = true;
        }
    }
    
    return result;
}

/**
 * Called while the source of the htm hidden input is built by jquery (see fileupload.htm).
 * 
 * @param digestparam
 * @returns the image to show : empty if no digest, started if must begin
 */
function getFirstProgressImage( digestparam ) {
    return (mustComputeFileDigest( digestparam )) ? DIGEST_IMG_STARTED : DIGEST_IMG_EMPTY;
}

/**
 * @returns the image to show : OFF if psw is empty, else ON
 */
function getSignatureImage() {
    var input = document.getElementById( "Password" );
    return (input && input.value) ? IMAGE_SIGN_ON : IMAGE_SIGN_OFF;
}

/**
 * Called while the source of the htm hidden input is built by jquery (see
 * fileupload.htm). Starts the computation of the digest of the file and returns
 * a value indicating if it started ok or not.</br> The real digest will be set
 * asynchronously into the input hidden value later when the read is complete.</br>
 * 
 * @param file
 * @param digestid
 * @param digestparam
 * @returns the value to be set in the input hidden: - '...' means that the
 *          computation starts - 'error: ' means that an error occured and
 *          perhaps a message follows
 */
function startComputeFileDigest( file, rowid, digestid, digestparam ) {
    var result = DIGEST_EMPTY;
    
    if (mustComputeFileDigest( digestparam )) {
        try {
            var islast = (file.size <= DIGEST_BUF_SIZE);
            var frompos = 0;
            var topos = (islast) ? file.size : DIGEST_BUF_SIZE;
            var sha256 = new SHA256();
            
            var reader = new FileReader();
            reader.onabort     = function( event ) { abortComputeFileDigest( file, digestid, event ); };
            reader.onloaderror = function( event ) { errorComputeFileDigest( file, digestid, event ); };
            reader.onload      = function( event ) { endComputeFileDigest( file, rowid, digestid, event, frompos, topos, islast, reader, sha256 ); };
            var blob = file.slice( frompos, topos );
            reader.readAsArrayBuffer( blob );
            result = DIGEST_STARTED; // The image is set to DIGEST_IMG_STARTED by getFirstProgressImage()
        }
        catch (e) {
            // It is not possible to set the image DIGEST_IMG_ERROR because the html row is just text constructing now
            result = DIGEST_ERROR + "while reading file '" + file.name + "' - " + e.name + " - " + e.message;
            alert( result );
        }
    }

    // Return the result value so it is put in the html under construction
    return result;
}

/**
 * Called by an event when the reading operation is successfully completed.</br>
 * It is now valid to use getElementById( digestid ).
 * 
 * @param file
 * @param digestid
 * @param event
 */
function endComputeFileDigest( file, rowid, digestid, event, frompos, topos, islast, reader, sha256 ) {
    var result;
    
    try {
        // Hash the received buffer
        var ta = new Int8Array( event.target.result );
        sha256.update( ta );
        
        if (islast) {
            // Finish and return the hash
            var hashbytes = sha256.digest();
            // Encode byte as a string representing hex digits
            var hashstr = fByteArrayToHex( hashbytes );
            // Set the value to send with upload directly into the hidden input
            document.getElementById( digestid ).value = hashstr;
            document.getElementById( 'DigestProgress_' + rowid ).src = DIGEST_IMG_ENDED;
            // End.
        }
        else {
            // Continue reading next part of file
            islast = (file.size - topos <= DIGEST_BUF_SIZE);
            frompos = topos;
            topos = frompos + ((islast) ? file.size - topos : DIGEST_BUF_SIZE);
            // Reinit callback values
            reader.onload = function( event ) { endComputeFileDigest( file, rowid, digestid, event, frompos, topos, islast, reader, sha256 ); };
            // Continue...
            var blob = file.slice( frompos, topos );
            reader.readAsArrayBuffer( blob );
        }
    }
    catch (e) {
        document.getElementById( 'DigestProgress_' + rowid ).src = DIGEST_IMG_ERROR;
        result = DIGEST_ERROR + "while computing digest for file '" + file.name + "' - " + e.name + " - " + e.message;;
        document.getElementById( digestid ).value = result;
        alert( result );
    }
}

/**
 * Called by an abort event when the reading operation is aborted.</br> It is
 * now valid to use getElementById( digestid ).
 * 
 * @param file
 * @param digestid
 * @param event
 */
function abortComputeFileDigest( file, digestid, event ) {
    
    document.getElementById( 'DigestProgress_' + rowid ).src = DIGEST_IMG_ERROR;
    // Set the result value directly into the hidden input
    var msg = (event.target.error.message) ? event.target.error.message : event.target.error.name;
    var result = DIGEST_ERROR + "while reading file '" + file.name + "' - " + msg;
    document.getElementById( digestid ).value = result;
    alert( result );
}

/**
 * Called by an event when the reading operation encounter an error.</br> It is
 * now valid to use getElementById( digestid ).
 * 
 * @param file
 * @param digestid
 * @param event
 */
function errorComputeFileDigest( file, digestid, event ) {
    
    var error = event.target.error;
    switch (error.code) {
        case error.ENCODING_ERR:     msg += "Encoding error";    break;
        case error.NOT_FOUND_ERR:    msg += "not found";          break;
        case error.NOT_READABLE_ERR: msg += "unreadable content"; break;
        case error.SECURITY_ERR:     msg += "Security issue";     break;
        default:                     msg += "unknown error code: " + error.code; break;
    }

    document.getElementById( 'DigestProgress_' + rowid ).src = DIGEST_IMG_ERROR;
    // Set the result value directly into the hidden input
    var result = DIGEST_ERROR + "cannot read file '" + file.name + "' - " + msg;
    document.getElementById( digestid ).value = result;
    alert( result );
}



function fToUTF8Array( str ) {
    var utf8 = [];
    
    for (var i=0; i < str.length; i++) {
        var charcode = str.charCodeAt(i);
        if (charcode < 0x80) {
            utf8.push( charcode );
        }
        else if (charcode < 0x800) {
            utf8.push( 0xc0 | (charcode >> 6), 0x80 | (charcode & 0x3f) );
        }
        else if (charcode < 0xd800 || charcode >= 0xe000) {
            utf8.push( 0xe0 | (charcode >> 12), 0x80 | ((charcode >> 6) & 0x3f), 0x80 | (charcode & 0x3f) );
        }
        // surrogate pair
        else {
            i++;
            // UTF-16 encodes 0x10000-0x10FFFF by subtracting 0x10000 and splitting the 20 bits of 0x0-0xFFFFF into two halves
            charcode = 0x10000 + (((charcode & 0x3ff)<<10) | (str.charCodeAt(i) & 0x3ff));
            utf8.push( 0xf0 | (charcode >>18), 0x80 | ((charcode>>12) & 0x3f), 0x80 | ((charcode>>6) & 0x3f), 0x80 | (charcode & 0x3f) );
        }
    }
    
    return utf8;
}

function fByteArrayToHex( bytearray ) {
    var result = "";
    
    if (! bytearray) {
        return;
    }
    for (var i = 0; i < bytearray.length; i++) {
        result += ((bytearray[i] < 16) ? "0" : "") + bytearray[i].toString( 16 );
    }

    return result;
}


///////////////////////////////////////////////////////
//
//      Dialog to enter password twice
//
///////////////////////////////////////////////////////

var dlgPromptIdCount = 0;

function openDlgPromptPassword( lm1, lm2, bm, callback, texterror ) {

    var passwordInput = document.getElementById('Password');
    if(passwordInput.value != "") {
        callbackPasswordEmpty();
    }else{
        var prompt = document.createElement("div");
        prompt.className = "pw_prompt";
        prompt.addEventListener( "keyup", 
                                function(e) {
                                    if (e.keyCode == 27) cancel(); // Escape key
                                    else if (e.keyCode == 13) submit(); // Return key
                                },
                                false );
    
        var submit = function() {
            if (input1.value != input2.value) {
                alert( texterror );
            }
            else {
                callback( input1.value );
                document.body.removeChild( prompt );
            }
        };
        var cancel = function() {
            document.body.removeChild( prompt );
        };
        
        // First input
        var label1 = document.createElement("label");
        label1.textContent = lm1;
        label1.for = "pw_prompt_input1" + (++dlgPromptIdCount);
        prompt.appendChild( label1 );
    
        var input1 = document.createElement("input");
        input1.id = "pw_prompt_input1" + ( dlgPromptIdCount );
        input1.type = "password";
        prompt.appendChild( input1 );
    
        // Second input to confirm
        var label2 = document.createElement("label");
        label2.textContent = lm2;
        label2.for = "pw_prompt_input2" + ( dlgPromptIdCount );
        prompt.appendChild( label2 );
    
        var input2 = document.createElement("input");
        input2.id = "pw_prompt_input2" + ( dlgPromptIdCount );
        input2.type = "password";
        prompt.appendChild( input2 );
    
        // Button OK
        var button = document.createElement("button");
        button.textContent = bm;
        button.addEventListener( "click", submit, false );
        prompt.appendChild( button );
    
        // Button Cancel
        var can = document.createElement("img");
        can.src = "icons/icon16/icon_cancel.png";
        can.addEventListener( "click", cancel, false );
        can.className = "cancel-button";
        can.setAttribute("title", "${tr.Close}");
        prompt.appendChild( can );
    
        document.body.appendChild( prompt );
        input1.focus();
    }
}

function callbackPasswordOK( password ) {
    if (password) {
        if (document.getElementById( "Password" )) {
            document.getElementById( "Password" ).value = password;
            if (document.getElementById( "SignImg" )) {
                document.getElementById( "SignImg" ).src = getSignatureImage();
            }
        }
    }
}

function callbackPasswordEmpty() {
        if (document.getElementById( "Password" )) {
            document.getElementById( "Password" ).value = "";
            if (document.getElementById( "SignImg" )) {
                document.getElementById( "SignImg" ).src = getSignatureImage();
            }
        }
}
