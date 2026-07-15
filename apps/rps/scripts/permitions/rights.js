
$(function() {

    $(".ADDS").change(function() {
        $(".right[name='ADD']").attr("checked", this.checked).trigger("change");
    });
    $(".DELETES").change(function() {
        $(".right[name='DELETE']").attr("checked", this.checked).trigger("change");
    });
    $(".CHANGES").change(function() {
        $(".right[name='CHANGE']").attr("checked", this.checked).trigger("change");
    });
    $(".CREATES").change(function() {
        $(".right[name='CREATE']").attr("checked", this.checked).trigger("change");
    });
    $(".UPDATES").change(function() {
        $(".right[name='UPDATE']").attr("checked", this.checked).trigger("change");
    });




    $(".right").change(function() {
        var permition = $(this).parents(".permition");
        var alias = permition.attr("alias");

        var value = 0;
        permition.find(".right").each(function() {
            if (this.checked) {
                value += parseInt($(this).attr("value"));
            }
        });

        $.ajax({
            type : 'POST',
            url: "RPSUtils",
            dataType: "html",
            data: {
                "Action" : "setPermition",
                "Alias" : alias,
                "ReferentialId" : $(".permitions").attr("referentialId"),
                "RuleId" : $(".permitions").attr("ruleId"),
                "Perm" : value
            },
            success: function( data ) {
                $(".rulesDetails").html(data);
            }
          });

    });



});


