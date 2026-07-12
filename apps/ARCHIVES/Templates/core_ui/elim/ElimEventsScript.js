function showBoxRecord(relIndex) {
    var record = RS.getRecord(relIndex);
    var url = "ShowPage?UseFM=yes&Template=Records/frmRecords.htm&DBName="+record.dbName
    +"&TableName="+getObjectType()+"&ServiceName=&BasketType=&MemorySelectedKeys=&ContextParams=A.Archive_Obj="+getObjectType()
    +";A.hideArchToolBar=true;R.LIST.Keys="+record.key+";R.LIST.MaxRows=5;R.LIST.OpenInsert=false;R.ServicesList=ARCHIVES;&SaveQuery=&Origin=&Query=";
    window.open(url,'detail' );
            
}

/**
Check element type from elementType frame (BOITE|DOSSIER)
*/
function getObjectType() {
	var type = "BOITE";
    var frmm = findFrame('elimheader');
    if(frmm){
    	type = frmm.ELEMTYPE;
    }
    return type;
}