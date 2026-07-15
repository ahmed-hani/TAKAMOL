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
function init(){
 var tb = new Ext.Toolbar("toolbar");	
    tb.addButton({text: "${tr.Save}", icon: "apps/everlinked/images/add.gif", cls: "x-btn-text-icon",handler:save});
    tb.addButton({text: "${tr.Reset}", icon: "apps/everlinked/images/table_refresh.png", cls: "x-btn-text-icon",handler:function(){document.location.reload()}});
}
function save(){
	var taskUsers=$('cmbtask').getElementsByTagName('option');
	var xmlusers="<users>"
	if(taskUsers.length==0){
	 Ext.MessageBox.show({
           title: 'Error',
           msg: '${tr.TaskUsersCanNotBeEmpty}!',
           buttons: Ext.MessageBox.OK,
           animEl: 'cmbtask',          
           icon: Ext.MessageBox.ERROR
       });
       return;
	}
	for(var k=0;k<taskUsers.length;k++){
		xmlusers+="<user>"+taskUsers[k].value+"</user>";
	}
	xmlusers+="</users>";
	document.forms.work.xmlUsers.value=xmlusers;
	document.forms.work.submit();
}