var Store = [];
var transferId=GetQueryString('TransferId');
var folderId=GetQueryString('DocumentId');
var transferFromId=GetQueryString('transferFromId');
var transferToId=GetQueryString('transferToId');
var transferFromDeptId=GetQueryString('transferFromDeptId');
var transferToDeptId=GetQueryString('transferToDeptId');
var referenceNumber=GetQueryString('referenceNumber');
var nodeId=GetQueryString('nodeId');
$(document).ready(function () {
	
    $('.jqte-test').jqte({
        'titletext': varsTitle
    });

    var jqteStatus = true;
    $(".status").click(function () {
        jqteStatus = jqteStatus ? false : true;
        $('.jqte-test').jqte({
            "status": jqteStatus,
            'titletext': varsTitle
        });
    });

   
    
    $.ajax({
		type: 'POST',
		url: "WorkspaceServlet?C=getemailsforfollowup&documentId="+folderId+"&transferId="+transferId
		+ "&transferFromId=" +transferFromId
		+ "&transferToId=" +transferToId
		+ "&transferFromDeptId=" + transferFromDeptId
		+ "&transferToDeptId=" + transferToDeptId
		+ "&referenceNumber=" + referenceNumber
		+"&nodeId="+nodeId,
		dataType: 'json',
		encode: true,
		async: false,
		contentType: 'application/json; charset=utf-8',
		success:function(data) {
			debugger;
			var fromEmail=data.fromEmail;
			  $('#FromInput').val(fromEmail);
				var toEmailss="";
			for(var ee=0;ee<data.toEmails.length;ee++){
				if(ee==0)
				toEmailss=data.toEmails[ee].toEmail;
				else
					toEmailss=toEmailss+";"+data.toEmails[ee].toEmail;
			}
			 $('#ToInput').val(toEmailss);
			 
			 
			 if(fromEmail=="")
			 {
					Swal.fire({
			  			   text : resources_UpdateEmail,
			  			   icon : 'warning',
			  			   confirmButtonText : "حسناً",
			  		  });
			 }
		}
	});
    
 
    
    $('#SubjectInput').val(decodeURI(GetQueryString('Subject')));
  
    setTimeout(function () { $("#ToInput").focus(); }, 300);
    $('#form1').show();
});



function getHtmlEditorContent() {
    var htmlEditor = "";
    try {
        var nicE = new nicEditors.findEditor('htmlEditor');
        if (nicE) {
            htmlEditor = nicE.getContent();
        }
    } catch (ex) {
    }
    return htmlEditor;
}

function Send() {
	debugger;
	//QA_Bug - 2016-12-16_11-39-53 -- [JMS] - Add checking on Subject (mandatory field)
    if ($('#ToInput').val() != '' && $('#FromInput').val() != '' && $('#SubjectInput').val() !='') {
        var to = $('#ToInput').val().split(';');
        var IsValid = true;
        var cc = [];
        if ($('#CcInput').val() != '') {
            cc = $('#CcInput').val().split(';');
        }
        IsValid = ValidateEmailsInput(to, cc);
        if (IsValid) {
			$('.ContentWithoutToolbar').addClass('sk-loading');
            var data = {};
            data.token = document.getElementById("TokenHidden").value;
            data.documentId = GetQueryString('DocumentId');
            data.from = $('#FromInput').val();
            data.to = to;
            data.cc = cc;
            data.subject = $('#SubjectInput').val();
            data.body = $('.jqte_editor').html();
            data.attachments = Store;
            data.transferId  = GetQueryString('TransferId');
            var postedData = JSON.stringify(data);
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'SendMail',
                type: "POST",
                data: {"data": postedData},
//                contentType: "application/json; charset=utf-8",
                dataType: "json",
                processData: true
            }).then(function (result) {
				$('.ContentWithoutToolbar').removeClass('sk-loading');
                if (result.SendMailResult == true) {
                	Swal.fire({
         			   text :  resources_MAIL_SENT_SUCCESSFULLY,
         			   confirmButtonText : resources_Ok,
         		  });
                } else {
                	  Swal.fire({
            			   text : resources_CallFailed,
            			   icon : 'warning',
            			   confirmButtonText : resources_Ok,
            		  });
                }
            }).fail(function (result) {
            	$('.ContentWithoutToolbar').removeClass('sk-loading');
     		   Swal.fire({
     			   text : resources_CallFailed,
     			   icon : 'warning',
     			   confirmButtonText : "حسناً",
     		  });
     	
            });
        } else {
        	Swal.fire({
  			   text : resources_InvalidEmailFormat,
  			   icon : 'warning',
  			   confirmButtonText : "حسناً",
  		  });
        }
	    } else {
		   Swal.fire({
			   text : resources_FromToSubjectAreMandatory,
			   icon : 'warning',
			   confirmButtonText : "حسناً",
		  });
	}
}

function ValidateEmailsInput(to, cc) {
    var IsValid = true;
    $.each(to, function (index, value) {
        if (!isValidEmailAddress(value.trim()) && value.trim() != "") {
            IsValid = false;
        }
    });


    $.each(cc, function (index, value) {
        if (!isValidEmailAddress(value.trim()) && value.trim() != "") {
            IsValid = false;
        }
    });

    return IsValid;

}

function isValidEmailAddress(emailAddress) {
    var pattern = /^([a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+(\.[a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+)*|"((([ \t]*\r\n)?[ \t]+)?([\x01-\x08\x0b\x0c\x0e-\x1f\x7f\x21\x23-\x5b\x5d-\x7e\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|\\[\x01-\x09\x0b\x0c\x0d-\x7f\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]))*(([ \t]*\r\n)?[ \t]+)?")@(([a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.)+([a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.?$/i;
    return pattern.test(emailAddress);
};