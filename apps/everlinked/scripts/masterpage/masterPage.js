var viewport;
var tab_no=2;

if ((typeof Range !== 'undefined') && !Range.prototype.createContextualFragment) {
    Range.prototype.createContextualFragment = function(html) {
        var frag = document.createDocumentFragment(); 
        var div = document.createElement('div');
        frag.appendChild(div);
        div.outerHTML = html;
        return frag;
    };
}
var chatwin=new Array();
Ext.onReady(function(){
		Ext.QuickTips.init();
		Ext.BLANK_IMAGE_URL = "apps/everlinked/css/images/default/s.gif";
        Ext.state.Manager.setProvider(new Ext.state.CookieProvider());        
        viewport = new Ext.Viewport({
            layout:'border',
            items:[      			  	
                	new Ext.TabPanel({
                		id:'tabpanel',
                    	region:'center',
                    	deferredRender:false,
                    	activeTab:1,					
						tabPosition:'bottom',	
						plugins: new Ext.ux.TabCloseMenu(),				
                   		items:[{
                   			id:'id_0',                   		    
							title: '${tr.Notifications}',							
							html:"<iframe id='Not_summary' name='frm_Not_summary' src='ELUtilities?Service=gen&action=getInfos&Template=apps/everlinked/templates/dash/summary.htm' scrolling=auto  width='100%' height='100%'  frameborder=0 />"
						},{
							id:'id_1',
							title: '${tr.MySpaces}',
							
							html: "<iframe src='ELUtilities?Service=Space&action=listuserSpaces&Template=apps/everlinked/templates/spaces/listSpace.htm' scrolling=auto width='100%' height='100%'  frameborder=0 />"
						},{
							id:'id_2',
							title: '${tr.Search}',
							
							html: "<iframe id='search' name='frm_search' src='ShowPage?Template=apps/everlinked/templates/searchAll.htm&SEARCHTYPE="+SEARCHTYPE+"&folder="+folder+"&MAXTAB="+MAXTAB+"' scrolling=auto width='100%' height='100%'  frameborder=0 />"
						}
					]
				})
             ]
        });
    
 var notPanel=viewport.layout.center.panel.findById("id_0");
 notPanel.on("activate",reloadNotifications)
 
 var searchPanel=viewport.layout.center.panel.findById("id_2");
 searchPanel.on("activate",reloadSearch)
   
    });
  function reloadNotifications(){
  window.frames["frm_Not_summary"].location.reload()
  }
  
  function reloadSearch(){
  window.frames["frm_search"].location.reload()
  }
function viewRecord(DBName,TableName,Code) {
	the_win=window.open("GetRecords?DBName="+DBName+"&TableName="+TableName+"&Code="+Code+"&Template=apps/everlinked/templates/gRecord.htm&Mode=VIEW",'newEmail','height=600px,width=800px, resizable=1,screenX=100,screenY=100')
		
	the_win.moveTo(100,100);
	the_win.focus();

}
function setHeaderMsg(msgText,type){
	var msg=" ${tr.CollaborationSpace}: ${tr.Warning}--> ";
	msg="<img src='apps/everlinked/images/i_warn.gif'/>" +msg ;
	msg+="<font color='red'>"+msgText+"</font> <a href='javascript:window.open(\"start\",\"_self\")'>${tr.Reload}</a>";
	
	viewport.layout.north.panel.setTitle(msg)
}

  function changeStyle(id){
	if(window.frames["frm_Not_summary"].changeStyle){
		window.frames["frm_Not_summary"].changeStyle(id);
	}
	}
  
 function ELopen(module,spaceid,spacename,objid,action,objectName){
 	switch (module){
		case "Space":openSpace(spaceid,spacename);break;
		case "Blog":openSpace(spaceid,spacename,"openBlog("+objid+")");break;
		case "Chat":openChatSpace(spaceid,spacename,objid,action,objectName);break;
		//case "Database":openSpace(spaceid,spacename,"openBlog("+objid+")");break;
		//case "Documents":openSpace(spaceid,spacename,"openBlog("+objid+")");break;
		case "Events":openSpace(spaceid,spacename,"openEvent("+objid+")");break;
		case "Tasks":openSpace(spaceid,spacename,"openTask("+objid+")");break;
		case "Wiki":openSpace(spaceid,spacename,"openWiki("+objid+")");break;
		default:alert("no Action For The Module "+module);break;
	}
}

function openChatSpace(spaceid,spacename,objid,action,objectName){
objectName=unescape(objectName);
	switch (action){
	
		case'addRoom':openSpace(spaceid,spacename,"openSession("+objid+")");break;
		case'inviteToRoom':openSpace(spaceid,spacename,"openSession("+objid+")");break;
		case'addSession':openChatSession(objid,objectName);break;
		case'inviteToSession':openChatSession(objid,objectName);break;
	}
}

function viewRecord(DBName,TableName,Code) {
	the_win=window.open("GetRecords?DBName="+DBName+"&TableName="+TableName+"&Code="+Code+"&Template=apps/dash/templates/gRecord.htm&Mode=VIEW",'newEmail','height=600px,width=800px, resizable=1,screenX=100,screenY=100')
		
	the_win.moveTo(100,100);
	the_win.focus();

}
function openSpace(id,name,onLoadScript){

	openNewTab("${tr.Space}["+ESformat(ESdecode(name),10)+"]","ELUtilities?Service=Space&action=homePage&SpaceId="+id+"&Template=apps/everlinked/templates/spaces/space_main.htm&onLoadScript="+onLoadScript)
}

function showOptions(){
	openNewWindow("${tr.Configurations}","ELUtilities?Service=gen&action=showConfigurations&Template=apps/everlinked/templates/administration/configuration.htm",false,"createTB",500,300,false)
}


function openChatSession(id,name){
	var chatID=getChatId(id);
	if(chatID==null){
	var actid=getActiveTabId();
	tabnbr=openTab('${tr.Chat['+name+']}',"ELUtilities?Service=Chat&action=getSession&id="+id+"&Template=apps/everlinked/templates/chat/ChatWindow.htm#sendMessageButton",false);
	var obj=tabnbr;
	addToChatWin(obj,id);
	}else{
	activateChatTab(id)
	}
}

function addToChatWin(obj,id){
	var pos=getChatId(id);
	if(!pos){
	var achat=new chat();
	achat.setId(id);
	achat.setPanelId(obj)
	chatwin.push(achat);
	}
}

function getChatId(id){
var pos=null;
for(var i=0;i<chatwin.length;i++){


	if(chatwin[i].getId()==id){
		pos= i;
		break;
	}
}
return pos;
}

function removeChatWin(id){
	var pos=getChatId(id);
	var achat=chatwin[pos];
	chatwin.splice(pos,1);
	
	
	 var tabpanel=viewport.layout.center.panel.findById("id_"+achat.getPanelId());
	viewport.layout.center.panel.remove(tabpanel);
}



function activateChatTab(id){

var i=getChatId(id);
var tabid=chatwin[i].getPanelId()
showPanel(tabid);
if(chatwin.length==1){
chatwin=new Array();
}else{
	var ar=chatwin.splice(i,1);
	chatwin=ar;
}
}

