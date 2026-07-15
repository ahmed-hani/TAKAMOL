function MergePiece(){
	var win = new Window('window_id', {className: "alphacube", title: "Available Folders", width:500, height:280, opacity: 1, 
    showEffect: Element.show, hideEffect: Element.hide}); 
    new Ajax.Updater(win.getContent(), "FLDUtilities", {method: "post", parameters: "Template=apps/fld/templates/pli/availableFLD.htm&srvAction=showAvailableFld&fldKey="+_pliid});
    win.setDestroyOnClose(); 
    win.showCenter(true); 
}
function openPiece(DBName,TableName,Code){
	 window.parent.parent.frames["piece"].location="ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm&ViewCode=NOLIST&Mode=VIEW&DBName="+DBName+"&TableName="+TableName+"&Code="+Code;
	 window.parent.parent.parent.ManageSection('piece')
}
function addPiece(){
	 var win = new Window('window_id', {className: "alphacube", title: "${tr.AddItem}", width:400, height:270, opacity: 1, 
	 showEffect: Element.show, hideEffect: Element.hide}); 
	 new Ajax.Updater(win.getContent(), "GetRecords", {method: "post", parameters: "Template=apps/fld/templates/pli/chooseDB.htm&DBName=dPortal&TableName=CSDATABASES"});
	 win.setDestroyOnClose(); 
	 win.showCenter(true); 
}
function createFold(){
		var form = document.forms.addFldfrm;
		form.xmlItems.value = createXML();
		form.srvAction.value= "split";
	    form.submit();
		
}
function createXML(){
    var record = document.getElementById('plitb').getElementsByTagName('INPUT');
		var Idkey , Idbname , Itbname;
		var form;
		
  xml = '<?xml version="1.0" encoding="UTF-8"?>\n';
  xml += "<root _type='item'>\n";
  for (var i = 0; i < record.length ; i++) {
	  if(record[i].type == "checkbox" && record[i].checked){
	  Idkey = record[i].value;
	  Idbname = record[i].getAttribute("dbname");
	  Itbname = record[i].getAttribute("tbname");
		  xml += "<record>\n";
		  xml += "  <DKEY>"+Idkey+"</DKEY>\n";
		  xml += "  <DBNAME>" +Idbname+"</DBNAME>\n";
		  xml += "  <TBNAME>" +Itbname+"</TBNAME>\n";
		  xml += "</record>\n";
				  
		}
	}
  xml += "</root>\n";
  return xml;
}
function OnLoadEvent(){
	var plitab=document.getElementById("plidesc");
	if(plitab){
		window.parent.parent.parent.frames['navig'].setPliDesc(plitab.outerHTML);
	}
	var imgEditPli=document.getElementById("img_edit_pli");
	if(imgEditPli){
		imgEditPli.style.display="none";
	}

}
function contains(array, value) {
	for (var i=0; i < array.length; i++)
	{
		if (array[i] == value)
			return true
	}
	return false
}
	
function addToArray(obj,DBName,TableName,Code) {
	var val = DBName+";"+TableName+";"+Code;
	if(obj.checked){
		if(!contains(pieces,val)){
			pieces.push(val)
			
		}
	} else {
		if(contains(pieces,val)){
			var idx = pieces.findIndex(val);
			if(idx != ""){
				pieces.splice(idx,1)
			}
		}
	}
}

Array.prototype.findIndex = function(value){
	var ctr = "";
	for (var i=0; i < this.length; i++) {
		// use === to check for Matches. ie., identical (===), ;
		if (this[i] == value) {
		return i;
		}
	}
	return ctr;
};
	
function Edit(key,code) 
{
    var item_texte = document.getElementById(code+"_text_"+key);
	var item_edit=document.getElementById(code+"_update_"+key);
	item_edit.value=item_texte.innerHTML;
	item_texte.style.display = "none";
    item_edit.style.display = "";
	
    item_edit.focus();
}
function itemEdit(key,code) 
{
    var item_texte = document.getElementById(code+"_text_"+key);
    var item_edit = document.getElementById(code+"_update_"+key);
    item_texte.innerHTML = item_edit.value;	
    item_edit.style.display = "none";
    item_texte.style.display = "";
	
	
}	
	
	function SaveAndHide(key ,value , oldvalue,dbname,tbname,code){

		itemEdit(key,code);
	
		if(value!=oldvalue){
			var form = document.forms.changelabel;
			form.key.value=key;			
			form.label.value = document.getElementById('label_update_'+key).value;
			form.rank.value = document.getElementById('rank_update_'+key).value;
			
			form.DBName.value=dbname;
			form.TableName.value=tbname;
			form.fldKey.value = _pliid;
			form.submit();
		}
	}
	function mouseEventPli(mode){
		if(mode=="over"){
		document.getElementById("img_edit_pli").style.display="";
		}else{
		document.getElementById("img_edit_pli").style.display="none";
		}
	}
	function EditPli(){
	    var surl="ShowPage?UseFM=yes&Template=apps/fld/templates/Records/frmUpdate.htm&DBName="+_dbname+"&TableName="+_tablename+"&Code="+_pliid;
	    window.open (surl, "EditPli","location=0,status=0,scrollbars=1");
		 
	}
function makeMaster(){
var Mdkey ,dbname,tbname;
var count = 0;
var record = document.getElementById('plitb').getElementsByTagName('INPUT');
	for (var i = 0; i < record.length ; i++) {
		  if(record[i].type == "checkbox" && record[i].checked){
			  Mdkey = record[i].value;
			  dbname=record[i].getAttribute("dbname");
			  tbname=record[i].getAttribute("tbname");
			  count = count +1
		  }
	  }
	if(count == 1){
		var form = document.forms.changelabel;
		form.srvAction.value = "setMaster";
		form.fldKey.value = _pliid;
		form.masterKey.value = Mdkey;
		form.DBName.value = dbname;
		form.TableName.value = tbname;
		form.submit();
	}else{
			alert("${tr.PleaseSelectACheckboxFirst}!");
	}
}
function verifyNumeric(event) {
  
  if (event == undefined) {
    event = window.event;
  }
  
  if (event.keyCode < 48||event.keyCode>57) {
  event.keyCode="";
  }
}
function addPli() {
	 var record = document.getElementById('plitb').getElementsByTagName('INPUT');
	 selected=false;
	 for (var i = 0; i < record.length ; i++) {
	  if(record[i].type == "checkbox" && record[i].checked){
	  selected=true;
	  break;
	  }
	 }
	 if(!selected){
	alert("${tr.PleaseSelectACheckboxFirst}!");
	 return;
	 }
	  var surl="FLDUtilities?Template=apps/fld/templates/Records/splitFrm.htm&srvAction=showTemplate&folderID="+_pliid;
	  window.open (surl, "EditPli","location=0,status=0,scrollbars=1");
	 
}