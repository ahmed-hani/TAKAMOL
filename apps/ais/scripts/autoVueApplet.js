<!-- Hide script from old browsers

/*
**  The javascript code listed here is optional.
**  It is only used to:
**   - connect the the applet frame with the file listing frame
**     in our demonstration HTML page.
**   - display a "please wait" window while the applet is loading.
*/


/*
**  Create a popup window to tell the user to wait for the applet load
*/
window.msgLoadingApplet =
	'<html><title>Loading Applet<' + '/title>' +
	'<body bgcolor="#cccccc" style="padding:0; margin:0;"><center><br/><span style="font-family:Arial,Helvetica,sans-serif;font-size:10pt;">Please wait for Applet to load...</span><' + '/center><' + '/body><' +
    '/html>';

window.msgConnecting =
	'<html><title>Loading Applet<' + '/title>' +
	'<body bgcolor="#cccccc" style="padding:0; margin:0;"><center><br/><span style="font-family:Arial,Helvetica,sans-serif;font-size:10pt;">Connecting to server...</span><' + '/center><' + '/body><' +
	'/html>';

window.popupDlg =  (document.all && window.print) ?
	/*ie5*/
	window.showModelessDialog('frmHeading.html', 'popupDlg', 'dialogHeight:50px;dialogWidth:200px;resizable:1;help:0;scroll:0;status:0') :
	/*not-ie5*/
	window.open('', 'popupDlg', 'height=50,width=200,resizable=1,titlebar=0,scrollbars=0,status=0,menubar=0,toolbar=0');

window.popupDlg.document.open();
window.popupDlg.document.write(window.msgLoadingApplet);
window.popupDlg.document.close();


/*
** Close the popup window
*/
function closePopupDlg()
{
	if (window.popupDlg != null && !window.popupDlg.closed) {
		window.popupDlg.close();
	}
	window.popupDlg = null;
	window.status = '';
}

/*
** Called when the HTML is loaded: The applet will connect to the server
** now. Show a connect message in the popup window.
*/
function onBodyLoad()
{
	if (window.popupDlg != null && !window.popupDlg.closed) {
		window.popupDlg.document.open();
		window.popupDlg.document.write(window.msgConnecting);
		window.popupDlg.document.close();
		setTimeout('closePopupDlg()', 10000);
		window.status = 'Connecting to server...';
	}
}

/*
** Called when the Applet has initalized. Ready to run now!
** Close the popup window.
*/
function onAppletInit()
{

	closePopupDlg();
	window.jVueLoaded = true;
	window.status = 'Applet Loaded.';
}


/*
** Sets a file (URL) in the Applet
*/
function setFile(fileURL)
{
	if (window.jVueLoaded) {
		// Load file on a seperate thread.
		window.document.applets["JVue"].setFileThreaded(fileURL);
	} else {
		alert('Please wait for the Applet to finish loading.');
	}
}

// -->