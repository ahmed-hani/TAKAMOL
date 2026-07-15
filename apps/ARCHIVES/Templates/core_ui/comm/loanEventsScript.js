function showBoxRecord(relIndex) {
    var record = RS.getRecord(relIndex);
    var url = "GetRecords?Template=apps/ARCHIVES/Templates/core_ui/comm/loan_element_details.htm&DBName=${sd.ArchiveDatabase}&TableName=PRET_ELEM&pret_elem_key="+record.key;
    window.open(url,'detail' );
            
}