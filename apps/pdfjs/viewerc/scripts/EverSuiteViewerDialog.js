//dialog
var siteUrl = "";

var currentDialog = null;
var dialogCLosedHandler = null;
function CloseDialog(result, data) {
    try {
        setTimeout(function () {
            currentDialog.dialog('close');
            //currentDialog.dialog('destroy');
            if (typeof (dialogCLosedHandler) != "undefined" && dialogCLosedHandler != null) {
                dialogCLosedHandler(result, data);
            }
        }, 100);
    } catch (ex) { }
}

function OpenDialog(iframeId, divId, url, width, height, title, closeEventHandler, async) {
    if (typeof (async) == "undefined") {
        async = true;
    }
    
    var resources_Close = "Close";
    currentDialog = $("#" + divId).dialog({
        autoOpen: false,
        width: 'auto',
        height: 'auto',
        maxHeight: height,
        maxWidth: width,
        modal: true,
        fluid: true,
        resizable: false,
        async: async,
        title: title,
        closeText: resources_Close,
        close: function (event, ui) {
            $("#" + iframeId).prop('src', '');
            if (typeof (closeEventHandler) != "undefined") {
                dialogCLosedHandler = closeEventHandler;
                closeEventHandler();
            }
            $(this).dialog('destroy');
        }
    });
    $("#" + iframeId).prop('src', siteUrl + url);
    currentDialog.dialog("open");
}

function fluidDialog() {
    var $visible = $(".ui-dialog:visible");
    // each open dialog
    $visible.each(function () {
        var $this = $(this);
        var dialog = $this.find(".ui-dialog-content").data("ui-dialog");
        // if fluid option == true
        if (dialog.options.fluid) {
            var wWidth = $(window).width();
            var wHeight = $(window).height();
            // check window width against dialog width
            if (wWidth < (parseInt(dialog.options.maxWidth) + 10)) {
                // keep dialog from filling entire screen
                $this.css("width", "calc(100% - 10px)");
                $this.css("height", "calc(100% - 10px)");
                $this.css("margin", "5px");
                $this.css("max-width", "auto");
                $this.css("max-height", "auto");
            } else {
                // fix maxWidth bug                
                $this.css("width", dialog.options.maxWidth + "px");
                $this.css("max-width", dialog.options.maxWidth + "px");
                $this.css("max-height", "auto");
                if (wHeight < (parseInt(dialog.options.maxHeight) + 10)) {
                    $this.css("height", "calc(100% - 10px)");
                    $this.css("margin", "5px 0px");
                } else {
                    $this.css("height", dialog.options.maxHeight + "px");
                    $this.css("margin", "0px");
                }
                $this.find("#DialogDiv").css("max-height", "auto");
            }
            //reposition dialog
            dialog.option("position", dialog.options.position);
        }
    });
}