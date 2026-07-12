$(document).ready(function () {

	
	
	
	   $('#iframe_container_inside').on('load', function() {
	    	$(".box_pdf #iframe_container_inside").contents().find(".pdf-toolbar").hide();
	    	$(".box_pdf #iframe_container_inside").contents().find("#viewerContainer").css('padding-top', '0px');
	    	$("#iframe_container_inside").contents().find("#viewerContainer").addClass('hide_scroll');
	    	
	    });
	
	   /*============ PDF Viewer=============*/
    $("#expand_screen2").on("click", function () {
        if($('#box_tabs').hasClass('col-lg-7')){
            $('#box_tabs').addClass("col-lg-6").removeClass("col-lg-7");
            $('#box_viewer').addClass("col-lg-6").removeClass("col-lg-5");
        }else{
            $('#box_tabs').addClass("col-lg-7").removeClass("col-lg-6");
            $('#box_viewer').addClass("col-lg-5").removeClass("col-lg-6");
        }
    });

    $('#viewPDF').click(function(){
        $("#iframe_container_inside").appendTo($('#pdfModal .modal-body'));
    });

    $('#pdfModal .close-modal').click(function(){
        $("#iframe_container_inside").appendTo($('#box_viewer .box_pdf #pdfContent'));
    });
	
});