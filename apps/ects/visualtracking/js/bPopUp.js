
; (function ($) {

    // DOM Ready
    $(function () {

        // Binding a click event
        // From jQuery v.1.7.0 use .on() instead of .bind()
        $('#my-button').on('click', function (e) {

            // Prevents the default action to be triggered. 
            e.preventDefault();

            // Triggering bPopup when click event is fired
            $('#element_to_pop_up').bPopup({
                           
                scrolling:'yes',
                content: 'iframe', //'ajax', 'iframe' or 'image'
                contentContainer: '.content',
                loadUrl: 'http://www.w3schools.com/', //Uses jQuery.load()
                            
                            
                            

            });


            //$('#element_to_pop_up').bPopup();

        });

    });

})(jQuery);


function closeBPopup() { $('#element_to_pop_up').bPopup().close() }