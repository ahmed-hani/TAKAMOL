var sortBy = "newest";
var blockSize = "sm";
var allAttachments = [];
var allItemsIds=[];
function loadAttachments() {
	if($("#LoadAttachmentsHidden").val()=="yes"){
	allAttachments = [];
    allItemsIds=[];
	var menuMode = $("#MenuMode").val();
	var searchPage = $("#SearchPage").val();
	var url = 'Correspondence?C=getdocumentattachements';
	var data = {
		token: $("#Token").val(),
		documentId: $("#DocumentIdHidden").val(),
		transferId: $("#TransferIdHidden").val()!="" ?  $("#TransferIdHidden").val() : globalRow.PARENT_TRANSFER,
		viewMode: 'Inbox',
		onlyTransferAttachments: ''
	};
	
	$('.transaction_data').addClass('sk-loading');
	
	return $.ajax({
		url: url,
		type: "POST",
		data: data
	}).then(function (result) {
		
		$("#LoadAttachmentsHidden").val("no");
	//	$("#AttachmentBody").empty();
		$("#AttachmentBody .panel-collapse > .row").empty();
		
		var folders = result.GetDocumentAttachementsResult;
		
		$('#AttachmentBody > div').not('div:first').remove();
		
//		console.log(folders);
		
		for (var i = 0; i < folders.length; i++) {
			var isFirstFolder = false;
			if(i == 0){
				isFirstFolder = true;
			}
//			console.log(folders[i].attachments.length);
			drawFolder(folders[i].key, folders[i].tag, isFirstFolder, folders[i].attachments.length);
		}
		
		for (var i = 0; i < folders.length; i++) {
			var attachments = folders[i].attachments;
			for(var j=0; j<attachments.length; j++) {
				var fileName = attachments[j].Name;
				if(fileName == undefined)
				{
					fileName="noName.pdf";
				}
				var fileExtension = fileName.split(".")[1];
				var extensionIconClass;
				if(fileExtension == "pdf") {
					extensionIconClass = "fa-file-pdf-o";
				}
				else if(fileExtension == "doc" || fileExtension == "docx") {
					extensionIconClass = "fa-file-word-o";
				}
				else if(fileExtension == "xls" || fileExtension == "xlsx") {
					extensionIconClass = "fa-file-excel-o";
				}
				else if(fileExtension == "ppt" || fileExtension == "pptx") {
					extensionIconClass = "fa-file-powerpoint-o";
				}
				else {
					extensionIconClass = "fa-file-pdf-o";
				}
				var attachDate = attachments[j].creationDate;
				var itemId = attachments[j].ItemId;
				var documentId = attachments[j].documentId;
                var Id=attachments[j].Id;
				var createdBy=attachments[j].CreatedBy;
				var DOCUMENT_CATEGORY_ID=attachments[j].DOCUMENT_CATEGORY_ID;
				var attachmentType=attachments[j].attachmentType;
				var approvalStatus=attachments[j].APPROVAL_STATUS;
				var serial=attachments[j].SERIAL;
				var isApproveRequired="false";
				if(serial!=null && serial!="" && (approvalStatus==null || approvalStatus=="" || (approvalStatus !=null && approvalStatus=="false"))){
					isApproveRequired="true";
				}
			
				var attachmentDiv = getAttachmentDiv(fileName, extensionIconClass, attachDate, itemId, documentId,Id,createdBy,DOCUMENT_CATEGORY_ID,attachmentType, attachments[j].branch, attachments[j].createdByUser, attachments[j].createdByDept,isApproveRequired,attachments[j].ParentAttachmentId);
				allItemsIds.push(itemId);
				allAttachments.push({"parentTag": attachments[j].ParentAttachmentId, "date": attachDate, "div": attachmentDiv});
			}
		}
		drawAttachments();
		$('.transaction_data').removeClass('sk-loading');
		
		$("#block_newest").click(function() {
			sortBy = "newest"
			drawAttachments();
		});
		$("#block_oldest").click(function() {
			sortBy = "oldest"
			drawAttachments();
		});
	});
	
	}
}

function drawFolder(folderName, folderTag, isFirstFolder, numAttachments) {
	var showClass = "";
	var emptyMsg = "";
	var primaryFolder = "";
	
	if(isFirstFolder){
		showClass = " show";
		primaryFolder = "primaryFolder";
	}
	
	if(numAttachments == 0){
		emptyMsg = '<div class="col-md-12"><p class="sysMsg text-muted"><i class="fa fa-exclamation-circle"></i> ' + resources_empty_items + '</p></div>';
	}
		
	var div = '<div class="row">' +
		'<div class="col-md-12">' +
			'<a data-toggle="collapse" aria-expanded="' + isFirstFolder + '" href="#faq' + folderTag + '" class="faq-question"  aria-controls="faq' + folderTag + '"><span>' + folderName + '</span>&nbsp;<small class="label label-warning '+primaryFolder+'">' +
			numAttachments +
				'</small>' +
			'</a>' +
		'</div>' +
		'<div class="col-lg-12">' +
			'<div id="faq' + folderTag + '" class="panel-collapse collapse' + showClass + '">' +
				'<div class="row">' + emptyMsg + '</div>' +
			'</div>' +
		'</div>' +
	 ' </div>'
	 
	$("#AttachmentBody").append(div);
	debugger;
	if(folderTag == "1S" && numAttachments == 0){
		$("#OriginalAttachNum").val("0") ;
	}
		
}

function drawAttachments() {
	$("#AttachmentBody .panel-collapse > .row").empty();
	
	var sortNumber;
	if(sortBy == "newest") {
		sortNumber = 1;
	}
	else {
		sortNumber = -1;
	}
	allAttachments.sort(function(a, b){
		if (a.date < b.date) return 1 * sortNumber;
		if (a.date > b.date) return -1 * sortNumber;
		return 0;
	});
	
	for(var i = 0; i < allAttachments.length; i++){
		$("#faq" + allAttachments[i].parentTag + " > .row").append(allAttachments[i].div);
	}

	if(blockSize == "lg") {
		$('.file-box').removeClass('col-lg-4');
		$('.file-box').addClass('col-lg-12');
	}
	else {
		$('.file-box').removeClass('col-lg-12');
		$('.file-box').addClass('col-lg-4');
	}

	 $('.block_expand').on('click', function(){
         var block = $(this).parents(".file-box");
         if(block.hasClass('col-lg-4')){
             block.removeClass('col-lg-4');
             block.addClass('col-lg-12');
         }else{
             block.removeClass('col-lg-12');
             block.addClass('col-lg-4');
         }
     });
	
}

function getAttachmentDiv(fileName, extensionIconClass, attachDate, itemId, documentId,Id,createdBy,DOCUMENT_CATEGORY_ID,attachmentType, branchName, createdByUser, attachmentCreatedByDept,isApproveRequired,parentTag) {
	
	var usercode = $("#usercode").val();
	var isPrintPermission = $("#cts_is_print_permission").val();
	var html = '';
	html = html + '<div class="col-lg-4 file-box">' + 
					'<div class="file">' + 
					  '<ul class="list-unstyled file_actions">';
							
	if(isPrintPermission == 'true') {
		html = html +   '<li title="test">' + 
						  '<span class="btn btn-secondary" onclick="PrintWithAnnotations(' + itemId + ','+Id+')" title="طباعة"><i class="fa fa-print"></i></span>' +
					    '</li>';
	}
         
          if((parentTag=="3S"|| parentTag=="4S") && isApproveRequired=="true" && DOCUMENT_CATEGORY_ID!="" && MenuMode== "Inbox")
          {
        	  if(parentTag=="4S")
    		  {
        		  
        		  html=html+	'<li title="'+resources_edit+'">' +
					'<span class="btn btn-warning" title="'+resources_edit+'" onclick="EditConsultantReply(' + Id + ')"><i class="fa fa-pencil"></i></span>' +
					'</li>' ;        
    		  }
        	  else
        		{

            	  html=html+	'<li title="'+resources_edit+'">' +
    					'<span class="btn btn-warning" title="'+resources_edit+'" onclick="EditReplyLetter(' + Id + ')"><i class="fa fa-pencil"></i></span>' +
    					'</li>' ;        		  
        		}

					
          }
     
	if( (createdBy==usercode && MenuMode == "Inbox") || (createdBy==usercode && MenuMode == "Created")){
		var display = "none";
		if(globalRow.ACCEPTED == "1") {
			display = "block";
		}
		html=html+	'<li class="write-action" style="display:' + display + '" title="'+new_corr_delete+'">' +
						'<span class="btn btn-danger" title="'+new_corr_delete+'" onclick="deleteAttachment(' + Id + ')"><i class="fa fa-trash-o"></i></span>' +
					'</li>' +
					'<li class="write-action" style="display:' + display + '" title="'+new_corr_update+'">' +
						'<span class="btn btn-primary" title="'+new_corr_update+'" onclick="renameAttachment(' + Id + ')"><i class="fa fa-edit"></i></span>' +
					'</li>';
    }
     
					html=html+	
//					'<li title="test">' +
//					'<span class="btn btn-warning" title="'+new_corr_snd_post+'"><i class="fa fa-envelope-o"></i></span>' +
//					'</li>' +
					'<li title="test">' +
					'<span class="btn btn-success" onclick="openGridViewer(' + itemId + ', ' + Id + ', ' + isApproveRequired + ')" title='+new_corr_display+'><i class="fa fa-eye"></i></span>' +
					'</li>' +
					'<li title="test">' +
						'<span class="btn btn-primary block_expand" title="'+new_corr_max+'"><i class="fa fa-expand"></i></span>' +
					'</li>' +
				'</ul>' +
				'<a href="#">' +
					'<span class="corner"></span>' +
					'<div class="icon">' +
						'<i class="fa ' + extensionIconClass + '"></i>' +
					'</div>' +
					'<div class="file-name" title="'+fileName+'">' +
						fileName +
						'<br>' +
						'<small>' + attachDate + '</small>' +
					'</div>' +
				'</a>' +
				'<div class="table-responsive file_extra">' +
					'<table class="table">' +
						'<tbody>' +
						'<tr>' +
						'<td><strong>'+new_corr_file_name+'</strong></td>' +
						'<td>' + fileName + '</td>' +
						'</tr>' +
						'<tr>' +
							'<td><strong>'+new_corr_upld_date+'</strong></td>' +
							'<td>' + attachDate + '</td>' +
						'</tr>' +
						'<tr>' +
							'<td><strong>'+nonar_type+'</strong></td>' +
							'<td>' + attachmentType + '</td>' +
						'</tr>' +
						'<tr>' +
							'<td><strong>'+resources_TheBranch+'</strong></td>' +
							'<td>' + branchName + '</td>' +
						'</tr>' +
						'<tr>' +
							'<td><strong>'+resources_Department+'</strong></td>' +
							'<td>' + attachmentCreatedByDept + '</td>' +
						'</tr>' +
						'<tr>' +
							'<td><strong>'+resources_CreatedBy+'</strong></td>' +
							'<td>' + createdByUser + '</td>' +
						'</tr>' +
						'</tbody>' +
					'</table>' +
				'</div>' +
			'</div>' +
		'</div>';
					
					return html;
}

function fillAttachmentStructures(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	
	$('.transaction_data').addClass('sk-loading');
	$.ajax({
	    type: "POST",
	    url: "Correspondence?C=getattachmentstructures",
	    async: false,
	    dataType: 'json',
	    success: function (result) {
	    	var structures = [];
			for (var i = 0; i < result.length; i++) {
				var structure = result[i].TextAr;
				
				structures.push({ id: result[i].Value, text: structure });
			}
			
			var controlObj = {
				"Type": "list",
				"DBName": "CTS",
				"TableName": "CTS_ATTACHMENT_STRUCT",
				"IdField": "DKEY",
				"TextField": "FOLDER_NAME",
				"values": structures
			}

			var values = controlObj.values != null ? controlObj.values : [];
			var add = new LinkControl(window,document);
			add.setCtrlType(controlObj.Type);
			add.setLinkType(controlObj.Type);
			if(values) {
				add.setValues(jsonArrayToHashmap(values));
			}
			add.setName(fieldId);
			add.setParent($("#" + parentId));
			add.setIsMand("true");
			add.setDBName(controlObj.DBName);
			add.setTableName(controlObj.TableName);
			add.setSrcFields(controlObj.IdField);
			add.setReturnField(controlObj.TextField);
			add.initiate();
			
			$('.transaction_data').removeClass('sk-loading');
	    }
	});
}

function fillAttachmentTypes() {
	
	if($('#attachment_type').length != 0)
		return;
	
	$('.transaction_data').addClass('sk-loading');
	$.ajax({
	    type: "POST",
	    url: "Correspondence?C=getattachmenttypes",
	    async: false,
	    dataType: 'json',
	    success: function (result) {
	    	var types = [];
			for (var i = 0; i < result.length; i++) {
				types.push({ id: result[i].Value, text: result[i].Text });
			}
			
			var controlObj = {
				"Type": "list",
				"values": types
			}

			var values = controlObj.values != null ? controlObj.values : [];
			var add = new LinkControl(window,document);
			add.setCtrlType(controlObj.Type);
			add.setLinkType(controlObj.Type);
			if(values) {
				add.setValues(jsonArrayToHashmap(values));
			}
			add.setName("attachment_type");
			add.setParent($("#attachmentTypesDiv"));
			add.setIsMand("true");
			add.initiate();
			
			$('.transaction_data').removeClass('sk-loading');
	    }
	});
	
}

function jsonArrayToHashmap(json) {
	var hash = new Object();
	hash[0] = "...";
	json.forEach(function(element) {
		var key = element.id;
		var value = element.text;
		
		hash[key] = value;
	});
	return hash;
}

function loadLatestAttachment() {
	var documentId = $('#DocumentIdHidden').val();
	var token = $("#usercode").val();
	var privacyId = $("#PrivacyIdHidden").val();
	
	var menuMode = $("#MenuMode").val();
	var searchPage = $("#SearchPage").val();
//	var transferId = (menuMode == 'Sent' && searchPage != 'true') ? globalRow.PARENT_TRANSFER : $("#TransferIdHidden").val();
	var transferId = $("#TransferIdHidden").val()!="" ?  $("#TransferIdHidden").val() : globalRow.PARENT_TRANSFER;
	$.ajax({
		url: 'WorkspaceServlet?C=getattachmentdetailsbydocumentid&token='+token+'&documentId=' + documentId+'&transferId='+transferId + "&privacyId=" + privacyId,
		type: "POST",
		async: false
	}).then(function (result) {
		
		var itemId = result.itemId;
		var attachmentId = result.attachmentId;
		var accepted = result.accepted;
		var isApproveRequired = result.isApproveRequired;
		if(itemId != '' && attachmentId != '')
		{
			openGridViewer(itemId, attachmentId,isApproveRequired);
			$('.emptyOverlay').css('display', 'none');
		}
		else
		{
			document.getElementById("iframe_container_inside").src = '';
			$('.emptyOverlay').css('display', 'flex');
		}
	});
}

function openGridViewer(itemId, attachmentId,isApproveRequired) {
	var mode = MenuMode;//GetQueryString('mode');
	//var language = $('#LanguageHidden').val().toLowerCase();
	var language = $('#language').val();
	//var viewMode = document.getElementById('ViewModeHidden').value;
	var accepted = $('#AcceptedHidden').val();
	var viewMode = "false";
	var transferType = $("#TransferTypeViewHidden").val();
	
	if(MenuMode==="Sent" || MenuMode==="Closed" || accepted=="0" || accepted == "" || transferType == "CC"){
		viewMode = "true";
	}
	var documentId = $('#DocumentIdHidden').val();
	var token = $("#usercode").val();
	var url = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId=" + itemId +
//	var url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId=" + itemId +
	"&AttachmentId=" + attachmentId + "&UserToken=" + token + "&Language=" + language + "&documentMode='" + mode +
	"'&folderId=" + documentId + "&documentId="+documentId+"&transferId=" + $('#TransferIdHidden').val() +
	"&comingFrom='MainViewer'&viewMode=" + viewMode 
	+ "&documentCategory=" + $('#DocumentCatgeoryHidden').val()+ "&isApproveRequired=" + isApproveRequired;
	
	document.getElementById("iframe_container_inside").src = url;
}

/*function PrintWithAnnotations(itemId,AttachmentId) {
	var buttons = $('<div>')
		.append($('<button type="button" class="swal2-styled btn btn-primary" style="display: inline-block;" onclick="printAttachment(' + itemId +','+AttachmentId+ ', 1, 1)">' + resources_print_with_barcode + '</button>'))
		.append($('<button type="button" class="swal2-styled btn btn-success" style="display: inline-block;" onclick="printAttachment(' + itemId +','+AttachmentId + ', 0, 1)">' + resources_print_without_barcode + '</button>'));
	
	if($("#cts_without_print_watermark").val() == "true" || $("#cts_without_print_watermark").val() == "1")
		$(buttons).append($('<button type="button" class="swal2-styled btn btn-danger" style="display: inline-block;" onclick="printAttachment(' + itemId+ ','+AttachmentId + ', 0, 0)">' + resources_print_without_watermark + '</button>'));
	
	Swal.fire({
		title: resources_print_attachment,
		text: resources_print_attachment_options,
		icon: 'info',
		showConfirmButton: false,
		showCloseButton: true,
		html: buttons,
		allowOutsideClick: function() { !Swal.isLoading() }
	})
}*/
function PrintWithAnnotations(itemId,AttachmentId) {
	var buttons = $('<div>')
		//.append($('<button type="button" class="swal2-styled btn btn-primary" style="display: inline-block;" onclick="printAttachment(' + itemId +','+AttachmentId+ ', 1, 1)">' + resources_print_with_barcode + '</button>'))
		.append($('<button type="button" class="swal2-styled btn btn-success" style="display: inline-block;" onclick="printAttachment(' + itemId +','+AttachmentId + ', 0, 1)">' + resources_print_without_barcode + '</button>'));

	if($("#cts_without_print_watermark").val() == "true" || $("#cts_without_print_watermark").val() =="1" ){
		$(buttons).append($('<button type="button" class="swal2-styled btn btn-danger" style="display: inline-block;" onclick="printAttachment(' + itemId+ ','+AttachmentId + ', 0, 0)">' + resources_print_without_watermark + '</button>'));
	    $(buttons).append($('<button type="button" class="swal2-styled btn btn-danger" style="display: inline-block;" onclick="downloadOriginal(' + itemId+ ','+AttachmentId+')">' + resources_download_original + '</button>'));
	}
	

	Swal.fire({
		title: resources_print_attachment,
		text: resources_print_attachment_options,
		icon: 'info',
		showConfirmButton: false,
		showCloseButton: true,
		html: buttons,
		allowOutsideClick: function() { !Swal.isLoading() }
	})
}

function downloadOriginal(itemId,AttachmentId) {
	var DocumentIdHidden=$("#DocumentIdHidden").val();
	var TransferIdHidden=$("#TransferIdHidden").val();
	 var urll= "EctsPDFC?C=DownloadOriginalAttachment&csDocId="
		   +itemId+"&documentId="+DocumentIdHidden+"&transferId="+TransferIdHidden+"&ctsAttachmentId="+AttachmentId
		   ; 
		$.ajax({
  	        url: urll,
  	        cache: false,
  	
            	          success: function(data){
            	        	  
            	        	  if(data==""){
                      	    	  Alert(resources_noPermissionOnAttachment);
                      	    	  return;
                      	      }  	
            	        	  
            	        	data=JSON.parse(data.dataa);
            	        	
    
      var filewithPath=$("#ES_CONTEXT").val()+"/temp/"+data.pdfUrl;

  window.open(filewithPath);
 
          },
  error: function(XMLHttpRequest, textStatus, errorThrown) {
	
  }

	  });
}

function printAttachment(itemId,AttachmentId, withBarcode, withWatermark) {
	var DocumentIdHidden=$("#DocumentIdHidden").val();
	var TransferIdHidden=$("#TransferIdHidden").val();
	 $(".swal2-close").click();
	 $('.transaction_data').addClass('sk-loading');
	
	 var urll= "EctsPDFC?C=PrintAttachmentFuntion&csDocId="
		   +itemId+"&documentId="+DocumentIdHidden+"&transferId="+TransferIdHidden+"&ctsAttachmentId="+AttachmentId
		   +"&withWatermark="+withWatermark+"&withBarcode="+withBarcode; 
		$.ajax({
  	        url: urll,
  	        cache: false,
  	
            	          success: function(data){
            	        	  
            	        	  if(data==""){
                      	    	  Alert(resources_noPermissionOnAttachment);
                      	    	  return;
                      	      }  	
            	        	  
            	        	data=JSON.parse(data.dataa);
            	        	
    
      var filewithPath=$("#ES_CONTEXT").val()+"/temp/"+data.pdfUrl;
      $('.transaction_data').removeClass('sk-loading');
  	
  window.open(filewithPath);
 
          },
  error: function(XMLHttpRequest, textStatus, errorThrown) {
	
  }

	  });
}

function refreshAttachments() {
	$("#LoadAttachmentsHidden").val("yes");
	return loadAttachments(); // return keyword is used to finish the "when" clause in UploadForm.js(UploadSuccess)
}

function deleteAttachment(attachmentId){
	
	
 	Swal.fire({
		  title: resources_DeleteFile,
		  text: resources_DeleteFileConfirmation,
		  icon: 'warning',
		  showCancelButton: true,
		  confirmButtonColor: '#3085d6',
		  cancelButtonColor: '#d33',
		  confirmButtonText:new_corr_ok,
		  cancelButtonText:new_corr_cancel
		}).then(function(result) {
			if(result.value){
				
			$('.transaction_data').addClass('sk-loading');
		    $.ajax({
		        url: 'WorkspaceServlet?C=deleteattachement&attachmentId=' + attachmentId,
		            type        : 'POST'
		    }).then(function (result) {
		    	
		        	$('.transaction_data').removeClass('sk-loading');

		        	 refreshAttachments();
		        	 loadLatestAttachment();
		    }).fail(function () {
		        HideMask();
		    });
			
		}
	
		});
}

function printAllWithAnnotations() {
	
	var buttons = $('<div>')
			.append($('<button type="button" class="swal2-styled btn btn-primary printallbtn" style="display: inline-block;" onclick="printAllAttachments( 1, 1)">' + resources_print_with_barcode + '</button>'))
			.append($('<button type="button" class="swal2-styled btn btn-success printallbtn" style="display: inline-block;" onclick="printAllAttachments( 0, 1)">' + resources_print_without_barcode + '</button>'));
		
		if($("#cts_without_print_watermark").val() == "true" || $("#cts_without_print_watermark").val() == "1")
			$(buttons).append($('<button type="button" class="swal2-styled btn btn-danger printallbtn" style="display: inline-block;" onclick="printAllAttachments( 0, 0)">' + resources_print_without_watermark + '</button>'));
		
		Swal.fire({
			title: resources_print_all_attachment,
			text: resources_print_attachment_options,
			icon: 'info',
			showConfirmButton: false,
			showCloseButton: true,
			html: buttons,
			allowOutsideClick: function() { !Swal.isLoading() }
		});
}
function printAllAttachments(withBarcode, withWatermark) {
	var DocumentIdHidden=$("#DocumentIdHidden").val();
	var TransferIdHidden=$("#TransferIdHidden").val();
	 $(".swal2-close").click();
		$(".printallbtn").prop('disabled', true);
			$('.transaction_data').addClass('sk-loading');
	
	 $.ajax({
	        url: 'EctsPDFC?C=printallattachmentsfuntion&attachmentItems='+encodeURI(JSON.stringify(allItemsIds))+"&documentId="+DocumentIdHidden+"&withWatermark="+withWatermark+"&withBarcode="+withBarcode+"&transferId="+TransferIdHidden ,
	            type        : 'POST'
	    }).then(function (result) {
	    	
	    	result=JSON.parse(result.dataa);
        	
	        
	        var filewithPath=$("#ES_CONTEXT").val()+"/temp/"+result.pdfUrl;

	    window.open(filewithPath);
	        	 refreshAttachments();
	        	 $(".printallbtn").prop('disabled', false);
	        		$('.transaction_data').removeClass('sk-loading');
	        	 $(".swal2-close").click();
	    }).fail(function () {
	    });
	    
}

function renameAttachment(attachmentId) {
	Swal.fire({
		title: resources_edit_attachment_name,
		text: resources_Undone,
		html: '<input type="text" class="form-control" id="edit-name">',
		inputAttributes: {
			autocapitalize: 'off'
		},
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: new_corr_update,
		cancelButtonText: resources_Cancel,
		showLoaderOnConfirm: true,
		preConfirm: function() {return true},
		allowOutsideClick: function() { !Swal.isLoading() }
	}).then(function(result) {
		if (result.value) {
			$('.transaction_data').addClass('sk-loading');
			
			var newName = $('#edit-name').val();

			$.ajax({
				type: 'POST',
				url: "WorkspaceServlet?C=renameattachment&attachmentId=" + attachmentId + "&newName=" + newName,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8'
			}).then(function (result) {
		    	$('.transaction_data').removeClass('sk-loading');
				refreshAttachments();
				loadLatestAttachment();
		    }).fail(function () {
		        HideMask();
		    });
		}
	});
}


function CreateTreeforMergeAttachments() {
$("#treeAamaliAttachments").empty();
$("#treeRaselAttachments").empty();
var menuMode = $("#MenuMode").val();
var searchPage = $("#SearchPage").val();
	var data = {
		token: $("#Token").val(),
		documentId: $("#DocumentIdHidden").val(),
		transferId: $("#TransferIdHidden").val()!="" ?  $("#TransferIdHidden").val() : globalRow.PARENT_TRANSFER,
		viewMode: 'Inbox',
		onlyTransferAttachments: ''
	};


     $('#treeAamaliAttachments').treeview({
    	nodeIcon: "fa fa-file text-info",
    	expandIcon: 'fa fa-angle-left',
		collapseIcon: 'fa fa-angle-down',
		checkedIcon: 'fa fa-check-circle',
		uncheckedIcon: 'fa fa-circle-o',
		showBorder: false,
		showCheckbox: true,
        dataUrl: {
			type: "POST",
			data: data,
			url: "EctsPDFC?C=getattachmentsuploadedbycts", 
			success: function (data) {
				
				var map = new Map();
				for (var i = 0; i < data.length; i++) {
					var node = data[i];
					node.selectable = false;
					debugger;
					map.set(node.id, node);
				}
				//================================
								
				return map;
			}
		},
    }); 	
		
     
     
     $('#treeRaselAttachments').treeview({
     	nodeIcon: "fa fa-file text-info",
     	expandIcon: 'fa fa-angle-left',
 		collapseIcon: 'fa fa-angle-down',
 		checkedIcon: 'fa fa-check-circle',
 		uncheckedIcon: 'fa fa-circle-o',
 		showBorder: false,
 		showCheckbox: true,
         dataUrl: {
 			type: "POST",
 			data: data,
 			url: "EctsPDFC?C=getattachmentsuploadedbyrasel", 
 			success: function (data) {
 				
 				var map = new Map();
 				for (var i = 0; i < data.length; i++) {
 					var node = data[i];
 					node.selectable = false;
 					debugger;
 					map.set(node.id, node);
 				}
 				//================================
 								
 				return map;
 			}
 		},
     }); 	
     
     
	}



function saveMergeAttachments(){
	var checkedAamali_nodes = $('#treeAamaliAttachments').treeview('getChecked');
	var checkedRasel_nodes = $('#treeRaselAttachments').treeview('getChecked');
	var menuMode = $("#MenuMode").val();
	var searchPage = $("#SearchPage").val();
		
			
		var	documentId= $("#DocumentIdHidden").val();
		var	transferId=$("#TransferIdHidden").val()!="" ?  $("#TransferIdHidden").val() : globalRow.PARENT_TRANSFER;
			
	if (checkedAamali_nodes.length > 0 || checkedRasel_nodes.length > 0){
		
		$('#structureModal .modal-body').addClass('sk-loading');
		$("#saveMergeAttachmentsBtn").prop('disabled', true);
		var AamaliSelected = [];
		var RaselSelected = [];
		
		for(var i in checkedAamali_nodes)
		{
			var Aamalinode = checkedAamali_nodes[i];
			var Ammalimerge = {};
			Ammalimerge['csDocId'] = Aamalinode.csDocId;
			Ammalimerge['id'] = Aamalinode.id;
			AamaliSelected.push(Ammalimerge);
		}
	
		
		for(var i in checkedRasel_nodes)
		{
			var Raselnode = checkedRasel_nodes[i];
			var Raselmerge = {};
			Raselmerge['csDocId'] = Raselnode.csDocId;
			Raselmerge['id'] = Raselnode.id;
			RaselSelected.push(Raselmerge);
		}
		
		$.ajax({
			type: "POST",
			url: "EctsPDFC?C=mergeattachments",
			data: {
				"AamaliSelected" : JSON.stringify(AamaliSelected)
			   ,"RaselSelected" : JSON.stringify(RaselSelected)
			   ,"documentId"    : documentId
			   ,"transferId"    : transferId
				   },
			processData: true,
			success: function (data) {
				debugger;
				refreshAttachments();
				loadLatestAttachment();
				$('.modal-body').removeClass('sk-loading');
				$("#saveMergeAttachmentsBtn").prop('disabled', false);
				$(".close").click();
			}
				   ,
				   error: function(XMLHttpRequest, textStatus, errorThrown) {
					   alert("error");
					   refreshAttachments();
						loadLatestAttachment();
						$('.modal-body').removeClass('sk-loading');
						$("#saveMergeAttachmentsBtn").prop('disabled', false);
				   }
		});
		
	}else{
		Swal.fire({
			title: "تحذير",
			text: resources_Select_One_Item_Atleast,
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
	}
}
