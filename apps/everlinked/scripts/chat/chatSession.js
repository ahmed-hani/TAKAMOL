function setColor(cp, color){
	var url="ELUtilities?Service=Chat&action=setColor&Color="+color;
	var res=fSendXmlHttp(url);
	var xmlDoc = XmlDocument.create();
		xmlDoc.loadXML(res);
	    var	el = xmlDoc.getElementsByTagName('done')[0];
		res=el.firstChild.nodeValue
		if(!res || res!="true"){
			alert("can't set Color")
		}else{
			$('div_write').style.color=color;
		}
}

function showPopup(hiddendiv,title,renderto){
	var offset = {x:0,y:0};
	renderto=$(renderto)
	while (renderto){
	    offset.x += renderto.offsetLeft;    
	    offset.y += renderto.offsetTop;    
	    renderto = renderto.offsetParent;
	    }
	var strhtm=$(hiddendiv).innerHTML;
	if(cipWin){cipWin.hide()}
	cipWin = new Ext.Window({
		            title: title,
		            closable:true,
		            collapsible :false,
		            resizable:true,
		            maximizable  :false,	           
		            width:140,
		             bodyCfg: { cls: 'x-panel-body'},
		            pageX:offset.x  ,
		            pageY:offset.y-175 ,
		            autoHeight:true,
		            border:false,
		            plain:true, 
		            html:strhtm
				
		        });
	cipWin.show();
	     
}

function fSendXmlHttp(url,bAsync,sData) {
	 var rtVal = "";
	 if (bAsync == null) 
	 bAsync = false;
	 var xmlHttp = XmlHttp.create();
	 xmlHttp.open("POST", url, bAsync);
	 var LikeNetScape = /Netscape/i;
	 if (LikeNetScape.exec (navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
	   {
	        xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
	        xmlHttp.setRequestHeader('charset','UTF-8');
	        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
	        xmlHttp.send(sData);
	   }  
	   else
	   {
	        xmlHttp.setRequestHeader('charset', 'UTF-8');
	        xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
	        xmlHttp.send();
	     }                              
	    if (!bAsync) 
	     rtVal = xmlHttp.responseText;
	   return rtVal;
 }


function addRowMessage(message,id){
	addRow(createRow(message,id));
}

function createRow(message,id){
	var row;
	if(navigator.appName.indexOf("Microsoft")!=-1){
		row=document.createElement("<tr id="+id+">");
	}else{
	    row=document.createElement("tr");
     	row.setAttribute('id',id);
	}
	var col=document.createElement("<td>");
	col.innerHTML=message;
	row.appendChild(col);
	return row;

}

function getTableBody(id){
	var table=document.getElementById(id);
	if(table){
		var body=table.getElementsByTagName("tbody")[0];
		if(body){
			return body;
		}
	}
}

function addRow(row){
	getTableBody("Messages").appendChild(row);
}

function addMessage(){
	var messageValue=ESencode(getMessage());	
	if(messageValue && !messageValue==""){
		var res=saveMessage(messageValue);

		clearMessage();
		if(res){
			updateMessages();
		}
	}

}
function inviteUser(n){
	var url="ELUtilities?Service=Chat&action=inviteUser&Id="+sessionid+"&userCode="+n.text;
	var res=fSendXmlHttp(url);
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(res);
    var	el = xmlDoc.getElementsByTagName('done')[0];
	res=el.firstChild.nodeValue
	if(res && res=="true"){
		saveMessage("<img src='apps/everlinked/images/add.gif'/><font color='green'>"+tr_inviting+" "+n.text+"</font>")
		n.remove();
	}

}
function updateMessages(){
	var lastid=getLastId();	
	var url="ELUtilities?Service=Chat&action=getSessionMessages&Id="+sessionid+"&AddUsers=yes&MessageId="+lastid;
	var res=fSendXmlHttp(url);	
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(res);
	if(updateTable(xmlDoc)){
		scrollDown();
	}
	
}


function removeAllRows(id){
	var tbody=getTableBody(id);
	if(tbody){	
		for(var i=tbody.rows.length;i>0;i--){
			tbody.deleteRow(i-1);
		}
	}
}


function getLastRow(){
	var tbody=getTableBody("Messages");
	if(tbody){	
		var i=tbody.rows.length;
		if(i>0){
			var row=tbody.rows[i-1];
			return row;
		}
	}
}

function getLastId(){
	var row=getLastRow();
	if(row){
		var id=row.getAttribute('id');
		id=id.substring(5,id.length)
		return id;
	}
}


function updateTable(xmlDoc){

	var messages=xmlDoc.getElementsByTagName('message');
	var date=xmlDoc.getElementsByTagName('Messages')[0].getAttribute("today");	
	for(var i=0;i<messages.length;i++){		
		if(date==messages[i].getAttribute("creDate")){
		var colorLine;
		colorLine=messages[i].getAttribute("color");
		var head="<b>"+ messages[i].getAttribute("user") +'</b> '+messages[i].getAttribute("creDate")+' '+messages[i].getAttribute("creTime")+' '+tr_says+ ':'
		head="<font size='2' face='Verdana, Arial, Helvetica, sans-serif' >"+head+"</font>"
		var id=messages[i].getAttribute("id");
		var txtmsg="";
		if(messages[i].firstChild){
			 txtmsg=messages[i].firstChild.nodeValue
		}		
		var msg=head+"<br>&nbsp;&nbsp;&nbsp;<font size='2' face='Verdana, Arial, Helvetica, sans-serif' color='"+colorLine+"'>"+ txtmsg+"</font>"
		addRowMessage(msg,"head_"+id);		
		}
	}
	updateUsers(xmlDoc.getElementsByTagName('user'));
	return messages.length>0;
}




function saveMessage(message){
	var response=false;
	var url="ELUtilities?Service=Chat&action=addMessage&Id="+sessionid+"&Message="+message;
	var res=fSendXmlHttp(url);
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(res);
    var	el = xmlDoc.getElementsByTagName('done')[0];
	res=el.firstChild.nodeValue
	if(res && res=="true"){
		response=true;
	}
	return response;
}

function doAdd(ev) {
    ev = ev || window.event;             // gets the event in ie or ns 
    kCode = ev.keyCode || ev.which;   // gets the keycode in ie or ns 
  
    /* in ie, when pressing the ctrl + shift + key, it gives the key code for the capitalized key (probably because shift is pressed)  
       in ns pressing ctrl, shift and another key doesn't change the keycode 
       thus, the || and two different numbers */ 

    if (ev.ctrlKey && kCode == 13||ev.ctrlKey&& kCode == 10) {    // ctrl+Enter 
	     if(window.event){
	     	ev.keyCode=13;
	     }else{
	     	$('div_write').value= $('div_write').value+"\n";
	     }
 		
       return true;
    } 
    if (kCode == 13) { // enter
       addMessage();                                
        return false; 
    } 


}

function removeTheTab(){
	parent.removeChatWin(sessionid);
}

function highlightIfnotFocused(){
parent.highlightChatWin(sessionid);
}
function disconnect(){
	var url="ELUtilities?Service=Chat&action=ChangeUserStatus&Id="+sessionid+"&status=Disconnected";
	var res=fSendXmlHttp(url);
}

function scrollDown(){
	var panel =viewport.layout.center.panel.getEl().dom.getElementsByTagName("div")[0].getElementsByTagName("div")[0];
	panel.scrollTop = panel.scrollHeight;
}



function closeChat(){
	disconnect();
	removeTheTab();
}

function getMessage(){
	var val=$('div_write').value;
	val=replaceAll(val,"<","&lt;");
	val=replaceAll(val,">","&gt;");
	val=replaceAll(val,"\n","<br/>");
	return val;
}
function replaceAll(Source,stringToFind,stringToReplace){
	var temp = Source;
	var index = temp.indexOf(stringToFind);
	while(index != -1){
	    temp = temp.replace(stringToFind,stringToReplace);
	    index = temp.indexOf(stringToFind);
	}
	return temp;
}


function setWink(wink){
	$('div_write').value=$('div_write').value+" "+wink+" ";
	cipWin.hide();
	$('div_write').focus()
	 if ($('div_write').createTextRange) {
	    var v = $('div_write').value;
	    var r = $('div_write').createTextRange();
	    r.moveStart('character', v.length);
	    r.select();	   
	  }
}
function clearMessage(){
	$('div_write').value="";
}

function delChilds(n){
	while(n.firstChild){
		n.firstChild.remove();
	}	
}

function updateUsers(users){
	onexp=onlineNode.isExpanded();
	offexp=offlineNode.isExpanded();
	spexp=spaceUsersNode.isExpanded();
    delChilds(onlineNode);
	delChilds(offlineNode);
	delChilds(spaceUsersNode);
		for(var i=0;i<users.length;i++){
			var user=users[i].firstChild.nodeValue;
			var status=users[i].getAttribute("status");
			var cls="user_"+status;
			nodeuser = new Tree.TreeNode({
				        text: user, 
				        draggable: false, 
				       	iconCls:cls,
						id: user
				    });
				    if(status=="Connected"){
				    	onlineNode.appendChild(nodeuser)
				    }else if(status=="Disconnected"){
				    	offlineNode.appendChild(nodeuser)
				    }else{
				    	nodeuser.on("dblclick",inviteUser)
				    	spaceUsersNode.appendChild(nodeuser)
				    }			
		}
		if(onexp){
			onlineNode.expand(1,false);
		}
		if(offexp){
			offlineNode.expand(1,false);
		}
		if(spexp){
			spaceUsersNode.expand(1,false);
		}		
}