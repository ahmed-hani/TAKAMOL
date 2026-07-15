var __NODE;
function showConfigurations(node){ 
__NODE = node;  
dbstore = new Ext.data.Store({
		url: 'FPlanUtilities?srvAction=getConfigurations&TreeCode='+__NODE.attributes.CODE,
		reader: new Ext.data.XmlReader(
			{record: 'configuration'},
			[{name:'ID',mapping:'id'},
			 {name:'NAME',mapping:'label'},
			 {name:'CODE',mapping:'code'}
			]
		),
		listeners :{
			load: function (s,rs,options) {
				if(s.getCount() == "0"){
					alert(trYouDontHaveRightsOnAnyTable);
					__CONF_WIN.close();
				}
			}
		}
    });
    
    dbstore.load();

	_CMB_CONF = new Ext.form.ComboBox({
        fieldLabel:trConfigurations,
        name: 'cmb_conf',
        store: dbstore,
        displayField:'NAME',
        valueField:'ID',
        typeAhead: true,        
        triggerAction: 'all',
        emptyText:trSelectAConfiguration+'...',
        selectOnFocus:true,
        allowBlank :false,
        forceSelection:true
     
    });


 form = new Ext.form.FormPanel({
        baseCls: 'x-plain',      
        items: [_CMB_CONF]
    });
    
  __CONF_WIN = new Ext.Window({
        title: trChooseAConfiguration,
        width: 360,
        height:150,
      	resizable:false,
        layout: 'fit',
        plain:true,
         modal :true,
        bodyStyle:'padding:5px;',
        buttonAlign:'center',
        items: form,
        buttons: [{
            text: trOk,           
            handler:function(){onComfirmSelection()}
        },{
            text: trCancel,
           	handler:function(){__CONF_WIN.close()}
        }]
    });

	__CONF_WIN.show()
}



 function onComfirmSelection(){
 	record =  _CMB_CONF.findRecord('ID', _CMB_CONF.getValue());
    var code = record.get("CODE")
    var url = "FPlanUtilities?srvAction=linkNode&ParentID="+__NODE.attributes.key+"&TreeCode="+code;
    var retemp = SendXmlHttp(url);
	var xmlDoc = XmlDocument.create();
	try{
		xmlDoc.loadXML(retemp);
		var result=xmlDoc.getElementsByTagName('result')[0].firstChild.nodeValue;;
		if(result!="done"){
			alert(result);
		}else{
			__CONF_WIN.close();
			__NODE.parentNode.reload();
		}
	}catch(e){
		alert(e.message); 
	}
}