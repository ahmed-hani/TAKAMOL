var Store = [];
var SelectedIndex;
var selectedAgenda = "0";
var meetingCreator = false;
var meetingStatus = "";
var defaultVoteVal = "";
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))

$(document).ready(function () {	
	getVoteList();
	var url = document.getElementById("ActionsUrlHidden").value+"GetMeetingPermissionByDocumentId&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val(); 
    $.ajax({
        url: url
    }).then(function (result){
    	if(result.Attendance.MeetingStatus!="Closed" || parent.GetQueryString('mode')=="Sent"){
	    	if(result.Attendance.MeetingOwner==true){
	    		meetingCreator = true;
	    	}
    	}
    	meetingStatus = result.Attendance.MeetingStatus;
    	if(meetingStatus=="Canceled"){
	    	$("#tb_Actions").remove();
	    	$(".agendaForm").remove();
    	}
        BuildGrid();
    });
	$("body").on("click",".edit-agenda",function(){
		var index = $(this).closest("tr").index();
		selectedAgenda = Store[index].Id;
		$("#SubjectInput").val(Store[index].Subject);
		$("#DiscussionDurationInput").val(Store[index].Duration);
		$("#vote").val(Store[index].VoteId).trigger("change");
	});
	$("body").on("click",".delete-agenda",function(){
		var index = $(this).closest("tr").index();
		window.parent.ShowConfirmation(resources_DeleteAgenda, resources_DeleteAgendaConfirmation, function () { 
			selectedAgenda = Store[index].Id;
			$.ajax({
				type: "POST",
				url: document.getElementById("ActionsUrlHidden").value + 'deleteAgenda',
				data: {
					agendaId : selectedAgenda
				},
			}).then(function (result) {
				if(result==true){
					$("#table tbody").html("");  
					BuildGrid();
				}
				selectedAgenda = "0";
			});
		}, null, true);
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
	}).on("click", ".deleteAttachment", function(e){
		e.preventDefault();
		var agendaId = $(this).closest(".dropdown").attr("id").replace("drop-","");
		deleteAgendaAttachment(agendaId);
	});;
	$('body').keypress(function (e) {
		var key = e.which;
		if(key == 13){
			e.preventDefault();
			Add();
		}
	});  
});

function BuildGrid() {
    var url = document.getElementById("ActionsUrlHidden").value + 'getAgendaByDocumentId';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val(),
        delegatedId: $("#DelegatedUserGtIdHidden").val()
    });
    CallWebMethod(url, data, function (data) {
		Store = [];
		if(GetQueryString('ViewMode')=="false" || meetingCreator==true){
			if(parent.GetQueryString("mode")=="Sent"){
		    	$("#tb_Actions").remove();
		    	$(".agendaForm").remove();
			}else{
	        	$("#tb_Actions").show();
		    	$(".agendaForm").show();
			}
        }else{
	    	$("#tb_Actions").remove();
	    	$(".agendaForm").remove();
	    }
        for (var i = 0; i < data.length; i++) {
            Store.push({ 
            	Id: data[i].dkey,
            	Subject: data[i].subject,
            	Duration: data[i].discussionDuration,
            	VoteId: data[i].voteId
			});

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

            CreateHiddenTd(tr, data[i].dkey);
            CreateTd(tr, data[i].subject);
            CreateTd(tr, data[i].discussionDuration+" "+resources_Minutes);
            CreateTd(tr, data[i].voteName);
			if(GetQueryString('ViewMode')=="false" || meetingCreator==true){
				if(parent.GetQueryString("mode")=="Sent" || meetingStatus=="Canceled"){
		    		CreateTd(tr,"");
				}else{
					CreateTd(tr, "<span id='drop-"+data[i].dkey+"' class='dropdown mr-5 ml-5'>"
									+ "<img class='attachModal dropbtn' src='apps/mmsc/images/Resources/Attachment.svg'>"
									+ "<div class='dropdown-content'>"
									    + "<a href='javascript:()' class='uploadAttachment d-none'>"+resources_UploadAttachment+"</a>"
									    + "<a href='javascript:()' class='viewAttachment d-none'>"+resources_ViewAttach+"</a>"
									    + "<a href='javascript:()' class='deleteAttachment d-none'>"+resources_DeleteAttach+"</a>"
									    + "<a class='loading text-center p-0'><img height='30' src='apps/mmsc/images/Resources/loading.svg'></a>"
								    + "</div>"
							    + "</span>"
							+ "<span class='edit-agenda mr-5 ml-5'><img src='apps/mmsc/images/Resources/Edit.svg'></span>"
							+ "<span class='delete-agenda mr-5 ml-5'><img src='apps/mmsc/images/Resources/Delete.svg'></span>", resources_Edit);
					tr.lastElementChild.classList.add("text-center");
					tr.lastElementChild.classList.remove("trimText");
				}
		    }else{
		    	CreateTd(tr,"");
		    }
            $("#table tbody").append(tr);        
        }        
    }, function (error) { });

}

function Add() {
	var subject = $("#SubjectInput").val();
	var duration = $("#DiscussionDurationInput").val();
	var voteId = $("#vote").select2("data")[0].id;
	if(subject=="" || duration == ""){
        Alert(resources_FillMandatoryFields);
    }else{	
		if(duration<1){
			Alert(resources_SelectDurationGreaterThanZero);
		}else{
			$.ajax({
				type: "POST",
				url: document.getElementById("ActionsUrlHidden").value + 'addAgenda',
				data: {
					agendaId : selectedAgenda,
					subject : subject,
					duration : duration,
					voteId : voteId,
					documentId :$("#DocumentIdHidden").val()
				},
			}).then(function (result) {
				$("#table tbody").html("");  
				BuildGrid();
				clear();
			});
		}
	}
}
function clear(){
	selectedAgenda = "0";
	$("#SubjectInput").val("");
	$("#DiscussionDurationInput").val("");
	$("#vote").val(defaultVoteVal).trigger('change');
}
function getVoteList() {
	var votes = [];
	$.ajax({
		url: 'MMSC?C=GetVoteList',
		async: false
	}).then(function (result) {
		votes = [];
		for (var i = 0; i < result.length; i++) {
			if (result[i].default == "true") {
				defaultVoteVal = result[i].id;
			}
			votes.push({ id: result[i].id, text: result[i].text });
		}
		if(defaultVoteVal == ""){
			defaultVoteVal = result[0].id;
		}
	});
	var controlObj = {
		"Type": "list",
		"DBName": "CTS",
		"TableName": "MEETING_VOTE",
		"IdField": "DKEY",
		"TextField": "NAME_AR",
		"values": votes
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	if(values) {
		add.setValues(jsonArrayToHashmap(values));
	}
	add.setName("vote");
	add.setParent($("#voteDiv"));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.initiate();
	$("#vote").val(defaultVoteVal).change();
}

function upload(agendaId){
	window.parent.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=Records/fileuploadMMS.htm&DBName=CTS&TableName=MEETING_AGENDA&DBTable=MEETING_AGENDA" +
			"&UniqueKeyValue="+agendaId+"&ContextParams=R.ProfileURI=;R.ProfileContext=PRF;R.UPLOAD.ShuntURI=esdb:///CTS/MEETING_AGENDA/", $(window.parent).width()-500, $(window.parent).height()-200, resources_UploadAttachment,
			false, false, null, window.name);
}	

function checkAgendaAttachment(agendaId){
    if(meetingCreator==true){
		$("#drop-"+agendaId + " .loading").removeClass("d-none");
		var url = document.getElementById("ActionsUrlHidden").value+"CheckAgendaAttachment&agendaId="+ agendaId; 
	    $.ajax({
	        url: url
	    }).then(function (result){
	    	if(result.itemId == undefined){
	    		$("#drop-"+agendaId + " .uploadAttachment").removeClass("d-none");
	    		$("#drop-"+agendaId + " .viewAttachment").addClass("d-none");
	    		$("#drop-"+agendaId + " .deleteAttachment").addClass("d-none");
	    	}else{
	    		$("#drop-"+agendaId + " .uploadAttachment").addClass("d-none");
	    		$("#drop-"+agendaId + " .viewAttachment").removeClass("d-none");
	    		$("#drop-"+agendaId + " .deleteAttachment").removeClass("d-none");
	    	}
	    	$("#drop-"+agendaId + " .loading").addClass("d-none");
	    });
	}
}

function deleteAgendaAttachment(agendaId){
    if(meetingCreator==true){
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