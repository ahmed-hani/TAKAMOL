$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$('#ViewModeHidden').val(GetQueryString('ViewMode'));

$(document).ready(function () { 

	BuildGrid();
	
	$('#CheckAllReports').click(function(e){
	    var table= $(e.target).closest('table');
	    $('td input:checkbox',table).prop('checked',this.checked);
	});	

});



function EditMemo() {

	debugger;
	var selectedReports = [];
	
    $('#TransferMemoTable').find('input[type="checkbox"]:checked').each(function () {
       
    	selectedReports.push(this.value);
     });

    if (selectedReports.length == 1) {

    	window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage+'Templates/TransferMemoForm.html&UseFM=yes&DocumentId=' + GetQueryString('DocumentId') + '&TransferId=' + GetQueryString('TransferId')+'&id='+selectedReports[0], 650, 700, resources_EditTransferMemo, false, false, function () {
            BuildGrid();

        });
    } else {
        Alert(resources_SelectOnlyOneRow);
    }
}

function AddMemo() {

	var refNum = GetQueryString('ReferenceNumber');
	if(refNum == null || refNum == ''){
		Alert(resources_TransferMemoRegisterFirst);
	}else{
		
		window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage+'Templates/TransferMemoForm.html&UseFM=yes&DocumentId=' + GetQueryString('DocumentId') + '&TransferId=' + GetQueryString('TransferId'), 650, 700, resources_NewTransferMemo, false, false, function () {
			BuildGrid();
		});
	}
}

function DeletMemo() {
	

	var selectedReports = [];
	
    $('#TransferMemoTable').find('input[type="checkbox"]:checked').each(function () {
       
    	selectedReports.push(this.value);
     });
    if (selectedReports.length > 1){
    	
    	Alert(resources_SelectOnlyOneRow);
    	
    }else if (selectedReports.length > 0) {

		var data = {};
        
        data.DKEY = selectedReports[0];
        
        $.ajax({
    		type : 'POST',
    		url : 'CTSC?C=DeleteTransferMemo',
    		data : JSON.stringify(data),
    		dataType : 'json',
    		encode : true,
    		contentType : 'application/json; charset=utf-8'
        }).then(function (data) {
           
        	if(data != null){        		
        		BuildGrid();  
    		Alert(resources_TransferMemoDeleted);
        		window.parent.RefreshViewer(data.ItemId, data.Id);
        	}else{
        	
        		Alert(fixedError);
        	}
        });
    } else {
        Alert(resources_SelectOneRow);
    }
	
}

function BuildGrid() {
	
	debugger;
    var data = {
        token: $("#TokenHidden").val(),
        docId: GetQueryString("DocumentId")
    };
    $.ajax({ 
        url: document.getElementById("ActionsUrlHidden").value + 'GetTransferMemoReports',
        type: "POST",
        data: data,
        processData: true
    }).then(function (rsutlt) {
        var rslt = rsutlt;
        if (rslt == '' || rslt == null) {
            $("#TransferMemoTable").hide();
            $("#footerDiv").hide();
             $(".NoTransferMemoLabel").show(); 
            
        } else {
            $("#TransferMemoTable").show();
            $("#footerDiv").show();
            $(".NoTransferMemoLabel").hide();
            $("#TransferMemoTable tbody").html('');
            for (var i = 0; i < rslt.length; i++) {

            	
                    var tr = document.createElement("tr");
                    tr.id = 'trbody_' + i;
                    tr.className = "UnderlineRow";
                

                ///append check box to table
                var checkBoxTd = document.createElement("td");
                var checkBox = document.createElement("input");
                checkBox.type = 'checkbox';
                checkBox.id = i;
                checkBox.value = rslt[i].DKEY;
                checkBoxTd.appendChild(checkBox);
                tr.appendChild(checkBoxTd);
                
                CreateHiddenTd(tr, rslt[i].DKEY);
                CreateTd(tr, rslt[i].TYPE);
                CreateTd(tr, rslt[i].CREATED_DATE);
                CreateTd(tr, rslt[i].CREATEDBY);
                $("#TransferMemoTable tbody").append(tr);
            }
        }
    });
    }
    
