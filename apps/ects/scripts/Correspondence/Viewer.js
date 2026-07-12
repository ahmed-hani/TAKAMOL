$(document).ready(function () {

	  /*============ PDF Viewer=============*/
	   $('#iframe_container_inside').on('load', function() {
	    	$(".box_pdf #iframe_container_inside").contents().find(".pdf-toolbar").hide();
	    	$(".box_pdf #iframe_container_inside").contents().find("#viewerContainer").css('padding-top', '0px');
	    	$("#iframe_container_inside").contents().find("#viewerContainer").addClass('hide_scroll');
	    });

    $('#viewPDF').click(function(){
        $("#iframe_container_inside").appendTo($('#pdfModal .modal-body'));
    });

    $('#pdfModal .close-modal').click(function(){
        $("#iframe_container_inside").appendTo($('#box_viewer .box_pdf #pdfContent'));
    });
});