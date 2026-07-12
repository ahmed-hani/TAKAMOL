
function GoBack(){	
		var frmSend=document.forms["send"];	
		frmSend.srvAction.value="createRep";
		frmSend.step.value="2";
		
		if(frmSend.isQuery.value=="true")
		{
			frmSend.action="GetForm?QueryMode=SQL&ContextParams=" + frmSend.xmlwhere.value;
			frmSend.Template.value = "apps/rpt/templates/expert.htm";
		}
		else
		{
			frmSend.action="ShowPage?UseFM=yes&ServiceName=&BasketType=&SaveQuery=&MemorySelectedKeys=" + frmSend.xmlwhere.value+"&ContextParams=description=${description};code=${code};type=${type};isDynamic=${isDynamic};R.LIST_TLB.ADDON=ShowPage?Template=apps/rpt/templates/addons/addon_gidents.htm";
			frmSend.Template.value = "Search/frmSearchAndRecords.htm";
		}
		frmSend.submit();
	}
	
function moveOption(fromID,toID){
	var cmbfrom=$(fromID);
	var cmbto=$(toID);
	var cmbfromlen=cmbfrom.options.length;
	var cmbtolen=cmbto.options.length;	
	var selectedID=cmbfrom.selectedIndex;
	var fromoptions=cmbfrom.getElementsByTagName('option');
	var tooptions=cmbto.getElementsByTagName('option');
	if(selectedID>=0){
		cmbto.options[cmbtolen]= new Option(fromoptions[selectedID].value,fromoptions[selectedID].value);//
		cmbfrom.remove(selectedID);
	}
}

function orderCurrent(orderType){
	var cmbCurrent=$('cmbcurrentAbstract');
	var selectedID=cmbCurrent.selectedIndex;
	var tempval
	//alert('orderType:'+orderType+'  selectedID:'+selectedID);
	if(orderType=='up'&&selectedID>0){
		var opt = cmbCurrent.options[selectedID];
		cmbCurrent.removeChild(opt); 
		cmbCurrent.insertBefore(opt, cmbCurrent.options[selectedID-1])
	
	}else if(orderType=='down'&&selectedID>=0&&selectedID<cmbCurrent.options.length-1){
		var opt = cmbCurrent.options[selectedID];
		cmbCurrent.removeChild(opt);
		cmbCurrent.insertBefore(opt, cmbCurrent.options[selectedID+1])
		 
	}
}	


function enableEditing(img,ids){
var obj=$(ids);

	if(obj.disabled==true){
		obj.disabled=false;
		img.src="icons/icon22/reset.gif";
		img.title="${tr.Reset}";
	}else{
		if(confirm("${tr.AreYouSureYouWantToResetTheQuery}")){
		obj.disabled=true;
		img.src="icons/icon22/edit.gif";
		img.title="${tr.Edit}";
		obj.value=document.forms['send'].sqlwhere.value;
		}
	}

}

function $(sid){
	return document.getElementById(sid)
}

function GoNext(){
    var temp;
	//save the form
	document.forms['send'].srvAction.value="createRep";
	document.forms['send'].step.value="3";
	document.forms['send'].sqlwhere.value=$('txtquery').value;
	
	temp=$('cmbOrderBy1').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].orderby1.value=temp;
	
	temp=$('cmbSort1').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].sort1.value=temp;
	
	temp=$('cmbOrderBy2').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].orderby2.value=temp;
	
	temp=$('cmbSort2').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].sort2.value=temp;
	
	//build the abstract field list
	var xmlfields="";
	var currentoptions=$('cmbcurrentAbstract').getElementsByTagName('option');
	for(var k=0;k<currentoptions.length;k++){
		if(xmlfields=="")
			xmlfields+=currentoptions[k].value;
		else
			xmlfields= xmlfields +","+currentoptions[k].value;
	}	
	document.forms['send'].abstractfields.value=xmlfields;
	document.forms['send'].submit();
}
function verifyNumeric(event) {
  var ret = false;
  if (event == undefined) {
    event = window.event;
  }
 
  else if (event.keyCode == 8) {
    ret = true;
  }
  else {
    var obj = document.getElementById('input_order');
    var filter = '0123456789';
    if (obj.value == "")
      filter = '123456789';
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