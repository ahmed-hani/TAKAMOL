package es.cls.core.net;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Map;
import java.util.Properties;
import java.util.Vector;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.Address;
import javax.mail.Authenticator;
import javax.mail.BodyPart;
import javax.mail.Flags;
import javax.mail.Folder;
import javax.mail.Header;
import javax.mail.Message;
import javax.mail.Message.RecipientType;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.NoSuchProviderException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimePart;
import javax.mail.internet.MimeUtility;

import org.apache.commons.io.IOUtils;
import org.jdom.CDATA;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.db.transaction.RecordSet.Record;
import es.cls.core.fs.FileUtil;
import es.cls.core.net.Mailer.ServiceConfig;
import es.cls.core.tools.MimeUtil;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.RecordSetter;
import es.cls.mms.MMSException;
import es.cls.mms.Mail;
import es.cls.ods.SqlTarget;
import es.cls.ods.object.SourceObjectMail;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;

/*
 * clsMail.java
 * Created: 19 janvier 2002 (SENDMAIL) et 6 janvier 2003 (READMAIL)
 *
 * Partie ENVOI de mail (SENDMAIL)
 * Permet d'envoyer un mail
 *
 * Partie LECTURE de mail (READMAIL)
 * allFolders(infoOptions) : Toute l'arborescence du compte.
 * Si "infoOptions" = -1 (Toutes les informations sur les folders et les messages)
 * = 0 (Aucune information sur les messages, seulement sur les folders)
 * +/= INFOMSG.SUBJECT = 1;
 * +/= INFOMSG.SENDDATE = 2;
 * +/= INFOMSG.RECEIVEDATE = 4;
 * +/= INFOMSG.FLAGS = 8;
 * +/= INFOMSG.EXPUNGED = 16;
 * +/= INFOMSG.FROM = 32;
 * +/= INFOMSG.REPLYTO = 64;
 * +/= INFOMSG.RECIPIENTS = 128;
 * +/= INFOMSG.HEADERS = 256;
 * +/= INFOMSG.CONTENT = 512;
 *
 * folderAllMessages(folderName,infoOptions) : Informations sur tous les messages du folder spécifié
 * (par exemple "INBOX")
 * infoOptions prend les mêmes valeurs que "allFolders"
 *
 * infoMessage(folderName,numMessage,infoOptions) : Informations sur le message précisé dans le
 * folder spécifié (par exemple "INBOX")
 * infoOptions prend les mêmes valeurs que "allFolders"
 * numMessage (si la valeur n'exsite pas en retourne un élément null) => utiliser allFolders(0) ou
 * folderAllMessages("INBOX",0)
 *
 *
 * String host = "lyon-mail.ever-team.com";
 * String username = "sse";
 * String password = "...";
 *
 * clsMail monmail = new clsMail();
 *
 * if (!monmail.isConnected())
 * monmail.connectTo(host,username,password,"imap");
 * if (monmail.isConnected())
 * {
 * Element eltRoot = monmail.folderAllMessages("INBOX",monmail.INFOMSG.ALL);
 * }
 *
 *
 * <br/>$Revision: 1.31 $
 * <br/>$Date: 2016/01/11 09:35:30 $
 */
public class clsMail {

	class MyAuthenticator extends Authenticator {
		public PasswordAuthentication getPasswordAuthentication() {
			return new PasswordAuthentication(strUserNameAuthentif, strPasswordAuthentif);
		}
	}

	// ///////////////////////
	// //// Begin class //////
	// ///////////////////////

	// //////////
	// Fields //
	// //////////
	/** (READMAIL) Connexion courante */
	protected Store cnxStore;

	/** (READMAIL) Dernier message (exceptions) */
	protected String errMsg;

	/** (READMAIL) Répertoire de svg des pièces jointes */
	protected String destPath;

	private String strKeepMail;

	private boolean bAuthentif;

	String strUserNameAuthentif;

	String strPasswordAuthentif;

	/** (READMAIL) Class des params des différentes infos de Message */
	public static final class infoMsg {
		public static final int ALL = 2047;

		public static final int SUBJECT = 1;

		public static final int SENDDATE = 2;

		public static final int RECEIVEDATE = 4;

		public static final int FLAGS = 8;

		public static final int EXPUNGED = 16;

		public static final int FROM = 32;

		public static final int REPLYTO = 64;

		public static final int RECIPIENTS = 128;

		public static final int HEADERS = 256;

		public static final int CONTENT = 512;

		public static final int HEADERCONTENT = 1024;
	}

	/** informations folder */
	public class structFolder {

		/** Nom du folder */
		protected String sFOLDERNAME;

		/** Nombre de messages du folder */
		protected int nTOTALMESSAGES;

		/** Nombre de nouveaux messages du folder */
		protected int nNEWMESSAGES;

		/** Nombre de messages non lus du folder */
		protected int nUNREADMESSAGES;

		public structFolder(String sFOLDERNAME, int nTOTALMESSAGES, int nNEWMESSAGES, int nUNREADMESSAGES) {
			this.sFOLDERNAME = sFOLDERNAME;
			this.nTOTALMESSAGES = nTOTALMESSAGES;
			this.nNEWMESSAGES = nNEWMESSAGES;
			this.nUNREADMESSAGES = nUNREADMESSAGES;
		}

		/**
		 * Nom du folder
		 *
		 * @return String
		 */
		public String getFOLDERNAME() {
			return sFOLDERNAME;
		}

		/**
		 * Nombre de messages du folder
		 *
		 * @return int
		 */
		public int getTOTALMESSAGES() {
			return nTOTALMESSAGES;
		}

		/**
		 * Nombre de nouveaux messages du folder
		 *
		 * @return int
		 */
		public int getNEWMESSAGES() {
			return nNEWMESSAGES;
		}

		/**
		 * Nombre de messages non lus du folder
		 *
		 * @return int
		 */
		public int getUNREADMESSAGES() {
			return nUNREADMESSAGES;
		}

	}

	/** Informations header */
	public class structHeader {

		/** Nom du header */
		protected String sHeaderName;

		/** Contenu du header */
		protected String sHeaderContent;

		public structHeader(String sHeaderName, String sHeaderContent) {
			this.sHeaderName = sHeaderName;
			this.sHeaderContent = sHeaderContent;
		}

		/**
		 * Nom du header
		 *
		 * @return String
		 */
		public String getHeaderName() {
			return sHeaderName;
		}

		/**
		 * Contenu du header
		 *
		 * @return String
		 */
		public String getHeaderContent() {
			return sHeaderContent;
		}

	}

	public class structMessage {

		/** Numéro du message */
		protected int nNumMsg;

		/** Sujet du message */
		protected String sSUBJECT;

		/** Date d'envoi du message */
		protected String sSENDDATE;

		/** Date de réception du message */
		protected String sRECEIVEDATE;

		/** Flag DELETED message */
		protected boolean bDELETED;

		/** Flag ANSWERED message */
		protected boolean bANSWERED;

		/** Flag DRAFT message */
		protected boolean bDRAFT;

		/** Flag FLAGGED message */
		protected boolean bFLAGGED;

		/** Flag RECENT message */
		protected boolean bRECENT;

		/** Flag SEEN message */
		protected boolean bSEEN;

		/** Flag USER message */
		protected boolean bUSER;

		/** Flag EXPUNGED message */
		protected boolean bEXPUNGED;

		/** Vector des FROM message */
		protected Vector<String> vFROM;

		/** Vector des REPLYTO message */
		protected Vector<String> vREPLYTO;

		/** Vector des vRECIPIENTS_TO message */
		protected Vector<String> vRECIPIENTSTO;

		/** Vector des vRECIPIENTS_CC message */
		protected Vector<String> vRECIPIENTSCC;

		/** Vector des vRECIPIENTS_BCC message */
		protected Vector<String> vRECIPIENTSBCC;

		/** Vector des vHEADERS message */
		protected Vector<clsMail.structHeader> vHEADERS;

		public structMessage(int nNumMsg, String sSUBJECT, String sSENDDATE, String sRECEIVEDATE, boolean bDELETED,
				boolean bANSWERED, boolean bDRAFT, boolean bFLAGGED, boolean bRECENT, boolean bSEEN, boolean bEXPUNGED,
				Vector<String> vFROM, Vector<String> vREPLYTO, Vector<String> vRECIPIENTSTO,
				Vector<String> vRECIPIENTSCC, Vector<String> vRECIPIENTSBCC, Vector<clsMail.structHeader> vHEADERS) {
			this.nNumMsg = nNumMsg;
			this.sSUBJECT = sSUBJECT;
			this.sSENDDATE = sSENDDATE;
			this.sRECEIVEDATE = sRECEIVEDATE;
			this.bDELETED = bDELETED;
			this.bANSWERED = bANSWERED;
			this.bDRAFT = bDRAFT;
			this.bFLAGGED = bFLAGGED;
			this.bRECENT = bRECENT;
			this.bSEEN = bSEEN;
			this.bEXPUNGED = bEXPUNGED;
			this.vFROM = vFROM;
			this.vREPLYTO = vREPLYTO;
			this.vRECIPIENTSTO = vRECIPIENTSTO;
			this.vRECIPIENTSCC = vRECIPIENTSCC;
			this.vRECIPIENTSBCC = vRECIPIENTSBCC;
			this.vHEADERS = vHEADERS;
		}

		/**
		 * Numéro du message
		 *
		 * @return int
		 */
		public int getNumMsg() {
			return nNumMsg;
		}

		/**
		 * Sujet du message
		 *
		 * @return String
		 */
		public String getSUBJECT() {
			return sSUBJECT;
		}

		/**
		 * Date d'envoi du message
		 */
		public String getSENDDATE() {
			return sSENDDATE;
		}

		/**
		 * Date de réception du message
		 *
		 * @return String
		 */
		public String getRECEIVEDATE() {
			return sRECEIVEDATE;
		}

		/**
		 * Flag DELETED message
		 *
		 * @return String
		 */
		public boolean getDELETED() {
			return bDELETED;
		}

		/**
		 * Flag ANSWERED message
		 *
		 * @return boolean
		 */
		public boolean getANSWERED() {
			return bANSWERED;
		}

		/**
		 * Flag DRAFT message
		 */
		public boolean getDRAFT() {
			return bDRAFT;
		}

		/**
		 * Flag FLAGGED message
		 *
		 * @return boolean
		 */
		public boolean getFLAGGED() {
			return bFLAGGED;
		}

		/**
		 * Flag RECENT message
		 *
		 * @return boolean
		 */
		public boolean getRECENT() {
			return bRECENT;
		}

		/**
		 * Flag SEEN message
		 *
		 * @return boolean
		 */
		public boolean getSEEN() {
			return bSEEN;
		}

		/**
		 * Flag USER message
		 *
		 * @return boolean
		 */
		public boolean getUSER() {
			return bUSER;
		}

		/**
		 * Flag EXPUNGED message
		 *
		 * @return boolean
		 */
		public boolean getEXPUNGED() {
			return bEXPUNGED;
		}

		/**
		 * Vector des FROM message
		 *
		 * @return boolean
		 */
		public Vector<String> getFROM() {
			return vFROM;
		}

		/**
		 * Vector des REPLYTO message
		 *
		 * @return Vector<String>
		 */
		public Vector<String> getREPLYTO() {
			return vREPLYTO;
		}

		/**
		 * Vector des vRECIPIENTS_TO message
		 *
		 * @return Vector<String>
		 */
		public Vector<String> getRecipientsTO() {
			return vRECIPIENTSTO;
		}

		/**
		 * Vector des vRECIPIENTS_CC message
		 *
		 * @return Vector<String>
		 */
		public Vector<String> getRecipientsCC() {
			return vRECIPIENTSCC;
		}

		/**
		 * Vector des vRECIPIENTS_BCC message
		 *
		 * @return Vector<String>
		 */
		public Vector<String> getRecipients_BCC() {
			return vRECIPIENTSBCC;
		}

		/**
		 * Vector des vHEADERS message
		 *
		 * @return Vector<String>
		 */
		public Vector<clsMail.structHeader> getHEADERS() {
			return vHEADERS;
		}

	}

	/**
	 * (READMAIL) Paramètres possibles des informations concernant les messages
	 */
	public static infoMsg INFOMSG;

	private String serviceName;

	/** (READMAIL) Session courante */
	Session currentSession;

	/** (SENDMAIL) */
	private MimeMessage message;

	/** (SENDMAIL) */
	private Multipart multipart;

	/** (SENDMAIL) */
	private String txtMsg;

	/** (SENDMAIL) */
	private String host;

	/** (SENDMAIL) */
	private int port;

	/** (SENDMAIL) */
	private String from;

	/** (SENDMAIL) */
	private String to;

	/** (SENDMAIL) */
	private String subject;

	private String strCharset;

	private Hashtable<String, String> propsHash;
	private Mailer mailer;

	public clsMail() {
		initReadMail(null);
		message = null;
	}

	public clsMail(String serviceName) throws Exception {
		initReadMail(null);
		init(clsStaticData.getMailer(), serviceName, null, null, null);
	}

	/**
	 * (SENDMAIL)
	 * 
	 * @throws Exception
	 */
	public clsMail(String serviceName, String from, String to, String subject) throws Exception {
		initReadMail(null);
		init(clsStaticData.getMailer(), serviceName, from, to, subject);
	}

	/**
	 * (SENDMAIL)
	 * 
	 * @throws Exception
	 */
	public clsMail(Mailer mailer, String serviceName, String from, String to, String subject) throws Exception {
		initReadMail(null);
		init(mailer, serviceName, from, to, subject);
	}

	/**
	 * @return Message text
	 */
	public String getMsg() {
		return this.txtMsg;
	}

	/**
	 * @return hostname
	 */
	public String getHost() {
		return this.host;
	}

	/**
	 * @return port
	 */
	public int getPort() {
		return this.port;
	}

	/**
	 * @return from
	 */
	public String getFrom() {
		return this.from;
	}

	/**
	 * @return to
	 */
	public String getTo() {
		return this.to;
	}

	/**
	 * @return Subject
	 */
	public String getSubject() {
		return this.subject;
	}

	/**
	 * @return Charset
	 */
	public String getCharset() {
		return this.strCharset;
	}

	/**
	 * @param strCharset
	 *            The strCharset to set
	 */
	public void setCharset(String strCharset) {
		this.strCharset = strCharset;
	}

	// ///////////
	// Methods //
	// ///////////
	/**
	 * (READMAIL) Store courant (contient la connexion)
	 *
	 * @return Le Store courant
	 */
	public Store getStore() {
		return cnxStore;
	}

	/**
	 * (READMAIL) Initialisation en mode lecture
	 *
	 * @param le
	 *            Store qui contient une connexion
	 */
	private void initReadMail(Store cnxStore) {
		if (cnxStore == null) {
			errMsg = "No connection";
		} else {
			errMsg = "";
		}
		this.cnxStore = cnxStore;
		currentSession = null;
		destPath = "";
		INFOMSG = new infoMsg();
	}

	public void init(Mailer mailerz, String strServiceName, String strFrom, String strTo, String strSubject)
			throws Exception {

		this.serviceName = strServiceName;
		this.mailer = mailerz;
		initFromMailer(); // Recuperation des valeur par defaut

		if (strFrom != null && strFrom.length() > 0) {
			this.from = strFrom;
		}
		if (strTo != null && strTo.length() > 0) {
			this.to = strTo;
		}

		this.strCharset = null;

		// Get system properties
		Properties props = System.getProperties();
		
		// Setup mail server
		props.put("mail.smtp.host", host);
		props.put("mail.smtp.port", String.valueOf(port));
		props.put("mail.smtp.auth", "false"); // enable authentication
		props.put("mail.smtp.starttls.enable", "false"); // enable STARTTLS
		props.put("mail.smtp.starttls.required", "false"); // require STARTTLS
//		props.put("mail.smtp.ssl.protocols", "TLSv1.2"); // TLS protocol
//		props.put("mail.smtp.ssl.trust", host); // trust the SMTP server certificate
		props.put("mail.smtp.connectiontimeout", "30000"); // set connection timeout (in ms) to see error handling
		props.put("mail.smtp.timeout", "30000"); // set socket read timeout (in ms) to see error handling
		props.put("mail.smtp.writetimeout", "30000"); // set socket write timeout (in ms) to see error handling
		

		Enumeration<String> names = propsHash.keys();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			String value = propsHash.get(name);
			props.put(name, value);
		}
		// Get session
		if (bAuthentif == true) {
			props.put("mail.smtp.auth", "true");
			Authenticator auth = new MyAuthenticator();
			currentSession = Session.getInstance(props, auth);
		} else {
			currentSession = Session.getInstance(props, null);
		}

		// Define message
		message = new MimeMessage(currentSession);

		// Set the from address
		if(from.equalsIgnoreCase("adctsapps@rcjy.gov.sa")) {
			message.setFrom(new InternetAddress(from, clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "SMTPFromName", "")));
		}else {
			message.setFrom(new InternetAddress(from));
		}
		// Set the to address
		String[] toList = to.split(";");
		for (int i = 0; i < toList.length; i++) {
			message.addRecipients(Message.RecipientType.TO, InternetAddress.parse(toList[i]));
		}

		multipart = null;
		// Pour l'instant pas de piece jointe
		if (strSubject != null) {
			setSubject(strSubject);
		} else {
			setSubject(this.subject);
		}
	}

	public void addHeader(String name, String value) {
		if (message != null) {
			try {
				message.addHeader(name, value);
			} catch (MessagingException e) {
				clsStaticData.tra.debug(e.getMessage());

			}
		}
	}

	public void removeHeader(String name) {
		if (message != null) {
			try {
				message.removeHeader(name);
			} catch (MessagingException e) {
				clsStaticData.tra.debug(e.getMessage());

			}
		}
	}

	public String[] getHeaderValue(String name) {
		try {
			return message.getHeader(name);
		} catch (Exception e) {
			return null;
		}
	}

	public void addTO(String cc) throws AddressException, MessagingException {
		String[] ccList = cc.split(";");
		for (int i = 0; i < ccList.length; i++) {
			message.addRecipients(Message.RecipientType.TO, InternetAddress.parse(ccList[i]));
		}

	}

	public void addCC(String cc) throws AddressException, MessagingException {
		String[] ccList = cc.split(";");
		for (int i = 0; i < ccList.length; i++) {
			message.addRecipients(Message.RecipientType.CC, InternetAddress.parse(ccList[i]));
		}

	}

	public void addBCC(String bcc) throws AddressException, MessagingException {
		String[] bccList= bcc.split(";");
		for (int i = 0; i < bccList.length; i++) {
			message.addRecipients(Message.RecipientType.BCC, InternetAddress.parse(bccList[i]));
		}

	}

	/**
	 * (SENDMAIL) Récupération des paramètres du mailer : host, from, to,
	 * subject
	 * 
	 * @throws Exception
	 *
	 */
	public void initFromMailer() throws Exception {
		if (mailer == null) {
			throw new Exception("Mailer cannot be null");
		}
		// Recuperation du serveur de mail
		host = mailer.getHost();
		// Recuperation de l'adresse de l'expediteur
		from = mailer.getDefaultFrom();
		// Recuperation de l'adresse du destinataire;
		to = mailer.getDefaultTo();
		// Recuperation du sujet par defaut : par exemple 'mail from dPortal'
		subject = mailer.getDefaultSubject();

		port = mailer.getPort();
		strUserNameAuthentif = mailer.getUser();
		strPasswordAuthentif = mailer.getPassword();
		if (strUserNameAuthentif != null && strUserNameAuthentif.length() > 0) {
			bAuthentif = true;
		} else {
			bAuthentif = false;
		}
		propsHash = mailer.getPropsHash();
	}

	/**
	 * (SENDMAIL) Envoi du mail
	 * 
	 * @throws Exception
	 */
	public void sendMail() throws Exception {
		sendMail(null);
	}

	/**
	 * (SENDMAIL) Envoi du mail
	 * 
	 * @param mapAttributes
	 * @throws Exception
	 */
	public void sendMail(Map<String, Object> mapAttributes) throws Exception {
		// Send message
		if (message != null && mailer != null) {
			ServiceConfig sc = mailer.getServiceConfig(serviceName);
			if (sc.doSendMail()) {
				Transport.send(message);
				message.setSentDate(new Date());
			}
			if (sc.doStockMail()) {
				SqlTarget target = new SqlTarget(sc.getSqlTarget());
				SourceObjectMail so = new SourceObjectMail(message);
				so.setMailSource("SEND " + serviceName);
				Record rec = target.addNewRecord(so);
				attachMailToRecord(rec, so);
			}

			if (strKeepMail != null) {
				Record rec = null;
				SourceObjectMail so = null;
				so = new SourceObjectMail(message);
				so.setMailSource("SEND " + serviceName);
				so.setExtraAttributes(mapAttributes);
				if (strKeepMail.isEmpty()) {

					RecordSetter rcdSetter = so.getRecordSetter();
					if (rcdSetter != null) {
						String tbname = rcdSetter.getTableDesc().getDBTable();
						SqlTarget target = new SqlTarget(tbname);
						rec = target.addNewRecord(so);
					}
				} else {
					SqlTarget target = new SqlTarget(strKeepMail);
					rec = target.addNewRecord(so);

				}
				if (rec != null) {
					attachMailToRecord(rec, so);
				}
			}
		}
	}

	/**
	 * Write mail to output stream
	 * 
	 * @param os
	 *            Output stream
	 * @throws Exception
	 */
	public void writeTo(OutputStream os) throws Exception {
		if (message != null) {
			message.writeTo(os);
		}
	}

	private void attachMailToRecord(Record rec, SourceObjectMail so) throws Exception {
		ESDocRecordAPI esdocrec = new ESDocRecordAPI(rec.getURI());
		TmpFile tmp = TmpFile.createNew("mail", "eml", true);
		so.getMail().save(tmp.getFileObject().getPath());
		ESDocParams params = new ESDocParams(tmp.getFileObject());
		params.setDocName(so.getMail().getSubject() + ".eml");
		esdocrec.attachDoc(params);
		tmp.delete();
	}

	/**
	 * (SENDMAIL) Mis à jour du sujet du mail
	 *
	 * @param subject
	 *            Le texte du sujet du mail
	 * @exception MessagingException
	 *                Description of the Exception
	 */
	public void setSubject(String subject) throws MessagingException {
		// Set the subject
		this.subject = subject;
		if (message != null && subject != null)
			message.setSubject(subject);
	}

	/**
	 * (SENDMAIL) Mis à jour du corps du message
	 *
	 * @param text
	 *            Le texte du corps du mail
	 * @exception MessagingException
	 *                Description of the Exception
	 */
	public void setText(String text) throws MessagingException {
		// Set the content
		String strContentType;
		txtMsg = text;

		strContentType = MimeUtil.TEXT_HTML;
		if (strCharset != null) {
			strContentType += "; charset=" + strCharset;
		}

		if (multipart == null) {
			message.setContent(txtMsg, strContentType);
		} else {
			MimeBodyPart messageBodyPart;
			messageBodyPart = new MimeBodyPart();
			messageBodyPart.setContent(txtMsg, strContentType);
			multipart.addBodyPart(messageBodyPart);
		}
	}

	/**
	 * (SENDMAIL) Permet par exemple d'envoyer un mail en HTML
	 *
	 * @param content
	 *            Représente un objet, par exemple un flux HTML
	 * @param type
	 *            Représente le mime type, par exemple MimeUtil.TEXT_HTML
	 *
	 **/
	public void setContent(String content, String type) throws MessagingException {
		if (message != null)
			message.setContent(content, type);
	}

	/**
	 * (SENDMAIL) Sets the multipartMsg attribute of the clsMail object
	 *
	 * @exception MessagingException
	 *                Description of the Exception
	 */
	private void setMultipartMsg() throws MessagingException {
		if (multipart == null) {
			// Create the message part
			multipart = new MimeMultipart();
			if (txtMsg != null) {
				setText(txtMsg);
			}
		}
	}

	/**
	 * (SENDMAIL) Rajoute en P.J. le fichier désigné. Cette méthode utilise
	 * getFile qui traite les URL
	 *
	 * @param sFile
	 *            Le nom du fichier (contenant le chemin complet)
	 * @exception MessagingException
	 *                Description of the Exception
	 */
	public void addFile(String sFile) throws MessagingException {
		addFile(sFile, null, null);
	}

	/**
	 * (SENDMAIL) Rajoute en P.J. le fichier désigné. Cette méthode utilise
	 * getFile qui traite les URL
	 *
	 * @param sFile
	 *            Le nom du fichier (contenant le chemin complet)
	 * @param sfileName
	 *            Le nom d'origine du fichier (fichier seul)
	 * @param sContentId
	 *            add Content-ID HEADER
	 * @exception MessagingException
	 *                Description of the Exception
	 */
	public void addFile(String sFile, String sfileName, String sContentId) throws MessagingException {
		if (message != null) {
			String sLocalFile = getFile(sFile);
			if ((sfileName == null) || (sfileName.length() == 0)) {
				sfileName = new FileUtil(sLocalFile).getName();
			}
			if (sLocalFile != null && sLocalFile.compareTo("") != 0) {
				BodyPart messageBodyPart;
				DataSource source;
				setMultipartMsg();
				messageBodyPart = new MimeBodyPart();
				source = new FileDataSource(sLocalFile);
				messageBodyPart.setDataHandler(new DataHandler(source));
				try {
					messageBodyPart.setFileName( MimeUtility.encodeText(sfileName, "utf-8", "B")  );
				} catch (Exception e) {
					messageBodyPart.setFileName( sfileName);
				}
				if (sContentId != null && sContentId.length() > 0) {
					messageBodyPart.setHeader("Content-ID", "<" + sContentId + ">");
				}
				multipart.addBodyPart(messageBodyPart);
				// Put parts in message
				message.setContent(multipart);
			}
		}
	}

	public void addPart(MimePart mpart) throws MessagingException, IOException, MMSException {
		if (message != null) {
			if (mpart != null) {
				setMultipartMsg();
				BodyPart messageBodyPart = new MimeBodyPart();
				if (mpart.isMimeType("Message/*")) {
					Mail mail = new Mail(mpart.getInputStream());
					messageBodyPart.setContent(mail.getMessage(), mpart.getContentType());
				} else {
					messageBodyPart.setDataHandler(mpart.getDataHandler());
					messageBodyPart.setFileName(mpart.getFileName());
					messageBodyPart.setHeader("Content-Type", mpart.getContentType());
					((MimeBodyPart) messageBodyPart).setContentID(mpart.getContentID());
					messageBodyPart.setDisposition(mpart.getDisposition());

					InputStream is = null;
					if (mpart.getContentType().contains("text/plain")) {
						messageBodyPart.setContent(mpart.getContent().toString(), mpart.getContentType());
					} else {
						is = mpart.getInputStream();
						byte[] bytes = IOUtils.toByteArray(is);
						messageBodyPart.setContent(bytes, mpart.getContentType());
					}
				}
				multipart.addBodyPart(messageBodyPart);
				// Put parts in message
				message.setContent(multipart);
			}
		}
	}

	/**
	 * Cette méthode permet de traiter les URL suivantes :<br/>
	 * HTPP, FILE, FTP et disques locaux<br/>
	 * "d:\\tmp\\ORSID.doc"<br/>
	 * "http://sse/faq/TAURUS+/Default.htm"<br/>
	 * "ftp://usr:pwd@ftp.ever-team.com/monDoc.doc"<br/>
	 * "file://d:\\tmp\\ORSID.doc"<br/>
	 * <br/>
	 * Ce type d'URL n'est pour l'instant pas gérer :<br/>
	 * "file://vms.host.edu/disk$user/my/notes/note12345.txt"
	 *
	 * @param sFile
	 *            URL à traiter
	 * @return null ou chemin du fichier en local
	 */
	public String getFile(String sFile) {
		String sFileName = null, sExtension = null, sReturnPath = null;
		URL urlFile = null;
		InputStream insUrlFile = null;
		FileUtil fileDest = null;
		FileOutputStream outFile = null;
		int nPos;
		try {
			urlFile = new URL(sFile);
			if (urlFile.getProtocol().compareToIgnoreCase("FILE") == 0) {
				sFileName = urlFile.getFile();
				sReturnPath = sFile.substring(7);
				if (sReturnPath.lastIndexOf(':') != 1 && sReturnPath.indexOf('/') != 0)
					sReturnPath = null;
			} else {
				if (urlFile.getProtocol().compareToIgnoreCase("FTP") == 0) {
					sFileName = urlFile.getFile();
					if ((nPos = sFileName.lastIndexOf('/')) != -1) {
						sFileName = sFileName.substring(nPos + 1);

						if ((nPos = sFileName.lastIndexOf('.')) != -1) {
							sExtension = sFileName.substring(nPos);
							sFileName = sFileName.substring(0, nPos);
						}
					}
				} else if (urlFile.getProtocol().compareToIgnoreCase("HTTP") == 0) {
					sFileName = urlFile.getFile();
					if ((nPos = sFileName.lastIndexOf('/')) != -1) {
						sFileName = sFileName.substring(nPos + 1);
						if ((nPos = sFileName.lastIndexOf('.')) != -1) {
							sExtension = sFileName.substring(nPos);
							sFileName = sFileName.substring(0, nPos);
						}
					}
				}

				if (sFileName != null && sFileName.compareTo("") != 0) {

					if (sExtension == null || sExtension.compareTo("") == 0)
						sExtension = ".tmp";

					insUrlFile = urlFile.openStream();
					fileDest = FileUtil.createTempFile(sFileName, sExtension);
					sReturnPath = fileDest.getCanonicalPath();
					outFile = new FileOutputStream(sReturnPath);

					int readsize, totalsize = 0, bufsize = 4096;
					byte[] buf = new byte[bufsize];

					while ((readsize = insUrlFile.read(buf)) != -1) // -1 means
																	// end of
																	// stream
					{
						outFile.write(buf, 0, readsize);
						totalsize += readsize;
					}
					clsStaticData.tra.debug("totalsize : " + String.valueOf(totalsize));
					outFile.flush();
				}
			}
		} catch (java.net.MalformedURLException e) {
			// chemin "normal"
			sReturnPath = sFile;
		} catch (java.io.IOException e) {
			if (fileDest != null) {
				if (outFile != null) {
					try {
						outFile.close();
						outFile = null;
					} catch (IOException ee) {
					}
				}
				fileDest.delete();
			}
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			sReturnPath = null;
		} finally {
			if (outFile != null) {
				try {
					outFile.close();
				} catch (IOException e) {
				}
			}
			if (insUrlFile != null) {
				try {
					insUrlFile.close();
				} catch (IOException e) {
				}
			}
		}

		return sReturnPath;
	}

	/**
	 * (READMAIL) Fixe les chemins de destination des pièces jointes
	 */
	public void setDestPath(String strDestPath) {
		destPath = strDestPath;
	}

	/**
	 * Set KeepMail
	 */
	public void setKeepMail(String keepmail) {
		strKeepMail = keepmail;
	}

	/**
	 * (READMAIL) Retourne le dernier message d'erreur rencontré
	 */
	public String getErrMsg() {
		return errMsg;
	}

	/**
	 * (READMAIL) Décode l'ISO-8859-1
	 *
	 * @param strString
	 *            (chaîne à décoder)
	 * @return Chaîne décodée si tout s'est bien passé
	 */
	private String decodeISO(String strString) {
		String strReturn = null;
		try {
			if (strString != null) {
				if (strString.indexOf("iso-8859-1") != -1)
					strReturn = MimeUtility.decodeText(strString);
				else
					strReturn = strString;
			}
		} catch (java.io.UnsupportedEncodingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
			strReturn = "(NOT DECODED)" + strString;
		}
		return strReturn;
	}

	/**
	 * (READMAIL) Méthode de connexion à un serveur de mails : imap ou pop3 avec
	 * le host du serveur, un login et un mot de passe
	 *
	 * @param host
	 *            (serveur)
	 * @param username
	 *            (login)
	 * @param password
	 *            (mot de passe)
	 * @param protocol
	 *            (imap,pop3,...)
	 * @return true / false (faire un ErrMsg si false)
	 */
	public boolean connectTo(String host, String username, String password, String protocol) {
		boolean bReturn = false;
		errMsg = "";
		// Create empty properties
		Properties props = new Properties();
		// Get session
		currentSession = Session.getDefaultInstance(props, null);

		try {
			// Get the store
			cnxStore = currentSession.getStore(protocol);
			cnxStore.connect(host, username, password);

			if (cnxStore.isConnected()) {
				bReturn = true;
			} else {
				errMsg = "Failed to connect : " + cnxStore.toString();
			}
		} catch (NoSuchProviderException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg = e.toString();
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg = e.toString();
		}
		return bReturn;
	}

	/**
	 * (READMAIL) Est-on connecté à un serveur de mails
	 *
	 * @return true / false
	 */
	public boolean isConnected() {
		boolean bReturn = false;
		if (cnxStore != null)
			bReturn = cnxStore.isConnected();
		return bReturn;
	}

	/**
	 * (READMAIL) Liste des folders et sous folders sous forme d'ojet DOM
	 *
	 * @param optionsMsgInformations
	 *            ( INFOMSG.SUBJECT | INFOMSG.SENDDATE | INFOMSG.RECEIVEDATE |
	 *            INFOMSG.FLAGS | INFOMSG.EXPUNGED | INFOMSG.FROM |
	 *            INFOMSG.REPLYTO | INFOMSG.RECIPIENTS | INFOMSG.CONTENT ) si 0
	 *            aucun message ne sera traité
	 * @return Elément DOM correspondant à l'arborescence sur le serveur Faire
	 *         un ErrMsg si null
	 */
	public Element allFolders(long optionsMsgInformations) {
		Element eltRoot = null;
		errMsg = "";
		if (isConnected()) {
			try {
				// Folders List
				Folder defaultFolder = cnxStore.getDefaultFolder();
				eltRoot = new Element("FOLDERS");
				Element eltFold = subFolders(defaultFolder, optionsMsgInformations);
				if (eltFold != null)
					eltRoot.addContent(eltFold);
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * (READMAIL) Retourne un élément DOM cotenant les sous-folders à partir
	 * d'un folder
	 *
	 * @param currentFolder
	 *            (folder courant)
	 * @param optionsMsgInformations
	 *            ( INFOMSG.SUBJECT | INFOMSG.SENDDATE | INFOMSG.RECEIVEDATE |
	 *            INFOMSG.FLAGS | INFOMSG.EXPUNGED | INFOMSG.FROM |
	 *            INFOMSG.REPLYTO | INFOMSG.RECIPIENTS | INFOMSG.CONTENT ) si 0
	 *            aucun message ne sera traité
	 * @return Elément DOM correspondant à l'arborescence de folder
	 */
	private Element subFolders(Folder currentFolder, long optionsMsgInformations) {
		Element eltRoot = null;
		if (isConnected()) {
			try {
				// Folders List
				Folder[] folderTabLst = currentFolder.list("%");
				if (folderTabLst.length > 0) {
					eltRoot = new Element("SUBFOLDERS");
					for (int iFolder = 0; iFolder < folderTabLst.length; iFolder++) {
						// Open the folder
						Folder folder = folderTabLst[iFolder];
						folder.open(Folder.READ_ONLY);

						if (folder.isOpen()) {
							Element eltFold = null;
							if (optionsMsgInformations != 0) {
								eltFold = folderAllMessages(folder, optionsMsgInformations);
							} else {
								eltFold = new Element("FOLDER");
								eltFold.setAttribute("FOLDERNAME", decodeISO(folder.getName()));
								eltFold.setAttribute("TOTALMESSAGES", decodeISO("" + folder.getMessageCount()));
								eltFold.setAttribute("NEWMESSAGES", decodeISO("" + folder.getNewMessageCount()));
								eltFold.setAttribute("UNREADMESSAGES", decodeISO("" + folder.getUnreadMessageCount()));
								eltFold.setAttribute("NUMBER", new Integer(iFolder).toString());
								// eltFold.setAttribute("DELETEDMESSAGES",""+folder.getDeletedMessageCount());
							}
							Element eltSubFolders = subFolders(folder, optionsMsgInformations);
							if (eltSubFolders != null)
								eltFold.addContent(eltSubFolders);
							eltRoot.addContent(eltFold);
						}
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * (READMAIL) Obtenir des informations sur tous les messages du folder
	 * précisé
	 *
	 * @param folderName
	 *            (chaîne correspond au FOLDER - FOLDER_NIV1/FOLDER_NIV2)
	 * @param optionsMsgInformations
	 *            ( INFOMSG.SUBJECT | INFOMSG.SENDDATE | INFOMSG.RECEIVEDATE |
	 *            INFOMSG.FLAGS | INFOMSG.EXPUNGED | INFOMSG.FROM |
	 *            INFOMSG.REPLYTO | INFOMSG.RECIPIENTS | INFOMSG.CONTENT )
	 * @return Elément DOM contenant les informations demandées
	 */
	public Element folderAllMessages(String folderName, long optionsMsgInformations) {
		Element eltRoot = null;
		errMsg = "";
		if (isConnected()) {
			try {
				Folder folder = cnxStore.getFolder(folderName);
				if (folder.exists()) {
					folder.open(Folder.READ_ONLY);
					if (folder.isOpen()) {
						eltRoot = folderAllMessages(folder, optionsMsgInformations);
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * @Deprecated (READMAIL) Obtenir des informations sur tous les messages du
	 *             folder précisé.
	 * @param folderName
	 *            (chaîne correspond au FOLDER - FOLDER_NIV1/FOLDER_NIV2)
	 *
	 * @param optionsMsgInformations
	 *            ( INFOMSG.SUBJECT | INFOMSG.SENDDATE | INFOMSG.RECEIVEDATE |
	 *            INFOMSG.FLAGS | INFOMSG.EXPUNGED | INFOMSG.FROM |
	 *            INFOMSG.REPLYTO | INFOMSG.RECIPIENTS | INFOMSG.CONTENT )
	 * @return Elément DOM contenant les informations demandées
	 */
	@Deprecated
	public Element folderAllMessages(String[] folderLevel, long optionsMsgInformations) {
		Element eltRoot = null;
		errMsg = "";
		if (isConnected()) {
			try {
				int nbLevel = folderLevel.length;
				Folder folder = null;

				if (nbLevel > 0) {
					String folderName = getDirectoryName(folderLevel, "%");
					if (folderName.length() > 0) {
						folder = cnxStore.getFolder(folderName);
					}
					if (folder.exists()) {
						folder.open(Folder.READ_ONLY);
						if (folder.isOpen()) {
							eltRoot = folderAllMessages(folder, optionsMsgInformations);
							Element directoryLevel = new Element("Dirs");
							for (int iLevel = 0; iLevel < folderLevel.length; iLevel++) {
								Element directry = new Element("Dir");
								directry.addContent(folderLevel[iLevel]);
								directoryLevel.addContent(directry);
							}
							eltRoot.addContent(directoryLevel);
						}
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * (READMAIL) Obtenir des informations sur tous les messages du folder
	 * précisé
	 *
	 * @param currentFolder
	 *            (folder ouvert en lecture)
	 * @param optionsMsgInformations
	 *            ( INFOMSG.SUBJECT | INFOMSG.SENDDATE | INFOMSG.RECEIVEDATE |
	 *            INFOMSG.FLAGS | INFOMSG.EXPUNGED | INFOMSG.FROM |
	 *            INFOMSG.REPLYTO | INFOMSG.RECIPIENTS | INFOMSG.CONTENT )
	 * @return Elément DOM contenant les informations demandées
	 */
	private Element folderAllMessages(Folder currentFolder, long optionsMsgInformations) {
		Element eltRoot = null;
		if (isConnected()) {
			try {
				Message[] currentFolderMessage = currentFolder.getMessages();
				eltRoot = new Element("FOLDER");
				eltRoot.setAttribute("FOLDERNAME", decodeISO(currentFolder.getName()));
				eltRoot.setAttribute("TOTALMESSAGES", decodeISO("" + currentFolder.getMessageCount()));
				eltRoot.setAttribute("NEWMESSAGES", decodeISO("" + currentFolder.getNewMessageCount()));
				eltRoot.setAttribute("UNREADMESSAGES", decodeISO("" + currentFolder.getUnreadMessageCount()));
				// eltRoot.setAttribute("DELETEDMESSAGES",""+currentFolder.getDeletedMessageCount());
				if (currentFolderMessage.length > 0 && optionsMsgInformations != 0) {
					Element eltMsgTab = new Element("MESSAGES");
					for (int iMsg = 0; iMsg < currentFolderMessage.length; iMsg++) {
						Element eltMsg = infoMessage((MimeMessage) currentFolderMessage[iMsg], optionsMsgInformations,
								"");
						eltMsgTab.addContent(eltMsg);
					}
					eltRoot.addContent(eltMsgTab);
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * (READMAIL) Obtenir des informations sur le message enregistré dans un
	 * fichier
	 *
	 * @param nom
	 *            Complet du fichier
	 * @param optionsMsgInformations
	 *            ( INFOMSG.SUBJECT | INFOMSG.SENDDATE | INFOMSG.RECEIVEDATE |
	 *            INFOMSG.FLAGS | INFOMSG.EXPUNGED | INFOMSG.FROM |
	 *            INFOMSG.REPLYTO | INFOMSG.RECIPIENTS | INFOMSG.CONTENT )
	 * @return Elément DOM contenant les informations demandées
	 */
	/*
	 * public Element fileMessage(String filename, long optionsMsgInformations)
	 * { Element eltRoot = null; try { Session vSess; MimeMessage vMsg; vSess =
	 * Session.getDefaultInstance(System.getProperties(), null); FileInputStream
	 * vInput = new FileInputStream(filename); vMsg = new MimeMessage(vSess,
	 * vInput);
	 * 
	 * eltRoot=new Element("MSGFILE");
	 * eltRoot.setAttribute("FILENAME",filename); if (vMsg != null){ Element
	 * eltMsg = infoMessage(vMsg, optionsMsgInformations,"");
	 * eltRoot.addContent(eltMsg); } } catch(Exception e) {
	 * es.cls.core.clsStaticData.tra.error(e.getMessage(),e); } return eltRoot; }
	 */
	/**
	 * (READMAIL) Obtenir des informations sur une message
	 *
	 * @param currentFolderName
	 *            (Nom du folder où se trouve le message)
	 * @param nMsgNum
	 *            (Numéro du message dont on souhaite obtenir les informations)
	 * @param optionsMsgInformations
	 *            (Informations que l'on souhaite obtenir)
	 * @return Elément DOM contenant les informations
	 */
	public Element infoMessage(String currentFolderName, int nMsgNum, long optionsMsgInformations) {
		Element eltRoot = null;
		errMsg = "";
		if (isConnected()) {
			try {
				Folder folder = cnxStore.getFolder(currentFolderName);
				if (folder.exists()) {
					folder.open(Folder.READ_ONLY);
					if (folder.isOpen()) {
						// On récupère le message
						MimeMessage currentMsg = (MimeMessage) folder.getMessage(nMsgNum);
						if (currentMsg != null)
							eltRoot = infoMessage(currentMsg, optionsMsgInformations, "");
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			} catch (IndexOutOfBoundsException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * (READMAIL) Obtenir des informations sur une message
	 *
	 * @param currentFolderName
	 *            (Nom du folder où se trouve le message)
	 * @param nMsgNum
	 *            (Numéro du message dont on souhaite obtenir les informations)
	 * @param optionsMsgInformations
	 *            (Informations que l'on souhaite obtenir)
	 * @return Elément DOM contenant les informations
	 */
	public Element infoMessage(String[] currentFolderName, int nMsgNum, long optionsMsgInformations) {
		Element eltRoot = null;
		errMsg = "";
		if (isConnected()) {
			try {
				Folder folder = null;
				String folderName = getDirectoryName(currentFolderName, "%");
				if (folderName.length() > 0) {
					folder = cnxStore.getFolder(folderName);
				}
				if (folder.exists()) {
					folder.open(Folder.READ_ONLY);
					if (folder.isOpen()) {
						// On récupère le message
						MimeMessage currentMsg = (MimeMessage) folder.getMessage(nMsgNum);
						if (currentMsg != null)
							eltRoot = infoMessage(currentMsg, optionsMsgInformations, "");
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			} catch (IndexOutOfBoundsException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return eltRoot;
	}

	/**
	 * (READMAIL) Obtenir des informations sur une message
	 *
	 * @param currentMessage
	 *            (Objet message dont on souhaite obtenir les informations)
	 * @param optionsMsgInformations
	 *            (Informations que l'on souhaite obtenir)
	 * @return Elément DOM contenant les informations
	 */
	public Element infoMessage(MimeMessage currentMessage, long optionsMsgInformations, String strNum) {
		Element eltMsg = new Element("MESSAGE");
		String strNwNum;
		if (strNum.compareTo("") == 0)
			strNwNum = "" + currentMessage.getMessageNumber();
		else
			strNwNum = strNum;
		eltMsg.setAttribute("MSGNUM", strNwNum);

		try {
			String[] strHasAttachement = currentMessage.getHeader("X-MS-Has-Attach");
			if (strHasAttachement == null || strHasAttachement[0] == null || strHasAttachement[0].compareTo("") == 0)
				eltMsg.setAttribute("HASATTACHEMENT", "no");
			else
				eltMsg.setAttribute("HASATTACHEMENT", strHasAttachement[0]);
		} catch (javax.mail.MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
		} catch (Exception e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
		}
		if ((optionsMsgInformations & infoMsg.SUBJECT) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoSubject(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.SENDDATE) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoSendDate(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.RECEIVEDATE) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoReceiveDate(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.FLAGS) != 0 || optionsMsgInformations == -1) {
			try {
				Element eltMsgAttrFlagDELETED = new Element("DELETED");
				if (currentMessage.isSet(Flags.Flag.DELETED))
					eltMsgAttrFlagDELETED.setText("True");
				else
					eltMsgAttrFlagDELETED.setText("False");
				eltMsg.addContent(eltMsgAttrFlagDELETED);

				Element eltMsgAttrFlagANSWERED = new Element("ANSWERED");
				if (currentMessage.isSet(Flags.Flag.ANSWERED))
					eltMsgAttrFlagANSWERED.setText("True");
				else
					eltMsgAttrFlagANSWERED.setText("False");
				eltMsg.addContent(eltMsgAttrFlagANSWERED);

				Element eltMsgAttrFlagDRAFT = new Element("DRAFT");
				if (currentMessage.isSet(Flags.Flag.DRAFT))
					eltMsgAttrFlagDRAFT.setText("True");
				else
					eltMsgAttrFlagDRAFT.setText("False");
				eltMsg.addContent(eltMsgAttrFlagDRAFT);

				Element eltMsgAttrFlagFLAGGED = new Element("FLAGGED");
				if (currentMessage.isSet(Flags.Flag.FLAGGED))
					eltMsgAttrFlagFLAGGED.setText("True");
				else
					eltMsgAttrFlagFLAGGED.setText("False");
				eltMsg.addContent(eltMsgAttrFlagFLAGGED);

				Element eltMsgAttrFlagRECENT = new Element("RECENT");
				if (currentMessage.isSet(Flags.Flag.RECENT))
					eltMsgAttrFlagRECENT.setText("True");
				else
					eltMsgAttrFlagRECENT.setText("False");
				eltMsg.addContent(eltMsgAttrFlagRECENT);

				Element eltMsgAttrFlagSEEN = new Element("SEEN");
				if (currentMessage.isSet(Flags.Flag.SEEN))
					eltMsgAttrFlagSEEN.setText("True");
				else
					eltMsgAttrFlagSEEN.setText("False");
				eltMsg.addContent(eltMsgAttrFlagSEEN);

				Element eltMsgAttrFlagUSER = new Element("USER");
				if (currentMessage.isSet(Flags.Flag.USER))
					eltMsgAttrFlagUSER.setText("True");
				else
					eltMsgAttrFlagUSER.setText("False");
				eltMsg.addContent(eltMsgAttrFlagUSER);

			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
			// Element eltMsgAttr = getMsgInfoFlags(currentMessage);
			// eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.EXPUNGED) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoExpunged(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.FROM) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoFrom(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.REPLYTO) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoReplyto(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.RECIPIENTS) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoRecipients(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.HEADERS) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoHeaders(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.CONTENT) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoContent(currentMessage, optionsMsgInformations, strNwNum);
			eltMsg.addContent(eltMsgAttr);
		}
		if ((optionsMsgInformations & infoMsg.HEADERCONTENT) != 0 || optionsMsgInformations == -1) {
			Element eltMsgAttr = getMsgInfoHeaderContent(currentMessage);
			eltMsg.addContent(eltMsgAttr);
		}
		return eltMsg;
	}

	/**
	 * (READMAIL) Obtenir le sujet du message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoSubject(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("SUBJECT");
		try {
			if (currentMessage.getSubject() != null)
				eltMsgAttr.setText(decodeISO(currentMessage.getSubject()));
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * (READMAIL) Obtenir la date d'envoi du message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoSendDate(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("SENDDATE");
		try {
			if (currentMessage.getSentDate() != null)
				eltMsgAttr.setText(decodeISO(currentMessage.getSentDate().toString()));
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * (READMAIL) Obtenir la date de réception du message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoReceiveDate(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("RECEIVEDATE");
		try {
			if (currentMessage.getReceivedDate() != null)
				eltMsgAttr.setText(decodeISO(currentMessage.getReceivedDate().toString()));
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * (READMAIL) Obtenir les différents FLAGS (DELETED, ANSWERED, ...) du
	 * message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	/*
	 * private Element getMsgInfoFlags(MimeMessage currentMessage) { Element
	 * eltMsgAttr = new Element("FLAGS"); try { Element eltMsgAttrFlagDELETED =
	 * new Element("DELETED"); if (currentMessage.isSet(Flags.Flag.DELETED))
	 * eltMsgAttrFlagDELETED.setText("True"); else
	 * eltMsgAttrFlagDELETED.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagDELETED);
	 * 
	 * Element eltMsgAttrFlagANSWERED = new Element("ANSWERED"); if
	 * (currentMessage.isSet(Flags.Flag.ANSWERED))
	 * eltMsgAttrFlagANSWERED.setText("True"); else
	 * eltMsgAttrFlagANSWERED.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagANSWERED);
	 * 
	 * Element eltMsgAttrFlagDRAFT = new Element("DRAFT"); if
	 * (currentMessage.isSet(Flags.Flag.DRAFT))
	 * eltMsgAttrFlagDRAFT.setText("True"); else
	 * eltMsgAttrFlagDRAFT.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagDRAFT);
	 * 
	 * Element eltMsgAttrFlagFLAGGED = new Element("FLAGGED"); if
	 * (currentMessage.isSet(Flags.Flag.FLAGGED))
	 * eltMsgAttrFlagFLAGGED.setText("True"); else
	 * eltMsgAttrFlagFLAGGED.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagFLAGGED);
	 * 
	 * Element eltMsgAttrFlagRECENT = new Element("RECENT"); if
	 * (currentMessage.isSet(Flags.Flag.RECENT))
	 * eltMsgAttrFlagRECENT.setText("True"); else
	 * eltMsgAttrFlagRECENT.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagRECENT);
	 * 
	 * Element eltMsgAttrFlagSEEN = new Element("SEEN"); if
	 * (currentMessage.isSet(Flags.Flag.SEEN))
	 * eltMsgAttrFlagSEEN.setText("True"); else
	 * eltMsgAttrFlagSEEN.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagSEEN);
	 * 
	 * Element eltMsgAttrFlagUSER = new Element("USER"); if
	 * (currentMessage.isSet(Flags.Flag.USER))
	 * eltMsgAttrFlagUSER.setText("True"); else
	 * eltMsgAttrFlagUSER.setText("False");
	 * eltMsgAttr.addContent(eltMsgAttrFlagUSER);
	 * 
	 * } catch (MessagingException e) { es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
	 * errMsg += e.toString(); } return eltMsgAttr; }
	 */

	/**
	 * (READMAIL) Obtenir l'information Expunged du message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoExpunged(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("EXPUNGED");
		if (currentMessage.isExpunged())
			eltMsgAttr.setText("True");
		else
			eltMsgAttr.setText("False");
		return eltMsgAttr;
	}

	/**
	 * (READMAIL) Obtenir la(les) adresse(s) du(des) auteur(s) du message
	 * courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoFrom(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("FROM");
		try {
			Address[] addressFromTab = currentMessage.getFrom();
			if (addressFromTab != null) {
				for (int iFrom = 0; iFrom < addressFromTab.length; iFrom++) {
					Element eltMsgAttrFrom = new Element("ADDRESS");
					eltMsgAttrFrom.setText(decodeISO(addressFromTab[iFrom].toString()));
					eltMsgAttr.addContent(eltMsgAttrFrom);
				}
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * (READMAIL) Obtenir la(les) adresse(s) pour répondre au message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoReplyto(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("REPLYTO");
		try {
			Address[] addressReplyToTab = currentMessage.getReplyTo();
			if (addressReplyToTab != null) {
				for (int iReplyTo = 0; iReplyTo < addressReplyToTab.length; iReplyTo++) {
					Element eltMsgAttrReplyTo = new Element("ADDRESS");
					eltMsgAttrReplyTo.setText(decodeISO(addressReplyToTab[iReplyTo].toString()));
					eltMsgAttr.addContent(eltMsgAttrReplyTo);
				}
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * (READMAIL) Obtenir les destinataires du message courant
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoRecipients(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("RECIPIENTS");
		try {
			// TO
			Address[] addressRecipientToTab = currentMessage.getRecipients(RecipientType.TO);
			if (addressRecipientToTab != null) {
				if (addressRecipientToTab != null && addressRecipientToTab.length > 0) {
					Element eltMsgAttrRecipientTo = new Element("TO");
					for (int iRecipientTo = 0; iRecipientTo < addressRecipientToTab.length; iRecipientTo++) {
						Element eltMsgAttrRecipientToAddr = new Element("ADDRESS");
						eltMsgAttrRecipientToAddr.setText(decodeISO(addressRecipientToTab[iRecipientTo].toString()));
						eltMsgAttrRecipientTo.addContent(eltMsgAttrRecipientToAddr);
					}
					eltMsgAttr.addContent(eltMsgAttrRecipientTo);
				}
			}
			// CC
			Address[] addressRecipientCcTab = currentMessage.getRecipients(RecipientType.CC);
			if (addressRecipientCcTab != null) {
				if (addressRecipientCcTab != null && addressRecipientCcTab.length > 0) {
					Element eltMsgAttrRecipientCc = new Element("CC");
					for (int iRecipientCc = 0; iRecipientCc < addressRecipientCcTab.length; iRecipientCc++) {
						Element eltMsgAttrRecipientCcAddr = new Element("ADDRESS");
						eltMsgAttrRecipientCcAddr.setText(decodeISO(addressRecipientCcTab[iRecipientCc].toString()));
						eltMsgAttrRecipientCc.addContent(eltMsgAttrRecipientCcAddr);
					}
					eltMsgAttr.addContent(eltMsgAttrRecipientCc);
				}
			}
			// BCC
			Address[] addressRecipientBccTab = currentMessage.getRecipients(RecipientType.BCC);
			if (addressRecipientBccTab != null) {
				if (addressRecipientBccTab != null && addressRecipientBccTab.length > 0) {
					Element eltMsgAttrRecipientBcc = new Element("BCC");
					for (int iRecipientBcc = 0; iRecipientBcc < addressRecipientBccTab.length; iRecipientBcc++) {
						Element eltMsgAttrRecipientBccAddr = new Element("ADDRESS");
						eltMsgAttrRecipientBccAddr.setText(decodeISO(addressRecipientBccTab[iRecipientBcc].toString()));
						eltMsgAttrRecipientBcc.addContent(eltMsgAttrRecipientBccAddr);
					}
					eltMsgAttr.addContent(eltMsgAttrRecipientBcc);
				}
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * Récupération des headers du message
	 *
	 * @param Message
	 *            Courant
	 * @return Elément DOM de la liste des headers
	 *
	 */
	private Element getMsgInfoHeaders(MimeMessage currentMessage) {
		Element eltMsgAttrHeaders = new Element("HEADERS");
		try {
			// Récupération de tous les headers
			for (Enumeration<Header> allMsgHeaders = currentMessage.getAllHeaders(); allMsgHeaders.hasMoreElements();) {
				Header currentHeader = allMsgHeaders.nextElement();
				if (currentHeader != null) {
					Element eltMsgAttrHeader = new Element(decodeISO(currentHeader.getName()));

					// eltMsgAttrHeader.setAttribute("HEADERNAME",decodeISO(currentHeader.getName()))
					// ;
					eltMsgAttrHeader.setText(decodeISO(currentHeader.getValue()));

					eltMsgAttrHeaders.addContent(eltMsgAttrHeader);
				}
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttrHeaders;
	}

	/**
	 * (READMAIL) Obtenir la(les) partie(s) du message courant. Les pièces
	 * jointes sont sauvegardées si un répertoire de destination est précisé
	 *
	 * @param currentMessage
	 *            (Message dont on veut obtenir l'information)
	 * @return Elément DOM
	 */
	private Element getMsgInfoContent(MimeMessage currentMessage, long optionsMsgInformations, String strNum) {
		Element eltMsgAttr = new Element("CONTENT");
		int nSize = 0;
		String strDescription = "";
		String strContent = "";
		try {
			// Récupération des Parts
			if (currentMessage.isMimeType(MimeUtil.TEXT_PLAIN)) {
				// TEXTPLAIN
				Element eltMsgAttrParts = new Element("PART");
				Element eltMsgAttrPart = new Element("TEXTPLAIN");
				nSize = currentMessage.getSize();
				strDescription = currentMessage.getDescription();
				eltMsgAttrPart.setAttribute("SIZE", decodeISO("" + nSize));
				if (strDescription != null && strDescription.compareTo("") != 0)
					eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
				strContent = decodeISO(currentMessage.getContent().toString());
				eltMsgAttrPart.setText(strContent);
				/*
				 * if (strContent.indexOf("<![CDATA[") >= 0)
				 * eltMsgAttrPart.setText(strContent); else
				 * eltMsgAttrPart.addContent(new CDATA(strContent));
				 */

				eltMsgAttrParts.addContent(eltMsgAttrPart);
				eltMsgAttr.addContent(eltMsgAttrParts);
			} else
				// TEXTHTML
				if (currentMessage.isMimeType(MimeUtil.TEXT_HTML)) {
				Element eltMsgAttrParts = new Element("PART");
				Element eltMsgAttrPart = new Element("TEXTHTML");
				nSize = currentMessage.getSize();
				strDescription = currentMessage.getDescription();
				eltMsgAttrPart.setAttribute("SIZE", decodeISO("" + nSize));
				if (strDescription != null && strDescription.compareTo("") != 0)
					eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
				strContent = decodeISO(currentMessage.getContent().toString());
				if (strContent.indexOf("<![CDATA[") >= 0)
					eltMsgAttrPart.setText((strContent));
				else
					eltMsgAttrPart.addContent(new CDATA(strContent));

				eltMsgAttrParts.addContent(eltMsgAttrPart);
				eltMsgAttr.addContent(eltMsgAttrParts);
			} else // MULTIPART
					if (currentMessage.isMimeType("multipart/*")) {
				Element eltMsgAttrParts = new Element("MULTIPART");
				Multipart multipartMessage = (Multipart) currentMessage.getContent();
				for (int iBodyPart = 0; iBodyPart < multipartMessage.getCount(); iBodyPart++) {
					// TEXTPLAIN
					if (multipartMessage.getBodyPart(iBodyPart).isMimeType(MimeUtil.TEXT_PLAIN)) {
						Element eltMsgAttrPart = new Element("TEXTPLAIN");
						nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
						strDescription = multipartMessage.getBodyPart(iBodyPart).getDescription();
						eltMsgAttrPart.setAttribute("SIZE", decodeISO("" + nSize));
						if (strDescription != null && strDescription.compareTo("") != 0)
							eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
						strContent = decodeISO(multipartMessage.getBodyPart(iBodyPart).getContent().toString());
						eltMsgAttrPart.setText((strContent));
						/*
						 * if (strContent.indexOf("<![CDATA[") >= 0)
						 * eltMsgAttrPart.setText((strContent)); else
						 * eltMsgAttrPart.addContent(new CDATA(strContent));
						 * eltMsgAttrParts.addContent(eltMsgAttrPart);
						 */
					} else
						// TEXTHTML
						if (multipartMessage.getBodyPart(iBodyPart).isMimeType(MimeUtil.TEXT_HTML)) {
						Element eltMsgAttrPart = new Element("TEXTHTML");
						nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
						strDescription = multipartMessage.getBodyPart(iBodyPart).getDescription();
						eltMsgAttrPart.setAttribute("SIZE", decodeISO("" + nSize));
						if (strDescription != null && strDescription.compareTo("") != 0)
							eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
						strContent = decodeISO(multipartMessage.getBodyPart(iBodyPart).getContent().toString());
						if (strContent.indexOf("<![CDATA[") >= 0)
							eltMsgAttrPart.setText((strContent));
						else
							eltMsgAttrPart.addContent(new CDATA(strContent));
						eltMsgAttrParts.addContent(eltMsgAttrPart);
					} else {
						if (multipartMessage.getBodyPart(iBodyPart).isMimeType("MESSAGE/*")) {

							if (currentSession == null)
								Session.getDefaultInstance(new Properties(), null);
							MimeMessage currentMimeMessage = new MimeMessage(currentSession,
									multipartMessage.getBodyPart(iBodyPart).getInputStream());
							String strNwNum = strNum + "_" + iBodyPart;
							if (currentMimeMessage != null) {
								Element eltMail = infoMessage(currentMimeMessage, optionsMsgInformations, strNwNum);
								if (eltMail != null)
									eltMsgAttrParts.addContent(eltMail);
							}
						} else {
							// ATTACHMENTS
							Element eltMsgAttrPart = new Element("FILE");
							nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
							strDescription = multipartMessage.getBodyPart(iBodyPart).getContentType();
							eltMsgAttrPart.setAttribute("SIZE", decodeISO("" + nSize));
							eltMsgAttrPart.setAttribute("PARTNUM", "" + iBodyPart);
							String strAttachmentName = null;
							if (strDescription != null && strDescription.compareTo("") != 0)
								eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strDescription));
							strAttachmentName = multipartMessage.getBodyPart(iBodyPart).getDescription();
							if (strAttachmentName != null && strAttachmentName.compareTo("") != 0) {
								eltMsgAttrPart.setAttribute("NAME", strAttachmentName);
							} else
								strAttachmentName = "attachment_" + iBodyPart;
							if (strAttachmentName != null && strAttachmentName.compareTo("") != 0) {
								if (destPath.compareTo("") != 0) {
									strAttachmentName = destPath + strNum + "_F" + iBodyPart + "_" + strAttachmentName;
									// strAttachmentName = destPath +
									// currentMessage.getMessageNumber() + "_" +
									// strAttachmentName;
									try {
										FileUtil f = new FileUtil(strAttachmentName);
										if (f.exists())
											// XXX - could try a series of names
											throw new IOException("File exists");
										OutputStream os = new BufferedOutputStream(new FileOutputStream(f.getFile()));
										InputStream is = multipartMessage.getBodyPart(iBodyPart).getInputStream();
										int c;
										while ((c = is.read()) != -1)
											os.write(c);
										os.close();
									} catch (IOException e) {
										es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
										errMsg += e.toString();
									}
									eltMsgAttrPart.setText(decodeISO(strAttachmentName));
								}
							}
							eltMsgAttrParts.addContent(eltMsgAttrPart);
						}
					} // ////////////////////////
				}
				eltMsgAttr.addContent(eltMsgAttrParts);
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		} catch (IOException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/*
	 * Retourne des informations sur la ou les parties du MimeMessage Numéro de
	 * Part, Taille, Description et Contenttype
	 * 
	 * @param Message courant
	 * 
	 * @return Elément DOM de la liste des headers
	 */
	private Element getMsgInfoHeaderContent(MimeMessage currentMessage) {
		Element eltMsgAttr = new Element("HEADERCONTENT");
		int nSize = 0;
		String strDescription = "";
		String strContentType = "";
		try {
			// Récupération des Parts
			if (currentMessage.isMimeType(MimeUtil.TEXT_PLAIN)) {
				// TEXTPLAIN
				Element eltMsgAttrPart = new Element("PART");
				nSize = currentMessage.getSize();
				eltMsgAttrPart.setAttribute("SIZE", "" + nSize);
				strDescription = currentMessage.getDescription();
				if (strDescription != null && strDescription.compareTo("") != 0)
					eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
				strContentType = currentMessage.getContentType();
				if (strContentType != null && strContentType.compareTo("") != 0)
					eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strContentType));
				eltMsgAttrPart.setAttribute("PARTNUM", "0");
				eltMsgAttrPart.setText("TEXTPLAIN");
				eltMsgAttr.addContent(eltMsgAttrPart);
			} else
				// TEXTHTML
				if (currentMessage.isMimeType(MimeUtil.TEXT_HTML)) {
				Element eltMsgAttrPart = new Element("PART");
				nSize = currentMessage.getSize();
				eltMsgAttrPart.setAttribute("SIZE", "" + nSize);
				strDescription = currentMessage.getDescription();
				if (strDescription != null && strDescription.compareTo("") != 0)
					eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
				strContentType = currentMessage.getContentType();
				if (strContentType != null && strContentType.compareTo("") != 0)
					eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strContentType));
				eltMsgAttrPart.setAttribute("PARTNUM", "0");
				eltMsgAttrPart.setText("TEXTHTML");
				eltMsgAttr.addContent(eltMsgAttrPart);
			} else // MULTIPART
					if (currentMessage.isMimeType("multipart/*")) {
				Multipart multipartMessage = (Multipart) currentMessage.getContent();
				for (int iBodyPart = 0; iBodyPart < multipartMessage.getCount(); iBodyPart++) {
					// TEXTPLAIN
					if (multipartMessage.getBodyPart(iBodyPart).isMimeType(MimeUtil.TEXT_PLAIN)) {
						Element eltMsgAttrPart = new Element("PART");
						nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
						eltMsgAttrPart.setAttribute("SIZE", "" + nSize);
						strDescription = multipartMessage.getBodyPart(iBodyPart).getDescription();
						if (strDescription != null && strDescription.compareTo("") != 0)
							eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
						strContentType = multipartMessage.getBodyPart(iBodyPart).getContentType();
						if (strContentType != null && strContentType.compareTo("") != 0)
							eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strContentType));
						eltMsgAttrPart.setAttribute("PARTNUM", "" + iBodyPart);
						eltMsgAttrPart.setText("TEXTPLAIN");
						eltMsgAttr.addContent(eltMsgAttrPart);
					} else {
						// TEXTHTML
						if (multipartMessage.getBodyPart(iBodyPart).isMimeType(MimeUtil.TEXT_HTML)) {
							Element eltMsgAttrPart = new Element("PART");
							nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
							eltMsgAttrPart.setAttribute("SIZE", "" + nSize);
							strDescription = multipartMessage.getBodyPart(iBodyPart).getDescription();
							if (strDescription != null && strDescription.compareTo("") != 0)
								eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
							strContentType = multipartMessage.getBodyPart(iBodyPart).getContentType();
							if (strContentType != null && strContentType.compareTo("") != 0)
								eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strContentType));
							eltMsgAttrPart.setAttribute("PARTNUM", "" + iBodyPart);
							eltMsgAttrPart.setText("TEXTHTML");
							eltMsgAttr.addContent(eltMsgAttrPart);
						} else {
							if (multipartMessage.getBodyPart(iBodyPart).isMimeType("MESSAGE/*")) {
								Element eltMsgAttrPart = new Element("PART");
								nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
								eltMsgAttrPart.setAttribute("SIZE", "" + nSize);
								strDescription = multipartMessage.getBodyPart(iBodyPart).getDescription();
								if (strDescription != null && strDescription.compareTo("") != 0)
									eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
								strContentType = multipartMessage.getBodyPart(iBodyPart).getContentType();
								if (strContentType != null && strContentType.compareTo("") != 0)
									eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strContentType));
								eltMsgAttrPart.setAttribute("PARTNUM", "" + iBodyPart);
								eltMsgAttrPart.setText("MESSAGE");
								eltMsgAttr.addContent(eltMsgAttrPart);
							} else {
								// ATTACHMENTS
								Element eltMsgAttrPart = new Element("PART");
								nSize = multipartMessage.getBodyPart(iBodyPart).getSize();
								eltMsgAttrPart.setAttribute("SIZE", "" + nSize);
								strDescription = multipartMessage.getBodyPart(iBodyPart).getDescription();
								if (strDescription != null && strDescription.compareTo("") != 0)
									eltMsgAttrPart.setAttribute("DESCRIPTION", decodeISO(strDescription));
								strContentType = multipartMessage.getBodyPart(iBodyPart).getContentType();
								if (strContentType != null && strContentType.compareTo("") != 0)
									eltMsgAttrPart.setAttribute("CONTENTTYPE", decodeISO(strContentType));
								eltMsgAttrPart.setAttribute("PARTNUM", "" + iBodyPart);
								eltMsgAttrPart.setText("ATTACHMENT");
								eltMsgAttr.addContent(eltMsgAttrPart);
							}
						} // ////////////////////////
					}
				}
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		} catch (IOException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		return eltMsgAttr;
	}

	/**
	 * Vector<String> des folders de la racine ou d'un folder
	 *
	 * @param sCurrentFolder
	 *            null ou "" pour la racine et le folder courant
	 * @return Vector<String> d'objets de tous les sous-folders
	 */
	public Vector<structFolder> getVectFolders(String sCurrentFolder) {
		Vector<structFolder> vReturn = new Vector<structFolder>();
		errMsg = "";
		if (isConnected()) {
			try {
				// Folders List
				Folder folder = null;
				if (sCurrentFolder == null || sCurrentFolder.compareTo("") == 0) {
					folder = cnxStore.getDefaultFolder();
				} else {
					folder = cnxStore.getFolder(sCurrentFolder);
				}
				Folder[] folderTabLst = folder.list("%");
				for (int iFolder = 0; iFolder < folderTabLst.length; iFolder++) {
					// Open the folder
					Folder subFolder = folderTabLst[iFolder];
					subFolder.open(Folder.READ_ONLY);
					if (subFolder.isOpen()) {
						structFolder foldInfos = new structFolder(decodeISO(subFolder.getFullName()),
								subFolder.getMessageCount(), subFolder.getNewMessageCount(),
								subFolder.getUnreadMessageCount());
						vReturn.add(foldInfos);
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return vReturn;
	}

	/**
	 * @Deprecated Obtenir un vector d'informations de tous les messages du
	 *             folder spécifié param le folder spécifié param les paramètres
	 *             pour définir les informations
	 *
	 * @return lengthvector contenant les informations
	 */
	@Deprecated
	public Vector<clsMail.structMessage> getVectInfoMessages(String currentFolderName, long optionsMsgInformations) {
		Vector<clsMail.structMessage> vectReturn = new Vector<clsMail.structMessage>();
		errMsg = "";
		if (isConnected()) {
			try {
				Folder currentFolder = cnxStore.getFolder(currentFolderName);
				if (currentFolder.exists()) {
					currentFolder.open(Folder.READ_ONLY);
					if (currentFolder.isOpen()) {
						// On récupère les messages
						Message[] currentFolderMessage = currentFolder.getMessages();
						if (currentFolderMessage.length > 0 && optionsMsgInformations != 0) {
							for (int iMsg = 0; iMsg < currentFolderMessage.length; iMsg++) {
								clsMail.structMessage structMsg = getStructInfoMessage(
										(MimeMessage) currentFolderMessage[iMsg], optionsMsgInformations);
								if (structMsg != null)
									vectReturn.add(structMsg);
							}
						}
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			} catch (IndexOutOfBoundsException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return vectReturn;
	}

	/**
	 * Retourne les informations sur un message dans une structure (en fonction
	 * du paramêtre)
	 *
	 * @param currentFolderName
	 *            Nom du folder dans lequel se trouve le message
	 * @param nMsgNum
	 *            Numéro du message
	 * @param optionsMsgInformations
	 *            Informations que l'on souhaite obtenir
	 * @return Structure contenant les informations
	 */
	public clsMail.structMessage getStructInfoMessage(String currentFolderName, int nMsgNum,
			long optionsMsgInformations) {
		clsMail.structMessage structReturn = null;
		errMsg = "";
		if (isConnected()) {
			try {
				Folder folder = cnxStore.getFolder(currentFolderName);
				if (folder.exists()) {
					folder.open(Folder.READ_ONLY);
					if (folder.isOpen()) {
						// On récupère lengthmessage
						MimeMessage currentMsg = (MimeMessage) folder.getMessage(nMsgNum);
						if (currentMsg != null)
							structReturn = getStructInfoMessage(currentMsg, optionsMsgInformations);
					}
				}
			} catch (MessagingException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			} catch (IndexOutOfBoundsException e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				errMsg += e.toString();
			}
		}
		return structReturn;
	}

	/**
	 * Retourne les informations sur un message dans une structure (en fonction
	 * du paramêtre)
	 *
	 * @param currentMessage
	 *            Message courant de type MimeMessage
	 * @param optionsMsgInformations
	 *            Informations que l'on souhaite obtenir
	 * @return Structure contenant les informations
	 */
	private clsMail.structMessage getStructInfoMessage(MimeMessage currentMessage, long optionsMsgInformations) {
		int nNumMsg = 0;
		String sSUBJECT = null;
		String sSENDDATE = null;
		String sRECEIVEDATE = null;
		boolean bDELETED = false;
		boolean bANSWERED = false;
		boolean bDRAFT = false;
		boolean bFLAGGED = false;
		boolean bRECENT = false;
		boolean bSEEN = false;
		// boolean bUSER = false;
		boolean bEXPUNGED = false;
		Vector<String> vFROM = null;
		Vector<String> vREPLYTO = null;
		Vector<String> vRECIPIENTSTO = null;
		Vector<String> vRECIPIENTSCC = null;
		Vector<String> vRECIPIENTSBCC = null;
		Vector<clsMail.structHeader> vHEADERS = null;

		clsMail.structMessage structReturn = null;
		try {
			nNumMsg = currentMessage.getMessageNumber();
			if ((optionsMsgInformations & infoMsg.SUBJECT) != 0 || optionsMsgInformations == -1)
				sSUBJECT = decodeISO(currentMessage.getSubject());
			if ((optionsMsgInformations & infoMsg.SENDDATE) != 0 || optionsMsgInformations == -1)
				sSENDDATE = decodeISO(currentMessage.getSentDate().toString());
			if ((optionsMsgInformations & infoMsg.RECEIVEDATE) != 0 || optionsMsgInformations == -1)
				sRECEIVEDATE = decodeISO(currentMessage.getReceivedDate().toString());
			if ((optionsMsgInformations & infoMsg.FLAGS) != 0 || optionsMsgInformations == -1) {
				// tous initialisés à false
				if (currentMessage.isSet(Flags.Flag.DELETED))
					bDELETED = true;
				if (currentMessage.isSet(Flags.Flag.ANSWERED))
					bANSWERED = true;
				if (currentMessage.isSet(Flags.Flag.DRAFT))
					bDRAFT = true;
				if (currentMessage.isSet(Flags.Flag.FLAGGED))
					bFLAGGED = true;
				if (currentMessage.isSet(Flags.Flag.RECENT))
					bRECENT = true;
				if (currentMessage.isSet(Flags.Flag.SEEN))
					bSEEN = true;
				// if (currentMessage.isSet(Flags.Flag.USER))
				// bUSER = true;
			}
			if ((optionsMsgInformations & infoMsg.EXPUNGED) != 0 || optionsMsgInformations == -1)
				if (currentMessage.isExpunged())
					bEXPUNGED = true;
			if ((optionsMsgInformations & infoMsg.FROM) != 0 || optionsMsgInformations == -1) {
				Address[] addressFromTab = currentMessage.getFrom();
				if (addressFromTab != null) {
					vFROM = new Vector<String>();
					for (int iFrom = 0; iFrom < addressFromTab.length; iFrom++) {
						vFROM.add(decodeISO(addressFromTab[iFrom].toString()));
					}
				}
			}
			if ((optionsMsgInformations & infoMsg.REPLYTO) != 0 || optionsMsgInformations == -1) {
				Address[] addressReplyToTab = currentMessage.getReplyTo();
				if (addressReplyToTab != null) {
					vREPLYTO = new Vector<String>();
					for (int iFrom = 0; iFrom < addressReplyToTab.length; iFrom++) {
						vREPLYTO.add(decodeISO(addressReplyToTab[iFrom].toString()));
					}
				}
			}
			if ((optionsMsgInformations & infoMsg.RECIPIENTS) != 0 || optionsMsgInformations == -1) {
				Address[] addressRecipientToTab = currentMessage.getRecipients(RecipientType.TO);
				if (addressRecipientToTab != null) {
					vRECIPIENTSTO = new Vector<String>();
					for (int iRecipientTo = 0; iRecipientTo < addressRecipientToTab.length; iRecipientTo++) {
						vRECIPIENTSTO.add(decodeISO(addressRecipientToTab[iRecipientTo].toString()));
					}
				}
				// CC
				Address[] addressRecipientCcTab = currentMessage.getRecipients(RecipientType.CC);
				if (addressRecipientCcTab != null) {
					vRECIPIENTSCC = new Vector<String>();
					for (int iRecipientCc = 0; iRecipientCc < addressRecipientCcTab.length; iRecipientCc++) {
						vRECIPIENTSCC.add(decodeISO(addressRecipientCcTab[iRecipientCc].toString()));
					}
				}
				// BCC
				Address[] addressRecipientBccTab = currentMessage.getRecipients(RecipientType.BCC);
				if (addressRecipientBccTab != null) {
					vRECIPIENTSBCC = new Vector<String>();
					for (int iRecipientBcc = 0; iRecipientBcc < addressRecipientBccTab.length; iRecipientBcc++) {
						vRECIPIENTSBCC.add(decodeISO(addressRecipientBccTab[iRecipientBcc].toString()));
					}
				}
			}
			if ((optionsMsgInformations & infoMsg.HEADERS) != 0 || optionsMsgInformations == -1) {
				// Récupération de tous les headers
				vHEADERS = new Vector<clsMail.structHeader>();
				for (Enumeration<Header> allMsgHeaders = currentMessage.getAllHeaders(); allMsgHeaders
						.hasMoreElements();) {
					Header currentHeader = allMsgHeaders.nextElement();
					if (currentHeader != null) {
						clsMail.structHeader headInfos = new clsMail.structHeader(decodeISO(currentHeader.getName()),
								decodeISO(currentHeader.getValue()));
						vHEADERS.add(headInfos);
					}
				}
			}
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}
		structReturn = new clsMail.structMessage(nNumMsg, sSUBJECT, sSENDDATE, sRECEIVEDATE, bDELETED, bANSWERED,
				bDRAFT, bFLAGGED, bRECENT, bSEEN, bEXPUNGED, vFROM, vREPLYTO, vRECIPIENTSTO, vRECIPIENTSCC,
				vRECIPIENTSBCC, vHEADERS);
		return structReturn;
	}

	private String getDirectoryName(String[] folderLevel, String name) {
		String folderName = name;
		Folder folder = null;

		try {
			folder = cnxStore.getDefaultFolder();
			// Open the folder
			for (int iFolder = 0; iFolder < folderLevel.length; iFolder++) {
				Folder[] folderTabLst = folder.list();
				if (folderTabLst.length > 0) {
					folder = folderTabLst[Integer.parseInt(folderLevel[iFolder])];
					folderName = folder.getFullName();
				}
			}
		} catch (NumberFormatException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		} catch (MessagingException e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			errMsg += e.toString();
		}

		return folderName;
	}

	/*
	 * private String StringToXmlString (String str){ String dest, tmp; int len
	 * = str.length(); char c = '\0';
	 * 
	 * dest = new String(); tmp = new String(); for (int i = 0; i < len; i++){ c
	 * = str.charAt(i); if (c == '"') { //tmp = "&#" + (byte)c + ";"; tmp =
	 * "&quot;"; dest += tmp; } else { dest += c; } } return dest; }
	 */

	// /////////////////////
	// //// End class //////
	// /////////////////////
}
