
Ext.BLANK_IMAGE_URL = 'apps/everlinked/css/images/default/s.gif';

Ext.example = function(){
    var msgCt;

    function createBox(t, s){
        return ['<div class="msg">',
                '<div class="x-box-tl"><div class="x-box-tr"><div class="x-box-tc"></div></div></div>',
                '<div class="x-box-ml"><div class="x-box-mr"><div class="x-box-mc"><h3>', t, '</h3>', s, '</div></div></div>',
                '<div class="x-box-bl"><div class="x-box-br"><div class="x-box-bc"></div></div></div>',
                '</div>'].join('');
    }
    return {
        msg : function(title, format){
            if(!msgCt){
                msgCt = Ext.DomHelper.insertFirst(document.body, {id:'msg-div'}, true);
            }
            msgCt.alignTo(document, 't-t');
            var s = String.format.apply(String, Array.prototype.slice.call(arguments, 1));
            var m = Ext.DomHelper.append(msgCt, {html:createBox(title, s)}, true);
            m.slideIn('t').pause(3).ghost("t", {remove:true});
        },

        init : function(){
            var t = Ext.get('exttheme');
            if(!t){ // run locally?
                return;
            }
            var theme = Cookies.get('exttheme') || 'aero';
            if(theme){
                t.dom.value = theme;
                Ext.getBody().addClass('x-'+theme);
            }
            t.on('change', function(){
                Cookies.set('exttheme', t.getValue());
                setTimeout(function(){
                    window.location.reload();
                }, 250);
            });

            var lb = Ext.get('lib-bar');
            if(lb){
                lb.show();
            }
        }
    };
}();

Ext.example.shortBogusMarkup = '<p>Lorem ipsum dolor sit amet, consectetuer adipiscing elit. Sed metus nibh, sodales a, porta at, vulputate eget, dui. Pellentesque ut nisl. Maecenas tortor turpis, interdum non, sodales non, iaculis ac, lacus. Vestibulum auctor, tortor quis iaculis malesuada, libero lectus bibendum purus, sit amet tincidunt quam turpis vel lacus. In pellentesque nisl non sem. Suspendisse nunc sem, pretium eget, cursus a, fringilla vel, urna.';
Ext.example.bogusMarkup = '<p>Lorem ipsum dolor sit amet, consectetuer adipiscing elit. Sed metus nibh, sodales a, porta at, vulputate eget, dui. Pellentesque ut nisl. Maecenas tortor turpis, interdum non, sodales non, iaculis ac, lacus. Vestibulum auctor, tortor quis iaculis malesuada, libero lectus bibendum purus, sit amet tincidunt quam turpis vel lacus. In pellentesque nisl non sem. Suspendisse nunc sem, pretium eget, cursus a, fringilla vel, urna.<br/><br/>Aliquam commodo ullamcorper erat. Nullam vel justo in neque porttitor laoreet. Aenean lacus dui, consequat eu, adipiscing eget, nonummy non, nisi. Morbi nunc est, dignissim non, ornare sed, luctus eu, massa. Vivamus eget quam. Vivamus tincidunt diam nec urna. Curabitur velit.</p>';

Ext.onReady(Ext.example.init, Ext.example);


// old school cookie functions grabbed off the web
var Cookies = {};
Cookies.set = function(name, value){
     var argv = arguments;
     var argc = arguments.length;
     var expires = (argc > 2) ? argv[2] : null;
     var path = (argc > 3) ? argv[3] : '/';
     var domain = (argc > 4) ? argv[4] : null;
     var secure = (argc > 5) ? argv[5] : false;
     document.cookie = name + "=" + escape (value) +
       ((expires == null) ? "" : ("; expires=" + expires.toGMTString())) +
       ((path == null) ? "" : ("; path=" + path)) +
       ((domain == null) ? "" : ("; domain=" + domain)) +
       ((secure == true) ? "; secure" : "");
};

Cookies.get = function(name){
	var arg = name + "=";
	var alen = arg.length;
	var clen = document.cookie.length;
	var i = 0;
	var j = 0;
	while(i < clen){
		j = i + alen;
		if (document.cookie.substring(i, j) == arg)
			return Cookies.getCookieVal(j);
		i = document.cookie.indexOf(" ", i) + 1;
		if(i == 0)
			break;
	}
	return null;
};

Cookies.clear = function(name) {
  if(Cookies.get(name)){
    document.cookie = name + "=" +
    "; expires=Thu, 01-Jan-70 00:00:01 GMT";
  }
};

Cookies.getCookieVal = function(offset){
   var endstr = document.cookie.indexOf(";", offset);
   if(endstr == -1){
       endstr = document.cookie.length;
   }
   return unescape(document.cookie.substring(offset, endstr));
};
function $(id){
		return document.getElementById(id);
}
 function openNewTab(name,url){
 	return openTab(name,url,true);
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
 
 function openTheTab(name,aurl,closable){

  var tabcount=viewport.layout.center.panel.items.length;
  if(MAXTAB){ 
  	 if(MAXTAB<tabcount+1){
	 	 if(confirm("${tr.YouCanOpenOnly} "+MAXTAB +" ${tr.Tabs}\n${tr.DoYouWantToContinueAndReplaceLastTab?}")){
	 	 		
	 	 	 viewport.layout.center.panel.remove(getTabById("id_"+tab_no));
	 	 }else{
	 	 	return;
	 	 }
  	}
  }
 
 	tab_no++;
 	checkAddSecurityToken();
 	aurl= window.__ESSecurity.addSecurityToken(aurl);
 	viewport.layout.center.panel.add( 	{
 							id:'id_'+tab_no,
							title: name,
							closable: closable,							
							html: "<iframe src='"+aurl+"' scrolling='auto'  width='100%' height='100%' id='frame_"+tab_no+"' frameborder=0 name='framename_"+tab_no+"'/>"
						}
 	).show();
 	return tab_no;
 }
 function activateTab(tab){
 	viewport.layout.center.panel.activate(tab)
 }
 function getTabById(id){
 	return viewport.layout.center.panel.findById(id); 
 }
 
 function openTab(name,url,closable){
 	var id=getTabByName(name);
 	
 	if(id){

 			var tab=getTabById(id);
 			if(tab){
 				 viewport.layout.center.panel.remove(tab);
 			}
 			
 			return openTheTab(name,url,closable);
 			
 	}else{
 		return openTheTab(name,url,closable);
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
	       		maximized:true,
	       		maximizable:true,
	            title: title,
	            closable:true,
	            collapsible : resizable,
	            resizable:resizable,
	            bodyCfg: { cls: 'x-panel-body'},
	            iconCls:icon,
	            width:width,
	            height:height,
	            border:1,
	            plain:true,  
	            modal :true,         
				html: "<iframe name='"+Ext.util.Format.htmlEncode(title)+"' src='"+url+"'overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
	          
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
//for space users
 function openNewUsersWindow(title,url,resizable, width,height,max,toolbar,extId){
 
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
	            maximized: max,
	            maximizable  :max,
	            width:width,
	            height:height,
	            tbar:toolbar,
	            border:1,
	            plain:true,  
	            modal :true,         
				html: "<iframe name='"+extId+"' id='"+extId+"' src='"+url+"' overflow-x:hidden;overflow-y:hidden' width='100%' height='100%'  frameborder=0 />"
	          
	        }); 
	     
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
				html: "<br><center><img src='apps/everlinked/css/images/default/shared/blue-loading.gif'><br> <font  style='color : #B5B59C; font-family : Verdana,Arial; font-size : 11px;'>"+content+"</font></center"
	        }); 
	       
	        win.show();
		return win;
}
function showHideDiv(img,id){
if(!img.src){
img=$(img);
}
	var plus="apps/everlinked/images/plus.gif";
	var minus="apps/everlinked/images/minus.gif";
	var obj=$(id);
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
function showHideObj(obj,show){
	obj=$(obj)
	if(show){
		obj.style.display="";
	}else{
		obj.style.display="none";
	}

}

function changeBackGroundColor(obj,colorOver){
	if(!obj.style){
		obj=$(obj);
	}
	obj.style.backgroundColor=colorOver;	

}
function animate(objid,timeout){

   	setTimeout("scrolltoObj('"+objid+"');",10);
	for( i=timeout;i>0;i=i-500){
	setTimeout("$('"+objid+"').style.backgroundColor='#D3E1F1';",i);

	i=i-500;
	setTimeout("$('"+objid+"').style.backgroundColor='';",i);
	}
}
function scrolltoObj(obj){
	var offset = {x:0,y:0};
	obj=$(obj)
	while (obj){
	    offset.x += obj.offsetLeft;    
	    offset.y += obj.offsetTop;    
	    obj = obj.offsetParent;
	    }	
	window.scrollBy(offset.x,offset.y-100)
	
}
var tooltipwin;
function showPopup(hiddendiv,title,renderto){
var offset = {x:0,y:0};
renderto=$(renderto)
while (renderto){
    offset.x += renderto.offsetLeft;    
    offset.y += renderto.offsetTop;    
    renderto = renderto.offsetParent;
    }
 
  
  
var strhtm=$(hiddendiv).innerHTML;
if(tooltipwin){tooltipwin.hide()}
tooltipwin = new Ext.Window({
	            title: title,
	            closable:true,
	            collapsible :false,
	            resizable:true,
	            maximizable  :false,	           
	            width:170,
	            pageX:offset.x  ,
	            pageY:offset.y+20 ,
	            autoHeight:true,
	           // autoScroll :true,
	            //height:100,
	            border:false,
	            plain:true, 
	            html:strhtm
			
	        });
tooltipwin.show();	
	     
}
  function getUrlViewDoc(extension,docURI,dockey) {
    var url = 'ShowPage?UseFM=yes&Template=Templates/ais/frmAis.htm&Location=' + docURI + '&Scale=FULLWIDTH';
    var page = "1";
    switch (extension.toLowerCase()) {
      case "svg" :
        url += '&Format=application/pdf';break;
   
     case "pdf" :
	  url += '&Format=application/pdf';break;
      case "tif" :
    }
    url += "&Page="+ page;


    switch (extension.toLowerCase()) {
      case "mov" :
      case "avi" :
      case "wma" :
        url = "GetVideo?UniqueKeyValue="+ docKey;
      break;

      }

    openNewWindow("${tr.DocumentView}",url,false,'',800);  
    
  }

  
  function openDocumentEditor(dbname,tableName,code,profileURI,onSucessSave,width,height,title){
		Ext.QuickTips.init();
			
			if(!width){
				width=600;
			}
			if(!height){
				height=400
			}	
			var frmid=Ext.id();
			var url="";		
			if(code!=null&&code>=0){
				url="GetRecords?DBName="+dbname+"&TableName="+tableName+"&Code="+code+"&UseFM=yes&Template=Records/frmUpdate.htm&IsUKFieldAlpha=false&DisplayToolbar=false&Mode=update&ContextParams=R.VerifProfileURI=yes;R.ProfileURI="+profileURI+";R.HIDE_TLB.ADDON=ShowPage?Template=apps/everlinked/templates/addons/update_hideTlb.htm";
			}else{
				url="GetForm?Template=Records/frmInsert&DBName="+dbname+"&TableName="+tableName+"&DisplayToolbar=false&ContextParams=R.VerifProfileURI=yes;R.ProfileURI="+profileURI+";R.HIDE_TLB.ADDON=ShowPage?Template=apps/everlinked/templates/addons/add_hideTlb.htm";
			}
			checkAddSecurityToken();
			url= window.__ESSecurity.addSecurityToken(url);
			win = new Ext.Window({	   		
			        title: title,
			        closable:true,
			        collapsible : false,
			        resizable:true,
			        tbar:[
							{ 
							id:"btn_save_meta",
							text:"${tr.Save}",
							iconCls:'icon_save',					        
					        tooltip: {text:"${tr.Save}", autoHide:true},
					      		handler:function(){saveRecord(onSucessSave,frmid);}	           
							},
							{ 
							id:"btn_reset",
							text:"${tr.Reset}",
							iconCls:'icon_refresh',					        
					        tooltip: {text:"${tr.Reset}", autoHide:true},
					      		handler:function(){
					      			var doc=window.frames[frmid];		
					      			doc.resetRecord();
					      			}	           
							}
								
					],	    	
			        bodyCfg: { cls: 'x-panel-body'},
			        maximizable  :false,
			        iconCls:"icon_add",
			        width:width,
			        height:height,
			        border:1,
			        plain:true,  
			        modal :true,         
					html: "<iframe name='"+frmid+"' src='"+url+"' style='overflow:hidden' width='100%' height='100%'  frameborder=0 />"
			      
			    });      
			
			win.show();
			
			
			return win;

	}
	function saveRecord(onSucessSave,frmName){
		var doc=window.frames[frmName];		
		try {
			var rec= doc.RECORD;
	      
	       	var xml='';
		    var key = "";
		    var fields;
		    if (rec.getMode() == "UPDATE") {
		    	key =  rec.getCleanKey();
		      	fields =  rec.getModifiedFields(true);
		    }
		    else {
		        fields =  rec.getNonEmptyFields(true);
		    }   
		
		   
	 		xml ='    <FIELDS UniqueKeyValue="'+key+'">\n';
			for (var i=0; i<fields.length; i++) 
			{
				var field =  fields[i];
				xml+= '        <FIELD>\n';
				xml+= '            <NAME><![CDATA[' + field.getName() + ']]></NAME>\n';
				xml+= '            <VALUE><![CDATA['+ field.getRealValue()+']]></VALUE>\n';
				xml+= '        </FIELD>\n';
			}
			xml+= '    </FIELDS>\n';
		
		 
	        
	        
	        onSucessSave(rec,xml)
			win.close();
	    }
	    catch(e) {
	       showError(e);
	    }
			
		
		}
  
  
	function showError(e){
		message="";
		if(e.message){
			message=e.message;
		}else{
			message=e;
		}	
		Ext.MessageBox.show({
	           title: 'Error',
	           msg: message,
	           buttons: Ext.MessageBox.OK,
	           animEl: 'tree',         
	           icon: Ext.MessageBox.ERROR
	       });
	} 
  
  
  
//encoding.js content
function ESencode(text){
	return escape(text);
}

function ESdecode(text){
	return decodeURIComponent(text);
}
function ESformat(text,number,c){
	if(!c){
		c="";
	}
	if(text.length>number){
		return text.substr(0,number)+"~"+c;
	}else{
		return text;
	}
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