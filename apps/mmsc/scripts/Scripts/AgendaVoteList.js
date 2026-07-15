﻿﻿$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))

$(document).ready(function () {
    $('#form1').show();
    var agendaId = GetQueryString('agendaId');
    if (agendaId != null) {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetAgendaVotesDetailByAgendaId&token=' + document.getElementById('TokenHidden').value + '&agendaId=' + agendaId + '&documentId=' + ﻿﻿$('#DocumentIdHidden').val(),
            cache: false
        }).then(function (data) {
            var data = JSON.parse(data.Agenda);
            for(var i=0;i<data.length;i++){
                var yesOption = "<img class='icon' src='apps/mmsc/images/Resources/DeleteName.svg'>";
                var noOption = "<img class='icon' src='apps/mmsc/images/Resources/DeleteName.svg'>";
                var reservedOption = "<img class='icon' src='apps/mmsc/images/Resources/DeleteName.svg'>";
                var username = data[i].userFirstName;
                if(data[i].userLastName!=undefined){
                    username = username+" "+data[i].userLastName;
                }
                switch(data[i].vote){
                    case "no":
                        noOption = "<img class='icon' src='apps/mmsc/images/Resources/correct.svg'>";
                        break;
                    case "yes":
                        yesOption = "<img class='icon' src='apps/mmsc/images/Resources/correct.svg'>";
                        break;
                    case "reserved":
                        reservedOption = "<img class='icon' src='apps/mmsc/images/Resources/correct.svg'>";
                        break;
                }
                var tr = document.createElement("tr");
                tr.id = 'trbody_' + i;
                tr.className = "body";
                CreateTd(tr, i+1);
                CreateTd(tr, username);
                CreateTd(tr, yesOption,resources_Yes);
                CreateTd(tr, noOption,resources_No);
                CreateTd(tr, reservedOption,resources_Reserved);
                $(".agendaVoteList table tbody").append(tr);
            }
        });
    }
    if (GetQueryString('ViewMode') == 'true') {
        $('#tb_Actions').hide();
    }
});
function Cancel(){
    window.parent.CloseDialog();
    parent.reappearIframeIeIssue("false");
}
