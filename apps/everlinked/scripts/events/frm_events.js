

 var calPanel;
 var eventsPanel;

Ext.onReady(function(){
var tb = new Ext.Toolbar("toolbar");
	if(right!=3){
		  tb.addButton({id:'id_add',text: "${tr.Add}", iconCls :'icon_add',handler:addEvent});
	}	
  
    tb.addButton({text: "${tr.Reset}", iconCls :'icon_refresh',handler:function(){document.location.reload()}});
   
    
    tb.addSeparator() ;    
	butcal=new Ext.Button({
                text: '${tr.CalendarView}',
                iconCls :'icon_events',
                menu: {       
                    items: [
                       
                        '<b class="menu-title">${tr.ChooseAView}</b>',
                        {   
                        	id:'d',
                        	text: '${tr.Day}',
                            checked: true,
                            group: 'view',
                            checkHandler: showCal
                        }, 
                        {   
                        	id:'w',
                        	text: '${tr.Week}',
                            checked:false,
                            group: 'view',
                            checkHandler: showCal
                        },
                        {   
                        	id:'m',
                        	text: '${tr.Month}',
                            checked: false,
                            group: 'view',
                            checkHandler: showCal
                        } 
                    ]
                }
                });
 	
	 tb.add(butcal)	

     eventsPanel = new Ext.Panel({
        title: '${tr.Events}',
        collapsible:true,
        titleCollapse:true,
        renderTo: 'containerEvents',
        height:200,
        html: "<iframe  src='ELUtilities?Service=Events&action=listEvents&SpaceId="+SPACE_ID+"&caldate="+CALDATE+"&Template=apps/everlinked/templates/events/view.htm' scrolling='auto' width='100%' height='100%' id='frm_events' frameborder=0 name='frm_events'/>"
    });
     calPanel = new Ext.Panel({
        title: '${tr.Calendar}',
        collapsible:true,
        titleCollapse:false,
        renderTo: 'containerEvents',
        height:370,
        html: "<iframe src='ShowPage?Template=apps/everlinked/templates/loading.htm' scrolling='auto'  width='100%' height='100%' id='frm_cal' frameborder=0 name='frm_cal'/>"
    });

	 
});

function updateEvent(eventId){
	openNewWindow('${tr.UpdateEvent}',"ELUtilities?Service=Events&action=update&EventId="+eventId+"&Template=apps/everlinked/templates/events/add.htm");
}

function openCal(shift,caldate,eventid){
	if(!eventid){
		eventid="";
	}
	if(!caldate){
		caldate="";
	}

	checkAddSecurityToken();
	$('frm_cal').src=window.__ESSecurity.addSecurityToken("ELUtilities?Service=Events&action=getCal&calType="+calType+"&shift="+shift+"&requestedDate="+caldate+"&selectEvent="+eventid+"&SpaceId="+SPACE_ID+"&Template=apps/everlinked/templates/calendar/cal-"+calType+".htm");
}
function checkAddSecurityToken() {
    if (!window.__ESSecurity){
        window.__ESSecurity = {};
    }
    if (!window.__ESSecurity.addSecurityToken) {
        window.__ESSecurity.addSecurityToken = donothing;
     }
}

function donothing(url) {
    return url;
}
function addEventAtTime(csdate,cstime){

if(!cstime||cstime==""||cstime=="undefined"){
	cstime="8:00 AM";
}
openNewWindow('${tr.AddEvent}',"ELUtilities?Service=Events&action=add&SpaceId="+SPACE_ID+"&Template=apps/everlinked/templates/events/add.htm&defaultDate="+csdate+"&defaultTime="+cstime,false,'icon_add');
}
function addEvent(){


openNewWindow('${tr.AddEvent}',"ELUtilities?Service=Events&action=add&SpaceId="+SPACE_ID+"&Template=apps/everlinked/templates/events/add.htm&isoDate="+CALDATE,false,'icon_add');
}
function showCal(btn){
if(btn){
calType=btn.id;
}

//get the selected Event

openCal(0,CALDATE);

}
function reload(){
if(win){
win.close()
}

$('frm_events').src="ELUtilities?Service=Events&action=listEvents&SpaceId="+SPACE_ID+"&Template=apps/everlinked/templates/events/view.htm&caldate="+CALDATE;


}