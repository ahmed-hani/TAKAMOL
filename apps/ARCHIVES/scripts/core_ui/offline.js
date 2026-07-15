
var APP_OFFLINE="appOfflineEMB"; 

/*
 * 
 * return applet
 */
function getAppOffLine() {
	var offlineObj=document.getElementById(APP_OFFLINE);
	if(offlineObj==null)
		alert("Applet not found");
	return offlineObj;
}


/////////////////////////////////
//applet callback
/////////////////////////////////
function started() {
    var offlineObj=getAppOffLine();
    if(offlineObj!=null){
        var response = offlineObj.pingServer();
        if(response == true) {
            $("#mode").text(translate("mode.connected"));
            $("#uploadButton").prop('disabled', false);
            $("#syncButton").prop('disabled', false);
            $("#stockTakingSync").prop('disabled', false);
        } else {
            $("#mode").text(translate("mode.offline"));
            $("#uploadButton").prop('disabled', true);
            $("#syncButton").prop('disabled', true);
            $("#stockTakingSync").prop('disabled', true);
            
        }
    } else {
        $("#mode").text(translate("not.ready"));
        $("#uploadButton").prop('disabled', true);
        $("#syncButton").prop('disabled', true);
        $("#stockTakingSync").prop('disabled', true);
    }
	$("#userInput").focus();
}

function setUAProceed(data) {
	showBoxInfo();
	$("#userInputBoxDiv").text(data);
}

function setLocationProceed(barcode) {
	setUAProceed("");
	showBoxInfo();
	$("#userInputLocationDiv").text(barcode);
	//clean box when location proceed
}

function showBoxInfo() {
    var args = showBoxInfo.arguments;
    if(args==null || args.length==0) {
        return;
    }
    var data="<table>";
    var max=args.length-1;
    for (var i=0; i<max; i+=2) {
        var value = args[i+1];
        if(value!=null && value.length>0) {
            data+="<TR><TD class='infoBoxLabel'>"+translate(escapeXML(args[i]))+"</TD><TD class='infoBoxValue'>"+translate(escapeXML(value))+"</TD></TR>";
        }
    }
    data+="</table>";
	$( "#infosContainer" ).fadeOut( "fast", function() {
		$("#boxInfos").html("");
	    $("#infosContainer").fadeIn( "fast", function() {
	        
	        $("#boxInfos").html(data);          
	    });
	});
}

/////////////////////////////////
//UI handler
/////////////////////////////////

//input box
function process() {
	var data=$("#userInput").val();
	var offlineObj=getAppOffLine();
	if(offlineObj!=null)
		offlineObj.processData(data);
	$("#userInput").val("");
	hideDeleteButton();
	$("#userInput").focus();
}

//select action and manager buttons display
function setAction() {
    $("#clearLocationButton").hide();
    $("#stockTakingSync").hide();
    $("#removeStockTakingInfo").hide();
    $("#locationDiv").hide();
    $("#loanStatDiv").hide();
    $("#syncButton").show();
	var actionId=$("#actionField option:selected").val();
	var updateLoanStat=false;
	switch(actionId) {
    case "RECOL":
        $("#clearLocationButton").show();
        $("#stockTakingSync").show();
        $("#syncButton").hide();
        
	case "LOC":
	case "EXT_CONFIRM":
    case "EXT_PROPOSE":
		$("#locationDiv").show();
		$("#boxDiv").show();
		
		break;
	case "LOAN":
		$("#loanStatDiv").show();
		//wait action is set before updating loan stat
		updateLoanStat=true;
		$("#boxDiv").show();
		break;
	case "NONE":
		$("#boxDiv").hide();
		break;
	default:
		$("#boxDiv").show();
	}
	$("#userInputLocationDiv").text("");
	$("#userInputBoxDiv").text("");
	$("#userInput").val("");
	$("#userInput").focus();
	
	var offlineObj=getAppOffLine();
	if(offlineObj!=null)
		offlineObj.setActionId(actionId);
	showBoxInfo();
	hideDeleteButton();
	if(updateLoanStat)
		setLoanStat();
	$("#userInput").focus();
}

//stocktaking function
//mark all stocktaking data as proceed (can be removed)
function removeStockTakingInfo() {
    if(confirm(translate("stocktaking.data.RAZ"))) {
        var offlineObj=getAppOffLine();
        if(offlineObj!=null)
            response = offlineObj.clearStockTakingInfo(); 
        $("#removeStockTakingInfo").hide();
        $("#userInput").focus();
    }
}



//set loan status for next loan
function setLoanStat() {
	var loanStat=$("#loanStatField option:selected").val();
	var offlineObj=getAppOffLine();
	if(offlineObj!=null)
		response = offlineObj.setLoanStat(loanStat);
}

// next scanned boxes will be removed from theirs location
function clearLocation() {
    var offlineObj=getAppOffLine();
    if(offlineObj!=null)
        response = offlineObj.setNoLocalisation(); 
}

//upload button
function dataUpload() {
	hideDeleteButton();
	setUAProceed("");
	setLocationProceed("");
	var offlineObj=getAppOffLine();
	if(offlineObj!=null)
		offlineObj.loadDBFromServer();
	alert(translate("upload.complete"));
	$("#userInput").focus();
}
//Synchronisation
//sync sockTaking
function stockTakingSync() {
    window.open("ShowPage?UseFM=yes&Template=apps/ARCHIVES/Templates/core_ui/offline/offline_report.htm&syncMethod=callStockTakingSync","Offline");
}

function callStockTakingSync() {
    var response ="";
    var offlineObj=getAppOffLine();
    if(offlineObj!=null) {
        $(":button").prop('disabled', true);
        response = offlineObj.populateNProcessStocktakingFile();
        $(":button").prop('disabled', false);
        if(response!="") {
            $("#stockTakingSync").hide();
            $("#removeStockTakingInfo").show();
        }
    }
    return response;
}

//sync loan,elim,localisation, externalisation
function dataSync() {
	window.open("ShowPage?UseFM=yes&Template=apps/ARCHIVES/Templates/core_ui/offline/offline_report.htm&syncMethod=callDataSync","Offline");
}
//synch button
function callDataSync() {
	setUAProceed("");
	setLocationProceed("");
    $(":button").prop('disabled', true);
	var offlineObj=getAppOffLine();
	var response = "";
	if(offlineObj!=null)
		response = offlineObj.synchData();
	$(":button").prop('disabled', false);
	hideDeleteButton();
	
	$("#userInput").focus();

	return response;
}

//show last button
function showLast() {
	var offlineObj=getAppOffLine();
	if(offlineObj!=null) {
		if(offlineObj.showLast()) {
			showDeleteButton();
		}
	}
	$("#userInput").focus();
}

//delete last button
function deleteLast() {
	hideDeleteButton();
	if(confirm(translate("last.data.delete"))) {
		var offlineObj=getAppOffLine();
		if(offlineObj!=null)
			offlineObj.deleteLast();
	}
	showBoxInfo();
	$("#userInput").focus();
}

function displayMessage(key,arg) {
	var message = translate(key,arg);
	
	setUAProceed(message);
}

//delete old db button
function removeOldData() {
	hideDeleteButton();
	if(confirm(translate("old.db.delete"))) {
		var offlineObj=getAppOffLine();
		if(offlineObj!=null)
			if(!offlineObj.clearOldDB(false)) {
				if(confirm(translate("previous.data.unsync.delete"))) {
					offlineObj.clearOldDB(true);
				}
			}
	}
	$("#userInput").focus();
}

/////////////////////////////////
//UI tools
/////////////////////////////////
/*
 * Escape xml tag to be displayed in html doc
 */
function escapeXML(xml) {
	return jQuery("<DIV/>").text(xml).html();
}

/*
 * traduction
 */
function translate(key,args) {
	var result = key;
	var message=translations[key];
	if(message==null && args!=null && args.length>0) {
		result+=" [";
	}
	if(args!=null && args.length>0) {
		for (var i = 0; i < args.length; i++) {
			if(message==null) {
				if(i>0)
					result+=",";
				result+=args[i];
			} else {
				message = message.replace("{" + i + "}", args[i]);
			}
        }
	}
	if(message==null) {
		if(args!=null && args.length>0)
			result+="]";
	} else {
		result=message;
	}
	return result;
}

function hideDeleteButton() {
	$("#deleteButton").prop('disabled', true);
}
function showDeleteButton() {
	$("#deleteButton").prop('disabled', false);
}