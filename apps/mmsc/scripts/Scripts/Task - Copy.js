var PreviousStructureName;
var PreviousUserName;
var calendarLanguage = 'en';    
var calendarType = 'gregorian';  
var CurrentBaseDocument = [];
var canConfirm = false;
var meetingOwner = false;
var Store = [];
var currentAgendaIndex = 0;
var intervalUpdate;
var interval;
var meetingStarted = false;
var userVotes;
var webSocket;
$(document).ready(function () {
    if (webSocket == undefined || webSocket.readyState == WebSocket.CLOSED){
        var contextUrl = window.location;
        contextUrl = contextUrl.protocol + "//" + contextUrl.host + "/" + contextUrl.pathname.split('/')[1];
        if(contextUrl.indexOf("https")!= -1){
            contextUrl = contextUrl.replace(/https/g,'wss');    
        }else if(contextUrl.indexOf("http")!= -1){
            contextUrl =contextUrl.replace(/http/g,'ws');   
        }            
        webSocket = new WebSocket(contextUrl+"/meetingStream/"+GetQueryString('DocumentId'));
    }
    webSocket.onopen = function(event) {};
    webSocket.onmessage = function(event) {
        /*if(event.data=="start meeting"){
            startTimer(0);
            $("a[onclick='startMeeting()']").hide();
            $("a[onclick='pauseMeeting()']").show();
            $("a[onclick='skipMeetingTask()']").show();
            $("a[onclick='stopMeeting()']").show();
        }*/
    };
    webSocket.onclose = function(event) {
        webSocket.close();
    };

    $(".TasksForm").show();
	$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
	$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
	$('#StatusIdHidden').val(GetQueryString('StatusId'))
	$('#TransferIdHidden').val(GetQueryString('TransferId'))
	$('#ViewModeHidden').val(GetQueryString('ViewMode'))
	$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
	$("#DelegatedUserStcGtIdHidden").val(GetQueryString('delegationDeptId'))
    ShowMask();
    var url = document.getElementById("ActionsUrlHidden").value+"GetMeetingPermissionByDocumentId&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val(); 
    $.ajax({
        url: url
    }).then(function (result){
        canConfirm = result.Attendance.CanConfirm;
        meetingOwner = result.Attendance.MeetingOwner;
        BuildMainMenu();
        if(result.Attendance.MeetingStatus!="Closed" || parent.GetQueryString('mode')=="Sent"){
            $("a[onclick='startMeeting()']").remove();
            $("a[onclick='pauseMeeting()']").remove();
            $("a[onclick='stopMeeting()']").remove();
            $("a[onclick='resumeMeeting()']").remove();
            $("a[onclick='skipMeetingTask()']").remove();
            $("a[onclick='generateMeetingReport()']").remove();
            if(canConfirm==false){
                $("#site-toolbarId > li[onclick='confirmMeeting()']").remove();
                $("#site-toolbarId > li[onclick='rejectMeeting()']").remove();
            }
            if(meetingOwner==false){
                $("#site-toolbarId > li[onclick='retransferMeeting()']").remove();
            }
        }else{
            $("#site-toolbarId > li[onclick='confirmMeeting()']").remove();
            $("#site-toolbarId > li[onclick='rejectMeeting()']").remove();
            $("#site-toolbarId > li[onclick='retransferMeeting()']").remove();
            if(meetingOwner==false){
                $("a[onclick='startMeeting()']").remove();
                $("a[onclick='pauseMeeting()']").remove();
                $("a[onclick='stopMeeting()']").remove();
                $("a[onclick='resumeMeeting()']").remove();
                $("a[onclick='skipMeetingTask()']").remove();
                $("a[onclick='generateMeetingReport()']").remove();
            }else{
                $("a[onclick='pauseMeeting()']").hide();
                $("a[onclick='stopMeeting()']").hide();
                $("a[onclick='resumeMeeting()']").hide();
                $("a[onclick='skipMeetingTask()']").hide();
            }
        }
        // if(meetingOwner==false || GetQueryString("StatusId")!= "Pending"){
        //     $("a[onclick='startMeeting()']").remove();
        //     $("a[onclick='generateMeetingReport()']").remove();
        // }
        // if(meetingOwner==false || GetQueryString("StatusId")!= "Inbox"){
        //     $("#site-toolbarId > li[onclick='retransferMeeting()']").remove();
        // }
        // if(result.Attendance.MeetingStarted==true){
        //     $("#site-toolbarId > li[onclick='confirmMeeting()']").remove();
        //     $("#site-toolbarId > li[onclick='rejectMeeting()']").remove();
        //     $("#site-toolbarId > li[onclick='retransferMeeting()']").remove();
        //     $("a[onclick='startMeeting()']").remove();
        // }
        BuildGrid();
    });
	var userId= $('#TokenHidden').val();
    $('#tb_Actions > ul > li ul > li.has-children').hover(function () {
        if (($(this).closest('form')[0].clientWidth - ($(this).parent("ul")[0].clientWidth + $(this).parent().offset().left)) > $(this).children('ul')[0].clientWidth) {
            $(this).find('ul').css("right", "auto");
            $(this).find('ul').css("left", "calc(100%)");
        }
        else {
            $(this).find('ul').css("left", "auto");
            $(this).find('ul').css("right", "calc(100%)");
        }
    });
    $('#2167').hide(); 
    $('#2168').hide();    
    if ($("#tb_Actions").is(':hidden')) {
        $("#TasksMainContainer").css("height", "calc(100% - 20px)");
    }
    HideMask();
    $("body").on("click","input[type='radio']",function(e){
        var selectedVote = $(this).val();
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'agendaVote',
            data : {
                agendaId : Store[currentAgendaIndex].Id,
                documentId : $("#DocumentIdHidden").val(),
                selectedVote : selectedVote
            }
        }).then(function (result){
            getAgendaVotesCountById(Store[currentAgendaIndex].Id,currentAgendaIndex);
        });
    }).on("click",".agendaNote",function(e){
        var index = $(this).closest("tr").index();
        var agendaId = Store[index].Id;
        openAgendaNote(agendaId);
    }).on("click",".agendaVote",function(e){
        var index = $(this).closest("tr").index();
        var agendaId = Store[index].Id;
        openAgendaVote(agendaId);
    });
});

function BuildGrid(){
    if(meetingOwner==false){
        $("#TasksMainContainer table thead th[title='voteResult']").remove();
    }
    var url = document.getElementById("ActionsUrlHidden").value + 'getAgendaByDocumentId';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val(),
        delegatedId: $("#DelegatedUserGtIdHidden").val()
    });
    CallWebMethod(url, data, function (data) {
        Store = [];
        $("#TasksMainContainer table tbody").html("");
        for (var i = 0; i < data.length; i++) {
            Store.push({ 
                Id: data[i].dkey,
                Subject: data[i].subject,
                Duration: data[i].discussionDuration,
                WithVote: data[i].withVote,
                StartDate: data[i].startDate,
                EndDate: data[i].endDate
            });
            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";
            CreateHiddenTd(tr, data[i].dkey);
            CreateTd(tr, i+1);
            CreateTd(tr, data[i].subject);
            CreateTd(tr, "", "voteOption");
            CreateTd(tr, data[i].discussionDuration+" "+resources_Minutes, "discussionDuration");
            $("#TasksMainContainer table tbody").append(tr);
            if(meetingOwner==true){
                CreateTd(tr, "", "voteResult");
                $('#trbody_'+i+" td:eq(2)").append("<img class='icon agendaNote'  src='apps/mmsc/images/Resources/AddNoteColor.svg' />");
            }
        }
        getMeetingVotesByUserId();
        getRejectedInsturction();
        clearInterval(intervalUpdate);
        test();
        intervalUpdate = window.setInterval(function(){
            test();
        },5000);     
    }, function (error) { });
}

function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'Tasks.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/mmsc/images/Resources/', 'tb_Actions');
}

function ReplyPreviousUser() {
    window.parent.ReplyPreviousUser(PreviousUserName);
}

function ReplyPreviousStructure() {
    window.parent.ReplyPreviousStructure(PreviousStructureName);
}

function ReplyAll() {
    window.parent.ReplyAll();
}

function Complete() {
    window.parent.CompleteDocumentOrTask();
}
function Transfer() {
	var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName=' + GetQueryString('FrameName') + '&DocumentIds=' + $('#DocumentIdHidden').val() + '&TransferIds=' + $('#TransferIdHidden').val() + '&StatusId=' + +$('#StatusIdHidden').val() + '&CategoryId=' + $('#DocumentCatgeoryHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&delegationDeptId=" + $('#DelegatedUserStcGtIdHidden').val();
    window.parent.OpenWindowWithMaximize('DialogIframe', 'DialogDiv', url, 1000, 520, resources_MultipleTransfer, false, false);
}
function PrintReceipt() {
    var url = 'ReportViewer.html&UseFM=yes&ReportName=ReceiptReport&ShowParameter=False&Params=DocumentId=' + $('#DocumentIdHidden').val() + '$ContactGctId=' + $('#ContactGcIdHidden').val() + '$StructureGctId=' + $('#StructureGcIdHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 580, resources_ReceiptForm, false, false);
}
var isShown = false;
function ShowBarcode() {
    if (isShown) {
        $("#BarCodeTr").hide();
        $("#ResultsIcon").attr("src", "apps/mmsc/images/Resources/down.png");
        $("#ResultsText").text(resources_ShowBarcode);
        isShown = false;
    } else {
        $("#BarCodeTr").show();
        $("#ResultsIcon").attr("src", "apps/mmsc/images/Resources/up.png");
        $("#ResultsText").text(resources_HideBarcode);
        isShown = true;
    }
}
function CompleteAndArchive() {
//    if (isAdUser == "true") {
        var url = showPage + "Templates/ArchiveToDMSPage.html&UseFM=yes&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&DocumentCategoryId=" + document.getElementById("DocumentCatgeoryHidden").value + "&TransferId=" + $('#TransferIdHidden').val();
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 600, resources_CompleteAndArchive, false, false);
//    } else {
//        Alert(resources_NotActiveDirectoryUser);
//    }
}

//skl - issue m458 ->
function getHijriTransferDate(gregorianTransferDate)
{  
	var gregorianTransferedDate = gregorianTransferDate;
	var array = new Array();
	array = gregorianTransferedDate.split('/');
	var getHijriDate = gregorianHijriConvert(array[0],array[1],array[2]);
	var hijriDueDateTransfer= getHijriDate.day+ "/" + getHijriDate.month+ "/" + getHijriDate.year;
	return hijriDueDateTransfer;
}
//skl - issue m458 <-
function confirmMeeting(){
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"ConfirmMeeting&documentId="+ $('#DocumentIdHidden').val()+"&transferId="+ GetQueryString("TransferId") +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        if(result.Confirm==true){
            Alert("Confirmed Successfully");
            window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
            window.parent.ReBuildGridInActiveTab();
        }else{
            Alert("Meeting already started");
        }
        HideMask();
    });
}
function rejectMeeting(){
    $(".sweet-alert input[type='text']").css("border-color","#d7d7d7");
    swal({
        title: resources_RejectMeeting,
        text: resources_RejectMeetingConfirmation ,
        type: "input",
        showCancelButton: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        closeOnConfirm: false,
        animation: "slide-from-top"
    }, function (inputValue) {
        if (inputValue === false) {
        } else {
            if(inputValue.trim()==""){
                $(".sweet-alert input[type='text']").css("border-color","#ff0000");
            }else{
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value+"RejectMeeting",
                    data:{
                        documentId : $('#DocumentIdHidden').val(),
                        transferId : $('#TransferIdHidden').val(),
                        delegateId : $('#DelegatedUserGtIdHidden').val(),
                        rejectCause : inputValue
                    }
                }).then(function () {
                    swal.close();
                    window.parent.CloseDialog();
                    window.parent.parent.CloseDialog();
                    window.parent.ReBuildGridInActiveTab();
                });
            }
        }
    });
}
function startMeeting(){
    /*$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"StartMeeting&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        if(result.Started==true){
            startTimer(0);
            $("a[onclick='startMeeting()']").hide();
            $("a[onclick='pauseMeeting()']").show();
            $("a[onclick='skipMeetingTask()']").show();
            $("a[onclick='stopMeeting()']").show();
        }else{
            Alert("not confirmed by all");
        }
    });*/
    webSocket.send("start meeting");
}
function startTimer(taskIndex){
    clearInterval(intervalUpdate);
    test();
    intervalUpdate = window.setInterval(function(){
        test();
    },5000); 
}
function skipTask(taskIndex){
    $("input[name='vote_"+taskIndex+"']").attr("disabled","disabled");
    $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Done);
    $("#trbody_"+taskIndex).css("background-color","rgba(0,150,255,0.1)");
}
function startTask(taskIndex,time,paused){
    if(paused){
        $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Paused+"<br><br>"+secondsTimeSpanToHMS(time));
        $("#trbody_"+taskIndex).css("background-color","rgba(0,255,0,0.25)");
    }else{
        if(time<=0){
            if(meetingOwner==true){
                updateEndDate(taskIndex);
            }
            $("input[name='vote_"+taskIndex+"']").attr("disabled","disabled");
            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Done);
            $("#trbody_"+taskIndex).css("background-color","rgba(0,150,255,0.1)");
        }else{
            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(secondsTimeSpanToHMS(time));
            $("#trbody_"+taskIndex).css("background-color","rgba(0,255,0,0.25)");
        }
    }
}
function secondsTimeSpanToHMS(s) {
    if(s>=3600){
        var h = Math.floor(s/3600);
        s -= h*3600;
        var m = Math.floor(s/60);
        s -= m*60;
        return h+":"+(m < 10 ? '0'+m : m)+":"+(s < 10 ? '0'+s : s);
    }else{
        var m = Math.floor(s/60);
        s -= m*60;
        return (m < 10 ? '0'+m : m)+":"+(s < 10 ? '0'+s : s);
    }
}
function showVoteOption(taskIndex){
    if($("#trbody_"+taskIndex+" td[title='voteOption']").html()==""){
        var withVote = Store[taskIndex].WithVote;
        var voteOption = "<input type='radio' value='yes' name='vote_"+taskIndex+"'> <span>"+resources_Yes+"</span><br>"
                            +"<input type='radio' value='no' name='vote_"+taskIndex+"'> <span>"+resources_No+"</span><br>"
                            +"<input type='radio' value='reserved' name='vote_"+taskIndex+"'> <span>"+resources_Reserved+"</span>";
        if(withVote==1){
            $("#trbody_"+taskIndex+" td[title='voteOption']").html(voteOption);
        }
    }
    for(var i=0;i<userVotes.length;i++){
        if(userVotes[i].agendaId == Store[taskIndex].Id){
            $("input[name='vote_"+taskIndex+"'][value='"+userVotes[i].vote+"']").prop('checked', true);
        }
    }
}
function updateStartDate(taskIndex){
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"startAgendaTask",
        data : {
            agendaId : Store[taskIndex].Id,
            documentId : $("#DocumentIdHidden").val()
        }
    }).then(function (result){
        showVoteOption(taskIndex);
    });
}
function updateEndDate(taskIndex){
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"endAgendaTask",
        data : {
            agendaId : Store[taskIndex].Id,
            documentId : $("#DocumentIdHidden").val()
        }
    }).then(function (result){
        $("input[name='vote_"+taskIndex+"']").attr("disabled","disabled");
    });
}
function openAgendaNote(agendaId) {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/AgendaNotesForm.html&UseFM=yes=' + $('#TransferIdHidden').val() +'&DocumentId=' + $('#DocumentIdHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&agendaId=" + agendaId, 700, 420, resources_Notes, false, false);
}
function openAgendaVote(agendaId) {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/AgendaVoteList.html&UseFM=yes=' + $('#TransferIdHidden').val() +'&DocumentId=' + $('#DocumentIdHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&agendaId=" + agendaId, 700, 420, resources_Notes, false, false);
}
function getMeetingSummary(){
    $(".meeting-summary").html(resources_MeetingEnded);
    if(meetingOwner==true){
        $(".meeting-report").show();
    }
    $("a[onclick='startMeeting()']").hide();
    $("a[onclick='stopMeeting()']").hide();
    $("a[onclick='skipMeetingTask()']").hide();
    $("a[onclick='resumeMeeting()']").hide();
    $("a[onclick='pauseMeeting()']").hide();
    $("#TasksMainContainer table [title='voteOption']").remove();
    $("#TasksMainContainer table [title='discussionDuration']").remove();
    getVotesCount();
}
function getVotesCount(){
    if(meetingOwner==true){
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value+"getMeetingVotesCount",
            data : {
                documentId : $("#DocumentIdHidden").val()
            }
        }).then(function (result){
            if(result!=null){
                for(var i=0;i<result.length;i++){
                    if(Store[i].WithVote==1){
                        var voteResult = resources_Yes+" : "+result[i].AgendaVote.yes+"<br><br>";
                        voteResult += resources_No+" : "+result[i].AgendaVote.no+"<br><br>";
                        voteResult += resources_Reserved+" : "+result[i].AgendaVote.reserved;
                        $("#TasksMainContainer #trbody_"+i+" td[title='voteResult']").html(voteResult);
                        $("#TasksMainContainer #trbody_"+i+" td[title='voteResult']").append("<img class='icon agendaVote'  src='apps/mmsc/images/Resources/AddNoteColor.svg' />");
                    }
                }
            }
        });
    }
}
function getAgendaVotesCountById(agendaId,agendaIndex){
    if(meetingOwner==true){
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value+"getMeetingVotesCountByAgendaId",
            data : {
                documentId : $("#DocumentIdHidden").val(),
                agendaId : agendaId
            }
        }).then(function (result){
            if(result!=null){
                if(Store[agendaIndex].WithVote==1){
                    var voteResult = resources_Yes+" : "+result.Agenda.AgendaVote.yes+"<br><br>";
                    voteResult += resources_No+" : "+result.Agenda.AgendaVote.no+"<br><br>";
                    voteResult += resources_Reserved+" : "+result.Agenda.AgendaVote.reserved;
                    $("#TasksMainContainer #trbody_"+agendaIndex+" td[title='voteResult']").html(voteResult);
                }
            }
        });
    }
}
function test(){
    var startTime = new Date().getTime();
    var url = document.getElementById("ActionsUrlHidden").value+"GetMeetingDetailByDocumentId&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val(); 
    $.ajax({
        url: url
    }).then(function (result){
        if(result.MeetingStarted==true){
            $("a[onclick='startMeeting()']").hide();
            meetingStarted = true;
            var requestTime = new Date().getTime() - startTime;
            var agendaList = JSON.parse(result.AgendaList);
            if(agendaList[agendaList.length-1].endDate==null){
                $("a[onclick='skipMeetingTask()']").show();
                $("a[onclick='stopMeeting()']").show();
                for(var i=0; i<agendaList.length; i++){
                    showVoteOption(i);
                    if(meetingOwner==true){
                        getAgendaVotesCountById(agendaList[i].dkey,i);
                    }
                    if(agendaList[i].endDate!=null){
                        skipTask(i);
                    }else{
                        currentAgendaIndex = i;
                        if(agendaList[i].isPaused==0){
                            $("a[onclick='pauseMeeting()']").show();
                            $("a[onclick='resumeMeeting()']").hide();
                            if(meetingOwner==true){
                                if(agendaList[i].startDate==null){
                                    updateStartDate(i);
                                }
                            }
                            var discussionDuration = agendaList[i].discussionDuration*60;
                            var startedDate = new Date(agendaList[i].startDate).getTime();
                            if(agendaList[i].startDate){
                                clearInterval(interval);
                                interval = window.setInterval(function(){
                                    var pendingTime = 0;
                                    if(agendaList[i].pausedTime==undefined){
                                        pendingTime = (new Date().getTime() - (parseInt(startedDate))) / 1000;
                                    }else{
                                        pendingTime = (new Date().getTime() - (parseInt(startedDate) + parseInt(agendaList[i].pausedTime))) / 1000;
                                    }
                                    pendingTime = Math.floor(discussionDuration - pendingTime);
                                    startTask(i,pendingTime,false);
                                },1000);
                            }
                            break;
                        }else{
                            $("a[onclick='pauseMeeting()']").hide();
                            $("a[onclick='resumeMeeting()']").show();
                            clearInterval(interval);
                            var discussionDuration = agendaList[i].discussionDuration*60;
                            var startedDate = new Date(agendaList[i].startDate).getTime();
                            var pauseDate = new Date(agendaList[i].pauseDate).getTime();
                            if(agendaList[i].startDate){
                                var pendingTime = "Paused";
                                if(agendaList[i].pausedTime==undefined){
                                    pendingTime = (parseInt(pauseDate) - parseInt(startedDate)) / 1000;
                                    pendingTime = parseInt(discussionDuration) - parseInt(pendingTime);
                                }else{
                                    pendingTime = (parseInt(pauseDate) - parseInt(startedDate) - parseInt(agendaList[i].pausedTime)) / 1000;
                                    pendingTime = parseInt(discussionDuration) - parseInt(pendingTime);
                                }
                                startTask(i,pendingTime,true);
                            }
                            break;
                        }
                    }
                }
            }else{
                clearInterval(interval);
                clearInterval(intervalUpdate);
                getMeetingSummary();
            }
        }else{
            if(meetingStarted){
                clearInterval(interval);
                meetingStarted = false;
                BuildGrid();
            }
        }
    });
}
function generateMeetingReport(){
    ShowMask();
    if(meetingOwner==true){
        var url = document.getElementById("ActionsUrlHidden").value+"GenerateMeetingReportByDocumentId&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val();
        $.ajax({
            url: url
        }).then(function (result){
            window.parent.LoadViewer();
            HideMask();
        });
    }
}
function getRejectedInsturction(){
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"GetRejectedInsturction&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        if(meetingOwner==true){
            if(result.length>0){
                $("#TasksMainContainer .rejectionSection").html("<h2 style='margin-top:10px;text-align:center;font-size:20px;line-height:40px;'>"+resources_Rejection+"</h2>");
                for(var i=0;i<result.length;i++){
                    $("#TasksMainContainer .rejectionSection").append("<p style='line-height:30px;'><b>"+result[i].TRANSFER_FROM_AR+"</b> : "+result[i].TRANSFER_SUBJECT+"</p>");
                }
            }
        }
    });
}
function retransferMeeting(){
    window.parent.ShowMask();
    $.ajax({
        type : "POST",
        async: false,
        url : document.getElementById("ActionsUrlHidden").value + 'reTransferMeeting',
        data : {
            documentId : window.parent.GetQueryString('DocumentId'),
            transferId : window.parent.GetQueryString('TransferId')
        },
        dataType : "json",
        processData : true
    }).then(function(result) {
        window.parent.HideMask();
        if(result.AttendanceRequired==true){
            Alert(resources_PleaseAddAtLeastOneUserToAttendance);
        }else if(result.AgendaRequired==true){
            Alert(resources_PleaseAddAtLeastOneTaskToAgenda);
        }else{
            window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
            window.parent.ReBuildGridInActiveTab();
        }
    }).fail(function(xhr) {
    });
}
function stopMeeting(){
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"StopMeeting&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        BuildGrid();
        $("a[onclick='startMeeting()']").hide();
        $("a[onclick='stopMeeting()']").hide();
        $("a[onclick='skipMeetingTask()']").hide();
        $("a[onclick='resumeMeeting()']").hide();
        $("a[onclick='pauseMeeting()']").hide();
    });
}
function skipMeetingTask(){
    var agendaId = Store[currentAgendaIndex].Id;
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"SkipMeetingTask&documentId="+ $('#DocumentIdHidden').val()+"&agendaId="+ agendaId +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        clearInterval(interval);
        clearInterval(intervalUpdate);
        BuildGrid();
    });
}
function pauseMeeting(){
    var agendaId = Store[currentAgendaIndex].Id;
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"PauseMeeting&documentId="+ $('#DocumentIdHidden').val()+"&agendaId="+ agendaId +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        clearInterval(interval);
        clearInterval(intervalUpdate);
        BuildGrid();
        $("a[onclick='resumeMeeting()']").show();
        $("a[onclick='pauseMeeting()']").hide();
    });
}
function resumeMeeting(){
    var agendaId = Store[currentAgendaIndex].Id;
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"ResumeMeeting&documentId="+ $('#DocumentIdHidden').val()+"&agendaId="+ agendaId +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        clearInterval(interval);
        clearInterval(intervalUpdate);
        BuildGrid();
        $("a[onclick='resumeMeeting()']").hide();
        $("a[onclick='pauseMeeting()']").show();
    });
}
function getMeetingVotesByUserId(){
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"GetMeetingVoteByUserId&documentId="+ $('#DocumentIdHidden').val() +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        userVotes = result;
    });
}