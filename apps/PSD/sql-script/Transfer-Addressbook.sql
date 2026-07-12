CREATE TABLE "PSD_CTS"."CTS_USER_FAVORITE" 
   (	"DKEY" NUMBER(*,0) NOT NULL ENABLE, 
	"USER_CODE" VARCHAR2(20 BYTE) NOT NULL ENABLE, 
	"FAVORITE_TYPE" VARCHAR2(20 BYTE) NOT NULL ENABLE, 
	"FAVORITE_NAME" VARCHAR2(50 BYTE) NOT NULL ENABLE
   );

Insert into CSNEWDICO (DKEY,APPLIC,KEYWORD,EN,FR,ES,DE,IT,SV,NO,NL,AR,HE,JA,FI,DA,PT,EL,EU,CA) 
values ((select max(dkey) +1 from csnewdico),'es','DeleteFromFavorites','Delete Favorite',null,null,null,null,null,null,null,'حذف من المفضلة',null,null,null,null,null,null,null,null);
