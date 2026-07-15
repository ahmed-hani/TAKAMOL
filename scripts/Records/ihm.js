/* Global */
function ManageScreen(service, id) {
    divHeightManage(service);
    divPaddingManage();
    hideShowToolbars(id);
    SetupInfoSysFrame();
}

/* InfoSystem iframe height */
function SetupInfoSysFrame() {
    var winH;
    if (parseInt(navigator.appVersion) > 3) {
        if (navigator.appName == "Netscape") {
            winH = window.innerHeight;
        }
        if (navigator.appName.indexOf("Microsoft") != -1) {
            winH = document.body.offsetHeight;
        }
    }

    var iframeSize = 0;
    if (winH > 60) {
        iframeSize = (winH) * 1 - 100;
    }
    var sysFrame = document.getElementById("IS_ifrm");
    if (sysFrame && iframeSize > 1) {
        sysFrame.style.height = iframeSize;
    }
}

/* Scrollbar and div height management */

function divHeightManage(service) {
    var toolsHeight;
    var dHeight = document.body.clientHeight;

    var hList = document.getElementById("maindiv_list");
    var hDiv = document.getElementById("maindiv_record");
    var hSys = document.getElementById("maindiv_sysinfo");
    var hFrame = 0;

    if (hList) {
        /* gIdents */
        if (document.all) {
            // IE
            if (service == "MMS") {
                document.getElementById("RecordSet.RS1").style.width = "100%";
            }
            hFrame = 60;
            toolsHeight = 68;
        } else {
            // FF
            if (service == "MMS") {
                document.getElementById("RecordSet.RS1").style.width = "100%";
                hFrame = 42;
            } else {
                hFrame = 24;
            }
            toolsHeight = 80;
        }
        if ((dHeight) * 1 - (toolsHeight) * 1 > 1) {
            hList.style.height = (dHeight) * 1 - (toolsHeight) * 1 - (hFrame)
                    * 1;
        }
    } else {
        /* gRecord, genUpdate, genInsert */
        if (document.all) {
            toolsHeight = 98;
        } else {
            toolsHeight = 73;
        }
        checkTabs();
    }

    if (hDiv && (dHeight) * 1 - (toolsHeight) * 1 > 1) {
        hDiv.style.height = (dHeight) * 1 - (toolsHeight) * 1;
    }
    if (hSys && (dHeight) * 1 - (toolsHeight) * 1 > 1) {
        hSys.style.height = (dHeight) * 1 - (toolsHeight) * 1;
    }
}

/* Hide Tabs if there's only one */

function checkTabs() {
    var tabCount = 0;
    var tdList = document.getElementsByTagName("td");

    for (var i = 0; i < tdList.length; i++) {
        var tdID = tdList[i].getAttribute("id");
        if (tdID) {
            if (tdID.indexOf("tab_") != -1) {
                tabCount = tabCount + 1;
            }
        }
    }
    if (tabCount <= 3) {
        if (tabCount > 0) {
            document.getElementById("tab_1").style.display = "none";
        }
        var thList = document.getElementsByTagName("th");
        for (var j = 0; j < thList.length; j++) {
            thList[j].style.display = "none";
        }
    }
}

/* Manage padding depending on how many fields shown */

function divPaddingManage() {
    var divList = document.getElementsByTagName("div");
    var visibleFieldCount = 0;
    var padding;
    /* count how many fields are visible */
    for (i = 0; i < divList.length; i++) {
        if (divList[i].className.indexOf("div_") != -1) {
            visibleFieldCount = visibleFieldCount + 1;
        }
    }
    /* set padding */
    if (visibleFieldCount < 10) {
        padding = 5;
    } else if (visibleFieldCount > 10 && visibleFieldCount < 24) {
        padding = 3;
    } else if (visibleFieldCount > 24) {
        padding = 0;
    }
    for (i = 0; i < divList.length; i++) {
        if (divList[i].className.indexOf("div_") != -1) {
            try {
                divList[i].style.padding = padding;
            } catch (e) {
            }
        }
    }
}

/* Show includes toolbars that are not empty */

function hideShowToolbars(id) {
    // Workflow

    if (id) {
        id += ".";
    } else {
        id = "";
    }
    var div6 = document.getElementById(id + "TB6");
    if (div6) {
        var divCount = 0;
        for (var i = 0; i < div6.childNodes.length; i++) {
            if (div6.childNodes[i].nodeName == "DIV") {
                divCount += 1;
            }
            if (divCount == 2) {
                var innerDIV = div6.childNodes[i];
                break;
            }
        }
        var div6_content = innerDIV.innerHTML;
        if (div6_content.indexOf("tdProcessInstances") != -1 || 
                div6_content.indexOf("tdTasks") != -1 || 
                div6_content.indexOf("cfsStatsDoc") != -1 ||
                div6_content.indexOf("cfsViewTasks") != -1) {
            document.getElementById(id + "TB6").style.display = "block";
        }
    }

    // Views & forms
    var div8 = document.getElementById(id + "TB8");
    if (div8) {
        var divCount = 0;
        for (var j = 0; j < div8.childNodes.length; j++) {
            if (div8.childNodes[j].nodeName == "DIV") {
                divCount += 1;
            }
            if (divCount == 2) {
                var innerDIV = div8.childNodes[j];
                break;
            }
        }
        var div8_content = innerDIV.innerHTML;
    }

}