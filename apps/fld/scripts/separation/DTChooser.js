var __SQLTARGET_WIN,_CMB_DB,_CMB_TB,_TB_STORE,_CHK_PRF,doc;
function showSqlTarget(handler,origin,startFileID){   
var tree=(origin=="l")?l_tree:r_tree; 
doc = tree.getNodeById(startFileID);
var isCfs = tree.root.attributes.ISCFS;
var usePrf = false;
var cfs_fld_dbname = "";
if( _splitFolderContext!="" && _splitFolderContext.toLowerCase()=="cfs"){
	usePrf = _cfsUsePrf;
	cfs_fld_dbname = _cfsDBName;
}else if( _splitFolderContext!="" && _splitFolderContext.toLowerCase()=="fld"){
		cfs_fld_dbname = _fldDBName;
}else {
	if(isCfs=="true"){
		usePrf = _cfsUsePrf;
		cfs_fld_dbname = _cfsDBName;
	}
}


_TB_STORE = new Ext.data.Store({
		url: 'FLDUtilities?srvAction=getDBTables',
		reader: new Ext.data.XmlReader(
			{record: 'Table',id: 'TableName'},
			[
				{name:'TableName',mapping:'TableName'},
				{name:'Description',mapping:'Description'},
				{name:'Profile',mapping:'Profile'}
		
			
			]
		)
    });  
     
dbstore = new Ext.data.Store({
		url: 'FLDUtilities?srvAction=getDBNAMES',
		reader: new Ext.data.XmlReader(
			{record: 'Database',id: 'DBName'},
			[{name:'DBName',mapping:'DBName'}]
		),
		listeners :{
			load: function (s,rs,options) {
				if(cfs_fld_dbname!="" && cfs_fld_dbname.length!=0){
					var combo = Ext.getCmp('_CMB_DB_ID');
					combo.setValue(cfs_fld_dbname);
					rec=s.getById(cfs_fld_dbname);
					if(rec){
						onSelectDBname(_CMB_DB,rec,s.indexOf(rec));
					}
				}
			}
		}
    });
	dbstore.load();
	
	_CMB_DB = new Ext.form.ComboBox({
		id: '_CMB_DB_ID',
        fieldLabel: t('DBName'),
        name: 'cmb_dbname',
        store: dbstore,
        displayField:'DBName',
        valueField:'DBName',
        typeAhead: true,        
        triggerAction: 'all',
        emptyText:t('SelectaDataBase')+'...',
        selectOnFocus:true,
        allowBlank :false,
        forceSelection:true, 
        listeners :{
        	select  : onSelectDBname
        }
     
    });

   _CMB_TB= new Ext.form.ComboBox({
        fieldLabel: t('TableName'),
        name: 'cmb_tablename',
        mode :'local',
        store: _TB_STORE,
        allowBlank :false,
        displayField:'Description',
        typeAhead: true,
        valueField:'TableName',
        forceSelection:true,        
        triggerAction: 'all',
        emptyText:t('SelectaTable')+'...',
        selectOnFocus:true
     
    });
    
    _CHK_PRF= new  Ext.form.Checkbox({
        fieldLabel: t('UsePrf'),
        name: 'chk_use_prf',
      	checked :usePrf,
      	listeners :
      		{
      			check :onChkPrfClick
      		}
     
    });

 form = new Ext.form.FormPanel({
        baseCls: 'x-plain',      
        items: [_CMB_DB,_CHK_PRF,_CMB_TB]
    });

  __SQLTARGET_WIN = new Ext.Window({
        title: t('ChooseSqlTarget'),
        width: 350,
        height:200,
      	resizable:false,
        layout: 'fit',
        plain:true,
         modal :true,
        bodyStyle:'padding:5px;',
        buttonAlign:'center',
        items: form,
        buttons: [{
            text: 'ok',
           
            handler:function(){onComfirmSelection(handler,origin)}
        },{
            text: 'Cancel',
           	handler:function(){__SQLTARGET_WIN.close()}
        }]
    });
    __SQLTARGET_WIN.setPosition(100,100);
	__SQLTARGET_WIN.show()
}

function onChkPrfClick(chk,checked ){
	if(_CMB_DB.validate()){
		_CMB_TB.reset();
		_TB_STORE.reload({params :{'DBName':_CMB_DB.getValue(),"isPRF":checked}})
	}
}

function onSelectDBname(combo,record, index){
	
	_TB_STORE.reload({params :{'DBName':record.id,"isPRF": _CHK_PRF.checked}})
}

function getProfile(){
	
	for (i=0;i<_TB_STORE.getTotalCount();i++) {
		record=_TB_STORE.getAt(i);
		if (record.get("TableName")==_CMB_TB.getValue()) {
			return record.get("Profile");
		}
	}
	return null;


}

function onComfirmSelection(handler,origin){

	if((_CMB_DB.validate()&_CMB_TB.validate())&&handler){
		var prfURI=_CHK_PRF.checked?"esprf:///"+PRF_DBNAME+"/"+getProfile():"";	
		handler(_CMB_DB.getValue(),_CMB_TB.getValue(),prfURI,origin,doc);
		__SQLTARGET_WIN.close();
	}	
}
