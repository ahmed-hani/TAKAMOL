var Store = [];
var SelectedIndex = [];

$(document).ready(function () {
    $('#AddStructureLi').hide();
    if (getQuerystring("DocumentCategoryId", '') == '13' && getQuerystring("Multi", '') == 'true') {
        BuildCurrentStructureContactsTree();
    } else {
        if (getQuerystring('Internal', "") == "true") {
            InternalStructure();
        } else {
            $('#AddStructureLi').show();
            ExternalSrtucture();
        }
    }

    if (getQuerystring('isTransferMultipleForm') == 'true') {
        $(".ContentWithoutToolbarAddressBook").css("height", "calc(100% - 76px)");
    }

    //Search();
    //if (getQuerystring('isCarbon', "") == "true") {
    //    $('#FilterInput').scombobox({
    //        beforeOpen: function () {
    //            ScomboboxRelativeToParent(this);
    //        }
    //    });
    //    SearchCategories();
    //} else {
    //    $('#FilterInput').hide();
    //}

    var to = false;
    $('#jstreeSearch').on('keyup', function () {
        if (to) { clearTimeout(to); }
        to = setTimeout(function () {
            var v = $('#jstreeSearch').val();
            $('#jstreeAddressBook').jstree(true).search(v);
        }, 250);
    });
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
    var withDesignated = ((getQuerystring('isCarbon', "") == "true") ? false : true);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllIExternalStructures?token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        //BuildGrid(data);
        var isMulti = false;
        if (getQuerystring('Multi') == "true") {
            isMulti = true;
        }
        LoadTree(data, false, isMulti, true);

    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function InternalStructure() {
    var isDelegationSelection = ((getQuerystring('isDelegation', "") == "") ? false : true);
    if (isDelegationSelection) {
        var structureGctId = getQuerystring("structureGctId", "");
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetStructureContacts?structureGctId=' + structureGctId,
            cache: false
        }).then(function (data) {
            var isMulti = false;
            if (getQuerystring('Multi') == "true") {
                isMulti = true;
            }
            LoadTree(data, isDelegationSelection, isMulti, false);
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    } else {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllInternalStructuresAndContacts?token=' + document.getElementById("TokenHidden").value,
            cache: false
        }).then(function (data) {
            var isMulti = false;
            if (getQuerystring('Multi') == "true") {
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
            return true;
        }
    }
    return false;
}

function Submit() {

    var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    var isDelegationSelection = ((getQuerystring('isDelegation', "") == "") ? false : true);
    if (checked_ids.length > 0) {
        if (getQuerystring('isTransferMultipleForm') == 'true') {
            window.parent.BuildGridMultiple(checked_ids, isDelegationSelection, Store);

        } else if (getQuerystring('Multi') == 'true') {
            var names = '';
            var ids = '';
            if (getQuerystring('Favorite') !== "true") {
                if (getQuerystring("transferForm", "") == "true") {
                    window.parent.ClearMultiSelect(getQuerystring('DivName'));
                    window.parent.document.getElementById(getQuerystring('DivName')).html = '';
                } else {
                    window.parent.frames[getQuerystring('FrameName')].ClearMultiSelect(getQuerystring('DivName'));
                    $('#' + getQuerystring('FrameName')).contents().find('#' + getQuerystring('DivName') + ' div').remove();
                    window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('DivName')).html = '';
                }
            }
            for (var i = 0; i < checked_ids.length; i++) {
                var currentObj = null;
                if (isDelegationSelection) {
                    currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
                } else {
                    currentObj = $.grep(Store, function (e) { return e.Id == checked_ids[i]; });
                }
                if (ids == '') {
                    ids = currentObj[0].GctId;
                    names = currentObj[0].Name;
                } else {
                    ids = ids + ',' + currentObj[0].GctId;
                    names = names + '/' + currentObj[0].Name;
                }
                if (getQuerystring('Favorite') !== "true") {
                    if (getQuerystring("transferForm", "") == "true") {
                        window.parent.writediv(currentObj[0].Name, currentObj[0].GctId, getQuerystring('DivName'), getQuerystring('ValueField'), getQuerystring('Prefix'));
                    } else {
                        window.parent.frames[getQuerystring('FrameName')].writediv(currentObj[0].Name, currentObj[0].GctId, getQuerystring('DivName'), getQuerystring('ValueField'), getQuerystring('Prefix'));
                    }
                }
            }
            if (getQuerystring('Favorite') !== "true") {
                if (getQuerystring("transferForm", "") == "true") {
                    window.parent.document.getElementById(getQuerystring('ValueField')).value = ids;
                    window.parent.document.getElementById(getQuerystring('TextField')).value = names;
                } else {
                    window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('ValueField')).value = ids;
                    window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('TextField')).value = names;
                }
            } else {
                window.parent.frames[getQuerystring('FrameName')].AddRows(ids, names);
            }
        } else {
            var currentObj = null;
            if (isDelegationSelection) {
                currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[0]; });
            } else {
                currentObj = $.grep(Store, function (e) { return e.Id == checked_ids[0]; });
            }
            if (getQuerystring("transferForm", "") == "true") {
                window.parent.document.getElementById(getQuerystring('ValueField')).value = currentObj[0].GctId;
                window.parent.document.getElementById(getQuerystring('TextField')).value = currentObj[0].Name;
                if (getQuerystring('DivName') != '' && getQuerystring('DivName') != null) {
                    window.parent.document.getElementById(getQuerystring('DivName')).value = currentObj[0].Name;
                }
            } else {
                window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('ValueField')).value = currentObj[0].GctId;
                window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('TextField')).value = currentObj[0].Name;
                if (getQuerystring('DivName') != '' && getQuerystring('DivName') != null) {
                    window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('DivName')).value = currentObj[0].Name;
                }

                if (getQuerystring('isDelegation', '') !== "") {
                    window.parent.frames[getQuerystring('FrameName')].SelectedContactName = currentObj[0].Name;
                }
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
                'animation': 0,
                'strings': { 'Loading ...': resources_Loading },
            }
    }).bind("loaded.jstree", function (event, data) {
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
    });
}

function LoadTree(data, isDelegationSelection, isMulti, isExternal) {

    var arrayCollection = [];
    var categories = [];
    var gctIds = [];
    if (!isMulti) {
        $("#jstreeAddressBookAll").hide();
    }
    if (getQuerystring('Favorite') !== "true") {
        if (getQuerystring('FrameName') != '') {
            if (typeof (window.parent.frames[getQuerystring('FrameName')]) != "undefined") {
                if (window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('ValueField')).value != '' &&
                window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('ValueField')).value != null) {
                    gctIds = window.parent.frames[getQuerystring('FrameName')].document.getElementById(getQuerystring('ValueField')).value.toString().split(',');
                }
            }
        } else {
            if (window.parent.document.getElementById(getQuerystring('ValueField')).value != '' &&
            window.parent.document.getElementById(getQuerystring('ValueField')).value != null) {
                gctIds = window.parent.document.getElementById(getQuerystring('ValueField')).value.toString().split(',');
            }
        }
    } else {
        var store = window.parent.frames[getQuerystring('FrameName')].Store;
        if (store != null && store != undefined) {
            for (var index = 0; index < store.length; index++) {
                if (store[index].Removed === false) {
                    gctIds.push(store[index].GctId);
                }
            }
        }
    }


    for (var i = 0; i < data.length; i++) {
        var isShow = true;
        var iconNode = "Styles/" + imagePath + "/Resources/Images/Organization.svg";
        if (isExternal) {
            iconNode = "Styles/" + imagePath + "/Resources/Images/Organization.svg";
        }
        if (getQuerystring("DocumentCategoryId", '') == '13' && isMulti == true) {
            isShow = true;
        } else {
            if (data[i].IsContact && getQuerystring('ShowContact') != "true") {
                isShow = false;
            }
        }
        if (data[i].IsCustomStructure && getQuerystring('ShowCustomStructure') != "true") {
            isShow = false;
        }
        if (data[i].ForGrouping) {
            isShow = false;
        }
        if (data[i].ParentId !== null) {
            var parents = $.grep(data, function (e) { return (e.Id == data[i].ParentId && !e.ForGrouping); });
            if (parents.length == 0) {
                isShow = false;
            }
        }
        if (isShow && data[i].GctId != parseInt(document.getElementById("ContactGcIdHidden").value)) {
            if (data[i].IsContact) {
                iconNode = "Styles/" + imagePath + "/Resources/Images/owner.svg";
            }
            var newObj = null;
            var stateNode = { "selected": false };
            if (ContactAlreadySelected(data[i].GctId, gctIds)) {
                stateNode = { "selected": true };
            }


            var name = '';
            if ($('#ShowStructureCodeHidden').val().toLocaleLowerCase() === 'true') {
                if (calendarLanguage.toLowerCase() == "ar") {
                    name = (data[i].IsContact != true ? data[i].Code + "-" : "") + data[i].FullNameAr;
                } else {
                    name = (data[i].IsContact != true ? data[i].Code + "-" : "") + data[i].FullName;
                }
            } else {
                if (calendarLanguage.toLowerCase() == "ar") {
                    name = data[i].FullNameAr;
                } else {
                    name = data[i].FullName;
                }
            }

            if (isDelegationSelection) {
                newObj = { "id": data[i].GctId, "parent": '#', "text": name, "icon": "Styles/" + imagePath + "/Resources/Images/UserEntity.svg", "data": JSON.stringify(data[i]), "state": stateNode };
            } else {
                var stcGctId = "";
                if (data[i].IsContact || data[i].ParentId != null) {
                    var stcObj = $.grep(data, function (e) { return (e.Id == data[i].ParentId && !e.IsContact); });
                    if (stcObj.length > 0) {
                        stcGctId = stcObj[0].GctId;
                    }
                }
                newObj = { "id": data[i].Id + "_" + data[i].GctId, "parent": ((data[i].ParentId == null) ? "#" : data[i].ParentId + "_" + stcGctId), "text": name, "icon": iconNode, "data": JSON.stringify(data[i]), "state": stateNode };
            }
            Store.push({
                Id: data[i].Id + "_" + data[i].GctId,
                GctId: data[i].GctId,
                Name: name,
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

function AddStructure() {

    var checked_ids = [];
    checked_ids = $("#jstreeAddressBook").jstree("get_checked", null, true);
    if (checked_ids.length < 2) {
        var id = '';
        if (checked_ids.length === 1) {
            id = checked_ids[0].split('_')[0];
        }
        var url = 'AddStructureForm.aspx?FrameName=' + window.name + '&ParentId=' + id;
        window.OpenWindow('DialogIframe', 'DialogDiv', url, 720, 320, resources_AddStructure, false, false, Refresh);
    } else {
        Alert(resources_NoRowsSelected);
    }
}

function Refresh() {
    CloseDialog();
    window.location.href = window.location.href.replace('#', '');
}