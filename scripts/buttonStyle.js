function changeStyle(vStyle,vLabel){
    var leftId = "leftCorner_"+vLabel;
    var rightId = "rightCorner_"+vLabel;
    var centerId = "centerBg_"+vLabel;
       
    var leftButton = document.getElementById(leftId);
    var rightButton = document.getElementById(rightId);
    var centerButton = document.getElementById(centerId);
    if ("${se.language}" == "AR") {
    leftButton = document.getElementById(rightId);
    rightButton = document.getElementById(leftId);
    }

  if(vStyle == 'over'){    
     leftButton.setAttribute("src","images/search/bt_left2_ON.gif");
     rightButton.setAttribute("src","images/search/bt_right2_ON.gif");
     centerButton.style.backgroundImage = "url('images/search/bt_center2_ON.gif')";
  } else if (vStyle == 'out'){
     leftButton.setAttribute("src","images/search/bt_left2.gif");
     rightButton.setAttribute("src","images/search/bt_right2.gif");
     centerButton.style.backgroundImage = "url('images/search/bt_center2.gif')";
  } 
}
