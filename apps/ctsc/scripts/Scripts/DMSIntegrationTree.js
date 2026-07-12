
var selectedNode = [];
var selectedNodeName = [];
var webId;
var siteId;

$(document).ready(function () {
    CreateTree("jstreeDMSIntegration");
});

function CreateTree(id) {
    //data.sort(compare);
    $('#' + id).jstree({
        plugins:
           ["wholerow", "checkbox"],
        'core': {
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
                    JSON.parse(JSON.stringify({ token: $("#TokenHidden").val(), elementId: node.id, type: JSON.parse( node.data[0]).Type }));
                },
                "success": function (new_data) {
                    if (typeof (new_data.GetDMSChildElementByIdResult) != "undefined") {
                        new_data.d = JSON.parse(JSON.stringify(new_data.GetDMSChildElementByIdResult).replace(/\[\]/g, "true"));
                        if (new_data.d == null) {
                            new_data.d = [];
                        }
                        return new_data;
                    }
                    new_data.d = JSON.parse(JSON.stringify(new_data.GetDMSChildElementResult).replace(/\[\]/g, "true"));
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
        $(".ClosedMainFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();

    }).bind("select_node.jstree", function (event, data) {
        //var obj = {};
        //obj[data.node.id] = data.node.text;
        //selectedNode.push(obj);

    }).on('open_node.jstree', function (event, data) {
        $(".CabinetFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".OpenedSubFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".ClosedMainFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
        $("#anchorAll").removeClass("jstree-clicked");
        $("#AllChk").attr("selected", "false");
    }).on('load_node.jstree', function (event, data) {
        $(".CabinetFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".OpenedSubFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        $(".ClosedMainFolder").parent(".jstree-anchor").find(".jstree-checkbox").hide();
        
    }).bind("changed.jstree", function (event, data) {
        if (data.action == "deselect_node") {
            checkedAll = false;
            $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
            $("#anchorAll").removeClass("jstree-clicked");
            $("#AllChk").attr("selected", "false");
        } else if (data.action == "select_node") {
//            if (data.instance.get_json('#', { "flat": true }).length == data.selected.length) {
                checkedAll = true;
                $("#wholeRowAll").addClass("jstree-wholerow-clicked");
                $("#anchorAll").addClass("jstree-clicked");
                $("#AllChk").attr("selected", "true");
//            }
        }
    });
}

function Submit() {
    var folderId = GetQueryString('folderId', "");
    var documentId = GetQueryString('DocumentId', "");
    var checked_ids = [];
    var AttachementsObject = JSON.parse(sessionStorage.getItem("AttachementsObject"));
    
    checked_ids = $("#jstreeDMSIntegration").jstree("get_checked", null, true);
    for (var i = 0; i < checked_ids.length; i++) {
        var node = $('#jstreeDMSIntegration').jstree().get_node(checked_ids[i]);
        var result = $.grep(AttachementsObject, function (e) { return (e.IsFile && e.Name.toLowerCase() == node.text.toLowerCase()); });
        if (result.length > 0) {
            Alert(resources_FileAlreadyExists);
            return false;
        }
        selectedNode.push(node.id);
        selectedNodeName.push(node.text);
//        webId = node.original.WebId;
//        siteId = node.original.SiteId;
    }
    if (checked_ids.length > 0) {
        window.parent.ShowMask();
        var data = {
            token: document.getElementById("TokenHidden").value,
            folderId: folderId,
            selectedNode: selectedNode,
            selectedNodeName: selectedNodeName,
            documentId: documentId,
//            webId: webId,
//            siteId: siteId
        };
        var postedData = JSON.stringify(data);

        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'UploadFromDMS',
            type: "POST",
            data: {"data": postedData},
            dataType: "json",
            processData: true
        }).then(function (result) {
        	window.parent.HideMask();
          sessionStorage.removeItem("AttachementsObject");
          window.parent.ifr_AttachementsTab.RefreshTree();
          window.parent.CloseDialog();
          
        }).fail(function (result) {
        	window.parent.HideMask();
        });
    } else {
        Alert(resource_SelectLeafNode);
    }

}