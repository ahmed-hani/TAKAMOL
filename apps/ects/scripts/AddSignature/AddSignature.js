//   LC.init(document.getElementsByClassName('signature-drawing')[0]);
    
 var mylc=null;
 var type=0;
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

 function openSignatureModal(){
	ClearAddSignatureForm();
/*	 Swal.fire({
	   title: '&#x0627;&#x062e;&#x062a;&#x0631; &#x0637;&#x0631;&#x064a;&#x0642;&#x0629; &#x0627;&#x0644;&#x062a;&#x0648;&#x0642;&#x064a;&#x0639;',
	   text: "\u064A\u0631\u062C\u0649 \u0627\u062E\u062A\u064A\u0627\u0631 \u0627\u0644\u0637\u0631\u064A\u0642\u0629 \u0627\u0644\u062A\u064A \u062A\u0646\u0627\u0633\u0628\u0643",
	   icon: 'question',
	   showCancelButton: true,
	   confirmButtonText: '&#x1F4E5;'+'&#x062a;&#x062d;&#x0645;&#x064a;&#x0644; &#x0627;&#x0644;&#x062a;&#x0648;&#x0642;&#x064a;&#x0639;',
	   cancelButtonText: '&#x270D;&#xFE0F;'+'&#x0627;&#x0644;&#x062a;&#x0648;&#x0642;&#x064a;&#x0639; &#x0627;&#x0644;&#x0645;&#x0628;&#x0627;&#x0634;&#x0631;',
	   reverseButtons: true,
	   customClass: {
	     confirmButton: 'btn btn-primary',
	     cancelButton: 'btn btn-primary'
	   },
	   buttonsStyling: false
	 }).then((result) => {
		debugger;
	   if (result.value) {*/
		openSignatureBrowse();
	     // المستخدم اختار تحميل التوقيع
	/*	 $('#Upload_id').prop("hidden", false);
		 $('.signature-drawing').prop("hidden", true);
		 $('#addSign').modal('toggle');
	     console.log('تم اختيار: تحميل التوقيع');
		 open_lc_images();		 
		 type=1;
	*/
	  /* } else if (result.dismiss === Swal.DismissReason.cancel) {
	     // المستخدم اختار التوقيع المباشر
		 $('.signature-drawing').prop("hidden",false);
		 $('#Upload_id').prop("hidden", true);
		  $('#addSign').modal('toggle');
		  console.log('تم اختيار: التوقيع المباشر');
		  open_lc_images();
		  type=2;
	   }
	 });*/
//	 var snapshott=null;
//		 var toolbarPositionn='top';
//     	 var toolss= [
//                 	  LC.tools.Pencil,
//                 	  LC.tools.Eraser
//                 	];
//     	
//	 var ES_CONTEXT = $("#ES_CONTEXT").val();
// mylc=LC.init(document.getElementsByClassName("signature-drawing")[0], {
//	        imageURLPrefix: ES_CONTEXT+'/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images',
//	        snapshot:snapshott ,//JSON.parse(localStorage.getItem('drawing')),//JSON.parse(annotation.HandWriting),
//	        toolbarPosition: toolbarPositionn,
//	        tools:toolss,
//	        defaultStrokeWidth: 2,
//	        strokeWidths: [1, 2, 3, 5, 30]
//	      });
//	 
//	/*  $('.literally').css("width", "400px");
//   $('.literally').css("height",  "300px"); */
//   $('.literally').css("z-index", 1000);
////   lc.setImageSize(null, 800);
 }
function drawSignature(){
	 $('.signature-drawing').prop("hidden",false);
		 $('#Upload_id').prop("hidden", true);
		  $('#addSign').modal('toggle');
		  console.log('تم اختيار: التوقيع المباشر');
		  open_lc_images();
		  type=2;
}
 function open_lc_images(){
		 var snapshott=null;
			 var toolbarPositionn='top';
	     	 var toolss= [
	                 	  LC.tools.Pencil,
	                 	  LC.tools.Eraser
	                 	];
	     	
		 var ES_CONTEXT = $("#ES_CONTEXT").val();
	 mylc=LC.init(document.getElementsByClassName("signature-drawing")[0], {
		        imageURLPrefix: ES_CONTEXT+'/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images',
		        snapshot:snapshott ,//JSON.parse(localStorage.getItem('drawing')),//JSON.parse(annotation.HandWriting),
		        toolbarPosition: toolbarPositionn,
		        tools:toolss,
		        defaultStrokeWidth: 2,
		        strokeWidths: [1, 2, 3, 5, 30]
		      });
		 
		/*  $('.literally').css("width", "400px");
	   $('.literally').css("height",  "300px"); */
	   $('.literally').css("z-index", 1000);
	//   lc.setImageSize(null, 800);
	}
          	
         function SaveSignature(){
        if( ValidateAddSignatureForm() ){
			debugger;
			var signatureData="";
			if(type==2){
        	 signatureData=	 mylc.getImage().toDataURL();
		    }else{
			 signatureData=	 document.getElementById('ImageUrl').value;

			}
        var  data = {
                signatureName:  $("#name-signature").val(),
                signaturePin:  $("#pin-signature").val(),
                signatureType: $("#typeSign-mf").val(),
                signatureData: signatureData,
				type:type,
				FilePath: document.getElementById('SigFileUploadField').value,
				fileToUpload: document.getElementById('SigFileUploadField').files[0]				
            };
           var postedData = JSON.stringify(data);
           var postedData = JSON.stringify(data);
           $.ajax({
                   type: "POST",
                   url: "EctsPDFC?C=SaveSignatureData",
                   data:{"data" :postedData},
                   processData: true,
                   error: function (xhr) {
                   }
               }).then(function (msg) {
            	   var result = msg.d;
           		if (result != "exception")
           		{
           			ClearAddSignatureForm();
           			$('#addSign').modal('toggle');
           		}
           		else
           		{
           			// alert(resources_SignatureTypeError);
					Swal.fire({
						title: resources_SignatureTypeError,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
					});
           		}
            	   
            	   
               }).fail(function (xhr) {
                   alert(xhr);
               });
        
        }  
          	
         }
 
         function ValidateAddSignatureForm() {
			debugger;
        		if($('#name-signature').val()=='' || $('#pin-signature').val()=='' ||(($('#ImageUrl').val() == '' || $('#ImageUrl').val() == null) && type == 1))
        		 {
        	       // alert(resources_FillMandatoryFields);
        	       Swal.fire({
						title: resources_FillMandatoryFields,
						showCloseButton: true,
					});
        	        return false;
        	    } 
				else if(mylc.getImage()==null && type == 2){					
        	    	// alert(resources_PleaseDrawSignature); 
					Swal.fire({
						title: resources_PleaseDrawSignature,
						showCloseButton: true,
					});
        	    }
				else {
        	       
        	      
        	        return true;
        	    }
        	    

        	    
        	}
         
         function ClearAddSignatureForm(){
        		$("#name-signature").val("");
        		$("#pin-signature").val("");
        		$("#typeSign-mf").val("signature");
				$("#ImageUrl").val("");
				$("#SigFileUploadField").val("");
        	}
         
         
         
         
         /************************Upload Signature*****************************/
         
         function openSignatureBrowse(){
        	    $('#iframe_upload_signatures').attr('src', "ShowPage?Template=apps/ects/pdfjs/viewerc/templates/ManageSignatures.html&fromOutMenus=true&UseFM=yes&language=AR");
        		$('#iframe_upload_signatures').on('load', function() {
        	          $(this).contents().find(".page-heading").hide();
        	    });
        		
        		$('#uploadSignaturesModal').modal();
        	}
         
    