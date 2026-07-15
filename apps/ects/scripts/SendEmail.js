var Store = [];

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

    //daf
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetEmail&token=' + document.getElementById('TokenHidden').value
    }).then(function (data) {
       // Store = data;
        $('#FromInput').val("cms@takamol.sa");

    }).fail(function () {
    });
    //daf
    
    $('#SubjectInput').val(decodeURI(GetQueryString('Subject')));
    getAttachments();
    /*$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetDocumentFiles&token=' + document.getElementById('TokenHidden').value + '&documentId=' + GetQueryString('DocumentId')
    }).then(function (attachments) {
        $('.jqte_editor').text('');
        Store = attachments;
        for (var i = 0; i < attachments.length; i++) {
        	var att =document.getElementById('viewAttachment').value;
            CreateAttachement(attachments[i].Id + '_' + i, attachments[i].Name);
        }

    }).fail(function () {
    });*/
    setTimeout(function () { $("#ToInput").focus(); }, 300);
    $("#ToInput").select2({
		dir: top.$("#UserLanguage").val() == "AR" ? "rtl" : "ltr",
    	tags: true,
    	multiple: true,
        language: top.$("#UserLanguage").val() == "AR" ? "ar" : "en",
        minimumInputLength: 3,
        ajax: { 
            url: "CTSC?C=getusersemail",
    		dataType: "json",
    		type: "POST",
			delay: 500,
			data: function (params) {
                var query = {
                    search: params.term,
                    page: params.page || 1
                }
                return query;
			},
    		cache: true ,
    		async:   false,
    		params: { contentType: 'application/json; charset=utf-8' },
    		processResults: function (result) {
				var array = [];
				var text = "";
				var email = "";
				if(result.EmailList != undefined && result.EmailList.length > 0){
					for (var i = 0; i < result.EmailList.length ; i++) {
						email = result.EmailList[i].split("~~")[0].trim();
						text = result.EmailList[i].split("~~")[1].trim();
						if(email != ""){
							array.push({id: email, text: email + " ("+text+")"});
						}
					}
				}
				return { results: array };
            },
        }
    });
    $("#CcInput").select2({
		dir: top.$("#UserLanguage").val() == "AR" ? "rtl" : "ltr",
    	tags: true,
    	multiple: true,
        language: top.$("#UserLanguage").val() == "AR" ? "ar" : "en",
        minimumInputLength: 3,
        ajax: { 
            url: "CTSC?C=getusersemail",
    		dataType: "json",
    		type: "POST",
			delay: 500,
			data: function (params) {
                var query = {
                    search: params.term,
                    page: params.page || 1
                }
                return query;
			},
    		cache: true ,
    		async:   false,
    		params: { contentType: 'application/json; charset=utf-8' },
    		processResults: function (result) {
				var array = [];
				var text = "";
				var email = "";
				if(result.EmailList != undefined && result.EmailList.length > 0){
					for (var i = 0; i < result.EmailList.length ; i++) {
						email = result.EmailList[i].split("~~")[0].trim();
						text = result.EmailList[i].split("~~")[1].trim();
						if(email != ""){
							array.push({id: email, text: email + " ("+text+")"});
						}
					}
				}
				return { results: array };
            },
        }
    });
    $(".select2-container").css("width", "100%");
    $(".select2-container").closest("td").css("padding-bottom", "7px");
    $('#form1').show();
});

function CreateAttachement(id, title) {

    var tab = document.createElement("li");
    tab.id = "li_" + id;
    var href = document.createElement("a");
    href.innerHTML = title;
    href.href = "#";
    tab.appendChild(href);

    var img = document.createElement("img");
    img.src = 'apps/ctsc/images/Resources/CloseGrey.png';
    img.style["padding"] = "0.3em";
    $(img).click(function () {
        var nextTab = $(this).next().length > 0 ? $(this).next() : ($(this).prev().length > 0 ? $(this).prev() : null);
//        var selectedIndex = $(this).parent()[0].id.split('_')[2];
        var selectedIndex = $(this).parent().index();
        Store.splice(selectedIndex, 1);
        $("#" + $(this).parent()[0].id).remove();
        $(nextTab).click();
    });
    tab.appendChild(img);
    $(".tab-container").css("display", "block");
    $(tab).click(function () {
        $(tab).siblings().removeClass("active");
        $(tab).addClass("active");
    });
    $(".tab-container ul").append(tab);
    $(tab).siblings().removeClass("active");
    $(tab).addClass("active");
}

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
	//QA_Bug - 2016-12-16_11-39-53 -- [JMS] - Add checking on Subject (mandatory field)
    if ($('#ToInput').val() != '' && $('#FromInput').val() != '' && $('#SubjectInput').val() !='') {
//      var to = $('#ToInput').val().split(';');
        var to = $('#ToInput').select2('data');
        var cc = $('#CcInput').select2('data');
        var toArray = [];
        var ccArray = [];
        if(to.length > 0){
        	$.each(to, function (index, value) {
        		toArray.push(value.id.trim());
        	});
        }
        if(cc.length > 0){
        	$.each(cc, function (index, value) {
        		ccArray.push(value.id.trim());
        	});
        }
        var IsValid = true;
//        var cc = [];
//        if ($('#CcInput').val() != '') {
//            cc = $('#CcInput').val().split(';');
//        }
        IsValid = ValidateEmailsInput(to, cc);
        if (IsValid) {
            
			$('.ContentWithoutToolbar').addClass('sk-loading');
            var data = {};
            data.token = document.getElementById("TokenHidden").value;
            data.documentId = GetQueryString('DocumentId');
            data.from = $('#FromInput').val();
            data.to = toArray;
            data.cc = ccArray;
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
                	parent.$("#sendEmailModal").modal("hide");
                } else {
                	  Swal.fire({
            			   text : resources_CallFailed,
            			   icon : 'warning',
            			   confirmButtonText : resources_Ok,
            		  });
                }
            }).fail(function (result) {

     		   Swal.fire({
     			   text : resources_CallFailed,
     			   icon : 'warning',
     			   confirmButtonText : resources_Ok,
     		  });
     	
            });
        } else {
        	Swal.fire({
  			   text : resources_InvalidEmailFormat,
  			   icon : 'warning',
  			   confirmButtonText : resources_Ok,
  		  });
        }
	    } else {
		   Swal.fire({
			   text : resources_FromToSubjectAreMandatory,
			   icon : 'warning',
			   confirmButtonText : resources_Ok,
		  });
	}
}

function ValidateEmailsInput(to, cc) {
    var IsValid = true;
    $.each(to, function (index, value) {
//      if (!isValidEmailAddress(value.trim()) && value.trim() != "") {
    	if (!isValidEmailAddress(value.id.trim()) && value.id.trim() != "") {
            IsValid = false;
        }
    });


    $.each(cc, function (index, value) {
//    	if (!isValidEmailAddress(value.trim()) && value.trim() != "") {
        if (!isValidEmailAddress(value.id.trim()) && value.id.trim() != "") {
            IsValid = false;
        }
    });

    return IsValid;

}

function isValidEmailAddress(emailAddress) {
    var pattern = /^([a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+(\.[a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+)*|"((([ \t]*\r\n)?[ \t]+)?([\x01-\x08\x0b\x0c\x0e-\x1f\x7f\x21\x23-\x5b\x5d-\x7e\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|\\[\x01-\x09\x0b\x0c\x0d-\x7f\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]))*(([ \t]*\r\n)?[ \t]+)?")@(([a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.)+([a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.?$/i;
    return pattern.test(emailAddress);
};


function getAttachments(){
	var url = 'Correspondence?C=getdocumentattachements';
	var data = {
		token: $("#TokenHidden").val(),
		documentId: parent.globalRow.FOLDER_ID ? parent.globalRow.FOLDER_ID : GetQueryString('DocumentId'),
		transferId: parent.globalRow.TRANSFER_ID ? parent.globalRow.TRANSFER_ID : GetQueryString('TransferId'),
		viewMode: 'Inbox',
		onlyTransferAttachments: ''
	};
	
	return $.ajax({
		url: url,
		type: "POST",
		data: data
	}).then(function (result) {
		Store = [];
		var data = result.GetDocumentAttachementsResult;
		for(var i = 0; i < data.length; i++){
			var attachments = data[i].attachments;
			for(var j = 0; j < attachments.length; j++){
				Store.push(attachments[j]);
	            CreateAttachement(attachments[j].Id + '_' + i, attachments[j].Name);
			}
		}
	});
}