function addRowToLog(sValue, type){
		var frm = window.frames["frm_tab_res"];
		var table = frm.document.getElementById('logTable');	
		if(table!=null){
			var rowCount = table.rows.length;
			var row = table.insertRow(rowCount);
			var cell1  = row.insertCell(0);
			var fontcolor="black";
			if(type=="WARNING"){
				fontcolor = "green";
			}else if(type=="SEVERE"){
				fontcolor = "red";
			}
	    	var element0 = frm.document.createElement("label");
	    	element0.setAttribute('style', 'color:'+fontcolor+';padding:8px');
	    	element0.style.cssText = "color:"+fontcolor+";padding:8px";
        	element0.innerHTML = "&nbsp;&nbsp;&nbsp;&nbsp;" + type + ": " + sValue;
        	
        	if(sValue.indexOf("log file")!=-1 || sValue.indexOf("fichier journal")!=-1){
        		if(sValue.indexOf(":")!=-1){
        			var path = sValue.substring(sValue.indexOf(":") + 1);
        			element0.innerHTML = "&nbsp;&nbsp;&nbsp;&nbsp;<a href=\"javascript:void(window.open('"+path+"'));\">" + type + ": " + sValue + "</a>";
        		}      		
        	}
			cell1.appendChild(element0);
	    }	
}


function removeRowOfLogs(){
	var frm = window.frames["frm_tab_res"];
	var table = frm.document.getElementById('logTable');
	if(table!=null){
		var rowCount = table.rows.length;
    	for(var i=1; i<rowCount; i++) {
			table.deleteRow(i);
			rowCount--;
			i--;
		}
	}
}


function scrollDown(frm){
	var vfrm = document.getElementById(frm);
	if(vfrm.contentWindow.document){
		var dh= vfrm.contentWindow.document.body.scrollHeight;
	}else{
		var dh= vfrm.contentDocument.body.scrollHeight;
	}
	
	var ch = vfrm.clientHeight;
	if(dh>ch){
		var moveme=dh-ch;
		vfrm.contentWindow.scrollTo(0,moveme);
	}
}

      
function verifyNumeric(event) {
	  var ret = false;
	  if (event == undefined) {
	    	event = window.event;
	  }
	
	  if (event.keyCode == 8) {
	    	ret = true;
	  }
	  else {
		    var obj = document.getElementById('tbOrder');
		    var filter = '0123456789';
		    if (obj.value == "")
		      filter = '0123456789';
		    var charCode = -1;
		    if (document.all) {
		      charCode = event.keyCode;
		    }
		    else {
		      charCode = event.charCode;
		    }
		    if (filter.indexOf(String.fromCharCode(charCode))>-1) {
		        ret =true;
		    }
	  }
	  return ret;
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
		if (!bAsync) 
			rtVal = xmlHttp.responseText;
		return rtVal;
	}