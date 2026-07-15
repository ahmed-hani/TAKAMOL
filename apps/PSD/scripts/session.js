SESSION_TIME_OUT = null;
var timerStarted = false;
try{
	 SESSION_TIME_OUT = parseInt(10*60*1000);
//  	SESSION_TIME_OUT = parseInt(70000);
} catch(e){
	SESSION_TIME_OUT = null;
}
function initSessionTimeOut(){
	if(SESSION_TIME_OUT == null){
		return;
	}
	resetTimer();	
	var timer = setInterval(function(){
		if(timerStarted){
			$("#counter").html(top.sessionTimeOut/1000);
		}
		top.sessionTimeOut -= 1000;
		if(top.sessionTimeOut == (1000 * 60)){
			beginSessionTimeOut();
		} else if(top.sessionTimeOut == 0){
			clearInterval(timer);
			window.open("logout?redirect=start","_self");
		}		
	}
	,1000);
	
	 
}


function resetTimer(){
	timerStarted = false;
	window.sessionTimeOut = SESSION_TIME_OUT;
}

var updater = null;

function beginSessionTimeOut(){
	
	swal({
        title: resources_sessiontimeout,
        html:true,
        text: '<table><tr><td class="session-timeout-alert-bg">&nbsp;</td><td valign="middle" align="center"><p style="font-size:14px;font-weight:bold;font-family:Verdana">'+resources_sessionexpire+' <span id="counter" style="color:#880000;font-weight:bold;font-size:18px">60</span> '+resources_sessionseconds+'</p></td></tr></table>',
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        showCancelButton: true,
        closeOnConfirm: false
    }, function (inputValue) {
        hideShowIframIeIssue("false");
        if (inputValue === false) {
        	resetTimer();
        }else{
        	window.open("logout?redirect=start","_self");
        }
    });
	
	timerStarted = true;
	
}
