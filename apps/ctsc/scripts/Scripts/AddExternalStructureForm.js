$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ActionsUrlHidden").val('CTSC?C='); 
$('#form1').show();
function Save() {
    if ($('#OrgNameInput').val() != '' && $('#OrgNameArInput').val() != '' ) {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddExternalStructure'
                +'&token='+ document.getElementById("TokenHidden").value
                + '&Name=' + document.getElementById("OrgNameInput").value
                + '&NameAr=' + document.getElementById("OrgNameArInput").value
                + '&Address=' + document.getElementById("AddressInput").value
                + '&Email=' + document.getElementById("EmailInput").value
                + '&Telephone=' + document.getElementById("TelephoneInput").value
        }).then(function (result) {
            window.parent.CloseDialog();
            var StructFrame = window.parent.parent.document.getElementById("DialogIframe");
            StructFrame.src = StructFrame.src;
        });
    } else {
        Alert(resources_FillMandatoryFields);
    }
}