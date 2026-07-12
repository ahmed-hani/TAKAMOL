inserttlb("${tr.Delete}","delete-icon","deleteDraft();");
function deleteDraft(){
	RS = getRecordSet();
	record = RS.getSelectedRecords();
	var keys=[];
	for(var i = 0; i<record.length;i++){
		keys.push(record[i].getCleanKey());
	}
	if(keys.length>0){
		var data = JSON.stringify({documentIds:keys});
		var url="CTSC?C=DeleteMultipleCorrespondences";
		CallWebMethod(url, data, function (data) {
	        window.top.RefreshTree();
	        reloadGrid();
	    }, function (error) {
	    },false);
	}
}
function setExtraActions(){
	createRS("RS1");
	RS=getRecordSet();
	length=RS.getCount();
	for(var i = 1; i<=length;i++){
		record=RS.getRecord(i);
		var params=getparams(record);
		document.getElementById(i+"_actions").innerHTML="<a onclick='OpenCTSDocument("+params+");'><i class='icon' style='background-image:url(apps/ctsc/css/Resources/Images/OpenTransfer.svg);background-size:100%;'></i></a>";
//		OpenDocument(documentId, transferId, statusId, categoryId, data.BaseDocument.DocumentCategory.Name, transferReceivedByUser, data.IsLocked, data.TransferredToContact, data.Purpose.Value, isRead, transferType);
	}
}
function rowdblclickfct(index){
	RS=getRecordSet();
	record=RS.getRecord(index);
	var params=getparams(record);
	OpenCTSDocument(params);
}
function getparams(record){
	var params="";
	var tTo=record.getField("TRANSFER_TO",true).initialValue==""?'"",':'"'+record.getField("TRANSFER_TO",true).initialValue+'",';	
	var transferTo='"'+record.getField("TRANSFER_TO",true).initialValue==""?'"false",':'"true",';
	var isNew=record.getField("IS_NEW",true).initialValue=="1"?'"false",':'"true",';
	var folderId ='"'+record.getField("FOLDER_ID",true).initialValue+'",';
	var transferId='"'+record.getField("TRANSFER_ID",true).initialValue+'",';
	var transferStatus='"'+ record.getField("TRANSFER_STATUS",true).initialValue+'",';
	var type ='"'+ record.getField("TYPE",true).initialValue+'",';
	var purpose =record.getField("TRANSFER_PURPOSE",true).initialValue==""?'"",':'"'+record.getField("TRANSFER_PURPOSE",true).initialValue+'",';
	var transferType ='"'+ record.getField("TRANSFER_TYPE",true).initialValue+'"';
	var typeTranslation = '\"${tr.'+record.getField("TYPE",true).initialValue+'}\",';
	params=folderId+transferId+transferStatus +type+ typeTranslation+ tTo+ '"false",'+ transferTo+ purpose+ isNew+ transferType;
	return params;
}

