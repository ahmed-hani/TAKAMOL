var j2eServerConnector = "DMSC";//"http://mma-lap:8080/es/DMSConnector";
var j2eServerHtml = "apps/dms/templates/";//"http://mma-lap:8080/es/apps/dms/templates/DMS/";
var j2eServerIframe = "ShowPage?Template="+j2eServerHtml;
var j2eServerGetRecord = "GetDMSRecords?Template="+j2eServerHtml;
var iconsList = {
		"accdt": "icaccdb.png",
		"accdc": "icaccdb.png",
		"accde": "icaccde.gif",
		"accdr": "icaccde.gif",
		"asax": "icasax.gif",
		"ascx": "icascx.gif",
		"asmx": "icasmx.gif",
		"asp": "ichtm.gif",
		"aspx": "ichtm.gif",
		"bmp": "icbmp.gif",
		"cat": "iccat.gif",
		"chm": "icchm.gif",
		"cmp": "ProjectManageDeliverables.16x16x32.png",
		"config": "icconfig.gif",
		"css": "iccss.gif",
		"db": "icdb.gif",
		"dib": "icdib.gif",
		"disc": "icdisc.gif",
		"doc": "icdoc.png",
		"docm": "icdocm.png",
		"docx": "icdocx.png",
		"dot": "icdot.png",
		"dotm": "icdotm.png",
		"dotx": "ICDOTX.PNG",
		"dvd": "icdvd.gif",
		"dwp": "icdwp.gif",
		"dwt": "icdwt.gif",
		"eml": "iceml.gif",
		"est": "icest.gif",
		"fwp": "icfwp.gif",
		"gif": "icgif.gif",
		"hdp": "ichdp.gif",
		"hlp": "ichlp.gif",
		"hta": "lg_ichtml.png",
		"htm": "lg_ichtml.png",
		"html": "lg_ichtml.png",
		"htt": "ichtt.gif",
		"inf": "icinf.gif",
		"ini": "icini.gif",
		"jfif": "icjfif.gif",
		"jpe": "icjpe.gif",
		"jpeg": "icjpeg.gif",
		"jpg": "icjpg.gif",
		"js": "icjs.gif",
		"jse": "icjse.gif",
		"log": "iclog.gif",
		"master": "icmaster.gif",
		"mht": "icmht.gif",
		"mhtml": "lg_ichtml.png",
		"mpd": "icmpd.png",
		"mpp": "icmpp.png",
		"mps": "icmps.gif",
		"mpt": "icmpt.png",
		"mpw": "icmpw.gif",
		"mpx": "icmpx.gif",
		"msg": "icmsg.png",
		"msi": "icmsi.gif",
		"msp": "icmsp.gif",
		"ocx": "icocx.gif",
		"odc": "icodc.gif",
		"odp": "icodp.png",
		"odt": "icodt.png",
		"ods": "icods.png",
		"one": "icone.png",
		"onepkg": "iconp.png",
		"onetoc2": "icont.png",
		"pdf": "icpdf.png",
		"png": "icpng.gif",
		"pot": "icpot.png",
		"potm": "icpotm.png",
		"potx": "icpotx.png",
		"ppa": "icppa.png",
		"ppam": "icppam.png",
		"ppt": "icppt.png",
		"pptm": "icpptm.png",
		"pptx": "icpptx.png",
		"pps": "icpps.png",
		"ppsdc": "icppsdc.png",
		"ppsm": "icppsm.png",
		"ppsx": "icppsx.png",
		"psp": "icpsp.gif",
		"psd": "icbmp.gif",
		"ptm": "icptm.gif",
		"ptt": "icptt.gif",
		"pub": "icpub.png",
		"rdl": "doc_sp16.gif",
		"rsapplication": "newreport_sp.gif",
		"rsc": "component_sp16.gif",
		"rsd": "dataset_sp16.gif",
		"rsds": "datasource.gif",
		"rtf": "icrtf.gif",
		"smdl": "model_sp16.gif",
		"stp": "icstp.gif",
		"stt": "icstt.gif",
		"thmx": "icthmx.gif",
		"tif": "ictif.gif",
		"tiff": "ictiff.gif",
		"txt": "ictxt.gif",
		"vbe": "icvbe.gif",
		"vbs": "icvbs.gif",
		"vdw": "icvdw.gif",
		"vdx": "icvdx.gif",
		"vsd": "icvsd.gif",
		"vsl": "icvsl.gif",
		"vss": "icvss.gif",
		"vst": "icvst.gif",
		"vsu": "icvsu.gif",
		"vsw": "icvsw.gif",
		"vsx": "icvsx.gif",
		"vtx": "icvtx.gif",
		"vsdx": "icvsdx.gif",
		"vsdm": "icvsdm.gif",
		"vssm": "icvssm.gif",
		"vssx": "icvssx.gif",
		"vstm": "icvstm.gif",
		"vstx": "icvstx.gif",
		"wdp": "ichdp.gif",
		"webpart": "icdwp.gif",
		"wm": "icwm.gif",
		"wma": "icwma.gif",
		"wmd": "icwmd.gif",
		"wmp": "icwmp.gif",
		"wms": "icwms.gif",
		"wmv": "icwmv.gif",
		"wmx": "icwmx.gif",
		"wmz": "icwmz.gif",
		"wsf": "icwsf.gif",
		"xla": "icxla.png",
		"xlam": "icxlam.png",
		"xls": "icxls.png",
		"xlsb": "icxlsb.png",
		"xlsm": "icxlsm.png",
		"xlsx": "icxlsx.png",
		"xlt": "icxlt.png",
		"xltb": "icxltx.gif",
		"xltm": "icxltm.png",
		"xltx": "icxltx.png",
		"xml": "icxml.gif",
		"xps": "icxps.gif",
		"xsd": "icxsd.gif",
		"xsl": "icxsl.gif",
		"xsn": "icxsn.png",
		"xslt": "icxslt.gif",
		"zip": "iczip.gif"
};
var languages = null; 
var usedLang = null;
var currentLanguage = null;
var currentLanguageC = null;
var ext = null;
var LCID = null;
var currentUser = null;
var depart = null;
var iFile =0;
var webId = "DMS";
var hasUniquePermission=null;
var browserInfo = null;
var isChrome = null;
var isFirefox = null;
var viewerMode = "integration";
$(document).ready(function () {
    var $dialogDiv = $("<div id='DialogDiv' class='MainDialogContainer'><iframe id='DialogIframe' class='FullArea'></iframe></div>");

    $(".body").append($dialogDiv);

    if (usedLang == null) {	
		// call server and return used language
		// on success get the html document and append the <script.... 				
		// call Translate()
		$.ajax({
	        type: "POST",
	        url: j2eServerConnector,					      
	        data: {"s_cmd":"getLanguage"},
	        dataType: "json",
	        success: function(retVal){
	        	usedLang = retVal.d.lang.toString().toLowerCase();
	        	currentLanguage = usedLang;
	        	currentUser = retVal.d.user.toString();
	        	depart = retVal.d.depart.toString();
	        	languages = retVal.d.languages.toString();
	        	hasUniquePermission = retVal.d.hasUniquePermission;
	        	showLoading();
	        	
	        	if(usedLang == "ar"){
	        		ext = "SA";
	        		LCID = "12289";
	        		currentLanguageC = "ar";
	        		$("head").append('<link href="apps/dms/scripts/css/DMS.ar-SA.css" rel="stylesheet" /><link id="SweetAlertStyleSheet" href="apps/dms/scripts/css/SweetAlert.ar-SA.css" rel="stylesheet" />');
	        		 
	        	}else if(usedLang == "en"){
	        		$("head").append('<link href="apps/dms/scripts/css/DMS.css" rel="stylesheet" /><link id="SweetAlertStyleSheet" href="apps/dms/scripts/css/SweetAlert.css" rel="stylesheet" />');
	        		 
	        		ext = "US";
	        		currentLanguageC = "en";
	        	    LCID = "1111";
	        	}else if(usedLang == "fr"){
	        		ext = "FR";
	        		currentLanguageC = "fr";
	        		$("head").append('<link href="apps/dms/scripts/css/DMS.css" rel="stylesheet" /><link id="SweetAlertStyleSheet" href="apps/dms/scripts/css/SweetAlert.css" rel="stylesheet" />');
	        		 
	        	}
	        	var files = Array(j2eServerHtml+'js/Resources-T411_03/Resources.'+usedLang+'-'+ext+'.js',
	        			"apps/dms/templates/js/jquery-ui-1.11.4.js" ,
	        			"apps/dms/templates/js/jstree.js" ,
	        			"apps/dms/templates/js/sweetalert-dev.js",
	        			"apps/dms/templates/js/jquery.ui-contextmenu.min.js",
	        			"apps/dms/templates/js/jquery.dataTables.min.js",
	        			"apps/dms/templates/js/jqsimplemenu.js",
	        			"apps/dms/templates/js/jquery.highlight.js");
	        	
	        	loadJSFiles(files);
	     	        	
	        },
	        failure: function (response) {
	            alertMessage(resources_Warning, response.d, resources_Ok);
	        }
	    });
		
	} else {
		loadPageTranslate();
	}
    
    $(document).mouseup(function (e) {
        var container1 = $("#userMenu");
        var container2 = $("#topTabs");
        var languageDropdown = $("#userMenu > li:last-child");
        //if (!languageDropdown.is(e.target) || (!container1.is(e.target) && !$("#userMenu > li:last-child").is(e.target))) {
        if (!$("#userOptions > i, #userOptions > img, #userOptions > span").is(e.target) && !languageDropdown.is(e.target) && languageDropdown.has(e.target).length === 0) {
            GetMainParentWindow(window).$("#langs").slideUp("medium");
            GetMainParentWindow(window).$("#userMenu").slideUp("medium");
            if ($(window.document).find(".ui-contextmenu").length != 0) {
                if (!(e.clientX >= $(window.document).find(".ui-contextmenu")[0].offsetLeft && e.clientX <= ($(window.document).find(".ui-contextmenu")[0].offsetLeft + $("#" + $(window.document).find(".ui-contextmenu")[0].id).width())
                    && e.clientY >= $(window.document).find(".ui-contextmenu")[0].offsetTop && e.clientY <= ($(window.document).find(".ui-contextmenu")[0].offsetTop + $("#" + $(window.document).find(".ui-contextmenu")[0].id).height()))) {
                    $(window.parent.document).find(".vakata-context").slideUp("medium");
                    $(window.document).find(".ui-contextmenu").slideUp("medium");
                }
                $(window.document).find(".ui-menu-item").click(function () {
                    $(window.parent.document).find(".vakata-context").slideUp("medium");
                    $(window.document).find(".ui-contextmenu").slideUp("medium");
                });

            } else if ($(window.document).find(".vakata-context").length != 0) {
                if (!(e.clientX >= $(window.document).find(".vakata-context")[0].offsetLeft && e.clientX <= ($(window.document).find(".vakata-context")[0].offsetLeft + $(window.document).find(".vakata-context")[0].clientWidth + 20))
                    && e.clientY >= $(window.document).find(".vakata-context")[0].offsetTop && e.clientY <= ($(window.document).find(".vakata-context")[0].offsetTop + $(window.document).find(".vakata-context")[0].clientHeight)) {
                    $(window.parent.document).find(".vakata-context").slideUp("medium");
                    $(window.document).find(".ui-contextmenu").slideUp("medium");
                }

            } else {
                $(window.parent.document).find(".vakata-context").slideUp("medium");
                $(window.document).find(".ui-contextmenu").slideUp("medium");
            }

            //if (e.target.id == $("#" + $(window.document).find(".ui-contextmenu")[0].id)) {

            //} else {
            //    $(window.parent.document).find(".vakata-context").slideUp("medium");
            //    $(window.document).find(".ui-contextmenu").slideUp("medium");
            //}
            //$(window.parent.document).find(".vakata-context").slideUp("medium");
            //$(window.document).find(".ui-contextmenu").slideUp("medium");
            if (typeof (GetMainParentWindow(window).removeContextStyle) != "undefined") {
                GetMainParentWindow(window).removeContextStyle();
            }
        }
        if (!container2.is(e.target) && container2.has(e.target).length === 0 && typeof (GetMainParentWindow(window).$("#jqxMenu").jqxMenu) != "undefined") {
            var contextMenu = GetMainParentWindow(window).$("#jqxMenu").jqxMenu();
            contextMenu.slideUp();
        }
        //GetMainParentWindow(window).$("#langs").slideUp("medium");
        //GetMainParentWindow(window).$("#userMenu").slideUp("medium");
        //$(window.parent.document).find(".vakata-context").slideUp("medium");
        //GetMainParentWindow(window).removeContextStyle();
    });
    //webTitle = JSON.parse(webTitle);
    browserInfo = getBrowserInfo();

    isChrome = browserInfo.indexOf("Chrome") != -1 ? true : false
    isFirefox = browserInfo.indexOf("Firefox") != -1 ? true : false

});

function loadJSFiles(files){
		loadJSFile(files[iFile],files);
}

function loadJSFile(file,files){
	if(file != undefined){
	  return $.getScript(file,function(){
	       iFile ++;
		   loadJSFiles(files);
		  });
	  
	}else{
		loadPageTranslate();
	}
}
function loadPageTranslate(){
	afterLoad();
	Translate();
	GetMainParentWindow(window).hideLoading();
}

function ScomboboxRelativeToParent(ComboItem) {
    $(".scombobox").scombobox('close');
    var scomboboxWidth = ComboItem[0].clientWidth;
    var scomboboxOffset = $(ComboItem).offset();
    $(ComboItem).find("div.scombobox-list").css("width", scomboboxWidth);

    if (($(ComboItem).closest('form')[0].clientHeight - ($(ComboItem).offset().top + $(ComboItem)[0].clientHeight)) > $(ComboItem).children("div.scombobox-list").height()) {
        $(ComboItem).find("div.scombobox-list").css("top", scomboboxOffset.top + 25);
        $(ComboItem).find("div.scombobox-list").css("bottom", "auto");
        $(ComboItem).find("div.scombobox-list").css("border-top", "none");
        $(ComboItem).find("div.scombobox-list").css("border-bottom", "1px solid rgb(233,233,233)");
    }
    else {
        $(ComboItem).find("div.scombobox-list").css("bottom", $(ComboItem).closest('form')[0].clientHeight - $(ComboItem).offset().top);
        $(ComboItem).find("div.scombobox-list").css("top", "auto");
        $(ComboItem).find("div.scombobox-list").css("border-bottom", "none");
        $(ComboItem).find("div.scombobox-list").css("border-top", "1px solid rgb(233,233,233)");
    }
}

function findPosition(oElement) {
    if (typeof (oElement.offsetParent) != 'undefined') {
        for (var posX = 0, posY = 0; oElement; oElement = oElement.offsetParent) {
            posX += oElement.offsetLeft;
            posY += oElement.offsetTop;
        }
        return [posX, posY];
    } else {
        return [oElement.x, oElement.y];
    }
}

function getQuerystring(key, default_) {
    if (default_ == null) default_ = "";
    key = key.replace(/[\[]/, "\\\[").replace(/[\]]/, "\\\]");
    var regex = new RegExp("[\\?&]" + key + "=([^&#]*)");
    var qs = regex.exec(window.location.href);
    if (qs == null)
        return default_;
    else
        return qs[1];
}

var currentDialog = null;
function CloseDialog(result, data) {
    try {
        setTimeout(function () {
        	if(currentDialog)
            currentDialog.extendeddialog('close');
        	else
        		{
        		parent.CloseDialog(0);
        		}
            if (typeof (data) != "undefined") {
                dialogCLosedHandler(result, data);
            }
        }, 100);
        // currentDialog.dialog('destroy');

    } catch (ex) { }
}
function OpenDialog(iframeId, divId, url, width, height, title, resizable, closeEventHandler,isGetRecords) {
	
	if (isGetRecords == true) {
		if (url.indexOf("GetDMSRecords") < 0)
			url = "GetDMSRecords?Template="+url.replace('?', '&');
	}

	else {
		if (url.indexOf("ShowPage") < 0)
			url = "ShowPage?Template=" + j2eServerHtml + url.replace('?', '&');
		
	}
			
	var getOptions = function () {
        return {
            autoOpen: false,
            title: title,
            modal: true,
            height: height,
            width: width,
            minimizable: true,
            maximizable: true,
            minimizeIcon: "ui-icon-minus",
            maximizeIcon: "ui-icon-Maximize",
            restoreIcon: "ui-icon-newwin",
            minimizeText: "minimize",
            maximizeText: "maximize",
            restoreText: "restore",
            resizeOnDlbclick: true,
            minimizeLocation: "left",
            close: function (event, ui) {
                $("#" + iframeId).prop('src', '');
                if (typeof (closeEventHandler) != "undefined") {
                    dialogCLosedHandler = closeEventHandler;
                    closeEventHandler();
                }
                $(this).extendeddialog('destroy');
            }
        };
    }
    $("#" + iframeId).prop('src',  url);
    currentDialog = $('#' + divId).extendeddialog(getOptions());
    currentDialog.extendeddialog("open");
}
/*function OpenDialog(iframeId, divId, url, width, height, title, resizable, closeEventHandler, draggable) {
    //if (title != "Document View") {
    //    window.parent.showLoading();
    //}
//	$("#"+iframeId).hide();
//	showLoading();
	if(url.indexOf("ShowPage") < 0)
		url = "ShowPage?Template="+j2eServerHtml + url.replace('?', '&');
    currentDialog = $("#" + divId).dialog({
        autoOpen: false,
        height: height,
        width: width,
        modal: true,
        resizable: resizable,
        title: title,
        close: function (event, ui) {
            $("#" + iframeId).prop('src', '');
            if (typeof (closeEventHandler) != "undefined") {
                dialogCLosedHandler = closeEventHandler;
                closeEventHandler();
            }
            $(this).dialog('destroy');
        }
    });
    $("#" + iframeId).prop('src', url);
    currentDialog.dialog("open");
    $("#" + divId).parent().css("display", "none");
	showLoading();
}*/

function ResizeDialog(newWidth, newHeight, title) {
    try {
        if (typeof (newWidth) != "undefined" && typeof (newHeight) != "undefined") {
            currentDialog.extendeddialog("option", "width", newWidth);
            currentDialog.extendeddialog("option", "height", newHeight);
        }
        if (typeof (title) != "undefined") {
            currentDialog.extendeddialog("option", "title", title);
        }
    }
    catch (e)
    { }
}

function CallWebMethod(url, data, onSuccess, onError) {
    $.ajax({
        type: "POST",
        url: url,
        data: data,
        //contentType: "application/json; charset=utf-8",
        dataType: "json",
        success: onSuccess,
        error: onError
    });
}
function CallWebMethodSync(url, data, onSuccess, onError) {
    $.ajax({
        type: "POST",
        url: url,
        data: data,
        //contentType: "application/json; charset=utf-8",
        dataType: "json",
        async: false,
        success: onSuccess,
        error: onError
    });
}

function guid() {
    function s4() {
        return Math.floor((1 + Math.random()) * 0x10000)
          .toString(16)
          .substring(1);
    }
    return s4() + s4() + '-' + s4() + '-' + s4() + '-' +
      s4() + '-' + s4() + s4() + s4();
}

function getRestrictedChars() {
    var RestrictedCharacters = ["~", "#", "%", "&", "*", "<", ">", "{", "}", ":", "?", "/", "\\", "+", "\""];
    return RestrictedCharacters;
}

function ValidateFileName(fileName) {
    var pattern = new RegExp(/[[~`#%\&*\\[\]\\'\/{}|\\":<>]/);
    if (pattern.test(fileName)) {
        return false;
    }
    return true;
}

function CreateNewWordDocument(strTemplate, strSaveLocation, strProgID, bXMLForm, bWarning) {
    var objEditor;
    var L_NewDocumentRuntimeError_Text;
    var L_NewDocumentError_Text;
    var fRefreshOnNextFocus = false;
    var L_NewFormLibTb1_Text = resources_DocumentCreationErrorTryTheFollowingMessage;
    var L_NewFormLibTb2_Text = resources_FeatureErrorMessage;
    var L_NewDocLibTb1_Text = resources_DocumentCreationErrorTryTheFollowingMessage;
    var L_NewDocLibTb2_Text = resources_DocumentCreationErrorMessage;

    if (bXMLForm) {
        var L_NewDocumentRuntimeError_Text = L_NewFormLibTb1_Text;
        var L_NewDocumentError_Text = L_NewFormLibTb2_Text;
    }
    else {
        var L_NewDocumentRuntimeError_Text = L_NewDocLibTb1_Text;
        var L_NewDocumentError_Text = L_NewDocLibTb2_Text;
    }
    try {
        objEditor = new ActiveXObject(strProgID + ".2");
        if (!objEditor.CreateNewDocument2(strTemplate, strSaveLocation)) {
            window.parent.alertMessage(resources_Warning, L_NewDocumentRuntimeError_Text, resources_Ok);
            //alert(L_NewDocumentRuntimeError_Text);
            strReturnVal = resources_Warning;
            return strReturnVal;
        }
        fRefreshOnNextFocus = objEditor.PromptedOnLastOpen();
        //setTimeout("SetWindowRefreshOnFocusTest()", 5000);
        return true;
    }
    catch (E) {
    }
    try {
        objEditor = new ActiveXObject(strProgID + ".1");
        window.onfocus = null;
        if (!objEditor.CreateNewDocument(strTemplate, strSaveLocation)) {
            alertMessage(resources_Warning, L_NewDocumentRuntimeError_Text, resources_Ok);
            //alert(L_NewDocumentRuntimeError_Text);
        }
        else {
            //setTimeout("SetWindowRefreshOnFocusTest()", 5000);
        }
        return true;
    }
    catch (E) {
        if (bWarning) {
            alertMessage(resources_Warning, L_NewDocumentError_Text, resources_Ok);
            //alert(L_NewDocumentError_Text);
        }
    }
}

function SetWindowRefreshOnFocusTest() {
}

function alertMessage(title, message, confirmButtonText, customClass) {
    if (customClass == null || customClass == undefined) {
        swal({
            title: title,
            text: message,
            confirmButtonText: confirmButtonText,
            cancelButtonText: resources_Cancel,
            confirmButtonColor: "#3498DB",
            customClass: "ButtonFullWidth"
        });
    }
    else {
        swal({
            title: title,
            text: message,
            confirmButtonText: confirmButtonText,

            confirmButtonColor: "#3498DB",
            customClass: "ButtonFullWidth",
            customClass: customClass
        });
    }
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
        if (currentLanguage.toLowerCase() == "ar-sa") {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
        } else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
}

function confirmMessage(title, message, confirmButtonText, closeOnConfirmation, confirmFunction) {
    swal({
        title: title,
        text: message,
        showCancelButton: true,
        cancelButtonColor: "#3498DB",
        confirmButtonColor: "#3498DB",
        confirmButtonText: confirmButtonText,
        closeOnConfirm: closeOnConfirmation
    },
    function () {
        confirmFunction();
    });
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
        if (currentLanguage.toLowerCase() == "ar-sa") {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
        } else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
}

function Redirect(url) {
    window.location.href = url;
}

//STH: create tab

function resizeRightPanel() {
	if(document.getElementById("tab-container"))
    var tabContainerToolbar = document.getElementById("tab-container").clientHeight;
    if(tabContainerToolbar != undefined)
    $('#div_TabsIframes').css("height", "calc(100% - " + tabContainerToolbar + "px)");
}

function CreateTab(title, id, url, withRefresh, path, node,isGetRecords) {
	//AJD
	if(isGetRecords)
	{
		url = "GetDMSRecords?Template="+ url;
	}else
	//~

	//EAS 
	if(url.indexOf("R.LIST_TLB.ADDON") != -1){
		url = "ShowPage?Template="+j2eServerHtml + url;
	}
	else{
		url = "ShowPage?Template="+j2eServerHtml + url.replace('?', '&');
	}
	//~

    //var maxNumber = 8;
    treeOpen = true;
    var tab = document.createElement("li");
    tab.id = "li_" + id.toLowerCase();
    var refreshTab = false;
    if (typeof (withRefresh) != "undefined") {
        refreshTab = withRefresh;
    }
    //Tab doesnt exist, create in all cases
    if (document.getElementById("li_" + id.toLowerCase()) == null) {
        showLoading();
        //if ($("#topTabs").children().length >= maxNumber) {
        //    alertMessage("Error", "An opened tab must be closed before you can open an extra tab.", resources_Ok);
        //}
        //else {
        var href = document.createElement("a");
        href.id = "href_" + id.toLowerCase();
        href.innerHTML = title;
        href.href = "#";
        //if (typeof (path) != "undefined") {
        //    href.title = path;
        //}
        var img = document.createElement("img");
        img.src = "apps/dms/scripts/css/images/CloseTab.svg";
        img.title = resources_Close;
        img.style["cursor"] = "pointer";
        $(img).click(function () {
            var id = $(this).parent()[0].id.replace("li_", "ifr_");
            $("#" + id).remove();
            SetTheTabsDesignsOnClose($(this).parent());
        });
        tab.appendChild(href);
        tab.appendChild(img);
        var iframe = document.createElement("iframe");
        iframe.id = "ifr_" + id.toLowerCase();
        iframe.src = url;
        iframe.height = "90%";
        iframe.className = "rightPanelFrame";
        $(".rightPanelFrame").css("display", "none");
        $(iframe).css("display", "block");
        $("#div_TabsIframes").append(iframe);
        $(".tab-container").css("display", "block");
        $(tab).click(function () {
            ActivateTab(this);
        });
        $(tab).bind('mousedown', function (event) {
            //var rightClick = isRightClick(event);
            if (event.which == 3) {
                CreateTabContextMenu(this, tab.id, node, event);
            }
        });
        $(".tab-container ul").append(tab);

        $(tab).siblings().removeClass("active");
        $(tab).addClass("active");
    }
    else {
        if (url.toLowerCase().indexOf("displayitems") >= 0 || url.toLowerCase().indexOf("foldersearch") >= 0 || url.toLowerCase().indexOf("queryid") >= 0 || refreshTab) {
            showLoading();
            // window.parent.showLoading();
            UpdateTabData(title, id.toLowerCase(), url);
        }
        else {
            ActivateTab(document.getElementById("li_" + id.toLowerCase()));
        }
    }
    resizeRightPanel();
    if (typeof (window.screen.width) == 'number') {
        if ((window.screen.width) < 768) {
            console.log("here" + window.screen.width);
            ToggleTreePanel();
        }
    }
}

function CreateTabContextMenu(tab, tabId, node, event) {
    $("#TabMenuList").empty();
    var tabContextMenu = $("#jqxMenu").jqxMenu({ autoOpenPopup: false, mode: 'popup' });

    //Close Button
    var CloseLi = document.createElement("li");
    var CloseHref = document.createElement("a");
    CloseHref.innerHTML = resources_Close;
    CloseHref.href = "#";
    $(CloseLi).bind('click', function () {
        var id = tabId.replace("li_", "ifr_");
        $("#" + id).remove();
        SetTheTabsDesignsOnClose($("#" + tabId));
        tabContextMenu.slideUp();
    });
    var CloseImg = document.createElement("img");
    CloseImg.src = "/_layouts/15/DMS2013/css/images/CloseTab.svg";
    CloseImg.title = resources_Close;
    $(CloseLi).append(CloseImg);
    $(CloseLi).append(CloseHref);
    $("#TabMenuList").append(CloseLi);

    //Close All Button
    var CloseAllLi = document.createElement("li");
    var CloseAllHref = document.createElement("a");
    CloseAllHref.innerHTML = resources_CloseAll;
    CloseAllHref.href = "#";
    $(CloseAllLi).bind('click', function () {
        $("#" + tabId).siblings('li').each(function () {
            $(this).remove();
            var id = this.id.replace("li_", "ifr_");
            $("#" + id).remove();
        });
        $("#" + tabId).remove();
        var id = tabId.replace("li_", "ifr_");
        $("#" + id).remove();
        tabContextMenu.slideUp();
    });
    var CloseAllImg = document.createElement("img");
    CloseAllImg.src = "apps/dms/scripts/css/images/CloseAll.svg";
    CloseAllImg.title = resources_CloseAll;
    $(CloseAllLi).append(CloseAllImg);
    $(CloseAllLi).append(CloseAllHref);
    $("#TabMenuList").append(CloseAllLi);

    //Close All But This Button
    var CloseAllButThisLi = document.createElement("li");
    var CloseAllButThisHref = document.createElement("a");
    CloseAllButThisHref.innerHTML = resources_CloseAllButThis;
    CloseAllButThisHref.href = "#";
    $(CloseAllButThisLi).bind('click', function () {
        $("#" + tabId).siblings('li').each(function () {
            $(this).remove();
            var id = this.id.replace("li_", "ifr_");
            $("#" + id).remove();
        });
        ActivateTab(tab);
    });
    var CloseAllButThisImg = document.createElement("img");
    CloseAllButThisImg.src = "apps/dms/scripts/css/images/CloseAllButThis.png";
    CloseAllButThisImg.title = resources_CloseAllButThis;
    $(CloseAllButThisLi).append(CloseAllButThisImg);
    $(CloseAllButThisLi).append(CloseAllButThisHref);
    $("#TabMenuList").append(CloseAllButThisLi);

    //Go to location Button
    if (typeof (node) != "undefined") {
        var LocationLi = document.createElement("li");
        var LocationHref = document.createElement("a");
        LocationHref.innerHTML = resources_GoToLocation;
        LocationHref.href = "#";
        $(LocationLi).bind('click', function () {

            //var rowItem = table.rows('.selected').data()[0];
            //sessionStorage.setItem("LocationRowId", tabId.split("_")[1].toString().toLowerCase());
            var folderId;
            var data = JSON.stringify({ itemId: tabId.split("_")[1] });
            var rootNode = $('#jstree').jstree(true).get_node($("#" + webId));
            $("#jstree").jstree("open_node", rootNode);

            var data = { itemId: tabId.split("_")[1] ,"s_cmd":"getfolderheirarchybyid"};
            CallWebMethod(j2eServerConnector, data, function (retVal) {

                $('#jstree').jstree("deselect_all");
                folderStructure = retVal.d;
//                folderStructure = JSON.parse(retVal.d);

                var node = $('#jstree').jstree(true).get_node($("#" + folderStructure[folderStructure.length - 1].Id));
                folderStructure.splice(folderStructure.length - 1, 1);

                var currentNode = node;

                while (folderStructure.length > 0 && node && node.state.loaded) {
                    node = $('#jstree').jstree(true).get_node($("#" + folderStructure[folderStructure.length - 1].Id));
                    if (node) {
                        folderStructure.splice(folderStructure.length - 1, 1);
                        currentNode = node;
                    }
                }

                sessionStorage.setItem("folderStructure", JSON.stringify(folderStructure));
                if (folderStructure.length == 0) {
                    $('#jstree').jstree("select_node", node);
                }

                $("#jstree").jstree("open_node", currentNode);

                hideLoading();
            }, function (fail) {

            });
            tabContextMenu.slideUp();
        });
        var LocationImg = document.createElement("img");
        LocationImg.src = "apps/dms/scripts/css/images/Open.svg";
        LocationImg.title = resources_GoToLocation;
        $(LocationLi).append(LocationImg);
        $(LocationLi).append(LocationHref);
        $("#TabMenuList").append(LocationLi);
    }

    var scrollTop = $(window).scrollTop();
    var scrollLeft = $(window).scrollLeft();
    tabContextMenu.jqxMenu('open', parseInt(event.clientX, 10) + 5 + scrollLeft, parseInt(event.clientY, 10) + 5 + scrollTop);
    return false;
}

function ActivateTab(tab) {
    $(".rightPanelFrame").css("display", "none");
    $("#ifr_" + tab.id.split("i_")[1]).css("display", "block");
    $(tab).siblings().removeClass("active");
    $(tab).addClass("active");
}

function UpdateTabData(title, id, url) {
    ActivateTab(document.getElementById("li_" + id.toLowerCase()));
    var iframe = document.getElementById("ifr_" + id.toLowerCase());
    var ahref = document.getElementById("href_" + id.toLowerCase());
    ahref.innerHTML = title;
    iframe.src = url;
}

function SetTheTabsDesignsOnClose(tab) {
    var nextTab = $(tab).next().length > 0 ? $(tab).next() : ($(tab).prev().length > 0 ? $(tab).prev() : null);
    $(tab).remove();
    $(nextTab).click();
    resizeRightPanel();
}

function submitFORM(path, method, params) {
    method = method || "post"; 
 
    var form = document.createElement("form");
    form.setAttribute("style","display:none;");
    form.setAttribute("method", method);
    form.setAttribute("action", path);
    form.setAttribute("id", "downloadFromHidden");
    form.setAttribute("target", "downloadFrame");
 
    //Move the submit function to another variable
    //so that it doesn't get overwritten.
    form._submit_function_ = form.submit;
 
    for(var key in params) {
        if(params.hasOwnProperty(key)) {
            var hiddenField = document.createElement("input");
            hiddenField.setAttribute("type", "hidden");
            hiddenField.setAttribute("name", key);
            hiddenField.setAttribute("value", params[key]);
 
            form.appendChild(hiddenField);
         }
    }
 
    document.body.appendChild(form);
    form._submit_function_();
    $('#downloadFromHidden').submit(function (event) {
//    	 sendContactForm();
    	 event.preventDefault();
    	 return false;
    	});
}
function ReloadActiveTab() {
    if ($(".active").length > 0) {
        var id = $(".active").attr("id").replace("li_", "ifr_");
        if ($("#" + id + "").length > 0) {
            $("#" + id + "").attr("src", $("#" + id + "").attr("src"));
        }
    }
    else
    {
    	window.location.href = window.location.href;
    }
}

function ReBuildGridInActiveTab() {
    if ($(".active").length > 0) {
        var id = $(".active").attr("id").replace("li_", "ifr_");
        if ($("#" + id + "").length > 0) {
            if (typeof ($("#" + id + "")[0].contentWindow.ReBuildGrid) != "undefined") {
                $("#" + id + "")[0].contentWindow.ReBuildGrid();
            }
        }
    }
}

function showLoading() {
    //$('#overlay').fadeIn('slow');
    SpinMask(false);
}

function hideLoading() {
    //$('#overlay').hide().fadeOut('slow');
    SpinMask(true);
}

function GetMainParentWindow(currentWindow) {
    if (typeof (currentWindow) == "undefined") {
        currentWindow = window;
    }
    if (currentWindow.parent.location.href.toLowerCase().indexOf("dmsc") >= -1) {
        return currentWindow.parent;
    }
    else {
        return GetMainParentWindow(currentWindow.parent);
    }
}

/**
 * DHTML date validation script for dd/mm/yyyy. Courtesy of SmartWebby.com (http://www.smartwebby.com/dhtml/datevalidation.asp)
 */
// Declaring valid date character, minimum year and maximum year
var dtCh = "/";
var minYear = 1900;
var maxYear = 2100;

function isInteger(s) {
    var i;
    for (i = 0; i < s.length; i++) {
        // Check that current character is number.
        var c = s.charAt(i);
        if (((c < "0") || (c > "9"))) return false;
    }
    // All characters are numbers.
    return true;
}

function stripCharsInBag(s, bag) {
    var i;
    var returnString = "";
    // Search through string's characters one by one.
    // If character is not in bag, append to returnString.
    for (i = 0; i < s.length; i++) {
        var c = s.charAt(i);
        if (bag.indexOf(c) == -1) returnString += c;
    }
    return returnString;
}

function daysInFebruary(year) {
    // February has 29 days in any year evenly divisible by four,
    // EXCEPT for centurial years which are not also divisible by 400.
    return (((year % 4 == 0) && ((!(year % 100 == 0)) || (year % 400 == 0))) ? 29 : 28);
}

function DaysArray(n) {
    for (var i = 1; i <= n; i++) {
        this[i] = 31
        if (i == 4 || i == 6 || i == 9 || i == 11) { this[i] = 30 }
        if (i == 2) { this[i] = 29 }
    }
    return this
}

function isDate(dtStr) {
    var daysInMonth = DaysArray(12)
    if(dtStr.indexOf(dtCh) <0 ){
    	dtCh = "-";
    }
    var pos1 = dtStr.indexOf(dtCh)
    var pos2 = dtStr.indexOf(dtCh, pos1 + 1)
    if(pos1 > 2){
    	var  strYear = dtStr.substring(0, pos1)
 	    var strMonth = dtStr.substring(pos1 + 1, pos2)
 	    var strDay = dtStr.substring(pos2 + 1)
    }else{
	    var strDay = dtStr.substring(0, pos1)
	    var strMonth = dtStr.substring(pos1 + 1, pos2)
	    var strYear = dtStr.substring(pos2 + 1)
    }
    strYr = strYear
    if (strDay.charAt(0) == "0" && strDay.length > 1) strDay = strDay.substring(1)
    if (strMonth.charAt(0) == "0" && strMonth.length > 1) strMonth = strMonth.substring(1)
    for (var i = 1; i <= 3; i++) {
        if (strYr.charAt(0) == "0" && strYr.length > 1) strYr = strYr.substring(1)
    }
    month = parseInt(strMonth)
    day = parseInt(strDay)
    year = parseInt(strYr)
    if (pos1 == -1 || pos2 == -1) {
        window.parent.alertMessage(resources_Warning, resources_DateFormatShouldBe, resources_Ok);
        return false
    }
    if (strMonth.length < 1 || month < 1 || month > 12) {
        window.parent.alertMessage(resources_Warning, resources_EnterValidMonth, resources_Ok)
        return false
    }
    if (strDay.length < 1 || day < 1 || day > 31 || (month == 2 && day > daysInFebruary(year)) || day > daysInMonth[month]) {
        window.parent.alertMessage(resources_Warning, resources_EnterValidDay, resources_Ok)
        return false
    }
    if (strYear.length != 4 || year == 0 || year < minYear || year > maxYear) {
        window.parent.alertMessage(resources_Warning, resources_ValidFourDigitYear + minYear + resources_And + maxYear, resources_Ok)
        return false
    }
    if (dtStr.indexOf(dtCh, pos2 + 1) != -1 || isInteger(stripCharsInBag(dtStr, dtCh)) == false) {
        window.parent.alertMessage(resources_Warning, resources_EnterValidDate, resources_Ok)
        return false
    }
    dtCh = "/";
    return true
}

function Translate() {
    $("[ResourceKey]").each(function () {
        if ($(this).attr("ResourceAttribute").toLowerCase() == "text") {
            $(this).append(window[$(this).attr("ResourceKey")]);
        }
        else {
            if ($(this).attr("ResourceAttribute").toLowerCase() == "innerhtml") {
                $(this)[0].innerHTML = $(this)[0].innerHTML + window[$(this).attr("ResourceKey")];
            }
            else {
                $(this).attr($(this).attr("ResourceAttribute"), window[$(this).attr("ResourceKey")]);
            }
        }
    });
}


function isValidEmailAddress(emailAddress) {
    var pattern = /^([a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+(\.[a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+)*|"((([ \t]*\r\n)?[ \t]+)?([\x01-\x08\x0b\x0c\x0e-\x1f\x7f\x21\x23-\x5b\x5d-\x7e\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|\\[\x01-\x09\x0b\x0c\x0d-\x7f\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]))*(([ \t]*\r\n)?[ \t]+)?")@(([a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.)+([a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.?$/i;
    return pattern.test(emailAddress);
};

var treeOpen = true;
function ToggleTreePanel() {
    if (treeOpen) {
        $(".left-panel").hide();
        $(".right-panel").show();
        $(".home_RightPanel").css("width", "calc(100% - 12px)");
        $(".MainPanelsToggle").css("float", "left");
        $(".MainPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/MaximizeArabic.svg");
        $(".MainPanelsToggle").find("img").css("right", "auto");
        $(".MainPanelsToggle").find("img").css("left", "8px");
        resizeRightPanel();
        treeOpen = false;
    }
    else {
        $(".right-panel").hide();
        $(".left-panel").show();
        $(".left-panel").css("width", "calc(100% - 12px)");
        $(".MainPanelsToggle").css("float", "right");
        $(".MainPanelsToggle").find("img").attr("src", "apps/dms/scripts/css/images/Maximize.svg");
        $(".MainPanelsToggle").find("img").css("left", "auto");
        $(".MainPanelsToggle").find("img").css("right", "12px");;
        resizeRightPanel();
        treeOpen = true;
    }
}

$.fn.scrollTo = function (target, options, callback) {
    if (typeof options == 'function' && arguments.length == 2) { callback = options; options = target; }
    var settings = $.extend({
        scrollTarget: target,
        offsetTop: 50,
        duration: 500,
        easing: 'swing'
    }, options);
    return this.each(function () {
        var scrollPane = $(this);
        var scrollTarget = (typeof settings.scrollTarget == "number") ? settings.scrollTarget : $(settings.scrollTarget);
        var scrollY = (typeof scrollTarget == "number") ? scrollTarget : scrollTarget.offset().top + scrollPane.scrollTop() - parseInt(settings.offsetTop);
        scrollPane.animate({ scrollTop: scrollY }, parseInt(settings.duration), settings.easing, function () {
            if (typeof callback == 'function') { callback.call(this); }
        });
    });
}

function IsImage(ext) {
    ext = ext.toLowerCase();
    if (ext == "jpg" || ext == "anim" || ext == "apng" || ext == "bmp" || ext == "gif" || ext == "hdri" || ext == "hevc"
        || ext == "icer" || ext == "icns" || ext == "jng" || ext == "jpeg" || ext == "png" || ext == "xpm") {
        return true;
    }
    else {
        return false;
    }
}
function getBrowserInfo() {
    var ua = navigator.userAgent, tem,
    M = ua.match(/(opera|chrome|safari|firefox|msie|trident(?=\/))\/?\s*(\d+)/i) || [];
    if (/trident/i.test(M[1])) {
        tem = /\brv[ :]+(\d+)/g.exec(ua) || [];
        return 'IE ' + (tem[1] || '');
    }
    if (M[1] === 'Chrome') {
        tem = ua.match(/\b(OPR|Edge)\/(\d+)/);
        if (tem != null) return tem.slice(1).join(' ').replace('OPR', 'Opera');
    }
    M = M[2] ? [M[1], M[2]] : [navigator.appName, navigator.appVersion, '-?'];
    if ((tem = ua.match(/version\/(\d+)/i)) != null)
        M.splice(1, 1, tem[1]);
    return M.join(' ');
}


function monthDiff(d1, d2) {
    var months;
    months = (d2.getFullYear() - d1.getFullYear()) * 12;
    months -= d1.getMonth();// + 1;
    months += d2.getMonth();
    return months <= 0 ? 0 : months;
}


Array.prototype.contains = function (obj) {
    var i = this.length;
    while (i--) {
        if (this[i] == obj) {
            return true;
        }
    }
    return false;
};

String.prototype.contains = function (it) { return this.indexOf(it) != -1; };

function InitializeDatePicker(calendarType, calendarLanguage, disableOldDate) {

    var calendar = $.calendars.instance();
    var formats = ['mm/dd/yyyy', 'M d, yyyy', 'MM d, yyyy',
        'mm/dd/yy', 'dd/mm/yyyy', 'mm/dd/yyyy (\'w\'w)',
        '\'Day\' d \'of\' MM, YYYY', calendar.ATOM, calendar.COOKIE,
        calendar.FULL, calendar.ISO_8601, calendar.JULIAN,
        calendar.RFC_822, calendar.RFC_850, calendar.RFC_1036,
        calendar.RFC_1123, calendar.RFC_2822, calendar.RSS,
        calendar.TICKS, calendar.TIMESTAMP, calendar.W3C];

    var cal = $.calendars.instance(calendarType, calendarLanguage);
    if (calendarLanguage == "en-us") {
        calendarLanguage = '';
        cal = $.calendars.instance(calendarType);
    }
    if (typeof disableOldDate != "undefined") {
        var yesterday = new Date();
        //yesterday.setDate(new Date().getDate() - 1);

        var minDateVal = (yesterday.getDate()) + "/" + (yesterday.getMonth() + 1) + "/" + yesterday.getFullYear();

        $(".calendarPicker").calendarsPicker({ calendar: cal, minDate: convertDates('gregorian', calendarType, yesterday.getFullYear(), yesterday.getMonth() + 1, yesterday.getDate()), dateFormat: 'dd/mm/yyyy' });
    } else {
        $(".calendarPicker").calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy' });
    }

}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function convertDates(fromCalendarType, toCalendareType, year, month, day) {
    var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
    var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
    return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
}
