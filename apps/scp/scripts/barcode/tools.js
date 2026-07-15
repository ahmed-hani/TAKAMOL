var	tab_no=0;

function $(id){
	return document.getElementById(id);
}

function openNewTab(name,url,icon){
 	return openTab(name,url,true,icon);
}
 
function getTabByName(name){
 	var id="";
 	var tabItems=viewport.layout.center.panel.find("title",name)
 	for(var i=0;i<tabItems.length;i++){
 		if(tabItems[i]){
			id=tabItems[i].id;
 		}
 	}
 	return id;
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
function openTheTab(name,aurl,closable,icon){
  	tab_no++;
  	checkAddSecurityToken();
  	aurl= window.__ESSecurity.addSecurityToken(aurl);
 	var tabAdded = viewport.layout.center.panel.add({
					id:'id_'+tab_no,
					title: name,
					iconCls:icon,
					closable: closable,							
					html: "<iframe src='"+aurl+"'  width='100%' height='100%' id='frame_"+tab_no+"' frameborder=0 name='name'/>"
	});
	tabAdded.show();
 	return tab_no;
}
 
function getTabById(id){
 	return viewport.layout.center.panel.findById(id); 
}
 
function openTab(name,url,closable,icon){
 	var id=getTabByName(name);
 	if(id){
 			var tab=getTabById(id);
 			if(tab){
 				 viewport.layout.center.panel.remove(tab);
 			} 			
 			return openTheTab(name,url,closable,icon);
 	}else{
 		return openTheTab(name,url,closable,icon);
 	}	 
}
 
function removeTab(id){
	var tab=getTabById(id);
 	if(tab){
		viewport.layout.center.panel.remove(tab);
 	}
}

function SendXmlHttp(sURL,sData, bAsync){ //it works with FIREFOX and IE	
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
	if (!bAsync){ 
		rtVal = xmlHttp.responseText;
	}	
	return rtVal;
}

function openNewSub(name,url,icon,action){
	var id=getTabByName(name);
 	if(id){
 		var tab=getTabById(id);
 		if(tab){
 				viewport.layout.center.panel.remove(tab);
 		}	
 		return openWithAction(name,url,icon,action);		
 	}else{
 		return openWithAction(name,url,icon,action);
 	}
}

function openWithAction(name,aurl,icon,action){ // open the new tab with the url action passed as parameter 
  	tab_no++;
  	checkAddSecurityToken();
  	aurl= window.__ESSecurity.addSecurityToken(aurl);
 	var tabAdded = viewport.layout.center.panel.add({
					id:'id_'+tab_no,
					title: name,
					iconCls:icon,
					closable: true,							
					html: "<iframe src='"+aurl+"&action="+action+"'  width='100%' height='100%' id='frame_"+tab_no+"' frameborder=0 name='name'/>"
	});
	tabAdded.show();
 	return tab_no;
}

function removeTab(name){
	var id=getTabByName(name);
 	var tab=getTabById(id);
 	if(tab){
		viewport.layout.center.panel.remove(tab);
	}
}