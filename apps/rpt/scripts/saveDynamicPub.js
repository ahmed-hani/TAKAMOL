
function GoBack(){
	
		var frmSend=document.forms["send"]	
		frmSend.srvAction.value=actionMode;
		frmSend.step.value="2";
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
function ShowDate(fieldName,FieldDesc,ev){
 var surl="ShowPage?UseFM=yes&Template=calendrierFormat.htm&DateFormat=yyyyMMdd&returnField="+fieldName+"&FieldDesc="+FieldDesc;
 var myev = ev ? ev : window.event; 

 
 if (myev.pageX){//Moz
 
posx=myev.pageX+window.pageXOffset;
posy=myev.pageY+window.pageYOffset;
}
else if(myev.clientX){//IE
posx=myev.clientX+document.body.scrollLeft;
posy=myev.clientY+document.body.scrollTop;
}

 var the_window=window.open(surl,'name','height=240,width=200,top='+posy+',left='+(posx+200));
 //var the_window=window.open(surl,"["+FieldDesc+"]",'resizable=no;Heigth=60px');
 the_window.focus();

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
	if($('code').value==""){
		alert("${tr.PleaseFillTheMandatoryFields}");
		$('code').focus();
		return;
	}
	if($('label').value==""){
		alert("${tr.PleaseFillTheMandatoryFields}");
		$('label').focus();
		return;
	}
	if($('cmbTitle').value=="<select>"){
		alert("${tr.PleaseFillTheMandatoryFields}");
		$('cmbTitle').focus();
		return;
	}
	//check the dates
	var Fromdate;
	var TillDate;
	var strFrom=$('PUBD_SHOW_PUB_FROM').value;
	var strTill=$('PUBD_SHOW_PUB_TILL').value;
	if(strFrom!=""){
		var d=strFrom.substr(6,2);
		var m=strFrom.substr(4,2);
		var y=strFrom.substr(0,4);
		if(d.length==2&&m.length==2&&y.length==4&&d>0&&d<32&m>0&&m<13){
			Fromdate= new Date(m+"/"+d+"/"+y);
		}else{
			alert("${tr.PleaseFillAValidDate}");
			$('PUBD_SHOW_PUB_FROM').focus();
			return;
		}
	}
	
	if(strTill!=""){
		var d=strTill.substr(6,2);
		var m=strTill.substr(4,2);
		var y=strTill.substr(0,4);
		if(d.length==2&&m.length==2&&y.length==4&&d>0&&d<32&m>0&&m<13){
			TillDate= new Date(m+"/"+d+"/"+y);
		}else{
			alert("${tr.PleaseFillAValidDate}");
			$('PUBD_SHOW_PUB_TILL').focus();
			return;
		}
	}
	if(Fromdate&&TillDate&&Fromdate>TillDate){
		alert("${tr.FromDateCannotBeGreaterThenTillDate}");
		$('PUBD_SHOW_PUB_TILL').focus();
		return;
	}
	//save the form
	document.forms['send'].srvAction.value=actionMode;
	document.forms['send'].step.value="4";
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
	
	temp=$('input_order').value;
	
	document.forms['send'].order.value=temp;
	temp=$('cmbTitle').value;
	//if(temp=="<select>"){temp="";}
	document.forms['send'].titlefield.value=temp;
	
	temp=$('cmbInsertDateField').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].insertdatefield.value=temp;
	
	temp=$('cmbUpdateDateField').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].updatedatefield.value=temp;
	
	temp=$('cmbImageUrlField').value;
	if(temp=="<select>"){temp="";}
	document.forms['send'].imgurlfield.value=temp;
	
	temp=$('PUBD_SHOW_PUB_FROM').value;
	document.forms['send'].showpubfrom.value=temp;
	
	temp=$('PUBD_SHOW_PUB_TILL').value;
	document.forms['send'].showpubtill.value=temp;
	
	temp=$('code').value;
	document.forms['send'].code.value=temp;
	
	temp=$('label').value;
	document.forms['send'].label.value=temp;
	
	if($('isActive').checked){temp='Y';}else{temp='N'}
	document.forms['send'].isactive.value=temp;
	
	//build the abstract field list
	var xmlfields="<fields><current>";
	var currentoptions=$('cmbcurrentAbstract').getElementsByTagName('option');
	var availableoptions=$('cmbAvailableAbstract').getElementsByTagName('option');
	for(var k=0;k<currentoptions.length;k++){
		xmlfields+="<field _order='"+k+"'>"+currentoptions[k].value+"</field>";
	}
	xmlfields+="</current><available>";
	for(var k=0;k<availableoptions.length;k++){
		xmlfields+="<field _order='"+k+"'>"+availableoptions[k].value+"</field>";
	}
	xmlfields+="</available></fields>";
	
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