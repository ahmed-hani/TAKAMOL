﻿var viewportwidth, viewportheight, viewport;

var v_folderId = '';
 
var TaskNode = function (data) {
    var attributes = data.split('~');
    this.Id = attributes[0];
    this.Purpose = attributes[1];
    this.Structure = attributes[2];
    this.User = attributes[3];
    this.TransferDate = attributes[4];
    this.DueDate = attributes[5];
    this.CompletedDate = attributes[6];
    this.ActionDate = attributes[7];
    this.IsCC = attributes[8];
    this.IconClass = attributes[9];
    this.ColorClass = attributes[10];
    this.accepted = attributes[11];
    this.rejected = attributes[12];
    this.isLinked     = attributes[13];
    this.FolderId     = attributes[14];
    v_folderId 		  = attributes[14];
    this.acceptedName =  attributes[15];
    this.LinkType =  attributes[17];
    this.transferStatus =  attributes[18];
    this.originaldocuments =  attributes[19];
    this.CorresPlace =  attributes[20];
}

var Log = {
    elem: false,
    write: function (text) {
        if (!this.elem)
            this.elem = document.getElementById('log');
        this.elem.innerHTML = text;
        // this.elem.style.right = (700 - this.elem.offsetWidth / 2) + 'px';
    }
};

get = function (id) {
    return document.getElementById(id);
};

stringExists = function (data, keyword) {
    var pos = data.indexOf(keyword);
    if (eval(pos == -1))
        return false;
    else
        return true;
};

getWindowSize = function () {
    if (typeof window.innerWidth != 'undefined') {
        viewportwidth = window.innerWidth;
        viewportheight = window.innerHeight;
    } else if (typeof document.documentElement != 'undefined'
        && typeof document.documentElement.clientWidth != 'undefined'
        && document.documentElement.clientWidth != 0) {
        viewportwidth = document.documentElement.clientWidth;
        viewportheight = document.documentElement.clientHeight;
    } else {
        viewportwidth = document.getElementsByTagName('body')[0].clientWidth;
        viewportheight = document.getElementsByTagName('body')[0].clientHeight;
    }
};

expandCanvas = function () {
    viewport = get('infovis');
    logconsole = get('log');
    getWindowSize();
    viewport.style.width = viewportwidth + 'px';
    viewport.style.height = viewportheight - 109 + 'px';
};
createHelpLegend = function () {
    var legendeTitle = document.getElementById("HdLegendeTitle").value;
    return new Tip('imghelp', {
        title: legendeTitle,
        target: 'imghelp',
        style: 'default',
        showOn: 'click',
        ajax: {
            url: 'help.aspx',
            options: {
                onComplete: function (transport) {
                    // you could do something here after the ajax call is finished
                }
            }
        },
        hideOn: { element: 'closeButton', event: 'click' },
        width: 'auto',
        hook: { target: 'bottomLeft', tip: 'topRight' },
        stem: { position: 'topRight', width: 12, height: 12 },
        offset: { x: 0, y: 0 }
    });
};

function OpenTaskWindow(transferId) {
	var documentCategory = document.getElementById("DocumentCategoryId").value;
    var url = "ShowPage?Template=apps/ects/visualtracking/Tasks.html&UseFM=yes&TransferId=" + transferId+"&DocumentCategoryId="+documentCategory;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 480, 420, resources_TaskInformation, false, false);
}

function OpenDocumentWindow(documentId) {
	var type = "";
	var linkingTypeField = document.getElementById("linkingType");
	if(linkingTypeField)
	{
		type = linkingTypeField.value;
	}
    var url = "ShowPage?Template=apps/ects/visualtracking/DocumentDetails.html&UseFM=yes&DocumentId=" + documentId + "&linkType=" + type;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 480, 420, resources_DocumentInformation, false, false);
}

function OpenDocumentWindowForGeneralSearch(documentId) {
	var type = "";
	var linkingTypeField = document.getElementById("linkingType");
	if(linkingTypeField)
	{
		type = linkingTypeField.value;
	}
    var url = "ShowPage?Template=apps/ctsc/templates/errors/E403_Page_cantView.html" ;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 480, 420, resources_DocumentInformation, false, false);
}

function OpenNotes() {
	debugger;
	console.log(v_folderId);
	console.log(TaskNode.data);
    var url = "ShowPage?Template=apps/ects/visualtracking/NotesList.html&UseFM=yes&docId=" + v_folderId + "&ViewMode=True";
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 480, 420, resources_Notes, false, false);
}