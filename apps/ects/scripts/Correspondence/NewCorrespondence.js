var allAttachments = [];
var sortBy = "newest";
var blockSize = "sm";
var documentCategoryId = "" ;
var sendOutGoingPermission="";

var totalDataTableRecords = "";
var parentTableNodeName = "GeneralSearchResult_NEW";
var subTableNodeName = "CTS_FOLDER_TRANSFER_INTOUT_AR";
var formData = {};
var searchFields = "";
var isSolrReady = '';
var rownNum = -1;

// {'1': "وارد الحاقي", '2': "رد على وارد", '3': "صادر الحاقي", '4': "رد على صادر", '5': "ربط معاملة داخلية", '6': "ربط بتعميم", '7': "ربط بمسودة"};

var addedDocuments = [];

//======================================
var lang;
var language = $(window.parent.document).find('#UserLanguage').val();
if(!language){
	var language = $(window.parent.parent.document).find('#UserLanguage').val();
}
if (language == 'ar' || language == 'AR') {
  lang = "ar";
}else{
  lang = "en";
	  
}
if (language == 'ar' || language == 'AR'){ 
var linkTypes = {'1': "\u0648\u0627\u0631\u062f\u0020\u0627\u0644\u062d\u0627\u0642\u064a", '2': "\u0631\u062f\u0020\u0639\u0644\u0649\u0020\u0648\u0627\u0631\u062f", '3': "\u0635\u0627\u062f\u0631\u0020\u0627\u0644\u062d\u0627\u0642\u064a", '4': "\u0631\u062f\u0020\u0639\u0644\u0649\u0020\u0635\u0627\u062f\u0631", '5': "\u0631\u0628\u0637\u0020\u0645\u0639\u0627\u0645\u0644\u0629\u0020\u062f\u0627\u062e\u0644\u064a\u0629", '6': "\u0631\u0628\u0637\u0020\u0628\u062a\u0639\u0645\u064a\u0645", '7': "\u0631\u0628\u0637\u0020\u0628\u0645\u0633\u0648\u062f\u0629"};
}else
var linkTypes = {'1': "Incoming attachment", '2': "Reply to incoming attachment", '3': "Outgoing attachment", '4': "Reply to outgoing attachment", '5': "Link internal transaction", '6': "Link to circular", '7': "Link to draft"};

//======================================

$(document).ready(function () {
	    clearForm();
		
		documentCategoryId = $("#documentCategoryId").val();
		sendOutGoingPermission=$("#sendOutGoingPermission").val();
		var editMode = $("#editMode").val();
		var category = $("#category").val();
		if(category == "Circular" || category == "Decision"){
			$("#showPersons").hide();
		}
		
		$('[contenteditable]').on('paste', function(e) {
		    e.preventDefault();
		    var text = '';
		    if (e.clipboardData || e.originalEvent.clipboardData) {
		      text = (e.originalEvent || e).clipboardData.getData('text/plain');
		    } else if (window.clipboardData) {
		      text = window.clipboardData.getData('Text');
		    }
		    if (document.queryCommandSupported('insertText')) {
		      document.execCommand('insertText', false, text);
		    } else {
		      document.execCommand('paste', false, text);
		    }
		});

        /**** STEPS ****************************/
        /*===MUST BE ON TOP OF JQUERY SCRIPT===*/
        $("#form_steps").steps({
            bodyTag: "fieldset",
            transitionEffect: "fade",
            enableFinishButton: !editMode && !($("#category").val() == 'Outgoing' && sendOutGoingPermission=="true") ,
            onStepChanging: function (event, currentIndex, newIndex) {
	debugger;
				//  when going backward
				if(newIndex == 0) {
					$("#clearFormBtn").show();
					$("#saveDocumentBtn").show();
					$("#directTransferBtn").hide();
					$("#sendWorkflowBtn").hide();
					if(documentCategoryId !=""){
						$("#createLetterBtn").show();
					}
					$('#box_wizard').addClass("col-lg-8").removeClass("col-lg-12");
	                $('#box_viewer').show('slow');
					$("#printBarcodeBtn").show();
					$("#form_steps ul[role='menu'] a[href='#next']").show();
					$("#FOLDER_DUEDATE").val($("#folderDuedate").val());
					

				}
				else if(newIndex == 1) {
				
					
					if($("#category").val() == 'Outgoing'  && sendOutGoingPermission=="true" )
					{
						$("#directTransferBtn").show();
					}
					
					$('#box_wizard').addClass("col-lg-8").removeClass("col-lg-12");
	                $('#box_viewer').show('slow');
	                
					if($("#category").val() == 'Circular'){
						//$("#circularTransferToBranch").show();
						$("#circularTransferToAllBranches").show();
					}
					
					if($("#category").val() == 'Decision'){
						
						$("#decisionTransferToAllBranches").show();
					}
					$("#printBarcodeBtn").show();
				}
				
                // Always allow going backward even if the current step contains invalid fields!
                if (currentIndex > newIndex) {
                    return true;
                }

                var form = $(this);

                // Clean up if user went backward before
                if (currentIndex < newIndex)
                {
                    // To remove error styles
                    $(".body:eq(" + newIndex + ") label.error", form).remove();
                    $(".body:eq(" + newIndex + ") .error", form).removeClass("error");
                }
                
				if(newIndex == 2)
				{
					
					var remarks = $("#REMARK").val();
					
				
					if(allAttachments.length == 0 && remarks.length == 0  && (($("#DocumentIdHidden").val()>=200297 && $("#DocumentIdHidden").val()<=242175) 
							|| (category == "Incoming" || category == "Outgoing") )){
						$('#box_wizard').addClass("col-lg-12").removeClass("col-lg-8");
	                	$('#box_viewer').hide();
						$("#printBarcodeBtn").hide();
					}else if (allAttachments.length != 0 || remarks.length > 0) {
						
						$('#box_wizard').addClass("col-lg-12").removeClass("col-lg-8");
	              		$('#box_viewer').hide();
						$("#printBarcodeBtn").hide();
					} else
					
					{
						
						$('#box_wizard').addClass("col-lg-8").removeClass("col-lg-12");
	                $('#box_viewer').show();
					}
					
				} else {
					$('#box_wizard').addClass("col-lg-8").removeClass("col-lg-12");
	                $('#box_viewer').show();
				}

                // Disable validation on fields that are disabled or hidden.
                form.validate().settings.ignore = ":disabled,:hidden";
                
                // Start validation; Prevent going forward if false
                var isValid = form.valid();
                if(isValid)
                {
                	
    				if(editMode && editMode == 'true') {
    					if(newIndex == 1) {
    						$("#form_steps ul[role='menu'] a[href='#next']").hide();
    					}
    					else {
    						$("#form_steps ul[role='menu'] a[href='#next']").show();
    					}
    				}

					if(newIndex != 0) {
						$("#clearFormBtn").hide();
						$("#saveDocumentBtn").hide();
						$("#createLetterBtn").hide();
					}
					
					if(newIndex == 2 || ( editMode && !($("#category").val() == 'Outgoing' && sendOutGoingPermission=="true" )) )
					{
						$("#directTransferBtn").hide();
					}
				
                	if(currentIndex == 0)
                	{
                		var canStep = saveDocument();
						if(!canStep)
							return false;
                	}
                	
                	if(newIndex == 1) {
                		if(allAttachments.length == 0) {
							loadAttachments();
                		}
						else {
							refreshAttachments();
						loadLatestAttachment();
						}
						debugger;
							if($("#workflow-list").val() != null && $("#workflow-list").val() != "0") {
    						if($("#category").val() != 'Outgoing') {
    							$("#form_steps-t-2").hide();
    							// remove next button
    							$("#form_steps ul[role='menu'] a[href='#next']").hide();
    						}
    						$("#sendWorkflowBtn").show();
    					}
    					else {
    						if($("#category").val() != 'Outgoing') {
    							$("#form_steps-t-2").show();
    						}
    					}
						
						
					}
					else if(newIndex == 2) {//ssss
						var remarks = $("#REMARK").val();
						// alert(remarks);
						// alert(allAttachments.length); 
						// 
						//if(allAttachments.length == 0 && !($("#DocumentIdHidden").val()>=200297 && $("#DocumentIdHidden").val()<=242175))
						if(allAttachments.length == 0 && remarks.length == 0  && !(($("#DocumentIdHidden").val()>=200297 && $("#DocumentIdHidden").val()<=242175) 
								|| (category == "Incoming" || category == "Outgoing") ))
						{
							Swal.fire({
		                        title: resources_Alert,
		                        text: resource_NoAttachments,
		                        icon: 'warning',
		                        confirmButtonText: new_corr_ok,
		                    })
							return false;
						}
						$('.ibox-content').addClass('sk-loading');
						$.when(
							fillPurposes("purposeList", "purposeDiv"),
							fillPriorities("priorityList", "priorityDiv"),
							fillContactsCombo("transferToList", "transferToDiv"),
							setDefaultDueDate()
						).done(function(a1, a2, a3, a4) {
							$("#u_notes").val(''); // in IE the placeholder in written by default in the textarea, so clear it
							$('.ibox-content').removeClass('sk-loading');
						});
					}
                }
                var hiddenSteps = $("#form_steps .d-none");
                for(var i=0; i < hiddenSteps.length; i++){
                	var hiddenStep = $(hiddenSteps);
                	if(hiddenStep.hasClass('d-none')){
                		hiddenStep.removeClass("d-none");
                	}
                }
                return isValid;
            },
            onStepChanged: function (event, currentIndex, priorIndex) {
				
				debugger;
				if (duedatetemp !== $("#FOLDER_DUEDATE").val()) {
							$("#folderDuedate").val($("#FOLDER_DUEDATE").val());
						//	$("#dueDateCalendar_0").val($("#folderDuedate").val());
						}
				
            	/*if(currentIndex == 1 && priorIndex == 0 && !editMode){
            		
            		var referenceNumber = $("#REFERENCE_NUMBER").val();
                	var referenceNumberAr = convertNumberToArabic(referenceNumber);
                	if($("#PRIVACY").val() > 1)
                	{
                		referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
                	}
            		
					$('#REFERENCE_NUMBER_BC').html(referenceNumberAr);
					if($("#decisionReferenceNumber") && $("#decisionReferenceNumber").val() != "") {
						
						var decisionRefNum = $("#decisionReferenceNumber").val();
	                	var decisionRefNumAr = convertNumberToArabic(decisionRefNum);
	                	if($("#PRIVACY").val() > 1)
	                	{
	                		decisionRefNumAr = appendPrivateCharArToRefNum(decisionRefNumAr);
	                	}
						
						$('#DECISION_REFERENCE_NUMBER_BC').html(decisionRefNumAr);
						$('#DECISION_REFERENCE_NUMBER_BC').parent().show();
					}
					else {
						$('#DECISION_REFERENCE_NUMBER_BC').parent().hide();
					}
					JsBarcode("#barcode", $("#referenceNumber").val(), {
						  format: "CODE128",
						  lineColor: "Black",
						  width: 2,
						  height: 50,
						  displayValue: false
					});
            	}*/
            },
            onFinishing: function (event, currentIndex) {
                /*var form = $(this);

                // Disable validation on fields that are disabled.
                // At this point it's recommended to do an overall check (mean ignoring only disabled fields)
                form.validate().settings.ignore = ":disabled";

                // Start validation; Prevent form submission if false
                return form.valid();*/
            	
            	SendTransfers();
            },
            onFinished: function (event, currentIndex) {
            	/*var form = $(this);
                // Submit form input
                form.submit();*/
            },
            labels: {
            	cancel:     new_corr_cancel    ,
                current:    new_corr_current   ,
                pagination: new_corr_pagination,
                finish:     new_corr_finish    ,
                next:       new_corr_next      ,
                previous:   new_corr_previous  ,
                loading:    new_corr_loading   
            }
        }).validate({
            errorPlacement: function (error, element) {
                element.before(error);
                // element.after(error);
                // error.insertAfter(element);
            },
            rules: {
                email: {
                    required: true,
                    email: true
                },
                password: {
                    required: true,
                    minlength: 3
                },
                password_confirm: {
                    required: true,
                    minlength: 3,
                    equalTo: '#password2'
                },
                url: {
                    required: true,
                    url: true
                },
                number: {
                    required: true,
                    number: true
                },
                min: {
                    required: true,
                    minlength: 6
                },
                max: {
                    required: true,
                    maxlength: 4
                }
            }
        });
		
        fillAttachmentStructures("attachmentStructureList", "attachmentStructureDiv");

        fillAttachmentTypes();
        
        // populate sections
        var sections = $("#sections").val();
        populateForm(JSON.parse(sections));
		
		changeDueDate();
     //   openLatestAttachmentInViewer();
        var hmtl2 = '<li><a id="saveDocumentBtn" class="bg-primary" href="javascript:void(0);" onclick="saveDocument(true,true)">'+ new_corr_save_draft +'</a></li>' +
                    '<li><a id="directTransferBtn" style="display:none" class="bg-primary" href="javascript:void(0);" onclick="directTransfer()">'+ new_corr_send_corr +'</a></li>' +
					'<li><a id="circularTransferToBranch" style="display:none" class="bg-primary" href="javascript:void(0);" onclick="directTransfer(1)">&#1578;&#1593;&#1605;&#1610;&#1605;&#32;&#1575;&#1604;&#1609;&#32;&#1601;&#1585;&#1593;&#1610;</a></li>' + 
//					'<li><a id="circularTransferToAllBranches" style="display:none" class="bg-primary" href="javascript:void(0);" onclick="directTransfer(0)">تعميم الى كل الفروع</a></li>' +
					'<li><a id="circularTransferToAllBranches" style="display:none" class="bg-primary" href="javascript:void(0);" onclick="directTransferAll(1)">&#1578;&#1593;&#1605;&#1610;&#1605;&#32;&#1575;&#1604;&#1609;&#32;&#1603;&#1604;&#32;&#1575;&#1604;&#1601;&#1585;&#1608;&#1593;</a></li>' +
					'<li><a id="decisionTransferToAllBranches" style="display:none" class="bg-primary" href="javascript:void(0);" onclick="directTransferAll(2)">&#1602;&#1585;&#1575;&#1585;&#32;&#1575;&#1604;&#1609;&#32;&#1603;&#1604;&#32;&#1575;&#1604;&#1601;&#1585;&#1608;&#1593;</a></li>' +
					'<li><a id="sendWorkflowBtn" style="display:none" class="bg-primary" href="javascript:void(0);" onclick="sendWorkflow()">'+resources_SendTransfer+'</a></li>'+
					'<li><a id="printBarcodeBtn" class="bg-primary" href="javascript:void(0);" onclick="PrintBarcode()">' + resources_printBarcode + '</a></li>';
        if( $("#documentCategoryId").val() != ""  || (editMode &&  $("#category").val() == 'Internal_Draft' )){
        	var html1 = '<ul class="float-right">' +
                        '<li><a id="clearFormBtn" class="bg-secondary" href="javascript:void(0);" onclick="clearForm()">'+ new_corr_reset +'</a></li>' +
                        '<li><a id="createLetterBtn" class="bg-primary" href="javascript:void(0);" onclick="createLetter()">'+ new_corr_create_letter +'</a></li>';
        	
        	if($("#editMode").val() != "true")
        		 html1 += hmtl2 ;
            
        	html1 += '</ul>';
        	
	        $("#form_steps").find(".actions").append(html1);
        }
        else{
        	
        	var html3 = '<ul class="float-right">' +
                        '<li><a id="clearFormBtn" class="bg-secondary" href="javascript:void(0);" onclick="clearForm()">'+ new_corr_reset +'</a></li>' ;
        	
        	if($("#editMode").val() != "true")
       		 html3 += hmtl2 ;

        	html3 +=' </ul>';
        	
        	$("#form_steps").find(".actions").append(html3);
        }
        // Change div Size
        $('#block_lg').on('click', function(){
            $('.file-box').removeClass('col-lg-3');
            $('.file-box').addClass('col-lg-12');
        });
        $('#block_sm').on('click', function(){
            $('.file-box').removeClass('col-lg-12');
            $('.file-box').addClass('col-lg-3');
        });
        $(document).on("click", '.block_expand', function(){
            var block = $(this).parents(".file-box");
            if(block.hasClass('col-lg-3')){
                block.removeClass('col-lg-3');
                block.addClass('col-lg-12');
            }else{
                block.removeClass('col-lg-12');
                block.addClass('col-lg-3');
            }
        });
        $("#expand_screen2").on("click", function () {
            if($('#box_wizard').hasClass('col-lg-8')){
                $('#box_wizard').addClass("col-lg-6").removeClass("col-lg-8");
                $('#box_viewer').addClass("col-lg-6").removeClass("col-lg-4");
            }else{
                $('#box_wizard').addClass("col-lg-8").removeClass("col-lg-6");
                $('#box_viewer').addClass("col-lg-4").removeClass("col-lg-6");
            }
        });
		
				
        /*===hijriDatePicker===*/
        $(".hijri-date").hijriDatePicker(
		{
        	locale: lang == 'ar' ? 'ar-sa' : 'en-us',
	        isRTL: lang == 'ar' ? true : false,
    		widgetPositioning: {
                horizontal: lang == 'ar' ? "right" : "left",
                vertical: 'auto'
            },
	        allowInputToggle: true,
            // viewMode:'months',
            keepOpen: false,
            useCurrent: false,
            hijri: true,
            //debug: true,
            showClear: false,
            showTodayButton: false,
            showClose: false,
            showSwitcher: false,
            hijriFormat:'iDD-iMM-iYYYY',
            icons: {
                previous: '<i class="fa fa-angle-double-right"></i>',
                next: '<i class="fa fa-angle-double-left"></i>',
                today: new_corr_today,
                clear: new_corr_clear,
                close: new_corr_close
            }
        });

        $("#case-date").hijriDatePicker({
        	locale: lang == 'ar' ? 'ar-sa' : 'en-us',
	        isRTL: lang == 'ar' ? true : false,
    		widgetPositioning: {
                horizontal: lang == 'ar' ? "right" : "left",
                vertical: 'auto'
            },
	        allowInputToggle: true,
            // viewMode:'months',
            keepOpen: false,
            useCurrent: false,
            hijri: true,
            //debug: true,
            showClear: false,
            showTodayButton: false,
            showClose: false,
            showSwitcher: false,
            icons: {
                previous: '<i class="fa fa-angle-double-right"></i>',
                next: '<i class="fa fa-angle-double-left"></i>',
                today: new_corr_today,
                clear: new_corr_clear,
                close: new_corr_close
            }
        });
		debugger;
		
		
		
		
        
        $(".gregorian-date").hijriDatePicker({
            locale: lang == 'ar' ? 'ar-sa' : 'en-us',
            allowInputToggle: true,
            isRTL: true,
            // viewMode:'months',
            keepOpen: false,
            useCurrent: false,
            hijri: false,
            //debug: true,
            showClear: false,
            showTodayButton: false,
            showClose: false,
            showSwitcher: false,
            icons: {
                previous: '<i class="fa fa-angle-double-right"></i>',
                next: '<i class="fa fa-angle-double-left"></i>',
                today: new_corr_today,
                clear: new_corr_clear,
                close: new_corr_close
            }
        });
		
		
		
					
		

        /*===sweetalert===*/
        $('.successSweet').click(function () {
			Swal.fire({
				title: new_corr_scss_title,
				text: new_corr_scss_desc,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'success'
			});
        });
		
        $(document).on('click', '#block_newest', function(){
			sortBy = "newest"
			drawAttachments();
		});
		$(document).on('click', '#block_oldest', function(){
			sortBy = "oldest"
			drawAttachments();
		});
		
		// hide transfer tab on edit mode
		var editMode = $("#editMode").val();
		if(editMode && editMode == 'true') {
			// Remove barcode step at index 1
			//$("#form_steps").steps('remove', 1);
			// Remove transfer step at index 2
			$("#form_steps").steps('remove', 2);
			
			
			$("#form_steps ul[role='tablist'] li").width('50%');
		}
		
		if($("#category").val() == 'Outgoing' && sendOutGoingPermission=="true" )
		{
			// Remove transfer step at index 2
			$("#form_steps").steps('remove', 2);
		}
    $('.toggle_file_form').on('click', function(){
			$('.file_form').toggleClass('hide');
		});
		
		if($("#category").val() == 'Internal' || $("#category").val() == 'Internal_Draft' || $("#category").val() == 'Incoming' || $("#category").val() == 'Outgoing') {
			$("#persons-div").show();
		}
		
	//changeDueDate();
	
	var add = new LinkControl(window,document);
	add.setCtrlType('autocomplete');
	add.setLinkType('autocomplete');
	add.setName('nationality');
	add.setParent($("#nationality-block"));
	add.setDBName('CTS');
	add.setTableName('LKP_NATIONALITY');
	add.setMinimumInputLength(0);//gazar
	if (language == 'ar' || language == 'AR') {
		add.setSrcFields('NATIONALITY');

	}else{
		add.setSrcFields('NATIONALITY_EN');

	}

	add.setReturnField('DKEY');
	
	var selectedValues = [];
	var selectedValue = {};
	selectedValue['1'] = '\u0633\u0639\u0648\u062f\u064a';
	selectedValues[0] = selectedValue;
	
	add.setSelectedValues(selectedValues);
	
	add.initiate();
	initEditNationality()
	
	// var add2 = new LinkControl(window,document);
	// add2.setCtrlType('list');
	// add2.setLinkType('list');
	// add2.setName('person-national-id');
	// add2.setParent($("#national-id-block"));
	// add2.setDBName('CTS');
	// add2.setTableName('CTS_CITIZENS');
	// add2.setSrcFields('CITIZEN_NATIONAL_ID');
	// add2.setReturnField('DKEY');
	// add2.setIsTags(true);
	
	// add2.initiate();
	
	initializeCitizensList();
	
	$('#LinksChk').change(function() {
        if ($(this).is(':checked')) {
            $("#faq1").collapse("show");
			$("#collapse-faq1").attr("aria-expanded", "true");
        }
		else {
			$("#faq1").collapse("hide");
			$("#collapse-faq1").attr("aria-expanded", "false");
		}
    });
	
	$("#searchLinkCriteria").submit(function (e) {
		e.preventDefault();

		var year = $("#YEAR_add").val().trim();
		
		if(isNaN(year)){
			Swal.fire({
				title: resources_error,
				text: resources_yearMustNumber,
				icon: 'error',
				confirmButtonText: resources_ok,
				allowOutsideClick: false
			});
		}else{
			
			document.getElementById("searchLinkField").value = '';
			searchFields = "";
			
			formData = serializeFormJSON($(this));
			formData.NodeName = parentTableNodeName;
			
			var linkedFolderTypeId = $("#LINKED_FOLDER_TYPE_add").val();
			debugger;
			var type;
			switch (linkedFolderTypeId) {
			case "1":
			case "4":
				type = "Incoming";
				break;
			case "2":
			case "3":
				type = "Outgoing";
				break;
			case "5":
				type = "Internal";
				break;
			case "6":
				type = "Circular";
				break;
			case "7":
				type = "Internal_Draft";
				break;
			default:
				break;
			}
			formData.TYPE = type;
			if($("#externalOrganizationsList").val() != "" && $("#externalOrganizationsList").val() != "0" && $("#externalOrganizationsList").val() != null) {
				if(type == "Outgoing") {
					formData.TARGET = $("#externalOrganizationsList").val();
				}
				else {
					formData.SOURCE = $("#externalOrganizationsList").val();
				}
			}
			
			buildDataTableColumnsDef(formData);
		}
	});
	
	$("#searchLinkField").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});
	
	var datee = new Date();
	var gregorianYear = datee.getFullYear();
	var resss = convertDatess('gregorian', 'ummalqura', datee.getFullYear(), datee.getMonth() + 1, datee.getDate());
	
	$("#YEAR").attr("value", resss.split("/")[2]);
	//$("#YEAR_add").attr("value", resss.split("/")[2]);
	$("#YEAR_add").attr("value", gregorianYear);
	// Link Type
	var linkType = new LinkControl(window,document);
	linkType.setCtrlType('combo');
	linkType.setLinkType('combo');
	linkType.setName('LINKED_FOLDER_TYPE_add');
	linkType.setParent($("#linkTypeBlock"));
	linkType.setValues(linkTypes);
	linkType.initiate();
	
	$(document).on('keyup', '.select2-search__field[aria-controls="select2-person-national-id-results"]', function (e) {
		if (e.which === 13) {
			$("#person-national-id").append("<option selected>" + $(this).val() + "</option>");
			$("#person-national-id").trigger('change.select2');
			$('#person-national-id').select2('close');
			$("#person-name").val("");
			$("#person-mobile").val("");
			$("#nationality").val("1").trigger('change.select2');
		}
	});

initializeWorkflowsList();


$("#ATT_QUANTITY").on("input", function() {
    this.value = this.value.replace(/[^0-9.]/g, '');     // remove non-numeric and non-dot
    if ((this.value.match(/\./g) || []).length > 1) {    // allow only one dot
        this.value = this.value.substring(0, this.value.lastIndexOf("."));
    }
});
$("#ATTACHMENT_DESCRIPTION").on("input", function() {
    this.value = this.value.replace(/[^0-9.]/g, '');     // remove non-numeric and non-dot
    if ((this.value.match(/\./g) || []).length > 1) {    // allow only one dot
        this.value = this.value.substring(0, this.value.lastIndexOf("."));
    }
});

$("#person-name").on("input", function() {
    // Remove anything that is not a letter or space
    this.value = this.value.replace(/[^a-zA-Z\u0600-\u06FF\s]/g, '');
});




});

function initializeCitizensList() {
	var add2 = new LinkControl(window,document);
	add2.setCtrlType('autocomplete');
	add2.setLinkType('autocomplete');
	add2.setName('person-national-id');
	add2.setParent($("#national-id-block"));
	add2.setDBName('CTS');
	add2.setTableName('CTS_CITIZENS');
	add2.setSrcFields('CITIZEN_NATIONAL_ID');
	add2.setReturnField('DKEY');
	
	add2.initiate();
	
	$("#person-national-id").on('select2:select', function (e) {
		debugger;
		var nationalId = $(this).val();
		var nationalIdText = $(this).select2('data')[0].text;
		var isNewPerson = (nationalId == nationalIdText);
		if(isNewPerson == false) {
			var data = {
				nationalId: nationalIdText
			};
			$.ajax({
				url: 'WorkspaceServlet?C=getCitizenDetails',
				type: "POST",
				data: data,
				async: false,
				success: function (result) {
					var citizen = result.GetCitizenDetails;
					$("#person-name").val(citizen.Name);
					$("#person-mobile").val(citizen.PhoneNumber);
					$("#nationality").append("<option selected>" + citizen.Nationality + "</option>");
					$("#nationality").trigger('change.select2');
				}
			});
		}
	});
}

function buildDataTableColumnsDef(formData) {
	$.ajax({
		type: "POST",
		url: 'GeneralSearchColumnsDef',
		data: formData,
		success: function (data) {

			var jsonArray = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {

				var obj = {};
				 obj["data"] = data.ColumnsDef[y].Name;
				 obj["title"] = data.ColumnsDef[y].Description;
				 obj["width"] =  data.ColumnsDef[y].width + 'px';

				jsonArray.push(obj);
			}


			var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "200px",
				title: resources_procedures,
				render: function (data, type, row) {
					return '<button type="button" class="btn btn-success btn-circle" data-toggle="tooltip" title="' + new_corr_view + '" onclick="viewTransfer(' + row.DKEY + ')"><i class="fa fa-eye"></i></button>';
				}
			};

			jsonArray.push(lastObject);
			
			if ($.fn.dataTable.isDataTable('#dataTables-link')) {
				$('#dataTables-link').DataTable().clear();
				$('#dataTables-link').DataTable().destroy();
			}


			table = $('#dataTables-link').DataTable({
				ordering: true,
				filter: false,
				language: {
		            "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
		        },
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				"scrollX": true,
//				"scrollY": '70vh',
//				"scrollCollapse": true,
				columnDefs: [{
					targets: 2,
					render: $.fn.dataTable.render.ellipsis(30, true)
				}, {
					targets: 3,
					render: $.fn.dataTable.render.ellipsis(20, true)
				}, {
					targets: 4,
					render: $.fn.dataTable.render.ellipsis(20, true)
				}],

				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,

				"ajax": {
					"url": "GetGeneralSearchRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": parentTableNodeName,
							"Count": "no",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": totalDataTableRecords,
							"additionalFilter": searchFields,
							"LinkType": "both",
							"TableType": "Parent",
							"form": formData,
							"isSolrReady": isSolrReady,
							"isLink": "true"
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
					$("#dataTables-link_wrapper > .dt-buttons").remove();
					$("#dataTables-link_wrapper > .html5buttons").css("margin-top", "10px");
				},

				createdRow: function (row, data, dataIndex) {
					
					// Assuming reference number is the 4th td in the row
					var refNumElement = $(row).find('td:nth-child(3)');
					var referenceNumber = refNumElement.text();
			    	var referenceNumberAr = convertNumberToArabic(referenceNumber);
			    	if(data['PRIVACY'] != 'عادي')
			    	{
			    		referenceNumberAr = appendPrivateCharArToRefNum(referenceNumberAr);
			    	}
			    	refNumElement.html(referenceNumberAr);
			    	refNumElement.addClass("refNumAr");
			    	
					if (data['PRIORITY'] == 1) {
						$(row).addClass('success-element-details');
					}
					if (data['PRIORITY'] == 4) {
						$(row).addClass('info-element-details');
					}
					if (data['PRIORITY'] == 5) {
						$(row).addClass('warning-element-details');
					}
					if (data['PRIORITY'] == 13) {
						$(row).addClass('danger-element-details');
					}
					
					debugger;
					//gazar
				var documentType = $(row).find('td:nth-child(5)').text();
		    	var documentTypeText = '';
		    	
		    	if (lang == 'ar' || lang == 'AR') {
					switch(documentType) {
					    case 'Incoming':
					        documentTypeText = '\u0648\u0627\u0631\u062F \u062E\u0627\u0631\u062C\u064A';
					        break;
					    case 'Internal_Draft':
					        documentTypeText = '\u0645\u0633\u0648\u062F\u0629 \u0645\u0633\u0646\u062F';
					        break;
					    case 'Internal':
					        documentTypeText = '\u0645\u0633\u062A\u0646\u062F \u062F\u0627\u062E\u0644\u0649';
					        break;
					    case 'Outgoing':
					        documentTypeText = '\u0635\u0627\u062F\u0631 \u062E\u0627\u0631\u062C\u064A';
					        break;
					    case 'Circular':
					        documentTypeText = '\u062A\u0639\u0645\u064A\u0645';
					        break;
					}

		    	}
		    	else{
		    		documentTypeText = documentType;
		    	}

		    	$(row).find('td:nth-child(5)').html(documentTypeText);

					$(row).dblclick(function () {
						var rowData = table.row($(this)).data();
						var selectedReferenceNumber = {"id": data.DKEY, "text": data.REFERENCE_NUMBER};
						var selectedType = {"id": $("#LINKED_FOLDER_TYPE_add").select2('data')[0].id, "text": $("#LINKED_FOLDER_TYPE_add").select2('data')[0].text };
						var isLinked = $('input[name="LinkCorrespondence"]:checked').val();
							
						addLink(selectedReferenceNumber, selectedType, isLinked);
						$('#add_link').modal('toggle');
					});
				},
				"fnDrawCallback": function (oSettings) {
		            $('[data-toggle="tooltip"]').tooltip({placement : lang == 'ar' ? 'right': 'left'});
		        }
			});
		}
	});
}

function SearchFields() {
	searchFields = document.getElementById("searchLinkField").value;
	buildDataTableColumnsDef(formData);
}

function serializeFormJSON(form) {

	var _serializeArray = $.fn.serializeArray;
	var results = _serializeArray.call(form);

	//Now, find all the checkboxes and append their "checked" state to the results.
	form.find('input[type=checkbox]').each(function (id, item) {
		var $item = $(item);
		var item_value = $item.is(":checked") ? 1 : 0;
		var item_name = $item.attr('name');
		var result_index = null;
		$.each(results, function (index, value) {
			if (value.name == item_name) {
				result_index = index;
			}
		});

		if (result_index != null) {
			// FOUND replace previous value
			results[result_index].value = item_value;
		} else {
			// NO value has been found add new one
			results.push({
				name: item_name,
				value: item_value
			});
		}
	});

	var object = {};
	$.each(results, function (index, item) {
		object[item.name] = item.value;
	});

	return object;

}

//
// If absolute URL from the remote server is provided, configure the CORS
// header on that server.
//
// var url = 'test_files/example.pdf';
/*var url = 'test_files/momra.pdf';
// var file_name = url.substr(0, url.indexOf('.pdf'));
//
pdfDoc = null, pageNum = 1, pageRendering = false, pageNumPending = null,
		scale = 1, zoomRange = 0.25, canvas = document
				.getElementById('the-canvas'), ctx = canvas.getContext('2d');*/

/**
 * Get page info from document, resize canvas accordingly, and render page.
 * 
 * @param num
 *            Page number.
 */
function renderPage(num, scale) {

	pageRendering = true;
	// Using promise to fetch the page
	pdfDoc.getPage(num).then(function(page) {
		var viewport = page.getViewport(scale);
		// console.log(viewport);
		canvas.height = viewport.height;
		canvas.width = viewport.width;

		// Render PDF page into canvas context
		var renderContext = {
			canvasContext : ctx,
			viewport : viewport
		};
		var renderTask = page.render(renderContext);

		// Wait for rendering to finish
		renderTask.promise.then(function() {
			pageRendering = false;
			if (pageNumPending !== null) {
				// New page rendering is pending
				renderPage(pageNumPending);
				pageNumPending = null;
			}
		});
	});

	// Update page counters
	document.getElementById('page_num').value = num;
}

/**
 * If another page rendering in progress, waits until the rendering is finised.
 * Otherwise, executes rendering immediately.
 */
function queueRenderPage(num) {
	if (pageRendering) {
		pageNumPending = num;
	} else {
		renderPage(num, scale);
	}
}

/**
 * Displays previous page.
 */
function onPrevPage() {
	if (pageNum <= 1) {
		return;
	}
	pageNum--;
	var scale = pdfDoc.scale;
	queueRenderPage(pageNum, scale);
}

//document.getElementById('prev').addEventListener('click', onPrevPage);

/**
 * Displays next page.
 */
function onNextPage() {
	if (pageNum >= pdfDoc.numPages) {
		return;
	}
	pageNum++;
	var scale = pdfDoc.scale;
	queueRenderPage(pageNum, scale);
}

//document.getElementById('next').addEventListener('click', onNextPage);

/**
 * Asynchronously downloads PDF.
 *//*
PDFJS.getDocument(url).then(
		function(pdfDoc_) {
			pdfDoc = pdfDoc_;
			var documentPagesNumber = pdfDoc.numPages;
			document.getElementById('page_count').textContent = '/ '
					+ documentPagesNumber;

			$('#page_num').on('change', function() {
				var pageNumber = Number($(this).val());

				if (pageNumber > 0 && pageNumber <= documentPagesNumber) {
					queueRenderPage(pageNumber, scale);
				}

			});
			// Initial/first page rendering
			renderPage(pageNum, scale);
		});

$('#viewPDF').click(function() {
	$('#the-canvas-div').removeClass('embed-responsive embed-responsive-4by3');
	$('#the-canvas').removeClass('embed-responsive-item');
	$("#pdfContent").appendTo($('#pdfModal .modal-body'));
});
$('#pdfModal .close-modal').click(function() {
	$('#the-canvas-div').addClass('embed-responsive embed-responsive-4by3');
	$('#the-canvas').addClass('embed-responsive-item');
	$("#pdfContent").appendTo($('#box_viewer .box_pdf'));
});*/

function populateForm(sections)
{
	debugger;
	// Populate main form
	$(".section").each(function() {
		var sectionId = $(this).attr("id");
		
		var sectionMetadata = sections[sectionId];
		populateSection($(this), sectionMetadata, false, "4");
		$('#WORKFLOW_ID').closest('.form-group').hide();
	});
	
	var existingLinks = $("#existingLinks").val();
	var existingAttachments = $("#existingAttachments").val();
	var existingPersons = $("#existingPersons").val();
	var existingCases = $("#existingCases").val();
	
	if(existingLinks)
	{
		// Populate Links table
		var existingLinksArr = JSON.parse(existingLinks);
		for(var i in existingLinksArr)
		{
			var link = existingLinksArr[i];
			var referenceNumber = {'id':link['LINKED_DOCUMENT_ID'], 'text':link['LINKED_REFERENCE_NUMBER']};
			var islinked = link['ISLINKED'] == 1 ? true : false;
			var linkedFolderType = link['LINKED_FOLDER_TYPE'];
			
			var linkedFolderTypeElement = $('#LINKED_FOLDER_TYPE option[value="'+linkedFolderType+'"]');
			
			if (language == 'ar' || language == 'AR'){ 
			var linkTypes = {'1': "\u0648\u0627\u0631\u062f\u0020\u0627\u0644\u062d\u0627\u0642\u064a", '2': "\u0631\u062f\u0020\u0639\u0644\u0649\u0020\u0648\u0627\u0631\u062f", '3': "\u0635\u0627\u062f\u0631\u0020\u0627\u0644\u062d\u0627\u0642\u064a", '4': "\u0631\u062f\u0020\u0639\u0644\u0649\u0020\u0635\u0627\u062f\u0631", '5': "\u0631\u0628\u0637\u0020\u0645\u0639\u0627\u0645\u0644\u0629\u0020\u062f\u0627\u062e\u0644\u064a\u0629", '6': "\u0631\u0628\u0637\u0020\u0628\u062a\u0639\u0645\u064a\u0645", '7': "\u0631\u0628\u0637\u0020\u0628\u0645\u0633\u0648\u062f\u0629"};
			}else
			var linkTypes = {'1': "Incoming attachment", '2': "Reply to incoming attachment", '3': "Outgoing attachment", '4': "Reply to outgoing attachment", '5': "Link internal transaction", '6': "Link to circular", '7': "Link to draft"};


			// Suppose the input number is:
			var input = linkedFolderType; // can also be a number like: var input = 3;
            var linkedFolderTypeElement ='';
			switch (input.toString()) {
			  case '1':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			  case '2':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			  case '3':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			  case '4':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			  case '5':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			  case '6':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			  case '7':
			    linkedFolderTypeElement =linkTypes[input];
			    break;
			}

			var linkedFolderTypeObj = {'id':linkedFolderType, 'text':linkedFolderTypeElement};
			
			addLinkNew(referenceNumber, linkedFolderTypeObj, islinked);
		}
	}
	
	if(existingAttachments)
	{
		// Populate attachments table
		var existingAttachmentsArr = JSON.parse(existingAttachments);
		for(var i in existingAttachmentsArr)
		{
			var attachment = existingAttachmentsArr[i];
			
			if (language == 'ar' || language == 'AR'){ 
			var	mediaTypes = {
				    '1': '\u0635\u0648\u062A',
				    '2': '\u0635\u0648\u0631\u0629',
				    '3': '\u0643\u062A\u0627\u0628',
				    '4': '\u0641\u0644\u0627\u0634'
				};
						}else
					var	mediaTypes = {
						        '1': 'Audio',
						        '2': 'Image',
						        '3': 'Book',
						        '4': 'USB'
						    };

						// Suppose the input number is:
						var input = attachment['ATT_TYPE']; 
			            var attachmentTypeElement ='';
						switch (input.toString()) {
						  case '1':
						    attachmentTypeElement =mediaTypes[input];
						    break;
						  case '2':
						    attachmentTypeElement =mediaTypes[input];
						    break;
						  case '3':
						    attachmentTypeElement =mediaTypes[input];
						    break;
						  case '4':
						    attachmentTypeElement =mediaTypes[input];
						    break;
						  case '5':
						    attachmentTypeElement =mediaTypes[input];
						    break;
						  case '6':
						    attachmentTypeElement =mediaTypes[input];
						    break;
						}


			var attType = {'id':attachment['ATT_TYPE'], 'text':attachmentTypeElement};
			addPhysicalAttachment(attType, attachment['ATT_QUANTITY'], attachment['ATT_DESCRIPTION']);
		}
	}
	
	if($("#REFERENCE_NUMBER").val())
	{
		// Load latest attachment in case you open the correspondence from DRAFT or open it in edit mode.
		loadLatestAttachment();
	}
	
	if(existingPersons)
	{
		// Populate persons table
		var existingPersonsArr = JSON.parse(existingPersons);
		for(var i in existingPersonsArr)
		{
			var person = existingPersonsArr[i];
			var personName = person['CITIZEN_NAME'];
			var nationalId = person['CITIZEN_NATIONAL_ID'];
			var mobileNum = person['CITIZEN_MOBILE_NUM'];
			var nationality = person['CITIZEN_NATIONALITY'];
			var citizenId = person['CITIZEN_ID'];
			addPerson(nationalId, personName, mobileNum, nationality, false, citizenId);
		}
	}
	
	if(existingCases)
	{
		// Populate cases table
		var existingCasesArr = JSON.parse(existingCases);
		for(var i in existingCasesArr)
		{
			var ctsCase = existingCasesArr[i];
			var caseNumber = ctsCase['CASE_NUMBER'];
			var caseDate = ctsCase['CASE_DATE'];
			var caseSubject = ctsCase['CASE_SUBJECT'];
			addCase(caseNumber, caseDate, caseSubject);
		}
	}
	$("#MAIN_SUBJECT").closest(".form-group").hide();
//	$("#ATTACHMENT_DESCRIPTION").closest(".form-group").hide();


$('#EXTERNAL_REF_DATE').hijriDatePicker({
		    maxDate: moment(),
			showSwitcher: false
		});
		
$('#EXTERNAL_REF_DATE_HIJRI').hijriDatePicker({
		    maxDate: moment(),
			hijri: true,
			showSwitcher: false,
			hijriFormat:'iDD-iMM-iYYYY',
		});
}

function addLinkBtn(){
	if ($.fn.dataTable.isDataTable('#dataTables-link')) {
		$('#dataTables-link').DataTable().clear();
		$('#dataTables-link').DataTable().destroy();
		$("#dataTables-link").empty();
	}
	clearSearchLinkForm();
	if($("#externalOrganizationsList").length < 1) {
		var add = new LinkControl(window,document);
		add.setCtrlType('autocomplete');
		add.setLinkType('autocomplete');
		add.setName('externalOrganizationsList');
		add.setParent($("#externalOrganizationsDiv"));
		add.setDBName('CTS');
		add.setTableName('CTS_EXT_ORGANIZATION');
		add.setSrcFields('ORG_NAME_AR');
		add.setReturnField('DKEY');
		add.initiate();
	}		
	$("#add_link").modal();
}

function addLinkNew(referenceNumber, linkType, islinked){
	
	var id = 'Link' + ($("#links-table").find("tbody").find('tr').length + 1);
	
	var record = "<tr id='"+id+"' data-islinked='" + islinked + "'>"+
					"<td id='type' data-value='"+linkType['id']+"'>" + linkType['text'] + "</td>"+
					"<td class='refNumAr' id='refNumber' data-value='"+referenceNumber['id']+"'>"+referenceNumber['text'] +"</td>"+
					"<td>"+
						"<a onclick=\"deleteLink('"+id+"','" + referenceNumber['id'] + "')\" class='deleteBtn' data-toggle='modal'><i class='fa fa-trash-o fa-lg' data-toggle='tooltip' title='"+new_corr_delete+"'></i></a>" +
						"<a onclick=\"viewTransfer('"+referenceNumber['id']+"')\" class='viewBtn' data-toggle='modal'><i class='fa fa-eye fa-lg' data-toggle='tooltip' title='"+new_corr_view+"'></i></a>" +
					"</td>"+
				"</tr>";
	$("#links-table").find("tbody").append(record);
	
//	if($("#category").val() != 'Internal_Draft') {
//		addedDocuments.push(referenceNumber['id']);
//		if(addedDocuments.length == 1) {
//			loadDocument(referenceNumber['id']);
//		}
//	}
}

function addLink(referenceNumber, linkType, islinked){
	
	var id = 'Link' + ($("#links-table").find("tbody").find('tr').length + 1);
	
	var record = "<tr id='"+id+"' data-islinked='" + islinked + "'>"+
					"<td id='type' data-value='"+linkType['id']+"'>" + linkType['text'] + "</td>"+
					"<td class='refNumAr' id='refNumber' data-value='"+referenceNumber['id']+"'>"+referenceNumber['text'] +"</td>"+
					"<td>" +
					    "<a onclick=\"deleteLink('" + id + "','" + referenceNumber['id'] + "')\" class='deleteBtn' data-toggle='modal' style='margin-left:10px;'>" +
					        "<i class='fa fa-trash-o fa-lg' data-toggle='tooltip' title='" + new_corr_delete + "'></i>" +
					    "</a>" +
					    "<a onclick=\"viewTransfer('" + referenceNumber['id'] + "')\" class='viewBtn' data-toggle='modal'>" +
					        "<i class='fa fa-eye fa-lg' data-toggle='tooltip' title='" + new_corr_view + "'></i>" +
					    "</a>" +
					"</td>" +
				"</tr>";
	$("#links-table").find("tbody").append(record);
	
	if($("#category").val() != 'Internal_Draft') {
		addedDocuments.push(referenceNumber['id']);
		if(addedDocuments.length == 1) {
			loadDocument(referenceNumber['id']);
		}
	}
}

function addPhysicalAttachmentBtn(){
	
	var attTypeElement = $("#physAttachments-section").find("#ATT_TYPE").select2('data');
	var attType = {'id':attTypeElement[0].id, 'text':attTypeElement[0].text};
	
	var attQuantity = $("#physAttachments-section").find("#ATT_QUANTITY").val();
	var attDescription = $("#physAttachments-section").find("#ATT_DESCRIPTION").val();
	if(attQuantity != null && attQuantity != ""){
	addPhysicalAttachment(attType, attQuantity, attDescription);
	}else{
		Swal.fire({
				title: new_corr_warning,
				text: resource_fill_num,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
	}
}

function addPhysicalAttachment(attType, attQuantity, attDescription){
	

	var exists = false;

	$("#attachments-table tbody tr").each(function () {
	    var existingTypeText = $(this).find("td#type").text().trim();
	    if (existingTypeText === attType['text']) {
	        exists = true;
	        return false; // يوقف الـ each
	    }
	});

	if (exists) {
		Swal.fire({
				title: new_corr_warning,
				text: resources_type_found,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			}); // أو رسالة من السيستم
	    return;
	}
	
	if(attDescription=== null)
		attDescription=" ";
	var id = 'Attachment' + ($("#attachments-table").find("tbody").find('tr').length + 1);
	
	var record = "<tr id='"+id+"'>"+
	"<td id='type' data-value='"+attType['id']+"'>" + attType['text'] + "</td>"+
	"<td id='quantity' data-value='"+attQuantity+"'>"+attQuantity +"</td>"+
	"<td id='description' data-value='"+attDescription+"'>"+attDescription +"</td>"+
	"<td>"+
	"<a onclick=\"openEditAttachmentModal('"+id+"')\" class='editUpdateBtn editBtn ml-2' data-toggle='modal'><i class='fa fa-pencil fa-lg' data-toggle='tooltip' title='"+new_corr_update+"'></i></a>"+
	"<a onclick=\"deletePhysicalAttachment('"+id+"')\" class='deleteUpdateBtn deleteBtn' data-toggle='modal'><i class='fa fa-trash-o fa-lg' data-toggle='tooltip' title='"+new_corr_delete+"'></i></a>" +
	"</td>"+
	"</tr>";
	$("#attachments-table").find("tbody").append(record);
}

function deleteLink(rowId, folderId)
{
	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: "\u0646\u0639\u0645\u060c\u0020\u0627\u062d\u0630\u0641\u0021",
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			if($("#links-table").find("#" + rowId))
			{
				$("#links-table").find("#" + rowId).remove();
				if($("#category").val() != 'Internal_Draft') {
					addedDocuments = jQuery.grep(addedDocuments, function(value) {
						return value != folderId;
					});
					if(addedDocuments.length == 1) {
						loadDocument(addedDocuments[0]);
					}
				}
			}
			//swal({title: "تم الحذف!", text: "تم الحذف بنجاح.", type: "success", confirmButtonText:'حسنا'});
		}
	})
}

function deletePhysicalAttachment(id)
{
	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: "\u0646\u0639\u0645\u060c\u0020\u0627\u062d\u0630\u0641\u0021",
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			if($("#attachments-table").find("#" + id))
			{
				$("#attachments-table").find("#" + id).remove();
			}
			//swal({title: "تم الحذف!", text: "تم الحذف بنجاح.", type: "success", confirmButtonText:'حسنا'});
		}
	})
}

function openEditLinkModal(id)
{
	$("#edit_link").find(".modal-body").find(".row").empty();
	
	var record = $("#links-table").find("#" + id);
	var typeVal = record.find('#type').data('value');
	var typeText = record.find('#type').html();
	var referenceNumber = record.find('#refNumber').data('value');
	var referenceNumberText = record.find('#refNumber').html();
	
	var element = $("#edit_link").find(".modal-body").find(".row");
	var sectionId = $("#links-section").attr('id');
	
	var sections = JSON.parse($("#sections").val());
	var sectionMetadata = sections[sectionId];
	
	populateSection(element, sectionMetadata, true);
	
	$("#edit_link").find(".modal-body").find(".row").find('#Modal_LINKED_FOLDER_TYPE').val(typeVal);
	$("#edit_link").find(".modal-body").find(".row").find('#Modal_LINKED_FOLDER_TYPE').trigger('change.select2');
	
	$("#edit_link").find(".modal-body").find(".row").find('#Modal_LINKED_FOLDER_ID').append("<option selected value='"+referenceNumber+"'>"+referenceNumberText+"</option>");
	$("#edit_link").find(".modal-body").find(".row").find('#Modal_LINKED_FOLDER_ID').trigger('change.select2');
	
	$("#edit_link").find(".modal-body").find(".row").find('#Modal_ISLINKED').prop("checked", record.data('islinked'));
	
	$("#edit_link").find("#editLinkAction").attr('onClick', "editLink('"+id+"')");
	$("#edit_link").modal();
}

function openEditAttachmentModal(id)
{
	$("#edit_physical_att").find(".modal-body").find(".row").empty();
	
	var record = $("#attachments-table").find("#" + id);
	
	var typeVal = record.find('#type').data('value');
	var typeText = record.find('#type').html();
	
	var quantityVal = record.find('#quantity').html();
	var descriptionVal = record.find('#description').html();
	
	var element = $("#edit_physical_att").find(".modal-body").find(".row");
	var sectionId = $("#physAttachments-section").attr('id');
	
	var sections = JSON.parse($("#sections").val());
	var sectionMetadata = sections[sectionId];
	
	populateSection(element, sectionMetadata, true);
	
	$("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_TYPE').val(typeVal);
	$("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_TYPE').trigger('change.select2');
	
	$("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_QUANTITY').val(quantityVal);
	$("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_DESCRIPTION').val(descriptionVal);
	
	$("#edit_physical_att").find("#Modal_ATT_QUANTITY").off("input").on("input", function() {
	        this.value = this.value.replace(/[^0-9.]/g, ''); // allow only digits and dot
	        if ((this.value.match(/\./g) || []).length > 1) { // allow only one dot
	            this.value = this.value.substring(0, this.value.lastIndexOf("."));
	        }
	    });
	$("#edit_physical_att").find("#editPhysicalAttAction").attr('onClick', "editPhysicalAttachment('"+id+"')");
	$("#edit_physical_att").modal();
}

function editLink(id)
{
	var linkType = $("#edit_link").find(".modal-body").find(".row").find('#Modal_LINKED_FOLDER_TYPE').select2('data');
	var referenceNumber = $("#edit_link").find(".modal-body").find(".row").find('#Modal_LINKED_FOLDER_ID').select2('data');
	var islinked = $("#edit_link").find(".modal-body").find(".row").find('#Modal_ISLINKED').is(":checked");
	
	$("#links-table").find("#" + id).find("#type").data('value', linkType[0].id);
	$("#links-table").find("#" + id).find("#type").html(linkType[0].text);
	
	$("#links-table").find("#" + id).find("#refNumber").data('value', referenceNumber[0].id);
	$("#links-table").find("#" + id).find("#refNumber").html(referenceNumber[0].text);
	$("#links-table").find("#" + id).data('islinked', islinked);
	
	$("#edit_link").modal('toggle');
}

/*function editPhysicalAttachment(id)
{
	var attType = $("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_TYPE').select2('data');
	var quantity = $("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_QUANTITY').val();
	var description = $("#edit_physical_att").find(".modal-body").find(".row").find('#Modal_ATT_DESCRIPTION').val();
	
	$("#attachments-table").find("#" + id).find("#type").data('value', attType[0].id);
	$("#attachments-table").find("#" + id).find("#type").html(attType[0].text);
	
	$("#attachments-table").find("#" + id).find("#quantity").data('value', quantity);
	$("#attachments-table").find("#" + id).find("#quantity").html(quantity);
	
	$("#attachments-table").find("#" + id).find("#description").data('value', description);
	$("#attachments-table").find("#" + id).find("#description").html(description);
	
	$("#edit_physical_att").modal('toggle');
}*/

function editPhysicalAttachment(id)
{
	var attType = $("#edit_physical_att").find(".modal-body").find(".row")
		.find('#Modal_ATT_TYPE').select2('data');

	var quantity = $("#edit_physical_att").find(".modal-body").find(".row")
		.find('#Modal_ATT_QUANTITY').val();

	var description = $("#edit_physical_att").find(".modal-body").find(".row")
		.find('#Modal_ATT_DESCRIPTION').val();

	var newTypeId = attType[0].id;
	var newTypeText = attType[0].text;

	// 🔴 CHECK DUPLICATE TYPE (EXCEPT CURRENT ROW)
	var exists = false;

	$("#attachments-table tbody tr").each(function () {
		var rowId = $(this).attr("id");

		if (rowId !== id) {
			var existingTypeId = $(this).find("#type").data("value");
			if (existingTypeId == newTypeId) {
				exists = true;
				return false; // break
			}
		}
	});

	if (exists) {
		Swal.fire({
			title: new_corr_warning,
			text: resources_type_found || "This attachment type already exists.",
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
		return;
	}
	
	if(quantity == "" || quantity == null){
		Swal.fire({
				title: new_corr_warning,
				text: resource_fill_num,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
			return;
	}

	// ✅ UPDATE CURRENT ROW
	$("#attachments-table").find("#" + id).find("#type").data('value', newTypeId);
	$("#attachments-table").find("#" + id).find("#type").html(newTypeText);

	$("#attachments-table").find("#" + id).find("#quantity").data('value', quantity);
	$("#attachments-table").find("#" + id).find("#quantity").html(quantity);

	$("#attachments-table").find("#" + id).find("#description").data('value', description);
	$("#attachments-table").find("#" + id).find("#description").html(description);

	$("#edit_physical_att").modal('toggle');
}


function saveDocument(draftFlag, stayOnSamePage, callback)
{
	$('.ibox-content').addClass('sk-loading');
	debugger;
	var sectionsJson = JSON.parse($("#sections").val());
	var workflowValue = $("#workflow-list").val();

	if (workflowValue && workflowValue !== "0") {

	    $('#WORKFLOW_ID').val(workflowValue);
	}else{
		$('#WORKFLOW_ID').val('');
	}

	
	var metadata = {};

	metadata=getMetadataofSections(sectionsJson);
	
	/*var existingReferenceNumber = '';
	if($("#category").val() == 'Incoming')
	{
		// Check if document already exists in the system
		existingReferenceNumber = checkDocumentExisting();
	}
	
	var isValid = true;
	if(existingReferenceNumber)
	{
		Swal.fire({
			title: resources_CheckCorrespondence + ' ' + existingReferenceNumber,
			text: resources_CheckCorrespondenceCorrespondences,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: resources_yes,
			cancelButtonText: resources_no,
		}).then(function(result){
			 isValid = true;
			 if(result.value){
				 correspondenchecked = true;
				 $("#form_steps").steps("next");
		     }else if(result.dismiss == 'cancel'){
		         return;
		     }
		});
	}*/
	
	var personConditionValid = true;
	if($("#BELONG_TO_PERSON") && $("#BELONG_TO_PERSON").is(":checked"))
	{
		var personsArr = metadata['extra-section'][0]['PERSONS'];
		if(!personsArr || personsArr.length == 0)
		{
			personConditionValid = false;
		}
	}
	
	if(personConditionValid)
	{
		var isDraft = draftFlag;
		if(!isDraft)
		{
			isDraft = false;
		}
		var data = {documentId: $("#documentId").val(), metadata: JSON.stringify(metadata), isDraft: isDraft};
		
		var canStep;
		$.ajax({
		    type: "POST",
		    url: "Correspondence?C=savedocument",
		    data: data,
		    async: false,
		    dataType: 'json',
		    success: function (result) {
		    	$('.ibox-content').removeClass('sk-loading');
		    	if(result.exists == "true") {
					Swal.fire({
						title: new_corr_warning,
						text: resources_DocumentAlreadyRegistered,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'warning'
					});
					canStep = false;
				}
				else {
					$("#REFERENCE_NUMBER").val(result.referenceNumber);
					$("#referenceNumber").val(result.referenceNumber);
					$("#decisionReferenceNumber").val(result.decisionReferenceNumber);
					
					if(callback)
					{
						callback();
					}
					else
					{
						if(stayOnSamePage) {
							Swal.fire({
								title: resources_done,
								text: resources_SuccessfullySaved,
								showCloseButton: true,
								confirmButtonText: resources_ok,
								icon: 'success'
							});
						}
						else {
							$("#saveDocumentSuccess").html('\u062a\u0645\u0020\u062d\u0641\u0638\u0020\u0628\u064a\u0627\u0646\u0627\u062a\u0020\u0627\u0644\u0645\u0639\u0627\u0645\u0644\u0629\u0020\u0628\u0646\u062c\u0627\u062d ...');
							$("#saveDocumentSuccess").fadeTo(2000, 500).slideUp(500, function() {
								$("#saveDocumentSuccess").slideUp(500);
							});
							canStep = true;
						}
					}
				}
		    }
		});
	}
	else
	{
		$('.ibox-content').removeClass('sk-loading');
		Swal.fire({
			title: new_corr_warning,
			text: resources_PersonsNotFilled,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
		canStep = false;
	}
	
	return canStep;
}

function PrintBarcode()
{
	var language = $('#language').val();

	if($("#REFERENCE_NUMBER").val() != "") {
		var inputValue = "Main";
		var transferId = $('#transferId').val();
		var documentId = $('#documentId').val();
		var nodeId = $('#nodeId').val();
		
		var branchId = document.getElementById("branchId").value;
		var paramNames = "folderId,branchId,transferId";
		var paramValues = documentId + "~~" + branchId + "~~" + transferId;

			 url = "CTSC?C=showbarcodewithimage&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=Barcode_Main_"+language+"&paramNames=" +
						paramNames + "&paramValues=" + paramValues + '&transferId=' + transferId + '&documentId=' + documentId + '&nodeId=' + nodeId + "&ImagePath=false";
	

	
		window.open(url);
	}
	else {
		Swal.fire({
			title: new_corr_warning,
			text: resources_register_first,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
	}
}

function statementReceipt()
{
	/*var link = $("#contextPath").val();
	var folderId = $("#documentId").val();

	var paramNames = "folderCode,link";
	var paramValues = folderId+ ","+link;
	var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
			+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code=statementreceipt&paramNames="
			+ paramNames + "&paramValues="
			+ paramValues;
	window.open(url);*/
	var folderId = $("#documentId").val();
	var date = new Date();
	var res = convertDatess('gregorian', 'ummalqura', date.getFullYear(), date.getMonth() + 1, date.getDate());
	var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];
	var reportName = "reviewCard";
	var type = $("#category").val();
	if (type == 'Outgoing') {
		reportName += "_out";
	} else if (type == 'Internal') {
		reportName += "_int";			
	}
	var paramNames = "folderCode,currentHijriDate";
	var paramValues = folderId + "~~" + currentHijriStr;
	var url = "CTSC?C=showreport&UseFM=yes&output=PDF" +
		"&SignatureInfo=false&UserInfo=false&ImagePath=false&code=" +
		reportName + "&paramNames=" + paramNames + "&paramValues=" +
		paramValues;
	window.open(url);
}

function clearForm()
{
	$(".section").each(function() {
		$(this).find("input[type=text], textarea").val("");
		$(this).find("select").val("");
		$(this).find("select").trigger('change');
		$(this).find(".summernote").summernote('code', '');
		
		$("#links-table tbody").empty();
		$("#attachments-table tbody").empty();
		$("#persons-table tbody").empty();
	});
}

function loadAttachments() {
	
	var url = 'Correspondence?C=getdocumentattachements';
	var data = {
		token: $("#Token").val(),
		documentId: $("#documentId").val(),
		transferId: $("#transferId").val(),
		viewMode: 'Inbox',
		onlyTransferAttachments: ''
	};
	
	$('.ibox-content').addClass('sk-loading');
	
	return $.ajax({
		url: url,
		type: "POST",
		data: data
	}).then(function (result) {
		var folders = result.GetDocumentAttachementsResult;

		$('.attachments-set > div').not('div:first').remove();
		
		for (var i = 0; i < folders.length; i++) {
			var isFirstFolder = false;
			if(i == 0)
				isFirstFolder = true;
			drawFolder(folders[i].key, folders[i].tag, isFirstFolder, folders[i].attachments.length);
		}
		
		for (var i = 0; i < folders.length; i++) {
			var attachments = folders[i].attachments;
			for(var j=0; j<attachments.length; j++) {
				var fileName = attachments[j].Name;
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
				var attachmentId = attachments[j].Id;
				var attachmentType=attachments[j].attachmentType;
				var approvalStatus=attachments[j].APPROVAL_STATUS;
				var serial=attachments[j].SERIAL;
				var isApproveRequired="false";
				if(serial!=null && serial!="" && (approvalStatus==null || approvalStatus=="" || (approvalStatus !=null && approvalStatus=="false"))){
					isApproveRequired="true";
				}
				var attachmentDiv = getAttachmentDiv(fileName, extensionIconClass, attachDate, itemId, attachmentId, attachmentType, attachments[j].branch, attachments[j].createdByUser, attachments[j].createdByDept,isApproveRequired);
				allAttachments.push({"parentTag": attachments[j].ParentAttachmentId, "date": attachDate, "div": attachmentDiv});
			}
		}
		drawAttachments(sortBy);
		$('.ibox-content').removeClass('sk-loading');
	});
}

function getAttachmentDiv(fileName, extensionIconClass, attachDate, itemId, attachmentId, attachmentType, branchName, createdByUser, attachmentCreatedByDept,isApproveRequired) {
	var html = '<div class="col-lg-3 file-box">' + 
			'<div class="file">' + 
				'<ul class="list-unstyled file_actions">';
				
	var isPrintPermission = $("#cts_is_print_permission").val();
	if(isPrintPermission == 'true') {
		html=html + '<li title="test">' + 
						'<span class="btn btn-secondary" onclick="PrintWithAnnotations(' + itemId +','+attachmentId+ ')" title="\u0637\u0628\u0627\u0639\u0629"><i class="fa fa-print"></i></span>' +
					'</li>';
	}
	
	var usercode = $("#Token").val();
	if(createdByUser == usercode)
	{
		html = html + '<li title="'+new_corr_delete+'">' +
		'<span class="btn btn-danger" title="'+new_corr_delete+'" onclick="deleteAttachment(' + attachmentId + ')"><i class="fa fa-trash-o"></i></span>' +
		'</li>' +
		'<li title="'+new_corr_update+'">' +
			'<span class="btn btn-primary" title="'+new_corr_update+'" onclick="renameAttachment(' + attachmentId + ')"><i class="fa fa-edit"></i></span>' +
		'</li>';
	}
	
	html=html +
//	'<li title="test">' +
//						'<span class="btn btn-warning" title="'+new_corr_snd_post+'"><i class="fa fa-envelope-o"></i></span>' +
//					'</li>' +
					'<li title="test">' +
						'<span class="btn btn-success" onclick="openViewer(' + itemId + ', ' + attachmentId + ', '+isApproveRequired +')" title='+new_corr_display+'><i class="fa fa-eye"></i></span>' +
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
					'<div class="file-name">' +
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

function drawFolder(folderName, folderTag, isFirstFolder, numAttachments) {

	var showClass = "";
	var emptyMsg = "";
	
	if(isFirstFolder){
		showClass = " show";
	}
	
	if(numAttachments == 0 || numAttachments == ""){
		emptyMsg = '<div class="col-md-12"><p class="sysMsg text-muted"><i class="fa fa-exclamation-circle"></i> ' + resources_empty_items + '</p></div>';
	}
	
	var div = '<div class="row">' +
		'<div class="col-md-12">' +
			'<a data-toggle="collapse" aria-expanded="' + isFirstFolder + '" href="#faq' + folderTag + '" class="faq-question"  aria-controls="faq' + folderTag + '"><span>' + folderName + '</span>&nbsp;<small class="label label-warning">' +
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
	 
	$(".attachments-set").append(div);
	
	if(folderTag == "1S" && numAttachments == 0){
		$("#OriginalAttachNum").val("0") ;
	}

}

function drawAttachments() {
	$(".attachments-set .panel-collapse > .row").empty();
	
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
		$('.file-box').removeClass('col-lg-3');
		$('.file-box').addClass('col-lg-12');
	}
	else {
		$('.file-box').removeClass('col-lg-12');
		$('.file-box').addClass('col-lg-3');
	}
}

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

  window.open(filewithPath);
 
          },
  error: function(XMLHttpRequest, textStatus, errorThrown) {
	
  }

	  });
}

function refreshAttachments() {

	allAttachments = [];
	return loadAttachments(); // return keyword is used to finish the "when" clause in UploadForm.js(UploadSuccess)
}

function fillAttachmentStructures(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	
	var result = JSON.parse($("#AttachStruc").val());	    	
	var structures = [];	
	for (var i = 0; i < result.length; i++) {	
		var structure = result[i].Text;			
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
}

function fillAttachmentTypes() {
	
	var result = JSON.parse($("#AttachTypes").val());	    	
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
			
}

function LoadWorkspace(transferId , documentId)
{
	var documentCategory = document.getElementById("category").value;
	if($(window.parent.document).find("#iframe_container")[0])
		$(window.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+documentCategory+"&nodeId=30210&SearchPage=true";//Here using Node Id of Sent 
	else // in case of transfer from draft
		$(window.parent.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+documentCategory+"&nodeId=30210&SearchPage=true";//Here using Node Id of Sent 

}


function openLatestAttachmentInViewer() {
	var documentId = $("#documentId").val();
	var token = $("#Token").val();
	var transferId = $("#transferId").val();
	
	$.ajax({
		url: 'WorkspaceServlet?C=getattachmentdetailsbydocumentid&token='+token+'&documentId=' + documentId+'&transferId='+transferId,
		type: "POST",
		async: false
	}).then(function (result) {
		
		var itemId = result.itemId;
		var attachmentId = result.attachmentId;
		var isApproveRequired = result.isApproveRequired;
		if(itemId != '' && attachmentId != '')
		{
			var mode = "Inbox";//GetQueryString('mode');
			//var language = $('#LanguageHidden').val().toLowerCase();
			var language = $('#language').val();
			//var viewMode = document.getElementById('ViewModeHidden').value;
			var viewMode = "";
			//url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId=" + itemId + "&AttachmentId=" + attachmentId +
			url = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId=" + itemId + "&AttachmentId=" + attachmentId +
			"&UserToken=" + token + "&Language=" + language + "&documentMode='" + mode + "'&folderId=" + documentId +
			"&transferId=" + $('#TransferIdHidden').val() + "&comingFrom='MainViewer'&viewMode='" + viewMode + "'" +
			"&documentCategory=" + $("#category").val() + "&isApproveRequired=" + isApproveRequired;
			document.getElementById("iframe_container_inside").src = url;
		}
	});
}


function createLetter()
{
	debugger;
	if ($("#DRAFT_APPROVE_DEPT").val() != null && $("#DRAFT_APPROVE_DEPT").val().trim() !== "") {
	saveDocument(false,true, createLetterCallback);
	} else {
				swal.fire({
							title: resource_draft_approve_dept,
					//		text: ,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'error'
						});
			}
}

function createLetterCallback(){

	$('.ibox > .ibox-content').addClass('sk-loading');
	var sectionsJson = JSON.parse($("#sections").val());
	var metadata = {};
	metadata=getMetadataofSections(sectionsJson);
	var MULTIPLE_LETTER=$("#MULTIPLE_LETTER").is(":checked");
	var data = {documentCategoryId: $("#documentCategoryId").val(), 
	             templateView:$("#folderView").val(),
	             documentId: $('#documentId').val() ,
			transferId: $("#transferId").val(),
			MULTIPLE_LETTER: MULTIPLE_LETTER,
			recipientEntitiesCount: recipientEntitiesCount,
	     	metadata: JSON.stringify(metadata)  };
	$.ajax({
		type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
		url         : 'TemplateManagementServlet?C=createletter', // the url where we want to POST
		data        :data, // our data object
		dataType: 'json',
	}).then(function (data) {

		$('.ibox > .ibox-content').removeClass('sk-loading');
		swal.fire({
			title: new_corr_scss_title,
			text: new_corr_create_letter,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'success'
		});
		openViewer(data.itemId, data.attachmentId,data.approvalStatus);
	});
		
}

function deleteAttachment(attachmentId) {	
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
				type: 'POST'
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

function checkDocumentExisting(){
	
	var existingReferenceNumber = '';
	var externalReferenceNumber=$('#EXTERNAL_REFERENCE').val();
	var EXTERNAL_REF_DATE_HIJRI=$('#EXTERNAL_REF_DATE_HIJRI').val();
	var sendingEntity=$('#SOURCE').val();
    var date = new Date();
	var currentHijriDate = gregorianHijriConvertt( date.getDate(),date.getMonth()+1, date.getFullYear());
	var hijriYear = currentHijriDate.year;
	var res; 
	var data = {externalReferenceNumber: externalReferenceNumber ,
			  	  EXTERNAL_REF_DATE_HIJRI : EXTERNAL_REF_DATE_HIJRI, 
			  	  hijriYear: hijriYear,
			  	  sendingEntity : sendingEntity};
	  $.ajax({
		   url: "Correspondence?C=checkdocumentexisting",
		   type: "POST",
		   data: data,
		   async: false,
		   success: function(data) {
			   existingReferenceNumber = data;
	   	 	}
	  });
	  
	return existingReferenceNumber;
}




// for scanner -- MKAMAL
function openScanner(){
	var DocumentId=$("#documentId").val();
	var FolderId=$("#manageFolderId").val();
	var DocumentCategory=$("#documentId").val();
	var transferId=$("#transferId").val();
	
	$('#scannerModal').modal();
	
	var url = "ShowPage?Template=apps/ects/scanner/ScanForm.html&UseFM=yes&DocumentId=" + DocumentId + "&FolderId=" + FolderId + "&DocumentCategory=" + DocumentCategory + "&TransferId=" + transferId + "&time=" + new Date().getTime().toString();
	$('#scannerIframe').attr('src', url);
}

function loadLatestAttachment() {
	var documentId = $('#documentId').val();
	var token = $("#usercode").val();
	var transferId = $("#transferId").val();
	
	$.ajax({
		url: 'WorkspaceServlet?C=getattachmentdetailsbydocumentid&token='+token+'&documentId=' + documentId+'&transferId='+transferId,
		type: "POST",
		async: false
	}).then(function (result) {
		
		var itemId = result.itemId;
		var attachmentId = result.attachmentId;
		var isApproveRequired = result.isApproveRequired;
		//console.log(result);
		if(itemId != '' && attachmentId != '')
		{
			openWizardViewer(itemId, attachmentId,isApproveRequired);
			$('.emptyOverlay').css('display', 'none');
		}
		else
		{
			document.getElementById("iframe_container_inside").src = '';
			$('.emptyOverlay').css('display', 'flex');
		}
	});
}

function openWizardViewer(itemId, attachmentId,isApproveRequired) {
	
	var mode = "Inbox";
	var language = $('#language').val();
	var viewMode = "";
	var documentId = $('#documentId').val();
	var token = $("#usercode").val();
	//var url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes&itemId=" + itemId + "&AttachmentId=" +
	var url = "ShowPage?Template=/apps/ects/pdfjs/pdfjsLatest/webapp/enterprise-viewer.html&UseFM=yes&itemId=" + itemId + "&AttachmentId=" +
	attachmentId + "&UserToken=" + token + "&Language=" + language + "&documentMode='" + mode + "'&folderId=" +
	documentId + "&documentId="+documentId+"&transferId=" + $('#TransferIdHidden').val() +
	"&comingFrom='MainViewer'&viewMode=" + viewMode  + "&isApproveRequired=" + isApproveRequired;
	//console.log()
	document.getElementById("iframe_container_inside").src = url;
}

function addPersonButton() {	
	debugger;
	var nationalId = $("#person-national-id").val();
	var nationalIdText = $("#person-national-id").select2('data')[0].text;
	var isNewPerson = (nationalId == nationalIdText);
	var name = $("#person-name").val();
	var mobile = $("#person-mobile").val();
	var nationality = $("#nationality").select2('data')[0].text;
	
	// 🔴 CHECK IF NATIONAL ID ALREADY EXISTS
	var exists = false;
	$("#persons-table tbody tr").each(function () {
		var existingNationalId = $(this).find("td[id^='nationalId_']").text().trim();
		if (existingNationalId === nationalIdText) {
			exists = true;
			return false; // break loop
		}
	});

	if (exists) {
		Swal.fire({
			title: new_corr_warning,
			text: resources_person_already_added || "This person is already added.",
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
		return;
	}
	if(nationalIdText && name && nationality) {
		if(nationalIdText.length != 10 || !$.isNumeric(nationalIdText)) {
			Swal.fire({
				title: new_corr_warning,
				text: resources_national_id_length,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
		}
		else if(mobile && (mobile.length != 10 || !$.isNumeric(mobile))) {
			Swal.fire({
				title: new_corr_warning,
				text: resources_mobile_length,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
		}
		else {
			addPerson(nationalIdText, name, mobile, nationality, isNewPerson, nationalId)
		}
	}
	else {
		Swal.fire({
			title: new_corr_warning,
			text: resources_fill_person_info,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
	}
}

function addPerson(nationalId, name, mobile, nationality, isNewPerson, id) {
	debugger;
	var citizenId;
	if(isNewPerson == true) {
		var data = {
			id:id,
			nationalId: nationalId,
			name: name,
			mobile: mobile,
			nationality: nationality
		};
		
		$.ajax({
		    type: "POST",
		    url: "Correspondence?C=savecitizen",
		    data: data,
		    async: false,
		    dataType: 'json',
		    success: function (result) {
				$("#person-national-id").select2('destroy');
				$("#person-national-id").remove();
				citizenId = result;
				initializeCitizensList();
		    }
		});
	}
	else {
		citizenId = id;
	}
	
	var index = $("#persons-table").find("tbody").find('tr').length + 1;
	debugger;
			var record = "<tr id='person_" + index + "' citizen-id='" + citizenId + "'>" +
			    "<td id='nationalId_" + index + "'>" + nationalId + "</td>" +
			    "<td id='name_" + index + "'>" + name + "</td>" +
			    "<td id='mobile_" + index + "'>" + (mobile == null ? "" : mobile) + "</td>" +
			    "<td id='nationality_" + index + "'>" + nationality + "</td>";
			
			if ($("#canupdateperson").val() === "true" || $("#canupdateperson").val() == true) {
			
			    record += "<td>" +
			        "<a onclick=\"openEditPersonModal('" + citizenId + "', '" + index + "')\" class='editUpdateBtn editBtn ml-2'>" +
			        "<i class='fa fa-pencil fa-lg' data-toggle='tooltip' title='" + new_corr_update + "'></i></a>" +
			
			        "<a onclick=\"deletePerson('" + index + "')\" class='deleteBtn'>" +
			        "<i class='fa fa-trash-o fa-lg' data-toggle='tooltip' title='" + new_corr_delete + "'></i></a>" +
			        "</td>";
			
			} else {
			
			    record += "<td>" +
			        "<a onclick=\"deletePerson('" + index + "')\" class='deleteBtn'>" +
			        "<i class='fa fa-trash-o fa-lg' data-toggle='tooltip' title='" + new_corr_delete + "'></i></a>" +
			        "</td>";
			}
			
			record += "</tr>";

	$("#persons-table").find("tbody").append(record);
	$("#person-national-id").val("-1").trigger('change.select2');;
	$("#person-name").val("");
	$("#person-mobile").val("");
	$("#nationality").val("1").trigger('change.select2');
}
function updatePerson() {
	debugger;
	var citizenId = $("#edit-citizen-id").val();
    var index = $("#edit-row-index").val();

    var nationalId = $("#edit-national-id").val();
    var name = $("#edit-name").val();
    var mobile = $("#edit-mobile").val();

	var nationality = $("#edit-nationality option:selected").text(); // TEXT


    if(!nationalId || !name || !nationality){
        Swal.fire({
            title: new_corr_warning,
            text: resources_fill_person_info,
            icon: 'warning'
        });
        return;
    }
if(nationalId.length != 10 || !$.isNumeric(nationalId)) {
			Swal.fire({
				title: new_corr_warning,
				text: resources_national_id_length,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
			return;
		}
		 if(mobile && (mobile.length != 10 || !$.isNumeric(mobile))) {
			Swal.fire({
				title: new_corr_warning,
				text: resources_mobile_length,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
			return;
			}

    var data = {
        id: citizenId,
        nationalId: nationalId,
        name: name,
        mobile: mobile,
        nationality: nationality
    };
		
		
		$.ajax({
		    type: "POST",
		    url: "Correspondence?C=savecitizen",
		    data: data,
		    async: false,
		    dataType: 'json',
		    success: function (result) {
			$("#person-national-id").select2('destroy');
				$("#person-national-id").remove();
				citizenId = result;
				initializeCitizensList();
		    }
		});
		$("#nationalId_" + index).text(nationalId);
            $("#name_" + index).text(name);
            $("#mobile_" + index).text(mobile);
            $("#nationality_" + index).text(nationality);

            $("#editPersonModal").modal("hide");

            Swal.fire({
                title: resources_done,
				text: resources_SuccessfullySaved,
				showCloseButton: true,
				confirmButtonText: resources_ok,
				icon: 'success'
            });

}


function openEditPersonModal(citizenId, index) {

    var nationalId = $("#nationalId_" + index).text();
    var name = $("#name_" + index).text();
    var mobile = $("#mobile_" + index).text();
    var nationality = $("#nationality_" + index).text();

    $("#edit-citizen-id").val(citizenId);
    $("#edit-row-index").val(index);

    $("#edit-national-id").val(nationalId);
    $("#edit-name").val(name);
    $("#edit-mobile").val(mobile);

    var option = new Option(nationality, nationality, true, true);
    $("#edit-nationality").empty().append(option).trigger('change');

    $("#editPersonModal").modal("show");
}

function initEditNationality() {

    var add = new LinkControl(window, document);
    add.setCtrlType('autocomplete');
    add.setLinkType('autocomplete');
    add.setName('edit-nationality');
    add.setParent($("#edit-nationality-block"));
    add.setDBName('CTS');
    add.setTableName('LKP_NATIONALITY');
    add.setMinimumInputLength(0);

    if (language === 'ar' || language === 'AR') {
        add.setSrcFields('NATIONALITY');
    } else {
        add.setSrcFields('NATIONALITY_EN');
    }

    add.setReturnField('DKEY');
	
	var selectedValues = [];
	var selectedValue = {};
	selectedValue['1'] = '\u0633\u0639\u0648\u062f\u064a';
	selectedValues[0] = selectedValue;
	
	add.setSelectedValues(selectedValues);
    add.initiate();
}




function deletePerson(index) {
	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: "\u0646\u0639\u0645\u060c\u0020\u0627\u062d\u0630\u0641\u0021",
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			if($("#persons-table").find("#person_" + index)) {
				$("#persons-table").find("#person_" + index).remove();
			}
		}
	})
}
var duedatetemp;
function changeDueDate()
{
	debugger;
	var fieldToAdjust = $("#FOLDER_DUEDATE");
	if($("#PRIORITY"))
	{
		var numberOfDays = $("#PRIORITY").select2('data')[0].nbdays;
		console.log(numberOfDays);
		if(numberOfDays!="-1"){
			var dat = new Date();
			var startDate = dat.setDate(dat.getDate() + parseInt(numberOfDays)); 
			var dateString = '';
			var days = dat.getDate();
			if (days.toString().length < 2) days = '0' + days;
			var month = dat.getMonth()+1;
			if (month.toString().length < 2) month = '0' + month;
			var year = dat.getFullYear();
			console.log(fieldToAdjust.val());
			$("#folderDuedate").val(days+"-"+month+"-"+year);
			duedatetemp = $("#folderDuedate").val();
			fieldToAdjust.val(days+"/"+month+"/"+year);					
			fieldToAdjust.change();
			
		}else{
			fieldToAdjust.val("");
			fieldToAdjust.change();
		}
	}
}

function addCaseButton() {
	var caseNumber = $("#case-number").val();
	var caseDate = $("#case-date").val();
	var caseSubject = $("#case-subject").val();
	
	if(caseNumber && caseDate && caseSubject) {
		addCase(caseNumber, caseDate, caseSubject)
	}
	else {
		Swal.fire({
			title: new_corr_warning,
			text: resources_fill_case_info,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
	}
}

function addCase(caseNumber, caseDate, caseSubject) {
	var index = $("#cases-table").find("tbody").find('tr').length + 1;
	
	var record = "<tr id='case_" + index + "'>"+
					"<td id='caseNumber_" + index + "'>" + caseNumber + "</td>"+
					"<td id='caseDate_" + index + "'>"+ caseDate +"</td>"+
					"<td id='caseSubject_" + index + "'>"+ caseSubject +"</td>"+
					"<td>"+
						"<a onclick=\"deleteCase('"+index+"')\" class='deleteBtn' data-toggle='modal'><i class='fa fa-trash-o fa-lg' data-toggle='tooltip' title='"+new_corr_delete+"'></i></a>" +
					"</td>"+
				 "</tr>";
	$("#cases-table").find("tbody").append(record);
	//
	$("#case-number").val("");
	$("#case-date").val("");
	$("#case-subject").val("");
}

function deleteCase(index) {
	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: "\u0646\u0639\u0645\u060c\u0020\u0627\u062d\u0630\u0641\u0021",
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			if($("#cases-table").find("#case_" + index)) {
				$("#cases-table").find("#case_" + index).remove();
			}
		}
	})
}

function viewTransfer(documentId) {
	var documentCategory = document.getElementById("category").value;
	$('#viewCorrespondenceModal').modal();
	$('#iframe_container_inside_correspondence').attr('src', "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId=&documentId="+documentId+"&documentCatgeory="+documentCategory+"&nodeId=30210&SearchPage=true" );
}

function clearSearchLinkForm() {
	$("#LINKED_FOLDER_TYPE_add").val(1).trigger('change.select2');
	$("#LinkCorrespondence").prop('checked', false);
	$("#externalOrganizationsList").val('').trigger('change');
	$("#externalOrganizationsList").empty().trigger('change');
}

function loadDocument(documentId) {
	var data = {documentId: documentId, category: $("#category").val()};
	
	$.ajax({
	    type: "POST",
	    url: "Correspondence?C=getdocumentbyid",
	    data: data,
	    async: false,
	    dataType: 'json',
	    success: function (result) {
		debugger;
	    	var documentData = result["result"];
//			$("#REFERENCE_NUMBER").val(documentData.REFERENCE_NUMBER);
			$("#SERVICE_TYPE").val(documentData.SERVICE_TYPE).trigger('change.select2');
			
			$('#MAIN_SUBJECT').empty().trigger("change");
			var subjectOption = new Option(documentData.SUBJ_NAME_AR, documentData.MAIN_SUBJECT, false, false);
			$('#MAIN_SUBJECT').append(subjectOption).trigger('change');
			
			$("#LABEL").val(documentData.LABEL);
			$("#SECRECY").val(documentData.SECRECY).trigger('change.select2');
			$("#PRIVACY").val(documentData.PRIVACY).trigger('change.select2');
			$("#IMPORTANCE").val(documentData.IMPORTANCE).trigger('change.select2');
			$("#PRIORITY").val(documentData.PRIORITY).trigger('change.select2');
			$("#FOLDER_DUEDATE").val(documentData.FOLDER_DUEDATE);
			$("#FOLDER_HIJRIDUEDATE").val(documentData.FOLDER_HIJRIDUEDATE);
			$("#ATTACHMENT_DESCRIPTION").val(documentData.ATTACHMENT_DESCRIPTION);
			documentData.ATTACHMENT_DESCRIPTION == "1" ? $('#ATTACHMENT_DESCRIPTION').prop('checked', true) : $('#ATTACHMENT_DESCRIPTION').prop('checked', false);
//			$("#EXTERNAL_REFERENCE").val(documentData.EXTERNAL_REFERENCE);
//			$("#EXTERNAL_REF_DATE_HIJRI").val(documentData.EXTERNAL_REF_DATE_HIJRI);
//			$("#EXTERNAL_REF_DATE").val(documentData.EXTERNAL_REF_DATE);
			$("#CCINTERNAL").val(documentData.CCINTERNAL);
			$("#CCEXTERNAL").val(documentData.CCEXTERNAL);
			$("#SENDING_TYPE").val(documentData.SENDING_TYPE).trigger('change.select2');
			
			$('#SOURCE').empty().trigger("change");
			var sourceOption = new Option(documentData.SOURCE_AR, documentData.SOURCE, false, false);
			$('#SOURCE').append(sourceOption).trigger('change');
			
			$('#TARGET').empty().trigger("change");
			var targetOption = new Option(documentData.TARGET_AR, documentData.TARGET, false, false);
			$('#TARGET').append(targetOption).trigger('change');
			
			$('#BODY').val(documentData.BODY);
			$('#summernote_BODY').froalaEditor('html.set', documentData.BODY);
	    }
	});
}



function initializeWorkflowsList() {
	
	$('#workflow-list').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 0,
		ajax: {
			url: "WorkflowManagementServlet?C=getworkflowsbyuserenabled",
			params: {
				contentType: 'application/json; charset=utf-8'
			},
			dataType: 'json',
			type: 'POST',
			delay: 150,
			data: function (params) {
				var query = {
					search: params.term,
					page: params.page || 1
				}
				return query;
			},
			processResults: function (result) {

				workflows = [];
				workflows.push({
					id: '0',
					text: resources_General,
					selected: true
				});
				for (var i = 0; i < result.length; i++) {
					workflows.push({
						id: result[i].DKEY,
						text: result[i].NAME,
						value: true
					});
				}
				return {
					results: workflows
				};
			}
		}
	})
	.on("select2:select", function(e) {
		var data = e.params.data;
	    var workflowId = data.id;
	});
}



