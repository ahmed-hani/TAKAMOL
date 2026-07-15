ESDash.SIDE_LEFT="left";
ESDash.SIDE_RIGHT="right";
var __PAGEDASH;
function ESDash(tableObject, headerTlb) {
	__PAGEDASH=this;
	__PAGEDASH.tableObject = tableObject;
	__PAGEDASH.headerTlb = headerTlb;
	__PAGEDASH.NewAutoNotify = false;
	__PAGEDASH.lastID=0;
	__PAGEDASH.rowCount=0;
	__PAGEDASH.contentUpdateRate = '${sd.contentUpdateRate}';
	__PAGEDASH.updater();
	__PAGEDASH.updateTlbChk();
	__PAGEDASH.init();
	__PAGEDASH.checkRead();
}



ESDash.prototype.init=function(){
	__PAGEDASH.interval = window.setInterval("try{__PAGEDASH.updater()}catch(e){window.clearInterval(__PAGEDASH.interval)}", __PAGEDASH.contentUpdateRate*1000);
}

ESDash.prototype.updateTlbChk=function(){
	var obj = __PAGEDASH.headerTlb.document.getElementById('chk_auto');
	if(__PAGEDASH.NewAutoNotify == "false"){
		obj.checked = true;
	} else {
		obj.checked = false;
	}
}

ESDash.prototype.updater=function(){
	vURL = "DASHUtilities?DASHService=getInfos&lastID="+__PAGEDASH.lastID;
	retemp =SendXmlHttp(vURL);  
	
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(retemp);
	var root=xmlDoc.getElementsByTagName('dash')[0];
	var result=root.getElementsByTagName('Notifications')[0];
	__PAGEDASH.lastID=result.getAttribute('lastid');
	__PAGEDASH.maxInfo=result.getAttribute('maximumInfo');
	__PAGEDASH.nbInfos=result.getAttribute('nbInfos');
	__PAGEDASH.NewAutoNotify=xmlDoc.getElementsByTagName('Notifications')[0].getAttribute("autoNotify");
	var notifications = root.getElementsByTagName('Notification');
	
	var table = __PAGEDASH.tableObject;
	if(table!=null){
		__PAGEDASH.rowCount = table.rows.length;
		if(notifications.length>0){
			var ids=xmlDoc.getElementsByTagName('id');
			var creDates=xmlDoc.getElementsByTagName('creDate');
			var msgCodes=xmlDoc.getElementsByTagName('msgCode');
			var jsParamsVals=xmlDoc.getElementsByTagName('jsParamsVal');
			var actionIcons=xmlDoc.getElementsByTagName('actionIcon');			
			var jsActions=xmlDoc.getElementsByTagName('jsAction');
			var serviceNames=xmlDoc.getElementsByTagName('serviceName');
			for(var i=0; i<notifications.length; i++){
				//remove a row from the begining of a table before adding if the limit is exceeded
				if(__PAGEDASH.rowCount>=__PAGEDASH.maxInfo){
					table.deleteRow(__PAGEDASH.rowCount-1);
					__PAGEDASH.rowCount--;
				}
				var row = table.insertRow(0);
				var cell1  = row.insertCell(0);
				var id= ids[i].firstChild.nodeValue;
				var creDate= creDates[i].firstChild.nodeValue;
				if(msgCodes[i].firstChild){
					var msgCode= msgCodes[i].firstChild.nodeValue;
				}
				var jsAction= jsActions[i].firstChild.nodeValue;
				var serviceName= serviceNames[i].firstChild.nodeValue;
				var element0 = document.createElement("div");
				if(actionIcons[i].firstChild){
					var actionIcon = actionIcons[i].firstChild.nodeValue;
					element0.innerHTML = "&nbsp;<img src="+actionIcon+">";
				}
				element0.innerHTML += "&nbsp;"+creDate +" - "+ msgCode;
				element0.id = id;
				if(jsParamsVals[i].firstChild){
					var jsParamsVal= jsParamsVals[i].firstChild.nodeValue;
					
					element0.onclick = function(id, jsParamsVal,serviceName,jsAction){ return function(){  __PAGEDASH.changeStyle(id); eval('__PAGEDASH.'+serviceName+'_'+jsAction+'('+jsParamsVal+')'); } }(id, jsParamsVal,serviceName,jsAction);
				}else{
					element0.onclick = function(id){ return function(){  __PAGEDASH.changeStyle(id);}  }(id);
				}

				cell1.appendChild(element0);
				__PAGEDASH.rowCount++;
			}
			if (!parent.opened && __PAGEDASH.NewAutoNotify=="true"){
                parent.showfrm();
			}
		}
	}
	__PAGEDASH.checkRead();
}

ESDash.prototype.changeStyle=function(obj){
    obj=document.getElementById(obj);
    if(obj.style.textDecoration != "line-through"){
        obj.style.textDecoration = "line-through";
        __PAGEDASH.headerTlb.checkNotRead();
		__PAGEDASH.saveCookie(obj);
		__PAGEDASH.checkRead();
    }
}    

ESDash.prototype.checkRead=function(){
  var zDiv = document.getElementsByTagName('div');
  var zCount = 0;
  for (i=0 ; i < __PAGEDASH.rowCount ; i++){
    if (__PAGEDASH.readCookie(zDiv[i].id) == "read" ) {
      document.getElementById(zDiv[i].id).style.textDecoration = "line-through";
    }else{
      zCount = zCount + 1; 
    }
  }
  if (__PAGEDASH.headerTlb.document.getElementById('td_notes_count')) {
      __PAGEDASH.headerTlb.document.getElementById('td_notes_count').innerHTML = "<b>${tr.Notifications}-</b>"+zCount+"<b> ${tr.OutOf} </b>"+__PAGEDASH.rowCount;
  } 
}
ESDash.prototype.readCookie=function(name){
    var nameEQ = name + "=";
    var ca = document.cookie.split(';');
    for(var i=0;i < ca.length;i++) {
        var c = ca[i];
        while (c.charAt(0)==' ') c = c.substring(1,c.length);
        if (c.indexOf(nameEQ) == 0) return c.substring(nameEQ.length,c.length);
    }
    return null;
}

ESDash.prototype.saveCookie=function(obj){
  var zInfo = obj.style.textDecoration;
  var zId = obj.id;
  if (zInfo == "line-through"){
    setCookie(zId, 'read', '1');
  }
}

function setCookie(nom,valeur,jours) {
  var expDate = new Date()
  expDate.setTime(expDate.getTime() + (jours * 24 * 3600 * 1000))
  document.cookie = nom + "=" + escape(valeur)
      + ";expires=" + expDate.toGMTString()
}

function SendXmlHttp(sURL,sData, bAsync) //it works with FIREFOX and IE
{
	var rtVal = "";
	if (bAsync == null) 
					bAsync = false;
	var xmlHttp = XmlHttp.create();
	xmlHttp.open("POST", sURL, bAsync);
	var LikeNetScape = /Netscape/i;
	if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
	{
		xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
		xmlHttp.setRequestHeader('charset','UTF8');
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



  
//reading the action code and the parameters from table CSDACHACTION
<foreach action in actions>
	ESDash.prototype.${action.ACTIONCODE}=function(${action.ACTIONPARAMS}){
		${action.ACTIONVALUE};
	}
</foreach>