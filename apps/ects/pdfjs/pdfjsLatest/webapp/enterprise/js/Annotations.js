function DrawAnnotations(annotationsArray, textLayer) {//draws all annotations from annotation objects array
   
   $(annotationsArray).each(function (annotationCount) {
                             var annotation = this;
                            
                             DrawAnnotationObject(annotation, textLayer);
                           
                            });
	
    
}
function deletetempFile(){
	alert($('#hd_PdfFilePath').val());
    $.ajax({
		  //http://fbadaa74.ngrok.io
		  url: $("#ES_CONTEXT").val()+"/AnnotationsServlet?C=DeleteTempFile&pdfFilePath="+$('#hd_PdfFileTempPath').val(),
    	 type: "GET",
      
         success: function(data){
       	
       	
       	
        },
   	  error: function(XMLHttpRequest, textStatus, errorThrown) {
   		
   	     
   	      console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
   	   

   	  }
	  });
	
	
}


function makecontextMenuonMainPages(){
	
	
	
  	$('#viewer').contextMenu({
        selector: 'div', 
        callback: function(key, options) {
  
        	var pageClasses=$(this).attr('class');
        	var mainDiv=$(this).closest('.page');
          //  var m = "clicked: " + key + " on page Id " +pageId;
           // window.console && console.log(m) || alert(m); 
           
            if(key==="PermissionforPage"){
            	var mainDivId=mainDiv.attr('id');
            	if(mainDivId!=undefined && mainDivId.indexOf("pageContainer") !== -1){
            		
            		var pageNumberArray =mainDivId.split("pageContainer");
            		var pageNumber=pageNumberArray[1];
            		//alert(mainDivId+"    PageNumber is: "+pageNumber);
            		
            		
            		pagePermissionModal.style.display = "block";
            		
            		
            		
            		
            		
            	}else{
            		
            		alert("Sorry,Click some where else ");
            		
            		
            		
            	}
            	 
            
         	         
            	
            }else{
            	
            	
            	alert("In progress: ");
            	
            	
            }
            
            
            
            
            
            
            
            
            
            
            
        },
        items: {
           /* "appendabove": {name: resources_InsertBlankPageAbove, icon: "add",
            	
            	  visible: function(key, opt){        
            		  var pageId=$(this).attr('pageno');
            		
                      if(pageId === '1'){
                    	  
                          return true;
                      }  else{
                    	  return true;
                      }          
                  }
            
            
            },*/
            
           
            "PermissionforPage": {name: resources_PermissionForPage, icon: "fa-lock"}
          /*
           , "delete": {name: resources_Delete, icon: "delete"},
            "appendfileabove": {name: resources_InsertFileAbove, icon: "add"},
            "appendfilebelow": {name: resources_InsertFileBelow, icon: "add"},
            "rotate90": {name: resources_RotatePageRight, icon: "fa-rotate-right"},
            "rotate180": {name: resources_RotatePageDownwards, icon: "fa-arrow-down"},
            "rotate270": {name: resources_RotatePageLeft, icon: "fa-rotate-left"},
            "rotatenone": {name: resources_OriginalOrientation, icon: "fa-file"},
            "changeposition": {name: resources_ChangePosition, icon: "fa-exchange"}*/
           
            
        }
    });
	
	
	
   
}


function pagePermissionAll(){
	
	
	

$("#hd_HideAnnotPermissionSelected").val("all");




var hd_HideAnnotIdforUserPermission=$("#hd_HideAnnotIdforUserPermission").val();
var hd_HideAnnotPageforUserPermission=$("#hd_HideAnnotPageforUserPermission").val();

var hd_HideAnnotPermissionSelected="all";

	var usersListt="all";
	var deptListt="all";
	
	var pageArray = AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"];

	for (var index = 0; index < pageArray.length ; index ++)
	{

	if(pageArray[index].Id==hd_HideAnnotIdforUserPermission){


	      AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"][index].PermittedUsers=usersListt;
		  AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"][index].PermittedDepts=deptListt;
		  AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"][index].PermissionOption=hd_HideAnnotPermissionSelected;
		  
	  break;
	}



	}

	SaveDocumentAnnotations();
	






}
function pagePermissionEveryoneExcept(){
	
	
	
	    $("#PermissionMainDiv").hide();
	    $("#SelectOptionsDiv").show();
	    $("#hd_HideAnnotPermissionSelected").val("pagePermissionEveryoneExcept");
	
     }

function pagePermissionNooneExcept(){
	
	
	
    $("#PermissionMainDiv").hide();
    $("#SelectOptionsDiv").show();
    $("#hd_HideAnnotPermissionSelected").val("pagePermissionNooneExcept");

   }

function backPermissionMainDiv(){
	
	$("#PermissionMainDiv").show();
	$("#SelectOptionsDiv").hide();
	
	  $("#PermissionsForUserSelect").val('').trigger('change');
      $("#PermissionsForDeptSelect").val('').trigger('change');
      
    
}


function cancelpagePermissionModal(){
	
	pagePermissionModal.style.display = "none";
	
	$("#PermissionMainDiv").show();
	$("#SelectOptionsDiv").hide();
	
	  $("#PermissionsForUserSelect").val('').trigger('change');
      $("#PermissionsForDeptSelect").val('').trigger('change');
      $("#tickSignn").remove();
     
}

function savepagePermissionModal(){
debugger;
	var inputValueforUsers=$('#PermissionsForUserSelect').val();
	var inputValueforDepts=$('#PermissionsForDeptSelect').val();
	var hd_HideAnnotIdforUserPermission=$("#hd_HideAnnotIdforUserPermission").val();
	var hd_HideAnnotPageforUserPermission=$("#hd_HideAnnotPageforUserPermission").val();
	
	var hd_HideAnnotPermissionSelected=$("#hd_HideAnnotPermissionSelected").val();
	
		var usersListt="";
		var deptListt="";
	
		if(inputValueforUsers!=null && inputValueforUsers!=""){
			usersListt=inputValueforUsers.toString()
		}
		
		if(inputValueforDepts!=null && inputValueforDepts!=""){
			deptListt=inputValueforDepts.toString()
		}
		var pageArray = AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"];

		for (var index = 0; index < pageArray.length ; index ++)
		{

		if(pageArray[index].Id==hd_HideAnnotIdforUserPermission){


		      AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"][index].PermittedUsers=usersListt;
			  AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"][index].PermittedDepts=deptListt;
			  AnnotationsArray["'"+hd_HideAnnotPageforUserPermission+"'"][index].PermissionOption=hd_HideAnnotPermissionSelected;
			  
		  break;
		}



		}

		SaveDocumentAnnotations();
		
	
}


function FillInternal() 
{
	var UserCodeee=$("#UserToken").val();
	debugger;
	var url = "";
   var url2="";
   //     url += 'CTSC?C=addressbookallinternalstructuresandcontacts';
    url = 'OrganizationServlet?C=getusersbyroleid';
		url2 += 'CTSC?C=addressbookallinternalstructuresonly';
    
   // url += '&token=' + document.getElementById("TokenHidden").value;
    
    var rtlVal = "ltr";
    if($("#hd_Language").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#PermissionsForUserSelect').select2({
        data: []
    });
    
    $('#PermissionsForDeptSelect').select2({
    	data: []
    });
    
 
    
    $('#PermissionsForDeptSelect').select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStru ,
        dir: rtlVal,
        language: 'ar',
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: url2,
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


            	transfersToIntContacts = [];
            //	transfersToIntContacts.push({ id: '0', text: " ", selected: true });
        		var delegationGctId ="";
                for (var i = 0; i < result.length ; i++) {
					debugger;
                    if(result[i].Disabled!="true"){
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && UserCodeee !== result[i].GctId.toString()
                    			&& result[i].Code != delegationGctId) {
        	                var name = result[i].FullName;
        	                if ($('#hd_Language').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	               
        	             //   transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
        	                transfersToIntContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
                      
                    	}
                   }
                }


                return { results: transfersToIntContacts };
            },
            cache: true
        }
    });
    $('#PermissionsForUserSelect').select2({
    	minimumInputLength: 1,
    	placeholder: TransferSearchCont ,
    	dir: rtlVal,
        language: 'ar',
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
    		url: url,
    		params: { contentType: 'application/json; charset=utf-8' },
    		dataType: 'json',
    		type:'POST',
    		delay: 250,
    		data: function (params) {
					var permDept = $("#PermissionsForDeptSelect").val();
				 				if(permDept == null)
				 					permDept = -9;
				// 					permDept = $("#ctsDepartmentID").val();
    			var query = {
    					search: params.term,
						roleId: permDept,
    					page: params.page || 1
    			} // Query parameters will be ?search=[term]&page=[page]
    			return query;
    		},
    		processResults: function (result) { // parse the results into the format expected by Select2.
    			// since we are using custom formatting functions we do not need to alter the remote JSON data
    			transfersToIntContacts = [];
    			transfersToIntContacts.push({ id: '0', text: " ", selected: true });
    			var delegationGctId = GetQueryString('delegationGctId');
    			/*for (var i = 0; i < result.length ; i++) {
    				if(result[i].Disabled!="true"){
    					//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
    					if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
    							&& result[i].Code != delegationGctId) {
    						var name = result[i].FullName;
    						if ($('#hd_Language').val().toLocaleLowerCase() === 'ar') {
    							name = result[i].FullNameAr;
    						}
    					//	transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
    						 transfersToIntContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
    	                      
    					}
    				}
    			}
    			return { results: transfersToIntContacts };
    		},*/
			//gazar
			for (var i = 0; i < result.length ; i++) {
								var name = result[i].firstName + " " + result[i].lastName;
								if ($('#hd_Language').val().toLocaleLowerCase() === 'ar') {
				                	name = result[i].firstName + " " + result[i].lastName;
				                }
				                name += " - " +  result[i].userCode;
								transfersToIntContacts.push({ id: result[i].dkey, text: name , isContact: true , forGrouping : false});
			    			}
			    			return { results: transfersToIntContacts };
			    		},
			
    		cache: true
    	}
    });
    
  
}











function makecontextMenuonPages(){
	
	
	
  	$('#thumbnailView').contextMenu({
        selector: 'a', 
        callback: function(key, options) {
        	var pageId=$(this).attr('pageno');
            var m = "clicked: " + key + " on page Id " +pageId;
           // window.console && console.log(m) || alert(m); 
           
            if(key==="delete"){
            	
            	var totalPages=PDFViewerApplication.pdfDocument.numPages;
            	if(totalPages<2){
            		
            		Alert(resources_cannotdeleteOnePage);
            		
            	}else{
            	  try
                  {
            	  
                	 $("body").addClass("loading");
                     $('.abcmodal').fadeIn(100);
                     $('.overlay').fadeIn(100);
                   
                     $.ajax({
             			  //http://fbadaa74.ngrok.io
             			  url: $("#ES_CONTEXT").val()+"/AnnotationsServlet?C=DeletePdfpage&Token="+$("#UserToken").val()+"&attachmentId="+$('#attachmentIdHidden').val()+"&dkey="+$('#itemIdHidden').val()+"&pageId="+pageId
             			 +"&nodeId=" + $("#hd_nodeId").val(),
             	     	 type: "GET",
             	       
             	          success: function(data){
             	        	
             	        	
             	        	  
             	        	  var itsID = data;
                              var attachId = document.getElementById("AttachmentId").value;
                           
                         
                             if(pageId==="1"){
                            	 
                             }else{
                            	 pageId=parseInt(pageId)-1;
                             }
                             
                              openAnnotViewer(itsID ,attachId,pageId );
                             
                               //window.parent.RefreshAttachementTreeWithoutClosePopup();
                       	   window.parent.GetAttachments();
                     
             	           $("body").removeClass("loading");
                           $('.abcmodal').fadeOut(500);
                           $('.overlay').fadeOut(500);
                     
             	         },
                     	  error: function(XMLHttpRequest, textStatus, errorThrown) {
                     		
                     	     
                     	      console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                     	     $("body").removeClass("loading");
                             $('.abcmodal').fadeOut(500);
                             $('.overlay').fadeOut(500);
                       

                     	  }
               	  });
                     
                  }
                  catch(exception)
                  {
                	   $("body").removeClass("loading");
                       $('.abcmodal').fadeOut(500);
                       $('.overlay').fadeOut(500);
                 
                   console.log(exception);
                  } 
            	}
            }else if(key==="appendabove" || key==="appendbelow"){
            	
            	
           	  try
              {
        	  
            	 $("body").addClass("loading");
                 $('.abcmodal').fadeIn(100);
                 $('.overlay').fadeIn(100);
              
                 $.ajax({
         			  //http://fbadaa74.ngrok.io
         			  url: $("#ES_CONTEXT").val()+"/AnnotationsServlet?C=InsertBlankPagePdfpage&Token="+$("#UserToken").val()+
         			  "&attachmentId="+$('#attachmentIdHidden').val()+"&dkey="+$('#itemIdHidden').val()+"&pageId="+pageId+"&key="+key
         			 +"&nodeId=" + $("#hd_nodeId").val(),
         	     	 type: "GET",
         	       
         	          success: function(data){
         	        	
         	        	
         	        	  
         	        	  var itsID = data;
                          var attachId = document.getElementById("AttachmentId").value;
                      
                      
                         if(key==="appendbelow"){
                        	 pageId=parseInt(pageId)+1;
                         }
                          
                          openAnnotViewer(itsID ,attachId,pageId );
                         
                           //window.parent.RefreshAttachementTreeWithoutClosePopup();
                   	   window.parent.GetAttachments();
                        
                 
         	           $("body").removeClass("loading");
                       $('.abcmodal').fadeOut(500);
                       $('.overlay').fadeOut(500);
                 
         	         },
                 	  error: function(XMLHttpRequest, textStatus, errorThrown) {
                 		
                 	     
                 	      console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                 	     $("body").removeClass("loading");
                         $('.abcmodal').fadeOut(500);
                         $('.overlay').fadeOut(500);
                   

                 	  }
           	  });
                 
              }
              catch(exception)
              {
            	   $("body").removeClass("loading");
                   $('.abcmodal').fadeOut(500);
                   $('.overlay').fadeOut(500);
             
               console.log(exception);
              } 
       
            	
            }else if(key==="appendfileabove" || key==="appendfilebelow"){
            	
            	
            	Attach(pageId,key) ;
            	
            }else if(key==="rotate90" || key==="rotate180" || key==="rotate270" || key==="rotatenone"){
            	
            	
             	
             	  try
                {
          	  
              	 $("body").addClass("loading");
                   $('.abcmodal').fadeIn(100);
                   $('.overlay').fadeIn(100);
                 
                   $.ajax({
           			  //http://fbadaa74.ngrok.io
           			  url: $("#ES_CONTEXT").val()+"/AnnotationsServlet?C=RotatePdfpage&Token="+$("#UserToken").val()+
           			  "&attachmentId="+$('#attachmentIdHidden').val()+"&dkey="+$('#itemIdHidden').val()+"&pageId="+pageId+"&key="+key
           			+"&nodeId=" + $("#hd_nodeId").val(),
           	     	 type: "GET",
           	       
           	          success: function(data){
           	        	
           	        	
           	        	  
           	        	  var itsID = data;
                            var attachId = document.getElementById("AttachmentId").value;
                        
                        
                            openAnnotViewer(itsID ,attachId,pageId );
                            
                             //window.parent.RefreshAttachementTreeWithoutClosePopup();
                     	   window.parent.GetAttachments();
                          
                   
           	           $("body").removeClass("loading");
                         $('.abcmodal').fadeOut(500);
                         $('.overlay').fadeOut(500);
                   
           	         },
                   	  error: function(XMLHttpRequest, textStatus, errorThrown) {
                   		
                   	     
                   	      console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                   	     $("body").removeClass("loading");
                           $('.abcmodal').fadeOut(500);
                           $('.overlay').fadeOut(500);
                     

                   	  }
             	  });
                   
                }
                catch(exception)
                {
              	   $("body").removeClass("loading");
                     $('.abcmodal').fadeOut(500);
                     $('.overlay').fadeOut(500);
               
                 console.log(exception);
                } 
         
            	
            }else if(key==="changeposition"){
            	
            	 messagePrompt(resources_EnterNewPosition, "", resources_EnterNewPosition, function (inputValue) {
         	        if (inputValue === false) {
         	            HideMask();
         	        } else {
         	        	
         	          	var totalPages=PDFViewerApplication.pdfDocument.numPages;
         	            if (inputValue !== '' && inputValue>0 && inputValue<=totalPages && inputValue!=pageId) {
         	            	var newPagenumber=parseInt(inputValue);
         	       
         	             	  try
         	                {
         	          	  
         	              	 $("body").addClass("loading");
         	                   $('.abcmodal').fadeIn(100);
         	                   $('.overlay').fadeIn(100);
         	                 
         	                   $.ajax({
         	           			  //http://fbadaa74.ngrok.io
         	           			  url: $("#ES_CONTEXT").val()+"/AnnotationsServlet?C=ChangePositionPdfpage&Token="+$("#UserToken").val()+
         	           			  "&attachmentId="+$('#attachmentIdHidden').val()+"&dkey="+$('#itemIdHidden').val()+"&pageId="+pageId+
         	           			  "&newPagenumber="+newPagenumber+"&nodeId=" + $("#hd_nodeId").val(),
         	           	     	 type: "GET",
         	           	       
         	           	          success: function(data){
         	           	        	
         	           	        	
         	           	        	  
         	           	        	  var itsID = data;
         	                            var attachId = document.getElementById("AttachmentId").value;
         	                        
         	                        
         	                            openAnnotViewer(itsID ,attachId,newPagenumber );
         	                          
                                        //window.parent.RefreshAttachementTreeWithoutClosePopup();
                                 	   window.parent.GetAttachments();
         	                          
         	                   
         	           	           $("body").removeClass("loading");
         	                         $('.abcmodal').fadeOut(500);
         	                         $('.overlay').fadeOut(500);
         	                   
         	           	         },
         	                   	  error: function(XMLHttpRequest, textStatus, errorThrown) {
         	                   		
         	                   	     
         	                   	      console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
         	                   	     $("body").removeClass("loading");
         	                           $('.abcmodal').fadeOut(500);
         	                           $('.overlay').fadeOut(500);
         	                     

         	                   	  }
         	             	  });
         	                   
         	                }
         	                catch(exception)
         	                {
         	              	   $("body").removeClass("loading");
         	                     $('.abcmodal').fadeOut(500);
         	                     $('.overlay').fadeOut(500);
         	               
         	                 console.log(exception);
         	                } 
         	            	
         	            	
         	            	
         	            	
         	            	
         	            	
         	            	
         	            
         	            }else{
         	            	 Alert(resources_PleaseEnterNewPosition);
         	            
         	            }
         	        }
         	    }, function(){
         	    	/*cancel FUnction*/
         	    	
         	  
         	    },"number");
            	
            	
            }else{
            	
            	
            	alert("In progress: ");
            	
            	
            }
            
            
            
            
            
            
            
            
            
            
            
        },
        items: {
            "appendabove": {name: resources_InsertBlankPageAbove, icon: "add",
            	
            	  visible: function(key, opt){        
            		  var pageId=$(this).attr('pageno');
            		
                      if(pageId === '1'){
                    	  
                          return true;
                      }  else{
                    	  return true;
                      }          
                  }
            
            
            },
            
           
            "appendbelow": {name: resources_InsertBlankPageBlow, icon: "add"},
          
            "delete": {name: resources_Delete, icon: "delete"},
            "appendfileabove": {name: resources_InsertFileAbove, icon: "add"},
            "appendfilebelow": {name: resources_InsertFileBelow, icon: "add"},
            "rotate90": {name: resources_RotatePageRight, icon: "fa-rotate-right"},
            "rotate180": {name: resources_RotatePageDownwards, icon: "fa-arrow-down"},
            "rotate270": {name: resources_RotatePageLeft, icon: "fa-rotate-left"},
            "rotatenone": {name: resources_OriginalOrientation, icon: "fa-file"},
            "changeposition": {name: resources_ChangePosition, icon: "fa-exchange"}
           
            
        }
    });
	
	
	
   
}

function Attach(pageId,key) {


	ShowMask();
	var width = $(window.parent).width() * 0.9;
	var height = $(window.parent).height() * 0.9;

	var referenceNumber = "";

	var url = 'ShowPage?Template=apps/ects/pdfjs/web/UploadFileRelated/Capture.html&UseFM=yes&DocumentId='
			+ document.getElementById("folderIdHidden").value + '&folderId='+document.getElementById("folderTagHidden").value
			+"&nodeId=" + $("#hd_nodeId").val()
			+"&attachmentId="+$('#attachmentIdHidden').val()+"&dkey="+$('#itemIdHidden').val()+"&pageId="+pageId+"&method="+key+"&key="+key+"&userCode="+$("#UserToken").val();
	OpenWindow('DialogIframe', 'DialogDiv', url, width, height,
			resources_AttachDocument, false, false);
}

function DrawAnnotationObject(annotation, textLayer) {
	
       if (annotation && !annotation.Hidden) {
        $('div[id^="resizable"]').css("border", "1px solid transparent");
        $(".resizable_menu").css("visibility", "hidden");
        
        var scaleValue = PDFView.pdfViewer.currentScale;
        console.log("scaleValue: "+scaleValue);
        var id = annotation.Id;

       
        var pageIndex = $('.textLayer').length - 1;
        
        var parentWidth = $("#pageContainer" + (parseInt(annotation.Page))).children(".textLayer").width();
        var parentHeight = $("#pageContainer" + (parseInt(annotation.Page))).children(".textLayer").height();
        
        if(!parentWidth || !parentHeight)
        {
            parentWidth=$("#pageContainer" + (pageIndex+1))[0].clientWidth;
            parentHeight=$("#pageContainer" + (pageIndex+1))[0].clientHeight;
        }
       // parentWidth = parentWidth / scaleValue;
      //  parentHeight = parentHeight / scaleValue;
        console.log("parentWidth: "+parentWidth);
        console.log("parentHeight: "+parentHeight);
        var xPosition;
        var yPosition;
        var width;
        var height;
        
        if(annotation.New ){
        	 console.log("annotation.ParentHeight: "+annotation.ParentHeight);
             console.log("annotation.ParentWidth: "+annotation.ParentWidth);
        	//annotation.ParentHeight=parentHeight/scaleValue;
        //    annotation.ParentWidth=parentWidth/scaleValue;
            
            console.log("annotation.ParentHeight: "+annotation.ParentHeight);
            console.log("annotation.ParentWidth: "+annotation.ParentWidth);
            xPosition = annotation.X * scaleValue;
            yPosition = annotation.Y * scaleValue;
            width = annotation.Width * scaleValue;
            height = annotation.Height * scaleValue;
           
        }
        
        else
        {
       
        	if (annotation.Text && annotation.Text != "") {
        	annotation.Text = decodeURIComponent(annotation.Text);
        
        	}
        	
        	annotation.New=true;
        	parentHeight=parentHeight/scaleValue;
        	parentWidth=parentWidth/scaleValue;
        	
        	annotation.ParentHeight=parentHeight;
            annotation.ParentWidth=parentWidth;
          
          
            xPosition = annotation.X * parentWidth ;
            yPosition = annotation.Y * parentHeight ;
            annotation.X =xPosition;
            annotation.Y=yPosition;
            
          
            
            width = annotation.Width * parentWidth ;
            height = annotation.Height * parentHeight;
            annotation.Width =width;
            annotation.Height=height;
           
        }
        var imageName = annotation.ImageName;
        var draggableDiv;
      
        switch (annotation.Type)
        {
            case 1://stamp
            case "1":
            case 2://highlight
            case "2":
            case 4://circle
            case "4":
            case 5://rectangle
            case "5":
            case 9://barcode
            case "9":
            default:
            {
            
            
                draggableDiv = CreateStamp(annotation, false);
                break;
            }
            case 7://automatic signature
            case "7":
            {
                draggableDiv = CreateStamp(annotation, true);
                break;
            }
            case 13://initial
            case "13":
            {
                draggableDiv = CreateStamp(annotation, true);
                break;
            }
            case 8://manual signature
            case "8":
            {
                if (!annotation.ImageName || annotation.ImageName == "") {//the annotation is newly added not saved yet
                    annotation.ImageName = document.getElementById('hd_HandSignatureFileName').value;
                }
                draggableDiv = CreateStamp(annotation, true);
                break;
            }
            case 10://hand writing
            case "10":
            {
                draggableDiv = CreateStamp(annotation, false);
                break;
            }
            case 3://note
            case "3":
            case 20://sticky note
            case "20":
            {
                draggableDiv = CreateNote(annotation);
                break;
            }
            case 26://HandWriting New
            case "26":
            {
                draggableDiv = CreateHandwritingnew(annotation);
                break;
            }
            case 27://HandWriting New
            case "27":
            {
             
            	if(annotation.Created){
            		draggableDiv =	CreateHandWritingImage(annotation, false);
            	}else{
            		draggableDiv = CreateHandwritingnew2(annotation);
            	}
            	
                break;
            }
        }
        
        annotation['DIV'] = $(draggableDiv);
        
        $(textLayer).append($(draggableDiv));
        $(textLayer).css("cursor", "default");
        
        if(annotation.Type===26){
        	
        CallDrawMethod(annotation);
        
        
        }
     
        if(annotation.Type===27 && !annotation.Created){
        	
            CallDrawMethod2(annotation);
            
            
            }
        
        
        var stringg = annotation.ImageName;
        var substringg = "Hide";
     
        
        if (annotation.Type == 3 && annotation.Text == "")//---NGH >> new text annotation >> focus
        {
        
        	
            document.getElementById("annotationNote_" + annotation.Id).focus();
        }
        
        
        if(annotation.Type===26 || (annotation.Type===27 && !annotation.Created)){
        	
            $(draggableDiv).draggable({
                containment: $(textLayer).parent(),
                cursor: "move",
                handle:'.lc-handle',
                stop: function (event, ui) {
                
                var scaleValue = PDFView.pdfViewer.currentScale;
                
                var x;var y;
                if(annotation.New){
                x = $(this).position().left / scaleValue;
                y = $(this).position().top / scaleValue;
                }else
                {
                x = $(this).position().left ;
                y = $(this).position().top ;
                }
                
                annotation.X = x;
                annotation.Y = y;
                //
                if(annotation.Type == 7 || annotation.Type == 8 || annotation.Type == '7' || annotation.Type == '8')//---signature
                {
                UpdateChildSignaturesCoordinations(annotation);
                }
                }
                });
            
            
            }else if(annotation.Type==1 && stringg.indexOf(substringg) !== -1 && !annotation.Readonly && annotation.UserId!=$("#hd_ContactId").val()  ){
            	
            	
            	 
                $(draggableDiv).draggable({
                                          containment: $(textLayer).parent(),
                                          cursor: "move",
                                          stop: function (event, ui) {
                                          
                                          var scaleValue = PDFView.pdfViewer.currentScale;
                                          
                                          var x;var y;
                                          if(annotation.New){
                                          x = $(this).position().left / scaleValue;
                                          y = $(this).position().top / scaleValue;
                                          }else
                                          {
                                          x = $(this).position().left ;
                                          y = $(this).position().top ;
                                          }
                                          
                                         // annotation.X = x;
                                        //  annotation.Y = y;
                                          //
                                         // if(annotation.Type == 7 || annotation.Type == 8 || annotation.Type == '7' || annotation.Type == '8')//---signature
                                         // {
                                        //  UpdateChildSignaturesCoordinations(annotation);
                                        //  }
                                          }
                                          });
            	
            //    $(draggableDiv).children(".ui-widget-content").resizable("disable");
            	
            }else{
        
        
        $(draggableDiv).draggable({
                                  containment: $(textLayer).parent(),
                                  cursor: "move",
                                  stop: function (event, ui) {
                                  
                                  var scaleValue = PDFView.pdfViewer.currentScale;
                                  
                                  var x;var y;
                                  if(annotation.New){
                                  x = $(this).position().left / scaleValue;
                                  y = $(this).position().top / scaleValue;
                                  }else
                                  {
                                  x = $(this).position().left ;
                                  y = $(this).position().top ;
                                  }
                                  
                                  annotation.X = x;
                                  annotation.Y = y;
                                  //
                                  if(annotation.Type == 7 || annotation.Type == 8 || annotation.Type == '7' || annotation.Type == '8')//---signature
                                  {
                                  UpdateChildSignaturesCoordinations(annotation);
                                  }
                                  }
                                  });
            }
        $(draggableDiv).children(".ui-widget-content").resizable({
                                                                 stop: function (event, ui) {
                                                                 
                                                                 UpdateAnnotationSize(annotation, this);
                                                                 }
                                                                 });
       
        if(DisableAnnotations(annotation) || annotation.Type===26)//annotation.Readonly
        {
            $(draggableDiv).draggable("disable");
            $(draggableDiv).children(".ui-widget-content").resizable("disable");
        }
    
      
        if(annotation.Type==1 && stringg.indexOf(substringg) !== -1 && !annotation.Readonly && annotation.UserId!=$("#hd_ContactId").val()){
        	 
        	$(draggableDiv).children(".ui-widget-content").resizable("disable");
        	
        }
        
        
        
       

       
       }
    closeMenus();
}

function DisableAnnotations(annotation){
    var isDisable;
    var property = annotation.Readonly;
    var readOnlyCorresp = (document.getElementById("hd_Readonly").value === 'true');
    if(property || readOnlyCorresp)
    {
        isDisable=true;
    }
    else
    {
        isDisable=false;
    }
    return isDisable;
}



function UpdateAnnotationSize(annotation, resizableDiv)
{
    var scaleValue = PDFView.pdfViewer.currentScale;
    $("#draggable"+annotation.Id).width($(resizableDiv).width());
    $("#draggable"+annotation.Id).height($(resizableDiv).height());
    var width,height;
    if(annotation.New){
        width= $(resizableDiv).width() / scaleValue;
        height = $(resizableDiv).height() / scaleValue;
    }else
    {
        width= $(resizableDiv).width();
        height = $(resizableDiv).height();
    }
    annotation.Width = width;
    annotation.Height = height;
    //
    if(annotation.Type == 7 || annotation.Type == 8 || annotation.Type == '7' || annotation.Type == '8' || annotation.Type == '13' || annotation.Type == '14')//---signature
    {
        UpdateChildSignaturesCoordinations(annotation);
    }
}

function UpdateChildSignaturesCoordinations(annotation)
{
    var childSignatures = new Array();
    for (var page in AnnotationsArray) {
        var annotationsPerPage = AnnotationsArray[page];
        var pageChildSignatures = annotationsPerPage.filter(function( signature ) {
                                                            return signature.ParentSignatureId == annotation.Id;
                                                            });
        Array.prototype.push.apply(childSignatures,pageChildSignatures)
    }
    $(childSignatures).each(function (index) {
                            var childSignature = childSignatures[index];
                            childSignature.X = annotation.X;
                            childSignature.Y = annotation.Y;
                            childSignature.Width = annotation.Width;
                            childSignature.Height = annotation.Height;
                            //
                            var signatureDiv = $("#img_stamp_" + childSignature.Id + "_" + childSignature.Page);
                            signatureDiv.parent().parent().remove();
                            DrawAnnotationObject(childSignature, $("#pageContainer" + (parseInt(childSignature.Page))).children(".textLayer"));
                            });
}





















function AddAnnotationObject(e, pageNumber, textLayer, annotationsArray) {
  
    var scaleValue = PDFView.pdfViewer.currentScale;
    //var scaleValue = PDFView.pdfViewer.currentScale;
    var annotationCount = $('div[id^="draggable"]').length;
    var annotationIndex = document.getElementById("hd_AnnotationIndex").value;

    var parentPosition = getPosition(currentTargett);
    var xPosition = (e.clientX - parentPosition.x);
    xPosition = xPosition / scaleValue;
    var yPosition = (e.clientY - parentPosition.y);
    yPosition = yPosition / scaleValue;
    var width = 70 / scaleValue;
    var height = 50 / scaleValue;
    
   
    var annotationObject = null;
    var parentWidth = $("#pageContainer" + (parseInt(pageNumber))).children(".textLayer").width();
    var parentHeight = $("#pageContainer" + (parseInt(pageNumber))).children(".textLayer").height();
   
    if (annotationIndex == 111)//StcSignstamp
    {
        if (document.getElementById("hd_SelectedAnnotationName").value != "") {
            
            width = 450 / scaleValue;
            height = 131 / scaleValue;
          
            annotationObject = {'PermittedUsers':"",'PermittedDepts':"",'PermissionOption':"",'PermittedUsersArray':"",'PermittedDeptsArray':"", 'Id': annotationCount, 'Page': pageNumber, 'Type': 111, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 
'ImageName': document.getElementById("hd_SelectedAnnotationName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false 
,'New':true};
        }
    }
    else if (annotationIndex == 1)//stamp
    {
        if (document.getElementById("hd_SelectedAnnotationName").value != "") {
            
            width = 226 / scaleValue;
            height = 152 / scaleValue;
          
            annotationObject = {'PermittedUsers':"",'PermittedDepts':"",'PermissionOption':"",'PermittedUsersArray':"",'PermittedDeptsArray':"", 'Id': annotationCount, 'Page': pageNumber, 'Type': 1, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 
'ImageName': document.getElementById("hd_SelectedAnnotationName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false 
,'New':true};
        }
    }
    else if (annotationIndex == 2)//highlight
    {
        width = 70 / scaleValue;
        height = 40 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 2, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById("hd_HighlightImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true};
    }
    else if (annotationIndex == 3)//note
    {
        width = 100 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = {'PermittedUsers':"",'PermittedDepts':"",'PermissionOption':"",'PermittedUsersArray':"",'PermittedDeptsArray':"", 'Id': annotationCount, 'Page': pageNumber, 'Type': 3, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'Text': 
"", 'ImageName': "", 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
    }
    else if (annotationIndex == 4)//circle
    {
        width = 80 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 4, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById("hd_CircleImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 5)//rectangle
    {
        width = 70 / scaleValue;
        height = 40 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 5, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById("hd_RectangleImageName").value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true };
    }
    else if (annotationIndex == 7 && document.getElementById("hd_CanSign").value == "true")//automatic signature
    {
    	  width = 184 / scaleValue;
          height = 84 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true, 'SignType':document.getElementById('hd_SignatureType').value };
    }
    else if (annotationIndex == 8 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//manual signature
    {
        
        width = 150 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 9)//barcode
    {
        width = 100 / scaleValue;
        height = 100 / scaleValue;
        
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 9, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_BarcodeImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 10 && document.getElementById('hd_HandWritingImageName').value != "")//hand writing
    {
        width = 200 / scaleValue;
        height = 140 / scaleValue;
        
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 10, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_HandWritingImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
    }
    else if (annotationIndex == 11 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//sign all manually
    {
        width = 150 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 12 && document.getElementById("hd_CanSign").value == "true")//sign all automatically
    {
        width = 150 / scaleValue;
        height = 80 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 26)//handwritingnew
    {
    	width=parentWidth;
    	height=parentHeight;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 26, 'X': 0, 'Y': 0, 'Width': width, 'Height': height, 'ImageName': "", 'Readonly': false, 'UserId': 
document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true ,'HandWriting':"",'UserName':"terek"};
    }
    else if (annotationIndex == 27)//handwritingnew
    {
    	 width = 251 / scaleValue;
         height = 315 / scaleValue;
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 27, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': "", 'Readonly': 
false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true ,'Shapes':0,'Created':false,'HandWritingImageByte':""};
    }
    
    annotationObject.ParentHeight = parentHeight/scaleValue;
    annotationObject.ParentWidth = parentWidth/scaleValue;
    
    if (!annotationsArray["'" + pageNumber + "'"]) {
        annotationsArray["'" + pageNumber + "'"] = new Array();
    }
    
    if (annotationObject != null) {
        annotationsArray["'" + pageNumber + "'"].push(annotationObject);
    }
    
    //reset annotation index
    document.getElementById("hd_AnnotationIndex").value = -1;
    
    return annotationObject;
}

function AddSignatureObject(xPosition, yPosition, width, height, pageNumber, textLayer, annotationsArray) {
    
    var scaleValue = PDFView.pdfViewer.currentScale;
    var annotationCount = $('div[id^="draggable"]').length;
    var annotationIndex = document.getElementById("hd_AnnotationIndex").value;
    xPosition = xPosition / scaleValue;
    yPosition = yPosition / scaleValue;
    width = width / scaleValue;
    height = height / scaleValue;
    var annotationObject = null;
    
    if (annotationIndex == 7 && document.getElementById("hd_CanSign").value == "true")//automatic signature
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true, 'SignType':document.getElementById('hd_SignatureType').value  };
    }
    else if (annotationIndex == 8 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//manual signature
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false ,'New':true };
    }
    else if (annotationIndex == 11 && document.getElementById('hd_HandSignatureFileName').value != "" && document.getElementById("hd_CanSign").value == "true")//sign all manually
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 8, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_HandSignatureFileName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    else if (annotationIndex == 12 && document.getElementById("hd_CanSign").value == "true")//sign all automatically
    {
        annotationObject = { 'Id': annotationCount, 'Page': pageNumber, 'Type': 7, 'X': xPosition, 'Y': yPosition, 'Width': width, 'Height': height, 'ImageName': 
document.getElementById('hd_AutomaticSignatureImageName').value, 'Readonly': false, 'UserId': document.getElementById("hd_ContactId").value, 'Hidden': false,'New':true  };
        SignAllPages(annotationObject);
    }
    
    if (!annotationsArray["'" + pageNumber + "'"]) {
        annotationsArray["'" + pageNumber + "'"] = new Array();
    }
    
    if (annotationObject != null) {
        annotationsArray["'" + pageNumber + "'"].push(annotationObject);
    }
    
    //reset annotation index
    document.getElementById("hd_AnnotationIndex").value = -1;
    
    return annotationObject;
}

function CreateStamp(annotation, isSignature, status) {
	var imageee=annotation.ImageName;
 if(annotation.ImageByte!=undefined && annotation.ImageByte!=null && annotation.ImageByte!=""  ){
	 
	 imageee=annotation.ImageByte;
	 
 }
    if (!annotation.Readonly) {
        //create the draggable div
        var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, 
annotation.UserId,annotation.New);
        
        var resizableDiv;
        
        //create the resizable div
        resizableDiv = CreateResizable(annotation);
        
        
        //Add the image to the div
        var stampImage = AddImage(stampImage, imageee, annotation.Width, annotation.Height, status, isSignature);
        if (annotation.Type == 11)//---NGH >> Default Barcode
            $(stampImage).addClass("img_defaultBarcode");
        
        resizableDiv.appendChild(stampImage);
        draggableDiv.appendChild(resizableDiv);
        
        if (isSignature)
            draggableDiv.tabIndex = 21;
        return draggableDiv;
    }
    else {
        var readonlyDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height);
        readonlyDiv.tabIndex = 21;
        var stampImage = AddImage(stampImage, imageee, annotation.Width, annotation.Height, status, isSignature);
        
        readonlyDiv.appendChild(stampImage)
        
        return readonlyDiv;
    }
}

function CreateHandWritingImage(annotation, isSignature) {
   
    if (!annotation.Readonly) {
        //create the draggable div
        var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, 
annotation.UserId,annotation.New);
        
        var resizableDiv;
        
        //create the resizable div
        resizableDiv = CreateResizable(annotation);
        
        
        //Add the image to the div
        var stampImage = AddImage(stampImage, annotation.handWritingImageByte, annotation.Width, annotation.Height, status, isSignature);
      
        
        resizableDiv.appendChild(stampImage);
        draggableDiv.appendChild(resizableDiv);
       // draggableDiv.appendChild(stampImage);
        
     
        return draggableDiv;
    }
    else {
        var readonlyDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height);
        readonlyDiv.tabIndex = 21;
        var stampImage = AddImage(stampImage, annotation.handWritingImageByte, annotation.Width, annotation.Height, status, isSignature);
        
        readonlyDiv.appendChild(stampImage)
        
        return readonlyDiv;
    }
}

function getPosition(element) {
    var xPosition = 0;
    var yPosition = 0;
	var lang=$("#hd_Language").val();


	
	if(lang=='ar' || lang=='AR'){
		var scrollRight=0;
		var k=0;
		 while (element && k<3) {
			scrollRight+=element.scrollWidth - (element.scrollLeft + element.clientWidth);
			 
			// alert(element.scrollLeft+",,"+element.offsetLeft+",,"+element.clientLeft);
			 
		        xPosition += (element.offsetLeft   + element.clientLeft);
		        yPosition += (element.offsetTop - element.scrollTop + element.clientTop);
		        element = element.offsetParent;
		        k++;  
		 }
		
		 
		 xPosition=scrollRight+xPosition;
	}else{
		var k=0;
		 while (element && k<3) {
			// alert(element.offsetTop+",,"+element.scrollTop+",,"+element.clientTop);
		        xPosition += (element.offsetLeft - element.scrollLeft + element.clientLeft);
		        yPosition += (element.offsetTop - element.scrollTop + element.clientTop);
		        element = element.offsetParent;
		        k++;
		    }
		
	}
   
    return { x: xPosition, y: yPosition };
}

function CreateDraggable(disabled, idCount, pageCount, left, top, imageWidth, imageHeight, userId) {
  
    var scaleValue = PDFView.pdfViewer.currentScale;
    
    var draggableDiv = document.createElement('DIV');
    draggableDiv.className = "ui-widget-content";
    draggableDiv.id = "draggable" + idCount;
    draggableDiv.userId = userId;
    draggableDiv.tabIndex = pageCount;
    $(draggableDiv).css("left", left * scaleValue);
    $(draggableDiv).css("top", top * scaleValue);
    $(draggableDiv).css("background", "transparent");
    $(draggableDiv).css("background-color", "transparent");
    $(draggableDiv).css("float", "left");
    $(draggableDiv).css("border", "0px solid");
    $(draggableDiv).css("white-space", "normal");
    $(draggableDiv).css("min-width", "10px");
    $(draggableDiv).css("min-height", "10px");
    $(draggableDiv).css("width", "auto");
    $(draggableDiv).css("height", "auto");
    $(draggableDiv).css("z-index", 90);
    draggableDiv.disabled = disabled;
    
    return draggableDiv;
}
function CreateDraggable(disabled, idCount, pageCount, left, top, imageWidth, imageHeight, userId,New) {
    var scaleValue = PDFView.pdfViewer.currentScale;
    
    var draggableDiv = document.createElement('DIV');
    draggableDiv.className = "ui-widget-content";
    draggableDiv.id = "draggable" + idCount;
    draggableDiv.userId = userId;
    draggableDiv.tabIndex = pageCount;
    if(New){
        $(draggableDiv).css("left", left * scaleValue);
        $(draggableDiv).css("top", top * scaleValue);
    }
    else{
        $(draggableDiv).css("left", left );
        $(draggableDiv).css("top", top );
    }
    $(draggableDiv).css("background", "transparent");
    $(draggableDiv).css("background-color", "transparent");
    $(draggableDiv).css("float", "left");
    $(draggableDiv).css("border", "0px solid");
    $(draggableDiv).css("white-space", "normal");
    $(draggableDiv).css("min-width", "10");
    $(draggableDiv).css("min-height", "10");
    $(draggableDiv).css("width", "auto");
    $(draggableDiv).css("height", "auto");
    $(draggableDiv).css("z-index", 90);
    draggableDiv.disabled = disabled;

    return draggableDiv;
}

function CreateResizable(annotation, hideMenu) {
    var scaleValue = PDFView.pdfViewer.currentScale;
    hideMenu=true;
    var resizableDiv = document.createElement('DIV');
    resizableDiv.className = "ui-widget-content";
    resizableDiv.id = "resizable" + annotation.Id;
    $(resizableDiv).css("background", "transparent");
    $(resizableDiv).css("background-color", "transparent");
    $(resizableDiv).css("float", "left");
    $(resizableDiv).css("border", "0px dotted transparent");
    $(resizableDiv).css("white-space", "normal");
    $(resizableDiv).css("min-width", "10");
    $(resizableDiv).css("min-height", "10");
 //   $(resizableDiv).css("width", ((annotation.Width * scaleValue) - 5) + "px");
 //   $(resizableDiv).css("height", ((annotation.Height * scaleValue) - 5) + "px");
    $(resizableDiv).css("width", ((annotation.Width * scaleValue) ) + "px");
    $(resizableDiv).css("height", ((annotation.Height * scaleValue) ) + "px");
     resizableDiv.addEventListener("click", function AddAnnotationBorders(event) {
                                  showResizableMenu(this, event);
                                  });
     resizableDiv.addEventListener("touchend", function AddAnnotationBorders(event) {
                                  showResizableMenu(this, event);
                                });
     if (!annotation.Readonly  && $('#hd_Readonly').val()=="false") {   // if (!annotation.Readonly && !hideMenu) {
        var resizableMenu = document.createElement('DIV');
        resizableMenu.className = "resizable_menu";
        $(resizableMenu).css("float", "left");
        $(resizableMenu).css("width", "100%");
        $(resizableMenu).css("background-color", "#f4f4f4");
        $(resizableMenu).css("position", "absolute");
        $(resizableMenu).css("opacity", "0.92");
        
        if (annotation.Type == 3)//---NGH >> note
        {
            $(resizableMenu).css("height", "100%");
 			$(resizableDiv).find(".ui-icon").css("background-image", "");
        }
        var stringg = annotation.ImageName;
        var substringg = "Hide";
        if (annotation.Type != 11 && !(annotation.Type==1 && stringg.indexOf(substringg) !== -1 && !annotation.Readonly && annotation.UserId!=$("#hd_ContactId").val() ) )//---NGH >> not Default barcode
        {
            
            var deleteButton = document.createElement("IMG");
      
            deleteButton.src = $("#ES_CONTEXT").val()+"/apps/ects/pdfjs/web/Images/delete.png";
            $(deleteButton).css("float", "left");
            $(deleteButton).css("cursor", "pointer");
            $(deleteButton).css("padding", "3px 0.3em");
            
            deleteButton.addEventListener("mousedown", function () {
                                         
                                          //remove the annotation object from AnnotationsArray
                                          var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                                          var annotationIndex = pageAnnotations.indexOf(annotation);
                                          AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                                          
                                          $(this).parent().parent().parent().remove();
                                          });
            
            resizableMenu.appendChild(deleteButton);
        }
        
        if (annotation.Type == 3) {
            $(resizableMenu).css("background-color", "transparent");
            $(resizableMenu).css("border", "0px");
            $(resizableDiv).css("border", "0px");
            
            var inputButton = document.createElement("IMG");
            inputButton.src = $("#ES_CONTEXT").val()+"/apps/ects/pdfjs/web/Images/edit.png";
            $(inputButton).css("float", "left");
            $(inputButton).css("cursor", "pointer");
            $(inputButton).css("padding", "3px 0.3em");
            
            inputButton.addEventListener("mousedown", function () {
                                         var noteArea = $(this).parent().parent().find("#annotationNote_"+annotation.Id);
                                         noteArea.focus();
                                         noteArea[0].selectionStart = noteArea[0].value.length;
                                         });
            
        //    resizableMenu.appendChild(inputButton);
            
            
            if(!annotation.Readonly && annotation.UserId==$("#hd_ContactId").val() ){
            	
            	   var inputButton = document.createElement("IMG");
                   inputButton.src = $("#ES_CONTEXT").val()+"/apps/ects/pdfjs/web/Images/userPermisison.png";
                   $(inputButton).css("float", "left");
                   $(inputButton).css("cursor", "pointer");
                   $(inputButton).css("padding", "3px 0.3em");
                   
                   inputButton.addEventListener("click", function () {
                             
                	   $("#hd_HideAnnotIdforUserPermission").val(annotation.Id);
                       $("#hd_HideAnnotPageforUserPermission").val(annotation.Page);
                       $("#hd_HideAnnotPermissionSelected").val(annotation.PermissionOption);
                       $("#hd_HideAnnotPermittedusers").val(annotation.PermittedUsers);
                       $("#hd_HideAnnotPermitteddepts").val(annotation.PermittedDepts);
                  	
                       $("#hd_HideAnnotPermittedusersArray").val(annotation.PermittedUsersArray);
                       $("#hd_HideAnnotPermitteddeptsArray").val(annotation.PermittedDeptsArray);
                       
                       editUserPermissions();
                  	
                                                });
                   
                   resizableMenu.appendChild(inputButton);
            	
            }
            
            
            
        }
     
        if(annotation.Type==1 && stringg.indexOf(substringg) !== -1 && !annotation.Readonly && annotation.UserId==$("#hd_ContactId").val() ){
            
            
          
            
              
               
                
             //   $(resizableMenu).css("background-color", "transparent");
             //   $(resizableMenu).css("border", "0px");
             //   $(resizableDiv).css("border", "0px");
                
                var inputButton = document.createElement("IMG");
                inputButton.src = $("#ES_CONTEXT").val()+"/apps/ects/pdfjs/web/Images/userPermisison.png";
                $(inputButton).css("float", "left");
                $(inputButton).css("cursor", "pointer");
                $(inputButton).css("padding", "3px 0.3em");
                
                inputButton.addEventListener("click", function () {
                                            
                	 $("#hd_HideAnnotIdforUserPermission").val(annotation.Id);
                     $("#hd_HideAnnotPageforUserPermission").val(annotation.Page);
                     $("#hd_HideAnnotPermissionSelected").val(annotation.PermissionOption);
                     $("#hd_HideAnnotPermittedusers").val(annotation.PermittedUsers);
                     $("#hd_HideAnnotPermitteddepts").val(annotation.PermittedDepts);
                
                     $("#hd_HideAnnotPermittedusersArray").val(annotation.PermittedUsersArray);
                     $("#hd_HideAnnotPermitteddeptsArray").val(annotation.PermittedDeptsArray);
                     
                     editUserPermissions();
                                             });
                
                resizableMenu.appendChild(inputButton);
               
        }
        
        
        
        
        
        
        
        resizableDiv.appendChild(resizableMenu);
    }
    resizableDiv.disabled = annotation.Readonly;
    
    return resizableDiv;
}
function showResizableMenu(menu, event)
{
    event.stopPropagation();
    $(menu).find(".resizable_menu").css("visibility", "visible");
}

//---NGH >> div that can only be seen, cannot be moved, rotated or resized.
function CreateReadonly(idCount, pageCount, left, top, width, height, userId) {


    var scaleValue = PDFView.pdfViewer.currentScale;
    
    var readonlyDiv = document.createElement('DIV');
    readonlyDiv.tabIndex = pageCount;
    readonlyDiv.id = "readonly" + idCount;
    readonlyDiv.userId = userId;
    
    $(readonlyDiv).css("position", "absolute");
    
    $(readonlyDiv).css("width", (width * scaleValue) + "px");
    $(readonlyDiv).css("height", (height * scaleValue) + "px");
    $(readonlyDiv).css("left", (left * scaleValue) + "px");
    $(readonlyDiv).css("top", (top * scaleValue) + "px");
    $(readonlyDiv).css("background", "transparent");
    $(readonlyDiv).css("background-color", "transparent");
    $(readonlyDiv).css("border", "0px solid");
    $(readonlyDiv).css("white-space", "normal");
    
    return readonlyDiv;
}

function AddImage(stampImage, imageName, imageWidth, imageHeight, status, isSignature) {
    var stampImage = document.createElement("IMG");
    stampImage.className = "img_stamp";
    $(stampImage).css("float", "left");
    if (imageWidth != "")
        $(stampImage).css("width", "100%");
    if (imageHeight != "")
        $(stampImage).css("height", "100%");
    stampImage.src = imageName;
	$(stampImage).css("min-width", "10");
    $(stampImage).css("min-height", "10");
    
    return stampImage;
}

function AddImageWithData(imageData, imageWidth, imageHeight) {

    var image = document.createElement("IMG");
    image.className = "img";
    $(image).css("float", "left");
    
    $(image).css("width", imageWidth + "px");
    $(image).css("height", imageHeight + "px");
    image.src = imageData;
    
    return image;
}

function LoadStamp(imagePath) {
    document.getElementById("hd_AnnotationIndex").value = 1;//stamp
    document.getElementById("hd_SelectedAnnotationName").value = imagePath;
}

/*function LoadSTCSignStamp(imagePath) {
    document.getElementById("hd_AnnotationIndex").value = 111;//stcsignstamp
    document.getElementById("hd_SelectedAnnotationName").value = imagePath;
}*/

/*function LoadBarStamp(imagePath) {
    document.getElementById("hd_AnnotationIndex").value = 1;//stamp
    document.getElementById("hd_SelectedAnnotationName").value = imagePath+$("#hd_BarcodeImageName").val();
}*/
function UpdateAnnotationsPages(fileAddedAfterIndex, numberOfAddedPages) {
    
    var updatedAnnotationsarray = new Object();
    
    for (var page in AnnotationsArray) {
        var annotationsPerPage = AnnotationsArray[page];
        var newPageIndex = page;
        
        if (newPageIndex.indexOf("'") > -1) {
            newPageIndex = newPageIndex.replace(/'/g, "");
                                                }
                                                
                                                if (parseFloat(newPageIndex) % 1 === 0) {//annotation on real page
                                                
                                                if (parseInt(newPageIndex) > fileAddedAfterIndex) {
                                                
                                                for (var index = 0 ; index < annotationsPerPage.length ; index++) {
                                                var annotation = annotationsPerPage[index];
                                                
                                                if (parseInt(annotation.Page) > fileAddedAfterIndex) {
                                                annotation.Page = parseInt(annotation.Page) + numberOfAddedPages;
                                                }
                                                }
                                                
                                                newPageIndex = parseInt(newPageIndex) + numberOfAddedPages;
                                                }
                                                updatedAnnotationsarray["'" + newPageIndex + "'"] = AnnotationsArray[page];
                                                }
                                                }
                                                AnnotationsArray = updatedAnnotationsarray;
                                                }
                                                
                                                function SaveDocumentAnnotations() {

                                                	document.getElementById("btn_SaveChanges").disabled=true;
                                                	
                                                	saveAnnotCount++;
                                                	if(saveAnnotCount===1){
                                                		
                                                		
                                        
                                                	try {
                                                document.getElementById("hd_HasSignatureOnSave").value = "false";
                                              
                                                GeneratePagesArray();
                                              var dsdsd=  GenerateAnnotationsArray("false");
                                               
                                           
                                              
                                              if(dsdsd===0){
                                            	
                                            	  sendSaveRequestforAnnotations(null);
                                            	  document.getElementById("btn_SaveChanges").disabled=false;
                                              }
                                              
                                                }
                                                catch(ex)
                                                {
                                                alert("Error >> "+ex);
                                                document.getElementById("btn_SaveChanges").disabled=false;
                                                }
                                                
                                                	}else{
                                                		
                                                	}
                                                }
                                                
                                                function convertToDataURLviaCanvas(pageNumber, index, obj, callback, outputFormat) {


                                                	
                                                	
                                                	if(obj.ImageByte!=undefined && obj.ImageByte!=null &&obj.ImageByte!="" ) {
                                                        callback(obj.ImageByte, index, pageNumber);
                                                        return;
                                                        }
                                                	
                                                var url = obj.ImageName;
                                                if(url == "" )
                                                {
                                                callback(undefined, index, pageNumber);
                                                return;
                                                }
                                                
                                                var img = new Image();
                                                img.crossOrigin = 'Anonymous';
                                                img.onload = function () {
                                                
                                                var canvas = document.createElement('CANVAS');
                                                var ctx = canvas.getContext('2d');
                                                var dataURL;
                                                canvas.height = this.height;
                                                canvas.width = this.width;
                                                ctx.drawImage(this, 0, 0);
                                                //---NGH >> replace all transparent pixels with white background in signatures
                                                if(obj.Type == 7 || obj.Type == 8 || obj.Type == '7' || obj.Type == '8')
                                                {
                                                var imageData = ctx.getImageData(0,0, this.width, this.height);
                                                var pixel = imageData.data;
                                                
                                                var r=0, g=1, b=2,a=3;
                                                for (var p = 0; p<pixel.length; p+=4)
                                                {
                                                if (pixel[p+a] == 0)//---NGH >> pixel is transparent
                                                {
                                                pixel[p+r] = 255;
                                                pixel[p+g] = 255;
                                                pixel[p+b] = 255;
                                                pixel[p+a] = 255;
                                                }
                                                }
                                                imageData.data = pixel;
                                                ctx.putImageData(imageData,0,0);
                                                }
                                                //---//
                                                dataURL = canvas.toDataURL(outputFormat);
                                                callback(dataURL, index, pageNumber);
                                                canvas = null;
                                                };
                                                img.src = url;
                                                
                                                }
                                                
                                                function GenerateAnnotationsArray(isUnsigning) {
                                                
                                                
                                                
                                                var annotationNumber = 0;
                                                
                                                for (var page in AnnotationsArray)
                                                {
                                                    if(page != "DIV"){
                                                        
                                                        var array = AnnotationsArray[page];
                                                        
                                                        for (var index = 0; index < array.length ; index ++)
                                                        {
                                                            
                                                            annotationNumber ++;
                                                            
                                                        }}
                                                }
                                                
                                                
                                                
                                                var count = 0;
                                                
                                                for (var page in AnnotationsArray)
                                                {
                                                var array = AnnotationsArray[page];
                                                
                                                for (var index = 0; index < array.length ; index ++)
                                                {
                                                	 
                                               
                                                if(array[index].Width<2){
                                                	
                                                	  
                                                	
                                                	  var parentWidth = $("#pageContainer1").width();
                                                      var parentHeight = $("#pageContainer1").height();
                                                     
                                                      if(!parentWidth || !parentHeight)
                                                      {
                                                    	  
                                                          parentWidth=$("#pageContainer1")[0].clientWidth;
                                                          parentHeight=$("#pageContainer1")[0].clientHeight;
                                                      }
                                                      
                                                      var xPosition;
                                                      var yPosition;
                                                      var width;
                                                      var height;
                                                      
                                                     
                                                      AnnotationsArray[page][index].ParentHeight=parentHeight;
                                                      AnnotationsArray[page][index].ParentWidth=parentWidth;
                                                          
                                                         
                                                          xPosition = AnnotationsArray[page][index].X * parentWidth ;
                                                          yPosition = AnnotationsArray[page][index].Y * parentHeight ;
                                                          AnnotationsArray[page][index].X =xPosition;
                                                          AnnotationsArray[page][index].Y=yPosition;
                                                         
                                                          
                                                          if(array[index].Type==26){
                                                        	  
                                                        	  AnnotationsArray[page][index].X =0;
                                                              AnnotationsArray[page][index].Y=0;
                                                        	  
                                                          }
                                                        
                                                          width = AnnotationsArray[page][index].Width * parentWidth ;
                                                          height = AnnotationsArray[page][index].Height * parentHeight;
                                                          AnnotationsArray[page][index].Width =width;
                                                          AnnotationsArray[page][index].Height=height;
                                                         
                                                          
                                                        
                                                
                                                
                                                }
                                                var annot=array[index];
                                                
                                                if(annot.Text && annot.Text != "")
                                                {
                                                	
                                               annot.Text = encodeURIComponent(annot.Text);
                                               
                                               //annot.Text =  escape(annot.Text);
                                           
                                               annot.Height=$("#resizable"+annot.Id).height();
                                               if($("#resizable"+annot.Id).height()==null){
                                            	   annot.Height=$("#readonly"+annot.Id).height();
                                               }
                                                }
                                               
                                                if((array[index].Type == "26" || array[index].Type === 26) )
                                                {
                                                	
                                                
                                                	
                                                	var checklc=this[lc+array[index].Page+""+array[index].UserName];
                                                	if(checklc){
                                                	array[index].HandWriting = 
this[lc+array[index].Page+""+array[index].UserName].getSnapshot();//lc.getSnapshotJSON();//JSON.stringify(lc.getSnapshot());
                                               
                                                	
                                                	
                                                	}else{
                                                		
                                                		array[index].HandWriting=JSON.parse(JSON.parse(array[index].HandWriting));
                                                		
                                                	}
                                                	}
                                                
                                             
                                                if((array[index].Type == "27" || array[index].Type === 27) && !array[index].Created )
                                                {
                                                	 var scaleValue = PDFView.pdfViewer.currentScale;
                                                	var xdiff=60/scaleValue;
                                                	var ydiff=34/scaleValue;
                                                	array[index].X=array[index].X+xdiff;
                                                	array[index].Y=array[index].Y+ydiff;
                                                	
                                                	var checklc=this[lc+array[index].Page];
                                                	if(checklc){
                                                	//array[index].HandWriting = this[lc+array[index].Page].getSnapshot();//JSON.stringify(lc.getSnapshot());
                                                	//array[index].HandWritingImageByte = this[lc+array[index].Page].getImage().toDataURL();
                                                	
                                                		var snapshott=JSON.stringify(this[lc+array[index].Page].getSnapshot());
                                                		snapshott=JSON.parse(snapshott);
                                                		array[index].Shapes=snapshott.shapes.length;
                                                	
                                                		
                                                		
                                                		
                                                		 var imageBounds = {
                                                			      x: null, y: null, width: array[index].Width, height: array[index].Height
                                                			    };
                                                		
                                 array[index].HandWritingImageByte = this[lc+array[index].Page].
                                 getImage().toDataURL();
                                                	
                                                	
                                                	
                                                	}else{
                                                		
                                                		array[index].HandWritingImageByte=array[index].HandWritingImageByte;
                                                		
                                                	}
                                                	}else{
                                                		array[index].HandWritingImageByte=array[index].HandWritingImageByte;
                                                	}
                                                
                                                
                                                if((array[index].Type == "7" || array[index].Type == "8") && !array[index].Readonly)//---NGH >> annotation is a signature
                                                {
                                                    try {
                                                        var scaleValue = PDFView.pdfViewer.currentScale;
                                                        document.getElementById("hd_HasSignatureOnSave").value = "true";
//                                                        document.getElementById("hd_SignatureWidthOnSave").value = array[index].Width*scaleValue;
//                                                        document.getElementById("hd_SignatureHeightOnSave").value = array[index].Height*scaleValue;
                                                    }
                                                    catch(ex)
                                                    {
                                                        alert("Error1 >> "+ex);
                                                    }
                                                
                                                }
                                                
                                               
                                                convertToDataURLviaCanvas(page, index, array[index], function (base64Img, annotationIndex, pageNumber) {
                                                                          
                                                                          count++;
                                                                          AnnotationsArray[pageNumber][annotationIndex].ImageByte = base64Img;
                                                                          
                                                                          if(count == annotationNumber)
                                                                          {
                                                                          //-------------------------------Annotations
                                                                        	 
                                                                          var annotationsString = JSON.stringify(AnnotationsArray);

                                                                          document.getElementById('hd_AnnotationsArray').value = annotationsString;
                                                                          
                                                                          ////-------------------------------Save
                                                                          document.getElementById('hd_IsUnsigning').value = isUnsigning;
                                                                          var frm = document.getElementById('form1');
                                                                       
                                                                          if (frm) {
                                                                        	  
//                                                                          frm.submit();
                                                                        	  
                                                                        	  sendSaveRequestforAnnotations(annotationsString);
                                                                        	     
                                                                        	  
                                                                          }
                                                                          }
                                                                          }, 'image/png');
                                                
                                                }
                                                }
                                               return annotationNumber;
                                                }
                                                
                                                function GeneratePagesArray() {
                                                //-------------------------------Pages
                                                var realPagesCount = PDFViewerApplication.pagesCount;//number of pages in pdf file
                                                var pagesDictionary = {};
                                                
                                                //-------------------------------------index zero
                                                //-------get pages added before all real pdf pages
                                                var pagesIndexes = jQuery.grep(AddedPagesDictionary.pagesIndexes, function (a) {
                                                                               return (a > 0 && a < 1);
                                                                               });
                                                var newPagesArray = new Array();
                                                $(pagesIndexes).each(function (i) {
                                                                     var pageIndex = this;
                                                                     var pageDiv = AddedPagesDictionary.pagesById[pageIndex];
                                                                     var pageImagePath = $(pageDiv).find('img').attr('src');
                                                                     
                                                                     newPagesArray.push({ 'index': pageIndex, 'imagePath': pageImagePath });
                                                                     });
                                                pagesDictionary[0] = { 'IsOriginal': false, 'IsDeleted': false, 'IsReplaced': false, 'ReplacementPath': "", 'NewPagesUnder': 
newPagesArray };
                                                //-------------------------------------other pages
                                                for (var index = 1 ; index <= realPagesCount ; index++) {
                                                var realPageData = PageContentDictionary[index];
                                                if (realPageData) {//the page has been loaded before save button mousedown
                                                //--------------------------if page is replaced
                                                var replacementPath = "";
                                                if (realPageData.IsReplaced) {
                                                replacementPath = realPageData.ReplacementImageName;
                                                }
                                                //-------get pages added after 'index' immediately
                                                var pagesIndexes = jQuery.grep(AddedPagesDictionary.pagesIndexes, function (a) {
                                                                               return (a > index && a < (index + 1));
                                                                               });
                                                var newPagesArray = new Array();
                                                $(pagesIndexes).each(function (i) {
                                                                     var pageIndex = this;
                                                                     var pageDiv = AddedPagesDictionary.pagesById[pageIndex];
                                                                     var pageImagePath = $(pageDiv).find('img').attr('src');
                                                                     
                                                                     newPagesArray.push({ 'index': pageIndex, 'imagePath': pageImagePath, 'IsRotated': pageDiv.IsRotated, });
                                                                     });
                                                pagesDictionary[index] = { 'IsOriginal': realPageData.IsOriginal, 'IsDeleted': realPageData.IsDeleted, 'IsReplaced': 
realPageData.IsReplaced, 'IsRotated': realPageData.IsRotated, 'ReplacementPath': replacementPath, 'RotationDegrees': 
realPageData.RotationDegrees, 'NewPagesUnder': newPagesArray };
                                                }
                                                else {//the page hasn't loaded yet >> treat it as original page (not replaced or deleted)
                                                pagesDictionary[index] = { 'IsOriginal': true, 'IsDeleted': false, 'IsReplaced': false, 'ReplacementPath': "", 'IsRotated': false, 
'NewPagesUnder': new Array() };
                                                }
                                                //---------//
                                                }
                                                var PagesString = JSON.stringify(pagesDictionary);
                                                document.getElementById('hd_PagesArray').value = PagesString;
                                                document.getElementById('hd_PagesOrder').value = JSON.stringify(PagesOrder);
                                                }
                                                
                                                function HideShowAllAnnotations(checkbox) {
                                                if (checkbox.checked) {
                                                $('div[id^="draggable"]').css("display", "none");
                                                }
                                                else {
                                                $('div[id^="draggable"]').css("display", "block");
                                                }
                                                }
                                                
                                                function OpenHandWritingTool() {
                                                var URL = document.getElementById("hd_BaseURL").value + "/ME.MethodDraw/method-draw/index.aspx?Action=AddVIPSignature";
                                                var height = $(window).height() / 1.2;
                                                var width = $(window).width() / 1.2;
                                                var top = ($(window).height() / 1.5 - height / 2);
                                                var left = ($(window).width() / 1.5 - width / 2);
                                                var myTool = window.open(URL, "test", "height=" + height + ",width=" + width + ",top=" + top + ",left=" + left);
                                                }
                                                
                                                function SignManually() {
                                                closeMenus();
                                                
                                                var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
                                                
                                                var signatureFolderPath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
                                                document.getElementById("hd_AnnotationIndex").value = 8;
                                                
                                                var randomNumber = Math.floor((Math.random() * 1000) + 1);
                                                var imageName = "handSignature_" + randomNumber + ".png";
                                                document.getElementById("hd_HandSignatureFileName").value = signatureFolderPath + "/" + imageName;
                                                
                                                window.location.href = "iPadApp://handSignButtonClicked?imageName=" + imageName;
                                                }
                                                
                                                function UserDidSaveHandWriting(path) {
                                                document.getElementById('hd_HandSignatureFileName').value = path;
                                                
                                                if (document.getElementById("hd_AnnotationIndex").value == 8 || document.getElementById("hd_AnnotationIndex").value == 11)//sign manually, sign all manually
                                                {
                                                var selectedThumbnailId = ($("#thumbnailView").find(".selected")[0]).id;
                                                var idPrefix = "thumbnailContainer";
                                                var pageNumber = selectedThumbnailId.substring(idPrefix.length, selectedThumbnailId.length);
                                                //===//
                                                var pageContainer = $("#pageContainer" + pageNumber);
                                                var textLayer = pageContainer[0].children[1];
                                                //===//
                                                var newSignature = AddSignatureObject(document.getElementById("hd_SignatureX").value, 
document.getElementById("hd_SignatureY").value, document.getElementById("hd_SignatureWidth").value, 
document.getElementById("hd_SignatureHeight").value, pageNumber, textLayer, AnnotationsArray);
                                                if (newSignature != null) {
                                                DrawAnnotationObject(newSignature, $(textLayer))//draw new signature
                                                }
                                                }
                                                }
                                                
                                                function SignAutomatically() {
                                                closeMenus();
                                                document.getElementById("hd_AnnotationIndex").value = 7;//automatic signature
                                                }
                                                
                                                function SignAllManually() {
                                                closeMenus();
                                                document.getElementById("hd_AnnotationIndex").value = 11;
                                                
                                                var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
                                                
                                                var signatureFolderPath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
                                                
                                                var randomNumber = Math.floor((Math.random() * 1000) + 1);
                                                var imageName = "handSignature_" + randomNumber + ".png";
                                                document.getElementById("hd_HandSignatureFileName").value = signatureFolderPath + "/" + imageName;
                                                
                                                window.location.href = "iPadApp://handSignButtonClicked?imageName=" + imageName;
                                                }
                                                
                                                function SignAllAutomatically() {
                                                closeMenus();
                                                document.getElementById("hd_AnnotationIndex").value = 12;
                                                }
                                                
                                                function SignAllPages(annotation) {
                                                //--->> get the added pages numbers
                                                var newPagesIndexesArray = AddedPagesDictionary.pagesIndexes;
                                                var realPagesCount = PDFViewerApplication.pagesCount;
                                                //--->> add the new signature annotation to all pages
                                                for (var index = 1 ; index <= realPagesCount ; index++) {
                                                if (index == annotation.Page) {
                                                continue;
                                                }
                                                var newAnnotation = JSON.parse(JSON.stringify(annotation));
                                                newAnnotation.Page = index;
                                                
                                                if (!AnnotationsArray["'" + index + "'"]) {
                                                AnnotationsArray["'" + index + "'"] = new Array();
                                                }
                                                var div = document.getElementById('pageContainer' + index);
                                                AnnotationsArray["'" + index + "'"].push(newAnnotation);
                                                DrawAnnotationObject(newAnnotation, $(div).children(".textLayer"));
                                                }
                                                for (var index = 0 ; index < newPagesIndexesArray.length ; index++) {
                                                if (newPagesIndexesArray[index] == annotation.Page) {
                                                continue;
                                                }
                                                var pageIndex = newPagesIndexesArray[index];
                                                
                                                var newAnnotation = JSON.parse(JSON.stringify(annotation));
                                                newAnnotation.Page = index;
                                                
                                                if (!AnnotationsArray["'" + pageIndex + "'"]) {
                                                AnnotationsArray["'" + pageIndex + "'"] = new Array();
                                                }
                                                var div = document.getElementById('pageContainer' + pageIndex);
                                                AnnotationsArray["'" + pageIndex + "'"].push(newAnnotation);
                                                DrawAnnotationObject(newAnnotation, $(div).children(".textLayer"));
                                                }
                                                }
                                                
                                                function UnsignAll() {
                                                closeMenus();
                                                
                                                var signatures = $('div[id^="draggable"][tabIndex=21]');
                                                $(signatures).remove();
                                                //------------------------------//
                                                var realPagesCount = PDFViewerApplication.pagesCount;//number of pages in pdf file
                                                for (var index = 1 ; index <= realPagesCount; index++) {
                                                var annotations = AnnotationsArray["'" + index + "'"];//annotations array in page of index 'index'
                                                if (annotations) {//if the page has annotations >> remove all signature annotations in the page
                                                AnnotationsArray["'" + index + "'"] = jQuery.grep(annotations, function (annotation) {
                                                                                                  return ((annotation.Type != 7 && annotation.Type != "7" && annotation.Type != 8 
&& annotation.Type != "8") || (annotation.Readonly));
                                                                                                  });
                                                }
                                                }
                                                }
                                                
                                                function AddBarcode() {
                                                document.getElementById("hd_AnnotationIndex").value = 9;//barcode
                                                }
                                                
                                                function AddHandWriting() {
                                                document.getElementById("hd_AnnotationIndex").value = 10;
                                                
                                                var automaticSignaturePath = document.getElementById("hd_AutomaticSignatureImageName").value;
                                                
                                                var signaturePath = automaticSignaturePath.substring(0, automaticSignaturePath.lastIndexOf("/") + 1);
                                                
                                                var randomNumber = Math.floor((Math.random() * 1000) + 1);
                                                var imageName = "handNote_" + randomNumber + ".png";
                                                
                                                document.getElementById("hd_HandWritingImageName").value = signaturePath + "/" + imageName;
                                                
                                                window.location.href = "iPadApp://handWriteButtonClicked?imageName=" + imageName;
                                                }
                                                
                                                function CheckCanEditPdfDocument(canEditPdfDocument) {
                                                if (canEditPdfDocument == "True") {
                                                $(".actionButton").css("display", "block");
                                                }
                                                else {
                                                $(".actionButton").css("display", "none");
                                                }
                                                }
                                                
                                                function CheckCanUnsignPdfDocument(canUnsignPdfDocument) {
                                                
                                                if (canUnsignPdfDocument == "True") {
                                                $("#unsignDocument").css("display", "block");
                                                }
                                                else {
                                                $(".unsignDocument").css("display", "none");
                                                }
                                                }
                                                //----------------NOTE
                                                
                                                function CreateNote(annotation) {
                                               
                                                var returnDiv;
                                          var pageReadOnly=$('#hd_Readonly').val();
                                                
                                                if( pageReadOnly== "true" || pageReadOnly===true)
                                                	  annotation.Readonly=true;
                                                
                                                if (!annotation.Readonly) {
                                                //create the draggable div
                                                var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, 
annotation.Width, annotation.Height, annotation.UserId,annotation.New);
                                                
                                                //create the resizable div
                                                var resizableDiv = CreateResizable(annotation);
                                                
                                                //note >> add text content
                                                $(resizableDiv).css("min-width", "10");
                                                $(resizableDiv).css("min-height", "10");
                                                //---//
                                                $(resizableDiv).find(".resizable_menu").css("background-color", "rgba(0, 128, 128, 0.15)");
                                                //---//
                                                var input = AddNote(annotation);
                                                
                                                //resize the text area when changing its content
                                                input.addEventListener('keyup', function (event) {
                                                                       
                                                                       resizableDiv.style.height = "1px";
                                                                       resizableDiv.style.height = ((1.1 * (input.scrollHeight)) + 20) + "px";
                                                                       });
                                                
                                                $(input).insertBefore($(resizableDiv).children('.resizable_menu'));
                                                draggableDiv.appendChild(resizableDiv);
                                                
                                                returnDiv = draggableDiv;
                                                }
                                                else//readonly
                                                {
                                                returnDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, 
annotation.UserId);
                                                
                                                var input = AddNote(annotation);
                                                input.readonly = "true";
                                                input.disabled = "true";
                                                $(input).css("min-width", "10");
                                                $(input).css("min-height", "10");
                                                
                                                returnDiv.appendChild(input);
                                                }
                                                
                                                return returnDiv;
                                                }
                                                
                                                function LoadNote() {
                                                document.getElementById("hd_AnnotationIndex").value = 3;//note
                                                }
                                                
                                                function AddNote(annotation) {
												var fullName= $("#ctsUserFullNameHidden").val();
                                                var input = document.createElement("TEXTAREA");
                                                input.className = "annotationNote";
                                                input.id = "annotationNote_" + annotation.Id;
                                                input.type = "text";
                                                input.autocomplete = "off";
                                                input.autocorrect = "off";
                                                input.autocapitalize = "off";
                                                input.spellcheck = "false";
                                                input.readonly = "false";
                                                //input.autofocus = 'autofocus';
                                                $(input).attr("data-l10n-id", 'input-note');
                                                $(input).css("width", "100%");
                                                $(input).css("height", "calc(100% - 24px)");
                                                $(input).css("margin-top", "24px");
                                                $(input).css("position", "absolute");
                                                $(input).css("background-color", "transparent");
                                                $(input).css("border-color", "#cbcbcb");
                                                if($( document ).width()<500){
                                                $(input).css("display", "none");
                                                }
                                         
                                               var lnggg = $("#hd_Language").val();
                                               
                                             if(lnggg == "AR" || lnggg == "ar"){
                                            	 
                                            	 $(input).css("text-align", "right");
                                            	 
                                             }else{
                                            	 
                                            	 $(input).css("text-align", "left");
                                            	 
                                             }
                                            
                                              //  $(input).css("text-align", "left");
                                                $(input).css("font-size", "15px");
                                                $(input).css("border-width", "0px");
                                                $(input).css("z-index", "200");
                                                if (annotation.Text && annotation.Text != "") {
                                                	annotation.Text=annotation.Text.replace("undefined","");
                                                input.value = annotation.Text;
                                                }
                                                $(input).css("overflow", "hidden");
                                                $(input).css("resize", "none");
                                                
                                                $(input).on('blur', function (e) {
                                                            var text = input.value;
                                                            if (text == "")//---NGH >> user did remove focus and text note is empty >> remove note
                                                            {
                                                            //remove the annotation object from AnnotationsArray
                                                            var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                                                            var annotationIndex = pageAnnotations.indexOf(annotation);
                                                            AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                                                            
                                                            $(this).parent().parent().remove();
                                                            }
                                                            else {
                                                            	if(!text.includes(fullName)){
                                                            annotation.Text =text+'\n'+ fullName;
                                                            	}
                                                            }
                                                            });
                                                
                                                return input;
                                                }
                                                
                                                //---------------CIRCLE
                                                
                                                function LoadCircle() {
                                                document.getElementById("hd_AnnotationIndex").value = 4;//circle
                                                }
                                                
                                                //----------------RECTANGLE, HIGHLIGHT
                                                
                                                function CreateRectangle(annotation, isHighlight) {
                                                
                                                var returnDiv;
                                                
                                                if (!annotation.Readonly) {
                                                var disabled = false;
                                                
                                                //create the draggable div
                                                var draggableDiv = CreateDraggable(annotation.Readonly, annotation.Id, annotation.Page, annotation.X, annotation.Y, 
annotation.Width, annotation.Height, annotation.UserId,annotation.New);
                                                
                                                //create the resizable div
                                                var resizableDiv = CreateResizable(annotation);
                                                
                                                if (isHighlight) {
                                                //highlight >> yellow background & transparent
                                                $(resizableDiv).css("background-color", "yellow");
                                                $(resizableDiv).css("opacity", 0.8);
                                                $(resizableDiv).css("min-width", "10");
                                                $(resizableDiv).css("min-height", "10");
                                                }
                                                else {
                                                //rectangle >> red background & opaque
                                                $(resizableDiv).css("background-color", "#b11a14");
                                                $(resizableDiv).css("opacity", 1.0);
                                                $(resizableDiv).css("min-width", "10");
                                                $(resizableDiv).css("min-height", "10");
                                                }
                                                
                                                draggableDiv.appendChild(resizableDiv);
                                                returnDiv = draggableDiv;
                                                }
                                                else//readonly
                                                {
                                                returnDiv = CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, 
annotation.UserId);
                                                
                                                if (isHighlight) {
                                                //highlight >> yellow background & transparent
                                                $(returnDiv).css("background-color", "yellow");
                                                $(returnDiv).css("opacity", 0.8);
                                                $(returnDiv).css("min-width", "10");
                                                $(returnDiv).css("min-height", "10");
                                                }
                                                else {
                                                //rectangle >> red background & opaque
                                                $(returnDiv).css("background-color", "#b11a14");
                                                $(returnDiv).css("opacity", 1.0);
                                                $(returnDiv).css("min-width", "10");
                                                $(returnDiv).css("min-height", "10");
                                                }
                                                }
                                                
                                                return returnDiv;
                                                }
                                                
                                                function LoadRectangle() {
                                                document.getElementById("hd_AnnotationIndex").value = 5;//rectangle
                                                }
                                                
                                                function LoadHighlight() {
                                                document.getElementById("hd_AnnotationIndex").value = 2;//highlight
                                                	
                                                
                                                
                                                }
                                                
                                                //----------------UNSIGN DOCUMENT
                                                
                                                function UnsignDocument() {
                                                //window.parent.ShowConfirmation("", "هل أنت متأكد أنك تريد إلغاء التوقيع؟", "document.getElementById('" + window.frameElement.id + "').contentWindow.UserDidConfirmUnsig()", '');
                                                UserDidConfirmUnsign();
                                                //alert("Unsign feature not yet implemented");
                                                }
                                                
                                                function UserDidConfirmUnsign() {
                                                
                                                var filteredAnnotations = {};
                                                
                                                //---NGH >> remove all user's signatures
                                                for (var page in AnnotationsArray) {
                                                var array = AnnotationsArray[page];
                                                for (var index = 0; index < array.length ; index++) {
                                                if ((array[index].Type !== 7 && array[index].Type !== "7" && array[index].Type !== 8 && array[index].Type !== "8") || 
array[index].UserId !== document.getElementById("hd_ContactId").value) {//---NGH >> if not signature or not users's signature >> add it to filteredAnnotations
                                                if (!filteredAnnotations[page]) {
                                                filteredAnnotations[page] = new Array();
                                                }
                                                filteredAnnotations[page].push(array[index]);
                                                }
                                                }
                                                }
                                                
                                                var annotationsString = JSON.stringify(filteredAnnotations);
                                                document.getElementById('hd_AnnotationsArray').value = annotationsString;
                                                
                                                //---NGH >> save
                                                GeneratePagesArray();
                                                
                                                //-------------------------------Save
                                                //document.getElementById('hd_ReloadType').value = "2";
                                                document.getElementById('hd_IsUnsigning').value = "true";
                                                //document.getElementById('btn_SaveAnnotations').mousedown();
                                                var frm = document.getElementById('form1');
                                                if (frm) {
                                             //   frm.submit();
                                                }
                                                }
                                                
                                                
                                                function sendSaveRequestforAnnotations(annotationsString){
                                                	  if(document.getElementById("hd_Readonly").value == "false"){
                                                			var isSignatureExist = false;
                                                			var isapproveButtonHidden= $("#approveButton").is(":hidden");
                                                			var isSTCSignatureExist = false;
															var isBarcodeExist=false;
                                                			
                                                			for(var i in AnnotationsArray)
                                    						{
                                    							for(var j in AnnotationsArray[i])
                                    							{
                                    								debugger;
																	
																	if (AnnotationsArray[i][j].ImageName.includes('Baercoedeiemeage'))
																		 {
																			isBarcodeExist=true	;														    // do something
																		}
																	
                                    							
                                    								if(AnnotationsArray[i][j].Type == 111)
                                    								{
                                    									isSTCSignatureExist = true;
                                    									break;
                                    								}
																	
																	
                                    							}
                                    						}
                                                			debugger;
                                                			
                                                			if(isSTCSignatureExist){
	debugger;
																	if(isBarcodeExist==true){
                                                				document.getElementById("btn_SaveChanges").disabled=false;
																var fd = new FormData(document.getElementById("form1"));
                                                          	     var jsonn={};
                                                          	     jsonn.DocumentAnnotationsString=annotationsString;
                                                          	     jsonn.CsdocId=$('#itemIdHidden').val();
								     							 jsonn.nodeId=$("#hd_nodeId").val();
                                                          	     jsonn.Token=$("#UserToken").val();
																 jsonn.isSTCSignatureExist="true";	 		
                                                          	     //Scale
                                                          	  jsonn.scale = PDFView.pdfViewer.currentScale;
                                                          	  $("body").addClass("loading");
                                                             $('.abcmodal').fadeIn(100);
                                                             $('.overlay').fadeIn(100);
                                                          	     var actionnn=$( '#form1' ).attr( 'action' );
                                                          	    actionnn='EctsPDFC?C=SaveAnnotations';
                                                                   $.ajax({
                                                                       type: "POST",
                                                                       url: actionnn,
                                                                       data:{ "jsonString":JSON.stringify(jsonn)
                                                                       	},
                                                                       cache: false,
                                                                       beforeSend: function(){
                                                                       },
                                                                       success: function(data){
                                                                       	data=JSON.parse(data);
//                                                                               location.reload();
                                                                               $("body").removeClass("loading");
                                                                               $('.abcmodal').fadeOut(500);
                                                                               $('.overlay').fadeOut(500);
                                                                               var itsID = data.DKEY;//document.getElementById("itemId").value;//CSDOC
                                                                               var attachId = document.getElementById("AttachmentId").value;//CTS_ATTACHMENTS
                                                                            //   localStorage.setItem('drawing', JSON.stringify(lc.getSnapshot()));
                                                                             //  window.parent.openAnnotViewer(itsID ,attachId );
                                                                            //   PDFViewerApplication.pdfViewer.currentPageNumberpdfDocument.numPages
                                                                        //       openAnnotViewer(itsID ,attachId,"");
                                                                               var oldCsdocId=$('#itemIdHidden').val();
                                                                              if(oldCsdocId!=itsID)
                                                                           	   window.parent.GetAttachments();
                                                                       },
                                                                       error: function(XMLHttpRequest, textStatus, errorThrown) {
                                                                       	  console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                                                                       	Alert("Action: "+actionnn +" Error: "+textStatus + "  errorThrown: "+errorThrown);
                                                                       }
                                                                   });
																}
                                                				saveAnnotCount = 0;
                                                				sayenEmailCheck(annotationsString);
                                    					
                                                				
                                                			}else{
                                                			
                                    						for(var i in AnnotationsArray)
                                    						{
                                    							for(var j in AnnotationsArray[i])
                                    							{
                                    								if(AnnotationsArray[i][j].SignType && AnnotationsArray[i][j].SignType == 'signature')
                                    								{
                                    									isSignatureExist = true;
                                    									break;
                                    								}
                                    							}
                                    						}
                                    						
                                    						if(isSignatureExist && !isapproveButtonHidden)
                                    						{
                                    							swal({
                                    								  title: resources_alsoWanttoApprove,
//                                    								  text: resources_approveDocumentConfirmText,
                                    								  showCancelButton: true,
                                    								  confirmButtonText: resources_Yes,
                                    								  cancelButtonText: resources_No,
                                    								  closeOnConfirm: false,
                                    								  closeOnCancel: false
                                    								},
                                    								function(isConfirm) {
                                    									
                                    								  if (isConfirm) {
                                    									  
                                    									  var fd = new FormData(document.getElementById("form1"));
                                                                    	     var jsonn={};
                                                                    	     jsonn.DocumentAnnotationsString=annotationsString;
                                                                    	     jsonn.CsdocId=$('#itemIdHidden').val();
									     									 jsonn.nodeId=$("#hd_nodeId").val();
                                                                    	     jsonn.Token=$("#UserToken").val();
																			jsonn.isSTCSignatureExist="false";
                                                                    	     //Scale
                                                                    	  jsonn.scale = PDFView.pdfViewer.currentScale;
                                                                    	  $("body").addClass("loading");
                                                                       $('.abcmodal').fadeIn(100);
                                                                       $('.overlay').fadeIn(100);
                                                                    	     var actionnn=$( '#form1' ).attr( 'action' );
                                                                    	    actionnn='EctsPDFC?C=SaveAnnotations';
                                                                             $.ajax({
                                                                                 type: "POST",
                                                                                 url: actionnn,
                                                                                 data:{ "jsonString":JSON.stringify(jsonn)
                                                                                 	},
                                                                                 cache: false,
                                                                                 beforeSend: function(){
                                                                                 },
                                                                                 success: function(data){
                                                                                 	data=JSON.parse(data);
//                                                                                        
                                                                                         var itsID = data.DKEY;//document.getElementById("itemId").value;//CSDOC
                                                                                         var attachId = document.getElementById("AttachmentId").value;//CTS_ATTACHMENTS


                                                                  					  	var request = {};
                                                                  						request.folderId     = $("#folderIdHidden").val();
                                                                  						request.transferId   = $("#transferIdHidden").val();
                                                                  						request.userId       = $("#ctsUserId").val();
                                                                  						request.attachmentId = $("#attachmentIdHidden").val();
                                                                  						request.itemId       = data.DKEY;
                                                                  						request.language     = $("#hd_Language").val();
                                                                  						request.usercode     = $("#UserToken").val();
                                                                                 
                                                                 						$.ajax({
                                                            								url : "EctsPDFC?C=ApproveDocument",
                                                            								type : "POST",
                                                            								data: {"data" : JSON.stringify(request) },
                                                            								async: false,
                                                            								processData: true,

                                                            								success : function(data) {
                                                            									 $("body").removeClass("loading");
                                                            	                                  $('.abcmodal').fadeOut(500);
                                                            	                                  $('.overlay').fadeOut(500);
                                                            									if(data.Status == 'Success')
                                                            									{
                                                            					                    var documentId = data.newDocId;
                                                            					                    var transferId = data.newTransferId;
                                                            					                    
                                                            					                    $(window.top.document).find("#iframe_container")[0].src = "ShowPageGrid?Template=apps/ects/templates/Grid/Grid.html&UseFM=yes&nodeId=30215&NodeId=30215&JSADDON=apps/ctsc/scripts/correspondence_Addon.js";
                                                            									}
                                                            									else
                                                            									{
                                                            										Alert(data.Message);
                                                            									}
                                                            								},
                                                            								error : function(XMLHttpRequest,
                                                            										textStatus, errorThrown) {
                                                            									 $("body").removeClass("loading");
                                                            	                                  $('.abcmodal').fadeOut(500);
                                                            	                                  $('.overlay').fadeOut(500);
                                                            								}
                                                            							});
                                                                                 
                                                                                 
                                                                                 
                                                                                 },
                                                                                 error: function(XMLHttpRequest, textStatus, errorThrown) {
                                                                                 	  console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                                                                                 	Alert("Action: "+actionnn +" Error: "+textStatus + "  errorThrown: "+errorThrown);
                                                                                 }
                                                                             });
                                    								 
                                    								  
                                    								  
                                    								  
                                    								  
                                    								  
                                    								  
                                    								  
                                    								  
                                    								  }
                                    								  else
                                    								  {
	debugger;
                                    									  var fd = new FormData(document.getElementById("form1"));
                                                                    	     var jsonn={};
                                                                    	     jsonn.DocumentAnnotationsString=annotationsString;
                                                                    	     jsonn.CsdocId=$('#itemIdHidden').val();
                                                                    	     jsonn.Token=$("#UserToken").val();
																			 jsonn.nodeId=$("#hd_nodeId").val();
																			jsonn.isSTCSignatureExist="false";
                                                                    	     //Scale
                                                                    	  jsonn.scale = PDFView.pdfViewer.currentScale;
                                                                    	  $("body").addClass("loading");
                                                                       $('.abcmodal').fadeIn(100);
                                                                       $('.overlay').fadeIn(100);
                                                                    	     var actionnn=$( '#form1' ).attr( 'action' );
                                                                    	    actionnn='EctsPDFC?C=SaveAnnotations';
                                                                             $.ajax({
                                                                                 type: "POST",
                                                                                 url: actionnn,
                                                                                 data:{ "jsonString":JSON.stringify(jsonn)
                                                                                 	},
                                                                                 cache: false,
                                                                                 beforeSend: function(){
                                                                                 },
                                                                                 success: function(data){
                                                                                 	data=JSON.parse(data);
//                                                                                         location.reload();
                                                                                         $("body").removeClass("loading");
                                                                                         $('.abcmodal').fadeOut(500);
                                                                                         $('.overlay').fadeOut(500);
                                                                                         var itsID = data.DKEY;//document.getElementById("itemId").value;//CSDOC
                                                                                         var attachId = document.getElementById("AttachmentId").value;//CTS_ATTACHMENTS
                                                                                      //   localStorage.setItem('drawing', JSON.stringify(lc.getSnapshot()));
                                                                                       //  window.parent.openAnnotViewer(itsID ,attachId );
                                                                                      //   PDFViewerApplication.pdfViewer.currentPageNumberpdfDocument.numPages
                                                                                         openAnnotViewer(itsID ,attachId,"");
                                                                                         var oldCsdocId=$('#itemIdHidden').val();
                                                                                        if(oldCsdocId!=itsID)
                                                                                     	   window.parent.GetAttachments();
                                                                                 },
                                                                                 error: function(XMLHttpRequest, textStatus, errorThrown) {
                                                                                 	  console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                                                                                 	Alert("Action: "+actionnn +" Error: "+textStatus + "  errorThrown: "+errorThrown);
                                                                                 }
                                                                             });
                                    								  
                                    								  }
                                    								});
                                    							
                                    							
                                    						}else{
                                    							
                                    							
                                    							var fd = new FormData(document.getElementById("form1"));
                                                          	     var jsonn={};
                                                          	     jsonn.DocumentAnnotationsString=annotationsString;
                                                          	     jsonn.CsdocId=$('#itemIdHidden').val();
								     							 jsonn.nodeId=$("#hd_nodeId").val();
                                                          	     jsonn.Token=$("#UserToken").val();
																 jsonn.isSTCSignatureExist="false";
                                                          	     //Scale
                                                          	  jsonn.scale = PDFView.pdfViewer.currentScale;
                                                          	  $("body").addClass("loading");
                                                             $('.abcmodal').fadeIn(100);
                                                             $('.overlay').fadeIn(100);
                                                          	     var actionnn=$( '#form1' ).attr( 'action' );
                                                          	    actionnn='EctsPDFC?C=SaveAnnotations';
                                                                   $.ajax({
                                                                       type: "POST",
                                                                       url: actionnn,
                                                                       data:{ "jsonString":JSON.stringify(jsonn)
                                                                       	},
                                                                       cache: false,
                                                                       beforeSend: function(){
                                                                       },
                                                                       success: function(data){
                                                                       	data=JSON.parse(data);
//                                                                               location.reload();
                                                                               $("body").removeClass("loading");
                                                                               $('.abcmodal').fadeOut(500);
                                                                               $('.overlay').fadeOut(500);
                                                                               var itsID = data.DKEY;//document.getElementById("itemId").value;//CSDOC
                                                                               var attachId = document.getElementById("AttachmentId").value;//CTS_ATTACHMENTS
                                                                            //   localStorage.setItem('drawing', JSON.stringify(lc.getSnapshot()));
                                                                             //  window.parent.openAnnotViewer(itsID ,attachId );
                                                                            //   PDFViewerApplication.pdfViewer.currentPageNumberpdfDocument.numPages
                                                                               openAnnotViewer(itsID ,attachId,"");
                                                                               var oldCsdocId=$('#itemIdHidden').val();
                                                                              if(oldCsdocId!=itsID)
                                                                           	   window.parent.GetAttachments();
                                                                       },
                                                                       error: function(XMLHttpRequest, textStatus, errorThrown) {
                                                                       	  console.log("Status: " + textStatus); console.log("Error: " + errorThrown);
                                                                       	Alert("Action: "+actionnn +" Error: "+textStatus + "  errorThrown: "+errorThrown);
                                                                       }
                                                                   });
                                    							
                                    							
                                    							
                                    							
                                    							
                                    							
                                    							
                                    							
                                    						}
                                                	  }
                                                	  }else{
                                                		  Alert(resources_NoPermissionToEditAttachment);
                                                	  }
                                                }
                                                
                                                function LoadNewHandWriting() {
                                                    document.getElementById("hd_AnnotationIndex").value = 26;//New Hand Writing
                                                    }
                                                
                                                
                                                function CreateHandwritingnew(annotation) {
                                                    
                                                    var returnDiv;
                                                   
                                                    var scaleValue = PDFView.pdfViewer.currentScale;
                                                    
                                                    var readonlyDiv = document.createElement('DIV');
                                                    readonlyDiv.tabIndex = annotation.Page;
                                                    readonlyDiv.id = "handwritingMainDiv" + annotation.Page+""+annotation.UserName;
                                                    readonlyDiv.userId = annotation.UserId;
                                                    readonlyDiv.className = "fs-container";
                                                    $(readonlyDiv).css("position", "absolute");
                                                    
                                                    $(readonlyDiv).css("width", (annotation.Width * scaleValue) + "px");
                                                    $(readonlyDiv).css("height", (annotation.Height * scaleValue) + "px");
                                                    $(readonlyDiv).css("left", (annotation.X * scaleValue) + "px");
                                                    $(readonlyDiv).css("top", (annotation.Y * scaleValue) + "px");
                                                    $(readonlyDiv).css("background-color", "transparent");
                                                    $(readonlyDiv).css("border", "0px solid");
                                                    $(readonlyDiv).css("white-space", "normal");
                                                    
                                                 //   CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation.UserId);
                                                   
                                                    var divdo = document.createElement('DIV');
                                                    divdo.id = "lc"+annotation.Page+""+annotation.UserName;// + idCount;
                                                 //   divdo.className = "literally";
                                                    readonlyDiv.appendChild(divdo);
                                                
                                                    
                                                    
                                                    return readonlyDiv;
                                                    }
                                                
                                                
                                                
                                                
                                                function CallDrawMethod(annotation){
                                                	 var scaleValue = PDFView.pdfViewer.currentScale;
                                                	 var snapshott=null;
                                                	 if(annotation.HandWriting && annotation.HandWriting!="" ){
                                                		 
                                                		 snapshott=JSON.parse(JSON.parse(annotation.HandWriting));
                                                		 
                                                		 
                                                	 }
                                                	 
                                                		
                                                		var MyTool = function(lc) {  // take lc as constructor arg
                                                			  var self = this;

                                                			  return {
                                                			    usesSimpleAPI: false,  // DO NOT FORGET THIS!!!
                                                			    name: 'Delete',
                                                    		    iconName: 'delete',
                                                			    strokeWidth: lc.opts.defaultStrokeWidth,
                                                			    optionsStyle: 'stroke-width',

                                                			    didBecomeActive: function(lc) {
                                                			
                                                			      var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                                                                  var annotationIndex = pageAnnotations.indexOf(annotation);
                                                                  AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                                                                  var checklcexists=this[lc+annotation.Page+""+annotation.UserName];
                                                              	if(checklcexists){
                                                                  
                                                              		checklcexists.teardown();
                                                              		checklcexists = null;
                                                              	}
                                                			    },

                                                			    willBecomeInactive: function(lc) {
                                                			      // call all the unsubscribe functions
                                                			    //  self.unsubscribeFuncs.map(function(f) { f() });
                                                			    }
                                                			  }
                                                			};
	
                                                		 var toolbarPositionn='top';
                                                       	 var toolss= [
                                                                   	  LC.tools.Pencil,
                                                                   	  LC.tools.Eraser,
                                                                   	  MyTool
                                                                   	 
                                                                   	];
                                                       	 
                                                       	if(annotation.Readonly){
                                                       	toolss=[LC.tools.Eyedropper];
                                                       	toolbarPositionn='hidden';
                                                       	}
                                                       	 
                                                		
                                                	
                                                	 var ES_CONTEXT = $("#ES_CONTEXT").val();
                                                	 this[lc+annotation.Page+""+annotation.UserName] = 
LC.init(document.getElementById("lc"+annotation.Page+""+annotation.UserName), {
                                                	        imageURLPrefix: ES_CONTEXT+'/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images',
                                                	        snapshot:snapshott ,//JSON.parse(localStorage.getItem('drawing')),//JSON.parse(annotation.HandWriting),
                                                	        toolbarPosition: toolbarPositionn,
                                                	        tools:toolss,
                                                	        defaultStrokeWidth: 2,
                                                	        strokeWidths: [1, 2, 3, 5, 30]
                                                	      });
                                                	 
                                                	
                                                	
                                                	 
                                              
                                                	 $('.literally').css("width", (annotation.Width * scaleValue) + "px");
                                                     $('.literally').css("height", (annotation.Height * scaleValue) + "px");
                                                     $('.literally').css("z-index", 95);
//                                                     lc.setImageSize(null, 800);
                                                     this[lc+annotation.Page+""+annotation.UserName].respondToSizeChange();
                                                	
                                                }
                                                
                                                
                                                
                                               
/*SCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC
cc*/
                                                function LoadNewHandWriting2() {
                                                    document.getElementById("hd_AnnotationIndex").value = 27;//New Hand Writing
                                                    }
                                                
                                                
                                                function CreateHandwritingnew2(annotation) {
                                                    
                                                    var returnDiv;
                                                    
                                                    
                                                    
                                                    //create the resizable div
                                                 //   var resizableDiv = CreateResizable(annotation);
                                                    
                                          
                                                    
                                                  
                                                    var scaleValue = PDFView.pdfViewer.currentScale;
                                                    
                                                    var readonlyDiv = document.createElement('DIV');
                                                    readonlyDiv.tabIndex = annotation.Page;
                                                    readonlyDiv.id = "handwritingMainDiv" + annotation.Page;
                                                    readonlyDiv.userId = annotation.UserId;
                                                    readonlyDiv.className = "fs-container";
                                                    $(readonlyDiv).css("position", "absolute");
                                                    var widhthh=281/scaleValue;
                                                    $(readonlyDiv).css("width", (widhthh * scaleValue) + "px");
                                                    $(readonlyDiv).css("height", (annotation.Height * scaleValue) + "px");
                                                    $(readonlyDiv).css("left", (annotation.X * scaleValue) + "px");
                                                    $(readonlyDiv).css("top", (annotation.Y * scaleValue) + "px");
                                                    $(readonlyDiv).css("background-color", "transparent");
                                                    $(readonlyDiv).css("border", "0px solid");
                                                    $(readonlyDiv).css("white-space", "normal");
                                                    
                                                 //   CreateReadonly(annotation.Id, annotation.Page, annotation.X, annotation.Y, annotation.Width, annotation.Height, annotation UserId);
                                                   
                                                    var divdo = document.createElement('DIV');
                                                    divdo.id = "lc"+annotation.Page;// + idCount;
                                                 //   divdo.className = "literally";
                                                    readonlyDiv.appendChild(divdo);
                                                    
                                                    
                                                 //   $(readonlyDiv).insertBefore($(resizableDiv).children('.resizable_menu'));
                                                  
                                                    
                                                  
                                                    
                                                    
                                                    return readonlyDiv;
                                                    }

                                                
                                              
                                         
                                                
                                                /*cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc*/
                                                function CallDrawMethod2(annotation){
                                               	 var scaleValue = PDFView.pdfViewer.currentScale;
                                               	 var snapshott=null;
                                               	 if(annotation.HandWriting && annotation.HandWriting!="" ){
                                               		 
                                               		 snapshott=JSON.parse(JSON.parse(annotation.HandWriting));
                                               		 
                                               		 
                                               	 }
                                               	 
                                               		
                                               		var MyTool = function(lc) {  // take lc as constructor arg
                                               			  var self = this;

                                               			  return {
                                               			    usesSimpleAPI: false,  // DO NOT FORGET THIS!!!
                                               			    name: 'Delete',
                                                   		    iconName: 'delete',
                                               			    strokeWidth: lc.opts.defaultStrokeWidth,
                                               			    optionsStyle: 'stroke-width',

                                               			    didBecomeActive: function(lc) {
                                               			    	deleteliterraly(annotation);
                                               			      
                                               			    },

                                               			    willBecomeInactive: function(lc) {
                                               			      // call all the unsubscribe functions
                                               			    //  self.unsubscribeFuncs.map(function(f) { f() });
                                               			    }
                                               			  }
                                               			};
	
                                               		 var toolbarPositionn='top';
                                                      	 var toolss= [
                                                                  	  LC.tools.Pencil,
                                                                  	  LC.tools.Eraser,
                                                                  	  MyTool
                                                                  	 
                                                                  	];
                                                      	 
                                                      	if(annotation.Readonly ){
                                                      	toolss=[LC.tools.Eyedropper];
                                                      	toolbarPositionn='hidden';
                                                      	}
                                                      	 
                                                      	 var imageSize = {width: 247, height: 315};

                                                     
                                               	
                                               	 var ES_CONTEXT = $("#ES_CONTEXT").val();
                                               	 this[lc+annotation.Page] = LC.init(document.getElementById("lc"+annotation.Page), {
                                               	        imageURLPrefix: ES_CONTEXT+'/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images',
                                               	        snapshot:snapshott ,//JSON.parse(localStorage.getItem('drawing')),//JSON.parse(annotation.HandWriting),
                                               	        toolbarPosition: toolbarPositionn,
                                               	        tools:toolss,
                                               	     backgroundColor: 'transparent', 
                                               	        imageSize: imageSize,
                                               	        defaultStrokeWidth: 2,
                                               	        strokeWidths: [1, 2, 3, 5, 30]
                                               	      });
                                               	 
                                               	
                                            //   	lc.setImageSize(0, 500); //Infinite width, but fixed height

                                           //    	this[lc+annotation.Page].respondToSizeChange();
                                               	 
                                             
                                               	// $('.literally').css("width", (annotation.Width * scaleValue) + "px");
                                               //     $('.literally').css("height", (annotation.Height * scaleValue) + "px");
                                                  //  $('.literally').css("z-index", 500);
//                                                    lc.setImageSize(null, 800);
                                                  //  this[lc+annotation.Page].respondToSizeChange();
                                                    
                                                    
                                                    $('#'+lc+annotation.Page).find('.lc-options').addClass('lc-handle');
                                                    $('#'+lc+annotation.Page).find('.lc-picker').addClass('lc-handle');
                                                    $('#'+lc+annotation.Page).find('.literally').css("z-index", 95);
                                                    $('#'+lc+annotation.Page).find('.lc-zoom').css("display", 'none');
                                                    $("#handwritingMainDiv"+annotation.Page).css("width", '282px');
                                                    $("#handwritingMainDiv"+annotation.Page).css("height", '300px');
                                                   
                                                  //  $('#'+lc+annotation.Page).find('.lc-clear').css("background-image", 'url(/es/apps/ects/pdfjs/web/literallyconvas/_assets/lc-images/undo.png)');
                                                }
                                          
                                                function deleteliterraly(annotation){
                                                	
                                                	var pageAnnotations = AnnotationsArray["'" + annotation.Page + "'"];
                                                    var annotationIndex = pageAnnotations.indexOf(annotation);
                                                    AnnotationsArray["'" + annotation.Page + "'"].splice(annotationIndex, 1);
                                                    var checklcexists=this[lc+annotation.Page];
                                                	if(checklcexists){
                                                    
                                                		this[lc+annotation.Page].teardown();
                                                		this[lc+annotation.Page] = null;
                                                	}
                                                	
                                                	$("#handwritingMainDiv"+annotation.Page).remove();
                                                }
                                               
