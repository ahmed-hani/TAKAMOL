var j2eServerConnector = "DMSC";
var j2eServerHtml = "apps/dms/templates/";
var j2eServerIframe = "ShowPage?Template="+j2eServerHtml;
var j2eServerGetRecord = "GetDMSRecords?Template="+j2eServerHtml;
var browserInfo = null;
var isChrome = null;
var isFirefox = null;
var webId = "DMS";
var iFile = 0;
var viewerMode = "integration";
//var webTitle = null;
if (!String.prototype.startsWith) {
	  String.prototype.startsWith = function(searchString, position) {
	    position = position || 0;
	    return this.indexOf(searchString, position) === position;
	  };
	}

var calendarLanguage = "${se.language1}".toLowerCase(); 
var bothCal = "false";
if("${se.ctsShowHijri}" == "both"){
	bothCal = "true";
	var calendarType = "gregorian";
}
else 
	if("${se.ctsShowHijri}" == "true")
	var calendarType = 'islamic'; 
else
	var calendarType = 'gregorian';


$(document).ready(function () {
	

		
    var $dialogDiv = $("<div id='DialogDiv' class='MainDialogContainer'><iframe id='DialogIframe' class='FullArea'></iframe></div>");

    $(".body").append($dialogDiv);

    Translate();
    $(document).mouseup(function (e) {
        var container1 = $("#userMenu");
        var container2 = $("#topTabs");
        var languageDropdown = $("#userMenu > li:last-child");
        //if (!languageDropdown.is(e.target) || (!container1.is(e.target) && !$("#userMenu > li:last-child").is(e.target))) {
        if (!$("#userOptions > i, #userOptions > img, #userOptions > span").is(e.target) && !languageDropdown.is(e.target) && languageDropdown.has(e.target).length === 0) {
            //GetMainParentWindow(window).$("#langs").slideUp("medium");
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
	
	
	if (isGetRecords) {
		if (url.indexOf("GetRecords") < 0)
			url = "GetDMSRecords?CSRFId=${CSRFId}&Template="+url.replace('?', '&');
	}

	else {
		if (url.indexOf("ShowPage") < 0) {
			if (url.indexOf("apps/dms") >= 0) {

				url = "ShowPage?CSRFId=${CSRFId}&Template=" + url.replace('?', '&');

			} else {

				url = "ShowPage?CSRFId=${CSRFId}&Template=" + j2eServerHtml
						+ url.replace('?', '&');
			}

		}
		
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
                if (typeof (closeEventHandler) != "undefined" && typeof (closeEventHandler) != "string") { 
//                if (typeof (closeEventHandler) != "undefined") {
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
	
	if(message == undefined || message == null || message == "" || message == " ")
		message = "${tr.ErrorOccuredContactAdministrator}";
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
        if ("${se.language1}".toLowerCase() == "ar-sa") {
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
        if ("${se.language1}".toLowerCase() == "ar-sa") {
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

function CreateTab(title, id, url, withRefresh, path, node,isGetRecords,showLoadingIcon,isGetForm,scrollable) {
	//AJD
		
	if(isGetRecords)
	{
		url = "GetDMSRecords?CSRFId=${CSRFId}&Template="+ url;
	}else{
		if(isGetForm)
			{
			url = "GetForm?CSRFId=${CSRFId}&Template="+ url;
			}
		else
	//~

	//EAS 
	if(url.indexOf("R.LIST_TLB.ADDON") != -1){
		url = "ShowPage?CSRFId=${CSRFId}&Template="+j2eServerHtml + url;
	}
	else{
		url = "ShowPage?CSRFId=${CSRFId}&Template="+j2eServerHtml + url.replace('?', '&');
	}
	}
	//~

    //var maxNumber = 8;
    treeOpen = true;
    uniqueId = Math.floor(Math.random() * 20000);
    var tab = document.createElement("li");
    if(id == null)
    {
    	tab.id = "li_" + uniqueId;	
    	id = ""+uniqueId;
    }
    else
    {
    	tab.id = "li_" + id.toLowerCase();
    }
    
    var refreshTab = false;
    if (typeof (withRefresh) != "undefined") {
        refreshTab = withRefresh;
    }
    //Tab doesnt exist, create in all cases
    if (id != null && document.getElementById("li_" + id.toLowerCase()) == null) {
    	
    	if(showLoadingIcon == true || showLoadingIcon ==undefined)//AJD 17-2-2017 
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
        if(scrollable)
            iframe.scrolling = "yes";
        else
        	iframe.scrolling = "no";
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
        if (url.toLowerCase().indexOf("contentearchesult") >= 0 || url.toLowerCase().indexOf("displayitems") >= 0 || url.toLowerCase().indexOf("foldersearch") >= 0 || url.toLowerCase().indexOf("queryid") >= 0 || refreshTab) {
        	if(showLoadingIcon == true || showLoadingIcon ==undefined)//AJD 17-2-2017 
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
    CloseAllButThisHref.innerHTML = "${tr.CloseAllExceptThis}";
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
  /*  if (typeof (node) != "undefined") {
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
    }*/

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
/*    else
    {
    	window.location.href = window.location.href;
    }*/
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

function BuildMenu(token, viewName, categoryId, statusId, imagesRootFolder, containerDivId, callBackAfterBuild) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + token + '&viewName=' + viewName + '&categoryId=' + categoryId + '&statusId=' + statusId,
        async: false
    }).then(function (data) {
    	   var rootUl = document.createElement("ul");
           rootUl.id = "site-toolbarId";
           rootUl.setAttribute("class", "site-toolbar");
           //rootUl.setAttribute("parentId", "0");
           $("#" + containerDivId).prepend($(rootUl));
           CreateMenu(data, imagesRootFolder, $(rootUl), containerDivId);
           
           if(viewName =='AddressBookTreeTransfer.html')
    	   {
        	   var selectGroup = '<select id="groupNamesSelect" style="margin: 7px;" onChange="filterByGroup(this)">';
               $.ajax({
                   url: document.getElementById("ActionsUrlHidden").value + 'getgroupnames&token=' + document.getElementById("TokenHidden").value,
                   cache: false
               }).then(function (data) {
            	   selectGroup += '<option value="0"></option>';
                  for (var i = 0; i < data.length ; i++) {
                	  selectGroup += '<option value="'+data[i].groupname+'">'+data[i].groupname+'</option>';
                   };
                   
                   selectGroup += '</select>';
                   $("#" + containerDivId).append(selectGroup);

               }).fail(function (xhr) {
                   Alert(resources_CallFailed);
               });
    	   }
           
           if (typeof (callBackAfterBuild) != 'undefined') {
               callBackAfterBuild();
           }

           //$("#2101")
           $('#tb_Actions > ul > li ul > li.has-children').hover(function () {
               if (($(this).closest('form')[0].clientWidth - ($(this).parent("ul")[0].clientWidth + $(this).parent().offset().left)) > $(this).children('ul')[0].clientWidth) {
                   $(this).find('ul').css("right", "auto");
                   $(this).find('ul').css("left", "calc(100%)");
               }
               else {
                   $(this).find('ul').css("left", "auto");
                   $(this).find('ul').css("right", "calc(100%)");
               }
           });

        $("li[data-name='FilterDropdown'] > ul > li").click(function () {
            $("li[data-name='FilterDropdown'] > ul > li").each(function () {
                $(this).removeClass('SelectedStatus');
            });
            $(this).addClass('SelectedStatus');
        });
           //CreateMoreButton();
           //if (MenuId == 'dropdown' && $(".dropdown li").length == 0) {
           //    $(".inbox_Menu").css("height", "42px");
           //}
       }).fail(function (xhre) {
           alert(1);
       });
} 

function CreateMenu(data, imageRootFolder, UL, ContainerDiv, withoutClick, menuType, responsiveUL) { //classic
    for (var i = 0; i < data.length; i++) {
        //bea - issue m347
        //if (data[i].ParentId == 0 ) {
    	// mfd - issue m369
		/*if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' &&
				data[i].Name != 'Preview') || sessionStorage.isResponsive == '0')) {*/
        if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' && 
    			data[i].Name != 'Preview') || sessionStorage.isResponsive == '0') && data[i].Name!="visualTracking") {
            var mainLi = document.createElement("li");
            //mainLi.setAttribute("class", "site-toolbar");
            mainLi.setAttribute("id", data[i].Id);
           if (data[i].Name == "StatusFilter" || data[i].Name == "AdvancedSearchStatusFilter") {
                mainLi.setAttribute("data-name", "FilterDropdown");
                $(mainLi).addClass("FilterDropdown");
                $(mainLi).addClass("has-children");

            } else if (data[i].Name == "Others") {
                mainLi.setAttribute("data-name", "MoreOptionsDropdown");
                $(mainLi).addClass("has-children");
            }
            var mainAnchor = document.createElement('a');
            // mfd - issue m152 ->
            //mainAnchor.href = "#";
            // mfd - issue m152 <-
            mainAnchor.setAttribute("id", "Anchor_" + data[i].Id);
            MenuAction(data[i].Text, $(mainLi), data[i].Function, data[i].FunctionType);
            var objectAnchor = document.createElement('object');
            if (data[i].Image != '' && data[i].Image != null)
            {
            if(document.getElementById("ActionsUrlHidden").value.indexOf("CTS")>=0 &&  data[i].Image!="MoreOptions.svg")
            	{ 
            		objectAnchor.setAttribute("data", imageRootFolder + data[i].Image);
            		objectAnchor.setAttribute('class', 'iconNoFloat');
            		objectAnchor.setAttribute('type', 'image/svg+xml');
	                imag = document.createElement("i");
	                imag.id = 'imgli_' + data[i].Id;
	                if(data[i].Image.indexOf(".") != -1)//MHA
	            	{
	                	imag.setAttribute("style","background-image:url('"+ imageRootFolder + data[i].Image +"')");
	                	imag.setAttribute("class","icon");
	                	 $(objectAnchor).append(imag);
	            	}
	            	$(mainAnchor).append($(objectAnchor));
	            	}
	          }
            if (data[i].Name == "StatusFilter" || data[i].Name == "AdvancedSearchStatusFilter") {
                $(mainAnchor).append("<span> (${tr.All})</span>");
            } else {
                $(mainAnchor).append("<span>" + data[i].Text + "</span>");
            }
            $(mainLi).append($(mainAnchor));
            $(UL).append($(mainLi));
            CreateSubMenu($(mainLi), data);
        }
    }
    var mainContainerDiv = "ToolBarDiv1";
    if (typeof (ContainerDiv) != "undefined") {
        mainContainerDiv = ContainerDiv;
    }
    
    $("#site-toolbarId > li.FilterDropdown > ul > li a").click(function (element) {
        $("#site-toolbarId > li.FilterDropdown > ul li").each(function () {
            $(this).removeClass('SelectedStatus');
        });
        if ($(this).parent().find("ul").length == 0) {
            $(this).parent().addClass('SelectedStatus');
            $("#site-toolbarId > .FilterDropdown > a > span").html(" (" + $(this).text() + ")")
        }
    });
    $('#' + mainContainerDiv + ' ul > li').hover(function () {
    	if(sessionStorage.isResponsive != '1'){
     	   $(this).siblings().find('ul').hide();
        }
        $(this).siblings().find('>a').css("background-color", "");
    	if ($(this)[0].className == "has-children" || $(this)[0].className == "FilterDropdown has-children") {
            $(this).find('ul').show();
            $(this).find('ul > li > ul').hide();
            $(this).find('ul').css("top", $(this).find("li").offset().top - $(this).offset().top)
    	}
            $(this).find(">a").css("background-color", "#eaeaea");
            return false;
        }, function () {
        	$(this).siblings().find('>a').css("background-color", "");
            $(this).find(">a").css("background-color", "");
            return false;
        }); 
    var dashboard_id = "ifr_DashboardId";
      $('#' + dashboard_id).hover(function(){
    	$('#' + mainContainerDiv + ' ul > li').find('ul').hide();
    	$('#' + mainContainerDiv + ' ul > li').find(">a").css("background-color", "");
    });
    var tree_id = "home_LeftPanel";
    $('#' + tree_id).hover(function(){
    	$('#' + mainContainerDiv + ' ul > li').find('ul').hide();
    	$('#' + mainContainerDiv + ' ul > li').find(">a").css("background-color", "");
    });
    $('#' + mainContainerDiv + ' > ul > li ul > li').hover(function () {
        $(this).siblings().find('>a').css("background-color", "");
        if ($(this)[0].className == "has-children") {
            $(this).find('ul').show();
            $(this).find('ul').css("top", $(this).find("a").offset().top - $(this).offset().top);
        }
        $(this).find(">a").css("background-color", "#eaeaea");
        return false;
    }, function () {
        $(this).siblings().find('>a').css("background-color", "");
        $(this).find(">a").css("background-color", "");
        return false;
    });
}

function ShowConfirmation(title, text, yesFunctionName, noFunctionName) {
    ShowConfirmation(title, text, yesFunctionName, noFunctionName, true);
}

function ShowConfirmation(title, text, yesFunctionName, noFunctionName, closeOnConfirm,showCloseButton) {
    swal({
        title: resources_Confirm,
        text: text,
        type: "warning",
        //animation: "slide-from-top",
        showCancelButton: true,
        confirmButtonColor: '#4cd807',
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        cancelButtonColor: "#ff001e",
        closeOnConfirm: closeOnConfirm,
        showCloseButton: showCloseButton,
        closeOnCancel: true
    },
    function (isConfirm) {
    	hideShowIframIeIssue("false");
        if (isConfirm) {
            yesFunctionName();
        } else {
            if (noFunctionName != null) {
                noFunctionName();
            }
            else {
                swal.close();
            }
        }
    }
   );
    // mfd - issue m199 ->
    $(".sweet-alert").css("max-width","600px");
    var swalWidth = $(".sweet-alert").width();
    $(".sweet-alert").css("margin-left","-"+(swalWidth/2)+"px");
    // mfd - issue m199 <-
    
    setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
        }
        else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
    
    hideShowIframIeIssue("true");
}

function hideShowIframIeIssue(show){
	var ua = window.navigator.userAgent;
    var msie = ua.indexOf("MSIE ");

    if (msie > 0 || !!navigator.userAgent.match(/Trident.*rv\:11\./))  // If Internet Explorer, return version number
    {
    	if(window.parent.frames['DialogIframe'] && window.parent.frames['DialogIframe'].document.getElementById("DocumentMainPageRightPanel")){
    		if(show == "true"){
    			window.parent.frames['DialogIframe'].document.getElementById("DocumentMainPageRightPanel").style.display = "none";
    		}else{
    			window.parent.frames['DialogIframe'].document.getElementById("DocumentMainPageRightPanel").style.display = "block";
    		}
    	}
    }
}