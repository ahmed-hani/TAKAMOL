function changeStyle(id, classname) {
 
  document.getElementById(id).className = classname;
		
}

function underline(id)
{
   var style = document.getElementById(id).style;
   
   style.textDecoration = "underline";
   document.getElementById(id).className="alphclick";
}

function underlineOff(id)
{
   var style = document.getElementById(id).style;
  
   style.textDecoration = "none";
   document.getElementById(id).className="";
}
function changeBackGroundColor(obj,colorOver){
	if(!obj.style){
		obj=document.getElementById(obj);
	}
	obj.style.backgroundColor=colorOver;	

}

function showHideDiv(img,id){
if(!img.src){
img=document.getElementById(img);
}
	var plus="${espath}/apps/everlinked/images/plus.gif";
	var minus="${espath}/apps/everlinked/images/minus.gif";
	var obj=document.getElementById(id);
	if(obj){
	
		if(obj.style.display=="none"){
		
			img.src=minus;
			obj.style.display="";
		}else{
		
			img.src=plus;
			obj.style.display="none";
		}
	}
}

function ${id}golist(spaceID){
	var form=document.forms.${id}list;
	form.spaceID.value=spaceID;
	form.submit();
}

function ${id}changeViewMode(mode){
	var form=document.forms.${id}list;
	form.viewMode.value=mode;
	form.submit();
}

function ${id}refreshView(){
	var form=document.forms.${id}list;
	form.submit();
}

function ${id}goToDay(isoDate){
	
var form=document.forms.${id}list;
	form.isoDate.value=isoDate;
	${id}changeViewMode("day")
}

function ${id}shift(shift){
	var form=document.forms.${id}list;
		form.shift.value=shift;
		${id}refreshView();
	}

function ${id}goToWeek(year,week){
	var form=document.forms.${id}list;
	isoDate=year+"0101";
	form.isoDate.value=isoDate;
	form.shift.value=(parseInt(week)-1)*7;
	
	${id}changeViewMode("week")
	}

function ${id}goToSummary(isoDate){
var form=document.forms.${id}list;
	form.isoDate.value=isoDate;
	${id}changeViewMode("summary")
}

function ${id}gotoMonthDate(){
	var m=document.getElementById("${id}monthNumber").value;
	var y=document.getElementById("${id}yearNumber").value;
	var form=document.forms.${id}list;
	isoDate=y+m+"01";
	form.isoDate.value=isoDate;
	${id}refreshView();
}

function ${id}gotoMonth(y,m){
	
	if(m<=9){
		m="0"+m;
	}
	var form=document.forms.${id}list;
	isoDate=y+m+"01";
	form.isoDate.value=isoDate;
	${id}changeViewMode("month")
}

function ${id}gotoYearDate(){

	var y=document.getElementById("${id}yearNumber").value;
	${id}gotoYear(y)
}
function ${id}gotoYear(year){
	var form=document.forms.${id}list;
	isoDate=year+"0101";
	form.isoDate.value=isoDate;
	${id}changeViewMode("year")
}

function ${id}deleteEvent(id){
	if(confirm("${tr.AreYouSureYouWantToDeleteThisEvent}")){
		var form=document.forms.${id}list;
		form.preAction.value="delete";
		form.eventID.value=id;
		${id}refreshView();
	}
	
}
function ${id}addEvent(date,time){	
		var form=document.forms.${id}list;
		if(time){
			date=date+" "+time;
		}
		form.isoTime.value=date
		${id}changeViewMode("add");
	
}
function ${id}modifyEvent(id){	
	var form=document.forms.${id}list;
	form.eventID.value=id;
	${id}changeViewMode("add");

}

function ${id}goSysdate(){
	var form=document.forms.${id}list;
	form.isoDate.value=${id}sysdate;
	${id}refreshView();

}

//add template functions 
function checkSize(obj,size){
	if(obj.value.length>=size){
	obj.value=obj.value.substr(0,size)
	return false;
	}
	return true
	}

function showHideObj(obj,show){
	obj=document.getElementById(obj)
	if(show){
		obj.style.display="";
	}else{
		obj.style.display="none";
	}

}
function verifyNumeric(event) {
	  var ret = false;
	  if (event == undefined) {
	    event = window.event;
	  }
	  
	  if (event.keyCode == 8||(event.keyCode>47&&event.keyCode<58)) {
	    ret = true;
	  }
	  
	  return ret;
	}

function ${id}cancelAdd(){
	var form=document.forms.${id}list;
	form.submit();
}
function ${id}save(){
	var eventname,eventdesc,eventdate,eventtime,eventid,nbdays,notifdelay,delaytype,xmltask;
try{
	var eventName=document.getElementById('id_EVENT_NAME');
	
		if(eventName.value==""){		
			throw tr_FieldCanNotBeEmpty+"("+tr_Event_Name+")";
		}
	
		eventname=eventName.value;
		
		checkSize(document.getElementById('id_DESCRIPTION'),250)
		eventdesc=document.getElementById('id_DESCRIPTION').value;
		var rd1=document.getElementById('id_rd1');
	
		if(rd1.checked){
			eventdate=document.getElementById("${id}_dd").value+"/"+document.getElementById("${id}_MM").value+"/"+document.getElementById("${id}_yyyy").value;
			eventtime=document.getElementById("${id}_hh").value+":"+document.getElementById("${id}_min").value+" "+document.getElementById("${id}_a").value;
			var eventDate = new Date(eventdate+' '+eventtime);
				
		}else{
			eventid=document.getElementById('combo_event').value;	
			nbdays=document.getElementById('id_DAYS_AFTER').value;
		}
		
	   
		notifdelay=document.getElementById('id_NOTIFICATION_DELAY').value;
		delaytype=document.getElementById('combo_timeType').value;
		var tasklist=document.getElementById('tasklist_div').getElementsByTagName("input");
		xmltask="<tasks>";
		for(i=0;i<tasklist.length;i++){
			if(tasklist[i].checked){
				xmltask+="<task>"+tasklist[i].value+"</task>";
			}
		}
		xmltask+="</tasks>";
		var form=document.forms.${id}list;
		form.preAction.value="save";
		form.EVENTNAME.value=eventname ;
		form.EVENTDESC.value=eventdesc   ;
		form.EVENTDATE.value=eventdate   ;
		form.EVENTTIME.value=eventtime   ;
		form.RELATEDEVENTID.value=eventid ;
		form.DAYSAFTER.value= nbdays  ;
		form.NOTIFYDELAY.value= notifdelay   ;
		form.DELAYTYPE.value= delaytype       ;
		form.XMLTASKS.value= xmltask          ;
		
		form.submit();
	}catch(e){alert(e)}		
}
