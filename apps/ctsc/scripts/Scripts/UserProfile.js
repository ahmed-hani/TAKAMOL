$(document).ready(function () {
//    if ($('#ADHidden').val() == 'True') {
        /*$("#FirstNameInput").prop("readonly", true);
        $("#LastNameInput").prop("readonly", true);
        $("#FirstNameArInput").prop("readonly", true);
        $("#LastNameArInput").prop("readonly", true);
        $("#EmailInput").prop("readonly", true);*/
        
/*	    $("#EmailInput").prop("readonly", true)
	    $("#FirstNameInput").prop("readonly", true);
        $("#LastNameInput").prop("readonly", true);
        $("#FirstNameArInput").prop("readonly", true);
        $("#LastNameArInput").prop("readonly", true);
        $("#DepartmentInput").prop("readonly", true);
*/        
        $("#FirstNameInput").val(document.getElementById('FirstNameHidden').value);
        $("#LastNameInput").val(document.getElementById('LastNameHidden').value);
        $("#FirstNameArInput").val(document.getElementById('FirstNameHiddenAr').value);
        $("#LastNameArInput").val(document.getElementById('LastNameHiddenAr').value);
        $("#PhoneNumberInput").val(document.getElementById('UserPhoneNbr').value);
        $("#FaxNumberInput").val(document.getElementById('UserFaxNbr').value);
        $("#MobilePhoneInput").val(document.getElementById('UserMobile').value);
        $("#EmailInput").val(document.getElementById('UserEmail').value);
        $("#OneInboxInput").val(document.getElementById('OneInboxHidden').value);
        $("#AttachmentOrderInput").val(document.getElementById('AttachmentOrderHidden').value);
        
        if(document.getElementById('SMSHidden').value == 'true')
        	$("#SmsChechBox").prop("checked" , true);
        if(document.getElementById('EMAILHidden').value == 'true')
        	$("#EmailChechBox").prop("checked" , true);
        
        if(document.getElementById('UserShowHijri').value == 'true')
        	{
        	document.getElementById('HijriCheckBox').checked = true;
        	}
        else if(document.getElementById('UserShowHijri').value == 'false')
        	{
        	document.getElementById('GregorianCheckBox').checked = true;
        	}
        else{
        	document.getElementById('HijriCheckBox').checked = true;
        	document.getElementById('GregorianCheckBox').checked = true;
        }
//    }
    //$("#enOption").val(resources_English);
    //$("#arOption").val(resources_Arabic);
    //$("#LanguageInput").append("<option value='EN'>" + resources_English + "</option><option value='AR'>" + resources_Arabic + "</option>");
    //$('#LanguageInput').scombobox();
    var isArabic = document.getElementById('UserLanguage').value.toLowerCase() == "ar";
    $('#LanguageInput').scombobox({
        data: [{
            value: 'EN', text: resources_English, selected: !isArabic
        }, {
            value: 'AR', text: resources_Arabic, selected: isArabic
        }]
    });
    setTimeout(function () { $("#FirstNameInput").focus(); }, 300);
    
    var userDepartments = document.getElementById('UserDepartments').value;
    var userDefaultDepartment = document.getElementById('UserDefaultDepartment').value;
    var userDep = userDepartments.substr(1,userDepartments.length-2);
    var arrayDepartments = userDep.split(',');
    
    var depInput = document.getElementById('DepartmentInput');
    
    for(var i = 0; i < arrayDepartments.length; i++) {
        var opt = document.createElement('option');
        var depKey = arrayDepartments[i].split("=");
        opt.innerHTML = depKey[1].trim();
        opt.value = depKey[0].trim();
        if(opt.value == userDefaultDepartment)
        	opt.selected = true;
        depInput.appendChild(opt);
    }
    $('#DepartmentInput').scombobox();
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&fromWhere=userProfile"
    }).then(function () {
    }).fail(function () {
    });
    
});

	
//function Save() {
//    if (ValidateForm()) {
//        var selectedVal = $('#LanguageInput').scombobox('val');
//        //$('#LanguageInput').scombobox('toSelect');
//        //$('#LanguageInput').val(selectedVal);
//        $("#SelectedLanguage").val(selectedVal);
//        document.getElementById("SaveButton").click();
//        
//    }
//}

function Save() {
	if(ValidateForm())
		{
		var calendarHijri="";
		if($('#HijriCheckBox')[0].checked){
			calendarHijri="true";
			if($('#GregorianCheckBox')[0].checked){
				calendarHijri="both";
			}
		}else{
			calendarHijri="false";
		}
                data = {
                	token: document.getElementById('TokenHidden').value,
                    firstName: $("#FirstNameInput").val(),
                    lastName: $("#LastNameInput").val(),
                    firstNameAr: $("#FirstNameArInput").val(),
                    E_notifications: $("#Enotification").val(),
                    lastNameAr: $("#LastNameArInput").val(),
                    phoneNbr: $("#PhoneNumberInput").val(),
                    eNotif: $("#activeNotifaction").val(),
                    faxNbr: $("#FaxNumberInput").val(),
                    mobileNbr: $("#MobilePhoneInput").val(),
                    eMail: $("#EmailInput").val(),
                    oneInbox: $("#OneInboxInput").val(),
                    language: $('#LanguageInput').scombobox('val'),
                    notificationEmail: $('#EmailChechBox').prop('checked'),
                    notificationSms: $('#SmsChechBox').prop('checked'),
                    calendarHijri: calendarHijri,
                    defaultDepartment: $('#DepartmentInput').scombobox('val'),
                    ATTACHMENT_ORDER : $( "#AttachmentOrderInput" ).val(),
                };
                postedData = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: document.getElementById("ActionsUrlHidden").value + 'SaveUserInfo',
                    data:{"data" :postedData},
                    processData: true,
                    error: function (xhr) {
                    }
                }).then(function () {
                    window.parent.CloseDialog();
                    SaveSuccess('True');
                }).fail(function (xhr) {
                    alert(xhr);
                });
		}
}

function ValidateForm() {
    if ($('#FirstNameInput').val() == '' || $('#LastNameInput').val() == '' || $('#FirstNameArInput').val() == '' || $('#LastNameArInput').val() == '' ||
        $('#EmailInput').val() == '' || $('#LanguageInput').find(":selected").val() == '' || $('#DepartmentInput').find(":selected").val() == '') {
        Alert(resources_FillMandatoryFields);
        return false;
    } else {
        if (!isValidEmailAddress($('#EmailInput').val())) {
            Alert(resources_EnterValidEmail);
            return false;
        }
        if ($('#PhoneNumberInput').val() != '' && !$.isNumeric($('#PhoneNumberInput').val())) {
            Alert(resources_EnterValidPhone);
            return false;
        }
        if ($('#FaxNumberInput').val() != '' && !$.isNumeric($('#FaxNumberInput').val())) {
            Alert(resources_EnterValidFax);
            return false;
        }
        if ($('#MobilePhoneInput').val() != '' && !$.isNumeric($('#MobilePhoneInput').val())) {
            Alert(resources_EnterValidMobile);
            return false;
        }
       /* if ($('#EmailChechBox').prop('checked') == false && $('#SmsChechBox').prop('checked') == false) {
            Alert(resources_CheckAtLeastOneNotification);
            return false;
        }*/
        if ($('#GregorianCheckBox').prop('checked') == false && $('#HijriCheckBox').prop('checked') == false) {
            Alert(CheckCalendarMessage);
            return false;
        }
        return true;
    }
}

function SaveSuccess(refreshparent) {
    Alert(resources_SuccessfullySaved);
    if (refreshparent == 'True') {
        window.parent.location.reload();
    }
}
