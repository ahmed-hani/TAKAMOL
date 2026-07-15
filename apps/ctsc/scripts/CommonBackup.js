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


var notSupportedCharacters = '["#","%","\u0026","*",":","\u003c","\u003e","?","/","{","|","}"]';
var showPage = "ShowPage?Template=apps/ctsc/templates/";
var varsTitle = [
               { title: resources_TextFormat },
               { title: resources_FontSize },
               { title: resources_Color },
               { title: resources_Bold, hotkey: "B" },
               { title: resources_Italic, hotkey: "I" },
               { title: resources_Underline, hotkey: "U" },
               { title: resources_OrderedList, hotkey: "." },
               { title: resources_UnorderedList, hotkey: "," },
               { title: resources_Subscript, hotkey: "down arrow" },
               { title: resources_Superscript, hotkey: "up arrow" },
               { title: resources_Outdent, hotkey: "left arrow" },
               { title: resources_Indent, hotkey: "right arrow" },
               { title: resources_JustifyLeft },
               { title: resources_JustifyCenter },
               { title: resources_JustifyRight },
               { title: resources_StrikeThrough, hotkey: "K" },
               { title: resources_AddLink, hotkey: "L" },
               { title: resources_RemoveLink },
               { title: resources_CleanerStyle, hotkey: "Delete" },
               { title: resources_HorizontalRule, hotkey: "H" },
               { title: resources_Source }
];

$(document).ready(function () {

    var $dialogDiv = $("<div id='DialogDiv' style='display: none; z-index: 99999;'><iframe id='DialogIframe' name='DialogIframe' style='width: 100%; height: 100%; border: 0px;'></iframe></div>");

    $(".bodyContainer").append($dialogDiv);

    Translate();

    $(document).mouseup(function (e) {
        var flag = false;
        GetHomeParentWindow(window).$("#ToolBarDiv1 ul li.has-children > a").each(function () {
            if ($(this).is(e.target) || $(this).has(e.target).length != 0) {
                flag = true;
            }
        });
        if (!flag) {
            GetHomeParentWindow(window).$("#ToolBarDiv1 ul li.has-children > a").each(function () {
                $(this).next('ul').stop(true, false, true).slideUp(300);
                $(this).find('>a').css("background-color", "");
            });
        }
        flag = false;
        $("#tb_Actions ul li.has-children > a").each(function () {
            if ($(this).is(e.target) || $(this).has(e.target).length != 0) {
                flag = true;
            }
        });
        if (!flag) {
            $("#tb_Actions ul li.has-children > a").each(function () {
                $(this).next('ul').stop(true, false, true).slideUp(300);
                $(this).find('>a').css("background-color", "");
            });
        }

        //flag = false;
        //$("#inbox-toolbar ul li.has-children > a").each(function () {
        //    if ($(this).is(e.target) || $(this).has(e.target).length != 0) {
        //        flag = true;
        //    }
        //});
        //if (!flag) {
        //    $("#inbox-toolbar ul li.has-children > a").each(function () {
        //        $(this).next('ul').stop(true, false, true).slideUp(300);
        //    });
        //}
    });


});

function CallWebMethod(url, data, onSuccess, onError, async) {
    $.ajax({
        type: "POST",
        async: async,
        url: url,
/*mha*/    data: JSON.parse(data),
        dataType: "json",
        processData: true,
        success: onSuccess,
        error: onError
    });
}

//daf
function resizeIframe(obj) {
    obj.style.height = obj.contentWindow.document.body.scrollHeight + 'px';
    //$(obj).style.height = $(obj).contentWindow.document.body.scrollHeight + 'px';
}

function GetHomeParentWindow(currentWindow) {
    if (typeof (currentWindow) == "undefined") {
        currentWindow = window;
    }
    if (currentWindow.location.href.toLowerCase().indexOf("ctsc") > -1) {
        return currentWindow;
    }
    else {
        return GetHomeParentWindow(currentWindow.parent);
    }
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

Date.prototype.toMSJSON = function () {
    var date = '/Date(' + this.getTime() + ')/';
    return date;
};

//function IsEmail(email) {
//    var regex = /^([a-zA-Z0-9_.+-])+\@(([a-zA-Z0-9-])+\.)+([a-zA-Z0-9]{2,4})+$/;
//    return regex.test(email);
//}

function isValidEmailAddress(emailAddress) {
    var pattern = /^([a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+(\.[a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+)*|"((([ \t]*\r\n)?[ \t]+)?([\x01-\x08\x0b\x0c\x0e-\x1f\x7f\x21\x23-\x5b\x5d-\x7e\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|\\[\x01-\x09\x0b\x0c\x0d-\x7f\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]))*(([ \t]*\r\n)?[ \t]+)?")@(([a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.)+([a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.?$/i;
    return pattern.test(emailAddress);
};

function ShowConfirmation(title, text, yesFunctionName, noFunctionName) {
    ShowConfirmation(title, text, yesFunctionName, noFunctionName, true);
}

function ShowConfirmation(title, text, yesFunctionName, noFunctionName, closeOnConfirm) {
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

        closeOnCancel: true
    },
    function (isConfirm) {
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
    });
}

function messagePrompt(title, text, placeholder, confirmFunction, cancelFunction, inputType, required) {
    if (typeof (inputType) == "undefined" || inputType == '') {
        inputType = "text";
    }
    swal({
        title: title,
        text: text,
        type: "input",
        inputType: inputType,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false,
        inputPlaceholder: placeholder
    }, function (inputValue) {
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }
        else {
            if (typeof (required) == "undefined") {
                required = false;
            }
            if (inputValue.trim() !== "" || !required) {
                confirmFunction(inputValue);
                sweetAlert.close();
            }
        }
    });
}

function selectPrompt(title, text, confirmFunction, cancelFunction, inputType, required) {
 
    swal({
        title: title,
        html:true,
        text: "<select id='fileformat'><option value='Pdf'>Pdf</option>" +
        		"<option value='doc'>Doc</option>" +
        		"<option value='xls'>xls</option>" +
        		"</select>",
        inputType: "select",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }
        else {

                confirmFunction($('#fileformat').val());
                sweetAlert.close();

        }
    });
}

function ShowAlert(type, title, text) {
    swal({
        title: title,
        text: text,
        type: type,
        //animation: "slide-from-top",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        confirmButtonColor: '#559dff',
        customClass: "ButtonFullWidth"
    });
//    $(this).trigger("keydown", [9]);
    //daf
//    $("").focus();
}

function OpenWindow(iframeId, divId, url, width, height, title, resizable, draggable, closeEventHandler,curIframeId) {
	currentDialog = $("#" + divId).dialog({
        autoOpen: false,
        draggable: draggable,
        height: height,
        width: width,
        modal: true,
        resizable: resizable,
        title: title,
        close: function (event, ui) {
            $("#" + iframeId).prop('src', '');
            doCallBack(closeEventHandler,curIframeId,window.parent);
            $(this).dialog('destroy');
        }
    });
    if (url.indexOf("?") > -1) {
        url += "&time=" + new Date().getTime().toString();
    } else {
        url += "?time=" + new Date().getTime().toString();
    }
    $("#" + iframeId).prop('src', url);
    currentDialog.dialog("open");
}
function doCallBack(closeEventHandler,curIframeId,iframeStart){
	 if (typeof (closeEventHandler) === "function") {
     	if(typeof (curIframeId) === "string"){
     		var iframes = iframeStart.frames;
     		for(var i = 0; i < iframes.length; i++){
     			if(iframes[i].name==curIframeId){
     				try{
     					console.log(closeEventHandler)
     					iframes[i].window.doCB=closeEventHandler();
     				}catch(e){
     					console.log(e)
     				}
     				return;
     			}else{
     				if(iframes[i].frames.length>0){
     					doCallBack(closeEventHandler,curIframeId,iframes[i]);
     				}
     			}
     		}
     	}else{
             dialogCLosedHandler = closeEventHandler;
             closeEventHandler();
     	}
     }
}
function OpenWindowDiv(divId, width, height, title, resizable, draggable, closeEventHandler) {
    currentDialog = $("#" + divId).dialog({
        autoOpen: false,
        draggable: draggable,
        height: height,
        width: width,
        modal: true,
        resizable: resizable,
        title: title,
        close: function (event, ui) {
            if (typeof (closeEventHandler) != "undefined") {
                dialogCLosedHandler = closeEventHandler;
                closeEventHandler();
            }
            $(this).dialog('destroy');
        }
    });
    currentDialog.dialog("open");
}

var currentDialog = null;
function CloseDialog(result, data) {
    if (currentDialog != null && typeof (currentDialog) != "undefined") {
        try {
            setTimeout(function () {
                currentDialog.dialog('close');
                if (typeof (data) != "undefined") {
                    dialogCLosedHandler(result, data);
                }
            }, 100);
        } catch (ex) { }
    }
}

function ResizeDialog(newWidth, newHeight) {
    try {
        if (typeof (newWidth) != "undefined" && typeof (newHeight) != "undefined") {
            currentDialog.dialog("option", "width", newWidth);
            currentDialog.dialog("option", "height", newHeight);
        }
    }
    catch (e) {
    }
}

function GetQueryString(key, default_, url) {
    if (default_ == null) default_ = "";
    key = key.replace(/[\[]/, "\\\[").replace(/[\]]/, "\\\]");
    var regex = new RegExp("[\\?&]" + key + "=([^&#]*)");
    if (url == null || url == undefined)
    {
    	url = window.location.href;
    }
    var qs = regex.exec(url);
    if (qs == null)
        return default_;
    else
        return qs[1];

}

function CreateTab(title, id, url, hideController, iconUrl) {
	if(url!='null'){
		CreateTabInCustomPanel('div_TabsIframes', title, id, url, hideController, iconUrl);
	    if (typeof (window.screen.width) == 'number') {
	        if ((window.screen.width) < 767) {
	            CloseTreePanel();
	        }
	    }
	    ResizeRightPanelContent();
	}
    
}

function ResizeRightPanelContent() {
    var element = document.getElementById("home_RightPanel_Menu");
    if (typeof (element) != 'undefined' && element != null) {
        $("#div_TabsIframes").css("height", "calc(100% - (" + element.clientHeight + "px))");
    }
}

function CreateTabInCustomPanel(divName, title, id, url, hideController, iconUrl) {
    if ($('#ifr_' + id).length > 0) {
        $('#ifr_' + id).remove();
        $('#li_' + id).remove();
    }
    var tab = document.createElement("li");
    tab.id = "li_" + id;
    var href = document.createElement("a");
    href.innerHTML = title;
    href.href = "#";
    tab.appendChild(href);
    if (hideController != true) {
        if (iconUrl != null) {
            var img = document.createElement("img");
            img.src = iconUrl;
            if(iconUrl != "")
        	{
            	img.setAttribute('class','icon-closeTab');
        	}
            $(img).click(function () {
                var idImage = $(this).parent()[0].id.replace("li_", "ifr_");
                $("#" + idImage).remove();
                SetTheTabsDesignsOnClose($(this).parent());
            });
            tab.appendChild(img);
        }
    }

    var iframe = document.createElement("iframe");
    iframe.id = "ifr_" + id;
    iframe.name = "ifr_" + id;
    if (url.indexOf("?") > -1) {
        url += "&time=" + new Date().getTime().toString();
    } else {
        url += "?time=" + new Date().getTime().toString();
    }
    iframe.src = url;
    iframe.height = "100%";
    iframe.className = "rightPanelFrame";
    $(".rightPanelFrame").css("display", "none");
    $(iframe).css("display", "block");
    $("#" + divName).append(iframe);

    $(".tab-container").css("display", "block");
    $(tab).click(function () {
        $(".rightPanelFrame").css("display", "none");
        $("#ifr_" + this.id.split("_")[1]).css("display", "block");
        $(tab).siblings().removeClass("active");
        $(tab).addClass("active");
    });

    $(".tab-container ul").append(tab);
    $(tab).siblings().removeClass("active");
    $(tab).addClass("active");
    if (id == "BAMTab") {
        $('#ifr_' + id).load(function () {
            var url = document.getElementById("RootUrlHidden").value + "Style/BamOverwrite.css";
            $('#ifr_' + id).contents().find("head").append($("<link/>", { rel: "stylesheet", href: url, type: "text/css" }));
        });
    }
}

function SetTheTabsDesignsOnClose(tab) {
    var nextTab = $(tab).next().length > 0 ? $(tab).next() : ($(tab).prev().length > 0 ? $(tab).prev() : null);
    $(tab).remove();
    ResizeRightPanelContent();
    $(nextTab).click();
}

function CloseTab(img) {
    var id = $(img).parent()[0].id.replace("li_", "ifr_");
    $("#" + id).remove();
    $(img).parent().remove();
}

function GetActivePage() {
    var homePage = GetDesignParent("Home.html");
    var activeTab = homePage.$(".active")[0];
    if (activeTab != undefined) {
        var activeTabId = activeTab.id;
        var activeIFrameId = activeTabId.replace("li_", "ifr_");
        var activeIFrame = homePage.$("#" + activeIFrameId)[0];
        return activeIFrame.contentWindow;
    } else {
        return null;
    }
}

function GetDesignParent(destinationFrame) {
    if (window.top.location.pathname.indexOf(destinationFrame) != -1)
        return window.top;
    else
        return LoopFrames(window.top, destinationFrame);
}

function SetReadOnly() {
    $(".dropdown").remove();
    $(".input").prop("readonly", true);
    $(".input").off();
    $('.IconsInForms').hide();
}

function MenuAction(text, menuLI, menuFunction, type) {
    if (menuFunction != '') {
        if (type == 'URL') {
            $(menuLI)[0].setAttribute("onclick", "CreateTab('" + text + "', 'GenericTab" + $(menuLI)[0].id + "','" + menuFunction + "', false, 'apps/ctsc/images/Resources/CloseTab.svg');");
            //$('#' + menuId).on('click', function () {
            //    CreateTab(text, 'GenericTab' + menuId, menuFunction, false, "apps/ctsc/images/Resources/CloseGrey.png");
            //});

        }
        else if (type == 'Javascript') {
            //$('#' + menuId).on('click', function () {
            //    eval(menuFunction);
            //});
            $(menuLI)[0].setAttribute("onclick", menuFunction);
        }
    }
}


//function CreateMenu(data, imageRootFolder, UL, ContainerDiv) { //modern
//    var mainContainerDiv = "ToolBarDiv1";
//    if (typeof (ContainerDiv) != "undefined") {
//        mainContainerDiv = ContainerDiv;
//    }
//    for (var i = 0; i < data.length; i++) {
//        if (data[i].ParentId == 0) {
//            var mainLi = document.createElement("li");
//            //mainLi.setAttribute("class", "site-toolbar");
//            mainLi.setAttribute("id", data[i].Id);

//            mainLi.setAttribute("currentId", data[i].Id);
//            var mainAnchor = document.createElement('a');
//            mainAnchor.href = "#";
//            mainAnchor.setAttribute("id", "Anchor_" + data[i].Id);
//            MenuAction(data[i].Text, $(mainLi), data[i].Function, data[i].FunctionType);
//            if (data[i].Image != '') {
//                imag = document.createElement("img");
//                imag.id = 'imgli_' + data[i].Id;
//                imag.setAttribute('src', imageRootFolder + data[i].Image);
//                imag.setAttribute('class', 'icon');
//                $(mainAnchor).append(imag);
//            }
//            $(mainAnchor).append("<span>" + data[i].Text + "</span>");
//            $(mainLi).append($(mainAnchor));
//            $(UL).append($(mainLi));
//            CreateSubMenu($(mainLi), mainContainerDiv, data);
//        }
//    }

//    $('#' + mainContainerDiv + ' ul > li.has-children > a').click(function () {
//        $(this).parent().parent().hide();
//        var liId = $(this).parent().attr("currentId");
//        $("#backArrow").attr("backULId", $(this).parent().parent().attr("parentId"));
//        $("ul[parentId='" + liId + "']").show("slide", { direction: 'right' });
//        return false;
//    });

//}

function CreateMenu(data, imageRootFolder, UL, ContainerDiv) { //classic
    for (var i = 0; i < data.length; i++) {
        if (data[i].ParentId == 0) {
            var mainLi = document.createElement("li");
            //mainLi.setAttribute("class", "site-toolbar");
            mainLi.setAttribute("id", data[i].Id);
            var mainAnchor = document.createElement('a');
            mainAnchor.href = "#";
            mainAnchor.setAttribute("id", "Anchor_" + data[i].Id);
            MenuAction(data[i].Text, $(mainLi), data[i].Function, data[i].FunctionType);
            if (data[i].Image != '' && data[i].Image != null) {
                imag = document.createElement("i");
                imag.id = 'imgli_' + data[i].Id;
                if(data[i].Image.indexOf(".") != -1)//MHA
            	{
                	imag.setAttribute("style","background-image:url('"+ imageRootFolder + data[i].Image +"')");
                	imag.setAttribute("class","icon");
            	}
                $(mainAnchor).append(imag);
            }
            $(mainAnchor).append("<span>" + data[i].Text + "</span>");
            $(mainLi).append($(mainAnchor));
            $(UL).append($(mainLi));
            CreateSubMenu($(mainLi), data);
        }
    }
    var mainContainerDiv = "ToolBarDiv1";
    if (typeof (ContainerDiv) != "undefined") {
        mainContainerDiv = ContainerDiv;
    }
    $('#' + mainContainerDiv + ' ul > li.has-children > a').click(function () {
        $(this).parent().siblings().find('ul').slideUp(300);
        $(this).next('ul').stop(true, false, true).slideToggle(300);
        return false;
    });
    $('#' + mainContainerDiv + ' > ul > li ul > li').hover(function () {
        $(this).siblings().find('ul').hide();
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

//function PreviousUL(parentUlId, divId) {
//    $('#' + divId + ' ul').hide();
//    $("ul[parentId='" + parentUlId + "']").show("slide", { direction: 'left' });
//}

function CreateSubMenu(parentLI, data) { // Classic
    var parentMenu, subMenu, menuItem, title;
    for (var j = 0; j < data.length; j++) {
        if (data[j].ParentId == $(parentLI).attr("id")) {
            if ($(parentLI).find("#childUl_" + data[j].ParentId).length == 0) {
                subMenu = document.createElement("ul");
                subMenu.id = "childUl_" + data[j].ParentId;
                //$(subMenu).attr("class", "");
                $(parentLI).append(subMenu);
                $(parentLI).find("a").append("<i class='hasChildrenIcon'></i>");
                $(parentLI).addClass("has-children");
                //$(parentLI)[0].setAttribute("onclick", "OpenMenuChild('" + "childUl_" + data[j].ParentId + "');");
            }
            if ($(parentLI).find("#childUl_" + data[j].ParentId).find("#" + data[j].Id).length == 0) {
                var mainLi = document.createElement("li");
                mainLi.setAttribute("id", data[j].Id);
                //smainLi.setAttribute("class", "site-toolbar-menu-item");
                var mainAnchor = document.createElement('a');
                mainAnchor.href = "#";
                mainAnchor.setAttribute("id", "Anchor_" + data[j].Id);
                $(mainAnchor).text(data[j].Text);
                MenuAction(data[j].Text, $(mainLi), data[j].Function, data[j].FunctionType);
                $(mainLi).append($(mainAnchor));
                //$(mainLi).append("<img class='user-icon' id='UserArrow' onclick='OpenUserMenu();return false;' alt='View Settings' src='apps/ctsc/images/Resources/arrow.png'>");
                $(parentLI).find("#childUl_" + data[j].ParentId).append($(mainLi));

                //parentLI = $(mainLi);
                CreateSubMenu($(mainLi), data);
            }
        }
    }
}

//function CreateSubMenu(parentLI, mainContainerDiv, data) {// Modern
//    var parentMenu, subMenu, menuItem, title;
//    for (var j = 0; j < data.length; j++) {
//        if (data[j].ParentId == $(parentLI).attr("id")) {
//            if ($("#" + mainContainerDiv).find("#childUl_" + data[j].ParentId).length == 0) {
//                subMenu = document.createElement("ul");
//                subMenu.id = "childUl_" + data[j].ParentId;
//                subMenu.setAttribute("class", "site-toolbar");

//                subMenu.setAttribute("parentId", data[j].ParentId);
//                $(subMenu).css("display", "none");

//                var backArrow = document.createElement("li");
//                backArrow.setAttribute("id", 'li_backArrow');
//                var backArrowAnchor = document.createElement('a');
//                backArrowAnchor.href = "#";
//                backArrowAnchor.setAttribute("id", "backArrow");
//                $(backArrowAnchor).append("<img src=\"apps/ctsc/images/Resources/CircleArrowBack.png\" class='icon' style='padding:0; width: 28px;' />");
//                $(backArrow).attr("onclick", "PreviousUL('" + $(parentLI).parent().attr("parentId") + "','" + mainContainerDiv + "')");
//                $(backArrow).append(backArrowAnchor);

//                $(subMenu).append(backArrow);
//                $("#" + mainContainerDiv).append(subMenu);

//                $(parentLI).addClass("has-children");
//                //$(parentLI)[0].setAttribute("onclick", "OpenMenuChild('" + "childUl_" + data[j].ParentId + "');");
//            }
//            if ($("#" + mainContainerDiv).find("#childUl_" + data[j].ParentId).find("#" + data[j].Id).length == 0) {
//                var mainLi = document.createElement("li");
//                mainLi.setAttribute("id", data[j].Id);
//                mainLi.setAttribute("currentId", data[j].Id);
//                //smainLi.setAttribute("class", "site-toolbar-menu-item");
//                var mainAnchor = document.createElement('a');
//                mainAnchor.href = "#";
//                mainAnchor.setAttribute("id", "Anchor_" + data[j].Id);
//                $(mainAnchor).text(data[j].Text);
//                MenuAction(data[j].Text, $(mainLi), data[j].Function, data[j].FunctionType);
//                $(mainLi).append($(mainAnchor));
//                //$(mainLi).append("<img class='user-icon' id='UserArrow' onclick='OpenUserMenu();return false;' alt='View Settings' src='apps/ctsc/images/Resources/arrow.png'>");
//                $("#" + mainContainerDiv).find("#childUl_" + data[j].ParentId).append($(mainLi));

//                //parentLI = $(mainLi);
//                CreateSubMenu($(mainLi), mainContainerDiv, data);
//            }
//        }
//    }
//}



//function OpenMenuChild(IdUl) {
//    //$("#" + IdUl).slideDown("slow");
//    $("#" + IdUl).parent().siblings().find('ul').slideUp(300);
//    $("#" + IdUl).stop(true, false, true).slideToggle(300);
//    return false;
//}

function CreateMoreButton() {
    var menuItem, subMenu, title, imag;
    menuItem = document.createElement("li");
    menuItem.id = "MoreDropdown";
    menuItem.className = "SeparatorBorder";
    imag = document.createElement("img");
    imag.id = "MoreImage";
    imag.className = "icon";
    imag.setAttribute('src', "apps/ctsc/images/Resources/MoreIcon.png");
    $(menuItem).append(imag);
    title = document.createElement("a");
    title.innerHTML = resources_More;
    $(menuItem).append(title);
    ulSubMenu = document.createElement('ul');
    ulSubMenu.id = "MoreOptionsList";
    ulSubMenu.className = "MoreOptionsList dropdown";
    $(menuItem).append(ulSubMenu);
    $("#site-toolbarId").append(menuItem);
    //RefreshMainToolbar();
}

function CreateToolbarMoreButton() {
    var menuItem, subMenu, title, imag;
    menuItem = document.createElement("li");
    menuItem.id = "SubMoreDropdown";
    menuItem.className = "SeparatorBorder";
    imag = document.createElement("img");
    imag.id = "MoreImage";
    imag.className = "icon";
    imag.setAttribute('src', "apps/ctsc/images/Resources/SubMoreIcon.png");
    $(menuItem).append(imag);
    title = document.createElement("a");
    title.innerHTML = resources_More;
    $(menuItem).append(title);
    ulSubMenu = document.createElement('ul');
    ulSubMenu.id = "SubMoreOptionsList";
    ulSubMenu.className = "MoreOptionsList dropdown";
    $(menuItem).append(ulSubMenu);
    $("#site-toolbarId").append(menuItem);
    RefreshSubToolbar();
}

function BuildMenu(token, viewName, categoryId, statusId, imagesRootFolder, containerDivId, callBackAfterBuild) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + token + '&viewName=' + viewName + '&categoryId=' + categoryId + '&statusId=' + statusId,
        async: false
    }).then(function (data) {
        //CreateMenu(data, imagesRootFolder, MenuId);
        //if (MenuId == 'subdropdown') {
        //    CreateToolbarMoreButton();
        //}

 /*       var rootUl = document.createElement("ul");
        rootUl.id = "site-toolbarId";
        rootUl.setAttribute("class", "site-toolbar");
        //rootUl.setAttribute("parentId", "0");
        $("#" + containerDivId).prepend($(rootUl));
        CreateMenu(data, imagesRootFolder, $(rootUl), containerDivId);

        if (typeof (callBackAfterBuild) != 'undefined') {
            callBackAfterBuild();
        }
        //$("#2101")
        $('#tb_Actions > ul > li ul > li.has-children').hover(function () {
            if (($(this).closest('form')[0].clientWidth - ($(this).parent("ul")[0].clientWidth + $(this).parent().offset().left)) > $(this).children('ul')[0].clientWidth) {
                $(this).find('ul').css("right", "auto");
                $(this).find('ul').css("left", "calc(100% + 4px)");
            }
            else {
                $(this).find('ul').css("left", "auto");
                $(this).find('ul').css("right", "calc(100% + 4px)");
            }
        });
        //CreateMoreButton();
        //if (MenuId == 'dropdown' && $(".dropdown li").length == 0) {
        //    $(".inbox_Menu").css("height", "42px");
        //}
    });*/
    
    	   var rootUl = document.createElement("ul");
           rootUl.id = "site-toolbarId";
           rootUl.setAttribute("class", "site-toolbar");
           //rootUl.setAttribute("parentId", "0");
           $("#" + containerDivId).prepend($(rootUl));
           CreateMenu(data, imagesRootFolder, $(rootUl), containerDivId);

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

           //CreateMoreButton();
           //if (MenuId == 'dropdown' && $(".dropdown li").length == 0) {
           //    $(".inbox_Menu").css("height", "42px");
           //}
       }).fail(function (xhre) {
           alert(1);
       });
    
    
    
}

//function CloseWindow() {
//    $('.window').bPopup().close();
//}

function ShowMask() {
    $('#myOverlay').fadeIn('fast');
    SpinMask(false);
}

function HideMask() {
    $('#myOverlay').hide().fadeOut('fast');
    SpinMask(true);
}

function Alert(message) {
    setTimeout(function () {
        window.parent.parent.ShowAlert("info", resources_Alert, message);
    }, 300);
}

function CreateTd(tr, value) {
    var td = document.createElement("td");
    td.className = "body trimText";
    td.innerHTML = value;
    td.title = value;
    tr.appendChild(td);
}

function CreateHiddenTd(tr, value) {
    var td = document.createElement("td");
    td.className = "body Hidden";
    td.title = value;
    td.innerHTML = value;
    tr.appendChild(td);
}

//-- ajdust menu width
function adjustMenu($els, width) {
    $els.each(function () {
        var w = $(this).width();
        if (w > width) {
            width = w;
        }
    });
    $els.each(function () {
        var $el = $(this);
        var padding = parseFloat($el.css('padding-left'), 100) + parseFloat($el.css('padding-right'), 100);
        $el.width(width - padding);
    });
}

function RefreshMainToolbar() {
    var moreChildNodes = document.getElementById("MoreOptionsList").childNodes;
    var moreButton = $("#MoreDropdown").detach();
    var i = 0;
    while (moreChildNodes.length > i) {
        $("#site-toolbarId").append(moreChildNodes[i]);
        i++;
    }
    $("#site-toolbarId").append(moreButton);
    ResizeMainToolbarButtons();
}

function ResizeMainToolbarButtons() {
    var toolbarHeight = document.getElementById("site-toolbarId").clientHeight;
    $("#MoreDropdown").css("display", "block");
    var menuChildNodes = document.getElementById("site-toolbarId").childNodes;
    while (toolbarHeight > 40) {
        if (menuChildNodes.length > 1) {
            $("#MoreOptionsList").prepend(menuChildNodes[menuChildNodes.length - 2]);
            menuChildNodes = document.getElementById("site-toolbarId").childNodes;
            toolbarHeight = document.getElementById("site-toolbarId").clientHeight;
        }
    }
    if (document.getElementById("MoreOptionsList").childNodes.length > 0) {
        $("#MoreDropdown").css("display", "block");

        $("#MoreDropdown").hover(function () {
            $("#MoreOptionsList").show();
        }, function () {
            $("#MoreOptionsList").hide();
        });
    }
    else { $("#MoreDropdown").css("display", "none"); }
}

function RefreshSubToolbar() {
    var moreChildNodes = document.getElementById("SubMoreOptionsList").childNodes;
    var moreButton = $("#SubMoreDropdown").detach();
    var i = 0;
    while (moreChildNodes.length > i) {
        $(".subdropdown").append(moreChildNodes[i]);
        i++;
    }
    $(".subdropdown").append(moreButton);
    ResizeSubToolbarButtons();
}

function ResizeSubToolbarButtons() {
    var toolbarHeight = document.getElementById("subdropdown").clientHeight;
    var toolbarHeight = document.getElementById("subdropdown").clientHeight;
    $("#SubMoreDropdown").css("display", "block");
    var menuChildNodes = document.getElementById("subdropdown").childNodes;
    while (toolbarHeight > 42) {
        if (menuChildNodes.length > 1) {
            $("#SubMoreOptionsList").prepend(menuChildNodes[menuChildNodes.length - 2]);
            menuChildNodes = document.getElementById("subdropdown").childNodes;
            toolbarHeight = document.getElementById("subdropdown").clientHeight;
        }
    }
    if (document.getElementById("SubMoreOptionsList").childNodes.length > 0) $("#SubMoreDropdown").css("display", "block")
    else $("#SubMoreDropdown").css("display", "none");
}

function CloseTreePanel() {
    $(".home_LeftPanel").hide();
    $(".home_RightPanel").show();
    $(".home_RightPanel").css("width", "calc(100% - 8px)");
    $(".MainPanelsToggle").css("float", "left");
    $(".MainPanelsToggle").css("border-right", "2px solid #030640");
    $(".MainPanelsToggle").css("border-left", "none");
    $(".MainPanelsToggle").find("img").attr("src", "apps/ctsc/images/Resources/OpenPanel.png");
    $(".MainPanelsToggle").find("img").attr("onclick", "ShowTreePanel();");
    $(".MainPanelsToggle").find("img").css("left", "2px");
    $(".MainPanelsToggle").find("img").css("right", "auto");
    ResizeRightPanelContent();
}

function ShowTreePanel() {
    $(".home_RightPanel").hide();
    $(".home_LeftPanel").show();
    $(".home_LeftPanel").css("width", "calc(100% - 8px)");
    $(".MainPanelsToggle").css("float", "right");
    $(".MainPanelsToggle").css("border-left", "2px solid #030640");
    $(".MainPanelsToggle").css("border-right", "none");
    $(".MainPanelsToggle").find("img").attr("src", "apps/ctsc/images/Resources/ClosePanel.png");
    $(".MainPanelsToggle").find("img").attr("onclick", "CloseTreePanel();");
    $(".MainPanelsToggle").find("img").css("right", "12px");
    $(".MainPanelsToggle").find("img").css("left", "auto");
    ResizeRightPanelContent();
}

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
    if (calendarLanguage == "en") {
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
    if(bothCal=="true"){
    	var islamicPickers=$("*[id*=Islamic]");
    	islamicPickers.each(function(){
    		$(this).addClass("calendarPicker");
    	});
    	bothCal="done";
    	InitializeDatePicker("islamic", calendarLanguage, disableOldDate);
    	
    }else if(bothCal=="false"){
    	var islamicPickers=$("*[id*=Islamic]");
    	islamicPickers.each(function(){
    		$(this).parent().hide();
    	});
    }
    $(".calendarPicker").on("change",function() {
    	 var elt=$(this);
    	  var curid=elt.attr("id");
    	  if(curid.contains("Islamic")){
    		  var newElt=$("#"+curid.replace("Islamic","")+"");
    		  var from = elt.val().split("/");
    		  var date = new Date();
    		  date.setDate(from[0]);date.setMonth(from[1], from[0]);date.setFullYear(from[2], from[1], from[0]);
    		  var res = hijriGregorianConvert( date.getDate(),date.getMonth(), date.getFullYear());
    		  newElt.val(res.day+"/"+res.month+"/"+res.year);
    	  }else{
    		  var newElt=$("#"+curid+"Islamic");
    		  var from = elt.val().split("/");
    		  var date = new Date();
    		  date.setDate(from[0]);date.setMonth(from[1], from[0]);date.setFullYear(from[2], from[1], from[0]);
    		  var res = gregorianHijriConvert( date.getDate(),date.getMonth(), date.getFullYear());
    		  newElt.val(res.day+"/"+res.month+"/"+res.year);
    	  }
    	});

}
function gregorianHijriConvert(day, month, year) {
		var d = parseInt(day);
		var m = parseInt(month);
		var y = parseInt(year);
		var delta = 0;

		var result = {};

		if ((y > 1582) || ((y == 1582) && (m > 10))
				|| ((y == 1582) && (m == 10) && (d > 14))) {
			// added delta=1 on jd to comply isna rulling 2007
			jd = intPart((1461 * (y + 4800 +  intPart((m - 14) / 12))) / 4)
					+  intPart((367 * (m - 2 - 12 * (intPart((m - 14) / 12)))) / 12)
					-  intPart((3 * ( intPart((y + 4900 + intPart((m - 14) / 12)) / 100))) / 4)
					+ d
					- 32075
					+ delta;
		} else {
			// added +1 on jd to comply isna rulling
			jd = 367
					* y
					- intPart((7 * (y + 5001 +  intPart((m - 9) / 7))) / 4)
					+  intPart((275 * m) / 9) + d + 1729777 + delta;
		}

		result.jd = jd;

		// added -1 on jd1 to comply isna rulling
		jd1 = jd - delta;

		// result.weekDay = weekDay(jd1%7);
		l = jd - 1948440 + 10632;
		n =  intPart((l - 1) / 10631);
		l = l - 10631 * n + 354;
		j = ( intPart((10985 - l) / 5316))
				* ( intPart((50 * l) / 17719)) + ( intPart(l / 5670))
				* ( intPart((43 * l) / 15238));
		l = l - ( intPart((30 - j) / 15))
				* ( intPart((17719 * j) / 50)) - ( intPart(j / 16))
				* ( intPart((15238 * j) / 43)) + 29;
		m =  intPart((24 * l) / 709);
		d = l -  intPart((709 * m) / 24);
		y = 30 * n + j - 30;

		result.month = parseInt(m) < 10 ? "0" + m : m;
		result.day = parseInt(d) < 10 ? "0" + d : d;
		result.year = y;
		
		return result;
}

function hijriGregorianConvert(day, month, year) {
		var d = parseInt(day);
		var m = parseInt(month);
		var y = parseInt(year);

		var result = {};
		var delta = 0;
		// added - delta=1 on jd to comply isna rulling
		jd =  intPart((11 * y + 3) / 30) + 354 * y + 30 * m
				-  intPart((m - 1) / 2) + d + 1948440 - 385 - delta;

		result.jd = jd;

		if (jd > 2299160) {
			l = jd + 68569;
			n =  intPart((4 * l) / 146097);
			l = l -  intPart((146097 * n + 3) / 4);
			i =  intPart((4000 * (l + 1)) / 1461001);
			l = l -  intPart((1461 * i) / 4) + 31;
			j =  intPart((80 * l) / 2447);
			d = l - intPart((2447 * j) / 80);
			l =  intPart(j / 11);
			m = j + 2 - 12 * l;
			y = 100 * (n - 49) + i + l;
		} else {
			j = jd + 1402;
			k =  intPart((j - 1) / 1461);
			l = j - 1461 * k;
			n =  intPart((l - 1) / 365) -  intPart(l / 1461);
			i = l - 365 * n + 30;
			j =  intPart((80 * i) / 2447);
			d = i -  intPart((2447 * j) / 80);
			i =  intPart(j / 11);
			m = j + 2 - 12 * i;
			y = 4 * k + n + i - 4716;
		}

		result.day = d;
		result.month = m;
		result.year = y;
		return result;

}
function intPart(floatNum) {
	if (floatNum < -0.0000001) {
		return Math.ceil(floatNum - 0.0000001);
	}

	return Math.floor(floatNum + 0.0000001);
}
function DatePickerMinDate(calendarType, calendarLanguage, controlId, MinDate) {

    var calendar = $.calendars.instance();
    var cal = $.calendars.instance(calendarType, calendarLanguage);
    if (calendarLanguage == "en") {
        calendarLanguage = '';
        cal = $.calendars.instance(calendarType);
    }
    //MinDate should be in dd/MM/yyyy format
    $("#" + controlId).calendarsPicker("destroy");
    $("#" + controlId).calendarsPicker({ calendar: cal, minDate: MinDate, dateFormat: 'dd/mm/yyyy' });
}

function DatePickerMaxDate(calendarType, calendarLanguage, controlId, MaxDate) {

    var calendar = $.calendars.instance();
    var cal = $.calendars.instance(calendarType, calendarLanguage);
    if (calendarLanguage == "en") {
        calendarLanguage = '';
        cal = $.calendars.instance(calendarType);
    }
    //MinDate should be in dd/MM/yyyy format
    $("#" + controlId).calendarsPicker("destroy");
    $("#" + controlId).calendarsPicker({ calendar: cal, maxDate: MaxDate, dateFormat: 'dd/mm/yyyy' });
}
function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function convertDates(fromCalendarType, toCalendareType, year, month, day) {
    var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
    var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
    return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
}

function isDate(txtDate) {
    var currVal = txtDate;
    if (currVal == '')
        return false;

    //Declare Regex  //dd/MM/yyyy
    var rxDatePattern = /^(\d{1,2})(\/|-)(\d{1,2})(\/|-)(\d{4})$/;
    var dtArray = currVal.match(rxDatePattern); // is format OK?

    if (dtArray == null)
        return false;

    //Checks for mm/dd/yyyy format.
    dtMonth = dtArray[1];
    dtDay = dtArray[3];
    dtYear = dtArray[5];

    if (dtMonth < 1 || dtMonth > 12)
        return false;
    else if (dtDay < 1 || dtDay > 31)
        return false;
    else if ((dtMonth == 4 || dtMonth == 6 || dtMonth == 9 || dtMonth == 11) && dtDay == 31)
        return false;
    else if (dtMonth == 2) {
        var isleap = (dtYear % 4 == 0 && (dtYear % 100 != 0 || dtYear % 400 == 0));
        if (dtDay > 29 || (dtDay == 29 && !isleap))
            return false;
    }
    return true;
}

function ValidateStringCharacters(str) {
    var retVal = true;
    var notSupportedCharactersObj = JSON.parse(notSupportedCharacters);//notSupportedCharacters;
    $.each(notSupportedCharactersObj, function (index, value) {
        if (str.indexOf(value) > -1) {
            retVal = false;
        }
    });
    //if (!retVal) {
    //    Alert(resources_InvalidCharacters);
    //}
    return retVal;
}

function ScomboboxRelativeToParent(ComboItem) {
    $(".scombobox").scombobox('close');
    var scomboboxWidth = ComboItem[0].clientWidth;
    var scomboboxOffset = $(ComboItem).offset();
    $(ComboItem).find("div.scombobox-list").css("width", scomboboxWidth);

    if (($(ComboItem).closest('form')[0].clientHeight - ($(ComboItem).offset().top + $(ComboItem)[0].clientHeight)) > $(ComboItem).children("div.scombobox-list").height()) {
        $(ComboItem).find("div.scombobox-list").css("top", scomboboxOffset.top + 27);
        $(ComboItem).find("div.scombobox-list").css("bottom", "auto");
    }
    else { 
        $(ComboItem).find("div.scombobox-list").css("bottom", $(ComboItem).closest('form')[0].clientHeight - $(ComboItem).offset().top);
        $(ComboItem).find("div.scombobox-list").css("top", "auto");
    }
}

//function FilingPlanRelativeToParent() {
//    var columnWidth = $("#fillingPlanVariables")[0].clientWidth;
//    var inputWidth = Math.floor((columnWidth - 37) / 4); // Added an extra one pixel, since it wasnt working on smaller browsers
//    $("#fillingPlanVariables").find("input").css("width", inputWidth - 7);
//}

$('.ContentWithoutToolbar').on('scroll', function (e) {
    $('.autocomplete-suggestions').hide();
    $(".scombobox").scombobox('close');
});

function ReBuildGridInActiveTab() {
    if ($(".active").length > 0) {
        var id = $(".active").attr("id").replace("li_", "ifr_");
        if ($("#" + id + "").length > 0) {
            if (typeof ($("#" + id + "")[0].contentWindow.RebuildGrid) != "undefined") {
                $("#" + id + "")[0].contentWindow.RebuildGrid();
            }
        }
    }
}

function Refresh() {
	window.location = window.location;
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

function LinkMails(currentId, docLinkId, callBackFn) {

    var url = document.getElementById("ActionsUrlHidden").value + 'AddLinkedMail';
    var linkedDocIds = [];
    linkedDocIds.push(docLinkId);
    var postedData = JSON.stringify({
        token: $("#TokenHidden").val(),
        currentDocumentId: currentId,
        linkedDocumentIds: linkedDocIds
    });
    CallWebMethod(url, postedData, function (result) {
        HideMask();
        if (typeof (callBackFn) != "undefined") {
            callBackFn();
        }
    }, function (error) {
        Alert(resources_CallFailed);
    });
}

function GetViewerAllowedExtensions() {

    return ['.doc', '.docx', '.png', '.jpg', '.jpeg', '.gif', '.bmp', '.tif', '.tiff', '.pdf', '.ppt', '.pptx', '.xls', '.xlsx'];
}

String.prototype.replaceAll = function (search, replacement) {
    var target = this;
    return target.replace(new RegExp(search, 'g'), replacement);
};

Date.prototype.getWeek = function (start) {
    //Calcing the starting point
    start = start || 1;
    var today = new Date(this.setHours(0, 0, 0, 0));
    var day = today.getDay() - start;
    var date = today.getDate() - day;

    // Grabbing Start/End Dates
    var StartDate = new Date(today.setDate(date));
    var EndDate = new Date(today.setDate(date + 6));
    return [StartDate, EndDate];
}

function OpenCTSDocument(documentId, transferId, statusId, categoryId, categoryName, transferto, locked, transferToContact, purposeId, isRead, transferType) {
	
	var url = "ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();   
 //  var url = "Templates/DocumentMainPage.html?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
    var viewMode = GetQueryString("ViewMode");

    if(transferToContact == "false" && statusId == "Sent"){
    	viewMode = 'True';
    	url += "&ViewMode=" + viewMode;
    	window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.top).width(), $(window.top).height(), categoryName, false, false);
    }
    else{
    if ((transferToContact =="true" || statusId == "Created" || (GetQueryString("delegationGctId") == transferto && transferto !== '' && transferto != null) || transferto == "${se.ctsUserId}")) {
    	if (purposeId == 29 || transferType == "CC") {
            viewMode = 'True';
        }
        url += "&ViewMode=" + viewMode;
        window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.top).width(), $(window.top).height(), categoryName, false, false);
    } else {
        if ((locked == "true" && transferto != "${se.ctsUserId}" && transferto !== '') || viewMode == 'True' || purposeId == 29) {
        	window.parent.ShowConfirmation(resources_ViewMode, resources_OpenInViewModeConfirmation, function () {
                url += "&ViewMode=true";
                window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.top).width(), $(window.top).height(), categoryName, false, false);
            }, null, true);
        } else if (locked == "true" && (transferto == "${se.ctsUserId}"|| transferto === '' || transferto == null)) {
        	url += "&ViewMode=" + viewMode;
            window.top.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.top).width(), $(window.top).height(), categoryName, false, false);
        } else {
            window.top.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                window.top.LockUnlock(documentId,
                    transferId,
                    statusId,
                    categoryId,
                    categoryName,
                    transferto, true, false, window.name, purposeId, GetQueryString("delegationGctId"));
            },
                    function () {
                        window.top.LockUnlock(documentId,
                        transferId,
                        statusId,
                        categoryId,
                        categoryName,
                        transferto, true, true, window.name, purposeId, GetQueryString("delegationGctId"));
                    });
        }
    }
    }
    /*if (isRead != "true") {
        if ((transferto === '' || transferto == parseInt(document.getElementById('ContactGcIdHidden').value)) && statusId == "Inbox") {
            var methodName = document.getElementById("ActionsUrlHidden").value + "OpenTransfer";
            var data = JSON.stringify({
                token: $("#TokenHidden").val(),
                transferId: transferId
            });
            CallWebMethod(methodName, data, function (data) {
                ChangeStatusIcon(true);
            }, function (error) {
                window.parent.ShowAlert("error", resources_Error, resources_AnErrorOccured);
            });
        }
    }*/
}


function getControlParams(obj)
{
	var field = ESField.getFromObj(obj);     
	var controlParams = field.getControl(ControlGeneric).getControlValue();
	controlParams = controlParams.replaceAll(";",",\"");
	controlParams = controlParams.replaceAll("=","\":");
	controlParams = JSON.parse("{\""+controlParams+"}")
	return controlParams;
}