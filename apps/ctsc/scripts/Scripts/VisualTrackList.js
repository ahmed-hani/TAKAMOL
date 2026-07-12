var Store = [];
var SelectedIndex;

var calendarLanguage = "${se.language1}";    
if("${se.ctsShowHijri}" == "true")
	var calendarType = 'islamic'; 
else
	var calendarType = 'gregorian'; 

$('#ActionsUrlHidden').val('CTSC?C=')
$('#TokenHidden').val("${se.ctsUserId}")
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))

$(document).ready(function () {
    BuildMainMenu();
    BuildGrid();
    if ($("#tb_Actions").is(':hidden')) {
        $("#MainContainer").css("height", "100%");
    } else {
        $("#MainContainer").css("height", "calc(100% - 42px)");
    }
});

function BuildMainMenu() {
//    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMenu(document.getElementById('TokenHidden').value, 'VisualTrackList.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
//    } else {
//        $('#tb_Actions').hide();
//    }
}

function BuildGrid() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'documenttracking&token=' + document.getElementById('TokenHidden').value + '&documentId=' + document.getElementById('DocumentIdHidden').value + '&delegatedId=' +  $('#DelegatedUserGtIdHidden').val(),
    }).then(function (data) {
        for (var i = 0; i < data.length; i++) {
        	var lang=$("#langaugeHidden").val();
        	
        	var delegateOnBehalf = "";
            var FromUsers = "";
        	 if (data[i].DelegateFor != null && data[i].DelegateFor != "") {
                 delegateOnBehalf = (lang.toUpperCase()=="AR"?data[i].FromUserAr :data[i].FromUser) + " " + resources_OnBehalfOf + " ";
                 FromUsers = delegateOnBehalf + data[i].DelegateFor;
             }
        	 else{
        		 FromUsers = delegateOnBehalf + (lang.toUpperCase()=="AR"?data[i].FromUserAr :data[i].FromUser);
        	 }
            Store.push({ 
            	FromUser: FromUsers, 
            	ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
            	Date: new Date(data[i].Date.replace(/-/g, "/")).toString("dd-MM-yyyy"), 
            	Instruction: data[i].Instruction,
            	Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
            	});

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

            var instruction = '';
            if (data[i].Instruction != null) {
                instruction = data[i].Instruction;
            }
            var purpose = '';
            if (data[i].Purpose != null) {
            	purpose = (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose);
            }
            CreateTd(tr, FromUsers);
            CreateTd(tr, (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser));
            var trackdate = new Date(data[i].Date.replace(/-/g, "/"));
            CreateTd(tr, convertDates('gregorian', calendarType, trackdate.getFullYear(), trackdate.getMonth() + 1, trackdate.getDate()));//new Date(data[i].Date.match(/\d+/)[0] * 1).toString("dd-MM-yyyy"));
            CreateTd(tr, instruction);
            CreateTd(tr, (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose));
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
    var url = showPage + "Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + document.getElementById('DocumentIdHidden').value;
    //window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTracking, false, false);
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
}