$(document).ready(function () {
	
    generateOverDueGrid(GetQueryString('dueValue'));
});

function generateOverDueGrid(dueValue)
{

	var user = GetQueryString('User');
	var department = GetQueryString('Department');
	
	
	$("#activeOverdue").removeClass("activeOverdue");
	$("#activeDueToday").removeClass("activeDueToday");
	$("#activeDueTomorrow").removeClass("activeDueTomorrow");
	
	$("#"+dueValue).addClass(dueValue);
	
	
	$.ajax({
		url: 'CTSC?C=getcorrespondencesbysolr&token=' + user + '&Department=' + department + '&DueValue=' +  dueValue
	}).then(function (data) {
		
		if(data.length == 0){
			$('#homeTransfer').append('<tr><td>${tr.NoOverdueTransfers}</td></tr>');
		}else{			
			for (var i = 0; i < data.length; i++) {
				var record = data[i];
				var html = '<tr style="width: 100%;height: 100%; " onclick="OpenDoc(this)"><td><table><tbody><tr>';
				html += '<td style="height:1px !important;"><div style="  float: right;  color:#006d69;"  title= ' + record.TRANSFER_TYPE_ARABIC + ' id='+record.REFERENCE_NUMBER+'>' + record.REFERENCE_NUMBER;
				html += '</div></td></tr><tr><td style="height:1px !important;">';
				html += '<div style="white-space: nowrap;max-width:145px;float: right;  text-overflow: ellipsis;  overflow: hidden;" title='+record.LABEL+'>'+record.LABEL+'</div>';
				html += '</td></tr></tbody></table></td><td><table><tbody><tr><td style="height:1px !important;">';
				html += '<div style="float: left; color:#006d69; font-size: small;" title=' + record.DUEDATE + '>' + record.DUEDATE + '</div></td></tr><tr>';
				html += '<td style="height:1px !important;"><div title="DUEDAY" style="float: left;font-size: small; color:#FAA43A;  "></div>';
				html += '</td></tr><tr></tr></tbody></table></td><input type="hidden" id="REFERENCE_NUMBER" value='+record.REFERENCE_NUMBER+'>';
				html += '<input type="hidden" id="LABEL" value='+record.LABEL+'><input type="hidden" id="FOLDER_ID" value='+record.FOLDER_ID+'>';
				html += '<input type="hidden" id="TRANSFER_TO" value='+record.TRANSFER_TO+'><input type="hidden" id="IS_NEW" value='+record.IS_NEW+'>';
				html += '<input type="hidden" id="TRANSFER_ID" value='+record.TRANSFER_ID+'><input type="hidden" id="TRANSFER_STATUS" value='+record.TRANSFER_STATUS+'>';
				html += '<input type="hidden" id="TYPE" value='+record.TYPE+'><input type="hidden" id="TRANSFER_PURPOSE" value='+record.TRANSFER_PURPOSE+'>';
				html += '<input type="hidden" id="TRANSFER_TYPE" value='+record.TRANSFER_TYPE+'></tr>';
				$('#homeTransfer').append(html);
			}
		}
	})
}

function OpenDoc(objDiv)
{
	var obj = {};
	
	$(objDiv).find('input').each(function () {
		obj[this.id] = this.value;
	});
	
	
	
	 var subject        = obj.LABEL;
	 var folderView     = obj.FolderView;
	 var folderId       = obj.FOLDER_ID ;
	 var referenceNum   = obj.REFERENCE_NUMBER ;
	 var transferTo     = obj.TRANSFER_TO == ""?"false":"true" ;
	 var isNew          = obj.IS_NEW =="1"?"false":"true";
	 var transferId     = obj.TRANSFER_ID;
	 var transferStatus = obj.TRANSFER_STATUS;
	 var tTo            = obj.TRANSFER_TO;
	 var type           = obj.TYPE;
	 var purpose        = obj.TRANSFER_PURPOSE;
	 var transferType   = obj.TRANSFER_TYPE;
	 var transferStatus = obj.TRANSFER_STATUS;
	 var categoryId     = obj.TYPE;
	 var locked         = obj.LOCKEDBY == ""?"false":"true" ;
	 var transferToContact  = obj.TRANSFER_TO == ""?"false":"true" ;
	 var purposeId  = obj.TRANSFER_PURPOSE ;
	 var isRead     = obj.IS_NEW == "1"?"false":"true" ;
	 
	 OpenCTSDocument(folderId,transferId ,transferStatus,categoryId,categoryId,tTo,locked,transferToContact,purposeId,isRead,transferType,referenceNum,folderView,subject)
}
