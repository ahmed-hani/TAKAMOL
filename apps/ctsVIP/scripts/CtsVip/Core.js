﻿var showPage = "ShowPage?Template=apps/ctsVIP/templates/";
var CtsWebUrl = "ShowPage?Template=apps/ctsc/templates/";

//$("#LanguageHidden").val(getQuerystring('Lang'));
var varsTitle = [];
$(document).ready(function () {
	var fileref=document.createElement('script');
	fileref.setAttribute("type","text/javascript");
    if ($("#LanguageHidden").val() == "AR") {
    	//alert("AR")
    	fileref.setAttribute("src", "apps/ctsVIP/scripts/Resources/Resources-Ar.js");
        $("#VipCSS").attr("href", "apps/ctsVIP/css/EverteamTheme/Vip-Ar.css");

    }
    else {
    	//alert("EN")
        $("#VipCSS").attr("href", "apps/ctsVIP/css/EverteamTheme/Vip.css");
        fileref.setAttribute("src", "apps/ctsVIP/scripts/Resources/Resources-En.js");
    }
    
    var $dialogDiv = $("<div id='DialogDiv' style='display: none; z-index: 99999;'><iframe id='DialogIframe' style='width: 100%; height: 100%; border: 0px;'></iframe></div>");
    //var $dialogDiv = $("<div id='DialogDiv' class='DialogContainer hidden'><iframe id='DialogIframe'></iframe></div>");
    //var $myOverlay = $("<div id='myOverlay'></div>");
    $("body").append($dialogDiv);
    // $("body").append($myOverlay);
    $("head").append(fileref);
    
    
    varsTitle=[{ title: resources_TextFormat },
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
    
    
    Translate();
	 calendarType = 'gregorian';
     calendarLanguage = $("#LanguageHidden").val();
     currentUserName = $("#UserHidden").val();
    // alert(currentUserName);
 	// $("#lblUsername").text(currentUserName.replace("null",""));
    $("#lblUsername").text(currentUserName);

    InitializeDatePicker(calendarType, calendarLanguage);


});
    
if (!String.prototype.endsWith) {
    String.prototype.endsWith = function (pattern) {
        var d = this.length - pattern.length;
        return d >= 0 && this.lastIndexOf(pattern) === d;
    };
}

function SaveLanguage(){
	var fileref=document.createElement('script');
	fileref.setAttribute("type","text/javascript");
	var lang='EN';
	

    if ($("#LanguageHidden").val()== 'EN')
    	{
    	$("#LanguageHidden").val("AR");
    	lang='AR';
    	}
    else{
    	$("#LanguageHidden").val("EN");
    	lang='EN';
    	}
	var user =$("#UserCodeHidden").val();
    var data = { language: lang, loginName: user };
    $.ajax({
        url: "CoreMng?Category=User&Action=SetLanguage&UserCode="+user+"&UserLanguage="+lang,
        data:data
    }).then(function () {}).fail(function () {});
    
    	 $.ajax({
    	        url: document.getElementById('ActionsUrlHidden').value + 'setLanguage&token=' + document.getElementById('TokenHidden').value+'&Lang='+lang
    	    })
    	    .then(function() {
    	    			location.reload();
    	    		});
	if (typeof fileref!="undefined")
		document.getElementsByTagName("head")[0].appendChild(fileref);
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

var currentDialog = null;
function CloseDialog(result, data) {
    try {
        setTimeout(function () {
            currentDialog.dialog('close');
            if (typeof (data) != "undefined") {
                dialogCLosedHandler(result, data);
            }
        }, 100);
        // currentDialog.dialog('destroy');
    } catch (ex) { }
}

function OpenDialog(iframeId, divId, url, width, height, title, resizable, closeEventHandler, draggable) {
	hideShowIframIeIssue("true");
    currentDialog = $("#" + divId).dialog({
        autoOpen: false,
        height: height,
        width: width,
        modal: true,
        draggable: false,
        //fluid: true,
        resizable: resizable,
        title: title,
        close: function (event, ui) {
            $("#" + iframeId).prop('src', '');
            if (typeof (closeEventHandler) != "undefined") {
                dialogCLosedHandler = closeEventHandler;
                closeEventHandler();
            }
            $(this).dialog('destroy');
        }
    });
    $("#" + iframeId).prop('src',url);
    currentDialog.dialog("open");
}


function CallWebMethod(url, data, onSuccess, onError) {
    $.ajax({
        type: "POST",
        url: url,
        data: JSON.parse(data),
        dataType: "json",
        processData: true,
        success: onSuccess,
        error: onError
    });
}

function CallWebMethodSync(url, data, onSuccess, onError) {
    $.ajax({
        type: "POST",
        url: url,
        data: data,
        contentType: "application/json; charset=utf-8",
        dataType: "json",
        async: false,
        success: onSuccess,
        error: onError
    });
}

function ResizeDialog(newWidth, newHeight) {
    try {
        if (typeof (newWidth) != "undefined" && typeof (newHeight) != "undefined") {
            currentDialog.dialog("option", "width", newWidth);
            currentDialog.dialog("option", "height", newHeight);
        }
    }
    catch (e) { }
}

function Redirect(url) {
    window.location.href = url;
}

function GetMainParentWindow(currentWindow) {
    if (typeof (currentWindow) == "undefined") {
        currentWindow = window;
    }
    var CurrWin=currentWindow.parent.location.href.toLowerCase();
    if (CurrWin.indexOf("main.html") > -1 || CurrWin.indexOf("ctsvip") > -1 ) {
        return currentWindow.parent;
    }
    else {
        return GetMainParentWindow(currentWindow.parent);
    }
}

function resizeIframe(obj) {
    obj.style.height = 0;
    obj.style.height = obj.contentWindow.document.body.scrollHeight + 'px';
    //$(obj).style.height = $(obj).contentWindow.document.body.scrollHeight + 'px';
}

//window.onresize = function (event) {
//    resizeIframe(document.getElementById("MainIframe"));
//};

function ReloadMainPage(refreshParent, language) {
    //Alert(resources_SuccessfullySaved);
    if (RefreshParent == 'True') {
        var locationPath = GetMainParentWindow(window).location.href;
        locationPath = locationPath.replace("language=" + getQuerystring("language", ""), "language=" + language.toLowerCase());
        GetMainParentWindow(window).location.href = locationPath;
    }
}



function ScomboboxRelativeToParent(ComboItem) {
    $(".scombobox").scombobox('close');
    var scomboboxWidth = ComboItem[0].clientWidth;
    var scomboboxOffset = $(ComboItem).offset();
    $(ComboItem).find("div.scombobox-list").css("width", scomboboxWidth);

    if (($(ComboItem).closest('form')[0].clientHeight - ($(ComboItem).offset().top + $(ComboItem)[0].clientHeight)) > $(ComboItem).children("div.scombobox-list").height()) {
        $(ComboItem).find("div.scombobox-list").css("top", scomboboxOffset.top + 33);
        $(ComboItem).find("div.scombobox-list").css("bottom", "auto");
    }
    else {
        $(ComboItem).find("div.scombobox-list").css("bottom", $(ComboItem).closest('form')[0].clientHeight - $(ComboItem).offset().top);
        $(ComboItem).find("div.scombobox-list").css("top", "auto");
    }
}

function LoadViewer() {  
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetOriginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + getQuerystring('documentId') + '&loadContent=false',
        cache: false
    }).then(function (data) { 
        if (data.ItemId != undefined) {
            RefreshViewer(data.ItemId, data.ListId );
        }
    });
}

function RefreshViewer(itemId, listId) {
    ShowMask();
    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';
    var params = JSON.stringify({
        documentId: getQuerystring('documentId')
    });

    CallWebMethod(getDocUrl, params, function (result) { 
        var viewMode = '';
        if ( getQuerystring('ViewMode') == 'True') {
            viewMode = 'view';
        }
        //"&language=Ar-Sa"
        var barcode = '';
        var captionAbove = '';
        var captionBelow = '';/*
        if (result.GetDocumentByIdResult.ViewerCaptionAbove != 'null') {
            captionAbove = result.ViewerCaptionAbove;
        }

        if (result.GetDocumentByIdResult.ViewerCaptionBelow != 'null') {
            captionBelow = result.GetDocumentByIdResult.ViewerCaptionBelow;
        }

        if (result.GetDocumentByIdResult.ReferenceNumber != 'null') {
            barcode = result.GetDocumentByIdResult.ReferenceNumber;
        }*/

//        var viewerUrl = $('#ViewerUrlHidden').val() + '&ItemId=' + itemId + '&ListId=' + listId + '&barcodeItemId=' + document.getElementById('DocumentIdHidden').value + '&viewerMode=' + viewMode + '&language=EN&BarcodeText=' + barcode + '&CaptionBelowText=' + captionBelow + '&CaptionAboveText=' + captionAbove;

       // $(".DocumentMainPageRightPanel").find("iframe")[0].src = viewerUrl;
      //  $(".DocumentMainPageRightPanel").find("iframe")[0].src = "http://ajdlap:8080/es/apps/Viewer/files/vwr/Viewr.html&id=";
        
        if(itemId!=undefined){
        	var ReNbr = "12BB56789AA";
        	if(getQuerystring('ReferenceNumber')!="" && getQuerystring('ReferenceNumber')!="undefined" && getQuerystring('ReferenceNumber')!=null)
        		ReNbr = getQuerystring('ReferenceNumber');
        	document.getElementById("viewerIframe").src = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&id=getdocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr;
//        	$("#viewerIframe").show();
//        	alert($("#viewerIframe").toSource());
        	//        	$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&id=getdocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr;
        	HideMask();
        }
    }, function (error) {
    });

  }

function RefreshViewerFn(itemId, listId,referenceNumber, openViewer,actionViewer) {
    ShowMask();
    var getDocUrl = document.getElementById("ActionsUrlHidden").value + 'GetDocumentById';
    var params = JSON.stringify({
        documentId: $("#documentId").val()
    });

    CallWebMethod(getDocUrl, params, function (result) {
        var viewMode = '';
        if ( getQuerystring('ViewMode') == 'True') {
            viewMode = 'view';
        }
        var barcode = '';
        var captionAbove = '';
        var captionBelow = '';
        
        if(itemId!=undefined){
        	var ReNbr = "12BB56789AA";
        	if(getQuerystring('ReferenceNumber')!="" && getQuerystring('ReferenceNumber')!="undefined" && getQuerystring('ReferenceNumber')!=null)
        		ReNbr = getQuerystring('ReferenceNumber');
        	 //JMS -- add Reference Number in register event
        	if(openViewer || haveAnnotation(itemId)){
        		var fromVIP = '';
//        		if(actionViewer == 'checkOut')
//    			{
//        			var fromVIP = '&fromVIP=1';
//    			}else{
//    				var fromVIP = '&ViewMode=true';
//    			}
        	//	document.getElementById("viewerIframe").src = "ShowPage?Template=apps/viewerc/templates/EverSuiteViewer.html&UseFM=yes&id=getdocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr+fromVIP;
        	}
        	else{
        	//	document.getElementById("viewerIframe").src = "AisManager?Action=ViewDoc&Location=getDocs:///DocMapCSDOCS.dPortal/"+itemId+"&RefNbr="+ReNbr;
        	}
        	
        	
        	var mode="Inbox";//GetQueryString('mode');
        	var UserToken="${se.usercode}";
        	var Language=$('#LanguageHidden').val().toLowerCase();
        
        	
        	document.getElementById("viewerIframe").src= "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+itemId+"&AttachmentId="+listId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + $("#documentId").val()+"&comingFrom='VIPViewer'";
        	
        	
        	
            HideMask();
        }
    }, function (error) {
    });

  }


function openPDFViewer(newitemId,attachmenttId,pageIdd)
{
	var mode="Inbox";//GetQueryString('mode');
	var UserToken="${se.usercode}";
	var Language=$('#LanguageHidden').val().toLowerCase();
	
	
	//$(".DocumentMainPageRightPanel").find("iframe")[0].src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+newitemId+"&AttachmentId="+attachmenttId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + GetQueryString('DocumentId')+"#page="+pageIdd;

	
	document.getElementById("viewerIframe").src = "ShowPage?Template=/apps/pdfjs/web/VIPViewer.html&UseFM=yes&itemId="+newitemId+"&AttachmentId="+attachmenttId+"&UserToken="+UserToken+"&Language="+Language+"&documentMode='"+mode+"'" + '&folderId=' + $("#documentId").val()+"#page="+pageIdd+"&comingFrom='VIPViewer'";


}

function haveAnnotation(docId){
	var count = 0;
	var select1 = "select count(1) as annotCount from CSVIEWER_ANNOTS where docuri = 'getdocs:///DocMapCSDOCS.dPortal/"+docId+"'";
	$.ajax({
		url: "GetRecords",
		dataType: "xml",
		data:{
			 DBName: 'dPortal'
			,TableName: 'CSVIEWER_ANNOTS'
			,command: select1
			,CharSet:"UTF-8"
		},
		cache: false ,
		async:   false,
		contentType: "application/xml; charset=utf-8" ,
		success: function( xmlResponse ) {
			var Counts = $(xmlResponse).find('record');
			var c = $(Counts[0]);
			count = c.children('annotCount').text();
		}
	});
	if(count>0)
		return true;
	else
		return false;
}


function WhereStatement() {
    //Reference Number
	 var documentCondition = '';
	  var transferCondition = '';
	 var where = '';
	 
	  
	    var referenceNumber = $('#ReferenceNumberInput').val().trim();
	
	    if (referenceNumber != '' ) {
		
			documentCondition = "  REFERENCE_NUMBER = '" + referenceNumber + "'";
	    }
	 
	  var subject = $('#SubjectInput').val().trim();
	    if (subject != '') {
	        if (documentCondition != '') {
	            documentCondition += " and  LOWER(LABEL) like LOWER('%" + subject + "%')";
	        } else {
	            documentCondition = "LOWER(LABEL) like LOWER('%" + subject + "%')";
	        }
	    }
	 
	    if ($('#CategoryInput').select2().val() != null && $('#CategoryInput').select2().val().trim() != '' && $('#CategoryInput').select2().val() != '0') {
	    	
	    	var categoryType = '5';
	    	if($('#CategoryInput').select2().val() == '1')
	    		categoryType = 'Incoming';
	    	else if($('#CategoryInput').select2().val() == '2')
	    			categoryType = 'Internal';
	    	else if($('#CategoryInput').select2().val() == '3')
	    		categoryType = 'Outgoing';
	    	
	        if (documentCondition != '') {
	            documentCondition += " and  TYPE ='" + categoryType + "'";
	        } else {
	            documentCondition = "TYPE ='" + categoryType + "'";
	        }
	    }
	 

	    if ($("#cmbFromTransferInt").val() != null  && $("#cmbFromTransferInt").val() != '' && $("#cmbFromTransferInt").val() != 'null' && $("#cmbFromTransferInt").val() != '0')
	    {
	    	
	    	if (transferCondition != '') {
	    		
	    		transferCondition+= " and transfer_from_dept "; 
	    	}
	    	else
			{
	    	transferCondition = " transfer_from_dept ";
			}
	    		
	    	
	    	
	    		
	    		transferCondition+=" = '"+$("#cmbFromTransferInt").val()+"' ";
	    		
	    		
	    	
	    	
	    	
	    	
	    }
	    
	    if ($("#cmbToTransferInt").val() != null  && $("#cmbToTransferInt").val() != '' && $("#cmbToTransferInt").val() != 'null' && $("#cmbToTransferInt").val() != '0')
	    {
	    	
	    	
	    	
	         if (transferCondition != '') {
	    		
	    		transferCondition+= " and transfer_to_dept "; 
	    	}
	    	else
			{
	    	transferCondition = " transfer_to_dept ";
			}



	   
		
		transferCondition+=" = '"+$("#cmbToTransferInt").val()+"' ";
		
		
	





	    }
	    
	    
	    
	
    //convert(date,{0})=convert(date,'{1}')
    var fromDateCompare = null;
    if ($('#FromDateInput').val() != '') {
        var gregorianDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#FromDateInput").val().split("/")[2], $("#FromDateInput").val().split("/")[1], $("#FromDateInput").val().split("/")[0])
            fromDateCompare = gregorianDate;
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
        //and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'"+fromDateString+"',103)  AND convert(Datetime,'"+toDateString+"' ,103) 
//        if (where != '') {
//            where += " and TO_CHAR(TO_DATE(REGISTERED_DATE,'DD/MM/YYYY'),'DD/MM/YYYY') >= TO_CHAR(TO_DATE('" + gregorianDate + "','DD/MM/YYYY'),'DD/MM/YYYY')";
//        } else {
//            where = "TO_CHAR(TO_DATE(REGISTERED_DATE,'DD/MM/YYYY'),'DD/MM/YYYY') >= TO_CHAR(TO_DATE('" + gregorianDate + "','DD/MM/YYYY'),'DD/MM/YYYY')";
//        }
        
        if (documentCondition != '') {
        	documentCondition += " and to_date(registered_date, 'dd/MM/YYYY') >= to_date('"+$("#FromDateInput").val()+"', 'dd/MM/YYYY') ";
        } else {
        	documentCondition = " to_date(registered_date, 'dd/MM/YYYY') >= to_date('"+$("#FromDateInput").val()+"', 'dd/MM/YYYY') ";
        }
    }
    if ($('#ToDateInput').val() != '') {
        var gregorianDate = null;
        try {
            gregorianDate = convertDates(calendarType, 'gregorian', $("#ToDateInput").val().split("/")[2], $("#ToDateInput").val().split("/")[1], $("#ToDateInput").val().split("/")[0])

            if (gregorianDate < fromDateCompare) {
                Alert(resources_FromDateLessThanToDate);
                return false;
            }
        } catch (e) {
            Alert(resources_InvalidDateFormat);
            return false;
        }
//        if (where != '') {
//            where += " and TO_CHAR(TO_DATE(REGISTERED_DATE,'DD/MM/YYYY'),'DD/MM/YYYY') <= TO_CHAR(TO_DATE('" + gregorianDate + "','DD/MM/YYYY'),'DD/MM/YYYY')";
//        } else {
//            where = "TO_CHAR(TO_DATE(REGISTERED_DATE,'DD/MM/YYYY'),'DD/MM/YYYY') >= TO_CHAR(TO_DATE('" + gregorianDate + "','DD/MM/YYYY'),'DD/MM/YYYY')";
//        }
        
        /*if (documentCondition != '') {
        	documentCondition += " and convert(Datetime,REGISTERED_DATE,103) <= convert(Datetime,'"+$("#ToDateInput").val()+"',103)";
        } else {
        	documentCondition = " convert(Datetime,REGISTERED_DATE,103) >= convert(Datetime,'"+$("#ToDateInput").val()+"',103)";
        }*/
        if (documentCondition != '') {
        	documentCondition += " and to_date(registered_date, 'dd/MM/YYYY') <= to_date('"+$("#ToDateInput").val()+"', 'dd/MM/YYYY') ";
        } else {
        	documentCondition = " to_date(registered_date, 'dd/MM/YYYY') <= to_date('"+$("#ToDateInput").val()+"', 'dd/MM/YYYY') ";
        }
    }
    if(transferCondition != '')
    {
    	if (documentCondition != '') {
        	documentCondition += " and folder_id in (select folder_id from cts_transfer where "+transferCondition+")";
        } else {
        	documentCondition = " folder_id in (select folder_id from cts_transfer where "+transferCondition+")";
        }
    }
   console.log(documentCondition);
    return documentCondition;
}

function LoadReportIframe(IframeSrc) {
    document.getElementById("ReportIframe").src = window.location.href.substring(0, window.location.href.indexOf("Templates")) + IframeSrc;
}

//Functions Related to the Dates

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

        var minDateVal = (yesterday.getDate()) + "/" + (yesterday.getMonth() + 1) + "/" + yesterday.getFullYear();

        $(".calendarPicker").calendarsPicker({ calendar: cal, minDate: convertDates('gregorian', calendarType, yesterday.getFullYear(), yesterday.getMonth() + 1, yesterday.getDate()), dateFormat: 'dd/mm/yyyy' });
    } else {
        $(".calendarPicker").calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy' });
    }
}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function convertDate(inputFormat) {
    function pad(s) { return (s < 10) ? '0' + s : s; }
    var d = new Date(inputFormat);
    return [pad(d.getDate()), pad(d.getMonth() + 1), d.getFullYear()].join('/');
};

function getDate(number) {
	return number.replace(/-/g,"/").substring(0,10);
//    var d = parseInt(number.substring(6, number.length - 2));
//    return convertDate(new Date(d));
	};

function convertDates(fromCalendarType, toCalendareType, year, month, day) {
    var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
    var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
    return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
}

function convertDate(inputFormat) {
    function pad(s) { return (s < 10) ? '0' + s : s; }
    var d = new Date(inputFormat);
    return [pad(d.getDate()), pad(d.getMonth() + 1), d.getFullYear()].join('/');
};

//function getDate(number) {
//    var d = parseInt(number.substring(6, number.length - 2));
//    return convertDate(new Date(d));
//};

Date.prototype.toMSJSON = function () {
    var date = '/Date(' + this.getTime() + ')/';
    return date;
};

//Functions Related to the Dates

function ShowMask() {
    $('#myOverlay').show();
    SpinMask(false);
}

function HideMask() {
    $('#myOverlay').hide();
    SpinMask(true);
}

function ShowConfirmation(title, text, yesFunctionName, noFunctionName) {
    ShowConfirmation(title, text, yesFunctionName, noFunctionName, true);
}


function ShowConfirmationIEIssue(title, text, yesFunctionName, noFunctionName) {
	ShowConfirmationIEIssue(title, text, yesFunctionName, noFunctionName, true);
}

function ShowConfirmation(title, text, yesFunctionName, noFunctionName, closeOnConfirm) {
    swal({
        title: resources_Confirm,
        text: text,
        type: "warning",
        animation: "slide-from-top",
        showCancelButton: true,
        confirmButtonColor: '#4cd807',
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        cancelButtonColor: "#ff001e",
        closeOnConfirm: closeOnConfirm,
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


function ShowConfirmationIEIssue(title, text, yesFunctionName, noFunctionName, closeOnConfirm,showCloseButton) {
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
                //hereeeee
                GetGridData();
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

function Alert(message) {
    setTimeout(function () {
        window.parent.parent.ShowAlert("info", resources_Alert, message);
    }, 300);
}

function ShowAlert(type, title, text) {
    swal({
        title: title,
        text: text,
        type: type,
        animation: "slide-from-top",
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        //confirmButtonColor: '#00a88a'
        confirmButtonColor: '#559dff',
        customClass: "ButtonFullWidth"
    },
    function(){
    	hideShowIframIeIssue("false");
    });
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

function AlertIE(message) {
	setTimeout(function () {
		window.parent.parent.ShowAlertIE("info", resources_Alert, message);
	}, 300);
}

function ShowAlertIE(type, title, text) {
	swal({
		title: title,
		text: text,
		type: type,
		animation: "slide-from-top",
		confirmButtonText: resources_Ok,
		cancelButtonText: resources_Cancel,
		//confirmButtonColor: '#00a88a'
		confirmButtonColor: '#559dff',
		customClass: "ButtonFullWidth"
	});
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
}

function reappearIframeIeIssue(show){
	hideShowIframIeIssue(show);
}

function hideShowIframIeIssue(show){
	var ua = window.navigator.userAgent;
    var msie = ua.indexOf("MSIE ");
    if (msie > 0 || !!navigator.userAgent.match(/Trident.*rv\:11\./))  // If Internet Explorer, return version number
    {
    	if(window.parent.frames['MainIframe'] && window.parent.frames['MainIframe'].document.getElementById("viewerRightPanel")){
    		if(show == "true"){
    			window.parent.frames['MainIframe'].document.getElementById("viewerRightPanel").style.display = "none";
    		}else{
    			window.parent.frames['MainIframe'].document.getElementById("viewerRightPanel").style.display = "block";
    		}
    	}
    }
}

function GetHomeParentWindow(currentWindow) {
    if (typeof (currentWindow) == "undefined") {
        currentWindow = window;
    }
    var CurrWin=currentWindow.location.href.toLowerCase();
    if (CurrWin.indexOf("main.html") > -1 || (CurrWin.indexOf("ctsvip") > -1 && CurrWin.indexOf("showpage") == -1) ) {
        return currentWindow;
    }
    else {
        return GetHomeParentWindow(currentWindow.parent);
    }
}

Date.prototype.toMSJSON = function () {
    var date = '/Date(' + this.getTime() + ')/';
    return date;
};

function convertDates(fromCalendarType, toCalendareType, year, month, day) {
    var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
    var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
    return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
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

function OpenUserMenu() {
    $("#userMenu").slideDown("medium");
}

$(document).mouseup(function (e) {
    var languageDropdown = $("#userMenu > li:first-child");
    var delegationDropdown = $("#delegationMenu > li:first-child");

    if ((!languageDropdown.is(e.target) && languageDropdown.has(e.target).length === 0) || (!delegationDropdown.is(e.target) && delegationDropdown.has(e.target).length === 0)) {
        $("#userMenu").slideUp("Medium");
        $("#delegationMenu").slideUp("Medium");
    }
});
String.prototype.contains = function (it) { return this.indexOf(it) != -1; };

function ChangeLanguage() {
    $("#button1").click();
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