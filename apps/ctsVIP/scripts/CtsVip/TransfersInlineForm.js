var purposes = [];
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
var favoList = [];

$(document).ready(function () {
	$('#DelegatedUserGtIdHidden').val(GetQueryString('delegationGctId'));
	$('#DelegatedUserStcGtIdHidden').val(GetQueryString('delegationDeptId'));
	//JMS-- ctsVIP
	$("#appNameHidden").val(GetQueryString('appName'));
	//JMS-- ctsVIP
	
    $("#TransfersTabs").tabs();
    $('.tab-container ').show();   
    $('#TransferContainer').show();
    $('#FavoriteContainer').hide();
    $('#AttachmentContainer').hide();
    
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
    $('#Li_Favorite').click(function () {
        $('#Li_Favorite').siblings().removeClass("active");
        $('#Li_Favorite').addClass("active");
        $('#FavoriteContainer').show();
        $('#TransferContainer').hide();
        $('#AttachmentContainer').hide();
    }); 
    $('#Li_Attachments').click(function () {
        $('#Li_Attachments').siblings().removeClass("active");
        $('#Li_Attachments').addClass("active");
        $('#AttachmentContainer').show();
        $('#TransferContainer').hide();
        $('#FavoriteContainer').hide();
        $('#tb_Actions').hide();
        $('#tb_GridActions').show();
        $('.purposeTransferClass').hide();
    }); 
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
    	 if(transferId != "")
    		 {
    	    	var getTransferUrl = document.getElementById("ActionsUrlHidden").value + 'GetTransferById&transferId='+transferId;

    	    $.ajax({
    	        type: "POST",
    	        url: getTransferUrl,
    	        dataType: "json",
    	        processData: true,
    	        success: function (retVal) {
    	        	date = retVal.BaseDocument.DueDate.replace(/-/g, "/");
    	        	correspPrivacyLevel = retVal.BaseDocument.PrivacyLevel;
    	        }
    		});
    		 }
    //bea - issue m109
    $('#Li_Attachments').hide();
    
});

function BuildForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
    	
        purposes.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
            	 puporse = result[i].TextAr;
            if (result[i].Value !== 29) {
                purposes.push({ id: result[i].Value, text: puporse });
            }
        }
        
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties&token=' + document.getElementById("TokenHidden").value
        }).then(function (result) {
        	priorities.push({ id: '0', text: " ", selected: true });
            for (var i = 0; i < result.length; i++) {
                var priority = result[i].Text;
                if($("#LanguageHidden").val().toUpperCase()=="AR")
                	priority = result[i].TextAr;
                priorities.push({ id: result[i].Value, text: priority });
            }
            
            $('#btnDeleteTransfer_0').val('${tr.Delete}');
            $('#InstructionImage_0').val('${tr.ThreePoints}');
            BuildTransferGrid();
            GetTransferAttachments();
        });
        
//        BuildFavoriteGrid();
        BuildFavoriteForm();
        
        
    });
}

function BuildTransferGrid() {
	//bea - PI >
	showGeneralMask();

//	var url = document.getElementById("ActionsUrlHidden").value;
//    if (GetQueryString('CategoryId') === '13') {
//        url += 'StructureContacts';
//    } else {
//        url += 'AddressBookAllInternalStructuresAndContacts';
//    }
//    url += '&token=' + document.getElementById("TokenHidden").value;
//    $.ajax({
//        url: url
//    }).then(function (result) {
//        transfersContacts.push({ id: '0', text: " ", selected: true });
//        // bea - issue m225 ->
//		var delegationGctId = GetQueryString('delegationGctId');
//		// bea - issue m225 <-
//        for (var i = 0; i < result.length ; i++) {
//            if(result[i].Disabled!="true"){
//            	// bea - issue m225
//            	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
//            	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
//            			&& result[i].Code != delegationGctId) {
//	                var name = result[i].FullName;
//	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
//	                    name = result[i].FullNameAr;
//	                }
//	                transfersContacts.push({ id: result[i].GctId, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
//	            }
//           }
//        }
        TransferRows.push({ index: 0, deleted: false });
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_0');
        FillPurposeCombo('purposeTransfer');
        FillPriorityCombo('priorityTransfer');
        FillContatsCombo(0);
        AddTransferEvents(0);
    	
        //bea - PI
        hideGeneralMask();
//    });
}

function FillPurposeCombo(name) {
    //$('#' + name).scombobox({
    //    data: purposes,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});

    $('#' + name).select2({
        data: purposes
    });
}

function FillPriorityCombo(name) {
	//$('#' + name).scombobox({
	//    data: purposes,
	//    beforeOpen: function () {
	//        ScomboboxRelativeToParent(this);
	//    }
	//});
	
	$('#' + name).select2({
		data: priorities
	});
	
	$('#' + name).select2("val", 3);
}

function FillContatsCombo(index) {
    //$('#cmbToTransfer_' + index).scombobox({
    //    data: transfersContacts,
    //    beforeOpen: function () {
    //        ScomboboxRelativeToParent(this);
    //    }
    //});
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
    	minimumInputLength: 3,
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
                  page: params.page || 1
                } // Query parameters will be ?search=[term]&page=[page]
                return query;
              },
            processResults: function (result) { // parse the results into the format expected by Select2.
                // since we are using custom formatting functions we do not need to alter the remote JSON data
//            	transfersContacts.push({ id: '0', text: " ", selected: true });
                // bea - issue m225 ->
            	transfersContacts = [];
        		var delegationGctId = GetQueryString('delegationGctId');
        		// bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                    	// bea - issue m225
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                transfersContacts.push({ id: result[i].GctId, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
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
        var rslt = retVal/*.GetFavoritesResult*/;
        favoList= retVal;
        $("#FavoriteTable tbody").html('');
        FavoritesSelectedIndexTable = [];
        for (var i = 0; i < rslt.length; i++) {
            var gctId = '';
            var name = '';
            if (rslt[i].GctId !== null && rslt[i].GctId !== undefined) {
                gctId = rslt[i].GctId;
                if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
                    name = rslt[i].FullNameAr;
                } else {
                    name = rslt[i].FullName;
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

function BuildFavoriteForm() {
	var url = document.getElementById("ActionsUrlHidden").value + "GetFavoritesVIP";
	var data = JSON.stringify({
		token: document.getElementById('TokenHidden').value
		
	});
	CallWebMethod(url, data, function (retVal) {
		var rslt = retVal;
        favoList= retVal;
		$("#VIPFavoriteTable tbody").html('');
		FavoritesSelectedIndexTable = [];
		favList = [];
		var htmlVar = '';
		for (var i = 0; i < rslt.length; i++) {
			
			if(favList.contains(rslt[i].GctId))
				continue;
			else
				favList.push(rslt[i].GctId);
			
			var gctId = '';
			var name = '';
			if (rslt[i].GctId !== null && rslt[i].GctId !== undefined) {
				gctId = rslt[i].GctId;
				if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
					name = rslt[i].FullNameAr;
				} else {
					name = rslt[i].FullName;
				}
			} else {
				gctId = rslt[i].StructureGctId;
				if ($('#LanguageHidden').val().toLowerCase() === 'ar') {
					name = rslt[i].StructureNameAr;
				} else {
					name = rslt[i].StructureName;
				}
			}
			
			if(i%2 == 0)
			{
					htmlVar += '<tr id="trFavorite_' + i + '" class="UnderlineRow">'
							  +'<td width="3%"><input type="checkbox" id="checkVIPToFavorit_'+i+'"></td>'
		                      +'<td width="3%"><input type="checkbox"  id="checkVIPCcFavorit_'+i+'"></td>'
		                      +'<td width="44%"><label id="txtGctIdFavorite_' + i + '">' + name + '</label></td>';
			}
			else
			{
				htmlVar += '<td width="3%"><input type="checkbox" id="checkVIPToFavorit_'+i+'"></td>'
                +'<td width="3%"><input type="checkbox"  id="checkVIPCcFavorit_'+i+'"></td>'
                +'<td width="44%"><label id="txtGctIdFavorite_' + i + '">' + name + '</label></td></tr>';
			}
			
			if(i == rslt.length -1)
			{
				if(i%2 == 0)
				{
					htmlVar += '<td colspan="3"></td></tr>';
				}
			}
			
		}
//		alert(htmlVar);
//		htmlVar += '<tr id="trFavoriteInf" class="UnderlineRow"><td colspan="6">'
//			     + '<table><tr>'
//			     + '<td width="33%"><div class="purposeTransferClass"><label class="divPurposeClass"  resourceattribute="text">${tr.Purpose}</label>'
//			     + '<div class="divPurposeClass"><select id="purposeTransferInf" class="purposeTClass"></select></div></div></td>'
//			     + '<td width="33%"><div class="purposeTransferClass"><label class="divPurposeClass" resourceattribute="text">${tr.Priority}</label>'
//			     + '<div class="divPurposeClass"><select id="priorityTransferInf" class="purposeTClass"></select></div></div></td>'
//			     + '<td width="33%"><input type="text" class="input calendarPicker"  id="txtDueDateFavorite_' + i + '" value="" /></td>'
//			     + '</tr></table>'
//			     + '</td></tr>';
		
		$('#VIPFavoriteTable tbody').append(htmlVar);
		
		FillPurposeCombo('purposeTransferInf');
		$('#priorityTransferInf').select2({
			data: priorities
		});
		/*default VIP date Value*/
		var userId= $('#TokenHidden').val();
        if(isHijriSelectedForUser(userId)){
            $('#txtDueDateFavoriteInf').val(getHijriTodayDate());
        }
        else{
		//skl - issue m490 <-
        	$('#txtDueDateFavoriteInf').val(getTodaysDate());//bea
        }//skl - issue m490
	}, function (fail) {
		
	});
}

function InitializeDatePickers() 
{
    InitializeDatePicker(calendarType, calendarLanguage, 1, date);
}

function BuildRow(currentRow) {
    if ((x === 0) || parseInt(currentRow) === x) {
        x++;
        var y = x;
        TransferRows.push({ index: x, deleted: false });
        $('#TransferTable tbody').append('<tr id="trTransfer_' + y + '" class="UnderlineRow"><td><select id="cmbToTransfer_' + y + '" class="cmbToTransfer"></select></td><td><select id="cmbPurposeTransfer_' + y + '"></select></td><td><input type="text" class="input calendarPicker"  id="txtDueDateTransfer_' + y + '" value="" /></td><td><input type="text" id="txtInstructionTransfer_' + y + '" value="" /><td><i class="icon-more" id="InstructionImage_' + y + '" onclick="OpenInstructions(this.id);"></i></td></td><td><input type="checkbox" id="choPublicInstructionTransfer_' + y + '" checked="checked" value="" /></td><td><input type="checkbox" id="choCcedTransfer_' + y + '" value="" /></td><td><i id="btnDeleteTransfer_' + y + '" class="icon icon-delete" onclick="DeleteRow(this.id);"></i></td></tr><input type="hidden"  id="cmbIsContact_' + y + '" /><input type="hidden"  id="cmbForGrouping_' + y + '" />');
        InitializeDatePickers();
        FillPurposeCombo('cmbPurposeTransfer_' + y);
        FillContatsCombo(y);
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
        if ($(this).find(":selected").val() !== '' && $(this).find(":selected").val() !== '0') {
            BuildRow(index);
        }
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
}

function HasRows() {
    if (FavoritesSelectedIndexTable.length > 0) {
        return true;
    } else {
        if (TransferRows.length > 0) {
            for (var i = 0; i < TransferRows.length - 1; i++) {
                if (TransferRows[i].deleted === false) {
                    return true;
                }
            }
        }
    }
    return false;
}
function HasRowsFav() {
	var favRowsVar = false;
    for (var j = 0; j < favoList.length; j++) 
	{
    	if ($('#checkVIPToFavorit_'+j).prop('checked') || $('#checkVIPCcFavorit_'+j).prop('checked'))
    	{
    		favRowsVar = true;
    	}
    	
	}
	return favRowsVar;
}
function ValidFavForm()
{
    Store = [];
    var index = 0;
    IsDuplicated = false;
    DuplicatedNames = [];
    var i;
    
    for (var j = 0; j < favoList.length; j++) 
	{
    	if ($('#checkVIPToFavorit_'+j).prop('checked') || $('#checkVIPCcFavorit_'+j).prop('checked'))
    	{
            if ($('#txtDueDateFavoriteInf').val() !== '' 
             && $('#purposeTransferInf').find(":selected").val() !== '' 
             && $('#purposeTransferInf').find(":selected").val() !== '0'
        	 && $('#priorityTransferInf').find(":selected").val() !== '' 
             && $('#priorityTransferInf').find(":selected").val() !== '0') 
            {
              Store.push({ ToGctId: favoList[j].GctId 
              	       , DueDate: $('#txtDueDateFavoriteInf').val()
              	       , PurposeId: $('#purposeTransferInf').find(":selected").val()
              	       , Instruction: $('#txtInstructionTransferInf').val()
              	       , PublicInstruction: $('#checkVIPToFavorit_'+j).prop('checked')
              	       , CCed: $('#checkVIPCcFavorit_'+j).prop('checked')
              	       , IsContact:false
              	       , ForGrouping : ''
              	       , PriorityId: $('#priorityTransferInf').find(":selected").val() });
            }
            else 
            {
         	 if ($('#purposeTransferInf').find(":selected").val() == ''||$('#purposeTransferInf').find(":selected").val() == '0')
     		 {
         		 Alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
     		 }
         	 else if($('#priorityTransferInf').find(":selected").val() == ''||$('#priorityTransferInf').find(":selected").val() == '0')
     		 {
         		 Alert("${tr.pleasefillmandatoryfields} (${tr.Priority})");
     		 }
           	 else if($('#txtDueDateFavoriteInf').val()==='')
       		 {
           		 Alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
       		 }
         	 return false;
            }
    	}
	}
    return true;
}

function ValidForm() {
    Store = [];
    var index = 0;
    IsDuplicated = false;
    DuplicatedNames = [];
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
            
            if ($('#txtDueDateFavorite_' + index).val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '' && $('#cmbPurposeFavorite_' + index).find(":selected").val() !== '0') {
                Store.push({ ToGctId: $('#txtGctIdFavorite_' + index).val(), DueDate: $('#txtDueDateFavorite_' + index).val(), PurposeId: $('#cmbPurposeFavorite_' + index).find(":selected").val(), Instruction: $('#txtInstructionFavorite_' + index).val(), PublicInstruction: $('#choPublicInstructionFavorite_' + index).prop('checked'), CCed: $('#choCcedFavorite_' + index).prop('checked') , IsContact:isContactVal, ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val()  });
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
        for (i = 0; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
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
                    Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val(), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked'),IsContact:isContactVal , ForGrouping : $('#cmbForGrouping_' + index).val(), PriorityId: $('#priorityTransfer').val() });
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

function DoMultiTransfer(postedData) {
    var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithMovingFillingPlan';
    CallWebMethod(requestUrl, postedData, function (retVal) {
        window.parent.HideMask();
        if (retVal.MultiTransfersWithMovingFillingPlanResult == '') {
            window.parent.parent.RefreshTree();
            if (GetQueryString('FrameName') != '' && GetQueryString('FrameName') != undefined) {
                window.parent.parent.frames[GetQueryString('FrameName')].RebuildGrid();
            }
            //window.parent.CloseDialog();
            window.parent.parent.CloseDialog();
        } else {
            Alert(retVal.MultiTransfersWithMovingFillingPlanResult
                .replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
        }
    }, function (fail) {
        window.parent.HideMask();
        alert(fail);
    });

}
//aaa issue -> m240
function changeNodeCounterInDelegationTree() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
        // cache: false 
    }).then(function (contacts) {
        for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
             var delegatedId = contacts[contactsIndex].GctId;
             window.parent.parent.RefreshDelegationTree(delegatedId,$("#delegatedDeprtmentHidden").val());
        }
    });
}
// aaa issue m240 <-

function SendTransfers() {
	
    if (HasRows() === false && HasRowsFav() === false) {
        Alert("${tr.MustAddAtLeastOneTransfer}");
    } 
    else if ( HasRows() === true && ValidForm() === false ) {
//        Alert("${tr.pleasefillmandatoryfields}");
    } 
    else if (HasRowsFav() === true && ValidFavForm() === false ) {
//        Alert("${tr.pleasefillmandatoryfields}");
    } 
    else 
    {
        if (IsDuplicated === true) {
            Alert("${tr.Duplication}" + DuplicatedNames.toString() + ']');
        } else {
        var cced = true;
        var transfers = [];
        var receipientGctIds = [];
        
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
//            dueDate.setDate(dueDate.getDate() + 1);
            
            var priority = 1;
            if(Store[i].PriorityId != null)
            {
            	priority = Store[i].PriorityId;
            }
            transfers.push({
                CCed: Store[i].CCed,
                PublicComment: Store[i].PublicInstruction,
                Comments: Store[i].Instruction,
                TransferDueDate: dueDate.toMSJSON(),
                Purpose: Store[i].PurposeId,
                Priority: priority,
                RecipientGctId: Store[i].ToGctId,
                RecipientIsContact: Store[i].IsContact,
                RecipientIsGroup : Store[i].ForGrouping,
                //JSA
                correspPrivacyLevel: correspPrivacyLevel
            });
            if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                cced = false;
            }
        }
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
            postedData = JSON.stringify(data);
            if (cced) {
                Alert("${tr.MustAddAtLeastOneTransferNotCC}");
                return false;
            } else {
            	// aaa - issue m131, m200 ->
            	window.parent.ShowMask();
                var requestUrl = document.getElementById("ActionsUrlHidden").value + 'getnonconfidantialusers';
                $.ajax({
                    type: "POST",
                    url: requestUrl,
                    async: false,
                    data: {"data" : postedData },
                    processData: true,
                        success: function(retVal) {
                        window.parent.HideMask();
                            try
                            {
                                if(retVal.getnonconfidantialusersnames != "")
                                {
                                    //aaa: issue -> m242 
//                                 	window.parent.ShowConfirmation(resources_DeleteFolder, resources_TransferLowerPrivacyAlert +retVal.getnonconfidantialusersnames, function () {
                                    ShowConfirmation(resources_DeleteFolder, resources_TransferLowerPrivacyAlert +retVal.getnonconfidantialusersnames, function () {
                                    	//aaa: issue  m242 <-
                                    	var requestUrl2 = document.getElementById("ActionsUrlHidden").value + 'multitransferswithstringdocumentids';
                                        $.ajax({
                                                type: "POST",
                                                url: requestUrl2,
                                                async: false,
                                                data: {"data" : postedData },
                                                processData: true,
                                                    success: function(retVal) {
                                                    window.parent.HideMask();
//                                                        try
//                                                        {
//                                                          if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
//                                                          {
//                                                              Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
//                                                          }
                                                              
//                                                            if(window.parent.RefreshTree() != undefined)
//                                                            {
//                                                                window.parent.RefreshTree();
//                                                            
//                                                            }
//                                                        }
//                                                        catch(e)
//                                                        {
//                                                            if(window.parent.parent.RefreshTree() != undefined)
//                                                            {
//                                                                window.parent.parent.RefreshTree();
//                                                            }
//                                                        }
//                                                         window.parent.CloseDialog();
//                                                         window.parent.parent.CloseDialog();
                                            			 parent.CheckInButtonVIP_Click();
                                                         parent.CloseCorrespondencePage(this.parent);
                                                         parent.GetHomeParentWindow(window).RefreshCounterLabels();
                                                         parent.GetHomeParentWindow(window).GetGridData();
                                                         ReBuildGridInActiveTab();

                                                },
                                                    error: function(fail) {
                                                    window.parent.HideMask();
                                                    alert(fail);
                                                }
                                            });
	                                        // aaa: issue m240-> 
	                                        changeNodeCounterInDelegationTree();
	                                        //aaa: issue m240 <-
                                        }, function (){

                                        // alert('cancel')
                                        }, true);
                                    //Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                                }else{
                                    var requestUrl2 = document.getElementById("ActionsUrlHidden").value + 'multitransferswithstringdocumentids';
                                        $.ajax({
                                                type: "POST",
                                                url: requestUrl2,
                                                async: false,
                                                data: {"data" : postedData },
                                                processData: true,
                                                    success: function(retVal) {
                                                    window.parent.HideMask();
                                                        try
                                                        {
                                                            if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
                                                            {
                                                                Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                                                            }
                                                            
//                                                            if(window.parent.RefreshTree() != undefined)
//                                                            {
//                                                                window.parent.RefreshTree();
//                                                            }
                                                        }
                                                        catch(e)
                                                        {
//                                                            if(window.parent.parent.RefreshTree() != undefined)
//                                                            {
//                                                                window.parent.parent.RefreshTree();
//                                                            }
                                                        }
//                                                         window.parent.CloseDialog();
//                                                         window.parent.parent.CloseDialog();
                                                    	parent.CheckInButtonVIP_Click();
                                                        parent.CloseCorrespondencePage(this.parent);
                                                        parent.GetHomeParentWindow(window).RefreshCounterLabels();
                                                        parent.GetHomeParentWindow(window).GetGridData();
                                                        ReBuildGridInActiveTab();

                                                },
                                                    error: function(fail) {
                                                    window.parent.HideMask();
                                                    alert(fail);
                                                }
                                            });
                                        // aaa -> m240
                                        changeNodeCounterInDelegationTree();
                                        // aaa m240 <-
                                }
                                  
//                                if(window.parent.RefreshTree() != undefined)
//                                {
//                                    window.parent.RefreshTree();
//                                
//                                }
                            }
                            catch(e)
                            {
                                if(window.parent.parent.RefreshTree() != undefined)
                                {
                                    window.parent.parent.RefreshTree();
                                }
                            }
            	 //aaa - issue m131, m200 <-
            	/*issue 131
                window.parent.ShowMask();
                var requestUrl = document.getElementById("ActionsUrlHidden").value + 'MultiTransfersWithStringDocumentIds';
                $.ajax({
                    type: "POST",
                    url: requestUrl,
                    async: false,
                    data: {"data" : postedData },
//                    contentType: "application/json; charset=utf-8",
//                    dataType: "json",
                    processData: true,
                        success: function(retVal) {
                        window.parent.HideMask();
//                        if (retVal.MultiTransfersWithStringDocumentIdsResult === '') {
                        	try
                        	{
                        		//JSA
                        		if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
                        		{
                        			//2017-01-06_14-20-02 GNE
                        			Alert(resources_TransferLowerPrivacyAlert + ": " + retVal.MultiTransfersWithStringDocumentIdsResult)
                        		}
                                  
                        		if(window.parent.RefreshTree() != undefined)
                            	{
                            		window.parent.RefreshTree();
                            	
                            	}
                        	}
                        	catch(e)
                        	{
                        		if(window.parent.parent.RefreshTree() != undefined)
                            	{
                            		window.parent.parent.RefreshTree();
                            	}
                        	}
                        	 window.parent.CloseDialog();
                        	 window.parent.parent.CloseDialog();
                             window.parent.ReBuildGridInActiveTab();
//                        } else {
//                            Alert(retVal.MultiTransfersWithStringDocumentIdsResult);
//                        }
*/
                    },
                        error: function(fail) {
                        window.parent.HideMask();
                        alert(fail);
                    }
                });
            }

            return false;
        }

        data.token = document.getElementById("TokenHidden").value;
        data.delegateUserGctId = delegateUser;
        data.delegateStructureGctId = delegateStructure;
        data.document = document.getElementById("DocumentIdHidden").value;
        data.parentTransfer = document.getElementById("TransferIdHidden").value;
        data.transfers = transfers;
        postedData = JSON.stringify(data);
        if (cced) {
            Alert("${tr.MustAddAtLeastOneTransferNotCC}");
        } else {
            window.parent.ShowMask();
            var validationRequest = document.getElementById("ActionsUrlHidden").value + 'ValidateMultiTransferPossibility';
            var validationData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                documentId: document.getElementById("DocumentIdHidden").value,
                receiptientGctIds: receipientGctIds
            });
                CallWebMethod(validationRequest, validationData, function(retVal) {
                if (retVal.ValidateMultiTransferPossibilityResult === '') {
                    DoMultiTransfer(postedData);
                } else {
                    window.parent.HideMask();
                    var result = retVal.ValidateMultiTransferPossibilityResult;
                    if (result.indexOf('No_Structure_Receivers') > -1) {
                        Alert(result.replace('No_Structure_Receivers', resources_SelectedStructuresDontHaveStructureReceivers)
                                .replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences));
                    } else {
                        window.parent.ShowConfirmation(resources_Proceed, result.replace('No_Contacts_With_Selected_Confidentiality', resources_SelectedStructuresDontHaveContactsWithSelectedConfidentiality)
                                .replace('No_Access_To_Confedential_Correspondences', resources_SelectedContactsDontHaveAccessToConfidentialCorrespondences) + " " + resources_TransferConfirmation, function() {
                                     window.parent.ShowMask();
                                     DoMultiTransfer(postedData);
                                 }, null, true);
                    }
                }

                }, function() {
                Alert("${tr.CallFailed}");
            });
        }
    }
    }

}


function ReBuildGridInActiveTab() {
    if ($(".active").length > 0) {
        var id = $(".active").attr("id").replace("li_", "ifr_");
        if ($("#" + id + "").length > 0) {
            if (typeof ($("#" + id + "")[0].contentWindow.RebuildGrid) != "undefined") {
                $("#" + id + "")[0].contentWindow.RebuildGrid();
            }
        }
    }
}


function AddMultiple() {
	// mfd - PI
	showGeneralMask();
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
	var jsAddOn =  "apps/ctsVIP/scripts/CtsVip/AddressbookTreeTransfer.js";
    var url = showPage + 'Templates/AddressbookTreeTransfer.html&UseFM=yes&FrameName=DialogIframe&ShowContact=' + showContact +'&DelegatedUserGtIdHidden='+DelegatedUserGtIdHidden+'&DelegatedDeptIdHidden='+DelegatedDeptIdHidden+ '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true&DocumentCategoryId=' + GetQueryString("CategoryId", "") + '&isTransferMultipleForm=true&JSADDON='+jsAddOn+'&appName=ctsVIP';;
    OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, "${tr.AddressBook}", false, false);
}

function BuildGridMultiple(checked_ids, isDelegationSelection, Store) {

	var names = '';
    var ids = '';
    var r = '';
    var today = new Date();
    var dd = today.getDate();
    var mm = today.getMonth() + 1; //January is 0!
    var yyyy = today.getFullYear();

    if (dd < 10) {
        dd = '0' + dd
    }

    if (mm < 10) {
        mm = '0' + mm
    }
    today = dd + '/' + mm + '/' + yyyy;
    for (var i = 0; i < checked_ids.length; i++) {

        
        var currentObj = null;
        if (isDelegationSelection) {
            currentObj = $.grep(Store, function (e) { return e.GctId == checked_ids[i].split('_')[1]; });
        } else  
    	{
            currentObj = $.grep(Store, function (e) {
            	if(e.IsContact== "true")
	        	{ 
	        		 return e.GctId == checked_ids[i].split('_')[1]; 
	         	}else
	    		{
	    			return e.GctId == checked_ids[i];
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
        //$("#cmbToTransfer_" + id).scombobox('val', ids);
        
//        $("#cmbToTransfer_" + id).select2({
//            data: [{ id: ids, text: names   , isContact: sisContact , forGrouping : sforGrouping}]
//        });
        
//      $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
        var option = new Option(names, ids, true, true);
        $("#cmbToTransfer_" + id).append(option).trigger('change');
        
//        $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
        $("#txtDueDateTransfer_" + id).val(today);
        $("#cmbIsContact_" + id).val(currentObj[0].IsContact);
        $("#cmbForGrouping_" + id).val(currentObj[0].ForGrouping);
    }
}

/**
 * JMS
 * BuildTransferGridFrom favorite Grid
 * @param checked_ids
 * @param isDelegationSelection
 * @param Store
 */
function buildTransferGridFromFavorite(isDelegationSelection, selectedRows) {
	var names = '';
    var ids = '';
    var r = '';
    var today = new Date();
    var dd = today.getDate();
    var mm = today.getMonth() + 1; //January is 0!
    var yyyy = today.getFullYear();

    if (dd < 10) {
        dd = '0' + dd;
    }

    if (mm < 10) {
        mm = '0' + mm;
    }
    today = dd + '/' + mm + '/' + yyyy;
    for (var i = 0; i < selectedRows.length; i++) {
        ids = selectedRows[i].GCTID; //Store[SelectedIndex[i]].GctId;
        names = selectedRows[i].FULLNAME;
        var trId = $('#TransferTable tr:last').attr('id');
        var id = trId.split("_")[1];
        BuildRow(id);
        //$("#cmbToTransfer_" + id).scombobox('val', ids);
        
        var option = new Option(names, ids, true, true);
        $("#cmbToTransfer_" + id).append(option).trigger('change');
//        $("#cmbToTransfer_" + id).select2().val(ids).trigger("change");
        $("#txtDueDateTransfer_" + id).val(today);
        $("#cmbIsContact_" + id).val(selectedRows[i].ISCONTACT);
        $("#cmbForGrouping_" + id).val(selectedRows[i].FORGROUPING);
    }
}

function SetPurposeForAll() {
	var purposeTransfer = $("#purposeTransfer").select2().val();//.scombobox('val');
    if (TransferRows.length - 1 > 0) {
        for (i = 0; i < TransferRows.length - 1; i++) {
            index = TransferRows[i].index;
            if (TransferRows[i].deleted === false) {
            	 try {
                     $('#cmbPurposeTransfer_' + index).select2().val(purposeTransfer).trigger("change");
                 } catch (e) {

                 }
              //  $('#cmbPurposeTransfer_' + index).select2().val(purposeTransfer);//.scombobox('val', purposeTransfer);
                //if ($('#txtDueDateTransfer_' + index).val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '' && $('#cmbToTransfer_' + index).find(":selected").val() !== '0' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '' && $('#cmbPurposeTransfer_' + index).find(":selected").val() !== '0') {
                //    Store.push({ ToGctId: $('#cmbToTransfer_' + index).find(":selected").val(), DueDate: $('#txtDueDateTransfer_' + index).val(), PurposeId: $('#cmbPurposeTransfer_' + index).find(":selected").val(), Instruction: $('#txtInstructionTransfer_' + index).val(), PublicInstruction: $('#choPublicInstructionTransfer_' + index).prop('checked'), CCed: $('#choCcedTransfer_' + index).prop('checked') });
                //} else {
                //    return false;
                //}
            }
        }
    }
}

function OpenInstructions(id) {
    var index = id.split('_')[1];
    var url = showPage+'Templates/InstructionsForm.html&UseFM=yes&ContactId=' + $('#ContactGcIdHidden').val() + '&Multi=True&Index=' + index;
    window.OpenWindow('DialogIframe', 'DialogDiv', url, 350, 250, "${tr.ChooseInstruction}", false, false);
}


function SetInstruction(index, text) {
    $('#txtInstructionTransfer_' + index).val(text);
    BuildRow(index);
}


//daf
function AttachFile(){
	if(GetQueryString('DocumentId')=="")
		$('#DocumentIdHidden').val(GetQueryString('DocumentIds'));
	var url = showPage+ 'Templates/Capture.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&folderId=2S';
  OpenWindow('DialogIframe', 'DialogDiv', url, 700, 520, "", false, true);
}

//daf
function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'TranfersForm.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions');
}

//daf
function AttachTemplate(){
	if(GetQueryString('DocumentId')=="")
		$('#DocumentIdHidden').val(GetQueryString('DocumentIds'));
	var url = showPage + 'Templates/TemplatesForm.html&UseFM=yes&DocumentId=' + document.getElementById("DocumentIdHidden").value + '&documentCategory='+GetQueryString('DocumentCategoryId')+'&fromTransferForm=true';
  OpenWindow('DialogIframe', 'DialogDiv', url, 700, 520, "", false, true);
}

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
function GetTransferAttachments(){
	var postedData = '';
	transferId = GetQueryString("TransferIds");
	documentId = GetQueryString("DocumentIds");

	data = {
          token: document.getElementById('TokenHidden').value,
          documentId: documentId,
          currentAttachments: CurrentAttachmentsId
      };
  postedData = JSON.stringify(data);
	$.ajax({
      type: "POST",
      url: document.getElementById("ActionsUrlHidden").value + 'GetTransferAttachments',
      data:{"data" :postedData},
      dataType: "json",
      processData: true
  }).then(function (result) {
      $("#DisplaySearchResult").show();
      var columns = [];
      columns = GetColumns(result);
      if ($('#SearchDataTable tbody tr').length > 0) {
          var table = $('#SearchDataTable').DataTable();
          table.destroy();
          $('#SearchDataTable').empty();
      }
      BuildDataGrid(columns, result, "SearchDataTable");
      
  }).fail(function (xhr) {
      Alert("${tr.CallFailed}");
  });
}

function DeleteAttachment(){
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length != 1) {
		window.parent.ShowAlert('error', "${tr.Warning}", "${tr.SelectOnlyOneRow}");
	}
	else {
		var data = table.rows('.selected').data()[0];
		window.parent.ShowConfirmation("${tr.DeleteAttachment}", "${tr.DeleteAttachmentConfirmation}", function () { $.ajax({
          url: document.getElementById("ActionsUrlHidden").value + 'DeleteAttachement&token=' + document.getElementById("TokenHidden").value+'&attachementId=' + data.Id,
          cache: false
      }).then(function (data) {
//      	Alert("${tr.deletedSuccessfully}");
      	window.parent.parent.ShowAlert('error', "${tr.Info}",resources_SuccessfullyDeleted);
      	GetTransferAttachments();
      }).fail(function (xhr) {
          Alert("${tr.CallFailed}");
      });
		}, null, true);
		
	}
}
//skl - issue m490
function getHijriTodayDate()
{
    var dueDateGregorian = getTodaysDate(); //xml nodeValue from time element
    var array = new Array();
    array = dueDateGregorian.split('/');
    var getHijriDate = gregorianHijriConvert(array[0],array[1],array[2]);
    var hijriDueDateTransfer= getHijriDate.day+ "/" + getHijriDate.month+ "/" + getHijriDate.year;
    return hijriDueDateTransfer;
}

