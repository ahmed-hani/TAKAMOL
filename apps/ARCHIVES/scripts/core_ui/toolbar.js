
      var activeImage = "";
      
      function setActiveImage(vItem){
        activeImage = vItem;
        return activeImage;
      }
      
      function animate(state, btn){
        if(state == "over"){
          if(btn != activeImage){ 
            document.getElementById("tlbMnu_"+btn+"_left").className = "menu_over";
          }
        }else if (state == "out"){
          if(btn != activeImage){
            document.getElementById("tlbMnu_"+btn+"_left").className = "menu_unselected";
          }
        }else if (state == "click"){
          if(activeImage != btn){
            document.getElementById("tlbMnu_"+btn+"_left").className = "menu_selected";      
            if(activeImage != ""){    
              document.getElementById("tlbMnu_"+activeImage+"_left").className = "tlbMnu_"+activeImage+"_off";
            }    
              activeImage = btn;
          }
        }
      }     


      // Gestion du cadre tips par roll over
      function move(e) {
          
          if (navigator.appName!="Microsoft Internet Explorer") {
            if(document.getElementById("curseur") != null){
              document.getElementById("curseur").style.left=e.pageX + 5+"px";
              document.getElementById("curseur").style.top=e.pageY + 10+"px";
            }
          }else {
            if(document.getElementById("curseur") != null){
              document.getElementById("curseur").style.left=20+event.x+document.body.scrollLeft+"px";
              document.getElementById("curseur").style.top=10+event.y+document.body.scrollTop+"px";
            }
          }
      }
      document.onmousemove = move; 
      
      function tooltipShow(obj) {
        if(obj){
        var label;
          if(obj.getAttribute){
            label = "&nbsp;&nbsp;"+obj.getAttribute("csTitle")+"&nbsp;&nbsp;";
          }else{
            label = "&nbsp;&nbsp;"+obj+"&nbsp;&nbsp;";
          }
          document.getElementById("curseur").innerHTML = label;
        }
          document.getElementById("curseur").style.display ="table";
      }
      
      function tooltipHide() {
          document.getElementById("curseur").style.display ="none";
      }
            
      function buttonAction(cursorState, imgObj){    
          var iconSrc = imgObj.getAttribute("csIcon");
          var iconPath = "images/toolbar/"+iconSrc;          
          var iconId = imgObj.id;
         
            if (cursorState == "over" && iconId != activeImage){     
              iconPath = iconPath+"_on.gif";
              imgObj.setAttribute("src", iconPath);
            }else if (cursorState == "out" && iconId != activeImage){
              iconPath = iconPath+"_off.gif";
              imgObj.setAttribute("src", iconPath);
            }else if (cursorState == "click" && iconId != activeImage){
                if(activeImage != ""){
                  var actualIcon = document.getElementById(activeImage).getAttribute("csIcon");
                  document.getElementById(activeImage).src = "images/toolbar/"+actualIcon+"_off.gif";
                }
              activeImage = iconId;                
            }         
      }
      