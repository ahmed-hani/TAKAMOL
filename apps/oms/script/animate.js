      function mAnimate(div){
        $( "#iconDiv" ).fadeOut( "fast", function() {
            $( "#mappingDiv" ).fadeOut( "fast", function() {
                $( "#template_browse" ).fadeOut( "fast", function() {
                    $( "#template_empty" ).fadeOut( "fast", function() {
                        if(div){
                            openDiv(div);
                        }
                    });
                });
            });
        });
      }
      
      function openDiv(obj){
         $("#"+obj).fadeIn();
      }
      
      function setText(section, text){
         iconLabel = document.getElementById('icon_Label');
         mappingLabel = document.getElementById('mapping_Label');
         
         if(section == "icon"){
           iconLabel.innerHTML = text;
         } 
         if(section == "mapping"){
           mappingLabel.innerHTML = text;
         } 
      }
