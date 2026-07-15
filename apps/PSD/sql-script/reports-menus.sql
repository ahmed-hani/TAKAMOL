update csmenu set parentmenu = 'Reports_NEW' where parentmenu = 'Reports';
update csmenu set action = 'functionName=ShowPage?Template=apps/ects/templates/Reports/Reports.html&UseFM=yes;functionType=URL;' where name = 'Reports_NEW';
update csmenu set icon = 'fa fa-pie-chart' where parentmenu = 'Reports_NEW';