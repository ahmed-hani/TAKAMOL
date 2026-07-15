var Store = [];
var SelectedIndex;
var multi = false;
var nameField = "EntityHidden_attendance";
var displayField = "SingleEntityInput_attendance";
var selectedAttendance = "0";
var meetingStatus = "";
var meetingCreator = false;
if(multi){
    nameField = "MultipleEntityHidden_attendance";
	displayField = "SingleEntityInput_attendance";
}
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))


$(document).ready(function () {	
	getUsers();
	var url = document.getElementById("ActionsUrlHidden").value+"GetMeetingPermissionByDocumentId&documentId="+ $('#DocumentIdHidden').val()+"&delegateId="+ $('#DelegatedUserGtIdHidden').val(); 
    $.ajax({
        url: url
    }).then(function (result){
    	if(result.Attendance.MeetingStatus!="Closed" || parent.GetQueryString('mode')=="Sent"){
	    	if(result.Attendance.MeetingOwner==true){
	    		meetingCreator = true;
	    	}
	    	meetingStatus = result.Attendance.MeetingStatus;
	    	if(meetingStatus=="Canceled"){
		    	$("#tb_Actions").remove();
		    	$(".attendanceForm").remove();
	    	}
    	}
        BuildGrid();
    });
	$("body").on("click",".edit-attendance",function(){
		var index = $(this).closest("tr").index();
		selectedAttendance = Store[index].Id;
		$("#AttendanceUsers").append("<option selected value='" + Store[index].UserId + "'>" + Store[index].Name + "</option>");
		$("#AttendanceUsers").trigger('change.select2');
		$("#RoleInput").val(Store[index].Role);
		if(Store[index].NeedConfirmation==1){
			$('#ConfirmationInput').prop("checked",true);
		}else{
			$('#ConfirmationInput').prop("checked",false);
		}
	});
	$("body").on("click",".delete-attendance",function(){
		var index = $(this).closest("tr").index();
		window.parent.ShowConfirmation(resources_DeleteAttendance, resources_DeleteAttendanceConfirmation, function () { 
			selectedAttendance = Store[index].Id;
			$.ajax({
				type: "POST",
				url: document.getElementById("ActionsUrlHidden").value + 'deleteAttendance',
				data: {
					attendanceId : selectedAttendance
				},
			}).then(function (result) {
				if(result==true){
					BuildGrid();
				}
				selectedAttendance = "0";
			});
		}, null, true);
	});
	$("body").on("change", "#AttendanceUsers", function(){
		var forGrouping = $("#AttendanceUsers").select2("data")[0].forGrouping;
		if(forGrouping == "true"){
			$("#RoleInput").val($("#AttendanceUsers").select2("data")[0].text);
		}else{
			$("#RoleInput").val("");
		}
	});
	$('body').keypress(function (e) {
		var key = e.which;
		if(key == 13){
			e.preventDefault();
			Add();
		}
	});   
});


function getUsers() {
	var controlObj = {
		"Type": "addressbook",
		"IdField": "GctId-Id",
		"TextField": "FullNameAr",
		"url": "MMSC?C=GetStructureContactsAndGroups&token=" + $("#TokenHidden").val()
	}
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName("AttendanceUsers");
	add.setParent($("#AttendanceUsersDiv"));
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.initiate();
	return;
}

function BuildGrid() {
    var url = document.getElementById("ActionsUrlHidden").value + 'getAttendanceByDocumentId';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val(),
        delegatedId: $("#DelegatedUserGtIdHidden").val()
    });
    CallWebMethod(url, data, function (data) {
		$("#table tbody").html("");  
		Store = [];
	    if(GetQueryString('ViewMode')=="false" || meetingCreator==true){
        	if(parent.GetQueryString("mode")=="Sent"){
		    	$("#tb_Actions").remove();
		    	$(".attendanceForm").remove();
			}else{
	        	$("#tb_Actions").show();
		    	$(".attendanceForm").show();
			}
        }else{
	    	$("#tb_Actions").remove();
	    	$(".attendanceForm").remove();
	    }
        for (var i = 0; i < data.length; i++) {
            Store.push({ 
            	Id: data[i].dkey, 
            	Role: data[i].role, 
            	UserId: data[i].userId, 
            	Name: data[i].userName,
            	NeedConfirmation: data[i].needConfirmation,
            	Confirmed: data[i].confirmed
			});

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

            CreateHiddenTd(tr, data[i].dkey);
            CreateTd(tr, '<a href="javascript:;" onclick="showUserInfo('+data[i].userId+')">'+data[i].userName+'</a>' , data[i].userName);
            CreateTd(tr, data[i].role);
			if(data[i].needConfirmation==1){
				CreateTd(tr, resources_Yes);
			}else{
				CreateTd(tr, resources_No);			
			}
			if(data[i].confirmed==1){
				CreateTd(tr, resources_Yes);
			}else{
				CreateTd(tr, resources_No);			
			}
		    if(GetQueryString('ViewMode')=="false" || meetingCreator==true){
            	if(parent.GetQueryString("mode")=="Sent" || meetingStatus=="Canceled"){
			    	CreateTd(tr,"");
			    	CreateTd(tr,"");
				}else{
					CreateTd(tr, "<span class='edit-attendance button button-blue'><img src='apps/mmsc/images/Resources/EditWhite.svg'></span>" , resources_Edit);
		        	CreateTd(tr, "<span class='delete-attendance button button-red'><img src='apps/mmsc/images/Resources/DeleteName.svg'></span>" , resources_Delete);
				}
		    }else{
		    	CreateTd(tr,"");
		    	CreateTd(tr,"");
		    }
            $("#table tbody").append(tr);        
        }        
    }, function (error) { });

}

function Add() {
	var attendance = $("#AttendanceUsers").select2("data")[0].id;
	var forGrouping = $("#AttendanceUsers").select2("data")[0].forGrouping;
	var role = $("#RoleInput").val();
	var needConfirmation = 0;
	if($('#ConfirmationInput').is(":checked")){
		needConfirmation = 1;
	}
	if(attendance==""){
        Alert(resources_FillMandatoryFields);
    }else{	
		$.ajax({
			type: "POST",
			url: document.getElementById("ActionsUrlHidden").value + 'addAttendance',
			data: {
				attendanceId : selectedAttendance,
				attendance : attendance,
				role : role,
				forGrouping: forGrouping,
				documentId : $("#DocumentIdHidden").val(),
				needConfirmation : needConfirmation
			},
		}).then(function (result) {
			if(result==true){
				$("#table tbody").html("");  
				BuildGrid();
				clear();
			}else{
				Alert(resources_AttendanceAlreadyExist);
				clear();
			}
		});
	}
}
function clear(){
	$("#RoleInput").val("");
	$('#ConfirmationInput').prop("checked",false);
	selectedAttendance = "0";
	$("#AttendanceUsers").val('');
	$("#AttendanceUsers").trigger('change');
}

function showUserInfo(userkey){
	
    $.ajax({
        type : "POST",
        url : "MMSC?C=getattendaceinfobyid&userId="+userkey ,
        processData : true,
        async : false,
    }).then(function(data) {
    	   $(".sweet-alert textarea").css("border-color","#d7d7d7");
    	    swal({
    	        title: resources_EmpInfo,
    	        html:true,
    	        text: "<table><tr><td><span>"+resources_EmpName+"</span></td><td>"+data.NameAr+"</td></tr><tr><td><span>"+resources_EmpMail+"</span></td><td>"+data.Email+"</td></tr><tr><td><span>"+resources_EmpPhone+"</span></td><td>"+data.Phone+"</td></tr><tr><td><span>"+resources_EmpMobile+"</span></td><td>"+data.Mobile+"</td></tr></table>",
    	    }, function (inputValue) {
    	    });
    });
}