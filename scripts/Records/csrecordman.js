$(document).ready(function() {
    loadFileUpload();
});

// start
$(document).on("click", "#btn_submit", function() {
    var data = {
        link : "Doc",
        action : "cmd_edi",
        actionEdi : "dorecordman"
    };
    $('#fileupload').fileupload("option", "url", data.link);
    $("input[name='actionEdi']").val("dorecordman");
    $("#fileupload input[name=Action]").val(data.action);
    // Submit the form
    $("#fileupload input[name=submitSave]").click();
    loadFileUpload();
});

// load file upload form
function loadFileUpload() {
    var $form = $("#upload_form");
    $form.append($("<div id='tmp_div'>"));
    var UseFM = "yes";
    var Template = "Records/fileupload.htm";
    $('#tmp_div').append(
            $("<input>").attr("type", "hidden").attr("name", "UseFM")
                    .val(UseFM)).append(
            $("<input>").attr("type", "hidden").attr("name", "Template").val(
                    Template));
    $.post($form.attr("action"), $form.serialize(), function(responseHtml) {
        responseHtml = $(responseHtml);
        responseHtml.find(".fileupload-buttons").find("input[type='submit']")
                .hide();
        responseHtml.find(".fileupload-buttons").find("input[type='button']")
                .hide();
        $("#resultUpload_form").html(responseHtml);
    });
    $('#tmp_div').remove();
}