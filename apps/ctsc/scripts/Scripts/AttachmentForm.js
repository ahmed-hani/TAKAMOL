$(document).ready(function () {
  $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetTypes',
        cache: false
    }).then(function (data) {
        var htmlPrivacy = "<option value='0'></option>";
        for (var iPrivacy = 0; iPrivacy < data.length ; iPrivacy++) {

            var privacy = data[iPrivacy].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                privacy = data[iPrivacy].TextAr;
            }
            htmlPrivacy += "<option value=" + data[iPrivacy].Value + ">" + privacy + "</option>";
        }
        $('#TypeInput').html(htmlPrivacy);
        $('#TypeInput').scombobox({
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
    }).fail(function (error) {
        alert(1);
    });

    if (GetQueryString('id', '') != '') {
        var data = {
            token: $("#TokenHidden").val(),
            id: GetQueryString('id', '')
        };
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetOtherAttachment',
            type: "POST",
            data: data,
//            contentType: "application/json; charset=utf-8",
//            dataType: "json",
            processData: true
        }).then(function (rsult) {
            $('#txtQuantity').val(rsult.GetOtherAttachmentResult.Quantity);
            $('#txtDescription').val(rsult.GetOtherAttachmentResult.Description);
            $("#TypeInput select.inputWithAction option[value=" + rsult.GetOtherAttachmentResult.Type.Value + "]").attr("selected", true);
            $("#TypeInput input.scombobox-value").attr("value", rsult.GetOtherAttachmentResult.Type.Value);
            $("#TypeInput input.scombobox-display").val($('#TypeInput').find(":selected").text());
        });
    }

});


function Save() {
    if ($('#PriorityInput').find(":selected").val() != '' && $('#txtQuantity').val() != '') {
        if ($.isNumeric($('#txtQuantity').val())) {

        var data = {
            token: $("#TokenHidden").val(),
            quantity: $('#txtQuantity').val(),
            description: $('#txtDescription').val(),
            docId: GetQueryString('DocumentId', ''),
            transferId: GetQueryString('TransferId', ''),
            type: $('#TypeInput').find(":selected").val()
        };
        var url = document.getElementById("ActionsUrlHidden").value;
        if (GetQueryString('id', '') != '') {
            data.id = GetQueryString('id', '');
            url += 'EditOtherAttachment';
        } else {
            url += 'AddOtherAttachment';
        }

        $.ajax({
            url: url,
            type: "POST",
            data: data,
//            contentType: "application/json; charset=utf-8",
//            dataType: "json",
            processData: true
        }).then(function () {
            window.parent.CloseDialog();
        }).fail(function (x) {
            alert(1);
        });
        } else {
            Alert(resources_EnterValidNumber+ "(" + resources_Quantity + ")");
        }
    } else {
        Alert(resources_FillMandatoryFields);
    }
}

function Clear() {
    $("#TypeInput").scombobox('val', "0");
    $("#txtQuantity").val('');
    $("#txtDescription").val('');
}

