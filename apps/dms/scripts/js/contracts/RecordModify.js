var beforeSaveCallbacks=[];
/**
* Overrides sendModify function in scripts/Record.js
*/
Record.prototype.sendModify = function(doAfterOK, doAfterKO) {
	for(var i=0; i<beforeSaveCallbacks.length; i++){
		beforeSaveCallbacks[i]();
	}

	var rec = this;
	
	if($('#CREATED_BY_ORGANIZATION').val() == ''){
		$('#CREATED_BY_ORGANIZATION').val("${se.organization_id}");	
	}
	if($('#CREATED_BY_USER').val() == ''){
		$('#CREATED_BY_USER').val("${se.userkey}");
	}

	var doc = this.getJSONModify();
	doc['DBName'] = this.getDBName();
	doc['TableName'] = this.getDBTable();
	
	if(this.getMode() == Record.MODE_UPDATE){
		doc['#ukvalue#'] = this.getKey();
	}

	try {
		/*if(top.toggleBlockContentFrame === 'function' )
			top.toggleBlockContentFrame(true);*/

			RecordService.saveRecord(doc, {
				callback: function(docKey){
					//top.toggleBlockContentFrame(false);
					rec.setKey(docKey);
					doAfterOK(rec);
				}
				,exceptionHandler: function(msg, ex){
					//top.toggleBlockContentFrame(false);
					doAfterKO(msg, ex);
				}
			});
		} catch(e) {
			alert('${tr.YourBrowserDoesNotSupportInlineAttachments}\n${tr.PleaseUpgradeYourBrowserToUseInlineAttachments}');
		}
	
}
//~

function isUpdateMode(){
	return ($(document.body).attr('csMode') == 'update');
}
