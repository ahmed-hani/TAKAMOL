function __dlg_onclose() {
	if (!document.all) {
		opener.Dialog._return(null);
	}
};

function __dlg_init() {
	var zNav = navigator.appName;
	var zVer = navigator.appVersion;
	var zAgent = navigator.userAgent;
	var isIE11 = !!zAgent.match( /Trident.*rv[ :]*11\./ );
	var isIE = zAgent.indexOf( 'MSIE' ) != -1;
	if (!document.all && !isIE11) {
		// init dialogArguments, as IE gets it
		window.dialogArguments = opener.Dialog._arguments;
		window.sizeToContent();
		window.addEventListener("unload", __dlg_onclose, true);
		// center on parent
		var px1 = opener.screenX;
		var px2 = opener.screenX + opener.outerWidth;
		var py1 = opener.screenY;
		var py2 = opener.screenY + opener.outerHeight;
		var x = (px2 - px1 - window.outerWidth) / 2;
		var y = (py2 - py1 - window.outerHeight) / 2;
		window.moveTo(x, y);
		var body = document.body;
		window.innerHeight = body.offsetHeight;
		window.innerWidth = body.offsetWidth;
	} else {
		var body = document.body;
		window.dialogHeight = body.offsetHeight + 50 + "px";
		window.dialogWidth = body.offsetWidth + "px";
	}
};

// closes the dialog and passes the return info upper.
function __dlg_close(val) {
	if (document.all) {	// IE not IE11
        window.returnValue = val;
	} else { // IE 11 or FF
		try {
			window.opener.Dialog._return(val);
			}
		catch (e) {
		alert(e);
			}
	}
	window.close();
};