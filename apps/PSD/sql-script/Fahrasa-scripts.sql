CREATE TABLE "CTS_ATTACHMENT_PAGES_DETAIL" 
(	
  "DKEY" NUMBER NOT NULL ENABLE, 
	"ATTACHMENT_ID" NUMBER, 
	"PAGES" VARCHAR2(20 BYTE), 
	"SUBJECT" VARCHAR2(500 BYTE)
);

---- Also Add this table in Core and check everteam Counter.
    
ALTER TABLE CTS_ATTACHMENT ADD A_NAME varchar(200);
ALTER TABLE CTS_ATTACHMENT ADD A_REFERENCE_NUMBER varchar(50);
ALTER TABLE CTS_ATTACHMENT ADD A_DATE varchar(20);
ALTER TABLE CTS_ATTACHMENT ADD A_PAGES_COUNT varchar(20);

Insert into CSNEWDICO (DKEY,APPLIC,KEYWORD,EN,FR,ES,DE,IT,SV,NO,NL,AR,HE,JA,FI,DA,PT,EL,EU,CA) 
values ((select max(dkey)+1 from csnewdico),'es','ManageAttachmentDetails','Attachment Details',null,null,null,null,null,null,null,'تفاصيل المرفق',
null,null,null,null,null,null,null,null);

Insert into CSNEWDICO (DKEY,APPLIC,KEYWORD,EN,FR,ES,DE,IT,SV,NO,NL,AR,HE,JA,FI,DA,PT,EL,EU,CA) 
values ((select max(dkey)+1 from csnewdico),'es','NoOfPages','No of Pages',null,null,null,null,null,null,null,'عدد الصفحات',
null,null,null,null,null,null,null,null);

Insert into CSNEWDICO (DKEY,APPLIC,KEYWORD,EN,FR,ES,DE,IT,SV,NO,NL,AR,HE,JA,FI,DA,PT,EL,EU,CA) 
values ((select max(dkey)+1 from csnewdico),'es','PagesDetail','Pages Detail',null,null,null,null,null,null,null,'تفاصيل الصفحات',
null,null,null,null,null,null,null,null);

