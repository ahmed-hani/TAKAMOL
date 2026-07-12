var store=[];
var displayCtrl  = [];
var dateValues  = new Object();
var extraUpdate = [];

$(document).ready(function () {
	for (var key in dateValues) {
	    if (dateValues.hasOwnProperty(key)) {
	    	$("#"+key).val(dateValues[key]);
	    	$("#"+key).change();
	    }
	}
	if($("#PRIORITY"))
	{
		var fieldToAdjust = $("#PRIORITY").attr("DateFieldToAdjust");
		if($("#"+fieldToAdjust).val() == '')
		{
			$("#PRIORITY").change();
		}
	}
	if($("#PHONE_NUMBER")||$("#NATIONAL_ID")){
		$("#PHONE_NUMBER").attr("maxlength", 10);
		$("#NATIONAL_ID").attr("maxlength", 10);
		 $('#PHONE_NUMBER').bind('keyup paste', function(){
		        this.value = this.value.replace(/[^0-9]/g, '');
		  });
		 $('#NATIONAL_ID').bind('keyup paste', function(){
		        this.value = this.value.replace(/[^0-9]/g, '');
		  });
	}
	manageDisplayCtrl();
	
});

	
function onChangeField(obj)
{
	
}
	
function buildMenu(data)
{
	 var rootUl = document.createElement("ul");
	 rootUl.id = "site-toolbarId";
	 rootUl.setAttribute("class", "site-toolbar mailListFormMenu");
	 $("#tb_Actions").prepend($(rootUl));
	 CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions', null, "ActionMenu", "");
	 if(sessionStorage.isResponsive=="1")
	 {
		 $(".site-toolbar").addClass("site-toolbar-responsive");
		 $(".correspondence_dt_actions").click(function(event) {
		if($(".site-toolbar-responsive").length>0)
		{
			if ($(event.target).attr('class')=="inbox_Menu correspondence_dt_actions") 
			{
				$(".site-toolbar-responsive li ul").slideUp(fast);
			}
		}
		});
	 }
}
	
function Transfer() 
{
	var formData = {};
  	 if(!processData(formData)) return;
  	formData.folderId = document.getElementById("FolderId").value;
  	var data = {};
  	var privacy = formData.PRIVACY;
  	var service_type=formData.SERVICE_TYPE;
  	var priority=formData.PRIORITY;
  	
  	data.form = formData;
  	data.additional = extraUpdate;
	parent.window.ShowMask();
        $.ajax({
            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
            url         : 'CTSC?C=registerupdateddocument', // the url where we want to POST
            data        : JSON.stringify(data), // our data object
            dataType    : 'json', // what type of data do we expect back from the server
             encode          : true,
             contentType: 'application/json; charset=utf-8' 
        }).then(function (data) {
        	var url = showPage+ 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName='+ GetQueryString('FrameName') + '&DocumentIds='+ document.getElementById("FolderId").value + '&TransferIds='
			+ document.getElementById("TransferIdHidden").value+'&StatusIds='
			+ $('#StatusIdHidden').val() + '&DocumentCategoryId='
			+ $('#DocumentCatgeoryHidden').val() + "&delegationGctId="
			+ $('#DelegatedUserGtIdHidden').val()+"&privacy="+privacy+"&serviceType="+service_type+"&priority="+priority;
        	parent.window.HideMask();
        	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 1200, 520, resources_MultipleTransfer, false, false,null);
        }).fail(function (xhr) {
           // Alert(resources_CallFailed);
        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	        Alert(node.innerHTML);
        });
}	


function isLinked(){
	var resultset = "";
	var folderId = document.getElementById("FolderId").value;
    
	if("Outgoing" == GetQueryString('DocumentCategoryId'))
	{
		var data = {
	            documentId: $("#DocumentIdHidden").val(),
	            documentType: GetQueryString('DocumentCategoryId'),
	            folderId: document.getElementById("FolderId").value
		    };
		var postedData = JSON.stringify(data);
	    
	    $.ajax({
	    	url: 'CTSC?C=linkeddocumentns',
	        data:JSON.parse(postedData),
	        cache: false,
	        async: false,
	        type:"POST",
	        success:function(data)
	        {
	        	resultset = data.isLinkedDocument;
	        }
	    });
	}
	else
	{
		resultset = 1;
	}
    
    return resultset;
}

function sendDocument(data){
	parent.window.ShowMask();
    $.ajax({
        type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
        url         : 'CTSC?C=sendtoreceivingenitities', // the url where we want to POST
        data        : JSON.stringify(data), // our data object
        dataType    : 'json', // what type of data do we expect back from the server
         encode          : true,
         contentType: 'application/json; charset=utf-8' 
    }).then(function (data) {
    	
    	parent.window.HideMask();
    	try {
			if (window.parent.RefreshTree() != undefined) {
				window.parent.RefreshTree();
			}
		} catch (e) {
			if (window.parent.parent
					.RefreshTree() != undefined) {
				window.parent.parent
						.RefreshTree();
			}
		}
		window.parent.CloseDialog();
		window.parent.parent.CloseDialog();
		window.parent.ReBuildGridInActiveTab();
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

function directTransfer(elm)
{
//	alert(document.getElementById("TransferIdHidden").value);
//	alert(document.getElementById("FolderId").value);
	
	    var formData = {};
		 var data = {};
		 var extra = {};
		 if(!processData(formData)) return;
		formData.folderId = document.getElementById("FolderId").value;
		data.form = formData;
		
		extra.token = document.getElementById("TokenHidden").value;
		extra.folderId = document.getElementById("FolderId").value;
		extra.transferId = document.getElementById("TransferIdHidden").value;
		extra.delegatedUserGctId = document.getElementById("DelegatedUserGtIdHidden").value;
		data.extra = extra;
		data.additional = extraUpdate;
		debugger;
	 	var isLinkedCorrespondence = isLinked();
		var sendtoInetgeratedamanat =is_sendtoInetgeratedamanat();
		var sendtoInetgeratedamanatCC =is_sendtoInetgeratedamanatCC();
		debugger;
 		
		var amana =  false;
		var sendLin =resources_sendLinkedCorrespondenceConfirmation_1 + '\n' + resources_sendLinkedCorrespondenceConfirmation_7 + '\n';
		  if(sendtoInetgeratedamanat != ''){
 			    sendLin += resources_sendLinkedCorrespondenceConfirmation_2 +'' +sendtoInetgeratedamanat +'\n' ;
 			   amana =  true;
		  }
		  if(sendtoInetgeratedamanatCC != ''){
 			    sendLin += resources_sendLinkedCorrespondenceConfirmation_3 +'\n' +sendtoInetgeratedamanatCC +'\n' ;
 			   amana =  true;
		  }
		  if(isLinkedCorrespondence == null || isLinkedCorrespondence == 0){
 			    sendLin += resources_sendLinkedCorrespondenceConfirmation_6+'\n' ; 
 			   amana =  true;
		  }
		
		    sendLin  +=  resources_sendLinkedCorrespondenceConfirmation_4+'\n'+resources_sendLinkedCorrespondenceConfirmation_5 ;
 	    
  		debugger;
 		  if(amana ==  true){
  				window.parent.ShowConfirmation(resources_sendtoInetgeratedamanat, sendLin, function (inputValueeeee) {
 					if (inputValueeeee == false){
 						return;
 					}else{
 						sendDocument(data);
 			        }
 			    });
 			}else{
	     	$(elm).hide();
 	 			sendDocument(data);
 			}
 		  
}


function processData(formdata)
{
	var isvalid = true;
	for(var i in store)
	{
		var x = store[i];
		var key = x.id;
		debugger;
		var val = $("#"+key).val();
		if($("#"+key).val() != null){
			val = $("#"+key).val().trim();
		}
		
		var ismand = $("#"+key).attr("ismand");
		if(ismand == '1')
		{
			if(val == null || val == ''||val == "0")
			{
				Alert(resources_FillMandatoryFields);
				isvalid = false;
				break;
			}
		}
		
		if(key != undefined && key != "undefined")
		{
			if(val != null)
			{
				if(val.constructor.name == "Array")
				{
					var multipleSelectedValues="";
			           if(val!=null)
			           {
				           	for(var ee=0;ee<val.length;ee++)
				           	{
				           		if(ee==0)
			           			{
				           			multipleSelectedValues=val[ee];
			           			}
				           		else
			           			{
				           			multipleSelectedValues=multipleSelectedValues+","+val[ee];
			           			}
				           	}
				           	val=multipleSelectedValues;
					   }
				}
			}
			if(val  == "on")
			{
				var checked = document.getElementById(key).checked
				if(checked == true)
				{
					val = 1;
				}
				else
				{
					val = 0;
				}
			}
			formdata[key]=val; 	
		}
	}
	return isvalid;
}

function processUserPropertiesData(formdata)
{
	var isvalid = true;
	for(var i in store)
	{
		var x = store[i];
		var key = x.id;
		var val = $("#"+key).val();
		
		var ismand = $("#"+key).attr("ismand");
		if(ismand == '1')
		{
			if(val == null || val == ''||val == "0")
			{
				Alert(resources_FillMandatoryFields);
				isvalid = false;
				break;
			}
		}
		
		if(key != undefined && key != "undefined")
		{
			if(val != null)
			{
				if(val.constructor.name == "Array")
				{
					var multipleSelectedValues="";
			           if(val!=null)
			           {
				           	for(var ee=0;ee<val.length;ee++)
				           	{
				           		if(ee==0)
			           			{
				           			multipleSelectedValues=val[ee];
			           			}
				           		else
			           			{
				           			multipleSelectedValues=multipleSelectedValues+","+val[ee];
			           			}
				           	}
				           	val=multipleSelectedValues;
					   }
				}
			}
			if(val  == "on")
			{
				var checked = document.getElementById(key).checked
				if(checked == true)
				{
					val = true;
				}
				else
				{
					val = false;
				}
			}
			formdata[key]=val; 	
		}
	}
	return isvalid;
}

function saveForm()
{
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
	   if (!verifyPhoneNumber(formData)) return; // ADDED THIS LINE
		formData.folderId = document.getElementById("FolderId").value;
		data.form = formData;
		data.additional = extraUpdate;
		parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=updatedocument', // the url where we want to POST
			            data        : JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	parent.window.HideMask();
			        	Alert(resources_GeneratedSuccessfully);
			            //BuildGrid(data);
			        }).fail(function (xhr) {
			        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	       	            Alert(node.innerHTML);
			            //Alert(resources_CallFailed);
			        });
}

function saveSubjectForm()
{
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
		formData.folderId = document.getElementById("FolderId").value;
		data.form = formData;
		data.additional = extraUpdate;
		parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=updatedocumentsubject', // the url where we want to POST
			            data        : JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	parent.window.HideMask();
			        	Alert(resources_GeneratedSuccessfully);
			            //BuildGrid(data);
			        }).fail(function (xhr) {
			        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	       	            Alert(node.innerHTML);
			            //Alert(resources_CallFailed);
			        });
}

function generateLetter()
{
	debugger;
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
		formData.folderId = document.getElementById("FolderId").value;
		formData.transferId=document.getElementById("TransferIdHidden").value;
		
		var createdBy = formData.CREATED_BY;
		var currentUser = document.getElementById("TokenCode").value;
		if(!createdBy || createdBy != currentUser)
		{
			Alert(resources_CannotEditTemplate);
			return;
		}
		else
		{
			data.form = formData;
			data.additional = extraUpdate;
			parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=generateLetter', // the url where we want to POST
			            data        :JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	
			        	if(data !="")
	               		{
	       	        		var val  = data[0];
	       	        		for(var i in val)
	   	        			{
	       	        			document.getElementById(i).value = val[i];
	   	        			}
	               		}
			        	
			        	parent.window.HideMask();
			        	Alert(resources_GeneratedSuccessfully);
			        	window.parent.LoadViewer();
			            //BuildGrid(data);
			        }).fail(function (xhr) {
			            Alert(resources_CallFailed);
			        });
		}
}



function generateLetterReply()
{
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
		formData.folderId     = document.getElementById("DKEY").value;
		formData.TRANSFER_ID   = document.getElementById("TransferITemplate").value;
		formData.DOCUMENT_CATEGORY_ID   = document.getElementById("templateId").value;
		formData.templateView     = document.getElementById("templateView").value;
		formData.FOLDER_ID = document.getElementById("folderDocumentId").value;
		data.form = formData;
		debugger;
	parent.window.ShowMask();
		        // process the form
		        $.ajax({
		            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
		            url         : 'CTSC?C=generateLetterreply', // the url where we want to POST
		            data        :JSON.stringify(data), // our data object
		            dataType    : 'json', // what type of data do we expect back from the server
	                 encode          : true,
	                 contentType: 'application/json; charset=utf-8' 
		        }).then(function (data) {
		        	
		        	debugger;
		        	if(data !="")
               		{
       	        		var val  = data[0];
       	        		for(var i in val)
   	        			{
       	        			document.getElementById(i).value = val[i];
   	        			}
               		}
		        	
		        	parent.window.HideMask();
		        	Alert(resources_GeneratedSuccessfully);
		        	window.parent.LoadViewer();
		            //BuildGrid(data);
		        }).fail(function (xhr) {
		            Alert(resources_CallFailed);
		        });
}


function ChooseFillingPlan()
{
		window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage
				+ 'Templates/FillingPlanForm.html&UseFM=yes&DocumentCategoryId=' + GetQueryString('DocumentCategoryId') + '&StatusId=' + $('#StatusIdHidden').val(), 500, 500,
				resources_ChooseFilingPlan, false, false);
}


function FillFilingPlanFromControl(id, name) {	
	
	var storeObj = {};
	storeObj.id="FILING_PLAN_ID"
		store.push(storeObj);
	document.getElementById("FILING_PLAN_ID").value = id;
	var mainId=	document.getElementById("filingPlan").value;
	$('#'+mainId).val(name.replace(/#/gi, "/"));
}

function ClearFillingPlan(obj)
{
	document.getElementById(obj.getAttribute("mainColumn")).value ="";
}

function registerDocument()
{
	         var formData = {};
	       	 if(!processData(formData)) return;
	       	 
	       	var linkType="";
			var linkReferenceNumber="";
			var linkTypeCombo="";
			linkType=$('#LINK_TYPE').val();
			linkReferenceNumber=$('#LINK_TYPE').text();
			linkTypeCombo=$('#LINK_TYPE_COMBO_real').val();
			var referenceNumber = $('#REFERENCE_NUMBER').val();  
			if(!referenceNumber && "Incoming" == GetQueryString('DocumentCategoryId'))
			{
				debugger;
				var exists = checkCorrespondence();
				debugger;
				if( exists != '')
				{
					if (confirm(resources_CheckCorrespondence + exists +resources_CheckCorrespondenceCorrespondences) == false) {
				    	 return false;
				    }
				}
			}
			
			formData.linkReferenceNumber=linkReferenceNumber;
	       	 
	       	formData.folderId = document.getElementById("FolderId").value;
	       	var data = {};
	       	data.form = formData;
	       	data.additional = extraUpdate;
	       	parent.window.ShowMask();
       	        $.ajax({
       	            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
       	            url         : 'CTSC?C=registerupdateddocument', // the url where we want to POST
       	            data        : JSON.stringify(data), // our data object
       	            dataType    : 'json', // what type of data do we expect back from the server
                        encode          : true,
                        contentType: 'application/json; charset=utf-8' 
       	        }).then(function (data) {
       	        	
       	        	parent.window.HideMask();
       	        	if(data !="")
               		{
       	        		var val  = data[0];
       	        		for(var i in val)
   	        			{
       	        			document.getElementById(i).value = val[i];
   	        			}
               		}
       	        	Alert(resources_SuccessfullySaved);
       	            //BuildGrid(data);
       	        }).fail(function (xhr) {
       	        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
       	            Alert(node.innerHTML);
       	        });
       		
//	        },
//	        error: function()
//	        {
//	        	 window.parent.HideMask();
//	        }
//	    });
	 
	
}

function manageDisplayCtrl()
{
	for(var i in displayCtrl)
	{
		var x 				= displayCtrl[i];
		var key 			= x.fieldName;
		var fieldValues 	= x.fieldValues;
		var fieldOper 		= x.fieldOper;
		var idval 			= x.id;
		if($("#"+key))
		{
			$("#"+key).change({fieldValues: fieldValues, fieldOper: fieldOper,idval:idval},function(event){
				var cn     = 0;
				if(event.data.fieldOper == 'IN')
				{
					var fields = event.data.fieldValues.split(',');
					
				    for (var j = 0; j < fields.length; j++) 
				    {
				    	if(fields[j] == $(this).val())
				    	{
				    		document.getElementById(event.data.idval).setAttribute("type","text");
				    		$('#tr_'+event.data.idval).show();
				    		
				    		cn = cn+1;
				    	}
				    }
				}
			    if(cn == 0)
			    {
			    	document.getElementById(event.data.idval).setAttribute("type","hidden");
			    	$('#tr_'+event.data.idval).hide();
			    }
		    });
		}
		
		$("#"+key).change();
		
	}
}

function onChangePriority(obj)
{
	var fieldToAdjust = obj.getAttribute("DateFieldToAdjust");
	var hijrifieldToAdjust = obj.getAttribute("HijriDateFieldToAdjust");
	var numberOfDays = $('option:selected', obj).attr('nbdays');
	if($("#"+fieldToAdjust))
	{
		if(numberOfDays!=-1){
			var dat = new Date();
			var startDate = dat.setDate(dat.getDate() + parseInt(numberOfDays)); 
			var dateString = '';
			var days = dat.getDate();
			if (days.toString().length < 2) days = '0' + days;
			var month = dat.getMonth()+1;
			if (month.toString().length < 2) month = '0' + month;
			var year = dat.getFullYear();
			$("#"+fieldToAdjust).val(days+"/"+month+"/"+year);
			$("#"+fieldToAdjust).change();
		}else{
		    $("#"+fieldToAdjust).val("");
			$("#"+fieldToAdjust).change();
		}
	}
}

function addDays(days)
{
    var dat = new Date(this.valueOf());
    dat.setDate(dat.getDate() + days);
    return dat;
}

function checkCorrespondence()
{
	debugger;
	var externalReferenceNumber=$('#EXTERNAL_REFERENCE').val();
	var EXTERNAL_REF_DATE_HIJRI=$('#EXTERNAL_REF_DATE_HIJRI').val();
	var sendingEntity=$('#SOURCE').val();
    var date = new Date();
	  var currentHijriDate = gregorianHijriConvert( date.getDate(),date.getMonth()+1, date.getFullYear());
	  var hijriYear = currentHijriDate.year;
	  var res; 
	  
	  $.ajax({
		   url: document.getElementById('ActionsUrlHidden').value+"checkDocumentExisting&externalReferenceNumber=" + externalReferenceNumber+ "&EXTERNAL_REF_DATE_HIJRI="+EXTERNAL_REF_DATE_HIJRI+"&sendingEntity="+sendingEntity+"&hijriYear=" + hijriYear,
		   cache: false,
		   async: false,
		   success: function(data) {
		   res = data
		   }
		  });
	  
	  return res;
}

function saveEscalationForm()
{

	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
		formData.folderId = document.getElementById("DKEY").value;
		formData.BRANCH_ID = document.getElementById("branchId").value;
		data.form = formData;
		parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=updateEscalationRules', // the url where we want to POST
			            data        : JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	parent.window.HideMask();
			        	Alert(resources_GeneratedSuccessfully);
			        	window.parent.CloseDialog();
			            //BuildGrid(data);
			        }).fail(function (xhr) {
			        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	       	            Alert(node.innerHTML);
			            //Alert(resources_CallFailed);
			        });
}


function SaveUserProperties()
{

	 var formData = {};
	 var data     = {};
	 if(!processUserPropertiesData(formData)) return;
		formData.folderId = document.getElementById("DKEY").value;
		data.form = formData;
		parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=savepermissions', // the url where we want to POST
			            data        : JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	parent.window.HideMask();
			        	Alert(resources_SuccessfullySaved);
			        	//window.parent.CloseDialog();
			            //BuildGrid(data);
			        }).fail(function (xhr) {
			        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	       	            Alert(node.innerHTML);
			            //Alert(resources_CallFailed);
			        });
}

function saveBranchEscalationForm()
   {
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
		formData.folderId = document.getElementById("DKEY").value;
		data.form = formData;
//		parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=updateBrancheEscalationRules', // the url where we want to POST
			            data        : JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	Alert(resources_GeneratedSuccessfully);
			        	window.parent.CloseDialog();

			        }).fail(function (xhr) {
			        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	       	            Alert(node.innerHTML);
			            //Alert(resources_CallFailed);
			        });
}



function respondToOriginalFolderRequest(action) {
	var formData = {};
	var data     = {};
	if(!processData(formData)) return;
	var requestId = $("#FolderId").val();
	formData.DKEY = $("DKEY").val();
	if (!formData.DKEY) {
		formData.DKEY = requestId;
	}
	var functionToExecute;
	var confirmMessage;
	if (action === "approve") {
		formData.userLanguage = document.getElementById("LanguageHidden").value;
		triggerCheck(formData);
		window.originalRequestApproveDialog(
				formData,
				function(formData){
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value + 'approveoriginalfolderrequest&data=' + JSON.stringify(formData),
						cache: false,
						type:"POST",
						success:function(formData) {
							window.parent.CloseDialog();
							window.parent.refreshGrid();
						}
					});
				},
    			function (xhr) {
					//Alert(resources_CallFailed);
				}					
		)
	} else if (action === "reject") {
		window.originalRequestReject(
				formData,
				function(formData){
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value + 'rejectoriginalfolderrequest&data=' + JSON.stringify(formData),
						cache: false,
						type:"POST",
						success:function(formData) {
							window.parent.CloseDialog();
							window.parent.refreshGrid();
						}
					});
				},
    			function (xhr) {
					//Alert(resources_CallFailed);
				}
			)
	} else if (action === "close") {
		var url= showPage
		+ 'Templates/FillingPlanForm.html&UseFM=yes&requestId=' + requestId;
		window.parent.OpenWindow('DialogIframe', 'DialogDiv',url , $(window.parent).width()/2, $(window.parent).height()-300,
				resources_ChooseFilingPlan, false, false);
	}
}

function requestOriginalFolder() {
	var formData = {};
	var data     = {};
	var iselectronic = window.parent.document.getElementById("Electronic").value;
	if(!processData(formData)) return;
	if(iselectronic == 'false'){    		
		window.parent.ShowAlert('error', resources_Warning, resources_SelectedMustElectronic);
	}else{
		var jsonData = {};
		jsonData.token = document.getElementById("TokenHidden").value;
		jsonData.delegateUserGctId = document.getElementById("DelegatedUserGtIdHidden").value;
		jsonData.delegateStructureGctId = document.getElementById("DelegatedUserStcGtIdHidden").value;
		jsonData.documentId = document.getElementById("FolderId").value;
		jsonData.transfers = document.getElementById("TransferIdHidden").value;
		jsonData.fromWhere = GetQueryString('fromWhere')!=null?GetQueryString('fromWhere'):"";  
		jsonData.userLanguage = document.getElementById("LanguageHidden").value;
		window.parent.originalFolderRequestDialog(
			jsonData,    	
			function(data) {
				$.ajax({
					url: document.getElementById("ActionsUrlHidden").value + 'originalfolderrequest&data=' + JSON.stringify(data),
					cache: false,
					type:"POST",
					success:function(data) {
						window.top.RefreshTree();
					}
				});
			},
			function (xhr) {
				//Alert(resources_CallFailed);
			}
		);
	}
}

function saveExtOrg() {

	var formData = {};
	var data = {};

	formData.ORG_NAME = document.getElementById("ORG_NAME").value;
	formData.ORG_ADR = document.getElementById("ORG_ADR").value;
	formData.ORG_EMAIL = document.getElementById("ORG_EMAIL").value;
	formData.ORG_TEL = document.getElementById("ORG_TEL").value;
	formData.ORG_NAME_AR = document.getElementById("ORG_NAME_AR").value;
	if (!processData(formData))
		return;

	data.form = formData;
	debugger;
	$.ajax({
		type : 'POST',
		url : 'CTSC?C=addnewexternalorganization',
		data : JSON.stringify(data),
		dataType : 'json',
		encode : true,
		contentType : 'application/json; charset=utf-8'
	}).then(function(data) {
		if (data == true) {
			//Alert(resources_GeneratedSuccessfully);
			
			Swal.fire({
				title: resources_done,
				text: resources_GeneratedSuccessfully,
				showCloseButton: true,
				confirmButtonText: resources_ok,
				icon: 'success'
			});
			
	}
		})
	.fail(
			function(xhr) {
				Alert(resources_CallFailed);
				var node = (new DOMParser()).parseFromString(xhr.responseText,
						"text/xml").documentElement;
				Alert(node.innerHTML);
				// Alert(resources_CallFailed);
			});
}
function checksendDocument(data){ 
	
	var sendtoInetgeratedamanat =is_sendtoInetgeratedamanat();
	debugger;
	  if(sendtoInetgeratedamanat != ''){
		  var sendLin =resources_sendLinkedCorrespondenceConfirmation_1 + '\n' + resources_sendLinkedCorrespondenceConfirmation_2 +'\n' +sendtoInetgeratedamanat+'\n'+resources_sendLinkedCorrespondenceConfirmation_3+'\n'+resources_sendLinkedCorrespondenceConfirmation_4
			window.parent.ShowConfirmation(resources_sendtoInetgeratedamanat, sendLin, function (inputValue) {
				if (inputValue == false){
					return;
				}else{
					sendDocument(data);
		        }
		    });
		}else{
 			sendDocument(data);
		}
	
}

function is_sendtoInetgeratedamanat(){
 	var alriyad_val = '7424';  
	var jeddi_val = '7497';  
	var maka_val = '7568';  
	var dmam_val = '7730';  
	var aseer_val = '7980';  
	var alhasa_val = '8020';  
	var multipleSelectedValues = '';  
 
	var amana =  false;  
	  var val = $("#TARGET").val();
	  	if(val != null)
				{
					  			var inputValue_val = '';
 					   				switch(val) {
 					   				  case alriyad_val:
 					   					inputValue_val=resources_alriyad; 
 					   				    break;
 					   				  case jeddi_val:
 					   					inputValue_val=resources_jeddi; 	
 					   				    break;
 					   				  case maka_val:
 					   					inputValue_val=resources_maka; 	
 					   				    break;
 					   				  case dmam_val:
 					   					inputValue_val=resources_dmam; 	
 					   				    break;
 					   				  case aseer_val:
 					   					inputValue_val=resources_aseer; 	
 					   				    break;	
 					   				case alhasa_val:
 					   				inputValue_val=resources_alhasa;
					   				    break;
 					   				} 	
				}
	  	
	  	 
	  	return inputValue_val;
}
function is_sendtoInetgeratedamanatCC(){
	debugger;
 	var alriyad_val = '7424';  
	var jeddi_val = '7497';  
	var maka_val = '7568';  
	var dmam_val = '7730';  
	var aseer_val = '7980';  
	var alhasa_val = '8020';  
	var multipleSelectedValues = '';  
 
	var amana =  false;  
	var amanaout=  false;  
	  var val = $("#CCEXTERNAL").val();
	  	if(val != null)
				{
					if(val.constructor.name == "Array")
					{
 				           if(val!=null && val.length >0)
				           {
 				        		for(var ee=0;ee<val.length;ee++)
 					           	{
 					           		
 				        			inputValue=val[ee];
 				        			
 				        			amana =  false;
 				        			var inputValue_val = '';
 					   				switch(inputValue) {
 					   				  case alriyad_val:
 					   					inputValue_val=resources_alriyad; 
						           			amana =  true; 
 					   				    break;
 					   				  case jeddi_val:
 					   					inputValue_val=resources_jeddi; 	
						           			amana =  true;
 					   				    break;
 					   				  case maka_val:
 					   					inputValue_val=resources_maka; 	
						           			amana =  true;
 					   				    break;
 					   				  case dmam_val:
 					   					inputValue_val=resources_dmam; 	
						           			amana =  true;
 					   				    break;
 					   				  case aseer_val:
 					   					inputValue_val=resources_aseer; 	
						           			amana =  true;
 					   				    break;	
 					   				case alhasa_val:
 					   				inputValue_val=resources_alhasa;
					           			amana =  true;
					   				    break;
 					   		    default:
 					   		       amanaout=  true;
 					   				}
 					   			 if(inputValue_val != null  && inputValue_val !=''){
 					   				if(multipleSelectedValues != null  && multipleSelectedValues !='' && amana == true){
 					           			multipleSelectedValues=multipleSelectedValues+","+inputValue_val;
 					        			}else{
 						           			multipleSelectedValues=inputValue_val;

 					        			}
 					   			 }

 					           	}	 
						   }
					}
				}
	  	
	  	if(multipleSelectedValues != null  && multipleSelectedValues !='' && amanaout == true){
    			multipleSelectedValues=multipleSelectedValues+","+resources_sendLinkedCorrespondenceConfirmation_8;
 			}
	  	return multipleSelectedValues;
}

function verifyPhoneNumber() {
	if ($("#DocumentCatgeoryHidden").val() != "Incoming") {
		return true;
	}
	if ($("#REFERENCE_NUMBER").val() != "") {
		return true;
	}
	var phoneNumber = $("#PHONE_NUMBER").val();
	var folderId = document.getElementById("FolderId").value
	if (phoneNumber == null || phoneNumber.trim() == "") {
		return true;
	}
	var result = false;
	$.ajax({
		url: 'CTSC?C=sendverificationcode',
		data: JSON.stringify({"phoneNumber" : phoneNumber,"folderId" : folderId}),
		contentType: "application/json; charset=utf-8",
        async: false,
        cache: false,
        dataType: "text",
        type        : 'POST',
        success: function(resp) {
        	debugger;
        	var sentCode = resp;
        	if(sentCode == '-1')
        		result = true;
        	else{
        		var enteredCode = window.top.prompt(RESOURCE_VERTIFICATIONCODE);
            	if (sentCode == enteredCode) {
            		result = true;
            	} else {
            		alert(resources_WRONGVERTIFICATIONCODE);
            	}
        	}
        	
        }
	});
	return result;
}



