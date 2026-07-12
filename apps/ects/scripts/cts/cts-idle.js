(function ($) {
	
	$(window.parent.document).find('#idle_title').html(resources_Session_Expiration_Warning);
	$(window.parent.document).find('#idle_msg1').html(resources_idle_msg1);
	$(window.parent.document).find('#idle_msg2').html(resources_idle_msg2);
	$(window.parent.document).find('.idleTime').html(resources_Seconds);
	$(window.parent.document).find('#extendSession').html(resources_Extend_Session);
	$(window.parent.document).find('#logoutSession').html(resources_Logout);
	$(window.parent.document).find('#extendSession').html("<i class='fa fa-clock-o'></i> " + resources_Extend_Session);
	$(window.parent.document).find('#logoutSession').html("<i class='fa fa-sign-out'></i> " + resources_Logout);
	
	var x = document.getElementById("iframe_container");
	var iframe_container_document = (x.contentWindow || x.contentDocument);
	// var iframe_container_document = document.getElementById('iframe_container').contentWindow.document; ---old
	
    var
        session = {
            //Logout Settings
            inactiveTimeout: 600000,  //(MS) The time until we display a warning message > 60s * 10m * 1000ms = 600000 MS
            warningTimeout: 60000,  //(MS) The time until we log them out > 60s * 1m * 1000ms  = 60000 MS
            minWarning: 600000,       //(MS) If they come back to page (on mobile), The minimum amount, before we just log them out
            warningStart: null,     //Date time the warning was started
            warningTimer: null,     //Timer running every second to countdown to logout
            logout: function () {   //Logout function once warningTimeout has expired
                // Logout
            	window.parent.logout();
            },

            //KeepAlive Settings
            keepaliveTimer: null,
            keepaliveUrl: "",
            keepaliveInterval: 5000, //(MS) the interval to call said URL
            keepAlive: function () {
                $.ajax({ url: session.keepaliveUrl });
            }
        }
    ;

    $(iframe_container_document).on("idle.idleTimer", function (event, elem, obj) {
        //Get time when user was last active
        var
            diff = (+new Date()) - obj.lastActive - obj.timeout,
            warning = (+new Date()) - diff
        ;

        //On mobile JS is paused, so see if this was triggered while we were sleeping
        if (diff >= session.warningTimeout || warning <= session.minWarning) {
            // Logout
        	//window.parent.logout();
        	session.logout();
        } else {
            //Show dialog, and note the time
            $(window.parent.document).find('#sessionSecondsRemaining').html(Math.round((session.warningTimeout - diff) / 1000));
            $(window.parent.document).find('#idleModal').modal("show");
            session.warningStart = (+new Date()) - diff;
            
            // progress
            countNumbers(session.warningTimeout);
            
            //Update counter downer every second
            session.warningTimer = setInterval(function () {
                var remaining = Math.round((session.warningTimeout / 1000) - (((+new Date()) - session.warningStart) / 1000));
                if (remaining >= 0) {
                    $(window.parent.document).find('#sessionSecondsRemaining').html(remaining);                    
                } else {
                    session.logout();
                }
            }, 1000)
        }
    });

    // create a timer to keep server session alive, independent of idle timer
    session.keepaliveTimer = setInterval(function () {
        session.keepAlive();
    }, session.keepaliveInterval);

    //User clicked extend session
    $(window.parent.document).find("#extendSession").click(function () {
        clearTimeout(session.warningTimer);
    });
    //User clicked logout
    $(window.parent.document).find("#logoutSession").click(function () {
        session.logout();
    });

    //Set up the timer, if inactive for 5 seconds
    $(iframe_container_document).idleTimer(session.inactiveTimeout);
})(jQuery);


function countNumbers(totalTime){
//	var progressBar = $(window.parent.document).find("#bar");
//	progressBar.animate({
//	    width: "0%"
//	}, 0);
//	console.log(totalTime);
//	progressBar.animate({
//	    width: "100%"
//	}, totalTime);
}

//var i = 0;
//function countNumbers(totalTime, remaining){
//    //console.log(remaining);
//    var progressBar = $(window.parent.document).find("#bar");
//    //var secondsPart = $(window.parent.document).find("#bar span");
//
//    var intervalUnit =  (100 / remaining);
//    if(i <= 100){
//        i = i + intervalUnit;
//        //console.log(i);
//        progressBar.css("width", i + "%");
//        //secondsPart.html( remaining + " s");
//    }
//}

