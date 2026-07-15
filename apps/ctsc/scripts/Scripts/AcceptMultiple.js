$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ActionsUrlHidden").val('CTSC?C='); 
$('#form1').show();

var barCodes = '';

function runScript(e) {
    if (e.keyCode == 13) //enter key press
    {
    	var barcodeInp  = $("#barCodeInput").val();
    	var barcodeSpan = $("#barcodeIdSpan2").text();
    	var separator = '';
    	
    	if(barcodeInp != null && barcodeInp != '')
		{
    		if(barcodeSpan != '')
    			separator = ', ';
    		$("#barcodeIdSpan1").text(resources_Barcode + " : ");
    		$("#barcodeIdSpan2").text(barcodeSpan+separator+barcodeInp);
    		$("#barCodeInput").val("");
    		return false;
		}
    }
}

function Save() 
{
	var barcodeSpan = $("#barcodeIdSpan2").text();
	
    if ($('#barcodeIdSpan2').text() != '' && $('#barcodeIdSpan1').text() != '' ) 
    {
    	var ctsActiveUser = $("#ctsActiveUser").val();//ctsDepartment
    	var ctsMaxUserPrivacy = $("#ctsMaxUserPrivacy").val();//1
    	var ctsDepartment = $("#ctsDepartment").val();//1357
    	
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'updatemultiplebarcode'
                +'&ctsActiveUser='+ ctsActiveUser + '&ctsMaxUserPrivacy=' + ctsMaxUserPrivacy + '&ctsDepartment=' + ctsDepartment+"&barcodeSpan=" +barcodeSpan
        }).then(function (result) {
            window.parent.refreshGrid();
            window.parent.CloseDialog();
            Alert(resources_saveMultiBarcodes);
        });
    } 
    else 
    {
        Alert(resources_FillMandatoryFields);
    }
}