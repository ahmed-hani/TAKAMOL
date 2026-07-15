var retVal = '';

$(document).ready(function () {
	var attachHtml = '';
	var metadataHtml = '';
	var url = j2eServerConnector;
	
    var data = {
		 hdsListRecord : getQuerystring('hdsListRecord'),
		 tableName: getQuerystring('tableName'), 
		 language: "${se.language1}",
 		 "s_cmd": "gethdsauditfields"
    };
    
    CallWebMethod(url, data, function (result) {
    	 retVal = result.resultArray;
    	attachHtml   = '<div id="attachmentsDiv"><p><b>${tr.ATTACH_Error}</b></p>';
    	metadataHtml = '<div id="metadataDiv"><p><b>${tr.FIELD_ERROR}</b></p>';
    	var checked = '';
    	for(var i = 0; i < retVal.length; i++)
		{
    		checked = '';
    		if(retVal[i].COLVALUE == "true")
				checked = ' checked = "checked" ';
    		if(retVal[i].TYPE == 'ATTACHMNENT'){
    			attachHtml   += '<div class="auditDiv">'
    				+'<input type="checkbox" id= "'+retVal[i].DKEY+'_'+retVal[i].ACTIONTYPE+'" disabled="disabled" '+checked+' >'
    				+'<label>${tr.'+retVal[i].COLUMNNAME+'}</label>'
    				+'</div>';
    		}
    		else{
    			metadataHtml += '<div class="auditDiv">'
    				+'<input type="checkbox" id= "'+retVal[i].DKEY+'_'+retVal[i].ACTIONTYPE+'"  disabled="disabled" '+checked+' >'
    				+'<label>${tr.'+retVal[i].COLUMNNAME+'}</label>'
    				+'</div>';
    		}
		}
    	attachHtml   += '</div>';
    	metadataHtml += '</div>';
    	$("#auditDynamicDiv").append(attachHtml + metadataHtml);
    	var retVal1 = result.resultMain;
    	if(retVal1.AUDIT_STATUS != null && retVal1.AUDIT_STATUS != "" && retVal1.AUDIT_STATUS != "null"){
    		$("#auditStatus").val(retVal1.AUDIT_STATUS);
    		$("#description").val(retVal1.AUDIT_CMNT);
    		if(retVal1.AUDIT_STATUS=="Approved"){
        		$(".auditDiv input").removeAttr('checked');
        		$(".auditDiv input").prop('disabled', true);
        	}
        	else{
        		$(".auditDiv input").prop('disabled', false);
        	}
    	}
    	
    },
    function (retVal) { });
    
    $("#auditStatus").change(function(){
    	if($("#auditStatus").val()=="Approved"){
    		$(".auditDiv input").removeAttr('checked');
    		$(".auditDiv input").prop('disabled', true);
    	}
    	else{
    		$(".auditDiv input").prop('disabled', false);
    	}
	});
    
});

function addAudit(){
	var checkVal = "";
	var arr = '[';
	for(var i = 0; i < retVal.length; i++)
	{
		checkVal = $("#"+retVal[i].DKEY+"_"+retVal[i].ACTIONTYPE).is(":checked");
		arr+= '{"DKEY":'+retVal[i].DKEY+',"ACTIONTYPE":'+retVal[i].ACTIONTYPE+',"VALUE":'+checkVal+'},';
	}
	arr = arr.substr(0,arr.lastIndexOf(","));
	arr+= ']';

	var data = {
			hdsListRecord : getQuerystring('hdsListRecord'),
			auditStatus : $("#auditStatus").val(),
			description : $("#description").val(),		
			arrCheckbox : arr,
			s_cmd : 'addHDSAudit'
		}

		CallWebMethod("DMSC", data, function(retVal) {
			window.parent.CloseDialog(0);
		}, function(response) {
			window.parent.CloseDialog(0);
		});
}

function CancelDialog() {
	window.parent.CloseDialog(0);
}