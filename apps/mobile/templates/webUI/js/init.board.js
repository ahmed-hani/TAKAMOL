    $( document ).ready(function() {
        /* On charge la prochaine séance comme avant */
        window.open("IBUtilities?UseFM=yes&action=getnextmeeting&Template=apps/mobile/templates/webUI/meeting.html","_self");

        /* Ouverture de la vue calendrier */
        //Available default view : [ agendaDay || agendaWeek || month ]
        /*
        goToCalendar('agendaDay');
        */
    });
    