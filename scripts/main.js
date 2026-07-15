function desactivateStartPage(){
	var Msg = confirm("${tr.WarningFirstMenuReplaceLaunchPage}");
	if(Msg == true){
		setAppStartCookie("false","365000");
		if (window.parent.location.href.indexOf("ApplicationPlace")<0) {
			window.open("GlobalMenu?Template=apps/ihm/templates/frameset.htm&AppName=" + getAppName(),"_top");
		}
		else {
			$("#desactivateStartPageButton").attr({
				src:"images/admin/button_on.gif",
				onMouseOver:"",
				onMouseOut:""
			});
		}
	}
}

function getAppName() {
	return $("body").attr("csAppName");
}



function loadPage(){
    var appname = getAppName();

    var menuname = "";
    var menuaction = "";
    var vTitle = null;
    var strURL=  "UserMenus?Menus='" + appname + "_MENU1'";
    var xmlHttp = XmlHttp.create();
    xmlHttp.open("POST", strURL, false);
    xmlHttp.send(null);
    var doc = xmlHttp.responseXML;
    if (doc.documentElement) {
        var elts = doc.getElementsByTagName("NAME");
        if (elts.length >0) {
            if (elts.item(0).firstChild) {
                menuname = elts.item(0).firstChild.nodeValue;
            }
        }

        elts = doc.getElementsByTagName("ACTION");
        if (elts.item(0).firstChild) {
            menuaction = elts.item(0).firstChild.nodeValue;
        }
    }


/*
	if( readAppStartCookie() == 'false' ){
		var vTarget = window.parent.frames[2];
		var i = 1;
		var vItem = null;
		var menuPrefix = getAppName() + "_MENU";
		while ((vItem == null) && (i < 9)) {
			vItem = vTarget.document.getElementById(menuPrefix+i);
			i++;
		}

		if (menuaction == "") {
			window.open('UserMenus?Template=/apps/ihm/templates/submenus.htm&ParentMenu=' +menuname + '&AppName='+ appname ,'content');
			vTarget.buttonAction('over', vItem);
			vTarget.buttonAction('click', vItem);
		}
		else {
			vTarget.doAction(vItem);
			vTarget.buttonAction('over', vItem);
			vTarget.buttonAction('click', vItem);
		}
	}
	else{
		document.getElementById('WelcomePageTable').style.display = "block";
	}
	*/
    document.getElementById('WelcomePageTable').style.display = "block";
}

function setAppStartCookie(valeur,jours) {
/*
	var expDate = new Date();
	expDate.setTime(expDate.getTime() + (jours * 24 * 3600 * 1000));
	document.cookie = getAppName() + "_Start" + "=" + escape(valeur)
	+ ";expires=" + expDate.toGMTString();
*/
}

function readAppStartCookie() {
    /*
	var nameEQ = getAppName() + "_Start" + "=";
	var ca = document.cookie.split(';');
	for(var i=0;i < ca.length;i++) {
		var c = ca[i];
		while (c.charAt(0)==' ') c = c.substring(1,c.length);
		if (c.indexOf(nameEQ) == 0) return c.substring(nameEQ.length,c.length);
	}
	return null;
	*/
}

function readPage(page){
    var is_clickable = document.getElementById("button"+page).className;
    if (is_clickable == "inactive"){
        var pageList = document.getElementById("divText_pages").getElementsByTagName("div");
        var buttonList = document.getElementById("pagination_buttons").getElementsByTagName("input");
        for( var i=0 ; i<pageList.length ; i++){
            pageList[i].style.display = "none";
        }
        for( var j=0 ; j<buttonList.length ; j++){
            buttonList[j].className = "inactive";
        }
        $("#divText_page"+page).fadeIn();
        $("#button"+page).removeClass("inactive").addClass("active");
    }
}