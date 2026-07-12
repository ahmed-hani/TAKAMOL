 Ext.onReady(function(){
 if ("${hasRight(GLOBALRIGHT.CONFIG,everlinked,user,${se.usercode})}" == "yes"){
      var mailerPanel = new Ext.Panel({
            title: '${tr.EverLinkedMailReader}',
            collapsible:true,
            collapsed: true,
            titleCollapse:true,
            id:"mailerPane",
            height:100,
            html: "<iframe src='ELUtilities?action=showMailer&Service=gen&Template=apps/everlinked/templates/administration/mailer.htm' scrolling=auto  width='100%' height='100%' id='tree' frameborder=0 name='tree'/>"
        });
        var databasePanel = new Ext.Panel({
            title: '${tr.Database}',
            collapsible:true,
            collapsed: true,
            titleCollapse:true,
            id:"dbPane",
            height:320,
            html: "<iframe src='ShowPage?Template=apps/everlinked/templates/administration/frm_init.htm&EverLinkedDBName=${EverLinkedDBName}' scrolling=auto  width='100%' height='100%'  frameborder=0 />"
        });
         var trashPanel = new Ext.Panel({
            title: '${tr.TrashCollector}',
            collapsible:true,
            collapsed: true,
            titleCollapse:true,
            id:"trashPane",
            height:380,
            html: "<iframe src='ELUtilities?Template=apps/everlinked/templates/TrashCollector/TrashFramset.htm&Service=Trash&action=ShowTrash' scrolling=auto  width='100%' height='100%'  frameborder=0 />"
        });
        
    
     var mainPanel = new Ext.Panel({
        id:"mainPane",
        region:'center',
                 
        collapsible: true,
        margins:'0 0 0 2',   
        layout:'accordion',
        activeOnTop:true,   
        layoutConfig:{
            animate:true
        },
        items: [databasePanel,trashPanel,mailerPanel]
      });
         
      var viewport = new Ext.Viewport({ layout:'border', items:[mainPanel]}); 
  }else{
     document.getElementById("error_div").style.display="block";
  }
});

