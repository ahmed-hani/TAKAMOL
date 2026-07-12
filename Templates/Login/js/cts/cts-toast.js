$(document).ready(function() {

  // TOAST
  function Toast(type, css, msg) {
    this.type = type;
    this.css = css;
    this.msg = msg + '<p>وزارة الشؤون البلدية والقروية<b>وزارة بلا ورق :)</b><p>';
  }
  var toasts = [
    new Toast('success', 'toast-bottom-left', 'مرحبا بك، محمد'),
    new Toast('warning', 'toast-bottom-left', 'تجريبي!'),
    new Toast('info', 'toast-bottom-left', 'ليك معاملة جديدة!'),
    new Toast('light', 'toast-bottom-left', 'ليك إحالة !')
  ];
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
  delayToasts();
  //
  function delayToasts() {
    if (i === toasts.length) { return; }
    var delay = i === 0 ? 0 : 2000;
    window.setTimeout(function () { showToast(); }, delay);
  }
  function showToast() {
    var t = toasts[i];
    toastr.options.positionClass = t.css;
    toastr[t.type](t.msg);
    i++;
    delayToasts();
  }
  // END TOAST

});