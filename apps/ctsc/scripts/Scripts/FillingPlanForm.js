$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ActionsUrlHidden").val('CTSC?C='); 

$(document).ready(function () {
    ShowMask();
    BuildMenu(document.getElementById('TokenHidden').value, 'FillingPlanForm.html&UseFM=yes', GetQueryString('DocumentCategoryId'),GetQueryString('StatusId'), 'apps/ctsc/images/Resources/', 'tb_Actions');
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'FilingPlanList&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        LoadTree(data);
        HideMask();
    }).fail(function () {
        HideMask();
    });
    setTimeout(function () { $("#TokenHidden").focus(); }, 300);

    var html = "<li onclick='window.parent.CloseDialog();'><a><i class='icon icon-close' title='" + resources_Cancel + "' />";
    html += "<span>" + resources_Cancel + "</span></a></li>";
    $("#tb_Actions .site-toolbar").append(html);
});

function LoadTreeTreeObjects( ) {
	window.parent.CloseDialog();
	window.parent.refreshGrid(); 
	}

function LoadTree(data) {
    CreateTree("jstree", TreeObjects(data));
}

function TreeObjects(data) {
    var arrayCollection = [];
    var rootNode = {};
    rootNode.parent = "#";
    rootNode.text = resources_FilingPlan;
    rootNode.id = "-1";
    rootNode.icon = '';
    rootNode.data = null;
    arrayCollection.push(rootNode);
    for (var i = 0; i < data.length; i++) {
    	if(data[i].Id){
	        var extraParams = {};
	        extraParams.Id = data[i].Id;
	        extraParams.ParentId = data[i].ParentId;
	        extraParams.Name = data[i].Name;
	        extraParams.Description = data[i].Description;
	        extraParams.Type = data[i].Type;
	        extraParams.Order = data[i].Order;
	        extraParams.AddedById = data[i].AddedById;
	
	        var obj = {};
	        if (data[i].ParentId != null) {
	            obj.parent = data[i].ParentId;
	        } else {
	            obj.parent = "-1";
	        }
	        obj.text = data[i].Name;
	        obj.id = data[i].Id;
	        if (data[i].Type == 1) {
	            obj.icon = 'apps/ctsc/images/Resources/Cabinet.svg';
	        } else if (data[i].Type == 2) {
	            obj.icon = 'apps/ctsc/images/Resources/Shelve.svg';
	        } else if (data[i].Type == 3) {
	            obj.icon = 'apps/ctsc/images/Resources/Box.svg';
	        } else if (data[i].Type == 4) {
	            obj.icon = 'apps/ctsc/images/Resources/Binder.svg';
	        }
	
	        obj.data = extraParams;
	
	        arrayCollection.push(obj);
	    }
    }
    return arrayCollection;
}

function CreateTree(id, data) {
    $('#' + id).jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(data)
            }
    })
        .bind("loaded.jstree", function (event, data) {
            $(this).jstree("open_all");
        })
        .bind("select_node.jstree", function (event, data) {
            //ShowMenu(data.node, data.node.data);
        }).bind("refresh.jstree", function (event, data) {
            //$(this).jstree("open_all");
            $('#jstree').jstree("open_node", selectedNode);
        })
        .bind("dblclick.jstree", function (event) {
            var tree = $(this).jstree();
            var node = tree.get_node(event.target);
            FillFilingPlan(node);
        });
}

function RefreshTree(data, parentId) {
    $('#jstree').jstree(true).settings.core.data = TreeObjects(data);
    $('#jstree').jstree(true).refresh();
    $('#jstree').jstree("open_all");
}

var selectedNode;
function Add() {
    var node = $('#jstree').jstree().get_selected(true)[0];
    selectedNode = node;
    var parentId = '';
    var parentTye = '';
    var to = resources_FilingPlan;
    if (node != null && node.parent != "#") {
        parentId = node.data.Id;
        parentTye = node.data.Type;
        to = node.data.Name;
    }
    if (parentTye != 4) {
        var url = showPage+'Templates/FillingPlanAddEdit.html&UseFM=yes&Id=&ParentId=' + parentId + '&ParentType=' + parentTye;
        OpenWindow('DialogIframe', 'DialogDiv', url, 400, 300, resources_AddTo + ' [' + to + ']', false, false);
    }
    else {
        Alert(resources_CantAddChildrenToNode);
    }
}

function Delete() {
    var node = $('#jstree').jstree().get_selected(true)[0];
    if (node != null && node.parent != "#") {
        window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function () {
            DeleteFilingConfirmation();
        }, null, true);
    } else {
        Alert(resource_SelectLeafNode);
    }
}

function DeleteFilingConfirmation() {
    if (window.parent.$('#ContactGcIdHidden').val() != $('#jstree').jstree().get_selected(true)[0].data.AddedById) {
        Alert(resources_YouCantDeleteNode + " " + resources_NodeAddedByAnotherUser);
    }
    else {
        if ($('#jstree').jstree().get_selected(true)[0].children.length == 0) {
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'DeleteFilingPlan&token=' + document.getElementById("TokenHidden").value + '&id=' + $('#jstree').jstree().get_selected(true)[0].data.Id
            }).then(function (data) {
                RefreshTree(data);
            });
        } else {
            Alert(resources_YouCantDeleteNode + " " + resources_NodeHasChildren);
        }
    }
}

function Choose() {
    var node = $('#jstree').jstree().get_selected(true)[0];
    FillFilingPlan(node);
}

function FillFilingPlan(node) {
    if (node != null && node.parent != "#" && node.data.Type == 4) {
        var names = node.data.Name;
        for (var i = 0; i < node.parents.length; i++) {
            if (node.parents[i] != '#' && node.parents[i] != "-1") {
                names = $('#' + node.parents[i] + '_anchor').text() + '#' + names;
            }
        }
        if (parent.window.frames['ifr_AttributesTab']) {
	        parent.window.frames['ifr_AttributesTab'].FillFilingPlanFromControl(node.data.Id, names);
	        window.parent.CloseDialog();
    	} else {
    		closeOriginalFolderRequest(node.data.Id, names);
    	}
    } else {
        Alert(resources_SelectBinder);
    }
}

function closeOriginalFolderRequest(nodeId, names) {
	var requestId = GetQueryString('requestId');
	var data = GetQueryString("data");
	$.ajax({
		url: 'CTSC?C=closeoriginalfolderrequest&requestId=' + requestId + "&nodeId=" + nodeId + "&names=" + names.replace(/#/gi, "/"),
		cache: false,
		type:"POST",
		success:function() {
			
		}
	});
    window.parent.CloseDialog();
	window.parent.refreshGrid(); 
}

function Edit() {
    var node = $('#jstree').jstree().get_selected(true)[0];
    if (node != null && node.parent != "#") {
        if (window.parent.$('#ContactGcIdHidden').val() != $('#jstree').jstree().get_selected(true)[0].data.AddedById) {
            Alert(resources_YouCantEditeNode + " " + resources_NodeAddedByAnotherUser);
        }
        else {
            var url = showPage + 'Templates/FillingPlanAddEdit.html&UseFM=yes&Id=' + node.data.Id;
            OpenWindow('DialogIframe', 'DialogDiv', url, 400, 300, resources_Edit + ' [' + node.data.Name + ']', false, false);
        }
    } else {
        Alert(resources_PleaseSelectANode);
    }
}