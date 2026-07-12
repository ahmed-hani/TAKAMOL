$(document).ready(function () {
	if (GetQueryString('ViewMode') != 'true') {
		BuildMainMenu();
	}
	
	if(GetQueryString('consultantFolderDkey'))
	{
		// edit mode
		//$('#ConsultantId').prop( "disabled", true );
		$('#ConsultantId2').prop( "disabled", true );
		fillComment(GetQueryString('consultantFolderDkey'));
	}
	else
		{
		$('#divConsultantComment').hide();
		}
	//fillTransferTypeCombo();
});

function fillTransferTypeCombo()
{
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'gettransfertype',  
        async:false,
        type: 'POST',
        success: function(result){
        	debugger;
            var transferTypeLst = [];
            transferTypeLst.push({ id: '0', text: " ", selected: true });
            for (var transferType = 0; transferType < result.TransferTypeCombo.length ; transferType++) {
            	var creator = result.TransferTypeCombo[transferType].name;
//            	result.TransferTypeCombo[transferType].dkey
            	transferTypeLst.push({ id: creator, text: creator });
            	debugger;
            };
            
            $('#transferTypeSelect').select2({
            	data: transferTypeLst
            });
        }
    });
}

function fillComment(id) {
    var data = {
    		id: id
	    };
	    var postedData = JSON.stringify(data);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'consultantbyid',                       
        type: 'POST',
        data: JSON.parse(postedData),
        success: function(response){
        	console.log(response.Comment);
        	$("#Comment").val(response.Comment);
        }
    });
}

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMenu(document.getElementById('TokenHidden').value, 'ConsultantForm.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    } else {
        $('#tb_Actions').hide();
    }
}

function Save() {
	
	var data;
	var postedData;
	var url;
	var comment = $('#Comment').val();
	var transferType = $('#transferTypeSelect').val();
	/*if(transferType == '0')
	{
		transferType = "";
	}*/
	
	
	if(transferType != "")
	{
	
		if (GetQueryString('consultantFolderDkey')) 
		{
			// edit mode
			data = {
			        comment: comment,
			        consultantDkey: GetQueryString('consultantFolderDkey')
			};
			postedData = JSON.stringify(data);
			url = document.getElementById("ActionsUrlHidden").value + 'editconsultantcomment';
		}
		else
		{
			var consultantId = $('#ConsultantId').val();
			var consultantId2 = $('#ConsultantId2').val();
			
			if(consultantId2 == '0')
			{
				consultantId2 = "";
			}

			// insert mode
		    data = {
		    		consultantId: consultantId,
		    		consultantId2: consultantId2,
		    		comment: comment,
		    		transferType: transferType,
			        folderId: GetQueryString('DocumentId')
			};
			postedData = JSON.stringify(data);
			url = document.getElementById("ActionsUrlHidden").value + 'addconsultant';
		}
		
		 $.ajax({
		        url: url,                       
		        type: 'POST',
		        data: JSON.parse(postedData),
		        success: function(response){
		        	
		        	if(response.AddConsultantResult || response.EditConsultantResult)
		        	{
		        		window.parent.CloseDialog();
		        		var frame = window.parent.document.getElementById('ifr_ConsultantsTab');
		        		frame.src = frame.src;
		        	}
		        	else
		        	{
		        		Alert(resources_ConsultantAlreadyExist);
		        	}
		        	
		        }
		    });
	}
	else
	{
		Alert(resources_ConsultanTransferType);
	}
}

