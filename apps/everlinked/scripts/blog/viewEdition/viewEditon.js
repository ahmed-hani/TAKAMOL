function loadDiv(sURL,callback,bAsync) 
	{
	
	
		var rtVal = "";
		if (bAsync == null) 
						bAsync = false;
		var xmlHttp = XmlHttp.create();
		xmlHttp.open("GET", sURL, bAsync);
		if(bAsync){
			xmlHttp.onreadystatechange = function () {
				if (xmlHttp.readyState == 4){
					if(callback){
						callback(xmlHttp.responseText)
					}				
				}					
			}
		}
		var LikeNetScape = /Netscape/i;
		if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1) 
		{
			xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
			xmlHttp.setRequestHeader('charset','UTF8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send(null);
		}  
		else
		{
			xmlHttp.setRequestHeader('charset', 'UTF-8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send();
		}                              
		if (!bAsync)
			rtVal = xmlHttp.responseText;
			
		return rtVal;
	}
function $(id){return document.getElementById(id);}
function search(event) {
  var ret = true;
  if (event == undefined) {
    event = window.event;
  }


  if (event.keyCode == 13) {
   searchKeys($("txt_search").value)
   ret=false;
  }
 return ret;
}

function clearSearchText(ele) {

			if (ele.value == defSearch) {
				ele.value="";
			}
		
	}

function resetSearchText(ele) {
	
		if (ele.value == "") {
			ele.value=defSearch;
		}
	
}
function openBlog(postID,target){
	document.forms.openPost.target=target;
	document.forms.openPost.PostID.value=postID;
	document.forms.openPost.submit();
	if(target=="_self"){
		showLoading('outer-wrapper')
	}
}
function newPost(url,title,width,height){
  
  
    var left =(screen.width - width)/2;
    var top  = (screen.height - height)/2; 
    var wd;
   
      var features = 'left=' +left+ ',top='+ top;
      features+= ',width=' + width + ',height=' + height;
      features+= ',toolbar=no,menubar=no,status=no,scrollbars=yes,resizable=yes';

      wd =  window.open(url, title, features);
   wd.focus();
    return wd;
  }
 function searchAuthors( author){
 	 document.forms.send.author.value=author;
	 fSend();	 
 }  
 function searchCat( catid){
	document.forms.send.category.value=catid;
	fSend();	 
 } 
  function searchArchive( archive){
	 document.forms.send.archiveDate.value = archive;
	 fSend();	 
 } 
  function changeRecPerPage( count){
	 document.forms.send.recordInPage.value = count;
	 fSend();	 
 } 
function changeCommentsRecPerPage( count){
	 document.forms.openPost.recordInPage.value = count;
	 fOpenPost()	 
 } 
   function searchKeys( keys){
   if(keys!=defSearch){
	 document.forms.send.search.value=escape(keys);
	 fSend();	 
	 }
 } 
 
 String.prototype.trim = function () {
    return this.replace(/^\s*/, "").replace(/\s*$/, "");
} 
  
 function clearSearch(){
  document.forms.send.author.value="";
  document.forms.send.category.value="-1";
  document.forms.send.archiveDate.value="";
  document.forms.send.search.value="";
  fSend();
 }
 function fSend(){  
	document.forms.send.submit();
  	showLoading('main');
 }
 
 function fOpenPost(){	
	document.forms.openPost.submit();
	showLoading('outer-wrapper');
 }
 function showLoading(divid){
  $(divid).innerHTML="<table width='100%' height='100%' ><tr><td align='center'><img src='apps/everlinked/css/images/default/shared/blue-loading.gif'></td></tr></table>";
  }
function checkImages(){
	var imgs=document.getElementsByTagName("img");
	for(i=0;i<imgs.length;i++){
		if(imgs[i].width>400){
			imgs[i].width=400;
		}
	}
}
function deleteBlog(id){
	if(!tr_confirmDelete){
		tr_confirmDelete="Confirm delete?";
	}
	if(confirm(tr_confirmDelete)){
		var ret=loadDiv("ELUtilities?Service=ViewBlog&action=deletePost&postID="+id);
		if(ret.indexOf("<script>")>=0){
			document.write(ret);
		}else{
			$("post_content_"+id).style.display="none";
			$("post_date_"+id).style.display="none";
		}
		
	}
}
function deleteComment(id){
	if(!tr_confirmDelete){
		tr_confirmDelete="Confirm delete?";
	}
	if(confirm(tr_confirmDelete)){
		var ret=loadDiv("ELUtilities?Service=ViewBlog&action=deleteComment&cmntID="+id);
		if(ret.indexOf("<script>")>=0){
			document.write(ret);
		}else{
			$("comment_content_"+id).style.display="none";
			$("comment_date_"+id).style.display="none";
		}
	}
                             
}
function verifyNumeric(event,doc) {
  var ret = false;
  if (event == undefined) {
    event = window.event;
  }
  if (event.keyCode == 13) {
	if(doc=='blog'){
		changeRecPerPage($('recInPage').value);
	} else if(doc=='comment'){
		changeCommentsRecPerPage($('recInPage').value);
	}	
  }
  else if (event.keyCode == 8) {
    ret = true;
  }
  else {
    var obj = document.getElementById('recInPage');
    var filter = '0123456789';
    if (obj.value == "")
      filter = '123456789';
    var charCode = -1;
    if (document.all) {
      charCode = event.keyCode;
    }
    else {
      charCode = event.charCode;
    }
    if (filter.indexOf(String.fromCharCode(charCode))>-1) {
        ret =true;
    }
  }
  return ret;
}
function showPage(pageNbr,doc){
	if(doc=="blog"){
		document.forms.send.CurrentPage.value = pageNbr;
		fSend();
	} else if(doc=="comment"){
		document.forms.openPost.CurrentPage.value = pageNbr;
		fOpenPost();
	}
}
function showPrevPage(currentPage,nbrOfPages,doc){
	currentPage--;
	if(currentPage > 0){
		showPage(currentPage,doc);
	}
}
function showNextPage(currentPage,nbrOfPages,doc){
	currentPage++;
	if(currentPage <= nbrOfPages){
		showPage(currentPage,doc);
	}
}
function highlight(searchTerm) 
{
	
	bodyText = document.getElementById('listArticles').innerHTML;
	
    highlightStartTag = "<span class='highlighted term'>";
    highlightEndTag = "</span>";
  
  // find all occurences of the search term in the given text,
  // and add some "highlight" tags to them (we're not using a
  // regular expression search, because we want to filter out
  // matches that occur within HTML tags and script blocks, so
  // we have to do a little extra validation)
  var newText = "";
  var i = -1;
  var lcSearchTerm = searchTerm.toLowerCase();
  var lcBodyText = bodyText.toLowerCase();
    
  while (bodyText.length > 0) {
    i = lcBodyText.indexOf(lcSearchTerm, i+1);
    if (i < 0) {
      newText += bodyText;
      bodyText = "";
    } else {
      // skip anything inside an HTML tag
      if (bodyText.lastIndexOf(">", i) >= bodyText.lastIndexOf("<", i)) {
        // skip anything inside a <script> block
        if (lcBodyText.lastIndexOf("/script>", i) >= lcBodyText.lastIndexOf("<script", i)) {
          newText += bodyText.substring(0, i) + highlightStartTag + bodyText.substr(i, searchTerm.length) + highlightEndTag;
          bodyText = bodyText.substr(i + searchTerm.length);
          lcBodyText = bodyText.toLowerCase();
          i = -1;
        }
      }
    }
  }
  document.getElementById('listArticles').innerHTML = newText;
}