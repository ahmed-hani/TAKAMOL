
function SetLocalContext(strHtml){
    document.getElementById('context').innerHTML = strHtml;
      if(strHtml == ''){
          document.getElementById('context').innerHTML = '<i>pas de menu contextuel sur cette page</i>';
      }
}


function SetLocalWay(strWay){
    document.getElementById('chemin').innerHTML = strWay;
      if(strWay == ''){
          document.getElementById('chemin').innerHTML = '<i>pas de chemin sur cette page</i>';
      }	
}


function getFrame(strName){
    if (strName != undefined){
        var frames = window.frames;
        var RetMenu = window.frames['main'].frames[strName].GetLocalContext();				
        window.frames['context'].SetLocalContext(RetMenu);}
    else{
        var frames = window.frames;
	var RetMenu = window.frames['main'].GetLocalContext();
	window.frames['context'].SetLocalContext(RetMenu);
    }
}


function getWay(strWay){
    if (strWay != undefined){
        var frames = window.frames;
        var Way = window.frames['main'].frames[strWay].GetLocalWay();	
        window.frames['context'].SetLocalWay(Way);}
    else{
        var frames = window.frames;
	var Way = window.frames['main'].GetLocalWay();
	window.frames['context'].SetLocalWay(Way);
    }
}


function GetLocalWay(){
    var Way = document.getElementById('chemin').innerHTML;
    return Way;
}



function GetLocalContext(){
    var Menu = document.getElementById('context_list').innerHTML;
    return Menu;
}



function setupFrames(){
    if (parent.parent.document.location != parent.document.location){
        var frameset = 'yes';
        var frameName = frames.name;
        parent.parent.getFrame(frameName);
        parent.parent.getWay(frameName);}
    else{
        var frameset = 'no';
        parent.getFrame();
        parent.getWay();
    }
}