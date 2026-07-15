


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
 	viewport.layout.center.panel.add( 	{
 							id:'id_'+tab_no,
							title: name,
							iconCls:icon,
							closable: closable,							
							html: "<iframe src='"+aurl+"'  width='100%' height='100%' id='frame_"+tab_no+"' frameborder=0 name='name'/>"
						}
 	).show();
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
 
  function showPanel(id){
  viewport.layout.center.panel.setActiveTab("id_"+id);
 }
 
   function showPanelById(id){
  viewport.layout.center.panel.setActiveTab(id);
 }
 
 function getActiveTabId(){
 return viewport.layout.center.panel.getActiveTab().getId();
 }
 
 var win;
 function openNewWindow(title,url,reload,icon,width,height,resizable){
 var x=0;
 var y=0;

 if(win&&win.isVisible()){

 	x=win.getPosition()[0]+20
	y=win.getPosition()[1]+20;

 }
if(!width){
width=600;
}
if(!height){
height=400
}

if(!resizable&&resizable!=false){
resizable=true
}
checkAddSecurityToken();
url= window.__ESSecurity.addSecurityToken(url);

	
	       win = new Ext.Window({
	       		
	            title: title,
	            closable:true,
	            collapsible : resizable,
	            resizable:resizable,
	            bodyCfg: { cls: 'x-panel-body'},
	            maximizable  :resizable,
	            iconCls:icon,
	            width:width,
	            height:height,
	            border:1,
	            plain:true,  
	            modal :true,         
				html: "<iframe src='"+url+"'overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
	          
	        }); 
	        if(reload){
	         win.on("close",function(){document.location.reload()})
	        }
			if(x!=0){
				win.setPosition(x,y);
			}
	        win.show();
		
		return win;
}
function showLoading(content){
	if(!content){
	content="Loading....";
	}
	win = new Ext.Window({	       		
	          
	            closable:false,
	            collapsible : false,
	            resizable:false,
	            bodyCfg: { cls: 'x-panel-body'},
	            maximizable  :false,
	           
	            width:300,
	            height:100,
	            border:1,
	            plain:true,  
	            modal :true,         
				html: "<br><center><img src='apps/capture/images/blue-loading.gif'><br> <font  style='color : #B5B59C; font-family : Verdana,Arial; font-size : 11px;'>"+content+"</font></center"
	        }); 
	       
	        win.show();
	        
		return win;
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
