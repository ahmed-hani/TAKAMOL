function contentTypeChange() {
	var choosen = document.getElementById("contentTypeSelect").value;
	if (selectedContentType == choosen && getQuerystring("fromUpload") != "true")
		document.getElementById("contentTypeFrame").src = availbleContentTypes[choosen].updateTemplate;
	else
		document.getElementById("contentTypeFrame").src = availbleContentTypes[choosen].insertTemplate;

}

$(document).ready(function() {
	contentTypeChange();
	fillFilesForUpload();

});
function resetRecord() {

	$('#contentTypeFrame')[0].contentWindow.resetRecord();
}

function fillFilesForUpload()
{
	var data = {
		s_cmd : "getfilesinsession"
		
	};
	CallWebMethod(j2eServerConnector, data, function(responseData) {
		$( "#uploadedFiles" ).html("");
		
		for (var i = 0; i < responseData.length; i++) {

			$( "#uploadedFiles" ).append( "<tr class='uploadedfiles'><td>"+imgRenderer(responseData[i].DKEY,responseData[i].ICON)+"</td><td>"+responseData[i].FILE_NAME+"</td><td>"+"<i title='${tr.RemoveAttachment}' class='fa fa-lg CancelButtonIcon icon' onclick='removeFile(\""+responseData[i].DKEY+"\")'></i>"+"</td></tr>" );
		}
		
		
		
	}, function(errMsg) {
		console.log(errMsg);
	}); 
	

}
function removeFile(objDkey)
{
	var data = {
			s_cmd : "rmvefilefromsession",
			objectDkey :objDkey 
			
			
	};
	CallWebMethod(j2eServerConnector, data, function(responseData) {
		
		
		fillFilesForUpload();
		
		
	}, function(errMsg) {
		console.log(errMsg);
	}); 
	
	
}

// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
var iconPath;
var contentTypesEnabled = 'True';
var isFolderProperties = 'False';
var oldContentType;
var contentTypeFieldId; // = 'c042a256-787d-4a6f-8a8a-cf6ab767f12d';
var itemContentTypeId; // = '0x010100717CEE31360D824F8B23406EDD11AD39';
var contentTypes; // =
var iconsList = {
		"accdt": "icaccdb.png",
		"accdc": "icaccdb.png",
		"accde": "icaccde.gif",
		"accdr": "icaccde.gif",
		"asax": "icasax.gif",
		"ascx": "icascx.gif",
		"asmx": "icasmx.gif",
		"asp": "ichtm.gif",
		"aspx": "ichtm.gif",
		"bmp": "icbmp.gif",
		"cat": "iccat.gif",
		"chm": "icchm.gif",
		"cmp": "ProjectManageDeliverables.16x16x32.png",
		"config": "icconfig.gif",
		"css": "iccss.gif",
		"db": "icdb.gif",
		"dib": "icdib.gif",
		"disc": "icdisc.gif",
		"doc": "icdoc.png",
		"docm": "icdocm.png",
		"docx": "icdocx.png",
		"dot": "icdot.png",
		"dotm": "icdotm.png",
		"dotx": "ICDOTX.PNG",
		"dvd": "icdvd.gif",
		"dwp": "icdwp.gif",
		"dwt": "icdwt.gif",
		"eml": "iceml.gif",
		"est": "icest.gif",
		"fwp": "icfwp.gif",
		"gif": "icgif.gif",
		"hdp": "ichdp.gif",
		"hlp": "ichlp.gif",
		"hta": "lg_ichtml.png",
		"htm": "lg_ichtml.png",
		"html": "lg_ichtml.png",
		"htt": "ichtt.gif",
		"inf": "icinf.gif",
		"ini": "icini.gif",
		"jfif": "icjfif.gif",
		"jpe": "icjpe.gif",
		"jpeg": "icjpeg.gif",
		"jpg": "icjpg.gif",
		"js": "icjs.gif",
		"jse": "icjse.gif",
		"log": "iclog.gif",
		"master": "icmaster.gif",
		"mht": "icmht.gif",
		"mhtml": "lg_ichtml.png",
		"mpd": "icmpd.png",
		"mpp": "icmpp.png",
		"mps": "icmps.gif",
		"mpt": "icmpt.png",
		"mpw": "icmpw.gif",
		"mpx": "icmpx.gif",
		"msg": "icmsg.png",
		"msi": "icmsi.gif",
		"msp": "icmsp.gif",
		"ocx": "icocx.gif",
		"odc": "icodc.gif",
		"odp": "icodp.png",
		"odt": "icodt.png",
		"ods": "icods.png",
		"one": "icone.png",
		"onepkg": "iconp.png",
		"onetoc2": "icont.png",
		"pdf": "icpdf.png",
		"png": "icpng.gif",
		"pot": "icpot.png",
		"potm": "icpotm.png",
		"potx": "icpotx.png",
		"ppa": "icppa.png",
		"ppam": "icppam.png",
		"ppt": "icppt.png",
		"pptm": "icpptm.png",
		"pptx": "icpptx.png",
		"pps": "icpps.png",
		"ppsdc": "icppsdc.png",
		"ppsm": "icppsm.png",
		"ppsx": "icppsx.png",
		"psp": "icpsp.gif",
		"psd": "icbmp.gif",
		"ptm": "icptm.gif",
		"ptt": "icptt.gif",
		"pub": "icpub.png",
		"rdl": "doc_sp16.gif",
		"rsapplication": "newreport_sp.gif",
		"rsc": "component_sp16.gif",
		"rsd": "dataset_sp16.gif",
		"rsds": "datasource.gif",
		"rtf": "icrtf.gif",
		"smdl": "model_sp16.gif",
		"stp": "icstp.gif",
		"stt": "icstt.gif",
		"thmx": "icthmx.gif",
		"tif": "ictif.gif",
		"tiff": "ictiff.gif",
		"txt": "ictxt.gif",
		"vbe": "icvbe.gif",
		"vbs": "icvbs.gif",
		"vdw": "icvdw.gif",
		"vdx": "icvdx.gif",
		"vsd": "icvsd.gif",
		"vsl": "icvsl.gif",
		"vss": "icvss.gif",
		"vst": "icvst.gif",
		"vsu": "icvsu.gif",
		"vsw": "icvsw.gif",
		"vsx": "icvsx.gif",
		"vtx": "icvtx.gif",
		"vsdx": "icvsdx.gif",
		"vsdm": "icvsdm.gif",
		"vssm": "icvssm.gif",
		"vssx": "icvssx.gif",
		"vstm": "icvstm.gif",
		"vstx": "icvstx.gif",
		"wdp": "ichdp.gif",
		"webpart": "icdwp.gif",
		"wm": "icwm.gif",
		"wma": "icwma.gif",
		"wmd": "icwmd.gif",
		"wmp": "icwmp.gif",
		"wms": "icwms.gif",
		"wmv": "icwmv.gif",
		"wmx": "icwmx.gif",
		"wmz": "icwmz.gif",
		"wsf": "icwsf.gif",
		"xla": "icxla.png",
		"xlam": "icxlam.png",
		"xls": "icxls.png",
		"xlsb": "icxlsb.png",
		"xlsm": "icxlsm.png",
		"xlsx": "icxlsx.png",
		"xlt": "icxlt.png",
		"xltb": "icxltx.gif",
		"xltm": "icxltm.png",
		"xltx": "icxltx.png",
		"xml": "icxml.gif",
		"xps": "icxps.gif",
		"xsd": "icxsd.gif",
		"xsl": "icxsl.gif",
		"xsn": "icxsn.png",
		"xslt": "icxslt.gif",
		"zip": "iczip.gif"
	};

var hasEditItemPermission = !getQuerystring("fromVersionHistory", false); // modified
// on
// line
// 419
var g_presenceEnabled = true;
var mode;
var fieldsObject;
var currentContentTypesInsert = [];
var currentContentTypesUpdate = [];
var oldFolderName = "";
var contentTypesObject;
var folderContentTypes;
var currentUser = "${se.usercode}";


function imgRenderer(DocIcon, checkoutUser, contentTypeId)
{
	if(DocIcon =='link')
	{
		return "<img class='fa fa-lg icon' src='apps/dms/scripts/css/images/LinksTabActive.svg'/>";
	}
	if (typeof (DocIcon) == "undefined" || DocIcon == "" || DocIcon == null)
	{
		var retVal = "<img class='fa fa-lg icon' src='" + j2eServerHtml + "Images/leaf.svg'/>";
		if (contentTypeId == "cabinet")
		{
			retVal = "<img src='" + j2eServerHtml + "css/images/ClosedMainFolder.svg'/>";
		}
	}
	else
	{
		var docIconsPaths = iconsList;
		var iconName = docIconsPaths[DocIcon];
		if (typeof (iconName) == "undefined")
		{
			// iconName = defaultIcon;
			iconName = "ICGEN.GIF";
		}
		var retVal = "<img class='fa fa-lg icon' src='" + j2eServerHtml + "Images/" + iconName.toLowerCase() + "'/>";
		if (typeof (checkoutUser) != "undefined" && checkoutUser != "" && checkoutUser!="${tr.EMPTY_FIELD}")
		{
			retVal += "<img class='fa fa-lg icon' src='" + j2eServerHtml + "Images/checkoutoverlay.gif' title='" + resources_FileCheckedoutBy + "${tr.By} (" + checkoutUser + ")' style='left:-7; width:9px; height:9px;bottom:-2px;/*position:relative;*/'>";
		}
	}
	return retVal;
}
$(document).ready(function() {
	/*showLoading();
	var isFolderProperties = getQuerystring("isFolderProperties", "false");
	if (isFolderProperties.toLowerCase() == "true") {
		$("#TitleDiv").hide();
		$("#BarDiv").hide();
		$(".PropertiesMainContainer .ButtonsContainer").css("height", "100%")
	} else {
		DisplayDocumentImage();
	}
	mode = getQuerystring("mode", "View");
	if (isFolderProperties.toLowerCase() == "true") {
		loadFolderProperties();
	} else
		loadItemProperties();
	$("#DialogDiv", parent.document).parent().css("display", "block");
	window.parent.hideLoading();*/
});
function getHieght(value) {
	if (value == null || value == "")
		value = 0;
	return $(document).height() - value;
}

function CancelDialog() {
	if (getQuerystring("isPreview", "") == "1") {
		window.location.href = window.location.href.replace(/(mode=)[^\&]+/,
				'$1view');
	} else {
		window.parent.CloseDialog(0);
	}
}

function CloseAndReloadTab() {
	var folderId = getQuerystring("folderId", "");
	var tableName = null;
	var tree = null;
	var doublePopup = true;
	if (window.parent.$("#jstree").text() != '') {
		tree = window.parent.$("#jstree");
		doublePopup = false;
	} else {
		tree = window.parent.parent.$("#jstree");
		doublePopup = true;
	}
	tableName = tree.jstree(true).get_node(folderId).original.tableName;
	var url = "apps/dms/templates/DisplayItems.html&folderId=" + folderId
			+ "&UseFM=yes&TableName2=" + tableName;
	var node = tree.jstree(true).get_node(folderId);
	var rootNode = tree.jstree(true).get_path(node, "/");
	url = url + '&l_command=' + node.original.command + '&l_tableparams='
			+ node.original.tableParams;
	if (!doublePopup) {
		window.parent.CreateTab(node.text, folderId, url, undefined, rootNode,
				node, true);
	} else {
		window.parent.parent.CreateTab(node.text, folderId, url, undefined,
				rootNode, node, true);
	}
	setTimeout(function() {
		window.parent.CloseDialog(0);
	}, 1000);
}

var RecordKey;
var showgrid = function(returnRec) {
	var name = returnRec.getField('NAME');
	if (getQuerystring("isFolderProperties", false) == "true") {

		var data = {
			s_cmd : "renamecontainerandcheckchange",
			newName : name.getRealValue(),
			newRecord : returnRec.key,
			oldName : name.getInitialValue(),
			ContentType : itemContentTypeId,
			/* document.getElementById("contentChanger").value */
			containerId : getQuerystring("folderId", "")
		};
		CallWebMethod(j2eServerConnector, data, function(responseData) {
			window.parent.$("#jstree").jstree("refresh");
		}, function(errMsg) {
			console.log(errMsg);
		});

	}
	RecordKey = returnRec.key;
	// document.getElementById("ct-Container").src =
	// "http://localhost:8080/es/ShowPage?UseFM=yes&Template=REcords/frmIdents&DBName=dPortal&TableName=TEST";
}
var errorDialoge = function(returnRec) {
	window.parent.alertMessage("error")
	// document.getElementById("ct-Container").src =
	// "http://localhost:8080/es/ShowPage?UseFM=yes&Template=REcords/frmIdents&DBName=dPortal&TableName=TEST";
}
function SaveBatch() {

	try {

		
		 if(getQuerystring("LockedDoc")!="true"){
			 document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
		 }
		document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
		return RecordKey;
	} catch (e) {
		
		window.parent.alertMessage(resources_Warning,
				resources_PleaseFillRequired, resources_Ok);
		return null;
	}

}
function Save() {

	try {
		var folderId = getQuerystring("folderId","");
		if(folderId == '')
			{
			folderId = getQuerystring("NODEID","");
			}
		var data = {
				"s_cmd": "saveNodeIdForPlan",				
				nodeId : folderId
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				if(getQuerystring("Mode","") != "Edit")
					document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
				
				document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
		
		
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				parent.ReloadActiveTab()
				
			});
	} catch (e) {
		
		window.parent.alertMessage(resources_Warning,
				resources_PleaseFillRequired, resources_Ok);
		return null;
	}

}
function SavePlan() {

	try {
		var folderId = getQuerystring("folderId","");
		if(folderId == '')
			{
			folderId = getQuerystring("NODEID","");
			}
		

		var data = {
				"s_cmd": "saveNodeIdForPlan",				
				nodeId : getQuerystring("folderId","")
			};
			CallWebMethod("DMSC", data, function (retVal)
			{

				 if(getQuerystring("LockedDoc")!="true"){
					 document.getElementById('contentTypeFrame').contentWindow.RECORD.setMode("INSERT");
				 }
				document.getElementById('contentTypeFrame').contentWindow.RECORD.insert(saveSuccessFunction, saveFailFunction);
				
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				parent.ReloadActiveTab()
				
			});
	
	} catch (e) {
		
		window.parent.alertMessage(resources_Warning,
				resources_PleaseFillRequired, resources_Ok);
		return null;
	}

}
function saveFailFunction(returnData) {
	
	parser = new DOMParser();
	xml = parser.parseFromString(returnData,"text/xml");
	window.parent.alertMessage(resources_Warning,

			xml.getElementsByTagName("message")[0].textContent, resources_Ok);
}

function saveSuccessFunction(returnData) {
	if( getQuerystring("Mode","") == "Edit"){
		
		var data = {
				"s_cmd": "editlink",
				newLinkId : returnData.key,
				tableName : returnData.tableName,
				contentType : document.getElementById("contentTypeSelect").value,
				hdsDkey :getQuerystring("hdsDkey",""),
				nodeId : getQuerystring("folderId","")
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				
				
				parent.ReloadActiveTab()
				window.parent.CloseDialog(0);
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				parent.ReloadActiveTab();
				
			});
	
	}
	else
	{
		var data = {
				"s_cmd": "saveNewLink",
				newLinkId : returnData.key,
				tableName : returnData.tableName,
				contentType : document.getElementById("contentTypeSelect").value,
				nodeId : getQuerystring("folderId","")
			};
			CallWebMethod("DMSC", data, function (retVal)
			{
				
				parent.ReloadActiveTab()
				parent.$("#jstree").jstree("refresh");
				window.parent.CloseDialog(0);
			},
			
			function (fail) {
				window.parent.alertMessage(resources_Warning, fail.responseText, resources_Ok);
				parent.ReloadActiveTab();
				
			});
		
		
	}
	
}
 	
function UploadMultiOnRecord() {
	var browserInfo = getBrowserInfo();
	if (browserInfo === "MSIE 9") {
		GetMainParentWindow(window).alertMessage(resources_Warning,
				resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} else {
		var folderId;
		var url = "";
		var defaultContentTypeId = "";
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "") {
			folderId = getQuerystring("folderId");
		} else {
			folderId = selectedFolderId;
		}

		window.parent.sessionStorage.backToUrl = window.location.href;
		url = "/Upload/UploadMultiple.html?folderId=" + folderId + "&UseFM=yes&RecordMulti=yes";
		OpenDialog('DialogIframe', 'DialogDiv', url, '700',
				'400', resources_UploadMultipleFiles, false,function(){fillFilesForUpload()});

	}

}

function ScanMultiOnRecord() {
	var browserInfo = getBrowserInfo();
	if (browserInfo === "MSIE 9") {
		GetMainParentWindow(window).alertMessage(resources_Warning,
				resurces_VersionDoesntSupportMultipleUpload, resources_Ok);
	} else {
		var folderId;
		var url = "";
		var defaultContentTypeId = "";
		if (typeof (selectedFolderId) == "undefined" || selectedFolderId == "") {
			folderId = getQuerystring("folderId");
		} else {
			folderId = selectedFolderId;
		}
		
		window.parent.sessionStorage.backToUrl = window.location.href;
		
		url = "Upload/ScanDocument.html?folderId=" + folderId + "&UseFM=yes&RecordScan=true";
		OpenDialog('DialogIframe', 'DialogDiv', url, '850',
				'500', resources_UploadMultipleFiles, false,function(){fillFilesForUpload()});
		
	}
	
}
	
	
	

