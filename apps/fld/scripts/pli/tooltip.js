var posx = 0;
var posy = 0;

      // Gestion du cadre tips par roll over
      function move(e) {
        /* ----- Detecter la position de la souris ----- */
        if (!e) var e = window.event;
        if (e.pageX || e.pageY){
         posx = e.pageX;
         posy = e.pageY;
        }
        else if (e.clientX || e.clientY){
         posx = e.clientX + document.body.scrollLeft + document.documentElement.scrollLeft;
         posy = e.clientY + document.body.scrollTop + document.documentElement.scrollTop;
        }		
        /* ------------------ Fin -------------------- */
				
        /* ----- Detecter la taille de la fenetre ----- */
        if (document.body){
          var larg = (document.body.clientWidth);
        }else{
          var larg = (window.innerWidth);
        }
        /* ------------------ Fin -------------------- */				
				
        /* ------ Gestion de la position du div ------ */
              var curseur = document.getElementById("curseur");
              if (curseur) {
			     var divClass = curseur.className;
              
    			  var remSpace = larg - posx;
    			  var zCoord;
    				if(divClass.indexOf("_big") != -1){
    				  if(remSpace < 430){
    					  zCoord = posx-430;
    					}else{
    					  zCoord = posx+5;
    					}
    				}else{
    				  if(remSpace < 150){
    					  zCoord = posx-150;
    					}else{
    					  zCoord = posx+5;
    					}
    				}				
    				curseur.style.left = zCoord;
    				curseur.style.top = posy-5;
              }
        /* ------------------ Fin -------------------- */				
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
				document.getElementById("curseur").innerHTML = label;				
        document.getElementById("curseur").style.display ="table";
      }
      
      function tooltipHide() {
          document.getElementById("curseur").style.display ="none";
      }
      
      var activeImage = "";
      
      function setActiveImage(vItem){
        activeImage = vItem;
        return activeImage;
      }
       
			//Animation des boutons     
      function buttonAction(cursorState, imgObj){
    
          var iconSrc = imgObj.getAttribute("csIcon");
          var iconPath = "images/toolbar/"+iconSrc;          
          var iconId = imgObj.id;
         
            if (cursorState == "over" && iconId != activeImage){
              iconPath = iconPath+"_over.gif";
              imgObj.setAttribute("src", iconPath);
            }else if (cursorState == "out" && iconId != activeImage){
              iconPath = iconPath+"_off.gif";
              imgObj.setAttribute("src", iconPath);
            }else if (cursorState == "click" && iconId != activeImage){
              iconPath = iconPath+"_on.gif";
              imgObj.setAttribute("src", iconPath);
                if(activeImage != ""){
								  var actualIcon = document.getElementById(activeImage).getAttribute("csIcon");
                  document.getElementById(activeImage).src = "images/toolbar/"+actualIcon+"_off.gif";
                }								
              activeImage = iconId;                
            }         
      }
      