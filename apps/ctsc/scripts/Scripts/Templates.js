﻿$('#DocumentCatgeoryHidden').val(GetQueryString('documentCategory'))

$(document).ready(function () {
	debugger
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'TemplatesNew&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + GetQueryString('documentCategory') + '&documentId=' + GetQueryString('DocumentId')  + '&transferId=' + GetQueryString('TransferId')+'&IsTemplate=true',
        cache: false
    }).then(function (data) {
    	debugger;
        LoadTree(data);
        HideMask();
    });
});
// mfd - issue m335
var tapped=false;
var tappedTemplatePath = "";
function LoadTree(objects) {
	
	debugger
    $('#jstreeInbox').jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(TreeObjects(objects))
            }
    })
        .bind("loaded.jstree", function (event, data) {
            $(this).jstree("open_all");
        })
        .bind("select_node.jstree", function (event, data) {

        })
        .bind("dblclick.jstree", function (event) {
debugger
            var tree = $(this).jstree();
            var node = tree.get_node(event.target);
            if (node.data.IsFile) {
                Save(node.data.Path , node.data.Name,node.data.ID);
            }
        	// mfd - issue m335 ->
        }).bind("touchend",function(event){
            if(!tapped){
                var tree = $(this).jstree();
                var node = tree.get_node(event.target);
                tappedTemplatePath=node.data.Path;
                tapped=setTimeout(function(){
                    tapped=null
                },500);
            }else{
                clearTimeout(tapped);
                tapped=null
                var tree = $(this).jstree();
                var node = tree.get_node(event.target);
                if(node.data.Path==tappedTemplatePath){
                    if (node.data.IsFile) {
                        Save(node.data.Path , node.data.Name, node.data.ID);
                    }
                }else{
                    tappedTemplatePath=node.data.Path;
                }
            }
        });
    	// mfd - issue m335 <-
}

function TreeObjects(data) {
    var arrayCollection = [];
    for (var i = 0; i < data.length; i++) {
        var extraParams = {};
        extraParams.IsFile = data[i].IsFile;
        extraParams.ID = data[i].ID;
        extraParams.Path = data[i].Path;
        extraParams.Name = data[i].Name;
        extraParams.ParentId = data[i].ParentId;
        var obj = {};
        obj.id = data[i].Path;

        if (data[i].ParentId != "") {
            obj.parent = data[i].ParentId;
        } else {
            obj.parent = "#";
        }
        obj.text = data[i].Name;
        if (data[i].IsFile) {
            obj.icon = 'apps/ctsc/images/Resources/Word.svg';
        } else {
            obj.icon = 'apps/ctsc/images/Resources/FolderTree.svg';
        }
        obj.data = extraParams;
        arrayCollection.push(obj);

    }
    return arrayCollection;
}

var templatePath = '';

function Save(path,name,ID) {
	debugger;
	if(GetQueryString('fromTransferForm') == 'true'){
		var category = $('#DocumentCatgeoryHidden').val();
		// mfd - issue m297
		$.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AttachTemplate&token=' + document.getElementById("TokenHidden").value + '&templatePath=' + path + '&DocumentId=' + GetQueryString('DocumentId')+ '&templateName=' + name,
            cache: false
        }).then(function (data) {
            var url = showPage + 'Templates/FillBookmarksPage.html&UseFM=yes&DocumentId=' + GetQueryString('DocumentId')
            +'&DocumentCategoryId=' + category + '&templatePath=' + path 
            + '&fromTransferForm=' + GetQueryString('fromTransferForm')+'&attachIds='+data
            + '&FileName=' + name+'&FolderView='+GetQueryString('FolderView');
            window.location = url;
        }).fail(function (xhr) {
            HideMask();
        });
	}
	else{
		if (GetQueryString('DocumentId') != '' && GetQueryString('DocumentId') != null) {
	        templatePath = path;
	        ShowConfirmation(resources_Complete, resources_CompleteIncomingDocumentConfirmation, function () { 
	        	CompleteDocumentOrTaskFunctionUpdated(true,path); }, function () { CompleteDocumentOrTaskFunctionUpdated(false,path); });
	    } else {
	        ShowMask();
	        var category = $('#DocumentCatgeoryHidden').val();
	        $.ajax({
	            url: document.getElementById("ActionsUrlHidden").value + 'CreateCorrespondenceByTemplate'
	            +'&token=' + document.getElementById("TokenHidden").value 
	            + '&documentCategory=' + category + '&templatePath=' + path + '&templateID=' + ID 
	            + '&TransferId=' + GetQueryString('TransferId')
	            + '&nodeId=' + document.getElementById("NodeId").value 
                + '&FileName=' + name,
	            cache: false
	        }).then(function (data) {
	            window.parent.RefreshTree();
	            HideMask();
	            debugger
//	            var url = showPage + 'Templates/FillBookmarksPage.html&UseFM=yes&FolderView='+data.FolderView+'&DocumentId=' + data.documentID + '&TransferId='+data.TransferId+'&DocumentCategoryId=' + category + '&StatusId=Created&templatePath=' + path;
	            var url = showPage + 'Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&NodeId='+document.getElementById("NodeId").value+'&FolderView='+data.FolderView+'&DocumentId=' + data.documentID + '&TransferId='+data.TransferId+'&DocumentCategoryId=' + category + '&StatusId=Created'+ '&Category_name='+ID;

	            window.location = url;
	        }).fail(function (xhr) {
	            HideMask();
	        });
	    }
	}
}

function CompleteDocumentOrTaskFunction(complete, path) {
	//JMS 2017-01-05_15-38-55
	debugger;
	var gridFrameId = GetQueryString('frameId');
    ShowMask();
    if (complete) {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask&token=' + document.getElementById('TokenHidden').value + '&transferId=' + GetQueryString('TransferId') + '&delegatedUserGctId='+GetQueryString('delegatedUserGctId'),
            success:function(data) ////JMS 2017-01-05_15-38-55
            {
            	window.parent.RefreshTree();
            	window.parent.frames[gridFrameId].refreshGrid();
            }
        });
    }
    var category = $('#DocumentCatgeoryHidden').val();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CreateCorrespondenceByTemplate&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category + '&templatePath=' + templatePath + '&TransferId=' + GetQueryString('TransferId')+'&delegatedUserGctId='+GetQueryString('delegatedUserGctId'),
        cache: false
    }).then(function (data) {
    	linkedDocIds = [];
        linkedDocIds.push(GetQueryString('DocumentId'));
    	 var postedData = JSON.stringify({
             token: $("#TokenHidden").val(),
             currentDocumentId: data,
             isLink: '',
             linkedDocumentIds: linkedDocIds,
             delegateFor: GetQueryString("delegateId")
         });
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddLinkedMail',
            type: "POST",
            data: {"data": postedData},
            dataType: "json",
            processData: true
        }).then(function (result) {
            HideMask();
            var url = showPage + 'Templates/FillBookmarksPage.html&UseFM=yes&FolderView='+GetQueryString('FolderView')+'&DocumentId=' + data + '&TransferId='+result.AddLinkedMail+'&DocumentCategoryId=' + category + '&StatusId=Created&templatePath=' + path + '&fromCreateDraft=true';
            window.location = url;
        });
    });
}

function Upload() {
    if ($('#jstreeInbox').jstree().get_selected(true).length > 0) {
        var selectedNode = $('#jstreeInbox').jstree().get_selected(true)[0].data;
        if (selectedNode.IsFile) {
        	debugger;
        	Save(selectedNode.Path , selectedNode.Name , selectedNode.ID);
        } else {
            Alert(resources_SelectATemplate);
        }

    } else {
        Alert(resources_SelectATemplate);
    }

}

function CompleteDocumentOrTaskFunctionUpdated(complete, path,name) {
	debugger;
	//JMS -- 2017-01-04_14-31-02
	var fromWhere = GetQueryString('fromWhere');
	//JMS -- 2017-01-04_14-31-02
    ShowMask();
    if (complete) {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask&token=' + document.getElementById('TokenHidden').value + '&transferId=' + GetQueryString('TransferId') + '&delegatedUserGctId='+GetQueryString('delegatedUserGctId')+ '&FileName=' + name
        });
    }
    var category = $('#DocumentCatgeoryHidden').val();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CreateCorrespondenceByTemplate&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category + '&templatePath=' + templatePath + '&TransferId=' + GetQueryString('TransferId')+'&delegatedUserGctId='+GetQueryString('delegatedUserGctId')+ '&FileName=' + name+"&fromWhere="+fromWhere,
        cache: false
    }).then(function (data) {
    	linkedDocIds = [];
        linkedDocIds.push(GetQueryString('DocumentId'));
    	 var postedData = JSON.stringify({
             token: $("#TokenHidden").val(),
             currentDocumentId: data,
             isLink: '',
             linkedDocumentIds: linkedDocIds,
             delegateFor: GetQueryString("delegateId")
         });
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddLinkedMail',
            type: "POST",
            data: {"data": postedData},
            dataType: "json",
            processData: true
        }).then(function (result) {
            HideMask();
            var url = showPage + 'Templates/FillBookmarksPage.html&UseFM=yes&FolderView='+GetQueryString('FolderView')+'&DocumentId=' + data + '&TransferId='+result.AddLinkedMail+'&DocumentCategoryId=' + category + '&StatusId=Created&templatePath=' + path + '&fromCreateDraft=true&FileName=' + name;
            window.location = url;
        });
    });
}

