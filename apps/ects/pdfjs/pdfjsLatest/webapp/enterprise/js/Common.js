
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
    	//hideShowIframIeIssue("false");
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
        if ($('#hd_Language').val().toLowerCase() == 'ar') {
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
    
    //hideShowIframIeIssue("true");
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
    	//hideShowIframIeIssue("false");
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
    //hideShowIframIeIssue("true");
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
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        confirmButtonColor: '#559dff',
        customClass: "ButtonFullWidth"
    },
    function(){
    	//hideShowIframIeIssue("false");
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
    //hideShowIframIeIssue("true");	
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
        	
    	//hideShowIframIeIssue("false");	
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
    
    //hideShowIframIeIssue("true");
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
        	//hideShowIframIeIssue("false");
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
    //hideShowIframIeIssue("true");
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
        ShowAlert("info", "Alert", message);
    }, 300);
}

/*function confirmMessage(title, message, confirmButtonText, closeOnConfirmation, confirmFunction) {
    swal({
        title: title,
        text: message,
        showCancelButton: true,
        cancelButtonColor: "#3498DB",
        confirmButtonColor: "#3498DB",
        confirmButtonText: confirmButtonText,
        closeOnConfirm: closeOnConfirmation,
        cancelButtonText: resources_Cancel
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
}*/
function confirmMessage(title, message, confirmButtonText, closeOnConfirmation, confirmFunction) {

    Swal.fire({
        title: title,
        text: message,
        showCancelButton: true,
        cancelButtonColor: "#3498DB",
        confirmButtonColor: "#3498DB",
        confirmButtonText: confirmButtonText,
        cancelButtonText: resources_Cancel
    }).then((result) => {

        if (result.isConfirmed) {
            confirmFunction(); // يتم تنفيذ الحذف هنا
        }

    });

    setTimeout(function () {
        $(".swal2-actions button").blur();
    }, 300);
}

var opts = {
	    lines: 17, // The number of lines to draw
	    length: 8, // The length of each line
	    width: 3, // The line thickness
	    radius: 15, // The radius of the inner circle
	    corners: 1, // Corner roundness (0..1)
	    rotate: 0, // The rotation offset
	    direction: 1, // 1: clockwise, -1: counterclockwise
	    color: '#008080', // #rgb or #rrggbb or array of colors
	    speed: 1.1, // Rounds per second
	    trail: 100, // Afterglow percentage
	    shadow: true, // Whether to render a shadow
	    hwaccel: true, // Whether to use hardware acceleration
	    className: 'spinner', // The CSS class to assign to the spinner
	    zIndex: 2e9, // The z-index (defaults to 2000000000)
	    top: '50%', // Top position relative to parent
	    left: '50%' // Left position relative to parent
	};

	function SpinMask(stop) {

	    var olay = $('div.myOverlay');
	    olay.css({ opacity: 0 });

	    $.fn.spin = function () {
	        this.each(function () {
	            var $this = $(this),
	                data = $this.data();

	            if (data.spinner) {
	                data.spinner.stop();
	                olay.fadeOut();
	                delete data.spinner;
	            }
	            if (!stop) {
	                if (opts !== false) {
	                    olay.css({ opacity: 0.6, backgroundColor: '#000' });
	                    olay['fadeIn'](400);
	                    data.spinner = new Spinner($.extend({ color: $this.css('color') }, opts)).spin(this);
	                }
	            }
	        });
	        return this;
	    };

	    $(function () {
	        var params = {};
	        var hash = /^#\?(.*)/.exec(location.hash);
	        if (hash) {
	            $('#share').prop('checked', true);
	            $.each(hash[1].split(/&/), function (i, pair) {
	                var kv = pair.split(/=/);
	                params[kv[0]] = kv[kv.length - 1];
	            });
	        }
	        $('#opts input[min], #opts select').each(function () {
	            var val = params[this.name];
	            if (val !== undefined) this.value = val;
	            this.onchange = update;
	        });
	        $('#opts input:checkbox').each(function () {
	            this.checked = !!params[this.name];
	            this.onclick = update;
	        });
	        $('#share').click(function () {
	            window.location.replace(this.checked ? '#?' + $('form').serialize() : '#!');
	        });
	        update();
	    });
	}

	function update() {
	    var opts = {};
	    $('#opts input[min], #opts select').each(function () {
	        $('#opt-' + this.name).text(opts[this.name] = parseFloat(this.value));
	    });
	    $('#opts input:checkbox').each(function () {
	        opts[this.name] = this.checked;
	        $('#opt-' + this.name).text(this.checked);
	    });
	    $('#preview').spin(opts);
	    if ($('#share').is(':checked')) {
	        window.location.replace('#?' + $('form').serialize());
	    }
	}
	
	 function drawSignature(){
         	 $('.signature-drawing').prop("hidden",false);
         		   $('#addSign').modal('toggle');
         		  console.log('تم اختيار: التوقيع المباشر');
         		  open_lc_images2();
         		  type=2;
         }
          function open_lc_images2(){
         		 var snapshott=null;
         			 var toolbarPositionn='top';
         	     	 var toolss= [
         	                 	  LC.tools.Pencil,
         	                 	  LC.tools.Eraser
         	                 	];
         	     	debugger;
         		 var ES_CONTEXT = $("#ES_CONTEXT").val();
         	 mylc=LC.init(document.getElementsByClassName("signature-drawing")[0], {
         		        imageURLPrefix: ES_CONTEXT+'/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images',
         		        snapshot:snapshott ,//JSON.parse(localStorage.getItem('drawing')),//JSON.parse(annotation.HandWriting),
         		        toolbarPosition: toolbarPositionn,
         		        tools:toolss,
         		        defaultStrokeWidth: 2,
         		        strokeWidths: [1, 2, 3, 5, 30]
         		      });
         		 
         		/*  $('.literally').css("width", "400px");
         	   $('.literally').css("height",  "300px"); */
         	   $('.literally').css("z-index", 1000);
         	//   lc.setImageSize(null, 800);
         	}
    function SaveSignature(){
        if( ValidateAddSignatureForm() ){
			debugger;
			var signatureData="";
			if(type==2){
        	 signatureData=	 mylc.getImage().toDataURL();
		    }else{
			 signatureData=	 document.getElementById('ImageUrl').value;

			}
        var  data = {
                signatureName:  $("#name-signature").val(),
                signaturePin:  $("#pin-signature").val(),
                signatureType: $("#typeSign-mf").val(),
                signatureData: signatureData,
				type:type,							
            };
           var postedData = JSON.stringify(data);
           var postedData = JSON.stringify(data);
           $.ajax({
                   type: "POST",
                   url: "EctsPDFC?C=SaveSignatureData",
                   data:{"data" :postedData},
                   processData: true,
                   error: function (xhr) {
                   }
               }).then(function (msg) {
            	   var result = msg.d;
           		if (result != "exception")
           		{
           			ClearAddSignatureForm();
           			$('#addSign').modal('toggle');
				location.reload();
           		}
           		else
           		{
           			// alert(resources_SignatureTypeError);
					Swal.fire({
						title: resources_SignatureTypeError,
						showCloseButton: true,
						icon: "warning",
						confirmButtonText: resources_Okay,
					});
           		}
            	   
            	   
               }).fail(function (xhr) {
                   alert(xhr);
               });
        
        }  
          	
         }
 
         function ValidateAddSignatureForm() {
			debugger;
        		if($('#name-signature').val()=='' || $('#pin-signature').val()=='' ||(($('#ImageUrl').val() == '' || $('#ImageUrl').val() == null) && type == 1))
        		 {
        	       // alert(resources_FillMandatoryFields);
        	       Swal.fire({
						title: resources_FillMandatoryFields,
						icon: "warning",
						showCloseButton: true,
					});
        	        return false;
        	    } 
				else if(mylc.getImage()==null && type == 2){					
        	    	// alert(resources_PleaseDrawSignature); 
					Swal.fire({
						title: resources_PleaseDrawSignature,
						icon: "warning",
						showCloseButton: true,
					});
        	    }
				else {
        	       
        	      
        	        return true;
        	    }
        	    

        	    
        	}
         
         function ClearAddSignatureForm(){
        		$("#name-signature").val("");
        		$("#pin-signature").val("");
        		$("#typeSign-mf").val("signature");
				$("#ImageUrl").val("");
        	}
   

