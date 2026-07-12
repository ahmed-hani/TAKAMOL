var intCount = 0;
var position = "up";

//-Fonction de création de menu dynamique------------------------- 
function DynamicMenu() {
    var id = "Menu" + intCount++;
    
    var  strTemp = '<table id="TABLE' + id + '" width="100%" border="0" cellspacing="0" cellpadding="0">';
        strTemp += '          <tbody><tr height="22px" id="' + id + '">';    
        strTemp += '                  <td width="2px"><img src="apps/sae/images/frameset/tlbMain_div.gif"></td>';
        strTemp += '          </tr></tbody>';
        strTemp += '          </table>';
        strTemp += '<table width="100%" border="0" cellspacing="0" cellpadding="0">';
        strTemp += '          <tbody><tr height="22px" >';    
        strTemp += '                <td id="' + id + '_ZZ" class="ContextDefaultBg"></td>';    
        strTemp += '          </tr></tbody>';
        strTemp += '          </table>';
                

    document.write(strTemp);
    this.div = document.getElementById(id);
    this.bar = id+ '_ZZ';
    this.currentChild = null;
    this.currentGroup = null;

    this.addCell = DynamicMenu_TableAddCell;
    this.addResize = DynamicMenu_TableAddCellResize;
    this.addGroup = DynamicMenu_addGroup;
    this.addChild = DynamicMenu_addChild;

}



//-Fonction d'ajout de liens dans le menu-------------------------
function DynamicMenu_addChild(strLabel, strURL, targ) {
    var strTemp = '<A HREF="' + strURL + '"'
                + ' onClick="cancelBubble(arguments[0]);" target="'+targ+'">' 
                + strLabel + '</A>';

    if (this.currentGroup != null) {
       var currentgrpName = this.currentGroup.id;
       var itemgrp = document.getElementById(currentgrpName+"CONTENT");
        var strr = itemgrp.innerHTML;
        if (strr.length > 0) {
            itemgrp.innerHTML += ' | ' + strTemp;
            //DOMinnerHTML( itemgrp, 'add', ' | ' + strTemp);
        }
        else {
            itemgrp.innerHTML += strTemp;
            //DOMinnerHTML( itemgrp, 'add', strTemp);
        }
    }
    else {
        var strr = this.currentChild.innerText;
        if (strr.length > 0) {
            DOMinnerHTML( this.currentChild, 'add', ' | ' + strTemp);
        }
        else {
            DOMinnerHTML( this.currentChild, 'add', strTemp);
        }
    }
}

function DynamicMenu_addGroup( groupLabel, helptext) {

   var tdList = document.getElementsByTagName('TD');
   var currentgrpName = null;
   var groupCode = 'GRP' + intCount++;

   var strTemp  =  '<table width="100%" border="0" cellspacing="0" cellpadding="0" id="'+ groupCode +'" style="display:block" >';
       strTemp +=  '          <tbody><tr height="22px" >';    
       strTemp +=  '                <td class="ItemGroup" group="'+groupCode+'" id="'+ groupCode +'LABEL" >'+groupLabel+'</td>';    
       strTemp +=  '                <td group="'+groupCode+'" width="30px">    </td>';    
       strTemp +=  '                <td group="'+groupCode+'" id="'+ groupCode +'CONTENT"></td>';    

   if (this.currentGroup != null) {
       currentgrpName = this.currentGroup.id;
       var itemgrp = document.getElementById(currentgrpName+"LABEL");

        if (itemgrp != null) {
if (document.all) {
            DOMinnerHTML( itemgrp, 'add', '<A HREF="javascript:showGroup(\''+ groupCode + '\', \''+ currentgrpName +'\');"  ><img border="0" style="z-index:60;" src="apps/sae/images/icon/nav_next.gif" onClick="showGroup(\''+ groupCode + '\', \''+ currentgrpName + '\');" /></A>');
} else {            
            DOMinnerHTML( itemgrp, 'add', '    <img  style="z-index:60;" src="apps/sae/images/icon/nav_next.gif" onClick="showGroup(\''+ groupCode + '\', \''+ currentgrpName + '\');"  />');
}        
            strTemp  =  '<table width="100%" border="0" cellspacing="0" cellpadding="0" id="'+ groupCode +'" style="display:none" >';
            strTemp +=  '          <tbody><tr height="22px" >';    
            strTemp +=  '                <td class="ItemGroup" group="'+groupCode+'" id="'+ groupCode+'LABEL" >';
if (document.all) {
            strTemp +=  '                <A HREF="javascript:showGroup(\''+ currentgrpName + '\', \''+groupCode+'\');"  ><img border="0" style="z-index:60;" src="apps/sae/images/icon/nav_previous.gif" /></A>    ';
} else {            
            strTemp +=  '                <img style="z-index:60;" src="apps/sae/images/icon/nav_previous.gif" onclick="showGroup(\''+ currentgrpName + '\', \''+groupCode+'\');" />    ';
}
            strTemp +=  groupLabel;
            strTemp +=  '</td>';    
            strTemp +=  '                <td group="'+groupCode+'" width="30px">    </td>';    
            strTemp +=  '                <td group="'+groupCode+'" id="'+ groupCode +'CONTENT"></td>';    
        } 
    } 
    strTemp +=  '          </tr></tbody>';
    strTemp +=  '          </table>';
    
    try {
    
       DOMinnerHTML( this.currentChild, 'add', strTemp);
       this.currentGroup = document.getElementById(groupCode);
    }
    catch (e) {
    alert(e);
    }

    return;
}
 
function DynamicMenu_TableAddCell(cellName, cellLabel, helptext, strURL, target, key) {

    var strID = 'ID' + intCount++; 

    this.currentGroup = null;
    var strTemp  = '<td class="ongOff" id="' + cellName + '" onMouseOver="rollOverRub( this);" onMouseOut="rollOutRub( this );" onClick="openRub( \'' + this.bar + '\', ' + cellName + 'CONTENT , ' + cellName + 'HREF, this);" >';
        strTemp += ' '+ cellLabel + ' ';
        strTemp += '<div id="' + cellName + 'CONTENT" classtoset="Context'+cellName+'Bg" style="display:none;" ></div>';
        strTemp += '<div id="' + cellName + 'ACCESS"  style="display:none;" ><a href="javascript:openRub('+ cellName +');" accesskey="'+key+'" >' +helptext +'</a></div>';
        strTemp += '<div id="' + cellName + 'HREF"  style="display:none;" >window.open( \'' + escape(strURL) + '\', \'' +target+'\' )</div>';
        strTemp += '</td>';
        strTemp += '<td width="2px"><img src="apps/sae/images/frameset/tlbMain_div.gif"/></td>';

        try {
    DOMinnerHTML( this.div, 'add', strTemp)
    this.currentChild = document.getElementById(cellName+'CONTENT');

    }
    catch (e) {
    alert(e);
    }
    return cellName;
}
 
function DynamicMenu_TableAddCellResize() {

    var strTemp =  '  <td id="tlbResize" onMouseOver="rollOverResizer(\'over\',\'up\');" onMouseOut="rollOverResizer(\'out\',\'up\');" onClick="resizeTlb();" width="22px" >';
        strTemp += '  <img src="apps/sae/images/frameset/tlbResize_up_off.gif" id="resizePic" style="cursor:pointer;" /></td>';
        strTemp += '  <td width="2px" ><img src="apps/sae/images/frameset/tlbMain_div.gif" /></td>';
        

    DOMinnerHTML( this.div, 'add', strTemp)
    this.currentChild = null;

    return "";
}
 
function cancelBubble(netEvent) {
    if (document.all) {
        window.event.cancelBubble = true;
    } else {
        netEvent.cancelBubble = true;
    }
}
 

  function rollOverRub( objss){
      if(objss.className == 'ongOff' ){
      objss.className = 'ongOver';
      }
  }
  
  function rollOutRub(objss){
   
      if(objss.className == 'ongOver' ){
          objss.className = 'ongOff';
      }
  }

  function rollOverResizer( state,position) {
      if (position == 'up'){
          if (state == 'over'){
             document.getElementById('resizePic').src = 'apps/sae/images/frameset/tlbResize_up_over.gif';
          }
          if (state == 'out'){
             document.getElementById('resizePic').src = 'apps/sae/images/frameset/tlbResize_up_off.gif';           
          }
      }
      if (position == 'down'){
          if (state == 'over'){
             document.getElementById('resizePic').src = 'apps/sae/images/frameset/tlbResize_down_over.gif';
          }
          if (state == 'out'){
             document.getElementById('resizePic').src = 'apps/sae/images/frameset/tlbResize_down_off.gif';           
          }          
      } 
  }
  
    function cleanTabs(){
    var tdList = document.getElementsByTagName('TD');
       for( i = 0 ; i < tdList.length ; i++ ){
           if(tdList[i].className.indexOf('ong') == 0){
               tdList[i].className = "ongOff";
           }
       }
  }
  
  
  function openRub( dest, objss, hreff, elt){
  cleanTabs();
    if (hreff) {
	      eval(unescape(hreff.innerHTML))
    }
    var des = document.getElementById(dest);
    des.className = objss.getAttribute("classtoset");
    des.innerHTML = objss.innerHTML;
    elt.className = "ong" + elt.id + "On";
  }


  
  function showGroup( grpName, grpNameHide ){
    var tdList = document.getElementsByTagName('TABLE');
       for( i = 0 ; i < tdList.length ; i++ ){
           if(tdList[i].id == grpName){
               tdList[i].style.display = "block";	
           }
           if(tdList[i].id == grpNameHide){
               tdList[i].style.display = "none";	
           }
       }
  }


function resizeTlb(){
    if (position == 'up'){
        window.parent.document.getElementById('GENFRM').rows = "0,44,0,*";
				document.getElementById('headerUpperTop').style.display = "none";
				position = 'down';
//        window.parent.document.getElementById('header').src = "ShowPage?Template=apps/sae/Templates/minHeader.htm&UseFM=yes";
    }else if (position == 'down'){
        window.parent.document.getElementById('GENFRM').rows = "0,87,0,*";
				document.getElementById('headerUpperTop').style.display = "block";
  			position = 'up';
//        window.parent.document.getElementById('header').src = "GetRecords?Template=apps/sae/Templates/header.htm&EditionProfile=mainEdition";          
    }
}


function trim(string) {
	return string.replace(/(^\s*)|(\s*$)/g,'');
}
function DOMinnerHTML(obj,method,data) {
	/*si vide, pas la peine de ocntinuer*/
	if (data.length==0) return '';
	/*detection du < de début de balise*/
	var pbalise=data.indexOf('<');
	if (pbalise>0) {
		var text=data.substring(0,pbalise);
		/*supprime ce qu'on va ajouter*/
		data=data.substring(pbalise,data.length);
		/*ajoute le node*/	
		text=document.createTextNode(text);
		if (method=="add")
			obj.appendChild(text);
		else
			obj.replaceChild(text, obj.firstChild);
		DOMinnerHTML(obj,'add',data);
	}
	else if (pbalise==0) {
		/*ici, on commence par une balise*/
		var posSelfClose=data.indexOf('/>');		
		var posClose=data.indexOf('>');
		
		/*detection des attributs*/
		var balise=trim(data.substring(1,((posSelfClose==posClose-1)?posSelfClose:posClose)));	
		
		var attr=Array();
		if (balise.indexOf('=')!=-1)
			attr=balise.split('=');
				
		if (balise.indexOf(' ')!=-1)
			balise=balise.substring(0,balise.indexOf(' '));
	
		if (posSelfClose==posClose-1) {
			/*cas d'une balise autofermé*/
			/*on crée la balise et on continu en mode normal*/
			var cible=document.createElement(balise);
			/*supprime la balise des data restante*/
			data=data.substring(posSelfClose+2,data.length);
		} else {
			/*creation de la blise puis recursivité pour le contenu*/
 
			var cible=document.createElement(balise);
			/*place a part la balise et son contenu*/
			var contenu=data.substring(posClose+1,data.length);
			contenu=contenu.substring(0,contenu.indexOf('</'+balise));
			/*supprime la balise et son contenu des data restante*/
			data=data.substring(data.indexOf('</'+balise)+3+balise.length,data.length);
			if (contenu!='')
				DOMinnerHTML(cible,'add',contenu);
				
		}
 
 
		
		for(var i = 0; i <= attr.length-1; i++) {	
			if (!attr[i]) continue;
			if (!attr[i+1]) continue;		
			if (trim(attr[i])=='') continue;
			if (trim(attr[i+1])=='') continue;	
		
			/*recupere l'attribut*/
			var att=trim(attr[i].substring(attr[i].indexOf(' '),attr[i].length));
			/*pour la valeur, on vire le 1er "*/
			attr[i+1]=attr[i+1].substring(1,attr[i+1].length);			
			/*puis on chppe la parti avant le " restant*/
			var attVal=trim(attr[i+1].substring(0,attr[i+1].indexOf('"')));
 
			var tmp=attr[i+1].substring(attVal.length+2,attr[i+1].length);
			
			if (document.all) {
				var tmp2=att.toLowerCase();
				if (tmp2=="class")
					cible.setAttribute("className", attVal);
				else if (tmp2.substring(0,2)=="on") { /*evenement onclick, onmouseover, etc...*/
					eval('cible.'+tmp2+' = new Function( "'+attVal+'");');}
				else if (tmp2=="checked")
					cible.setAttribute("defaultChecked", attVal);
				else if (tmp2=="style") {
					/*on doit décomposé et appliquez les attribut 1 à 1*/
					var sty=attVal.split(';');
					for(var j = 0; j <= sty.length-1; j++) {	
						var style=sty[j].split(':');
						if (trim(style[0])=='') continue;
						/*traduction des mot composé en camelCase*/
						var pt=style[0].indexOf('-');
						if (pt!=-1) {
							var tmp3=style[0].substring(pt+1,pt+2);
							tmp3=style[0].substring(0,pt)+tmp3.toUpperCase()+style[0].substring(pt+2,style[0].length);
							style[0]=tmp3;
						}
						cible.style.setAttribute(style[0], style[1]);	
					}
				} else
					cible.setAttribute(att, attVal );				
			}  else
				cible.setAttribute(att, attVal );
				
			if (tmp!='')
				attr[i+1]="_ "+tmp;
		}
 
		if (method=="add")
			obj.appendChild(cible);
		else
			obj.replaceChild(cible, obj.firstChild);
			
		DOMinnerHTML(obj,'add',data);
	}
	else if (pbalise=-1) {
		/*ajoute le texte trouvé*/	
		var text=document.createTextNode(data);
		if (method=="add")
			obj.appendChild(text);
		else
			obj.replaceChild(text, obj.firstChild);
	}
}