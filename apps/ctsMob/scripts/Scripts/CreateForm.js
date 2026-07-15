var transfersContacts = [];
var purposes = [];
var privacies = [];
var subjects = [];
var priorities = [];
var Store = [];
var DuplicatedNames = [];
var IsDuplicated = false;
var date = null;
var correspPrivacyLevel;
var selectionTO = "";
var calendarLanguage = $("#LanguageHidden").val().toLowerCase();
var userId= $('#TokenHidden').val();

$(document).ready(function () {
	calendarType = "gregorian";
	BuildForm();
	InitializeDatePickers();
	
    var getTransferUrl = "CTSC?C=GetTransferById&transferId="+transferId;
    $.ajax({
        type: "POST",
        url: getTransferUrl,
        dataType: "json",
        processData: true,
        async : false,
        success: function (retVal) {
            date = retVal.BaseDocument.DueDate;
            if(date!=""){
                date = date.replace(/-/g, "/");
                date = date.split(" ")[0];
            }
            correspPrivacyLevel = retVal.BaseDocument.PrivacyLevel;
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
		url: document.getElementById("ActionsUrlHidden").value + 'getDocumentSubject'
	}).then(function (result) {
		var subjects = [];
		subjects.push({ id: '00', text: '${tr.DOCUMENT_SUBJECT}', selected: true });
		for (var iSubject = 0; iSubject < result.documentSubjectList.length ; iSubject++) {
			subjects.push({ id: result.documentSubjectList[iSubject].subject_id, text: result.documentSubjectList[iSubject].text_ar });
		}
		FillCombo('label',subjects);
	});
	
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrivacyList'
    }).then(function (result) {
    	privacies.push({ id: '00', text: '${tr.PRIVACY}', selected: false });
        for (var i = 0; i < result.length; i++) {
            var puporse = result[i].Text;
            if($("#LanguageHidden").val().toUpperCase()=="AR")
                 puporse = result[i].TextAr;
            if (result[i].Value !== 29) {
            	privacies.push({ id: result[i].Value, text: puporse });
            }
        }
        FillCombo('privacy',privacies);
    });
    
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
        placeholder: "${tr.TARGET}" ,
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
                            transfersContacts.push({ id: result[i].Id, text: name   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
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
    	&& $('#purposeTransfer').find(":selected").val() !== '' && $('#purposeTransfer').find(":selected").val() !== '00'
		&& $('#label').find(":selected").val() !== '' && $('#label').find(":selected").val() !== '00'
    		
    ) 
    {
    	var cmbToList = $('#cmbToTransfer').select2().val();
    	selectionTO = "";
    	for (var i = 0; i < cmbToList.length; i++) {
	        if (CheckIfContactExist(cmbToList[i])) 
	        {
	            IsDuplicated = true;
	            DuplicatedNames.push(cmbToList[i]);
	        }
	        
	        if(i == cmbToList.length-1)
	        	selectionTO +=cmbToList[i] ;
	        else
	        	selectionTO +=cmbToList[i] + ",";
	        
	    	var isContactVal = cmbToList[i].indexOf("_") > 0?true:false;
	        Store.push({ ToGctId: cmbToList[i], DueDate: $('#txtDueDateFavoriteInf').val(), PurposeId: $('#purposeTransfer').find(":selected").val(), Instruction: $('#txtInstructionTransfer').val(), PublicInstruction: true, CCed: false,IsContact:isContactVal , ForGrouping : "", PriorityId: $('#priorityTransfer').val()=='00'?null:$('#priorityTransfer').val(), GroupName: "" });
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
	     else if($('#label').find(":selected").val()==='00')
	    	 alert("${tr.pleasefillmandatoryfields} (${tr.DOCUMENT_SUBJECT})");
	     return false;
    }
    return true;
}

function RegisterDocument() {
	var data = new Object();
	data.FolderId = documentId
	data.registerByStructure = false;
	data.referenceNumber = "";

	$.ajax({
		type : "POST",
		url : document.getElementById("ActionsUrlHidden").value + "RegisterDocument",
		data : data,
		processData : true,
		async : false,
		error : function(xhr) {
		}
	}).then(function(data) {
	}).fail(function(xhr) {
		throw new Error(resources_SaveFailed);
	});
}

function updateDocumentInfo(){
	var data = new Object();
	data.FolderId = documentId;
	data.label = $('#label').find(":selected").val();
	data.target = selectionTO;
	data.priority = $('#priorityTransfer').find(":selected").val();
    
	var privacy = 1;
    if($('#privacy').find(":selected").val()!=='00')
    {
    	privacy = $('#privacy').find(":selected").val();
    }
    
	var gregorianDueDate = "";
	var hijriDueDate = "";
	
	if($('#txtDueDateFavoriteInf').val() !== ''){
		try{
            gregorianDueDate = convertDates(calendarType, 'gregorian', $('#txtDueDateFavoriteInf').val().split("/")[2], $('#txtDueDateFavoriteInf').val().split("/")[1], $('#txtDueDateFavoriteInf').val().split("/")[0]);
            hijriDueDate     = convertDates('gregorian', 'islamic', gregorianDueDate.split("/")[2], gregorianDueDate.split("/")[1], gregorianDueDate.split("/")[0]);
            
		} catch (e) {
            Alert("${tr.InvalidDateFormat}");
            HideMask();
            return false;
        }
	}
	else
	{
		gregorianDueDate = "";
		hijriDueDate = "";
	}
	data.privacy =privacy;
	data.folderDuedate = gregorianDueDate;
	data.folderHijriDuedate = hijriDueDate;
	data.folderPurpose = $('#purposeTransfer').find(":selected").val();
	
	$.ajax({
		type : "POST",
		url : "CTSMOB?C=updateDocumentInfo",
		data : data,
		processData : true,
		async : false,
		error : function(xhr) {}
	}).then(function(data) {});
}

function createCoresp(){
	if (ValidForm() === false) 
	{ } else {
		if (IsDuplicated === true) {
            Alert("${tr.Duplication}" + DuplicatedNames.toString() + ']');
        } else {
            RegisterDocument(); 
            updateDocumentInfo();
        	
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
                    Comments: encodeURI(Store[i].Instruction) ,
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
//                    	parent.parent.navigateToPage('workspace',true, parent.parent.$("#categoryList").val() ,true,false);
                    	parent.parent.navigateToPage('transfersList',false,'',true,false);
                },
                    error: function(fail) {
                    alert(fail);
                }
            });
        }
	}
}

function clearCreateForm(){
	$("#label").select2().val('00').trigger("change");
	$("#cmbToTransfer").select2().val('0').trigger("change");
	FillContatsCombo();
	$("#purposeTransfer").select2().val('00').trigger("change");
	$("#privacy").select2().val('00').trigger("change");
	$("#txtInstructionTransfer").val("");
	$("#priorityTransfer").select2().val('00').trigger("change");
	$("#txtDueDateFavoriteInf").val("");
}