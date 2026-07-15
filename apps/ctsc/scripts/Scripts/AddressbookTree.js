var Store = [];
var SelectedIndex = [];

$(document).ready(function () {


//    if (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && GetQueryString("Multi", '') == 'true') {
//        BuildCurrentStructureContactsTree();
//    } else {
	if (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && GetQueryString("Multi", '') == 'true' && GetQueryString("isCarbon")=="true") {
		InternalStructure();
	} else {
        if (GetQueryString('Internal', "") == "true") {
            InternalStructure();
        } else {
            ExternalSrtucture();
        }
    }
    //Search();
    //if (GetQueryString('isCarbon', "") == "true") {
    //    $('#FilterInput').scombobox({
    //        beforeOpen: function () {
    //            ScomboboxRelativeToParent(this);
    //        }
    //    });
    //    SearchCategories();
    //} else {
    //    $('#FilterInput').hide();
    //}
	
	if ((GetQueryString("DocumentCategoryId", '') == 'Incoming' && GetQueryString("ValueField","") == "SendingEntityHidden") || (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && GetQueryString("ValueField","") == "ReceivingEntityHidden") )
		$('#CreateLi').show();
	
    var to = false;
    $('#jstreeSearch').on('keydown', function(e) {
	    if (e.which == 13) {
	    	e.preventDefault();
	    }
	});
    $('#jstreeSearch').on('input', function () {
        if (to) { clearTimeout(to); }
        to = setTimeout(function () {
            var v = $('#jstreeSearch').val();
            $('#jstreeAddressBook').jstree(true).search(v);
        }, 250);
    });
    $('#form1').show();
});

function BuildCurrentStructureContactsTree() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'StructureContacts?token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        LoadTree(data, false, true, false);
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function ExternalSrtucture() {
    var withDesignated = ((GetQueryString('isCarbon', "") == "true") ? false : true);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllIExternalStructures&token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        //BuildGrid(data);
        var isMulti = false;
        if (GetQueryString('Multi') == "true") {
            isMulti = true;
        }
        LoadTree(data, false, isMulti, true);

    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function InternalStructure() {
    //var withDesignated = ((GetQueryString('isCarbon', "") == "true") ? false : true);
	//alert();
    var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
    if (isDelegationSelection) {
        var structureGctId = GetQueryString("structureGctId", "");
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetStructureContacts&structureGctId=' + structureGctId,
            cache: false
        }).then(function (data) {
            //BuildGrid(data);
            var isMulti = false;
            if (GetQueryString('Multi') == "true") {
                isMulti = true;
            }
            LoadTree(data, isDelegationSelection, isMulti, false);
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    } else {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllInternalStructuresAndContacts&token=' + document.getElementById("TokenHidden").value,
            cache: false
        }).then(function (data) {
            //BuildGrid(data);
            var isMulti = false;
            if (GetQueryString('Multi') == "true") {
                isMulti = true;
            }
            LoadTree(data, false, isMulti, false);
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    }
}


function ContactAlreadySelected(gctid, gctIds) {
    for (var i = 0; i < gctIds.length; i++) {
        if (gctIds[i] == gctid) {
//            SelectedIndex.push(index);
            return true;
        }
    }
    return false;
}

function Submit() {
	var isCC = GetQueryString('isCarbon', "") == "true";
    var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    var isDelegationSelection = ((GetQueryString('isDelegation', "") == "") ? false : true);
    if (checked_ids.length > 0) {
        if (GetQueryString('Multi') == 'true') {
            var names = '';
            var ids = '';
            var isContacts = '';
            window.parent.frames[GetQueryString('FrameName')].ClearMultiSelect(GetQueryString('DivName'));
            $('#' + GetQueryString('FrameName')).contents().find('#' + GetQueryString('DivName') + ' div').remove();
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).html = '';
            for (var i = 0; i < checked_ids.length; i++) {
                var currentObj = null;
                if (isDelegationSelection) {
                    currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                } else {
                    currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                }
                console.log(currentObj[0].IsContact)
                if (ids == '') {
                    ids = currentObj[0].GctId; //Store[SelectedIndex[i]].GctId;
                    names = currentObj[0].Name;
                    isContacts = currentObj[0].IsContact;//MHA
                } else {
                    ids = ids + ',' + currentObj[0].GctId;
                    names = names + '/' + currentObj[0].Name;
                    isContacts = isContacts + '/' + currentObj[0].IsContact;//MHA
                }

                window.parent.frames[GetQueryString('FrameName')].writediv(currentObj[0].Name, currentObj[0].GctId, GetQueryString('DivName'), GetQueryString('ValueField'), GetQueryString('Prefix'));
            }
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = ids;
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = names;
            if(isCC)//MHA
            {
            	window.parent.frames[GetQueryString('FrameName')].document.getElementById('CarbonCopyIsContactHidden').value = isContacts;
        	}
        } else {
            var currentObj = null;
            if (isDelegationSelection) {
                currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[0]; });
            } else {
                currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[0]; });
            }
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = currentObj[0].GctId;
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = currentObj[0].Name;
            if (GetQueryString('DivName') != '' && GetQueryString('DivName') != null) {
                window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).value = currentObj[0].Name;
            }

            if (GetQueryString('isDelegation', '') !== "") {
                window.parent.frames[GetQueryString('FrameName')].SelectedContactName = currentObj[0].Name;
            }
            //MBA
            if(GetQueryString('eval', '') !== "")
        	{
            	var userId =  window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value;
            	window.parent.frames[GetQueryString('FrameName')].LoadStructuresCombo(userId);
        	}

        }
        window.parent.CloseDialog();
    } else {
        Alert(resources_NoRowsSelected);
    }
}

function CreateTree(id, data, isMulti) {

    $('#' + id).jstree({
        'plugins':
            ["wholerow", "search", "checkbox", "ui", "html_data"],
        'types' : {
            'types': {
            'disabled' : { 
                  'check_node' : false, 
                  'uncheck_node' : false 
                } 
            }
        },  
        'animation': 0,
        'search': {
            'show_only_matches': true,
            'show_only_matches_children': true
        },
        "checkbox": {
            'keep_selected_style': false,
            'three_state': false
        },
        'core':
            {
                data: eval(data),
                multiple: isMulti,
                'strings': { 'Loading ...': resources_Loading }
            }
    }).bind("loaded.jstree", function (event, data) {
        //$(this).jstree("open_all");
        // $('#' + id).jstree("open_all");
        $('#' + id).jstree(true).open_node(-1);
    }).bind("select_node.jstree", function (event, data) {
        if (data.node.parent != '#') {

        }
    }).bind("changed.jstree", function (event, data) {
        if (data.action == "deselect_node") {
            checkedAll = false;
            $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
            $("#anchorAll").removeClass("jstree-clicked");
            $("#AllChk").attr("selected", "false");
        } else if (data.action == "select_node") {
            if (data.instance.get_json('#', { "flat": true }).length == data.selected.length) {
                checkedAll = true;
                $("#wholeRowAll").addClass("jstree-wholerow-clicked");
                $("#anchorAll").addClass("jstree-clicked");
                $("#AllChk").attr("selected", "true");
            }
        }
    }).bind("dblclick.jstree", function (event) {
//    	   var node = $(event.target).closest("li");
//    	   var data = node.data("jstree");
    	   // Do my action
    	Submit();
    	});


    //.bind('before.jstree', function (event, data) {
    //    switch (data.plugin) {
    //        case 'checkbox':
    //            if (data.inst.is_leaf(data.args[0])) {
    //                return false;
    //            }
    //            break;
    //        default:
    //            break;
    //    }
    //})

}

function LoadTree(data, isDelegationSelection, isMulti, isExternal) {

    var arrayCollection = [];// [{ "id": -1, "parent": "#", "text": resources_AddressBook, "icon": '', "data": '' }];
    var categories = [];
    var gctIds = [];
    if (!isMulti) {
        $("#jstreeAddressBookAll").hide();
    }
    if (window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != '' && window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != null) {
        gctIds = window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value.toString().split(',');
    }
    for (var i = 0; i < data.length; i++) {
        var isShow = true;
        var iconNode = "apps/ctsc/images/Resources/organisation.png";
        if (isExternal) {
            iconNode = "apps/ctsc/images/Resources/organisation.png";
        }
        if (GetQueryString("DocumentCategoryId", '') == 'Outgoing' && isMulti == true) {
        	if(data[i].IsContact =="true")
        		if(GetQueryString("isCarbon") == "false")
        			isShow = false;
        } else {
        if (data[i].IsContact== "true" && GetQueryString('ShowContact') != "true") {
            isShow = false;
            }
        }
        if (data[i].IsCustomStructure== "true" && GetQueryString('ShowCustomStructure') != "true") {
            isShow = false;
        }
        if (data[i].ForGrouping== "true") {
            isShow = false;
        }
        if (data[i].ParentId != '' && data[i].ParentId != null) {
            var parents = $.grep(data, function (e) { return (e.GctId == data[i].ParentId && !e.ForGrouping); });
            if (parents.length == 0) {
                isShow = false;
            }
        }
        if (isShow && (!isDelegationSelection || (isDelegationSelection && data[i].GctId != parseInt(document.getElementById("ContactGcIdHidden").value)))) {
            if (data[i].IsContact == "true") {
                iconNode = "apps/ctsc/images/Resources/business-contact.png";
            }
            var newObj = null;
            var stateNode = { "selected": false };
            if (ContactAlreadySelected(data[i].GctId, gctIds)) {
                stateNode = { "selected": true };
            }
            if(data[i].Disabled == "true")
        	{
            	stateNode = { "disabled": true };
        	}
            
            if (isDelegationSelection) {
                newObj = { "id": data[i].GctId, "parent": '#', "text": ((calendarLanguage.toLowerCase() == "ar") ? data[i].FullNameAr : data[i].FullName), "icon": "apps/ctsc/images/Resources/business-contact.png", "data": JSON.stringify(data[i]), "state": stateNode };
            } else {
                newObj = { "id": data[i].GctId, "parent": ((data[i].ParentId == null) ? "#" : data[i].ParentId), "text": ((calendarLanguage.toLowerCase() == "ar") ? data[i].FullNameAr : data[i].FullName), "icon": iconNode, "data": JSON.stringify(data[i]), "state": stateNode };
            }
            Store.push({
                Id: data[i].Id,
                GctId: data[i].GctId,
                Name: ((calendarLanguage.toLowerCase() == "ar") ? data[i].FullNameAr : data[i].FullName),
                IsContact: data[i].IsContact,
                Type: '',
                Code: data[i].Code
            });
            arrayCollection.push(newObj);
        }
    }
    CreateTree("jstreeAddressBook", arrayCollection, isMulti);
}
var checkedAll = false;
function SelectAllTreeNode() {
    if (!checkedAll) {
        checkedAll = true;
        $("#jstreeAddressBook").jstree("check_all");
        $("#wholeRowAll").addClass("jstree-wholerow-clicked");
        $("#anchorAll").addClass("jstree-clicked");
        $("#AllChk").attr("selected", "true");
    } else {
        checkedAll = false;
        $("#jstreeAddressBook").jstree("uncheck_all");
        $("#wholeRowAll").removeClass("jstree-wholerow-clicked");
        $("#anchorAll").removeClass("jstree-clicked");
        $("#AllChk").attr("selected", "false");
    }

}

//daf
function CreateNew() {
    var url = showPage + 'Templates/AddExternalStructureForm.html&UseFM=yes';
    OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), 400, resources_AddExternalStructure, false, false);
}