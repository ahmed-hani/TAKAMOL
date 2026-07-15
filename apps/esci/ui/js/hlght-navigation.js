var initHlghtPopup = function(){
    var highlights;
    var currHighlights;
    var count;

    $( "#first" ).button({
      text: false,
      icons: {
        primary: "ui-icon-seek-start"
      }
    }).click(function(event){
        var currElement= highlights[currHighlights];
        $(currElement).removeClass("selected");
        currHighlights = 0;
        currElement= highlights[currHighlights];
        $(currElement).addClass("selected");

        $( "#next" ).button( "enable" );   
        $( "#last" ).button( "enable" );   
        $( "#previous" ).button( "disable" );   
        $( "#first" ).button( "disable" );   
        
        $("#indexCurrWord").text(currHighlights+1);  
        $('#doc-fields').animate({
            scrollTop: ($(currElement).offset().top - $("#win-hl").offset().top ) + $("#doc-fields").scrollTop() - 60
        }, 1000);

    });

    $( "#previous" ).button({
      text: false,
      icons: {
        primary: "ui-icon-seek-prev"
      }
    }).click(function(event){
        var currElement = highlights[currHighlights];
        $(currElement).removeClass("selected");
        currHighlights--;
        $(highlights[currHighlights]).addClass("selected"); 
        if(currHighlights == 0){
          $( "#previous" ).button( "disable" );
          $( "#first" ).button( "disable" );
        }
        if(currHighlights != count-1){
          $( "#next" ).button( "enable" ); 
          $( "#last" ).button( "enable" );       
        }
       $("#indexCurrWord").text(currHighlights+1);  
        $('#doc-fields').animate({
            scrollTop: ($(highlights[currHighlights]).offset().top - $("#win-hl").offset().top ) + $("#doc-fields").scrollTop() - 60
        }, 1000);

    });

    $( "#next" ).button({
      text: false,
      icons: {
        primary: "ui-icon-seek-next"
      }
    }).click(function(event){
        var currElement= highlights[currHighlights];
        $(currElement).removeClass("selected");
        currHighlights++;
        currElement= highlights[currHighlights];
        $(currElement).addClass("selected");  

        $( "#previous" ).button( "enable" );
        $( "#first" ).button( "enable" );
        if(count == currHighlights+1){
          $( "#next" ).button( "disable" );
          $( "#last" ).button( "disable" );
        }

        $("#indexCurrWord").text(currHighlights+1); 
        $('#doc-fields').animate({
            scrollTop: ($(currElement).offset().top - $("#win-hl").offset().top ) + $("#doc-fields").scrollTop() - 60
        }, 1000);
    });
    
    $( "#last" ).button({
      text: false,
      icons: {
        primary: "ui-icon-seek-end"
      }
    }).click(function(event){
        var currElement= highlights[currHighlights];
        $(currElement).removeClass("selected");
        currHighlights = count - 1;
        currElement= highlights[currHighlights];
        $(currElement).addClass("selected");
        
        $( "#next" ).button( "disable" );
        $( "#last" ).button( "disable" );
        $( "#previous" ).button( "enable" );
        $( "#first" ).button( "enable" );
        $("#indexCurrWord").text(currHighlights+1);  
        $('#doc-fields').animate({
            scrollTop: ($(currElement).offset().top - $("#win-hl").offset().top ) + $("#doc-fields").scrollTop() - 60
        }, 1000);
    });
    
    
        //initialisation : disable all button for the moment
     $( "#previous" ).button( "disable" );
     $( "#next" ).button( "disable" );
     $( "#first" ).button( "disable" );
     $( "#last" ).button( "disable" );
     
         highlights = [];
         currHighlights = 0;
         count = 0;
        $("#hl-body > #doc-fields em").each(function(){
         count++;
         if(count == 1){
             $(this).addClass("selected");
         }
         else{
             $(this).css( "font-weight", "bold" );  
             $( "#next" ).button( "enable" );
             $( "#last" ).button( "enable" );
         }                  
         highlights.push(this);
     });
     $("#indexCurrWord").text("1"); 
     $("#countWords").text(count);
     if (highlights.length > 0) {
         $('#doc-fields').animate({
             scrollTop: ($(highlights[0]).offset().top - $("#win-hl").offset().top ) + $("#doc-fields").scrollTop() - 60
         }, 1000);

     }

}
