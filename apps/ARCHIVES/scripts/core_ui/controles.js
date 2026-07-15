/*-------- Controles Factory ------------*/
function adajSendXMLHttp(vUrl,bAsync,resultType){
  var xmlHttp = XmlHttp.create(); 
   xmlHttp.open('POST', vUrl, bAsync);
   xmlHttp.send(null); 
   if(resultType=='xml'){
   return xmlHttp.responseXML;
   }  
  return xmlHttp.responseText;
}


function ControlFactory_getSpecificControl(controlType, controlParams) {
  var control = null;
  switch (controlType)
  {    
    case "LINK_COMBO":
      control =new ControlLinkCombo(controlParams);  
      break;            
                       
  }
  return control;
}


 function evalFunction(functionName){
 var functionResult=eval(functionName) 
 return(functionResult);
}
 	
	
	
	
/*-------------   ControlLinkCombo --------------*/
try {
ControlLinkCombo.prototype = new ControlGeneric;
ControlLinkCombo.prototype.constructor = ControlLinkCombo;
ControlLinkCombo.superclass = ControlGeneric.prototype;
}
catch(e) {}

/*****
*
*    ControlLinkCombo constructor
*
*****/

function ControlLinkCombo(controlValue) {
	this.init(controlValue);
	this.relatedFields= null;
	this.dbName     = null;
	this.tableName  = null;
	this.searchQuery= null;
	this.valueField = null;
	this.labelField = null;
}

ControlLinkCombo.prototype.getRelatedFields=function(){
 if(this.relatedFields!=null){
  return this.relatedFields;
 }
 // initiate related Fields
 var strRelatedFields=this.getParam("RelatedFields",'');
 this.relatedFields=strRelatedFields.split(',');
 return (this.relatedFields);
}


ControlLinkCombo.prototype.getDBName = function() {
    if (this.dbName == null) {
      this.dbName = this.getParam("DBName", "");
    }
    return this.dbName;
}


ControlLinkCombo.prototype.getTableName = function() {
    if (this.tableName == null) {
      this.tableName = this.getParam("TableName", "");

    }
    return this.tableName;
}


ControlLinkCombo.prototype.getSearchQuery = function() {   
   var params=this.controlValue.split(';') 
    var result="";
    var order="";
    for (var i=0; i<params.length; i++) {
          var param = params[i];        
          //var paramName_Value = param.split('=');
          var eqPos=param.indexOf('=');
          if(eqPos<0){
           continue;
          }
          var paramName=param.substring(0,eqPos);
          var paramValue=param.substring(eqPos+1);       
          if(paramName=='SearchQuery'){
           result=paramValue; 
          }  
          if(paramName=='OrderBy'){
           order=paramValue; 
          }  
       }     
   if (order != "") {
      result = "(" + result + ") order by " + order;
   }    
  return(result);   
}

ControlLinkCombo.prototype.getValueField = function() {
    if (this.valueField == null) {
      this.valueField = this.getParam("ValueField","");
    }
    return this.valueField;
}

ControlLinkCombo.prototype.getLabelField = function() {
    if (this.labelField == null) {
      this.labelField = this.getParam("LabelField","");
    }
    return this.labelField;
}

ControlLinkCombo.prototype.isRelatedTo= function(fieldName) {
 var relatedFields=this.getRelatedFields();
 for(i=0;i<relatedFields.length;i++){
  if(relatedFields[i].toUpperCase()==fieldName.toUpperCase()){
   return true;
  }
 }
 return false;
}


ControlLinkCombo.prototype.parseSearchQuery=function(searchFilter){
 var functionPrefix='javascript.';
 if(searchFilter== null || searchFilter==''){
  return null;
 } 
 var strLeft=searchFilter;
 var result='';
 var pointPos=0;
 while(true){
  pointPos=strLeft.indexOf(functionPrefix);	
	if(pointPos<0){
	 result+=strLeft;
	 strLeft='';
	 break;	 
	}	
	var endPos=strLeft.indexOf(')');	
	var functionName=strLeft.substring(pointPos+functionPrefix.length,endPos+1);
        var functionValue="'"+ evalFunction(functionName)+"'"; 
        result+=strLeft.substr(0,pointPos);
	result+=functionValue;
	strLeft=strLeft.substring(endPos+1,strLeft.length);
			
	}		
	return result;
 }


 ControlLinkCombo.prototype.refreshCombo=function(field,xmlResult){
  var comboObj=field.getRealObj(); 
  var fieldValue=field.getRealValue(); 
  //ctrl_debug(fieldValue);
  // clear options 
  	comboObj.options.length = 0;
  	if(true|| !field.isMandatory()){
  	var opt = new Option();
  	 opt.name = "-----";
  	 opt.value = "";
  	 opt.text = "-----";
   	comboObj.options[comboObj.options.length]=opt;
  	}
  //load Options
  var vItems=xmlResult.getElementsByTagName("record");
  for(var i=0;i<vItems.length;i++){ 
    var optValue=vItems.item(i).getElementsByTagName("VALUE").item(0).firstChild.nodeValue; 
    var optLabel=vItems.item(i).getElementsByTagName("LABEL").item(0).firstChild.nodeValue;  
  	var optS = comboObj.options[i];
  	var opt = new Option();
  	opt.name = optLabel;
  	opt.value = optValue;
  	opt.text = optLabel;
  	if(fieldValue==optValue){
	 opt.selected=true;
     comboObj.value=fieldValue;
  	}  	
  	comboObj.options[comboObj.options.length]=opt; 
  }    	   
 }

 ControlLinkCombo.prototype.loadCombo=function(field){
 var strQuery="SELECT "+this.getLabelField()+ " as  Label ,"+this.getValueField()+" as Value FROM ";
 if (this.getTableName() == "TYPO_FILTRE") {
     strQuery+= "TYPOLOGIE";
 }
 else {
     strQuery+= this.getTableName();
 }
 
 var strWhere=this.parseSearchQuery(this.getSearchQuery());
 if(strWhere!=null && strWhere!=''){
   strQuery+=" WHERE "+ strWhere+"";  
 }
 var vUrl="GetRecords?TableName="+this.getTableName();
 vUrl+="&DBName="+this.getDBName();
 vUrl+="&command="+strQuery; 
 var xmlResult=adajSendXMLHttp(vUrl,false,'xml');
 //ctrl_debug(xmlResult);
 this.refreshCombo(field,xmlResult); 
}

ControlLinkCombo.getRealValue=function(fieldname){
  var record =  null;
  try {
      record =  getRecord();
  }
  catch (e) { /*alert("exception : " + e);*/}
  if (record == null) {
     record = RECORD_R1;
  }
  
	var field = record.getField(fieldname);
	return field.getRealValue();
}

ControlLinkCombo.prototype.onInitField = function(field) {
   if (field.getMode()!=Record.MODE_VIEW){
    ControlLinkCombo.superclass.onInitField.call(this, field); 
    this.loadCombo(field);  
   }
}

ControlLinkCombo.prototype.onChangeField = function(field,changedField) {
 //alert(changedField.getName());
  if(this.isRelatedTo(changedField.getName())){
   this.loadCombo(field);  
  }
}



