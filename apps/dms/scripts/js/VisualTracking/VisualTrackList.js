var Store = [];
var SelectedIndex;

var calendarLanguage = 'en';    
var calendarType = 'gregorian';     
$('#ActionsUrlHidden').val('CTSC?C=')
$('#TokenHidden').val("${se.ctsUserId}")
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))

$(document).ready(function () {
    BuildMainMenu();
    BuildGrid();
});

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True') {
        BuildMenu(document.getElementById('TokenHidden').value, 'VisualTrackList.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    } else {
        $('#tb_Actions').hide();
    }
}

function BuildGrid() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'documenttracking&token=' + document.getElementById('TokenHidden').value + '&documentId=' + document.getElementById('DocumentIdHidden').value
    }).then(function (data) {
        for (var i = 0; i < data.length; i++) {
            Store.push({ FromUser: data[i].FromUser, ToUser: data[i].ToUser, Date: new Date(data[i].Date.replace(/-/g, "/")).toString("dd-MM-yyyy"), Instruction: data[i].Instruction });

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

            var instruction = '';
            if (data[i].Instruction != null) {
                instruction = data[i].Instruction;
            }
            CreateTd(tr, data[i].FromUser);
            CreateTd(tr, data[i].ToUser);
            var trackdate = new Date(data[i].Date.replace(/-/g, "/"));
            CreateTd(tr, convertDates('gregorian', calendarType, trackdate.getFullYear(), trackdate.getMonth() + 1, trackdate.getDate()));//new Date(data[i].Date.match(/\d+/)[0] * 1).toString("dd-MM-yyyy"));
            CreateTd(tr, instruction);
            $("#table tbody").append(tr);

            $(tr).click(function () {
                $('#table tbody tr').removeClass("active");
                $(this).addClass("active");
                SelectedIndex = this.id.split('_')[1];
            });
        }
    });
}

function VisualTrack() {
    var url = showPage + "Templates/TransferVisualTracking.html&DocumentId=" + document.getElementById('DocumentIdHidden').value;
    //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTracking, false, false);
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
}