//Tabulations management
var bInfoSystem = false;
var bHDSSystem = false;
function showInfoSystem() {
 
    if (!bInfoSystem) {
        if (document.forms.IS_frm.ProfileURI.value == "") {
            document.forms.IS_frm.ProfileURI.value = getRecord()
                    .getProfileURI();
        }
        document.forms.IS_frm.submit();
        bInfoSystem = true;
    }
    var ISifr = document.getElementById('IS_ifrm');
    if (ISifr) {
        ISifr.style.display = '';
    }
    hideHDSSystem();
    hideAnnot();
}

function showHDSSystem() {
     if (!bHDSSystem) {
    	 
        document.forms.HDS_frm.submit();
        bHDSSystem = true;
    }
    var HDSifr = document.getElementById('HDS_ifrm');
    if (HDSifr) {
    	HDSifr.style.display = '';
    }
    hideInfoSystem();
    hideAnnot();
}

function hideInfoSystem() {
     var ISifr = document.getElementById('IS_ifrm');
    if (ISifr) {
        ISifr.style.display = 'none';
    }
     showAnnot();
}

function hideHDSSystem() {
    var HDSifr = document.getElementById('HDS_ifrm');
    if (HDSifr) {
    	HDSifr.style.display = 'none';
    }
     showAnnot();
}
function hideAnnot() {
    var annotContainer = document.getElementById('annotationContainer');
    if (annotContainer) {
        annotContainer.style.display = 'none';
    }
}
function showAnnot() {
    var annotContainer = document.getElementById('annotationContainer');
    if (annotContainer) {
        annotContainer.style.display = 'block';
    }
}
function selectFieldsGroupInfoSystem(groupIndex, groupId) {
	hideHDSSystem();
    hideInfoSystem();
    selectFieldsGroup(groupIndex, groupId);
}
function selectFieldsGroup(groupIndex, groupId) {
    if (groupId) {
        groupId = "_" + groupId;
    } else {
        var rcd = getRecord();
        if (rcd) {
            groupId = "_" + rcd.getSimpleId();
        } else {
            groupId = "_R1";
        }
    }

    var divTabs = document.getElementById("divTabs" + groupId);

    var tablist = divTabs.getElementsByTagName("DIV");
    // unselect all tabs
    for (i = 0; i < tablist.length; i++) {
        var divID = tablist[i].id;
        if (divID.indexOf("corner") != -1) {
            tablist[i].className = "tabs_corner_off_off";
        } else {
            tablist[i].className = "tabs_center";
        }
    }
    // clear link style
    var linkList = divTabs.getElementsByTagName("A");
    for (i = 0; i < linkList.length; i++) {
        linkList[i].className = "tab_link_inactive";
        if ("${se.language}" == "AR") {
            linkList[i].className = "tab_link_inactive_rtl";
        }
    }

    var table = document.getElementById("fieldsTable" + groupId);

    if (table) {
        for (var i = 0; i < table.tBodies.length; i++) {
            var tbody = table.tBodies[i];
            var tbodyID = tbody.id;
            // Annotations exception
            if (tbodyID) {
                // unselect all tabs
                tab = document.getElementById("tab" + groupId + "_" + (i + 1));
                if (tab) {
                    tab.className = "tabs_center";
                }
                // display the current fields group
                var display = 'none'
                var tbody = table.tBodies[i];
                if (groupIndex == '0'
                        || tbodyID == "fieldsGroup" + groupId + "_"
                                + groupIndex) {
                    display = '';
                }
                tbody.style.display = display;
            }
        }
    }
    // select the current tab
    var selectedTab = document.getElementById("tab" + groupId + "_"
            + groupIndex);

    // management of corners, right and left, and href links
    if (groupIndex != 0) {
        var tabCorner = document.getElementById("tab_corner" + groupId + "_"
                + groupIndex);
        if (tabCorner) {
            tabCorner.className = "tabs_corner_off_on";
        }
    }
    var cornerID = (groupIndex) * 1 + 1;

    var textlink = document.getElementById("tab_link" + groupId + "_"
            + groupIndex);
    textlink.className = "tab_link_active";
    if ("${se.language}" == "AR") {
        textlink.className = "tab_link_active_rtl";
    }
    var tabCorner = document.getElementById("tab_corner" + groupId + "_"
            + cornerID);
    if (tabCorner) {
        tabCorner.className = "tabs_corner_on_off";
    }

    if (selectedTab) {
        selectedTab.className = "tabs_active";
        if ("${se.language}" == "AR") {
            selectedTab.style.styleFloat = "right";
            selectedTab.style.cssFloat = "right";
        }
    }

    if (table) {
        var tablength = table.tBodies.length;
        var ISTbody = document.getElementById("fieldsGroup" + groupId + "_"
                + tablength);
        if (ISTbody && groupIndex != tablength
                && ISTbody.getAttribute('name') == 'SystemInformations') {
            ISTbody.style.display = "none";
        }
    }

}

function checkTabs() {
    var tabsCount = document.getElementById('tabs').getElementsByTagName('TD').length;
    if (tabsCount == 1) {
        document.getElementById('divTabs').style.display = "none";
    }
}