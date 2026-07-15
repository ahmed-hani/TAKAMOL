$(function() {
    $("#tabs").tabs({
        "cache" : true
    });

    $.ajax({
        type : 'POST',
        url : "ShowPage",
        dataType : "html",
        data : {
            "UseFM" : "yes",
            "Template" : "apps/rps/templates/permitions/roles.htm",
            "ReferentialId" : $(".referential").attr("id")
        },
        success : function(data) {
            $("#tabs-1").html(data);
        }
    });

    $.ajax({
        type : 'POST',
        url : "RPSUtils",
        dataType : "html",
        data : {
            "Action" : "getPermitions",
            "Template" : "apps/rps/templates/permitions/rights.htm",
            "ReferentialId" : $(".referential").attr("id")
        },
        success : function(data) {
            $("#tabs-2").html(data);
            if ($("#tabs-2").find(".permitions").length >0) {
                $("a[href=#tabs-2]").show();
            }
        }
    });

});
