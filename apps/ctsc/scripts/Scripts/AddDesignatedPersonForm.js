$('#form1').show();
function Save() {
    if ($('#FirstNameInput').val() != '' && $('#FirstNameArInput').val() != '' && $('#LastNameInput').val() != '' && $('#LastNameArInput').val() != '') {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'AddDesignatedPerson'
                +'&token='+ document.getElementById("TokenHidden").value
                +'&From='+ GetQueryString('From') 
                + "&DocumentCategory=" + GetQueryString('DocumentCategory')
                + '&structureGctId=' + GetQueryString('structureId')
                + '&firstName=' + document.getElementById("FirstNameInput").value
                + '&lastName=' + document.getElementById("LastNameInput").value
                + '&firstNameAr=' + document.getElementById("FirstNameArInput").value
                + '&lastNameAr=' + document.getElementById("LastNameArInput").value
                + '&title=' + document.getElementById("PositionInput").value
                + '&titleAr=' + document.getElementById("PositionArInput").value
                + '&profession=' + document.getElementById("TitleInput").value
                + '&professionAr=' + document.getElementById("TitleArInput").value
        }).then(function (result) {
            window.parent.FillDesignatedContacts(GetQueryString('structureId'));
            window.parent.CloseDialog();
        });
    } else {
        Alert(resources_FillMandatoryFields);
    }
}