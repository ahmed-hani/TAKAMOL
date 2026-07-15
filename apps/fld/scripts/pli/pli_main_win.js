function submitMerge(mergeFldId) {
	 var fForm = document.forms["changelabel"];
	 fForm.innerHTML += "<input type='hidden' name='mergeFldId' id='mergeFldId' value='"+mergeFldId+"'>";
	 fForm.srvAction.value = "merge";
	 fForm.fldKey.value=_pliid;
	 fForm.submit();	
}

function getTableName(dBname){
var divValue="";
if(dBname=="<select>"){
	divValue="<select id='cmbTable' disabled><option value='&lt;select&gt;'>&lt;select&gt;</option></select>";
}else{
	var url;
	 divValue="<select id='cmbTable' ><option value='&lt;select&gt;'>&lt;select&gt;</option>";
	var retemp;
	url = "GetRecords?DBName=dPortal&TableName=CSTABLES&command=Select TABLENAME From CSTABLES Where DBNAME='"+dBname+"' order by TABLENAME";
	retemp = SendXmlHttp(url);   
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(retemp);
	for(i=0;i<xmlDoc.getElementsByTagName('record').length;i++)
	{
		var tbn=xmlDoc.getElementsByTagName('record')[i].getElementsByTagName("TABLENAME")[0].firstChild.nodeValue;
		divValue +="<option value='"+tbn+"'>"+tbn+"</option>";
	}
	divValue+="</select>";
}
	
document.getElementById("cmbTablesdiv").innerHTML=divValue;
	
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
function showLink(){
	var dbname=document.getElementById("cmbDatabase").value;
	var tbname=document.getElementById("cmbTable").value;
	if(dbname=="<select>"||dbname==""||tbname=="<select>"||tbname==""){
		alert("${tr.PleaseSelectADatabaseAndTable}");
		return;
	}
	url="GetRecords?UseFM=yes&Template=apps/fld/templates/pli/results.htm&DBName="+dbname+"&TableName="+tbname+"&retval=item_code"
	window.open (url, "mywindow",
    "location=0,status=0,scrollbars=1");

}
function doSave(){
		var dbname=document.getElementById("cmbDatabase").value;
		var tbname=document.getElementById("cmbTable").value;
		var code=document.getElementById("item_code").value;
		var master=document.getElementById("item_master").checked;
		var label=document.getElementById("item_label").value;
		var rank=document.getElementById("item_rank").value;
		if(dbname==""||tbname==""||code==""||label==""||rank==""){
			alert("${tr.PleaseFillAllFields}!");
			return
		}
		var frm= document.forms['send'];
		frm.srvAction.value="addItem";
		frm.DBName.value=dbname;
		frm.TableName.value=tbname;
		frm.key.value=code;
		frm.masterKey.value=master;
		frm.label.value=label;
		frm.rank.value=rank;
		frm.fldKey.value=_pliid;
		frm.submit();
	
	}
	function setCode(id){
		document.getElementById("item_code").value=id
	}