$(document).ready(function(){
    $('.folderThumbContainer img').hover(function() {
        $(this).css("cursor", "pointer");
        $(this).stop().animate({opacity: "0.8"}, 'fast');
    });
    $('.folderThumbContainer img').mouseout(function() {
        $(this).css("cursor", "pointer");
        $(this).stop().animate({opacity: "1"}, 'fast');
    });
});

function showHideFolder(folderId){
    var documentsContainer = "folderThumbContainer_"+folderId;
    var documentsContainerDisplay = $("#"+documentsContainer+ " div").css('display');
    if(documentsContainerDisplay == "block"){
        $("#"+documentsContainer+ " div").fadeOut( "fast", function() {});
    }else{
        $("#"+documentsContainer+ " div").fadeIn( "fast", function() {});
    }
}