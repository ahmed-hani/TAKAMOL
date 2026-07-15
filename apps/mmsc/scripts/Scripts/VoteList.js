var Store = [];
var SelectedIndex;
var meetingStatus = "";
var meetingCreator = false;
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
$(document).ready(function () {	
	init();
});
function init(){
	var url = document.getElementById("ActionsUrlHidden").value+"GetMeetingPermissionByDocumentId&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val(); 
    $.ajax({
        url: url,
		async: false
    }).then(function (result){
		if(result.Attendance.MeetingOwner==true){
			meetingCreator = true;
			BuildGrid();
		}
		meetingStatus = result.Attendance.MeetingStatus;
    });
}
function BuildGrid() {
	if(meetingCreator==true){
		$.ajax({
            url: document.getElementById("ActionsUrlHidden").value+"getMeetingVotesCount",
            data : {
                documentId : $("#DocumentIdHidden").val(),
                detailVote : true,
            }
        }).then(function (result){
			$("#table tbody").html("");  
			for (var i = 0; i < result.length; i++) {
				var tr = document.createElement("tr");
				tr.className = "body";
				tr.classList.add("thead");
				if(i==0){
					CreateTd(tr, result[i].Subject + "<span class='vote-span'>"+resources_voteResult+"</span>" , result[i].Subject + ' - ' + resources_voteResult);
				}else{
					CreateTd(tr, result[i].Subject , result[i].Subject);
				}
				$("#table tbody").append(tr);
				var voteDetail = result[i].VoteDetail;
				for(var j=0; j< voteDetail.length; j++){
					tr = document.createElement("tr");
					var title = voteDetail[j].Username + " - " + voteDetail[j].Role;
					var detail = "<span>" + voteDetail[j].Username + " </span> - <span>" +  voteDetail[j].Role;
					if(voteDetail[j].Vote != undefined){
						detail += "</span><span class='vote-span'>" + voteDetail[j].Vote + "</span>"; 
						title += ' - ' + voteDetail[j].Vote;
					}else{
						detail += "</span><span class='vote-span'>" + resources_HeDidNotVote +"</span>"; 
						title += ' - ' + resources_HeDidNotVote;
					}
					CreateTd(tr, detail , title);
					$("#table tbody").append(tr);
				}
			}
		}, function (error) { });
	}
}