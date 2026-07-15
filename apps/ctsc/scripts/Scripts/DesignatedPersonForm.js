var Store = [];
var Index = 0;
var RecordCount = 0;

$('#TokenHidden').val("${se.ctsUserId}");
$("#ActionsUrlHidden").val('CTSC?C='); 

$(document).ready(function () {
    $('#DesignatedPersonInput').scombobox();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'LoadStructures&GctIds=' + GetQueryString('structures')
        		+ '&From='+ GetQueryString('From') + "&DocumentCategory=" + GetQueryString('DocumentCategoryId') 
    }).then(function (result) {

        var htmlStructures = "<option value='0'></option>";
        for (var i = 0; i < result.length ; i++) {
            var name = result[i].FullName;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                name = result[i].FullNameAr;
            }
            htmlStructures += "<option value=" + result[i].Code + "-" + result[i].GctId + ">" + name + "</option>";
        }

        $('#StructureInput').html(htmlStructures);
        $('#StructureInput').scombobox();

        //$('#StructureInput input').prop("disabled", true);

        //FillDesignatedContacts($('#StructureInput').find(":selected").val().split('-')[1]);

        $('#StructureInput').change(function () {
            if ($('#StructureInput').find(":selected").val() == 0) {
                $('#DesignatedPersonInput').html('');
                $('#DesignatedPersonInput').scombobox();
            } else {
                $('#DesignatedPersonInput').html('');
                FillDesignatedContacts($('#StructureInput').find(":selected").val().split('-')[1]);
            }
        });

        //Add previously selected persons
        var ids = [];
        var storeData = [];
        if (GetQueryString('From') == 'sender') {
            ids = window.parent.frames['ifr_AttributesTab'].document.getElementById('SenderHidden').value;
            storeData = window.parent.frames['ifr_AttributesTab'].sendingEntities;
        }
        if (GetQueryString('From') == 'receiver') {
            ids = window.parent.frames['ifr_AttributesTab'].document.getElementById('ReceiverHidden').value;
            storeData = window.parent.frames['ifr_AttributesTab'].receivingEntities;
        }
        FillExistingPersons(storeData, ids);
    });

    if (GetQueryString("isInternal", "") == "true") {
        $("#createNewPerson").hide();
        $("#editPerson").hide();
    }
    $('#form1').show();
});

function FillExistingPersons(data, ids) {
    if (ids != '') {
        var idArray = ids.split('/');
        var store = [];
        var chosenPerson = [];
        for (var i = 0; i < data.length; i++) {
            for (var j = 0; j < idArray.length; j++) {
                if (data[i].GctId == idArray[j]) {
                    chosenPerson.push(data[i]);
                }
            }
        }
        for (var j = 0; j < chosenPerson.length; j++) {
            for (var i = 0; i < data.length; i++) {
                if (chosenPerson[j].ParentId == data[i].Id && !data[i].IsContact) {
                    RecordCount = RecordCount + 1;
                    var tr = document.createElement("tr");
                    tr.id = 'trbody_' + Index;
                    tr.className = "UnderlineRow";
                    Store.push({
                        StuctureGctId: data[i].GctId,
                        StuctureCode: data[i].Code,
                        ContactName: chosenPerson[j].FullName,
                        ContactGctId: chosenPerson[j].GctId
                    });
                    ///append check box to table
                    //var checkBoxTd = document.createElement("td");
                    //var checkBox = document.createElement("input");
                    //checkBox.type = 'checkbox';
                    //checkBox.id = "cho_" + Index;
                    //checkBoxTd.appendChild(checkBox);
                    //tr.appendChild(checkBoxTd);


                    CreateTd(tr, data[i].Code);
                    CreateTd(tr, data[i].FullName);
                    CreateTd(tr, chosenPerson[j].FullName);

                    var deleteImageTd = document.createElement("td");
                    deleteImageTd.className = "body";

                    var deleteImage = document.createElement("img");
                    deleteImage.src = 'apps/ctsc/images/Resources/InboxActionMenu_deleteCorrespondence.png';
                    deleteImage.id = "deleteimage_" + Index;
                    deleteImageTd.appendChild(deleteImage);

                    tr.appendChild(deleteImageTd);

                    CreateHiddenTd(tr, $('#DesignatedPersonInput').find(":selected").val());
                    CreateHiddenTd(tr, $('#StructureInput').find(":selected").val().split('-')[1]);

                    $("#table tbody").append(tr);

                    //$(tr).click(function () {
                    //    $('#table tbody tr').removeClass("active");
                    //    $(this).addClass("active");
                    //    var trId = this.id.split('_')[1];
                    //    $('#table tbody tr td input[type="checkbox"]').each(function () {
                    //        if (this.id != 'cho_' + trId) {
                    //            $(this).prop('checked', false);
                    //        }
                    //        else {
                    //            $(this).prop('checked', true);
                    //        }
                    //    });
                    //});

                    $(deleteImage).click(function () {
                        Remove(parseInt(this.id.split('_')[1]));
                    });
                    Index++;
                    break;
                }
            }
        }
    }
}

function FillDesignatedContacts(structureGctId) {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DesignatedPersonList&token=' + document.getElementById("TokenHidden").value + '&structureGctId=' + structureGctId + '&language=en'
        		+ '&From='+ GetQueryString('From') + "&DocumentCategory=" + GetQueryString('DocumentCategoryId'),
	cache : false
    }).then(function (result) {
        $('#DesignatedPersonInput').html('');
        $('#DesignatedPersonInput').scombobox();

        var htmlPersons = "<option value='0'></option>";
        for (var i = 0; i < result.length; i++) {
            var name = result[i].FullName;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                var name = result[i].FullNameAr;
            }

            htmlPersons += "<option value=" + result[i].GctId + ">" + name + "</option>";
        }
        //$('#DesignatedPersonInput .scombobox-list').remove();
        $('#DesignatedPersonInput select').html(htmlPersons);
        $('#DesignatedPersonInput').scombobox();
    });

}

function Submit() {
    //if (Store.length > 0) {

    if (Store.length == 0 ){//&& ($("#DesignatedPersonInput").scombobox('val') === '' || $("#DesignatedPersonInput").scombobox('val') == '0')) {
        Alert(resources_AddToListFirst);
        return false;
    }

    var ids = '';
    var names = '';
    for (var i = 0; i < Store.length; i++) {
        if (ids == '') {
            ids = Store[i].ContactGctId;
            names = Store[i].ContactName;
        } else {
            ids = ids + '/' + Store[i].ContactGctId;
            names = names + ',' + Store[i].ContactName;
        }
    }
    if (GetQueryString('From') == 'sender') {
        window.parent.frames['ifr_AttributesTab'].document.getElementById('SenderInput').value = names;
        window.parent.frames['ifr_AttributesTab'].document.getElementById('SenderHidden').value = ids;
    }

    if (GetQueryString('From') == 'receiver') {
        window.parent.frames['ifr_AttributesTab'].document.getElementById('ReceiverInput').value = names;
        window.parent.frames['ifr_AttributesTab'].document.getElementById('ReceiverHidden').value = ids;
    }
    window.parent.CloseDialog();
    //}
}

function AddDesignated() {
    if ($('#StructureInput').find(":selected").val() != '' && $('#StructureInput').find(":selected").val() != 0 && $('#DesignatedPersonInput').find(":selected").val() != '' && $('#DesignatedPersonInput').find(":selected").val() != 0 && typeof ($('#DesignatedPersonInput').find(":selected").val()) != "undefined") {
        for (var i = 0; i < Store.length; i++) {
            if (Store[i].StuctureGctId == $('#StructureInput').find(":selected").val().split('-')[1]) {
                Alert(resources_YouAlreadyAddedDesignatedPerson);
                return;
            }
        }

        Store.push({
            StructuraName: $('#StructureInput').find(":selected").text(), StuctureGctId: $('#StructureInput').find(":selected").val().split('-')[1], StuctureCode: $('#StructureInput').find(":selected").val().split('-')[0],
            ContactName: $('#DesignatedPersonInput').find(":selected").text(), ContactGctId: $('#DesignatedPersonInput').find(":selected").val()
        });
        RecordCount = RecordCount + 1;
        var tr = document.createElement("tr");
        tr.id = 'trbody_' + Index;
        tr.className = "UnderlineRow";
 
        CreateTd(tr, $('#StructureInput').find(":selected").val().split('-')[0]);
        CreateTd(tr, $('#StructureInput').find(":selected").text());
        CreateTd(tr, $('#DesignatedPersonInput').find(":selected").text());

        var deleteImageTd = document.createElement("td");
        deleteImageTd.className = "body";

        var deleteImage = document.createElement("img");
        deleteImage.src = 'apps/ctsc/images/Resources/CloseGrey.png';
        deleteImage.id = "deleteimage_" + Index;
        deleteImageTd.appendChild(deleteImage);

        tr.appendChild(deleteImageTd);

        CreateHiddenTd(tr, $('#DesignatedPersonInput').find(":selected").val());
        CreateHiddenTd(tr, $('#StructureInput').find(":selected").val().split('-')[1]);

        $("#table tbody").append(tr);

        //$(tr).click(function () {
        //    $('#table tbody tr').removeClass("active");
        //    $(this).addClass("active");
        //    var trId = this.id.split('_')[1];
        //    $('#table tbody tr td input[type="checkbox"]').each(function () {
        //        if (this.id != 'cho_' + trId) {
        //            $(this).prop('checked', false);
        //        }
        //        else {
        //            $(this).prop('checked', true);
        //        }
        //    });
        //});

        $(deleteImage).click(function () {
            Remove(parseInt(this.id.split('_')[1]));
            ClearControls();
        });

        ClearControls();
        Index++;
    } else {
        Alert(resources_SelectDesignatedPerson);
    }
}

function ClearControls() {
    //$("#DesignatedPersonInput select.input option[value=0]").attr("selected", true);
    $('#DesignatedPersonInput').html('');
    $('#DesignatedPersonInput').scombobox();


    $("#StructureInput select.input option[value=0]").attr("selected", true);
    $("#StructureInput input.scombobox-value").attr("value", '');
    $("#StructureInput input.scombobox-display").val('');
}

function AddPerson() {
    if ($('#StructureInput').find(":selected").val() != '' && $('#StructureInput').find(":selected").val() != 0) {
        var url = showPage + 'Templates/AddDesignatedPersonForm.html&UseFM=yes&structureId=' + $('#StructureInput').find(":selected").val().split('-')[1]
        	    +'&From='+ GetQueryString('From') + "&DocumentCategory=" + GetQueryString('DocumentCategoryId')
        OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), 400, resources_AddDesignatedPerson, false, false);
    } else {
        Alert(resources_SelectAStructure);
    }
}

function Remove(index) {
	window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function () {
	    RecordCount = RecordCount - 1;
	    Store.splice(index, 1);
	    $('#trbody_' + index).remove();
	});
}
