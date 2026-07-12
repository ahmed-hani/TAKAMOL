
function checkBoxValidate(checkb,currentCheck)
{
	for(i=0;i<=checkb.length;i++)
	{
	  if(checkb[i].checked && i!=currentCheck-1)
		checkb[i].checked = false;
	}
}
function sendReport()
{
	var checkOutput = "false";
	var outFormat;
	for(i=0;i<document.forms.checkFormat.outputFormat.length;i++)
	{
		if(document.forms.checkFormat.outputFormat[i].checked)
		{
			checkOutput = "true";
			outFormat = document.forms.checkFormat.outputFormat[i].value;
		}
	}
	if(checkOutput != "true")
			alert("${tr.ChooseAnOutputFormat}");
		else{	
			if($("cmbTable").value=="<select>")
					alert("${tr.YouMustSelectATable}!");
				else
				{
					document.forms.send.DBName.value=$("cmbDatabase").value;
					document.forms.send.TableName.value=$("cmbTable").value;
					document.forms.send.queryWhere.value=$("txt_where").value;
					document.forms.send.formatType.value=outFormat;
					document.forms.send.submit();
				}
			}
}

function Fill()
{
    var vParamValues="";
	var vparamNames="";
	for(var i=1; i<document.getElementById('tParams').rows.length-1;i++)
	{	
		if(vparamNames=="")
		{
			vparamNames = document.getElementById('tParams').rows[i].cells[0].innerHTML;
			if(document.getElementById('id_'+i).value!='undefined'){
				vParamValues =document.getElementById('id_'+i).value;
			}
		}
		else
		{
			vparamNames = vparamNames+","+document.getElementById('tParams').rows[i].cells[0].innerHTML;
			if(document.getElementById('id_'+i).value!='undefined'){
				vParamValues = vParamValues+","+document.getElementById('id_'+i).value;
			}
		}
	}
	var aParamNames = new Array();
	var aParamValues = new Array();
	aParamNames = vparamNames.split(",");
    aParamValues = vParamValues.split(",");

	var myHashtable = new Object();
	for (var i in aParamNames) {
		myHashtable[aParamNames[i]] = aParamValues[i];		
	}
	document.forms.send.paramHashTable.value=myHashtable
	document.forms.send.paramValues.value=vParamValues;
	document.forms.send.paramNames.value=vparamNames;
	
	document.forms.send.submit();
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

function $(id){return document.getElementById(id);}