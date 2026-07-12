var calendar;
var initialLocaleCode = 'ar-kw';
var events = [];
var selectedEventTransferId = 0;
var selectedEventDocumentId = 0;
var selectedEventType = "";
$(document).ready(function (){
	getCalendarMeeting();
	$(document).contextmenu({
		delegate: "#calendar td",
		preventContextMenuForPopup: true,
		preventSelect: true,
		menu: [
			{title: "${tr.CreateMeetingCorrespondences}", cmd: "createMeetingCorrespondenceWithReceiveDate"},
//			{title: "${tr.CreateAppointmentCorrespondences}", cmd: "createAppointmentCorrespondenceWithReceiveDate"},
//			{title: "${tr.completeAppointment}", cmd: "completeAppointment"},
//			{title: "${tr.deleteAppointment}", cmd: "deleteAppointment"}
		],
		select: function(event, ui) {
			var $target = ui.target;
			switch(ui.cmd){
				case "createMeetingCorrespondenceWithReceiveDate":
					createMeetingCorrespondenceWithReceiveDate($target);
					break;
				case "createAppointmentCorrespondenceWithReceiveDate":
					createAppointmentCorrespondenceWithReceiveDate($target);
					break;
				case "completeAppointment":
					completeAppointment($target);
					break;
				case "deleteAppointment":
					deleteAppointment($target);
					break;
			}
		},
		beforeOpen: function (event, ui) {
			ui.menu.css('z-index', '10000000');
			var target = $(ui.target[0]);
			if(((target.is("div") && target.hasClass("fc-content")) 
				|| (target.is("span") && (target.hasClass("fc-time")||target.hasClass("fc-title")))) && selectedEventType =="Appointment"){
				if(target.closest("fc-content").find(".flags").length>0){
					$("ul.ui-menu li[data-command='completeAppointment']").hide();
				}else{
					$("ul.ui-menu li[data-command='completeAppointment']").show();
				}
				$("ul.ui-menu li[data-command='createMeetingCorrespondenceWithReceiveDate']").hide();
				$("ul.ui-menu li[data-command='createAppointmentCorrespondenceWithReceiveDate']").hide();
				$("ul.ui-menu li[data-command='deleteAppointment']").show();
			}else{
				selectedEventTransferId = 0;
				selectedEventDocumentId = 0;
				selectedEventType = "";
				$("ul.ui-menu li[data-command='createMeetingCorrespondenceWithReceiveDate']").show();
				$("ul.ui-menu li[data-command='createAppointmentCorrespondenceWithReceiveDate']").show();
				$("ul.ui-menu li[data-command='completeAppointment']").hide();
				$("ul.ui-menu li[data-command='deleteAppointment']").hide();
			}
        }
	});
	$("#calendar").on("dblclick","td",function(){
		createMeetingCorrespondenceWithReceiveDate($(this));
	});
});
function createMeetingCorrespondenceWithReceiveDate(target){
	var index = target.index();
	var dayClicked = target.closest(".fc-row.fc-week.fc-widget-content").find(".fc-bg").find("td").eq(index);
	var today = new Date();
	today.setHours(0,0,0,0);
	if(dayClicked.attr("data-date")!=undefined){
		var dateClicked = new Date(dayClicked.attr("data-date"));
		if(dateClicked.getTime()>=today.getTime()){
			window.parent.CreateDocumentWihtoutFileWithReceiveDate('DocumentMainPageFrame',"${tr.CreateMeetingCorrespondences}" ,'Meeting','Created',dayClicked.attr("data-date"));
		}
	}
}
function createAppointmentCorrespondenceWithReceiveDate(target){
	var index = target.index();
	var dayClicked = target.closest(".fc-row.fc-week.fc-widget-content").find(".fc-bg").find("td").eq(index);
	var today = new Date();
	today.setHours(0,0,0,0);
	if(dayClicked.attr("data-date")!=undefined){
		var dateClicked = new Date(dayClicked.attr("data-date"));
		if(dateClicked.getTime()>=today.getTime()){
			window.parent.CreateDocumentWihtoutFileWithReceiveDate('DocumentMainPageFrame',"${tr.CreateAppointmentCorrespondences}" ,'Appointment','Created',dayClicked.attr("data-date"));
		}
	}
}
function convertTo(fulltime){
	var time = fulltime.substring(0, fulltime.length-2).split(":");
	if(parseInt(time[0])<10){
		time[0] = "0"+time[0];
	}
	if(fulltime.substring(fulltime.length-2, fulltime.length)=="PM"){
		if(time[0]=="12"){
			time[0]="00";
		}
		return (parseInt(time[0])+12)+":"+time[1]+":00";
	}else{
		return time[0]+":"+time[1]+":00";
	}		
}
function iniCalendar(events,defaultDate){
	calendar = $('#calendar').fullCalendar({
		header: {
			left: 'prev,next today',
			center: 'title',
			right: 'month,agendaWeek,agendaDay'
		},
        buttonText: {
            prev: resources_Previous,
            next: resources_Next,
			month:resources_Month,
			agendaWeek:resources_Week,
			agendaDay:resources_Day,
			today:resources_Today
        },
		dayNames: [days[7],days[1],days[2],days[3],days[4],days[5],days[6]],
		dayNamesShort: [daysShort[7],daysShort[1],daysShort[2],daysShort[3],daysShort[4],daysShort[5],daysShort[6]],
		isRTL: true,
		height: $(window).height() - 100,
		allDayText: resources_AllDay,
		defaultDate: defaultDate,
		buttonIcons: false,
		nowIndicator: true,
		eventLimit: true,
		events: events,
		eventLimit: 3,
		businessHours: {
			dow: [0, 1, 2, 3, 4 ],
			start: '06:00',
			end: '20:00',
		},
		firstDay : 6,
		timeFormat: 'HH:mm',
		eventClick: function(calEvent, jsEvent, view) {
			var data = calEvent.data;
			data.FolderView = "CSFOLDER_MEETING_AR";
			var mode = "Pending";
			if(data.EVENT_TYPE=="Closed"){
				mode = "Closed";
			}else if(data.EVENT_TYPE=="Rejected"){
				mode = "Inbox";
			}
			OpenSelected(data,mode);
		},
		eventRender: function(eventObj, $el, view) {
			var startDate = "<bdo>"+eventObj.data.RECEIVE_DATE+" "+eventObj.data.BEGIN_TIME+"</bdo>";
			var endDate = "<bdo>"+eventObj.data.RECEIVE_DATE+" "+eventObj.data.END_TIME+"</bdo>";
			if("${se.language1}"=="AR"){
				// startDate = arabicNumber(startDate);
				// endDate = arabicNumber(endDate);
			}
			var content = "<div class='meeting-popover'>"
			content += "<h4><b>"+resources_StartDate+" : </b>"+startDate+"</h4>";
			content += "<h4><b>"+resources_EndDate+" : </b>"+endDate+"</h4>";
			content += "<h4><b>"+resources_meetingLocation+" : </b>"+eventObj.data.PLACE+"</h4>";
			content += "</div>";
	      	$el.popover({
	        	title: eventObj.title,
	        	content: content,
	        	html:true,
	       		trigger: 'hover',
	        	placement: 'top',
	        	container: 'body'
	      	});
			if(eventObj.data.TRANSFER_STATUS=="Completed" && eventObj.data.TYPE=="Appointment"){
				$el.find(".fc-title").prepend("<span class='flags'>&#x2714;</span>");
			}
	    },
		dayRender: function(date, element, view) {
			var startDate = new Date(view.intervalStart);
			startDate.setMonth(startDate.getMonth());
			var startHijriDate = new UQCal(startDate).convert();
			var cal = new UQCal(element[0].dataset.date);
			var HijriDate = cal.convert();
			if(startHijriDate.Gmonth == HijriDate.Gmonth){
				// if(HijriDate.Hday==1){
				// 	element.html(arabicNumber(HijriDate.Gday)+"<br><span class='gray'>"+arabicNumber(HijriDate.Hday)+" "+hijriMonths[HijriDate.Hmonth]+"</span>");
				// }else{
				// 	element.html(arabicNumber(HijriDate.Gday)+"<br><span class='gray'>"+arabicNumber(HijriDate.Hday)+"</span>");
				// }
				if(HijriDate.Hday==1){
					element.html("<div class='aaa'><span class='gregorianDay'>"+arabicNumber(HijriDate.Gday)+"</span><span class='hijriDay'>"+arabicNumber(HijriDate.Hday)+" "+hijriMonths[HijriDate.Hmonth]+"</span></div>");
				}else{
					element.html("<span class='gregorianDay'>"+arabicNumber(HijriDate.Gday)+"</span><span class='hijriDay'>"+arabicNumber(HijriDate.Hday)+"</span>");
				}
			}

		},
		viewRender: function(view) {
			var currentDate = view.calendar.currentDate._d;
			var startDate = new Date(view.intervalStart);
			var endDate = new Date(view.intervalEnd);
			endDate.setDate(endDate.getDate() - 1);
			var currentHijirDate = new UQCal(currentDate).convert();
			var startHijirDate = new UQCal(startDate).convert();
			var endHijirDate = new UQCal(endDate).convert();
			var hijriDate = "";
			if(startHijirDate.Hmonth == endHijirDate.Hmonth){
				hijriDate = hijriMonths[startHijirDate.Hmonth]+" "+arabicNumber(startHijirDate.Hyear);
			}else{
				hijriDate = hijriMonths[startHijirDate.Hmonth]+" "+arabicNumber(startHijirDate.Hyear)+" - "+hijriMonths[endHijirDate.Hmonth]+" "+arabicNumber(endHijirDate.Hyear);
			}
			hijriDate = "<span class='gray'>"+hijriDate+"<span>";
			var gregorianDate = gregorianMonths[currentHijirDate.Gmonth]+" "+arabicNumber(currentHijirDate.Gyear);
			$(".fc-header-toolbar .fc-center").html(gregorianDate+"<br>"+hijriDate);
		},
		eventRightclick: function(calEvent, jsEvent, view) {
			var data = calEvent.miscProps.data;
			selectedEventTransferId = data.TRANSFER_ID;
			selectedEventDocumentId = data.FOLDER_ID;
			selectedEventType = data.TYPE;
		}
	});
}
function getCalendarMeeting(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserId"
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			if(result[i].EVENT_TYPE=='Closed'){
				event.color='#ffd22e';
			}else if(result[i].EVENT_TYPE=='Rejected'){
				event.color='#b63737';
				event.textColor  = '#fff';
			}else if(result[i].EVENT_TYPE=='FinalReport'){
				if(result[i].FOR_APPROVAL=="1"){
					event.color='#ff5200';
				}else{
					event.color='#37a5b6';
				}
				event.textColor  = '#fff';
			}else if(result[i].EVENT_TYPE=='Appointment'){
				event.color='#5c666b';
				event.textColor  = '#fff';
			}else{
				event.color='#45b637';
				event.textColor  = '#fff';
			}
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function getClosedMeeting(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserIdAndStatus",
        data : {
        	'status' : 'closed'
        }
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			event.color='#ffd22e';
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function getAcceptedMeeting(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserIdAndStatus",
        data : {
        	'status' : 'accepted'
        }
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			event.color='#45b637';
			event.textColor  = '#fff';
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function getRejectedMeeting(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserIdAndStatus",
        data : {
        	'status' : 'rejected'
        }
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			event.color='#b63737';
			event.textColor  = '#fff';
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function getFinalReportMeeting(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserIdAndStatus",
        data : {
        	'status' : 'final report'
        }
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			event.color='#37a5b6';
			event.textColor  = '#fff';
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function getFinalReportForApprovalMeeting(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserIdAndStatus",
        data : {
        	'status' : 'final report for approval'
        }
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			event.color='#ff5200';
			event.textColor  = '#fff';
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function getAllAppointment(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value+"getMeetingForCalendarByUserIdAndStatus",
        data : {
        	'status' : 'all appointment'
        }
    }).then(function (result){
    	events = [];
		for(var i=0;i<result.length;i++){
			var date = result[i].RECEIVE_DATE.split("/")[2]+"-"+result[i].RECEIVE_DATE.split("/")[1]+"-"+result[i].RECEIVE_DATE.split("/")[0]+"T";
			var startDate = date+convertTo(result[i].BEGIN_TIME);
			var endDate = date+convertTo(result[i].END_TIME);
			var event = new Object();
			event.id = result[i].ID;
			event.title = result[i].LABEL;
			event.start = startDate;
			event.end = endDate;
			event.data = result[i];
			event.color='#5c666b';
			event.textColor  = '#fff';
			events.push(event);
		}
		if(calendar){
			calendar.fullCalendar('destroy');
		}
		iniCalendar(events,Date.now());
    });
}
function completeAppointment(target){
    var data = new Object();
    data.TransferId = selectedEventTransferId;
    $.ajax({
        type : "POST",
        url : document.getElementById("ActionsUrlHidden").value + "completeAppointment" ,
        data : data,
        processData : true,
        async : false,
        error : function(xhr) {}
    }).then(function(data) {
		Alert(resources_CompletedSuccessfully);
		getCalendarMeeting();
    });
}
function deleteAppointment(target){
    var data = new Object();
    data.DocumentId = selectedEventDocumentId;
    $.ajax({
        type : "POST",
        url : document.getElementById("ActionsUrlHidden").value + "deleteAppointment" ,
        data : data,
        processData : true,
        async : false,
        error : function(xhr) {}
    }).then(function(data) {
		Alert(resources_DeletedSuccessfully);
		getCalendarMeeting();
    });
}