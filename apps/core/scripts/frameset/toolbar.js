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
                  /* Compatilibité IE7 sur l'attribut min-width, on force la taille de l'infobulle */
                  if(document.body.currentStyle){
                      curseur.style.width = "150px";
                  }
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
                  curseur.style.left = zCoord + "px";
                  curseur.style.top = posy+5 + "px";
              }
        /* ------------------ Fin -------------------- */				
      }
      document.onmousemove = move; 
      
      function tooltipShow(obj) {
        if(obj){
        var label;
          if(obj.getAttribute && obj.getAttribute("csTitle")){
            label = "&nbsp;&nbsp;"+obj.getAttribute("csTitle")+"&nbsp;&nbsp;";
          }else{
            label = "&nbsp;&nbsp;"+obj+"&nbsp;&nbsp;";
          }
          document.getElementById("curseur").innerHTML = label;
        }
        document.getElementById("curseur").style.display ="block";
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
          var iconId = imgObj.id;
             if (cursorState == "out" && iconId != activeImage){
                 imgObj.parentNode.className = "menu-image-container";
             }else if (cursorState == "click" && iconId != activeImage){
                 imgObj.parentNode.className = "menu_selected";
                 if(activeImage != ""){
                     var actualIcon = document.getElementById(activeImage);
                     if(actualIcon && actualIcon.getAttribute("csIcon")){
                         var css = "default.css";
                         document.getElementById(activeImage).parentNode.className = "menu-image-container";
                     }
                 }
               activeImage = iconId;
             } 
      }
      function menuSelected(obj){
      if(buttonActive != ""){
        buttonActive.className = "menu_unselected";
      }
      if(actualTDSel != ""){
        actualTDSel.className = "menuAdd";
      }
        obj.className = "menuActive";
        actualTDSel = obj;
      }
			
/* Animation et affichage de la toolbar */
	function hideShowToolbar() {
        if (bShow == false) {
              $("#IHMToolbar").animate({ height:'70px' }, 300);
              $("#tlbMnu_background_table").animate({ height:'60px' }, 300);
              $("#tlbMnu_background").animate({ height:'60px' }, 300);
              $("#content").animate({ top:'70px' }, 300);
              $("#content").css('top','70px');
              $("#icon_hide_menu").attr("src","images/toolbar/tlb_menuHide.png");
              $("#IHMToolbar").css('backgroundColor','#ffffff');
              $("#menuTable" ).fadeIn();
              bShow = true;
        }else{
              $( "#menuTable" ).fadeOut();
              $("#tlbMnu_background_table").animate({ height:'26px' }, 300);
              $("#tlbMnu_background").animate({ height:'26px' }, 300);
              $("#IHMToolbar").animate({ height:'26px' }, 300);
              doHideMenu();
              $("#content").animate({ top:'30px' }, 300);
              $("#icon_hide_menu").attr("src","images/toolbar/tlb_menuShow.png");
              $("#IHMToolbar").css('backgroundColor','#00ae8d');
              bShow = false;
        }
	}	
	function resizeIframeOnHide(){
		var contentFrame = window.parent.frames['content'].document.getElementById("targetSubMenu");
		var winW;
		var subSize = window.parent.frames['content'].document.getElementById('td_menuList').width;
		subSize = subSize + 15;
		if (parseInt(navigator.appVersion)>3) {
			if (navigator.appName=="Netscape") {
				winW = window.innerWidth;
			}
			if (navigator.appName.indexOf("Microsoft")!=-1) {
				winW = document.body.offsetWidth;
			}
		}
		contentFrame.width = (winW)*1 - (subSize)*1;
	}
