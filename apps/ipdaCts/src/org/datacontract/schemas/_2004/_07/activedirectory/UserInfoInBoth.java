
package org.datacontract.schemas._2004._07.activedirectory;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlType;


/**
 * &lt;p&gt;Java class for UserInfoInBoth complex type.
 * 
 * &lt;p&gt;The following schema fragment specifies the expected content contained within this class.
 * 
 * &lt;pre&gt;
 * &amp;lt;complexType name="UserInfoInBoth"&amp;gt;
 *   &amp;lt;complexContent&amp;gt;
 *     &amp;lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&amp;gt;
 *       &amp;lt;sequence&amp;gt;
 *         &amp;lt;element name="MoeUserInfo" type="{http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer}UserInfo" minOccurs="0"/&amp;gt;
 *         &amp;lt;element name="MoheUserInfo" type="{http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer}UserInfo" minOccurs="0"/&amp;gt;
 *       &amp;lt;/sequence&amp;gt;
 *     &amp;lt;/restriction&amp;gt;
 *   &amp;lt;/complexContent&amp;gt;
 * &amp;lt;/complexType&amp;gt;
 * &lt;/pre&gt;
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UserInfoInBoth", propOrder = {
    "moeUserInfo",
    "moheUserInfo"
})
public class UserInfoInBoth {

    @XmlElementRef(name = "MoeUserInfo", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<UserInfo> moeUserInfo;
    @XmlElementRef(name = "MoheUserInfo", namespace = "http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer", type = JAXBElement.class, required = false)
    protected JAXBElement<UserInfo> moheUserInfo;

    /**
     * Gets the value of the moeUserInfo property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     *     
     */
    public JAXBElement<UserInfo> getMoeUserInfo() {
        return moeUserInfo;
    }

    /**
     * Sets the value of the moeUserInfo property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     *     
     */
    public void setMoeUserInfo(JAXBElement<UserInfo> value) {
        this.moeUserInfo = value;
    }

    /**
     * Gets the value of the moheUserInfo property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     *     
     */
    public JAXBElement<UserInfo> getMoheUserInfo() {
        return moheUserInfo;
    }

    /**
     * Sets the value of the moheUserInfo property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     *     
     */
    public void setMoheUserInfo(JAXBElement<UserInfo> value) {
        this.moheUserInfo = value;
    }

}
