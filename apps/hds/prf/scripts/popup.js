/***************************/
//@Author: Adrian "yEnS" Mato Gondelle
//@website: www.yensdesign.com
//@email: yensamg@gmail.com
//@license: Feel free to use it, but keep this credits please!					
/***************************/

//SETTING UP OUR POPUP
//0 means disabled; 1 means enabled;
var popupStatus = 0;
var popupInterpretStatus = 0;

//loading popup with jQuery magic!

function loadPopup(){
disablePopupInterpret();
	centerPopup();
	//loads popup only if it is disabled
	
	
	if(popupStatus==0){	
		$("#popupHelp").fadeIn("slow");
		popupStatus = 1;
	}
}

//disabling popup with jQuery magic!
function disablePopup(){
	//disables popup only if it is enabled
	if(popupStatus==1){
	
		$("#popupHelp").fadeOut("slow");
		popupStatus = 0;
	}
}
//centering popup
function centerPopup(){
	//request data for centering
	var windowWidth = document.documentElement.clientWidth;
	var windowHeight = document.documentElement.clientHeight;
	var popupHeight = $("#popupHelp").height();
	var popupWidth = $("#popupHelp").width();
	//centering
	$("#popupHelp").css({
		"position": "absolute",
		"top": 0,
		"right": 0
	});
	//only need force for IE6
	

	
}

function loadPopupInterpret(){
disablePopup();
	centerPopupInterpret();
	//loads popup only if it is disabled
	
	
	if(popupInterpretStatus==0){	
		$("#popupHelpInterpret").fadeIn("slow");
		popupInterpretStatus = 1;
	}
}

function disablePopupInterpret(){
	//disables popup only if it is enabled
	if(popupInterpretStatus==1){
	
		$("#popupHelpInterpret").fadeOut("slow");
		popupInterpretStatus = 0;
	}
}

function centerPopupInterpret(){
	//request data for centering
	var windowWidth = document.documentElement.clientWidth;
	var windowHeight = document.documentElement.clientHeight;
	var popupHeight = $("#popupHelpInterpret").height();
	var popupWidth = $("#popupHelpInterpret").width();
	//centering
	$("#popupHelpInterpret").css({
		"position": "absolute",
		"top": 0,
		"right": 0
	});
	//only need force for IE6
	

	
}


//CONTROLLING EVENTS IN jQuery
$(document).ready(function(){	
				
	//CLOSING POPUP
	//Click the x event!
	$("#popupHelpClose").click(function(){
		disablePopup();
	});
	$("#popupHelpInterpretClose").click(function(){
		disablePopupInterpret();
	});
	
	//Press Escape event!
	$(document).keypress(function(e){
		if(e.keyCode==27 && popupStatus==1){
			disablePopup();
		}
		if(e.keyCode==27 && popupInterpretStatus==1){
            disablePopupInterpret();
		}
		
	});

});