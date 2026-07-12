function doc(id,name){  
  this.docId = id;
  this.docName = name;
  } 
  
  function doc(id,name,getDocs){  
  this.docId = id;
  this.docName = name;
  this.getDocs = getDocs;
  } 
  
  function doc(){  
  } 
  
doc.prototype.setId = function(id)
 {    
 	this.docId= id;
 } 
 
 doc.prototype.getId = function()
 {    
 	return this.docId;
 }
 
 doc.prototype.setName = function(name)
 {    
 	this.docName= name;
 } 
 
 doc.prototype.getName = function()
 {    
 	return this.docName;
 }
 
 doc.prototype.setGetDocs = function(getDocs)
 {    
 	this.getDocs= getDocs;
 } 
 
 doc.prototype.getGetDocs = function()
 {    
 	return this.getDocs;
 }