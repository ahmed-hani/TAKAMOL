var vpFilter=""
var vInitPath = "";
var vCurPath = "";
var vSelPath = "";
var vView = "";
var vAccessMode = "";
var vWidth = 0;
var vSelItem;
var vSel;
var vOField = "";

var record = null;
var field = null;



function selectName(obj) {
  if (vSelItem != null) vSelItem.className = '';
  vSelItem = obj;
  vSelItem.className = 'sel';
  vSelPath = obj.innerHTML;
}

function openFile(vFile) {
  try {
    var vFN = document.getElementById('FileName').value;
    
    if (vFN == '') {
      return;
    }
    
    if (vFN.substr(0, 2) == '*.') {
      vpFilter = vFN;
      openDir(document.getElementById('CurrentPath').innerHTML, vFN);
      return;
    }
  
    
    
    if (vAccessMode == 'open' || vAccessMode == 'save') {
      var vPath = vCurPath.substr(vInitPath.length);
      if (vPath.substr(0, 1) == '\\') vPath = vPath.substr(1);
      
      if (vAccessMode == 'open') {
        if (vOField == '' || vOField.substr(0, 1) == '$') {
          vOField = 'csFileOpen';
        }
        //vOpener.getElementById(vOField).setAttribute('csFullPath', vCurPath + '/' + vFN);
        field.setControlValue(vInitPath+vPath + '/' + vFN);
      }
      
      if (vAccessMode == 'save') {
        if (vOField == '' || vOField.substr(0, 1) == '$') {
          vOField = 'csFileSave';
        }
        var vFileList = document.getElementById('csFileList').innerHTML;
        if (vFileList.indexOf(vFN.toLowerCase()) > -1) {
          if (!confirm(vFN + ": ${tr.FileAlreadyExistsWantToReplaceIt}")) return;
        }
        field.setControlValue(vInitPath+vPath + '/' + vFN);
      }
      
      
      Assistants.closeAssistant(window);
      
      return;
    } 
    
    var vIndex = document.getElementById('OpenerIndex').value;
    var vSrc = vFile.getAttribute('csPath');
    if (vIndex != '{OpenerIndex)' && vIndex != '') {
      vRange = vOpener.selection.createRange();
      vNewHtml = '<ecs:ILELT csImgRef="' + vSrc + '"><img src="' + vSrc + '" contentEditable="true" onresizeend="fResize();" /></ecs:ILELT>';
      vRange.pasteHTML(vNewHtml);
    } else {
      var vOpnFlds = document.getElementById('OpenerFields').value;
      field.setControlValue(vSrc);
      
    } 
    Assistants.closeAssistant(window);
  }
  catch (e) {
    alert(e.description);
  }
}

var xmlHttp = XmlHttp.create();
var bAsync = true;


function openDir(vPath, vFilter) {
  var vUrl = 'ShowDir?Template=webcomp/Files&path=' + vPath + '&InitPath=' + vInitPath;
  if (vFilter == null || vFilter == undefined) {
    if (vpFilter != '') vUrl += '&Filter=' + vpFilter;
  } else {
    vUrl += '&Filter=' + vFilter;
    vpFilter = vFilter;
  }
  vUrl += '&View=' + vView;
  xmlHttp.open('POST', vUrl, bAsync);
  xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
  xmlHttp.setRequestHeader('charset', 'UTF-8');
  var vSib = document.getElementById('FileList');
	if (bAsync) {
		xmlHttp.onreadystatechange = function () {
			if (xmlHttp.readyState == 4) done(xmlHttp, vSib);
		}
		vSib.innerHTML = 'Loading...';
	}
  xmlHttp.send(null);
  document.getElementById('CurrentPath').innerHTML = vPath;
  vCurPath = vPath;
}

function done(xmlHttp, vOutDiv) {
  var vStr = xmlHttp.responseText;
  vOutDiv.innerHTML = vStr;
}


function selectFile(vPath) {
  document.getElementById('FileName').value = vPath;
}

function doInitFS(filter, view, accessMode, openerField) {
  vpFilter=filter;
  if (vpFilter == "$" + filter) 
    vpFilter = "";
  vInitPath = "";
  vCurPath = "";
  vSelPath = "";
  vView = view;
  vAccessMode = accessMode;
  vWidth = 150;
  vSelItem;
  vSel;
  vOField = openerField;
  
  var vElt = document.getElementById('ResCurPath');
  if (vElt != null) {
    vInitPath = document.getElementById('ResCurPath').innerHTML; 
    document.getElementById('CurrentPath').innerHTML = vInitPath;
    vCurPath = vInitPath;
  }
  if (vAccessMode == 'save') {
    document.getElementById('btnOpenSave').value = '${tr.Save}';
  } 
}


function initField() {
  field = Assistants.getCurrentField(window);
}

function doFS_NewDir() {
  var vDir = prompt('${tr.Folder}', '');
  if (vDir == null || vDir == '') return;
  var vFileList = document.getElementById('csFileList').innerHTML;
  if (vFileList.indexOf(vDir.toLowerCase()) > -1) {
    alert(vDir + ": ${tr.FolderAlreadyExists}");
    return;
  }
  var vUrl = 'NewDir.dfl?Path=' + vCurPath + '&Name=' + vDir;
  xmlHttp.open('POST', vUrl, !vIE);
  xmlHttp.send(null);
  openDir(vCurPath);
}

function doFS_Delete() {
  if (vSelItem == null) {
    alert('${tr.PleaseChooseAFileOrDirectory}');
    return;
  }
  var vPath = vSelItem.getAttribute('csPath');
  if (vPath == null || vPath == undefined) return;
  
  if (!confirm(vPath + "${tr._Delete_}")) return; 
  var vUrl = 'DeleteFile.dfl?Path=' + vPath;
  xmlHttp.open('POST', vUrl, !vIE);
  xmlHttp.send(null);
  openDir(vCurPath);
}

function doViewDetail() {
  vView = 'detail';
  openDir(vCurPath, vpFilter);
}

function doViewList() {
  vView = 'list';
  openDir(vCurPath, vpFilter);
}

function doViewThumbs() {
  vView = 'thumbs';
  openDir(vCurPath, vpFilter);
}

