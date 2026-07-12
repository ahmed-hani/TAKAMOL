var Store = [];
var SelectedIndex = [];

$('#ActionsUrlHidden').val('CTSC?C=')
$('#TokenHidden').val("${se.ctsUserId}")

$(document).ready(function () {

    if (GetQueryString('Internal', "") == "true") {
        InternalStructure();
    } else {
        ExternalSrtucture();
    }
    Search();
    if (GetQueryString('isCarbon', "") == "true") {
        $('#FilterInput').scombobox();
        SearchCategories();
    } else {
        $('#FilterInput').hide();
    }
});

function ExternalSrtucture() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllIExternalStructures&token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        BuildGrid(data);
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function InternalStructure() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddressBookAllInternalStructuresAndContacts&token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        BuildGrid(data);
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function Search() {
    $('#searchfield').on('keyup', function () {
        if ('' != this.value) {
            var indexItem = 0;
            var array = [];
            var reg = new RegExp(this.value.toLowerCase(), 'i');
            $('#table tbody').find('tr').each(function () {
                indexItem += 1;
                var $me = $(this);
                if (!$me.children('td').text().toLowerCase().match(reg)) {
                    if (!array.contains(indexItem)) {
                        $me.hide();
                    }
                } else {
                    if (!array.contains(indexItem)) {
                        array.push(indexItem);
                        $me.show();
                    }
                }
            });
        } else {
            $('#table tbody').find('tr').each(function () {
                $(this).show();
            });
        }
    });
}

function SearchCategories() {
    $('#FilterInput').on('change', function () {
        if ('' != this.value) {
            var indexItem = 0;
            var array = [];
            var reg = new RegExp($('#FilterInput').find(":selected").val().toLowerCase(), 'i');
            $('#table tbody').find('tr').each(function () {
                indexItem += 1;
                var $me = $(this);
                if (!$me.children('td').text().toLowerCase().match(reg)) {
                    if (!array.contains(indexItem)) {
                        $me.hide();
                    }
                } else {
                    if (!array.contains(indexItem)) {
                        array.push(indexItem);
                        $me.show();
                    }
                }
            });
        } else {
            $('#table tbody').find('tr').each(function () {
                $(this).show();
            });
        }
    });
}

function ShowTr(isContact, isCustomStructure) {
    if (isContact == true && GetQueryString('ShowContact') != "true") {
        return false;
    }
    if (isCustomStructure && GetQueryString('ShowCustomStructure') != "true") {
        return false;
    }
    return true;
}

function BuildGrid(data) {
    for (var i = 0; i < data.length; i++) {
        Store = [];
        var html = '';
        html += "<thead><tr class='Header'>";
        html += "<th></th>";
        //html += "<th>" + resources_Code + "</th>";        
        html += "<th>" + resources_Name + "</th>";
        html += "<th>" + resources_ParentStructure + "</th>";
        if (GetQueryString('isCarbon', "") == "true") {
            html += "<th>" + resources_Contact + "</th>";
            //html += "<th>" + resources_CustomGroup + "</th>";
        }
        html += "<th ></th>";
        html += "<th class='Hidden'>" + resources_Type + "</th>";
        html += "<th class='Hidden'>" + resources_All + "</th>";

        html += "</tr></thead><tbody>";

        var gctIds = [];
        if (window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != '' && window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value != null) {
            gctIds = window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value.toString().split(',');
        }
        var pushedCounter = 0;
        for (var i = 0; i < data.length; i++) {

            var isContact = false;
            var isCustomStructure = false;
            var type = 'Structures';
            if (data[i].IsContact == 'true') {
                isContact = true;
                type = 'Contacts';
            } else if (data[i].IsCustomStructure == 'true') {
                type = 'CustomGroup';
                isCustomStructure = true;
            }
            if (ShowTr(isContact, isCustomStructure)) {
                var name = data[i].FullName;
                if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                    var name = data[i].FullNameAr;
                }

                Store.push({
                    GctId: data[i].GctId,
                    Name: name,
                    IsContact: isContact,
                    Type: type,
                    Code: data[i].Code
                });

                var parentStructure = "";
                if (data[i].ParentId !== null) {
                    var result = $.grep(data, function (e) { return e.GctId == data[i].ParentId; });
                    console.log(result);
                    parentStructure = result[0].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        parentStructure = result[0].FullNameAr;
                    }
                }
                var fullPath = '';
                var parentId = data[i].ParentId;
                while (parentId != null) {
                    var result = $.grep(data, function (e) { return e.GctId == parentId; });
                    var tmpParent = result[0].FullName;
                    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                        tmpParent = result[0].FullNameAr;
                    }
                    fullPath += tmpParent + ",";
                    parentId = result[0].ParentId;
                }
                fullPath = (fullPath !== "") ? fullPath.substr(0, fullPath.lastIndexOf(",")) : '';

                var active = '';
                if (ContactAlreadySelected(i, data[i].GctId, gctIds)) {
                    active = ' active';
                }
                html += "<tr class='body" + active + "' id='trbody_" + pushedCounter + "'>";
                if (active == '') {
                    html += "<td > <input type='checkbox' id='cho_" + pushedCounter + "'/></td>";
                } else {
                    html += "<td > <input type='checkbox' id='cho_" + pushedCounter + "' checked/></td>";
                }

                pushedCounter++;

                //html += "<td class='body'>" + data[i].Code + '</td>';                
                html += "<td class='body'>" + name + '</td>';
                html += "<td class='body'>" + parentStructure + '</td>';
                if (GetQueryString('isCarbon', "") == "true") {
                    html += "<td class='body'><input type='checkbox' " + ((isContact) ? "checked='checked'" : "") + " disabled readonly></td>";
                    //html += "<td class='body'><input type='checkbox' " + ((isCustomStructure) ? "checked='checked'" : "") + " disabled readonly></td>";
                }
                html += "<td class='body'><a href='#' onclick=\"showFullPath('" + fullPath + "')\"><img src='apps/ctsc/images/Resources/file-tree.png' /></a></td>";
                html += "<td class='body Hidden'>" + type + '</td>';
                html += "<td class='body Hidden'>" + resources_All + "</td>";
                html += '</tr>';
            }
        }

        html += '</tbody>';

        $('#table').html(html);

        HideMask();

        $('#table').find('tr').click(function () {
            if (this.className != 'Header') {
                var id = this.id.split('_')[1];
                if (GetQueryString('Multi') != 'true') {
                    if ($(this).hasClass('active')) {
                        $(this).removeClass("active");
                        SelectedIndex.splice(SelectedIndex.indexOf(parseInt(id)), 1);
                        $('#cho_' + id).prop('checked', false);
                    } else {
                        $('#table tbody tr').removeClass("active");
                        $(this).addClass("active");
                        SelectedIndex = [];

                        SelectedIndex.push(parseInt(id));
                        $('#table tbody tr td input[type="checkbox"]').each(function () {
                            if (this.id != 'cho_' + id) {
                                $(this).prop('checked', false);
                            } else {
                                $(this).prop('checked', true);
                            }
                        });
                    }
                } else {
                    if ($(this).hasClass('active')) {
                        $(this).removeClass("active");
                        SelectedIndex.splice(SelectedIndex.indexOf(parseInt(id)), 1);
                        $('#cho_' + id).prop('checked', false);
                    } else {
                        $(this).addClass("active");
                        SelectedIndex.push(parseInt(id));
                        $('#cho_' + id).prop('checked', true);
                    }
                }
            }
        });
    }
}

function showFullPath(path) {
    var arrPath = path.split(',');
    $("#PathContainer").empty();
    var divContainer = $("#PathContainer");
    var tmpElem = divContainer;
    for (var i = arrPath.length - 1; i >= 0; i--) {
        var $ul = $("<ul>");
        if (i == arrPath.length - 1) {
            $ul = $("<ul>", { "class": "tree" });
        }
        var li = $("<li></li>").text(arrPath[i]);
        $ul.append(li);
        $(tmpElem).append($ul);
        tmpElem = li;
    }
    OpenWindowDiv("PathContainer", "400", "500", resources_FullPath, false, false);
}

function ContactAlreadySelected(index, gctid, gctIds) {
    for (var i = 0; i < gctIds.length; i++) {
        if (gctIds[i] == gctid) {
            SelectedIndex.push(index);
            return true;
        }
    }
    return false;
}

function Submit() {
    if (SelectedIndex.length > 0) {
    	var isCC = GetQueryString('isCarbon', "") == "true";
        if (GetQueryString('Multi') == 'true') {
            var names = '';
            var ids = '';
            var isContacts = '';
            window.parent.frames[GetQueryString('FrameName')].ClearMultiSelect(GetQueryString('DivName'));
            $('#' + GetQueryString('FrameName')).contents().find('#' + GetQueryString('DivName') + ' div').remove();
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).html = '';
            for (var i = 0; i < SelectedIndex.length; i++) {
            	console.log(Store[SelectedIndex[i]].IsContact)
                if (ids == '') {
                    ids = Store[SelectedIndex[i]].GctId;
                    names = Store[SelectedIndex[i]].Name;
                	isContacts = Store[SelectedIndex[i]].IsContact;//MHA
                } else {
                    ids = ids + ',' + Store[SelectedIndex[i]].GctId;
                    names = names + '/' + Store[SelectedIndex[i]].Name;
                    isContacts = isContacts + '/' + Store[SelectedIndex[i]].IsContact;//MHA
                }

                window.parent.frames[GetQueryString('FrameName')].writediv(Store[SelectedIndex[i]].Name, Store[SelectedIndex[i]].GctId, GetQueryString('DivName'), GetQueryString('ValueField'), GetQueryString('Prefix'));
            }
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = ids;
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = names;
            if(isCC)//MHA
            {
            	window.parent.frames[GetQueryString('FrameName')].document.getElementById('CarbonCopyIsContactHidden').value = isContacts;
        	}
        } else {
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('ValueField')).value = Store[SelectedIndex[0]].GctId;
            window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('TextField')).value = Store[SelectedIndex[0]].Name;
            if (GetQueryString('DivName') != '' && GetQueryString('DivName') != null) {
                window.parent.frames[GetQueryString('FrameName')].document.getElementById(GetQueryString('DivName')).value = Store[SelectedIndex[0]].Name;
            }

        }
        window.parent.CloseDialog();
    } else {
        Alert(resources_NoRowsSelected);
    }
}
