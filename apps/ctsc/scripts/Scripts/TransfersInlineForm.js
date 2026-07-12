var fromWhere = GetQueryString('fromWhere')!=null?GetQueryString('fromWhere'):"";
var purposes = [];
var directResponsible   = [];
var deliveryType = [];
var physicalRecipient = [];
var priorities = [];
var transfersContacts = [];
var TransferRows = [];
var FavoritesSelectedIndexTable = [];
var Store = [];
var x = 0;
var IsDuplicated = false;
var DuplicatedNames = [];
var transferId = "";
var documentId = "";
var CurrentAttachmentsId  = [];
var date;
var correspPrivacyLevel;
var serviceType;
var isRetransfer  = 0;
var priority =0;
var OriginalTransfer = 0;
var nonArchived =0;
$(document).ready(function () {
	 localStorage['refreshWindow']='false';
	$('#DelegatedUserGtIdHidden').val(GetQueryString('delegationGctId'));
	$('#DelegatedUserStcGtIdHidden').val(GetQueryString('delegationDeptId'));
	$("#IsElectronicHidden").val(GetQueryString('isElectronic')); 
    $("#TransfersTabs").tabs();
    $('.tab-container ').show();   
    $('#TransferContainer').show();
    $('#FavoriteContainer').hide();
    $('#AttachmentContainer').hide();
    if(GetQueryString('isRetransfer') == 1) isRetransfer =1;
    $('#Li_Transfer').click(function () {
        $('#Li_Transfer').siblings().removeClass("active");
        $('#Li_Transfer').addClass("active");
        $('#TransferContainer').show();
        $('#FavoriteContainer').hide();
        $('#AttachmentContainer').hide();
        $('#tb_Actions').show();
        $('#tb_GridActions').hide();
        $('.purposeTransferClass').show();
    });
//    $('#Li_Favorite').click(function () {
//        $('#Li_Favorite').siblings().removeClass("active");
//        $('#Li_Favorite').addClass("active");
//        $('#FavoriteContainer').show();
//        $('#TransferContainer').hide();
//        $('#AttachmentContainer').hide();
//    }); 
//    $('#Li_Attachments').click(function () {
//        $('#Li_Attachments').siblings().removeClass("active");
//        $('#Li_Attachments').addClass("active");
//        $('#AttachmentContainer').show();
//        $('#TransferContainer').hide();
//        $('#FavoriteContainer').hide();
//        $('#tb_Actions').hide();
//        $('#tb_GridActions').show();
//        $('.purposeTransferClass').hide();
//    }); 
    $("#TabbedForm").css("overflow","auto");
    BuildForm();
    HideMask();
    //$("#imgDownAdd").attr("src", $("#imgDownAdd").attr("src").replace("{StyleFolderName}", imagePath));

//    setTimeout(function () {
//
//        $("#cmbToTransfer_0").select2('open');
//
//    }, 1000);
    	transferId = GetQueryString("TransferIds");
    	documentId = GetQueryString("DocumentIds");
    	correspPrivacyLevel = GetQueryString("privacy");
    	serviceType=GetQueryString("serviceType");
    	priority=GetQueryString("priority");
    	
    //bea - issue m109
    $('#Li_Attachments').hide();
    $('#externalli').hide();
    var mode = GetQueryString('Mode');
    if(mode == 'Sent' && isRetransfer == 0)
    {
    	document.getElementById("choCcedTransfer_0").checked = true;
    	document.getElementById("choCcedTransfer_0").disabled= true;
    	$('#externalli').show();
    }
    
    var category = GetQueryString("DocumentCategoryId", "");
    if(mode == 'Sent' && isRetransfer == 1 && category == 'Outgoing')
    {
    	document.getElementById("externalcheck").checked = true;
    	document.getElementById("externalcheck").disabled= true;
    }
    NonArchivedAttachements();
});

function NonArchivedAttachements(){
	debugger; 
	$.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'GetNonArchived&documentId=' + documentId
	    }).then(function (result) {
	    	
	    	nonArchived=result;
	    });
 
}


function BuildForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
    	puporse=[];
        purposes.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	 puporse = result[i].TextAr;
            if (result[i].Value !== 29) {
                purposes.push({ id: result[i].Value, text: puporse });
            }
        }
        
        $('#btnDeleteTransfer_0').val('${tr.Delete}');
        $('#InstructionImage_0').val('${tr.ThreePoints}');
        BuildTransferGrid();

    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getremainingcombos',
        async: false
    }).then(function (resultComb) {
    	physicalRecipient = [];
    	deliveryType = [];
    	
        deliveryType.push({ id: '', text: " ", selected: true });
        for (var i = 0; i < resultComb.DeliveryTypes.length; i++) {
        	var delivery = resultComb.DeliveryTypes[i].Text;
        	if($("#LanguageHidden").val().toUpperCase()=="AR")
        		delivery = resultComb.DeliveryTypes[i].TextAr;
        	deliveryType.push({ id: resultComb.DeliveryTypes[i].Value, text: delivery });
        }
        
        /*physicalRecipient.push({ id: '', text: " ", selected: true });
        for (var i = 0; i < resultComb.PhysicalRecipients.length; i++) {
        	var recipient = resultComb.PhysicalRecipients[i].Text;
        	if($("#LanguageHidden").val().toUpperCase()=="AR")
        		recipient = resultComb.PhysicalRecipients[i].TextAr;
        	physicalRecipient.push({ id: resultComb.PhysicalRecipients[i].Value, text: recipient });
        }*/
    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
    	priorities = [];
//    	priorities.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var value = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	 value = result[i].TextAr;
            if(priority == result[i].Value)
        	{
            	 priorities.push({ id: result[i].Value, text: value,selected: true });
        	}
            else
        	{
            	priorities.push({ id: result[i].Value, text: value });
        	}
            
        }
        
        $('#btnDeleteTransfer_0').val('${tr.Delete}');
        $('#InstructionImage_0').val('${tr.ThreePoints}');
        BuildTransferGrid();
        
       
     });
}

function BuildTransferGrid() {
	//bea - PI >
	showGeneralMask();
 
	    TransferRows = [];
        TransferRows.push({ index: 0, deleted: false });
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_0');
        FillPriorityCombo('cmbPriorityTransfer_0');
         var checked = document.getElementById("externalcheck").checked;
        if(checked == false)
    	{
        	FillContatsCombo(0);
    	}
        else
    	{
        	FillExternalCombo(0)
    	}
        AddTransferEvents(0);
        FillRemainingCombos(0);
    	var userId= $('#TokenHidden').val();
        if(isHijriSelectedForUser(userId)){
            $('#txtDueDateTransfer_' + 0).val(getHijriTodayDate());
        }
        else{
		//skl - issue m490 <-
        	$('#txtDueDateTransfer_' + 0).val(getTodaysDate());//bea
        }
    	
        //bea - PI
        hideGeneralMask();
        setTimeout(function () { triggerChange = "true"; }, 500);
        
//    });
}

function FillPurposeCombo(name) {

    $('#' + name).select2({
        data: purposes
    });
    $('#' + name).select2("val", '51');
}

function FillPriorityCombo(name) {
//	alert(priority);
    $('#' + name).select2({
        data: priorities
    });
    

	  
    
}
 

function FillContatsCombo(index) {

    var transferIds = GetQueryString('TransferIds');

	var url = document.getElementById("ActionsUrlHidden").value;
    if (GetQueryString('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'AddressBookAllInternalStructuresAndContacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbToTransfer_' + index).select2({
        data: []
    });
    $('#cmbToTransfer_' + index).select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStruCont ,
        dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: url,
            params: { contentType: 'application/json; charset=utf-8' },
            dataType: 'json',
            type:'POST',
            delay: 250,
            data: function (params) {
                var query = {
                  search: params.term,
                  transferIds: transferIds  ,
                  page: params.page || 1
                } // Query parameters will be ?search=[term]&page=[page]
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
                // since we are using custom formatting functions we do not need to alter the remote JSON data
                // bea - issue m225 ->
            	transfersContacts = [];
        		var delegationGctId = GetQueryString('delegationGctId');
        		// bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true" && (result[i].PrivacyLevel == null || result[i].PrivacyLevel >= correspPrivacyLevel)){
                    	// bea - issue m225
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                var roleNumberr=result[i].roleNumber;
        	                if(result[i].ForGrouping=="true"){
        	                	roleNumberr=resources_Group;
        	                }
        	                transfersContacts.push({ id: result[i].GctId, text: name + " - " + roleNumberr   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping ,genericId:result[i].Id ,branchId:result[i].branch_id});
        	            }
                   }
                }
            	
                return { results: transfersContacts };
            },
//            error: function() {
//               alert("error fetching data"); 
//            },
            cache: true
        }
    });
    
    $('#cmbToTransfer_' + index).on("select2:selecting", function(e) { 
    	var indexx=e.target.id;
    	var indexxArray=indexx.split('_');
    	var forGroupingg=e.params.args.data.forGrouping;
    
    	if(forGroupingg=="true"){
    		
    		$('#choCcedTransfer_'+indexxArray[1]).prop('checked', true );
    		$('#choCcedTransfer_'+indexxArray[1]).prop('disabled', true );
    	
    		
    	}
    	});
}


function FillExternalCombo(index) {
	
    //$('#cmbToTransfer_' + index).scombobox({
    //    data: transfersContacts,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
    	sendingURL += 'externalorganizations';
    sendingURL += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
   
    
    $('#cmbToTransfer_' + index).select2({
        data: []
    });
    $('#cmbToTransfer_' + index).select2({
    	minimumInputLength: 2,
        placeholder: TransferSearchStruCont ,
        dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: sendingURL,
            params: { contentType: 'application/json; charset=utf-8' },
            dataType: 'json',
            type:'POST',
            delay: 250,
            data: function (params) {
                var query = {
                  search: params.term,
                  page: params.page || 1
                } // Query parameters will be ?search=[term]&page=[page]
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
                // since we are using custom formatting functions we do not need to alter the remote JSON data
//            	transfersContacts.push({ id: '0', text: " ", selected: true });
                // bea - issue m225 ->
            	transfersContacts = [];
        		// bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
        	                transfersContacts.push({ id: result[i].id, text: result[i].name  , isExternal: result[i].isExternal.toString()});
                }
                return { results: transfersContacts };
            },
//            error: function() {
//               alert("error fetching data"); 
//            },
            cache: true
        }
    });
}


function FillHiddenValues(index){
/*	alert(JSON.stringify(transfersContacts))
	$('#cmbIsContact_' + index).val();
	$('#cmbIsContact_' + index).val();*/

}

//function 

function BuildFavoriteGrid() {
    var url = document.getElementById("ActionsUrlHidden").value + "GetFavorites";
    var data = JSON.stringify({
        token: document.getElementById('TokenHidden').value

    });
    CallWebMethod(url, data, function (retVal) {
        var rslt = retVal.GetFavoritesResult;
        $("#FavoriteTable tbody").html('');
        FavoritesSelectedIndexTable = [];
        for (var i = 0; i < rslt.length; i++) {
            var gctId = '';
            var name = '';
            if (rslt[i].GctId !== null && rslt[i].GctId !== undefined) {
                gctId = rslt[i].GctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].FirstNameAr + ' ' + rslt[i].LastNameAr;
                } else {
                    name = rslt[i].FirstName + ' ' + rslt[i].LastName;
                }
            } else {
                gctId = rslt[i].StructureGctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].StructureNameAr;
                } else {
                    name = rslt[i].StructureName;
                }
            }

            $('#FavoriteTable tbody').append('<tr id="trFavorite_' + i + '" class="UnderlineRow"><td><input name="checkbox" type="checkbox" id="cho_' + i + '"></td><td class="body Hidden"><input type="text" class=""  id="txtGctIdFavorite_' + i + '" value="' + gctId + '" /></td><td class="body"><input type="text"    value="' + name + '" readonly/></td><td><input type="text" class="input calendarPicker"  id="txtDueDateFavorite_' + i + '" value="" /></td><td><select id="cmbPurposeFavorite_' + i + '"></select></td><td><input type="text" id="txtInstructionFavorite_' + i + '" value="" /></td><td><input type="checkbox" id="choPublicInstructionFavorite_' + i + '" value="" /></td><td><input type="checkbox" id="choCcedFavorite_' + i + '" value="" /></td></tr><input type="hidden"  id="cmbIsContact_' + i + '" /><input type="hidden"  id="cmbForGrouping_' + i + '" />');
            FillPurposeCombo('cmbPurposeFavorite_' + i);
        }
        InitializeDatePickers();
        AddFavoriteEvents();
    }, function (fail) {

    });
}

function InitializeDatePickers() 
{
    InitializeDatePicker(calendarType, calendarLanguage, 1, date);
}


function changeURl()
{
	var checked = document.getElementById("externalcheck").checked;
	  if(checked == false)
	  	{
	      	FillContatsCombo(x);
	  	}
	      else
	  	{
	      	FillExternalCombo(x)
	  	}

}

function BuildRow(currentRow) {

	var is_electronic= GetQueryString('isElectronic');
    
	if ((x === 0) || parseInt(currentRow) === x) {
        x++;
        var y = x;
        TransferRows.push({ index: x, deleted: false });
        var mode = GetQueryString('Mode');
        if(mode == 'Sent' && isRetransfer == 0)
        {
        	$('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow"><td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" disabled="disabled" checked="checked" /></td><td><input type="checkbox" id="choPhysicalPaper_' + y + '" value="" /></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><select id="cmbPriorityTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /></td><td><select id="cmbDeliveryType_' + y + '"></select></td><td><input type="text" id="txtAttachmentNb_' + y + '" value="" /></td><td><input type="text" id="txtFileNb_' + y + '" value="" /></td><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td><td><input type="hidden"  id="cmbIsContact_' + y + '" /></td><td><input type="hidden"  id="cmbForGrouping_' + y + '" /><input type="hidden"  id="cmbGenericId_' + y + '" /></td></tr>');
        }
        else
        {
        	$('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow"><td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" /></td><td><input type="checkbox" id="choPhysicalPaper_' + y + '" value="" /></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><select id="cmbPriorityTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /></td><td><select id="cmbDeliveryType_' + y + '"></select></td><td><input type="text" id="txtAttachmentNb_' + y + '" value="" /></td><td><input type="text" id="txtFileNb_' + y + '" value="" /></td><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td><td><input type="hidden"  id="cmbIsContact_' + y + '" /></td><td><input type="hidden"  id="cmbForGrouping_' + y + '" /><input type="hidden"  id="cmbGenericId_' + y + '" /></td></tr>');
        }
        
        if(is_electronic != "undefined"&& is_electronic =="true"){
 		   document.getElementById("choPhysicalPaper_" + y).checked = true;    		   
 	   }

        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_' + y);
        FillPriorityCombo('cmbPriorityTransfer_' + y);
        var checked = document.getElementById("externalcheck").checked;
        if(checked == false)
    	{
        	FillContatsCombo(y);
    	}
        else
    	{
        	FillExternalCombo(y)
    	}
        FillRemainingCombos(y);
        AddTransferEvents(y);
        FillHiddenValues(y);//MHA
        //skl - issue m490 ->
		var userId= $('#TokenHidden').val();
        if(isHijriSelectedForUser(userId)){
            $('#txtDueDateTransfer_' + y).val(getHijriTodayDate());
        }
        else{
		//skl - issue m490 <-
        	$('#txtDueDateTransfer_' + y).val(getTodaysDate());//bea
        }//skl - issue m490
    }
}

function DeleteRow(buttonID, CanBeDeleted) {
    if ($('#TransferTable tr:visible').length > 1) {
        var currentIndex = parseInt(buttonID.split('_')[1]);
        if (currentIndex !== x) {
            $('#trTransfer_' + currentIndex).hide();
            TransferRows[currentIndex].deleted = true;
        }
    }
}

function AddFavoriteEvents() {

    $('#FavoriteTable').find('tr').click(function () {
        if (isInArray(this.id.split('_')[1], FavoritesSelectedIndexTable)) {
            $(this).removeClass("active");
            var index = FavoritesSelectedIndexTable.indexOf(this.id.split('_')[1]);
            FavoritesSelectedIndexTable.splice(index, 1);
            $("#cho_" + this.id.split('_')[1]).prop("checked", false);
        }
        else {
            $(this).addClass("active");
            FavoritesSelectedIndexTable.push(this.id.split('_')[1]);
            $("#cho_" + this.id.split('_')[1]).prop("checked", true);
        }

        var totalchecked = $("#FavoriteTable tbody tr td input[name='checkbox']:checked").length;
        var totalcheckbox = $("#FavoriteTable tbody tr td input[name='checkbox']").length;
        if (totalcheckbox > totalchecked) {
            $("#CheckAllContact").prop("checked", false);
        }
        if (totalcheckbox === totalchecked) {
            $("#CheckAllContact").prop("checked", true);
        }
    });
    $("#CheckAllContact").click(function () {
        var totalchecked = $("#FavoriteTable tbody tr td input[name='checkbox']").length;
        if ($("#CheckAllContact").is(':checked')) {
            for (var i = 0; i < totalchecked; i++) {
                $("#cho_" + i).prop("checked", true);
                $("#trFavorite_" + i).addClass("active");
                if (isInArray(("cho_" + i).split('_')[1], FavoritesSelectedIndexTable)) {

                }
                else {
                    FavoritesSelectedIndexTable.push(("cho_" + i).split('_')[1]);
                }
            }
        }
        else {
            for (var i = 0; i < totalchecked; i++) {
                $("#cho_" + i).prop("checked", false);
                $("#trFavorite_" + i).removeClass("active");
                var index = FavoritesSelectedIndexTable.indexOf(("cho_" + i).split('_')[1]);
                FavoritesSelectedIndexTable.splice(index, 1);
            }
        }
    });
}
function FillRemainingCombos(index) {
//    FillDirectResponsible(index);
//    FillPhysicalRecipient(index);
    
    $('#cmbDeliveryType_' + index).select2({
        data: deliveryType
    });
	
}

function AddTransferEvents(index) {
	
    $("#cmbToTransfer_" + index).change(function () {
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0') {
            BuildRow(index);
        }
    });

    $("#txtDueDateTransfer_" + index).change(function () 
    		{
    	var gregorianDueDate = convertDates(calendarType, 'gregorian', $("#txtDueDateTransfer_" + index).val().split("/")[2], $("#txtDueDateTransfer_" + index).val().split("/")[1], $("#txtDueDateTransfer_" + index).val().split("/")[0]);
        var dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
    	if (dueDate.getTime() > new Date(date).getTime() && new Date(date).getTime() > new Date().getTime())
    	{
    		Alert("${tr.TransferDueDateLessThanDocumentDueDate} ( "+ date +" ) ");
    		$("#txtDueDateTransfer_" + index).val("");
    		return;
    	}
    	else
    	{
        BuildRow(index);
    	}// returnValues();
    });
    $("#cmbPurposeTransfer_" + index).change(function () {
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0' && triggerChange != "false") {
            BuildRow(index);
        }
    });
    $("#cmbDirectResponsible_" + index).change(function () {
    	if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '') {
    		BuildRow(index);
    	}
    });
    $("#cmbDeliveryType_" + index).change(function () {
    	if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '') {
    		BuildRow(index);
    	}
    });
    $("#cmbPhysicalRecipient_" + index).change(function () {
    	if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '') {
    		BuildRow(index);
    	}
    });
    $("#txtAttachmentNb_" + index).change(function () {
        BuildRow(index);
    });
    $("#txtFileNb_" + index).change(function () {
    	BuildRow(index);
    });
    $("#txtInstructionTransfer_" + index).change(function () {
    	BuildRow(index);
    });
    $("#choPublicInstructionTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#choCcedTransfer_" + index).change(function () {
        BuildRow(index);
    });
    $("#choPhysicalPaper_" + index).change(function () {
        BuildRow(index);
    });

}

function HasRows() {
    if (FavoritesSelectedIndexTable.length > 0) {
        return true;
    } else {
        if (TransferRows.length > 0) {
            for (var i = 0; TransferRows.length - 1; i++) {
                if (TransferRows[i].deleted === false) {
                    return true;
                }
            }
        }
    }
    return false;
}

function ValidForm() {
    Store = [];
    var index = 0;
    IsDuplicated = false;
    DuplicatedNames = [];
    var currentBranchId = "${se.branch_id}";
    
    var i;
    if (FavoritesSelectedIndexTable.length > 0) {
        for (i = 0; i < FavoritesSelectedIndexTable.length; i++) {
            index = FavoritesSelectedIndexTable[i];
            //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
            var isContactVal =$('#cmbIsContact_' + index).val();
            //if the user doesn't click on multiple transfer directly he choses from the dropdown
            if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
            {
            	isContactVal = $('#cmbToTransfer_'+ index).select2("data")[0].isContact;
            }
            
            var forGroupingVal = $('#cmbForGrouping_' + index).val();
            
            if(forGroupingVal == '' || forGroupingVal == undefined || forGroupingVal == 'undefined')
            {
            	forGroupingVal = $('#cmbToTransfer_'+ index).select2("data")[0].forGrouping;
            }
            
//            cmbDirectResponsible_0 cmbDeliveryType_0 cmbPhysicalRecipient_0 txtAttachmentNb_0 txtFileNb_0
            var toBranchId = $('#cmbToTransfer_'+ index).select2("data")[0].branchId;
        	
          
            if ($('#txtDueDateFavorite_' + index).val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '0') {
            	Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val()
					, DueDate: $('#txtDueDateTransfer_' + index).val()
					, PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val()
					, Instruction: $('#txtInstructionTransfer_' + index).val()
					, PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked')
					, CCed: $('#choCcedTransfer_' + index).prop('checked')
					,PhysicPaper: $('#choPhysicalPaper_' + index).prop('checked')
					,IsContact:isContactVal,isExternal:isExternalVal 
					, ForGrouping : forGroupingVal
					, OriginalTransfer:OriginalTransfer
					, PriorityId: $('#cmbPriorityTransfer_'+ index).find(":selected").val()
					, DirectResponsibleId: $('#cmbDirectResponsible_' + index).find(":selected").val() 
					, DeliveryTypeId: $('#cmbDeliveryType_' + index).find(":selected").val() 
					, PhysicalRecipientId: $('#cmbPhysicalRecipient_' + index).find(":selected").val()
					, AttachmentNb: $('#txtAttachmentNb_' + index).val()
					, FileNb: $('#txtFileNb_' + index).val() 
            		, genericId :$('#cmbToTransfer_' + index).select2("data")[0].genericId});
            } else {
            	
             	 if ($('#cmbToTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
               	 else if($('#txtDueDateTransfer_' + index).val()==='')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
               	 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
                return false;
            }
        }
    }
    if (TransferRows.length - 1 > 0) {
    	//bea - issue m514
    	for (i = 0; i < TransferRows.length - 1; i++) {
    
//    	for (i = 1; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
            	var toBranchId = $('#cmbToTransfer_'+ index).select2("data")[0].branchId;
            	var serviceArr=[20,201,202,203];
            	var checked = document.getElementById("externalcheck").checked;
            	debugger;
            	if(((toBranchId != null && toBranchId !=currentBranchId) && checked==false) && ( $.inArray(serviceType, serviceArr)!== -1||nonArchived>0))
        		{
            		OriginalTransfer = 1 ;
            		Alert(resources_send_original_documents + ' , ' +resources_receive_original);//resources_receive_original
//            		Alert(resources_receive_original);
            		
        		}
            	
            	
                if ($('#txtDueDateTransfer_' + index).val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '0' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '0') {
                    if (CheckIfContactExist($('#cmbToTransfer_' + index).find(":selected").val())) {
                        IsDuplicated = true;
                        DuplicatedNames.push($('#cmbToTransfer_' + index).find(":selected").text());
                    }
                    //Bug: unable to send a correspondence from user to a specific user
                    //The parameter:, IsContact : $('#cmbIsContact_' + index).val() was undefined so the fix is applied by retreiving the selected value by the below expression:
                    //IsContact:$('#cmbToTransfer_'+ index).select2("data")[0].isContact
                  
                    
                    //in case the user clicks on multiple transfer and choses a specific user belonging to a certain orginization
                    var isContactVal =$('#cmbIsContact_' + index).val();
                    //if the user doesn't click on multiple transfer directly he choses from the dropdown
                    if(isContactVal == '' || isContactVal == undefined || isContactVal == 'undefined')
                    {
                    	isContactVal = $('#cmbToTransfer_'+ index).select2("data")[0].isContact;
                    }
                    
                    var forGroupingVal = $('#cmbForGrouping_' + index).val();
                    
                    if(forGroupingVal == '' || forGroupingVal == undefined || forGroupingVal == 'undefined')
                    {
                    	forGroupingVal = $('#cmbToTransfer_'+ index).select2("data")[0].forGrouping;
                    }
                    
                    var isExternal =$('#cmbIsContact_' + index).val();
                    if(isExternal == '' || isExternal == undefined || isExternal == 'undefined')
                	{
                    	var isExternalVal =$('#cmbToTransfer_' + index).select2("data")[0].isExternal;
                    	if($('#cmbToTransfer_' + index).select2("data")[0].isExternal != null)
                    	{
                    		isExternalVal = $('#cmbToTransfer_' + index).select2("data")[0].isExternal;
                    	}
                    	else
                		{
                    		isExternalVal = 0
                		}
                	}
                    
                    
                    var genericGrid = $('#cmbGenericId_' + index).val();
                    //if the user doesn't click on multiple transfer directly he choses from the dropdown
                    if(genericGrid == '' || genericGrid == undefined || genericGrid == 'undefined')
                    {
                    	genericGrid = $('#cmbToTransfer_'+ index).select2("data")[0].genericId;
                    }
                    
                    
                    
                    Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val()
            			, DueDate: $('#txtDueDateTransfer_' + index).val()
            			, PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val()
            			, Instruction: $('#txtInstructionTransfer_' + index).val()
            			, PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked')
            			, CCed: $('#choCcedTransfer_' + index).prop('checked')
            			,PhysicPaper: $('#choPhysicalPaper_' + index).prop('checked')
            			,IsContact:isContactVal
            			,isExternal:isExternalVal 
            			, ForGrouping : forGroupingVal
            			, OriginalTransfer:OriginalTransfer
            			, PriorityId: $('#cmbPriorityTransfer_'+ index).find(":selected").val()
            			, DirectResponsibleId: $('#cmbDirectResponsible_' + index).find(":selected").val() 
            			, DeliveryTypeId: $('#cmbDeliveryType_' + index).find(":selected").val() 
            			, PhysicalRecipientId: $('#cmbPhysicalRecipient_' + index).find(":selected").val()
            			, AttachmentNb: $('#txtAttachmentNb_' + index).val()
            			, FileNb: $('#txtFileNb_' + index).val()
            			, genericId :genericGrid});
                } else {
               	 if ($('#cmbToTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
               	 else if($('#txtDueDateTransfer_' + index).val()==='')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
               	 else if($('#cmbPurposeTransfer_' + index).find(":selected").val()==='0')
               		 Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
                    return false;
                }
            }
        }
    }
    return true;
    }

function CheckIfContactExist(gctId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].ToGctId === gctId) {
    return true;
}
    }
    return false;
}

 

function SendTransfers() {
	alert(1)
	var AdvSearchPriv = GetQueryString('AdvSearchPriv')!=null?GetQueryString('AdvSearchPriv'):"";
    if (HasRows() === false) {
        Alert("${tr.MustAddAtLeastOneTransfer}");
    } else if (ValidForm() === false) {
//        Alert("${tr.pleasefillmandatoryfields}");
    } else {
        if (IsDuplicated === true) {
            Alert("${tr.Duplication}" + DuplicatedNames.toString() + ']');
        } else {
        var mode = GetQueryString('Mode');
        var commendStg  = 'multitransferswithstringdocumentids';
        if(mode == 'Sent')
        {
        	commendStg = 'multitransferswithstringdocsent';
        } 
        var cced = true;
        var transfers = [];
        var receipientGctIds = [];
        var toCounter = 0;
        var ccCounter = 0;
        for (var i = 0; i < Store.length; i++) {
            var gregorianDueDate = null;
            var dueDate = null;
            try {
                gregorianDueDate = convertDates(calendarType, 'gregorian', Store[i].DueDate.split("/")[2], Store[i].DueDate.split("/")[1], Store[i].DueDate.split("/")[0]);
                dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
            } catch (e) {
                Alert("${tr.InvalidDateFormat}");
                return false;
            }
            receipientGctIds.push(Store[i].ToGctId);
            dueDate.setDate(dueDate.getDate() + 1);
            
            var priority = 1;
            if(Store[i].PriorityId != null)
            {
            	priority = Store[i].PriorityId;
            }
            
//            , DirectResponsibleId: $('#cmbDirectResponsible_' + index).find(":selected").val() 
//            , DeliveryTypeId: $('#cmbDeliveryType_' + index).find(":selected").val() 
//            , PhysicalRecipientId: $('#cmbPhysicalRecipient_' + index).find(":selected").val()
//            , AttachmentNb: $('#txtAttachmentNb_' + index).val()
//            , FileNb: $('#txtFileNb_' + index).val()
            if(correspPrivacyLevel == null || correspPrivacyLevel == "")
            	correspPrivacyLevel = 1;
            if(Store[i].isExternal == 1)//isExternal
        	{
            	 transfers.push({
                     CCed: Store[i].CCed,
                     PhysicPaper: Store[i].PhysicPaper,
                     PublicComment: Store[i].PublicInstruction,
                     Comments: Store[i].Instruction,
                     TransferDueDate: dueDate.toMSJSON(),
                     Purpose: Store[i].PurposeId,
                     Priority: priority,
                     RecipientGctId: Store[i].ToGctId,
                     RecipientIsContact: Store[i].IsContact,
                     RecipientIsGroup : Store[i].ForGrouping,
                     OriginalTransfer:OriginalTransfer,
                     DirectResponsibleId: Store[i].DirectResponsibleId,
                     DeliveryTypeId: Store[i].DeliveryTypeId,
                     PhysicalRecipientId: Store[i].PhysicalRecipientId,
                     AttachmentNb: Store[i].AttachmentNb,
                     FileNb: Store[i].FileNb,
                     //JSA
                     isExternal :"true",
                 	// CCed : "true",
                     correspPrivacyLevel: correspPrivacyLevel
                 });
        	}
            else
        	{
            	 transfers.push({
                     CCed: Store[i].CCed,
                     PhysicPaper: Store[i].PhysicPaper,
                     PublicComment: Store[i].PublicInstruction,
                     Comments: Store[i].Instruction,
                     TransferDueDate: dueDate.toMSJSON(),
                     Purpose: Store[i].PurposeId,
                     Priority: priority,
                     RecipientGctId: Store[i].ToGctId,
                     RecipientIsContact: Store[i].IsContact,
                     RecipientIsGroup : Store[i].ForGrouping,
                     OriginalTransfer:OriginalTransfer,
                     DirectResponsibleId: Store[i].DirectResponsibleId,
                     DeliveryTypeId: Store[i].DeliveryTypeId,
                     PhysicalRecipientId: Store[i].PhysicalRecipientId,
                     AttachmentNb: Store[i].AttachmentNb,
                     FileNb: Store[i].FileNb,
                     //JSA
                     correspPrivacyLevel: correspPrivacyLevel,
                     genericId:Store[i].genericId
                 });
        	}
            
            if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                cced = false;
            }
            if (Store[i].CCed !== true)
            {
            	toCounter = toCounter+1;
            }
            
        }
        
        if(toCounter > 1)
        {
            Alert(resources_oneToOnly);
            return false;
        }
        
        if(mode !== 'Sent' || (mode == 'Sent' && isRetransfer == 1))
        {
        	if(toCounter == 0)
            {
                Alert(resources_MustAddAtLeastOneTransferNotCC);
                return false;
            }
        } 
        
        
    	ShowMask();
    	$('#SendLi').css("display","none");
    	$('#AddMultipleLi').css("display","none");
    	$('#closedialogId').css("display","none");
    	
        var delegateUser;
        if (document.getElementById("DelegatedUserGtIdHidden").value !== '') {
            delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
        } else {
            delegateUser = "";
        }
        var delegateStructure;
        if (document.getElementById("DelegatedUserStcGtIdHidden").value !== '') {
            delegateStructure = document.getElementById("DelegatedUserStcGtIdHidden").value;
        } else {
            delegateStructure = "";
        }
        var data = {};
        var postedData;
        if (GetQueryString('TransferIds', "") !== "") {

            var transferIds = GetQueryString('TransferIds');
            var documentIds = GetQueryString('DocumentIds');
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentIds;
            data.parentTransfer = transferIds;
            data.transfers = transfers;
            if(AdvSearchPriv== "2")
            data.advSearchPriv = AdvSearchPriv;
            data.fromWhere = fromWhere;
            data.transferAsCopy = GetQueryString('TransferAsCopy');
            
            if(mode == 'Sent' && isRetransfer == 1)
            {
            	data.isRetransfer = 1;
            }
            else
            {
            	data.isRetransfer = 0;
            }
            postedData = JSON.stringify(data);
            var mode = GetQueryString('Mode');
            var validCC = true;
            
            if(cced)
            {
            	if( mode == 'Sent')
            	{
            		if(isRetransfer == 1)
            		{
            			validCC = false;
            		}
            	}
            	else
            	{
            		validCC = false;
            	}
            }
            
            debugger;
            var requestUrl2 = document.getElementById("ActionsUrlHidden").value + commendStg;
                $.ajax({
                        type: "POST",
                        url: requestUrl2,
                        async: true,
                        data: {"data" : postedData },
                        processData: true,
                            success: function(retVal) {

                            	if(retVal.MultiTransfersWithStringDocumentIdsResult != "" && commendStg == 'multitransferswithstringdocumentids')
                                {
                            		HideMask();
                            		window.parent.CloseDialog();
                            		window.parent.ShowAlert('error', "${tr.Warning}", "${tr.AnErrorHasOccured}");
                                }
                            	else
                            	{
                            		HideMask();
                                    try
                                    {
                                        if(window.parent.RefreshTree() != undefined)
                                        {
                                            window.parent.RefreshTree();
                                        }
                                    }
                                    catch(e)
                                    {
                                    	try
                                        {
	                                        if(window.parent.parent.RefreshTree() != undefined)
	                                        {
	                                            window.parent.parent.RefreshTree();
	                                        }
                                        }
                                    	catch(e)
                                    	{
                                    	}
                                    }
                                    localStorage['refreshWindow']='true';
                                     window.parent.CloseDialog();
                                     window.parent.parent.CloseDialog();
                                     
                                    /* if(window.parent.GetQueryString("FrameName")!=undefined){
                                       	var activeFrame = window.parent.GetQueryString("FrameName");
                                      	window.top.frames[activeFrame].refreshGrid();
                                      }else{
                                          window.parent.ReBuildGridInActiveTab();
                                      }*/
                            	}
                        },
                            error: function(fail) {
                            window.parent.HideMask();
                            alert(fail);
                        }
                    });
                // aaa -> m240
                 // aaa m240 <-
        

            return false;
        }

        data.token = document.getElementById("TokenHidden").value;
        data.delegateUserGctId = delegateUser;
        data.delegateStructureGctId = delegateStructure;
        data.document = document.getElementById("DocumentIdHidden").value;
        data.parentTransfer = document.getElementById("TransferIdHidden").value;
        data.transfers = transfers;
        data.fromWhere  = fromWhere;
        postedData = JSON.stringify(data);
    }
    }

}

function AddGroup() {
	
    var url = showPage + 'Group.html&UseFM=yes&FrameName=' + window.name ;
    OpenWindow('DialogIframe2', 'DialogDiv2', url, 750, 520, "${tr.ManageGroups}", false, false);
}


function AddMultiple() {
	// mfd - PI
    OpenAddressBook("${tr.TransferToAddressBook}", true, true, false, true, 'TransferToNameHidden', 'TransferToHidden', '', '', false);
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + documentId + '&transferId=' + transferId + '&fromWhere=multipleTransfer'
    }).then(function () {
    }).fail(function () {
    });
}

function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) 
{
	var DelegatedUserGtIdHidden   = "";
	var DelegatedDeptIdHidden = "";
	if($('#DelegatedUserGtIdHidden').val() != "")
	{
		DelegatedUserGtIdHidden   = $('#DelegatedUserGtIdHidden').val();
		DelegatedDeptIdHidden = $('#DelegatedDeptIdHidden').val();
	}
	
    var url = showPage + 'Templates/AddressbookTreeTransfer.html&UseFM=yes&FrameName=' + window.name + '&ShowContact=' + showContact +'&DelegatedUserGtIdHidden='+DelegatedUserGtIdHidden+'&DelegatedDeptIdHidden='+DelegatedDeptIdHidden+ '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true&DocumentCategoryId=' + GetQueryString("CategoryId", "") + '&isTransferMultipleForm=true&privacy='+correspPrivacyLevel;
    OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, "${tr.AddressBook}", false, false);
}

function BuildGridMultiple(checked_ids, isDelegationSelection, Store) {
	var names = '';
    var ids = '';
    var r = '';
    var currDate = '';
    var userId= $('#TokenHidden').val();

    if(isHijriSelectedForUser(userId)){
    	currDate = getHijriTodayDate();
    }else{
    	currDate = getTodaysDate();
    }
    
    for (var i = 0; i < checked_ids.length; i++) {

        
        var currentObj = null;
        if (isDelegationSelection) {
            currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i]; });
        } else  
    	{
            currentObj = $.grep(Store, function (e) {
            	if(e.IsContact== "true")
	        	{ 
	        		 return e.Id == checked_ids[i]; 
	         	}else
	    		{
	    			return e.Id == checked_ids[i];
	    		}  
    	    });
        }
        ids = currentObj[0].GctId; //Store[SelectedIndex[i]].GctId;
        names = currentObj[0].Name;
        sisContact= currentObj[0].IsContact;
        sforGrouping= currentObj[0].ForGrouping;
        var trId = $('#TransferTable tr:last').attr('id');
        var id = trId.split("_")[1];
        BuildRow(id);
        var option = new Option(names, ids, true, true);
        $("#cmbToTransfer_" + id).append(option).trigger('change');    	
        $("#txtDueDateTransfer_" + id).val(currDate);
        $("#cmbIsContact_" + id).val(currentObj[0].IsContact);
        $("#cmbForGrouping_" + id).val(currentObj[0].ForGrouping);
        $("#cmbGenericId_" + id).val(currentObj[0].genericId);
    }
}

/**
 * JMS
 * BuildTransferGridFrom favorite Grid
 * @param checked_ids
 * @param isDelegationSelection
 * @param Store
 */
 
 
function OpenInstructions(id) {
    var index = id.split('_')[1];
    var url = showPage+'Templates/InstructionsForm.html&UseFM=yes&ContactId=' + $('#ContactGcIdHidden').val() + '&Multi=True&Index=' + index;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 350, 250, "${tr.ChooseInstruction}", false, false);
}


 

//daf
 
//daf
function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'TranfersForm.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions');
}

//daf
 
//daf
function GetColumns() {
  var columns = [];
  columns.push({
      "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
      "data": '',
      "type": "text",
      "searchable": false,
      "visible": true
  });

  columns.push({
      "title": '<img />',
      "data": '',
      "type": "text",
      "searchable": false,
      "visible": false
  });

  columns.push({
      "title": "${tr.Name}",
      "data": 'Name',
      "type": "text",
      "searchable": true,
      "visible": true
  });
  columns.push({
  	"title": "${tr.ReferenceNumber}",
  	"data": 'referenceNumber',
  	"type": "text",
  	"searchable": true,
  	"visible": true
  });
  columns.push({
  	"title": "${tr.Type}",
  	"data": 'attachmentType',
  	"type": "text",
  	"searchable": true,
  	"visible": true
  });

  return columns;
}

//daf
 
 //skl - issue m490
function getHijriTodayDate()
{
	var date = new Date();
    var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
    var currentHijriStr = res.split("/")[0] + "/" + res.split("/")[1] + "/" + res.split("/")[2];
	
    return currentHijriStr;
}

