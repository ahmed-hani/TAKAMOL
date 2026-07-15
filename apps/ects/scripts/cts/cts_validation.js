$(document).ready(function () {
  /*===validation===*/
  $('.cts_validation').each(function() {  // selects all forms with class="cts_validation"
    $(this).validate({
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

  });
});