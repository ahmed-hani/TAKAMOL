﻿var Store = [];

$(document).ready(function () {
    $('.jqte-test').jqte({
        'titletext': varsTitle
    });

    var jqteStatus = true;
    $(".status").click(function () {
        jqteStatus = jqteStatus ? false : true;
        $('.jqte-test').jqte({
            "status": jqteStatus,
            'titletext': varsTitle
        });
    });

    //daf
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetEmail&token=' + document.getElementById('TokenHidden').value
    }).then(function (data) {
        HideMask();
        Store = data;
        $('#FromInput').val(data.GetEmail.Email);

    }).fail(function () {
        HideMask();
    });
    //daf
    
    $('#SubjectInput').val(decodeURI(GetQueryString('Subject')));
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentFiles&token=' + document.getElementById('TokenHidden').value + '&documentId=' + GetQueryString('DocumentId')
    }).then(function (attachments) {
        HideMask();
        $('.jqte_editor').text('');
        Store = attachments;
        for (var i = 0; i < attachments.length; i++) {
        	var att =document.getElementById('viewAttachment').value;
        	if(att=='true'||att=='1'){
            CreateAttachement(attachments[i].Id + '_' + i, attachments[i].Name);
        	}else{
        		Alert(resources_NoAttachmentView);
        	}
        }

    }).fail(function () {
        HideMask();
    });
    setTimeout(function () { $("#ToInput").focus(); }, 300);
    $('#form1').show();
});

function CreateAttachement(id, title) {

    var tab = document.createElement("li");
    tab.id = "li_" + id;
    var href = document.createElement("a");
    href.innerHTML = title;
    href.href = "#";
    tab.appendChild(href);

    var img = document.createElement("img");
    img.src = 'apps/ctsc/images/Resources/CloseGrey.png';
    img.style["padding"] = "0.3em";
    $(img).click(function () {
        var nextTab = $(this).next().length > 0 ? $(this).next() : ($(this).prev().length > 0 ? $(this).prev() : null);
        var selectedIndex = $(this).parent()[0].id.split('_')[2];
        Store.splice(selectedIndex, 1);
        $("#" + $(this).parent()[0].id).remove();
        $(nextTab).click();
    });
    tab.appendChild(img);
    $(".tab-container").css("display", "block");
    $(tab).click(function () {
        $(tab).siblings().removeClass("active");
        $(tab).addClass("active");
    });
    $(".tab-container ul").append(tab);
    $(tab).siblings().removeClass("active");
    $(tab).addClass("active");
}

function getHtmlEditorContent() {
    var htmlEditor = "";
    try {
        var nicE = new nicEditors.findEditor('htmlEditor');
        if (nicE) {
            htmlEditor = nicE.getContent();
        }
    } catch (ex) {
    }
    return htmlEditor;
}

function Send() {
	//QA_Bug - 2016-12-16_11-39-53 -- [JMS] - Add checking on Subject (mandatory field)
    if ($('#ToInput').val() != '' && $('#FromInput').val() != '' && $('#SubjectInput').val() !='') {
        var to = $('#ToInput').val().split(';');
        var IsValid = true;
        var cc = [];
        if ($('#CcInput').val() != '') {
            cc = $('#CcInput').val().split(';');
        }
        IsValid = ValidateEmailsInput(to, cc);
        if (IsValid) {
            var data = {};
            data.token = document.getElementById("TokenHidden").value;
            data.documentId = GetQueryString('DocumentId');
            data.from = $('#FromInput').val();
            data.to = to;
            data.cc = cc;
            data.subject = $('#SubjectInput').val();
            data.body = $('.jqte_editor').html();
            data.attachments = Store;
            data.transferId  = GetQueryString('TransferId');
            var postedData = JSON.stringify(data);
            ShowMask();
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'SendMail',
                type: "POST",
                data: {"data": postedData},
//                contentType: "application/json; charset=utf-8",
                dataType: "json",
                processData: true
            }).then(function (result) {
                HideMask();
                if (result.SendMailResult == true) {
                    window.parent.CloseDialog();
                } else {
                    Alert(resources_CallFailed);
                }
            }).fail(function (result) {
                HideMask();
                Alert(resources_CallFailed);
            });
        } else {
            Alert(resources_InvalidEmailFormat);
        }
    } else {
        Alert(resources_FromToSubjectAreMandatory);
    }
}

function ValidateEmailsInput(to, cc) {
    var IsValid = true;
    $.each(to, function (index, value) {
        if (!isValidEmailAddress(value.trim()) && value.trim() != "") {
            IsValid = false;
        }
    });


    $.each(cc, function (index, value) {
        if (!isValidEmailAddress(value.trim()) && value.trim() != "") {
            IsValid = false;
        }
    });

    return IsValid;

}