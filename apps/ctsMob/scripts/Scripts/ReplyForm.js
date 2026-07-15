
var purposes = [];
$(document).ready(function () {
	var transferFromDept = decodeURI(GetQueryString('transferFromDept'));
	$("#labelTransferNote").text(resources_ReplyToPreviousStructure + ' [' + transferFromDept + ']?');
	$('form').find("input[type=text]").each(function(ev)
	{
		if(!$(this).val()) { $(this).attr("placeholder",resource_TransferNote);}
	});
	
	BuildForm();
});

function ReplyPreviousStructure(structureName) {
        var delegate;
//        if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
//            delegate = document.getElementById("DelegatedUserGtIdHidden").value;
//        } else {
            delegate = "";
//        }
        
        var delegateDept;
//        if (document.getElementById("DelegatedUserStcGtIdHidden").value != '') {
//        	delegateDept = document.getElementById("DelegatedUserStcGtIdHidden").value;
//        } else {
        	delegateDept = "";
//        }
        	
        $.ajax({
            url: 'CTSC?C=ReplyToStructure&token=' + document.getElementById("TokenHidden").value +
                '&transferId=' + transferId +
                '&instruction=' + encodeURI($("#txtTransferNote").val()) +
                '&delegatedUserGctId=' + delegate +
                '&delegatedDeptId=' + delegateDept +
                '&publicInstruction=false'
           ,async:false     
        }).then(function () {
        	parent.parent.navigateToPage('workspace',true, parent.parent.$("#categoryList").val() ,true,false);
        });
}

function BuildForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetReplyes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            purposes.push({ id: puporse, text: puporse });
        }
        
        FillCombo('replyTransfer',purposes);
    });
    
}
function FillCombo(name,dataList, defaultVal) {
    $('#' + name).select2({
    	data: dataList,
    	dir: 'rtl'
    });
    if(defaultVal){
    	$('#' + name).val(defaultVal);
    	$('#' + name).trigger('change.select2');
    }
}

$("#replyTransfer").change(function() {

    var selectedText = $(this).find(':selected').text();    
    $("textarea#txtTransferNote").val(selectedText);

});
