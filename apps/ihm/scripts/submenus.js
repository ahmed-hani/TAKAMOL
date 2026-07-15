var vURL;
var myWidth = 0;
var myHeight = 0;
var active_count = "";

function doOnload() {
    checkSubMenus();
}

function checkIframeSize() {}

var menusLibrairy = {
    openMenu : function(url, target) {
        window.open(url, target);
    }
};

function doSubAction(count) {
    var menu_link = document.getElementById("menu_"+count);
    var icon_link = document.getElementById("icon_"+count);
    var active_menu_link = document.getElementById("menu_"+active_count);
    var active_icon_link = document.getElementById("icon_"+active_count);
    vURL = menu_link.getAttribute("csAction");
    if (vURL.indexOf('url:') != -1) {
        vURL = vURL.substring(4);
        if(vURL.indexOf("esci") != -1){
            removetargetSubMenu();
<if "${se.CSRFId}" != "">
            var idx  = vURL.indexOf( '?' );
            if(idx >= 0) { // vURL with a #
                var urlTmp = vURL.substring(0, idx); 
                urlTmp += "?CSRFId=${se.CSRFId}&"; 
                urlTmp += vURL.substring(idx+1, vURL.length); 
                vURL = urlTmp; 
            } 
            else { 
                vURL = vURL + "?CSRFId=${se.CSRFId}";
            }
</if>
            $("#targetSubMenu").attr("src",vURL);
        }
        else {
            removetargetSubMenuFrom();
            menusLibrairy.openMenu(vURL, "targetSubMenu");
        }
    } else if (vURL.indexOf('javascript:') != -1) {
        vURL = vURL.substring(11);
        eval(vURL);
    } else {
    }
    if (active_count && active_count != "") {
        $( active_icon_link ).css("backgroundColor", "#99999a");
        $( active_menu_link ).css("color", "");
    }
    $( icon_link ).css("backgroundColor", "#FFAB4C");
    $( menu_link ).css("color", "#FFAB4C");
    active_count = count;
}
function removetargetSubMenu() {
            var iframeParent = $("#targetSubMenu").parent();
            $("#targetSubMenu").remove();
            iframeParent.append("<iframe frameborder='0' src='' style='float: right; width: 83%; height: 100%;' border='1' framespacing='0' id='targetSubMenu' name='targetSubMenu'></iframe>");
}
function removetargetSubMenuFrom() {
    if ($("#targetSubMenu").attr('src') && $("#targetSubMenu").attr('src').indexOf('esci') != -1) {
        var iframeParent = $("#targetSubMenu").parent();
        $("#targetSubMenu").remove();
        iframeParent.append("<iframe frameborder='0' src='' style='float: right; width: 83%; height: 100%;' border='1' framespacing='0' id='targetSubMenu' name='targetSubMenu'></iframe>");
    }
}


function doHideMenu() {
    $("#mainTableContainer" ).fadeOut();
    
    $("#submenuContainer").animate({
        width : '2%'
    }, 300);
    $("#div_menulist").animate({
        width : '2%'
    }, 300, function() {
        // Animation complete.
        $("#targetSubMenu").animate({
            width : '98%'
        }, 300);
    });
    $("#icon_menuHide").fadeOut("fast", function() {
        $("#icon_menuShow").fadeIn();
    });
    $("#div_menulist").hide();
}

function doShowMenu() {
    $("#targetSubMenu").animate({
        width : '83%'
    }, 300, function() {
        // Animation complete.
        
        $("#mainTableContainer" ).fadeIn();
        $("#submenuContainer").css("width","17%");

        
        $("#div_menulist").animate({
            width : '100%'
        }, 300, function() {
            // Animation complete.
            var menuList = document.getElementById("div_menulist");
            if(menuList) {
                if(menuList.getElementsByTagName("li").length == 1) {
                    //doHideMenu();
                }else {
                    $("#div_menulist").fadeIn();
                }
            }
        });
        $("#icon_menuShow").fadeOut("fast", function() {
            $("#icon_menuHide").fadeIn();
        });
    });
}

function checkSubMenus() {
    var counter = 0;
    var menuList = document.getElementsByTagName("a");
    var firstMenu = document.getElementById("menu_0");
    if (menuList.length <= 1) {
        /* on tente de lancer l'action de l'unique sous-menu */
        var firstMenu_action = firstMenu.getAttribute('csAction');
        if (firstMenu_action != "") {
            /* on ne cache l'unique menu que s'il n'a pas de sous-menu */
            doHideMenu();
        }
    }
    var firstsub_haschildren = document.getElementById('sub_iframe_0');
    if(!firstsub_haschildren){
        doSubAction('0');
    }
    else {
        removetargetSubMenu();
    }
}

function setIframeSizeFromContent(iframeID) {
	var contentHeight = 0;
	if($("#"+iframeID).contents().find("body > table").length > 0){
		contentHeight = $("#"+iframeID).contents().find("body > table").height() + 5;
	}else{
		contentHeight = $("#"+iframeID).contents().find("body").height() + 5;
	}
	$("#"+iframeID).animate({
		height: contentHeight
		}, 400, function() {
			// Animation complete.
	});
}


var opened_submenu;
function openSubs(obj,count) {
    var ifr = document.getElementById("sub_iframe_" + count);
    var menu_link = document.getElementById("menu_" + count);
    var icon_link = document.getElementById("icon_" + count);
    var submenu_iframe = document.getElementById("sub_iframe_" + count);
    var ifrState = menu_link.getAttribute('csState');
    if(ifrState == "close"){
        submenu_iframe.style.display = "block";
        setIframeSizeFromContent("sub_iframe_" + count);
        menu_link.style.color = "#FFAB4C";
        menu_link.setAttribute('csState','open');
        if(icon_link){
            icon_link.classList.add("is-active");
        }
    }else{
		$("#sub_iframe_" + count).animate({
			height: 0
			}, 400, function() {
			submenu_iframe.style.display = "none";	
		});
        menu_link.style.color = "";
        menu_link.setAttribute('csState','close');
        if(icon_link){
            $(icon_link).removeClass("is-active");
        }
    }
}

function StyleActiveSubMenu(sState,obj) {
    if(sState == "unset"){
        obj.style.color = "#333333";
    }else{
        obj.style.color = "#FFAB4C";
    }
    
}
