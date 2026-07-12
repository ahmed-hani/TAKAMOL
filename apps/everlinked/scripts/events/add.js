
function init(){

 if(right==1||right==2)	{
	 var tb = new Ext.Toolbar({
	 	renderTo: 'toolbar',
	 	height: 25,
 		items:[
	       new Ext.Toolbar.Button({
	           id:'id_save',
			   text: tr_save,
			   handler:save,
			   iconCls :'icon_save'
		   }),
		   new Ext.Toolbar.Button({
				text: tr_reset, 
				iconCls :'icon_refresh',
				handler:function(){document.location.reload()}
		   })
		]
	 });
 }else{
 	 var tb = new Ext.Toolbar({
	 	renderTo: 'toolbar',
	 	height: 25,
 		items:[
	       new Ext.Toolbar.Button({
	           iconCls :'icon_save',
	           text:tr_YouAreNotAllowedToChangeThisEvent,
	           disabled:true
		   }),
		   new Ext.Toolbar.Button({
				text: tr_reset, 
				iconCls :'icon_refresh',
				handler:function(){document.location.reload()}
		   })
		]
	 });
 }
}
function save(){
var eventname,eventdesc,eventdate,eventtime,eventid,nbdays,notifdelay,delaytype,xmltask;

try{
var eventName=$('id_EVENT_NAME');
	if(eventName.value==""||eventName.value.trim()==""){		
		throw tr_FieldCanNotBeEmpty+"("+tr_Event_Name+")";
	}
	eventname=eventName.value.trim();
	checkSize($('id_DESCRIPTION'),250)
	eventdesc=$('id_DESCRIPTION').value;
	var rd1=$('id_rd1');
	
	if(rd1.checked){

		if(!Datefield.isValid(false)){		
			throw tr_InvalidDate+"(EventDate)";
		}
		eventdate=Datefield.value;
		var temp=eventdate.split("/");
	
		if(!timeField.isValid(false)){		
			throw tr_InvalidTime+"(EventTime)";
		}
		eventtime=timeField.value;
		 var eventDate = new Date(temp[1]+"/"+temp[0]+"/"+temp[2]+' '+eventtime);
		
		 var sysdate= new Date(stime);
	
		 if(eventDate.getTime()<sysdate.getTime() ){
		  throw tr_TheDateShouldBeGreaterThenSysDate+"("+formatDate(sysdate,"dd/MM/yyyy hh:mm t")+")!";
		 }



	}else{
		if(!cmb_events.isValid(false)){		
			throw tr_FieldCanNotBeEmpty+"("+tr_RelatedEvent+")";
		}
		eventid=cmb_events.value;	
		nbdays=daysField.getValue();
		
		var rawval=cmb_events.getRawValue();
		rawval=rawval.substr(rawval.indexOf('-->')+3)
	    var temp=rawval.split(" ");
	    var temp2=temp[0].split("/");
		 var eventDate = new Date(temp2[1]+"/"+temp2[0]+"/"+temp2[2]+' '+temp[1]);
		 if(nbdays){		 
			eventDate= eventDate.add(Date.DAY, nbdays);	
		}		
		 var sysdate= new Date(stime);
		  
		  if(eventDate.getTime()<sysdate.getTime() ){
		  throw tr_TheDateShouldBeGreaterThenSysDate+"("+formatDate(sysdate,"dd/MM/yyyy hh:mm t")+")!";
		 }
	}
	
   
	notifdelay=$('id_NOTIFICATION_DELAY').value;
	delaytype=$('combo_timeType').value;
	var tasklist=$('tasklist_div').getElementsByTagName("input");
	xmltask="<tasks>";
	for(i=0;i<tasklist.length;i++){
		if(tasklist[i].checked){
			xmltask+="<task>"+tasklist[i].value+"</task>";
		}
	}
	xmltask+="</tasks>";
	 document.forms.work.EVENTNAME.value=eventname ;
	document.forms.work.EVENTDESC.value=eventdesc   ;
	document.forms.work.EVENTDATE.value=eventdate   ;
	document.forms.work.EVENTTIME.value=eventtime   ;
	document.forms.work.RELATEDEVENTID.value=eventid ;
	document.forms.work.DAYSAFTER.value= nbdays  ;
	document.forms.work.NOTIFYDELAY.value= notifdelay   ;
	document.forms.work.DELAYTYPE.value= delaytype       ;
	document.forms.work.XMLTASKS.value= xmltask          ;
	showLoading(tr_PleaseWaitWhileSaving);
	document.forms.work.submit();
}catch(e){
 Ext.MessageBox.show({
           title: tr_Error,
           msg: e,
           buttons: Ext.MessageBox.OK,
           animEl: 'id_save',           
           icon: Ext.MessageBox.ERROR
       });
   
  
}
	
}

function formatDate(date,format){    
   
if (!format)      
	format="MM/dd/yyyy";                    
	var month = date.getMonth() + 1;    
	var year = date.getFullYear();         
	format = format.replace("MM",month.toString());
 if (format.indexOf("yyyy") > -1)        
 	format = format.replace("yyyy",year.toString());    
 else if (format.indexOf("yy") > -1)        
 	format = format.replace("yy",year.toString().substr(2,2));     
 format = format.replace("dd",date.getDate().toString());     
 var hours = date.getHours();           
 if (format.indexOf("t") > -1)    {       
 	if (hours > 11)        
 		format = format.replace("t","pm")
  		else
  	format = format.replace("t","am")    
  }    
if (format.indexOf("HH") > -1) format = format.replace("HH",hours.toString());    
if (format.indexOf("hh") > -1) {        
		if (hours > 12) hours -= 12;        
		if (hours == 0) hours = 12;        
		format = format.replace("hh",hours.toString());           
	 }    
	 if (format.indexOf("mm") > -1) format = format.replace("mm",date.getMinutes().toString());    
	 if (format.indexOf("ss") > -1) format = format.replace("ss",date.getSeconds().toString());    
	 return format;
	}