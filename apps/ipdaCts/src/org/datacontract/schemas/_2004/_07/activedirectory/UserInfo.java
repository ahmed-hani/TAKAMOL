
package org.datacontract.schemas._2004._07.activedirectory;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlType;


/**
 * &lt;p&gt;Java class for UserInfo complex type.
 * 
 * &lt;p&gt;The following schema fragment specifies the expected content contained within this class.
 * 
 * &lt;pre&gt;
 * &amp;lt;complexType name="UserInfo"&amp;gt;
 *   &amp;lt;complexContent&amp;gt;
 *     &amp;lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&amp;gt;
 *       &amp;lt;sequence&amp;gt;
 *         &amp;lt;element name="accountExpires" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="badPasswordTime" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="badPwdCount" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="cn" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="codePage" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="countryCode" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="description" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="displayName" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="distinguishedName" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="employeeID" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="employeeNumber" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="employeeType" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="givenName" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="initials" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="instanceType" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="lastLogon" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="lastLogonTimestamp" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="legacyExchangeDN" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="logonCount" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="mail" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="mailNickname" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="memberOf" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="mobile" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="name" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="physicalDeliveryOfficeName" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="primaryGroupID" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="proxyAddresses" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="pwdLastSet" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="sAMAccountName" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="sAMAccountType" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="sn" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="telephoneNumber" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="title" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="uSNChanged" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="uSNCreated" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="userAccountControl" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="userPrincipalName" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="wWWHomePage" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&amp;gt;
 *       &amp;lt;/sequence&amp;gt;
 *     &amp;lt;/restriction&amp;gt;
 *   &amp;lt;/complexContent&amp;gt;
 * &amp;lt;/complexType&amp;gt;
 * &lt;/pre&gt;
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UserInfo", propOrder = {
    "accountExpires",
    "badPasswordTime",
    "badPwdCount",
    "cn",
    "codePage",
    "countryCode",
    "description",
    "displayName",
    "distinguishedName",
    "employeeID",
    "employeeNumber",
    "employeeType",
    "givenName",
    "initials",
    "instanceType",
    "lastLogon",
    "lastLogonTimestamp",
    "legacyExchangeDN",
    "logonCount",
    "mail",
    "mailNickname",
    "memberOf",
    "mobile",
    "name",
    "physicalDeliveryOfficeName",
    "primaryGroupID",
    "proxyAddresses",
    "pwdLastSet",
    "samAccountName",
    "samAccountType",
    "sn",
    "telephoneNumber",
    "title",
    "usnChanged",
    "usnCreated",
    "userAccountControl",
    "userPrincipalName",
    "wwwHomePage"
})
public class UserInfo {

    @XmlElementRef(name = "accountExpires", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> accountExpires;
    @XmlElementRef(name = "badPasswordTime", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> badPasswordTime;
    @XmlElementRef(name = "badPwdCount", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> badPwdCount;
    @XmlElementRef(name = "cn", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> cn;
    @XmlElementRef(name = "codePage", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> codePage;
    @XmlElementRef(name = "countryCode", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> countryCode;
    @XmlElementRef(name = "description", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> description;
    @XmlElementRef(name = "displayName", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> displayName;
    @XmlElementRef(name = "distinguishedName", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> distinguishedName;
    @XmlElementRef(name = "employeeID", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> employeeID;
    @XmlElementRef(name = "employeeNumber", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> employeeNumber;
    @XmlElementRef(name = "employeeType", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> employeeType;
    @XmlElementRef(name = "givenName", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> givenName;
    @XmlElementRef(name = "initials", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> initials;
    @XmlElementRef(name = "instanceType", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> instanceType;
    @XmlElementRef(name = "lastLogon", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> lastLogon;
    @XmlElementRef(name = "lastLogonTimestamp", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> lastLogonTimestamp;
    @XmlElementRef(name = "legacyExchangeDN", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> legacyExchangeDN;
    @XmlElementRef(name = "logonCount", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> logonCount;
    @XmlElementRef(name = "mail", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> mail;
    @XmlElementRef(name = "mailNickname", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> mailNickname;
    @XmlElementRef(name = "memberOf", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> memberOf;
    @XmlElementRef(name = "mobile", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> mobile;
    @XmlElementRef(name = "name", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> name;
    @XmlElementRef(name = "physicalDeliveryOfficeName", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> physicalDeliveryOfficeName;
    @XmlElementRef(name = "primaryGroupID", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> primaryGroupID;
    @XmlElementRef(name = "proxyAddresses", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> proxyAddresses;
    @XmlElementRef(name = "pwdLastSet", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> pwdLastSet;
    @XmlElementRef(name = "sAMAccountName", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> samAccountName;
    @XmlElementRef(name = "sAMAccountType", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> samAccountType;
    @XmlElementRef(name = "sn", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> sn;
    @XmlElementRef(name = "telephoneNumber", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> telephoneNumber;
    @XmlElementRef(name = "title", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> title;
    @XmlElementRef(name = "uSNChanged", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> usnChanged;
    @XmlElementRef(name = "uSNCreated", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> usnCreated;
    @XmlElementRef(name = "userAccountControl", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> userAccountControl;
    @XmlElementRef(name = "userPrincipalName", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> userPrincipalName;
    @XmlElementRef(name = "wWWHomePage", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<String> wwwHomePage;

    /**
     * Gets the value of the accountExpires property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getAccountExpires() {
        return accountExpires;
    }

    /**
     * Sets the value of the accountExpires property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setAccountExpires(JAXBElement<String> value) {
        this.accountExpires = value;
    }

    /**
     * Gets the value of the badPasswordTime property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getBadPasswordTime() {
        return badPasswordTime;
    }

    /**
     * Sets the value of the badPasswordTime property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setBadPasswordTime(JAXBElement<String> value) {
        this.badPasswordTime = value;
    }

    /**
     * Gets the value of the badPwdCount property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getBadPwdCount() {
        return badPwdCount;
    }

    /**
     * Sets the value of the badPwdCount property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setBadPwdCount(JAXBElement<String> value) {
        this.badPwdCount = value;
    }

    /**
     * Gets the value of the cn property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getCn() {
        return cn;
    }

    /**
     * Sets the value of the cn property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setCn(JAXBElement<String> value) {
        this.cn = value;
    }

    /**
     * Gets the value of the codePage property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getCodePage() {
        return codePage;
    }

    /**
     * Sets the value of the codePage property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setCodePage(JAXBElement<String> value) {
        this.codePage = value;
    }

    /**
     * Gets the value of the countryCode property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getCountryCode() {
        return countryCode;
    }

    /**
     * Sets the value of the countryCode property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setCountryCode(JAXBElement<String> value) {
        this.countryCode = value;
    }

    /**
     * Gets the value of the description property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getDescription() {
        return description;
    }

    /**
     * Sets the value of the description property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setDescription(JAXBElement<String> value) {
        this.description = value;
    }

    /**
     * Gets the value of the displayName property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getDisplayName() {
        return displayName;
    }

    /**
     * Sets the value of the displayName property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setDisplayName(JAXBElement<String> value) {
        this.displayName = value;
    }

    /**
     * Gets the value of the distinguishedName property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getDistinguishedName() {
        return distinguishedName;
    }

    /**
     * Sets the value of the distinguishedName property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setDistinguishedName(JAXBElement<String> value) {
        this.distinguishedName = value;
    }

    /**
     * Gets the value of the employeeID property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getEmployeeID() {
        return employeeID;
    }

    /**
     * Sets the value of the employeeID property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setEmployeeID(JAXBElement<String> value) {
        this.employeeID = value;
    }

    /**
     * Gets the value of the employeeNumber property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getEmployeeNumber() {
        return employeeNumber;
    }

    /**
     * Sets the value of the employeeNumber property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setEmployeeNumber(JAXBElement<String> value) {
        this.employeeNumber = value;
    }

    /**
     * Gets the value of the employeeType property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getEmployeeType() {
        return employeeType;
    }

    /**
     * Sets the value of the employeeType property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setEmployeeType(JAXBElement<String> value) {
        this.employeeType = value;
    }

    /**
     * Gets the value of the givenName property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getGivenName() {
        return givenName;
    }

    /**
     * Sets the value of the givenName property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setGivenName(JAXBElement<String> value) {
        this.givenName = value;
    }

    /**
     * Gets the value of the initials property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getInitials() {
        return initials;
    }

    /**
     * Sets the value of the initials property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setInitials(JAXBElement<String> value) {
        this.initials = value;
    }

    /**
     * Gets the value of the instanceType property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getInstanceType() {
        return instanceType;
    }

    /**
     * Sets the value of the instanceType property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setInstanceType(JAXBElement<String> value) {
        this.instanceType = value;
    }

    /**
     * Gets the value of the lastLogon property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getLastLogon() {
        return lastLogon;
    }

    /**
     * Sets the value of the lastLogon property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setLastLogon(JAXBElement<String> value) {
        this.lastLogon = value;
    }

    /**
     * Gets the value of the lastLogonTimestamp property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getLastLogonTimestamp() {
        return lastLogonTimestamp;
    }

    /**
     * Sets the value of the lastLogonTimestamp property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setLastLogonTimestamp(JAXBElement<String> value) {
        this.lastLogonTimestamp = value;
    }

    /**
     * Gets the value of the legacyExchangeDN property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getLegacyExchangeDN() {
        return legacyExchangeDN;
    }

    /**
     * Sets the value of the legacyExchangeDN property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setLegacyExchangeDN(JAXBElement<String> value) {
        this.legacyExchangeDN = value;
    }

    /**
     * Gets the value of the logonCount property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getLogonCount() {
        return logonCount;
    }

    /**
     * Sets the value of the logonCount property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setLogonCount(JAXBElement<String> value) {
        this.logonCount = value;
    }

    /**
     * Gets the value of the mail property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getMail() {
        return mail;
    }

    /**
     * Sets the value of the mail property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setMail(JAXBElement<String> value) {
        this.mail = value;
    }

    /**
     * Gets the value of the mailNickname property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getMailNickname() {
        return mailNickname;
    }

    /**
     * Sets the value of the mailNickname property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setMailNickname(JAXBElement<String> value) {
        this.mailNickname = value;
    }

    /**
     * Gets the value of the memberOf property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getMemberOf() {
        return memberOf;
    }

    /**
     * Sets the value of the memberOf property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setMemberOf(JAXBElement<String> value) {
        this.memberOf = value;
    }

    /**
     * Gets the value of the mobile property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getMobile() {
        return mobile;
    }

    /**
     * Sets the value of the mobile property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setMobile(JAXBElement<String> value) {
        this.mobile = value;
    }

    /**
     * Gets the value of the name property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getName() {
        return name;
    }

    /**
     * Sets the value of the name property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setName(JAXBElement<String> value) {
        this.name = value;
    }

    /**
     * Gets the value of the physicalDeliveryOfficeName property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getPhysicalDeliveryOfficeName() {
        return physicalDeliveryOfficeName;
    }

    /**
     * Sets the value of the physicalDeliveryOfficeName property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setPhysicalDeliveryOfficeName(JAXBElement<String> value) {
        this.physicalDeliveryOfficeName = value;
    }

    /**
     * Gets the value of the primaryGroupID property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getPrimaryGroupID() {
        return primaryGroupID;
    }

    /**
     * Sets the value of the primaryGroupID property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setPrimaryGroupID(JAXBElement<String> value) {
        this.primaryGroupID = value;
    }

    /**
     * Gets the value of the proxyAddresses property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getProxyAddresses() {
        return proxyAddresses;
    }

    /**
     * Sets the value of the proxyAddresses property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setProxyAddresses(JAXBElement<String> value) {
        this.proxyAddresses = value;
    }

    /**
     * Gets the value of the pwdLastSet property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getPwdLastSet() {
        return pwdLastSet;
    }

    /**
     * Sets the value of the pwdLastSet property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setPwdLastSet(JAXBElement<String> value) {
        this.pwdLastSet = value;
    }

    /**
     * Gets the value of the samAccountName property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getSAMAccountName() {
        return samAccountName;
    }

    /**
     * Sets the value of the samAccountName property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setSAMAccountName(JAXBElement<String> value) {
        this.samAccountName = value;
    }

    /**
     * Gets the value of the samAccountType property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getSAMAccountType() {
        return samAccountType;
    }

    /**
     * Sets the value of the samAccountType property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setSAMAccountType(JAXBElement<String> value) {
        this.samAccountType = value;
    }

    /**
     * Gets the value of the sn property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getSn() {
        return sn;
    }

    /**
     * Sets the value of the sn property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setSn(JAXBElement<String> value) {
        this.sn = value;
    }

    /**
     * Gets the value of the telephoneNumber property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getTelephoneNumber() {
        return telephoneNumber;
    }

    /**
     * Sets the value of the telephoneNumber property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setTelephoneNumber(JAXBElement<String> value) {
        this.telephoneNumber = value;
    }

    /**
     * Gets the value of the title property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getTitle() {
        return title;
    }

    /**
     * Sets the value of the title property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setTitle(JAXBElement<String> value) {
        this.title = value;
    }

    /**
     * Gets the value of the usnChanged property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getUSNChanged() {
        return usnChanged;
    }

    /**
     * Sets the value of the usnChanged property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setUSNChanged(JAXBElement<String> value) {
        this.usnChanged = value;
    }

    /**
     * Gets the value of the usnCreated property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getUSNCreated() {
        return usnCreated;
    }

    /**
     * Sets the value of the usnCreated property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setUSNCreated(JAXBElement<String> value) {
        this.usnCreated = value;
    }

    /**
     * Gets the value of the userAccountControl property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getUserAccountControl() {
        return userAccountControl;
    }

    /**
     * Sets the value of the userAccountControl property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setUserAccountControl(JAXBElement<String> value) {
        this.userAccountControl = value;
    }

    /**
     * Gets the value of the userPrincipalName property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getUserPrincipalName() {
        return userPrincipalName;
    }

    /**
     * Sets the value of the userPrincipalName property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setUserPrincipalName(JAXBElement<String> value) {
        this.userPrincipalName = value;
    }

    /**
     * Gets the value of the wwwHomePage property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public JAXBElement<String> getWWWHomePage() {
        return wwwHomePage;
    }

    /**
     * Sets the value of the wwwHomePage property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link String }{@code >}
     *     
     */
    public void setWWWHomePage(JAXBElement<String> value) {
        this.wwwHomePage = value;
    }

}
