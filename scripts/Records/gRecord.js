var RECORD = null;
var gRecord = {
	doAfterLoad_Container : function() {
		  RECORD = new Record();
		  RECORD.init('R1', Record.MODE_VIEW);
		  if (displayDynamicButtons) {
		    displayDynamicButtons(RECORD);
		  }
		  var firstTabLoaded = RECORD.getAttribute('FirstTabLoaded');

		  if (firstTabLoaded.toUpperCase() == "FIRST") {
		    selectFieldsGroup(1);
		  }
		  initLinkUriCount(RECORD.getAttribute("LinkUriCount"));
		  initAnnotCount(RECORD.getAttribute("AnnotationsCount"));
		  
		  highlightFromRecord(RECORD);
	},
	getRecord : function() {
		return RECORD;
	}

};


function initLinkUriCount(count) {
    if (!count) {count =0;}
	var linkId = "listURICount"
  if("${se.language}"=="AR"){
    linkId += "_rtl";
  }
  $("#"+linkId).html("( " + count + " )")
}


function initAnnotCount(count) {   
    if (!count) {count =0;}
    var annotId = "annotCount";
    if("${se.language}"=="AR"){
        annotId += "_rtl";
    }
    $("#"+annotId).html("( " + count + " )")
}




function getRecord() {
	  return gRecord.getRecord();
	}

function doAfterLoad_Container(){
	gRecord.doAfterLoad_Container();
}


function viewLink(recordId,sParentProfileURI,sServiceName) {
  var record = new Record();
  record.init(recordId);
  var objContext = record.getContext();
  var objFieldLinkCtrl = document.getElementById("Record."+recordId);
  if (objFieldLinkCtrl) {
      var sControl = objFieldLinkCtrl.getAttribute('csParentControl');
      if (sControl && sControl != "") {
        var objCtrl = new ControlLink();
        objCtrl.init(sControl);
        var sProfileURI = objCtrl.getProfileURI();
        objContext.setParams("R.ProfileURI",sProfileURI);
        objContext.setParams("R.ProfileContext","viewLink");
      }
  }
  if (sParentProfileURI && sParentProfileURI != "") {
    objContext.setParams("R.ParentProfileURI",sParentProfileURI);
  }
  if (sServiceName && sServiceName != "") {
    objContext.setParams("R.SERVICENAME",sServiceName);
  }
  if (findFrame('recordView')!=null) {
    record.show();
    record.showDocs();
  } else {
    record_show_frmOneRecord(record);
  }
}

function getDocSet() {
	var ds = null;
	try {
		var thumbnailsContainer = findFrame('frmThumbnails_container');
		ds = thumbnailsContainer.getDocSet();
		return ds;
	}
	catch(e){}
	return ds;
}