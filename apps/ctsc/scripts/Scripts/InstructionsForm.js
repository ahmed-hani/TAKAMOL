var contactId;
var Instructions = [];
$(document).ready(function () {

    contactId = GetQueryString('ContactId');
    fillOrRefreshInstructionsCombos();
    
});
function fillOrRefreshInstructionsCombos() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getinstructionsbyuserid&token=' + document.getElementById("TokenHidden").value + '&userId=' + contactId,
        cache: false
    }).then(function (result) {
        Instructions = result;
        var scomboObj = [];
        scomboObj.push({ id: '0', text: ' ', selected: true });
        for (var i = 0; i < Instructions.length ; i++) {
            scomboObj.push({ id: Instructions[i].Value, text: Instructions[i].Text });
        }
        
        $('#InstructionSelect').select2({
            data: scomboObj
        });
        //$('#txtDescription').val(Instructions[0].Description);

    });


}

$('#InstructionSelect').change(function () {
    var selectedInst = this.value;
    if (selectedInst == "0") {
        $('#txtDescription').val('');
    } else {
        $('#txtDescription').html('');
        for (var i = 0; i < Instructions.length; i++) {
            if (Instructions[i].Value == selectedInst) {
                $('#txtDescription').val(Instructions[i].Text);
                break;
            }
        }
    }

});

$('#AddIns').click(function () {
    if ($('#txtDescription').val() != '') {
        var find = false;
        for (var i = 0; i < Instructions.length; i++)
            if (Instructions[i].Text == $('#txtDescription').val())
                find = true;
        if (find) {
            Alert(resources_DescriptionAlreadyExist);
        }
        else {
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'saveinstructions&token=' + document.getElementById("TokenHidden").value + '&description=' + $('#txtDescription').val() + '&userId=' + contactId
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
    if ($('#InstructionSelect').select2().val() != 0) {
        if ($('#txtDescription').val() != '') {
            var find = false;
            for (var i = 0; i < Instructions.length; i++)
                if (Instructions[i].Text == $('#txtDescription').val() && Instructions[i].Id != $('#InstructionSelect').select2().val())
                    find = true;
            if (find) {
                Alert(resources_DescriptionAlreadyExist);
            }
            else {
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'saveinstructions&token=' + document.getElementById("TokenHidden").value + '&instructionId=' + $('#InstructionSelect').select2().val() + '&description=' + $('#txtDescription').val() + '&userId=' + contactId
                }).then(function (result) {
                    Alert(resources_DescriptionUpdated);
                    //$('#txtDescription').val('');
//                    var selectedVal = $('#InstructionSelect').select2().val();
                    $('#InstructionSelect').empty();
                    fillOrRefreshInstructionsCombos();
//                    $('#InstructionSelect').select2().val(selectedVal).trigger("change");
                });
            }
        }
        else
            Alert(resources_EnterDescriptionAlert);
    }
});

$('#SaveIns').click(function () {
    if ($('#txtDescription').val() != '') {
        if (GetQueryString('Multi') === 'True') {
            window.parent.SetInstruction(GetQueryString('Index'), $('#txtDescription').val());
            window.parent.CloseDialog();
        } else {

            var find = false;
            for (var i = 0; i < Instructions.length; i++)
                if (Instructions[i].Description == $('#txtDescription').val())
                    find = true;
            if (find) {
                //window.parent.frames['ifr_AttributesTab'].document.getElementById('InstructionInput').value = $('#txtDescription').val();
                window.parent.fillSelectedInstruction($('#txtDescription').val());
                window.parent.CloseDialog();
            } else
                Alert(resources_AddDescriptionAlert);
        }
    } else
        Alert(resources_EnterDescriptionAlert);
});
