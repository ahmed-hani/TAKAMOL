$("#DocumentIdHidden").val(GetQueryString("DocumentId"));
$("#TransferIdHidden").val(GetQueryString("TransferId"));

$(document).ready(function () {
    var url = document.getElementById("ActionsUrlHidden").value + 'GetDocumentAttachements';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val()
    });
    CallWebMethod(url, data, function (data) {
        LoadTreeAttachments(data.GetDocumentAttachementsResult);
    }, function (error) {
        alert(error);
    });


    CreateTree('jstreeDMSTree');


    //$(document).on('dnd_stop.vakata', function (data, element, helper, event) {
    //    //alert(1);
    //    //alert(2);
    //});
});
var attachmentsDragged = [];
function CreateTree(id) {
    //data.sort(compare);
    $('#' + id).jstree({
        plugins:
           ["wholerow", "dnd"],
        'core': {
            'check_callback': function (op, node, par, pos, more) {
                var obj = par.data != null ? JSON.parse(par.data[0]) : null;
                if (node.data == null || (more && more.dnd && (op === 'move_node' || op === 'copy_node') && typeof (node.data.Id) == "undefined")
                    || (par.data != null && obj.Type == 2) || par.id == "#" || par.id == "1") {
                    return false;
                }
                if (op === 'copy_node') {
                    attachmentsDragged.push({
                        Type: node.children.length > 0 ? 1 : 2,//SPFolder OR SPFile,
                        Name: node.text,
                        ParentUrl: obj.Url,
                        Id: node.id,
                        nodeId: par.id
                    });
                    for (var i = 0; i < node.children.length; i++) {
                        var childNode = $("#jstreeAttachmentsTree").jstree(true).get_node(node.children[i]);
                        console.log(childNode)
                        attachmentsDragged.push({
                            Type: 2,//SPFile,
                            Name: childNode.text,
                            ParentUrl: obj.Url + "/" + node.text
                        });
                    }
                }
                //attachmentsDragged.push(node);
                return true;
            },
            'data': {
                'type': 'POST',
//                'contentType': 'application/json; charset=utf-8',
                'url': function (node) {
                    return node.id === '#' ? document.getElementById("ActionsUrlHidden").value + 'GetDMSChildElement' :
                        document.getElementById("ActionsUrlHidden").value + 'GetDMSChildElementById';
                },
                "data": function (node) {
                    return node.id === '#' ?
                     JSON.parse(JSON.stringify({ token: $("#TokenHidden").val() })) :
                     JSON.parse(JSON.stringify({ token: $("#TokenHidden").val(), elementId: node.id, type: JSON.parse(node.data[0]).Type }));
                },
                "success": function (new_data) {
                    if (typeof (new_data.GetDMSChildElementByIdResult) != "undefined") {
                        new_data.d = JSON.parse(JSON.stringify(new_data.GetDMSChildElementByIdResult).replace(/\[\]/g, "true"));
//                        console.log(new_data);
                        if (new_data.d == null) {
                            new_data.d = [];
                        }
                        return new_data;
                    }
                    new_data.d = JSON.parse(JSON.stringify(new_data.GetDMSChildElementResult).replace(/\[\]/g, "true"));
//                    console.log(new_data.d);
                    return new_data;//.GetDMSChildElementResult;
                },
                "error": function (new_data) {
                    return new_data;
                }
            }

        }
    }).bind("loaded.jstree", function (event, data) {
        //$(this).jstree("open_all");
        //$("#jstreeDMSIntegration").jstree("open_all");
        $(".CabinetFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".OpenedSubFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();

    }).bind("select_node.jstree", function (event, data) {
        //var obj = {};
        //obj[data.node.id] = data.node.text;
        //selectedNode.push(obj);

    }).on("move_node.jstree", function (e, data) {
        alert(1);
        attachmentsDragged.push(data.node);
    }).on('open_node.jstree', function (event, data) {
        $(".CabinetFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".OpenedSubFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
    }).on('load_node.jstree', function (event, data) {
        $(".CabinetFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".OpenedSubFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
    });
}


function LoadTreeAttachments(data) {
    CreateTreeAttachments("jstreeAttachmentsTree", TreeObjects(data));
}
function TreeObjects(data) {
//	console.log(data)
    var arrayCollection = [];
    for (var i = 0; i < data.length; i++) {
    	
        var extraParams = {};
        extraParams.IsFile = data[i].IsFile;
        extraParams.FullPath = data[i].FullPath;
        extraParams.IsOriginalMail = data[i].IsOriginalMail;
        extraParams.ItemId = data[i].ItemId;
        extraParams.SiteId = data[i].SiteId;
        extraParams.ListId = data[i].ListId;
        extraParams.FileGuid = data[i].FileGuid;
        extraParams.WebId = data[i].WebId;
        extraParams.ParentAttachmentId = data[i].ParentAttachmentId;
        extraParams.CreatedBy = data[i].CreatedBy;
        extraParams.SiteUrl = data[i].SiteUrl;

        var obj = {};
        if (data[i].Id == '-1') {
            extraParams.Id = data[i].FolderId;
            obj.id = 'folder_' + data[i].FolderId;
        } else {
            extraParams.Id = data[i].Id;
            obj.id = 'file_' + data[i].Id;
        }

        if (data[i].ParentAttachmentId != null) {
            obj.parent = 'folder_' + data[i].ParentAttachmentId;
        } else {
            obj.parent = "#";
        }

        if (data[i].Name == "Original Mail") {
            obj.text = resources_OriginalMail;
        }
        else if (data[i].Name == "Attachments") {
            obj.text = resources_Attachments;
        }
        else {
            obj.text = data[i].Name;
        }

        if (data[i].IsFile == "true") {
            obj.icon = 'apps/ctsc/images/Resources/pdf.png';
        } else {
            obj.icon = 'apps/ctsc/images/Resources/folderTree.png';
        }
        obj.data = extraParams;
        arrayCollection.push(obj);

    }
    return arrayCollection;
}

function compare(a, b) {
    if (a.data && b.data) {
        if (a.data.IsFile && !b.data.IsFile) {
            return 1;
        }
        if (!a.data.IsFile && b.data.IsFile) {
            return -1;
        }
        if ((a.data.IsFile && b.data.IsFile) || (!a.data.IsFile && !b.data.IsFile)) {
            if (a.parent === '#' && b.parent === '#') {
                if (a.text === resources_Attachments) {
                    //a > b so b will appear first b is the Original Mail
                    return 1;
                }
                else {
                    return -1;
                }
            }
            if (a.text.toLowerCase() < b.text.toLowerCase()) {
                return -1;
            }
            if (a.text.toLowerCase() > b.text.toLowerCase()) {
                return 1;
            }
            return 0;
        }
    }
}

function CreateTreeAttachments(id, data) {
    data.sort(compare);
    $('#' + id).jstree({
        plugins:
            ["wholerow", "dnd"],
        'core':
            {
                'check_callback': function (op, node, par, pos, more) {
                    if (more && more.dnd && (op === 'move_node' || op === 'copy_node')) {
                        return false;
                    }
                    return true;
                },
                data: eval(data)
            },
        "dnd": {
            "drag_finish": function (data) {
                alert("DRAG OK");
            },
            "drop_finish": function () {
                alert("DROP");
            }

        }
    }).bind("loaded.jstree", function (event, data) {
        //$(this).jstree("open_all");
        $("#jstreeAttachmentsTree").jstree("open_all");
    }).bind("select_node.jstree", function (event, data) {

    });

    setTimeout(function () {
        $("#jstreeAttachmentsTree").jstree("open_all");
    }, 1500);
}

function Submit() {
    if (attachmentsDragged.length == 0) {
        Alert(resources_NoFilesSelected);
    } else {
        window.parent.ShowConfirmation(resources_Complete, resources_CompleteConfirmation, function () {
//            var url = document.getElementById("ActionsUrlHidden").value + "CompleteAndArchiveDocument";
            var postedData = JSON.stringify({
                token: $("#TokenHidden").val(),
                transferId: $("#TransferIdHidden").val(),
                mappedDocuments: attachmentsDragged
            });
//            window.parent.ShowMask();
//            CallWebMethod(url, postedData, function (retVal) {
//                window.parent.HideMask();
//                GetHomeParentWindow(window).ReBuildGridInActiveTab();
//                GetHomeParentWindow(window).RefreshTree(false);
//                GetHomeParentWindow(window).CloseDialog();
//            }, function (fail) {
//                window.parent.HideMask();
//            });
        	$.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'CompleteAndArchiveDocument',
                type: "POST",
                data: {"data": postedData},
//                contentType: "application/json; charset=utf-8",
                dataType: "json",
                processData: true
            }).then(function (result) {
            	window.parent.HideMask();
//              GetHomeParentWindow(window).ReBuildGridInActiveTab();
//              GetHomeParentWindow(window).RefreshTree(false);
//              GetHomeParentWindow(window).CloseDialog();
              window.parent.CloseDialog();
              GetHomeParentWindow(window.parent).RefreshTree(false);
              GetHomeParentWindow(window.parent).ReBuildGridInActiveTab();
              
              
            }).fail(function (result) {
            	window.parent.HideMask();
            });
        }, null);
    }
}

function Refresh() {

//    window.location.href = window.location.href;
	var dmsFrame = window.parent.document.getElementById("DialogIframe");
    dmsFrame.src = dmsFrame.src;
}