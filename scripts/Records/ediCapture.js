$(document).ready(function() {
    $("#btn_capture").click();
    loadFileUpload();
});

// get all the running jobs and put theme in the slct_capture_job
$(document).on(
        "click",
        "#capture",
        function() {
            var data = {
                link : "Doc",
                action : "cmd_edi",
                actionEdi : "docapture",
                getnsjobs : "true"

            };
            var $form = $(this);
            $form.append($("<div id='tmp_div'>"));
            $('#tmp_div').append(
                    $("<input>").attr("type", "hidden").attr("name", "actionEdi").val(data.actionEdi)).append(
                    $("<input>").attr("type", "hidden").attr("name", "Action").val(data.action)).append(
                    $("<input>").attr("type", "hidden").attr("name", "getnsjobs").val(data.getnsjobs));

            $.post(data.link, $form.serialize(), function(responseXMl) {
                $('#capture_job').find('option').remove();
                $(responseXMl).find('JOB').each(
                        function() {
                            var Name = $(this).find('NAME').text();
                            $('<option>').val(Name).text(Name).appendTo('#slct_capture_job');
                        });
            });
            $('#tmp_div').remove();
        });

// check if there are job running
function checkRunningJob() {
    if ($("#slct_capture_job").val() == null) {
    }
}

// start job
$(document).on(
        "click",
        "#btn_submit",
        function() {
            var jobName = $("#slct_capture_job").val();
            if (jobName != null) {
                var data = {
                    link : "Doc?JOBNAME="+jobName+"&getnsjobs=false",
                    action : "cmd_edi",
                    actionEdi : "docapture",
                    getnsjobs : "false"
                };
                $('#fileupload').fileupload("option", "url", data.link);
                $("input[name='actionEdi']").val(data.actionEdi);
                $("#fileupload input[name=Action]").val(data.action);
                $('#fileupload').append($("<div id='tmp_div'>"));
                $('#tmp_div').append(
                        $("<input>").attr("type", "hidden").attr("name", "JOBNAME").val(jobName)).append(
                        $("<input>").attr("type", "hidden").attr("name", "getnsjobs").val(data.getnsjobs));
                // Submit the form
                $("#fileupload input[name=submitSave]").click();
                $('#tmp_div').remove();
                loadFileUpload();
            } else {
                alert("No job name selected");
            }

        });

// load file upload form
function loadFileUpload() {
    checkRunningJob();
    var $form = $("#upload_form");
    $form.append($("<div id='tmp_div'>"));
    var UseFM = "yes";
    var Template = "Records/fileupload.htm";
    $('#tmp_div').append(
            $("<input>").attr("type", "hidden").attr("name", "UseFM") .val(UseFM)).append(
            $("<input>").attr("type", "hidden").attr("name", "Template").val( Template));
    $.post($form.attr("action"), $form.serialize(), function(responseHtml) {
        responseHtml = $(responseHtml);
        responseHtml.find(".fileupload-buttons").find("input[type='submit']").hide();
        responseHtml.find(".fileupload-buttons").find("input[type='button']").hide();
        $("#resultUpload_form").html(responseHtml);
    });
    $('#tmp_div').remove();
}