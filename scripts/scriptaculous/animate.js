    function animate(div){
      var iconState = document.getElementById("iconDiv").getAttribute("csStatus");

      if(div == "icon"){
         if(iconState == "close"){
           openDiv("iconDiv", "div.iconDiv");
         }else{
           closeDiv("iconDiv", "div.iconDiv");
         }
      }
    }
    
    function closeDiv(objState, obj){
       document.getElementById(objState).setAttribute("csStatus", "close"); 
       $$(obj).each( function(e) { e.visualEffect('blind_up','d1',{duration:1}) });             
    }
    function openDiv(objState, obj){
       document.getElementById(objState).setAttribute("csStatus", "open");
       $$(obj).each( function(e) { e.visualEffect('blind_down',{duration:1}) });                                           
    }   
