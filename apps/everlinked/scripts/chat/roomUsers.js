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
function initToolbar(){
 var tb = new Ext.Toolbar("toolbar");	
    tb.addButton({text: "${tr.Save}", icon: "apps/everlinked/images/save.gif", cls: "x-btn-text-icon",handler:save});
    tb.addButton({text: "${tr.Reset}", icon: "apps/everlinked/images/table_refresh.png", cls: "x-btn-text-icon",handler:function(){document.location.reload()}});
}

function saveNode(node) {
    if (node.id != "dest") {
       
        xml.push('  <user>'+node.id+'</user>');
    }
}

function save(){

if(usersNode.childNodes.length!=0){
    xml = [];
    xml.push("<users>");
    usersNode.cascade(saveNode);
    xml.push("</users>");
	document.forms.work.xmlUsers.value=xml;
	document.forms.work.submit();
}
}