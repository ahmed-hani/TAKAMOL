$(document).ready(function() {
debugger;
  if ($('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  var msg_dir = 'toast-bottom-left';
  }else{
	  var msg_dir = 'toast-bottom-right';
  }
	  
  // TOAST 
  function Toast(type, css, msg) {
    this.type = type;
    this.css = css;
    this.msg = msg + '<br/><span>'+resources_ProjectOrganization+'</span><br/>';
  }
  
  var toasts = [
   // new Toast('info', msg_dir, resources_Welcome),
    // new Toast('warning', 'toast-bottom-left', 'تجريبي!'),
    // new Toast('info', 'toast-bottom-left', 'ليك معاملة جديدة!'),
    // new Toast('light', 'toast-bottom-left', 'ليك إحالة !')
  ];
  
  $.ajax({
	type: "POST",
	url:"HomePageServlet?C=CheckSystemUpdates",
	async: false,
	error: function (xhr) {
	}
  }).then(function (result) {
	  if(result != "0") {
		  toasts.push(new Toast('info', msg_dir, resources_NewUpdates));
		//  $("#systemUpdatesCounter").removeClass('d-none');
		//  $("#systemUpdatesCounter").text(result);
		  delayToasts();

	  }
  }).fail(function (xhr) {
	  
  });
  
  toastr.options = {
    "closeButton": true,
    "debug": false,
    "newestOnTop": false,
    "progressBar": true,
    "positionClass": "toast-bottom-left",
    "preventDuplicates": false,
    "onclick": null,
    "showDuration": "300",
    "hideDuration": "1000",
    "timeOut": "8000",
    "extendedTimeOut": "1000",
    "showEasing": "swing",
    "hideEasing": "swing",
    "showMethod": "fadeIn",
    "hideMethod": "fadeOut"
  }
  //
  var i = 0;
  // show
//  delayToasts();
  //
  function delayToasts() {
    if (i === toasts.length) { return; }
    var delay = i === 0 ? 0 : 2000;
    window.setTimeout(function () { showToast(); }, delay);
  }
  
  
  function showToast() {
	//if(i == 1) {
		toastr.options.onclick = function() {
			$(".right-sidebar-toggle").click();
			$("#right-sidebar a[href='#tab-2']").click();
			
			readnotification();
			
			
	//	}
	}
    var t = toasts[i];
    toastr.options.positionClass = t.css;
    toastr[t.type](t.msg);
    i++;
    delayToasts();
  }
  // END TOAST

});