var contactId;
var Instructions = [];
$(document).ready(function () {

    contactId = getQuerystring('ContactId');

    fillOrRefreshInstructionsCombos();
});
function fillOrRefreshInstructionsCombos() {

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getInstructionsByUserId?token=' + document.getElementById("TokenHidden").value + '&userId=' + contactId,
        cache: false
    }).then(function (result) {
        Instructions = result;
        var scomboObj = [];
        scomboObj.push({ value: '0', text: ' ', selected: true });
        for (var i = 0; i < Instructions.length ; i++) {
            scomboObj.push({ value: Instructions[i].Id, text: Instructions[i].Name });
        }
        $('#InstructionSelect').scombobox({
            data: scomboObj,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
        $('#InstructionSelect').change(function () {
            var selectedInst = $('#InstructionSelect').scombobox('val');
            if (selectedInst == "0") {
                $('#txtDescription').val('');
            } else {
                $('#txtDescription').html('');
                for (var i = 0; i < Instructions.length; i++) {
                    if (Instructions[i].Id == selectedInst) {
                        $('#txtDescription').val(Instructions[i].Description);
                        break;
                    }
                }
            }
        });
    });
}

$('#AddIns').click(function () {
    if ($('#txtDescription').val() != '') {
        var find = false;
        for (var i = 0; i < Instructions.length; i++)
            if (Instructions[i].Description == $('#txtDescription').val())
                find = true;
        if (find) {
            Alert(resources_DescriptionAlreadyExist);
        }
        else {
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'addInstructions?token=' + document.getElementById("TokenHidden").value + '&description=' + $('#txtDescription').val() + '&userId=' + contactId
            }).then(function (result) {
                Alert(resources_DescriptionInserted);
                fillOrRefreshInstructionsCombos();
            });
        }
    }
    else {
        Alert(resources_EnterDescriptionAlert);
    }

});


$('#EditIns').click(function () {

    if ($('#InstructionSelect').find(":selected").val() != 0) {

        if ($('#txtDescription').val() != '') {
            var find = false;
            for (var i = 0; i < Instructions.length; i++)
                if (Instructions[i].Description == $('#txtDescription').val() && Instructions[i].Id != $('#InstructionSelect').find(":selected").val())
                    find = true;
            if (find) {
                Alert(resources_DescriptionAlreadyExist);
            }
            else {
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'editInstructions?token=' + document.getElementById("TokenHidden").value + '&instructionId=' + $('#InstructionSelect').find(":selected").val() + '&description=' + $('#txtDescription').val() + '&userId=' + contactId
                }).then(function (result) {
                    Alert(resources_DescriptionUpdated);
                    var selectedVal = $('#InstructionSelect').scombobox('val');
                    fillOrRefreshInstructionsCombos();
                    $('#InstructionSelect').scombobox('val', selectedVal);
                });
            }
        }
        else
            Alert(resources_EnterDescriptionAlert);
    }
});


$('#SaveIns').click(function () {
    if ($('#txtDescription').val() != '') {

        if (getQuerystring('Multi') === 'True') {
            window.parent.SetInstruction(getQuerystring('Index'), $('#txtDescription').val());
            window.parent.CloseDialog();
        } else {

            var find = false;
            for (var i = 0; i < Instructions.length; i++)
                if (Instructions[i].Description == $('#txtDescription').val())
                    find = true;
            if (find) {
                window.parent.fillSelectedInstruction($('#txtDescription').val());
                window.parent.CloseDialog();
            } else
                Alert(resources_AddDescriptionAlert);
        }
    } else
        Alert(resources_EnterDescriptionAlert);
});
