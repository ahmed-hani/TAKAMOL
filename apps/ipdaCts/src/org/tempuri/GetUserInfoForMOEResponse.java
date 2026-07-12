
package org.tempuri;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import org.datacontract.schemas._2004._07.activedirectory.UserInfo;


/**
 * &lt;p&gt;Java class for anonymous complex type.
 * 
 * &lt;p&gt;The following schema fragment specifies the expected content contained within this class.
 * 
 * &lt;pre&gt;
 * &amp;lt;complexType&amp;gt;
 *   &amp;lt;complexContent&amp;gt;
 *     &amp;lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&amp;gt;
 *       &amp;lt;sequence&amp;gt;
 *         &amp;lt;element name="GetUserInfoForMOEResult" type="{http://schemas.datacontract.org/2004/07/ActiveDirectory.InfoLayer}UserInfo" minOccurs="0"/&amp;gt;
 *       &amp;lt;/sequence&amp;gt;
 *     &amp;lt;/restriction&amp;gt;
 *   &amp;lt;/complexContent&amp;gt;
 * &amp;lt;/complexType&amp;gt;
 * &lt;/pre&gt;
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "getUserInfoForMOEResult"
})
@XmlRootElement(name = "GetUserInfoForMOEResponse")
public class GetUserInfoForMOEResponse {

    @XmlElementRef(name = "GetUserInfoForMOEResult", namespace = "http://tempuri.org/", type = JAXBElement.class, required = false)
    protected JAXBElement<UserInfo> getUserInfoForMOEResult;

    /**
     * Gets the value of the getUserInfoForMOEResult property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     *     
     */
    public JAXBElement<UserInfo> getGetUserInfoForMOEResult() {
        return getUserInfoForMOEResult;
    }

    /**
     * Sets the value of the getUserInfoForMOEResult property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     *     
     */
    public void setGetUserInfoForMOEResult(JAXBElement<UserInfo> value) {
        this.getUserInfoForMOEResult = value;
    }

}
