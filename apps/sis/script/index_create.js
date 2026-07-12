var RECORD = null;
var paramsModifyIndex;
var arrayAnalyser = new Array();
var indexName;

$(document).ready(function() {
	$("#fsfolders").makeEditable();
})

function insert() {
	var elt;

	indexName = document.getElementById("INDEXNAME").value;
	var indexPath = document.getElementById("INDEXPATH").value.replace(/\\/g, "/");
	var incIndexDelay = document.getElementById("INCINDEXDELAY").value;
	var period = document.getElementById("selPeriodicity").value;
	var periods = document.getElementById("PERIODS").value;
	elt = document.getElementById("ANALYSERNAME")
	var analyzerName = elt.value;
	var analyserClass = getSelectedOption(elt).getAttribute('csClass');
	elt = document.getElementById("div_" + analyzerName);
	var indexParameter = getAnalyserParams(elt);

	if (indexName == "" || indexPath == "" || indexParameter == "") {
		alert(pleaseFillRequiredFields);
	} else {
		paramsModifyIndex = "FP_INDEX_NAME=" + indexName + "*"
				+ "FP_INDEX_PATH=" + indexPath + "*" + "FP_INCINDEX_DELAY=" + incIndexDelay + "*" + 
			       "FP_PERIOD=" + period + "*" + "FP_PERIODS=" + periods + "*" + "FP_DATAFLOW="
				+ indexParameter + "*" + "FP_ANALYZER=" + analyserClass;
		$("#fsfolders").hideEditor();
		paramsFsFolders = $("#fsfolders").getData();
		cmdIndexAll('CreateIndex');
	}
}

function initFS() {
	if (document.getElementById('FS_INDEX').checked) {
		document.getElementById('FIELDS_FS').style.display = 'block';
		// document.getElementById('Record.assistant').style.display = 'inline';
	} else {
		document.getElementById('FIELDS_FS').style.display = 'none';
		// document.getElementById('Record.assistant').style.display = 'none';
	}
}

function assist(obj) {
	executeControl(obj);
}

function initRecord() {
	RECORD = new Record();
	RECORD.init('R1', Record.MODE_INSERT);
}

function getRecord() {
	return RECORD;
}

function initTemplate() {
	initRecord();
	initAnalyser(analyser);
	initRedirectTemplate('index_list.htm');
	// window.open('ShowPage?Template=Blank.htm', 'tabs');
}
