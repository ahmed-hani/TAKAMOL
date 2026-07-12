function showProg(resp) {
	if (resp.responseText == "ended") {
		$("progscoremess").style.width = "100%";
		adsUpdater.stop();
		$$(".button").each(function(elt) {
			//elt.removeAttribute("disabled")
		    elt.show();
		});
		$("progressbar").hide();
	} else {
		$("progscoremess").style.width = resp.responseText + "%";
	}
}

var root = "import";
function fSelectFile(vPath) {
	root = vPath;
	try {
		window
				.open(
						'ShowPage?Template=FileSel&UseFM=yes&path=' + vPath + '&View=list&AccessMode=open',
						'_blank',
						"toolbar=no, location=no, directories=no, status=no, menubar=no, resizable=yes, scrollbars=yes, width=700, height=500, left=100, top= 100");
	} catch (e) {
		alert('fInsPicture: ' + e.description);
	}
}

var adsUpdater;

function importThezo(impType) {
	var f = document.getElementById('csFileOpen').value;
	if (f) {
		if (f.indexOf('/') > 0 || f.indexOf('\\') > 0) {
			f = f.substr(f.lastIndexOf("/") + 1);
		}
		var fileName = root + "/" + f;

		var dbN = document.getElementById('DBName').value;
		var encoding = document.getElementById('Encoding').value;
		var lang = document.getElementById('Lang').value;
		var moreParams = "";
		if (dbN != '${sd.dPortalDBName}') {
			moreParams += "&DBName=" + dbN;
		}
		if (impType == "IsoAlphaMonoLing") {
			var MicroTM = document.getElementById('MicroTM');
			if (MicroTM == null)
				MicroTM = "";
			else
				MicroTM = MicroTM.value;
			moreParams += "&MicroTM=" + MicroTM
		}

		$("progressbar").show();
		$$(".button").each(function(elt) {
		    elt.hide();
			//elt.setAttribute("disabled", true)
		});
		var prs = "Action=Import&ImpType=" + impType + "&Path=" + fileName
				+ "&Encoding=" + encoding + "&Lang=" + lang + moreParams;
		new Ajax.Updater("intPerCent", "ThezoSrv", {
			method : 'get',
			parameters : prs
		});
		adsUpdater = new Ajax.PeriodicalUpdater("intPerCent", "ThezoSrv", {
			method : 'get',
			parameters : "Action=getProgress&Code=ThesaurusImport",
			frequency : 2,
			decay : 1.1,
			onSuccess : showProg
		});
	}
}

function fViewName(obj) {
	document.getElementById('csFileOpen').value = obj.value;
}

function testKey() {
	if (event.keyCode == 13) {
		convertToTopic();
	}
}

function vide() {
	document.getElementById('csFileOpen').value = '';
}

function showDirImport(obj) {
	var vControl = obj.getAttribute('csControl');
	var vCType = vControl.substr(0, 4);
	var vCObj = vControl.substr(5);
	var vUrl = '';
	var vPath = obj.getAttribute('csPath');

	if (vPath == null) {
		vPath = '.';
	}

	obj.setAttribute('csChanged', 'true');
	if (vCType == 'idir') {
		vUrl = 'ShowDir?Template=dirImport&path=' + vPath + '&OpenerFields='
				+ obj.getAttribute('csFieldName');
	}
	window
			.open(
					vUrl,
					null,
					"toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=500, height=400, left=200, top= 200");

}
