var transfersContacts = [];
var transfersContactsCC = [];
var purposes = [];
var priorities = [];
var Store = [];
var DuplicatedNames = [];
var IsDuplicated = false;
var date = null;
var correspPrivacyLevel;
var calendarLanguage = $("#LanguageHidden").val().toLowerCase();
var userId= $('#TokenHidden').val();

$(document).ready(function () {
	calendarType = "gregorian";
	BuildForm();
	//InitializeDatePickers();
	debugger;
    var getTransferUrl = "CTSC?C=GetTransferById&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+documentCatgeory;
    $.ajax({
        type: "POST",
        url: getTransferUrl,
        dataType: "json",
        processData: true,
        async : false,
        success: function (retVal) {
        	debugger;

        	var arr = retVal[0];
        	var accepted = 0;
        	for(i = 0 ; i < arr.length ; i++){
        		var obj = arr[i];
        		for (var key in obj)
        		{
        			if(key == 'FOLDER_DUE_DATE')
        				 date = obj.FOLDER_DUE_DATE;
        			
        			if(key == 'ACCEPTED')
        				accepted = obj.ACCEPTED;
        		}
        	}

            if(date!=""){
                date = date.replace(/-/g, "/");
                date = date.split(" ")[0];
            }

            if(accepted == null || accepted == 0){
            	AcceptTransferAutomatic(transferId);
            }
        }
    });
});

function InitializeDatePickers() 
{
    InitializeDatePicker(calendarType, calendarLanguage, 1, date);
    if(date && date!=""){
        if(isHijriSelectedForUser(userId)){
            $("#txtDueDateFavoriteInf").val(getHijriTodayDate());
        }
        else{
            $("#txtDueDateFavoriteInf").val(getTodaysDate());//bea
        }
    }
}

function isHijriSelectedForUser(userId)
{
	var ifHijri=false;
	 $.ajax({
			url: "CTSC?C=ishijriselectedforuser&userID=" + userId,
			cache: false,
			type:"GET",
			async: false,
			success:function(data){debugger;
				if(data[0].showHijri == true || data[0].showHijri == 'true')
				{
					ifHijri=true;
				}
			}
			}).fail(function (xhr) {
			Alert(resources_CallFailed);
		});
	return ifHijri;
}

function BuildForm() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPurposes&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
        purposes.push({ id: '00', text: '${tr.Purpose}', selected: false });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
                 puporse = result[i].TextAr;
            if (result[i].Value !== 29) {
                purposes.push({ id: result[i].Value, text: puporse });
            }
        }
        
        FillCombo('purposeTransfer',purposes);
    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties&token=' + document.getElementById("TokenHidden").value
    }).then(function (result) {
        priorities.push({ id: '00', text: '${tr.Priority}', selected: false });
        for (var i = 0; i < result.length; i++) {
            var priority = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
                priority = result[i].TextAr;
            priorities.push({ id: result[i].Value, text: priority });
        }
        
        FillCombo('priorityTransfer',priorities);
    });
	$("#priorityTransfer").on("change", function() {
        updateDueDate($('#priorityTransfer').val());
    });
    
    FillContatsCombo();
}

Date.prototype.addDays = function(days)
{
    var dat = new Date(this.valueOf());
    dat.setDate(dat.getDate() + days);
    return dat;
}


function updateDueDate(priorityId){//calendarType gregorian
    $.ajax({
        url: "CTSMOB?C=GetNbOfDays&priorityId=" + priorityId,
        async: false
    }).then(function (result) {
    	if(result == "-1" || priorityId == "00")
		{
			$("#txtDueDateFavoriteInf").val("");
			$("#Date_txtDueDateFavoriteInf").val("");
			$("#Date_txtDueDateFavoriteInf").change();
		}
    	else
		{
    		if(calendarType == "gregorian")
			{
    			var dueDate = new Date().addDays(parseInt(result));
    			$("#txtDueDateFavoriteInf").val((dueDate.getDate()) + "/" + (dueDate.getMonth() + 1) + "/" + dueDate.getFullYear());
				$("#Date_txtDueDateFavoriteInf").val((dueDate.getDate()) + "/" + (dueDate.getMonth() + 1) + "/" + dueDate.getFullYear());
				$("#Date_txtDueDateFavoriteInf").change();
			}
    		else
			{
    			
			}
		}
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

function FillContatsCombo() {
    var url  = "CTSC?C=AddressBookAllInternalStructuresAndContacts&token=" + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
        rtlVal = "rtl";
    
    $('#cmbToTransfer').select2({
        minimumInputLength: 2,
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
                transfersContacts = [];
                var delegationGctId = GetQueryString('delegationGctId');
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                        if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                                && result[i].Code != delegationGctId) {
                            var name = result[i].FullName;
                            if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
                                name = result[i].FullNameAr;
                            }
                            if(result[i].IsContact.toString() =="true")
                        	{
                            	 transfersContacts.push({ id: result[i].Id, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                        	}
                            else
                        	{
                            	transfersContacts.push({ id: result[i].Code, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                        	}
                        }
                   }
                }
                
                return { results: transfersContacts };
            },
            cache: true
        }
    });
    
    $('#cmbCCTransfer').select2({
        minimumInputLength: 2,
        placeholder: TransferSearchStruContCC ,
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
                transfersContactsCC = [];
                var delegationGctId = GetQueryString('delegationGctId');
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                        if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                                && result[i].Code != delegationGctId) {
                            var name = result[i].FullName;
                            if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
                                name = result[i].FullNameAr;
                            }
                            if(result[i].IsContact.toString() =="true")
                        	{
                            	 transfersContactsCC.push({ id: result[i].Id, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                        	}
                            else
                        	{
                            	transfersContactsCC.push({ id: result[i].Code, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                        	}
                        }
                   }
                }
                
                return { results: transfersContacts };
            },
            cache: true
        }
    });
}

function CheckIfContactExist(gctId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].ToGctId === gctId) {
    return true;
}
    }
    return false;
}

function ValidForm(){
	
	Store = [];
	IsDuplicated = false;
	DuplicatedNames = [];

    if ((($('#txtDueDateFavoriteInf').val() !== '') || ($('#txtDueDateFavoriteInf').val()==='' && date==''))  && $('#cmbToTransfer').find(":selected").val() !== 'undefined'
    	&& $('#cmbToTransfer').find(":selected").val() !== undefined && $('#cmbToTransfer').find(":selected").val() !== '' && $('#cmbToTransfer').find(":selected").val() !== '0' 
    	&& $('#purposeTransfer').find(":selected").val() !== '' && $('#purposeTransfer').find(":selected").val() !== '00') 
    {
    	//var cmbToList = $('#cmbToTransfer').select2().val();
    	 var cmbToList =$('#cmbToTransfer').val();
    	
    	//for (var i = 0; i < cmbToList.length; i++) {
	        if (CheckIfContactExist(cmbToList)) 
	        {
	            IsDuplicated = true;
	            DuplicatedNames.push(cmbToList);
	        }
	        
	    	var isContactVal = cmbToList.indexOf("_") > 0?true:false;
	    	if(isContactVal)
    		{
	    		cmbToList = cmbToList.split("_")[1];
    		}
	        Store.push({ ToGctId: cmbToList, DueDate: $('#txtDueDateFavoriteInf').val(), PurposeId: $('#purposeTransfer').find(":selected").val(), Instruction: $('#txtInstructionTransfer').val(), PublicInstruction: true, CCed: false,IsContact:isContactVal , ForGrouping : "", PriorityId: $('#priorityTransfer').val()=='00'?null:$('#priorityTransfer').val(), GroupName: "" });
    	//}
    	
    	var cmbCCList = $('#cmbCCTransfer').select2().val();
    	
    	if(cmbCCList && cmbCCList.length>0)
	    	for (var i = 0; i < cmbCCList.length; i++) {
		        if (CheckIfContactExist(cmbCCList[i])) 
		        {
		            IsDuplicated = true;
		            DuplicatedNames.push(cmbCCList[i]);
		        }
		        
		    	var isContactVal = cmbCCList[i].indexOf("_") > 0?true:false;
		    	if(isContactVal)
	    		{
		    		cmbCCList[i] = cmbCCList[i].split("_")[1];
	    		}
		        Store.push({ ToGctId: cmbCCList[i], DueDate: $('#txtDueDateFavoriteInf').val(), PurposeId: $('#purposeTransfer').find(":selected").val(), Instruction: $('#txtInstructionTransfer').val(), PublicInstruction: true, CCed: true,IsContact:isContactVal , ForGrouping : "", PriorityId: $('#priorityTransfer').val()=='00'?null:$('#priorityTransfer').val(), GroupName: "" });
	    	}
    } 
    else 
    {
	     if ($('#cmbToTransfer').find(":selected").val() ==undefined || $('#cmbToTransfer').find(":selected").val() === 'undefined' || $('#cmbToTransfer').find(":selected").val()==='0')
	    	 alert("${tr.pleasefillmandatoryfields} (${tr.TransferTo})");
	     else if($('#txtDueDateFavoriteInf').val()==='' &&  date!="" )
	    	 alert("${tr.pleasefillmandatoryfields} (${tr.TransferDueDate})");
	     else if($('#purposeTransfer').find(":selected").val()==='00')
	    	 alert("${tr.pleasefillmandatoryfields} (${tr.Purpose})");
	     return false;
    }
    return true;
}

function sendTransfers(){
	debugger
	if (ValidForm() === false) 
	{ } else {
		if (IsDuplicated === true) {
            Alert("${tr.Duplication}" + DuplicatedNames.toString() + ']');
        } else {
            var cced = true;
            var transfers = [];
            var receipientGctIds = [];
            
            for (var i = 0; i < Store.length; i++) {
                var gregorianDueDate = null;
                var dueDate = null;
                // without duedate
                if(Store[i].DueDate){
                    try {
                        gregorianDueDate = convertDates(calendarType, 'gregorian', Store[i].DueDate.split("/")[2], Store[i].DueDate.split("/")[1], Store[i].DueDate.split("/")[0]);
                        dueDate = new Date(gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1] - 1, gregorianDueDate.split("/")[0]);
                    } catch (e) {
                        Alert("${tr.InvalidDateFormat}");
                        HideMask();
                        return false;
                    }
                }
                receipientGctIds.push(Store[i].ToGctId);

                var priority = 1;
                if(Store[i].PriorityId != null)
                {
                    priority = Store[i].PriorityId;
                }
                // without duedate
                var MSJOSNDueDate = "";
                if(Store[i].DueDate){
                    MSJOSNDueDate = dueDate.toMSJSON()
                }
                transfers.push({
                    CCed: Store[i].CCed,
                    PublicComment: Store[i].PublicInstruction,
                    Comments:Store[i].Instruction ,
                    TransferDueDate: MSJOSNDueDate,// without duedate
                    Purpose: Store[i].PurposeId,
                    Priority: priority,
                    RecipientGctId: Store[i].ToGctId,
                    RecipientIsContact: Store[i].IsContact,
                    RecipientIsGroup : Store[i].ForGrouping,
                    GroupName: Store[i].GroupName,
                    correspPrivacyLevel: correspPrivacyLevel
                });
                if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
                	cced = false;
                }
            }
            
            var delegateUser;
//                if (document.getElementById("DelegatedUserGtIdHidden").value !== '') {
//                    delegateUser = document.getElementById("DelegatedUserGtIdHidden").value;
//                } else {
                delegateUser = "";
//                }
            var delegateStructure;
//                if (document.getElementById("DelegatedUserStcGtIdHidden").value !== '') {
//                    delegateStructure = document.getElementById("DelegatedUserStcGtIdHidden").value;
//                } else {
                delegateStructure = "";
//                }
            var data = {};
            var postedData;
                
            data.token = document.getElementById("TokenHidden").value;
            data.delegateUserGctId = delegateUser;
            data.delegateStructureGctId = delegateStructure;
            data.document = documentId;
            data.parentTransfer = transferId;
            data.transfers = transfers;
            data.type = GetQueryString("DocumentCategoryId");
            data.toType = GetQueryString("toDocumentCategoryId");
            postedData = JSON.stringify(data);
            
            var requestUrl2 = "CTSC?C=multitransferswithstringdocumentids";
            $.ajax({
                type: "POST",
                url: requestUrl2,
                async: false,
                data: {"data" : postedData },
                processData: true,
                    success: function(retVal) {
                    	parent.parent.navigateToPage('workspace',true, parent.parent.$("#categoryList").val() ,true,false);
                },
                    error: function(fail) {
                    alert(fail);
                }
            });
        }
	}
}

function clearForm(){
	$("#cmbToTransfer").select2().val('0').trigger("change");
	$("#cmbCCTransfer").select2().val('0').trigger("change");
	FillContatsCombo();
	$("#purposeTransfer").select2().val('00').trigger("change");
	$("#priorityTransfer").select2().val('00').trigger("change");
	$("#txtInstructionTransfer").val("");
	$("#txtDueDateFavoriteInf").val("");
}

function AcceptTransferAutomatic(transferId)
{
	var transferIds = [];
	transferIds.push(transferId);
    var data = JSON.stringify(transferIds);
	$.ajax({
        url: 'CTSC?C=accepttransfers&transferIds='+data,
        cache: false,
        type:"POST",
        success:function(data)
        {
            //refreshGrid();
        	//ShowAndFillGrid('Incoming');
			//BuildGrid(1);
        }
		}).fail(function (xhr) {
        Alert(resources_CallFailed);
    });

}