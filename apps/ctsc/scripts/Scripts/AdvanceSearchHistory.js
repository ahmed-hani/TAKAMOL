﻿var Store = [];
var SelectedIndex;
var contactsObj = [];
var currentLi = "Li_General";
var resources_InboxOf = "Inbox Of";
var searchYear = "";

$(document).ready(function () {
	$('#transferTypeRadio').filter('[value=Incoming]').prop('checked', true);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'updatesessionforsearch',
        cache: false
    }).then(function (data) {})
      .fail(function (xhr) {});
    
	ShowMask();
	
	  if (isDeliveryNoteSearch()) {
        $("#div_DeliveryNote").show();
        $("#advancedSearchForm").hide();
//        $("#DailyReportLabel").hide();
        $("#SignedByMeLabel").hide();
        $("#SaveQueryLabel").hide();
        FillDeliveryNoteCombos();
        HideMask();
    } else {
        $("#advancedSearchForm").show();
        $("#div_DeliveryNote").hide();

        //Filling the advanced search fields
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'advancesearchinterfacewithoutent&token=' + document.getElementById("TokenHidden").value
        }).then(function (data) {
//            FillEntitiesCombos(data);
//            contactsObj = data.Contacts;
//            FillTransferCombos(contactsObj);
            FillCombos(data);
            FillForm();
            HideMask();
        }).fail(function (xhr) {
            Alert(resources_CallFailed);
            HideMask();
        });
        LoadSavedQueries();
        //Filling the delegation dropdown
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
            cache: false
        }).then(function (data) {
            var users = [];
            users.push({ id: '0', text: "My Inbox", selected: true });
           for (var i = 0; i < data.length ; i++) {
                var name = data[i].FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    name = data[i].FullNameAr;
                }
                users.push({ id: data[i].GctId, text: resources_InboxOf + "(" + name + ")" });
            };
            $('#DelegatedUserInput').select2({
                data: users,
               placeholder: resources_DelegatedUser,
                allowClear: true
            });

        }).fail(function (xhr) {
            Alert(resources_CallFailed);
        });
    }
	//FromSearch = true;
	InitializeDatePicker(calendarType, calendarLanguage);
   // BuildMainMenu();
	
	 $("#DisplaySearchResult").hide();
	
	 setTimeout(function () { $("#ReferenceNumberInput").focus(); }, 300);

    $('#PageNumber').change(function () {
        Search();
    });
    
//    $('#ReferenceNumberInput').change(function () {
//    	if ($('#ReferenceNumberInput2').val().trim() == '')
//		{
//    		$('#ReferenceNumberInput2').val($('#ReferenceNumberInput').val().trim())  ;
//		}
//    });

    ResizeActionToolbar();
    $('#searchSiteToolbar').css('display', 'block');
	this.addEventListener("keydown", function (e) {
        if (e.keyCode === 13) { 
            Search();
        }
    });
    $(window).keypress(function (e) {
        if (e.which == 13) {
            GlobalSearchFunction();
        }
    });
    
    FillInternal();
    FillExternal();
});

function setDefaultHijriYear(){
    var currentDateS = new Date();
    var day = currentDateS.getDate();
    var month = currentDateS.getMonth();
    var year = currentDateS.getFullYear();
    var hijriss = gregorianHijriConvert(day, month+1, year);
    searchYear = hijriss.year;
    $("#ReferenceNumberInput3").val(hijriss.year);
//    $("#ReferenceNumberInput4").val(hijriss.year);
}

function isDeliveryNoteSearch() {
    return GetQueryString("isDeliveryNote", "");
}

function isDelegationSearch() {
    return GetQueryString("isDelegation", "");
}


function InitializeDatePickers() {
}
function GlobalSearchFunction() {
    if ($('#Li_DeliveryNote')[0].className == "active") {
        if (ValidateDeliveryNoteSearch() && ValidateSearchClick()) {
            var fromDate = null;
            if ($("#DeliveryDateFromInput").val() !== "") {
                var gregorianDate = null;
                try {
                    gregorianDate = convertDates(calendarType, 'gregorian', $("#DeliveryDateFromInput").val().split("/")[2], $("#DeliveryDateFromInput").val().split("/")[1], $("#DeliveryDateFromInput").val().split("/")[0])
                    fromDate = new Date(gregorianDate.split("/")[2], parseInt(gregorianDate.split("/")[1]) - 1, gregorianDate.split("/")[0]);
                } catch (e) {
                    Alert(resources_InvalidDateFormat);
                    return false;
                }
            }
            var toDate = null;
            if ($("#DeliveryDateToInput").val() !== "") {
                var gregoriantoDate = null;
                try {
                    gregoriantoDate = convertDates(calendarType, 'gregorian', $("#DeliveryDateToInput").val().split("/")[2], $("#DeliveryDateToInput").val().split("/")[1], $("#DeliveryDateToInput").val().split("/")[0])
                    toDate = new Date(gregoriantoDate.split("/")[2], parseInt(gregoriantoDate.split("/")[1]) - 1, gregoriantoDate.split("/")[0]);
                } catch (e) {
                    Alert(resources_InvalidDateFormat);
                    return false;
                }
            }

            var url = document.getElementById("ActionsUrlHidden").value + 'SearchByDeliveryNote';
            var postedData = JSON.stringify({
                token: document.getElementById("TokenHidden").value,
                gctId: ($('#RecipientNameInput').select2().val() === "0" ? null : $('#RecipientNameInput').select2().val()),
                fromDate: (fromDate == null ? null : fromDate.toMSJSON()),
                toDate: (toDate == null ? null : toDate.toMSJSON()),
                courierId: ($("#CourierInput").select2().val() == "0" ? null : $("#CourierInput").select2().val()),
                status: ($("#StatusDeliveryInput").select2().val() == "0" ? "" : $("#StatusDeliveryInput").select2().val())
            });

            $.ajax({
                type: "POST",
                url: url,
                data: postedData,
                dataType: "json",
                processData: true
            }).then(function (retVal) {    joinedDocIds = retVal.SearchByDeliveryNoteResult.join();
            if (joinedDocIds === "") {
                joinedDocIds = "0";
            }
            isByDocumentId = true;
            Search();
         }).fail(function () {
        	    Search();
            });}
        else {
            Alert(resources_FillSearchCriteria);
        }
    } else {
        Search();
    }
}

function FillEntitiesCombos(data) {
//    var result = data.Entities;
//    var internalEntities = data.Contacts;
//    var dataSetSendingEntity = [];
//    dataSetSendingEntity.push({ id: '0', text: " ", selected: true });
//    for (var i = 0; i < result.length ; i++) {
//        if (result[i].ForGrouping != true && result[i].IsCustomStructure != true && result[i].IsContact != true) {
//            var name = result[i].FullName;
//            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//                name = result[i].FullNameAr;
//            }
//            var obj = { text: name, id: result[i].GctId.toString() };
//            dataSetSendingEntity.push(obj);
//        }
//    }
//    dataSetSendingEntity.sort(function (a, b) {
//        return ((a.text).trim()).localeCompare((b.text).trim());
//    });
//    
//    
//    var dataSetInternalEntity = [];
//    dataSetInternalEntity.push({ id: '0', text: " ", selected: true });
//    
//    for (var i = 0; i < internalEntities.length ; i++) {
//        if (internalEntities[i].ForGrouping != true && internalEntities[i].IsCustomStructure != true) {
//            var name = internalEntities[i].FullName + (internalEntities[i].Position == null ? "" : " (" + internalEntities[i].Position + ")");
//            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//                name = internalEntities[i].FullNameAr + (internalEntities[i].PositionAr == null ? "" : " (" + internalEntities[i].PositionAr + ")");
//            }
//            var obj = { text: name, id: internalEntities[i].GctId.toString() };
//            dataSetInternalEntity.push(obj);
//        }
//    }
//
//    var obj = {text: $("#ctsUserFullNameHidden").val(), id: $("#TokenHidden").val()};
//    dataSetInternalEntity.push(obj);
//    dataSetInternalEntity.sort(function (a, b) {
//        return ((a.text).trim()).localeCompare((b.text).trim());
//    });
//
//    $('#SendingEntityInput').select2({
//        data: dataSetSendingEntity
//    });
//    $('#ReceivingEntityInput').select2({
//        data: dataSetSendingEntity
//    });
//    $('#RegisteringEntityInput').select2({
//        data: dataSetInternalEntity
//    });

}

function FillTransferCombos(result) {

//    var dataSetSendingEntity = [];
//    
//    dataSetSendingEntity.push({ id: '0', text: " ", selected: true });
//    
//    for (var i = 0; i < result.length ; i++) {
//        if (result[i].ForGrouping != true && result[i].IsCustomStructure != true) {
//        	
//        	var id = result[i].GctId.toString();
//        	if(result[i].Type == 'User')
//        	{
//        		id = result[i].Code;
//        	}
//             var name = result[i].FullName + (result[i].Position == null ? "" : " (" + result[i].Position + ")");
//            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//                name = result[i].FullNameAr + (result[i].PositionAr == null ? "" : " (" + result[i].PositionAr + ")");
//            }
//          var obj = { text: name, id: id };
//            dataSetSendingEntity.push(obj);
//        }
//    }
//
//    var obj = { text: $("#ctsUserFullNameHidden").val(), id: $("#TokenHidden").val() };
//    dataSetSendingEntity.push(obj);
//    dataSetSendingEntity.sort(function (a, b) {
//        return ((a.text).trim()).localeCompare((b.text).trim());
//    });
//
//    $('#TransferfromInput').select2({
//        data: dataSetSendingEntity
//    });
//
//    $('#TransferToInput').select2({
//        data: dataSetSendingEntity
//    });
}

function FillCombos(result) {
    var categories = [];
    categories.push({ id: '0', text: " ", selected: true });
   for (var iCategory = 0; iCategory < result.Categories.length ; iCategory++) {
        if (result.Categories[iCategory].Code != 'All' && result.Categories[iCategory].Code != 'Follow Up') {
            var category = result.Categories[iCategory].Name;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                category = result.Categories[iCategory].NameAr;
            }
            categories.push({ id: result.Categories[iCategory].Id, text: category });
        }
       
    }
	 $('#CategoryInput').select2({
	        data: categories
	    });
   
    var documentTypes = [];
    documentTypes.push({ id: '0', text: " ", selected: true });
    for (var iDocumentType = 0; iDocumentType < result.DocumentTypes.length ; iDocumentType++) {
        var type = result.DocumentTypes[iDocumentType].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            type = result.DocumentTypes[iDocumentType].TextAr;
        }
        documentTypes.push({ id: result.DocumentTypes[iDocumentType].Value, text: type });
    };
    $('#DocumentTypeInput').select2({
        data: documentTypes
    });


   var privacies = [];
   privacies.push({ id: '0', text: " ", selected: true });
    for (var iPrivacy = 0; iPrivacy < result.PrivacyLevels.length ; iPrivacy++) {
        var privacy = result.PrivacyLevels[iPrivacy].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        	privacy = result.PrivacyLevels[iPrivacy].TextAr;
        }
        privacies.push({ id: result.PrivacyLevels[iPrivacy].Value, text: privacy });
    };

    $('#PrivacyInput').select2({
    	data: privacies
    });

     var purposes = [];
    purposes.push({ id: '0', text: " ", selected: true });
      for (var iPurpose = 0; iPurpose < result.Purposes.length ; iPurpose++) {
        var purpose = result.Purposes[iPurpose].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        	purpose = result.Purposes[iPurpose].TextAr;
        }
        purposes.push({ id: result.Purposes[iPurpose].Value, text: purpose });
    };

       $('#PurposeInput').select2({
        data: purposes
    });

    var statuses = [];
    statuses.push({ id: '0', text: " ", selected: true });
    for (var iStatus = 0; iStatus < result.Statuses.length ; iStatus++) {
        //if (result.Statuses[iStatus].Value == 1 || result.Statuses[iStatus].Value == 58) {// Only new and completed
            var status = result.Statuses[iStatus].Text;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                status = result.Statuses[iStatus].TextAr;
            }
            statuses.push({ id: result.Statuses[iStatus].Value, text: status });
        //}
    };
    $('#StatusInput').select2({
        data: statuses
    });

        var classifications = [];
    classifications.push({ id: '0', text: " ", selected: true });
    for (var iClassification = 0; iClassification < result.Classifications.length ; iClassification++) {
        var classification = result.Classifications[iClassification].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
            classification = result.Classifications[iClassification].TextAr;
        }
        classifications.push({ id: result.Classifications[iClassification].Value, text: classification });
    };
    $('#ClassificationInput').select2({
        data: classifications
    });
    
    var serviceTypes = [];
    serviceTypes.push({ id: '0', text: " ", selected: true });
    for (var iServiceTypes = 0; iServiceTypes < result.ServiceTypes.length ; iServiceTypes++) {
        var serviceType = result.ServiceTypes[iServiceTypes].Text;
        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        	serviceType = result.ServiceTypes[iServiceTypes].TextAr;
        }
        serviceTypes.push({ id: result.ServiceTypes[iServiceTypes].Value, text: serviceType });
    };
    $('#ServiceTypeInput').select2({
        data: serviceTypes
    });
    
    var mainSubjects = [];
    mainSubjects.push({ id: '0', text: " ", selected: true });
    for (var iMainSubjects = 0; iMainSubjects < result.MainSubjects.length ; iMainSubjects++) {
    	var mainSubject = result.MainSubjects[iMainSubjects].Text;
    	if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
    		mainSubject = result.MainSubjects[iMainSubjects].TextAr;
    	}
    	mainSubjects.push({ id: result.MainSubjects[iMainSubjects].Value, text: mainSubject });
    };
    $('#MainSubjectInput').select2({
    	data: mainSubjects
    });

    var ClassificationFolders = [];
    ClassificationFolders.push({ id: '0', text: " ", selected: true });
    for (var iClassificationFolderss = 0; iClassificationFolderss < result.ClassificationFolders.length ; iClassificationFolderss++) {
    	var ClassificationFolder = result.ClassificationFolders[iClassificationFolderss].Text;
    	if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
    		ClassificationFolder = result.ClassificationFolders[iClassificationFolderss].TextAr;
    	}
    	ClassificationFolders.push({ id: result.ClassificationFolders[iClassificationFolderss].Value, text: ClassificationFolder });
    };
    $('#ClassificationFolderInput').select2({
    	data: ClassificationFolders
    });
    
    var subSubjects = [];
    subSubjects.push({ id: '0', text: " ", selected: true });
    for (var iSubSubjects = 0; iSubSubjects < result.SubSubjects.length ; iSubSubjects++) {
    	var subSubject = result.SubSubjects[iSubSubjects].Text;
    	if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
    		subSubject = result.SubSubjects[iSubSubjects].TextAr;
    	}
    	subSubjects.push({ id: result.SubSubjects[iSubSubjects].Value, text: subSubject });
    };
    $('#SecSubjectInput').select2({
    	data: subSubjects
    });
    
    var creatorIdLst = [];
    creatorIdLst.push({ id: '0', text: " ", selected: true });
    for (var iCreatorIds = 0; iCreatorIds < result.creatorIds.length ; iCreatorIds++) {
    	var creator = result.creatorIds[iCreatorIds].Text;
    	if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
    		creator = result.creatorIds[iCreatorIds].TextAr;
    	}
    	creatorIdLst.push({ id: result.SubSubjects[iCreatorIds].Value, text: creator });
    };
    $('#CreatorIDInput').select2({
    	data: creatorIdLst
    });
    
  var idTypes = [];
  idTypes.push({ id: '0', text: " ", selected: true });
  for (var iIdTypes = 0; iIdTypes < result.documentIdTypes.length ; iIdTypes++) {
  	var idType = result.documentIdTypes[iIdTypes].Text;
  	if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
  		idType = result.documentIdTypes[iIdTypes].TextAr;
  	}
  	idTypes.push({ id: result.documentIdTypes[iIdTypes].Value, text: idType });
  };
  $('#IdTypeInput').select2({
  	data: idTypes
  });
  
  var signedByIds = [];
  signedByIds.push({ id: '0', text: " ", selected: true });
  for (var iSignedById = 0; iSignedById < result.SignedByIds.length ; iSignedById++) {
	  var signedById = result.SignedByIds[iSignedById].Text;
	  if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
		  signedById = result.SignedByIds[iSignedById].TextAr;
	  }
	  signedByIds.push({ id: result.SignedByIds[iSignedById].Value, text: signedById });
  };
  $('#SignedByInput').select2({
	  data: signedByIds
  });
  
  var editedByIds = [];
  editedByIds.push({ id: '0', text: " ", selected: true });
  for (var iEditedBy = 0; iEditedBy < result.EditedByIds.length ; iEditedBy++) {
	  var editedById = result.EditedByIds[iEditedBy].Text;
	  if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
		  editedById = result.EditedByIds[iEditedBy].TextAr;
	  }
	  editedByIds.push({ id: result.EditedByIds[iEditedBy].Value, text: editedById });
  };
  $('#EditedByInput').select2({
	  data: editedByIds
  });

}

function FillDeliveryNoteCombos() {

 var deliveryStatuses = [
        { id: '0', text: " ", selected: true },
        { id: 'New', text: resources_New },
        { id: 'Complete', text: resources_Complete }
	  ];

   $('#StatusDeliveryInput').select2({ 
   data: deliveryStatuses 
   });

    $.ajax({
        url: document.getElementById("AddressBookUrlHidden").value + "AddressBookAllIExternalStructures&token=" + document.getElementById("TokenHidden").value
    }).then(function (retVal) {
        var recipientsNames = [];
	recipientsNames.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < retVal.length ; i++) {
            if (retVal[i].ForGrouping != true && retVal[i].IsCustomStructure != true) {

               var name = retVal[i].FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    name = retVal[i].FullNameAr;
                }
                var obj = { text: name, id: retVal[i].GctId.toString() };
                recipientsNames.push(obj);
            }
        }
	
   recipientsNames.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
        $('#RecipientNameInput').select2({
            data: recipientsNames
        });
    
    });

    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + "CourierList"
    }).then(function (retVal) {

        var CourierNames = [];
	CourierNames.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < retVal.length ; i++) {
            var name = retVal[i].Text;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                name = retVal[i].TextAr;
            }
            //var obj = { value: name, data: retVal[i].Value };
	     var obj = { text: name, id: retVal[i].Value };
            CourierNames.push(obj);
        }
	 CourierNames.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
         $('#CourierInput').select2({
            data: CourierNames
        });
    });

}

function ClearDeliveryNoteSearch() {


    $("#DeliveryDateFromInput").val("");
    $("#DeliveryDateToInput").val("");
    $("#RecipientNameInput").val("");
    $("#CourierInput").val("");
    $('#RecipientNameHidden').val("");
    $('#CourierHidden').val("");
    if ($("#StatusDeliveryInput option").length > 0) {
        $("#StatusDeliveryInput").scombobox('val', '0');
}
}

function ValidateDeliveryNoteSearch() {

    if (($("#StatusDeliveryInput").find(":selected").val() == '0' || $("#StatusDeliveryInput").find(":selected").val() == '') 
          && $("#DeliveryDateFromInput").val() === '' 
    	  && $("#DeliveryDateToInput").val() === '' 
          && $('#RecipientNameHidden').val() === '' 
          && $('#CourierHidden').val() === '' ) {
        return false;
    }
    return true;
}

function ValidateSearchClick() {
	/*if ($('#ReferenceNumberInput3').val().trim() == '')
		{return false;}*/
	return true;
}

function BuildGridHeader() {
    var html = '';
    html += "<thead><tr class='Header'>";
    html += "<th width='50px'> </th>";
    html += "<th >" + resources_Reference + "</th>";
    html += "<th>" + resources_Subject + "</th>";
    html += "<th>" + resources_From + "</th>";
    html += "<th>" + resources_To + "</th>";
    html += "<th>" + resources_Date + "</th>";
    html += "<th>" + resources_Category + "</th>";
    html += "<th class='Hidden'>Id</th>";
    html += "</tr></thead><tbody>";
    html += '</tbody>';
    $('#table').html(html);
    //$("#table").colResizable({
    //    minWidth: 150,
    //    fixed: false
    //});
}

function WhereStatement() 
{
    var transferCondition = '';
    var documentCondition = '';
    var searchedRefNb = '';
    
    var referenceNumber = $('#ReferenceNumberInput').val().trim();
    var year = $('#ReferenceNumberInput3').val().trim();
    
    if(year != '')
    {
    	documentCondition = " doc_date like '" + year + "%'";
    }
    
    if (referenceNumber != '') {
    	if (documentCondition != '') {
            documentCondition += " and doc_number = '" + referenceNumber + "'";
        } else {
            documentCondition = "doc_number = '" + referenceNumber + "'";
        }
    }
    
    var subject = $('#SubjectInput').val().trim();
    if (subject != '') {
        if (documentCondition != '') {
            documentCondition += " and  LOWER(subject) like LOWER('%" + subject + "%')";
        } else {
            documentCondition = "LOWER(subject) like LOWER('%" + subject + "%')";
        }
    }
    
    var externalRef = $('#ExReferenceNumberInput').val().trim();
    if (externalRef != '') {

        if (documentCondition != '') {
            documentCondition += " and  LTR_REF = '" + externalRef + "'";
        } else {
            documentCondition = "LTR_REF = '" + externalRef + "'";
        }
    }
    
    if ($('#CategoryInput').select2().val() != null && $('#CategoryInput').select2().val().trim() != '' && $('#CategoryInput').select2().val() != '0') {
    	
    	var categoryType = '5';
    	if($('#CategoryInput').select2().val() == '1')
    		categoryType = '2';
    	else if($('#CategoryInput').select2().val() == '2')
    			categoryType = '0';
    	else if($('#CategoryInput').select2().val() == '3')
    		categoryType = '1';
    	
        if (documentCondition != '') {
            documentCondition += " and  doc_inout ='" + categoryType + "'";
        } else {
            documentCondition = "doc_inout ='" + categoryType + "'";
        }
    }
    
    var departments = document.getElementById("userDepartments").value;
    var sessionUser = $('#username').val();
    var array  = departments.split(",")
    var searchAll = document.getElementById("searchAll").value;
    var searchAllPrivate = document.getElementById("searchAllPrivate").value;
    var accessAll = document.getElementById("accessAll").value;
    
    if (documentCondition != '') {
    	documentCondition += " and ((DOC_SECRT <=  "+ $("#PrivacyInputHidden").val() + " and doc_id in (select doc_id from IOMS_HIST0815 where DEP_TO in("+departments+") or DEP_FROM IN ("+departments+") )) ";
    }
    else
	{
    	documentCondition += " ((DOC_SECRT <=  "+ $("#PrivacyInputHidden").val() + " and doc_id in (select doc_id from IOMS_HIST0815 where DEP_TO in("+departments+") or DEP_FROM IN ("+departments+") )) ";
	}
    
    if(searchAllPrivate == '1')
	{
    	documentCondition += " OR (doc_id in (select doc_id from IOMS_HIST0815))";
	}
	else
	{
		if(searchAll == '1')
		{
			documentCondition += " OR (doc_id in (select doc_id from IOMS_HIST0815 where DOC_SECRT = 1))";
		}
	}
    
    documentCondition += ")";
    
    return documentCondition;
}

function ShowHide()
{
	if(open)
		{
		 $('#tb_Actions').show(); 
		 $('#FullSearchPage').show();
		 $('#grid_ifr').hide();
		}
	else
	{
		 $('#tb_Actions').hide(); 
		 $('#FullSearchPage').hide();
		 $('#grid_ifr').show();
	}
}

function Search() {
	if(ValidateSearchClick()){
		setTimeout(function () {
	    FromMail = false;
	    var delegateUserId = '0';
	    if ($('#DelegatedUserInput').select2().val() != '' && $('#DelegatedUserInput').select2().val() != null) {
	        delegateUserId = $('#DelegatedUserInput').select2().val();
	    }
	    SelectedIndex = null;
	    Store = [];
	
	    var where = (isByDocumentId ? " {DocumentId} IN (" + joinedDocIds + ")" : WhereStatement());
	    isByDocumentId = false;
	    joinedDocIds = "";
	    if (typeof (where) != "boolean") {
	        if (where != '') {
	
	            var dat = {};
	            dat.token = document.getElementById("TokenHidden").value;
	            dat.delegatedUserGctId = delegateUserId;
	            dat.where = where;
	            dat.recordNumber = 0;
	            dat.pageSize = 501;
	            var postedData = JSON.stringify(dat.where);
	            GetHomeParentWindow(window).ShowMask();
	            document.getElementById('grid_ifr').name=where;
	            var LanguageHidden = $("#LanguageHidden").val();
	
	            var url = "ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeName=IOMS_HIST0815_VIEW&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&auditOperation=advancedsearch&disableHeaderWhere=true";
	            document.getElementById("grid_ifr").src=url
	            GetHomeParentWindow(window).HideMask();
	            $("#DisplaySearchResult").show();
	            isOpened = false;
	            MaximizeSearchResults();
	        } else {
	            Alert(resources_FillSearchCriteria);
	        }
	    }
		}, 500);
	}
	else{Alert(resources_FillSearchCriteria);}
}

function GetColumnsFromDb(data) {
    var columns = [];
    columns.push({
        "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });

    columns.push({
        "title": '',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });
    for (var i = 0; i < data.length; i++) {
        columns.push({
            title: eval(data[i].Text),
            data: data[i].Name,
            searchable: data[i].Searchable,
            type: data[i].Type,
            visible: data[i].ShowColumn
        });
    }
    return columns;
}

function Clear() {
    $("#DelegatedUserInput").select2().val('0').trigger("change");

    if (!isDeliveryNoteSearch()) {
        $('#ReferenceNumberInput').val('');
        $('#SummaryInput').val('');
//        $("#SendingEntityInput").select2().val('0').trigger("change");
//        $("#ReceivingEntityInput").select2().val('0').trigger("change");
//        $("#RegisteringEntityInput").select2().val('0').trigger("change");
        $('#SubjectInput').val('');
        $('#PhoneNumberInput').val('');
        $('#RemarkInput').val('');
        $('#FileNbInput').val('');
//        $('#ReferenceNumberInput2').val('');
        $('#ReferenceNumberInput3').val('');
//        $('#ReferenceNumberInput4').val('');
        $('#ExReferenceNumberInput').val('');
        $('#SecretNumberInput').val('');
        $('#NationalIDInput').val('');
        $('#FromCreatedate').val('');
        $('#ToCreatedate').val('');
        $('#FromExRefdate').val('');
        $('#ToExRefdate').val('');
        $("#LinkedCorrespondenceInput").val('');
        $("#CategoryInput").select2().val('0').trigger("change");
        $("#DocumentTypeInput").select2().val('0').trigger("change");
        $("#ServiceTypeInput").select2().val('0').trigger("change");
        $("#IdTypeInput").select2().val('0').trigger("change");
        $("#EditedByInput").select2().val('0').trigger("change");
        $("#SignedByInput").select2().val('0').trigger("change");
        $("#MainSubjectInput").select2().val('0').trigger("change");
        $("#ClassificationFolderInput").select2().val('0').trigger("change");
        $("#SecSubjectInput").select2().val('0').trigger("change");
        $("#CreatorIDInput").select2().val('0').trigger("change");
        $("#ClassificationInput").select2().val('0').trigger("change");
        $("#PrivacyInput").select2().val('0').trigger("change");
        $("#PurposeInput").select2().val('0').trigger("change");
        
        
        $("#cmbFromTransferInt").val('').trigger('change');
        $("#cmbToTransferInt").val('').trigger('change');
        $("#cmbFromTransferExt").val('').trigger('change');
        $("#cmbToTransferExt").val('').trigger('change');
        
//        $("#TransferfromInput").select2().val('0').trigger("change");
//        $("#TransferToInput").select2().val('0').trigger("change");
        $("#StatusInput").select2().val('0').trigger("change");
        $('#ContentSearchInput').val('');
    } else {
        ClearDeliveryNoteSearch();
    }
    $('#footerDiv').html('');
    BuildGridHeader();
    $('#NameInput').val('');
    $('#IDInput').val('');
    $('#RegistrationNumberInput').val('');
    $("#div_TabsIframes").slideDown("medium", function () {
        var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - (isDelegationSearch() ? document.getElementById('DelegationDropDown').clientHeight : 0);
        $("#DisplaySearchResult").css("height", calculatedHeight);
        $("#DisplaySearchResult").hide();
    });
}

function Paging(number) {
    var recordCount = $('#PageNumber').val();
    var pageNumber = number * recordCount;
    $('#table tbody tr').each(function () {
        $(this).hide();
    });
    for (var z = pageNumber - recordCount; z < pageNumber ; z++) {
        if ($('#trbody_' + z).length > 0) {
            $('#trbody_' + z).show();
        }
    }
}


function VisualTrack() {
	
	var table = document.getElementById("grid_ifr").contentWindow.table;
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length == 1) {
        	
        	 var url = showPage +"Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + (selectedRow[0].FOLDER_ID);
             window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
	
	    /*var data = table.rows('.selected').data()[0];
           // var url = showPage + "Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + selectedRow[0].BaseDocument.DocumentId;
	    var url = "Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + selectedRow[0].FOLDER_ID;
	    var title = resources_ESVisualTracker + " | " + selectedRow[0].REFERENCE_NUMBER + " (" +
            selectedRow[0].BaseDocument.DocumentCategory.Name + ")";
	    // window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
             window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), title, false, false, undefined, "visualTrackerClass");
        */} else {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
        }
}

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
        "title": resources_ReferenceNumber,
        "data": 'BaseDocument.ReferenceNumber',
        "type": "text",
        "searchable": true,
        "visible": true
    });

    columns.push({
        "title": resources_Subject,
        "data": 'BaseDocument.Subject',
        "type": "text",
        "searchable": true,
        "visible": true
    });

    columns.push({
        "title": resources_SendingEntity,
        "data": 'BaseDocument.Sender.FullName',
        "searchable": true,
        "type": "SenderName",
        "visible": true
    });

    columns.push({
        "title": resources_ReceivingEntity,
        "data": 'BaseDocument.Recipient',
        "searchable": true,
        "type": "DocumentMultipleRecipient",
        "visible": true
    });

    columns.push({
        "title": resources_From,
        "data": 'TransferSentByStructure.FullName',
        "searchable": true,
        "type": "correspondenceFrom",
        "visible": true
    });

    columns.push({
        "title": resources_To,
        "data": 'TransferReceivedByStructure.FullName',
        "searchable": true,
        "type": "correspondenceTo",
        "visible": true
    });

    columns.push({
        "title": resources_Date,
        "data": 'BaseDocument.DocumentDate',
        "searchable": true,
        "type": "date",
        "visible": true
    });

    columns.push({
        "title": resources_Category,
        "data": 'BaseDocument.DocumentCategory.Name',
        "searchable": true,
        "type": "DocumentCategory",
        "visible": true
    });

    columns.push({
        "title": resources_Purpose,
        "data": 'Purpose.Text',
        "searchable": true,
        "type": "text",
        "visible": true
    });

    return columns;
}

var isOpened = false;
function MaximizeSearchResults() {
    if (isOpened) {
       // $('#DisplaySearchResult').css('height', 'calc(100% - 42px)');
        $('#tb_Actions').css('display', 'block');
        $('#FullSearchPage').css('height', 'calc(100% - 42px)');
        $('#SearchDataTable_wrapper').css('height', 'calc(100% - 22px)');
        $('.TabbedForm').css('display', 'block');
        $('.TabbedForm').css('height', '91%');
        $('#site-toolbarId').css('display', 'none');
        if (isDelegationSearch() != "") {
            $('.DelegationDropDown').css('display', 'block');
        }
        $("#div_TabsIframes").slideDown("medium", function () {
            ShowSearchResultsBlock();
        });
        $("#ResultsIcon").addClass("icon-maximizeSearch");
        $("#ResultsIcon").removeClass("icon-minimizeSearch");
        $("#ResultsIcon").parent().addClass("Alone");
        if (isDelegationSearch() != "") {
            $("#ResultsIcon").attr('title', resources_DelegationList);
        } else {
            $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);
        }

        isOpened = false;
    } else {
        if (isDelegationSearch() != "") {
            $("#ResultsIcon").attr('title', resources_DelegationList);
        } else {
            $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        }
        $('#DisplaySearchResult').css('height', '100%');
        $('#tb_Actions').css('display', 'none');
        $('#FullSearchPage').css('height', '100%');
        $('#SearchDataTable_wrapper').css('height', 'calc(100% - 2px)');
        $('.TabbedForm').css('display', 'none');
        if (isDelegationSearch() != "") {
            $('.DelegationDropDown').css('display', 'none');
        }
        $("#div_TabsIframes").slideUp("medium", function () {
            ShowSearchResultsBlock();
        });
        $("#ResultsIcon").removeClass("icon-maximizeSearch");
        $("#ResultsIcon").addClass("icon-minimizeSearch");
        $("#ResultsIcon").parent().removeClass("Alone");
        $('#site-toolbarId').css('display', 'block');
        if (isDelegationSearch() != "") {
            $("#ResultsIcon").attr('title', resources_DelegationList);
        } else {
            $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        }
        isOpened = true;
    }
}

function ShowSearchResultsBlock() {
//    if ($("#MailDataTable").find("tr").length > 0) 
//    {
	    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
	    $("#DisplaySearchResult").css("height", calculatedHeight);
	    $("#DisplaySearchResult").show();
//    } 
//    else 
//    {
//    	
////        $("#DisplaySearchResult").hide();
//    }
}
function ToggleSearchResultsBlock() {
    if ($("#SearchDataTable").find("tr").length > 0) {
        if (isOpened) {
            //if ($(window).height() < 767) {
            //if (document.getElementById('div_TabsIframes').clientHeight > document.getElementById('TabbedForm').clientHeight) {
            //$("#TabbedForm").css("height", "calc(100% - 42px)");
            //$("#DisplaySearchResult").css("height", "42px");
            //$("#DisplaySearchResult > .inbox_Menu > .site-toolbar").hide();
            //$("#TabbedForm, #DisplaySearchResult").show();
            //isOpened = false;
            //} else {
            //$("#TabbedForm").css("height", "auto");
            $("#TabbedForm, #DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            //if (isDeliveryNoteSearch()) {
            //    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
            //    $("#DisplaySearchResult").css("height", calculatedHeight);
            //} else {
            $("#TabbedForm").css("height", "calc(100% - 42px)");
            $("#DisplaySearchResult").css("height", "42px");
            $("#DisplaySearchResult #tb_GridActions #site-toolbarId").hide();
            //};
            isOpened = false;
            //}
        } else {
            $("#DisplaySearchResult").css("height", "100%");
            $("#DisplaySearchResult #tb_GridActions #site-toolbarId").show();
            $("#DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            $("#TabbedForm").hide();
            isOpened = true;
        }
    } else {
        $("#TabbedForm").css("height", "100%");
        $("#TabbedForm").show();
        $("#DisplaySearchResult").hide();
        isOpened = false;
    }
}

function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'AdvancedSearch.html', '0', '0', 'apps/ctsc/images/Resources/', 'tb_GridActions');
}

function Transfer() {
	var table = document.getElementById("grid_ifr").contentWindow.table;
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 0) {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
    else {
    	 if (selectedRow.length == 1) {
		    		 var delegate = '';
		    	        var delegateDep = '';
		    	        var transferIds = [];
		    	        var documentIds = [];
		    	        var categoryIds = [];
		    	        var statusIds = [];

    	            var data = selectedRow[0];
    	            if(data.TRANSFER_STATUS == 'Closed'){
    	            	//aaa issue 156 ->
    	            	Alert(resources_cantTransferAcompletedCorrespondance);
    	            	//aaa issue <- 156
                        return;
    	            }
    	            var isValid = false;
    	            if (data.IsLocked == 'true') {
    	                var receiverName = '';
    	                if (data.TransferReceivedByUser != null && data.TransferReceivedByUser.GctId!=null) {
    	                    gctId = data.TransferReceivedByUser.GctId;
    	                    receiverName = data.TransferReceivedByUser.FullName;
    	                    if (gctId == $('#ContactGcIdHidden').val()) {
    	                        isValid = true;
    	                    }
    	                    else {
    	                        Alert(resources_LockedBy + receiverName);
    	                        return;
    	                    }
    	                }
    	            } else {
    	                isValid = true;
    	            }
    	            if (isValid) {
    	                var gctId = '';
    	                if (data.TransferReceivedByUser != null && data.TransferReceivedByUser.GctId!=null) {
    	                    gctId = data.TransferReceivedByUser.GctId;
    	                }
    	                if (data.TRANSFER_PURPOSE_ID != 29 && data.TRANSFER_TYPE != 'CC') {
    	                    transferIds.push(data.TRANSFER_ID);
    	                    var documentId = data.FOLDER_ID;
    	                    documentIds.push(documentId);
    	                    statusIds.push(data.TRANSFER_STATUS)
    	                    var categoryId = data.TYPE;
    	                    categoryIds.push(categoryId);
    	                } else {
    	                    Alert(resources_CannotTransferCcedAlert);
    	                    return;
    	                }
    	            }
    	       /* var url = showPage + 'Templates/TranfersForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds.join(",") + '&CategoryIds=' + categoryIds.join(",") + "&delegationGctId=" + delegate + '&AdvancedSearch=1';
    	        //console.log(url);
    	        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_MultipleTransfer, false, false);*/
    	        
    	        var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName=' + GetQueryString('FrameName') + '&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusId=' + statusIds.join(",") + '&CategoryId=' + categoryIds.join(",") + "&delegationGctId=" + delegate + "&delegationDeptId=" + delegateDep;
    	        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, resources_MultipleTransfer, false, false);
    	 }
    	 else
    	{
    		 window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    	}
    }
}

function Deactivate() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length != 1) {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
    else {
        window.parent.ShowConfirmation(resources_Deactivate, resources_DeactivateConfirmation + '"' + selectedRow[0].BaseDocument.ReferenceNumber + '" ?', function (inputValue) {
            if (inputValue === false) {
                window.parent.ShowAlert('error', resources_Warning, "Empty Field");
            } else {
                var data = table.rows('.selected').data()[0];
                var documentId = data.BaseDocument.DocumentId;
                var deactivatedBy = $('#ContactGcIdHidden').val();
                var u = document.getElementById("ActionsUrlHidden").value + 'Deactivate&token=' + document.getElementById("TokenHidden").value +
                        '&documentId=' + documentId +
                        '&deactivatedBy=' + deactivatedBy;
                $.ajax({
                    url: u
                }).then(function () {
                    Search();
                    window.parent.RefreshTree();
                });
            }
        });
    }
        setTimeout(function () { $(".sweet-alert .sa-button-container button").blur(); }, 300);
        if ($(".sweet-alert .sa-button-container button.cancel").is(":visible")) {
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                $(".sweet-alert .sa-button-container button.confirm").css("float", "right");
                $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 14% 0 2%");
            } else {
                $(".sweet-alert .sa-button-container button.confirm").css("float", "left");
                $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 2% 0 14%");
            }
        } else {
            $(".sweet-alert .sa-button-container button.confirm").css("float", "none");
            $(".sweet-alert .sa-button-container button.confirm").css("margin", "0 0 0 0");
        }
    }

function EditTransferSearch() {
	//Bug -- 2017-01-16_12-09-35 [JMS] -- 
	var table = document.getElementById("grid_ifr").contentWindow.table;
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length != 1) {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
    else {
        var row = table.rows('.selected').data()[0];
        var documentId = row.FOLDER_ID;
        var categoryId = row.TYPE;
        var transferId = row.TRANSFER_ID;
        var statusId = row.TRANSFER_STATUS;
        var LanguageHidden = $('#LanguageHidden').val();
        var folderView = "CSFOLDER_"+categoryId.toUpperCase()+"_"+LanguageHidden.toUpperCase();
        
        var openDirect;
        if (statusId == "Inbox") {
            var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=false" + "&StatusId="+statusId+'&FolderView=' + folderView;
            window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_Search, false, false);
            return;
        }
        else{
          var msg = resources_CorrespondenceNotAvailabeForEdit;
          window.parent.ShowConfirmation(resources_Edit, msg, function () {
              var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=true" + "&StatusId="+statusId+'&FolderView=' + folderView;;
              window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_Search, false, false);
          }, null, true);
        }
      //Bug -- 2017-01-16_12-09-35 [JMS] -- 
        
//        var u = document.getElementById("ActionsUrlHidden").value + 'checkCorrespondence&token=' + document.getElementById("TokenHidden").value + '&documentId=' + documentId;
//        //console.log(u);
//        $.ajax({
//            url: u,
//            cache: false
//        }).then(function (result) {
//            //console.log(result);
//            if (result == 0) {
//                var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=false" + "&StatusId=1";
//                window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_Search, false, false);
//            }
//            else {
//                var receivers = result.split(',');
//                var receiversWithoutDuplicate = [];
//                for (var i = 0; i < receivers.length; i++) {
//                    if (receiversWithoutDuplicate.indexOf(receivers[i]) == -1)
//                        receiversWithoutDuplicate.push(receivers[i]);
//                }
//                //console.log(receivers);
//                //console.log(receiversWithoutDuplicate);
//                var msg = resources_CorrespondenceNotAvailabe + " " + receiversWithoutDuplicate.join(' ; ') + " " + resources_DoYouWantToContinue;
//                window.parent.ShowConfirmation(resources_Edit, msg, function () {
//                    var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=false" + "&StatusId=1";
//                    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_Search, false, false);
//                }, null, true);
//            }
//        });

    }
}

function SaveQuery() {
    var where = WhereStatement();
    var validDeliveryNote=ValidateDeliveryNoteSearch();
    if (typeof (where) != "boolean" || validDeliveryNote) {
        if (where != '' || validDeliveryNote) {

            var savedQuery = '';
            if ($('#ReferenceNumberInput').val() != '') {
                savedQuery = "ReferenceNumberInput;" + $("#ReferenceNumberInput").val() + ";text$";
            }

            if ($('#SubjectInput').val() != '') {

                if (savedQuery != '') {
                    savedQuery += "SubjectInput;" + $('#SubjectInput').val() + ";text$";
                } else {
                    savedQuery = "SubjectInput;" + $('#SubjectInput').val() + ";text$";
                }
            }
            
            if ($('#PhoneNumberInput').val() != '') {
            	
            	if (savedQuery != '') {
            		savedQuery += "PhoneNumberInput;" + $('#PhoneNumberInput').val() + ";text$";
            	} else {
            		savedQuery = "PhoneNumberInput;" + $('#PhoneNumberInput').val() + ";text$";
            	}
            }
            
            if ($('#RemarkInput').val() != '') {
            	
            	if (savedQuery != '') {
            		savedQuery += "RemarkInput;" + $('#RemarkInput').val() + ";text$";
            	} else {
            		savedQuery = "RemarkInput;" + $('#RemarkInput').val() + ";text$";
            	}
            }
            
            if ($('#FileNbInput').val() != '') {
            	
            	if (savedQuery != '') {
            		savedQuery += "FileNbInput;" + $('#FileNbInput').val() + ";text$";
            	} else {
            		savedQuery = "FileNbInput;" + $('#FileNbInput').val() + ";text$";
            	}
            }

            if ($('#LinkedCorrespondenceInput').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "LinkedCorrespondenceInput;" + $('#LinkedCorrespondenceInput').val() + ";text$";
                } else {
                    savedQuery = "LinkedCorrespondenceInput;" + $('#LinkedCorrespondenceInput').val() + ";text$";
                }
            }

            if ($('#SummaryInput').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "SummaryInput;" + $('#SummaryInput').val() + ";text$";
                } else {
                    savedQuery = "SummaryInput;" + $('#SummaryInput').val() + ";text$";
                }
            }

            if ($('#RegistrationNumberInput').val() != '') {

                if (savedQuery != '') {
                    savedQuery += "RegistrationNumberInput;" + $('#RegistrationNumberInput').val() + ";text$";
                } else {
                    savedQuery = "RegistrationNumberInput;" + $('#RegistrationNumberInput').val() + ";text$";
                }
            }

            if ($('#NameInput').val() != '') {

                if (savedQuery != '') {
                    savedQuery += "NameInput;" + $('#NameInput').val() + ";text$";
                } else {
                    savedQuery = "NameInput;" + $('#NameInput').val() + ";text$";
                }
            }

            if ($('#IDInput').val() != '') {

                if (savedQuery != '') {
                    savedQuery += "IDInput;" + $('#IDInput').val() + ";text$";
                } else {
                    savedQuery = "IDInput;" + $('#IDInput').val() + ";text$";
                }
            }

//            if ($('#ReferenceNumberInput2').val() != '') {
//                if (savedQuery != '') {
//                    savedQuery += "ReferenceNumberInput2;" + $('#ReferenceNumberInput2').val() + ";text$";
//                } else {
//                    savedQuery = "ReferenceNumberInput2;" + $('#ReferenceNumberInput2').val() + ";text$";
//                }
//            }
//            
            if ($('#ReferenceNumberInput3').val() != '') {
            	if (savedQuery != '') {
            		savedQuery += "ReferenceNumberInput3;" + $('#ReferenceNumberInput3').val() + ";text$";
            	} else {
            		savedQuery = "ReferenceNumberInput3;" + $('#ReferenceNumberInput3').val() + ";text$";
            	}
            }
//            
//            if ($('#ReferenceNumberInput4').val() != '') {
//            	if (savedQuery != '') {
//            		savedQuery += "ReferenceNumberInput4;" + $('#ReferenceNumberInput4').val() + ";text$";
//            	} else {
//            		savedQuery = "ReferenceNumberInput4;" + $('#ReferenceNumberInput4').val() + ";text$";
//            	}
//            }
            
            if ($('#SecretNumberInput').val() != '') {
            	
            	if (savedQuery != '') {
            		savedQuery += "SecretNumberInput;" + $('#SecretNumberInput').val() + ";text$";
            	} else {
            		savedQuery = "SecretNumberInput;" + $('#SecretNumberInput').val() + ";text$";
            	}
            }
            
            if ($('#ExReferenceNumberInput').val() != '') {
            	if (savedQuery != '') {
            		savedQuery += "ExReferenceNumberInput;" + $('#ExReferenceNumberInput').val() + ";text$";
            	} else {
            		savedQuery = "ExReferenceNumberInput;" + $('#ExReferenceNumberInput').val() + ";text$";
            	}
            }
            
            if ($('#NationalIDInput').val() != '') {
            	if (savedQuery != '') {
            		savedQuery += "NationalIDInput;" + $('#NationalIDInput').val() + ";text$";
            	} else {
            		savedQuery = "NationalIDInput;" + $('#NationalIDInput').val() + ";text$";
            	}
            }

            if ($('#CategoryInput').select2().val() != '' && $('#CategoryInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "CategoryInput;" + $('#CategoryInput').select2().val() + ";combo$";
                } else {
                    savedQuery = "CategoryInput;" + $('#CategoryInput').select2().val() + ";combo$";
                }
            }

            if ($('#DocumentTypeInput').select2().val() != '' && $('#DocumentTypeInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "DocumentTypeInput;" + $('#DocumentTypeInput').select2().val() + ";combo$";
                } else {
                    savedQuery = "DocumentTypeInput" + $('#DocumentTypeInput').select2().val() + ";combo$";
                }
            }

            if ($('#ServiceTypeInput').select2().val() != '' && $('#ServiceTypeInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "ServiceTypeInput;" + $('#ServiceTypeInput').select2().val() + ";combo$";
                } else {
                    savedQuery = "ServiceTypeInput;" + $('#ServiceTypeInput').select2().val() + ";combo$";
                }
            }
            
            if ($('#MainSubjectInput').select2().val() != '' && $('#MainSubjectInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "MainSubjectInput;" + $('#MainSubjectInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "MainSubjectInput;" + $('#MainSubjectInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#ClassificationFolderInput').select2().val() != '' && $('#ClassificationFolderInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "ClassificationFolderInput;" + $('#ClassificationFolderInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "ClassificationFolderInput;" + $('#ClassificationFolderInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#SecSubjectInput').select2().val() != '' && $('#SecSubjectInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "SecSubjectInput;" + $('#SecSubjectInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "SecSubjectInput;" + $('#SecSubjectInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#CreatorIDInput').select2().val() != '' && $('#CreatorIDInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "CreatorIDInput;" + $('#CreatorIDInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "CreatorIDInput;" + $('#CreatorIDInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#ClassificationInput').select2().val() != '' && $('#ClassificationInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "ClassificationInput;" + $('#ClassificationInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "ClassificationInput;" + $('#ClassificationInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#IdTypeInput').select2().val() != '' && $('#IdTypeInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "IdTypeInput;" + $('#IdTypeInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "IdTypeInput;" + $('#IdTypeInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#EditedByInput').select2().val() != '' && $('#EditedByInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "EditedByInput;" + $('#EditedByInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "EditedByInput;" + $('#EditedByInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#SignedByInput').select2().val() != '' && $('#SignedByInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "SignedByInput;" + $('#SignedByInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "SignedByInput;" + $('#SignedByInput').select2().val() + ";combo$";
            	}
            }
            
            if ($('#PrivacyInput').select2().val() != '' && $('#PrivacyInput').select2().val() != '0') {
            	if (savedQuery != '') {
            		savedQuery += "PrivacyInput;" + $('#PrivacyInput').select2().val() + ";combo$";
            	} else {
            		savedQuery = "PrivacyInput;" + $('#PrivacyInput').select2().val() + ";combo$";
            	}
            }

            if ($('#PurposeInput').select2().val() != '' && $('#PurposeInput').select2().val() != '0') {

                if (savedQuery != '') {
                    savedQuery += "PurposeInput;" + $('#PurposeInput').select2().val() + ";combo$";
                } else {
                    savedQuery = "PurposeInput;" + $('#PurposeInput').select2().val() + ";combo$";
                }
            }

//            if ($('#TransferfromInput').select2().val() != '' && $('#TransferfromInput').select2().val() != '0') {
//
//                if (savedQuery != '') {
//                    savedQuery += "TransferfromInput;" + $('#TransferfromInput').select2().val() + ";combo$";
//                } else {
//                    savedQuery = "TransferfromInput;" + $('#TransferfromInput').select2().val() + ";combo$";
//                }
//            }
//            if ($('#TransferToInput').select2().val() != '' && $('#TransferToInput').select2().val() != '0') {
//                if (savedQuery != '') {
//                    savedQuery += "TransferToInput;" + $('#TransferToInput').select2().val() + ";combo$";
//                } else {
//                    savedQuery = "TransferToInput;" + $('#TransferToInput').select2().val() + ";combo$";
//                }
//            }

            if ($('#StatusInput').select2().val() != '' && $('#StatusInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "StatusInput;" + $('#StatusInput').select2().val() + ";combo$";
                } else {
                    savedQuery = "StatusInput;" + $('#StatusInput').select2().val() + ";combo$";
                }
            }

            if ($('#ContentSearchInput').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "ContentSearchInput;" + $('#ContentSearchInput').val() + ";text$";
                } else {
                    savedQuery = "ContentSearchInput;" + $('#ContentSearchInput').val() + ";text$";
                }
            }
            if ($('#FromCreatedate').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "FromCreatedate;" + $('#FromCreatedate').val() + ";text$";
                } else {
                    savedQuery = "FromCreatedate;" + $('#FromCreatedate').val() + ";text$";
                }
            }

            if ($('#ToCreatedate').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "ToCreatedate;" + $('#ToCreatedate').val() + ";text$";
                } else {
                    savedQuery = "ToCreatedate;" + $('#ToCreatedate').val() + ";text$";
                }
            }
            if ($('#FromExRefdate').val() != '') {
            	if (savedQuery != '') {
            		savedQuery += "FromExRefdate;" + $('#FromExRefdate').val() + ";text$";
            	} else {
            		savedQuery = "FromExRefdate;" + $('#FromExRefdate').val() + ";text$";
            	}
            }
            
            if ($('#ToExRefdate').val() != '') {
            	if (savedQuery != '') {
            		savedQuery += "ToExRefdate;" + $('#ToExRefdate').val() + ";text$";
            	} else {
            		savedQuery = "ToExRefdate;" + $('#ToExRefdate').val() + ";text$";
            	}
            }

            if ($('#StatusDeliveryInput').select2().val() != '' && $('#StatusDeliveryInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "StatusDeliveryInput;" + $('#StatusDeliveryInput').select2().val() + ";combo;Delivery$";
                } else {
                    savedQuery = "StatusDeliveryInput;" + $('#StatusDeliveryInput').select2().val() + ";combo;Delivery$";
                }
            }

            if ($('#DeliveryDateFromInput').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "DeliveryDateFromInput;" + $('#DeliveryDateFromInput').val() + ";text;Delivery$";
                } else {
                    savedQuery = "DeliveryDateFromInput;" + $('#DeliveryDateFromInput').val() + ";text;Delivery$";
                }
            }

            if ($('#DeliveryDateToInput').val() != '') {
                if (savedQuery != '') {
                    savedQuery += "DeliveryDateToInput;" + $('#DeliveryDateToInput').val() + ";text;Delivery$";
                } else {
                    savedQuery = "DeliveryDateToInput;" + $('#DeliveryDateToInput').val() + ";text;Delivery$";
                }
            }


            if ($('#RecipientNameInput').select2().val() != '' && $('#RecipientNameInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "RecipientNameInput;" + $('#RecipientNameInput').select2().val() + ";combo;Delivery$";

                } else {
                    savedQuery = "RecipientNameInput;" + $('#RecipientNameInput').select2().val() + ";combo;Delivery$";
                }
            }

            if ($('#CourierInput').select2().val() != '' && $('#CourierInput').select2().val() != '0') {
                if (savedQuery != '') {
                    savedQuery += "CourierInput;" + $('#CourierInput').select2().val() + ";combo;Delivery$";
                } else {
                    savedQuery = "CourierInput;" + $('#CourierInput').select2().val() + ";combo;Delivery$";
                }
            }




            window.parent.messagePrompt(resources_SaveQuery, "", resources_QueryName, function (inputValue) {
                if (inputValue === false || inputValue === "") {
                    HideMask();
                } else {
                    if (ValidateStringCharacters(inputValue)) {
                        ShowMask();

                        var data = {
                            token: document.getElementById("TokenHidden").value,
                            name: inputValue,
                            query: savedQuery
                        };
                        var postedData = JSON.stringify(data);
                        $.ajax({
                            type: "POST",
                            url: document.getElementById("ActionsUrlHidden").value + 'AddQuery',
        					data : JSON.parse(postedData),
                            processData: true,
                            error: function (xhr) {
                            }
        					}).then(function () {
                                HideMask();
                                
                                $('#SavedSearchCriteriaInput').empty();
                                LoadSavedQueries();
                                Clear();
                              /*  if (window.parent.$("#SavedQueryTree").length == 0) {
                                    LoadSavedQueries();
                                    window.parent.resizeLeftTree();
                                    window.parent.$(".accordions .ul_accordion .li_accordion .a_accordion").click(function (event) {
                                        event.preventDefault();
                                        if (!window.parent.$($(this).attr("href")).is(":visible")) {
                                            window.parent.$("." + $(this).next().attr("class")).slideUp();
                                            window.parent.$($(this).attr("href")).slideDown();
                                            window.parent.$(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "url('apps/ctsc/images/Resources/Maximize.png') 5% no-repeat right");
                                            window.parent.$(this).css("background", "url('apps/ctsc/images/Resources/Minimize.png') 5% no-repeat right");
                                        }
                                    });
                                } else {
                                    window.parent.RefreshQueriesTree();
                                }*/
                                	window.parent.Alert(resources_SuccessfullySaved);

                            });
                        
                    } else {
                        Alert(resources_InvalidCharacters);
                    }
                }
            }, null, '', true);


        } else {
            Alert(resources_FillSearchCriteria);
        }
    }

}

function FillForm(nodeId) {
	
//    if (GetQueryString('NodeId', '') != '') {
//        var data = {
//            token: document.getElementById("TokenHidden").value,
//            id: GetQueryString('NodeId', '')
//        };
	if (nodeId != 0 && nodeId != undefined) {
        var data = {
            token: document.getElementById("TokenHidden").value,
            id: nodeId
        };
        var postedData = JSON.stringify(data);
        
        $.ajax({
        	type:"POST",
        	data:JSON.parse(postedData),
        	url:document.getElementById("ActionsUrlHidden").value +'getuserquery',
        	dataType: "json",
            processData: true
        	
        }).then(function(result){
            var inputs = result.GetUserQueryResult.Query.split('$');
            for (var i = 0; i < inputs.length; i++) {
                if (inputs[i] != '') {
                    if (inputs[i].split(';')[2] == 'text') {
                        $("#" + inputs[i].split(';')[0]).val(inputs[i].split(';')[1]);
                    }
                    if (inputs[i].split(';').length > 3 && inputs[i].split(';')[1] !== 'null' && inputs[i].split(';')[1] !== null && inputs[i].split(';')[1] !== undefined && inputs[i].split(';')[1] !== "undefined") {
                        $('#Li_DeliveryNote').click();
                    }
                    if (inputs[i].split(';')[2] == 'combo') {
                        if (inputs[i].split(';')[1] != undefined && inputs[i].split(';')[1] != null && inputs[i].split(';')[1] != "undefined") {
                            $("#" + inputs[i].split(';')[0]).select2().val(inputs[i].split(';')[1]);
                        }
                    }
                }
            }
            GetHomeParentWindow(window).HideMask();
//            LoadSavedQueries();
//            GlobalSearchFunction();
        	
        }).fail(function(xhr){
        	GetHomeParentWindow(window).HideMask();
            Alert(resources_CallFailed);
        });
        
    }
	else
	{
		Clear();
	}
	setDefaultHijriYear();
}

var isByDocumentId = false;
var joinedDocIds = "";
function GetSignedByMe() {

    var delegateUserId = '0';
    if (isDelegationSearch() != "") {
        if ($('#DelegatedUserInput').select2().val() != '') {
            delegateUserId = $('#DelegatedUserInput').select2().val();
        } else {
            Alert(resources_SelectdDelegatedUser);
            return;
        }
    }
    isByDocumentId = true;
    var url = document.getElementById("ActionsUrlHidden").value + 'GetSignedFileByMe';
    var postedData = JSON.stringify({
        token: document.getElementById("TokenHidden").value,
        delegatedUserId: delegateUserId
    });
    GetHomeParentWindow(window).ShowMask();
    CallWebMethod(url, postedData, function (retVal) {
        joinedDocIds = "";
        for (var i = 0; i < retVal.GetSignedFileByMeResult.length; i++) {
            if (i == retVal.GetSignedFileByMeResult.length - 1) {
                joinedDocIds += retVal.GetSignedFileByMeResult[i].split("=")[1];
            } else {
                joinedDocIds += retVal.GetSignedFileByMeResult[i].split("=")[1] + ",";
            }
        }
        if (joinedDocIds === "") {
            joinedDocIds = "0";
        }
        Search();
        GetHomeParentWindow(window).HideMask();
    }, function (fail) {
        GetHomeParentWindow(window).HideMask();
    });
}

function DispatchLetter() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var url = "Templates/DispatchLetter.aspx?DocumentId=" + data.BaseDocument.DocumentId + '&Subject=' + data.BaseDocument.Subject;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 600, resources_DispatchLetter, false, false);
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function DispatchLetterAttachments(withAttachments) {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var url = "Templates/DispatchLetter.aspx?DocumentId=" + data.BaseDocument.DocumentId + '&Subject=' + data.BaseDocument.Subject + '&withAttachments=' + withAttachments;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 600, resources_DispatchLetter, false, false);
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

//function DailyReport() {
//    var delegateUserId = '0';
//    var where = "   CONVERT(VARCHAR(10), {TransferDate},101) = CONVERT(VARCHAR(10),GETDATE(),101)";
//    where += " and $ {Status} != 67";
//    var dat = {};
//    dat.token = document.getElementById("TokenHidden").value;
//    dat.delegatedUserGctId = delegateUserId;
//    dat.where = encodeURI(where);
//    dat.recordNumber = 0;
//    dat.pageSize = 501;
//    var postedData = JSON.stringify(dat);
//
//    GetHomeParentWindow(window).ShowMask();
//    $.ajax({
//        type: "POST",
//        url: document.getElementById("ActionsUrlHidden").value + 'AdvancedSearchGlobal',
//        data: JSON.parse(postedData),
//      //  contentType: "application/json; charset=utf-8",
//        dataType: "json",
//        processData: true
//    }).then(function (result) {
//        GetHomeParentWindow(window).HideMask();
//        var data = result.AdvancedSearchGlobalResult.data;
//        $("#DisplaySearchResult").show();
//        var columns = [];
//        columns = GetColumns(data);
//        if ($('#SearchDataTable tbody tr').length > 0) {
//            var table = $('#SearchDataTable').DataTable();
//            table.destroy();
//            $('#SearchDataTable').empty();
//        }
//        //var nodeId = $("#NodeIdHidden").val();
//        //BuildDataGrid(columns, data, "SearchDataTable", nodeId);
//        BuildDataGrid(columns, data, "SearchDataTable");
//        isOpened = false;
//        MaximizeSearchResults();
//    }).fail(function (xhr) {
//        GetHomeParentWindow(window).HideMask();
//        Alert(resources_CallFailed);
//    });
//
//}

var filterText = "";

function FilterByStatus(isAll, isOverdue, isCced, isNew, isRead) {
    overDueFilter = isOverdue;
    CCedFilter = isCced;
    newFilter = isNew;
    readFilter = isRead;
    allFilter = isAll;
    myLettersFilter = false;
    $("#SearchDataTable").DataTable().draw();
}

var allFilter = true;
var statusSearch = "";

function ShowAll() {
    FilterByStatus(true, false, false, false, false);
}

var readFilter = false;

function ShowRead() {
    FilterByStatus(false, false, false, false, true);
}

var newFilter = false;

function ShowNew() {
    FilterByStatus(false, false, false, true, false);
}

var CCedFilter = false;

function ShowCced() {
    FilterByStatus(false, false, true, false, false);
}

var overDueFilter = false;

function ShowOverdue() {
    FilterByStatus(false, true, false, false, false);
}

var myLettersFilter = false;
function ShowMyLetters() {
    myLettersFilter = true;
    $("#SearchDataTable").DataTable().draw();
}

$.fn.dataTable.ext.search.push(
    function (settings, data, dataIndex) {
        var transferDueDate = new Date(1900, 1, 1);
        if (settings.aoData[dataIndex]._aData.TransferDueDate != '' && settings.aoData[dataIndex]._aData.TransferDueDate != null) {
            transferDueDate = new Date(settings.aoData[dataIndex]._aData.TransferDueDate.match(/\d+/)[0] * 1);
        }
        var currentDate = new Date();
        var isCced = settings.aoData[dataIndex]._aData.Purpose.Value == 29;
        var isRead = settings.aoData[dataIndex]._aData.IsRead;

        var isValidFilter = false;

        if (transferDueDate.setHours(0, 0, 0, 0) < currentDate.setHours(0, 0, 0, 0) && overDueFilter) {
            isValidFilter = true;
        }
        if (isCced && CCedFilter) {
            isValidFilter = true;
        }
        if (isRead && readFilter) {
            isValidFilter = true;
        }
        if (!isCced && myLettersFilter) {
            isValidFilter = true;
        }
        if (!isRead && newFilter) {
            isValidFilter = true;
        }
        if (allFilter) {
            isValidFilter = true;
        }
        if (isValidFilter) {
            if (filterText != '') {
                isValidFilter = false;
                for (var i = 0; i < generalSearchIndexes.length; i++) {
                    if (data[generalSearchIndexes[i]].toLowerCase().indexOf(filterText.toLowerCase()) > -1) {
                        isValidFilter = true;
                    }
                }
            } else {
                isValidFilter = true;
            }
        }
        return isValidFilter;
    }
);
//function AdvancedSearchCategoryChanged(element) {
//    if ($(element)[0].checked) {
//        $("#SendingEntityLabelTd").hide();
//        $("#SendingEntityInputTd").hide();
//    } else {
//        $("#SendingEntityLabelTd").show();
//        $("#SendingEntityInputTd").show();
//    }
//}

function ClosePreview() {
    $("#PreviewDiv").hide();
    $("#GridControlDiv").show();
    togglePreview = true;
    $("#GridControlDiv").css("width", "100%");
    ReDrawGridColumns();
    ResizeToolbarButtons();
}
$(window).resize(function () {
    ResizeActionToolbar();
});

function ResizeActionToolbar() {
    if (document.getElementById("tb_Actions").clientHeight > 42) {
        while (document.getElementById("tb_Actions").clientHeight > 42) {
            var liElement = $("#tb_Actions > .site-toolbar > li:not(.has-children):last").detach();
            $(liElement).find("i").hide();
            $("#MoreOptionsList").append($(liElement));
        }
    } else {
        var liElement;
        while ($("#MoreOptionsList > li").length > 0) {
            liElement = $("#MoreOptionsList > li:first-child").detach();
            $(liElement).find("i").show();
            $("#tb_Actions > .site-toolbar").append($(liElement));
        }
        while (document.getElementById("tb_Actions").clientHeight > 42) {
            var liElement = $("#tb_Actions > .site-toolbar > li:not(.has-children):last").detach();
            $(liElement).find("i").hide();
            $("#MoreOptionsList").append($(liElement));
        }
    }
    if ($("#MoreOptionsList > li").length == 0) {
        $("#MoreDropdown").hide();
    } else {
        var liElement = $("#MoreDropdown").detach();
        $("#tb_Actions > .site-toolbar").append($(liElement));
        $("#MoreDropdown").show();
    }

    $('#tb_Actions ul > li.has-children > a').click(function () {
        $(this).parent().siblings().find('ul').slideUp(300);
        $(this).next('ul').stop(true, false, true).slideToggle(300);
        return false;
    });
}

function LoadSavedQueries() {
    var postedData = JSON.stringify({
        token: $("#TokenHidden").val()
    });
    
    $.ajax({
    	type:"POST",
    	url:document.getElementById("ActionsUrlHidden").value + 'savedqueries',
    	data:JSON.parse(postedData),
    	dataType:"json",
    	processData: true
    }).then(function(result)
     {
    	
    	//Bug 2017-01-16_11-52-53  -- [JMS] -- Always show the search criteria dropdown
//    	if(result.SavedQueriesResult.length == 0)
//    	{
//    		$("#SavedSearchCriteriaInput").hide();
//    	}
//    	else
//    	{
//    		$("#SavedSearchCriteriaInput").show();
            var savedQueries = [];
            savedQueries.push({ id: '0', text: resources_savedSearchCriteria, selected: true });
            for (var i = 0; i < result.SavedQueriesResult.length ; i++) {
                var queryName = result.SavedQueriesResult[i].Name;
                //if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                //    queryName = data[i].FullNameAr;
                //}
                savedQueries.push({ id: result.SavedQueriesResult[i].Id, text: queryName });
            };
            $('#SavedSearchCriteriaInput').select2({
                data: savedQueries,
                placeholder: resources_savedSearchCriteria,
                allowClear: true
            });

            $('#SavedSearchCriteriaInput').change(function () {
            	var savedCriteriaInputVal = $('#SavedSearchCriteriaInput').select2().val();
                FillForm(savedCriteriaInputVal);
            }).trigger('change');

            GetHomeParentWindow(window).HideMask();
    	//}
     }
    ).fail(function(xhr){
    	GetHomeParentWindow(window).HideMask();
        Alert(resources_CallFailed);
    });
}

function DeleteSavedCriteria() {
    if ($('#SavedSearchCriteriaInput').select2().val() != 0) {
    	//2017-01-16_15-05-55 -- [JMS]
    	var questionMark = '?';
    	if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
    		questionMark = '؟';
    	}
    	window.parent.ShowConfirmation(resources_DeleteQuery, resources_delete_conf_without_mark + " "+$('#SavedSearchCriteriaInput').select2('data')[0].text + '" ' + questionMark, function () {
            var data = {
                token: document.getElementById("TokenHidden").value,
                id: $('#SavedSearchCriteriaInput').select2().val()
            };
            var postedData = JSON.stringify(data);
            
            $.ajax({
            	type:"POST",
            	url:document.getElementById("ActionsUrlHidden").value + 'deletequery',
            	data:JSON.parse(postedData),
            	dataType:"json",
            	processData: true
            }).then(function(result)
             {
            	$('#SavedSearchCriteriaInput').empty();
                LoadSavedQueries();
                Clear();
             }
            ).fail(function(xhr){
            	GetHomeParentWindow(window).HideMask();
                Alert(resources_CallFailed);
            });
            
        });
    }
}

function OpenLaserficheAttachment()
{
 
 var table = document.getElementById("grid_ifr").contentWindow.table;
 var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) 
    {
        var data = table.rows('.selected').data()[0];
          window.open(document.getElementById("ActionsUrlHidden").value + 'OpenLaserficheAttachment&token=' + document.getElementById("TokenHidden").value + '&folderId=' +data.FOLDER_ID);
       
    }
    else 
    {
     window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
 
}

function reviewCard()
{
	var table = document.getElementById("grid_ifr").contentWindow.table;
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].FOLDER_ID;
		
		console.log(selectedRows[0]);
		var reportName = "reviewCard";
        if(selectedRows[0].TYPE_ID == 'Outgoing')
        {
        	reportName += "_out";
        }
        else
        {
        	if(selectedRows[0].TYPE_ID == 'Internal')
            {
            	reportName += "_int";
            }
        }
		
		  var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];;
		/*window.parent.selectPrompt("resources_ChooseFileFormat",
						"",
						function(inputValue) {*/
							var paramNames = "folderCode,link,currentHijriDate";
							var paramValues = folderId+ ","+link + "," + currentHijriStr;
							var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
									+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="
									+ paramNames + "&paramValues="
									+ paramValues;
							window.open(url);
						/*});*/
	} 
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}

}

function VisualTrackingReport()
{
	var table = document.getElementById("grid_ifr").contentWindow.table;
	var selectedRows = table.rows('.selected').data();
	var link = "${sd.core-contextpath}";
	
	if (selectedRows.length == 1) 
	{
		var transferId = selectedRows[0].TRANSFER_ID;
		var folderId = selectedRows[0].FOLDER_ID;
		  var date = new Date();
	        var res = convertDates('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	        var currentHijriStr = res;
		var paramNames = "transferIds,folderIds,username,depName,fullName,currentHijriDate";
		var paramValues = transferId+ ","+ folderId + "," + document.getElementById("ContactGcIdHidden").value+","+document.getElementById("currentDepartment").value + "," + "${se.ctsUserFullName}" + "," + currentHijriStr;
			
		console.log(paramValues);
		var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
				+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=VisualTrackingReport&paramNames="
				+ paramNames + "&paramValues="
				+ paramValues;
		window.open(url);
		
	}
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	}
}

function FillInternal() 
{
	var url = document.getElementById("ActionsUrlHidden").value;
    if (GetQueryString('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'addressbookallinternalstructuresandcontacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbFromTransferInt').select2({
        data: []
    });
    
    $('#cmbToTransferInt').select2({
    	data: []
    });
    
    $('#cmbToTransferInt').select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStru ,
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
            	transfersToIntContacts = [];
            	transfersToIntContacts.push({ id: '0', text: " ", selected: true });
        		var delegationGctId = GetQueryString('delegationGctId');
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
        	            }
                   }
                }
                return { results: transfersToIntContacts };
            },
            cache: true
        }
    });
    $('#cmbFromTransferInt').select2({
    	minimumInputLength: 1,
    	placeholder: TransferSearchStru ,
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
    			transfersToIntContacts = [];
    			transfersToIntContacts.push({ id: '0', text: " ", selected: true });
    			var delegationGctId = GetQueryString('delegationGctId');
    			for (var i = 0; i < result.length ; i++) {
    				if(result[i].Disabled!="true"){
    					//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
    					if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
    							&& result[i].Code != delegationGctId) {
    						var name = result[i].FullName;
    						if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
    							name = result[i].FullNameAr;
    						}
    						transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
    					}
    				}
    			}
    			return { results: transfersToIntContacts };
    		},
    		cache: true
    	}
    });
}

function FillExternal() {
	var sendingURL = document.getElementById("ActionsUrlHidden").value;
    	sendingURL += 'externalorganizations';
    sendingURL += '&token=' + document.getElementById("TokenHidden").value;

    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbFromTransferExt').select2({
        data: []
    });

    $('#cmbFromTransferExt').select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStru ,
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
            	transfersToContacts = [];
            	transfersToContacts.push({ id: '0', text: " ", selected: true });
                for (var i = 0; i < result.length ; i++) {
                	transfersToContacts.push({ id: result[i].id, text: result[i].name + " - " + result[i].id  , isExternal: result[i].isExternal.toString()});
                }
                return { results: transfersToContacts };
            },
            cache: true
        }
    });
    
    $('#cmbToTransferExt').select2({
    	data: []
    });
    
    $('#cmbToTransferExt').select2({
    	minimumInputLength: 1,
    	placeholder: TransferSearchStru ,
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
    			transfersToContacts = [];
    			transfersToContacts.push({ id: '0', text: " ", selected: true });
    			for (var i = 0; i < result.length ; i++) {
    				transfersToContacts.push({ id: result[i].id, text: result[i].name + " - " + result[i].id  , isExternal: result[i].isExternal.toString()});
    			}
    			return { results: transfersToContacts };
    		},
    		cache: true
    	}
    });
}