var __NODE;
function showSQLTarget(handler, node){ 
__NODE = node;  
dbstore = new Ext.data.Store({
		url: 'FPlanUtilities?srvAction=getSQLPlan&ParentID='+__NODE.attributes.TYPEID+'&TreeCode='+__NODE.attributes.CODE,
		reader: new Ext.data.XmlReader(
			{record: 'NODE',id: '@id'},
			[{name:'ID',mapping:'@id'},
			 {name:'NAME',mapping:'@name'},
			 {name: 'DBNAME', mapping: '@DBNAME', type: 'string'},
	         {name: 'TBNAME', mapping: '@TBNAME', type: 'string'},
	         {name: 'PROFILEURI', mapping: '@PROFILEURI', type: 'string'},
	         {name: 'MAPFIELDS', mapping: '@MAPFIELDS', type: 'string'}
			]
		),
		listeners :{
			load: function (s,rs,options) {
				if(s.getCount() == "0"){
					alert(trYouDontHaveRightsOnAnyTable);
					__SQL_WIN.close();
				}
			}
		}
    });
    
    dbstore.load();

	_CMB_SQL = new Ext.form.ComboBox({
        fieldLabel:trSQLPlans,
        name: 'cmb_sql',
        store: dbstore,
        displayField:'NAME',
        valueField:'ID',
        typeAhead: true,        
        triggerAction: 'all',
        emptyText:trSelectAnSQLPlan+'...',
        selectOnFocus:true,
        allowBlank :false,
        forceSelection:true
     
    });


 form = new Ext.form.FormPanel({
        baseCls: 'x-plain',      
        items: [_CMB_SQL]
    });
    
  __SQL_WIN = new Ext.Window({
        title: trChooseAnSQLPlan,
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
            handler:function(){onComfirmSelection(handler)}
        },{
            text: trCancel,
           	handler:function(){__SQL_WIN.close()}
        }]
    });

	__SQL_WIN.show()
}



 function onComfirmSelection(handler){
	try{
		if(_CMB_SQL.validate() && handler){
		    record =  _CMB_SQL.findRecord('ID', _CMB_SQL.getValue());
		    var mapfields = record.get("MAPFIELDS");
		    while(mapfields.indexOf('${parentNode') !=-1){
					var iWhere = mapfields.indexOf('$');
					var iEndWhere = mapfields.indexOf("}");
					var vToReplace= mapfields.substring(iWhere+2, iEndWhere);
					var ToReplace = mapfields.substring(iWhere, iEndWhere+1);
					var parentNode = null;
					if(vToReplace.indexOf("parentNode.parentNode")!=-1){
						parentNode=tree.getNodeById(__NODE.attributes.PARENTID);
						vToReplace = vToReplace.replace("parentNode.parentNode","parentNode");
					}else{
					    parentNode = __NODE;
					}
					
					var newWhere = eval(vToReplace);
					mapfields = mapfields.replace(ToReplace, newWhere);
					//record.set("MAPFIELDS" , mapfields);
			}
			handler(record, mapfields);
			__SQL_WIN.close();
		}
	}catch(e){
		e=e.message?e.message:e;
	    alert(e);    
	}	
}