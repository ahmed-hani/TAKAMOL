
  function onWsButtonClick(target,template,wsUrl,method,argsSeperator,argDivId){
		try{
		
			var url="wsinvoke?Template="+template+"&UseFM=yes&endpoint="+wsUrl+"&methodname="+method+"&methodtype=String&namespace=";
			if(MULTI_MODE){
				//use the selected record of the recordset
				var recordSet = getRecordSet();
				var selectedCount=recordSet.getSelectedCount();
				if(argsSeperator!=""||selectedCount<=1){
					url += prepareArguments(recordSet,argDivId,argsSeperator);
					showResult(url,target);	
				}else{
					//for each record open a result window
					if(selectedCount>10){
						if(!confirm("${tr.ExecutingThisActionMayOpenManyPages.Continue?}")){
							return;
						}
					}
					var i=0;
					recordsrc = recordSet.getNextRecordFromStartRecord(null, true);
					while (recordsrc) {
						var oneUrl =url+ prepareArguments(recordsrc,argDivId,argsSeperator);
						showResult(oneUrl,target,i);
						recordsrc = recordSet.getNextRecordFromStartRecord(recordsrc, true);
						i++;
					}		
				}									
			}else {
			//use the record
				var record = getRecord();
				url += prepareArguments(record,argDivId,argsSeperator);
				showResult(url,target);
			}	
	  
   	}catch(e){
		alert(e);
	}
 }		
   function prepareArguments(dataSource,argDivId, separ){   	
   		//start parsing values
		var divArgs=document.getElementById(argDivId);
		var args=divArgs.getElementsByTagName("div");
		var url="";
		for(var i = 0; i< args.length; i++){
			var name=args[i].getAttribute("argName");
			var type=args[i].getAttribute("argType");
			var val=args[i].innerHTML;
			val=parseVal(dataSource,val,separ);
			url+= addArgument(name,type,val);
		}
		return url;	
   }
   function parseVal(dataSource,val,separ){
   		var idxS = val.indexOf("{");
		var idxE = val.indexOf("}");
		if(idxS != -1 && idxE != -1){
			var fieldName = val.substring(idxS+1,idxE);
			var fieldValue=getFieldValue(dataSource,fieldName,separ);
			val=val.substring(0,idxS)+	fieldValue	+ val.substring(idxE+1,val.length);
			val=parseVal(dataSource,val,separ);
		}
		return val;
   }
   
   function getFieldValue(source,fieldName,separ){
	 
		var value;
		if(source.getField){//case record
			var field=source.getField(fieldName)
			if(field){
				value = field.getRealValue();
			}				
					
		}else if(source.getNextRecordFromStartRecord){	// case recordset
								
			var value="";               
			recordsrc = source.getNextRecordFromStartRecord(null, true);
			while (recordsrc) {
				var field=recordsrc.getField(fieldName)
				if(field){
					val = field.getRealValue();
					if(val!=""){
						if(value!=""){
								value +=  separ + val;
						}else{
							value =  val;
						}				
					}
					   
				}	
				recordsrc = source.getNextRecordFromStartRecord(recordsrc, true);
			}				
		}	
		return value;	 
   }
   function addArgument(name,type,value){
   		var url = addParameter("parametersname",name);
   		url += addParameter("parameterstype",type);
   		url += addParameter("parametersvalue",value);
   		return url;
   }
   function addParameter(name,value){
      return "&"+name+"=" +value;     
   }
     
   function SendXmlHttp(sURL) //it works with FIREFOX and IE
	{
	
		var xmlHttp = XmlHttp.create();
		xmlHttp.open("POST", sURL,false);
		var LikeNetScape = /Netscape/i;
		if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
		{
			xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
			xmlHttp.setRequestHeader('charset','UTF8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send(null);
		}  
		else
		{
			xmlHttp.setRequestHeader('charset', 'UTF-8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send();
		}                     
		    
		return xmlHttp.responseText;
	}

	function showResult(url,target,idx){		
		retemp =SendXmlHttp(url);	
		if(idx){
			target=target+idx;
		}
		var win=window.open('',target);
		var bods=win.document.getElementsByTagName('body');
		if(bods.length>0){
			bods[0].innerHTML="";//clear the old window if exist
		}
	  	win.document.write(retemp);
	  	win.focus();
	   }
