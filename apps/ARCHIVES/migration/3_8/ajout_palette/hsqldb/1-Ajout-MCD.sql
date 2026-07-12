ALTER TABLE DOCUMENT add PA_KEY INTEGER              null;
ALTER TABLE DOCUMENT add DC_PA_ORDER_FLAG     VARCHAR(50) null;

ALTER TABLE DOCUMENT_ELIM add PA_KEY INTEGER              null;
ALTER TABLE DOCUMENT_ELIM add DC_PA_ORDER_FLAG     VARCHAR(50) null;


ALTER TABLE BOITE add  PA_KEY INTEGER              null;
ALTER TABLE BOITE add BT_PA_ORDER_FLAG     VARCHAR(50) null;

ALTER TABLE BOITE_ELIM add  PA_KEY INTEGER              null;
ALTER TABLE BOITE_ELIM add BT_PA_ORDER_FLAG     VARCHAR(50) null;


ALTER TABLE PRET_ELEM add PEL_ELEM_DB    VARCHAR(50) null;
ALTER TABLE PRET_ELEM add PEL_ELEM_TABLE VARCHAR(50) null;
ALTER TABLE PRET_ELEM add PEL_ELEM_KEY   INTEGER     null;
ALTER TABLE PRET_ELEM add PEL_FLAG       VARCHAR(50) null;


ALTER TABLE PRET_ELEM_LOG add PLOG_ELEM_DB VARCHAR(50) null;
ALTER TABLE PRET_ELEM_LOG add PLOG_ELEM_TABLE VARCHAR(50) null;
ALTER TABLE PRET_ELEM_LOG add PLOG_ELEM_KEY INTEGER  null;

ALTER TABLE PRT_ETAPE_TRANS       add  PTR_KEY INTEGER              null;
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents
-- A FAIRE : remplir les champ PTR_KEY avec des entiers tous différents



ALTER TABLE TYPOLOGIE      add  TY_ELIM_JOUR    INTEGER              null;
ALTER TABLE TYPOLOGIE      add  TY_EXTE_JOUR    INTEGER              null;
ALTER TABLE TYPOLOGIE      add  TY_COMMU_JOUR   INTEGER              null;







ALTER TABLE VERSEMENT      add  VE_NB_PALETTES INTEGER              null;
ALTER TABLE VERSEMENT_ELIM add  VE_NB_PALETTES INTEGER              null;




create table PALETTE (
PA_KEY               INTEGER              not null,
VE_KEY               INTEGER              null,
CE_KEY               INTEGER              null,
XT_KEY               INTEGER              null,
SER_KEY              INTEGER              null,
SER_SER_KEY          INTEGER              null,
PRE_KEY              INTEGER              null,
PA_CODE              VARCHAR(50)          null,
PA_LOCAT             VARCHAR(50)          null,
PA_SITE              INTEGER              null,
PA_SIZE              VARCHAR(50)          null,
PA_CONTTYPE          INTEGER              null,
PA_SECURITY          INTEGER              null,
PA_CREDATE           VARCHAR(14)          null,
PA_VALDATE           VARCHAR(14)          null,
PA_MODDATE           VARCHAR(14)          null,
PA_CREUSER           VARCHAR(50)          null,
PA_VALUSER           VARCHAR(50)          null,
PA_MODUSER           VARCHAR(50)          null,
PA_NATURE            VARCHAR(50)          null,
PA_STATUS            INTEGER              null,
PA_DATEDEBUT         VARCHAR(8)           null,
PA_DATEFIN           VARCHAR(8)           null,
PA_ELIM_ETAT         INTEGER              null,
PA_ELIM_DATE         VARCHAR(14)          null,
PA_PRET_ETAT         INTEGER              null,
PA_PRET_DATE         VARCHAR(14)          null,
PA_EXTERNE_CODE      VARCHAR(50)          null,
PA_EXTERNE_ETAT      INTEGER              null,
PA_EXTERNE_DATE      VARCHAR(8)           null,
PA_COMMU_DATE        VARCHAR(8)           null,
PA_NB_DOCS           INTEGER              null,
PA_NB_BOITES         INTEGER              null,
PA_LIBELLE           VARCHAR(500)         null,
PA_NOTE              VARCHAR(2000)        null,
PA_ELIM_DATE_DESI    VARCHAR(8)           null,
PA_SER_ORIG          INTEGER              null,
primary key  (PA_KEY)
);



create table PALETTE_ELIM (
PA_KEY               INTEGER              not null,
VE_KEY               INTEGER              null,
CE_KEY               INTEGER              null,
XT_KEY               INTEGER              null,
SER_KEY              INTEGER              null,
SER_SER_KEY          INTEGER              null,
PRE_KEY              INTEGER              null,
PA_CODE              VARCHAR(50)          null,
PA_LOCAT             VARCHAR(50)          null,
PA_SITE              INTEGER              null,
PA_SIZE              VARCHAR(50)          null,
PA_CONTTYPE          INTEGER              null,
PA_SECURITY          INTEGER              null,
PA_CREDATE           VARCHAR(14)          null,
PA_VALDATE           VARCHAR(14)          null,
PA_MODDATE           VARCHAR(14)          null,
PA_CREUSER           VARCHAR(50)          null,
PA_VALUSER           VARCHAR(50)          null,
PA_MODUSER           VARCHAR(50)          null,
PA_NATURE            VARCHAR(50)          null,
PA_STATUS            INTEGER              null,
PA_DATEDEBUT         VARCHAR(8)           null,
PA_DATEFIN           VARCHAR(8)           null,
PA_ELIM_ETAT         INTEGER              null,
PA_ELIM_DATE         VARCHAR(14)          null,
PA_PRET_ETAT         INTEGER              null,
PA_PRET_DATE         VARCHAR(14)          null,
PA_EXTERNE_CODE      VARCHAR(50)          null,
PA_EXTERNE_ETAT      INTEGER              null,
PA_EXTERNE_DATE      VARCHAR(8)           null,
PA_COMMU_DATE        VARCHAR(8)           null,
PA_NB_DOCS           INTEGER              null,
PA_NB_BOITES         INTEGER              null,
PA_LIBELLE           VARCHAR(500)         null,
PA_NOTE              VARCHAR(2000)        null,
PA_ELIM_DATE_DESI    VARCHAR(8)           null,
PA_SER_ORIG          INTEGER              null
);




