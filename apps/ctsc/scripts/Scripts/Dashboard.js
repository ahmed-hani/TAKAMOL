$(document).ready(function () {
//	if($('#YearInput').val().trim()
	setDefaultHijriYear();
	var isOpened = false;
	var Store = [];
	var SelectedIndex;
	var contactsObj = [];
//	document.getElementById("username").innerHTML = document.getElementById('FullNameHidden').value;
//	document.getElementById("username").style.fontWeight = 'bold';
	// mfd - issue m498 ->
	/*var userDepartments = document.getElementById('UserDepartments').value;
    var userDefaultDepartment = document.getElementById('UserDefaultDepartment').value;
    var userDep = userDepartments.substr(1,userDepartments.length-2);
    var arrayDepartments = userDep.split(',');
    var depInput = document.getElementById('DepartmentInput');
    var departments = [];
    var currentDep;
    for(var i = 0; i < arrayDepartments.length; i++) {
        var depKey = arrayDepartments[i].split("=");
        if(depKey[0].trim() == userDefaultDepartment)
        	currentDep = depKey[0].trim();
        	
        departments.push({ id: depKey[0].trim(), text: depKey[1].trim() })
    }
    $('#DepartmentInput').select2({
        data: departments,
    });
    $('#DepartmentInput').select2().val(currentDep).trigger("change");*/
//	var userDefaultDepartment = document.getElementById('UserDefaultDepartment').value;
//    var departments = [];
//    var currentDep;
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'getctsdepartments',
//        cache: false,
//		async: false,
//        success: function(data) {
//            for(var i = 0; i < data.userDepartment.length; i++) {
//                if(data.userDepartment[i]!=null){
//                   if(data.userDepartment[i].RoleKey.trim() == userDefaultDepartment)
//                        currentDep = data.userDepartment[i].RoleKey.trim(); 
//                    departments.push({ id: data.userDepartment[i].RoleKey.trim(), text: data.userDepartment[i].RoleName${se.language} })
//                }
//            }
//            $('#DepartmentInput').select2({
//                data: departments,
//            });
//            $('#DepartmentInput').select2().val(currentDep).trigger("change");
//        }
//    });
    // mfd - issue m498 <-
    
//    drawIsOverdueTransfersIncomming();
//    drawIsOverdueTransfersInternal();
//    drawPercentageByCorr();
//    handleInboxNotReadCounters();
//    generateOverDueGrid();
//    drawPercentageByCategory();
	
	var documentTypes = [];
	documentTypes.push({ id: '0', text: " ", selected: true });
	documentTypes.push({ id: 'Incoming', text: resources_Incoming});
	documentTypes.push({ id: 'Internal', text: resources_Internal});
	documentTypes.push({ id: 'Outgoing', text: resources_Outgoing});
	 $('#ServiceTypeInput').select2({
	        data: documentTypes
	    });
	
	 var SecretTypes = [];
		if("${se.user_SEARCH_ALL_PRIVATE}" == '1' || "${se.user_SEARCH_ALL_PRIVATE}" == 'true'){
		    		SecretTypes.push({ id: '1', text: resources_Privacy_usual });
		    		SecretTypes.push({ id: '2', text: resources_Privacy_secret});
					SecretTypes.push({ id: '3', text: resources_Privacy_topsecret , selected: true});
		    		
				    }else{
				    	SecretTypes.push({ id: '1', text: resources_Privacy_usual  , selected: true});
						SecretTypes.push({ id: '2', text: resources_Privacy_secret});
						SecretTypes.push({ id: '3', text: resources_Privacy_topsecret });
						
				    }
		 $('#SecretTypeInput').select2({
		        data: SecretTypes
		    });
 $('#form1').show();
    
    var calcHeightA1 = ($( window ).height())- $("#A1").height() - $(".home_RightPanel_Menu").height() - $(".home_TopPanel").height()-90;
    $('#searchGridDiv').css('height', "445px");
    $('.DataGrid').css('height', '100% !important');
});

function interceptKey(e){
	        var unicode=e.keyCode? e.keyCode : e.charCode;
	        if(unicode == 13){
	        	SearchHome();
	        }
	    }
function Save() {
    data = {
    	token: document.getElementById('TokenHidden').value,
        defaultDepartment: $('#DepartmentInput').select2().val(),
    };
    postedData = JSON.stringify(data);
	debugger;
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'SaveUserDepartment',
        data:{"data" :postedData},
        processData: true,
		async: false,
        error: function (xhr) {
        }
    }).then(function (result) {
        SaveSuccess('True');
    }).fail(function (xhr) {
        alert(xhr);
    });
}

function SaveSuccess(refreshparent) {
//    Alert(resources_SuccessfullySaved);
    if (refreshparent == 'True') {
        window.parent.location.reload();
    }
}

function generateOverDueGrid()
{

	document.getElementById("frmGrid").src = "GetRecords?Template=apps/ctsc/templates/genericDataTableDashboard.html&DBName=CTS&TableName=CTS_FOLDER_TRANSFER&iconsToDisplay=0&UseFM=yes&hideToolbar=true&Department="+document.getElementById('UserDefaultDepartment').value+"&User="+document.getElementById('UserCode').value;
}

function drawOverdueTransfers(){
	var ctx2 = document.getElementById("myChart2").getContext("2d");
	var legend2 = document.getElementById("legend2");
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByOverdueTransfers&token=' + document.getElementById('TokenHidden').value/*+'&Department='+document.getElementById('UserDefaultDepartment').value+'&User='+document.getElementById('TokenHidden').value*/ 
	}).then(function (data) {
		HideMask();
        for (var i = 0; i < data.length; i++) {
        	labels[i] = data[i].label
            datas[i] = data[i].value;
        }
        
		drawBarChart(ctx2, legend2, labels, datas);
	}).fail(function () {
		HideMask();
	});
}

function drawIsOverdueTransfersIncomming(){
	var ctx2 = document.getElementById("myChart2").getContext("2d");
	var legend2 = document.getElementById("legend2");
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByOverdueTransfers&type=Incoming&token=' + document.getElementById('TokenHidden').value+'&Department='+document.getElementById('UserDefaultDepartment').value+'&User='+document.getElementById('UserCode').value
	}).then(function (data) {
		HideMask();
		drawTransfersDueDoughnutChart(ctx2,legend2, data);
//		drawBarChart(ctx2, legend2, labels, datas);
	}).fail(function () {
		HideMask();
	});
}

function drawIsOverdueTransfersInternal(){
	var ctx2 = document.getElementById("myChart4").getContext("2d");
	var legend2 = document.getElementById("legend2");
	var datas = [];
    var labels = [];
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByOverdueTransfers&type=Internal&token=' + document.getElementById('TokenHidden').value+'&Department='+document.getElementById('UserDefaultDepartment').value+'&User='+document.getElementById('UserCode').value
	}).then(function (data) {
		HideMask();
		drawTransfersDueDoughnutChart(ctx2,legend2, data);
//		drawBarChart(ctx2, legend2, labels, datas);
	}).fail(function () {
		HideMask();
	});
}

//function drawPercentageByStatus(){
//	var ctx3 = document.getElementById("myChart3").getContext("2d");
//	var legend3 = document.getElementById("legend3");
//	$.ajax({
//		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStatus&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category')+'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')
//	}).then(function (data) {
//		HideMask();
//		drawDoughnutChart(ctx3,legend3, data);
//	}).fail(function () {
//		HideMask();
//	});
//}

function handleInboxNotReadCounters()
{
//	alert(1);
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondencesNotRead&token=' + document.getElementById('TokenHidden').value+'&Department='+document.getElementById('UserDefaultDepartment').value+'&User='+document.getElementById('UserCode').value
	}).then(function (data) {
		HideMask();
		var totalCount = 0;
        for (var i = 0; i < data.length; i++) 
        {
        	totalCount = totalCount + parseInt(data[i].value);
        	
        	if(data[i].label == 'Incoming')
        	{
        		if(data[i].value > 0)
        		{
        			$('#incommingCor').show();
        			$('#incomCount').html(data[i].value);
        		}
        	}
        	else if(data[i].label == 'Outgoing')
        	{
        		if(data[i].value > 0)
        		{
        			$('#outGoingCor').show();
        			$('#outgoingCount').html(data[i].value);
        		}
        	}
        	else if(data[i].label == 'Internal')
        	{
        		if(data[i].value > 0)
        		{
        			$('#internalCor').show();
        			$('#internalCount').html(data[i].value);
        		}
        	}
        }
        $('#totalCountCor').html(totalCount);
       
	})
	.fail(function () {
		HideMask();
	});  
}
function drawPercentageByCorr(){	debugger
	var ctx3 = document.getElementById("myChart3").getContext("2d");
	var legend3 = document.getElementById("legend3");
	var datas = [];
	var dataClosed = [];
	var dataInbox = [];
	var dataCreated = [];
	var dataSent = [];
	var labels = [];
	 labels[0] = 'Incoming';
	 labels[1] = 'Outgoing';
	 labels[2] = 'Internal';
	$.ajax({
		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStatus&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category')+'&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')+'&Department='+document.getElementById('UserDefaultDepartment').value+'&User='+document.getElementById('UserCode').value
	}).then(function (data) {
		HideMask();
        for (var i = 0; i < data.length; i++) {
        	if(data[i].transferStatus == 'Closed')
        	{
        		if(data[i].label == 'Outgoing')
        		{
        			dataClosed[1] = data[i].value;
        		}
        		else if(data[i].label == 'Incoming')
        		{
        			dataClosed[0] = data[i].value;
        		}
        		else if(data[i].label == 'Internal')
        		{
        			dataClosed[2] = data[i].value;
        		}
        	}
        	else if(data[i].transferStatus == 'Inbox')
        	{
        		if(data[i].label == 'Outgoing')
        		{
        			dataInbox[1] = data[i].value;
        		}
        		else if(data[i].label == 'Incoming')
        		{
        			dataInbox[0] = data[i].value;
        		}
        		else if(data[i].label == 'Internal')
        		{
        			dataInbox[2] = data[i].value;
        		}
        	}
        	else if(data[i].transferStatus == 'Created')
        	{
        		if(data[i].label == 'Outgoing')
        		{
        			dataCreated[1] = data[i].value;
        		}
        		else if(data[i].label == 'Incoming')
        		{
        			dataCreated[0] = data[i].value;
        		}
        		else if(data[i].label == 'Internal')
        		{
        			dataCreated[2] = data[i].value;
        		}
        	}
        	else if(data[i].transferStatus == 'Sent')
        	{
        		if(data[i].label == 'Outgoing')
        		{
        			dataSent[1] = data[i].value;
        		}
        		else if(data[i].label == 'Incoming')
        		{
        			dataSent[0] = data[i].value;
        		}
        		else if(data[i].label == 'Internal')
        		{
        			dataSent[2] = data[i].value;
        		}
        	}
        	
        }
        drawCorrBarChart(ctx3, legend3, labels, dataClosed,dataInbox,dataCreated,dataSent);
       
	})
	.fail(function () {
		HideMask();
	});  
	 
//	$.ajax({
//		url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStatus&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category')+'&transferStatus=Inbox&fromDate='+GetQueryString('fromDate')+'&toDate='+GetQueryString('toDate')
//	}).then(function (data) {
//		HideMask();
//		alert(data.length);
////    		drawDoughnutChart(ctx3,legend3, data);
//        for (var i = 0; i < data.length; i++) {
//        	labels[i] = data[i].label
//        	dataInbox[i] = data[i].value;
//        }
//	}).fail(function () {
//		HideMask();
//	});  
}


function drawPercentageByCategory(){
	var ctx = document.getElementById("myChart4").getContext("2d");
	var legend1 = document.getElementById("legend4");
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetCorrespondenceByStructure&token=' + document.getElementById('TokenHidden').value+'&Category='+GetQueryString('Category') 
    }).then(function (data) {
        HideMask();

        drawDoughnutChart(ctx,legend1, data);
        
    }).fail(function () {
        HideMask();
    });
}

function ValidateSearchClick() {
	if ($('#YearInput').val().trim() == '')
		{return false;}
	return true;
}

function SearchHome()
{	
	debugger;
	var where = '';
	if(ValidateSearchClick()){
		if ($('#ReferenceNumberInput').val().trim() != '' && $('#YearInput').val().trim() != '') {
			searchedRefNb = $('#YearInput').val().trim() +'/'+$('#ReferenceNumberInput').val().trim();
			where = "(  REFERENCE_NUMBER like '%" + searchedRefNb + "%' OR (REFERENCE_NUMBER = '"+$('#ReferenceNumberInput').val().trim()+"' and YEAR = "+$('#YearInput').val().trim()+")) ";
		}
		
		if ($('#LabelInput').val().trim() != '') {
			if (where != '') {
				where += " and  LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
			} else {
				where = "LOWER(LABEL) like LOWER('%" + $('#LabelInput').val() + "%')";
			}
		}
		
		if($('#YearInput').val().trim() !=""){
			if (where != '') {
				where += " and YEAR = " + $('#YearInput').val().trim() + " ";
			} else {
				where = " YEAR = " + $('#YearInput').val().trim() + " ";
			}
		}
		
		
	    if ($('#ExReferenceNumberInput').val() != '') {
	        if (where != '') {
	            where += "  and  EXTERNAL_REFERENCE like '" + $('#ExReferenceNumberInput').val() + "'";
	        } else {
	            where = " EXTERNAL_REFERENCE like '%" + $('#ExReferenceNumberInput').val() + "%'";
	        }
	    }	
	    
	    if ($('#ServiceTypeInput').val() != '' && $('#ServiceTypeInput').val() != '0' ) {
	        if (where != '') {
	            where += " and  TYPE =  '" + $('#ServiceTypeInput').val() + "'";
	        } else {
	            where = "TYPE = '" + $('#ServiceTypeInput').val() + "'";
	        }
	    }	
	    
	    var userId = document.getElementById("TokenHidden").value;
	    var UserCode = document.getElementById("UserCode").value;
	    var branch_id = document.getElementById("branchId").value;
	    var includecheckBox = document.getElementById("IncludeAll");
	    var prv = document.getElementById("SecretTypeInput").value;
	    
//		var prv = '${se.ctsUserDepartmentPrivacy}';
//		if(prv=='')
//			prv = '1';
	    //MBA
		
		where +=" and privacy <= "+prv+" and ( ";
		
		if("${se.user_SEARCH_ALL_PRIVATE}" == '1' || "${se.user_SEARCH_ALL_PRIVATE}" == 'true')
		{
			if(includecheckBox!=null)
			{
				if(includecheckBox.checked == true)
				{
					where += " 1=1 ";
				}else{
					where += " (dkey in (select folder_id from cts_transfer where (transfer_from_branch_id = "+ branch_id +" or transfer_to_branch_id = "+ branch_id +") AND HIJRI_YEAR = "+$('#YearInput').val().trim()+" ))";
				}
			}
		}
		else
		{
			where += "(";
			if("${se.USER_SEARCH_ALL}" == '1' || "${se.USER_SEARCH_ALL}" == 'true')
			{
				if(includecheckBox!=null)
				{
					if(includecheckBox.checked == true)
					{
						where += " privacy = 1 ";
					}
					else
					{
						where += " (privacy = 1  and dkey in  (select folder_id from cts_transfer where (transfer_from_branch_id = "+ branch_id +" or transfer_to_branch_id = "+ branch_id +") AND HIJRI_YEAR = "+$('#YearInput').val().trim()+" ))";
					}
				}
				else
				{
					where += " (privacy = 1  and dkey in  (select folder_id from cts_transfer where (transfer_from_branch_id = "+ branch_id +" or transfer_to_branch_id = "+ branch_id +") AND HIJRI_YEAR = "+$('#YearInput').val().trim()+" ))";
				}
				where += " OR ";
			}
			
			var depts =$("#departments").val();
			if(prv>1)
			{
				depts = document.getElementById('UserlevelDepartments').value;
			}	
			where += " dkey in (select folder_id from cts_transfer where ( (transfer_from_dept in ("+depts+") AND TRANSFER_FROM_BRANCH_ID = "+ branch_id +") or ( transfer_to_dept in ("+depts+")  AND TRANSFER_TO_BRANCH_ID = "+ branch_id +" )) AND HIJRI_YEAR = "+$('#YearInput').val().trim()+" )";
			
			where += ")";
		}
		
		where += ")"
		
				document.getElementById("searchGrid").name=" AND "+where
				var oneInbox = "${se.one_inbox}";
			  	var url = "ShowPageCustom?Template=apps/PSD/templates/genericDataTable.html&NodeName=CSFOLDER_SEARCH&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=true&jsonCount=yes";
			  	// var url = "GetCTSRecords?Template=apps/PSD/templates/genericDataTable.html&NodeId=144&Where=customInput=144&iconsToDisplay=1&UseFM=yes&oneInbox="+oneInbox+"&hideToolbar=true&hideSearch=true";
			  	document.getElementById("searchGrid").src=url;
		
		
	}
	else{Alert(resources_FillSearchCriteria);}
}


function showNewGrid(documentId)
{	debugger
	var calcHeightA3 = ($( window ).height())- $("#A1").height() - $(".home_RightPanel_Menu").height() - $(".home_TopPanel").height()-300;
	$("#A2").css('height','250px');
	$('#searchGridDiv').css('height', "187px");
	$("#A3").show();
	$("#A3").css('height',calcHeightA3+"px");
	$("#grid_ifr_searchDiv").css('height',calcHeightA3-70+"px");
	$("#hideIcon").show();
	$("#showIconBig").show();
	
	
	var filter = " (FOLDER_ID = "+documentId+" AND TRANSFER_TO_DEPT IS NOT NULL    AND PARENT_TRANSFER IS not NULL and (TRANSFER_TO_DEPT in(${se.ctsDepartments}) or TRANSFER_FROM_DEPT IN (${se.ctsDepartments}))) ";
	if("${se.ctsActiveUser}" == "admin" || "${se.ACCESS_ALL}" == '1')
	{
		filter = " (FOLDER_ID = "+documentId+" AND TRANSFER_TO_DEPT IS NOT NULL) ";
	}
	
	filter += " OR (transfer_id =  GET_DOCUMENT_LAST_TRANSFER(GET_DOCUMENT_LAST_TASDEED("+documentId+"))) ";
	if("${se.ctsDelegationMode}" == 'true'){
		var prv = '${se.delegate_for}';
		var additionalQueryString = '&delegationGctId=' + prv + '&delegatedDepartment=' + prv   ;
	} 
	document.getElementById('grid_ifr_search').name = filter;
	 document.getElementById('grid_ifr_search').src = "ShowPageCustom?Template=apps/PSD/templates/genericDataTableSearch.html&NodeName=CTS_FOLDER_TRANSFER_INTOUT_AR&NodeId=6744&" + additionalQueryString +"&iconsToDisplay=1&UseFM=yes&hideToolbar=true&hideSearch=false&disableHeaderWhere=true&OrderBy=Transfer_Date desc,Transfer_Time desc"; 
 //	$("#DisplaySearchResult").show();
//	 isOpened = false;
//     MaximizeSearchResults();

}

function setDefaultHijriYear(){
    var currentDateS = new Date();
    var day = currentDateS.getDate();
    var month = currentDateS.getMonth();
    var year = currentDateS.getFullYear();
    var hijriss = gregorianHijriConvert(day, month+1, year);
    searchYear = hijriss.year;
    $("#YearInput").val(hijriss.year);
}




function MaximizeSearchResults() {
	debugger
    if (isOpened) {
        $('#tb_Actions').css('display', 'block');
        $('#FullSearchPage').css('height', 'calc(100% - 42px)');
        $('#SearchDataTable_wrapper').css('height', 'calc(100% - 22px)');
        $('.TabbedForm').css('display', 'block');
        $('.TabbedForm').css('height', '91%');
//        $('#site-toolbarId').css('display', 'none');
        $("#div_TabsIframes").slideDown("medium", function () {
            ShowSearchResultsBlock();
        });
        $("#ResultsIcon").addClass("icon-maximizeSearch");
        $("#ResultsIcon").removeClass("icon-minimizeSearch");
        $("#ResultsIcon").parent().addClass("Alone");
        $("#ResultsIcon").attr('title', resources_MaximizeSearchResults);

        isOpened = false;
    } else {
    	$("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        $('#DisplaySearchResult').css('height', '100%');
       // $('#tb_Actions').css('display', 'none');
        $('#FullSearchPage').css('height', '100%');
        $('#SearchDataTable_wrapper').css('height', 'calc(100% - 2px)');
        $('.TabbedForm').css('display', 'none');
        $("#div_TabsIframes").slideUp("medium", function () {
            ShowSearchResultsBlock();
        });
        $("#ResultsIcon").removeClass("icon-maximizeSearch");
        $("#ResultsIcon").addClass("icon-minimizeSearch");
        $("#ResultsIcon").parent().removeClass("Alone");
        $('#site-toolbarId').css('display', 'block');
        $("#ResultsIcon").attr('title', resources_MinimizeSearchResults);
        isOpened = true;
    }
}

function ShowSearchResultsBlock() {
	    var calculatedHeight = document.getElementById('FullSearchPage').clientHeight - document.getElementById('TabbedForm').clientHeight - $('#FullSearchPage').css("marginTop").replace('px', '');
	    $("#DisplaySearchResult").css("height", calculatedHeight);
	    $("#DisplaySearchResult").show();
}
function ToggleSearchResultsBlock() {
    if ($("#SearchDataTable").find("tr").length > 0) {
        if (isOpened) {
            $("#TabbedForm, #DisplaySearchResult, #DisplaySearchResult > .inbox_Menu > .site-toolbar").show();
            $("#TabbedForm").css("height", "calc(100% - 42px)");
            $("#DisplaySearchResult").css("height", "42px");
            $("#DisplaySearchResult").hide();
            isOpened = false;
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


$("#hideIcon").click(function() {
  	$('#searchGridDiv').css('height', "187px");
	$("#A3").show(); 	
     $("#A2").hide();
    var calcHeightA3 = ($( window ).height())- $("#A1").height() - $(".home_RightPanel_Menu").height() - $(".home_TopPanel").height()-90;
	$("#A3").css('height', calcHeightA3+"px");
	$("#grid_ifr_searchDiv").css('height',calcHeightA3-70+"px");
    $("#showIcon").show();
 });
$("#showIconBig").click(function() {
	debugger
    $("#A3").hide();
    var calcHeightA3 = ($( window ).height())- $("#A1").height() - $(".home_RightPanel_Menu").height() - $(".home_TopPanel").height()-90;
	$("#A2").css('height', calcHeightA3+"px");
	$("#searchGridDiv").css('height',calcHeightA3-70+"px");
    
  });

$("#showIcon").click(function() {
	debugger
	var calcHeightA3 = ($( window ).height())- $("#A1").height() - $(".home_RightPanel_Menu").height() - $(".home_TopPanel").height()-300;
	$("#A2").show();
	$("#A2").css('height','250px');
	$('#searchGridDiv').css('height', "187px");
	$("#A3").show();
	$("#A3").css('height',calcHeightA3+"px");
	$("#grid_ifr_searchDiv").css('height',calcHeightA3-70+"px");
	$("#showIcon").hide();
 });

function FillDeRecipient()
{
	debugger;
	  var userId = document.getElementById("TokenHidden").value;
	    var UserCode = document.getElementById("UserCode").value;
	   var selDep = $("#SecretTypeInput").select2('data');
	   var selectedPhysReceiv ;
	    
	    if(selDep == null  || selDep[0] == null ){
 	      }else{
	    	  var selDepName = selDep[0].id;
	  	    var selDepText = selDep[0].text;
	  	  selectedPhysReceiv = $("#SecretTypeInput").val();
	  	       
	     
 	  $.ajax({
          url: document.getElementById("ActionsUrlHidden").value + 'getuserdepartments&filter=' + selectedPhysReceiv+'&userId=' + userId, 
       }).then(function (data) {
    	   var name = data.name;
    	   if(name)
    	   {
    		   document.getElementById('UserlevelDepartments').value=name;
    	   }
    	   else
    	   {
    		   document.getElementById('UserlevelDepartments').value="''";
    	   }    	   
      }).fail(function (xhr) {
          Alert(resources_CallFailed);
          HideMask();
      });
	      }
}