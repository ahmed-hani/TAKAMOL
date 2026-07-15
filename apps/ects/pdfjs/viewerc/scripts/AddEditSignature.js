/*server side */
var viewerLanguage ='en-US';
var viewerOpenMode =0;
var signatureEntry = {"Description":null,"Id":"00000000-0000-0000-0000-000000000000","ImageFilePath":null,"ImageUrl":null,"Name":null,"Pin":null,"Type":0};
var isPinEnabled = "true";
var oldPin= "false";
/*server side */
var editMode = false;

$(document).ready(function () {
    if (isPinEnabled == "false") {
        $("#pinDiv").hide();
        $("#NewPinDiv").hide();
    }

    if (GetQueryVariable("signatureEntryId") != "") {
        editMode = true;
        $.ajax({
            type: "POST",
            dataType: 'json',
            url: 'EctsPdfjsViewerConnector?C=GetSignatureData',
//            contentType: 'application/json; charset=utf-8',
            data: {"signatureEntryId" : GetQueryVariable("signatureEntryId")},
            success: function (response) {
            	signatureEntry = response.d;
                $("#SignatureNameField").val(signatureEntry.Name);
                $("#DescriptionTextArea").val(signatureEntry.Description);
                $("#uploadSignatureDiv").hide();
                $("#dropDownDiv").hide();
                $("#SignatureImage").attr('src', 'data:image/png;base64,' + signatureEntry.SignatureImage);
            },
            error: function (jqXHR, textStatus, errorThrown) {
                alertMessage(resources_Error, textStatus, resources_Okay);
            }
        });
    }
    else {
        $("#NewPinDiv").hide();
    }

    if (editMode && oldPin == "false") {
        $("#pinDiv").hide();
    }
    Translate();
    
    this.addEventListener("keydown", function (e) {
        if (e.keyCode === 13) 
        { 
        	e.preventDefault();
        }
    });
});

function CloseDialog() {
    window.parent.CloseDialog(0);
}

function ValidateSignatureBeforeSave() {
    if ($.trim($('#SignatureNameField').val()) == "" || (!editMode && $.trim($('#ImageUrl').val()) == "")) {
        window.parent.alertMessage(resources_Warning, resources_FillAllFields, resources_Okay);
    }
    else if (!editMode && $.trim($('#ImageUrl').val()).split(".")[$.trim($('#ImageUrl').val()).split(".").length - 1].toLowerCase() != "png") {
        window.parent.alertMessage(resources_Warning, resources_OnlyPNGTypeAllowed, resources_Okay);
    } 
    else
    {
    	let fileSize = 0;
    	if(document.getElementById('SigFileUploadField').files > 0){
    		fileSize = document.getElementById('SigFileUploadField').files[0].size / 1024 ; // in KBs
    	}
	    if (fileSize > 200) {
	    	 window.parent.alertMessage(resources_Warning, resources_maxFileSize200kb, resources_Okay);
	    }
	    else 
	    {
	        if (isPinEnabled == "true") {
	            if (!editMode) {
	                if ($.trim($('#PinTextField').val()) == "") {
	                    window.parent.alertMessage(resources_Warning, resources_FillAllFields, resources_Okay);
	                }
	                else {
	                	SaveSignature_Click();
	           //         document.getElementById("SaveHidden").click();
	                }
	            }
	            else {
	            	SaveSignature_Click();
	     //           document.getElementById("SaveHidden").click();
	            }
	        }
	        else {
	        	SaveSignature_Click();
	     //       document.getElementById("SaveHidden").click();
	        }
	    }
    }
}

function SaveSignature_Click() 
{
	debugger;
    if ($.trim($('#SignatureNameField').val()) != "" && (editMode || $.trim($('#ImageUrl').val()) != "")) {
        signatureEntry.Name = $("#SignatureNameField").val();
        signatureEntry.Description = $("#DescriptionTextArea").val();
        var e = document.getElementById("TypeComboBox");
        signatureEntry.Type = e.options[e.selectedIndex].value;
        if (!editMode) {
            signatureEntry.ImageFilePath = $("#ImageUrl").val();
            signatureEntry.Pin = $("#PinTextField").val();
        }
        else
       	{
        	signatureEntry.SignatureEntryId  = GetQueryVariable("signatureEntryId");
        	signatureEntry.Pin = $("#NewPinTextField").val();
       	}
        var params = {
            signatureEntry: signatureEntry,
            editMode: editMode
        };
        var data = JSON.stringify(params);
	    onSaveSignature(data);
/*                $.ajax({
                    type: "POST",
                    url: "EctsPdfjsViewerConnector?C=EditSignatureEntry",
                    data: {"data" : data},
//                  contentType: "application/json; charset=utf-8",
                    dataType: "json",
                    success: function (retVal) {
                        if (retVal.d != "exception") {
                            if (retVal.d == "invalidname") {
                                window.parent.alertMessage(resources_Warning, resources_InvalidName + resources_ChooseValidSignature, resources_Okay);
                            }
                            else {
                                CloseDialog();
                            }
                        }
                    },
                    error: function (retVal) {
                    }
                }); */
    }
    else {
        window.parent.alertMessage(resources_Warning, resources_FillAllFields, resources_Okay);
    }
}

document.getElementById("SigFileUploadField").addEventListener("change", function () {
    var fullPath = document.getElementById('SigFileUploadField').value;
    $("#ImageUrl").val(fullPath);
 //         $("#ShowImagePreview").click();
		getSignatureImage();
  //      $("#SigFileUploadField").click();
});

function BrowseFiles() {
    document.getElementById("SigFileUploadField").click();
}

function getSignatureImage() {
	console.log("getimage")
	console.log(document.getElementById('SigFileUploadField').files[0])
    var xhr = new XMLHttpRequest(); 
    xhr.open("POST", "EctsPdfjsViewerConnector?C=" + "getsignature");
    var fd = new FormData();
    fd.append("FilePath", document.getElementById('SigFileUploadField').value);
    fd.append("fileToUpload", document.getElementById('SigFileUploadField').files[0]);
    fd.append("EctsPdfjsViewerConnector?C=","getsignature");
    xhr.onreadystatechange = function() {
   	  if (xhr.readyState == 4 && xhr.status == 200) {
   		  var response = JSON.parse(xhr.responseText);
   		  if (response.d == "fileexists") {
              window.parent.alertMessage(resources_Warning, resources_ImageUsedByUser , resources_Okay);
              $("#ImageUrl").val("");
          }
          else 
          {
           //   CloseDialog();
   		  	  $("#SignatureImage").attr('src', 'data:image/png;base64,' + response.d);
          }
   	  }
    }
    xhr.send(fd);
}

function onSaveSignature(data) {
	var fromOutMenus = GetQueryVariable("fromOutMenus");
	
	var fdata = JSON.stringify({
		FilePath: document.getElementById('SigFileUploadField').value,
		fileToUpload: document.getElementById('SigFileUploadField').files[0],
		docURI : parent.GetQueryVariable("id"),
		data : data
    });
	fdata= JSON.parse(fdata);
	CallWebMethod("EctsPdfjsViewerConnector?C=editsignatureentry", fdata, function (msg){
		var result = msg.d;
		if (result != "exception")
		{
			CloseDialog();
			if(fromOutMenus != "true"){
				if(GetQueryVariable("fromHome") === "yes"){
					window.parent.location.reload(); 
				}else{
					window.parent.parent.location.reload(); 
				}
			}
		}
		else  
		{
			window.parent.alertMessage(resources_Warning, resources_SignatureTypeError, resources_Okay);
		}
		
	}, function (responseText){
		window.parent.alertMessage(resources_Error, responseText, resources_Okay);
	});
}     