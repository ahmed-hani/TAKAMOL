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

function GetQueryVariable(variable) {
    var query = window.location.search.substring(1);
    var vars = query.split("&");
    for (var i = 0; i < vars.length; i++) {
        var pair = vars[i].split("=");
        if (pair[0].toLowerCase() == variable.toLowerCase()) { return pair[1]; }
    }
    return "";
}

function GetMainParentWindow(currentWindow) {
    if (typeof (currentWindow) == "undefined") {
        currentWindow = window;
    }
    if (currentWindow.parent.location.href.toLowerCase().indexOf("eversuiteviewer.aspx") > -1) {
        return currentWindow.parent;
    }
    else {
        return GetMainParentWindow(currentWindow.parent);
    }
}

function CallWebMethod(url, data, onSucceess, onError, async) 
{
	$.ajax({
        type: "POST",
        url: url,
        async: async,
        data: data,
//        contentType: "application/json; charset=utf-8",
        dataType: "json",
        success: onSucceess,
        error: onError
    });
}

function TranslateDropDown(dropDownId) {
    $("#" + dropDownId + " option").each(function () {
        this.innerText = window[this.innerText];
    });
}

if (!String.prototype.format) {
    String.prototype.format = function () {
        var args = arguments;
        return this.replace(/{(\d+)}/g, function (match, number) {
            return typeof args[number] != 'undefined'
              ? args[number]
              : match
            ;
        });
    };
}

var isMobile = {
    Android: function () {
        return navigator.userAgent.match(/Android/i);
    },
    BlackBerry: function () {
        return navigator.userAgent.match(/BlackBerry/i);
    },
    iOS: function () {
        return navigator.userAgent.match(/iPhone|iPad|iPod/i);
    },
    Opera: function () {
        return navigator.userAgent.match(/Opera Mini/i);
    },
    Windows: function () {
        return navigator.userAgent.match(/IEMobile/i);
    },
    any: function () {
        return (isMobile.Android() || isMobile.BlackBerry() || isMobile.iOS() || isMobile.Opera() || isMobile.Windows());
    }
};