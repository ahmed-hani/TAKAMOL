$(document).ready(function () {
	
	 $('#loadingDev').hide();
	 
	var result = {};
 
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'inittransfermemopage&folderId='+GetQueryString('DocumentId', ''),
        type: "POST",
        processData: true
    }).then(function (res) {
    	fillSelect2(res);
    });

/*    if (GetQueryString('id', '') != '') {
       
    	var data = {
            token: $("#TokenHidden").val(),
            id: GetQueryString('id', '')
        };
    	
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetTransferMemoById',
            type: "POST",
            data: data,
            processData: true
        }).then(function (rsult) {
        	
        	debugger;

 
            $('#TarnsferMemoTypeInput').val(rsult.REPORT_TYPE).trigger('change');
            $('#HighPosInput').val(rsult.HIGH_POS).trigger('change');
            $('#AgencyInput').val(rsult.AGENCY).trigger('change');
            $('#ManagersInput').val(rsult.MANAGER).trigger('change');
            $('#PurposeInput').val(rsult.PURPOSE).trigger('change');
            $('#PriorityInput').val(rsult.PRIORITY).trigger('change');
            $('#FileInput').val(rsult.FILE).trigger('change');                     
        	$("#Notes").val(rsult.NOTES);
        });
    }*/
});


function Save() {
	
	debugger;
	var type = $("#TarnsferMemoTypeInput").val();
	var highPos = $("#HighPosInput").val();
	var agency = $("#AgencyInput").val();
	var manager = $("#ManagersInput").val();
	var purpose = $("#PurposeInput").val();
	var priority = $('#PriorityInput').val();
	var file = $('#FileInput').val();
	var notes = $("#Notes").val();
		
	if( type != null && purpose != null  && priority != null){
		
		var data = {};
        var formData = {
        		DKEY: GetQueryString('id'),
        		TRANSFER_ID: GetQueryString('TransferId'),
        		FOLDER_ID: GetQueryString('DocumentId'),
        		REPORT_TYPE: type,
        		HIGH_POS: highPos,
        		AGENCY: agency,
        		MANAGER: manager,
        		PURPOSE: purpose,
        		PRIORITY: priority,
        		FILE: file,
        		NOTES: notes
            };
        
        data.form = formData;
        
        $.ajax({
    		type : 'POST',
    		url : 'CTSC?C=CreateTransferMemo',
    		data : JSON.stringify(data),
    		dataType : 'json',
    		encode : true,
    		contentType : 'application/json; charset=utf-8',
    		beforeSend: function(){
    			        $('#loadingDev').show();
    			    },
    			    complete: function(){
    			        $('#loadingDev').hide();
    			    },
    			    success: function(data){
    			    	debugger;
    		        	if(data != null){
    	        		Alert(resources_TransferMemoCreatedDone);
    	        		window.parent.CloseDialog();    
    	        		window.parent.RefreshViewer(data.ItemId, data.Id);
    	        	}else{
    	        		Alert(fixedError);
    	        	}

    			    }
        });   
	}else{
		
		 Alert(resources_FillMandatoryFields);
	}
	
}

function Clear() {
	debugger;
    
    $('#TarnsferMemoTypeInput').val(null).trigger('change');
    $('#HighPosInput').val(null).trigger('change');
    $('#AgencyInput').val(null).trigger('change');
    $('#ManagersInput').val(null).trigger('change');
    $('#PurposeInput').val(null).trigger('change');
    $('#PriorityInput').val(null).trigger('change');
    $('#FileInput').val(null).trigger('change');
	$("#Notes").val('');
}

function fillSelect2(result){
	
	$("#TarnsferMemoTypeInput").select2({
        dir: 'rtl',
        data: result.TYPE
    });

	$("#HighPosInput").select2({
        dir: 'rtl',
        data: result.HIGHPOST
    });

	$("#AgencyInput").select2({
        dir: 'rtl',
        data: result.AGENCY
    });

	$("#ManagersInput").select2({
        dir: 'rtl',
        data: result.MANAGERS
    });

	$("#PurposeInput").select2({
        dir: 'rtl',
        data: result.PURPOSE
    });

	$("#PriorityInput").select2({
        dir: 'rtl',
        data: result.PRIORITY
    });

	debugger;
	var files = [];
	
	for(i = 0 ; i < result.FILES.length ; i++){
		
		var obj = result.FILES[i];
		var text = '';
		
		if(obj.IsFile == "true"){
						 
			files.push({id: obj.Id + '-' + obj.ItemId , text: obj.Name});
		}
	}
	

	$("#FileInput").select2({
        dir: 'rtl',
        data: files
    });

}
