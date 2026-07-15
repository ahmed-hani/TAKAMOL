function chat(id,panelId){  
  this.Id = id;
  this.panelId = panelId;
  } 
  
  function chat(){  
  } 
  
chat.prototype.setId = function(id)
 {    
 	this.Id= id;
 } 
 
 chat.prototype.getId = function()
 {    
 	return this.Id;
 }
 
 chat.prototype.setPanelId = function(name)
 {    
 	this.panelId= name;
 } 
 
 chat.prototype.getPanelId = function()
 {    
 	return this.panelId;
 }