﻿﻿$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))

$(document).ready(function () {
    $('#form1').show();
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
    var agendaId = GetQueryString('agendaId');
    if (agendaId != null) {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetAgendaNote&token=' + document.getElementById('TokenHidden').value + '&agendaId=' + agendaId + '&documentId=' + ﻿﻿$('#DocumentIdHidden').val(),
            cache: false
        }).then(function (data) {
            data = JSON.parse(data.AgendaDetail);
            if (data != null) {
                $('.jqte_editor').html(data.notes);
            }
        });
    }
    if (GetQueryString('ViewMode') == 'true') {
        $('#tb_Actions').hide();
    }
    setTimeout(function () { $('.jqte_editor').focus(); }, 500);
});

function Save() {   
    if ($('.jqte_editor').text().trim() == '') {
        AlertIE(resources_EnterANote);
    }
    else if($('.jqte_editor').text().length >1000){
        window.parent.ShowAlertIE('error', resources_Error, resources_maxLengthJSONString);
    }else {
        var delegateUser;
        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
            delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegateUser = 0;
        }
        data = {
            token: document.getElementById('TokenHidden').value,
            documentId: GetQueryString("DocumentId", ""),
            agendaId: GetQueryString("agendaId", ""),
            note: $('.jqte_editor').html(),
            delegatedUserGctId: delegateUser
        };
        postedData = JSON.stringify(data);
        $.ajax({
            type: "POST",
            url: document.getElementById("ActionsUrlHidden").value + 'AddAgendaNote',
            data:{"data" :postedData},
            processData: true,
            error: function (xhr) {
            }
        }).then(function () {
            window.parent.CloseDialog();
        }).fail(function (xhr) {
            alert(xhr);
        });
        parent.reappearIframeIeIssue("false");
    }
}
function Cancel(){
    window.parent.CloseDialog();
    parent.reappearIframeIeIssue("false");
}
