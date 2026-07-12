var win;
function openNewTab(name,url){
	parent.openNewTab(name,url);
}

function deleteSpace(spaceID){
   if(confirm("${tr.AreYouSureYouWantToDeleteThisSpace?}")){
   		 var workform=document.forms.work;
	 	workform.SpaceId.value=spaceID;
	 	workform.submit();
   }
  }
	function reload(){

	document.location.href="ELUtilities?Service=Space&action=listuserSpaces&Template=apps/everlinked/templates/spaces/listSpace.htm"
	}

function openImport(){
if(parent.openNewTab){
	parent.openNewTab("${tr.ImportSpace}","ShowPage?Template=apps/everlinked/templates/spaces/import.htm");
}

}