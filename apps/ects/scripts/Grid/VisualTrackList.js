
var visualTrackList = []; 
var quickTrackList = []; 
var sentMailList  = []; 
var visualTrackTable ;
var quickTrackingTable ;

function viewVisualTrackList() {
	if($("#LoadVisualTrackHidden").val()=="yes"){
		
		if ($.fn.dataTable.isDataTable('#visualTrackTable')) {
			$('#visualTrackTable').DataTable().clear();
			$('#visualTrackTable').DataTable().destroy(); 
//			$('#visualTrackTable').html(''); 
		} 
		
    $.ajax({
        url: 'WorkspaceServlet?C=documenttracking&token=' + document.getElementById('TokenHidden').value + '&documentId=' + document.getElementById('DocumentIdHidden').value + '&delegatedId=' +  $('#DelegatedUserGtIdHidden').val(),
        type        : 'POST'
    }).then(function (data) {
    	$("#LoadVisualTrackHidden").val("no");
    	debugger;
    	visualTrackList = [];
    	
        for (var i = 0; i < data.length; i++) {
        	var lang=$("#langaugeHidden").val();
        	
        	var delegateOnBehalf = "";
			var workflow = "";
            var FromUsers = "";
        	 if (data[i].DelegateFor != null && data[i].DelegateFor != "") {
                 delegateOnBehalf = (lang.toUpperCase()=="AR"?data[i].FromUserAr :data[i].FromUser) + " " + resources_OnBehalfOf + " ";
                 FromUsers = delegateOnBehalf + data[i].DelegateFor;
             }
        	 else{
        		 FromUsers = delegateOnBehalf + (lang.toUpperCase()=="AR"?data[i].FromUserAr :data[i].FromUser);
        	 }
			 if (data[i].WORKFLOW_ID != null && data[i].WORKFLOW_ID != "") {
			  workflow = (lang.toUpperCase()=="AR"?"(صندوق طلبات سير العمل)" :"(Workflow requests box)");
			 }
        	  //m3amer -- set correspondence place
			  
			if (data[i].transferStatus=="Withdrawn"){
				visualTrackList.push({ 
					FromUser: FromUsers, 
					ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
					Date: data[i].Date,
					Type: lang.toUpperCase() == "AR" ? (data[i].Type == "TO" ? resources_TO : resources_Cc) : data[i].Type,
					Instruction:"",
					CorresPlace: data[i].CorresPlace,
					Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
            	
            	});
			}else if (data[i].WORKFLOW_ID != null && data[i].WORKFLOW_ID != "" && data[i].transferStatus !="Closed" && data[i].Type != 'CC'){
								visualTrackList.push({ 
									FromUser: FromUsers, 
									ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
									Date: data[i].Date,
									Type: lang.toUpperCase() == "AR" ? (data[i].Type == "TO" ? resources_TO : resources_Cc) : data[i].Type,
									Instruction:"",
									CorresPlace: data[i].CorresPlace+" "+workflow,
									Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
				            	
				            	});
							}else{
				visualTrackList.push({ 
					FromUser: FromUsers, 
					ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
					Date: data[i].Date,
					Type: lang.toUpperCase() == "AR" ? (data[i].Type == "TO" ? resources_TO : resources_Cc) : data[i].Type,
					Instruction:data[i].subject,
					CorresPlace: data[i].CorresPlace,
					Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
					
				});
			}
        	 // visualTrackList.push({ 
            	// FromUser: FromUsers, 
            	// ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
            	// Date: data[i].Date,
            	// Type: lang.toUpperCase() == "AR" ? (data[i].Type == "TO" ? resources_TO : resources_Cc) : data[i].Type,
            	// Instruction:data[i].subject,
            	// CorresPlace: data[i].CorresPlace,
            	// Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
            	
            	// });
        }
        
        viewVisualTrackTable();
        
    });
    
	}
}

function viewVisualTrackTable(){
	debugger;
var cols = [
    { data: "FromUser", title: vis_tra_from, width: "100px"},
    { data: "ToUser", title: vis_tra_to, width: "100px"},
    { data: "Date", title: vis_tra_date, width: "50px"},
    { data: "Type", title: vis_tra_type, width: "50px"},
    { data: "Instruction", title: nonar_instructions, width: "100px"},
    { data: "CorresPlace", title: resources_correspondencePlace, width: "100px"},
    { data: "Purpose", title: vis_tra_goul, width: "300px"}
]
	if(nodeId == 40247)
		cols = [
		    { data: "FromUser", title: vis_tra_from, width: "100px"},
		    { data: "ToUser", title: vis_tra_to, width: "100px"},
		    { data: "Date", title: vis_tra_date, width: "50px"},
		    { data: "Type", title: vis_tra_type, width: "50px"},
		    { data: "Instruction", title: nonar_instructions, width: "100px"},
		    { data: "CorresPlace", title: resources_correspondencePlace, width: "100px"}
		]
//	alert(document.getElementById("nodeId").value);
//	nodeId = document.getElementById("nodeId").value;
	visualTrackTable = $('#visualTrackTable').DataTable( { 
        language: {
            "url": "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt"
        },
        ordering: false,
		filter: false,
        destroy: true,
        pageLength: 10,
        responsive: true,
        "scrollX": true,
//		"scrollY": '70vh',
//		"scrollCollapse": true,
        dom: '<"html5buttons"B>lTfgitp',
        //=============================
         data: visualTrackList,
        columns: cols
    } );
    
}

function openVisualTracking()
{
        var url = "ShowPage?Template=apps/ctsc/templates/Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + (globalRow.DKEY==undefined?globalRow.FOLDER_ID:globalRow.DKEY) + "&transferId=" + globalRow.TRANSFER_ID+"&DocumentCategory="+globalRow.TYPE;
        document.getElementById("iframe_container_inside").src = url;
}

function BuildGrid(){
	var DocumentIdHidden=$("#DocumentIdHidden").val();
	var DocumentCatgeoryHidden=$("#DocumentCatgeoryHidden").val();
	$('#visualTracingModal').modal();
	var url = "ShowPage?Template=apps/ects/visualtracking/TransferVisualTracking.html&UseFM=yes&DKey=" + DocumentIdHidden + "&DocumentCategory=" + DocumentCatgeoryHidden;
//	var url = "ShowPage?Template=apps/ects/visualtracking/VisualTracking.html&UseFM=yes&DKey=" + DocumentIdHidden + "&DocumentCategory=" + DocumentCatgeoryHidden;
	$('#visualTracingIframe').attr('src', url);
}

function BuildQuickTrackingTable() {
	if ($.fn.dataTable.isDataTable('#quickTrackingTable')) {
		$('#quickTrackingTable').DataTable().clear();
		$('#quickTrackingTable').DataTable().destroy();
	}
		
	$.ajax({
		url: 'WorkspaceServlet?C=documentquicktracking&token=' + document.getElementById('TokenHidden').value + '&documentId=' + document.getElementById('DocumentIdHidden').value + '&delegatedId=' +  $('#DelegatedUserGtIdHidden').val(),
		type: 'POST'
	}).then(function (data) {
		quickTrackList = [];
		
		for (var i = 0; i < data.length; i++) {
			var lang=$("#langaugeHidden").val();
			
			var delegateOnBehalf = "";
			var workflow = "";
			var FromUsers = "";
			 if (data[i].DelegateFor != null && data[i].DelegateFor != "") {
				 delegateOnBehalf = (lang.toUpperCase()=="AR"?data[i].FromUserAr :data[i].FromUser) + " " + resources_OnBehalfOf + " ";
				 FromUsers = delegateOnBehalf + data[i].DelegateFor;
			 }
			 else{
				 FromUsers = delegateOnBehalf + (lang.toUpperCase()=="AR"?data[i].FromUserAr :data[i].FromUser);
			 }
			 
			 var acceptOriginal = data[i].AcceptOriginal;
        	 var correspondencePlace = '';
        	 
        	 if(acceptOriginal != null && (acceptOriginal == "1" || acceptOriginal == "true")){
        		 correspondencePlace = resources_OriginalCorrespondences;
        	 }else{
        		 
        		 if(data[i].CorresPlace != null && data[i].CorresPlace == "true"){
        			 correspondencePlace = resources_myCorrespondences;
        		 }else{
        			 correspondencePlace = resources_RoleCorrespondences;
        		 }
        	 }
			 if (data[i].WORKFLOW_ID != null && data[i].WORKFLOW_ID != "") {
			 			  workflow = (lang.toUpperCase()=="AR"?"(صندوق طلبات المخططات)" :"(Workflow requests box)");
			 }
			 if (data[i].WORKFLOW_ID != null && data[i].WORKFLOW_ID != "" && data[i].transferStatus !="Closed" && data[i].Type != 'CC'){
				quickTrackList.push({ 
								FromUser: FromUsers, 
								ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
								Date: data[i].Date,
								Type: lang.toUpperCase() == "AR" ? (data[i].Type == "TO" ? resources_TO : resources_Cc) : data[i].Type,
								CorresPlace: data[i].CorresPlace+" "+workflow,
								Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
							 });
			}else{	
			 quickTrackList.push({ 
				FromUser: FromUsers, 
				ToUser: (lang.toUpperCase()=="AR"?data[i].ToUserAr :data[i].ToUser), 
				Date: data[i].Date,
				Type: lang.toUpperCase() == "AR" ? (data[i].Type == "TO" ? resources_TO : resources_Cc) : data[i].Type,
				CorresPlace: data[i].CorresPlace,
				Purpose: (lang.toUpperCase()=="AR"?data[i].PurposeAr :data[i].Purpose)
			 });
			 }
		}
		
		viewQuickTrackTable();
		
	});
}

function viewQuickTrackTable(){
	
	quickTrackingTable = $('#quickTrackingTable').DataTable( { 
        language: {
            "url": "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt"
        },
        ordering: false,
		filter: false,
        destroy: true,
        pageLength: 10,
        responsive: true,
        "scrollX": true,
//		"scrollY": '70vh',
//		"scrollCollapse": true,
        dom: '<"html5buttons"B>lTfgitp',
        //=============================
         data: quickTrackList,
        columns: [
            { data: "FromUser", title: vis_tra_from, width: "150px"},
            { data: "ToUser", title: vis_tra_to, width: "150px"},
            { data: "Date", title: vis_tra_date, width: "100px"},
            { data: "Type", title: vis_tra_type, width: "50px"},
            { data: "CorresPlace", title: resources_correspondencePlace, width: "100px"},
            { data: "Purpose", title: vis_tra_goul, width: "100px"}
        ]
    } );
    
}

function PrintTrackingTable(){
	
	var date = new Date();
	var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
	var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	
	var reportName = "visualtracking_report";
	var DocumentIdHidden=$("#DocumentIdHidden").val();
	var departmentName =  $("#departmentName").val();

	var paramNames = "currentHijriDate,folderIds";
	var paramValues = currentHijriStr + "~~" + DocumentIdHidden;
	
	var url = "CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&showDeptDesc=true&code=" +
		      reportName + "&paramNames=" + paramNames + "&paramValues=" + paramValues;

	window.open(url);
}

function BuildSentMailTable(){
	if ($.fn.dataTable.isDataTable('#sentMailTrackingTable')) {
		$('#sentMailTrackingTable').DataTable().clear();
		$('#sentMailTrackingTable').DataTable().destroy();
	}
	
	$("#sentMailTrackingTable").html("");
	
	var delegatedId = "";
	return $.ajax({
		url: 'CTSC?C=getHistoryOfSent&token=' + $('#TokenHidden').val() + '&docId=' + $('#DocumentIdHidden').val() + '&delegatedId=' + delegatedId,
		cache: false
	}).done(function (rslt) {
		sentMailList = [];
		if (rslt != "" && rslt.length > 0) {
			for (var i = 0; i < rslt.length; i++) {
				var userName = rslt[i].SentFrom + " ("+rslt[i].SentByEmail+")";
				var sentTo = rslt[i].SentTo != null ? rslt[i].SentTo : "";
				var sentCC= rslt[i].SentCC != null ? rslt[i].SentCC : "";
				var subject = rslt[i].Subject;
				var body = rslt[i].Body != undefined ? rslt[i].Body : "";
				var sentDate = rslt[i].SentDate;
				var sentDateHijri = rslt[i].SentDateHijri;
				var sentTime = rslt[i].SentTime;
				var type = rslt[i].Type;
				var sentType = rslt[i].SentType;
				var attachments = rslt[i].Attachments != null ? rslt[i].Attachments : "";
				sentTo = sentTo.replace(/\;/g, '</br>');
				sentCC = sentCC.replace(/\;/g,"</br>");
				attachments = attachments.replace(/\;/g,"</br>");

				sentMailList.push({ 
					userName: userName, 
					type: type, 
					sentTo: sentTo,
					sentCC: sentCC,
					attachments: attachments,
					body: body
				 });
			}
			viewsentMailTable();
		} 
		else{
			var panel = '<div class="col-lg-12">'
	            +'<div class="panel panel-default">'
		           	+'<div class="panel-heading">'+resources_empty_table+'</div>'
		        +'</div>'
		   +'</div>';
			$("#sentMailTrackingTable").append(panel);
		}
    });
	
}

function viewsentMailTable(){
	quickTrackingTable = $('#sentMailTrackingTable').DataTable( { 
        language: {
            "url": "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt"
        },
        ordering: false,
		filter: false,
        destroy: true,
        pageLength: 10,
        responsive: true,
        "scrollX": true,
//		"scrollY": '70vh',
//		"scrollCollapse": true,
        dom: '<"html5buttons"B>lTfgitp',
        //=============================
         data: sentMailList,
        columns: [
            { data: "userName", title: resources_From, width: "150px"},
            { data: "type", title: nonar_type, width: "150px"},
            { data: "sentTo", title: resources_TO, width: "100px"},
            { data: "sentCC", title: resources_CC, width: "50px"},
            { data: "attachments", title: resources_Attachments, width: "100px"},
            { data: "body", title: resources_Text, width: "100px"}
        ]
    } );
    
}