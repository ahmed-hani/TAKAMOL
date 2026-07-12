inserttlb("${tr.Complete}","complete-icon","");

insertdropdowntlb("${tr.OtherOptions}","otheropt","moreopt-icon","","");
insertdropdowntlb("${tr.CreateInt}","","","otheropt","");
insertdropdowntlb("${tr.CreateOut}","","outgoing-icon","otheropt","");
insertdropdowntlb("${tr.CreateFollowup}","","createfollowup-icon","otheropt","");
insertdropdowntlb("${tr.ComplteAndArch}","","completeArchive-icon","otheropt","");
insertdropdowntlb("${tr.Note}","","note-icon","otheropt","");
insertdropdowntlb("${tr.Transfer}","","transfer-icon","otheropt","");

inserttlb("${tr.DispatchLetter}","dispatch-icon","");
inserttlb("${tr.VisualTracking}","tracking-icon","");
inserttlb("${tr.DismissCopy}","dismiss-icon","");
inserttlb("${tr.LockUnlock}","lockunlock-icon","");

insertdropdowntlb("${tr.StatusFilter}","statusfilter","search-icon","","");
insertdropdowntlb("${tr.ShowOverdue}","","overdue-icon","statusfilter","");
insertdropdowntlb("${tr.ShowCced}","","cced-icon","statusfilter","");
insertdropdowntlb("${tr.ShowNew}","","new-icon","statusfilter","");
insertdropdowntlb("${tr.ShowRead}","","read-icon","statusfilter","");
insertdropdowntlb("${tr.ShowAll}","","all-icon","statusfilter","");

function setExtraActions(){
	createRS("RS1");
	RS=getRecordSet();
	length=RS.getCount();
	for(var i = 1; i<=length;i++){
		record=RS.getRecord(i);
		var params=getparams(record);
		var actIcons="";
		actIcons+="<a style='display:inline-block;position:relative;' onclick='OpenCTSDocument("+params+");'><i class='icon' style='background-image:url(apps/ctsc/css/Resources/Images/OpenTransfer.svg);background-size:100%;'></i></a>";
		if(record.getField("IS_NEW",true).initialValue=="1"){
			
			actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/css/Resources/Images/NewDocument.svg);background-size:100%;'></i></a>";
		}else{
			actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/css/Resources/Images/New.svg);background-size:100%;'></i></a>";
		}
		var today = new Date();
		var duedate = new Date(record.getField("DUEDATE",true).initialValue);
		if(today>duedate){
			actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/css/Resources/Images/Overdue.svg);background-size:100%;'></i></a>";
		}
		if(record.getField("TRANSFER_TYPE",true).initialValue=="CC"){
			actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='background-image:url(apps/ctsc/css/Resources/Images/Cced.svg);background-size:100%;'></i></a>";
		}
		document.getElementById(i+"_actions").innerHTML=actIcons;
//		OpenDocument(documentId, transferId, statusId, categoryId, data.BaseDocument.DocumentCategory.Name, transferReceivedByUser, data.IsLocked, data.TransferredToContact, data.Purpose.Value, isRead, transferType);
	}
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