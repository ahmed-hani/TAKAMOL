function onLoadQuery(){
    document.getElementById('onloadquery').value = document.getElementById('txtquery').value;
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
		if(fromID == "cmbcurrentAbstract"){
			if(cmbfromlen==1){
				alert("${tr.AtLeastOneFieldShouldBeInCurrent}");
				return;
			}
		}
		cmbto.options[cmbtolen]= new Option(fromoptions[selectedID].innerHTML,fromoptions[selectedID].value);//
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
	
	}else if(orderType=='down'&&selectedID>=0&&selectedID<cmbCurrent.options.length){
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
		if(confirm("${tr.AreYouSureYouWantToResetTheQueryReport}")){
		obj.disabled=true;
		img.src="icons/icon22/edit.gif";
		img.title="${tr.Edit}";
		obj.value=document.getElementById('onloadquery').value;
		}
	}

}

function $(sid){
	return document.getElementById(sid)
}

function launchReport(){
    var temp;
	//save the form
	document.forms['send'].srvAction.value="viewReport";
	document.forms['send'].sqlwhere.value=$('txtquery').value;
	
	if($('txtCode').value == ""){
		alert("${tr.EnterANameForReport}");
		return ;
	}
	else{
		document.forms['send'].code.value=$('txtCode').value;
	}
	
	document.forms['send'].title.value=$('txtTitle').value;
	
	var orderby1 = "";
    var orderby2 = "";
    var sort1 = "";
    var sort2 = "";
	var OrderBy = "";
	temp=$('cmbOrderBy1').getElementsByTagName('OPTION');
	for(var k=0;k<temp.length;k++){
		if(temp[k].selected){
			if(temp[k].value == "<select>"){
				orderby1="";
			}
			else{
				orderby1=temp[k].value;
			}
		}
	}
	
	temp=$('cmbSort1').value;
	if(temp=="<select>"){temp="";}
	sort1=temp;
	
	temp=$('cmbOrderBy2').getElementsByTagName('OPTION');
	for(var k=0;k<temp.length;k++){
		if(temp[k].selected){
			if(temp[k].value == "<select>"){
				orderby2="";
			}
			else{
				orderby2=temp[k].value;
			}
		}
	}
	
	temp=$('cmbSort2').value;
	if(temp=="<select>"){temp="";}
	sort2=temp;
	
	if (orderby1!="") {
        if (OrderBy!="") {
            OrderBy = OrderBy + " , " + orderby1 + " " + sort1;
        } else {
            OrderBy = orderby1 + " " + sort1;
        }
    }
    if (orderby2!="") {
        if (OrderBy!="") {
            OrderBy = OrderBy + " , " + orderby2 + " " + sort2;
        } else {
             OrderBy = orderby2 + " " + sort2;
        }
    }
	document.forms['send'].orderby.value = OrderBy;
	
	
	temp=$('cmbGroupBy').getElementsByTagName('OPTION');
	for(var k=0;k<temp.length;k++){
		if(temp[k].selected){
			if(temp[k].value == "<select>"){
				document.forms['send'].groupBy.value="";
			}
			else{
				document.forms['send'].groupBy.value=temp[k].value;
			}
		}
	}

	if(document.radioform.rdOutput){
		for(i=0;i< document.radioform.rdOutput.length;i++){			
			if (document.radioform.rdOutput[i].checked)
			{
				document.forms['send'].output.value = document.radioform.rdOutput[i].value;
			}
		}
	}
	else{
		alert("${tr.ThisUserDoesNotHaveAnOutputRight}");
		return;
	}
	for(i=0;i< document.radioform.rdTemp.length;i++){			
		if (document.radioform.rdTemp[i].checked)
		{
			document.forms['send'].template.value = document.radioform.rdTemp[i].value;
		}
	}
	
	for(i=0;i< document.radioform.rdOrientation.length;i++){			
		if (document.radioform.rdOrientation[i].checked)
		{
			document.forms['send'].orientation.value = document.radioform.rdOrientation[i].value;
		}
	}
	//build the abstract field list
	var xmlfields="";
	var currentoptions=$('cmbcurrentAbstract').getElementsByTagName('option');
	var availableoptions=$('cmbAvailableAbstract').getElementsByTagName('option');
	var groupBY="";
	var error="false";
	
	for(var k=0;k<temp.length;k++){
		if(temp[k].selected){
			if(temp[k].value == "<select>"){
				groupBY="";
			}
			else{
				groupBY=temp[k].value;
			}
		}
	}
	
	for(var k=0;k<currentoptions.length;k++){
		if(xmlfields=="")
			xmlfields+=currentoptions[k].value;
		else
			xmlfields= xmlfields +","+currentoptions[k].value;
	}	
	document.forms['send'].abstractfields.value=xmlfields;
	
	for(var k=0;k<availableoptions.length;k++){
		if(availableoptions[k].value==groupBY){
			error="true";
	}
	}
	
	if(document.forms['send'].template.value=="List" && document.forms['send'].groupBy.value==""){
		alert("${tr.PleaseSelectAGroupByField}");
	}
	else{		
		if(error=="true"){
			alert("${tr.TheGroupByFieldCannotBeAmongTheCurrentReportFields}");
		}
		else{
			document.forms['send'].submit();
		}
		
	}
}

function sortOptions(id){
	var selectToSort = $(id);
    arrTexts = new Array();
	for(i=0; i<selectToSort.options.length; i++) {
		//selectToSort.options[i].text = selectToSort.options[i].text.slice(0,1).toUpperCase() + selectToSort.options[i].text.slice(1);
		arrTexts[i] = selectToSort.options[i].text+':'+selectToSort.options[i].value;		
    }
    arrTexts.sort();
    for(i=0; i<selectToSort.options.length; i++) {
        el = arrTexts[i].split(':');
        selectToSort.options[i].text = el[0];
        selectToSort.options[i].value = el[1];
    } 
}