var otherCheck = false;
var firstCheck = "";

$(document).ready(function(){
	
	var mode =  GetQueryString('mode');
	if(mode == "Sent"){
		$("#ccTransfer").val("true");
	}else{
		$("#ccTransfer").val("false");
	}
	
	$("#chkOriginalSearch").next().html(resources_Original);
	
	$(document).on("change", ".originalCheckbox", function() {
		if ($(this).is(':checked')) {
            $(".originalCheckbox").attr("disabled", true);
            $(this).attr("disabled", false);
        }
		else {
            $(".originalCheckbox").attr("disabled", false);
		}
	});
});

function fillPriorities() {
    for(var i in PriorityList)
	{
		var Priority = PriorityList[i];
		var div = '<div class="form-check abc-radio pr-1 abc-radio-primary  form-check-inline ml-5">' ;
		
		if(i == "1"){
			div += '<input class="form-check-input" type="radio" name="Priority" id="pr_' + i + '" value="' + i + ' "  checked>';
		}else{
			div += '<input class="form-check-input" type="radio" name="Priority" id="pr_' + i + '" value="' + i + '">';
		}
				
		div += '<label class="form-check-label" for="TYPE0">' + PriorityList[i] + '</label></div>';
		$("#prioritiesDiv").append($(div));
	}
}

function fillFav() {
    var favs = [];
    for(var i in FavoriteList)
	{
		var fav = {};
	    fav.id = i;
	    fav.name = FavoriteList[i];
	    fav.isContact = 0;
	    favs.push(fav);
	}
    return favs;
}

function LoadTransferFrom() {
	debugger;
	fillPriorities();
    var contact = fillFav();
    fillDefaultSelect("DDLPurposes");
    //fillMainForm();
    fillMainSelect();
	var toRowsCount = 1;
	var tblTo1 = $("#tblTo1 tbody");
	tblTo1.empty();
	var tblTo2 = $("#tblTo2 tbody");
	tblTo2.empty();
    for (var i = 0; i < contact.length; i++) 
    {
		var originalCheckboxHtml = "<div class='form-group'>"+
										"<div class='form-check abc-checkbox abc-checkbox-warning'>"+
											"<input ESCOUNT='" + contact[i].id + "' IsContact='" + contact[i].isContact + "' id='chkOriginal" + toRowsCount + "' name='chkOriginal" + toRowsCount + "' class='chkOriginal form-check-input checkCCsend originalCheckbox' type='checkbox'/>"+
											"<label class='form-check-label' for='chkOriginal" + toRowsCount + "'><span class='form-check-text'>" + resources_Original + "</span></label>"+
										"</div>"+
								   "</div>";
							
		var ccCheckboxHtml = "<div class='form-group'>"+
		                        "<div class='form-check abc-checkbox abc-checkbox-warning'>"+
		                            "<input ESCOUNT='" + contact[i].id + "' IsContact='" + contact[i].isContact + "' id='chkTo" + toRowsCount + "' name='chkTo" + toRowsCount + "' class='chkOriginal form-check-input checkCCsend' type='checkbox'/>"+
		                            "<label class='form-check-label' for='chkTo" + toRowsCount + "'><span class='form-check-text'>" + resources_CC + "</span></label>"+
		                        "</div>"+
		                     "</div>";
							
		var labelHtml = "<div class='form-group'>"+
							"<span id='lblChkTo" + toRowsCount + "' >" + contact[i].name + "</span>" +
		                "</div>";
						
		var purposeHtml = "<div class='form-group'>"+
							"<div>" + FillSelect(toRowsCount)  + "</div>" +
		                "</div>";
		
		var tr = "<tr id='tr_" + toRowsCount + "'>" +
					"<td style='padding-bottom: 3px;padding-top: 3px;'>" + originalCheckboxHtml + "</td>" +
					"<td style='padding-bottom: 3px;padding-top: 3px;'>" + ccCheckboxHtml + "</td>" +
					"<td style='padding-bottom: 3px;padding-top: 3px;'>" + labelHtml + "</td>" +
					"<td style='padding-bottom: 3px;padding-top: 3px;'>" + purposeHtml + "</td>";
				"</tr>";
		
		if (toRowsCount % 2 !== 0) 
        {		
			tblTo1.append(tr);
		}
		else {
			tblTo2.append(tr);
		}
	  
        toRowsCount = toRowsCount + 1;
		$(".select2_normal").select2()
    }
	
	if($("#ccTransfer").val() == "true") {
		$(".originalCheckbox").attr("disabled", true);
	}
}


function FillSelect(id) {
    var html = ' <select id="Ddl'+id+'" class="select2_normal form-control">';
    for(var i in PurposeList)
	{
    	html+= "<option value="+i+">"+PurposeList[i]+"</option>"
	}
    html+= '</select>';
    return html;
}

function fillMainSelect()
{
	 var url = 'CTSC?C=AddressBookAllInternalStructuresAndContacts';
	 url += '&token=' + document.getElementById("TokenHidden").value;
	 var rtlVal = "rtl";
	$('#DDLStructures').select2({
        minimumInputLength: 3,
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
//              transfersContacts.push({ id: '0', text: " ", selected: true });
                // bea - issue m225 ->
                transfersContacts = [];
                // bea - issue m225 <-
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                        // bea - issue m225
                        //if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                        if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                            var name = result[i].FullName;
                            if (1 == 1) {
                                name = result[i].FullNameAr;
                            }
                            
                            var ids = result[i].Id;                            
                            if(result[i].Type == "Role")
                            	ids = result[i].GctId;
                            
                            transfersContacts.push({ id: ids, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                        }
                   }
                }
                
                return { results: transfersContacts };
            },
            cache: true
        }
    });
}

function fillDefaultSelect(id)
{
	var select  = document.getElementById(id);
	 for(var i in PurposeList)
		{
		 	var option = document.createElement("option");
		 	option.value=i;
		 	option.innerHTML=PurposeList[i];
		 	select.append(option);
		}
}

function fillMainForm()
{
	for(var i in mainForm)
	{
		document.getElementById(i).innerHTML=mainForm[i];
	}
	
}

function unchkOther(obj) {
    var cbs = obj.id;
    var cbTo;
    if (!document.getElementById(cbs).checked) {
        cbTo = cbs.replace("chkTo", "chkOriginal");
        document.getElementById(cbTo).checked = false;
        if (cbs === firstCheck) {
            if (!document.getElementById('chkOriginalSearch').checked) {
                $('.chkOriginal').css("visibility", "visible");
                $('#' + cbTo).attr('checked', false);
                otherCheck = false;
            }
            
        }
    }
    if (document.getElementById(cbs).checked) {
        cbTo = cbs.replace("chkTo", "chkOriginal");
        if (!otherCheck) {
            // document.getElementById(cbTo).checked = true;
            if (!document.getElementById('chkOriginalSearch').checked) {
                otherCheck = true;
                firstCheck = cbs;
                // $('.chkOriginal').css("visibility", "hidden");
                $('#' + cbTo).css("visibility", "visible");
                var id = cbTo.replace('chkOriginal', 'lblChkOriginal');
                $('#' + id).css("visibility", "visible");
            }   
        }
    }
}

$(document).on('click', '.foo', function () {
    if (!$(this).prop('checked')) {
        console.log('checked');
    }
    else {
        $('.foo').attr('checked', false);
        $(this).attr('checked', true);
    }
})

// $(document).on('click', '.chkOriginal', function () {
    // var id = $(this).attr('id').replace('chkOriginal', 'lblChkOriginal');
    // var cbToId = $(this).attr('id').replace('chkOriginal', 'chkTo');
    // if ($(this).prop('checked')) {
        // $('.chkOriginal').css("visibility", "hidden");
        // $(this).css("visibility", "visible");
        // $('#' + id).css("visibility", "visible");
        // document.getElementById(cbToId).disabled = true;
        // document.getElementById('chkOriginalSearch').disabled = true;
        // document.getElementById(cbToId).checked = false;
        // otherCheck = true;
        // firstCheck = cbToId;
    // } else {
        // $('.chkOriginal').css("visibility", "visible");
        // $(this).attr('checked', false);
        // otherCheck = false;
        // firstCheck = "";
        // document.getElementById(cbToId).disabled = false;
        // document.getElementById('chkOriginalSearch').disabled = false;
    // }
// })

// $(document).on('click', '.chkOriginal1', function () {
    
    // if ($(this).prop('checked')) {
        // $('.chkOriginal').css("visibility", "hidden");
        // $(this).css("visibility", "visible");
        
    // } else {
        // $('.chkOriginal').css("visibility", "visible");
        
    // }
// })

$(document).on('click', '.chkPurpose', function () {
    var id = $(this).attr('id');//.replace('chkPurpose', 'lblChkOriginal');
    if ($(this).prop('checked')) {
        
        $('.chkPurpose').attr('checked', false);
        document.getElementById(id).checked = true;
    } else {
        $('.chkPurpose').css("visibility", "visible");
        $(this).attr('checked', false);
        otherCheck = false;
    }
});

function checkToFromOriginal(to, original) {
    document.getElementById(to).checked = true;
}

function checkOriginalFromTo(to, original) {
    document.getElementById(original).checked = true;
}

function TextObj(id, text) {
    this.idVal = id;
    this.text = text;
}

function SendMultiTransfers() {
	
	var cced = true;
    var transfer = {};
    transfer.Transfers = [];
    if ( $('#DDLStructures').val() != null ) {
        transfer.Transfers.push({
            ESCOUNT: $('#DDLStructures').val(),
            IsCopy: !document.getElementById('chkOriginalSearch').checked,
            Purpose: $('#DDLPurposes').val(),
            IsContact: $('#DDLStructures').select2("data")[0].isContact=="false"?0:1,
            Instructions: $('#TextareaInstructions').val()
        });
    } 
        var inputs = document.getElementsByTagName("input");
        
        for (var i = 0; i < inputs.length; i++) {
            if (inputs[i].type === "checkbox") {
                if (inputs[i].checked) {
                    
                    var transferContact = {};
                    var chkTo = inputs[i];
                    var chkOriginal = document.getElementById(inputs[i].id.replace('chkTo', 'chkOriginal'));

                    transferContact.ESCOUNT = chkTo.getAttribute("escount");
                    transferContact.IsCopy = !chkOriginal.checked;
                    if (transferContact.IsCopy) {
                        var ddl = document.getElementById(inputs[i].id.replace('chkTo', 'Ddl'));
                        if (ddl != null) {
                            transfer.Transfers.push({
                                ESCOUNT: chkTo.getAttribute("escount"),
                                IsCopy: !chkOriginal.checked,
                                Purpose: ddl.value,
                                IsContact: chkTo.getAttribute("IsContact"),
                                Instructions: $('#TextareaInstructions').val()
                            });
                        }
                        
                    } else {
                        var ddl1 = document.getElementById(inputs[i].id.replace('chkOriginal', 'Ddl'));
                        if (ddl1 != null) {
                            transfer.Transfers.push({
                                ESCOUNT: chkTo.getAttribute("escount"),
                                IsCopy: !chkOriginal.checked,
                                Purpose: ddl1.value,
                                IsContact: chkTo.getAttribute("IsContact"),
                                Instructions: $('#TextareaInstructions').val()
                            });
                            cced = false;
                        }
                        
                    }

                   
                }

            }
        }
    
   
   
   var transferArray = transfer.Transfers;
   var transferArrayObj = [];
   var data = {};
   for(var i = 0;i<transferArray.length;i++)
   {
	   var tr = {};
	   tr.PublicComment=true;
	   tr.RecipientIsGroup="";
	   tr.GroupName="";
	   tr.correspPrivacyLevel="1";
	   tr.isFollowUp = "false";
	   var transferInstance = transferArray[i];
	   if(transferInstance.ESCOUNT == null || transferInstance.ESCOUNT == "null")
	   {
		   continue;
	   }
	   else
	   {
		   tr.genericId          = transferInstance.ESCOUNT;
		   tr.CCed 			     = transferInstance.IsCopy;
		   tr.Comments           = transferInstance.Instructions;
		   tr.RecipientIsContact = transferInstance.IsContact == 0?false:true;
		   tr.Purpose            = transferInstance.Purpose;
		   tr.Priority           = "1";
		   if(transferInstance.IsCopy != true)
			   cced = false;
	   }
	   transferArrayObj.push(tr)
   }
   
   if(cced){
	   Swal.fire({
			title: resources_Alert,
			text: resources_MustAddAtLeastOneTransferNotCC,
			confirmButtonText: resources_ok,
			icon: 'warning',
			allowOutsideClick: false
		});
	   return;
   }
   
   data.token = document.getElementById("TokenHidden").value;
   data.delegateUserGctId = "";
   data.delegateStructureGctId = "";
   data.document = document.getElementById("documentId").value;
   data.parentTransfer = document.getElementById("transferId").value;
   data.isRetransfer=0;
   data.CConly="false";
   data.menuMode = "Inbox";
   data.type=document.getElementById("DocumentCategoryId").value;
   data.transfers = transferArrayObj;
  
   var commendStg  = 'multitransferswithstringdocumentids';
   var requestUrl2 = document.getElementById("ActionsUrlHidden").value + commendStg;
   $.ajax({
           type: "POST",
           url: requestUrl2,
           async: false,
           data: {"data" :  JSON.stringify(data) },
           processData: true,
               success: function(retVal) {
            		var commingFrom=$("#commingFrom").val();
					if(commingFrom=='grid'){									
						window.parent.closeTransferModal();
					} else if(commingFrom =='search'){
						window.parent.closeTransferModal();
						return ;
					}else{
						LoadWorkspace($("#transferId").val(),$("#documentId").val());
					}
					
					clearTable();
                

           },
               error: function(fail) {
            	   window.parent.HideMask();
               alert(fail);
           }
       });
//   
//   window.parent.CloseDialog();
//   window.parent.parent.CloseDialog();
//   window.parent.ReBuildGridInActiveTab();

   //$.ajax({
   //    type: 'POST',
   //    url: url,
   //    headers: {
   //        'Accept': 'application/json',
   //        'Content-Type': 'application/json'
   //        //'Access-Control-Allow-Origin ': allowAccessUrl
   //    },
   //    data: JSON.stringify(transfer)
   //}).done(function (data) {
   //    alert('success');
   //}).error(function (jqXHR, textStatus, errorThrown) {
   //    $('#data').text(jqXHR.responseText || textStatus);
   //});
}

function getUrlParameter(name) {
    name = name.replace(/[\[]/, '\\[').replace(/[\]]/, '\\]');
    var regex = new RegExp('[\\?&]' + name + '=([^&#]*)');
    var results = regex.exec(location.search);
    return results === null ? '' : decodeURIComponent(results[1].replace(/\+/g, ' '));
}