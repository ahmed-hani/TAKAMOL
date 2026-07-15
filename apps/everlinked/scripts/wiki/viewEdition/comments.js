	function onBlurCmnt(obj){
		if(obj.value==""){
			obj.value="${tr.WriteAComment}...";
		}
	}
	function onFocusCmnt(obj){
		if(obj.value=="${tr.WriteAComment}..."){
			obj.value="";
		}
	}
	function doAddcomment(event,obj){
		var ret = true;
		if (event == undefined) {
			event = window.event;
		}
		
		if (event.keyCode == 13) {
			addComment(obj)
			ret=false;
		}
		
		return ret;
	}
	 function getcmntId(){
		var newDate = new Date;
		return newDate.getTime();
	}


	function addComment(cmnt){
		
		if(cmnt.value==""){
			
			return;
		}
		
		var id=getcmntId();
		var htmlCmnt='<div class="comment" id="div_'+id+'">';
		htmlCmnt+='<div class="comment-header">';									
		htmlCmnt+='<b>${se.firstname} ${se.lastname} </b> <span class="comment-date"  id="span_'+id+'"><img src="apps/hds/images/cleaner/loading-balls.gif"/></span>';
		htmlCmnt+='</div>';			
		htmlCmnt+='<div class="comment-content">';
		htmlCmnt+=cmnt.value;
		htmlCmnt+='</div>'
		htmlCmnt+='</div>'
		$("new-comments-div").innerHTML+=htmlCmnt;						
		sendCommentToServer(id,cmnt.value);
		cmnt.value="";
		if($("msg_div_befirst")){
			$("msg_div_befirst").style.display="none";
		}
	}
	function sendCommentToServer(id,val){
		val=val.replace(/<script/g,"script");
		val=val.replace(/<\/script/g,"script");
		val=val.replace(/<input/g,"input");
		var sURL="ELUtilities?Service=Wiki&action=addBlogComment&POST_ID="+_POSTID;
		var strxml='';
			strxml+='<methodCall>';
			strxml+='<methodName>addComment</methodName>';
				strxml+='<param>';
				  strxml+='<value>';
				  strxml+='<struct>';
					strxml+='<member>';
					 strxml+= '<name>CONTENT</name>';
					  strxml+='<value><string><![CDATA[';
				strxml+=val;
					  strxml+=']]></string></value>';
				   strxml+= '</member>  ';
				   strxml+='<member>';
					 strxml+= '<name>TITLE</name>';
					  strxml+='<value><string><![CDATA[';
				strxml+=_TITLE;
					  strxml+=']]></string></value>';
				   strxml+= '</member>  ' ;    
				 strxml+= '</struct>';
				   strxml+= '</value>';
				strxml+='</param>';						
			strxml+='</methodCall>';
		var xmlHttp = XmlHttp.create();
		xmlHttp.open('POST', sURL, true);
		xmlHttp.setRequestHeader('charset', 'UTF-8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		xmlHttp.send(strxml);
		xmlHttp.onreadystatechange = function () {
			if (xmlHttp.readyState == 4){
				addCommentDone(id,xmlHttp.responseText);	
			}					
		}

	}
	function addCommentDone(id,strxml){
		var xmlDoc = XmlDocument.create();
		xmlDoc.loadXML(strxml);
		var hasError=xmlDoc.getElementsByTagName('Result')[0].getAttribute("error");
		var content=xmlDoc.getElementsByTagName('Result')[0].firstChild.nodeValue;
		if(hasError=="true"){
			
			$('span_'+id).innerHTML="<img src='apps/everlinked/images/i_warn.gif' title='${tr.Error}'/> ${tr.ThisCommentWasNotAdded}.${tr.Reason}:"+content;
		}else{
			$('div_'+id).id=content;
			$('span_'+id).innerHTML="${tr.AMomentAgo} - <a href='javascript:deleteComment("+content+")' title='${tr.Remove}' class='more-link'/><b>X</b></a>";
		}
		
	}
function deleteComment(cmntid){
	var sURL="ELUtilities?Service=Wiki&action=deleteBlogComment&CMNTID="+cmntid;				
	rtVal =loadDiv(sURL)
	var xmlDoc = XmlDocument.create();
	xmlDoc.loadXML(rtVal);
	var ret=xmlDoc.getElementsByTagName('Result')[0].firstChild.nodeValue;
	if(ret=="true"){
		document.getElementById(cmntid).style.display="none";
	}else{
		alert(ret);
	}
}