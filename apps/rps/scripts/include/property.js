Record.prototype.getModifiedFields = function() {
    return this.getAllFields();
};

Record.prototype.sendModify = function(doAfterOK, doAfterKO) {
    var self = this;

    var bret = false;
    var rule={};
    var firstlsas = $(".levelsAuthorities:first");

    var fields = this.getAllFields();
    for (var i=0; i<fields.length; i++) {
        fields[i].checkMandatory();
    }

    rule.id = firstlsas.attr("ruleId");
    rule.referentialId = firstlsas.attr("referentialId");
    var field = this.getField("RP_DKEY_STATUS");
    if (field) {
        rule.status =  field.getRealValue();
    }
    rule.properties=[];
    $(".property").each(function(){
        var property = {};
        if ($(this).attr("ruleId") == rule.id) {

            var requirements = $(this).attr("requirements");
            var propertyAuthorities = [];
            if (requirements == "true") {
                property.requirements=propertyAuthorities;
            }
            else {
                property.values=propertyAuthorities;
            }
            property.alias = $(this).parents(".levelsAuthorities").attr("alias");

            $(this).find(".authority").each(function(){
                if (!$(this).hasClass("authorityDeleted")  && !$(this).hasClass("skelet")) {
                    var authority = {};
                    var authorityId = $(this).attr("authorityId");
                    if (authorityId) {
                        authority.id = authorityId;
                    }
                    authority.reference = $(this).attr("authorityRef");
                    //11 property OR label update via synchro
                    if (!authority.id || $(this).attr("isLabelUpdated")) {
                        authority.value  = $(this).find(".authorityLabel").text();
                    }
                    propertyAuthorities.push(authority);
                }
            });
            rule.properties.push(property);
        }

    });

    //alert($.toJSON(rule))
    $.ajax({
      type : 'POST',
      url : 'RPSUtils',
      data : {
        "Action" : "saveRule",
        "Rule" : $.toJSON(rule)
      },
      dataType : "xml",
      contentType : "application/x-www-form-urlencoded;charset=UTF-8",
      success : function(data, textStatus, jqXHR) {
          var error = $( "error", data );
          if (error.length == 0) {
              var rule = $( "Rule", data );
              self.setKey(rule.attr("id"));
              bRet = true;
              doAfterOK(self);
              if (window.referentials) {
                  referentials.refresh();
              }
          }
          else {
              alert(error.find("message").text());
              bRet = false;
          }
      },
      error : function(jqXHR, textStatus, errorThrown) {
          doAfterKO(errorThrown);
      }
    });
    return bret;
};


ESField.prototype.checkMandatory = function() {
    var throwE = false;
    if (this.isMandatory()) {
      var obj = $(this.getObj());
      if (obj.find(".levelsAuthorities").length>0) {
          throwE = true;
          obj.find(".authority").each(function(){
              if (!$(this).hasClass("authorityDeleted")  && !$(this).hasClass("skelet")) {
                  var authority = {};
                  authority.id = $(this).attr("authorityId");
                  //11 property
                  if (!authority.id) {
                      authority.value  =  $.trim($(this).find(".authorityLabel").text());
                  }
                  if (authority.id || authority.value) {
                      throwE = false;
                  }

              }
          });
      }
      else if (this.getRealValue().length == 0){
          throwE = true;
      }
      if (throwE) {
          throw "${tr.FillOutAllMandatoryFieldsPlease}" + " (" + this.getDesc() + ")";
      }
    }
};

$(function() {
    initAllProperties();
});



function doAfterLoadRecordDetails() {
    initAllProperties(true);
}

var LOADED = false;
function initAllProperties(force) {
    if (force || !LOADED) {
        LOADED = true;
        
        $(".authorityLabel").focus(onFocusAuthorityLabel);
        $(".authorityLabelEdit")
        .each(function(index, value) {
            setAutoComplete(value);
        });
        $(".impacts").click(function () {
            var lsas = $(this).parents('.levelsAuthorities');
            var alias = lsas.attr("alias");
            var authority = $(this).parents('.authority');
            var id = authority.attr("authorityId");
            var url = "ShowPage?UseFM=yes&Template=apps/rps/templates/referentials.htm&Id=" + id + "&Alias=" + alias + "&Context=IMPACTS_TREE";
            if (window.__ESSecurity) {
                url = window.__ESSecurity.addSecurityToken( url )
            }
            
            var $m = $("#impacts-form");
            if ($m.length==0) {
                $m = $('<div id="impacts-form"></div>');
            }
            $m.html($("<iframe frameborder='0' border='0'>" )
                    .attr("src", url)
                    .attr("height",  $(window).height() -100)
                    .attr("width", $(window).width()-80 )
    
            )
            .dialog({
                width: $(window).width()-50,
                modal: true,
            });
        });
    
        $(".action1").click(removeAuthority);
    
        $(".edit").click(editAuthority);
    
        $(".add").click(onClickAdd);
        
        $(".compareAdd").click(function() {
            var levelsAuthorities =  $(this).parents(".levelsAuthorities");
            
            
            var levelauthorities = $(this).parents(".levelAuthorities");
            var property =  levelauthorities.find(".property");
            var firstAuthority = property.find(".authority:first");
            
            if (levelsAuthorities.attr("mode") == "UPDATE") {
                    var authority = $(this).parents(".compareAuthority");
                    var authorityLabel = authority.find(".authorityLabel").text();
                    var authorityRefId = authority.attr("authorityId");
                    
                    if (authority.find(".authorityParentRef").length==0) {
                        //add authority in compare
                        $(this).parent().next().append(
                            $("<div></div>")
                                .addClass("authorityParentRef")
                                
                                .text(authorityLabel)  
                        );
                        if (levelsAuthorities.attr("type") == "T_1N") {
                            $(this).parents(".compare").find(".compareRemoveAuthority").addClass("authorityDeleted");
                        }
                    
                    
                        //add authority in values
                       $('<tr  class="authority"></tr>')
                       .append( $('<td></td>')
                               .append( $('<img class="action1" title="" style="cursor:pointer;" src="icons/icon16/erase.gif">')
                                        .click(onRemoveAuthorityRef)
                                       )
                              )
                       .append($('<td/>'))
                       .append($('<td><div class="authorityId"></div></td>'))
                       .append($('<td/>'))
                       .append($('<td><div class="authorityLabel">'  + authorityLabel + '</div></td>'))
                       .attr("authorityRef", authorityRefId)
                       .addClass("authorityParentRef")
                       .insertBefore( firstAuthority );
                       
                       if (levelsAuthorities.attr("type") == "T_1N") {
                           firstAuthority.addClass("authorityDeleted");
                           firstAuthority.find(".authorityLabel").unbind( "focus" );
                       }
                    }
            }
        });
        
        $(".compareRemove").click(function() {
            var levelsAuthorities =  $(this).parents(".levelsAuthorities");
            if (levelsAuthorities.attr("mode") == "UPDATE") {
                var authorityToRemove = $(this).parents(".compareRemoveAuthority");
                authorityToRemove.toggleClass('authorityDeleted');
                var authorityId = authorityToRemove.attr("authorityId");
            
                var authority =  $(this).parents(".levelAuthorities").find(".authority[authorityId='" +  authorityId + "']");
                authority.toggleClass('authorityDeleted');
            }
        });
        
        
        $(".compareUpdate").click(function() {
            var levelsAuthorities =  $(this).parents(".levelsAuthorities");
            var levelauthorities = $(this).parents(".levelAuthorities");
            var property =  levelauthorities.find(".property");
            
            if (levelsAuthorities.attr("mode") == "UPDATE") {
                var updateAuthority = $(this).parents(".updateAuthority");
                var updateAuthorityLabel = updateAuthority.find(".authorityLabel").text();
                var updateAuthorityId = updateAuthority.attr("authorityId");
                updateAuthority.find(".compareLabel").text(updateAuthorityLabel).addClass("authorityParentRef");
                
                
                
                var authority = property.find(".authority[authorityId='" +  updateAuthorityId + "']");
                authority.find(".authorityLabel").text(updateAuthorityLabel).addClass("authorityParentRef");
                authority.attr("isLabelUpdated", true);
            }
            
        });
    }
}




function onRemoveAuthorityRef() {
    var levelsAuthorities =  $(this).parents(".levelsAuthorities");
    var levelauthorities = $(this).parents(".levelAuthorities");
    
    var authorityRef = $(this).parents(".authorityParentRef");
    var authorityRefId = authorityRef.attr("authorityRef");
    
    
    var authority =  $(this).parents(".levelAuthorities").find(".compareAuthority[authorityId='" +  authorityRefId + "']");
    
    authority.find(".authorityParentRef").remove();
    authorityRef.remove();
    
    if (levelsAuthorities.attr("type") == "T_1N") {
        var property =  levelauthorities.find(".property");
        var firstAuthority = property.find(".authority:first");
        firstAuthority.removeClass("authorityDeleted");
        firstAuthority.find(".authorityLabel").bind( "focus",  onFocusAuthorityLabel);
        
        
        $(levelauthorities).find(".compare").find(".compareRemoveAuthority").removeClass("authorityDeleted");
        
    }
    
    
    
    
    
    
}

function onClickAdd() {
    $(this).parent().parent().find(".authorityLabel").trigger("focus");
}

function onFocusAuthorityLabel() {
        $(this)
        .toggle()
        .parent().find(".authorityLabelEdit")
        .toggle()
        .focus();
}


function setAutoComplete(obj){
    var self = $(obj);
      var root = self.parents(".levelsAuthorities");
      var property = self.parents(".property");

      var levelAuthorities = self.parents(".levelAuthorities");
      var canCreate = levelAuthorities.attr("canCreate") == "true";
      var canChange = levelAuthorities.attr("canChange") == "true";



      if (canCreate || canChange) {
        self.autocomplete({
          minLength:0,

          source: function( request, response ) {
              $.ajax({
                type : 'POST',
                url: "RPSUtils",
                dataType: "xml",
                contentType : "application/x-www-form-urlencoded;charset=UTF-8",
                data: {
                    Action : "searchAuthorities",
                    ReferentialId: property.attr("referentialId"),
                    Alias: root.attr("alias"),
                    Requirements : property.attr("requirements"),
                    Query: request.term,
                    ParentId : getParentId(root)
                },
                success: function( xmlResponse ) {
                    var data = $( "Authority", xmlResponse ).map(function() {
                      return {
                        label: $(this).text(),
                        id:  $(this).attr("id")
                      };
                    }).get();


                    if (data.length == 0) {
                        var authorityId = self.parents(".authority").attr("authorityId");

                        if (canCreate)  {
                            data = [{ action: "CREATE",
                                value : request.term,
                                label : root.attr("TRCreate") + " '" + request.term + "'"
                            }];
                        }
                        if (canChange)  {
                            if (authorityId && authorityId.length >0) {
                                data.push({ action: "CHANGE",
                                    value : request.term,
                                    id : authorityId,
                                    label :  root.attr("TRChange") + " '" + request.term + "'"
                                });
                            }
                        }
                    }


                    response(data);



                }
              });
          },


            select: function( event, ui ) {
                if (ui.item.action) {
                    $.ajax({
                      type : 'POST',
                      url: "RPSUtils",
                      dataType: "xml",
                      contentType : "application/x-www-form-urlencoded;charset=UTF-8",
                      data: {
                          Action : "saveAuthority",
                          AuthorityId : ui.item.id,
                          ReferentialId: property.attr("referentialId"),
                          Alias: root.attr("alias"),
                          Requirements : property.attr("requirements"),
                          Label: ui.item.value,
                          ParentId : getParentId(root)
                      },
                      success: function( xmlResponse ) {
                          var data = $( "Authority", xmlResponse ).map(function() {
                              return {
                                label: $(this).text(),
                                id:  $(this).attr("id")
                              };
                          }).get();
                          selectAuthority(self, data[0]);
                      }
                    });
                }
                else {
                    selectAuthority(self, ui.item);
                }

           }
     });
     }
     self.focusout(function() {
         var labelObj = self.parent().find(".authorityLabel");
         if (root.attr("type") == "T_11") {
             self.hide();
             labelObj.html(self.val());
             labelObj.show();
         }

         else if (self.val() || self.parents(".authority").hasClass("skelet")) {
             self
             .hide()
             .parent().find(".authorityLabel").show();
         }
     });
}



function getParentId(root) {
    var parentId = "";
    var parentAlias = root.attr("parentAlias");

    if (parentAlias) {
        var parent = $(".levelsAuthorities[alias='" + parentAlias  + "']");
        parentId = parent.find('.values').find(".authority:first").attr("authorityId");

    }
    return parentId;


}


function selectAuthority(obj, authority) {
    var parent = obj.parents(".authority");
    //active skelet label in insertion mode
    parent.next(".skelet").find(".authorityLabel").attr("tabindex", "0");

    var clone = null;
    if (parent.hasClass("skelet")) {
        clone = parent.clone();
    }
    parent.attr("authorityId",  authority.id);
    parent.find(".authorityId").html("[" + authority.id + "]");
    parent.find(".authorityRef").html("");
    parent.find(".authorityLabel").html(authority.label);

    if (clone) {
        clone.find(".authorityLabel").focus(onFocusAuthorityLabel).show();
        clone.find(".authorityLabelEdit").hide();
        clone.find(".add").click(onClickAdd);

        //update last child
        parent.find(".add")
        .attr("src","icons/icon16/erase.gif")
        .unbind("click")
        .click(removeAuthority)
        .removeClass("add")
        .addClass("action1");


        obj.parents(".property").append(clone);
        var ale = clone.find(".authorityLabelEdit");

        setAutoComplete(ale);

        parent.removeClass("skelet");

    }
}

function removeAuthority() {
    var authority =  $(this).parent().parent();
    authority.toggleClass('authorityDeleted');
    
    var authorityId = authority.attr("authorityId");
    var levelsAuthorities =  $(this).parents(".levelsAuthorities");
    var authorityCompare =  levelsAuthorities.find(".compare").find(".compareRemoveAuthority[authorityId='" +  authorityId + "']");
    
    authorityCompare.toggleClass('authorityDeleted');
    
}


function editAuthority() {
    $(this).parent().parent().find(".authorityLabel").trigger("focus");
}


function toggleCompare(obj) {
    var lsas = $(obj).parents('.levelsAuthorities');
    var lastLevelAuthorities = lsas.find('.requirements').find('.levelAuthorities:last');
    lastLevelAuthorities.toggle();
        
    lsas.find('.values').find('.authorities').toggle();
    lsas.find('.values').find('.compare').toggle();
}


function toggleRequirements(obj) {
    var lsas = $(obj).parents('.levelsAuthorities');

    if (lsas.find('.levelLabel').is(":visible")){
        obj.src = "images/arrow_absright.png";
    }else{
    	obj.src = "images/arrow_botright.png";
    }

    if (lsas.find('.compare').is(":visible") ) {
        toggleCompare(obj);
    }
    lsas.find('.levelLabel').toggle();
    lsas.find('.requirements').toggle();
}

//only for the first loading in recordDetails
initAllProperties();