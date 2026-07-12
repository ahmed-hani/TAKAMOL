      var menuactivated = "";
      var subsactivated = "";
      
      function openMenu(obj){
        var vTarget = "configurationMainTarget";
        var vAction = obj.getAttribute("csURL");
        vAction = vAction.substring(4);
        
        window.open(vAction, vTarget);
      }
      
      function openSubs(obj){
      if ( subsactivated != "" ) {
        document.getElementById(subsactivated).style.display = "none";
      }
        activeMenu(obj);
        var subId = obj+"_subs"
        document.getElementById(subId).style.display = "block";
        subsactivated = subId;
      }
      
      function activeMenu(obj){
        if ( menuactivated != "" ) {
        document.getElementById(menuactivated+"Left").className = menuactivated+"_off";
        document.getElementById(menuactivated+"Center").className = "center";  
        document.getElementById(menuactivated+"Right").className = "right";
        }
      
        document.getElementById(obj+"Left").className = obj+"_on";
        document.getElementById(obj+"Center").className = "center_over";
        document.getElementById(obj+"Right").className = "right_over";  

        menuactivated = obj;               
      }

      function overMenu(obj){     
        document.getElementById(obj+"Left").className = obj+"_on";
        document.getElementById(obj+"Center").className = "center_over";
        document.getElementById(obj+"Right").className = "right_over";  
      }

      
      function outMenu(obj){
        if(obj != menuactivated){
          document.getElementById(obj+"Left").className = obj+"_off";
          document.getElementById(obj+"Center").className = "center";  
          document.getElementById(obj+"Right").className = "right";
        }
      }    