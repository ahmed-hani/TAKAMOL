
function onDocClick(node){

	label = node.text;
	ext = node.attributes.EXT;
	url = _getStandardURL(ext, node.attributes.DOCURI);
	var width = screen.width-10;
    var height = screen.height-35;
    window.open(url,'_blank','left=0,top=0,width='+width+',height='+height+',toolbar=no,menubar=yes,status=yes,resizable=yes');
}

function onCreateNode(node){
	attr=node.attributes;
	var childrens = attr.childrenSQL;
	if(childrens){
		for(var i=0; i<childrens.length; i++){
			var child = childrens[i];
			var sqlWhere = child.where;
			if(sqlWhere){
				
				try{
					while(sqlWhere.indexOf('$') !=-1){
						var iWhere = sqlWhere.indexOf('$');
						var iEndWhere = sqlWhere.indexOf("}");
						var vToReplace= sqlWhere.substring(iWhere+2, iEndWhere);
						var ToReplace = sqlWhere.substring(iWhere, iEndWhere+1);
						
						var parentNode = null;
						if(vToReplace.indexOf("parentNode.parentNode")!=-1){
							parentNode=node.parentNode;
							if(parentNode){
								vToReplace = vToReplace.replace("parentNode.parentNode","parentNode");
							}
						}else if(vToReplace.indexOf("parentNode.attributes")!=-1){
							parentNode = attr;
							vToReplace = vToReplace.replace("parentNode.attributes","parentNode");
						}else{
							alert("${tr.ErrorInSQLInstruction1}");
							break;
						}
						
						var newWhere = eval(vToReplace);
						if(newWhere.indexOf('\'') !=-1){
							newWhere = newWhere.replace(/'/g,"''");
						}
						sqlWhere = sqlWhere.replace(ToReplace, newWhere);
					}
					if(attr.WHERE){
						attr.WHERE = attr.WHERE + "|WHERE_"+child.recid+"#"+ sqlWhere;
					}else{
						attr.WHERE = "WHERE_"+child.recid+"#"+sqlWhere;
					}
				}catch(e){
					alert(e);
				}
			}
		}
	}
	var childrensldap = attr.childrenLDAP;
	if(childrensldap){
		for(var i=0; i<childrensldap.length; i++){
			var child = childrensldap[i];
			var ldapParams = child.params;
			
			if(ldapParams){
				while(ldapParams.indexOf('$') !=-1){
					var iParams = ldapParams.indexOf('$');
					var iEndParams = ldapParams.indexOf("}");
					var vToReplace= ldapParams.substring(iParams+2, iEndParams);
					var ToReplace = ldapParams.substring(iParams, iEndParams+1);
					
					var parentNode = null;
					if(vToReplace.indexOf("parentNode.parentNode")!=-1){
						parentNode=node.parentNode;
						if(parentNode){
							vToReplace = vToReplace.replace("parentNode.parentNode","parentNode");
						}
					}else if(vToReplace.indexOf("parentNode.attributes")!=-1){
						parentNode = attr;
						vToReplace = vToReplace.replace("parentNode.attributes","parentNode");
					}else{
						alert("${tr.ErrorInLDAPInstruction2}");
						break;
					}
					
					var newParams = eval(vToReplace);
					if(newParams.indexOf('\'') !=-1){
						newParams = newParams.replace(/'/g,"''");
					}
					ldapParams = ldapParams.replace(ToReplace, newParams);
				}
			
				if(attr.PARAMS){
					attr.PARAMS = attr.PARAMS + "|PARAMS_"+child.recid+"#"+ ldapParams;
				}else{
					attr.PARAMS = "PARAMS_"+child.recid+"#"+ldapParams;
				}
			}
		}
		attr.LABEL = "LABEL_"+ node.attributes.recid + "#"+ attr.LABEL;
		
		for(var i=0; i<childrensldap.length; i++){
			var child = childrensldap[i];
			var ldaplabel = child.label;

				if(ldaplabel){
				var llabel = ldaplabel;
				while(llabel.indexOf('$') !=-1){
				    var bRep = false;
					var ilabel = llabel.indexOf('$');
					var iEndlabel = llabel.indexOf("}");
					var vToReplace= llabel.substring(ilabel+2, iEndlabel);
					
					var ToReplace = llabel.substring(ilabel, iEndlabel+1);
					
					var parentNode = null;
					if(vToReplace.indexOf("parentNode.parentNode")!=-1){
						parentNode=node.parentNode;
						if(parentNode){
							vToReplace = vToReplace.replace("parentNode.parentNode","parentNode");
						}
						bRep = true;
					}else if(vToReplace.indexOf("parentNode.attributes")!=-1){
						parentNode = attr;
						vToReplace = vToReplace.replace("parentNode.attributes","parentNode");
						bRep = true;
					}
					if(bRep){						
						var newlabel = eval(vToReplace);
						if(newlabel.indexOf('\'') !=-1){
							newlabel = newlabel.replace(/'/g,"''");
						}
						ldaplabel = ldaplabel.replace(ToReplace, newlabel);
						llabel = ldaplabel;
					}else{
						llabel = llabel.substring(iEndlabel+1);
					}
				}
				attr.LABEL = attr.LABEL + "|LABEL_"+child.recid+"#"+ ldaplabel;
			}
		}
	}
}


function _getStandardURL(extension, getdocs) {
	extension = extension.toUpperCase();
    //defaultMode
    var url = 'ShowPage?UseFM=yes&Template=ais/frmAis.htm&Location=' + getdocs + '&Scale_=FULLWIDTH';
    var page = "1";
    switch (extension) {
	    case "SVG" :
	        url += '&Format=application/pdf';
	    case "PDF" :
	    case "TIF" :
	    case "TIFF" :
    }
    url += "&Page="+ page;



    switch (extension) {
    case "MOV" :
    case "AVI" :
    case "WMA" :
        url = "GetVideo?UniqueKeyValue="+ getdocs.substring(getdocs.lastIndexOf("/") +1, getdocs.length );
        break;

    }

        url += '&ContextParams=' + escape("R.ProfileURI=;R.ProfileContext=PRF");
    
    switch (extension) {
    case "ODS" :
    case "SXC" :
    case "ODT" :
    case "SXW" :
    case "ODP" :
    case "SXI" :
    case "ODG" :
    case "SXD" :
    case "DOC" :
    case "XLS" :
    case "PPT" :
    case "PPS" :
        url = "AisManager?Action=ViewDoc&Location="+ getdocs;
        break;
    case "DWG" :
        url = "Doc?UseFM=yes&Template=apps/ais/templates/autoVueApplet.htm&Action=OpenInAutoVue&DocURI="+ getdocs;
        break;
    }
    return url;

}