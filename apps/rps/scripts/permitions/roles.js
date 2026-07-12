$(function() {
    rpsRoles.displayAllRoles();



    $(".addRoles").click(function() {
        rpsRoles.addRoles();
    });

    $(".removeRoles").click(function() {
        rpsRoles.removeRoles();
    });

});

var rpsRoles ={

        displayRoles : function() {
            $.ajax({
                type : 'POST',
                url : "RPSUtils",
                dataType : "html",
                data : {
                    "Action" : "getReferential",
                    "Template" : "apps/rps/templates/permitions/referentialRoles.htm",
                    "ReferentialId" : $(".referential").attr("id")
                },
                success : function(data) {
                    $("#roles").html(data);
                    rpsRoles.hideAssignedRoles();
                }
            });
        },

        hideAssignedRoles : function() {
            $(".referentialRoles").find("input").each(function(){
                $(".allroles").find('input[csKey="' + $(this).attr("csKey") + '"]').parent().hide();;
            });
        },

        displayAllRoles : function() {
            $.ajax({
                type : 'POST',
                url : "CoreMng?Template=apps/core/templates/security/adminConsole/app_ifr_allroles.htm&Category=Role&Action=List",
                dataType : "html",
                data : {

                },
                success : function(data) {
                    $("#roleList").html(data);
                    rpsRoles.displayRoles();
                }
            });
        },


        addRoles : function() {
            var rkeys =[];
            $(".allroles").find("input:checked").each(function(){
                rkeys.push($(this).attr("csKey"));
            });
            $.ajax({
                type : 'POST',
                url : "RPSUtils",
                dataType : "xml",
                data : {
                    "Action" : "setRoles",
                    "Operation" : "ADD",
                    "ReferentialId" : $(".referential").attr("id"),
                    "RolesId" : rkeys.toString()
                },
                complete : function(data) {
                    rpsRoles.displayRoles();
                }
            });
        },

        removeRoles : function() {
            var rkeys =[];

            $(".referentialRoles").find("input:checked").each(function(){
                rkeys.push($(this).attr("csKey"));
            });
            $.ajax({
                type : 'POST',
                url : "RPSUtils",
                dataType : "xml",
                data : {
                    "Action" : "setRoles",
                    "Operation" : "REMOVE",
                    "ReferentialId" : $(".referential").attr("id"),
                    "RolesId" : rkeys.toString()
                },
                complete : function(data) {
                    rpsRoles.displayRoles();
                    rpsRoles.displayAllRoles();
                }
            });
        }
};