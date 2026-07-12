$(document).ready(function () {
    Translate();
    setTimeout(function () { $("#ToNameInput").focus(); }, 300);
});
function Send() {
    if ($('#ToNameInput').val() != '' && $('#FaxNumberInput').val() != '') {
        if (!$.isNumeric($('#FaxNumberInput').val())) {
            Alert(InvalidFaxNumber);
        } else {
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'SendDocumentByFax?token=' + document.getElementById("TokenHidden").value + '&documentId=' + GetQueryString('DocumentId') + '&faxNumber=' + $('#FaxNumberInput').val() + '&name=' + $('#ToNameInput').val()
            }).then(function () {
                window.parent.CloseDialog();
            });
        }
    } else {
        Alert(FillMandatoryFieldsMessage);
    }
}

function Translate() {
    $('#SendLabel').text(SendText);
    $('#ToLabel').text(To);
    $('#FaxLabel').text(FaxNumber);
}