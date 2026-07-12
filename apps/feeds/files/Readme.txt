Vérifier la présence de la colonne PRINTER dans la table CSUSER
alter table csuser add printer varchar2(50);

Vérifier la présence de la colonne UC_VIS_FIELDS dans la table USER_CHANNEL
alter table user_channel add UC_VIS_FIELDS varchar(400);

Pour connaitre la liste des impimantes disponibles sur le serveur
Feeds?FeedsService=Printer&action=getPrinter

Renseigner le champ "Printer" avec la valeur contenue dans le flux XML ( FeedsAPI/Printers/Printer/Name )

Paramétrer la variable "feeds-FeedPrinter-default-template" (Menu des paramètres)
Afin de renseigner un autre template d'impression que celui défini par défaut

Un template contenant le texte suivant suffit à imprimer uniquement le contenu de l'article
    <if fmroot.FeedsAPI.items.item>
      <assign objItem = fmroot.FeedsAPI.items.item>
      ${objItem.content._plaintext}
    </if>

