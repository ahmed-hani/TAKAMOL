
var attachments = new Array();

function contains(array, value) {
	for (var i=0; i < array.length; i++)
	{
		if (array[i] == value)
			return true
	}
	return false
}
	
function deleteAttach(event)
	{
	var objId;
	
	if (event == undefined) {
	event = window.event;
	}
	
	if(event.srcElement) {
		objId = event.srcElement.id;
	} else {
		objId = event.target.id;
	}
	objId = objId.substring(objId.indexOf('_')+1);
	var obj = document.getElementById("td_"+objId);
	if(obj){
		var listTableFile = document.getElementById("attachmentList");
		listTableFile.getElementsByTagName('tr')[0].removeChild(obj)
		for(var i=0;i<attachments.length && attachments[i] != objId;i++);
		attachments.splice(i, 1)
	}
	
}

function showImage(event)
	{
		var imgId;
		
		if (event == undefined) {
			event = window.event;
		  }
		if(event.target){
			imgId = event.target.id;
		} else {
			imgId = event.srcElement.id;
		}
		
		imgId = imgId.substring(imgId.indexOf('_')+1);
		var image = document.getElementById("imgdelete_"+imgId)
		if(image){
			image.style.display="";
	}
}

	function hideImage(event)
	{
		if (event == undefined) {
			event = window.event;
		  }
		if(event.target){
			imgId = event.target.id;
		} else {
			imgId = event.srcElement.id;
		}
		imgId = imgId.substring(imgId.indexOf('_')+1);
		var image = document.getElementById("imgdelete_"+imgId)
		if(image){
			image.style.display="none";
		}
	}

function addEvent(obj, evType, fn)
{
  if (obj.addEventListener)
  {
    obj.addEventListener(evType, fn, false);
	
    return true;
  }
  else if (obj.attachEvent)
  {
  var r = obj.attachEvent("on"+evType, fn);
    return r;
  }
  else
  {
    return false;
  }
}

	  
	  function AddFile(paths) {
		var listTableFile = document.getElementById("attachmentList");
		
		paths = paths.split(';')
		for(var i=0; i<paths.length; i++){
			var filePath = paths[i];
			if (filePath != ""){
				if (!contains(attachments, filePath))
					attachments.push(filePath)
				else {
					alert("${tr.YouHaveAlreadyChosenThisFilePleaseChooseAnotherOne}")
					return;
				}	
				
				var cell = document.createElement("TD")
				cell.id = "td_"+filePath;
				cell.style.cursor="pointer";
				var imgcontent = document.createElement("IMG");
				
				imgcontent.src="icons/icon16/DocumentDelete__on.gif";
				imgcontent.style.display="none";
				imgcontent.id="imgdelete_"+filePath;
				addEvent(imgcontent,"click",deleteAttach);
				
				addEvent(cell,"mouseover",showImage);
				addEvent(cell,"mouseout",hideImage);
				
				cell.index = cell.cellIndex 
				cell.appendChild(document.createTextNode(filePath.split("/").pop()+';'));
				cell.appendChild(imgcontent)
				listTableFile.getElementsByTagName('tr')[0].appendChild(cell)
			
			}
			else {
				alert("${tr.CannotAttachFile}");
			}
		}
	}