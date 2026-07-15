if (!window.__ESSecurity) {
    window.__ESSecurity = {

        alert : function( message ) {
        // alert(message);
        },

        splitFeatures : function( features ) {
            var afeatures = features.split( ';' );
            var Hfeatures = [];
            for (var i = 0; i < afeatures.length; i++) {
                var pair = afeatures[i].split( ':' );
                if (pair.length > 1) {
                    Hfeatures[pair[0]] = pair[1];
                }
            }
            return Hfeatures;
        },

        isInternetExplorer : function() {
            var zNav = navigator.appName;
            var zVer = navigator.appVersion;
            var zAgent = navigator.userAgent;
            var isIE11 = !!zAgent.match( /Trident.*rv[ :]*11\./ );
            var isIE = zAgent.indexOf( 'MSIE' ) != -1;
            return (isIE || !((zNav.indexOf( 'Netscape' ) != -1 && !isIE11) && zVer.indexOf( 'Chrome' ) == -1));
        },

        addSecurityToken : function( url ) {
            if (url.length != 0) {
                if ("${se.CSRFId}" != "") {
                    var idx  = url.indexOf( '?' );
                    if(idx >= 0) { // url with a #
                        var urlTmp = url.substring(0, idx); 
                        urlTmp += "?CSRFId=${se.CSRFId}&"; 
                        urlTmp += url.substring(idx+1, url.length); 
                        url = urlTmp; 
                    } 
                    else { 
                        url = url + "?CSRFId=${se.CSRFId}";
                    }
                }
            }
            return url;
        },
        
        goToUrlName : function( url, name ) {
            if (url != "") {
                var a = document.createElement( "a" );
                a.setAttribute( "href", url );
                a.setAttribute( "target", name );
                a.style.display = "none";
                document.body.appendChild( a );
                a.click();
            }
        }
    };
}

(function() {
    if (!window.__xmlhttp) {
        window.__xmlhttp = XMLHttpRequest.prototype.open;
        XMLHttpRequest.prototype.open = function() {
            var resp = window.__xmlhttp.apply( this, arguments );
            // var token = _getCookie("csrf");
            var token = "${se.CSRFId}";
            if (token) {
                this.setRequestHeader( "X-CSRF-Token", token );
            }
            return resp;
        };
    }
}());

(function() {
    if (!window.__submitForm) {
        window.__submitForm = HTMLFormElement.prototype.submit;
        HTMLFormElement.prototype.submit = function() {
            
            if (this.enctype && this.enctype.toLowerCase() == "multipart/form-data") {
                this.action = window.__ESSecurity.addSecurityToken( this.action );
            }
            var resp = window.__submitForm.apply( this, arguments );
            return resp;
        };
    }
})();

(function() {
    if (window.menusLibrairy) {
        window.menusLibrairy.openMenu = function(url, target) {
            if (url) {
                url = window.__ESSecurity.addSecurityToken(url);

                var pos = url.indexOf("?",0);
                var prefix = url.substring(0, pos);
                var posHash = url.indexOf("#"); 
                if(posHash != -1) { 
                	prefix += url.substring(posHash, url.length); 
                }
                var url_data = url.substring(pos+1, url.length);
                // separate the data into an array, in case the are multiple pairs name=value
                var ar_url_data = url_data.split(/&/g);
                // traverse the array, and adds into an object elements name:value
                var data = {};
                for(var i=0; i<ar_url_data.length; i++) {
                    var key = decodeURIComponent(ar_url_data[i].match(/([^=]+)=/i)[1]);
                    var value = decodeURIComponent(ar_url_data[i].match(/=([^#]*)/i)[1]);
                    data[key] = value;
                }
                var openMenuForm = document.createElement("form");
                openMenuForm.setAttribute("id", "openMenusForm");
                openMenuForm.setAttribute("method", "post");
                openMenuForm.setAttribute("action", prefix);
                openMenuForm.setAttribute("target", target);
                if (data) {
                    for (var key in data) {
                        if (data.hasOwnProperty(key)) {
                            var input = document.createElement("input");
                            input.type = "hidden";
                            input.name = key;
                            input.value = typeof data[key] === "object" ? JSON.stringify(data[key]) : data[key];
                            openMenuForm.appendChild(input);
                        }
                    }
                }
                document.body.appendChild(openMenuForm);
                openMenuForm.submit();
                document.body.removeChild(openMenuForm);
            }
        };
    }
})();


if (!window.__open) {
    window.__open = window.open;
    window.open = function( url, name, features ) {
        var ww;
        url = window.__ESSecurity.addSecurityToken( url );
        if (window.__ESSecurity.isInternetExplorer()) {
            if (!features) features = ""; 
            this.__ESSecurity.alert( "my window.open" );
            ww = window.__open( "", name, features );
            if (ww) {
                ww.location.href = url;
            }
            else {
                this.__ESSecurity.goToUrlName( url, name );
            }
        }
        else {
            ww = window.__open(url, name, features);
        }
        return ww;
    };
}

if (!window.__showModalDialog) {
    window.__showModalDialog = window.showModalDialog;
    window.showModalDialog = function( url, obj, features ) {
        url = window.__ESSecurity.addSecurityToken( url );
        var ww;

        if (window.__ESSecurity.isInternetExplorer()) {
            this.__ESSecurity.alert( "my window.showModalDialog" );
            var Hfeatures = this.__ESSecurity.splitFeatures( features );
            var winFeat = 'left=' + Hfeatures['dialogLeft'] + ',top=' + Hfeatures['dialogTop'];
            winFeat += ',width=' + Hfeatures['dialogWidth'] + ',height=' + Hfeatures['dialogHeight'];
            winFeat += ',toolbar=no,menubar=no,status=no,resizable=yes,modal=yes';
            ww = window.open( url, "Eversuite", winFeat );
        }
        else {
            ww = window.__showModalDialog(url, obj, features);
        }
        return ww;
    };
}

