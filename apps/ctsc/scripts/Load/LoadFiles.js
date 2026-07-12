function loadjscssfile(filename, filetype){
    if (filetype=="js"){ //if filename is a external JavaScript file
        var fileref=document.createElement('script')
        fileref.setAttribute("type","text/javascript")
        fileref.setAttribute("src", filename)
    }
    else if (filetype=="css"){ //if filename is an external CSS file
        var fileref=document.createElement("link")
        fileref.setAttribute("rel", "stylesheet")
        fileref.setAttribute("type", "text/css")
        fileref.setAttribute("href", filename)
    }
    if (typeof fileref!="undefined")
        document.getElementsByTagName("head")[0].appendChild(fileref)
}
 
loadjscssfile("apps/ctsc/scripts/jquery-2.1.1.min.js", "js");
loadjscssfile("apps/ctsc/scripts/jquery-ui.js", "js");
loadjscssfile("apps/ctsc/scripts/Calendar/jquery.plugin.js", "js");
loadjscssfile("apps/ctsc/scripts/Calendar/jquery.calendars.all.js", "js");
loadjscssfile("apps/ctsc/scripts/Calendar/jquery.calendars-ar.js", "js");
//loadjscssfile("apps/ctsc/scripts/Dictionary/Dictionary.js", "js");
loadjscssfile("apps/ctsc/scripts/Common.js", "js");
loadjscssfile("apps/ctsc/scripts/Calendar/jquery.calendars.picker.js", "js");
loadjscssfile("apps/ctsc/scripts/Calendar/jquery.calendars.islamic.js", "js");
loadjscssfile("apps/ctsc/scripts/Calendar/jquery.calendars.islamic-ar.js", "js");
loadjscssfile("apps/ctsc/css/CTS.css", "css");

function fillHiddenValues()
{
	var calendarLanguage = 'en';    
	var calendarType = 'gregorian';  
	
	document.getElementById("ActionsUrlHidden").value = 'CTSC?C=';
	document.getElementById("TokenHidden").value = "${se.ctsUserId}";
	document.getElementById("DocumentIdHidden").value = GetQueryString('DocumentId');
	document.getElementById("DocumentCatgeoryHidden").value = GetQueryString('DocumentCategoryId');
	document.getElementById("StatusIdHidden").value = GetQueryString('StatusId');
	document.getElementById("TransferIdHidden").value = GetQueryString('TransferId');
}