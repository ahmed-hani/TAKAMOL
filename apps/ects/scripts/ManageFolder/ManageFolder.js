$(document).ready(function() {

    $('input[type=radio][name=mf-radio]').change(function() {
        if (this.value == 'internal') {
            $("#mf-internalDiv").show();
            $("#mf-externalDiv").hide();
           
        }
        else if (this.value == 'external') {
        	 $("#mf-externalDiv").show();
             $("#mf-internalDiv").hide();
             fillExternalSelect2();
            
           
        }
    });

		
});
function SaveManageFolder() {
	if(ValidateManageFolderForm())
		{
		
		var selectedDeptType=$('input[name="mf-radio"]:checked').val();
		if(selectedDeptType=="internal"){
	
			var data = $('#internalDept-mf').select2('data');
		
		}else{
		
			var data = $('#externalDept-mf').select2('data');
			
		}
		
		$('.ibox-content').addClass('sk-loading');
                data = {
                    selectedDeptType:  $('input[name="mf-radio"]:checked').val(),
                    selectedData: data,
                    name: $("#name-mf").val(),
                    token: $("#TokenHidden").val(),
                    currentDept: $("#UserDefaultDepartment").val(),
                    mfId: $("#manageFolderId").val()
             
                };
               var postedData = JSON.stringify(data);
            $.ajax({
                    type: "POST",
                    url: "HomePageServlet?C=SaveManageFolder",
                    data:{"data" :postedData},
                    processData: true,
                    error: function (xhr) {
                    }
                }).then(function (data) {
                //	$('#manageFolderModal').modal('toggle');
                	var addedmf=data.result;
             
                	var SELECT_DATA=addedmf.SELECT_DATA;
                	var Dept_html='<ul class="list-inline">';
                for(var i=0;i<SELECT_DATA.length;i++){
                	
                	var id=SELECT_DATA[i].DKEY;
                	var text=SELECT_DATA[i].Dept_Name;
                	if ( i > 0) {
                		text = ", " + text;
                	}
                	Dept_html=Dept_html+'<li style="margin-left:10px;" title="'+text+'"><a style="color:lightcoral">'+text+'</a></li>';
                }
                Dept_html=Dept_html+'</ul>';
                
                var stringSelectedData=JSON.stringify(addedmf.SELECT_DATA);
            	
            	stringSelectedData=stringSelectedData.replace(/"/g, "'");
            	 SELECT_DEPT_TYPE= addedmf.SELECT_DEPT_TYPE	== 'internal'? resources_Internal_Org : resources_External_Org ;
                
                	if($("#manageFolderId").val()!='0'){
                		
                	$("#mftr-"+addedmf.DKEY).empty();	
                
                	var tds='<td>'+addedmf.MANAGEFOLDER_NAME+'</td>'+
                	'<td>'+Dept_html+'</td>'+
                	'<td>'+SELECT_DEPT_TYPE+'</td>'+
                	'<td>'+
                	'<a  class="editUpdateBtn editBtn ml-2" onclick="EditManageFolder('+stringSelectedData+','+addedmf.DKEY+',\''+addedmf.MANAGEFOLDER_NAME+'\',\''+SELECT_DEPT_TYPE+'\')" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="${tr.Edit}"></i></a>'+
                	'<a  onclick="DeleteManageFolder('+addedmf.DKEY+')" class="deleteBtn" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="${tr.Delete}"></i></a>'+
                	'</td>';
                	
                	
                      $("#mftr-"+addedmf.DKEY).append(tds);
                	
                	
                	
                	}else{
                		
                		
                		var tr='<tr id="mftr-'+addedmf.DKEY+'">'+
                    	'<td>'+addedmf.MANAGEFOLDER_NAME+'</td>'+
                    	'<td>'+Dept_html+'</td>'+
                    	'<td>'+SELECT_DEPT_TYPE+'</td>'+
                    	'<td>'+
                    	'<a  class="editUpdateBtn editBtn ml-2" onclick="EditManageFolder('+stringSelectedData+','+addedmf.DKEY+',\''+addedmf.MANAGEFOLDER_NAME+'\',\''+SELECT_DEPT_TYPE+'\')" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="${tr.Edit}"></i></a>'+
                    	'<a  onclick="DeleteManageFolder('+addedmf.DKEY+')" class="deleteBtn" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="${tr.Delete}"></i></a>'+
                    	'</td>'+
                    	'</tr>';
                    	
                    	
                          $("#mfTBody").append(tr);
                		
                		
                		
                	}
                	

                      $('.ibox-content').removeClass('sk-loading');
                      ClearManageFolder();
                      manageSubFoldersFilled="0";
                //    SaveSuccess('False');
                }).fail(function (xhr) {
                    alert(xhr);
                });
		}
}

function ValidateManageFolderForm() {
	
	
	
	if(($('input[name="mf-radio"]:checked').val()=="internal"  && $("#internalDept-mf").val() == '') ||
			($('input[name="mf-radio"]:checked').val()=="external"  && $("#externalDept-mf").val() == '') 
			|| $('#name-mf').val() == '' )
	 {
       alert(resources_FillMandatoryFields);
        return false;
    } else {
       
      
        return true;
    }
    

    
}



function DeleteManageFolder(paramm) {
	$('.ibox-content').addClass('sk-loading');
	
    data = {
    
        mfId: paramm
 
    };
   var postedData = JSON.stringify(data);
$.ajax({
        type: "POST",
        url: "HomePageServlet?C=DeleteManageFolder",
        data:{"data" :postedData},
        processData: true,
        error: function (xhr) {
        }
    }).then(function (data) {
    	//$('#manageFolderModal').modal('toggle');
    	var deletedmfId=data.result;
    $("#mftr-"+deletedmfId).remove();
      
    $('.ibox-content').removeClass('sk-loading');
    
    //  SaveSuccess('False');
    }).fail(function (xhr) {
        alert(xhr);
    });
}

function EditManageFolder(dataArray,dkey,MANAGEFOLDER_NAME,SELECT_DEPT_TYPE){
	$("#externalDept-mf").empty();
	$("#internalDept-mf").empty();
	$("#name-mf").val(MANAGEFOLDER_NAME);
	
	$("#manageFolderId").val(dkey);
	
	for(var i=0;i<dataArray.length;i++){
		
	
		var newOption = new Option(dataArray[i].Dept_Name, dataArray[i].DKEY, false, true);
		
		
		if(SELECT_DEPT_TYPE == resources_Internal_Org){
			$('#inernal-radio').prop("checked", true);

		            $("#mf-internalDiv").show();
		            $("#mf-externalDiv").hide();
		          
			$('#internalDept-mf').append(newOption).trigger('change');

		}else{
			$('#external-radio').prop("checked", true);

       	 $("#mf-externalDiv").show();
            $("#mf-internalDiv").hide();
            fillExternalSelect2();

			$('#externalDept-mf').append(newOption).trigger('change');
			
		}
	}
}

function ClearManageFolder(){

	$("#name-mf").val("");
	
	$("#manageFolderId").val("0");
	$('#inernal-radio').prop("checked", true);
    $("#mf-internalDiv").show();
    $("#mf-externalDiv").hide();
    $('#internalDept-mf').empty();
    $('#externalDept-mf').empty();
    
    $('#internalDept-mf').val(null).trigger('change');
    $('#externalDept-mf').val(null).trigger('change');
	
	
}

function getManageFolderDetails() {
	$('#name-mf').val('');
	$("#externalDept-mf").empty();

	$('.ibox-content').addClass('sk-loading');
	var data = {
			token: document.getElementById('TokenHidden').value,
			currentDept: $("#UserDefaultDepartment").val()
	};

	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=getmanagefolderdetails",
		data: data,
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		var ManageFolderDetails = result.details;
		var tr="";
for(var i=0;i<ManageFolderDetails.length;i++){
	
	var dkey=ManageFolderDetails[i].DKEY;
	var USER_DKEY=ManageFolderDetails[i].USER_DKEY;

	var MANAGEFOLDER_NAME=ManageFolderDetails[i].MANAGEFOLDER_NAME;
	var USER_CURRENTDEPT=ManageFolderDetails[i].USER_CURRENTDEPT;
	
	var SELECT_DEPT_TYPE=ManageFolderDetails[i].SELECT_DEPT_TYPE == 'internal'? resources_Internal_Org : resources_External_Org;
	
 	var SELECT_DATA=ManageFolderDetails[i].SELECT_DATA;
	var Dept_html='<ul class="list-inline">';
for(var j=0;j<SELECT_DATA.length;j++){
	
	var id=SELECT_DATA[j].DKEY;
	var text=SELECT_DATA[j].Dept_Name;
	if (j > 0) {
		text = "," + text;
	}
	Dept_html=Dept_html+'<li style="margin-left:10px;" title="'+text+'"><a style="color:lightcoral">'+text+'</a></li>';
}
Dept_html=Dept_html+'</ul>';

	
	var stringSelectedData=JSON.stringify(SELECT_DATA);
	
	stringSelectedData=stringSelectedData.replace(/"/g, "'");
	var number=i+1;
	tr=tr+'<tr id="mftr-'+dkey+'">'+
	'<td>'+MANAGEFOLDER_NAME+'</td>'+
	'<td>'+Dept_html+'</td>'+
	'<td>'+SELECT_DEPT_TYPE+'</td>'+
	'<td>'+
	'<a  class="editUpdateBtn editBtn ml-2" onclick="EditManageFolder('+stringSelectedData+','+dkey+',\''+MANAGEFOLDER_NAME+'\',\''+SELECT_DEPT_TYPE+'\')" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="${tr.Edit}"></i></a>'+
	'<a  onclick="DeleteManageFolder('+dkey+')" class="deleteBtn" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="${tr.Delete}"></i></a>'+
	'</td>'+
	'</tr>';
	
	
	
}

$("#mfTBody").empty();
$("#mfTBody").append(tr);

fillInternalSelect2();

		$('.ibox-content').removeClass('sk-loading');


	}).fail(function (xhr) {
		alert("fail: " + xhr);
	});
	
}

function fillExternalSelect2(){
	
	
	var sendingURL = "CTSC?C=";
	sendingURL += 'externalorganizations';
sendingURL += '&token=' + document.getElementById("TokenHidden").value;


if ($('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
  var lang = "ar";
  var rtlVal = "rtl";
}else{
  var lang = "en";
  var rtlVal = "ltr";
}

$('#externalDept-mf').select2({
    data: []
});

$('#externalDept-mf').select2({
	 theme: 'bootstrap4',
     // placeholder: '${tr.SelectEmployees}',
	minimumInputLength: 0,
    dir: rtlVal,
    language: lang,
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
			var transfersToContacts = [];
        	transfersToContacts.push({ id: '0', text: " ", selected: true });
            for (var i = 0; i < result.length ; i++) {
            	transfersToContacts.push({ id: result[i].id, text: result[i].name   , isExternal: result[i].isExternal.toString()});
            }
            return { results: transfersToContacts };
        },
        cache: true
    }
});

	
	
	
}

function fillInternalSelect2(){
	var url ="CTSC?C=";

        url += 'addressbookallinternalstructuresandcontacts';
   
    url += '&token=' + document.getElementById("TokenHidden").value;

    if ($('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  var lang = "ar";
	  var rtlVal = "rtl";
	}else{
	  var lang = "en";
	  var rtlVal = "ltr";
	}

$('#internalDept-mf').select2({
    data: []
});

$('#internalDept-mf').select2({
	 theme: 'bootstrap4',
     // placeholder: "${tr.SelectEmployees}",
	 minimumInputLength: 0,
     dir: rtlVal,
    language: lang,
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
			var transfersToIntContacts = [];
          	transfersToIntContacts.push({ id: '0', text: " ", selected: true });
      		var delegationGctId = "";//GetQueryString('delegationGctId');
              for (var i = 0; i < result.length ; i++) {
	debugger;
                  if(result[i].Disabled!="true"){
                  	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                  	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
                  			&& result[i].Code != delegationGctId) {
      	                var name = result[i].FullNameAr;
      	                if ($('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
      	                    name = result[i].FullNameAr;
      	                }
      	                
      	             if( result[i].IsContact.toString()!="true"){
      	            	 transfersToIntContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
      	             }
      	             }
                 }
              }
              return { results: transfersToIntContacts };
          },
          cache: true
    }
});

	
	
	
}


function OpenOldDesign(){
	
	 window.open("CTSC","_self");

}
