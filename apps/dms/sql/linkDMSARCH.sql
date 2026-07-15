-- link dms archive
========================
alter table HDSDATALST add RMS_DOCUMENT_ID	NUMBER;
add it in the core 

alter table ES52RIM.DOCUMENT add DMS_NODE_ID	NUMBER;
alter table ES52RIM.DOCUMENT add CTS_FOLDER_ID	NUMBER;
alter table ES52RIM.DOCUMENT add APPLICATION	VARCHAR2(200 BYTE);
alter table ES52RIM.DOCUMENT add DMS_HDS_ID	NUMBER;

alter table ES52RIM.PRET add PRE_DEPT	NUMBER;
alter table ES52RIM.PRET add PRE_MESSENGER	NUMBER;

insert into ES52RIM.CSMENU (NAME,CAPTION,TITLE,ICON,RANK,PARENTMENU,TARGET,APPLIC,INACTIVE,JSBLOC,EXMODE) 
values('ES-DMS-G-RMSAddDocumentRecord','add RM Document','add RM Document','nav-copy.png',27,'ES-DMS-G-RecordActions'
,'DMS_GRID','DMS','Single','addRMSDocumentRecord();','Grid');

insert into ES52RIM.CSMENU (NAME,CAPTION,TITLE,ICON,RANK,PARENTMENU,TARGET,APPLIC,INACTIVE,JSBLOC,EXMODE) 
values('ES-DMS-G-RMSLoanRequest','RMS Loan Request','RMS Loan Request','nav-copy.png',27,'ES-DMS-G-RecordActions'
,'DMS_GRID','DMS','Single','RMSLoanRequest();','Grid');

insert into ES52RIM.CSAPPMENUS (APPKEY, MENUKEY, PERM)
select (select dkey from ES52RIM.CSAPPS where appname = 'DMS') APPKEY,dkey MENUKEY, 'yes' PERM
from ES52RIM.CSMENU where name in ('ES-DMS-G-RMSAddDocumentRecord','ES-DMS-G-RMSLoanRequest');

insert into ES52RIM.CSROLEMENUS (ROLEKEY, MENUKEY, PERM)
select (select dkey from ES52RIM.CSROLE where name = 'DMS Admin') ROLEKEY,dkey MENUKEY, 'yes' PERM
from ES52RIM.CSMENU where name in ('ES-DMS-G-RMSAddDocumentRecord','ES-DMS-G-RMSLoanRequest');

insert into ES52RIM.CSROLEMENUS (ROLEKEY, MENUKEY, PERM)
select (select dkey from ES52RIM.CSROLE where name = 'DMS User') ROLEKEY,dkey MENUKEY, 'yes' PERM
from ES52RIM.CSMENU where name in ('ES-DMS-G-RMSAddDocumentRecord','ES-DMS-G-RMSLoanRequest');

create table archiveConfig as
select DBNAME,TABLENAME,TO_LOB(FIELDS) FIELDS from PORTAL_RIM.CSTABLES where TABLENAME in ('PRET','DOCUMENT');

update ES52rim.CSTABLES ct set fields = (select fields from archiveConfig t where t.DBNAME = ct.DBNAME and t.TABLENAME = ct.TABLENAME)
where ct.TABLENAME in ('PRET','DOCUMENT');



CTS_FOLDER_ID of document config:
link:DBName=CTS;TableName=CSFOLDER;PrfURI=;SrcFields=REFERENCE_NUMBER;DestFields=CTS_FOLDER_ID_lbl;ReturnField=DKEY;DefaultSearchMode=SQL;StyleKeys=hide;TemplateInclude=Records/Controles/link_combo.htm;TemplateType=combo;display:fieldName=APPLICATION;fieldOper=EQ;fieldValues=CTS;mandatory=yes;onHide=disabled;

