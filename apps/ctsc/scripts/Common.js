//bea - Issue m305 ->
$('.toggle-menu-mobile').click(function(){
	if($('#home_LeftPanel').is(":visible")){
		$('#home_LeftPanel').slideUp();
		CloseTreePanel();
	}else{
		$('#home_LeftPanel').slideDown();
		// mfd - issue m573 ->
        $("#site-toolbarId").addClass("opened");
        toggleMenu("#site-toolbarId");
        // mfd - issue m573 <-
	}
});
//bea - Issue m305 <-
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
var getRecords = "GetRecords?Template=apps/ctsc/templates/";
 var varsTitle = [
               { title: '${tr.TextFormat}' },
               { title: '${tr.FontSize}' },
               { title: '${tr.Color}' },
               { title: '${tr.Bold}', hotkey: "B" },
               { title: '${tr.Italic}', hotkey: "I" },
               { title: '${tr.Underline}', hotkey: "U" },
               { title: '${tr.OrderedList}', hotkey: "." },
               { title: '${tr.UnorderedList}', hotkey: "," },
               { title: '${tr.Subscript}', hotkey: "down arrow" },
               { title: '${tr.Superscript}', hotkey: "up arrow" },
               { title: '${tr.Outdent}', hotkey: "left arrow" },
               { title: '${tr.Indent}', hotkey: "right arrow" },
               { title: '${tr.JustifyLeft}' },
               { title: '${tr.JustifyCenter}' },
               { title: '${tr.JustifyRight}' },
               { title: '${tr.StrikeThrough}', hotkey: "K" },
               { title: '${tr.AddLink}', hotkey: "L" },
               { title: '${tr.RemoveLink}' },
               { title: '${tr.CleanerStyle}', hotkey: "Delete" },
               { title: '${tr.HorizontalRule}', hotkey: "H" },
               { title: '${tr.Source}' }
];
var ADAUTHENTICATEUSING = 'samaccountname';
var CTSProject = '35';
var ContributorRole = '134';

function SwitchMenuLocation(menuName, contentName) {
    //var toolbar = $("." + menuName).detach();
    //toolbar.insertAfter("." + contentName);
    //CenterBottomButtons(menuName);
}

function CenterBottomButtons(menuName) {
    var buttonWidths = 0;
    var toolbarWidth = $("." + menuName).width();
    $("." + menuName + " > ul > li").each(function () {
        buttonWidths += $(this).width() + parseInt($(this).css("marginRight"));
    });
    $("." + menuName).css("margin-left", (toolbarWidth - buttonWidths) / 2 + "px");
    $("." + menuName).css("margin-right", (toolbarWidth - buttonWidths) / 2 + "px");
    $("." + menuName).css("width", "calc(100% - " + (toolbarWidth - buttonWidths) + "px");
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

                flag = false;
                $("#tb_GridActions ul li.has-children > a").each(function () {
                    if ($(this).is(e.target) || $(this).has(e.target).length != 0) {
                        flag = true;
                    }
                });
                if (!flag) {
                    $("#tb_GridActions ul li.has-children > a").each(function () {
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
    try {
        if (currentWindow.location.href.toLowerCase().indexOf("ctsc") > -1) {
            return currentWindow;
        } else {
            return GetHomeParentWindow(currentWindow.parent);
        }
    } catch (e) { }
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

String.prototype.contains = function (it) { 
	return this.indexOf(it) != -1; 
};

Array.prototype.contains = function (obj) {
    var i = this.length;
    while (i--) {
        if (this[i] == obj) {
            return true;
        }
    }
    return false;
};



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
/**
 * @author: JMS
 * add showCloseButton parameter in order to show or hide close button onn confirmation
 */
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
    	hideShowIframIeIssue("false");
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

///**
// * 
// * @param title
// * @param text
// * @param confirmFunction
// * 
// * @returns
// */
//
///**
// * Hossam
// */
//function messagePrompt(title, text, confirmFunction) {
//    if (typeof (inputType) == "undefined" || inputType == '') {
//        inputType = "text";
//    }
//    swal({
//        title: title,
//        text: text,
//       type: "warning",
////        inputType: inputType,
//        confirmButtonText: resources_Ok,
////        cancelButtonText: resources_Cancel,
//        closeOnConfirm: true,
//        showCancelButton : false
//    }, function () {
//    	
//    	sweetAlert.close
//    	confirmFunction();
//
//    });
//  setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
//    if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
//        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//            $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
//            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
//        }
//        else {
//            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
//            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
//        }
//    } else {
//        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
//        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
//    }
//    
//    hideShowIframIeIssue("true");
//} 





/************************************************************/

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
    	hideShowIframIeIssue("false");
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
    hideShowIframIeIssue("true");
}

function selectPromptGeneric(title, text, confirmFunction, cancelFunction, comboId) {
	 
    swal({
        title: title,
        html:true,
        text: text,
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
                confirmFunction($('#' + comboId).val());
                sweetAlert.close();
        }
    });
}

function ShowAlert(type, title, text) {
    swal({
        title: title,
        text: text,
        type: type,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        confirmButtonColor: '#559dff',
        customClass: "ButtonFullWidth"
    },
    function(){
    	hideShowIframIeIssue("false");
    });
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
        } else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
        }
    } else {
        $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
        $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
    }
    hideShowIframIeIssue("true");	
}

function OpenWindow(iframeId, divId, url, width, height, title, resizable, draggable, closeEventHandler,curIframeId, classes, modal) {
	currentDialog = $("#" + divId).dialog({
      /*  dialogClass: classes,*/
        autoOpen: false,
        draggable: draggable,
        height: height,
        width: width,
        modal: true,
        title: title,
        resizable: resizable,
        minimizeLocation: "left",
        close: function (event, ui) {
          /*  $("#" + iframeId).prop('src', '');
            doCallBack(closeEventHandler,curIframeId,window.parent);
            $(this).dialog('destroy');*/ /*CTS J2EE*/
        	
    	hideShowIframIeIssue("false");	
	    setTimeout(function () {
                $("#" + iframeId).prop('src', '');
                if (typeof (closeEventHandler) != "undefined") {
                    dialogCLosedHandler = closeEventHandler;
                    closeEventHandler();
                }
            }, 100);
            currentDialog.dialog('close');
        }
    });
    if (url.indexOf("?") > -1) {
        url += "&time=" + new Date().getTime().toString();
    } else {
        url += "?time=" + new Date().getTime().toString();
    }
    $("#" + iframeId).prop('src', url);
    currentDialog.dialog("open");
    
    hideShowIframIeIssue("true");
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
        	hideShowIframIeIssue("false");
            if (typeof (closeEventHandler) != "undefined") {
                dialogCLosedHandler = closeEventHandler;
                closeEventHandler();
            }
            $(this).dialog('destroy');
        },
        open: function (event, ui) {
            if (classes == "visualTrackerClass") {
                //$(".visualTrackerClass .ui-dialog-titlebar-close").before("<i title=" + resources_ViewNotes + " onclick='VTNotes()' class='visualTrackerButton VTButtonOne icon-notes ' />");
                //var title = $(".visualTrackerClass .ui-dialog-title")[0].innerText;
                //$(".visualTrackerClass .ui-dialog-title").html("<span class='trackerTitle'>" + title.split("</>")[0] + "</span> <span class='trackerSubject'>" + title.split("</>")[1] + "<span>");
            }
        }
    });
    currentDialog.dialog("open");
    hideShowIframIeIssue("true");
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
		var openedTabsWidth=0;
		   $(".tab-container ul.chrometabs li").each(function () {
			  openedTabsWidth+=$(this).width();
	     });
	 	   if(openedTabsWidth>600){
	 		  if($("#li_OtherOptionsTab").length==0)
	 		  CreateTabInCustomPanel('div_TabsIframes','...', 'OtherOptionsTab', '', true, 'apps/ctsc/images/Resources/CloseGrey.png', '', false);
	 	       CreateTabInCustomPanel('div_TabsIframes', title, id, url, hideController,iconUrl,'HiddenTab', false);
//               $("#li_"+id).css("display","list-item");
               $("#li_"+id+"Link").click();
               if($(".OtherOptionsTabDropdown li").length==1)
            	   $("#li_OtherOptionsTab").css("display","none");
               else
            	   $("#li_OtherOptionsTab").css("display","block");
//               $("#li_"+id+"Link").css("display","none");
	 	   }else
			CreateTabInCustomPanel('div_TabsIframes', title, id, url, hideController, iconUrl, false);
		
	    if (typeof (window.screen.width) == 'number') {
	        //bea - issue m339
	    	//if ((window.screen.width) < 767) {
		    if ((window.screen.width) < 769) {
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
var dropdownOpened = false;

//bea - PI
//function CreateTabInCustomPanel(divName, title, id, url, hideController, iconUrl, hiddenClass) {
// mfd - PI
//function CreateTabInCustomPanel(divName, title, id, url, hideController, iconUrl, hiddenClass, autoClick=true) {
function CreateTabInCustomPanel(divName, title, id, url, hideController, iconUrl, hiddenClass, autoClick) {
	// debugger;
	// mfd - PI ->
	if(autoClick === undefined) {
		autoClick = true;
	}
	// mfd - PI <-
    if ($('#ifr_' + id).length > 0) {
        $('#ifr_' + id).remove();
        $('#li_' + id).remove();
    }
    var tab = document.createElement("li");
    tab.id = "li_" + id;
    if (hiddenClass != '' && hiddenClass != undefined) {
        $(tab).addClass("HiddenTab");
        var dropdownLi = document.createElement("li");
        dropdownLi.id = "li_" + id + "Link";
        var href = document.createElement("a");
        href.innerHTML = title;
        // mfd - issue m341 //href.href = "#";
        dropdownLi.appendChild(href);
        $(".tab-container ul.OtherOptionsTabDropdown").append(dropdownLi);
        if (id == "AttachementsTab") {
            $(tab).show();
            $(dropdownLi).hide();
        }
        $(dropdownLi).click(function () {
            $(".tab-container ul.OtherOptionsTabDropdown li").each(function () {
                $(this).show();
            });
            $(".tab-container ul.chrometabs li.HiddenTab").each(function () {
                $(this).hide();
            });
            $(this).hide();
            var chosenTab = $(this).attr("id").substring(0, $(this).attr("id").length - 4);
            $("#" + chosenTab).show();
            $("#" + chosenTab).click();
            if ($(".OtherOptionsTabDropdown").is(":visible")) {
                $(".OtherOptionsTabDropdown").toggle("blind");
                $("#invisibleBlockForclick").hide();
            }
        });
    }
    var href = document.createElement("a");
    href.innerHTML = title;
    // mfd - issue m341 //href.href = "#";
    tab.appendChild(href);

    if (hideController != true) {
        if (iconUrl != "" && iconUrl != null) {
            var img = document.createElement("img");
            img.src = iconUrl;
            if(iconUrl != "")
        	{
            	img.setAttribute('class','icon-closeTab');
        	}
            $(img).click(function () {
        
                var idImage = $(this).parent()[0].id.replace("li_", "ifr_");
                $("#" + idImage).remove();
                
                if($("#" + $(this).parent()[0].id+"Link").length){
                $("#" + $(this).parent()[0].id+"Link").remove();
                if($(".OtherOptionsTabDropdown li").length!=0){
                $(".OtherOptionsTabDropdown li:first-child").click();
                if($(".OtherOptionsTabDropdown li").length==1)
             	   $("#li_OtherOptionsTab").css("display","none");
                }
                }else{
                	if($(".OtherOptionsTabDropdown li").length!=0){
                	var id =$(".OtherOptionsTabDropdown li:first-child").attr("id").replace("Link", "");
                	$("#"+id).removeClass("HiddenTab");
                	$(".OtherOptionsTabDropdown li:first-child").remove();
                	$(".OtherOptionsTabDropdown li:first-child").click();
                	if($(".OtherOptionsTabDropdown li").length==1)
                       $("#li_OtherOptionsTab").css("display","none");
                }
                }
                SetTheTabsDesignsOnClose($(this).parent());
            });
            tab.appendChild(img);
        }
    }
    if (id != 'OtherOptionsTab') {
        //tab Buttons
        var tabButton = document.createElement("i");
        tabButton.id = "li_" + id + "Button";
        tabButton.title = title;
        tabButton.className = "icon-" + id;
        if (hiddenClass != '' && hiddenClass != undefined) {
            $(tabButton).addClass("HiddenLinks");
        }      
        $("#tabButtonContainer").append(tabButton);

        //Related iframe
        var iframe = document.createElement("iframe");
        iframe.id = "ifr_" + id;
        iframe.name = "ifr_" + id;
        if (url.indexOf("?") > -1) {
            url += "&time=" + new Date().getTime().toString();
        } else {
            url += "?time=" + new Date().getTime().toString();
        }
        if (url != '') {
        	//bea - PI >
            //iframe.src = url;
            iframe.setAttribute('data-src', url);
			//bea - PI <
            iframe.height = "100%";
            iframe.className = "rightPanelFrame";
            $(".rightPanelFrame").css("display", "none");
            $(iframe).css("display", "block");
            $("#" + divName).append(iframe);
        }
        $(".tab-container").css("display", "block");
        $(tab).click(function () {
            $(".rightPanelFrame").css("display", "none");
            $("#ifr_" + this.id.split("_")[1]).css("display", "block");
			//bea - PI >
			if($("#ifr_" + this.id.split("_")[1]).attr("src")==null){
                var iframeSrc = $("#ifr_" + this.id.split("_")[1]).attr("data-src");
                $("#ifr_" + this.id.split("_")[1]).attr('src',iframeSrc); 
            }
			//bea - PI <
            $(tab).siblings().removeClass("active");
            $(tab).addClass("active");
        });

        $(tabButton).click(function () {
            $("#tabButtonContainer i").each(function () {
                $(this).removeClass("Active");
            });
            $(this).addClass("Active");
            if (hiddenClass != '' && hiddenClass != undefined) {
                $("#" + $(this).attr("id").replace("Button", "Link")).click();
            } else {
                $("#" + $(this).attr("id").replace("Button", "")).click();
            }
            ToggleLeftDetails();
        });

    } else {
        $(".tab-container").css("display", "block");
        $(tab).click(function () {
            if($(".OtherOptionsTabDropdown").is(":visible")) {
                $("#invisibleBlockForclick").hide();
            } else {
                $("#invisibleBlockForclick").show();
            }
            // mfd - issue m129 ->
            var chromeTabsHeight = $(".chrometabs").height();
            $(".OtherOptionsTabDropdown").css("top",chromeTabsHeight);
            if(chromeTabsHeight=="35"){
                $(".OtherOptionsTabDropdown").css("left","auto");
            }else{
                $(".OtherOptionsTabDropdown").css("left","0");
            }
            // mfd - issue m129 <-
            $(".OtherOptionsTabDropdown").toggle("blind");
        });
    }
    //JMS QA_Bug 2016-12-29_10-15-56 -- Insert Barcode Tab after Attachments tab
    if (id == 'BarcodeTab' && $("#li_AttachementsTab").length > 0) {
        $(tab).insertAfter($("#li_AttachementsTab"));
    } else {
    	if($("#li_OtherOptionsTab").length)
    		$("#li_OtherOptionsTab").before(tab);
    	else
    		$(".tab-container ul.chrometabs").append(tab);
    }
    if (id != 'OtherOptionsTab') {
        $(tab).siblings().removeClass("active");
        $(tab).addClass("active");
    	//bea - PI >
		if(autoClick == true){
			$(tab).trigger('click');
		}
		//bea - PI <
    }
    if (id == "BAMTab") {
        $('#ifr_' + id).load(function () {
            var url = document.getElementById("RootUrlHidden").value + "Style/BamOverwrite.css";
            $('#ifr_' + id).contents().find("head").append($("<link/>", { rel: "stylesheet", href: url, type: "text/css" }));
        });
    }
}

function OpenTabOption(tabUrl, id, divName) {
    if (tabUrl != '') {
        if ($('#ifr_' + id).length > 0) {
            $('#ifr_' + id).remove();
        }
        var iframe = document.createElement("iframe");
        iframe.id = "ifr_" + id;
        iframe.name = "ifr_" + id;
        if (tabUrl.indexOf("?") > -1) {
            tabUrl += "&time=" + new Date().getTime().toString();
        } else {
            tabUrl += "?time=" + new Date().getTime().toString();
        };
        if (tabUrl != '') {
            iframe.src = tabUrl;
            iframe.height = "100%";
            iframe.className = "rightPanelFrame";
            $(".rightPanelFrame").css("display", "none");
            $(iframe).css("display", "block");
            $("#" + divName).append(iframe);
        };
        $(".tab-container").css("display", "block");
        $(".DynamicTabs").hide();
        $("#li_" + id).show();
        $(".DynamicTabsLi").show();
        $("#" + id + "Li").hide();
    }
}

function SetTheTabsDesignsOnClose(tab) {
    var nextTab = $(tab).next().length > 0 ? $(tab).next() : ($(tab).prev().length > 0 ? $(tab).prev() : null);
    $(tab).remove();
    ResizeRightPanelContent();
  if(nextTab.attr('Id')=="li_DashboardIdNew"){
	  
	  $('.topIconContainer').removeClass('activeMenu');
		$("#homeMenu").addClass("activeMenu");
  }else{
	  if( nextTab.attr('Id').contains("li_GenericTab")){
	 var iddd= nextTab.attr('Id').split("li_GenericTab")[1];
	  $('.topIconContainer').removeClass('activeMenu');
      $( "#"+iddd )
      .closest( ".topIconContainer" )
      .addClass( 'activeMenu');
	  }
  }
    $(nextTab).click();
}

function CloseTab(img) {
    var id = $(img).parent()[0].id.replace("li_", "ifr_");
    $("#" + id).remove();
    $(img).parent().remove();
}

function GetActivePage() {
    var homePage = GetDesignParent("Homenew.html");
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
	// mfd - issue m356
	var menuFunctionString = JSON.stringify(menuFunction);
    if (menuFunction != '' && text != 'Search Center') {//if (menuFunction != '') { - ALS: issue 65 and 88
        if (type == 'URL') {
        	// mfd - issue m356
        	if(!menuFunctionString.indexOf('"null')==0){
        		$(menuLI)[0].setAttribute("onclick", "CreateTab('" + text + "', 'GenericTab" + $(menuLI)[0].id + "','" + menuFunction + "', false, 'apps/ctsc/images/Resources/CloseTab.svg');");
            //$('#' + menuId).on('click', function () {
            //    CreateTab(text, 'GenericTab' + menuId, menuFunction, false, "apps/ctsc/images/Resources/CloseGrey.png");
            //});
        	// mfd - issue m356
        	
        		 $(menuLI).on('click', function () {
        	          
        	            $('.topIconContainer').removeClass('activeMenu');
        	            $( menuLI )
        	            .closest( ".topIconContainer" )
        	            .addClass( 'activeMenu');
        	 	});
        	
        	}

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


function CreateMainHomeMenu(data, imageRootFolder, UL, ContainerDiv, withoutClick, menuType, responsiveUL) { //usman
	for (var i = 0; i < data.length; i++) {
    	if (data[i].ParentId == 0 ) {
    	
           /* <div id="CTSOutofOfficeMenu" class="topIconContainer" onclick="CreateTab('${tr.CTS_OutofOffice}', 'GenericTab5958','ShowPage?Template=apps\/ctsc\/templates\/Templates\/DelegationForm.html&amp;UseFM=yes&amp;CSRFId=77f09801950dc05039c77dfa70876850fae50359edbf275424e3f33b4d90ee05', false, 'apps/ctsc/images/Resources/CloseTab.svg');"  >
                <i ><svg version="1.1" id="Capa_1" xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" x="0px" y="0px" viewBox="0 0 360 360" style="enable-background:new 0 0 360 360;" xml:space="preserve"><path d="M352.163,163.115L198.919,9.871c-10.449-10.449-27.389-10.449-37.838,0L7.837,163.115c-7.652,7.652-9.94,19.16-5.8,29.158  c4.142,9.998,13.898,16.516,24.719,16.516h20.762v114.574c0,19.112,15.493,34.603,34.603,34.603h195.758  c19.11,0,34.603-15.492,34.603-34.603V208.789h20.762c10.821,0,20.578-6.519,24.719-16.516  C362.103,182.275,359.815,170.767,352.163,163.115z M220.431,307.785h-80.862v-45.583c0-22.33,18.102-40.431,40.431-40.431  s40.431,18.1,40.431,40.431V307.785z"></path><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g></svg></i>
                <span class="HeaderSpan"  resourceattribute="innerHTML">${tr.CTS_OutofOffice}</span>
            </div>*/
			
    		var mainDiv=document.createElement("div");
    		mainDiv.setAttribute("id", "main"+data[i].Id);
    		mainDiv.setAttribute("data-parent", "yes");
    		  $(mainDiv).addClass("topIconContainer");
    		  
    		  var itagSvg=document.createElement("i");
    		  
    		  if((data[i].Image!=null) && data[i].Image!="" && data[i].Image.indexOf(".svg")!= -1){
    		 
    			 
    			  $(itagSvg).append('<img class="mainMenuiconImg"' +
    					   ' src="apps/ctsc/images/Resources/'+data[i].Image+'" '+
    					        ' alt="icon"'+
    					       ' />');
    			 
    		  }else{
    			  if(data[i].Id==='2222'){
    				  $(itagSvg).append('<img class="mainMenuiconImg"' +
       					   ' src="apps/ctsc/images/Resources/MainMenuNewCorrespondence.svg" '+
       					        ' alt="icon"'+
       					       ' />');
    			  }else{
    				  $(itagSvg).append('<svg version="1.1" id="Capa_1" xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" x="0px" y="0px" viewBox="0 0 360 360" style="enable-background:new 0 0 360 360;" xml:space="preserve"><path d="M352.163,163.115L198.919,9.871c-10.449-10.449-27.389-10.449-37.838,0L7.837,163.115c-7.652,7.652-9.94,19.16-5.8,29.158  c4.142,9.998,13.898,16.516,24.719,16.516h20.762v114.574c0,19.112,15.493,34.603,34.603,34.603h195.758  c19.11,0,34.603-15.492,34.603-34.603V208.789h20.762c10.821,0,20.578-6.519,24.719-16.516  C362.103,182.275,359.815,170.767,352.163,163.115z M220.431,307.785h-80.862v-45.583c0-22.33,18.102-40.431,40.431-40.431  s40.431,18.1,40.431,40.431V307.785z"></path><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g><g></g></svg>');
    	    			   
    			  }
    			 
    		  }
    		  
    		  $(mainDiv).append(itagSvg);
    		  
    		  
    		  
    		  var spanText='<span class="HeaderSpan"  resourceattribute="innerHTML">'+data[i].Text+'</span>';
    		  $(mainDiv).append(spanText);
    		  
    		  if(data[i].Function!="" ){
    			  MenuAction(data[i].Text, $(mainDiv), data[i].Function, data[i].FunctionType);
    		  }
    			  
    			 
    	    		  CreateMainHomeSubMenu($(mainDiv), data,data[i].Id);
    		  
    		  
    		 
    		
    		  
    		
    		  
    		  
		 $("#ToolBarDiv1").append(mainDiv);
    		  // return;
         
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
        //hereee
        //$("#site-toolbarId > .FilterDropdown > a > span").html(resources_Filter + " (" + $(this).find("a")[0].innerHTML + ")");
        if ($(this).parent().find("ul").length == 0) {
            $(this).parent().addClass('SelectedStatus');
            $("#site-toolbarId > .FilterDropdown > a > span").html(" (" + $(this).text() + ")")
        }
    });
    //if (typeof (withoutClick) != "undefined") {
    /*$('#' + mainContainerDiv + ' ul > li.has-children > a ').hover(function () {
        $(this).parent().siblings().find('ul').slideUp(300);
        $(this).next('ul').stop(true, false, true).slideToggle(300);
        return false;
    });*/
    //Lel---Hover on menues should open menu details not on the click
    $('#' + mainContainerDiv + ' ul > li').hover(function () {
    	// mfd - issue m332 ->
    	//$(this).siblings().find('ul').hide();
    	if(sessionStorage.isResponsive != '1'){
     	   $(this).siblings().find('ul').hide();
        }
    	// mfd - issue m332 <-
        $(this).siblings().find('>a').css("background-color", "");
    	if ($(this)[0].className == "has-children" || $(this)[0].className == "FilterDropdown has-children") {
            $(this).find('ul').show();
            $(this).find('ul > li > ul').hide();
            //$(this).find('ul').css("top", $(this).find("li").offset().top - $(this).offset().top)
    	}
            $(this).find(">a").css("background-color", "#eaeaea");
            return false;
        }, function () {
        	$(this).siblings().find('>a').css("background-color", "");
            $(this).find(">a").css("background-color", "");
        	//$('#' + mainContainerDiv).find('ul > li > ul').hide();
            //$(this).find(">a > ul").hide();
            //debugger;
            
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
        //$(this).siblings().find('ul').hide();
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
    //}
}

//function PreviousUL(parentUlId, divId) {
//    $('#' + divId + ' ul').hide();
//    $("ul[parentId='" + parentUlId + "']").show("slide", { direction: 'left' });
//}

function CreateMainHomeSubMenu(parentLI, data,idd) { // Usman
    var parentMenu, subMenu, menuItem, title;
    for (var j = 0; j < data.length; j++) {
    	//bea - issue m117
        //if (data[j].ParentId == $(parentLI).attr("id")) {
    	
    	if($(parentLI).attr("data-parent")=="yes"){
    		
    		
    		 var mainSecondDiv=document.createElement("div");
			  mainSecondDiv.setAttribute("id", idd);
	    		  $(mainSecondDiv).addClass("SiteTreeToolbarChildren has-children");
			  
	    		  $(parentLI).append(mainSecondDiv);
	    		  parentLI=mainSecondDiv;
    	}
    	if (data[j].ParentId == $(parentLI).attr("id") ) {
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
                // mfd - issue m152 ->
                //mainAnchor.href = "#";
                // mfd - issue m152 <-
                mainAnchor.setAttribute("id", "Anchor_" + data[j].Id);
               
                mainAnchor.setAttribute("style","padding: 10px 10px 10px 0px !important;");
                $(mainAnchor).html("<span>" + data[j].Text + "</span>");
                if ($(parentLI).hasClass("FilterDropdown") || $(parentLI).parent().parent().hasClass("FilterDropdown")) {
                    var tickArrow = document.createElement("i");
                    $(tickArrow).addClass("icon-SelectedFilter ");
                    $(mainAnchor).append($(tickArrow));
                }
                MenuAction(data[j].Text, $(mainLi), data[j].Function, data[j].FunctionType);
                $(mainLi).append($(mainAnchor));
                //$(mainLi).append("<img class='user-icon' id='UserArrow' onclick='OpenUserMenu();return false;' alt='View Settings' src='apps/ctsc/images/Resources/arrow.png'>");
                $(parentLI).find("#childUl_" + data[j].ParentId).append($(mainLi));

                //parentLI = $(mainLi);
                CreateMainHomeSubMenu($(mainLi), data,'');
            }
        }
    }
}




//function CreateMenu(data, imageRootFolder, UL, ContainerDiv, withoutClick, menuType, responsiveUL) { //classic
//	for (var i = 0; i < data.length; i++) {
//    	//bea - issue m347
//        //if (data[i].ParentId == 0 ) {
//    	// mfd - issue m369
//		/*if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' &&
//				data[i].Name != 'Preview') || sessionStorage.isResponsive == '0')) {*/
//    	if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' && 
//    			data[i].Name != 'Preview') || sessionStorage.isResponsive == '0') && data[i].Name!="visualTracking") {
//            var mainLi = document.createElement("li");
//            //mainLi.setAttribute("class", "site-toolbar");
//            mainLi.setAttribute("id", data[i].Id);
//           if (data[i].Name == "StatusFilter" || data[i].Name == "AdvancedSearchStatusFilter") {
//                mainLi.setAttribute("data-name", "FilterDropdown");
//                $(mainLi).addClass("FilterDropdown");
//                $(mainLi).addClass("has-children");
//
//            } else if (data[i].Name == "Others") {
//                mainLi.setAttribute("data-name", "MoreOptionsDropdown");
//                $(mainLi).addClass("has-children");
//            }
//            var mainAnchor = document.createElement('a');
//            // mfd - issue m152 ->
//            //mainAnchor.href = "#";
//            // mfd - issue m152 <-
//            mainAnchor.setAttribute("id", "Anchor_" + data[i].Id);
//            MenuAction(data[i].Text, $(mainLi), data[i].Function, data[i].FunctionType);
//            var objectAnchor = document.createElement('object');
//            if (data[i].Image != '' && data[i].Image != null)
//            {
//            if(document.getElementById("ActionsUrlHidden").value.indexOf("CTS")>=0 &&  data[i].Image!="MoreOptions.svg")
//            	{ 
//            		objectAnchor.setAttribute("data", imageRootFolder + data[i].Image);
//            		objectAnchor.setAttribute('class', 'iconNoFloat');
//            		objectAnchor.setAttribute('type', 'image/svg+xml');
//	                imag = document.createElement("i");
//	                imag.id = 'imgli_' + data[i].Id;
//	                if(data[i].Image.indexOf(".") != -1)//MHA
//	            	{
//	                	imag.setAttribute("style","background-image:url('"+ imageRootFolder + data[i].Image +"')");
//	                	imag.setAttribute("class","icon");
//	                	 $(objectAnchor).append(imag);
//	            	}
//	            	$(mainAnchor).append($(objectAnchor));
//	            	}
//	          }
//            if (data[i].Name == "StatusFilter" || data[i].Name == "AdvancedSearchStatusFilter") {
//                $(mainAnchor).append("<span> (${tr.All})</span>");
//            } else {
//                $(mainAnchor).append("<span>" + data[i].Text + "</span>");
//            }
//            $(mainLi).append($(mainAnchor));
//            $(UL).append($(mainLi));
//            CreateSubMenu($(mainLi), data);
//        }
//    }
//    var mainContainerDiv = "ToolBarDiv1";
//    if (typeof (ContainerDiv) != "undefined") {
//        mainContainerDiv = ContainerDiv;
//    }
//    
//    $("#site-toolbarId > li.FilterDropdown > ul > li a").click(function (element) {
//        $("#site-toolbarId > li.FilterDropdown > ul li").each(function () {
//            $(this).removeClass('SelectedStatus');
//        });
//        //hereee
//        //$("#site-toolbarId > .FilterDropdown > a > span").html(resources_Filter + " (" + $(this).find("a")[0].innerHTML + ")");
//        if ($(this).parent().find("ul").length == 0) {
//            $(this).parent().addClass('SelectedStatus');
//            $("#site-toolbarId > .FilterDropdown > a > span").html(" (" + $(this).text() + ")")
//        }
//    });
//    //if (typeof (withoutClick) != "undefined") {
//    /*$('#' + mainContainerDiv + ' ul > li.has-children > a ').hover(function () {
//        $(this).parent().siblings().find('ul').slideUp(300);
//        $(this).next('ul').stop(true, false, true).slideToggle(300);
//        return false;
//    });*/
//    //Lel---Hover on menues should open menu details not on the click
//    $('#' + mainContainerDiv + ' ul > li').hover(function () {
//    	// mfd - issue m332 ->
//    	//$(this).siblings().find('ul').hide();
//    	if(sessionStorage.isResponsive != '1'){
//     	   $(this).siblings().find('ul').hide();
//        }
//    	// mfd - issue m332 <-
//        $(this).siblings().find('>a').css("background-color", "");
//    	if ($(this)[0].className == "has-children" || $(this)[0].className == "FilterDropdown has-children") {
//            $(this).find('ul').show();
//            $(this).find('ul > li > ul').hide();
//            //$(this).find('ul').css("top", $(this).find("li").offset().top - $(this).offset().top)
//    	}
//            $(this).find(">a").css("background-color", "#eaeaea");
//            return false;
//        }, function () {
//        	$(this).siblings().find('>a').css("background-color", "");
//            $(this).find(">a").css("background-color", "");
//        	//$('#' + mainContainerDiv).find('ul > li > ul').hide();
//            //$(this).find(">a > ul").hide();
//            //debugger;
//            
//            return false;
//        }); 
//    var dashboard_id = "ifr_DashboardId";
//      $('#' + dashboard_id).hover(function(){
//    	$('#' + mainContainerDiv + ' ul > li').find('ul').hide();
//    	$('#' + mainContainerDiv + ' ul > li').find(">a").css("background-color", "");
//    });
//    var tree_id = "home_LeftPanel";
//    $('#' + tree_id).hover(function(){
//    	$('#' + mainContainerDiv + ' ul > li').find('ul').hide();
//    	$('#' + mainContainerDiv + ' ul > li').find(">a").css("background-color", "");
//    });
//    $('#' + mainContainerDiv + ' > ul > li ul > li').hover(function () {
//        //$(this).siblings().find('ul').hide();
//        $(this).siblings().find('>a').css("background-color", "");
//        if ($(this)[0].className == "has-children") {
//            $(this).find('ul').show();
//            $(this).find('ul').css("top", $(this).find("a").offset().top - $(this).offset().top);
//        }
//        $(this).find(">a").css("background-color", "#eaeaea");
//        return false;
//    }, function () {
//        $(this).siblings().find('>a').css("background-color", "");
//        $(this).find(">a").css("background-color", "");
//        return false;
//    });
//    //}
//}
//
////function PreviousUL(parentUlId, divId) {
////    $('#' + divId + ' ul').hide();
////    $("ul[parentId='" + parentUlId + "']").show("slide", { direction: 'left' });
////}

function CreateMenu(data, imageRootFolder, UL, ContainerDiv, from, menuType, responsiveUL,statusId) { //classic
	
    for (var i = 0; i < data.length; i++) {
    	//bea - issue m347
        //if (data[i].ParentId == 0 ) {
    	// mfd - issue m369
		/*if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' &&
				data[i].Name != 'Preview') || sessionStorage.isResponsive == '0')) {*/
    	if(from=="home")
    	{
    	  	if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' && 
        			data[i].Name != 'Preview') || sessionStorage.isResponsive == '0') && data[i].Name!="visualTracking" && data[i].Name!="Insert") {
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
    	else
    	{
    	if(ContainerDiv == "tb_Actions_AcceptedButon" && data[i].Function == "acceptTransferIn()"){
    	  	if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' && 
        			data[i].Name != 'Preview') || sessionStorage.isResponsive == '0') && data[i].Name!="visualTracking" && data[i].Name!="SaveRank" ) {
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
    	}else if(ContainerDiv != "tb_Actions_AcceptedButon" && data[i].Function != "acceptTransferIn()"){
    	  	if (data[i].ParentId == 0 && (( sessionStorage.isResponsive == '1' && 
        			data[i].Name != 'Preview') || sessionStorage.isResponsive == '0') && data[i].Name!="visualTracking" && data[i].Name!="SaveRank" ) {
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
                if(data[i].Function != "acceptTransferIn()")
                  CreateSubMenu($(mainLi), data);
            }    		
    	}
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
        //hereee
        //$("#site-toolbarId > .FilterDropdown > a > span").html(resources_Filter + " (" + $(this).find("a")[0].innerHTML + ")");
        if ($(this).parent().find("ul").length == 0) {
            $(this).parent().addClass('SelectedStatus');
            $("#site-toolbarId > .FilterDropdown > a > span").html(" (" + $(this).text() + ")")
        }
    });
    //if (typeof (withoutClick) != "undefined") {
    /*$('#' + mainContainerDiv + ' ul > li.has-children > a ').hover(function () {
        $(this).parent().siblings().find('ul').slideUp(300);
        $(this).next('ul').stop(true, false, true).slideToggle(300);
        return false;
    });*/
    //Lel---Hover on menues should open menu details not on the click
    $('#' + mainContainerDiv + ' ul > li').hover(function () {
    	// mfd - issue m332 ->
    	//$(this).siblings().find('ul').hide();
    	if(sessionStorage.isResponsive != '1'){
     	   $(this).siblings().find('ul').hide();
        }
    	// mfd - issue m332 <-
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
        	//$('#' + mainContainerDiv).find('ul > li > ul').hide();
            //$(this).find(">a > ul").hide();
            //debugger;
            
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
        //$(this).siblings().find('ul').hide();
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
    //}
}

//function PreviousUL(parentUlId, divId) {
//    $('#' + divId + ' ul').hide();
//    $("ul[parentId='" + parentUlId + "']").show("slide", { direction: 'left' });
//}

function CreateSubMenu(parentLI, data) { // Classic
    var parentMenu, subMenu, menuItem, title;
    for (var j = 0; j < data.length; j++) {
    	//bea - issue m117
        //if (data[j].ParentId == $(parentLI).attr("id")) {
    	if (data[j].ParentId == $(parentLI).attr("id") && data[j].Name != 
    		'CompleteAndArchive' && data[j].Name != 'CompleteAndArchiveIndexes') {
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
                // mfd - issue m152 ->
                //mainAnchor.href = "#";
                // mfd - issue m152 <-
                mainAnchor.setAttribute("id", "Anchor_" + data[j].Id);
                $(mainAnchor).html("<span>" + data[j].Text + "</span>");
                if ($(parentLI).hasClass("FilterDropdown") || $(parentLI).parent().parent().hasClass("FilterDropdown")) {
                    var tickArrow = document.createElement("i");
                    $(tickArrow).addClass("icon-SelectedFilter ");
                    $(mainAnchor).append($(tickArrow));
                }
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

function CreateSubMenu(parentLI, data) { // Classic
    var parentMenu, subMenu, menuItem, title;
    for (var j = 0; j < data.length; j++) {
    	//bea - issue m117
        //if (data[j].ParentId == $(parentLI).attr("id")) {
    	if (data[j].ParentId == $(parentLI).attr("id") && data[j].Name != 
    		'CompleteAndArchive' && data[j].Name != 'CompleteAndArchiveIndexes') {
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
                // mfd - issue m152 ->
                //mainAnchor.href = "#";
                // mfd - issue m152 <-
                mainAnchor.setAttribute("id", "Anchor_" + data[j].Id);
                $(mainAnchor).html("<span>" + data[j].Text + "</span>");
                if ($(parentLI).hasClass("FilterDropdown") || $(parentLI).parent().parent().hasClass("FilterDropdown")) {
                    var tickArrow = document.createElement("i");
                    $(tickArrow).addClass("icon-SelectedFilter ");
                    $(mainAnchor).append($(tickArrow));
                }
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

function CreateSubTabs(parentLI, data) { 
    var parentMenu, subMenu, menuItem, title,subMenuDiv;

    for (var j = 0; j < data.length; j++) {
        if (data[j].ParentId == $(parentLI).attr("id")) {
            if ($(parentLI).find("#childUl_" + data[j].ParentId).length == 0) {
            	subMenuDiv= document.createElement("div");
            	subMenuDiv.setAttribute("class", "dropdown-content");

                subMenu = document.createElement("ul");
                subMenu.id = "childUl_" + data[j].ParentId;
                //$(subMenu).attr("class", "");
                $(subMenuDiv).append(subMenu);
                $(subMenuDiv).find("a").append("<i class='hasChildrenIcon'></i>");
                $(parentLI).append(subMenuDiv);
               // $(parentLI).addClass("has-children");
                //$(parentLI)[0].setAttribute("onclick", "OpenMenuChild('" + "childUl_" + data[j].ParentId + "');");
            }
            if ($(parentLI).find("#childUl_" + data[j].ParentId).find("#" + data[j].Id).length == 0) {
                var mainLi = document.createElement("li");
                mainLi.setAttribute("id", data[j].Id);
                //smainLi.setAttribute("class", "site-toolbar-menu-item");
                var mainAnchor = document.createElement('a');
                // mfd - issue m152 ->
                //mainAnchor.href = "#";
                // mfd - issue m152 <-
                //mainAnchor.setAttribute("id", "Anchor_" + data[j].Id);
                $(mainAnchor).text(data[j].Text);
                //MenuAction(data[j].Text, $(mainLi), data[j].Function, data[j].FunctionType);
                $(mainLi).append($(mainAnchor));
                //$(mainLi).append("<img class='user-icon' id='UserArrow' onclick='OpenUserMenu();return false;' alt='View Settings' src='apps/ctsc/images/Resources/arrow.png'>");
                $(parentLI).find("#childUl_" + data[j].ParentId).append($(mainLi));
				
				var iframe = document.createElement("iframe");
				iframe.id = "ifr_" + data[j].Id;
				iframe.name = "ifr_" + data[j].Id;
				if (data[j].Function.indexOf("?") > -1) {
					data[j].Function += "&time=" + new Date().getTime().toString();
				} else {
					data[j].Function += "?time=" + new Date().getTime().toString();
				}
				
				iframe.src = data[j].Function;
				iframe.height = "100%";
				iframe.className = "rightPanelFrame";
				$(".rightPanelFrame").css("display", "none");
				$(iframe).css("display", "block");
				$("#div_TabsIframes").append(iframe);
                
				$(mainLi).click(function () {
				$(".rightPanelFrame").css("display", "none");
				$("#ifr_" + this.id).css("display", "block");
				var selectedId=this.id;
				var selectedText=this.innerText;
				this.id=$("#li_VariableTab > a").attr("id");
				$("#"+this.id+" > a").text($("#li_VariableTab > a").text());
				//this.innerText=$("#li_VariableTab > a").text();
				$("#li_VariableTab > a").text(selectedText);
				$("#li_VariableTab > a").attr("id",selectedId);
				$("#li_VariableTab").click(function () {
					$(".rightPanelFrame").css("display", "none");
					$("#ifr_" + $("#li_VariableTab > a").attr("id")).css("display", "block");
					$("#li_VariableTab").siblings().removeClass("active");
					$("#li_VariableTab").addClass("active");
				});
				$("#li_VariableTab").siblings().removeClass("active");
				$("#li_VariableTab").addClass("active");
				});
				//parentLI = $(mainLi);
                CreateSubTabs($(mainLi), data);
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
	var nodeId = "";
	var nodeName = "";
	var url = document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + token + '&viewName=' + viewName + '&statusId=' + statusId;
//	if(categoryId=="" || categoryId=="0"){
	debugger;
		if(GetQueryString("NodeId")){
			nodeId = GetQueryString("NodeId");
		}else if(GetQueryString("NodeName")){
			nodeName = GetQueryString("NodeName");			
		}else{
			if(parent.GetQueryString("NodeId")){
				nodeId = parent.GetQueryString("NodeId");
			}else if(parent.GetQueryString("NodeName")){
				nodeName = parent.GetQueryString("NodeName");			
			}
		}
//	}
	$.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + token + '&viewName=' + viewName + '&categoryId=' + categoryId + '&statusId=' + statusId,
        url: url + '&categoryId=' + categoryId + '&nodeId=' + nodeId + '&nodeName=' + nodeName,
		async: false
    }).then(function (data) {
        //CreateMenu(data, imagesRootFolder, MenuId);
        //if (MenuId == 'subdropdown') {
        //    CreateToolbarMoreButton();
        //}
 

    	   var rootUl = document.createElement("ul");
           rootUl.id = "site-toolbarId";
           rootUl.setAttribute("class", "site-toolbar");
           //rootUl.setAttribute("parentId", "0");
           $("#" + containerDivId).prepend($(rootUl));
           if(callBackAfterBuild=="home")
           {
        	 CreateMenu(data, imagesRootFolder, $(rootUl), containerDivId,callBackAfterBuild,statusId);
           }
           else
           {
          	 CreateMenu(data, imagesRootFolder, $(rootUl), containerDivId,statusId);

           }

//           if (typeof (callBackAfterBuild) != 'undefined') {
//               callBackAfterBuild();
//           }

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
function BuildMenuByNodeName(token, viewName, categoryId, statusId, imagesRootFolder, containerDivId, callBackAfterBuild, nodeName) {
	var url = document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + token + '&viewName=' + viewName + '&statusId=' + statusId;
	$.ajax({
        url: url + '&categoryId=' + categoryId + '&nodeName=' + nodeName,
		async: false
    }).then(function (data) {
    	   var rootUl = document.createElement("ul");
           rootUl.id = "site-toolbarId";
           rootUl.setAttribute("class", "site-toolbar");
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
       }).fail(function (xhre) {
           alert(1);
       });
} 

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
        window.parent.parent.ShowAlert("info", "Alert", message);
    }, 300);
}

function CreateTd(tr, value, title) {
    var td = document.createElement("td");
    if(sessionStorage.isResponsive!="1"){
        td.className = "body trimText";
    }else{
        td.className = "body";
    }
    td.innerHTML = value;
   //2017-01-20_12-03-11 [GNE] 
   if(title != undefined && title != "" && title != null && title != 'undefined') 
   {
	   td.title = title;
   }
   else
	{
	   td.title = value;
	}
   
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
/*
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

}*/


function InitializeDatePicker(calendarType, calendarLanguage, disableOldDate,setMaxDate) {
alert("fdfd")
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
        //bea - PI
        //if (typeof setMaxDate != "undefined")
        if (typeof setMaxDate != "undefined" && setMaxDate!="")
        {
			var lastDay = new Date(setMaxDate);
			var today = new Date();
			if(today > lastDay)
			{
				$(".calendarPicker").calendarsPicker({ calendar: cal, minDate: convertDates('gregorian', calendarType, yesterday.getFullYear(), yesterday.getMonth() + 1, yesterday.getDate()), dateFormat: 'dd/mm/yyyy' });
			}
			else
			{
				$(".calendarPicker").calendarsPicker({ calendar: cal, minDate: convertDates('gregorian', calendarType, yesterday.getFullYear(), yesterday.getMonth() + 1, yesterday.getDate()),maxDate: convertDates('gregorian', calendarType, lastDay.getFullYear(), lastDay.getMonth() + 1, lastDay.getDate()) , dateFormat: 'dd/mm/yyyy' });
			}
		
		}
		else
        $(".calendarPicker").calendarsPicker({ calendar: cal, minDate: convertDates('gregorian', calendarType, yesterday.getFullYear(), yesterday.getMonth() + 1, yesterday.getDate()), dateFormat: 'dd/mm/yyyy' });
    } else {
        $(".calendarPicker").calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy' });
    }

}


function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function gregorianHijriConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);
	var delta = 0;
	var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("Islamic").fromJD(JD);

	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function hijriGregorianConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);

	var JD = $.calendars.instance("Islamic").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("gregorian").fromJD(JD);
	
	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;

}
function intPart(floatNum) {
if (floatNum < -0.0000001) {
	return Math.ceil(floatNum - 0.0000001);
}

return Math.floor(floatNum + 0.0000001);
}

//function gregorianHijriConvert(day, month, year) {
//		var d = parseInt(day);
//		var m = parseInt(month);
//		var y = parseInt(year);
//		var delta = 0;
//
//		var result = {};
//
//		if ((y > 1582) || ((y == 1582) && (m > 10))
//				|| ((y == 1582) && (m == 10) && (d > 14))) {
//			// added delta=1 on jd to comply isna rulling 2007
//			jd = intPart((1461 * (y + 4800 +  intPart((m - 14) / 12))) / 4)
//					+  intPart((367 * (m - 2 - 12 * (intPart((m - 14) / 12)))) / 12)
//					-  intPart((3 * ( intPart((y + 4900 + intPart((m - 14) / 12)) / 100))) / 4)
//					+ d
//					- 32075
//					+ delta;
//		} else {
//			// added +1 on jd to comply isna rulling
//			jd = 367
//					* y
//					- intPart((7 * (y + 5001 +  intPart((m - 9) / 7))) / 4)
//					+  intPart((275 * m) / 9) + d + 1729777 + delta;
//		}
//
//		result.jd = jd;
//
//		// added -1 on jd1 to comply isna rulling
//		jd1 = jd - delta;
//
//		// result.weekDay = weekDay(jd1%7);
//		l = jd - 1948440 + 10632;
//		n =  intPart((l - 1) / 10631);
//		l = l - 10631 * n + 354;
//		j = ( intPart((10985 - l) / 5316))
//				* ( intPart((50 * l) / 17719)) + ( intPart(l / 5670))
//				* ( intPart((43 * l) / 15238));
//		l = l - ( intPart((30 - j) / 15))
//				* ( intPart((17719 * j) / 50)) - ( intPart(j / 16))
//				* ( intPart((15238 * j) / 43)) + 29;
//		m =  intPart((24 * l) / 709);
//		d = l -  intPart((709 * m) / 24);
//		y = 30 * n + j - 30;
//
//		result.month = parseInt(m) < 10 ? "0" + m : m;
//		result.day = parseInt(d) < 10 ? "0" + d : d;
//		result.year = y;
//		
//		return result;
//}
//
//function hijriGregorianConvert(day, month, year) {
//		var d = parseInt(day);
//		var m = parseInt(month);
//		var y = parseInt(year);
//
//		var result = {};
//		var delta = 0;
//		// added - delta=1 on jd to comply isna rulling
//		jd =  intPart((11 * y + 3) / 30) + 354 * y + 30 * m
//				-  intPart((m - 1) / 2) + d + 1948440 - 385 - delta;
//
//		result.jd = jd;
//
//		if (jd > 2299160) {
//			l = jd + 68569;
//			n =  intPart((4 * l) / 146097);
//			l = l -  intPart((146097 * n + 3) / 4);
//			i =  intPart((4000 * (l + 1)) / 1461001);
//			l = l -  intPart((1461 * i) / 4) + 31;
//			j =  intPart((80 * l) / 2447);
//			d = l - intPart((2447 * j) / 80);
//			l =  intPart(j / 11);
//			m = j + 2 - 12 * l;
//			y = 100 * (n - 49) + i + l;
//		} else {
//			j = jd + 1402;
//			k =  intPart((j - 1) / 1461);
//			l = j - 1461 * k;
//			n =  intPart((l - 1) / 365) -  intPart(l / 1461);
//			i = l - 365 * n + 30;
//			j =  intPart((80 * i) / 2447);
//			d = i -  intPart((2447 * j) / 80);
//			i =  intPart(j / 11);
//			m = j + 2 - 12 * i;
//			y = 4 * k + n + i - 4716;
//		}
//
//		result.day = d;
//		result.month = m;
//		result.year = y;
//		return result;
//
//}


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

String.prototype.replaceAll = function (target, replacement) {
    return this.split(target).join(replacement);
};


function FormatTime(hours, minutes) {

    var statusTime = resources_AM;
    if (hours > 12) {
        hours -= 12;
        statusTime = resources_PM;
    }
    if (hours == 12) {
        statusTime = resources_PM;
    }

    return hours + ":" + minutes + " " + statusTime;
}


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
	
	var url = "ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();   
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


function isInArray(value, array) {
    return array.indexOf(value) > -1;
}

function ClickNearestDatePicker(CalendarIcon) {
    $(CalendarIcon).siblings('.calendarPicker').focus();
}

function SetFrameWidth(obj) {
    if ($("#home_LeftPanel").attr("locked") == "1") {
        $("#home_LeftPanel").attr("locked", "");
        $(".PinDiv").children().css("transform", "rotate(-90deg)");
        $(".PinDiv").children().css("-webkit-transform", "rotate(-90deg)");
        $(".PinDiv").children().css("-moz-transform", "rotate(-90deg)");
        $(".PinDiv").children().css("-o-transform", "rotate(-90deg)");
        $(".PinDiv").children().css("-ms-transform", "rotate(-90deg)");
        var leftPanelwidth;
        var handle = "e";
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            handle = "w";
        }
        $("#home_LeftPanel").resizable({
            handles: handle,
            start: function (e, ui) {
                $("#InvisibleBlock").show();
                leftPanelwidth = document.getElementById('home_LeftPanel').clientWidth;
                $('.home_LeftPanel').css('width', leftPanelwidth + 'px');
                $('.home_RightPanel').css('width', 'calc(100% - ' + leftPanelwidth + 'px - 1px)');
            },
            stop: function (e, ui) {
                leftPanelwidth = document.getElementById('home_LeftPanel').clientWidth;
                $('.home_LeftPanel').css('width', leftPanelwidth + 'px');
                $('.home_RightPanel').css('width', 'calc(100% - ' + leftPanelwidth + 'px - 1px)');
                $("#InvisibleBlock").hide();
            }
        });
    } else {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'SetContactFrameWidth?token=' + document.getElementById("TokenHidden").value + '&frameWidth=' + document.getElementById('home_LeftPanel').clientWidth,
            cache: false
        }).then(function (data) {
            var leftPanelwidth = (data != 0 ? data : document.getElementById('home_LeftPanel').clientWidth);
            $('.home_LeftPanel').css('width', leftPanelwidth + 'px');
            $('.home_RightPanel').css('width', 'calc(100% - ' + leftPanelwidth + 'px - 1px)');
            $(".PinDiv").children().css("transform", "");
            $(".PinDiv").children().css("-webkit-transform", "");
            $(".PinDiv").children().css("-moz-transform", "");
            $(".PinDiv").children().css("-o-transform", "");
            $(".PinDiv").children().css("-ms-transform", "");
            $("#home_LeftPanel").attr("locked", "1");
            $("#home_LeftPanel").resizable('destroy');
        });
    }
}

function GetAllQueryStrings() {
    return window.location.search.substring(1);
}

/**
 * GNE
 * @param str
 * @returns
 */
function isEmptyOrNull(str) {
    if (str == undefined || str == '' || str == null || str == 'undefined')
     return true;
    return false;
}

/**
 * bea
 * @author Bayan El Ameen
 * returns today's date in the following format "dd/mm/yyyy"
 */
function getTodaysDate(){
    var today = new Date();
    var dd = today.getDate();
    var mm = today.getMonth() + 1; //January is 0!
    var yyyy = today.getFullYear();
    if (dd < 10) {
        dd = '0' + dd
    }
    if (mm < 10) {
        mm = '0' + mm
    }
    today = dd + '/' + mm + '/' + yyyy;
    return today;
}
//skl - issue m458 ->
function isHijriSelectedForUser(userId)
{
	var ifHijri="";
	 $.ajax({
			url: document.getElementById('ActionsUrlHidden').value+"ishijriselectedforuser&userID=" + userId,
			cache: false,
			type:"GET",
			async: false,
			success:function(data){
				if(data[0].showHijri == true || data[0].showHijri == 'true')
				{
					ifHijri="1";
				}
			}
			}).fail(function (xhr) {
			Alert(resources_CallFailed);
		});
	return ifHijri;
}
//skl - issue m458 <-
/**
 * PI
 * @author bea
 * @returns
 */
function showGeneralMask(){
    window.top.$('#GeneralOverlay').show();
}
/**
 * PI
 * @author bea
 * @returns
 */
function hideGeneralMask(){
    window.top.$('#GeneralOverlay').hide();
}

function PrintBarcode(transferId)
{
	if(transferId == undefined)
	{
		transferId = GetQueryString('TransferId');
	}
	
	var comboxHtml = "<select id='barcodeTemplateCombo'>" +
						"<option value='Main' selected>" + resources_MainBarcode + "</option>" +
						"<option value='Private'>" + resources_PrivateBarcode + "</option>" +
						"<option value='Portrait'>" + resources_PortraitBarcode + "</option>" +
					"</select>"
	
	window.parent.selectPromptGeneric(resources_ChooseBarcodeTemplate, comboxHtml, function (inputValue) {
		
        if(inputValue == 'Main')
        {
        	var branchId = "";
        	if(GetQueryString('branchId'))
        	{
        		branchId = GetQueryString('branchId');
        	}
        	else
        	{
        		branchId = "${se.branch_id}";
        	}
        	
        	paramNames="transferId,branchId";
        	paramValues=transferId + "," + branchId;
        }
        else
        {
        	paramNames="transferId";
        	paramValues=transferId;
        }
        
        var language = "${se.language1}";
        
        var reportName = "Barcode_" + inputValue;
        var category = GetQueryString('DocumentCategoryId');
        if(category == 'Internal' && inputValue == 'Main')
        {
        	reportName = "Barcode_Main_Internal";
        }else if(inputValue == 'Portrait'){
        	reportName = "Barcode_Main_Portrait";
        }
        
        var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="+paramNames+"&paramValues="+paramValues;
        window.open(url);
	},null,'barcodeTemplateCombo');
}

function selectRepPrompt(title, text, confirmFunction, cancelFunction, inputType, required) {
	 
    swal({
        title: title,
        html:true,
		text: "<table>" +
		"<tr> <td>"+resources_To+"</td> <td><input type='text' id='toValue' class='input' style='display: block;width: 200px;' /></td> " +
		"</tr>" +
		"<tr> <td>"+resources_action+"</td><td><input type='text' id='actionValue' class='input' style='display: block;width: 200px;' /></td> " +
		"</tr>" +
		"</table>",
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
                confirmFunction($('#toValue').val(),$('#actionValue').val());
                sweetAlert.close();
        }
    });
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

function selectUsersByRoleWithoutSelectedUser(title, confirmFunction, cancelFunction,selectedRole,selectedUser) {
    var htmlCategory = "";
    var data = JSON.stringify({
        roleId : selectedRole,
        selectedUser : selectedUser
        // selectedUsers : selectedUsers.join(",")
    });
    var text = resources_allSentAndClosedTransferWouldSentTo;
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getUsersByRoleWithoutSelectedUser',
        async: false,
        data:JSON.parse(data)
    }).then(function (result) {
        if(result.hasOtherRole==false){
            text = resources_allSentAndClosedAndInboxTransferWouldSentTo;
        }
        for (var i = 0; i < result.userslist.length; i++) {
            htmlCategory += '<option value="'+ result.userslist[i].userdkey+'">' + result.userslist[i].firstname_ar+'</option>';
        }
    });
    swal({
        title: title,
        html:true,
        text: "<p style='display: block;'>"+text+"</p>" +
                "<select id='userList' class='description-sweet-alert'><option value='0'>---</option>"+htmlCategory+"</select>",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        hideShowIframIeIssue("false");
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }else{
            var resVal = "";
            if($('#userList').val()!="0"){
                resVal = $('#userList').val();
                confirmFunction(resVal);
                sweetAlert.close();
            }
        }
    });
    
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


function messagePromptHold(title, text, placeholder, confirmFunction, cancelFunction, inputType, required) {
	
    if (typeof (inputType) == "undefined" || inputType == '') {
        inputType = "text";
    }
    swal({
        title: title,
         text: "<textarea id='text123'></textarea>",
        // --------------^-- define html element with id
        html: true,
        inputType: inputType,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false,
        inputPlaceholder: placeholder
    }, function (inputValue) {
    	hideShowIframIeIssue("false");
        if (inputValue === false) {
            if (cancelFunction != null) {
                cancelFunction();
            }
        }
        else {
            if (typeof (required) == "undefined") {
                required = false;
            }
                 confirmFunction($('#text123').val());
                sweetAlert.close();
             
        }
    });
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

function getUserDepartmentsSelect(languag, userCode = null) {
	var departments = [];
    var currentDep;
    var select = document.createElement("select");
    select.setAttribute("id", "department");
    select.setAttribute("class", "optional");
    var targetUrl = document.getElementById("ActionsUrlHidden").value;
    if (userCode) {
    	targetUrl += "getctsuserdepartments&userCode=" + userCode;
    } else {
    	targetUrl += "getctsdepartments";
    }
    
    $.ajax({
        url: targetUrl,
        cache: false,
		async: false,
        success: function(data) {
        	for(var i = 0; i < data.userDepartment.length; i++) {
                if(data.userDepartment[i]!=null){  
                	var option = document.createElement("option");
                	option.value = data.userDepartment[i].RoleKey.trim();
                	if (languag == "AR") {
                		option.textContent = data.userDepartment[i].RoleNameAR;
                	} else if (language == "EN") {
                		option.textContent = data.userDepartment[i].RoleNameEN;
                	}
                	select.appendChild(option);
                }
            }
        }
    });
    if (select.length > 0) {
    	select.selectedIndex = 0;
    }
    return select;
}

function getRequestDialogHTML(data) {
	var userLanguage = data.userLanguage;
	var requesterId = data.REQUESTOR_CODE;
	var departmentSelect = getUserDepartmentsSelect(userLanguage, requesterId);
	var body = "<table zindex='2147483644'>";
	body += "<tr> <td>"+ resources_DefaultDepartment +"</td><td>" + departmentSelect.outerHTML + "</td></tr>";
	body += "<tr> <td>"+ resources_Permanent +"</td><td><input type='checkbox' id='isPermanent' name='isPermanent' value='Permanent' zindex='2147483646' style='display: block;width: 20px;' onclick=\"$('#periodTR').toggle();$('#period').val('')\" /></td></tr>";
	body += "<tr id='periodTR'> <td>"+ resources_Period +"</td> <td><input type='number' id='period' class='input' zindex='2147483647' style='display: block;width: 200px;' /></td></tr>";
	body += "<tr> <td>"+ resources_Reason +"</td> <td><textarea id='reason'></textarea></td></tr>";
	body += "</table>";
	return body;
}

function originalFolderRequestDialog(data, confirmFunction, cancelFunction) {
	swal({
			title: resource_OriginalFolderRequest,
			html:true,
			text: getRequestDialogHTML(data),
		    showCancelButton: true,
		    confirmButtonText: resources_Ok,
		    cancelButtonText: resources_Cancel
		},
		function (inputValue) {
	        if (inputValue === false) {
	            if (cancelFunction != null) {
	                cancelFunction();
	            }
	        }
	        else {
	        		data.departmentId = document.getElementById("department").value;
	        		data.period = $('#period').val();
	        		data.isPermanent = $("#isPermanent").prop("checked");
	        		data.reason = $('textarea#reason').val();
	        		if (data.isPermanent == false && data.period == "") {
	        			alert(resources_PermanentOrPeriod);
	        			return false;
	        		} else {
		                confirmFunction(data);
		                sweetAlert.close();
	        		}
	        }
	    }
	)
}

function originalRequestApproveDialog(data, confirmFunction, cancelFunction) {
	swal({
			title: resources_ApproveRequestConfirmation,
			html:true,
			text: getRequestDialogHTML(data, true),
		    showCancelButton: true,
		    confirmButtonText: resources_Ok,
		    cancelButtonText: resources_Cancel
		},
		function (inputValue) {
	        if (inputValue === false) {
	            if (cancelFunction != null) {
	                cancelFunction();
	            }
	        }
	        else {
        		data.departmentId = $("#department").val();
        		data.period = $("#period").val();
        		data.reason = $("textarea#reason").val();
        		data.isPermanent = $("#isPermanent").prop("checked");
        		if (data.isPermanent == false && data.period == "") {
        			alert(resources_PermanentOrPeriod);
        			return false;
        		} else {
                confirmFunction(data);
                sweetAlert.close();
        		window.parent.HideMask();
                window.parent.CloseDialog();
                window.parent.RefreshTree();
	        }
	    }
	    }
	)
}

function originalRequestReject(data, confirmFunction) {
	var user = document.getElementById("ContactGcIdHidden").value;
	swal({
		title: resources_RejectRequestConfirmation,
		text: "<table><tr> <td>"+ resources_Reason +"</td> <td><textarea id='reason'></textarea></td></tr></table>",
		html: true,
		icon: "warning",
		confirmButtonText: resources_Ok,
		cancelButtonText: resources_Cancel,
		showCancelButton: true,
	},
	function() {
		data.reason = $("textarea#reason").val();
		confirmFunction(data);
		sweetAlert.close();
		window.parent.HideMask();
        window.parent.CloseDialog();
        window.parent.RefreshTree();
	})
}


function FillFilingPlanFromControl(id, name) {	
	var storeObj = {};
	storeObj.id="FILING_PLAN_ID";
	store.push(storeObj);
	document.getElementById("FILING_PLAN").value = id;
	var mainId=	document.getElementById("filingPlan").value;
	$('#'+mainId).val(name.replace(/#/gi, "/"));
}

function viewAuditLog() {
	var folderId = $("#FolderId").val();
  if (folderId == null) {
    folderId = $("#DocumentIdHidden").val();
  }
	var url = "ShowPage?Template=apps/ctsc/templates/Templates/AuditLog.html&UseFM=yes&folderId=" + folderId;
	window.open(url, "_blank");
}