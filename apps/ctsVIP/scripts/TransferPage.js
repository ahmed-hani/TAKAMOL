var otherCheck = false;
var firstCheck = "";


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
	debugger
    var contact = fillFav();
    fillDefaultSelect("DDLPurposes");
    fillMainForm();
    fillMainSelect();
        var toRowsCount = 1;
        var tblTo = $("#tblTo");
        tblTo.empty();
    for (var i = 0; i < contact.length; i++) 
    {
        if (toRowsCount % 2 !== 0) 
        {
           var tr = document.createElement("tr");
        }
        var td = document.createElement("td");
        var input = document.createElement("input");
        	input.setAttribute("ESCOUNT",contact[i].id);
        	input.setAttribute("IsContact",contact[i].isContact);
        	input.setAttribute("style","margin-left: -245px");
        	input.setAttribute("type","checkbox");
        	input.setAttribute("class","chkOriginal");
        	input.setAttribute("value","Checkbox");
        	input.setAttribute("id","chkOriginal"+toRowsCount);
        	td.append(input);
        	tr.append(td);
        var td2 = document.createElement("td");
//        td2.setAttribute("align","top");
//        td2.setAttribute("style","display: inline-block; text-align: right;");
        var label = document.createElement("label");
        	label.setAttribute("id","lblChkOriginal"+toRowsCount)
        	label.setAttribute("class","chkOriginal")
        	label.innerHTML = resources_Original;
        td2.append(label);
        tr.append(td2);
        
        var td3 = document.createElement("td");	
//        	td3.setAttribute("align","top");
//        	td3.setAttribute("style","display: inline-block; text-align: right;");
        var input2 = document.createElement("input");
	        input2.setAttribute("ESCOUNT",contact[i].id);
	    	input2.setAttribute("IsContact",contact[i].isContact);
	    	input2.setAttribute("style","margin-right: 5px; margin-left: 5px;");
	    	input2.setAttribute("type","checkbox");
	    	input2.setAttribute("value","Checkbox");
	    	input2.setAttribute("id","chkTo"+toRowsCount);
	    	input2.setAttribute("onchange","unchkOther(this)");
	    	
	   var span = document.createElement("span");
	   	   span.setAttribute("style","color:grey");
	       span.innerHTML = resources_Cc;
	       td3.append(input2);
	       td3.append(span);
	       tr.append(td3)
	       
	   var td4 =   document.createElement("td");	  
	       var label2 = document.createElement("label");
	       label2.setAttribute("id","lblChkTo"+toRowsCount)
	       label2.innerHTML = contact[i].name;
	       td4.append(label2)
	       tr.append(td4);
	       var td5 = document.createElement("td");
//	           td5.setAttribute("align","top");
//	           td5.setAttribute("style","display: inline-block; text-align: right;");
	           td5.innerHTML = FillSelect(toRowsCount);
	         tr.append(td5); 
	  
        toRowsCount = toRowsCount + 1;
        tblTo.append(tr);
    }
}


function FillSelect(id) {
    var html = ' <select id="Ddl'+id+'" style="margin-left:20px">';
    for(var i in PurposeList)
	{
    	html+= "<option value="+i+">"+PurposeList[i]+"</option>"
	}
    html+= '</select>';
    return html;
}

function fillMainSelect()
{
	 var url = document.getElementById("ActionsUrlHidden").value;
	 url += 'AddressBookAllInternalStructuresAndContacts';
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
                            transfersContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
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



$(document).on('click', '.chkOriginal', function () {
    var id = $(this).attr('id').replace('chkOriginal', 'lblChkOriginal');
    var cbToId = $(this).attr('id').replace('chkOriginal', 'chkTo');
    if ($(this).prop('checked')) {
        $('.chkOriginal').css("visibility", "hidden");
        $(this).css("visibility", "visible");
        $('#' + id).css("visibility", "visible");
        document.getElementById(cbToId).disabled = true;
        document.getElementById('chkOriginalSearch').disabled = true;
        document.getElementById(cbToId).checked = false;
        otherCheck = true;
        firstCheck = cbToId;
    } else {
        $('.chkOriginal').css("visibility", "visible");
        $(this).attr('checked', false);
        otherCheck = false;
        firstCheck = "";
        document.getElementById(cbToId).disabled = false;
        document.getElementById('chkOriginalSearch').disabled = false;
    }
})

$(document).on('click', '.chkOriginal1', function () {
    
    if ($(this).prop('checked')) {
        $('.chkOriginal').css("visibility", "hidden");
        $(this).css("visibility", "visible");
        
    } else {
        $('.chkOriginal').css("visibility", "visible");
        
    }
})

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
	   var transferInstance = transferArray[i];
	   if(transferInstance.ESCOUNT == null || transferInstance.ESCOUNT == "null")
	   {
		   continue;
	   }
	   else
	   {
		   tr.RecipientGctId     = transferInstance.ESCOUNT;
		   tr.CCed 			     = transferInstance.IsCopy;
		   tr.Comments           = transferInstance.Instructions;
		   tr.RecipientIsContact = transferInstance.IsContact == 0?false:true;
		   tr.Purpose            = transferInstance.Purpose;
		   tr.Priority           = "1";
		   tr.TransferDueDate    ="/Date(1557349200000)/";
	   }
	   transferArrayObj.push(tr)
   }
 
   data.token = document.getElementById("TokenHidden").value;
   data.delegateUserGctId = "";
   data.delegateStructureGctId = "";
   data.document = document.getElementById("documentId").value;
   data.parentTransfer = document.getElementById("transferId").value;
   data.isRetransfer=0;
   data.type=document.getElementById("DocumentCategoryId").value;
   data.transfers = transferArrayObj;
   var commendStg  = 'multitransferswithstringdocumentids';
   var requestUrl2 = document.getElementById("ActionsUrlHidden").value + commendStg;
   window.parent.ShowMask();
   $.ajax({
           type: "POST",
           url: requestUrl2,
           async: false,
           data: {"data" :  JSON.stringify(data) },
           processData: true,
               success: function(retVal) {
            	   window.parent.HideMask();
                   try
                   {
                	    parent.CloseCorrespondencePage(this.parent);
                	    parent.parent.BuildGrid(1, this); 
                	    parent.parent.RefreshCounterLabels();
                        parent.GetHomeParentWindow(window).RefreshCounterLabels();
                        parent.GetHomeParentWindow(window).GetGridData();
                        ReBuildGridInActiveTab();
                                       }
                   catch(e)
                   {
                       if(window.parent.parent.RefreshTree() != undefined)
                       {
                           window.parent.parent.RefreshTree();
                       }
                   }
                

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