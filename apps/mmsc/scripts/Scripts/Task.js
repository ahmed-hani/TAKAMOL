var PreviousStructureName;
var PreviousUserName;
var calendarLanguage = 'en';    
var calendarType = 'gregorian';  
var CurrentBaseDocument = [];
var canConfirm = false;
var meetingOwner = false;
var Store = [];
var intervalUpdate;
var interval;
var meetingStarted = false;
var userVotes = [];
var webSocket;
var discussionDuration = 0;
var currentAgendaIndex = 0;
var unreadChatCount = 0;
var meetingData = "";
var attendanceArray = {};
var voteOptionArray = {};
var votesCount = [];
var finalVote = {};
$(document).ready(function () {
    var userId= $('#TokenHidden').val();
    if (webSocket == undefined || webSocket.readyState == WebSocket.CLOSED){
        var contextUrl = window.location;
//         local
        contextUrl = contextUrl.protocol + "//" + contextUrl.host + "/" + contextUrl.pathname.split('/')[1];
//         live
//        contextUrl = contextUrl.protocol + "//" + contextUrl.host;
        if(contextUrl.indexOf("https")!= -1){
//            contextUrl = contextUrl.replace(/https/g,'wss');    
        	contextUrl = "wss://mms.rcjy.gov.sa:443"
//        	contextUrl = "wss://10.1.1.55:443";
        }else if(contextUrl.indexOf("http")!= -1){
            contextUrl =contextUrl.replace(/http/g,'ws');   
        }            
//        webSocket = new WebSocket(contextUrl+"/meetingStream/"+GetQueryString('DocumentId'), ["HTTP/1.1"]);    
        webSocket = new WebSocket(contextUrl+"/meetingStream/"+GetQueryString('DocumentId'));    
//        webSocket = new WebSocket(contextUrl+"/meetingStream/"+GetQueryString('DocumentId'), {
//	    		protocolVersion: 8,
//	    		origin: "",
//	    		rejectUnauthorized: false
//	    });
    }
    webSocket.onopen = function(event) {};
    webSocket.onmessage = function(event) {
        var data = JSON.parse(event.data);
		meetingData = data;
        if(data.method=="start meeting"){
            startTimer(0);
            $("a[onclick='startMeeting()']").hide();
            $("a[onclick='pauseMeeting()']").show();
            $("a[onclick='skipMeetingTask()']").show();
            $("a[onclick='stopMeeting()']").show();
        }else if(data.method=="pause meeting"){
            clearInterval(intervalUpdate);
            $("a[onclick='resumeMeeting()']").show();
            $("a[onclick='pauseMeeting()']").hide();
            startTask(currentAgendaIndex,discussionDuration,true);
        }else if(data.method=="resume meeting"){
            $("a[onclick='resumeMeeting()']").hide();
            $("a[onclick='pauseMeeting()']").show();
            startTask(currentAgendaIndex,discussionDuration,false);
            intervalUpdate = window.setInterval(function(){
                discussionDuration = parseInt(discussionDuration)-1;
                startTask(currentAgendaIndex,discussionDuration,false);
            },1000); 
        }else if(data.method=="skip task"){
            $("a[onclick='resumeMeeting()']").hide();
            $("a[onclick='pauseMeeting()']").show();
            clearInterval(intervalUpdate);
            skipTask(currentAgendaIndex);
            currentAgendaIndex++;
            if(Store[currentAgendaIndex]!=null){
                startNextMeetingTask();
                startTimer(currentAgendaIndex);
            }else{
                getMeetingSummary();
            }
        }else if(data.method=="stop meeting"){
            currentAgendaIndex++;
            getMeetingSummary();
        }else if(data.method=="generate report"){
            window.parent.LoadViewer();
        }else if(data.method=="vote"){
            if(meetingOwner==true){
                result = data.data;
                if(result!=null){
                	var voteResult = "";
                	var voteId = Store[currentAgendaIndex].VoteId;
                	var voteOptions = voteOptionArray[voteId];
                	for(var i=0; i< voteOptions.length; i++){
                		if(result[voteOptions[i].id]){
                			voteResult += "<div data-id='"+voteOptions[i].id+"'>" + voteOptions[i].text + " : " + result[voteOptions[i].id] + "</div>";
                		}else{
                			voteResult += "<div data-id='"+voteOptions[i].id+"'>" + voteOptions[i].text + " : 0</div>";
                		}
                		if(i< voteOptions.length-1){
                			voteResult += "<br>";
                		}
                	}
                    $("#TasksMainContainer #trbody_"+currentAgendaIndex+" td[title='voteResult']").html(voteResult);
                    if($('#trbody_'+currentAgendaIndex+" td:eq(5) .voteModal").length == 0){
                    	$('#trbody_'+currentAgendaIndex+" td:eq(5)").append("<img class='icon voteModal' src='apps/mmsc/images/Resources/AddNoteColor.svg' />");
                    }
                }
                boldSelectedFinalVote();
                parent.reloadVoteTab();
            }
        }else if(data.method=="meeting open"){
            meetingOwner = data.meetingOwner;
            BuildGrid(data);
            BuildAttendanceChatList();
            if(meetingOwner){
                $("a[onclick='pauseMeeting()']").hide();
                $("a[onclick='stopMeeting()']").hide();
                $("a[onclick='resumeMeeting()']").hide();
                $("a[onclick='skipMeetingTask()']").hide();
            }else{
                $("a[onclick='startMeeting()']").remove();
                $("a[onclick='pauseMeeting()']").remove();
                $("a[onclick='stopMeeting()']").remove();
                $("a[onclick='resumeMeeting()']").remove();
                $("a[onclick='skipMeetingTask()']").remove();
                $("a[onclick='generateMeetingReport()']").remove();
                $("a[onclick='transferForApproval()']").remove();
                $("a[onclick='generateFinalMeetingReport()']").remove();
            }
			if(data.meetingForApproval=="1"){
				if(meetingOwner){					
					$("a[onclick='approveReport()']").remove();
					$("a[onclick='approveReportWithComment()']").remove();
				}
			}else if(data.meetingForApproval=="2"){
				$("a[onclick='approveReport()']").remove();
				$("a[onclick='approveReportWithComment()']").remove();
                $("a[onclick='generateMeetingReport()']").remove();
                $("a[onclick='transferForApproval()']").remove();
                $("a[onclick='generateFinalMeetingReport()']").remove();
			}
			if(Store[Store.length-1].EndDate){
                getMeetingSummary();
            }else{
                if(data.meetingStarted){
                    if(meetingOwner){
                        $("a[onclick='startMeeting()']").hide();
                        $("a[onclick='pauseMeeting()']").show();
                        $("a[onclick='skipMeetingTask()']").show();
                        $("a[onclick='stopMeeting()']").show();
                    }
                    if(Store[currentAgendaIndex].IsPaused){
                        $("a[onclick='pauseMeeting()']").hide();
                        $("a[onclick='resumeMeeting()']").show();
                        var currentAgenda = Store[currentAgendaIndex];
                        discussionDuration = currentAgenda.Duration*60;
                        var startedDate = new Date(currentAgenda.StartDate).getTime();
                        var pauseDate = new Date(currentAgenda.PauseDate).getTime();
                        var pendingTime = "Paused";
                        if(currentAgenda.PausedTime==undefined){
                            pendingTime = (parseInt(pauseDate) - parseInt(startedDate)) / 1000;
                            pendingTime = parseInt(discussionDuration) - parseInt(pendingTime);
                        }else{
                            pendingTime = (parseInt(pauseDate) - parseInt(startedDate) - parseInt(currentAgenda.PausedTime)) / 1000;
                            pendingTime = parseInt(discussionDuration) - parseInt(pendingTime);
                        }
                        discussionDuration = pendingTime;
                        startTask(currentAgendaIndex,pendingTime,true);
                    }else{
                        if(Store[Store.length-1].EndDate){
                            getMeetingSummary();
                        }else{
                            $("a[onclick='pauseMeeting()']").show();
                            $("a[onclick='resumeMeeting()']").hide();
                            var currentAgenda = Store[currentAgendaIndex];
                            discussionDuration = currentAgenda.Duration*60;
                            var startedDate = new Date(currentAgenda.StartDate).getTime();
                            var dateNow = new Date().getTime();
                            var pendingTime = 0;
                            if(Store[currentAgendaIndex].PausedTime==undefined){
                                pendingTime = (new Date().getTime() - (parseInt(startedDate))) / 1000;
                            }else{
                                pendingTime = (new Date().getTime() - (parseInt(startedDate) + parseInt(Store[currentAgendaIndex].PausedTime))) / 1000;
                            }
                            pendingTime = Math.floor(discussionDuration - pendingTime);
                            discussionDuration = pendingTime;
                            startTimerWithPendingTime(currentAgendaIndex,pendingTime);
                        }                    
                    }
                }
            }
        }else if(data.method=="send message"){
            if(userId==data.senderId){
                appendMessage(true,data.message,data.sender, data.listUsers);
            }else{
                appendMessage(false,data.message,data.sender, data.listUsers);
            }
        }else if(data.method=="open attachment by id all"){
        	window.parent.openPDFViewer(data.itemId, data.attachId);
        }
		$(".meeting-action-buttons").fadeIn();
    };
    webSocket.onclose = function(event) {
        webSocket.close();
    };
    $(".meetingChat .panel-heading").click(function(){
        $(".meetingChat .panel-body").slideToggle("fast");
        unreadChatCount = 0;
        $(".meetingChat .panel-heading").html("Chat");
    });
    $('.inputMessage').on('keydown', function(e) {
        if (e.which == 13) {
            e.preventDefault();
            var message = $(this).val();
            var users = [];
            $(".private-message-label .attendance-chat-list .list-group-item.active").each(function() {
            	users.push($(this).attr("id"));
            });
            if(message.trim()!="" && users.length > 0){
                $(this).val("");
                var data = {
                    method : "send message",
                    message : message,
                    users : users
                }
                webSocket.send(JSON.stringify(data));
            }
        }
    });
    $('.send-message-btn').on('click', function(e) {
        e.preventDefault();
        var message = $(".inputMessage").val();
        var users = [];
        $(".private-message-label .attendance-chat-list .list-group-item.active").each(function() {
        	users.push($(this).attr("id"));
        });
        if(message.trim()!="" && users.length > 0){
        	$(".inputMessage").val("");
        	$(".inputMessage").focus();
            var data = {
                method : "send message",
                message : message,
                users : users
            }
            webSocket.send(JSON.stringify(data));
        }
    });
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
        if(meetingOwner){
        	window.parent.actionVoteTab("show");
        }else{
        	window.parent.actionVoteTab("remove");
        }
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
                $("#site-toolbarId > li[onclick='directApproveMeeting()']").remove();
                $("#site-toolbarId > li[onclick='cancelMeeting()']").remove();
            }
        }else{
            $("#site-toolbarId > li[onclick='confirmMeeting()']").remove();
            $("#site-toolbarId > li[onclick='rejectMeeting()']").remove();
            $("#site-toolbarId > li[onclick='retransferMeeting()']").remove();
            $("#site-toolbarId > li[onclick='directApproveMeeting()']").remove();
            $("#site-toolbarId > li[onclick='cancelMeeting()']").remove();
        }
        var btn = "<a onclick='{{btnClick}}' class='btn {{btnClass}}' style='margin: 0 2.5px;'>{{btnText}}</a>";
    	var tmpBtn = "";
        $("#site-toolbarId > li").each(function( index ) {
    		tmpBtn = btn.replace("{{btnText}}", $(this).text());
    		tmpBtn = tmpBtn	.replace("{{btnClick}}", $(this).attr("onclick"));
    		if($(this).attr("onclick") == "cancelMeeting()"){
    			tmpBtn = tmpBtn.replace("{{btnClass}}","btn-light-red");
    		}else if($(this).attr("onclick") == "rejectMeeting()"){
    			tmpBtn = tmpBtn.replace("{{btnClass}}","btn-red");
    		}else if($(this).attr("onclick") == "confirmMeeting()" || $(this).attr("onclick") == "directApproveMeeting()"){
    			tmpBtn = tmpBtn.replace("{{btnClass}}","btn-green");
    		}else{
    			tmpBtn = tmpBtn.replace("{{btnClass}}",'');
    		}
    		$(".meeting-approve-buttons").append(tmpBtn);
      	});
        $("#site-toolbarId").remove();
    });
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
        var data = {
            vote : selectedVote,
            agendaId : Store[currentAgendaIndex].Id,
            documentId : $("#DocumentIdHidden").val(),
            method : "vote"
        }
        webSocket.send(JSON.stringify(data));
    }).on("click",".agendaNote",function(e){
        var index = $(this).closest("tr").index();
        var agendaId = Store[index].Id;
        openAgendaNote(agendaId);
    }).on("click",".agendaVote",function(e){
        var index = $(this).closest("tr").index();
        var agendaId = Store[index].Id;
        openAgendaVote(agendaId);
    }).on("click", ".private-message-span", function(){
    	$(".attendance-chat-list").slideToggle("fast");
    }).on("click", ".private-message-label .attendance-chat-list .list-group-item", function(){
    	$(this).toggleClass("active");
    	var checkedListCount = $(".private-message-label .attendance-chat-list .list-group-item.active").length;
    	var listCount = $(".private-message-label .attendance-chat-list .list-group-item").length;
    	if(checkedListCount == listCount){
    		$('#selectAll').prop("checked", true);
    	}else{
    		$('#selectAll').prop("checked", false);
    	}
    }).on("click", ".voteModal", function(){
        var index = $(this).closest("tr").index();
        openVotePromot(index);
	}).on("click", ".modal .close", function(){
		$(this).closest(".modal").hide();
	}).on("click", ".attachModal", function(e){
		var agendaId = 0;
		agendaId = $(this).closest(".dropdown").attr("id").replace("drop-","");
		if($(this).parent().find(".dropdown-content").hasClass("show")){
			checkAgendaAttachment(agendaId);
		}
	}).on("click", ".uploadAttachment", function(e){
		e.preventDefault();
		var agendaId = $(this).closest(".dropdown").attr("id").replace("drop-","");
		upload(agendaId);
	}).on("click", ".viewAttachment", function(e){
		e.preventDefault();
		var agendaId = $(this).closest(".dropdown").attr("id").replace("drop-","");
		openAttachmentById(agendaId);
	}).on("click", ".viewAttachmentAll", function(e){
		e.preventDefault();
		var agendaId = $(this).closest(".dropdown").attr("id").replace("drop-","");
		openAttachmentByIdAll(agendaId);
	}).on("click", ".deleteAttachment", function(e){
		e.preventDefault();
		var agendaId = $(this).closest(".dropdown").attr("id").replace("drop-","");
		deleteAgendaAttachment(agendaId);
	});
    
    $('#selectAll').change(function(){ 
    	var val = this.checked;
        $(".private-message-label .attendance-chat-list .list-group-item").each(function() {
        	if(val){        		
        		if(!$(this).hasClass('active'))
        			$(this).toggleClass("active");       		
        	}else{
        		if($(this).hasClass('active'))
        			$(this).toggleClass("active");       		
        	}
        });
    });
});


function BuildGrid(data){
//        getMeetingVotesByUserId();
    var meetingAgendaData = JSON.parse(data.meetingAgenda);
    var voteOptionData = data.agendaVoteOption;
	userVotes = JSON.parse(data.meetingAgendaVoteList);
    if(meetingOwner==false){
        $("#TasksMainContainer table thead th[title='voteResult']").remove();
    }
    Store = [];
    $("#TasksMainContainer table tbody").html("");
    for (var i = 0; i < meetingAgendaData.length; i++) {
        Store.push({ 
            Id: meetingAgendaData[i].dkey,
            Subject: meetingAgendaData[i].subject,
            Duration: meetingAgendaData[i].discussionDuration,
            VoteId: meetingAgendaData[i].voteId,
            StartDate: meetingAgendaData[i].startDate,
            EndDate: meetingAgendaData[i].endDate,
            PauseDate: meetingAgendaData[i].pauseDate,
            PausedTime: meetingAgendaData[i].pausedTime,
            IsPaused: meetingAgendaData[i].isPaused
        });
        var tr = document.createElement("tr");
        tr.id = 'trbody_' + i;
        tr.className = "body";
        CreateHiddenTd(tr, meetingAgendaData[i].dkey);
        CreateTd(tr, i+1);
        CreateTd(tr, meetingAgendaData[i].subject);
        CreateTd(tr, "", "voteOption");
        CreateTd(tr, meetingAgendaData[i].discussionDuration+" "+resources_Minutes, "discussionDuration");
        $("#TasksMainContainer table tbody").append(tr);
        if(meetingOwner==true){
            CreateTd(tr, "", "voteResult");
            $('#trbody_'+i+" td:eq(2)").append("<img class='icon agendaNote'  src='apps/mmsc/images/Resources/AddNoteColor.svg' />");
            if(Store[Store.length-1].EndDate){
            	$('#trbody_'+i+" td:eq(2)").append("<div id='drop-"+meetingAgendaData[i].dkey+"' class='dropdown icon'>"
	            			+ "<img class='attachModal dropbtn' src='apps/mmsc/images/Resources/Attachment.svg'>"
	            			+ "<div class='dropdown-content'>"
						    	+ "<a href='javascript:()' class='noAttachment d-none'>"+resources_NoAttachment+"</a>"
		            			+ "<a href='javascript:()' class='viewAttachment d-none'>"+resources_ViewAttach+"</a>"
		            			+ "<a href='javascript:()' class='viewAttachmentAll d-none'>"+resources_OpenAttachForAllAttendance+"</a>"
		            			+ "<a class='loading text-center p-0'><img height='30' src='apps/mmsc/images/Resources/loading.svg'></a>"
	            			+ "</div>"
            			+ "</div>");
            }else{
            	$('#trbody_'+i+" td:eq(2)").append("<div id='drop-"+meetingAgendaData[i].dkey+"' class='dropdown icon'>"
            			+ "<img class='attachModal dropbtn' src='apps/mmsc/images/Resources/Attachment.svg'>"
            			+ "<div class='dropdown-content'>"
	            			+ "<a href='javascript:()' class='uploadAttachment d-none'>"+resources_UploadAttachment+"</a>"
	            			+ "<a href='javascript:()' class='viewAttachment d-none'>"+resources_ViewAttach+"</a>"
	            			+ "<a href='javascript:()' class='viewAttachmentAll d-none'>"+resources_OpenAttachForAllAttendance+"</a>"
	            			+ "<a href='javascript:()' class='deleteAttachment d-none'>"+resources_DeleteAttach+"</a>"
	            			+ "<a class='loading text-center p-0'><img height='30' src='apps/mmsc/images/Resources/loading.svg'></a>"
            			+ "</div>"
        			+ "</div>");
            }
        }else{
        	$('#trbody_'+i+" td:eq(2)").append("<div id='drop-"+meetingAgendaData[i].dkey+"' class='dropdown icon'>"
					+ "<img class='attachModal dropbtn' src='apps/mmsc/images/Resources/Attachment.svg'>"
					+ "<div class='dropdown-content'>"
					    + "<a href='javascript:()' class='noAttachment d-none'>"+resources_NoAttachment+"</a>"
					    + "<a href='javascript:()' class='viewAttachment d-none'>"+resources_ViewAttach+"</a>"
					    + "<a class='loading text-center p-0'><img height='30' src='apps/mmsc/images/Resources/loading.svg'></a>"
				    + "</div>"
			    + "</div>");
        }

        if(meetingAgendaData[i].startDate!=undefined && meetingAgendaData[i].endDate!=undefined){
            skipTask(i);
        }else if(meetingAgendaData[i].startDate!=undefined && meetingAgendaData[i].endDate==undefined){
            currentAgendaIndex = i;
        }
        finalVote[meetingAgendaData[i].dkey] = meetingAgendaData[i].finalVoteId;
    }
    voteOptionArray = {};
    var voteOptionTempArray = [];
    var voteId = 0;
    for (var i = 0; i < voteOptionData.length; i++) {
    	if(voteOptionData[i].voteId != voteId){
    		if(voteOptionTempArray.length > 0){
    			voteOptionArray[voteId] = voteOptionTempArray;
    		}
    		voteId = voteOptionData[i].voteId;
    		voteOptionTempArray = [];
    		voteOptionTempArray.push(voteOptionData[i])
    	}else{
    		voteOptionTempArray.push(voteOptionData[i]);
    	}
    }
	voteOptionArray[voteId] = voteOptionTempArray;
	if(meetingData.meetingForApproval!="0"){
		getApprovalComments();
	}else{
		getRejectedInsturction();
		getNotes();
	}
    getVotesCount(true);
}
function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'Tasks.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/mmsc/images/Resources/', 'tb_Actions');
}
function confirmMeeting(){
    ShowMask();
    var data = new Object();
	data.documentId = $('#DocumentIdHidden').val();
	data.transferId = GetQueryString("TransferId");
	data.delegateId = $('#DelegatedUserGtIdHidden').val();
	data.confirmWithConflict = false;
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"ConfirmMeeting",
        data : data
    }).then(function (result){
        if(result.Started==false){
            if(result.Conflict){
				var conflictData = new Object();
				conflictData = result.ConflictData;
				var confirmText = resources_YouHaveConflictWith+" "+conflictData.ConflictSubject+" "+resources_From+" "+conflictData.ConflictStartTime+" "+resources_To+" "+conflictData.ConflictEndTime+" "+resources_DoYouWantToContinue;
				ShowConfirmation("Conflict", confirmText , function(){
					data.confirmWithConflict = true;
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value+"ConfirmMeeting",
						data : data
					}).then(function (result){
						if(result.Started==false){
							window.parent.CloseDialog();
							window.parent.parent.CloseDialog();
							window.parent.ReBuildGridInActiveTab();
							window.top.RefreshTree();
							window.top.RefreshCalendar();
						}else{
							Alert(resources_MeetingAlreadyStarted);
						}
						HideMask();
					});
				}, function(){}, true,false);
            }else{
                window.parent.CloseDialog();
                window.parent.parent.CloseDialog();
                window.parent.ReBuildGridInActiveTab();
                window.top.RefreshTree();
                window.top.RefreshCalendar();
            }
        }else{
            Alert(resources_MeetingAlreadyStarted);
        }
        HideMask();
    });
}
function rejectMeeting(){
    $(".sweet-alert textarea").css("border-color","#d7d7d7");
    swal({
        title: resources_RejectMeeting,
        html:true,
        text: "<p style='display: block;'>"+resources_RejectMeetingConfirmation+"</p><br>" +
                "<textarea id='rejectComment' style='resize: none;'/></textarea>",
        showCancelButton: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        closeOnConfirm: false,
        animation: "slide-from-top"
    }, function (inputValue) {
        if (inputValue === false) {
        } else {
            var rejectCause = $("#rejectComment").val();
            if(rejectCause.trim()==""){
                $(".sweet-alert #rejectComment").css("border-color","#ff0000");
            }else{
                rejectCause = rejectCause.replace(/\n/g, '<br/>');
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value+"RejectMeeting",
                    data:{
                        documentId : $('#DocumentIdHidden').val(),
                        transferId : $('#TransferIdHidden').val(),
                        delegateId : $('#DelegatedUserGtIdHidden').val(),
                        rejectCause : rejectCause
                    }
                }).then(function () {
                    swal.close();
                    window.parent.CloseDialog();
                    window.parent.parent.CloseDialog();
                    window.parent.ReBuildGridInActiveTab();
                    window.top.RefreshTree();
                    window.top.RefreshCalendar();
                });
            }
        }
    });
}
function startMeeting(){
    var data = {
        method : "start meeting",
        agendaId : Store[currentAgendaIndex].Id
    }
    webSocket.send(JSON.stringify(data));
}
function startTimer(taskIndex){
    discussionDuration = Store[currentAgendaIndex].Duration*60;
    showVoteOption(taskIndex);
    startTask(currentAgendaIndex,discussionDuration,false);
    intervalUpdate = window.setInterval(function(){
        discussionDuration = parseInt(discussionDuration)-1;
        startTask(currentAgendaIndex,discussionDuration,false);
    },1000);
}
function startTimerWithPendingTime(taskIndex,pendingTime){
    discussionDuration = pendingTime;
    showVoteOption(taskIndex);
    startTask(currentAgendaIndex,discussionDuration,false);
    intervalUpdate = window.setInterval(function(){
        discussionDuration = parseInt(discussionDuration)-1;
        startTask(currentAgendaIndex,discussionDuration,false);
    },1000);
}
function skipTask(taskIndex){
    showVoteOption(taskIndex);
    $("input[name='vote_"+taskIndex+"']").attr("disabled","disabled");
    $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Done);
    $("#trbody_"+taskIndex).css("background-color","rgba(0,150,255,0.1)");
}
function startTask(taskIndex,time,paused){
    if(paused){
        if(time<=0){
        	var newTime = time*(-1);
            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Paused+"<br><br>"+secondsTimeSpanToHMS(newTime)+"-");
            $("#trbody_"+taskIndex).css("background-color","rgba(255,0,0,0.25)");
        }else{
            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Paused+"<br><br>"+secondsTimeSpanToHMS(time));
            $("#trbody_"+taskIndex).css("background-color","rgba(0,255,0,0.25)");
        }
    }else{
        if(time<=0){
        	var newTime = time*(-1);
            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(secondsTimeSpanToHMS(newTime)+"-");
            $("#trbody_"+taskIndex).css("background-color","rgba(255,0,0,0.25)");
//            $("input[name='vote_"+taskIndex+"']").attr("disabled","disabled");
//            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(resources_Done);
//            $("#trbody_"+taskIndex).css("background-color","rgba(0,150,255,0.1)");
//            if(meetingOwner==true){
//                skipMeetingTask();
//            }
        }else{
            $("#trbody_"+taskIndex+" td[title='discussionDuration']").html(secondsTimeSpanToHMS(time));
            $("#trbody_"+taskIndex).css("background-color","rgba(0,255,0,0.25)");
        }
    }
//    showVoteOption(taskIndex);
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
function openAgendaNote(agendaId) {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/AgendaNotesForm.html&UseFM=yes&TransferId=' + $('#TransferIdHidden').val() +'&DocumentId=' + $('#DocumentIdHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&agendaId=" + agendaId, 700, 420, resources_Notes, false, false);
}
function openAgendaVote(agendaId) {
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/AgendaVoteList.html&UseFM=yes&TransferId=' + $('#TransferIdHidden').val() +'&DocumentId=' + $('#DocumentIdHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&agendaId=" + agendaId, 700, 420, resources_Notes, false, false);
}
function getMeetingSummary(){
    $(".meeting-summary").html(resources_MeetingEnded);
	if(meetingData.meetingForApproval=="0"){
        if(meetingOwner){
    		$(".meeting-report").show();
    		$("a[onclick='approveReport()']").remove();
    		$("a[onclick='approveReportWithComment()']").remove();
        }
	}else if(meetingData.meetingForApproval=="1"){
		$(".meeting-report").show();
		if(meetingOwner){
			$("a[onclick='approveReport()']").remove();
			$("a[onclick='approveReportWithComment()']").remove();
		}else{
			$("a[onclick='generateMeetingReport()']").remove();
			$("a[onclick='transferForApproval()']").remove();
			$("a[onclick='generateFinalMeetingReport()']").remove();
		}
	}else{
        $(".meeting-report").show();
        $("a[onclick='approveReport()']").remove();
        $("a[onclick='approveReportWithComment()']").remove();
        if(!meetingOwner){
    		$("a[onclick='generateMeetingReport()']").remove();
    		$("a[onclick='transferForApproval()']").remove();
    		$("a[onclick='generateFinalMeetingReport()']").remove();
        }
	}
    $("a[onclick='startMeeting()']").hide();
    $("a[onclick='stopMeeting()']").hide();
    $("a[onclick='skipMeetingTask()']").hide();
    $("a[onclick='resumeMeeting()']").hide();
    $("a[onclick='pauseMeeting()']").hide();
    $("#TasksMainContainer table [title='voteOption']").remove();
    $("#TasksMainContainer table [title='discussionDuration']").remove();
    getVotesCount(true);
}
function generateMeetingReport(){
    ShowMask();
    if(meetingOwner==true){
        var url = document.getElementById("ActionsUrlHidden").value+"GenerateMeetingReportByDocumentId&documentId="+ window.GetQueryString('DocumentId')+"&transferId="+ window.GetQueryString('TransferId')+"&delegateId="+ $('#DelegatedUserGtIdHidden').val();
        $.ajax({
            url: url
        }).then(function (result){
            var data = {
                method : "generate report"
            }
            webSocket.send(JSON.stringify(data));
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
                var version = 0;
                for(var i=0;i<result.length;i++){
                    if(result[i].TEMPLATE_VERSION != version){
                        version = result[i].TEMPLATE_VERSION;
                        $("#TasksMainContainer .rejectionSection").append("<br><p style='line-height:30px;' class='version-paragraph'><b>"+resources_Version+" "+version+" :</b></p>");
                    }
                    if(result[i].hasOwnProperty('TRANSFER_SUBJECT') && result[i].NEED_CONFIRMATION == 1){
                        $("#TasksMainContainer .rejectionSection").append("<p style='line-height:30px;'><b>"+result[i].FIRSTNAME_AR+"</b> : "+resources_RejectMeeting+"</b> : "+result[i].TRANSFER_SUBJECT+"</p>");
                    }else if(!result[i].hasOwnProperty('TRANSFER_SUBJECT') && result[i].NEED_CONFIRMATION == 0){
						$("#TasksMainContainer .rejectionSection").append("<p style='line-height:30px;'><b>"+result[i].FIRSTNAME_AR+"</b> : "+resources_NotNeedApprove+"</p>");
					} else if( result[i].NEED_CONFIRMATION == 1  && result[i].CONFIRMED == 1){
						$("#TasksMainContainer .rejectionSection").append("<p style='line-height:30px;'><b>"+result[i].FIRSTNAME_AR+"</b> : "+resources_Approved+"</p>");
					}
                }
            }
        }
    });
}

function getNotes(){
    var url2 = document.getElementById("ActionsUrlHidden").value+"transfertemplateversionandretransfercomment&transferId="+ $('#TransferIdHidden').val(); 
    $.ajax({
        url: url2
    }).then(function (result){
        if(result != null && result.RETRANSFER_COMMENT != null){
            $("#TasksMainContainer .retransferSection").html("<h2 style='margin-top:10px;text-align:center;font-size:20px;line-height:40px;'>"+resources_Notes+"</h2>");
            $("#TasksMainContainer .retransferSection").append("<br><p style='line-height:30px;' class='version-paragraph'><b>"+resources_Version+" "+result.TEMPLATE_VERSION+" :</b></p>");
			$("#TasksMainContainer .retransferSection").append("<p style='line-height:30px;'><b>"+result.RETRANSFER_COMMENT+"</b></p>");
        }
    });
}

function retransferMeeting(){
    $(".sweet-alert textarea").css("border-color","#d7d7d7");
    swal({
        title: resources_ResendToApprove,
        html:true,
        text: "<p style='display: block;'>"+resources_Notes+"</p><br>" +
                "<textarea id='retransferComment' style='resize: none;'/></textarea>",
        showCancelButton: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        closeOnConfirm: false,
        animation: "slide-from-top"
    }, function (inputValue) {
        if (inputValue === false) {
        } else {
            window.parent.ShowMask();
            var retransferComment = $("#retransferComment").val();
            if(retransferComment.trim()==""){
                $(".sweet-alert #retransferComment").css("border-color","#ff0000");
            }else{
            	retransferComment = retransferComment.replace(/\n/g, '<br/>');
            	$.ajax({
                    type : "POST",
                    async: false,
                    url : document.getElementById("ActionsUrlHidden").value + 'reTransferMeeting',
                    data : {
                        documentId : window.parent.GetQueryString('DocumentId'),
                        transferId : window.parent.GetQueryString('TransferId'),
                        comment : retransferComment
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
                        window.top.RefreshTree();
                        window.top.RefreshCalendar();
                    }
                });
            }
        }
    });
}
function stopMeeting(){
    var data = {
        method : "stop meeting"
    }
    webSocket.send(JSON.stringify(data));
}
function skipMeetingTask(){
    var data = {
        method : "skip task",
        agendaId : Store[currentAgendaIndex].Id
    }
    webSocket.send(JSON.stringify(data));
}
function startNextMeetingTask(){
    var data = {
        method : "start next task",
        agendaId : Store[currentAgendaIndex].Id
    }
    webSocket.send(JSON.stringify(data));
}
function pauseMeeting(){
    var data = {
        method : "pause meeting",
        agendaId : Store[currentAgendaIndex].Id
    }
    webSocket.send(JSON.stringify(data));
}
function resumeMeeting(){
    var data = {
        method : "resume meeting",
        agendaId : Store[currentAgendaIndex].Id
    }
    webSocket.send(JSON.stringify(data));
}
function showVoteOption(taskIndex){
    if($("#trbody_"+taskIndex+" td[title='voteOption']").html()==""){
        var voteId = Store[taskIndex].VoteId;
        if(voteOptionArray[voteId]){
        	var voteOptions = voteOptionArray[voteId];
        	for(var i=0; i<voteOptions.length; i++){
        		var option = "<input type='radio' value='"+voteOptions[i].id+"' name='vote_"+taskIndex+"'> <span>"+voteOptions[i].text+"</span><br>";
        		$("#trbody_"+taskIndex+" td[title='voteOption']").append(option);
        	}
        }
    }
    if(userVotes.length > 0){   
    	for(var i=0;i<userVotes.length;i++){
    		if(userVotes[i].agendaId == Store[taskIndex].Id && $("input[name='vote_"+taskIndex+"'][value='"+userVotes[i].vote+"']").length > 0){
    			$("input[name='vote_"+taskIndex+"'][value='"+userVotes[i].vote+"']").prop('checked', true);
    		}
    	}
    }
}
//function getMeetingVotesByUserId(){
//    $.ajax({
//        async:false,
//        url: document.getElementById("ActionsUrlHidden").value+"GetMeetingVoteByUserId&documentId="+ $('#DocumentIdHidden').val() +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
//    }).then(function (result){
//        userVotes = result;
//    });
//}
function getVotesCount(async){
    if(meetingOwner==true){
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value+"getMeetingVotesCount",
            async: async,
            data : {
                documentId : $("#DocumentIdHidden").val()
            }
        }).then(function (result){
        	votesCount = result;
            if(result!=null){
                for(var i=0;i<result.length;i++){
                    if((i<=currentAgendaIndex || Store[Store.length-1].EndDate) && meetingData.meetingStarted){
	                	var voteResult = "";
	                	var voteId = Store[i].VoteId;
	                	var voteOptions = voteOptionArray[voteId];
	                	if(voteOptions != undefined){
	                		for(var j=0; j< voteOptions.length; j++){
	                			if(result[i].AgendaVote[voteOptions[j].id]){
	                				voteResult += "<div data-id='"+voteOptions[j].id+"'>" + voteOptions[j].text + " : " + result[i].AgendaVote[voteOptions[j].id] + "</div>";
	                			}else{
	                				voteResult += "<div data-id='"+voteOptions[j].id+"'>" + voteOptions[j].text + " : 0</div>";
	                			}
	                			if(j< voteOptions.length-1){
	                				voteResult += "<br>";
	                			}
	                		}
	                		$("#TasksMainContainer #trbody_"+i+" td[title='voteResult']").html(voteResult);
	                		$('#trbody_'+i+" td[title='voteResult']").append("<img class='icon voteModal' src='apps/mmsc/images/Resources/AddNoteColor.svg' />");
	                	}
                    }
                }
            }
            boldSelectedFinalVote();
        });
    }
}
function appendMessage(fromMe, message, sender, listUsers){
    var chatClass = "msg-right";
    var users = "";
    var usersIcon = "fa fa-users";
    if(!fromMe){
        chatClass = "msg-left";
    }
    if(listUsers.length == 1){
    	usersIcon = "fa fa-user";
    }
    for(var i=0; i< listUsers.length; i++){
    	if(i< listUsers.length - 1){
    		users += attendanceArray[listUsers[i]]+ ", ";
    	}else{
    		users += attendanceArray[listUsers[i]];    		
    	}
    }
    var chatDiv = "<div class='"+chatClass+"'><h4>"+sender+"<small style='float: left' title='"+users+"'><i class='"+usersIcon+"'></i></small></h4>"+message+"</div>"
    var chatItem = $(chatDiv);
    $(".meetingChat #messages").append(chatItem);
//    $('[data-toggle="tooltip"]').tooltip();
    $(".meetingChat #messages").animate({
        scrollTop: $(".meetingChat #messages")[0].scrollHeight - $(".meetingChat #messages")[0].clientHeight
    }, 100);
    if($(".meetingChat .panel-body").css('display')=='none'){
        unreadChatCount++;
        // $(".meetingChat .panel-heading").html("Chat ("+unreadChatCount+")");
        $(".meetingChat .panel-heading").html("Chat - "+unreadChatCount+" New Message");
    }
}
function transferForApproval(){
    window.parent.ShowMask();
    $.ajax({
        type : "POST",
        async: false,
        url : document.getElementById("ActionsUrlHidden").value + 'transferMeetingForApproval',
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
        }else if(result.MeetingSummaryRequired==true){
        	Alert(resources_TheMeetingSummaryMustBeCreatedBeforeSendForApproval);
        }else{
            window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
            window.parent.ReBuildGridInActiveTab();
            window.top.RefreshTree();
            window.top.RefreshCalendar();
        }
    }).fail(function(xhr) {
    });
}
function approveReport(){
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"ApproveReport&documentId=",
		data : {
            documentId : window.parent.GetQueryString('DocumentId'),
            transferId : window.parent.GetQueryString('TransferId'),
			delegateId : $('#DelegatedUserGtIdHidden').val(),
            comment : ''
        },
        dataType : "json",
        processData : true
    }).then(function (result){
		window.parent.CloseDialog();
        window.parent.parent.CloseDialog();
        window.parent.ReBuildGridInActiveTab();
		window.top.RefreshTree();
        window.top.RefreshCalendar();
        HideMask();
    });
}
function approveReportWithComment(){
	$(".sweet-alert #approvalReportComment").css("border-color","#d7d7d7");
    swal({
    	title: resources_Comment,
        html:true,
        text: "<textarea id='approvalReportComment' rows='5' style='resize: none;'></textarea>",
        showCancelButton: true,
        confirmButtonText: resources_Ok,
        cancelButtonText: resources_Cancel,
        closeOnConfirm: false,
        animation: "slide-from-top"
    }, function (inputValue) {
        if (inputValue === false) {
        } else {
            var approvalReportComment = $("#approvalReportComment").val();
            if(approvalReportComment.trim()==""){
                $(".sweet-alert #approvalReportComment").css("border-color","#ff0000");
            }else{
            	window.parent.ShowMask();
            	approvalReportComment = approvalReportComment.replace(/\n/g, '<br/>');
				$.ajax({
					url: document.getElementById("ActionsUrlHidden").value+"ApproveReport&documentId=",
					data : {
						documentId : window.parent.GetQueryString('DocumentId'),
						transferId : window.parent.GetQueryString('TransferId'),
						delegateId : $('#DelegatedUserGtIdHidden').val(),
						comment : approvalReportComment
					},
					dataType : "json",
					processData : true
				}).then(function (result){
                    swal.close();
					window.parent.CloseDialog();
					window.parent.parent.CloseDialog();
					window.parent.ReBuildGridInActiveTab();
					window.top.RefreshTree();
					window.top.RefreshCalendar();
					HideMask();
				});
            }
        }
    });
}
function getApprovalComments(){
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"GetApprovalComments",
		data : {
			documentId : window.parent.GetQueryString('DocumentId'),
			delegateId : $('#DelegatedUserGtIdHidden').val()
		},
		dataType : "json",
		processData : true
    }).then(function (result){
        if(meetingOwner==true){
            if(result.ApprovalComments.length>0){
                $("#TasksMainContainer .rejectionSection").html("<h2 style='margin-top:10px;text-align:center;font-size:20px;line-height:40px;'>"+resources_Comments+"</h2>");
                var version = 0;
                for(var i=0;i<result.ApprovalComments.length;i++){
                    if(result.ApprovalComments[i].TEMPLATE_VERSION != version){
                        version = result.ApprovalComments[i].TEMPLATE_VERSION;
                        $("#TasksMainContainer .rejectionSection").append("<br><p style='line-height:30px;' class='version-paragraph'><b>"+resources_Version+" "+version+" :</b></p>");
                    }
                    if(result.ApprovalComments[i].hasOwnProperty('APPROVAL_COMMENT')){
                        $("#TasksMainContainer .rejectionSection").append("<p style='line-height:30px;'><b>"+result.ApprovalComments[i].FIRSTNAME_AR+"</b> : "+resources_ApprovedWithComment+" - "+result.ApprovalComments[i].APPROVAL_COMMENT+"</p>");
                    }else{
                        $("#TasksMainContainer .rejectionSection").append("<p style='line-height:30px;'><b>"+result.ApprovalComments[i].FIRSTNAME_AR+"</b> : "+resources_Approved+"</p>");
                    }
                }
                if(result.AllApproved==true && meetingData.meetingForApproval!=2){
                    $(".version-paragraph:last b").append(" ["+resources_AllApprovedOnMeetingReport+"]");
                }
            }
        }
    });
}
function generateFinalMeetingReport(){
    ShowMask();
    if(meetingOwner==true){
        var url = document.getElementById("ActionsUrlHidden").value+"generateFinalMeetingReportByDocumentId&documentId="+ window.GetQueryString('DocumentId')+"&transferId="+ window.GetQueryString('TransferId') +"&delegateId="+ $('#DelegatedUserGtIdHidden').val();
        $.ajax({
            url: url
        }).then(function (result){
            var data = {
                method : "generate final meeting report"
            }
            webSocket.send(JSON.stringify(data));
            window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
            window.parent.ReBuildGridInActiveTab();
            window.top.RefreshTree();
            window.top.RefreshCalendar();
            HideMask();
        });
    }
}
function cancelMeeting(){
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"CancelMeeting&documentId="+ $('#DocumentIdHidden').val()+"&transferId="+ GetQueryString("TransferId") +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        if(result.Cancel==true){
            window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
            window.parent.ReBuildGridInActiveTab();

            window.top.RefreshTree();
            window.top.RefreshCalendar();
        }
        HideMask();
    });
}
function directApproveMeeting(){
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"DirectApproveMeeting&documentId="+ $('#DocumentIdHidden').val()+"&transferId="+ GetQueryString("TransferId") +"&delegateId="+ $('#DelegatedUserGtIdHidden').val()
    }).then(function (result){
        if(result.Approved==true){
            window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
            window.parent.ReBuildGridInActiveTab();

            window.top.RefreshTree();
            window.top.RefreshCalendar();
        }
        HideMask();
    });
}

function BuildAttendanceChatList() {
    var url = document.getElementById("ActionsUrlHidden").value + 'getattendancechbydocumentid';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val(),
    });
    CallWebMethod(url, data, function (data) {
    	attendanceArray = {};
    	var list = $(".private-message-label .attendance-chat-list .list-group");
    	list.empty();
        for (var i = 0; i < data.length; i++) {
        	attendanceArray[data[i].userId] = data[i].userName;
        	if(data[i].userId != $("#TokenHidden").val()){
        		list.append("<li class='list-group-item active' id='"+data[i].userId+"'>"+data[i].userName+"</li>");
        	}
        }        
    }, function (error) { });

}
function openVotePromot(index){
    if(meetingOwner==true){
	    var agendaId = Store[index].Id;
		var voteId = Store[index].VoteId;
		var voteOptions = voteOptionArray[voteId];
	    var options = "";
		for(var i=0; i< voteOptions.length; i++){
			var optionSelected = "";
			if(finalVote[agendaId] == voteOptions[i].id){
				optionSelected = "selected";
			}
			options += "<option value='"+voteOptions[i].id+"' "+optionSelected+">"+voteOptions[i].text+"</option>";
		}
	    swal({
	        title: resources_Vote,
	        html:true,
	        text: "<p style='display: block;'>"+resources_voteResult+"</p><br>" +
	                "<select id='voteSelect' style='width: 100%;'>"+options+"</select>",
	        showCancelButton: true,
	        confirmButtonText: resources_Ok,
	        cancelButtonText: resources_Cancel,
	        closeOnConfirm: false,
	        animation: "slide-from-top"
	    }, function (inputValue) {
	        if (inputValue === false) {
	        } else {
	            var voteId = $("#voteSelect").val();
	            selectFinalVote(voteId, agendaId);
	        }
	    });
    }
}
function selectFinalVote(voteId, agendaId){
    if(meetingOwner==true){
    	$("#voteModal .modal-content").addClass("processing");
		var url = 'MMSC?C=selectFinalVote';
	    var data = JSON.stringify({
	        documentId: $("#DocumentIdHidden").val(),
	        agendaId: agendaId,
	        voteId: voteId    
	    });
	    CallWebMethod(url, data, function (data) {
	    	finalVote[agendaId] = voteId;
	    	boldSelectedFinalVote();
            swal.close();
	    }, function (error) { });
    }
}
function boldSelectedFinalVote(){
	for(var i=0; i < Store.length; i++){
		var agendaId = Store[i].Id;
		var voteId = Store[i].VoteId;
		var finalVoteId = finalVote[agendaId];
		$("#trbody_"+i+" td[title='voteResult'] div").css("font-weight","normal");
		$("#trbody_"+i+" td[title='voteResult'] div[data-id='"+finalVoteId+"']").css("font-weight","bold");
	}
}

function openAttachmentByIdAll(agendaId){
	ShowMask();
    var data = {
        method : "open attachment by id all",
        agendaId: agendaId
    }
    webSocket.send(JSON.stringify(data));
    HideMask();
}

function openAttachmentById(agendaId){
	ShowMask();
	var url = document.getElementById("ActionsUrlHidden").value+"viewAgendaAttachment&agendaId="+ agendaId; 
    $.ajax({
        url: url
    }).then(function (result){
    	if(result.itemId != undefined && result.attachId){
    		window.parent.openPDFViewer(result.itemId, result.attachId);
    	}
    });
    HideMask();
}

function upload(agendaId){
	window.parent.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=Records/fileuploadMMS.htm&DBName=CTS&TableName=MEETING_AGENDA&DBTable=MEETING_AGENDA" +
			"&UniqueKeyValue="+agendaId+"&ContextParams=R.ProfileURI=;R.ProfileContext=PRF;R.UPLOAD.ShuntURI=esdb:///CTS/MEETING_AGENDA/", $(window.parent).width()-500, $(window.parent).height()-200, resources_UploadAttachment,
			false, false, null, window.name);
}	

function checkAgendaAttachment(agendaId){
	$("#drop-"+agendaId + " .loading").removeClass("d-none");
	var url = document.getElementById("ActionsUrlHidden").value+"CheckAgendaAttachment&agendaId="+ agendaId; 
    $.ajax({
        url: url
    }).then(function (result){
        if(meetingOwner==true){
	    	if(result.itemId == undefined){
	    		if($("#drop-"+agendaId + " .uploadAttachment").length > 0){
	    			$("#drop-"+agendaId + " .uploadAttachment").removeClass("d-none");
	    		}
	    		if($("#drop-"+agendaId + " .noAttachment").length > 0){
	    			$("#drop-"+agendaId + " .noAttachment").removeClass("d-none");
	    		}
	    		if($("#drop-"+agendaId + " .deleteAttachment").length > 0){
	    			$("#drop-"+agendaId + " .deleteAttachment").addClass("d-none");
	    		}
	    		$("#drop-"+agendaId + " .viewAttachment").addClass("d-none");
	    		$("#drop-"+agendaId + " .viewAttachmentAll").addClass("d-none");
	    	}else{
	    		if($("#drop-"+agendaId + " .uploadAttachment").length > 0){
	    			$("#drop-"+agendaId + " .uploadAttachment").addClass("d-none");
	    		}
	    		if($("#drop-"+agendaId + " .noAttachment").length > 0){
	    			$("#drop-"+agendaId + " .noAttachment").addClass("d-none");
	    		}
	    		if($("#drop-"+agendaId + " .deleteAttachment").length > 0){
	    			$("#drop-"+agendaId + " .deleteAttachment").removeClass("d-none");
	    		}
	    		$("#drop-"+agendaId + " .viewAttachment").removeClass("d-none");
	    		$("#drop-"+agendaId + " .viewAttachmentAll").removeClass("d-none");
	    	}
        }else{
	    	if(result.itemId == undefined){
	    		$("#drop-"+agendaId + " .viewAttachment").addClass("d-none");
	    		$("#drop-"+agendaId + " .noAttachment").removeClass("d-none");
	    	}else{
	    		$("#drop-"+agendaId + " .noAttachment").addClass("d-none");
	    		$("#drop-"+agendaId + " .viewAttachment").removeClass("d-none");
	    	}
        }
    	$("#drop-"+agendaId + " .loading").addClass("d-none");
    });
}

function deleteAgendaAttachment(agendaId){
    if(meetingOwner==true){
    	ShowConfirmation(resources_DeleteAttach, resources_DeleteConfirmation , function(){
			var url = document.getElementById("ActionsUrlHidden").value+"deleteAgendaAttachment&agendaId="+ agendaId; 
		    $.ajax({
		        url: url
		    }).then(function (result){
		    	if(result.success != undefined && result.success){
		    		Alert(resources_DeletedSuccessfully);
		    	}else{
		    		Alert(resources_AnErrorOccured);
		    	}
		    });
		}, function(){}, true,false);
    }
}