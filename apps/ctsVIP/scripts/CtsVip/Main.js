﻿var receipients = [];
var showPage = "ShowPage?Template=apps/ctsVIP/templates/";

var currentDocIsInViewMode = false;//bea - to show confirmation message upon opening a view mode correspondence

$(document).ready(function () {
	//bea - issue 654 - load default departments list >
	var userDefaultDepartment = '';
    var currentDep;
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getctsdepartments',
        cache: false,
        success: function(data) {
			if(data.defaultDepartment != undefined){
				userDefaultDepartment = data.defaultDepartment;
			}
            for(var i = 0; i < data.userDepartments.length; i++) {
                if(data.userDepartments[i]!=null){
					if(data.userDepartments[i].RoleKey.trim() == userDefaultDepartment){
						currentDep = data.userDepartments[i].RoleKey.trim();
					}
					$('#DepartmentInput').append('<option value="'+ data.userDepartments[i].RoleKey.trim() + '">' 
					+ data.userDepartments[i]['RoleName'+$("#LanguageHidden").val()] + '</option>');
                }
            }
            sessionStorage.currentUserDepartment =  currentDep;
			$('#DepartmentInput').val(currentDep);
        }
    });
	$('#confirm_department_change').click(function(){
		var url = document.getElementById("ActionsUrlHidden").value + 'saveuserdepartment';

		$.ajax({
			url: url,
			cache: false,
			async: false,
			data: {'department' : $('#DepartmentInput').val()},
			success: function(data) {
				$('#DepartmentInput').val(data);
			}
		});
    }); 
	/*-- Created by Abd AbuGhazakeh  2019-08-25
	 * 		this section of code using to reload autmaticly page when change select .
	 *  --*/
	$('#DepartmentInput').change(function(){
		var url = document.getElementById("ActionsUrlHidden").value + 'saveuserdepartment';
		$.ajax({
			url:url ,
			cache: false,
			async: false,
			data: {'department' : $('#DepartmentInput').val()},
			success: function(data) {
				$('#DepartmentInput').val(data);
				 $('#form1').submit();
			}
		});
    }); 
	//bea - issue 654 - load default departments list <
    if ($('#DelegatedUserGtIdHidden').val() != "") {
        $(".reportHomeButton").hide();
        $(".bamHomeButton").hide();
        $(".delegationHomeButton").hide();
        $(".reportHomeButton").parent().hide();
        $(".bamHomeButton").parent().hide();
        $(".delegationHomeButton").parent().hide();
    }
    var browserInfo = getBrowserInfo();
    var isFirefox = browserInfo.indexOf("Firefox") != -1 ? true : false;
    if (isFirefox) {
        $(".user-icon").addClass("iconMargin");
        $(".logout-icon").addClass("iconMargin");
    }

    receipients = [];
//	$("#LanguageHidden").val(getQuerystring('Lang'));
    
    if ($("#LanguageHidden").val() == "EN") {
        $("#DefaultLogo").attr('src', "apps/ctsVIP/Resources/Images/ESLogo.png");
        $("#ChangeLanguage > span:nth-child(2)").addClass("activeLanguage");
        /*$("#ChangeLanguage > span:nth-child(1)").on("click", function (e) {
            document.getElementById("SaveLanguageButton").click();
            return false;
        });*/
    }
    else {
        $("#DefaultLogo").attr('src', "apps/ctsVIP/Resources/Images/ESLogoAr.png");
        $("#ChangeLanguage > span:nth-child(1)").addClass("activeLanguage");
        /*$("#ChangeLanguage > span:nth-child(2)").on("click", function (e) {
            document.getElementById("SaveLanguageButton").click();
            e.preventDefault();
            return false;
        });*/
    }


    ResizeMainIframe();
    ResizeMainContainer();
    
    
    
    /*$.ajax({
        url: 'CTSC?C=advancesearchinterfacewithoutent&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
//        FillEntitiesCombos(data);
//        contactsObj = data.Contacts;
//        FillTransferCombos(contactsObj);
    	 var categories = [];
         categories.push({ id: '0', text: " ", selected: true });
        for (var iCategory = 0; iCategory < data.Categories.length ; iCategory++) {
             if (data.Categories[iCategory].Code != 'All' && data.Categories[iCategory].Code != 'Follow Up') {
                 var category = data.Categories[iCategory].Name;
                 if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                     category = data.Categories[iCategory].NameAr;
                 }
                 categories.push({ id: data.Categories[iCategory].Id, text: category });
             }
            
         }
         
        $('#CategoryInput').select2({
 	        data: categories
 	    });
         
       
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });*/
    
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AdvanceSearchInterface&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        //Fill Category Combobox
       /*var htmlCategoryTypes = [];
        htmlCategoryTypes.push({ value: '0', text: " ", selected: true });
        //var htmlCategoryTypes = "<option value='0'>" + resources_CorrType + "</option>";
        for (var iCategory = 0; iCategory < data.Categories.length ; iCategory++) {
           //if (data.Categories[iCategory].Id == 1 || data.Categories[iCategory].Id == 7 || data.Categories[iCategory].Id == 5) {
        	
        	if( data.Categories[iCategory].Name != 'All')
        	{
        		var category = data.Categories[iCategory].Name;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    category = data.Categories[iCategory].NameAr;
                }
                var obj = { value: data.Categories[iCategory].Name, text: category };
                htmlCategoryTypes.push(obj);
        	}
                //htmlCategoryTypes += "<option value=" + data.Categories[iCategory].Id + ">" + category + "</option>";
            //}
        }
        htmlCategoryTypes.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });
        */
        
    	   //$('#CorrespondenceTypeInput').html(htmlCategoryTypes);
        /*  $('#CorrespondenceTypeInput').scombobox({
              placeholder: resources_allCorresType,
              data: htmlCategoryTypes,
              beforeOpen: function () {
                  ScomboboxRelativeToParent(this);
              }
          });*/
    	
       
        
     
       
        //Fill Receiving Entities Combobox
      /*  var htmlReceivingEntities = [];
        htmlReceivingEntities.push({ value: '0', text: resources_ReceivingEntity, selected: true });
        //var htmlReceivingEntities = "<option value='0'>" + resources_ReceivingEntity + "</option>";
        for (var i = 0; i < data.Entities.length ; i++) {
            if (data.Entities[i].ForGrouping != true && data.Entities[i].IsCustomStructure != true && data.Entities[i].IsContact != true) {
                var name = data.Entities[i].FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    name = data.Entities[i].FullNameAr;
                }
                var obj = { value: data.Entities[i].GctId, text: name };
                htmlReceivingEntities.push(obj);
                //htmlReceivingEntities += "<option value=" + data.Entities[i].GctId + ">" + name + "</option>";
            }
        }*/
        
        /*htmlReceivingEntities.sort(function (a, b) {
            return ((a.text).trim()).localeCompare((b.text).trim());
        });*/
       /* $('#ReceivingEntitiesInput').html(htmlReceivingEntities);
        $('#ReceivingEntitiesInput').scombobox();*/
      /*  $('#ReceivingEntitiesInput').scombobox({
        	sort: false,
            sortAsc: false,
            placeholder: resources_ReceivingEntity,
            data: htmlReceivingEntities,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });*/
        
     
      
        //Fill Sending Entities Combobox
       /* var htmlSendingEntities = [];
        htmlSendingEntities.push({ value: '0', text: resources_SendingEntity, selected: true });
        //var htmlSendingEntities = "<option value='0'>" + resources_SendingEntity + "</option>";
        for (var i = 0; i < data.Entities.length ; i++) {
            if (data.Entities[i].ForGrouping != true && data.Entities[i].IsCustomStructure != true && data.Entities[i].IsContact != true) {
                var name = data.Entities[i].FullName;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    name = data.Entities[i].FullNameAr;
                }
                var obj = { value: data.Entities[i].GctId, text: name };
                htmlSendingEntities.push(obj);
                //htmlSendingEntities += "<option value=" + data.Entities[i].GctId + ">" + name + "</option>";
            }
        }
        $('#SendingEntitiesInput').html(htmlSendingEntities);
        $('#SendingEntitiesInput').scombobox({
        	sort: false,
            sortAsc: false,
            placeholder: resources_SendingEntity,
            data: htmlSendingEntities,
            beforeOpen: function () {
                ScomboboxRelativeToParent(this);
            }
        });
*/
       

       
       
       
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    RefreshCounterLabels();
    $("#FromDateInput").attr("placeholder", resources_FromRegisterDate);
    $("#ToDateInput").attr("placeholder", resources_ToRegisterDate);
    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
        $("#arabicTitle").removeClass("hidden");
        $("#englishTitle").addClass("hidden");
        $("#englishTitle").removeClass("DisplayBlock");
    } else {
        $("#englishTitle").removeClass("hidden");
        $("#arabicTitle").addClass("hidden");
        $("#arabicTitle").removeClass("DisplayBlock");
    }

    // SAUVIPUPDATE start
    $(".gridContainerFilter").on("click",".dropdown-menu li",function(){
        $(".gridContainerFilter .dropdown-menu li").removeClass("active");
        $(this).addClass("active");
        $(this).parent().parent().find("a span:first").html($(this).find("a").html());
    })
    // SAUVIPUPDATE end
    FillInternal();
});

function getBrowserInfo() {
    var ua = navigator.userAgent, tem,
    M = ua.match(/(opera|chrome|safari|firefox|msie|trident(?=\/))\/?\s*(\d+)/i) || [];
    if (/trident/i.test(M[1])) {
        tem = /\brv[ :]+(\d+)/g.exec(ua) || [];
        return 'IE ' + (tem[1] || '');
    }
    if (M[1] === 'Chrome') {
        tem = ua.match(/\b(OPR|Edge)\/(\d+)/);
        if (tem != null) return tem.slice(1).join(' ').replace('OPR', 'Opera');
    }
    M = M[2] ? [M[1], M[2]] : [navigator.appName, navigator.appVersion, '-?'];
    if ((tem = ua.match(/version\/(\d+)/i)) != null)
        M.splice(1, 1, tem[1]);
    return M.join(' ');
}

function RefreshCounterLabels() {
 	
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCount&type=All&filter=token=' + document.getElementById("TokenHidden").value
//    }).then(function (data) {
//        document.getElementById("IncCountLabel").innerText = data;
//        document.getElementById("IncCountLabelMenu").innerText = data;
//    }).fail(function (xhr) {
//        Alert(resources_CallFailed);
//        HideMask();
//    });
    
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCount&type=All&token=' + document.getElementById("TokenHidden").value
//    }).then(function (data) {
//        document.getElementById("OutCountLabel").innerText = data;
//        document.getElementById("OutCountLabelMenu").innerText = data;
//    }).fail(function (xhr) {
//        Alert(resources_CallFailed);
//        HideMask();
//    });
    
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCount&type=All&token=' + document.getElementById("TokenHidden").value
//    }).then(function (data) {
//        document.getElementById("IntCountLabel").innerText = data;
//        document.getElementById("IntCountLabelMenu").innerText = data;
//    }).fail(function (xhr) {
//        Alert(resources_CallFailed);
//        HideMask();
//    });
	var deptt=sessionStorage.currentUserDepartment;
	var usercode = document.getElementById("UserCodeHidden").value;
    var filter = "user";
    
    $.ajax({
    	url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCounter&type=All&filter='+filter+'&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
    	document.getElementById("MyDocumentsCountLabel").innerText = data;
    	document.getElementById("MyDocumentsCountLabelMenu").innerText = data;
    }).fail(function (xhr) {
    	Alert(resources_CallFailed);
    	HideMask();
    });

    filter =  'role' ;
    // SAUVIPUPDATE start
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCounter&type=All&filter='+filter+'&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        document.getElementById("AllCountLabel").innerText = data;
        document.getElementById("AllCountLabelMenu").innerText = data;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    // SAUVIPUPDATE end

    /*$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCount&type=Decision&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        document.getElementById("DecCountLabel").innerText = data;
        document.getElementById("DecCountLabelMenu").innerText = data;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCount&type=Regulation&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        document.getElementById("RegCountLabel").innerText = data;
        document.getElementById("RegCountLabelMenu").innerText = data;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCount&type=Circular&token=' + document.getElementById("TokenHidden").value
    }).then(function (data) {
        document.getElementById("CircCountLabel").innerText = data;
        document.getElementById("CircCountLabelMenu").innerText = data;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });*/
    
    var dat = {};
    dat.token = document.getElementById("TokenHidden").value;
    dat.transferPurposeId = 32;
    dat.filter="user"
    var postedData = JSON.stringify(dat);
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCounter',
        data: JSON.parse(postedData),
        processData: true
    }).then(function (result) {
        document.getElementById("SignatureMailCountLabel").innerText = result;
        document.getElementById("SignatureMailHomeCountLabel").innerText = result;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });

    var dataTwo = {};
    dataTwo.token = document.getElementById("TokenHidden").value;
    dataTwo.transferPurposeId = 33;
    dataTwo.filter="user"
    var postedData = JSON.stringify(dataTwo);
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCounter',
        data: JSON.parse(postedData),
        processData: true
    }).then(function (result) {
        document.getElementById("GuidelineMailCountLabel").innerText = result;
        document.getElementById("GuidelineMailHomeCountLabel").innerText = result;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    
    var dataThree = {};
    dataThree.token = document.getElementById("TokenHidden").value;
    dataThree.transferPurposeId = 34;
    dataThree.filter="user"
    var postedData = JSON.stringify(dataThree);
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCounter',
        data: JSON.parse(postedData),
        processData: true
    }).then(function (result) {
        document.getElementById("ForStudeyMailCountLabel").innerText = result;
        document.getElementById("ForStudeyMailHomeCountLabel").innerText = result;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
    
    var dataFour = {};
    dataFour.token = document.getElementById("TokenHidden").value;
    dataFour.transferPurposeId = 35;
    dataFour.filter="user"
    var postedData = JSON.stringify(dataFour);
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'GetInboxTasksCounter',
        data: JSON.parse(postedData),
        processData: true
    }).then(function (result) {
        document.getElementById("ToViewMailCountLabel").innerText = result;
        document.getElementById("ToViewMailHomeCountLabel").innerText = result;
    }).fail(function (xhr) {
        Alert(resources_CallFailed);
        HideMask();
    });
}

function isBreakpoint(alias) {
    return $('.device-' + alias).is(':visible');
}

$(window).resize(function () {
    ResizeMainContainer();
    if ($("#MainIframe").is(':visible')) {
        $("#LogoContainer").hide();
    }
    else {
        $("#LogoContainer").show();
    }
    if (isBreakpoint('xs')) {
        $('.FromDateInputContainer').detach().insertBefore(".ToDateInputContainer");
        $('.MailboardButtons').removeClass('MarginRow');
    }
    else {
        $('.FromDateInputContainer').detach().insertBefore(".TagsInput");
        $('.MailboardButtons').addClass('MarginRow');
    }
});

/*$("#MailboardSearch, #CorrespondenceTypeInput scombobox-display, #ReceivingEntitiesInput scombobox-display").keypress(function (e) {
    var key = e.which;
    if (key == 13)  // the enter key code
    {
        Search();
        return false;
    }
});*/

$('.mainContentContainer').on('scroll', function () {
    $('.calendars-popup').hide();
    $(".scombobox").scombobox('close');
});

function ResizeMainIframe() {
    if ($("#MainIframe").attr("src") == "" || $("#MainIframe").attr("src") == undefined) {
        $("#MailboardButtons, #MainIframe, #MailboardSearch,#MailboardDelegation").fadeOut("medium").promise().done(function () {
            $("#HomePageButtons").fadeIn("medium").promise();
        });
    }
}

function ResizeMainContainer() {
    var height = document.getElementById('header').clientHeight + document.getElementById('footer').clientHeight + document.getElementById('LogoContainer').clientHeight+6;
    if (navigator.appName == 'Microsoft Internet Explorer' ||  !!(navigator.userAgent.match(/Trident/) || navigator.userAgent.match(/rv:11/)) || (typeof $.browser !== "undefined" && $.browser.msie == 1))
    {
      height = $("#header").height();
    }
    $("#MainContentContainer").css("height", "calc(100% - " + height + "px)");
}

function LogoutConfirmation() {
    ShowConfirmation(resources_Title, resources_LogoutConfirmation, function () { Logout(); }, null, true);
}

function Logout() {
	 window.open("logout?redirect=start","_self");
//    
//    GetHomeParentWindow(window).ShowMask();
//    window.location = "WriteCookie?CookieName=usercode&CookieValue=&MaxAge=1&redirect=ShowPage?Template=apps/ctsVIP/templates/Login.html";
//    GetHomeParentWindow(window).HideMask();

/*    $.ajax({
        url: document.getElementById("AuthenticationUrlHidden").value + 'Logout&userToken=' + document.getElementById("TokenHidden").value
    }).then(function () {
        GetHomeParentWindow(window).HideMask();
        window.location = showPage+"Login.html";
    }).fail(function () {
        GetHomeParentWindow(window).HideMask();
    });
*/
    }

//function ShowUserProfile() {
//    $("#HomePageButtons").hide();
//    $("#MailboardButtons").hide();
//    $("#MailboardSearch").hide();
//    $("#MainIframe").show();
//    $("#MainIframe").attr("src", showPage+"UserProfile.html");
//}

function ThumbnailActive(element) {
    $(".activeThumbnail").removeClass("activeThumbnail");
    $(element).addClass("activeThumbnail");
}

function Search() {
    console.log("search start");
    var delegateUserId = '0';
    SelectedIndex = null;
    Store = [];
    var where = WhereStatement();
    if (typeof (where) != "boolean") {
        if (where != '') {
            var dat = {};
            dat.token = document.getElementById("TokenHidden").value;
            dat.delegatedUserGctId = delegateUserId;
            dat.where = where;
            dat.recordNumber = 0;
            dat.pageSize = 7;
            var postedData = JSON.stringify(dat);
            GetHomeParentWindow(window).ShowMask();
            $.ajax({
                type: "POST",
                url: 'CTSVIP?C=AdvancedSearchGlobal',
                data: JSON.parse(postedData),
                dataType: "json",
                processData: true
            }).then(function (result) {
                //GetHomeParentWindow(window).HideMask();
            	console.log(result);
                var resultData = result.AdvancedSearchGlobalResult.data;
                console.log(resultData)
                var columns = [];
                columns = GetColumns(resultData);
                if ($('#MailboardTable tbody tr').length > 0) {
                    var table = $('#MailboardTable').DataTable();
                    table.destroy();
                    $('#MailboardTable').empty();
                };
                FillGrid(columns, resultData, "MailboardTable", null);
                $("#StatusNavigation").fadeOut("medium", function () {
                    $("#GridContainer, #MailboardTable").fadeIn("medium").promise().done(function () {
                        GetHomeParentWindow(window).HideMask();
                    });
                });
                resizeIframe(window.parent.document.getElementById('MainIframe'));
            }).fail(function (xhr) {
                GetHomeParentWindow(window).HideMask();
                Alert(resources_CallFailed);
            });
        } else {
            Alert(resources_FillSearchCriteria);
        }
    }
    console.log("search end");
}

function resizeIframe(obj) {
    obj.style.height = 0;
    obj.style.height = obj.contentWindow.document.body.scrollHeight + 'px';
    //$(obj).style.height = $(obj).contentWindow.document.body.scrollHeight + 'px';
}
function ShowHomePageButtons() {
    //$("#MailboardButtons, #MailboardSearch, #MainIframe, #GridContainer, #ReportButtons, #BamButtons").fadeOut("medium").promise().done(function () {
    //    $("#HomePageButtons").fadeIn("medium").promise();
    //    $(".activeThumbnail").removeClass("activeThumbnail");
    //    window.location.reload();
    //});
    window.location.reload();
}

function ShowSearch() {
    $("#HomePageButtons, #MainIframe, #GridContainer, #ReportButtons, #BamButtons").fadeOut("medium").promise().done(function () {
        $("#MailboardButtons, #MailboardSearch").fadeIn("medium").promise();
      /*  $('#ReceivingEntitiesInput > input').focus(function () {
            $(this).val('');
        });*/
        /*$('#CorrespondenceTypeInput > input').focus(function () {
            $(this).val('');
        });*/
       /* $('#SendingEntitiesInput > input').focus(function () {
            $(this).val('');
        });*/
        ClearSearchForm();
        $(".activeThumbnail").removeClass("activeThumbnail");
        $(".searchHomeButton").addClass("activeThumbnail");
        $("input").blur();
        $("#ReferenceNumberInput").focus();
        if ($('#DelegatedUserGtIdHidden').val() != "") {
            $(".reportHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
            $(".bamHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
            $(".delegationHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
        }
    });
}

function ShowAndFillMailboard(purpose) {
//	debugger;
    GetHomeParentWindow(window).ShowMask();
    purposeId = purpose;
    $("#HomePageButtons, #MainIframe, #ReportButtons, #BamButtons, #MailboardSearch,#MailboardDelegation,.datatableDiv").fadeOut("medium").promise().done(function () {
        $("#MailboardSearch").removeClass("DisplayBlock");
        $("#MailboardButtons").fadeIn("medium").promise();
        $(".activeThumbnail").removeClass("activeThumbnail");
        if (purpose == 0) {
            $(".myMailHomeButton").addClass("activeThumbnail");
        } else {
            if (purpose == 32) {
                $(".signatureHomeButton").addClass("activeThumbnail");
            }
            else if(purpose == 33){
                $(".guidelineHomeButton").addClass("activeThumbnail");  //
            }else if (purpose == 34){
            	$(".ForStudeyHomeButton").addClass("activeThumbnail"); 
            }else if (purpose == 35){
            	$(".ToViewHomeButton").addClass("activeThumbnail"); 
            }
        }
        if ($('#DelegatedUserGtIdHidden').val() != "") {
            $(".reportHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
            $(".bamHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
            $(".delegationHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
        }
        
        var usercode = document.getElementById("UserCodeHidden").value;
        var deptta=sessionStorage.currentUserDepartment;
        additionalWhere = " and transfer_to = '"+usercode+"' and transfer_purpose = "+purpose+" and transfer_to_dept='"+deptta+"'";
        document.getElementById('typeCor').value = 'All';
        
        
        BuildGrid(1);
    });
}

function ShowAndFillGrid(type,filterWhere, buttonType) {
	document.getElementById("filterWhere").value = filterWhere;
    GetHomeParentWindow(window).ShowMask();
    $("#HomePageButtons, #MainIframe, #ReportButtons, #BamButtons, #MailboardSearch,#MailboardDelegation,.datatableDiv").fadeOut("medium").promise().done(function () {
        $("#MailboardSearch").removeClass("DisplayBlock");
        $("#MailboardButtons").fadeIn("medium").promise();
        $(".activeThumbnail").removeClass("activeThumbnail");
        if (type == '1') {
            $(".1").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().show();
            // SAUUPDATE20032018 <
        } else if(type == '2'){
        	$(".2").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().show();
            // SAUUPDATE20032018 <
        }else if(type == '3'){
        	$(".3").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().show();
            // SAUUPDATE20032018 <
        }
        else if(type == '4'){
        	$(".4").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().show();
            // SAUUPDATE20032018 <
        }else if(type == 'Decision'){
        	$(".DecButton").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().hide();
            // SAUUPDATE20032018 <
        }else if(type == 'Circular'){
        	$(".CircButton").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().hide();
            // SAUUPDATE20032018 <
        }else if(type == 'Regulation'){
        	$(".RegButton").addClass("activeThumbnail");
            // SAUUPDATE20032018 >
            $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().hide();
            $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().hide();
            // SAUUPDATE20032018 <
        }else if(type == 'MyDocuments'){
        	$(".MyDocumentsButton").addClass("activeThumbnail");
	    	// SAUUPDATE20032018 >
	    	$("#StatusNavigation li a[resourcekey='resources_Sent']").parent().hide();
	    	$("#StatusNavigation li a[resourcekey='resources_Completed']").parent().hide();
	    	// SAUUPDATE20032018 <
	    }
	     else if(type == 'All'){
                if(buttonType == 'MyDocuments')
                {
                	$(".MyDocumentsButton").addClass("activeThumbnail");
                }
                else
                {
                	$(".AllButton").addClass("activeThumbnail");
                }
	    	 	
                // SAUUPDATE20032018 >
                $("#StatusNavigation li a[resourcekey='resources_Sent']").parent().show();
                $("#StatusNavigation li a[resourcekey='resources_Completed']").parent().show();
                // SAUUPDATE20032018 <
            }
        if ($('#DelegatedUserGtIdHidden').val() != "") {
            $(".reportHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
            $(".bamHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
            $(".delegationHomeButton").parent().parent().parent().removeClass("col-lg-offset-1").addClass("col-lg-offset-3");
        }
        
        document.getElementById('typeCor').value = type;
        // SAUVIPUPDATE start
        var url = 'CTSC?C=ViewActions&token=' + document.getElementById('TokenHidden').value + '&viewName=MailListForm.html&';
        if(type=='All'){
            url += 'categoryId=Internal&statusId=Inbox';
        }else{
            url += 'categoryId='+type+'&statusId=Inbox';            
        }
        $.ajax({
            url: url,
            async: false
        }).then(function (data) {
            // SAUUPDATE20032018 >
            filterCount = 0;
            $('.gridContainer .gridContainerFilter .dropdown-menu').html("");
            for(var i=0;i<data.length;i++){
                if(data[i].ParentId=="2140"){
                    $('.gridContainer .gridContainerFilter .dropdown-menu').append(
                        '<li role="presentation"><a href="#" onclick="'+data[i].Function+'">'+data[i].Text+'</a></li>'
                    );
                    // SAUUPDATE20032018
                    filterCount++;
                }
            }
            // SAUUPDATE20032018 >
            if(filterCount==0){
                $('.gridContainer .gridContainerFilter .dropdown').hide();
                additionalWhere = "";
            }else{
                $('.gridContainer .gridContainerFilter .dropdown').show();
              additionalWhere = "";
                //additionalWhere = "";
            }
            // SAUUPDATE20032018 <
        });
        // SAUVIPUPDATE end
        
        if(filterWhere != null)
        {
        	if(filterWhere != '')
        	{
        		additionalWhere = filterWhere;	
        	}
        }
//        if(type = 'MyDocuments')
//        {
//        	additionalWhere = ' and transfer_to is not null';
//        }
//        else if(type == 'All') 
//        {
//        	additionalWhere = ' and transfer_to is null';
//        }
        BuildGrid(1);
    });
}

function ShowReports() {
    $("#HomePageButtons, #MailboardSearch, #GridContainer, #BamButtons,#MailboardDelegation,.datatableDiv").fadeOut("medium").promise().done(function () {
        $("#MailboardSearch").removeClass("DisplayBlock");
        $("#MailboardButtons, #ReportButtons").fadeIn("medium").promise();
        $(".activeThumbnail").removeClass("activeThumbnail");
        $(".reportHomeButton").addClass("activeThumbnail");
    });
}

function ShowBam(element) {
    $("#HomePageButtons, #MailboardSearch, #GridContainer, #ReportButtons,#MailboardDelegation,.datatableDiv").fadeOut("medium").promise().done(function () {
        $("#MailboardSearch").removeClass("DisplayBlock");
        $("#MailboardButtons, #BamButtons").fadeIn("medium").promise();
        $(".activeThumbnail").removeClass("activeThumbnail");
        $(".bamHomeButton").addClass("activeThumbnail");
    });
}

function OpenCorrespondence(url) {
	//bea - show confirmation to open in viewMode
	if (currentDocIsInViewMode) {
		window.parent.ShowConfirmation(resources_ViewMode, resources_OpenInViewModeConfirmation, function () {
		    $(".logoContainer, .homePageButtons, .mailBoardButtons, #MailboardSearch,#MailboardDelegation, .gridContainer, .reportButtons, .bamButtons,.datatableDiv").fadeOut("medium").promise().done(function () {
		        $("#MailboardSearch").removeClass("DisplayBlock");
		        $("#MainIframe").attr("src", url);
		        var height = window.parent.document.getElementById('header').clientHeight + window.parent.document.getElementById('footer').clientHeight+6;
		        $("#MainContentContainer").css("height", "calc(100% - " + height + "px)");
		        $("#MainIframe").fadeIn("medium");
		        $("#MainIframe").css("height", "100%");
		    });
		}, null, true);	
	} else {
		$(".logoContainer, .homePageButtons, .mailBoardButtons, #MailboardSearch,#MailboardDelegation, .gridContainer, .reportButtons, .bamButtons,.datatableDiv").fadeOut("medium").promise().done(function () {
	        $("#MailboardSearch").removeClass("DisplayBlock");
	        $("#MainIframe").attr("src", url);
	        var height = window.parent.document.getElementById('header').clientHeight + window.parent.document.getElementById('footer').clientHeight+6;
	        $("#MainContentContainer").css("height", "calc(100% - " + height + "px)");
	        $("#MainIframe").fadeIn("medium");
	        $("#MainIframe").css("height", "100%");
	    });
	}
	currentDocIsInViewMode =  false;
}

function ClearSearchForm() {
   /* $('#CorrespondenceTypeInput').scombobox('val', '0');*/
    $('#SubjectInput').val('');
  //  $('#TagsInput').val('');
    $('#ReferenceNumberInput').val('');
    $('#FromDateInput').val('');
    $('#ToDateInput').val('');
  /*  $("#ReceivingEntitiesInput").scombobox('val', '0');*/
 /*   $("#SendingEntitiesInput").scombobox('val', '0');*/
    $("#GridContainer").fadeOut("medium");
    /*$("#CategoryInput").select2().val('0').trigger("change");*/
    $("#cmbFromTransferInt").val('').trigger('change');
    $("#cmbToTransferInt").val('').trigger('change');
}

function Open(data, element, methodName) {
    var transferReceivedByUser = '';
    if (data.TransferReceivedByUser != null) {
        transferReceivedByUser = data.TransferReceivedByUser.GctId
    }
    var documentId = data.BaseDocument.DocumentId;
    var transferId = data.TransferId;
    var statusId = document.getElementById('StatusIdHidden').value;
    var categoryId = data.BaseDocument.Category;
    var isRead = data.IsRead;
    var isLocked = data.IsLocked;
   
    //Get the correspondence data
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetTransferById&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&loadDocument=true',
        cache: false
    }).then(function (transferData) {
    	 console.log("isLocked "+isLocked);
    	    console.log("transferData.IsLocked "+transferData.IsLocked);
        if (transferData.IsLocked && !isLocked) {
            var receiverName;
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                receiverName = transferData.TransferReceivedByUser.FullNameAr;
            } else {
                receiverName = transferData.TransferReceivedByUser.FullName;
            }
            Alert(resources_LockedBy + ": " + receiverName);
            var row = table.rows('.selected').data()[0];
            row.IsLocked = transferData.IsLocked;
            row.IsRead = transferData.IsRead;
            $("#MailboardTable").DataTable().draw(false);
            ChangeStatusIcon("LockUnlockIcon", transferId + "_LockIcon");
            ChangeStatusIcon("ReadUnreadIcon", transferId + "_ReadIcon");
        } else {
            //sessionStorage.setItem("TransferDataObject", JSON.stringify(transferData));
            //bea - added ", data.TransferType"
        	var transferTypeVar = data.TransferType;
        	if (typeof (methodName) != "undefined" && methodName == "SearchTasks") 
        		transferTypeVar = "CC";
        	
        	OpenDocument(documentId, transferId, statusId, categoryId, data.BaseDocument.DocumentCategory.Name, transferReceivedByUser, transferData.IsLocked, data.TransferredToContact, data.Purpose.Value, isRead, transferTypeVar);
        }
    });
}

//bea - transferType param was added to the function to know if transfer is cced
function OpenDocument(documentId, transferId, statusId, categoryId, categoryName, transferTo, locked, transferToContact, purposeId, isRead, transferType) {
//   var url = showPage+"Correspondence.html&documentId=" + documentId + "&transferId=" + transferId + "&referenceNumber=" + referenceNumber + "&indexOpened=" + indexOpened + "&attachmentsOpened=" + attachmentsOpened + "&subject=" + subject;

	var url = showPage+"Correspondence.html&documentId=" + documentId + "&transferId=" + transferId + "&documentCategoryId=" + categoryId + "&statusId=" + statusId;
    var viewMode = "false";
    currentDocIsInViewMode = false;
    //bea - open in viewMode when locked by another user >
	var currentUser = $("#TokenHidden").val();	
	 console.log("locked "+locked);
/*	if( (locked == true || locked == 'true') && currentUser != transferTo){
		viewMode = 'true';
		currentDocIsInViewMode = true;
	}*/
	
	 /*if( locked == false || locked == 'false'){
			viewMode = 'true';
			currentDocIsInViewMode = true;
		}*/
	//Check if CCed
    if (transferType == 'CC') {
		viewMode = 'true';
		currentDocIsInViewMode = true;
	}
	//bea - open in viewMode when locked by another user <
    if(locked == 'false')
    {
    	AcceptTransferAutomatic(transferId);
    }
	
    if (typeof (methodName) != "undefined" && methodName == "SearchTasks") {
        viewMode = 'true';
		currentDocIsInViewMode = true;
        url += "&viewMode=" + viewMode;
        OpenCorrespondence(url);
    } else
    if (statusId == 59 || statusId == 58) {
        //Check if correspondence sent or completed
        viewMode = 'true';
		currentDocIsInViewMode = true;
        url += "&viewMode=" + viewMode;
        OpenCorrespondence(url);
    }
    else {
        if ((transferToContact || statusId == 46 || transferTo == parseInt(document.getElementById('ContactGcIdHidden').value))) {
            //Check if CCed
            /*if (purposeId == 29) {
                viewMode = 'true';
        		currentDocIsInViewMode = true;
            }*/
            url += "&viewMode=" + viewMode;
            OpenCorrespondence(url);
        } else {
            if ((locked == true && transferTo != parseInt(document.getElementById('ContactGcIdHidden').value) && transferTo !== '') || viewMode == 'true' || purposeId == 29) {
                window.parent.ShowConfirmation(resources_ViewMode, resources_OpenInViewModeConfirmation, function () {
                    viewMode = 'true';
            		currentDocIsInViewMode = true;
                    url += "&viewMode=" + viewMode;
                    OpenCorrespondence(url);
                }, null, true);
            } else {
            if (locked == true && (transferTo == parseInt(document.getElementById('ContactGcIdHidden').value) || transferTo === '')) {
                url += "&viewMode=" + viewMode;
                OpenCorrespondence(url);
            } else {
                window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                        viewMode = false;
                    LockUnlock(documentId,
                    transferId,
                    statusId,
                    categoryId,
                    categoryName,
                    transferTo, true, false, purposeId, viewMode);
                        ChangeStatusIcon("LockUnlockIcon", transferId + "_LockIcon");
                },
                        function () {
                                viewMode = true;
                        		currentDocIsInViewMode = true;
                            LockUnlock(documentId,
                            transferId,
                            statusId,
                            categoryId,
                            categoryName,
                            transferTo, true, true, purposeId, viewMode);
                        });
                }
            }
        }
        if (!isRead) {
            if ((transferTo === '' || transferTo == parseInt(document.getElementById('ContactGcIdHidden').value)) && statusId == "1") {
                var methodName = document.getElementById("ActionsUrlHidden").value + "OpenTransfer";
                var data = JSON.stringify({
                    token: $("#TokenHidden").val(),
                    transferId: transferId
                });
                CallWebMethod(methodName, data, function (data) {
                    var readIcon = transferId + "_ReadIcon";
                    var dataRow = table.rows('.selected').data()[0];
                    dataRow.IsRead = true;
                    //$("#MailboardTable").DataTable().draw(false);
                    ChangeStatusIcon("ReadUnreadIcon", transferId + "_ReadIcon");
                }, function (error) {
                    window.parent.ShowAlert("error", resources_Error, resources_AnErrorOccured);
                });
            }
        }
    }
}

function ChangeStatusIcon(iconType, iconId) {
    if (iconType == "ReadUnreadIcon") {
        if ($("#" + iconId).hasClass('newIcon')) {//attr("src").endsWith("/New.png")) {
            $("#" + iconId).removeClass('newIcon');
            $("#" + iconId).addClass('readIcon');//attr("src", "Resources/Images/Read.png");

            $("#" + iconId).attr('title', resources_DocumentOpened);//+ new Date(new Date().getTime()).toLocaleString());
        }
    } else if (iconType == "LockUnlockIcon") {
        if ($("#" + iconId).parent().hasClass("hideElement")) {
            $("#" + iconId).parent().removeClass("hideElement");
        }
        else {
            $("#" + iconId).parent().addClass("hideElement");
        }
    }
}

//Lock Unlock functions
//function Lock(transferId, lock, delegatedUserGctId) {
//    ShowMask();
//    $.ajax({
//        url: document.getElementById("ActionsUrlHidden").value + 'LockUnlockTransfer?token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&lockTransfer=' + lock + "&delegatedUserGctId=" + (delegatedUserGctId === '' ? 0 : delegatedUserGctId),
//        cache: false
//    }).then(function () {
//        HideMask();
//        var data = table.rows('.selected').data()[0];
//        data.IsLocked = lock;
//        $("#MailboardTable").DataTable().draw(false);
//        ChangeStatusIcon("LockUnlockIcon", transferId + "_LockIcon");
//    }).fail(function () {
//        HideMask();
//    });
//}


function Lock(data, lock, frameName, delegatedUserGctId) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'lockunlocktransfer&token=' + document.getElementById("TokenHidden").value + '&transferId=' + data.TransferId + '&lockTransfer=' + lock + "&delegatedUserGctId=" + delegatedUserGctId,
        cache: false
    }).then(function () {
        HideMask();
        //var data = table.rows('.selected').data()[0];
        data.IsLocked = lock;
    //   $("#MailboardTable").DataTable().draw(false);
        ChangeStatusIcon("LockUnlockIcon", data.TransferId + "_LockIcon");
        $("#MailboardTable").DataTable().draw(false);
        
    }).fail(function () {
        HideMask();
    });
}

function LockUnlockFromGrid(data) {
 
  
	 //var selectedRow = table.rows('.selected').data();
	   // if (selectedRow.length == 1) 
	  //  {
	   //   var data = selectedRow[0];
	   //   var transferredToContact = data.TRANSFER_TO == ""?"false":"true" ;
	     // var locked               = data.LOCKEDBY    == ""?"false":"true" ;
	     if (data.Purpose.Value  != 29 && data.TransferType != 'CC') 
	      {
	        if (data.TransferredToContact == "false") 
	        {
	            if (data.IsLocked == "true") 
	            {
	                var gctId = '';
	                var receiverName = '';
	                
	                var lockedById = data.TransferReceivedByUser.GctId;
	                if (lockedById != "") 
	                {
	                	gctId = lockedById;
	                	if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
	                	{
	                		receiverName = data.TransferReceivedByUser.FullNameAr;
	                	}
	                	else 
	                	{
	                		receiverName = data.TransferReceivedByUser.FullName;
	                	}
	                }
	                if (gctId == $("#TokenHidden").val() || gctId == $('#DelegatedUserGtIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) 
	                {
	             
	                          window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function () 
	                        		  { Lock(data, false, window.name, $('#DelegatedUserGtIdHidden').val()); 
	                          //refreshGrid();
	                          }, null);
	       		    }
	                else 
	                {
	                    Alert(resources_LockedBy + receiverName);
	                }
	            }
	            else 
	            {
	     
                    window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                   
                        Lock(data, true, window.name, $('#DelegatedUserGtIdHidden').val());
                        //refreshGrid();
                    }, null);
	            }
	         }
	         else
	         {
	             Alert(resources_TransferSentDirectly);
	         }
	        }
	       else 
	       {
	          Alert(resources_CantLockCCedTransfer);
	       }
	       
	    }
	    
	
	
	
	
	
	
	
	
//        if (data.Purpose.Value != 29) {
//              if (data.TransferredToContact == "false") {
//                if (data.IsLocked == "true") {
//                    var gctId = '';
//                    var receiverName = '';
//                    if (data.TransferReceivedByUser != null) {
//                        gctId = data.TransferReceivedByUser.GctId;
//                        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//                            receiverName = data.TransferReceivedByUser.FullNameAr;
//                        }
//                        else {
//                            receiverName = data.TransferReceivedByUser.FullName;
//                        }
//                    }
////                    if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) 
////                    {
////                              window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function () { window.parent.Lock(data.TRANSFER_ID, false, window.name, $('#DelegatedUserGtIdHidden').val()); RefreshGroup();}, null);
////           		    }
//                    if (gctId == $('#ContactGcIdHidden').val()) {
//                        window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function () { Lock(data.TransferId, false, ''); }, null);
//                    }
//                    else {
//                   Alert(resources_LockedBy + ": " + receiverName);
//                    }
//               }
//               else {
//            	   
////            	   window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
////                       window.parent.Lock(data.TRANSFER_ID, true, window.name, $('#DelegatedUserGtIdHidden').val());
////                       RefreshGroup();
////                   }, null);
//                    window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
//                        Lock(data.TransferId, true, '');
//                    }, null);
//               }
//            }
//            else {
//                Alert(resources_TransferSentDirectly);
//            }
//       } else {
//           Alert(resources_CantLockCCedTransfer);
//        }
//}

/*function LockUnlock(documentId, transferId, statusId, categoryId, categoryName, transferTo, lock, readonly, purposeId, viewMode) {
    var url = "Correspondence.aspx?documentId=" + documentId + "&transferId=" + transferId + "&documentCategoryId=" + categoryId + "&statusId=" + statusId;
    if (readonly || purposeId == 29) {
        url += "&viewMode=" + viewMode;
        OpenCorrespondence(url);
    } else {
        if (!lock && transferTo != document.getElementById('ContactGcIdHidden').value && transferTo != 0 && transferTo != null) {
            GetMainParentWindow(window).ShowAlert("info", resources_Alert, resources_YouCantUnlockTransfer);
        } else {
            GetHomeParentWindow(window).ShowMask();
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'LockUnlockTransfer?token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&lockTransfer=' + lock + "&delegatedUserGctId=0"
            }).then(function () {
                GetHomeParentWindow(window).HideMask();
                var data = table.rows('.selected').data()[0];
                data.IsLocked = lock;
                $("#MailboardTable").DataTable().draw(false);
                if (lock) {
                    OpenCorrespondence(url);
                } else {
                    url += "&viewMode=" + viewMode;
                    OpenCorrespondence(url);
                }
            }).fail(function () {
                GetHomeParentWindow(window).HideMask();
            });
        }
    }
}
*/
//Complete Functions
function CompleteFromGrid(data) {
	
        var isValid = false;
        if (data.IsLocked == "true") {
            var receiverName = '';
        if (data.TransferReceivedByUser != null) {
                gctId = data.TransferReceivedByUser.GctId;
                
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    receiverName = data.TransferReceivedByUser.FullNameAr;
                } else {
                    receiverName = data.TransferReceivedByUser.FullName;
                }
                
                if (gctId == $("#TokenHidden").val()) {
                    isValid = true;
                }
                else {
                Alert(resources_LockedBy + ": " + receiverName);
                }
            }
        } else {
            isValid = true;
        }
        if (isValid) {
            var gctId = '';
        if (data.TransferReceivedByUser != null) {
                gctId = data.TransferReceivedByUser.GctId;
            }
            if (data.Purpose.Value != 29) {
                var delegate = 0;
                var referenceNumber = data.BaseDocument.ReferenceNumber;
                if (referenceNumber == null) {
                    Alert(resources_RegisterBeforeComplete);
                }
                else {
                        messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
                        if (inputValue !== false) {
	                    	var docId = data.BaseDocument.DocumentId;
	                    	var dataS = JSON.stringify({
	                            docId : docId
	                        });
	                    	CallWebMethod("CTSC?C=checkinvipviewer",dataS, function (msg) {});
	                        CompleteDraftCorrespondence(inputValue, data);
                        }
                    });
                }
            } else {
                Alert(resources_CcedAlert);
            }
        }
}

function CompleteDraftCorrespondence(text, fulldata) {
	
	   /*
     *     var delegate;
    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    } else {
        delegate = 0;
    }
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CompeletDraftCorrespondence&token=' + document.getElementById("TokenHidden").value
            + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&note=' + text + '&delegatedUserGctId=' + delegate
            + '&transferId=' + document.getElementById("TransferIdHidden").value 
    }
    ).then(function () {
        window.parent.sweetAlert.close();
        window.parent.RefreshTree();
        window.parent.CloseDialog();
    });
     * */
	
    var delegate = 0;
    var arrayOfTransfer = [];
    arrayOfTransfer.push(fulldata.TransferId);
    var data = {
        token: document.getElementById("TokenHidden").value,
        transferId: fulldata.TransferId,
        delegatedUserGctId: delegate,
        closureComments: text
    };
    
 
    var postedData = JSON.stringify(data);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask&token=' + document.getElementById("TokenHidden").value + '&transferId=' + data.transferId + '&delegatedUserGctId=' + delegate + '&closureComments=' + text
      
    }).then(function () {
    	debugger;
        window.parent.sweetAlert.close();
        LockUnlockFromGrid(fulldata);
        if (!$("#MainIframe").contents().find("body").html() == "") {
            document.getElementById('MainIframe').contentWindow.CloseCorrespondencePage();
        }
        RefreshCounterLabels();
        Alert(resources_CompleteSuccess);
        if ($("#MailboardSearch").is(':visible')) {
            Search();
        }
        else {
            //SAUVIPUPDATE260218
            GetGridDataWithWhere(additionalWhere);
        }
        //ShowAlert("success", resources_Success, resources_CompleteSuccess);
    });
}

//Dismiss Functions
var CCedPurpose = 29;
function DismissCopyFromGrid(data) {
        var isValid = false;
        if (data.IsLocked) {
            var receiverName = '';
            if (data.TransferReceivedByUser != null) {
                var gctId = data.TransferReceivedByUser.GctId;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    receiverName = data.TransferReceivedByUser.FullNameAr;
                } else {
                    receiverName = data.TransferReceivedByUser.FullName;
                }
                if (gctId == $('#ContactGcIdHidden').val()) {
                    isValid = true;
                }
                else {
                Alert(resources_LockedBy + ": " + receiverName);
                }
            }
        } else {
            isValid = true;
        }
        if (isValid) {
            if (data.Purpose.Value != CCedPurpose) {
                Alert(resources_CantDismissTransfer);
            } else {
                window.parent.ShowConfirmation(resources_DismissLetter, resources_DismissTransferConfirmation, function () {
                    DismissCopy(data.TransferId);
                });
            }
        }
}

function DismissCopy(transferId) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DismissCopy&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId
    }).then(function (result) {
        HideMask();
        if (result) {
            //hereeeee
            if ($("#MailboardSearch").is(':visible')) {
                Search();
            }
            else {
                //SAUVIPUPDATE260218
                GetGridDataWithWhere(additionalWhere);
                RefreshCounterLabels();
            }
        } else {
            setTimeout(function () {
                ShowAlert(resources_InfoText, resources_DismissLetter, resources_CantDismissTransfer);
            }, 300);
        }
    }).fail(function () {
        HideMask();
    });
}

//Functions Related to Reports and Bam

function LoadReportOptions() {
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value + 'GetCTSReports&token=' + document.getElementById('TokenHidden').value
    }).then(function (data) {
        data.sort(function (a, b) {
            return (a.Id <= b.Id) ? 1 : -1;
        });
        var html = "";
        html += "<div class='row'>";
        for (var i = 0; i < data.length; i++) {
            if (data[i].Id != 2079 && data[i].Id != 2080) {
                var method = 'OpenReportOrBam("' + data[i].Function + '","' + data[i].Text + '");';
                html += "<div class='col-xs-12 col-sm-6 col-md-3'>";
                
                html += "<a href='#' class='thumbnail' id='" + data[i].Text.toString().replace(' ', '') + "' onclick='" + method.replace("ctsc", "ctsVIP") + "'>" +
                "<img src='apps/ctsVIP/Resources/Images/SingleReportIcon.png' title=" + resources_Reports + "/></a>";
                html += "<div class='caption' id='" + data[i].Text.toString().replace(' ', '') + "' onclick='" + method + "'>" +
                "<p>" + data[i].Text + "</p></div>";
                html += "</div>";
            }
        }
        html += "</div>";
        $('#ReportContainer').html(html);
        ShowReports();
    });
}

function OpenReportOrBam(url, text) {
    $(".logoContainer, .homePageButtons, .mailBoardButtons, .mailBoardSearch, .gridContainer, .reportButtons, .bamButtons,.mailboardDelegation,.datatableDiv").fadeOut("medium").promise().done(function () {
        $("#ReportAndBamIframe").attr("src", url);
        var height = window.parent.document.getElementById('header').clientHeight + window.parent.document.getElementById('footer').clientHeight+6;
        $("#ReportAndBamContainer").fadeIn("medium");
        $("#MainContentContainer").css("height", "calc(100% - " + height + "px)");
        $("#BamAndReportsTitle").html(text);
    });
}

function OpenBAMChart(chartPageName, HideContactControl, windowName) {
    var url = document.getElementById("BamUrlHidden").value.split("BAMCoverPage.html")[0] +"ShowPage?Template=apps/ctsc/templates/Templates/"+ "BAMMainPage.html&HideContactControl=" + HideContactControl + "&BAMPageName=" + chartPageName + "&" +
    "UserLanguage=" + document.getElementById("LanguageHidden").value + "&LoggedInUser=" + document.getElementById("ContactGcIdHidden").value + "&StructureGctId=" + document.getElementById("StructureGcIdHidden").value +
    "&time=" + new Date().toTimeString()+"&UseFM=yes";
    OpenReportOrBam(url, windowName);
}
function OpenBAMChartDep(chartPageName, HideContactControl, windowName) {
	 
    var url = document.getElementById("BamUrlHidden").value.split("BAMCoverPage.html")[0] +"ShowPage?Template=apps/ctsc/templates/Templates/"+ "BAMMainPageDep.html&HideContactControl=" + HideContactControl + "&BAMPageName=" + chartPageName + "&" +
    "UserLanguage=" + document.getElementById("LanguageHidden").value + "&LoggedInUser=" + document.getElementById("ContactGcIdHidden").value + "&StructureGctId=" + document.getElementById("StructureGcIdHidden").value +
    "&time=" + new Date().toTimeString()+"&UseFM=yes";
    OpenReportOrBam(url, windowName);
}


function CloseReportAndBamContainer(element) {
    $("#ReportAndBamIframe").attr("src", "");
    $(element).closest("#ReportAndBamContainer").fadeOut("medium", function() {
        $("#LogoContainer").fadeIn("medium", function () {
            $("#MailboardButtons").fadeIn("medium", function () {
                if ($(".activeThumbnail").attr("onclick") == "ShowBam();") {
                    ShowBam();
                }
                else if ($(".activeThumbnail").attr("onclick") == "LoadReportOptions();") {
                    LoadReportOptions();
                }
                ResizeMainContainer();
            });
        });
    });
}

function VisualTrackSearch(fullDataJson) {
    if (CtsWebUrl == null) {
        Alert(resources_ConfigCTSWEB);
    } else {
        $("#MailboardSearch").removeClass("DisplayBlock");
//        var url = showPage+"VisualTracking.html&token=" + document.getElementById('TokenHidden').value+ "&DocumentId=" + fullDataJson.BaseDocument.DocumentId + "&CtsWebUrl=" + CtsWebUrl + "&UserLangage=" + $("#LanguageHidden").val() + "&fromCorrespondence=1";
       var url=CtsWebUrl+"Templates/TransferVisualTracking.html&UseFM=yes&DKey="+ fullDataJson.BaseDocument.DocumentId ;
        window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTracking, false);
    }
}

function VisualTrackTblSearch(fullDataJson) 
{
	var url = "GetRecords?UseFM=yes&Template=apps/PSD/templates/Templates/transferTrackingTable.htm&DocumentId=" +fullDataJson.BaseDocument.DocumentId;
	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTrackingTbl, false);
}

function Recall(data) {

    if (( data.IsRead != "true" && data.IsLocked != "true") || ( data.TransferredToContact == "true" && data.IsRead != "true")) 
    {
         window.parent.ShowConfirmation(resources_Recall, resources_RecallTransferConfirmation, function () {
                    RecallMethod(data.BaseDocument.DocumentId, data.TransferId, window.name, true);
                }, null);

    } else {
        window.parent.ShowAlert('info', resources_Alert, resources_CantRecallTransfer);
    }
}

function RecallMethod(documentId, transferId, frameName, recallCced) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'RecallTransfer&token=' + document.getElementById("TokenHidden").value
            + '&documentId=' + documentId
            + '&transferId=' + transferId
            + "&recallCced=" + recallCced
    }).then(function (result) {
        if (result) {
            HideMask();
            BuildGrid(59);
            //RefreshTree();
            //window.frames[frameName].RebuildGrid();
        } else {
            HideMask();
            setTimeout(function () {
                ShowAlert(resources_InfoText, resources_Recall, resources_CantRecallTransfer);
            }, 300);
        }
    }).fail(function () {
        HideMask();
    });
}

function OpenDelegation() {
    $("#HomePageButtons, #MainIframe, #GridContainer, #ReportButtons, #BamButtons,#MailboardSearch").fadeOut("medium").promise().done(function () {
        $("#MailboardButtons, #MailboardDelegation,.datatableDiv").fadeIn("medium").promise();
        $('#privacyInput > input').focus(function () {
            $(this).val('');
        });
        ClearDelegationForm();
        $(".activeThumbnail").removeClass("activeThumbnail");
        $(".delegationHomeButton").addClass("activeThumbnail");
        $("input").blur();
        $("#ContactsInput").focus();
        BuildDelegationGrid();
    });
}

function ClearDelegationForm() {
    //$('#privacyInput').scombobox('val', '0');
    $(".scombobox-display-div-item-remove").click();
    $('#ContactsInput').val('');
    $('#FromDateInputDelegtion').val('');
    $('#ToDateInputDelegtion').val('');
    $('#chkCanSign').attr('checked', false);
    $('#showOldDoc').attr('checked', false);
    $("#GridContainer").fadeOut("medium");
    $('#DelegationIdHidden').val('');
    $('#aClick').attr("class", "aEdit");
}

function OpenDelegationMenu() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou?token=' + document.getElementById("TokenHidden").value,
        cache: false
    }).then(function (data) {
        $("#delegationMenu").empty();
        for (var i = 0; i < data.length; i++) {
            if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                if ($('#DelegatedUserGtIdHidden').val() == data[i].GctId) {
                    $("#delegationMenu").append('<li class="ui-menu-item SelectedStatus" onclick="ChangeVipPageDelagation(' + data[i].GctId + ')"><span class="marginClass">' + data[i].FullNameAr + '</span></li>');
                } else {
                    $("#delegationMenu").append('<li class="ui-menu-item" onclick="ChangeVipPageDelagation(' + data[i].GctId + ')"><span class="marginClass">' + data[i].FullNameAr + '</span></li>');
                }
            } else if ($('#DelegatedUserGtIdHidden').val() == data[i].GctId) {
                $("#delegationMenu").append('<li class="ui-menu-item SelectedStatus" onclick="ChangeVipPageDelagation(' + data[i].GctId + ')"><span class="marginClass">' + data[i].FullName + '</span></li>');
            } else {
                $("#delegationMenu").append('<li class="ui-menu-item" onclick="ChangeVipPageDelagation(' + data[i].GctId + ')"><span class="marginClass">' + data[i].FullName + '</span></li>');
            }
        }
        if (data.length > 0) {
            if ($('#DelegatedUserGtIdHidden').val() == "") {
                $("#delegationMenu").prepend('<li class="ui-menu-item SelectedStatus" onclick="ChangeVipPageDelagation(' + $("#ContactGcIdHidden").val() + ')"><span class="marginClass">' + resources_MyInbox + '</span></li>');
            } else {
                $("#delegationMenu").prepend('<li class="ui-menu-item" onclick="ChangeVipPageDelagation(' + $("#ContactGcIdHidden").val() + ')"><span class="marginClass">' + resources_MyInbox + '</span></li>');
            }
            $("#delegationMenu").slideDown("medium");
        }

    }).fail(function (fail) {
        Alert(resources_CallFailed);
    });
}

function ChangeVipPageDelagation(delegationGctId) {
    var locationPath = GetMainParentWindow(window).location.href;
    locationPath = locationPath.replace("language=" + getQuerystring("language", ""), "language=" + $('#LanguageHidden').val().toLowerCase());
    if ($("#ContactGcIdHidden").val() != delegationGctId) {
        if (locationPath.indexOf("delegationGctId=") > -1) {
            locationPath = locationPath.replace("delegationGctId=" + getQuerystring("delegationGctId", ""), "delegationGctId=" + delegationGctId);
        }
        else {
            locationPath = locationPath + "&delegationGctId=" + delegationGctId;
        }
    } else {
        locationPath = locationPath.replace("&delegationGctId=" + getQuerystring("delegationGctId", ""), "");
    }
    locationPath = locationPath.replace("#", "");
    GetMainParentWindow(window).location.href = locationPath;
}

function goToCTSC(){
	$.ajax({
        url: 'CTSC?C=setUserFirstMenu&firstMenu=CTSC'
    }).then(function (data) {
        
    }).fail(function () {
    	
    });
	
	if(navigator.appName.indexOf("Internet Explorer") != -1 || getBrowserInfo().indexOf("IE") != -1){
		parent.window.location.href=window.location.protocol+"//"+window.location.host+window.location.pathname.substr(0, window.location.pathname.indexOf('/', 1))+"/CTSC"
	}
	else{
		parent.window.location.href=window.location.origin+window.location.pathname.substr(window.location.pathname.indexOf('/'), window.location.pathname.indexOf('/', 1))+"/CTSC";
	}
}

// SAUVIPUPDATE start
$("#searchfield").keypress(function(event){
    if (event.keyCode === 10 || event.keyCode === 13){
        event.preventDefault();
        SearchFields();
    }
});
//SAUVIPUPDATE260218
$("#orderByDate").click(function(){
    var order = " order by TRANSFER_DATE desc";
    if(!$(this).parent().hasClass("dropup")){
        order = " order by TRANSFER_DATE asc";
    }
    $(this).parent().toggleClass("dropup");
    GetGridDataWithWhere(additionalWhere+order);
});
// SAUUPDATE20032018
var filterCount = 0;
//SAUVIP05032018
var additionalWhere = "and (TRANSFER_TYPE='TO')";
// var additionalWhere = " ";
function FilterByStatus(vmode) {  
	  var   wherefilter = document.getElementById("filterWhere").value 
      switch (vmode) {
        case "Overdue": {
            var dbType = "${se.cts_db_type}";
            if(dbType == "sqlserver"){
                additionalWhere = "and (FOLDER_DUEDATE < getdate())";
            }else{
                additionalWhere = "and (trunc(to_date(FOLDER_DUEDATE,'dd/MM/yyyy')) < trunc(sysdate))";
            }
            break;
        }
        case "OverdueDay": {
        	additionalWhere = "and (trunc(to_date(FOLDER_DUEDATE,'dd/MM/yyyy')) = trunc(sysdate-1))";
        	break;
        }
        case "OverdueMonth": {
        	additionalWhere = "and (trunc(to_date(FOLDER_DUEDATE,'dd/MM/yyyy')) <= trunc(add_months(sysdate,-1)) and trunc(to_date(FOLDER_DUEDATE,'dd/MM/yyyy')) >= trunc(add_months(sysdate,-2)))";
        	break;
        }
        //SAUVIP05032018 start
        case "To": {
            additionalWhere = "and (TRANSFER_TYPE='TO') and TRANSFER_PURPOSE != '29'";
            break;
        }
        //SAUVIP05032018 end
        case "CC": {
            additionalWhere = "and (TRANSFER_TYPE='CC')";
            break;
        }
        case "Read": {
            additionalWhere = "and (IS_NEW='0')";
            break;
        }
        case "New": {
            additionalWhere = "and (IS_NEW='1')";
            break;
        }
        case "Search":{
            var searchFields = document.getElementById("searchfield").value;
            additionalWhere = "and (LABEL LIKE '%"+searchFields+"%' or REFERENCE_NUMBER LIKE '%"+searchFields+"%')";
            break;
        }
        case "Fixed": {
		    additionalWhere = "and (TRANSFER_ID in (select TRANSFER_ID from CTS_TRANSFER_FIXED where user_id = '"+$("#TokenHidden").val()+"'))";
		    break;
	    }
        case "All": {
            additionalWhere = "";
            break;
        }
        default: {
            additionalWhere = "";
            break;
        }
    }
    if ($('#MailDataTable tbody tr').length > 0) {
        totalDataTableRecords = "";
        var table = $('#MailDataTable').DataTable();
        table.destroy();
    }
    //SAUVIPUPDATE260218
    $("#orderByDate").parent().addClass("dropup");
     additionalWhere= wherefilter +additionalWhere;
    GetGridDataWithWhere(additionalWhere);
}
//SAUVIP05032018 start
function ShowTo() {
    FilterByStatus("To");
}
//SAUVIP05032018 end
function ShowAll() {
    FilterByStatus("All");
}

function ShowOverdueDay() {
	FilterByStatus("OverdueDay");
}

function ShowOverdueMonth() {
	FilterByStatus("OverdueMonth");
}

function ShowRead() {
    FilterByStatus("Read");
}

function ShowNew() {
    FilterByStatus("New");
}

function ShowCced() {
    FilterByStatus("CC");
}

function ShowOverdue() {
    FilterByStatus("Overdue");
}
function SearchFields(){
    FilterByStatus("Search");
}
function ShowFixed() {
	FilterByStatus("Fixed");
}
// SAUVIPUPDATE end
function VisualTrack() {
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }else{
        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
        if (CtsWebUrl == null) {
            Alert(resources_ConfigCTSWEB);
        } else {
            $("#MailboardSearch").removeClass("DisplayBlock");
            var url=CtsWebUrl+"Templates/TransferVisualTracking.html&UseFM=yes&DKey="+ data.BaseDocument.DocumentId ;
            window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTracking, false);
        }
    }
}

function VisualTrackTbl() 
{
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }
    else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }
    else{
        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
        if (CtsWebUrl == null) {
            Alert(resources_ConfigCTSWEB);
        } 
        else{
            $("#MailboardSearch").removeClass("DisplayBlock");
        	var url = "GetRecords?UseFM=yes&Template=apps/PSD/templates/Templates/transferTrackingTable.htm&DocumentId=" +data.BaseDocument.DocumentId;
        	window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), resources_VisualTrackingTbl, false);
        }
    }
}

function AddToFixTransfer()
{
	
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }else{
    	var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
    	var url = 'CTSC?C=fixunfixtransfer&transferId=' + data.TransferId;
        $.ajax({
            type: "POST",
            async: false,
            url: url,
            success: function(retVal) 
            {
            	if(retVal == '1') {Alert(unfixedTransfer);}
            	else {Alert(fixedTransfer);}
            	
            	 GetGridDataWithWhere(additionalWhere);
            	
            },  error: function(fail) {Alert(fixedError);}
        });
    }
}

var CCedPurpose = 29;
function DismissCopyFromGrid() {
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }else{
        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
        var isValid = true;
//        if (data.IsLocked) {
//            var receiverName = '';
//            if (data.TransferReceivedByUser != null) {
//                var gctId = data.TransferReceivedByUser.GctId;
//                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//                    receiverName = data.TransferReceivedByUser.FullNameAr;
//                } else {
//                    receiverName = data.TransferReceivedByUser.FullName;
//                }
                //if (gctId == $('#ContactGcIdHidden').val()) {
//                    isValid = true;
//                }
//                else {
//                Alert(resources_LockedBy + ": " + receiverName);
//                }
//            }
//        } else {
//            isValid = true;
//        }
        if (isValid) {
            if (data.Purpose.Value != CCedPurpose && data.TransferType!='CC') {
                Alert(resources_CantDismissTransfer);
            } else {
                window.parent.ShowConfirmation(resources_DismissLetter, resources_DismissTransferConfirmation, function () {
                    DismissCopy(data.TransferId);
                });
            }
        }
    }
}
function CompleteFromGrid() {
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }else{
        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
        var isValid = false;
        if (data.IsLocked == "true") {
            var receiverName = '';
        if (data.TransferReceivedByUser != null) {
                gctId = data.TransferReceivedByUser.GctId;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    receiverName = data.TransferReceivedByUser.FullNameAr;
                } else {
                    receiverName = data.TransferReceivedByUser.FullName;
                }
                if (gctId == $("#TokenHidden").val()) {
                    isValid = true;
                } else {
                Alert(resources_LockedBy + ": " + receiverName);
                }
            }
        } else {
            isValid = true;
        }
        if (isValid) {
            var gctId = '';
            if (data.TransferReceivedByUser != null) {
                gctId = data.TransferReceivedByUser.GctId;
            }
            if (data.Purpose.Value != 29) {
                var delegate = 0;
                var referenceNumber = data.BaseDocument.ReferenceNumber;
                if (referenceNumber == null) {
                    Alert(resources_RegisterBeforeComplete);
                } else {
                        messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
                        if (inputValue !== false) {
                        CompleteDraftCorrespondence(inputValue, data);
                        }
                    });
                }
            } else {
                Alert(resources_CcedAlert);
            }
        }
    }
}
function LockUnlockFromGrid() {
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }else{
        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
        if (data.Purpose.Value  != 29 && data.TransferType != 'CC'){
            if (data.TransferredToContact == "false"){
                if (data.IsLocked == "true") {
                    var gctId = '';
                    var receiverName = '';
                    var lockedById = data.TransferReceivedByUser.GctId;
                    if (lockedById != "") {
                        gctId = lockedById;
                        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                            receiverName = data.TransferReceivedByUser.FullNameAr;
                        }else{
                            receiverName = data.TransferReceivedByUser.FullName;
                        }
                    }
                    if (gctId == $("#TokenHidden").val() || gctId == $('#DelegatedUserGtIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                        window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function (){ 
                            Lock(data, false, window.name, $('#DelegatedUserGtIdHidden').val()); 
                        }, null);
                    }else{
                        Alert(resources_LockedBy + receiverName);
                    }
                }else{
                    window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                        Lock(data, true, window.name, $('#DelegatedUserGtIdHidden').val());
                    }, null);
                }
            }else{
                Alert(resources_TransferSentDirectly);
            }
        }else{
            Alert(resources_CantLockCCedTransfer);
        }
    }
}
function Recall() {
    if($('#MailboardTable input[type="checkbox"]:checked').length<1){
        Alert(resources_NoRowsSelected);
    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
        Alert("Please select one");
    }else{
        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
        data = JSON.parse(data);
        if (( data.IsRead != "true" && data.IsLocked != "true") || ( data.TransferredToContact == "true" && data.IsRead != "true")) {
            window.parent.ShowConfirmation(resources_Recall, resources_RecallTransferConfirmation, function () {
                RecallMethod(data.BaseDocument.DocumentId, data.TransferId, window.name, true);
            }, null);
        } else {
            window.parent.ShowAlert('info', resources_Alert, resources_CantRecallTransfer);
        }
    }
}


function FillInternal() 
{
	/*var url = document.getElementById("ActionsUrlHidden").value;
    if (GetQueryString('CategoryId') === '13') {
        url += 'StructureContacts';
    } else {
        url += 'addressbookallinternalstructuresandcontacts';
    }
    url += '&token=' + document.getElementById("TokenHidden").value;*/
	  var url = 'CTSC?C=addressbookallinternalstructuresandcontacts&token=' + document.getElementById("TokenHidden").value;
    var rtlVal = "ltr";
    if($("#LanguageHidden").val().toUpperCase()=="AR")
    	rtlVal = "rtl";
    
    $('#cmbFromTransferInt').select2({
        data: []
    });
    
    $('#cmbToTransferInt').select2({
    	data: []
    });
    
    $('#cmbToTransferInt').select2({
    	minimumInputLength: 1,
        placeholder: TransferSearchStruTo ,
        dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
            url: url,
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
                // since we are using custom formatting functions we do not need to alter the remote JSON data
            	transfersToIntContacts = [];
            	transfersToIntContacts.push({ id: '0', text: " ", selected: true });
        		/*var delegationGctId = GetQueryString('delegationGctId');*/
                for (var i = 0; i < result.length ; i++) {
                    if(result[i].Disabled!="true"){
                    	//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
                    	if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
        	                var name = result[i].FullName;
        	                if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
        	                    name = result[i].FullNameAr;
        	                }
        	                transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
        	            }
                   }
                }
                return { results: transfersToIntContacts };
            },
            cache: true
        }
    });
    $('#cmbFromTransferInt').select2({
    	minimumInputLength: 1,
    	placeholder: TransferSearchStruFrom ,
    	dir: rtlVal,
    	ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
    		url: url,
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
    			// since we are using custom formatting functions we do not need to alter the remote JSON data
    			transfersToIntContacts = [];
    			transfersToIntContacts.push({ id: '0', text: " ", selected: true });
    		/*	var delegationGctId = GetQueryString('delegationGctId');*/
    			for (var i = 0; i < result.length ; i++) {
    				if(result[i].Disabled!="true"){
    					//if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
    					if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
    						var name = result[i].FullName;
    						if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
    							name = result[i].FullNameAr;
    						}
    						transfersToIntContacts.push({ id: result[i].roleNumber, text: name + " - " + result[i].roleNumber  , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
    					}
    				}
    			}
    			return { results: transfersToIntContacts };
    		},
    		cache: true
    	}
    });
}

function AcceptTransfer() 
{
	
	
	  if($('#MailboardTable input[type="checkbox"]:checked').length<1){
	        Alert(resources_NoRowsSelected);
	    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
	        Alert("Please select one");
	    }else{
	    	
	    	var transferIds = [];
	    	
	        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
	        data = JSON.parse(data);
	        
	        var isLocked=data.IsLocked;
	        var transferId=data.TransferId;
	        console.log("isLocked "+isLocked);
	        console.log("transferId "+transferId);
	      
	        if(isLocked=="false"){
	        transferIds.push(data.TransferId);
	        var data = JSON.stringify(transferIds);
	    	$.ajax({
	            url: 'CTSC?C=accepttransfers&transferIds='+data,
	            cache: false,
	            type:"POST",
	            success:function(data)
	            {
		            //refreshGrid();
	            	//ShowAndFillGrid('Incoming');
					BuildGrid(1);
	            }
				}).fail(function (xhr) {
	            Alert(resources_CallFailed);
	        });
	        }else{
	        	
	        	Alert(resources_transferAlreadyAccepted);
	        }
	     
	    }
	
	

}


function AcceptTransferAutomatic(transferId)
{
	var transferIds = [];
	transferIds.push(transferId);
    var data = JSON.stringify(transferIds);
	$.ajax({
        url: 'CTSC?C=accepttransfers&transferIds='+data,
        cache: false,
        type:"POST",
        success:function(data)
        {
            //refreshGrid();
        	//ShowAndFillGrid('Incoming');
			//BuildGrid(1);
        }
		}).fail(function (xhr) {
        Alert(resources_CallFailed);
    });

}




function RejectTransfer() 
{
	
	 if($('#MailboardTable input[type="checkbox"]:checked').length<1){
	        Alert(resources_NoRowsSelected);
	    }else if($('#MailboardTable input[type="checkbox"]:checked').length>1){
	        Alert("Please select one");
	    }else{
	    
	    	 var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
		        data = JSON.parse(data);
		        var isLocked=data.IsLocked;
		        if(isLocked=="false"){
	    	
		        	
		        	window.parent.ShowConfirmation(resources_Title, resources_RejectTransferConfirmation, function () { rejectedTransferConfirmed(); }, null, true);
		        
		        }else{
		        	
		        	Alert(resources_transferAlreadyAccepted);
		        	
		        }
	    }
	
	
}


function rejectedTransferConfirmed() 
{
	
	
	    	var transferIds = [];
	    	
	        var data = $('#MailboardTable input[type="checkbox"]:checked').closest("tr").attr("data-action");
	        data = JSON.parse(data);
	        
	        var isLocked=data.IsLocked;
	        var transferId=data.TransferId;
	       
	    
	        if(isLocked=="false"){
		        transferIds.push(data.TransferId);
		        var data = JSON.stringify(transferIds);
		        //alert(data);
			   
		     	$.ajax({
		            url: 'CTSC?C=rejecttransfers&transferIds='+data,
		            cache: false,
		            type:"POST",
		            success:function(data)
		            {
			           // refreshGrid();
			           // window.top.RefreshTree();
//		            	ShowAndFillGrid('Incoming');
		            	  BuildGrid(1);
		            	RefreshCounterLabels();
		            }
					}).fail(function (xhr) {
		            Alert(resources_CallFailed);
		        });
		        }else{
		        	
		        	Alert(resources_transferAlreadyAccepted);
		        }
	
	
	
	
	
	
}

function AddMultiple() {
	debugger
	// mfd - PI
	showGeneralMask();
    OpenAddressBook("${tr.TransferToAddressBook}", true, true, false, true, 'TransferToNameHidden', 'TransferToHidden', '', '', false);
//    $.ajax({
//        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + documentId + '&transferId=' + transferId + '&fromWhere=multipleTransfer'
//    }).then(function () {
//    }).fail(function () {
//    });
}
function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) 
{
	
	var DelegatedUserGtIdHidden   = "";
	var DelegatedDeptIdHidden = "";
	if($('#DelegatedUserGtIdHidden').val() != "")
	{
		DelegatedUserGtIdHidden   = $('#DelegatedUserGtIdHidden').val();
		DelegatedDeptIdHidden = $('#DelegatedDeptIdHidden').val();
	}
	
    var url = 'ShowPage?Template=apps/ctsc/templates/Templates/AddressbookTreeTransfer.html&UseFM=yes&FrameName=home&ShowContact=' + showContact +'&DelegatedUserGtIdHidden='+DelegatedUserGtIdHidden+'&DelegatedDeptIdHidden='+DelegatedDeptIdHidden+ '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true&DocumentCategoryId=' + getQuerystring("CategoryId", "") + '&isTransferMultipleForm=true';
    OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_AddressBook, false, false);
}
function OpenWindow(iframeId, divId, url, width, height, title, resizable, draggable, closeEventHandler,curIframeId, classes, modal) {
	currentDialog = $("#" + divId).dialog({
      /*  dialogClass: classes,*/
        autoOpen: false,
        draggable: draggable,
        height: height,
        width: width,
        modal: true,
        title: title,
        resizable: resizable,
        minimizeLocation: "left",
        close: function (event, ui) {
          /*  $("#" + iframeId).prop('src', '');
            doCallBack(closeEventHandler,curIframeId,window.parent);
            $(this).dialog('destroy');*/ /*CTS J2EE*/
        	
    	hideShowIframIeIssue("false");	
	    setTimeout(function () {
                $("#" + iframeId).prop('src', '');
                if (typeof (closeEventHandler) != "undefined") {
                    dialogCLosedHandler = closeEventHandler;
                    closeEventHandler();
                }
            }, 100);
            currentDialog.dialog('close');
        }
    });
    if (url.indexOf("?") > -1) {
        url += "&time=" + new Date().getTime().toString();
    } else {
        url += "?time=" + new Date().getTime().toString();
    }
    $("#" + iframeId).prop('src', url);
    currentDialog.dialog("open");
    
    hideShowIframIeIssue("true");
}
function hideShowIframIeIssue(show){
	var ua = window.navigator.userAgent;
    var msie = ua.indexOf("MSIE ");

    if (msie > 0 || !!navigator.userAgent.match(/Trident.*rv\:11\./))  // If Internet Explorer, return version number
    {
    	if(window.parent.frames['DialogIframe'] && window.parent.frames['DialogIframe'].document.getElementById("DocumentMainPageRightPanel")){
    		if(show == "true"){
    			window.parent.frames['DialogIframe'].document.getElementById("DocumentMainPageRightPanel").style.display = "none";
    		}else{
    			window.parent.frames['DialogIframe'].document.getElementById("DocumentMainPageRightPanel").style.display = "block";
    		}
    	}
    }
}

function showGeneralMask(){
    window.top.$('#GeneralOverlay').show();
}
