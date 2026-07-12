
Ext.BLANK_IMAGE_URL = 'apps/everlinked/css/images/default/s.gif';
var dashes= new Array();
var counter=0;
Ext.dashBoard = function(){
    var dash;

    function createBox(id,t, s,url){
        return ['<div id="',id,'" class="x-box-blue" onMouseOver="mousein(this.id)" onMouseOut="mouseout(this.id)">',
                '<div class="x-box-tl"><div class="x-box-tr"><div class="x-box-tc"></div></div></div>',
                '<div class="x-box-ml"><div class="x-box-mr"><div class="x-box-mc">',
                '<table border=0 width="220px">',
                		'<tr ><td><h3><u>',t,'</u></td><td align=right><img src="apps/everlinked/images/plus.gif" style="cursor:pointer" onClick="closeDash(',id,')"></td></tr>',
               		 	
                		'<tr><td onclick="'+url+';closeDash(',id,')" colspan=2 height=50px valign="top" style="cursor:pointer;font:normal 12px tahoma,arial,helvetica,sans-serif;">',s,'</td></tr>',
                		'<tr><td colspan=2 align="right" style="font:normal 11px tahoma,arial,helvetica,sans-serif;"><a href="javascript:showOption()">Options</a></td></tr>',
                '</table></div></div></div>',
                '<div class="x-box-bl"><div class="x-box-br"><div class="x-box-bc"></div></div></div>',
                '</div>'].join('');
    }
    return {
        show : function(title, format,duration,fct){
            if(!dash){
                dash = Ext.DomHelper.insertFirst(document.body, {id:'dash-div'}, true);
            }
            var s = String.format.apply(String, Array.prototype.slice.call(arguments, 1));
            dashes[counter] = Ext.DomHelper.insertFirst(dash, {html:createBox(counter,title, s,fct)}, true);
          
            dashes[counter].slideIn('t', { duration: .5 }).setOpacity(0.75,false).pause(duration).ghost("b", {duration: 1,remove:true});
            counter++;
        }
        
    };
}();

function mousein(id){
   dashes[id].setOpacity(1,false);
}
function mouseout(id){
   dashes[id].setOpacity(0.75,false);
}
function closeDash(id){
dashes[id].stopFx().hide(true);
}
function showOption(){
showOptions()
}

