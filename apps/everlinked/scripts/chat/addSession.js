function init(){

    var tb = new Ext.Toolbar("toolbar");	
    tb.addButton({id:'id_save',text: "${tr.Save}", iconCls :'icon_save',handler:save});
    tb.addButton({text: "${tr.Reset}", iconCls :'icon_refresh',handler:function(){document.location.reload()}});
}

function save(){

var name;

try{
 name=document.getElementById('id_SESSION_NAME').value;
//alert(name)
 
	if(name.length==0){	
	
		throw "${tr.FieldCanNotBeEmpty}(Session Name)";
	}
	var userlist=document.getElementById('userlist_div').getElementsByTagName("input");
	var xmluser="<users>";
	for(i=0;i<userlist.length;i++){
		if(userlist[i].type=="hidden"){
			if(userlist[i].value){
			xmluser+="<user>"+userlist[i].value+"</user>";
			}
		}
	}
	xmluser+="</users>";
	var xml="<Session>";
	xml+=xmluser;
	xml+="</Session>";
	document.forms.work.Name.value= name;
	document.forms.work.xml.value= xml;
	document.forms.work.submit();
	
}catch(e){
 Ext.MessageBox.show({
           title: 'Error',
           msg: e,
           buttons: Ext.MessageBox.OK,
           animEl: 'id_save',           
           icon: Ext.MessageBox.ERROR
       });
   
  
}


}