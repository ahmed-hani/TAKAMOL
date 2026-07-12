var storeSub = []; 
var updates = [];
var userDetails = "";
var manageSubFoldersFilled="0";
var del = {};
var fNotifCounter = 0;
var delegationCounter = 0;
var totalNotifCounter = 0;


$(document).ready(function() {
//	$("#h11").text("إشعار");
//	$("#p111").text("..الأعزاء منسوبي الجامعة");
//	$("#p222").text("سعياً من الإدارة العامة للاتصالات وتقنية المعلومات لتحقيق التكامل مع انظمة الاتصالات الإدارية السابقة تمت بحمد الله المرحلة الأولى من عملية تهجير البيانات من النظام السابق 'تواصل' وتم فيها تهجير البيانات من النظام السابق بنسبة 50% حيث يمكن الوصول الى المعاملات المهجرة من خلال صندوق المعاملات (المرسلة والمحفوظة ) وجاري العمل على استكمال المراحل التالية من عملية تهجير البيانات ليتمكن منسوبي الجامعة من الوصول الى جميع معاملاتهم وانجازها بسهولة ويسر...");
//	$('#PoupAnnouncment').modal('toggle');	
	//document.getElementById("iframe_container").src = "ShowPage?Template=apps\/ects\/templates\/Dashboard\/EnjazDashboard.html&UseFM=yes";
	document.getElementById("iframe_container").src = "ShowAdvancedSearchPage?Template=apps/ects/templates/AdvanceSearch/AdvanceSearch.html&UseFM=yes&UseDF=yes&NodeId=30206";
//	document.getElementById("iframe_container").src = "ShowPageGrid?Template=apps/ects/templates/Grid/Grid.html&UseFM=yes&nodeId=30214&NodeId=30214&JSADDON=apps/ctsc/scripts/correspondence_Addon.js";
	
	// Open close right sidebar
	$(".right-sidebar-toggle").on("click", function(e) {
	  e.preventDefault();
	   if((document.getElementById("tab-1") == null))
	   {
		   createSideBarDepartment();
	   }
	  $("#right-sidebar").toggleClass("sidebar-open");
	});
	
	
	$(".navbar-static-side .nav-second-level li").on("click", function() {
		$(".navbar-static-side .nav-second-level li").attr('class', '');
		$(this).attr('class', 'active');
	});

	
	$('#iframe_container_inside').on('load', function() {
        $(this).contents().find(".page-heading").hide();
    });
	
	$('#iframe_container').on('load', function() {
		
//        var elem=document.createElement("script");
//        elem.setAttribute("type","text/javascript");
//        elem.setAttribute("src","apps/ects/scripts/plugins/idle-timer/idle-timer.min.js");
//        $(this).contents().find("body").append(elem);
//        
//        var elem2=document.createElement("script");
//        elem2.setAttribute("type","text/javascript");
//        elem2.setAttribute("src","apps/ects/scripts/cts/cts-idle.js");
//        $(this).contents().find("body").append(elem2);
 
    });

	$('a[data-toggle="tab"]').on('shown.bs.tab', function (e) {
		  var target = $(e.target).attr("href") // activated tab
		  //alert(target);
		  if(target == "#tab-1") {
			  
		  }
		  else if(target == "#tab-2") {
			  if(updates.length == 0)
				getAllSystemUpdates();
			  readnotification();
		  }
		  else if(target == "#tab-3") {
			  if(userDetails == "")
				getUserDetails();
		  }
		});
		
    $("#FirstNameInput").val(document.getElementById('FirstNameHidden').value);
    $("#LastNameInput").val(document.getElementById('LastNameHidden').value);
    $("#FirstNameArInput").val(document.getElementById('FirstNameHiddenAr').value);
    $("#LastNameArInput").val(document.getElementById('LastNameHiddenAr').value);
    $("#PhoneNumberInput").val(document.getElementById('UserPhoneNbr').value);
    $("#FaxNumberInput").val(document.getElementById('UserFaxNbr').value);
    $("#MobilePhoneInput").val(document.getElementById('UserMobile').value);
    $("#EmailInput").val(document.getElementById('UserEmail').value);
    
    $(".nav-header > .logo-element").on("click", function(e) {
  	  	$("#iframe_container").attr('src',"ShowPage?Template=apps/ects/templates/Dashboard/EnjazDashboard.html&UseFM=yes&NodeId=30202");
	});
	
    $('#ctsTitleId').on('click',function(){
    	$("#iframe_container").attr('src',"ShowPage?Template=apps/ects/templates/Dashboard/EnjazDashboard.html&UseFM=yes&NodeId=30202");
      });
//Search upon Enter
	$("#searchBox").keyup(function(e){
		if(e.keyCode == 13) {
			if($(this).val().trim() != "")
				documentSearch($(this).val().trim());
		}
	});
	//Search upon click on Search Icon
	$('#searchBoxBtn').on('click',function(){
		documentSearch($("#searchBox").val().trim());
	  });
	
	$("#color_icon").click(function(){
		var height = "50px";
		if(!$("#color_palette").hasClass("collapsed")){
			height = "200px";
		}
		$(".metismenu").css("max-height", "calc(100% - "+height+")");
		$("#color_palette").animate({
			height: height 
		}, 200, function(){
			if(!$("#color_palette").hasClass("collapsed")){
				$("#color_palette").addClass("collapsed");
			}else{
				$("#color_palette").removeClass("collapsed");
			}
		});
	});
	
	  setInterval(function(){ 
	    	refreshMainMenuCount();
	    }, 1000*60);
	  
	  
	  $(".modal").on('shown.bs.modal', function(){
			$(document).off('focusin.modal');
		});
});

function documentSearch(filter) {
	var data = {
		name: "AdvancedSearch_NEW",
	};
	var postedData = JSON.stringify(data); 
	
	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=GetMenuIdByName",
		data:{"data" :postedData},
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		var menuId = result.MenuId;
		var url = "ShowAdvancedSearchPage?Template=apps\/ects\/templates\/AdvanceSearch\/AdvanceSearch.html&UseFM=yes&UseDF=yes&NodeId=" + menuId + "&filter=" + filter;
		ShowMainContent(url, menuId + "_a", "URL");		
	}).fail(function (xhr) {
		
	});
}

function CreateMainMenu(data)
{
	console.log(data);
	for(var i=0;i<data.length;i++)
	{
		if(data[i].ParentId == 0)
		{
		  var li = document.createElement("li");
		      li.id = data[i].Id;
		  var a  = document.createElement("a");
		  
		  if(data[i].Function != null )
		  {
			  a.id = data[i].Id+"__a"
			  a.setAttribute("url",data[i].Function);
			  a.setAttribute("FunctionType",data[i].FunctionType);
			  a.addEventListener("click",function(e) {
				  ShowMainContent(document.getElementById(this.id).getAttribute('url'), this.id,document.getElementById(this.id).getAttribute('FunctionType'));
				});
		  }
		      
		      
		  var icon  = document.createElement("i");
		      icon.setAttribute("class",data[i].Image);
		  var span = document.createElement("span");
		      span.setAttribute("class","nav-label");
		      span.innerHTML =data[i].Text;

		var count = document.createElement("small");
		  	count.setAttribute("class","label label-warning float-right");
		  	count.innerHTML = data[i].Count;
		a.appendChild(icon);
		a.appendChild(span);
		if(data[i].Count != ""){
			a.appendChild(count);
		}

		  li.appendChild(a);
		  
		  if(data[i].Function != null && data[i].Function =="ManageFolder()"){
		    	
			   // add arrow because this li generate child on click
			   var spanArrow = document.createElement("span");
			   spanArrow.setAttribute("class","fa arrow ");
		       a.appendChild(spanArrow);
		      
				var ul = document.createElement("ul");
			    ul.id = data[i].Id+"_ul"
			    ul.setAttribute("class","nav nav-second-level collapse");
		    	  
		    	$(li).append(ul);
		      }
		  
			document.getElementById("side-menu").appendChild(li); 
		  if(data[i].Name != "Reports_NEW"){
			  CreateSubMenu(data, li, a);
		  }
		}
	}	
}
function CreateSubMenu(data,mainli , ahref)
{
	var mainUl = "";
	var hasChild = false;
	
	for(var i=0;i<data.length;i++)
	{
		if(data[i].ParentId == mainli.id)
		{
			if(storeSub.indexOf(mainli.id) == -1)
			{
				var ul = document.createElement("ul");
				    ul.id = data[i].ParentId+"_ul"
			        ul.setAttribute("class","nav nav-second-level collapse");
				    mainUl = ul;
			        storeSub.push(mainli.id);
			  
			  var li =  document.createElement("li");
			  var a  = document.createElement("a");
			  a.innerHTML = data[i].Text;
			  a.id=data[i].Id+"_a";
			  a.setAttribute("url",data[i].Function);
			  a.setAttribute("FunctionType",data[i].FunctionType);
			  a.addEventListener("click",function(e) {
				  ShowMainContent(document.getElementById(this.id).getAttribute('url'),this.id ,document.getElementById(this.id).getAttribute('FunctionType'));
				});
			  
			
				var count = document.createElement("small");
				  	count.setAttribute("class","label label-warning float-right");
				  	count.innerHTML = data[i].Count;
			
				if(data[i].Count != ""){
					a.appendChild(count);
				}
	
			  li.appendChild(a);
			  ul.appendChild(li);
			  mainli.appendChild(ul);
			  hasChild = true;
			}
			else
			{
				  var li =  document.createElement("li");
				  var a  = document.createElement("a");
				  a.innerHTML = data[i].Text;
				  a.id=data[i].Id+"_a";
				  a.setAttribute("url",data[i].Function);
				  a.setAttribute("FunctionType",data[i].FunctionType);
				  a.addEventListener("click",function(e) {
					  ShowMainContent(document.getElementById(this.id).getAttribute('url'), this.id ,document.getElementById(this.id).getAttribute('FunctionType'));
					});
				  
				var count = document.createElement("small");
				  	count.setAttribute("class","label label-warning float-right");
				  	count.innerHTML = data[i].Count;
			
				if(data[i].Count != ""){
					a.appendChild(count);
				}
				  li.appendChild(a);
				  mainUl.appendChild(li);
				  hasChild = true;
			}
		}
	}
	
	if(hasChild){
		  var span2 = document.createElement("span");
	      span2.setAttribute("class","fa arrow ");
	      ahref.appendChild(span2);
	}
		
}

function switchDepartment(dkey)
{
 	    var data = {
			        defaultDepartment:dkey,
			        token: document.getElementById('TokenHidden').value
			    };
 	    
			    var postedData = JSON.stringify(data);  
			    $.ajax({
			        type: "POST",
			        url:"HomePageServlet?C=SaveUserDepartment",
			        data:{"data" :postedData},
			        processData: true,
					async: false,
			        error: function (xhr) {
			        }
			    }).then(function (result) {
			    	location.href=location.href + "";
//			    	location.reload();
			    }).fail(function (xhr) {
//			        alert(xhr);
			    });
}


function ShowMainContent(url, liId,functionType)
{
	if(functionType == 'Javascript')
	{
		var func = new Function(url);
		func.call();
	}
	else
	{
		if(url.indexOf(";")>0){
			url = url.substr(0, url.indexOf(";")) ;
			}
			
		var urlAttributes = populateAttributesFromUrl(url);
		var letterForm = urlAttributes['LetterForm'];
		if ('true' == letterForm) {
			// Open choose transaction type page.
			var Category = urlAttributes['category'];
			var MainSection = urlAttributes['main-section'];
			var ExtraSection = urlAttributes['extra-section'];
			var physAttachmentsSection = urlAttributes['physAttachments-section'];
			var linksSection = urlAttributes['links-section'];
			
			url = "ShowPage?Template=apps/ects/templates/Correspondence/TransactionType.html&category="+Category+"&main-section="+MainSection+"&extra-section="+ExtraSection + "&physAttachments-section=" + physAttachmentsSection + "&links-section=" + linksSection;
			document.getElementById("iframe_container").src = url;
			
		}else{
			// Templates are not supported, so open directly create correspondence page.
			document.getElementById("iframe_container").src = url;
		}
	}
}

function ManageFolder() {
	var id = $('[url="ManageFolder()"]').attr('id');
	getManageFolderSubMenues(id);
}


function getManageFolderSubMenues(liId){
	var liIdArr=liId.split('__');
	 
	liId=liIdArr[0];
	
	var data = {
			token: document.getElementById('TokenHidden').value,
			currentDept: $("#UserDefaultDepartment").val()
	};

	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=getmanagefoldersforcurrentuseranddept",
		data: data,
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		var ManageFolderDetails = result.details;
	
		$("#"+liId+"_ul").empty();
		for(var i=0;i<ManageFolderDetails.length;i++){
		
			var dkey=ManageFolderDetails[i].DKEY;
			var USER_DKEY=ManageFolderDetails[i].USER_DKEY;

			var MANAGEFOLDER_NAME=ManageFolderDetails[i].MANAGEFOLDER_NAME;
			var USER_CURRENTDEPT=ManageFolderDetails[i].USER_CURRENTDEPT;
			
			var SELECT_DEPT_TYPE=ManageFolderDetails[i].SELECT_DEPT_TYPE;
			
			var DEPTS_ID=ManageFolderDetails[i].DEPTS_ID;

			var action="ShowPageGrid?Template=apps/ects/templates/Grid/Grid.html&UseFM=yes&nodeId=30208&manageFolderId="+dkey+"&manageFolderType="+SELECT_DEPT_TYPE;
					
			var li =  document.createElement("li");
			var a  = document.createElement("a");
			a.innerHTML = MANAGEFOLDER_NAME;
			a.id=dkey+"_mfa";
			a.setAttribute("url",action);
			a.addEventListener("click",function(e) {
				ShowMainContent(document.getElementById(this.id).getAttribute('url'),this.id);
			});
			   
			li.appendChild(a);
			$("#"+liId+"_ul").append(li);
		}
		manageSubFoldersFilled="1";
		//  storeSub.push(liId);

	}).fail(function (xhr) {
		//alert("fail: " + xhr);
	});
}

function populateAttributesFromUrl(url)
{
	var splitUrl = url.split("&");
	var urlAttributes = {};
	for(var i in splitUrl)
	{
		var item = splitUrl[i];
		var keyValue = item.split("=");
		urlAttributes[keyValue[0]] = keyValue[1];
	}
	
	return urlAttributes;
}

function searchAjax(filter)
{
	debugger;
 	$.ajax({
 	      url:"HomePageServlet?C=getctsdepartments&filter="+filter,
 	  //    async: false,
 	      cache: false
 	  }).then(function (data) {
	debugger;

 		  var defRole = document.getElementById("UserDefaultDepartment").value; 

 		 var tabContent = document.getElementById("tab-content");   
 		 var tab1 =  document.getElementById("tab-1");
 		 var messageDiv = document.createElement("div");
 		  
 		 tabContent.appendChild(messageDiv)
 		 
 		 $(".sidebar-message" ).remove();
 		 
 		 for(var i = 0; i < data.userDepartment.length; i++) 
 		  {
 			  if(data.userDepartment[i]!=null)
 			  {

 				  var cla = "sidebar-message";
 				  
 				  if(defRole == data.userDepartment[i].RoleKey)
 					  cla += " active";
 				  
 				  var sidebardiv = document.createElement("div");
 				  sidebardiv.setAttribute("class", cla);
 				 sidebardiv.id=data.userDepartment[i].RoleKey;
 				 sidebardiv.addEventListener("click", function(e) {
 		      		switchDepartment(this.id);
 				});
 				  
 				  var a  = document.createElement("a");
 				  var codeDiv = document.createElement("div");
 				  codeDiv.setAttribute("class","float-left text-center");
 				  var codeSpan = document.createElement("span");
 				  codeSpan.setAttribute("class","badge badge-success");
 				  codeSpan.innerHTML= data.userDepartment[i].RoleCode;
 				  codeDiv.appendChild(codeSpan);
 				  a.appendChild(codeDiv);
 				  var mediaDiv = document.createElement("div");
 				  mediaDiv.setAttribute("class","media-body");
 				 var b = document.createElement("b");
				  if($('#UserLanguage').val() == 'AR')
					  b.innerHTML=data.userDepartment[i].RoleNameAR;
				  else
					  b.innerHTML=data.userDepartment[i].RoleNameEN;
//				  var ic = document.createElement("i");
//				  ic.setAttribute("class","fa fa-send float-right");
				  mediaDiv.appendChild(b);
//				  mediaDiv.appendChild(ic);
				  var br = document.createElement("br");
 				  var br = document.createElement("br");
 				  mediaDiv.appendChild(br);
 				  var sm = document.createElement("small");
 				  sm.setAttribute("class","text-muted font-bold m-t-xs");
 				  sm.innerHTML ="";
 				  mediaDiv.appendChild(sm);
 				  a.appendChild(mediaDiv);
 				  sidebardiv.appendChild(a);
 				  tab1.appendChild(sidebardiv)
 			  }
 		  }
 	  }); 	

}

function createSideBarDepartment()
{
      var tabContent = document.getElementById("tab-content");    
      var tab1 = document.createElement("div");
      	tab1.id = "tab-1";
      	tab1.setAttribute("class","tab-pane side_management active");
      	tabContent.appendChild(tab1);
      	
      var sidebarTitle = document.createElement("div");
      	sidebarTitle.setAttribute("class","sidebar-title");
      	var header = document.createElement("h3");
      	header.setAttribute("class","green_color");
      	header.innerHTML = '<i class="fa fa-desktop"></i> ' + document.getElementById("BelongDepartments").value;
      	sidebarTitle.appendChild(header);
      	var search  = document.createElement("input");
      	search.setAttribute("type","text");
      	search.setAttribute("placeholder", document.getElementById("DepartmentPlaceHolder").value);
      	search.setAttribute("class","form-control mng_search");
      	search.setAttribute("name","mng-search");
      	search.id = "search_placeHolder";
debugger;
      	search.addEventListener("keyup", function(e) {
	debugger;
      		searchAjax(document.getElementById(this.id).value);
		});
      	sidebarTitle.appendChild(search);
      	tab1.appendChild(sidebarTitle);
      	searchAjax("");
}

function SaveUserProfileold() {
	if(ValidateForm())
		{
                data = {
                	token: document.getElementById('TokenHidden').value,
                    firstName: $("#FirstNameInput").val(),
                    lastName: $("#LastNameInput").val(),
                    firstNameAr: $("#FirstNameArInput").val(),
                    lastNameAr: $("#LastNameArInput").val(),
                    phoneNbr: $("#PhoneNumberInput").val(),
                    faxNbr: $("#FaxNumberInput").val(),
                    mobileNbr: $("#MobilePhoneInput").val(),
                   eMail: $("#EmailInput").val()
             
                };
                postedData = JSON.stringify(data);
                $.ajax({
                    type: "POST",
                    url: "HomePageServlet?C=SaveUserInfo",
                    data:{"data" :postedData},
                    processData: true,
                    error: function (xhr) {
                    }
                }).then(function () {
                	$('#profileModal').modal('toggle');
                    SaveSuccess('True');
                }).fail(function (xhr) {
//                    alert(xhr);
                });
		}
}

function ValidateForm() {
    if ($('#FirstNameInput').val() == '' || $('#LastNameInput').val() == '' || $('#FirstNameArInput').val() == '' || $('#LastNameArInput').val() == '' ||
        $('#EmailInput').val() == '' ) {
       alert(resources_FillMandatoryFields);
        return false;
    } else {
        if (!isValidEmailAddress($('#EmailInput').val())) {
            alert(resources_EnterValidEmail);
            return false;
        }
        if ($('#PhoneNumberInput').val() != '' && !$.isNumeric($('#PhoneNumberInput').val())) {
            alert(resources_EnterValidPhone);
            return false;
        }
        if ($('#FaxNumberInput').val() != '' && !$.isNumeric($('#FaxNumberInput').val())) {
            alert(resources_EnterValidFax);
            return false;
        }
        if ($('#MobilePhoneInput').val() != '' && !$.isNumeric($('#MobilePhoneInput').val())) {
            alert(resources_EnterValidMobile);
            return false;
        }
      
      
        return true;
    }
}

function isValidEmailAddress(emailAddress) {
    var pattern = /^([a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+(\.[a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+)*|"((([ \t]*\r\n)?[ \t]+)?([\x01-\x08\x0b\x0c\x0e-\x1f\x7f\x21\x23-\x5b\x5d-\x7e\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|\\[\x01-\x09\x0b\x0c\x0d-\x7f\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]))*(([ \t]*\r\n)?[ \t]+)?")@(([a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.)+([a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.?$/i;
    return pattern.test(emailAddress);
};


function SaveSuccess(refreshparent) {
	
	Swal.fire({
		  title: '',
		  text: resources_SuccessfullySaved,
		  icon: 'success',
		  showCancelButton: false,
		  confirmButtonColor: '#3085d6',
		  confirmButtonText: 'OK'
		}).then(function(result) {
			 if (refreshparent == 'True') {
			        window.parent.location.reload();
			    }
		});
	
}

function getAllSystemUpdates() {
	var data = {
		token: document.getElementById('TokenHidden').value
	};

	var postedData = JSON.stringify(data);  
	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=getallsystemupdates",
		data:{"data" :postedData},
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		$("#tab-2 > .sidebar-title small").html(result.Title);
		updates = result.SystemUpdates;
		for(var i=0; i<updates.length; i++) {
			var update = updates[i];
			var li = "<li id='notif_" + update.DKEY + "'>" + 
					 "<a href='#'>";
			
			li += "<span class='label label-primary float-right' onclick='dismissNotification(" + update.DKEY + ")'><i class='fa fa-close'></i></span>"

			li += "<h4><i class='fa fa-bell-o text-warning'></i> " + update.UPDATE_NAME + "</h4>" + 
				  update.UPDATE_DETAILS +
				  "<div class='small text-muted m-t-xs'>"+home_update_time+ " "+ update.UPDATE_DATE + "</div>" + 
				  "</a>" + 
				  "</li>";
			$("#tab-2 ul").append(li);
		}
	}).fail(function (xhr) {
//		alert("fail: " + xhr);
	});
}

function readnotification(){
	
	 $.ajax({
			type: "POST",
			url:"HomePageServlet?C=ReadNotification",
			async: false,
			error: function (xhr) {
			}
		  }).then(function (result) {
		//	  $("#systemUpdatesCounter").hide();
		  }).fail(function (xhr) {
			  
		  });
	
}

function dismissNotification(id) {
	$("#notif_" + id).remove();
	var data = {
		id: id
	};
	/*var counter = $("#systemUpdatesCounter").text();
	counter--;
	if(counter == 0)
		$("#systemUpdatesCounter").hide();
	else
		var counter = $("#systemUpdatesCounter").text(counter);
*/
	var postedData = JSON.stringify(data); 
	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=DismissNotification",
		data:{"data" :postedData},
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		
	}).fail(function (xhr) {
		
	});
}

function getUserDetails() {
	$('.tab-content').addClass('sk-loading');
	var data = {
		token: document.getElementById('TokenHidden').value
	};
	
	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=getuserdetails",
		data: data,
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		userDetails = result.details;
		
		if(userDetails.LANGUAGE == "ar") {
			$("#langAr").prop("checked", true);
		}
		else if(userDetails.LANGUAGE == "en") {
			$("#langEn").prop("checked", true);
		}
		
		if(userDetails.SRV_EMAIL == "true") {
			$("#not_mail_side").trigger('click');
		}
		
		/*if(userDetails.SRV_SMS == "true") {
			$("#not_sms_side").trigger('click');
		}*/
		$('.tab-content').removeClass('sk-loading');
			
		$('#tab-3 input[type=radio][name=lang]').change(function() {
			changeUserDetails("language", this.value.toUpperCase());
		});
		
		$('#not_mail_side').change(function(){
			changeUserDetails("srv_email", $(this).is(':checked'));
		});
		/*
		$('#not_sms_side').change(function(){
			changeUserDetails("srv_sms", $(this).is(':checked'));
		});*/
	}).fail(function (xhr) {
//		alert("fail: " + xhr);
	});
}

function changeUserDetails(field, value) {
	var data = {
		token: document.getElementById('TokenHidden').value,
		field: field,
		value: value
	};
	
	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=ChangeUserDetails",
		data: data,
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		if(result.result == "success" && field == "language") {
			location.reload();
//			location.href=location.href + "?ctsapp=true";
		}
	}).fail(function (xhr) {
//		alert("fail: " + xhr);
	});
}

function createDelegation(delegation)
{
	delegationCounter=delegation.length;
	
	for(var j = 0;j<delegation.length;j++)
	{
		var noteUl = document.getElementById("notificationUL");
		var li = document.createElement("li");
		var a  = document.createElement("a");
		a.setAttribute("class","dropdown-item");
		var div = document.createElement("div");
		div.id= delegation[j].DKEY;
		del[delegation[j].DKEY] = delegation[j];
		div.addEventListener("click",function(e) {
			  switchToDelegate(this.id);
			});
		var p = document.createElement("p");
		var i = document.createElement("i");
		i.setAttribute("class","fa fa-bell-o fa-fw text-warning");
		p.innerHTML = resources_delegation+": <span class='text-success'>"+delegation[j].DELEGATING_USER_NAME+"</span>";
		var span = document.createElement("span");
		span.setAttribute("class","text-muted small");
		span.innerHTML = "ينتهى في: " + (delegation[j].END_DATE ? delegation[j].END_DATE.split(" ")[0] : resource_InfiniteEndDate);
		var span2 = document.createElement("span");
		span2.setAttribute("class","text-muted small");
		span2.innerHTML = "سبب التفويض: " + (delegation[j].DELEGATION_REASON);
		var br = document.createElement("br");

		li.appendChild(a);
		a.appendChild(div);
		div.appendChild(p);
		p.prepend(i);
		div.appendChild(span);
		div.appendChild(br);
		div.appendChild(span2);
		
		noteUl.appendChild(li);
	}


}

function createRejectedDelegations(delegation) {

	delegationCounter += delegation.length;
	
	for(var j = 0;j<delegation.length;j++) {
		var noteUl = document.getElementById("notificationUL");
		var li = document.createElement("li");
		li.setAttribute("id", "reject_" + delegation[j].DKEY);
		var a  = document.createElement("a");
		a.setAttribute("class","dropdown-item");
		var div = document.createElement("div");
		div.id= delegation[j].DKEY;
		del[delegation[j].DKEY] = delegation[j];
		div.addEventListener("click",function(e) {
			deleteDelegation(this.id);
		});
		var p = document.createElement("p");
		var i = document.createElement("i");
		i.setAttribute("class","fa fa-bell-o fa-fw text-warning");
		p.innerHTML = "<span class='text-success'>"+delegation[j].NAME+"</span> " + del_rejected_notif + delegation[j].END_DATE.split(" ")[0];
		var span = document.createElement("span");
		span.setAttribute("class","text-muted small");
		span.innerHTML = del_press_to_delete;
		li.appendChild(a);
		a.appendChild(div);
		div.appendChild(p);
		p.prepend(i);
		div.appendChild(span);
		
		noteUl.appendChild(li);
	}
}

function deleteDelegation(id) {
	$('.ibox-content').addClass('sk-loading');
	$.ajax({
		url: 'HomePageServlet?C=StopDelegation&token=' + $("TokenHidden").val() + '&delegationId=' + id
	}).then(function (data) {

		$('.ibox-content').removeClass('sk-loading');
		$("#reject_" + id).remove();
		delegationCounter--;
		showHideNitifcationSection();
		Swal.fire({
			title: del_deleted,
			text: del_deleted_success,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'success'
		});
	});
}

function switchToDelegate(id)
{
	if(!del[id].hasOwnProperty('IS_ACCEPTED')) {
		Swal.fire({
			title: del_wanna_accept,
			text: new_corr_fire_desc,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: new_corr_yes,
			cancelButtonText: new_corr_no,
			closeOnConfirm: false,
			closeOnCancel: false
		}).then(function(result) {
			if (result.value) {
				setDelegation(id)
			}
			else {
				$.ajax({
					url: 'HomePageServlet?C=RejectDelegation&token=' + $("TokenHidden").val() + '&delegationId=' + id
				}).then(function (data) {

					$("#" + id).closest("li").remove();
					delegationCounter--;
					showHideNitifcationSection();
					Swal.fire({
						title: del_rejected,
						text: del_rejected_success,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
				});
			}
		})
	}
	else {
		setDelegation(id);
	}
}

function setDelegation(id) {
	var json = del[id];
	var postedData = JSON.stringify(json);  
	$.ajax({
		type: "POST",
		url:"HomePageServlet?C=SetDelegation",
		data:{"data" :postedData},
		processData: true,
		async: false,
		error: function (xhr) {
		}
	}).then(function (result) {
		location.reload();
	}).fail(function (xhr) {
		// alert(xhr);
	});
}

function cancelDelegation()
{
	var userDel = document.getElementById("delegate_for").value;
	var data = {user:userDel};
	var postedData = JSON.stringify(data);  
    $.ajax({
        type: "POST",
        url:"HomePageServlet?C=CancelDelegation",
        data:{"data" :postedData},
        processData: true,
		async: false,
        error: function (xhr) {
        }
    }).then(function (result) {
    	location.reload();
    }).fail(function (xhr) {
//        alert(xhr);
    });
}
	

function ManageGroups() {
    var url = 'ShowPage?Template=apps/ects/templates/ManageGroups/ManageGroups.html&UseFM=yes' ;
	document.getElementById("iframe_container").src = url;
}


function logout()
{
	window.open("logout?redirect=start","_self");
//	window.open("logout?GLO=true&redirect=https://sts.moe.gov.sa/adfs/ls/?wa=wsignout1.0","_self");
	//window.location.replace("https://sts.moe.gov.sa/adfs/ls/?wa=wsignout1.0");
}

function loadTemplates(){
	
	var documentCategory=$("#category").val();
	var token = $("#Token").val();
    $.ajax({
        url:'CTSC?C='+ 'TemplatesNew&token=' + token + '&documentCategory=' + documentCategory  +'&IsTemplate=true&Type=G',
        async : false,
    }).then(function (data) {

    	$("#templatesList1").empty();
    	
    	var halfData = (data.length / 2 ).toFixed();
		for(var i = 0 ; i < halfData  ; i++){
			var viewId = data[i].VIEW_ID;
			var name = data[i].Name;
			var viewName = data[i].VIEW_NAME;
			
			var mainSection = viewId + "_Main";
			var extraSection = viewId + "_Sub";
			var documentCategoryId = data[i].ID;
			var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category="+$("#category").val()+"&main-section="+mainSection+"&extra-section="+extraSection + "&physAttachments-section=" + $("#physAttachments-section").val() + "&links-section=" + $("#links-section").val() +"&documentCategoryId="+documentCategoryId + '&folderView=' + viewName;
			$("#templatesList1").append('<li class="" ><a href="#" onclick="newCorrespondenceWithTemplate(\'' + url + '\');" >'+ name +'</a></li>');
		}
		for(var i = halfData++ ; i < data.length ; i++){
			var viewId = data[i].VIEW_ID;
			var name = data[i].Name;
			var viewName = data[i].VIEW_NAME;
			
			var mainSection = viewId + "_Main";
			var extraSection = viewId + "_Sub";
			var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category="+$("#category").val()+"&main-section="+mainSection+"&extra-section="+extraSection + "&physAttachments-section=" + $("#physAttachments-section").val() + "&links-section=" + $("#links-section").val() +"&documentCategoryId="+documentCategoryId + '&folderView=' + viewName;
			$("#templatesList1").append('<li class="" ><a href="#" onclick="newCorrespondenceWithTemplate(\'' + url + '\');" >'+ name +'</a></li>');
		}
    });
    
    $("#c_templates").show();
}

function OpenFollowRules()
{
	document.getElementById("iframe_container").src = "ShowPage?Template=apps/ects/templates/FollowUp/FollowUpRules.html&UseFM=yes";
}

function refreshMainMenuCount(){
    $.ajax({
	    type: "POST",
        url:"HomePageServlet?C=getMainMenuList",
		async: false,
        error: function (xhr) {
        }
	}).then(function (result) {
		for(var i=0; i< result.length; i++){
			if(result[i].Count!=""){
				if($("a#" + result[i].Id + "_a").length > 0){					
					$("a#" + result[i].Id + "_a small.label").html(result[i].Count);
				}
				if($("a#" + result[i].Id + "__a").length > 0){					
					$("a#" + result[i].Id + "__a small.label").html(result[i].Count);
				}
			}
		}
	}).fail(function (xhr) {
	});
}

function DownloadUserGuid(){
	
    var filewithPath=$("#ES_CONTEXT").val()+"/userguid/TAKAMOL _CTS_UserGuide V1.1.pdf";
    window.open(filewithPath);   
}

function RedirectToDMS(){
    var filewithPath=$("#ES_CONTEXT").val()+"/DMSC";
    window.open(filewithPath);   
}

function createNotifications(notificationsArr)
{
	fNotifCounter =notificationsArr.length;
	showHideNitifcationSection();
	for(var j = 0;j<notificationsArr.length;j++)
	{
		var noteUl = document.getElementById("notificationUL");
		var li = document.createElement("li");
		li.setAttribute("class","notifTransfer-"+notificationsArr[j].TRANSFER_ID);
		li.id="notif-"+notificationsArr[j].DKEY;
		var a  = document.createElement("a");
		a.setAttribute("class","dropdown-item");
		var div = document.createElement("div");
		div.id= notificationsArr[j].DKEY;
		div.setAttribute("FOLDER_ID", notificationsArr[j].FOLDER_ID);
		div.setAttribute("TRANSFER_ID", notificationsArr[j].TRANSFER_ID);
		div.setAttribute("NOTIF_TYPE", notificationsArr[j].TYPE);
		div.addEventListener("click",function(e) {
			  openNotification(this.id,this.getAttribute("FOLDER_ID"),this.getAttribute("TRANSFER_ID"),this.getAttribute("NOTIF_TYPE"));
			});
		var p = document.createElement("p");
		var i = document.createElement("i");
		i.setAttribute("class","fa fa-bell-o fa-fw text-warning");
		p.innerHTML = eval('resources_'+notificationsArr[j].TYPE)+": <span class='text-success'>"+notificationsArr[j].FIRSTNAME_AR+" "+notificationsArr[j].LASTNAME_AR+"</span>";
		var span = document.createElement("span");
		span.setAttribute("class","text-muted small");
		span.innerHTML = resources_REFERENCE_NUMBER+": "+ notificationsArr[j].TEXT;
		var span2 = document.createElement("span");
		span2.setAttribute("class","text-muted small");
		span2.innerHTML = resources_Date+": " + (notificationsArr[j].DATE_HIJRI) +" "+ (notificationsArr[j].NOTIF_TIME);
		var br = document.createElement("br");

		li.appendChild(a);
		a.appendChild(div);
		div.appendChild(p);
		p.prepend(i);
		div.appendChild(span);
		div.appendChild(br);
		div.appendChild(span2);
		
		noteUl.appendChild(li);
	}

	

}

function openNotification(id,FOLDER_ID,TRANSFER_ID,NOTIF_TYPE){
	
	//alert("Open Notificaiton: FOLDER_ID: "+FOLDER_ID+", TRANSFER_ID: "+TRANSFER_ID+", NOTIF_TYPE: "+NOTIF_TYPE);
	debugger;
	var ariaExpanded=document.getElementById('6629__a').getAttribute('aria-expanded');
	if(ariaExpanded=="false" || ariaExpanded==null){
	$("#6629__a").trigger("click");
	}
	if(NOTIF_TYPE=="RequestStatement" || NOTIF_TYPE=="CloseFollowUp" || NOTIF_TYPE=="OpenFollowUp" || NOTIF_TYPE=="RejectExtensionRequest" || NOTIF_TYPE== "AcceptExtensionRequest"){
		$("#6635_a").click();
		  ShowMainContent(document.getElementById("6635_a").getAttribute('url'), this.id,document.getElementById("6635_a").getAttribute('FunctionType'));
		} else{
			
			$("#6637_a").click();
			  ShowMainContent(document.getElementById("6637_a").getAttribute('url'), this.id,document.getElementById("6637_a").getAttribute('FunctionType'));
			
			
		}
	
	
	$.ajax({
		url: 'HomePageServlet?C=ClearNotifications&transferId=' + TRANSFER_ID
	}).then(function (data) {
		fNotifCounter =data.count;
		showHideNitifcationSection();
		//$("#notif-"+id).remove();
		$(".notifTransfer-"+TRANSFER_ID).remove();
	});
	
	
}

function showHideNitifcationSection(){
	totalNotifCounter=parseInt(delegationCounter)+parseInt(fNotifCounter);
	if(totalNotifCounter > 0) {
		document.getElementById("notCounter").innerHTML = totalNotifCounter;
		$(".notificationSection").show();
	}
	else {
		$(".notificationSection").hide();
	}
}

function changeLang(){
	var language = "AR";
	if(language1 == "AR"){
		language = "EN";
	}
	changeUserDetails("language", language);
}

// Save new Survey     
$("#newUserSurveyFormId").submit(function (e) {
	e.preventDefault();
	var formJson = serializeFormJSON($(this));
		$.ajax({
			type: "POST",
			url: "HomePageServlet?C=SaveUserSurvey&userId="+document.getElementById('TokenHidden').value,
			data: formJson,
			success: function (data) {					 
				$('#PopupSurvey').modal('hide');
				
				Swal.fire({
					title: resources_UserSurveySaved,
					text: resources_UserSurveySavedSuccessfully,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});
			}
		});
});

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




