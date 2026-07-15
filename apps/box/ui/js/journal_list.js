$(document).ready(function() {
    var title = $( "#title" ),
    allFields = $( [] ).add( title ),
    tips = $( ".validateTips" );
    function updateTips( t ) {
        tips
        .text( t )
        .addClass( "ui-state-highlight" );
        setTimeout(function() {
            tips.removeClass( "ui-state-highlight", 1500 );
        }, 500 );
    }
    function checkLength( o, n, min, max ) {
        if ( o.val().length > max || o.val().length < min ) {
            o.addClass( "ui-state-error" );
            updateTips( "Length of " + n + " must be between " +
                    min + " and " + max + "." );
            return false;
        } else {
            return true;
        }
    }
    function checkRegexp( o, regexp, n ) {
        if ( !( regexp.test( o.val() ) ) ) {
            o.addClass( "ui-state-error" );
            updateTips( n );
            return false;
        } else {
            return true;
        }
    }
    $( "#dialog-form" ).dialog({
        autoOpen: false,
        height: 250,
        width: 400,
        modal: true,
        resizable: false,
        buttons: {
            "${tr.PublishNf641}": function() {
                var bValid = true;
                allFields.removeClass( "ui-state-error" );
                bValid = bValid && checkLength( title, "title", 3, 70 );
                if ( bValid ) {
                    nf461.publish(title.val());
                    $("body").toggleClass("dialogIsOpen");
                    $( this ).dialog( "close" );
                }
            },
            "${tr.Cancel}": function() {
                $( this ).dialog( "close" );
            }
        },
        open: function() {
            $('.ui-dialog-buttonset').find('button:contains("Cancel")').css('background-color','#99999a');
        },
        close: function() {
            allFields.val( "" ).removeClass( "ui-state-error" );
        }
    });
    
    fillTable();
    $("table").click(function(evt){
        if (evt.target.tagName == "TD") {
            alert(evt.target.parentNode.className);
        }
    });
});
var URIS;

function fillTable() {
    URIS = $("#hiddenInfo").attr("esDocUri");
    var params;
    if (URIS.charAt(0)!="$") {
        params = {
            Action: "EventLogManagerListDocEvents",
            DocURI: URIS
        };
    }
    else {
        URIS =  $("#hiddenInfo").attr("uris");
        params = {
            Action: "EventLogManagerListUriEvents",
            Documents: "yes",
            URI: URIS
        };
    }
    $.get("SAEManager", params, function(data) {
        var pbody =  $("#page-wrapper");
        var monHTM = "";
        monHTM += "<div class='main-frame'>";

        for (var i = 0; i < data.journals.length; i++) {
            var jrn = data.journals[i];

            var evtType = jrn.xml_journals[0].events[0].class;
            var evtTypeHeader;

            var evtDate = jrn.xml_journals[0].events[0].date;
            var evtDateIndx = evtDate.indexOf("T");
            var evtDateFormat = evtDate.substring(0, evtDateIndx);

            if(evtType == "APPLICATION"){
                evtTypeHeader = "<h1 onmouseover='DownloadLink(\"show\", this, \"journal\");' onmouseout='DownloadLink(\"hide\", this, \"journal\");' onclick=\"nf461.generateLogTo('pdf','"+ jrn.xml_journals[0] +"','" + jrn.xml_journals[0].xml_journal + "');\"><img src='apps/box/ui/images/icons/doctype_journal.png'><span>Journal de cycle de vie des archives du "+ evtDateFormat +"</span></h1>"; 
            }else{
                evtTypeHeader = "<h1 onmouseover='DownloadLink(\"show\", this, \"event\");' onmouseout='DownloadLink(\"hide\", this, \"event\");' onclick=\"nf461.generateLogTo('pdf','"+ jrn.xml_journals[0] +"','" + jrn.xml_journals[0].xml_journal + "');\"><img src='apps/box/ui/images/icons/doctype_event.png'><span>Journal des évènements du "+ evtDateFormat +"</span></h1>";
            }
            monHTM += evtTypeHeader;
                
            for (var j = 0; j < jrn.xml_journals.length; j++) {
                var xmlJrn = jrn.xml_journals[j];
                
                monHTM += "<div class='event_container' record='"+jrn.journal+"' doc='"+xmlJrn.xml_journal+"'>";
                
                monHTM += "<div class='journal-list-div'>";
                for (var k = 0; k < xmlJrn.events.length; k++) {
                    var evt = xmlJrn.events[k];
                    monHTM += "<p _id='" + evt.id + "'><label>${tr.Reference} :</label><a href='javascript:showJournalDetail(" + evt.id + ")'>" + evt.id + "</a></p>" +
                    "<p><label>${tr.Action} :</label>" + getTranslate(evt.type) + "</p>" +
                    "<p class='date-evt'><label>${tr.Date} :</label>" + evt.date + "</p>";
                }
                monHTM += "</div>";
                monHTM += "</div>";
            }
        }
                monHTM += "<div class='menu-frame'>";
                monHTM += "<ul>";
                monHTM += "<li><a href='javascript:showList()'><img src='apps/box/ui/images/icons/record_back.png'>Retour à la liste</a></li>";
                monHTM += "<li><a href='javascript:showDoc()'><img src='apps/box/ui/images/icons/record_fullpage.png'>Retour au document</a></li>";
                monHTM += "<li><a href=\"javascript:$( '#dialog-form' ).dialog( 'open' );\"><img src='apps/box/ui/images/icons/record_zip.png'>Publier un rapport NF461</a></li>";
                monHTM += "</ul>";

                monHTM += "</div>";
                pbody.append(monHTM);
    }, "json");
}

var nf461 = {
        publish : function (title) {
            var params = {
                Action: "EventLogManagerPublish",
                Documents: "yes",
                Title: title,
                URI: URIS   // can be esdb or getdocs
            };
            
            $.ajax({
                type: "POST",
                url: "SAEManager",
                data: params,
                dataType: "html",
                success: function(data) {
                    window.open(data, "_blank");
                },
                complete: function() {
                    $("body").toggleClass("dialogIsOpen");
                }
            });
        },
        generateLogTo: function(format, record, seldocs) {
            var url = "SAEManager"
                    + "?Action=EventLogManagerReport"
                    + "&Format=" + format
                    + "&objURI="   + seldocs
                    + "&getFile=true";
            window.open(url,'_blank');
        }
};

function getTranslate(evtlog){
    var evtlog_tr = document.getElementById(evtlog);
    if(evtlog_tr){
        return evtlog_tr.innerHTML;
    }else{
        return evtlog;
    }
}

function showList(){
    $('#docRes', window.parent.parent.document).fadeOut();
    $('#layout', window.parent.parent.document).fadeIn();
}
function showDoc(){
    window.history.go(-1);
}
function DownloadLink(dlAction, titleObj, objType){
    if(dlAction == "show"){
        $(titleObj).find("img").attr("src", "apps/box/ui/images/icons/doctype_download.png");
        $(titleObj).find("span").fadeOut( "fast", function() {
            $(titleObj).find("span").text('Télécharger le journal').fadeIn(300);
        });
    }else{
        $(titleObj).find("img").attr("src", "apps/box/ui/images/icons/doctype_"+objType+".png");
        $(titleObj).find("span").fadeOut( "fast", function() {
            if(objType == "journal"){
                $(titleObj).find("span").text('Journal de cycle de vie des archives').fadeIn(300);
            }else{
                $(titleObj).find("span").text('Journal des évènements').fadeIn(300);
            }
        });
    }
}

var HTML;
var eventHTML;
var eventKey;
var eventType;
var eventUser;
var eventDate;
var eventService;
var eventDocURI;
var eventJournal;
var eventApp;
var focus_nextEvent;
var focus_previousEvent;
var next_nextEvent;
var next_previousEvent;
var previous_nextEvent;
var previous_previousEvent;

var xmlHttp = XmlHttp.create();
var xmlDoc; 
var journal_event;

function showJournalDetail(obj){
    var sURL = "SAEManager?Action=EventLogManagerListKeyEvents&EventKey="+obj;
    sendURL(sURL);
    if(is_event_journal(xmlDoc) == true){
        getValues_event(xmlDoc,'focus');
    }else{
        getValues_archive(xmlDoc,'focus');
    }
    buildMainHTML();
    insertHTML("focused");
}
function getNextEvent(){
    if(next_nextEvent){
        var nextEventSep = next_nextEvent.indexOf(',');
        if(nextEventSep != -1){
            next_nextEvent = next_nextEvent.substring(0,nextEventSep);
        }
        var sURL = "SAEManager?Action=EventLogManagerListKeyEvents&EventKey="+next_nextEvent;
        sendURL(sURL);
        if(is_event_journal(xmlDoc) == true){
            getValues_event(xmlDoc,'next');
        }else{
            getValues_archive(xmlDoc,'next');
        }
        buildEventsHTML();
        insertHTML("next");
    }else{
        alert("Vous avez atteint la fin du journal");
    }
}
function getPrevEvent(){
    if(previous_previousEvent){
        var previousEventSep = previous_previousEvent.indexOf(',');
        if(previousEventSep != -1){
            previous_previousEvent = previous_previousEvent.substring(0,previousEventSep);
        }
        var sURL = "SAEManager?Action=EventLogManagerListKeyEvents&EventKey="+previous_previousEvent;
        sendURL(sURL);
        if(is_event_journal(xmlDoc) == true){
            getValues_event(xmlDoc,'previous');
        }else{
            getValues_archive(xmlDoc,'previous');
        }
        buildEventsHTML();
        insertHTML("previous");
    }else{
        alert("Vous avez atteint le début du journal");
    }
}
function insertHTML(focusedEvent){
    if(focusedEvent == "focused"){
        $("#journal-detail").html(HTML);
        $("#journal-detail").fadeIn();
    }else if(focusedEvent == "previous"){
        var divPrevious = $("#previousEvent");
        if(divPrevious.length == 0){
            $("#link-previousEvent").after( "<div class='previousEvent' id='previousEvent'></div>" );
        }
        $("#previousEvent").html(eventHTML);
        $("#previousEvent").fadeIn().css('display','table');
    }else if(focusedEvent == "next"){
        var divNext = $("#nextEvent");
        if(divNext.length == 0){
            $("#link-nextEvent").before( "<div class='nextEvent' id='nextEvent'></div>" );
        }
        $("#nextEvent").html(eventHTML);
        $("#nextEvent").fadeIn().css('display','table');
    }
}
function sendURL(sURL) {
    xmlHttp.open('POST', sURL , false);
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send();
    var responseText = xmlHttp.responseText;
    xmlDoc = jQuery.parseXML(responseText);
    return xmlDoc;
}

function is_event_journal(xmlDoc){
    /* Journal Type Management */
    journal_event = true;
    $(xmlDoc).find("class").each(function() {
        if(this.childNodes[0].nodeValue == "APPLICATION"){
            journal_event = false;
        }
    });
    return journal_event;
}

function getValues_archive(xmlDoc,eventLoc){
    if(eventLoc == "focus"){
        focus_nextEvent = $(xmlDoc).find("event").attr('NextEvents');
        focus_previousEvent = $(xmlDoc).find("event").attr('PreviousEvents');
        if(!next_nextEvent){
            next_nextEvent = focus_nextEvent; 
        }
        if(!previous_previousEvent){
            previous_previousEvent = focus_previousEvent; 
        }
    }else if(eventLoc == "previous"){
        previous_nextEvent = $(xmlDoc).find("event").attr('NextEvents');
        previous_previousEvent = $(xmlDoc).find("event").attr('PreviousEvents');
    }else if(eventLoc == "next"){
        next_nextEvent = $(xmlDoc).find("event").attr('NextEvents');
        next_previousEvent = $(xmlDoc).find("event").attr('PreviousEvents');
    }
    eventType = xmlDoc.childNodes[0].childNodes[0].childNodes[1].nodeName;
    eventApp = $(xmlDoc).find(eventType).attr('system');
    eventType = document.getElementById(eventType).innerHTML;
    eventJournal = $(xmlDoc).find("event").attr('journal');
    $(xmlDoc).find("key").each(function() {
      eventKey = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("userid").each(function() {
      eventUser = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("date").each(function() {
      eventDate = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("service").each(function() {
      eventService = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("docuri").each(function() {
      eventDocURI = this.childNodes[0].nodeValue;
    });
}
function getValues_event(xmlDoc,eventLoc){
    if(eventLoc == "focus"){
        focus_nextEvent = $(xmlDoc).find("event").attr('NextEvents');
        focus_previousEvent = $(xmlDoc).find("event").attr('PreviousEvents');
    }else if(eventLoc == "previous"){
        previous_nextEvent = $(xmlDoc).find("event").attr('NextEvents');
        previous_previousEvent = $(xmlDoc).find("event").attr('PreviousEvents');
    }else if(eventLoc == "next"){
        next_nextEvent = $(xmlDoc).find("event").attr('NextEvents');
        next_previousEvent = $(xmlDoc).find("event").attr('PreviousEvents');
    }
    eventType = $(xmlDoc).find("be_event").attr('action');
    eventType = document.getElementById(eventType).innerHTML;
    eventApp = $(xmlDoc).find("CSBAMNFEVT").attr('system');
    eventJournal = $(xmlDoc).find("event").attr('journal');
    $(xmlDoc).find("key").each(function() {
      eventKey = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("userid").each(function() {
      eventUser = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("date").each(function() {
      eventDate = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("service").each(function() {
      eventService = this.childNodes[0].nodeValue;
    });
    $(xmlDoc).find("BE_URI").each(function() {
      eventDocURI = this.childNodes[0].nodeValue;
    });
}
function buildMainHTML(){
    if(journal_event){
        HTML = "<h1><img src='apps/box/ui/images/icons/doctype_event.png'>Journal des évènements</h1>";
    }else{
        HTML = "<h1><img src='apps/box/ui/images/icons/doctype_journal.png'>Journal de cycle de vie des archives</h1>";
    }
    HTML = HTML + "<a id='link-previousEvent' href='javascript:getPrevEvent("+eventKey+")'><img src='apps/box/ui/images/icons/icn-history.png' style='top:8px;'>Voir la ligne précédente du journal</a>"
                + "<div id='journal-event-detail'>"
                + "<p><label>Numéro d’ordre : </label>"+eventKey+"</p>"
                + "<p><label>Action : </label>"+eventType+"</p>"
                + "<p><label>Utilisateur : </label>"+eventUser+"</p>"
                + "<p><label>Date : </label>"+eventDate+"</p>"
                + "<p><label>Service : </label>"+eventService+"</p>"
                + "<p><label>URI everteam.box : </label>"+eventDocURI+"</p>"
                + "<p><label>Notice : </label>"+eventJournal+"</p>"
                + "<p><label>Application : </label>"+eventApp+"</p>"
                + "</div>"
                + "<div class='document-actionContainer journal-menu'>"
                + "<ul>"
                + "<li><a href='javascript:showList()'><img src='apps/box/ui/images/icons/record_back.png'>Retour à la liste</a></li>"
                + "<li><a href='javascript:hideJournal()'><img src='apps/box/ui/images/icons/record_journal.png'>Retour aux journaux</a></li>"
                + "<li><a href='javascript:showDoc()'><img src='apps/box/ui/images/icons/record_fullpage.png'>Retour au document</a></li>"
                + "</ul>"
                + "</div>"
                + "<a id='link-nextEvent' href='javascript:getNextEvent("+eventKey+")'><img src='apps/box/ui/images/icons/icn-history.png' style='top:8px;'>Voir la ligne suivante du journal</a>";
}
function buildEventsHTML(){
    eventHTML = "";
    eventHTML = "<p><label>Reference : </label>"+eventKey+"</p>"
                + "<p><label>Action : </label>"+eventType+"</p>"
                + "<p><label>Utilisateur : </label>"+eventUser+"</p>"
                + "<p><label>Date : </label>"+eventDate+"</p>"
                + "<p><label>Service : </label>"+eventService+"</p>"
                + "<p><label>doc URI : </label>"+eventDocURI+"</p>"
                + "<p><label>Notice : </label>"+eventJournal+"</p>"
                + "<p><label>Application : </label>"+eventApp+"</p>";
}
function hideJournal(){
    $("#journal-detail").fadeOut();
}
