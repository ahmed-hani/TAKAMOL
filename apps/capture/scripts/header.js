
//------ Command result
var TAG_RESULT = "CaptureResult";

//-------- Send commands to server

/**
 * Send a request to obtain a definition for a new job.
 */
function fAskNewJobDef() {
    // Send the command to obtain a new job definition
    var form_new = document.getElementById( "Form_GetNewJob" );
    var form_current = document.getElementById( "Form_GetCurrentJob" );
    fSendCommand_Form( "Capture?Action=Build&Cmd=GetNewJob", form_new, form_current );
}


/**
 * Send a request to retreive the definition for a stored job
 */
function fAskJobByName( jobname ) {
    // Send the command
    var form_current = document.getElementById( "Form_GetCurrentJob" );
    var form_stored = document.getElementById( "Form_GetJob" );
    form_stored.Name.value = jobname;
    fSendCommand_Form( "Capture?Action=Build&Cmd=GetJob&Name=" + jobname, form_stored, form_current );
}


/**
 * Send a request to retreive and submit the definition for a stored job, for execution
 */
function fSubmitJobByName( jobname ) {
    // Send the command
    fSendCommand_Method( "Capture?Action=Run&Cmd=Submit&Name=" + jobname + "&Param=FromURL=true&Param=Name=" + jobname, fSubmitJobByName_Result, TAG_RESULT );
}

function fSubmitJobByName_Result( result ) {
	if (document.getElementById('genButtonDisplayUp')) {

	   document.getElementById('genButtonDisplayUp').style.display = "none";
	   document.getElementById('genButtonDisplayDown').style.display = "none";
	   document.getElementById('genButtonConfirm').style.display = "block";
	   
	   setTimeout("fShowAnimation()",2000);
	}
}

function fShowAnimation(){
   document.getElementById('genButtonConfirm').style.display = "none";
   document.getElementById('genButtonDisplayUp').style.display = "block";
   document.getElementById('genButtonDisplayDown').style.display = "block";
}



//------------------------------------


var activeMenu = "bt0_tlb";
var activeSubMenu = "param2";

function fAnimation(obj, img, title) {
    var toolbar = img + "_tlb";
    document.getElementById(activeMenu).style.display = "none";
    document.getElementById(toolbar).style.display = "block";
    activeMenu = toolbar;
    if (activeMenu == "bt1_tlb") {
        fMenuActive("param2");
    }
    else if (activeMenu == "bt2_tlb") {
        fMenuActive("num3");
    }
    
}

var ScrollYPosition;
  function fSaveScrollPos(value){
    if(value){
      ScrollYPosition = value;
    }
    return ScrollYPosition;
  }
