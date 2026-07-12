ALTER TABLE DOCUMENT add
        PA_KEY numeric null,
        DC_PA_ORDER_FLAG varchar(50) null
GO


ALTER TABLE DOCUMENT_ELIM add
        PA_KEY numeric null,
        DC_PA_ORDER_FLAG varchar(50) null
GO


ALTER TABLE BOITE add
        PA_KEY numeric null,
        BT_PA_ORDER_FLAG varchar(50) null
GO


ALTER TABLE BOITE_ELIM add
        PA_KEY numeric null,
        BT_PA_ORDER_FLAG varchar(50) null
GO



ALTER TABLE PRET_ELEM add
        PEL_ELEM_DB varchar(50) null,
        PEL_ELEM_TABLE varchar(50) null,
        PEL_ELEM_KEY numeric null,
        PEL_FLAG varchar(50) null
GO


ALTER TABLE PRET_ELEM_LOG add
        PLOG_ELEM_DB varchar(50) null,
        PLOG_ELEM_TABLE varchar(50) null,
        PLOG_ELEM_KEY numeric null
GO



ALTER TABLE PRT_ETAPE_TRANS  add  
        PTR_KEY numeric     null
go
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



ALTER TABLE TYPOLOGIE  add (
          TY_ELIM_JOUR    numeric    null,
          TY_EXTE_JOUR    numeric    null,
          TY_COMMU_JOUR   numeric    null
)
GO





ALTER TABLE VERSEMENT add
        VE_NB_PALETTES numeric null
GO


ALTER TABLE VERSEMENT add
        VE_NB_PALETTES numeric null
GO


create table PALETTE (
PA_KEY               numeric              not null,
VE_KEY               numeric              null,
CE_KEY               numeric              null,
XT_KEY               numeric              null,
SER_KEY              numeric              null,
SER_SER_KEY          numeric              null,
PRE_KEY              numeric              null,
PA_CODE              varchar(50)          null,
PA_LOCAT             varchar(50)          null,
PA_SITE              numeric              null,
PA_SIZE              varchar(50)          null,
PA_CONTTYPE          numeric              null,
PA_SECURITY          numeric              null,
PA_CREDATE           varchar(14)          null,
PA_VALDATE           varchar(14)          null,
PA_MODDATE           varchar(14)          null,
PA_CREUSER           varchar(50)          null,
PA_VALUSER           varchar(50)          null,
PA_MODUSER           varchar(50)          null,
PA_NATURE            varchar(50)          null,
PA_STATUS            numeric              null,
PA_DATEDEBUT         varchar(8)           null,
PA_DATEFIN           varchar(8)           null,
PA_ELIM_ETAT         numeric              null,
PA_ELIM_DATE         varchar(14)          null,
PA_PRET_ETAT         numeric              null,
PA_PRET_DATE         varchar(14)          null,
PA_EXTERNE_CODE      varchar(50)          null,
PA_EXTERNE_ETAT      numeric              null,
PA_EXTERNE_DATE      varchar(8)           null,
PA_COMMU_DATE        varchar(8)           null,
PA_NB_DOCS           numeric              null,
PA_NB_BOITES         numeric              null,
PA_LIBELLE           varchar(500)         null,
PA_NOTE              varchar(2000)        null,
PA_ELIM_DATE_DESI    varchar(8)           null,
PA_SER_ORIG          numeric              null,
constraint PK_PALETTE primary key  (PA_KEY)
)
go


create table PALETTE_ELIM (
PA_KEY               numeric              not null,
VE_KEY               numeric              null,
CE_KEY               numeric              null,
XT_KEY               numeric              null,
SER_KEY              numeric              null,
SER_SER_KEY          numeric              null,
PRE_KEY              numeric              null,
PA_CODE              varchar(50)          null,
PA_LOCAT             varchar(50)          null,
PA_SITE              numeric              null,
PA_SIZE              varchar(50)          null,
PA_CONTTYPE          numeric              null,
PA_SECURITY          numeric              null,
PA_CREDATE           varchar(14)          null,
PA_VALDATE           varchar(14)          null,
PA_MODDATE           varchar(14)          null,
PA_CREUSER           varchar(50)          null,
PA_VALUSER           varchar(50)          null,
PA_MODUSER           varchar(50)          null,
PA_NATURE            varchar(50)          null,
PA_STATUS            numeric              null,
PA_DATEDEBUT         varchar(8)           null,
PA_DATEFIN           varchar(8)           null,
PA_ELIM_ETAT         numeric              null,
PA_ELIM_DATE         varchar(14)          null,
PA_PRET_ETAT         numeric              null,
PA_PRET_DATE         varchar(14)          null,
PA_EXTERNE_CODE      varchar(50)          null,
PA_EXTERNE_ETAT      numeric              null,
PA_EXTERNE_DATE      varchar(8)           null,
PA_COMMU_DATE        varchar(8)           null,
PA_NB_DOCS           numeric              null,
PA_NB_BOITES         numeric              null,
PA_LIBELLE           varchar(500)         null,
PA_NOTE              varchar(2000)        null,
PA_ELIM_DATE_DESI    varchar(8)           null,
PA_SER_ORIG          numeric              null
)
go



